# Sử dụng `@Value`

> Nguồn: [Using `@Value`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/value-annotations.html) (Spring Framework 7.1.0)

`@Value` thường được dùng để tiêm các property được đưa ra bên ngoài (externalized):

**Java**

```java
@Component
public class MovieRecommender {

	private final String catalog;

	public MovieRecommender(@Value("${catalog.name}") String catalog) {
		this.catalog = catalog;
	}
}
```

**Kotlin**

```kotlin
@Component
class MovieRecommender(@Value("\${catalog.name}") private val catalog: String)
```

Với cấu hình sau:

**Java**

```java
@Configuration
@PropertySource("classpath:application.properties")
public class AppConfig { }
```

**Kotlin**

```kotlin
@Configuration
@PropertySource("classpath:application.properties")
class AppConfig
```

Và file `application.properties` sau:

```properties
catalog.name=MovieCatalog
```

Trong trường hợp đó, tham số và field `catalog` sẽ bằng giá trị `MovieCatalog`.

Spring cung cấp sẵn một embedded value resolver mặc định ở chế độ dễ dãi (lenient). Nó sẽ cố phân giải giá trị property, và nếu không phân giải được, tên property (ví dụ `${catalog.name}`) sẽ được tiêm làm giá trị. Nếu bạn muốn kiểm soát chặt chẽ các giá trị không tồn tại, bạn nên khai báo một bean `PropertySourcesPlaceholderConfigurer`, như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public static PropertySourcesPlaceholderConfigurer propertyPlaceholderConfigurer() {
		return new PropertySourcesPlaceholderConfigurer();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun propertyPlaceholderConfigurer() = PropertySourcesPlaceholderConfigurer()
}
```

> **Ghi chú (Note)**
>
> Khi cấu hình `PropertySourcesPlaceholderConfigurer` bằng JavaConfig, method `@Bean` phải là `static`.

Dùng cấu hình trên đảm bảo Spring khởi tạo thất bại nếu bất kỳ placeholder `${}` nào không thể phân giải. Bạn cũng có thể dùng các method như `setPlaceholderPrefix()`, `setPlaceholderSuffix()`, `setValueSeparator()` hoặc `setEscapeCharacter()` để tùy chỉnh cú pháp placeholder. Ngoài ra, ký tự escape mặc định có thể được thay đổi hoặc tắt trên toàn cục bằng cách đặt property `spring.placeholder.escapeCharacter.default` thông qua một JVM system property (hoặc thông qua cơ chế [`SpringProperties`](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)).

> **Ghi chú (Note)**
>
> Spring Boot mặc định cấu hình một bean `PropertySourcesPlaceholderConfigurer` lấy property từ các file `application.properties` và `application.yml`.

Hỗ trợ converter có sẵn của Spring cho phép tự động xử lý các chuyển đổi kiểu đơn giản (ví dụ sang `Integer` hoặc `int`). Nhiều giá trị phân tách bằng dấu phẩy có thể được tự động chuyển thành mảng `String` mà không cần làm gì thêm.

Có thể cung cấp giá trị mặc định như sau:

**Java**

```java
@Component
public class MovieRecommender {

	private final String catalog;

	public MovieRecommender(@Value("${catalog.name:defaultCatalog}") String catalog) {
		this.catalog = catalog;
	}
}
```

**Kotlin**

```kotlin
@Component
class MovieRecommender(@Value("\${catalog.name:defaultCatalog}") private val catalog: String)
```

Một `BeanPostProcessor` của Spring dùng một `ConversionService` ở phía sau để xử lý việc chuyển giá trị `String` trong `@Value` sang kiểu đích. Nếu bạn muốn hỗ trợ chuyển đổi cho kiểu tùy chỉnh của riêng mình, bạn có thể cung cấp instance bean `ConversionService` của riêng mình như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public ConversionService conversionService() {
		DefaultFormattingConversionService conversionService = new DefaultFormattingConversionService();
		conversionService.addConverter(new MyCustomConverter());
		return conversionService;
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun conversionService(): ConversionService {
		return DefaultFormattingConversionService().apply {
			addConverter(MyCustomConverter())
		}
	}
}
```

Khi `@Value` chứa một [biểu thức `SpEL`](https://docs.spring.io/spring-framework/reference/core/expressions.html), giá trị sẽ được tính động lúc runtime như ví dụ sau:

**Java**

```java
@Component
public class MovieRecommender {

	private final String catalog;

	public MovieRecommender(@Value("#{systemProperties['user.catalog'] + 'Catalog' }") String catalog) {
		this.catalog = catalog;
	}
}
```

**Kotlin**

```kotlin
@Component
class MovieRecommender(
	@Value("#{systemProperties['user.catalog'] + 'Catalog' }") private val catalog: String)
```

SpEL cũng cho phép dùng các cấu trúc dữ liệu phức tạp hơn:

**Java**

```java
@Component
public class MovieRecommender {

	private final Map<String, Integer> countOfMoviesPerCatalog;

	public MovieRecommender(
			@Value("#{{'Thriller': 100, 'Comedy': 300}}") Map<String, Integer> countOfMoviesPerCatalog) {
		this.countOfMoviesPerCatalog = countOfMoviesPerCatalog;
	}
}
```

**Kotlin**

```kotlin
@Component
class MovieRecommender(
	@Value("#{{'Thriller': 100, 'Comedy': 300}}") private val countOfMoviesPerCatalog: Map<String, Int>)
```
