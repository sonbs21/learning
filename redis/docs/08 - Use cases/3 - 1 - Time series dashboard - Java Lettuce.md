# Demo biểu đồ cảm biến cuộn theo thời gian với Java và Lettuce (Rolling sensor graph demo with Java and Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/java-lettuce/>
> Xây dựng demo biểu đồ cảm biến cuộn theo thời gian dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách xây dựng một demo biểu đồ cảm biến cuộn theo thời gian (rolling) gọn nhẹ trong Java với [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce) và tính năng time series của Redis. Ví dụ mô phỏng ba cảm biến công suất, thu nạp (ingest) các số đo vào Redis, và phục vụ một dashboard cục bộ trên trình duyệt được cập nhật theo thời gian thực.

## Tổng quan (Overview)

Time series rất phù hợp với các workload kiểu telemetry, giám sát (monitoring) và IoT. Trong ví dụ này, Redis lưu một luồng các số đo có gắn timestamp từ ba cảm biến công suất mô phỏng.

Demo được thiết kế để dễ thấy một vài ý tưởng:

* Số đo thô (raw) đến mỗi 500ms
* Mỗi biểu đồ chỉ hiển thị 12 giây gần nhất
* Các sample cũ biến mất vì thời gian lưu giữ (retention) của time series ngắn
* Các bucket 3 giây tóm tắt cùng các số đo đó bằng giá trị nhỏ nhất, lớn nhất và trung bình
* Các bản tóm tắt theo bucket được vẽ bên dưới, trên cùng một thang thời gian đang di chuyển với biểu đồ

## Vì sao dùng async và reactive (Why async and reactive)

Với Lettuce, chúng tôi minh hoạ các API bất đồng bộ và reactive thay vì API đồng bộ:

