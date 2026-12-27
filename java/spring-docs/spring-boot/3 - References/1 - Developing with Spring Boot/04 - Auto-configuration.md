# Cấu hình tự động (Auto-configuration)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/auto-configuration.html>

Auto-configuration (cấu hình tự động) của Spring Boot cố gắng tự động cấu hình ứng dụng Spring của bạn dựa trên các dependency dạng jar mà bạn đã thêm vào. Ví dụ, nếu `HSQLDB` có trên classpath và bạn chưa tự cấu hình bất kỳ bean kết nối database nào, Spring Boot sẽ tự động cấu hình một in-memory database (database chạy trong bộ nhớ).

Bạn cần chủ động bật (opt-in) auto-configuration bằng cách thêm annotation [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) hoặc [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) vào một trong các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) của bạn.

> Bạn chỉ nên thêm **một** annotation [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) hoặc [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) duy nhất. Chúng tôi thường khuyến nghị bạn chỉ thêm một trong hai annotation này vào class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) chính.

## Thay thế dần auto-configuration (Gradually Replacing Auto-configuration)

Auto-configuration là không xâm lấn (non-invasive). Bất cứ lúc nào, bạn cũng có thể bắt đầu định nghĩa cấu hình của riêng mình để thay thế những phần cụ thể của auto-configuration. Ví dụ, nếu bạn tự thêm một bean [`DataSource`](https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/javax/sql/DataSource.html), hỗ trợ embedded database (database nhúng) mặc định sẽ tự lùi lại (không được áp dụng nữa).

Nếu bạn cần biết auto-configuration nào đang được áp dụng và tại sao, hãy khởi động ứng dụng với tham số `--debug`. Làm vậy sẽ bật debug log cho một số core logger được chọn và in ra console một conditions report (báo cáo về các điều kiện).

## Tắt các class auto-configuration cụ thể (Disabling Specific Auto-configuration Classes)

Nếu bạn thấy có những class auto-configuration mà bạn không muốn đang được áp dụng, bạn có thể dùng thuộc tính `exclude` của [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) để tắt chúng, như ví dụ sau:

**Java**

```java
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class MyApplication {

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration

@SpringBootApplication(exclude = [DataSourceAutoConfiguration::class])
class MyApplication
```

Nếu class đó không có trên classpath, bạn có thể dùng thuộc tính `excludeName` của annotation và chỉ định tên đầy đủ (fully qualified name) của class thay thế. Nếu bạn thích dùng [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) hơn là [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html), thì `exclude` và `excludeName` cũng có sẵn. Cuối cùng, bạn cũng có thể kiểm soát danh sách các class auto-configuration cần loại trừ bằng property `spring.autoconfigure.exclude`.

> Bạn có thể định nghĩa việc loại trừ (exclusion) ở cả mức annotation lẫn bằng property.

> Mặc dù các class auto-configuration là `public`, khía cạnh duy nhất của class được coi là public API là **tên của class**, thứ có thể dùng để tắt auto-configuration. Nội dung thực tế của các class đó, chẳng hạn như các nested configuration class (class cấu hình lồng bên trong) hay các bean method, chỉ dành cho sử dụng nội bộ và chúng tôi không khuyến nghị dùng trực tiếp chúng.

## Các package của auto-configuration (Auto-configuration Packages)

Auto-configuration package là các package mà nhiều tính năng được cấu hình tự động sẽ tìm kiếm theo mặc định khi quét (scan) các thứ như entity và Spring Data repository. Annotation [`@EnableAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) (dùng trực tiếp, hoặc thông qua việc nó có mặt trong [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html)) xác định auto-configuration package mặc định. Có thể cấu hình thêm các package khác bằng annotation [`@AutoConfigurationPackage`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfigurationPackage.html).
