# Advice API trong Spring (Advice API in Spring)

> Nguồn: [Advice API in Spring](https://docs.spring.io/spring-framework/reference/core/aop-api/advice.html) (Spring Framework 7.1.0)

Giờ ta có thể xem xét cách Spring AOP xử lý advice.

<a id="aop-api-advice-lifecycle"></a>
## Vòng đời của Advice (Advice Lifecycles)

Mỗi advice là một Spring bean. Một instance advice có thể được chia sẻ giữa mọi object được advise hoặc là duy nhất cho mỗi object được advise. Điều này tương ứng với advice theo class (per-class) hoặc theo instance (per-instance).

Advice theo class được dùng thường xuyên nhất. Nó phù hợp cho advice tổng quát, như transaction advisor. Những advice này không phụ thuộc vào trạng thái của object được proxy và không thêm trạng thái mới. Chúng chỉ tác động lên method và các đối số.

Advice theo instance phù hợp cho introduction, để hỗ trợ mixin. Trong trường hợp này, advice thêm trạng thái vào object được proxy.

Bạn có thể dùng kết hợp advice dùng chung và advice theo instance trong cùng một AOP proxy.

<a id="aop-api-advice-types"></a>
## Các loại Advice trong Spring (Advice Types in Spring)

Spring cung cấp một số loại advice và có thể mở rộng để hỗ trợ các loại advice tùy ý. Mục này mô tả các khái niệm cơ bản và các loại advice chuẩn.

<a id="aop-api-advice-around"></a>
### Interception Around Advice

Loại advice cơ bản nhất trong Spring là interception around advice.

Spring tuân thủ interface AOP Alliance cho around advice dùng method interception. Vì vậy, các class hiện thực around advice nên implement interface `MethodInterceptor` sau từ package `org.aopalliance.intercept`:

```java
public interface MethodInterceptor extends Interceptor {

	Object invoke(MethodInvocation invocation) throws Throwable;
}
```

Đối số `MethodInvocation` của method `invoke()` phơi bày method đang được gọi, join point đích, AOP proxy, và các đối số của method. Method `invoke()` nên trả về kết quả của lời gọi: thường là giá trị trả về của join point.

Ví dụ sau cho thấy một implementation `MethodInterceptor` đơn giản:

**Java**

```java
public class DebugInterceptor implements MethodInterceptor {

	public Object invoke(MethodInvocation invocation) throws Throwable {
		System.out.println("Before: invocation=[" + invocation + "]");
		Object result = invocation.proceed();
		System.out.println("Invocation returned");
		return result;
	}
}
```

**Kotlin**

```kotlin
class DebugInterceptor : MethodInterceptor {

	override fun invoke(invocation: MethodInvocation): Any {
		println("Before: invocation=[$invocation]")
		val result = invocation.proceed()
		println("Invocation returned")
		return result
	}
}
```

Lưu ý lời gọi tới method `proceed()` của `MethodInvocation`. Lời gọi này tiến xuống chuỗi interceptor hướng tới join point. Hầu hết interceptor gọi method này và trả về giá trị trả về của nó. Tuy nhiên, một `MethodInterceptor`, giống như mọi around advice, có thể trả về một giá trị khác hoặc ném exception thay vì gọi method proceed. Dù vậy, bạn không nên làm điều này nếu không có lý do chính đáng.

> **Ghi chú (Note)**
>
> Các implementation `MethodInterceptor` mang lại khả năng tương tác với các hiện thực AOP khác tuân thủ AOP Alliance. Các loại advice khác được thảo luận trong phần còn lại của mục này hiện thực các khái niệm AOP chung nhưng theo cách đặc thù của Spring. Dù có lợi thế khi dùng loại advice cụ thể nhất, hãy giữ around advice `MethodInterceptor` nếu bạn có khả năng muốn chạy aspect trong một AOP framework khác. Lưu ý rằng pointcut hiện không tương tác được giữa các framework, và AOP Alliance hiện không định nghĩa các interface pointcut.

<a id="aop-api-advice-before"></a>
### Before Advice

Một loại advice đơn giản hơn là before advice. Loại này không cần object `MethodInvocation`, vì nó chỉ được gọi trước khi vào method.

Ưu điểm chính của before advice là không cần gọi method `proceed()` và, do đó, không có khả năng vô tình quên tiến xuống chuỗi interceptor.

Đoạn sau cho thấy interface `MethodBeforeAdvice`:

```java
public interface MethodBeforeAdvice extends BeforeAdvice {

	void before(Method m, Object[] args, Object target) throws Throwable;
}
```

Lưu ý rằng kiểu trả về là `void`. Before advice có thể chèn hành vi tùy chỉnh trước khi join point chạy nhưng không thể thay đổi giá trị trả về. Nếu một before advice ném exception, nó dừng việc thực thi tiếp theo của chuỗi interceptor. Exception lan truyền ngược lên chuỗi interceptor. Nếu nó là unchecked hoặc nằm trong chữ ký của method được gọi, nó được truyền trực tiếp tới client. Ngược lại, nó được AOP proxy bọc trong một unchecked exception.

Ví dụ sau cho thấy một before advice trong Spring, đếm mọi lời gọi method:

**Java**

```java
public class CountingBeforeAdvice implements MethodBeforeAdvice {

	private int count;

	public void before(Method m, Object[] args, Object target) throws Throwable {
		++count;
	}

	public int getCount() {
		return count;
	}
}
```

**Kotlin**

```kotlin
class CountingBeforeAdvice : MethodBeforeAdvice {

	var count: Int = 0

	override fun before(m: Method, args: Array<Any>, target: Any?) {
		++count
	}
}
```

> **Mẹo (Tip)**
>
> Before advice có thể dùng với bất kỳ pointcut nào.

<a id="aop-api-advice-throws"></a>
### Throws Advice

Throws advice được gọi sau khi join point trả về nếu join point đã ném exception. Spring cung cấp throws advice có kiểu. Lưu ý rằng điều này có nghĩa là interface `org.springframework.aop.ThrowsAdvice` không chứa method nào. Nó là một marker interface xác định rằng object cho trước hiện thực một hoặc nhiều method throws advice có kiểu. Các method này nên có dạng sau:

```java
afterThrowing([Method, args, target], subclassOfThrowable)
```

Chỉ đối số cuối là bắt buộc. Chữ ký method có thể có một hoặc bốn đối số, tùy thuộc vào việc method advice có quan tâm tới method và các đối số hay không. Hai đoạn tiếp theo cho thấy các class là ví dụ về throws advice.

Advice sau được gọi nếu một `RemoteException` bị ném (bao gồm cả các subclass của `RemoteException`):

**Java**

```java
public class RemoteThrowsAdvice implements ThrowsAdvice {

	public void afterThrowing(RemoteException ex) throws Throwable {
		// Do something with remote exception
	}
}
```

**Kotlin**

```kotlin
class RemoteThrowsAdvice : ThrowsAdvice {

	fun afterThrowing(ex: RemoteException) {
		// Do something with remote exception
	}
}
```

Không giống advice trên, ví dụ tiếp theo khai báo bốn đối số, để nó có quyền truy cập method được gọi, các đối số method, và object đích. Advice sau được gọi nếu một `ServletException` bị ném:

**Java**

```java
public class ServletThrowsAdviceWithArguments implements ThrowsAdvice {

	public void afterThrowing(Method m, Object[] args, Object target, ServletException ex) {
		// Do something with all arguments
	}
}
```

**Kotlin**

```kotlin
class ServletThrowsAdviceWithArguments : ThrowsAdvice {

	fun afterThrowing(m: Method, args: Array<Any>, target: Any, ex: ServletException) {
		// Do something with all arguments
	}
}
```

Ví dụ cuối minh họa cách hai method này có thể được dùng trong một class duy nhất xử lý cả `RemoteException` và `ServletException`. Số lượng method throws advice bất kỳ có thể được kết hợp trong một class duy nhất. Đoạn sau cho thấy ví dụ cuối:

**Java**

```java
public static class CombinedThrowsAdvice implements ThrowsAdvice {

	public void afterThrowing(RemoteException ex) throws Throwable {
		// Do something with remote exception
	}

	public void afterThrowing(Method m, Object[] args, Object target, ServletException ex) {
		// Do something with all arguments
	}
}
```

**Kotlin**

```kotlin
class CombinedThrowsAdvice : ThrowsAdvice {

	fun afterThrowing(ex: RemoteException) {
		// Do something with remote exception
	}

	fun afterThrowing(m: Method, args: Array<Any>, target: Any, ex: ServletException) {
		// Do something with all arguments
	}
}
```

> **Ghi chú (Note)**
>
> Nếu bản thân một method throws-advice ném exception, nó ghi đè exception gốc (tức là thay đổi exception được ném tới người dùng). Exception ghi đè thường là một RuntimeException, tương thích với mọi chữ ký method. Tuy nhiên, nếu một method throws-advice ném checked exception, nó phải khớp với các exception được khai báo của method đích và do đó, ở mức độ nào đó, bị gắn với các chữ ký method đích cụ thể. Đừng ném một checked exception không được khai báo và không tương thích với chữ ký của method đích!

> **Mẹo (Tip)**
>
> Throws advice có thể dùng với bất kỳ pointcut nào.

<a id="aop-api-advice-after-returning"></a>
### After Returning Advice

Một after returning advice trong Spring phải implement interface `org.springframework.aop.AfterReturningAdvice`, như đoạn sau:

```java
public interface AfterReturningAdvice extends Advice {

	void afterReturning(Object returnValue, Method m, Object[] args, Object target)
			throws Throwable;
}
```

Một after returning advice có quyền truy cập giá trị trả về (mà nó không thể sửa đổi), method được gọi, các đối số của method, và đích.

After returning advice sau đếm mọi lời gọi method thành công không ném exception:

**Java**

```java
public class CountingAfterReturningAdvice implements AfterReturningAdvice {

	private int count;

	public void afterReturning(Object returnValue, Method m, Object[] args, Object target)
			throws Throwable {
		++count;
	}

	public int getCount() {
		return count;
	}
}
```

**Kotlin**

```kotlin
class CountingAfterReturningAdvice : AfterReturningAdvice {

	var count: Int = 0
		private set

	override fun afterReturning(returnValue: Any?, m: Method, args: Array<Any>, target: Any?) {
		++count
	}
}
```

Advice này không thay đổi đường thực thi. Nếu nó ném exception, exception được ném lên chuỗi interceptor thay cho giá trị trả về.

> **Mẹo (Tip)**
>
> After returning advice có thể dùng với bất kỳ pointcut nào.

<a id="aop-api-advice-introduction"></a>
### Introduction Advice

Spring coi introduction advice là một loại interception advice đặc biệt.

Introduction yêu cầu một `IntroductionAdvisor` và một `IntroductionInterceptor` implement interface sau:

```java
public interface IntroductionInterceptor extends MethodInterceptor {

	boolean implementsInterface(Class intf);
}
```

Method `invoke()` kế thừa từ interface `MethodInterceptor` của AOP Alliance phải hiện thực introduction. Nghĩa là, nếu method được gọi nằm trên một interface được giới thiệu, introduction interceptor chịu trách nhiệm xử lý lời gọi method — nó không thể gọi `proceed()`.

Introduction advice không thể dùng với bất kỳ pointcut nào, vì nó chỉ áp dụng ở mức class, thay vì mức method. Bạn chỉ có thể dùng introduction advice với `IntroductionAdvisor`, có các method sau:

```java
public interface IntroductionAdvisor extends Advisor, IntroductionInfo {

	ClassFilter getClassFilter();

	void validateInterfaces() throws IllegalArgumentException;
}

public interface IntroductionInfo {

	Class<?>[] getInterfaces();
}
```

Không có `MethodMatcher` và do đó không có `Pointcut` nào gắn với introduction advice. Chỉ việc lọc class là hợp lý.

Method `getInterfaces()` trả về các interface được advisor này giới thiệu.

Method `validateInterfaces()` được dùng nội bộ để xem các interface được giới thiệu có thể được hiện thực bởi `IntroductionInterceptor` đã cấu hình hay không.

Xét một ví dụ từ bộ test của Spring và giả sử ta muốn giới thiệu interface sau cho một hoặc nhiều object:

**Java**

```java
public interface Lockable {
	void lock();
	void unlock();
	boolean locked();
}
```

**Kotlin**

```kotlin
interface Lockable {
	fun lock()
	fun unlock()
	fun locked(): Boolean
}
```

Điều này minh họa một mixin. Ta muốn có thể ép kiểu các object được advise sang `Lockable`, bất kể kiểu của chúng là gì, và gọi các method lock và unlock. Nếu gọi method `lock()`, ta muốn mọi method setter ném `LockedException`. Như vậy, ta có thể thêm một aspect cung cấp khả năng làm cho object bất biến mà chúng không hề biết về điều đó: một ví dụ hay về AOP.

Trước hết, ta cần một `IntroductionInterceptor` làm phần việc nặng. Trong trường hợp này, ta kế thừa class tiện ích `org.springframework.aop.support.DelegatingIntroductionInterceptor`. Ta có thể implement `IntroductionInterceptor` trực tiếp, nhưng dùng `DelegatingIntroductionInterceptor` là tốt nhất cho hầu hết trường hợp.

`DelegatingIntroductionInterceptor` được thiết kế để ủy quyền một introduction cho một hiện thực thực sự của các interface được giới thiệu, che giấu việc dùng interception để làm điều đó. Bạn có thể đặt delegate là bất kỳ object nào bằng một đối số constructor. Delegate mặc định (khi dùng constructor không đối số) là `this`. Vì vậy, trong ví dụ tiếp theo, delegate là subclass `LockMixin` của `DelegatingIntroductionInterceptor`. Với một delegate (mặc định là chính nó), một instance `DelegatingIntroductionInterceptor` tìm mọi interface mà delegate implement (ngoài `IntroductionInterceptor`) và hỗ trợ introduction cho bất kỳ interface nào trong số đó. Các subclass như `LockMixin` có thể gọi method `suppressInterface(Class intf)` để ẩn các interface không nên được phơi bày. Tuy nhiên, dù một `IntroductionInterceptor` sẵn sàng hỗ trợ bao nhiêu interface, `IntroductionAdvisor` được dùng mới kiểm soát interface nào thực sự được phơi bày. Một interface được giới thiệu che giấu mọi hiện thực của cùng interface đó bởi đích.

Vì vậy, `LockMixin` kế thừa `DelegatingIntroductionInterceptor` và tự implement `Lockable`. Superclass tự động nhận ra rằng `Lockable` có thể được hỗ trợ cho introduction, nên ta không cần chỉ định điều đó. Ta có thể giới thiệu số lượng interface bất kỳ theo cách này.

Lưu ý việc dùng biến instance `locked`. Điều này thực chất thêm trạng thái bổ sung vào trạng thái mà object đích đang giữ.

Ví dụ sau cho thấy class `LockMixin` mẫu:

**Java**

```java
public class LockMixin extends DelegatingIntroductionInterceptor implements Lockable {

	private boolean locked;

	public void lock() {
		this.locked = true;
	}

	public void unlock() {
		this.locked = false;
	}

	public boolean locked() {
		return this.locked;
	}

	public Object invoke(MethodInvocation invocation) throws Throwable {
		if (locked() && invocation.getMethod().getName().indexOf("set") == 0) {
			throw new LockedException();
		}
		return super.invoke(invocation);
	}
}
```

**Kotlin**

```kotlin
class LockMixin : DelegatingIntroductionInterceptor(), Lockable {

	private var locked: Boolean = false

	fun lock() {
		this.locked = true
	}

	fun unlock() {
		this.locked = false
	}

	fun locked(): Boolean {
		return this.locked
	}

	override fun invoke(invocation: MethodInvocation): Any? {
		if (locked() && invocation.method.name.indexOf("set") == 0) {
			throw LockedException()
		}
		return super.invoke(invocation)
	}
}
```

Thường thì bạn không cần override method `invoke()`. Bản hiện thực `DelegatingIntroductionInterceptor` (gọi method `delegate` nếu method được giới thiệu, ngược lại tiến tới join point) thường là đủ. Trong trường hợp hiện tại, ta cần thêm một phép kiểm tra: không method setter nào được gọi nếu đang ở chế độ khóa.

Introduction cần thiết chỉ cần giữ một instance `LockMixin` riêng biệt và chỉ định các interface được giới thiệu (trong trường hợp này, chỉ `Lockable`). Một ví dụ phức tạp hơn có thể nhận một tham chiếu tới introduction interceptor (sẽ được định nghĩa như một prototype). Trong trường hợp này, không có cấu hình nào liên quan tới `LockMixin`, nên ta tạo nó bằng `new`. Ví dụ sau cho thấy class `LockMixinAdvisor` của ta:

**Java**

```java
public class LockMixinAdvisor extends DefaultIntroductionAdvisor {

	public LockMixinAdvisor() {
		super(new LockMixin(), Lockable.class);
	}
}
```

**Kotlin**

```kotlin
class LockMixinAdvisor : DefaultIntroductionAdvisor(LockMixin(), Lockable::class.java)
```

Ta có thể áp dụng advisor này rất đơn giản, vì nó không cần cấu hình. (Tuy nhiên, không thể dùng một `IntroductionInterceptor` mà không có `IntroductionAdvisor`.) Như thường lệ với introduction, advisor phải là per-instance, vì nó có trạng thái. Ta cần một instance `LockMixinAdvisor` khác, và do đó `LockMixin` khác, cho mỗi object được advise. Advisor tạo thành một phần trạng thái của object được advise.

Ta có thể áp dụng advisor này bằng lập trình với method `Advised.addAdvisor()` hoặc (cách được khuyến nghị) trong cấu hình XML, như mọi advisor khác. Mọi lựa chọn tạo proxy được thảo luận bên dưới, bao gồm "auto proxy creator", đều xử lý đúng introduction và mixin có trạng thái.
