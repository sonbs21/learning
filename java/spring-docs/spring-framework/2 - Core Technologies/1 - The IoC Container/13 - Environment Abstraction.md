# Trừu tượng Environment (Environment Abstraction)

> Nguồn: [Environment Abstraction](https://docs.spring.io/spring-framework/reference/core/beans/environment.html) (Spring Framework 7.1.0)

Interface [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/env/Environment.html) là một lớp trừu tượng được tích hợp trong container, mô hình hóa hai khía cạnh then chốt của môi trường ứng dụng: [profile](#beans-definition-profiles) và [property](#beans-property-source-abstraction).

Profile là một nhóm logic có tên gồm các bean definition, chỉ được đăng ký với container nếu profile đó đang active (được kích hoạt). Bean có thể được gán cho một profile dù được định nghĩa bằng XML hay bằng annotation. Vai trò của object `Environment` đối với profile là xác định những profile nào (nếu có) đang active, và những profile nào (nếu có) nên active theo mặc định.

Property đóng vai trò quan trọng trong hầu hết mọi ứng dụng và có thể đến từ nhiều nguồn: file properties, JVM system property, biến môi trường hệ thống, JNDI, tham số servlet context, các object `Properties` tùy biến, object `Map`, v.v. Vai trò của object `Environment` đối với property là cung cấp cho người dùng một service interface tiện lợi để cấu hình các nguồn property (property source) và phân giải property từ chúng.

<a id="beans-definition-profiles"></a>
## Bean Definition Profile

Bean definition profile cung cấp một cơ chế trong container lõi cho phép đăng ký các bean khác nhau trong các môi trường khác nhau. Từ "môi trường" có thể mang nghĩa khác nhau với những người dùng khác nhau, và tính năng này có thể giúp nhiều tình huống sử dụng, bao gồm:

* Làm việc với một datasource in-memory khi phát triển, so với tra cứu cùng datasource đó từ JNDI khi ở môi trường QA hoặc production.
* Chỉ đăng ký hạ tầng giám sát (monitoring) khi deploy ứng dụng vào môi trường đo hiệu năng.
* Đăng ký các implementation bean tùy chỉnh cho bản deploy của khách hàng A so với khách hàng B.

Xét tình huống đầu tiên trong một ứng dụng thực tế cần một `DataSource`. Trong môi trường test, cấu hình có thể trông như sau:

**Java**

```java
@Bean
public DataSource dataSource() {
	return new EmbeddedDatabaseBuilder()
		.setType(EmbeddedDatabaseType.HSQL)
		.addScript("my-schema.sql")
		.addScript("my-test-data.sql")
		.build();
}
```

**Kotlin**

```kotlin
@Bean
fun dataSource(): DataSource {
	return EmbeddedDatabaseBuilder()
			.setType(EmbeddedDatabaseType.HSQL)
			.addScript("my-schema.sql")
			.addScript("my-test-data.sql")
			.build()
}
```

Giờ hãy xem ứng dụng này có thể được deploy vào môi trường QA hoặc production như thế nào, giả sử datasource của ứng dụng được đăng ký với thư mục JNDI của application server production. Bean `dataSource` giờ trông như sau:

**Java**

```java
@Bean(destroyMethod = "")
public DataSource dataSource() throws Exception {
	Context ctx = new InitialContext();
	return (DataSource) ctx.lookup("java:comp/env/jdbc/datasource");
}
```

**Kotlin**

```kotlin
@Bean(destroyMethod = "")
fun dataSource(): DataSource {
	val ctx = InitialContext()
	return ctx.lookup("java:comp/env/jdbc/datasource") as DataSource
}
```

Vấn đề là làm sao chuyển đổi giữa hai biến thể này dựa trên môi trường hiện tại. Theo thời gian, người dùng Spring đã nghĩ ra nhiều cách để làm điều này, thường dựa vào kết hợp biến môi trường hệ thống và các câu lệnh XML `<import/>` chứa token `${placeholder}`, được phân giải thành đường dẫn file cấu hình đúng tùy theo giá trị của một biến môi trường. Bean definition profile là một tính năng của container lõi cung cấp giải pháp cho vấn đề này.

Nếu khái quát hóa tình huống ở ví dụ trên về các bean definition đặc thù theo môi trường, ta đi tới nhu cầu đăng ký một số bean definition trong một số ngữ cảnh nhưng không trong các ngữ cảnh khác. Bạn có thể nói rằng bạn muốn đăng ký một profile bean definition nhất định trong tình huống A và một profile khác trong tình huống B. Ta bắt đầu bằng việc cập nhật cấu hình để phản ánh nhu cầu này.

<a id="beans-definition-profiles-java"></a>
### Sử dụng `@Profile`

Annotation [`@Profile`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Profile.html) cho phép bạn chỉ ra rằng một component đủ điều kiện để đăng ký khi một hoặc nhiều profile được chỉ định đang active. Dùng ví dụ trên, ta có thể viết lại cấu hình `dataSource` như sau:

**Java**

```java
@Configuration
@Profile("development")
public class StandaloneDataConfig {

	@Bean
	public DataSource dataSource() {
		return new EmbeddedDatabaseBuilder()
			.setType(EmbeddedDatabaseType.HSQL)
			.addScript("classpath:com/bank/config/sql/schema.sql")
			.addScript("classpath:com/bank/config/sql/test-data.sql")
			.build();
	}
}
```

**Kotlin**

```kotlin
@Configuration
@Profile("development")
class StandaloneDataConfig {

	@Bean
	fun dataSource(): DataSource {
		return EmbeddedDatabaseBuilder()
				.setType(EmbeddedDatabaseType.HSQL)
				.addScript("classpath:com/bank/config/sql/schema.sql")
				.addScript("classpath:com/bank/config/sql/test-data.sql")
				.build()
	}
}
```

**Java**

```java
@Configuration
@Profile("production")
public class JndiDataConfig {

	@Bean(destroyMethod = "") (1)
	public DataSource dataSource() throws Exception {
		Context ctx = new InitialContext();
		return (DataSource) ctx.lookup("java:comp/env/jdbc/datasource");
	}
}
```

1. `@Bean(destroyMethod = "")` tắt việc suy luận destroy method mặc định.

**Kotlin**

```kotlin
@Configuration
@Profile("production")
class JndiDataConfig {

	@Bean(destroyMethod = "") (1)
	fun dataSource(): DataSource {
		val ctx = InitialContext()
		return ctx.lookup("java:comp/env/jdbc/datasource") as DataSource
	}
}
```

1. `@Bean(destroyMethod = "")` tắt việc suy luận destroy method mặc định.

> **Ghi chú (Note)**
>
> Như đã đề cập, với các method `@Bean`, bạn thường chọn tra cứu JNDI bằng code, dùng các helper `JndiTemplate`/`JndiLocatorDelegate` của Spring hoặc dùng trực tiếp `InitialContext` của JNDI như trên, chứ không dùng biến thể `JndiObjectFactoryBean`, vốn buộc bạn khai báo kiểu trả về là kiểu `FactoryBean`.

Chuỗi profile có thể chứa một tên profile đơn giản (ví dụ `production`) hoặc một biểu thức profile. Biểu thức profile cho phép thể hiện logic profile phức tạp hơn (ví dụ `production & us-east`). Các toán tử sau được hỗ trợ trong biểu thức profile:

* `!`: phép `NOT` logic của profile
* `&`: phép `AND` logic của các profile
* `|`: phép `OR` logic của các profile

> **Ghi chú (Note)**
>
> Bạn không thể kết hợp toán tử `&` và `|` mà không dùng dấu ngoặc. Ví dụ, `production & us-east | eu-central` không phải biểu thức hợp lệ. Nó phải được viết là `production & (us-east | eu-central)`.

Bạn có thể dùng `@Profile` làm [meta-annotation](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html#beans-meta-annotations) để tạo một composed annotation tùy chỉnh. Ví dụ sau định nghĩa một annotation `@Production` tùy chỉnh mà bạn có thể dùng thay thế trực tiếp cho `@Profile("production")`:

**Java**

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Profile("production")
public @interface Production {
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@Profile("production")
annotation class Production
```

> **Mẹo (Tip)**
>
> Nếu một class `@Configuration` được đánh dấu `@Profile`, tất cả các method `@Bean` và annotation `@Import` gắn với class đó đều bị bỏ qua trừ khi một hoặc nhiều profile được chỉ định đang active. Nếu một class `@Component` hoặc `@Configuration` được đánh dấu `@Profile({"p1", "p2"})`, class đó không được đăng ký hay xử lý trừ khi profile 'p1' hoặc 'p2' đã được kích hoạt. Nếu một profile được thêm tiền tố toán tử NOT (`!`), phần tử có annotation chỉ được đăng ký nếu profile đó không active. Ví dụ, với `@Profile({"p1", "!p2"})`, việc đăng ký sẽ xảy ra nếu profile 'p1' active hoặc nếu profile 'p2' không active.

`@Profile` cũng có thể được khai báo ở cấp method để chỉ bao gồm một bean cụ thể của configuration class (ví dụ, cho các biến thể thay thế của một bean cụ thể), như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean("dataSource")
	@Profile("development") (1)
	public DataSource standaloneDataSource() {
		return new EmbeddedDatabaseBuilder()
			.setType(EmbeddedDatabaseType.HSQL)
			.addScript("classpath:com/bank/config/sql/schema.sql")
			.addScript("classpath:com/bank/config/sql/test-data.sql")
			.build();
	}

	@Bean("dataSource")
	@Profile("production") (2)
	public DataSource jndiDataSource() throws Exception {
		Context ctx = new InitialContext();
		return (DataSource) ctx.lookup("java:comp/env/jdbc/datasource");
	}
}
```

1. Method `standaloneDataSource` chỉ có trong profile `development`.
2. Method `jndiDataSource` chỉ có trong profile `production`.

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean("dataSource")
	@Profile("development") (1)
	fun standaloneDataSource(): DataSource {
		return EmbeddedDatabaseBuilder()
				.setType(EmbeddedDatabaseType.HSQL)
				.addScript("classpath:com/bank/config/sql/schema.sql")
				.addScript("classpath:com/bank/config/sql/test-data.sql")
				.build()
	}

	@Bean("dataSource")
	@Profile("production") (2)
	fun jndiDataSource() =
		InitialContext().lookup("java:comp/env/jdbc/datasource") as DataSource
}
```

1. Method `standaloneDataSource` chỉ có trong profile `development`.
2. Method `jndiDataSource` chỉ có trong profile `production`.

> **Ghi chú (Note)**
>
> Với `@Profile` trên các method `@Bean`, có thể xảy ra một tình huống đặc biệt: trong trường hợp các method `@Bean` overload có cùng tên method Java (tương tự overload constructor), điều kiện `@Profile` cần được khai báo nhất quán trên tất cả các method overload. Nếu các điều kiện không nhất quán, chỉ điều kiện trên khai báo đầu tiên trong số các method overload có tác dụng. Vì vậy, không thể dùng `@Profile` để chọn một method overload với chữ ký tham số cụ thể thay vì method khác. Việc phân giải giữa tất cả các factory method cho cùng một bean tuân theo thuật toán phân giải constructor của Spring lúc tạo bean.
>
> Nếu bạn muốn định nghĩa các bean thay thế với điều kiện profile khác nhau, hãy dùng các tên method Java khác nhau trỏ tới cùng một tên bean bằng thuộc tính name của `@Bean`, như ví dụ trên. Nếu các chữ ký tham số đều giống nhau (ví dụ, mọi biến thể đều là factory method không tham số), đây là cách duy nhất để biểu diễn sắp xếp như vậy trong một class Java hợp lệ ngay từ đầu (vì chỉ có thể có một method với một tên và chữ ký tham số cụ thể).

<a id="beans-definition-profiles-xml"></a>
### Profile cho Bean Definition dạng XML

Phần tương ứng trong XML là thuộc tính `profile` của phần tử `<beans>`. Cấu hình mẫu ở trên có thể được viết lại thành hai file XML như sau:

```xml
<beans profile="development"
	xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:jdbc="http://www.springframework.org/schema/jdbc"
	xsi:schemaLocation="...">

	<jdbc:embedded-database id="dataSource">
		<jdbc:script location="classpath:com/bank/config/sql/schema.sql"/>
		<jdbc:script location="classpath:com/bank/config/sql/test-data.sql"/>
	</jdbc:embedded-database>
</beans>
```

```xml
<beans profile="production"
	xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:jee="http://www.springframework.org/schema/jee"
	xsi:schemaLocation="...">

	<jee:jndi-lookup id="dataSource" jndi-name="java:comp/env/jdbc/datasource"/>
</beans>
```

Cũng có thể tránh việc tách file và lồng các phần tử `<beans/>` trong cùng một file, như ví dụ sau:

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:jdbc="http://www.springframework.org/schema/jdbc"
	xmlns:jee="http://www.springframework.org/schema/jee"
	xsi:schemaLocation="...">

	<!-- other bean definitions -->

	<beans profile="development">
		<jdbc:embedded-database id="dataSource">
			<jdbc:script location="classpath:com/bank/config/sql/schema.sql"/>
			<jdbc:script location="classpath:com/bank/config/sql/test-data.sql"/>
		</jdbc:embedded-database>
	</beans>

	<beans profile="production">
		<jee:jndi-lookup id="dataSource" jndi-name="java:comp/env/jdbc/datasource"/>
	</beans>
</beans>
```

`spring-bean.xsd` đã được ràng buộc để chỉ cho phép các phần tử như vậy nằm cuối cùng trong file. Điều này giúp mang lại sự linh hoạt mà không làm rối các file XML.

> **Ghi chú (Note)**
>
> Phần tương ứng trong XML không hỗ trợ các biểu thức profile mô tả ở trên. Tuy nhiên, có thể phủ định một profile bằng toán tử `!`. Cũng có thể áp dụng phép "and" logic bằng cách lồng các profile, như ví dụ sau:
>
> ```xml
> <beans xmlns="http://www.springframework.org/schema/beans"
> 	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
> 	xmlns:jdbc="http://www.springframework.org/schema/jdbc"
> 	xmlns:jee="http://www.springframework.org/schema/jee"
> 	xsi:schemaLocation="...">
>
> 	<!-- other bean definitions -->
>
> 	<beans profile="production">
> 		<beans profile="us-east">
> 			<jee:jndi-lookup id="dataSource" jndi-name="java:comp/env/jdbc/datasource"/>
> 		</beans>
> 	</beans>
> </beans>
> ```
>
> Trong ví dụ trên, bean `dataSource` được để lộ nếu cả hai profile `production` và `us-east` đều active.

<a id="beans-definition-profiles-enable"></a>
### Kích hoạt một Profile (Activating a Profile)

Giờ ta đã cập nhật cấu hình, ta vẫn cần chỉ cho Spring biết profile nào đang active. Nếu khởi động ứng dụng mẫu ngay bây giờ, ta sẽ thấy một `NoSuchBeanDefinitionException` bị ném ra, vì container không tìm thấy Spring bean tên `dataSource`.

Kích hoạt một profile có thể làm theo nhiều cách, nhưng đơn giản nhất là làm bằng code thông qua API `Environment`, có sẵn qua `ApplicationContext`. Ví dụ sau cho thấy cách làm:

**Java**

```java
AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
ctx.getEnvironment().setActiveProfiles("development");
ctx.register(SomeConfig.class, StandaloneDataConfig.class, JndiDataConfig.class);
ctx.refresh();
```

**Kotlin**

```kotlin
val ctx = AnnotationConfigApplicationContext().apply {
	environment.setActiveProfiles("development")
	register(SomeConfig::class.java, StandaloneDataConfig::class.java, JndiDataConfig::class.java)
	refresh()
}
```

Ngoài ra, bạn cũng có thể kích hoạt profile theo cách khai báo thông qua property `spring.profiles.active`, có thể được chỉ định qua biến môi trường hệ thống, JVM system property, tham số servlet context trong `web.xml`, hoặc thậm chí là một mục trong JNDI (xem [Trừu tượng `PropertySource`](#beans-property-source-abstraction)). Trong integration test, các profile active có thể được khai báo bằng annotation `@ActiveProfiles` trong module `spring-test` (xem [context configuration with environment profiles](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/env-profiles.html)).

Lưu ý rằng profile không phải là lựa chọn "hoặc cái này hoặc cái kia". Bạn có thể kích hoạt nhiều profile cùng lúc. Bằng code, bạn có thể truyền nhiều tên profile cho method `setActiveProfiles()`, vốn nhận varargs `String…`. Ví dụ sau kích hoạt nhiều profile:

**Java**

```java
ctx.getEnvironment().setActiveProfiles("profile1", "profile2");
```

**Kotlin**

```kotlin
ctx.getEnvironment().setActiveProfiles("profile1", "profile2")
```

Theo cách khai báo, `spring.profiles.active` có thể nhận một danh sách tên profile phân tách bằng dấu phẩy, như ví dụ sau:

```
-Dspring.profiles.active="profile1,profile2"
```

<a id="beans-definition-profiles-default"></a>
### Profile mặc định (Default Profile)

Profile mặc định là profile được bật nếu không có profile nào active. Xét ví dụ sau:

**Java**

```java
@Configuration
@Profile("default")
public class DefaultDataConfig {

	@Bean
	public DataSource dataSource() {
		return new EmbeddedDatabaseBuilder()
			.setType(EmbeddedDatabaseType.HSQL)
			.addScript("classpath:com/bank/config/sql/schema.sql")
			.build();
	}
}
```

**Kotlin**

```kotlin
@Configuration
@Profile("default")
class DefaultDataConfig {

	@Bean
	fun dataSource(): DataSource {
		return EmbeddedDatabaseBuilder()
				.setType(EmbeddedDatabaseType.HSQL)
				.addScript("classpath:com/bank/config/sql/schema.sql")
				.build()
	}
}
```

Nếu [không có profile nào active](#beans-definition-profiles-enable), `dataSource` sẽ được tạo. Bạn có thể xem đây là cách cung cấp định nghĩa mặc định cho một hoặc nhiều bean. Nếu có bất kỳ profile nào được bật, profile mặc định không được áp dụng.

Tên của profile mặc định là `default`. Bạn có thể đổi tên profile mặc định bằng `setDefaultProfiles()` trên `Environment` hoặc, theo cách khai báo, bằng property `spring.profiles.default`.

<a id="beans-property-source-abstraction"></a>
## Trừu tượng `PropertySource` (`PropertySource` Abstraction)

Trừu tượng `Environment` của Spring cung cấp các thao tác tìm kiếm trên một phân cấp nguồn property có thể cấu hình. Xét đoạn code sau:

**Java**

```java
ApplicationContext ctx = new GenericApplicationContext();
Environment env = ctx.getEnvironment();
boolean containsMyProperty = env.containsProperty("my-property");
System.out.println("Does my environment contain the 'my-property' property? " + containsMyProperty);
```

**Kotlin**

```kotlin
val ctx = GenericApplicationContext()
val env = ctx.environment
val containsMyProperty = env.containsProperty("my-property")
println("Does my environment contain the 'my-property' property? $containsMyProperty")
```

Trong đoạn trên, ta thấy một cách ở mức cao để hỏi Spring xem property `my-property` có được định nghĩa cho môi trường hiện tại hay không. Để trả lời câu hỏi này, object `Environment` thực hiện tìm kiếm trên một tập các object [`PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/env/PropertySource.html). `PropertySource` là một trừu tượng đơn giản trên bất kỳ nguồn cặp key-value nào, và [`StandardEnvironment`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/env/StandardEnvironment.html) của Spring được cấu hình với hai object PropertySource — một đại diện cho tập JVM system property (`System.getProperties()`) và một đại diện cho tập biến môi trường hệ thống (`System.getenv()`).

> **Ghi chú (Note)**
>
> Các nguồn property mặc định này có trong `StandardEnvironment`, dùng cho ứng dụng standalone. [`StandardServletEnvironment`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/web/context/support/StandardServletEnvironment.html) được bổ sung thêm các nguồn property mặc định khác, bao gồm servlet config, tham số servlet context, và một [`JndiPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jndi/JndiPropertySource.html) nếu có JNDI.

Cụ thể, khi bạn dùng `StandardEnvironment`, lời gọi `env.containsProperty("my-property")` trả về true nếu có system property `my-property` hoặc biến môi trường `my-property` lúc runtime.

> **Mẹo (Tip)**
>
> Việc tìm kiếm được thực hiện theo phân cấp. Mặc định, system property được ưu tiên hơn biến môi trường. Vì vậy, nếu property `my-property` tình cờ được đặt ở cả hai nơi khi gọi `env.getProperty("my-property")`, giá trị system property "thắng" và được trả về. Lưu ý rằng các giá trị property không được gộp (merge) mà bị ghi đè hoàn toàn bởi mục đứng trước.
>
> Với một `StandardServletEnvironment` thông thường, phân cấp đầy đủ như sau, với các mục có độ ưu tiên cao nhất ở trên cùng:
>
> * Tham số ServletConfig (nếu có — ví dụ, trong trường hợp context của `DispatcherServlet`)
> * Tham số ServletContext (các mục context-param trong web.xml)
> * Biến môi trường JNDI (các mục `java:comp/env/`)
> * JVM system property (đối số dòng lệnh `-D`)
> * Môi trường hệ thống JVM (biến môi trường của hệ điều hành)

Quan trọng nhất, toàn bộ cơ chế đều có thể cấu hình. Có thể bạn có một nguồn property tùy chỉnh muốn tích hợp vào việc tìm kiếm này. Để làm vậy, hãy implement và khởi tạo `PropertySource` của riêng bạn rồi thêm nó vào tập `PropertySources` của `Environment` hiện tại. Ví dụ sau cho thấy cách làm:

**Java**

```java
ConfigurableApplicationContext ctx = new GenericApplicationContext();
MutablePropertySources sources = ctx.getEnvironment().getPropertySources();
sources.addFirst(new MyPropertySource());
```

**Kotlin**

```kotlin
val ctx = GenericApplicationContext()
val sources = ctx.environment.propertySources
sources.addFirst(MyPropertySource())
```

Trong code trên, `MyPropertySource` được thêm với độ ưu tiên cao nhất trong việc tìm kiếm. Nếu nó chứa property `my-property`, property đó được phát hiện và trả về, thay cho mọi property `my-property` trong bất kỳ `PropertySource` nào khác. API [`MutablePropertySources`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/env/MutablePropertySources.html) cung cấp nhiều method cho phép thao tác chính xác trên tập nguồn property.

<a id="beans-using-propertysource"></a>
## Sử dụng `@PropertySource`

Annotation [`@PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/PropertySource.html) cung cấp một cơ chế khai báo tiện lợi để thêm một `PropertySource` vào `Environment` của Spring.

Cho một file tên `app.properties` chứa cặp key-value `testbean.name=myTestBean`, class `@Configuration` sau dùng `@PropertySource` sao cho lời gọi `testBean.getName()` trả về `myTestBean`:

**Java**

```java
@Configuration
@PropertySource("classpath:/com/myco/app.properties")
public class AppConfig {

 @Autowired
 Environment env;

 @Bean
 public TestBean testBean() {
  TestBean testBean = new TestBean();
  testBean.setName(env.getProperty("testbean.name"));
  return testBean;
 }
}
```

**Kotlin**

```kotlin
@Configuration
@PropertySource("classpath:/com/myco/app.properties")
class AppConfig {

	@Autowired
	private lateinit var env: Environment

	@Bean
	fun testBean() = TestBean().apply {
		name = env.getProperty("testbean.name")!!
	}
}
```

Mọi placeholder `${…}` có trong vị trí tài nguyên của `@PropertySource` đều được phân giải dựa trên tập nguồn property đã được đăng ký với environment, như ví dụ sau:

**Java**

```java
@Configuration
@PropertySource("classpath:/com/${my.placeholder:default/path}/app.properties")
public class AppConfig {

 @Autowired
 Environment env;

 @Bean
 public TestBean testBean() {
  TestBean testBean = new TestBean();
  testBean.setName(env.getProperty("testbean.name"));
  return testBean;
 }
}
```

**Kotlin**

```kotlin
@Configuration
@PropertySource("classpath:/com/\${my.placeholder:default/path}/app.properties")
class AppConfig {

	@Autowired
	private lateinit var env: Environment

	@Bean
	fun testBean() = TestBean().apply {
		name = env.getProperty("testbean.name")!!
	}
}
```

Giả sử `my.placeholder` có mặt trong một trong các nguồn property đã đăng ký (ví dụ system property hoặc biến môi trường), placeholder được phân giải thành giá trị tương ứng. Nếu không, `default/path` được dùng làm mặc định. Nếu không chỉ định mặc định và không thể phân giải property, một `IllegalArgumentException` sẽ bị ném ra.

> **Ghi chú (Note)**
>
> `@PropertySource` có thể được dùng như annotation lặp lại (repeatable). `@PropertySource` cũng có thể được dùng làm meta-annotation để tạo các composed annotation tùy chỉnh có ghi đè thuộc tính.

<a id="beans-placeholder-resolution-in-statements"></a>
## Phân giải Placeholder trong câu lệnh (Placeholder Resolution in Statements)

Trước đây, giá trị của placeholder trong các phần tử chỉ có thể được phân giải dựa trên JVM system property hoặc biến môi trường. Điều này không còn đúng nữa. Vì trừu tượng `Environment` được tích hợp khắp container, việc định tuyến phân giải placeholder qua nó là dễ dàng. Điều này có nghĩa là bạn có thể cấu hình quá trình phân giải theo bất kỳ cách nào bạn muốn. Bạn có thể thay đổi độ ưu tiên khi tìm kiếm qua system property và biến môi trường, hoặc loại bỏ chúng hoàn toàn. Bạn cũng có thể thêm các nguồn property của riêng mình khi thích hợp.

Cụ thể, câu lệnh sau hoạt động bất kể property `customer` được định nghĩa ở đâu, miễn là nó có trong `Environment`:

```xml
<beans>
	<import resource="com/bank/service/${customer}-config.xml"/>
</beans>
```
