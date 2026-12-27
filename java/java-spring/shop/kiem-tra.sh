#!/usr/bin/env bash
# Tự chấm Mốc 1. Cách dùng (server phải VỪA khởi động, dữ liệu mẫu còn nguyên):
#   Terminal 1:  mvn -o -q spring-boot:run
#   Terminal 2:  bash kiem-tra.sh
BASE="${BASE:-http://localhost:8080}"
pass=0; fail=0; n=0

# check <method> <path> <body hoặc -> <status mong đợi> [chuỗi phải có] [chuỗi KHÔNG được có]
check() {
  local method=$1 path=$2 body=$3 want=$4 has=$5 hasnot=$6
  local args=(-s -w $'\n%{http_code}' -X "$method" "$BASE$path")
  [ "$body" != "-" ] && args+=(-H 'Content-Type: application/json' -d "$body")
  local resp status text ok=1
  resp=$(curl "${args[@]}")
  status=${resp##*$'\n'}; text=${resp%$'\n'*}
  n=$((n + 1))
  [ "$status" = "$want" ] || ok=0
  [ -n "$has" ] && [[ "$text" != *"$has"* ]] && ok=0
  [ -n "$hasnot" ] && [[ "$text" == *"$hasnot"* ]] && ok=0
  if [ $ok = 1 ]; then
    pass=$((pass + 1)); printf '  \e[32m✔\e[0m %02d %-7s %s\n' $n "$method" "$path"
  else
    fail=$((fail + 1)); printf '  \e[31m✘\e[0m %02d %-7s %s %s\n' $n "$method" "$path" "${body/#-/}"
    printf '       mong đợi: %s' "$want"; [ -n "$has" ] && printf ', body có: %s' "$has"
    [ -n "$hasnot" ] && printf ', body KHÔNG có: %s' "$hasnot"
    printf '\n       nhận được: %s %s\n' "$status" "${text:0:160}"
  fi
}

if ! curl -s -o /dev/null "$BASE"; then
  echo "Không kết nối được $BASE. Server đã chạy chưa? (mvn -o -q spring-boot:run)"; exit 1
fi

echo "Phần A · Cấu hình cửa hàng"
check GET /shop - 200 '"freeShippingFrom":500000'

echo "Phần B · Sản phẩm"
check GET    /products                  - 200 '"name":"Mũ lưỡi trai"'
check GET    '/products?maxPrice=200000' - 200 '"name":"Áo thun"' 'Quần jean'
check GET    /products/2                - 200 '"name":"Quần jean"'
check GET    /products/99               - 404
check POST   /products '{"name":"Giày","price":900000}' 201 '"id":4'
check POST   /products '{"name":"Mũ","price":-5}'       400
check POST   /products '{"name":"   ","price":5}'       400
check PUT    /products/4 '{"name":"Giày thể thao","price":850000}' 200 '"price":850000'
check PUT    /products/99 '{"name":"X","price":1}'      404
check DELETE /products/4                - 204
check DELETE /products/4                - 404

echo "Phần C · Đơn hàng"
check POST /orders '{"productId":2,"quantity":2}'  201 '"total":900000' '"shippingFee":30000'
check POST /orders '{"productId":3,"quantity":1}'  201 '"total":120000'
check POST /orders '{"productId":99,"quantity":1}' 404
check POST /orders '{"productId":1,"quantity":0}'  400
check POST /orders '{"productId":1,"quantity":6}'  400
check GET  /orders/1                     - 200 '"productName":"Quần jean"'
check GET  /orders/99                    - 404
check GET  /orders                       - 200 '"id":2'

echo
echo "Kết quả: $pass/$n đạt."
[ $fail = 0 ] && echo "Hoàn thành Mốc 1! Báo teacher để được review code." || echo "Sửa các mục ✘ rồi KHỞI ĐỘNG LẠI server trước khi chạy lại (dữ liệu phải về trạng thái đầu)."
[ $fail = 0 ]
