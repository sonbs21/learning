# Quản lý Session trong Java

> Nguồn: https://www.geeksforgeeks.org/java/session-management-in-java/

Quản lý Session (Session Management) trong Java được dùng để duy trì dữ liệu riêng của từng người dùng qua nhiều request trong một ứng dụng web. Vì HTTP là phi trạng thái (stateless), nó giúp giữ lại trạng thái người dùng giữa các lần tương tác. Nó đảm bảo tính liên tục cho đến khi session hết hạn hoặc người dùng đăng xuất.

- Các kỹ thuật phổ biến gồm Cookie, URL Rewriting, Hidden Field và `HttpSession`.
- Nó cải thiện trải nghiệm người dùng bằng cách giữ lại trạng thái đăng nhập và các tùy chọn cá nhân.
- Rất cần thiết cho việc xác thực và phân phối nội dung cá nhân hóa.

## Session

Session là một cơ chế phía server dùng để lưu dữ liệu người dùng qua nhiều request trong một ứng dụng web. Nó giúp duy trì trạng thái người dùng và đảm bảo tính liên tục trong quá trình tương tác.

- Được tạo tự động khi người dùng tương tác với ứng dụng.
- Được nhận diện bằng một session ID duy nhất lưu ở phía client.
- Hết hạn sau một khoảng thời gian không hoạt động hoặc khi bị hủy (invalidate) một cách tường minh.

### Tầm quan trọng của quản lý Session

Quản lý session rất cần thiết cho cả chức năng lẫn bảo mật của ứng dụng web. Lý do:

- Nó lưu trữ thông tin đăng nhập của người dùng một cách an toàn (thường được mã hóa) để hỗ trợ các tính năng như tự động đăng nhập.
- Dữ liệu session không được mã hóa tự động.
- Session cho thời gian phản hồi nhanh hơn nhờ truy cập nhanh dữ liệu tạm thời.
- Chúng giúp hạn chế truy cập từ các nguồn không được phép, tăng cường bảo mật cho ứng dụng và mạng.

## Vai trò của Cookie và các cơ chế theo dõi khác

Cookie và các cơ chế theo dõi rất cần thiết cho việc quản lý session. Chúng giúp website nhận diện người dùng, lưu tùy chọn và đảm bảo trải nghiệm an toàn, cá nhân hóa.

### 1. Session Cookie

- **Mục đích:** quản lý dữ liệu session tạm thời như trạng thái đăng nhập.
- **Cách hoạt động:** một session ID duy nhất được tạo và lưu trong cookie khi người dùng đăng nhập.
- **Hết hạn:** tự động bị xóa khi đóng trình duyệt.
- **Công dụng:** hỗ trợ tự động đăng nhập trong một session mà không phải nhập lại thông tin đăng nhập.

### 2. Persistent Cookie (cookie lưu lâu dài)

- **Mục đích:** lưu tùy chọn và cài đặt của người dùng trong thời gian dài.
- **Cách hoạt động:** vẫn được lưu trên thiết bị của người dùng kể cả sau khi đóng trình duyệt.
- **Công dụng:** cho phép trải nghiệm cá nhân hóa qua nhiều lần truy cập.

### 3. Các cơ chế theo dõi

- **Theo dõi người dùng:** JavaScript hoặc tracking pixel giám sát hành vi người dùng để phân tích và cải thiện UX.
- **Third-Party Cookie (cookie bên thứ ba):** được đặt bởi các domain bên ngoài để theo dõi xuyên trang (cross-site) và quảng cáo nhắm mục tiêu.

### 4. Các biện pháp bảo mật

- **CSRF Token:** ngăn chặn các hành động trái phép bằng cách lưu anti-CSRF token trong cookie.
- **Cờ Secure & HttpOnly:** chỉ gửi cookie qua HTTPS và chặn JavaScript truy cập cookie, giảm nguy cơ tấn công XSS.
- **Secure:** đảm bảo cookie chỉ được gửi qua HTTPS.
- **HttpOnly:** ngăn script phía client truy cập cookie, giảm rủi ro bị tấn công.

## Làm sao để lấy Session?

- Trong Java Servlets, session được quản lý bằng đối tượng `HttpSession`.
- `HttpSession` thuộc package `javax.servlet.http`.
- Nó cho phép theo dõi session của client và lưu thông tin người dùng.
- Được dùng để lưu và lấy attribute qua nhiều request của client.
- Giúp quản lý trạng thái session và dữ liệu người dùng hiệu quả.

### Lấy HttpSession trong Servlet

**1.** Dùng `request.getSession()` để lấy session hiện tại hoặc tạo session mới nếu chưa có.

```java
HttpSession session = request.getSession();
```

**2.** Dùng `request.getSession(true)` để bắt buộc tạo session mới nếu chưa có.

```java
HttpSession session = request.getSession(true);
```

**3.** Dùng `request.getSession(false)` để chỉ lấy session đã tồn tại (trả về `null` nếu chưa có).

```java
HttpSession session = request.getSession(false);
```

## Các method thường dùng

### 1. setAttribute(String name, Object value)

Gắn một giá trị với một tên trong session, cho phép dữ liệu được lưu và truy cập qua nhiều request.

```java
HttpSession session = request.getSession(); session.setAttribute("username", "GFG");
```

### 2. getAttribute(String name)

Trả về giá trị gắn với tên chỉ định trong session, dùng để lấy dữ liệu đã lưu trước đó.

```java
HttpSession session = request.getSession(); String username = (String) session.getAttribute("username");
```

### 3. removeAttribute(String name)

Xóa attribute có tên chỉ định khỏi session.

