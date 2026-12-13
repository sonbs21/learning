# Giới thiệu JSP

> Nguồn: https://www.geeksforgeeks.org/advance-java/introduction-to-jsp/

JavaServer Pages (JSP) là một công nghệ phía server để tạo ứng dụng web động. Nó cho phép lập trình viên nhúng code Java trực tiếp vào trang HTML, giúp việc phát triển web hiệu quả hơn. JSP là một phiên bản nâng cao của Servlet. Nó cung cấp các khả năng mạnh hơn để xây dựng các trang web có khả năng mở rộng và độc lập với nền tảng.

- Độc lập với nền tảng: viết một lần, chạy mọi nơi.
- Đơn giản hóa việc làm việc với cơ sở dữ liệu để tạo nội dung động.
- Có sẵn các đối tượng định nghĩa trước như `request`, `response`, `session` và `application`, giúp giảm thời gian phát triển.
- Có sẵn cơ chế xử lý ngoại lệ và lỗi.

*Ghi chú của người dịch: nói chính xác, JSP không phải "phiên bản nâng cao" của Servlet mà được xây dựng **trên** Servlet: mỗi trang JSP được container dịch thành một lớp servlet rồi chạy như servlet (xem [Vòng đời JSP](04-02-life-cycle-of-jsp.md)). JSP tiện cho phần hiển thị (view), còn servlet hợp với phần xử lý (controller).*

### Kiến trúc JSP

JSP theo kiến trúc ba tầng:

