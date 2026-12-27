# Vòng đời của Servlet

> Nguồn: https://www.geeksforgeeks.org/java/life-cycle-of-a-servlet/

Servlet là một chương trình Java phía server, xử lý request của client và tạo response động. Vòng đời của nó do Servlet container quản lý thông qua API `jakarta.servlet`.

- Được [Servlet](https://www.geeksforgeeks.org/java/introduction-java-servlets/) container quản lý thông qua các method vòng đời đã được định nghĩa
- Giúp xây dựng ứng dụng web hiệu quả và có khả năng mở rộng

> **Lưu ý:** từ Jakarta EE 9 trở lên, hãy dùng package `jakarta.servlet.*` thay cho namespace cũ `javax.servlet.*`.

## Các trạng thái trong vòng đời Servlet

Vòng đời Servlet gồm bốn giai đoạn chính:

- Nạp (load) Servlet
- Khởi tạo Servlet
- Xử lý request của client
- Hủy Servlet

![State-of-sevlet-life-cycle](https://media.geeksforgeeks.org/wp-content/uploads/20250205142106489023/State-of-sevlet-life-cycle.webp)

### 1. Nạp Servlet

Giai đoạn đầu tiên của vòng đời Servlet là nạp lớp Servlet vào bộ nhớ và tạo instance của nó. Servlet container thực hiện các thao tác sau:

- **Nạp (Loading):** Servlet container nạp lớp Servlet vào bộ nhớ.
- **Tạo instance (Instantiation):** container tạo một instance của Servlet bằng constructor không tham số.

**Khi nào Servlet được nạp?**

- Khi ứng dụng khởi động (nếu được cấu hình trong deployment descriptor).
- Ở request đầu tiên của client (lazy loading — nạp lười).

### 2. Khởi tạo Servlet

Sau khi tạo instance, container khởi tạo Servlet bằng method `init()`.

- Method `init(ServletConfig config)` được gọi một lần trong suốt vòng đời của Servlet.
- Nó chuẩn bị cho Servlet sẵn sàng xử lý request (ví dụ: thiết lập kết nối cơ sở dữ liệu).
- Chỉ được gọi một lần, khác với `service()` được gọi cho mỗi request.

**Ví dụ:**

```java
@Override
public void init() throws ServletException {
    // Initialization code (e.g., database connection)
}
```

### 3. Xử lý request

Sau khi được khởi tạo, Servlet sẵn sàng xử lý request của client.

**1. Các đối tượng Request và Response**

- Các đối tượng `ServletRequest` và `ServletResponse` được container tạo ra cho mỗi chu kỳ request-response của client.
- Với HTTP, các đối tượng `HttpServletRequest` và `HttpServletResponse` được sử dụng.

**2. Method service()**

- Container gọi `service(ServletRequest req, ServletResponse res)` cho mỗi request.
- Xác định loại HTTP request (GET, POST, PUT, DELETE).
- Chuyển (delegate) request tới các method phù hợp: `doGet()`, `doPost()`, …

**Ví dụ:**

```java
@Override
public void service(ServletRequest req, ServletResponse res) 
        throws ServletException, IOException {
    // Handle request and generate response
}
```

### 4. Hủy Servlet

Khi Servlet container quyết định gỡ bỏ Servlet, nó thực hiện các bước sau:

- **Cho các thread đang chạy hoàn tất:** container đảm bảo mọi thread đang thực thi method `service()` hoàn thành công việc của chúng.
- **Gọi method destroy():** container gọi method `destroy()` để Servlet giải phóng tài nguyên (ví dụ: đóng kết nối cơ sở dữ liệu, giải phóng bộ nhớ).
- **Giải phóng instance Servlet:** sau khi `destroy()` thực thi xong, Servlet container bỏ mọi tham chiếu tới instance Servlet, khiến nó đủ điều kiện để được garbage collection thu gom.

## Các method vòng đời của Servlet

Servlet có ba method vòng đời:

- `init()`
- `service()`
- `destroy()`

![Life-Cycle-of-Servlet](https://media.geeksforgeeks.org/wp-content/uploads/20250205142148669085/Life-Cycle-of-Servlet.webp)
*Vòng đời của Servlet*

### 1. Method init()

- Được gọi một lần khi Servlet được tạo instance.
- Dùng để khởi tạo tài nguyên (ví dụ: kết nối cơ sở dữ liệu).
- Method `init()` không tham số thường được override vì bên trong nó đã dùng `ServletConfig` và giúp việc khởi tạo đơn giản hơn.

**Ví dụ:**

```java
@Override
public void init() throws ServletException {
    // Initialization code
}
```

- Có thể xử lý exception trong `init()`.
- Không nên dùng constructor để khởi tạo vì constructor không thể ném `ServletException`.

### 2. Method service()

- Xử lý request và response của client.
- Xác định loại HTTP request (GET, POST, PUT, DELETE) và chuyển tới `doGet()`, `doPost()`, …

**Ví dụ:**

```java
@Override
public void service(ServletRequest req, ServletResponse res) 
        throws ServletException, IOException {
    // Request handling code
}
```

- Kết nối client và server.
- Nhận các đối tượng `ServletRequest` và `ServletResponse`.

### 3. Method destroy()

- Được gọi một lần ở cuối vòng đời của Servlet.
- Dọn dẹp tài nguyên (ví dụ: đóng kết nối DB, giải phóng bộ nhớ).

**Ví dụ:**

```java
@Override
public void destroy() {
    // Cleanup code
}
```

## Ví dụ Java Servlet

Dưới đây là một chương trình mẫu minh họa Servlet trong Java.

```java
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;

public class AdvanceJavaConcepts extends HttpServlet {
    private String output; // Immutable (thread-safe)

    @Override
    public void init() throws ServletException {
        output = "Advance Java Concepts";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
        throws ServletException, IOException {
        resp.setContentType("text/html");
        try (PrintWriter out = resp.getWriter()) {
            out.println(output); // Thread-safe
        }
    }

    @Override
    public void destroy() {
        System.out.println("Servlet destroyed");
    }
}
```

**Giải thích:**

- **Method init():** khởi tạo biến `output` khi Servlet được nạp lần đầu.
- **Method doGet():** ghi response về client bằng `PrintWriter`.
- **An toàn luồng (Thread Safety):** `output` là bất biến (immutable), đảm bảo nhiều thread truy cập an toàn.
- **Method destroy():** được gọi trước khi gỡ Servlet để giải phóng tài nguyên hoặc dọn dẹp.
