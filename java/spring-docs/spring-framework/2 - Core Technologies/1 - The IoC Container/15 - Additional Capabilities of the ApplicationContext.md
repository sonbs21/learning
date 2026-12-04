# Các khả năng bổ sung của `ApplicationContext` (Additional Capabilities of the `ApplicationContext`)

> Nguồn: [Additional Capabilities of the `ApplicationContext`](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html) (Spring Framework 7.1.0)

Như đã bàn trong [phần giới thiệu chương](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html), package `org.springframework.beans.factory` cung cấp chức năng cơ bản để quản lý và thao tác với bean, kể cả bằng code. Package `org.springframework.context` bổ sung interface [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/ApplicationContext.html), kế thừa interface `BeanFactory`, đồng thời kế thừa thêm các interface khác để cung cấp chức năng bổ sung theo phong cách hướng application framework hơn. Nhiều người dùng `ApplicationContext` theo cách hoàn toàn khai báo, thậm chí không tạo nó bằng code, mà dựa vào các class hỗ trợ như `ContextLoader` để tự động khởi tạo một `ApplicationContext` như một phần của quá trình khởi động thông thường của ứng dụng web Jakarta EE.

Để tăng cường chức năng của `BeanFactory` theo phong cách hướng framework hơn, package context còn cung cấp các chức năng sau:

* Truy cập message theo kiểu i18n, thông qua interface `MessageSource`.
* Truy cập tài nguyên, như URL và file, thông qua interface `ResourceLoader`.
* Phát hành sự kiện (event publication), cụ thể là tới các bean implement interface `ApplicationListener`, thông qua interface `ApplicationEventPublisher`.
* Nạp nhiều context (có phân cấp), cho phép mỗi context tập trung vào một tầng cụ thể, như tầng web của ứng dụng, thông qua interface `HierarchicalBeanFactory`.

<a id="context-functionality-messagesource"></a>
## Quốc tế hóa với `MessageSource` (Internationalization using `MessageSource`)

Interface `ApplicationContext` kế thừa một interface tên `MessageSource` và do đó cung cấp chức năng quốc tế hóa ("i18n"). Spring cũng cung cấp interface `HierarchicalMessageSource`, có thể phân giải message theo phân cấp. Cùng nhau, các interface này tạo nền tảng để Spring thực hiện việc phân giải message. Các method định nghĩa trên các interface này gồm:

* `String getMessage(String code, Object[] args, String default, Locale loc)`: Method cơ bản dùng để lấy một message từ `MessageSource`. Khi không tìm thấy message cho locale chỉ định, message mặc định được dùng. Mọi đối số truyền vào trở thành giá trị thay thế, dùng chức năng `MessageFormat` của thư viện chuẩn.
* `String getMessage(String code, Object[] args, Locale loc)`: Về cơ bản giống method trước nhưng có một khác biệt: không thể chỉ định message mặc định. Nếu không tìm thấy message, một `NoSuchMessageException` bị ném ra.
* `String getMessage(MessageSourceResolvable resolvable, Locale locale)`: Tất cả các property dùng trong các method trên cũng được gói trong một class tên `MessageSourceResolvable`, mà bạn có thể dùng với method này.

Khi một `ApplicationContext` được nạp, nó tự động tìm một bean `MessageSource` định nghĩa trong context. Bean đó phải có tên `messageSource`. Nếu tìm thấy bean như vậy, mọi lời gọi tới các method trên được ủy quyền cho message source đó. Nếu không tìm thấy message source nào, `ApplicationContext` cố gắng tìm một context cha chứa bean cùng tên. Nếu có, nó dùng bean đó làm `MessageSource`. Nếu `ApplicationContext` không tìm được nguồn message nào, một `DelegatingMessageSource` rỗng được khởi tạo để có thể nhận các lời gọi tới các method định nghĩa ở trên.

Spring cung cấp ba implementation `MessageSource`: `ResourceBundleMessageSource`, `ReloadableResourceBundleMessageSource` và `StaticMessageSource`. Tất cả đều implement `HierarchicalMessageSource` để hỗ trợ message lồng nhau. `StaticMessageSource` hiếm khi được dùng nhưng cung cấp cách thêm message vào nguồn bằng code. Ví dụ sau cho thấy `ResourceBundleMessageSource`:

```xml
<beans>
	<bean id="messageSource"
			class="org.springframework.context.support.ResourceBundleMessageSource">
		<property name="basenames">
			<list>
				<value>format</value>
				<value>exceptions</value>
				<value>windows</value>
			</list>
		</property>
	</bean>
</beans>
```

Ví dụ giả định bạn có ba resource bundle tên `format`, `exceptions` và `windows` định nghĩa trong classpath. Mọi yêu cầu phân giải message đều được xử lý theo cách chuẩn của JDK là phân giải message thông qua các object `ResourceBundle`. Với mục đích của ví dụ, giả sử nội dung hai trong số các file resource bundle trên như sau:

