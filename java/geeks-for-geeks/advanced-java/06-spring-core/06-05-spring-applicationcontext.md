# Spring – ApplicationContext

> Nguồn: https://www.geeksforgeeks.org/java/spring-applicationcontext/

`ApplicationContext` là một interface nâng cao trong [Spring Framework](06-01-introduction-to-spring-framework.md), đóng vai trò một IoC container mạnh mẽ để quản lý bean và vòng đời của chúng. Nó kế thừa [BeanFactory](06-04-spring-beanfactory.md) và cung cấp thêm các tính năng cấp doanh nghiệp như xử lý sự kiện, quốc tế hóa và cấu hình dựa trên annotation. Nó được dùng rộng rãi trong các ứng dụng Spring hiện đại để phát triển hiệu quả và có khả năng mở rộng.

- Hỗ trợ các tính năng nâng cao như phát sự kiện, i18n và tích hợp AOP.
- Khởi tạo bean sớm (eager) để có hiệu năng runtime tốt hơn.
- Cho phép tích hợp dễ dàng với cấu hình dựa trên annotation như `@Component` và `@Autowired`.

> **Lưu ý:** nhờ các tính năng nâng cao, lập trình viên thường ưu tiên dùng `ApplicationContext` hơn `BeanFactory`. `BeanFactory` chỉ cung cấp chức năng cơ bản và phù hợp cho ứng dụng nhẹ hoặc môi trường hạn chế bộ nhớ.

## Cây phân cấp các class ApplicationContext

Cây phân cấp các implementation của Spring `ApplicationContext`, cho thấy các cách cấu hình khác nhau cho ứng dụng độc lập (standalone) và ứng dụng web.

![applicationcontext_interface_](https://media.geeksforgeeks.org/wp-content/uploads/20260429090728188432/applicationcontext_interface_.webp)
*Các class*

### AnnotationConfigApplicationContext

Spring container quản lý bean bằng cấu hình dựa trên Java với các class được đánh annotation như `@Configuration` và `@Component`, không cần XML. Hỗ trợ nhiều class cấu hình và thường được dùng trong ứng dụng standalone và Spring Boot.

- Dùng các class được đánh `@Configuration`, `@Component` hoặc các annotation JSR-330
- Hỗ trợ nhiều class cấu hình (bean khai báo sau có thể ghi đè bean khai báo trước)
- Loại bỏ cấu hình XML; được dùng rộng rãi trong ứng dụng standalone và Spring Boot

**Cú pháp:**

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class, AppConfig1.class);
```

### AnnotationConfigWebApplicationContext

Spring container cho ứng dụng web, quản lý bean bằng cấu hình dựa trên annotation và tích hợp với các thành phần servlet như `DispatcherServlet`. Nó khởi tạo web application context bằng các class được đánh `@Configuration` và `@Component`.

- Phiên bản dành riêng cho web của `AnnotationConfigApplicationContext`
- Làm việc với `DispatcherServlet` và `ContextLoaderListener`
- Hỗ trợ `register()` và `scan()` để cấu hình

**Cú pháp:**

```java
AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
context.register(AppConfig.class); // Register config class
context.setServletContext(container); // Set servlet context
```

**Ví dụ**

```java
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

public class MyWebApplicationInitializer
    implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext container)
        throws ServletException
    {

        AnnotationConfigWebApplicationContext context
            = new AnnotationConfigWebApplicationContext();

        context.register(AppConfig.class);
        context.setServletContext(container);

        // Additional servlet configuration can be done here
    }
}
```

**Giải thích:** class này thay thế `web.xml` và khởi tạo ứng dụng web Spring lúc khởi động.

### XmlWebApplicationContext

Spring container cho ứng dụng web, quản lý bean bằng các file cấu hình XML và tích hợp với các thành phần servlet như `DispatcherServlet`. Nó khởi tạo web context bằng các file XML như `applicationContext.xml`.

- Dùng cấu hình dựa trên XML để định nghĩa bean
- Làm việc với `DispatcherServlet` trong Spring MVC
- Có thể được cấu hình qua `web.xml` hoặc `WebApplicationInitializer`
- Phù hợp với Spring MVC truyền thống (thiết lập dựa trên XML)

**Cú pháp:**

```java
XmlWebApplicationContext context = new XmlWebApplicationContext();
context.setConfigLocation("/WEB-INF/spring/applicationContext.xml");
context.setServletContext(container);
context.refresh();
```

**Ví dụ:**

```java
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.XmlWebApplicationContext;

