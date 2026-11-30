#!/usr/bin/env bash
# Tự chấm Mốc 4. Script TỰ khởi động và tắt server (đừng chạy server ở terminal khác).
# CẢNH BÁO: script xoá thư mục ./data (database thử nghiệm) để bắt đầu từ trạng thái sạch.
#   cd shop && bash kiem-tra-4.sh
cd "$(dirname "$0")" || exit 1
BASE="${BASE:-http://localhost:8080}"
LOG=./target/kiem-tra-4.log
PID=""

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

# check <method> <path> <body hoặc -> <status> <chuỗi phải có...> ; chuỗi bắt đầu bằng ! = KHÔNG được có
check() {
  local method=$1 path=$2 body=$3 want=$4; shift 4
  local args=(-s -w $'\n%{http_code}' -X "$method" "$BASE$path")
  [ "$body" != "-" ] && args+=(-H 'Content-Type: application/json' -d "$body")
  local resp status text good=1 s
  resp=$(curl "${args[@]}"); status=${resp##*$'\n'}; text=${resp%$'\n'*}
  [ "$status" = "$want" ] || good=0
  for s in "$@"; do
    if [[ "$s" == !* ]]; then [[ "$text" == *"${s:1}"* ]] && good=0; else [[ "$text" == *"$s"* ]] || good=0; fi
  done
  if [ $good = 1 ]; then ok "$method $path ${body/#-/}"
  else bad "$method $path ${body/#-/}" "mong đợi: $want, body: $*  |  nhận được: $status ${text:0:200}"; fi
}

if curl -s -o /dev/null "$BASE"; then
  echo "Cổng 8080 đang bận. Tắt server đang chạy (Ctrl+C) rồi chạy lại script."; exit 1
fi
mkdir -p target

echo "== Phần 1: test tự động"
rm -rf ./data
if mvn -o -q test > target/kiem-tra-4-test.log 2>&1; then ok "mvn test: mọi test đều xanh"
else bad "mvn test có test trượt hoặc lỗi" "xem target/kiem-tra-4-test.log (tìm dòng 'Tests run' và 'FAIL')"; fi
if [ -e ./data ]; then bad "Test đã tạo thư mục ./data (đang ghi vào database dev)" "cho @SpringBootTest dùng H2 trong RAM, xem gợi ý ④"
else ok "Test không đụng tới database dev (./data)"; fi
grep -rqs "@WebMvcTest" src/test/java && ok "Có test @WebMvcTest" || bad "Chưa có test @WebMvcTest"
grep -rqs "@SpringBootTest" src/test/java && ok "Có test @SpringBootTest" || bad "Chưa có test @SpringBootTest"
tests=$(grep -rhs "@Test" src/test/java | wc -l)
[ "$tests" -ge 5 ] && ok "Có $tests test (cần ≥ 5)" || bad "Có $tests test (cần ≥ 5)"

echo
echo "== Phần 2: Mốc 3 vẫn đạt (chạy kiem-tra-3.sh, log ở target/kiem-tra-4-moc3.log)"
if bash ./kiem-tra-3.sh > target/kiem-tra-4-moc3.log 2>&1; then ok "kiem-tra-3.sh đạt hết"
else bad "kiem-tra-3.sh chưa đạt" "chạy riêng 'bash kiem-tra-3.sh' để xem mục nào hỏng"; fi

echo
echo "== Phần 3: quan hệ, 409 và N+1"
rm -rf ./data
start
bash ./kiem-tra.sh > /dev/null   # đưa dữ liệu về trạng thái đã biết: đơn 1 → sản phẩm 2, đơn 2 → sản phẩm 3
check DELETE /products/2 -                                     409 '"error":"' '!timestamp'
check GET    /products/2 -                                     200 '"name":"Quần jean"'
check PUT    /products/2 '{"name":"Quần jean xanh","price":460000}' 200
check GET    /orders/1   -                                     200 '"productId":2' '"productName":"Quần jean xanh"' '"total":900000'
check POST   /products   '{"name":"Tất","price":20000}'        201 '"id":5'
check DELETE /products/5 -                                     204
check POST   /orders     '{"productId":1,"quantity":1}'        201 '"productName":"Áo thun"'
before=$(wc -l < "$LOG")
check GET    /orders     -                                     200 '"id":3' '"productName":"Quần jean xanh"'
sleep 1
selects=$(tail -n +"$((before + 1))" "$LOG" | grep -c "^Hibernate: select")
if [ "$selects" = 1 ]; then ok "GET /orders (3 đơn, 3 sản phẩm) chỉ tốn 1 câu select"
else bad "GET /orders tốn $selects câu select (cần đúng 1, bài 25)" "các câu SQL: $(tail -n +"$((before + 1))" "$LOG" | grep '^Hibernate: select' | cut -c1-90 | tr '\n' '|')"; fi
stop

echo
echo "== Phần 4: đọc code"
if grep -qs "@ManyToOne" src/main/java/dev/shop/Order.java; then ok "Order có @ManyToOne"
else bad "Order.java chưa có @ManyToOne"; fi
if grep -qsE "private +String +productName" src/main/java/dev/shop/Order.java; then
  bad "Order vẫn lưu riêng productName (tên phải lấy từ sản phẩm, bài 24)"
else ok "Order không chép tên sản phẩm vào cột riêng"; fi

echo
echo "Kết quả: $pass/$n đạt."
if [ $pass = $n ]; then echo "Hoàn thành Mốc 4! Báo teacher để được review code."
else echo "Chưa đạt. Log server ở $LOG"; exit 1; fi
