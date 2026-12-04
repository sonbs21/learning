# Cơ chế Proxy (Proxying Mechanisms)

> Nguồn: [Proxying Mechanisms](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html) (Spring Framework 7.1.0)

Spring AOP dùng JDK dynamic proxy hoặc CGLIB để tạo proxy cho một object đích cho trước. JDK dynamic proxy được tích hợp sẵn trong JDK, còn CGLIB là một thư viện định nghĩa class mã nguồn mở phổ biến (được đóng gói lại vào `spring-core`).

Nếu object đích cần proxy implement ít nhất một interface, một JDK dynamic proxy được dùng, và mọi interface mà kiểu đích implement đều được proxy. Nếu object đích không implement interface nào, một CGLIB proxy được tạo, là một subclass của kiểu đích được sinh ra lúc runtime.

Nếu muốn buộc dùng CGLIB proxy (ví dụ, để proxy mọi method được định nghĩa cho object đích, không chỉ những method được implement từ các interface của nó), bạn có thể làm vậy. Tuy nhiên, bạn nên cân nhắc các vấn đề sau:

* Class `final` không thể được proxy, vì chúng không thể được kế thừa.
* Method `final` không thể được advise, vì chúng không thể được override.
* Method `private` không thể được advise, vì chúng không thể được override.
* Các method không nhìn thấy được – ví dụ, method package-private trong một class cha từ package khác – không thể được advise vì thực chất chúng là private.
* Constructor của object được proxy sẽ không bị gọi hai lần, vì instance CGLIB proxy được tạo qua Objenesis. Tuy nhiên, nếu JVM của bạn không cho phép bỏ qua constructor, bạn có thể thấy constructor bị gọi hai lần và các mục log debug tương ứng từ hỗ trợ AOP của Spring.
* Việc dùng CGLIB proxy có thể gặp giới hạn với Java Module System. Một trường hợp điển hình là bạn không thể tạo CGLIB proxy cho một class từ package `java.lang` khi triển khai trên module path. Những trường hợp như vậy yêu cầu cờ khởi động JVM `--add-opens=java.base/java.lang=ALL-UNNAMED`, vốn không khả dụng cho module.

<a id="aop-forcing-proxy-types"></a>
## Buộc dùng một loại AOP Proxy cụ thể (Forcing Specific AOP Proxy Types)

Để buộc dùng CGLIB proxy, đặt giá trị thuộc tính `proxy-target-class` của phần tử `<aop:config>` thành true, như sau:

```xml
<aop:config proxy-target-class="true">
	<!-- other beans defined here... -->
</aop:config>
```

Để buộc dùng CGLIB proxy khi bạn dùng hỗ trợ auto-proxy @AspectJ, đặt thuộc tính `proxy-target-class` của phần tử `<aop:aspectj-autoproxy>` thành `true`, như sau:

```xml
<aop:aspectj-autoproxy proxy-target-class="true"/>
```

