# Dependency và cấu hình chi tiết

> Nguồn: [Dependencies and Configuration in Detail](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html) (Spring Framework 7.1.0)

Như đã đề cập ở [phần trước](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html), bạn có thể định nghĩa các property của bean và tham số constructor dưới dạng tham chiếu tới các bean được quản lý khác (collaborator) hoặc dưới dạng giá trị được định nghĩa trực tiếp (inline). Configuration metadata dạng XML của Spring hỗ trợ các loại phần tử con bên trong phần tử `<property/>` và `<constructor-arg/>` cho mục đích này.

<a id="beans-value-element"></a>
## Giá trị trực tiếp (Primitive, String, v.v.)

Thuộc tính `value` của phần tử `<property/>` chỉ định một property hoặc tham số constructor dưới dạng một chuỗi mà con người đọc được. [Conversion service](https://docs.spring.io/spring-framework/reference/core/validation/convert.html#core-convert-ConversionService-API) của Spring được dùng để chuyển đổi các giá trị này từ `String` sang kiểu thực sự của property hoặc tham số. Ví dụ sau cho thấy nhiều giá trị khác nhau được gán:

```xml
<bean id="myDataSource" class="org.apache.commons.dbcp.BasicDataSource" destroy-method="close">
	<!-- results in a setDriverClassName(String) call -->
	<property name="driverClassName" value="com.mysql.jdbc.Driver"/>
	<property name="url" value="jdbc:mysql://localhost:3306/mydb"/>
	<property name="username" value="root"/>
	<property name="password" value="misterkaoli"/>
</bean>
```

Ví dụ sau dùng [p-namespace](#beans-p-namespace) để cấu hình XML còn ngắn gọn hơn:

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:p="http://www.springframework.org/schema/p"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
	https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean id="myDataSource" class="org.apache.commons.dbcp.BasicDataSource"
		destroy-method="close"
		p:driverClassName="com.mysql.jdbc.Driver"
		p:url="jdbc:mysql://localhost:3306/mydb"
		p:username="root"
		p:password="misterkaoli"/>

</beans>
```

Đoạn XML trên ngắn gọn hơn. Tuy nhiên, lỗi chính tả sẽ chỉ được phát hiện lúc runtime thay vì lúc thiết kế, trừ khi bạn dùng một IDE (như [IntelliJ IDEA](https://www.jetbrains.com/idea/) hoặc [Spring Tools](https://spring.io/tools)) hỗ trợ tự động gợi ý property khi bạn tạo bean definition. Rất khuyến khích dùng sự trợ giúp như vậy từ IDE.

Bạn cũng có thể cấu hình một instance `java.util.Properties` như sau:

```xml
<bean id="mappings"
	class="org.springframework.context.support.PropertySourcesPlaceholderConfigurer">

	<!-- typed as a java.util.Properties -->
	<property name="properties">
		<value>
			jdbc.driver.className=com.mysql.jdbc.Driver
			jdbc.url=jdbc:mysql://localhost:3306/mydb
		</value>
	</property>
</bean>
```

Spring container chuyển đổi đoạn text bên trong phần tử `<value/>` thành một instance `java.util.Properties` bằng cơ chế `PropertyEditor` của JavaBeans. Đây là một lối tắt tiện lợi, và là một trong số ít chỗ mà đội ngũ Spring ưu tiên dùng phần tử lồng `<value/>` hơn là kiểu thuộc tính `value`.

<a id="beans-idref-element"></a>
### Phần tử `idref`

Phần tử `idref` đơn giản là một cách chống lỗi để truyền `id` (một giá trị chuỗi — không phải tham chiếu) của một bean khác trong container vào một phần tử `<constructor-arg/>` hoặc `<property/>`. Ví dụ sau cho thấy cách dùng:

```xml
<bean id="collaborator" class="..." />

<bean id="client" class="...">
	<property name="targetName">
		<idref bean="collaborator" />
	</property>
</bean>
```

Đoạn bean definition trên hoàn toàn tương đương (lúc runtime) với đoạn sau:

```xml
<bean id="collaborator" class="..." />

<bean id="client" class="...">
	<property name="targetName" value="collaborator" />
</bean>
```

Dạng thứ nhất tốt hơn dạng thứ hai, vì dùng thẻ `idref` cho phép container kiểm tra lúc deploy rằng bean được tham chiếu theo tên thực sự tồn tại. Ở biến thể thứ hai, không có kiểm tra nào được thực hiện trên giá trị truyền vào property `targetName` của bean `client`. Vì vậy, lỗi chính tả chỉ được phát hiện (thường với hậu quả nghiêm trọng) khi bean `client` thực sự được khởi tạo. Nếu bean `client` là một bean [prototype](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html), lỗi chính tả này và exception kéo theo có thể chỉ được phát hiện rất lâu sau khi container đã được deploy.

> **Ghi chú (Note)**
>
> Một chỗ phổ biến (ít nhất là ở các phiên bản trước Spring 2.0) mà phần tử `<idref/>` mang lại giá trị là trong cấu hình [AOP interceptor](https://docs.spring.io/spring-framework/reference/core/aop-api/pfb.html#aop-pfb-1) ở một bean definition `ProxyFactoryBean`. Dùng phần tử `<idref/>` khi chỉ định tên interceptor giúp bạn tránh viết sai ID của interceptor.

<a id="beans-ref-element"></a>
## Tham chiếu tới các Bean khác (Collaborator)

Phần tử `ref` là phần tử cuối cùng bên trong một phần tử định nghĩa `<constructor-arg/>` hoặc `<property/>`. Ở đây, bạn gán giá trị của property được chỉ định của một bean là một tham chiếu tới bean khác (một collaborator) do container quản lý. Bean được tham chiếu là một dependency của bean có property cần gán, và nó được khởi tạo theo nhu cầu trước khi property được gán. (Nếu collaborator là một singleton bean, có thể nó đã được container khởi tạo sẵn.) Mọi tham chiếu rốt cuộc đều là tham chiếu tới một object khác. Phạm vi (scoping) và việc kiểm tra phụ thuộc vào việc bạn chỉ định ID hoặc tên của object kia thông qua thuộc tính `bean` hay `parent`.

Chỉ định bean đích thông qua thuộc tính `bean` của thẻ `<ref/>` là dạng tổng quát nhất và cho phép tạo tham chiếu tới bất kỳ bean nào trong cùng container hoặc container cha, bất kể nó có nằm trong cùng file XML hay không. Giá trị của thuộc tính `bean` có thể giống thuộc tính `id` của bean đích hoặc giống một trong các giá trị trong thuộc tính `name` của bean đích. Ví dụ sau cho thấy cách dùng phần tử `ref`:

```xml
<ref bean="someBean"/>
```

Chỉ định bean đích thông qua thuộc tính `parent` tạo ra một tham chiếu tới một bean nằm trong container cha của container hiện tại. Giá trị của thuộc tính `parent` có thể giống thuộc tính `id` của bean đích hoặc một trong các giá trị trong thuộc tính `name` của bean đích. Bean đích phải nằm trong một container cha của container hiện tại. Bạn nên dùng biến thể tham chiếu bean này chủ yếu khi bạn có một hệ thống phân cấp container và muốn bọc một bean có sẵn trong container cha bằng một proxy có cùng tên với bean cha. Cặp code sau cho thấy cách dùng thuộc tính `parent`:

```xml
<!-- in the parent context -->
<bean id="accountService" class="com.something.SimpleAccountService">
	<!-- insert dependencies as required here -->
</bean>
```

```xml
<!-- in the child (descendant) context, bean name is the same as the parent bean -->
<bean id="accountService"
	class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="target">
		<ref parent="accountService"/> <!-- notice how we refer to the parent bean -->
	</property>
	<!-- insert other configuration and dependencies as required here -->
</bean>
```

> **Ghi chú (Note)**
>
> Thuộc tính `local` trên phần tử `ref` không còn được hỗ trợ trong XSD beans 4.0, vì nó không còn mang lại giá trị gì hơn so với một tham chiếu `bean` thông thường. Hãy đổi các tham chiếu `ref local` hiện có thành `ref bean` khi nâng cấp lên schema 4.0.

<a id="beans-inner-beans"></a>
## Inner Bean (Bean lồng bên trong)

Một phần tử `<bean/>` bên trong phần tử `<property/>` hoặc `<constructor-arg/>` định nghĩa một inner bean, như ví dụ sau:

```xml
<bean id="outer" class="...">
	<!-- instead of using a reference to a target bean, simply define the target bean inline -->
	<property name="target">
		<bean class="com.example.Person"> <!-- this is the inner bean -->
			<property name="name" value="Fiona Apple"/>
			<property name="age" value="25"/>
		</bean>
	</property>
</bean>
```

Định nghĩa inner bean không cần ID hay tên. Nếu có chỉ định, container cũng không dùng giá trị đó làm định danh. Container cũng bỏ qua cờ `scope` khi tạo, vì inner bean luôn là vô danh (anonymous) và luôn được tạo cùng với bean bên ngoài. Không thể truy cập inner bean một cách độc lập hoặc tiêm chúng vào các bean cộng tác khác ngoài bean bao quanh nó.

Trong trường hợp ngoại lệ (corner case), có thể nhận destruction callback từ một custom scope — ví dụ, với một inner bean có scope request nằm bên trong một singleton bean. Việc tạo instance inner bean gắn liền với bean chứa nó, nhưng destruction callback cho phép nó tham gia vào vòng đời của request scope. Đây không phải tình huống phổ biến. Inner bean thường đơn giản là dùng chung scope với bean chứa nó.

<a id="beans-collection-elements"></a>
## Collection

Các phần tử `<list/>`, `<set/>`, `<map/>` và `<props/>` lần lượt gán property và tham số thuộc các kiểu `Collection` của Java là `List`, `Set`, `Map` và `Properties`. Ví dụ sau cho thấy cách dùng chúng:

```xml
<bean id="moreComplexObject" class="example.ComplexObject">
	<!-- results in a setAdminEmails(java.util.Properties) call -->
	<property name="adminEmails">
		<props>
			<prop key="administrator">administrator@example.org</prop>
			<prop key="support">support@example.org</prop>
			<prop key="development">development@example.org</prop>
		</props>
	</property>
	<!-- results in a setSomeList(java.util.List) call -->
	<property name="someList">
		<list>
			<value>a list element followed by a reference</value>
			<ref bean="myDataSource" />
		</list>
	</property>
	<!-- results in a setSomeMap(java.util.Map) call -->
	<property name="someMap">
		<map>
			<entry key="an entry" value="just some string"/>
			<entry key="a ref" value-ref="myDataSource"/>
		</map>
	</property>
	<!-- results in a setSomeSet(java.util.Set) call -->
	<property name="someSet">
		<set>
			<value>just some string</value>
			<ref bean="myDataSource" />
		</set>
	</property>
</bean>
```

Giá trị của key hoặc value trong map, hoặc giá trị trong set, cũng có thể là bất kỳ phần tử nào sau đây:

```
bean | ref | idref | list | set | map | props | value | null
```

<a id="beans-collection-elements-merging"></a>
### Gộp Collection (Collection Merging)

Spring container cũng hỗ trợ gộp (merge) collection. Lập trình viên có thể định nghĩa một phần tử `<list/>`, `<map/>`, `<set/>` hoặc `<props/>` ở bean cha, và cho các phần tử `<list/>`, `<map/>`, `<set/>` hoặc `<props/>` ở bean con kế thừa và ghi đè giá trị từ collection cha. Nghĩa là, giá trị của collection con là kết quả của việc gộp các phần tử của collection cha và con, trong đó các phần tử của collection con ghi đè các giá trị được chỉ định trong collection cha.

Phần này về việc gộp có đề cập tới cơ chế bean cha–con. Những bạn đọc chưa quen với bean definition cha và con có thể muốn đọc [phần liên quan](https://docs.spring.io/spring-framework/reference/core/beans/child-bean-definitions.html) trước khi tiếp tục.

Ví dụ sau minh họa việc gộp collection:

```xml
<beans>
	<bean id="parent" abstract="true" class="example.ComplexObject">
		<property name="adminEmails">
			<props>
				<prop key="administrator">administrator@example.com</prop>
				<prop key="support">support@example.com</prop>
			</props>
		</property>
	</bean>
	<bean id="child" parent="parent">
		<property name="adminEmails">
			<!-- the merge is specified on the child collection definition -->
			<props merge="true">
				<prop key="sales">sales@example.com</prop>
				<prop key="support">support@example.co.uk</prop>
			</props>
		</property>
	</bean>
</beans>
```

Hãy chú ý việc dùng thuộc tính `merge=true` trên phần tử `<props/>` của property `adminEmails` trong bean definition `child`. Khi bean `child` được container phân giải và khởi tạo, instance thu được có một collection `Properties` `adminEmails` chứa kết quả của việc gộp collection `adminEmails` của bean con với collection `adminEmails` của bean cha. Đoạn sau cho thấy kết quả:

```
administrator=administrator@example.com
sales=sales@example.com
support=support@example.co.uk
```

Tập giá trị của collection `Properties` con kế thừa tất cả phần tử property từ `<props/>` cha, và giá trị `support` của bean con ghi đè giá trị trong collection cha.

Hành vi gộp này áp dụng tương tự cho các kiểu collection `<list/>`, `<map/>` và `<set/>`. Trong trường hợp cụ thể của phần tử `<list/>`, ngữ nghĩa gắn với kiểu collection `List` (tức là khái niệm một collection giá trị có thứ tự — `ordered`) được giữ nguyên. Các giá trị của cha đứng trước tất cả giá trị của list con. Với các kiểu collection `Map`, `Set` và `Properties`, không tồn tại thứ tự. Do đó, không có ngữ nghĩa thứ tự nào áp dụng cho các kiểu collection nằm dưới các kiểu implementation `Map`, `Set` và `Properties` mà container dùng nội bộ.

<a id="beans-collection-merge-limitations"></a>
### Giới hạn của việc gộp Collection

Bạn không thể gộp các kiểu collection khác nhau (chẳng hạn một `Map` và một `List`). Nếu bạn cố làm vậy, một `Exception` phù hợp sẽ được ném ra. Thuộc tính `merge` phải được chỉ định trên định nghĩa con — cấp dưới, kế thừa. Chỉ định thuộc tính `merge` trên định nghĩa collection cha là thừa và không mang lại kết quả gộp mong muốn.

<a id="beans-collection-elements-strongly-typed"></a>
### Collection kiểu mạnh (Strongly-typed collection)

Nhờ Java hỗ trợ kiểu generic, bạn có thể dùng collection kiểu mạnh. Nghĩa là, có thể khai báo một kiểu `Collection` sao cho nó chỉ chứa được (ví dụ) các phần tử `String`. Nếu bạn dùng Spring để tiêm một `Collection` kiểu mạnh vào một bean, bạn có thể tận dụng khả năng chuyển đổi kiểu của Spring, để các phần tử của instance `Collection` kiểu mạnh được chuyển sang kiểu phù hợp trước khi được thêm vào `Collection`. Class Java và bean definition sau cho thấy cách làm:

**Java**

```java
public class SomeClass {

	private Map<String, Float> accounts;

	public void setAccounts(Map<String, Float> accounts) {
		this.accounts = accounts;
	}
}
```

**Kotlin**

```kotlin
class SomeClass {
	lateinit var accounts: Map<String, Float>
}
```

```xml
<beans>
	<bean id="something" class="x.y.SomeClass">
		<property name="accounts">
			<map>
				<entry key="one" value="9.99"/>
				<entry key="two" value="2.75"/>
				<entry key="six" value="3.99"/>
			</map>
		</property>
	</bean>
</beans>
```

Khi property `accounts` của bean `something` được chuẩn bị để tiêm, thông tin generic về kiểu phần tử của `Map<String, Float>` kiểu mạnh có thể lấy được qua reflection. Vì vậy, hạ tầng chuyển đổi kiểu của Spring nhận ra các phần tử giá trị là kiểu `Float`, và các giá trị chuỗi (`9.99`, `2.75` và `3.99`) được chuyển thành kiểu `Float` thực sự.

<a id="beans-null-element"></a>
## Giá trị Null và chuỗi rỗng

Spring coi các tham số rỗng của property và những thứ tương tự là `String` rỗng. Đoạn configuration metadata dạng XML sau gán property `email` thành giá trị `String` rỗng ("").

```xml
<bean class="ExampleBean">
	<property name="email" value=""/>
</bean>
```

Ví dụ trên tương đương với code Java sau:

**Java**

```java
exampleBean.setEmail("");
```

**Kotlin**

```kotlin
exampleBean.email = ""
```

Phần tử `<null/>` xử lý giá trị `null`. Đoạn sau cho thấy một ví dụ:

```xml
<bean class="ExampleBean">
	<property name="email">
		<null/>
	</property>
</bean>
```

Cấu hình trên tương đương với code Java sau:

**Java**

```java
exampleBean.setEmail(null);
```

**Kotlin**

```kotlin
exampleBean.email = null
```

<a id="beans-p-namespace"></a>
## Viết tắt XML với p-namespace

p-namespace cho phép bạn dùng các thuộc tính của phần tử `bean` (thay vì các phần tử `<property/>` lồng nhau) để mô tả giá trị property, bean cộng tác, hoặc cả hai.

Spring hỗ trợ các định dạng cấu hình mở rộng được [bằng namespace](https://docs.spring.io/spring-framework/reference/core/appendix/xsd-schemas.html), dựa trên định nghĩa XML Schema. Định dạng cấu hình `beans` được bàn trong chương này được định nghĩa trong một tài liệu XML Schema. Tuy nhiên, p-namespace không được định nghĩa trong file XSD nào và chỉ tồn tại trong lõi của Spring.

Ví dụ sau cho thấy hai đoạn XML (đoạn đầu dùng định dạng XML chuẩn và đoạn sau dùng p-namespace) cho ra cùng một kết quả:

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:p="http://www.springframework.org/schema/p"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean name="classic" class="com.example.ExampleBean">
		<property name="email" value="someone@somewhere.com"/>
	</bean>

	<bean name="p-namespace" class="com.example.ExampleBean"
		p:email="someone@somewhere.com"/>
</beans>
```

Ví dụ cho thấy một thuộc tính trong p-namespace tên là `email` trong bean definition. Điều này báo cho Spring biết cần đưa vào một khai báo property. Như đã nói, p-namespace không có định nghĩa schema, nên bạn có thể đặt tên thuộc tính trùng với tên property.

Ví dụ tiếp theo có thêm hai bean definition, cả hai đều có tham chiếu tới một bean khác:

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:p="http://www.springframework.org/schema/p"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean name="john-classic" class="com.example.Person">
		<property name="name" value="John Doe"/>
		<property name="spouse" ref="jane"/>
	</bean>

	<bean name="john-modern"
		class="com.example.Person"
		p:name="John Doe"
		p:spouse-ref="jane"/>

	<bean name="jane" class="com.example.Person">
		<property name="name" value="Jane Doe"/>
	</bean>
</beans>
```

Ví dụ này không chỉ có giá trị property dùng p-namespace mà còn dùng một định dạng đặc biệt để khai báo tham chiếu property. Trong khi bean definition đầu tiên dùng `<property name="spouse" ref="jane"/>` để tạo tham chiếu từ bean `john` tới bean `jane`, thì bean definition thứ hai dùng `p:spouse-ref="jane"` làm thuộc tính để làm đúng việc đó. Trong trường hợp này, `spouse` là tên property, còn phần `-ref` cho biết đây không phải giá trị trực tiếp mà là tham chiếu tới một bean khác.

> **Ghi chú (Note)**
>
> p-namespace không linh hoạt bằng định dạng XML chuẩn. Ví dụ, định dạng khai báo tham chiếu property xung đột với các property có tên kết thúc bằng `Ref`, trong khi định dạng XML chuẩn thì không. Chúng tôi khuyến nghị bạn chọn cách tiếp cận cẩn thận và trao đổi với các thành viên trong nhóm để tránh tạo ra các tài liệu XML dùng cả ba cách cùng lúc.

<a id="beans-c-namespace"></a>
## Viết tắt XML với c-namespace

Tương tự như [Viết tắt XML với p-namespace](#beans-p-namespace), c-namespace — được giới thiệu từ Spring 3.1 — cho phép dùng các thuộc tính inline để cấu hình tham số constructor thay cho các phần tử `constructor-arg` lồng nhau.

Ví dụ sau dùng namespace `c:` để làm đúng việc giống như trong [Dependency Injection dựa trên Constructor](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html#beans-constructor-injection):

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:c="http://www.springframework.org/schema/c"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean id="beanTwo" class="x.y.ThingTwo"/>
	<bean id="beanThree" class="x.y.ThingThree"/>

	<!-- traditional declaration with optional argument names -->
	<bean id="beanOne" class="x.y.ThingOne">
		<constructor-arg name="thingTwo" ref="beanTwo"/>
		<constructor-arg name="thingThree" ref="beanThree"/>
		<constructor-arg name="email" value="something@somewhere.com"/>
	</bean>

	<!-- c-namespace declaration with argument names -->
	<bean id="beanOne" class="x.y.ThingOne" c:thingTwo-ref="beanTwo"
		c:thingThree-ref="beanThree" c:email="something@somewhere.com"/>

</beans>
```

Namespace `c:` dùng cùng quy ước với `p:` (hậu tố `-ref` cho tham chiếu bean) để gán tham số constructor theo tên. Tương tự, nó cần được khai báo trong file XML dù không được định nghĩa trong XSD schema nào (nó tồn tại bên trong lõi Spring).

Với những trường hợp hiếm khi tên tham số constructor không có sẵn (thường là khi bytecode được biên dịch không có cờ `-parameters`), bạn có thể quay về dùng index của tham số, như sau:

```xml
<!-- c-namespace index declaration -->
<bean id="beanOne" class="x.y.ThingOne" c:_0-ref="beanTwo" c:_1-ref="beanThree"
	c:_2="something@somewhere.com"/>
```

> **Ghi chú (Note)**
>
> Do ngữ pháp XML, cách ghi theo index bắt buộc phải có dấu `_` ở đầu, vì tên thuộc tính XML không được bắt đầu bằng chữ số (mặc dù một số IDE cho phép). Cách ghi theo index tương ứng cũng có cho phần tử `<constructor-arg>` nhưng không thường được dùng, vì ở đó thứ tự khai báo thông thường là đủ.

Trên thực tế, [cơ chế](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html#beans-factory-ctor-arguments-resolution) phân giải constructor khá hiệu quả trong việc khớp tham số, nên trừ khi thực sự cần, chúng tôi khuyến nghị dùng cách ghi theo tên xuyên suốt cấu hình của bạn.

<a id="beans-compound-property-names"></a>
## Tên Property ghép (Compound Property Names)

Bạn có thể dùng tên property ghép hoặc lồng nhau khi gán property cho bean, miễn là mọi thành phần của đường dẫn, ngoại trừ tên property cuối cùng, đều không phải `null`. Xét bean definition sau:

```xml
<bean id="something" class="things.ThingOne">
	<property name="fred.bob.sammy" value="123" />
</bean>
```

Bean `something` có property `fred`, `fred` có property `bob`, `bob` có property `sammy`, và property `sammy` cuối cùng đó được gán giá trị `123`. Để việc này hoạt động, property `fred` của `something` và property `bob` của `fred` không được là `null` sau khi bean được tạo. Nếu không, một `NullPointerException` sẽ được ném ra.
