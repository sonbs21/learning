# Giới thiệu về Inversion of Control và Dependency Injection với Spring

> Nguồn: [Baeldung – Intro to Inversion of Control and Dependency Injection with Spring](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring) (cập nhật lần cuối: 04/04/2024)

## 1. Tổng quan

Trong bài này, chúng ta sẽ giới thiệu hai khái niệm **IoC (Inversion of Control – Đảo ngược điều khiển)** và **DI (Dependency Injection – Tiêm phụ thuộc)**, đồng thời xem cách chúng được hiện thực trong Spring Framework.

Đọc thêm:
- [Wiring in Spring: @Autowired, @Resource và @Inject](https://www.baeldung.com/spring-annotations-resource-inject-autowire) – so sánh các annotation liên quan đến dependency injection: `@Resource`, `@Inject` và `@Autowired`.
- [@Component vs @Repository và @Service trong Spring](https://www.baeldung.com/spring-component-repository-service) – sự khác nhau giữa `@Component`, `@Repository`, `@Service` và khi nào dùng từng cái.

## 2. Inversion of Control là gì?

**Inversion of Control** là một nguyên lý trong kỹ thuật phần mềm, theo đó **quyền điều khiển các đối tượng hoặc một phần của chương trình được chuyển giao cho một container hoặc framework**. Chúng ta thường dùng nó nhất trong bối cảnh lập trình hướng đối tượng.

Trái với lập trình truyền thống – nơi code của chúng ta gọi đến thư viện – IoC cho phép framework nắm quyền điều khiển luồng chạy của chương trình và **gọi ngược lại code của chúng ta**. Để làm được điều này, framework sử dụng các lớp trừu tượng (abstraction) có sẵn hành vi bổ sung. Nếu muốn thêm hành vi riêng, ta cần kế thừa các class của framework hoặc "cắm" (plug in) class của mình vào.

Ưu điểm của kiến trúc này:

- tách rời (decouple) việc thực thi một tác vụ khỏi phần hiện thực của nó
- dễ dàng chuyển đổi giữa các implementation khác nhau
- chương trình có tính module hóa cao hơn
- dễ kiểm thử hơn nhờ cô lập từng component hoặc mock các dependency của nó, và cho phép các component giao tiếp với nhau qua các "hợp đồng" (contract/interface)

Có thể đạt được Inversion of Control qua nhiều cơ chế như: design pattern **Strategy**, pattern **Service Locator**, pattern **Factory**, và **Dependency Injection (DI)**.

Tiếp theo, chúng ta sẽ tìm hiểu DI.

## 3. Dependency Injection là gì?

**Dependency injection** là một pattern dùng để hiện thực IoC, trong đó **thứ được "đảo ngược" quyền điều khiển chính là việc thiết lập các dependency của một đối tượng**.

Việc kết nối các đối tượng với nhau, hay "tiêm" (inject) đối tượng này vào đối tượng khác, được thực hiện bởi một **bộ lắp ráp (assembler)** chứ không phải bởi chính các đối tượng đó.

Đây là cách tạo dependency cho một đối tượng theo kiểu lập trình truyền thống:

```java
public class Store {
    private Item item;

    public Store() {
        item = new ItemImpl1();
    }
}
```

Ở ví dụ trên, ta phải tự khởi tạo một implementation của interface `Item` ngay bên trong class `Store`.

Dùng DI, ta có thể viết lại ví dụ mà **không cần chỉ định implementation cụ thể** của `Item`:

```java
public class Store {
    private Item item;
    public Store(Item item) {
        this.item = item;
    }
}
```

Ở các phần sau, ta sẽ xem cách cung cấp implementation của `Item` thông qua **metadata** (siêu dữ liệu cấu hình).

Cả IoC và DI đều là khái niệm đơn giản, nhưng chúng ảnh hưởng sâu sắc tới cách ta tổ chức hệ thống, nên rất đáng để hiểu thật kỹ.

## 4. Spring IoC Container

IoC container là đặc điểm chung của các framework hiện thực IoC.

Trong Spring, interface **`ApplicationContext`** đại diện cho IoC container. Spring container chịu trách nhiệm **khởi tạo, cấu hình và lắp ráp các đối tượng gọi là bean**, cũng như **quản lý vòng đời** của chúng.

Spring cung cấp nhiều implementation của `ApplicationContext`: `AnnotationConfigApplicationContext`, `ClassPathXmlApplicationContext` và `FileSystemXmlApplicationContext` cho ứng dụng standalone, và `WebApplicationContext` cho ứng dụng web.

Để lắp ráp bean, container dùng **configuration metadata**, có thể ở dạng cấu hình XML hoặc annotation.

Đây là một cách khởi tạo container thủ công:

```java
ApplicationContext context
  = new ClassPathXmlApplicationContext("applicationContext.xml");
```

Và đây là ví dụ khởi tạo container thủ công bằng `AnnotationConfigApplicationContext`:

```java
AnnotationConfigApplicationContext annotationContext = new AnnotationConfigApplicationContext();
```

Khi tạo một instance của `AnnotationConfigApplicationContext` và truyền vào một hoặc nhiều configuration class, nó sẽ quét các class này để tìm annotation `@Bean` cùng các annotation liên quan khác. Sau đó nó khởi tạo và quản lý các bean được định nghĩa trong các class đó, thiết lập dependency và quản lý vòng đời của chúng.

Để gán thuộc tính `item` trong ví dụ trên, ta có thể dùng metadata. Container sẽ đọc metadata này và dùng nó để lắp ráp các bean lúc runtime.

Dependency Injection trong Spring có thể thực hiện qua **constructor**, **setter** hoặc **field**.

## 5. Dependency Injection dựa trên Constructor

Với constructor-based DI, container sẽ gọi một constructor có các tham số, mỗi tham số đại diện cho một dependency mà ta muốn thiết lập.

Spring phân giải từng tham số **chủ yếu theo kiểu (type)**, sau đó theo **tên thuộc tính**, và **chỉ số (index)** để phân biệt khi có nhập nhằng. Hãy xem cấu hình một bean và các dependency của nó bằng annotation:

```java
@Configuration
public class AppConfig {

    @Bean
    public Item item1() {
        return new ItemImpl1();
    }

    @Bean
    public Store store() {
        return new Store(item1());
    }
}
```

Annotation `@Configuration` cho biết class này là nguồn định nghĩa bean. Ta cũng có thể có nhiều configuration class.

Ta dùng annotation `@Bean` trên một method để định nghĩa bean. Nếu không chỉ định tên riêng, **tên bean mặc định là tên method**.

Với bean có scope mặc định là **singleton**, Spring sẽ kiểm tra xem đã có instance được cache của bean đó chưa, và chỉ tạo mới nếu chưa có. Nếu dùng scope **prototype**, container trả về một instance bean mới cho mỗi lần gọi method.

Một cách khác để cấu hình bean là dùng XML:

```xml
<bean id="item1" class="org.baeldung.store.ItemImpl1" />
<bean id="store" class="org.baeldung.store.Store">
    <constructor-arg type="ItemImpl1" index="0" name="item" ref="item1" />
</bean>
```

## 6. Dependency Injection dựa trên Setter

Với setter-based DI, container sẽ gọi các setter method của class **sau khi** đã gọi constructor không tham số (hoặc static factory method không tham số) để khởi tạo bean. Hãy tạo cấu hình này bằng annotation:

```java
@Bean
public Store store() {
    Store store = new Store();
    store.setItem(item1());
    return store;
}
```

Ta cũng có thể dùng XML cho cùng cấu hình:

```xml
<bean id="store" class="org.baeldung.store.Store">
    <property name="item" ref="item1" />
</bean>
```

Có thể **kết hợp** constructor-based và setter-based injection cho cùng một bean. Tài liệu Spring khuyến nghị dùng **constructor injection cho dependency bắt buộc**, và **setter injection cho dependency tùy chọn**.

## 7. Dependency Injection dựa trên Field

Với field-based DI, ta inject dependency bằng cách đánh dấu chúng với annotation `@Autowired`:

```java
public class Store {
    @Autowired
    private Item item;
}
```

Khi tạo đối tượng `Store`, nếu không có constructor hay setter nào để inject bean `Item`, container sẽ dùng **reflection** để inject `Item` vào `Store`.

Ta cũng có thể làm điều này bằng cấu hình XML.

Cách này trông đơn giản và gọn hơn, nhưng **không được khuyến khích** vì có một số nhược điểm:

- Nó dùng reflection để inject dependency, tốn kém hơn so với constructor-based hay setter-based injection.
- Rất dễ "tiện tay" thêm ngày càng nhiều dependency. Nếu dùng constructor injection, việc constructor có quá nhiều tham số sẽ khiến ta nhận ra class đang làm nhiều hơn một việc – điều có thể vi phạm **Single Responsibility Principle**.

Xem thêm về annotation `@Autowired` trong bài [Wiring In Spring](https://www.baeldung.com/spring-annotations-resource-inject-autowire).

## 8. Autowiring Dependency

**Wiring** cho phép Spring container tự động phân giải dependency giữa các bean cộng tác với nhau bằng cách xem xét các bean đã được định nghĩa.

Có bốn chế độ autowiring một bean khi dùng cấu hình XML:

- **`no`**: giá trị mặc định – không dùng autowiring cho bean, ta phải khai báo dependency một cách tường minh.
- **`byName`**: autowiring dựa trên **tên thuộc tính**, Spring sẽ tìm bean có tên trùng với tên thuộc tính cần gán.
- **`byType`**: tương tự `byName` nhưng dựa trên **kiểu của thuộc tính**. Spring sẽ tìm bean có cùng kiểu với thuộc tính. Nếu có **nhiều hơn một bean** cùng kiểu, framework sẽ ném exception.
- **`constructor`**: autowiring dựa trên **tham số constructor**, Spring sẽ tìm các bean có cùng kiểu với các tham số của constructor.

Ví dụ, autowire bean `item` đã định nghĩa ở trên theo kiểu vào bean `store`:

```java
@Bean(autowire = Autowire.BY_TYPE)
public class Store {
    private Item item;
    public setItem(Item item) {
        this.item = item;
    }
}
```

> Lưu ý: thuộc tính `autowire` đã bị **deprecated từ Spring 5.1**.
>
> *(Ghi chú người dịch: đoạn code trên được giữ nguyên như bài gốc; nó mang tính minh họa và không biên dịch được – `@Bean` không đặt trên class, và `setItem` thiếu kiểu trả về `void`.)*

Ta cũng có thể inject bean bằng annotation `@Autowired` để autowire theo kiểu:

```java
public class Store {
    
    @Autowired
    private Item item;
}
```

Nếu có nhiều hơn một bean cùng kiểu, ta dùng annotation **`@Qualifier`** để tham chiếu bean theo tên:

```java
public class Store {
    
    @Autowired
    @Qualifier("item1")
    private Item item;
}
```

Bây giờ autowire bean theo kiểu bằng cấu hình XML:

```xml
<bean id="store" class="org.baeldung.store.Store" autowire="byType"> </bean>
```

Tiếp theo, inject bean tên `item` vào thuộc tính `item` của bean `store` theo tên bằng XML:

```xml
<bean id="item" class="org.baeldung.store.ItemImpl1" />

<bean id="store" class="org.baeldung.store.Store" autowire="byName">
</bean>
```

Ta cũng có thể **ghi đè autowiring** bằng cách khai báo dependency tường minh qua tham số constructor hoặc setter.

## 9. Bean khởi tạo trễ (Lazy Initialized Beans)

Mặc định, container tạo và cấu hình **tất cả singleton bean ngay khi khởi động**. Để tránh điều này, ta dùng thuộc tính `lazy-init` với giá trị `true` trong cấu hình bean:

```xml
<bean id="item1" class="org.baeldung.store.ItemImpl1" lazy-init="true" />
```

Kết quả là bean `item1` chỉ được khởi tạo **khi được yêu cầu lần đầu**, chứ không phải lúc khởi động. Ưu điểm là thời gian khởi động nhanh hơn; đánh đổi là ta sẽ **không phát hiện lỗi cấu hình cho tới khi bean được yêu cầu** – có thể là vài giờ, thậm chí vài ngày sau khi ứng dụng đã chạy.

## 10. Kết luận

Trong bài này, chúng ta đã trình bày khái niệm Inversion of Control và Dependency Injection, kèm ví dụ minh họa trong Spring Framework.

Đọc thêm về các khái niệm này trong các bài viết của Martin Fowler:

- [Inversion of Control Containers and the Dependency Injection pattern](https://martinfowler.com/articles/injection.html)
- [Inversion of Control](https://martinfowler.com/bliki/InversionOfControl.html)

Ngoài ra, có thể tìm hiểu cách Spring hiện thực IoC và DI trong [Spring Framework Reference Documentation](https://docs.spring.io/spring-framework/reference/core/beans.html).
