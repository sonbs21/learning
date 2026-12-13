# Spring MVC – Validation

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc-validation/

Spring MVC Validation là cơ chế dùng để kiểm tra dữ liệu người dùng nhập trước khi ứng dụng xử lý. Nó giúp đảm bảo dữ liệu được gửi lên thỏa mãn các quy tắc và ràng buộc định sẵn, cải thiện độ chính xác của dữ liệu và độ tin cậy của ứng dụng. Spring hỗ trợ validation thông qua Bean Validation API và implementation phổ biến của nó là Hibernate Validator.

- Kiểm tra dữ liệu người dùng nhập bằng các annotation khai báo như `@NotNull`, `@Size` và `@Email`.
- Giảm code kiểm tra thủ công bằng cách áp ràng buộc trực tiếp lên các class model.
- Cải thiện tính toàn vẹn dữ liệu và trải nghiệm người dùng nhờ các thông báo lỗi validation có ý nghĩa.

## Tại sao dùng Validation?

Validation mang lại nhiều lợi ích trong ứng dụng Java.

- Đảm bảo tính toàn vẹn và nhất quán của dữ liệu.
- Ngăn dữ liệu không hợp lệ đi tới tầng business.
- Cải thiện bảo mật của ứng dụng.
- Giảm code kiểm tra thủ công.
- Cung cấp thông báo lỗi có ý nghĩa cho người dùng.

## Validation hoạt động như thế nào trong Spring MVC

Quá trình validation thường gồm các bước sau:

- Định nghĩa quy tắc validation bằng annotation trong class model.
- Đặt annotation `@Valid` lên tham số method của controller.
- Dùng `BindingResult` để thu thập lỗi validation.
- Hiển thị thông báo validation cho người dùng nếu validation thất bại.

## Các annotation validation

Các annotation validation của Spring MVC có thể được nhóm thành các loại khác nhau dựa trên kiểu kiểm tra chúng thực hiện.

### Annotation kiểm tra số

Các annotation này được dùng để kiểm tra giá trị số và đảm bảo chúng nằm trong một khoảng cụ thể hoặc thỏa mãn điều kiện nhất định.

- `@Min`: kiểm tra giá trị được đánh annotation có lớn hơn hoặc bằng giá trị tối thiểu chỉ định hay không.
- `@Max`: kiểm tra giá trị được đánh annotation có nhỏ hơn hoặc bằng giá trị tối đa chỉ định hay không.
- `@Positive`: kiểm tra giá trị được đánh annotation có lớn hơn 0 (không tính 0) hay không.
- `@PositiveOrZero`: kiểm tra giá trị được đánh annotation có lớn hơn hoặc bằng 0 hay không.
- `@Negative`: kiểm tra giá trị được đánh annotation có nhỏ hơn 0 (không tính 0) hay không.
- `@NegativeOrZero`: kiểm tra giá trị được đánh annotation có nhỏ hơn hoặc bằng 0 hay không.

### Annotation kiểm tra null và rỗng

Các annotation này được dùng để đảm bảo các trường bắt buộc chứa giá trị hợp lệ và không bị bỏ trống.

- `@NotNull`: kiểm tra giá trị được đánh annotation không phải `null`.
- `@NotBlank`: kiểm tra chuỗi ký tự/string được đánh annotation không `null` và độ dài sau khi bỏ khoảng trắng hai đầu lớn hơn 0.
- `@NotEmpty`: kiểm tra phần tử được đánh annotation không `null` và không rỗng.
- `@Null`: kiểm tra giá trị được đánh annotation là `null`.

### Annotation kiểm tra chuỗi

Các annotation này thường dùng để kiểm tra dữ liệu dạng văn bản như địa chỉ email, mật khẩu và mô tả.

- `@Email`: kiểm tra chuỗi ký tự/string chỉ định có phải địa chỉ email hợp lệ hay không.
- `@Pattern(regex=, flags=)`: kiểm tra chuỗi được đánh annotation có khớp với biểu thức chính quy chỉ định hay không.
- `@Size`: kiểm tra kích thước của phần tử được đánh annotation có nằm trong khoảng chỉ định hay không.

