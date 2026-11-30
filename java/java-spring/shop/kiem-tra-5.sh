#!/usr/bin/env bash
# Tự chấm Mốc 5. Script TỰ khởi động và tắt server (đừng chạy server ở terminal khác).
# CẢNH BÁO: script xoá thư mục ./data (database thử nghiệm) để bắt đầu từ trạng thái sạch.
#   cd shop && bash kiem-tra-5.sh
cd "$(dirname "$0")" || exit 1
BASE="${BASE:-http://localhost:8080}"
LOG=./target/kiem-tra-5.log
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
  else bad "$method $path ${body/#-/}" "mong đợi: $want, body: $*  |  nhận được: $status ${text:0:220}"; fi
}

if curl -s -o /dev/null "$BASE"; then
  echo "Cổng 8080 đang bận. Tắt server đang chạy (Ctrl+C) rồi chạy lại script."; exit 1
fi
mkdir -p target

echo "== Phần 1: test tự động"
rm -rf ./data
if mvn -o -q test > target/kiem-tra-5-test.log 2>&1; then ok "mvn test: mọi test đều xanh"
else bad "mvn test có test trượt hoặc lỗi" "xem target/kiem-tra-5-test.log (tìm dòng 'Tests run' và 'FAIL')"; fi
[ -e ./data ] && bad "Test đã tạo thư mục ./data (đang ghi vào database dev)" || ok "Test không đụng tới database dev (./data)"
grep -rqs "@WebMvcTest" src/test/java && ok "Có test @WebMvcTest" || bad "Chưa có test @WebMvcTest"
grep -rqs "@SpringBootTest" src/test/java && ok "Có test @SpringBootTest" || bad "Chưa có test @SpringBootTest"
tests=$(grep -rhs "@Test" src/test/java | wc -l)
[ "$tests" -ge 6 ] && ok "Có $tests test (cần ≥ 6)" || bad "Có $tests test (cần ≥ 6)"

echo
echo "== Phần 2: sản phẩm có tồn kho, giỏ hàng nhiều dòng"
rm -rf ./data
start
check GET  /products/1 -                                    200 '"name":"Áo thun"' '"stock":10'
check GET  '/products?maxPrice=200000' -                    200 '"Mũ lưỡi trai"' '!Quần jean'
check POST /products '{"name":"","price":-5,"stock":-1}'    400 '"fields":{' '"stock":"'
check POST /orders '{"items":[{"productId":1,"quantity":2},{"productId":3,"quantity":1}]}' 201 \
      '"productName":"Áo thun"' '"lineTotal":300000' '"subtotal":390000' '"shippingFee":30000' '"total":420000'
check GET  /products/1 -                                    200 '"stock":8'
check GET  /products/3 -                                    200 '"stock":19'
check POST /orders '{"items":[{"productId":2,"quantity":5}]}' 201 '"shippingFee":0' '"total":2250000'
check POST /orders '{"items":[{"productId":1,"quantity":1},{"productId":2,"quantity":1}]}' 409 '"error":"' '!timestamp'
check GET  /products/1 -                                    200 '"stock":8'
check POST /orders '{"items":[]}'                           400 '"fields":{' '"items":"'
check POST /orders '{"items":[{"productId":1,"quantity":6}]}' 400 '"fields":{'
check POST /orders '{"items":[{"productId":99,"quantity":1}]}' 404 '"error":"'
check POST /orders '{"quantity":1}'                         400 '"fields":{'
check PUT  /products/1 '{"name":"Áo thun","price":200000,"stock":8}' 200 '"price":200000'
check GET  /orders/1 -                                      200 '"price":150000' '"lineTotal":300000' '"total":420000'
check DELETE /products/1 -                                  409 '"error":"'
check GET  /orders/99 -                                     404 '"error":"'

echo
echo "== Phần 3: phân trang và số câu SQL"
check POST /orders '{"items":[{"productId":3,"quantity":1}]}' 201
check POST /orders '{"items":[{"productId":3,"quantity":2},{"productId":1,"quantity":1}]}' 201
check GET  '/orders?page=0&size=2&sort=id,desc' -           200 '"content":[{"id":4' '"page":{' '"totalElements":4' '"totalPages":2'
before=$(wc -l < "$LOG")
check GET  '/orders?size=10' -                              200 '"id":1' '"id":4'
sleep 1
after=$(tail -n +"$((before + 1))" "$LOG")
selects=$(grep -c "^Hibernate: select" <<< "$after")
if grep -q "HHH90003004" <<< "$after"; then
  bad "Log có HHH90003004: Hibernate phân trang trong bộ nhớ (tải mọi đơn rồi mới cắt trang)" "đừng join fetch / @EntityGraph danh sách items cùng Pageable, xem gợi ý ④"
elif [ "$selects" -le 3 ]; then ok "GET /orders?size=10 (4 đơn) tốn $selects câu select (cần ≤ 3, không N+1)"
else bad "GET /orders?size=10 (4 đơn) tốn $selects câu select (cần ≤ 3)" "các câu SQL: $(grep '^Hibernate: select' <<< "$after" | cut -c1-80 | tr '\n' '|')"; fi
stop

echo
echo "== Phần 4: đọc code"
grep -qs "@ManyToOne" src/main/java/dev/shop/OrderItem.java && ok "OrderItem có @ManyToOne" || bad "Chưa có OrderItem.java với @ManyToOne"
grep -qsE "@OneToMany\(.*mappedBy" src/main/java/dev/shop/Order.java && ok "Order có @OneToMany(mappedBy = …)" || bad "Order.java chưa có @OneToMany(mappedBy = …) (bài 33)"
grep -qs "@Transactional" src/main/java/dev/shop/OrderService.java && ok "OrderService có @Transactional" || bad "OrderService chưa có @Transactional (bài 30)"

echo
echo "Kết quả: $pass/$n đạt."
if [ $pass = $n ]; then echo "Hoàn thành Mốc 5! Báo teacher để được review code."
else echo "Chưa đạt. Log server ở $LOG"; exit 1; fi
