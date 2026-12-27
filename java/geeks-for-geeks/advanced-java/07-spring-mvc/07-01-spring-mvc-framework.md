# Spring MVC Framework

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-mvc-framework/

Spring MVC là một web framework do Spring Framework cung cấp để phát triển ứng dụng web Java theo mẫu thiết kế Model-View-Controller. Nó tách biệt dữ liệu của ứng dụng, phần hiển thị và logic xử lý request.

- Hỗ trợ xử lý form, ràng buộc dữ liệu (data binding), kiểm tra dữ liệu (validation) và [RESTful web service](https://www.geeksforgeeks.org/computer-networks/restful-web-services/).
- Dùng cấu hình dựa trên annotation để khai báo controller và ánh xạ request (request mapping).

## Các thành phần của Spring MVC

![1](https://media.geeksforgeeks.org/wp-content/uploads/20261203174635806830/1.png)

- **Model:** chứa dữ liệu của ứng dụng, có thể được truyền tới view.
- **View:** đại diện cho tầng hiển thị, render dữ liệu bằng các công nghệ như JSP hoặc Thymeleaf.
- **Controller:** xử lý request đến, điều phối logic ứng dụng và quyết định response phù hợp.

## DispatcherServlet

[DispatcherServlet](07-02-dispatcher-servlet.md) là front controller của Spring MVC, điều phối việc xử lý các HTTP request được ánh xạ tới nó.

- Dùng `HandlerMapping` để xác định handler (bộ xử lý) phù hợp cho request.
- Dùng `HandlerAdapter` để gọi handler đã chọn.
- Điều phối việc phân giải view (view resolution), render response và xử lý exception.

## Cách Spring MVC hoạt động

Spring MVC dùng `DispatcherServlet` làm điểm vào trung tâm để điều phối việc xử lý request và tạo response.

![Spring-MVC-Framework-Control-flow-Diagram](https://media.geeksforgeeks.org/wp-content/uploads/20231106150237/Spring-MVC-Framework-Control-flow-Diagram.png)

- Client gửi một HTTP request tới `DispatcherServlet`.
- `HandlerMapping` xác định method controller tương ứng với request.
- `HandlerAdapter` gọi method controller đã chọn.
- Controller xử lý request và trả về một kết quả, ví dụ tên view logic, đối tượng `ModelAndView` hoặc response body.
- Với response dựa trên view, `ViewResolver` phân giải tên view logic, và view render dữ liệu model.
- HTTP response kết quả được trả về cho client.

> **Lưu ý:** khi controller trả về response body bằng [@ResponseBody](https://www.geeksforgeeks.org/java/spring-responsebody-annotation-with-example/) hoặc [@RestController](https://www.geeksforgeeks.org/advance-java/spring-mvc-using-restcontroller-for-restful-web-services/), Spring có thể ghi response thông qua các HTTP message converter mà không cần dùng `ViewResolver`.

## Các bước tạo một ứng dụng Spring MVC

### Bước 1: Thiết lập project

Tạo một Spring MVC project dựa trên Maven với kiểu đóng gói WAR và cấu hình các dependency cần thiết trong file `pom.xml`.

**Điều kiện tiên quyết:**

- Java 17 trở lên
- Apache Maven
- Spring Framework 7.1.0
- Apache Tomcat 11.0.x
- Jakarta Servlet API 6.1

**pom.xml**

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.geeksforgeeks</groupId>
    <artifactId>spring-mvc-demo</artifactId>
    <version>1.0.0</version>
    <packaging>war</packaging>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Spring Web MVC -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
            <version>7.1.0</version>
        </dependency>

        <!-- Jakarta Servlet API -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>6.1.0</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>spring-mvc-demo</finalName>

        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
                <configuration>
                    <failOnMissingWebXml>false</failOnMissingWebXml>
                </configuration>
            </plugin>
        </plugins>
    </build>

</project>
```

**Cấu trúc project:**

```
spring-mvc-demo/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/geeksforgeeks/
│       │       ├── controller/
│       │       │   └── HelloGeek.java
│       │       └── config/
│       │           ├── MyAppConfig.java
│       │           └── WebAppInitializer.java
│       └── webapp/
│           └── WEB-INF/
│               └── views/
│                   └── index.jsp
└── pom.xml
```

### Bước 2: Định nghĩa Controller

Tạo một class controller để xử lý request.

**HelloGeek.java**

```java
package com.geeksforgeeks.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HelloGeek{

    @RequestMapping("/")
    public String display(Model model){
        model.addAttribute("message", "Spring MVC Tutorial!!");
        return "index";
    }
}
```

### Bước 3: Cấu hình DispatcherServlet

Tạo class `WebAppInitializer` để đăng ký `DispatcherServlet` và cấu hình URL mapping của nó.

**WebAppInitializer.java**

```java
package com.geeksforgeeks.config;

import org.springframework.web.servlet.support
        .AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer{

    @Override
    protected Class<?>[] getRootConfigClasses(){
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses(){
        return new Class<?>[] { MyAppConfig.class };
    }

    @Override
    protected String[] getServletMappings(){
        return new String[] { "/" };
    }
}
```

### Bước 4: Định nghĩa cấu hình Bean

Tạo class `MyAppConfig` trong package cấu hình để bật Spring MVC, component scanning và phân giải view JSP.

**MyAppConfig.java**

```java
package com.geeksforgeeks.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan("com.geeksforgeeks.controller")
public class MyAppConfig{

    @Bean
    public InternalResourceViewResolver viewResolver(){
        InternalResourceViewResolver resolver =
                new InternalResourceViewResolver();

        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");

        return resolver;
    }
}
```

### Bước 5: Tạo file JSP

Tạo file `index.jsp` để render thông điệp do controller truyền tới.

**src/main/webapp/WEB-INF/views/index.jsp**

```html
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Spring MVC Example</title>
</head>
<body>
<h2>${message}</h2>
</body>
</html>
```

### Bước 6: Chạy ứng dụng

Build ứng dụng bằng Maven:

```bash
mvn clean package
```

Deploy file `target/spring-mvc-demo.war` được tạo ra vào thư mục `webapps` của Apache Tomcat 11.0.x và khởi động server.

Mở URL sau trên trình duyệt để truy cập ứng dụng:

http://localhost:8080/spring-mvc-demo/

**Kết quả:**

```
Spring MVC Tutorial!!
```

## Ưu điểm của Spring MVC

- Hỗ trợ nhiều công nghệ view, bao gồm JSP và Thymeleaf.
- Đơn giản hóa việc kiểm thử controller nhờ các tiện ích kiểm thử của Spring.
- Tích hợp với các module khác của Spring Framework.
- Hỗ trợ sẵn data binding, validation và xử lý exception.
