#!/usr/bin/env bash
# Compile bằng Maven, rồi chạy class bằng `java` thuần (giống app thật; exec:java của Maven che mất vài lỗi).
# Dùng: ./chay.sh dev.lab.l05.GuiDon [tham số...]
set -e
cd "$(dirname "$0")"
mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt > /dev/null
exec java -cp "target/classes:$(cat target/cp.txt)" "$@"
