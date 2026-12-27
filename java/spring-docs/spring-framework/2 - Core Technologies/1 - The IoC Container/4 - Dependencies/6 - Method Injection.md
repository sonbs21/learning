<a id="beans-factory-method-injection"></a>
# Method Injection

> Nguồn: [Method Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-method-injection.html) (Spring Framework 7.1.0)

Trong hầu hết các tình huống ứng dụng, phần lớn bean trong container là [singleton](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-singleton). Khi một singleton bean cần cộng tác với một singleton bean khác, hoặc một bean không phải singleton cần cộng tác với một bean không phải singleton khác, bạn thường xử lý dependency bằng cách định nghĩa bean này là property của bean kia. Vấn đề nảy sinh khi vòng đời (lifecycle) của các bean khác nhau. Giả sử singleton bean A cần dùng bean B không phải singleton (prototype), có thể là ở mỗi lần gọi method trên A. Container chỉ tạo singleton bean A một lần, và do đó chỉ có một cơ hội duy nhất để gán các property. Container không thể cung cấp cho bean A một instance mới của bean B mỗi khi cần.

Một giải pháp là từ bỏ một phần inversion of control. Bạn có thể [làm cho bean A nhận biết container](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-aware) bằng cách implement interface `ApplicationContextAware`, và [gọi `getBean("B")` tới container](https://docs.spring.io/spring-framework/reference/core/beans/basics.html#beans-factory-client) để yêu cầu một instance bean B (thường là mới) mỗi khi bean A cần. Ví dụ sau cho thấy cách tiếp cận này:

**Java**

```java
package fiona.apple;

// Spring-API imports
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * A class that uses a stateful Command-style class to perform
 * some processing.
 */
public class CommandManager implements ApplicationContextAware {

	private ApplicationContext applicationContext;

	public Object process(Map commandState) {
		// grab a new instance of the appropriate Command
		Command command = createCommand();
		// set the state on the (hopefully brand new) Command instance
		command.setState(commandState);
		return command.execute();
	}

	protected Command createCommand() {
		// notice the Spring API dependency!
		return this.applicationContext.getBean("command", Command.class);
	}

	public void setApplicationContext(
			ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}
}
```

**Kotlin**

```kotlin
package fiona.apple

// Spring-API imports
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware

// A class that uses a stateful Command-style class to perform
// some processing.
class CommandManager : ApplicationContextAware {

	private lateinit var applicationContext: ApplicationContext

	fun process(commandState: Map<*, *>): Any {
		// grab a new instance of the appropriate Command
		val command = createCommand()
		// set the state on the (hopefully brand new) Command instance
		command.state = commandState
		return command.execute()
	}

	// notice the Spring API dependency!
	protected fun createCommand() =
			applicationContext.getBean("command", Command::class.java)

	override fun setApplicationContext(applicationContext: ApplicationContext) {
		this.applicationContext = applicationContext
	}
}
```

Cách làm trên không được mong muốn, vì code nghiệp vụ biết về và bị gắn chặt (coupled) với Spring Framework. Method Injection — một tính năng khá nâng cao của Spring IoC container — cho phép bạn xử lý trường hợp này một cách gọn gàng.

> Bạn có thể đọc thêm về động lực ra đời của Method Injection trong [bài blog này](https://spring.io/blog/2004/08/06/method-injection/).

<a id="beans-factory-lookup-method-injection"></a>
## Lookup Method Injection

Lookup method injection là khả năng của container ghi đè các method trên những bean do container quản lý và trả về kết quả tra cứu (lookup) một bean có tên khác trong container. Việc tra cứu thường liên quan tới một prototype bean, như trong tình huống được mô tả ở [phần trước](#beans-factory-method-injection). Spring Framework hiện thực method injection này bằng cách dùng kỹ thuật sinh bytecode của thư viện CGLIB để tạo động một subclass ghi đè method đó.

> **Ghi chú (Note)**
>
> * Để việc tạo subclass động này hoạt động, class mà Spring bean container tạo subclass không được là `final`, và method cần ghi đè cũng không được là `final`.
> * Unit test một class có method `abstract` đòi hỏi bạn tự tạo subclass của class đó và cung cấp một implementation stub cho method `abstract`.
> * Một giới hạn quan trọng nữa là lookup method không hoạt động với factory method, và đặc biệt không hoạt động với các method `@Bean` trong configuration class, vì trong trường hợp đó container không chịu trách nhiệm tạo instance và do đó không thể tạo ngay một subclass được sinh lúc runtime.

Trong trường hợp class `CommandManager` ở đoạn code trước, Spring container ghi đè động phần implementation của method `createCommand()`. Class `CommandManager` không có bất kỳ dependency nào vào Spring, như ví dụ đã được viết lại sau đây:

**Java**

```java
package fiona.apple;

// no more Spring imports!

public abstract class CommandManager {

	public Object process(Object commandState) {
		// grab a new instance of the appropriate Command interface
		Command command = createCommand();
		// set the state on the (hopefully brand new) Command instance
		command.setState(commandState);
		return command.execute();
	}

	// okay... but where is the implementation of this method?
	protected abstract Command createCommand();
}
```

**Kotlin**

```kotlin
package fiona.apple

// no more Spring imports!

abstract class CommandManager {

	fun process(commandState: Any): Any {
		// grab a new instance of the appropriate Command interface
		val command = createCommand()
		// set the state on the (hopefully brand new) Command instance
		command.state = commandState
		return command.execute()
	}

	// okay... but where is the implementation of this method?
	protected abstract fun createCommand(): Command
}
```

Trong class client chứa method cần được tiêm (ở đây là `CommandManager`), method cần được tiêm phải có chữ ký theo dạng sau:

```
<public|protected> [abstract] <return-type> theMethodName(no-arguments);
```

Nếu method là `abstract`, subclass được sinh động sẽ implement method đó. Ngược lại, subclass được sinh động sẽ ghi đè method cụ thể (concrete) đã định nghĩa trong class gốc. Xét ví dụ sau:

```xml
<!-- a stateful bean deployed as a prototype (non-singleton) -->
<bean id="myCommand" class="fiona.apple.AsyncCommand" scope="prototype">
	<!-- inject dependencies here as required -->
</bean>

<!-- commandManager uses myCommand prototype bean -->
<bean id="commandManager" class="fiona.apple.CommandManager">
	<lookup-method name="createCommand" bean="myCommand"/>
</bean>
```

Bean có định danh `commandManager` gọi method `createCommand()` của chính nó mỗi khi cần một instance mới của bean `myCommand`. Bạn phải cẩn thận deploy bean `myCommand` dưới dạng prototype nếu đó thực sự là điều cần thiết. Nếu nó là [singleton](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-singleton), cùng một instance của bean `myCommand` sẽ được trả về mỗi lần.

Ngoài ra, trong mô hình component dựa trên annotation, bạn có thể khai báo một lookup method thông qua annotation `@Lookup`, như ví dụ sau:

**Java**

```java
public abstract class CommandManager {

	public Object process(Object commandState) {
		Command command = createCommand();
		command.setState(commandState);
		return command.execute();
	}

	@Lookup("myCommand")
	protected abstract Command createCommand();
}
```

**Kotlin**

```kotlin
abstract class CommandManager {

	fun process(commandState: Any): Any {
		val command = createCommand()
		command.state = commandState
		return command.execute()
	}

	@Lookup("myCommand")
	protected abstract fun createCommand(): Command
}
```

Hoặc, theo cách tự nhiên hơn (idiomatic), bạn có thể dựa vào việc bean đích được phân giải theo kiểu trả về đã khai báo của lookup method:

**Java**

```java
public abstract class CommandManager {

	public Object process(Object commandState) {
		Command command = createCommand();
		command.setState(commandState);
		return command.execute();
	}

	@Lookup
	protected abstract Command createCommand();
}
```

**Kotlin**

```kotlin
abstract class CommandManager {

	fun process(commandState: Any): Any {
		val command = createCommand()
		command.state = commandState
		return command.execute()
	}

	@Lookup
	protected abstract fun createCommand(): Command
}
```

> **Mẹo (Tip)**
>
> Một cách khác để truy cập các bean đích có scope khác nhau là dùng điểm tiêm `ObjectFactory`/`Provider`. Xem [Scoped Beans as Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-other-injection).
>
> Bạn cũng có thể thấy `ServiceLocatorFactoryBean` (trong package `org.springframework.beans.factory.config`) hữu ích.

<a id="beans-factory-arbitrary-method-replacement"></a>
## Thay thế Method tùy ý (Arbitrary Method Replacement)

Một dạng method injection ít hữu ích hơn lookup method injection là khả năng thay thế các method tùy ý trong một bean được quản lý bằng một implementation method khác. Bạn có thể yên tâm bỏ qua phần còn lại của mục này cho tới khi thực sự cần tới chức năng này.

Với configuration metadata dạng XML, bạn có thể dùng phần tử `replaced-method` để thay thế một implementation method có sẵn bằng một implementation khác, cho một bean đã được deploy. Xét class sau, có một method tên `computeValue` mà ta muốn ghi đè:

**Java**

```java
public class MyValueCalculator {

	public String computeValue(String input) {
		// some real code...
	}

	// some other methods...
}
```

**Kotlin**

```kotlin
class MyValueCalculator {

	fun computeValue(input: String): String {
		// some real code...
	}

	// some other methods...
}
```

Một class implement interface `org.springframework.beans.factory.support.MethodReplacer` cung cấp định nghĩa method mới, như ví dụ sau:

**Java**

```java
/**
 * meant to be used to override the existing computeValue(String)
 * implementation in MyValueCalculator
 */
public class ReplacementComputeValue implements MethodReplacer {

	public Object reimplement(Object o, Method m, Object[] args) throws Throwable {
		// get the input value, work with it, and return a computed result
		String input = (String) args[0];
		...
		return ...;
	}
}
```

**Kotlin**

```kotlin
/**
 * meant to be used to override the existing computeValue(String)
 * implementation in MyValueCalculator
 */
class ReplacementComputeValue : MethodReplacer {

	override fun reimplement(obj: Any, method: Method, args: Array<out Any>): Any {
		// get the input value, work with it, and return a computed result
		val input = args[0] as String;
		...
		return ...;
	}
}
```

Bean definition để deploy class gốc và chỉ định việc ghi đè method sẽ trông giống ví dụ sau:

```xml
<bean id="myValueCalculator" class="x.y.z.MyValueCalculator">
	<!-- arbitrary method replacement -->
	<replaced-method name="computeValue" replacer="replacementComputeValue">
		<arg-type>String</arg-type>
	</replaced-method>
</bean>

<bean id="replacementComputeValue" class="a.b.c.ReplacementComputeValue"/>
```

Bạn có thể dùng một hoặc nhiều phần tử `<arg-type/>` bên trong phần tử `<replaced-method/>` để chỉ ra chữ ký của method đang bị ghi đè. Chữ ký tham số chỉ cần thiết nếu method bị overload và có nhiều biến thể trong class. Để tiện lợi, chuỗi kiểu của một tham số có thể là một chuỗi con của tên kiểu đầy đủ. Ví dụ, tất cả các chuỗi sau đều khớp với `java.lang.String`:

```
java.lang.String
String
Str
```

Vì số lượng tham số thường đã đủ để phân biệt giữa các lựa chọn có thể có, lối tắt này giúp bạn tiết kiệm nhiều thao tác gõ, bằng cách cho phép bạn chỉ gõ chuỗi ngắn nhất khớp với một kiểu tham số.
