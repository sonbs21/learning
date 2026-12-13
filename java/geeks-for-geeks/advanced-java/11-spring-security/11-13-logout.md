# Spring Security – Đăng xuất (Logout)

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-logout/

Logout trong Spring Security là cơ chế dùng để kết thúc phiên làm việc của người dùng một cách an toàn trong ứng dụng Spring. Nó xóa thông tin xác thực, hủy session và chuyển hướng người dùng về trang đăng nhập sau khi đăng xuất.

- Ngăn truy cập trái phép sau khi người dùng đã đăng xuất.
- Tự động xóa dữ liệu session và security context.
- Hỗ trợ tùy biến URL đăng xuất và trang hiển thị sau khi đăng xuất thành công.

#### Khi người dùng đăng xuất

- Thông tin xác thực bị xóa khỏi `SecurityContext` hiện tại, đảm bảo ứng dụng không còn nhận diện người dùng là đã xác thực.
- Session của người dùng bị hủy (invalidate).
- Tùy chọn: có thể xóa cookie và thực hiện các thao tác dọn dẹp khác.

### Cài đặt Logout trong Spring Security

Dưới đây là các bước cài đặt cơ chế đăng xuất trong Spring Security.

#### Bước 1: Tạo project Spring Boot

Tạo một project mới bằng [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/) với cấu hình sau:

**Thêm dependency:**

- Spring Web
- Spring Security
- Thymeleaf
- Lombok
- Spring DevTools

Sau khi tạo project, cấu trúc file sẽ giống như sau:

![Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240507152151/logoutfile.png)

#### Bước 2: Cấu hình thông tin đăng nhập

Mở file `application.properties` và thêm cấu hình username và password cho ứng dụng Spring Security:

```properties
spring.application.name=spring-security-logout

server.port=8080

spring.security.user.name=user
spring.security.user.password=user
```

#### Bước 3: Tạo lớp cấu hình bảo mật

Tạo lớp `SecurityConfig` để cấu hình Spring Security trong project.

- `.formLogin()` bật trang đăng nhập mặc định.
- `.logoutSuccessUrl()` chuyển hướng người dùng sau khi đăng xuất.
- `.invalidateHttpSession(true)` xóa session.

```java
package org.example.springsecuritylogout.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
```

*Ghi chú của người dịch: `invalidateHttpSession(true)` và `logoutSuccessUrl("/login?logout")` vốn đã là giá trị mặc định của Spring Security; ở đây chúng được viết ra cho rõ. `deleteCookies("JSESSIONID")` yêu cầu trình duyệt xóa cookie phiên.*

#### Bước 4: Tạo lớp controller

Tạo lớp `HomeController` để tạo API trang chủ của project Spring.

- `@Controller` xử lý các request tới trang web.
- `@GetMapping("/")` ánh xạ tới trang chủ.

```java
package org.example.springsecuritylogout.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
```

*Ghi chú của người dịch: phương thức `login()` không bao giờ được gọi. Khi dùng `formLogin(Customizer.withDefaults())` (không có `loginPage(...)`), filter `DefaultLoginPageGeneratingFilter` của Spring Security tự trả về trang đăng nhập cho `GET /login` trước khi request tới controller. Bài cũng không tạo template `login.html`. Phương thức này có thể bỏ đi.*

#### Bước 5: Lớp main (không cần thay đổi)

Vào `src > org.example.springsecuritylogout > SpringSecurityLogoutApplication`.

- `@SpringBootApplication` bật các tính năng của Spring Boot.
- Phương thức `main` khởi động ứng dụng.

```java
package org.example.springsecuritylogout;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringSecurityLogoutApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringSecurityLogoutApplication.class, args);
    }

}
```

#### Bước 6: Tạo trang HTML Home

Tạo file `home.html` trong thư mục `templates`.

- Hiển thị trang chủ sau khi đăng nhập
- Link Logout gọi tới endpoint đăng xuất của Spring Security

```html
<!DOCTYPE html>
<html>
<head>
    <title>Home Page</title>
    <style>
        body {
            font-family: Arial, sans-serif; /* Sets the font for the body */
            background-color: #f4f4f9; /* Light grey background */
            margin: 40px; /* Adds margin around the body */
        }
        h1 {
            color: #333; /* Dark grey color for the heading */
        }
        a {
            color: #007BFF; /* Bootstrap primary blue color for links */
            text-decoration: none; /* Removes underline from links */
            font-weight: bold; /* Makes the text bold */
        }
        a:hover {
            color: #0056b3; /* Darker blue color on hover */
            text-decoration: underline; /* Adds underline on hover */
        }
    </style>
</head>
<body>
<h1>Welcome to the Home Page!</h1>
<a href="/logout">Logout</a>
</body>
</html>
```

#### Bước 7: Chạy ứng dụng

Cuối cùng, ta chạy ứng dụng, nó sẽ khởi động ở cổng 8080.

![Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240507152442/logoutlog-compressed.jpg)

#### Bước 7: Kiểm tra ứng dụng

*(Bài gốc đánh số hai bước là "Bước 7"; người dịch giữ nguyên.)*

Endpoint API:

```
http://localhost:8080/
```

Nếu người dùng chưa đăng nhập, ứng dụng chuyển hướng tới endpoint `/login`.

- Username: `user`
- Password: `user`

##### Kết quả:

![Sign in Page](https://media.geeksforgeeks.org/wp-content/uploads/20240507152502/log1.png)

Sau khi đăng nhập, ứng dụng chuyển tới URL dưới đây.

```
http://localhost:8080/?continue
```

##### Kết quả:

![Home Page](https://media.geeksforgeeks.org/wp-content/uploads/20240507152519/log2.png)

Nhấn nút Logout, ứng dụng chuyển hướng tới URL dưới đây.

```
http://localhost:8080/logout
```

##### Kết quả:

![Log out popup](https://media.geeksforgeeks.org/wp-content/uploads/20240507152536/log3.png)

*Ghi chú của người dịch: khi CSRF đang bật (mặc định), việc đăng xuất chỉ xảy ra với request `POST /logout` có CSRF token. Link `<a href="/logout">` gửi `GET`, nên Spring Security hiện trang xác nhận "Are you sure you want to log out?" (chính là "popup" trong hình); nhấn nút trên trang đó mới thực sự gửi POST và đăng xuất. Muốn đăng xuất bằng một cú nhấn, hãy thay link bằng một form POST trong Thymeleaf: `<form th:action="@{/logout}" method="post"><button>Logout</button></form>` (Thymeleaf tự chèn CSRF token).*

Sau khi người dùng đăng xuất khỏi ứng dụng, họ được chuyển hướng về trang đăng nhập.

```
http://localhost:8080/login?logout
```

##### Kết quả:

![Sign out](https://media.geeksforgeeks.org/wp-content/uploads/20240507152550/log4.png)
