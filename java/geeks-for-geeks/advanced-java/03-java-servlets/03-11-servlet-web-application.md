# Ứng dụng web dùng Servlet

> Nguồn: https://www.geeksforgeeks.org/java/servlet-web-application/

Trong Java, Servlet là các chương trình chạy trên web server hoặc application server có hỗ trợ Java. Chúng được dùng để xử lý request nhận được từ web server, xử lý request, tạo response rồi gửi response trở lại web server.

### Cách Servlet hoạt động

1. **Client gửi request:** một client (ví dụ: trình duyệt) gửi một HTTP request tới web server.
2. **Request được chuyển tới Servlet:** web server chuyển request tới Servlet container (như Tomcat).
3. **Servlet xử lý:** container gọi method `service()` của servlet. Dựa trên loại request (GET, POST), nó gọi `doGet()` hoặc `doPost()`.
4. **Thực thi business logic:** servlet xử lý request (ví dụ: đọc dữ liệu form, truy vấn cơ sở dữ liệu).
5. **Tạo response:** servlet tạo một response (thường là HTML) bằng `HttpServletResponse`.
6. **Gửi response về client:** web server gửi response đã tạo trở lại client.

## Ứng dụng web là gì?

Ứng dụng web (Web app) là phần mềm được truy cập qua trình duyệt web thông qua một mạng như Internet hoặc Intranet. Dù nhiều web app được xây dựng bằng các ngôn ngữ như PHP hay Perl, Java vẫn được dùng rộng rãi, đặc biệt cho các ứng dụng cấp doanh nghiệp.

Java EE (Jakarta EE) cung cấp các thành phần để xây dựng những ứng dụng như vậy, gồm:

- Servlets
- JSP (JavaServer Pages)
- JSF (JavaServer Faces)
- JDBC
- Enterprise JavaBeans (EJB)
- Web Services

### Cấu trúc ứng dụng web

Một ứng dụng web được tổ chức thành một cây thư mục và file. Có hai cách để tổ chức và deploy các file này:

- **Dạng chưa đóng gói (Unpacked Form):** mỗi thư mục và file tồn tại riêng lẻ trên hệ thống file.
- **Dạng đóng gói (Packed Form – file WAR):** toàn bộ thư mục và file được nén vào một file lưu trữ duy nhất (file WAR) để phân phối và cài đặt.

### Các thành phần chính của một ứng dụng web

**1. Document Root:** thư mục cấp cao nhất chứa nội dung tĩnh như HTML, JSP, CSS, JS và hình ảnh.

**2. WEB-INF:** thư mục bảo mật, không truy cập được qua trình duyệt; chứa các tài nguyên phía server.

- `web.xml`: deployment descriptor dùng để cấu hình servlet.
- `classes/`: chứa các lớp Java đã biên dịch (ví dụ: servlet, bean).
- `lib/` (tùy chọn): chứa các thư viện JAR bên ngoài.

### Deployment Descriptor của ứng dụng web (web.xml)

Từ Servlet API 3.0 trở đi, file `web.xml` có thể ghi đè mọi annotation servlet trong code của bạn. Một thiết lập đặc biệt tên là `metadata-complete` trong thẻ `<web-app>` kiểm soát việc này:

- **Nếu đặt là `true`:** server bỏ qua mọi annotation và chỉ đọc cấu hình từ `web.xml`.
- **Nếu đặt là `false` hoặc không đặt:** server cũng sẽ tìm annotation trong các lớp Java của bạn khi khởi động.

Điều này cho lập trình viên nhiều quyền kiểm soát hơn đối với cách web app được thiết lập và tốc độ khởi động của nó.

### Context Path

Khi một ứng dụng web được deploy lên server, nó được gán một context path, tức một tên duy nhất dùng trong URL.

Ví dụ, nếu context path là `/bookshop`, truy cập `/bookshop/index.html` sẽ lấy file `index.html` từ document root của ứng dụng.

## Tạo một ứng dụng web bằng NetBeans

Hãy tạo một form HTML đơn giản nhận tên người dùng và gửi nó tới một Servlet. Servlet sẽ phản hồi bằng một lời chào được cá nhân hóa.

### Bước 1: Tạo project trong NetBeans

1. Mở NetBeans IDE.
2. Vào File -> New Project.
3. Trong hộp thoại New Project:
4. Chọn Java Web trong Categories.
5. Chọn Web Application trong Projects.
6. Sau khi chọn Web Application, nhấn Next.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213012805/F1-660x462.JPG)
*Hình 1: Hộp thoại New Project*

Trong hộp thoại Name and Location:

