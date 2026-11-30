#!/bin/sh
# Bài 4: đo một GET phải chờ bao lâu khi Redis đang bận một lệnh chậm.
# Dùng container riêng "redis-cham" (bật DEBUG). Chạy: sh lab/l0004/cham.sh
docker rm -f redis-cham >/dev/null 2>&1
docker run -d --name redis-cham redis:8 redis-server --enable-debug-command yes >/dev/null
sleep 1
docker exec redis-cham sh -c '
do_get(){ s=$(date +%s%N); redis-cli GET key:1 >/dev/null; e=$(date +%s%N); echo "$1: GET mat $(( (e-s)/1000000 )) ms"; }
redis-cli DEBUG POPULATE 3000000 >/dev/null     # tạo 3 triệu key: key:0 .. key:2999999
echo "So key: $(redis-cli DBSIZE)"
do_get "1. Redis ranh       "
redis-cli DEBUG SLEEP 3 >/dev/null & sleep 0.3
do_get "2. Dang DEBUG SLEEP 3"
wait
redis-cli KEYS "*" >/dev/null & sleep 0.2
do_get "3. Dang KEYS *      "
wait
'
