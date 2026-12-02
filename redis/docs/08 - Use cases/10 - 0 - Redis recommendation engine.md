# Redis recommendation engine (Hệ thống gợi ý với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/recommendation-engine/>
> Trả về gợi ý cá nhân hoá trong ngân sách độ trễ (latency budget) khắt khe bằng cách kết hợp vector similarity với các bộ lọc có cấu trúc trong một lần gọi Redis duy nhất

## Khi nào nên dùng Redis làm recommendation engine (When to use Redis as a recommendation engine)

Dùng Redis làm tầng phục vụ (serving layer) cho một recommendation engine khi bạn cần kết hợp độ tương đồng embedding (embedding similarity) với các bộ lọc thuộc tính có cấu trúc trong một ngân sách độ trễ khắt khe — thường là một pipeline nhiều giai đoạn gồm truy xuất ứng viên (candidate retrieval), chấm điểm (scoring) và xếp hạng lại (re-ranking), phải trả về trong vài chục mili giây, đồng thời phải kết hợp các tín hiệu phiên (session signal) thời gian thực vốn không thể chờ tới một chu kỳ batch.

## Vì sao bài toán này khó (Why the problem is hard)

Các pipeline gợi ý phải tạo ra một danh sách đã xếp hạng trong khoảng 200 ms tính từ đầu đến cuối, và giai đoạn phục vụ cần truy cập đồng thời vào embedding của item, metadata của item, feature của user và lịch sử tương tác gần đây. Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Một database quan hệ** có thể lưu embedding, metadata và feature của user, nhưng không thể
    thực hiện tìm kiếm láng giềng gần nhất xấp xỉ (approximate nearest-neighbour) dưới một mili giây với mức đồng thời lúc phục vụ. KNN
    trên hàng triệu vector không phải là thứ mà một row store được xây dựng để làm.
-   **Một vector database chuyên dụng** xử lý được KNN kèm lọc theo metadata, nhưng lại thêm một
    bề mặt cần mở rộng và giám sát riêng, thêm một bước nhảy mạng (network hop), và một lớp đồng bộ giữa metadata của item
    trong store chính với embedding trong vector store. Phần lớn chúng cũng được tối ưu cho
    các workload đọc nhiều, nạp dữ liệu theo batch, chứ không phải cho các lượt ghi dưới một mili giây xen kẽ với lượt đọc khi
    tín hiệu phiên cần cập nhật feature của user ngay giữa request.
-   **Tính trước các gợi ý ở chế độ offline** loại bỏ chi phí lúc phục vụ nhưng không thể phản ứng với
    hành vi trong phiên — user click vào một thứ gì đó, và request tiếp theo vẫn được xếp hạng dựa trên
    batch offline của ngày hôm qua.

Một tầng phục vụ dùng được cần có vector KNN, các bộ lọc trước (pre-filter) có cấu trúc, và các cập nhật feature theo từng user có hiệu lực ngay trong đường xử lý request — mà không phải dựng một vector store riêng rồi đồng bộ nó với store chính.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Trả về gợi ý cá nhân hoá với độ trễ P99 dưới 10 ms cho giai đoạn truy xuất, kể cả lúc
    mức đồng thời cao điểm.
-   Kết hợp độ tương đồng embedding với các pre-filter TAG, NUMERIC và TEXT trong một lần gọi
    [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) duy nhất, không cần join giữa các store.