- Đặt tên project là `MyFirstServlet`.
- Nhấn Next.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013153/F2-660x461.PNG)
*Hình 2: Nhập tên ứng dụng web*

Ở bước Server and Settings:

- Giữ các giá trị mặc định:
- Server: GlassFish Server 4.1
- Java EE Version: Java EE 7 Web
- Context Path: `/MyFirstServlet`
- Nhấn Next để tiếp tục.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013314/F3-660x461.PNG)
*Hình 3: Chọn server, phiên bản Java EE và context path*

Nhấn Finish để tạo ứng dụng `MyFirstServlet`

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013620/F4-660x393.PNG)

### Bước 2: Tạo form (index.jsp)

Hãy tạo một form đơn giản để nhận tên người dùng:

1. Trong cửa sổ Projects, chuột phải vào thư mục Web Pages.
2. Chọn New -> JSP từ menu ngữ cảnh.
3. Trong hộp thoại, nhập tên file là `index.jsp` và nhấn Finish.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013731/F5.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013856/F6-660x403.PNG)
*Hình 6: Nhập tên file*

**index.jsp:**

```html
1 <%@page contentType="text/htrnl" pageEncoding="UTF-8"%>
2 <!DOCTYPE html>
3 <html>
<head>
Smeta http-equiv="Content-Tyne" content="text/html; charset=UTF-8">
title>Welcome to MyFirstServlet example page</title>
</head>
<body>
<h1>A Welcome Web Application</h1>
  <form method="POST" action="WelcomeServlet">
<label for="name" title="Enter the name">Name: </label>
<input type="text" id="txtName" name="txtName"/><br><br>|
input type="submit" value="Submit"/>
</form>
</body>
</html>
```

> *Ghi chú của người dịch: đoạn code trên được giữ nguyên như bài gốc, nhưng có vẻ nó được chép lại từ ảnh nên bị lỗi (số dòng `1 2 3`, `text/htrnl`, `Smeta`, `Content-Tyne`, `title>`, `input` thiếu `<`, dấu `|` thừa). Bản đúng nên là:*

```html
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Welcome to MyFirstServlet example page</title>
</head>
<body>
<h1>A Welcome Web Application</h1>
  <form method="POST" action="WelcomeServlet">
<label for="name" title="Enter the name">Name: </label>
<input type="text" id="txtName" name="txtName"/><br><br>
<input type="submit" value="Submit"/>
</form>
</body>
</html>
```

### Bước 3: Tạo Servlet (WelcomeServlet.java)

Vì form HTML gửi tên người dùng tới `WelcomeServlet`, giờ hãy tạo servlet này để xử lý request và phản hồi bằng một thông điệp cá nhân hóa.

Để tạo servlet:

1. Trong cửa sổ Projects, chuột phải vào thư mục Source Packages.
2. Chọn New -> Servlet.
3. Trong hộp thoại:
4. Đặt Class Name là `WelcomeServlet`.
5. Chọn tên package (ví dụ: `com.example.servlet`).
6. Nhấn Finish.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213014508/F7.PNG)
*Hình 7: Tạo Servlet*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213014559/F8-660x459.PNG)
*Hình 8: Nhập tên lớp và package*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213014624/F9-660x457.PNG)
*Hình 9: Cấu hình deploy Servlet*

Sau khi tạo Servlet, ta sẽ biên dịch, build bằng NetBeans và chạy ứng dụng web.

> *Ghi chú của người dịch: bài gốc không đưa code của `WelcomeServlet.java`; nó chỉ có trong ảnh chụp màn hình.*

### Chạy ứng dụng web

1. Chuột phải vào project `MyFirstServlet` trong cửa sổ Projects.
2. Chọn Build để biên dịch project.
3. Sau khi build thành công, chuột phải vào project lần nữa và chọn Run.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213015026/F10.PNG)
*Hình 10: Build*

Khi nhấn vào mục Run, NetBeans IDE sẽ khởi động GlassFish Server 4.1

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213015037/F11.PNG)
*Hình 11: Chạy project*

**Điều gì xảy ra tiếp theo?**

- Trang `index.jsp` hiện ra trên trình duyệt.
- Nhập tên của bạn vào ô Name.
- Nhấn nút Submit.
- Form gửi dữ liệu tới `WelcomeServlet`.
- Servlet xử lý request và hiển thị lời chào cá nhân hóa như các hình dưới đây:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213015046/F12.png)
*Hình 12: Ứng dụng chạy trên trình duyệt*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213015052/F13.png)
*Hình 13: Nhập tên*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213015058/F14.png)
*Hình 14: Lời chào được hiển thị*
