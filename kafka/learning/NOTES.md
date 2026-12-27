# Notes

- Ngôn ngữ: tiếng Việt, giữ nguyên thuật ngữ tiếng Anh (topic, offset, producer...).
- Phong cách giống khoá java-spring (`../../java/java-spring/`): mỗi bài MỘT ý; callout "Ôn bài trước" (từ bài 2) → "Học xong bạn sẽ" → `.analogy` đời thường TRƯỚC thuật ngữ + bảng ghép → `dl.concept` (là gì / sinh ra vì / dùng khi / không dùng khi) cho mỗi khái niệm mới → các bước nhỏ "Đoán trước" + lệnh + `.expect` (output CHẠY THẬT) → `.remember` → tóm tắt → quiz (đáp án dài bằng nhau, vị trí trộn, từ bài 2 có ≥1 câu ôn) → thử thách + câu hỏi trả lời trong chat → `details.deep` → nguồn chính → `.ask`.
- Assets: `style.css`, `quiz.js` copy từ khoá Spring, đổi màu accent sang xanh than.
- Môi trường có hook bắt trình bày facts trước lệnh Bash đầu tiên và trước khi tạo file mới.

## Lab
- `lab/docker-compose.yml`: một broker `apache/kafka:4.4.0`, cấu hình mặc định của image (KRaft, listener `localhost:9092`). Script trong container ở `/opt/kafka/bin/`.
- Đã kiểm chứng 2026-11-26 (4.4.0):
  - Consumer in dòng `The consumer rebalance protocol (KIP-848) is production-ready!...` mỗi lần chạy → dặn bỏ qua.
  - `--timeout-ms` in `ERROR ... TimeoutException` đáng sợ → trong bài dùng Ctrl+C (in `Processed a total of N messages`).
  - `--property print.offset=true` bị deprecated → dùng `--formatter-property print.offset=true`.
  - Không `--from-beginning` → chỉ đọc event MỚI (0 messages nếu không ai ghi). Consumer đang chờ thấy event mới ghi với offset kế tiếp (3).
  - Đọc topic chưa tồn tại → WARN `UNKNOWN_TOPIC_OR_PARTITION` và topic bị TỰ TẠO (auto.create.topics.enable mặc định bật).
  - `retention.ms=604800000` (7 ngày), `cleanup.policy=delete` mặc định.
  - `docker compose restart` giữ dữ liệu; `docker compose down` XOÁ hết (không có volume). Chủ ý giữ vậy để mỗi bài bắt đầu sạch.
- Trước khi bàn giao bài, chạy `docker compose down` để người học bắt đầu từ trạng thái sạch.

