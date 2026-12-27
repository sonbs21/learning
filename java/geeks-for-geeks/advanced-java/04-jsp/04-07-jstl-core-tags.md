# Các thẻ JSTL Core

> Nguồn: https://www.geeksforgeeks.org/java/jstl-core-tags/

Các thẻ JSTL Core cung cấp các chức năng dùng chung trong [JSP](04-01-introduction-to-jsp.md) bằng cách thay scriptlet Java bằng các thẻ đơn giản cho điều kiện, vòng lặp, biến và xử lý URL, tạo nền tảng cho các ứng dụng JSP theo mô hình MVC. Nó có nhiều công dụng:

- Tránh code Java (`<% %>`) trong trang JSP
- Cải thiện khả năng đọc và bảo trì
- Cung cấp logic điều kiện và vòng lặp gọn gàng
- Hỗ trợ kiến trúc MVC

#### Khai báo

Để dùng các thẻ JSTL Core, thêm directive sau ở đầu trang JSP:

```jsp
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
```

- `uri` xác định thư viện JSTL core
- `prefix="c"` dùng để truy cập các thẻ core

*Ghi chú của người dịch: Tomcat không có sẵn JSTL; phải thêm thư viện vào ứng dụng (ví dụ file jar trong `WEB-INF/lib` hoặc dependency Maven). URI `http://java.sun.com/jsp/jstl/core` dùng với JSTL 1.2 (`javax`, Tomcat 9 trở xuống). Với Jakarta EE 10 (Tomcat 10.1+) và JSTL 3.0, URI mới là `jakarta.tags.core` (URI cũ vẫn được chấp nhận để tương thích).*

### Các thẻ JSTL Core thường dùng

#### 1. `<c:set>`

