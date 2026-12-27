# Distributed tracing trong microservices

> Nguồn: https://www.geeksforgeeks.org/system-design/distributed-tracing-in-microservices/

Distributed tracing (truy vết phân tán) trong [microservices](https://www.geeksforgeeks.org/system-design/microservices/) là phương pháp giám sát và lần theo đường đi của một request người dùng khi nó đi qua nhiều service liên kết với nhau trong kiến trúc microservices.

- Trong hệ thống phân tán, một request tương tác với nhiều service, mỗi service xử lý một phần công việc.
- [Distributed tracing](https://www.geeksforgeeks.org/system-design/distributed-tracing-system-design/) gán một ID duy nhất cho mỗi request để theo dõi luồng của nó qua các service.
- Mỗi service ghi log chi tiết quá trình xử lý kèm định danh này, giúp dễ truy vết và gỡ lỗi.

![What-is-Distributed-Tracing](https://media.geeksforgeeks.org/wp-content/uploads/20240906123118/What-is-Distributed-Tracing.webp)

Bằng cách liên kết các log này với nhau, lập trình viên có thể hình dung toàn bộ hành trình của request, giúp dễ xác định điểm nghẽn hiệu năng, xử lý lỗi và hiểu tương tác giữa các service.

### Tracing – một trụ cột cốt lõi của observability

Distributed tracing là một trong Ba trụ cột của observability (khả năng quan sát), cùng với metric và log, cho bạn hiểu biết đầy đủ về sức khỏe của hệ thống.

#### 1. Metric (cái "gì")

- Dữ liệu dạng số, đã tổng hợp. Chúng cho bạn biết điều gì đang xảy ra.
- **Ví dụ:** "Độ trễ p99 của payment service là 2,5 giây."

#### 2. Log (cái "tại sao")

- Các bản ghi văn bản chi tiết, có thời điểm, về từng sự kiện riêng lẻ. Chúng cho bạn biết tại sao điều gì đó xảy ra.
- **Ví dụ:** "ERROR: Payment failed for user_id: 123. Reason: 'Connection to payment processor timed out'."

#### 3. Trace (cái "ở đâu")

- Góc nhìn end-to-end về hành trình của một request. Chúng cho bạn biết vấn đề nằm ở đâu.
- **Ví dụ:** "Request mất 2,5 giây vì API gateway (20ms) và auth service (50ms) đều nhanh, nhưng payment service (2430ms) là điểm nghẽn."

Log cho bạn biết tại sao một service lỗi, còn trace cho bạn biết ngay từ đầu nên nhìn vào service nào.

### Cấu trúc của một distributed trace

#### 1. Trace

Toàn bộ hành trình end-to-end của một request. Trace là tập hợp mọi span liên quan tới request đó. Nó được xác định bằng một Trace ID duy nhất.

#### 2. Span

Đơn vị công việc cơ bản. Một span biểu diễn một thao tác trong một service, như một request HTTP, một truy vấn cơ sở dữ liệu hay một lời gọi hàm. Nó chứa:

- Tên thao tác (ví dụ `HTTP GET /api/user`)
- Thời điểm bắt đầu và kết thúc
- Một Span ID duy nhất
- Một Parent ID (là Span ID của thao tác đã gọi nó)
- Tag/thuộc tính (ví dụ `http.status_code: 200`, `user.id: 123`)

#### 3. Span Context

Đây là "hộ chiếu" của một request. Nó là một mẩu dữ liệu nhỏ chứa Trace ID và Span ID hiện tại.

#### 4. Context Propagation

Đây là cơ chế truyền Span Context từ service này sang service khác. Thường được thực hiện bằng cách chèn nó vào HTTP header (như header `traceparent`) hoặc metadata của hàng đợi thông điệp.

### Cách distributed tracing hoạt động

Distributed tracing theo dõi một request khi nó đi qua nhiều service, giúp lập trình viên hiểu toàn bộ luồng và xác định điểm nghẽn hiệu năng.

- **Request đi vào:** request của người dùng tới API Gateway; gateway sinh một Trace ID duy nhất và một Span ID gốc (root) để bắt đầu theo dõi request.
- **Chèn context:** API Gateway truyền Trace ID và Span ID trong header của request khi gọi service khác, cho phép lan truyền trace.
- **Nhận request:** service nhận trích Trace ID và Parent Span ID từ header để tiếp tục trace.
- **Tạo span mới:** service tạo Span ID riêng và liên kết với span cha, thiết lập quan hệ cha-con.
- **Lặp lại quá trình:** nếu service gọi tiếp service khác hoặc cơ sở dữ liệu, các span con khác được tạo để theo dõi các thao tác đó.
- **Xuất span:** khi các thao tác kết thúc, thông tin span như thời điểm, ID và metadata được gửi tới một tracing backend như Jaeger hoặc Zipkin.
- **Ghép trace:** tracing backend thu thập mọi span có cùng Trace ID và dùng quan hệ cha-con để dựng lại trace end-to-end hoàn chỉnh của request.

**Ví dụ:** User Request -> API Gateway (Span A) -> User Service (Span B) -> Database Query (Span C) -> Jaeger/Zipkin ghép mọi span thành một trace hoàn chỉnh nhờ cùng Trace ID.

*Ghi chú của người dịch: ví dụ cài đặt với Spring Boot và Zipkin có ở bài [Theo dõi các service bằng Zipkin](../13-spring-cloud/13-11-tracing-services-with-zipkin.md).*

### Các bước cài đặt distributed tracing

Distributed tracing đòi hỏi gắn công cụ đo (instrument) vào các service, lan truyền trace context và thu thập dữ liệu trace để trực quan hóa luồng request trong hệ thống phân tán.

#### 1. Chọn chuẩn và công cụ tracing

Chọn một chuẩn tracing và một backend để thu thập, lưu trữ và trực quan hóa trace.

**Chuẩn:** OpenTelemetry (OTel) là chuẩn hiện đại, trung lập với nhà cung cấp, cho dữ liệu observability (metric, log và trace), giúp tránh bị khóa chặt vào một nhà cung cấp.

**Công cụ:** Jaeger và Zipkin (mã nguồn mở), hoặc các giải pháp thương mại như Datadog, New Relic và AWS X-Ray.

#### 2. Gắn công cụ đo vào code

Thêm chức năng tracing vào các service để chúng có thể sinh và xuất span.

**Tự động:** các tích hợp với framework (ví dụ Spring Boot, ASP.NET Core) tự động tạo span cho request HTTP, truy vấn cơ sở dữ liệu và các thao tác phổ biến khác.

**Thủ công:** lập trình viên tự tạo span cho các thao tác nghiệp vụ riêng như `calculate-shipping-cost` hay `process-payment`.

#### 3. Cài đặt lan truyền context

Đảm bảo thông tin trace được tự động truyền giữa các service.

**Bao gồm:** thêm và đọc các header như `traceparent` và `baggage` trong request HTTP, lời gọi gRPC và hàng đợi thông điệp, để trace được nối tiếp qua các service.

#### 4. Triển khai tracing backend

Thiết lập hạ tầng để thu thập, lưu trữ và trực quan hóa dữ liệu trace.

**Thành phần:** tracing collector, hệ thống lưu trữ (ví dụ Elasticsearch, Cassandra) và giao diện trực quan hóa (ví dụ Jaeger Dashboard).

**Mục đích:** các service xuất span tới backend, nơi các trace hoàn chỉnh được ghép lại và hiển thị.

#### 5. Cấu hình lấy mẫu (sampling)

Truy vết mọi request có thể sinh lượng dữ liệu khổng lồ, nên lấy mẫu được dùng để giảm chi phí lưu trữ và xử lý.

**Lấy mẫu từ đầu (head-based):** quyết định ngay khi request bắt đầu có truy vết nó hay không, thường dựa trên một tỷ lệ phần trăm (ví dụ truy vết 5% request).

**Lấy mẫu từ cuối (tail-based):** thu thập mọi span và quyết định ở cuối có giữ trace hay không, nhờ đó luôn giữ được các trace quan trọng như lỗi hay request chậm.

### Phân tích và diễn giải trace

Phân tích trace giúp hiểu luồng request qua các microservice, xác định điểm nghẽn hiệu năng và chẩn đoán lỗi trong hệ thống phân tán.

#### 1. Hiểu cấu trúc của một trace

Một trace biểu diễn toàn bộ hành trình của một request qua nhiều service.

- **Tổng quan trace:** một trace gồm nhiều span biểu diễn các thao tác khác nhau trong các service.
- **Span và quan hệ:** các span liên kết theo phân cấp cha-con; span gốc là điểm vào của request, các span con biểu diễn các thao tác tiếp theo.

#### 2. Trực quan hóa trace

Các công cụ trực quan hóa giúp phân tích tương tác giữa các service và dòng thời gian thực thi.

- **Dạng dòng thời gian:** các công cụ như Jaeger, Zipkin và OpenTelemetry UI hiển thị trace theo dòng thời gian, cho thấy thời lượng thao tác và tương tác giữa các service.
- **Đồ thị phụ thuộc service:** cho thấy quan hệ và phụ thuộc giữa các service, giúp dễ hiểu cách hệ thống giao tiếp.

#### 3. Phân tích chỉ số hiệu năng

Phân tích hiệu năng giúp tìm ra chỗ chậm và tối ưu thời gian phản hồi.

- **Phân tích độ trễ:** xác định các span có thời gian thực thi cao bất thường, có thể là dấu hiệu điểm nghẽn.
- **Xác định đường găng (critical path):** tìm chuỗi span phụ thuộc nhau dài nhất, vì nó thường quyết định tổng thời gian phản hồi.
- **Vấn đề đồng thời:** phát hiện các thao tác lẽ ra chạy song song nhưng lại chạy tuần tự, gây chậm không cần thiết.

#### 4. Phân tích phụ thuộc và điểm nghẽn

Phân tích phụ thuộc giữa các service để tìm vấn đề hiệu năng.

- **Độ trễ do phụ thuộc service:** xác định độ trễ do một service phải chờ service khác phản hồi.
- **Phân tích hàng đợi và cơ sở dữ liệu:** xem xét tương tác với cơ sở dữ liệu, hàng đợi và API bên ngoài, vì độ trễ cao có thể cho thấy phụ thuộc chậm hoặc tranh chấp tài nguyên.

#### 5. Mẫu tải và lưu lượng

Nghiên cứu trace dưới các mức tải khác nhau để hiểu hành vi hệ thống.

- **Lấy mẫu trace khi tải cao:** phân tích các trace được lấy mẫu trong lúc lưu lượng cao để phát hiện độ trễ tăng, lỗi hoặc các mẫu lỗi.
- **Phân bố lưu lượng:** kiểm tra request có được phân bố đều giữa các service không, để phát hiện vấn đề cân bằng tải hoặc điểm nghẽn service.

### Thách thức về observability trong microservices

Observability trong microservices giúp giám sát và hiểu hệ thống phân tán, nhưng một số thách thức có thể khiến việc giám sát hiệu quả trở nên khó khăn.

#### 1. Số lượng service lớn

- Kiến trúc microservices có rất nhiều service độc lập cần giám sát.
- **Thách thức:** theo dõi request và tương tác qua vô số service trở nên phức tạp.

#### 2. Môi trường động

- Các service được triển khai, cập nhật hoặc mở rộng thường xuyên.
- **Thách thức:** thay đổi liên tục khiến khó duy trì observability và giám sát nhất quán.

#### 3. Phụ thuộc giữa các service

- Các service thường phụ thuộc vào nhau để hoàn thành request.
- **Thách thức:** lỗi hoặc vấn đề hiệu năng ở một service có thể ảnh hưởng nhiều service phụ thuộc.

#### 4. Trace không đầy đủ

- Dữ liệu trace có thể bị thiếu do vấn đề instrument hoặc mạng.
- **Thách thức:** span bị thiếu tạo khoảng trống trong việc theo dõi request và giảm độ chính xác của trace.

#### 5. Khối lượng log, metric và trace

- Microservices sinh ra lượng lớn dữ liệu observability.
- **Thách thức:** lưu trữ, xử lý và phân tích dữ liệu này hiệu quả có thể khó và tốn kém.

#### 6. Ảnh hưởng của instrument

- Các công cụ observability đòi hỏi instrument thêm bên trong service.
- **Thách thức:** instrument quá mức có thể gây thêm chi phí hiệu năng và ảnh hưởng hiệu quả hệ thống.

### Best practice cho distributed tracing trong microservices

Làm theo các best practice giúp distributed tracing cung cấp hiểu biết chính xác và hữu ích về hành vi hệ thống.

#### 1. Chuẩn hóa việc instrument

- Dùng cách tiếp cận tracing nhất quán cho mọi service.
- **Best practice:** áp dụng các framework chuẩn như OpenTelemetry để giữ tính nhất quán.

#### 2. Instrument tự động

- Giảm công sức thủ công khi thêm khả năng tracing.
- **Best practice:** dùng công cụ instrument tự động để có độ phủ trace rộng với thay đổi code tối thiểu.

#### 3. Đảm bảo lan truyền context

- Giữ tính liên tục của trace qua ranh giới các service.
- **Best practice:** truyền Trace ID và Span ID qua header của request hoặc metadata của thông điệp.

#### 4. Tích hợp middleware

- Tự động hóa việc xử lý trace context giữa các service.
- **Best practice:** dùng middleware hoặc interceptor để tự động chèn và trích thông tin tracing.

#### 5. Xác định rõ ranh giới span

- Tạo các span có ý nghĩa, biểu diễn các thao tác cụ thể.
- **Best practice:** dùng span cho từng lời gọi service, truy vấn cơ sở dữ liệu hay thao tác nghiệp vụ, thay vì các hoạt động quá rộng.

#### 6. Cấu hình tỷ lệ lấy mẫu

- Kiểm soát lượng dữ liệu trace được thu thập.
- **Best practice:** điều chỉnh tỷ lệ lấy mẫu theo lưu lượng và yêu cầu giám sát để cân bằng giữa khả năng quan sát và hiệu năng.

#### 7. Dùng công cụ trực quan hóa

- Trực quan hóa trace để đơn giản hóa việc phân tích và xử lý sự cố.
- **Best practice:** dùng các công cụ như Jaeger, Zipkin hoặc OpenTelemetry UI để xem dòng thời gian trace, phụ thuộc và đường găng.

### Ví dụ thực tế

Các ví dụ sau cho thấy cách các tổ chức lớn dùng distributed tracing để giám sát request, xác định điểm nghẽn và cải thiện độ tin cậy hệ thống trong môi trường microservices phức tạp.

#### 1. Uber

Kiến trúc microservices của Uber xử lý hàng triệu request liên quan tới quản lý chuyến đi, thanh toán và bản đồ.

- Dùng Jaeger cho distributed tracing để theo dõi luồng request, phân tích phụ thuộc giữa các service và xác định điểm nghẽn hiệu năng.
- Cải thiện việc gỡ lỗi thời gian thực, xử lý sự cố, hiệu năng hệ thống và độ tin cậy chung giữa các service.

#### 2. Netflix

Netflix dựa vào một kiến trúc microservices lớn để vận hành nền tảng streaming toàn cầu.

- Dùng Zipkin cho distributed tracing và Atlas cho metric và giám sát.
- Giúp trực quan hóa đường đi của request, đo độ trễ service, cải thiện gỡ lỗi và tối ưu hiệu năng streaming.

#### 3. Google Cloud

Google Cloud vận hành một hạ tầng phân tán cao, đòi hỏi năng lực observability và giám sát mạnh.

- Dùng OpenTelemetry làm chuẩn thống nhất để thu thập, xử lý và xuất dữ liệu trace.
- Tích hợp tracing với các công cụ observability khác để cải thiện giám sát, xử lý sự cố và độ tin cậy hệ thống.
