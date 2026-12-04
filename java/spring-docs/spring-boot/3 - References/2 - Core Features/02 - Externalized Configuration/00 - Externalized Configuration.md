# Cấu hình bên ngoài (Externalized Configuration)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html>

Spring Boot cho phép bạn đưa cấu hình ra bên ngoài (externalize), để cùng một code ứng dụng có thể chạy trong nhiều môi trường khác nhau. Bạn có thể dùng nhiều nguồn cấu hình bên ngoài, bao gồm file Java properties, file YAML, biến môi trường (environment variable) và tham số dòng lệnh (command-line argument).

Giá trị của property có thể được inject trực tiếp vào bean bằng annotation [`@Value`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Value.html), truy cập thông qua abstraction [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) của Spring, hoặc được [bind vào các object có cấu trúc](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties) thông qua [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html).

Spring Boot dùng một thứ tự [`PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/PropertySource.html) rất cụ thể, được thiết kế để cho phép ghi đè (override) giá trị một cách hợp lý. Các property source đứng sau có thể ghi đè giá trị đã được định nghĩa ở các source đứng trước.

Các nguồn được xét theo thứ tự sau:

1. Các default property (được chỉ định bằng [`SpringApplication.setDefaultProperties(Map)`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html#setDefaultProperties(java.util.Map))).
2. Các annotation [`@PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/PropertySource.html) trên các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) của bạn. Lưu ý rằng các property source như vậy không được thêm vào [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) cho đến khi application context được refresh. Thời điểm đó là quá muộn để cấu hình một số property như `logging.*` và `spring.main.*`, vốn được đọc trước khi bắt đầu refresh.
3. Config data (chẳng hạn các file `application.properties`).
4. Một [`RandomValuePropertySource`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/env/RandomValuePropertySource.html) chỉ chứa các property trong `random.*`.
5. Biến môi trường của hệ điều hành.
6. Java System properties (`System.getProperties()`).
7. Các thuộc tính JNDI từ `java:comp/env`.
8. Các init parameter của [`ServletContext`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContext.html).
9. Các init parameter của [`ServletConfig`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletConfig.html).
10. Các property từ `SPRING_APPLICATION_JSON` (JSON inline được nhúng trong một biến môi trường hoặc system property).
11. Tham số dòng lệnh.
12. Thuộc tính `properties` trên test của bạn. Có trên [`@SpringBootTest`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/SpringBootTest.html) và [các test annotation dùng để test một lát cắt (slice) cụ thể của ứng dụng](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.autoconfigured-tests).
13. Các annotation [`@DynamicPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/DynamicPropertySource.html) trong test của bạn.
14. Các annotation [`@TestPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/TestPropertySource.html) trên test của bạn.
15. [Các property cài đặt toàn cục của Devtools](https://docs.spring.io/spring-boot/reference/using/devtools.html#using.devtools.globalsettings) trong thư mục `$HOME/.config/spring-boot` khi devtools đang active.

Các file config data được xét theo thứ tự sau:

1. [Application properties](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files) được đóng gói bên trong jar (`application.properties` và các biến thể YAML).
2. [Application properties theo profile](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) được đóng gói bên trong jar (`application-{profile}.properties` và các biến thể YAML).
3. [Application properties](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files) bên ngoài jar đã đóng gói (`application.properties` và các biến thể YAML).
4. [Application properties theo profile](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) bên ngoài jar đã đóng gói (`application-{profile}.properties` và các biến thể YAML).

> **NOTE:** Bạn nên dùng thống nhất một định dạng cho toàn bộ ứng dụng. Nếu trong cùng một vị trí có cả file cấu hình định dạng `.properties` lẫn YAML, `.properties` sẽ được ưu tiên.

> **NOTE:** Nếu bạn dùng biến môi trường thay vì system property, hầu hết các hệ điều hành không cho phép tên key có dấu chấm, nhưng bạn có thể dùng dấu gạch dưới thay thế (ví dụ `SPRING_CONFIG_NAME` thay cho `spring.config.name`). Xem [Binding From Environment Variables](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.relaxed-binding.environment-variables) để biết chi tiết.

> **NOTE:** Nếu ứng dụng của bạn chạy trong một servlet container hoặc application server, thì có thể dùng các JNDI property (trong `java:comp/env`) hoặc các servlet context initialization parameter thay cho, hoặc cùng với, biến môi trường hay system property.

Để có một ví dụ cụ thể, giả sử bạn viết một [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html) dùng property `name`, như ví dụ sau:

**Java**

```java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MyBean {

	@Value("${name}")
	private String name;

	// ...

}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class MyBean {

	@Value("\${name}")
	private val name: String? = null

	// ...

}
```

Trên classpath của ứng dụng (ví dụ bên trong jar), bạn có thể có một file `application.properties` cung cấp giá trị mặc định hợp lý cho `name`. Khi chạy trong một môi trường mới, có thể cung cấp một file `application.properties` bên ngoài jar để ghi đè `name`. Để test nhanh một lần, bạn có thể chạy với một tham số dòng lệnh cụ thể (ví dụ `java -jar app.jar --name="Spring"`).

> **TIP:** Các endpoint `env` và `configprops` có thể hữu ích để tìm ra lý do vì sao một property lại có một giá trị cụ thể. Bạn có thể dùng hai endpoint này để chẩn đoán các giá trị property không như mong đợi. Xem phần [Production ready features](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html) để biết chi tiết.

## Các mục trong phần này

1. [Truy cập property từ dòng lệnh (Accessing Command Line Properties)](01%20-%20Accessing%20Command%20Line%20Properties.md)
2. [JSON Application Properties](02%20-%20JSON%20Application%20Properties.md)
3. [Application properties bên ngoài (External Application Properties)](03%20-%20External%20Application%20Properties.md)
4. [Mã hóa property (Encrypting Properties)](04%20-%20Encrypting%20Properties.md)
5. [Làm việc với YAML (Working With YAML)](05%20-%20Working%20With%20YAML.md)
6. [Cấu hình giá trị ngẫu nhiên (Configuring Random Values)](06%20-%20Configuring%20Random%20Values.md)
7. [Cấu hình property từ biến môi trường hệ thống (Configuring System Environment Properties)](07%20-%20Configuring%20System%20Environment%20Properties.md)
8. Type-safe Configuration Properties *(đợt sau)*