> **Ghi chú (Note)**
>
> Nhiều phần `<aop:config/>` được gộp thành một auto-proxy creator thống nhất duy nhất lúc runtime, áp dụng các thiết lập proxy mạnh nhất mà bất kỳ phần `<aop:config/>` nào (thường từ các file bean definition XML khác nhau) chỉ định. Điều này cũng áp dụng cho các phần tử `<tx:annotation-driven/>` và `<aop:aspectj-autoproxy/>`.
>
> Nói rõ hơn, dùng `proxy-target-class="true"` trên các phần tử `<tx:annotation-driven/>`, `<aop:aspectj-autoproxy/>` hoặc `<aop:config/>` sẽ buộc dùng CGLIB proxy cho cả ba.
>
> `@EnableAspectJAutoProxy`, `@EnableTransactionManagement` và các annotation cấu hình liên quan cung cấp một thuộc tính `proxyTargetClass` tương ứng. Chúng cũng được gộp thành một auto-proxy creator thống nhất duy nhất, thực chất áp dụng các thiết lập proxy mạnh nhất lúc runtime. Kể từ 7.0, điều này cũng áp dụng cho từng proxy processor riêng lẻ, ví dụ `@EnableAsync`, tham gia nhất quán vào các thiết lập mặc định toàn cục thống nhất cho mọi lần auto-proxying trong một ứng dụng.
>
> Loại proxy mặc định toàn cục có thể khác nhau giữa các thiết lập. Trong khi framework cốt lõi gợi ý proxy dựa trên interface theo mặc định, Spring Boot có thể – tùy thuộc vào các property cấu hình – bật proxy dựa trên class theo mặc định.
>
> Kể từ 7.0, có thể buộc dùng một loại proxy cụ thể cho từng bean qua annotation `@Proxyable` trên một method `@Bean` hoặc class `@Component`, với `@Proxyable(INTERFACES)` hoặc `@Proxyable(TARGET_CLASS)` ghi đè mọi giá trị mặc định được cấu hình toàn cục. Cho những mục đích rất cụ thể, bạn thậm chí có thể chỉ định (các) interface proxy cần dùng qua `@Proxyable(interfaces=…)`, giới hạn việc phơi bày vào các interface được chọn thay vì mọi interface mà bean đích implement.

<a id="aop-understanding-aop-proxies"></a>
## Hiểu về AOP Proxy (Understanding AOP Proxies)

Spring AOP dựa trên proxy. Điều cực kỳ quan trọng là bạn nắm được ngữ nghĩa thực sự của câu nói vừa rồi trước khi viết aspect của riêng mình hoặc dùng bất kỳ aspect dựa trên Spring AOP nào đi kèm Spring Framework.

Trước hết, xét kịch bản bạn có một tham chiếu object thuần túy, không được proxy, như đoạn code sau:

**Java**

```java
public class SimplePojo implements Pojo {

	public void foo() {
		// this next method invocation is a direct call on the 'this' reference
		this.bar();
	}

	public void bar() {
		// some logic...
	}
}
```

**Kotlin**

```kotlin
class SimplePojo : Pojo {

	fun foo() {
		// this next method invocation is a direct call on the 'this' reference
		this.bar()
	}

	fun bar() {
		// some logic...
	}
}
```

Nếu bạn gọi một method trên một tham chiếu object, method được gọi trực tiếp trên tham chiếu object đó, như hình và đoạn code sau:

