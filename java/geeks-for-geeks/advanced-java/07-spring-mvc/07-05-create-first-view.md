# Cách tạo View đầu tiên trong Spring MVC

> Nguồn: https://www.geeksforgeeks.org/advance-java/how-to-create-your-first-view-in-spring-mvc/

[Spring MVC](07-18-spring-mvc-complete-tutorial.md) là một Web MVC Framework để xây dựng ứng dụng web. Tạo view đầu tiên trong Spring MVC gồm việc thiết lập một controller xử lý request và trả về một tên view, tên này được ánh xạ tới một template (như JSP hoặc Thymeleaf). Framework dùng View Resolver để kết nối response của controller với trang giao diện thực tế.

- Method controller trả về tên view, tên này được phân giải thành template giao diện (JSP/Thymeleaf)
- Cấu hình View Resolver quyết định cách tên view được ánh xạ tới file thực tế

### Điều kiện tiên quyết

- Eclipse IDE/STS hoặc IntelliJ IDEA
- JDK 17 trở lên
- Apache Tomcat 10.x (hoặc phiên bản tương thích)
- Maven (khuyến nghị) hoặc Gradle

> **Lưu ý:** view chẳng có gì đặc biệt, chúng chỉ là các trang web.

## Cài đặt từng bước

Làm theo các bước sau để tạo và render view đầu tiên trong Spring MVC bằng cách cấu hình controller, view resolver và trang template.

### Bước 1: Tạo Dynamic Web Project

- Tạo một [Dynamic Web Project](https://www.geeksforgeeks.org/java/how-to-create-a-dynamic-web-project-in-eclipse-spring-tool-suite/) mới trong STS/Eclipse
- Cấu hình cấu trúc project đúng cách

### Bước 2: Thêm dependency

- Thêm `spring-webmvc` và `jakarta.servlet-api`
- Dùng Maven/Gradle để quản lý dependency

**pom.xml:**

```xml
<dependencies>
    <dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-webmvc</artifactId>
    <version>6.x.x</version>
</dependency>
    <dependency>
        <groupId>jakarta.servlet</groupId> 
        <artifactId>jakarta.servlet-api</artifactId>
        <version>5.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

> *Ghi chú của người dịch: `6.x.x` là chỗ để bạn điền số phiên bản cụ thể (ví dụ `6.2.6`); Maven không chấp nhận nguyên văn `6.x.x`.*

### Bước 3: Cấu hình Apache Tomcat Server

- Thêm và cấu hình Tomcat server trong IDE
- Deploy project lên server

### Bước 4: Cấu hình DispatcherServlet (web.xml)

- Khai báo `DispatcherServlet` trong `web.xml`
- Ánh xạ nó tới `/` để xử lý mọi request đến

**web.xml:**

```xml
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
             https://jakarta.ee/xml/ns/jakartaee
             https://jakarta.ee/xml/ns/jakartaee/web-app_5_0.xsd"
         version="5.0">
    
    <servlet>
        <servlet-name>dispatcher</servlet-name>
        <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>

    <servlet-mapping>
        <servlet-name>dispatcher</servlet-name>
        <url-pattern>/</url-pattern> 
    </servlet-mapping>
</web-app>
```

**Giải thích:** `DispatcherServlet` là điểm vào của ứng dụng. Có thể coi `DispatcherServlet` như người gác cổng, nó xử lý mọi request đến. Khi một request tới, nó được chuyển cho `DispatcherServlet`, rồi `DispatcherServlet` quyết định controller nào sẽ xử lý.

### Bước 5: Tạo file cấu hình Spring

- Tạo `dispatcher-servlet.xml` trong `WEB-INF`
- Bật component scanning cho các controller
- Cấu hình `InternalResourceViewResolver`

**dispatcher-servlet.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context/"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd
        http://www.springframework.org/schema/context/
        https://www.springframework.org/schema/context/spring-context.xsd">

    <!-- Scans for @Controller annotations -->
    <context:component-scan base-package="com.demo.controllers" />

    <!-- Configures JSP ViewResolver -->
    <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix" value="/WEB-INF/views/" />
        <property name="suffix" value=".jsp" />
    </bean>
</beans>
```

> *Ghi chú của người dịch: namespace XML ở đây sai giống bài [07-03](07-03-first-spring-mvc-application.md) (thừa `/` ở cuối, `xsi` dùng https) — hãy dùng các namespace chuẩn khi tự chạy.*

**Giải thích:** `<context:component-scan>` báo cho Spring tìm trong package `com.demo.controllers` các class được đánh dấu `@Controller`. Các class đó sẽ xử lý request. `InternalResourceViewResolver` giúp Spring tìm đúng file JSP khi controller trả về một tên view như `"demo"`.

### Bước 6: Tạo class Controller

- Tạo một class có annotation `@Controller`
- Định nghĩa request mapping bằng `@RequestMapping` hoặc `@GetMapping`
- Trả về tên view (ví dụ: `"demo"`)

Giờ hãy tạo một method đơn giản bên trong class Controller và đặt annotation `@GetMapping` trước method như sau.

```java
// Annotation 
@GetMapping("/hello")
// Method 
public String helloWorld() 
{
    return "demo";
}
```

Trong câu lệnh return, ta phải trả về một view (trang web), để mỗi khi endpoint `/hello` được gọi, ta thấy kết quả trên trang web. Vậy hãy tạo View đầu tiên.

### Bước 7: Tạo View (trang JSP)

- Tạo thư mục `views` bên trong `WEB-INF`
- Thêm file JSP (ví dụ: `demo.jsp`)
- Viết nội dung HTML cơ bản

**demo.jsp:**

```html
<!DOCTYPE html>
<html>
<body bgcolor="green">
    <h1>Hello GeeksforGeeks!</h1>
</body>
</html>
```

**Giải thích:** ở đây ta đã tạo một file JSP chứa code HTML cơ bản và hiển thị "Hello GeeksforGeeks" trong body với nền màu xanh lá.

Giờ vào class `DemoController`, bên trong method `helloWorld()` ta trả về một giá trị như sau là xong.

```java
return "demo";
```

**DemoController.java:**

```java
package com.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class DemoController {

    @RequestMapping("/hello")
    public String helloWorld() {
        return "demo";
    }

}
```

### Bước 8: Chạy ứng dụng Spring MVC

Để chạy ứng dụng Spring MVC, chuột phải vào project > Run As > Run on Server và chạy ứng dụng như trong hình dưới.

![dispatcherServlet](https://media.geeksforgeeks.org/wp-content/uploads/20250414155014906457/dispatcherServlet.png)

Sau đó dùng URL sau để chạy controller:

http://localhost:8080/springmvc-view-resolver/hello

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220324000705/output3.png)