* Async với `RedisAsyncCommands` phù hợp với một demo server cục bộ nhỏ dùng `CompletableFuture`
* Reactive với `RedisReactiveCommands` phù hợp khi bạn đã dùng Reactor
* Với phiên bản Java đồng bộ của dashboard này, xem [Jedis](https://redis.io/docs/latest/develop/use-cases/time-series-dashboard/java-jedis)

## Cách hoạt động (How it works)

Ví dụ có bốn phần chính:

1. Một `SensorSimulator` sinh các số đo công suất trông giống thật, có trôi dần (drift) và thỉnh thoảng có đột biến (spike)
2. Một `AsyncRedisTimeSeriesStore` bọc các lệnh Redis TimeSeries bằng `CompletableFuture`
3. Một `ReactiveRedisTimeSeriesStore` cung cấp cùng các thao tác Redis TimeSeries dưới dạng các pipeline `Mono` của Reactor
4. Một HTTP server cục bộ nhỏ được xây dựng bằng `HttpServer` có sẵn của Java, hiển thị ba khung xếp chồng, mỗi khung kết hợp biểu đồ với dải bucket, và liên tục gọi (poll) một endpoint trả về snapshot dạng JSON

Mỗi cảm biến được lưu trong một time series riêng với các label như `sensor_type`, `sensor_id`, `zone` và `unit`. Dashboard dùng [`TS.MADD`](https://redis.io/docs/latest/commands/ts.madd) để thu nạp các số đo mới và [`TS.RANGE`](https://redis.io/docs/latest/commands/ts.range) để truy vấn cả sample thô lẫn các bản tóm tắt bucket đã tổng hợp. Các truy vấn tổng hợp dùng bucket được căn chỉnh (aligned), để ranh giới bucket giữ ổn định khi cửa sổ hiển thị di chuyển.

## Các Java class (The Java classes)

Bản hiện thực được chia thành bốn file nhỏ:

* [`SensorSimulator.java`](https://github.com/redis/docs/blob/main/content/develop/use-cases/time-series-dashboard/java-lettuce/SensorSimulator.java) - Định nghĩa cảm biến và sinh sample
* [`AsyncRedisTimeSeriesStore.java`](https://github.com/redis/docs/blob/main/content/develop/use-cases/time-series-dashboard/java-lettuce/AsyncRedisTimeSeriesStore.java) - Các helper Redis TimeSeries dùng Lettuce async
* [`ReactiveRedisTimeSeriesStore.java`](https://github.com/redis/docs/blob/main/content/develop/use-cases/time-series-dashboard/java-lettuce/ReactiveRedisTimeSeriesStore.java) - Các helper Redis TimeSeries dùng Lettuce reactive
* [`DemoServer.java`](https://github.com/redis/docs/blob/main/content/develop/use-cases/time-series-dashboard/java-lettuce/DemoServer.java) - HTTP server cục bộ và giao diện dashboard viết inline

Lettuce không cung cấp helper TimeSeries chuyên dụng trong các command interface cốt lõi, nên cả hai class store đều dùng API cấp thấp `dispatch()` của Lettuce với `TS.CREATE`, `TS.MADD`, `TS.GET` và `TS.RANGE`.

## Mô hình dữ liệu (Data model)

Key của các series dùng pattern sau:

```text
ts:sensor:power_consumption:{sensor_id}
```

Ví dụ:

```text
ts:sensor:power_consumption:power-1
ts:sensor:power_consumption:power-2
ts:sensor:power_consumption:power-3
```

Mỗi time series có các label tương tự như:

```text
site = demo
sensor_type = power_consumption
sensor_id = power-1
zone = north
unit = watts
```

Demo dùng thời gian lưu giữ 12 giây để các biểu đồ trượt về phía trước một cách rõ ràng khi sample cũ hết hạn. Bước thiết lập cũng có tính idempotent (chạy lại nhiều lần vẫn cho cùng kết quả), nên bạn có thể dừng và khởi động lại demo mà không cần dọn dẹp các key time series trước.

## Các lệnh Redis được dùng (Redis commands used)

Bản hiện thực dùng trực tiếp các lệnh time series sau thông qua Lettuce:

* [`TS.CREATE`](https://redis.io/docs/latest/commands/ts.create) - Tạo một time series cho mỗi cảm biến, kèm retention và label
* [`TS.MADD`](https://redis.io/docs/latest/commands/ts.madd) - Thu nạp theo lô số đo từ cả ba cảm biến mỗi 500ms
* [`TS.GET`](https://redis.io/docs/latest/commands/ts.get) - Lấy số đo mới nhất của một cảm biến
* [`TS.RANGE`](https://redis.io/docs/latest/commands/ts.range) - Đọc các sample thô gần đây và các bucket 3 giây đã tổng hợp
* `ALIGN 0` với `TS.RANGE ... AGGREGATION` - Giữ ranh giới bucket ổn định khi cửa sổ hiển thị di chuyển

## Sử dụng async (Async usage)

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;

RedisClient redisClient = RedisClient.create(RedisURI.Builder.redis("localhost", 6379).build());
StatefulRedisConnection<String, String> connection = redisClient.connect();

AsyncRedisTimeSeriesStore store = new AsyncRedisTimeSeriesStore(connection.async(), SensorSimulator.SENSORS);

store.ensureSchema()
    .thenCompose(ignore -> store.addSamples(new SensorSimulator(SensorSimulator.SENSORS).nextSamples()))
    .thenCompose(ignore -> store.dashboardSnapshot())
    .thenAccept(snapshot -> System.out.println(snapshot.get("sensors")))
    .join();

connection.close();
redisClient.shutdown();
```

## Sử dụng reactive (Reactive usage)

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.reactive.RedisReactiveCommands;

RedisClient redisClient = RedisClient.create(RedisURI.Builder.redis("localhost", 6379).build());
StatefulRedisConnection<String, String> connection = redisClient.connect();

ReactiveRedisTimeSeriesStore store = new ReactiveRedisTimeSeriesStore(connection.commands(RedisReactiveCommands.factory()), SensorSimulator.SENSORS);

store.ensureSchema()
    .then(store.addSamples(new SensorSimulator(SensorSimulator.SENSORS).nextSamples()))
    .then(store.dashboardSnapshot())
    .doOnNext(snapshot -> System.out.println(snapshot.get("sensors")))
    .block();

connection.close();
redisClient.shutdown();
```

## Điều kiện tiên quyết (Prerequisites)

Trước khi chạy demo, hãy đảm bảo rằng:

* Redis đang chạy và có thể truy cập được. Mặc định, demo kết nối tới `localhost:6379`.
* Redis deployment của bạn có hỗ trợ time series.
* Lettuce đã có trong project của bạn.

Nếu bạn dùng Maven:

```xml
<dependency>
    <groupId>io.lettuce</groupId>
    <artifactId>lettuce-core</artifactId>
    <version>7.9.0.RELEASE</version>
</dependency>
```

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm bốn file Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/time-series-dashboard/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir time-series-dashboard-demo && cd time-series-dashboard-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/time-series-dashboard/java-lettuce
curl -O $BASE/SensorSimulator.java
curl -O $BASE/AsyncRedisTimeSeriesStore.java
curl -O $BASE/ReactiveRedisTimeSeriesStore.java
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

Biên dịch và chạy demo:

```bash
javac -cp 'lib/*' SensorSimulator.java AsyncRedisTimeSeriesStore.java ReactiveRedisTimeSeriesStore.java DemoServer.java
java -cp '.:lib/*' DemoServer
```

Server nhận các flag tuỳ chọn nếu Redis instance của bạn không ở host và port mặc định:

```bash
java -cp '.:lib/*' DemoServer --redis-host 127.0.0.1 --redis-port 6379 --port 8080
```

Sau khi khởi động server, mở `http://localhost:8080`.

Bản thân demo server dùng store Lettuce async để giữ bản hiện thực gọn gàng, nhưng store reactive cung cấp cùng các thao tác cho các ứng dụng dựa trên Reactor.

Dashboard gọi endpoint snapshot JSON nhiều lần mỗi giây để hiển thị:

* Ba biểu đồ cuộn xếp chồng của các số đo cảm biến thô
* Một dải tóm tắt bucket được căn theo cùng trục thời gian với mỗi biểu đồ
* Giá trị nhỏ nhất, lớn nhất và trung bình của mỗi bucket đang hiển thị
* Một cửa sổ 12 giây đang di chuyển, nơi các sample cũ biến mất khi retention làm chúng hết hạn

Vì biểu đồ và dải tóm tắt bucket dùng chung một thang thời gian đang di chuyển, bạn có thể thấy các sample thô liên quan thế nào tới bucket tổng hợp của chúng mà không phải chuyển màn hình hay đọc một bảng riêng.

## Những điều cần quan sát (What to look for)

Khi xem dashboard, hãy chú ý cách các pattern truy vấn Redis ánh xạ vào giao diện:

* Điểm mới đến mỗi 500ms thông qua `TS.MADD`
* Các biểu đồ hiển thị giá trị thô do `TS.RANGE` trả về
* Các bản tóm tắt bucket dùng `TS.RANGE ... ALIGN 0 AGGREGATION min|max|avg 3000`
* Mép trái của biểu đồ liên tục tiến lên vì retention của time series ngắn
* Ranh giới bucket giữ cố định ngay cả khi cửa sổ hiển thị di chuyển
* Dashboard có thể chạy lại an toàn vì việc tạo series là idempotent

## Vì sao cách bố trí này hiệu quả (Why this shape works well)

Demo này cố ý chỉ dùng ba cảm biến và một khoảng thời gian rất ngắn. Điều đó giữ cho phần trực quan hoá đủ nhỏ để hiểu chỉ trong một cái nhìn, trong khi vẫn minh hoạ được:

* Thu nạp lặp lại với tần suất cao
* Truy vấn lịch sử thô gần đây
* Tổng hợp vào các bucket thời gian cố định
* Retention ngắn và việc hết hạn có thể quan sát được

Với một ví dụ time series đầu tiên, cách này thường dễ hiểu hơn so với một dashboard lớn có nhiều metric, bộ lọc hay bảng.

## Các lưu ý cho production (Production considerations)

Ví dụ này cố ý giữ server và giao diện nhỏ để hành vi của Redis dễ theo dõi. Trong production, bạn thường sẽ muốn thêm:

* Xác thực (authentication) và phân quyền (authorization)
* Tách các tài nguyên tĩnh (static asset) riêng thay vì HTML viết inline
* Báo lỗi tốt hơn và health check
* Retention, kích thước cửa sổ và khoảng tổng hợp phù hợp với từng môi trường triển khai
* Đặt namespace cho key chặt chẽ hơn nếu nhiều ứng dụng dùng chung một Redis deployment

## Tìm hiểu thêm (Learn more)

* [Hướng dẫn Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) - Cài đặt và sử dụng Java client
* [Tổng quan time series](https://redis.io/docs/latest/develop/data-types/timeseries) - Các khái niệm và lệnh time series
* [Lệnh TS.RANGE](https://redis.io/docs/latest/commands/ts.range) - Truy vấn khoảng thô và đã tổng hợp từ một time series
* [Lệnh TS.MADD](https://redis.io/docs/latest/commands/ts.madd) - Thêm nhiều sample trong một lần gọi
* [Lệnh TS.CREATE](https://redis.io/docs/latest/commands/ts.create) - Tạo một time series kèm label và retention