```properties
# in format.properties
message=Alligators rock!
```

```properties
# in exceptions.properties
argument.required=The {0} argument is required.
```

Ví dụ tiếp theo cho thấy một chương trình chạy chức năng `MessageSource`. Hãy nhớ rằng mọi implementation `ApplicationContext` cũng là implementation `MessageSource`, nên có thể ép kiểu về interface `MessageSource`.

**Java**

```java
public static void main(String[] args) {
	MessageSource resources = new ClassPathXmlApplicationContext("beans.xml");
	String message = resources.getMessage("message", null, "Default", Locale.ENGLISH);
	System.out.println(message);
}
```

**Kotlin**

```kotlin
fun main() {
	val resources = ClassPathXmlApplicationContext("beans.xml")
	val message = resources.getMessage("message", null, "Default", Locale.ENGLISH)
	println(message)
}
```

Kết quả đầu ra của chương trình trên như sau:

```
Alligators rock!
```

Tóm lại, `MessageSource` được định nghĩa trong một file tên `beans.xml`, nằm ở gốc classpath. Bean definition `messageSource` tham chiếu tới một số resource bundle thông qua property `basenames`. Ba file được truyền trong danh sách cho property `basenames` tồn tại dưới dạng file ở gốc classpath và lần lượt tên là `format.properties`, `exceptions.properties` và `windows.properties`.

Ví dụ tiếp theo cho thấy các đối số được truyền vào việc tra cứu message. Các đối số này được chuyển thành object `String` và chèn vào các placeholder trong message tra cứu.

```xml
<beans>

	<!-- this MessageSource is being used in a web application -->
	<bean id="messageSource" class="org.springframework.context.support.ResourceBundleMessageSource">
		<property name="basename" value="exceptions"/>
	</bean>

	<!-- lets inject the above MessageSource into this POJO -->
	<bean id="example" class="com.something.Example">
		<property name="messages" ref="messageSource"/>
	</bean>

</beans>
```

**Java**

```java
public class Example {

	private MessageSource messages;

	public void setMessages(MessageSource messages) {
		this.messages = messages;
	}

	public void execute() {
		String message = this.messages.getMessage("argument.required",
			new Object [] {"userDao"}, "Required", Locale.ENGLISH);
		System.out.println(message);
	}
}
```

**Kotlin**

```kotlin
	class Example {

	lateinit var messages: MessageSource

	fun execute() {
		val message = messages.getMessage("argument.required",
				arrayOf("userDao"), "Required", Locale.ENGLISH)
		println(message)
	}
}
```

Kết quả đầu ra khi gọi method `execute()` như sau:

```
The userDao argument is required.
```

Về quốc tế hóa ("i18n"), các implementation `MessageSource` khác nhau của Spring tuân theo cùng quy tắc phân giải locale và fallback như `ResourceBundle` chuẩn của JDK. Nói ngắn gọn, tiếp tục với ví dụ `messageSource` định nghĩa trước đó, nếu bạn muốn phân giải message theo locale Anh (`en-GB`), bạn sẽ tạo các file lần lượt tên `format_en_GB.properties`, `exceptions_en_GB.properties` và `windows_en_GB.properties`.

Thông thường, việc phân giải locale được quản lý bởi môi trường bao quanh ứng dụng. Trong ví dụ sau, locale dùng để phân giải message (tiếng Anh-Anh) được chỉ định thủ công:

```properties
# in exceptions_en_GB.properties
argument.required=Ebagum lad, the ''{0}'' argument is required, I say, required.
```

**Java**

```java
public static void main(final String[] args) {
	MessageSource resources = new ClassPathXmlApplicationContext("beans.xml");
	String message = resources.getMessage("argument.required",
		new Object [] {"userDao"}, "Required", Locale.UK);
	System.out.println(message);
}
```

**Kotlin**

```kotlin
fun main() {
	val resources = ClassPathXmlApplicationContext("beans.xml")
	val message = resources.getMessage("argument.required",
			arrayOf("userDao"), "Required", Locale.UK)
	println(message)
}
```

Kết quả đầu ra khi chạy chương trình trên như sau:

```
Ebagum lad, the 'userDao' argument is required, I say, required.
```

Bạn cũng có thể dùng interface `MessageSourceAware` để lấy tham chiếu tới bất kỳ `MessageSource` nào đã được định nghĩa. Mọi bean định nghĩa trong một `ApplicationContext` mà implement interface `MessageSourceAware` đều được tiêm `MessageSource` của application context khi bean được tạo và cấu hình.

> **Ghi chú (Note)**
>
> Vì `MessageSource` của Spring dựa trên `ResourceBundle` của Java, nó không gộp các bundle có cùng base name, mà chỉ dùng bundle đầu tiên tìm thấy. Các message bundle sau có cùng base name bị bỏ qua.

