# Spring Session

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/spring-session.html>

Spring Boot cung cấp auto-configuration cho [Spring Session](https://spring.io/projects/spring-session) với nhiều loại data store (kho lưu trữ dữ liệu). Với mỗi data store, có một Spring Boot starter riêng.

Khi xây dựng web application dựa trên servlet, các store sau có thể được auto-configure:

- Redis (`spring-boot-starter-session-data-redis`)
- JDBC (`spring-boot-starter-session-jdbc`)

Auto-configuration cho servlet thay thế nhu cầu dùng `@Enable*HttpSession`.

Khi xây dựng reactive web application, store Redis có thể được auto-configure bằng cách thêm dependency `spring-boot-starter-session-data-redis`. Việc này thay thế nhu cầu dùng `@EnableRedisWebSession`.

Mỗi store có các thiết lập bổ sung riêng. Ví dụ, có thể tùy chỉnh tên bảng cho store JDBC, như ví dụ sau:

**Properties**

```properties
spring.session.jdbc.table-name=SESSIONS
```

**YAML**

```yaml
spring:
  session:
    jdbc:
      table-name: "SESSIONS"
```

Để đặt timeout cho session, bạn có thể dùng property `spring.session.timeout`. Nếu property này không được đặt trong một web application dựa trên servlet, auto-configuration sẽ dùng giá trị của `server.servlet.session.timeout`. Để cung cấp timeout bằng code, hãy định nghĩa một bean [`SessionTimeout`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/session/autoconfigure/SessionTimeout.html).

Bạn có thể tự kiểm soát cấu hình của Spring Session bằng `@Enable*HttpSession` (servlet) hoặc `@EnableRedisWebSession` (reactive). Việc này sẽ khiến auto-configuration lùi lại (back off). Một cách khác là phụ thuộc trực tiếp vào module Spring Session tương ứng thay vì dùng một trong các starter Spring Session của Spring Boot. Với cả hai cách, Spring Session khi đó có thể được cấu hình bằng các thuộc tính của annotation thay vì các configuration property đã mô tả ở trên.
