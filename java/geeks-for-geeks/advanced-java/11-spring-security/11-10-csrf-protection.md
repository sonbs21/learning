# Bảo vệ CSRF trong Spring Security

> Nguồn: https://www.geeksforgeeks.org/advance-java/csrf-protection-in-spring-security/

Cơ chế bảo vệ CSRF (Cross-Site Request Forgery – giả mạo request liên trang) trong [Spring Security](11-17-spring-security-tutorial.md) ngăn các hành động trái phép được thực hiện nhân danh người dùng đã xác thực. Nó đảm bảo mọi request làm thay đổi trạng thái đều được xác minh là đến từ một nguồn đáng tin cậy. Cơ chế này tăng cường bảo mật cho ứng dụng bằng cách xác minh ý định thực sự của người dùng.

- Ngăn các request trái phép bằng cách kiểm tra một CSRF token trong mỗi thao tác làm thay đổi trạng thái.
- Dùng cơ chế token an toàn (sinh, lưu trữ và kiểm tra) để xác minh request là thật.
- Được bật mặc định trong Spring Security, đặc biệt cho các ứng dụng web xử lý việc gửi form.

**Ví dụ:** ta có thể sinh CSRF token ở phía server và nhúng nó vào form phía client, để chỉ những request mang CSRF token hợp lệ mới truy cập được server. Với cách cài đặt này, ta có thể ngăn những kẻ tấn công từ các domain lạ lợi dụng phiên đã xác thực.

##### Sinh CSRF token:

```java
    // Security filter chain configuration for HTTP security
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Configure CSRF token repository
        http.csrf()
            .csrfTokenRepository(csrfTokenRepository())
            .and()
            .authorizeRequests()
            // Permit all requests to /public/**, /signup, and /login without authentication
            .requestMatchers("/public/**", "/signup", "/login").permitAll()
            // Require authentication for any other requests
            .anyRequest().authenticated()
            .and()
            .formLogin()
            // Specify the login page and permit all access to it
            .loginPage("/login").permitAll()
            // Configure the success handler for successful logins
            .successHandler(successHandler())
            .and()
            .logout()
            // Specify the logout request matcher and permit all access to it
            .logoutRequestMatcher(new AntPathRequestMatcher("/logout")).permitAll()
            // Specify the logout success handler
            .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler());

        // Build and return the security filter chain
        return http.build();
    }

    // Configure the CSRF token repository
    private CsrfTokenRepository csrfTokenRepository() {
        // Create a new HttpSessionCsrfTokenRepository
        HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
        // Set the session attribute name for the CSRF token
        repository.setSessionAttributeName("_csrf");
        // Return the repository
        return repository;
    }
```

**Nhúng vào form phía client:**

```html
<form th:action="@{/login}" method="post">
    <h2>Login</h2>
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}" />
    <div>
        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required autofocus/>
    </div>
    <div>
        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required/>
    </div>
    <button type="submit">Login</button>
</form>
```

*Ghi chú của người dịch: cấu hình trên viết theo kiểu chuỗi `.and()` không dùng lambda. Kiểu viết này bị deprecated từ Spring Security 6.1 và bị gỡ bỏ ở 7.0; `authorizeRequests()` cũng đã deprecated, thay bằng `authorizeHttpRequests()`. Cách viết tương đương hiện nay:*

```java
http
    .csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository()))
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/public/**", "/signup", "/login").permitAll()
        .anyRequest().authenticated())
    .formLogin(form -> form
        .loginPage("/login").permitAll()
        .successHandler(successHandler()))
    .logout(logout -> logout
        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler())
        .permitAll());
```

#### Các khái niệm cốt lõi của bảo vệ CSRF

- **Tấn công CSRF:** kẻ tấn công lừa một người dùng đã xác thực gửi những request không mong muốn tới ứng dụng web.
- **CSRF token:** một giá trị bí mật duy nhất được thêm vào mỗi request để xác minh request đến từ nguồn đáng tin cậy.
- **CSRF token repository:** lưu trữ và quản lý CSRF token ở phía server (ví dụ trong session hoặc cookie).
- **Sinh CSRF token:** tạo một token ngẫu nhiên, an toàn cho mỗi phiên người dùng hoặc mỗi request.
- **Kiểm tra CSRF token:** xác minh token trong các request gửi đến trước khi cho phép thao tác.

