# Redis memory layer với Lettuce (Redis memory layer with Lettuce)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/memory-layer/java-lettuce/>
> Xây dựng một tầng bộ nhớ cho AI agent dựa trên Redis trong Java với Lettuce và DJL

Hướng dẫn này trình bày cách xây dựng một tầng bộ nhớ (memory layer) nhỏ dựa trên Redis trong Java với [Lettuce](https://redis.io/docs/latest/develop/clients/lettuce) và [DJL](https://djl.ai/) (Deep Java Library), chỉ dùng các lệnh Redis tiêu chuẩn — không Redis Agent Memory SDK, không dịch vụ được quản lý (managed service). Nó kèm một web server cục bộ được xây dựng bằng [`com.sun.net.httpserver`](https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/package-summary.html) của JDK, để bạn có thể gửi các lượt hội thoại (turn) tới agent, quan sát working memory được cập nhật tại chỗ, thấy các long-term memory tương tự về ngữ nghĩa được gợi lại (recall) theo thời gian thực, quan sát cơ chế khử trùng lặp lúc ghi (write-time deduplication) bỏ qua các bản gần trùng, và kiểm tra event log của từng thread.

Embedder là [DJL](https://djl.ai/) (`ai.djl.huggingface.tokenizers` + `ai.djl.pytorch.pytorch-model-zoo`) chạy checkpoint PyTorch chuẩn `sentence-transformers/all-MiniLM-L6-v2` — cùng thư viện và model mà [ví dụ vector search bằng Lettuce](https://redis.io/docs/latest/develop/clients/lettuce/vecsearch) hiện có sử dụng, và cùng encoder mà ví dụ [Python](https://redis.io/docs/latest/develop/use-cases/memory-layer/redis-py) nạp. DJL điều khiển libtorch qua cùng runtime C++ với các binding PyTorch của Python, nên các vector tạo ra ở đây giống hệt về mặt số học với các vector Python, chỉ sai khác do làm tròn, và các khoảng khoảng cách mà bài hướng dẫn Python nêu áp dụng được cho demo này mà không cần hiệu chỉnh lại. Một memory được ghi bởi demo này có thể được recall bởi demo kia trên cùng một Redis instance.

Khác biệt lớn về hình dạng so với [bản port Jedis anh em](https://redis.io/docs/latest/develop/use-cases/memory-layer/java-jedis) là các helper dùng các API có kiểu `RediSearchCommands` và `RedisJsonCommands` của Lettuce (`ftCreate`, `ftSearch`, `ftDropindex`, `jsonSet`, `jsonNumincrby`) trên một kết nối dùng codec `byte[]`, trong khi bản port Jedis tự xây lệnh bằng tay. `FT.INFO` là ngoại lệ duy nhất: Lettuce không có method có kiểu cho nó, nên helper gửi nó bằng `dispatch()` với một `ProtocolKeyword` tự định nghĩa — xem [`LongTermMemory.java`](https://github.com/redis/docs/blob/main/content/develop/use-cases/memory-layer/java-lettuce/src/main/java/com/redis/agentmem/LongTermMemory.java).

## Tổng quan (Overview)

Tầng bộ nhớ được chia thành ba kiểu dữ liệu cơ bản của Redis, mỗi kiểu xử lý một tầng:

* **Working memory** (bộ nhớ làm việc) cho phiên đang hoạt động là một [Hash](https://redis.io/docs/latest/develop/data-types/hashes) tại `agent:session:<threadId>`, chứa mục tiêu (goal), scratchpad (ghi chú nháp), một cửa sổ trượt gồm các lượt gần đây (dưới dạng một list JSON trong một field), và vài timestamp phục vụ kiểm toán. Một lệnh [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) trả về toàn bộ phiên trong một round trip; mỗi lượt ghi đều làm mới [`EXPIRE`](https://redis.io/docs/latest/commands/expire) của key, để các phiên nhàn rỗi tự hết hạn.
* **Long-term memory** (bộ nhớ dài hạn) là một tập các document [JSON](https://redis.io/docs/latest/develop/data-types/json) tại `agent:mem:<id>`, mỗi document mang văn bản của memory, một vector embedding 384 chiều, và các field tag cho user, namespace, loại (episodic / semantic) và thread nguồn. Một index [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) duy nhất bao phủ [field vector HNSW](https://redis.io/docs/latest/develop/ai/search-and-query/vectors) và mọi field metadata, nên một lời gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) thực hiện KNN cùng bộ lọc trước theo metadata trong cùng một round trip. Khử trùng lặp lúc ghi chạy cùng phép KNN đó lúc chèn và bỏ qua một memory mới nếu entry gần nhất đã có nằm trong một ngưỡng chặt hơn.
* **Event log** (nhật ký sự kiện) cho các hành động và quan sát của agent là một [Stream](https://redis.io/docs/latest/develop/data-types/streams) tại `agent:events:<threadId>`, được ghi thêm bằng [`XADD MAXLEN ~`](https://redis.io/docs/latest/commands/xadd) để retention tự động có giới hạn, và được phát lại bằng [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange).

Điều đó mang lại cho bạn:

* Một lời gọi Redis Search cho mỗi lần recall: [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) thực hiện KNN + lọc trước TAG trong một round trip (một lệnh [`TTL`](https://redis.io/docs/latest/commands/ttl) theo sau cho từng dòng là lượt đọc duy nhất khác mà helper gửi, chỉ để điền field `ttl_seconds` cho khung quản trị). Working memory là một [`HGETALL`](https://redis.io/docs/latest/commands/hgetall); event log là một [`XADD`](https://redis.io/docs/latest/commands/xadd).
* Lượt đọc dưới một mili giây ở mỗi bước của vòng lặp agent, để tầng bộ nhớ không chiếm phần lớn độ trễ của mỗi bước.
* Hết hạn theo từng tầng: TTL ngắn cho working memory, dài hơn cho episodic memory, không có TTL cho semantic memory. Kết hợp với một [chính sách eviction](https://redis.io/docs/latest/develop/reference/eviction) ở cấp database (LFU là lựa chọn phổ biến), bộ nhớ luôn có giới hạn khi bị áp lực.
* Phạm vi được thực thi ngay trong câu truy vấn: một truy vấn recall cho `user=alice` sẽ không bao giờ thấy memory của `user=bob`, vì bộ lọc TAG nằm trong cùng lời gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) với KNN.

## Cách hoạt động (How it works)

Mỗi lượt qua vòng lặp agent chạm vào cả ba tầng trong một lần: ghi thêm vào working memory, recall các long-term memory tương tự, ghi lượt đó trở lại thành một memory mới (có khử trùng lặp), và ghi thêm một event vào log.

### Luồng xử lý mỗi lượt (Per-turn flow)

1. Ứng dụng gọi `embedder.encodeOne(text)` để biến lượt đầu vào thành một `float[]` 384 phần tử.
2. `session.appendTurn(threadId, role, content, user, agent, null)` đọc Hash của thread bằng [`HGETALL`](https://redis.io/docs/latest/commands/hgetall), thêm lượt mới vào cửa sổ trượt trong code ứng dụng, cắt nó về kích thước tối đa đã cấu hình, và ghi Hash trở lại bằng [`HSET`](https://redis.io/docs/latest/commands/hset) + [`EXPIRE`](https://redis.io/docs/latest/commands/expire) bên trong transaction `multi()` / `exec()` của Lettuce. TTL của phiên được làm mới ở mỗi lượt ghi để một thread đang hoạt động vẫn còn sống.
3. `memory.recall(vec, user, namespace, null, 5, threshold)` gửi `FT.SEARCH` qua method có kiểu `ftSearch` với một bộ lọc trước TAG và mệnh đề `KNN 5`. Redis trả về các memory khớp gần nhất kèm khoảng cách cosine; các memory vượt quá ngưỡng recall bị loại trước khi tới agent, để một truy vấn không liên quan không làm nổi lên những kết quả dương tính giả trông có vẻ đáng tin.
4. `memory.remember(text, vec, user, namespace, kind, threadId, null)` chạy cùng phép KNN với ngưỡng dedup chặt hơn. Nếu đã có một memory nằm trong ngưỡng, lượt ghi mới bị bỏ qua và `hit_count` của memory hiện có được tăng bằng `JSON.NUMINCRBY` (`jsonNumincrby`) — theo kiểu cố gắng hết mức (best-effort): nếu TTL của memory đã hết trong khoảng giữa lượt recall và lượt tăng, phép tăng âm thầm thất bại và số hit cho lượt recall đó bị mất. Ngược lại, một document JSON mới được ghi bằng `JSON.SET` cùng một [`EXPIRE`](https://redis.io/docs/latest/commands/expire) theo loại, bên trong cùng transaction `multi()`.
5. `events.record(threadId, action, detail)` ghi thêm một entry vào Stream của thread bằng [`XADD MAXLEN ~`](https://redis.io/docs/latest/commands/xadd) (`XAddArgs.Builder.maxlen(N).approximateTrimming()`), giới hạn retention ở khoảng một nghìn entry mỗi thread mà không cần job dọn dẹp tường minh.

Embedding được tính một lần và dùng lại cho bước 3 và 4 — không có lý do gì để encode cùng một văn bản hai lần. Recall chạy trước lượt ghi, để agent không thấy chính lượt vừa ghi của nó bị phản hồi lại như một memory được recall.

## Session store (The session store)

`AgentSession` bọc Hash working memory và cửa sổ trượt các lượt ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/memory-layer/java-lettuce/src/main/java/com/redis/agentmem/AgentSession.java)):

```java
import com.redis.agentmem.AgentSession;
import com.redis.agentmem.SessionState;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;

RedisClient client = RedisClient.create("redis://localhost:6379");
StatefulRedisConnection<byte[], byte[]> connection = client.connect(ByteArrayCodec.INSTANCE);

// Shared lock across helpers so concurrent MULTI/EXEC spans on the
// single connection don't interleave queued commands.
Object txLock = new Object();
AgentSession session = new AgentSession(
        connection, txLock, "agent:session:", 3600, 20);

String threadId = session.newThreadId();
SessionState state = session.start(threadId, "alice", "demo-agent",
        "Plan next week's meetings.", null);
state = session.appendTurn(
        threadId, "user", "Schedule a budget review with finance.",
        "alice", "demo-agent", null);
System.out.println(state.turnCount() + " " + state.recentTurns().size()
        + " " + state.ttlSeconds());
```

(Comment trong code: khoá dùng chung giữa các helper để các khối `MULTI/EXEC` đồng thời trên một kết nối duy nhất không làm đan xen các lệnh đã xếp hàng.)

Mô hình dữ liệu là một Hash cho mỗi thread. Cửa sổ trượt các lượt được lưu dưới dạng một chuỗi JSON trong một field duy nhất, để toàn bộ phiên được nạp trong một [`HGETALL`](https://redis.io/docs/latest/commands/hgetall) — hash không bao giờ tăng kích thước hay số field khi cuộc hội thoại tiếp diễn.

```text
agent:session:9f3d2a4b8c61
  thread_id=9f3d2a4b8c61
  user=alice
  agent=demo-agent
  goal=Plan next week's meetings.
  scratchpad=Need to confirm finance's availability.
  turn_count=4
  created_ts=1715990400.12
  last_active_ts=1715990650.83
  recent_turns=[{"role":"user","content":"...","ts":...}, ...]
```

Mọi lượt ghi — `start`, `appendTurn`, `setGoal` — đều chạy [`HSET`](https://redis.io/docs/latest/commands/hset) và [`EXPIRE`](https://redis.io/docs/latest/commands/expire) bên trong `multi()` / `exec()`, để việc rớt kết nối giữa hai lượt ghi không thể để phiên bị thiếu TTL. `txLock` dùng chung tuần tự hoá toàn bộ khối MULTI…EXEC này so với mọi transaction khác trên kết nối — trạng thái transaction của Lettuce gắn với kết nối, nên hai thread handler đồng thời cùng xếp hàng vào một MULTI sẽ làm đan xen các lượt ghi của chúng.

## Long-term memory store (The long-term memory store)

`LongTermMemory` sở hữu các document JSON, index vector, truy vấn recall và cơ chế khử trùng lặp lúc ghi ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/memory-layer/java-lettuce/src/main/java/com/redis/agentmem/LongTermMemory.java)):

```java
import com.redis.agentmem.LocalEmbedder;
import com.redis.agentmem.LongTermMemory;
import com.redis.agentmem.MemoryRecord;
import com.redis.agentmem.WriteResult;

LongTermMemory memory = new LongTermMemory(
        connection,
        txLock,
        "agentmem:idx",
        "agent:mem:",
        384,
        0.20,   // dedup threshold — tight at write time
        0.55,   // recall threshold — looser at read time
        null);  // default per-kind TTL map
LocalEmbedder embedder = LocalEmbedder.create();
memory.createIndex();  // idempotent

// Write a memory. The same KNN that powers recall also runs here at
// a tighter threshold so paraphrases of the same fact collapse.
float[] vec = embedder.encodeOne("The user prefers light mode in editors.");
WriteResult result = memory.remember(
        "The user prefers light mode in editors.",
        vec,
        "alice",
        "default",
        "semantic",
        "9f3d2a4b8c61",
        null);
System.out.printf("deduped=%s id=%s dist=%s%n",
        result.deduped(), result.id(), result.existingDistance());

// Recall against a later question.
float[] q = embedder.encodeOne("Which theme does this user like?");
for (MemoryRecord h : memory.recall(q, "alice", "default", null, 5, null)) {
    System.out.printf("%.3f [%s] %s%n", h.distance(), h.kind(), h.text());
}
```

Tóm tắt các comment trong code trên:

* `0.20` là ngưỡng dedup — chặt lúc ghi; `0.55` là ngưỡng recall — lỏng hơn lúc đọc; `null` nghĩa là dùng map TTL theo loại mặc định. `createIndex()` idempotent.
* Khi ghi một memory, cùng phép KNN dùng cho recall cũng chạy ở đây với ngưỡng chặt hơn, để các câu diễn đạt lại của cùng một sự thật gộp lại thành một.
* Đoạn cuối recall dựa trên một câu hỏi được đặt ra sau đó.

### Dùng các lệnh search và JSON có kiểu (Using the typed search and JSON commands)

Lettuce có các method có kiểu cho các lệnh Redis Search và Redis JSON mà helper cần. `ftSearch` nhận chuỗi truy vấn và một builder `SearchArgs`, còn tham số nhị phân `$vec` được truyền qua `SearchArgs.Builder.param(...)`:

```java
SearchArgs<byte[]> args = SearchArgs.<byte[]>builder()
        .param("vec", vecBytes)
        .returnField("user").returnField("namespace").returnField("kind")
        .returnField("source_thread").returnField("text")
        .returnField("created_ts").returnField("hit_count")
        .returnField("distance")
        .sortBy(SortByArgs.builder().attribute("distance").build())
        .limit(0, 5)
        .dialect(QueryDialects.DIALECT2)
        .build();

SearchReply<byte[]> reply = sync.ftSearch(
        indexName,
        filterClause + "=>[KNN 5 @embedding $vec AS distance]",
        args);
```

`getFields()` của mỗi kết quả là một `Map<String, FieldValue>`, và helper đọc các giá trị bằng `asString()`. Index được tạo bằng `ftCreate`, dùng `CreateArgs` cho đích JSON và tiền tố, cùng một builder `FieldArgs` cho mỗi field trong schema (`.name("$.text").as("text")` ánh xạ một JSON path sang alias ngắn mà các truy vấn dùng). Các lượt ghi JSON dùng `jsonSet` và `jsonNumincrby`:

```java
sync.jsonSet(keyBytes, JsonPath.ROOT_PATH, doc.toString());
sync.jsonNumincrby(keyBytes, JsonPath.of("$.hit_count"), 1);
```

`FT.INFO` là lệnh duy nhất mà Lettuce không có method có kiểu. Helper gửi nó bằng `dispatch()` với một `ProtocolKeyword` tự định nghĩa, có `getBytes()` trả về tên lệnh dạng chuỗi, và đọc reply dạng key/value xen kẽ mà `NestedMultiOutput` thu thập.

Các method có kiểu phân tích được cả reply RESP2 lẫn RESP3, nên demo không cố định phiên bản giao thức.

### Mô hình dữ liệu (Data model)

Mỗi memory là một document JSON tại `agent:mem:<id>`. Embedding được lưu dưới dạng một mảng JSON các số thực để document đọc được bằng mắt từ `redis-cli`; [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) vẫn đòi *vector truy vấn* ở dạng byte `float32` thô (`LocalEmbedder.toBytes()` đóng gói chúng theo thứ tự little-endian), bất kể document được index lưu nó như thế nào.

```json
agent:mem:7c3f8a1b9e02
{
  "id": "7c3f8a1b9e02",
  "user": "alice",
  "namespace": "default",
  "kind": "semantic",
  "source_thread": "9f3d2a4b8c61",
  "text": "The user prefers light mode in editors.",
  "embedding": [0.013, -0.041, ...],
  "created_ts": 1715990400.12,
  "hit_count": 0
}
```

Index Redis Search được khai báo trên kiểu document JSON với tên alias cho mỗi path, để cú pháp truy vấn gọn gàng:

```text
FT.CREATE agentmem:idx
  ON JSON PREFIX 1 agent:mem:
  SCHEMA
    $.text          AS text          TEXT
    $.user          AS user          TAG
    $.namespace     AS namespace     TAG
    $.kind          AS kind          TAG
    $.source_thread AS source_thread TAG
    $.created_ts    AS created_ts    NUMERIC SORTABLE
    $.hit_count     AS hit_count     NUMERIC SORTABLE
    $.embedding     AS embedding     VECTOR HNSW 6
                                       TYPE FLOAT32 DIM 384
                                       DISTANCE_METRIC COSINE
```

### Câu truy vấn (The query)

Cả recall và dedup đều dùng chung một truy vấn lai: một bộ lọc trước TAG trong ngoặc đơn, theo sau là `=>[KNN k @embedding $vec]`. Với `DIALECT 2`, Redis áp dụng bộ lọc trước và chỉ xếp hạng KNN trên các document khớp.

```text
FT.SEARCH agentmem:idx
  "(@user:{alice} @namespace:{default} @kind:{semantic})
     =>[KNN 5 @embedding $vec AS distance]"
  PARAMS 2 vec <384-float32-bytes>
  SORTBY distance
  RETURN 8 user namespace kind source_thread text created_ts hit_count distance
  DIALECT 2
```

`distance` là *khoảng cách* cosine (0 nghĩa là giống hệt, 2 nghĩa là ngược hẳn). Recall và dedup dùng chung hình dạng truy vấn; chỉ ngưỡng là khác — chặt lúc ghi để index không đầy những câu diễn đạt lại của cùng một sự thật, lỏng hơn lúc đọc để agent có một tấm lưới rộng hơn gồm các memory liên quan.

### TTL theo loại (Per-kind TTLs)

`remember` xác định TTL của entry dựa trên `kind` của memory:

| Loại       | TTL mặc định | Khi nào dùng                                                 |
|------------|--------------|--------------------------------------------------------------|
| `episodic` | 7 ngày       | Ảnh chụp từ một phiên cụ thể, nên hết hạn dần.               |
| `semantic` | không có     | Các sự thật và sở thích đã được chắt lọc mà agent mang theo. |

Bạn có thể ghi đè cho từng lượt ghi bằng cách truyền `ttlSeconds` khác null vào `remember`, hoặc đưa một `Map<String, Long>` khác vào constructor của `LongTermMemory` — ví dụ, để cho semantic memory TTL sáu tháng trong khi giữ episodic memory ở bảy ngày.

## Event log (The event log)

`AgentEventLog` là một wrapper mỏng bọc một Redis Stream theo từng thread ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/memory-layer/java-lettuce/src/main/java/com/redis/agentmem/AgentEventLog.java)):

```java
import com.redis.agentmem.AgentEvent;
import com.redis.agentmem.AgentEventLog;

AgentEventLog events = new AgentEventLog(connection, "agent:events:", 1000);
events.record(threadId, "turn_appended:user",
        "Schedule a budget review with finance.");
events.record(threadId, "memory_written",
        "wrote 7c3f8a1b9e02 as semantic");

for (AgentEvent e : events.recent(threadId, 20)) {
    System.out.println(e.action() + " " + e.detail());
}
```

`record` gọi [`XADD`](https://redis.io/docs/latest/commands/xadd) với `MAXLEN ~ 1000` qua `XAddArgs.Builder.maxlen(1000).approximateTrimming()`. Dấu ngã cho phép Redis cắt theo đơn vị nguyên node thay vì đúng N entry, rẻ hơn nhiều với cái giá là có thể vượt giới hạn tối đa khoảng một node — đánh đổi đúng đắn cho một audit log nơi độ dài chính xác không quan trọng.

Stream độc lập với Hash của phiên và các document JSON dài hạn: nó trả lời câu hỏi "chuyện gì vừa xảy ra" mà không cạnh tranh với hai thứ kia về indexing hay ngân sách bộ nhớ. Consumer group (không dùng trong demo này) sẽ cho phép các worker phía sau — bộ tóm tắt, bộ hợp nhất, pipeline kiểm toán — phát lại log mà không mất vị trí.

## Lưu ý về đồng thời (Concurrency caveats)

Ba helper ở trên đánh đổi tính đúng đắn khi đồng thời cao để lấy sự rõ ràng. Mỗi helper đều ổn trong một demo chạy một process, nhưng đưa code vào một agent thực tế nhiều worker sẽ làm lộ ra ba race condition đáng biết:

* **Working memory là đọc-sửa-ghi.** `AgentSession.appendTurn` gọi [`HGETALL`](https://redis.io/docs/latest/commands/hgetall), sửa list `recentTurns` trong code ứng dụng, rồi ghi Hash trở lại bằng [`HSET`](https://redis.io/docs/latest/commands/hset). Hai lượt đồng thời trên cùng thread có thể cùng đọc một `recentTurns`, thêm các entry khác nhau, rồi ghi lại — bên ghi sau cùng thắng, lượt còn lại âm thầm bị mất. Cách sửa vững chắc là hoặc một vòng lặp [`WATCH`](https://redis.io/docs/latest/commands/watch) / [`MULTI`](https://redis.io/docs/latest/commands/multi) / [`EXEC`](https://redis.io/docs/latest/commands/exec) quanh thao tác đọc-sửa-ghi, hoặc một [Lua script](https://redis.io/docs/latest/commands/eval) nhỏ thực hiện việc ghi thêm một cách nguyên tử phía server.

* **Khử trùng lặp dài hạn không nguyên tử.** `LongTermMemory.remember` chạy một tra cứu KNN [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search), quyết định ứng viên có phải bản trùng không, và (nếu không) gọi [`JSON.SET`](https://redis.io/docs/latest/commands/json.set). Hai worker cùng thấy một sự thật đang trên đường đi có thể đều không thấy lượt ghi chưa commit của bên kia và cùng chèn một memory mới. Cách sửa thực dụng là chấp nhận rằng index thỉnh thoảng sẽ chứa các bản gần trùng, và chạy một bộ hợp nhất (consolidator) nền định kỳ quét các cặp memory nằm trong khoảng cách hẹp rồi gộp chúng lại, thay vì cố làm cho bản thân lượt ghi nguyên tử.

* **Thread đang hoạt động là trạng thái của server.** Demo server giữ một `currentThreadId` duy nhất được đồng bộ qua một mutex tường minh; `seedAll`, `newThread` và `handleTurn` mỗi hàm đều nhả khoá giữa các thao tác, nên một lượt chạy đua với việc đổi thread có thể bắt được id cũ và áp dụng vào thread trước đó. Điều này chỉ mang tính hiển thị với một demo trình duyệt một user. Một agent nhiều user sẽ mang thread id trên chính request thay vì dưới dạng trạng thái dùng chung của server.

Hai mối quan tâm riêng của Java + Lettuce:

* `LocalEmbedder.encodeOne` / `encodeMany` được đánh dấu `synchronized` vì `Predictor` bên dưới không thread-safe. Nếu không, `Executors.newCachedThreadPool` của demo có thể gọi vào một predictor từ nhiều thread handler cùng lúc và làm hỏng trạng thái inference. Một deployment thông lượng cao hơn sẽ thay khoá đó bằng một pool nhỏ các instance `Predictor` hoặc một executor inference đơn luồng chuyên dụng.

* Cả ba helper dùng chung một kết nối Lettuce duy nhất. Kết nối Lettuce thread-safe với việc gửi từng lệnh riêng lẻ, nhưng trạng thái transaction (`MULTI` / các lệnh đã xếp hàng / `EXEC`) gắn với kết nối — hai thread đồng thời xếp hàng vào cùng một `MULTI` sẽ làm đan xen các lượt ghi, và `EXEC` của mỗi thread sẽ trả về một hỗn hợp reply. `txLock` dùng chung được truyền vào cả ba helper (`AgentSession`, `LongTermMemory` và `AgentEventLog`) và được giữ quanh mọi lời gọi Redis mà chúng gửi, không chỉ các khối `MULTI…EXEC`. Điều đó tuần tự hoá mọi thao tác trên kết nối, ổn với một demo một user nhưng đánh đổi mức đồng thời để lấy an toàn; một deployment thông lượng cao hơn sẽ dùng một pool nhỏ các kết nối qua `ConnectionPoolSupport` của Lettuce, để các handler có thể chạy lệnh song song.

Những lưu ý đó là có chủ đích. Một bản hiện thực thận trọng hơn sẽ che khuất những phần mang đậm hình dạng Redis của pattern; demo ưu tiên một đường code nhỏ, dễ đọc, ánh xạ trực tiếp lên các lệnh trong phần mô tả ở trên.

## Nạp sẵn long-term memory (Pre-seeding long-term memory)

Trong một deployment thực tế, kho memory được lấp đầy một cách tự nhiên khi agent suy luận trên các lượt của user: mỗi lượt tạo ra không hoặc nhiều memory đi vào kho, với cơ chế khử trùng lặp bắt các bản lặp lại. Với demo, `SeedMemory` nạp sẵn một tập nhỏ gồm cả semantic memory lẫn episodic memory, để ngay truy vấn recall đầu tiên đã trả về thứ gì đó hữu ích ([source](https://github.com/redis/docs/blob/main/content/develop/use-cases/memory-layer/java-lettuce/src/main/java/com/redis/agentmem/SeedMemory.java)):

```java
import com.redis.agentmem.SeedMemory;

LongTermMemory memory = new LongTermMemory(connection, txLock,
        "agentmem:idx", "agent:mem:", 384, 0.20, 0.55, null);
LocalEmbedder embedder = LocalEmbedder.create();
memory.createIndex();
int written = SeedMemory.seed(memory, embedder, "default", "default", "seed");
System.out.println("seeded " + written + " memories");
```

Danh sách seed trộn các sự thật và sở thích lâu dài (`semantic`) với các ảnh chụp từ những phiên trước (`episodic`), để control **Kind to write** trong demo có thứ để chuyển đổi khi một lượt mới đang được ghi nhớ.

## Demo tương tác (The interactive demo)

`DemoServer` chạy [`HttpServer`](https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html) của JDK ở port 8093, với một cached thread pool điều phối request tới các handler. Trang HTML có ba khung trực tiếp — working memory, các memory được recall, event log — cùng một bảng memory cho các thao tác quản trị. Các endpoint:

| Endpoint            | Chức năng                                                                       |
|---------------------|---------------------------------------------------------------------------------|
| `GET  /state`       | Thông tin index, phiên hiện tại, các long-term memory trong phạm vi, và các event gần đây. |
| `POST /turn`        | Embed văn bản, ghi thêm vào working memory, recall các memory tương tự, tuỳ chọn ghi một memory mới (có dedup), ghi thêm một event. |
| `POST /new_thread`  | Bắt đầu một thread mới; long-term memory và các thread khác không bị đụng tới.  |
| `POST /reset`       | Xoá mọi long-term memory và nạp lại bộ mẫu.                                     |
| `POST /drop_memory` | Xoá một long-term memory theo id.                                               |

Server giữ một `LocalEmbedder`, một `AgentSession`, một `LongTermMemory` và một `AgentEventLog` trong suốt vòng đời process. "Thread hiện tại" là một field `String` được bảo vệ bằng mutex, được nút **New thread** xoay vòng — mọi tab trình duyệt đều kế thừa cùng một thread cho tới khi bạn chủ động bắt đầu một thread mới.

## Chạy demo cục bộ (Run the demo locally)

1.  Clone repository [`redis/docs`](https://github.com/redis/docs) và chuyển vào thư mục
    ví dụ:

    ```bash
    git clone https://github.com/redis/docs.git
    cd docs/content/develop/use-cases/memory-layer/java-lettuce
    ```

2.  Build file fat jar. Bạn cần [JDK 17](https://adoptium.net/) trở lên và
    [Maven](https://maven.apache.org/):

    ```bash
    mvn -q package
    ```

    Lần build đầu tiên kéo về Lettuce, DJL và các thư viện native PyTorch — mất
    vài phút ở lần đầu và được cache cho các lần sau.

3.  Đảm bảo có một Redis instance với Redis Search và Redis JSON đang chạy cục bộ ở
    port 6379. [Redis Stack](https://redis.io/docs/latest/operate/oss_and_stack/install/install-stack)
    có sẵn cả hai, hoặc [Redis 8](https://redis.io/docs/latest/develop/ai/search-and-query) với
    các module Search và JSON được bật.

4.  Khởi động demo. Lần chạy đầu tiên tải trọng số PyTorch của `sentence-transformers/all-MiniLM-L6-v2`
    vào cache DJL cục bộ (~90 MB):

    ```bash
    java -jar target/agent-memory-lettuce.jar
    ```

    Hoặc qua Maven: `mvn -q exec:java`.

5.  Mở <http://localhost:8093> và thử vài lượt:

    *  **"Remind me which theme I prefer in editors."** — câu diễn đạt lại của một
       semantic memory đã seed ("The user dislikes dark mode and prefers a high-contrast
       light theme..."). Bạn sẽ thấy memory đó được recall với khoảng cách cosine
       khoảng 0.47, nằm thoải mái dưới ngưỡng recall mặc định 0.55.
    *  **"What did we discuss about the order-routing outage?"** — câu diễn đạt lại của
       một episodic memory đã seed; memory về postmortem sẽ được recall ở khoảng
       0.44. Chuyển dropdown **Kind to write** sang `skip` để bản thân câu hỏi
       không đi vào long-term memory.
    *  **"I prefer concise answers without filler phrases."** — câu diễn đạt lại của
       một *semantic* memory đã seed. Chuyển dropdown **Kind to write** sang
       `semantic` để KNN dedup chạy trong cùng loại với seed (dedup được giới hạn
       theo từng loại, một cách có chủ đích, để một lượt ghi episodic không thể gộp
       vào một semantic memory). Sau đó bạn sẽ thấy lượt ghi bị **dedup**
       vào memory hiện có ở khoảng cách cosine khoảng 0.15, với
       `hit_count` tăng lên trong bảng memory.
    *  **"My favorite color is teal."** — không liên quan tới seed nào; không có gì
       được recall dưới ngưỡng (mọi seed đều nằm trên 0.8), và memory mới
       được ghi dưới dạng `episodic` (hoặc `semantic`, tuỳ dropdown) với một id mới.
    *  Chuyển field **User** sang `bob` và hỏi lại bất kỳ câu nào ở trên — recall
       không trả về gì vì các seed memory nằm dưới `default`. Đó chính là bộ lọc
       trước TAG đang hoạt động bên trong [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search).
    *  Kéo **Recall threshold** xuống 0.30 để thấy các câu diễn đạt lại ở ranh giới
       rơi khỏi tập recall, rồi kéo lên 0.70 để thấy chúng quay lại.

    DJL điều khiển libtorch qua cùng kernel C++ với các binding PyTorch của Python,
    nên khoảng cách ở đây khớp với demo Python tới bốn chữ số thập phân.
    `sentence-transformers/all-MiniLM-L6-v2` đặt một câu diễn đạt lại trung thành
    vào khoảng khoảng cách cosine 0.15 – 0.50, một câu diễn đạt lại lỏng lẻo
    hoặc chủ đề liên quan vào khoảng 0.50 – 0.80, và các truy vấn không liên quan
    trên 0.8 — đó là lý do cho ngưỡng recall mặc định 0.55 và ngưỡng dedup
    mặc định 0.20. Một model embedding chặt chẽ hơn (hoặc được tinh chỉnh theo
    lĩnh vực) sẽ cho phép bạn siết cả hai; một model nhiễu hơn sẽ đẩy chúng lên.
    Ngưỡng phù hợp luôn là một hàm của model, kho dữ liệu, và mức độ thận trọng
    mà agent cần có khi chấp nhận một memory là khớp.

Server đọc/ghi trên Redis cục bộ của bạn. Index memory mặc định là `agentmem:idx`, các key JSON nằm dưới `agent:mem:`, Hash phiên nằm dưới `agent:session:`, và Stream event nằm dưới `agent:events:`. Các flag hữu ích (truyền sau file jar):

* `--host` / `--port` — đổi địa chỉ bind HTTP (mặc định `127.0.0.1:8093`).
* `--redis-host` / `--redis-port` — trỏ tới một Redis không phải cục bộ (mặc định `localhost:6379`).
* `--mem-index-name` / `--mem-key-prefix` / `--session-key-prefix` / `--event-key-prefix` — đổi vị trí tên index và ba tiền tố key (ví dụ, để chạy nhiều demo trên một Redis mà không đụng nhau).
* `--no-reset` — giữ các long-term memory đang có qua các lần khởi động lại thay vì xoá và nạp lại.
* `--session-ttl-seconds` — đổi TTL của working memory (mặc định 3600).
* `--dedup-threshold` — đổi ngưỡng khoảng cách cosine cho khử trùng lặp lúc ghi.
* `--recall-threshold` — đổi ngưỡng khoảng cách cosine mặc định cho recall.