[c:set](https://www.geeksforgeeks.org/java/jstl-core-c-set-tag/) dùng để gán giá trị cho một biến, có thể dùng trong scope chỉ định của trang JSP.

```jsp
<c:set var="name" value="Geeks" />
```

**Giải thích:**

- Lưu giá trị vào scope page, request, session hoặc application
- Dùng cho biến tạm

#### 2. `<c:remove>`

[c:remove](https://www.geeksforgeeks.org/advance-java/jstl-core-c-remove-tag/) xóa biến chỉ định khỏi một scope cụ thể.

```jsp
<c:remove var="name" scope="session" />
```

**Giải thích:** giúp quản lý bộ nhớ và xóa các attribute không dùng nữa.

#### 3. `<c:out>`

[c:out](https://www.geeksforgeeks.org/advance-java/jstl-core-c-out-tag/) hiển thị dữ liệu ra trang và tự động mã hóa (escape) các ký tự HTML.

```jsp
<c:out value="${username}" />
```

**Giải thích:**

- Thay cho `out.print()`
- Ngăn tấn công XSS
- Hiển thị giá trị mặc định nếu `null`

#### 4. `<c:forEach>`

[c:forEach](https://www.geeksforgeeks.org/advance-java/jstl-core-c-foreach-tag/) dùng để duyệt qua một collection hoặc mảng.

```jsp
<c:forEach var="i" begin="1" end="5">
    ${i}<br>
</c:forEach>
```

**Giải thích:**

- Thay cho vòng lặp `for`
- Dùng để duyệt list, mảng và map

#### 5. `<c:import>`

[c:import](https://www.geeksforgeeks.org/advance-java/jstl-core-c-import-tag/) dùng để chèn nội dung từ URL tương đối hoặc tuyệt đối, trong hoặc ngoài server.

```jsp
<c:import url="header.jsp" />
```

**Giải thích:**

- Hoạt động giống include
- Hỗ trợ URL bên ngoài

#### 6. `<c:param>`

[c:param](https://www.geeksforgeeks.org/advance-java/jstl-core-c-param-tag/) thêm một tham số vào URL, form hoặc một action JSP khác, thường dùng với `<c:redirect>` hoặc `<c:import>`.

```jsp
<c:param name="userId" value="123" />
```

**Giải thích:**

- Dùng bên trong `<c:redirect>` hoặc `<c:import>`
- Truyền dữ liệu một cách động
- Hỗ trợ biểu thức (`${...}`) cho giá trị

#### 7. `<c:redirect>`

[c:redirect](https://www.geeksforgeeks.org/advance-java/jstl-core-c-redirect-tag/) dùng để chuyển hướng trang tới một URL khác.

```jsp
<c:redirect url="home.jsp" />
```

**Giải thích:**

- Gửi một chuyển hướng phía client (HTTP 302)
- Có thể chứa `<c:param>` để truyền tham số query
- Hữu ích để điều hướng sau khi submit form hoặc xử lý logic

#### 8. `<c:catch>`

[c:catch](https://www.geeksforgeeks.org/advance-java/jstl-core-c-catch-tag/) bắt exception trong JSP và cho phép xử lý tùy biến mà không làm hỏng trang.

```jsp
<c:catch var="error">
    <c:out value="${1/0}" />
</c:catch>
<c:if test="${not empty error}">
    <p>Error occurred: ${error}</p>
</c:if>
```

**Giải thích:**

- Tránh trang bị sập do lỗi lúc chạy
- Bắt exception vào một biến (`var`)
- Có thể kết hợp với logic điều kiện để hiển thị thông báo lỗi

*Ghi chú của người dịch: ví dụ này không minh họa được `<c:catch>`: trong EL, phép chia `/` luôn tính theo số thực, nên `${1/0}` cho kết quả `Infinity` chứ không ném exception; trang in "Infinity" và `error` rỗng. Muốn thấy exception bị bắt, thử ví dụ như `<c:import url="khong-ton-tai.jsp"/>`.*

#### 9. `<c:if>`

[c:if](https://www.geeksforgeeks.org/advance-java/jstl-core-c-if-tag/) dùng để đưa câu lệnh điều kiện vào trang JSP. Phần thân chỉ được tính khi điều kiện đúng.

```jsp
<c:if test="${age >= 18}">
    Eligible to vote
</c:if>
```

**Giải thích:**

- Hoạt động giống câu lệnh `if`
- Không có `else` (dùng `<c:choose>` thay thế)

#### 10. `<c:choose>`, `<c:when>`, `<c:otherwise>`

Dùng để đưa câu lệnh điều kiện vào trang. Cho phép nhiều điều kiện, tương tự chuỗi if-else hoặc câu lệnh switch case.

- [`<c:choose>`](https://www.geeksforgeeks.org/advance-java/jstl-core-c-choose-c-when-c-otherwise-tag/): đánh dấu bắt đầu khối điều kiện và bao các thẻ `<c:when>` và `<c:otherwise>`.
- [`<c:when>`](https://www.geeksforgeeks.org/advance-java/jstl-core-c-choose-c-when-c-otherwise-tag/): đưa ra điều kiện và bao phần thân được thực thi nếu điều kiện đúng.
- [`<c:otherwise>`](https://www.geeksforgeeks.org/advance-java/jstl-core-c-choose-c-when-c-otherwise-tag/): bao nội dung được thực thi nếu mọi điều kiện ở trên đều sai.

```jsp
<c:choose>
    <c:when test="${marks >= 90}">Grade A</c:when>
    <c:when test="${marks >= 60}">Grade B</c:when>
    <c:otherwise>Fail</c:otherwise>
</c:choose>
```

**Giải thích:**

- Chỉ một nhánh được thực thi
- Gọn gàng hơn so với dùng nhiều thẻ `<c:if>`

#### 11. `<c:url>`

Thẻ [`<c:url>`](https://www.geeksforgeeks.org/advance-java/jstl-core-c-url-tag/) dùng để dựng URL với mã hóa và tham số đúng.

```jsp
<c:url value="/home.jsp" />
```

**Giải thích:**

- Xử lý việc theo dõi session (thêm `jsessionid` khi trình duyệt tắt cookie)
- Tránh link hỏng (tự thêm context path của ứng dụng vào URL bắt đầu bằng `/`)
