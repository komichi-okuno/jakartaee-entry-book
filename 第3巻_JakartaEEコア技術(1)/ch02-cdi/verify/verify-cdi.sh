#!/usr/bin/env bash
# 使い方: BASE_URL=http://wildfly:8080/v3-ch02-cdi bash verify/verify-cdi.sh
# 出力ファイルを残したい場合は OUT_DIR=<dir> を指定する。
set -euo pipefail
: "${BASE_URL:?BASE_URL を指定してください}"
OUT_DIR="${OUT_DIR:-$(mktemp -d)}"
mkdir -p "$OUT_DIR"
ng() { echo "NG: $*" >&2; exit 1; }
ok() { echo "OK: $*"; }
HOST="${BASE_URL%/*}"       # 例: http://wildfly:8080
JA="$OUT_DIR/cookies-A.txt"; JB="$OUT_DIR/cookies-B.txt"
: > "$JA"; : > "$JB"

# get <名前> <cookie jar> <パス>: 本文を $OUT_DIR/<名前>.txt に保存し、ステータスを返す
# サーバーの改行が CRLF の場合があるため、保存時に CR を取り除く
get() {
  local code
  code=$(curl -s -b "$2" -c "$2" -o "$OUT_DIR/$1.raw" -w '%{http_code}' "$BASE_URL$3")
  tr -d '\r' < "$OUT_DIR/$1.raw" > "$OUT_DIR/$1.txt"; rm -f "$OUT_DIR/$1.raw"
  echo "$code"
}
expect_line() { grep -qx "$2" "$OUT_DIR/$1.txt" || ng "$1: '$2' がありません ($(tr '\n' '|' < "$OUT_DIR/$1.txt"))"; }

# 0. DI: @Inject された UserService が使える
[ "$(get di "$JA" /di)" = 200 ] || ng "/di が 200 でない"
expect_line di "Hello, CDI"; ok "DI: @Inject で注入された UserService が動く"

# 1. Request スコープは毎回 1
for i in 1 2; do
  [ "$(get "request-$i" "$JA" '/counter?scope=request')" = 200 ] || ng "request counter 失敗"
  expect_line "request-$i" "scope=request count=1"
done
ok "① RequestScoped は毎回 count=1"

# 2. Session スコープ: 同一 cookie で増加、別 cookie で 1 から
get session-A1 "$JA" '/counter?scope=session' >/dev/null; expect_line session-A1 "scope=session count=1"
get session-A2 "$JA" '/counter?scope=session' >/dev/null; expect_line session-A2 "scope=session count=2"
get session-B1 "$JB" '/counter?scope=session' >/dev/null; expect_line session-B1 "scope=session count=1"
ok "② SessionScoped: A は 1,2 / 別セッション B は 1"

# 3. Application スコープ: 全セッション共通で増加（開始値は不問、連続して +1）
get app-A "$JA" '/counter?scope=application' >/dev/null
N=$(sed -n 's/^scope=application count=\([0-9]*\)$/\1/p' "$OUT_DIR/app-A.txt"); [ -n "$N" ] || ng "application count を取得できない"
get app-B "$JB" '/counter?scope=application' >/dev/null; expect_line app-B "scope=application count=$((N+1))"
get app-A2 "$JA" '/counter?scope=application' >/dev/null; expect_line app-A2 "scope=application count=$((N+2))"
ok "③ ApplicationScoped: セッションをまたいで $N -> $((N+1)) -> $((N+2))"

