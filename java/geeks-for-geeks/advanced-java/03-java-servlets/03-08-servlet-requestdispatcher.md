# Servlet – RequestDispatcher

> Nguồn: https://www.geeksforgeeks.org/java/servlet-requestdispatcher/

`RequestDispatcher` là một interface do [package javax.servlet](https://www.geeksforgeeks.org/java/servlet-packages/) cung cấp. Nó cho phép một servlet điều phối (dispatch) một request tới một tài nguyên khác trên server. Dùng `RequestDispatcher`, một servlet có thể:

- Chuyển tiếp (forward) một request tới một tài nguyên khác
- Đưa (include) response của một tài nguyên khác vào response của chính nó
- Tài nguyên đích có thể là: servlet, file JSP hoặc file HTML tĩnh.

### Vì sao dùng RequestDispatcher?

- Để tách business logic và phần hiển thị (presentation)
- Để cho phép xâu chuỗi request (request chaining)
- Để tái sử dụng tài nguyên như header, footer hoặc các JSP dùng chung
- Để điều hướng phía server mà không làm thay đổi URL trên trình duyệt

## Cách lấy đối tượng RequestDispatcher

Có ba cách để lấy một instance `RequestDispatcher`:

### 1. Dùng ServletContext.getRequestDispatcher()

```java
RequestDispatcher rd = getServletContext().getRequestDispatcher(String path);
```

**Giải thích:**

- Lấy thông qua `ServletContext`
- Đường dẫn phải là tuyệt đối (bắt đầu bằng `/`)
- Dùng khi tài nguyên đích được xác định ở cấp ứng dụng

### 2. Dùng ServletContext.getNamedDispatcher()

```java
RequestDispatcher rd = getServletContext().getNamedDispatcher(String name);
```

**Giải thích:**

- Lấy dispatcher bằng tên servlet
- Hữu ích khi servlet được ánh xạ theo tên thay vì URL pattern

### 3. Dùng HttpServletRequest.getRequestDispatcher()

```java
RequestDispatcher rd = request.getRequestDispatcher(String path);
```

**Giải thích:**

- Cách được dùng phổ biến nhất
- Đường dẫn có thể là tương đối so với servlet hiện tại
- Tiện lợi cho việc điều hướng dựa trên request

## Các method của RequestDispatcher

Interface `RequestDispatcher` cung cấp hai method:

### 1. forward()

**Cú pháp:**

```java
void forward(ServletRequest request, ServletResponse response)
 throws ServletException, IOException;
```

**Mục đích:**

- Chuyển toàn bộ request sang một tài nguyên khác trên server mà không trả lại quyền điều khiển.
- URL trên trình duyệt không đổi vì việc xử lý diễn ra phía server.
- Dùng cùng các đối tượng request và response, và phải được gọi trước khi response được commit.

**Ví dụ:**

```java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class GFG extends HttpServlet {
    public void doPost(HttpServletRequest request,
                       HttpServletResponse response) {
        try {
            RequestDispatcher rd =
                request.getRequestDispatcher("targetServlet");
            rd.forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

> **Lưu ý:** đoạn code trên sẽ không chạy trên IDE online vì đây là code phía server.

**Giải thích:**

- Servlet nhận một HTTP POST request và xử lý nó bên trong method `doPost()`.
- `request.getRequestDispatcher("targetServlet")` lấy một đối tượng `RequestDispatcher` cho tài nguyên đích chỉ định trên cùng server.
- `rd.forward(request, response)` chuyển request và response tới servlet đích, giao toàn bộ quyền điều khiển cho nó mà không làm thay đổi URL trên trình duyệt.
- Khối try-catch dùng để xử lý các exception có thể xảy ra như `ServletException` hoặc `IOException` trong quá trình forward request.

### 2. include()

**Cú pháp:**

```java
void include(ServletRequest request, ServletResponse response)
 throws ServletException, IOException;
```

**Mục đích:**

- Đưa output của một tài nguyên khác vào response hiện tại rồi trả quyền điều khiển lại cho servlet gọi.
- Kết hợp response từ nhiều tài nguyên, hữu ích cho các thành phần tái sử dụng như header và footer.
- Đặt dispatcher type là `INCLUDE`, cho biết đây là việc đưa vào một phần response.

**Ví dụ:**

```java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class GFG extends HttpServlet {
    public void doPost(HttpServletRequest request,
                       HttpServletResponse response) {
        try {
            RequestDispatcher rd =
                request.getRequestDispatcher("header.jsp");
            rd.include(request, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

> **Lưu ý:** đoạn code trên sẽ không chạy trên IDE online vì đây là code phía server.

**Giải thích:**

- Servlet xử lý một HTTP POST request bên trong method `doPost()`.
- `request.getRequestDispatcher("header.jsp")` tạo một đối tượng `RequestDispatcher` trỏ tới tài nguyên `header.jsp`.
- `rd.include(request, response)` đưa output của `header.jsp` vào response của servlet hiện tại thay vì giao toàn bộ quyền điều khiển.
- Sau khi include, việc thực thi tiếp tục trong cùng servlet, và URL trên trình duyệt không đổi.

## Từng bước xây dựng chức năng kiểm tra đăng nhập bằng RequestDispatcher

Một ứng dụng đăng nhập đơn giản, trong đó:

- Người dùng gửi username và password
- Servlet kiểm tra thông tin đăng nhập
- Nếu hợp lệ: forward tới trang Welcome
- Nếu không hợp lệ: include thông báo lỗi và nạp lại trang đăng nhập

### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse
- File -> New -> Dynamic Web Project
- Project Name: LoginApp
- Finish

### Bước 2: Cấu hình Target Runtime (Tomcat)

- Chọn Apache Tomcat
- Apply and close

### Bước 3: Kiểm tra cấu trúc project

Đảm bảo project có các thư mục `src`, `WebContent` và `WEB-INF` cho các lớp Java và tài nguyên web.

### Bước 4: Tạo login.jsp

Tạo một trang JSP để nhận username và password từ người dùng.

```html
<html>
<body>
<h2>Login</h2>
<form action="login" method="post">
    Username: <input type="text" name="username"><br><br>
    Password: <input type="password" name="password"><br><br>
    <input type="submit" value="Login">
</form>
</body>
</html>
```

Trang JSP này nhận thông tin đăng nhập từ người dùng và gửi tới servlet.

### Bước 5: Tạo LoginServlet.java

```java
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String user = request.getParameter("username");
        String pass = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (user.equals("admin") && pass.equals("admin123")) {
            RequestDispatcher rd = request.getRequestDispatcher("welcome.jsp");
            rd.forward(request, response);
        } else {
            out.println("<p style='color:red'>Invalid Credentials</p>");
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
            rd.include(request, response);
        }
    }
}
```

Servlet này kiểm tra thông tin đăng nhập và dùng `forward()` hoặc `include()` tương ứng.

### Bước 6: Tạo welcome.jsp

Tạo một trang JSP để hiển thị thông báo thành công sau khi đăng nhập thành công.

```html
<html>
<body>
<h2>Welcome! Login Successful</h2>
</body>
</html>
```

Trang JSP này chỉ được hiển thị khi đăng nhập thành công.

### Bước 7: Cấu hình web.xml

Ánh xạ servlet với một URL pattern trong deployment descriptor.

```xml
<web-app>

    <servlet>
        <servlet-name>LoginServlet</servlet-name>
        <servlet-class>LoginServlet</servlet-class>
    </servlet>

    <servlet-mapping>
        <servlet-name>LoginServlet</servlet-name>
        <url-pattern>/login</url-pattern>
    </servlet-mapping>

</web-app>
```

File này liên kết lớp servlet với URL của request.

### Bước 8: Deploy project lên server

- Chạy project trên Tomcat
- Khởi động server

### Bước 9: Truy cập ứng dụng trên trình duyệt

Mở ứng dụng bằng URL:

http://localhost:8080/ProjectName/login.jsp

Trang đăng nhập sẽ được nạp để người dùng tương tác.

### Bước 10: Thử với thông tin đăng nhập hợp lệ

Nhập thông tin đúng (admin / admin123) và submit form. Thông tin hợp lệ sẽ forward request tới `welcome.jsp`.

### Bước 11: Thử với thông tin đăng nhập không hợp lệ

Nhập thông tin sai và submit form. Thông tin không hợp lệ sẽ include lại `login.jsp` kèm thông báo lỗi.

## So sánh forward và include

| Đặc điểm | forward() | include() |
| --- | --- | --- |
| Chuyển quyền điều khiển | Có | Không |
| Client biết được | Không | Không |
| Nội dung response | Bị thay thế | Được nối thêm |
| Quay lại thực thi tiếp | Không | Có |
| Dispatcher type | FORWARD | INCLUDE |
