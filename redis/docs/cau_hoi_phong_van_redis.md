# Câu hỏi phỏng vấn Redis (kèm ý chính cần trả lời)

**Nên ôn trước:** 2, 16–21, 22, 30–33, 38–41, 45.

## 1. Cơ bản

1. **Redis là gì, vì sao nhanh?** Dữ liệu nằm trong RAM, cấu trúc dữ liệu tối ưu, I/O multiplexing, không tốn chi phí lock khi chạy lệnh.
2. **Redis có thật sự single-thread không?** Lệnh chạy trên một main thread. I/O threads (từ 6.0), `UNLINK` và fsync AOF có thể dùng thread khác, còn RDB dùng process con.
3. **Redis khác Memcached thế nào?** Redis có nhiều kiểu dữ liệu, persistence, replication, Lua, Pub/Sub. Memcached đơn giản và đa luồng.
4. **Khi nào không nên dùng Redis?** Khi dữ liệu lớn hơn RAM nhiều, cần query phức tạp hoặc cần độ bền tuyệt đối.
5. **Vì sao không dùng `KEYS *` trên production?** Nó là O(N) và chặn main thread. Dùng `SCAN` thay thế.

## 2. Kiểu dữ liệu

6. **Có những kiểu dữ liệu nào, mỗi kiểu dùng khi nào?**
   - String: cache, counter
   - Hash: object nhiều field
   - List: queue đơn giản
   - Set: tập không trùng, giao/hợp
   - Sorted Set: xếp hạng, sliding window
   - Stream: message có lưu trữ và consumer group
   - Bitmap: cờ đúng/sai theo user hoặc theo ngày
   - HyperLogLog: đếm unique xấp xỉ
   - Geo: tìm theo vị trí
7. **Lưu object bằng String (JSON) hay Hash?** Hash tiện đọc/sửa từng field. JSON tiện khi luôn đọc/ghi cả object hoặc có dữ liệu lồng nhau.
8. **Làm leaderboard bằng gì?** Sorted Set: `ZINCRBY`, `ZREVRANK`, `ZRANGE ... REV`.
9. **Sorted Set cài đặt bên trong ra sao?** Skip list + hash table, hoặc listpack khi ít phần tử.
10. **Đếm unique visitor cho hàng trăm triệu user?** HyperLogLog: tối đa khoảng 12 KB mỗi key, sai số chuẩn khoảng 0,81%.

## 3. Expiration và eviction

11. **Redis xóa key hết hạn thế nào?** Lazy (khi truy cập) kết hợp active (lấy mẫu định kỳ).
12. **Expiration khác eviction thế nào?** Expiration do TTL, eviction do chạm `maxmemory`.
13. **Kể các eviction policy?** `noeviction`, và nhóm `allkeys-*` / `volatile-*` với LRU, LFU, random; thêm `volatile-ttl`.
14. **LRU khác LFU thế nào?** LRU dựa trên lần truy cập gần nhất, LFU dựa trên tần suất. Cả hai trong Redis đều là xấp xỉ.
15. **`SET` lại một key đang có TTL thì sao?** TTL bị xóa, trừ khi dùng `KEEPTTL`.

## 4. Caching (hỏi rất nhiều)

16. **So sánh cache-aside, read-through, write-through, write-behind?**
    - Cache-aside: ứng dụng tự đọc cache, miss thì đọc DB rồi ghi cache.
    - Read-through: tầng cache tự đọc DB khi miss.
    - Write-through: ghi cache và DB đồng bộ.
    - Write-behind: ghi cache trước, ghi DB bất đồng bộ sau. Nhanh nhưng có thể mất dữ liệu.
17. **Cache penetration là gì?** Liên tục hỏi key không tồn tại ở cả cache lẫn DB. Xử lý: cache giá trị null với TTL ngắn, Bloom filter, validate input.
18. **Cache breakdown (stampede) là gì?** Một hot key hết hạn, nhiều request cùng dồn vào DB. Xử lý: mutex, refresh sớm, logical expiration.
19. **Cache avalanche là gì?** Nhiều key hết hạn cùng lúc hoặc Redis sập. Xử lý: TTL thêm jitter, HA, circuit breaker, cache nhiều tầng.
20. **Giữ cache và DB nhất quán thế nào?** Thường update DB rồi xóa cache. Vẫn có race nhỏ, nên cần TTL, retry hoặc CDC.
21. **Vì sao xóa cache thay vì update cache?** Hai lần ghi đồng thời có thể để lại giá trị cũ, và tránh tính giá trị không ai đọc.

## 5. Persistence

22. **RDB khác AOF thế nào?** RDB là snapshot: gọn, khôi phục nhanh, mất nhiều dữ liệu hơn. AOF ghi log lệnh: bền hơn, file lớn hơn.
23. **Các mức `appendfsync`?** `always`, `everysec` (thường mất khoảng 1 giây), `no`.
24. **`BGSAVE` hoạt động ra sao?** Fork process con và dùng copy-on-write. Ghi nhiều lúc này làm RAM tăng.
25. **AOF rewrite để làm gì?** Tạo lại AOF nhỏ nhất đủ để dựng lại dữ liệu hiện tại.

## 6. Transaction, Lua, pipeline