-   Đưa các tín hiệu phiên thời gian thực (click, thời gian dừng xem — dwell time, thêm vào giỏ hàng) vào gợi ý *tiếp theo*
    mà không phải chờ một pipeline batch — một session vector được ghi bằng
    [`HSET`](https://redis.io/docs/latest/commands/hset) sẽ hiện diện ngay ở lần đọc kế tiếp hash
    feature của user, thứ mà ứng dụng truyền vào
    [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) làm query vector.
-   Làm mới embedding của item từ pipeline huấn luyện offline mà không gián đoạn phục vụ, bằng cách
    ghi đè field vector bằng [`HSET`](https://redis.io/docs/latest/commands/hset); index HNSW
    phản ánh vector mới ngay ở truy vấn kế tiếp. Với các thay đổi schema (khác số chiều hoặc
    khác model), cách làm tương tự được mở rộng thành ghi song song vào hai field (dual-field write), sau đó
    [`FT.ALTER`](https://redis.io/docs/latest/commands/ft.alter) hoặc hoán đổi tiền tố key được index.
-   Đặt chung embedding của item, metadata của item, feature của user và trạng thái tương tác ngắn hạn trong
    cùng một tầng phục vụ, loại bỏ các bước nhảy giữa các store trên đường xử lý request.
-   Chạy index gợi ý trên cùng Redis instance vốn đã có trong stack để xử lý cache,
    session, hoặc rate limiting — không cần thêm hạ tầng.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi item là một document [Hash](https://redis.io/docs/latest/develop/data-types/hashes) hoặc
[JSON](https://redis.io/docs/latest/develop/data-types/json) duy nhất, chứa cả vector embedding lẫn
metadata có cấu trúc của nó — danh mục, thương hiệu, giá, cờ còn hàng, điểm độ phổ biến. Một index
[Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) duy nhất bao phủ field vector và
mọi field dùng để lọc, nên một lần gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) có thể thực hiện truy xuất KNN
trên hàng triệu item, với pre-filter TAG, NUMERIC hoặc TEXT được áp dụng trong cùng
một lượt. Feature theo từng user nằm trong một hash riêng mà ứng dụng cập nhật một cách nguyên tử (atomic) bằng
[`HSET`](https://redis.io/docs/latest/commands/hset) và
[`HINCRBYFLOAT`](https://redis.io/docs/latest/commands/hincrbyfloat); lần tới khi ứng dụng đọc
hash đó để dựng truy vấn, nó sẽ thấy lượt click, nhờ đó tín hiệu phiên được đưa vào việc chấm điểm mà không cần bất kỳ chu kỳ
batch nào.

Redis cung cấp các tính năng sau, khiến nó phù hợp làm tầng phục vụ cho hệ thống gợi ý:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) và
    [JSON](https://redis.io/docs/latest/develop/data-types/json) lưu embedding và metadata có cấu trúc
    của mỗi item trong một bản ghi duy nhất, nên bước truy xuất đọc được mọi thứ bộ chấm điểm cần chỉ trong một lần round trip.
-   [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) với
    [HNSW vector index](https://redis.io/docs/latest/develop/ai/search-and-query/vectors) thực hiện
    KNN xấp xỉ trên field embedding với tốc độ của HNSW, và cùng lần gọi
    [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) đó áp dụng các bộ lọc TAG / NUMERIC / TEXT
    để thu hẹp tập ứng viên chỉ trong một lượt.
-   [`FT.HYBRID`](https://redis.io/docs/latest/commands/ft.hybrid) (Redis 8.4+) kết hợp độ tương đồng văn bản và vector
    thành một kết quả xếp hạng duy nhất thông qua Reciprocal Rank Fusion hoặc tổ hợp tuyến tính, cho các
    truy vấn mà việc khớp từ vựng (lexical match) nên đóng góp vào điểm số, chứ không chỉ dùng để chặn lọc tập ứng viên.
-   Các cập nhật [`HSET`](https://redis.io/docs/latest/commands/hset) và
    [`HINCRBYFLOAT`](https://redis.io/docs/latest/commands/hincrbyfloat) vào hash feature của user là
    nguyên tử, nên lần tới khi ứng dụng đọc hash đó để dựng truy vấn, nó sẽ thấy lượt click
    — tín hiệu phiên được đưa vào việc chấm điểm mà không cần chu kỳ batch hay vô hiệu hoá cache.
-   Ghi đè field vector bằng [`HSET`](https://redis.io/docs/latest/commands/hset) sẽ cập nhật lại
    entry HNSW ngay tại chỗ; với các thay đổi về embedding model,
    [`FT.ALTER`](https://redis.io/docs/latest/commands/ft.alter) và các pattern ghi song song hai field cho phép bạn thay
    model mới vào mà không phải tạm ngưng index đang phục vụ.
-   Đọc và ghi từ bộ nhớ với độ trễ dưới một mili giây cho phép index gợi ý chạy chung trên cùng
    Redis instance vốn đang xử lý cache, session, hoặc rate limiting mà không phát sinh thêm chi phí.

## Hệ sinh thái (Ecosystem)

Các thư viện và framework sau được xây dựng trên Redis Search cho các workload gợi ý:

-   **Python**: [RedisVL](https://redis.io/docs/latest/develop/ai/redisvl) làm client tìm kiếm vector
    cấp cao, và
    [LangChain Redis integration](https://redis.io/docs/latest/integrate/langchain-redis)
    cho các chuỗi truy xuất dựa trên embedding.
-   **Node.js**: [`redis-om-node`](https://redis.io/docs/latest/integrate/redisom-for-node-js) cho các document
    Hash/JSON được ánh xạ object và các truy vấn Redis Search.
-   **Go**: [`go-redis`](https://github.com/redis/go-redis) với hỗ trợ Redis Search đầy đủ
    cho KNN qua FT.SEARCH và các bộ lọc có cấu trúc.
-   **Java**: [Spring AI](https://redis.io/docs/latest/integrate/spring-ai) cho Redis vector store có
    bộ lọc metadata, đằng sau interface `VectorStore` khả chuyển (portable) của Spring.
-   **Nền tảng ML (ML platforms)**: [NVIDIA Merlin](https://github.com/NVIDIA-Merlin) cho online feature store
    và tầng truy xuất dùng Redis làm nền tảng phục vụ.

## Code mẫu để tự xây dựng Redis recommendation engine (Code examples to build your own Redis recommendation engine)

Các hướng dẫn sau trình bày cách xây dựng một service gợi ý sản phẩm nhỏ dựa trên Redis. Mỗi hướng dẫn có một demo tương tác chạy được, cho phép bạn embed một truy vấn, truy xuất ứng viên bằng KNN, lọc theo danh mục và giá, đưa các lượt click trở lại làm tín hiệu phiên, và quan sát gợi ý tiếp theo kết hợp chúng ngay lập tức.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/go)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/rust)
* [NRedisStack (C#)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/dotnet)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/java-lettuce)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/recommendation-engine/ruby)