> **Ghi chú (Note)**
>
> Thay thế cho `ResourceBundleMessageSource`, Spring cung cấp class `ReloadableResourceBundleMessageSource`. Biến thể này hỗ trợ cùng định dạng file bundle nhưng linh hoạt hơn implementation `ResourceBundleMessageSource` chuẩn dựa trên JDK. Đặc biệt, nó cho phép đọc file từ bất kỳ vị trí tài nguyên Spring nào (không chỉ từ classpath) và hỗ trợ nạp lại nóng (hot reloading) các file property của bundle (đồng thời cache chúng hiệu quả giữa các lần nạp). Xem javadoc của [`ReloadableResourceBundleMessageSource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/support/ReloadableResourceBundleMessageSource.html) để biết chi tiết.

<a id="context-functionality-events"></a>
## Sự kiện chuẩn và sự kiện tùy chỉnh (Standard and Custom Events)

Việc xử lý sự kiện trong `ApplicationContext` được cung cấp thông qua class `ApplicationEvent` và interface `ApplicationListener`. Nếu một bean implement interface `ApplicationListener` được deploy vào context, mỗi khi một `ApplicationEvent` được phát hành tới `ApplicationContext`, bean đó sẽ được thông báo. Về bản chất, đây là design pattern Observer chuẩn.

> **Mẹo (Tip)**
>
> Kể từ Spring 4.2, hạ tầng sự kiện đã được cải thiện đáng kể và cung cấp một [mô hình dựa trên annotation](#context-functionality-events-annotation) cũng như khả năng phát hành bất kỳ sự kiện tùy ý nào (tức là một object không nhất thiết kế thừa từ `ApplicationEvent`). Khi một object như vậy được phát hành, Spring sẽ gói nó trong một event cho bạn.

Bảng sau mô tả các sự kiện chuẩn mà Spring cung cấp:

**Bảng 1. Các sự kiện có sẵn (Built-in Events)**

| Sự kiện (Event) | Giải thích (Explanation) |
|---|---|
| `ContextRefreshedEvent` | Được phát hành khi `ApplicationContext` được khởi tạo hoặc refresh (ví dụ, bằng method `refresh()` trên interface `ConfigurableApplicationContext`). Ở đây, "được khởi tạo" nghĩa là mọi bean đã được nạp, các bean post-processor đã được phát hiện và kích hoạt, các singleton đã được khởi tạo trước, và object `ApplicationContext` sẵn sàng để dùng. Miễn là context chưa bị đóng, việc refresh có thể được kích hoạt nhiều lần, với điều kiện `ApplicationContext` được chọn thực sự hỗ trợ refresh "nóng" như vậy. Ví dụ, `XmlWebApplicationContext` hỗ trợ refresh nóng, nhưng `GenericApplicationContext` thì không. |
| `ContextStartedEvent` | Được phát hành khi `ApplicationContext` được khởi động bằng method `start()` trên interface `ConfigurableApplicationContext`. Ở đây, "được khởi động" nghĩa là mọi bean `Lifecycle` nhận được tín hiệu start tường minh. Thông thường, tín hiệu này được dùng để khởi động lại bean sau khi dừng tường minh, nhưng cũng có thể được dùng để khởi động các component chưa được cấu hình tự khởi động (ví dụ, các component chưa khởi động khi khởi tạo). |
| `ContextStoppedEvent` | Được phát hành khi `ApplicationContext` bị dừng bằng method `stop()` trên interface `ConfigurableApplicationContext`. Ở đây, "bị dừng" nghĩa là mọi bean `Lifecycle` nhận được tín hiệu stop tường minh. Một context đã dừng có thể được khởi động lại bằng lời gọi `start()`. |
| `ContextClosedEvent` | Được phát hành khi `ApplicationContext` đang bị đóng bằng method `close()` trên interface `ConfigurableApplicationContext` hoặc qua một JVM shutdown hook. Ở đây, "bị đóng" nghĩa là mọi singleton bean sẽ bị hủy. Khi context đã đóng, nó kết thúc vòng đời và không thể refresh hay khởi động lại. |
| `RequestHandledEvent` | Một sự kiện đặc thù cho web, báo cho mọi bean rằng một HTTP request đã được phục vụ. Sự kiện này được phát hành sau khi request hoàn tất. Sự kiện này chỉ áp dụng cho ứng dụng web dùng `DispatcherServlet` của Spring. |
| `ServletRequestHandledEvent` | Một subclass của `RequestHandledEvent`, bổ sung thông tin ngữ cảnh đặc thù cho Servlet. |

Bạn cũng có thể tạo và phát hành sự kiện tùy chỉnh của riêng mình. Ví dụ sau cho thấy một class đơn giản kế thừa base class `ApplicationEvent` của Spring:

**Java**

```java
public class BlockedListEvent extends ApplicationEvent {

	private final String address;
	private final String content;

	public BlockedListEvent(Object source, String address, String content) {
		super(source);
		this.address = address;
		this.content = content;
	}

	// accessor and other methods...
}
```

**Kotlin**

```kotlin
class BlockedListEvent(source: Any,
					val address: String,
					val content: String) : ApplicationEvent(source)
```

Để phát hành một `ApplicationEvent` tùy chỉnh, hãy gọi method `publishEvent()` trên một `ApplicationEventPublisher`. Thông thường, việc này được làm bằng cách tạo một class implement `ApplicationEventPublisherAware` và đăng ký nó làm Spring bean. Ví dụ sau cho thấy một class như vậy:

**Java**

```java
public class EmailService implements ApplicationEventPublisherAware {

	private List<String> blockedList;
	private ApplicationEventPublisher publisher;

	public void setBlockedList(List<String> blockedList) {
		this.blockedList = blockedList;
	}

	public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}

	public void sendEmail(String address, String content) {
		if (blockedList.contains(address)) {
			publisher.publishEvent(new BlockedListEvent(this, address, content));
			return;
		}
		// send email...
	}
}
```

**Kotlin**

```kotlin
class EmailService : ApplicationEventPublisherAware {

