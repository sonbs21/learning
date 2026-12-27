# Hướng dẫn JSP đầy đủ

> Nguồn: https://www.geeksforgeeks.org/advance-java/jsp-complete-tutorial/

[JavaServer Pages (JSP)](04-01-introduction-to-jsp.md) là một công nghệ phía server cho phép lập trình viên nhúng code Java vào HTML để tạo ứng dụng web động. Nó tách phần trình bày khỏi logic nghiệp vụ, giúp code gọn và dễ bảo trì. Được xây dựng trên Servlet API, mỗi trang JSP được web container chuyển thành một servlet, cho phép tích hợp liền mạch với Java.

- Tách phần trình bày và logic nghiệp vụ.
- Các trang JSP được chuyển nội bộ thành servlet.

*Ghi chú của người dịch: đây là trang mục lục; các link trỏ tới bài đã dịch được chuyển sang file cục bộ, các link còn lại vẫn trỏ về GfG.*

#### Các tính năng chính của JSP

- **Công nghệ phía server:** chạy trên server và sinh nội dung HTML động.
- **Tích hợp dễ dàng:** làm việc trơn tru với Servlet, JDBC và các framework như Spring.
- **Đối tượng ngầm định:** cung cấp các đối tượng có sẵn như `request`, `response`, `session`, …
- **Thư viện thẻ (JSTL):** đơn giản hóa logic bằng thẻ thay cho code Java.
- **Hỗ trợ MVC:** thường được dùng làm tầng View trong kiến trúc MVC.

#### Cơ bản về JSP

Giới thiệu các khái niệm nền tảng, kiến trúc và cơ chế hoạt động của JavaServer Pages trong phát triển web.

- [Giới thiệu](04-01-introduction-to-jsp.md)
- [Kiến trúc](https://www.geeksforgeeks.org/java/jsp-architecture/)
- [Vòng đời](04-02-life-cycle-of-jsp.md)
- [Thiết lập JSP (Eclipse + Tomcat)](https://www.geeksforgeeks.org/java/creating-jsp-in-eclipse-ide-with-tomcat-server/)
- [Servlet và JSP](04-08-servlet-vs-jsp.md)
- [JSP và PHP](https://www.geeksforgeeks.org/php/difference-between-jsp-and-php/)

#### Các thành phần của JSP

Các thành phần JSP là các thẻ và thành phần đặc biệt dùng để nhúng code Java và điều khiển hành vi bên trong trang JSP.

- [Thẻ scriptlet](04-04-scripting-elements.md)
- [Thẻ expression](https://www.geeksforgeeks.org/java/jsp-expression-tag/)
- [Thẻ declaration](https://www.geeksforgeeks.org/java/jsp-declaration-tag/)
- [Directive JSP (page, include, taglib)](04-03-directives.md)

#### Thẻ action JSP

[Thẻ action JSP](https://www.geeksforgeeks.org/advance-java/jsp-action-tags/) là các thẻ định nghĩa sẵn dạng XML, thực hiện các việc cụ thể như chèn tài nguyên và quản lý JavaBean.

- [jsp:include](https://www.geeksforgeeks.org/advance-java/jsp-include-action-tag/)
- [jsp:forward](https://www.geeksforgeeks.org/advance-java/jsp-forward-action-tag/)
- [jsp:useBean](https://www.geeksforgeeks.org/advance-java/jsp-usebean-action-tag/)

#### Quản lý session trong JSP

Quản lý session trong JSP là cơ chế dùng để duy trì trạng thái và dữ liệu của người dùng qua nhiều HTTP request.

- [Giới thiệu](../03-java-servlets/03-06-session-management-in-java.md)
- [JSP – Theo dõi session](https://www.geeksforgeeks.org/advance-java/jsp-session-tracking/)
- [JSP – Đối tượng ngầm định session](https://www.geeksforgeeks.org/java/jsp-session-implict-object/)

#### Các đối tượng ngầm định của JSP

[Đối tượng ngầm định JSP](04-06-implicit-objects.md) là các đối tượng có sẵn do JSP container tự động cung cấp để xử lý request, response, session và dữ liệu ứng dụng.

- [JSP – request và response](04-06-implicit-objects.md)
- [JSP – application](https://www.geeksforgeeks.org/java/jsp-application-implicit-objects/)
- [JSP – out](https://www.geeksforgeeks.org/advance-java/jsp-out-implicit-object/)
- [JSP – config](https://www.geeksforgeeks.org/java/jsp-config-implicit-objects/)
- [JSP – pageContext](https://www.geeksforgeeks.org/java/jsp-pagecontext-implicit-objects/)
- [JSP – page](https://www.geeksforgeeks.org/java/what-is-jsp-page/)
- [JSP – exception](https://www.geeksforgeeks.org/advance-java/jsp-exception-implicit-object/)

#### Chủ đề nâng cao

Các chủ đề nâng cao trong JSP gồm các tính năng mở rộng như JSTL, Expression Language, thẻ tùy biến, tích hợp cơ sở dữ liệu và hỗ trợ framework.

- [JSP với Bean](https://www.geeksforgeeks.org/advance-java/jsp-usebean-action-tag/)
- [Spring MVC với view JSP](https://www.geeksforgeeks.org/advance-java/spring-mvc-with-jsp-view/)
- [JSTL (JSP Standard Tag Library)](https://www.geeksforgeeks.org/advance-java/jstl-jsp-standard-tag-library/)
- [Xử lý exception trong JSP](https://www.geeksforgeeks.org/java/exception-handling-in-jsp/)
- [Expression Language (EL) trong JSP](04-05-expression-language.md)
- [Thẻ tùy biến trong JSP](https://www.geeksforgeeks.org/java/custom-tags-in-jsp/)

#### Câu hỏi phỏng vấn

Phần này tổng hợp các câu hỏi phỏng vấn thường gặp về JSP (JavaServer Pages) kèm câu trả lời để giúp bạn chuẩn bị cho phỏng vấn kỹ thuật.

- [Câu hỏi phỏng vấn JSP](https://www.geeksforgeeks.org/advance-java/jsp-java-server-pages-interview-questions/)
