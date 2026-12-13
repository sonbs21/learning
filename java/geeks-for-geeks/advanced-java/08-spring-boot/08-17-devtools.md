# Spring Boot – DevTools

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-devtools/

Spring Boot DevTools là một module do Spring Boot cung cấp để cải thiện trải nghiệm của lập trình viên trong quá trình phát triển ứng dụng. Nó giúp tăng năng suất bằng cách giảm thao tác thủ công và rút ngắn chu kỳ phát triển.

- **Tự động khởi động lại (Automatic Restart):** tự động khởi động lại ứng dụng khi phát hiện code thay đổi
- **Live Reload:** tự động làm mới trình duyệt sau khi có thay đổi
- **Property Defaults:** tự động áp dụng các cấu hình hợp lý cho giai đoạn phát triển
- **Global Settings:** cho phép cấu hình dùng chung cho nhiều project
- **Remote Debug Tunneling:** cho phép debug ứng dụng chạy trên môi trường từ xa

![Working of Spring Boot - DevTools](https://media.geeksforgeeks.org/wp-content/uploads/20220219002901/devtools.jpg)
*Cách Spring Boot DevTools hoạt động*

> **Lưu ý:** cần hiểu rằng DevTools không phải là plugin của IDE, và cũng không yêu cầu bạn dùng một IDE cụ thể nào.

## Cấu hình DevTools trong Spring Boot

Cần một vài cấu hình để dùng DevTools trong ứng dụng Spring Boot

### 1. Dependency Spring Boot DevTools

Với công cụ build Maven, dependency là:

```xml
<!--Maven pom.xml-->

<dependency>
   <groupId>org.springframework.boot</groupId>
   <artifactId>spring-boot-devtools</artifactId>
   <scope>runtime</scope>
</dependency>
```

Với công cụ build Gradle, dependency là:

```groovy
dependencies { compile("org.springframework.boot:spring-boot-devtools") } 
```

HOẶC

```groovy
dependencies { developmentOnly("org.springframework.boot:spring-boot-devtools") }
```

> *Ghi chú của người dịch: configuration `compile` đã bị gỡ bỏ từ Gradle 7; hãy dùng cách thứ hai (`developmentOnly`).*

### 2. Thiết lập trong application properties cho Spring Boot DevTools

Có một số cấu hình trong file application properties để dùng Spring Boot DevTools.

**2.1 Bật/tắt DevTools**

Có thể dùng để tùy chỉnh việc phát hiện thay đổi trên classpath nhằm kích hoạt tự động khởi động lại ứng dụng Spring Boot

```properties
spring.devtools.restart.enabled=true
```

**2.2 Loại trừ tài nguyên khỏi DevTools**

Có thể dùng để chỉ định một số tài nguyên được loại trừ, tức thay đổi ở đó không kích hoạt việc khởi động lại ứng dụng Spring Boot.

```properties
spring.devtools.restart.exclude=resources/**,web-inf/**
```

Với đoạn code trên, các tài nguyên `resources` và `web-inf` được loại trừ.

**2.3 Bật/tắt LiveReloader cho DevTools**

Để tùy chỉnh việc dùng LiveReloader, dùng cấu hình này

```properties
spring.devtools.livereload.enabled=true/false
```

### 3. Kiểm tra cấu hình Spring Boot DevTools

Khi thêm dependency DevTools, chữ "devtools" xuất hiện bên cạnh tên project.

Các hình dưới cho thấy project đã có devtools trong cấu trúc thư mục và trong Spring Boot Dashboard.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220218225703/8gfg1.jpg)
*Cấu trúc thư mục cho thấy DevTools đã được bật trong project*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220218225755/8gfg2.jpg)
*Boot Dashboard trong STS*

> **Lưu ý:**
>
> 1. DevTools không phải plugin hay chức năng riêng của IDE nào, nó hoạt động tốt như nhau trong STS (Spring Tool Suite), IntelliJ IDEA và cả NetBeans.
> 2. DevTools được xây dựng chỉ cho mục đích phát triển; nó đủ thông minh để tự tắt khi ứng dụng được deploy trong môi trường production.

