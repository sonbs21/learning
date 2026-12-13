# Servlet – Hướng dẫn đầy đủ

> Nguồn: https://www.geeksforgeeks.org/advance-java/servlet-complete-tutorial/
>
> *Ghi chú của người dịch: đây là trang mục lục tổng hợp. Các bài đã được dịch trong thư mục này được trỏ tới file local; các bài còn lại trỏ về GeeksforGeeks.*

[Servlet](03-01-introduction-java-servlets.md) là một công nghệ web của Java dùng để xây dựng ứng dụng web động. Nó chạy trên một web container (như Tomcat) và xử lý request của client (trình duyệt/Postman) bằng giao thức HTTP. Servlet chủ yếu được dùng để xử lý request, xử lý form, quản lý session và business logic phía server trong các ứng dụng web Java.

### Các đặc điểm chính của Servlet

- **Xử lý request phía server:** xử lý các HTTP request như GET, POST, PUT, DELETE.
- **Độc lập nền tảng:** chạy trên mọi hệ điều hành có servlet container được hỗ trợ.
- **Nhanh và có khả năng mở rộng:** mặc định đa luồng (multithreaded), tốt hơn CGI.
- **Quản lý session:** hỗ trợ cookie, URL rewriting và `HttpSession`.
- **Hỗ trợ MVC:** làm việc rất tốt với JSP và các framework như Spring MVC.

### Kiến thức cơ bản về Servlet

Bao gồm nền tảng của Servlet: giới thiệu, kiến trúc, vòng đời và cơ bản về servlet container.

