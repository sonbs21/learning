# Redis làm memory layer (Redis as a memory layer)

> Nguồn: <https://redis.io/docs/latest/develop/use-cases/memory-layer/>
> Bộ nhớ lâu dài xuyên suốt các session và task — working memory theo từng thread, khả năng nhớ lại ngữ nghĩa dài hạn (long-term semantic recall), và một event log theo thứ tự thời gian — trên một Redis instance duy nhất, với lượt đọc dưới một mili giây trên đường nóng (hot path) của vòng lặp agent

## Khi nào nên dùng Redis làm memory layer (When to use Redis as a memory layer)

Dùng Redis làm memory layer (lớp bộ nhớ) khi mỗi bước suy luận cần nhớ lại cả *những gì vừa xảy ra trong session này* lẫn *những gì agent đã học được theo thời gian* trong một ngân sách độ trễ khắt khe cho mỗi bước — mà không phải dựng riêng một vector database, một message broker và một session store cho từng tầng.

Khi bạn sẵn sàng cho production, [Redis Agent Memory](https://redis.io/docs/latest/develop/ai/context-engine/agent-memory) là cách nhanh nhất để có một memory layer sẵn sàng cho production — dưới dạng dịch vụ được quản lý (managed service) trên Redis Cloud, hoặc tự quản lý tại chỗ (on-prem).

## Vì sao bài toán này khó (Why the problem is hard)

LLM là phi trạng thái (stateless). Mỗi lần gọi API đều bắt đầu từ con số không, trừ khi ứng dụng cung cấp ngữ cảnh liên quan. Không có memory layer, agent phải suy ra lại thông tin bằng các lần gọi LLM bổ sung, mất khả năng cá nhân hoá giữa các session, và không thể phối hợp trạng thái trong các deployment nhiều agent (multi-agent). Một số cách xử lý tạm hiển nhiên có những nhược điểm thực sự:

-   **Một vector database độc lập** có thể đánh index cho các ký ức ngữ nghĩa dài hạn, nhưng không bao phủ được trạng thái làm việc của session hay một log hành động có thứ tự, và đặt một service riêng trên hot path của agent sẽ thêm độ trễ, tích luỹ dần qua các vòng lặp suy luận nhiều bước.
-   **Lưu session trong process hoặc trên app server** giữ working memory gần agent, nhưng sẽ biến mất khi process khởi động lại và không thể chia sẻ giữa các deployment nhiều agent hoặc có cân bằng tải — chính là topology mà phần lớn các agent production cuối cùng sẽ dùng.
-   **Nhồi mọi thứ vào context window của LLM** chuyển chi phí bộ nhớ sang mỗi lần gọi API, chạm tới giới hạn ngữ cảnh của model ở các session chạy lâu, và chắc chắn làm giảm chất lượng suy luận khi ngữ cảnh lớn dần.

Khó khăn cốt lõi là agent cần *nhiều loại* bộ nhớ cùng lúc — trạng thái làm việc ngắn hạn theo từng thread, khả năng nhớ lại bền vững theo ý nghĩa, và một dấu vết kiểm toán (audit trail) của các hành động gần đây — mỗi loại có quy tắc lưu giữ và kiểu truy cập riêng. Ánh xạ cả ba lên một công cụ cơ bản duy nhất (chỉ một vector index, chỉ một key-value store, chỉ một append log) buộc phải thoả hiệp, dẫn tới hoặc mất ngữ cảnh hoặc thêm các lần gọi LLM. Bộ nhớ cũng phải luôn có giới hạn; nếu không có khử trùng lặp (deduplication), tóm tắt (summarization) và hợp nhất nền (background consolidation), ngữ cảnh cũ sẽ chất đống và làm giảm độ chính xác ở các bước sau.

Pattern này khác với [session storage](https://redis.io/docs/latest/develop/use-cases/session-store) thông thường (chỉ trải dài trong một session của user, không có khả năng nhớ lại theo ngữ nghĩa), khác với [semantic caching](https://redis.io/docs/latest/develop/use-cases/semantic-cache) (khử trùng lặp các lần gọi LLM, không phải tri thức tích luỹ của agent), và khác với truy xuất RAG trên một kho tài liệu bên ngoài (tài liệu tham chiếu tĩnh, không phải trải nghiệm của chính agent).

## Bạn có thể kỳ vọng gì từ giải pháp Redis (What you can expect from a Redis solution)

Bạn có thể:

-   Lưu và tiếp tục các session của agent theo thread ID qua các lần khởi động lại và giữa các worker được cân bằng tải.
-   Nhớ lại các ký ức dài hạn theo độ tương đồng ngữ nghĩa thay vì theo key chính xác, được giới hạn phạm vi theo user, namespace, hoặc loại ký ức.
-   Ngăn bộ nhớ phình to bằng cách khử trùng lặp các ký ức gần giống hệt nhau ngay lúc ghi, dùng chính vector index phục vụ việc nhớ lại.
-   Chạy semantic caching, truy xuất RAG và memory layer cùng nhau trên một Redis deployment duy nhất, dùng chung hạ tầng vector index.
-   Giữ mỗi bước trong vòng lặp suy luận của agent trong ngân sách — đọc và ghi Redis dưới một mili giây, nên memory layer không chiếm phần lớn độ trễ của mỗi bước.

## Redis hỗ trợ giải pháp như thế nào (How Redis supports the solution)

Trong thực tế, mỗi tầng của memory layer được ánh xạ lên một công cụ cơ bản của Redis vốn đã có sẵn trong cluster. **Working memory** của một session đang hoạt động là một [Hash](https://redis.io/docs/latest/develop/data-types/hashes) tại một key xác định như `agent:session:{thread_id}`, chứa bản nháp đang chạy (scratchpad), mục tiêu hiện tại và các lượt hội thoại gần đây — được ghi bằng [`HSET`](https://redis.io/docs/latest/commands/hset) và đọc trong một lần round trip bằng [`HGETALL`](https://redis.io/docs/latest/commands/hgetall). **Long-term memory** (bộ nhớ dài hạn) — cả episodic ("những gì đã xảy ra trong các session trước") lẫn semantic ("những gì agent đã học được về user hoặc lĩnh vực này") — nằm dưới dạng các document [JSON](https://redis.io/docs/latest/develop/data-types/json) mang một vector embedding, được [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) đánh index trên một [field vector HNSW](https://redis.io/docs/latest/develop/ai/search-and-query/vectors) cùng với các field tag (user, namespace, loại ký ức, thread nguồn). Agent nhớ lại các ký ức bằng một lần gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) kết hợp độ tương đồng vector với lọc theo metadata, và cùng phép kiểm tra tương đồng đó chạy lúc ghi để khử trùng lặp các ký ức gần giống hệt nhau trước khi chúng vào store. **Một event log theo thứ tự thời gian** ghi lại các hành động và quan sát gần đây của agent là một [Stream](https://redis.io/docs/latest/develop/data-types/streams), được ghi thêm bằng [`XADD`](https://redis.io/docs/latest/commands/xadd), phát lại bằng [`XREVRANGE`](https://redis.io/docs/latest/commands/xrevrange), và giới hạn kích thước bằng [`XTRIM`](https://redis.io/docs/latest/commands/xtrim).

Redis cung cấp các tính năng sau, khiến nó phù hợp làm memory layer:

-   [Hashes](https://redis.io/docs/latest/develop/data-types/hashes) giữ working memory của mỗi session dưới một key, nên việc nạp hoặc lưu trạng thái của một thread chỉ tốn một lần round trip.
-   Các document [JSON](https://redis.io/docs/latest/develop/data-types/json) lưu mỗi ký ức dài hạn cùng với vector embedding và metadata của nó, nên một lần tìm kiếm tương đồng trả về mọi thứ agent cần mà không phải tra cứu lần hai.
-   [Redis Search](https://redis.io/docs/latest/develop/ai/search-and-query) với [HNSW vector index](https://redis.io/docs/latest/develop/ai/search-and-query/vectors) nhớ lại các ký ức theo ý nghĩa trong thời gian dưới một mili giây, và cùng lần gọi [`FT.SEARCH`](https://redis.io/docs/latest/commands/ft.search) đó áp dụng các bộ lọc TAG và NUMERIC, nên việc giới hạn phạm vi theo user, namespace và loại ký ức diễn ra ngay bên trong truy vấn thay vì trong code ứng dụng.
-   [Streams](https://redis.io/docs/latest/develop/data-types/streams) giữ một log có thứ tự các hành động và quan sát của agent, [`XTRIM`](https://redis.io/docs/latest/commands/xtrim) giới hạn thời gian lưu giữ mà không cần dọn dẹp thủ công, và consumer group cho phép các worker phía sau — bộ tóm tắt (summarizer), bộ hợp nhất (consolidator) — phát lại log mà không mất vị trí đọc.
-   [`EXPIRE`](https://redis.io/docs/latest/commands/expire) tự động hoá sự phai nhạt (decay) của bộ nhớ theo từng tầng — TTL ngắn cho working memory, dài hơn cho các ký ức dài hạn dạng episodic, không có TTL cho các ký ức dạng semantic — nên ngữ cảnh cũ tự rơi rụng mà không cần job dọn dẹp riêng. (Event log được giới hạn riêng, bằng [`XADD MAXLEN`](https://redis.io/docs/latest/commands/xadd) trên Stream, chứ không phải bằng `EXPIRE`.)
-   Đọc và ghi từ bộ nhớ với độ trễ dưới một mili giây giữ mỗi lượt của vòng lặp agent trong ngân sách, và một Redis instance duy nhất có thể chứa working memory, long-term recall, event log, semantic caching và truy xuất RAG mà không phát sinh thêm chi phí hạ tầng.

## Hệ sinh thái (Ecosystem)

Các thư viện, framework và dịch vụ được quản lý sau được xây dựng trên Redis cho memory layer:

-   **Python**: [RedisVL](https://redis.io/docs/latest/develop/ai/redisvl) cung cấp các helper cho vector index, quản lý session (session manager) và semantic memory mà bạn có thể kết hợp thành một memory layer.
-   **Framework**: [LangChain](https://redis.io/docs/latest/integrate/langchain-redis) hỗ trợ Redis làm backend cho lịch sử chat và bộ nhớ, và [LangGraph](https://redis.io/docs/latest/integrate/langgraph) có các Redis checkpointer cho trạng thái thread cùng một Redis store cho các ký ức dài hạn trải dài qua nhiều thread. [LlamaIndex](https://redis.io/docs/latest/integrate/llamaindex) giữ lịch sử chat của từng user trong một Redis chat store. Với các agent Google ADK, tích hợp [Google ADK](https://redis.io/docs/latest/integrate/google-adk) bổ sung bộ nhớ session và dài hạn dựa trên Redis Agent Memory. Với các agent TypeScript, tích hợp [Vercel AI SDK](https://redis.io/docs/latest/integrate/vercel-ai-sdk) bổ sung bộ nhớ session và dài hạn dựa trên Redis Agent Memory.
-   **AWS**: các agent runtime của [Amazon Bedrock](https://redis.io/docs/latest/integrate/amazon-bedrock) tích hợp với Redis để lưu trữ bộ nhớ bền vững và tìm kiếm vector.
-   **Mọi ngôn ngữ**: các Redis client library tiêu chuẩn đáp ứng được pattern bên dưới cho các vòng lặp agent tự viết.
-   **Java**: [Spring AI](https://redis.io/docs/latest/integrate/spring-ai) có một Redis chat memory repository lưu các message của mỗi cuộc hội thoại dưới dạng document Redis JSON, với thời hạn hết hạn tuỳ chọn.
-   **Dịch vụ được quản lý (Managed)**: [Redis Agent Memory](https://redis.io/docs/latest/develop/ai/context-engine/agent-memory) là một dịch vụ bộ nhớ agent được quản lý, với giao diện REST và MCP, các tầng working memory và long-term memory, khử trùng lặp, tóm tắt và hợp nhất nền — hữu ích khi bạn không muốn tự xây dựng và vận hành pattern bên dưới.
-   **Python**: [Mem0](https://redis.io/docs/latest/integrate/mem0) trích xuất các sự kiện (fact) từ cuộc hội thoại và giữ chúng trong Redis dưới dạng các ký ức mà bạn tìm kiếm theo ý nghĩa, cho từng user, agent, hoặc lượt chạy (run).

## Code mẫu để tự xây dựng Redis memory layer (Code examples to build your own Redis memory layer)

Các hướng dẫn sau trình bày cách xây dựng một memory layer nhỏ dựa trên Redis chỉ bằng các lệnh Redis tiêu chuẩn — working memory trong một hash cho mỗi thread, long-term memory dưới dạng document JSON với một vector index, event log trong một stream, và TTL theo từng tầng để bộ nhớ phai nhạt dần. Mỗi hướng dẫn có một demo tương tác chạy được, cho phép bạn gửi các lượt hội thoại, quan sát working memory được cập nhật, xem việc nhớ lại theo ngữ nghĩa từ các ký ức trước đó, và kiểm tra event log.

* [redis-py (Python)](https://redis.io/docs/latest/develop/use-cases/memory-layer/redis-py)
* [node-redis (Node.js)](https://redis.io/docs/latest/develop/use-cases/memory-layer/nodejs)
* [NRedisStack (C#)](https://redis.io/docs/latest/develop/use-cases/memory-layer/dotnet)
* [redis-rs (Rust)](https://redis.io/docs/latest/develop/use-cases/memory-layer/rust)
* [go-redis (Go)](https://redis.io/docs/latest/develop/use-cases/memory-layer/go)
* [Jedis (Java)](https://redis.io/docs/latest/develop/use-cases/memory-layer/java-jedis)
* [Lettuce (Java)](https://redis.io/docs/latest/develop/use-cases/memory-layer/java-lettuce)
* [Predis (PHP)](https://redis.io/docs/latest/develop/use-cases/memory-layer/php)
* [redis-rb (Ruby)](https://redis.io/docs/latest/develop/use-cases/memory-layer/ruby)
