# Viết XML Schema (XML Schema Authoring)

> Nguồn: [XML Schema Authoring](https://docs.spring.io/spring-framework/reference/core/appendix/xml-custom.html) (Spring Framework 7.1.0)

Kể từ phiên bản 2.0, Spring có một cơ chế để thêm các phần mở rộng dựa trên schema vào định dạng XML cơ bản của Spring dùng để định nghĩa và cấu hình bean. Mục này trình bày cách viết các bộ parse bean definition XML tùy chỉnh của riêng bạn và tích hợp chúng vào Spring IoC container.

Để thuận tiện cho việc viết file cấu hình bằng một trình soạn thảo XML hiểu schema, cơ chế cấu hình XML mở rộng được của Spring dựa trên XML Schema. Nếu bạn chưa quen với các phần mở rộng cấu hình XML hiện có đi kèm bản phân phối Spring chuẩn, bạn nên đọc trước mục [XML Schemas](1%20-%20XML%20Schemas.md).

<a id="xsd-custom-introduction"></a>
Để tạo các phần mở rộng cấu hình XML mới:

* [Viết](#xsd-custom-schema) một XML schema để mô tả (các) phần tử tùy chỉnh của bạn.
* [Viết code](#xsd-custom-namespacehandler) một implementation `NamespaceHandler` tùy chỉnh.
* [Viết code](#xsd-custom-parser) một hoặc nhiều implementation `BeanDefinitionParser` (đây là nơi công việc thực sự được thực hiện).
* [Đăng ký](#xsd-custom-registration) các thành phần mới của bạn với Spring.

Để có một ví dụ thống nhất, ta tạo một phần mở rộng XML (một phần tử XML tùy chỉnh) cho phép cấu hình các object kiểu `SimpleDateFormat` (từ package `java.text`). Khi xong, ta sẽ có thể định nghĩa các bean definition kiểu `SimpleDateFormat` như sau:

```xml
<myns:dateformat id="dateFormat"
	pattern="yyyy-MM-dd HH:mm"
	lenient="true"/>
```

(Các ví dụ chi tiết hơn nhiều sẽ có ở phần sau của phụ lục này. Mục đích của ví dụ đơn giản đầu tiên này là dẫn bạn qua các bước cơ bản để tạo một phần mở rộng tùy chỉnh.)

<a id="xsd-custom-schema"></a>
## Viết Schema (Authoring the Schema)

Việc tạo một phần mở rộng cấu hình XML để dùng với IoC container của Spring bắt đầu bằng việc viết một XML Schema mô tả phần mở rộng. Với ví dụ của ta, ta dùng schema sau để cấu hình các object `SimpleDateFormat`:

```xml
<!-- myns.xsd (inside package org/springframework/samples/xml) -->

<?xml version="1.0" encoding="UTF-8"?>
<xsd:schema xmlns="http://www.mycompany.example/schema/myns"
		xmlns:xsd="http://www.w3.org/2001/XMLSchema"
		xmlns:beans="http://www.springframework.org/schema/beans"
		targetNamespace="http://www.mycompany.example/schema/myns"
		elementFormDefault="qualified"
		attributeFormDefault="unqualified">

	<xsd:import namespace="http://www.springframework.org/schema/beans"/>

	<xsd:element name="dateformat">
		<xsd:complexType>
			<xsd:complexContent>
				<xsd:extension base="beans:identifiedType"> (1)
					<xsd:attribute name="lenient" type="xsd:boolean"/>
					<xsd:attribute name="pattern" type="xsd:string" use="required"/>
				</xsd:extension>
			</xsd:complexContent>
		</xsd:complexType>
	</xsd:element>
</xsd:schema>
```

1. Dòng được chỉ ra chứa một extension base cho mọi thẻ có thể định danh (nghĩa là chúng có thuộc tính `id` mà ta có thể dùng làm định danh bean trong container). Ta có thể dùng thuộc tính này vì đã import namespace `beans` do Spring cung cấp.

Schema trên cho phép ta cấu hình các object `SimpleDateFormat` trực tiếp trong file XML application context bằng phần tử `<myns:dateformat/>`, như ví dụ sau:

```xml
<myns:dateformat id="dateFormat"
	pattern="yyyy-MM-dd HH:mm"
	lenient="true"/>
```

Lưu ý rằng, sau khi đã tạo các class hạ tầng, đoạn XML trên về cơ bản giống đoạn XML sau:

```xml
<bean id="dateFormat" class="java.text.SimpleDateFormat">
	<constructor-arg value="yyyy-MM-dd HH:mm"/>
	<property name="lenient" value="true"/>
</bean>
```

Đoạn thứ hai trong hai đoạn trên tạo một bean trong container (được định danh bằng tên `dateFormat`, kiểu `SimpleDateFormat`) với một vài property được đặt.

> **Ghi chú (Note)**
>
> Cách tiếp cận dựa trên schema để tạo định dạng cấu hình cho phép tích hợp chặt chẽ với một IDE có trình soạn thảo XML hiểu schema. Bằng một schema được viết đúng, bạn có thể dùng tự động hoàn thành (autocompletion) để người dùng chọn giữa nhiều tùy chọn cấu hình được định nghĩa trong enumeration.

<a id="xsd-custom-namespacehandler"></a>
## Viết code `NamespaceHandler` (Coding a `NamespaceHandler`)

Ngoài schema, ta cần một `NamespaceHandler` để parse mọi phần tử của namespace cụ thể này mà Spring gặp khi parse file cấu hình. Với ví dụ này, `NamespaceHandler` nên đảm nhận việc parse phần tử `myns:dateformat`.

Interface `NamespaceHandler` có ba method:

* `init()`: Cho phép khởi tạo `NamespaceHandler` và được Spring gọi trước khi handler được dùng.
* `BeanDefinition parse(Element, ParserContext)`: Được gọi khi Spring gặp một phần tử cấp cao nhất (không lồng trong một bean definition hoặc một namespace khác). Bản thân method này có thể đăng ký bean definition, trả về một bean definition, hoặc cả hai.
* `BeanDefinitionHolder decorate(Node, BeanDefinitionHolder, ParserContext)`: Được gọi khi Spring gặp một thuộc tính hoặc phần tử lồng của một namespace khác. Việc trang trí (decoration) một hoặc nhiều bean definition được dùng (ví dụ) với [các scope mà Spring hỗ trợ](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html). Ta bắt đầu bằng một ví dụ đơn giản, không dùng decoration, sau đó ta trình bày decoration trong một ví dụ nâng cao hơn.

Dù bạn có thể tự viết `NamespaceHandler` cho toàn bộ namespace (và do đó cung cấp code parse từng phần tử trong namespace), thường thì mỗi phần tử XML cấp cao nhất trong file cấu hình XML của Spring tạo ra một bean definition duy nhất (như trường hợp của ta, một phần tử `<myns:dateformat/>` tạo ra một bean definition `SimpleDateFormat`). Spring có một số class tiện lợi hỗ trợ kịch bản này. Trong ví dụ sau, ta dùng class `NamespaceHandlerSupport`:

**Java**

```java
package org.springframework.samples.xml;

import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

public class MyNamespaceHandler extends NamespaceHandlerSupport {

	public void init() {
		registerBeanDefinitionParser("dateformat", new SimpleDateFormatBeanDefinitionParser());
	}
}
```

**Kotlin**

```kotlin
package org.springframework.samples.xml

import org.springframework.beans.factory.xml.NamespaceHandlerSupport

class MyNamespaceHandler : NamespaceHandlerSupport {

	override fun init() {
		registerBeanDefinitionParser("dateformat", SimpleDateFormatBeanDefinitionParser())
	}
}
```

Bạn có thể nhận thấy rằng thực ra không có nhiều logic parse trong class này. Thật vậy, class `NamespaceHandlerSupport` có sẵn khái niệm ủy quyền (delegation). Nó hỗ trợ đăng ký số lượng bất kỳ instance `BeanDefinitionParser`, và ủy quyền cho chúng khi cần parse một phần tử trong namespace của nó. Sự tách biệt trách nhiệm rõ ràng này cho phép một `NamespaceHandler` điều phối việc parse mọi phần tử tùy chỉnh trong namespace của nó, trong khi ủy quyền cho các `BeanDefinitionParsers` làm phần việc nặng nhọc của việc parse XML. Điều này có nghĩa là mỗi `BeanDefinitionParser` chỉ chứa logic để parse một phần tử tùy chỉnh duy nhất, như ta thấy ở bước tiếp theo.

<a id="xsd-custom-parser"></a>
## Dùng `BeanDefinitionParser` (Using `BeanDefinitionParser`)

Một `BeanDefinitionParser` được dùng nếu `NamespaceHandler` gặp một phần tử XML thuộc loại đã được ánh xạ tới bean definition parser cụ thể (trong trường hợp này là `dateformat`). Nói cách khác, `BeanDefinitionParser` chịu trách nhiệm parse một phần tử XML cấp cao nhất riêng biệt được định nghĩa trong schema. Trong parser, ta có quyền truy cập phần tử XML (và do đó cả các phần tử con của nó) để có thể parse nội dung XML tùy chỉnh, như bạn thấy trong ví dụ sau:

**Java**

```java
package org.springframework.samples.xml;

import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.AbstractSingleBeanDefinitionParser;
import org.springframework.util.StringUtils;
import org.w3c.dom.Element;

import java.text.SimpleDateFormat;

public class SimpleDateFormatBeanDefinitionParser extends AbstractSingleBeanDefinitionParser { (1)

	protected Class getBeanClass(Element element) {
		return SimpleDateFormat.class; (2)
	}

	protected void doParse(Element element, BeanDefinitionBuilder bean) {
		// this will never be null since the schema explicitly requires that a value be supplied
		String pattern = element.getAttribute("pattern");
		bean.addConstructorArgValue(pattern);

		// this however is an optional property
		String lenient = element.getAttribute("lenient");
		if (StringUtils.hasText(lenient)) {
			bean.addPropertyValue("lenient", Boolean.valueOf(lenient));
		}
	}

}
```

1. Ta dùng `AbstractSingleBeanDefinitionParser` do Spring cung cấp để xử lý nhiều phần việc cơ bản của việc tạo một `BeanDefinition` duy nhất.
2. Ta cung cấp cho superclass `AbstractSingleBeanDefinitionParser` kiểu mà `BeanDefinition` duy nhất của ta đại diện.

**Kotlin**

```kotlin
package org.springframework.samples.xml

import org.springframework.beans.factory.support.BeanDefinitionBuilder
import org.springframework.beans.factory.xml.AbstractSingleBeanDefinitionParser
import org.springframework.util.StringUtils
import org.w3c.dom.Element

import java.text.SimpleDateFormat

class SimpleDateFormatBeanDefinitionParser : AbstractSingleBeanDefinitionParser() { (1)

	override fun getBeanClass(element: Element): Class<*>? { (2)
		return SimpleDateFormat::class.java
	}

	override fun doParse(element: Element, bean: BeanDefinitionBuilder) {
		// this will never be null since the schema explicitly requires that a value be supplied
		val pattern = element.getAttribute("pattern")
		bean.addConstructorArgValue(pattern)

		// this however is an optional property
		val lenient = element.getAttribute("lenient")
		if (StringUtils.hasText(lenient)) {
			bean.addPropertyValue("lenient", java.lang.Boolean.valueOf(lenient))
		}
	}
}
```

1. Ta dùng `AbstractSingleBeanDefinitionParser` do Spring cung cấp để xử lý nhiều phần việc cơ bản của việc tạo một `BeanDefinition` duy nhất.
2. Ta cung cấp cho superclass `AbstractSingleBeanDefinitionParser` kiểu mà `BeanDefinition` duy nhất của ta đại diện.

Trong trường hợp đơn giản này, đó là tất cả những gì ta cần làm. Việc tạo `BeanDefinition` duy nhất của ta được superclass `AbstractSingleBeanDefinitionParser` xử lý, cũng như việc trích xuất và đặt định danh duy nhất của bean definition.

<a id="xsd-custom-registration"></a>
## Đăng ký Handler và Schema (Registering the Handler and the Schema)

Phần viết code đã xong. Việc còn lại là làm cho hạ tầng parse XML của Spring nhận biết phần tử tùy chỉnh của ta. Ta làm điều này bằng cách đăng ký `namespaceHandler` tùy chỉnh và file XSD tùy chỉnh trong hai file properties chuyên dụng. Cả hai file properties này được đặt trong thư mục `META-INF` của ứng dụng và có thể, ví dụ, được phân phối cùng các class nhị phân trong một file JAR. Hạ tầng parse XML của Spring tự động nhận phần mở rộng mới của bạn bằng cách đọc các file properties đặc biệt này, định dạng của chúng được trình bày chi tiết trong hai mục tiếp theo.

<a id="xsd-custom-registration-spring-handlers"></a>
### Viết `META-INF/spring.handlers` (Writing `META-INF/spring.handlers`)

File properties tên `spring.handlers` chứa ánh xạ từ các URI XML Schema tới các class namespace handler. Với ví dụ của ta, ta cần viết như sau:

```properties
http\://www.mycompany.example/schema/myns=org.springframework.samples.xml.MyNamespaceHandler
```

(Ký tự `:` là một dấu phân cách hợp lệ trong định dạng Java properties, nên ký tự `:` trong URI cần được escape bằng dấu gạch chéo ngược.)

Phần đầu (key) của cặp key-value là URI gắn với phần mở rộng namespace tùy chỉnh của bạn và cần khớp chính xác với giá trị thuộc tính `targetNamespace`, như được chỉ định trong XSD schema tùy chỉnh của bạn.

<a id="xsd-custom-registration-spring-schemas"></a>
### Viết 'META-INF/spring.schemas' (Writing 'META-INF/spring.schemas')

File properties tên `spring.schemas` chứa ánh xạ từ các vị trí XML Schema (được tham chiếu, cùng với khai báo schema, trong các file XML dùng schema đó như một phần của thuộc tính `xsi:schemaLocation`) tới các resource trên classpath. File này cần thiết để Spring không buộc phải dùng một `EntityResolver` mặc định đòi hỏi truy cập Internet để lấy file schema. Nếu bạn chỉ định ánh xạ trong file properties này, Spring sẽ tìm schema (trong trường hợp này, `myns.xsd` trong package `org.springframework.samples.xml`) trên classpath. Snippet sau cho thấy dòng ta cần thêm cho schema tùy chỉnh:

```properties
http\://www.mycompany.example/schema/myns/myns.xsd=org/springframework/samples/xml/myns.xsd
```

(Hãy nhớ rằng ký tự `:` phải được escape.)

Bạn được khuyến khích triển khai (các) file XSD ngay cạnh các class `NamespaceHandler` và `BeanDefinitionParser` trên classpath.

<a id="xsd-custom-using"></a>
## Dùng phần mở rộng tùy chỉnh trong cấu hình XML Spring (Using a Custom Extension in Your Spring XML Configuration)

Dùng một phần mở rộng tùy chỉnh do chính bạn hiện thực không khác gì dùng một trong các phần mở rộng "tùy chỉnh" mà Spring cung cấp. Ví dụ sau dùng phần tử `<dateformat/>` tùy chỉnh đã phát triển ở các bước trước trong một file cấu hình XML của Spring:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:myns="http://www.mycompany.example/schema/myns"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.mycompany.example/schema/myns http://www.mycompany.com/schema/myns/myns.xsd">

	<!-- as a top-level bean -->
	<myns:dateformat id="defaultDateFormat" pattern="yyyy-MM-dd HH:mm" lenient="true"/> (1)

	<bean id="jobDetailTemplate" abstract="true">
		<property name="dateFormat">
			<!-- as an inner bean -->
			<myns:dateformat pattern="HH:mm MM-dd-yyyy"/>
		</property>
	</bean>

</beans>
```

1. Bean tùy chỉnh của ta.

<a id="xsd-custom-meat"></a>
## Các ví dụ chi tiết hơn (More Detailed Examples)

Mục này trình bày một số ví dụ chi tiết hơn về các phần mở rộng XML tùy chỉnh.

<a id="xsd-custom-custom-nested"></a>
### Lồng phần tử tùy chỉnh trong phần tử tùy chỉnh (Nesting Custom Elements within Custom Elements)

Ví dụ trình bày trong mục này cho thấy cách viết các thành phần cần thiết để đáp ứng mục tiêu cấu hình sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:foo="http://www.foo.example/schema/component"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.foo.example/schema/component http://www.foo.example/schema/component/component.xsd">

	<foo:component id="bionic-family" name="Bionic-1">
		<foo:component name="Mother-1">
			<foo:component name="Karate-1"/>
			<foo:component name="Sport-1"/>
		</foo:component>
		<foo:component name="Rock-1"/>
	</foo:component>

</beans>
```

Cấu hình trên lồng các phần mở rộng tùy chỉnh vào nhau. Class thực sự được cấu hình bởi phần tử `<foo:component/>` là class `Component` (được trình bày trong ví dụ tiếp theo). Hãy chú ý cách class `Component` không phơi bày setter method cho property `components`. Điều này khiến việc cấu hình một bean definition cho class `Component` bằng setter injection trở nên khó (hay đúng hơn là không thể). Listing sau cho thấy class `Component`:

**Java**

```java
package com.foo;

import java.util.ArrayList;
import java.util.List;

public class Component {

	private String name;
	private List<Component> components = new ArrayList<Component> ();

	// there is no setter method for the 'components'
	public void addComponent(Component component) {
		this.components.add(component);
	}

	public List<Component> getComponents() {
		return components;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
```

**Kotlin**

```kotlin
package com.foo

import java.util.ArrayList

class Component {

	var name: String? = null
	private val components = ArrayList<Component>()

	// there is no setter method for the 'components'
	fun addComponent(component: Component) {
		this.components.add(component)
	}

	fun getComponents(): List<Component> {
		return components
	}
}
```

Giải pháp điển hình cho vấn đề này là tạo một `FactoryBean` tùy chỉnh phơi bày một setter property cho property `components`. Listing sau cho thấy một `FactoryBean` tùy chỉnh như vậy:

**Java**

```java
package com.foo;

import org.springframework.beans.factory.FactoryBean;

import java.util.List;

public class ComponentFactoryBean implements FactoryBean<Component> {

	private Component parent;
	private List<Component> children;

	public void setParent(Component parent) {
		this.parent = parent;
	}

	public void setChildren(List<Component> children) {
		this.children = children;
	}

	public Component getObject() throws Exception {
		if (this.children != null && this.children.size() > 0) {
			for (Component child : children) {
				this.parent.addComponent(child);
			}
		}
		return this.parent;
	}

	public Class<Component> getObjectType() {
		return Component.class;
	}

	public boolean isSingleton() {
		return true;
	}
}
```

**Kotlin**

```kotlin
package com.foo

import org.springframework.beans.factory.FactoryBean
import org.springframework.stereotype.Component

class ComponentFactoryBean : FactoryBean<Component> {

	private var parent: Component? = null
	private var children: List<Component>? = null

	fun setParent(parent: Component) {
		this.parent = parent
	}

	fun setChildren(children: List<Component>) {
		this.children = children
	}

	override fun getObject(): Component? {
		if (this.children != null && this.children!!.isNotEmpty()) {
			for (child in children!!) {
				this.parent!!.addComponent(child)
			}
		}
		return this.parent
	}

	override fun getObjectType(): Class<Component>? {
		return Component::class.java
	}

	override fun isSingleton(): Boolean {
		return true
	}
}
```

Cách này hoạt động tốt, nhưng nó phơi bày nhiều cơ chế nội bộ của Spring cho người dùng cuối. Điều ta sẽ làm là viết một phần mở rộng tùy chỉnh che giấu toàn bộ cơ chế nội bộ này. Nếu bám theo [các bước đã mô tả trước đó](#xsd-custom-introduction), ta bắt đầu bằng việc tạo XSD schema để định nghĩa cấu trúc của thẻ tùy chỉnh, như listing sau:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="no"?>

<xsd:schema xmlns="http://www.foo.example/schema/component"
		xmlns:xsd="http://www.w3.org/2001/XMLSchema"
		targetNamespace="http://www.foo.example/schema/component"
		elementFormDefault="qualified"
		attributeFormDefault="unqualified">

	<xsd:element name="component">
		<xsd:complexType>
			<xsd:choice minOccurs="0" maxOccurs="unbounded">
				<xsd:element ref="component"/>
			</xsd:choice>
			<xsd:attribute name="id" type="xsd:ID"/>
			<xsd:attribute name="name" use="required" type="xsd:string"/>
		</xsd:complexType>
	</xsd:element>

</xsd:schema>
```

Tiếp tục theo [quy trình đã mô tả trước đó](#xsd-custom-introduction), sau đó ta tạo một `NamespaceHandler` tùy chỉnh:

**Java**

```java
package com.foo;

import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

public class ComponentNamespaceHandler extends NamespaceHandlerSupport {

	public void init() {
		registerBeanDefinitionParser("component", new ComponentBeanDefinitionParser());
	}
}
```

**Kotlin**

```kotlin
package com.foo

import org.springframework.beans.factory.xml.NamespaceHandlerSupport

class ComponentNamespaceHandler : NamespaceHandlerSupport() {

	override fun init() {
		registerBeanDefinitionParser("component", ComponentBeanDefinitionParser())
	}
}
```

Tiếp theo là `BeanDefinitionParser` tùy chỉnh. Hãy nhớ rằng ta đang tạo một `BeanDefinition` mô tả một `ComponentFactoryBean`. Listing sau cho thấy implementation `BeanDefinitionParser` tùy chỉnh của ta:

**Java**

```java
package com.foo;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.ManagedList;
import org.springframework.beans.factory.xml.AbstractBeanDefinitionParser;
import org.springframework.beans.factory.xml.ParserContext;
import org.springframework.util.xml.DomUtils;
import org.w3c.dom.Element;

import java.util.List;

public class ComponentBeanDefinitionParser extends AbstractBeanDefinitionParser {

	protected AbstractBeanDefinition parseInternal(Element element, ParserContext parserContext) {
		return parseComponentElement(element);
	}

	private static AbstractBeanDefinition parseComponentElement(Element element) {
		BeanDefinitionBuilder factory = BeanDefinitionBuilder.rootBeanDefinition(ComponentFactoryBean.class);
		factory.addPropertyValue("parent", parseComponent(element));

		List<Element> childElements = DomUtils.getChildElementsByTagName(element, "component");
		if (childElements != null && childElements.size() > 0) {
			parseChildComponents(childElements, factory);
		}

		return factory.getBeanDefinition();
	}

	private static BeanDefinition parseComponent(Element element) {
		BeanDefinitionBuilder component = BeanDefinitionBuilder.rootBeanDefinition(Component.class);
		component.addPropertyValue("name", element.getAttribute("name"));
		return component.getBeanDefinition();
	}

	private static void parseChildComponents(List<Element> childElements, BeanDefinitionBuilder factory) {
		ManagedList<BeanDefinition> children = new ManagedList<>(childElements.size());
		for (Element element : childElements) {
			children.add(parseComponentElement(element));
		}
		factory.addPropertyValue("children", children);
	}
}
```

**Kotlin**

```kotlin
package com.foo

import org.springframework.beans.factory.config.BeanDefinition
import org.springframework.beans.factory.support.AbstractBeanDefinition
import org.springframework.beans.factory.support.BeanDefinitionBuilder
import org.springframework.beans.factory.support.ManagedList
import org.springframework.beans.factory.xml.AbstractBeanDefinitionParser
import org.springframework.beans.factory.xml.ParserContext
import org.springframework.util.xml.DomUtils
import org.w3c.dom.Element

import java.util.List

class ComponentBeanDefinitionParser : AbstractBeanDefinitionParser() {

	override fun parseInternal(element: Element, parserContext: ParserContext): AbstractBeanDefinition? {
		return parseComponentElement(element)
	}

	private fun parseComponentElement(element: Element): AbstractBeanDefinition {
		val factory = BeanDefinitionBuilder.rootBeanDefinition(ComponentFactoryBean::class.java)
		factory.addPropertyValue("parent", parseComponent(element))

		val childElements = DomUtils.getChildElementsByTagName(element, "component")
		if (childElements != null && childElements.size > 0) {
			parseChildComponents(childElements, factory)
		}

		return factory.getBeanDefinition()
	}

	private fun parseComponent(element: Element): BeanDefinition {
		val component = BeanDefinitionBuilder.rootBeanDefinition(Component::class.java)
		component.addPropertyValue("name", element.getAttribute("name"))
		return component.beanDefinition
	}

	private fun parseChildComponents(childElements: List<Element>, factory: BeanDefinitionBuilder) {
		val children = ManagedList<BeanDefinition>(childElements.size)
		for (element in childElements) {
			children.add(parseComponentElement(element))
		}
		factory.addPropertyValue("children", children)
	}
}
```

Cuối cùng, các thành phần khác nhau cần được đăng ký với hạ tầng XML của Spring bằng cách sửa các file `META-INF/spring.handlers` và `META-INF/spring.schemas`, như sau:

```properties
# in 'META-INF/spring.handlers'
http\://www.foo.example/schema/component=com.foo.ComponentNamespaceHandler
```

```properties
# in 'META-INF/spring.schemas'
http\://www.foo.example/schema/component/component.xsd=com/foo/component.xsd
```

<a id="xsd-custom-custom-just-attributes"></a>
### Thuộc tính tùy chỉnh trên các phần tử "thông thường" (Custom Attributes on "Normal" Elements)

Viết parser tùy chỉnh và các thành phần liên quan không khó. Tuy nhiên, đôi khi đó không phải là việc đúng đắn. Xét một kịch bản mà bạn cần thêm metadata vào các bean definition đã có. Trong trường hợp này, chắc chắn bạn không muốn phải viết toàn bộ một phần mở rộng tùy chỉnh. Thay vào đó, bạn chỉ muốn thêm một thuộc tính bổ sung vào phần tử bean definition hiện có.

Lấy một ví dụ khác, giả sử bạn định nghĩa một bean definition cho một service object (mà bản thân nó không biết) truy cập một [JCache](https://www.jcp.org/en/jsr/detail?id=107) dạng cluster, và bạn muốn đảm bảo instance JCache được đặt tên được khởi động sớm (eagerly) trong cluster bao quanh. Listing sau cho thấy một định nghĩa như vậy:

```xml
<bean id="checkingAccountService" class="com.foo.DefaultCheckingAccountService"
		jcache:cache-name="checking.account">
	<!-- other dependencies here... -->
</bean>
```

Sau đó ta có thể tạo một `BeanDefinition` khác khi thuộc tính `'jcache:cache-name'` được parse. `BeanDefinition` này sau đó khởi tạo JCache được đặt tên cho ta. Ta cũng có thể sửa `BeanDefinition` hiện có của `'checkingAccountService'` để nó phụ thuộc vào `BeanDefinition` khởi tạo JCache mới này. Listing sau cho thấy `JCacheInitializer` của ta:

**Java**

```java
package com.foo;

public class JCacheInitializer {

	private final String name;

	public JCacheInitializer(String name) {
		this.name = name;
	}

	public void initialize() {
		// lots of JCache API calls to initialize the named cache...
	}
}
```

**Kotlin**

```kotlin
package com.foo

class JCacheInitializer(private val name: String) {

	fun initialize() {
		// lots of JCache API calls to initialize the named cache...
	}
}
```

Giờ ta có thể chuyển sang phần mở rộng tùy chỉnh. Đầu tiên, ta cần viết XSD schema mô tả thuộc tính tùy chỉnh, như sau:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="no"?>

<xsd:schema xmlns="http://www.foo.example/schema/jcache"
		xmlns:xsd="http://www.w3.org/2001/XMLSchema"
		targetNamespace="http://www.foo.example/schema/jcache"
		elementFormDefault="qualified">

	<xsd:attribute name="cache-name" type="xsd:string"/>

</xsd:schema>
```

Tiếp theo, ta cần tạo `NamespaceHandler` liên quan, như sau:

**Java**

```java
package com.foo;

import org.springframework.beans.factory.xml.NamespaceHandlerSupport;

public class JCacheNamespaceHandler extends NamespaceHandlerSupport {

	public void init() {
		super.registerBeanDefinitionDecoratorForAttribute("cache-name",
			new JCacheInitializingBeanDefinitionDecorator());
	}

}
```

**Kotlin**

```kotlin
package com.foo

import org.springframework.beans.factory.xml.NamespaceHandlerSupport

class JCacheNamespaceHandler : NamespaceHandlerSupport() {

	override fun init() {
		super.registerBeanDefinitionDecoratorForAttribute("cache-name",
				JCacheInitializingBeanDefinitionDecorator())
	}

}
```

Tiếp theo, ta cần tạo parser. Lưu ý rằng, trong trường hợp này, vì ta sẽ parse một thuộc tính XML, ta viết một `BeanDefinitionDecorator` thay vì một `BeanDefinitionParser`. Listing sau cho thấy implementation `BeanDefinitionDecorator` của ta:

**Java**

```java
package com.foo;

import org.springframework.beans.factory.config.BeanDefinitionHolder;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.xml.BeanDefinitionDecorator;
import org.springframework.beans.factory.xml.ParserContext;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JCacheInitializingBeanDefinitionDecorator implements BeanDefinitionDecorator {

	private static final String[] EMPTY_STRING_ARRAY = new String[0];

	public BeanDefinitionHolder decorate(Node source, BeanDefinitionHolder holder,
			ParserContext ctx) {
		String initializerBeanName = registerJCacheInitializer(source, ctx);
		createDependencyOnJCacheInitializer(holder, initializerBeanName);
		return holder;
	}

	private void createDependencyOnJCacheInitializer(BeanDefinitionHolder holder,
			String initializerBeanName) {
		AbstractBeanDefinition definition = ((AbstractBeanDefinition) holder.getBeanDefinition());
		String[] dependsOn = definition.getDependsOn();
		if (dependsOn == null) {
			dependsOn = new String[]{initializerBeanName};
		} else {
			List dependencies = new ArrayList(Arrays.asList(dependsOn));
			dependencies.add(initializerBeanName);
			dependsOn = (String[]) dependencies.toArray(EMPTY_STRING_ARRAY);
		}
		definition.setDependsOn(dependsOn);
	}

	private String registerJCacheInitializer(Node source, ParserContext ctx) {
		String cacheName = ((Attr) source).getValue();
		String beanName = cacheName + "-initializer";
		if (!ctx.getRegistry().containsBeanDefinition(beanName)) {
			BeanDefinitionBuilder initializer = BeanDefinitionBuilder.rootBeanDefinition(JCacheInitializer.class);
			initializer.addConstructorArg(cacheName);
			ctx.getRegistry().registerBeanDefinition(beanName, initializer.getBeanDefinition());
		}
		return beanName;
	}
}
```

**Kotlin**

```kotlin
package com.foo

import org.springframework.beans.factory.config.BeanDefinitionHolder
import org.springframework.beans.factory.support.AbstractBeanDefinition
import org.springframework.beans.factory.support.BeanDefinitionBuilder
import org.springframework.beans.factory.xml.BeanDefinitionDecorator
import org.springframework.beans.factory.xml.ParserContext
import org.w3c.dom.Attr
import org.w3c.dom.Node

import java.util.ArrayList

class JCacheInitializingBeanDefinitionDecorator : BeanDefinitionDecorator {

	override fun decorate(source: Node, holder: BeanDefinitionHolder,
						ctx: ParserContext): BeanDefinitionHolder {
		val initializerBeanName = registerJCacheInitializer(source, ctx)
		createDependencyOnJCacheInitializer(holder, initializerBeanName)
		return holder
	}

	private fun createDependencyOnJCacheInitializer(holder: BeanDefinitionHolder,
													initializerBeanName: String) {
		val definition = holder.beanDefinition as AbstractBeanDefinition
		var dependsOn = definition.dependsOn
		dependsOn = if (dependsOn == null) {
			arrayOf(initializerBeanName)
		} else {
			val dependencies = ArrayList(listOf(*dependsOn))
			dependencies.add(initializerBeanName)
			dependencies.toTypedArray()
		}
		definition.setDependsOn(*dependsOn)
	}

	private fun registerJCacheInitializer(source: Node, ctx: ParserContext): String {
		val cacheName = (source as Attr).value
		val beanName = "$cacheName-initializer"
		if (!ctx.registry.containsBeanDefinition(beanName)) {
			val initializer = BeanDefinitionBuilder.rootBeanDefinition(JCacheInitializer::class.java)
			initializer.addConstructorArg(cacheName)
			ctx.registry.registerBeanDefinition(beanName, initializer.getBeanDefinition())
		}
		return beanName
	}
}
```

Cuối cùng, ta cần đăng ký các thành phần khác nhau với hạ tầng XML của Spring bằng cách sửa các file `META-INF/spring.handlers` và `META-INF/spring.schemas`, như sau:

```properties
# in 'META-INF/spring.handlers'
http\://www.foo.example/schema/jcache=com.foo.JCacheNamespaceHandler
```

```properties
# in 'META-INF/spring.schemas'
http\://www.foo.example/schema/jcache/jcache.xsd=com/foo/jcache.xsd
```
