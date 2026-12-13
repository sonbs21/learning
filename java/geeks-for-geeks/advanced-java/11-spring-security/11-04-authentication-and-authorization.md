# Xác thực và phân quyền trong Spring Boot 3.0 với Spring Security

> Nguồn: https://www.geeksforgeeks.org/advance-java/authentication-and-authorization-in-spring-boot-3-0-with-spring-security/

Xác thực (authentication) và phân quyền (authorization) là hai trụ cột của bảo mật trong các ứng dụng Spring Boot 3.0 dùng Spring Security. Chúng đảm bảo người dùng được xác minh đúng và chỉ được cấp quyền truy cập vào những tài nguyên được phép, giữ cho ứng dụng toàn vẹn và dữ liệu được bảo vệ.

- Xác thực kiểm tra danh tính người dùng bằng thông tin đăng nhập như username và password.
- Phân quyền xác định mức truy cập dựa trên role hoặc permission.
- Spring Security tích hợp liền mạch các cơ chế này với Spring Boot để bảo vệ chắc chắn.

### Xác thực (Authentication)

[Xác thực](https://www.geeksforgeeks.org/java/authentication-in-spring-security/) là quá trình xác minh danh tính của người dùng khi họ đăng nhập bằng thông tin như username và password. Trong Spring Security, thông tin được cung cấp sẽ được kiểm tra với một nguồn dữ liệu đã cấu hình.

- Xác minh người dùng đúng là người mà họ khai báo.
- Các phương pháp phổ biến gồm username/password, xác thực dựa trên token và OAuth2.
- Sau khi xác thực thành công, thông tin người dùng được lưu trong `SecurityContext` để phục vụ phân quyền về sau.

### Phân quyền (Authorization)

Phân quyền là quá trình xác định một người dùng đã xác thực được phép thực hiện hành động nào hoặc truy cập tài nguyên nào. Trong Spring Security, quyền truy cập được kiểm soát dựa trên các role hoặc permission gán cho người dùng.

- Xác định quyền của người dùng sau khi xác thực thành công.
- Dựa trên role (ví dụ `ROLE_ADMIN`, `ROLE_USER`) hoặc authority.
- Có thể cấu hình ở mức phương thức (ví dụ `@PreAuthorize`) hoặc mức URL.

### Triển khai project từng bước

Làm theo các bước dưới đây để tạo và bảo mật một ứng dụng Spring Boot bằng Spring Security.

#### Bước 1: Tạo một project Spring Boot mới

Truy cập [Spring Initializr](https://start.spring.io/) và tạo project mới với các tùy chọn sau:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Dependency:

- Spring Web
- Spring Security

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.6</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>

    <groupId>com.example</groupId>
    <artifactId>demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>demo</name>
    <description>Demo project for Spring Boot</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starter Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Boot Starter Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <!-- Spring Boot Starter Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <!-- Spring Security Test for Testing Security Configurations -->
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Spring Boot Maven Plugin -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

#### Bước 2: Tạo controller

Tạo một REST controller để định nghĩa các endpoint công khai và các endpoint được bảo mật bằng kiểm soát truy cập dựa trên role.

```java
@RestController
@RequestMapping("/auth")
public class UserController {

    @GetMapping("/welcome") public String welcome()
    {
        return "Welcome, this endpoint is not secure";
    }

    @GetMapping("/user/userProfile")
    @PreAuthorize("hasRole('USER')")
    public String userProfile()
    {
        return "Welcome to User Profile";
    }

    @GetMapping("/admin/adminProfile")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminProfile()
    {
        return "Welcome to Admin Profile";
    }
}
```

#### Bước 3: Cấu hình bảo mật

Cấu hình xác thực, phân quyền và role của người dùng bằng Spring Security.

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService
    userDetailsService(PasswordEncoder encoder)
    {

        UserDetails admin
            = User.withUsername("Amiya")
                  .password(encoder.encode("123"))
                  .roles("ADMIN", "USER")
                  .build();

        UserDetails user
            = User.withUsername("Ejaz")
                  .password(encoder.encode("123"))
                  .roles("USER")
                  .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public SecurityFilterChain
    securityFilterChain(HttpSecurity http) throws Exception
    {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(
                auth
                -> auth.requestMatchers("/auth/welcome")
                       .permitAll()
                       .requestMatchers("/auth/user/**")
                       .hasRole("USER")
                       .requestMatchers("/auth/admin/**")
                       .hasRole("ADMIN")
                       .anyRequest()
                       .authenticated())
            .formLogin(form
                       -> form.defaultSuccessUrl(
                           "/auth/welcome", true))
            .httpBasic();

        return http.build();
    }
}
```

*Ghi chú của người dịch: ở đây role được kiểm tra hai lần, cả ở mức URL (`requestMatchers(...).hasRole(...)`) lẫn mức phương thức (`@PreAuthorize`, bật nhờ `@EnableMethodSecurity`); chỉ cần một trong hai là đủ để chặn. `.httpBasic()` không tham số chỉ chạy được trên Spring Security 6.x (xem ghi chú ở bài [Kiến trúc Spring Security](11-02-spring-security-architecture.md)).*

#### Bước 4: Chạy và kiểm tra ứng dụng

Chạy ứng dụng và kiểm tra các endpoint bằng trình duyệt hoặc Postman.

**Test 1: Endpoint công khai**

Mở trình duyệt và thử URL sau:

```
http://localhost:8080/auth/welcome
```

Bạn có thể truy cập endpoint này mà không cần xác thực vì nó không được bảo mật.

![Authentication-and-Authorization-in-Spring-Boot-30-with-Spring-Security-1](https://media.geeksforgeeks.org/wp-content/uploads/20230721154755/Authentication-and-Authorization-in-Spring-Boot-30-with-Spring-Security-1.PNG)

**Test 2: Hồ sơ người dùng (cần xác thực)**

Bây giờ, truy cập URL sau:

```
http://localhost:8080/auth/user/userProfile
```

**Nếu chưa đăng nhập:** bạn sẽ được chuyển hướng tới URL dưới đây:

```
http://localhost:8080/login
```

**Kết quả:**

![Login Page](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20230721155847/Authentication-and-Authorization-in-Spring-Boot-3.0-with-Spring-Security-2.png)

Sau khi nhập đúng username và password, bạn có thể truy cập endpoint của mình. Hãy nhập username và password sau:

- Username: `Ejaz`
- Password: `123`

Bạn sẽ thấy màn hình kết quả như sau:

![Output After Login](https://media.geeksforgeeks.org/wp-content/uploads/20230721160102/Authentication-and-Authorization-in-Spring-Boot-30-with-Spring-Security-3.PNG)

Sau khi đăng nhập bằng thông tin đúng, bạn sẽ truy cập được endpoint này nếu role của bạn có `USER`.

*Ghi chú của người dịch: vì cấu hình dùng `defaultSuccessUrl("/auth/welcome", true)` (tham số `true` = luôn dùng URL này), sau khi đăng nhập bạn sẽ được đưa về `/auth/welcome` chứ không quay lại `/auth/user/userProfile`. Mở lại URL hồ sơ (phiên đăng nhập vẫn còn) để thấy "Welcome to User Profile". Muốn quay về trang đã yêu cầu ban đầu thì bỏ tham số `true`. Với tài khoản `Ejaz` (chỉ có role `USER`), `/auth/admin/adminProfile` sẽ trả 403; tài khoản `Amiya` truy cập được cả hai.*
