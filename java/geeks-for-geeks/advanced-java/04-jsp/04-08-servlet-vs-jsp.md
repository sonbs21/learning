# Khác biệt giữa Servlet và JSP

> Nguồn: https://www.geeksforgeeks.org/java/difference-between-servlet-and-jsp/

Servlet và JSP là các công nghệ phía server trong Java dùng để xây dựng ứng dụng web động. Dù cả hai đều xử lý request và response, chúng khác nhau về mục đích và cách dùng.

- Dùng servlet khi cần xử lý logic nghiệp vụ, xử lý form và quản lý request.
- Dùng JSP khi cần xây dựng trang web động có các thành phần giao diện và chỉ nhúng ít logic Java.

#### Servlet

[Servlet](../03-java-servlets/03-01-introduction-java-servlets.md) là một lớp Java dùng để xử lý request của client và sinh response động trên server. Nó chủ yếu được dùng để xử lý logic nghiệp vụ và điều khiển luồng ứng dụng.

- Xử lý request-response và dữ liệu form.
- Được viết hoàn toàn bằng Java, phù hợp cho logic backend.

**Ví dụ thực tế:** khi người dùng gửi form đăng nhập, servlet kiểm tra username và password với cơ sở dữ liệu và quyết định đăng nhập có thành công hay không.

#### JSP

[JSP](04-01-introduction-to-jsp.md) là một công nghệ phía server dùng để tạo trang web động bằng cách nhúng code Java vào HTML. Nó tập trung hơn vào phần trình bày và phát triển giao diện.

- Kết hợp HTML với Java để sinh nội dung động.
- Thiết kế giao diện dễ hơn so với servlet.

**Ví dụ thực tế:** sau khi đăng nhập thành công, một trang JSP hiển thị bảng điều khiển của người dùng với lời chào và thông tin người dùng.

### Servlet và JSP

Khác biệt giữa servlet và JSP như sau:

| Đặc điểm | Servlet | JSP (JavaServer Pages) |
|---|---|---|
| Định nghĩa | Một lớp Java dùng để xử lý request và sinh response | Một công nghệ dùng để tạo trang web động bằng HTML + Java |
| Loại | Code Java thuần | HTML có nhúng code Java |
| Biên dịch | Là lớp Java đã được biên dịch sẵn | Trước hết được chuyển thành servlet, rồi mới biên dịch |
| Phong cách code | Lấy Java làm trung tâm (nhiều logic) | Lấy HTML làm trung tâm (nhiều giao diện) |
| Độ dễ viết | Khó khi thiết kế giao diện | Dễ khi thiết kế giao diện |
| Trường hợp dùng | Logic nghiệp vụ, xử lý request | Tầng trình bày (view) |
| Hiệu năng | Nhanh hơn một chút (thực thi trực tiếp) | Chậm hơn một chút (phải chuyển thành servlet trước) |
| Bảo trì | Khó hơn (trộn giao diện vào code Java) | Dễ hơn (tách biệt các mối quan tâm) |
| Đối tượng có sẵn | Không có đối tượng ngầm định | Có các đối tượng ngầm định (request, response, session, …) |
| Hỗ trợ thẻ | Không có thư viện thẻ | Hỗ trợ JSTL và thẻ tùy biến |
| Vai trò trong MVC | Đóng vai trò Controller | Đóng vai trò View |

*Ghi chú của người dịch: khác biệt hiệu năng chỉ có ở **lần gọi đầu tiên** (khi JSP phải được dịch và biên dịch); sau đó JSP chạy chính là một servlet nên tốc độ tương đương. Có thể biên dịch trước JSP lúc build để bỏ cả độ trễ lần đầu. "Servlet không có đối tượng ngầm định" nghĩa là phải tự lấy chúng qua tham số và API (ví dụ `request.getSession()`, `getServletContext()`).*
