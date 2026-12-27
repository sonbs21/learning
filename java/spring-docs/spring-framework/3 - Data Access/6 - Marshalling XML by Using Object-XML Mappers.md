# Marshalling XML bằng Object-XML Mapper (Marshalling XML by Using Object-XML Mappers)

> Nguồn: [Marshalling XML by Using Object-XML Mappers](https://docs.spring.io/spring-framework/reference/data-access/oxm.html) (Spring Framework 7.1.0)

<a id="oxm-introduction"></a>
## Giới thiệu (Introduction)

Chương này mô tả hỗ trợ Object-XML Mapping của Spring. Object-XML Mapping (viết tắt là O-X mapping) là hành động chuyển đổi một tài liệu XML sang object và ngược lại. Quá trình chuyển đổi này còn được gọi là XML Marshalling, hay XML Serialization. Chương này dùng các thuật ngữ này thay thế cho nhau.

Trong lĩnh vực O-X mapping, một marshaller chịu trách nhiệm tuần tự hóa (serialize) một object (đồ thị object) sang XML. Tương tự, một unmarshaller giải tuần tự hóa (deserialize) XML thành một đồ thị object. XML này có thể ở dạng một DOM document, một input hoặc output stream, hoặc một SAX handler.

Một số lợi ích của việc dùng Spring cho nhu cầu O/X mapping là:

* [Dễ cấu hình](#oxm-ease-of-configuration)
* [Interface nhất quán](#oxm-consistent-interfaces)
* [Cây phân cấp Exception nhất quán](#oxm-consistent-exception-hierarchy)

<a id="oxm-ease-of-configuration"></a>
### Dễ cấu hình (Ease of configuration)

Bean factory của Spring giúp dễ dàng cấu hình các marshaller mà không cần dựng JAXB context, JiBX binding factory, v.v. Bạn có thể cấu hình các marshaller như bất kỳ bean nào khác trong application context. Ngoài ra, cấu hình dựa trên XML namespace có sẵn cho một số marshaller, khiến việc cấu hình còn đơn giản hơn.

<a id="oxm-consistent-interfaces"></a>
### Interface nhất quán (Consistent Interfaces)

O-X mapping của Spring hoạt động thông qua hai interface toàn cục: [`Marshaller`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/oxm/Marshaller.html) và [`Unmarshaller`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/oxm/Unmarshaller.html). Các abstraction này cho phép bạn chuyển đổi giữa các framework O-X mapping tương đối dễ dàng, với ít hoặc không cần thay đổi trên các class thực hiện marshalling. Cách tiếp cận này có thêm lợi ích là cho phép thực hiện XML marshalling theo kiểu kết hợp tùy ý (ví dụ, một phần marshalling dùng JAXB và một phần dùng XStream) theo cách không xâm lấn, cho phép bạn tận dụng điểm mạnh của từng công nghệ.

<a id="oxm-consistent-exception-hierarchy"></a>
### Cây phân cấp Exception nhất quán (Consistent Exception Hierarchy)

Spring cung cấp việc chuyển đổi exception từ công cụ O-X mapping bên dưới sang cây phân cấp exception riêng của nó với `XmlMappingException` là exception gốc. Các runtime exception này bọc exception gốc để không mất thông tin nào.

<a id="oxm-marshaller-unmarshaller"></a>
## `Marshaller` và `Unmarshaller` (`Marshaller` and `Unmarshaller`)

Như đã nêu trong [phần giới thiệu](#oxm-introduction), một marshaller tuần tự hóa một object sang XML, và một unmarshaller giải tuần tự hóa luồng XML thành một object. Mục này mô tả hai interface của Spring được dùng cho mục đích này.

<a id="oxm-marshaller"></a>
### Tìm hiểu `Marshaller` (Understanding `Marshaller`)

Spring trừu tượng hóa mọi thao tác marshalling đằng sau interface `org.springframework.oxm.Marshaller`, với method chính như sau:

```java
public interface Marshaller {

	/**
	 * Marshal the object graph with the given root into the provided Result.
	 */
	void marshal(Object graph, Result result) throws XmlMappingException, IOException;
}
```

Interface `Marshaller` có một method chính, marshal object cho trước vào một `javax.xml.transform.Result` cho trước. Result là một tagging interface về cơ bản đại diện cho một abstraction đầu ra XML. Các implementation cụ thể bọc các dạng biểu diễn XML khác nhau, như bảng sau cho thấy:

| Implementation của Result | Dạng biểu diễn XML được bọc |
|---|---|
| `DOMResult` | `org.w3c.dom.Node` |
| `SAXResult` | `org.xml.sax.ContentHandler` |
| `StreamResult` | `java.io.File`, `java.io.OutputStream`, hoặc `java.io.Writer` |

> **Ghi chú (Note)**
>
> Dù method `marshal()` nhận một object thuần làm tham số đầu tiên, hầu hết các implementation `Marshaller` không thể xử lý object tùy ý. Thay vào đó, một class object phải được ánh xạ trong một file mapping, được đánh dấu bằng annotation, được đăng ký với marshaller, hoặc có một base class chung. Tham khảo các mục sau trong chương này để biết công nghệ O-X của bạn quản lý điều này thế nào.

<a id="oxm-unmarshaller"></a>
### Tìm hiểu `Unmarshaller` (Understanding `Unmarshaller`)

Tương tự `Marshaller`, ta có interface `org.springframework.oxm.Unmarshaller`, như listing sau:

```java
public interface Unmarshaller {

	/**
	 * Unmarshal the given provided Source into an object graph.
	 */
	Object unmarshal(Source source) throws XmlMappingException, IOException;
}
```

Interface này cũng có một method, đọc từ `javax.xml.transform.Source` cho trước (một abstraction đầu vào XML) và trả về object đọc được. Giống `Result`, `Source` là một tagging interface có ba implementation cụ thể. Mỗi cái bọc một dạng biểu diễn XML khác nhau, như bảng sau cho thấy:

| Implementation của Source | Dạng biểu diễn XML được bọc |
|---|---|
| `DOMSource` | `org.w3c.dom.Node` |
| `SAXSource` | `org.xml.sax.InputSource`, và `org.xml.sax.XMLReader` |
| `StreamSource` | `java.io.File`, `java.io.InputStream`, hoặc `java.io.Reader` |

Dù có hai interface marshalling riêng biệt (`Marshaller` và `Unmarshaller`), mọi implementation trong Spring-WS đều implement cả hai trong một class. Điều này có nghĩa là bạn có thể kết nối một class marshaller và tham chiếu tới nó vừa như marshaller vừa như unmarshaller trong `applicationContext.xml`.

<a id="oxm-xmlmappingexception"></a>
### Tìm hiểu `XmlMappingException` (Understanding `XmlMappingException`)

Spring chuyển đổi exception từ công cụ O-X mapping bên dưới sang cây phân cấp exception riêng của nó với `XmlMappingException` là exception gốc. Các runtime exception này bọc exception gốc để không mất thông tin nào.

Ngoài ra, `MarshallingFailureException` và `UnmarshallingFailureException` cung cấp sự phân biệt giữa thao tác marshalling và unmarshalling, ngay cả khi công cụ O-X mapping bên dưới không làm vậy.

Cây phân cấp exception O-X Mapping được thể hiện trong hình sau:

![oxm exceptions](https://docs.spring.io/spring-framework/reference/_images/oxm-exceptions.png)

<a id="oxm-usage"></a>
## Dùng `Marshaller` và `Unmarshaller` (Using `Marshaller` and `Unmarshaller`)

Bạn có thể dùng OXM của Spring cho rất nhiều tình huống. Trong ví dụ sau, ta dùng nó để marshal các thiết lập của một ứng dụng do Spring quản lý thành một file XML. Trong ví dụ sau, ta dùng một JavaBean đơn giản để biểu diễn các thiết lập:

**Java**

```java
public class Settings {

	private boolean fooEnabled;

	public boolean isFooEnabled() {
		return fooEnabled;
	}

	public void setFooEnabled(boolean fooEnabled) {
		this.fooEnabled = fooEnabled;
	}
}
```

**Kotlin**

```kotlin
class Settings {
	var isFooEnabled: Boolean = false
}
```

Class ứng dụng dùng bean này để lưu thiết lập của nó. Ngoài method main, class có hai method: `saveSettings()` lưu bean thiết lập vào một file tên `settings.xml`, và `loadSettings()` nạp lại các thiết lập này. Method `main()` sau dựng một application context của Spring và gọi hai method này:

**Java**

```java
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.oxm.Marshaller;
import org.springframework.oxm.Unmarshaller;

public class Application {

	private static final String FILE_NAME = "settings.xml";
	private Settings settings = new Settings();
	private Marshaller marshaller;
	private Unmarshaller unmarshaller;

	public void setMarshaller(Marshaller marshaller) {
		this.marshaller = marshaller;
	}

	public void setUnmarshaller(Unmarshaller unmarshaller) {
		this.unmarshaller = unmarshaller;
	}

	public void saveSettings() throws IOException {
		try (FileOutputStream os = new FileOutputStream(FILE_NAME)) {
			this.marshaller.marshal(settings, new StreamResult(os));
		}
	}

	public void loadSettings() throws IOException {
		try (FileInputStream is = new FileInputStream(FILE_NAME)) {
			this.settings = (Settings) this.unmarshaller.unmarshal(new StreamSource(is));
		}
	}

	public static void main(String[] args) throws IOException {
		ApplicationContext appContext =
				new ClassPathXmlApplicationContext("applicationContext.xml");
		Application application = (Application) appContext.getBean("application");
		application.saveSettings();
		application.loadSettings();
	}
}
```

**Kotlin**

```kotlin
class Application {

	lateinit var marshaller: Marshaller

	lateinit var unmarshaller: Unmarshaller

	fun saveSettings() {
		FileOutputStream(FILE_NAME).use { outputStream -> marshaller.marshal(settings, StreamResult(outputStream)) }
	}

	fun loadSettings() {
		FileInputStream(FILE_NAME).use { inputStream -> settings = unmarshaller.unmarshal(StreamSource(inputStream)) as Settings }
	}
}

private const val FILE_NAME = "settings.xml"

fun main(args: Array<String>) {
	val appContext = ClassPathXmlApplicationContext("applicationContext.xml")
	val application = appContext.getBean("application") as Application
	application.saveSettings()
	application.loadSettings()
}
```

`Application` yêu cầu đặt cả property `marshaller` lẫn `unmarshaller`. Ta có thể làm vậy bằng `applicationContext.xml` sau:

```xml
<beans>
	<bean id="application" class="Application">
		<property name="marshaller" ref="xstreamMarshaller" />
		<property name="unmarshaller" ref="xstreamMarshaller" />
	</bean>
	<bean id="xstreamMarshaller" class="org.springframework.oxm.xstream.XStreamMarshaller"/>
</beans>
```

Application context này dùng XStream, nhưng ta có thể dùng bất kỳ instance marshaller nào khác được mô tả ở phần sau của chương này. Lưu ý rằng, mặc định, XStream không cần cấu hình gì thêm, nên bean definition khá đơn giản. Cũng lưu ý rằng `XStreamMarshaller` implement cả `Marshaller` lẫn `Unmarshaller`, nên ta có thể tham chiếu tới bean `xstreamMarshaller` trong cả property `marshaller` lẫn `unmarshaller` của ứng dụng.

Ứng dụng mẫu này tạo ra file `settings.xml` sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings foo-enabled="false"/>
```

<a id="oxm-schema-based-config"></a>
## XML Configuration Namespace

Bạn có thể cấu hình các marshaller ngắn gọn hơn bằng các thẻ từ namespace OXM. Để các thẻ này có sẵn, trước hết bạn phải tham chiếu schema thích hợp trong phần mở đầu của file cấu hình XML. Ví dụ sau cho thấy cách làm:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:oxm="http://www.springframework.org/schema/oxm" (1)
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/oxm
		https://www.springframework.org/schema/oxm/spring-oxm.xsd"> (2)
```

1. Tham chiếu schema `oxm`.
2. Chỉ định vị trí schema `oxm`.

Schema cung cấp các phần tử sau:

* [`jaxb2-marshaller`](#oxm-jaxb2-xsd)
* [`jibx-marshaller`](#oxm-jibx-xsd)

Mỗi thẻ được giải thích trong mục của marshaller tương ứng. Tuy nhiên, lấy ví dụ, cấu hình một JAXB2 marshaller có thể giống như sau:

```xml
<oxm:jaxb2-marshaller id="marshaller" contextPath="org.springframework.ws.samples.airline.schema"/>
```

<a id="oxm-jaxb"></a>
## JAXB

JAXB binding compiler dịch một W3C XML Schema thành một hoặc nhiều class Java, một file `jaxb.properties`, và có thể một số file resource. JAXB cũng cung cấp cách sinh schema từ các class Java có annotation.

Spring hỗ trợ JAXB 2.0 API làm chiến lược XML marshalling, theo các interface `Marshaller` và `Unmarshaller` được mô tả trong [`Marshaller` và `Unmarshaller`](#oxm-marshaller-unmarshaller). Các class tích hợp tương ứng nằm trong package `org.springframework.oxm.jaxb`.

<a id="oxm-jaxb2"></a>
### Dùng `Jaxb2Marshaller` (Using `Jaxb2Marshaller`)

Class `Jaxb2Marshaller` implement cả hai interface `Marshaller` và `Unmarshaller` của Spring. Nó cần một context path để hoạt động. Bạn có thể đặt context path bằng cách đặt property `contextPath`. Context path là một danh sách tên package Java phân tách bằng dấu hai chấm, chứa các class sinh ra từ schema. Nó cũng cung cấp một property `classesToBeBound`, cho phép bạn đặt một mảng class được marshaller hỗ trợ. Việc validate schema được thực hiện bằng cách chỉ định một hoặc nhiều schema resource cho bean, như ví dụ sau:

```xml
<beans>
	<bean id="jaxb2Marshaller" class="org.springframework.oxm.jaxb.Jaxb2Marshaller">
		<property name="classesToBeBound">
			<list>
				<value>org.springframework.oxm.jaxb.Flight</value>
				<value>org.springframework.oxm.jaxb.Flights</value>
			</list>
		</property>
		<property name="schema" value="classpath:org/springframework/oxm/schema.xsd"/>
	</bean>

	...

</beans>
```

<a id="oxm-jaxb2-xsd"></a>
#### XML Configuration Namespace

Phần tử `jaxb2-marshaller` cấu hình một `org.springframework.oxm.jaxb.Jaxb2Marshaller`, như ví dụ sau:

```xml
<oxm:jaxb2-marshaller id="marshaller" contextPath="org.springframework.ws.samples.airline.schema"/>
```

Ngoài ra, bạn có thể cung cấp danh sách class để bind vào marshaller bằng phần tử con `class-to-be-bound`:

```xml
<oxm:jaxb2-marshaller id="marshaller">
	<oxm:class-to-be-bound name="org.springframework.ws.samples.airline.schema.Airport"/>
	<oxm:class-to-be-bound name="org.springframework.ws.samples.airline.schema.Flight"/>
	...
</oxm:jaxb2-marshaller>
```

Bảng sau mô tả các thuộc tính có sẵn:

| Thuộc tính | Mô tả | Bắt buộc |
|---|---|---|
| `id` | ID của marshaller | Không |
| `contextPath` | JAXB Context path | Không |

<a id="oxm-jibx"></a>
## JiBX

Framework JiBX cung cấp một giải pháp tương tự những gì Hibernate cung cấp cho ORM: Một binding definition định nghĩa các quy tắc về cách các object Java của bạn được chuyển đổi sang hoặc từ XML. Sau khi chuẩn bị binding và biên dịch các class, một JiBX binding compiler cải tiến các file class và thêm code để xử lý việc chuyển đổi các instance của class từ hoặc sang XML.

Để biết thêm thông tin về JiBX, xem [trang web JiBX](http://jibx.sourceforge.net/). Các class tích hợp của Spring nằm trong package `org.springframework.oxm.jibx`.

<a id="oxm-jibx-marshaller"></a>
### Dùng `JibxMarshaller` (Using `JibxMarshaller`)

Class `JibxMarshaller` implement cả interface `Marshaller` lẫn `Unmarshaller`. Để hoạt động, nó cần tên của class cần marshal, mà bạn có thể đặt bằng property `targetClass`. Tùy chọn, bạn có thể đặt tên binding bằng cách đặt property `bindingName`. Trong ví dụ sau, ta bind class `Flights`:

```xml
<beans>
	<bean id="jibxFlightsMarshaller" class="org.springframework.oxm.jibx.JibxMarshaller">
		<property name="targetClass">org.springframework.oxm.jibx.Flights</property>
	</bean>
	...
</beans>
```

Một `JibxMarshaller` được cấu hình cho một class duy nhất. Nếu muốn marshal nhiều class, bạn phải cấu hình nhiều instance `JibxMarshaller` với các giá trị property `targetClass` khác nhau.

<a id="oxm-jibx-xsd"></a>
#### XML Configuration Namespace

Thẻ `jibx-marshaller` cấu hình một `org.springframework.oxm.jibx.JibxMarshaller`, như ví dụ sau:

```xml
<oxm:jibx-marshaller id="marshaller" target-class="org.springframework.ws.samples.airline.schema.Flight"/>
```

Bảng sau mô tả các thuộc tính có sẵn:

| Thuộc tính | Mô tả | Bắt buộc |
|---|---|---|
| `id` | ID của marshaller | Không |
| `target-class` | Class đích cho marshaller này | Có |
| `bindingName` | Tên binding được marshaller này dùng | Không |

<a id="oxm-xstream"></a>
## XStream

XStream là một thư viện đơn giản để tuần tự hóa object sang XML và ngược lại. Nó không cần bất kỳ mapping nào và sinh ra XML sạch.

Để biết thêm thông tin về XStream, xem [trang web XStream](https://x-stream.github.io/). Các class tích hợp của Spring nằm trong package `org.springframework.oxm.xstream`.

<a id="oxm-xstream-marshaller"></a>
### Dùng `XStreamMarshaller` (Using `XStreamMarshaller`)

`XStreamMarshaller` không cần cấu hình gì và có thể được cấu hình trực tiếp trong application context. Để tùy biến thêm XML, bạn có thể đặt một alias map, gồm các alias chuỗi ánh xạ tới class, như ví dụ sau:

```xml
<beans>
	<bean id="xstreamMarshaller" class="org.springframework.oxm.xstream.XStreamMarshaller">
		<property name="aliases">
			<props>
				<prop key="Flight">org.springframework.oxm.xstream.Flight</prop>
			</props>
		</property>
	</bean>
	...
</beans>
```

> **Cảnh báo (Warning)**
>
> Mặc định, XStream cho phép unmarshal các class tùy ý, điều có thể dẫn tới các hiệu ứng Java serialization không an toàn. Vì vậy, chúng tôi không khuyến nghị dùng `XStreamMarshaller` để unmarshal XML từ nguồn bên ngoài (tức là từ Web), vì điều này có thể dẫn tới lỗ hổng bảo mật.

Nếu bạn chọn dùng `XStreamMarshaller` để unmarshal XML từ nguồn bên ngoài, hãy đặt property `supportedClasses` trên `XStreamMarshaller`, như ví dụ sau:

```xml
<bean id="xstreamMarshaller" class="org.springframework.oxm.xstream.XStreamMarshaller">
	<property name="supportedClasses" value="org.springframework.oxm.xstream.Flight"/>
	...
</bean>
```

Làm vậy đảm bảo chỉ các class đã đăng ký mới đủ điều kiện để unmarshal.

Ngoài ra, bạn có thể đăng ký [các converter tùy chỉnh](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/oxm/xstream/XStreamMarshaller.html#setConverters(com.thoughtworks.xstream.converters.ConverterMatcher...)) để đảm bảo chỉ các class được hỗ trợ của bạn mới có thể được unmarshal. Bạn có thể muốn thêm một `CatchAllConverter` làm converter cuối cùng trong danh sách, bên cạnh các converter hỗ trợ tường minh các domain class cần được hỗ trợ. Nhờ vậy, các converter XStream mặc định có độ ưu tiên thấp hơn và có thể có lỗ hổng bảo mật sẽ không được gọi.

> **Ghi chú (Note)**
>
> Lưu ý rằng XStream là một thư viện XML serialization, không phải một thư viện data binding. Do đó, nó hỗ trợ namespace hạn chế. Kết quả là nó khá không phù hợp để dùng trong Web Services.
