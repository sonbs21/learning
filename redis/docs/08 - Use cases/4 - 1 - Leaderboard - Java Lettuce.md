# Redis leaderboard với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/leaderboard/java-lettuce/>
> Hiện thực bảng xếp hạng dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực các leaderboard (bảng xếp hạng) dựa trên Redis trong Java với client library [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce). Nó tập trung vào các API bất đồng bộ (asynchronous) và reactive, vốn là các pattern sử dụng Lettuce được khuyến nghị trong bộ tài liệu này.

## Tổng quan (Overview)

Leaderboard là một pattern Redis kinh điển. Một sorted set lưu mỗi member cùng với một điểm số (score) dạng số, và Redis tự động duy trì thứ tự xếp hạng.

Điều đó mang lại cho bạn:

* Cập nhật điểm nhanh cho các user đã có
* Truy vấn top `n` của leaderboard đơn giản
* Truy vấn hiệu quả các entry xung quanh một vị trí thứ hạng cụ thể
* Dễ dàng cắt bớt (trim) leaderboard về một kích thước cố định
* Tách biệt rõ ràng giữa dữ liệu xếp hạng và metadata phong phú hơn của user

Trong ví dụ này, dữ liệu điểm của leaderboard được lưu trong một sorted set tên `leaderboard:demo`, và metadata của mỗi user được lưu trong một hash, chẳng hạn `leaderboard:demo:user:player-17`.

## Cách hoạt động (How it works)

Luồng xử lý như sau:

1. Lưu mỗi user ID trong một sorted set cùng với điểm của họ
2. Lưu metadata của từng user trong một Redis hash riêng, có key theo user ID
3. Lấy các user xếp hạng cao nhất bằng một truy vấn khoảng đảo ngược (reverse range)
4. Lấy các user xung quanh một thứ hạng cho trước bằng cách tính toán một cửa sổ thứ hạng (rank window)
5. Cắt bớt leaderboard sau khi cập nhật để chỉ giữ lại số entry đứng đầu đã cấu hình

Tách dữ liệu xếp hạng khỏi metadata giữ cho các thao tác trên leaderboard hiệu quả, trong khi vẫn cho phép ứng dụng hiển thị chi tiết hồ sơ phong phú hơn.

## Cài đặt (Installation)

Thêm dependency Lettuce vào project của bạn:

* Nếu bạn dùng **Maven**:

  ```xml
  <dependency>
      <groupId>io.lettuce</groupId>
      <artifactId>lettuce-core</artifactId>
      <version>7.9.0.RELEASE</version>
  </dependency>
  ```

* Nếu bạn dùng **Gradle**:

  ```groovy
  implementation 'io.lettuce:lettuce-core:7.9.0.RELEASE'
  ```

### Lettuce so với Jedis (Lettuce vs Jedis)

Trong bộ tài liệu này, [`Jedis`](https://redis.io/docs/latest/develop/clients/jedis) là client được khuyến nghị khi bạn muốn các ví dụ Java đồng bộ, đơn giản. Các ví dụ Lettuce ở đây tập trung vào API async và reactive, nơi Lettuce đặc biệt mạnh.

## Leaderboard bằng Java (The Java leaderboard)

Bản hiện thực async được cung cấp bởi `AsyncRedisLeaderboard`
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/leaderboard/java-lettuce/AsyncRedisLeaderboard.java)):

```java
import java.util.Map;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

public class Main {
    public static void main(String[] args) {
        RedisClient redisClient = RedisClient.create("redis://localhost:6379");
        StatefulRedisConnection<String, String> connection = redisClient.connect();

        AsyncRedisLeaderboard board = new AsyncRedisLeaderboard(
                connection.async(),
                "leaderboard:demo",
                100
        );

        board.upsertUser(
                "player-1",
                1200,
                Map.of(
                        "name", "Ada",
                        "description", "Solves production incidents before breakfast."
                )
        ).thenCompose(entry -> board.incrementScore("player-1", 25, Map.of()))
         .thenCompose(entry -> board.getTop(5))
         .thenAccept(System.out::println)
         .join();

        connection.close();
        redisClient.shutdown();
    }
}
```

Bản hiện thực reactive được cung cấp bởi `ReactiveRedisLeaderboard`
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/leaderboard/java-lettuce/ReactiveRedisLeaderboard.java)):

