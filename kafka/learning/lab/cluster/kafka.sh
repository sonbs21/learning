#!/usr/bin/env bash
# Chạy một script Kafka (trong container controller), tự trỏ tới cả 3 broker.
# Ví dụ: ./kafka.sh kafka-topics --describe --topic don-hang
tool=$1; shift
tty=$([ -t 0 ] && echo -t)
exec docker exec -i $tty controller /opt/kafka/bin/$tool.sh \
  --bootstrap-server kafka-1:19092,kafka-2:19092,kafka-3:19092 "$@"
