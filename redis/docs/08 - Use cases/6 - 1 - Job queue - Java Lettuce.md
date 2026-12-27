# Redis job queue với Java (Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/job-queue/java-lettuce/>
> Hiện thực một hàng đợi job dựa trên Redis trong Java với Lettuce

Hướng dẫn này trình bày cách hiện thực một job queue (hàng đợi công việc) dựa trên Redis trong Java với [`Lettuce`](https://redis.io/docs/latest/develop/clients/lettuce). Nó kèm một web server cục bộ nhỏ được xây dựng trên `com.sun.net.httpserver.HttpServer` tiêu chuẩn của Java, để bạn có thể đưa job vào hàng đợi (enqueue), quan sát một nhóm worker xử lý hết chúng, và xem tiến trình thu hồi (reclaimer) khôi phục job từ một lần worker bị crash được mô phỏng.

## Tổng quan (Overview)

Job queue cho phép ứng dụng chuyển các công việc nền — gửi email, xử lý thanh toán, chuyển mã (transcode) ảnh, ML inference, webhook — ra khỏi đường xử lý request. Producer đưa job vào hàng đợi trong vài mili giây rồi trả kết quả cho user; worker lấy job từ hàng đợi và xử lý theo lịch riêng của chúng.

Điều đó mang lại cho bạn:

* Các request phía user có độ trễ thấp, kể cả khi công việc phía sau chậm hoặc tăng đột biến
* Mở rộng theo chiều ngang với nhiều process worker dùng chung một Redis instance
* Phân phối at-least-once (ít nhất một lần), để worker bị crash không làm mất công việc
* Thu hồi theo visibility timeout, tự động trả các job bị kẹt về hàng đợi
* Metadata của job, số lần thử lại và kết quả hoàn thành nằm trong các Redis hash có TTL

Trong ví dụ này, mỗi job được xác định bởi một ID hex ngẫu nhiên, và payload, trạng thái, kết quả của nó nằm trong một Redis hash tại `queue:jobs:job:{id}`. Các ID đang chờ nằm trong một list, các ID đã được nhận chuyển một cách nguyên tử sang list *processing* (đang xử lý), còn các ID đã hoàn thành hoặc thất bại được đưa vào các list lịch sử ngắn.

## Cách hoạt động (How it works)

Luồng xử lý như sau:

1. Ứng dụng gọi `queue.enqueue(payload)`
2. Helper chạy một Lua script duy nhất để ghi hash metadata của job và `LPUSH` job ID vào list pending (đang chờ)
3. Một worker gọi `queue.claim(timeoutMs)`
4. Helper chạy `BLMOVE` để chuyển nguyên tử ID pending kế tiếp sang list processing, và ghi một `claim_token` riêng cho lần nhận này cùng với `claimed_at_ms` vào hash
5. Worker chạy job rồi gọi `queue.complete(job, result)` hoặc `queue.fail(job, error)`
6. `complete` xoá job khỏi list processing, ghi kết quả, và `LPUSH` ID vào lịch sử completed (kèm `LTRIM`, và `EXPIRE` trên hash để dọn dẹp)
7. `fail` hoặc thử lại job (đưa về pending) hoặc chuyển nó sang list failed khi đã hết số lần thử lại

Nếu một worker chết trước khi hoàn thành job, job đó nằm lại trong list processing với `claimed_at_ms` cũ hơn visibility timeout. Một lời gọi định kỳ tới `queue.reclaimStuck()` tìm các job đó và chuyển chúng trở lại pending để worker khác có thể nhận.

Mọi thay đổi trạng thái đều kiểm tra token: một worker đã bị thu hồi job sẽ không thể hoàn thành hay đánh dấu thất bại cho một job mà worker khác đã nhận.

## Helper job queue (The job queue helper)

Class `RedisJobQueue` bọc các thao tác của hàng đợi
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/job-queue/java-lettuce/RedisJobQueue.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import java.util.Map;

RedisClient client = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> conn = client.connect();

RedisJobQueue queue = new RedisJobQueue(conn, "jobs", 5000, 300, 50, 3);

String jobId = queue.enqueue(Map.of(
        "kind", "email",
        "recipient", "alice@example.com"));

// In a worker thread:
RedisJobQueue.ClaimedJob job = queue.claim(1000);
if (job != null) {
    try {
        // ... run the job ...
        queue.complete(job, Map.of("sent_at", "2026-05-11T15:00:00Z"));
    } catch (Exception ex) {
        queue.fail(job, ex.getMessage());
    }
}

// In a periodic sweeper:
List<String> reclaimed = queue.reclaimStuck();
```

### Mô hình dữ liệu (Data model)

Trạng thái của mỗi job nằm trong một Redis hash, cộng với vị trí của nó trong một trong bốn list:

```text
queue:jobs:pending          (list)   pending job IDs, oldest at the right
queue:jobs:processing       (list)   claimed but not yet completed
queue:jobs:completed        (list)   recent successes (LTRIM-capped history)
queue:jobs:failed           (list)   terminally failed jobs
queue:jobs:job:{id}         (hash)   per-job metadata
queue:jobs:events           (pubsub) completion notifications
```

(Lần lượt: list ID job đang chờ, cũ nhất ở bên phải; list job đã được nhận nhưng chưa hoàn thành; list các lần thành công gần đây, lịch sử được giới hạn bằng `LTRIM`; list các job thất bại hẳn; hash metadata của từng job; và channel pub/sub cho thông báo hoàn thành.)

Hash của một job chứa:

```text
queue:jobs:job:9a4f...
  id              = 9a4f...
  payload         = {"kind":"email","recipient":"alice@example.com"}
  status          = pending | processing | completed | failed
  attempts        = 1
  enqueued_at_ms  = 1715441000000
  claimed_at_ms   = 1715441000123
  claim_token     = b3c0d1e2...        (per-claim random token)
  completed_at_ms = 1715441000456
  result          = {"sent_at":"..."}
  last_error      = "smtp timeout"
```

Bản hiện thực dùng:

* [`LPUSH`](https://redis.io/docs/latest/commands/lpush) để thêm job ID mới vào list pending
* [`BLMOVE`](https://redis.io/docs/latest/commands/blmove) để nhận một job vào list processing một cách nguyên tử
* [`LREM`](https://redis.io/docs/latest/commands/lrem) để xoá job đã nhận khỏi list processing khi hoàn thành hoặc thất bại
* [`LTRIM`](https://redis.io/docs/latest/commands/ltrim) để giới hạn độ dài các list lịch sử completed và failed
* [`HSET`](https://redis.io/docs/latest/commands/hset) / [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) cho metadata của job
* [`EXPIRE`](https://redis.io/docs/latest/commands/expire) trên các hash completed và failed để tự động dọn dẹp
* [`PUBLISH`](https://redis.io/docs/latest/commands/publish) trên `queue:jobs:events` để báo hiệu hoàn thành
* [Lua scripting](https://redis.io/docs/latest/develop/programmability/eval-intro) ([`EVAL`](https://redis.io/docs/latest/commands/eval)) cho các luồng enqueue, complete, fail và reclaim, để mỗi luồng chạy nguyên tử trên list processing và hash metadata

## Vì sao dùng Lua cả cho enqueue (Why we use Lua for enqueue too)

Bản hiện thực tham khảo bằng redis-py đưa job vào hàng đợi bằng một pipeline hai lệnh (`HSET` + `LPUSH`). Trên một `StatefulRedisConnection` duy nhất của Lettuce được dùng chung giữa các thread xử lý HTTP, các pipeline lệnh từ những thread khác nhau có thể bị đan xen response trên đường truyền. Điều đó không phải vấn đề về tính đúng đắn với hai lệnh không liên quan đến nhau, nhưng nó khiến việc suy luận về trạng thái hàng đợi nhìn thấy được khi có đồng thời trở nên khó hơn.

Bản port này bọc hai lệnh của enqueue trong một Lua script duy nhất, để việc ghi hash metadata và việc đẩy vào list pending là nguyên tử trên server. Điều đó giữ cho demo không cần khoá (lock-free) mà không phải tuần tự hoá các lời gọi enqueue sau một `ReentrantLock`, và nó khớp với pattern đã dùng cho `complete`, `fail` và `reclaim`.

Với code production, hãy ưu tiên dùng connection pool thay vì một kết nối dùng chung: xem [Sử dụng trong production](https://redis.io/docs/latest/develop/use-cases/job-queue/java-lettuce/#production-usage) bên dưới.

## Đưa job vào hàng đợi (Enqueueing jobs)

`enqueue()` chạy một Lua script ghi hash metadata và đẩy job ID vào list pending chỉ trong một lần round trip:

```java
public String enqueue(Map<String, Object> payload) {
    String jobId = randomHex(8);
    long now = System.currentTimeMillis();
    String payloadJson = JsonUtil.toJson(payload);

    String[] keys = { metaKey(jobId), pendingKey };
    String[] argv = { jobId, payloadJson, Long.toString(now) };

    conn.sync().eval(ENQUEUE_SCRIPT, ScriptOutputType.INTEGER, keys, argv);
    return jobId;
}
```

Payload được lưu dưới dạng JSON, để hàng đợi có thể chứa các cấu trúc lồng nhau tuỳ ý mà không phải ép mọi field vào một hash.

## Nhận job bằng BLMOVE (Claiming jobs with BLMOVE)

Worker chặn (block) cho tới khi có job, rồi lấy nó ra khỏi list pending và đẩy vào list processing một cách nguyên tử. `BLMOVE` làm cả hai việc trong một lời gọi Redis duy nhất. (`BRPOPLPUSH` đã bị đánh dấu deprecated từ Redis 6.2+; `BLMOVE` với `rightLeft()` là phương án thay thế hiện đại.)

```java
public ClaimedJob claim(long timeoutMs) {
    double timeoutSeconds = Math.max(timeoutMs / 1000.0, 0.1);
    RedisCommands<String, String> sync = conn.sync();
    String jobId = sync.blmove(pendingKey, processingKey,
            LMoveArgs.Builder.rightLeft(), timeoutSeconds);
    if (jobId == null) {
        return null;
    }

    String token = randomHex(8);
    long now = System.currentTimeMillis();
    String meta = metaKey(jobId);

    Map<String, String> updates = new LinkedHashMap<>();
    updates.put("status", "processing");
    updates.put("claimed_at_ms", Long.toString(now));
    updates.put("claim_token", token);
    sync.hset(meta, updates);
    sync.hincrby(meta, "attempts", 1);
    Map<String, String> hash = sync.hgetall(meta);

    Map<String, Object> payload = JsonUtil.parseObject(hash.getOrDefault("payload", "{}"));
    int attempts = Integer.parseInt(hash.getOrDefault("attempts", "1"));
    return new ClaimedJob(jobId, payload, attempts, token);
}
```

`claim_token` là bằng chứng sở hữu của worker cho lần thử này. Mọi thay đổi trạng thái sau đó (complete, fail) đều kiểm tra nó trước khi đụng tới list processing, nên một worker bị treo quá visibility timeout không thể can thiệp vào worker mới đã nhận job.

## Hoàn thành job (Completing jobs)

`complete()` chạy một Lua script để việc xoá khỏi list processing, việc ghi metadata và việc đẩy vào lịch sử diễn ra nguyên tử:

```java
public boolean complete(ClaimedJob job, Map<String, Object> result) {
    String[] keys = { metaPrefix, processingKey, completedKey };
    String[] argv = {
            job.id,
            job.claimToken,
            "completed",
            Long.toString(System.currentTimeMillis()),
            JsonUtil.toJson(result),
            Integer.toString(completedTtl),
            Integer.toString(completedHistory),
    };
    Long ok = conn.sync().eval(COMPLETE_SCRIPT, ScriptOutputType.INTEGER, keys, argv);
    if (ok == null || ok == 0L) {
        return false;
    }
    publishEvent(job.id, "completed");
    return true;
}
```

Lua script kiểm tra token trước tiên và trả về `0` nếu worker không còn sở hữu job (vì reclaimer đã chuyển nó trở lại pending). Hash metadata cũng được đặt `EXPIRE` để các job đã hoàn thành được dọn dẹp tự động.

## Thất bại và thử lại (Failing and retrying)

`fail()` hoặc thử lại job (đưa về pending) hoặc chuyển nó sang list failed khi đã hết số lần thử lại:

```java
public boolean fail(ClaimedJob job, String error) {
    boolean retry = job.attempts < maxAttempts;
    String[] keys = { metaPrefix, processingKey, pendingKey, failedKey };
    String[] argv = {
            job.id, job.claimToken, error,
            Long.toString(System.currentTimeMillis()),
            Integer.toString(completedTtl),
            Integer.toString(completedHistory),
            retry ? "1" : "0",
    };
    Long result = conn.sync().eval(FAIL_SCRIPT, ScriptOutputType.INTEGER, keys, argv);
    return result != null && result != 0L;
}
```

Bộ đếm số lần thử được tăng ở mỗi lần `claim()`, nên một job thất bại ba lần sẽ được chuyển sang list failed với `attempts = 3` và `last_error` cuối cùng được giữ lại.

## Thu hồi các job bị kẹt (Reclaiming stuck jobs)

Nếu một worker chết giữa chừng khi đang xử lý job — process bị kill, máy mất điện, mạng bị phân mảnh (partition) — job đó nằm lại trong list processing với `claimed_at_ms` không bao giờ tiến lên. Một lời gọi định kỳ tới `reclaimStuck()` duyệt list processing và chuyển mọi job đã quá visibility timeout trở lại pending:

```java
public List<String> reclaimStuck() {
    String[] keys = { pendingKey, processingKey, metaPrefix };
    String[] argv = {
            Long.toString(System.currentTimeMillis()),
            Long.toString(visibilityMs),
    };
    List<Object> raw = conn.sync().eval(RECLAIM_SCRIPT, ScriptOutputType.MULTI, keys, argv);
    List<String> reclaimed = new ArrayList<>();
    if (raw != null) {
        for (Object item : raw) {
            if (item != null) reclaimed.add(item.toString());
        }
    }
    return reclaimed;
}
```

Lua script cũng xử lý một race condition hẹp hơn: một worker bị crash trong khoảng giữa `BLMOVE` và lúc ghi `claimed_at_ms`. Các job đó được thu hồi sau `2 × visibility_ms`, dùng `enqueued_at_ms` làm bộ đếm thời gian dự phòng, nên chúng không bị bỏ mặc mãi mãi.

## Thống kê và lịch sử (Stats and history)

`stats()` báo cáo độ sâu của hàng đợi cùng các bộ đếm theo từng process:

```java
public Map<String, Object> stats() {
    RedisCommands<String, String> sync = conn.sync();
    long pending = sync.llen(pendingKey);
    long processing = sync.llen(processingKey);
    long completed = sync.llen(completedKey);
    long failed = sync.llen(failedKey);
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("enqueued_total", enqueuedTotal);
    out.put("completed_total", completedTotal);
    out.put("failed_total", failedTotal);
    out.put("reclaimed_total", reclaimedTotal);
    out.put("pending_depth", pending);
    out.put("processing_depth", processing);
    out.put("completed_depth", completed);
    out.put("failed_depth", failed);
    out.put("visibility_ms", visibilityMs);
    return out;
}
```

Các list completed và failed được giới hạn qua `LTRIM` để chúng không bao giờ tăng không giới hạn; một deployment thực tế cũng sẽ ghi các event hoàn thành vào một audit log lưu lâu hơn nếu cần.

## Điều kiện tiên quyết (Prerequisites)

* Redis 6.2 trở lên chạy cục bộ ở port mặc định (6379). `BLMOVE` được bổ sung từ 6.2; với các phiên bản cũ hơn, hãy thay nó bằng `BRPOPLPUSH` trong `claim()`.
* JDK 17 trở lên.
* Lettuce 6.1+ và các dependency lúc chạy của nó (`netty-*`, `reactor-core`, `reactive-streams`).

Thêm Lettuce vào project của bạn:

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

## Chạy demo (Running the demo)

### Lấy các file source (Get the source files)

Demo gồm bốn file source Java. Tải chúng từ [thư mục source `java-lettuce`](https://github.com/redis/docs/tree/main/content/develop/use-cases/job-queue/java-lettuce) trên GitHub, hoặc lấy bằng `curl`:

```bash
mkdir job-queue-demo && cd job-queue-demo
BASE=https://raw.githubusercontent.com/redis/docs/main/content/develop/use-cases/job-queue/java-lettuce
curl -O $BASE/RedisJobQueue.java
curl -O $BASE/JobWorker.java
curl -O $BASE/WorkerPool.java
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

Từ thư mục đó, biên dịch source và chạy server:

```bash
javac -cp "lib/*" -d build RedisJobQueue.java JobWorker.java WorkerPool.java DemoServer.java
java -cp "build:lib/*" DemoServer --port 8794 --visibility-ms 5000
```

Bạn sẽ thấy:

```text
Redis job-queue demo server listening on http://127.0.0.1:8794
Using Redis at localhost:6379
Visibility timeout: 5000 ms
```

Mở [http://127.0.0.1:8794](http://127.0.0.1:8794) trong trình duyệt. Bạn có thể:

* Đưa vào hàng đợi các job thuộc nhiều loại khác nhau (email, webhook, thumbnail, invoice) theo lô.
* Khởi động một nhóm worker với số lượng, độ trễ xử lý, và tỷ lệ *thất bại* / *treo* có thể cấu hình. Tỷ lệ treo khác 0 sẽ mô phỏng việc worker bị crash.
* Nhấn **Run reclaim sweep** để chuyển mọi job processing đã quá thời gian trở lại pending.
* Quan sát các list pending / processing / completed / failed được cập nhật mỗi 800 ms.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`. Bạn cũng có thể tinh chỉnh visibility timeout bằng `--visibility-ms` và chọn một tiền tố key Redis khác bằng `--queue-name`.

## Nhóm worker giả lập (The mock worker pool)

Demo có kèm một `JobWorker` và `WorkerPool` nhỏ ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/job-queue/java-lettuce/JobWorker.java), [WorkerPool.java](https://github.com/redis/docs/blob/main/content/develop/use-cases/job-queue/java-lettuce/WorkerPool.java)), đóng vai cho bất kỳ công việc nền thực tế nào mà ứng dụng của bạn sẽ chạy. Mỗi worker:

* Chặn trên `queue.claim()` để chờ job mới.
* Sleep trong `workLatencyMs` để mô phỏng việc xử lý.
* Hoặc hoàn thành thành công, hoặc thất bại (gọi `queue.fail()`), hoặc *treo* — trả về mà không hoàn thành cũng không đánh dấu thất bại cho job, để reclaimer phải khôi phục nó.

Các nút điều chỉnh `failRate` và `hangRate` cho phép bạn quan sát hành vi phân phối at-least-once và thu hồi ngay trên giao diện mà không phải viết code test.

## Sử dụng trong production (Production usage)

### Dùng connection pool, không dùng kết nối dùng chung (Use a connection pool, not a shared connection)

Demo dùng chung một `StatefulRedisConnection` giữa các HTTP handler và các thread worker để giữ code gọn gàng. Điều đó có hai hệ quả đáng biết:

* Lời gọi `claim()` dùng `BLMOVE`, thứ chặn kết nối dùng chung trong tối đa khoảng timeout của việc nhận job. Với nhiều worker dùng chung một kết nối, thông lượng nhận job bị tuần tự hoá. Demo dùng timeout 500ms để kết nối vẫn phản hồi các lệnh khác, nhưng một deployment thực tế sẽ muốn mỗi worker sở hữu một kết nối riêng.
* Transaction của Lettuce (`MULTI`/`EXEC`) gắn với kết nối, nên bất kỳ code nào dùng chúng cũng sẽ phải tuần tự hoá sau một `ReentrantLock`. Bản port này tránh hoàn toàn `MULTI`/`EXEC` — các thao tác nhiều lệnh (`enqueue`, `complete`, `fail`, `reclaim`) đều chạy dưới dạng Lua script.

Trong production, hãy dùng `ConnectionPoolSupport.createGenericObjectPool(redisClient::connect, poolConfig)` và lấy một kết nối cho mỗi worker (và cho mỗi request handler nếu bạn muốn các pipeline hoàn toàn đồng thời):

```java
GenericObjectPoolConfig<StatefulRedisConnection<String, String>> config = new GenericObjectPoolConfig<>();
config.setMaxTotal(32);
GenericObjectPool<StatefulRedisConnection<String, String>> pool =
        ConnectionPoolSupport.createGenericObjectPool(client::connect, config);

try (StatefulRedisConnection<String, String> conn = pool.borrowObject()) {
    new RedisJobQueue(conn, "jobs", 5000, 300, 50, 3).enqueue(payload);
}
```

### Chọn visibility timeout khớp với độ trễ job trong trường hợp xấu nhất (Choose a visibility timeout that matches your worst-case job latency)

Visibility timeout phải vượt quá thời gian chạy job thực tế lâu nhất, kèm biên an toàn. Nếu quá ngắn, một worker khoẻ mạnh đang chạy một job chậm sẽ bị nhân đôi công việc khi reclaimer chạy. Nếu quá dài, một lần crash thực sự sẽ mất nhiều thời gian hơn để phát hiện. Phần lớn các deployment production dùng một giá trị riêng cho từng hàng đợi, được tinh chỉnh theo độ trễ job ở phân vị thứ 99 — ví dụ: 2 phút cho email và 30 phút cho chuyển mã video.

### Chạy reclaimer theo lịch (Run the reclaimer on a schedule)

Demo chỉ thu hồi khi bạn nhấn nút. Trong production, hãy chạy `reclaimStuck()` từ một `ScheduledExecutorService` (vài giây một lần cho các hàng đợi nhanh, mỗi phút một lần cho các hàng đợi chậm), hoặc từ mỗi worker trước khi nó chặn trên `claim()`. Cả hai pattern đều hoạt động, miễn là có *ai đó* chạy lượt quét.

### Dùng database Redis hoặc tiền tố key riêng cho mỗi hàng đợi (Use a separate Redis database or key prefix per queue)

Helper nhận tham số `queueName` để bạn có thể chạy nhiều hàng đợi độc lập trên một Redis instance — ví dụ: mỗi mức ưu tiên một hàng đợi, hoặc mỗi loại job một hàng đợi. Giữ các key của hàng đợi dưới một tiền tố có namespace rõ ràng (ở đây là `queue:jobs:*`) để chúng dễ kiểm tra và dễ xoá mà không đụng tới dữ liệu ứng dụng.

### Giới hạn lịch sử completed và failed (Cap the completed and failed history)

Demo giữ 50 job ID completed và 50 job ID failed gần nhất qua `LTRIM`. Nếu bạn cần lịch sử dài hơn cho mục đích kiểm toán (audit), hãy ghi các event hoàn thành vào một Redis Stream riêng (hoặc một store bên ngoài) và giữ lịch sử trong hàng đợi ngắn. Consumer group của Stream cho bạn cùng ngữ nghĩa fan-out với lịch sử phong phú hơn nhiều.

### Tinh chỉnh `maxAttempts` theo từng loại job (Tune `maxAttempts` per job kind)

Một giá trị chung `maxAttempts = 3` là mặc định hợp lý cho các lỗi tạm thời (network timeout, rate limit). Các job giao tiếp với hệ thống bên ngoài không idempotent — ví dụ: tạo một giao dịch thanh toán (charge) trên Stripe — cần hoặc là idempotency key ở tầng ứng dụng, hoặc là số lần thử lại thấp hơn nhiều. Helper cung cấp `maxAttempts` để mỗi hàng đợi có thể chọn chính sách riêng.

### Kiểm tra trực tiếp trạng thái hàng đợi trong Redis (Inspect queue state directly in Redis)

Vì hàng đợi chỉ là các list và hash, bạn có thể kiểm tra nó bằng `redis-cli`:

```bash
# How many pending jobs?
redis-cli LLEN queue:jobs:pending

# Look at the next 5 jobs to be picked up.
redis-cli LRANGE queue:jobs:pending -5 -1

# Read a job's metadata.
redis-cli HGETALL queue:jobs:job:9a4f0d1c

# How many jobs are currently being processed?
redis-cli LLEN queue:jobs:processing

# Clear everything for this queue (be careful — this deletes work).
redis-cli --scan --pattern 'queue:jobs:*' | xargs redis-cli DEL
```

(Lần lượt: đếm số job đang chờ; xem 5 job kế tiếp sẽ được nhận; đọc metadata của một job; đếm số job đang được xử lý; và xoá toàn bộ dữ liệu của hàng đợi này — cẩn thận, lệnh cuối sẽ xoá công việc.)

## Tìm hiểu thêm (Learn more)

Ví dụ này dùng các lệnh Redis sau:

* [`LPUSH`](https://redis.io/docs/latest/commands/lpush) để đưa một job ID vào hàng đợi.
* [`BLMOVE`](https://redis.io/docs/latest/commands/blmove) để nhận một job vào list processing một cách nguyên tử.
* [`LREM`](https://redis.io/docs/latest/commands/lrem) để xoá một job khỏi list processing khi hoàn thành hoặc thất bại.
* [`LRANGE`](https://redis.io/docs/latest/commands/lrange) và [`LLEN`](https://redis.io/docs/latest/commands/llen) để đọc độ sâu hàng đợi và nội dung list.
* [`LTRIM`](https://redis.io/docs/latest/commands/ltrim) để giới hạn lịch sử completed và failed.
* [`HSET`](https://redis.io/docs/latest/commands/hset) và [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) cho metadata của job.
* [`HINCRBY`](https://redis.io/docs/latest/commands/hincrby) cho bộ đếm số lần thử.
* [`EXPIRE`](https://redis.io/docs/latest/commands/expire) để tự động dọn dẹp các job completed và failed.
* [`PUBLISH`](https://redis.io/docs/latest/commands/publish) cho thông báo job hoàn thành.
* [`EVAL`](https://redis.io/docs/latest/commands/eval) cho các luồng enqueue, complete, fail và reclaim nguyên tử.

Xem [tài liệu Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) để có tham chiếu đầy đủ về client.
