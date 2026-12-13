# Spring Security – UserDetailsService và UserDetails kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-userdetailsservice-and-userdetails-with-example/

Spring Security là một framework mạnh mẽ dùng để bảo mật các ứng dụng web Java bằng cách xử lý xác thực và phân quyền. Nó cung cấp các cơ chế linh hoạt để định nghĩa người dùng, role và quy tắc truy cập một cách hiệu quả.

- `UserDetailsService` được dùng để nạp dữ liệu người dùng trong quá trình xác thực
- `UserDetails` đại diện cho thông tin người dùng (username, password, role)
- Spring Security hiện dùng `SecurityFilterChain` (cách cấu hình hiện đại) thay cho các lớp đã bị deprecated

#### UserDetailsService và UserDetails

**UserDetailsService:** là một interface trong Spring Security dùng để nạp dữ liệu riêng của từng người dùng trong quá trình xác thực.

- Nó chịu trách nhiệm lấy thông tin người dùng từ một nguồn dữ liệu như cơ sở dữ liệu, bộ nhớ hoặc một dịch vụ bên ngoài.
- Nó có một phương thức quan trọng duy nhất:

```java
UserDetails loadUserByUsername(String username)
```

Phương thức này lấy thông tin người dùng dựa trên username được cung cấp và trả về một đối tượng `UserDetails`.

**UserDetails:** là một interface đại diện cho người dùng đã xác thực trong Spring Security. Nó đóng vai trò như một "hộp chứa" các thông tin liên quan tới người dùng cần cho việc xác thực và phân quyền. Thường bao gồm:

- Username
- Password
- Role / Authority
- Trạng thái tài khoản (enabled, locked, expired, …)

### Triển khai project từng bước

Hướng dẫn có cấu trúc để xây dựng và cấu hình ứng dụng từng bước, cài đặt Spring Security với `UserDetailsService` và `UserDetails`.

#### Bước 1: Tạo project

- Tạo một Maven Web Application
- Cấu hình máy chủ Apache Tomcat
- Dùng Java 8 trở lên

Cấu trúc thư mục:

