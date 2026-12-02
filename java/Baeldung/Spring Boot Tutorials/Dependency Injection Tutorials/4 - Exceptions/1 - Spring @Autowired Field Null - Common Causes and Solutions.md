# Field `@Autowired` bị `null` trong Spring – Nguyên nhân thường gặp và cách khắc phục

> Nguồn: [Baeldung – Spring @Autowired Field Null – Common Causes and Solutions](https://www.baeldung.com/spring-autowired-field-null) (cập nhật lần cuối: 08/01/2024)

## 1. Tổng quan

Trong bài hướng dẫn này, chúng ta sẽ xem các **lỗi thường gặp dẫn đến `NullPointerException` trên một field `@Autowired`**. Ta cũng sẽ giải thích cách khắc phục vấn đề.

## 2. Mô tả vấn đề

Đầu tiên, hãy định nghĩa một Spring component với method `doWork` rỗng:

```java
@Component
public class MyComponent {
    public void doWork() {}
}
```

Sau đó, định nghĩa class service. Ta sẽ dùng khả năng của Spring để **inject một bean `MyComponent` vào service**, để có thể gọi method `doWork` bên trong method của service:

```java
public class MyService {
    
    @Autowired
    MyComponent myComponent;
    
    public String serve() {
        myComponent.doWork();
        return "success";
    }
}
```

Giờ hãy thêm một controller **tự khởi tạo service** và gọi method `serve`:

```java
@Controller
public class MyController {
    
    public String control() {
        MyService userService = new MyService();
        return userService.serve();
    }
}
```

Thoạt nhìn, code có vẻ hoàn toàn ổn. Tuy nhiên, sau khi chạy ứng dụng, gọi method `control` của controller sẽ gây ra exception sau:

```text
java.lang.NullPointerException: null
	at com.baeldung.autowiring.service.MyService.serve(MyService.java:14)
	at com.baeldung.autowiring.controller.MyController.control(MyController.java:12)
```

Chuyện gì đã xảy ra? Khi gọi constructor `MyService` trong controller, ta đã **tạo ra một đối tượng không do Spring quản lý**. Vì **Spring không hề biết** đến sự tồn tại của đối tượng `MyService` này, nó **không thể inject bean `MyComponent`** vào đó. Do đó, instance `MyComponent` bên trong đối tượng `MyService` ta tạo ra sẽ **vẫn là `null`**, gây ra `NullPointerException` khi ta gọi method trên đối tượng này.

## 3. Giải pháp

Để giải quyết vấn đề, ta phải biến instance `MyService` dùng trong controller thành một **bean do Spring quản lý**.

Đầu tiên, hãy bảo Spring tạo một bean cho class `MyService`. Có nhiều cách để làm điều này. Cách dễ nhất là gắn annotation **`@Component`** hoặc bất kỳ annotation dẫn xuất nào của nó lên class `MyService`. Ví dụ:

```java
@Service
public class MyService {
    
    @Autowired
    MyComponent myComponent;
    
    public String serve() {
        myComponent.doWork();
        return "success";
    }
}
```

Một cách khác để đạt cùng mục tiêu là thêm một method **`@Bean`** trong file **`@Configuration`**:

```java
@Configuration
public class MyServiceConfiguration {

    @Bean
    MyService myService() {
        return new MyService();
    }
}
```

Tuy nhiên, **biến `MyService` thành Spring bean là chưa đủ**. Giờ ta phải **autowire nó vào controller**, thay vì gọi `new`. Đây là phiên bản controller đã sửa:

```java
@Controller
public class MyController {
    
    @Autowired
    MyService myService;
    
    public String control() {
        return myService.serve();
    }
}
```

Giờ gọi method `control` sẽ trả về kết quả của method `serve` như mong đợi.

> *(Ghi chú người dịch: một vài nguyên nhân khác cũng hay khiến field `@Autowired` bị `null`:*
> - *field là **`static`** – Spring không inject vào static field (xem `1 - Basics/6 - Injecting a Value in a Static Field in Spring.md`);*
> - *dùng field ngay **trong constructor** – field injection chỉ diễn ra **sau** khi constructor chạy xong (xem `1 - Basics/5 - Why Is Field Injection Not Recommended.md`);*
> - *class nằm **ngoài package được component scan** (xem `1 - Basics/3 - Spring Component Scanning.md`).*
>
> *Dùng **constructor injection** sẽ tránh được phần lớn các lỗi này, vì không thể tạo đối tượng mà thiếu dependency.)*

## 4. Kết luận

Trong bài này, chúng ta đã thấy một lỗi **rất phổ biến** gây ra `NullPointerException` khi ta **vô tình trộn lẫn Spring injection với các đối tượng tự tạo bằng cách gọi constructor**. Ta đã khắc phục bằng cách tránh sự lộn xộn về trách nhiệm này, và biến đối tượng mà ta từng tự quản lý thành một **bean do Spring quản lý**.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
