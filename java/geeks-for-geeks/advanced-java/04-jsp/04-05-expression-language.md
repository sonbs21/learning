# Expression Language trong JSP

> Nguồn: https://www.geeksforgeeks.org/advance-java/expression-language-in-jsp/

Expression Language (EL) là tính năng được giới thiệu trong JSP 2.0 để đơn giản hóa việc truy cập dữ liệu trong trang JSP. Nó cho phép lập trình viên lấy giá trị từ các đối tượng như `request`, `session` và `application` mà không phải viết code Java. EL giúp code dễ đọc hơn và giảm việc dùng scriptlet.

- Loại bỏ nhu cầu dùng scriptlet Java (`<% %>`)
- Cung cấp cú pháp đơn giản để truy cập dữ liệu từ các scope khác nhau

#### Cú pháp

```jsp
${expression}
```

#### Tại sao dùng Expression Language (EL)?

- Expression Language giúp việc truy cập dữ liệu dễ dàng hơn nhiều.
- Dữ liệu lưu trong các đối tượng có thể được lấy trực tiếp nhờ Expression Language.
- Dữ liệu được lưu trong các JavaBean.
- Nó cho phép truy cập một bean bằng cú pháp ngắn gọn, và cũng có thể chứa các literal.

Thông thường, để lấy dữ liệu từ các đối tượng này, ta phải viết thêm code. Ví dụ:

**1. Để lấy dữ liệu từ request, ta viết:**

```java
request.getParameter("name")
```

**2. Để lấy dữ liệu từ session, ta viết:**

```java
session.getAttribute("user")
```

Điều này làm code dài hơn và khó đọc hơn. Nhưng với Expression Language, ta có thể làm cùng việc đó một cách đơn giản hơn nhiều:

```jsp
${param.name}
${sessionScope.user}
```

