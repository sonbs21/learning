#!/usr/bin/env bash
# Tự chấm Mốc 3. Script TỰ khởi động và tắt server (đừng chạy server ở terminal khác).
# CẢNH BÁO: script xoá thư mục ./data (database thử nghiệm) để bắt đầu từ trạng thái sạch.
#   cd shop && bash kiem-tra-3.sh
cd "$(dirname "$0")" || exit 1
BASE="${BASE:-http://localhost:8080}"
LOG=./target/kiem-tra-3.log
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

echo "== Phần 1: API cũ vẫn đúng (20 mục của Mốc 1)"
rm -rf ./data
start
bash ./kiem-tra.sh; first=$?

echo
echo "== Phần 2: lỗi có hình dạng thống nhất"
pass=0; n=0
# check <method> <path> <body hoặc -> <status> <chuỗi phải có...> ; chuỗi bắt đầu bằng ! = KHÔNG được có
check() {
  local method=$1 path=$2 body=$3 want=$4; shift 4
  local args=(-s -w $'\n%{http_code}' -X "$method" "$BASE$path")
  [ "$body" != "-" ] && args+=(-H 'Content-Type: application/json' -d "$body")
  local resp status text ok=1 s
  resp=$(curl "${args[@]}"); status=${resp##*$'\n'}; text=${resp%$'\n'*}
  n=$((n + 1))
  [ "$status" = "$want" ] || ok=0
  for s in "$@"; do
    if [[ "$s" == !* ]]; then [[ "$text" == *"${s:1}"* ]] && ok=0; else [[ "$text" == *"$s"* ]] || ok=0; fi
  done
  if [ $ok = 1 ]; then pass=$((pass + 1)); printf '  \e[32m✔\e[0m %-6s %s %s\n' "$method" "$path" "${body/#-/}"
  else printf '  \e[31m✘\e[0m %-6s %s %s\n       mong đợi: %s, body: %s\n       nhận được: %s %s\n' "$method" "$path" "${body/#-/}" "$want" "$*" "$status" "${text:0:200}"; fi
}
check POST /products '{"name":"","price":-5}'         400 '"error":"' '"fields":{' '"name":"' '"price":"'
check POST /products '{"name":"Mũ"}'                   400 '"fields":{' '"price":"' '!"name":"'
check PUT  /products/1 '{"name":"","price":1}'         400 '"fields":{' '"name":"'
check GET  /products/99 -                               404 '"error":"' '!timestamp'
check GET  /products/abc -                              400 '"error":"' '!For input string' '!timestamp'
check POST /orders '{"productId":1,"quantity":0}'      400 '"fields":{' '"quantity":"'
check POST /orders '{"quantity":1}'                    400 '"fields":{' '"productId":"'
check POST /orders '{"productId":99,"quantity":1}'     404 '"error":"' '!timestamp'
check GET  /orders/99 -                                 404 '"error":"' '!timestamp'
stop

echo
echo "== Phần 3: đọc code"
code_ok=1
if grep -n -E '\b(try|catch)\b' src/main/java/dev/shop/*Controller.java 2>/dev/null | grep -v GlobalExceptionHandler; then
  printf '  \e[31m✘\e[0m Controller vẫn còn try/catch (các dòng ở trên)\n'; code_ok=0
else printf '  \e[32m✔\e[0m Không controller nào có try/catch\n'; fi
if grep -rn -E '@ExceptionHandler\((IllegalArgumentException|RuntimeException|Exception)\.class' src/main/java >/dev/null; then
  printf '  \e[31m✘\e[0m Advice đang bắt exception chung của Java (bài 21: dễ bắt nhầm). Dùng exception riêng.\n'; code_ok=0
else printf '  \e[32m✔\e[0m Advice chỉ bắt exception riêng / exception của Spring\n'; fi

echo
echo "Phần 2: $pass/$n đạt."
if [ $first = 0 ] && [ $pass = $n ] && [ $code_ok = 1 ]; then echo "Hoàn thành Mốc 3! Báo teacher để được review code."
else echo "Chưa đạt. Log server ở $LOG"; exit 1; fi
