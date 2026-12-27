# Thư viện thẻ JSP của Spring Security: cách bảo mật trang JSP kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-security-jsp-tag-library-how-to-secure-jsp-pages-with-examples/

Spring Security cung cấp một thư viện thẻ JSP (JSP Tag Library) mạnh mẽ, cho phép lập trình viên quản lý xác thực và phân quyền ngay trong các file JSP. Nhờ vậy có thể kiểm soát truy cập dựa trên role, hiển thị thông tin người dùng và bảo vệ form mà không phải viết code Java trong JSP.

#### Điều kiện tiên quyết

- [Java](https://www.geeksforgeeks.org/java/java/) 11 trở lên
- [Maven](https://www.geeksforgeeks.org/advance-java/maven-tutorial/) hoặc [Gradle](https://www.geeksforgeeks.org/software-engineering/introduction-to-gradle/)
- [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md) với [Spring Security](11-17-spring-security-tutorial.md) (phiên bản mới nhất: 6.x)
- [JSP](../04-jsp/04-01-introduction-to-jsp.md) và Servlet API

*Ghi chú của người dịch: Spring Security 6 cần Java 17 trở lên (giống Spring Framework 6), không phải Java 11. Spring Boot không hỗ trợ JSP sẵn: cần thêm dependency `org.apache.tomcat.embed:tomcat-embed-jasper` (và `jakarta.servlet.jsp.jstl` nếu dùng JSTL), đặt JSP trong `src/main/webapp/WEB-INF/...`, và cấu hình `spring.mvc.view.prefix`/`suffix`.*

### Triển khai từng bước

#### Bước 1: Thêm dependency của Spring Security

Thêm các dependency sau vào `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-web</artifactId>
    <version>6.2.0</version>
</dependency>

<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-taglibs</artifactId>
    <version>6.2.0</version>
</dependency>
```

Dependency `spring-security-taglibs` cung cấp thư viện thẻ JSP cần thiết để bảo mật các trang.

#### Bước 2: Cấu hình Spring Security

**Cấu hình bằng Java (khuyến nghị cho Spring Security 6+):**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/home")
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
            );
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withUsername("admin")
            .password("{noop}admin123") // For demo only, use BCryptPasswordEncoder in production
            .roles("ADMIN")
            .build();
        return new InMemoryUserDetailsManager(admin);
    }
}
```

*Ghi chú của người dịch: `loginPage("/login")` nghĩa là bạn tự cung cấp trang đăng nhập, nhưng bài không tạo controller hay JSP nào cho `/login`. Ngoài ra trang `/login` không được `permitAll()`, nên nó cũng đòi đăng nhập, và trình duyệt rơi vào vòng chuyển hướng ("too many redirects"). Cần viết `.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/home").permitAll())` và tạo trang đăng nhập (POST tới `/login` với `username`, `password` và `<sec:csrfInput />`). Nếu chỉ muốn thử nhanh, bỏ `.loginPage("/login")` để dùng trang mặc định. Trang `/home` cũng cần có controller.*

**Cấu hình XML kiểu cũ (không bắt buộc):**

```xml
<http auto-config="true">
    <intercept-url pattern="/admin/**" access="hasRole('ADMIN')"/>
    <form-login login-page="/login"/>
    <logout logout-url="/logout"/>
</http>

<authentication-manager>
    <authentication-provider>
        <user-service>
            <user name="admin" password="{noop}admin123" authorities="ROLE_ADMIN"/>
        </user-service>
    </authentication-provider>
</authentication-manager>
```

#### Bước 3: Dùng các thẻ của Spring Security trong JSP

Thêm khai báo thư viện thẻ ở đầu file JSP:

```html
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
```

**1. Truy cập dựa trên role (`authorize`)**

```html
<sec:authorize access="hasRole('ADMIN')">
    <p>Admin-only content!</p>
    <a href="/admin/dashboard">Admin Dashboard</a>
</sec:authorize>
```

**2. Hiển thị thông tin người dùng (`authentication`)**

```html
Welcome, <sec:authentication property="name"/>! 
Your roles: <sec:authentication property="authorities"/>
```

**3. Bảo vệ CSRF (`csrfInput`)**

```html
<form action="/update" method="post">
    <sec:csrfInput />
    <input type="text" name="data"/>
    <button type="submit">Submit</button>
</form>
```

**4. Nút đăng xuất (logout)**

```html
<sec:authorize access="isAuthenticated()">
    <form action="/logout" method="post">
        <sec:csrfInput />
        <button type="submit">Logout</button>
    </form>
</sec:authorize>
```

#### Các thẻ bảo mật JSP hữu ích khác

- `sec:authorize`: kiểm soát việc hiển thị từng phần của trang dựa trên role hoặc trạng thái xác thực
- `sec:authentication`: hiển thị thông tin về người dùng hiện tại (username, role)
- `sec:csrfInput`: sinh một ô input ẩn chứa CSRF token cho form
- `sec:csrfMetaTags`: thêm CSRF token dưới dạng thẻ meta để JavaScript dùng
- `sec:http`: sinh các ô input phương thức HTTP cho form
- `sec:logout`: tạo một link/nút đăng xuất
- `sec:accessDenied`: hiển thị nội dung khi người dùng không có quyền truy cập trang

*Ghi chú của người dịch: ba thẻ cuối (`sec:http`, `sec:logout`, `sec:accessDenied`) **không tồn tại** trong thư viện thẻ JSP của Spring Security; dùng chúng sẽ gây lỗi biên dịch JSP. Các thẻ thật gồm: `authorize`, `authentication`, `accesscontrollist`, `csrfInput`, `csrfMetaTags`. Đăng xuất được làm bằng một form POST như ví dụ 4 ở trên.*

#### Ví dụ hoàn chỉnh: Admin Dashboard

`admin.jsp`:

```html
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Panel</title>
</head>
<body>
    <sec:authorize access="hasRole('ADMIN')">
        <h1>Admin Dashboard</h1>
        <p>Logged in as: <sec:authentication property="name"/></p>
        <form action="/logout" method="post">
            <sec:csrfInput />
            <button type="submit">Logout</button>
        </form>
    </sec:authorize>
</body>
</html>
```

- Chỉ người dùng có role `ADMIN` mới xem được nội dung dashboard.
- Trang hiển thị username của người đang đăng nhập và có một nút đăng xuất an toàn.
- CSRF token được tự động thêm vào form nhờ `<sec:csrfInput />`.

*Ghi chú của người dịch: `<sec:authorize>` chỉ ẩn/hiện phần nội dung trong trang, không chặn truy cập trang. Việc chặn thật sự ở đây đến từ quy tắc `requestMatchers("/admin/**").hasRole("ADMIN")`, với điều kiện URL của trang nằm dưới `/admin/`.*

### Lợi ích khi dùng các thẻ JSP của Spring Security

- Bảo mật trang mà không phải viết code Java trong JSP.
- Hiển thị nội dung theo role một cách đơn giản.
- Đơn giản hóa việc bảo vệ CSRF trong form.
- Dễ dàng hiển thị thông tin người dùng (username, role).
- Tích hợp liền mạch với cơ chế xác thực và phân quyền của Spring Security.
