# Profiles

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/profiles.html>

Spring Profiles cung cấp một cách để tách riêng các phần cấu hình của ứng dụng và chỉ cho chúng có hiệu lực trong một số môi trường nhất định. Bất kỳ [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html), [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) hay [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) nào cũng có thể được đánh dấu bằng [`@Profile`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Profile.html) để giới hạn thời điểm nó được load, như ví dụ sau:

**Java**

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("production")
public class ProductionConfiguration {

	// ...

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration(proxyBeanMethods = false)
@Profile("production")
class ProductionConfiguration {

	// ...

}
```

> **NOTE:** Nếu các bean [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) được đăng ký thông qua [`@EnableConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/EnableConfigurationProperties.html) thay vì quét tự động, thì annotation [`@Profile`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Profile.html) cần được đặt trên class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) có annotation [`@EnableConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/EnableConfigurationProperties.html). Trong trường hợp [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) được quét, [`@Profile`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Profile.html) có thể được đặt ngay trên chính class [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) đó.

Bạn có thể dùng [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) property `spring.profiles.active` để chỉ định những profile nào đang active. Bạn có thể chỉ định property này theo bất kỳ cách nào đã mô tả ở phần trước của chương này. Ví dụ, bạn có thể đặt nó trong `application.properties`, như ví dụ sau:

**Properties**

```properties
spring.profiles.active=dev,hsqldb
```

**YAML**

```yaml
spring:
  profiles:
    active: "dev,hsqldb"
```

Bạn cũng có thể chỉ định nó trên dòng lệnh bằng tham số sau: `--spring.profiles.active=dev,hsqldb`.

Nếu không có profile nào active, một default profile (profile mặc định) sẽ được bật. Tên của default profile là `default`, và có thể điều chỉnh bằng [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) property `spring.profiles.default`, như ví dụ sau:

**Properties**

```properties
spring.profiles.default=none
```

**YAML**

```yaml
spring:
  profiles:
    default: "none"
```

`spring.profiles.active` và `spring.profiles.default` chỉ có thể được dùng trong các document không theo profile. Điều này có nghĩa là chúng không thể nằm trong [các file theo profile](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) hoặc [các document được kích hoạt](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.activation-properties) bởi `spring.config.activate.on-profile`.

Ví dụ, cấu hình ở document thứ hai là không hợp lệ:

**Properties**

```properties
spring.profiles.active=prod
#---
spring.config.activate.on-profile=prod
spring.profiles.active=metrics
```

**YAML**

```yaml
# this document is valid
spring:
  profiles:
    active: "prod"
---
# this document is invalid
spring:
  config:
    activate:
      on-profile: "prod"
  profiles:
    active: "metrics"
```

*(Ghi chú người dịch: `# this document is valid` = "document này hợp lệ"; `# this document is invalid` = "document này không hợp lệ".)*

Property `spring.profiles.active` tuân theo cùng các quy tắc thứ tự như các property khác: [`PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/PropertySource.html) có độ ưu tiên cao nhất sẽ thắng. Điều này có nghĩa là bạn có thể chỉ định các profile active trong `application.properties`, rồi **thay thế** chúng bằng tham số dòng lệnh.

> **TIP:** Xem [mục "Externalized Configuration"](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.order) để biết thêm chi tiết về thứ tự xét các property source.

> **NOTE:** Mặc định, tên profile trong Spring Boot có thể chứa chữ cái, chữ số, hoặc các ký tự được phép (`-`, `_`, `.`, `+`, `@`). Ngoài ra, tên profile chỉ được bắt đầu và kết thúc bằng một chữ cái hoặc chữ số.
>
> Hạn chế này giúp tránh các lỗi parse thường gặp. Tuy nhiên, nếu bạn muốn tên profile linh hoạt hơn, bạn có thể đặt `spring.profiles.validate` thành `false` trong file `application.properties` hoặc `application.yaml`:
>
> **Properties**
>
> ```properties
> spring.profiles.validate=false
> ```
>
> **YAML**
>
> ```yaml
> spring:
>   profiles:
>     validate: false
> ```

## Thêm profile active (Adding Active Profiles)

Đôi khi sẽ hữu ích nếu có những property **thêm vào** danh sách profile active thay vì thay thế chúng. Property `spring.profiles.include` có thể được dùng để thêm các profile active bên cạnh những profile đã được kích hoạt bởi property `spring.profiles.active`. Entry point [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) cũng có một Java API để đặt thêm profile. Xem method `setAdditionalProfiles()` trong [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html).

Ví dụ, khi chạy một ứng dụng có các property sau, các profile common và local sẽ được kích hoạt, kể cả khi ứng dụng được chạy với tham số `--spring.profiles.active`:

**Properties**

```properties
spring.profiles.include[0]=common
spring.profiles.include[1]=local
```

**YAML**

```yaml
spring:
  profiles:
    include:
      - "common"
      - "local"
```

> **NOTE:** Các profile được include sẽ được thêm vào trước mọi profile của `spring.profiles.active`.

> **TIP:** Property `spring.profiles.include` được xử lý riêng cho từng property source, vì vậy các [quy tắc merge kiểu phức tạp](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.merging-complex-types) thông thường cho list không được áp dụng.

> **WARNING:** Tương tự `spring.profiles.active`, `spring.profiles.include` chỉ có thể được dùng trong các document không theo profile. Điều này có nghĩa là nó không thể nằm trong [các file theo profile](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) hoặc [các document được kích hoạt](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.activation-properties) bởi `spring.config.activate.on-profile`.

Profile group, được mô tả ở [mục tiếp theo](#nhóm-profile-profile-groups), cũng có thể được dùng để thêm profile active khi một profile nhất định đang active.

## Nhóm profile (Profile Groups)

Đôi khi các profile bạn định nghĩa và dùng trong ứng dụng quá chi tiết và trở nên rườm rà khi sử dụng. Ví dụ, bạn có thể có các profile `proddb` và `prodmq` dùng để bật tính năng database và messaging một cách độc lập.

Để giải quyết việc này, Spring Boot cho phép bạn định nghĩa profile group (nhóm profile). Một profile group cho phép bạn đặt một tên logic cho một nhóm các profile liên quan.

Ví dụ, ta có thể tạo một nhóm `production` gồm các profile `proddb` và `prodmq`.

**Properties**

```properties
spring.profiles.group.production[0]=proddb
spring.profiles.group.production[1]=prodmq
```

**YAML**

```yaml
spring:
  profiles:
    group:
      production:
      - "proddb"
      - "prodmq"
```

Giờ đây ứng dụng có thể được khởi động bằng `--spring.profiles.active=production` để kích hoạt cùng lúc các profile `production`, `proddb` và `prodmq`.

> **WARNING:** Tương tự `spring.profiles.active` và `spring.profiles.include`, `spring.profiles.group` chỉ có thể được dùng trong các document không theo profile. Điều này có nghĩa là nó không thể nằm trong [các file theo profile](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) hoặc [các document được kích hoạt](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.activation-properties) bởi `spring.config.activate.on-profile`.

## Đặt profile bằng code (Programmatically Setting Profiles)

Bạn có thể đặt các profile active bằng code, bằng cách gọi `SpringApplication.setAdditionalProfiles(…)` trước khi ứng dụng chạy. Cũng có thể kích hoạt profile bằng interface [`ConfigurableEnvironment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/ConfigurableEnvironment.html) của Spring.

## File cấu hình theo profile (Profile-specific Configuration Files)

Các biến thể theo profile của cả `application.properties` (hoặc `application.yaml`) lẫn các file được tham chiếu qua [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) đều được coi là file và được load. Xem [Profile Specific Files](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.profile-specific) để biết chi tiết.
