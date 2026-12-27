# Spring MVC – Annotation @ModelAttribute kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc-modelattribute-annotation-with-example/

Annotation `@ModelAttribute` trong Spring MVC được dùng để gắn các request parameter vào một đối tượng Java và tự động thêm đối tượng đó vào model. Nó đơn giản hóa việc xử lý form vì không cần tự tạo đối tượng rồi thêm vào `Model`.

- Gắn dữ liệu form trực tiếp vào một đối tượng Java.
- Tự động thêm đối tượng vào model của Spring MVC.
- Thường dùng để xử lý form và data binding hai chiều.

### Cú pháp

```java
@RequestMapping("/home")
 public String showHomePage(
 @ModelAttribute("student") Student student) {
 return "home";
}
```

## Các bước cài đặt annotation @ModelAttribute trong Spring MVC

### Bước 1: Tạo Maven Web Project

- Mở STS IDE.
- Nhấn File - New - Maven Project.
- Chọn Create a simple project (Select archetype) và nhấn Next.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220410230920/mavenproject.PNG)

Sau đó nhập các thông tin sau:

- Group Id: com.gfg
- Artifact Id: simple-calculator.geeksforgeeks.org
- Packaging: war

Nhấn Finish.

Dưới đây là cấu trúc cuối cùng của project Spring MVC sau khi tạo cả các file `*.java` và `*.jsp`.

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20220430232146/DataBindinginSpring1.png)

### Bước 2: Thêm các dependency cần thiết

Thêm các Maven dependency và plugin sau vào file `pom.xml`.

> *Ghi chú của người dịch: trong bài gốc, chữ "pom.xml" được link nhầm tới bài "Page Object Model" (một mẫu thiết kế trong kiểm thử), không liên quan tới Maven; người dịch đã bỏ link này.*

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.geeksforgeeks</groupId>
    <artifactId>simple-calculator</artifactId>
    <packaging>war</packaging>
    <version>0.0.1-SNAPSHOT</version>
    <name>simple-calculator Maven Webapp</name>
    <url>http://maven.apache.org</url>
  
    <dependencies>
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>3.8.1</version>
            <scope>test</scope>
        </dependency>
      
        <!-- https://mvnrepository.com/artifact/org.springframework/spring-webmvc -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
            <version>5.3.18</version>
        </dependency>
      
        <!-- https://mvnrepository.com/artifact/javax.servlet/javax.servlet-api -->
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
            <version>4.0.1</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>
  
    <build>
        <finalName>simple-calculator</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>2.6</version>
                <configuration>
                    <failOnMissingWebXml>false</failOnMissingWebXml>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

> *Ghi chú của người dịch: namespace POM phải là `http://maven.apache.org/POM/4.0.0` (http, không phải https), `xmlns:xsi` phải là `http://www.w3.org/2001/XMLSchema-instance`.*

### Bước 3: Cấu hình DispatcherServlet (CalculatorAppIntilizer.java)

Tạo một class kế thừa `AbstractAnnotationConfigDispatcherServletInitializer`. Class này thay thế file `web.xml` truyền thống và đăng ký `DispatcherServlet` của Spring.

```java
package com.geeksforgeeks.calculator.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class CalculatorAppIntilizer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        // TODO Auto-generated method stub
        return null;
    }

    // Registering the Spring config file
    @Override
    protected Class<?>[] getServletConfigClasses() {
        Class aClass[] = { CalculatorAppConfig.class };
        return aClass;
    }

    // Add mapping url
    @Override
    protected String[] getServletMappings() {
        String arr[] = { "/geeksforgeeks.org/*" };
        return arr;
    }

}
```

### Bước 4: Tạo cấu hình Spring (CalculatorAppConfig.java)

Tạo class cấu hình Spring để bật Spring MVC và quét package controller để tìm các component do Spring quản lý.

```java
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.geeksforgeeks.calculator.controllers")
public class CalculatorAppConfig {

}
```

### Bước 5: Cấu hình ViewResolver (CalculatorAppConfig.java cập nhật)