### Annotation kiểm tra boolean

Các annotation này được dùng khi một trường boolean phải có giá trị cụ thể.

- `@AssertFalse`: kiểm tra phần tử được đánh annotation là `false`.
- `@AssertTrue`: kiểm tra phần tử được đánh annotation là `true`.

## Các bước cài đặt annotation validation trong Spring MVC

### Bước 1: Tạo Maven Project

- Mở Eclipse IDE.
- Nhấn File -> New -> Maven Project.
- Chọn Create a simple project (bỏ qua việc chọn archetype).
- Nhấn Next.

### Bước 2: Cấu hình Maven Project

Nhập thông tin project:

- Group Id: com.example
- Artifact Id: validation
- Packaging: war

Nhấn Finish.

### Bước 3: Thêm các dependency cần thiết

Mở `pom.xml` và thêm các dependency sau:

```xml
<dependencies>

    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>6.2.12</version>
    </dependency>

    <dependency>
        <groupId>org.thymeleaf</groupId>
        <artifactId>thymeleaf-spring6</artifactId>
        <version>3.1.3.RELEASE</version>
    </dependency>

    <dependency>
        <groupId>jakarta.validation</groupId>
        <artifactId>jakarta.validation-api</artifactId>
        <version>3.1.1</version>
    </dependency>

    <dependency>
        <groupId>org.hibernate.validator</groupId>
        <artifactId>hibernate-validator</artifactId>
        <version>9.0.1.Final</version>
    </dependency>

    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>6.1.0</version>
        <scope>provided</scope>
    </dependency>

</dependencies>
```

### Bước 4: Cấu hình DispatcherServlet và Thymeleaf

Cấu hình này bật Spring MVC, component scanning và hỗ trợ Bean Validation.

```java
package com.example.validation.config;

import jakarta.validation.Validator;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.example.validation")
public class WebConfig implements WebMvcConfigurer {

    private final ApplicationContext applicationContext;

    public WebConfig(ApplicationContext applicationContext)
    {
        this.applicationContext = applicationContext;
    }

    @Bean
    public SpringResourceTemplateResolver templateResolver()
    {

        SpringResourceTemplateResolver resolver
            = new SpringResourceTemplateResolver();

        resolver.setApplicationContext(applicationContext);
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");

        return resolver;
    }

    @Bean public SpringTemplateEngine templateEngine()
    {

        SpringTemplateEngine engine
            = new SpringTemplateEngine();

        engine.setTemplateResolver(templateResolver());

        return engine;
    }

    @Bean public ViewResolver viewResolver()
    {

        ThymeleafViewResolver resolver
            = new ThymeleafViewResolver();

        resolver.setTemplateEngine(templateEngine());

        return resolver;
    }

    @Override public Validator getValidator()
    {

        return new LocalValidatorFactoryBean();
    }
}
```

> *Ghi chú của người dịch: `WebMvcConfigurer.getValidator()` trả về `org.springframework.validation.Validator`, không phải `jakarta.validation.Validator`. Với dòng `import jakarta.validation.Validator;` như trên, class này sẽ không biên dịch được (kiểu trả về không tương thích với method được `@Override`). Hãy đổi import thành `org.springframework.validation.Validator`. Thực ra khi có Hibernate Validator trên classpath, `@EnableWebMvc` đã tự đăng ký validator mặc định, nên có thể bỏ hẳn method này.*

### Bước 5: Cấu hình Servlet Initializer

Class này đăng ký `DispatcherServlet` và thay thế cấu hình `web.xml` truyền thống.

```java
package com.example.validation.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class MyWebAppInitializer
    extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override protected Class<?>[] getRootConfigClasses()
    {
        return null;
    }

    @Override protected Class<?>[] getServletConfigClasses()
    {
        return new Class[] { WebConfig.class };
    }

    @Override protected String[] getServletMappings()
    {
        return new String[] { "/" };
    }
}
```

