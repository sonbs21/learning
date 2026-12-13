# Các annotation trong Spring Framework

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-framework-annotations/

Annotation của Spring Framework được dùng để đơn giản hóa việc cấu hình và giảm nhu cầu dùng XML trong Spring Framework. Chúng giúp code dễ đọc hơn và giúp lập trình viên nhanh chóng khai báo các component cùng hành vi của chúng.

- Các annotation phổ biến gồm `@Component`, `@Autowired`, `@Service` và `@Repository`
- Cho phép dependency injection và cấu hình bean tự động
- Tăng tốc độ phát triển nhờ giảm cấu hình rườm rà (boilerplate)

## Các loại annotation trong Spring Framework

![Spring-Framework-Annotations](https://media.geeksforgeeks.org/wp-content/uploads/20250304162520299120/Spring-Framework-Annotations.webp)
*Các annotation của Spring Framework*

### Spring Core Annotation

Nằm trong `org.springframework.beans.factory.annotation` và `org.springframework.context.annotation`.

![Spring-Core-Annotations_](https://media.geeksforgeeks.org/wp-content/uploads/20250304162701670925/Spring-Core-Annotations_.webp)
*Các Spring core annotation*

### Các annotation liên quan tới Dependency Injection (DI)

- **@Autowired:** tự động inject dependency qua field, constructor hoặc setter.
- **@Qualifier:** chỉ định bean nào sẽ được inject khi có nhiều bean cùng kiểu.
- **@Primary:** đánh dấu một bean là mặc định khi có nhiều ứng viên.
- **@Bean:** khai báo tường minh một bean trong class cấu hình.
- **@Scope:** khai báo scope của bean (`singleton`, `prototype`, …).
- **@Value:** inject giá trị từ file properties.
- **@Lazy:** hoãn việc khởi tạo bean cho tới lần dùng đầu tiên.
- **@Required:** đánh dấu một thuộc tính là bắt buộc cho dependency injection.
- **@Lookup:** dùng cho method injection để trả về các bean có scope prototype.

### Các annotation cấu hình context

- **@Profile:** chỉ kích hoạt một bean hoặc component dưới một profile cụ thể.
- **@Import:** import thêm các class cấu hình.
- **@ImportResource:** nạp các file cấu hình XML.
- **@PropertySource:** chỉ định vị trí file properties.

### Spring Web Annotation

- **@Controller:** đánh dấu một class là MVC controller
- **@RequestMapping:** ánh xạ HTTP request tới các method xử lý (handler method)
- **@RequestBody:** gắn (bind) body của request vào một đối tượng Java
- **@ResponseBody:** gửi giá trị trả về của method làm HTTP response
- **@PathVariable:** lấy giá trị từ URI
- **@RequestParam:** lấy query parameter từ URL
- **@RestController:** kết hợp `@Controller` và `@ResponseBody` cho REST API
- **@ExceptionHandler:** xử lý exception trong các method của controller
- **@ResponseStatus:** khai báo HTTP status cho response
- **@ModelAttribute:** gắn tham số method hoặc giá trị trả về vào model
- **@CrossOrigin:** bật CORS cho controller hoặc các endpoint cụ thể

**Ví dụ:**

```java
@RestController
@RequestMapping("/api")
class DemoController {
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello GeeksForGeeks";
    }
}
```

### Spring Boot Annotation

Nằm trong `org.springframework.boot.autoconfigure` và các package liên quan.

- **@SpringBootApplication:** kết hợp `@Configuration`, `@EnableAutoConfiguration` và `@ComponentScan`.
- **@EnableAutoConfiguration:** bật cấu hình tự động dựa trên các dependency.
- **@ConditionalOnClass / @ConditionalOnMissingBean:** đăng ký bean có điều kiện.
- **@ConfigurationProperties:** ánh xạ các thuộc tính cấu hình bên ngoài vào POJO.

### Spring Scheduling Annotation

Nằm trong `org.springframework.scheduling.annotation`.

- **@EnableScheduling:** bật tính năng lập lịch.
- **@Scheduled:** lập lịch thực thi một tác vụ.
- **@EnableAsync:** bật thực thi method bất đồng bộ.
- **@Async:** thực thi method bất đồng bộ.

**Ví dụ:**

```java
@EnableScheduling
class SchedulerConfig {
    @Scheduled(fixedRate = 5000)
    void printTime() {
        System.out.println(LocalTime.now());
    }
}
```

### Spring Data Annotation

Spring Data annotation cung cấp một lớp trừu tượng trên các công nghệ lưu trữ dữ liệu. Một số annotation thường dùng trong nhóm này:

- **@Transactional:** đánh dấu một method hoặc class là có transaction.
- **@Id:** đánh dấu một field trong class model là khóa chính.

### Spring Data / Persistence annotation

Dùng cho việc lưu trữ (persistence) và quản lý transaction.

- **@Transactional:** khai báo phạm vi (boundary) của transaction.
- **@Id:** đánh dấu một field là khóa chính.
- **@Query:** khai báo câu truy vấn tùy chỉnh cho repository.
- **@Procedure:** gọi stored procedure.
- **@Modifying:** đánh dấu các truy vấn làm thay đổi dữ liệu.
- **@Lock:** chỉ định cơ chế khóa (locking).
- **@EnableJpaRepositories:** bật JPA repository.

Dành riêng cho MongoDB:

- **@Document:** đánh dấu một class là document của MongoDB.
- **@Field:** ánh xạ các field của document tới field của class.

**Ví dụ:**

```java
@Entity
class Student {
    @Id
    private Long id;
    private String name;
}
```

## Spring Bean & Stereotype Annotation

Dùng cho việc quét component (component scanning) và định nghĩa bean.

![_Types-of-Stereotype-annotations](https://media.geeksforgeeks.org/wp-content/uploads/20250304162918852006/_Types-of-Stereotype-annotations.webp)
*Các stereotype annotation*

- **@Component:** annotation chung cho mọi bean do Spring quản lý.
- **@Service:** cho biết đây là class thuộc tầng service.
- **@Repository:** đánh dấu các class DAO hoặc repository.
- **@Controller:** đánh dấu các controller thuộc tầng hiển thị (presentation).
- **@Configuration:** cho biết đây là class cấu hình.
- **@ComponentScan:** khai báo các package gốc để quét các component có annotation.

**Ví dụ:**

```java
@Service
public class UserService {}

@Repository
public class UserRepository {}

@Controller
public class UserController {}
```
