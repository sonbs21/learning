# Tắt ứng dụng an toàn (Graceful Shutdown)

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/graceful-shutdown.html>

Graceful shutdown (tắt an toàn) được bật mặc định với cả ba web server nhúng (Jetty, Reactor Netty và Tomcat), và với cả web application reactive lẫn dựa trên servlet. Nó diễn ra như một phần của việc đóng application context, và được thực hiện ở pha sớm nhất của quá trình dừng các bean [`SmartLifecycle`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/SmartLifecycle.html). Quá trình dừng này dùng một timeout, tạo ra một khoảng thời gian ân hạn (grace period). Trong khoảng đó, các request đang có được phép hoàn tất nhưng không request mới nào được chấp nhận.

Để cấu hình khoảng timeout, hãy cấu hình property `spring.lifecycle.timeout-per-shutdown-phase`, như ví dụ sau:

**Properties**

```properties
spring.lifecycle.timeout-per-shutdown-phase=20s
```

**YAML**

```yaml
spring:
  lifecycle:
    timeout-per-shutdown-phase: "20s"
```

> **IMPORTANT:** Việc tắt ứng dụng trong IDE có thể diễn ra ngay lập tức thay vì tắt an toàn, nếu IDE không gửi đúng tín hiệu `SIGTERM`. Xem tài liệu của IDE để biết thêm chi tiết.

## Từ chối request trong thời gian ân hạn (Rejecting Requests During the Grace Period)

Cách chính xác để không chấp nhận request mới khác nhau tùy theo web server đang dùng. Các implementation có thể ngừng nhận request ở tầng mạng, hoặc có thể trả về response với một HTTP status code hay HTTP header cụ thể. Việc dùng kết nối lâu dài (persistent connection) cũng có thể thay đổi cách ngừng nhận request.

> **TIP:** Để tìm hiểu thêm về cách cụ thể mà web server của bạn dùng, hãy xem tài liệu API của `shutDownGracefully`: [`TomcatWebServer.shutDownGracefully(GracefulShutdownCallback)`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/tomcat/TomcatWebServer.html#shutDownGracefully(org.springframework.boot.web.server.GracefulShutdownCallback)), [`NettyWebServer.shutDownGracefully(GracefulShutdownCallback)`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/reactor/netty/NettyWebServer.html#shutDownGracefully(org.springframework.boot.web.server.GracefulShutdownCallback)) hoặc [`JettyWebServer.shutDownGracefully(GracefulShutdownCallback)`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jetty/JettyWebServer.html#shutDownGracefully(org.springframework.boot.web.server.GracefulShutdownCallback)).

Jetty, Reactor Netty và Tomcat sẽ ngừng nhận request mới ở tầng mạng.

## Tắt graceful shutdown (Disabling Graceful Shutdown)

Để tắt graceful shutdown, hãy cấu hình property `server.shutdown`, như ví dụ sau:

**Properties**

```properties
server.shutdown=immediate
```

**YAML**

```yaml
server:
  shutdown: "immediate"
```
