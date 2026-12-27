# Kết hợp các cấu hình dựa trên Java (Composing Java-based Configurations)

> Nguồn: [Composing Java-based Configurations](https://docs.spring.io/spring-framework/reference/core/beans/java/composing-configuration-classes.html) (Spring Framework 7.1.0)

Tính năng cấu hình dựa trên Java của Spring cho phép bạn kết hợp (compose) các annotation, giúp giảm độ phức tạp của cấu hình.

<a id="beans-java-using-import"></a>
## Sử dụng annotation `@Import`

Giống như phần tử `<import/>` được dùng trong các file Spring XML để hỗ trợ mô-đun hóa cấu hình, annotation `@Import` cho phép nạp các định nghĩa `@Bean` từ một configuration class khác, như ví dụ sau:

**Java**

```java
@Configuration
public class ConfigA {

	@Bean
	public A a() {
		return new A();
	}
}

@Configuration
@Import(ConfigA.class)
public class ConfigB {

	@Bean
	public B b() {
		return new B();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class ConfigA {

	@Bean
	fun a() = A()
}

@Configuration
@Import(ConfigA::class)
class ConfigB {

	@Bean
	fun b() = B()
}
```

Giờ đây, thay vì phải chỉ định cả `ConfigA.class` và `ConfigB.class` khi khởi tạo context, chỉ cần cung cấp tường minh `ConfigB`, như ví dụ sau:

**Java**

```java
public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(ConfigB.class);

	// now both beans A and B will be available...
	A a = ctx.getBean(A.class);
	B b = ctx.getBean(B.class);
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = AnnotationConfigApplicationContext(ConfigB::class.java)

	// now both beans A and B will be available...
	val a = ctx.getBean<A>()
	val b = ctx.getBean<B>()
}
```

Cách tiếp cận này đơn giản hóa việc khởi tạo container, vì chỉ cần làm việc với một class, thay vì phải nhớ một số lượng có thể rất lớn các class `@Configuration` khi khởi tạo.

> **Mẹo (Tip)**
>
> Kể từ Spring Framework 4.2, `@Import` cũng hỗ trợ tham chiếu tới các component class thông thường, tương tự method `AnnotationConfigApplicationContext.register`. Điều này đặc biệt hữu ích nếu bạn muốn tránh component scanning, bằng cách dùng một vài configuration class làm điểm vào để định nghĩa tường minh mọi component.

<a id="beans-java-injecting-imported-beans"></a>
### Tiêm Dependency vào các định nghĩa `@Bean` được import

Ví dụ trên hoạt động nhưng quá đơn giản. Trong hầu hết các tình huống thực tế, các bean phụ thuộc lẫn nhau xuyên qua các configuration class. Khi dùng XML, đây không phải vấn đề, vì không có trình biên dịch tham gia, và bạn có thể khai báo `ref="someBean"` rồi tin rằng Spring sẽ xử lý khi khởi tạo container. Khi dùng các class `@Configuration`, trình biên dịch Java đặt ra ràng buộc cho mô hình cấu hình, ở chỗ các tham chiếu tới bean khác phải là cú pháp Java hợp lệ.

May mắn thay, giải quyết vấn đề này rất đơn giản. Như [đã bàn](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html#beans-java-dependencies), một method `@Bean` có thể có số lượng tham số tùy ý mô tả các dependency của bean. Xét tình huống thực tế hơn sau với nhiều class `@Configuration`, mỗi class phụ thuộc vào các bean khai báo trong class khác:

**Java**

```java
@Configuration
public class ServiceConfig {

	@Bean
	public TransferService transferService(AccountRepository accountRepository) {
		return new TransferServiceImpl(accountRepository);
	}
}

@Configuration
public class RepositoryConfig {

	@Bean
	public AccountRepository accountRepository(DataSource dataSource) {
		return new JdbcAccountRepository(dataSource);
	}
}

@Configuration
@Import({ServiceConfig.class, RepositoryConfig.class})
public class SystemTestConfig {

	@Bean
	public DataSource dataSource() {
		// return new DataSource
	}
}

public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(SystemTestConfig.class);
	// everything wires up across configuration classes...
	TransferService transferService = ctx.getBean(TransferService.class);
	transferService.transfer(100.00, "A123", "C456");
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

@Configuration
class ServiceConfig {

	@Bean
	fun transferService(accountRepository: AccountRepository): TransferService {
		return TransferServiceImpl(accountRepository)
	}
}

@Configuration
class RepositoryConfig {

	@Bean
	fun accountRepository(dataSource: DataSource): AccountRepository {
		return JdbcAccountRepository(dataSource)
	}
}

@Configuration
@Import(ServiceConfig::class, RepositoryConfig::class)
class SystemTestConfig {

	@Bean
	fun dataSource(): DataSource {
		// return new DataSource
	}
}

fun main() {
	val ctx = AnnotationConfigApplicationContext(SystemTestConfig::class.java)
	// everything wires up across configuration classes...
	val transferService = ctx.getBean<TransferService>()
	transferService.transfer(100.00, "A123", "C456")
}
```

Có một cách khác để đạt cùng kết quả. Hãy nhớ rằng các class `@Configuration` rốt cuộc cũng chỉ là một bean khác trong container: điều này có nghĩa là chúng có thể tận dụng việc tiêm `@Autowired` và `@Value` cùng các tính năng khác giống như mọi bean khác.

> **Cảnh báo (Warning)**
>
> Hãy đảm bảo các dependency bạn tiêm theo cách đó chỉ thuộc loại đơn giản nhất. Các class `@Configuration` được xử lý khá sớm trong quá trình khởi tạo context, và việc ép tiêm một dependency theo cách này có thể dẫn tới khởi tạo sớm ngoài ý muốn. Bất cứ khi nào có thể, hãy dùng việc tiêm qua tham số, như ví dụ trên.
>
> Tránh truy cập các bean định nghĩa cục bộ bên trong một method `@PostConstruct` trên cùng configuration class. Điều này thực chất dẫn tới tham chiếu vòng (circular reference), vì các method `@Bean` không static về ngữ nghĩa cần một instance configuration class đã khởi tạo đầy đủ để được gọi. Khi tham chiếu vòng bị cấm (ví dụ trong Spring Boot 2.6+), điều này có thể gây ra `BeanCurrentlyInCreationException`.
>
> Ngoài ra, hãy đặc biệt cẩn thận với các định nghĩa `BeanPostProcessor` và `BeanFactoryPostProcessor` thông qua `@Bean`. Chúng thường nên được khai báo là method `static @Bean`, không kích hoạt việc khởi tạo configuration class chứa chúng. Nếu không, `@Autowired` và `@Value` có thể không hoạt động trên chính configuration class, vì nó có thể được tạo thành instance bean sớm hơn [`AutowiredAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/annotation/AutowiredAnnotationBeanPostProcessor.html).

Ví dụ sau cho thấy cách một bean có thể được autowire vào một bean khác:

**Java**

```java
@Configuration
public class ServiceConfig {

	@Autowired
	private AccountRepository accountRepository;

	@Bean
	public TransferService transferService() {
		return new TransferServiceImpl(accountRepository);
	}
}

@Configuration
public class RepositoryConfig {

	private final DataSource dataSource;

	public RepositoryConfig(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Bean
	public AccountRepository accountRepository() {
		return new JdbcAccountRepository(dataSource);
	}
}

@Configuration
@Import({ServiceConfig.class, RepositoryConfig.class})
public class SystemTestConfig {

	@Bean
	public DataSource dataSource() {
		// return new DataSource
	}
}

public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(SystemTestConfig.class);
	// everything wires up across configuration classes...
	TransferService transferService = ctx.getBean(TransferService.class);
	transferService.transfer(100.00, "A123", "C456");
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

@Configuration
class ServiceConfig {

	@Autowired
	lateinit var accountRepository: AccountRepository

	@Bean
	fun transferService(): TransferService {
		return TransferServiceImpl(accountRepository)
	}
}

@Configuration
class RepositoryConfig(private val dataSource: DataSource) {

	@Bean
	fun accountRepository(): AccountRepository {
		return JdbcAccountRepository(dataSource)
	}
}

@Configuration
@Import(ServiceConfig::class, RepositoryConfig::class)
class SystemTestConfig {

	@Bean
	fun dataSource(): DataSource {
		// return new DataSource
	}
}

fun main() {
	val ctx = AnnotationConfigApplicationContext(SystemTestConfig::class.java)
	// everything wires up across configuration classes...
	val transferService = ctx.getBean<TransferService>()
	transferService.transfer(100.00, "A123", "C456")
}
```

> **Mẹo (Tip)**
>
> Lưu ý rằng không cần chỉ định `@Autowired` nếu bean đích chỉ định nghĩa một constructor.

#### Định danh đầy đủ các bean được import để dễ điều hướng (Fully-qualifying imported beans for ease of navigation)

Trong tình huống trên, dùng `@Autowired` hoạt động tốt và mang lại tính mô-đun mong muốn, nhưng việc xác định chính xác các bean definition được autowire được khai báo ở đâu vẫn còn hơi mơ hồ. Ví dụ, là một lập trình viên đang xem `ServiceConfig`, làm sao bạn biết chính xác bean `@Autowired AccountRepository` được khai báo ở đâu? Điều đó không tường minh trong code, và có thể như vậy cũng ổn. Lưu ý rằng hỗ trợ IDE [Spring Tools](https://spring.io/tools) cung cấp công cụ có thể vẽ đồ thị cho thấy mọi thứ được liên kết ra sao, có thể là tất cả những gì bạn cần. Ngoài ra, IDE Java của bạn có thể dễ dàng tìm mọi khai báo và chỗ dùng kiểu `AccountRepository` và nhanh chóng cho bạn thấy vị trí các method `@Bean` trả về kiểu đó.

Trong những trường hợp sự mơ hồ này không chấp nhận được và bạn muốn điều hướng trực tiếp trong IDE từ một class `@Configuration` sang class khác, hãy cân nhắc autowire chính các configuration class. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Configuration
public class ServiceConfig {

	@Autowired
	private RepositoryConfig repositoryConfig;

	@Bean
	public TransferService transferService() {
		// navigate 'through' the config class to the @Bean method!
		return new TransferServiceImpl(repositoryConfig.accountRepository());
	}
}
```

**Kotlin**

```kotlin
@Configuration
class ServiceConfig {

	@Autowired
	private lateinit var repositoryConfig: RepositoryConfig

	@Bean
	fun transferService(): TransferService {
		// navigate 'through' the config class to the @Bean method!
		return TransferServiceImpl(repositoryConfig.accountRepository())
	}
}
```

Trong tình huống trên, nơi `AccountRepository` được định nghĩa là hoàn toàn tường minh. Tuy nhiên, `ServiceConfig` giờ bị gắn chặt (tightly coupled) với `RepositoryConfig`. Đó là sự đánh đổi. Sự gắn chặt này có thể được giảm bớt phần nào bằng cách dùng các class `@Configuration` dựa trên interface hoặc abstract class. Xét ví dụ sau:

**Java**

```java
@Configuration
public class ServiceConfig {

	@Autowired
	private RepositoryConfig repositoryConfig;

	@Bean
	public TransferService transferService() {
		return new TransferServiceImpl(repositoryConfig.accountRepository());
	}
}

@Configuration
public interface RepositoryConfig {

	@Bean
	AccountRepository accountRepository();
}

@Configuration
public class DefaultRepositoryConfig implements RepositoryConfig {

	@Bean
	public AccountRepository accountRepository() {
		return new JdbcAccountRepository(...);
	}
}

@Configuration
@Import({ServiceConfig.class, DefaultRepositoryConfig.class})  // import the concrete config!
public class SystemTestConfig {

	@Bean
	public DataSource dataSource() {
		// return DataSource
	}

}

public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(SystemTestConfig.class);
	TransferService transferService = ctx.getBean(TransferService.class);
	transferService.transfer(100.00, "A123", "C456");
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

@Configuration
class ServiceConfig {

	@Autowired
	private lateinit var repositoryConfig: RepositoryConfig

	@Bean
	fun transferService(): TransferService {
		return TransferServiceImpl(repositoryConfig.accountRepository())
	}
}

@Configuration
interface RepositoryConfig {

	@Bean
	fun accountRepository(): AccountRepository
}

@Configuration
class DefaultRepositoryConfig : RepositoryConfig {

	@Bean
	fun accountRepository(): AccountRepository {
		return JdbcAccountRepository(...)
	}
}

@Configuration
@Import(ServiceConfig::class, DefaultRepositoryConfig::class)  // import the concrete config!
class SystemTestConfig {

	@Bean
	fun dataSource(): DataSource {
		// return DataSource
	}

}

fun main() {
	val ctx = AnnotationConfigApplicationContext(SystemTestConfig::class.java)
	val transferService = ctx.getBean<TransferService>()
	transferService.transfer(100.00, "A123", "C456")
}
```

Giờ `ServiceConfig` được gắn lỏng (loosely coupled) đối với `DefaultRepositoryConfig` cụ thể, và công cụ IDE có sẵn vẫn hữu ích: bạn có thể dễ dàng xem phân cấp kiểu của các implementation `RepositoryConfig`. Theo cách này, việc điều hướng các class `@Configuration` và dependency của chúng không khác gì quy trình thông thường khi điều hướng code dựa trên interface.

<a id="beans-java-startup"></a>
## Tác động tới việc khởi động các Singleton định nghĩa bằng `@Bean`

Nếu bạn muốn tác động tới thứ tự tạo lúc khởi động của một số singleton bean, hãy cân nhắc khai báo một số bean là `@Lazy` để tạo khi truy cập lần đầu thay vì lúc khởi động.

`@DependsOn` buộc một số bean khác được khởi tạo trước, đảm bảo các bean được chỉ định được tạo trước bean hiện tại, vượt ra ngoài những gì các dependency trực tiếp của bean hiện tại ngụ ý.

<a id="beans-java-startup-background"></a>
### Khởi tạo nền (Background Initialization)

Kể từ 6.2, có một tùy chọn khởi tạo nền: `@Bean(bootstrap=BACKGROUND)` cho phép chọn riêng các bean cụ thể để khởi tạo nền, bao gồm toàn bộ bước tạo bean cho mỗi bean như vậy khi context khởi động.

Các bean phụ thuộc có điểm tiêm không lười sẽ tự động chờ instance bean hoàn tất. Mọi việc khởi tạo nền thông thường đều bị buộc phải hoàn tất khi kết thúc quá trình khởi động context. Chỉ các bean được đánh dấu thêm `@Lazy` mới được phép hoàn tất muộn hơn (cho tới lần truy cập thực sự đầu tiên).

Khởi tạo nền thường đi kèm với các điểm tiêm `@Lazy` (hoặc `ObjectProvider`) trong các bean phụ thuộc. Nếu không, thread khởi động chính sẽ bị chặn khi một instance bean khởi tạo nền thực sự cần được tiêm sớm.

Dạng khởi động đồng thời này áp dụng cho từng bean riêng lẻ: nếu một bean như vậy phụ thuộc vào các bean khác, các bean đó cần đã được khởi tạo, hoặc đơn giản do được khai báo trước, hoặc thông qua `@DependsOn` — vốn buộc khởi tạo trong thread khởi động chính trước khi việc khởi tạo nền cho bean liên quan được kích hoạt.

> **Ghi chú (Note)**
>
> Phải khai báo một bean `bootstrapExecutor` kiểu `Executor` thì việc khởi động nền mới thực sự hoạt động. Nếu không, các dấu hiệu background sẽ bị bỏ qua lúc runtime.
>
> Bootstrap executor có thể là một executor có giới hạn chỉ dành cho mục đích khởi động, hoặc một thread pool dùng chung cho cả các mục đích khác.

<a id="beans-java-conditional"></a>
## Bao gồm có điều kiện các class `@Configuration` hoặc method `@Bean`

Thường hữu ích khi bật hoặc tắt có điều kiện toàn bộ một class `@Configuration` hoặc thậm chí từng method `@Bean`, dựa trên một trạng thái hệ thống tùy ý. Một ví dụ phổ biến là dùng annotation `@Profile` để chỉ kích hoạt bean khi một profile cụ thể đã được bật trong `Environment` của Spring (xem [Bean Definition Profiles](https://docs.spring.io/spring-framework/reference/core/beans/environment.html#beans-definition-profiles) để biết chi tiết).

Annotation `@Profile` thực chất được hiện thực bằng một annotation linh hoạt hơn nhiều tên là [`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Conditional.html). Annotation `@Conditional` chỉ ra các implementation `org.springframework.context.annotation.Condition` cụ thể cần được tham khảo trước khi một `@Bean` được đăng ký.

Các implementation của interface `Condition` cung cấp một method `matches(…)` trả về `true` hoặc `false`. Ví dụ, đoạn sau cho thấy implementation `Condition` thực tế dùng cho `@Profile`:

**Java**

```java
@Override
public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
	// Read the @Profile annotation attributes
	MultiValueMap<String, Object> attrs = metadata.getAllAnnotationAttributes(Profile.class.getName());
	if (attrs != null) {
		for (Object value : attrs.get("value")) {
			if (context.getEnvironment().matchesProfiles((String[]) value)) {
				return true;
			}
		}
		return false;
	}
	return true;
}
```

**Kotlin**

```kotlin
override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata): Boolean {
	// Read the @Profile annotation attributes
	val attrs = metadata.getAllAnnotationAttributes(Profile::class.java.name)
	if (attrs != null) {
		for (value in attrs["value"]!!) {
			if (context.environment.matchesProfiles(*value as Array<String>)) {
				return true
			}
		}
		return false
	}
	return true
}
```

Xem javadoc của [`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Conditional.html) để biết thêm chi tiết.

> **Ghi chú (Note)**
>
> Một annotation `@Conditional` khai báo trên class `@Configuration` bao ngoài chỉ được áp dụng cho việc đăng ký một class `@Configuration` lồng bên trong nếu class lồng được tiếp cận thông qua đệ quy của parser từ class bao ngoài, hoặc qua `@Import`. Nếu một class lồng được phát hiện độc lập với class bao ngoài — ví dụ qua `@ComponentScan` hoặc bằng cách đăng ký trực tiếp với application context — nó chỉ được xử lý theo các annotation `@Conditional` của chính nó. Vì vậy, nếu bạn muốn đảm bảo các annotation `@Conditional` giống nhau được áp dụng trong những tình huống như vậy, bạn phải khai báo lại các annotation liên quan trên class lồng, hoặc tách chúng thành một composed annotation áp dụng cho cả class bao ngoài lẫn class lồng.

<a id="beans-java-combining"></a>
## Kết hợp cấu hình Java và XML

Hỗ trợ class `@Configuration` của Spring không nhằm thay thế hoàn toàn 100% Spring XML. Một số tiện ích, chẳng hạn các namespace XML của Spring, vẫn là cách lý tưởng để cấu hình container. Trong các trường hợp XML tiện lợi hoặc cần thiết, bạn có lựa chọn: hoặc khởi tạo container theo cách "lấy XML làm trung tâm" (XML-centric), ví dụ dùng `ClassPathXmlApplicationContext`, hoặc khởi tạo theo cách "lấy Java làm trung tâm" (Java-centric) bằng `AnnotationConfigApplicationContext` và annotation `@ImportResource` để import XML khi cần.

<a id="beans-java-combining-xml-centric"></a>
### Dùng class `@Configuration` theo cách lấy XML làm trung tâm

Có thể bạn muốn khởi động Spring container từ XML và đưa các class `@Configuration` vào theo kiểu tùy biến (ad-hoc). Ví dụ, trong một codebase lớn hiện có dùng Spring XML, dễ hơn là tạo các class `@Configuration` khi cần và đưa chúng vào từ các file XML hiện có. Ở phần sau, chúng ta sẽ xem các lựa chọn để dùng class `@Configuration` trong tình huống "lấy XML làm trung tâm" như vậy.

#### Khai báo class `@Configuration` như phần tử `<bean/>` thông thường của Spring

Hãy nhớ rằng các class `@Configuration` rốt cuộc là bean definition trong container. Trong loạt ví dụ này, chúng ta tạo một class `@Configuration` tên `AppConfig` và đưa nó vào `system-test-config.xml` dưới dạng một định nghĩa `<bean/>`. Vì `<context:annotation-config/>` được bật, container nhận diện annotation `@Configuration` và xử lý đúng các method `@Bean` khai báo trong `AppConfig`.

Ví dụ sau cho thấy configuration class `AppConfig` bằng Java và Kotlin:

**Java**

```java
@Configuration
public class AppConfig {

	@Autowired
	private DataSource dataSource;

	@Bean
	public AccountRepository accountRepository() {
		return new JdbcAccountRepository(dataSource);
	}

	@Bean
	public TransferService transferService() {
		return new TransferServiceImpl(accountRepository());
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Autowired
	private lateinit var dataSource: DataSource

	@Bean
	fun accountRepository(): AccountRepository {
		return JdbcAccountRepository(dataSource)
	}

	@Bean
	fun transferService() = TransferService(accountRepository())
}
```

Ví dụ sau cho thấy một phần của file mẫu `system-test-config.xml`:

```xml
<beans>
	<!-- enable processing of annotations such as @Autowired and @Configuration -->
	<context:annotation-config/>

	<context:property-placeholder location="classpath:/com/acme/jdbc.properties"/>

	<bean class="com.acme.AppConfig"/>

	<bean class="org.springframework.jdbc.datasource.DriverManagerDataSource">
		<property name="url" value="${jdbc.url}"/>
		<property name="username" value="${jdbc.username}"/>
		<property name="password" value="${jdbc.password}"/>
	</bean>
</beans>
```

Ví dụ sau cho thấy một file `jdbc.properties` có thể có:

```properties
jdbc.url=jdbc:hsqldb:hsql://localhost/xdb
jdbc.username=sa
jdbc.password=
```

**Java**

```java
public static void main(String[] args) {
	ApplicationContext ctx = new ClassPathXmlApplicationContext("classpath:/com/acme/system-test-config.xml");
	TransferService transferService = ctx.getBean(TransferService.class);
	// ...
}
```

**Kotlin**

```kotlin
fun main() {
	val ctx = ClassPathXmlApplicationContext("classpath:/com/acme/system-test-config.xml")
	val transferService = ctx.getBean<TransferService>()
	// ...
}
```

> **Ghi chú (Note)**
>
> Trong file `system-test-config.xml`, `<bean/>` `AppConfig` không khai báo thuộc tính `id`. Dù khai báo cũng được chấp nhận, việc đó là không cần thiết, vì không có bean nào khác tham chiếu tới nó, và khó có khả năng nó được lấy tường minh từ container theo tên. Tương tự, bean `DataSource` chỉ được autowire theo kiểu, nên `id` bean tường minh không thực sự bắt buộc.

#### Dùng `<context:component-scan/>` để nhận các class `@Configuration`

Vì `@Configuration` được meta-annotate bằng `@Component`, các class gắn `@Configuration` tự động là ứng viên cho component scanning. Dùng cùng tình huống như ví dụ trước, chúng ta có thể định nghĩa lại `system-test-config.xml` để tận dụng component scanning. Lưu ý rằng, trong trường hợp này, không cần khai báo tường minh `<context:annotation-config/>`, vì `<context:component-scan/>` bật cùng chức năng.

Ví dụ sau cho thấy file `system-test-config.xml` đã sửa:

```xml
<beans>
	<!-- picks up and registers AppConfig as a bean definition -->
	<context:component-scan base-package="com.acme"/>

	<context:property-placeholder location="classpath:/com/acme/jdbc.properties"/>

	<bean class="org.springframework.jdbc.datasource.DriverManagerDataSource">
		<property name="url" value="${jdbc.url}"/>
		<property name="username" value="${jdbc.username}"/>
		<property name="password" value="${jdbc.password}"/>
	</bean>
</beans>
```

<a id="beans-java-combining-java-centric"></a>
### Dùng XML theo cách lấy class `@Configuration` làm trung tâm với `@ImportResource`

Trong các ứng dụng mà class `@Configuration` là cơ chế chính để cấu hình container, vẫn có thể cần dùng ít nhất một phần XML. Trong những tình huống đó, bạn có thể dùng `@ImportResource` và chỉ định nghĩa lượng XML vừa đủ cần thiết. Làm vậy đạt được cách tiếp cận "lấy Java làm trung tâm" để cấu hình container và giữ XML ở mức tối thiểu. Ví dụ sau (gồm một configuration class, một file XML định nghĩa bean, một file properties và method `main()`) cho thấy cách dùng annotation `@ImportResource` để có cấu hình "lấy Java làm trung tâm" dùng XML khi cần:

**Java**

```java
@Configuration
@ImportResource("classpath:/com/acme/properties-config.xml")
public class AppConfig {

	@Value("${jdbc.url}")
	private String url;

	@Value("${jdbc.username}")
	private String username;

	@Value("${jdbc.password}")
	private String password;

	@Bean
	public DataSource dataSource() {
		return new DriverManagerDataSource(url, username, password);
	}

	@Bean
	public AccountRepository accountRepository(DataSource dataSource) {
		return new JdbcAccountRepository(dataSource);
	}

	@Bean
	public TransferService transferService(AccountRepository accountRepository) {
		return new TransferServiceImpl(accountRepository);
	}

}
```

**Kotlin**

```kotlin
@Configuration
@ImportResource("classpath:/com/acme/properties-config.xml")
class AppConfig {

	@Value("\${jdbc.url}")
	private lateinit var url: String

	@Value("\${jdbc.username}")
	private lateinit var username: String

	@Value("\${jdbc.password}")
	private lateinit var password: String

	@Bean
	fun dataSource(): DataSource {
		return DriverManagerDataSource(url, username, password)
	}

	@Bean
	fun accountRepository(dataSource: DataSource): AccountRepository {
		return JdbcAccountRepository(dataSource)
	}

	@Bean
	fun transferService(accountRepository: AccountRepository): TransferService {
		return TransferServiceImpl(accountRepository)
	}

}
```

`properties-config.xml`

```xml
<beans>
	<context:property-placeholder location="classpath:/com/acme/jdbc.properties"/>
</beans>
```

`jdbc.properties`

```properties
jdbc.url=jdbc:hsqldb:hsql://localhost/xdb
jdbc.username=sa
jdbc.password=
```

**Java**

```java
public static void main(String[] args) {
	ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
	TransferService transferService = ctx.getBean(TransferService.class);
	// ...
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = AnnotationConfigApplicationContext(AppConfig::class.java)
	val transferService = ctx.getBean<TransferService>()
	// ...
}
```
