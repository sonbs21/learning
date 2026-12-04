# Sử dụng `@PostConstruct` và `@PreDestroy`

> Nguồn: [Using `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html) (Spring Framework 7.1.0)

`CommonAnnotationBeanPostProcessor` không chỉ nhận diện annotation `@Resource` mà còn cả các annotation vòng đời JSR-250: `jakarta.annotation.PostConstruct` và `jakarta.annotation.PreDestroy`. Được giới thiệu từ Spring 2.5, việc hỗ trợ các annotation này cung cấp một cách thay thế cho cơ chế lifecycle callback được mô tả trong [callback khởi tạo](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-initializingbean) và [callback hủy](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-disposablebean). Miễn là `CommonAnnotationBeanPostProcessor` được đăng ký trong `ApplicationContext` của Spring, một method mang một trong các annotation này sẽ được gọi tại cùng thời điểm trong vòng đời như method của lifecycle interface tương ứng của Spring hoặc callback method được khai báo tường minh. Trong ví dụ sau, cache được nạp sẵn khi khởi tạo và được xóa khi hủy:

**Java**

```java
public class CachingMovieLister {

	@PostConstruct
	public void populateMovieCache() {
		// populates the movie cache upon initialization...
	}

	@PreDestroy
	public void clearMovieCache() {
		// clears the movie cache upon destruction...
	}
}
```

**Kotlin**

```kotlin
class CachingMovieLister {

	@PostConstruct
	fun populateMovieCache() {
		// populates the movie cache upon initialization...
	}

	@PreDestroy
	fun clearMovieCache() {
		// clears the movie cache upon destruction...
	}
}
```

Để biết chi tiết về tác dụng của việc kết hợp nhiều cơ chế vòng đời, xem [Combining Lifecycle Mechanisms](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-combined-effects).

> **Ghi chú (Note)**
>
> Giống như `@Resource`, các kiểu annotation `@PostConstruct` và `@PreDestroy` từng là một phần của thư viện Java chuẩn từ JDK 6 tới 8. Tuy nhiên, toàn bộ package `javax.annotation` đã bị tách khỏi các module Java lõi từ JDK 9 và cuối cùng bị loại bỏ ở JDK 11. Kể từ Jakarta EE 9, package này nằm ở `jakarta.annotation`. Nếu cần, artifact `jakarta.annotation-api` giờ phải được lấy từ Maven Central, đơn giản là thêm vào classpath của ứng dụng như mọi thư viện khác.
