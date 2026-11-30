#!/bin/sh
# Bài 3: 2 client cùng tăng "stock" 500 lần. Chạy: sh lab/l0003/race.sh (cần container redis-hoc đang chạy)
docker exec redis-hoc sh -c '
redis-cli SET stock 0 >/dev/null
worker(){ i=0; while [ $i -lt 500 ]; do v=$(redis-cli GET stock); redis-cli SET stock $((v+1)) >/dev/null; i=$((i+1)); done; }
worker & worker & wait
echo "GET+SET, 2 client x 500 lan: $(redis-cli GET stock)"
redis-cli SET stock 0 >/dev/null
w2(){ i=0; while [ $i -lt 500 ]; do redis-cli INCR stock >/dev/null; i=$((i+1)); done; }
w2 & w2 & wait
echo "INCR,    2 client x 500 lan: $(redis-cli GET stock)"
'