# 4. インターセプタ: 呼び出しの前後が記録される（正常系）
[ "$(get interceptor-ok "$JA" '/interceptor?quantity=3')" = 200 ] || ng "/interceptor が 200 でない"
expect_line interceptor-ok "result=pen x 3"
expect_line interceptor-ok "log: before reserve"; expect_line interceptor-ok "log: after reserve"
! grep -q 'failed' "$OUT_DIR/interceptor-ok.txt" || ng "正常系なのに failed が記録された"
ok "④ インターセプタ: before / after が記録された"
# 4b. 異常系: invalid な数量は例外がインターセプタを通過し failed が記録される
get interceptor-invalid "$JA" '/interceptor?quantity=0' >/dev/null
expect_line interceptor-invalid "error=invalid quantity: 0"
expect_line interceptor-invalid "log: failed reserve IllegalArgumentException"
expect_line interceptor-invalid "log: after reserve"
ok "④b インターセプタ: invalid な数量の例外も記録された"

# 5. イベント: 2 つの受信側が呼ばれる
[ "$(get event "$JA" '/event?item=book')" = 200 ] || ng "/event が 200 でない"
expect_line event "fired"; expect_line event "log: mail sent: book"; expect_line event "log: point added: book"
[ "$(grep -n 'mail sent' "$OUT_DIR/event.txt" | cut -d: -f1)" -lt "$(grep -n 'point added' "$OUT_DIR/event.txt" | cut -d: -f1)" ] || ng "@Priority の順に呼ばれていない"
ok "⑤ イベント: 2 つの @Observes が @Priority の順に動いた"

# 5b. デコレータ: 10 個以上で 1 割引き
get decorator-9 "$JA" '/decorator?quantity=9' >/dev/null; expect_line decorator-9 "total=900"
get decorator-10 "$JA" '/decorator?quantity=10' >/dev/null; expect_line decorator-10 "total=900"
code=$(get decorator-invalid "$JA" '/decorator?quantity=x'); [ "$code" = 400 ] || ng "invalid な数量が $code (400 を期待)"
ok "デコレータ: 9 個は 900 円、10 個は割引で 900 円、invalid は 400"

# 6. 8.5.5 の再現: 悪い例では別セッションの値が混ざる（決定的: 逐次リクエスト）
get mix-A-set "$JA" '/scope-mix?name=Alice' >/dev/null
expect_line mix-A-set "bad=Alice"; expect_line mix-A-set "good=Alice"
get mix-B-read "$JB" '/scope-mix' >/dev/null           # B は何も書き込んでいない
expect_line mix-B-read "bad=Alice"                      # 悪い例: A の値が見えてしまう
expect_line mix-B-read "good=null"                      # 良い例: 見えない
get mix-B-set "$JB" '/scope-mix?name=Bob' >/dev/null
get mix-A-read "$JA" '/scope-mix' >/dev/null
expect_line mix-A-read "bad=Bob"                        # 悪い例: A の値が B の値に置き換わる
expect_line mix-A-read "good=Alice"                     # 良い例: A の値は A のまま
ok "⑥ ApplicationScoped の可変状態は別セッションの値が混ざる（SessionScoped は混ざらない）"

# 7. 異常系: 会話を開始せずに end() すると IllegalStateException
code=$(get conv-error "$JA" /conversation-error)
[ "$code" = 409 ] || ng "conversation-error が $code (409 を期待)"
expect_line conv-error "exception=IllegalStateException"
ok "⑦ 会話未開始で end() すると IllegalStateException（409 で応答）"
# 7b. 異常系: 不正なスコープ指定は 400
code=$(get counter-invalid "$JA" '/counter?scope=foo')
[ "$code" = 400 ] || ng "invalid scope が $code (400 を期待)"
ok "⑦b invalid なスコープ指定は 400"

# 8. Conversation: 入力 -> 確認 -> 完了
JC="$OUT_DIR/cookies-C.txt"; : > "$JC"
field() { grep -o "$2" "$OUT_DIR/$1.html"; }
action_of() { grep -o 'action="[^"]*"' "$OUT_DIR/$1.html" | head -1 | sed 's/^action="//; s/"$//; s/;jsessionid=[^?"]*//'; }
viewstate_of() { grep -o 'name="jakarta.faces.ViewState"[^>]*value="[^"]*"' "$OUT_DIR/$1.html" | sed 's/.*value="//; s/"$//' | head -1; }
form_of() { grep -o '<form id="[^"]*"' "$OUT_DIR/$1.html" | head -1 | sed 's/<form id="//; s/"$//'; }

