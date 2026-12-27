# Dependency Injection

> Nguồn: [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) (Spring Framework 7.1.0)

**Dependency injection (DI)** là một quá trình trong đó các object chỉ khai báo các dependency của chúng (tức là các object khác mà chúng làm việc cùng) thông qua tham số constructor, tham số của factory method, hoặc các property được gán vào instance của object sau khi nó được tạo ra hay được trả về từ một factory method. Sau đó container sẽ tiêm (inject) các dependency đó khi nó tạo bean. Quá trình này về cơ bản là sự đảo ngược (vì thế mới có tên Inversion of Control) so với việc chính bean tự kiểm soát việc khởi tạo hay tìm kiếm các dependency của mình bằng cách trực tiếp khởi tạo class hoặc dùng pattern Service Locator.

Với nguyên lý DI, code gọn gàng hơn, và việc tách rời (decoupling) hiệu quả hơn khi các object được cung cấp sẵn dependency. Object không tự tra cứu dependency và không biết vị trí hay class của các dependency. Nhờ đó, các class của bạn trở nên dễ test hơn, đặc biệt khi dependency là interface hoặc abstract base class, cho phép dùng các implementation stub hoặc mock trong unit test.

DI có hai biến thể chính: [Dependency injection dựa trên constructor](#beans-constructor-injection) và [Dependency injection dựa trên setter](#beans-setter-injection).

<a id="beans-constructor-injection"></a>
## Dependency Injection dựa trên Constructor

DI dựa trên constructor được thực hiện bằng cách container gọi một constructor với một số tham số, mỗi tham số đại diện cho một dependency. Gọi một `static` factory method với các tham số cụ thể để tạo bean gần như tương đương, và phần trình bày này đối xử với tham số của constructor và của `static` factory method theo cùng một cách. Ví dụ sau cho thấy một class chỉ có thể được tiêm dependency bằng constructor injection:

**Java**

```java
public class SimpleMovieLister {

	// the SimpleMovieLister has a dependency on a MovieFinder
	private final MovieFinder movieFinder;

	// a constructor so that the Spring container can inject a MovieFinder
	public SimpleMovieLister(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// business logic that actually uses the injected MovieFinder is omitted...
}
```

**Kotlin**

```kotlin
// a constructor so that the Spring container can inject a MovieFinder
class SimpleMovieLister(private val movieFinder: MovieFinder) {
	// business logic that actually uses the injected MovieFinder is omitted...
}
```

Lưu ý rằng class này không có gì đặc biệt. Nó là một POJO không phụ thuộc vào interface, base class hay annotation đặc thù nào của container.

<a id="beans-factory-ctor-arguments-resolution"></a>
### Phân giải tham số Constructor (Constructor Argument Resolution)

Việc khớp (matching) khi phân giải tham số constructor diễn ra dựa trên kiểu của tham số. Nếu không có khả năng mơ hồ nào trong các tham số constructor của một bean definition, thì thứ tự các tham số constructor được định nghĩa trong bean definition chính là thứ tự các tham số đó được truyền vào constructor tương ứng khi bean được khởi tạo. Xét class sau:

**Java**

```java
package x.y;

public class ThingOne {

	public ThingOne(ThingTwo thingTwo, ThingThree thingThree) {
		// ...
	}
}
```

**Kotlin**

```kotlin
package x.y

class ThingOne(thingTwo: ThingTwo, thingThree: ThingThree)
```

Giả sử các class `ThingTwo` và `ThingThree` không có quan hệ kế thừa với nhau, thì không có khả năng mơ hồ nào. Vì vậy, cấu hình sau hoạt động tốt, và bạn không cần chỉ định tường minh index hay kiểu của tham số constructor trong phần tử `<constructor-arg/>`.

```xml
<beans>
	<bean id="beanOne" class="x.y.ThingOne">
		<constructor-arg ref="beanTwo"/>
		<constructor-arg ref="beanThree"/>
	</bean>

	<bean id="beanTwo" class="x.y.ThingTwo"/>

	<bean id="beanThree" class="x.y.ThingThree"/>
</beans>
```

Khi tham chiếu tới một bean khác, kiểu đã được biết, và việc khớp có thể diễn ra (như trường hợp ví dụ trên). Khi dùng một kiểu đơn giản, chẳng hạn `<value>true</value>`, Spring không thể xác định kiểu của giá trị, và do đó không thể khớp theo kiểu nếu không được trợ giúp. Xét class sau:

**Java**

```java
package examples;

public class ExampleBean {

	// Number of years to calculate the Ultimate Answer
	private final int years;

	// The Answer to Life, the Universe, and Everything
	private final String ultimateAnswer;

	public ExampleBean(int years, String ultimateAnswer) {
		this.years = years;
		this.ultimateAnswer = ultimateAnswer;
	}
}
```

**Kotlin**

```kotlin
package examples

class ExampleBean(
	private val years: Int, // Number of years to calculate the Ultimate Answer
	private val ultimateAnswer: String // The Answer to Life, the Universe, and Everything
)
```

#### Khớp theo kiểu tham số constructor (Constructor argument type matching)

Trong tình huống trên, container có thể khớp theo kiểu với các kiểu đơn giản nếu bạn chỉ định tường minh kiểu của tham số constructor thông qua thuộc tính `type`, như ví dụ sau:

```xml
<bean id="exampleBean" class="examples.ExampleBean">
	<constructor-arg type="int" value="7500000"/>
	<constructor-arg type="java.lang.String" value="42"/>
</bean>
```

#### Index của tham số constructor (Constructor argument index)

Bạn có thể dùng thuộc tính `index` để chỉ định tường minh vị trí (index) của các tham số constructor, như ví dụ sau:

```xml
<bean id="exampleBean" class="examples.ExampleBean">
	<constructor-arg index="0" value="7500000"/>
	<constructor-arg index="1" value="42"/>
</bean>
```

Ngoài việc giải quyết sự mơ hồ khi có nhiều giá trị đơn giản, chỉ định index còn giải quyết sự mơ hồ khi một constructor có hai tham số cùng kiểu.

> **Ghi chú (Note)**
>
> Index bắt đầu từ 0.

#### Tên tham số constructor (Constructor argument name)

Bạn cũng có thể dùng tên tham số của constructor để phân biệt giá trị, như ví dụ sau:

```xml
<bean id="exampleBean" class="examples.ExampleBean">
	<constructor-arg name="years" value="7500000"/>
	<constructor-arg name="ultimateAnswer" value="42"/>
</bean>
```

Hãy nhớ rằng, để cách này hoạt động ngay mà không cần cấu hình thêm, code của bạn phải được biên dịch với cờ `-parameters` để Spring có thể tra cứu tên tham số từ constructor. Nếu bạn không thể hoặc không muốn biên dịch code với cờ `-parameters`, bạn có thể dùng annotation JDK [@ConstructorProperties](https://download.oracle.com/javase/8/docs/api/java/beans/ConstructorProperties.html) để đặt tên tường minh cho các tham số constructor. Khi đó class mẫu sẽ phải trông như sau:

**Java**

```java
package examples;

public class ExampleBean {

	// Fields omitted

	@ConstructorProperties({"years", "ultimateAnswer"})
	public ExampleBean(int years, String ultimateAnswer) {
		this.years = years;
		this.ultimateAnswer = ultimateAnswer;
	}
}
```

**Kotlin**

```kotlin
package examples

class ExampleBean
@ConstructorProperties("years", "ultimateAnswer")
constructor(val years: Int, val ultimateAnswer: String)
```

<a id="beans-setter-injection"></a>
## Dependency Injection dựa trên Setter

DI dựa trên setter được thực hiện bằng cách container gọi các setter method trên bean của bạn sau khi đã gọi một constructor không tham số hoặc một `static` factory method không tham số để khởi tạo bean.

Ví dụ sau cho thấy một class chỉ có thể được tiêm dependency bằng setter injection thuần túy. Class này là Java thông thường. Nó là một POJO không phụ thuộc vào interface, base class hay annotation đặc thù nào của container.

**Java**

```java
public class SimpleMovieLister {

	// the SimpleMovieLister has a dependency on the MovieFinder
	private MovieFinder movieFinder;

	// a setter method so that the Spring container can inject a MovieFinder
	public void setMovieFinder(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}

	// business logic that actually uses the injected MovieFinder is omitted...
}
```

**Kotlin**

```kotlin
class SimpleMovieLister {

	// a late-initialized property so that the Spring container can inject a MovieFinder
	lateinit var movieFinder: MovieFinder

	// business logic that actually uses the injected MovieFinder is omitted...
}
```

`ApplicationContext` hỗ trợ DI dựa trên constructor và dựa trên setter cho các bean mà nó quản lý. Nó cũng hỗ trợ DI dựa trên setter sau khi một số dependency đã được tiêm qua cách dùng constructor. Bạn cấu hình các dependency dưới dạng một `BeanDefinition`, dùng kết hợp với các instance `PropertyEditor` để chuyển đổi property từ định dạng này sang định dạng khác. Tuy nhiên, hầu hết người dùng Spring không làm việc trực tiếp với các class này (tức là bằng code), mà làm việc với các định nghĩa `bean` trong XML, các component có annotation (tức là các class được gắn `@Component`, `@Controller`, v.v.), hoặc các method `@Bean` trong các class `@Configuration` dựa trên Java. Các nguồn này sau đó được chuyển đổi nội bộ thành các instance `BeanDefinition` và được dùng để nạp toàn bộ một instance Spring IoC container.

> **DI dựa trên constructor hay dựa trên setter? (Constructor-based or setter-based DI?)**
>
> Vì bạn có thể kết hợp DI dựa trên constructor và dựa trên setter, một quy tắc kinh nghiệm tốt là dùng constructor cho các dependency bắt buộc và dùng setter method hoặc configuration method cho các dependency tùy chọn. Lưu ý rằng việc dùng annotation [@Autowired](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html) trên một setter method có thể được dùng để biến property thành một dependency bắt buộc; tuy nhiên, constructor injection kèm kiểm tra tham số bằng code (programmatic validation) vẫn được ưu tiên hơn.
>
> Đội ngũ Spring nhìn chung ủng hộ constructor injection, vì nó cho phép bạn hiện thực các component của ứng dụng dưới dạng object bất biến (immutable) và đảm bảo các dependency bắt buộc không bị `null`. Hơn nữa, các component được tiêm qua constructor luôn được trả về cho code phía client (code gọi) ở trạng thái đã khởi tạo đầy đủ. Nói thêm, một số lượng lớn tham số constructor là một "bad code smell", ngụ ý rằng class đó có thể đang gánh quá nhiều trách nhiệm và nên được refactor để phân tách mối quan tâm (separation of concerns) tốt hơn.
>
> Setter injection chủ yếu chỉ nên dùng cho các dependency tùy chọn có thể được gán giá trị mặc định hợp lý ngay bên trong class. Nếu không, phải kiểm tra not-null ở mọi nơi code dùng dependency đó. Một lợi ích của setter injection là setter method giúp object của class đó có thể được cấu hình lại hoặc tiêm lại sau này. Do đó, việc quản lý thông qua [JMX MBeans](https://docs.spring.io/spring-framework/reference/integration/jmx.html) là một trường hợp sử dụng thuyết phục cho setter injection.
>
> Hãy dùng kiểu DI hợp lý nhất cho từng class cụ thể. Đôi khi, khi làm việc với các class của bên thứ ba mà bạn không có mã nguồn, lựa chọn đã được quyết định sẵn cho bạn. Ví dụ, nếu một class của bên thứ ba không cung cấp bất kỳ setter method nào, thì constructor injection có thể là hình thức DI duy nhất khả dụng.

<a id="beans-dependency-resolution"></a>
## Quá trình phân giải Dependency (Dependency Resolution Process)

Container thực hiện việc phân giải dependency của bean như sau:

* `ApplicationContext` được tạo và khởi tạo với configuration metadata mô tả tất cả các bean. Configuration metadata có thể được chỉ định bằng XML, code Java, hoặc annotation.
* Với mỗi bean, các dependency của nó được biểu diễn dưới dạng property, tham số constructor, hoặc tham số của static factory method (nếu bạn dùng nó thay cho constructor thông thường). Các dependency này được cung cấp cho bean khi bean thực sự được tạo.
* Mỗi property hoặc tham số constructor là một định nghĩa thực sự của giá trị cần gán, hoặc là một tham chiếu tới một bean khác trong container.
* Mỗi property hoặc tham số constructor là giá trị sẽ được chuyển đổi từ định dạng đã chỉ định sang kiểu thực sự của property hoặc tham số constructor đó. Mặc định, Spring có thể chuyển đổi một giá trị được cung cấp dưới dạng chuỗi sang mọi kiểu dựng sẵn, như `int`, `long`, `String`, `boolean`, v.v.

Spring container kiểm tra (validate) cấu hình của từng bean khi container được tạo. Tuy nhiên, bản thân các property của bean chưa được gán cho tới khi bean thực sự được tạo. Các bean có scope singleton và được đặt ở chế độ khởi tạo trước (pre-instantiated — mặc định) được tạo khi container được tạo. Các scope được định nghĩa trong [Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html). Ngược lại, bean chỉ được tạo khi nó được yêu cầu. Việc tạo một bean có thể kéo theo việc tạo cả một đồ thị (graph) các bean, khi các dependency của bean và dependency của các dependency đó (cứ thế tiếp tục) được tạo và gán. Lưu ý rằng các lỗi không khớp khi phân giải giữa các dependency đó có thể xuất hiện muộn — tức là vào lần tạo đầu tiên của bean bị ảnh hưởng.

> **Dependency vòng (Circular dependencies)**
>
> Nếu bạn chủ yếu dùng constructor injection, có thể tạo ra một tình huống dependency vòng không thể phân giải được.
>
> Ví dụ: class A cần một instance của class B thông qua constructor injection, và class B cần một instance của class A thông qua constructor injection. Nếu bạn cấu hình bean cho class A và B để tiêm lẫn nhau, Spring IoC container sẽ phát hiện tham chiếu vòng này lúc runtime và ném ra `BeanCurrentlyInCreationException`.
>
> Một giải pháp khả dĩ là sửa mã nguồn của một số class để chúng được cấu hình bằng setter thay vì constructor. Hoặc, tránh constructor injection và chỉ dùng setter injection. Nói cách khác, mặc dù không được khuyến khích, bạn có thể cấu hình dependency vòng bằng setter injection.
>
> Khác với trường hợp thông thường (không có dependency vòng), một dependency vòng giữa bean A và bean B buộc một trong hai bean phải được tiêm vào bean kia trước khi chính nó được khởi tạo đầy đủ (một tình huống "con gà và quả trứng" kinh điển).

Nhìn chung bạn có thể tin rằng Spring sẽ làm đúng. Nó phát hiện các vấn đề cấu hình, chẳng hạn tham chiếu tới bean không tồn tại và dependency vòng, ngay lúc nạp container. Spring gán property và phân giải dependency càng muộn càng tốt, tức là khi bean thực sự được tạo. Điều này có nghĩa là một Spring container đã nạp thành công vẫn có thể sinh ra exception sau đó khi bạn yêu cầu một object, nếu có vấn đề khi tạo object đó hoặc một trong các dependency của nó — ví dụ, bean ném ra exception do thiếu property hoặc property không hợp lệ. Việc một số vấn đề cấu hình có thể bị phát hiện muộn như vậy chính là lý do các implementation của `ApplicationContext` mặc định khởi tạo trước các singleton bean. Đổi lại một chút thời gian và bộ nhớ ban đầu để tạo các bean này trước khi chúng thực sự cần dùng, bạn sẽ phát hiện các vấn đề cấu hình ngay khi `ApplicationContext` được tạo, chứ không phải sau đó. Bạn vẫn có thể ghi đè hành vi mặc định này để các singleton bean được khởi tạo lười (lazy), thay vì được khởi tạo trước một cách háo hức (eagerly).

Nếu không có dependency vòng, khi một hoặc nhiều bean cộng tác được tiêm vào một bean phụ thuộc, mỗi bean cộng tác đều được cấu hình hoàn chỉnh trước khi được tiêm vào bean phụ thuộc. Điều này có nghĩa là, nếu bean A phụ thuộc vào bean B, Spring IoC container sẽ cấu hình hoàn chỉnh bean B trước khi gọi setter method trên bean A. Nói cách khác, bean được khởi tạo (nếu nó không phải là singleton đã được khởi tạo trước), các dependency của nó được gán, và các lifecycle method liên quan (chẳng hạn một [init method được cấu hình](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-initializingbean) hoặc [callback method của InitializingBean](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle-initializingbean)) được gọi.

<a id="beans-some-examples"></a>
## Các ví dụ về Dependency Injection

Ví dụ sau dùng configuration metadata dạng XML cho DI dựa trên setter. Một phần nhỏ của file cấu hình XML Spring chỉ định một số bean definition như sau:

```xml
<bean id="exampleBean" class="examples.ExampleBean">
	<!-- setter injection using the nested ref element -->
	<property name="beanOne">
		<ref bean="anotherExampleBean"/>
	</property>

	<!-- setter injection using the neater ref attribute -->
	<property name="beanTwo" ref="yetAnotherBean"/>
	<property name="integerProperty" value="1"/>
</bean>

<bean id="anotherExampleBean" class="examples.AnotherBean"/>
<bean id="yetAnotherBean" class="examples.YetAnotherBean"/>
```

Ví dụ sau cho thấy class `ExampleBean` tương ứng:

**Java**

```java
public class ExampleBean {

	private AnotherBean beanOne;

	private YetAnotherBean beanTwo;

	private int i;

	public void setBeanOne(AnotherBean beanOne) {
		this.beanOne = beanOne;
	}

	public void setBeanTwo(YetAnotherBean beanTwo) {
		this.beanTwo = beanTwo;
	}

	public void setIntegerProperty(int i) {
		this.i = i;
	}
}
```

**Kotlin**

```kotlin
class ExampleBean {
	lateinit var beanOne: AnotherBean
	lateinit var beanTwo: YetAnotherBean
	var i: Int = 0
}
```

Trong ví dụ trên, các setter được khai báo để khớp với các property được chỉ định trong file XML. Ví dụ sau dùng DI dựa trên constructor:

```xml
<bean id="exampleBean" class="examples.ExampleBean">
	<!-- constructor injection using the nested ref element -->
	<constructor-arg>
		<ref bean="anotherExampleBean"/>
	</constructor-arg>

	<!-- constructor injection using the neater ref attribute -->
	<constructor-arg ref="yetAnotherBean"/>

	<constructor-arg type="int" value="1"/>
</bean>

<bean id="anotherExampleBean" class="examples.AnotherBean"/>
<bean id="yetAnotherBean" class="examples.YetAnotherBean"/>
```

Ví dụ sau cho thấy class `ExampleBean` tương ứng:

**Java**

```java
public class ExampleBean {

	private AnotherBean beanOne;

	private YetAnotherBean beanTwo;

	private int i;

	public ExampleBean(
		AnotherBean anotherBean, YetAnotherBean yetAnotherBean, int i) {
		this.beanOne = anotherBean;
		this.beanTwo = yetAnotherBean;
		this.i = i;
	}
}
```

**Kotlin**

```kotlin
class ExampleBean(
		private val beanOne: AnotherBean,
		private val beanTwo: YetAnotherBean,
		private val i: Int)
```

Các tham số constructor được chỉ định trong bean definition được dùng làm tham số cho constructor của `ExampleBean`.

Giờ hãy xét một biến thể của ví dụ này, trong đó thay vì dùng constructor, Spring được yêu cầu gọi một `static` factory method để trả về một instance của object:

```xml
<bean id="exampleBean" class="examples.ExampleBean" factory-method="createInstance">
	<constructor-arg ref="anotherExampleBean"/>
	<constructor-arg ref="yetAnotherBean"/>
	<constructor-arg value="1"/>
</bean>

<bean id="anotherExampleBean" class="examples.AnotherBean"/>
<bean id="yetAnotherBean" class="examples.YetAnotherBean"/>
```

Ví dụ sau cho thấy class `ExampleBean` tương ứng:

**Java**

```java
public class ExampleBean {

	// a private constructor
	private ExampleBean(...) {
		...
	}

	// a static factory method; the arguments to this method can be
	// considered the dependencies of the bean that is returned,
	// regardless of how those arguments are actually used.
	public static ExampleBean createInstance (
		AnotherBean anotherBean, YetAnotherBean yetAnotherBean, int i) {

		ExampleBean eb = new ExampleBean (...);
		// some other operations...
		return eb;
	}
}
```

**Kotlin**

```kotlin
class ExampleBean private constructor() {
	companion object {
		// a static factory method; the arguments to this method can be
		// considered the dependencies of the bean that is returned,
		// regardless of how those arguments are actually used.
		@JvmStatic
		fun createInstance(anotherBean: AnotherBean, yetAnotherBean: YetAnotherBean, i: Int): ExampleBean {
			val eb = ExampleBean (...)
			// some other operations...
			return eb
		}
	}
}
```

Các tham số cho `static` factory method được cung cấp bởi các phần tử `<constructor-arg/>`, giống hệt như khi thực sự dùng constructor. Kiểu của class được factory method trả về không nhất thiết phải cùng kiểu với class chứa `static` factory method (mặc dù trong ví dụ này thì cùng kiểu). Một instance factory method (không static) cũng có thể được dùng theo cách về cơ bản giống hệt (ngoại trừ việc dùng thuộc tính `factory-bean` thay cho thuộc tính `class`), nên chúng tôi không bàn chi tiết ở đây.
