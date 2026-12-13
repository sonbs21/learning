# Servlet – Các thao tác CRUD

> Nguồn: https://www.geeksforgeeks.org/java/servlet-crud/

CRUD là viết tắt của Create, Read, Update và Delete (Tạo, Đọc, Cập nhật và Xóa), các thao tác cơ bản để quản lý dữ liệu trong mọi ứng dụng. Dùng Java Servlets cùng JDBC, ta có thể kết nối tới cơ sở dữ liệu và thực hiện các thao tác này thông qua giao diện web.

- Thực hiện các thao tác Create, Read, Update và Delete trên các bản ghi trong cơ sở dữ liệu.
- Dùng JDBC để kết nối Java Servlets với một cơ sở dữ liệu quan hệ.
- Đi theo kiến trúc Model–DAO–Servlet để tổ chức code tốt hơn.

### Điều kiện tiên quyết

- [Đã cài JDK 8+](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)
- [Apache Tomcat (hoặc servlet container bất kỳ)](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/)
- [MySQL server](https://www.geeksforgeeks.org/mysql/how-to-install-mysql-in-windows/)

## Từng bước thực hiện CRUD với Servlet

### Bước 1: Tạo bảng trong MySQL

Ta sẽ dùng một cơ sở dữ liệu MySQL tên `geeksforgeeks` và tạo bảng `geekusers`:

**1. Tạo cơ sở dữ liệu**

```sql
CREATE DATABASE geeksforgeeks;
```

**2. Dùng cơ sở dữ liệu đó**

```sql
USE geeksforgeeks;
```

**3. Tạo bảng bên trong cơ sở dữ liệu đã chọn**

```sql
CREATE TABLE geekusers (
 geekUserId INT AUTO_INCREMENT PRIMARY KEY,
 geekUserName VARCHAR(25) NOT NULL,
 numberOfPosts INT DEFAULT 0,
 technologiesPreferred VARCHAR(45)
);
```

### Bước 2: Frontend HTML (index.html)

Ta bắt đầu với một form HTML để thêm GeekUser mới. CSS được dùng để tạo kiểu cho bảng và có thể thêm JavaScript để kiểm tra dữ liệu form.

```html
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Add New GeekUser</title>
<style>
    .css-styled-table {
        border-collapse: collapse;
        margin: 25px 0;
        font-size: 0.9em;
        font-family: sans-serif;
        min-width: 400px;
        box-shadow: 0 0 20px rgba(0, 0, 0, 0.15);
    }
    .css-styled-table thead tr {
        background-color: #009879;
        color: #ffffff;
        text-align: left;
    }
    .css-styled-table th,
    .css-styled-table td {
        padding: 12px 15px;
    }
    .css-styled-table tbody tr:nth-of-type(even) {
        background-color: #f3f3f3;
    }
    .css-styled-table tbody tr:last-of-type {
        border-bottom: 2px solid #009879;
    }
</style>
</head>
<body>

<h1>Add New GeekUser</h1>

<form action="SaveServlet" method="post">
    <table class="css-styled-table">
        <tr>
            <td>Name:</td>
            <td><input type="text" name="name"/></td>
        </tr>
        <tr>
            <td>Number of Posts:</td>
            <td><input type="text" name="number Of Posts"/></td>
        </tr>
        <tr>
            <td>Technologies Preferred:</td>
            <td><input type="text" name="technologies Preferred"/></td>
        </tr>
        <tr>
            <td colspan="2">
                <input type="submit" value="Save GeekUser"/>
            </td>
        </tr>
    </table>
</form>

<br/>
<a href="ViewServlet">View GeekUsers</a>

</body>
</html>
```

> *Ghi chú của người dịch: trong bài gốc, `name` của hai input là `"number Of Posts"` và `"technologies Preferred"` (có dấu cách), trong khi servlet đọc `numberOfPosts` và `technologiesPreferred`. Khi tự chạy, hãy bỏ dấu cách trong `name`, nếu không `getParameter()` sẽ trả về `null` và `Integer.parseInt` sẽ ném exception.*

**Giải thích:**

- **Tạo form nhận dữ liệu người dùng:** form HTML thu thập thông tin người dùng như Name, Number of Posts và Technologies Preferred.
- **Gửi dữ liệu tới backend:** form dùng `action="SaveServlet"` và `method="post"` để gửi dữ liệu tới servlet xử lý.
- **Cải thiện trải nghiệm bằng style:** CSS được dùng để tạo kiểu cho bảng và form, giúp chúng đẹp và dễ đọc.
- **Điều hướng để xem bản ghi:** có một liên kết (`ViewServlet`) để người dùng xem toàn bộ GeekUser hiện có sau khi thêm mới.

Khi chạy file HTML, ta thấy kết quả như sau

![On invoking index.html](https://media.geeksforgeeks.org/wp-content/uploads/20220202131008/indexpage.png)

### Bước 3: Tạo lớp Model (GeekUsers.java)

Giờ hãy xem code backend. Trước tiên là file Java "Model", ở đây là `GeekUsers.java`. Nó chứa các thuộc tính tương ứng với các cột của bảng MySQL `geekusers`.

```java
public class GeekUsers {
    private int geekUserId;
    private int numberOfPosts;
    private String geekUserName, technologiesPreferred;

    public int getId() { return geekUserId; }

    public void setId(int id) { this.geekUserId = id; }

    public String getName() { return geekUserName; }

    public void setName(String name)
    {
        this.geekUserName = name;
    }

    public int getNumberOfPosts() { return numberOfPosts; }

    public void setNumberOfPosts(int numberOfPosts)
    {
        this.numberOfPosts = numberOfPosts;
    }

    public String getTechnologiesPreferred() {
    return technologiesPreferred;
     }

    public void
    setTechnologiesPreferred(String technologiesPreferred)
    {
        this.technologiesPreferred = technologiesPreferred;
    }
}
```

**Giải thích:**

- **Định nghĩa thuộc tính của lớp:** mỗi thuộc tính trong `GeekUsers` tương ứng với một cột trong bảng MySQL `geekusers`.
- **Đóng gói (encapsulate) các field:** thuộc tính để `private` để đảm bảo toàn vẹn dữ liệu, các getter và setter `public` cho phép truy cập có kiểm soát.
- **Biểu diễn đối tượng:** mỗi đối tượng `GeekUsers` biểu diễn một dòng trong cơ sở dữ liệu, giúp thao tác dữ liệu trong Java dễ dàng.
- **Truyền dữ liệu:** lớp này dùng để truyền dữ liệu giữa form frontend, DAO và các servlet.

### Bước 4: Tạo lớp DAO (GeekUsersDao.java)

Data Access Object (DAO) cung cấp các method để kết nối cơ sở dữ liệu và thực hiện các thao tác CRUD.

```java
import java.sql.*;
import java.util.*;

public class GeekUsersDao {

    private static String jdbcURL = "jdbc:mysql://localhost:3306/geeksforgeeks";
    private static String jdbcUsername = "root";
    private static String jdbcPassword = "*";

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(jdbcURL, jdbcUsername, jdbcPassword);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return con;
    }

    // Save a new GeekUser
    public static int save(GeekUsers e) {
        int status = 0;
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO geekusers(geekUserName, numberOfPosts, technologiesPreferred) VALUES (?, ?, ?)"
            );
            ps.setString(1, e.getName());
            ps.setInt(2, e.getNumberOfPosts());
            ps.setString(3, e.getTechnologiesPreferred());
            status = ps.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return status;
    }

    // Retrieve all GeekUsers
    public static List<GeekUsers> getAllGeekUsers() {
        List<GeekUsers> list = new ArrayList<>();
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM geekusers");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                GeekUsers e = new GeekUsers();
                e.setId(rs.getInt(1));
                e.setName(rs.getString(2));
                e.setNumberOfPosts(rs.getInt(3));
                e.setTechnologiesPreferred(rs.getString(4));
                list.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Retrieve GeekUser by ID
    public static GeekUsers getGeekUsersById(int id) {
        GeekUsers e = new GeekUsers();
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM geekusers WHERE geekUserId=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                e.setId(rs.getInt(1));
                e.setName(rs.getString(2));
                e.setNumberOfPosts(rs.getInt(3));
                e.setTechnologiesPreferred(rs.getString(4));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return e;
    }

    // Update a GeekUser
    public static int update(GeekUsers e) {
        int status = 0;
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE geekusers SET geekUserName=?, numberOfPosts=?, technologiesPreferred=? WHERE geekUserId=?"
            );
            ps.setString(1, e.getName());
            ps.setInt(2, e.getNumberOfPosts());
            ps.setString(3, e.getTechnologiesPreferred());
            ps.setInt(4, e.getId());
            status = ps.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return status;
    }

    // Delete a GeekUser
    public static int delete(int id) {
        int status = 0;
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM geekusers WHERE geekUserId=?");
            ps.setInt(1, id);
            status = ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }
}
```

**Giải thích:**

- **Thiết lập kết nối cơ sở dữ liệu:** `getConnection()` tạo kết nối tới cơ sở dữ liệu MySQL bằng JDBC.
- **Các method CRUD:** gồm `save()`, `getAllGeekUsers()`, `getGeekUsersById()`, `update()` và `delete()` để thực hiện các thao tác với cơ sở dữ liệu.
- **Dùng PreparedStatement:** ngăn SQL injection và thực thi an toàn các câu SQL có tham số.
- **Xử lý dữ liệu:** các method DAO trả về đối tượng, danh sách hoặc trạng thái cập nhật để servlet xử lý kết quả phù hợp.

### Bước 5: Tạo các Servlet

Giờ hãy xem code servlet. Từ `index.html`, các giá trị nhập vào được gửi tới `"/SaveServlet"`. `SaveServlet` là tên servlet được tìm tới và `POST` là method được gọi.

#### 1. Thao tác Create

- Xử lý việc submit form từ `index.html` và lưu một GeekUser mới vào cơ sở dữ liệu.
- Chuyển hướng tới `ViewServlet` khi thành công hoặc hiển thị thông báo lỗi nếu lưu thất bại.

**SaveGeekUserServlet.java**

```java
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
@WebServlet("/SaveServlet")
public class SaveGeekUserServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException
    {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        // Getting all the request parameters from
        // index.html
        String name = request.getParameter("name");
        int numberOfPosts = Integer.parseInt(
            request.getParameter("numberOfPosts"));
        String technologiesPreferred
            = request.getParameter("technologiesPreferred");
        // GeekUsers object is created
        GeekUsers geekUser = new GeekUsers();
        geekUser.setName(name);
        geekUser.setNumberOfPosts(numberOfPosts);
        geekUser.setTechnologiesPreferred(
            technologiesPreferred);
        int status = GeekUsersDao.save(geekUser);
        if (status > 0) {
            out.print("<p>Record saved successfully!</p>");
            request.getRequestDispatcher("index.html")
                .include(request, response);
        }
        else {
            out.println("Sorry! unable to save record");
        }

        out.close();
    }
}
```

**Giải thích:**

- **Nhận dữ liệu form:** lấy dữ liệu người dùng nhập từ `index.html` bằng `request.getParameter()`.
- **Tạo đối tượng GeekUsers:** đặt các giá trị form vào một instance `GeekUsers` mới.
- **Lưu vào cơ sở dữ liệu:** gọi `GeekUsersDao.save()` để chèn bản ghi mới vào MySQL.
- **Phản hồi cho người dùng:** hiển thị thông báo thành công trên trang hoặc lỗi nếu lưu thất bại.

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001151211383161/out.png)
*Kết quả*

Ta cũng thấy một bản ghi đã được chèn vào MySQL

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001151344262624/out.png)

