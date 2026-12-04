# Khai báo Advice (Declaring Advice)

> Nguồn: [Declaring Advice](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/advice.html) (Spring Framework 7.1.0)

Advice được gắn với một biểu thức pointcut và chạy trước, sau, hoặc bao quanh việc thực thi các method khớp với pointcut. Biểu thức pointcut có thể là một pointcut inline hoặc một tham chiếu tới một [named pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts).

<a id="aop-advice-before"></a>
## Before Advice

Bạn có thể khai báo before advice trong một aspect bằng annotation `@Before`.

Ví dụ sau dùng một biểu thức pointcut inline.

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class BeforeExample {

	@Before("execution(* com.xyz.dao.*.*(..))")
	public void doAccessCheck() {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before

@Aspect
class BeforeExample {

	@Before("execution(* com.xyz.dao.*.*(..))")
	fun doAccessCheck() {
		// ...
	}
}
```

Nếu dùng một [named pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts), ta có thể viết lại ví dụ trên như sau:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class BeforeExample {

	@Before("com.xyz.CommonPointcuts.dataAccessOperation()")
	public void doAccessCheck() {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before

@Aspect
class BeforeExample {

	@Before("com.xyz.CommonPointcuts.dataAccessOperation()")
	fun doAccessCheck() {
		// ...
	}
}
```

<a id="aop-advice-after-returning"></a>
## After Returning Advice

After returning advice chạy khi việc thực thi một method khớp trả về bình thường. Bạn có thể khai báo nó bằng annotation `@AfterReturning`.

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterReturning;

@Aspect
public class AfterReturningExample {

	@AfterReturning("execution(* com.xyz.dao.*.*(..))")
	public void doAccessCheck() {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.AfterReturning

@Aspect
class AfterReturningExample {

	@AfterReturning("execution(* com.xyz.dao.*.*(..))")
	fun doAccessCheck() {
		// ...
	}
}
```

> **Ghi chú (Note)**
>
> Bạn có thể có nhiều khai báo advice (và cả các thành viên khác), tất cả trong cùng một aspect. Chúng tôi chỉ hiển thị một khai báo advice trong các ví dụ này để tập trung vào tác dụng của từng loại.

Đôi khi, bạn cần truy cập trong thân advice tới giá trị thực tế được trả về. Bạn có thể dùng dạng `@AfterReturning` binding giá trị trả về để có quyền truy cập đó, như ví dụ sau:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterReturning;

@Aspect
public class AfterReturningExample {

	@AfterReturning(
		pointcut="execution(* com.xyz.dao.*.*(..))",
		returning="retVal")
	public void doAccessCheck(Object retVal) {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.AfterReturning

@Aspect
class AfterReturningExample {

	@AfterReturning(
		pointcut = "execution(* com.xyz.dao.*.*(..))",
		returning = "retVal")
	fun doAccessCheck(retVal: Any?) {
		// ...
	}
}
```

Tên dùng trong thuộc tính `returning` phải trùng với tên của một tham số trong method advice. Khi việc thực thi method trả về, giá trị trả về được truyền tới method advice dưới dạng giá trị đối số tương ứng. Mệnh đề `returning` cũng giới hạn việc khớp chỉ vào những lần thực thi method trả về giá trị thuộc kiểu được chỉ định (trong trường hợp này là `Object`, khớp với mọi giá trị trả về).

Lưu ý rằng không thể trả về một tham chiếu hoàn toàn khác khi dùng after returning advice.

<a id="aop-advice-after-throwing"></a>
## After Throwing Advice

After throwing advice chạy khi việc thực thi một method khớp kết thúc bằng việc ném exception. Bạn có thể khai báo nó bằng annotation `@AfterThrowing`, như ví dụ sau:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterThrowing;

@Aspect
public class AfterThrowingExample {

	@AfterThrowing("execution(* com.xyz.dao.*.*(..))")
	public void doRecoveryActions() {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.AfterThrowing

@Aspect
class AfterThrowingExample {

	@AfterThrowing("execution(* com.xyz.dao.*.*(..))")
	fun doRecoveryActions() {
		// ...
	}
}
```

Thường thì bạn muốn advice chỉ chạy khi exception thuộc một kiểu nhất định bị ném ra, và bạn cũng thường cần truy cập exception bị ném trong thân advice. Bạn có thể dùng thuộc tính `throwing` để vừa giới hạn việc khớp (nếu muốn — ngược lại hãy dùng `Throwable` làm kiểu exception) vừa binding exception bị ném vào một tham số advice. Ví dụ sau cho thấy cách làm:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterThrowing;

@Aspect
public class AfterThrowingExample {

	@AfterThrowing(
		pointcut="execution(* com.xyz.dao.*.*(..))",
		throwing="ex")
	public void doRecoveryActions(DataAccessException ex) {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.AfterThrowing

@Aspect
class AfterThrowingExample {

	@AfterThrowing(
		pointcut = "execution(* com.xyz.dao.*.*(..))",
		throwing = "ex")
	fun doRecoveryActions(ex: DataAccessException) {
		// ...
	}
}
```

Tên dùng trong thuộc tính `throwing` phải trùng với tên của một tham số trong method advice. Khi việc thực thi method kết thúc bằng việc ném exception, exception được truyền tới method advice dưới dạng giá trị đối số tương ứng. Mệnh đề `throwing` cũng giới hạn việc khớp chỉ vào những lần thực thi method ném exception thuộc kiểu được chỉ định (trong trường hợp này là `DataAccessException`).

> **Ghi chú (Note)**
>
> Lưu ý rằng `@AfterThrowing` không biểu thị một callback xử lý exception chung. Cụ thể, một method advice `@AfterThrowing` chỉ được cho là nhận exception từ chính join point (method đích do người dùng khai báo) chứ không phải từ một method `@After`/`@AfterReturning` đi kèm.

<a id="aop-advice-after-finally"></a>
## After (Finally) Advice

After (finally) advice chạy khi việc thực thi một method khớp kết thúc. Nó được khai báo bằng annotation `@After`. After advice phải sẵn sàng xử lý cả điều kiện trả về bình thường lẫn trả về do exception. Nó thường được dùng để giải phóng tài nguyên và các mục đích tương tự. Ví dụ sau cho thấy cách dùng after finally advice:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.After;

@Aspect
public class AfterFinallyExample {

	@After("execution(* com.xyz.dao.*.*(..))")
	public void doReleaseLock() {
		// ...
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.After

@Aspect
class AfterFinallyExample {

	@After("execution(* com.xyz.dao.*.*(..))")
	fun doReleaseLock() {
		// ...
	}
}
```

> **Ghi chú (Note)**
>
> Lưu ý rằng advice `@After` trong AspectJ được định nghĩa là "after finally advice", tương tự khối finally trong câu lệnh try-catch. Nó sẽ được gọi cho mọi kết quả, dù trả về bình thường hay exception bị ném từ join point (method đích do người dùng khai báo), trái với `@AfterReturning` chỉ áp dụng cho các lần trả về bình thường thành công.

<a id="aop-ataspectj-around-advice"></a>
## Around Advice

Loại advice cuối cùng là around advice. Around advice chạy "bao quanh" việc thực thi của một method khớp. Nó có cơ hội làm việc cả trước và sau khi method chạy, và quyết định khi nào, như thế nào, và thậm chí có cho method thực sự chạy hay không. Around advice thường được dùng nếu bạn cần chia sẻ trạng thái trước và sau khi thực thi method theo cách thread-safe – ví dụ, bắt đầu và dừng một bộ đếm thời gian.

> **Mẹo (Tip)**
>
> Luôn dùng dạng advice ít mạnh nhất đáp ứng được yêu cầu của bạn.
>
> Ví dụ, đừng dùng around advice nếu before advice là đủ cho nhu cầu của bạn.

Around advice được khai báo bằng cách chú thích một method bằng annotation `@Around`. Method nên khai báo `Object` làm kiểu trả về, và tham số đầu tiên của method phải có kiểu `ProceedingJoinPoint`. Trong thân method advice, bạn phải gọi `proceed()` trên `ProceedingJoinPoint` để method bên dưới được chạy. Gọi `proceed()` không có đối số sẽ khiến các đối số gốc của bên gọi được cung cấp cho method bên dưới khi nó được gọi. Với các trường hợp sử dụng nâng cao, có một biến thể nạp chồng của method `proceed()` nhận một mảng đối số (`Object[]`). Các giá trị trong mảng sẽ được dùng làm đối số cho method bên dưới khi nó được gọi.

> **Ghi chú (Note)**
>
> Hành vi của `proceed` khi được gọi với `Object[]` hơi khác so với hành vi của `proceed` cho around advice được biên dịch bởi AspectJ compiler. Với around advice viết bằng ngôn ngữ AspectJ truyền thống, số lượng đối số truyền cho `proceed` phải khớp với số lượng đối số truyền cho around advice (không phải số lượng đối số mà join point bên dưới nhận), và giá trị truyền cho proceed ở một vị trí đối số nhất định sẽ thay thế giá trị gốc tại join point cho thực thể mà giá trị đó được binding (đừng lo nếu điều này chưa có ý nghĩa với bạn lúc này).
>
> Cách tiếp cận của Spring đơn giản hơn và phù hợp hơn với ngữ nghĩa dựa trên proxy, chỉ-thực-thi của nó. Bạn chỉ cần lưu ý sự khác biệt này nếu bạn biên dịch các aspect `@AspectJ` viết cho Spring và dùng `proceed` có đối số với AspectJ compiler và weaver. Có một cách viết các aspect như vậy tương thích 100% với cả Spring AOP và AspectJ, và điều này được thảo luận trong [mục tiếp theo về tham số advice](#aop-ataspectj-advice-proceeding-with-the-call).

Giá trị mà around advice trả về là giá trị trả về mà bên gọi method nhận được. Ví dụ, một aspect caching đơn giản có thể trả về giá trị từ cache nếu có, hoặc gọi `proceed()` (và trả về giá trị đó) nếu không có. Lưu ý rằng `proceed` có thể được gọi một lần, nhiều lần, hoặc không lần nào trong thân around advice. Tất cả đều hợp lệ.

> **Cảnh báo (Warning)**
>
> Nếu bạn khai báo kiểu trả về của method around advice là `void`, `null` sẽ luôn được trả về cho bên gọi, thực chất bỏ qua kết quả của mọi lời gọi `proceed()`. Vì vậy, khuyến nghị method around advice khai báo kiểu trả về `Object`. Method advice thường nên trả về giá trị trả về từ lời gọi `proceed()`, ngay cả khi method bên dưới có kiểu trả về `void`. Tuy nhiên, advice có thể tùy chọn trả về một giá trị được cache, một giá trị được bọc, hoặc giá trị khác tùy trường hợp sử dụng.

Ví dụ sau cho thấy cách dùng around advice:

**Java**

```java
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.ProceedingJoinPoint;

@Aspect
public class AroundExample {

	@Around("execution(* com.xyz..service.*.*(..))")
	public Object doBasicProfiling(ProceedingJoinPoint pjp) throws Throwable {
		// start stopwatch
		Object retVal = pjp.proceed();
		// stop stopwatch
		return retVal;
	}
}
```

**Kotlin**

```kotlin
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.ProceedingJoinPoint

@Aspect
class AroundExample {

	@Around("execution(* com.xyz..service.*.*(..))")
	fun doBasicProfiling(pjp: ProceedingJoinPoint): Any? {
		// start stopwatch
		val retVal = pjp.proceed()
		// stop stopwatch
		return retVal
	}
}
```

<a id="aop-ataspectj-advice-params"></a>
## Tham số của Advice (Advice Parameters)

Spring cung cấp advice có kiểu đầy đủ, nghĩa là bạn khai báo các tham số cần thiết trong chữ ký advice (như đã thấy ở các ví dụ returning và throwing) thay vì lúc nào cũng làm việc với mảng `Object[]`. Ta sẽ xem cách làm cho đối số và các giá trị ngữ cảnh khác khả dụng trong thân advice ở phần sau của mục này. Trước hết, ta xem cách viết advice tổng quát có thể tìm hiểu về method mà advice đang advise.

<a id="aop-ataspectj-advice-params-the-joinpoint"></a>
### Truy cập `JoinPoint` hiện tại (Access to the Current `JoinPoint`)

Bất kỳ method advice nào cũng có thể khai báo, làm tham số đầu tiên, một tham số kiểu `org.aspectj.lang.JoinPoint`. Lưu ý rằng around advice bắt buộc khai báo tham số đầu tiên kiểu `ProceedingJoinPoint`, là một subclass của `JoinPoint`.

Interface `JoinPoint` cung cấp một số method hữu ích:

* `getArgs()`: Trả về các đối số của method.
* `getThis()`: Trả về proxy object.
* `getTarget()`: Trả về object đích.
* `getSignature()`: Trả về mô tả của method đang được advise.
* `toString()`: In ra mô tả hữu ích về method đang được advise.

Xem [javadoc](https://www.eclipse.org/aspectj/doc/released/runtime-api/org/aspectj/lang/JoinPoint.html) để biết thêm chi tiết.

<a id="aop-ataspectj-advice-params-passing"></a>
### Truyền tham số cho Advice (Passing Parameters to Advice)

Ta đã thấy cách binding giá trị trả về hoặc giá trị exception (dùng after returning và after throwing advice). Để làm cho giá trị đối số khả dụng trong thân advice, bạn có thể dùng dạng binding của `args`. Nếu bạn dùng tên tham số thay cho tên kiểu trong biểu thức `args`, giá trị của đối số tương ứng được truyền làm giá trị tham số khi advice được gọi. Một ví dụ sẽ làm rõ hơn. Giả sử bạn muốn advise việc thực thi các thao tác DAO nhận một object `Account` làm tham số đầu tiên, và bạn cần truy cập account trong thân advice. Bạn có thể viết như sau:

**Java**

```java
@Before("execution(* com.xyz.dao.*.*(..)) && args(account,..)")
public void validateAccount(Account account) {
	// ...
}
```

**Kotlin**

```kotlin
@Before("execution(* com.xyz.dao.*.*(..)) && args(account,..)")
fun validateAccount(account: Account) {
	// ...
}
```

Phần `args(account,..)` của biểu thức pointcut phục vụ hai mục đích. Thứ nhất, nó giới hạn việc khớp chỉ vào những lần thực thi method mà method nhận ít nhất một tham số, và đối số truyền cho tham số đó là một instance của `Account`. Thứ hai, nó làm cho object `Account` thực tế khả dụng cho advice thông qua tham số `account`.

Một cách viết khác là khai báo một pointcut "cung cấp" giá trị object `Account` khi nó khớp với một join point, rồi tham chiếu tới named pointcut đó từ advice. Nó sẽ trông như sau:

**Java**

```java
@Pointcut("execution(* com.xyz.dao.*.*(..)) && args(account,..)")
private void accountDataAccessOperation(Account account) {}

@Before("accountDataAccessOperation(account)")
public void validateAccount(Account account) {
	// ...
}
```

**Kotlin**

```kotlin
@Pointcut("execution(* com.xyz.dao.*.*(..)) && args(account,..)")
private fun accountDataAccessOperation(account: Account) {
}

@Before("accountDataAccessOperation(account)")
fun validateAccount(account: Account) {
	// ...
}
```

Xem AspectJ programming guide để biết thêm chi tiết.

Proxy object (`this`), object đích (`target`), và các annotation (`@within`, `@target`, `@annotation` và `@args`) đều có thể được binding theo cách tương tự. Nhóm ví dụ tiếp theo cho thấy cách khớp việc thực thi các method được chú thích bằng annotation `@Auditable` và trích xuất mã audit:

Đoạn sau cho thấy định nghĩa của annotation `@Auditable`:

**Java**

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {
	AuditCode value();
}
```

**Kotlin**

```kotlin
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Auditable(val value: AuditCode)
```

Đoạn sau cho thấy advice khớp với việc thực thi các method `@Auditable`:

**Java**

```java
@Before("com.xyz.Pointcuts.publicMethod() && @annotation(auditable)") (1)
public void audit(Auditable auditable) {
	AuditCode code = auditable.value();
	// ...
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).

**Kotlin**

```kotlin
@Before("com.xyz.Pointcuts.publicMethod() && @annotation(auditable)") (1)
fun audit(auditable: Auditable) {
	val code = auditable.value()
	// ...
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).

<a id="aop-ataspectj-advice-params-generics"></a>
### Tham số Advice và Generic (Advice Parameters and Generics)

Spring AOP có thể xử lý generic dùng trong khai báo class và tham số method. Giả sử bạn có một kiểu generic như sau:

**Java**

```java
public interface Sample<T> {
	void sampleGenericMethod(T param);
	void sampleGenericCollectionMethod(Collection<T> param);
}
```

**Kotlin**

```kotlin
interface Sample<T> {
	fun sampleGenericMethod(param: T)
	fun sampleGenericCollectionMethod(param: Collection<T>)
}
```

Bạn có thể giới hạn việc chặn các kiểu method vào một số kiểu tham số nhất định bằng cách gắn tham số advice với kiểu tham số mà bạn muốn chặn method:

**Java**

```java
@Before("execution(* ..Sample+.sampleGenericMethod(*)) && args(param)")
public void beforeSampleMethod(MyType param) {
	// Advice implementation
}
```

**Kotlin**

```kotlin
@Before("execution(* ..Sample+.sampleGenericMethod(*)) && args(param)")
fun beforeSampleMethod(param: MyType) {
	// Advice implementation
}
```

Cách tiếp cận này không hoạt động với generic collection. Vì vậy bạn không thể định nghĩa một pointcut như sau:

**Java**

```java
@Before("execution(* ..Sample+.sampleGenericCollectionMethod(*)) && args(param)")
public void beforeSampleMethod(Collection<MyType> param) {
	// Advice implementation
}
```

**Kotlin**

```kotlin
@Before("execution(* ..Sample+.sampleGenericCollectionMethod(*)) && args(param)")
fun beforeSampleMethod(param: Collection<MyType>) {
	// Advice implementation
}
```

Để làm được điều này, ta sẽ phải kiểm tra từng phần tử của collection, điều này không hợp lý, vì ta cũng không thể quyết định cách xử lý các giá trị `null` nói chung. Để đạt được điều gì đó tương tự, bạn phải đặt kiểu tham số là `Collection<?>` và tự kiểm tra kiểu của các phần tử.

<a id="aop-ataspectj-advice-params-names"></a>
### Xác định tên đối số (Determining Argument Names)

Việc binding tham số trong lời gọi advice dựa vào việc khớp các tên dùng trong biểu thức pointcut với các tên tham số được khai báo trong chữ ký method advice và pointcut.

> **Ghi chú (Note)**
>
> Mục này dùng các thuật ngữ đối số (argument) và tham số (parameter) thay thế cho nhau, vì các API của AspectJ gọi tên tham số là tên đối số.

Spring AOP dùng các implementation `ParameterNameDiscoverer` sau để xác định tên tham số. Mỗi discoverer sẽ được trao cơ hội khám phá tên tham số, và discoverer thành công đầu tiên sẽ thắng. Nếu không discoverer nào đã đăng ký có khả năng xác định tên tham số, một exception sẽ bị ném ra.

**`AspectJAnnotationParameterNameDiscoverer`**
: Dùng các tên tham số đã được người dùng chỉ định rõ ràng qua thuộc tính `argNames` trong annotation advice hoặc pointcut tương ứng. Xem [Tên đối số tường minh](#aop-ataspectj-advice-params-names-explicit) để biết chi tiết.

**`KotlinReflectionParameterNameDiscoverer`**
: Dùng các API reflection của Kotlin để xác định tên tham số. Discoverer này chỉ được dùng nếu các API đó có trên classpath.

**`StandardReflectionParameterNameDiscoverer`**
: Dùng API chuẩn `java.lang.reflect.Parameter` để xác định tên tham số. Yêu cầu code được biên dịch với cờ `-parameters` cho `javac`. Đây là cách tiếp cận được khuyến nghị.

**`AspectJAdviceParameterNameDiscoverer`**
: Suy ra tên tham số từ biểu thức pointcut, các mệnh đề `returning` và `throwing`. Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/aspectj/AspectJAdviceParameterNameDiscoverer.html) để biết chi tiết về thuật toán được dùng.

<a id="aop-ataspectj-advice-params-names-explicit"></a>
### Tên đối số tường minh (Explicit Argument Names)

Các annotation advice và pointcut của @AspectJ có một thuộc tính tùy chọn `argNames` mà bạn có thể dùng để chỉ định tên đối số của method được chú thích.

> **Mẹo (Tip)**
>
> Nếu một aspect @AspectJ đã được biên dịch bởi AspectJ compiler (`ajc`), kể cả khi không có thông tin debug, bạn không cần thêm thuộc tính `argNames`, vì compiler giữ lại thông tin cần thiết.
>
> Tương tự, nếu một aspect @AspectJ đã được biên dịch bằng `javac` với cờ `-parameters`, bạn không cần thêm thuộc tính `argNames`, vì compiler giữ lại thông tin cần thiết.

Ví dụ sau cho thấy cách dùng thuộc tính `argNames`:

**Java**

```java
@Before(
	value = "com.xyz.Pointcuts.publicMethod() && target(bean) && @annotation(auditable)", (1)
	argNames = "bean,auditable") (2)
public void audit(Object bean, Auditable auditable) {
	AuditCode code = auditable.value();
	// ... use code and bean
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).
2. Khai báo `bean` và `auditable` là tên các đối số.

**Kotlin**

```kotlin
@Before(
	value = "com.xyz.Pointcuts.publicMethod() && target(bean) && @annotation(auditable)", (1)
	argNames = "bean,auditable") (2)
fun audit(bean: Any, auditable: Auditable) {
	val code = auditable.value()
	// ... use code and bean
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).
2. Khai báo `bean` và `auditable` là tên các đối số.

Nếu tham số đầu tiên có kiểu `JoinPoint`, `ProceedingJoinPoint` hoặc `JoinPoint.StaticPart`, bạn có thể bỏ tên của tham số đó khỏi giá trị của thuộc tính `argNames`. Ví dụ, nếu bạn sửa advice trên để nhận object join point, thuộc tính `argNames` không cần bao gồm nó:

**Java**

```java
@Before(
	value = "com.xyz.Pointcuts.publicMethod() && target(bean) && @annotation(auditable)", (1)
	argNames = "bean,auditable") (2)
public void audit(JoinPoint jp, Object bean, Auditable auditable) {
	AuditCode code = auditable.value();
	// ... use code, bean, and jp
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).
2. Khai báo `bean` và `auditable` là tên các đối số.

**Kotlin**

```kotlin
@Before(
	value = "com.xyz.Pointcuts.publicMethod() && target(bean) && @annotation(auditable)", (1)
	argNames = "bean,auditable") (2)
fun audit(jp: JoinPoint, bean: Any, auditable: Auditable) {
	val code = auditable.value()
	// ... use code, bean, and jp
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).
2. Khai báo `bean` và `auditable` là tên các đối số.

Sự xử lý đặc biệt dành cho tham số đầu tiên kiểu `JoinPoint`, `ProceedingJoinPoint` hoặc `JoinPoint.StaticPart` đặc biệt tiện lợi cho các method advice không thu thập ngữ cảnh join point nào khác. Trong những trường hợp đó, bạn có thể bỏ thuộc tính `argNames`. Ví dụ, advice sau không cần khai báo thuộc tính `argNames`:

**Java**

```java
@Before("com.xyz.Pointcuts.publicMethod()") (1)
public void audit(JoinPoint jp) {
	// ... use jp
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).

**Kotlin**

```kotlin
@Before("com.xyz.Pointcuts.publicMethod()") (1)
fun audit(jp: JoinPoint) {
	// ... use jp
}
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).

<a id="aop-ataspectj-advice-proceeding-with-the-call"></a>
### Proceed với đối số (Proceeding with Arguments)

Trước đó ta đã nói sẽ mô tả cách viết một lời gọi `proceed` có đối số hoạt động nhất quán trên cả Spring AOP và AspectJ. Giải pháp là đảm bảo chữ ký advice binding lần lượt từng tham số của method. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Around("execution(List<Account> find*(..)) && " +
		"com.xyz.CommonPointcuts.inDataAccessLayer() && " +
		"args(accountHolderNamePattern)") (1)
public Object preProcessQueryPattern(ProceedingJoinPoint pjp,
		String accountHolderNamePattern) throws Throwable {
	String newPattern = preProcess(accountHolderNamePattern);
	return pjp.proceed(new Object[] {newPattern});
}
```

1. Tham chiếu tới named pointcut `inDataAccessLayer` được định nghĩa trong [Chia sẻ định nghĩa Named Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts).

**Kotlin**

```kotlin
@Around("execution(List<Account> find*(..)) && " +
		"com.xyz.CommonPointcuts.inDataAccessLayer() && " +
		"args(accountHolderNamePattern)") (1)
fun preProcessQueryPattern(pjp: ProceedingJoinPoint,
						accountHolderNamePattern: String): Any? {
	val newPattern = preProcess(accountHolderNamePattern)
	return pjp.proceed(arrayOf<Any>(newPattern))
}
```

1. Tham chiếu tới named pointcut `inDataAccessLayer` được định nghĩa trong [Chia sẻ định nghĩa Named Pointcut](3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts).

Trong nhiều trường hợp, bạn vẫn thực hiện binding này (như trong ví dụ trên).

<a id="aop-ataspectj-advice-ordering"></a>
## Thứ tự Advice (Advice Ordering)

Điều gì xảy ra khi nhiều advice cùng muốn chạy tại một join point? Spring AOP tuân theo cùng quy tắc ưu tiên như AspectJ để xác định thứ tự thực thi advice. Advice có độ ưu tiên cao nhất chạy đầu tiên "trên đường vào" (vì vậy, với hai before advice, advice có độ ưu tiên cao nhất chạy trước). "Trên đường ra" khỏi join point, advice có độ ưu tiên cao nhất chạy cuối cùng (vì vậy, với hai after advice, advice có độ ưu tiên cao nhất sẽ chạy thứ hai).

Khi hai advice được định nghĩa trong các aspect khác nhau cùng cần chạy tại một join point, trừ khi bạn chỉ định khác, thứ tự thực thi là không xác định. Bạn có thể kiểm soát thứ tự thực thi bằng cách chỉ định độ ưu tiên. Việc này được thực hiện theo cách thông thường của Spring, bằng cách implement interface `org.springframework.core.Ordered` trong aspect class hoặc chú thích nó bằng annotation `@Order`. Với hai aspect, aspect trả về giá trị nhỏ hơn từ `Ordered.getOrder()` (hoặc giá trị annotation) có độ ưu tiên cao hơn.

> **Ghi chú (Note)**
>
> Mỗi loại advice riêng biệt của một aspect cụ thể về mặt khái niệm được dự định áp dụng trực tiếp cho join point. Do đó, một method advice `@AfterThrowing` không được cho là nhận exception từ một method `@After`/`@AfterReturning` đi kèm.
>
> Các method advice được định nghĩa trong cùng một class `@Aspect` cần chạy tại cùng một join point được gán độ ưu tiên dựa trên loại advice của chúng theo thứ tự sau, từ cao nhất tới thấp nhất: `@Around`, `@Before`, `@After`, `@AfterReturning`, `@AfterThrowing`. Tuy nhiên, lưu ý rằng một method advice `@After` sẽ thực chất được gọi sau mọi method advice `@AfterReturning` hoặc `@AfterThrowing` trong cùng aspect, tuân theo ngữ nghĩa "after finally advice" của AspectJ cho `@After`.
>
> Khi hai advice cùng loại (ví dụ, hai method advice `@After`) được định nghĩa trong cùng một class `@Aspect` cùng cần chạy tại một join point, thứ tự là không xác định (vì không có cách nào lấy được thứ tự khai báo trong source code qua reflection đối với các class được biên dịch bằng javac). Hãy cân nhắc gộp các method advice như vậy thành một method advice cho mỗi join point trong mỗi class `@Aspect`, hoặc tái cấu trúc các advice thành các class `@Aspect` riêng biệt mà bạn có thể sắp thứ tự ở mức aspect qua `Ordered` hoặc `@Order`.
