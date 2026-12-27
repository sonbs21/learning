# Directive trong JSP

> Nguồn: https://www.geeksforgeeks.org/java/directives-in-jsp/

Directive (chỉ thị) JSP là các chỉ dẫn đặc biệt trong trang JSP, hướng dẫn web container trong giai đoạn dịch (translation). Chúng giúp điều khiển hành vi của trang, chèn tài nguyên và dùng các thư viện thẻ bên ngoài.

- Directive cung cấp các thiết lập chung áp dụng cho toàn bộ trang JSP.
- Chúng được xử lý lúc dịch, không phải lúc xử lý request.
- Có ba loại chính: directive `page`, `include` và `taglib`.

**Cú pháp:**

```jsp
<%@ directive attribute = "value"%>
```

Directive có thể có nhiều thuộc tính, liệt kê dưới dạng cặp khóa-giá trị và ngăn cách bằng dấu phẩy. Khoảng trắng giữa ký hiệu `@` và tên directive, và giữa thuộc tính cuối cùng và `%>` đóng, là tùy chọn.

*Ghi chú của người dịch: các thuộc tính được ngăn cách bằng **khoảng trắng**, không phải dấu phẩy, ví dụ `<%@ page contentType="text/html" pageEncoding="UTF-8" %>`. Dấu phẩy chỉ xuất hiện **bên trong** giá trị của `import` để liệt kê nhiều lớp: `import="java.util.Date, java.util.List"`.*

*Ghi chú của người dịch (áp dụng cho cả bài): nhiều ví dụ dưới đây viết `<% = ... %>` (có khoảng trắng giữa `%` và `=`). Đó **không** phải thẻ expression mà là một scriptlet bắt đầu bằng dấu `=`, nên trang sẽ báo lỗi biên dịch. Phải viết liền `<%= ... %>`. Ngoài ra, các dòng `//JSP code ...` ở đầu một số ví dụ không phải chú thích JSP: chúng nằm ngoài thẻ nên sẽ được in nguyên văn ra trang; chú thích JSP đúng là `<%-- ... --%>`.*

### Các loại directive JSP

Có ba directive JSP như sau:

#### 1. Directive page

Directive `page` dùng để định nghĩa các thuộc tính áp dụng cho trang JSP, như kích thước bộ đệm được cấp, các package và lớp/interface được import, loại trang, …

- Định nghĩa các thuộc tính ở mức trang như import, kích thước bộ đệm và kiểu nội dung.
- Dùng để cấu hình cách trang JSP hoạt động.

**Cú pháp:**

```jsp
<%@page attribute = "value"%>
```

#### Các thuộc tính

Dưới đây là các thuộc tính có thể định nghĩa bằng directive `page`:

**1. `import`:** cho container biết cần import những package/lớp nào vào chương trình.

**Cú pháp:**

```jsp
<%@page import = "value"%>
```

**Ví dụ:**

```jsp
<%-- JSP code to demonstrate how to use page
 directive to import a package --%>

<%@page import = "java.util.Date"%>
<%Date d = new Date();%>
<%=d%>
```

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/page-import.png)

**2. `contentType`:** định nghĩa định dạng của dữ liệu trao đổi giữa client và server. Nó làm cùng việc với phương thức `setContentType` trong servlet.

**Cú pháp:**

```jsp
<%@page contentType="value"%>
```

**Ví dụ sử dụng:**

```jsp
<%-- JSP code to demonstrate how to use
page directive to set the type of content --%>

<%@page contentType = "text/html" %>
<% = "This is sparta" %>
```

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/page-import-1.png)

**3. `info`:** định nghĩa chuỗi có thể in ra bằng phương thức `getServletInfo()`.

**Cú pháp:**

```jsp
<%@page info="value"%>
```

**Ví dụ sử dụng:**

```jsp
<%-- JSP code to demonstrate how to use page
 directive to set the page information --%>

<%@page contentType = "text/html" %>
<% = getServletInfo()%>
```

*Ghi chú của người dịch: ví dụ này không hề dùng thuộc tính `info`; cần thêm `<%@page info="..."%>` thì `getServletInfo()` mới trả về chuỗi đó.*

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/page-import-2.png)

**4. `buffer`:** định nghĩa kích thước bộ đệm được cấp để xử lý trang JSP. Kích thước tính bằng kilobyte.

**Cú pháp:**

```jsp
<%@page buffer = "size in kb"%>
```

*Ghi chú của người dịch: giá trị phải có hậu tố `kb` (ví dụ `buffer="16kb"`) hoặc là `none`; mặc định là 8kb.*

**5. `isELIgnored`:** cho biết trang có hỗ trợ expression language hay không. Mặc định là `false`. Nếu đặt `true`, expression language bị tắt.

**Cú pháp:**

```jsp
<%@page isElIgnored = "true/false"%>
```