#### 2. Thao tác Read

- Lấy toàn bộ bản ghi GeekUser từ cơ sở dữ liệu và hiển thị chúng trong một bảng HTML.
- Cung cấp liên kết Edit và Delete cho mỗi bản ghi để thực hiện cập nhật hoặc xóa.

**ViewGeekUserServlet.java (thao tác Read)**

```java
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
@WebServlet("/ViewServlet")
public class ViewGeekUserServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter printWriter=response.getWriter();
        printWriter.println("<a href='index.html'>Add New GeekUser</a>");
        printWriter.println("<h1>GeekUsers List</h1>");
        
        List<GeekUsers> list=GeekUsersDao.getAllGeekUsers();
        
        printWriter.print("<table border='1' bordercolor='#009879' width='50%'");
        printWriter.print("<tr><th>Id</th><th>Name</th><th>Number Of Post</th><th>Preferred Technology</th><th>Edit</th><th>Delete</th></tr>");
        for(GeekUsers e:list){
            // each row is identified by means of its id
            // hence on click of 'edit', it is sent as
            // <a href='EditServlet?id="+e.getId()+"'>edit</a>
            // on click of 'delete', it is sent as
            // <a href='DeleteServlet?id="+e.getId()+"'>delete</a>
            printWriter.print("<tr><td >"+e.getId()+"</td><td>"+e.getName()+"</td><td>"+e.getNumberOfPosts()+"</td><td>"+e.getTechnologiesPreferred()+"</td><td><a href='EditServlet?id="+e.getId()+"'>edit</a></td><td><a href='DeleteServlet?id="+e.getId()+"'>delete</a></td></tr>");
        }
        printWriter.print("</table>");
        
        printWriter.close();
    }
}
```

