# Cân bằng tải trong Spring Boot microservices

> Nguồn: https://www.geeksforgeeks.org/advance-java/load-balancing-in-spring-boot-microservices/

Cân bằng tải là kỹ thuật dùng trong kiến trúc microservices để phân phối request đến qua nhiều instance service, đảm bảo sử dụng tài nguyên hiệu quả, tính sẵn sàng cao và khả năng chịu lỗi. Trong Spring Boot microservices, cân bằng tải giúp tránh quá tải service, cải thiện hiệu năng ứng dụng và cho phép mở rộng liền mạch trong môi trường phân tán.

- Phân phối request của client qua nhiều instance service để cải thiện hiệu năng và độ tin cậy.
- Tăng khả năng chịu lỗi bằng cách chuyển hướng lưu lượng sang các instance khỏe khi có lỗi.
- Hỗ trợ mở rộng động và service discovery trong kiến trúc microservices cloud-native.

*Ghi chú của người dịch: mục lục GfG đặt tên mục này là "Load Balancing and Fault Tolerance", nhưng bài chỉ nói về cân bằng tải; các cơ chế chịu lỗi như retry, timeout, circuit breaker (Resilience4j) không được trình bày.*

### Các loại cân bằng tải

Cân bằng tải trong Spring Boot microservices có thể chia thành các loại sau:

#### 1. Cân bằng tải phía client

