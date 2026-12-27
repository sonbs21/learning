# Ghi log (Logging)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/logging.html>

Spring Boot dùng [Commons Logging](https://commons.apache.org/logging) cho toàn bộ việc ghi log nội bộ, nhưng để ngỏ việc chọn implementation log bên dưới. Có sẵn cấu hình mặc định cho [Java Util Logging](https://docs.oracle.com/en/java/javase/17/docs/api/java.logging/java/util/logging/package-summary.html), [Log4j2](https://logging.apache.org/log4j/2.x/) và [Logback](https://logback.qos.ch/). Trong mỗi trường hợp, các logger được cấu hình sẵn để xuất ra console, và cũng có thể tùy chọn xuất ra file.

Mặc định, nếu bạn dùng các starter, Logback sẽ được dùng để ghi log. Spring Boot cũng kèm theo các routing phù hợp cho Logback để đảm bảo những thư viện phụ thuộc dùng Java Util Logging, Commons Logging, Log4J hoặc SLF4J đều hoạt động đúng.

> **TIP:** Có rất nhiều logging framework cho Java. Đừng lo nếu danh sách trên có vẻ rối. Nói chung, bạn không cần thay đổi các dependency về logging, và các giá trị mặc định của Spring Boot hoạt động rất tốt.

> **TIP:** Khi bạn deploy ứng dụng lên một servlet container hoặc application server, log được ghi bằng Java Util Logging API sẽ không được chuyển vào log của ứng dụng. Điều này giúp log do container hoặc các ứng dụng khác được deploy trên đó ghi ra không xuất hiện trong log của ứng dụng bạn.

## Định dạng log (Log Format)

Output log mặc định của Spring Boot trông giống ví dụ sau:

```
2026-11-17T03:48:15.430Z  INFO 12526 --- [myapp] [           main] o.s.b.d.f.logexample.MyApplication       : Starting MyApplication using Java 25.0.5.0.3 with PID 12526 (/opt/apps/myapp.jar started by myuser in /opt/apps/)
2026-11-17T03:48:15.441Z  INFO 12526 --- [myapp] [           main] o.s.b.d.f.logexample.MyApplication       : No active profile set, falling back to 1 default profile: "default"
2026-11-17T03:48:17.827Z  INFO 12526 --- [myapp] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-11-17T03:48:17.859Z  INFO 12526 --- [myapp] [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-11-17T03:48:17.861Z  INFO 12526 --- [myapp] [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/11.0.27]
2026-11-17T03:48:17.946Z  INFO 12526 --- [myapp] [           main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 2341 ms
2026-11-17T03:48:18.760Z  INFO 12526 --- [myapp] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-11-17T03:48:18.777Z  INFO 12526 --- [myapp] [           main] o.s.b.d.f.logexample.MyApplication       : Started MyApplication in 4.531 seconds (process running for 5.324)
2026-11-17T03:48:18.794Z  INFO 12526 --- [myapp] [ionShutdownHook] o.s.boot.tomcat.GracefulShutdown         : Commencing graceful shutdown. Waiting for active requests to complete
2026-11-17T03:48:18.840Z  INFO 12526 --- [myapp] [tomcat-shutdown] o.s.boot.tomcat.GracefulShutdown         : Graceful shutdown complete
```

Các thành phần sau được xuất ra:

- Ngày và giờ: chính xác đến mili giây và dễ sắp xếp.
- Log Level: `ERROR`, `WARN`, `INFO`, `DEBUG` hoặc `TRACE`.
- Process ID.
- Dấu phân cách `---` để đánh dấu chỗ bắt đầu của log message thực sự.
- Tên ứng dụng: đặt trong ngoặc vuông (mặc định chỉ được log nếu `spring.application.name` được đặt).
- Nhóm ứng dụng (application group): đặt trong ngoặc vuông (mặc định chỉ được log nếu `spring.application.group` được đặt).
- Tên thread: đặt trong ngoặc vuông (có thể bị cắt ngắn khi xuất ra console).
- Correlation ID: nếu tracing được bật (không hiển thị trong ví dụ trên).
- Tên logger: thường là tên class nguồn (thường được viết tắt).
- Log message.

> **NOTE:** Logback không có level `FATAL`. Nó được ánh xạ thành `ERROR`.

> **TIP:** Nếu bạn có property `spring.application.name` nhưng không muốn nó được log, bạn có thể đặt `logging.include-application-name` thành `false`.

> **TIP:** Nếu bạn có property `spring.application.group` nhưng không muốn nó được log, bạn có thể đặt `logging.include-application-group` thành `false`.

> **TIP:** Để biết thêm chi tiết về correlation ID, vui lòng [xem tài liệu này](https://docs.spring.io/spring-boot/reference/actuator/tracing.html#actuator.micrometer-tracing.logging).

## Xuất ra console (Console Output)

Cấu hình log mặc định in message ra console ngay khi chúng được ghi. Mặc định, các message mức `ERROR`, `WARN` và `INFO` được log. Bạn cũng có thể bật chế độ "debug" bằng cách khởi động ứng dụng với cờ `--debug`.

```shell
$ java -jar myapp.jar --debug
```

> **NOTE:** Bạn cũng có thể chỉ định `debug=true` trong `application.properties`.

Khi bật chế độ debug, một số core logger được chọn (container nhúng, Hibernate và Spring Boot) sẽ được cấu hình để xuất nhiều thông tin hơn. Bật chế độ debug *không* cấu hình ứng dụng của bạn ghi mọi message ở mức `DEBUG`.

Ngoài ra, bạn có thể bật chế độ "trace" bằng cách khởi động ứng dụng với cờ `--trace` (hoặc `trace=true` trong `application.properties`). Làm vậy sẽ bật trace logging cho một số core logger được chọn (container nhúng, việc sinh schema của Hibernate, và toàn bộ hệ sinh thái Spring).

Nếu bạn muốn tắt log ra console, bạn có thể đặt property `logging.console.enabled` thành `false`.

### Output có màu (Color-coded Output)

Nếu terminal của bạn hỗ trợ ANSI, output có màu sẽ được dùng để dễ đọc hơn. Bạn có thể đặt `spring.output.ansi.enabled` thành một [giá trị được hỗ trợ](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ansi/AnsiOutput.Enabled.html) để ghi đè việc tự động phát hiện.

Việc tô màu được cấu hình bằng conversion word `%clr`. Ở dạng đơn giản nhất, converter tô màu output theo log level, như ví dụ sau:

```
%clr(%5p)
```

Bảng sau mô tả cách ánh xạ log level sang màu:

| Level | Màu |
|---|---|
| `FATAL` | Đỏ |
| `ERROR` | Đỏ |
| `WARN` | Vàng |
| `INFO` | Xanh lá |
| `DEBUG` | Xanh lá |
| `TRACE` | Xanh lá |

Ngoài ra, bạn có thể chỉ định màu và kiểu chữ cần dùng bằng cách truyền chúng làm option cho conversion. Ví dụ, để làm chữ màu vàng và in đậm, dùng thiết lập sau:

```
%clr(%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX}){yellow,bold}
```

Các màu chữ sau được hỗ trợ:

- `black`
- `blue`
- `bright_black`
- `bright_blue`
- `bright_cyan`
- `bright_green`
- `bright_magenta`
- `bright_red`
- `bright_white`
- `bright_yellow`
- `cyan`
- `green`
- `magenta`
- `red`
- `white`
- `yellow`

Các màu nền sau được hỗ trợ:

- `bg_black`
- `bg_blue`
- `bg_bright_black`
- `bg_bright_blue`
- `bg_bright_cyan`
- `bg_bright_green`
- `bg_bright_magenta`
- `bg_bright_red`
- `bg_bright_white`
- `bg_bright_yellow`
- `bg_cyan`
- `bg_green`
- `bg_magenta`
- `bg_red`
- `bg_white`
- `bg_yellow`

Các kiểu chữ sau được hỗ trợ:

- `bold`
- `faint`
- `italic`
- `normal`
- `reverse`
- `underline`

## Xuất ra file (File Output)

Mặc định, Spring Boot chỉ log ra console và không ghi file log. Nếu bạn muốn ghi file log bên cạnh output ra console, bạn cần đặt property `logging.file.name` hoặc `logging.file.path` (ví dụ trong `application.properties`). Nếu cả hai property đều được đặt, `logging.file.path` bị bỏ qua và chỉ `logging.file.name` được dùng.

Bảng sau cho thấy cách các property `logging.*` có thể được dùng cùng nhau:

**Bảng 1. Các logging property**

| `logging.file.name` | `logging.file.path` | Mô tả |
|---|---|---|
| *(không có)* | *(không có)* | Chỉ log ra console. |
| File cụ thể (ví dụ `my.log`) | *(không có)* | Ghi vào vị trí được chỉ định bởi `logging.file.name`. Vị trí có thể là tuyệt đối hoặc tương đối so với thư mục hiện tại. |
| *(không có)* | Thư mục cụ thể (ví dụ `/var/log`) | Ghi `spring.log` vào thư mục được chỉ định bởi `logging.file.path`. Thư mục có thể là tuyệt đối hoặc tương đối so với thư mục hiện tại. |
| File cụ thể | Thư mục cụ thể | Ghi vào vị trí được chỉ định bởi `logging.file.name` và bỏ qua `logging.file.path`. Vị trí có thể là tuyệt đối hoặc tương đối so với thư mục hiện tại. |

File log được xoay vòng (rotate) khi đạt 10 MB và, giống như output ra console, các message mức `ERROR`, `WARN` và `INFO` được log mặc định. Lưu ý rằng Log4J2 yêu cầu phải đặt `logging.file.path` với cấu hình như vậy.

> **TIP:** Các logging property độc lập với hạ tầng log thực tế. Vì vậy, các key cấu hình riêng (chẳng hạn `logback.configurationFile` của Logback) không do Spring Boot quản lý.

## Xoay vòng file (File Rotation)

Nếu bạn dùng Logback hoặc Log4j2, có thể tinh chỉnh thiết lập xoay vòng log bằng file `application.properties` hoặc `application.yaml`. Với mọi hệ thống log khác, bạn sẽ cần tự cấu hình trực tiếp thiết lập xoay vòng.

Các property rotation policy sau được hỗ trợ cho Logback:

| Tên | Mô tả |
|---|---|
| `logging.logback.rollingpolicy.file-name-pattern` | Pattern tên file dùng để tạo các file log lưu trữ (archive). |
| `logging.logback.rollingpolicy.clean-history-on-start` | Có dọn dẹp các file log lưu trữ khi ứng dụng khởi động hay không. |
| `logging.logback.rollingpolicy.max-file-size` | Kích thước tối đa của file log trước khi nó được lưu trữ. |
| `logging.logback.rollingpolicy.total-size-cap` | Tổng dung lượng tối đa mà các file log lưu trữ được chiếm trước khi bị xóa. |
| `logging.logback.rollingpolicy.max-history` | Số lượng file log lưu trữ tối đa được giữ lại (mặc định là 7). |

Nếu bạn dùng Log4j2, có các property rotation policy sau:

| Tên | Mô tả |
|---|---|
| `logging.log4j2.rollingpolicy.file-name-pattern` | Pattern tên file dùng để tạo các file log lưu trữ. |
| `logging.log4j2.rollingpolicy.max-file-size` | Kích thước tối đa của file log trước khi nó được lưu trữ (mặc định 10MB). |
| `logging.log4j2.rollingpolicy.max-history` | Số lượng file log lưu trữ tối đa được giữ lại (mặc định là 7). |
| `logging.log4j2.rollingpolicy.strategy` | Chiến lược rolling policy (mặc định là 'size'). |
| `logging.log4j2.rollingpolicy.cron` | Biểu thức cron dùng khi strategy là 'cron' (mặc định là mỗi ngày lúc nửa đêm). |
| `logging.log4j2.rollingpolicy.time-interval` | Khoảng thời gian kích hoạt khi strategy là 'time' hoặc 'size-and-time' (mặc định là 1). |
| `logging.log4j2.rollingpolicy.time-modulate` | Có căn thời điểm rollover tiếp theo vào đầu khoảng thời gian hay không, khi strategy dựa trên thời gian (mặc định `false`). |

## Log level (Log Levels)

Tất cả các hệ thống log được hỗ trợ đều có thể đặt level cho logger trong Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) (ví dụ trong `application.properties`) bằng cách dùng `logging.level.<logger-name>=<level>`, trong đó `level` là một trong các giá trị TRACE, DEBUG, INFO, WARN, ERROR, FATAL hoặc OFF. Logger `root` có thể được cấu hình bằng `logging.level.root`.

Ví dụ sau cho thấy một số thiết lập log có thể có trong `application.properties`:

**Properties**

```properties
logging.level.root=warn
logging.level.org.springframework.web=debug
logging.level.org.hibernate=error
```

**YAML**

```yaml
logging:
  level:
    root: "warn"
    org.springframework.web: "debug"
    org.hibernate: "error"
```

Cũng có thể đặt log level bằng biến môi trường. Ví dụ, `LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_WEB=DEBUG` sẽ đặt `org.springframework.web` thành `DEBUG`.

> **NOTE:** Cách trên chỉ hoạt động cho việc log ở cấp package. Vì relaxed binding [luôn chuyển biến môi trường thành chữ thường](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.relaxed-binding.maps-from-environment-variables), không thể cấu hình log cho một class riêng lẻ theo cách này. Nếu bạn cần cấu hình log cho một class, bạn có thể dùng [biến `SPRING_APPLICATION_JSON`](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.application-json).

## Nhóm log (Log Groups)

Việc nhóm các logger liên quan lại với nhau để cấu hình chúng cùng lúc thường rất hữu ích. Ví dụ, bạn có thể thường xuyên thay đổi log level cho *tất cả* logger liên quan đến Tomcat, nhưng lại khó nhớ các package cấp cao nhất.

Để giải quyết việc này, Spring Boot cho phép bạn định nghĩa các logging group trong Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Ví dụ, đây là cách bạn có thể định nghĩa một group "tomcat" bằng cách thêm nó vào `application.properties`:

**Properties**

```properties
logging.group.tomcat=org.apache.catalina,org.apache.coyote,org.apache.tomcat
```

**YAML**

```yaml
logging:
  group:
    tomcat: "org.apache.catalina,org.apache.coyote,org.apache.tomcat"
```

Sau khi định nghĩa, bạn có thể thay đổi level cho mọi logger trong group chỉ bằng một dòng:

**Properties**

```properties
logging.level.tomcat=trace
```

**YAML**

```yaml
logging:
  level:
    tomcat: "trace"
```

Spring Boot có sẵn các logging group được định nghĩa trước sau, có thể dùng ngay:

| Tên | Logger |
|---|---|
| web | `org.springframework.core.codec`, `org.springframework.http`, `org.springframework.web`, `org.springframework.boot.actuate.endpoint.web`, `org.springframework.boot.web.servlet.ServletContextInitializerBeans` |
| sql | `org.springframework.jdbc.core`, `org.hibernate.SQL`, [`LoggerListener`](https://www.jooq.org/javadoc/3.21.9/org/jooq/tools/LoggerListener.html) |

## Sử dụng log shutdown hook (Using a Log Shutdown Hook)

Để giải phóng tài nguyên log khi ứng dụng kết thúc, Spring Boot cung cấp một shutdown hook sẽ kích hoạt việc dọn dẹp hệ thống log khi JVM thoát. Shutdown hook này được đăng ký tự động, trừ khi ứng dụng được deploy dưới dạng file war. Nếu ứng dụng có hệ phân cấp context phức tạp, shutdown hook có thể không đáp ứng được nhu cầu của bạn. Nếu vậy, hãy tắt shutdown hook và tìm hiểu các tùy chọn do chính hệ thống log bên dưới cung cấp. Ví dụ, Logback có [context selector](https://logback.qos.ch/manual/loggingSeparation.html) cho phép mỗi Logger được tạo trong context riêng của nó. Bạn có thể dùng property `logging.register-shutdown-hook` để tắt shutdown hook. Đặt nó thành `false` sẽ tắt việc đăng ký. Bạn có thể đặt property này trong file `application.properties` hoặc `application.yaml`:

**Properties**

```properties
logging.register-shutdown-hook=false
```

**YAML**

```yaml
logging:
  register-shutdown-hook: false
```

## Cấu hình log tùy chỉnh (Custom Log Configuration)

Các hệ thống log khác nhau có thể được kích hoạt bằng cách thêm thư viện tương ứng vào classpath, và có thể tùy chỉnh thêm bằng cách cung cấp một file cấu hình phù hợp ở thư mục gốc của classpath hoặc ở vị trí được chỉ định bởi Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) property sau: `logging.config`.

Bạn có thể buộc Spring Boot dùng một hệ thống log cụ thể bằng system property `org.springframework.boot.logging.LoggingSystem`. Giá trị phải là tên class đầy đủ (fully qualified) của một implementation [`LoggingSystem`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/LoggingSystem.html). Bạn cũng có thể tắt hoàn toàn cấu hình log của Spring Boot bằng giá trị `none`.

> **NOTE:** Vì hệ thống log được khởi tạo **trước khi** [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được tạo, không thể điều khiển việc log từ [`@PropertySources`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/PropertySources.html) trong các file Spring [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html). Cách duy nhất để thay đổi hệ thống log hoặc tắt hoàn toàn nó là thông qua System properties.

Tùy vào hệ thống log của bạn, các file sau sẽ được load:

| Hệ thống log | Tùy chỉnh |
|---|---|
| Logback | `logback-spring.xml`, `logback-spring.groovy`, `logback.xml` hoặc `logback.groovy` |
| Log4j2 | `log4j2-spring.xml` hoặc `log4j2.xml` |
| JDK (Java Util Logging) | `logging.properties` |

> **NOTE:** Khi có thể, chúng tôi khuyên bạn dùng các biến thể `-spring` cho cấu hình log (ví dụ `logback-spring.xml` thay vì `logback.xml`). Nếu bạn dùng các vị trí cấu hình chuẩn, Spring không thể kiểm soát hoàn toàn việc khởi tạo log.

> **WARNING:** Có các vấn đề đã biết về classloading với Java Util Logging gây lỗi khi chạy từ một 'executable jar'. Chúng tôi khuyên bạn nên tránh dùng nó khi chạy từ 'executable jar' nếu có thể.

Để hỗ trợ việc tùy chỉnh, một số property khác được chuyển từ Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) sang System properties. Điều này cho phép cấu hình của hệ thống log sử dụng các property đó. Ví dụ, đặt `logging.file.name` trong `application.properties`, hoặc `LOGGING_FILE_NAME` dưới dạng biến môi trường, sẽ khiến System property `LOG_FILE` được đặt. Các property được chuyển được mô tả trong bảng sau:

| Spring Environment | System Property | Ghi chú |
|---|---|---|
| `logging.exception-conversion-word` | `LOG_EXCEPTION_CONVERSION_WORD` | Conversion word dùng khi log exception. |
| `logging.file.name` | `LOG_FILE` | Nếu được định nghĩa, nó được dùng trong cấu hình log mặc định. |
| `logging.file.path` | `LOG_PATH` | Nếu được định nghĩa, nó được dùng trong cấu hình log mặc định. |
| `logging.pattern.console` | `CONSOLE_LOG_PATTERN` | Pattern log dùng cho console (stdout). |
| `logging.pattern.dateformat` | `LOG_DATEFORMAT_PATTERN` | Pattern của appender cho định dạng ngày trong log. |
| `logging.charset.console` | `CONSOLE_LOG_CHARSET` | Charset dùng cho log ra console. |
| `logging.threshold.console` | `CONSOLE_LOG_THRESHOLD` | Ngưỡng log level dùng cho log ra console. |
| `logging.pattern.file` | `FILE_LOG_PATTERN` | Pattern log dùng trong file (nếu `LOG_FILE` được bật). |
| `logging.charset.file` | `FILE_LOG_CHARSET` | Charset dùng cho log ra file (nếu `LOG_FILE` được bật). |
| `logging.threshold.file` | `FILE_LOG_THRESHOLD` | Ngưỡng log level dùng cho log ra file. |
| `logging.pattern.level` | `LOG_LEVEL_PATTERN` | Định dạng dùng khi hiển thị log level (mặc định `%5p`). |
| `logging.structured.format.console` | `CONSOLE_LOG_STRUCTURED_FORMAT` | Định dạng structured logging dùng cho log ra console. |
| `logging.structured.format.file` | `FILE_LOG_STRUCTURED_FORMAT` | Định dạng structured logging dùng cho log ra file. |
| `PID` | `PID` | Process ID hiện tại (được phát hiện nếu có thể và khi chưa được định nghĩa sẵn dưới dạng biến môi trường của hệ điều hành). |

Nếu bạn dùng Logback, các property sau cũng được chuyển:

| Spring Environment | System Property | Ghi chú |
|---|---|---|
| `logging.logback.rollingpolicy.file-name-pattern` | `LOGBACK_ROLLINGPOLICY_FILE_NAME_PATTERN` | Pattern cho tên các file log đã được xoay vòng (mặc định `${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz`). |
| `logging.logback.rollingpolicy.clean-history-on-start` | `LOGBACK_ROLLINGPOLICY_CLEAN_HISTORY_ON_START` | Có dọn các file log lưu trữ khi khởi động hay không. |
| `logging.logback.rollingpolicy.max-file-size` | `LOGBACK_ROLLINGPOLICY_MAX_FILE_SIZE` | Kích thước file log tối đa. |
| `logging.logback.rollingpolicy.total-size-cap` | `LOGBACK_ROLLINGPOLICY_TOTAL_SIZE_CAP` | Tổng dung lượng các bản backup log được giữ lại. |
| `logging.logback.rollingpolicy.max-history` | `LOGBACK_ROLLINGPOLICY_MAX_HISTORY` | Số lượng file log lưu trữ tối đa được giữ lại. |

Tất cả các hệ thống log được hỗ trợ đều có thể tham khảo System properties khi parse file cấu hình của chúng. Xem các cấu hình mặc định trong `spring-boot.jar` để có ví dụ:

- [Logback](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/logback/defaults.xml)
- [Log4j 2](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/log4j2/log4j2.xml)
- [Java Util logging](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/java/logging-file.properties)

> **TIP:** Nếu bạn muốn dùng placeholder trong một logging property, bạn nên dùng [cú pháp của Spring Boot](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.property-placeholders) chứ không phải cú pháp của framework bên dưới. Đáng chú ý, nếu bạn dùng Logback, bạn nên dùng `:` làm dấu phân cách giữa tên property và giá trị mặc định của nó, chứ không dùng `:-`.

> **TIP:** Bạn có thể thêm MDC và các nội dung tùy ý khác vào dòng log bằng cách chỉ ghi đè `LOG_LEVEL_PATTERN` (hoặc `logging.pattern.level` với Logback). Ví dụ, nếu bạn dùng `logging.pattern.level=user:%X{user} %5p`, thì định dạng log mặc định sẽ chứa một mục MDC cho "user", nếu có, như ví dụ sau.
>
> ```
> 2019-08-30 12:30:04.031 user:someone INFO 22174 --- [  nio-8080-exec-0] demo.Controller
> Handling authenticated request
> ```

## Structured logging (Structured Logging)

Structured logging là một kỹ thuật trong đó output log được ghi theo một định dạng được định nghĩa rõ ràng, thường là định dạng máy đọc được. Spring Boot hỗ trợ structured logging và có sẵn hỗ trợ cho các định dạng JSON sau:

- [Elastic Common Schema (ECS)](#elastic-common-schema)
- [Graylog Extended Log Format (GELF)](#graylog-extended-log-format-gelf)
- [Logstash](#định-dạng-logstash-json-logstash-json-format)

Để bật structured logging, hãy đặt property `logging.structured.format.console` (cho output ra console) hoặc `logging.structured.format.file` (cho output ra file) thành id của định dạng bạn muốn dùng.

Nếu bạn đang dùng [Cấu hình log tùy chỉnh](#cấu-hình-log-tùy-chỉnh-custom-log-configuration), hãy cập nhật cấu hình của bạn để tôn trọng các system property `CONSOLE_LOG_STRUCTURED_FORMAT` và `FILE_LOG_STRUCTURED_FORMAT`. Lấy `CONSOLE_LOG_STRUCTURED_FORMAT` làm ví dụ:

**Logback**

```xml
<!-- replace your encoder with StructuredLogEncoder -->
<encoder class="org.springframework.boot.logging.logback.StructuredLogEncoder">
	<format>${CONSOLE_LOG_STRUCTURED_FORMAT}</format>
	<charset>${CONSOLE_LOG_CHARSET}</charset>
</encoder>
```

Bạn cũng có thể tham khảo các cấu hình mặc định có sẵn trong Spring Boot:

- [Logback Structured Console Appender](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/logback/structured-console-appender.xml)
- [Logback Structured File Appender](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/logback/structured-file-appender.xml)

**Log4j2**

```xml
<!-- replace your PatternLayout with StructuredLogLayout -->
<StructuredLogLayout format="${sys:CONSOLE_LOG_STRUCTURED_FORMAT}" charset="${sys:CONSOLE_LOG_CHARSET}"/>
```

Bạn cũng có thể tham khảo các cấu hình mặc định có sẵn trong Spring Boot:

- [Log4j2 Console Appender](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/log4j2/log4j2.xml)
- [Log4j2 Console and File Appender](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot/src/main/resources/org/springframework/boot/logging/log4j2/log4j2-file.xml)

*(Ghi chú người dịch: `<!-- replace your encoder with StructuredLogEncoder -->` = "thay encoder của bạn bằng StructuredLogEncoder"; `<!-- replace your PatternLayout with StructuredLogLayout -->` = "thay PatternLayout của bạn bằng StructuredLogLayout".)*

### Elastic Common Schema

[Elastic Common Schema](https://www.elastic.co/guide/en/ecs/8.11/ecs-reference.html) là một định dạng log dựa trên JSON.

Để bật định dạng log Elastic Common Schema, hãy đặt property `format` tương ứng thành `ecs`:

**Properties**

```properties
logging.structured.format.console=ecs
logging.structured.format.file=ecs
```

**YAML**

```yaml
logging:
  structured:
    format:
      console: ecs
      file: ecs
```

Một dòng log trông như sau:

```json
{"@timestamp":"2024-01-01T10:15:00.067462556Z","log":{"level":"INFO","logger":"org.example.Application"},"process":{"pid":39599,"thread":{"name":"main"}},"service":{"name":"simple"},"message":"No active profile set, falling back to 1 default profile: \"default\"","ecs":{"version":"8.11"}}
```

Định dạng này cũng thêm mọi cặp key-value có trong MDC vào object JSON. Bạn cũng có thể dùng [SLF4J fluent logging API](https://www.slf4j.org/manual.html#fluent) để thêm các cặp key-value vào object JSON được log, bằng method [addKeyValue](https://www.slf4j.org/apidocs/org/slf4j/spi/LoggingEventBuilder.html#addKeyValue(java.lang.String,java.lang.Object)).

Các giá trị `service` có thể được tùy chỉnh bằng các property `logging.structured.ecs.service`:

**Properties**

```properties
logging.structured.ecs.service.name=MyService
logging.structured.ecs.service.version=1
logging.structured.ecs.service.environment=Production
logging.structured.ecs.service.node-name=Primary
```

**YAML**

```yaml
logging:
  structured:
    ecs:
      service:
        name: MyService
        version: 1.0
        environment: Production
        node-name: Primary
```

> **NOTE:** `logging.structured.ecs.service.name` sẽ mặc định là `spring.application.name` nếu không được chỉ định.

> **NOTE:** `logging.structured.ecs.service.version` sẽ mặc định là `spring.application.version` nếu không được chỉ định.

### Graylog Extended Log Format (GELF)

[Graylog Extended Log Format](https://go2docs.graylog.org/current/getting_in_log_data/gelf.html) là một định dạng log dựa trên JSON dành cho nền tảng phân tích log Graylog.

Để bật Graylog Extended Log Format, hãy đặt property `format` tương ứng thành `gelf`:

**Properties**

```properties
logging.structured.format.console=gelf
logging.structured.format.file=gelf
```

**YAML**

```yaml
logging:
  structured:
    format:
      console: gelf
      file: gelf
```

Một dòng log trông như sau:

```json
{"version":"1.1","short_message":"No active profile set, falling back to 1 default profile: \"default\"","timestamp":1725958035.857,"level":6,"_level_name":"INFO","_process_pid":47649,"_process_thread_name":"main","_log_logger":"org.example.Application"}
```

Định dạng này cũng thêm mọi cặp key-value có trong MDC vào object JSON. Bạn cũng có thể dùng [SLF4J fluent logging API](https://www.slf4j.org/manual.html#fluent) để thêm các cặp key-value vào object JSON được log, bằng method [addKeyValue](https://www.slf4j.org/apidocs/org/slf4j/spi/LoggingEventBuilder.html#addKeyValue(java.lang.String,java.lang.Object)).

Một số field có thể được tùy chỉnh bằng các property `logging.structured.gelf`:

**Properties**

```properties
logging.structured.gelf.host=MyService
logging.structured.gelf.service.version=1
```

**YAML**

```yaml
logging:
  structured:
    gelf:
      host: MyService
      service:
        version: 1.0
```

> **NOTE:** `logging.structured.gelf.host` sẽ mặc định là `spring.application.name` nếu không được chỉ định.

> **NOTE:** `logging.structured.gelf.service.version` sẽ mặc định là `spring.application.version` nếu không được chỉ định.

### Định dạng Logstash JSON (Logstash JSON format)

[Định dạng Logstash JSON](https://github.com/logfellow/logstash-logback-encoder?tab=readme-ov-file#standard-fields) là một định dạng log dựa trên JSON.

Để bật định dạng log Logstash JSON, hãy đặt property `format` tương ứng thành `logstash`:

**Properties**

```properties
logging.structured.format.console=logstash
logging.structured.format.file=logstash
```

**YAML**

```yaml
logging:
  structured:
    format:
      console: logstash
      file: logstash
```

Một dòng log trông như sau:

```json
{"@timestamp":"2024-01-01T10:15:00.111037681+02:00","@version":"1","message":"No active profile set, falling back to 1 default profile: \"default\"","logger_name":"org.example.Application","thread_name":"main","level":"INFO","level_value":20000}
```

Định dạng này cũng thêm mọi cặp key-value có trong MDC vào object JSON. Bạn cũng có thể dùng [SLF4J fluent logging API](https://www.slf4j.org/manual.html#fluent) để thêm các cặp key-value vào object JSON được log, bằng method [addKeyValue](https://www.slf4j.org/apidocs/org/slf4j/spi/LoggingEventBuilder.html#addKeyValue(java.lang.String,java.lang.Object)).

Nếu bạn thêm [marker](https://www.slf4j.org/api/org/slf4j/Marker.html), chúng sẽ xuất hiện trong một mảng string `tags` trong JSON.

### Tùy chỉnh JSON của structured logging (Customizing Structured Logging JSON)

Spring Boot cố gắng chọn các giá trị mặc định hợp lý cho tên và giá trị JSON được xuất ra trong structured logging. Tuy nhiên, đôi khi bạn có thể muốn điều chỉnh nhỏ JSON cho nhu cầu riêng. Ví dụ, có thể bạn muốn đổi một số tên cho khớp với kỳ vọng của hệ thống thu thập log (log ingestion system). Bạn cũng có thể muốn lọc bỏ một số member vì thấy chúng không hữu ích.

Các property sau cho phép bạn thay đổi cách JSON của structured logging được ghi:

| Property | Mô tả |
|---|---|
| `logging.structured.json.include` & `logging.structured.json.exclude` | Lọc các đường dẫn cụ thể khỏi JSON |
| `logging.structured.json.rename` | Đổi tên một member cụ thể trong JSON |
| `logging.structured.json.add` | Thêm các member bổ sung vào JSON |

Ví dụ, cấu hình sau sẽ loại bỏ `log.level`, đổi tên `process.id` thành `procid` và thêm một field cố định `corpname`:

**Properties**

```properties
logging.structured.json.exclude=log.level
logging.structured.json.rename.process.id=procid
logging.structured.json.add.corpname=mycorp
```

**YAML**

```yaml
logging:
  structured:
    json:
      exclude: log.level
      rename:
        process.id: procid
      add:
        corpname: mycorp
```

> **TIP:** Để tùy chỉnh nâng cao hơn, bạn có thể dùng interface [`StructuredLoggingJsonMembersCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/structured/StructuredLoggingJsonMembersCustomizer.html). Bạn có thể tham chiếu tới một hoặc nhiều implementation bằng property `logging.structured.json.customizer`. Bạn cũng có thể khai báo các implementation bằng cách liệt kê chúng trong file `META-INF/spring.factories`.

### Tùy chỉnh stack trace của structured logging (Customizing Structured Logging Stack Traces)

Stack trace đầy đủ được đưa vào output JSON mỗi khi một message được log kèm exception. Lượng thông tin này có thể tốn kém cho hệ thống thu thập log khi xử lý, nên bạn có thể muốn tinh chỉnh cách in stack trace.

Để làm vậy, bạn có thể dùng một hoặc nhiều property sau:

| Property | Mô tả |
|---|---|
| `logging.structured.json.stacktrace.root` | Dùng `last` để in phần tử gốc (root) cuối cùng (giống Java), hoặc `first` để in phần tử gốc đầu tiên. |
| `logging.structured.json.stacktrace.max-length` | Độ dài tối đa được in ra |
| `logging.structured.json.stacktrace.max-throwable-depth` | Số frame tối đa được in cho mỗi stack trace (bao gồm cả common frame và suppressed frame) |
| `logging.structured.json.stacktrace.include-common-frames` | Có giữ lại hay loại bỏ các common frame |
| `logging.structured.json.stacktrace.include-hashes` | Có đưa vào một giá trị hash của stack trace hay không |

Ví dụ, cấu hình sau sẽ dùng stack trace in phần tử gốc trước, giới hạn độ dài của chúng, và có kèm hash.

**Properties**

```properties
logging.structured.json.stacktrace.root=first
logging.structured.json.stacktrace.max-length=1024
logging.structured.json.stacktrace.include-common-frames=true
logging.structured.json.stacktrace.include-hashes=true
```

**YAML**

```yaml
logging:
  structured:
    json:
      stacktrace:
        root: first
        max-length: 1024
        include-common-frames: true
        include-hashes: true
```

> **TIP:** Nếu bạn cần toàn quyền kiểm soát việc in stack trace, bạn có thể đặt `logging.structured.json.stacktrace.printer` thành tên của một implementation [`StackTracePrinter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/StackTracePrinter.html). Bạn cũng có thể đặt nó thành `logging-system` để buộc dùng output stack trace thông thường của hệ thống log.
>
> Implementation `StackTracePrinter` của bạn cũng có thể có một tham số constructor nhận [`StandardStackTracePrinter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/StandardStackTracePrinter.html), nếu nó muốn tùy chỉnh thêm stack trace printer được tạo từ các property.

### Hỗ trợ các định dạng structured logging khác (Supporting Other Structured Logging Formats)

Phần hỗ trợ structured logging trong Spring Boot có thể mở rộng, cho phép bạn định nghĩa định dạng tùy chỉnh của riêng mình. Để làm vậy, hãy implement interface [`StructuredLogFormatter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/structured/StructuredLogFormatter.html). Tham số kiểu generic phải là [`ILoggingEvent`](https://logback.qos.ch/apidocs/ch.qos.logback.core/ch/qos/logback/classic/spi/ILoggingEvent.html) khi dùng Logback, và [`LogEvent`](https://logging.apache.org/log4j/2.x/javadoc/log4j-core/org/apache/logging/log4j/core/LogEvent.html) khi dùng Log4j2 (nghĩa là implementation của bạn gắn với một hệ thống log cụ thể). Implementation của bạn sau đó được gọi với log event và trả về [`String`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html) cần được log, như trong ví dụ này:

**Java**

```java
import ch.qos.logback.classic.spi.ILoggingEvent;

import org.springframework.boot.logging.structured.StructuredLogFormatter;

class MyCustomFormat implements StructuredLogFormatter<ILoggingEvent> {

	@Override
	public String format(ILoggingEvent event) {
		return "time=" + event.getInstant() + " level=" + event.getLevel() + " message=" + event.getMessage() + "\n";
	}

}
```

**Kotlin**

```kotlin
import ch.qos.logback.classic.spi.ILoggingEvent
import org.springframework.boot.logging.structured.StructuredLogFormatter

class MyCustomFormat : StructuredLogFormatter<ILoggingEvent> {

	override fun format(event: ILoggingEvent): String {
		return "time=${event.instant} level=${event.level} message=${event.message}\n"
	}

}
```

Như bạn thấy trong ví dụ, bạn có thể trả về bất kỳ định dạng nào, không nhất thiết phải là JSON.

Để bật định dạng tùy chỉnh của bạn, hãy đặt property `logging.structured.format.console` hoặc `logging.structured.format.file` thành tên class đầy đủ của implementation.

Implementation của bạn có thể dùng một số tham số constructor, chúng sẽ được inject tự động. Vui lòng xem JavaDoc của [`StructuredLogFormatter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/logging/structured/StructuredLogFormatter.html) để biết thêm chi tiết.

## Phần mở rộng cho Logback (Logback Extensions)

Spring Boot có một số phần mở rộng (extension) cho Logback, giúp ích cho việc cấu hình nâng cao. Bạn có thể dùng các phần mở rộng này trong file cấu hình `logback-spring.xml`.

> **NOTE:** Vì file cấu hình chuẩn `logback.xml` được load quá sớm, bạn không thể dùng các phần mở rộng trong đó. Bạn cần dùng `logback-spring.xml` hoặc định nghĩa property `logging.config`.

> **WARNING:** Không thể dùng các phần mở rộng này cùng với [configuration scanning](https://logback.qos.ch/manual/configuration.html#autoScan) của Logback. Nếu bạn cố làm vậy, việc thay đổi file cấu hình sẽ khiến một lỗi tương tự như một trong các lỗi sau được log:

```
ERROR in ch.qos.logback.core.joran.spi.Interpreter@4:71 - no applicable action for [springProperty], current ElementPath is [[configuration][springProperty]]
ERROR in ch.qos.logback.core.joran.spi.Interpreter@4:71 - no applicable action for [springProfile], current ElementPath is [[configuration][springProfile]]
```

### Cấu hình theo profile (Profile-specific Configuration)

Tag `<springProfile>` cho phép bạn tùy chọn đưa vào hoặc loại bỏ các phần cấu hình dựa trên các Spring profile đang active. Các phần profile được hỗ trợ ở bất kỳ đâu bên trong element `<configuration>`. Dùng thuộc tính `name` để chỉ định profile nào chấp nhận phần cấu hình đó. Tag `<springProfile>` có thể chứa một tên profile (ví dụ `staging`) hoặc một biểu thức profile. Biểu thức profile cho phép diễn đạt logic profile phức tạp hơn, ví dụ `production & (eu-central | eu-west)`. Xem [tài liệu tham khảo của Spring Framework](https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html#beans-definition-profiles-java) để biết thêm chi tiết. Đoạn sau cho thấy ba profile mẫu:

```xml
<springProfile name="staging">
	<!-- configuration to be enabled when the "staging" profile is active -->
</springProfile>

<springProfile name="dev | staging">
	<!-- configuration to be enabled when the "dev" or "staging" profiles are active -->
</springProfile>

<springProfile name="!production">
	<!-- configuration to be enabled when the "production" profile is not active -->
</springProfile>
```

*(Ghi chú người dịch: các comment lần lượt nghĩa là "cấu hình được bật khi profile `staging` active", "... khi profile `dev` hoặc `staging` active", "... khi profile `production` KHÔNG active".)*

### Environment property (Environment Properties)

Tag `<springProperty>` cho phép bạn expose các property từ Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) để dùng bên trong Logback. Điều này hữu ích nếu bạn muốn truy cập các giá trị từ file `application.properties` trong cấu hình Logback. Tag này hoạt động tương tự tag `<property>` chuẩn của Logback. Tuy nhiên, thay vì chỉ định trực tiếp một `value`, bạn chỉ định `source` của property (từ [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html)). Nếu bạn cần lưu property ở một scope khác ngoài `local`, bạn có thể dùng thuộc tính `scope`. Nếu bạn cần một giá trị dự phòng (trong trường hợp property không được đặt trong [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html)), bạn có thể dùng thuộc tính `defaultValue`. Ví dụ sau cho thấy cách expose property để dùng trong Logback:

```xml
<springProperty scope="context" name="fluentHost" source="myapp.fluentd.host"
		defaultValue="localhost"/>
<appender name="FLUENT" class="ch.qos.logback.more.appenders.DataFluentAppender">
	<remoteHost>${fluentHost}</remoteHost>
	...
</appender>
```

> **NOTE:** `source` phải được viết theo kebab case (chẳng hạn `my.property-name`). Tuy nhiên, property vẫn có thể được thêm vào [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) theo các quy tắc relaxed.

## Phần mở rộng cho Log4j2 (Log4j2 Extensions)

Spring Boot có một số phần mở rộng cho Log4j2, giúp ích cho việc cấu hình nâng cao. Bạn có thể dùng các phần mở rộng này trong bất kỳ file cấu hình `log4j2-spring.xml` nào.

> **NOTE:** Vì file cấu hình chuẩn `log4j2.xml` được load quá sớm, bạn không thể dùng các phần mở rộng trong đó. Bạn cần dùng `log4j2-spring.xml` hoặc định nghĩa property `logging.config`.

> **NOTE:** Các phần mở rộng này thay thế [phần hỗ trợ Spring Boot](https://logging.apache.org/log4j/2.x/log4j-spring-boot.html) do Log4J cung cấp. Bạn nên đảm bảo không đưa module `org.apache.logging.log4j:log4j-spring-boot` vào build.

### Cấu hình theo profile (Profile-specific Configuration)

Tag `<SpringProfile>` cho phép bạn tùy chọn đưa vào hoặc loại bỏ các phần cấu hình dựa trên các Spring profile đang active. Các phần profile được hỗ trợ ở bất kỳ đâu bên trong element `<Configuration>`. Dùng thuộc tính `name` để chỉ định profile nào chấp nhận phần cấu hình đó. Tag `<SpringProfile>` có thể chứa một tên profile (ví dụ `staging`) hoặc một biểu thức profile. Biểu thức profile cho phép diễn đạt logic profile phức tạp hơn, ví dụ `production & (eu-central | eu-west)`. Xem [tài liệu tham khảo của Spring Framework](https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html#beans-definition-profiles-java) để biết thêm chi tiết. Đoạn sau cho thấy ba profile mẫu:

```xml
<SpringProfile name="staging">
	<!-- configuration to be enabled when the "staging" profile is active -->
</SpringProfile>

<SpringProfile name="dev | staging">
	<!-- configuration to be enabled when the "dev" or "staging" profiles are active -->
</SpringProfile>

<SpringProfile name="!production">
	<!-- configuration to be enabled when the "production" profile is not active -->
</SpringProfile>
```

### Tra cứu environment property (Environment Properties Lookup)

Nếu bạn muốn tham chiếu tới các property từ Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) bên trong cấu hình Log4j2, bạn có thể dùng các [lookup](https://logging.apache.org/log4j/2.x/manual/lookups.html) có tiền tố `spring:`. Điều này hữu ích nếu bạn muốn truy cập các giá trị từ file `application.properties` trong cấu hình Log4j2.

Ví dụ sau cho thấy cách đặt các property Log4j2 tên `applicationName` và `applicationGroup`, đọc `spring.application.name` và `spring.application.group` từ Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html):

```xml
<Properties>
	<Property name="applicationName">${spring:spring.application.name}</Property>
	<Property name="applicationGroup">${spring:spring.application.group}</Property>
</Properties>
```

> **NOTE:** Key của lookup nên được viết theo kebab case (chẳng hạn `my.property-name`).

### System property của Log4j2 (Log4j2 System Properties)

Log4j2 hỗ trợ một số [System Properties](https://logging.apache.org/log4j/2.x/manual/systemproperties.html) có thể dùng để cấu hình nhiều thứ khác nhau. Ví dụ, system property `log4j2.skipJansi` có thể được dùng để cấu hình việc [`ConsoleAppender`](https://logging.apache.org/log4j/2.x/javadoc/log4j-core/org/apache/logging/log4j/core/appender/ConsoleAppender.html) có thử dùng output stream [Jansi](https://github.com/fusesource/jansi) trên Windows hay không.

Mọi system property được load sau khi Log4j2 khởi tạo đều có thể lấy từ Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Ví dụ, bạn có thể thêm `log4j2.skipJansi=false` vào file `application.properties` để [`ConsoleAppender`](https://logging.apache.org/log4j/2.x/javadoc/log4j-core/org/apache/logging/log4j/core/appender/ConsoleAppender.html) dùng Jansi trên Windows.

> **NOTE:** Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) chỉ được xét khi system property và biến môi trường của hệ điều hành không chứa giá trị đang được load.

> **WARNING:** Các system property được load trong giai đoạn khởi tạo sớm của Log4j2 không thể tham chiếu tới Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Ví dụ, property mà Log4j2 dùng để cho phép chọn implementation Log4j2 mặc định được dùng trước khi Spring Environment sẵn sàng.
