# Các annotation trong Spring Boot

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-annotations/

Annotation trong [Spring Boot](08-01-introduction-to-spring-boot.md) là metadata cung cấp chỉ dẫn cho Spring framework lúc chạy (runtime) hoặc lúc biên dịch. Thay vì dùng cấu hình XML phức tạp, annotation cho phép lập trình viên cấu hình ứng dụng trực tiếp trong code Java.

- Giảm cấu hình dựa trên XML
- Cải thiện khả năng đọc và bảo trì code
- Cho phép auto-configuration
- Đơn giản hóa dependency injection
- Tăng tốc phát triển ứng dụng

## Các annotation cốt lõi của Spring Boot

### 1. Annotation @SpringBootApplication

- Annotation này dùng để đánh dấu class chính của một ứng dụng Spring Boot.
- Nó gói gọn các annotation `@SpringBootConfiguration`, `@EnableAutoConfiguration` và `@ComponentScan` với các thuộc tính mặc định của chúng.

![SpringBoot-Annotation](https://media.geeksforgeeks.org/wp-content/uploads/20240228162840/SpringBoot-Annotation-768.png)

**Ví dụ:**

```java
@SpringBootApplication

// Class
public class DemoApplication {

    // Main driver method
    public static void main(String[] args)
    {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

### 2. Annotation @SpringBootConfiguration

Cho biết một class cung cấp cấu hình cho ứng dụng Spring Boot. Nó là phiên bản chuyên biệt của `@Configuration` và được tự động bao gồm trong `@SpringBootApplication`.

```java
@SpringBootConfiguration
public class AppConfig {
}
```

### 3. Annotation @EnableAutoConfiguration

Bật cơ chế auto-configuration của Spring Boot, tự động cấu hình bean dựa trên các dependency trên classpath và các thuộc tính của ứng dụng.

```java
@EnableAutoConfiguration
public class AppConfig {
}
```

### 4. Annotation @ComponentScan

Cho Spring biết nơi tìm các component như `@Controller`, `@Service`, `@Repository`, v.v.

```java
@ComponentScan("com.example")
public class AppConfig {
}
```

## Các annotation về Spring Bean

### 1. @Component

Đánh dấu một class là component chung do Spring quản lý. Spring tự động phát hiện và đăng ký nó trong quá trình component scanning.

```java
@Component
public class EmailService {
}
```

### 2. @Service

Dùng ở tầng service để định nghĩa business logic và cải thiện khả năng đọc code.

```java
@Service
public class UserService {
}
```

### 3. @Repository

Dùng ở tầng DAO để làm việc với cơ sở dữ liệu. Tự động chuyển các exception liên quan tới cơ sở dữ liệu thành exception của Spring.

```java
@Repository
public class UserRepository {
}
```

### 4. @Configuration

Cho biết một class chứa cấu hình Spring và các định nghĩa bean. Đóng vai trò thay thế cho cấu hình dựa trên XML.

```java
@Configuration

public class AppConfig {

}
```

### 5. @Bean

Dùng để khai báo tường minh một Spring bean bên trong class cấu hình. Cho toàn quyền kiểm soát việc tạo bean và vòng đời của nó.

```java
@Configuration
public class AppConfig {
@Bean
public RestTemplate restTemplate() {
return new RestTemplate();
}
}
```

## Các annotation về Dependency Injection

### 1. @Autowired

Tự động inject các dependency cần thiết vào một class. Loại bỏ việc phải tự tạo đối tượng.

```java
@Autowired
private UserService userService;
```

### 2. @Qualifier

Chỉ định bean nào sẽ được inject khi có nhiều bean cùng kiểu.

```java
@Autowired
@Qualifier("emailService")
private NotificationService service;
```

### 3. @Primary

Đánh dấu một bean là lựa chọn mặc định trong số nhiều ứng viên. Được dùng khi không có `@Qualifier` nào được chỉ định tường minh.

```java
@Primary
@Component
public class SmsService implements NotificationService {
}
```

## Các annotation về Web và REST API

### 1. @RestController

Dùng để tạo RESTful web service và tự động trả dữ liệu dưới dạng JSON hoặc XML.

```java
@RestController
public class HelloController {
}
```

### 2. @RequestMapping

Ánh xạ HTTP request tới class hoặc method của controller. Định nghĩa đường dẫn URL gốc để xử lý request.

```java
@RequestMapping("/api")
public class ApiController {
}
```

### 3. Các annotation HTTP method

| Annotation | HTTP Method | Giải thích |
| --- | --- | --- |
| `@GetMapping` | GET | Lấy dữ liệu từ server |
| `@PostMapping` | POST | Gửi dữ liệu lên server |
| `@PutMapping` | PUT | Cập nhật dữ liệu đã có |
| `@DeleteMapping` | DELETE | Xóa dữ liệu |

**Ví dụ**

```java
@GetMapping("/users")
public List<User> getUsers() {
return userService.getAllUsers();
}
```

### 4. @PathVariable

Lấy giá trị từ đường dẫn URI và gắn chúng vào tham số của method.

```java
@GetMapping("/users/{id}")
public User getUser(@PathVariable int id) {
return userService.getUser(id);
}
```

### 5. @RequestParam

Đọc query parameter từ URL của request. Dùng cho các đầu vào tùy chọn hoặc để lọc.

```java
@GetMapping("/search")
public String search(@RequestParam String keyword) {
return keyword;
}
```

### 6. @RequestBody

Gắn body của HTTP request vào một đối tượng Java. Thường dùng với request POST và PUT.

```java
@PostMapping("/users")
public User saveUser(@RequestBody User user) {
return userService.save(user);
}
```

## Các annotation về cấu hình và thuộc tính

### 1. @Value

Inject từng giá trị thuộc tính riêng lẻ từ `application.properties` hoặc `application.yml`.

```java
@Value("${server.port}")
private String port;
```

### 2. @ConfigurationProperties

Gắn một nhóm thuộc tính cấu hình liên quan vào một POJO theo cách an toàn kiểu (type-safe).

```java
@ConfigurationProperties(prefix = "app")
public class AppConfig {
private String name;
}
```

> *Ghi chú của người dịch: class có `@ConfigurationProperties` cần có setter (hoặc constructor binding) và phải được đăng ký thành bean, ví dụ bằng `@Component` hoặc `@EnableConfigurationProperties(AppConfig.class)` / `@ConfigurationPropertiesScan`; chỉ riêng annotation này thì giá trị chưa được gắn vào.*

## Các annotation về validation

Các annotation validation đảm bảo dữ liệu đầu vào đúng đắn.

- `@NotNull` - giá trị trường không được là null
- `@NotBlank` - chuỗi phải chứa ít nhất một ký tự không phải khoảng trắng
- `@Email` - kiểm tra định dạng email
- `@Size` - giới hạn độ dài hoặc kích thước của trường

**Ví dụ**

```java
public class User {
@NotBlank
private String username;
@Email
private String email;
}
```

## Các annotation về xử lý exception

### 1. @ExceptionHandler

Xử lý các exception cụ thể bên trong một controller. Cho phép trả response lỗi tùy chỉnh cho exception.

```java
@ExceptionHandler(Exception.class)
public String handleException() {
return "Error occurred";
}
```

### 2. @ControllerAdvice

Cung cấp cơ chế xử lý exception toàn cục cho mọi controller. Tập trung logic xử lý lỗi vào một chỗ.

```java
@ControllerAdvice
public class GlobalExceptionHandler {
}
```

## Các annotation về JPA và cơ sở dữ liệu

| Annotation | Mục đích |
| --- | --- |
| `@Entity` | Đánh dấu class là một JPA entity |
| `@Table` | Chỉ định ánh xạ bảng |
| `@Id` | Khai báo khóa chính |
| `@GeneratedValue` | Tự động sinh giá trị khóa chính |
| `@Column` | Ánh xạ trường của class tới cột của bảng |
