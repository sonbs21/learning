# Spring Boot – Logging

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-logging/

Logging đóng vai trò quan trọng trong các ứng dụng Spring Boot để ghi lại thông tin, hành động và sự kiện bên trong ứng dụng. Nó cũng được dùng để giám sát hiệu năng của ứng dụng, hiểu hành vi của ứng dụng và nhận diện các vấn đề trong ứng dụng. Spring Boot cung cấp khả năng logging linh hoạt bằng cách hỗ trợ nhiều logging framework, đồng thời cung cấp cách quản lý và cấu hình log.

### Tại sao dùng Logging trong Spring Boot?

Một hạ tầng logging tốt là cần thiết cho mọi dự án phần mềm, vì nó không chỉ giúp hiểu chuyện gì đang diễn ra trong ứng dụng mà còn giúp truy vết mọi sự cố hay lỗi bất thường trong dự án. Bài này trình bày nhiều cách bật logging trong một project Spring Boot bằng những cấu hình dễ và đơn giản. Trước tiên hãy thực hiện thiết lập ban đầu để tìm hiểu sâu từng lựa chọn.

## Các thành phần của logging framework

- **Logger:** ghi nhận các thông điệp.
- **Formatter:** định dạng các thông điệp mà logger ghi nhận.
- **Handler:** in thông điệp ra console, lưu vào file, gửi email, v.v.

Java cung cấp nhiều logging framework, một số trong đó là:

1. Logging với cấu hình Logback
2. Logging với cấu hình Log4j2
3. Logging với Lombok
4. `@Slf4j` và `@CommonsLog`

### Thiết lập ban đầu