public class MyXmlWebApplicationInitializer
    implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext container)
        throws ServletException
    {

        XmlWebApplicationContext context
            = new XmlWebApplicationContext();

        context.setConfigLocation(
            "/WEB-INF/spring/applicationContext.xml");
        context.setServletContext(container);

        // Additional servlet configuration
    }
}
```

**Giải thích:** tạo và cấu hình Spring context dựa trên XML cho một ứng dụng web trong lúc khởi động.

### FileSystemXmlApplicationContext

Spring container nạp cấu hình bean từ các file XML bằng đường dẫn hệ thống file hoặc URL thay vì classpath. Chủ yếu được dùng trong ứng dụng standalone và môi trường kiểm thử.

- Nạp cấu hình XML từ một vị trí trên hệ thống file
- Phù hợp cho ứng dụng Java standalone và kiểm thử
- Cho phép truy cập bean trực tiếp qua `ApplicationContext`

**Cú pháp:**

```java
String path = "path/to/applicationContext.xml";
ApplicationContext context = new FileSystemXmlApplicationContext(path);
```

**Ví dụ:**

```java
String path = "Documents/demoProject/src/main/resources/applicationcontext/student-bean-config.xml"; 
ApplicationContext context = new FileSystemXmlApplicationContext(path);
StudentService studentService = context.getBean("studentService", StudentService.class);
```

**Giải thích:** khởi tạo container từ hệ thống file và lấy bean `StudentService`.

### ClassPathXmlApplicationContext

Spring container nạp cấu hình bean từ các file XML nằm trong classpath (ví dụ: `src/main/resources`). Thường được dùng trong ứng dụng standalone và môi trường kiểm thử để cấu hình dễ dàng.

- Nạp cấu hình XML từ classpath
- Tránh dùng đường dẫn tuyệt đối trên hệ thống file
- Phù hợp cho ứng dụng standalone và kiểm thử

**Cú pháp:**

```java
ApplicationContext context = new ClassPathXmlApplicationContext("applicationcontext/student-bean-config.xml");
```

**Ví dụ:**

```java
ApplicationContext context = new ClassPathXmlApplicationContext("applicationcontext/student-bean-config.xml"); 
StudentService studentService = context.getBean("studentService", StudentService.class);
```

## Cài đặt để dùng ApplicationContext Container

Làm theo các bước dưới đây để cài đặt và dùng container `ApplicationContext` trong ứng dụng Spring bằng class `AnnotationConfigApplicationContext`.

### Bước 1: Tạo project Spring Boot

Tạo một Spring Project bằng [Spring Initializr](https://start.spring.io/) như minh họa dưới đây.

- Vào Spring Initializr và generate project với các dependency cần thiết (Spring Web / Core)
- Tải project đã generate (file ZIP)
- Giải nén file ZIP
- Mở project trong IDE (IntelliJ / Eclipse)

![out](https://media.geeksforgeeks.org/wp-content/uploads/20260429105644110508/out.png)

### Bước 2: Tạo class Student (POJO)

Class này biểu diễn một bean đơn giản (POJO) sẽ được Spring container quản lý.

```java
public class Student {

    private int id;
    private String name;

    public Student() {}

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "'}";
    }
}
```

### Bước 3: Tạo class AppConfig (cấu hình)

Class này dùng để định nghĩa bean bằng cấu hình dựa trên Java.

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public Student student() {
        return new Student(1, "Geek");
    }
}
```

### Bước 4: Tạo class Main (tạo container)

Bước này cho thấy cách container được tạo thủ công.

```java
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class DemoApplication {

    public static void main(String[] args) {

        ApplicationContext context =
            new AnnotationConfigApplicationContext(AppConfig.class);

        Student student = context.getBean(Student.class);

        System.out.println(student);
    }
}
```

> **Lưu ý:** ví dụ này tạo container thủ công (`AnnotationConfigApplicationContext`) để hiểu cách Spring hoạt động bên trong. Trong ứng dụng thực tế, Spring Boot tự động tạo nó thông qua `SpringApplication.run()`.