- [Giới thiệu](03-01-introduction-java-servlets.md)
- [Kiến trúc Servlet](https://www.geeksforgeeks.org/java/servlet-architecture/)
- [Servlet Container (Tomcat)](https://www.geeksforgeeks.org/java/servlet-container-in-java/)
- [Luồng request (Client -> Server -> Servlet -> DB)](https://www.geeksforgeeks.org/java/servlet-flow-of-execution/)
- [Vòng đời Servlet](03-04-life-cycle-of-a-servlet.md)
- [ServletConfig và ServletContext](03-07-servletconfig-vs-servletcontext.md)
- [doGet() và doPost()](https://www.geeksforgeeks.org/advance-java/servlet-request-handling-doget-vs-dopost/)
- [Servlet và JSP](../04-jsp/04-08-servlet-vs-jsp.md)
- [Servlet và CGI](https://www.geeksforgeeks.org/java/difference-between-java-servlet-and-cgi/)

### Thiết lập Servlet và chương trình đầu tiên

Giải thích cách tạo và chạy một project servlet bằng Eclipse/IntelliJ, và cấu hình nó bằng `web.xml` hoặc annotation.

- [Tạo project Servlet trong Eclipse](https://www.geeksforgeeks.org/java/creating-servlet-example-in-eclipse/)
- [Cấu hình Apache Tomcat](https://www.geeksforgeeks.org/java/configuration-of-apache-tomcat-server-with-eclipse-ide/)
- [Ví dụ chương trình Servlet đầu tiên](03-02-creating-servlet-using-netbeans-ide.md)
- [Cấu hình web.xml](https://www.geeksforgeeks.org/advance-java/how-to-configure-dispatcher-servlet-in-web-xml-file/)
- [Annotation @WebServlet](https://www.geeksforgeeks.org/java/servlet-with-annotation/)
- [Deploy và chạy trên server](https://www.geeksforgeeks.org/java/how-to-run-servlet-in-tomcat/)

### Xử lý Request và Response trong Servlet

Trình bày cách servlet nhận dữ liệu từ client và gửi response về trình duyệt.

- [HttpServletRequest](https://www.geeksforgeeks.org/java/servlet-request-interface/)
- [HttpServletResponse](https://www.geeksforgeeks.org/java/servlet-response/)
- [GET và POST request](https://www.geeksforgeeks.org/php/difference-between-http-get-and-post-methods/)
- [Đọc dữ liệu form bằng getParameter()](https://www.geeksforgeeks.org/java/servlet-form-data/)
- [Servlet - Client HTTP Request](https://www.geeksforgeeks.org/java/servlet-client-http-request/)
- [Servlet - Response](https://www.geeksforgeeks.org/java/servlet-response/)
- [Servlet - Lấy kết quả](https://www.geeksforgeeks.org/java/servlet-fetching-result/)
- [Redirect và Forward](https://www.geeksforgeeks.org/java/servlet-forward-and-sendredirect-method-with-example/)

### Quản lý Session trong Servlet

Giới thiệu các khái niệm và phương pháp xử lý session dùng trong ứng dụng web thực tế.

- [Giới thiệu](03-06-session-management-in-java.md)
- [Session Tracking](https://www.geeksforgeeks.org/java/servlet-session-tracking/)
- [Session và Cookie trong Servlet](https://www.geeksforgeeks.org/java/servlet-cookies/)
- [URL Rewriting](https://www.geeksforgeeks.org/java/url-rewriting-using-java-servlet/)
- [Hidden Form Field](https://www.geeksforgeeks.org/java/servlet-hidden-form-field/)
- [HttpSession](https://www.geeksforgeeks.org/java/the-httpsession-interface-in-servlet/)
- [Đăng nhập/Đăng xuất dùng Session](../04-jsp/04-10-login-logout-example.md)
- [Khác nhau giữa Cookie và Session](https://www.geeksforgeeks.org/javascript/difference-between-session-and-cookies/)

### Servlet Filter

Giải thích cách filter hoạt động trong ứng dụng thực tế cho việc kiểm tra dữ liệu, ghi log và bảo mật.

- [Servlet Filter](03-09-java-servlet-filter.md)
- [FilterConfig](https://www.geeksforgeeks.org/java/servlet-filterconfig/)
- [Ví dụ Authentication Filter](https://www.geeksforgeeks.org/java/servlet-authentication-filter/)
- [Filter Chaining](https://www.geeksforgeeks.org/java/servlet-filterchain/)

### Listener và xử lý Exception trong Servlet

Trình bày lập trình hướng sự kiện bằng listener và các kỹ thuật xử lý exception đúng cách để xây dựng ứng dụng servlet vững chắc, chịu lỗi tốt.

- [Event và Listener](https://www.geeksforgeeks.org/java/servlet-event-and-listener/)
- [ServletContextListener](https://www.geeksforgeeks.org/java/servlet-context-event-and-context-listener/)
- [HttpSessionListener](https://www.geeksforgeeks.org/java/servlet-httpsessionevent-and-httpsessionlistener/)
- [Xử lý Exception trong Servlet](https://www.geeksforgeeks.org/java/servlet-exception-handling/)

### Các khái niệm nâng cao

Bao gồm tích hợp cơ sở dữ liệu và các tính năng nâng cao dùng trong ứng dụng servlet ở mức production.

- [Kết nối JDBC trong Servlet](https://www.geeksforgeeks.org/java/servlet-with-jdbc/)
- [Thao tác CRUD](https://www.geeksforgeeks.org/java/servlet-crud-operation-with-example/)
- [Upload file bằng Servlet](https://www.geeksforgeeks.org/java/servlet-uploading-file/)
- [Download file bằng Servlet](https://www.geeksforgeeks.org/java/servlet-downloading-file/)
- [Phân trang (Pagination) trong Servlet](https://www.geeksforgeeks.org/java/servlet-pagination-with-example/)

### Câu hỏi phỏng vấn về Servlet

Tổng hợp các câu hỏi phỏng vấn thường gặp về servlet để ôn tập nhanh và chuẩn bị phỏng vấn.

- [Câu hỏi phỏng vấn Servlet](https://www.geeksforgeeks.org/advance-java/servlet-interview-questions/)
