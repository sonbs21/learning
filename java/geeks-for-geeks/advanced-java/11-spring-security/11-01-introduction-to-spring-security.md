# Giới thiệu Spring Security và các tính năng

> Nguồn: https://www.geeksforgeeks.org/advance-java/introduction-to-spring-security-and-its-features/

Framework Spring Security được dùng để bảo mật các ứng dụng [Java](https://www.geeksforgeeks.org/java/java/) bằng cách xử lý xác thực (authentication) và phân quyền (authorization). Nó tích hợp mượt mà với [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md), giúp áp dụng cấu hình bảo mật dễ dàng với rất ít thiết lập. Nó cũng bảo vệ ứng dụng trước các mối đe dọa bảo mật phổ biến.

- Xác minh danh tính người dùng và kiểm soát quyền truy cập dựa trên vai trò (role) và quyền (permission).
- Có sẵn cơ chế bảo vệ trước các kiểu tấn công như CSRF, session fixation và clickjacking.
- Hỗ trợ cả cấu hình dựa trên annotation và cấu hình bằng Java để tùy biến các quy tắc bảo mật.

### Ứng dụng của Spring Security

Spring Security được dùng rộng rãi trong các ứng dụng web để bảo mật việc xác thực người dùng, quản lý phân quyền và bảo vệ các tài nguyên nhạy cảm khỏi truy cập trái phép và tấn công mạng.

![applications_of_spring_security.webp](https://media.geeksforgeeks.org/wp-content/uploads/20250909142439595784/applications_of_spring_security.webp)

Spring Security cung cấp nhiều tính năng bảo mật, bao gồm:

#### Xác thực và phân quyền

- **Xác thực (Authentication):** xác minh danh tính của người dùng (ví dụ đăng nhập bằng username và password).
- **Phân quyền (Authorization):** xác định người dùng có được phép thực hiện một hành động cụ thể hay không (ví dụ truy cập một trang hoặc một API).

#### Bảo vệ toàn diện trước các lỗ hổng phổ biến

Spring Security bảo vệ sẵn (out-of-the-box) trước nhiều mối đe dọa bảo mật quen thuộc, bao gồm:

- CSRF (Cross-Site Request Forgery – giả mạo request liên trang)
- Tấn công session fixation
- Clickjacking
- Cross-Site Scripting (XSS) (thông qua content security policy)

#### Tích hợp liền mạch với Spring Framework

Spring Security được tích hợp chặt chẽ với Spring Boot và Spring MVC, nghĩa là bạn có thể bật các tính năng bảo mật với rất ít cấu hình. Ví dụ, chỉ cần thêm `spring-boot-starter-security` vào project là cơ chế xác thực cơ bản sẽ tự động được áp dụng.

#### Quản lý mật khẩu

- Hỗ trợ các cơ chế mã hóa mật khẩu hiện đại như bcrypt.
- Có sẵn các tiện ích để băm (hash) và kiểm tra mật khẩu.

#### Bảo mật ở mức phương thức

Ta có thể bảo mật từng phương thức cụ thể trong ứng dụng bằng các annotation như:

- `@PreAuthorize`
- `@PostAuthorize`
- `@Secured`

Ví dụ:

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long id) {
    // only admins can delete users
}
```

#### Hỗ trợ các chuẩn bảo mật hiện đại

- JWT (JSON Web Token) cho xác thực stateless (không lưu trạng thái phiên).
- OAuth2 và OpenID Connect cho đăng nhập một lần (SSO).
- LDAP cho xác thực trong doanh nghiệp.

### Các bước cài đặt Basic Authentication trong Spring Boot

Làm theo các bước sau để xây dựng Basic Authentication trong một ứng dụng Spring Boot.

#### Bước 1. Tạo một project Spring Boot mới

Dùng [Spring Initializr](https://start.spring.io/) hoặc tạo thủ công.

Thông tin project gợi ý:

- Project: Maven Project
- Group: com.example
- Artifact: demo
- Java: 17 (hoặc phiên bản LTS bạn thích)
- Thêm dependency: Spring Web và Spring Security
- Nhấn **Generate**: tải về file `demo.zip`.

Giải nén file zip vào một thư mục và import project vào IDE.

![Structure](https://media.geeksforgeeks.org/wp-content/uploads/20250910162000907834/Structure.png)

*Cấu trúc project*

`pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" 
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
    http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.4</version>
        <relativePath/>
    </parent>
    <groupId>com.example</groupId>
    <artifactId>demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>spring-security-basic-auth-demo</name>
    <description>Spring Boot Basic Auth Demo</description>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

#### Bước 2. Thêm một REST controller đơn giản

Tạo một lớp Java tại `src/main/java/com/example/demo/HelloController.java` với nội dung:

`HelloController.java`:

```java
package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Welcome! You are successfully authenticated."
    }
}
```

*Ghi chú của người dịch: dòng `return` thiếu dấu `;` ở cuối nên lớp này không biên dịch được. Cần sửa thành `return "Welcome! You are successfully authenticated.";`.*

#### Bước 3. Cấu hình thông tin đăng nhập (khuyến nghị)

Đặt các thuộc tính trong `src/main/resources/application.properties`:

`application.properties`:

```properties
spring.security.user.name=admin
spring.security.user.password=admin123
```

*Ghi chú của người dịch: nếu bỏ qua bước này, Spring Boot tạo sẵn người dùng `user` với mật khẩu ngẫu nhiên in ra console lúc khởi động ("Using generated security password: …").*

#### Bước 4. Chạy ứng dụng

Mở lớp main và chạy ứng dụng:

`DemoApplication.java`:

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
  public static void main(String[] args) {
    SpringApplication.run(DemoApplication.class, args);
  }
}
```

#### Bước 5. Kiểm tra endpoint đã được bảo mật

Mở trình duyệt và truy cập:

```
http://localhost:8080/login
```

Ta thấy trang đăng nhập hiện ra, yêu cầu username và password.

**Kết quả:**

![Structure](https://media.geeksforgeeks.org/wp-content/uploads/20250910170305853708/Structure.jpg)

Điền thông tin:

- Username -> `admin`
- Password -> `admin123`

Nhấn **Sign in**, bạn sẽ thấy thông báo.

![Structure](https://media.geeksforgeeks.org/wp-content/uploads/20250910170845704880/Structure.jpg)

*Ghi chú của người dịch: sau khi đăng nhập từ `/login` (không có trang nào được yêu cầu trước đó), Spring Security chuyển hướng về `/`, nơi không có controller nào. Muốn thấy thông báo, hãy mở thẳng `http://localhost:8080/hello`: trình duyệt bị chuyển tới trang đăng nhập, rồi quay lại `/hello` sau khi đăng nhập thành công.*

#### Ưu điểm của Spring Security

Một số lợi ích chính khi dùng Spring Security:

- Bảo vệ trước các mối đe dọa như CSRF, session fixation và clickjacking.
- Tích hợp với Spring MVC và Spring Boot.
- Hỗ trợ cấu hình bằng Java.
- Làm việc với Servlet API chuẩn.
- Ngăn chặn tấn công brute-force.
- Cộng đồng mã nguồn mở năng động, đảm bảo liên tục được cải tiến.

*Ghi chú của người dịch: Spring Security không có sẵn cơ chế khóa tài khoản hay giới hạn số lần đăng nhập sai; chống brute-force chủ yếu nhờ việc băm mật khẩu chậm (bcrypt). Muốn khóa tài khoản sau N lần sai, bạn phải tự cài đặt (ví dụ lắng nghe `AuthenticationFailureBadCredentialsEvent`) hoặc dùng rate limiting ở tầng ngoài.*
