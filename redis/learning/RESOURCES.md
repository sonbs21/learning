# Redis Resources

## Knowledge

- [Redis docs (chính thức)](https://redis.io/docs/latest/)
  Nguồn gốc cho mọi khẳng định trong bài. Dùng cho: lệnh, kiểu dữ liệu, persistence, replication.
- [Run Redis Open Source on Docker](https://redis.io/docs/latest/operate/oss_and_stack/install/install-stack/docker/)
  Cách chạy Redis bằng Docker và nối `redis-cli`. Dùng cho: bài 1, cài đặt lab.
- [Command reference](https://redis.io/docs/latest/commands/)
  Mỗi lệnh có mô tả, độ phức tạp Big-O, giá trị trả về. Dùng cho: tra lệnh khi làm lab.
- [Keys and values](https://redis.io/docs/latest/develop/using-commands/keyspace/)
  Quy ước đặt tên key `object-type:id`, TTL, SCAN. Dùng cho: bài 1–2.
- [Redis FAQ](https://redis.io/docs/latest/develop/get-started/faq/)
  "In-memory but persistent on disk", giới hạn bộ nhớ, luồng xử lý. Dùng cho: câu hỏi "vì sao nhanh".
- [Redis CLI](https://redis.io/docs/latest/develop/tools/cli/)
  Chế độ tương tác, chạy lệnh một lần, các cờ hữu ích. Dùng cho: thao tác hằng ngày.
- Bản dịch tiếng Việt một phần docs: `../docs/` (Using commands, Data types). Dùng để đọc song song.

## Wisdom (Communities)

- [Redis Discord](https://discord.gg/redis) — kênh chính thức, có dev Redis trả lời.
- [Stack Overflow tag `redis`](https://stackoverflow.com/questions/tagged/redis) — tra lỗi thật, câu hỏi thiết kế.
- [r/redis](https://www.reddit.com/r/redis/) — thảo luận nhỏ hơn, hỏi kinh nghiệm vận hành.

## Gaps
- Chưa có nguồn chất lượng cao, có kiểm chứng, về các "bài toán khó ngoài đời" (cache stampede, hot key, big key). Cần tìm khi tới phần cache patterns.
- Chưa có nguồn chính thức cho Spring Data Redis trong RESOURCES (sẽ thêm khi tới phần Java).
