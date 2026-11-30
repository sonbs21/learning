#!/usr/bin/env bash
# Tự chấm Mốc 6. Script TỰ khởi động và tắt server (đừng chạy server ở terminal khác).
# CẢNH BÁO: script xoá thư mục ./data (database thử nghiệm) để bắt đầu từ trạng thái sạch.
#   cd shop && bash kiem-tra-6.sh
cd "$(dirname "$0")" || exit 1
BASE="${BASE:-http://localhost:8080}"
LOG=./target/kiem-tra-6.log
PID=""
# Máy chấm đặt khoá riêng qua biến môi trường: app phải dùng đúng khoá này để ký token
export SHOP_JWT_SECRET="khoa-cua-may-cham-moc-6-dai-hon-32-byte-nhe"

start() {
  mkdir -p target
  setsid mvn -o -q spring-boot:run -Dspring-boot.run.arguments=--spring.jpa.show-sql=true > "$LOG" 2>&1 &
  PID=$!
  for _ in $(seq 1 90); do
    curl -s -o /dev/null "$BASE" && return 0
    kill -0 "$PID" 2>/dev/null || break
    sleep 1
  done
  echo "Server không khởi động được. 30 dòng cuối của log ($LOG):"; tail -30 "$LOG"; stop; exit 1
}
stop() {
  [ -n "$PID" ] && kill -- -"$PID" 2>/dev/null
  PID=""
  for _ in $(seq 1 20); do curl -s -o /dev/null "$BASE" || return 0; sleep 0.5; done
}
trap stop EXIT

ok()  { pass=$((pass + 1)); n=$((n + 1)); printf '  \e[32m✔\e[0m %s\n' "$1"; }
bad() { n=$((n + 1)); printf '  \e[31m✘\e[0m %s\n' "$1"; [ -n "$2" ] && printf '       %s\n' "$2"; }
pass=0; n=0

# Ai đang gọi: as <nhãn> <token>   ("-" = không gửi token)
WHO="khách lạ"; TOKEN=""
as() { WHO=$1; TOKEN=$2; [ "$TOKEN" = "-" ] && TOKEN=""; }