- Trong zsh, biến chứa lệnh nhiều từ KHÔNG tách từ → viết script bash ở scratchpad (helper `k`/`kt` gọi script trong container, `kt` = timeout -s INT để giả Ctrl+C).
- Docs 4.4 nằm ở `https://kafka.apache.org/44/...` (`/documentation/` chỉ redirect về trang chọn version). Anchor đã dùng: `44/getting-started/introduction/#main-concepts-and-terminology`, `44/design/design/#consumer-position`, `44/configuration/consumer-configs/#consumerconfigs_auto.offset.reset`, `44/configuration/producer-configs/#producerconfigs_partitioner.class`, `44/operations/basic-kafka-operations/#modifying-topics|#checking-consumer-position|#managing-consumer-groups`, `44/operations/consumer-rebalance-protocol/`.
- Đã kiểm chứng 2026-11-27 (topic `don-hang` 3 partition, key qua `--reader-property parse.key=true --reader-property key.separator=:`):
  - Ánh xạ key → partition (3 partition): don-1→2, don-2→1, don-3→1, don-4→1; partition 0 trống. Ổn định giữa các lần `down/up`.
  - Không key: 6 dòng trong 1 lần producer → cùng partition 0 (sticky); 3 lần producer riêng → 0, 2, 1.
  - `--alter --partitions 4`: don-2→2, don-3→3 (đổi chỗ). Giảm → `InvalidPartitionsException ... would not be an increase.`
  - Group: 2 consumer `kho` → một giữ p0+p1, một giữ p2; group `thong-bao` nhận đủ 6. Một consumer thoát → còn lại giữ 3 (`--members`, #PARTITIONS). 4 consumer/3 partition → một consumer 0 partition.
  - Console consumer không `--group` dùng group ngẫu nhiên `console-consumer-NNNNN`.
  - Group đã có committed offset + `--from-beginning` → 0 messages. Group mới không `--from-beginning` → committed offset bị ghi ở CUỐI log (CURRENT=LOG-END).
  - LAG = LOG-END − CURRENT; `--reset-offsets --to-earliest --dry-run|--execute` in bảng NEW-OFFSET; reset khi group đang chạy → `Error: Assignments can only be reset if the group 'g4' is inactive, but the current state is Stable.`
- `assets/style.css` có component `.log` (sơ đồ partition: `.p > b` nhãn, `span` ô event với `small` offset, `span.hl` tô sáng, `i` ghi chú, `em` consumer bên phải).

## Kế hoạch (xem `reference/lo-trinh.html`)
- 2026-11-26: soạn bài 1 (log — đọc không xoá, offset, replay, bằng CLI).
- 2026-11-27: "Hãy tạo các bài học tiếp theo đi" → soạn bài 2 (partition & key), 3 (consumer group), 4 (committed offset & lag). Xong Phần 1. Người học CHƯA nộp câu trả lời thử thách nào → chưa có learning record về mức hiểu.
- Tiếp theo: Phần 2 Java client thuần (lab Maven, kafka-clients 4.4.0): producer có key → consumer vòng poll → commit tay, tự gây trùng/mất event → acks/idempotence. Rồi Phần 3 Spring Kafka + mốc dự án.
- 2026-11-27 (lần 3): soạn bài 5 (producer Java), 6 (consumer vòng poll), 7 (tắt êm wakeup/close). Lab `lab/java` (kafka-clients 4.4.0, slf4j-simple 1.7.36 mức warn), chạy bằng `./chay.sh <class>` (java thuần; `mvn exec:java` che lỗi quên close). Đã kiểm chứng: QuenDong (không get/close) → 0 event tới; thêm close → 3 event vào p2; callback chạy sau vòng for (lúc close). DocDon: join group ~4–5s; Ctrl+C ~2s sau khi đọc → lần sau chờ ~43s + đọc lại 6 (auto commit 5s, session.timeout 45s); chờ 10s trước Ctrl+C thì không đọc lại. DocDonEm: close → "no active members" ngay, LAG 0; tắt êm B → A giữ 3 partition sau 2s.
- Quiz bài 1–7 đã cân số chữ. Tiếp theo: bài 8 commit tay (enable.auto.commit=false, commitSync offset+1; crash bằng Runtime.halt để thấy at-least-once/at-most-once; design #message-delivery-semantics).
- 2026-11-28: "Hãy tạo các bài học tiếp theo đi" → bài 8 (commit tay: `l08/XuLyDon sau|truoc [N]`, group kho-sau/kho-truoc, crash = Runtime.halt giữa xử lý và commit) và bài 9 (idempotent: `l09/XuLyDonIdem [N]`, group kho-idem, "database" = `lab/java/kho-da-xu-ly.txt`, event id = value; đã gitignore). Đã kiểm chứng: sau 3 → p2/offset 2 xử lý 2 lần; truoc 3 → p2/offset 2 không bao giờ xử lý; thiếu +1 → lần 2 in lại p2/o2 và p1/o2, CURRENT 2 / LOG-END 3 / LAG 1; idem crash 3 → restart "bỏ qua p2/offset 2", database 6 dòng; reset earliest → bỏ qua cả 6. Trích dẫn verbatim: design #message-delivery-semantics (read/save/process ↔ at-most/at-least-once, primary key idempotent, store offset with output).
- Tiếp theo (Phần 2 còn lại / Phần 3): producer phía ghi (acks, retries, enable.idempotence mặc định true, acks mặc định all — cần nhiều broker mới thấy rõ, cân nhắc compose 3 broker) → hoặc chuyển Phần 3 Spring Kafka. Người học VẪN chưa nộp câu trả lời thử thách nào.
- 2026-11-28 (lần 5): "Tạo các bài học tiếp theo đi" → bài 10 (replication) và 11 (acks + min.insync.replicas). Lab mới `lab/cluster/` (controller node 100 tách riêng + kafka-1/2/3, host 9092/9093/9094, listener nội bộ `kafka-N:19092`) và `kafka.sh` (chạy script trong container controller, bootstrap cả 3). Java `l11/GuiAcks all|1` (bootstrap 3 broker, request.timeout 5s, delivery.timeout 10s).
  - Đã kiểm chứng: phân bổ leader KHÔNG cố định giữa các lần tạo topic → bài dặn "dùng số trên máy bạn". Tắt leader p2 → leader mới từ ISR trong vài giây, đọc đủ 6. Bật lại → về ISR ~10s, KHÔNG lấy lại leader (preferred leader sau ≤300s). Tắt 2 broker → còn 1 làm leader cả 3 partition, đọc đủ 6.
  - min ISR 2: tắt 1 → acks=all OK; tắt 2 → WARN `NOT_ENOUGH_REPLICAS` retrying (2147483646 attempts left) rồi `TimeoutException: Expiring 1 record(s)` ~10.6s; acks=1 → ĐÃ GHI (idempotence tự tắt). Event acks=1 KHÔNG hiện cho consumer khi ISR < min ISR (topic-configs min.insync.replicas: "not visible ... until ... min.insync.replicas condition is met"); bật lại broker → hiện ra. Cột Elr (KIP-966) xuất hiện khi ISR < min ISR.
  - Docs anchor: design `#replication`, `#replicated-logs-quorums-isrs-and-state-machines-oh-my`, `#availability-and-durability-guarantees`, `#unclean-leader-election-what-if-they-all-die`; operations `#balancing-leadership`; producer-configs `#producerconfigs_acks|enable.idempotence|retries|delivery.timeout.ms`; topic-configs `#topicconfigs_min.insync.replicas`.
- Tiếp theo: Phần 3 Spring Kafka (KafkaTemplate, @KafkaListener, retry/DLT) + mốc dự án. Người học VẪN chưa nộp câu trả lời thử thách nào.
- 2026-11-28 (lần 6): "Tạo các bài học tiếp theo đi" → Phần 3: bài 12 (KafkaTemplate) và 13 (@KafkaListener). Lab `lab/spring` (Boot 3.5.16 = khoá Spring; spring-kafka 3.3.16, kafka-clients 3.9.2 nói chuyện tốt với broker 4.4). Hai app trong 2 package: `dev.lab.dathang.DatHangApp` (REST POST /don-hang/{ma}, body text/plain, `send().join()`) và `dev.lab.kho.KhoApp` (web NONE, `KhoListener` in "kho nhận pX/offset Y"). `chay.sh` = mvn compile + build-classpath + java thuần (KHÔNG dùng `mvn spring-boot:run`: không recompile và Ctrl+C qua mvn ra lỗi).
  - Đã kiểm chứng: REST cho cùng ánh xạ partition (don-1→p2, don-4→p1/offset 3 sau 6 event). Kho đọc 6 event (p2 trước p1), event mới tới ngay. SIGINT → "partitions revoked" + "Consumer stopped", group "no active members", LAG 0, bật lại không đọc lại. ConsumerConfig log: enable.auto.commit=false, max.poll.records 500, session.timeout 45000. 2 instance → cũ revoked rồi assigned [don-hang-2], mới [don-hang-0, don-hang-1].
  - Lưu ý verify: process nền trong bash bỏ qua SIGINT → dùng scratchpad run.py (preexec SIG_DFL). `pkill -f` khớp luôn shell của mình → tránh.
  - Docs: Boot 3.5 messaging/kafka.html (#messaging.kafka.sending|receiving|additional-properties); spring-kafka 3.3 sending-messages.html (#overview, #producer-factory), receiving-messages/message-listener-container.html#committing-offsets, annotation-error-handling.html#default-eh (FixedBackOff(0L, 9), log ERROR).
- Tiếp theo: bài 14 retry + DLT (DefaultErrorHandler mặc định nuốt record sau 10 lần → DeadLetterPublishingRecoverer, backoff), rồi JSON serializer, rồi mốc dự án nối shop. Người học VẪN chưa nộp câu trả lời thử thách nào.
