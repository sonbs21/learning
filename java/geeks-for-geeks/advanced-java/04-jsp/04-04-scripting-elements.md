# JSP – Thẻ scriptlet

> Nguồn: https://www.geeksforgeeks.org/java/jsp-scriptlettag/

Thẻ scriptlet trong JSP dùng để nhúng code Java trực tiếp vào trang [JSP](04-01-introduction-to-jsp.md). Code viết trong thẻ `<% %>` được thực thi trên server mỗi khi có request, giúp sinh nội dung động. Đây là một trong các thành phần scripting cơ bản mà JSP cung cấp.

- Cho phép viết các câu lệnh điều khiển như vòng lặp và điều kiện (`if`, `for`, `while`)
- Có thể truy cập tham số request và dữ liệu session
- Dùng để xử lý logic, không chỉ để hiển thị kết quả

*Ghi chú của người dịch: mục lục GfG gọi mục này là "Scripting Elements", nhưng bài chỉ nói về scriptlet. Ba thành phần scripting của JSP là: expression `<%= %>`, scriptlet `<% %>` và declaration `<%! %>` (xem bài [Giới thiệu JSP](04-01-introduction-to-jsp.md)). Trong ứng dụng hiện đại, nên hạn chế scriptlet và dùng [EL](04-05-expression-language.md) cùng [JSTL](04-07-jstl-core-tags.md) thay thế.*

**Cú pháp:**

```jsp
<%
    // Java code here
%>
```

**Ví dụ:**

```jsp
<html>
<body>

<%
   int num = 10;
   out.println("Value of num is: " + num);
%>

</body>
</html>
```

**Kết quả:**

```
Value of num is: 10
```

### Cài đặt thẻ scriptlet JSP

#### Bước 1. Tạo Dynamic Web Project mới

- Vào: **File -> New -> Dynamic Web Project**
- Project Name: `Geeks`
- Target Runtime: chọn Apache Tomcat v9.0 (hoặc bất kỳ phiên bản nào đã cài)
- Dynamic Web Module Version: 3.1
- Bấm **Finish**

#### Bước 2: Tạo file `index.html`

Chuột phải vào `WebContent` -> **New -> Html File**

- Tên file: `index.html`.

```html
<!--index.html  -->
<!-- Example of JSP code which prints the Username  -->
<html>  
<body>  
<form action="Geeks.jsp"> 
<!-- move the control to Geeks.jsp when Submit button is click -->

Enter Username:
<input type="text" name="username">  
<input type="submit" value="Submit"><br/>  

</form>  
</body>  
</html>
```

#### Bước 3: Tạo file `Geeks.jsp`

Chuột phải vào `WebContent` -> **New -> JSP File**

- Tên file: `Geeks.jsp`

```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" 
"http://www.w3.org/TR/html4/loose.dtd">
<html>

<head>
<meta http-equiv="Content-Type" content="text/html;
charset=UTF-8">
<title>Insert title here</title>
</head>

<body>
<%  
String name=request.getParameter("username");  
out.print("Hello "+name);  
%>  
</body>

</html>
```

*Ghi chú của người dịch:*

- *Nếu mở thẳng `Geeks.jsp` mà không qua form, `getParameter` trả `null` và trang in "Hello null".*
- ***Bảo mật:** in thẳng tham số người dùng nhập ra trang mà không mã hóa HTML là lỗ hổng XSS (reflected cross-site scripting): nhập `<script>...</script>` làm tên thì đoạn script sẽ chạy trong trình duyệt. Nên dùng `<c:out value="${param.username}"/>` của JSTL, vốn tự mã hóa ký tự đặc biệt.*

#### Chạy project trong Eclipse với Apache Tomcat

Chuột phải vào project -> **Run As -> Run on Server** (chọn Apache Tomcat). Rồi truy cập trong trình duyệt bằng URL sau.

```
http://localhost:8080/Geeks/
```

![Scriptlet](https://media.geeksforgeeks.org/wp-content/uploads/20250801131919250559/Scriptlet.jpg)

*Kết quả*

Bấm submit:

![tagoutput](https://media.geeksforgeeks.org/wp-content/uploads/20250801144443812652/tagoutput.jpg)

*Kết quả*
