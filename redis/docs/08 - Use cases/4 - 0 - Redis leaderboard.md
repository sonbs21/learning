# Redis leaderboard (Bảng xếp hạng với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/leaderboard/>
> Xây dựng bảng xếp hạng bằng Redis sorted set kèm metadata của user

## Khi nào nên dùng Redis leaderboard (When to use a Redis leaderboard)

Dùng Redis leaderboard khi bạn cần xếp hạng các thực thể — người chơi, sản phẩm, người bán, cổ phiếu — theo một điểm số (score) thay đổi liên tục, và trả các thứ hạng đó cho user theo thời gian thực.

## Vì sao bài toán này khó (Why the problem is hard)

Tính thứ hạng của một thực thể trong database quan hệ đòi hỏi một lệnh `ORDER BY` trên toàn bộ bảng — tốt nhất là O(N) — và với hàng triệu dòng thì thời gian truy vấn lên tới hàng giây. Cache kết quả cũng không giúp được gì, vì điểm số thay đổi sau mỗi hành động của user, nên bất kỳ cache nào dựa trên TTL cũng bị cũ ngay lập tức, hoặc gây ra hiện tượng thundering herd (hàng loạt request cùng làm mới cache) khi hết hạn.

Các cấu trúc dữ liệu cục bộ trong process sẽ không còn đúng khi đặt sau load balancer, vì không instance nào giữ được bảng xếp hạng đầy đủ. Một dịch vụ OLAP hoặc dịch vụ leaderboard chuyên dụng có thể giải quyết bài toán xếp hạng, nhưng lại thêm gánh nặng vận hành cho một thứ về bản chất chỉ là một cấu trúc dữ liệu được sắp xếp duy nhất.

Use case này cũng khác với [Redis Streams](https://redis.io/docs/latest/develop/data-types/streams) (ghi lại lịch sử event nhưng không duy trì trạng thái xếp hạng) và với cấu trúc dữ liệu xác suất [Top-K](https://redis.io/docs/latest/develop/data-types/probabilistic/top-k) (ước lượng các phần tử xuất hiện nhiều nhất — heavy hitters — nhưng không thể trả về thứ hạng chính xác hay truy vấn các phần tử lân cận).

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Hiển thị cho bất kỳ user nào thứ hạng toàn cục chính xác của họ, cùng những người đứng ngay trên và ngay dưới họ, được cập nhật sau mỗi lần điểm số thay đổi.
-   Phục vụ các trang top-N cho hàng nghìn người đọc đồng thời mà không làm giảm hiệu năng ghi.
-   Chạy các bảng xếp hạng theo ngày, tuần, tháng, tự động được tạo ra và tự hết hạn.
-   Tổng hợp các bảng xếp hạng theo khung thời gian thành bảng xếp hạng tổng hợp mà không cần sắp xếp ở phía ứng dụng.
-   Hỗ trợ hàng triệu thành viên được xếp hạng trong khoảng 500 MB RAM.
-   Thêm chức năng leaderboard vào một deployment sẵn có mà không cần cấp phát hạ tầng mới.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, leaderboard được lưu dưới dạng một Redis sorted set — mỗi bảng xếp hạng một key — với các member là ID của thực thể và score là giá trị mà bạn muốn xếp hạng theo. Mỗi thực thể có kèm một hash chứa metadata (tên, avatar, hạng/tier) để sorted set luôn gọn nhẹ.

> *(Hình minh hoạ không có trong bản Markdown gốc; xem trên [trang gốc](https://redis.io/docs/latest/develop/use-cases/leaderboard/).)*

Redis cung cấp các tính năng sau, khiến nó phù hợp cho leaderboard:

-   [Sorted sets](https://redis.io/docs/latest/develop/data-types/sorted-sets) tự động duy trì thứ tự xếp hạng, với
    [`ZADD`](https://redis.io/docs/latest/commands/zadd), [`ZRANGE`](https://redis.io/docs/latest/commands/zrange), và
    [`ZREVRANK`](https://redis.io/docs/latest/commands/zrevrank) đều chạy trong O(log N) bất kể kích thước của set.
-   [`ZINCRBY`](https://redis.io/docs/latest/commands/zincrby) cập nhật điểm số một cách nguyên tử (atomic) ngay tại chỗ — không có
    chu trình đọc–sửa–ghi (read-modify-write) và không cần vô hiệu hoá cache (cache invalidation).
-   [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với `REV` và `LIMIT` phục vụ cả truy vấn top-N lẫn
    truy vấn lân cận "xung quanh tôi" ("around me") chỉ trong một lệnh.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) trên key của từng khung thời gian giúp tự động dọn dẹp các bảng xếp hạng theo ngày, tuần,
    tháng, và
    [`ZUNIONSTORE`](https://redis.io/docs/latest/commands/zunionstore) tổng hợp các khung thời gian mà không cần
    phối hợp ở tầng ứng dụng.
-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) lưu metadata của thực thể để sorted set
    luôn nhỏ và nhanh.
-   Độ trễ dưới một mili giây cho cả đọc và ghi nghĩa là leaderboard có thể nằm trên đường xử lý request
    mà không gây thêm độ trễ đáng kể. Nếu Redis đã có sẵn trong stack, leaderboard không phát sinh thêm
    bất kỳ hạ tầng nào.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau cung cấp tích hợp Redis sorted set phù hợp cho leaderboard:

-   **Java**:
    [Spring Data Redis (`ZSetOperations`)](https://redis.io/docs/latest/integrate/spring-framework-cache/data-structures)
-   **Python**: [redis-py](https://redis.readthedocs.io/),
    [redis-om-python](https://github.com/redis/redis-om-python)
-   **Node.js**: [ioredis](https://github.com/redis/ioredis),
    [node-redis](https://github.com/redis/node-redis)
-   **Hạ tầng (Infrastructure)**: [Redis Cloud](https://redis.io/docs/latest/operate/rc)
    (Active-Active cho đa region, với sorted set được replicate không xung đột — conflict-free)
-   **Java**: [Redisson](https://redisson.pro/docs/data-and-services/collections/#scoredsortedset)
    (`RScoredSortedSet`).

## Code mẫu để tự xây dựng Redis leaderboard (Code examples to build your own Redis leaderboard)

Các hướng dẫn sau trình bày cách xây dựng một leaderboard đơn giản dựa trên Redis.
Mỗi hướng dẫn có một demo tương tác chạy được cho từng client library sau:

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/leaderboard/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/leaderboard/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/leaderboard/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/leaderboard/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/leaderboard/java-lettuce)
* [StackExchange.Redis (C#)](https://redis.io/docs/latest/develop/use-cases/leaderboard/dotnet)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/leaderboard/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/leaderboard/ruby)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/leaderboard/rust)
