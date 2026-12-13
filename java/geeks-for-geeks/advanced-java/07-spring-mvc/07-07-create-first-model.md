# Cách tạo Model đầu tiên trong Spring MVC

> Nguồn: https://www.geeksforgeeks.org/advance-java/how-to-create-your-first-model-in-spring-mvc/

Spring MVC là một Web MVC framework mạnh mẽ để xây dựng ứng dụng web. Nó được thiết kế xoay quanh mẫu Model-View-Controller (MVC), chia ứng dụng thành ba thành phần chính: Model, View và Controller.

- Model được dùng để truyền dữ liệu từ controller sang view.
- Dùng interface `Model` để lưu các cặp key-value.
- Dữ liệu có thể được truy cập trong JSP bằng Expression Language (EL).

### Điều kiện tiên quyết

- [Eclipse (bản EE)](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/)
- Các file JAR của Spring
- [Apache Tomcat](https://www.geeksforgeeks.org/installation-guide/how-to-install-apache-tomcat-on-windows/)

## Cài đặt từng bước

Sau đây là các bước để cài đặt model đầu tiên trong Spring MVC:

### Bước 1: Tạo Dynamic Web Project

- Mở STS/Eclipse
- Tạo một Dynamic Web Project
- Đảm bảo cấu trúc project được tạo đúng

### Bước 2: Thêm các file JAR của Spring

- Tải các JAR Spring cần thiết
- Vào: src > main > webapp > WEB-INF > lib
- Dán tất cả file JAR vào thư mục này

### Bước 3: Cấu hình Apache Tomcat Server

- Thêm Tomcat server vào IDE
- Cấu hình nó với project của bạn
- Đảm bảo server khởi động thành công

### Bước 4: Cấu hình Dispatcher Servlet (web.xml)

- Vào file: src > main > webapp > WEB-INF > web.xml.
- Thêm cấu hình servlet

**File: web.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns:xsi="https://www.geeksforgeeks.org/2001/XMLSchema-instance/"
         xmlns="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html"
         xsi:schemaLocation="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html 
                             http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html/web-app_4_0.xsd"
    id="WebApp_ID" version="4.0">
    <display-name>springmvc-view-resolver</display-name>
    <welcome-file-list>
        <welcome-file>index.html</welcome-file>
        <welcome-file>index.jsp</welcome-file>
        <welcome-file>index.htm</welcome-file>
        <welcome-file>default.html</welcome-file>
        <welcome-file>default.jsp</welcome-file>
        <welcome-file>default.htm</welcome-file>
    </welcome-file-list>

    <absolute-ordering />

    <servlet>
        <!-- Provide a Servlet Name -->
        <servlet-name>viewresolver-dispatcher</servlet-name>
        <!-- Provide a fully qualified path to the DispatcherServlet class -->
        <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>

    <servlet-mapping>
        <!-- Provide a Servlet Name that you want to map -->
        <servlet-name>viewresolver-dispatcher</servlet-name>
        <!-- Provide a url pattern -->
        <url-pattern>/demo.com/*</url-pattern>
    </servlet-mapping>

</web-app>
```

> **Lưu ý:** bạn nên nắm rõ [DispatcherServlet trong Spring là gì](07-02-dispatcher-servlet.md) vì đây là khái niệm quan trọng cần hiểu trước khi đi tiếp.

### Bước 5: Tạo file cấu hình Spring

- Vào: src > main > webapp > WEB-INF và tạo một file XML
- Tạo file: `viewresolver-dispatcher-servlet.xml`

Tên file phải theo định dạng:

```
YourServletName-servlet.xml 
```

Ví dụ: với project này, tên file phải là

```
viewresolver-dispatcher-servlet.xml 
```

Bạn có thể tạo một Spring Configuration File hoặc chỉ cần tạo một file XML đơn giản và thêm các dòng code dưới đây vào file đó.

**File: viewresolver-dispatcher-servlet.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.geeksforgeeks.org/2001/XMLSchema-instance/"
       xmlns:context="http://www.springframework.org/schema/context/"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
        https://www.springframework.org/schema/beans/spring-beans.xsd
        http://www.springframework.org/schema/context/
        https://www.springframework.org/schema/context/spring-context.xsd">
  
  <!-- This Line is used for scanning all the packages that have controller classes -->
  <context:component-scan base-package="com.demo.controllers"></context:component-scan>

</beans>
```

> *Ghi chú của người dịch:*
>
> - *Các namespace XML trong bài này bị hỏng giống bài [ViewResolver](07-06-viewresolver.md); hãy dùng namespace chuẩn.*
> - *File cấu hình này chưa có bean `InternalResourceViewResolver`, nên khi controller trả về `"demo"`, Spring không tìm được `/WEB-INF/views/demo.jsp`. Hãy thêm bean view resolver như ở Bước 10 của bài [ViewResolver](07-06-viewresolver.md).*

### Bước 6: Tạo class Controller

- Vào: `src/main/java`
- Tạo package (ví dụ: `com.demo.controllers`)
- Tạo class `DemoController`
- Đánh annotation `@Controller`

```java
@Controller
public class DemoController {}
```

> **Lưu ý:** Spring sẽ tự động khởi tạo class có annotation `@Controller` và đăng ký class đó với Spring container.

- Dùng `@RequestMapping("/hello")`
- Trả về tên view `"demo"`

```java
// Annotation 
@RequestMapping("/hello")
// Method 
public String helloWorld() 
{
return "";
}
```

Trong câu lệnh return, ta phải trả về một view (trang web), để mỗi khi endpoint `/hello` được gọi, ta thấy kết quả trên trang web. Vậy hãy tạo View đầu tiên.

### Bước 7: Tạo View (trang JSP)

- Vào: `WEB-INF`
- Tạo thư mục: `views`
- Tạo file: `demo.jsp`

**File: demo.jsp:**

```html
<!DOCTYPE html>
<html>
<body>
    <h1 align="center">GeeksforGeeks Welcome Page!</h1>
</body>
</html>
```

Giờ vào class `DemoController`, bên trong method `helloWorld()` ta trả về một giá trị như sau.

```java
return "demo";
```

**File: DemoController.java:**

```java
// Java Program to Illustrate DemoController Class

package com.demo.controllers;

// Importing required classes
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

// Class
@Controller
public class DemoController {

    // Method
    @RequestMapping("/hello") public String helloWorld()
    {
        // Just return the page name
        // No Path, no extension
        return "demo";
    }
}
```

### Bước 8: Tạo Model và gửi dữ liệu

Sửa method của controller:

- Thêm tham số `Model`
- Thêm dữ liệu: `model.addAttribute("myNameValue", myName)`
- Tạo dữ liệu: `String myName = "Amiya Rout"`

**File: DemoController.java:**

```java
package com.demo.controllers;

// Importing required classes 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

// Class 
@Controller
public class DemoController {

    // Method 
    @RequestMapping("/hello")
    public String helloWorld(Model model) {
      
        // Sending data to view (jsp page)
        String myName = "Amiya Rout";
        model.addAttribute("myNameValue", myName);
        
        // Just return the page name
        // No Path, no extension
        return "demo";
    }

}
```

### Bước 9: Hiển thị dữ liệu trong JSP

- Dùng Expression Language (EL)
- Để hiển thị dữ liệu bên trong trang JSP, ta phải sửa trang `demo.jsp`.
- Có thể làm bằng dòng code sau

```
${myNameValue}
```

Code đầy đủ của `demo.jsp` như dưới đây là xong.

```html
<!DOCTYPE html>
<html>
<body>
    <h1 align="center">GeeksforGeeks Welcome Page!</h1>
    <hr>
    My name is: ${myNameValue}
</body>
</html>
```

### Bước 10: Chạy ứng dụng

- Chuột phải vào project -> Run on Server

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220219235405/dispatcher-servelet-31.png)

Sau đó dùng URL sau để chạy controller

http://localhost:8080/springmvc-view-resolver/demo.com/hello

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220327231201/output-model-spring-mvc.png)
