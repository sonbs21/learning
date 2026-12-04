# Tổng quan về Bean

> Nguồn: [Bean Overview](https://docs.spring.io/spring-framework/reference/core/beans/definition.html) (Spring Framework 7.1.0)

Một Spring IoC container quản lý một hoặc nhiều bean. Các bean này được tạo ra dựa trên configuration metadata mà bạn cung cấp cho container (ví dụ, dưới dạng các định nghĩa `<bean/>` trong XML).

Bên trong container, các bean definition này được biểu diễn bằng các object `BeanDefinition`, chứa (cùng với các thông tin khác) những metadata sau:

* Tên class có kèm package (package-qualified class name): thường là class implementation thực sự của bean đang được định nghĩa.
* Các phần tử cấu hình hành vi của bean, cho biết bean nên hành xử thế nào trong container (scope, lifecycle callback, v.v.).
* Các tham chiếu tới những bean khác mà bean này cần để làm việc. Các tham chiếu này còn được gọi là collaborator (đối tượng cộng tác) hoặc dependency.
* Các thiết lập cấu hình khác cần gán cho object mới được tạo — ví dụ, giới hạn kích thước của pool hoặc số lượng connection dùng trong một bean quản lý connection pool.

Metadata này được chuyển thành một tập các property cấu thành mỗi bean definition. Bảng sau mô tả các property đó:

*Bảng 1. Bean definition*

| Property | Được giải thích trong… |
|---|---|
| Class | [Khởi tạo Bean](#beans-factory-class) |
| Name | [Đặt tên Bean](#beans-beanname) |
| Scope | [Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html) |
| Constructor arguments | [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) |
| Properties | [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) |
| Autowiring mode | [Autowiring Collaborators](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html) |
| Lazy initialization mode | [Lazy-initialized Beans](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-lazy-init.html) |
| Initialization method | [Initialization Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-initializingbean) |
| Destruction method | [Destruction Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-disposablebean) |

Ngoài các bean definition chứa thông tin về cách tạo một bean cụ thể, các implementation của `ApplicationContext` còn cho phép đăng ký các object đã tồn tại, được tạo ra bên ngoài container (bởi người dùng). Việc này được thực hiện bằng cách truy cập `BeanFactory` của ApplicationContext thông qua method `getAutowireCapableBeanFactory()`, method này trả về implementation `DefaultListableBeanFactory`. `DefaultListableBeanFactory` hỗ trợ việc đăng ký này thông qua các method `registerSingleton(..)` và `registerBeanDefinition(..)`. Tuy nhiên, các ứng dụng thông thường chỉ làm việc với các bean được định nghĩa qua bean definition metadata thông thường.

> **Ghi chú (Note)**
>
> Bean metadata và các singleton instance được cung cấp thủ công cần được đăng ký càng sớm càng tốt, để container có thể suy luận chính xác về chúng trong quá trình autowiring và các bước introspection khác. Mặc dù việc ghi đè metadata có sẵn và các singleton instance có sẵn được hỗ trợ ở một mức độ nào đó, việc đăng ký bean mới lúc runtime (đồng thời với việc truy cập trực tiếp vào factory) không được hỗ trợ chính thức và có thể dẫn tới exception do truy cập đồng thời, trạng thái không nhất quán trong bean container, hoặc cả hai.

<a id="beans-definition-overriding"></a>
## Ghi đè Bean (Overriding Beans)

Bean overriding xảy ra khi một bean được đăng ký với một định danh (identifier) đã được cấp phát trước đó. Mặc dù có thể ghi đè bean, việc này làm cho cấu hình khó đọc hơn.

> **Cảnh báo (Warning)**
>
> Bean overriding sẽ bị deprecate trong một bản phát hành tương lai.

Để vô hiệu hóa hoàn toàn bean overriding, bạn có thể đặt cờ `allowBeanDefinitionOverriding` thành `false` trên `ApplicationContext` trước khi nó được refresh. Với thiết lập này, một exception sẽ được ném ra nếu có bean overriding.

Mặc định, container ghi log mọi nỗ lực ghi đè bean ở mức `INFO` để bạn có thể điều chỉnh cấu hình cho phù hợp. Dù không được khuyến khích, bạn có thể tắt các log này bằng cách đặt cờ `allowBeanDefinitionOverriding` thành `true`.

> **Java Configuration**
>
> Nếu bạn dùng Java Configuration, một method `@Bean` tương ứng luôn âm thầm ghi đè một bean class được scan có cùng tên component, miễn là kiểu trả về của method `@Bean` khớp với bean class đó. Điều này đơn giản có nghĩa là container sẽ gọi factory method `@Bean` thay vì bất kỳ constructor nào đã khai báo sẵn trên bean class.

> **Ghi chú (Note)**
>
> Chúng tôi thừa nhận rằng việc ghi đè bean trong các kịch bản test là tiện lợi, và có hỗ trợ tường minh cho việc này. Vui lòng tham khảo [phần này](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html) để biết thêm chi tiết.

<a id="beans-beanname"></a>
## Đặt tên Bean (Naming Beans)

Mỗi bean có một hoặc nhiều định danh. Các định danh này phải là duy nhất trong container chứa bean đó. Một bean thường chỉ có một định danh. Tuy nhiên, nếu cần nhiều hơn một, các định danh thêm vào có thể được coi là alias (bí danh).

Trong configuration metadata dạng XML, bạn dùng thuộc tính `id`, thuộc tính `name`, hoặc cả hai để chỉ định định danh của bean. Thuộc tính `id` cho phép bạn chỉ định chính xác một `id`. Theo quy ước, các tên này là chữ và số ('myBean', 'someService', v.v.), nhưng chúng cũng có thể chứa ký tự đặc biệt. Nếu muốn thêm các alias khác cho bean, bạn cũng có thể chỉ định chúng trong thuộc tính `name`, phân tách bằng dấu phẩy (`,`), dấu chấm phẩy (`;`) hoặc khoảng trắng. Mặc dù thuộc tính `id` được định nghĩa là kiểu `xsd:string`, tính duy nhất của `id` bean được đảm bảo bởi container chứ không phải bởi XML parser.

Bạn không bắt buộc phải cung cấp `name` hay `id` cho bean. Nếu bạn không cung cấp `name` hoặc `id` một cách tường minh, container sẽ sinh ra một tên duy nhất cho bean đó. Tuy nhiên, nếu bạn muốn tham chiếu tới bean đó bằng tên, thông qua phần tử `ref` hoặc kiểu tra cứu Service Locator, bạn phải cung cấp tên. Những lý do để không cung cấp tên liên quan tới việc dùng [inner bean](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html#beans-inner-beans) và [autowiring collaborator](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html).

> **Quy ước đặt tên Bean (Bean Naming Conventions)**
>
> Quy ước là dùng quy ước chuẩn của Java cho tên field của instance khi đặt tên bean. Nghĩa là, tên bean bắt đầu bằng chữ thường và theo kiểu camel-case từ đó trở đi. Ví dụ về các tên như vậy gồm `accountManager`, `accountService`, `userDao`, `loginController`, v.v.
>
> Đặt tên bean một cách nhất quán giúp cấu hình của bạn dễ đọc và dễ hiểu hơn. Ngoài ra, nếu bạn dùng Spring AOP, việc này giúp ích rất nhiều khi áp dụng advice cho một tập các bean có liên quan với nhau theo tên.

> **Ghi chú (Note)**
>
> Với component scanning trong classpath, Spring sinh tên bean cho các component không được đặt tên, theo các quy tắc đã mô tả ở trên: về cơ bản là lấy tên class đơn giản (simple class name) và chuyển ký tự đầu tiên thành chữ thường. Tuy nhiên, trong trường hợp đặc biệt (hiếm gặp) khi tên có nhiều hơn một ký tự và cả ký tự thứ nhất lẫn thứ hai đều viết hoa, cách viết hoa ban đầu sẽ được giữ nguyên. Đây cũng chính là các quy tắc được định nghĩa bởi `java.beans.Introspector.decapitalize` (mà Spring dùng ở đây).

<a id="beans-beanname-alias"></a>
### Đặt alias cho Bean bên ngoài Bean Definition

Trong chính một bean definition, bạn có thể cung cấp nhiều hơn một tên cho bean, bằng cách kết hợp tối đa một tên chỉ định qua thuộc tính `id` và bất kỳ số lượng tên nào khác trong thuộc tính `name`. Các tên này có thể là các alias tương đương cho cùng một bean và hữu ích trong một số tình huống, chẳng hạn cho phép mỗi component trong ứng dụng tham chiếu tới một dependency chung bằng một tên bean riêng của chính component đó.

Tuy nhiên, chỉ định tất cả alias tại nơi bean thực sự được định nghĩa không phải lúc nào cũng đủ. Đôi khi ta muốn thêm alias cho một bean được định nghĩa ở nơi khác. Đây thường là trường hợp trong các hệ thống lớn, nơi cấu hình được chia ra cho từng subsystem, mỗi subsystem có tập định nghĩa object riêng. Trong configuration metadata dạng XML, bạn có thể dùng phần tử `<alias/>` để làm việc này. Ví dụ sau cho thấy cách làm:

```xml
<alias name="fromName" alias="toName"/>
```

Trong trường hợp này, một bean (trong cùng container) có tên `fromName`, sau khi dùng định nghĩa alias này, cũng có thể được tham chiếu tới bằng tên `toName`.

Ví dụ, configuration metadata cho subsystem A có thể tham chiếu tới một DataSource bằng tên `subsystemA-dataSource`. Configuration metadata cho subsystem B có thể tham chiếu tới một DataSource bằng tên `subsystemB-dataSource`. Khi kết hợp thành ứng dụng chính dùng cả hai subsystem này, ứng dụng chính tham chiếu tới DataSource bằng tên `myApp-dataSource`. Để cả ba tên cùng trỏ tới một object, bạn có thể thêm các định nghĩa alias sau vào configuration metadata:

```xml
<alias name="myApp-dataSource" alias="subsystemA-dataSource"/>
<alias name="myApp-dataSource" alias="subsystemB-dataSource"/>
```

Giờ đây mỗi component và ứng dụng chính đều có thể tham chiếu tới dataSource thông qua một tên duy nhất và được đảm bảo không xung đột với bất kỳ định nghĩa nào khác (thực chất là tạo ra một namespace), nhưng vẫn cùng trỏ tới một bean.

> **Java-configuration**
>
> Nếu bạn dùng Java Configuration, annotation `@Bean` có thể được dùng để cung cấp alias. Xem [Using the `@Bean` Annotation](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html) để biết chi tiết.

<a id="beans-factory-class"></a>
## Khởi tạo Bean (Instantiating Beans)

Về bản chất, một bean definition là một "công thức" (recipe) để tạo ra một hoặc nhiều object. Khi được yêu cầu, container xem công thức của một bean có tên và dùng configuration metadata được đóng gói trong bean definition đó để tạo ra (hoặc lấy được) một object thực sự.

Nếu bạn dùng configuration metadata dạng XML, bạn chỉ định kiểu (hay class) của object cần khởi tạo trong thuộc tính `class` của phần tử `<bean/>`. Thuộc tính `class` này (về mặt nội bộ là một property `Class` trên một instance `BeanDefinition`) thường là bắt buộc. (Về các ngoại lệ, xem [Khởi tạo bằng Instance Factory Method](#beans-factory-class-instance-factory-method) và [Bean Definition Inheritance](https://docs.spring.io/spring-framework/reference/core/beans/child-bean-definitions.html).) Bạn có thể dùng property `Class` theo một trong hai cách:

* Thông thường, để chỉ định bean class cần được tạo trong trường hợp container tự trực tiếp tạo bean bằng cách gọi constructor của nó qua reflection, gần tương đương với code Java dùng toán tử `new`.
* Để chỉ định class thực sự chứa `static` factory method được gọi để tạo object, trong trường hợp ít phổ biến hơn khi container gọi một `static` factory method trên một class để tạo bean. Kiểu object trả về từ lời gọi `static` factory method có thể là chính class đó hoặc một class hoàn toàn khác.

> **Tên nested class (Nested class names)**
>
> Nếu bạn muốn cấu hình bean definition cho một nested class, bạn có thể dùng binary name hoặc source name của nested class đó.
>
> Ví dụ, nếu bạn có một class tên `SomeThing` trong package `com.example`, và class `SomeThing` này có một `static` nested class tên `OtherThing`, chúng có thể được phân tách bằng dấu đô la (`$`) hoặc dấu chấm (`.`). Khi đó giá trị của thuộc tính `class` trong bean definition sẽ là `com.example.SomeThing$OtherThing` hoặc `com.example.SomeThing.OtherThing`.

<a id="beans-factory-class-ctor"></a>
### Khởi tạo bằng Constructor

Khi bạn tạo bean bằng cách dùng constructor, mọi class thông thường đều dùng được và tương thích với Spring. Nghĩa là, class đang được phát triển không cần implement bất kỳ interface cụ thể nào hay phải được viết theo một kiểu cụ thể nào. Chỉ cần chỉ định bean class là đủ. Tuy nhiên, tùy vào loại IoC bạn dùng cho bean cụ thể đó, bạn có thể cần một constructor mặc định (rỗng).

Spring IoC container có thể quản lý hầu như bất kỳ class nào bạn muốn. Nó không chỉ giới hạn ở việc quản lý các JavaBean thực thụ. Hầu hết người dùng Spring ưa chuộng các JavaBean thực thụ chỉ có constructor mặc định (không tham số) cùng các setter và getter phù hợp, được mô hình hóa theo các property trong container. Bạn cũng có thể có những class "lạ" hơn, không theo kiểu bean, trong container. Ví dụ, nếu bạn cần dùng một connection pool cũ (legacy) hoàn toàn không tuân theo đặc tả JavaBean, Spring vẫn có thể quản lý nó.

Với configuration metadata dạng XML, bạn có thể chỉ định bean class như sau:

```xml
<bean id="exampleBean" class="examples.ExampleBean"/>

<bean name="anotherExample" class="examples.ExampleBeanTwo"/>
```

Để biết chi tiết về cơ chế truyền tham số cho constructor (nếu cần) và gán property cho instance sau khi object được tạo, xem [Injecting Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html).

> **Ghi chú (Note)**
>
> Trong trường hợp có tham số constructor, container có thể chọn một constructor tương ứng trong số nhiều constructor overload. Dù vậy, để tránh sự mơ hồ, khuyến nghị giữ chữ ký (signature) của constructor càng đơn giản càng tốt.

<a id="beans-factory-class-static-factory-method"></a>
### Khởi tạo bằng Static Factory Method

Khi định nghĩa một bean mà bạn tạo bằng static factory method, hãy dùng thuộc tính `class` để chỉ định class chứa `static` factory method, và một thuộc tính tên `factory-method` để chỉ định tên của chính factory method đó. Bạn phải gọi được method này (với các tham số tùy chọn, như mô tả ở phần sau) và nó trả về một object "sống", object này sau đó được đối xử như thể nó được tạo qua constructor. Một ứng dụng của kiểu bean definition này là gọi các `static` factory trong code cũ (legacy).

Bean definition sau chỉ định rằng bean sẽ được tạo bằng cách gọi một factory method. Định nghĩa này không chỉ định kiểu (class) của object được trả về, mà là class chứa factory method. Trong ví dụ này, method `createInstance()` phải là một method `static`. Ví dụ sau cho thấy cách chỉ định một factory method:

```xml
<bean id="clientService"
	class="examples.ClientService"
	factory-method="createInstance"/>
```

Ví dụ sau cho thấy một class hoạt động được với bean definition ở trên:

**Java**

```java
public class ClientService {
	private static ClientService clientService = new ClientService();
	private ClientService() {}

	public static ClientService createInstance() {
		return clientService;
	}
}
```

**Kotlin**

```kotlin
class ClientService private constructor() {
	companion object {
		private val clientService = ClientService()
		@JvmStatic
		fun createInstance() = clientService
	}
}
```

Để biết chi tiết về cơ chế truyền tham số (tùy chọn) cho factory method và gán property cho instance sau khi object được trả về từ factory, xem [Dependencies and Configuration in Detail](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html).

> **Ghi chú (Note)**
>
> Trong trường hợp có tham số factory method, container có thể chọn một method tương ứng trong số nhiều method overload cùng tên. Dù vậy, để tránh sự mơ hồ, khuyến nghị giữ chữ ký của factory method càng đơn giản càng tốt.

> **Mẹo (Tip)**
>
> Một trường hợp điển hình gây rắc rối với factory method overloading là Mockito với rất nhiều overload của method `mock`. Hãy chọn biến thể `mock` cụ thể nhất có thể:
>
> ```xml
> <bean id="clientService" class="org.mockito.Mockito" factory-method="mock">
> 	<constructor-arg type="java.lang.Class" value="examples.ClientService"/>
> 	<constructor-arg type="java.lang.String" value="clientService"/>
> </bean>
> ```

<a id="beans-factory-class-instance-factory-method"></a>
### Khởi tạo bằng Instance Factory Method

Tương tự như khởi tạo qua [static factory method](#beans-factory-class-static-factory-method), khởi tạo bằng instance factory method gọi một method không static của một bean đã có trong container để tạo ra bean mới. Để dùng cơ chế này, hãy để trống thuộc tính `class`, và trong thuộc tính `factory-bean`, chỉ định tên của một bean trong container hiện tại (hoặc container cha hay tổ tiên) có chứa instance method sẽ được gọi để tạo object. Đặt tên của chính factory method bằng thuộc tính `factory-method`. Ví dụ sau cho thấy cách cấu hình một bean như vậy:

```xml
<!-- the factory bean, which contains a method called createClientServiceInstance() -->
<bean id="serviceLocator" class="examples.DefaultServiceLocator">
	<!-- inject any dependencies required by this locator bean -->
</bean>

<!-- the bean to be created via the factory bean -->
<bean id="clientService"
	factory-bean="serviceLocator"
	factory-method="createClientServiceInstance"/>
```

Ví dụ sau cho thấy class tương ứng:

**Java**

```java
public class DefaultServiceLocator {

	private static ClientService clientService = new ClientServiceImpl();

	public ClientService createClientServiceInstance() {
		return clientService;
	}
}
```

**Kotlin**

```kotlin
class DefaultServiceLocator {
	companion object {
		private val clientService = ClientServiceImpl()
	}
	fun createClientServiceInstance(): ClientService {
		return clientService
	}
}
```

Một factory class cũng có thể chứa nhiều hơn một factory method, như ví dụ sau:

```xml
<bean id="serviceLocator" class="examples.DefaultServiceLocator">
	<!-- inject any dependencies required by this locator bean -->
</bean>

<bean id="clientService"
	factory-bean="serviceLocator"
	factory-method="createClientServiceInstance"/>

<bean id="accountService"
	factory-bean="serviceLocator"
	factory-method="createAccountServiceInstance"/>
```

Ví dụ sau cho thấy class tương ứng:

**Java**

```java
public class DefaultServiceLocator {

	private static ClientService clientService = new ClientServiceImpl();

	private static AccountService accountService = new AccountServiceImpl();

	public ClientService createClientServiceInstance() {
		return clientService;
	}

	public AccountService createAccountServiceInstance() {
		return accountService;
	}
}
```

**Kotlin**

```kotlin
class DefaultServiceLocator {
	companion object {
		private val clientService = ClientServiceImpl()
		private val accountService = AccountServiceImpl()
	}

	fun createClientServiceInstance(): ClientService {
		return clientService
	}

	fun createAccountServiceInstance(): AccountService {
		return accountService
	}
}
```

Cách tiếp cận này cho thấy bản thân factory bean cũng có thể được quản lý và cấu hình thông qua dependency injection (DI). Xem [Dependencies and Configuration in Detail](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html).

> **Ghi chú (Note)**
>
> Trong tài liệu Spring, "factory bean" chỉ một bean được cấu hình trong Spring container và tạo ra object thông qua một factory method dạng [instance](#beans-factory-class-instance-factory-method) hoặc [static](#beans-factory-class-static-factory-method). Ngược lại, `FactoryBean` (chú ý cách viết hoa) chỉ một class implementation [`FactoryBean`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-factorybean) đặc thù của Spring.

<a id="beans-factory-type-determination"></a>
### Xác định kiểu Runtime của Bean

Việc xác định kiểu runtime của một bean cụ thể không hề đơn giản. Class được chỉ định trong bean metadata definition chỉ là một tham chiếu class ban đầu, có thể được kết hợp với một factory method đã khai báo, hoặc là một class `FactoryBean` — điều có thể dẫn tới kiểu runtime khác của bean — hoặc hoàn toàn không được đặt trong trường hợp instance-level factory method (khi đó kiểu được phân giải thông qua tên `factory-bean` đã chỉ định). Ngoài ra, AOP proxying có thể bọc một bean instance bằng một proxy dựa trên interface, chỉ để lộ hạn chế kiểu thực sự của bean đích (chỉ các interface mà nó implement).

Cách được khuyến nghị để biết kiểu runtime thực sự của một bean cụ thể là gọi `BeanFactory.getType` với tên bean đã chỉ định. Cách này tính tới tất cả các trường hợp kể trên và trả về kiểu của object mà một lời gọi `BeanFactory.getBean` sẽ trả về cho cùng tên bean đó.
