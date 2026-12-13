# Spring – Dependency Injection kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-dependency-injection-with-example/

Spring Dependency Injection (DI) là một khái niệm nền tảng trong [Spring Framework](06-01-introduction-to-spring-framework.md), cho phép đối tượng nhận các dependency của nó từ một nguồn bên ngoài thay vì tự tạo chúng bên trong.

- Giảm liên kết chặt giữa các thành phần của ứng dụng.
- Hỗ trợ inject qua constructor, setter và field.
- Đơn giản hóa việc kiểm thử, bảo trì và thay thế dependency.

![file](https://media.geeksforgeeks.org/wp-content/uploads/20260430123859420053/file.webp)

Trong sơ đồ trên:

- IoC (Inversion of Control) Container chịu trách nhiệm tạo và quản lý các đối tượng (gọi là Bean).
- Bean 1 và Bean 2 được container tạo ra thay vì được tạo instance thủ công.
- Nếu Bean 1 phụ thuộc vào Bean 2, container tự động inject Bean 2 vào Bean 1 (đây chính là Dependency Injection).
- Cấu hình cho quá trình này được định nghĩa bằng XML hoặc Java Annotation.

## Vì sao cần Dependency Injection

Không có DI, một class có thể tự tạo trực tiếp các dependency của nó, khiến việc thay thế hoặc kiểm thử chúng một cách độc lập trở nên khó khăn.

DI giải quyết các vấn đề sau:

- **Liên kết chặt (Tight Coupling):** tách class phụ thuộc khỏi các implementation cụ thể.
- **Khó kiểm thử:** cho phép cung cấp dependency giả (mock) hoặc dependency thay thế khi kiểm thử.
- **Khó bảo trì:** giúp thay thế dependency dễ dàng hơn mà không phải sửa class phụ thuộc.
- **Hạn chế tái sử dụng:** cho phép cùng một class làm việc với nhiều implementation khác nhau của một interface.

## Các loại Dependency Injection trong Spring

Spring chủ yếu hỗ trợ ba loại dependency injection:

- Constructor Injection
- Setter Injection
- Field Injection

Constructor injection thường được ưu tiên cho các dependency bắt buộc, còn setter injection hữu ích cho các dependency tùy chọn. Field injection cũng được hỗ trợ nhưng nhìn chung kém phù hợp cho unit test.

### 1. Constructor Dependency Injection

Constructor Injection cung cấp dependency thông qua constructor của class. Spring gọi constructor và cung cấp bean cần thiết khi tạo đối tượng phụ thuộc.

- Phù hợp cho dependency bắt buộc.
- Hỗ trợ field `final` và giúp tạo đối tượng có đủ các dependency bắt buộc.
- Không cần `@Autowired` khi class chỉ có một constructor.

### 2. Setter Dependency Injection

[Setter Injection](https://www.geeksforgeeks.org/advance-java/spring-dependency-injection-by-setter-method/) cung cấp dependency thông qua các method setter sau khi đối tượng đã được tạo.

- Hữu ích cho dependency tùy chọn hoặc có thể thay đổi.
- Có thể cấu hình bằng `@Autowired` hoặc cấu hình XML.
- Không cần `@Autowired` khi XML đã khai báo tường minh việc inject thuộc tính.

### 3. Field Dependency Injection

Field Injection cung cấp dependency trực tiếp vào các field của class bằng annotation `@Autowired`.

```java
@Autowired
private IEngine engine;
```

Nó cần ít code hơn nhưng khiến việc unit test trực tiếp và quản lý dependency khó khăn hơn. Constructor injection thường được ưu tiên hơn.

## Các bước tạo project Spring Dependency Injection

Ví dụ sau minh họa cả constructor injection và setter injection, dùng chung các class `Vehicle` và `IEngine`.

**Điều kiện tiên quyết**

- Đã cài Java JDK (8 trở lên)
- [Eclipse IDE](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/) hoặc [IntelliJ IDEA](https://www.geeksforgeeks.org/installation-guide/how-to-install-intellij-idea-on-windows/)
- Maven (tùy chọn, để quản lý dependency)
- Các thư viện Spring Framework (hoặc dùng Maven/Gradle)

![Process Flow](https://media.geeksforgeeks.org/wp-content/uploads/20190418110409/Spring-Dpendency-Injection.png)

### Bước 1: Tạo Java project

- IntelliJ: New Project -> Java -> Add SDK -> Finish

### Bước 2: Thêm Spring dependency

Thêm dependency Spring context vào `pom.xml`:

```xml
<!-- REQUIRED for ApplicationContext and DI container -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>5.3.30</version>
</dependency>
```

> **Lưu ý:** các class `ApplicationContext` và `ClassPathXmlApplicationContext` dùng trong `MainApp.java` thuộc module `spring-context`. Nếu thiếu dependency này, bạn sẽ gặp lỗi như:
> `"package org.springframework.context does not exist"`
> Hãy đảm bảo đã thêm dependency `spring-context` và reload Maven project.

### Bước 3: Tạo interface và các class

Tạo interface và các class để định nghĩa hành vi của engine và dependency của vehicle.

**1. Tạo một interface (IEngine.java)**

```java
public interface IEngine {
    void start();
}
```

**2. Tạo class implementation (ToyotaEngine.java)**

```java
public class ToyotaEngine implements IEngine {
    public void start() {
        System.out.println("Toyota Engine started");
    }
}
```

**3. Tạo class phụ thuộc (Vehicle.java)**

```java
public class Vehicle {
    private IEngine engine;

    // Constructor for Constructor DI
    public Vehicle(IEngine engine) { this.engine = engine; }

    // Setter for Setter DI
    public void setEngine(IEngine engine) { this.engine = engine; }

    public void drive() {
        engine.start();
        System.out.println("Vehicle is moving");
    }
}
```

### Bước 4: Cấu hình Spring Bean

Cấu hình Spring bean bằng XML để bật Dependency Injection cho các đối tượng.

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       http://www.springframework.org/schema/beans/spring-beans.xsd">

    <!-- Engine bean -->
    <bean id="engine" class="ToyotaEngine"/>

    <!-- Vehicle using Constructor DI -->
    <bean id="vehicleConstructor" class="Vehicle">
        <constructor-arg ref="engine"/>
    </bean>

    <!-- Vehicle using Setter DI -->
    <bean id="vehicleSetter" class="Vehicle">
        <property name="engine" ref="engine"/>
    </bean>
</beans>
```

> *Ghi chú của người dịch:*
>
> - *Bài gốc không ghi tên file. Class main bên dưới nạp `applicationContext.xml`, nên hãy lưu file này với tên đó trong `src/main/resources`.*
> - *`xmlns:xsi` chuẩn là `http://www.w3.org/2001/XMLSchema-instance` (http, không phải https).*
> - *Bean `vehicleSetter` không có constructor không tham số nhưng `Vehicle` chỉ có constructor nhận `IEngine`, nên Spring sẽ báo lỗi khi tạo bean này. Muốn chạy được, hãy thêm `public Vehicle() {}` vào `Vehicle`.*

### Bước 5: Viết class Main để kiểm tra DI

Nạp Spring container và lấy các bean để kiểm tra Dependency Injection.

```java
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class MainApp {
    public static void main(String[] args) {
        // Requires spring-context dependency
ApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml");

        Vehicle vehicle1 = (Vehicle) context.getBean("vehicleConstructor");
        vehicle1.drive();

        Vehicle vehicle2 = (Vehicle) context.getBean("vehicleSetter");
        vehicle2.drive();
    }
}
```

### Bước 6: Chạy project

- Lưu tất cả file.
- Chạy `MainApp.java` dưới dạng Java Application.

**Kết quả:**

```
Toyota Engine started
Vehicle is moving
Toyota Engine started
Vehicle is moving
```

**Giải thích:**

- Spring tạo bean `ToyotaEngine`.
- Bean `vehicleConstructor` nhận engine qua constructor của nó.
- Bean `vehicleSetter` nhận cùng engine đó qua method setter.
- Cả hai đối tượng vehicle đều dùng dependency đã được inject khi gọi `drive()`.

Ví dụ này cho thấy Spring quản lý dependency như thế nào mà không cần class `Vehicle` tự tạo đối tượng engine của nó.

## So sánh Setter DI và Constructor DI

Cả hai kỹ thuật đều inject dependency vào một class, nhưng khác nhau ở cách thức và thời điểm cung cấp dependency.

| Khía cạnh | Setter Injection | Constructor Injection |
| --- | --- | --- |
| Cách inject | Method setter | Constructor |
| Thời điểm gán dependency | Sau khi tạo đối tượng | Trong lúc tạo đối tượng |
| Dependency bắt buộc | Phù hợp cho dependency tùy chọn | Phù hợp cho dependency bắt buộc |
| Tính khả biến của đối tượng | Dependency có thể thay đổi qua setter | Có thể làm bất biến bằng field `final` |
| `@Autowired` | Không bắt buộc khi dùng cấu hình XML | Không cần khi chỉ có một constructor |
| Unit test | Phải gọi setter để cung cấp dependency | Có thể cung cấp dependency ngay khi tạo đối tượng |
| Phụ thuộc vòng (circular dependency) | Đôi khi có thể giải quyết được phụ thuộc vòng dựa trên setter | Spring không thể giải quyết phụ thuộc vòng dựa trên constructor |

> **Lưu ý:** constructor injection không tự động làm cho đối tượng trở nên bất biến. Tính bất biến phụ thuộc vào cách định nghĩa các field và method của nó.
