# Spring Security – Đăng nhập tùy biến (Custom Login)

> Nguồn: https://www.geeksforgeeks.org/java/spring-security-custom-login/

[Spring Security](11-17-spring-security-tutorial.md) cung cấp các tính năng xác thực và phân quyền cho ứng dụng Spring Boot. Mặc định, nó sinh ra một trang đăng nhập với username và mật khẩu tạm thời. Ta có thể tùy biến quá trình đăng nhập bằng cách tạo người dùng, role và cấu hình bảo mật của riêng mình.

- Cung cấp xác thực và phân quyền an toàn cho ứng dụng.
- Bảo vệ ứng dụng trước các kiểu tấn công như CSRF, session fixation và clickjacking.
- Hỗ trợ trang đăng nhập tùy biến, truy cập dựa trên role và mã hóa mật khẩu.

### Cài đặt Custom Login trong Spring Security từng bước

#### Bước 1: Tạo project Spring Boot

Tạo một project Spring Boot bằng [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/).

**Cấu hình project:**

- Project: Maven
- Language: Java
- Spring Boot: 2.2.8 trở lên
- Packaging: JAR
- Java: 8 trở lên

**Thêm dependency:**

- Spring Web
- Spring Security

![](https://media.geeksforgeeks.org/wp-content/uploads/20211107094513/new.jpg)

#### Bước 2: Mở project trong IDE

Giải nén project đã tải về và mở bằng một IDE bất kỳ như IntelliJ IDEA hoặc Eclipse.

![](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

**Lưu ý:** trong cửa sổ Import Project for Maven, hãy chắc chắn bạn chọn cùng phiên bản JDK đã chọn khi tạo project.

#### Bước 3: Tạo lớp controller

Controller xử lý các request từ client gửi đến và trả về response. Tạo lớp controller trong:

```
src/main/java/com/gfg/springbootapp
```

`controller.java`:

```java
@RestController
public class controller {

    @GetMapping("/delete") public String delete()
    {
        return "This is the delete request";
    }
}
```

File Java trên được dùng để tạo controller xử lý các request từ phía client. Bây giờ ta cần cấu hình cho request; để làm việc đó ta dùng file `config.java`.

#### Bước 4: Tạo lớp cấu hình bảo mật

Tạo một lớp cấu hình để tùy biến hành vi của Spring Security. File cấu hình này được dùng để tạo cơ chế bảo mật tùy biến trong project Spring.

`config.java`:

```java
@EnableWebSecurity
public class config extends WebSecurityConfigurerAdapter {

    // Adding the roles
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.inMemoryAuthentication()
                .withUser("Zack")
                .password("aayush")
                .roles("admin_role")
                .and()
                .withUser("Aayush")
                .password("Saini")
                .roles("student_role");
    }
  
    // Configuring the api 
      // according to the roles.
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.
                httpBasic()
                .and()
                .authorizeRequests()
                .antMatchers("/delete").hasRole("admin_role")
                .and()
                .formLogin();
    }
  
      // Function to encode the password
      // assign to the particular roles.
    @Bean
    public PasswordEncoder getPasswordEncoder(){
        return NoOpPasswordEncoder.getInstance();
    }
}
```

Lớp `WebSecurityConfigurerAdapter` được dùng để cấu hình các request gửi đến; chủ yếu có hai phương thức được dùng để cấu hình. Phương thức thứ nhất dùng để thêm các role cho ứng dụng Spring, còn phương thức thứ hai dùng để phân biệt request theo role.

*Ghi chú của người dịch:*

- *Code này chỉ chạy trên Spring Boot 2.x (Spring Security 5.x). `WebSecurityConfigurerAdapter` và `antMatchers` đã bị gỡ bỏ ở Spring Security 6 (Spring Boot 3), thay bằng các bean `UserDetailsService` + `SecurityFilterChain` và `requestMatchers`, như trong bài [Xác thực và phân quyền](11-04-authentication-and-authorization.md).*
- *`NoOpPasswordEncoder` lưu và so sánh mật khẩu dạng văn bản thuần; nó đã bị deprecated và chỉ nên dùng để thử nghiệm. Thực tế hãy dùng `BCryptPasswordEncoder` (xem bài [BCryptPasswordEncoder](11-05-bcryptpasswordencoder.md)).*
- *Dù tiêu đề là "custom login", ví dụ vẫn dùng trang đăng nhập mặc định do Spring Security sinh ra (`formLogin()` không có `loginPage(...)`); thứ được "tùy biến" chỉ là người dùng và role. Ví dụ dùng trang đăng nhập tự viết có ở bài [UserDetailsService](11-09-userdetailsservice-and-userdetails.md).*
- *Tên lớp `controller` và `config` viết thường, trái quy ước đặt tên lớp của Java (PascalCase).*

#### Bước 5: Chạy ứng dụng Spring Boot

Chạy lớp main của ứng dụng Spring Boot.

![](https://media.geeksforgeeks.org/wp-content/uploads/20200526012811/gfg_server_running.jpg)

**Lưu ý:** không có mật khẩu mặc định nào được sinh ra vì ta đã dùng cấu hình bên ngoài để xử lý thông tin đăng nhập của người dùng.

#### Bước 6: Kiểm tra API

Kiểm tra API bằng Postman. Mở Postman và nhập `localhost:8080/delete`.

**Dùng role admin:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211211195616/newjps.png)

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211211195739/newjps.png)

**Dùng role student:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211211195920/newjps.png)

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211211195841/newjps.png)

Bằng cách này ta có thể tạo đăng nhập tùy biến trong ứng dụng Spring.

### Ưu điểm của Custom Login trong Spring Security

- Cung cấp trang đăng nhập riêng phù hợp với nhận diện thương hiệu của ứng dụng.
- Cho phép tùy biến username, mật khẩu và role.
- Hỗ trợ kiểm soát truy cập dựa trên role cho các người dùng khác nhau.
- Tăng cường bảo mật bằng cách chỉ cho người dùng có quyền truy cập.
- Cho phép tích hợp với cơ sở dữ liệu để xác thực người dùng.
- Hỗ trợ mã hóa mật khẩu để lưu thông tin đăng nhập an toàn.
