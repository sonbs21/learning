# Pointcut API trong Spring (Pointcut API in Spring)

> Nguồn: [Pointcut API in Spring](https://docs.spring.io/spring-framework/reference/core/aop-api/pointcuts.html) (Spring Framework 7.1.0)

Mục này mô tả cách Spring xử lý khái niệm then chốt là pointcut.

<a id="aop-api-concepts"></a>
## Khái niệm (Concepts)

Mô hình pointcut của Spring cho phép tái sử dụng pointcut độc lập với các loại advice. Bạn có thể nhắm các advice khác nhau với cùng một pointcut.

Interface `org.springframework.aop.Pointcut` là interface trung tâm, dùng để nhắm advice tới các class và method cụ thể. Interface đầy đủ như sau:

```java
public interface Pointcut {

	ClassFilter getClassFilter();

	MethodMatcher getMethodMatcher();
}
```

Việc tách interface `Pointcut` thành hai phần cho phép tái sử dụng các phần khớp class và khớp method, cũng như các thao tác kết hợp chi tiết (chẳng hạn thực hiện phép "hợp" với một method matcher khác).

Interface `ClassFilter` được dùng để giới hạn pointcut vào một tập class đích cho trước. Nếu method `matches()` luôn trả về true, mọi class đích đều khớp. Đoạn sau cho thấy định nghĩa interface `ClassFilter`:

```java
public interface ClassFilter {

	boolean matches(Class clazz);
}
```

Interface `MethodMatcher` thường quan trọng hơn. Interface đầy đủ như sau:

```java
public interface MethodMatcher {

	boolean matches(Method m, Class<?> targetClass);

	boolean isRuntime();

	boolean matches(Method m, Class<?> targetClass, Object... args);
}
```

Method `matches(Method, Class)` được dùng để kiểm tra pointcut này có bao giờ khớp với một method cho trước trên một class đích hay không. Việc đánh giá này có thể được thực hiện khi AOP proxy được tạo, để tránh phải kiểm tra ở mỗi lời gọi method. Nếu method `matches` hai đối số trả về `true` cho một method cho trước, và method `isRuntime()` của MethodMatcher trả về `true`, method matches ba đối số sẽ được gọi ở mỗi lời gọi method. Điều này cho phép một pointcut xem xét các đối số được truyền vào lời gọi method ngay trước khi advice đích bắt đầu.

Hầu hết các implementation `MethodMatcher` là tĩnh, nghĩa là method `isRuntime()` của chúng trả về `false`. Trong trường hợp này, method `matches` ba đối số không bao giờ được gọi.

> **Mẹo (Tip)**
>
> Nếu có thể, hãy cố làm cho pointcut là tĩnh, cho phép AOP framework cache kết quả đánh giá pointcut khi AOP proxy được tạo.

<a id="aop-api-pointcut-ops"></a>
## Các thao tác trên Pointcut (Operations on Pointcuts)

Spring hỗ trợ các thao tác (đáng chú ý là hợp và giao) trên pointcut.

Hợp (union) nghĩa là các method mà một trong hai pointcut khớp. Giao (intersection) nghĩa là các method mà cả hai pointcut đều khớp. Hợp thường hữu ích hơn. Bạn có thể kết hợp pointcut bằng các static method trong class `org.springframework.aop.support.Pointcuts` hoặc bằng class `ComposablePointcut` trong cùng package. Tuy nhiên, dùng biểu thức pointcut AspectJ thường là cách tiếp cận đơn giản hơn.

<a id="aop-api-pointcuts-aspectj"></a>
## Pointcut dùng biểu thức AspectJ (AspectJ Expression Pointcuts)

Kể từ 2.0, loại pointcut quan trọng nhất được Spring dùng là `org.springframework.aop.aspectj.AspectJExpressionPointcut`. Đây là một pointcut dùng thư viện do AspectJ cung cấp để parse một chuỗi biểu thức pointcut AspectJ.

Xem [chương trước](../5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md) để thảo luận về các pointcut primitive của AspectJ được hỗ trợ.

<a id="aop-api-pointcuts-impls"></a>
## Các implementation Pointcut tiện lợi (Convenience Pointcut Implementations)

Spring cung cấp một số implementation pointcut tiện lợi. Bạn có thể dùng trực tiếp một số trong đó; số khác được dự định để kế thừa trong các pointcut đặc thù của ứng dụng.

<a id="aop-api-pointcuts-static"></a>
### Pointcut tĩnh (Static Pointcuts)

Pointcut tĩnh dựa trên method và class đích và không thể tính tới các đối số của method. Pointcut tĩnh là đủ — và là tốt nhất — cho hầu hết các cách sử dụng. Spring có thể đánh giá một pointcut tĩnh chỉ một lần, khi method được gọi lần đầu. Sau đó, không cần đánh giá lại pointcut ở mỗi lời gọi method.

Phần còn lại của mục này mô tả một số implementation pointcut tĩnh đi kèm Spring.

<a id="aop-api-pointcuts-regex"></a>
#### Pointcut dùng biểu thức chính quy (Regular Expression Pointcuts)

Một cách hiển nhiên để chỉ định pointcut tĩnh là biểu thức chính quy (regular expression). Ngoài Spring, nhiều AOP framework khác cũng hỗ trợ điều này. `org.springframework.aop.support.JdkRegexpMethodPointcut` là một pointcut biểu thức chính quy tổng quát, dùng hỗ trợ biểu thức chính quy trong JDK.

Với class `JdkRegexpMethodPointcut`, bạn có thể cung cấp một danh sách chuỗi mẫu. Nếu bất kỳ mẫu nào khớp, pointcut được đánh giá thành `true`. (Do đó, pointcut kết quả thực chất là hợp của các mẫu được chỉ định.)

Ví dụ sau cho thấy cách dùng `JdkRegexpMethodPointcut`:

**Java**

```java
@Configuration
public class JdkRegexpConfiguration {

	@Bean
	public JdkRegexpMethodPointcut settersAndAbsquatulatePointcut() {
		JdkRegexpMethodPointcut pointcut = new JdkRegexpMethodPointcut();
		pointcut.setPatterns(".*set.*", ".*absquatulate");
		return pointcut;
	}
}
```

**Kotlin**

```kotlin
@Configuration
class JdkRegexpConfiguration {

	@Bean
	fun settersAndAbsquatulatePointcut() = JdkRegexpMethodPointcut().apply {
		setPatterns(".*set.*", ".*absquatulate")
	}
}
```

**Xml**

```xml
<bean id="settersAndAbsquatulatePointcut"
	  class="org.springframework.aop.support.JdkRegexpMethodPointcut">
	<property name="patterns">
		<list>
			<value>.*set.*</value>
			<value>.*absquatulate</value>
		</list>
	</property>
</bean>
```

Spring cung cấp một class tiện ích tên `RegexpMethodPointcutAdvisor`, cho phép ta tham chiếu thêm một `Advice` (hãy nhớ rằng một `Advice` có thể là interceptor, before advice, throws advice, và các loại khác). Bên dưới, Spring dùng một `JdkRegexpMethodPointcut`. Dùng `RegexpMethodPointcutAdvisor` đơn giản hóa việc kết nối, vì một bean đóng gói cả pointcut lẫn advice, như ví dụ sau:

**Java**

```java
@Configuration
public class RegexpConfiguration {

	@Bean
	public RegexpMethodPointcutAdvisor settersAndAbsquatulateAdvisor(Advice beanNameOfAopAllianceInterceptor) {
		RegexpMethodPointcutAdvisor advisor = new RegexpMethodPointcutAdvisor();
		advisor.setAdvice(beanNameOfAopAllianceInterceptor);
		advisor.setPatterns(".*set.*", ".*absquatulate");
		return advisor;
	}
}
```

**Kotlin**

```kotlin
@Configuration
class RegexpConfiguration {

	@Bean
	fun settersAndAbsquatulateAdvisor(beanNameOfAopAllianceInterceptor: Advice) = RegexpMethodPointcutAdvisor().apply {
		advice = beanNameOfAopAllianceInterceptor
		setPatterns(".*set.*", ".*absquatulate")
	}
}
```

**Xml**

```xml
<bean id="settersAndAbsquatulateAdvisor"
	  class="org.springframework.aop.support.RegexpMethodPointcutAdvisor">
	<property name="advice">
		<ref bean="beanNameOfAopAllianceInterceptor"/>
	</property>
	<property name="patterns">
		<list>
			<value>.*set.*</value>
			<value>.*absquatulate</value>
		</list>
	</property>
</bean>
```

Bạn có thể dùng `RegexpMethodPointcutAdvisor` với bất kỳ loại `Advice` nào.

<a id="aop-api-pointcuts-attribute-driven"></a>
#### Pointcut dựa trên thuộc tính (Attribute-driven Pointcuts)

Một loại pointcut tĩnh quan trọng là pointcut dựa trên metadata. Loại này dùng giá trị của các thuộc tính metadata (thường là metadata ở mức mã nguồn).

<a id="aop-api-pointcuts-dynamic"></a>
### Pointcut động (Dynamic pointcuts)

Pointcut động tốn kém hơn khi đánh giá so với pointcut tĩnh. Chúng tính tới các đối số method cũng như thông tin tĩnh. Điều này có nghĩa là chúng phải được đánh giá ở mỗi lời gọi method và kết quả không thể được cache, vì các đối số sẽ thay đổi.

Ví dụ chính là pointcut `control flow`.

<a id="aop-api-pointcuts-cflow"></a>
#### Pointcut theo luồng điều khiển (Control Flow Pointcuts)

Các pointcut control flow của Spring về mặt khái niệm tương tự pointcut `cflow` của AspectJ, dù kém mạnh hơn. (Hiện không có cách nào chỉ định rằng một pointcut chạy bên dưới một join point được khớp bởi một pointcut khác.) Một pointcut control flow khớp với call stack hiện tại. Ví dụ, nó có thể kích hoạt nếu join point được gọi bởi một method trong package `com.mycompany.web` hoặc bởi class `SomeCaller`. Pointcut control flow được chỉ định bằng class `org.springframework.aop.support.ControlFlowPointcut`.

> **Ghi chú (Note)**
>
> Pointcut control flow tốn kém đáng kể hơn khi đánh giá lúc runtime so với cả các pointcut động khác. Trong Java 1.4, chi phí khoảng gấp năm lần các pointcut động khác.

<a id="aop-api-pointcuts-superclasses"></a>
## Các superclass của Pointcut (Pointcut Superclasses)

Spring cung cấp các superclass pointcut hữu ích để giúp bạn hiện thực pointcut của riêng mình.

Vì pointcut tĩnh hữu ích nhất, có lẽ bạn nên kế thừa `StaticMethodMatcherPointcut`. Việc này chỉ yêu cầu hiện thực một abstract method (dù bạn có thể override các method khác để tùy chỉnh hành vi). Ví dụ sau cho thấy cách kế thừa `StaticMethodMatcherPointcut`:

**Java**

```java
class TestStaticPointcut extends StaticMethodMatcherPointcut {

	public boolean matches(Method m, Class targetClass) {
		// return true if custom criteria match
	}
}
```

**Kotlin**

```kotlin
class TestStaticPointcut : StaticMethodMatcherPointcut() {

	override fun matches(method: Method, targetClass: Class<*>): Boolean {
		// return true if custom criteria match
	}
}
```

Cũng có các superclass cho pointcut động. Bạn có thể dùng pointcut tùy chỉnh với bất kỳ loại advice nào.

<a id="aop-api-pointcuts-custom"></a>
## Pointcut tùy chỉnh (Custom Pointcuts)

Vì pointcut trong Spring AOP là các class Java chứ không phải tính năng ngôn ngữ (như trong AspectJ), bạn có thể khai báo pointcut tùy chỉnh, dù tĩnh hay động. Pointcut tùy chỉnh trong Spring có thể phức tạp tùy ý. Tuy nhiên, chúng tôi khuyến nghị dùng ngôn ngữ biểu thức pointcut AspectJ nếu có thể.

> **Ghi chú (Note)**
>
> Các phiên bản sau của Spring có thể hỗ trợ "semantic pointcut" (pointcut ngữ nghĩa) như JAC cung cấp — ví dụ, "mọi method thay đổi biến instance trong object đích."