### Bước 6: Tạo class Model (User)

Class model biểu diễn dữ liệu form người dùng gửi lên. Các annotation validation được áp dụng để buộc dữ liệu nhập thỏa ràng buộc trước khi xử lý request.

```java
package com.example.validation.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class User {

    @NotBlank(message = "Name cannot be empty")
    private String name;

    @Email(message = "Enter valid email")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Min(value = 18, message = "Age must be 18 or above")
    private int age;

    public User() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
```

### Bước 7: Tạo Controller (UserController)

Controller xử lý các HTTP request đến và điều phối giữa view và model. Nó cũng kích hoạt validation và xử lý việc gửi form.

```java
package com.example.validation.controller;

import com.example.validation.model.User;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

    @GetMapping("/register")
    public String showForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    @PostMapping("/save")
    public String saveUser(@Valid User user,
                           BindingResult result) {

        if (result.hasErrors()) {
            return "register";
        }

        return "success";
    }
}
```

### Bước 8: Tạo form đăng ký (register.html)

Trang này cung cấp giao diện để nhập thông tin đăng ký. Nó cũng hiển thị các thông báo lỗi validation do Spring MVC trả về.

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">

<head>
    <title>Registration Form</title>
</head>

<body>

<h2>User Registration Form</h2>

<form th:action="@{/save}"
      th:object="${user}"
      method="post">

    Name:
    <input type="text" th:field="*{name}">
    <span style="color:red"
          th:errors="*{name}"></span>

    <br><br>

    Email:
    <input type="text" th:field="*{email}">
    <span style="color:red"
          th:errors="*{email}"></span>

    <br><br>

    Password:
    <input type="password" th:field="*{password}">
    <span style="color:red"
          th:errors="*{password}"></span>

    <br><br>

    Age:
    <input type="number" th:field="*{age}">
    <span style="color:red"
          th:errors="*{age}"></span>

    <br><br>

    <button type="submit">
        Register
    </button>

</form>

</body>
</html>
```

### Bước 9: Tạo trang thành công (success.html)

Sau khi validation thành công, người dùng được chuyển tới trang này. Nó xác nhận dữ liệu đã gửi đã vượt qua mọi kiểm tra validation.

```html
<!DOCTYPE html>
<html>

<head>
    <title>Success</title>
</head>

<body>

<h2>Registration Successful</h2>

</body>
</html>
```

### Bước 10: Chạy ứng dụng

- Chuột phải vào project.
- Chọn Run As -> Run on Server.
- Chọn Apache Tomcat Server.
- Nhấn Finish.

Mở trình duyệt và truy cập:

http://localhost:8080/validation/register

**Kết quả:**

![Screenshot-2026-06-02-120908](https://media.geeksforgeeks.org/wp-content/uploads/20260602140250599928/Screenshot-2026-06-02-120908.png)
*Form đăng ký*

Điền form đăng ký với thông tin hợp lệ thỏa mãn mọi ràng buộc validation và nhấn nút Register.

![Screenshot-2026-06-02-140107](https://media.geeksforgeeks.org/wp-content/uploads/20260602140508302233/Screenshot-2026-06-02-140107.png)
*Form đã điền*

Nếu mọi quy tắc validation đều thỏa mãn, không có lỗi nào được tạo ra và request đi tiếp tới trang thành công.

![Screenshot-2026-06-02-140132](https://media.geeksforgeeks.org/wp-content/uploads/20260602140651895486/Screenshot-2026-06-02-140132.png)
*Trang thành công*

Nếu bất kỳ trường nào chứa dữ liệu không hợp lệ hoặc vi phạm quy tắc validation, Spring MVC hiển thị thông báo lỗi tương ứng trên cùng trang form và ngăn việc gửi form cho tới khi mọi lỗi được sửa.

![Screenshot-2026-06-02-140158](https://media.geeksforgeeks.org/wp-content/uploads/20260602140840773691/Screenshot-2026-06-02-140158.png)
*Form đăng ký*
