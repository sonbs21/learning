# ServletConfig và ServletContext trong Java Servlet

> Nguồn: https://www.geeksforgeeks.org/java/difference-between-servletconfig-and-servletcontext-in-java-servlet/

`ServletConfig` và `ServletContext` là các interface quan trọng trong Java Servlets, dùng cho việc cấu hình và giao tiếp. `ServletConfig` dùng để lưu các tham số khởi tạo riêng của một servlet, còn `ServletContext` dùng để chia sẻ dữ liệu trên toàn bộ ứng dụng. Kết hợp lại, chúng giúp quản lý cấu hình và cho phép các servlet giao tiếp với nhau.

- Servlet Config giữ dữ liệu cấu hình riêng cho một servlet duy nhất và được khởi tạo một lần.
- Servlet Context lưu dữ liệu dùng chung cho toàn ứng dụng và được chia sẻ giữa tất cả servlet.

## ServletConfig

[ServletConfig](https://www.geeksforgeeks.org/java/servletconfig-in-servlet/) là một đối tượng chứa các tham số khởi tạo cho một servlet cụ thể. Nó được servlet container tạo ra và truyền cho servlet trong quá trình khởi tạo.

- Được khai báo bên trong `<servlet>` trong `web.xml`
- Mỗi servlet có một đối tượng `ServletConfig` riêng
- Truy cập bằng `getServletConfig()`

**Cú pháp**

```java
ServletConfig config = getServletConfig();
String value = config.getInitParameter("param-name");
```

**Ví dụ:** ví dụ sau minh họa cách dùng `ServletConfig` để cung cấp các tham số khởi tạo riêng cho servlet, chỉ một servlet duy nhất truy cập được.

**web.xml**

```xml
<servlet>
    <servlet-name>RecruiterServlet</servlet-name>
    <servlet-class>RecruiterServlet</servlet-class>

    <init-param>
        <param-name>Email</param-name>
        <param-value>recruiter@jobportal.com</param-value>
    </init-param>
</servlet>
```

**RecruiterServlet.java**

```java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class RecruiterServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        ServletConfig config = getServletConfig();
        String email = config.getInitParameter("Email");

        PrintWriter out = response.getWriter();
        out.println("Recruiter Contact Email: " + email);
    }
}
```

**Kết quả:**

```
Recruiter Contact Email: recruiter@jobportal.com
```

**Giải thích:**

- Đối tượng `ServletConfig` được tạo cho mỗi servlet
- Tham số `Email` chỉ có ở `RecruiterServlet`
- Một servlet khác có thể có tham số cùng tên với giá trị khác

## ServletContext

[ServletContext](https://www.geeksforgeeks.org/java/servletconfig-in-servlet/) là một đối tượng chứa thông tin cấu hình cho toàn ứng dụng. Nó được chia sẻ giữa tất cả servlet trong ứng dụng web.

- Cấu hình cho toàn ứng dụng
- Khai báo bằng `<context-param>` trong `web.xml`
- Mỗi ứng dụng chỉ có một đối tượng `ServletContext`
- Truy cập bằng `getServletContext()`

**Cú pháp**

```java
ServletContext context = getServletContext();
String value = context.getInitParameter("param-name");
```

**Ví dụ:** ví dụ này minh họa cách dùng `ServletContext` để chia sẻ dữ liệu cấu hình cho toàn ứng dụng mà mọi servlet đều truy cập được.

**web.xml**

```xml
<context-param>
    <param-name>WebsiteName</param-name>
    <param-value>NewWebsite.tg</param-value>
</context-param>
```

**AnyServlet.java**

```java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class AnyServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        ServletContext context = getServletContext();
        String website = context.getInitParameter("WebsiteName");

        PrintWriter out = response.getWriter();
        out.println("Website Name: " + website);
    }
}
```

**Kết quả:**

```
Website Name: NewWebsite.tg
```

**Giải thích:**

- Đối tượng `ServletContext` được chia sẻ trên toàn bộ ứng dụng
- Tham số `WebsiteName` được mọi servlet truy cập
- Khai báo một lần trong `web.xml`, tránh trùng lặp

## So sánh ServletConfig và ServletContext

| ServletConfig | ServletContext |
| --- | --- |
| `ServletConfig` dành riêng cho từng servlet | `ServletContext` dành cho toàn bộ ứng dụng |
| Tham số của `ServletConfig` nằm dưới dạng cặp name-value trong `<init-param>` bên trong `<servlet>`. | Tham số của `ServletContext` nằm dưới dạng cặp name-value trong `<context-param>`, nằm ngoài `<servlet>` và bên trong `<web-app>` |
| Đối tượng `ServletConfig` lấy bằng method `getServletConfig()`. | Đối tượng `ServletContext` lấy bằng method `getServletContext()`. |
| Mỗi servlet có một đối tượng `ServletConfig` riêng. | Chỉ có một đối tượng `ServletContext`, được các servlet khác nhau trong ứng dụng dùng chung. |
| Dùng `ServletConfig` khi chỉ một servlet cần thông tin đó. | Dùng `ServletContext` khi cả ứng dụng cần dùng chung thông tin đó. |
