# Hỗ trợ AOP dựa trên Schema (Schema-based AOP Support)

> Nguồn: [Schema-based AOP Support](https://docs.spring.io/spring-framework/reference/core/aop/schema.html) (Spring Framework 7.1.0)

Nếu bạn thích định dạng dựa trên XML, Spring cũng hỗ trợ định nghĩa aspect bằng các thẻ của namespace `aop`. Các biểu thức pointcut và loại advice được hỗ trợ y hệt như khi dùng kiểu @AspectJ. Vì vậy, trong mục này chúng tôi tập trung vào cú pháp đó và giới thiệu người đọc tới phần thảo luận ở mục trước ([Hỗ trợ @AspectJ](4%20-%20@AspectJ%20support/0%20-%20@AspectJ%20support.md)) để hiểu cách viết biểu thức pointcut và binding tham số advice.

Để dùng các thẻ namespace aop mô tả trong mục này, bạn cần import schema `spring-aop`, như mô tả trong [Cấu hình dựa trên XML Schema](https://docs.spring.io/spring-framework/reference/core/appendix/xsd-schemas.html). Xem [AOP schema](https://docs.spring.io/spring-framework/reference/core/appendix/xsd-schemas.html#xsd-schemas-aop) để biết cách import các thẻ trong namespace `aop`.

Trong cấu hình Spring, mọi phần tử aspect và advisor phải được đặt bên trong một phần tử `<aop:config>` (bạn có thể có nhiều hơn một phần tử `<aop:config>` trong cấu hình application context). Một phần tử `<aop:config>` có thể chứa các phần tử pointcut, advisor và aspect (lưu ý rằng chúng phải được khai báo theo đúng thứ tự đó).

> **Cảnh báo (Warning)**
>
> Kiểu cấu hình `<aop:config>` sử dụng nhiều cơ chế [auto-proxying](https://docs.spring.io/spring-framework/reference/core/aop-api/autoproxy.html) của Spring. Điều này có thể gây ra vấn đề (chẳng hạn advice không được weave) nếu bạn đã dùng auto-proxying tường minh thông qua `BeanNameAutoProxyCreator` hoặc thứ gì tương tự. Mẫu sử dụng được khuyến nghị là chỉ dùng kiểu `<aop:config>` hoặc chỉ dùng kiểu `AutoProxyCreator` và không bao giờ trộn lẫn chúng.

<a id="aop-schema-declaring-an-aspect"></a>
## Khai báo một Aspect (Declaring an Aspect)

Khi dùng hỗ trợ schema, một aspect là một object Java thông thường được định nghĩa như một bean trong Spring application context. Trạng thái và hành vi nằm trong các field và method của object, còn thông tin pointcut và advice nằm trong XML.

Bạn có thể khai báo một aspect bằng phần tử `<aop:aspect>`, và tham chiếu tới bean hậu thuẫn bằng thuộc tính `ref`, như ví dụ sau:

```xml
<aop:config>
	<aop:aspect id="myAspect" ref="aBean">
		...
	</aop:aspect>
</aop:config>

<bean id="aBean" class="...">
	...
</bean>
```

Bean hậu thuẫn aspect (`aBean` trong trường hợp này) tất nhiên có thể được cấu hình và tiêm phụ thuộc như mọi Spring bean khác.

<a id="aop-schema-pointcuts"></a>
## Khai báo một Pointcut (Declaring a Pointcut)

Bạn có thể khai báo một named pointcut bên trong phần tử `<aop:config>`, cho phép định nghĩa pointcut được chia sẻ giữa nhiều aspect và advisor.

Một pointcut đại diện cho việc thực thi bất kỳ business service nào trong tầng service có thể được định nghĩa như sau:

```xml
<aop:config>

	<aop:pointcut id="businessService"
		expression="execution(* com.xyz.service.*.*(..))" />

</aop:config>
```

Lưu ý rằng bản thân biểu thức pointcut dùng cùng ngôn ngữ biểu thức pointcut AspectJ như mô tả trong [Hỗ trợ @AspectJ](4%20-%20@AspectJ%20support/0%20-%20@AspectJ%20support.md). Nếu dùng kiểu khai báo dựa trên schema, bạn cũng có thể tham chiếu tới các named pointcut định nghĩa trong các kiểu `@Aspect` bên trong biểu thức pointcut. Vì vậy, một cách khác để định nghĩa pointcut trên như sau:

```xml
<aop:config>

	<aop:pointcut id="businessService"
		expression="com.xyz.CommonPointcuts.businessService()" /> (1)

</aop:config>
```

1. Tham chiếu tới named pointcut `businessService` được định nghĩa trong [Chia sẻ định nghĩa Named Pointcut](4%20-%20@AspectJ%20support/3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts).

Khai báo pointcut bên trong một aspect rất giống khai báo một pointcut cấp cao nhất, như ví dụ sau:

```xml
<aop:config>

	<aop:aspect id="myAspect" ref="aBean">

		<aop:pointcut id="businessService"
			expression="execution(* com.xyz.service.*.*(..))"/>

		...
	</aop:aspect>

</aop:config>
```

Tương tự một aspect @AspectJ, các pointcut khai báo bằng kiểu định nghĩa dựa trên schema có thể thu thập ngữ cảnh join point. Ví dụ, pointcut sau thu thập object `this` làm ngữ cảnh join point và truyền nó cho advice:

```xml
<aop:config>

	<aop:aspect id="myAspect" ref="aBean">

		<aop:pointcut id="businessService"
			expression="execution(* com.xyz.service.*.*(..)) &amp;&amp; this(service)"/>

		<aop:before pointcut-ref="businessService" method="monitor"/>

		...
	</aop:aspect>

</aop:config>
```

Advice phải được khai báo để nhận ngữ cảnh join point đã thu thập bằng cách bao gồm các tham số có tên khớp, như sau:

**Java**

```java
public void monitor(Object service) {
	// ...
}
```

**Kotlin**

```kotlin
fun monitor(service: Any) {
	// ...
}
```

Khi kết hợp các biểu thức con của pointcut, `&amp;&amp;` trông vụng về trong tài liệu XML, vì vậy bạn có thể dùng các từ khóa `and`, `or` và `not` thay cho `&amp;&amp;`, `||` và `!` tương ứng. Ví dụ, pointcut trước có thể viết tốt hơn như sau:

```xml
<aop:config>

	<aop:aspect id="myAspect" ref="aBean">

		<aop:pointcut id="businessService"
			expression="execution(* com.xyz.service.*.*(..)) and this(service)"/>

		<aop:before pointcut-ref="businessService" method="monitor"/>

		...
	</aop:aspect>

</aop:config>
```

Lưu ý rằng các pointcut định nghĩa theo cách này được tham chiếu bằng `id` XML của chúng và không thể dùng như named pointcut để tạo pointcut phức hợp. Vì vậy, hỗ trợ named pointcut trong kiểu định nghĩa dựa trên schema hạn chế hơn so với kiểu @AspectJ.

<a id="aop-schema-advice"></a>
## Khai báo Advice (Declaring Advice)

Hỗ trợ AOP dựa trên schema dùng cùng năm loại advice như kiểu @AspectJ, và chúng có ngữ nghĩa y hệt.

<a id="aop-schema-advice-before"></a>
### Before Advice

Before advice chạy trước việc thực thi một method khớp. Nó được khai báo bên trong `<aop:aspect>` bằng phần tử `<aop:before>`, như ví dụ sau:

```xml
<aop:aspect id="beforeExample" ref="aBean">

	<aop:before
		pointcut-ref="dataAccessOperation"
		method="doAccessCheck"/>

	...

</aop:aspect>
```

Trong ví dụ trên, `dataAccessOperation` là `id` của một named pointcut được định nghĩa ở cấp cao nhất (`<aop:config>`) (xem [Khai báo một Pointcut](#aop-schema-pointcuts)).

> **Ghi chú (Note)**
>
> Như đã đề cập khi thảo luận về kiểu @AspectJ, dùng named pointcut có thể cải thiện đáng kể khả năng đọc code. Xem [Chia sẻ định nghĩa Named Pointcut](4%20-%20@AspectJ%20support/3%20-%20Declaring%20a%20Pointcut.md#aop-common-pointcuts) để biết chi tiết.

Để định nghĩa pointcut inline thay vào đó, hãy thay thuộc tính `pointcut-ref` bằng thuộc tính `pointcut`, như sau:

```xml
<aop:aspect id="beforeExample" ref="aBean">

	<aop:before
		pointcut="execution(* com.xyz.dao.*.*(..))"
		method="doAccessCheck"/>

	...

</aop:aspect>
```

Thuộc tính `method` xác định một method (`doAccessCheck`) cung cấp thân của advice. Method này phải được định nghĩa cho bean được tham chiếu bởi phần tử aspect chứa advice. Trước khi một thao tác truy cập dữ liệu được thực hiện (một join point thực thi method khớp với biểu thức pointcut), method `doAccessCheck` trên aspect bean được gọi.

<a id="aop-schema-advice-after-returning"></a>
### After Returning Advice

After returning advice chạy khi việc thực thi một method khớp hoàn tất bình thường. Nó được khai báo bên trong `<aop:aspect>` giống như before advice. Ví dụ sau cho thấy cách khai báo:

```xml
<aop:aspect id="afterReturningExample" ref="aBean">

	<aop:after-returning
		pointcut="execution(* com.xyz.dao.*.*(..))"
		method="doAccessCheck"/>

	...
</aop:aspect>
```

Giống kiểu @AspectJ, bạn có thể lấy giá trị trả về trong thân advice. Để làm vậy, dùng thuộc tính `returning` để chỉ định tên tham số mà giá trị trả về sẽ được truyền vào, như ví dụ sau:

```xml
<aop:aspect id="afterReturningExample" ref="aBean">

	<aop:after-returning
		pointcut="execution(* com.xyz.dao.*.*(..))"
		returning="retVal"
		method="doAccessCheck"/>

	...
</aop:aspect>
```

Method `doAccessCheck` phải khai báo một tham số tên `retVal`. Kiểu của tham số này ràng buộc việc khớp theo cùng cách như mô tả cho `@AfterReturning`. Ví dụ, bạn có thể khai báo chữ ký method như sau:

**Java**

```java
public void doAccessCheck(Object retVal) {...
```

**Kotlin**

```kotlin
fun doAccessCheck(retVal: Any) {...
```

<a id="aop-schema-advice-after-throwing"></a>
### After Throwing Advice

After throwing advice chạy khi việc thực thi một method khớp kết thúc bằng việc ném exception. Nó được khai báo bên trong `<aop:aspect>` bằng phần tử `after-throwing`, như ví dụ sau:

```xml
<aop:aspect id="afterThrowingExample" ref="aBean">

	<aop:after-throwing
		pointcut="execution(* com.xyz.dao.*.*(..))"
		method="doRecoveryActions"/>

	...
</aop:aspect>
```

Giống kiểu @AspectJ, bạn có thể lấy exception bị ném trong thân advice. Để làm vậy, dùng thuộc tính `throwing` để chỉ định tên tham số mà exception sẽ được truyền vào, như ví dụ sau:

```xml
<aop:aspect id="afterThrowingExample" ref="aBean">

	<aop:after-throwing
		pointcut="execution(* com.xyz.dao.*.*(..))"
		throwing="dataAccessEx"
		method="doRecoveryActions"/>

	...
</aop:aspect>
```

Method `doRecoveryActions` phải khai báo một tham số tên `dataAccessEx`. Kiểu của tham số này ràng buộc việc khớp theo cùng cách như mô tả cho `@AfterThrowing`. Ví dụ, chữ ký method có thể được khai báo như sau:

**Java**

```java
public void doRecoveryActions(DataAccessException dataAccessEx) {...
```

**Kotlin**

```kotlin
fun doRecoveryActions(dataAccessEx: DataAccessException) {...
```

<a id="aop-schema-advice-after-finally"></a>
### After (Finally) Advice

After (finally) advice chạy bất kể việc thực thi một method khớp kết thúc theo cách nào. Bạn có thể khai báo nó bằng phần tử `after`, như ví dụ sau:

```xml
<aop:aspect id="afterFinallyExample" ref="aBean">

	<aop:after
		pointcut="execution(* com.xyz.dao.*.*(..))"
		method="doReleaseLock"/>

	...
</aop:aspect>
```

<a id="aop-schema-advice-around"></a>
### Around Advice

Loại advice cuối cùng là around advice. Around advice chạy "bao quanh" việc thực thi của một method khớp. Nó có cơ hội làm việc cả trước và sau khi method chạy, và quyết định khi nào, như thế nào, và thậm chí có cho method thực sự chạy hay không. Around advice thường được dùng nếu bạn cần chia sẻ trạng thái trước và sau khi thực thi method theo cách thread-safe – ví dụ, bắt đầu và dừng một bộ đếm thời gian.

> **Mẹo (Tip)**
>
> Luôn dùng dạng advice ít mạnh nhất đáp ứng được yêu cầu của bạn.
>
> Ví dụ, đừng dùng around advice nếu before advice là đủ cho nhu cầu của bạn.

Bạn có thể khai báo around advice bằng phần tử `aop:around`. Method advice nên khai báo `Object` làm kiểu trả về, và tham số đầu tiên của method phải có kiểu `ProceedingJoinPoint`. Trong thân method advice, bạn phải gọi `proceed()` trên `ProceedingJoinPoint` để method bên dưới được chạy. Gọi `proceed()` không có đối số sẽ khiến các đối số gốc của bên gọi được cung cấp cho method bên dưới khi nó được gọi. Với các trường hợp sử dụng nâng cao, có một biến thể nạp chồng của method `proceed()` nhận một mảng đối số (`Object[]`). Các giá trị trong mảng sẽ được dùng làm đối số cho method bên dưới khi nó được gọi. Xem [Around Advice](4%20-%20@AspectJ%20support/4%20-%20Declaring%20Advice.md#aop-ataspectj-around-advice) để biết lưu ý khi gọi `proceed` với `Object[]`.

Ví dụ sau cho thấy cách khai báo around advice trong XML:

```xml
<aop:aspect id="aroundExample" ref="aBean">

	<aop:around
		pointcut="execution(* com.xyz.service.*.*(..))"
		method="doBasicProfiling"/>

	...
</aop:aspect>
```

Bản hiện thực của advice `doBasicProfiling` có thể y hệt như trong ví dụ @AspectJ (tất nhiên là bỏ annotation), như ví dụ sau:

**Java**

```java
public Object doBasicProfiling(ProceedingJoinPoint pjp) throws Throwable {
	// start stopwatch
	Object retVal = pjp.proceed();
	// stop stopwatch
	return retVal;
}
```

**Kotlin**

```kotlin
fun doBasicProfiling(pjp: ProceedingJoinPoint): Any? {
	// start stopwatch
	val retVal = pjp.proceed()
	// stop stopwatch
	return pjp.proceed()
}
```

<a id="aop-schema-params"></a>
### Tham số của Advice (Advice Parameters)

Kiểu khai báo dựa trên schema hỗ trợ advice có kiểu đầy đủ theo cùng cách như mô tả cho hỗ trợ @AspectJ — bằng cách khớp các tham số pointcut theo tên với các tham số của method advice. Xem [Tham số của Advice](4%20-%20@AspectJ%20support/4%20-%20Declaring%20Advice.md#aop-ataspectj-advice-params) để biết chi tiết. Nếu bạn muốn chỉ định tường minh tên đối số cho các method advice (không dựa vào các chiến lược phát hiện đã mô tả trước đó), bạn có thể làm vậy bằng thuộc tính `arg-names` của phần tử advice, được xử lý giống như thuộc tính `argNames` trong annotation advice (như mô tả trong [Xác định tên đối số](4%20-%20@AspectJ%20support/4%20-%20Declaring%20Advice.md#aop-ataspectj-advice-params-names)). Ví dụ sau cho thấy cách chỉ định tên đối số trong XML:

```xml
<aop:before
	pointcut="com.xyz.Pointcuts.publicMethod() and @annotation(auditable)" (1)
	method="audit"
	arg-names="auditable" />
```

1. Tham chiếu tới named pointcut `publicMethod` được định nghĩa trong [Kết hợp các biểu thức Pointcut](4%20-%20@AspectJ%20support/3%20-%20Declaring%20a%20Pointcut.md#aop-pointcuts-combining).

Thuộc tính `arg-names` nhận một danh sách tên tham số phân tách bằng dấu phẩy.

Ví dụ hơi phức tạp hơn sau đây của cách tiếp cận dựa trên XSD cho thấy một around advice được dùng kết hợp với một số tham số có kiểu mạnh:

**Java**

```java
package com.xyz.service;

public interface PersonService {

	Person getPerson(String personName, int age);
}

public class DefaultPersonService implements PersonService {

	public Person getPerson(String name, int age) {
		return new Person(name, age);
	}
}
```

**Kotlin**

```kotlin
package com.xyz.service

interface PersonService {

	fun getPerson(personName: String, age: Int): Person
}

class DefaultPersonService : PersonService {

	fun getPerson(name: String, age: Int): Person {
		return Person(name, age)
	}
}
```

Tiếp theo là aspect. Lưu ý rằng method `profile(..)` nhận một số tham số có kiểu mạnh, tham số đầu tiên trong đó là join point dùng để tiến hành lời gọi method. Sự hiện diện của tham số này cho biết `profile(..)` sẽ được dùng như advice `around`, như ví dụ sau:

**Java**

```java
package com.xyz;

import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.util.StopWatch;

public class SimpleProfiler {

	public Object profile(ProceedingJoinPoint call, String name, int age) throws Throwable {
		StopWatch clock = new StopWatch("Profiling for '" + name + "' and '" + age + "'");
		try {
			clock.start(call.toShortString());
			return call.proceed();
		} finally {
			clock.stop();
			System.out.println(clock.prettyPrint());
		}
	}
}
```

**Kotlin**

```kotlin
package com.xyz

import org.aspectj.lang.ProceedingJoinPoint
import org.springframework.util.StopWatch

class SimpleProfiler {

	fun profile(call: ProceedingJoinPoint, name: String, age: Int): Any? {
		val clock = StopWatch("Profiling for '$name' and '$age'")
		try {
			clock.start(call.toShortString())
			return call.proceed()
		} finally {
			clock.stop()
			println(clock.prettyPrint())
		}
	}
}
```

Cuối cùng, cấu hình XML ví dụ sau thực hiện việc thực thi advice trên cho một join point cụ thể:

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- this is the object that will be proxied by Spring's AOP infrastructure -->
	<bean id="personService" class="com.xyz.service.DefaultPersonService"/>

	<!-- this is the actual advice itself -->
	<bean id="profiler" class="com.xyz.SimpleProfiler"/>

	<aop:config>
		<aop:aspect ref="profiler">

			<aop:pointcut id="theExecutionOfSomePersonServiceMethod"
				expression="execution(* com.xyz.service.PersonService.getPerson(String,int))
				and args(name, age)"/>

			<aop:around pointcut-ref="theExecutionOfSomePersonServiceMethod"
				method="profile"/>

		</aop:aspect>
	</aop:config>

</beans>
```

Xét đoạn script điều khiển sau:

**Java**

```java
public class Boot {

	public static void main(String[] args) {
		ApplicationContext ctx = new ClassPathXmlApplicationContext("beans.xml");
		PersonService person = ctx.getBean(PersonService.class);
		person.getPerson("Pengo", 12);
	}
}
```

**Kotlin**

```kotlin
fun main() {
	val ctx = ClassPathXmlApplicationContext("beans.xml")
	val person = ctx.getBean(PersonService.class)
	person.getPerson("Pengo", 12)
}
```

Với class `Boot` như vậy, ta sẽ nhận được output tương tự như sau trên standard output:

```text
StopWatch 'Profiling for 'Pengo' and '12': running time (millis) = 0
-----------------------------------------
ms     %     Task name
-----------------------------------------
00000  ?  execution(getFoo)
```

<a id="aop-ordering"></a>
### Thứ tự Advice (Advice Ordering)

Khi nhiều advice cần chạy tại cùng một join point (method đang thực thi), các quy tắc sắp thứ tự như mô tả trong [Thứ tự Advice](4%20-%20@AspectJ%20support/4%20-%20Declaring%20Advice.md#aop-ataspectj-advice-ordering). Độ ưu tiên giữa các aspect được xác định qua thuộc tính `order` trong phần tử `<aop:aspect>`, hoặc bằng cách thêm annotation `@Order` vào bean hậu thuẫn aspect, hoặc cho bean implement interface `Ordered`.

> **Ghi chú (Note)**
>
> Trái với quy tắc ưu tiên cho các method advice định nghĩa trong cùng một class `@Aspect`, khi hai advice được định nghĩa trong cùng một phần tử `<aop:aspect>` cùng cần chạy tại một join point, độ ưu tiên được xác định bởi thứ tự khai báo các phần tử advice trong phần tử `<aop:aspect>` bao quanh, từ ưu tiên cao nhất tới thấp nhất.
>
> Ví dụ, với một advice `around` và một advice `before` được định nghĩa trong cùng phần tử `<aop:aspect>` áp dụng cho cùng một join point, để đảm bảo advice `around` có độ ưu tiên cao hơn advice `before`, phần tử `<aop:around>` phải được khai báo trước phần tử `<aop:before>`.
>
> Theo nguyên tắc chung, nếu bạn thấy mình có nhiều advice được định nghĩa trong cùng phần tử `<aop:aspect>` áp dụng cho cùng một join point, hãy cân nhắc gộp các method advice đó thành một method advice cho mỗi join point trong mỗi phần tử `<aop:aspect>`, hoặc tái cấu trúc các advice thành các phần tử `<aop:aspect>` riêng biệt mà bạn có thể sắp thứ tự ở mức aspect.

<a id="aop-schema-introductions"></a>
## Introduction (Introductions)

Introduction (được gọi là inter-type declaration trong AspectJ) cho phép một aspect khai báo rằng các object được advise implement một interface cho trước và cung cấp một implementation của interface đó thay mặt cho các object này.

Bạn có thể tạo một introduction bằng phần tử `aop:declare-parents` bên trong `aop:aspect`. Bạn có thể dùng phần tử `aop:declare-parents` để khai báo rằng các kiểu khớp có một cha (parent) mới (vì vậy có tên như thế). Ví dụ, cho một interface tên `UsageTracked` và một implementation của interface đó tên `DefaultUsageTracked`, aspect sau khai báo rằng mọi lớp hiện thực các service interface cũng implement interface `UsageTracked`. (Ví dụ, để cung cấp số liệu thống kê qua JMX.)

```xml
<aop:aspect id="usageTrackerAspect" ref="usageTracking">

	<aop:declare-parents
		types-matching="com.xyz.service.*+"
		implement-interface="com.xyz.service.tracking.UsageTracked"
		default-impl="com.xyz.service.tracking.DefaultUsageTracked"/>

	<aop:before
		pointcut="execution(* com.xyz..service.*.*(..))
			and this(usageTracked)"
			method="recordUsage"/>

</aop:aspect>
```

Class hậu thuẫn bean `usageTracking` khi đó sẽ chứa method sau:

**Java**

```java
public void recordUsage(UsageTracked usageTracked) {
	usageTracked.incrementUseCount();
}
```

**Kotlin**

```kotlin
fun recordUsage(usageTracked: UsageTracked) {
	usageTracked.incrementUseCount()
}
```

Interface cần implement được xác định bởi thuộc tính `implement-interface`. Giá trị của thuộc tính `types-matching` là một AspectJ type pattern. Mọi bean có kiểu khớp đều implement interface `UsageTracked`. Lưu ý rằng, trong before advice của ví dụ trên, các service bean có thể được dùng trực tiếp như implementation của interface `UsageTracked`. Để truy cập bean bằng lập trình, bạn có thể viết như sau:

**Java**

```java
UsageTracked usageTracked = context.getBean("myService", UsageTracked.class);
```

**Kotlin**

```kotlin
val usageTracked = context.getBean("myService", UsageTracked.class)
```

<a id="aop-schema-instantiation-models"></a>
## Các mô hình khởi tạo Aspect (Aspect Instantiation Models)

Mô hình khởi tạo duy nhất được hỗ trợ cho các aspect định nghĩa bằng schema là mô hình singleton. Các mô hình khởi tạo khác có thể được hỗ trợ trong các bản phát hành sau.

<a id="aop-schema-advisors"></a>
## Advisor (Advisors)

Khái niệm "advisor" đến từ hỗ trợ AOP được định nghĩa trong Spring và không có tương đương trực tiếp trong AspectJ. Một advisor giống như một aspect nhỏ tự chứa, có duy nhất một advice. Bản thân advice được biểu diễn bởi một bean và phải implement một trong các advice interface mô tả trong [Các loại Advice trong Spring](https://docs.spring.io/spring-framework/reference/core/aop-api/advice.html#aop-api-advice-types). Advisor có thể tận dụng các biểu thức pointcut của AspectJ.

Spring hỗ trợ khái niệm advisor bằng phần tử `<aop:advisor>`. Bạn thường thấy nó nhất khi dùng kết hợp với transactional advice, vốn cũng có hỗ trợ namespace riêng trong Spring. Ví dụ sau cho thấy một advisor:

```xml
<aop:config>

	<aop:pointcut id="businessService"
		expression="execution(* com.xyz.service.*.*(..))"/>

	<aop:advisor
		pointcut-ref="businessService"
		advice-ref="tx-advice" />

</aop:config>

<tx:advice id="tx-advice">
	<tx:attributes>
		<tx:method name="*" propagation="REQUIRED"/>
	</tx:attributes>
</tx:advice>
```

Ngoài thuộc tính `pointcut-ref` dùng trong ví dụ trên, bạn cũng có thể dùng thuộc tính `pointcut` để định nghĩa biểu thức pointcut inline.

Để định nghĩa độ ưu tiên của một advisor sao cho advice có thể tham gia vào việc sắp thứ tự, hãy dùng thuộc tính `order` để định nghĩa giá trị `Ordered` của advisor.

<a id="aop-schema-example"></a>
## Một ví dụ AOP dùng Schema (An AOP Schema Example)

Mục này cho thấy ví dụ thử lại khi khóa đồng thời thất bại từ [Một ví dụ AOP](4%20-%20@AspectJ%20support/7%20-%20An%20AOP%20Example.md) trông như thế nào khi được viết lại bằng hỗ trợ schema.

Việc thực thi các business service đôi khi có thể thất bại do vấn đề tương tranh (ví dụ, bên thua trong một deadlock). Nếu thao tác được thử lại, nhiều khả năng nó sẽ thành công ở lần thử tiếp theo. Với những business service mà việc thử lại trong điều kiện như vậy là phù hợp (các thao tác idempotent không cần quay lại người dùng để giải quyết xung đột), ta muốn thử lại thao tác một cách trong suốt để client không thấy `PessimisticLockingFailureException`. Đây là một yêu cầu rõ ràng cắt ngang nhiều service trong tầng service, và do đó rất lý tưởng để hiện thực qua một aspect.

Vì muốn thử lại thao tác, ta cần dùng around advice để có thể gọi `proceed` nhiều lần. Đoạn sau cho thấy bản hiện thực aspect cơ bản (là một class Java thông thường dùng hỗ trợ schema):

**Java**

```java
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
class ConcurrentOperationExecutor : Ordered {

	private val DEFAULT_MAX_RETRIES = 2

	private var maxRetries = DEFAULT_MAX_RETRIES
	private var order = 1

	fun setMaxRetries(maxRetries: Int) {
		this.maxRetries = maxRetries
	}

	override fun getOrder(): Int {
		return this.order
	}

	fun setOrder(order: Int) {
		this.order = order
	}

	fun doConcurrentOperation(pjp: ProceedingJoinPoint): Any? {
		var numAttempts = 0
		var lockFailureException: PessimisticLockingFailureException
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
}
```

Lưu ý rằng aspect implement interface `Ordered` để ta có thể đặt độ ưu tiên của aspect cao hơn transaction advice (ta muốn có một transaction mới mỗi lần thử lại). Các property `maxRetries` và `order` đều được Spring cấu hình. Hành động chính diễn ra trong method around advice `doConcurrentOperation`. Ta thử tiến hành. Nếu thất bại với `PessimisticLockingFailureException`, ta thử lại, trừ khi đã dùng hết số lần thử lại.

> **Ghi chú (Note)**
>
> Class này giống hệt class dùng trong ví dụ @AspectJ, chỉ là đã bỏ các annotation.

Cấu hình Spring tương ứng như sau:

```xml
<aop:config>

	<aop:aspect id="concurrentOperationRetry" ref="concurrentOperationExecutor">

		<aop:pointcut id="idempotentOperation"
			expression="execution(* com.xyz.service.*.*(..))"/>

		<aop:around
			pointcut-ref="idempotentOperation"
			method="doConcurrentOperation"/>

	</aop:aspect>

</aop:config>

<bean id="concurrentOperationExecutor"
	class="com.xyz.service.impl.ConcurrentOperationExecutor">
		<property name="maxRetries" value="3"/>
		<property name="order" value="100"/>
</bean>
```

Lưu ý rằng, tạm thời, ta giả định mọi business service đều idempotent. Nếu không phải vậy, ta có thể tinh chỉnh aspect để nó chỉ thử lại các thao tác thật sự idempotent, bằng cách giới thiệu annotation `Idempotent` và dùng annotation này để chú thích bản hiện thực các thao tác service, như ví dụ sau:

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

Thay đổi đối với aspect để chỉ thử lại các thao tác idempotent là tinh chỉnh biểu thức pointcut sao cho chỉ các thao tác `@Idempotent` khớp, như sau:

```xml
<aop:pointcut id="idempotentOperation"
		expression="execution(* com.xyz.service.*.*(..)) and
		@annotation(com.xyz.service.Idempotent)"/>
```