![client](https://media.geeksforgeeks.org/wp-content/uploads/20260112150141766930/client.webp)

*Kiến trúc JSP*

- **Tầng client:** trình duyệt gửi request tới server.
- **Tầng web server:** server xử lý request bằng một JSP engine.
- **Tầng cơ sở dữ liệu/backend:** làm việc với cơ sở dữ liệu và trả response về cho client.

### Các thành phần của JSP

Ta sẽ tìm hiểu các thành phần có trong JSP kèm ví dụ phù hợp. Các thành phần JSP có thể chia thành 4 loại.

#### Expression (biểu thức)

[Thẻ expression](https://www.geeksforgeeks.org/java/jsp-expression-tag/) dùng để xuất dữ liệu bất kỳ ra trang được sinh. Dữ liệu này được tự động chuyển thành chuỗi và in ra output stream.

**Cú pháp:**

```jsp
<%= "Anything" %>
```

**Lưu ý:** biểu thức JSP bắt đầu bằng `<%=` và kết thúc bằng `%>`. Ở giữa, bạn có thể đặt bất cứ thứ gì chuyển được thành chuỗi, và nó sẽ được hiển thị.

**Ví dụ:**

```jsp
<%="HelloWorld!" %>
```

#### Scriptlet

[Thẻ scriptlet](04-04-scripting-elements.md) dùng để viết code Java bên trong JSP. Code này được đặt vào trong phương thức `_jspService()`.

**Cú pháp:**

```jsp
<%
    // Java codes
%>
```

**Lưu ý:** scriptlet JSP bắt đầu bằng `<%` và kết thúc bằng `%>`. Ta có thể nhúng bao nhiêu code Java cũng được trong scriptlet. JSP engine đặt code này vào phương thức `_jspService()`.

**Ví dụ:**

```jsp
<%
    String name = "Geek";
    out.println("Hello, " + name);
%>
```

Các biến có sẵn cho scriptlet JSP gồm:

- `request`
- `response`
- `session`
- `out`

#### Directive (chỉ thị)

Một [directive JSP](04-03-directives.md) bắt đầu bằng ký tự `<%@`. Trong directive, ta có thể import package, định nghĩa trang xử lý lỗi hoặc cấu hình thông tin session cho trang JSP.

**Cú pháp:**

```jsp
<%@ directive attribute="value" %>
```

##### Các loại directive:

- `page`: định nghĩa thiết lập của trang.
- `include`: chèn các file khác vào.
- `taglib`: khai báo một thư viện thẻ tùy biến.

#### Declaration (khai báo)

[Declaration](https://www.geeksforgeeks.org/java/jsp-declaration-tag/) dùng để định nghĩa hàm và biến dùng trong JSP.

**Cú pháp:**

```jsp
<%!
    //java codes
%>
```

**Lưu ý:** declaration JSP bắt đầu bằng `<%!` và kết thúc bằng `%>`. Ta có thể nhúng bao nhiêu code Java cũng được trong declaration. Biến và hàm định nghĩa trong declaration ở cấp lớp và có thể dùng ở bất kỳ đâu trong trang JSP.

**Ví dụ:**

```jsp
<%@ page import="java.util.*" %>
<html>
<body>
    <%!
        Date theDate = new Date();
        Date getDate() {
            System.out.println("In getDate() method");
            return theDate;
        }
    %>
    Hello! The time is now <%= getDate() %>
</body>
</html>
```

*Ghi chú của người dịch: `theDate` là biến cấp lớp, được khởi tạo **một lần** khi lớp servlet của trang được tạo, nên trang luôn hiển thị cùng một thời điểm (lúc trang được nạp lần đầu), không phải thời gian hiện tại. Biến cấp lớp cũng được mọi request dùng chung, nên không an toàn khi ghi từ nhiều luồng. Để hiển thị giờ hiện tại, dùng `<%= new java.util.Date() %>` như ví dụ ở Bước 2 bên dưới.*

#### Ví dụ một trang web JSP

```jsp
<!DOCTYPE html>
<html>
<head>
    <title>A Web Page</title>
</head>
<body>
    <% out.println("Hello there!"); %>
</body>
</html>
```

### Các bước tạo một ứng dụng JSP

Dưới đây là các bước tạo một ứng dụng JSP.

#### Điều kiện tiên quyết

- [Cài Java JDK (8 trở lên)](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)
- [Cài Eclipse IDE](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/) (hoặc bất kỳ IDE nào hỗ trợ web)
- [Tải và cấu hình Apache Tomcat server trong Eclipse](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/)

#### Bước 1: Tạo Dynamic Web Project

- Mở Eclipse -> **File -> New -> Dynamic Web Project**
- Nhập tên project (ví dụ `JSPDemo`)
- Chọn Target Runtime (Apache Tomcat)
- Hoàn tất thiết lập, Eclipse sẽ sinh cấu trúc project cơ bản

#### Bước 2: Tạo file JSP

- Chuột phải vào thư mục `WebContent` hoặc `webapp` -> **New -> JSP File**
- Đặt tên file (ví dụ `hello.jsp`)
- Thêm code HTML và Java (ví dụ bên dưới):

Dưới đây là ví dụ minh họa cách JSP sinh nội dung động:

`hello.jsp`:

```jsp
<!DOCTYPE html>
<html>
<body>
    Hello! The time is now <%= new java.util.Date() %>
</body>
</html>
```

**Giải thích:**

- Thẻ `<%= %>` bao một biểu thức Java.
- Biểu thức `new java.util.Date()` lấy ngày và giờ hiện tại.
- Khi trang JSP được nạp trong trình duyệt, biểu thức Java được tính lúc chạy và kết quả được nhúng vào HTML.

#### Bước 3: Chạy một trang JSP đơn giản

1. Lưu file JSP với phần mở rộng `.jsp` (ví dụ `hello.jsp`).
2. Khởi động server (ví dụ Apache Tomcat).
3. Đặt ứng dụng vào thư mục phù hợp (ví dụ `webapps` với Tomcat).
4. Mở trình duyệt và nhập URL của trang JSP:

```
http://localhost:8080/JSPDemo/hello.jsp
```

File JSP được biên dịch và thực thi.

#### Khác biệt giữa JSP và Servlet

| Đặc điểm | JSP | Servlet |
|---|---|---|
| Độ dài code | JSP cần ít code hơn | Servlet cần nhiều code hơn |
| Mức độ dễ dùng | JSP dễ dùng | Servlet phức tạp hơn |
| Nội dung động | Nhúng dễ dàng vào HTML | Phải sinh HTML bằng code |
| Bảo trì trang | Dễ bảo trì hơn | Khó hơn |

*Ghi chú của người dịch: so sánh chi tiết hơn có ở bài [Servlet và JSP](04-08-servlet-vs-jsp.md).*