### Cài đặt bảo vệ CSRF trong Spring Security từng bước

Dưới đây là các bước cài đặt một hệ thống quản lý đăng nhập người dùng đơn giản, và ta sẽ thêm bảo vệ CSRF vào ứng dụng.

#### Bước 1: Tạo project

Tạo project Spring bằng Spring Initializr; khi tạo project, thêm các dependency dưới đây.

#### Dependency

- Spring Web
- Spring Security
- Spring Data for MongoDB
- Thymeleaf
- Lombok
- Spring Dev Tools

Sau khi tạo xong project, cấu trúc file sẽ như hình dưới đây.

**Cấu trúc file:**

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240229222345/csrffilestructure.png)

#### Bước 2: Cấu hình

Mở file `application.properties` nằm trong thư mục `resources`, rồi thêm đoạn sau để cấu hình cơ sở dữ liệu MongoDB và cổng của server.

```properties
server.port=8081
spring.data.mongodb.uri=mongodb://localhost:27017/user-data
```

#### Bước 3: Tạo lớp model

Tạo package mới tên `model` và tạo lớp Java mới tên `User` trong package đó.

- Vào `src -> csrfdemo -> model -> User` và thêm đoạn code dưới đây.

```java
package com.gfg.csrfdemo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

// Lombok annotations for generating getters, setters, constructors, and toString method
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document
public class User {
    private String id; // Unique identifier for the user
    private String username; // Username of the user
    private String password; // Password of the user
}
```

#### Bước 4: Tạo repository

Tạo package mới tên `repository` và tạo interface Java mới tên `UserRepository` trong package đó.

- Vào `src -> csrfdemo -> repository -> UserRepository` và thêm đoạn code dưới đây.

```java
package com.gfg.csrfdemo.repository;

import com.gfg.csrfdemo.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

// Repository interface extending MongoRepository
@Repository
public interface UserRepository extends MongoRepository<User, String> {
    // Custom method to find a user by their username
    User findByUsername(String username);
}
```

#### Bước 5: Tạo lớp cấu hình

Tạo package mới tên `csrfConfig` và tạo lớp Java mới tên `AppConfig` trong package đó.

- Vào `src -> csrfdemo -> csrfConfig -> AppConfig` và thêm đoạn code dưới đây.

```java
package com.gfg.csrfdemo.csrfConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuration class for Spring Security.
 */
@Configuration
public class AppConfig {

    /**
     * Configures the security filter chain.
     * @param http HttpSecurity object
     * @return SecurityFilterChain object
     * @throws Exception If an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf()
                .csrfTokenRepository(csrfTokenRepository())
                .and()
                .authorizeRequests()
                .requestMatchers("/public/**", "/signup", "/login").permitAll() // Allow access to /signup and /login without authentication
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
                .permitAll()
                .successHandler(successHandler())
                .and()
                .logout()
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler())
                .permitAll();

        return http.build();
    }

    /**
     * Creates a CsrfTokenRepository instance.
     * @return CsrfTokenRepository instance
     */
    private CsrfTokenRepository csrfTokenRepository() {
        HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
        repository.setSessionAttributeName("_csrf");
        return repository;
    }

    /**
     * Creates an AuthenticationSuccessHandler instance.
     * @return AuthenticationSuccessHandler instance
     */
    private AuthenticationSuccessHandler successHandler() {
        SimpleUrlAuthenticationSuccessHandler handler = new SimpleUrlAuthenticationSuccessHandler();
        handler.setDefaultTargetUrl("/dashboard"); // Redirect to the dashboard after successful login
        return handler;
    }

    /**
     * Creates a PasswordEncoder instance.
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

*Ghi chú của người dịch: cấu hình này không khai báo `UserDetailsService` nào đọc người dùng từ MongoDB. Vì vậy Spring Boot tự tạo một người dùng in-memory mặc định (`user` với mật khẩu ngẫu nhiên in ra console), và những người dùng đăng ký qua `/signup` sẽ **không đăng nhập được**. Cần thêm một bean `UserDetailsService` gọi `userRepository.findByUsername(...)`, tương tự bài [UserDetailsService](11-09-userdetailsservice-and-userdetails.md). Ngoài ra `logoutRequestMatcher(new AntPathRequestMatcher("/logout"))` khớp mọi phương thức HTTP, kể cả GET, nên đăng xuất không còn được CSRF bảo vệ (một trang lạ có thể buộc người dùng đăng xuất chỉ bằng một thẻ `<img src=".../logout">`). Mặc định Spring Security chỉ cho logout bằng POST khi CSRF bật; bỏ dòng này đi là an toàn hơn.*

#### Bước 6: Tạo controller

Tạo package mới tên `controller` và tạo lớp Java mới tên `UserController` trong package đó.

- Vào `src -> csrfdemo -> controller -> UserController` và thêm đoạn code dưới đây.

```java
package com.example.demo.controller;

