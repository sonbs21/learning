# Service Discovery và Service Registry trong microservices

> Nguồn: https://www.geeksforgeeks.org/java/service-discovery-and-service-registry-in-microservices/

Kiến trúc microservices chia một ứng dụng lớn thành các service nhỏ hơn, độc lập, giao tiếp với nhau. Khi số lượng service tăng lên, việc quản lý giao tiếp giữa chúng trở nên phức tạp. Service Discovery và Service Registry giải quyết vấn đề này bằng cách tìm vị trí các service một cách động.

- Giúp các service tìm thấy và giao tiếp với nhau
- Loại bỏ nhu cầu quản lý thủ công địa chỉ IP và cổng
- Thiết yếu cho các hệ thống phân tán, có khả năng mở rộng

**Ví dụ:** trong một ứng dụng thương mại điện tử, nhiều service như Order Service, Payment Service và Product Service phối hợp với nhau. Service discovery giúp chúng giao tiếp một cách động mà không cần biết vị trí chính xác của nhau.

### Vấn đề trong giao tiếp giữa các microservice

Trong microservices, nhiều service chạy trên các server và cổng khác nhau. Để giao tiếp, mỗi service phải biết vị trí chính xác của service kia.

- Cần địa chỉ IP và cổng của service đích
- Quản lý thủ công trở nên phức tạp
- Khó mở rộng khi số service tăng lên

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194432/3-(1).webp)

### Nhu cầu về service discovery

Khác với hệ thống nguyên khối, microservices có tính động và phân tán. Các service có thể được tăng hoặc giảm số instance thường xuyên, khiến cấu hình tĩnh không còn hiệu quả.

- Các service thay đổi thường xuyên (tính động)
- Viết cứng vị trí service là không khả thi
- Cần cơ chế tự động theo dõi service

### Service Discovery là gì?

Service Discovery là cơ chế cho phép các service tự động tìm thấy nhau mà không cần cấu hình thủ công. Nó loại bỏ nhu cầu phải nhớ vị trí của các service.

- Tự động tìm vị trí service
- Tránh viết cứng URL
- Cải thiện tính linh hoạt và khả năng mở rộng

![Service Registry in Microservices](https://media.geeksforgeeks.org/wp-content/uploads/20230514132146/1.webp)

### Service Registry là gì?

Service Registry là một cơ sở dữ liệu tập trung lưu mọi thông tin chi tiết của service như địa chỉ IP, cổng và các instance. Mọi service đều tự đăng ký vào đây.

- Lưu thông tin vị trí của service
- Theo dõi mọi instance đang hoạt động
- Phải có tính sẵn sàng cao và luôn được cập nhật

![Load Balancer](https://media.geeksforgeeks.org/wp-content/uploads/20230514132147/3.webp)

#### Luồng hoạt động

Service Discovery hoạt động qua việc đăng ký và tra cứu. Các service tự đăng ký, và các service khác truy vấn registry để tìm chúng.

- Các service đăng ký khi khởi động
- Registry lưu thông tin chi tiết của service
- Client truy vấn registry để giao tiếp

![](https://media.geeksforgeeks.org/wp-content/uploads/20230514132146/2.webp)

#### Vai trò của load balancer

Khi một service có nhiều instance, load balancer phân phối request giữa chúng. Điều này đảm bảo hiệu năng và độ tin cậy tốt hơn.

- Phân phối lưu lượng qua các instance
- Ngăn quá tải server
- Phối hợp với service discovery

#### Các loại service discovery

#### 1. Service discovery phía client

Client trực tiếp truy vấn service registry và quyết định gọi instance service nào.

- Client đảm nhận việc chọn service
- Client có nhiều quyền kiểm soát hơn

**Ví dụ:** Netflix Eureka, Consul

#### 2. Service discovery phía server

Client gửi request tới một load balancer; load balancer truy vấn registry và chuyển tiếp request.

- Load balancer đảm nhận việc định tuyến
- Đơn giản hơn cho client

**Ví dụ:** NGINX, AWS ELB

*Ghi chú của người dịch: cài đặt thực tế của service discovery phía client bằng Spring Cloud có ở các bài [Eureka Server](../13-spring-cloud/13-03-eureka-server.md), [Service Discovery](../13-spring-cloud/13-04-service-discovery.md) và [đăng ký client](../13-spring-cloud/13-05-change-default-port-of-eureka-server.md).*

### Ưu điểm

Service discovery đơn giản hóa việc giao tiếp và cải thiện khả năng mở rộng của hệ thống. Nó là thành phần then chốt trong các hệ thống phân tán hiện đại.

- Không cần quản lý IP thủ công
- Hỗ trợ mở rộng động
- Tăng tính linh hoạt

### Nhược điểm

Bên cạnh lợi ích, service discovery đòi hỏi thêm độ phức tạp và hạ tầng.

- Cần thiết lập thêm
- Phụ thuộc vào tính sẵn sàng của registry
- Độ phức tạp hệ thống tăng nhẹ
