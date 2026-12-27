# ViewResolver trong Spring MVC

> Nguồn: https://www.geeksforgeeks.org/springboot/viewresolver-in-spring-mvc/

`ViewResolver` trong Spring MVC là thành phần chịu trách nhiệm ánh xạ các tên view logic do controller trả về tới các tài nguyên view thực tế như file JSP hoặc HTML. Nó giúp tách business logic khỏi tầng hiển thị bằng cách tự động xử lý việc phân giải view. Điều này giúp ứng dụng linh hoạt hơn và dễ bảo trì hơn.

- Nó chuyển các tên view logic (ví dụ: `"home"`) thành đường dẫn view thực tế (ví dụ: `/WEB-INF/views/home.jsp`).
- Các implementation phổ biến gồm `InternalResourceViewResolver` và `ThymeleafViewResolver`.
- Nó cho phép cấu hình prefix (tiền tố) và suffix (hậu tố) để đơn giản hóa việc quản lý file view.

### Điều kiện tiên quyết

- IDE Eclipse (bản EE)/STS
- Các file JAR của Spring
- Tomcat Apache bản mới nhất

> **Lưu ý:** ta sẽ dùng Spring Tool Suite 4 IDE cho project này. Tham khảo [bài này](https://www.geeksforgeeks.org/java/how-to-download-and-install-spring-tool-suite-spring-tools-4-for-eclipse-ide/) để cài STS trên máy.

## Cài đặt từng bước

Cài đặt `ViewResolver` trong Spring MVC từng bước gồm cấu hình `DispatcherServlet`, tạo controller và view, rồi thiết lập `ViewResolver` để ánh xạ tên view logic tới đường dẫn JSP thực tế.

### Bước 1: Tạo Dynamic Web Project trong STS

Tạo một [Dynamic Web Project](https://www.geeksforgeeks.org/java/how-to-create-a-dynamic-web-project-in-eclipse-spring-tool-suite/) trong STS IDE.

### Bước 2: Thêm các file JAR của Spring

Tải các file JAR của Spring và đặt chúng vào thư mục src > main > webapp > WEB-INF > lib.

### Bước 3: Cấu hình Apache Tomcat Server

[Cấu hình](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/) Apache Tomcat Server và liên kết nó với ứng dụng.

### Bước 4: Cấu hình Dispatcher Servlet

[DispatcherServlet](07-02-dispatcher-servlet.md) là một thành phần then chốt trong Spring MVC. Nó đóng vai trò front controller và quản lý luồng request. Giờ ta sẽ cấu hình Dispatcher Servlet cho ứng dụng Spring MVC: vào file src > main > webapp > WEB-INF > web.xml.

**web.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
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
        <!-- Provide a URL pattern -->
        <url-pattern>/</url-pattern>
    </servlet-mapping>
</web-app>
```

### Bước 5: Tạo file cấu hình Spring

Giờ vào src > main > webapp > WEB-INF và tạo một file XML. Thực chất đây là file cấu hình Spring giống như file `beans.xml`. Và tên file phải theo định dạng sau.

```
YourServletName-servlet.xml 
```

Ví dụ, với project này, tên file phải là

```
viewresolver-dispatcher-servlet.xml
```

Bạn có thể tạo một Spring Configuration File hoặc chỉ cần tạo một file XML đơn giản và thêm các dòng code dưới đây vào file đó.

**viewresolver-dispatcher-servlet.xml:**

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

> *Ghi chú của người dịch: các namespace XML trong bài này bị hỏng. Trang gốc có vẻ đã tự động thay `w3.org` thành `geeksforgeeks.org`, và `web.xml` dùng URL trang web của Oracle thay cho namespace. Khi tự chạy, hãy dùng namespace chuẩn:*
>
> - *Spring: `http://www.springframework.org/schema/beans`, `http://www.springframework.org/schema/context`*
> - *XML Schema instance: `http://www.w3.org/2001/XMLSchema-instance`*
> - *`web.xml`: như ở bài [07-05](07-05-create-first-view.md).*

### Bước 6: Tạo Spring MVC Controller

- Vào `src/main/java` và tạo một package controller mới (ví dụ `com.demo.controllers`), rồi tạo bên trong một class Java tên `DemoController`.
- Làm sao để báo cho Spring biết đây là class controller? Cách ta báo cho Spring là đánh dấu nó bằng [annotation @Controller](https://www.geeksforgeeks.org/advance-java/spring-boot-controller-annotation-with-example/).

```java
@Controller
public class DemoController {}
```

> **Lưu ý:** Spring sẽ tự động khởi tạo class có annotation `@Controller` và đăng ký class đó với Spring container.

Giờ hãy tạo một method đơn giản bên trong class Controller và đặt [annotation @RequestMapping](07-04-requestmapping-annotation.md) trước method như sau.

```java
// Annotation 
@RequestMapping("/hello")
public String helloWorld() {
    return "";
}
```

Trong câu lệnh return, ta phải trả về một view (trang web), để mỗi khi endpoint `/hello` được gọi, ta thấy kết quả trên trang web. Vậy hãy tạo View đầu tiên.

### Bước 7: Tạo View

- Vào src > main > webapp > WEB-INF > chuột phải > New > Folder và đặt tên thư mục là `views`.
- Sau đó views > chuột phải > New > JSP File và đặt tên cho view đầu tiên. Ở đây ta đặt tên là `demo.jsp`.

**demo.jsp:**

```html
<!DOCTYPE html>
<html>
<body bgcolor="green">
    <h1>Hello GeeksforGeeks!</h1>
</body>
</html>
```

Giờ vào class `DemoController`, bên trong method `helloWorld()` ta trả về một giá trị như sau.

```java
return "/WEB-INF/views/demo.jsp";
```

Ta vừa cung cấp đường dẫn tới view.

**DemoController.java:**

```java
package com.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class DemoController {

    @RequestMapping("/hello") public String helloWorld(){
        return "/WEB-INF/views/demo.jsp";
    }
}
```

### Bước 8: Chạy ứng dụng Spring MVC

Để chạy ứng dụng Spring MVC, chuột phải vào project > Run As > Run on Server. Và chạy ứng dụng như trong hình dưới đây:

![Runtheapplication](https://media.geeksforgeeks.org/wp-content/uploads/20250320160846169379/Runtheapplication.png)

Sau đó dùng URL sau để chạy controller

http://localhost:8080/springmvc-view-resolver/hello

**Kết quả:**

![output](https://media.geeksforgeeks.org/wp-content/uploads/20250320161012271598/output.png)

## Hiểu vấn đề của đường dẫn hardcode

Vậy project trên có vấn đề gì? Hãy quay lại file `DemoController.java`, vấn đề nằm ở dòng code này:

```java
return "/WEB-INF/views/demo.jsp";
```

- Hardcode toàn bộ đường dẫn view trong controller khiến ứng dụng bị liên kết chặt. Nếu vị trí hoặc phần mở rộng của JSP thay đổi, bạn sẽ phải sửa mọi controller.
- `ViewResolver` giải quyết vấn đề này bằng cách cho phép bạn chỉ trả về tên view (ví dụ: `"demo"`), còn nó xử lý đường dẫn và phần mở rộng thông qua cấu hình tập trung — giúp ứng dụng dễ bảo trì hơn.

![Prefix-suffix](https://media.geeksforgeeks.org/wp-content/uploads/20250807154116452125/Prefix-suffix.png)
*Đường dẫn*

Và ta gọi chúng lần lượt là prefix và suffix.

### Bước 9: Cập nhật DemoController.java

Vào file `DemoController.java` và sửa code như đoạn dưới đây.

**DemoController.java đã sửa:**

```java
package com.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class DemoController {

    @RequestMapping("/hello") public String helloWorld(){
        return "demo";
    }
}
```

Ở đây ta chỉ trả về tên trang, không có gì khác.

> **Lưu ý:** tên file được trả về và tên View phải giống nhau vì ta trả về trang web đó từ handler method của controller.

Cấu hình `ViewResolver` bên trong file cấu hình Spring (tức `viewresolver-dispatcher-servlet.xml`).

### Bước 10: Sửa viewresolver-dispatcher-servlet.xml

Thêm các dòng code dưới đây:

```xml
<bean id = 'viewResolver' class = "org.springframework.web.servlet.view.InternalResourceViewResolver">
 <property name="prefix" value="/WEB-INF/views/"/>
 <property name="suffix" value=".jsp"/>
</bean>
```

Đây chính là điều ta đã bàn ở trên, và nó hoàn toàn là khái niệm [Dependency Injection dựa trên Setter](https://www.geeksforgeeks.org/advance-java/spring-dependency-injection-by-setter-method/) trong Spring framework.

**viewresolver-dispatcher-servlet.xml:**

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
  
  <!-- Configure ViewResolver -->
  <bean id = 'viewResolver' class = "org.springframework.web.servlet.view.InternalResourceViewResolver">
    <property name="prefix" value="/WEB-INF/views/"/>
    <property name="suffix" value=".jsp"/>
  </bean>

</beans>
```

Giờ bên trong thuộc tính `value` này, bạn có thể thay đổi theo yêu cầu bao nhiêu lần tùy ý. Giờ chạy ứng dụng Spring và kết quả sẽ như sau.

**Kết quả:**

![output](https://media.geeksforgeeks.org/wp-content/uploads/20250320161150014787/output.png)
*Kết quả*