![aop proxy plain pojo call](https://docs.spring.io/spring-framework/reference/_images/aop-proxy-plain-pojo-call.png)

**Java**

```java
public class Main {

	public static void main(String[] args) {
		Pojo pojo = new SimplePojo();
		// this is a direct method call on the 'pojo' reference
		pojo.foo();
	}
}
```

**Kotlin**

```kotlin
fun main() {
	val pojo = SimplePojo()
	// this is a direct method call on the 'pojo' reference
	pojo.foo()
}
```

Mọi thứ thay đổi đôi chút khi tham chiếu mà client code nắm giữ là một proxy. Xét sơ đồ và đoạn code sau:

![aop proxy call](https://docs.spring.io/spring-framework/reference/_images/aop-proxy-call.png)

**Java**

```java
public class Main {

	public static void main(String[] args) {
		ProxyFactory factory = new ProxyFactory(new SimplePojo());
		factory.addInterface(Pojo.class);
		factory.addAdvice(new RetryAdvice());

		Pojo pojo = (Pojo) factory.getProxy();
		// this is a method call on the proxy!
		pojo.foo();
	}
}
```

**Kotlin**

```kotlin
fun main() {
	val factory = ProxyFactory(SimplePojo())
	factory.addInterface(Pojo::class.java)
	factory.addAdvice(RetryAdvice())

	val pojo = factory.proxy as Pojo
	// this is a method call on the proxy!
	pojo.foo()
}
```

Điều then chốt cần hiểu ở đây là client code bên trong method `main(..)` của class `Main` có một tham chiếu tới proxy. Điều này có nghĩa là các lời gọi method trên tham chiếu object đó là các lời gọi trên proxy. Kết quả là, proxy có thể ủy quyền cho mọi interceptor (advice) liên quan tới lời gọi method cụ thể đó. Tuy nhiên, khi lời gọi cuối cùng đã tới object đích (tham chiếu `SimplePojo` trong trường hợp này), mọi lời gọi method mà nó có thể thực hiện trên chính nó, như `this.bar()` hoặc `this.foo()`, sẽ được gọi trên tham chiếu `this`, chứ không phải proxy. Điều này có những hệ quả quan trọng. Nó có nghĩa là việc tự gọi (self invocation) sẽ không giúp advice gắn với một lời gọi method có cơ hội chạy. Nói cách khác, self invocation qua tham chiếu `this` tường minh hoặc ngầm định sẽ bỏ qua advice.

Để giải quyết điều đó, bạn có các lựa chọn sau.

**Tránh self invocation**
: Cách tiếp cận tốt nhất (thuật ngữ "tốt nhất" được dùng một cách tương đối ở đây) là tái cấu trúc code sao cho self invocation không xảy ra. Điều này đòi hỏi bạn phải bỏ công sức, nhưng đây là cách tiếp cận tốt nhất, ít xâm lấn nhất.

**Tiêm một tham chiếu tới chính nó (self reference)**
: Một cách tiếp cận khác là tận dụng [self injection](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html#beans-autowired-annotation-self-injection), và gọi method trên proxy qua self reference thay vì qua `this`.

**Dùng `AopContext.currentProxy()`**
: Cách tiếp cận cuối cùng này rất không được khuyến khích, và chúng tôi ngần ngại khi chỉ ra nó, thay vì các lựa chọn trước. Tuy nhiên, như một biện pháp cuối cùng, bạn có thể chọn gắn logic trong class với Spring AOP, như ví dụ sau.

**Java**

```java
public class SimplePojo implements Pojo {

	public void foo() {
		// This works, but it should be avoided if possible.
		((Pojo) AopContext.currentProxy()).bar();
	}

	public void bar() {
		// some logic...
	}
}
```

**Kotlin**

```kotlin
class SimplePojo : Pojo {

	fun foo() {
		// This works, but it should be avoided if possible.
		(AopContext.currentProxy() as Pojo).bar()
	}

	fun bar() {
		// some logic...
	}
}
```

Việc dùng `AopContext.currentProxy()` khiến code của bạn bị gắn chặt hoàn toàn với Spring AOP, và làm cho chính class biết rằng nó đang được dùng trong ngữ cảnh AOP, điều này làm giảm bớt một số lợi ích của AOP. Nó cũng yêu cầu `ProxyFactory` được cấu hình để phơi bày proxy, như ví dụ sau:

**Java**

```java
public class Main {

	public static void main(String[] args) {
		ProxyFactory factory = new ProxyFactory(new SimplePojo());
		factory.addInterface(Pojo.class);
		factory.addAdvice(new RetryAdvice());
		factory.setExposeProxy(true);

		Pojo pojo = (Pojo) factory.getProxy();
		// this is a method call on the proxy!
		pojo.foo();
	}
}
```

**Kotlin**

```kotlin
fun main() {
	val factory = ProxyFactory(SimplePojo())
	factory.addInterface(Pojo::class.java)
	factory.addAdvice(RetryAdvice())
	factory.isExposeProxy = true

	val pojo = factory.proxy as Pojo
	// this is a method call on the proxy!
	pojo.foo()
}
```

> **Ghi chú (Note)**
>
> AspectJ compile-time weaving và load-time weaving không gặp vấn đề self invocation này vì chúng áp dụng advice bên trong bytecode thay vì qua proxy.
