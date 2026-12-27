# Vòng đời Bean trong Java Spring

> Nguồn: https://www.geeksforgeeks.org/java/bean-life-cycle-in-java-spring/

Vòng đời Spring Bean (Spring Bean Life Cycle) mô tả các giai đoạn mà một bean trải qua bên trong [Spring IoC container](06-03-spring-ioc-container.md), từ lúc được tạo instance cho tới khi bị hủy.

- Hỗ trợ khởi tạo và dọn dẹp tùy chỉnh thông qua các lifecycle callback.
- Việc thực thi callback hủy (destruction callback) phụ thuộc vào scope của bean.

## Vòng đời Spring Bean

Spring xử lý bean qua nhiều giai đoạn trước khi đưa chúng cho ứng dụng sử dụng.

![container_started](https://media.geeksforgeeks.org/wp-content/uploads/20260227122521018332/container_started.webp)
*Vòng đời Spring Bean*

Các giai đoạn chính trong vòng đời của một singleton bean điển hình là:

- **Khởi tạo container:** Spring nạp configuration metadata, đăng ký các bean definition và chuẩn bị các thành phần hạ tầng.
- **Tạo instance bean:** Spring tạo bean bằng constructor hoặc factory method. Các dependency qua constructor được cung cấp ở giai đoạn này.
- **Dependency Injection:** các dependency qua setter và field được gán sau khi tạo instance.
- **Xử lý trước khởi tạo (pre-initialization):** Spring gọi các callback `BeanPostProcessor` phù hợp trước khi khởi tạo.
- **Khởi tạo (initialization):** các lifecycle callback như `@PostConstruct`, `afterPropertiesSet()` và các method khởi tạo tùy chỉnh được thực thi.
- **Xử lý sau khởi tạo (post-initialization):** bean được xử lý thêm, có thể bao gồm việc tạo proxy.
- **Bean sẵn sàng sử dụng:** ứng dụng có thể truy cập bean và thực thi các method nghiệp vụ của nó.
- **Hủy (destruction):** các destruction callback đã đăng ký được thực thi khi container hủy singleton được quản lý, thường là lúc context tắt (shutdown).

> **Lưu ý:** việc thực thi một method nghiệp vụ không kích hoạt việc hủy bean.

## Các cách cài đặt vòng đời Bean trong Spring

Spring cung cấp ba cơ chế thường dùng để định nghĩa callback khởi tạo và hủy.

| Cách làm | Khởi tạo | Hủy |
| --- | --- | --- |
| Cấu hình XML | `init-method` | `destroy-method` |
| Interface của Spring | `InitializingBean` | `DisposableBean` |
| Annotation | `@PostConstruct` | `@PreDestroy` |

## Thiết lập project

**Điều kiện tiên quyết**

- JDK 17 trở lên (khuyến nghị Java 21 cho ví dụ này).
- Maven.
- IntelliJ IDEA hoặc Eclipse IDE.
- Spring Framework 7.1.0.

### Bước 1: Tạo Maven project

Tạo một Maven project với cấu trúc sau:

![Screenshot-2026-12-03-095842](https://media.geeksforgeeks.org/wp-content/uploads/20261203100230835669/Screenshot-2026-12-03-095842.png)

### Bước 2: Thêm dependency

Thêm các dependency Spring Context và Jakarta Annotation vào `pom.xml`.

**pom.xml**

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
         http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>SpringBeanLifecycle</artifactId>
    <version>1.0</version>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>7.1.0</version>
        </dependency>

        <dependency>
            <groupId>jakarta.annotation</groupId>
            <artifactId>jakarta.annotation-api</artifactId>
            <version>3.0.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.14.1</version>
            </plugin>
        </plugins>
    </build>

</project>
```

## Cài đặt vòng đời Bean

### 1. Dùng cấu hình XML

Các method khởi tạo và hủy tùy chỉnh có thể được đăng ký bằng các thuộc tính `init-method` và `destroy-method` trong file cấu hình XML của Spring.

**XmlBean.java**

```java
package com.example;

public class XmlBean{

    public void init(){
        System.out.println("XML bean initialized");
    }

    public void execute(){
        System.out.println("XML bean is ready for use");
    }

    public void destroy(){
        System.out.println("XML bean destroyed");
    }
}
```

Các method `init()` và `destroy()` là các method Java bình thường. Spring gọi chúng theo cấu hình bean trong XML.

### 2. Dùng interface của Spring

Spring cung cấp các interface `InitializingBean` và `DisposableBean` để định nghĩa lifecycle callback.

- `afterPropertiesSet()`: thực thi sau khi các dependency đã được gán.
- `destroy()`: thực thi khi bean được quản lý bị hủy.

**InterfaceBean.java**

```java
package com.example;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.DisposableBean;

public class InterfaceBean
        implements InitializingBean, DisposableBean {

    @Override
    public void afterPropertiesSet() {
        System.out.println("Interface bean initialized");
    }

    public void execute() {
        System.out.println("Interface bean is ready for use");
    }

    @Override
    public void destroy() {
        System.out.println("Interface bean destroyed");
    }
}
```

Spring tự động nhận ra các lifecycle interface đã được implement. Vì vậy không cần khai báo tường minh tên method khởi tạo và hủy trong cấu hình XML.

### 3. Dùng annotation

Spring hỗ trợ lifecycle callback dựa trên annotation thông qua Jakarta Annotation API.

- `@PostConstruct`: thực thi sau khi tạo instance bean và inject dependency.
- `@PreDestroy`: thực thi trước khi bean được quản lý bị hủy.

**AnnotationBean.java**

```java
package com.example;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

public class AnnotationBean {

    @PostConstruct
    public void init() {
        System.out.println("Annotation bean initialized");
    }

    public void execute() {
        System.out.println("Annotation bean is ready for use");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Annotation bean destroyed");
    }
}
```

Các annotation này yêu cầu bật xử lý annotation (annotation processing) trong Spring container.

Callback dựa trên annotation thường được ưu tiên hơn các lifecycle interface riêng của Spring vì chúng giảm sự phụ thuộc vào API của Spring.

### Cấu hình Spring Bean

Tạo `spring.xml` trong thư mục `src/main/resources` và đăng ký cả ba bean.

**spring.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>

<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd
       http://www.springframework.org/schema/context
       https://www.springframework.org/schema/context/spring-context.xsd">

    <!-- Enable annotation processing -->
    <context:annotation-config/>

    <!-- XML-based lifecycle -->
    <bean id="xmlBean"
          class="com.example.XmlBean"
          init-method="init"
          destroy-method="destroy"/>

    <!-- Interface-based lifecycle -->
    <bean id="interfaceBean"
          class="com.example.InterfaceBean"/>

    <!-- Annotation-based lifecycle -->
    <bean id="annotationBean"
          class="com.example.AnnotationBean"/>

</beans>
```

**Giải thích:**

- `init-method` và `destroy-method` đăng ký các lifecycle callback tùy chỉnh.
- Các lifecycle interface được nhận ra tự động.
- `<context:annotation-config/>` đăng ký hạ tầng xử lý annotation, bao gồm `CommonAnnotationBeanPostProcessor`, thành phần xử lý `@PostConstruct` và `@PreDestroy`.

### Tạo class Main

Nạp cấu hình Spring, lấy các bean và thực thi các method nghiệp vụ của chúng.

**Client.java**

```java
package com.example;

import org.springframework.context.support.ClassPathXmlApplicationContext;

public class Client {

    public static void main(String[] args) {

        try (ClassPathXmlApplicationContext context =
                new ClassPathXmlApplicationContext("spring.xml")) {

            context.getBean(XmlBean.class).execute();

            context.getBean(InterfaceBean.class).execute();

            context.getBean(AnnotationBean.class).execute();

            System.out.println("Closing Spring container");
        }
    }
}
```

Câu lệnh try-with-resources tự động đóng application context, kích hoạt các destruction callback đã đăng ký.

### Chạy ứng dụng

Reload các Maven dependency và chạy `Client.java` dưới dạng Java application.

**Kết quả**

![Screenshot-2026-12-03-100147](https://media.geeksforgeeks.org/wp-content/uploads/20261203100231064308/Screenshot-2026-12-03-100147.png)

**Giải thích:** Spring khởi tạo ba singleton bean khi container khởi động. Các method nghiệp vụ của chúng được thực thi sau đó, và các destruction callback chạy khi context đóng.

## Những điểm quan trọng về vòng đời Bean

- Singleton bean thường nhận destruction callback khi application context của chúng đóng.
- Prototype bean nhận callback khởi tạo, nhưng Spring không tự động gọi destruction callback của chúng.
- Khi cùng một bean được cấu hình nhiều cơ chế khởi tạo khác nhau, `@PostConstruct` chạy trước, tiếp theo là `afterPropertiesSet()` rồi đến method khởi tạo tùy chỉnh.
- Thứ tự hủy tương ứng là `@PreDestroy`, `DisposableBean.destroy()` rồi đến method hủy tùy chỉnh.
