# Java Servlet Filter

> Nguồn: https://www.geeksforgeeks.org/java/java-servlet-filter/

Java Servlet Filter được dùng để chặn (intercept) và xử lý request và response trước khi chúng tới một tài nguyên như Servlet hoặc JSP. Nó giúp thực hiện các tác vụ tiền xử lý (pre-processing) và hậu xử lý (post-processing) trong ứng dụng web. Filter là một phần của đặc tả servlet và hoạt động trong suốt (transparent) trong chu trình request-response.

- Dùng cho các tác vụ như xác thực, ghi log và kiểm tra dữ liệu.
- Có thể sửa đổi request/response trước khi gửi tới tài nguyên đích.
- Được áp dụng cho Servlet, JSP hoặc tài nguyên tĩnh thông qua cấu hình.

## Servlet Filter trong ứng dụng web

Servlet Filter đóng vai trò trung gian, chặn request của client trước khi chúng tới các tài nguyên (Servlet/JSP/file tĩnh) và xử lý response trước khi gửi về client.

![JavaServletfilter](https://media.geeksforgeeks.org/wp-content/uploads/20251003143955028170/JavaServletfilter.jpg)
*Servlet – filter*

## Vòng đời của Servlet Filter

Vòng đời của Servlet Filter tương tự như của Servlet:

- **Tạo instance (Instantiate):** đối tượng filter được container tạo ra.
- **Khởi tạo (init):** được gọi một lần để cấu hình hoặc cấp phát tài nguyên.
- **Lọc (doFilter):** được gọi cho mỗi request, cho phép tiền xử lý và hậu xử lý.
- **Hủy (destroy):** được gọi một lần trước khi filter bị gỡ bỏ, để giải phóng tài nguyên.

## Các interface liên quan tới Filter

Tất cả các interface này đều có trong package `javax.servlet`; hãy cùng tìm hiểu lần lượt từng cái.

### 1. Filter

- `Filter` là một interface được định nghĩa trong package `javax.servlet`.
- Mọi filter tự viết đều phải implement interface này để làm việc được với servlet container.
- Interface `Filter` cung cấp ba method vòng đời chính: `init()`, `doFilter()` và `destroy()`.

**Ví dụ:**

```java
public interface Filter {
    void init(FilterConfig config) throws ServletException;
    void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException;
    void destroy();
}
```

### Các method của interface Filter

Đây là các method của interface `Filter` trong Java Servlet (`javax.servlet.Filter` / `jakarta.servlet.Filter`).

- **init(FilterConfig config):** khởi tạo filter một lần trong lúc khởi động.
- **doFilter(ServletRequest request, ServletResponse response, FilterChain chain):** method cốt lõi để xử lý request/response; gọi `chain.doFilter()` để chuyển quyền điều khiển.
- **destroy():** dọn dẹp tài nguyên trước khi filter bị gỡ bỏ.

> **Lưu ý:**
>
> - Thông tin filter phải được khai báo trong `web.xml`.
> - Filter được ánh xạ với một hoặc nhiều servlet.

### 2. Cấu hình Filter (web.xml)

Filter có thể được cấu hình trong `web.xml` hoặc qua annotation (`@WebFilter`).

```xml
<filter>
    <filter-name>f1</filter-name>
    <filter-class>MyBlockFilter</filter-class>
</filter>

<filter-mapping>
    <filter-name>f1</filter-name>
    <url-pattern>/servlet1</url-pattern>
</filter-mapping>

<servlet>
    <servlet-name>HelloServlet</servlet-name>
    <servlet-class>HelloServlet</servlet-class>
</servlet>

<servlet-mapping>
    <servlet-name>HelloServlet</servlet-name>
    <url-pattern>/servlet1</url-pattern>
</servlet-mapping>
```

**Giải thích:** cấu hình này khai báo một filter `f1` (`MyBlockFilter`) và một servlet `HelloServlet`, cả hai cùng được ánh xạ tới URL pattern `/servlet1`. Khi có request tới `/servlet1`, nó đi qua filter trước rồi mới tới servlet.

### 3. FilterChain

`FilterChain` là một interface do servlet container cung cấp. Filter dùng nó để chuyển request và response tới filter kế tiếp trong chuỗi, hoặc tới tài nguyên đích (như servlet hay JSP) nếu nó là filter cuối cùng trong chuỗi.

### Method của FilterChain

**void doFilter(ServletRequest request, ServletResponse response):** method `doFilter()` xử lý request đi vào và response đi ra trong một filter. Nó cho phép bạn sửa đổi hoặc kiểm tra dữ liệu trước khi chuyển quyền điều khiển cho tài nguyên kế tiếp trong chuỗi.

```java
void doFilter(ServletRequest request, ServletResponse response) throws IOException, ServletException; 
```

## Các loại Filter

Ta có thể phát triển ba loại filter như sau:

**1. Request Filter:** chỉ chứa logic tiền xử lý request.

Ví dụ: filter đếm số request, filter xác thực (authentication), filter phân quyền (authorization), filter kiểm tra dữ liệu (validation), …

**2. Response Filter:** chỉ chứa logic xử lý sau khi response được tạo.

Ví dụ: filter chuyển đổi (conversion), filter nén (compression), …

**3. Request-Response Filter:** chứa cả logic tiền xử lý request lẫn logic xử lý sau khi tạo response.

Ví dụ: filter ghi log – ghi chi tiết request trước khi xử lý và ghi chi tiết response sau khi xử lý.

## Project ví dụ – Chặn địa chỉ IP

Trong ví dụ này, ta sẽ tạo một ứng dụng web đơn giản dùng Filter để chặn truy cập dựa trên địa chỉ IP của client. Nếu địa chỉ IP là `"127.0.0.1"` (localhost), người dùng sẽ không truy cập được trang.

### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse IDE.
- Vào File -> New -> Dynamic Web Project.
- Nhập Project Name: IPBlockFilterProject.
- Target Runtime: Apache Tomcat (chọn phiên bản đã cài).
- Dynamic Web Module version: 3.1 (hoặc tương thích).
- Nhấn Finish.

### Bước 2: Tạo `index.html`

Tạo file index -> `WebContent->index.html`

**index.html**

```html
<!DOCTYPE html>
<html>
<head>
    <title>IP Block Filter</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>

    <a href="servlet1">Click Here</a>

</body>
</html>
```

**Giải thích:** định nghĩa một trang HTML cơ bản với các thẻ meta và một liên kết để gọi `servlet1`, cùng một form rỗng. Tuy nhiên, nó có các lỗi HTML như trùng thẻ `<body>` và các phần tử không được đóng.

> *Ghi chú của người dịch: đoạn code hiện tại trên trang gốc không còn form rỗng hay lỗi HTML nào; phần giải thích này có vẻ viết cho phiên bản code cũ.*

### Bước 3: Tạo lớp Filter

Tạo servlet filter trong -> src -> chuột phải -> New -> Class -> MyBlockFilter.

**MyBlockFilter.java**

```java
package com.example.filter;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.*;

public class MyBlockFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        String ip = req.getRemoteAddr();
        PrintWriter out = resp.getWriter();

        if (ip.equals("127.0.0.1")) {
            out.print("<h2>Your IP address is blocked by this website</h2>");
        } else {
            chain.doFilter(req, resp); // Forward request to next filter or servlet
        }
    }

    @Override
    public void destroy() {}
}
```

**Giải thích:** `MyBlockFilter` implement interface `Filter`, trong đó `init()` chạy một lần và `destroy()` được gọi khi filter bị gỡ bỏ. Method `doFilter()` kiểm tra IP của client, chặn `127.0.0.1`, còn lại thì cho request đi tiếp.

### Bước 4: Tạo Servlet

Tạo Servlet trong -> src -> chuột phải -> New -> Class -> HelloServlet

**HelloServlet.java**

```java
package com.example.servlet;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.*;
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.print("<h2>Hello Client, welcome to my Website...</h2>");
    }
}
```

**Giải thích:** `HelloServlet` kế thừa `HttpServlet` và xử lý GET request bằng cách override `doGet()`, trong đó nó đặt kiểu response là HTML và dùng `PrintWriter` để gửi output về client. Nó trả về thông điệp đơn giản "Hello Client welcome to my Website." và được ánh xạ tới một URL qua `web.xml` hoặc annotation.

### Bước 5: Cấu hình web.xml

Tạo file cấu hình trong -> WebContent -> WEB-INF -> web.xml

```xml
<web-app version="2.5"  
xmlns="http://java.sun.com/xml/ns/javaee"  
xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"  
xsi:schemaLocation="http://java.sun.com/xml/ns/javaee  
http://java.sun.com/xml/ns/javaee/web-app_2_5.xsd">

  <!-- Servlet -->
  <servlet>
    <servlet-name>HelloServlet</servlet-name>
    <servlet-class>com.filter.HelloServlet</servlet-class>
  </servlet>

  <servlet-mapping>
    <servlet-name>HelloServlet</servlet-name>
    <url-pattern>/servlet1</url-pattern>
  </servlet-mapping>

  <!-- Filter -->
  <filter>
    <filter-name>f1</filter-name>
    <filter-class>com.filter.MyBlockFilter</filter-class>
  </filter>

  <filter-mapping>
    <filter-name>f1</filter-name>
    <url-pattern>/servlet1</url-pattern>
  </filter-mapping>

</web-app>
```

**Giải thích:** cấu hình `web.xml` này khai báo servlet `HelloServlet` ánh xạ tới `/servlet1` và filter `f1` (`MyBlockFilter`) cũng ánh xạ tới cùng URL đó, nên mọi request tới `/servlet1` đều đi qua filter trước khi tới servlet.

> *Ghi chú của người dịch: trong code của bài gốc, package của các lớp là `com.example.filter` / `com.example.servlet`, nhưng `web.xml` lại dùng `com.filter.*`. Khi tự chạy, hãy sửa `<servlet-class>` và `<filter-class>` cho khớp với package thật.*

### Bước 6: Đổi port của Tomcat

Mặc định Tomcat chạy trên port 8080. Ở đây ta đổi sang 2021:

- Trong Eclipse -> tab Servers -> nhấp đúp vào Tomcat -> Ports -> đổi HTTP/1.1 thành 2021.
- Khởi động lại Tomcat.

### Bước 7: Deploy và chạy

1. Chuột phải vào project -> Run As -> Run on Server.
2. Chọn Tomcat Server.
3. Mở trình duyệt -> http://localhost:2021
4. Nhấn vào liên kết:

**Kết quả:**

Nếu địa chỉ IP của máy là `"127.0.0.1"`, ta không thể truy cập trang và thông báo dưới đây sẽ hiện ra

```
Your IP address is blocked by this website
```

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251003151728699364/out.jpg)
*Kết quả*

Nếu địa chỉ IP của máy không phải `"127.0.0.1"` thì ta có thể truy cập trang

![correct1](https://media.geeksforgeeks.org/wp-content/uploads/20251003152531511590/correct1.png)
*Kết quả*

Trên trang, người dùng nhấn "click here"

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251003152903884924/out.png)
*Kết quả*

**Giải thích:** sơ đồ cho thấy một HTTP request đi qua Servlet Filter trước khi tới tài nguyên đích, và response cũng quay về qua filter — cho phép cả tiền xử lý lẫn hậu xử lý.