# 8a. 原稿の初版（本文中で begin() を呼ぶ形）は、form の action に cid が付かない
curl -s -b "$JC" -c "$JC" -o "$OUT_DIR/conv-original.html" "$BASE_URL/faces/conversation/input-original.xhtml"
case "$(action_of conv-original)" in *cid=*) ng "初版でも cid が付いている（挙動が変わった）";; esac
ok "⑧a 初版（本文中の begin()）: action に cid が付かない = 会話が引き継がれない"

# 8b. f:viewAction で begin() する形: action に cid が付く
curl -s -b "$JC" -c "$JC" -o "$OUT_DIR/conv-input.html" "$BASE_URL/faces/conversation/input.xhtml"
A1=$(action_of conv-input); case "$A1" in *cid=*) ;; *) ng "viewAction 版の action に cid がない: $A1";; esac
F=$(form_of conv-input)
IN=$(grep -o '<input type="text" name="[^"]*"' "$OUT_DIR/conv-input.html" | sed 's/.*name="//; s/"$//')
N1=$(echo "$IN" | sed -n 1p); N2=$(echo "$IN" | sed -n 2p)
BT=$(grep -o '<input type="submit" name="[^"]*"' "$OUT_DIR/conv-input.html" | sed 's/.*name="//; s/"$//')
code=$(curl -s -b "$JC" -c "$JC" -o "$OUT_DIR/conv-confirm.html" -w '%{http_code}' \
  --data-urlencode "$F=$F" --data-urlencode "$N1=Taro" --data-urlencode "$N2=taro@example.com" \
  --data-urlencode "$BT=確認へ" --data-urlencode "jakarta.faces.ViewState=$(viewstate_of conv-input)" "$HOST$A1")
[ "$code" = 200 ] || ng "確認画面が $code"
grep -q 'Taro' "$OUT_DIR/conv-confirm.html" && grep -q 'taro@example.com' "$OUT_DIR/conv-confirm.html" || ng "確認画面に入力値がない"
ok "⑧b 入力 -> 確認: 入力値が確認画面に引き継がれた"

# 8c. 確認 -> 登録（end() して完了画面へリダイレクト）
A2=$(action_of conv-confirm); case "$A2" in *cid=*) ;; *) ng "確認画面の action に cid がない: $A2";; esac
F2=$(form_of conv-confirm); BT2=$(grep -o '<input type="submit" name="[^"]*"' "$OUT_DIR/conv-confirm.html" | sed 's/.*name="//; s/"$//')
curl -s -b "$JC" -c "$JC" -D "$OUT_DIR/conv-complete-headers.txt" -o /dev/null \
  --data-urlencode "$F2=$F2" --data-urlencode "$BT2=登録" \
  --data-urlencode "jakarta.faces.ViewState=$(viewstate_of conv-confirm)" "$HOST$A2"
head -1 "$OUT_DIR/conv-complete-headers.txt" | grep -q ' 302 ' || ng "登録後が 302 でない"
LOC=$(grep -i '^location:' "$OUT_DIR/conv-complete-headers.txt" | tr -d '\r' | sed 's/^[Ll]ocation: *//')
case "$LOC" in */conversation/complete.xhtml) ;; *) ng "リダイレクト先が想定外: $LOC";; esac
code=$(curl -s -b "$JC" -c "$JC" -o "$OUT_DIR/conv-complete.html" -w '%{http_code}' "$LOC")
[ "$code" = 200 ] || ng "完了画面が $code"
grep -q '登録が完了しました' "$OUT_DIR/conv-complete.html" || ng "完了画面の文言がない"
ok "⑧c 確認 -> 完了: end() 後に complete.xhtml へリダイレクト"
echo "ALL OK"
