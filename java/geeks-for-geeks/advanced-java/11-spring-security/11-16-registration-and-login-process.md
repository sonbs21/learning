# Spring Security – Quy trình đăng ký và đăng nhập (Mini Project)

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-registration-and-login-process/

Spring Security là một framework giúp lập trình viên bảo mật các ứng dụng web dựa trên Spring bằng cách tích hợp các cơ chế xác thực và phân quyền. Trong bài này, ta sẽ cài đặt một quy trình đăng ký và đăng nhập hoàn chỉnh bằng Spring Security với Spring MVC và JDBC Authentication (xác thực dựa trên cơ sở dữ liệu qua JDBC).

Ta sẽ xây dựng một ứng dụng web trong đó:

- Người dùng có thể đăng ký qua một form, và thông tin được lưu vào cơ sở dữ liệu MySQL.
- Người dùng đã đăng ký có thể đăng nhập bằng cơ chế xác thực của Spring Security.

### Triển khai từng bước

#### Bước 1: Thiết lập project và cấu hình server

- IDE: Spring Tool Suite 4 (STS)
- Server: Apache Tomcat 9+
- Công cụ build: Maven

Tạo một Dynamic Web Project trong STS và cấu hình Tomcat. Bạn có thể tham khảo bài [Cách tạo Dynamic Web Project trong STS/Eclipse](https://www.geeksforgeeks.org/java/how-to-create-a-dynamic-web-project-in-eclipse-spring-tool-suite/).

*Ghi chú của người dịch: project dùng `javax.servlet` và Spring 5, nên phải chạy trên Tomcat 9 (không phải Tomcat 10 trở lên, vốn dùng `jakarta.servlet`).*

#### Bước 2: Tạo cơ sở dữ liệu và các bảng

Tạo schema mới `gfgspringsecuritydemo` trong MySQL Workbench và thêm các bảng sau:

**Bảng `users`:**

```sql
CREATE TABLE users (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL
);
```

![JDBC-Authentication-2.png](https://media.geeksforgeeks.org/wp-content/uploads/20230613124410/JDBC-Authentication-2.png)

**Bảng `authorities`:**

```sql
CREATE TABLE authorities (
    username VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT fk_authorities_users FOREIGN KEY (username) REFERENCES users(username)
);
```

![JDBC-Authentication-3.png](https://media.geeksforgeeks.org/wp-content/uploads/20230613124409/JDBC-Authentication-3.png)

**Lưu ý:** tên cột và schema phải đúng như các định nghĩa trên, theo chuẩn schema mặc định của JDBC authentication trong Spring Security.

#### Bước 3: Cấu trúc thư mục project

![Spring-Security---Registration-and-Login-Process-1.png](https://media.geeksforgeeks.org/wp-content/uploads/20230615235021/Spring-Security---Registration-and-Login-Process-1.png)

#### Bước 4: Thêm dependency vào `pom.xml`

Thêm các dependency sau vào file `pom.xml`:

- Spring Web MVC
- Java Servlet API
- Spring Security Config
- Spring Security Web
- Spring JDBC
- MySQL Connector Java

```xml
<dependencies>
    <!-- Spring MVC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.24</version>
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

    <!-- Spring JDBC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.24</version>
    </dependency>

    <!-- MySQL Connector -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.28</version>
    </dependency>
</dependencies>
```

#### Bước 5: Cấu hình Dispatcher Servlet

Bây giờ ta cấu hình [Dispatcher Servlet](../07-spring-mvc/07-02-dispatcher-servlet.md) cho ứng dụng Spring MVC. Vào `src > main > java` và tạo lớp `WebAppInitilizer`.

`WebAppInitilizer.java`:

```java
package com.gfg.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[] { MyAppConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

*Ghi chú của người dịch: tên file (`WebAppInitilizer.java`) và tên lớp (`WebAppInitializer`) không khớp nhau. Lớp `public` phải trùng tên file, nên hãy đặt tên file là `WebAppInitializer.java`.*

#### Bước 6: Cấu hình ứng dụng

Tạo một lớp khác ở cùng vị trí (`src > main > java`) và đặt tên là `MyAppConfig`.

`MyAppConfig.java`:

```java
package com.gfg.config;

import javax.sql.DataSource;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan("com")
public class MyAppConfig {

    @Bean
    InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");
        return resolver;
    }

    @Bean
    public JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(dataSource());
    }

    @Bean
    DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setUrl("jdbc:mysql://localhost:3306/gfgspringsecuritydemo");
        ds.setUsername("root");
        ds.setPassword("143@Arpilu");
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return ds;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

*Ghi chú của người dịch: mật khẩu cơ sở dữ liệu được viết cứng trong code; thay bằng mật khẩu của bạn, và trong project thật hãy đọc từ biến môi trường hoặc file cấu hình không đưa lên git (ví dụ `System.getenv("DB_PASSWORD")`).*

#### Bước 7: Tạo controller

`LoginController.java`:

```java
package com.gfg.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.gfg.dao.SignupDAO;
import com.gfg.dto.SignupDTO;

@Controller
public class LoginController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SignupDAO signupDAO;

    @GetMapping("/customLogin")
    public String customLogin() {
        return "custom-login";
    }

    @GetMapping("/userRegister")
    public String userRegistration(@ModelAttribute("signupdto") SignupDTO signupDTO) {
        return "registration-page";
    }

    @PostMapping("/process-registration")
    public String processRegistration(SignupDTO signupDTO) {
        signupDTO.setPassword(passwordEncoder.encode(signupDTO.getPassword()));
        signupDAO.saveUser(signupDTO);
        return "redirect:/customLogin";
    }
}
```

#### Bước 8: Tầng DAO

Interface `SignupDAO.java`:

```java
package com.gfg.dao;

import com.gfg.dto.SignupDTO;

public interface SignupDAO {
    void saveUser(SignupDTO signupDTO);
}
```

Lớp cài đặt `SignupDAOImpl.java`:

```java
package com.gfg.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.gfg.dto.SignupDTO;

@Repository
public class SignupDAOImpl implements SignupDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void saveUser(SignupDTO signupDTO) {
        String sql = "INSERT INTO users VALUES(?,?,?)";
        String sql2 = "INSERT INTO authorities VALUES(?,?)";
        jdbcTemplate.update(sql, signupDTO.getUsername(), signupDTO.getPassword(), true);
        jdbcTemplate.update(sql2, signupDTO.getUsername(), "USER");
    }
}
```

*Ghi chú của người dịch: hai lệnh `INSERT` không nằm chung một transaction; nếu lệnh thứ hai lỗi, người dùng vẫn được tạo nhưng không có quyền nào. Đăng ký trùng username sẽ ném `DuplicateKeyException` (lỗi 500), vì controller không kiểm tra trước. Authority được lưu là `"USER"` (không có tiền tố `ROLE_`), nên nếu sau này dùng `hasRole("USER")` thì phải lưu `"ROLE_USER"`.*

#### Bước 9: Lớp DTO

File `SignupDTO.java`:

```java
package com.gfg.dto;

public class SignupDTO {

    private String username;
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "SignupDTO [username=" + username + ", password=" + password + "]";
    }
}
```

#### Bước 10: Cấu hình Spring Security

File `MySecurityAppConfig.java`:

```java
package com.gfg.config;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@SuppressWarnings("deprecation")
@EnableWebSecurity
public class MySecurityAppConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.jdbcAuthentication()
            .dataSource(dataSource)
            .passwordEncoder(passwordEncoder);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests()
                .antMatchers("/gfg").authenticated()
            .and()
                .formLogin().loginPage("/customLogin")
            .and()
                .httpBasic();
    }
}
```

*Ghi chú của người dịch: `WebSecurityConfigurerAdapter`, `antMatchers` và kiểu nối `.and()` chỉ dùng được trên Spring Security 5.x (xem ghi chú ở bài [BCryptPasswordEncoder](11-05-bcryptpasswordencoder.md)). Chỉ `/gfg` yêu cầu đăng nhập, nhưng bài không có controller nào cho `/gfg`. Sau khi đăng nhập trực tiếp từ `/customLogin`, bạn được chuyển về `/` và nhận 404. Hãy thêm một `@GetMapping("/gfg")` trả về một view (ví dụ `hello-gfg.jsp` như bài [Filter Chain](11-08-security-filter-chain.md)), rồi mở `/gfg` để thấy luồng chuyển hướng tới trang đăng nhập và quay lại.*

#### Bước 11: Security Initializer

`SecurityInitializer.java`:

```java
package com.gfg.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

public class SecurityInitializer extends AbstractSecurityWebApplicationInitializer {
}
```

#### Bước 12: Các view JSP

`registration-page.jsp`:

```html
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head><title>Registration</title></head>
<body bgcolor="green">
    <h1>Register Here</h1>
    <form:form action="process-registration" method="POST" modelAttribute="signupdto">
        Username: <input type="text" name="username" />
        <br/>
        Password: <input type="password" name="password" />
        <br/>
        <input type="submit" value="Register" />
    </form:form>
</body>
</html>
```

`custom-login.jsp`:

```html
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head><title>Login</title></head>
<body bgcolor="green">
    <h1>Login Page</h1>
    <form action="login" method="POST">
        Username: <input type="text" name="username" />
        <br/>
        Password: <input type="password" name="password" />
        <br/>
        <input type="submit" value="Login" />
    </form>
</body>
</html>
```

*Ghi chú của người dịch: trang đăng ký dùng `<form:form>`, thẻ này tự chèn CSRF token nên chạy được. Trang đăng nhập lại dùng `<form>` HTML thường, không có token, nên khi nhấn **Login** Spring Security sẽ trả 403 (CSRF được bật mặc định). Cần thêm `<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>` vào form, hoặc đổi sang `<form:form action="login" method="POST">`.*

#### Bước 13: Chạy ứng dụng

Chạy ứng dụng bằng: **Run As → Run on Server**

Sau đó mở trong trình duyệt:

```
http://localhost:8080/springsecurity/userRegister
```

![Spring-Security---Registration-and-Login-Process-2.png](https://media.geeksforgeeks.org/wp-content/uploads/20230616001403/Spring-Security---Registration-and-Login-Process-2.png)

Sau khi nhấn nút đăng ký, bạn có thể thấy username và password đã được lưu vào cơ sở dữ liệu. Có thể để ý rằng mật khẩu được lưu ở dạng đã mã hóa.

![Spring-Security---Registration-and-Login-Process-3.png](https://media.geeksforgeeks.org/wp-content/uploads/20230616001401/Spring-Security---Registration-and-Login-Process-3.png)

*Ghi chú của người dịch: chính xác hơn, mật khẩu được **băm** (hash) bằng BCrypt chứ không phải mã hóa: băm là một chiều, không thể giải ngược ra mật khẩu gốc.*

Và ứng dụng sẽ chuyển bạn tới trang đăng nhập.

Bây giờ đăng nhập bằng thông tin đã lưu trong cơ sở dữ liệu:

- Username: `anshul`
- Password: `123`

![Spring-Security---Registration-and-Login-Process-4.png](https://media.geeksforgeeks.org/wp-content/uploads/20230616001402/Spring-Security---Registration-and-Login-Process-4.png)
