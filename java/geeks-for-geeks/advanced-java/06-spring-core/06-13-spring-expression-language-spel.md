# Spring Expression Language (SpEL)

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-expression-languagespel/

Spring Expression Language (SpEL) là một ngôn ngữ biểu thức do [Spring Framework](06-01-introduction-to-spring-framework.md) cung cấp để truy vấn và thao tác giá trị của đối tượng lúc runtime. Nó có thể được dùng độc lập hoặc bên trong cấu hình Spring bean.

- Hỗ trợ các phép toán số học, quan hệ, logic và điều kiện.
- Cho phép truy cập thuộc tính, method, collection của đối tượng và các bean do Spring quản lý.

## Các tính năng của Spring Expression Language

- Tính toán các biểu thức toán học và logic lúc runtime.
- Truy cập thuộc tính của đối tượng và gọi method.
- Hỗ trợ lọc (filter) và biến đổi (transform) collection.
- Tích hợp với cấu hình Spring dựa trên XML và dựa trên annotation.
- Hỗ trợ biểu thức điều kiện và điều hướng an toàn với null (null-safe navigation).

## Cú pháp SpEL

Spring cung cấp các cú pháp khác nhau để tính biểu thức và lấy giá trị thuộc tính cấu hình.

| Cú pháp | Mô tả | Ví dụ |
| --- | --- | --- |
| `#{expression}` | Tính một biểu thức SpEL trong các ngữ cảnh cấu hình Spring được hỗ trợ. | `#{10 + 20}` |
| `${property}` | Lấy giá trị một thuộc tính từ các nguồn cấu hình. | `${server.port}` |

> **Lưu ý:** `${...}` là cú pháp property placeholder, không phải cú pháp SpEL. Khi tính biểu thức trực tiếp bằng `SpelExpressionParser`, thường không cần các dấu bao `#{...}`.

## Các toán tử của SpEL

SpEL cung cấp các toán tử cho phép tính, so sánh, phép logic và đánh giá điều kiện.

| Loại toán tử | Toán tử | Ví dụ | Kết quả |
| --- | --- | --- | --- |
| Số học | `+`, `-`, `*`, `/`, `%`, `^` | `2 ^ 3` | `8` |
| Quan hệ | `==`, `!=`, `>`, `<`, `>=`, `<=` | `10 > 5` | `true` |
| Logic | `and`, `or`, `not`, `&&`, `\|\|`, `!` | `true and false` | `false` |
| Ba ngôi (ternary) | `? :` | `1 > 0 ? 'Yes' : 'No'` | `Yes` |
| Elvis | `?:` | `null ?: 'Default'` | `Default` |
| Biểu thức chính quy | `matches` | `'123' matches '[0-9]+'` | `true` |
| Điều hướng an toàn (safe navigation) | `?.` | `null?.toString()` | `null` |

Toán tử Elvis cung cấp giá trị mặc định cho giá trị null hoặc chuỗi rỗng, còn toán tử điều hướng an toàn trả về `null` thay vì ném exception khi đối tượng nhận lời gọi (receiver) tương ứng là `null`.

## Cài đặt SpEL trong Spring

SpEL có thể được dùng với cấu hình XML, annotation và tham chiếu Spring bean để tính biểu thức và inject các giá trị tính được vào các đối tượng do Spring quản lý.

**Điều kiện tiên quyết:**

- Java JDK 17 trở lên.
- Maven.
- Spring Framework 6.2.0.
- VS Code, IntelliJ IDEA hoặc Eclipse.

Tạo một Maven project và thêm dependency sau vào file `pom.xml`.

```xml
<dependency>
 <groupId>org.springframework</groupId>
 <artifactId>spring-context</artifactId>
 <version>6.2.0</version>
</dependency>
```

### 1. Dùng SpEL với cấu hình XML

Cấu hình XML của Spring cho phép đặt biểu thức SpEL bên trong giá trị property của bean và constructor argument.

**Bước 1: Tạo cấu trúc project**

Tạo các file sau trong Maven project.

```
spel-xml-demo/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           ├── Person.java
        │           └── Main.java
        └── resources/
            └── beans.xml
```

**Bước 2: Tạo class Person**

Tạo một class Java chứa các thuộc tính sẽ được cấu hình bằng biểu thức SpEL.

**Person.java**

```java
package com.example;

public class Person{

    private String name;
    private int age;

    public void setName(String name){
        this.name = name;
    }

    public void setAge(int age){
        this.age = age;
    }

    public void display(){
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
    }
}
```

**Bước 3: Tạo file cấu hình XML**

Tạo `beans.xml` trong thư mục `src/main/resources`. Khai báo bean `Person` và cấu hình các thuộc tính của nó bằng biểu thức SpEL.

**beans.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>

<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="person" class="com.example.Person">

        <property name="name"
                  value="#{'John'.toUpperCase()}"/>

        <property name="age"
                  value="#{20 + 5}"/>

    </bean>

</beans>
```

**Bước 4: Tạo class Main**

Dùng `ClassPathXmlApplicationContext` để nạp cấu hình XML và lấy bean đã được cấu hình.

**Main.java**

```java
package com.example;

import org.springframework.context.support.ClassPathXmlApplicationContext;

public class Main{

