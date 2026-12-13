# JSP – Đối tượng ngầm định request và response

> Nguồn: https://www.geeksforgeeks.org/java/jsp-implicit-objects-request-and-response/

Đối tượng ngầm định (implicit object) là các đối tượng Java định nghĩa sẵn, được JSP container tạo ra và tự động cung cấp cho mọi trang JSP. Có thể dùng trực tiếp các đối tượng này mà không cần khai báo, giúp việc phát triển đơn giản hơn.

- Cả hai (`request` và `response`) đều là đối tượng ngầm định (không cần khai báo)
- Được JSP container tự động tạo
- Dùng cho việc giao tiếp giữa client và server

### Các đối tượng ngầm định

- `request`: instance của `HttpServletRequest`
- `response`: instance của `HttpServletResponse`
- `config`: instance của `ServletConfig`
- `application`: instance của `ServletContext`
- `session`: instance của `HttpSession`
- `pageContext`: instance của `PageContext`
- `page`: tham chiếu tới chính đối tượng trang JSP hiện tại
- `exception`: instance của `Throwable` (chỉ dùng trong trang lỗi)
- `out`: instance của `JspWriter`

#### Đối tượng request

Đối tượng ngầm định `request` là một instance của `HttpServletRequest`. Nó được web container tạo cho mỗi request của client và được dùng để:

- Đọc dữ liệu form
- Truy cập tham số request
- Lấy các header của request
- Lấy thông tin session

**Đối tượng request trong servlet**

```java
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    HttpSession session = request.getSession();
}
```

**Lưu ý:** trong JSP, đối tượng này có sẵn ngầm định nên không cần khai báo.

### Dùng đối tượng request của JSP để đọc dữ liệu form

#### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse
- Vào **File -> New -> Dynamic Web Project**
- Tên project: `geeks2`
- Bấm **Next -> Finish**

Bước này tạo cấu trúc cơ bản của ứng dụng web JSP.

#### Bước 2: Cấu hình Apache Tomcat server

- Chuột phải vào project -> **Properties**
- Chọn **Targeted Runtimes**
- Chọn Apache Tomcat
- Bấm Apply và đóng

#### Bước 3: Tạo trang form (`index.jsp` / HTML)

- Tạo `index.jsp` trong thư mục `WebContent` / `webapp`.
- Trang này nhận dữ liệu người dùng nhập và gửi nó dưới dạng request tới `Geeks.jsp`.

```html
<!DOCTYPE html>
<html>
<head>
    <title>Request Example</title>
</head>
<body>
<form action="Geeks.jsp">
    <input type="text" name="username">
    <input type="submit" value="submit">
</form>
</body>
</html>
```

#### Bước 4: Tạo `Geeks.jsp` trong cùng thư mục

```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<body>
<%
    String name = request.getParameter("username");
    out.print("Welcome " + name);
%>
</body>
</html>
```

JSP này lấy dữ liệu form bằng đối tượng ngầm định `request` và hiển thị nó.

*Ghi chú của người dịch: in thẳng tham số người dùng nhập ra trang là lỗ hổng XSS (xem ghi chú ở bài [thẻ scriptlet](04-04-scripting-elements.md)); nên dùng `<c:out value="${param.username}"/>`.*

#### Bước 5: Triển khai project lên server

- Chuột phải vào project -> **Run As -> Run on Server**
- Khởi động Tomcat

#### Bước 6: Mở trang form trong trình duyệt

Truy cập ứng dụng bằng:

```
http://localhost:8080/geeks2/
```

#### Bước 7: Nhập dữ liệu và submit

Gõ `Geeks` vào ô nhập và bấm Submit. Form gửi giá trị đã nhập tới `Geeks.jsp` dưới dạng tham số request.

**Hình minh họa**

![](https://media.geeksforgeeks.org/wp-content/uploads/Screen-Shot-2018-08-10-at-10.57.17-AM.png)

#### Bước 8: Quan sát URL và kết quả

Dữ liệu được truyền bằng phương thức GET và được đọc bằng `request.getParameter()`.

URL trên trình duyệt:

```
http://localhost:8080/geeks2/Geeks.jsp?username=Geeks
```

#### Bước 9: Xem kết quả cuối cùng

JSP gửi response đã xử lý về cho client.

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/Screen-Shot-2018-08-10-at-10.57.30-AM.png)

### Đối tượng response

Đối tượng ngầm định `response` là một instance của `HttpServletResponse`. Nó được dùng để:

- Gửi output về client
- Đặt các HTTP header
- Thêm cookie
- Chuyển hướng (redirect) request

Giống `request`, đối tượng `response` được container ngầm tạo ra.

### Dùng `response.sendRedirect()` trong JSP

#### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse
- Vào **File -> New -> Dynamic Web Project**

#### Bước 2: Cấu hình Apache Tomcat

- Chuột phải vào project -> **Properties**
- Chọn **Targeted Runtimes**
- Chọn Apache Tomcat

#### Bước 3: Tạo `redirect.jsp`

Tạo một file JSP trong thư mục `WebContent`.

```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<body>
<%
    response.sendRedirect("https://www.geeksforgeeks.org/");
%>
</body>
</html>
```

JSP này dùng đối tượng ngầm định `response` để chuyển hướng client.

#### Bước 4: Triển khai project lên server

Chạy project trên Tomcat.

#### Bước 5: Truy cập `redirect.jsp` trong trình duyệt

Mở URL:

```
http://localhost:8080/geeks2/redirect.jsp
```

#### Bước 6: Việc chuyển hướng diễn ra

- Trình duyệt tự động chuyển tới website GeeksforGeeks.
- `sendRedirect()` khiến trình duyệt gửi một request mới tới URL chỉ định.

#### Bước 7: Quan sát URL thay đổi

URL trên trình duyệt đổi thành:

```
https://www.geeksforgeeks.org/
```

Điều này xác nhận việc chuyển hướng phía client bằng đối tượng `response`.

**Kết quả**

![](https://media.geeksforgeeks.org/wp-content/uploads/geeks-20.png)

*Ghi chú của người dịch: `sendRedirect` trả về mã HTTP 302 kèm header `Location`; trình duyệt tự gửi request mới. Khác với `RequestDispatcher.forward()` chuyển tiếp ngay trên server và URL không đổi (xem [RequestDispatcher](../03-java-servlets/03-08-servlet-requestdispatcher.md)).*

#### Ưu điểm của JSP so với servlet

- JSP dễ viết và dễ bảo trì hơn servlet
- Tách phần trình bày (HTML) khỏi phần logic (Java)
- Đối tượng ngầm định giảm code lặp lại
- Phát triển nhanh hơn cho các ứng dụng thiên về giao diện
