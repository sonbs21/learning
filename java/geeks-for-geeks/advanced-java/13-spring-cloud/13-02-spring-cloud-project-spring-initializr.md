# Cách tạo project Spring Cloud mới bằng Spring Initializr

> Nguồn: https://www.geeksforgeeks.org/java/how-to-generate-a-new-spring-cloud-project-in-spring-initializr/

Spring Initializr là một công cụ web giúp nhanh chóng tạo ra một project Spring Boot dùng được ngay, với cấu trúc và các dependency cần thiết. Nó đơn giản hóa việc thiết lập project để lập trình viên tập trung vào phát triển thay vì cấu hình.

- Cung cấp cấu trúc project Spring Boot đã cấu hình sẵn với các dependency đã chọn
- Giảm việc thiết lập thủ công nhờ tự động sinh cấu hình Maven/Gradle
- Được tích hợp với các IDE như IntelliJ IDEA, Eclipse và Spring Tool Suite để tạo project nhanh hơn

### Các cấu hình chính do Spring Initializr quản lý

Spring Initializr đơn giản hóa việc thiết lập project bằng cách tự động xử lý một số cấu hình:

- **Build tool:** chọn Maven hoặc Gradle.
- **Phiên bản Spring Boot:** đảm bảo mọi dependency tương thích với phiên bản đã chọn.
- **Dependencies:** thêm các module Spring và thư viện bên thứ ba cần thiết.
- **Ngôn ngữ:** chọn Java, Kotlin hoặc Groovy.
- **Phiên bản Java:** chọn phiên bản Java đích (ví dụ 8, 11, 17, 21 tùy mức hỗ trợ).
- **Metadata của project:** định nghĩa tên project, group ID, artifact ID, mô tả, kiểu đóng gói (JAR hoặc WAR) và package gốc.
- **Kiểu đóng gói:** quyết định project được đóng gói thành JAR hay WAR (thường là một phần của metadata, nhưng đáng nêu riêng).

### Các bước tạo một project Spring Cloud mới

Làm theo các bước sau để tạo một project Spring Cloud mới bằng Spring Initializr.

#### Bước 1: Mở Spring Initializr

Tạo project bằng [Spring Initializr](https://start.spring.io/).

*Ghi chú của người dịch: link trong bài gốc trỏ ngược lại chính bài này; người dịch thay bằng địa chỉ của Spring Initializr.*

#### Bước 2: Chọn thiết lập project

Chọn kiểu project (Maven hoặc Gradle), ngôn ngữ (ưu tiên Java) và phiên bản Spring Boot.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111514/Spring-Cloud-1.png)

#### Bước 3: Thêm dependency

Bấm **Add Dependencies**. Trong ô tìm kiếm, gõ **Spring Cloud**. Một danh sách các module Spring Cloud sẽ hiện ra.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111509/Spring-Cloud-2.png)

#### Bước 4: Chọn các module cần dùng

Chọn các thành phần Spring Cloud bạn cần, chẳng hạn:

- Cloud LoadBalancer
- Eureka Server
- OpenFeign

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230407111506/Spring-Cloud-3.png)

#### Bước 5: Tạo project

Bấm **Generate**. Một file `.zip` chứa project sẽ được tải về.

*Ghi chú của người dịch: khi có ít nhất một dependency Spring Cloud, Initializr tự thêm khối `dependencyManagement` với BOM `spring-cloud-dependencies` và thuộc tính `spring-cloud.version` phù hợp với phiên bản Boot đã chọn (xem [Spring Cloud là gì](13-01-introduction-to-spring-cloud.md)).*

#### Bước 6: Import vào IDE

Giải nén file `.zip` và mở nó trong IDE bạn thích. Project sẽ có sẵn mọi cấu hình cần thiết để bắt đầu xây dựng các microservice dựa trên Spring Cloud.