*Ghi chú của người dịch: tên thuộc tính đúng là `isELIgnored` (chữ `L` hoa), như trong ví dụ dưới; `isElIgnored` sẽ bị container báo lỗi thuộc tính không hợp lệ.*

**Ví dụ sử dụng:**

```jsp
<%-- JSP code to demonstrate how to use page 
directive to ignore expression language --%>

<%@page contentType = "text/html" %>
<%@page isELIgnored = "true"%>
<body bgcolor = "blue">
<c:out value = "${'This is sparta}"/>
</body>
```

**Kết quả:**

(trang trống)

![](https://media.geeksforgeeks.org/wp-content/uploads/page-import-4.png)

*Ghi chú của người dịch: trang trống không chỉ vì EL bị tắt. Trang không khai báo `taglib` cho tiền tố `c`, nên `<c:out>` bị coi là văn bản thường và trình duyệt bỏ qua thẻ lạ đó. Biểu thức `${'This is sparta}` cũng thiếu dấu `'` đóng.*

**6. `errorPage`:** định nghĩa trang cần chuyển tới khi trang hiện tại gặp exception.

**Cú pháp:**

```jsp
<%@page errorPage = "true/false"%>
```

*Ghi chú của người dịch: giá trị của `errorPage` là **đường dẫn** tới trang lỗi (như ví dụ dưới `errorPage = "error.jsp"`), không phải `true/false`; `true/false` là giá trị của `isErrorPage`.*

**Ví dụ sử dụng:**

```jsp
//JSP code to divide two numbers
<%@ page errorPage = "error.jsp" %>  

<%   
// dividing the numbers
int z = 1/0;  

 // result 
out.print("division of numbers is: " + z);   
%>
```

**7. `isErrorPage`:** xác định trang có phải là trang lỗi hay không. Khi đánh dấu một trang là trang lỗi, trang đó dùng được đối tượng ngầm định `exception` để hiển thị các exception đã xảy ra.

**Cú pháp:**

```jsp
<%@page isErrorPage="true/false"%>
```

**Ví dụ:**

```jsp
//JSP code for error page, which displays the exception
<%@ page isErrorPage = "true" %>  
   
<h1>Exception caught</h1>  
   
The exception is: <% = exception %> 
Output:
```

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/index-10-1.png)

#### 2. Directive include

Directive `include` dùng để chèn các file khác vào trang JSP hiện tại. Các file này có thể là file HTML, file JSP khác, … Ưu điểm của directive include là cho phép dùng lại code.

- Dùng để chèn một file khác (HTML/JSP) vào JSP hiện tại.
- Giúp dùng lại code và bảo trì dễ hơn.

**Cú pháp:**

```jsp
<%@include file = "file location"%>
```

**Ví dụ:** trong code sau, ta chèn nội dung của một file HTML vào trang JSP.

`a.html`:

```html
<h1>This is the content of a.html</h1>
```

`index.jsp`:

```jsp
<% = Local content%>
<%@include file = "a.html"%>
<% = local content%>
```

*Ghi chú của người dịch: `<% = Local content%>` không hợp lệ (xem ghi chú đầu bài), và `Local content` cũng không phải một biểu thức Java. Ý đồ là in một đoạn văn bản trước và sau phần được chèn, nên chỉ cần viết văn bản thường. Directive `include` chèn nội dung file **lúc dịch** (tĩnh); để chèn lúc chạy (động) dùng action `<jsp:include page="..."/>`.*

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/page-import-5.png)

#### 3. Directive taglib

Directive `taglib` trong JSP dùng để khai báo một thư viện thẻ chứa các thẻ tùy biến. Nó cho phép lập trình viên dùng các thẻ định nghĩa sẵn (như JSTL) thay vì viết code Java trong trang JSP.

- Dùng để khai báo thư viện thẻ tùy biến như JSTL.
- Cho phép thay code Java bằng các thẻ định nghĩa sẵn.

**Cú pháp:**

```jsp
<%@taglib uri = "library url" prefix="the prefix to 
identify the tags of this library with"%>
```

**Ví dụ:**

```jsp
<%-- JSP code to demonstrate 
taglib directive--%>
<%@ taglib uri = "http://www.oracle.com/technetwork/java/index.html" 
prefix = "c" %>  
  
<c:out value = "${'This is Sparta'}"/>
```

*Ghi chú của người dịch: URI `http://www.oracle.com/technetwork/java/index.html` không phải URI của thư viện thẻ nào, nên `<c:out>` sẽ không hoạt động. URI của JSTL core là `http://java.sun.com/jsp/jstl/core` (JSTL 1.2, `javax`) hoặc `jakarta.tags.core` (JSTL 3.0, Jakarta EE 10); xem bài [JSTL](04-07-jstl-core-tags.md).*

Directive `taglib` dùng để liên kết một thư viện thẻ (như JSTL) để có thể dùng các thẻ tùy biến thay cho code Java. Tiền tố (ví dụ `c`) dùng để xác định và truy cập các thẻ này trong trang JSP.

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/Untitled-113.png)
