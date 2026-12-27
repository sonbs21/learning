# Annotation @RequestMapping trong Spring kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-requestmapping-annotation-with-example/

Annotation [@RequestMapping](https://www.geeksforgeeks.org/springboot/spring-boot-requestmapping/) trong Spring MVC được dùng để ánh xạ HTTP request tới các handler method hoặc class controller cụ thể. Nó định nghĩa URL path, HTTP method và các điều kiện request khác để xử lý request đến. Điều này giúp định tuyến request của client tới business logic phù hợp một cách có cấu trúc.

- Có thể áp dụng ở cả mức class và mức method để định nghĩa URL pattern
- Làm việc với GET, POST, PUT, DELETE thông qua thuộc tính hoặc các annotation chuyên biệt

**Ví dụ thực tế:** trong một ứng dụng thương mại điện tử, `@RequestMapping("/products")` có thể ánh xạ mọi request liên quan tới sản phẩm, còn các method như `@RequestMapping(value="/add", method=POST)` xử lý việc thêm sản phẩm mới, trong khi `/list` lấy toàn bộ sản phẩm hiện có.

## Annotation @RequestMapping ở mức method

### Bước 1: Tạo Dynamic Web Project

Tạo một Dynamic Web Project trong STS/Eclipse.

- Vào File -> New -> Dynamic Web Project
- Đặt tên project và chọn Apache Tomcat
- Việc này thiết lập cấu trúc ứng dụng web cơ bản

### Bước 2: Thêm các file JAR của Spring

Thêm các thư viện Spring framework cần thiết.

- Tải các JAR của Spring từ repository
- Đặt chúng vào `/WEB-INF/lib`
- Bật các tính năng Spring MVC trong project

### Bước 3: Cấu hình Tomcat Server

- Vào Properties -> Targeted Runtimes
- Chọn Apache Tomcat
- Chạy project bằng Run on Server

### Bước 4: Cấu hình web.xml

`DispatcherServlet` là front controller trong Spring MVC, định tuyến các HTTP request đến tới các handler method phù hợp. Hãy cấu hình nó trong file `web.xml`.

Vào file `src/main/webapp/WEB-INF/web.xml` và thêm cấu hình sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
            http://xmlns.jcp.org/xml/ns/javaee
            http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">
   
  <display-name>myfirst-mvc-project</display-name>
  <welcome-file-list>
    <welcome-file>index.html</welcome-file>
    <welcome-file>index.jsp</welcome-file>
    <welcome-file>index.htm</welcome-file>
    <welcome-file>default.html</welcome-file>
    <welcome-file>default.jsp</welcome-file>
    <welcome-file>default.htm</welcome-file>
  </welcome-file-list>
   
  <servlet>
      <!-- Provide a Servlet Name -->
    <servlet-name>frontcontroller-dispatcher</servlet-name>
    <!-- Provide a fully qualified path to the DispatcherServlet class -->
    <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
    <load-on-startup>1</load-on-startup>
  </servlet>
   
  <servlet-mapping>
      <!-- Provide a Servlet Name that you want to map -->
    <servlet-name>frontcontroller-dispatcher</servlet-name>
    <!-- Provide a URL pattern -->
    <url-pattern>/student.com/*</url-pattern>
  </servlet-mapping>
   
</web-app>
```

- `DispatcherServlet` được ánh xạ tới `/student.com/*`, nghĩa là mọi request bắt đầu bằng `/student.com/` sẽ do các Spring MVC controller xử lý.
- Spring tự động tìm file cấu hình tên `frontcontroller-dispatcher-servlet.xml`.

### Bước 5: Cấu hình frontcontroller-dispatcher-servlet.xml

Vào thư mục `src/main/webapp/WEB-INF` và tạo một file XML tên `frontcontroller-dispatcher-servlet.xml`. Thêm cấu hình sau:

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

> *Ghi chú của người dịch: namespace trong bài gốc thừa dấu `/` ở cuối và `xmlns:xsi` dùng https; namespace chuẩn là `http://www.springframework.org/schema/beans`, `http://www.springframework.org/schema/context` và `http://www.w3.org/2001/XMLSchema-instance`.*

`component-scan` đảm bảo Spring quét package `com.student.controllers` để tìm các class có annotation.

### Bước 6: Tạo class Controller

Tạo `DemoController` trong package đã chỉ định.

- Đánh annotation `@Controller` cho class
- Khai báo nó là một Spring MVC controller

```java
package com.student.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DemoController {

    @ResponseBody
    @RequestMapping("/hello")
    public String helloWorld() {
        return "Hello World!";
    }
}
```

- Annotation `@RequestMapping("/hello")` ánh xạ URL `/hello` tới method `helloWorld()`.
- Annotation `@ResponseBody` cho biết giá trị trả về của method sẽ là response body.

### Bước 7: Chạy ứng dụng

Chuột phải vào project và chọn Run As > Run on Server.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220219235405/dispatcher-servelet-31.png)

Dùng URL sau để truy cập controller:

http://localhost:8080/myfirst-mvc-project/student.com/hello

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220220114654/run-mvc-controller.png)

Annotation `@RequestMapping` ở mức class ánh xạ một request path hoặc pattern cụ thể lên một controller. Sau đó bạn có thể áp dụng thêm các annotation ở mức method để ánh xạ cụ thể hơn tới từng handler method.

### Multi-Action Controller

Trong ví dụ này, ta sẽ tạo một Multi-Action Controller. Đó là một cách cài đặt Controller cho phép nhiều loại request được xử lý bởi cùng một class. Nghĩa là bên trong một class controller ta có thể có nhiều handler method như sau.

### Bước 8: Thêm @RequestMapping ở mức class

- Thêm `@RequestMapping("/boys")` ở mức class
- Mọi method đều kế thừa base path này

### Bước 9: Thêm nhiều handler method

Xử lý nhiều request trong cùng một controller.

- `/boys/hello` -> trả về "Hello World!"
- `/boys/geeksforgeeks` -> trả về thông điệp chào mừng
- Cải thiện cách tổ chức và khả năng tái sử dụng

```java
package com.student.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/boys")
public class DemoController {

    @ResponseBody
    @RequestMapping("/hello")
    public String helloWorld() {
        return "Hello World!";
    }

    @ResponseBody
    @RequestMapping("/geeksforgeeks")
    public String welcomeGfgMessage() {
        return "Welcome to GeeksforGeeks";
    }
}
```

### Bước 10: Kiểm tra các URL đã cập nhật

Kiểm tra việc dùng đúng endpoint.

- URL cũ: `/student.com/hello`
- URL đúng: `/student.com/boys/hello`
- `/student.com/boys/geeksforgeeks`

![Run Your Spring MVC Controller](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220219235405/dispatcher-servelet-31.png)

Giờ nếu bạn dùng URL "http://localhost:8080/myfirst-mvc-project/student.com/hello" để chạy controller, bạn sẽ nhận được cảnh báo sau và không có response nào

```
WARNING: No mapping for GET /myfirst-mvc-project/student.com/hello
```

Để chạy controller, bạn phải truy cập URL sau

http://localhost:8080/myfirst-mvc-project/student.com/boys/hello

Tương tự, với handler method `welcomeGfgMessage()`, bạn phải truy cập URL sau

http://localhost:8080/myfirst-mvc-project/student.com/boys/geeksforgeeks
