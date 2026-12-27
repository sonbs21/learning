# Notes

- Ngôn ngữ: tiếng Việt, giữ thuật ngữ tiếng Anh (key, value, client, server, TTL…).
- Phong cách giống khoá java-spring (xem memory teach-*): MỖI BÀI MỘT Ý; `.analogy` trước thuật ngữ; `dl.concept` (Là gì / Sinh ra vì / Dùng khi / Không dùng khi) cho mỗi khái niệm; từng bước "Đoán trước" → lệnh → `.expect` output CHẠY THẬT → giải thích; `.remember`; quiz đáp án dài bằng nhau, vị trí trộn; thử thách + câu trả lời trong chat; nguồn chính; `.ask`.
- Assets: `style.css` = bản java-spring đổi màu đỏ Redis; `quiz.js` y hệt.
- Lab: container tên `redis-hoc`, image `redis:8` (8.12.0), KHÔNG publish cổng (máy đã có container `redis_cache_mt` chiếm 6379 của dự án khác — đừng đụng). Vào bằng `docker exec -it redis-hoc redis-cli`.
- Chụp output: `docker exec redis-hoc redis-cli --no-raw ...` cho giống chế độ tương tác; muốn thử cách parse dòng lệnh (dấu ngoặc kép) thì `printf '...' | docker exec -i redis-hoc redis-cli --no-raw`. `script -qc "docker exec -it ..."` bị treo — đừng dùng. KHÔNG `pkill -f` chuỗi có trong chính lệnh (tự giết shell).
- Người học có xu hướng xin bài mới mà chưa nộp thử thách (khoá Spring: 40 bài, 0 bài nộp). Từ đầu khoá này: nhắc nhẹ nộp câu trả lời thử thách trong chat.

## Lộ trình dự kiến (sẽ chỉnh theo tiến độ)
Phần 1 nền tảng: 1 Redis là gì + SET/GET/DEL · 2 TTL/EXPIRE (cache tự hết hạn) · 3 INCR & tính nguyên tử (atomic) · 4 vì sao nhanh: RAM + một luồng xử lý lệnh.
Phần 2 kiểu dữ liệu: hash, list, set, sorted set (mỗi cái một bài, mỗi cái gắn một bài toán thật: profile, hàng đợi, tag, bảng xếp hạng).
Phần 3 cache patterns: cache-aside, invalidation, stampede/penetration/avalanche.
Phần 4 bền vững & vận hành: RDB, AOF, maxmemory + eviction, big key/hot key, SLOWLOG.
Phần 5 Java/Spring: Lettuce/Spring Data Redis, @Cacheable với Redis, rate limit, distributed lock.
Phần 6 phân tán: replication, sentinel, cluster. → ôn phỏng vấn.

- 2026-11-27: tạo workspace, mission, bài 1 (output đã chạy thật trên redis 8.12.0). Chưa có bài nộp.
- 2026-11-27 (lần 2): "Tạo các bài tiếp theo đi" (người học chưa nộp thử thách bài 1). Đã soạn bài 2 TTL, bài 3 INCR/race condition (lab `lab/l0003/race.sh`), bài 4 một luồng + SLOWLOG (lab `lab/l0004/cham.sh`, container riêng `redis-cham` bật `--enable-debug-command yes`, nhớ `docker rm -f redis-cham`).
- Đã kiểm chứng redis 8.12: `TTL` -1/-2; `EXPIRE nokey` → 0; `SET` thường xoá TTL (→ -1); `KEEPTTL` giữ; `INCR` giữ TTL; `SET … EX 0` → `ERR invalid expire time in 'set' command`. Race GET+SET 2×500 → 512–537 (5 lần), INCR → 1000. `INCR` trên "An"/"9.5"/"007"/" 5" → `ERR value is not an integer or out of range`; overflow → `ERR increment or decrement would overflow`; `INCRBYFLOAT 9.5 0.5` → "10". Key rate-limit hết hạn rồi `INCR` → 1 với TTL -1. `enable-debug-command` mặc định `no` (lỗi dài, trích trong bài 4). GET khi đang `DEBUG SLEEP 3` (gửi sau 0,3s) → 2702 ms; khi `KEYS *` trên 3M key → 593–756 ms; slowlog KEYS ≈ 790–954 ms. Redis 8 SLOWLOG mỗi mục có 8 dòng (bài chỉ giải thích 1–5).
- Bước tiếp: Phần 2 kiểu dữ liệu, bắt đầu bằng hash (profile user/giỏ hàng) — nên có bài so sánh "lưu object bằng JSON string vs hash". SCAN đã được hứa ở bài 4. Transaction/script đã được hứa ở bài 3 (lỗ hổng INCR→EXPIRE). Nếu người học lại xin bài mới mà chưa nộp gì: hỏi nhẹ về thử thách trước.
- 2026-11-27 (lần 3): "Tạo các bài tiếp theo đi" lần nữa, vẫn chưa nộp gì (đã nhắc nhẹ, vẫn soạn). Phần 2: bài 5 hash (JSON string vs hash, lost update khi 2 request sửa 2 field, WRONGTYPE, HEXPIRE), bài 6 list (LPUSH/RPOP FIFO, BRPOP, LPUSH+LTRIM), bài 7 set (SADD trả số mới, SINTER/SUNION/SDIFF, bảng chọn 4 kiểu + quiz trộn). Thử thách 7B không có đáp án có chủ đích.
- Đã kiểm chứng: HSET mới → 3, ghi đè 1 cũ + 1 mới → 1; HDEL field cuối → key mất; GET hash / HGET string / INCR hash → `WRONGTYPE Operation against a key holding the wrong kind of value`; TYPE none; HSET giữ TTL key (600); HEXPIRE → `1) (integer) 1`, HTTL → 60 / -1. JSON trong nháy đơn chạy được ở redis-cli. List: LPUSH job1 rồi job2 job3 → [job3 job2 job1]; RPOP rỗng → nil, key mất; BRPOP timeout 2 → `(nil)` + `(2.02s)` (redis-cli in thời gian ở chế độ tương tác/stdin, không in khi chạy dạng tham số); BRPOP 0 nhận sau 2050ms khi LPUSH sau 2s; LRANGE 3 100 → p4 p5, 10 20 → `(empty array)`. Set: SUNION in `p4 p2 p1 p3` (lộn xộn).
- Đã sửa phần "Đọc thêm" bài 2/4/6: bỏ tên mục docs chưa đối chiếu → mô tả chung. Quy tắc: không ghi tên heading của docs nếu chưa fetch thấy.
- Bước tiếp: bài 8 sorted set (bảng xếp hạng, ZADD/ZINCRBY/ZRANGE … REV/ZRANK, rate limit cửa sổ trượt). Sau đó SCAN (đã hứa ở bài 4 và 7), rồi Phần 3 cache patterns. Transaction/Lua đã hứa ở bài 3 (INCR→EXPIRE).
