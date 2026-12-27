# Khai báo một Aspect (Declaring an Aspect)

> Nguồn: [Declaring an Aspect](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/at-aspectj.html) (Spring Framework 7.1.0)

Khi hỗ trợ @AspectJ đã được bật, mọi bean được định nghĩa trong application context có class là một aspect @AspectJ (có annotation `@Aspect`) đều được Spring tự động phát hiện và dùng để cấu hình Spring AOP. Hai ví dụ tiếp theo cho thấy các bước tối thiểu cần thiết cho một aspect không mấy hữu ích.

Ví dụ đầu tiên cho thấy một bean definition thông thường trong application context, trỏ tới một bean class được chú thích bằng `@Aspect`:

**Java**

```java
public class ApplicationConfiguration {

	@Bean
	public NotVeryUsefulAspect myAspect() {
		NotVeryUsefulAspect myAspect = new NotVeryUsefulAspect();
		// Configure properties of the aspect here
		return myAspect;
	}
}
```

**Kotlin**

```kotlin
class ApplicationConfiguration {

	@Bean
	fun myAspect() = NotVeryUsefulAspect().apply {
		// Configure properties of the aspect here
	}
}
```

**Xml**

```xml
<bean id="myAspect" class="org.springframework.docs.core.aop.ataspectj.aopataspectj.NotVeryUsefulAspect">
	<!-- configure properties of the aspect here -->
</bean>
```

Ví dụ thứ hai cho thấy định nghĩa class `NotVeryUsefulAspect`, được chú thích bằng `@Aspect`:

**Java**

```java
@Aspect
public class NotVeryUsefulAspect {
}
```

**Kotlin**

```kotlin
@Aspect
class NotVeryUsefulAspect
```

Aspect (class được chú thích bằng `@Aspect`) có thể có method và field, giống như mọi class khác. Chúng cũng có thể chứa các khai báo pointcut, advice và introduction (inter-type).

> **Ghi chú (Note)**
>
> **Tự động phát hiện aspect qua component scanning**
>
> Bạn có thể đăng ký các aspect class như bean thông thường trong cấu hình XML của Spring, qua các method `@Bean` trong class `@Configuration`, hoặc để Spring tự động phát hiện chúng qua classpath scanning — giống như mọi bean do Spring quản lý khác. Tuy nhiên, lưu ý rằng annotation `@Aspect` không đủ để được tự động phát hiện trong classpath. Cho mục đích đó, bạn cần thêm một annotation `@Component` riêng (hoặc, thay vào đó, một stereotype annotation tùy chỉnh đủ điều kiện, theo quy tắc của component scanner của Spring).

> **Ghi chú (Note)**
>
> **Advise aspect bằng các aspect khác?**
>
> Trong Spring AOP, bản thân các aspect không thể là đích của advice từ các aspect khác. Annotation `@Aspect` trên một class đánh dấu nó là một aspect và do đó loại nó khỏi auto-proxying.
