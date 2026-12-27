# Các điểm mở rộng của Container (Container Extension Points)

> Nguồn: [Container Extension Points](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html) (Spring Framework 7.1.0)

Thông thường, lập trình viên ứng dụng không cần tạo subclass của các class implementation `ApplicationContext`. Thay vào đó, Spring IoC container có thể được mở rộng bằng cách gắn thêm (plug in) các implementation của những interface tích hợp đặc biệt. Vài phần tiếp theo mô tả các interface tích hợp này.

<a id="beans-factory-extension-bpp"></a>
## Tùy biến Bean bằng `BeanPostProcessor`

Interface `BeanPostProcessor` định nghĩa các callback method mà bạn có thể implement để cung cấp logic khởi tạo, logic phân giải dependency, v.v. của riêng bạn (hoặc ghi đè logic mặc định của container). Nếu bạn muốn chạy một số logic tùy chỉnh sau khi Spring container hoàn tất việc khởi tạo, cấu hình và khởi tạo (initialize) một bean, bạn có thể gắn thêm một hoặc nhiều implementation `BeanPostProcessor` tùy chỉnh.

Bạn có thể cấu hình nhiều instance `BeanPostProcessor`, và có thể kiểm soát thứ tự chạy của các instance `BeanPostProcessor` này bằng cách đặt property `order`. Bạn chỉ có thể đặt property này nếu `BeanPostProcessor` implement interface `Ordered`. Nếu bạn tự viết `BeanPostProcessor`, bạn cũng nên cân nhắc implement interface `Ordered`. Để biết thêm chi tiết, xem javadoc của các interface [`BeanPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/BeanPostProcessor.html) và [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/Ordered.html). Xem thêm ghi chú về [đăng ký instance `BeanPostProcessor` bằng code](#beans-factory-programmatically-registering-beanpostprocessors).

> **Ghi chú (Note)**
>
> Các instance `BeanPostProcessor` hoạt động trên instance bean (hay object). Nghĩa là, Spring IoC container khởi tạo một instance bean rồi sau đó các instance `BeanPostProcessor` mới làm việc của chúng.
>
> Các instance `BeanPostProcessor` có phạm vi theo từng container. Điều này chỉ liên quan nếu bạn dùng phân cấp container. Nếu bạn định nghĩa một `BeanPostProcessor` trong một container, nó chỉ hậu xử lý (post-process) các bean trong container đó. Nói cách khác, các bean được định nghĩa trong một container không được hậu xử lý bởi một `BeanPostProcessor` định nghĩa trong container khác, ngay cả khi cả hai container thuộc cùng một phân cấp.
>
> Để thay đổi chính bean definition (tức là bản thiết kế định nghĩa bean), bạn cần dùng `BeanFactoryPostProcessor`, như mô tả trong [Tùy biến Configuration Metadata bằng `BeanFactoryPostProcessor`](#beans-factory-extension-factory-postprocessors).

Interface `org.springframework.beans.factory.config.BeanPostProcessor` gồm đúng hai callback method. Khi một class như vậy được đăng ký làm post-processor với container, với mỗi instance bean được container tạo ra, post-processor nhận một callback từ container cả trước khi các method khởi tạo của container (chẳng hạn `InitializingBean.afterPropertiesSet()` hoặc bất kỳ method `init` nào được khai báo) được gọi, và sau mọi callback khởi tạo bean. Post-processor có thể làm bất kỳ hành động nào với instance bean, kể cả bỏ qua hoàn toàn callback. Một bean post-processor thường kiểm tra các callback interface, hoặc có thể bọc bean bằng một proxy. Một số class hạ tầng Spring AOP được hiện thực dưới dạng bean post-processor để cung cấp logic bọc proxy.

Một `ApplicationContext` tự động phát hiện mọi bean được định nghĩa trong configuration metadata có implement interface `BeanPostProcessor`. `ApplicationContext` đăng ký các bean này làm post-processor để chúng có thể được gọi sau này, khi tạo bean. Bean post-processor có thể được deploy trong container theo cùng cách như bất kỳ bean nào khác.

Lưu ý rằng, khi khai báo một `BeanPostProcessor` bằng một factory method `@Bean` trên configuration class, kiểu trả về của factory method nên là chính class implementation hoặc ít nhất là interface `org.springframework.beans.factory.config.BeanPostProcessor`, để chỉ rõ bản chất post-processor của bean đó. Nếu không, `ApplicationContext` không thể tự phát hiện nó theo kiểu trước khi tạo nó hoàn chỉnh. Vì một `BeanPostProcessor` cần được khởi tạo sớm để áp dụng cho việc khởi tạo các bean khác trong context, việc phát hiện kiểu sớm này là rất quan trọng.

Hơn nữa, khi đăng ký một `BeanPostProcessor` thông qua factory method `@Bean`, hãy khai báo method là `static` và lý tưởng nhất là không có dependency. Làm vậy tránh việc khởi tạo sớm configuration class và các bean khác, điều sẽ khiến chúng không đủ điều kiện để được hậu xử lý đầy đủ (chẳng hạn auto-proxying). Xem phần "BeanPostProcessor-returning `@Bean` methods" trong javadoc của [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Bean.html) để biết chi tiết.

<a id="beans-factory-programmatically-registering-beanpostprocessors"></a>
> **Đăng ký instance `BeanPostProcessor` bằng code (Programmatically registering `BeanPostProcessor` instances)**
>
> Mặc dù cách được khuyến nghị để đăng ký `BeanPostProcessor` là thông qua cơ chế tự phát hiện của `ApplicationContext` (như mô tả ở trên), bạn có thể đăng ký chúng bằng code với một `ConfigurableBeanFactory` thông qua method `addBeanPostProcessor`. Điều này có thể hữu ích khi bạn cần đánh giá logic điều kiện trước khi đăng ký, hoặc thậm chí để sao chép bean post processor giữa các context trong một phân cấp. Tuy nhiên, lưu ý rằng các instance `BeanPostProcessor` được thêm bằng code không tuân theo interface `Ordered`. Ở đây, chính thứ tự đăng ký quyết định thứ tự thực thi. Cũng lưu ý rằng các instance `BeanPostProcessor` được đăng ký bằng code luôn được xử lý trước những instance được đăng ký qua cơ chế tự phát hiện, bất kể có thứ tự tường minh nào.

> **Ghi chú (Note) — Các instance `BeanPostProcessor` và việc khởi tạo sớm**
>
> Các class implement interface `BeanPostProcessor` là đặc biệt và được container đối xử khác. Tất cả instance `BeanPostProcessor` và các bean mà chúng tham chiếu trực tiếp đều được khởi tạo lúc khởi động, như một phần của giai đoạn khởi động đặc biệt của `ApplicationContext`. Tiếp theo, tất cả instance `BeanPostProcessor` được đăng ký theo thứ tự đã sắp xếp và được áp dụng cho mọi bean tiếp theo trong container. Vì AOP auto-proxying tự nó được hiện thực dưới dạng một `BeanPostProcessor`, nên cả các instance `BeanPostProcessor` lẫn các bean mà chúng tham chiếu trực tiếp đều không đủ điều kiện để auto-proxying và do đó không có aspect nào được dệt (weave) vào chúng. Tổng quát hơn, mọi bean được khởi tạo trong giai đoạn sớm này đều không đủ điều kiện để được hậu xử lý đầy đủ bởi tất cả instance `BeanPostProcessor`.
>
> Với mỗi bean như vậy, bạn sẽ thấy một log message mức WARN tương tự như sau.
>
> ```
> Bean 'someBean' of type [org.example.SomeType] is not eligible for getting processed by
> all BeanPostProcessors (for example: not eligible for auto-proxying).
> ```
>
> Để giảm thiểu số bean bị ảnh hưởng, hãy đăng ký `BeanPostProcessor` bằng một method `@Bean` `static` không có dependency (xem ghi chú ở trên). Nếu bạn có các bean được liên kết vào `BeanPostProcessor` bằng autowiring hoặc `@Resource` (có thể quay về autowiring), Spring có thể truy cập những bean không mong đợi khi tìm các ứng viên dependency khớp kiểu, và do đó khiến chúng không đủ điều kiện cho auto-proxying hay các kiểu hậu xử lý bean khác. Ví dụ, nếu bạn có một dependency gắn `@Resource` mà tên field hoặc setter không tương ứng trực tiếp với tên đã khai báo của một bean và không dùng thuộc tính name, Spring sẽ truy cập các bean khác để khớp chúng theo kiểu.

Các ví dụ sau cho thấy cách viết, đăng ký và dùng các instance `BeanPostProcessor` trong một `ApplicationContext`.

<a id="beans-factory-extension-bpp-examples-hw"></a>
### Ví dụ: Hello World, theo kiểu `BeanPostProcessor`

Ví dụ đầu tiên này minh họa cách dùng cơ bản. Ví dụ cho thấy một implementation `BeanPostProcessor` tùy chỉnh gọi method `toString()` của mỗi bean khi nó được container tạo ra và in chuỗi kết quả ra console hệ thống.

Đoạn sau cho thấy định nghĩa class implementation `BeanPostProcessor` tùy chỉnh:

**Java**

```java
package scripting;

import org.springframework.beans.factory.config.BeanPostProcessor;

public class InstantiationTracingBeanPostProcessor implements BeanPostProcessor {

	// simply return the instantiated bean as-is
	public Object postProcessBeforeInitialization(Object bean, String beanName) {
		return bean; // we could potentially return any object reference here...
	}

	public Object postProcessAfterInitialization(Object bean, String beanName) {
		System.out.println("Bean '" + beanName + "' created : " + bean);
		return bean;
	}
}
```

**Kotlin**

```kotlin
package scripting

import org.springframework.beans.factory.config.BeanPostProcessor

class InstantiationTracingBeanPostProcessor : BeanPostProcessor {

	// simply return the instantiated bean as-is
	override fun postProcessBeforeInitialization(bean: Any, beanName: String): Any? {
		return bean // we could potentially return any object reference here...
	}

	override fun postProcessAfterInitialization(bean: Any, beanName: String): Any? {
		println("Bean '$beanName' created : $bean")
		return bean
	}
}
```

Bạn có thể đăng ký `InstantiationTracingBeanPostProcessor` bằng cấu hình Java thông qua một method `@Bean` `static` (được khuyến nghị để tránh khởi tạo sớm configuration class và các bean khác):

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public static InstantiationTracingBeanPostProcessor instantiationTracingBeanPostProcessor() {
		return new InstantiationTracingBeanPostProcessor();
	}

	// ... other bean definitions
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	companion object {
		@JvmStatic
		fun instantiationTracingBeanPostProcessor() = InstantiationTracingBeanPostProcessor()
	}

	// ... other bean definitions
}
```

Ngoài ra, `InstantiationTracingBeanPostProcessor` có thể được đăng ký qua phần tử `bean` với cấu hình XML:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:lang="http://www.springframework.org/schema/lang"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/lang
		https://www.springframework.org/schema/lang/spring-lang.xsd">

	<lang:groovy id="messenger"
			script-source="classpath:org/springframework/scripting/groovy/Messenger.groovy">
		<lang:property name="message" value="Fiona Apple Is Just So Dreamy."/>
	</lang:groovy>

	<!--
	when the above bean (messenger) is instantiated, this custom
	BeanPostProcessor implementation will output the fact to the system console
	-->
	<bean class="scripting.InstantiationTracingBeanPostProcessor"/>

</beans>
```

Hãy để ý rằng `InstantiationTracingBeanPostProcessor` chỉ đơn thuần được định nghĩa. Nó thậm chí không có tên, và vì nó là một bean, nó có thể được tiêm dependency như mọi bean khác. (Cấu hình trên cũng định nghĩa một bean được hỗ trợ bởi một script Groovy.)

Ứng dụng Java sau chạy code và cấu hình ở trên:

**Java**

```java
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.scripting.Messenger;

public final class Boot {

	public static void main(final String[] args) throws Exception {
		ApplicationContext ctx = new ClassPathXmlApplicationContext("scripting/beans.xml");
		Messenger messenger = ctx.getBean("messenger", Messenger.class);
		System.out.println(messenger);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = ClassPathXmlApplicationContext("scripting/beans.xml")
	val messenger = ctx.getBean<Messenger>("messenger")
	println(messenger)
}
```

Output của ứng dụng trên trông giống như sau:

```
Bean 'messenger' created : org.springframework.scripting.groovy.GroovyMessenger@272961
org.springframework.scripting.groovy.GroovyMessenger@272961
```

<a id="beans-factory-extension-bpp-examples-aabpp"></a>
### Ví dụ: `AutowiredAnnotationBeanPostProcessor`

Dùng các callback interface hoặc annotation kết hợp với một implementation `BeanPostProcessor` tùy chỉnh là một cách phổ biến để mở rộng Spring IoC container. Một ví dụ là `AutowiredAnnotationBeanPostProcessor` của Spring — một implementation `BeanPostProcessor` đi kèm bản phân phối Spring, tự động autowire các field, setter method và các config method tùy ý có gắn annotation.

<a id="beans-factory-extension-factory-postprocessors"></a>
## Tùy biến Configuration Metadata bằng `BeanFactoryPostProcessor`

Điểm mở rộng tiếp theo mà chúng ta xem xét là `org.springframework.beans.factory.config.BeanFactoryPostProcessor`. Ngữ nghĩa của interface này tương tự `BeanPostProcessor`, với một khác biệt lớn: `BeanFactoryPostProcessor` hoạt động trên configuration metadata của bean. Nghĩa là, Spring IoC container cho phép một `BeanFactoryPostProcessor` đọc configuration metadata và có thể thay đổi nó trước khi container khởi tạo bất kỳ bean nào khác ngoài các instance `BeanFactoryPostProcessor`.

Bạn có thể cấu hình nhiều instance `BeanFactoryPostProcessor`, và có thể kiểm soát thứ tự chạy của các instance `BeanFactoryPostProcessor` này bằng cách đặt property `order`. Tuy nhiên, bạn chỉ có thể đặt property này nếu `BeanFactoryPostProcessor` implement interface `Ordered`. Nếu bạn tự viết `BeanFactoryPostProcessor`, bạn cũng nên cân nhắc implement interface `Ordered`. Xem javadoc của các interface [`BeanFactoryPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/BeanFactoryPostProcessor.html) và [`Ordered`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/Ordered.html) để biết thêm chi tiết.

> **Ghi chú (Note)**
>
> Nếu bạn muốn thay đổi chính các instance bean (tức là các object được tạo từ configuration metadata), thì bạn cần dùng `BeanPostProcessor` (đã mô tả ở trên trong [Tùy biến Bean bằng `BeanPostProcessor`](#beans-factory-extension-bpp)). Mặc dù về mặt kỹ thuật có thể làm việc với instance bean bên trong một `BeanFactoryPostProcessor` (ví dụ, bằng `BeanFactory.getBean()`), làm vậy gây ra việc khởi tạo bean quá sớm, vi phạm vòng đời container tiêu chuẩn. Điều này có thể gây tác dụng phụ tiêu cực, chẳng hạn bỏ qua việc hậu xử lý bean.
>
> Ngoài ra, các instance `BeanFactoryPostProcessor` có phạm vi theo từng container. Điều này chỉ liên quan nếu bạn dùng phân cấp container. Nếu bạn định nghĩa một `BeanFactoryPostProcessor` trong một container, nó chỉ được áp dụng cho các bean definition trong container đó. Các bean definition trong một container không được hậu xử lý bởi các instance `BeanFactoryPostProcessor` trong container khác, ngay cả khi cả hai container thuộc cùng một phân cấp.

Một bean factory post-processor được tự động chạy khi nó được khai báo bên trong một `ApplicationContext`, để áp dụng thay đổi lên configuration metadata định nghĩa container. Spring có sẵn một số bean factory post-processor định nghĩa trước, chẳng hạn `PropertyOverrideConfigurer` và `PropertySourcesPlaceholderConfigurer`. Bạn cũng có thể dùng một `BeanFactoryPostProcessor` tùy chỉnh — ví dụ, để đăng ký các property editor tùy chỉnh.

Một `ApplicationContext` tự động phát hiện mọi bean được deploy vào nó có implement interface `BeanFactoryPostProcessor`. Nó dùng các bean này làm bean factory post-processor vào thời điểm thích hợp. Bạn có thể deploy các bean post-processor này như bất kỳ bean nào khác.

Khi đăng ký một `BeanFactoryPostProcessor` thông qua factory method `@Bean` trong một class `@Configuration`, hãy khai báo method là `static` để tránh xung đột vòng đời với việc xử lý annotation (chẳng hạn `@Autowired`, `@Value` và `@PostConstruct`) trong configuration class. Xem phần "BeanFactoryPostProcessor-returning `@Bean` methods" trong javadoc của [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Bean.html) để biết chi tiết và ví dụ.

Với mọi factory method `@Bean` không static có kiểu trả về `BeanFactoryPostProcessor`, bạn sẽ thấy một log message mức INFO tương tự như sau.

```
@Bean method MyConfig.myBfpp is non-static and returns an object assignable to Spring's
BeanFactoryPostProcessor interface. This will result in a failure to process annotations
such as @Autowired, @Resource, and @PostConstruct within the method's declaring
@Configuration class. Add the 'static' modifier to this method to avoid these container
lifecycle issues; see @Bean javadoc for complete details.
```

> **Ghi chú (Note)**
>
> Giống như với `BeanPostProcessor`, bạn thường không muốn cấu hình `BeanFactoryPostProcessor` ở chế độ khởi tạo lười. Nếu không có bean nào khác tham chiếu tới một `Bean(Factory)PostProcessor`, post-processor đó sẽ hoàn toàn không được khởi tạo. Vì vậy, việc đánh dấu nó khởi tạo lười sẽ bị bỏ qua, và `Bean(Factory)PostProcessor` sẽ được khởi tạo ngay (eagerly) kể cả khi bạn đặt thuộc tính `default-lazy-init` thành `true` trên khai báo phần tử `<beans />`.

<a id="beans-factory-placeholderconfigurer"></a>
### Ví dụ: Thay thế Property Placeholder bằng `PropertySourcesPlaceholderConfigurer`

Bạn có thể dùng `PropertySourcesPlaceholderConfigurer` để đưa các giá trị property từ một bean definition ra một file riêng theo định dạng `Properties` chuẩn của Java. Làm vậy cho phép người deploy ứng dụng tùy chỉnh các property đặc thù của môi trường, chẳng hạn URL database và mật khẩu, mà không phải chịu sự phức tạp hay rủi ro khi sửa (các) file định nghĩa XML chính của container.

Xét đoạn configuration metadata dạng XML sau, trong đó một `DataSource` với các giá trị placeholder được định nghĩa:

```xml
<bean class="org.springframework.context.support.PropertySourcesPlaceholderConfigurer">
	<property name="locations" value="classpath:com/something/jdbc.properties"/>
</bean>

<bean id="dataSource" class="org.apache.commons.dbcp.BasicDataSource" destroy-method="close">
	<property name="driverClassName" value="${jdbc.driverClassName}"/>
	<property name="url" value="${jdbc.url}"/>
	<property name="username" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>
```

Ví dụ cho thấy các property được cấu hình từ một file `Properties` bên ngoài. Lúc runtime, một `PropertySourcesPlaceholderConfigurer` được áp dụng lên metadata để thay thế một số property của `DataSource`. Các giá trị cần thay thế được chỉ định dưới dạng placeholder có dạng `${property-name}`, theo phong cách của Ant, log4j và JSP EL.

Các giá trị thực sự đến từ một file khác theo định dạng `Properties` chuẩn của Java:

```properties
jdbc.driverClassName=org.hsqldb.jdbcDriver
jdbc.url=jdbc:hsqldb:hsql://production:9002
jdbc.username=sa
jdbc.password=root
```

Vì vậy, chuỗi `${jdbc.username}` được thay thế lúc runtime bằng giá trị 'sa', và tương tự với các giá trị placeholder khác khớp với key trong file properties. `PropertySourcesPlaceholderConfigurer` kiểm tra placeholder trong hầu hết các property và thuộc tính của một bean definition. Hơn nữa, bạn có thể tùy chỉnh tiền tố, hậu tố, ký tự phân tách giá trị mặc định và ký tự escape của placeholder. Ngoài ra, ký tự escape mặc định có thể được thay đổi hoặc tắt trên toàn cục bằng cách đặt property `spring.placeholder.escapeCharacter.default` thông qua một JVM system property (hoặc thông qua cơ chế [`SpringProperties`](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)).

Với namespace `context`, bạn có thể cấu hình property placeholder bằng một phần tử cấu hình chuyên dụng. Bạn có thể cung cấp một hoặc nhiều vị trí dưới dạng danh sách phân tách bằng dấu phẩy trong thuộc tính `location`, như ví dụ sau:

```xml
<context:property-placeholder location="classpath:com/something/jdbc.properties"/>
```

`PropertySourcesPlaceholderConfigurer` không chỉ tìm property trong file `Properties` mà bạn chỉ định. Mặc định, nếu không tìm thấy property trong các file properties đã chỉ định, nó sẽ kiểm tra các property của `Environment` Spring và các property `System` Java thông thường.

> **Cảnh báo (Warning)**
>
> Chỉ nên định nghĩa một phần tử như vậy cho một ứng dụng nhất định, với các property mà nó cần. Có thể cấu hình nhiều property placeholder miễn là chúng có cú pháp placeholder khác nhau (`${…}`).
>
> Nếu bạn cần mô-đun hóa nguồn property dùng để thay thế, bạn không nên tạo nhiều property placeholder. Thay vào đó, bạn nên tạo bean `PropertySourcesPlaceholderConfigurer` của riêng mình để thu thập các property cần dùng.

> **Mẹo (Tip)**
>
> Bạn có thể dùng `PropertySourcesPlaceholderConfigurer` để thay thế tên class, điều này đôi khi hữu ích khi bạn phải chọn một class implementation cụ thể lúc runtime. Ví dụ sau cho thấy cách làm:
>
> ```xml
> <bean class="org.springframework.beans.factory.config.PropertySourcesPlaceholderConfigurer">
> 	<property name="locations">
> 		<value>classpath:com/something/strategy.properties</value>
> 	</property>
> 	<property name="properties">
> 		<value>custom.strategy.class=com.something.DefaultStrategy</value>
> 	</property>
> </bean>
>
> <bean id="serviceStrategy" class="${custom.strategy.class}"/>
> ```
>
> Nếu class không thể được phân giải thành một class hợp lệ lúc runtime, việc phân giải bean sẽ thất bại khi bean sắp được tạo, tức là trong giai đoạn `preInstantiateSingletons()` của một `ApplicationContext` với bean không khởi tạo lười.

<a id="beans-factory-overrideconfigurer"></a>
### Ví dụ: `PropertyOverrideConfigurer`

`PropertyOverrideConfigurer`, một bean factory post-processor khác, giống với `PropertySourcesPlaceholderConfigurer`, nhưng khác ở chỗ các definition gốc có thể có giá trị mặc định hoặc hoàn toàn không có giá trị cho các property của bean. Nếu một file `Properties` ghi đè không có mục cho một property bean nào đó, definition mặc định của context sẽ được dùng.

Lưu ý rằng bean definition không biết mình đang bị ghi đè, nên nhìn vào file định nghĩa XML sẽ không thấy ngay rằng override configurer đang được dùng. Trong trường hợp có nhiều instance `PropertyOverrideConfigurer` định nghĩa các giá trị khác nhau cho cùng một property bean, instance cuối cùng thắng, do cơ chế ghi đè.

Các dòng cấu hình trong file properties có định dạng sau:

```properties
beanName.property=value
```

Đoạn sau cho thấy một ví dụ về định dạng này:

```properties
dataSource.driverClassName=com.mysql.jdbc.Driver
dataSource.url=jdbc:mysql:mydb
```

File ví dụ này có thể được dùng với một container definition chứa bean tên `dataSource` có các property `driverClassName` và `url`.

Tên property ghép cũng được hỗ trợ, miễn là mọi thành phần của đường dẫn, ngoại trừ property cuối cùng đang bị ghi đè, đều đã khác null (có lẽ đã được constructor khởi tạo). Trong ví dụ sau, property `sammy` của property `bob` của property `fred` của bean `tom` được gán giá trị vô hướng (scalar) `123`:

```properties
tom.fred.bob.sammy=123
```

> **Ghi chú (Note)**
>
> Các giá trị ghi đè được chỉ định luôn là giá trị literal. Chúng không được chuyển thành tham chiếu bean. Quy ước này cũng áp dụng khi giá trị gốc trong bean definition XML chỉ định một tham chiếu bean.

Với namespace `context` được giới thiệu trong Spring 2.5, có thể cấu hình việc ghi đè property bằng một phần tử cấu hình chuyên dụng, như ví dụ sau:

```xml
<context:property-override location="classpath:override.properties"/>
```

<a id="beans-factory-extension-factorybean"></a>
## Tùy biến logic khởi tạo bằng `FactoryBean`

Bạn có thể implement interface `org.springframework.beans.factory.FactoryBean` cho các object mà bản thân chúng là factory.

Interface `FactoryBean` là một điểm có thể cắm thêm (pluggability) vào logic khởi tạo của Spring IoC container. Nếu bạn có code khởi tạo phức tạp mà thể hiện bằng Java thì tốt hơn so với (có thể là) một lượng XML dài dòng, bạn có thể tạo `FactoryBean` của riêng mình, viết logic khởi tạo phức tạp bên trong class đó, rồi cắm `FactoryBean` tùy chỉnh đó vào container.

Interface `FactoryBean<T>` cung cấp ba method:

* `T getObject()`: Trả về một instance của object mà factory này tạo ra. Instance có thể được dùng chung, tùy thuộc vào việc factory này trả về singleton hay prototype.
* `boolean isSingleton()`: Trả về `true` nếu `FactoryBean` này trả về singleton, ngược lại trả về `false`. Implementation mặc định của method này trả về `true`.
* `Class<?> getObjectType()`: Trả về kiểu object được trả về bởi method `getObject()`, hoặc `null` nếu không biết trước kiểu.

Khái niệm và interface `FactoryBean` được dùng ở nhiều nơi trong Spring Framework. Có hơn 50 implementation của interface `FactoryBean` đi kèm chính Spring.

Khi bạn cần yêu cầu container trả về chính instance `FactoryBean` thay vì bean mà nó tạo ra, hãy thêm tiền tố ký hiệu ampersand (`&`) vào `id` của bean khi gọi method `getBean()` của `ApplicationContext`. Vì vậy, với một `FactoryBean` có `id` là `myBean`, gọi `getBean("myBean")` trên container sẽ trả về sản phẩm của `FactoryBean`, còn gọi `getBean("&myBean")` sẽ trả về chính instance `FactoryBean`.
