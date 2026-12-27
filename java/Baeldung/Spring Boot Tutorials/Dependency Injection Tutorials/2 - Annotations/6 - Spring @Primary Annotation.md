# Annotation `@Primary` trong Spring

> Nguồn: [Baeldung – Spring @Primary Annotation](https://www.baeldung.com/spring-primary) (cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Trong bài hướng dẫn ngắn này, chúng ta sẽ bàn về annotation **`@Primary`** của Spring, được giới thiệu từ **phiên bản 3.0** của framework.

Nói đơn giản, ta dùng `@Primary` để **ưu tiên một bean hơn** khi có **nhiều bean cùng kiểu**.

Hãy mô tả vấn đề chi tiết hơn.

## 2. Vì sao cần `@Primary`?

Trong một số trường hợp, ta cần đăng ký **nhiều hơn một bean cùng kiểu**.

Trong ví dụ này, ta có hai bean `JohnEmployee()` và `TonyEmployee()` cùng kiểu `Employee`:

```java
@Configuration
public class Config {

    @Bean
    public Employee JohnEmployee() {
        return new Employee("John");
    }

    @Bean
    public Employee TonyEmployee() {
        return new Employee("Tony");
    }
}
```

Spring sẽ ném **`NoUniqueBeanDefinitionException`** nếu ta chạy ứng dụng.

> *(Ghi chú người dịch: chính xác hơn, exception chỉ xảy ra khi có chỗ **yêu cầu một bean `Employee` theo kiểu** – ví dụ `@Autowired Employee employee` hoặc `context.getBean(Employee.class)`. Chỉ khai báo hai bean cùng kiểu thì context vẫn khởi động bình thường.)*

Để truy cập các bean cùng kiểu, ta thường dùng annotation **`@Qualifier("beanName")`**.

Ta áp dụng nó tại **điểm inject** cùng với `@Autowired`. Trong trường hợp của ta, ta chọn bean ở **giai đoạn cấu hình** nên không áp dụng `@Qualifier` ở đây được. Có thể tìm hiểu thêm về annotation `@Qualifier` [tại đây](https://www.baeldung.com/spring-qualifier-annotation).

Để giải quyết vấn đề này, Spring cung cấp annotation **`@Primary`**.

## 3. Dùng `@Primary` với `@Bean`

Hãy xem class cấu hình:

```java
@Configuration
public class Config {

    @Bean
    public Employee JohnEmployee() {
        return new Employee("John");
    }

    @Bean
    @Primary
    public Employee TonyEmployee() {
        return new Employee("Tony");
    }
}
```

Ta đánh dấu bean `TonyEmployee()` bằng `@Primary`. Spring sẽ **ưu tiên inject** bean `TonyEmployee()` thay vì `JohnEmployee()`.

Giờ hãy khởi động application context và lấy bean `Employee` từ nó:

```java
AnnotationConfigApplicationContext context
  = new AnnotationConfigApplicationContext(Config.class);

Employee employee = context.getBean(Employee.class);
System.out.println(employee);
```

Sau khi chạy ứng dụng:

```text
Employee{name='Tony'}
```

Từ output, ta thấy instance `TonyEmployee()` được **ưu tiên khi autowire**.

## 4. Dùng `@Primary` với `@Component`

Ta có thể dùng `@Primary` **trực tiếp trên bean**. Hãy xem kịch bản sau:

```java
public interface Manager {
    String getManagerName();
}
```

Ta có interface `Manager` và hai bean là class con, `DepartmentManager`:

```java
@Component
public class DepartmentManager implements Manager {
    @Override
    public String getManagerName() {
        return "Department manager";
    }
}
```

Và bean `GeneralManager`:

```java
@Component
@Primary
public class GeneralManager implements Manager {
    @Override
    public String getManagerName() {
        return "General manager";
    }
}
```

Cả hai đều override method `getManagerName()` của interface `Manager`. Lưu ý rằng ta **đánh dấu bean `GeneralManager` bằng `@Primary`**.

Lần này, `@Primary` **chỉ có ý nghĩa khi ta bật component scan**:

```java
@Configuration
@ComponentScan(basePackages="org.baeldung.primary")
public class Config {
}
```

Hãy tạo một service dùng dependency injection để tìm bean phù hợp:

```java
@Service
public class ManagerService {

    @Autowired
    private Manager manager;

    public Manager getManager() {
        return manager;
    }
}
```

Ở đây, **cả hai bean** `DepartmentManager` và `GeneralManager` **đều đủ điều kiện** để autowire.

Vì ta đã đánh dấu bean `GeneralManager` bằng `@Primary`, **nó sẽ được chọn** để inject:

```java
ManagerService service = context.getBean(ManagerService.class);
Manager manager = service.getManager();
System.out.println(manager.getManagerName());
```

Output là **"General manager"**.

## 5. Làm rõ về việc đặt tên bean

Ngoài ra, khi dùng annotation `@Primary`, cần đảm bảo **mỗi tên bean là duy nhất** trong context. Spring dùng **tên method làm tên bean mặc định**. Dù `@Primary` chỉ ra bean nào nên được inject mặc định khi có nhập nhằng, nó **không cho phép nhiều bean trùng tên** trong cùng một class cấu hình.

Để tránh xung đột như vậy, ta cần đảm bảo mỗi method trong class cấu hình có **tên duy nhất**. Hơn nữa, ta có thể **chỉ định tên tường minh** ngay trong annotation `@Bean` bằng thuộc tính `name`:

```java
@Bean(name = "mercedesCar")
public Car car1() {
    return new Car("Mercedes");
}

@Bean(name = "bmwCar")
@Primary
public Car car2() {
    return new Car("BMW");
}
```

Trong trường hợp này, các bean được đặt tên là `mercedesCar` và `bmwCar`, đảm bảo tính duy nhất và tránh xung đột.

## 6. Kết luận

Trong bài này, chúng ta đã tìm hiểu annotation `@Primary` của Spring. Qua các ví dụ code, ta đã thấy vì sao cần `@Primary` và các trường hợp sử dụng nó.

Xem thêm: `5 - Wiring in Spring - @Autowired, @Resource and @Inject.md` và `4 - Guide to Spring @Autowired.md` (phần `@Qualifier`).

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
