# Ví dụ đăng nhập và đăng xuất bằng Servlet HttpSession

> Nguồn: https://www.geeksforgeeks.org/java/servlet-httpsession-login-and-logout-example/

Quản lý session người dùng là phần thiết yếu của ứng dụng web để theo dõi trạng thái người dùng qua nhiều request. Trong ứng dụng dựa trên Java Servlet, interface `HttpSession` cung cấp một cách dễ dàng và hiệu quả để lưu dữ liệu session như trạng thái đăng nhập. Ví dụ này minh họa một cài đặt đăng nhập và đăng xuất đơn giản bằng `HttpSession`.

- Duy trì dữ liệu riêng của từng người dùng qua nhiều request bằng cách xử lý session.
- Minh họa cách đăng nhập tạo session và lưu thông tin người dùng.
- Cho thấy cách đăng xuất hủy session để kết thúc session người dùng một cách an toàn.

*Ghi chú của người dịch: mục lục GfG gọi mục này là "Login/Logout Example with JDBC", nhưng bài **không dùng JDBC** hay cơ sở dữ liệu nào: mật khẩu được so với chuỗi viết cứng `"geek"`. Xem thêm bài [Quản lý session trong Java](../03-java-servlets/03-06-session-management-in-java.md).*

### Interface HttpSession

[Interface HttpSession](https://www.geeksforgeeks.org/java/the-httpsession-interface-in-servlet/) được dùng trong Java Servlet để duy trì dữ liệu riêng của từng người dùng qua nhiều request trong một session. Nó cho phép lưu và truy cập thông tin người dùng ở phía server.

- Lưu dữ liệu người dùng riêng cho mỗi session của client
- Giúp theo dõi trạng thái người dùng như trạng thái đăng nhập và các tùy chọn
- Được servlet container quản lý tự động

### Tạo session

Một session được tạo sau khi người dùng đăng nhập để duy trì dữ liệu riêng của người dùng qua nhiều request. Trong servlet, `HttpServletRequest` cung cấp nhiều phương thức để tạo hoặc truy cập session.

#### 1. `getSession()`

Tạo session mới nếu chưa có, ngược lại trả về session hiện có.

**Cú pháp:**

```java
HttpSession session = request.getSession();
```

#### 2. `getSession(true)`

Tạo session mới nếu chưa có session nào, ngược lại trả về session hiện tại.

**Cú pháp:**

```java
HttpSession session = request.getSession(true);
```

#### 3. `getSession(false)`

Trả về session hiện có nếu có, ngược lại trả về `null` mà không tạo session mới.

**Cú pháp:**

```java
HttpSession session = request.getSession(false);
```

### Hủy session

Khi người dùng yêu cầu đăng xuất, session phải được hủy để xóa mọi dữ liệu người dùng đã lưu. Việc này được làm bằng phương thức `invalidate()` của interface `HttpSession`.

#### `void invalidate()`

Phương thức này hủy session hiện tại và xóa mọi đối tượng gắn với nó, tức là đăng xuất người dùng.

**Cú pháp:**

```java
HttpSession session = request.getSession();
session.invalidate();
```

Khi gọi phương thức `invalidate` trên session, mọi đối tượng gắn với session đó bị xóa.

*Ghi chú của người dịch: khi đăng xuất nên dùng `getSession(false)` như trong `LogoutServlet` bên dưới; `getSession()` sẽ tạo một session mới chỉ để hủy ngay nếu người dùng chưa có session.*

### Các cách khác để đăng xuất người dùng

#### 1. `removeAttribute(String name)`

Xóa một attribute cụ thể khỏi session (không xóa cả session), nên các dữ liệu session khác vẫn có thể còn lại.

**Cú pháp:**

```java
session.removeAttribute("user");
```

#### 2. `setMaxInactiveInterval(int interval)`

Đặt thời gian hết hạn session tính bằng giây. Nếu đặt là `0` hoặc một giá trị nhỏ, session sẽ tự hết hạn sau khi không hoạt động.

**Cú pháp:**

```java
session.setMaxInactiveInterval(0);
```

*Ghi chú của người dịch: điều này **sai** với giá trị `0`. Theo đặc tả Servlet, giá trị bằng 0 hoặc âm nghĩa là session **không bao giờ hết hạn**. Muốn session hết hạn nhanh thì đặt một số dương nhỏ (ví dụ `1`); muốn đăng xuất ngay thì dùng `invalidate()`.*

### Các bước cài đặt ví dụ đăng nhập/đăng xuất bằng servlet

Ta sẽ tạo một chương trình servlet cơ bản để hiển thị lời chào cho người dùng đã được xác thực.

#### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse IDE
- Tạo project: `Servlet_LoginLogout`
- Chọn: Dynamic Web Project
- Bấm **Finish**

Thư mục project trông như sau sau khi tạo Dynamic Project trong Eclipse.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105170116/projectstructure.jpg)

*Cấu trúc project*

#### Bước 2: Tạo trang đăng nhập (`login.jsp`)

Tạo `login.jsp` trong thư mục `WebContent`. Trang này nhận username và password từ người dùng.

