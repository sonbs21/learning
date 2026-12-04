# Sử dụng annotation `@Bean` (Using the `@Bean` Annotation)

> Nguồn: [Using the `@Bean` Annotation](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html) (Spring Framework 7.1.0)

`@Bean` là một annotation cấp method và là bản tương tự trực tiếp của phần tử XML `<bean/>`. Annotation này hỗ trợ một số thuộc tính mà `<bean/>` cung cấp, chẳng hạn:

* [name](https://docs.spring.io/spring-framework/reference/core/beans/definition.html#beans-beanname)
* [init-method](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-initializingbean)
* [destroy-method](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-disposablebean)
* [autowiring](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html)

Bạn có thể dùng annotation `@Bean` trong một class gắn `@Configuration` hoặc gắn `@Component`.

<a id="beans-java-declaring-a-bean"></a>
## Khai báo một Bean (Declaring a Bean)

Để khai báo một bean, bạn có thể gắn annotation `@Bean` lên một method. Method này được dùng để đăng ký một bean definition trong `ApplicationContext`, với kiểu được chỉ định bởi kiểu trả về của method. Mặc định, tên bean trùng với tên method (trừ khi một [bean name generator](#beans-java-customizing-bean-naming) khác được cấu hình). Ví dụ sau cho thấy khai báo một method `@Bean`:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public TransferServiceImpl transferService() {
		return new TransferServiceImpl();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun transferService() = TransferServiceImpl()
}
```

Cấu hình trên hoàn toàn tương đương với đoạn Spring XML sau:

```xml
<beans>
	<bean id="transferService" class="com.acme.TransferServiceImpl"/>
</beans>
```

Cả hai khai báo đều tạo ra một bean tên `transferService` trong `ApplicationContext`, gắn với một instance object kiểu `TransferServiceImpl`, như hình minh họa dạng văn bản sau:

```
transferService -> com.acme.TransferServiceImpl
```

Bạn cũng có thể dùng default method để định nghĩa bean. Điều này cho phép kết hợp các cấu hình bean bằng cách implement các interface có bean definition trên default method.

**Java**

```java
public interface BaseConfig {

	@Bean
	default TransferServiceImpl transferService() {
		return new TransferServiceImpl();
	}
}

@Configuration
public class AppConfig implements BaseConfig {

}
```

Bạn cũng có thể khai báo method `@Bean` với kiểu trả về là interface (hoặc base class), như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public TransferService transferService() {
		return new TransferServiceImpl();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun transferService(): TransferService {
		return TransferServiceImpl()
	}
}
```

Tuy nhiên, điều này giới hạn khả năng dự đoán kiểu nâng cao ở kiểu interface đã chỉ định (`TransferService`). Khi đó, container chỉ biết kiểu đầy đủ (`TransferServiceImpl`) sau khi singleton bean liên quan đã được khởi tạo. Các singleton bean không lười được khởi tạo theo thứ tự khai báo, nên bạn có thể thấy kết quả khớp kiểu khác nhau tùy vào thời điểm một component khác cố khớp theo một kiểu không được khai báo (chẳng hạn `@Autowired TransferServiceImpl`, chỉ phân giải được sau khi bean `transferService` đã được khởi tạo).

> **Mẹo (Tip)**
>
> Nếu bạn luôn tham chiếu tới các kiểu của mình qua một service interface đã khai báo, kiểu trả về của `@Bean` có thể an toàn theo quyết định thiết kế đó. Tuy nhiên, với các component implement nhiều interface hoặc các component có thể được tham chiếu theo kiểu implementation, an toàn hơn là khai báo kiểu trả về cụ thể nhất có thể (ít nhất phải cụ thể như yêu cầu của các điểm tiêm tham chiếu tới bean của bạn).

<a id="beans-java-dependencies"></a>
## Dependency của Bean (Bean Dependencies)

Một method gắn `@Bean` có thể có số lượng tham số tùy ý, mô tả các dependency cần để xây dựng bean đó. Ví dụ, nếu `TransferService` cần một `AccountRepository`, ta có thể hiện thực dependency đó bằng một tham số method, như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public TransferService transferService(AccountRepository accountRepository) {
		return new TransferServiceImpl(accountRepository);
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun transferService(accountRepository: AccountRepository): TransferService {
		return TransferServiceImpl(accountRepository)
	}
}
```

Cơ chế phân giải gần như giống hệt dependency injection dựa trên constructor. Xem [phần liên quan](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html#beans-constructor-injection) để biết thêm chi tiết.

<a id="beans-java-lifecycle-callbacks"></a>
## Nhận Lifecycle Callback (Receiving Lifecycle Callbacks)

Mọi class được định nghĩa bằng annotation `@Bean` đều hỗ trợ các lifecycle callback thông thường và có thể dùng các annotation `@PostConstruct` và `@PreDestroy` của JSR-250. Xem [JSR-250 annotations](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html) để biết thêm chi tiết.

Các callback [vòng đời](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html) thông thường của Spring cũng được hỗ trợ đầy đủ. Nếu một bean implement `InitializingBean`, `DisposableBean` hoặc `Lifecycle`, các method tương ứng của chúng sẽ được container gọi.

Bộ interface `*Aware` tiêu chuẩn (chẳng hạn [BeanFactoryAware](https://docs.spring.io/spring-framework/reference/core/beans/beanfactory.html), [BeanNameAware](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-aware), [MessageSourceAware](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-messagesource), [ApplicationContextAware](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-aware), v.v.) cũng được hỗ trợ đầy đủ.

Annotation `@Bean` hỗ trợ chỉ định các callback method khởi tạo và hủy tùy ý, giống như các thuộc tính `init-method` và `destroy-method` trên phần tử `bean` của Spring XML, như ví dụ sau:

**Java**

```java
public class BeanOne {

	public void init() {
		// initialization logic
	}
}

public class BeanTwo {

	public void cleanup() {
		// destruction logic
	}
}

@Configuration
public class AppConfig {

	@Bean(initMethod = "init")
	public BeanOne beanOne() {
		return new BeanOne();
	}

	@Bean(destroyMethod = "cleanup")
	public BeanTwo beanTwo() {
		return new BeanTwo();
	}
}
```

**Kotlin**

```kotlin
class BeanOne {

	fun init() {
		// initialization logic
	}
}

class BeanTwo {

	fun cleanup() {
		// destruction logic
	}
}

@Configuration
class AppConfig {

	@Bean(initMethod = "init")
	fun beanOne() = BeanOne()

	@Bean(destroyMethod = "cleanup")
	fun beanTwo() = BeanTwo()
}
```

> **Ghi chú (Note)**
>
> Mặc định, các bean định nghĩa bằng cấu hình Java có method public `close` hoặc `shutdown` sẽ tự động được đăng ký một destruction callback. Nếu bạn có method public `close` hoặc `shutdown` và không muốn nó được gọi khi container tắt, bạn có thể thêm `@Bean(destroyMethod = "")` vào bean definition để tắt chế độ mặc định `(inferred)`.
>
> Bạn có thể muốn làm vậy theo mặc định với một tài nguyên lấy qua JNDI, vì vòng đời của nó được quản lý bên ngoài ứng dụng. Đặc biệt, hãy đảm bảo luôn làm vậy với `DataSource`, vì nó được biết là gây vấn đề trên các application server Jakarta EE.
>
> Ví dụ sau cho thấy cách ngăn destruction callback tự động cho một `DataSource`:
>
> **Java**
>
> ```java
> @Bean(destroyMethod = "")
> public DataSource dataSource() throws NamingException {
> 	return (DataSource) jndiTemplate.lookup("MyDS");
> }
> ```
>
> **Kotlin**
>
> ```kotlin
> @Bean(destroyMethod = "")
> fun dataSource(): DataSource {
> 	return jndiTemplate.lookup("MyDS") as DataSource
> }
> ```
>
> Ngoài ra, với các method `@Bean`, bạn thường dùng tra cứu JNDI bằng code, hoặc dùng các helper `JndiTemplate` hay `JndiLocatorDelegate` của Spring, hoặc dùng trực tiếp `InitialContext` của JNDI, chứ không dùng biến thể `JndiObjectFactoryBean` (vốn buộc bạn khai báo kiểu trả về là kiểu `FactoryBean` thay vì kiểu đích thực tế, khiến khó dùng hơn cho các lời gọi tham chiếu chéo trong các method `@Bean` khác muốn tham chiếu tới tài nguyên được cung cấp ở đây).

Trong trường hợp `BeanOne` ở ví dụ phía trên ghi chú trên, cũng hoàn toàn hợp lệ nếu gọi trực tiếp method `init()` trong lúc khởi tạo, như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public BeanOne beanOne() {
		BeanOne beanOne = new BeanOne();
		beanOne.init();
		return beanOne;
	}

	// ...
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun beanOne() = BeanOne().apply {
		init()
	}

	// ...
}
```

> **Mẹo (Tip)**
>
> Khi làm việc trực tiếp trong Java, bạn có thể làm bất cứ điều gì bạn muốn với object và không phải lúc nào cũng cần dựa vào vòng đời của container.

<a id="beans-java-specifying-bean-scope"></a>
## Chỉ định Scope cho Bean (Specifying Bean Scope)

Spring có annotation `@Scope` để bạn có thể chỉ định scope của một bean.

<a id="beans-java-available-scopes"></a>
### Sử dụng annotation `@Scope`

Bạn có thể chỉ định rằng các bean định nghĩa bằng annotation `@Bean` nên có một scope cụ thể. Bạn có thể dùng bất kỳ scope tiêu chuẩn nào được nêu trong phần [Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html).

Scope mặc định là `singleton`, nhưng bạn có thể ghi đè bằng annotation `@Scope`, như ví dụ sau:

**Java**

```java
@Configuration
public class MyConfiguration {

	@Bean
	@Scope("prototype")
	public Encryptor encryptor() {
		// ...
	}
}
```

**Kotlin**

```kotlin
@Configuration
class MyConfiguration {

	@Bean
	@Scope("prototype")
	fun encryptor(): Encryptor {
		// ...
	}
}
```

<a id="beans-java-scoped-proxy"></a>
### `@Scope` và `scoped-proxy`

Spring cung cấp một cách tiện lợi để làm việc với các dependency có scope thông qua [scoped proxy](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-other-injection). Cách dễ nhất để tạo proxy như vậy khi dùng cấu hình XML là phần tử `<aop:scoped-proxy/>`. Cấu hình bean trong Java bằng annotation `@Scope` cung cấp hỗ trợ tương đương với thuộc tính `proxyMode`. Mặc định là `ScopedProxyMode.DEFAULT`, thường cho biết không tạo scoped proxy nào trừ khi một mặc định khác đã được cấu hình ở cấp chỉ thị component-scan. Bạn có thể chỉ định `ScopedProxyMode.TARGET_CLASS`, `ScopedProxyMode.INTERFACES` hoặc `ScopedProxyMode.NO`.

Nếu bạn chuyển ví dụ scoped proxy từ tài liệu tham khảo XML (xem [scoped proxy](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-other-injection)) sang `@Bean` bằng Java, nó trông như sau:

**Java**

```java
// an HTTP Session-scoped bean exposed as a proxy
@Bean
@SessionScope
public UserPreferences userPreferences() {
	return new UserPreferences();
}

@Bean
public Service userService() {
	UserService service = new SimpleUserService();
	// a reference to the proxied userPreferences bean
	service.setUserPreferences(userPreferences());
	return service;
}
```

**Kotlin**

```kotlin
// an HTTP Session-scoped bean exposed as a proxy
@Bean
@SessionScope
fun userPreferences() = UserPreferences()

@Bean
fun userService(): Service {
	return SimpleUserService().apply {
		// a reference to the proxied userPreferences bean
		setUserPreferences(userPreferences())
	}
}
```

<a id="beans-java-customizing-bean-naming"></a>
## Tùy biến tên Bean (Customizing Bean Naming)

Mặc định, configuration class dùng tên của method `@Bean` làm tên của bean kết quả. Tuy nhiên, kể từ Spring Framework 7.0, bạn có thể thay đổi chiến lược mặc định này bằng cách cấu hình một [`ConfigurationBeanNameGenerator`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ConfigurationBeanNameGenerator.html) tùy chỉnh khi khởi động context hoặc khi cấu hình component scanning. Ví dụ, [`FullyQualifiedConfigurationBeanNameGenerator`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/FullyQualifiedConfigurationBeanNameGenerator.html) có thể được dùng để sinh tên bean mặc định đầy đủ (fully-qualified) cho các method `@Bean` không có thuộc tính `name` tường minh. Với từng method `@Bean` riêng lẻ, tên mặc định hoặc tên do generator sinh ra có thể được ghi đè bằng thuộc tính `name`, như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean("myThing")
	public Thing thing() {
		return new Thing();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean("myThing")
	fun thing() = Thing()
}
```

> **Ghi chú (Note)**
>
> `@Bean("myThing")` tương đương với `@Bean(name = "myThing")`.

<a id="beans-java-bean-aliasing"></a>
## Alias cho Bean (Bean Aliasing)

Như đã bàn trong [Naming Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html#beans-beanname), đôi khi cần đặt nhiều tên cho một bean, còn gọi là bean aliasing. Thuộc tính `name` của annotation `@Bean` nhận một mảng String cho mục đích này. Ví dụ sau cho thấy cách đặt nhiều alias cho một bean:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean({"dataSource", "subsystemA-dataSource", "subsystemB-dataSource"})
	public DataSource dataSource() {
		// instantiate, configure and return DataSource bean...
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean("dataSource", "subsystemA-dataSource", "subsystemB-dataSource")
	fun dataSource(): DataSource {
		// instantiate, configure and return DataSource bean...
	}
}
```

<a id="beans-java-bean-description"></a>
## Mô tả Bean (Bean Description)

Đôi khi, cung cấp một mô tả văn bản chi tiết hơn cho bean là hữu ích. Điều này đặc biệt có ích khi bean được để lộ ra ngoài (có thể qua JMX) cho mục đích giám sát.

Để thêm mô tả cho một `@Bean`, bạn có thể dùng annotation [`@Description`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Description.html), như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	@Description("Provides a basic example of a bean")
	public Thing thing() {
		return new Thing();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	@Description("Provides a basic example of a bean")
	fun thing() = Thing()
}
```