```java
import java.util.Map;

import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.reactive.RedisReactiveCommands;

public class Main {
    public static void main(String[] args) {
        RedisClient redisClient = RedisClient.create("redis://localhost:6379");
        StatefulRedisConnection<String, String> connection = redisClient.connect();

        ReactiveRedisLeaderboard board = new ReactiveRedisLeaderboard(
                connection.commands(RedisReactiveCommands.factory()),
                "leaderboard:demo",
                100
        );

        board.upsertUser(
                "player-1",
                1200,
                Map.of(
                        "name", "Ada",
                        "description", "Solves production incidents before breakfast."
                )
        ).then(board.getTop(5))
         .doOnNext(System.out::println)
         .block();

        connection.close();
        redisClient.shutdown();
    }
}
```

### Mô hình dữ liệu (Data model)

Bản hiện thực dùng hai cấu trúc Redis:

```text
leaderboard:demo
  player-1 => 1225
  player-2 => 1180
  player-3 => 1105

leaderboard:demo:user:player-1
  name = Ada
  description = Solves production incidents before breakfast.
```

Dữ liệu điểm nằm trong sorted set, còn chi tiết của user nằm trong các hash có key theo cùng user ID.

Bản hiện thực dùng:

* [`ZADD`](https://redis.io/docs/latest/commands/zadd) để thêm hoặc cập nhật điểm trên leaderboard
* [`ZRANGE`](https://redis.io/docs/latest/commands/zrange) với option `REV` để lấy các member xếp hạng cao nhất
* [`ZREVRANK`](https://redis.io/docs/latest/commands/zrevrank) để tìm thứ hạng của một user tính từ trên xuống
* [`ZREMRANGEBYRANK`](https://redis.io/docs/latest/commands/zremrangebyrank) để cắt bỏ các entry vượt quá giới hạn, có thứ hạng thấp nhất
* [`HSET`](https://redis.io/docs/latest/commands/hset) và [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) để lưu và nạp metadata của user
* [`DEL`](https://redis.io/docs/latest/commands/del) để xoá metadata của các user bị cắt bỏ hoặc bị xoá

## Hiện thực leaderboard (Leaderboard implementation)

Method async `upsertUser()` ghi điểm, cập nhật metadata, rồi cắt bớt bảng nếu nó vượt quá giới hạn đã cấu hình:

```java
public CompletableFuture<LeaderboardEntry> upsertUser(
        String userId,
        double score,
        Map<String, String> metadata
) {
    Map<String, String> payload = coerceMetadata(metadata);

    RedisFuture<Long> scoreFuture = commands.zadd(key, score, userId);
    RedisFuture<Long> metadataFuture = payload.isEmpty()
            ? null
            : commands.hset(metadataKey(userId), payload);

    CompletableFuture<Void> writes = metadataFuture == null
            ? scoreFuture.toCompletableFuture().thenAccept(result -> {})
            : CompletableFuture.allOf(
                    scoreFuture.toCompletableFuture(),
                    metadataFuture.toCompletableFuture()
            );

    return writes
            .thenCompose(ignored -> trimToMaxEntries())
            .thenCompose(trimmedUserIds -> getUserEntry(userId)
                    .thenApply(entry -> entry.withTrimmedUserIds(trimmedUserIds)));
}
```

Để lấy các user xung quanh một thứ hạng, bản hiện thực chuyển thứ hạng và số lượng được yêu cầu thành một cửa sổ khoảng đảo ngược:

```java
public CompletableFuture<List<LeaderboardEntry>> getAroundRank(int rank, int count) {
    int normalizedRank = normalizePositiveInt(rank, "rank");
    int normalizedCount = normalizePositiveInt(count, "count");

    return getSize().thenCompose(totalEntries -> {
        if (totalEntries <= normalizedCount) {
            return listAll();
        }

        int halfWindow = normalizedCount / 2;
        int start = Math.max(0, normalizedRank - 1 - halfWindow);
        int maxStart = (int) totalEntries - normalizedCount;
        if (start > maxStart) {
            start = maxStart;
        }
        int end = start + normalizedCount - 1;

        return zrangeWithScoresRev(start, end)
                .toCompletableFuture()
                .thenCompose(entries -> hydrateEntries(entries, start + 1));
    });
}
```

## Thiết kế metadata (Metadata design)

Leaderboard chỉ lưu user ID và điểm trong sorted set. Các chi tiết phong phú hơn nằm trong một hash riêng cho từng user. Điều đó có nghĩa là cùng một user ID vừa được xếp hạng hiệu quả, vừa có thể cung cấp thêm các field như:

* Tên hiển thị
* Mô tả ngắn
* Đội hoặc quốc gia
* URL ảnh đại diện (avatar)
* Các field hồ sơ gọn nhẹ khác

Đây là một pattern hữu ích khi giao diện xếp hạng và giao diện hồ sơ cần các dạng dữ liệu khác nhau.

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm ba file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/leaderboard/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir leaderboard-demo && cd leaderboard-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/leaderboard/java-lettuce
curl -O $BASE/AsyncRedisLeaderboard.java
curl -O $BASE/ReactiveRedisLeaderboard.java
curl -O $BASE/DemoServer.java
```

### Lấy Lettuce và các dependency của nó (Get Lettuce and its dependencies)

Lúc chạy, Lettuce cần Netty, Reactor và một vài file jar khác, và `javac` cũng như `java` cần chúng nằm trên classpath. Cách đơn giản nhất để gom chúng lại là dùng Maven. Trong thư mục demo, tạo một file `pom.xml` tối giản, rồi copy các dependency của nó vào một thư mục `lib/` cục bộ:

```bash
cat > pom.xml <<'EOF'
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>demo</groupId>
  <artifactId>demo</artifactId>
  <version>1</version>
  <dependencies>
    <dependency>
      <groupId>io.lettuce</groupId>
      <artifactId>lettuce-core</artifactId>
      <version>7.9.0.RELEASE</version>
    </dependency>
  </dependencies>
</project>
EOF
mvn -q dependency:copy-dependencies -DoutputDirectory=lib
```

### Khởi động demo server (Start the demo server)

Một demo server cục bộ ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/leaderboard/java-lettuce/DemoServer.java)) được kèm theo để cho thấy leaderboard hoạt động thực tế:

```bash
# Compile
javac -cp 'lib/*' AsyncRedisLeaderboard.java ReactiveRedisLeaderboard.java DemoServer.java

# Run the demo server
java -cp '.:lib/*' DemoServer
```

Demo dùng bản hiện thực async cho các HTTP handler và cung cấp một giao diện web tương tác, nơi bạn có thể:

* Thêm hoặc cập nhật điểm và metadata của một người chơi
* Tăng dần điểm của một người chơi
* Xem top `n` người chơi trên leaderboard
* Xem `n` người chơi xung quanh một thứ hạng được chọn
* Thay đổi số entry tối đa mà leaderboard giữ lại
* Đặt lại (reset) tập dữ liệu demo về một trạng thái ban đầu đã biết

Demo mặc định Redis đang chạy ở `localhost:6379`, nhưng bạn có thể chỉ định host và port khác bằng các tham số dòng lệnh `--redis-host HOST` và `--redis-port PORT`. Mở `http://localhost:8080` trong trình duyệt để dùng thử.

## Sử dụng trong production (Production usage)

Hướng dẫn này cố ý dùng một demo cục bộ nhỏ để bạn có thể tập trung vào pattern leaderboard với Redis. Trong production, bạn thường sẽ muốn thêm kiểm tra dữ liệu đầu vào (validation), kiểm soát đồng thời (concurrency control) chặt chẽ hơn, và các quy tắc vòng đời riêng của ứng dụng.

### Quyết định cách xử lý khi bằng điểm (Decide how ties should behave)

Redis sorted set sắp xếp chủ yếu theo điểm. Khi hai member có cùng điểm, Redis dùng giá trị của member làm quy tắc sắp xếp thứ cấp. Nếu ứng dụng của bạn cần một quy tắc phân xử khi bằng điểm (tie-breaker) khác, bạn có thể mã hoá nó vào điểm hoặc lưu thêm trạng thái.

### Cân nhắc cách cho hết hạn hoặc lưu trữ dữ liệu cũ (Consider how you expire or archive old data)

Một số leaderboard là vĩnh viễn, trong khi số khác được đặt lại hằng ngày, hằng tuần, hoặc theo mùa. Tuỳ vào use case, bạn có thể muốn:

* Đặt namespace cho key theo mùa hoặc theo sự kiện
* Chụp lại (snapshot) kết quả lịch sử ở nơi khác
* Dựng lại leaderboard hiện tại từ dữ liệu nguồn (upstream)

### Giữ metadata gọn nhẹ (Keep metadata lightweight)

Hash theo từng user phù hợp nhất cho các chi tiết hồ sơ nhỏ, được truy cập thường xuyên. Các document hồ sơ lớn hoặc các thuộc tính hiếm khi dùng thường nên được giữ ở một store khác, với Redis chỉ giữ những field cần thiết để hiển thị leaderboard nhanh chóng.
