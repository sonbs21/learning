#!/usr/bin/env bash
# Tự chấm Mốc 7: shop chạy trên PostgreSQL, schema do Flyway quản lý, test dùng Testcontainers.
# Script tự bật một PostgreSQL riêng (container tạm, xoá khi xong), rồi chạy lại toàn bộ kiem-tra-6.sh trên đó.
# Cần Docker. Tắt server của bạn trước.
#   cd shop && bash kiem-tra-7.sh
cd "$(dirname "$0")" || exit 1
PG="shop-kiem-tra-7-$$"

ok()  { pass=$((pass + 1)); n=$((n + 1)); printf '  \e[32m✔\e[0m %s\n' "$1"; }
bad() { n=$((n + 1)); printf '  \e[31m✘\e[0m %s\n' "$1"; [ -n "$2" ] && printf '       %s\n' "$2"; }
pass=0; n=0
cleanup() { docker rm -f "$PG" > /dev/null 2>&1; }
trap cleanup EXIT

if ! docker info > /dev/null 2>&1; then echo "Không gọi được Docker. Bật Docker rồi chạy lại."; exit 1; fi
[ -f kiem-tra-6.sh ] || { echo "Thiếu kiem-tra-6.sh (máy chấm Mốc 6)."; exit 1; }

echo "== Phần A: đọc code"
POM=pom.xml; PROPS=src/main/resources/application.properties
ls src/main/resources/db/migration/V1__*.sql > /dev/null 2>&1 && ok "Có migration db/migration/V1__….sql" || bad "Chưa có src/main/resources/db/migration/V1__….sql (bài 46)"
grep -qs "flyway-database-postgresql" $POM && ok "pom.xml có flyway-database-postgresql" || bad "pom.xml thiếu flyway-database-postgresql (bài 47)"
grep -qsE "^spring.jpa.hibernate.ddl-auto=validate" $PROPS && ok "ddl-auto=validate (Flyway tạo bảng, Hibernate chỉ kiểm tra)" || bad "application.properties chưa có spring.jpa.hibernate.ddl-auto=validate (bài 46)"
grep -qsE "^spring.datasource.url=jdbc:postgresql:" $PROPS && ok "Datasource mặc định là PostgreSQL" || bad "spring.datasource.url chưa trỏ tới jdbc:postgresql:… (bài 47)"
if grep -qsE "^spring.datasource.password=.+" $PROPS && ! grep -qsE '^spring.datasource.password=\$\{' $PROPS; then
  bad "Mật khẩu database viết thẳng trong application.properties" "dùng spring.datasource.password=\${DB_PASSWORD} (bài 47)"
else ok "Mật khẩu database không viết thẳng trong file"; fi
grep -rqs "@ServiceConnection" src/test/java && ok "Có test dùng Testcontainers + @ServiceConnection (bài 49)" || bad "Chưa có test nào dùng @ServiceConnection (bài 49)"
if grep -qs "<artifactId>h2</artifactId>" $POM; then bad "pom.xml vẫn còn H2" "test chạy trên Testcontainers, app chạy trên PostgreSQL: bỏ H2"; else ok "Đã bỏ H2"; fi

echo
echo "== Phần B: bật PostgreSQL tạm cho máy chấm"
docker run -d --name "$PG" -e POSTGRES_USER=shop -e POSTGRES_PASSWORD=maycham7 -e POSTGRES_DB=shop \
       -p 127.0.0.1::5432 postgres:16-alpine > /dev/null || { echo "Không tạo được container PostgreSQL."; exit 1; }
for _ in $(seq 1 60); do docker exec "$PG" psql -U shop -d shop -tc "select 1" > /dev/null 2>&1 && break; sleep 1; done
PORT=$(docker port "$PG" 5432/tcp | head -1 | sed 's/.*://')
echo "  PostgreSQL tạm ở cổng $PORT"
# Biến môi trường ghi đè application.properties (Mốc 6), nên app của bạn sẽ dùng database này
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:$PORT/shop"
export SPRING_DATASOURCE_USERNAME=shop SPRING_DATASOURCE_PASSWORD=maycham7 DB_PASSWORD=maycham7

echo
echo "== Phần C: chạy lại toàn bộ kiem-tra-6.sh trên PostgreSQL"
OUT=$(bash kiem-tra-6.sh 2>&1); echo "$OUT" | sed 's/^/  │ /'
R=$(sed 's/\x1b\[[0-9;]*m//g' <<< "$OUT" | grep -o "Kết quả: [0-9]*/[0-9]*" | tail -1)
if [[ "$R" =~ ([0-9]+)/([0-9]+) ]] && [ "${BASH_REMATCH[1]}" = "${BASH_REMATCH[2]}" ]; then ok "kiem-tra-6.sh đạt hết trên PostgreSQL ($R)"
else bad "kiem-tra-6.sh chưa đạt hết trên PostgreSQL (${R:-không chạy xong})" "xem các dòng ✘ ở trên; log server: target/kiem-tra-6.log"; fi

echo
echo "== Phần D: hỏi thẳng PostgreSQL"
q() { docker exec "$PG" psql -U shop -d shop -tAc "$1" 2>/dev/null; }
mig=$(q "select count(*) from flyway_schema_history where success")
[ "${mig:-0}" -ge 1 ] && ok "flyway_schema_history có $mig migration thành công" || bad "Không có bảng flyway_schema_history (Flyway chưa chạy trên database này)"
orders=$(q "select count(*) from orders")
[ "${orders:-0}" -ge 2 ] && ok "Bảng orders trong PostgreSQL có $orders đơn (dữ liệu thật sự nằm ở đây)" \
  || bad "Bảng orders trong PostgreSQL có ${orders:-?} đơn (mong ≥ 2)" "app có thật sự dùng database của máy chấm không? tên bảng có phải 'orders'?"
cust=$(q "select count(distinct customer) from orders")
[ "${cust:-0}" -ge 2 ] && ok "Đơn hàng lưu tên người đặt ($cust người khác nhau)" || bad "Cột customer của bảng orders chưa phân biệt người đặt (${cust:-?})"

echo
echo "Kết quả: $pass/$n đạt."
if [ $pass = $n ]; then echo "Hoàn thành Mốc 7! Báo teacher để được review code."
else exit 1; fi
