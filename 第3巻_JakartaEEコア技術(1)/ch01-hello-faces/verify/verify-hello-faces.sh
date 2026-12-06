#!/usr/bin/env bash
# 使い方: BASE_URL=http://wildfly:8080/v3-ch01-hello-faces bash verify/verify-hello-faces.sh
# 出力ファイルを残したい場合は OUT_DIR=<dir> を指定する。
set -euo pipefail
: "${BASE_URL:?BASE_URL を指定してください}"
OUT_DIR="${OUT_DIR:-$(mktemp -d)}"
mkdir -p "$OUT_DIR"
ng() { echo "NG: $*" >&2; exit 1; }
ok() { echo "OK: $*"; }
JAR="$OUT_DIR/cookies.txt"

# 1. 最終形 index.xhtml
code=$(curl -s -c "$JAR" -o "$OUT_DIR/index.html" -w '%{http_code}' "$BASE_URL/faces/index.xhtml")
[ "$code" = 200 ] || ng "index.xhtml が $code"
grep -q 'Hello, Jakarta Faces!' "$OUT_DIR/index.html" || ng "見出しがありません"
ok "GET /faces/index.xhtml 200"

# 2. ウェルカムファイル
code=$(curl -s -o "$OUT_DIR/welcome.html" -w '%{http_code}' "$BASE_URL/")
[ "$code" = 200 ] || ng "ウェルカムページが $code"
grep -q 'Hello, Jakarta Faces!' "$OUT_DIR/welcome.html" || ng "ウェルカムページに見出しがありません"
ok "GET / 200"

# 3. HTML に j_idt と ViewState、初期値 Hello
grep -q 'j_idt' "$OUT_DIR/index.html" || ng "j_idt がありません"
VS=$(grep -o 'name="jakarta.faces.ViewState"[^>]*value="[^"]*"' "$OUT_DIR/index.html" | sed 's/.*value="//; s/"$//' | head -1)
[ -n "$VS" ] || ng "ViewState を抽出できません"
grep -q 'value="Hello"' "$OUT_DIR/index.html" || ng "入力欄の初期値 Hello がありません"
ok "j_idt / ViewState / 初期値 Hello"

# 4. フォーム ID・入力欄名・ボタン名を抽出して POST
FORM=$(grep -o '<form id="[^"]*"' "$OUT_DIR/index.html" | head -1 | sed 's/<form id="//; s/"$//')
INPUT=$(grep -o '<input type="text" name="[^"]*"' "$OUT_DIR/index.html" | head -1 | sed 's/.*name="//; s/"$//')
BTN=$(grep -o '<input type="submit" name="[^"]*"' "$OUT_DIR/index.html" | head -1 | sed 's/.*name="//; s/"$//')
[ -n "$FORM" ] && [ -n "$INPUT" ] && [ -n "$BTN" ] || ng "フォーム部品を抽出できません (form=$FORM input=$INPUT btn=$BTN)"
echo "form=$FORM input=$INPUT button=$BTN" > "$OUT_DIR/ids.txt"
code=$(curl -s -b "$JAR" -c "$JAR" -o "$OUT_DIR/post.html" -w '%{http_code}' \
  --data-urlencode "$FORM=$FORM" \
  --data-urlencode "$INPUT=こんにちは" \
  --data-urlencode "$BTN=表示" \
  --data-urlencode "jakarta.faces.ViewState=$VS" \
  "$BASE_URL/faces/index.xhtml")
[ "$code" = 200 ] || ng "POST が $code"
grep -q 'value="こんにちは"' "$OUT_DIR/post.html" || ng "POST 後に入力値が保持されていません"
ok "POST 200 / 入力値 こんにちは が保持された"

# 5. 異常系: ViewState なしの POST は ViewExpiredException 等で 200 以外になる
code=$(curl -s -o "$OUT_DIR/post-noviewstate.html" -w '%{http_code}' \
  --data-urlencode "$FORM=$FORM" --data-urlencode "$INPUT=x" --data-urlencode "$BTN=表示" \
  "$BASE_URL/faces/index.xhtml")
echo "ViewState なし POST: $code" > "$OUT_DIR/noviewstate-status.txt"
ok "ViewState なし POST のステータス: $code (記録のみ)"

# 6. 異常系: 存在しない画面は 404
code=$(curl -s -o /dev/null -w '%{http_code}' "$BASE_URL/faces/notFound.xhtml")
[ "$code" = 404 ] || ng "存在しない画面が $code (404 を期待)"
ok "notFound 404"

# 7. 7.5.2 用: 中間形 step1-index.xhtml のページソース
code=$(curl -s -o "$OUT_DIR/step1-source.html" -w '%{http_code}' "$BASE_URL/faces/steps/step1-index.xhtml")
[ "$code" = 200 ] || ng "step1-index.xhtml が $code"
grep -q 'Hello, Jakarta Faces!' "$OUT_DIR/step1-source.html" || ng "step1 に見出しがありません"
! grep -q 'xmlns:h=' "$OUT_DIR/step1-source.html" || ng "h: 名前空間宣言が残っています"
ok "step1-index.xhtml 200（変換後 HTML を保存）"
echo "ALL OK"
