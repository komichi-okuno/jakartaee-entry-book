#!/usr/bin/env bash
# 使い方: BASE_URL=http://wildfly:8080/v3-ch01-faces-template bash verify/verify-faces-template.sh
set -euo pipefail
: "${BASE_URL:?BASE_URL を指定してください}"
OUT_DIR="${OUT_DIR:-$(mktemp -d)}"
mkdir -p "$OUT_DIR"
ng() { echo "NG: $*" >&2; exit 1; }
ok() { echo "OK: $*"; }
JAR="$OUT_DIR/cookies.txt"; : > "$JAR"
URL="$BASE_URL/faces/user.xhtml"

code=$(curl -s -c "$JAR" -o "$OUT_DIR/user.html" -w '%{http_code}' "$URL")
[ "$code" = 200 ] || ng "user.xhtml が $code"
grep -q '業務システム ヘッダー' "$OUT_DIR/user.html" || ng "ヘッダーがありません"
grep -q '業務システム フッター' "$OUT_DIR/user.html" || ng "フッターがありません"
grep -q '<div class="content">' "$OUT_DIR/user.html" || ng "テンプレートの content がありません"
ok "テンプレート適用（header/content/footer）"

# post <name> <birthDate> <outfile>: 毎回 GET して ViewState を取り直して POST
post() {
  local name="$1" birth="$2" out="$3" html="$OUT_DIR/get-tmp.html"
  curl -s -b "$JAR" -c "$JAR" -o "$html" "$URL"
  local vs
  vs=$(grep -o 'name="jakarta.faces.ViewState"[^>]*value="[^"]*"' "$html" | sed 's/.*value="//; s/"$//' | head -1)
  [ -n "$vs" ] || ng "ViewState を抽出できません"
  curl -s -b "$JAR" -c "$JAR" -o "$out" -w '%{http_code}' \
    --data-urlencode "userForm=userForm" \
    --data-urlencode "userForm:name=$name" \
    --data-urlencode "userForm:birthDate=$birth" \
    --data-urlencode "userForm:submit=登録" \
    --data-urlencode "jakarta.faces.ViewState=$vs" "$URL"
}

# 正常系
code=$(post "山田太郎" "2024-01-31" "$OUT_DIR/post-ok.html")
[ "$code" = 200 ] || ng "正常 POST が $code"
grep -q '登録しました: 山田太郎 (2024-01-31)' "$OUT_DIR/post-ok.html" || ng "登録結果が表示されません"
ok "正常入力で登録成功"

# 異常系: 名前が空（@NotNull）
post "" "2024-01-31" "$OUT_DIR/post-invalid-empty.html" >/dev/null
grep -q '登録しました' "$OUT_DIR/post-invalid-empty.html" && ng "空の名前が受理されました"
grep -q 'userForm:messages' "$OUT_DIR/post-invalid-empty.html" || true
grep -qE '<ul id="userForm:messages"' "$OUT_DIR/post-invalid-empty.html" || ng "空の名前でエラーメッセージが出ません"
ok "invalid: 空の名前を reject（メッセージ表示）"

# 異常系: 21 文字（@Size）
post "$(printf 'a%.0s' $(seq 1 21))" "2024-01-31" "$OUT_DIR/post-invalid-long.html" >/dev/null
grep -q '登録しました' "$OUT_DIR/post-invalid-long.html" && ng "21 文字の名前が受理されました"
grep -qE '<ul id="userForm:messages"' "$OUT_DIR/post-invalid-long.html" || ng "21 文字でエラーメッセージが出ません"
ok "invalid: 21 文字の名前を reject"

# 異常系: 不正な日付（Converter）
post "山田太郎" "2024/01/31" "$OUT_DIR/post-invalid-date.html" >/dev/null
grep -q '登録しました' "$OUT_DIR/post-invalid-date.html" && ng "不正な日付が受理されました"
grep -q 'yyyy-MM-dd 形式で入力してください' "$OUT_DIR/post-invalid-date.html" || ng "Converter のメッセージが出ません"
ok "invalid: 不正な日付を reject"
echo "ALL OK"
