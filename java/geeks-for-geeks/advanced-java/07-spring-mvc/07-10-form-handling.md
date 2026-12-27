# Spring MVC – Xử lý form

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc-form-handling/

Xử lý form trong [Spring MVC](07-18-spring-mvc-complete-tutorial.md) cho phép lập trình viên nhận dữ liệu người dùng nhập từ web form, gắn chúng vào các đối tượng Java và xử lý bằng logic của controller. Nó đơn giản hóa việc xử lý dữ liệu form bằng cách kết hợp model binding, validation và render view một cách có cấu trúc.

- Tự động ánh xạ các trường của form vào đối tượng Java bằng `@ModelAttribute`
- Dễ dàng kiểm tra dữ liệu người dùng nhập và hiển thị lỗi trên view
- Tách bạch rõ ràng logic form (Controller), dữ liệu (Model) và giao diện (View)

## Các bước tạo form sinh viên Spring MVC trong Eclipse IDE

Hướng dẫn từng bước để tạo và xử lý form trong một ứng dụng Spring MVC.

### Bước 1: Tạo Maven Web Project

Tạo một Maven project dùng `maven-archetype-webapp` trong Eclipse/STS.

- Nhập GroupId và ArtifactId
- Project được tạo với `pom.xml` và cấu trúc thư mục cơ bản
- Kiểu đóng gói phải là WAR cho ứng dụng web

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215183503/Screenshot20220215at63324PM.jpg)

### Bước 2: Thêm các dependency cần thiết (pom.xml)

Thêm Spring MVC và các dependency liên quan vào `pom.xml`.

- Thêm `spring-webmvc`, `spring-context`, `spring-core`
- Thêm `javax.servlet-api` và `jsp-api` để hỗ trợ servlet
- Thêm `jstl` cho các thẻ JSP.
- Maven sẽ tự động tải và quản lý dependency.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
           xsi:schemaLocation="https://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.gfg</groupId>
  <artifactId>SpringMvcStudentForm</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>
  <properties>
    <java.version>1.8</java.version>
  </properties>

  <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.source>1.7</maven.compiler.source>
    <maven.compiler.target>1.7</maven.compiler.target>
  </properties>

  <dependencies>
    <dependency>
      <groupId>junit</groupId>
      <artifactId>junit</artifactId>
      <version>4.11</version>
      <scope>test</scope>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/javax.servlet/javax.servlet-api -->
    <dependency>
      <groupId>javax.servlet</groupId>
      <artifactId>javax.servlet-api</artifactId>
      <version>4.0.1</version>
      <scope>provided</scope>
    </dependency>

    <!-- https://mvnrepository.com/artifact/org.springframework/spring-context -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.15</version>
    </dependency>
  
    <!-- https://mvnrepository.com/artifact/javax.servlet.jsp.jstl/jstl -->
    <dependency>
        <groupId>javax.servlet.jsp.jstl</groupId>
        <artifactId>jstl</artifactId>
        <version>1.2</version>
    </dependency>

    <!-- https://mvnrepository.com/artifact/org.springframework/spring-core -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-core</artifactId>
        <version>5.3.15</version>
    </dependency>

    <!-- https://mvnrepository.com/artifact/org.springframework/spring-web -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-web</artifactId>
        <version>5.3.15</version>
    </dependency>

    <!-- https://mvnrepository.com/artifact/org.springframework/spring-webmvc -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.15</version>
    </dependency>

    <!-- https://mvnrepository.com/artifact/javax.servlet.jsp/javax.servlet.jsp-api -->
    <dependency>
        <groupId>javax.servlet.jsp</groupId>
        <artifactId>javax.servlet.jsp-api</artifactId>
        <version>2.3.3</version>
        <scope>provided</scope>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/org.springframework/spring-orm -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-orm</artifactId>
        <version>5.3.15</version>
    </dependency>

  </dependencies>

  <build>
    <finalName>SpringMvcStudentForm</finalName>
    <pluginManagement><!-- lock down plugins versions to avoid using 
                           Maven defaults (may be moved to parent pom) -->
      <plugins>
        <plugin>
          <artifactId>maven-clean-plugin</artifactId>
          <version>3.1.0</version>
        </plugin>
        <!-- see https://maven.apache.org/ref/3.9.11/maven-core/default-bindings.html#Plugin_bindings_for_war_packaging -->
        <plugin>
          <artifactId>maven-resources-plugin</artifactId>
          <version>3.0.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-compiler-plugin</artifactId>
          <version>3.8.0</version>
        </plugin>
        <plugin>
          <artifactId>maven-surefire-plugin</artifactId>
          <version>2.22.1</version>
        </plugin>
        <plugin>
          <artifactId>maven-war-plugin</artifactId>
          <version>3.2.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-install-plugin</artifactId>
          <version>2.5.2</version>
        </plugin>
        <plugin>
          <artifactId>maven-deploy-plugin</artifactId>
          <version>2.8.2</version>
        </plugin>
      </plugins>
    </pluginManagement>
  </build>