	private lateinit var blockedList: List<String>
	private lateinit var publisher: ApplicationEventPublisher

	fun setBlockedList(blockedList: List<String>) {
		this.blockedList = blockedList
	}

	override fun setApplicationEventPublisher(publisher: ApplicationEventPublisher) {
		this.publisher = publisher
	}

	fun sendEmail(address: String, content: String) {
		if (blockedList!!.contains(address)) {
			publisher!!.publishEvent(BlockedListEvent(this, address, content))
			return
		}
		// send email...
	}
}
```

Lúc cấu hình, Spring container phát hiện `EmailService` implement `ApplicationEventPublisherAware` và tự động gọi `setApplicationEventPublisher()`. Thực tế, tham số được truyền vào chính là Spring container. Bạn đang tương tác với application context thông qua interface `ApplicationEventPublisher` của nó.

Để nhận `ApplicationEvent` tùy chỉnh, bạn có thể tạo một class implement `ApplicationListener` và đăng ký nó làm Spring bean. Ví dụ sau cho thấy một class như vậy:

**Java**

```java
public class BlockedListNotifier implements ApplicationListener<BlockedListEvent> {

	private String notificationAddress;

	public void setNotificationAddress(String notificationAddress) {
		this.notificationAddress = notificationAddress;
	}

	public void onApplicationEvent(BlockedListEvent event) {
		// notify appropriate parties via notificationAddress...
	}
}
```

**Kotlin**

```kotlin
class BlockedListNotifier : ApplicationListener<BlockedListEvent> {

	lateinit var notificationAddress: String

	override fun onApplicationEvent(event: BlockedListEvent) {
		// notify appropriate parties via notificationAddress...
	}
}
```

Lưu ý rằng `ApplicationListener` được tham số hóa generic với kiểu sự kiện tùy chỉnh của bạn (`BlockedListEvent` trong ví dụ trên). Điều này có nghĩa là method `onApplicationEvent()` có thể giữ an toàn kiểu (type-safe), tránh mọi nhu cầu ép kiểu xuống (downcasting). Bạn có thể đăng ký bao nhiêu event listener tùy ý, nhưng lưu ý rằng, mặc định, các event listener nhận sự kiện một cách đồng bộ. Điều này có nghĩa là method `publishEvent()` bị chặn cho tới khi mọi listener xử lý xong sự kiện. Một lợi thế của cách tiếp cận đồng bộ và đơn luồng này là, khi một listener nhận sự kiện, nó hoạt động bên trong ngữ cảnh transaction của bên phát hành nếu có ngữ cảnh transaction. Nếu cần một chiến lược phát hành sự kiện khác, ví dụ xử lý sự kiện bất đồng bộ theo mặc định, hãy xem javadoc của interface [`ApplicationEventMulticaster`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/event/ApplicationEventMulticaster.html) và implementation [`SimpleApplicationEventMulticaster`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/event/SimpleApplicationEventMulticaster.html) của Spring để biết các tùy chọn cấu hình có thể áp dụng cho một bean definition "applicationEventMulticaster" tùy chỉnh. Trong những trường hợp này, ThreadLocal và logging context không được truyền sang cho việc xử lý sự kiện. Xem [phần Observability của `@EventListener`](https://docs.spring.io/spring-framework/reference/integration/observability.html#observability.application-events) để biết thêm về các vấn đề Observability.

Ví dụ sau cho thấy các bean definition dùng để đăng ký và cấu hình từng class ở trên:

```xml
<bean id="emailService" class="example.EmailService">
	<property name="blockedList">
		<list>
			<value>known.spammer@example.org</value>
			<value>known.hacker@example.org</value>
			<value>john.doe@example.org</value>
		</list>
	</property>
</bean>

<bean id="blockedListNotifier" class="example.BlockedListNotifier">
	<property name="notificationAddress" value="blockedlist@example.org"/>
</bean>

<!-- optional: a custom ApplicationEventMulticaster definition -->
<bean id="applicationEventMulticaster" class="org.springframework.context.event.SimpleApplicationEventMulticaster">
	<property name="taskExecutor" ref="..."/>
	<property name="errorHandler" ref="..."/>
