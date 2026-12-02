# Các trường hợp sử dụng Redis (Redis use cases)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/>
> Tìm hiểu cách hiện thực các trường hợp sử dụng phổ biến với Redis

Phần này cung cấp các ví dụ thực tế và các bản hiện thực tham khảo (reference implementations) cho những trường hợp sử dụng (use case) Redis phổ biến.

## Các use case hiện có (Available use cases)

* [Rate limiting (giới hạn tần suất)](https://redis.io/docs/latest/develop/use-cases/rate-limiter) - Hiện thực rate limiting theo thuật toán token bucket với Redis
* [Session storage (lưu trữ session)](https://redis.io/docs/latest/develop/use-cases/session-store) - Lưu web session trong Redis, hết hạn dựa trên TTL
* [Time series dashboard](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard) - Xây dựng demo biểu đồ cảm biến cuộn theo thời gian (rolling) với dữ liệu time series của Redis
* [Leaderboards (bảng xếp hạng)](https://redis.io/docs/latest/develop/use-cases/leaderboard) - Xây dựng bảng xếp hạng có thứ hạng bằng sorted set kèm metadata của người dùng
* [Cache-aside](https://redis.io/docs/latest/develop/use-cases/cache-aside) - Cache các lượt đọc database trong Redis, với độ cũ (staleness) của dữ liệu được giới hạn bởi TTL
* [Job queue (hàng đợi công việc)](https://redis.io/docs/latest/develop/use-cases/job-queue) - Chạy một hàng đợi job nền đáng tin cậy với phân phối at-least-once (ít nhất một lần) và thu hồi (reclaim) job theo visibility timeout
* [Prefetch cache](https://redis.io/docs/latest/develop/use-cases/prefetch-cache) - Nạp trước dữ liệu tham chiếu vào Redis để mọi lượt đọc đều là cache hit, được giữ cập nhật bởi một CDC sync worker
* [Pub/sub messaging](https://redis.io/docs/latest/develop/use-cases/pub-sub) - Phát (broadcast) event thời gian thực tới nhiều consumer bằng subscription theo channel và theo pattern
* [Streaming](https://redis.io/docs/latest/develop/use-cases/streaming) - Xử lý các luồng event có thứ tự với consumer group, khả năng phát lại (replay) và thời gian lưu giữ (retention) có thể cấu hình
* [Recommendation engine (hệ thống gợi ý)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine) - Trả về gợi ý cá nhân hoá trong ngân sách độ trễ (latency budget) khắt khe bằng cách kết hợp vector similarity với các bộ lọc có cấu trúc trong một lần gọi Redis duy nhất
* [Feature store](https://redis.io/docs/latest/develop/use-cases/feature-store) - Phục vụ các ML feature đã tính sẵn trên đường xử lý request, với độ tươi (freshness) kết hợp giữa batch và streaming nhờ TTL theo từng field
* [Semantic cache](https://redis.io/docs/latest/develop/use-cases/semantic-cache) - Tái sử dụng response của LLM cho các truy vấn tương tự về ngữ nghĩa, để cắt giảm chi phí token và bỏ qua các lần gọi model mất nhiều giây với những prompt gần trùng lặp
* [Memory layer (lớp bộ nhớ)](https://redis.io/docs/latest/develop/use-cases/memory-layer) - Cung cấp cho AI agent bộ nhớ lâu dài, xuyên suốt các session và task — working memory theo từng thread, khả năng nhớ lại ngữ nghĩa dài hạn (long-term semantic recall), và một event log theo thứ tự thời gian, tất cả trên một Redis instance