    public static void main(String[] args){

        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("beans.xml")){
                         
            // Retrieve the configured bean
            Person person = context.getBean("person", Person.class);

            person.display();
        }
    }
}
```

**Bước 5: Chạy ứng dụng**

Chạy file `Main.java`.

**Kết quả:**

```
Name: JOHN
Age: 25
```

**Giải thích:**

- `ClassPathXmlApplicationContext` nạp file cấu hình `beans.xml`.
- `#{'John'.toUpperCase()}` cho kết quả `JOHN`.
- `#{20 + 5}` cho kết quả `25`.
- Spring inject các giá trị đã tính vào bean `Person` thông qua các method setter của nó.

### 2. Dùng SpEL với annotation

[Annotation @Value](https://www.geeksforgeeks.org/springboot/spring-value-annotation-with-example/) cho phép tính các biểu thức SpEL và inject kết quả của chúng vào các component do Spring quản lý.

- Loại bỏ nhu cầu cấu hình thuộc tính bằng XML.
- Hỗ trợ inject dựa trên biểu thức vào field, method và tham số constructor.

**Bước 1: Tạo cấu trúc project**

```
spel-annotation-demo/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── example/
                    ├── Employee.java
                    ├── AppConfig.java
                    └── Main.java
```

Dùng dependency `spring-context` đã khai báo trong phần điều kiện tiên quyết.

**Bước 2: Tạo class Employee**

Định nghĩa component `Employee` và dùng `@Value` để inject kết quả của các biểu thức SpEL.

**Employee.java**

```java
package com.example;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Employee{

    @Value("#{'John'.toUpperCase()}")
    private String name;

    @Value("#{10000 * 2}")
    private int salary;

    public String getName(){
        return name;
    }

    public int getSalary(){
        return salary;
    }
}
```

**Bước 3: Tạo class cấu hình**

Dùng `@Configuration` và `@ComponentScan` để bật cấu hình dựa trên Java và tìm các Spring component.

**AppConfig.java**

```java
package com.example;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.example")
public class AppConfig {
}
```

**Bước 4: Tạo class Main**

Dùng `AnnotationConfigApplicationContext` để khởi tạo Spring container và lấy bean `Employee`.

**Main.java**

```java
package com.example;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main{

    public static void main(String[] args){

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)){

            // Retrieve the Employee bean
            Employee employee = context.getBean(Employee.class);

            System.out.println("Name: " + employee.getName());
            System.out.println("Salary: " + employee.getSalary());
        }
    }
}
```

**Bước 5: Chạy ứng dụng**

Chạy file `Main.java`.

**Kết quả:**

```
Name: JOHN
Salary: 20000
```

**Giải thích:**

- `@Component` xác định `Employee` là component do Spring quản lý.
- `@ComponentScan` tìm và đăng ký component đó.
- `@Value` tính các biểu thức trong lúc khởi tạo bean.
- Các giá trị đã tính được inject vào các field `name` và `salary`.

### 3. Truy cập Spring Bean bằng SpEL

SpEL cho phép một bean do Spring quản lý tham chiếu tới một bean khác bằng tên đã đăng ký của nó. Nó có thể truy cập thuộc tính và gọi method của bean được tham chiếu.

**Cú pháp:**

```java
@Value("#{@beanName.propertyName}")
```

Ở đây, `@beanName` tham chiếu tới một Spring bean đã đăng ký, và `propertyName` chỉ định thuộc tính cần truy cập.

**Bước 1: Tạo cấu trúc project**

```
spel-bean-demo/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── example/
                    ├── MyBean.java
                    ├── Demo.java
                    ├── AppConfig.java
                    └── Main.java
```

Dùng cùng dependency `spring-context`.

**Bước 2: Tạo class MyBean**

Tạo một Spring component chứa một thuộc tính mà bean khác sẽ truy cập.

**MyBean.java**

```java
package com.example;

import org.springframework.stereotype.Component;

@Component("myBean")
public class MyBean{

    private String value = "Spring SpEL";

    public String getValue(){
        return value;
    }
}
```

**Bước 3: Tạo class Demo**

Dùng một biểu thức SpEL bên trong `@Value` để truy cập thuộc tính `value` của `myBean`.

**Demo.java**

```java
package com.example;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Demo{

    @Value("#{@myBean.value}")
    private String val;

    public String getVal(){
        return val;
    }
}
```

**Bước 4: Tạo class cấu hình**

Bật component scanning để đăng ký cả `MyBean` và `Demo` với Spring container.

**AppConfig.java**

```java
package com.example;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.example")
public class AppConfig{
}
```

**Bước 5: Tạo class Main**

Khởi tạo application context và lấy bean `Demo`.

**Main.java**

```java
package com.example;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main{

    public static void main(String[] args){

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)){

            // Retrieve the Demo bean
            Demo demo = context.getBean(Demo.class);

            System.out.println(demo.getVal());
        }
    }
}
```

**Bước 6: Chạy ứng dụng**

Chạy file `Main.java`.

**Kết quả:**

```
Spring SpEL
```

**Giải thích:**

- `@Component("myBean")` đăng ký component với tên `myBean`.
- `@myBean` tham chiếu tới bean đã đăng ký bên trong biểu thức SpEL.
- `.value` truy cập thuộc tính thông qua method getter của nó.
- Kết quả đã tính được inject vào field `val` của component `Demo`.

## Ưu điểm của SpEL

- Hỗ trợ tính biểu thức một cách động.
- Đơn giản hóa việc inject giá trị tính toán trong lúc cấu hình bean.
- Cho phép truy cập thuộc tính, method và collection của bean.
- Tích hợp với cấu hình dựa trên XML và annotation.
- Hỗ trợ biểu thức điều kiện và giá trị mặc định.