**Giải thích:**

- **Lấy toàn bộ bản ghi:** gọi `GeekUsersDao.getAllGeekUsers()` để lấy tất cả người dùng từ cơ sở dữ liệu.
- **Hiển thị trong bảng HTML:** tạo động một bảng hiển thị chi tiết của từng người dùng.
- **Cung cấp liên kết Edit/Delete:** mỗi dòng có liên kết để sửa hoặc xóa bản ghi tương ứng.
- **Điều hướng để thêm người dùng mới:** có liên kết quay lại `index.html` để thêm GeekUser.

Để xem bản ghi đã lưu, ta dùng liên kết "View GeekUsers"

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001151526832968/out.png)

#### 3. Form cập nhật

- Lấy một GeekUser theo ID và hiển thị thông tin của nó trong một form HTML có thể chỉnh sửa.
- Cho phép người dùng sửa các trường và submit dữ liệu đã cập nhật để lưu.

**EditGeekUserServlet.java**

```java
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
@WebServlet("/EditServlet")
public class EditGeekUserServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out=response.getWriter();
        out.println("<h1>Update GeekUser</h1>");
        String sid=request.getParameter("id");
        int id=Integer.parseInt(sid);
        GeekUsers e=GeekUsersDao.getGeekUsersById(id);
        
        out.print("<form action='EditServlet2' method='post'>");
        out.print("<table>");
        out.print("<tr><td></td><td><input type='hidden' name='id' value='"+e.getId()+"'/></td></tr>");
        out.print("<tr><td>Name:</td><td><input type='text' name='name' value='"+e.getName()+"'/></td></tr>");
        out.print("<tr><td>Number Of Posts:</td><td><input type='text' name='numberOfPosts' value='"+e.getNumberOfPosts()+"'/></td></tr>");
        out.print("<tr><td>Technologies Preferred:</td><td><input type='text' name='technologiesPreferred' value='"+e.gettechnologiesPreferred()+"'/></td></tr>");
        
        out.print("<tr><td colspan='2'><input type='submit' value='Edit & Save '/></td></tr>");
        out.print("</table>");
        out.print("</form>");
        
        out.close();
    }
}
```

