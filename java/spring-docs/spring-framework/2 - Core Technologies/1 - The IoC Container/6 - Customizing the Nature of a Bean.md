# Tùy biến bản chất của một Bean (Customizing the Nature of a Bean)

> Nguồn: [Customizing the Nature of a Bean](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html) (Spring Framework 7.1.0)

Spring Framework cung cấp một số interface mà bạn có thể dùng để tùy biến bản chất của một bean. Phần này nhóm chúng như sau:

* [Lifecycle Callback](#beans-factory-lifecycle)
* [`ApplicationContextAware` và `BeanNameAware`](#beans-factory-aware)
* [Các interface `Aware` khác](#aware-list)

<a id="beans-factory-lifecycle"></a>
## Lifecycle Callback (Callback vòng đời)

Để tương tác với việc container quản lý vòng đời bean, bạn có thể implement các interface `InitializingBean` và `DisposableBean` của Spring. Container gọi `afterPropertiesSet()` cho interface đầu và `destroy()` cho interface sau, để bean thực hiện một số hành động khi khởi tạo và khi hủy.

> **Mẹo (Tip)**
>
> Các annotation JSR-250 `@PostConstruct` và `@PreDestroy` nhìn chung được coi là cách làm tốt nhất (best practice) để nhận lifecycle callback trong một ứng dụng Spring hiện đại. Dùng các annotation này nghĩa là bean của bạn không bị gắn chặt với các interface đặc thù của Spring. Để biết chi tiết, xem [Using `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html).
>
> Nếu bạn không muốn dùng các annotation JSR-250 nhưng vẫn muốn bỏ sự gắn chặt, hãy cân nhắc dùng metadata `init-method` và `destroy-method` của bean definition.

Bên trong, Spring Framework dùng các implementation `BeanPostProcessor` để xử lý mọi callback interface mà nó tìm thấy và gọi các method thích hợp. Nếu bạn cần tính năng tùy chỉnh hoặc hành vi vòng đời khác mà Spring không cung cấp mặc định, bạn có thể tự implement một `BeanPostProcessor`. Để biết thêm thông tin, xem [Container Extension Points](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html).

Ngoài các callback khởi tạo và hủy, các object do Spring quản lý cũng có thể implement interface `Lifecycle`, để các object đó tham gia vào quá trình khởi động (startup) và tắt (shutdown), theo vòng đời của chính container.

Các interface lifecycle callback được mô tả trong phần này.

<a id="beans-factory-lifecycle-initializingbean"></a>
### Callback khởi tạo (Initialization Callbacks)

Interface `org.springframework.beans.factory.InitializingBean` cho phép một bean thực hiện công việc khởi tạo sau khi container đã gán mọi property cần thiết cho bean. Interface `InitializingBean` chỉ định một method duy nhất:

```java
void afterPropertiesSet() throws Exception;
```

Chúng tôi khuyên bạn không dùng interface `InitializingBean`, vì nó gắn code với Spring một cách không cần thiết. Thay vào đó, chúng tôi đề xuất dùng annotation [`@PostConstruct`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html) hoặc chỉ định một method khởi tạo POJO. Với configuration metadata dạng XML, bạn có thể dùng thuộc tính `init-method` để chỉ định tên của method có chữ ký void, không tham số. Với cấu hình Java, bạn có thể dùng thuộc tính `initMethod` của `@Bean`. Xem [Receiving Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html#beans-java-lifecycle-callbacks). Xét ví dụ sau:

```xml
<bean id="exampleInitBean" class="examples.ExampleBean" init-method="init"/>
```

**Java**

```java
public class ExampleBean {

	public void init() {
		// do some initialization work
	}
}
```

**Kotlin**

```kotlin
class ExampleBean {

	fun init() {
		// do some initialization work
	}
}
```

Ví dụ trên có tác dụng gần như hoàn toàn giống với ví dụ sau (gồm hai đoạn code):

```xml
<bean id="exampleInitBean" class="examples.AnotherExampleBean"/>
```

**Java**

```java
public class AnotherExampleBean implements InitializingBean {

	@Override
	public void afterPropertiesSet() {
		// do some initialization work
	}
}
```

**Kotlin**

```kotlin
class AnotherExampleBean : InitializingBean {

	override fun afterPropertiesSet() {
		// do some initialization work
	}
}
```

Tuy nhiên, ví dụ đầu tiên trong hai ví dụ trên không gắn code với Spring.

> **Ghi chú (Note)**
>
> Hãy lưu ý rằng `@PostConstruct` và các method khởi tạo nói chung được thực thi bên trong khóa tạo singleton (singleton creation lock) của container. Instance bean chỉ được coi là đã khởi tạo đầy đủ và sẵn sàng công bố cho các thành phần khác sau khi method `@PostConstruct` trả về. Những method khởi tạo riêng lẻ như vậy chỉ nhằm kiểm tra trạng thái cấu hình và có thể chuẩn bị một số cấu trúc dữ liệu dựa trên cấu hình đã cho, chứ không làm thêm hoạt động nào có truy cập bean bên ngoài. Nếu không, có nguy cơ xảy ra deadlock khi khởi tạo.
>
> Với tình huống cần kích hoạt hoạt động tốn kém sau khởi tạo, ví dụ các bước chuẩn bị database bất đồng bộ, bean của bạn nên implement `SmartInitializingSingleton.afterSingletonsInstantiated()` hoặc dựa vào sự kiện context refresh: implement `ApplicationListener<ContextRefreshedEvent>` hoặc khai báo annotation tương đương `@EventListener(ContextRefreshedEvent.class)`. Các biến thể này chạy sau khi mọi singleton thông thường đã khởi tạo xong và do đó nằm ngoài mọi khóa tạo singleton.
>
> Ngoài ra, bạn có thể implement interface `(Smart)Lifecycle` và tích hợp với cơ chế quản lý vòng đời tổng thể của container, bao gồm cơ chế tự khởi động (auto-startup), bước dừng trước khi hủy (pre-destroy stop), và các callback dừng/khởi động lại tiềm năng (xem bên dưới).

<a id="beans-factory-lifecycle-disposablebean"></a>
### Callback hủy (Destruction Callbacks)

Implement interface `org.springframework.beans.factory.DisposableBean` cho phép một bean nhận callback khi container chứa nó bị hủy. Interface `DisposableBean` chỉ định một method duy nhất:

```java
void destroy() throws Exception;
```

Chúng tôi khuyên bạn không dùng callback interface `DisposableBean`, vì nó gắn code với Spring một cách không cần thiết. Thay vào đó, chúng tôi đề xuất dùng annotation [`@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html) hoặc chỉ định một method chung được bean definition hỗ trợ. Với configuration metadata dạng XML, bạn có thể dùng thuộc tính `destroy-method` trên `<bean/>`. Với cấu hình Java, bạn có thể dùng thuộc tính `destroyMethod` của `@Bean`. Xem [Receiving Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html#beans-java-lifecycle-callbacks). Xét định nghĩa sau:

```xml
<bean id="exampleDestructionBean" class="examples.ExampleBean" destroy-method="cleanup"/>
```

**Java**

```java
public class ExampleBean {

	public void cleanup() {
		// do some destruction work (like releasing pooled connections)
	}
}
```

**Kotlin**

```kotlin
class ExampleBean {

	fun cleanup() {
		// do some destruction work (like releasing pooled connections)
	}
}
```

Định nghĩa trên có tác dụng gần như hoàn toàn giống với định nghĩa sau:

```xml
<bean id="exampleDestructionBean" class="examples.AnotherExampleBean"/>
```

**Java**

```java
public class AnotherExampleBean implements DisposableBean {

	@Override
	public void destroy() {
		// do some destruction work (like releasing pooled connections)
	}
}
```

**Kotlin**

```kotlin
class AnotherExampleBean : DisposableBean {

	override fun destroy() {
		// do some destruction work (like releasing pooled connections)
	}
}
```

Tuy nhiên, định nghĩa đầu tiên trong hai định nghĩa trên không gắn code với Spring.

Lưu ý rằng Spring cũng hỗ trợ suy luận (inference) destroy method, bằng cách phát hiện một method public `close` hoặc `shutdown`. Đây là hành vi mặc định cho các method `@Bean` trong configuration class Java, và tự động khớp với các implementation `java.lang.AutoCloseable` hoặc `java.io.Closeable`, cũng không gắn logic hủy với Spring.

> **Mẹo (Tip)**
>
> Để suy luận destroy method với XML, bạn có thể gán cho thuộc tính `destroy-method` của phần tử `<bean>` một giá trị đặc biệt `(inferred)`, chỉ thị Spring tự động phát hiện method public `close` hoặc `shutdown` trên bean class cho một bean definition cụ thể. Bạn cũng có thể đặt giá trị đặc biệt `(inferred)` này cho thuộc tính `default-destroy-method` của phần tử `<beans>` để áp dụng hành vi này cho cả một tập bean definition (xem [Method khởi tạo và hủy mặc định](#beans-factory-lifecycle-default-init-destroy-methods)).

> **Ghi chú (Note)**
>
> Với các giai đoạn tắt mở rộng, bạn có thể implement interface `Lifecycle` và nhận tín hiệu dừng sớm trước khi destroy method của bất kỳ singleton bean nào được gọi. Bạn cũng có thể implement `SmartLifecycle` cho một bước dừng có giới hạn thời gian, khi đó container sẽ chờ mọi xử lý dừng như vậy hoàn tất trước khi chuyển sang các destroy method.

<a id="beans-factory-lifecycle-default-init-destroy-methods"></a>
### Method khởi tạo và hủy mặc định (Default Initialization and Destroy Methods)

Khi bạn viết các callback method khởi tạo và hủy không dùng các callback interface đặc thù của Spring là `InitializingBean` và `DisposableBean`, bạn thường viết các method có tên như `init()`, `initialize()`, `dispose()`, v.v. Lý tưởng nhất là tên của các lifecycle callback method như vậy được chuẩn hóa trong toàn dự án, để mọi lập trình viên dùng cùng tên method và đảm bảo tính nhất quán.

Bạn có thể cấu hình Spring container "tìm" các callback method khởi tạo và hủy có tên định sẵn trên mọi bean. Điều này có nghĩa là bạn, với tư cách lập trình viên ứng dụng, có thể viết các class ứng dụng và dùng một callback khởi tạo tên `init()`, mà không phải cấu hình thuộc tính `init-method="init"` cho từng bean definition. Spring IoC container gọi method đó khi bean được tạo (và theo đúng hợp đồng lifecycle callback tiêu chuẩn [đã mô tả ở trên](#beans-factory-lifecycle)). Tính năng này cũng áp đặt một quy ước đặt tên nhất quán cho các callback method khởi tạo và hủy.

Giả sử các callback method khởi tạo của bạn tên là `init()` và các callback method hủy tên là `destroy()`. Khi đó class của bạn trông giống class trong ví dụ sau:

**Java**

```java
public class DefaultBlogService implements BlogService {

	private BlogDao blogDao;

	public void setBlogDao(BlogDao blogDao) {
		this.blogDao = blogDao;
	}

	// this is (unsurprisingly) the initialization callback method
	public void init() {
		if (this.blogDao == null) {
			throw new IllegalStateException("The [blogDao] property must be set.");
		}
	}
}
```

**Kotlin**

```kotlin
class DefaultBlogService : BlogService {

	private var blogDao: BlogDao? = null

	// this is (unsurprisingly) the initialization callback method
	fun init() {
		if (blogDao == null) {
			throw IllegalStateException("The [blogDao] property must be set.")
		}
	}
}
```

Sau đó bạn có thể dùng class đó trong một bean giống như sau:

```xml
<beans default-init-method="init">

	<bean id="blogService" class="com.something.DefaultBlogService">
		<property name="blogDao" ref="blogDao" />
	</bean>

</beans>
```

Sự có mặt của thuộc tính `default-init-method` trên phần tử `<beans/>` cấp cao nhất khiến Spring IoC container nhận diện một method tên `init` trên bean class là callback method khởi tạo. Khi một bean được tạo và lắp ráp, nếu bean class có method như vậy, nó sẽ được gọi vào thời điểm thích hợp.

Bạn có thể cấu hình các callback method hủy tương tự (tức là trong XML) bằng thuộc tính `default-destroy-method` trên phần tử `<beans/>` cấp cao nhất.

Khi các bean class có sẵn đã có các callback method được đặt tên khác với quy ước, bạn có thể ghi đè mặc định bằng cách chỉ định (tức là trong XML) tên method bằng các thuộc tính `init-method` và `destroy-method` của chính `<bean/>` đó.

Spring container đảm bảo rằng callback khởi tạo đã cấu hình được gọi ngay sau khi bean được cung cấp đầy đủ mọi dependency. Vì vậy, callback khởi tạo được gọi trên tham chiếu bean thô (raw), nghĩa là các AOP interceptor và những thứ tương tự chưa được áp dụng lên bean. Bean đích được tạo đầy đủ trước, rồi sau đó (ví dụ) một AOP proxy cùng chuỗi interceptor của nó mới được áp dụng. Nếu bean đích và proxy được định nghĩa riêng, code của bạn thậm chí có thể tương tác với bean đích thô, bỏ qua proxy. Do đó, sẽ là không nhất quán nếu áp dụng interceptor cho method `init`, vì làm vậy sẽ gắn vòng đời của bean đích với proxy hoặc interceptor của nó, và để lại ngữ nghĩa kỳ lạ khi code của bạn tương tác trực tiếp với bean đích thô.

<a id="beans-factory-lifecycle-combined-effects"></a>
### Kết hợp các cơ chế vòng đời (Combining Lifecycle Mechanisms)

Kể từ Spring 2.5, bạn có ba lựa chọn để kiểm soát hành vi vòng đời của bean:

* Các callback interface [`InitializingBean`](#beans-factory-lifecycle-initializingbean) và [`DisposableBean`](#beans-factory-lifecycle-disposablebean)
* Các method `init()` và `destroy()` tùy chỉnh
* Các [annotation `@PostConstruct` và `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html)
* Bạn có thể kết hợp các cơ chế này để kiểm soát một bean nhất định.

> **Ghi chú (Note)**
>
> Nếu nhiều cơ chế vòng đời được cấu hình cho một bean và mỗi cơ chế được cấu hình với một tên method khác nhau, thì mỗi method đã cấu hình được chạy theo thứ tự liệt kê sau ghi chú này. Tuy nhiên, nếu cùng một tên method được cấu hình — ví dụ `init()` cho method khởi tạo — cho nhiều hơn một cơ chế vòng đời, method đó chỉ chạy một lần, như đã giải thích ở [phần trước](#beans-factory-lifecycle-default-init-destroy-methods).

Nhiều cơ chế vòng đời được cấu hình cho cùng một bean, với các method khởi tạo khác nhau, được gọi theo thứ tự sau:

* Các method được gắn `@PostConstruct`
* `afterPropertiesSet()` như được định nghĩa bởi callback interface `InitializingBean`
* Một method `init()` được cấu hình tùy chỉnh

Các destroy method được gọi theo cùng thứ tự:

* Các method được gắn `@PreDestroy`
* `destroy()` như được định nghĩa bởi callback interface `DisposableBean`
* Một method `destroy()` được cấu hình tùy chỉnh

<a id="beans-factory-lifecycle-processor"></a>
### Callback khởi động và tắt (Startup and Shutdown Callbacks)

Interface `Lifecycle` định nghĩa các method thiết yếu cho bất kỳ object nào có yêu cầu vòng đời riêng (chẳng hạn khởi động và dừng một tiến trình chạy nền):

```java
public interface Lifecycle {

	void start();

	void stop();

	boolean isRunning();
}
```

Bất kỳ object nào do Spring quản lý đều có thể implement interface `Lifecycle`. Khi đó, khi chính `ApplicationContext` nhận tín hiệu start và stop (ví dụ, cho tình huống dừng/khởi động lại lúc runtime), nó lan truyền các lời gọi đó tới mọi implementation `Lifecycle` được định nghĩa trong context đó. Nó làm việc này bằng cách ủy quyền cho một `LifecycleProcessor`, như đoạn code sau:

```java
public interface LifecycleProcessor extends Lifecycle {

	void onRefresh();

	void onClose();
}
```

Lưu ý rằng bản thân `LifecycleProcessor` là một phần mở rộng của interface `Lifecycle`. Nó cũng thêm hai method khác để phản ứng khi context được refresh và được đóng.

> **Mẹo (Tip)**
>
> Lưu ý rằng interface `org.springframework.context.Lifecycle` thông thường là một hợp đồng đơn giản cho các thông báo start và stop tường minh, và không ngụ ý việc tự khởi động lúc context refresh. Để kiểm soát chi tiết việc tự khởi động và dừng êm (graceful) một bean cụ thể (bao gồm các phase khởi động và dừng), hãy cân nhắc implement interface mở rộng `org.springframework.context.SmartLifecycle`.
>
> Ngoài ra, xin lưu ý rằng thông báo stop không được đảm bảo đến trước việc hủy. Khi tắt bình thường, tất cả các bean `Lifecycle` trước tiên nhận thông báo stop rồi các callback hủy chung mới được lan truyền. Tuy nhiên, khi hot refresh trong suốt thời gian sống của context hoặc khi các lần thử refresh bị dừng, chỉ các destroy method được gọi.

Thứ tự các lời gọi khởi động và tắt có thể quan trọng. Nếu tồn tại quan hệ "depends-on" giữa hai object bất kỳ, phía phụ thuộc khởi động sau dependency của nó và dừng trước dependency của nó. Tuy nhiên, đôi khi các dependency trực tiếp không được biết. Bạn có thể chỉ biết rằng các object thuộc một kiểu nhất định nên khởi động trước các object thuộc kiểu khác. Trong những trường hợp đó, interface `SmartLifecycle` định nghĩa một lựa chọn khác, đó là method `getPhase()` được định nghĩa trên super-interface của nó, `Phased`. Đoạn sau cho thấy định nghĩa của interface `Phased`:

```java
public interface Phased {

	int getPhase();
}
```

Đoạn sau cho thấy định nghĩa của interface `SmartLifecycle`:

```java
public interface SmartLifecycle extends Lifecycle, Phased {

	boolean isAutoStartup();

	void stop(Runnable callback);
}
```

Khi khởi động, các object có phase thấp nhất khởi động trước. Khi dừng, thứ tự ngược lại được áp dụng. Vì vậy, một object implement `SmartLifecycle` có method `getPhase()` trả về `Integer.MIN_VALUE` sẽ nằm trong số những object khởi động đầu tiên và dừng cuối cùng. Ở đầu kia của dải giá trị, phase `Integer.MAX_VALUE` cho biết object nên được khởi động sau cùng và dừng đầu tiên (có lẽ vì nó phụ thuộc vào các tiến trình khác đang chạy). Khi xem xét giá trị phase, cũng quan trọng là phải biết phase mặc định của bất kỳ object `Lifecycle` "thông thường" nào không implement `SmartLifecycle` là `0`. Vì vậy, bất kỳ giá trị phase âm nào cho biết object nên khởi động trước các component tiêu chuẩn đó (và dừng sau chúng). Điều ngược lại đúng với bất kỳ giá trị phase dương nào.

Method stop được định nghĩa bởi `SmartLifecycle` nhận một callback. Mọi implementation phải gọi method `run()` của callback đó sau khi quá trình tắt của implementation đó hoàn tất. Điều này cho phép tắt bất đồng bộ khi cần thiết, vì implementation mặc định của interface `LifecycleProcessor`, `DefaultLifecycleProcessor`, chờ tối đa bằng giá trị timeout của nó để nhóm object trong mỗi phase gọi callback đó. Timeout mặc định cho mỗi phase là 30 giây. Bạn có thể ghi đè instance lifecycle processor mặc định bằng cách định nghĩa một bean tên `lifecycleProcessor` trong context. Nếu bạn chỉ muốn sửa timeout, định nghĩa như sau là đủ:

```xml
<bean id="lifecycleProcessor" class="org.springframework.context.support.DefaultLifecycleProcessor">
	<!-- timeout value in milliseconds -->
	<property name="timeoutPerShutdownPhase" value="10000"/>
</bean>
```

Như đã đề cập, interface `LifecycleProcessor` cũng định nghĩa các callback method cho việc refresh và đóng context. Callback đóng điều khiển quá trình tắt như thể `stop()` được gọi tường minh, nhưng nó xảy ra khi context đang đóng. Mặt khác, callback 'refresh' kích hoạt một tính năng khác của các bean `SmartLifecycle`. Khi context được refresh (sau khi mọi object đã được khởi tạo và khởi tạo xong), callback đó được gọi. Tại thời điểm đó, lifecycle processor mặc định kiểm tra giá trị boolean trả về bởi method `isAutoStartup()` của mỗi object `SmartLifecycle`. Nếu là `true`, object đó được khởi động ngay tại thời điểm đó thay vì chờ lời gọi tường minh tới method `start()` của context hoặc của chính nó (khác với context refresh, việc start context không tự động xảy ra với một implementation context tiêu chuẩn). Giá trị `phase` và mọi quan hệ "depends-on" quyết định thứ tự khởi động như đã mô tả ở trên.

<a id="beans-factory-shutdown"></a>
### Tắt Spring IoC Container một cách êm (graceful) trong ứng dụng không phải Web

> **Ghi chú (Note)**
>
> Phần này chỉ áp dụng cho ứng dụng không phải web. Các implementation `ApplicationContext` dựa trên web của Spring đã có sẵn code để tắt Spring IoC container một cách êm khi ứng dụng web liên quan bị tắt.

Nếu bạn dùng IoC container của Spring trong môi trường ứng dụng không phải web (ví dụ, trong môi trường desktop rich client), hãy đăng ký một shutdown hook với JVM. Làm vậy đảm bảo việc tắt diễn ra êm và gọi các destroy method liên quan trên các singleton bean để mọi tài nguyên được giải phóng. Bạn vẫn phải cấu hình và implement các destroy callback này đúng cách.

Để đăng ký shutdown hook, hãy gọi method `registerShutdownHook()` được khai báo trên interface `ConfigurableApplicationContext`, như ví dụ sau:

**Java**

```java
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public final class Boot {

	public static void main(final String[] args) throws Exception {
		ConfigurableApplicationContext ctx = new ClassPathXmlApplicationContext("beans.xml");

		// add a shutdown hook for the above context...
		ctx.registerShutdownHook();

		// app runs here...

		// main method exits, hook is called prior to the app shutting down...
	}
}
```

**Kotlin**

```kotlin
import org.springframework.context.support.ClassPathXmlApplicationContext

fun main() {
	val ctx = ClassPathXmlApplicationContext("beans.xml")

	// add a shutdown hook for the above context...
	ctx.registerShutdownHook()

	// app runs here...

	// main method exits, hook is called prior to the app shutting down...
}
```

<a id="beans-factory-thread-safety"></a>
### Thread Safety và khả năng hiển thị (Visibility)

Spring core container công bố các instance singleton đã tạo theo cách an toàn luồng (thread-safe), bảo vệ việc truy cập bằng một khóa singleton và đảm bảo khả năng hiển thị ở các thread khác.

Hệ quả là các bean class do ứng dụng cung cấp không phải lo lắng về khả năng hiển thị của trạng thái khởi tạo. Các field cấu hình thông thường không cần được đánh dấu `volatile` miễn là chúng chỉ bị thay đổi trong giai đoạn khởi tạo, mang lại đảm bảo hiển thị tương tự `final`, kể cả với trạng thái cấu hình dựa trên setter có thể thay đổi trong giai đoạn ban đầu đó. Nếu các field như vậy bị thay đổi sau giai đoạn tạo bean và lần công bố ban đầu tiếp theo, chúng cần được khai báo `volatile` hoặc được bảo vệ bằng một khóa chung mỗi khi truy cập.

Lưu ý rằng việc truy cập đồng thời vào trạng thái cấu hình như vậy trong các instance singleton bean, ví dụ với các instance controller hoặc repository, hoàn toàn an toàn luồng sau lần công bố ban đầu an toàn như vậy từ phía container. Điều này bao gồm cả các instance `FactoryBean` singleton thông thường, vốn cũng được xử lý bên trong khóa singleton chung.

Với các destruction callback, trạng thái cấu hình vẫn an toàn luồng, nhưng mọi trạng thái runtime tích lũy giữa lúc khởi tạo và lúc hủy nên được giữ trong các cấu trúc an toàn luồng (hoặc trong các field `volatile` với trường hợp đơn giản) theo hướng dẫn chung của Java.

Việc tích hợp `Lifecycle` sâu hơn như trình bày ở trên liên quan tới trạng thái có thể thay đổi lúc runtime, chẳng hạn một field `runnable`, cần được khai báo `volatile`. Mặc dù các lifecycle callback thông thường tuân theo một thứ tự nhất định, ví dụ callback start được đảm bảo chỉ xảy ra sau khi khởi tạo đầy đủ và callback stop chỉ xảy ra sau lần start đầu tiên, có một trường hợp đặc biệt với cách sắp xếp thông thường "stop trước destroy": rất khuyến khích rằng trạng thái nội bộ trong bất kỳ bean nào như vậy cũng cho phép một destroy callback ngay lập tức mà không có stop trước đó, vì điều này có thể xảy ra khi tắt bất thường sau một lần bootstrap bị hủy hoặc trong trường hợp stop timeout do một bean khác gây ra.

<a id="beans-factory-aware"></a>
## `ApplicationContextAware` và `BeanNameAware`

Khi một `ApplicationContext` tạo một instance object implement interface `org.springframework.context.ApplicationContextAware`, instance đó được cung cấp một tham chiếu tới `ApplicationContext` đó. Đoạn sau cho thấy định nghĩa của interface `ApplicationContextAware`:

```java
public interface ApplicationContextAware {

	void setApplicationContext(ApplicationContext applicationContext) throws BeansException;
}
```

Vì vậy, bean có thể thao tác bằng code với `ApplicationContext` đã tạo ra chúng, thông qua interface `ApplicationContext` hoặc bằng cách ép kiểu tham chiếu sang một subclass đã biết của interface này (chẳng hạn `ConfigurableApplicationContext`, cung cấp thêm chức năng). Một ứng dụng là lấy các bean khác bằng code. Đôi khi khả năng này hữu ích. Tuy nhiên, nhìn chung bạn nên tránh nó, vì nó gắn code với Spring và không theo phong cách Inversion of Control, nơi collaborator được cung cấp cho bean dưới dạng property. Các method khác của `ApplicationContext` cung cấp quyền truy cập tới tài nguyên file, phát hành application event và truy cập `MessageSource`. Các tính năng bổ sung này được mô tả trong [Additional Capabilities of the `ApplicationContext`](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html).

Autowiring là một cách khác để lấy tham chiếu tới `ApplicationContext`. Các chế độ autowiring truyền thống `constructor` và `byType` (như mô tả trong [Autowiring Collaborators](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html)) có thể cung cấp một dependency kiểu `ApplicationContext` cho tham số constructor hoặc tham số setter method tương ứng. Để linh hoạt hơn, bao gồm khả năng autowire field và method nhiều tham số, hãy dùng các tính năng autowiring dựa trên annotation. Nếu làm vậy, `ApplicationContext` được autowire vào một field, tham số constructor hoặc tham số method mong đợi kiểu `ApplicationContext`, nếu field, constructor hoặc method đó mang annotation `@Autowired`. Để biết thêm thông tin, xem [Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).

Khi một `ApplicationContext` tạo một class implement interface `org.springframework.beans.factory.BeanNameAware`, class đó được cung cấp một tham chiếu tới tên được định nghĩa trong object definition tương ứng của nó. Đoạn sau cho thấy định nghĩa của interface BeanNameAware:

```java
public interface BeanNameAware {

	void setBeanName(String name) throws BeansException;
}
```

Callback được gọi sau khi các property thông thường của bean được gán, nhưng trước một callback khởi tạo như `InitializingBean.afterPropertiesSet()` hoặc một init-method tùy chỉnh.

<a id="aware-list"></a>
## Các interface `Aware` khác

Ngoài `ApplicationContextAware` và `BeanNameAware` (đã bàn [ở trên](#beans-factory-aware)), Spring cung cấp nhiều callback interface `Aware` cho phép bean báo cho container biết rằng chúng cần một dependency hạ tầng nhất định. Theo quy tắc chung, tên interface cho biết kiểu dependency. Bảng sau tóm tắt các interface `Aware` quan trọng nhất:

*Bảng 1. Các interface Aware*

| Tên | Dependency được tiêm | Được giải thích trong… |
|---|---|---|
| `ApplicationContextAware` | `ApplicationContext` khai báo bean. | [`ApplicationContextAware` và `BeanNameAware`](#beans-factory-aware) |
| `ApplicationEventPublisherAware` | Event publisher của `ApplicationContext` bao quanh. | [Additional Capabilities of the `ApplicationContext`](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html) |
| `BeanClassLoaderAware` | Class loader dùng để nạp các bean class. | [Instantiating Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html#beans-factory-class) |
| `BeanFactoryAware` | `BeanFactory` khai báo bean. | [The `BeanFactory` API](https://docs.spring.io/spring-framework/reference/core/beans/beanfactory.html) |
| `BeanNameAware` | Tên của bean đang khai báo. | [`ApplicationContextAware` và `BeanNameAware`](#beans-factory-aware) |
| `LoadTimeWeaverAware` | Weaver được định nghĩa để xử lý định nghĩa class lúc nạp (load time). | [Load-time Weaving with AspectJ in the Spring Framework](https://docs.spring.io/spring-framework/reference/core/aop/using-aspectj.html#aop-aj-ltw) |
| `MessageSourceAware` | Chiến lược đã cấu hình để phân giải message (có hỗ trợ tham số hóa và quốc tế hóa). | [Additional Capabilities of the `ApplicationContext`](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html) |
| `NotificationPublisherAware` | Notification publisher của Spring JMX. | [Notifications](https://docs.spring.io/spring-framework/reference/integration/jmx/notifications.html) |
| `ResourceLoaderAware` | Loader đã cấu hình để truy cập cấp thấp tới tài nguyên. | [Resources](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-builder.html#webflux-client-builder-reactor-resources) |
| `ServletConfigAware` | `ServletConfig` hiện tại mà container đang chạy trong đó. Chỉ hợp lệ trong một Spring `ApplicationContext` hỗ trợ web. | [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html#mvc) |
| `ServletContextAware` | `ServletContext` hiện tại mà container đang chạy trong đó. Chỉ hợp lệ trong một Spring `ApplicationContext` hỗ trợ web. | [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html#mvc) |

Một lần nữa xin lưu ý rằng dùng các interface này sẽ gắn code của bạn với Spring API và không theo phong cách Inversion of Control. Vì vậy, chúng tôi khuyến nghị dùng chúng cho các bean hạ tầng cần truy cập container bằng code.
