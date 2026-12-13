# Giao tiếp giữa các service trong microservices

> Nguồn: https://www.geeksforgeeks.org/system-design/inter-service-communication-in-microservices/

Kiến trúc microservices chia một ứng dụng lớn thành các service nhỏ, độc lập, cùng phối hợp hoạt động. Các service này phải giao tiếp với nhau để trao đổi dữ liệu và thực hiện các thao tác nghiệp vụ. Giao tiếp giữa các service (inter-service communication) là xương sống của microservices, giúp các service vẫn gắn kết lỏng mà vẫn hoạt động đầy đủ như một phần của hệ thống lớn hơn.

![rest_template](https://media.geeksforgeeks.org/wp-content/uploads/20250917114624494360/rest_template.webp)

*Giao tiếp giữa các service*

Hình này minh họa việc giao tiếp giữa các service trong microservices.

- MS1: Student-Service giao tiếp với MS2: Books-Service.
- Các service cung cấp endpoint bằng `@GetMapping`, `@PostMapping`, `@PutMapping` và `@DeleteMapping`.
- Việc giao tiếp diễn ra theo ba cách: RestTemplate, FeignClient và WebClient.
- Mỗi client đóng vai trò bộ kết nối để thực hiện lời gọi HTTP giữa các microservice.

Cách giao tiếp được chọn ảnh hưởng tới:

- Hiệu năng
- Khả năng mở rộng
- Khả năng chịu lỗi
- Độ phức tạp của hệ thống

### Các kiểu giao tiếp giữa các service trong microservices

Giao tiếp giữa các service trong microservices có thể chia làm hai loại chính: đồng bộ (synchronous) và bất đồng bộ (asynchronous). Mỗi loại có phương pháp, giao thức và trường hợp sử dụng riêng:

#### 1. Giao tiếp đồng bộ

- Giao tiếp theo thời gian thực, kiểu request-response.
- Thường cài đặt bằng REST API (HTTP), gRPC hoặc GraphQL.
- **Ví dụ:** Student-Service gọi Books-Service qua REST để lấy danh sách sách hiện có.

#### 2. Giao tiếp bất đồng bộ

- Các service giao tiếp mà không chờ phản hồi ngay.
- Cài đặt bằng hàng đợi thông điệp (RabbitMQ, Kafka, ActiveMQ).
- **Ví dụ:** Student-Service phát một sự kiện "Student Registered" và Books-Service tiêu thụ nó sau đó.

#### 3. Giao tiếp kết hợp (hybrid)

- Kết hợp cả phương thức đồng bộ và bất đồng bộ.
- Dùng khi một số thao tác cần phản hồi thời gian thực, còn một số khác có thể hướng sự kiện.

**Ví dụ:**

- Student-Service gửi một request REST đồng bộ tới Books-Service để lấy danh sách sách hiện có.
- Đồng thời, Student-Service phát bất đồng bộ một sự kiện (Student Borrowed Book) để các service khác (như Notification-Service hay Analytics-Service) xử lý sau.

#### Các cách cài đặt trong Spring Boot

**1. RestTemplate (cũ, đồng bộ):** một HTTP client cũ, đồng bộ, blocking để gọi giữa các service.

```java
RestTemplate restTemplate = new RestTemplate();
String result = restTemplate.getForObject(
"http://books-service/books/1", String.class);
```

**Lưu ý:** RestTemplate đã chính thức bị deprecated từ Spring 5+. Hãy dùng WebClient cho ứng dụng mới.

*Ghi chú của người dịch:*

- *Nhận định trên không chính xác: RestTemplate **không** bị deprecated ở Spring 5 hay 6, chỉ ở chế độ bảo trì (không thêm tính năng mới). Từ Spring Framework 6.1 có `RestClient`, một client đồng bộ với API kiểu fluent, là lựa chọn thay thế tự nhiên cho ứng dụng không dùng reactive.*
- *`new RestTemplate()` không tự hiểu tên service `books-service` trong URL. Muốn gọi theo tên service (qua service discovery), phải khai báo `RestTemplate` là bean có `@LoadBalanced`. Điều tương tự áp dụng cho `WebClient` ở mục 3 (dùng `@LoadBalanced WebClient.Builder`).*

**2. Feign Client (khai báo, đồng bộ):** một REST client kiểu khai báo, có sẵn cân bằng tải và cú pháp gọn hơn.

```java
@EnableFeignClients
@SpringBootApplication
public class StudentServiceApplication { }

@FeignClient(name = "books-service")
public interface BookClient {
@GetMapping("/books/{id}")
Book getBook(@PathVariable("id") Long id);
}
```

*Ghi chú của người dịch: hai khai báo trên nằm ở hai file khác nhau; xem ví dụ đầy đủ ở bài [OpenFeign](../13-spring-cloud/13-08-openfeign.md).*

**3. WebClient (reactive, bất đồng bộ):** một HTTP client hiện đại, reactive, non-blocking cho giao tiếp bất đồng bộ.

```java
WebClient client = WebClient.create("http://books-service");
Book book = client.get()
.uri("/books/1")
.retrieve()
.bodyToMono(Book.class)
.block();
```

*Ghi chú của người dịch: lời gọi `.block()` ở cuối chờ kết quả, khiến đoạn code này thực chất là **đồng bộ**. Muốn bất đồng bộ thật sự, giữ nguyên `Mono<Book>` và xử lý tiếp bằng các toán tử reactive (`map`, `flatMap`, `subscribe`…), không gọi `block()`.*

### Các mẫu giao tiếp trong microservices

Các mẫu giao tiếp trong microservices định nghĩa cách các service tương tác với nhau để hoàn thành các nhiệm vụ cụ thể. Các mẫu này giúp quản lý độ phức tạp của hệ thống phân tán, đảm bảo các service giao tiếp hiệu quả và tin cậy. Dưới đây là một số mẫu giao tiếp phổ biến:

#### 1. Mẫu Request-Response

- Một service gửi request và chờ phản hồi (đồng bộ).
- **Trường hợp dùng:** cần phản hồi ngay, như lấy thông tin người dùng hoặc xử lý thanh toán.
- **Ví dụ:** REST, gRPC, SOAP.

#### 2. Mẫu Publish-Subscribe

- Các service phát sự kiện tới một broker; các bên đăng ký (subscriber) xử lý bất đồng bộ.
- **Trường hợp dùng:** thông báo một sự kiện cho nhiều service (ví dụ người dùng mới đăng ký).
- **Ví dụ:** Kafka, AWS SNS, Google Pub/Sub.

Để biết thêm về mẫu Publish-Subscribe -> [Publish-Subscribe Pattern](https://www.geeksforgeeks.org/system-design/what-is-pub-sub/)

#### 3. Mẫu Event Sourcing

- Trạng thái được suy ra bằng cách phát lại một chuỗi sự kiện đã lưu.
- **Trường hợp dùng:** lưu giữ toàn bộ lịch sử (ví dụ kiểm toán, giao dịch tài chính).
- **Ví dụ:** EventStoreDB, các luồng sự kiện Kafka.

Để biết thêm về mẫu Event Sourcing -> [Event Sourcing Pattern](https://www.geeksforgeeks.org/system-design/event-sourcing-pattern/)

#### 4. Mẫu CQRS (Command Query Responsibility Segregation)

- Tách thao tác ghi (command) và đọc (query).
- **Trường hợp dùng:** tối ưu đọc/ghi trong hệ thống phức tạp.
- **Ví dụ:** dùng cơ sở dữ liệu khác nhau cho đọc và ghi.

Để biết thêm về CQRS -> [CQRS (Command Query Responsibility Segregation) Pattern](https://www.geeksforgeeks.org/system-design/cqrs-command-query-responsibility-segregation/)

#### 5. Mẫu Circuit Breaker

- Ngừng gọi lặp lại tới các service đang lỗi và cho phép chúng phục hồi sau.
- **Trường hợp dùng:** ngăn lỗi lan dây chuyền và tăng khả năng phục hồi.
- **Ví dụ:** Hystrix, Resilience4j.

Để biết thêm về mẫu Circuit Breaker -> [Circuit Breaker Pattern](https://www.geeksforgeeks.org/system-design/what-is-circuit-breaker-pattern-in-microservices/)

*Ghi chú của người dịch: Hystrix đã ngừng phát triển; với Spring Cloud hiện nay dùng Resilience4j.*

#### 6. Mẫu Saga

- Chia các giao dịch dài thành các bước nhỏ hơn, có bước bù trừ (compensating), trải qua nhiều service.
- **Trường hợp dùng:** giao dịch phân tán (ví dụ xử lý đơn hàng).
- **Ví dụ:** Saga kiểu điều phối tập trung (orchestration) hoặc phối hợp phân tán (choreography).

Để biết thêm về mẫu Saga -> [Saga Pattern](https://www.geeksforgeeks.org/system-design/saga-design-pattern/)

#### 7. Mẫu API Gateway

- Điểm vào duy nhất cho client; xử lý định tuyến, bảo mật, ghi log và giới hạn tần suất.
- **Trường hợp dùng:** đơn giản hóa việc client tương tác với nhiều service.
- **Ví dụ:** Netflix Zuul, Amazon API Gateway, Kong.

Để biết thêm về mẫu API Gateway -> [API Gateway Pattern](https://www.geeksforgeeks.org/system-design/api-gateway-patterns-in-microservices/)

*Ghi chú của người dịch: Netflix Zuul đã bị gỡ khỏi Spring Cloud; trong hệ sinh thái Spring dùng [Spring Cloud Gateway](../13-spring-cloud/13-09-spring-cloud-gateway.md).*

#### 8. Mẫu Backend for Frontend (BFF)

- Các backend riêng cho từng loại client (mobile, web).
- **Trường hợp dùng:** API tùy biến theo từng loại client để hiệu quả hơn.
- **Ví dụ:** các microservice BFF tự xây dựng.

#### 9. Mẫu Strangler

- Thay thế dần hệ thống cũ bằng cách đưa các microservice mới vào chạy song song.
- **Trường hợp dùng:** hiện đại hóa an toàn mà không phải viết lại toàn bộ.
- **Ví dụ:** chuyển dần từng module như thanh toán hay người dùng.

Để biết thêm về mẫu Strangler -> [Strangler Pattern](https://www.geeksforgeeks.org/system-design/strangler-pattern-in-micro-services-system-design/)

#### 10. Mẫu Service Mesh

- Tầng hạ tầng quản lý giao tiếp giữa các service (cân bằng tải, xác thực, giám sát).
- **Trường hợp dùng:** bảo mật và khả năng quan sát (observability) cho microservice quy mô lớn.
- **Ví dụ:** Istio, Linkerd, Consul.

Để biết thêm về mẫu Service Mesh -> [Service Mesh Pattern](https://www.geeksforgeeks.org/system-design/service-mesh-in-microservices/)

### Bảo mật trong giao tiếp giữa các service

Trong microservices, bản chất phân tán làm tăng bề mặt tấn công, nên việc giao tiếp an toàn là thiết yếu để bảo vệ dữ liệu, đảm bảo tính bí mật và ngăn truy cập trái phép.

#### Các chiến lược chính

**1. Xác thực và phân quyền**

- **Xác thực:** xác minh danh tính service bằng mTLS (mutual TLS) hoặc token OAuth2/JWT.
- **Phân quyền:** áp dụng kiểm soát truy cập RBAC (theo vai trò) hoặc PBAC (theo chính sách).

**2. Mã hóa**

- **Khi truyền:** dùng TLS cho mọi giao tiếp giữa các service.
- **Khi lưu trữ:** mã hóa dữ liệu nhạy cảm đã lưu.

**3. Service mesh**

- Dùng các công cụ như Istio/Linkerd để bảo mật đồng nhất.
- Tự động áp dụng mTLS và các chính sách truy cập chi tiết.

**4. Bảo mật ở API Gateway**

- Tập trung bảo mật với giới hạn tần suất, danh sách IP được phép, kiểm tra dữ liệu đầu vào.
- Kiểm tra token JWT trước khi request tới các service.
- Bật ghi log và giám sát để kiểm toán và phát hiện mối đe dọa.

**5. Security header**

- Áp dụng CSP, HSTS, X-Content-Type-Options để an toàn cho web.
- Cấu hình CORS để ngăn CSRF và truy cập từ domain trái phép.

*Ghi chú của người dịch: CORS không phải cơ chế chống CSRF. CORS chỉ quyết định trình duyệt có cho script ở domain khác **đọc** response hay không; một request giả mạo (ví dụ form POST) vẫn có thể được gửi đi. Chống CSRF cần CSRF token, cookie `SameSite`, hoặc không dùng cookie để xác thực (xem bài [CSRF](../11-spring-security/11-10-csrf-protection.md) và [CORS](../11-spring-security/11-11-cors.md)).*

### Best practice cho giao tiếp giữa các service

Cài đặt giao tiếp giữa các service hiệu quả đòi hỏi một tập best practice để hệ thống luôn có khả năng mở rộng, tin cậy và dễ bảo trì. Dưới đây là một số best practice nên theo:

- **Đồng bộ hay bất đồng bộ:** dùng giao tiếp đồng bộ (ví dụ REST, gRPC) cho tương tác request-response thời gian thực, và giao tiếp bất đồng bộ (ví dụ hàng đợi thông điệp, luồng sự kiện) để tách rời các service và cải thiện khả năng mở rộng.
- **Chọn giao thức:** chọn giao thức phù hợp với yêu cầu của service. REST được dùng rộng rãi cho tương tác qua HTTP, còn gRPC cho độ trễ thấp hơn và hiệu năng tốt hơn trong các tình huống thông lượng cao.
- [**Mẫu Circuit Breaker**](https://www.geeksforgeeks.org/system-design/what-is-circuit-breaker-pattern-in-microservices/): dùng circuit breaker để ngăn lỗi lan dây chuyền bằng cách dừng việc cố gọi lặp lại một service đang lỗi. Điều này giúp bảo vệ hệ thống khỏi bị quá tải.
- **Tối thiểu hóa dữ liệu:** chỉ truyền dữ liệu cần thiết giữa các service để giảm kích thước payload và cải thiện hiệu năng.
- **Nén dữ liệu:** dùng kỹ thuật nén cho payload lớn để giảm lượng dữ liệu truyền qua mạng.
- [**Xác thực dựa trên token**](https://www.geeksforgeeks.org/ethical-hacking/how-does-the-token-based-authentication-work/): dùng token OAuth2 hoặc JWT để xác thực và phân quyền an toàn giữa các service.

### Các thách thức trong giao tiếp giữa các service

Do bản chất phân tán, microservices gặp một số thách thức về giao tiếp, ảnh hưởng tới hiệu năng, độ tin cậy và khả năng bảo trì:

- **Độ trễ và độ tin cậy của mạng:** các lời gọi mạng gây ra độ trễ và nguy cơ lỗi, khác với giao tiếp trong cùng tiến trình ở ứng dụng nguyên khối.
- **Tính nhất quán dữ liệu:** đảm bảo nhất quán giữa các service phân tán là khó, thường phải dựa vào nhất quán cuối cùng (eventual consistency).
- **Service discovery:** việc mở rộng động khiến việc tìm đúng instance service trở nên phức tạp nếu không có cơ chế discovery phù hợp.
- **Xử lý lỗi:** lỗi của từng service độc lập có thể lan dây chuyền; cần retry, timeout và circuit breaker.
- **Cân bằng tải và khả năng mở rộng:** phân phối lưu lượng đều giữa các instance service là khó nhưng rất quan trọng cho hiệu năng.
- **Bảo mật:** giao tiếp giữa các service qua nhiều môi trường cần các biện pháp mạnh (ví dụ TLS, xác thực) để ngăn tấn công.
- **Độ phức tạp của kiểm thử:** kiểm thử các luồng nhiều service, bất đồng bộ khó hơn kiểm thử ứng dụng nguyên khối. Kiểm thử tích hợp, kiểm thử hợp đồng (contract testing) và chaos testing giúp tăng độ tin cậy.
