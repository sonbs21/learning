# Sử dụng các Annotation chuẩn JSR-330 (Using JSR-330 Standard Annotations)

> Nguồn: [Using JSR-330 Standard Annotations](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html) (Spring Framework 7.1.0)

Spring hỗ trợ các annotation Dependency Injection chuẩn JSR-330, có trong package `jakarta.inject`. Các annotation này có thể được dùng tùy chọn thay cho các annotation của Spring.

Để dùng chúng, bạn cần có jar liên quan trong classpath. Ví dụ, artifact `jakarta.inject` có sẵn trong Maven repository chuẩn ([repo.maven.apache.org/maven2/jakarta/inject/jakarta.inject-api/2.0.0/](https://repo.maven.apache.org/maven2/jakarta/inject/jakarta.inject-api/2.0.0/)).

> **Ghi chú (Note)**
>
> Nếu bạn dùng Maven, bạn có thể thêm dependency sau vào file `pom.xml`.
>
> ```xml
> <dependency>
> 	<groupId>jakarta.inject</groupId>
> 	<artifactId>jakarta.inject-api</artifactId>
> 	<version>2.0.0</version>
> </dependency>
> ```

<a id="beans-inject-named"></a>
## Dependency Injection với `@Inject` và `@Named`

Thay vì dùng `@Autowired` cho dependency injection, bạn có thể tùy chọn dùng `@jakarta.inject.Inject` như sau.

**Java**

```java
import jakarta.inject.Inject;

public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Inject
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	public void listMovies() {
		this.movieFinder.findMovies(...);
		// ...
	}
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject

class SimpleMovieLister {

	@Inject
	lateinit var movieFinder: MovieFinder

	fun listMovies() {
		movieFinder.findMovies(...)
		// ...
	}
}
```

Giống `@Autowired`, bạn có thể dùng `@Inject` ở cấp field, cấp method và cấp tham số constructor.

Hơn nữa, như một cách thay thế cho cơ chế `ObjectProvider` của Spring, bạn có thể chọn khai báo điểm tiêm dưới dạng `jakarta.inject.Provider`, cho phép truy cập theo yêu cầu (on-demand) tới các bean có scope ngắn hơn hoặc truy cập lười tới các bean khác thông qua lời gọi `Provider.get()`. Ví dụ sau là một biến thể của ví dụ trên.

**Java**

```java
import jakarta.inject.Inject;
import jakarta.inject.Provider;

public class SimpleMovieLister {

	private Provider<MovieFinder> movieFinder;

	@Inject
	public void setMovieFinder(Provider<MovieFinder> movieFinder) {
		this.movieFinder = movieFinder;
	}

	public void listMovies() {
		this.movieFinder.get().findMovies(...);
		// ...
	}
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject
import jakarta.inject.Provider

class SimpleMovieLister {

	@Inject
	lateinit var movieFinder: Provider<MovieFinder>

	fun listMovies() {
		movieFinder.get().findMovies(...)
		// ...
	}
}
```

Nếu bạn muốn dùng một tên định danh (qualified name) cho dependency cần tiêm, bạn có thể dùng annotation `@Named` thay cho hỗ trợ `@Qualifier` của Spring, như ví dụ sau.

**Java**

```java
import jakarta.inject.Inject;
import jakarta.inject.Named;

public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Inject
	public void setMovieFinder(@Named("main") MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// ...
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject
import jakarta.inject.Named

class SimpleMovieLister {

	private lateinit var movieFinder: MovieFinder

	@Inject
	fun setMovieFinder(@Named("main") movieFinder: MovieFinder) {
		this.movieFinder = movieFinder
	}

	// ...
}
```

Giống `@Autowired`, `@Inject` cũng có thể dùng với `java.util.Optional` hoặc `@Nullable`. Điều này càng hữu ích ở đây, vì `@Inject` không có thuộc tính `required`. Các ví dụ sau cho thấy cách dùng `@Inject` với `Optional`, `@Nullable` và hỗ trợ có sẵn của Kotlin cho kiểu nullable.

```java
import jakarta.inject.Inject;
import java.util.Optional;

public class SimpleMovieLister {

	@Inject
	public void setMovieFinder(Optional<MovieFinder> movieFinder) {
		// ...
	}
}
```

**Java**

```java
import jakarta.inject.Inject;
import org.jspecify.annotations.Nullable;

public class SimpleMovieLister {

	@Inject
	public void setMovieFinder(@Nullable MovieFinder movieFinder) {
		// ...
	}
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject

class SimpleMovieLister {

	@Inject
	var movieFinder: MovieFinder? = null
}
```

<a id="beans-named"></a>
## `@Named`: Tương đương chuẩn của Annotation `@Component`

Thay vì `@Component` hoặc các stereotype annotation khác của Spring, bạn có thể tùy chọn dùng `@jakarta.inject.Named`, như ví dụ sau.

**Java**

```java
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("movieListener")
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Inject
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// ...
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject
import jakarta.inject.Named

@Named("movieListener")
class SimpleMovieLister {

	@Inject
	lateinit var movieFinder: MovieFinder

	// ...
}
```

Rất phổ biến khi dùng `@Component` hoặc các stereotype annotation khác của Spring mà không chỉ định tên tường minh cho component, và `@Named` có thể được dùng theo cách tương tự, như ví dụ sau.

**Java**

```java
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Inject
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// ...
}
```

**Kotlin**

```kotlin
import jakarta.inject.Inject
import jakarta.inject.Named

@Named
class SimpleMovieLister {

	@Inject
	lateinit var movieFinder: MovieFinder

	// ...
}
```

Khi bạn dùng `@Named`, bạn có thể dùng component scanning theo đúng cách như khi dùng annotation của Spring, như ví dụ sau.

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example")
public class AppConfig  {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"])
class AppConfig  {
	// ...
}
```

> **Ghi chú (Note)**
>
> Khác với `@Component`, annotation `@Named` của JSR-330 không thể ghép (composable). Bạn nên dùng mô hình stereotype của Spring để xây dựng các annotation component tùy chỉnh.

> **Mẹo (Tip)**
>
> Nếu bạn làm việc với các hệ thống cũ vẫn dùng `@javax.inject.Named` hoặc `@javax.annotation.ManagedBean` cho component (để ý namespace package `javax`), bạn có thể cấu hình tường minh component scanning để bao gồm các kiểu annotation đó, như ví dụ sau.

**Java**

```java
@Configuration
@ComponentScan(
	basePackages = "org.example",
	includeFilters = @Filter({
		javax.inject.Named.class,
		javax.annotation.ManagedBean.class
	})
)
public class AppConfig  {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(
	basePackages = ["org.example"],
	includeFilters = [Filter([
		javax.inject.Named::class,
		javax.annotation.ManagedBean::class
	])]
)
class AppConfig  {
	// ...
}
```

> Ngoài ra, nếu bạn muốn các thuộc tính `value` trong `@javax.inject.Named` và `@javax.annotation.ManagedBean` được dùng làm tên component, bạn cần override method `isStereotypeWithNameValue(…)` trong `AnnotationBeanNameGenerator` để thêm hỗ trợ tường minh cho `javax.annotation.ManagedBean` và `javax.inject.Named`, rồi đăng ký `AnnotationBeanNameGenerator` tùy chỉnh của bạn qua thuộc tính `nameGenerator` trong `@ComponentScan`.

<a id="beans-standard-annotations-limitations"></a>
## Các hạn chế của Annotation chuẩn JSR-330

Khi làm việc với các annotation chuẩn JSR-330, bạn nên biết rằng một số tính năng quan trọng không có sẵn, như bảng sau.

*Bảng 1. Mô hình component của Spring so với các biến thể JSR-330*

| Spring | JSR-330 | Hạn chế / ghi chú của JSR-330 |
|---|---|---|
| `@Autowired` | `@Inject` | `@Inject` không có thuộc tính `required`. Có thể dùng với `Optional` của Java thay thế. |
| `@Component` | `@Named` | JSR-330 không cung cấp mô hình có thể ghép (composable), chỉ có cách xác định các component có tên. |
| `@Scope("singleton")` | `@Singleton` | Scope mặc định của JSR-330 giống `prototype` của Spring. Tuy nhiên, để nhất quán với các mặc định chung của Spring, một bean JSR-330 khai báo trong Spring container mặc định là `singleton`. Để dùng scope khác `singleton`, bạn nên dùng annotation `@Scope` của Spring. `jakarta.inject` cũng cung cấp annotation `jakarta.inject.Scope`; tuy nhiên, annotation này chỉ nhằm dùng để tạo annotation tùy chỉnh. |
| `@Qualifier` | `@Qualifier` / `@Named` | `jakarta.inject.Qualifier` chỉ là một meta-annotation để xây dựng qualifier tùy chỉnh. Các qualifier `String` cụ thể (như `@Qualifier` có giá trị của Spring) có thể được gắn thông qua `jakarta.inject.Named`. |
| `@Value` | - | không có tương đương |
| `@Lazy` | - | không có tương đương |
| `ObjectFactory` | `Provider` | `jakarta.inject.Provider` là cách thay thế trực tiếp cho `ObjectFactory` của Spring, chỉ khác là tên method `get()` ngắn hơn. Nó cũng có thể dùng kết hợp với `@Autowired` của Spring hoặc với constructor và setter method không có annotation. |
