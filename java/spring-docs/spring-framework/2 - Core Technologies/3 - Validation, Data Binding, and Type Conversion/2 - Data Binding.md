# Data Binding

> Nguồn: [Data Binding](https://docs.spring.io/spring-framework/reference/core/validation/data-binding.html) (Spring Framework 7.1.0)

Data binding (gắn dữ liệu) hữu ích để gắn dữ liệu người dùng nhập vào một object đích, trong đó dữ liệu người dùng nhập là một map với key là các property path, theo [quy ước JavaBeans](#data-binding-conventions). `DataBinder` là class chính hỗ trợ việc này, và nó cung cấp hai cách để gắn dữ liệu người dùng nhập:

* [Constructor binding](#data-binding-constructor-binding) - gắn dữ liệu người dùng nhập vào một public data constructor, tra cứu giá trị đối số constructor trong dữ liệu nhập.
* [Property binding](#data-binding-property-binding) - gắn dữ liệu người dùng nhập vào các setter, khớp key từ dữ liệu nhập với property của cấu trúc object đích.

Bạn có thể áp dụng cả constructor binding và property binding, hoặc chỉ một trong hai.

<a id="data-binding-constructor-binding"></a>
## Constructor Binding

Để dùng constructor binding:

* Tạo một `DataBinder` với `null` làm object đích.
* Đặt `targetType` là class đích.
* Gọi `construct`.

Class đích nên có một public constructor duy nhất hoặc một non-public constructor duy nhất có đối số. Nếu có nhiều constructor, constructor mặc định (nếu có) được dùng.

Mặc định, giá trị đối số được tra cứu theo tên tham số constructor. Spring MVC và WebFlux hỗ trợ ánh xạ tên tùy chỉnh thông qua annotation `@BindParam` trên tham số constructor hoặc field nếu có. Nếu cần, bạn cũng có thể cấu hình một `NameResolver` trên `DataBinder` để tùy chỉnh tên đối số được dùng.

[Chuyển đổi kiểu](#data-binding-conventions) được áp dụng khi cần để chuyển đổi dữ liệu người dùng nhập. Nếu tham số constructor là một object, nó được tạo đệ quy theo cùng cách, nhưng thông qua một property path lồng nhau. Điều đó có nghĩa là constructor binding tạo cả object đích lẫn mọi object mà nó chứa.

Constructor binding hỗ trợ đối số `List`, `Map` và mảng, được chuyển đổi từ một chuỗi đơn (ví dụ, danh sách phân tách bằng dấu phẩy) hoặc dựa trên các key có chỉ số như `accounts[2].name` hay `account[KEY].name`.

Lỗi binding và lỗi chuyển đổi được phản ánh trong `BindingResult` của `DataBinder`. Nếu object đích được tạo thành công, `target` được đặt thành instance vừa tạo sau lời gọi `construct`.

<a id="data-binding-property-binding"></a>
## Property Binding với `BeanWrapper`

Package `org.springframework.beans` tuân theo chuẩn JavaBeans. Một JavaBean là một class có constructor mặc định không đối số và tuân theo quy ước đặt tên, trong đó (ví dụ) một property tên `bingoMadness` sẽ có setter method `setBingoMadness(..)` và getter method `getBingoMadness()`. Để biết thêm về JavaBeans và đặc tả, xem [javabeans](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/java/beans/package-summary.html).

Một class khá quan trọng trong package beans là interface `BeanWrapper` và implementation tương ứng (`BeanWrapperImpl`). Theo trích dẫn từ javadoc, `BeanWrapper` cung cấp chức năng đặt và lấy giá trị property (từng cái hoặc hàng loạt), lấy property descriptor, và truy vấn property để xác định chúng có đọc được hay ghi được không. Ngoài ra, `BeanWrapper` hỗ trợ property lồng nhau, cho phép đặt property trên các sub-property tới một [độ sâu lồng tối đa có thể cấu hình](#data-binding-nested-path-depth). `BeanWrapper` cũng hỗ trợ khả năng thêm các `PropertyChangeListeners` và `VetoableChangeListeners` chuẩn của JavaBeans, mà không cần code hỗ trợ trong class đích. Cuối cùng nhưng không kém quan trọng, `BeanWrapper` hỗ trợ đặt các property có chỉ số (indexed property). `BeanWrapper` thường không được code ứng dụng dùng trực tiếp mà được `DataBinder` và `BeanFactory` dùng.

Cách `BeanWrapper` hoạt động được thể hiện một phần qua tên của nó: nó bọc (wrap) một bean để thực hiện các thao tác trên bean đó, như đặt và lấy property.

<a id="data-binding-conventions"></a>
### Đặt và lấy property cơ bản và lồng nhau (Setting and Getting Basic and Nested Properties)

Việc đặt và lấy property được thực hiện thông qua các biến thể overload của method `setPropertyValue` và `getPropertyValue` của `BeanWrapper`. Xem Javadoc của chúng để biết chi tiết. Bảng dưới cho thấy một số ví dụ về các quy ước này:

**Bảng 1. Ví dụ về property**

| Biểu thức (Expression) | Giải thích (Explanation) |
|---|---|
| `name` | Chỉ property `name` tương ứng với các method `getName()` hoặc `isName()` và `setName(..)`. |
| `account.name` | Chỉ property lồng `name` của property `account`, tương ứng với (ví dụ) các method `getAccount().setName()` hoặc `getAccount().getName()`. |
| `accounts[2]` | Chỉ phần tử thứ ba của indexed property `account`. Indexed property có thể có kiểu `array`, `list`, hoặc collection có thứ tự tự nhiên khác. |
| `accounts[KEY]` | Chỉ giá trị của mục map được đánh chỉ số bằng giá trị `KEY`. |

(Phần tiếp theo không thực sự quan trọng với bạn nếu bạn không định làm việc trực tiếp với `BeanWrapper`. Nếu bạn chỉ dùng `DataBinder` và `BeanFactory` cùng các implementation mặc định của chúng, bạn nên chuyển thẳng tới [phần về `PropertyEditors`](#data-binding-conversion).)

Hai class ví dụ sau dùng `BeanWrapper` để lấy và đặt property:

**Java**

```java
public class Company {

	private String name;
	private Employee managingDirector;

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Employee getManagingDirector() {
		return this.managingDirector;
	}

	public void setManagingDirector(Employee managingDirector) {
		this.managingDirector = managingDirector;
	}
}
```

**Kotlin**

```kotlin
class Company {
	var name: String? = null
	var managingDirector: Employee? = null
}
```

**Java**

```java
public class Employee {

	private String name;

	private float salary;

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public float getSalary() {
		return salary;
	}

	public void setSalary(float salary) {
		this.salary = salary;
	}
}
```

**Kotlin**

```kotlin
class Employee {
	var name: String? = null
	var salary: Float? = null
}
```

Các đoạn code sau cho thấy một số ví dụ về cách lấy và thao tác với một số property của các `Company` và `Employee` đã được khởi tạo:

**Java**

```java
BeanWrapper company = new BeanWrapperImpl(new Company());
// setting the company name..
company.setPropertyValue("name", "Some Company Inc.");
// ... can also be done like this:
PropertyValue value = new PropertyValue("name", "Some Company Inc.");
company.setPropertyValue(value);

// ok, let's create the director and tie it to the company:
BeanWrapper jim = new BeanWrapperImpl(new Employee());
jim.setPropertyValue("name", "Jim Stravinsky");
company.setPropertyValue("managingDirector", jim.getWrappedInstance());

// retrieving the salary of the managingDirector through the company
Float salary = (Float) company.getPropertyValue("managingDirector.salary");
```

**Kotlin**

```kotlin
val company = BeanWrapperImpl(Company())
// setting the company name..
company.setPropertyValue("name", "Some Company Inc.")
// ... can also be done like this:
val value = PropertyValue("name", "Some Company Inc.")
company.setPropertyValue(value)

// ok, let's create the director and tie it to the company:
val jim = BeanWrapperImpl(Employee())
jim.setPropertyValue("name", "Jim Stravinsky")
company.setPropertyValue("managingDirector", jim.wrappedInstance)

// retrieving the salary of the managingDirector through the company
val salary = company.getPropertyValue("managingDirector.salary") as Float?
```

<a id="data-binding-nested-path-depth"></a>
### Độ sâu lồng tối đa cho property path lồng nhau (Maximum Nesting Depth for Nested Property Paths)

Một property path lồng nhau như `managingDirector.salary` được phân giải đệ quy, mỗi cấp cho một property lồng. Vì vậy, độ sâu lồng của một property path tương ứng với số property trung gian phải đi qua để tới được property cuối cùng — ví dụ, `address.country.name` có độ sâu lồng là 2, vì phải đi qua các property `address` và `country` để tới property `name`.

Mặc định, độ sâu lồng của một property path không thể vượt quá 100; tuy nhiên, giá trị `maxNestedPathDepth` có thể cấu hình được. Bạn có thể chỉ định giá trị tùy chỉnh qua `setMaxNestedPathDepth(…)` trên một `ConfigurablePropertyAccessor` như `BeanWrapperImpl`, hoặc trên một `DataBinder` — và do đó cũng trên một `WebDataBinder`, ví dụ bên trong một method `@InitBinder`. Nếu một property path vượt quá giới hạn đã cấu hình, một `InvalidPropertyException` bị ném ra. Chỉ định `0` để tắt hoàn toàn hỗ trợ property path lồng nhau, trong khi vẫn cho phép truy cập property đơn giản, có chỉ số và dạng map — ví dụ `name`, `accounts[2]` hoặc `accounts[KEY]`.

Lưu ý rằng giới hạn này áp dụng cho property binding cũng như cho [constructor binding](#data-binding-constructor-binding) qua `DataBinder.construct`, vì một tham số constructor bản thân là object sẽ được tạo đệ quy thông qua một property path lồng nhau. Với constructor binding, một `BeanInstantiationException` bị ném ra nếu một property path vượt quá giới hạn đã cấu hình.

> **Ghi chú (Note)**
>
> Nếu không có giới hạn như vậy, một property path lồng đủ sâu có thể khiến việc phân giải đệ quy các property path lồng nhau làm cạn kiệt call stack của thread hiện tại, dẫn tới `StackOverflowError` thay vì một exception mang tính mô tả.
>
> Giới hạn `maxNestedPathDepth` cải thiện khả năng chẩn đoán cho trường hợp phổ biến đó bằng cách biến nó thành một exception mang tính mô tả; tuy nhiên, nó không phải là biện pháp phòng vệ được đảm bảo chống lại `StackOverflowError` dưới mọi cấu hình kích thước stack thread của JVM, vì lượng stack tiêu thụ cho mỗi cấp lồng phụ thuộc vào JVM, trạng thái biên dịch JIT của nó, và nền tảng.
>
> Khi binding dữ liệu đầu vào không tin cậy, bạn nên ràng buộc thêm việc binding chỉ với dữ liệu đầu vào mong đợi, như mô tả trong [Model Design](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-data-binding.html#mvc-data-binding-design).

<a id="data-binding-auto-grow"></a>
### Tự động mở rộng path lồng nhau và collection (Auto-growing Nested Paths and Collections)

Khi bật auto-growing, một giá trị `null` bên trong một property path lồng nhau sẽ được điền bằng một instance mới của kiểu property tương ứng — ví dụ, một `Employee` mới cho property `managingDirector` trong `managingDirector.salary` — thay vì dẫn tới `NullValueInNestedPathException`. Auto-growing cũng áp dụng cho mảng và list: nếu một property path tham chiếu tới chỉ số vượt quá kích thước hiện tại của một mảng hoặc `List` — ví dụ, `accounts[2].name` — mảng hoặc `List` được mở rộng tương ứng, và các phần tử mới được tạo khi cần.

Auto-growing được bật mặc định trên `DataBinder` — và do đó cũng trên `WebDataBinder` — nhưng tắt mặc định trên một `BeanWrapperImpl` thuần. Bạn có thể bật hoặc tắt auto-growing qua `setAutoGrowNestedPaths(…)` trên một `ConfigurablePropertyAccessor` như `BeanWrapperImpl`, hoặc trên một `DataBinder` — ví dụ bên trong một method `@InitBinder`.

Khi bật auto-growing, mặc định `DataBinder` không tự động mở rộng một mảng hoặc `List` quá 256 phần tử (xem `DataBinder.DEFAULT_AUTO_GROW_COLLECTION_LIMIT`); tuy nhiên, giá trị `autoGrowCollectionLimit` có thể cấu hình được. Bạn có thể chỉ định giá trị tùy chỉnh qua `setAutoGrowCollectionLimit(…)` trên một `DataBinder` hoặc trên một `ConfigurablePropertyAccessor` như `BeanWrapperImpl`, vốn mặc định không áp đặt giới hạn. Nếu một property path tham chiếu tới chỉ số vượt quá cả kích thước hiện tại của mảng hoặc `List` lẫn giới hạn đã cấu hình, một `InvalidPropertyException` bị ném ra.

Lưu ý rằng `autoGrowCollectionLimit` của một `DataBinder` cũng áp dụng cho các đối số `List` và mảng trong [constructor binding](#data-binding-constructor-binding) qua `DataBinder.construct`, bất kể thiết lập `autoGrowNestedPaths`. Với constructor binding, một `BeanInstantiationException` bị ném ra nếu một property path tham chiếu tới chỉ số vượt quá giới hạn đã cấu hình.

> **Mẹo (Tip)**
>
> Thay vì binding vào một implementation `List` tự điền — như `AutoPopulatingList` của Spring (deprecated kể từ Spring Framework 7.1) hoặc `LazyList` của Apache Commons Collections — hãy dựa vào hỗ trợ auto-grow có sẵn, có thể tắt hoặc giới hạn như mô tả ở trên.

<a id="data-binding-conversion"></a>
## `PropertyEditor`

Spring dùng khái niệm `PropertyEditor` để thực hiện việc chuyển đổi giữa một `Object` và một `String`. Việc biểu diễn property theo cách khác với chính object có thể rất tiện. Ví dụ, một `Date` có thể được biểu diễn theo cách dễ đọc với con người (dưới dạng `String`: `'2007-14-09'`), trong khi ta vẫn có thể chuyển dạng dễ đọc đó về lại ngày ban đầu (hoặc, tốt hơn nữa, chuyển bất kỳ ngày nào nhập ở dạng dễ đọc về object `Date`). Hành vi này có thể đạt được bằng cách đăng ký các custom editor kiểu `java.beans.PropertyEditor`. Đăng ký custom editor trên một `BeanWrapper` hoặc, thay vào đó, trong một IoC container cụ thể (như đã đề cập ở chương trước), giúp nó biết cách chuyển đổi property sang kiểu mong muốn. Để biết thêm về `PropertyEditor`, xem [javadoc của package `java.beans` từ Oracle](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/java/beans/package-summary.html).

Một vài ví dụ về nơi property editing được dùng trong Spring:

* Việc đặt property trên bean được thực hiện bằng các implementation `PropertyEditor`. Khi bạn dùng `String` làm giá trị cho property của một bean khai báo trong file XML, Spring (nếu setter của property tương ứng có tham số `Class`) dùng `ClassEditor` để cố phân giải tham số thành một object `Class`.
* Việc phân tích tham số HTTP request trong framework MVC của Spring được thực hiện bằng đủ loại implementation `PropertyEditor` mà bạn có thể gắn thủ công trong mọi subclass của `CommandController`.

Spring có một số implementation `PropertyEditor` có sẵn để mọi thứ dễ dàng hơn. Tất cả đều nằm trong package `org.springframework.beans.propertyeditors`. Phần lớn (nhưng không phải tất cả, như chỉ ra trong bảng sau) được `BeanWrapperImpl` đăng ký mặc định. Khi property editor có thể cấu hình theo cách nào đó, bạn vẫn có thể đăng ký biến thể của riêng mình để ghi đè cái mặc định. Bảng sau mô tả các implementation `PropertyEditor` khác nhau mà Spring cung cấp:

**Bảng 2. Các implementation `PropertyEditor` có sẵn**

| Class | Giải thích (Explanation) |
|---|---|
| `ByteArrayPropertyEditor` | Editor cho mảng byte. Chuyển chuỗi thành biểu diễn byte tương ứng. Được `BeanWrapperImpl` đăng ký mặc định. |
| `ClassEditor` | Phân tích các String biểu diễn class thành class thực tế và ngược lại. Khi không tìm thấy class, một `IllegalArgumentException` bị ném ra. Được `BeanWrapperImpl` đăng ký mặc định. |
| `CustomBooleanEditor` | Property editor có thể tùy chỉnh cho property `Boolean`. Được `BeanWrapperImpl` đăng ký mặc định nhưng có thể ghi đè bằng cách đăng ký một instance tùy chỉnh của nó làm custom editor. |
| `CustomCollectionEditor` | Property editor cho collection, chuyển đổi bất kỳ `Collection` nguồn nào sang một kiểu `Collection` đích cho trước. |
| `CustomDateEditor` | Property editor có thể tùy chỉnh cho `java.util.Date`, hỗ trợ một `DateFormat` tùy chỉnh. KHÔNG được đăng ký mặc định. Người dùng phải tự đăng ký với định dạng thích hợp khi cần. |
| `CustomNumberEditor` | Property editor có thể tùy chỉnh cho bất kỳ subclass `Number` nào, như `Integer`, `Long`, `Float` hoặc `Double`. Được `BeanWrapperImpl` đăng ký mặc định nhưng có thể ghi đè bằng cách đăng ký một instance tùy chỉnh của nó làm custom editor. |
| `FileEditor` | Phân giải chuỗi thành object `java.io.File`. Được `BeanWrapperImpl` đăng ký mặc định. |
| `InputStreamEditor` | Property editor một chiều, có thể nhận một chuỗi và tạo ra (thông qua `ResourceEditor` và `Resource` trung gian) một `InputStream`, để các property `InputStream` có thể được đặt trực tiếp dưới dạng chuỗi. Lưu ý rằng cách dùng mặc định không đóng `InputStream` cho bạn. Được `BeanWrapperImpl` đăng ký mặc định. |
| `LocaleEditor` | Có thể phân giải chuỗi thành object `Locale` và ngược lại (định dạng chuỗi là `[language]_[country]_[variant]`, giống method `toString()` của `Locale`). Cũng chấp nhận khoảng trắng làm dấu phân cách, thay cho dấu gạch dưới. Được `BeanWrapperImpl` đăng ký mặc định. |
| `PatternEditor` | Có thể phân giải chuỗi thành object `java.util.regex.Pattern` và ngược lại. |
| `PropertiesEditor` | Có thể chuyển chuỗi (định dạng theo định dạng định nghĩa trong javadoc của class `java.util.Properties`) thành object `Properties`. Được `BeanWrapperImpl` đăng ký mặc định. |
| `StringTrimmerEditor` | Property editor cắt khoảng trắng hai đầu chuỗi. Tùy chọn cho phép biến chuỗi rỗng thành giá trị `null`. KHÔNG được đăng ký mặc định — người dùng phải tự đăng ký. |
| `URLEditor` | Có thể phân giải biểu diễn chuỗi của một URL thành object `URL` thực tế. Được `BeanWrapperImpl` đăng ký mặc định. |

Spring dùng `java.beans.PropertyEditorManager` để đặt đường dẫn tìm kiếm cho các property editor có thể cần. Đường dẫn tìm kiếm cũng bao gồm `sun.bean.editors`, chứa các implementation `PropertyEditor` cho các kiểu như `Font`, `Color` và hầu hết các kiểu nguyên thủy. Cũng lưu ý rằng hạ tầng JavaBeans chuẩn tự động phát hiện các class `PropertyEditor` (mà bạn không cần đăng ký tường minh) nếu chúng nằm trong cùng package với class mà chúng xử lý và có cùng tên với class đó, thêm hậu tố `Editor`. Ví dụ, có thể có cấu trúc class và package sau, đủ để class `SomethingEditor` được nhận diện và dùng làm `PropertyEditor` cho các property kiểu `Something`.

```
com
└── example
    └── things
        ├── Something
        └── SomethingEditor // the PropertyEditor for the Something class
```

Lưu ý rằng bạn cũng có thể dùng cơ chế JavaBeans `BeanInfo` chuẩn ở đây (được mô tả phần nào [tại đây](https://docs.oracle.com/javase/tutorial/javabeans/advanced/customization.html)). Ví dụ sau dùng cơ chế `BeanInfo` để đăng ký tường minh một hoặc nhiều instance `PropertyEditor` với các property của một class liên quan:

```
com
└── example
    └── things
        ├── Something
        └── SomethingBeanInfo // the BeanInfo for the Something class
```

Mã nguồn Java sau cho class `SomethingBeanInfo` được tham chiếu gắn một `CustomNumberEditor` với property `age` của class `Something`:

**Java**

```java
public class SomethingBeanInfo extends SimpleBeanInfo {

	public PropertyDescriptor[] getPropertyDescriptors() {
		try {
			final PropertyEditor numberPE = new CustomNumberEditor(Integer.class, true);
			PropertyDescriptor ageDescriptor = new PropertyDescriptor("age", Something.class) {
				@Override
				public PropertyEditor createPropertyEditor(Object bean) {
					return numberPE;
				}
			};
			return new PropertyDescriptor[] { ageDescriptor };
		}
		catch (IntrospectionException ex) {
			throw new Error(ex.toString());
		}
	}
}
```

**Kotlin**

```kotlin
class SomethingBeanInfo : SimpleBeanInfo() {

	override fun getPropertyDescriptors(): Array<PropertyDescriptor> {
		try {
			val numberPE = CustomNumberEditor(Int::class.java, true)
			val ageDescriptor = object : PropertyDescriptor("age", Something::class.java) {
				override fun createPropertyEditor(bean: Any): PropertyEditor {
					return numberPE
				}
			}
			return arrayOf(ageDescriptor)
		} catch (ex: IntrospectionException) {
			throw Error(ex.toString())
		}

	}
}
```

<a id="data-binding-conversion-customeditor-registration"></a>
### `PropertyEditor` tùy chỉnh (Custom `PropertyEditor`s)

Khi đặt bean property dưới dạng giá trị chuỗi, Spring IoC container rốt cuộc dùng các implementation `PropertyEditor` chuẩn của JavaBeans để chuyển các chuỗi này sang kiểu phức tạp của property. Spring đăng ký sẵn một số implementation `PropertyEditor` tùy chỉnh (ví dụ, để chuyển một tên class biểu diễn dưới dạng chuỗi thành object `Class`). Ngoài ra, cơ chế tra cứu `PropertyEditor` JavaBeans chuẩn của Java cho phép một `PropertyEditor` cho một class được đặt tên phù hợp và đặt trong cùng package với class mà nó hỗ trợ, để có thể được tìm thấy tự động.

Nếu cần đăng ký các `PropertyEditors` tùy chỉnh khác, có sẵn một số cơ chế. Cách thủ công nhất, thường không tiện hay được khuyến nghị, là dùng method `registerCustomEditor()` của interface `ConfigurableBeanFactory`, giả sử bạn có một tham chiếu `BeanFactory`. Một cơ chế khác (tiện hơn một chút) là dùng một bean factory post-processor đặc biệt tên `CustomEditorConfigurer`. Dù bạn có thể dùng bean factory post-processor với các implementation `BeanFactory`, `CustomEditorConfigurer` có cấu hình property lồng nhau, nên chúng tôi đặc biệt khuyến nghị dùng nó với `ApplicationContext`, nơi bạn có thể deploy nó tương tự như mọi bean khác và nơi nó có thể được tự động phát hiện và áp dụng.

Lưu ý rằng mọi bean factory và application context tự động dùng một số property editor có sẵn, thông qua việc dùng `BeanWrapper` để xử lý chuyển đổi property. Các property editor chuẩn mà `BeanWrapper` đăng ký được liệt kê ở [phần trước](#data-binding-conversion). Ngoài ra, các `ApplicationContext` cũng ghi đè hoặc thêm các editor bổ sung để xử lý việc tra cứu tài nguyên theo cách phù hợp với kiểu application context cụ thể.

Các instance `PropertyEditor` JavaBeans chuẩn được dùng để chuyển giá trị property biểu diễn dưới dạng chuỗi sang kiểu phức tạp thực tế của property. Bạn có thể dùng `CustomEditorConfigurer`, một bean factory post-processor, để tiện lợi thêm hỗ trợ cho các instance `PropertyEditor` bổ sung vào một `ApplicationContext`.

Xét ví dụ sau, định nghĩa một class người dùng tên `ExoticType` và một class khác tên `DependsOnExoticType`, cần `ExoticType` được đặt làm property:

**Java**

```java
package example;

public class ExoticType {

	private String name;

	public ExoticType(String name) {
		this.name = name;
	}
}

public class DependsOnExoticType {

	private ExoticType type;

	public void setType(ExoticType type) {
		this.type = type;
	}
}
```

**Kotlin**

```kotlin
package example

class ExoticType(val name: String)

class DependsOnExoticType {

	var type: ExoticType? = null
}
```

Khi mọi thứ được thiết lập đúng, ta muốn có thể gán property type dưới dạng chuỗi, và một `PropertyEditor` sẽ chuyển nó thành một instance `ExoticType` thực tế. Bean definition sau cho thấy cách thiết lập quan hệ này:

```xml
<bean id="sample" class="example.DependsOnExoticType">
	<property name="type" value="aNameForExoticType"/>
</bean>
```

Implementation `PropertyEditor` có thể trông tương tự như sau:

**Java**

```java
package example;

import java.beans.PropertyEditorSupport;

// converts string representation to ExoticType object
public class ExoticTypeEditor extends PropertyEditorSupport {

	public void setAsText(String text) {
		setValue(new ExoticType(text.toUpperCase()));
	}
}
```

**Kotlin**

```kotlin
package example

import java.beans.PropertyEditorSupport

// converts string representation to ExoticType object
class ExoticTypeEditor : PropertyEditorSupport() {

	override fun setAsText(text: String) {
		value = ExoticType(text.toUpperCase())
	}
}
```

Cuối cùng, ví dụ sau cho thấy cách dùng `CustomEditorConfigurer` để đăng ký `PropertyEditor` mới với `ApplicationContext`, khi đó nó có thể dùng editor này khi cần:

```xml
<bean class="org.springframework.beans.factory.config.CustomEditorConfigurer">
	<property name="customEditors">
		<map>
			<entry key="example.ExoticType" value="example.ExoticTypeEditor"/>
		</map>
	</property>
</bean>
```

<a id="data-binding-conversion-customeditor-registration-per"></a>
### `PropertyEditorRegistrar`

Một cơ chế khác để đăng ký property editor với Spring container là tạo và dùng một `PropertyEditorRegistrar`. Interface này đặc biệt hữu ích khi bạn cần dùng cùng một bộ property editor trong nhiều tình huống khác nhau. Bạn có thể viết một registrar tương ứng và tái sử dụng nó trong mỗi trường hợp. Các instance `PropertyEditorRegistrar` hoạt động cùng với một interface tên `PropertyEditorRegistry`, một interface được `BeanWrapper` (và `DataBinder`) của Spring implement. Các instance `PropertyEditorRegistrar` đặc biệt tiện khi dùng cùng `CustomEditorConfigurer` (mô tả [tại đây](#data-binding-conversion-customeditor-registration)), vốn để lộ một property tên `setPropertyEditorRegistrars(..)`. Các instance `PropertyEditorRegistrar` được thêm vào một `CustomEditorConfigurer` theo cách này có thể dễ dàng được chia sẻ với `DataBinder` và các controller Spring MVC. Hơn nữa, nó tránh được nhu cầu đồng bộ hóa (synchronization) trên các custom editor: một `PropertyEditorRegistrar` được kỳ vọng tạo các instance `PropertyEditor` mới cho mỗi lần thử tạo bean.

Ví dụ sau cho thấy cách tạo implementation `PropertyEditorRegistrar` của riêng bạn:

**Java**

```java
package com.foo.editors.spring;

public final class CustomPropertyEditorRegistrar implements PropertyEditorRegistrar {

	public void registerCustomEditors(PropertyEditorRegistry registry) {

		// it is expected that new PropertyEditor instances are created
		registry.registerCustomEditor(ExoticType.class, new ExoticTypeEditor());

		// you could register as many custom property editors as are required here...
	}
}
```

**Kotlin**

```kotlin
package com.foo.editors.spring

import org.springframework.beans.PropertyEditorRegistrar
import org.springframework.beans.PropertyEditorRegistry

class CustomPropertyEditorRegistrar : PropertyEditorRegistrar {

	override fun registerCustomEditors(registry: PropertyEditorRegistry) {

		// it is expected that new PropertyEditor instances are created
		registry.registerCustomEditor(ExoticType::class.java, ExoticTypeEditor())

		// you could register as many custom property editors as are required here...
	}
}
```

Xem thêm `org.springframework.beans.support.ResourceEditorRegistrar` để có một ví dụ implementation `PropertyEditorRegistrar`. Hãy để ý cách trong implementation method `registerCustomEditors(..)`, nó tạo instance mới cho mỗi property editor.

Ví dụ tiếp theo cho thấy cách cấu hình một `CustomEditorConfigurer` và tiêm một instance `CustomPropertyEditorRegistrar` của chúng ta vào nó:

```xml
<bean class="org.springframework.beans.factory.config.CustomEditorConfigurer">
	<property name="propertyEditorRegistrars">
		<list>
			<ref bean="customPropertyEditorRegistrar"/>
		</list>
	</property>
</bean>

<bean id="customPropertyEditorRegistrar"
	class="com.foo.editors.spring.CustomPropertyEditorRegistrar"/>
```

Cuối cùng (và hơi lệch khỏi trọng tâm của chương này), với những ai dùng [web framework MVC của Spring](https://docs.spring.io/spring-framework/reference/web/webmvc.html#mvc), dùng `PropertyEditorRegistrar` cùng các web controller có data binding có thể rất tiện. Ví dụ sau dùng một `PropertyEditorRegistrar` trong implementation của một method `@InitBinder`:

**Java**

```java
@Controller
public class RegisterUserController {

	private final PropertyEditorRegistrar customPropertyEditorRegistrar;

	RegisterUserController(PropertyEditorRegistrar propertyEditorRegistrar) {
		this.customPropertyEditorRegistrar = propertyEditorRegistrar;
	}

	@InitBinder
	void initBinder(WebDataBinder binder) {
		this.customPropertyEditorRegistrar.registerCustomEditors(binder);
	}

	// other methods related to registering a User
}
```

**Kotlin**

```kotlin
@Controller
class RegisterUserController(
	private val customPropertyEditorRegistrar: PropertyEditorRegistrar) {

	@InitBinder
	fun initBinder(binder: WebDataBinder) {
		this.customPropertyEditorRegistrar.registerCustomEditors(binder)
	}

	// other methods related to registering a User
}
```

Kiểu đăng ký `PropertyEditor` này có thể dẫn tới code ngắn gọn (implementation của method `@InitBinder` chỉ dài một dòng) và cho phép code đăng ký `PropertyEditor` dùng chung được đóng gói trong một class rồi chia sẻ cho bao nhiêu controller tùy ý.
