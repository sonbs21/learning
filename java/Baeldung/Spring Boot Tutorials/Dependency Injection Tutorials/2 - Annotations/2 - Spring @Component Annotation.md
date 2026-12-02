# Annotation `@Component` trong Spring

> Nguồn: [Baeldung – Spring @Component Annotation](https://www.baeldung.com/spring-component-annotation) (tác giả: Jordan Simpson, cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài này, chúng ta sẽ xem xét toàn diện annotation **`@Component`** của Spring cùng các chủ đề liên quan. Chúng ta sẽ thấy những cách khác nhau để tích hợp với một số chức năng cốt lõi của Spring và cách tận dụng nhiều lợi ích của nó.

Đọc thêm:
- [Spring Core Annotations](https://www.baeldung.com/spring-core-annotations) – các Spring core annotation thường dùng nhất. *(Bản dịch: `1 - Spring Core Annotations.md`)*
- [Spring Bean Annotations](https://www.baeldung.com/spring-bean-annotations) – cách và khi nào dùng các annotation chuẩn `@Component`, `@Repository`, `@Service` và `@Controller`.
- [Spring Web Annotations](https://www.baeldung.com/spring-mvc-annotations) – các annotation chính để xử lý HTTP request và response trong Spring MVC.

## 2. Spring `ApplicationContext`

Trước khi hiểu giá trị của `@Component`, ta cần hiểu sơ qua về **Spring `ApplicationContext`**.

`ApplicationContext` là **nơi Spring giữ các instance của những đối tượng mà nó xác định là cần quản lý và phân phối tự động**. Các đối tượng này được gọi là **bean**.

Một số tính năng chính của Spring là **quản lý bean** và khả năng **dependency injection**.

Dựa trên nguyên lý **Inversion of Control**, Spring thu thập các instance bean từ ứng dụng của ta và sử dụng chúng vào đúng thời điểm. Ta có thể khai báo các dependency giữa các bean cho Spring biết **mà không cần tự lo việc thiết lập và khởi tạo** các đối tượng đó.

Khả năng dùng các annotation như `@Autowired` để inject các bean do Spring quản lý vào ứng dụng là **động lực chính** giúp tạo ra code mạnh mẽ và dễ mở rộng với Spring.

Vậy làm sao để báo cho Spring biết những bean nào ta muốn nó quản lý? Ta nên tận dụng **cơ chế tự động phát hiện bean** của Spring bằng cách dùng các **stereotype annotation** trên class.

## 3. `@Component`

`@Component` là annotation **cho phép Spring tự động phát hiện các bean tự định nghĩa** của ta.

Nói cách khác, không cần viết bất kỳ code tường minh nào, Spring sẽ:

- Quét ứng dụng để tìm các class được gắn `@Component`
- Khởi tạo chúng và inject mọi dependency được chỉ định vào chúng
- Inject chúng vào bất cứ nơi nào cần

Tuy nhiên, phần lớn developer thích dùng các **stereotype annotation chuyên biệt hơn** để làm việc này.

### 3.1. Các Stereotype Annotation của Spring

Spring cung cấp một vài stereotype annotation chuyên biệt: **`@Controller`**, **`@Service`** và **`@Repository`**. Tất cả đều có **chức năng giống `@Component`**.

Chúng hoạt động giống nhau vì đều là **composed annotation** có `@Component` làm **meta-annotation**. Chúng giống như các **alias của `@Component`**, nhưng mang ý nghĩa và mục đích sử dụng riêng, ngoài chuyện auto-detection hay dependency injection của Spring.

Về lý thuyết, nếu muốn, ta có thể **chỉ dùng `@Component`** cho mọi nhu cầu auto-detection bean. Ngược lại, ta cũng có thể **tự tạo annotation chuyên biệt** của riêng mình có dùng `@Component`.

Tuy nhiên, **các phần khác của Spring tìm kiếm cụ thể những annotation chuyên biệt** của Spring để cung cấp thêm các lợi ích tự động hóa. Vì vậy, phần lớn thời gian ta nên dùng các annotation chuyên biệt đã có sẵn.

Giả sử dự án Spring Boot của ta có ví dụ cho từng trường hợp:

```java
@Controller
public class ControllerExample {
}

@Service
public class ServiceExample {
}

@Repository
public class RepositoryExample {
}

@Component
public class ComponentExample {
}

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface CustomComponent {
}

@CustomComponent
public class CustomComponentExample {
}
```

Ta có thể viết một test chứng minh rằng từng class đều được Spring tự động phát hiện và thêm vào `ApplicationContext`:

```java
@SpringBootTest
@ExtendWith(SpringExtension.class)
public class ComponentUnitTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    public void givenInScopeComponents_whenSearchingInApplicationContext_thenFindThem() {
        assertNotNull(applicationContext.getBean(ControllerExample.class));
        assertNotNull(applicationContext.getBean(ServiceExample.class));
        assertNotNull(applicationContext.getBean(RepositoryExample.class));
        assertNotNull(applicationContext.getBean(ComponentExample.class));
        assertNotNull(applicationContext.getBean(CustomComponentExample.class));
    }
}
```

### 3.2. `@ComponentScan`

Trước khi phụ thuộc hoàn toàn vào `@Component`, ta phải hiểu rằng **nó chỉ là một annotation đơn thuần**. Annotation này có tác dụng **phân biệt bean với các đối tượng khác**, chẳng hạn như domain object.

Tuy nhiên, **Spring dùng annotation `@ComponentScan` để gom chúng vào `ApplicationContext`**.

Nếu viết ứng dụng Spring Boot, cần biết rằng **`@SpringBootApplication` là một composed annotation có bao gồm `@ComponentScan`**. Miễn là class `@SpringBootApplication` nằm ở **gốc (root) của dự án**, nó sẽ mặc định quét mọi `@Component` mà ta định nghĩa.

Nhưng nếu class `@SpringBootApplication` không thể đặt ở gốc dự án, hoặc ta muốn quét các nguồn bên ngoài, ta có thể **cấu hình `@ComponentScan` tường minh** để tìm trong bất kỳ package nào ta chỉ định, miễn là package đó có trên classpath.

Hãy định nghĩa một bean `@Component` nằm ngoài phạm vi quét:

```java
package com.baeldung.component.scannedscope;

@Component
public class ScannedScopeExample {
}
```

Tiếp theo, ta đưa nó vào thông qua chỉ dẫn tường minh trong annotation `@ComponentScan`:

```java
package com.baeldung.component.inscope;

@SpringBootApplication
@ComponentScan({"com.baeldung.component.inscope", "com.baeldung.component.scannedscope"})
public class ComponentApplication {
    //public static void main(String[] args) {...}
}
```

Cuối cùng, ta kiểm tra rằng nó tồn tại:

```java
@Test
public void givenScannedScopeComponent_whenSearchingInApplicationContext_thenFindIt() {
    assertNotNull(applicationContext.getBean(ScannedScopeExample.class));
}
```

Trường hợp này hay xảy ra hơn khi ta muốn quét một **dependency bên ngoài** được đưa vào dự án.

Xem thêm: `1 - Basics/3 - Spring Component Scanning.md`.

### 3.3. Giới hạn của `@Component`

Có một số tình huống ta muốn một đối tượng cụ thể trở thành Spring bean nhưng **không thể dùng `@Component`**.

Hãy định nghĩa một đối tượng gắn `@Component` trong một package **nằm ngoài** dự án:

```java
package com.baeldung.component.outsidescope;

@Component
public class OutsideScopeExample {
}
```

Đây là test chứng minh `ApplicationContext` **không chứa** component bên ngoài này:

```java
@Test
public void givenOutsideScopeComponent_whenSearchingInApplicationContext_thenFail() {
    assertThrows(NoSuchBeanDefinitionException.class, () -> applicationContext.getBean(OutsideScopeExample.class));
}
```

Ngoài ra, có thể ta **không có quyền truy cập mã nguồn** vì nó đến từ bên thứ ba, nên không thể thêm annotation `@Component`. Hoặc có thể ta muốn **dùng có điều kiện** implementation bean này thay vì cái khác, tùy vào môi trường đang chạy. Auto-detection thường là đủ, nhưng khi không đủ, ta có thể dùng **`@Bean`**.

## 4. `@Component` vs `@Bean`

`@Bean` cũng là annotation mà Spring dùng để thu thập bean lúc runtime, nhưng **không dùng ở mức class**. Thay vào đó, ta gắn `@Bean` lên **method**, để Spring lưu **kết quả trả về của method** thành một Spring bean.

Đầu tiên, tạo một POJO không có annotation nào:

```java
public class BeanExample {
}
```

Bên trong class được gắn `@Configuration`, ta tạo một method sinh bean:

```java
@Bean
public BeanExample beanExample() {
    return new BeanExample();
}
```

`BeanExample` có thể là một class nội bộ, hoặc một class bên ngoài. Điều đó không quan trọng, vì ta chỉ cần trả về một instance của nó.

Sau đó ta viết test xác nhận Spring đã nhận bean này:

```java
@Test
public void givenBeanComponents_whenSearchingInApplicationContext_thenFindThem() {
    assertNotNull(applicationContext.getBean(BeanExample.class));
}
```

Cần lưu ý một số hệ quả quan trọng do khác biệt giữa `@Component` và `@Bean`:

- **`@Component` là annotation mức class**, còn **`@Bean` ở mức method**, nên `@Component` chỉ dùng được khi **có thể sửa mã nguồn** của class. `@Bean` thì luôn dùng được, nhưng dài dòng hơn.
- `@Component` tương thích với **auto-detection** của Spring, còn `@Bean` đòi hỏi **khởi tạo class thủ công**.
- Dùng `@Bean` sẽ **tách rời việc khởi tạo bean khỏi định nghĩa class** của nó. Đó là lý do ta có thể dùng nó để biến **class của bên thứ ba** thành Spring bean. Điều này cũng có nghĩa là ta có thể **thêm logic để quyết định** dùng instance nào trong số nhiều lựa chọn khả dĩ cho một bean.

## 5. Kết luận

Chúng ta vừa tìm hiểu annotation `@Component` của Spring và các chủ đề liên quan. Đầu tiên, ta đã bàn về các stereotype annotation của Spring – thực chất chỉ là **các phiên bản chuyên biệt của `@Component`**.

Sau đó ta biết rằng **`@Component` không làm được gì cả nếu `@ComponentScan` không tìm thấy nó**.

Cuối cùng, vì không thể dùng `@Component` trên những class mà ta không có mã nguồn, ta đã học cách dùng annotation **`@Bean`** để thay thế.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
