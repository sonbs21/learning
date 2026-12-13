# Tạo Spring Bean theo 3 cách khác nhau

> Nguồn: https://www.geeksforgeeks.org/java/how-to-create-a-spring-bean-in-3-different-ways/

Spring Bean là một đối tượng được Spring IoC container tạo instance, cấu hình và quản lý. Spring cung cấp nhiều cách cấu hình khác nhau để đăng ký bean và quản lý dependency của chúng.

- Bean có thể được đăng ký bằng cấu hình XML hoặc cấu hình Java.
- Cấu hình dựa trên annotation cho phép Spring tự động tìm thấy các component.
- Cách cấu hình được chọn quyết định cách bean được khai báo và đăng ký.

## Các cách khai báo Spring Bean

Spring hỗ trợ ba cách thường dùng để khai báo bean:

![different_methods_to_create_a_spring_bean](https://media.geeksforgeeks.org/wp-content/uploads/20260228144635384648/different_methods_to_create_a_spring_bean.webp)
*Các cách khai báo Spring Bean*

- **Cấu hình XML:** khai báo bean và dependency của chúng trong một file XML.
- **Cấu hình dựa trên annotation:** dùng các annotation như `@Component` để xác định class là component do Spring quản lý. `@ComponentScan` cho phép Spring tìm thấy chúng.
- **Cấu hình dựa trên Java:** dùng `@Configuration` và `@Bean` để đăng ký đối tượng thông qua các method Java.

## Thiết lập project cho cả ba ví dụ

Các ví dụ sau dùng chung class `UserService` và Maven project. Chỉ có cơ chế đăng ký bean và cấu hình Spring là khác nhau.

**Điều kiện tiên quyết**

- JDK 17 trở lên.
- Maven 3.6.3 trở lên.
- Eclipse hoặc IntelliJ IDEA.

Spring Framework 7.1.0 hỗ trợ JDK 17 trở lên.

### Bước 1: Tạo Maven project

Tạo cấu trúc project như sau:

```
SpringBeans/
│
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           ├── UserService.java
        │           ├── AppConfig.java
        │           └── MainApp.java
        │
        └── resources/
            └── beans.xml
```

### Bước 2: Thêm Spring dependency

Thêm dependency `spring-context` vào `pom.xml`. Nó cung cấp container và các class cấu hình cần cho cả ba ví dụ.

**pom.xml**

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>SpringBeans</artifactId>
    <version>1.0</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>7.1.0</version>
        </dependency>
    </dependencies>

</project>
```

### Bước 3: Tạo class Bean

Tạo một class Java đơn giản tên `UserService`. Nó chứa business logic sẽ được Spring quản lý.

**UserService.java**

```java
package com.example;

public class UserService{

    public void showMessage(){
        System.out.println("Hello from UserService!");
    }
}
```

## 1. Dùng cấu hình XML

Cấu hình dựa trên XML khai báo Spring bean trong một file XML. IoC container đọc các bean definition và tạo các đối tượng tương ứng.

**Ưu điểm:**

- Giữ cấu hình bean tách biệt khỏi các class Java.
- Cho phép thay đổi bean definition mà không cần sửa source code Java.

**Bước 1: Tạo file cấu hình XML**

Tạo `beans.xml` trong `src/main/resources` và khai báo bean bằng phần tử `bean`.

**beans.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>

<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="userService"
          class="com.example.UserService"/>

</beans>
```

**Bước 2: Nạp Spring container**

Dùng `ClassPathXmlApplicationContext` để nạp cấu hình XML và lấy bean.

```java
package com.example;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class MainApp{

    public static void main(String[] args){

        ApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");

        UserService service = context.getBean("userService", UserService.class);

        service.showMessage();
    }
}
```

**Kết quả:**

```
Hello from UserService!
```

**Giải thích:**

- Spring đọc `beans.xml` từ classpath.
- Nó tạo bean `UserService` bằng class đã khai báo.
- `getBean()` lấy đối tượng được quản lý từ container.

## 2. Dùng cấu hình dựa trên annotation

Cấu hình dựa trên annotation dùng các annotation như `@Component` để xác định các class mà Spring cần quản lý. Annotation `@ComponentScan` chỉ dẫn Spring quét package chỉ định và đăng ký các component tìm được làm bean.

**Ưu điểm:**

- Giảm nhu cầu viết bean definition XML riêng.
- Giữ việc đăng ký component gần với các class Java.
- Hỗ trợ tự động tìm component.

**Bước 1: Đánh dấu class Bean bằng @Component**

Thêm `@Component` vào class `UserService`.

**UserService.java**

```java
package com.example;

import org.springframework.stereotype.Component;

@Component
public class UserService{

    public void showMessage(){
        System.out.println("Hello from UserService!");
    }
}
```

**Bước 2: Tạo class cấu hình**

Dùng `@Configuration` và `@ComponentScan` để cấu hình Spring container.

**AppConfig.java**

```java
package com.example;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.example")
public class AppConfig{

}
```

**Bước 3: Nạp Spring container**

Dùng `AnnotationConfigApplicationContext` để nạp class cấu hình.

```java
package com.example;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class MainApp{

    public static void main(String[] args){

        AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(AppConfig.class);

        UserService service =
            context.getBean(UserService.class);

        service.showMessage();

        context.close();
    }
}
```

**Kết quả:**

```
Hello from UserService!
```

**Giải thích:**

- `@Component` đánh dấu `UserService` là component do Spring quản lý.
- `@ComponentScan` tìm thấy class đó trong package chỉ định.
- `AnnotationConfigApplicationContext` tạo và quản lý bean.

## 3. Dùng cấu hình dựa trên Java

Cấu hình dựa trên Java dùng `@Configuration` và `@Bean` để đăng ký đối tượng vào Spring container.

Khác với component scanning, cách này khai báo tường minh cách một đối tượng được tạo thông qua một method cấu hình.

**Ưu điểm:**

- Khai báo việc tạo bean trực tiếp bằng Java.
- Hỗ trợ tạo bean có điều kiện và theo kiểu lập trình.
- Có kiểm tra cú pháp và kiểu Java lúc biên dịch, dù không phải lỗi cấu hình nào cũng phát hiện được lúc biên dịch.

**Bước 1: Tạo class cấu hình**

Dùng `@Bean` trên một method trả về đối tượng mà Spring sẽ quản lý.

**AppConfig.java**

```java
package com.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig{

    @Bean
    public UserService userService(){
        return new UserService();
    }
}
```

**Bước 2: Nạp Spring container**

Dùng `AnnotationConfigApplicationContext` để đăng ký class cấu hình và lấy bean.

```java
package com.example;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class MainApp{

    public static void main(String[] args){

        AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(AppConfig.class);

        UserService service =
            context.getBean(UserService.class);

        service.showMessage();

        context.close();
    }
}
```

**Kết quả:**

```
Hello from UserService!
```

**Giải thích:**

- `@Configuration` xác định class là nguồn cung cấp bean definition.
- `@Bean` đăng ký đối tượng do `userService()` trả về làm Spring bean.
- Container quản lý đối tượng `UserService` được tạo ra.

## So sánh ba cách cấu hình Spring Bean

| Đặc điểm | Cấu hình XML | Dựa trên annotation | Dựa trên Java |
| --- | --- | --- | --- |
| Cấu hình | File XML | Annotation Java | Class cấu hình Java |
| Cơ chế chính | `<bean>` | `@Component` | `@Bean` |
| Component scanning | Không cần | Dùng `@ComponentScan` | Không cần với các method `@Bean` tường minh |
| Vị trí cấu hình | File XML riêng | Các class Java | Class cấu hình Java |
| Tính linh hoạt | Cấu hình bên ngoài | Tự động tìm component | Tạo bean tường minh và theo kiểu lập trình |
| Trường hợp dùng phổ biến | Ứng dụng cũ (legacy) | Ứng dụng hướng component | Ứng dụng cần định nghĩa bean tường minh |
