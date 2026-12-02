# Redis recommendation engine với Lettuce (Redis recommendation engine with Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/recommendation-engine/java-lettuce/>
> Xây dựng một dịch vụ gợi ý sản phẩm dựa trên Redis trong Java với Lettuce và DJL

Hướng dẫn này trình bày cách xây dựng một dịch vụ gợi ý (recommendation) sản phẩm nhỏ dựa trên Redis trong Java với client library [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) và [Deep Java Library](https://djl.ai/) (DJL), kèm phần tích hợp tokenizer của HuggingFace và inference engine ONNX Runtime. Nó kèm một web server cục bộ được xây dựng trên `com.sun.net.httpserver` của JDK, để bạn có thể embed một câu truy vấn ngôn ngữ tự nhiên, chạy truy xuất KNN với các bộ lọc có cấu trúc (pre-filter) trong một lần round trip, đưa các lượt click trở lại làm tín hiệu phiên (session signal), và quan sát lượt gợi ý kế tiếp tiếp nhận chúng ngay lập tức.

## Tổng quan (Overview)

Mỗi sản phẩm được lưu dưới dạng một Redis [Hash](https://redis.io/docs/latest/develop/data-types/hashes) duy nhất tại `product:<id>`. Hash chứa metadata có cấu trúc (tên, mô tả, danh mục, thương hiệu, giá, đánh giá, cờ còn hàng) cùng với các byte `float32` thô của một embedding 384 chiều. Một index [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) duy nhất bao phủ mọi field, nên một lời gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) với mệnh đề `KNN` thực hiện cả tìm kiếm độ tương đồng vector *lẫn* lọc trước TAG / NUMERIC / TEXT trong cùng một lượt — không cần join giữa các store.

Trạng thái theo từng user nằm ở `user:<id>:features`: một session vector được ghi dưới dạng trung bình có trọng số giảm dần theo hàm mũ (exponentially weighted average) của các embedding sản phẩm vừa được click, cộng với các bộ đếm mức ưa thích (affinity) theo danh mục được tăng nguyên tử bằng [`HINCRBYFLOAT`](https://redis.io/docs/latest/commands/hincrbyfloat). [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) *không* đọc trực tiếp hash đó; thay vào đó, ứng dụng đọc nó ở request kế tiếp và truyền session vector vào `FT.SEARCH` dưới dạng tham số truy vấn. Chính hai bước này cho phép một lượt click ảnh hưởng ngay tới lượt gợi ý tiếp theo mà không cần chu kỳ xử lý theo lô hay vô hiệu hoá cache.

Điều đó mang lại cho bạn:

* Một lần round trip duy nhất cho việc truy xuất — vector KNN + bộ lọc có cấu trúc trong một [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search).
* Đường nóng dưới một mili giây khi câu truy vấn đã được embed; embed câu truy vấn mới là nút thắt cổ chai, và đó là chi phí phía model, không phải phía Redis.
* Tín hiệu phiên theo thời gian thực — một lượt click ghi một session vector mới và tăng một bộ đếm affinity; truy vấn kế tiếp đọc chúng và đưa vào tính toán.
* Làm mới embedding không cần downtime — [`HSET`](https://redis.io/docs/latest/commands/hset) lên field vector, và index HNSW phản ánh thay đổi ngay ở truy vấn kế tiếp.

## Cách hoạt động (How it works)

Có hai đường riêng biệt: một **đường truy vấn** chạy mỗi khi ứng dụng muốn có gợi ý, và một **đường click** chạy mỗi khi user tương tác với một sản phẩm.

### Đường truy vấn — mỗi request gợi ý (Query path (per recommendation request))

1. Ứng dụng gọi `embedder.encodeOne(queryText)` để biến một câu truy vấn ngôn ngữ tự nhiên thành một vector `float32` 384 chiều. `Predictor` của DJL chạy trọn vẹn [tokenizer HuggingFace](https://github.com/deepjavalibrary/djl/tree/master/extensions/tokenizers) và inference ONNX Runtime.
2. Ứng dụng đọc session vector và các affinity của user từ hash đặc trưng (features) của user. Nếu có session vector, nó được trộn vào vector truy vấn với một trọng số có thể tinh chỉnh, để các lượt click gần đây của user kéo việc truy xuất về phía những gì họ đang quan tâm.
3. `recommender.candidateRetrieve(queryVec, opts)` chạy [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) với một mệnh đề lọc trước được xây từ các input TAG / NUMERIC / TEXT của request, theo sau là mệnh đề `KNN k @embedding $vec`. Redis trả về tối đa `k` ứng viên kèm khoảng cách cosine tới câu truy vấn (càng nhỏ càng gần).
4. `recommender.rerank(candidates, userFeatures, affinityWeight)` trừ một điểm thưởng affinity theo danh mục (tỷ lệ logarit) khỏi khoảng cách của mỗi ứng viên và sắp xếp lại danh sách từ gần nhất. Tỷ lệ logarit ngăn các lượt click lặp lại làm lệch hẳn thứ hạng.

### Đường click — mỗi tương tác của user (Click path (per user interaction))

Khi user click một sản phẩm, `recommender.recordClick(userId, productId, ewmaAlpha, affinityStep)` thực hiện:

1. Đọc embedding của sản phẩm được click từ hash của nó.
2. Đọc session vector trước đó của user từ hash đặc trưng của user, trộn lượt click mới vào bằng trung bình động có trọng số giảm dần theo hàm mũ (EWMA), và ghi session vector mới trở lại bằng [`HSET`](https://redis.io/docs/latest/commands/hset). Đây là một thao tác đọc-sửa-ghi (read-modify-write) — nguyên tử so với từng lệnh ghi đơn lẻ nhưng không nguyên tử so với một lượt click đồng thời của cùng user. Trên thực tế, luồng click của từng user không tạo ra đủ tranh chấp để điều này thành vấn đề, và nếu một deployment gặp phải, có thể bọc thao tác đọc và ghi trong [`WATCH/MULTI/EXEC`](https://redis.io/docs/latest/commands/multi) hoặc một Lua script nhỏ.
3. Tăng bộ đếm affinity theo danh mục bằng [`HINCRBYFLOAT`](https://redis.io/docs/latest/commands/hincrbyfloat) — nguyên tử, không cần đọc — và tăng số lượt click bằng [`HINCRBY`](https://redis.io/docs/latest/commands/hincrby).

Đường truy vấn kế tiếp sẽ nhận cả hai thay đổi vào lần tới nó đọc hash đặc trưng của user.

Làm mới embedding của một sản phẩm có hình dạng tương tự: encode đoạn văn bản mới, ghi các byte vector trở lại bằng [`HSET`](https://redis.io/docs/latest/commands/hset), và index HNSW phản ánh thay đổi ngay ở truy vấn kế tiếp mà không cần build lại.

## Helper recommender (The recommender helper)

Class `Recommender` bọc index Redis Search và luồng truy xuất
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/recommendation-engine/java-lettuce/Recommender.java)):

```java
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import io.lettuce.core.codec.StringCodec;

// One client, two connections: a String/String one for structured
// commands and FT.* index management, plus a String/byte[] one for
// every command that touches the binary embedding field (including
// FT.SEARCH, whose $vec parameter is raw bytes too).
RedisClient client = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> conn = client.connect();
StatefulRedisConnection<String, byte[]> binConn = client.connect(
        RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE));

Recommender recommender = new Recommender(conn, binConn,
        "recommend:idx", "product:", "user:", 384);

LocalEmbedder embedder = new LocalEmbedder();   // all-MiniLM-L6-v2 via DJL + ONNX Runtime

// One-time index setup (idempotent).
recommender.createIndex();

// Embed the natural-language query.
float[] queryVec = embedder.encodeOne("warm waterproof jacket for hiking");

// Retrieval: KNN with structured pre-filter in one round trip.
// Filters combine TAG (category, brand, inStockOnly), NUMERIC
// (price range, rating), and TEXT (textMatch against textField) —
// Redis applies them all in front of the KNN.
Recommender.RetrieveOptions opts = new Recommender.RetrieveOptions();
opts.category = "outerwear";
opts.inStockOnly = true;
opts.minPrice = 50.0;
opts.maxPrice = 200.0;
opts.textMatch = "waterproof";   // TEXT pre-filter on @description
opts.k = 10;
List<Recommender.Candidate> candidates = recommender.candidateRetrieve(queryVec, opts);

// Record a click — updates the user's session vector and category
// affinity atomically; the next call to candidateRetrieve sees it.
recommender.recordClick("alice", "p001", 0.4, 1.0);

// Pull user features so the next retrieval can blend the session
// vector into the query and apply the category-affinity re-rank.
Recommender.UserFeatures features = recommender.getUserFeatures("alice");
opts.sessionVec = features.sessionVec;
opts.sessionWeight = 0.3;
candidates = recommender.candidateRetrieve(queryVec, opts);
candidates = recommender.rerank(candidates, features, 0.15);

// Hot embedding refresh — overwrite the vector for one product; the
// HNSW index reflects the change on the next FT.SEARCH.
float[] newVector = embedder.encodeOne("heavy-duty arctic expedition parka");
recommender.refreshEmbedding("p001", newVector);
```

Tóm tắt các comment trong code trên:

* Một client, hai kết nối: kết nối `String/String` cho các lệnh có cấu trúc và quản lý index `FT.*`, cộng với kết nối `String/byte[]` cho mọi lệnh đụng tới field embedding nhị phân (kể cả `FT.SEARCH`, vì tham số `$vec` của nó cũng là byte thô).
* `LocalEmbedder` chạy model `all-MiniLM-L6-v2` qua DJL + ONNX Runtime. `createIndex()` chỉ cần chạy một lần và idempotent.
* Truy xuất: KNN kèm lọc trước có cấu trúc trong một round trip. Bộ lọc kết hợp TAG (danh mục, thương hiệu, chỉ hàng còn), NUMERIC (khoảng giá, đánh giá) và TEXT (`textMatch` trên `@description`) — Redis áp dụng tất cả trước KNN.
* `recordClick` cập nhật session vector và affinity danh mục của user; lời gọi `candidateRetrieve` kế tiếp sẽ thấy thay đổi đó.
* Lấy đặc trưng của user để lượt truy xuất kế tiếp trộn session vector vào truy vấn và áp dụng re-rank theo affinity danh mục.
* Làm mới embedding "nóng": ghi đè vector của một sản phẩm; index HNSW phản ánh thay đổi ở `FT.SEARCH` kế tiếp.

### Mô hình dữ liệu (Data model)

Mỗi sản phẩm là một Redis Hash. Field vector là các byte `float32` little-endian thô — không bọc JSON — vì cách mã hoá vector của Redis Search đòi hỏi đúng như vậy.

```text
product:p001
  name=Alpine down parka
  description=Heavyweight 800-fill goose down parka...
  category=outerwear
  brand=northpeak
  price=289.0
  rating=4.7
  in_stock=true
  embedding=<384 x float32 little-endian bytes>
```

Schema của index Redis Search coi mọi field là có thể truy vấn theo kiểu tự nhiên của nó:

```text
FT.CREATE recommend:idx
  ON HASH PREFIX 1 product:
  SCHEMA
    name        TEXT
    description TEXT
    category    TAG
    brand       TAG
    in_stock    TAG
    price       NUMERIC SORTABLE
    rating      NUMERIC SORTABLE
    embedding   VECTOR HNSW 6 TYPE FLOAT32 DIM 384 DISTANCE_METRIC COSINE
```

> [!NOTE]
> Các bản port khác trong loạt hướng dẫn này đặt `description` thành `WEIGHT 0.5` để các cụm từ khớp trong field `description` dài hơn không lấn át các kết quả khớp trong field `name` ngắn. `TextFieldArgs.weight(long)` có kiểu của Lettuce 7 chỉ chấp nhận trọng số nguyên, nên bản port này để `description` ở trọng số mặc định là 1. Khác biệt chỉ thấy được nếu bạn so sánh song song điểm liên quan TEXT kiểu BM25; truy xuất KNN và lọc trước TEXT không bị ảnh hưởng.

Trạng thái theo từng user là một hash riêng. Session vector được lưu dưới dạng byte `float32` thô theo cùng cách; các bộ đếm affinity được lưu dưới dạng chuỗi số thông thường, mỗi danh mục một field, có tiền tố `aff:` để không trùng với thứ gì khác.

```text
user:alice:features
  session_vec=<384 x float32 little-endian bytes>
  aff:outerwear=2.0
  aff:footwear=1.0
  last_clicked_id=p015
  last_clicked_category=footwear
  clicks=3
```

### Câu truy vấn (The query)

Mệnh đề KNN là một truy vấn lai (hybrid): một biểu thức lọc trước trong ngoặc đơn, rồi `=>[KNN k @embedding $vec]`. Với `DIALECT 2`, Redis áp dụng bộ lọc trước, rồi chỉ xếp hạng KNN trên các document khớp.

```text
FT.SEARCH recommend:idx
  "(@category:{outerwear} @in_stock:{true} @price:[50.0 200.0])
     =>[KNN 10 @embedding $vec AS vector_score]"
  PARAMS 2 vec <384-float32-bytes>
  SORTBY vector_score
  RETURN 8 name description category brand price rating in_stock vector_score
  DIALECT 2
```

Khi không có bộ lọc, mệnh đề lọc trước chỉ là `(*)`. `vector_score` là *khoảng cách* cosine (0 nghĩa là giống hệt, 2 nghĩa là ngược hẳn), nên kết quả được sắp xếp tăng dần và dòng đầu tiên là ứng viên gần câu truy vấn nhất.

Phiên bản tương đương bằng Lettuce dùng method có kiểu `ftSearch` trên `RediSearchCommands` của kết nối dùng codec nhị phân. Biểu thức truy vấn là một `String` thông thường, còn tham số nhị phân `$vec` được truyền qua `SearchArgs.Builder.param(...)`:

```java
String knn = filterClause + "=>[KNN " + k + " @embedding $vec AS vector_score]";
SearchArgs<String> args = SearchArgs.<String>builder()
        .param("vec", Recommender.floatsToBytes(queryVec))
        .returnField("name").returnField("description")
        .returnField("category").returnField("brand")
        .returnField("price").returnField("rating")
        .returnField("in_stock").returnField("vector_score")
        .sortBy(SortByArgs.builder().attribute("vector_score").build())
        .limit(0, k)
        .dialect(QueryDialects.DIALECT2)
        .build();
SearchReply<String> reply = binConn.sync()
        .ftSearch("recommend:idx", knn, args);
```

## Điểm riêng của Lettuce: field nhị phân và pipelining (Lettuce specifics: binary fields and pipelining)

Có hai điểm trong helper thay đổi hình dạng so với [bản port Jedis](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/java-jedis):

### 1. Chọn codec cho field embedding nhị phân (Codec choice for the binary embedding field)

`StringCodec` mặc định của Lettuce giải mã UTF-8 mọi giá trị của hash, điều này sẽ làm hỏng các byte `float32` thô mà field vector của Redis Search cần. Theo [tài liệu tham khảo vector search của Lettuce](https://redis.io/docs/latest/develop/clients/lettuce/vecsearch), helper mở một kết nối *thứ hai* gắn với codec `<String, byte[]>` (tạo bằng `RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE)`) và chuyển mọi lệnh đọc hoặc ghi field `embedding` — kể cả `FT.SEARCH`, vì tham số `$vec` của nó cũng là byte thô — qua kết nối đó. Các field có cấu trúc nằm chung hash và được ghi qua cùng kết nối nhị phân dưới dạng byte UTF-8 của chúng, để Redis thấy định dạng dữ liệu truyền đi giống hệt những gì bản port Jedis ghi.

```java
RedisClient client = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<String, String> conn = client.connect();
StatefulRedisConnection<String, byte[]> binConn = client.connect(
        RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE));
```

### 2. Pipelining với `setAutoFlushCommands(false)` (Pipelining with `setAutoFlushCommands(false)`)

Jedis pipeline qua một object `Pipeline` chuyên dụng mà bạn lấy bằng `client.pipelined()`. Lettuce thì điều khiển pipelining ở cấp *kết nối*: tắt auto-flush, xếp hàng các lệnh async, flush, rồi chờ các future.

```java
RedisAsyncCommands<String, byte[]> async = binConn.async();
binConn.setAutoFlushCommands(false);
try {
    List<RedisFuture<Long>> futures = new ArrayList<>();
    for (Product p : products) {
        Map<String, byte[]> fields = ...;          // name, description, ..., embedding
        futures.add(async.hset(productKey(p.id), fields));
    }
    binConn.flushCommands();
    for (RedisFuture<Long> f : futures) f.get();
} finally {
    binConn.setAutoFlushCommands(true);
}
```

Công tắc này có hiệu lực trên toàn kết nối, nên helper sở hữu kết nối nhị phân của riêng nó thay vì mượn một kết nối dùng chung — bất kỳ thread nào khác gửi lệnh trên cùng kết nối trong lúc auto-flush tắt sẽ bị đứng cho tới khi `flushCommands()` được gọi.

### Ghi chú về `FT.INFO` (A note on `FT.INFO`)

`RediSearchCommands` của Lettuce 7 cung cấp wrapper có kiểu cho phần lớn các lệnh `FT.*`, nhưng `FT.INFO` không nằm trong số đó. Helper dispatch lệnh thô qua `connection.sync().dispatch(...)` với một `NestedMultiOutput` để có thể phân tích reply dạng cặp xen kẽ, giống cách mà [bản port streaming bằng Lettuce](https://redis.io/docs/latest/develop/use-cases/streaming/java-lettuce) dùng cho reply mở rộng của `XAUTOCLAIM`.

## Embedder cục bộ (The local embedder)

Class `LocalEmbedder` bọc pipeline text-embedding HuggingFace của DJL, để phần còn lại của helper chỉ cần đưa vào một chuỗi và nhận lại một `float[]` đã chuẩn hoá về độ dài đơn vị
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/recommendation-engine/java-lettuce/LocalEmbedder.java)):

```java
Criteria<String, float[]> criteria = Criteria.builder()
        .setTypes(String.class, float[].class)
        .optModelUrls("djl://ai.djl.huggingface.onnxruntime/sentence-transformers/all-MiniLM-L6-v2")
        .optEngine("OnnxRuntime")
        .optTranslatorFactory(new TextEmbeddingTranslatorFactory())
        .optProgress(new ProgressBar())
        .build();
ZooModel<String, float[]> model = criteria.loadModel();
Predictor<String, float[]> predictor = model.newPredictor();
float[] vector = predictor.predict("warm waterproof jacket for hiking");
```

URL của model được định tuyến qua model zoo của DJL. Group ID `ai.djl.huggingface.onnxruntime` kéo về một gói ONNX đã được chuyển đổi sẵn (trọng số model cùng `tokenizer.json`), nên không cần bước chuyển đổi riêng. `optEngine("OnnxRuntime")` cố định inference engine là ONNX Runtime, nghĩa là demo chỉ kéo theo thư viện native ONNX Runtime nhỏ gọn thay vì thư viện native PyTorch nặng hơn nhiều mà `ai.djl.huggingface.pytorch` sẽ đòi hỏi.

`Predictor` *không* thread-safe; wrapper bảo vệ các lời gọi bằng `synchronized` vì HttpServer của JDK điều phối mỗi request trên một thread worker. Để có mức đồng thời cao hơn trong production, bạn sẽ giữ một pool các instance `Predictor` dựa trên một `ZooModel` duy nhất.

## Bộ xây dựng catalogue (The catalogue builder)

Vector của các sản phẩm được tính trước một lần và lưu trong `catalog.json` để demo server có thể khởi động nhanh. `BuildCatalog` là tài liệu tham khảo cho cách làm điều đó — và là chương trình bạn sẽ điều chỉnh cho một pipeline nạp catalogue thực tế
([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/recommendation-engine/java-lettuce/BuildCatalog.java)):

```java
List<CatalogSeed.Seed> seeds = CatalogSeed.all();
List<String> texts = new ArrayList<>();
for (CatalogSeed.Seed s : seeds) {
    texts.add(CatalogSeed.embedTextFor(s));    // "<name>. <description>"
}
try (LocalEmbedder embedder = new LocalEmbedder()) {
    float[][] vectors = embedder.encodeMany(texts);
    Catalog.write(Path.of("catalog.json"),
            embedder.getModelName(), vectors[0].length, seeds, vectors);
}
```

Trong production, phần tương đương nằm trong một pipeline offline: embed một lần mỗi khi catalogue cập nhật và đưa các vector vào Redis bằng [`HSET`](https://redis.io/docs/latest/commands/hset). Tầng phục vụ vẫn embed *câu truy vấn* ở mỗi request, nhưng việc đó thường được đặt sau một model server chuyên dụng hoặc được gom lô ở API gateway, thay vì đặt cùng chỗ với tầng dữ liệu như trong demo này.

Định dạng `catalog.json` dùng chung (tên model, số chiều, danh sách sản phẩm với vector là byte `float32` LE mã hoá base64) giống hệt những gì các bản port Python, Node và Go tạo ra, nên bạn có thể dùng lại catalog của bất kỳ bản port nào với demo Lettuce, miễn là model embedding khớp nhau.

## Demo tương tác (The interactive demo)

`DemoServer` chạy `com.sun.net.httpserver.HttpServer` với một executor 16 thread và một user demo (`demo`). Trang HTML cho phép bạn:

* Gõ một câu truy vấn ngôn ngữ tự nhiên và bật/tắt các bộ lọc: TAG (danh mục, thương hiệu, còn hàng), NUMERIC (khoảng giá, đánh giá), và TEXT (field **Description contains**, một bộ lọc trước theo cụm từ trên index văn bản `description`).
* Bật/tắt độc lập việc trộn session và việc re-rank theo affinity danh mục, để thấy mỗi lớp đóng góp gì.
* Click bất kỳ thẻ sản phẩm nào để ghi một lượt click vào session. Trang vẽ lại khung đặc trưng của user ngay lập tức — lượt click đã ghi vào hash đặc trưng của user, và lượt tìm kiếm kế tiếp đọc hash đó để đưa cập nhật vào.
* Làm mới embedding của một sản phẩm bằng văn bản mới và quan sát thứ hạng thay đổi ở truy vấn kế tiếp.

Server giữ một `RedisClient`, hai `StatefulRedisConnection` (thường + codec nhị phân), một `LocalEmbedder` và một `Recommender` trong suốt vòng đời process. Các endpoint:

| Endpoint                  | Chức năng                                                                   |
|---------------------------|-----------------------------------------------------------------------------|
| `GET  /state`             | Thông tin index, đặc trưng của user, danh sách toàn bộ catalogue.           |
| `POST /search`            | Embed câu truy vấn, chạy `FT.SEARCH` với bộ lọc + KNN, tuỳ chọn re-rank.    |
| `POST /click`             | Ghi một lượt click cho user demo: cập nhật session vector và affinity.      |
| `POST /reset-user`        | Xoá hash đặc trưng của user.                                                |
| `POST /reset-index`       | Xoá index và document, rồi nạp lại từ `catalog.json`.                       |
| `POST /refresh-embedding` | Embed văn bản mới và ghi đè vector của một sản phẩm bằng `HSET`.            |

## Điều kiện tiên quyết (Prerequisites)

Trước khi chạy demo, hãy đảm bảo rằng:

* Redis 7.0 trở lên có module Redis Search đang chạy và có thể truy cập được. Mặc định, demo kết nối tới `localhost:6379`. Cả [Redis Stack](https://redis.io/docs/latest/operate/oss_and_stack/install/install-stack) lẫn [Redis 8 có Search](https://redis.io/docs/latest/develop/ai/search-and-query) đều dùng được.
* Đã cài JDK 17 trở lên (HTML viết inline của demo dùng text block, vốn cần JDK 15+; 17+ giữ demo trên một bản LTS hiện hành).
* [Maven](https://maven.apache.org/) 3.9 trở lên để phân giải dependency. DJL kéo theo vài chục file jar bắc cầu (transitive), nên build thủ công bằng `javac -cp ...` là không thực tế; file `pom.xml` đi kèm cạnh các file source để Maven lo việc đó. Cần Lettuce 7.x — API `FT.*` có kiểu mà demo này dùng (`ftCreate`, `ftSearch`, `ftDropindex`, `ftTagvals`, các builder `SearchArgs` / `FieldArgs` / `CreateArgs`) nằm trong `io.lettuce.core.search` và được giới thiệu từ dòng phiên bản 7.x.

Nếu Redis server của bạn chạy ở nơi khác, hãy khởi động demo với `--redis-host` và `--redis-port`.

## Chạy demo cục bộ (Run the demo locally)

1.  Clone repository [`redis/docs`](https://github.com/redis/docs) và chuyển vào thư mục
    ví dụ:

    ```bash
    git clone https://github.com/redis/docs.git
    cd docs/content/develop/use-cases/recommendation-engine/java-lettuce
    ```

2.  Build project. Lần build đầu tiên sẽ tải đồ thị dependency (Lettuce 7, DJL API, phần mở rộng
    tokenizer HuggingFace, engine ONNX Runtime, và Gson):

    ```bash
    mvn -DskipTests package
    ```

3.  Tạo catalogue với các embedding được tính trước. Lần chạy đầu tiên sẽ tải gói ONNX
    `all-MiniLM-L6-v2` (~80&nbsp;MB) vào cache DJL cục bộ
    (`~/.djl.ai/cache/`):

    ```bash
    mvn -DskipTests exec:java -Dexec.mainClass=BuildCatalog
    ```

4.  Khởi động demo server:

    ```bash
    mvn -DskipTests exec:java -Dexec.mainClass=DemoServer
    ```

    Ghi đè giá trị mặc định bằng `-Dexec.args="--port 8090 --redis-host 127.0.0.1"`.

5.  Mở <http://localhost:8084> và thử vài câu truy vấn:

    * **"insulated down jacket for cold weather"** — lọc theo `outerwear`, chỉ hàng còn.
    * **"comfortable shoes for trail running"** — lọc theo `footwear`.
    * Thêm **Description contains: waterproof** vào một trong hai truy vấn trên để thấy bộ lọc
      trước TEXT kết hợp với KNN.
    * Click vài sản phẩm để tạo session, rồi chạy lại cùng truy vấn
      với **Blend session vector into query** được bật và quan sát thứ hạng dịch chuyển.
    * Dùng **Refresh embedding** để thay đổi vector của một sản phẩm — ví dụ,
      đổi văn bản của Alpine down parka thành "heavy duty arctic expedition parka
      with hood" và chạy lại truy vấn áo khoác để thấy kết quả di chuyển.

Server đọc/ghi trên Redis cục bộ của bạn. Tên index mặc định là `recommend:idx` và các key sản phẩm nằm dưới `product:`. Truyền `--no-reset` để giữ index đang có qua các lần khởi động lại, hoặc `--index-name` / `--key-prefix` để trỏ demo sang một tiền tố hoàn toàn khác.