Thêm một bean `ViewResolver` để ánh xạ các tên view logic do controller trả về tới các file JSP nằm trong thư mục `WEB-INF/view`.

```java
package com.geeksforgeeks.calculator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@EnableWebMvc
@Configuration
@ComponentScan(basePackages = "com.geeksforgeeks.calculator.controllers")
public class CalculatorAppConfig {

    // setup ViewResolver
    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/view/");
        viewResolver.setSuffix(".jsp");
        return viewResolver;
    }

}
```

### Bước 6: Tạo class DTO (NameInfoDTO.java)

Tạo một class DTO để lưu dữ liệu form. Spring tự động gắn các giá trị được gửi lên vào đối tượng này nhờ annotation `@ModelAttribute`.

```java
package com.geeksforgeeks.calculator.dto;

public class NameInfoDTO {

    // Provided some static values
    // inside the variable
    // And we are going to read these values
    private String firstName = "Anshul";
    private String lastName = "Aggarwal";

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public String toString() {
        return "NameInfoDTO [firstName=" + firstName + ", lastName=" + lastName + "]";
    }

}
```

### Bước 7: Tạo Controller (AppController.java)

Tạo một controller để xử lý các request đến. Annotation `@ModelAttribute` tự động tạo đối tượng DTO, gắn các request parameter vào nó và thêm nó vào model.

```java
package com.geeksforgeeks.calculator.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.geeksforgeeks.calculator.dto.NameInfoDTO;

@Controller
public class AppController {

    @RequestMapping("/home")
    public String showHomePage(
            @ModelAttribute("nameInfo") NameInfoDTO nameInfoDTO) {

        return "welcome-page";
    }

    @RequestMapping("/process-homepage")
    public String showResultPage(
            @ModelAttribute("nameInfo") NameInfoDTO nameInfoDTO) {

        return "result-page";
    }
}
```

### Bước 8: Tạo form JSP (welcome-page.jsp)

Tạo một trang JSP chứa Spring form. Thuộc tính `modelAttribute` kết nối form với đối tượng `NameInfoDTO`.

```html
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>

<html>
<head>
</head>
<body>

    <hr />

    <form:form action="process-homepage" method="get" modelAttribute="nameInfo">

        <div align="center">
            
<p>
                <label for="name1">Enter First Name : </label>
                <form:input id="name1" path="firstName" />
            </p>

            
<p>
                <label for="name2">Enter Last Name : </label> 
                <form:input id="name2" path="lastName" />
            </p>

            <input type="submit" value="Bind Data" />

        </div>

    </form:form>
</body>
</html>
```

### Bước 9: Tạo trang kết quả (result-page.jsp)

Tạo một trang JSP khác để hiển thị các giá trị người dùng đã nhập sau khi form được gửi.

```html
<html>
<head>
</head>
<body>
    <hr />
    
<p>First Name is: ${nameInfo.firstName}</p>

    
<p>Last Name is: ${nameInfo.lastName}</p>

</body>
</html>
```

### Bước 10: Chạy ứng dụng

Để chạy ứng dụng Spring MVC, chuột phải vào project > Run As > Run on Server. Và chạy ứng dụng như trong hình dưới đây:

![Running the application](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220219235405/dispatcher-servelet-31.png)

Sau đó dùng URL sau để chạy controller

```
http://localhost:8080/simple-calculator/geeksforgeeks.org/home
```

**Kết quả:**

![Output page1](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220505231500/ModelAttribute-Annotation-11.png)

Khi mở ứng dụng, các giá trị mặc định được hiển thị vì Spring tự động gắn đối tượng DTO vào form. Sau khi nhập giá trị mới (ví dụ: Amiya và Rout) và nhấn Bind Data, URL sau được tạo ra.

http://localhost:8080/simple-calculator/geeksforgeeks.org/process-homepage?firstName=Amiya&lastName=Rout

Các giá trị đã gửi sau đó được hiển thị trên trang kết quả.

![Output page2](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220505231502/ModelAttribute-Annotation-21.png)
