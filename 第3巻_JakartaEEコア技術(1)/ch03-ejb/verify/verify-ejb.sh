#!/usr/bin/env bash
# 使い方: BASE_URL=http://wildfly:8080/v3-ch03-ejb bash verify/verify-ejb.sh
# 出力ファイルを残したい場合は OUT_DIR=<dir> を指定する。
# タイマの確認のため、実行に 15 秒ほどかかる。
set -euo pipefail
: "${BASE_URL:?BASE_URL を指定してください}"
OUT_DIR="${OUT_DIR:-$(mktemp -d)}"
mkdir -p "$OUT_DIR"
ng() { echo "NG: $*" >&2; exit 1; }
ok() { echo "OK: $*"; }
JA="$OUT_DIR/cookies-A.txt"; JB="$OUT_DIR/cookies-B.txt"
: > "$JA"; : > "$JB"

# get <名前> <cookie jar> <パス>: 本文を $OUT_DIR/<名前>.txt に保存し、ステータスを返す（CR は除去）
get() {
  local code
  code=$(curl -s -b "$2" -c "$2" -o "$OUT_DIR/$1.raw" -w '%{http_code}' "$BASE_URL$3")
  tr -d '\r' < "$OUT_DIR/$1.raw" > "$OUT_DIR/$1.txt"; rm -f "$OUT_DIR/$1.raw"
  echo "$code"
}
expect_line() { grep -qx "$2" "$OUT_DIR/$1.txt" || ng "$1: '$2' がありません ($(tr '\n' '|' < "$OUT_DIR/$1.txt"))"; }
val() { sed -n "s/^$2=\(.*\)$/\1/p" "$OUT_DIR/$1.txt" | head -1; }

# 1. 9.2.1 Stateless
[ "$(get payment "$JA" /payment)" = 200 ] || ng "/payment が 200 でない"
expect_line payment executed; ok "9.2.1 Stateless: PaymentService.execute() を呼べた"

# 2. 9.2.2 Stateful: セッションごとに独立
get cart-A1 "$JA" '/cart?add=pen' >/dev/null;  expect_line cart-A1 "items=pen"
get cart-A2 "$JA" '/cart?add=book' >/dev/null; expect_line cart-A2 "items=pen,book"
get cart-B1 "$JB" '/cart' >/dev/null;          expect_line cart-B1 "items="
get cart-B2 "$JB" '/cart?add=cup' >/dev/null;  expect_line cart-B2 "items=cup"
get cart-A3 "$JA" '/cart' >/dev/null;          expect_line cart-A3 "items=pen,book"
ok "9.2.2 Stateful: A は pen,book を保持し、別セッション B は独立（cup）"
code=$(get cart-invalid "$JA" '/cart?add=%20')
[ "$code" = 400 ] || ng "空の商品名が $code (400 を期待)"
expect_line cart-invalid "error=invalid item"
ok "9.2.2 invalid な商品名は 400"

# 3. 9.2.3 Singleton: 初期化 1 回、@Lock(WRITE) で並行加算が失われない
get single-0 "$JA" /singleton >/dev/null
[ "$(val single-0 initCount)" = 1 ] || ng "initCount が 1 でない ($(val single-0 initCount))"
C0=$(val single-0 count)
for i in $(seq 1 30); do curl -s -o /dev/null "$BASE_URL/singleton?inc=1" & done; wait
get single-1 "$JB" /singleton >/dev/null
[ "$(val single-1 initCount)" = 1 ] || ng "initCount が 1 でない"
[ "$(val single-1 count)" = $((C0+30)) ] || ng "並行 30 回加算が $C0 -> $(val single-1 count)"
ok "9.2.3 Singleton: initCount=1、並行 30 回の加算が失われない ($C0 -> $((C0+30)))"

# 4. 9.3 トランザクション属性（6 つの属性 × 呼び出し元のトランザクション有無）
SAME="呼び出し元と同じトランザクション"; NEW="新しいトランザクション"; NONE="トランザクションなし"
get tx-no "$JA" '/tx?case=no-tx' >/dev/null
for l in "REQUIRED      : $NEW" "REQUIRES_NEW  : $NEW" "SUPPORTS      : $NONE" "NOT_SUPPORTED : $NONE" \
         "MANDATORY     : 例外 EJBTransactionRequiredException" "NEVER         : $NONE"; do expect_line tx-no "$l"; done
ok "トランザクションなしから呼んだ場合（異常系: MANDATORY は例外）"
get tx-in "$JA" '/tx?case=in-tx' >/dev/null
for l in "REQUIRED      : $SAME" "REQUIRES_NEW  : $NEW" "SUPPORTS      : $SAME" "NOT_SUPPORTED : $NONE" "MANDATORY     : $SAME"; do expect_line tx-in "$l"; done
grep -q '^NEVER         : 例外 EJB' "$OUT_DIR/tx-in.txt" || ng "NEVER を Tx 内で呼んでも例外にならない"
ok "トランザクション内から呼んだ場合（異常系: NEVER は例外）"
code=$(get tx-invalid "$JA" '/tx?case=foo'); [ "$code" = 400 ] || ng "invalid case が $code (400 を期待)"
ok "invalid な case は 400"

[ "$(get timer-register "$JA" "/timer?register=1")" = 200 ] || ng "タイマ登録が 200 でない"
expect_line timer-register "registered"; ok "9.4 再起動確認用のタイマを登録できた"

# 5. 9.4 タイマ: 5 秒間隔の検証用タイマが実行される
get timer-1 "$JA" /timer >/dev/null
M1=$(val timer-1 memoryCount); P1=$(val timer-1 persistentCount)
sleep 12
get timer-2 "$JA" /timer >/dev/null
M2=$(val timer-2 memoryCount); P2=$(val timer-2 persistentCount)
[ "$M2" -gt "$M1" ] || ng "persistent=false のタイマが実行されない ($M1 -> $M2)"
ok "9.4 タイマ(persistent=false, 5 秒間隔): $M1 -> $M2"
if [ "$P2" -gt "$P1" ]; then ok "9.4 タイマ(persistent=true, 5 秒間隔): $P1 -> $P2"
else ng "persistent=true のタイマが実行されない ($P1 -> $P2)"; fi
grep -q '^timer=2:0 .*persistent=true$' "$OUT_DIR/timer-2.txt" || ng "原稿の @Schedule(hour=2, minute=0, persistent=true) が登録されていない ($(tr '\n' '|' < "$OUT_DIR/timer-2.txt"))"
ok "原稿の @Schedule(hour=\"2\", minute=\"0\", persistent=true) が登録されている"
echo "ALL OK"
