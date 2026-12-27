# Một ví dụ AOP (An AOP Example)

> Nguồn: [An AOP Example](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/example.html) (Spring Framework 7.1.0)

Giờ bạn đã thấy cách mọi thành phần hoạt động, ta có thể ghép chúng lại để làm điều gì đó hữu ích.

Việc thực thi các business service đôi khi có thể thất bại do vấn đề tương tranh (concurrency) (ví dụ, bên thua trong một deadlock). Nếu thao tác được thử lại, nhiều khả năng nó sẽ thành công ở lần thử tiếp theo. Với những business service mà việc thử lại trong điều kiện như vậy là phù hợp (các thao tác idempotent không cần quay lại người dùng để giải quyết xung đột), ta muốn thử lại thao tác một cách trong suốt để client không thấy `PessimisticLockingFailureException`. Đây là một yêu cầu rõ ràng cắt ngang nhiều service trong tầng service, và do đó rất lý tưởng để hiện thực qua một aspect.

Vì muốn thử lại thao tác, ta cần dùng around advice để có thể gọi `proceed` nhiều lần. Đoạn sau cho thấy bản hiện thực aspect cơ bản:

**Java**

```java
@Aspect
public class ConcurrentOperationExecutor implements Ordered {

	private static final int DEFAULT_MAX_RETRIES = 2;

	private int maxRetries = DEFAULT_MAX_RETRIES;
	private int order = 1;

	public void setMaxRetries(int maxRetries) {
		this.maxRetries = maxRetries;
	}

	public int getOrder() {
		return this.order;
	}

	public void setOrder(int order) {
		this.order = order;
	}

	@Around("com.xyz.CommonPointcuts.businessService()")
	public Object doConcurrentOperation(ProceedingJoinPoint pjp) throws Throwable {
		int numAttempts = 0;
		PessimisticLockingFailureException lockFailureException;
		do {
			numAttempts++;
			try {
				return pjp.proceed();
			}
			catch(PessimisticLockingFailureException ex) {
				lockFailureException = ex;
			}
		} while(numAttempts <= this.maxRetries);
		throw lockFailureException;
	}
}
```

**Kotlin**

```kotlin
@Aspect
class ConcurrentOperationExecutor : Ordered {

	companion object {
		private const val DEFAULT_MAX_RETRIES = 2
	}

	var maxRetries = DEFAULT_MAX_RETRIES

	private var order = 1

	override fun getOrder(): Int {
		return this.order
	}

	fun setOrder(order: Int) {
		this.order = order
	}

	@Around("com.xyz.CommonPointcuts.businessService()")
	fun doConcurrentOperation(pjp: ProceedingJoinPoint): Any {
		var numAttempts = 0
		var lockFailureException: PessimisticLockingFailureException?
		do {
			numAttempts++
			try {
				return pjp.proceed()
			} catch (ex: PessimisticLockingFailureException) {
				lockFailureException = ex
			}
		} while (numAttempts <= this.maxRetries)
		throw lockFailureException
	}
```

`@Around("com.xyz.CommonPointcuts.businessService()")` tham chiếu tới named pointcut `businessService` được định nghĩa trong [Chia sẻ định nghĩa Named Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts).

Lưu ý rằng aspect implement interface `Ordered` để ta có thể đặt độ ưu tiên của aspect cao hơn transaction advice (ta muốn có một transaction mới mỗi lần thử lại). Các property `maxRetries` và `order` đều được Spring cấu hình. Hành động chính diễn ra trong around advice `doConcurrentOperation`. Lưu ý rằng, tạm thời, ta áp dụng logic thử lại cho mỗi `businessService`. Ta thử tiến hành, và nếu thất bại với `PessimisticLockingFailureException`, ta thử lại, trừ khi đã dùng hết số lần thử lại.

Cấu hình Spring tương ứng như sau:

**Java**

```java
@Configuration
@EnableAspectJAutoProxy
public class ApplicationConfiguration {

	@Bean
	public ConcurrentOperationExecutor concurrentOperationExecutor() {
		ConcurrentOperationExecutor executor = new ConcurrentOperationExecutor();
		executor.setMaxRetries(3);
		executor.setOrder(100);
		return executor;

	}
}
```

**Kotlin**

```kotlin
@Configuration
@EnableAspectJAutoProxy
class ApplicationConfiguration {

	@Bean
	fun concurrentOperationExecutor() = ConcurrentOperationExecutor().apply {
		maxRetries = 3
		order = 100
	}
}
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xmlns:aop="http://www.springframework.org/schema/aop"
	   xsi:schemaLocation="http://www.springframework.org/schema/beans
			https://www.springframework.org/schema/beans/spring-beans.xsd
			http://www.springframework.org/schema/aop
			https://www.springframework.org/schema/aop/spring-aop.xsd">

	<aop:aspectj-autoproxy />

	<bean id="concurrentOperationExecutor"
		  class="com.xyz.service.impl.ConcurrentOperationExecutor">
		<property name="maxRetries" value="3"/>
		<property name="order" value="100"/>
	</bean>

</beans>
```

Để tinh chỉnh aspect sao cho nó chỉ thử lại các thao tác idempotent, ta có thể định nghĩa annotation `Idempotent` sau:

**Java**

```java
@Retention(RetentionPolicy.RUNTIME)
// marker annotation
public @interface Idempotent {
}
```

**Kotlin**

```kotlin
@Retention(AnnotationRetention.RUNTIME)
// marker annotation
annotation class Idempotent
```

Sau đó ta có thể dùng annotation này để chú thích bản hiện thực các thao tác service. Thay đổi đối với aspect để chỉ thử lại các thao tác idempotent là tinh chỉnh biểu thức pointcut sao cho chỉ các thao tác `@Idempotent` khớp, như sau:

**Java**

```java
@Around("execution(* com.xyz..service.*.*(..)) && " +
		"@annotation(com.xyz.service.Idempotent)")
public Object doConcurrentOperation(ProceedingJoinPoint pjp) throws Throwable {
	// ...
	return pjp.proceed(pjp.getArgs());
}
```

**Kotlin**

```kotlin
@Around("execution(* com.xyz..service.*.*(..)) && " +
		"@annotation(com.xyz.service.Idempotent)")
fun doConcurrentOperation(pjp: ProceedingJoinPoint): Any? {
	// ...
	return pjp.proceed(pjp.args)
}
```