import com.gfg.csrfdemo.model.User;
import com.gfg.csrfdemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller class for user-related operations.
 */
@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Endpoint to display the signup form.
     * @return The name of the signup view
     */
    @GetMapping("/signup")
    public String signupForm() {
        return "signup";
    }

    /**
     * Endpoint to handle the form submission for user signup.
     * @param user The user object containing signup details
     * @return The name of the login view
     */
    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/login";
    }

    /**
     * Endpoint to display the login page.
     * @return The name of the login view
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
```

*Ghi chú của người dịch: lớp này khai báo `package com.example.demo.controller;`, nằm ngoài package `com.gfg.csrfdemo` của lớp main, nên `@SpringBootApplication` không quét tới và mọi trang `/login`, `/signup` đều trả 404. Cần đổi thành `package com.gfg.csrfdemo.controller;`. Thêm nữa, `GET /signup` không đưa đối tượng `user` vào model, trong khi `signup.html` dùng `th:object="${user}"` và `th:field`, nên Thymeleaf sẽ báo lỗi khi hiển thị trang. Cần đổi thành `public String signupForm(Model model) { model.addAttribute("user", new User()); return "signup"; }`. Cuối cùng, không có controller nào map `/dashboard`, nên sau khi đăng nhập sẽ gặp 404; cần thêm `@GetMapping("/dashboard") public String dashboard() { return "dashboard"; }`.*

#### Bước 7: Tạo lớp main

Mở lớp main và thêm đoạn code dưới đây.

**Lưu ý:** không cần thay đổi gì trong lớp main.

```java
package com.gfg.csrfdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main class to run the application.
 */
@SpringBootApplication
public class CsrfDemoApplication {

    /**
     * Main method to start the application.
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CsrfDemoApplication.class, args);
    }

}
```

#### Bước 8: Tạo file `login.html`

Tạo file HTML tên `login.html` và lưu trong thư mục `templates`.

- Vào `src -> resources -> templates -> login.html` và thêm đoạn HTML dưới đây.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <style>
        /* Center the form */
        body {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
            background-color: #f2f2f2;
        }

        form {
            width: 400px; /* Adjust the width as per need */
            background-color: white;
            padding: 40px; /* Adjust the padding to increase the size */
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }

        h2 {
            text-align: center;
            margin-bottom: 20px;
        }

        label {
            display: block;
            margin-bottom: 10px;
        }

