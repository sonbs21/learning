# Spring Boot – File application.yml / application.yaml

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-application-yml-application-yaml-file/
>
> (Mục "Spring Boot Configuration (Properties & YAML)" trong mục lục Advanced Java trỏ về bài này.)

Trong các ứng dụng [Spring Boot](08-01-introduction-to-spring-boot.md), cấu hình được dùng để điều khiển hành vi của ứng dụng mà không cần sửa mã nguồn. Bên cạnh `application.properties`, Spring Boot còn hỗ trợ `application.yml` hoặc `application.yaml` để khai báo các thiết lập cấu hình.

- File cấu hình YAML cho phép lập trình viên tổ chức thiết lập theo dạng phân cấp và dễ đọc.
- Chúng thường được dùng để cấu hình các thuộc tính như thiết lập server, kết nối cơ sở dữ liệu, mức log và cấu hình microservice.

### Tại sao dùng application.yml?

- Cung cấp định dạng cấu hình có cấu trúc và phân cấp.
- Dễ đọc hơn với các cấu hình phức tạp.
- Giảm lặp lại so với `application.properties`.
- Được dùng rộng rãi trong các ứng dụng Spring Boot dạng microservice và trên cloud.

> *Ghi chú của người dịch: trong bài gốc, toàn bộ nội dung cấu hình của các ví dụ dưới đây chỉ có ở dạng ảnh chụp, không có code dạng văn bản; bản dịch giữ nguyên các ảnh đó.*

## Các ví dụ cấu hình thường gặp

### 1. Cấu hình server

Ta có thể đổi cổng server mặc định của Spring Boot bằng thuộc tính `server.port`.

- Đổi cổng mà ứng dụng chạy.
- Cổng mặc định của Spring Boot là 8080.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260307115844173922/ou.png)
*Cấu hình server*

### 2. Đặt tên ứng dụng

Ta có thể đặt tên tùy chỉnh cho ứng dụng Spring Boot bằng thuộc tính `spring.application.name`.

- Gán một tên duy nhất cho ứng dụng.
- Hữu ích trong [kiến trúc microservice](https://www.geeksforgeeks.org/system-design/microservices/).

![out](https://media.geeksforgeeks.org/wp-content/uploads/20260617182142054872/out.png)

### 3. Cấu hình cơ sở dữ liệu

Các thuộc tính kết nối cơ sở dữ liệu được khai báo trong phần `spring.datasource`.

- Lưu URL, username và password của cơ sở dữ liệu.
- Hỗ trợ nhiều loại cơ sở dữ liệu.

**Với cơ sở dữ liệu MySQL**

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260307120247002410/ou.png)
*Cấu hình cơ sở dữ liệu*

#### Với cơ sở dữ liệu H2

H2 Database là cơ sở dữ liệu trong bộ nhớ (in-memory), thường dùng khi phát triển và kiểm thử.

- Chủ yếu dùng cho phát triển và kiểm thử.
- Không cần cài đặt cơ sở dữ liệu riêng.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260307120752615973/ou.png)
*Cơ sở dữ liệu H2*

#### Với cơ sở dữ liệu MongoDB

Để kết nối MongoDB, ta khai báo các thuộc tính trong `spring.data.mongodb`.

- Cấu hình đặt trong `spring.data.mongodb`.
- Thường dùng trong các microservice hiện đại.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260307121054978477/ou.png)
*MongoDB*

### 4. Kết nối với Eureka Server

Netflix Eureka đóng vai trò service registry (sổ đăng ký dịch vụ), nơi các microservice tự đăng ký. Nó cho phép khám phá dịch vụ (service discovery).

- Cho phép các service giao tiếp với nhau một cách động.
- Thường dùng trong các microservice Spring Cloud.

![ou](https://media.geeksforgeeks.org/wp-content/uploads/20260307121251461258/ou.png)
*Eureka Server*

### Ưu điểm của application.yml

- Dễ đọc và có tổ chức hơn.
- Hỗ trợ cấu hình lồng nhau.
- Giảm việc lặp lại tên thuộc tính.
- Dễ bảo trì hơn với project lớn.
- Rất phù hợp với kiến trúc microservice.
- Đơn giản hóa việc quản lý cấu hình phức tạp.

## application.yml và application.properties

| Đặc điểm | application.properties | application.yml |
| --- | --- | --- |
| Định dạng | Cặp key-value | Phân cấp |
| Khả năng đọc | Khó đọc hơn với cấu hình lớn | Dễ đọc hơn |
| Cấu trúc | Cấu trúc phẳng | Cấu trúc lồng nhau |
| Bảo trì | Khó với file lớn | Dễ bảo trì hơn |
| Cách dùng | Cấu hình đơn giản | Cấu hình phức tạp |
| Lặp lại | Lặp lại nhiều hơn | Ít lặp lại hơn |
