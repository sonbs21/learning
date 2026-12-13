# Spring Cloud LoadBalancer

> Nguồn: https://www.geeksforgeeks.org/java/spring-cloud-load-balancer/

Trong kiến trúc [microservices](https://www.geeksforgeeks.org/advance-java/java-microservices/), nhiều instance của cùng một service thường được triển khai để cải thiện khả năng mở rộng, tính sẵn sàng và khả năng chịu lỗi. Khi có nhiều instance của một service đang chạy, các request đến phải được phân phối hiệu quả giữa chúng. [Spring Cloud](13-01-introduction-to-spring-cloud.md) LoadBalancer cung cấp một giải pháp cân bằng tải phía client gọn nhẹ, hỗ trợ reactive, cho các microservice [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md).

- Phân phối request giữa nhiều instance service.
- Cải thiện khả năng mở rộng, tính sẵn sàng và khả năng chịu lỗi.
- Thay thế Netflix Ribbon trong các ứng dụng Spring Cloud hiện đại.

### Spring Cloud LoadBalancer

Spring Cloud LoadBalancer là thư viện cân bằng tải phía client do Spring Cloud cung cấp. Nó tự động phân phối request qua nhiều instance service được tìm thấy từ các service registry như Eureka, Consul hoặc Kubernetes.

- Hỗ trợ cân bằng tải phía client.
- Tích hợp với các nền tảng service discovery.
- Cung cấp các thuật toán cân bằng tải có thể thay thế (pluggable).
- Hỗ trợ cả ứng dụng reactive lẫn blocking.

**LƯU Ý:** nó được giới thiệu để thay thế Netflix Ribbon, thư viện hiện đang ở chế độ bảo trì.

*Ghi chú của người dịch: chính xác hơn, Ribbon đã bị gỡ hẳn khỏi Spring Cloud từ bản phát hành 2020.0, không chỉ "ở chế độ bảo trì".*

#### Vấn đề là gì?

Xét một ứng dụng microservices gồm hai service:

- Employee Service
- Address Service

Giả sử ta có một instance Employee Service chạy ở cổng 8080, và hai instance Address Service chạy ở cổng 8081 và 8082.

Không có load balancer, Employee Service luôn gửi request tới một instance Address Service duy nhất. Khi lưu lượng tăng, instance đó bị quá tải trong khi các instance khác lại không được dùng hết.

![Spring Cloud - Load Balancer](https://media.geeksforgeeks.org/wp-content/uploads/20230424232117/Load-Balacer-1.png)

Load balancer giải quyết vấn đề này bằng cách phân phối request giữa mọi instance service đang có.

![Load Balancer in Spring Cloud?](https://media.geeksforgeeks.org/wp-content/uploads/20230424231946/Load-Balacer-2.png)

### Cách hoạt động

- Client yêu cầu một service.
- Spring Cloud LoadBalancer lấy danh sách các instance service đang có.
- Một thuật toán cân bằng tải chọn ra một instance.
- Request được chuyển tới instance đã chọn.
- Response được trả về cho client.

*Ghi chú của người dịch: bài không có code. Cách dùng phổ biến nhất là gắn `@LoadBalanced` lên bean `RestTemplate` hoặc `WebClient.Builder`, rồi gọi bằng tên service thay vì host:port, ví dụ `http://address-service/address/1`; LoadBalancer sẽ thay tên này bằng địa chỉ một instance thật. OpenFeign (bài [13-08](13-08-openfeign.md)) cũng dùng LoadBalancer bên dưới.*

### Các loại Load Balancer

Cân bằng tải trong microservices có thể chia thành hai loại (xem chi tiết ở bài [Load balancer phía client và phía server](13-06-client-vs-server-side-load-balancer.md)):

#### 1. Cân bằng tải phía client

Trong cân bằng tải phía client, chính ứng dụng client quyết định instance service nào sẽ xử lý request. Client lấy danh sách instance đang có từ service registry và chọn một instance bằng thuật toán cân bằng tải.

- Quyết định do client đưa ra.
- Cho hiệu năng tốt hơn.
- Làm việc chặt chẽ với service discovery.

#### 2. Cân bằng tải phía server

Trong cân bằng tải phía server, một server hoặc gateway chuyên dụng nhận request và phân phối chúng giữa các instance service.

- Client giao tiếp với một endpoint duy nhất.
- Đơn giản hóa việc cài đặt phía client.
- Quản lý lưu lượng tập trung.

### Các thuật toán cân bằng tải

Spring Cloud LoadBalancer hỗ trợ nhiều thuật toán để phân phối lưu lượng.

- **Round Robin:** request được phân phối lần lượt giữa các instance service.
- **Random:** mỗi request chọn ngẫu nhiên một instance service.
- **Weighted (theo trọng số):** request được phân phối theo trọng số định trước của từng server.
- **Thuật toán tùy biến:** lập trình viên có thể cài đặt chiến lược cân bằng tải riêng.

*Ghi chú của người dịch: Round Robin là mặc định (`RoundRobinLoadBalancer`); Random có sẵn qua `RandomLoadBalancer`; trọng số được cấu hình qua `ServiceInstanceListSupplier` (`weighted`), không phải một lớp load balancer riêng.*

### Spring Cloud LoadBalancer và Netflix Ribbon

| Đặc điểm | Spring Cloud LoadBalancer | Netflix Ribbon |
|---|---|---|
| Trạng thái | Đang được duy trì tích cực | Đã deprecated |
| Hỗ trợ reactive | Có | Không |
| Tích hợp Spring Boot | Gốc (native) | Cũ (legacy) |
| Cấu hình | Đơn giản | Phức tạp |
| Hiệu năng | Gọn nhẹ | Nặng |