> *Ghi chú của người dịch: `e.gettechnologiesPreferred()` trong code gốc sẽ không biên dịch được vì lớp `GeekUsers` khai báo `getTechnologiesPreferred()` (chữ T hoa).*

Ta có thể chỉnh sửa dữ liệu cũng như xóa dữ liệu. Hãy cùng xem

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001151854409536/out.png)

#### 4. Thao tác Update

- Nhận dữ liệu đã cập nhật từ form sửa và cập nhật bản ghi trong cơ sở dữ liệu.
- Chuyển hướng về `ViewServlet` để hiển thị danh sách GeekUser đã cập nhật.

**EditGeekUserServlet2.java**

Code servlet tương ứng cho thao tác trên là `EditGeekUserServlet2.java`

```java
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
@WebServlet("/EditServlet2")
public class EditGeekUserServlet2 extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out=response.getWriter();
        
        String sid=request.getParameter("id");
        int id=Integer.parseInt(sid);
        String name=request.getParameter("name");
        int numberOfPosts=Integer.parseInt(request.getParameter("numberOfPosts"));
        String technologiesPreferred=request.getParameter("technologiesPreferred");    
        
        GeekUsers geekUser=new GeekUsers();
        geekUser.setId(id);
        geekUser.setName(name);
        geekUser.setNumberOfPosts(numberOfPosts);
        geekUser.setTechnologiesPreferred(technologiesPreferred);
        
        // GeekUsersDao.update method is called
        // along with the modified values for geekUser
        int status=GeekUsersDao.update(geekUser);
        if(status>0){
            response.sendRedirect("ViewServlet");
        }else{
            out.println("Sorry! unable to update record");
        }
        
        out.close();
    }

}
```