```java
HttpSession session = request.getSession(); session.removeAttribute("username");
```

### 4. invalidate()

Khi các dịch vụ đã hoàn tất, cần hủy đối tượng session. Cú pháp như sau.

```java
HttpSession session = request.getSession(); session.invalidate();
```

**Ví dụ**

```java
import javax.servlet.http.*;

@WebServlet("/api")
public class GFG extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
        // Retrieve the HttpSession object
        HttpSession session = request.getSession();

        // Use HttpSession methods
        session.setAttribute("username", "GFG");
        String value = (String) session.getAttribute("username");
    }
}
```

**Giải thích:** trong ví dụ trên, method `getSession()` được gọi trên đối tượng `HttpServletRequest` để lấy `HttpSession`. Khi đã có đối tượng `HttpSession`, bạn có thể dùng các method của nó để đặt và lấy attribute của session.

## Các cơ chế theo dõi Session trong Servlet

Để duy trì session giữa web server và web client, có thể dùng các cách sau.

### 1. Cookie

- Server gán cho client một session ID duy nhất dưới dạng cookie.
- Ở các request tiếp theo, client gửi kèm cookie này, giúp server nhận diện session.
- Cách này phụ thuộc vào trình duyệt và có thể không hoạt động nếu cookie bị tắt hoặc bị chặn.
- Ví dụ cú pháp:

```java
Cookie cookie = new Cookie("sessionId", "123456"); 
response.addCookie(cookie);
```

### 2. Hidden Form Field (trường ẩn trong form)

- Server nhúng một input ẩn chứa session ID vào form HTML:

```html
<input type = "hidden" name = "sessionId" value = "12345">
```

- Cách này gửi session ID kèm mỗi lần submit form, cho phép server theo dõi session.
- Nó chỉ hoạt động khi submit form, không hoạt động với hyperlink thông thường (`<a href="">`), vì vậy không phù hợp cho việc theo dõi session nói chung.

### 3. URL Rewriting

- Session ID được nối vào URL dưới dạng query parameter.
- Điều này giúp server nhận diện session và xử lý request của client.
- Hoạt động độc lập với cài đặt trình duyệt (khác với cookie).
- Không phù hợp cho trang tĩnh vì URL được tạo động.

**Ví dụ:**

```java
String urlWithSessionId = response.encodeURL("/api");
```

## Vòng đời Session

Các giai đoạn mà một session người dùng trải qua, từ lúc được tạo cho đến khi hết hạn, tạo nên vòng đời session. Trong bối cảnh ứng dụng web, vòng đời này liên quan đến việc quản lý dữ liệu riêng của người dùng qua nhiều request trong session. Các giai đoạn chính của vòng đời session được mô tả dưới đây.

### 1. Tạo Session

- **Kích hoạt:** session được tạo khi người dùng đăng nhập lần đầu.
- **Hành động:** server tạo một `HttpSession` mới, sinh một session ID duy nhất và lưu nó (thường dưới dạng cookie) trong trình duyệt của client.

### 2. Đặt Attribute

- **Kích hoạt:** sau khi session được tạo, các attribute cần thiết được thêm vào.
- **Hành động:** attribute được lưu bằng `setAttribute()` của `HttpSession`, giúp chúng truy cập được qua nhiều request.

**Ví dụ:**

```java
HttpSession session = request.getSession();
 session.setAttribute("username", "GFG");
```

### 3. Tương tác của Client

- **Kích hoạt:** người dùng gửi thêm request trong khi tương tác với ứng dụng.
- **Hành động:** session ID được gửi kèm mỗi request, cho phép lấy dữ liệu bằng `getAttribute()`.

**Ví dụ:**

```java
HttpSession session = request.getSession(); 
String username = (String) session.getAttribute("username");
```

### 4. Hủy Session (Invalidation)

- **Kích hoạt:** session kết thúc thủ công hoặc sau khi hết thời gian chờ không hoạt động (inactivity timeout).
- **Hành động:** `invalidate()` xóa toàn bộ dữ liệu session, hoặc session tự hết hạn sau một khoảng thời gian định sẵn.

```java
HttpSession session = request.getSession(); session.invalidate();
```

### 5. Hết hạn Session (Expiration)

- **Kích hoạt:** ta có thể đặt session timeout, tức thời gian tồn tại tối đa được định nghĩa sẵn.
- **Hành động:** khi việc duyệt web kết thúc, ta có thể xóa dữ liệu và tùy chọn của người dùng dựa trên khoảng thời gian không hoạt động tối đa.

```java
HttpSession session = request.getSession(); 
// Session will be invalidated after 30 minutes of inactivity
session.setMaxInactiveInterval(1800); 
```

## Ví dụ về quản lý Session

Ví dụ dưới đây minh họa việc tạo session, đặt và lấy attribute, rồi cuối cùng hủy session.

```java
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/api")
public class GFG extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Get the HttpSession object. If it doesn't exist, a new one will be created.
        HttpSession session = request.getSession();

        // Set a session attribute
        session.setAttribute("username", "GFG");

        // Retrieve the session attribute
        String username = (String) session.getAttribute("username");

        // Display the attribute value in the response
        response.getWriter().println("Username from Session: " + username);
        
        // Invalidate the session after displaying the attribute
        session.invalidate();
    }
}
```

**Giải thích:** servlet `/api` xử lý request bằng `doGet()` và tạo hoặc lấy session bằng `request.getSession()`. Nó lưu và lấy attribute `"username"`, hiển thị nó trong response, và cuối cùng hủy session bằng `invalidate()`.
