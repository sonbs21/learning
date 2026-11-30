#!/usr/bin/env bash
# Chạy một service Spring Boot của lab bằng java thuần (Ctrl+C tắt êm, không qua Maven):
#   ./chay.sh dathang.DatHangApp     ./chay.sh kho.KhoApp
mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt > /dev/null
exec java -cp "target/classes:$(cat target/cp.txt)" "dev.lab.$1" "${@:2}"
