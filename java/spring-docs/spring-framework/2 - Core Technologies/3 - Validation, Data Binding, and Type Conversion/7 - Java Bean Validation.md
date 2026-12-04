# Java Bean Validation

> Nguồn: [Java Bean Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html) (Spring Framework 7.1.0)

Spring Framework hỗ trợ API [Java Bean Validation](https://beanvalidation.org).

<a id="validation-beanvalidation-overview"></a>
## Tổng quan về Bean Validation (Overview of Bean Validation)

Bean Validation cung cấp một cách validation chung cho ứng dụng Java thông qua việc khai báo ràng buộc (constraint) và metadata. Để dùng nó, bạn gắn cho các property của domain model các ràng buộc validation dạng khai báo, rồi runtime sẽ thực thi chúng. Có các ràng buộc có sẵn, và bạn cũng có thể định nghĩa ràng buộc tùy chỉnh của riêng mình.

Xét ví dụ sau, cho thấy một model `PersonForm` đơn giản với hai property:

**Java**

```java
public class PersonForm {
	private String name;
	private int age;
}
```

**Kotlin**

```kotlin
class PersonForm(
		private val name: String,
		private val age: Int
)
```

Bean Validation cho phép bạn khai báo ràng buộc như ví dụ sau:

**Java**

```java
public class PersonForm {

	@NotNull
	@Size(max=64)
	private String name;

	@Min(0)
	private int age;
}
```

**Kotlin**

```kotlin
class PersonForm(
	@get:NotNull @get:Size(max=64)
	private val name: String,
	@get:Min(0)
	private val age: Int
)
```

Một Bean Validation validator sau đó validate các instance của class này dựa trên các ràng buộc đã khai báo. Xem [Bean Validation](https://beanvalidation.org) để có thông tin chung về API. Xem tài liệu [Hibernate Validator](https://hibernate.org/validator/) để biết các ràng buộc cụ thể. Để học cách thiết lập một bean validation provider làm Spring bean, hãy đọc tiếp.

<a id="validation-beanvalidation-spring"></a>
## Cấu hình một Bean Validation Provider (Configuring a Bean Validation Provider)

Spring hỗ trợ đầy đủ API Bean Validation, bao gồm việc khởi động một Bean Validation provider dưới dạng Spring bean. Điều này cho phép bạn tiêm một `jakarta.validation.ValidatorFactory` hoặc `jakarta.validation.Validator` ở bất kỳ đâu cần validation trong ứng dụng.

Bạn có thể dùng `LocalValidatorFactoryBean` để cấu hình một Validator mặc định làm Spring bean, như ví dụ sau:

**Java**

```java
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@Configuration
public class AppConfig {

	@Bean
	public LocalValidatorFactoryBean validator() {
		return new LocalValidatorFactoryBean();
	}
}
```

**XML**

```xml
<bean id="validator"
	class="org.springframework.validation.beanvalidation.LocalValidatorFactoryBean"/>
```

Cấu hình cơ bản trong ví dụ trên kích hoạt bean validation khởi tạo bằng cơ chế khởi động mặc định của nó. Một Bean Validation provider, như Hibernate Validator, được kỳ vọng có mặt trong classpath và được tự động phát hiện.

<a id="validation-beanvalidation-spring-inject"></a>
### Tiêm Jakarta Validator (Inject Jakarta Validator)

`LocalValidatorFactoryBean` implement cả `jakarta.validation.ValidatorFactory` lẫn `jakarta.validation.Validator`, nên bạn có thể tiêm tham chiếu tới cái sau để áp dụng logic validation nếu bạn thích làm việc trực tiếp với API Bean Validation, như ví dụ sau:

**Java**

```java
import jakarta.validation.Validator;

@Service
public class MyService {

	@Autowired
	private Validator validator;
}
```

**Kotlin**

```kotlin
import jakarta.validation.Validator;

@Service
class MyService(@Autowired private val validator: Validator)
```

<a id="validation-beanvalidation-spring-inject-adapter"></a>
### Tiêm Spring Validator (Inject Spring Validator)

Ngoài việc implement `jakarta.validation.Validator`, `LocalValidatorFactoryBean` cũng thích ứng (adapt) với `org.springframework.validation.Validator`, nên bạn có thể tiêm tham chiếu tới cái sau nếu bean của bạn cần API Spring Validation.

Ví dụ:

**Java**

```java
import org.springframework.validation.Validator;

@Service
public class MyService {

	@Autowired
	private Validator validator;
}
```

**Kotlin**

```kotlin
import org.springframework.validation.Validator

@Service
class MyService(@Autowired private val validator: Validator)
```

Khi được dùng như `org.springframework.validation.Validator`, `LocalValidatorFactoryBean` gọi `jakarta.validation.Validator` bên dưới, rồi chuyển các `ConstraintViolation` thành `FieldError`, và đăng ký chúng vào object `Errors` được truyền vào method `validate`.

<a id="validation-beanvalidation-spring-constraints"></a>
### Cấu hình ràng buộc tùy chỉnh (Configure Custom Constraints)

Mỗi ràng buộc bean validation gồm hai phần:

* Một annotation `@Constraint` khai báo ràng buộc và các property có thể cấu hình của nó.
* Một implementation của interface `jakarta.validation.ConstraintValidator` hiện thực hành vi của ràng buộc.

Để liên kết một khai báo với một implementation, mỗi annotation `@Constraint` tham chiếu tới một class implementation `ConstraintValidator` tương ứng. Lúc runtime, một `ConstraintValidatorFactory` khởi tạo implementation được tham chiếu khi gặp annotation ràng buộc trong domain model của bạn.

Mặc định, `LocalValidatorFactoryBean` cấu hình một `SpringConstraintValidatorFactory` dùng Spring để tạo các instance `ConstraintValidator`. Điều này cho phép các `ConstraintValidators` tùy chỉnh của bạn được hưởng lợi từ dependency injection như mọi Spring bean khác.

Ví dụ sau cho thấy một khai báo `@Constraint` tùy chỉnh, theo sau là một implementation `ConstraintValidator` liên quan dùng Spring cho dependency injection:

**Java**

```java
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy=MyConstraintValidator.class)
public @interface MyConstraint {
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = MyConstraintValidator::class)
annotation class MyConstraint
```

**Java**

```java
import jakarta.validation.ConstraintValidator;

public class MyConstraintValidator implements ConstraintValidator {

	@Autowired
	private Foo aDependency;

	// ...
}
```

**Kotlin**

```kotlin
import jakarta.validation.ConstraintValidator

class MyConstraintValidator(private val aDependency: Foo) : ConstraintValidator {

	// ...
}
```

Như ví dụ trên cho thấy, một implementation `ConstraintValidator` có thể có các dependency được `@Autowired` như mọi Spring bean khác.

<a id="validation-beanvalidation-spring-method"></a>
## Method Validation do Spring điều khiển (Spring-driven Method Validation)

Bạn có thể tích hợp tính năng method validation của Bean Validation vào một Spring context thông qua một bean definition `MethodValidationPostProcessor`:

**Java**

```java
@Configuration
public class ApplicationConfiguration {

	@Bean
	public static MethodValidationPostProcessor validationPostProcessor() {
		return new MethodValidationPostProcessor();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class ApplicationConfiguration {

	companion object {

		@Bean
		@JvmStatic
		fun validationPostProcessor() = MethodValidationPostProcessor()
	}
}
```

**Xml**

```xml
<bean class="org.springframework.validation.beanvalidation.MethodValidationPostProcessor"/>
```

Để đủ điều kiện cho method validation do Spring điều khiển, các class đích cần được gắn annotation `@Validated` của Spring, annotation này cũng có thể tùy chọn khai báo các validation group cần dùng. Xem [`MethodValidationPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/validation/beanvalidation/MethodValidationPostProcessor.html) để biết chi tiết thiết lập với Hibernate Validator và các Bean Validation provider.

> **Mẹo (Tip)**
>
> Method validation dựa vào [AOP Proxy](https://docs.spring.io/spring-framework/reference/core/aop/introduction-proxies.html) bao quanh các class đích, hoặc JDK dynamic proxy cho các method trên interface, hoặc CGLIB proxy. Có một số hạn chế khi dùng proxy, một vài trong số đó được mô tả trong [Understanding AOP Proxies](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html#aop-understanding-aop-proxies). Ngoài ra, hãy nhớ luôn dùng method và accessor trên các class được proxy; truy cập field trực tiếp sẽ không hoạt động.

Spring MVC và WebFlux có hỗ trợ sẵn cho cùng cơ chế method validation bên dưới nhưng không cần AOP. Vì vậy, hãy xem phần còn lại của mục này, và xem thêm các mục [Validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) và [Error Responses](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html) của Spring MVC, cùng các mục [Validation](https://docs.spring.io/spring-framework/reference/web/webflux/controller/ann-validation.html) và [Error Responses](https://docs.spring.io/spring-framework/reference/web/webflux/ann-rest-exceptions.html) của WebFlux.

<a id="validation-beanvalidation-spring-method-exceptions"></a>
### Exception của Method Validation (Method Validation Exceptions)

Mặc định, `jakarta.validation.ConstraintViolationException` được ném ra kèm tập các `ConstraintViolation` do `jakarta.validation.Validator` trả về. Thay vào đó, bạn có thể cho ném `MethodValidationException`, với các `ConstraintViolation` được chuyển thành lỗi `MessageSourceResolvable`. Để bật, hãy đặt cờ sau:

**Java**

```java
@Configuration
public class ApplicationConfiguration {

	@Bean
	public static MethodValidationPostProcessor validationPostProcessor() {
		MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
		processor.setAdaptConstraintViolations(true);
		return processor;
	}
}
```

**Kotlin**

```kotlin
@Configuration
class ApplicationConfiguration {

	companion object {

		@Bean
		@JvmStatic
		fun validationPostProcessor() = MethodValidationPostProcessor().apply {
			setAdaptConstraintViolations(true)
		}
	}
}
```

**Xml**

```xml
<bean class="org.springframework.validation.beanvalidation.MethodValidationPostProcessor">
	<property name="adaptConstraintViolations" value="true"/>
</bean>
```

`MethodValidationException` chứa một danh sách `ParameterValidationResult`, nhóm lỗi theo tham số method, và mỗi kết quả để lộ một `MethodParameter`, giá trị đối số, và một danh sách lỗi `MessageSourceResolvable` được chuyển từ các `ConstraintViolation`. Với các tham số method `@Valid` có vi phạm lan truyền (cascaded) trên field và property, `ParameterValidationResult` là `ParameterErrors`, vốn implement `org.springframework.validation.Errors` và để lộ lỗi validation dưới dạng `FieldError`.

<a id="validation-beanvalidation-spring-method-i18n"></a>
### Tùy chỉnh lỗi Validation (Customizing Validation Errors)

Các lỗi `MessageSourceResolvable` đã được chuyển đổi có thể được biến thành thông báo lỗi để hiển thị cho người dùng thông qua `MessageSource` đã cấu hình, với các resource bundle đặc thù theo locale và ngôn ngữ. Phần này đưa ra một ví dụ minh họa.

Cho các khai báo class sau:

**Java**

```java
record Person(@Size(min = 1, max = 10) String name) {
}

@Validated
public class MyService {

	void addStudent(@Valid Person person, @Max(2) int degrees) {
		// ...
	}
}
```

**Kotlin**

```kotlin
@JvmRecord
internal data class Person(@Size(min = 1, max = 10) val name: String)

@Validated
class MyService {

	fun addStudent(person: @Valid Person?, degrees: @Max(2) Int) {
		// ...
	}
}
```

Một `ConstraintViolation` trên `Person.name()` được chuyển thành một `FieldError` với:

* Các mã lỗi `"Size.person.name"`, `"Size.name"`, `"Size.java.lang.String"` và `"Size"`
* Các đối số message `"name"`, `10` và `1` (tên field và các thuộc tính ràng buộc)
* Message mặc định "size must be between 1 and 10"

Để tùy chỉnh message mặc định, bạn có thể thêm property vào các resource bundle của [MessageSource](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-messagesource), dùng bất kỳ mã lỗi và đối số message nào ở trên. Cũng lưu ý rằng đối số message `"name"` bản thân là một `MessageSourceResolvable` với các mã lỗi `"person.name"` và `"name"`, và cũng có thể được tùy chỉnh. Ví dụ:

**Properties**

```properties
Size.person.name=Please, provide a {0} that is between {2} and {1} characters long
person.name=username
```

Một `ConstraintViolation` trên tham số method `degrees` được chuyển thành một `MessageSourceResolvable` với:

* Các mã lỗi `"Max.myService#addStudent.degrees"`, `"Max.degrees"`, `"Max.int"`, `"Max"`
* Các đối số message "degrees" và 2 (tên field và thuộc tính ràng buộc)
* Message mặc định "must be less than or equal to 2"

Để tùy chỉnh message mặc định ở trên, bạn có thể thêm một property như:

**Properties**

```properties
Max.degrees=You cannot provide more than {1} {0}
```

<a id="validation-beanvalidation-spring-other"></a>
### Các tùy chọn cấu hình bổ sung (Additional Configuration Options)

Cấu hình `LocalValidatorFactoryBean` mặc định đủ dùng cho hầu hết trường hợp. Có một số tùy chọn cấu hình cho các thành phần Bean Validation khác nhau, từ message interpolation (nội suy thông báo) tới traversal resolution. Xem javadoc của [`LocalValidatorFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/validation/beanvalidation/LocalValidatorFactoryBean.html) để biết thêm về các tùy chọn này.

<a id="validation-binder"></a>
## Cấu hình một `DataBinder` (Configuring a `DataBinder`)

Bạn có thể cấu hình một instance `DataBinder` với một `Validator`. Sau khi cấu hình, bạn có thể gọi `Validator` bằng cách gọi `binder.validate()`. Mọi `Errors` validation được tự động thêm vào `BindingResult` của binder.

Ví dụ sau cho thấy cách dùng một `DataBinder` bằng code để gọi logic validation sau khi binding vào một object đích:

**Java**

```java
Foo target = new Foo();
DataBinder binder = new DataBinder(target);
binder.setValidator(new FooValidator());

// bind to the target object
binder.bind(propertyValues);

// validate the target object
binder.validate();

// get BindingResult that includes any validation errors
BindingResult results = binder.getBindingResult();
```

**Kotlin**

```kotlin
val target = Foo()
val binder = DataBinder(target)
binder.validator = FooValidator()

// bind to the target object
binder.bind(propertyValues)

// validate the target object
binder.validate()

// get BindingResult that includes any validation errors
val results = binder.bindingResult
```

Bạn cũng có thể cấu hình một `DataBinder` với nhiều instance `Validator` thông qua `dataBinder.addValidators` và `dataBinder.replaceValidators`. Điều này hữu ích khi kết hợp bean validation cấu hình toàn cục với một `Validator` của Spring được cấu hình cục bộ trên một instance DataBinder. Xem [Spring MVC Validation Configuration](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-config/validation.html).

<a id="validation-mvc"></a>
## Validation trong Spring MVC (Spring MVC Validation)

Xem [Validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-config/validation.html) trong chương Spring MVC.
