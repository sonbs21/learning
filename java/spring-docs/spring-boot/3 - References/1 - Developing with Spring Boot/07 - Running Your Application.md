# Chạy ứng dụng (Running Your Application)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/running-your-application.html>

Một trong những lợi thế lớn nhất của việc đóng gói ứng dụng thành file jar và dùng HTTP server nhúng (embedded HTTP server) là bạn có thể chạy ứng dụng giống như mọi ứng dụng khác. Điều tương tự cũng áp dụng cho việc debug ứng dụng Spring Boot. Bạn không cần bất kỳ plugin hay extension IDE đặc biệt nào.

> Các cách dưới đây phù hợp nhất để chạy ứng dụng ở máy local trong quá trình phát triển. Để triển khai lên production, xem [Packaging Your Application for Production](https://docs.spring.io/spring-boot/reference/using/packaging-for-production.html) (Đóng gói ứng dụng cho production).

> Phần này chỉ đề cập đến việc đóng gói dạng jar. Nếu bạn chọn đóng gói ứng dụng thành file war, hãy xem tài liệu của server và IDE bạn dùng.

## Chạy từ IDE (Running From an IDE)

Bạn có thể chạy một ứng dụng Spring Boot từ IDE như một ứng dụng Java thông thường. Tuy nhiên, trước tiên bạn cần import project. Các bước import khác nhau tùy theo IDE và build system. Hầu hết IDE đều có thể import trực tiếp project Maven. Ví dụ, người dùng Eclipse có thể chọn `Import…` → `Existing Maven Projects` từ menu `File`.

Nếu không thể import trực tiếp project vào IDE, bạn có thể tạo IDE metadata (siêu dữ liệu cho IDE) bằng một build plugin. Maven có các plugin cho [Eclipse](https://maven.apache.org/plugins/maven-eclipse-plugin/) và [IntelliJ IDEA](https://maven.apache.org/plugins/maven-idea-plugin/). Gradle cung cấp plugin cho [nhiều IDE khác nhau](https://docs.gradle.org/current/userguide/userguide.html).

> Nếu bạn vô tình chạy một ứng dụng web hai lần, bạn sẽ gặp lỗi "Port already in use" (cổng đã được sử dụng). Người dùng Spring Tools có thể dùng nút `Relaunch` thay vì nút `Run` để đảm bảo mọi instance đang chạy đều được đóng lại.

## Chạy dưới dạng ứng dụng đã đóng gói (Running as a Packaged Application)

Nếu bạn dùng Spring Boot Maven plugin hoặc Gradle plugin để tạo một executable jar (jar thực thi được), bạn có thể chạy ứng dụng bằng `java -jar`, như ví dụ sau:

```shell
$ java -jar target/myapplication-0.0.1-SNAPSHOT.jar
```

Cũng có thể chạy ứng dụng đã đóng gói với hỗ trợ remote debugging (debug từ xa) được bật. Làm vậy cho phép bạn gắn (attach) một debugger vào ứng dụng đã đóng gói, như ví dụ sau:

```shell
$ java -agentlib:jdwp=server=y,transport=dt_socket,address=8000,suspend=n \
       -jar target/myapplication-0.0.1-SNAPSHOT.jar
```

## Dùng Maven Plugin (Using the Maven Plugin)

Spring Boot Maven plugin có goal `run`, có thể dùng để biên dịch và chạy ứng dụng nhanh chóng. Ứng dụng chạy ở dạng exploded (dạng "bung" ra thành các file class và resource, không đóng gói jar), giống như khi chạy trong IDE. Ví dụ sau cho thấy một lệnh Maven điển hình để chạy ứng dụng Spring Boot:

```shell
$ mvn spring-boot:run
```

Bạn cũng có thể muốn dùng biến môi trường hệ điều hành `MAVEN_OPTS`, như ví dụ sau:

```shell
$ export MAVEN_OPTS=-Xmx1024m
```

## Dùng Gradle Plugin (Using the Gradle Plugin)

Spring Boot Gradle plugin cũng có task `bootRun`, có thể dùng để chạy ứng dụng ở dạng exploded. Task `bootRun` được thêm vào mỗi khi bạn áp dụng plugin `org.springframework.boot` và plugin `java`, và được minh họa trong ví dụ sau:

```shell
$ gradle bootRun
```

Bạn cũng có thể muốn dùng biến môi trường hệ điều hành `JAVA_OPTS`, như ví dụ sau:

```shell
$ export JAVA_OPTS=-Xmx1024m
```

## Hot Swapping (Thay code nóng)

Vì ứng dụng Spring Boot là các ứng dụng Java thuần túy, JVM hot-swapping sẽ hoạt động ngay mà không cần cấu hình gì thêm. JVM hot swapping có phần hạn chế về loại bytecode mà nó có thể thay thế. Để có giải pháp đầy đủ hơn, có thể dùng [JRebel](https://www.jrebel.com/products/jrebel).

Module `spring-boot-devtools` cũng có hỗ trợ khởi động lại ứng dụng nhanh (quick application restart). Xem mục [Hot Swapping](https://docs.spring.io/spring-boot/how-to/hotswapping.html) trong "How-to Guides" để biết chi tiết.
