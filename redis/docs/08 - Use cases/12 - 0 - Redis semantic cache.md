# Redis semantic cache (Cache ngữ nghĩa với Redis)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/semantic-cache/>
> Tái sử dụng response của LLM cho các truy vấn tương tự về ngữ nghĩa, không chỉ giống hệt từng byte, để cắt giảm chi phí token, giảm độ trễ, và chia sẻ các câu trả lời đã được kiểm chứng giữa các user và session

## Khi nào nên dùng Redis làm semantic cache (When to use Redis as a semantic cache)

Dùng Redis làm semantic cache khi bạn cần tái sử dụng response của LLM cho các truy vấn tương tự về ngữ nghĩa — không chỉ giống hệt từng byte — để các câu hỏi được diễn đạt lại (paraphrased) hoặc gần trùng lặp bỏ qua toàn bộ pipeline embed–truy xuất–sinh (embed-retrieve-generate) và trả về một câu trả lời đã được kiểm chứng trước đó chỉ trong vài chục mili giây.

## Vì sao bài toán này khó (Why the problem is hard)

Mỗi câu hỏi lặp lại hoặc được diễn đạt lại khi tới LLM đều kích hoạt toàn bộ pipeline — embedding, truy xuất, sinh câu trả lời — đẩy chi phí mỗi truy vấn lên gấp 10–100 lần so với một lần tra cứu cache, và đẩy độ trễ P95 (độ trễ ở phân vị thứ 95) lên mức nhiều giây. Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Một cache khớp chính xác truyền thống** (key là chuỗi, value là response) chỉ hit khi truy vấn giống hệt từng byte, nên nó bỏ lỡ các câu gần trùng lặp như *"Chính sách đổi trả của bạn là gì?"* so với *"Làm sao để tôi trả lại một món hàng?"* — chính là loại truy vấn chiếm phần lớn trong các workload kiểu FAQ.
-   **Một vector database độc lập** có thể tìm các truy vấn tương tự trong quá khứ, nhưng thêm gánh nặng vận hành cho một thứ về bản chất chỉ là bài toán cache, và phần lớn thiếu khả năng quản lý TTL, eviction và lọc metadata hạng nhất — những tính năng mà cache cần để luôn đúng khi dữ liệu thay đổi liên tục (churn).
-   **Bỏ qua cache và dựa vào prompt caching ở phía nhà cung cấp model** giúp giảm giá cho các *tiền tố (prefix)* lặp lại nhưng vẫn chạy model từ đầu đến cuối ở mỗi lần gọi, nên không giải quyết được độ trễ hay việc tái sử dụng toàn bộ response giữa các user.

Khó khăn cốt lõi là tinh chỉnh ngưỡng (threshold): quá lỏng thì bạn trả về câu trả lời sai, quá chặt thì tỷ lệ hit sụp đổ. Semantic caching hiệu quả kết hợp so khớp tương đồng mềm (soft similarity matching) với các ranh giới metadata cứng (tenant, locale, phiên bản model, cờ an toàn — safety flag) để việc tái sử dụng luôn nằm trong các giới hạn được xác định rõ.

