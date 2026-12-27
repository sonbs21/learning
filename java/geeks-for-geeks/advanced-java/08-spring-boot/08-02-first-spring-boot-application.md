# Cách chạy ứng dụng Spring Boot đầu tiên trong Spring Tool Suite

> Nguồn: https://www.geeksforgeeks.org/springboot/how-to-run-your-first-spring-boot-application-in-spring-tool-suite/

Spring Tool Suite (STS) là một IDE chuyên dụng để xây dựng ứng dụng Spring và [Spring Boot](08-20-spring-boot-complete-tutorial.md) hiệu quả với thiết lập tối thiểu. Nó cung cấp các công cụ có sẵn giúp đơn giản hóa việc phát triển và tăng năng suất. Trong bài này, ta sẽ học cách chạy ứng dụng Spring Boot đầu tiên bằng STS. Nó miễn phí, mã nguồn mở và được VMware phát triển.

- Cung cấp môi trường được cấu hình sẵn cho phát triển Spring Boot
- Đơn giản hóa việc tạo project bằng Spring Initializr
- Có sẵn hỗ trợ server để chạy ứng dụng dễ dàng

### Điều kiện tiên quyết

- Đã cài [Java Development Kit](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/) (JDK 11 trở lên)
- Kiến thức cơ bản về Java và Maven
- Kết nối Internet (để tải dependency)

## Các bước chạy ứng dụng Spring Boot trên STS

Làm theo các bước sau để chạy một ứng dụng Spring Boot trên IDE Spring Tool Suite.

### Bước 1: Cài Spring Tool Suite (Spring Tools 4 for Eclipse)

Tải và cài phiên bản mới nhất của [Spring Tool Suite](https://www.geeksforgeeks.org/java/how-to-download-and-install-spring-tool-suite-spring-tools-4-for-eclipse-ide/) từ trang chính thức.

> **Lưu ý:** hãy đảm bảo việc cài đặt hoàn tất thành công trước khi đi tiếp.

### Bước 2: Tạo Spring Starter Project mới

Mở Spring Tool Suite (STS).

Vào:

```
File -> New -> Spring Starter Project
```

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235837/sts-0.png)

Thao tác này sẽ mở cửa sổ cấu hình Spring Starter Project.

### Bước 3: Điền thông tin project

Trong cửa sổ bật lên, nhập các thông tin cần thiết:

- **Service URL:** mặc định
- **Name:** tên project của bạn
- **Type:** Maven Project
- **Java Version:** 11 hoặc lớn hơn 11
- **Packaging:** tùy nhu cầu
- **Language:** tùy nhu cầu
- **Group:** tên gốc duy nhất của công ty hoặc nhóm tạo project
- **Artifact:** tên duy nhất của project
- **Version:** mặc định
- **Description:** tùy nhu cầu
- **Package:** tên package của bạn

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235835/sts-11.png)

Sau khi điền thông tin, nhấn Next.

### Bước 4: Chọn phiên bản Spring Boot và dependency

Chọn phiên bản Spring Boot cần dùng (chọn bản ổn định mới nhất). Chọn các dependency theo nhu cầu project, ví dụ:

- Spring Web
- Spring Data JPA
- MySQL Driver
- Spring Security
- Lombok

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235831/sts-2.png)

Sau khi chọn dependency, nhấn Next.

> *Ghi chú của người dịch: Spring Boot 3.x yêu cầu Java 17 trở lên; Java 11 chỉ dùng được với Spring Boot 2.x.*

### Bước 5: Hoàn tất việc tạo project

Nhấn nút Finish.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235830/sts-31.png)

Giờ chờ một lát trong khi STS tải mọi dependency cần thiết và thiết lập project.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235828/sts-41.png)

### Cấu trúc project

Sau khi thiết lập thành công, cấu trúc project sẽ trông như sau:

- `MainApplication.java` -> điểm vào (entry point) của ứng dụng Spring Boot
- `application.properties` -> dùng để cấu hình
- `pom.xml` -> chứa các Maven dependency

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211113235826/sts-51.png)

### Bước 6: Chạy ứng dụng Spring Boot

Để chạy ứng dụng này, chuột phải vào `DemoApplication.java` > Run As > Spring Boot App như trong hình dưới.

![Lightbox](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211115202541/sts-42.png)

Sau khi chạy ứng dụng thành công, bạn có thể thấy trên console Tomcat server khởi động ở cổng mặc định 8080 như trong hình dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211115202545/sts-32.png)

Chắc hẳn bạn đang thắc mắc: nếu ta không muốn chạy ở cổng mặc định, tức cổng 8080 mặc định của Tomcat server thì sao? Ta có thể đổi số cổng trong file `application.properties` bằng dòng code sau:

```properties
server.port=8989
```

Giờ chạy lại ứng dụng và bạn sẽ thấy Tomcat server khởi động ở cổng bạn đã chỉ định, như hình dưới.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211115204214/sts-52.png)

> **Lưu ý:** nếu gặp lỗi sau, bạn rất nên đổi số cổng.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20211115204600/sts-61.png)

> **Lưu ý:** bạn có thể xem màn hình kết quả ở URL: http://localhost:8080/. Lưu ý ở cuối hãy dùng đúng số cổng của bạn.

> *Ghi chú của người dịch: bài gốc dùng lẫn tên `MainApplication.java` và `DemoApplication.java` cho cùng một class chính — tên thực tế tùy theo tên project bạn đặt. Ngoài ra, project chưa có controller nào nên http://localhost:8080/ sẽ hiển thị trang "Whitelabel Error Page" (404); đó là bình thường.*
