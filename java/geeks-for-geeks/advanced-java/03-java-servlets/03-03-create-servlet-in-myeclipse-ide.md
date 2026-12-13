# Tạo Servlet trong MyEclipse IDE

> Nguồn: https://www.geeksforgeeks.org/advance-java/how-to-create-servlet-in-myeclipse-ide/

Tạo một [Servlet](https://www.geeksforgeeks.org/java/introduction-java-servlets/) trong MyEclipse IDE giúp lập trình viên xây dựng và deploy ứng dụng web viết bằng Java một cách hiệu quả. Nhờ hỗ trợ sẵn các server như Apache Tomcat, MyEclipse đơn giản hóa việc phát triển, cấu hình và chạy Servlet.

- Cung cấp một môi trường tích hợp để tạo và quản lý Servlet
- Hỗ trợ deploy dễ dàng lên Apache Tomcat server
- Đơn giản hóa việc cấu hình `web.xml` và cấu trúc project

### Điều kiện tiên quyết

- Cài [MyEclipse](https://www.geeksforgeeks.org/installation-guide/how-to-install-eclipse-ide-for-java/) IDE
- Cài một Web Server hỗ trợ Java (ví dụ: Apache Tomcat, GlassFish)
- [Cấu hình Eclipse](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/) với Apache Tomcat server

## Các bước tạo chương trình Servlet trong MyEclipse

Làm theo các bước dưới đây để tạo và deploy một ứng dụng Servlet cơ bản trong MyEclipse.

### Bước 1: Tạo Dynamic Web Project

- Mở MyEclipse, trên menu trên cùng, vào File -> New -> Web Project và nhấn vào đó để tạo Web Project.

![Creating Servlet Project Myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021062410/creating_servlet_project_myeclipse.png)

- Nhấn Web Project, nhập tên project, chọn phiên bản Java EE, phiên bản Java và JSTL.
- Chọn hoặc thêm target runtime (Apache Tomcat), rồi nhấn Next để tiếp tục.

![Choosing Servlet Project Details Myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021172739/choosing_servlet_project_details_myeclipse.png)

- Sau đó một màn hình mới sẽ hiện các thư mục source và classes.
- Giữ cài đặt mặc định và nhấn Next.

![src build path Servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021173114/src_build_path_servlet_myeclipse.png)

- Nhập context root và giữ cài đặt mặc định; có thể chọn Generate web.xml hoặc dùng `@WebServlet`.
- Sau đó nhấn Next để tiếp tục phần cấu hình Maven.

![Generating web xml servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021174336/generating_web_xml_servlet_myeclipse.png)

- Cấu hình Maven (được bật mặc định), nhập Group ID và Artifact ID hoặc giữ mặc định.
- Sau đó nhấn Next để tiếp tục.

![maven config servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021174648/maven_config_servlet_myeclipse.png)

- Giữ các dependency mặc định đã được chọn và nhấn Finish để tạo project.
- Đảm bảo có kết nối internet để Maven tải các dependency cần thiết.

![Adding maven dep servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021174904/adding_maven_dep_servlet_myeclipse.png)

- Sau khi tạo project, kiểm tra cấu trúc project có khớp với thiết lập mong đợi.
- Bạn đã tạo thành công web project trong MyEclipse.

![Project structure servlets myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021175251/project_structure_servlets_myeclipse.png)

### Bước 2: Tạo lớp Servlet

- Bây giờ, nhấn vào Java Resources trong cây project của bạn.
- Chuột phải vào thư mục `src/main/java` và vào New -> Servlet.

![Creating login servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021175926/creating_login_servlet_myeclipse.png)

- Một hộp thoại sẽ mở ra -> nhập tên package (đặt tên đúng quy ước) và tên servlet.
- Đảm bảo nó kế thừa (extends) `HttpServlet`, rồi nhấn Next để tiếp tục.

![Creating login servlet details myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021183325/creating_login_servlet_details_myeclipse.png)

- Nhập mô tả servlet và URL pattern (hoặc giữ mặc định).
- Nhấn Next để tiếp tục.

![Creating login servlet description myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021183423/creating_login_servlet_description_myeclipse.png)

- Chọn các HTTP method cần thiết (GET, POST, …), MyEclipse sẽ sinh ra `doGet()` và `doPost()`.
- Bạn cũng có thể dùng `init()` và `destroy()`, rồi nhấn Finish để tạo servlet.

![Servlet method selection myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021181439/servlet_method_selection_myeclipse.png)

- Servlet được tạo kèm code khung (boilerplate), gồm constructor và các method như `doGet()`.
- Nó dùng annotation `@WebServlet` để ánh xạ URL.

![Servlet default code myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021183548/servlet_default_code_myeclipse.jpg)

### Bước 3: Định nghĩa logic cho servlet

- Cấu hình trang chào mừng để nhận username và password (dùng GET cho mục đích demo).
- Mở `index.jsp` (src -> main -> webapp) và thêm code form đăng nhập.

```html
<%@ page language="java" import="java.util.*" pageEncoding="ISO-8859-1"%>
<%
String path = request.getContextPath();
String basePath = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + path + "/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
<base href="<%=basePath%>">
<title>My Login page</title>
<style>
.row {
    margin: 1rem 0;
}
</style>
</head>

<body>
    <h1 class="row">Welcome to GeeksForGeeks!!!</h1>
    <div style="padding:20px">
        <form action="Login">
            <div class="row">
                <h3>Enter your username</h3>
                <input name="userName" type="text">
            </div>
            <div class="row">
                <h3>Enter your password</h3>
                <input name="password" type="password">
            </div>
            <div class="row">
                <button type="submit">Login</button>
            </div>
        </form>
    </div>
</body>
</html>

<!-- This code is contributed by ragul21 -->
```

- Mở file servlet và thêm code để đọc username và password từ tham số URL rồi hiển thị chúng.
- Đây chỉ là demo — tránh dùng tham số URL cho dữ liệu nhạy cảm trong ứng dụng thực tế.

```java
package com.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/Login")
public class Login extends HttpServlet {
    private static final long serialVersionUID = 1L;
       
    public Login() {
        super();
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out=response.getWriter();
        String userName=request.getParameter("userName");
        String password=request.getParameter("password");
        out.print("<html><body>");
        out.print("<h1>Hello!!!</h1>");
        out.printf("<h3>User Name with : %s </h3><h3>Your password is : %s</h3>",userName,password);
        out.print("</body></html>");
    }
}
```

### Bước 4: Chạy project

- Chuột phải vào project -> Run As -> MyEclipse Server Application và kiểm tra log trên console.
- Nếu được cấu hình đúng, nó sẽ chạy trên Tomcat mà không có lỗi.

![Running servlet myeclipse-min](https://media.geeksforgeeks.org/wp-content/uploads/20231021185731/running_servlet_myeclipse-min.png)

### Kết quả

- Sau khi chạy, project khởi động trên Tomcat và có thể tự mở trong trình duyệt.
- Nếu không, hãy vào http://localhost:8080/project_name, khi đó `index.jsp` sẽ được nạp mặc định.

![Login page servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021190207/login_page_servlet_myeclipse.png)

- Sau khi submit form, servlet đã được ánh xạ sẽ được gọi.
- Nó xử lý request và hiển thị username và password đã nhập.

![Login page details entered servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021190423/login_page_details_entered_servlet_myeclipse.png)

- Sau khi submit form, request được gửi tới servlet đã được ánh xạ.
- Ta thấy được kết quả của form mà người dùng đã điền.

![Login page result servlet myeclipse](https://media.geeksforgeeks.org/wp-content/uploads/20231021190529/login_page_result_servlet_myeclipse.png)

**Giải thích:** sau khi submit form đăng nhập, servlet xử lý request và hiển thị username và password đã nhập lên trình duyệt.