26. **`MULTI/EXEC` có rollback không?** Không. Lệnh lỗi lúc chạy không làm hủy các lệnh còn lại.
27. **`WATCH` dùng làm gì?** Optimistic locking: key bị đổi trước `EXEC` thì transaction bị hủy.
28. **Pipeline khác transaction thế nào?** Pipeline giảm round trip nhưng không đảm bảo atomic.
29. **Khi nào dùng Lua script?** Khi cần đọc, kiểm tra rồi ghi một cách atomic. Script chạy lâu sẽ chặn server.

## 7. Distributed lock và rate limit

30. **Cài distributed lock thế nào?** `SET key <random> NX PX 30000`.
31. **Vì sao giá trị phải là random, và unlock bằng Lua?** Để chỉ xóa lock của chính mình, và việc so sánh + xóa phải atomic.

    ```lua
    if redis.call("GET", KEYS[1]) == ARGV[1] then
      return redis.call("DEL", KEYS[1])
    end
    return 0
    ```

32. **Lock hết hạn khi công việc chưa xong thì sao?** Gia hạn (watchdog của Redisson). Cần đúng tuyệt đối thì dùng fencing token.
33. **Redlock là gì, vì sao gây tranh cãi?** Lấy lock trên đa số node độc lập. Bị phê bình vì phụ thuộc giả định về thời gian và không có fencing token.
34. **Thiết kế rate limiter?** Fixed window (`INCR` + `EXPIRE`), sliding window (Sorted Set), token bucket (Lua).

## 8. Messaging

35. **Pub/Sub, List, Stream khác nhau thế nào?** Pub/Sub không lưu message. List là queue đơn giản. Stream có lưu trữ, consumer group và ack.
36. **Consumer chết trước khi `XACK` thì sao?** Message nằm trong Pending Entries List, consumer khác nhận lại bằng `XAUTOCLAIM`. Consumer cần idempotent.
37. **Khi nào chọn Kafka/RabbitMQ thay vì Redis Stream?** Kafka khi cần giữ lâu và throughput rất lớn. RabbitMQ khi cần routing phức tạp, DLQ có sẵn.

## 9. Replication, Sentinel, Cluster

38. **Replication đồng bộ hay bất đồng bộ?** Bất đồng bộ, nên failover có thể mất lệnh ghi đã báo thành công. `WAIT` chỉ giảm rủi ro.
39. **Sentinel khác Cluster thế nào?** Sentinel lo giám sát và failover, không sharding. Cluster có cả sharding lẫn failover.
40. **Cluster chia dữ liệu thế nào?** 16384 hash slot, `CRC16(key) mod 16384`.
41. **Lỗi `CROSSSLOT` là gì?** Lệnh nhiều key mà key ở khác slot. Dùng hash tag: `{user:1}:cart`, `{user:1}:profile`.
42. **`MOVED` khác `ASK` thế nào?** `MOVED` là slot đã chuyển hẳn, client cập nhật map. `ASK` là chuyển hướng tạm khi đang migrate.
43. **Split-brain là gì, giảm thế nào?** Hai master cùng nhận ghi khi mạng bị chia. Dùng `min-replicas-to-write` và quorum hợp lý.

## 10. Vận hành

44. **Redis đột nhiên chậm, điều tra thế nào?** `SLOWLOG`, `LATENCY DOCTOR`, `INFO`, rồi xem big key, fork, swap, mạng.
45. **Big key gây hại gì?** Chặn main thread, tốn băng thông, lệch tải. Tìm bằng `redis-cli --bigkeys`, tách nhỏ, xóa bằng `UNLINK`.
46. **Xử lý hot key?** Local cache, đọc từ replica, nhân bản key thành nhiều bản.
47. **Bảo mật Redis thế nào?** Không mở ra internet, dùng ACL, TLS, giới hạn lệnh nguy hiểm.

## 11. Java / Spring

48. **Lettuce khác Jedis thế nào?** Lettuce dựa trên Netty, một connection chia sẻ được giữa các thread, là mặc định của Spring Boot. Một connection `Jedis` không thread-safe nên cần pool.
49. **`@Cacheable`, `@CachePut`, `@CacheEvict` khác nhau thế nào?**
    - `@Cacheable`: có cache thì bỏ qua method.
    - `@CachePut`: luôn chạy method rồi ghi cache.
    - `@CacheEvict`: xóa cache.
50. **Vì sao `@Cacheable` không chạy khi gọi trong cùng class?** Self-invocation không đi qua proxy của Spring.

## 12. Tình huống

51. **Thiết kế flash sale 100 sản phẩm, 1 triệu user, không oversell.** Kiểm tra và trừ kho atomic bằng Lua, chặn mua trùng bằng Set, đẩy đơn vào queue để ghi DB, DB vẫn có ràng buộc tồn kho.
52. **Thiết kế giỏ hàng và session cho nhiều instance.** Giỏ hàng: Hash `cart:{userId}` với field là productId. Session: lưu tập trung trong Redis (Spring Session) kèm TTL.
53. **Redis sập hoàn toàn, hệ thống của bạn xử lý ra sao?** Timeout ngắn, circuit breaker, fallback local cache, giới hạn tải vào DB, làm nóng cache dần khi Redis sống lại.
54. **Hit rate giảm từ 95% xuống 60%, bạn kiểm tra gì?** `evicted_keys`, `expired_keys`, bộ nhớ, TTL hoặc format key vừa đổi ở bản deploy mới, thay đổi kiểu traffic, cache penetration.
55. **Thiết kế news feed bằng Redis.** Sorted Set hoặc List cho mỗi user, fan-out on write cho user thường, fan-out on read cho người nổi tiếng, giới hạn độ dài feed.