![flow of Expression Language](https://media.geeksforgeeks.org/wp-content/uploads/20231021151653/Screenshot-from-2023-10-21-15-16-36.png)

*Truy cập dữ liệu từ các đối tượng*

#### Các cách dùng phổ biến

**1. Truy cập biến:** lấy giá trị của một biến

```jsp
${variableName}
${xxxScope.variableName}
```

**2. Truy cập thuộc tính:** lấy giá trị của một thuộc tính

```jsp
${object.property}
```

**3. Toán tử số học và logic:** thực hiện phép toán số học hoặc logic trên số

```jsp
${num1>num2}
${num1+num2}
```

**4. Biểu thức điều kiện:** tính một điều kiện và trả về một trong hai giá trị.

```jsp
${condition ? value1 : value2 }
```

**5. Duyệt collection:** duyệt qua một collection và in từng phần tử

```jsp
<c:forEach var="item" items = "${collection}" > ${item} </c:forEach >
```

**6. Truy cập tham số request:** lấy giá trị của một tham số request

```jsp
${param. parametersName}
```

*Ghi chú của người dịch: không có khoảng trắng sau dấu chấm: `${param.parametersName}`. `${variableName}` không kèm scope sẽ tìm lần lượt trong page → request → session → application. `<c:forEach>` là thẻ JSTL, cần khai báo `taglib` trước khi dùng.*

### Cách dùng Expression Language

#### 1. Đối tượng request

Đoạn code này minh họa cách truy cập và hiển thị giá trị một attribute của request bằng Expression Language (EL). Nó đặt attribute `request_name` của request là "GeeksforGeeks" rồi hiển thị giá trị đó bằng EL trong một phần tử HTML.

**Trước khi có Expression Language:**

```jsp
<!DOCTYPE html>
<html>
  <head>
    <title>Expression Language</title>
  </head>
  <!--(jsp code)-->
  <body>
     <% 
       request.setAttribute("request_name", "GeeksforGeeks");
       out.println(request.getAttribute("request_name"));
      %>
  </body>
  <!--(jsp code)-->
</html>
```

**Kết quả:**

```text
GeeksforGeeks
```

**Sau khi có Expression Language:**

```jsp
<!DOCTYPE html>
<html>
  <head>
    <title>Expression Language</title>
  </head>
  
  <body>
    <% request.setAttribute("request_name", "GeeksforGeeks"); %>
    <h3>${requestScope.request_name}</h3>
  </body>
</html>
```

**Kết quả:**

```text
GeeksforGeeks
```

#### 2. Dùng đối tượng session scope

Đoạn code này minh họa cách truy cập và hiển thị giá trị một attribute của session bằng EL. Nó đặt attribute `request_name` của session là "GeeksforGeeks" rồi hiển thị giá trị đó bằng EL trong một phần tử HTML.

**Trước khi có Expression Language:**

```jsp
<!DOCTYPE html>
<html>
  <head>
    <title>Expression Language</title>
  </head>
  
  <body>
     <% 
       session.setAttribute("session_name", "GeeksforGeeks");
       out.println(session.getAttribute("request_name"));
      %>
  </body>
    
</html>
```

**Kết quả:**

```text
GeeksforGeeks
```

**Sau khi có Expression Language:**

```jsp
<!DOCTYPE html>
<html>
  <head>
    <title>Expression Language</title>
  </head>
  
  <body>
    <% request.setAttribute("request_name", "GeeksforGeeks"); %>
      <h3> ${requestScope.request_name} </h3>
  </body>
    
</html>
```

**Kết quả:**

```text
GeeksforGeeks
```

*Ghi chú của người dịch: ví dụ session có hai lỗi. Đoạn "trước" lưu attribute tên `session_name` nhưng lại đọc `request_name`, nên thực tế in ra `null` chứ không phải "GeeksforGeeks". Đoạn "sau" chép nguyên ví dụ request, không dùng session. Phiên bản đúng:*

```jsp
<% session.setAttribute("session_name", "GeeksforGeeks"); %>
<h3>${sessionScope.session_name}</h3>
```

Một số đối tượng ngầm định trong Expression Language:

- `requestScope`: chứa các attribute riêng của HTTP request hiện tại.
- `param`: cho phép truy cập các tham số request gửi lên server.
- `paramValues`: cho phép truy cập giá trị tham số request dưới dạng mảng.
- `sessionScope`: chứa các attribute riêng của session người dùng hiện tại.
- `pageContent`: cho phép truy cập nhiều đối tượng và phương thức liên quan tới nội dung trang JSP.
- `pageScope`: chứa các attribute riêng của trang JSP hiện tại.
- `applicationScope`: chứa các attribute dùng chung cho toàn bộ ứng dụng web, …

*Ghi chú của người dịch: tên đúng là `pageContext` (không phải `pageContent`). Ngoài ra còn có `header`, `headerValues`, `cookie` và `initParam`.*

Expression Language cũng dùng được với:

- **Toán tử số học:** `+`, `-`, `*`, `/`, `%`
- **Toán tử logic:** `&&`, `||`, `!`
- **Toán tử quan hệ:** `==`, `!=`, `>`, `<`, `<=`, `>=`
- **Toán tử điều kiện:** `?`, `:`
- **Toán tử empty:** `empty`, dùng để kiểm tra một giá trị có rỗng không, như `null` hoặc collection/chuỗi rỗng

#### 3. Dùng Expression Language trong form

##### Biểu thức số học

Đoạn code này minh họa việc dùng EL để tính toán số học. Nó tính biểu thức `10+90` và hiển thị kết quả ngay trong một phần tử HTML.

```jsp
<!DOCTYPE html>
<html>
  <head>
    <title>Page Title</title>
  </head>
  
  <body>
    ${10+90}
  </body>
  
</html>
```

**Kết quả:**

```text
100
```

##### Các từ khóa dành riêng của Expression Language

Các từ khóa sau không được dùng làm tên biến trong Expression Language: `ge`, `ne`, `lt`, `le`, `gt`, `eq`, `true`, `false`, `null`, `and`, `or`, `div`, `not`, `instanceof`, `mod`, `empty`.

#### Ví dụ biểu thức điều kiện

```jsp
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Expression Language</title>
</head>
<body>
    <h1>Hey, ${user.name}</h1>
    <p>Age, ${user.age}</p>
    
    <c:set var="vote" value="${user.age >= 18 ? 'yes' : 'no'}" />
    <p>${vote} You are eligible to vote.</p>
</body>
</html>
```

**Kết quả:**

```text
Hey, Shekhar
Age, 20
yes You are eligible to vote.
```

*Ghi chú của người dịch: kết quả trên chỉ có được khi một servlet/controller đã đặt attribute `user` (có `name` = "Shekhar", `age` = 20) trước khi chuyển tới trang; bản thân trang không tạo `user`. Trang cũng thiếu `<%@ taglib prefix="c" uri="..." %>`, nên `<c:set>` không được xử lý và `${vote}` sẽ rỗng.*