## Cách dùng Spring Boot DevTools

DevTools cung cấp cho lập trình viên Spring Boot một số công cụ dùng trong giai đoạn phát triển giúp quá trình phát triển dễ dàng hơn. Một số chức năng quan trọng như sau:

### 1. Tự động khởi động lại ứng dụng

Tự động khởi động lại ứng dụng khi có thay đổi trong code Java hoặc file cấu hình. Dùng hai class loader:

- Một cho dependency (thư viện) -> hiếm khi thay đổi
- Một cho code ứng dụng (ví dụ `src/main/`) -> thay đổi thường xuyên

Khi phát hiện thay đổi, chỉ class loader của ứng dụng được nạp lại, còn JVM và class loader của dependency được giữ nguyên.

Điều này giảm đáng kể thời gian khởi động lại và cải thiện năng suất của lập trình viên.

![Console](https://media.geeksforgeeks.org/wp-content/uploads/20220218231023/8gfg3.jpg)
*Console*

#### Cấu hình thiết lập toàn cục cho Spring Boot DevTools

DevTools cung cấp cách cấu hình các thiết lập toàn cục không gắn với ứng dụng nào.

- File này tên là `.spring-boot-devtools.properties` và nằm ở `$HOME`.
- Nếu không được cấu hình thủ công, DevTools sẽ tự động dùng các giá trị mặc định.

![Console](https://media.geeksforgeeks.org/wp-content/uploads/20220218232424/8gfg5.jpg)
*Console*

> **Lưu ý:** khi ứng dụng tự động khởi động lại, các thay đổi trong dependency sẽ không có hiệu lực, vì class loader tương ứng không được tự động nạp lại. Do đó, sau khi thay đổi dependency, bạn phải tự khởi động lại ứng dụng để các thay đổi có hiệu lực.

### 2. Tự động tắt cache template

Spring Boot hỗ trợ các template engine như Thymeleaf, FreeMarker và Groovy, các engine này mặc định cache template để cải thiện hiệu năng. Tuy nhiên, việc cache khiến khó thấy thay đổi trong lúc phát triển nếu không khởi động lại ứng dụng.

Với Spring Boot DevTools:

- Cache template được tự động tắt trong giai đoạn phát triển
- Thay đổi trong template được phản ánh ngay sau khi làm mới trình duyệt
- Không cần khởi động lại ứng dụng khi cập nhật giao diện

> **Lưu ý:** ta có thể tự điều khiển việc cache bằng `spring.thymeleaf.cache=true/false` trong `application.properties`.

### 3. Spring Boot DevTools làm Live Reload server

Khi phát triển ứng dụng, tự làm mới trình duyệt sau mỗi thay đổi có thể tốn thời gian. Spring Boot DevTools giải quyết điều này bằng cách bật tính năng tự động làm mới trình duyệt.

- DevTools khởi động một LiveReload server nhúng cùng với ứng dụng
- Với plugin LiveReload trên trình duyệt, trình duyệt tự làm mới khi file thay đổi
- Hoạt động với thay đổi trong template, CSS, JavaScript và các tài nguyên frontend khác
- Được hỗ trợ trên các trình duyệt như Chrome, Firefox và Safari (không có cho Internet Explorer/Edge)

![Console](https://media.geeksforgeeks.org/wp-content/uploads/20220218231029/8gfg4.jpg)
*Console*

### 4. H2 Console

Ứng dụng của bạn có thể cần thêm một cơ sở dữ liệu. Spring Boot cung cấp một tính năng rất cần thiết là [cơ sở dữ liệu H2](https://www.geeksforgeeks.org/springboot/spring-boot-with-h2-database/) nhúng, rất hữu ích cho mục đích phát triển.

- Khi ta thêm dependency cơ sở dữ liệu H2 vào ứng dụng, DevTools sẽ tự động bật H2 console.
- Bạn có thể truy cập console này ngay trên trình duyệt web.
- Điều này giúp ta có cái nhìn tổng quan về dữ liệu mà ứng dụng sử dụng hoặc xử lý.

Để truy cập console này, chỉ cần mở trình duyệt tới - http://localhost:8080/h2-console.
