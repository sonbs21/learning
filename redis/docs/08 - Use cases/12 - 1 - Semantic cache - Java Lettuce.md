# Redis semantic cache với Lettuce (Redis semantic cache with Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/semantic-cache/java-lettuce/>
> Xây dựng một semantic cache cho phản hồi LLM dựa trên Redis trong Java với Lettuce và DJL

Hướng dẫn này trình bày cách xây dựng một semantic cache (cache theo ngữ nghĩa) nhỏ dựa trên Redis cho các phản hồi của LLM trong Java với [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) và [DJL (Deep Java Library)](https://djl.ai/), chạy encoder [`sentence-transformers/all-MiniLM-L6-v2`](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) cục bộ trên PyTorch. Nó kèm một web server cục bộ được xây dựng bằng `com.sun.net.httpserver.HttpServer` tiêu chuẩn của JDK, để bạn có thể gửi các prompt được diễn đạt lại (paraphrase) tới một LLM giả lập, quan sát cache quyết định hit hay miss, điều chỉnh ngưỡng khoảng cách cosine, và thấy độ trễ cùng số token tiết kiệm được cộng dồn lên.

## Tổng quan (Overview)

Mỗi entry trong cache được lưu dưới dạng một Redis [Hash](https://redis.io/docs/latest/develop/data-types/hashes) duy nhất tại `cache:<id>`. Hash chứa prompt gốc, phản hồi của LLM, các byte `float32` thô của embedding 384 chiều của prompt, và các field metadata — tenant, locale, phiên bản model, cờ an toàn (safety) — cộng với `created_ts` và `hit_count`. Một index [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) duy nhất bao phủ field embedding và mọi field metadata, nên một lời gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) với mệnh đề `KNN` thực hiện cả tra cứu vector *lẫn* lọc trước TAG trong cùng một round trip — không cần join giữa các store.

Việc tra cứu có ngưỡng: [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) luôn trả về entry gần nhất thoả các bộ lọc, nhưng ứng dụng chỉ phục vụ nó như một hit khi khoảng cách cosine được báo cáo nhỏ hơn hoặc bằng `distanceThreshold`. Bất cứ thứ gì xa hơn đều bị coi là miss; bên gọi chạy LLM và ghi prompt, phản hồi và embedding mới trở lại theo cùng mẫu key, kèm một TTL.

Embedder là [DJL](https://djl.ai/) nạp model PyTorch [`sentence-transformers/all-MiniLM-L6-v2`](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) từ model zoo của DJL. Đây chính là encoder 384 chiều mà [ví dụ Python](https://redis.io/docs/latest/develop/use-cases/semantic-cache/redis-py), [ví dụ Node.js](https://redis.io/docs/latest/develop/use-cases/semantic-cache/nodejs) và [ví dụ Jedis](https://redis.io/docs/latest/develop/use-cases/semantic-cache/java-jedis) sử dụng. Embedding do bốn bản hiện thực tạo ra là tương đương về ngữ nghĩa — khoảng cách giữa các câu diễn đạt lại chỉ khác nhau ở chữ số thập phân thứ tư — nên một cache được nạp bởi demo này có thể được truy vấn bởi demo khác trên cùng một Redis instance.

Điều đó mang lại cho bạn:

* Một round trip duy nhất cho việc tra cứu — vector KNN + lọc trước theo metadata trong một [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search).
* Vài chục mili giây khi hit so với một lời gọi LLM mất nhiều giây khi miss; bước embedding là nút thắt cổ chai trong cả hai trường hợp, và đó là chi phí phía model, không phải phía Redis.
* Cô lập theo tenant, locale và phiên bản model được thực thi ngay trong câu truy vấn, không phải trong code ứng dụng — một lượt ghi dưới tenant này không thể được phục vụ cho tenant khác.
* Bộ nhớ có giới hạn: mọi entry đều có TTL [`EXPIRE`](https://redis.io/docs/latest/commands/expire), và một [chính sách eviction](https://redis.io/docs/latest/develop/reference/eviction) ở cấp database (LRU / LFU) giới hạn kích thước cache khi bộ nhớ bị áp lực.

## Cách hoạt động (How it works)

Một truy vấn đi qua ba giai đoạn: **embed**, **tra cứu**, và (khi miss) **gọi LLM rồi ghi lại**.

### Đường hit — mục tiêu (Hit path (the goal))

1. Ứng dụng gọi `embedder.encodeOne(prompt)` để biến văn bản đầu vào thành một `float[]` 384 chiều.
2. `cache.lookup(queryVec, tenant, locale, modelVersion, "ok", threshold)` chạy [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) với một bộ lọc trước TAG và mệnh đề `KNN 1`. Redis trả về prompt đã cache gần nhất thoả các bộ lọc, kèm khoảng cách cosine của nó.
3. Nếu khoảng cách nhỏ hơn hoặc bằng ngưỡng, cache trả về một `CacheHit` chứa phản hồi đã cache. Helper cũng chạy [`HINCRBY`](https://redis.io/docs/latest/commands/hincrby) trên `hit_count` và làm mới [`EXPIRE`](https://redis.io/docs/latest/commands/expire) bên trong một [`MULTI/EXEC`](https://redis.io/docs/latest/commands/multi), để một câu trả lời được dùng thường xuyên giữ được TTL của nó và giao diện demo có thể thấy entry nào đang gánh tải.
4. LLM hoàn toàn không được gọi. Ứng dụng trả phản hồi đã cache cho user.

### Đường miss (Miss path)

Khi khoảng cách lớn hơn ngưỡng — hoặc hoàn toàn không có ứng viên nào trong phạm vi — helper trả về một `CacheMiss`, mang theo khoảng cách của ứng viên gần nhất (nếu có) để ghi log. Sau đó ứng dụng:

1. Gọi LLM với prompt.
2. Gọi `cache.put(prompt, response, embedding, tenant, locale, modelVersion, ...)`. Embedding mà lượt tra cứu đã dùng được tái sử dụng — không encode lại. Helper ghi Hash bằng [`HSET`](https://redis.io/docs/latest/commands/hset) và một TTL [`EXPIRE`](https://redis.io/docs/latest/commands/expire) bên trong một [`MULTI/EXEC`](https://redis.io/docs/latest/commands/multi) duy nhất, để entry không bao giờ được ghi vào mà thiếu TTL khi có lỗi giữa chừng.
3. Trả phản hồi của LLM cho user. Prompt tương tự về ngữ nghĩa tiếp theo trong cùng phạm vi metadata sẽ là một hit.

## Helper cache (The cache helper)

Class `RedisSemanticCache` bọc index Redis Search và luồng tra cứu / ghi
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/semantic-cache/java-lettuce/src/main/java/com/redis/semcache/RedisSemanticCache.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import com.redis.semcache.RedisSemanticCache;
import com.redis.semcache.LocalEmbedder;
import com.redis.semcache.LookupResult;
import com.redis.semcache.CacheHit;

RedisClient client = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<byte[], byte[]> connection =
        client.connect(ByteArrayCodec.INSTANCE);

LocalEmbedder embedder = LocalEmbedder.create();   // sentence-transformers/all-MiniLM-L6-v2

RedisSemanticCache cache = new RedisSemanticCache(
        connection,
        "semcache:idx",
        "cache:",
        384,
        0.5,    // cosine distance, lower = stricter
        3600    // TTL in seconds (one hour)
);

// One-time index setup (idempotent).
cache.createIndex();

// 1) Embed the prompt.
String prompt = "How do I return an item?";
float[] queryVec = embedder.encodeOne(prompt);

// 2) Look up under a metadata scope. The TAG filter and the KNN
//    travel together in one FT.SEARCH.
LookupResult result = cache.lookup(
        queryVec, "acme", "en", "gpt-4.5-2026", "ok", null);

String response;
if (result instanceof CacheHit hit) {
    response = hit.response();
    System.out.printf("hit (%.3f): %s%n", hit.distance(), response);
} else {
    // 3a) Miss — call the LLM. (Use your real client here.)
    response = callLlm(prompt);

    // 3b) Cache the new entry. Reuses the same embedding bytes the
    //     lookup used, so we don't pay the encoder twice.
    cache.put(
            prompt,
            response,
            queryVec,
            "acme",
            "en",
            "gpt-4.5-2026",
            "ok",
            null,   // ttl override (null = default)
            null    // entry id (null = generated)
    );
}
```

Tóm tắt các comment trong code trên:

* `0.5` là ngưỡng khoảng cách cosine (càng thấp càng chặt); `3600` là TTL tính bằng giây (một giờ). `createIndex()` chỉ cần chạy một lần và idempotent.
* Bước 1: embed prompt. Bước 2: tra cứu trong một phạm vi metadata — bộ lọc TAG và KNN đi cùng nhau trong một `FT.SEARCH`.
* Bước 3a: miss thì gọi LLM (thay bằng client thật của bạn). Bước 3b: cache entry mới, tái sử dụng chính các byte embedding mà lượt tra cứu đã dùng, để không phải tốn encoder hai lần.
* Hai tham số `null` cuối: ghi đè TTL (`null` = mặc định) và ID entry (`null` = tự sinh).

Kết nối dùng `ByteArrayCodec` của Lettuce để các byte float-32 nhị phân của embedding có thể nằm chung một mapping `HSET` với các field văn bản UTF-8 mà không cần kết nối thứ hai.

### Mô hình dữ liệu (Data model)

Mỗi entry trong cache là một Redis Hash. Field vector là các byte `float32` little-endian thô — không bọc JSON — vì cách mã hoá vector của Redis Search đòi hỏi đúng như vậy. Helper đóng gói `float[]` bằng một `ByteBuffer` với `ByteOrder.LITTLE_ENDIAN`, khớp với các byte mà Redis Search đọc và giống hệt cách mã hoá mà các bản port Python và Node ghi ra.

```text
cache:7c3f8a1b9e02
  prompt=How do I return an item?
  response=You can return any unworn item within 30 days...
  tenant=acme
  locale=en
  model_version=gpt-4.5-2026
  safety=ok
  created_ts=1715990400.123
  hit_count=4
  embedding=<384 × float32 little-endian bytes>
```

Schema của index Redis Search coi mọi field là có thể truy vấn theo kiểu tự nhiên của nó:

```text
FT.CREATE semcache:idx
  ON HASH PREFIX 1 cache:
  SCHEMA
    prompt         TEXT
    response       TEXT
    tenant         TAG
    locale         TAG
    model_version  TAG
    safety         TAG
    created_ts     NUMERIC SORTABLE
    hit_count      NUMERIC SORTABLE
    embedding      VECTOR HNSW 6 TYPE FLOAT32 DIM 384 DISTANCE_METRIC COSINE
```

### Câu truy vấn (The query)

Việc tra cứu là một truy vấn lai (hybrid): một biểu thức lọc trước TAG trong ngoặc đơn, rồi `=>[KNN 1 @embedding $vec]`. Với `DIALECT 2`, Redis áp dụng bộ lọc trước và chỉ xếp hạng KNN trên các document khớp. Lettuce có một method [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) có kiểu là `ftSearch`, nên helper xây câu truy vấn bằng `SearchArgs` và gửi nó trên cùng kết nối `byte[]`. Tham số nhị phân `$vec` được truyền qua `SearchArgs.Builder.param(...)`:

```java
SearchArgs<byte[]> args = SearchArgs.<byte[]>builder()
        .param("vec", LocalEmbedder.toBytes(queryVec))
        .returnField("prompt").returnField("response")
        .returnField("tenant").returnField("locale")
        .returnField("model_version").returnField("hit_count")
        .returnField("distance")
        .sortBy(SortByArgs.builder().attribute("distance").build())
        .limit(0, 1)
        .dialect(QueryDialects.DIALECT2)
        .build();

SearchReply<byte[]> reply = sync.ftSearch(
        "semcache:idx",
        "(@tenant:{acme} @locale:{en} @model_version:{gpt\\-4\\.5\\-2026} @safety:{ok})"
                + "=>[KNN 1 @embedding $vec AS distance]",
        args
);
```

`distance` là *khoảng cách* cosine (0 nghĩa là giống hệt, 2 nghĩa là ngược hẳn). Kết quả được sắp xếp tăng dần, nên dòng đầu tiên là ứng viên gần nhất. Ứng dụng so sánh `distance` với ngưỡng và quyết định hit hay miss trong code của user — Redis trả về dòng đó trong cả hai trường hợp, và việc coi nó là hit hay miss là một quyết định chính sách thuộc về helper cache, không phải một bộ lọc phía server.

Bản thân index được tạo bằng method có kiểu `ftCreate`, và `dropIndex` dùng `ftDropindex`. `FT.INFO` là lệnh Redis Search duy nhất mà Lettuce không có method có kiểu, nên `indexInfo()` của helper gửi nó bằng `dispatch()` với một `ProtocolKeyword` tự định nghĩa.

## LLM giả lập (The mock LLM)

Để độ trễ và số token tiết kiệm được hiện rõ mà không cần API key, `MockLLM.java` cung cấp một bản thay thế có tính tất định (deterministic)
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/semantic-cache/java-lettuce/src/main/java/com/redis/semcache/MockLLM.java)):

```java
import com.redis.semcache.MockLLM;

MockLLM llm = new MockLLM("gpt-4.5-2026", 1500.0);
MockLLM.Response response = llm.complete("What is your return policy?");
// response.response()      — the templated answer text
// response.latencyMs()     — wall-clock time the call took
// response.totalTokens()   — estimated prompt + completion tokens
```

(Lần lượt: văn bản câu trả lời theo mẫu; thời gian thực mà lời gọi đã tốn; ước lượng tổng số token của prompt + phần hoàn thành.)

Bản giả lập sleep trong khoảng độ trễ đã cấu hình, rồi khớp từ khoá với một bảng FAQ nhỏ để tạo câu trả lời. Sự chậm cố ý này là thứ khiến một lượt hit rẻ hơn rõ rệt so với một lượt miss trong demo. Trong code production, bạn sẽ thay `MockLLM` bằng client thật mà bạn chọn — một lời gọi HTTP tới OpenAI, Anthropic, một endpoint vLLM tự host, bất cứ thứ gì — mà không cần thay đổi helper cache.

## Nạp sẵn cache (Pre-seeding the cache)

Trong một deployment thực tế, cache được lấp đầy một cách tự nhiên: một câu hỏi lần đầu là miss, LLM trả lời, và phản hồi được ghi lại. Với demo, `SeedCache.java` nạp sẵn một tập nhỏ các prompt FAQ chuẩn, để ngay truy vấn đầu tiên đã trúng một hit
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/semantic-cache/java-lettuce/src/main/java/com/redis/semcache/SeedCache.java)):

```java
import com.redis.semcache.SeedCache;

cache.createIndex();
SeedCache.seed(cache, embedder, "acme", "en", "gpt-4.5-2026");
```

Danh sách seed lưu cách diễn đạt chuẩn của mỗi câu hỏi ("What is your return policy?"). Các câu diễn đạt lại của bất kỳ prompt nào trong số này ("How do I return an item?", "Can I get a refund?") được embed gần với entry chuẩn, nên lượt tra cứu cache phục vụ phản hồi đã lưu mà không bao giờ phải gọi model.

## Demo tương tác (The interactive demo)

`DemoServer.java` chạy một HTTP server được xây dựng trên `com.sun.net.httpserver.HttpServer` của JDK — không Spring, không Jetty, không framework nhúng nào. Trang HTML cho phép bạn:

* Gõ một prompt và bật/tắt metadata: tenant, locale, phiên bản model. Mỗi tổ hợp là một namespace cache riêng bên trong cùng một index.
* Kéo thanh ngưỡng khoảng cách cosine và thấy các hit chuyển thành miss (và ngược lại) trên cùng một prompt, với khoảng cách thực tế được báo cáo ở mỗi truy vấn.
* Gửi bằng **Ask** để chạy toàn bộ đường hit-hoặc-miss (gọi LLM khi miss, ghi câu trả lời lại). Gửi bằng **Lookup only (no LLM)** để thử nhiều ngưỡng trên một prompt cố định mà không làm bẩn cache.
* Quan sát khung tích luỹ tăng dần: tổng số truy vấn, số cache hit, số cache miss, tỷ lệ hit, số token không phải tiêu, số mili giây không phải chờ LLM.
* Kiểm tra mọi entry đã cache, bao gồm TTL còn lại và tổng số lần hit, và xoá từng entry để mô phỏng eviction.

Server giữ một `LocalEmbedder`, một `RedisSemanticCache` và một `MockLLM` trong suốt vòng đời process. Trang HTML được dùng chung với các demo Python, Node.js, Go và Jedis; bản build nhúng `index.html` từ thư mục gốc của project dưới dạng một classpath resource, để file jar chạy được từ bất kỳ thư mục làm việc nào. Các endpoint:

| Endpoint        | Chức năng                                                                     |
|-----------------|-------------------------------------------------------------------------------|
| `GET  /state`   | Thông tin index và danh sách đầy đủ các entry đã cache.                       |
| `POST /query`   | Embed prompt, chạy `FT.SEARCH`, khi miss thì gọi LLM và ghi lại.              |
| `POST /reset`   | Xoá mọi entry đã cache và nạp lại từ danh sách FAQ.                           |
| `POST /drop`    | Xoá một entry đã cache theo id.                                               |

## Chạy demo cục bộ (Run the demo locally)

1.  Clone repository [`redis/docs`](https://github.com/redis/docs) và chuyển vào thư mục
    ví dụ:

    ```bash
    git clone https://github.com/redis/docs.git
    cd docs/content/develop/use-cases/semantic-cache/java-lettuce
    ```

2.  Đảm bảo có một Redis instance với module Redis Search đang chạy cục bộ ở
    port 6379. Cả [Redis Stack](https://redis.io/docs/latest/operate/oss_and_stack/install/install-stack) lẫn
    [Redis 8 có Search](https://redis.io/docs/latest/develop/ai/search-and-query) đều dùng được.

3.  Build project bằng Maven. Bước này kéo về Lettuce, DJL và các thư viện native
    PyTorch. Lần build đầu tiên mất vài phút:

    ```bash
    mvn -q package
    ```

4.  Chạy demo. Lần chạy đầu tiên cũng tải trọng số PyTorch của `sentence-transformers/all-MiniLM-L6-v2`
    vào cache DJL cục bộ (~90 MB); mọi lần chạy sau đều offline:

    ```bash
    java -jar target/semantic-cache-lettuce.jar
    ```

    Hoặc với `mvn`:

    ```bash
    mvn -q exec:java
    ```

5.  Mở <http://localhost:8090> và thử vài câu truy vấn:

    * **"What is your return policy?"** — khớp chính xác với seed, khoảng cách ≈ 0,
      hit ở mọi ngưỡng.
    * **"How fast is delivery?"** — câu diễn đạt lại của seed về giao hàng; khoảng cách
      khoảng 0.30, hit ở ngưỡng mặc định 0.5.
    * **"How do I return an item?"** — câu diễn đạt lại lỏng hơn một chút của seed về
      trả hàng; khoảng cách khoảng 0.49, vẫn hit ở ngưỡng mặc định. Kéo
      ngưỡng xuống 0.4 để thấy câu này chuyển thành miss.
    * **"What payment methods do you accept?"** — không liên quan tới bất kỳ thứ gì trong
      seed; khoảng cách > 0.65, nên bạn sẽ thấy một miss, LLM giả lập chạy trong
      khoảng 1.5 giây, câu trả lời mới được cache, và lần hỏi lại cùng câu đó
      giờ là một hit ngay lập tức.
    * Chuyển dropdown **Tenant** sang `globex` hoặc `initech` rồi hỏi lại bất kỳ
      câu hỏi nào đã seed — kết quả chuyển thành miss vì các entry trong cache
      nằm dưới `acme`. Đó chính là bộ lọc trước theo metadata đang hoạt động bên trong `FT.SEARCH`.

Server đọc/ghi trên Redis cục bộ của bạn. Tên index mặc định là `semcache:idx` và các key entry nằm dưới `cache:`. Các flag giống với các demo Python, Node và Jedis: `--no-reset` để giữ cache đang có qua các lần khởi động lại, `--threshold` để đổi ngưỡng khoảng cách cosine mặc định, `--llm-latency-ms` để làm LLM giả lập nhanh hơn hoặc chậm hơn cho demo, hoặc `--port` để lắng nghe trên một port khác.
