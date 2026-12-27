#!/usr/bin/env bash
# Tự chấm Mốc 2. Script TỰ khởi động và tắt server (đừng chạy server ở terminal khác).
# CẢNH BÁO: script xoá thư mục ./data (database thử nghiệm) để bắt đầu từ trạng thái sạch.
#   cd shop && bash kiem-tra-2.sh
cd "$(dirname "$0")" || exit 1
BASE="${BASE:-http://localhost:8080}"
LOG=./target/kiem-tra-2.log
PID=""

start() {
  mkdir -p target
  setsid mvn -o -q spring-boot:run > "$LOG" 2>&1 &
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
  for _ in $(seq 1 20); do curl -s -o /dev/null "$BASE" || return 0; sleep 0.5; done
}
trap stop EXIT

if curl -s -o /dev/null "$BASE"; then
  echo "Cổng 8080 đang bận. Tắt server đang chạy (Ctrl+C) rồi chạy lại script."; exit 1
fi

echo "== Lượt 1: database trống → chạy lại 20 mục của Mốc 1"
rm -rf ./data
start
bash ./kiem-tra.sh; first=$?
# Sửa sản phẩm 1 để lượt 2 phân biệt "dữ liệu còn" với "dữ liệu mẫu được nạp lại"
curl -s -o /dev/null -X PUT "$BASE/products/1" -H 'Content-Type: application/json' -d '{"name":"Áo thun đã sửa","price":160000}'
stop

echo
echo "== Lượt 2: khởi động lại → dữ liệu phải còn"
start
pass=0; n=0
keep() { # <path> <chuỗi phải có> <chuỗi KHÔNG được có, hoặc ''> <mô tả>
  local body; body=$(curl -s "$BASE$1"); n=$((n + 1))
  if [[ "$body" == *"$2"* ]] && { [ -z "$3" ] || [[ "$body" != *"$3"* ]]; }; then
    pass=$((pass + 1)); printf '  \e[32m✔\e[0m %s\n' "$4"
  else
    printf '  \e[31m✘\e[0m %s\n       nhận được: %s\n' "$4" "${body:0:160}"
  fi
}
keep /orders/1   '"productName":"Quần jean"' ''        'Đơn hàng #1 còn sau khi khởi động lại'
keep /orders     '"id":2'                    ''        'Danh sách đơn còn đủ 2 đơn'
keep /products/1 '"name":"Áo thun đã sửa"'   ''        'Sản phẩm 1 đã sửa ở lượt 1 vẫn giữ tên mới'
keep /products   '"name":"Mũ lưỡi trai"'     '"id":4'  'Sản phẩm còn; sản phẩm 4 đã xoá không quay lại'
keep /products   '"id":3'                    '"id":5'  'Không nạp lại dữ liệu mẫu lần nữa (không có id 5)'
stop

echo
echo "Lượt 2: $pass/$n đạt."
if [ $first = 0 ] && [ $pass = $n ]; then echo "Hoàn thành Mốc 2! Báo teacher để được review code."; else echo "Chưa đạt. Log server ở $LOG"; exit 1; fi
