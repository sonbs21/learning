# Mission: Redis từ con số 0 đến dùng được trong công việc thật

## Why
Hiểu Redis đến tận bản chất để dùng được trong công việc backend (Java/Spring), trả lời được phỏng vấn kiểu "nó hoạt động thế nào / tại sao", và xử lý được các bài toán khó ngoài đời (cache sai dữ liệu, hết RAM, mất dữ liệu, key nóng, khoá phân tán…).

## Success looks like
- Giải thích và chứng minh bằng lệnh: Redis lưu gì, ở đâu (RAM), vì sao nhanh, vì sao một luồng xử lý lệnh.
- Chọn đúng kiểu dữ liệu (string, hash, list, set, sorted set…) cho một bài toán và giải thích vì sao.
- Thiết kế cache đúng: TTL, cache-aside, invalidation, xử lý cache stampede / penetration.
- Biết Redis giữ dữ liệu qua restart thế nào (RDB, AOF) và đánh đổi của từng cách; eviction khi hết RAM.
- Dùng Redis trong Spring Boot (Spring Data Redis, `@Cacheable` với Redis), và đọc/debug được bằng `redis-cli`.
- Trả lời được câu hỏi phỏng vấn về Redis từ cơ bản đến replication/sentinel/cluster.

## Constraints
- Chưa dùng Redis bao giờ: dạy từ đầu.
- Đã biết Java, đã học java-core và đang học Spring Boot (`../../java/java-spring/`).
- Hình thức: `redis-cli` trước (Redis chạy bằng Docker), nối sang Java/Spring sau.
- Môi trường: Linux, Docker, image `redis:8` (8.12).

## Out of scope (hiện tại)
- Redis Enterprise / Redis Cloud trả phí.
- Module nâng cao (RediSearch, vector search, time series) — chỉ xem lại khi mission cần.
