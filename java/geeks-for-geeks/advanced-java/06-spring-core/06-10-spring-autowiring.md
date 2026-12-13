# Spring – Autowiring

> Nguồn: https://www.geeksforgeeks.org/java/spring-autowiring/

Spring Autowiring là một tính năng của [Spring Framework](06-01-introduction-to-spring-framework.md) tự động xác định và inject dependency vào các bean do Spring quản lý. Nó đơn giản hóa việc quản lý dependency, giảm cấu hình thủ công và giúp xây dựng ứng dụng có liên kết lỏng.

- Hỗ trợ dependency injection qua constructor, setter và field.
- Tự động giải quyết dependency của bean dựa trên các quy tắc khớp như theo kiểu (type) và theo tên (name).

## Autowiring hoạt động như thế nào?

Spring dùng IoC container để xác định và inject dependency vào bean. Khi một bean cần một đối tượng khác, Spring tìm một bean phù hợp trong container và inject dependency đó.

![frame_1000002563](https://media.geeksforgeeks.org/wp-content/uploads/20261121162411375842/frame_1000002563.webp)

Quá trình autowiring gồm các bước sau:

- Spring quét các package đã cấu hình và đăng ký các bean hợp lệ vào IoC container.
- Container xác định các dependency được khai báo qua constructor, setter hoặc field.
- Spring tìm các bean phù hợp, chủ yếu dựa trên kiểu được yêu cầu.
- Nếu tìm thấy bean phù hợp, Spring inject nó vào class phụ thuộc.
- Bean trở nên sẵn sàng sử dụng sau khi các dependency bắt buộc đã được giải quyết và quá trình khởi tạo hoàn tất.

## Các loại Autowiring trong Spring

Spring cung cấp nhiều chế độ (mode) autowiring khác nhau để kiểm soát cách dependency được inject vào bean. Các chế độ này quyết định Spring tự động giải quyết dependency hay cần cấu hình tường minh.

### 1. no (mặc định)

Chế độ `no` tắt autowiring dựa trên XML. Dependency phải được cấu hình tường minh bằng constructor argument hoặc property reference.

```xml
<bean id="state" class="sample.State"/>

<bean id="city" class="sample.City">
    <property name="state" ref="state"/>
</bean>
```

Ở đây, bean `state` được inject thủ công vào bean `city` bằng thuộc tính `ref`.

### 2. byName

Chế độ `byName` inject dependency bằng cách khớp ID của bean với tên thuộc tính tương ứng.

```xml
<bean id="state" class="sample.State"/>
<bean id="city" class="sample.City" autowire="byName"/>
```

**Điểm chính:**

- Cần có method setter, ví dụ `setState()`.
- Nếu không có bean nào có tên khớp, thuộc tính sẽ không được gán.

### 3. byType

Chế độ `byType` inject dependency bằng cách khớp kiểu của thuộc tính với một bean có kiểu tương thích trong Spring container.

```xml
<bean id="state" class="sample.State"/>
<bean id="city" class="sample.City" autowire="byType"/>
```

**Điểm chính:**

- Dùng injection qua setter mà không cần tên bean khớp.
- Ném exception khi có nhiều bean hợp lệ cùng khớp với một dependency đơn trị (single-valued).

### 4. constructor

Chế độ `constructor` inject dependency qua constructor của class bằng cách lấy các đối số từ các Spring bean có sẵn.

```xml
<bean id="state" class="sample.State"/>
<bean id="city" class="sample.City" autowire="constructor"/>
```

**Điểm chính:**

- Cần một constructor phù hợp nhận dependency đó.
- Báo lỗi khi không giải quyết được các dependency bắt buộc của constructor.

> **Lưu ý:** các phiên bản Spring cũ hỗ trợ thêm chế độ `autodetect`, tự chọn giữa autowiring theo constructor và byType. Chế độ này không còn được hỗ trợ trong các phiên bản Spring hiện đại.

## Ví dụ: Autowiring theo byName

Ví dụ này minh họa cách Spring tự động inject một dependency bằng cách khớp ID của bean với tên thuộc tính, dùng injection qua setter.

### Bước 1: Tạo project

Tạo một Maven project mới trong IntelliJ IDEA với GroupId, ArtifactId và phiên bản Java cần thiết.

- Mở IntelliJ -> New Project
- Chọn Maven
- JDK -> Java 8 hoặc Java 11
- GroupId: sample
- ArtifactId: SpringAutowireDemo
- Nhấn Finish

### Bước 2: Cấu trúc project

Tổ chức project theo các thư mục Maven chuẩn cho file source Java và file tài nguyên.

![Structure](https://media.geeksforgeeks.org/wp-content/uploads/20260108161339992347/Structure.jpg)

### Bước 3: Thêm dependency (pom.xml)

Thêm dependency `spring-context` để bật các tính năng cốt lõi của Spring và dependency injection.

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.30</version>
    </dependency>
</dependencies>
```

### Bước 4: Tạo class State

Tạo một class POJO đơn giản biểu diễn State với các field `private` và các method getter/setter `public`.

**State.java**

```java
package sample;

public class State {

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
```

### Bước 5: Tạo class City (bean phụ thuộc)

Tạo class `City` phụ thuộc vào class `State` và cung cấp một method setter cho autowiring byName.

**City.java**

```java
package sample;

public class City {

    private int id;
    private String name;

    // property name must match bean id
    private State state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // required setter for byName autowiring
    public void setState(State state) {
        this.state = state;
    }

    public void showCityDetails() {
        System.out.println("City Id : " + id);
        System.out.println("City Name : " + name);
        System.out.println("State : " + state.getName());
    }
}
```

### Bước 6: Cấu hình Spring Bean (XML)

Khai báo Spring bean trong `applicationContext.xml` và bật autowiring với chế độ `byName`.

**applicationContext.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       http://www.springframework.org/schema/beans/spring-beans.xsd">

    <!-- State Bean -->
    <bean id="state" class="sample.State">
        <property name="name" value="UP"/>
    </bean>

    <!-- City Bean (byName autowiring) -->
    <bean id="city" class="sample.City" autowire="byName"/>
</beans>
```

### Bước 7: Tạo class Main

Nạp Spring IoC container, lấy bean `City` và gọi các method để kiểm tra dependency injection.

**DemoApplication.java**

```java
package sample;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class DemoApplication {

    public static void main(String[] args) {

        ApplicationContext context =
                new ClassPathXmlApplicationContext("applicationContext.xml");

        City city = context.getBean("city", City.class);

        city.setId(1);
        city.setName("Varanasi");

        city.showCityDetails();
    }
}
```

### Bước 8: Chạy ứng dụng

Chạy class main để thực thi chương trình và quan sát kết quả của dependency đã được inject.

- Chuột phải vào `DemoApplication`
- Nhấn Run

**Kết quả:**

![Out](https://media.geeksforgeeks.org/wp-content/uploads/20260108164332728135/Out.png)
*Kết quả*

## Ưu điểm của Autowiring

- Giảm code rườm rà (boilerplate)
- Cải thiện khả năng đọc hiểu và bảo trì
- Đơn giản hóa việc quản lý dependency

## Hạn chế của Autowiring

- Ít quyền kiểm soát hơn đối với việc inject dependency
- Không phù hợp cho giá trị kiểu nguyên thủy (primitive) và String
- Có thể gây nhập nhằng (ambiguity) khi có nhiều bean cùng tồn tại
