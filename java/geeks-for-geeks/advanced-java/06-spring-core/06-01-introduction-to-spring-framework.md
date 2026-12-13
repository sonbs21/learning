# Giới thiệu về Spring Framework

> Nguồn: https://www.geeksforgeeks.org/advance-java/introduction-to-spring-framework/

Spring Framework là một framework Java mã nguồn mở dùng để xây dựng ứng dụng doanh nghiệp. Nó đơn giản hóa việc phát triển ứng dụng thông qua quản lý dependency, các thành phần dạng module, phát triển web, truy cập dữ liệu và quản lý transaction.

- Hỗ trợ cấu hình ứng dụng dựa trên annotation, dựa trên Java và dựa trên XML.
- Cung cấp khả năng tích hợp với các công cụ kiểm thử và nhiều công nghệ truy cập dữ liệu khác nhau.

## Spring Framework hoạt động như thế nào

Spring Framework dùng một container Inversion of Control (IoC) để tạo, cấu hình và quản lý các đối tượng của ứng dụng gọi là Spring Bean. Nó cung cấp các dependency cho chúng thông qua Dependency Injection (DI).

![frame_3859](https://media.geeksforgeeks.org/wp-content/uploads/20260921122101642240/frame_3859.webp)

Quy trình hoạt động cơ bản:

- Spring đọc configuration metadata (siêu dữ liệu cấu hình) được cung cấp qua annotation, cấu hình Java hoặc XML.
- IoC container xác định các thành phần của ứng dụng.
- Nó tạo và quản lý các Spring Bean cần thiết.
- Nó giải quyết (resolve) các dependency giữa các bean.
- Nó inject các dependency cần thiết vào các đối tượng phù hợp.
- Các bean đã được cấu hình trở nên sẵn sàng cho ứng dụng sử dụng.

Ví dụ, xét một service phụ thuộc vào một repository:

```java
public class UserService{

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

Thay vì tạo `UserRepository` bên trong `UserService`, dependency được cung cấp qua constructor của nó. Spring có thể quản lý việc tạo đối tượng và inject này.

## Các tính năng chính của Spring Framework

Spring cung cấp nhiều tính năng giúp đơn giản hóa việc phát triển ứng dụng Java.

- **Dependency Injection:** cung cấp các dependency cần thiết cho đối tượng thông qua IoC container. Xem [Dependency Injection trong Spring](https://www.geeksforgeeks.org/advance-java/spring-understanding-inversion-of-control-with-example/).
- **Aspect-Oriented Programming (AOP):** tách các mối quan tâm cắt ngang (cross-cutting concern) như ghi log và xử lý transaction ra khỏi business logic.
- **Quản lý transaction:** cung cấp cách quản lý transaction nhất quán trên các công nghệ truy cập dữ liệu được hỗ trợ.
- **Spring MVC:** hỗ trợ phát triển ứng dụng web theo kiến trúc Model-View-Controller.
- **Tích hợp dạng module:** tích hợp với các công nghệ như Hibernate, JPA và JMS.

Spring Security, Spring Data, Spring Batch và Spring Cloud là các project liên quan trong hệ sinh thái Spring, không phải module lõi của Spring Framework.

## Kiến trúc của Spring Framework

Spring Framework theo kiến trúc dạng module. Chức năng của nó được chia thành các mảng khác nhau để lập trình viên có thể dùng những thành phần mà ứng dụng của họ cần.

![Spring](https://media.geeksforgeeks.org/wp-content/uploads/20260918152508093529/Spring.webp)
*Kiến trúc của Spring Framework*

- **Core Container** quản lý việc tạo, cấu hình và vòng đời của Spring bean, đồng thời inject dependency cho chúng.
- **AOP và Instrumentation** xử lý các mối quan tâm dùng chung như ghi log thông qua aspect, và hỗ trợ sửa đổi bytecode của class lúc nạp (load time).
- **Data Access và Integration** đơn giản hóa việc truy cập cơ sở dữ liệu, quản lý transaction và tích hợp với các công nghệ như JDBC, JPA và JMS.
- **Web** cung cấp Spring MVC và Spring WebFlux để xây dựng ứng dụng web và REST API.
- **Messaging** cung cấp các interface chung để gửi, nhận và xử lý message.
- **Testing** hỗ trợ unit test và integration test với các tiện ích để nạp Spring application context và kiểm thử web controller.

## Các khái niệm cốt lõi của Spring Framework

Các khái niệm sau là nền tảng để hiểu cách ứng dụng Spring được cấu hình và quản lý.

### 1. Inversion of Control (IoC) Container

[Inversion of Control (IoC)](https://www.geeksforgeeks.org/advance-java/spring-understanding-inversion-of-control-with-example/) (đảo ngược điều khiển) là một nguyên lý thiết kế trong đó việc tạo đối tượng và quản lý dependency do một container bên ngoài đảm nhiệm, thay vì do chính các class của ứng dụng thực hiện trực tiếp.

Spring cung cấp hai interface container thường dùng:

- `BeanFactory` cung cấp chức năng quản lý bean cơ bản.
- `ApplicationContext` kế thừa `BeanFactory` và cung cấp thêm các tính năng như xử lý sự kiện (event) và nạp tài nguyên (resource loading).

### 2. Dependency Injection

[Dependency Injection](https://www.geeksforgeeks.org/system-design/dependency-injection-di-design-pattern/) là kỹ thuật trong đó các dependency của một đối tượng được cung cấp từ bên ngoài thay vì do chính đối tượng đó tự tạo ra.

- Spring thường hỗ trợ cung cấp dependency qua constructor và setter.
- Constructor injection thường được ưu tiên khi dependency là bắt buộc.

```java
@Service
public class UserService {
 private final UserRepository userRepository;
 public UserService(UserRepository userRepository) {
 this.userRepository = userRepository;
 }
}
```

Ở đây, Spring có thể cung cấp implementation `UserRepository` cần thiết khi nó tạo `UserService`.

### 3. Spring Bean

Spring Bean là một đối tượng có vòng đời do Spring IoC container quản lý. Bean có thể được đăng ký bằng các annotation như:

```java
@Component
public class EmailService {
}
```

Chúng cũng có thể được khai báo tường minh bằng cấu hình Java:

```java
@Configuration
public class AppConfig {
 @Bean
 public EmailService emailService() {
 return new EmailService();
 }
}
```

Trong cả hai trường hợp, Spring quản lý đối tượng tạo ra như một bean.

### 4. Spring Annotation

[Spring Annotation](06-07-spring-framework-annotations.md) cung cấp metadata giúp Spring nhận diện các thành phần của ứng dụng và cấu hình hành vi của chúng.

Một số annotation thường dùng:

| Annotation | Mục đích |
| --- | --- |
| `@Configuration` | Khai báo một class cấu hình dựa trên Java. |
| `@Bean` | Đăng ký đối tượng do method trả về làm Spring Bean. |
| `@Component` | Đánh dấu một class là component do Spring quản lý. |
| `@Service` | Xác định một component thuộc tầng service. |
| `@Repository` | Xác định một component truy cập dữ liệu. |
| `@Controller` | Xác định một MVC controller. |
| `@Autowired` | Hỗ trợ dependency injection tự động. |
| `@ComponentScan` | Chỉ định các package để quét component. |

## Ví dụ Spring Framework đơn giản

Xét một ứng dụng trong đó `NotificationService` cần một `MessageService`.

Đầu tiên, tạo interface `MessageService`:

```java
public interface MessageService {
    void sendMessage();
}
```

Implement interface đó:

```java
@Component
public class EmailService implements MessageService {

    @Override
    public void sendMessage() {
        System.out.println("Email sent successfully.");
    }
}
```

Giờ tạo `NotificationService`:

```java
@Component
public class NotificationService {

    private final MessageService messageService;

    public NotificationService(MessageService messageService) {
        this.messageService = messageService;
    }

    public void notifyUser() {
        messageService.sendMessage();
    }
}
```

Tạo một class cấu hình:

```java
@Configuration
@ComponentScan("com.example")
public class AppConfig {

}
```

Cuối cùng, khởi động Spring container và truy cập bean:

```java
public class Main{
    public static void main(String[] args) {

        ApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        NotificationService service =
                context.getBean(NotificationService.class);

        service.notifyUser();
    }
}
```

**Kết quả:**

```
Email sent successfully.
```

Trong ví dụ trên, Spring tìm thấy `EmailService` và `NotificationService`, tạo các đối tượng của chúng, và inject implementation của `MessageService` vào `NotificationService`.

## Tải ví dụ đầy đủ

[Tải ví dụ Spring Framework đầy đủ, chạy được](https://media.geeksforgeeks.org/wp-content/uploads/20260918155406200274/spring-framework-example-3.zip) dưới dạng file ZIP để xem và chạy code trên máy.