</bean>
```

Gộp tất cả lại, khi method `sendEmail()` của bean `emailService` được gọi, nếu có email nào cần bị chặn, một sự kiện tùy chỉnh kiểu `BlockedListEvent` được phát hành. Bean `blockedListNotifier` được đăng ký là một `ApplicationListener` và nhận `BlockedListEvent`, lúc đó nó có thể thông báo cho các bên liên quan.

> **Ghi chú (Note)**
>
> Cơ chế sự kiện của Spring được thiết kế cho giao tiếp đơn giản giữa các Spring bean trong cùng một application context. Tuy nhiên, với các nhu cầu tích hợp doanh nghiệp phức tạp hơn, dự án [Spring Integration](https://spring.io/projects/spring-integration/) được duy trì riêng cung cấp hỗ trợ đầy đủ để xây dựng các kiến trúc hướng sự kiện, nhẹ, [hướng pattern](https://www.enterpriseintegrationpatterns.com), dựa trên mô hình lập trình Spring quen thuộc.

<a id="context-functionality-events-annotation"></a>
### Event Listener dựa trên annotation (Annotation-based Event Listeners)

Bạn có thể đăng ký một event listener trên bất kỳ method nào của một managed bean bằng annotation `@EventListener`. `BlockedListNotifier` có thể được viết lại như sau:

**Java**

```java
public class BlockedListNotifier {

	private String notificationAddress;

	public void setNotificationAddress(String notificationAddress) {
		this.notificationAddress = notificationAddress;
	}

	@EventListener
	public void processBlockedListEvent(BlockedListEvent event) {
		// notify appropriate parties via notificationAddress...
	}
}
```

**Kotlin**

```kotlin
class BlockedListNotifier {

	lateinit var notificationAddress: String

	@EventListener
	fun processBlockedListEvent(event: BlockedListEvent) {
		// notify appropriate parties via notificationAddress...
	}
}
```

> **Ghi chú (Note)**
>
> Đừng định nghĩa các bean như vậy là lazy, vì `ApplicationContext` sẽ tôn trọng điều đó và sẽ không đăng ký method để lắng nghe sự kiện.

Chữ ký method một lần nữa khai báo kiểu sự kiện mà nó lắng nghe, nhưng lần này với tên linh hoạt và không cần implement một listener interface cụ thể. Kiểu sự kiện cũng có thể được thu hẹp qua generic, miễn là kiểu sự kiện thực tế phân giải được tham số generic của bạn trong phân cấp implementation của nó.

Nếu method của bạn cần lắng nghe nhiều sự kiện hoặc bạn muốn định nghĩa nó không có tham số nào, các kiểu sự kiện cũng có thể được chỉ định trên chính annotation. Ví dụ sau cho thấy cách làm:

**Java**

```java
@EventListener({ContextStartedEvent.class, ContextRefreshedEvent.class})
public void handleContextStart() {
	// ...
}
```

**Kotlin**

```kotlin
@EventListener(ContextStartedEvent::class, ContextRefreshedEvent::class)
fun handleContextStart() {
	// ...
}
```

Cũng có thể thêm bộ lọc lúc runtime bằng thuộc tính `condition` của annotation, định nghĩa một [biểu thức `SpEL`](https://docs.spring.io/spring-framework/reference/core/expressions.html) phải khớp thì method mới thực sự được gọi cho một sự kiện cụ thể.

Ví dụ sau cho thấy notifier có thể được viết lại để chỉ được gọi nếu thuộc tính `content` của sự kiện bằng `my-event`:

**Java**

```java
@EventListener(condition = "#blEvent.content == 'my-event'")
public void processBlockedListEvent(BlockedListEvent blEvent) {
	// notify appropriate parties via notificationAddress...
}
```

**Kotlin**

```kotlin
@EventListener(condition = "#blEvent.content == 'my-event'")
fun processBlockedListEvent(blEvent: BlockedListEvent) {
	// notify appropriate parties via notificationAddress...
}
```

Mỗi biểu thức `SpEL` được đánh giá trên một context riêng. Bảng sau liệt kê các mục có sẵn trong context để bạn dùng cho việc xử lý sự kiện có điều kiện:

**Bảng 2. Metadata sự kiện có sẵn trong biểu thức SpEL**

| Tên (Name) | Vị trí (Location) | Mô tả (Description) | Ví dụ (Example) |
|---|---|---|---|
| Event | root object | `ApplicationEvent` thực tế. | `#root.event` hoặc `event` |
| Mảng đối số (Arguments array) | root object | Các đối số (dưới dạng mảng object) dùng để gọi method. | `#root.args` hoặc `args`; `args[0]` để truy cập đối số đầu tiên, v.v. |
| Tên đối số (Argument name) | evaluation context | Tên của một đối số method cụ thể. Nếu tên không có sẵn (ví dụ, vì code được biên dịch không có cờ `-parameters`), từng đối số cũng truy cập được bằng cú pháp `#a<#arg>`, trong đó `<#arg>` là chỉ số đối số (bắt đầu từ 0). | `#blEvent` hoặc `#a0` (bạn cũng có thể dùng ký hiệu tham số `#p0` hoặc `#p<#arg>` làm alias) |

