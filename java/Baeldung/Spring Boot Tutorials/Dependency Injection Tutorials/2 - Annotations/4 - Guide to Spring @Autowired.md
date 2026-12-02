# Hướng dẫn về `@Autowired` trong Spring

> Nguồn: [Baeldung – Guide to Spring @Autowired](https://www.baeldung.com/spring-autowire) (cập nhật lần cuối: 15/02/2024)

## 1. Tổng quan

**Từ Spring 2.5**, framework giới thiệu **Dependency Injection dựa trên annotation**. Annotation chính của tính năng này là **`@Autowired`**. Nó cho phép Spring **phân giải và inject các bean cộng tác** vào bean của ta.

Đọc thêm:
- [Spring Component Scanning](https://www.baeldung.com/spring-component-scanning) – cơ chế đằng sau component scanning của Spring và cách tùy chỉnh nó. *(Bản dịch: `1 - Basics/3 - Spring Component Scanning.md`)*
- [Intro to Inversion of Control and Dependency Injection with Spring](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring) – giới thiệu nhanh về IoC và DI, kèm minh họa đơn giản với Spring. *(Bản dịch: `1 - Basics/1 - Intro to Inversion of Control and Dependency Injection with Spring.md`)*

Trong bài này, trước hết ta sẽ xem cách **bật autowiring** và các cách khác nhau để autowire bean. Sau đó, ta sẽ bàn về cách **giải quyết xung đột bean bằng `@Qualifier`**, cũng như các tình huống exception có thể xảy ra.

## 2. Bật annotation `@Autowired`

Spring hỗ trợ **dependency injection tự động**. Nói cách khác, bằng cách khai báo tất cả dependency của bean trong file cấu hình Spring, Spring container có thể **tự động wire quan hệ giữa các bean cộng tác**. Điều này gọi là **Spring bean autowiring**.

Để dùng cấu hình dựa trên Java trong ứng dụng, hãy bật injection dựa trên annotation để nạp cấu hình Spring:

```java
@Configuration
@ComponentScan("com.baeldung.autowire.sample")
public class AppConfig {}
```

Ngoài ra, thẻ **`<context:annotation-config>`** chủ yếu được dùng để kích hoạt các annotation dependency injection trong **file XML** của Spring.

Hơn nữa, Spring Boot giới thiệu annotation **`@SpringBootApplication`**. Annotation duy nhất này **tương đương với việc dùng `@Configuration`, `@EnableAutoConfiguration` và `@ComponentScan`**.

Hãy dùng annotation này trong class chính của ứng dụng:

```java
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
```

Kết quả là khi chạy ứng dụng Spring Boot này, nó sẽ **tự động quét các component trong package hiện tại và các package con**. Nhờ đó, các component được đăng ký vào Application Context của Spring, và ta có thể inject bean bằng `@Autowired`.

## 3. Sử dụng `@Autowired`

Sau khi bật annotation injection, ta có thể dùng autowiring trên **property (field)**, **setter** và **constructor**.

### 3.1. `@Autowired` trên Property

Hãy xem cách gắn `@Autowired` lên một property. Cách này **loại bỏ nhu cầu viết getter và setter**.

Đầu tiên, định nghĩa bean `fooFormatter`:

```java
@Component("fooFormatter")
public class FooFormatter {
    public String format() {
        return "foo";
    }
}
```

Sau đó, ta inject bean này vào bean `FooService` bằng cách gắn `@Autowired` lên khai báo field:

```java
@Component
public class FooService {  
    @Autowired
    private FooFormatter fooFormatter;
}
```

Kết quả là Spring inject `fooFormatter` khi `FooService` được tạo.

### 3.2. `@Autowired` trên Setter

Giờ hãy thử gắn `@Autowired` lên một setter method.

Trong ví dụ sau, setter method được gọi với instance của `FooFormatter` khi `FooService` được tạo:

```java
public class FooService {
    private FooFormatter fooFormatter;
    @Autowired
    public void setFormatter(FooFormatter fooFormatter) {
        this.fooFormatter = fooFormatter;
    }
}
```

### 3.3. `@Autowired` trên Constructor

Cuối cùng, hãy dùng `@Autowired` trên constructor.

Ta sẽ thấy một instance của `FooFormatter` được Spring inject làm **tham số của constructor** `FooService`:

```java
public class FooService {
    private FooFormatter fooFormatter;
    @Autowired
    public FooService(FooFormatter fooFormatter) {
        this.fooFormatter = fooFormatter;
    }
}
```

## 4. `@Autowired` và các dependency tùy chọn

Khi một bean đang được tạo, các dependency `@Autowired` **phải có sẵn**. Nếu Spring không phân giải được bean nào để wire, nó sẽ **ném exception**.

Do đó, Spring container **không khởi động thành công**, với exception có dạng:

```text
Caused by: org.springframework.beans.factory.NoSuchBeanDefinitionException: 
No qualifying bean of type [com.autowire.sample.FooDAO] found for dependency: 
expected at least 1 bean which qualifies as autowire candidate for this dependency. 
Dependency annotations: 
{@org.springframework.beans.factory.annotation.Autowired(required=true)}
```

Để khắc phục, ta cần khai báo một bean có kiểu được yêu cầu:

```java
public class FooService {
    @Autowired(required = false)
    private FooDAO dataAccessor; 
}
```

> *(Ghi chú người dịch: câu và đoạn code trên trong bài gốc không khớp nhau. Có **hai cách** xử lý lỗi này: (1) khai báo một bean kiểu `FooDAO` để Spring có cái mà inject; hoặc (2) – như đoạn code minh họa – đánh dấu dependency là **tùy chọn** bằng `@Autowired(required = false)`, khi đó nếu không có bean thì field giữ giá trị `null` và context vẫn khởi động được.)*

## 5. Phân giải nhập nhằng khi Autowire

Mặc định, **Spring phân giải `@Autowired` theo kiểu (by type)**. Nếu container có **nhiều hơn một bean cùng kiểu**, framework sẽ ném một exception nghiêm trọng (fatal).

Để giải quyết xung đột này, ta cần **chỉ rõ cho Spring** bean nào muốn inject.

### 5.1. Autowire bằng `@Qualifier`

Ví dụ, hãy xem cách dùng annotation `@Qualifier` để chỉ định bean cần dùng.

Đầu tiên, định nghĩa 2 bean kiểu `Formatter`:

```java
@Component("fooFormatter")
public class FooFormatter implements Formatter {
    public String format() {
        return "foo";
    }
}
```

```java
@Component("barFormatter")
public class BarFormatter implements Formatter {
    public String format() {
        return "bar";
    }
}
```

Giờ hãy thử inject một bean `Formatter` vào class `FooService`:

```java
public class FooService {
    @Autowired
    private Formatter formatter;
}
```

Trong ví dụ này, Spring container có **hai implementation cụ thể** của `Formatter`. Kết quả là Spring sẽ ném **`NoUniqueBeanDefinitionException`** khi tạo `FooService`:

```text
Caused by: org.springframework.beans.factory.NoUniqueBeanDefinitionException: 
No qualifying bean of type [com.autowire.sample.Formatter] is defined: 
expected single matching bean but found 2: barFormatter,fooFormatter
```

Ta có thể tránh lỗi này bằng cách **thu hẹp implementation** bằng annotation `@Qualifier`:

```java
public class FooService {
    @Autowired
    @Qualifier("fooFormatter")
    private Formatter formatter;
}
```

Khi có nhiều bean cùng kiểu, **nên dùng `@Qualifier`** để tránh nhập nhằng.

Lưu ý rằng **giá trị của `@Qualifier` khớp với tên được khai báo trong annotation `@Component`** của implementation `FooFormatter`.

### 5.2. Autowire bằng Qualifier tùy chỉnh

Spring cũng cho phép ta **tạo annotation `@Qualifier` tùy chỉnh** của riêng mình. Để làm vậy, ta gắn annotation `@Qualifier` vào định nghĩa annotation mới:

```java
@Qualifier
@Target({
  ElementType.FIELD, ElementType.METHOD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface FormatterType {  
    String value();
}
```

Sau đó ta dùng `FormatterType` trên các implementation khác nhau để chỉ định giá trị tùy chỉnh:

```java
@FormatterType("Foo")
@Component
public class FooFormatter implements Formatter {
    public String format() {
        return "foo";
    }
}
```

```java
@FormatterType("Bar")
@Component
public class BarFormatter implements Formatter {
    public String format() {
        return "bar";
    }
}
```

Cuối cùng, annotation Qualifier tùy chỉnh đã sẵn sàng để dùng cho autowiring:

```java
@Component
public class FooService {  
    @Autowired
    @FormatterType("Foo")
    private Formatter formatter;
}
```

Giá trị chỉ định trong meta-annotation **`@Target`** giới hạn **những vị trí được phép gắn qualifier**, trong ví dụ này là field, method, type và parameter.

### 5.3. Autowire theo tên

**Spring dùng tên bean làm giá trị qualifier mặc định.** Nó sẽ kiểm tra container và tìm bean có **tên trùng khớp chính xác với tên property** để autowire.

Vì vậy, trong ví dụ của ta, Spring khớp tên property `fooFormatter` với implementation `FooFormatter`. Do đó, nó inject đúng implementation này khi tạo `FooService`:

```java
public class FooService {
    @Autowired
    private Formatter fooFormatter;
}
```

## 6. Kết luận

Trong bài này, chúng ta đã tìm hiểu autowiring và các cách sử dụng khác nhau. Chúng ta cũng đã xem cách giải quyết **hai exception autowiring phổ biến**: do **thiếu bean** hoặc do **inject bean nhập nhằng**.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