Pattern này khác với việc dùng Redis cho tìm kiếm vector trong RAG. Semantic caching lưu **toàn bộ response của LLM**, không phải các đoạn (chunk) tài liệu, và mục tiêu là **bỏ qua hoàn toàn LLM** khi hit, thay vì đưa ngữ cảnh truy xuất được vào LLM.

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Trả về câu trả lời đã cache cho các truy vấn được diễn đạt lại hoặc gần trùng lặp trong vài chục mili giây thay vì các lần round trip tới LLM mất nhiều giây.
-   Giảm chi tiêu token LLM cho các workload có pattern truy vấn lặp lại — bot FAQ, helpdesk, trợ lý tri thức nội bộ — từ 30% trở lên mà không có sự suy giảm chất lượng đo được.
-   Giới hạn phạm vi các câu trả lời đã cache theo tenant, locale, hoặc phiên bản model để việc tái sử dụng luôn nằm trong các ranh giới đã định, được áp dụng ngay bên trong truy vấn tương đồng thay vì trong code ứng dụng.
-   Để các câu trả lời cũ tự động hết hạn và loại bỏ các entry ít dùng (cold) khi bộ nhớ bị áp lực mà không cần dọn dẹp thủ công.
-   Chia sẻ các câu trả lời chất lượng cao đã được kiểm chứng giữa các user, session và kênh, trong khi vẫn giữ cache không phải là nguồn có thẩm quyền (non-authoritative) và có thể dựng lại bất cứ lúc nào.
-   Thêm semantic caching vào một Redis deployment sẵn có mà không cần cấp phát một vector database hay dịch vụ cache riêng — nó chỉ là thêm một index và một pattern key trên cùng instance.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi entry trong cache là một document [Hash](https://redis.io/docs/latest/develop/data-types/hashes) hoặc [JSON](https://redis.io/docs/latest/develop/data-types/json) duy nhất, chứa prompt, vector embedding của nó, response của LLM, và các field metadata — tenant, locale, phiên bản model, cờ an toàn. Một index [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) bao phủ field embedding cùng với các field metadata, nên một lần gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) duy nhất thực hiện KNN trên các prompt đã cache, với pre-filter TAG hoặc NUMERIC được áp dụng trong cùng một lượt. Khi hit vượt qua ngưỡng khoảng cách (distance threshold) đã cấu hình, ứng dụng trả về trực tiếp response đã cache; khi miss, nó chạy LLM rồi ghi prompt, response và metadata mới trở lại theo cùng pattern key, kèm một TTL.

Redis cung cấp các tính năng sau, khiến nó phù hợp làm semantic cache:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) và [JSON](https://redis.io/docs/latest/develop/data-types/json) lưu prompt, embedding, response và metadata cùng nhau dưới một key duy nhất, nên một lần cache hit trả về mọi thứ ứng dụng cần chỉ trong một lần round trip.
-   [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) với [HNSW vector index](https://redis.io/docs/latest/develop/ai/search-and-query/vectors) tìm prompt đã cache gần nhất vượt qua một ngưỡng tương đồng có thể cấu hình trong thời gian dưới một mili giây, và cùng lần gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) đó áp dụng các bộ lọc TAG và NUMERIC, nên việc cô lập tenant và giới hạn phạm vi namespace diễn ra ngay bên trong truy vấn, không phải trong logic ứng dụng.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) đặt TTL cho mỗi entry trong cache để các câu trả lời cũ tự hết hạn mà không cần dọn dẹp thủ công, giữ cho cache luôn khớp với cơ sở tri thức (knowledge base) bên dưới.
-   Các [chính sách eviction](https://redis.io/docs/latest/develop/reference/eviction) ở mức database (LRU / LFU) giới hạn bộ nhớ khi bị áp lực và tự động loại bỏ các entry ít dùng, để cache luôn nằm trong ngân sách khi phân bố prompt thay đổi.
-   Đọc và ghi từ bộ nhớ với độ trễ dưới một mili giây cho phép semantic cache chạy chung trên cùng Redis instance vốn đang xử lý session, rate limiting, hoặc truy xuất RAG mà không phát sinh thêm chi phí.

## Hệ sinh thái (Ecosystem)

Các thư viện, framework và dịch vụ được quản lý (managed) sau được xây dựng trên Redis cho semantic caching:

-   **Python**: [RedisVL](https://redis.io/docs/latest/develop/ai/redisvl) cung cấp API `SemanticCache` với embedding, ngưỡng khoảng cách, TTL và bộ lọc metadata có sẵn. Xem [hướng dẫn sử dụng LLM cache của RedisVL](https://redis.io/docs/latest/develop/ai/redisvl/user_guide/how_to_guides/llmcache) và [hướng dẫn tích hợp LangCache](https://redis.io/docs/latest/develop/ai/redisvl/user_guide/how_to_guides/langcache_semantic_cache).
-   **Framework**: [LangChain](https://redis.io/docs/latest/integrate/langchain-redis) (Redis làm LLM cache và vector store), [LlamaIndex](https://redis.io/docs/latest/integrate/llamaindex) (Redis làm ingestion cache và vector store), [LiteLLM](https://redis.io/docs/latest/integrate/litellm) (cache response khớp chính xác và theo ngữ nghĩa cho mọi nhà cung cấp), và [LangGraph](https://redis.io/docs/latest/integrate/langgraph) (middleware semantic cache cho các agent LangChain).
-   **Java**: [Spring AI](https://redis.io/docs/latest/integrate/spring-ai) cung cấp một Redis `SemanticCache` và một `SemanticCacheAdvisor` để gắn nó vào một `ChatClient`.
-   **Dịch vụ được quản lý (Managed)**: [Redis LangCache](https://redis.io/docs/latest/develop/ai/langcache) là một semantic cache được quản lý hoàn toàn, với REST API, ngưỡng khoảng cách có thể cấu hình, eviction tự động và metric có sẵn — không cần quản lý index hay tự nối dây phần embedding.
-   **API gateway**: [Kong AI Gateway](https://redis.io/docs/latest/integrate/kong#kong-ai-gateway) có plugin AI Semantic Cache lưu response trong Redis (chỉ có trong Kong AI Gateway Enterprise).

## Code mẫu để tự xây dựng Redis semantic cache (Code examples to build your own Redis semantic cache)

Các hướng dẫn sau trình bày cách xây dựng một semantic cache nhỏ dựa trên Redis, đặt phía trước một lần gọi LLM. Mỗi hướng dẫn có một demo tương tác chạy được, embed prompt đầu vào, chạy một lượt tra cứu KNN có ngưỡng trên cache với bộ lọc tenant và locale, trả về response đã cache khi hit, và khi miss thì gọi LLM rồi ghi prompt, response và metadata mới trở lại kèm một TTL.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/nodejs)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/go)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/rust)
* [NRedisStack (C#)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/dotnet)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/java-lettuce)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/semantic-cache/ruby)