Để tạo một project Spring Boot đơn giản bằng Spring Initializr, hãy tham khảo [bài này](https://www.geeksforgeeks.org/springboot/how-to-create-a-basic-application-in-java-spring-boot/). Hãy định nghĩa một [Rest Controller](08-09-rest-controller.md) đơn giản in ra các thông điệp log ở nhiều mức khác nhau.

```java
// Rest Controller to print various log level messages
package com.log.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LogController {

    // creating a logger
    Logger logger
        = LoggerFactory.getLogger(LogController.class);

    @RequestMapping("/log") public String log()
    {
        // Logging various log level messages
        logger.trace("Log level: TRACE");
        logger.info("Log level: INFO");
        logger.debug("Log level: DEBUG");
        logger.error("Log level: ERROR");
        logger.warn("Log level: WARN");

        return "Hey! You can check the output in the logs";
    }
}
```

Giờ ta chỉ cần chạy ứng dụng và truy cập http://localhost:8080/log để xem các thông điệp log.

## Các mức log

| Mức | Cách dùng |
| --- | --- |
| Error | Dùng cho lỗi không thể khôi phục. |
| Warning | Dùng cho lỗi có thể khôi phục. |
| Info | Dùng cho mục đích kiểm toán (audit). |
| Debug | Dùng để điều tra. |
| Trace | Dùng để điều tra chi tiết. |

## 0. Logging mặc định khi không có cấu hình

Spring Boot cho phép ta xem log trên console ngay cả khi không cung cấp cấu hình cụ thể nào. Đó là vì Spring Boot dùng **Logback** cho logging mặc định. Nhà cung cấp logging nội bộ của Spring Boot là **Apache Commons**, hỗ trợ **Java Util Logging**, **Log4j2** và **Logback**. Do đó Apache Commons phải được import thủ công cho tới Spring Boot 1.x. Tuy nhiên, từ Spring Boot 2.x, nó được tải về theo kiểu bắc cầu (transitive). Cụ thể hơn, các Spring Boot starter như **spring-boot-starter-web** import **spring-boot-starter-logging**, starter này tự động kéo theo Logback. Khi chạy ứng dụng và truy cập trang http://localhost:8080/log, ta thấy kết quả sau trên console:

![Output_screen](https://media.geeksforgeeks.org/wp-content/uploads/20220220014049/DefaultLoggingConsole.jpg)

Định dạng log và màu ANSI được Spring Boot cấu hình sẵn để log dễ đọc hơn. Kết quả log gồm các thành phần sau:

![Log_output](https://media.geeksforgeeks.org/wp-content/uploads/20220227180449/final.png)

1. Ngày ghi log
2. Thời gian với độ chính xác mili giây
3. Mức log, mặc định hiển thị INFO, WARN và ERROR
4. Process ID
5. `---` đóng vai trò dấu phân cách
6. Tên thread đặt trong ngoặc vuông
7. Tên logger, cho biết tên class nguồn
8. Thông điệp log

### Kết quả trên console

Các mức log mà Spring Boot hỗ trợ là **TRACE**, **INFO**, **DEBUG**, **ERROR** và **WARN**. Mặc định ERROR, INFO và WARN được in ra console. Có thể kích hoạt mức debug và trace bằng cách khởi động ứng dụng với cờ **--debug** hoặc **--trace** như sau:

```bash
java -jar target/log-0.0.1-SNAPSHOT.jar --debug
java -jar target/log-0.0.1-SNAPSHOT.jar --trace
```

Ngoài ra, cũng có thể làm vậy bằng cách thêm các thuộc tính sau vào file **application.properties**.

```properties
debug=true
trace=true
```

> *Ghi chú của người dịch: `--debug`/`debug=true` chỉ bật log mức DEBUG cho một số logger lõi (container nhúng, Hibernate, Spring Boot) chứ không bật DEBUG cho code của bạn. Để thấy dòng DEBUG/TRACE từ `LogController`, cần đặt mức cho package, ví dụ `logging.level.com.log=trace`.*

### Kết quả có màu

Nếu terminal của bạn hỗ trợ ANSI, bạn có thể thấy log có màu trên console. Có thể đặt thuộc tính sau trong file **application.properties** để có kết quả có màu:

```properties
spring.output.ansi.enabled=always
```

## Ghi log ra file

Mặc định Spring Boot chỉ ghi log ra console. Để ghi log ra file, cần thêm các thuộc tính sau vào file **application.properties**:

```properties
logging.file.path=logs/
logging.file.name=logs/application.log
```

> *Ghi chú của người dịch: nếu đặt cả hai thì Spring Boot chỉ dùng `logging.file.name` và bỏ qua `logging.file.path`; chỉ cần một trong hai.*

Sau khi thêm các thuộc tính này, nếu ta chạy ứng dụng Spring Boot và truy cập trang http://localhost:8080/log, ta thấy log trên console cũng như trong file log. Một thư mục mới tên **logs** được tạo trong đường dẫn hiện tại, bên trong có file log tên **application.log**. Nội dung file log như sau:

![Content_of_log_file](https://media.geeksforgeeks.org/wp-content/uploads/20220220014330/defaultlogfile1.jpg)

## 1. Logging với cấu hình Logback

Spring Boot cho phép cấu hình **logback** theo cách cụ thể để đáp ứng yêu cầu của dự án. Để làm vậy, ta cần định nghĩa một file cấu hình, trong đó có thể chỉ định mẫu log, màu, các thuộc tính khác nhau cho ghi log ra file và ra console, cùng một chính sách cuộn file (rolling policy) hiệu quả để tránh tạo ra các file log khổng lồ. Mỗi khi Spring Boot tìm thấy file có một trong các tên sau, nó tự động ghi đè cấu hình mặc định.

- logback-spring.groovy
- logback.groovy
- logback-spring.xml
- logback.xml

Giờ hãy tạo một file `logback-spring.xml` đơn giản

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>

    <!-- Setting up log path and log file name -->
    <property name="LOG_PATH" value="./logs" />
    <property name="LOG_FILE_NAME" value="application_logback" />

    <!-- Setting up logging pattern for console logging -->
    <appender name="ConsoleOutput"
        class="ch.qos.logback.core.ConsoleAppender">
        <layout class="ch.qos.logback.classic.PatternLayout">
            <Pattern>
                %white(%d{ISO8601}) %highlight(%-5level) [%yellow(%t)] : %msg%n%throwable
            </Pattern>
        </layout>
    </appender>

    <!-- Setting the filename and logging pattern for log file -->
    <appender name="LogFile"
        class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH}/${LOG_FILE_NAME}.log</file>
        <encoder
            class="ch.qos.logback.classic.encoder.PatternLayoutEncoder">
            <Pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level : %msg%n
            </Pattern>
        </encoder>
      
        <!-- Setting up a rolling policy with rolling done
              daily and when file size is 10MB-->
        <rollingPolicy
            class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH}/archived/${LOG_FILE_NAME}-%d{yyyy-MM-dd}.%i.log
            </fileNamePattern>
            <timeBasedFileNamingAndTriggeringPolicy
                class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                <maxFileSize>10MB</maxFileSize>
            </timeBasedFileNamingAndTriggeringPolicy>
        </rollingPolicy>
    </appender>

    <!-- Logging at INFO level -->
    <root level="info">
        <appender-ref ref="LogFile" />
        <appender-ref ref="ConsoleOutput" />
    </root>
    
    <!-- Logging at TRACE level -->
     <logger name="com.log" level="trace" additivity="false">
        <appender-ref ref="LogFile" />
        <appender-ref ref="ConsoleOutput" />
    </logger>
    
</configuration>
```

> *Ghi chú của người dịch: với các phiên bản Logback mới, nên dùng `SizeAndTimeBasedRollingPolicy` (có `<maxFileSize>` trực tiếp) thay cho cặp `TimeBasedRollingPolicy` + `SizeAndTimeBasedFNATP` đã lỗi thời.*

Khi chạy ứng dụng và truy cập trang http://localhost:8080/log, ta nhận được kết quả console sau:

![Console_output](https://media.geeksforgeeks.org/wp-content/uploads/20220220171353/logbackconsole.jpg)

Kết quả console theo đúng mẫu log và màu đã định nghĩa trong file `logback-spring.xml`. Một file log mới tên `application-logback.log` được tạo trong thư mục `/logs` ở đường dẫn hiện tại, và được lưu trữ (archive) theo rolling policy. Nội dung file log như sau:

![Log_file_output](https://media.geeksforgeeks.org/wp-content/uploads/20220220171801/logback.jpg)

> *Ghi chú của người dịch: theo cấu hình trên, tên file thực tế là `application_logback.log` (gạch dưới), không phải `application-logback.log`.*

## 2. Logging với cấu hình Log4j2

Để dùng log4j2, ta cần loại Logback khỏi starter dependency và thêm dependency cho log4j2 như sau:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-logging</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
</dependency>
```

Tiếp theo, ta cần định nghĩa file cấu hình cho Log4j2. Khi Spring Boot tìm thấy file có một trong các tên sau, nó tự động dùng file đó thay cho cấu hình mặc định.

- log4j2-spring.xml
- log4j2.xml

Giờ hãy tạo một file `log4j2-spring.xml` đơn giản như sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<Configuration>

    <!-- Setting up log path and log file name -->
    <Properties> 
    <property name="LOG_PATH" value="./logs" />
    <property name="LOG_FILE_NAME" value="application-log4j2" />
    </Properties>
    
    <!-- Setting up logging pattern for console logging -->
    <Appenders>
        <Console name="ConsoleOutput" target="SYSTEM_OUT">
            <PatternLayout
                pattern="%style{%d{ISO8601}}{white} %highlight{%-5level} [%style{%t}{bright,yellow}] : %msg%n%throwable"
                disableAnsi="false" />
        </Console>

        <!-- Setting the filename and logging pattern for log file. Also setting 
             up a rolling policy with rolling done daily and when file size is 10MB -->
        <RollingFile name="LogFile"
            fileName="${LOG_PATH}/${LOG_FILE_NAME}.log"
            filePattern="${LOG_PATH}/$${date:yyyy-MM}/application-log4j2-%d{dd-MMMM-yyyy}-%i.log.gz">
            <PatternLayout>
                <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level : %msg%n
                </pattern>
            </PatternLayout>
            <Policies>
                <OnStartupTriggeringPolicy />
                <SizeBasedTriggeringPolicy size="10 MB" />
                <TimeBasedTriggeringPolicy />
            </Policies>
        </RollingFile>
    </Appenders>

    <Loggers>
      
        <!-- Logging at INFO level -->
        <Root level="info">
            <AppenderRef ref="ConsoleOutput" />
            <AppenderRef ref="LogFile" />
        </Root>

        <!-- Logging at TRACE level -->
        <logger name="com.log" level="trace" additivity="false">
            <appender-ref ref="LogFile" />
            <appender-ref ref="ConsoleOutput" />
        </logger>

    </Loggers>

</Configuration>
```

Khi chạy ứng dụng và truy cập trang http://localhost:8080/log, ta nhận được kết quả console sau:

![Console_output](https://media.geeksforgeeks.org/wp-content/uploads/20220220174148/log4j2console.jpg)

Kết quả console theo đúng mẫu log và màu đã định nghĩa trong file `logback-Log4j2.xml`. Một file log mới tên `application-Log4j2.log` được tạo trong thư mục `/logs` ở đường dẫn hiện tại, và được lưu trữ theo rolling policy. Nội dung file log như sau:

![log_file_output](https://media.geeksforgeeks.org/wp-content/uploads/20220220174256/log4j2file.jpg)

> *Ghi chú của người dịch: tên file đúng là `log4j2-spring.xml` (không phải `logback-Log4j2.xml`), và file log được tạo là `application-log4j2.log` (chữ thường).*

## 3. Logging với Lombok

Lombok trong Java là một thư viện công cụ dùng để giảm thiểu **code rườm rà (boilerplate)** như getter, setter, method `toString`, constructor, v.v. Để ghi log, ta phải khai báo một instance của logger. Để làm việc này, ta có thể dùng Lombok để tránh code rườm rà và dùng các annotation khác nhau của Lombok.

Để làm việc với Lombok, ta cần thêm dependency vào cấu hình xml.

```xml
<dependency>
<groupId>org.projectlombok</groupId>
<artifactId>lombok</artifactId>
<scope>provided</scope>
</dependency> 
```

## 4. @Slf4j và @CommonsLog

Để đổi logging framework mà không ảnh hưởng tới code, ta có thể dùng các annotation logging API `@Slf4j` và `@CommonsLog`. Các annotation này thêm instance logger vào class.

> **Lưu ý:** với `@Slf4j`: `org.slf4j.Logger`
> Với `@CommonsLog`: `org.apache.commons.logging.Log`

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Main {
  
  public static void main(String args[]) {
    log.info("Info level");
    log.error("Error level");
  }
}
```

Trong đoạn code trên, ta đã thêm annotation **@Slf4j**. Annotation này sẽ tự động thêm một trường tên **log**.