Trong [cân bằng tải phía client](https://www.geeksforgeeks.org/java/spring-cloud-client-side-load-balancer/), chính ứng dụng client quyết định instance service nào xử lý request. Client lấy danh sách các instance đang có từ service registry và áp dụng thuật toán cân bằng tải ngay tại chỗ.

- Client giao tiếp trực tiếp với Service Registry.
- Giảm số bước mạng và cải thiện thời gian phản hồi.
- Cho phép kiểm soát chi tiết việc phân phối request.

**Một số giải pháp cân bằng tải phía client phổ biến**

**Spring Cloud Netflix Ribbon**

- Ribbon là thư viện cân bằng tải phía client, làm việc cùng Eureka Service Discovery.
- Nó cung cấp sẵn nhiều thuật toán cân bằng tải.

**Spring Cloud LoadBalancer**

- Spring Cloud LoadBalancer là thứ thay thế hiện đại cho Ribbon.
- Nó cung cấp cân bằng tải phía client gọn nhẹ và có thể thay thế từng phần (pluggable).

*Ghi chú của người dịch: Ribbon đã bị gỡ khỏi Spring Cloud từ 2020.0; với project mới chỉ dùng [Spring Cloud LoadBalancer](../13-spring-cloud/13-07-spring-cloud-loadbalancer.md).*

#### 2. Cân bằng tải phía server

Trong cân bằng tải phía server, request trước hết được gửi tới một thành phần trung gian như Load Balancer hoặc API Gateway; thành phần này chọn instance service phù hợp và chuyển tiếp request.

- Đơn giản hóa việc cài đặt phía client.
- Quản lý lưu lượng và định tuyến tập trung.
- Cải thiện khả năng mở rộng và chịu lỗi.

**Một số công nghệ cân bằng tải phía server phổ biến**

**Spring Cloud Gateway**

- Cung cấp định tuyến request và quản lý lưu lượng tập trung cho microservices.
- Tích hợp với Service Discovery và Spring Cloud LoadBalancer để tự động cân bằng tải.

**Netflix Zuul**

- Hỗ trợ định tuyến động, lọc và chuyển tiếp request trong microservices.
- Làm việc với Eureka và Ribbon để cung cấp service discovery và cân bằng tải phía server.

*Ghi chú của người dịch: Zuul 1 cũng đã bị gỡ khỏi Spring Cloud cùng Ribbon; thay bằng [Spring Cloud Gateway](../13-spring-cloud/13-09-spring-cloud-gateway.md). Để gateway cân bằng tải qua Eureka, dùng URI dạng `lb://ten-service` trong route.*

#### 3. Cân bằng tải bên ngoài

Cân bằng tải bên ngoài dùng các thành phần hạ tầng chuyên dụng để phân phối lưu lượng đến trước khi nó tới môi trường microservices. Các load balancer này hoạt động bên ngoài tầng ứng dụng.

- Xử lý hiệu quả khối lượng lớn lưu lượng từ bên ngoài.
- Cung cấp các tính năng như SSL termination và chống DDoS.
- Hỗ trợ tính sẵn sàng cao và triển khai nhiều region.

**Một số loại cân bằng tải bên ngoài phổ biến**

**Load balancer phần mềm (NGINX, HAProxy)**

- Phân phối lưu lượng đến qua nhiều instance service để cải thiện tính sẵn sàng và hiệu năng.
- Cung cấp các tính năng như reverse proxy, SSL termination và định tuyến lưu lượng.

**Load balancer trên cloud (AWS ELB, Azure Load Balancer, GCP Load Balancer)**

- Tự động phân phối lưu lượng qua các instance service chạy trên cloud.
- Hỗ trợ tự động mở rộng (auto-scaling), tính sẵn sàng cao và quản lý lưu lượng toàn cầu.

### Những điều cần cân nhắc khi cân bằng tải

#### Cân bằng tải phía client

- Kiểm soát tốt hơn việc chọn service.
- Giảm chi phí mạng vì quyết định được đưa ra ngay tại chỗ.
- Phù hợp cho giao tiếp nội bộ giữa các microservice.

#### Cân bằng tải phía server

- Đơn giản hóa việc cài đặt phía client.
- Hỗ trợ quản lý lưu lượng tập trung.
- Lý tưởng cho kiến trúc có API Gateway.

#### Cân bằng tải bên ngoài

- Xử lý hiệu quả lưu lượng từ internet.
- Cung cấp các tính năng nâng cao như SSL termination và chống DDoS.
- Phù hợp nhất cho các triển khai cloud-native.

### Ứng dụng của cân bằng tải trong Spring Boot microservices

- **Mở rộng động:** khi microservices tăng hoặc giảm số instance, load balancer tự động định tuyến lưu lượng tới các instance mới sẵn sàng.
- **Tối ưu hiệu năng:** nhờ phân phối request đồng đều, cân bằng tải tránh quá tải server và giảm thời gian phản hồi.
- **Quản lý lưu lượng:** load balancer có thể định tuyến request dựa trên đường dẫn URL, header, vị trí địa lý hoặc quy tắc nghiệp vụ.
- **Tích hợp service discovery:** cân bằng tải làm việc liền mạch với các nền tảng service discovery như Eureka, cho phép tự động phát hiện các service đang có.
- **Triển khai nhiều region:** load balancer có thể phân phối lưu lượng qua nhiều region và datacenter để giảm độ trễ và cải thiện tính sẵn sàng toàn cầu.

### Ưu điểm

- **Cải thiện hiệu năng:** tránh để từng server bị quá tải và giảm thời gian phản hồi.
- **Khả năng mở rộng:** hỗ trợ mở rộng theo chiều ngang bằng cách tự động phân phối request tới các instance mới thêm.
- **Khả năng chịu lỗi:** phát hiện các instance không khỏe và chuyển lưu lượng sang các service khỏe.
- **Sử dụng tài nguyên hiệu quả:** cân bằng khối lượng công việc đồng đều qua các tài nguyên sẵn có, tăng hiệu quả hệ thống.
- **Tính sẵn sàng cao:** phân phối lưu lượng qua nhiều instance service, đảm bảo service vẫn sẵn sàng dù một số instance bị lỗi.

### Hạn chế

- **Thêm hạ tầng:** cần thêm các thành phần như load balancer, gateway hoặc service registry.
- **Tăng độ phức tạp:** thêm chi phí cấu hình và quản lý trong môi trường phân tán.
- **Có thể thành điểm lỗi duy nhất:** một load balancer cấu hình sai hoặc không sẵn sàng có thể làm gián đoạn giao tiếp giữa các service.
- **Thêm độ trễ mạng:** việc chuyển tiếp request qua load balancer có thể gây độ trễ xử lý nhỏ.