</project>
```

> *Ghi chú của người dịch: `pom.xml` này có hai khối `<properties>` (Maven sẽ báo lỗi phần tử trùng lặp — nên gộp làm một), và namespace POM phải là `http://maven.apache.org/POM/4.0.0` (http, không phải https). Ngoài ra Java 1.7 quá cũ cho Spring 5.3 (cần Java 8 trở lên).*

### Bước 3: Cấu hình root-context.xml

Tạo `root-context.xml` bên trong `/WEB-INF/spring/`.

- Dùng để khai báo các bean dùng chung trong toàn ứng dụng
- Giữ các cấu hình chung tách riêng
- Có thể để tối giản với project nhỏ

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/ 
                           http://www.springframework.org/schema/beans//spring-beans.xsd">        
</beans>
```

### Bước 4: Cấu hình web.xml

- `DispatcherServlet` đóng vai trò front controller
- `<url-pattern>/</url-pattern>` xử lý mọi request
- `ContextLoaderListener` nạp Spring context khi khởi động
- Liên kết `root-context.xml` với ứng dụng

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xmlns="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html"
    xsi:schemaLocation="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html 
                        http://www.oracle.com/technetwork/java/index.html"
    version="4.0">
    <listener>
        <listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
    </listener>
    <servlet>
        <servlet-name>gfg</servlet-name>
        <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>
    <servlet-mapping>
        <servlet-name>gfg</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
    <context-param>
        <param-name>contextConfigLocation</param-name>
        <param-value>/WEB-INF/spring/root-context.xml</param-value>
    </context-param>
</web-app>
```

### Bước 5: Tạo class Model (Student.java)

Tạo một class POJO biểu diễn dữ liệu form.

- Các trường: `name`, `id`, `password`
- Thêm constructor, getter và setter
- Đóng vai trò mang dữ liệu giữa view và controller

```java
package com.gfg.model;

public class Student {

    private String name;
    private String id;
    private String password;

    // needed to create a new instance via reflection by
    // your persistence framework.
    public Student() { super(); }

    // if you don't create an constructor then there is no
    // need to provide an empty constructor.
    public Student(String name, String id, String password)
    {
        super();
        this.name = name;
        this.id = id;
        this.password = password;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getPassword() { return password; }

    public void setPassword(String password)
    {
        this.password = password;
    };

    @Override public String toString()
    {
        return String.format(
            "Student [name=%s, id=%s, password=%s]", name,
            id, password);
    }
}
```

File `gfg-servlet.xml` (trong `/WEB-INF`) được đặt tên theo servlet trong `web.xml` và cấu hình Spring MVC. Nó bật annotation, quét controller, xử lý resource và phân giải view JSP.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans:beans xmlns="http://www.springframework.org/schema/mvc/"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xmlns:beans="http://www.springframework.org/schema/beans/"
    xmlns:context="http://www.springframework.org/schema/context/"
    xsi:schemaLocation="http://www.springframework.org/schema/mvc/ 
                        http://www.springframework.org/schema/mvc//spring-mvc.xsd
                        http://www.springframework.org/schema/beans/ 
                        http://www.springframework.org/schema/beans//spring-beans.xsd
                        http://www.springframework.org/schema/context/ 
                        http://www.springframework.org/schema/context//spring-context.xsd">

    <resources mapping="/resources/**" location="/resources/" />
  
    <annotation-driven />
  
    <beans:bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <beans:property name="prefix" value="/WEB-INF/views/" />
    </beans:bean>
  
    <context:component-scan base-package="com.spring.controller" />