![Custom-Login-folder-st.png](https://media.geeksforgeeks.org/wp-content/uploads/20230607000515/Custom-Login-folder-st.png)

#### Bước 2: Thêm dependency vào file `pom.xml`

Thêm các dependency sau vào file `pom.xml`:

```xml
<dependencies>

    <!-- Spring MVC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.30</version>
    </dependency>

    <!-- REQUIRED for ApplicationContext -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.30</version>
    </dependency>

    <!-- Servlet API -->
    <dependency>
        <groupId>javax.servlet</groupId>
        <artifactId>javax.servlet-api</artifactId>
        <version>4.0.1</version>
        <scope>provided</scope>
    </dependency>

    <!-- Spring Security -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-config</artifactId>
        <version>5.7.3</version>
    </dependency>

    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-web</artifactId>
        <version>5.7.3</version>
    </dependency>

</dependencies>
```

#### Bước 3: Cấu hình Dispatcher Servlet

Tạo lớp `WebAppInitializer`.

```java
public class WebAppInitializer extends 
AbstractAnnotationConfigDispatcherServletInitializer {

    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    protected Class<?>[] getServletConfigClasses() {
        return new Class[] { MyAppConfig.class };
    }

    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

#### Bước 4: Cấu hình Spring MVC

File `MyAppConfig.java`:

```java
@Configuration
@EnableWebMvc
@ComponentScan("com")
public class MyAppConfig {

    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");
        return resolver;
    }

    // Password encoder (secure)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

#### Bước 5: Tạo controller

Vào `src > main > java` và tạo lớp `GfgController`. Dưới đây là code của file `GfgController.java`.

File `GfgController.java`:

```java
@Controller
public class GfgController {

    @GetMapping("/")
    public String home(Principal principal, Authentication auth, Model model) {

        String username = principal.getName();
        Collection<? extends GrantedAuthority> roles = auth.getAuthorities();

        model.addAttribute("username", username);
        model.addAttribute("roles", roles);

        return "hello-gfg";
    }
}
```

Vào `src > main > java` và tạo lớp `LoginController`. Dưới đây là code của file `LoginController.java`.

`LoginController.java`:

```java
@Controller
public class LoginController {

    @GetMapping("/customLogin")
    public String login() {
        return "custom-login";
    }
}
```

#### Bước 6: Tạo view (JSP)

File `hello-gfg.jsp`:

```html
<h1>Hi ${username} !!</h1>

<form action="logout" method="post">
    <input type="submit" value="Logout">
</form>
```

Ngoài ra, tạo một view khác tên `custom-login.jsp`. Dưới đây là code của file `custom-login.jsp`. Ta tạo một form đăng nhập đơn giản trong file này.

File `custom-login.jsp`:

```html
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<title>GFG Login Page</title>
<body bgcolor="green">
  <h1>Login Page</h1>

<form action="process-login" method="post">
    Username: <input type="text" name="username"><br>
    Password: <input type="password" name="password"><br>
    <input type="submit" value="Login">
</form>
```

*Ghi chú của người dịch: CSRF được bật mặc định, nhưng cả hai form ở trên đều dùng thẻ `<form>` HTML thường và không gửi kèm CSRF token. Vì vậy cả đăng nhập (POST `process-login`) lẫn đăng xuất (POST `logout`) đều bị từ chối với lỗi 403. Cần thêm vào mỗi form dòng `<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>`, hoặc dùng `<form:form>` của Spring (taglib đã được khai báo ở đầu `custom-login.jsp`), thẻ này tự chèn token. `custom-login.jsp` cũng thiếu các thẻ đóng `</body></html>`.*

#### Bước 7: Tạo người dùng

Vào `src > main > java > MyAppConfig` và đặt ViewResolver như sau:

File `MyAppConfig.java`:

```java
@Configuration
@EnableWebSecurity
public class MySecurityAppConfig {

    // Create users using UserDetailsService
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        // Method 1 - Using constructor
        List<GrantedAuthority> roles = new ArrayList<>();
        roles.add(new SimpleGrantedAuthority("ROLE_USER"));
        roles.add(new SimpleGrantedAuthority("ROLE_ADMIN"));

        UserDetails user1 = new User("anshul", encoder.encode("123"), roles);

        // Method 2 - Using builder (recommended)
        UserDetails user2 = User.withUsername("rahul")
                .password(encoder.encode("123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(user1, user2);
    }
}
```

*Ghi chú của người dịch: mô tả và tên file ở bước này bị chép nhầm từ bước khác; đoạn code thực chất là lớp `MySecurityAppConfig` (file `MySecurityAppConfig.java`) tạo người dùng qua `UserDetailsService`, không liên quan tới ViewResolver. Người dùng `anshul` có cả `ROLE_USER` và `ROLE_ADMIN`, còn `rahul` chỉ có `ROLE_USER`.*

#### Bước 8: Cấu hình bảo mật

File `MySecurityAppConfig.java`:

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/customLogin")
            .loginProcessingUrl("/process-login")
            .permitAll()
        )
        .logout(logout -> logout.permitAll());

    return http.build();
}
```

*Ghi chú của người dịch: phương thức `filterChain` này đặt bên trong lớp `MySecurityAppConfig` ở Bước 7. Các đoạn code trong bài đều lược bỏ `package` và `import`; các lớp phải nằm trong package bắt đầu bằng `com` để `@ComponentScan("com")` tìm thấy.*

#### Bước 9: Security Initializer

File `SecurityInitializer.java`:

```java
public class SecurityInitializer 
extends AbstractSecurityWebApplicationInitializer {
}
```

#### Bước 10: Chạy ứng dụng

URL:

```
http://localhost:8080/springsecurity/customLogin
```

![Spring-Security---Get-The-Current-Logged-in-User-Details-1.png](https://media.geeksforgeeks.org/wp-content/uploads/20230620000716/Spring-Security---Get-The-Current-Logged-in-User-Details-1.png)

Đăng nhập:

- Username: `anshul`
- Password: `123`

Bây giờ bạn có thể truy cập trang chủ, và có thể thấy ta đã lấy được tên của người dùng đang đăng nhập rồi hiển thị nó trong view.

![Spring-Security---Get-The-Current-Logged-in-User-Details.png](https://media.geeksforgeeks.org/wp-content/uploads/20230620000717/Spring-Security---Get-The-Current-Logged-in-User-Details.png)