```jsp
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Login Page</title>
</head>
<body>

    <form action="login" method="post">

        <h3>Enter Login details</h3>

        <table>
            <tr>
                <td>User Name:</td>
                <td><input type="text" name="usName" /></td>
            </tr>
            <tr>
                <td>User Password:</td>
                <td><input type="password" name="usPass" /></td>
            </tr>

        </table>
        
        <input type="submit" value="Login" />

    </form>
</body>
</html>
```

#### Bước 3: Tạo LoginServlet

Tạo `LoginServlet` trong thư mục `src`; servlet này xử lý request đăng nhập và tạo session.

```java
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public LoginServlet() {
        super();
    }

    // doPost() method
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set the content type of response to "text/html"
        response.setContentType("text/html");

        // Get the print writer object to write into the response
        PrintWriter out = response.getWriter();

        // Get the session object
        HttpSession session = request.getSession();

        // Get User entered details from the request using request parameter.
        String user = request.getParameter("usName");
        String password = request.getParameter("usPass");

        // set the user in this session and redirect to welcome page
        if (password.equals("geek")) {
            session.setAttribute("user", user);
            response.sendRedirect("welcome.jsp?name=" + user);
        }
        // If the password is wrong, display the error message on the login page.
        else {
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
            out.println("<font color=red>Password is wrong.</font>");
            rd.include(request, response);
        }
        // Close the print writer object.
        out.close();
    }
}
```

**Giải thích:** servlet này xử lý việc đăng nhập bằng cách kiểm tra password và tạo một `HttpSession` khi đăng nhập thành công. Sau đó nó chuyển người dùng tới trang chào mừng, hoặc hiển thị thông báo lỗi nếu đăng nhập thất bại.

*Ghi chú của người dịch:*

- *Chỉ có password được kiểm tra (so với chuỗi viết cứng), còn username nào cũng được chấp nhận. Nếu gửi request không có tham số `usPass`, `password.equals(...)` ném `NullPointerException`; nên viết `"geek".equals(password)`.*
- *Sau khi đăng nhập thành công, nên gọi `request.changeSessionId()` để chống tấn công session fixation.*
- *Code dùng `javax.servlet` nên chạy trên Tomcat 9 trở xuống; với Tomcat 10+ phải đổi thành `jakarta.servlet`.*

#### Bước 4: Tạo trang chào mừng

Tạo `welcome.jsp` trong thư mục `WebContent` để hiển thị lời chào và nút đăng xuất.

```jsp
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Welcome Page</title>
</head>
<body>

    <form action="logout" method="get">

        <h2>
            Hello
            <%=request.getParameter("name")%>!
        </h2>
        <h3>Welcome to GeeksforGeeks..</h3>

        <br> <input type="submit" value="Logout" />
    </form>
    
</body>
</html>
```

*Ghi chú của người dịch: trang này lấy tên từ **tham số URL** `name` chứ không từ session, nên ai cũng có thể mở `welcome.jsp?name=...` mà không cần đăng nhập, và việc in thẳng tham số ra trang là lỗ hổng XSS. Đúng ra phải kiểm tra và đọc từ session, ví dụ `${sessionScope.user}` (hoặc `<c:out value="${sessionScope.user}"/>`), và chuyển về `login.jsp` nếu session không có `user`.*

#### Bước 5: Tạo LogoutServlet

Servlet này xử lý request đăng xuất và hủy session bằng `invalidate()`.

```java
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get existing session (do not create new one)
        HttpSession session = request.getSession(false);

        // Destroy session if it exists
        if (session != null) {
            session.invalidate();
        }

        // Redirect or show message
        response.setContentType("text/html");
        response.getWriter().println("You have been successfully logged out.");
    }
}
```

**Giải thích:** servlet này hủy session hiện tại bằng `invalidate()` và đăng xuất người dùng khỏi ứng dụng.

#### Bước 6: Chạy project

- Chuột phải vào project -> **Run As -> Run on Server**
- Mở trình duyệt:

```
http://localhost:8080/Servlet_LoginLogout/login.jsp
```

**Kết quả:**

Trang đăng nhập sẽ hiện ra trên màn hình.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105170114/LoginPage.jpg)

*Trang đăng nhập*

Nhập username và password rồi bấm Login.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105170112/Enterlogin.jpg)

*Đăng nhập với thông tin người dùng*

Nhập password là "geek" vì ta đang kiểm tra theo chuỗi này; nếu sai sẽ báo lỗi như dưới.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105171344/Incorrectpassword-660x437.jpg)

*Sai mật khẩu*

Nhập đúng thông tin và đăng nhập.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105170117/welcome-660x366.jpg)

*Trang chào mừng*

Tên người dùng đã đặt trong đối tượng session được hiển thị kèm lời chào. Bấm Logout.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105171345/logoutmsg.jpg)

*Đăng xuất thành công*

Bây giờ nếu kiểm tra console, nó in ra giá trị của đối tượng session.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220105171341/consoleprint-660x346.jpg)

*Console*

**Giải thích:**

- Như ta thấy, `getSession()` trả về đối tượng session hiện có.
- Sau khi gọi `invalidate`, vì không còn session nên nó trả về `null`.

*Ghi chú của người dịch: code ở trên không có lệnh in nào ra console, nên ảnh chụp console này đến từ một phiên bản code khác. Câu "tên người dùng đã đặt trong session được hiển thị" cũng không đúng với code: tên lấy từ tham số URL (xem ghi chú ở Bước 4).*