**Giải thích:**

- **Nhận dữ liệu đã cập nhật:** đọc dữ liệu form gửi từ form sửa.
- **Cập nhật đối tượng:** đặt các giá trị mới vào một đối tượng `GeekUsers`.
- **Lưu thay đổi vào cơ sở dữ liệu:** gọi `GeekUsersDao.update()` để cập nhật bản ghi trong MySQL.
- **Chuyển hướng về trang xem:** hiển thị danh sách người dùng đã cập nhật qua `ViewServlet`.

Giờ nếu ta cập nhật (thay đổi) dữ liệu, các thông tin tương ứng sẽ được cập nhật và phản ánh trên màn hình cũng như trong MySQL

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001153804696966/out.png)

Hãy truy vấn cả phía MySQL

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001154011974214/out.png)

#### 5. Thao tác Delete

- Xóa một bản ghi GeekUser khỏi cơ sở dữ liệu dựa trên ID được cung cấp.
- Sau khi xóa, chuyển hướng tới `ViewServlet` để hiển thị danh sách đã cập nhật.

**DeleteGeekUserServlet.java**

```java
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/DeleteServlet")
public class DeleteGeekUserServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
        throws ServletException, IOException
    {
        String sid = request.getParameter("id");
        int id = Integer.parseInt(sid);
        // GeekUsersDao.delete method is called with the
        // corresponding id and then it is redirected to
        // viewservlet
        GeekUsersDao.delete(id);
        response.sendRedirect("ViewServlet");
    }
}
```

**Giải thích:**

- **Nhận ID người dùng:** lấy ID của bản ghi cần xóa từ tham số request.
- **Xóa khỏi cơ sở dữ liệu:** gọi `GeekUsersDao.delete(id)` để xóa bản ghi.
- **Chuyển hướng về trang xem:** tự động chuyển hướng tới `ViewServlet` để hiển thị những người dùng còn lại.
- **Người dùng thấy bảng đã cập nhật:** việc xóa được xác nhận trực quan bằng cách dòng đó biến mất khỏi bảng.

Giờ hãy xem phần xóa. Giả sử ta có 2 bản ghi, khi nhấn delete ở bản ghi thứ 2, dòng 2 bị xóa

![out](https://media.geeksforgeeks.org/wp-content/uploads/20251001153623455798/out.png)

### Minh họa trực quan luồng CRUD

Bài gốc có hai video minh họa:

- [Video 1](https://media.geeksforgeeks.org/wp-content/uploads/20220203132743/video1.mp4)
- [Video 2](https://media.geeksforgeeks.org/wp-content/uploads/20220203132819/video2.mp4)
