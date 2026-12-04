# Tiêm bằng `@Resource` (Injection with `@Resource`)

> Nguồn: [Injection with `@Resource`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/resource.html) (Spring Framework 7.1.0)

Spring cũng hỗ trợ tiêm bằng annotation JSR-250 `@Resource` (`jakarta.annotation.Resource`) trên field hoặc setter method của bean property. Đây là một pattern phổ biến trong Jakarta EE: ví dụ, trong các bean do JSF quản lý và các endpoint JAX-WS. Spring cũng hỗ trợ pattern này cho các object do Spring quản lý.

`@Resource` nhận một thuộc tính name. Mặc định, Spring hiểu giá trị đó là tên của bean cần tiêm. Nói cách khác, nó theo ngữ nghĩa theo tên (by-name), như ví dụ sau:

**Java**

```java
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Resource(name="myMovieFinder") (1)
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}
}
```

1. Dòng này tiêm một `@Resource`.

**Kotlin**

```kotlin
class SimpleMovieLister {

	@Resource(name="myMovieFinder") (1)
	private lateinit var movieFinder:MovieFinder
}
```

1. Dòng này tiêm một `@Resource`.

Nếu không chỉ định tên tường minh, tên mặc định được suy ra từ tên field hoặc setter method. Với field, nó lấy tên field. Với setter method, nó lấy tên bean property. Ví dụ sau sẽ tiêm bean tên `movieFinder` vào setter method của nó:

**Java**

```java
public class SimpleMovieLister {

	private MovieFinder movieFinder;

	@Resource
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	@set:Resource
	private lateinit var movieFinder: MovieFinder

}
```

> **Ghi chú (Note)**
>
> Tên được cung cấp cùng annotation được phân giải thành tên bean bởi `ApplicationContext` mà `CommonAnnotationBeanPostProcessor` biết tới. Các tên có thể được phân giải qua JNDI nếu bạn cấu hình tường minh [`SimpleJndiBeanFactory`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jndi/support/SimpleJndiBeanFactory.html) của Spring. Tuy nhiên, chúng tôi khuyên bạn dựa vào hành vi mặc định và dùng khả năng tra cứu JNDI của Spring để giữ mức độ gián tiếp (indirection).

Riêng trong trường hợp dùng `@Resource` mà không chỉ định tên tường minh, tương tự `@Autowired`, `@Resource` tìm một kết quả khớp kiểu chính (primary type match) thay vì một bean có tên cụ thể, và phân giải các dependency có thể phân giải phổ biến: các interface `BeanFactory`, `ApplicationContext`, `ResourceLoader`, `ApplicationEventPublisher` và `MessageSource`.

Vì vậy, trong ví dụ sau, field `customerPreferenceDao` trước tiên tìm một bean tên "customerPreferenceDao" rồi mới quay về khớp kiểu chính cho kiểu `CustomerPreferenceDao`:

**Java**

```java
public class MovieRecommender {

	@Resource
	private CustomerPreferenceDao customerPreferenceDao;

	@Resource
	private ApplicationContext context; (1)

	public MovieRecommender() {
	}

	// ...
}
```

1. Field `context` được tiêm dựa trên kiểu dependency có thể phân giải đã biết: `ApplicationContext`.

**Kotlin**

```kotlin
class MovieRecommender {

	@Resource
	private lateinit var customerPreferenceDao: CustomerPreferenceDao

	@Resource
	private lateinit var context: ApplicationContext (1)

	// ...
}
```

1. Field `context` được tiêm dựa trên kiểu dependency có thể phân giải đã biết: `ApplicationContext`.
