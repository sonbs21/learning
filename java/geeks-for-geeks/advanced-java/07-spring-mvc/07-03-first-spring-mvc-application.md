# Tạo và chạy Spring MVC Controller đầu tiên trong Eclipse/Spring Tool Suite

> Nguồn: https://www.geeksforgeeks.org/springboot/create-and-run-your-first-spring-mvc-controller-in-eclipse-spring-tool-suite/
>
> (Các mục "Create First Spring MVC Application", "Create" và "Controller" trong mục lục Advanced Java đều trỏ về bài này.)

Spring MVC là một framework được dùng rộng rãi, giúp xây dựng ứng dụng web có cấu trúc theo mẫu Model-View-Controller. Nó đơn giản hóa việc xử lý request và luồng ứng dụng bằng các class Java thông thường. Trong hướng dẫn này, bạn sẽ học cách tạo và chạy [Spring MVC](07-18-spring-mvc-complete-tutorial.md) controller đầu tiên trong Eclipse/Spring Tool Suite.

- Dùng `DispatcherServlet` để quản lý và định tuyến các request đến
- Hỗ trợ các công nghệ view như JSP hoặc Thymeleaf để render giao diện
- Cho phép chia sẻ dữ liệu dễ dàng giữa controller và view bằng các đối tượng Model

## Các khái niệm chính trong Spring MVC

- **Model:** Model biểu diễn dữ liệu của ứng dụng. Nó có thể là một đối tượng Java hoặc một collection các đối tượng, dùng để lưu và truyền thông tin giữa controller và view.
- **View:** View chịu trách nhiệm hiển thị dữ liệu cho người dùng. Spring MVC hỗ trợ nhiều công nghệ view như JSP, Thymeleaf, FreeMarker và Velocity.
- **Controller:** Controller chứa business logic của ứng dụng. Nó nhận HTTP request, xử lý chúng và trả về response phù hợp.
- **DispatcherServlet:** front controller trong kiến trúc Spring MVC. Nó chặn mọi request đến và giao chúng cho các controller phù hợp xử lý.

### Điều kiện tiên quyết

- IDE [Eclipse](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/) (bản EE)/[STS](https://www.geeksforgeeks.org/advance-java/installing-spring-tool-suite-on-windows/)
- Các file JAR của [Spring](https://www.geeksforgeeks.org/advance-java/spring/)
- [Apache Tomcat bản mới nhất](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/)

## Các bước xây dựng Spring MVC Controller đầu tiên trong Eclipse/Spring Tool Suite

Làm theo các bước dưới đây để chạy Spring MVC Controller đầu tiên của bạn.

### Bước 1: Tạo Dynamic Web Project trong STS IDE

- Mở Eclipse IDE.
- Vào File -> New -> Dynamic Web Project.
- Nhập Project Name: IPBlockFilterProject.
- Target Runtime: Apache Tomcat (chọn phiên bản đã cài).
- Dynamic Web Module version: 3.1 (hoặc tương thích).
- Nhấn Finish.

> *Ghi chú của người dịch: tên project "IPBlockFilterProject" có vẻ bị chép nhầm từ bài Servlet Filter. Các URL và `pom.xml` phía dưới dùng tên `myfirst-mvc-project`, nên hãy đặt tên project như vậy.*

### Bước 2: Thêm Maven dependency

Thêm các dependency sau vào file `pom.xml`.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.student</groupId>
    <artifactId>myfirst-mvc-project</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <packaging>war</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <!-- Spring Framework Version -->
        <spring.version>6.2.6</spring.version>
    </properties>

    <dependencies>

        <!-- Spring MVC -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
            <version>${spring.version}</version>
        </dependency>

        <!-- Jakarta Servlet API -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>6.1.0</version>
            <scope>provided</scope>
        </dependency>

        <!-- JSTL -->
        <dependency>
            <groupId>jakarta.servlet.jsp.jstl</groupId>
            <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
            <version>3.0.2</version>
        </dependency>

        <dependency>
            <groupId>org.glassfish.web</groupId>
            <artifactId>jakarta.servlet.jsp.jstl</artifactId>
            <version>3.0.1</version>
        </dependency>

    </dependencies>

    <build>
        <finalName>myfirst-mvc-project</finalName>
    </build>

</project>
```

### Bước 3: Cấu hình Apache Tomcat Server

[Cấu hình Apache Tomcat Server](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/) cho ứng dụng. Giờ ta đã sẵn sàng.

### Bước 4: Cấu hình Dispatcher Servlet

[DispatcherServlet](07-02-dispatcher-servlet.md) đóng vai trò front controller và xử lý mọi HTTP request đến.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
             http://xmlns.jcp.org/xml/ns/javaee
             http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">

    <display-name>myfirst-mvc-project</display-name>

    <servlet>
        <servlet-name>frontcontroller-dispatcher</servlet-name>
        <servlet-class>
            org.springframework.web.servlet.DispatcherServlet
        </servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>

    <servlet-mapping>
        <servlet-name>frontcontroller-dispatcher</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>

</web-app>
```

### Bước 5: Tạo file cấu hình Spring

Giờ vào src -> main -> webapp -> WEB-INF và tạo một file XML. Thực chất đây là file cấu hình Spring giống như file `beans.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context/"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd
        http://www.springframework.org/schema/context/
        https://www.springframework.org/schema/context/spring-context.xsd">

</beans>
```

> *Ghi chú của người dịch: các namespace trong bài gốc thừa dấu `/` ở cuối và `xmlns:xsi` dùng https; Spring có thể không đọc được file này. Namespace chuẩn là `http://www.springframework.org/schema/beans`, `http://www.springframework.org/schema/context` và `http://www.w3.org/2001/XMLSchema-instance` (xem bài [IoC Container](../06-spring-core/06-03-spring-ioc-container.md)).*

### Bước 6: Tạo Spring MVC Controller

`@Controller` đánh dấu class là một Spring MVC controller.

```java
package com.student.controllers;

// Importing required classes
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

// Annotation
@Controller

// Class
public class DemoController {

    // Annotation
    @ResponseBody
    @RequestMapping("/hello")

    // Method
    public String helloWorld()
    {

        return "Hello World!";
    }
}
```

> **Lưu ý:** Spring sẽ tự động khởi tạo class có annotation `@Controller` và đăng ký class đó với Spring container.

### Bước 7: Bật Component Scanning

Thêm dòng dưới đây vào file `frontcontroller-dispatcher-servlet.xml`

```xml
<context:component-scan base-package="com.student.controllers"></context:component-scan> 
```

**frontcontroller-dispatcher-servlet.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context/"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd
        http://www.springframework.org/schema/context/
        https://www.springframework.org/schema/context/spring-context.xsd">

    <context:component-scan base-package="com.student.controllers"></context:component-scan>

</beans>
```

### Bước 8: Chạy ứng dụng

- Chuột phải vào Project
- Run As
- Run on Server

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220219235405/dispatcher-servelet-31.png)

Sau đó dùng URL sau để chạy controller như trong hình dưới. Mọi chi tiết khác có thể xem qua hình dưới đây:

http://localhost:8080/myfirst-mvc-project/student.com/hello

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220220114654/run-mvc-controller.png)

> *Ghi chú của người dịch: URL có `/student.com/` chỉ đúng khi `<url-pattern>` là `/student.com/*` (như ở bài [@RequestMapping](07-04-requestmapping-annotation.md)). Với `web.xml` ở Bước 4 (`<url-pattern>/</url-pattern>`), URL đúng là http://localhost:8080/myfirst-mvc-project/hello.*
