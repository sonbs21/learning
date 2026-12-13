# Spring MVC – Xử lý exception

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc-exception-handling/

Xử lý exception trong [Spring MVC](07-01-spring-mvc-framework.md) cho phép lập trình viên xử lý lỗi runtime một cách êm thấm và trả về response có ý nghĩa thay vì để ứng dụng bị sập. Nó giúp xây dựng ứng dụng web vững chắc, thân thiện với người dùng và dễ bảo trì.

- Ngăn ứng dụng thất bại do các runtime exception không được xử lý
- Cung cấp cơ chế xử lý lỗi tập trung và tái sử dụng được

## Các kiểu xử lý exception trong Spring MVC

Spring MVC hỗ trợ các cách tiếp cận sau:

### 1. Khối try–catch

Try–catch là cách cơ bản nhất để xử lý exception trực tiếp bên trong method của controller.

```java
@RequestMapping("/welcome")
public String processForm(@ModelAttribute Student student, Model model) {
    try {
        int roll = Integer.parseInt(student.getRollNo());
        model.addAttribute("roll", roll);
        return "welcome";
    } catch (NumberFormatException e) {
        model.addAttribute("err", "Invalid Roll Number");
        return "error";
    }
}
```

**Điểm chính:**

- Đơn giản và dễ hiểu
- Xử lý exception cục bộ bên trong method
- Không phù hợp với ứng dụng lớn

### 2. @ExceptionHandler

`@ExceptionHandler` xử lý các exception cụ thể ở mức controller.

```java
@ExceptionHandler(NumberFormatException.class)
public String handleNumberFormat(Model model) {
    model.addAttribute("err", "Number Format Exception");
    return "error";
}
```

**Nhược điểm:**

- Gọn gàng hơn try–catch
- Xử lý exception cho một controller duy nhất
- Cải thiện khả năng đọc code
- Chỉ giới hạn trong một controller

> *Ghi chú của người dịch: bài gốc đặt tiêu đề "Drawbacks" (nhược điểm), nhưng danh sách này lẫn cả ưu điểm (ba ý đầu) và nhược điểm (ý cuối); các mục khác dùng tiêu đề "Key points" (điểm chính).*

### 3. @ControllerAdvice

[@ControllerAdvice](https://www.geeksforgeeks.org/advance-java/spring-mvc-controlleradvice-annotation-for-global-exception-handling/) cung cấp cơ chế xử lý exception toàn cục cho mọi controller.

**Ví dụ:**

```java
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NullPointerException.class)
    public String handleNull(Model model) {
        model.addAttribute("err", "Null Pointer Exception");
        return "error";
    }
}
```

**Điểm chính:**

- Xử lý lỗi tập trung
- Áp dụng cho mọi controller
- Giảm code trùng lặp
- Ít kiểm soát hơn với từng controller riêng lẻ

### 4. @ResponseStatus

[@ResponseStatus](https://www.geeksforgeeks.org/advance-java/spring-responsestatus-annotation/) ánh xạ exception trực tiếp tới HTTP status code.

**Ví dụ:**

```java
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
}
```

**Điểm chính:**

- Ánh xạ đơn giản tới HTTP status
- Không cần thêm handler method
- Hữu ích cho REST API
- Không phù hợp với response lỗi phức tạp

### 5. HandlerExceptionResolver

`HandlerExceptionResolver` là một interface cấp thấp để tự phân giải exception theo cách riêng.

**Ví dụ:**

```java
public class MyExceptionResolver implements HandlerExceptionResolver {
    public ModelAndView resolveException(
        HttpServletRequest request,
        HttpServletResponse response,
        Object handler,
        Exception ex) {

        ModelAndView mv = new ModelAndView("error");
        mv.addObject("err", ex.getMessage());
        return mv;
    }
}
```

**Điểm chính:**

- Toàn quyền kiểm soát việc xử lý exception
- Hoạt động trước khi việc thực thi controller kết thúc
- Tùy biến cao
- Phức tạp hơn khi cài đặt

### 6. Xử lý exception mặc định của Spring Boot

Spring Boot cung cấp sẵn cơ chế xử lý exception qua `BasicErrorController`.

**Ví dụ:** không cần code tùy chỉnh — Spring Boot tự động trả về response lỗi như:

```json
{
"status": 404,
"error": "Not Found",
"path": "/invalid-url"
}
```

**Điểm chính:**

- Bật sẵn theo mặc định
- Response lỗi được cấu hình tự động
- Tốt nhất cho các ứng dụng REST làm nhanh
- Không phù hợp cho trang lỗi giao diện tùy chỉnh

## Các bước tạo ứng dụng

### Bước 1: Tạo Maven Web Application

1. Mở Eclipse IDE
2. Tạo một Maven Project mới
3. Chọn `maven-archetype-webapp`
4. Nhập Group Id và Artifact Id
5. Nhấn Finish

Sau khi tạo project, cấu trúc project cơ bản được sinh tự động.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220305002850/Screenshot20220226at112237PM4660x551.jpeg)

Sau khi nhấn Finish, cấu trúc project sẽ trông như sau:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220304233445/Screenshot20220304at51257PM.png)