# check <method> <path> <body hoặc -> <status> <chuỗi phải có...> ; chuỗi bắt đầu bằng ! = KHÔNG được có
check() {
  local method=$1 path=$2 body=$3 want=$4; shift 4
  local args=(-s -w $'\n%{http_code}' -X "$method" "$BASE$path")
  [ "$body" != "-" ] && args+=(-H 'Content-Type: application/json' -d "$body")
  [ -n "$TOKEN" ] && args+=(-H "Authorization: Bearer $TOKEN")
  local resp status text good=1 s
  resp=$(curl "${args[@]}"); status=${resp##*$'\n'}; text=${resp%$'\n'*}
  [ "$status" = "$want" ] || good=0
  for s in "$@"; do
    if [[ "$s" == !* ]]; then [[ "$text" == *"${s:1}"* ]] && good=0; else [[ "$text" == *"$s"* ]] || good=0; fi
  done
  local label="[$WHO] $method $path ${body/#-/}"
  if [ $good = 1 ]; then ok "$label → $status"
  else bad "$label" "mong đợi: $want $*  |  nhận được: $status ${text:0:200}"; fi
}

# token <user:pass> : in ra token, hoặc chuỗi rỗng nếu không lấy được
token() {
  curl -s -u "$1" -X POST "$BASE/auth/token" | sed -n 's/.*"token" *: *"\([^"]*\)".*/\1/p'
}
payload() {   # giải mã phần giữa của JWT
  local p; p=$(cut -d. -f2 <<< "$1" | tr '_-' '/+')
  while [ $(( ${#p} % 4 )) -ne 0 ]; do p="$p="; done
  base64 -d <<< "$p" 2>/dev/null
}

if curl -s -o /dev/null "$BASE"; then
  echo "Cổng 8080 đang bận. Tắt server đang chạy (Ctrl+C) rồi chạy lại script."; exit 1
fi
mkdir -p target

echo "== Phần 1: test tự động"
rm -rf ./data
if mvn -o -q test > target/kiem-tra-6-test.log 2>&1; then ok "mvn test: mọi test đều xanh"
else bad "mvn test có test trượt hoặc lỗi" "xem target/kiem-tra-6-test.log (tìm dòng 'Tests run' và 'FAIL')"; fi
[ -e ./data ] && bad "Test đã tạo thư mục ./data (đang ghi vào database dev)" || ok "Test không đụng tới database dev (./data)"
tests=$(grep -rhs "@Test" src/test/java | wc -l)
[ "$tests" -ge 8 ] && ok "Có $tests test (cần ≥ 8)" || bad "Có $tests test (cần ≥ 8)"
grep -rqs "jwt()" src/test/java && ok "Test giả lập người dùng bằng jwt() (bài 44)" || bad "Chưa có test nào dùng jwt() (bài 44)"

echo
echo "== Phần 2: đăng nhập và token"
rm -rf ./data
start
as "khách lạ" -
check GET  /products -                                      200 '"Áo thun"'
check POST /auth/token -                                    401
KHACH=$(token khach:khach123); QUANLY=$(token quanly:quanly123)
[ -n "$KHACH" ] && ok "POST /auth/token với khach:khach123 trả về token" || bad "POST /auth/token với khach:khach123 không trả về {\"token\":\"...\"}"
[ -n "$QUANLY" ] && ok "POST /auth/token với quanly:quanly123 trả về token" || bad "POST /auth/token với quanly:quanly123 không trả về {\"token\":\"...\"}"
P=$(payload "$KHACH")
if [[ "$P" == *'"sub":"khach"'* && "$P" == *'"exp":'* && "$P" == *'USER'* && "$P" != *'ADMIN'* ]]; then
  ok "Token của khach có sub=khach, exp, scope USER (không có ADMIN)"
else bad "Payload token của khach chưa đúng" "nhận được: ${P:0:200}"; fi
P=$(payload "$QUANLY")
[[ "$P" == *'ADMIN'* ]] && ok "Token của quanly có scope ADMIN" || bad "Token của quanly thiếu ADMIN" "nhận được: ${P:0:200}"
[ "$(token khach:sai)" = "" ] && ok "Sai mật khẩu thì không có token" || bad "Sai mật khẩu vẫn nhận được token"
if python3 - "$KHACH" <<'PY' 2>/dev/null
import sys, os, base64, hmac, hashlib
h, p, s = sys.argv[1].split('.')
mac = hmac.new(os.environ['SHOP_JWT_SECRET'].encode(), (h + '.' + p).encode(), hashlib.sha256).digest()
sys.exit(0 if base64.urlsafe_b64encode(mac).decode().rstrip('=') == s else 1)
PY
then ok "Token được ký bằng khoá trong biến môi trường SHOP_JWT_SECRET"
else bad "Token KHÔNG được ký bằng SHOP_JWT_SECRET" "khoá đang viết cứng trong code Java? Đọc nó qua @Value(\"\${shop.jwt.secret}\") như bài 43"; fi

echo
echo "== Phần 3: ai được làm gì"
as "khách lạ" -
check POST /products '{"name":"Ví","price":200000,"stock":3}'   401
check POST /orders '{"items":[{"productId":3,"quantity":1}]}'   401
as khach "$KHACH"
check POST /products '{"name":"Ví","price":200000,"stock":3}'   403
check PUT  /products/1 '{"name":"Áo thun","price":1,"stock":10}' 403
check DELETE /products/2 -                                      403
as quanly "$QUANLY"
check POST /products '{"name":"Ví","price":200000,"stock":3}'   201 '"id":4' '"stock":3'
check PUT  /products/4 '{"name":"Ví da","price":250000,"stock":3}' 200 '"name":"Ví da"'
check DELETE /products/4 -                                      204
as khach "$KHACH"
check POST /orders '{"items":[{"productId":1,"quantity":2},{"productId":3,"quantity":1}]}' 201 '"id":1' '"total":420000'
check POST /orders '{"items":[]}'                               400 '"fields":{'
check POST /orders '{"items":[{"productId":2,"quantity":5},{"productId":2,"quantity":1}]}' 409 '"error":"'
as quanly "$QUANLY"
check POST /orders '{"items":[{"productId":3,"quantity":2}]}'   201 '"id":2'
check DELETE /products/1 -                                      409 '"error":"'

echo
echo "== Phần 4: mỗi người chỉ thấy đơn của mình"
as khach "$KHACH"
check GET  /orders -                                            200 '"id":1' '!"id":2,' '"totalElements":1'
check GET  /orders/1 -                                          200 '"total":420000'
check GET  /orders/2 -                                          404 '"error":"'
as quanly "$QUANLY"
check GET  /orders -                                            200 '"id":2' '"totalElements":1'
check GET  /orders/1 -                                          404 '"error":"'

echo
echo "== Phần 5: token giả, token rác"
FAKE=$(python3 - "$KHACH" <<'PY' 2>/dev/null
import sys, base64, json
h, p, s = sys.argv[1].split('.')
d = json.loads(base64.urlsafe_b64decode(p + '=' * (-len(p) % 4)))
d['scope'] = 'USER ADMIN'
print(h + '.' + base64.urlsafe_b64encode(json.dumps(d, separators=(',', ':')).encode()).decode().rstrip('=') + '.' + s)
PY
)
as "kẻ gian (sửa scope)" "${FAKE:-x.y.z}"
check DELETE /products/2 -                                      401
as "kẻ gian (token rác)" "abc.def.ghi"
check GET  /orders -                                            401
stop

echo
echo "== Phần 6: đọc code"
grep -rqs "oauth2ResourceServer" src/main/java && ok "Có .oauth2ResourceServer(...) (bài 43)" || bad "Chưa cấu hình .oauth2ResourceServer(...) (bài 43)"
grep -rqs "{noop}" src/main && bad "Còn mật khẩu {noop} (không băm) trong code" || ok "Không có mật khẩu {noop}"

echo
echo "Kết quả: $pass/$n đạt."
if [ $pass = $n ]; then echo "Hoàn thành Mốc 6! Báo teacher để được review code."
else echo "Chưa đạt. Log server ở $LOG"; exit 1; fi
