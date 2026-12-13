# Hướng dẫn Spring Security (mục lục)

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-security-tutorial/

Spring Security là một framework mạnh mẽ dùng để bảo mật các ứng dụng Java bằng cách cung cấp các tính năng xác thực và phân quyền. Nó giúp bảo vệ ứng dụng web khỏi các mối đe dọa bảo mật phổ biến và tích hợp dễ dàng với [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md) và [Spring MVC](../07-spring-mvc/07-01-spring-mvc-framework.md).

- Cung cấp xác thực và phân quyền an toàn cho người dùng.
- Hỗ trợ đăng nhập bằng form, JWT, OAuth2 và LDAP.
- Bảo vệ ứng dụng trước các tấn công CSRF, các vấn đề CORS và tấn công vào session.

*Ghi chú của người dịch: các link đã dịch trỏ tới file trong thư mục này; các link còn lại vẫn trỏ về bài gốc trên GeeksforGeeks (chưa dịch).*

### Giới thiệu Spring Security

Tìm hiểu các khái niệm cốt lõi, kiến trúc và thiết lập cơ bản của Spring Security, gồm các annotation, xác thực và auto-configuration.

- [Giới thiệu](11-01-introduction-to-spring-security.md)
- [Kiến trúc](11-02-spring-security-architecture.md)
- [Các annotation](11-07-spring-security-annotations.md)
- [Auto-configuration bảo mật của Spring Boot](https://www.geeksforgeeks.org/advance-java/spring-boot-security-auto-configuration/)
- [UserDetailsService và UserDetails](11-09-userdetailsservice-and-userdetails.md)
- [Bảo mật mức phương thức](https://www.geeksforgeeks.org/advance-java/spring-security-at-method-level/)

### Bảo mật ứng dụng web

Hiểu cách bảo vệ ứng dụng web bằng endpoint, filter chain, lưu trữ mật khẩu và truy cập dựa trên role.

- [Bảo mật endpoint bằng antMatchers()](https://www.geeksforgeeks.org/advance-java/spring-security-securing-endpoints-using-antmatchers/)
- [Filter Chain kèm ví dụ](11-08-security-filter-chain.md)
- [Lưu trữ mật khẩu](https://www.geeksforgeeks.org/java/spring-security-password-storage/)
- [Password Encoder](https://www.geeksforgeeks.org/java/spring-security-password-encoder/)
- [Xác thực dựa trên role](11-06-role-based-authentication.md)
- [Bảo mật ứng dụng web của bạn](https://www.geeksforgeeks.org/java/spring-security-secure-your-web-application/)

### Xác thực với Spring Security

Khám phá đăng nhập, đăng ký, đăng xuất, quản lý mật khẩu và các luồng xác thực tùy biến trong Spring Security.

- [Basic Authentication](https://www.geeksforgeeks.org/advance-java/spring-security-basic-authentication/)
- [Xác thực và phân quyền trong Spring Boot](11-04-authentication-and-authorization.md)
- [Quy trình đăng ký và đăng nhập](11-16-registration-and-login-process.md)
- [Quy trình đăng xuất](11-13-logout.md)
- [Đăng nhập tùy biến](11-12-custom-login.md)
- [Form đăng nhập tùy biến với xác thực bằng cơ sở dữ liệu](https://www.geeksforgeeks.org/advance-java/spring-security-custom-form-login-with-database-authentication/)
- [Kích hoạt tài khoản mới qua email](https://www.geeksforgeeks.org/advance-java/spring-security-activate-a-new-account-by-email/)
- [Cập nhật mật khẩu](https://www.geeksforgeeks.org/advance-java/spring-security-updating-your-password/)
- [Chuyển hướng tới các trang khác nhau sau khi đăng nhập](https://www.geeksforgeeks.org/advance-java/redirect-to-different-pages-after-login-with-spring-security/)
- [Biến API đăng ký thành RESTful](https://www.geeksforgeeks.org/advance-java/spring-security-making-registration-api-restful/)
- [Authentication Failure Handler](https://www.geeksforgeeks.org/advance-java/spring-security-custom-authenticationfailurehandler/)

### Phân quyền và kiểm soát truy cập

Học cách quản lý truy cập bằng role, permission, xác thực in-memory và bằng cơ sở dữ liệu, cùng các cơ chế kiểm soát nâng cao.

- [Xác thực dựa trên role](11-06-role-based-authentication.md)
- [Kiểm soát truy cập dựa trên role và permission](https://www.geeksforgeeks.org/java/spring-security-role-based-and-permission-based-access-control/)
- [Xác thực in-memory](https://www.geeksforgeeks.org/java/spring-security-in-memory-authentication/)
- [Xác thực JDBC](https://www.geeksforgeeks.org/java/spring-security-jdbc-authentication/)
- [Xác thực dựa trên form](https://www.geeksforgeeks.org/springboot/spring-security-form-based-authentication/)
- [Chức năng Remember Me](https://www.geeksforgeeks.org/advance-java/spring-security-remember-me/)

### JWT và bảo mật API

Cài đặt xác thực stateless bằng JWT, so sánh OAuth2 với JWT và bảo mật REST API bằng token hoặc API key.

- [Xác thực JWT với Spring Boot](11-14-jwt-authentication.md)
- [Spring Security OAuth2 so với JWT (JSON Web Token)](https://www.geeksforgeeks.org/springboot/spring-security-oauth2-vs-jwtjson-web-tokens/)
- [Bảo mật API Spring Boot bằng API key](https://www.geeksforgeeks.org/advance-java/securing-spring-boot-api-with-api-key-and-secret/)

### CSRF và CORS trong Spring Security

Phần này hướng dẫn cách thiết lập cả bảo vệ CSRF lẫn cấu hình CORS trong Spring Security, giữ cho ứng dụng của bạn an toàn.

- [Bảo vệ CSRF](11-10-csrf-protection.md)
- [Cách bật và tắt CSRF](https://www.geeksforgeeks.org/advance-java/spring-security-how-to-enable-and-disable-csrf/)
- [CORS](11-11-cors.md)
- [Cấu hình CORS](https://www.geeksforgeeks.org/advance-java/spring-security-cors-configuration/)

### Các chủ đề nâng cao của Spring Security

Tăng cường bảo mật với xác thực hai lớp, chống brute-force, kiểm thử bằng JUnit và các tính năng tùy biến đăng nhập nâng cao.

- [Xác thực hai lớp](https://www.geeksforgeeks.org/advance-java/spring-security-two-factor-authentication/)
- [Ngăn chặn các lần thử xác thực brute-force](https://www.geeksforgeeks.org/advance-java/prevent-brute-force-authentication-attempts-with-spring-security/)
- [Kiểm thử xác thực Spring Security bằng JUnit](https://www.geeksforgeeks.org/java/testing-spring-security-auth-with-junit/)
- [Thêm trường đăng nhập với Spring Security](https://www.geeksforgeeks.org/advance-java/extra-login-fields-with-spring-security/)
- [Gửi lại email xác minh](https://www.geeksforgeeks.org/advance-java/spring-security-resend-verification-email/)
- [Tắt bảo mật cho một profile trong Spring Boot](https://www.geeksforgeeks.org/advance-java/spring-boot-disable-security-for-profile/)