### Bước 2: Cấu trúc project

Sau khi thêm mọi class và file cấu hình, project sẽ trông như sau:

![Screenshot20220304at114634PM](https://media.geeksforgeeks.org/wp-content/uploads/20220304234825/Screenshot20220304at114634PM.jpg)
*Cấu trúc project*

### Bước 3: Cấu hình pom.xml

File `pom.xml` được tạo tự động với mọi Maven project, nó khai báo mọi dependency mà project cần. Hãy đảm bảo thêm mọi dependency có trong file này.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
           xsi:schemaLocation="https://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.gfg</groupId>
  <artifactId>SpringMvcExceptionHandling</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>SpringMvcExceptionHandling Maven Webapp</name>
  <!-- FIXME change it to the project's website -->
  <url>http://www.example.com</url>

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
    <dependency>  
        <groupId>org.springframework</groupId>  
        <artifactId>spring-webmvc</artifactId>  
        <version>5.1.1.RELEASE</version>  
    </dependency>  
    <dependency>  
        <groupId>org.apache.tomcat</groupId>  
        <artifactId>tomcat-jasper</artifactId>  
        <version>9.0.12</version>  
    </dependency>  
    <dependency>    
        <groupId>javax.servlet</groupId>    
        <artifactId>servlet-api</artifactId>    
        <version>3.0-alpha-1</version>    
    </dependency>  
    <dependency>  
        <groupId>javax.servlet</groupId>  
        <artifactId>jstl</artifactId>  
        <version>1.2</version>  
    </dependency>  
  </dependencies>

  <build>
    <finalName>SpringMvcExceptionHandling</finalName>
    <pluginManagement>
      <plugins>
        <plugin>
          <artifactId>maven-clean-plugin</artifactId>
          <version>3.1.0</version>
        </plugin>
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

> *Ghi chú của người dịch: dependency `javax.servlet:servlet-api` thiếu `<scope>provided</scope>`, nên file JAR servlet sẽ bị đóng gói vào WAR và có thể xung đột với Tomcat. Spring 5.1 cũng cần Java 8 trở lên, không phải 1.7.*

### Bước 4: Cấu hình web.xml

File `web.xml` ánh xạ các request đến tới `DispatcherServlet`, front controller của Spring MVC.

```xml
<web-app xmlns="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html 
                        http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/web-app_3_0.xsd"
    version="3.0">
    
    <servlet>
        <servlet-name>gfg</servlet-name>
        <servlet-class>
            org.springframework.web.servlet.DispatcherServlet
        </servlet-class>
        <init-param>
            <param-name>contextConfigLocation</param-name>
            <param-value>/WEB-INF/gfg-servlet.xml</param-value>
        </init-param>
        <load-on-startup>1</load-on-startup>
    </servlet>

    <servlet-mapping>
        <servlet-name>gfg</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
</web-app>
```

### Bước 5: Cấu hình Spring MVC (gfg-servlet.xml)

File này bật:

- Component scanning
- MVC dựa trên annotation
- Phân giải view cho các file JSP

```xml
<beans xmlns="http://www.springframework.org/schema/beans/"
    xmlns:context="http://www.springframework.org/schema/context/"
    xmlns:mvc="http://www.springframework.org/schema/mvc/"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.springframework.org/schema/beans/ 
                        http://www.springframework.org/schema/beans//spring-beans.xsd
                        http://www.springframework.org/schema/mvc/ 
                        http://www.springframework.org/schema/mvc//spring-mvc.xsd
                        http://www.springframework.org/schema/context/ \
                        http://www.springframework.org/schema/context//spring-context.xsd">

    <context:component-scan base-package="com.gfg" />
     <bean
        class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix">
            <value>/WEB-INF/views/</value>
        </property>
        <property name="suffix">
            <value>.jsp</value>
        </property>
    </bean>
    <mvc:annotation-driven />
    
</beans>
```

> *Ghi chú của người dịch: các namespace XML trong `web.xml` và file này bị hỏng (thừa `/`, `//` trong đường dẫn xsd, `xsi` dùng https, có ký tự `\` lạc trong `schemaLocation`, `web.xml` dùng URL trang web của Oracle). Hãy dùng namespace chuẩn khi tự chạy.*

### Bước 6: Tạo class Model (Student)

Trường `rollNo` cố ý được để kiểu `String` để minh họa `NumberFormatException`.

```java
package com.gfg.model;
public class Student {

    private String firstName;
    private String lastName;
    private String rollNo;

    public Student(String firstName, String lastName,
                   String rollNo)
    {
        super();
        this.firstName = firstName;
        this.lastName = lastName;
        this.rollNo = rollNo;
    }

    public Student() {}

    public String getFirstName() { return firstName; }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getLastName() { return lastName; }

    public void setLastName(String lastName)
    {
        this.lastName = lastName;
    }

    public String getRollNo() { return rollNo; }

    public void setRollNo(String rollNo)
    {
        this.rollNo = rollNo;
    }
}
```

### Bước 7: Tạo Controller với xử lý exception ở mức method

- `LoginController` có hai method: `showForm` (GET) để hiển thị form đăng nhập, và `processForm` để xử lý dữ liệu form bằng `@ModelAttribute` và `Model`.
- Trường `rollNo` trong class `Student` là `String` nhưng được parse sang `int`, việc này có thể ném `NumberFormatException` nếu nó rỗng hoặc chứa chữ cái.
- Để xử lý, method `numberformatHandler` được khai báo với `@ExceptionHandler(NumberFormatException.class)` để bắt lỗi và cải thiện trải nghiệm người dùng.

```java
package com.gfg.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gfg.model.Student;

@Controller
public class LoginController {
    
    @RequestMapping("/login")
    public String showForm(Model theModel) {
        theModel.addAttribute("student", new Student());
        return "portal";
    }
    @RequestMapping("/welcome")
    public String processForm(@ModelAttribute("welcome") Student student, Model mod) {    
        mod.addAttribute("FirstName", student.getFirstName());
        mod.addAttribute("LastName", student.getLastName());        
        int n = Integer.parseInt(student.getRollNo());
        mod.addAttribute("RollNo", n);    
        return "welcome";
    }
      @ExceptionHandler(value = NumberFormatException.class)
    public String numberformatHandler(Model theModel) {        
        theModel.addAttribute("err", "NumberFormatException");
        return "error";
    }
}
```

> *Ghi chú của người dịch: method `@ExceptionHandler` không nhận được tham số `Model` như handler method thông thường (Spring truyền vào một model rỗng không dùng để render view), nên `${err}` trong `error.jsp` có thể trống. Cách chắc chắn hơn là trả về `ModelAndView`, ví dụ `ModelAndView mv = new ModelAndView("error"); mv.addObject("err", "NumberFormatException"); return mv;`.*

### Bước 8: Xử lý exception toàn cục dùng @ControllerAdvice

- Class `MyExceptionHandler` xử lý mọi exception trong ứng dụng và hiển thị trang lỗi thân thiện với người dùng.
- Nhờ thêm `@ControllerAdvice`, nó áp dụng cho mọi controller, cho phép Spring MVC dùng các method xử lý lỗi tùy chỉnh thay vì trang do server sinh ra. Đây là ví dụ về xử lý exception ở mức class.

```java
package com.gfg.errorhandler;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class MyExceptionHandler {
    
    @ExceptionHandler(value = NullPointerException.class)
    public String nullPointerHandler(Model theModel) {
        theModel.addAttribute("err", "NullPointerException");
        return "error";
    }
    
    @ExceptionHandler(value = Exception.class)
    public String AnyOtherHandler() {
        return "error";
    }
}
```

### Bước 9: Tạo các view JSP

File này trong thư mục `views` khai báo cổng đăng nhập của sinh viên.

**portal.jsp**

```html
<%@ taglib prefix="form" url="http://www.springframework.org/tags/form" %>  

 <html>  
<head>  
</head>  
<body>  
    <h1>Student Portal</h1>
    <form:form action="welcome" modelAttribute="student">  
       <label>First name:</label>
         <form:input path="firstName" />
        <br><br>  
        
         <label>Last name:</label> 
         <form:input path="lastName" />  
        <br><br>    
        
         <label>Roll No:</label>
          <form:input path="rollNo" /> 
         <br><br>    
     
        <input type="submit" value="Submit" />  
      
    </form:form>  
</body>  
</html>  
```

**welcome.jsp:**

Trang này trong thư mục `views` khai báo trang chào mừng của ứng dụng.

```html
<%@ taglib prefix="form" url="http://www.springframework.org/tags/form" %>  

 <html>  
<head>  
</head>  
<body>  
    <h1>Student Portal</h1>
    <form:form action="welcome" modelAttribute="student">  
       <label>First name:</label>
         <form:input path="firstName" />
        <br><br>  
        
         <label>Last name:</label> 
         <form:input path="lastName" />  
        <br><br>    
        
         <label>Roll No:</label>
          <form:input path="rollNo" /> 
         <br><br>    
     
        <input type="submit" value="Submit" />  
      
    </form:form>  
</body>  
</html>  
```

> *Ghi chú của người dịch:*
>
> - *Trong chỉ thị `taglib`, thuộc tính đúng là `uri`, không phải `url`; viết `url` sẽ làm JSP báo lỗi biên dịch.*
> - *`welcome.jsp` trong bài gốc bị chép nguyên từ `portal.jsp`. Trang chào mừng lẽ ra phải hiển thị các giá trị controller đã đưa vào model, ví dụ `${FirstName}`, `${LastName}`, `${RollNo}`. Ngoài ra, controller đặt tên model attribute là `"welcome"`, nên nếu dùng `<form:form modelAttribute="student">` trên trang này sẽ không tìm thấy bean `student`.*

**error.jsp**

Trang này là một trang xử lý exception đơn giản, hiển thị tên exception và thông báo cho người dùng biết có exception xảy ra.

```html
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
    <h1>Opps....</h1> 
    <h1> ${err} Exception caused</h1>
</body>
</html>
```

### Bước 10: Chạy ứng dụng

Deploy ứng dụng lên Apache Tomcat và truy cập:

http://localhost:8080/SpringMvcExceptionHandling/login

Nhập dữ liệu roll number không hợp lệ để kích hoạt exception.

![Screenshot20220305at120030AM-660x577](https://media.geeksforgeeks.org/wp-content/uploads/20250807162014708523/Screenshot20220305at120030AM-660x577.jpg)

Khi Roll No không hợp lệ:

![Screenshot20220305at120037AM-660x577](https://media.geeksforgeeks.org/wp-content/uploads/20250807163030117313/Screenshot20220305at120037AM-660x577.jpg)
*Exception xảy ra*

Điền dữ liệu đúng:

![Screenshot20220304at115959PM-660x577](https://media.geeksforgeeks.org/wp-content/uploads/20250807161726181122/Screenshot20220304at115959PM-660x577.jpg)

![Screenshot20220305at120005AM-660x577](https://media.geeksforgeeks.org/wp-content/uploads/20250807161913129010/Screenshot20220305at120005AM-660x577.jpg)
