# Vòng đời của JSP

> Nguồn: https://www.geeksforgeeks.org/java/life-cycle-of-jsp/

Vòng đời của một JavaServer Page (JSP) gồm nhiều giai đoạn: bắt đầu từ khi được tạo, tiếp theo là được dịch thành servlet, và cuối cùng được quản lý theo vòng đời servlet. JSP engine tự động xử lý quá trình này.

- JSP được dịch thành servlet và được servlet container quản lý trong suốt vòng đời của nó.
- Servlet được server biên dịch và nạp.
- Phương thức `jspInit()` được gọi một lần để khởi tạo.

**Ví dụ thực tế:** khi bạn mở trang đăng nhập của một website, file JSP trước hết được chuyển thành servlet và khởi tạo. Mỗi lần người dùng nhập thông tin đăng nhập, phương thức `_jspService()` xử lý request và hiển thị kết quả (thành công hoặc lỗi), và khi server dừng, `jspDestroy()` được gọi.

### Vòng đời JSP

Vòng đời JSP (JavaServer Pages) định nghĩa các giai đoạn một trang JSP trải qua trên server, từ lúc được tạo tới lúc bị hủy. Nó giải thích cách một JSP được dịch thành servlet, được thực thi để xử lý request, và cuối cùng bị gỡ bỏ khi không còn cần.

![Life-Cycle-of-JSP](https://media.geeksforgeeks.org/wp-content/uploads/20250205123140571991/Life-Cycle-of-JSP.webp)

### Các bước trong vòng đời JSP

Dưới đây là các bước của vòng đời JSP.

#### 1. Dịch JSP thành servlet

- File JSP được phân tích và chuyển thành một file mã nguồn servlet Java (`test.java`).
- Bước này kiểm tra tính đúng đắn của cú pháp.

```java
// The JSP is converted to a servlet class.
public class TestServlet extends HttpServlet {
    // The generated servlet code
}
```

*Ghi chú của người dịch: đây chỉ là minh họa. Trong thực tế, Tomcat sinh ra file như `test_jsp.java` chứa lớp `test_jsp` kế thừa `org.apache.jasper.runtime.HttpJspBase` (lớp này lại kế thừa `HttpServlet` và cài đặt `HttpJspPage`). Có thể xem file sinh ra trong thư mục `work` của Tomcat.*

#### 2. Biên dịch trang JSP

- File `test.java` được sinh ra được biên dịch thành file class (`test.class`).
- Bước này chuyển code servlet thành bytecode.

```java
// JSP is automatically converted into a servlet, such as

public class TestServlet extends HttpServlet {
    // Generated servlet code here
}
```

#### 3. Nạp lớp (classloading)

- Container nạp động lớp đã biên dịch.

#### 4. Tạo instance

- Container tạo một instance của lớp servlet được sinh ra.
- Instance này xử lý nhiều request, trừ khi được cấu hình khác.

```java
// The container creates an instance automatically.
TestServlet servlet = new TestServlet();
```

#### 5. Khởi tạo (`jspInit()`)

- Phương thức này chỉ được gọi một lần khi JSP được nạp lần đầu.
- Dùng để khởi tạo tài nguyên như kết nối cơ sở dữ liệu hoặc cấu hình.

```java
public void jspInit() {
  
    // Initialization code, like setting up resources.
    System.out.println("JSP Initialized.");
}
```

*Ghi chú của người dịch: trong trang JSP, ta ghi đè `jspInit()` (và `jspDestroy()`) bằng thẻ declaration `<%! ... %>`.*

#### 6. Xử lý request (`_jspService()`)

- Phương thức này được gọi cho mỗi request.
- Nó không thể bị ghi đè vì được sinh tự động và được khai báo là `final`.
- Nó nhận các đối tượng `HttpServletRequest` và `HttpServletResponse` để xử lý request.

```java
public void _jspService(HttpServletRequest request, HttpServletResponse response) {
  
    // Code that handles the request, like generating HTML output.
    response.getWriter().write("<html><body>Hello, World!</body></html>");
}
```

*Ghi chú của người dịch: lý do đúng là tác giả trang JSP **không được tự định nghĩa** `_jspService()` (đặc tả JSP cấm), vì container sinh phương thức này từ nội dung trang; nó không nhất thiết được khai báo `final`. Đoạn code minh họa cũng không biên dịch được như vậy, vì `response.getWriter()` ném `IOException` mà phương thức không khai báo `throws IOException, ServletException`.*

#### 7. Dọn dẹp JSP (`jspDestroy()`)

- Phương thức này được gọi một lần trước khi gỡ JSP khỏi dịch vụ.
- Dùng để giải phóng tài nguyên, như đóng kết nối cơ sở dữ liệu hoặc đóng các file đang mở.

```java
public void jspDestroy() {
  
    // Clean up resources like closing database connections.
    System.out.println("JSP Destroyed.");
}
```

Vòng đời này đảm bảo các trang JSP được container của server biên dịch, quản lý và dọn dẹp một cách hiệu quả.

*Ghi chú của người dịch: bước 1–2 không lặp lại ở mỗi request; container chỉ dịch và biên dịch lại khi file `.jsp` thay đổi (hoặc lần đầu được gọi). So sánh với [vòng đời servlet](../03-java-servlets/03-04-life-cycle-of-a-servlet.md).*