        input[type="text"],
        input[type="password"] {
            width: 100%;
            padding: 10px;
            margin-bottom: 20px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        button[type="submit"] {
            width: 100%;
            padding: 12px;
            background-color: #007bff;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }

        button[type="submit"]:hover {
            background-color: #0056b3;
        }
    </style>
</head>
<body>

<form th:action="@{/login}" method="post">
    <h2>Login</h2>
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}" />
    <div>
        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required autofocus/>
    </div>
    <div>
        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required/>
    </div>
    <button type="submit">Login</button>
</form>

</body>
</html>
```

#### Bước 9: Tạo file `signup.html`

Tạo file HTML tên `signup.html` và lưu trong thư mục `templates`.

- Vào `src -> resources -> templates -> signup.html` và thêm đoạn HTML dưới đây.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="UTF-8">
    <title>Sign Up</title>
    <style>
        /* Center the form */
        body {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
            background-color: #f2f2f2;
        }

        form {
            background-color: white;
            padding: 40px; /* Increase padding for a bigger box */
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            width: 400px; /* Set width for better alignment */
        }

        h2 {
            text-align: center;
            margin-bottom: 20px;
        }

        label {
            display: block;
            margin-bottom: 5px;
        }

        input[type="text"],
        input[type="password"] {
            width: 100%;
            padding: 8px;
            margin-bottom: 10px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        button[type="submit"] {
            width: 100%;
            padding: 10px;
            background-color: #007bff;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }

        button[type="submit"]:hover {
            background-color: #0056b3;
        }
    </style>
</head>
<body>

<form th:action="@{/signup}" th:object="${user}" method="post">
    <h2>Sign Up</h2>
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}" />
    <div>
        <label for="username">Username:</label>
        <input type="text" id="username" th:field="*{username}" required autofocus/>
    </div>
    <div>
        <label for="password">Password:</label>
        <input type="password" id="password" th:field="*{password}" required/>
    </div>
    <button type="submit">Sign Up</button>
</form>

</body>
</html>
```

#### Bước 10: File `dashboard.html`

Tạo file HTML tên `dashboard.html` và lưu trong thư mục `templates`.

- Vào `src -> resources -> templates -> dashboard.html` và thêm đoạn HTML dưới đây.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="UTF-8">
    <title>Dashboard</title>
    <style>
        /* Center the content */
        body {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
            background-color: #f2f2f2;
        }

        /* Style the dashboard container */
        .dashboard-container {
            background-color: white;
            padding: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            text-align: center;
        }

        h2 {
            margin-bottom: 20px;
        }

        /* Style the logout link */
        .logout-link {
            display: inline-block;
            padding: 10px 20px;
            background-color: #007bff;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            transition: background-color 0.3s ease;
        }

        .logout-link:hover {
            background-color: #0056b3;
        }
    </style>
</head>
<body>

<div class="dashboard-container">
    <h2>Welcome to the Dashboard</h2>
    <a href="/logout" class="logout-link">Logout</a>
</div>

</body>
</html>
```

*Ghi chú của người dịch: với Thymeleaf + Spring Security, form dùng `th:action` đã tự được chèn CSRF token, nên dòng `<input type="hidden" th:name="${_csrf.parameterName}" …>` viết tay là thừa (dù không gây hại). Link `<a href="/logout">` gửi request GET; nó chỉ chạy được vì cấu hình ở Bước 5 cho phép logout bằng GET (xem ghi chú ở đó). Cách an toàn là dùng một form `POST` tới `/logout`.*

#### Bước 11: Chạy project

Khi đã hoàn thành project Spring và chạy nó, ứng dụng sẽ chạy ở cổng 8081.

![Spring Boot Project Started](https://media.geeksforgeeks.org/wp-content/uploads/20240229223123/csrfrun-compressed.jpg)

**Trang đăng ký:**

![Sign-Up Page](https://media.geeksforgeeks.org/wp-content/uploads/20240301100834/csrfSignUp.png)

**Trang đăng nhập:**

![Login Page](https://media.geeksforgeeks.org/wp-content/uploads/20240301100909/csrfLogin.png)

**Dashboard:**

![Dashboard](https://media.geeksforgeeks.org/wp-content/uploads/20240301100935/csrfDashboard.png)

**Giải thích:** project trên minh họa cơ chế bảo vệ CSRF trong Spring Security. Nó sinh CSRF token trong cấu hình bảo mật và nhúng token vào các form để kiểm tra. Khi client gửi request, server kiểm tra CSRF token để đảm bảo request là hợp lệ. Nếu token hợp lệ, request được cho phép; ngược lại request bị từ chối.