</beans:beans>
```

> *Ghi chú của người dịch:*
>
> - *`base-package="com.spring.controller"` không khớp với package của controller ở Bước 6 (`com.gfg.controller`), nên Spring sẽ không tìm thấy `StudentController`. Hãy sửa thành `com.gfg.controller`.*
> - *Các namespace XML (trong file này, `root-context.xml` và `web.xml`) bị hỏng: thừa `/` ở cuối, `//` trong đường dẫn xsd, `xsi` dùng https, `web.xml` dùng URL trang web của Oracle. Hãy dùng namespace chuẩn (`http://www.springframework.org/schema/mvc`, `.../beans`, `.../context`, `http://www.w3.org/2001/XMLSchema-instance`).*
> - *View resolver chỉ có `prefix`, không có `suffix`, nên controller phải trả về tên kèm đuôi (`"login.jsp"`), như code bên dưới.*

### Bước 6: Tạo class Controller (StudentController.java)

Tạo controller để xử lý request.

- Đánh annotation `@Controller` cho class
- Đóng vai trò cầu nối giữa model và view
- Xử lý dữ liệu người dùng nhập và business logic

```java
package com.gfg.controller;

import com.gfg.model.Student;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StudentController {

    @GetMapping(path = "/")
    public String studentLogin(Model model)
    {
        model.addAttribute(
            "var", "Please Enter Your Login Details");
        return "login.jsp";
    }

    @PostMapping
    public String
    submitLogin(Model model,
                @ModelAttribute("student") Student student)
    {
        if (student.getId() != null
            & student.getPassword() != null) {
            if (student.getId().equals("gfg")
                && student.getPassword().equals("123")) {

                model.addAttribute("var",
                                   student.getName());
                return "success.jsp";
            }
            else {

                model.addAttribute("error",
                                   "Invalid Details");
                return "login.jsp";
            }
        }
        else {
            model.addAttribute("error",
                               "Please enter Details");
            return "login.js[";
        }
    }
}
```

> *Ghi chú của người dịch: trong nhánh `else` cuối, `"login.js["` là lỗi gõ — đúng phải là `"login.jsp"`. Điều kiện dùng `&` (AND theo bit, không short-circuit) thay vì `&&`; với hai giá trị boolean thì kết quả vẫn đúng, nhưng `&&` mới là cách viết thông thường.*

### Bước 7: Xử lý GET request (nạp trang form)

Định nghĩa method dùng `@GetMapping("/")`.

- Nạp trang đăng nhập (`login.jsp`)
- Thêm thông điệp ban đầu vào model
- Hiển thị form cho người dùng

```html
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib uri="http://www.springframework.org/tags/form" prefix="form"%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Student Login Form</title>
</head>
<body>
    <form:form name="submitForm" method="POST">

        <div align="center">
            <table>
                <tr>
                    <td>Student name</td>
                    <td><input type="text" name="name" /></td>
                </tr>
                <tr>
                    <td>User id</td>
                    <td><input type="text" name="id" /></td>
                </tr>
                <tr>
                    <td>Password</td>
                    <td><input type="password" name="password" /></td>
                </tr>
                <tr>
                    <td></td>
                    <td><input type="submit" value="Submit" /></td>
                </tr>
            </table>
            <div style="color: red">${error}</div>

        </div>
    </form:form>
</body>
</html>
```

Sau khi đăng nhập thành công, class `StudentController` sẽ chuyển trang tới file `success.jsp` nằm ở `/src/main/webapp/WEB-INF/views/success.jsp`. Trang này là một trang chào mừng viết bằng HTML rất đơn giản.

```html
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <title>Success Form</title>
    </head>
    <body>
        <font color="562789" align="center"><h1>Student Welcome page</h1></font>
        <span>${var}</span> You have successfully logged in.
        <font color="555555"><h1>Hope you have a great day !</h1></font>
    </body>
</html>
```

Sau khi viết xong mọi class và file cấu hình, cấu trúc project sẽ trông như sau:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220216133024/Screenshot20220216at12947PM.jpg)

**Kết quả:**

Giờ là lúc chạy project trên Tomcat; xem link này nếu bạn cần trợ giúp chạy Tomcat server. Sau khi chạy Tomcat server thành công, gõ link "http://localhost:8080/SpringMvcStudentForm/" vào trình duyệt yêu thích. (user id - "gfg" và password - "123")

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220216154016/Screenshot20220216at30620PM2-660x562.jpg)

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220216154233/Screenshot20220216at33403PM32-660x567.jpg)

Vậy là ta đã tạo một ứng dụng web rất cơ bản dựa trên form đăng nhập với Spring MVC và kiểm thử nó cục bộ trên Tomcat server.
