# Tinh chỉnh Autowiring dựa trên Annotation bằng `@Primary` hoặc `@Fallback`

> Nguồn: [Fine-tuning Annotation-based Autowiring with `@Primary` or `@Fallback`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html) (Spring Framework 7.1.0)

Vì autowiring theo kiểu có thể dẫn tới nhiều ứng viên, thường cần kiểm soát nhiều hơn quá trình lựa chọn. Một cách để làm điều này là dùng annotation `@Primary` của Spring. `@Primary` cho biết một bean cụ thể nên được ưu tiên khi có nhiều bean là ứng viên để autowire vào một dependency đơn trị (single-valued). Nếu trong số các ứng viên có đúng một bean primary, bean đó trở thành giá trị được autowire.

Xét cấu hình sau, định nghĩa `firstMovieCatalog` là `MovieCatalog` primary:

**Java**

```java
@Configuration
public class MovieConfiguration {

	@Bean
	@Primary
	public MovieCatalog firstMovieCatalog() { ... }

	@Bean
	public MovieCatalog secondMovieCatalog() { ... }

	// ...
}
```

**Kotlin**

```kotlin
@Configuration
class MovieConfiguration {

	@Bean
	@Primary
	fun firstMovieCatalog(): MovieCatalog { ... }

	@Bean
	fun secondMovieCatalog(): MovieCatalog { ... }

	// ...
}
```

Ngoài ra, kể từ 6.2, có annotation `@Fallback` để đánh dấu những bean khác với các bean thông thường sẽ được tiêm. Nếu chỉ còn lại một bean thông thường, nó thực chất cũng là primary:

**Java**

```java
@Configuration
public class MovieConfiguration {

	@Bean
	public MovieCatalog firstMovieCatalog() { ... }

	@Bean
	@Fallback
	public MovieCatalog secondMovieCatalog() { ... }

	// ...
}
```

**Kotlin**

```kotlin
@Configuration
class MovieConfiguration {

	@Bean
	fun firstMovieCatalog(): MovieCatalog { ... }

	@Bean
	@Fallback
	fun secondMovieCatalog(): MovieCatalog { ... }

	// ...
}
```

Với cả hai biến thể của cấu hình trên, `MovieRecommender` sau được autowire với `firstMovieCatalog`:

**Java**

```java
public class MovieRecommender {

	@Autowired
	private MovieCatalog movieCatalog;

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	private lateinit var movieCatalog: MovieCatalog

	// ...
}
```

Các bean definition tương ứng như sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:annotation-config/>

	<bean class="example.SimpleMovieCatalog" primary="true">
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean id="movieRecommender" class="example.MovieRecommender"/>

</beans>
```
