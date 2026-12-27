# Phụ thuộc vòng (Circular Dependencies) trong Spring

> Nguồn: [Baeldung – Circular Dependencies in Spring](https://www.baeldung.com/circular-dependencies-in-spring) (cập nhật lần cuối: 11/05/2024)

## 1. Phụ thuộc vòng là gì?

**Phụ thuộc vòng (circular dependency)** xảy ra khi bean A phụ thuộc vào bean B, và bean B **cũng phụ thuộc vào bean A**:

```text
Bean A → Bean B → Bean A
```

Tất nhiên, vòng có thể gồm nhiều bean hơn:

```text
Bean A → Bean B → Bean C → Bean D → Bean E → Bean A
```

Đọc thêm:
- [Spring Dependency Injection Series](https://www.baeldung.com/spring-dependency-injection) – tìm hiểu Dependency Injection với Spring.
- [Guice vs Spring – Dependency Injection](https://www.baeldung.com/guice-spring-dependency-injection) – điểm giống và khác nhau giữa Guice và Spring trong DI.
- [Injecting Spring Beans into Unmanaged Objects](https://www.baeldung.com/spring-inject-bean-into-unmanaged-objects) – cách inject Spring bean vào một đối tượng thông thường.

## 2. Điều gì xảy ra trong Spring

Khi Spring context nạp tất cả bean, nó cố tạo các bean **theo thứ tự cần thiết** để chúng hoạt động đầy đủ.

Giả sử ta **không có** phụ thuộc vòng, mà có dạng như sau:

```text
Bean A → Bean B → Bean C
```

Spring sẽ tạo bean C, rồi tạo bean B (và inject bean C vào), rồi tạo bean A (và inject bean B vào).

Nhưng với phụ thuộc vòng, Spring **không thể quyết định bean nào nên được tạo trước** vì chúng phụ thuộc lẫn nhau. Trong những trường hợp này, Spring sẽ ném **`BeanCurrentlyInCreationException`** khi nạp context.

Điều này có thể xảy ra trong Spring khi dùng **constructor injection**. Nếu dùng các kiểu injection khác, ta sẽ không gặp vấn đề này, vì dependency sẽ được inject khi cần chứ không phải lúc nạp context.

> *(Ghi chú người dịch – quan trọng: **từ Spring Boot 2.6, phụ thuộc vòng bị cấm theo mặc định**, kể cả khi dùng setter/field injection. Khi đó ứng dụng sẽ báo lỗi lúc khởi động. Muốn cho phép lại (không khuyến khích), phải đặt `spring.main.allow-circular-references=true`. Vì vậy một số cách "workaround" ở mục 4 có thể **không chạy** trên Spring Boot mới nếu không bật cấu hình này – riêng `@Lazy` thì vẫn dùng được vì nó inject proxy.)*

## 3. Ví dụ nhanh

Hãy định nghĩa hai bean phụ thuộc lẫn nhau (qua constructor injection):

```java
@Component
public class CircularDependencyA {

    private CircularDependencyB circB;

    @Autowired
    public CircularDependencyA(CircularDependencyB circB) {
        this.circB = circB;
    }
}
```

```java
@Component
public class CircularDependencyB {

    private CircularDependencyA circA;

    @Autowired
    public CircularDependencyB(CircularDependencyA circA) {
        this.circA = circA;
    }
}
```

Giờ ta có thể viết một class Configuration cho test (gọi là `TestConfig`), chỉ định base package để quét component.

Giả sử các bean được định nghĩa trong package `"com.baeldung.circulardependency"`:

```java
@Configuration
@ComponentScan(basePackages = { "com.baeldung.circulardependency" })
public class TestConfig {
}
```

Cuối cùng, ta viết một JUnit test để kiểm tra phụ thuộc vòng.

Test có thể **để trống**, vì phụ thuộc vòng sẽ được phát hiện **ngay khi nạp context**:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = { TestConfig.class })
public class CircularDependencyIntegrationTest {

    @Test
    public void givenCircularDependency_whenConstructorInjection_thenItFails() {
        // Empty test; we just want the context to load
    }
}
```

Nếu chạy test này, ta sẽ nhận được exception:

```text
BeanCurrentlyInCreationException: Error creating bean with name 'circularDependencyA':
Requested bean is currently in creation: Is there an unresolvable circular reference?
```

## 4. Các cách khắc phục

Giờ ta sẽ xem một số cách phổ biến nhất để xử lý vấn đề này.

### 4.1. Thiết kế lại

Khi có phụ thuộc vòng, **nhiều khả năng ta đang có vấn đề thiết kế** và các trách nhiệm chưa được tách bạch tốt. Ta nên cố gắng **thiết kế lại các component** cho đúng, sao cho phân cấp của chúng hợp lý và không cần đến phụ thuộc vòng.

Tuy nhiên, có nhiều lý do khiến ta không thể thiết kế lại, ví dụ: code cũ (legacy), code đã được kiểm thử và không thể sửa, không đủ thời gian hay nguồn lực để thiết kế lại toàn bộ, v.v. Nếu không thể thiết kế lại các component, ta có thể thử một số cách "chữa cháy" (workaround).

### 4.2. Dùng `@Lazy`

Một cách đơn giản để phá vòng là **bảo Spring khởi tạo lười (lazy) một trong các bean**. Thay vì khởi tạo đầy đủ bean, nó sẽ **tạo một proxy để inject vào bean kia**. Bean được inject chỉ thực sự được tạo đầy đủ **khi lần đầu cần đến**.

Để thử với code của ta, hãy sửa `CircularDependencyA`:

```java
@Component
public class CircularDependencyA {

    private CircularDependencyB circB;

    @Autowired
    public CircularDependencyA(@Lazy CircularDependencyB circB) {
        this.circB = circB;
    }
}
```

Nếu chạy test bây giờ, ta sẽ thấy lần này lỗi không xảy ra nữa.

### 4.3. Dùng Setter/Field Injection

Một trong những cách phổ biến nhất, và cũng là cách **tài liệu Spring gợi ý**, là dùng **setter injection**.

Nói đơn giản, ta có thể giải quyết vấn đề bằng cách **thay đổi cách wire các bean** – dùng setter injection (hoặc field injection) thay vì constructor injection. Bằng cách này, Spring tạo ra các bean, nhưng dependency chưa được inject cho đến khi cần.

Hãy sửa các class để dùng setter injection và thêm một field khác (`message`) vào `CircularDependencyB` để có thể viết unit test đúng nghĩa:

```java
@Component
public class CircularDependencyA {

    private CircularDependencyB circB;

    @Autowired
    public void setCircB(@Lazy CircularDependencyB circB) {
        this.circB = circB;
    }

    public CircularDependencyB getCircB() {
        return circB;
    }
}
```

```java
@Component
public class CircularDependencyB {

    private CircularDependencyA circA;

    private String message = "Hi!";

    @Autowired
    public void setCircA(@Lazy CircularDependencyA circA) {
        this.circA = circA;
    }

    public String getMessage() {
        return message;
    }
}
```

Giờ ta cần sửa unit test một chút:

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = { TestConfig.class })
public class CircularDependencyIntegrationTest {

    @Autowired
    ApplicationContext context;

    @Bean
    public CircularDependencyA getCircularDependencyA() {
        return new CircularDependencyA();
    }

    @Bean
    public CircularDependencyB getCircularDependencyB() {
        return new CircularDependencyB();
    }

    @Test
    public void givenCircularDependency_whenSetterInjection_thenItWorks() {
        CircularDependencyA circA = context.getBean(CircularDependencyA.class);

        Assert.assertEquals("Hi!", circA.getCircB().getMessage());
    }
}
```

Hãy xem kỹ hơn các annotation này.

`@Bean` cho Spring biết rằng các method này phải được dùng để lấy implementation của các bean cần inject. Còn với annotation `@Test`, test sẽ lấy bean `CircularDependencyA` từ context và kiểm tra rằng `CircularDependencyB` của nó đã được inject đúng, bằng cách kiểm tra giá trị property `message`.

> *(Ghi chú người dịch: các method `@Bean` đặt trong class test – vốn **không phải** class `@Configuration` được nạp – thực tế **không được Spring dùng**; các bean ở đây đến từ component scan của `TestConfig`. Có thể bỏ hai method này mà test vẫn chạy như nhau.)*

Ngoài ra, ta đã dùng annotation `@Lazy` **kết hợp với setter injection**. Bằng cách gắn `@Lazy` lên tham số của setter method, ta bảo Spring khởi tạo lười các bean phụ thuộc. Khởi tạo lười nghĩa là Spring **chỉ tạo và inject bean khi cần**, thay vì khởi tạo ngay lúc khởi động.

Cách này **phá vỡ hiệu quả chuỗi phụ thuộc vòng**, vì mỗi bean sẽ được khởi tạo khi lần đầu được truy cập, tránh mọi xung đột khi khởi tạo. Bằng cách trì hoãn việc khởi tạo các bean gắn `@Lazy`, ta đảm bảo Spring có thể xử lý phụ thuộc vòng một cách êm đẹp mà không gặp vấn đề lúc runtime.

### 4.4. Dùng `@PostConstruct`

Một cách khác để phá vòng là inject một dependency bằng `@Autowired` trên một trong các bean, rồi dùng một method gắn **`@PostConstruct`** để thiết lập dependency còn lại.

Các bean có thể có code như sau:

```java
@Component
public class CircularDependencyA {

    @Autowired
    private CircularDependencyB circB;

    @PostConstruct
    public void init() {
        circB.setCircA(this);
    }

    public CircularDependencyB getCircB() {
        return circB;
    }
}
```

```java
@Component
public class CircularDependencyB {

    private CircularDependencyA circA;
	
    private String message = "Hi!";

    public void setCircA(CircularDependencyA circA) {
        this.circA = circA;
    }
	
    public String getMessage() {
        return message;
    }
}
```

Và ta có thể chạy lại test trước đó, để kiểm tra rằng exception phụ thuộc vòng vẫn không bị ném ra và các dependency được inject đúng.

> *(Ghi chú người dịch: ở cách này, `B` không còn `@Autowired` tới `A` nữa – Spring chỉ thấy quan hệ một chiều A → B, nên **không còn phụ thuộc vòng** trong mắt Spring. Liên kết B → A được tự gán bằng tay trong `@PostConstruct`.)*

### 4.5. Implement `ApplicationContextAware` và `InitializingBean`

Nếu một trong các bean implement **`ApplicationContextAware`**, bean đó có quyền truy cập Spring context và có thể **tự lấy bean kia từ đó**.

Bằng cách implement **`InitializingBean`**, ta chỉ ra rằng bean này cần thực hiện một số hành động **sau khi tất cả property của nó đã được thiết lập**. Trong trường hợp này, ta muốn tự gán dependency bằng tay.

Đây là code của các bean:

```java
@Component
public class CircularDependencyA implements ApplicationContextAware, InitializingBean {

    private CircularDependencyB circB;

    private ApplicationContext context;

    public CircularDependencyB getCircB() {
        return circB;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        circB = context.getBean(CircularDependencyB.class);
    }

    @Override
    public void setApplicationContext(final ApplicationContext ctx) throws BeansException {
        context = ctx;
    }
}
```

```java
@Component
public class CircularDependencyB {

    private CircularDependencyA circA;

    private String message = "Hi!";

    @Autowired
    public void setCircA(CircularDependencyA circA) {
        this.circA = circA;
    }

    public String getMessage() {
        return message;
    }
}
```

Một lần nữa, ta có thể chạy test trước đó và thấy exception không bị ném ra, test hoạt động như mong đợi.

## 5. Kết luận

Có nhiều cách để xử lý phụ thuộc vòng trong Spring.

Trước hết, ta nên **cân nhắc thiết kế lại các bean** để không cần đến phụ thuộc vòng. Lý do là phụ thuộc vòng thường là **triệu chứng của một thiết kế có thể cải thiện**.

Nhưng nếu thực sự cần phụ thuộc vòng trong project, ta có thể làm theo một số cách khắc phục được gợi ý ở đây.

Cách được ưu tiên là dùng **setter injection**. Nhưng cũng có các lựa chọn khác, nhìn chung dựa trên việc **ngăn Spring tự quản lý việc khởi tạo và inject bean**, và tự làm việc đó bằng các chiến lược khác nhau.

Xem thêm: `1 - Basics/5 - Why Is Field Injection Not Recommended.md` (mục 5.2) và `2 - Annotations/1 - Spring Core Annotations.md` (mục `@Lazy`).

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
