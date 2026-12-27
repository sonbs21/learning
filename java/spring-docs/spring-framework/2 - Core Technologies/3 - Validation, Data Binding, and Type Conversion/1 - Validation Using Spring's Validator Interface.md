# Validation dùng interface Validator của Spring (Validation Using Spring's Validator Interface)

> Nguồn: [Validation Using Spring's Validator Interface](https://docs.spring.io/spring-framework/reference/core/validation/validator.html) (Spring Framework 7.1.0)

Spring có một interface `Validator` mà bạn có thể dùng để validate object. Interface `Validator` hoạt động bằng cách dùng một object `Errors`, để trong lúc validate, các validator có thể báo cáo lỗi validation vào object `Errors`.

Xét ví dụ sau về một data object nhỏ:

**Java**

```java
public class Person {

	private String name;
	private int age;

	// the usual getters and setters...
}
```

**Kotlin**

```kotlin
class Person(val name: String, val age: Int)
```

Ví dụ tiếp theo cung cấp hành vi validation cho class `Person` bằng cách implement hai method sau của interface `org.springframework.validation.Validator`:

* `supports(Class)`: `Validator` này có thể validate instance của `Class` được cung cấp hay không?
* `validate(Object, org.springframework.validation.Errors)`: Validate object được cho và, nếu có lỗi validation, đăng ký các lỗi đó vào object `Errors` được cho.

Implement một `Validator` khá đơn giản, đặc biệt khi bạn biết đến class helper `ValidationUtils` mà Spring Framework cũng cung cấp. Ví dụ sau implement `Validator` cho các instance `Person`:

**Java**

```java
public class PersonValidator implements Validator {

	/**
	 * This Validator validates only Person instances
	 */
	public boolean supports(Class clazz) {
		return Person.class.equals(clazz);
	}

	public void validate(Object obj, Errors e) {
		ValidationUtils.rejectIfEmpty(e, "name", "name.empty");
		Person p = (Person) obj;
		if (p.getAge() < 0) {
			e.rejectValue("age", "negativevalue");
		} else if (p.getAge() > 110) {
			e.rejectValue("age", "too.darn.old");
		}
	}
}
```

**Kotlin**

```kotlin
class PersonValidator : Validator {

	/**
	 * This Validator validates only Person instances
	 */
	override fun supports(clazz: Class<*>): Boolean {
		return Person::class.java == clazz
	}

	override fun validate(obj: Any, e: Errors) {
		ValidationUtils.rejectIfEmpty(e, "name", "name.empty")
		val p = obj as Person
		if (p.age < 0) {
			e.rejectValue("age", "negativevalue")
		} else if (p.age > 110) {
			e.rejectValue("age", "too.darn.old")
		}
	}
}
```

Method `static` `rejectIfEmpty(..)` trên class `ValidationUtils` được dùng để từ chối (reject) property `name` nếu nó là `null` hoặc chuỗi rỗng. Hãy xem javadoc của [`ValidationUtils`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/validation/ValidationUtils.html) để biết nó cung cấp những chức năng gì ngoài ví dụ ở trên.

Dù hoàn toàn có thể implement một class `Validator` duy nhất để validate từng object lồng nhau trong một object phức tạp, có thể tốt hơn nếu đóng gói logic validation cho mỗi class object lồng nhau trong implementation `Validator` riêng của nó. Một ví dụ đơn giản về object "phức tạp" là một `Customer` gồm hai property `String` (tên và họ) và một object `Address` phức tạp. Các object `Address` có thể được dùng độc lập với object `Customer`, nên một `AddressValidator` riêng đã được implement. Nếu bạn muốn `CustomerValidator` tái sử dụng logic chứa trong class `AddressValidator` mà không phải copy-paste, bạn có thể tiêm dependency hoặc khởi tạo một `AddressValidator` bên trong `CustomerValidator`, như ví dụ sau:

**Java**

```java
public class CustomerValidator implements Validator {

	private final Validator addressValidator;

	public CustomerValidator(Validator addressValidator) {
		if (addressValidator == null) {
			throw new IllegalArgumentException("The supplied [Validator] is " +
				"required and must not be null.");
		}
		if (!addressValidator.supports(Address.class)) {
			throw new IllegalArgumentException("The supplied [Validator] must " +
				"support the validation of [Address] instances.");
		}
		this.addressValidator = addressValidator;
	}

	/**
	 * This Validator validates Customer instances, and any subclasses of Customer too
	 */
	public boolean supports(Class clazz) {
		return Customer.class.isAssignableFrom(clazz);
	}

	public void validate(Object target, Errors errors) {
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "firstName", "field.required");
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "surname", "field.required");
		Customer customer = (Customer) target;
		try {
			errors.pushNestedPath("address");
			ValidationUtils.invokeValidator(this.addressValidator, customer.getAddress(), errors);
		} finally {
			errors.popNestedPath();
		}
	}
}
```

**Kotlin**

```kotlin
class CustomerValidator(private val addressValidator: Validator) : Validator {

	init {
		if (addressValidator == null) {
			throw IllegalArgumentException("The supplied [Validator] is required and must not be null.")
		}
		if (!addressValidator.supports(Address::class.java)) {
			throw IllegalArgumentException("The supplied [Validator] must support the validation of [Address] instances.")
		}
	}

	/*
	* This Validator validates Customer instances, and any subclasses of Customer too
	*/
	override fun supports(clazz: Class<>): Boolean {
		return Customer::class.java.isAssignableFrom(clazz)
	}

	override fun validate(target: Any, errors: Errors) {
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "firstName", "field.required")
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "surname", "field.required")
		val customer = target as Customer
		try {
			errors.pushNestedPath("address")
			ValidationUtils.invokeValidator(this.addressValidator, customer.address, errors)
		} finally {
			errors.popNestedPath()
		}
	}
}
```

Lỗi validation được báo cáo vào object `Errors` được truyền cho validator. Trong trường hợp Spring Web MVC, bạn có thể dùng tag `<spring:bind/>` để xem các thông báo lỗi, nhưng bạn cũng có thể tự kiểm tra object `Errors`. Thông tin thêm về các method mà nó cung cấp có trong [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/validation/Errors.html).

Validator cũng có thể được gọi cục bộ để validate ngay một object cho trước, không liên quan tới quá trình binding. Kể từ 6.1, việc này đã được đơn giản hóa nhờ method mới `Validator.validateObject(Object)`, hiện có sẵn theo mặc định, trả về một biểu diễn `Errors` đơn giản có thể kiểm tra: thường là gọi `hasErrors()` hoặc method mới `failOnError` để biến thông báo tóm tắt lỗi thành một exception (ví dụ, `validator.validateObject(myObject).failOnError(IllegalArgumentException::new)`).
