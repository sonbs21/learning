# Constructor Dependency Injection trong Spring

> Nguồn: [Baeldung – Constructor Dependency Injection in Spring](https://www.baeldung.com/constructor-injection-in-spring) (cập nhật lần cuối: 11/05/2024)

## 1. Giới thiệu

Có thể nói một trong những nguyên lý phát triển quan trọng nhất của thiết kế phần mềm hiện đại là **Dependency Injection (DI)**, và nó nảy sinh khá tự nhiên từ một nguyên lý cực kỳ quan trọng khác: **Modularity (tính module hóa)**.

Bài hướng dẫn ngắn này sẽ tìm hiểu một kỹ thuật DI cụ thể trong Spring gọi là **Constructor-Based Dependency Injection** – nói đơn giản, là ta **truyền các component cần thiết vào một class ngay tại thời điểm khởi tạo** class đó.

Để bắt đầu, ta cần import dependency `spring-boot-starter-web` vào `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

Sau đó ta cần thiết lập một file **Configuration**. File này có thể là một **POJO** hoặc một **file XML**, tùy sở thích.

Đọc thêm:
- [Intro to Inversion of Control and Dependency Injection with Spring](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring) – giới thiệu nhanh về IoC và DI, kèm minh họa đơn giản với Spring Framework. *(Bản dịch: `1 - Intro to Inversion of Control and Dependency Injection with Spring.md`)*
- [Top Spring Framework Interview Questions](https://www.baeldung.com/spring-interview-questions) – các câu hỏi thường gặp về Spring Framework trong phỏng vấn.
- [Wiring in Spring: @Autowired, @Resource and @Inject](https://www.baeldung.com/spring-annotations-resource-inject-autowire) – so sánh các annotation liên quan đến DI: `@Resource`, `@Inject` và `@Autowired`.

## 2. Cấu hình dựa trên Annotation

File cấu hình Java trông giống một đối tượng Java bình thường, chỉ thêm một số annotation:

```java
@Configuration
@ComponentScan("com.baeldung.constructordi")
public class Config {

    @Bean
    public Engine engine() {
        return new Engine("v8", 5);
    }

    @Bean
    public Transmission transmission() {
        return new Transmission("sliding");
    }
}
```

Ở đây ta dùng annotation để báo cho Spring runtime biết rằng class này **cung cấp các định nghĩa bean** (annotation `@Bean`), và rằng cần **quét context trong package** để tìm thêm các bean khác.

> *(Ghi chú người dịch: bài gốc viết package là `com.baeldung.spring`, nhưng trong code là `com.baeldung.constructordi` – package được quét thực tế là cái trong `@ComponentScan`.)*

Tiếp theo, ta định nghĩa class `Car`:

```java
@Component
public class Car {

    @Autowired
    public Car(Engine engine, Transmission transmission) {
        this.engine = engine;
        this.transmission = transmission;
    }
}
```

> *(Ghi chú người dịch: đoạn code được rút gọn như bài gốc – class `Car` thật cần khai báo thêm hai field `engine` và `transmission`.)*

Spring sẽ gặp class `Car` khi quét package, và **khởi tạo instance của nó bằng cách gọi constructor được gắn `@Autowired`**.

Bằng cách gọi các method gắn `@Bean` của class `Config`, ta sẽ có các instance của `Engine` và `Transmission`. Cuối cùng, ta cần khởi động (bootstrap) một `ApplicationContext` dùng cấu hình POJO của mình:

```java
ApplicationContext context = new AnnotationConfigApplicationContext(Config.class);
Car car = context.getBean(Car.class);
```

## 3. Constructor Injection ngầm định (Implicit)

**Class chỉ có một constructor duy nhất thì có thể bỏ annotation `@Autowired`.** Đây là một tiện ích nhỏ nhưng dễ chịu, giúp bớt code rườm rà (boilerplate).

Hơn nữa, cũng **từ Spring 4.3**, ta có thể dùng constructor-based injection trong các class gắn `@Configuration`. Và nếu class đó chỉ có một constructor, ta cũng có thể bỏ `@Autowired`.

## 4. Ưu và nhược điểm

Constructor injection có một vài ưu điểm so với **field injection**.

Lợi ích đầu tiên là **khả năng kiểm thử (testability)**. Giả sử ta sắp viết unit test cho một Spring bean dùng field injection:

```java
public class UserService {
    
    @Autowired 
    private UserRepository userRepository;
}
```

Khi tạo một instance `UserService`, ta **không thể khởi tạo trạng thái `userRepository`**. Cách duy nhất để làm được là dùng **Reflection API**, điều này **phá vỡ hoàn toàn tính đóng gói (encapsulation)**. Hơn nữa, code thu được sẽ kém an toàn hơn so với một lời gọi constructor đơn giản.

Ngoài ra, với field injection, ta **không thể đảm bảo các bất biến ở mức class (class-level invariants)**, nên hoàn toàn có thể tồn tại một instance `UserService` mà `userRepository` chưa được khởi tạo đúng. Vì vậy, ta có thể gặp **`NullPointerException` ngẫu nhiên** ở chỗ này chỗ kia. Thêm nữa, với constructor injection, việc xây dựng các **component bất biến (immutable)** dễ dàng hơn.

Bên cạnh đó, dùng constructor để tạo instance đối tượng là cách **tự nhiên hơn theo quan điểm OOP**.

Mặt khác, **nhược điểm chính** của constructor injection là **dài dòng (verbose)**, đặc biệt khi một bean có khá nhiều dependency. Đôi khi đây lại là "**trong cái rủi có cái may**", vì nó thúc đẩy ta cố gắng giữ số lượng dependency ở mức tối thiểu.

## 5. Kết luận

Bài viết ngắn này đã trình bày những điều cơ bản về Constructor-Based Dependency Injection trong Spring Framework.

> *(Ghi chú người dịch: bài gốc nói "hai cách khác nhau" – POJO và XML như mục 1 đề cập – nhưng phiên bản hiện tại của bài chỉ còn ví dụ cấu hình bằng annotation.)*

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
