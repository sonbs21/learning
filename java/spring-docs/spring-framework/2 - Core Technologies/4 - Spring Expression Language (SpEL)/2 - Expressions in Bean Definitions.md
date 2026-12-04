# Biểu thức trong Bean Definition (Expressions in Bean Definitions)

> Nguồn: [Expressions in Bean Definitions](https://docs.spring.io/spring-framework/reference/core/expressions/beandef.html) (Spring Framework 7.1.0)

Bạn có thể dùng biểu thức SpEL với configuration metadata để định nghĩa các instance bean. Trong cả hai trường hợp, cú pháp định nghĩa biểu thức có dạng `#{ <expression string> }`.

Mọi bean trong application context đều có sẵn dưới dạng biến định nghĩa trước với tên bean thông thường của chúng. Điều này bao gồm các bean context chuẩn như `environment` (kiểu `org.springframework.core.env.Environment`) cũng như `systemProperties` và `systemEnvironment` (kiểu `Map<String, Object>`) để truy cập môi trường runtime.

Để chỉ định giá trị mặc định, bạn có thể đặt annotation `@Value` trên field, method, và tham số method hoặc constructor (hoặc tương đương trong XML).

Ví dụ sau đặt giá trị mặc định cho một field:

**Java**

```java
public class FieldValueTestBean {

	@Value("#{ systemProperties['user.region'] }")
	private String defaultLocale;

	public void setDefaultLocale(String defaultLocale) {
		this.defaultLocale = defaultLocale;
	}

	public String getDefaultLocale() {
		return this.defaultLocale;
	}
}
```

**Kotlin**

```kotlin
class FieldValueTestBean {

	@field:Value("#{ systemProperties['user.region'] }")
	lateinit var defaultLocale: String
}
```

Lưu ý rằng ở đây bạn không cần thêm tiền tố ký hiệu `#` cho biến định nghĩa trước.

Ví dụ sau cho thấy cách tương đương nhưng trên một property setter method:

**Java**

```java
public class PropertyValueTestBean {

	private String defaultLocale;

	@Value("#{ systemProperties['user.region'] }")
	public void setDefaultLocale(String defaultLocale) {
		this.defaultLocale = defaultLocale;
	}

	public String getDefaultLocale() {
		return this.defaultLocale;
	}
}
```

**Kotlin**

```kotlin
class PropertyValueTestBean {

	@set:Value("#{ systemProperties['user.region'] }")
	lateinit var defaultLocale: String
}
```

**Xml**

```xml
<bean id="testBean" class="org.springframework.docs.core.expressions.expressionsbeandef.PropertyValueTestBean">
	<property name="defaultLocale" value="#{ systemProperties['user.region'] }"/>
</bean>
```

Các method và constructor được autowire cũng có thể dùng annotation `@Value`, như các ví dụ sau:

**Java**

```java
public class SimpleMovieLister {

	private MovieFinder movieFinder;
	private String defaultLocale;

	@Autowired
	public void configure(MovieFinder movieFinder,
			@Value("#{ systemProperties['user.region'] }") String defaultLocale) {
		this.movieFinder = movieFinder;
		this.defaultLocale = defaultLocale;
	}

	// ...
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	private lateinit var movieFinder: MovieFinder
	private lateinit var defaultLocale: String

	@Autowired
	fun configure(movieFinder: MovieFinder,
				  @Value("#{ systemProperties['user.region'] }") defaultLocale: String) {
		this.movieFinder = movieFinder
		this.defaultLocale = defaultLocale
	}

	// ...
}
```

**Java**

```java
public class MovieRecommender {

	private String defaultLocale;

	private CustomerPreferenceDao customerPreferenceDao;

	public MovieRecommender(CustomerPreferenceDao customerPreferenceDao,
			@Value("#{systemProperties['user.country']}") String defaultLocale) {
		this.customerPreferenceDao = customerPreferenceDao;
		this.defaultLocale = defaultLocale;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender(private val customerPreferenceDao: CustomerPreferenceDao,
					   @Value("#{systemProperties['user.country']}")
					   private val defaultLocale: String) {
	// ...
}
```

**Xml**

```xml
<bean id="testBean" class="org.springframework.docs.core.expressions.expressionsbeandef.MovieRecommender">
	<constructor-arg ref="customerPreferenceDao"/>
	<constructor-arg value="#{ systemProperties['user.country'] }"/>
</bean>
```

Bạn cũng có thể tham chiếu tới property của bean khác theo tên, như ví dụ sau:

**Java**

```java
public class ShapeGuess {

	private double initialShapeSeed;

	@Value("#{ numberGuess.randomNumber }")
	public void setInitialShapeSeed(double initialShapeSeed) {
		this.initialShapeSeed = initialShapeSeed;
	}

	public double getInitialShapeSeed() {
		return initialShapeSeed;
	}
}
```

**Kotlin**

```kotlin
class ShapeGuess {

	@set:Value("#{ numberGuess.randomNumber }")
	var initialShapeSeed: Double = 0.0
}
```

**Xml**

```xml
<bean id="shapeGuess" class="org.springframework.docs.core.expressions.expressionsbeandef.ShapeGuess">
	<property name="initialShapeSeed" value="#{ numberGuess.randomNumber }"/>
</bean>
```