Lưu ý rằng `#root.event` cho bạn truy cập sự kiện bên dưới, kể cả khi chữ ký method của bạn thực ra tham chiếu tới một object tùy ý đã được phát hành.

Nếu bạn cần phát hành một sự kiện như kết quả của việc xử lý sự kiện khác, bạn có thể đổi chữ ký method để trả về sự kiện cần được phát hành, như ví dụ sau:

**Java**

```java
@EventListener
public ListUpdateEvent handleBlockedListEvent(BlockedListEvent event) {
	// notify appropriate parties via notificationAddress and
	// then publish a ListUpdateEvent...
}
```

**Kotlin**

```kotlin
@EventListener
fun handleBlockedListEvent(event: BlockedListEvent): ListUpdateEvent {
	// notify appropriate parties via notificationAddress and
	// then publish a ListUpdateEvent...
}
```

> **Ghi chú (Note)**
>
> Tính năng này không được hỗ trợ cho [listener bất đồng bộ](#context-functionality-events-async).

Method `handleBlockedListEvent()` phát hành một `ListUpdateEvent` mới cho mỗi `BlockedListEvent` mà nó xử lý. Nếu bạn cần phát hành nhiều sự kiện, bạn có thể trả về một `Collection` hoặc một mảng sự kiện.

<a id="context-functionality-events-async"></a>
### Listener bất đồng bộ (Asynchronous Listeners)

Nếu bạn muốn một listener cụ thể xử lý sự kiện bất đồng bộ, bạn có thể tái sử dụng [hỗ trợ `@Async` thông thường](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-async). Ví dụ sau cho thấy cách làm:

**Java**

```java
@EventListener
@Async
public void processBlockedListEvent(BlockedListEvent event) {
	// BlockedListEvent is processed in a separate thread
}
```

**Kotlin**

```kotlin
@EventListener
@Async
fun processBlockedListEvent(event: BlockedListEvent) {
	// BlockedListEvent is processed in a separate thread
}
```

Hãy lưu ý các hạn chế sau khi dùng sự kiện bất đồng bộ:

* Nếu một event listener bất đồng bộ ném ra `Exception`, nó không được truyền tới bên gọi. Xem [`AsyncUncaughtExceptionHandler`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/interceptor/AsyncUncaughtExceptionHandler.html) để biết thêm chi tiết.
* Các method event listener bất đồng bộ không thể phát hành sự kiện tiếp theo bằng cách trả về giá trị. Nếu bạn cần phát hành sự kiện khác như kết quả của việc xử lý, hãy tiêm một [`ApplicationEventPublisher`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/ApplicationEventPublisher.html) để phát hành sự kiện thủ công.
* Mặc định, ThreadLocal và logging context không được truyền sang cho việc xử lý sự kiện. Xem [phần Observability của `@EventListener`](https://docs.spring.io/spring-framework/reference/integration/observability.html#observability.application-events) để biết thêm về các vấn đề Observability.

<a id="context-functionality-events-order"></a>
### Sắp thứ tự Listener (Ordering Listeners)

Nếu bạn cần một listener được gọi trước listener khác, bạn có thể thêm annotation `@Order` vào khai báo method, như ví dụ sau:

**Java**

```java
@EventListener
@Order(42)
public void processBlockedListEvent(BlockedListEvent event) {
	// notify appropriate parties via notificationAddress...
}
```

**Kotlin**

```kotlin
@EventListener
@Order(42)
fun processBlockedListEvent(event: BlockedListEvent) {
	// notify appropriate parties via notificationAddress...
}
```

<a id="context-functionality-events-generics"></a>
### Sự kiện generic (Generic Events)

Bạn cũng có thể dùng generic để định nghĩa thêm cấu trúc cho sự kiện. Hãy cân nhắc dùng một `EntityCreatedEvent<T>`, trong đó `T` là kiểu của entity thực tế vừa được tạo. Ví dụ, bạn có thể tạo định nghĩa listener sau để chỉ nhận `EntityCreatedEvent` cho một `Person`:

**Java**

```java
@EventListener
public void onPersonCreated(EntityCreatedEvent<Person> event) {
	// ...
}
```

**Kotlin**

```kotlin
@EventListener
fun onPersonCreated(event: EntityCreatedEvent<Person>) {
	// ...
}
```

Do type erasure (xóa kiểu lúc biên dịch), cách này chỉ hoạt động nếu sự kiện được phát ra phân giải được các tham số generic mà event listener lọc theo (tức là kiểu như `class PersonCreatedEvent extends EntityCreatedEvent<Person> { … }`).

Trong một số trường hợp, điều này có thể trở nên khá phiền phức nếu mọi sự kiện đều theo cùng cấu trúc (như trường hợp sự kiện ở ví dụ trên). Khi đó, bạn có thể implement `ResolvableTypeProvider` để hướng dẫn framework vượt ra ngoài những gì môi trường runtime cung cấp. Sự kiện sau cho thấy cách làm:

**Java**

```java
public class EntityCreatedEvent<T> extends ApplicationEvent implements ResolvableTypeProvider {

	public EntityCreatedEvent(T entity) {
		super(entity);
	}

	@Override
	public ResolvableType getResolvableType() {
		return ResolvableType.forClassWithGenerics(getClass(), ResolvableType.forInstance(getSource()));
	}
}
```

**Kotlin**

```kotlin
class EntityCreatedEvent<T>(entity: T) : ApplicationEvent(entity), ResolvableTypeProvider {

	override fun getResolvableType(): ResolvableType? {
		return ResolvableType.forClassWithGenerics(javaClass, ResolvableType.forInstance(getSource()))
	}
}
```

> **Mẹo (Tip)**
>
> Điều này hoạt động không chỉ với `ApplicationEvent` mà với bất kỳ object tùy ý nào bạn gửi đi như một sự kiện.

Cuối cùng, giống như các implementation `ApplicationListener` cổ điển, việc multicast thực tế diễn ra thông qua một `ApplicationEventMulticaster` dùng chung toàn context lúc runtime. Mặc định, đây là một `SimpleApplicationEventMulticaster` với việc phát hành sự kiện đồng bộ trong thread của bên gọi. Nó có thể được thay thế/tùy chỉnh thông qua một bean definition "applicationEventMulticaster", ví dụ để xử lý mọi sự kiện bất đồng bộ và/hoặc để xử lý exception của listener:

```java
@Bean
ApplicationEventMulticaster applicationEventMulticaster() {
	SimpleApplicationEventMulticaster multicaster = new SimpleApplicationEventMulticaster();
	multicaster.setTaskExecutor(...);
	multicaster.setErrorHandler(...);
	return multicaster;
}
```

<a id="context-functionality-resources"></a>
## Truy cập tiện lợi tài nguyên cấp thấp (Convenient Access to Low-level Resources)

Để dùng và hiểu application context một cách tối ưu, bạn nên làm quen với trừu tượng `Resource` của Spring, như mô tả trong [Resources](https://docs.spring.io/spring-framework/reference/core/resources.html).

Một application context là một `ResourceLoader`, có thể được dùng để nạp các object `Resource`. Về bản chất, `Resource` là phiên bản giàu tính năng hơn của class `java.net.URL` trong JDK. Thực tế, các implementation `Resource` gói một instance `java.net.URL` khi thích hợp. Một `Resource` có thể lấy tài nguyên cấp thấp từ hầu như mọi vị trí một cách trong suốt, bao gồm từ classpath, một vị trí trên filesystem, bất kỳ đâu mô tả được bằng URL chuẩn, và một số biến thể khác. Nếu chuỗi vị trí tài nguyên là một đường dẫn đơn giản không có tiền tố đặc biệt nào, nơi tài nguyên đó đến từ đâu sẽ đặc thù và phù hợp với kiểu application context thực tế.

Bạn có thể cấu hình một bean được deploy vào application context implement callback interface đặc biệt `ResourceLoaderAware`, để được tự động gọi lại lúc khởi tạo với chính application context được truyền vào làm `ResourceLoader`. Bạn cũng có thể để lộ các property kiểu `Resource`, dùng để truy cập tài nguyên tĩnh. Chúng được tiêm vào giống như mọi property khác. Bạn có thể chỉ định các property `Resource` đó dưới dạng đường dẫn `String` đơn giản và dựa vào việc tự động chuyển đổi từ các chuỗi văn bản đó sang object `Resource` thực tế khi bean được deploy.

Đường dẫn vị trí (hoặc các đường dẫn) truyền cho constructor của `ApplicationContext` thực chất là các chuỗi tài nguyên, và ở dạng đơn giản, được xử lý thích hợp theo implementation context cụ thể. Ví dụ, `ClassPathXmlApplicationContext` xử lý một đường dẫn vị trí đơn giản như một vị trí trong classpath. Bạn cũng có thể dùng đường dẫn vị trí (chuỗi tài nguyên) với các tiền tố đặc biệt để buộc nạp định nghĩa từ classpath hoặc một URL, bất kể kiểu context thực tế.

<a id="context-functionality-startup"></a>
## Theo dõi quá trình khởi động ứng dụng (Application Startup Tracking)

`ApplicationContext` quản lý vòng đời của ứng dụng Spring và cung cấp một mô hình lập trình phong phú xoay quanh các component. Do đó, các ứng dụng phức tạp có thể có đồ thị component và các giai đoạn khởi động phức tạp tương ứng.

Theo dõi các bước khởi động ứng dụng bằng các số đo (metric) cụ thể có thể giúp hiểu thời gian bị tiêu tốn ở đâu trong giai đoạn khởi động, nhưng cũng có thể được dùng như một cách để hiểu rõ hơn vòng đời context nói chung.

`AbstractApplicationContext` (và các subclass của nó) được gắn công cụ đo (instrumented) bằng một `ApplicationStartup`, thu thập dữ liệu `StartupStep` về các giai đoạn khởi động khác nhau:

* vòng đời application context (quét base package, quản lý config class)
* vòng đời bean (khởi tạo, smart initialization, post processing)
* xử lý application event

Đây là một ví dụ về instrumentation trong `AnnotationConfigApplicationContext`:

**Java**

```java
// create a startup step and start recording
try (StartupStep scanPackages = getApplicationStartup().start("spring.context.base-packages.scan")) {
       // add tagging information to the current step
       scanPackages.tag("packages", () -> Arrays.toString(basePackages));
       // perform the actual phase we're instrumenting
       this.scanner.scan(basePackages);
}
```

**Kotlin**

```kotlin
// create a startup step and start recording
getApplicationStartup().start("spring.context.base-packages.scan").use { scanPackages ->
	// add tagging information to the current step
	scanPackages.tag("packages") { Arrays.toString(basePackages) }
	// perform the actual phase we're instrumenting
	this.scanner.scan(basePackages)
}
```

Application context đã được gắn sẵn nhiều bước đo. Khi đã được ghi lại, các bước khởi động này có thể được thu thập, hiển thị và phân tích bằng các công cụ chuyên dụng. Để xem danh sách đầy đủ các bước khởi động hiện có, bạn có thể xem [phần phụ lục chuyên biệt](https://docs.spring.io/spring-framework/reference/core/appendix/application-startup-steps.html).

Implementation `ApplicationStartup` mặc định là một biến thể không làm gì (no-op), để giảm tối thiểu chi phí. Điều này có nghĩa là mặc định không có metric nào được thu thập khi ứng dụng khởi động. Spring Framework đi kèm một implementation để theo dõi các bước khởi động bằng Java Flight Recorder: `FlightRecorderApplicationStartup`. Để dùng biến thể này, bạn phải cấu hình một instance của nó cho `ApplicationContext` ngay sau khi context được tạo.

Lập trình viên cũng có thể dùng hạ tầng `ApplicationStartup` nếu họ cung cấp subclass `AbstractApplicationContext` của riêng mình, hoặc nếu họ muốn thu thập dữ liệu chính xác hơn.

> **Cảnh báo (Warning)**
>
> `ApplicationStartup` chỉ nhằm được dùng trong lúc khởi động ứng dụng và cho container lõi; nó hoàn toàn không phải là thứ thay thế cho Java profiler hoặc các thư viện metric như [Micrometer](https://micrometer.io).

Để bắt đầu thu thập `StartupStep` tùy chỉnh, các component có thể lấy instance `ApplicationStartup` trực tiếp từ application context, cho component implement `ApplicationStartupAware`, hoặc yêu cầu kiểu `ApplicationStartup` tại bất kỳ điểm tiêm nào.

> **Ghi chú (Note)**
>
> Lập trình viên không nên dùng namespace `"spring.*"` khi tạo các startup step tùy chỉnh. Namespace này được dành riêng cho việc dùng nội bộ của Spring và có thể thay đổi.

<a id="context-create"></a>
## Khởi tạo ApplicationContext tiện lợi cho ứng dụng Web (Convenient ApplicationContext Instantiation for Web Applications)

Bạn có thể tạo các instance `ApplicationContext` theo cách khai báo, ví dụ bằng một `ContextLoader`. Tất nhiên, bạn cũng có thể tạo instance `ApplicationContext` bằng code, dùng một trong các implementation `ApplicationContext`.

Bạn có thể đăng ký một `ApplicationContext` bằng `ContextLoaderListener`, như ví dụ sau:

```xml
<context-param>
	<param-name>contextConfigLocation</param-name>
	<param-value>/WEB-INF/daoContext.xml /WEB-INF/applicationContext.xml</param-value>
</context-param>

<listener>
	<listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
</listener>
```

Listener kiểm tra tham số `contextConfigLocation`. Nếu tham số không tồn tại, listener dùng `/WEB-INF/applicationContext.xml` làm mặc định. Khi tham số tồn tại, listener tách `String` bằng các ký tự phân cách định sẵn (dấu phẩy, dấu chấm phẩy và khoảng trắng) và dùng các giá trị làm vị trí để tìm application context. Các pattern đường dẫn kiểu Ant cũng được hỗ trợ. Ví dụ: `/WEB-INF/*Context.xml` (cho mọi file có tên kết thúc bằng `Context.xml` nằm trong thư mục `WEB-INF`) và `/WEB-INF/**/*Context.xml` (cho mọi file như vậy trong bất kỳ thư mục con nào của `WEB-INF`).
