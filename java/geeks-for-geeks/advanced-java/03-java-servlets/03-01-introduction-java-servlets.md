# Giới thiệu về Java Servlets

> Nguồn: https://www.geeksforgeeks.org/java/introduction-java-servlets/

Java Servlet là một chương trình Java chạy trên [web server](https://www.geeksforgeeks.org/node-js/web-server-and-its-type/) hoặc application server có hỗ trợ Java. Nó xử lý các request từ client và tạo response một cách động. Nhờ hiệu năng tốt và khả năng mở rộng, servlet là xương sống của nhiều ứng dụng Java phía server.

- Hoạt động ở phía server để quản lý vòng đời request-response.
- Có khả năng xử lý hiệu quả nhiều request từ client.
- Phù hợp để xây dựng các ứng dụng doanh nghiệp vững chắc và có khả năng mở rộng.

## Kiến trúc Servlet

Kiến trúc servlet mô tả cách server dùng servlet để xử lý request của client. Nó đi theo mô hình request-response, trong đó web container quản lý việc thực thi.

![Jsp-servlet-architecture](https://media.geeksforgeeks.org/wp-content/uploads/20250212150508046406/Jsp-servlet-architecture.webp)
*Kiến trúc Servlet*

### Luồng hoạt động của kiến trúc Servlet

Việc thực thi servlet về cơ bản gồm sáu bước:

- Client gửi một HTTP request.
- Web server hoặc Servlet container nhận request.
- Container xác định servlet được ánh xạ (map) với URL được yêu cầu.
- Container gọi method phù hợp của servlet, ví dụ `doGet()` hoặc `doPost()`.
- Servlet xử lý request và tạo response.
- Container gửi response trở lại client.

### Vì sao cần phần mở rộng phía server (Server-Side Extensions)

Các công nghệ phía server được dùng khi một ứng dụng web cần xử lý request trên server và tạo response động.

- Chúng cho phép ứng dụng xử lý request của người dùng.
- Chúng có thể tương tác với cơ sở dữ liệu và các service khác.
- Chúng có thể tạo HTML động hoặc các HTTP response khác.
- Chúng cho phép business logic được thực thi trên server.
- Java Servlets cung cấp một API phía server chuẩn cho ứng dụng web Java.

## Servlet Container

Servlet container, còn gọi là Servlet engine, cung cấp môi trường runtime cho servlet. Nó quản lý vòng đời servlet, xử lý request, tạo response, session, bảo mật và các dịch vụ khác của ứng dụng web.

Apache Tomcat là một Servlet container được dùng phổ biến.

### Các dịch vụ mà Servlet Container cung cấp

- **Quản lý vòng đời servlet:** nạp (load), khởi tạo, thực thi và hủy servlet.
- **Xử lý request và response:** tạo các đối tượng request và response rồi truyền chúng cho servlet.
- **Ánh xạ URL:** ánh xạ URL đến tới servlet phù hợp.
- **Quản lý session:** cung cấp API để duy trì session của client, thường thông qua `HttpSession`.
- **Bảo mật:** hỗ trợ xác thực (authentication), phân quyền (authorization) và các ràng buộc bảo mật.
- **Quản lý tài nguyên:** quản lý tài nguyên của ứng dụng web và các thành phần servlet.
- **Quản lý đồng thời:** xử lý nhiều request và gọi servlet khi cần.

## Các bước tạo một chương trình servlet cơ bản

Dưới đây là các bước cơ bản để tạo và chạy một chương trình servlet đơn giản bằng Java.

### Điều kiện tiên quyết

- [Cài JDK 17 trở lên (Java Development Kit)](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)
- [Cài Apache Tomcat server 10.1](https://www.geeksforgeeks.org/installation-guide/how-to-install-apache-tomcat-on-windows/)
- Cài một IDE như Eclipse hoặc IntelliJ IDEA.
- Dùng Jakarta Servlet API tương ứng với phiên bản Tomcat đã chọn.

### Bước 1: Tạo Dynamic Web Project (trong Eclipse)

- Mở Eclipse -> File -> New -> Dynamic Web Project
- Đặt tên project (ví dụ: HelloWorldServlet)
- Target runtime -> chọn Apache Tomcat
- Nhấn Finish

### Bước 2: Tạo lớp Servlet

- Chuột phải vào src -> New -> Servlet
- Đặt tên là HelloWorldServlet và nhấn Finish

**HelloWorldServlet.java**

```java
import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class HelloWorldServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
    throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><body><h1>Hello, World!</h1></body></html>");
    }
}
```

**Giải thích:** servlet này xử lý một GET request và gửi một HTML response về client. Nó đặt kiểu response là `text/html`, lấy `PrintWriter` rồi in thông điệp "Hello, World!" đơn giản bên trong các thẻ HTML.

### Bước 3: Chạy ứng dụng

Khởi động Tomcat server và mở:

http://localhost:8080/HelloWorldServlet/hello

### Cấu hình Servlet

Để deploy một servlet, bạn cần cấu hình nó trong file `web.xml`. File này ánh xạ URL tới servlet. Ví dụ:

**Cấu hình bằng XML (web.xml):**

```xml
<web-app xmlns="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
         xsi:schemaLocation="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html 
         http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/javaee/index.html/web-app_3_0.xsd" 
         version="3.0">

    <servlet>
        <servlet-name>HelloWorldServlet</servlet-name>
        <servlet-class>HelloWorldServlet</servlet-class>
    </servlet>

    <servlet-mapping>
        <servlet-name>HelloWorldServlet</servlet-name>
        <url-pattern>/hello</url-pattern>
    </servlet-mapping>

</web-app>
```

**Giải thích:** đây là file `web.xml` dùng để ánh xạ URL tới servlet. Vì vậy, khi bạn truy cập http://localhost:8080/yourApp/hello, servlet sẽ chạy và hiển thị "Hello, World!" trên trình duyệt.

**Cấu hình bằng Annotation (cách hiện đại)**

Từ Servlet 3.0, servlet còn có thể được cấu hình bằng annotation. Thay vì dùng `web.xml`, ta có thể cấu hình servlet bằng annotation `@WebServlet`.

```java
@WebServlet("/hello") 
public class HelloWorldServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><body><h1>Hello, World!</h1></body></html>");
    }
}
```

**Giải thích:** ở đây ta dùng annotation `@WebServlet("/hello")` để đăng ký servlet trực tiếp trong code (không cần `web.xml`). Nó ánh xạ servlet tới URL `/hello`.

### Vì sao nên dùng Java Servlet thay vì các công nghệ khác?

Servlet cung cấp một API chuẩn để xử lý HTTP request và response trong ứng dụng web Java.

- Cung cấp một mô hình lập trình phía server chuẩn.
- Vòng đời của chúng do Servlet container quản lý.
- Hỗ trợ xử lý request đặc thù của HTTP.
- Có thể duy trì session bằng `HttpSession`.
- Có thể làm việc với cơ sở dữ liệu và các service backend khác.
- Có thể tích hợp với filter, listener, JSP và các công nghệ Jakarta EE khác.

### Java Servlets và CGI

Bảng dưới đây cho thấy sự khác nhau giữa servlet và CGI.

| Servlet | CGI (Common Gateway Interface) |
| --- | --- |
| Servlet có tính di động (portable) và hiệu quả. | CGI không có tính di động. |
| Với Servlet, có thể chia sẻ dữ liệu. | Với CGI, không thể chia sẻ dữ liệu. |
| Servlet có thể giao tiếp trực tiếp với web server. | CGI không thể giao tiếp trực tiếp với web server. |
| Servlet ít tốn kém hơn CGI. | CGI tốn kém hơn Servlet. |
| Servlet có thể xử lý cookie. | CGI không thể xử lý cookie. |

### Các lớp và interface chính

Các lớp và interface có trong các package này gồm:

| Thành phần | Loại | Package |
| --- | --- | --- |
| Servlet | Interface | jakarta.servlet.* |
| ServletRequest | Interface | jakarta.servlet.* |
| ServletResponse | Interface | jakarta.servlet.* |
| GenericServlet | Class | jakarta.servlet.* |
| HttpServlet | Class | jakarta.servlet.http.* |
| HttpServletRequest | Interface | jakarta.servlet.http.* |
| HttpServletResponse | Interface | jakarta.servlet.http.* |
| Filter | Interface | jakarta.servlet.* |
| ServletConfig | Interface | jakarta.servlet.* |
