# Tối ưu hóa Ahead of Time (Ahead of Time Optimizations)

> Nguồn: [Ahead of Time Optimizations](https://docs.spring.io/spring-framework/reference/core/aot.html) (Spring Framework 7.1.0)

Chương này đề cập các tối ưu hóa Ahead of Time (AOT – xử lý trước lúc chạy) của Spring.

Về hỗ trợ AOT dành riêng cho integration test, xem [Hỗ trợ Ahead of Time cho Test](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/aot.html).

<a id="aot.introduction"></a>
## Giới thiệu về tối ưu hóa Ahead of Time (Introduction to Ahead of Time Optimizations)

Hỗ trợ tối ưu hóa AOT của Spring nhằm kiểm tra một `ApplicationContext` lúc build và áp dụng các quyết định cùng logic phát hiện vốn thường diễn ra lúc runtime. Làm vậy cho phép xây dựng một cách sắp xếp khởi động ứng dụng đơn giản hơn và tập trung vào một tập tính năng cố định, chủ yếu dựa trên classpath và `Environment`.

Áp dụng sớm các tối ưu hóa như vậy kéo theo các hạn chế sau:

* Classpath là cố định và được định nghĩa đầy đủ lúc build.
* Các bean định nghĩa trong ứng dụng không thể thay đổi lúc runtime, nghĩa là:
  * `@Profile`, đặc biệt là cấu hình theo profile, cần được chọn lúc build và được tự động bật lúc runtime khi AOT được bật.
  * Các property `Environment` ảnh hưởng tới sự hiện diện của một bean (`@Conditional`) chỉ được xem xét lúc build.
* Các bean definition có instance supplier (lambda hoặc method reference) không thể được biến đổi trước.
* Các bean được đăng ký dưới dạng singleton (dùng `registerSingleton`, thường từ `ConfigurableListableBeanFactory`) cũng không thể được biến đổi trước.
* Vì ta không thể dựa vào instance, hãy đảm bảo kiểu của bean càng chính xác càng tốt.

> **Mẹo (Tip)**
>
> Xem thêm mục [Thực hành tốt nhất](#aot.bestpractices).

Khi các hạn chế này được áp dụng, việc thực hiện xử lý trước lúc build và sinh thêm tài nguyên trở nên khả thi. Một ứng dụng Spring được xử lý AOT thường sinh ra:

* Mã nguồn Java
* Bytecode (thường cho dynamic proxy)
* [`RuntimeHints`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/RuntimeHints.html) cho việc dùng reflection, nạp resource, serialization và JDK proxy

> **Ghi chú (Note)**
>
> Hiện tại, AOT tập trung vào việc cho phép triển khai ứng dụng Spring dưới dạng native image bằng GraalVM. Chúng tôi dự định hỗ trợ thêm các trường hợp sử dụng dựa trên JVM trong các thế hệ tương lai.

<a id="aot.basics"></a>
## Tổng quan về AOT Engine (AOT Engine Overview)

Điểm vào của AOT engine để xử lý một `ApplicationContext` là `ApplicationContextAotGenerator`. Nó đảm nhận các bước sau, dựa trên một `GenericApplicationContext` đại diện cho ứng dụng cần tối ưu và một [`GenerationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/generate/GenerationContext.html):

* Refresh một `ApplicationContext` cho xử lý AOT. Trái với refresh truyền thống, phiên bản này chỉ tạo bean definition, không tạo instance bean.
* Gọi các implementation `BeanFactoryInitializationAotProcessor` có sẵn và áp dụng phần đóng góp (contribution) của chúng vào `GenerationContext`. Ví dụ, một implementation cốt lõi duyệt qua mọi bean definition ứng viên và sinh code cần thiết để khôi phục trạng thái của `BeanFactory`.

Khi quá trình này hoàn tất, `GenerationContext` sẽ được cập nhật với code, resource và class được sinh ra cần thiết để ứng dụng chạy. Instance `RuntimeHints` cũng có thể được dùng để sinh các file cấu hình native image GraalVM liên quan.

`ApplicationContextAotGenerator#processAheadOfTime` trả về tên class của điểm vào `ApplicationContextInitializer` cho phép khởi động context với các tối ưu hóa AOT.

Các bước này được trình bày chi tiết hơn trong các mục bên dưới.

<a id="aot.refresh"></a>
## Refresh cho xử lý AOT (Refresh for AOT Processing)

Refresh cho xử lý AOT được hỗ trợ trên mọi implementation `GenericApplicationContext`. Một application context được tạo với số lượng điểm vào bất kỳ, thường dưới dạng các class được chú thích `@Configuration`.

Hãy xem một ví dụ cơ bản:

```java
	@Configuration(proxyBeanMethods=false)
	@ComponentScan
	@Import({DataSourceConfiguration.class, ContainerConfiguration.class})
	public class MyApplication {
	}
```

Khởi động ứng dụng này với runtime thông thường bao gồm một số bước như classpath scanning, parse configuration class, khởi tạo bean, và xử lý lifecycle callback. Refresh cho xử lý AOT chỉ áp dụng một tập con của những gì diễn ra với một [`refresh` thông thường](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html). Xử lý AOT có thể được kích hoạt như sau:

```java
		RuntimeHints hints = new RuntimeHints();
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.register(MyApplication.class);
		context.refreshForAotProcessing(hints);
		// ...
		context.close();
```

Trong chế độ này, [các implementation `BeanFactoryPostProcessor`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-factory-postprocessors) được gọi như bình thường. Điều này bao gồm parse configuration class, import selector, classpath scanning, v.v. Các bước đó đảm bảo `BeanRegistry` chứa các bean definition liên quan cho ứng dụng. Nếu bean definition được bảo vệ bởi điều kiện (như `@Profile`), các điều kiện này được đánh giá, và các bean definition không khớp điều kiện bị loại bỏ ở giai đoạn này.

Nếu code tùy chỉnh cần đăng ký thêm bean bằng lập trình, hãy đảm bảo code đăng ký tùy chỉnh dùng `BeanDefinitionRegistry` thay vì `BeanFactory`, vì chỉ các bean definition được tính tới. Một mẫu tốt là implement `ImportBeanDefinitionRegistrar` và đăng ký nó qua `@Import` trên một trong các configuration class của bạn.

Vì chế độ này không thực sự tạo instance bean, các implementation `BeanPostProcessor` không được gọi, ngoại trừ các biến thể cụ thể liên quan tới xử lý AOT. Đó là:

* Các implementation `MergedBeanDefinitionPostProcessor` hậu xử lý bean definition để trích xuất các thiết lập bổ sung, như method `init` và `destroy`.
* Các implementation `SmartInstantiationAwareBeanPostProcessor` xác định một kiểu bean chính xác hơn nếu cần. Điều này đảm bảo tạo mọi proxy sẽ cần thiết lúc runtime.

Khi phần này hoàn tất, `BeanFactory` chứa các bean definition cần thiết để ứng dụng chạy. Nó không kích hoạt việc khởi tạo bean nhưng cho phép AOT engine kiểm tra các bean sẽ được tạo lúc runtime.

<a id="aot.bean-factory-initialization-contributions"></a>
## Đóng góp AOT khi khởi tạo Bean Factory (Bean Factory Initialization AOT Contributions)

Các component muốn tham gia vào bước này có thể implement interface [`BeanFactoryInitializationAotProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/aot/BeanFactoryInitializationAotProcessor.html). Mỗi implementation có thể trả về một AOT contribution, dựa trên trạng thái của bean factory.

Một AOT contribution là một component đóng góp code được sinh ra để tái tạo một hành vi cụ thể. Nó cũng có thể đóng góp `RuntimeHints` để chỉ ra nhu cầu về reflection, nạp resource, serialization hoặc JDK proxy.

Một implementation `BeanFactoryInitializationAotProcessor` có thể được đăng ký trong `META-INF/spring/aot.factories` với key bằng tên đầy đủ của interface.

Interface `BeanFactoryInitializationAotProcessor` cũng có thể được một bean implement trực tiếp. Trong chế độ này, bean cung cấp một AOT contribution tương đương với tính năng mà nó cung cấp ở runtime thông thường. Do đó, bean như vậy được tự động loại khỏi context đã tối ưu AOT.

> **Ghi chú (Note)**
>
> Nếu một bean implement interface `BeanFactoryInitializationAotProcessor`, bean đó và mọi phụ thuộc của nó sẽ được khởi tạo trong quá trình xử lý AOT. Chúng tôi thường khuyến nghị interface này chỉ được implement bởi các bean hạ tầng, như `BeanFactoryPostProcessor`, có ít phụ thuộc và vốn đã được khởi tạo sớm trong vòng đời bean factory. Nếu bean như vậy được đăng ký bằng một factory method `@Bean`, hãy đảm bảo method là `static` để class `@Configuration` bao quanh không phải được khởi tạo.

<a id="aot.bean-registration-contributions"></a>
### Đóng góp AOT khi đăng ký Bean (Bean Registration AOT Contributions)

Một implementation `BeanFactoryInitializationAotProcessor` cốt lõi chịu trách nhiệm thu thập các đóng góp cần thiết cho mỗi `BeanDefinition` ứng viên. Nó làm điều này bằng một `BeanRegistrationAotProcessor` chuyên dụng.

Interface này được dùng như sau:

* Được implement bởi một bean `BeanPostProcessor`, để thay thế hành vi runtime của nó. Ví dụ, [`AutowiredAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-bpp-examples-aabpp) implement interface này để sinh code tiêm các thành viên được chú thích `@Autowired`.
* Được implement bởi một kiểu đăng ký trong `META-INF/spring/aot.factories` với key bằng tên đầy đủ của interface. Thường được dùng khi bean definition cần được tinh chỉnh cho các tính năng cụ thể của framework cốt lõi.

> **Ghi chú (Note)**
>
> Nếu một bean implement interface `BeanRegistrationAotProcessor`, bean đó và mọi phụ thuộc của nó sẽ được khởi tạo trong quá trình xử lý AOT. Chúng tôi thường khuyến nghị interface này chỉ được implement bởi các bean hạ tầng, như `BeanFactoryPostProcessor`, có ít phụ thuộc và vốn đã được khởi tạo sớm trong vòng đời bean factory. Nếu bean như vậy được đăng ký bằng một factory method `@Bean`, hãy đảm bảo method là `static` để class `@Configuration` bao quanh không phải được khởi tạo.

Nếu không `BeanRegistrationAotProcessor` nào xử lý một bean đã đăng ký cụ thể, một implementation mặc định sẽ xử lý nó. Đây là hành vi mặc định, vì việc tinh chỉnh code được sinh cho một bean definition nên được giới hạn ở các trường hợp ngoại lệ.

Lấy ví dụ trước đó, giả sử `DataSourceConfiguration` như sau:

**Java**

```java
@Configuration(proxyBeanMethods = false)
public class DataSourceConfiguration {

	@Bean
	public SimpleDataSource dataSource() {
		return new SimpleDataSource();
	}

}
```

**Kotlin**

```kotlin
@Configuration(proxyBeanMethods = false)
class DataSourceConfiguration {

	@Bean
	fun dataSource() = SimpleDataSource()

}
```

> **Cảnh báo (Warning)**
>
> Tên class Kotlin dùng backtick với định danh Java không hợp lệ (không bắt đầu bằng chữ cái, chứa khoảng trắng, v.v.) không được hỗ trợ.

Vì không có điều kiện cụ thể nào trên class này, `dataSourceConfiguration` và `dataSource` được xác định là ứng viên. AOT engine sẽ chuyển configuration class trên thành code tương tự như sau:

**Java**

```java
/**
 * Bean definitions for {@link DataSourceConfiguration}
 */
@Generated
public class DataSourceConfiguration__BeanDefinitions {
	/**
	 * Get the bean definition for 'dataSourceConfiguration'
	 */
	public static BeanDefinition getDataSourceConfigurationBeanDefinition() {
		Class<?> beanType = DataSourceConfiguration.class;
		RootBeanDefinition beanDefinition = new RootBeanDefinition(beanType);
		beanDefinition.setInstanceSupplier(DataSourceConfiguration::new);
		return beanDefinition;
	}

	/**
	 * Get the bean instance supplier for 'dataSource'.
	 */
	private static BeanInstanceSupplier<SimpleDataSource> getDataSourceInstanceSupplier() {
		return BeanInstanceSupplier.<SimpleDataSource>forFactoryMethod(DataSourceConfiguration.class, "dataSource")
				.withGenerator((registeredBean) -> registeredBean.getBeanFactory().getBean(DataSourceConfiguration.class).dataSource());
	}

	/**
	 * Get the bean definition for 'dataSource'
	 */
	public static BeanDefinition getDataSourceBeanDefinition() {
		Class<?> beanType = SimpleDataSource.class;
		RootBeanDefinition beanDefinition = new RootBeanDefinition(beanType);
		beanDefinition.setInstanceSupplier(getDataSourceInstanceSupplier());
		return beanDefinition;
	}
}
```

> **Ghi chú (Note)**
>
> Code chính xác được sinh ra có thể khác tùy thuộc vào bản chất chính xác của các bean definition của bạn.

> **Mẹo (Tip)**
>
> Mỗi class được sinh ra đều được chú thích bằng `org.springframework.aot.generate.Generated` để nhận diện chúng nếu cần loại trừ, ví dụ bởi các công cụ phân tích tĩnh.

Code được sinh ở trên tạo các bean definition tương đương với class `@Configuration`, nhưng theo cách trực tiếp và hoàn toàn không dùng reflection nếu có thể. Có một bean definition cho `dataSourceConfiguration` và một cho `dataSourceBean`. Khi cần một instance `datasource`, một `BeanInstanceSupplier` được gọi. Supplier này gọi method `dataSource()` trên bean `dataSourceConfiguration`.

<a id="aot.running"></a>
## Chạy với tối ưu hóa AOT (Running with AOT Optimizations)

AOT là một bước bắt buộc để biến một ứng dụng Spring thành native executable, vì vậy nó được tự động bật khi chạy trong native image. Tuy nhiên cũng có thể dùng các tối ưu hóa AOT trên JVM bằng cách đặt System property `spring.aot.enabled` thành `true`.

> **Ghi chú (Note)**
>
> Khi các tối ưu hóa AOT được đưa vào, một số quyết định đã được đưa ra lúc build sẽ được hard-code trong thiết lập ứng dụng. Ví dụ, các profile đã được bật lúc build cũng được tự động bật lúc runtime.

<a id="aot.bestpractices"></a>
## Thực hành tốt nhất (Best Practices)

AOT engine được thiết kế để xử lý càng nhiều trường hợp sử dụng càng tốt, mà không cần thay đổi code trong ứng dụng. Tuy nhiên, hãy nhớ rằng một số tối ưu hóa được thực hiện lúc build dựa trên định nghĩa tĩnh của các bean.

Mục này liệt kê các thực hành tốt nhất đảm bảo ứng dụng của bạn sẵn sàng cho AOT.

<a id="aot.bestpractices.bean-registration"></a>
### Đăng ký Bean bằng lập trình (Programmatic Bean Registration)

AOT engine xử lý mô hình `@Configuration` và mọi callback có thể được gọi như một phần của việc xử lý cấu hình. Nếu bạn cần đăng ký thêm bean bằng lập trình, hãy đảm bảo dùng `BeanDefinitionRegistry` để đăng ký bean definition.

Việc này thường có thể được thực hiện qua một `BeanDefinitionRegistryPostProcessor`. Lưu ý rằng, nếu bản thân nó được đăng ký như một bean, nó sẽ được gọi lại lúc runtime trừ khi bạn đảm bảo implement thêm `BeanFactoryInitializationAotProcessor`. Một cách đúng phong cách hơn là implement `ImportBeanDefinitionRegistrar` và đăng ký nó bằng `@Import` trên một trong các configuration class. Cách này gọi code tùy chỉnh của bạn như một phần của việc parse configuration class.

Nếu bạn khai báo thêm bean bằng lập trình qua một callback khác, nhiều khả năng chúng sẽ không được AOT engine xử lý, và do đó sẽ không có hint nào được sinh cho chúng. Tùy môi trường, những bean đó có thể hoàn toàn không được đăng ký. Ví dụ, classpath scanning không hoạt động trong native image vì không có khái niệm classpath. Với những trường hợp như thế này, điều cốt yếu là việc scanning phải diễn ra lúc build.

<a id="aot.bestpractices.bean-type"></a>
### Phơi bày kiểu Bean chính xác nhất (Expose the Most Precise Bean Type)

Dù ứng dụng có thể tương tác với một interface mà bean implement, việc khai báo kiểu chính xác nhất vẫn rất quan trọng. AOT engine thực hiện thêm các kiểm tra trên kiểu bean, như phát hiện sự hiện diện của các thành viên `@Autowired` hoặc các method lifecycle callback.

Với các class `@Configuration`, hãy đảm bảo kiểu trả về của factory method `@Bean` càng chính xác càng tốt. Xét ví dụ sau:

**Java**

```java
@Configuration(proxyBeanMethods = false)
public class UserConfiguration {

	@Bean
	public MyInterface myInterface() {
		return new MyImplementation();
	}

}
```

**Kotlin**

```kotlin
@Configuration(proxyBeanMethods = false)
class UserConfiguration {

	@Bean
	fun myInterface(): MyInterface = MyImplementation()

}
```

Trong ví dụ trên, kiểu được khai báo cho bean `myInterface` là `MyInterface`. Trong quá trình xử lý AOT, không bước hậu xử lý thông thường nào sẽ tính tới `MyImplementation`. Ví dụ, nếu có một handler method được chú thích trên `MyImplementation` mà context nên đăng ký, nó sẽ không được phát hiện trong quá trình xử lý AOT.

Vì vậy, ví dụ trên nên được viết lại như sau:

**Java**

```java
@Configuration(proxyBeanMethods = false)
public class UserConfiguration {

	@Bean
	public MyImplementation myInterface() {
		return new MyImplementation();
	}

}
```

**Kotlin**

```kotlin
@Configuration(proxyBeanMethods = false)
class UserConfiguration {

	@Bean
	fun myInterface() = MyImplementation()

}
```

Nếu bạn đăng ký bean definition bằng lập trình, hãy cân nhắc dùng `RootBeanBefinition` vì nó cho phép chỉ định một `ResolvableType` xử lý được generic.

<a id="aot.bestpractices.constructors"></a>
### Tránh nhiều Constructor (Avoid Multiple Constructors)

Container có thể chọn constructor phù hợp nhất để dùng dựa trên nhiều ứng viên. Tuy nhiên, dựa vào điều đó không phải là thực hành tốt nhất, và nên đánh dấu constructor ưu tiên bằng `@Autowired` nếu cần.

Trường hợp bạn làm việc trên một codebase không thể sửa đổi, bạn có thể đặt [thuộc tính `preferredConstructors`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/support/AbstractBeanDefinition.html#PREFERRED_CONSTRUCTORS_ATTRIBUTE) trên bean definition liên quan để chỉ ra constructor nào nên được dùng.

<a id="aot.bestpractices.complex-data-structures"></a>
### Tránh cấu trúc dữ liệu phức tạp cho tham số constructor và property (Avoid Complex Data Structures for Constructor Parameters and Properties)

Khi tạo một `RootBeanDefinition` bằng lập trình, bạn không bị ràng buộc về các kiểu có thể dùng. Ví dụ, bạn có thể có một `record` tùy chỉnh với nhiều property mà bean của bạn nhận làm đối số constructor.

Dù điều này hoạt động tốt với runtime thông thường, AOT không biết cách sinh code cho cấu trúc dữ liệu tùy chỉnh của bạn. Một nguyên tắc chung tốt là hãy nhớ rằng bean definition là một abstraction bên trên nhiều mô hình. Thay vì dùng các cấu trúc như vậy, khuyến nghị phân rã thành các kiểu đơn giản hoặc tham chiếu tới một bean được xây dựng như vậy.

Như một biện pháp cuối cùng, bạn có thể implement `org.springframework.aot.generate.ValueCodeGenerator$Delegate` của riêng mình. Để dùng nó, đăng ký tên đầy đủ của nó trong `META-INF/spring/aot.factories` với key là `org.springframework.aot.generate.ValueCodeGenerator$Delegate`.

<a id="aot.bestpractices.custom-arguments"></a>
### Tránh tạo Bean với đối số tùy chỉnh (Avoid Creating Beans with Custom Arguments)

Spring AOT phát hiện những gì cần làm để tạo một bean và chuyển chúng thành code được sinh dùng instance supplier. Container cũng hỗ trợ tạo bean với [đối số tùy chỉnh](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/BeanFactory.html#getBean(java.lang.String,java.lang.Object...)), điều này có thể dẫn tới một số vấn đề với AOT:

* Các đối số tùy chỉnh yêu cầu introspection động để tìm constructor hoặc factory method khớp. AOT không thể phát hiện các đối số đó, vì vậy các reflection hint cần thiết sẽ phải được cung cấp thủ công.
* Bỏ qua instance supplier có nghĩa là mọi tối ưu hóa khác sau khi tạo cũng bị bỏ qua. Ví dụ, autowiring trên field và method sẽ bị bỏ qua vì chúng được xử lý trong instance supplier.

Thay vì để các bean scope prototype được tạo với đối số tùy chỉnh, chúng tôi khuyến nghị một mẫu factory thủ công, trong đó một bean chịu trách nhiệm tạo instance.

<a id="aot.bestpractices.circular-dependencies"></a>
### Tránh phụ thuộc vòng (Avoid Circular Dependencies)

Một số trường hợp sử dụng có thể dẫn tới phụ thuộc vòng (circular dependency) giữa một hoặc nhiều bean. Với runtime thông thường, có thể kết nối các phụ thuộc vòng đó qua `@Autowired` trên setter method hoặc field. Tuy nhiên, một context đã tối ưu AOT sẽ không khởi động được nếu có phụ thuộc vòng tường minh.

Vì vậy, trong một ứng dụng đã tối ưu AOT, bạn nên cố tránh phụ thuộc vòng. Nếu không thể, bạn có thể dùng injection point `@Lazy` hoặc `ObjectProvider` để truy cập hoặc lấy các bean cộng tác cần thiết một cách trễ (lazy). Xem [mẹo này](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html#beans-factorybeans-annotations-lazy-injection-points) để biết thêm thông tin.

<a id="aot.bestpractices.factory-bean"></a>
### FactoryBean

`FactoryBean` nên được dùng cẩn thận vì nó đưa vào một lớp trung gian trong việc phân giải kiểu bean, có thể không cần thiết về mặt khái niệm. Theo nguyên tắc chung, nếu một instance `FactoryBean` không giữ trạng thái lâu dài và không cần thiết ở thời điểm sau lúc runtime, nó nên được thay bằng một factory method `@Bean` thông thường, có thể kèm một lớp adapter `FactoryBean` bên trên (cho mục đích cấu hình khai báo).

Nếu implementation `FactoryBean` của bạn không phân giải kiểu object (tức là `T`), cần cẩn thận hơn. Xét ví dụ sau:

**Java**

```java
public class ClientFactoryBean<T extends AbstractClient> implements FactoryBean<T> {
	// ...
}
```

**Kotlin**

```kotlin
class ClientFactoryBean<T : AbstractClient> : FactoryBean<T> {
	// ...
}
```

Một khai báo client cụ thể nên cung cấp generic đã phân giải cho client, như ví dụ sau:

**Java**

```java
@Configuration(proxyBeanMethods = false)
public class UserConfiguration {

	@Bean
	public ClientFactoryBean<MyClient> myClient() {
		return new ClientFactoryBean<>(...);
	}

}
```

**Kotlin**

```kotlin
@Configuration(proxyBeanMethods = false)
class UserConfiguration {

	@Bean
	fun myClient() = ClientFactoryBean<MyClient>(...)

}
```

Nếu một bean definition `FactoryBean` được đăng ký bằng lập trình, hãy đảm bảo làm theo các bước sau:

* Dùng `RootBeanDefinition`.
* Đặt `beanClass` là class `FactoryBean` để AOT biết đó là một lớp trung gian.
* Đặt `ResolvableType` là một generic đã phân giải, đảm bảo kiểu chính xác nhất được phơi bày.

Ví dụ sau trình bày một định nghĩa cơ bản:

**Java**

```java
RootBeanDefinition beanDefinition = new RootBeanDefinition(ClientFactoryBean.class);
beanDefinition.setTargetType(ResolvableType.forClassWithGenerics(ClientFactoryBean.class, MyClient.class));
// ...
registry.registerBeanDefinition("myClient", beanDefinition);
```

**Kotlin**

```kotlin
val beanDefinition = RootBeanDefinition(ClientFactoryBean::class.java)
beanDefinition.setTargetType(ResolvableType.forClassWithGenerics(ClientFactoryBean::class.java, MyClient::class.java));
// ...
registry.registerBeanDefinition("myClient", beanDefinition)
```

<a id="aot.bestpractices.jpa"></a>
### JPA

Persistence unit của JPA phải được biết trước để một số tối ưu hóa được áp dụng. Xét ví dụ cơ bản sau:

**Java**

```java
@Bean
LocalContainerEntityManagerFactoryBean customDBEntityManagerFactory(DataSource dataSource) {
	LocalContainerEntityManagerFactoryBean factoryBean = new LocalContainerEntityManagerFactoryBean();
	factoryBean.setDataSource(dataSource);
	factoryBean.setPackagesToScan("com.example.app");
	return factoryBean;
}
```

**Kotlin**

```kotlin
@Bean
fun customDBEntityManagerFactory(dataSource: DataSource): LocalContainerEntityManagerFactoryBean {
	val factoryBean = LocalContainerEntityManagerFactoryBean()
	factoryBean.dataSource = dataSource
	factoryBean.setPackagesToScan("com.example.app")
	return factoryBean
}
```

Để đảm bảo việc quét entity diễn ra trước (ahead of time), một bean `PersistenceManagedTypes` phải được khai báo và được dùng bởi factory bean definition, như ví dụ sau:

**Java**

```java
@Bean
PersistenceManagedTypes persistenceManagedTypes(ResourceLoader resourceLoader) {
	return new PersistenceManagedTypesScanner(resourceLoader)
			.scan("com.example.app");
}

@Bean
LocalContainerEntityManagerFactoryBean customDBEntityManagerFactory(DataSource dataSource, PersistenceManagedTypes managedTypes) {
	LocalContainerEntityManagerFactoryBean factoryBean = new LocalContainerEntityManagerFactoryBean();
	factoryBean.setDataSource(dataSource);
	factoryBean.setManagedTypes(managedTypes);
	return factoryBean;
}
```

**Kotlin**

```kotlin
@Bean
fun persistenceManagedTypes(resourceLoader: ResourceLoader): PersistenceManagedTypes {
	return PersistenceManagedTypesScanner(resourceLoader)
			.scan("com.example.app")
}

@Bean
fun customDBEntityManagerFactory(dataSource: DataSource, managedTypes: PersistenceManagedTypes): LocalContainerEntityManagerFactoryBean {
	val factoryBean = LocalContainerEntityManagerFactoryBean()
	factoryBean.dataSource = dataSource
	factoryBean.setManagedTypes(managedTypes)
	return factoryBean
}
```

<a id="aot.hints"></a>
## Runtime Hints

Chạy một ứng dụng dưới dạng native image đòi hỏi thêm thông tin so với runtime JVM thông thường. Ví dụ, GraalVM cần biết trước nếu một component dùng reflection. Tương tự, các resource trên classpath không được đưa vào native image trừ khi được chỉ định tường minh. Do đó, nếu ứng dụng cần nạp một resource, resource đó phải được tham chiếu từ file cấu hình native image GraalVM tương ứng.

API [`RuntimeHints`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/RuntimeHints.html) thu thập nhu cầu về reflection, nạp resource, serialization và JDK proxy lúc runtime. Ví dụ sau đảm bảo `config/app.properties` có thể được nạp từ classpath lúc runtime trong native image:

**Java**

```java
runtimeHints.resources().registerPattern("config/app.properties");
```

**Kotlin**

```kotlin
runtimeHints.resources().registerPattern("config/app.properties")
```

Một số hợp đồng được xử lý tự động trong quá trình xử lý AOT. Ví dụ, kiểu trả về của một method `@Controller` được kiểm tra, và các reflection hint liên quan được thêm vào nếu Spring phát hiện kiểu đó cần được tuần tự hóa (thường thành JSON).

Với những trường hợp container cốt lõi không thể suy ra, bạn có thể đăng ký các hint như vậy bằng lập trình. Một số annotation tiện lợi cũng được cung cấp cho các trường hợp sử dụng phổ biến.

<a id="aot.hints.import-runtime-hints"></a>
### `@ImportRuntimeHints`

Các implementation [`RuntimeHintsRegistrar`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/RuntimeHintsRegistrar.html) cho phép bạn nhận một callback tới instance `RuntimeHints` do AOT engine quản lý. Các implementation của interface này có thể được đăng ký bằng [`@ImportRuntimeHints`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ImportRuntimeHints.html) trên bất kỳ Spring bean hoặc factory method `@Bean` nào. Các implementation `RuntimeHintsRegistrar` được phát hiện và gọi lúc build.

```java
import java.util.Locale;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
@ImportRuntimeHints(SpellCheckService.SpellCheckServiceRuntimeHints.class)
public class SpellCheckService {

	public void loadDictionary(Locale locale) {
		ClassPathResource resource = new ClassPathResource("dicts/" + locale.getLanguage() + ".txt");
		//...
	}

	static class SpellCheckServiceRuntimeHints implements RuntimeHintsRegistrar {

		@Override
		public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
			hints.resources().registerPattern("dicts/*");
		}
	}

}
```

Nếu có thể, `@ImportRuntimeHints` nên được dùng càng gần component cần hint càng tốt. Bằng cách này, nếu component không được đóng góp vào `BeanFactory`, các hint cũng sẽ không được đóng góp.

Cũng có thể đăng ký một implementation một cách tĩnh bằng cách thêm một mục trong `META-INF/spring/aot.factories` với key bằng tên đầy đủ của interface `RuntimeHintsRegistrar`.

<a id="aot.hints.reflective"></a>
### `@Reflective`

[`@Reflective`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/annotation/Reflective.html) cung cấp một cách đúng phong cách để đánh dấu nhu cầu reflection trên một phần tử được chú thích. Ví dụ, `@EventListener` được meta-annotate bằng `@Reflective` vì bản hiện thực bên dưới gọi method được chú thích bằng reflection.

Mặc định, chỉ Spring bean được xem xét, nhưng bạn có thể chủ động bật việc quét bằng [`@ReflectiveScan`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ReflectiveScan.html). Trong ví dụ bên dưới, mọi kiểu trong package `com.example.app` và các package con của nó đều được xem xét:

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ReflectiveScan;

@Configuration
@ReflectiveScan("com.example.app")
public class MyConfiguration {
}
```

Việc quét diễn ra trong quá trình xử lý AOT, và các kiểu trong các package đích không cần có annotation mức class để được xem xét. Đây là một phép quét sâu, và sự hiện diện của `@Reflective`, trực tiếp hoặc dưới dạng meta-annotation, được kiểm tra trên kiểu, field, constructor, method và các phần tử lồng bên trong.

Mặc định, `@Reflective` đăng ký một invocation hint cho phần tử được chú thích. Điều này có thể được tinh chỉnh bằng cách chỉ định một implementation `ReflectiveProcessor` tùy chỉnh qua annotation `@Reflective`.

Tác giả thư viện có thể tái sử dụng annotation này cho mục đích riêng. Một ví dụ về tùy biến như vậy được trình bày trong mục tiếp theo.

<a id="aot.hints.register-reflection"></a>
### `@RegisterReflection`

[`@RegisterReflection`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/annotation/RegisterReflection.html) là một chuyên biệt hóa của `@Reflective` cung cấp cách khai báo để đăng ký reflection cho các kiểu tùy ý.

> **Ghi chú (Note)**
>
> Là một chuyên biệt hóa của `@Reflective`, `@RegisterReflection` cũng được phát hiện nếu bạn dùng `@ReflectiveScan`.

Trong ví dụ sau, các constructor public và method public có thể được gọi qua reflection trên `AccountService`:

```java
@Configuration
@RegisterReflection(classes = AccountService.class, memberCategories =
		{ MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS, MemberCategory.INVOKE_PUBLIC_METHODS })
class MyConfiguration {
}
```

`@RegisterReflection` có thể được áp dụng cho bất kỳ kiểu đích nào ở mức class, nhưng nó cũng có thể được áp dụng trực tiếp lên một method để chỉ rõ hơn nơi các hint thực sự cần thiết.

`@RegisterReflection` có thể được dùng như meta-annotation để hỗ trợ các nhu cầu cụ thể hơn. [`@RegisterReflectionForBinding`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aot/hint/annotation/RegisterReflectionForBinding.html) là một annotation kết hợp được meta-annotate bằng `@RegisterReflection` và đăng ký nhu cầu tuần tự hóa các kiểu tùy ý. Một trường hợp sử dụng điển hình là dùng DTO mà container không thể suy ra, như dùng web client bên trong thân method.

Ví dụ sau đăng ký `Order` cho việc tuần tự hóa.

```java
@Component
class OrderService {

	@RegisterReflectionForBinding(Order.class)
	public void process(Order order) {
		// ...
	}

}
```

Điều này đăng ký hint cho constructor, field, property và record component của `Order`. Hint cũng được đăng ký cho các kiểu được dùng bắc cầu trên property và record component. Nói cách khác, nếu `Order` phơi bày các kiểu khác, hint cũng được đăng ký cho những kiểu đó.

<a id="aot.hints.convention-based-conversion"></a>
### Runtime Hints cho chuyển đổi dựa trên quy ước (Runtime Hints for Convention-based Conversion)

Dù container cốt lõi có hỗ trợ sẵn việc tự động chuyển đổi nhiều kiểu phổ biến (xem [Chuyển đổi kiểu của Spring](https://docs.spring.io/spring-framework/reference/core/validation/convert.html)), một số chuyển đổi được hỗ trợ qua một thuật toán dựa trên quy ước, vốn dựa vào reflection.

Cụ thể, nếu không có `Converter` tường minh nào được đăng ký với `ConversionService` cho một cặp kiểu nguồn → đích cụ thể, `ObjectToObjectConverter` nội bộ sẽ cố dùng các quy ước để chuyển một object nguồn sang kiểu đích, bằng cách ủy quyền cho một method trên object nguồn hoặc cho một static factory method hoặc constructor trên kiểu đích. Vì thuật toán dựa trên quy ước này có thể được áp dụng cho các kiểu tùy ý lúc runtime, container cốt lõi không thể suy ra các runtime hint cần thiết để hỗ trợ reflection như vậy.

Nếu bạn gặp vấn đề chuyển đổi dựa trên quy ước trong native image do thiếu runtime hint, bạn có thể đăng ký các hint cần thiết bằng lập trình. Ví dụ, nếu ứng dụng cần chuyển đổi từ `java.time.Instant` sang `java.sql.Timestamp` và dựa vào `ObjectToObjectConverter` để gọi `java.sql.Timestamp.from(Instant)` bằng reflection, bạn có thể implement một `RuntimeHintsRegitrar` tùy chỉnh để hỗ trợ trường hợp sử dụng này trong native image, như minh họa trong ví dụ sau.

**Java**

```java
public class TimestampConversionRuntimeHints implements RuntimeHintsRegistrar {

	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		ReflectionHints reflectionHints = hints.reflection();

		reflectionHints.registerTypeIfPresent(classLoader, "java.sql.Timestamp", hint -> hint
				.withMethod("from", List.of(TypeReference.of(Instant.class)), ExecutableMode.INVOKE)
				.onReachableType(TypeReference.of("java.sql.Timestamp")));
	}
}
```

`TimestampConversionRuntimeHints` sau đó có thể được đăng ký theo cách khai báo qua [`@ImportRuntimeHints`](#aot.hints.import-runtime-hints) hoặc một cách tĩnh qua file cấu hình `META-INF/spring/aot.factories`.

> **Ghi chú (Note)**
>
> Class `TimestampConversionRuntimeHints` ở trên là một phiên bản đơn giản hóa của class `ObjectToObjectConverterRuntimeHints` có trong framework và được đăng ký mặc định.
>
> Vì vậy, trường hợp sử dụng `Instant`-sang-`Timestamp` cụ thể này đã được framework xử lý.

<a id="aot.hints.testing"></a>
### Test Runtime Hints (Testing Runtime Hints)

Spring Core cũng đi kèm `RuntimeHintsPredicates`, một tiện ích để kiểm tra rằng các hint hiện có khớp với một trường hợp sử dụng cụ thể. Nó có thể được dùng trong test của bạn để xác thực rằng một `RuntimeHintsRegistrar` tạo ra kết quả mong đợi. Ta có thể viết một test cho `SpellCheckService` và đảm bảo rằng ta sẽ có thể nạp một từ điển lúc runtime:

```java
	@Test
	void shouldRegisterResourceHints() {
		RuntimeHints hints = new RuntimeHints();
		new SpellCheckServiceRuntimeHints().registerHints(hints, getClass().getClassLoader());
		assertThat(RuntimeHintsPredicates.resource().forResource("dicts/en.txt"))
				.accepts(hints);
	}
```

Với `RuntimeHintsPredicates`, ta có thể kiểm tra các hint về reflection, resource, serialization, hoặc sinh proxy. Cách tiếp cận này hoạt động tốt cho unit test nhưng ngụ ý rằng hành vi runtime của một component đã được biết rõ.

Bạn có thể tìm hiểu thêm về hành vi runtime tổng thể của một ứng dụng bằng cách chạy bộ test của nó (hoặc chính ứng dụng) với [GraalVM tracing agent](https://www.graalvm.org/22.3/reference-manual/native-image/metadata/AutomaticMetadataCollection/). Agent này sẽ ghi lại mọi lời gọi liên quan cần GraalVM hint lúc runtime và ghi chúng ra dưới dạng các file cấu hình JSON.

Để phát hiện và test có mục tiêu hơn, Spring Framework đi kèm một module chuyên dụng với các tiện ích test AOT cốt lõi, `"org.springframework:spring-core-test"`. Module này chứa RuntimeHints Agent, một Java agent ghi lại mọi lời gọi method liên quan tới runtime hint và giúp bạn khẳng định (assert) rằng một instance `RuntimeHints` cho trước bao quát mọi lời gọi đã ghi lại. Hãy xét một phần hạ tầng mà ta muốn test các hint mà ta đóng góp trong giai đoạn xử lý AOT.

```java
import java.lang.reflect.Method;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.util.ClassUtils;

public class SampleReflection {

	private final Log logger = LogFactory.getLog(SampleReflection.class);

	public void performReflection() {
		try {
			Class<?> springVersion = ClassUtils.forName("org.springframework.core.SpringVersion", null);
			Method getVersion = ClassUtils.getMethod(springVersion, "getVersion");
			String version = (String) getVersion.invoke(null);
			logger.info("Spring version: " + version);
		}
		catch (Exception exc) {
			logger.error("reflection failed", exc);
		}
	}

}
```

Sau đó ta có thể viết một unit test (không cần biên dịch native) kiểm tra các hint ta đã đóng góp:

```java
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.aot.hint.ExecutableMode;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.test.agent.EnabledIfRuntimeHintsAgent;
import org.springframework.aot.test.agent.RuntimeHintsInvocations;
import org.springframework.core.SpringVersion;

import static org.assertj.core.api.Assertions.assertThat;

// @EnabledIfRuntimeHintsAgent signals that the annotated test class or test
// method is only enabled if the RuntimeHintsAgent is loaded on the current JVM.
// It also tags tests with the "RuntimeHints" JUnit tag.
@EnabledIfRuntimeHintsAgent
class SampleReflectionRuntimeHintsTests {

	@Test
	void shouldRegisterReflectionHints() {
		RuntimeHints runtimeHints = new RuntimeHints();
		// Call a RuntimeHintsRegistrar that contributes hints like:
		runtimeHints.reflection().registerType(SpringVersion.class, typeHint ->
				typeHint.withMethod("getVersion", List.of(), ExecutableMode.INVOKE));

		// Invoke the relevant piece of code we want to test within a recording lambda
		RuntimeHintsInvocations invocations = org.springframework.aot.test.agent.RuntimeHintsRecorder.record(() -> {
			SampleReflection sample = new SampleReflection();
			sample.performReflection();
		});
		// assert that the recorded invocations are covered by the contributed hints
		assertThat(invocations).match(runtimeHints);
	}

}
```

Nếu bạn quên đóng góp một hint, test sẽ thất bại và cung cấp một số chi tiết về lời gọi:

```text
org.springframework.docs.core.aot.hints.testing.SampleReflection performReflection
INFO: Spring version: 6.2.0

Missing <"ReflectionHints"> for invocation <java.lang.Class#forName>
with arguments ["org.springframework.core.SpringVersion",
    false,
    jdk.internal.loader.ClassLoaders$AppClassLoader@251a69d7].
Stacktrace:
<"org.springframework.util.ClassUtils#forName, Line 284
io.spring.runtimehintstesting.SampleReflection#performReflection, Line 19
io.spring.runtimehintstesting.SampleReflectionRuntimeHintsTests#lambda$shouldRegisterReflectionHints$0, Line 25
```

Có nhiều cách để cấu hình Java agent này trong build, vì vậy hãy tham khảo tài liệu của công cụ build và plugin thực thi test của bạn. Bản thân agent có thể được cấu hình để instrument các package cụ thể (mặc định, chỉ `org.springframework` được instrument). Bạn sẽ tìm thấy thêm chi tiết trong file [README `buildSrc` của Spring Framework](https://github.com/spring-projects/spring-framework/tree/main/buildSrc/README.md).
