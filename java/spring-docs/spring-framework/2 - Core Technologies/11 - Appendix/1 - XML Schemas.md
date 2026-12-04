# Các XML Schema (XML Schemas)

> Nguồn: [XML Schemas](https://docs.spring.io/spring-framework/reference/core/appendix/xsd-schemas.html) (Spring Framework 7.1.0)

Phần này của phụ lục liệt kê các XML schema liên quan tới core container.

<a id="xsd-schemas-util"></a>
## Schema `util` (The `util` Schema)

Như tên gọi, các thẻ `util` xử lý các vấn đề cấu hình tiện ích, phổ biến, như cấu hình collection, tham chiếu hằng số, v.v. Để dùng các thẻ trong schema `util`, bạn cần có phần mở đầu sau ở đầu file cấu hình XML của Spring (đoạn text trong snippet tham chiếu đúng schema để các thẻ trong namespace `util` có sẵn cho bạn):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:util="http://www.springframework.org/schema/util"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/util https://www.springframework.org/schema/util/spring-util.xsd">

		<!-- bean definitions here -->

</beans>
```

<a id="xsd-schemas-util-constant"></a>
### Dùng `<util:constant/>` (Using `<util:constant/>`)

Xét bean definition sau:

```xml
<bean id="..." class="...">
	<property name="isolation">
		<bean id="java.sql.Connection.TRANSACTION_SERIALIZABLE"
				class="org.springframework.beans.factory.config.FieldRetrievingFactoryBean" />
	</property>
</bean>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`FieldRetrievingFactoryBean`) để đặt giá trị property `isolation` trên một bean thành giá trị của hằng số `java.sql.Connection.TRANSACTION_SERIALIZABLE`. Điều này ổn, nhưng nó dài dòng và (không cần thiết) phơi bày cơ chế nội bộ của Spring cho người dùng cuối.

Phiên bản dựa trên XML Schema sau ngắn gọn hơn, thể hiện rõ ý định của lập trình viên ("tiêm giá trị hằng số này"), và dễ đọc hơn:

```xml
<bean id="..." class="...">
	<property name="isolation">
		<util:constant static-field="java.sql.Connection.TRANSACTION_SERIALIZABLE"/>
	</property>
</bean>
```

<a id="xsd-schemas-util-frfb"></a>
#### Đặt property của bean hoặc đối số constructor từ giá trị field (Setting a Bean Property or Constructor Argument from a Field Value)

[`FieldRetrievingFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/FieldRetrievingFactoryBean.html) là một `FactoryBean` lấy giá trị của một field `static` hoặc non-static. Nó thường được dùng để lấy các hằng số `public` `static` `final`, sau đó có thể dùng để đặt giá trị property hoặc đối số constructor cho một bean khác.

Ví dụ sau cho thấy cách một field `static` được phơi bày, bằng property [`staticField`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/FieldRetrievingFactoryBean.html#setStaticField(java.lang.String)):

```xml
<bean id="myField"
		class="org.springframework.beans.factory.config.FieldRetrievingFactoryBean">
	<property name="staticField" value="java.sql.Connection.TRANSACTION_SERIALIZABLE"/>
</bean>
```

Cũng có một dạng dùng tiện lợi, trong đó field `static` được chỉ định làm tên bean, như ví dụ sau:

```xml
<bean id="java.sql.Connection.TRANSACTION_SERIALIZABLE"
		class="org.springframework.beans.factory.config.FieldRetrievingFactoryBean"/>
```

Điều này có nghĩa là không còn lựa chọn nào cho `id` của bean (nên mọi bean khác tham chiếu tới nó cũng phải dùng tên dài này), nhưng dạng này rất ngắn gọn để định nghĩa và rất tiện để dùng như một inner bean, vì `id` không cần được chỉ định cho tham chiếu bean, như ví dụ sau:

```xml
<bean id="..." class="...">
	<property name="isolation">
		<bean id="java.sql.Connection.TRANSACTION_SERIALIZABLE"
				class="org.springframework.beans.factory.config.FieldRetrievingFactoryBean" />
	</property>
</bean>
```

Bạn cũng có thể truy cập một field non-static (instance) của một bean khác, như được mô tả trong tài liệu API của class [`FieldRetrievingFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/FieldRetrievingFactoryBean.html).

Tiêm giá trị enum vào bean dưới dạng property hoặc đối số constructor rất dễ trong Spring. Bạn thực ra không phải làm gì hay biết gì về nội bộ của Spring (hay thậm chí về các class như `FieldRetrievingFactoryBean`). Ví dụ enum sau cho thấy việc tiêm một giá trị enum dễ thế nào:

**Java**

```java
package jakarta.persistence;

public enum PersistenceContextType {

	TRANSACTION,
	EXTENDED
}
```

**Kotlin**

```kotlin
package jakarta.persistence

enum class PersistenceContextType {

	TRANSACTION,
	EXTENDED
}
```

Giờ xét setter kiểu `PersistenceContextType` sau và bean definition tương ứng:

**Java**

```java
package example;

public class Client {

	private PersistenceContextType persistenceContextType;

	public void setPersistenceContextType(PersistenceContextType type) {
		this.persistenceContextType = type;
	}
}
```

**Kotlin**

```kotlin
package example

class Client {

	lateinit var persistenceContextType: PersistenceContextType
}
```

```xml
<bean class="example.Client">
	<property name="persistenceContextType" value="TRANSACTION"/>
</bean>
```

<a id="xsd-schemas-util-property-path"></a>
### Dùng `<util:property-path/>` (Using `<util:property-path/>`)

Xét ví dụ sau:

```xml
<!-- target bean to be referenced by name -->
<bean id="testBean" class="org.springframework.beans.TestBean" scope="prototype">
	<property name="age" value="10"/>
	<property name="spouse">
		<bean class="org.springframework.beans.TestBean">
			<property name="age" value="11"/>
		</bean>
	</property>
</bean>

<!-- results in 10, which is the value of property 'age' of bean 'testBean' -->
<bean id="testBean.age" class="org.springframework.beans.factory.config.PropertyPathFactoryBean"/>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`PropertyPathFactoryBean`) để tạo một bean (kiểu `int`) tên `testBean.age` có giá trị bằng property `age` của bean `testBean`.

Giờ xét ví dụ sau, thêm một phần tử `<util:property-path/>`:

```xml
<!-- target bean to be referenced by name -->
<bean id="testBean" class="org.springframework.beans.TestBean" scope="prototype">
	<property name="age" value="10"/>
	<property name="spouse">
		<bean class="org.springframework.beans.TestBean">
			<property name="age" value="11"/>
		</bean>
	</property>
</bean>

<!-- results in 10, which is the value of property 'age' of bean 'testBean' -->
<util:property-path id="name" path="testBean.age"/>
```

Giá trị thuộc tính `path` của phần tử `<property-path/>` theo dạng `beanName.beanProperty`. Trong trường hợp này, nó lấy property `age` của bean tên `testBean`. Giá trị của property `age` đó là `10`.

<a id="xsd-schemas-util-property-path-dependency"></a>
#### Dùng `<util:property-path/>` để đặt property của bean hoặc đối số constructor (Using `<util:property-path/>` to Set a Bean Property or Constructor Argument)

`PropertyPathFactoryBean` là một `FactoryBean` đánh giá một property path trên một object đích cho trước. Object đích có thể được chỉ định trực tiếp hoặc bằng tên bean. Sau đó bạn có thể dùng giá trị này trong một bean definition khác làm giá trị property hoặc đối số constructor.

Ví dụ sau cho thấy một path được dùng với một bean khác, theo tên:

```xml
<!-- target bean to be referenced by name -->
<bean id="person" class="org.springframework.beans.TestBean" scope="prototype">
	<property name="age" value="10"/>
	<property name="spouse">
		<bean class="org.springframework.beans.TestBean">
			<property name="age" value="11"/>
		</bean>
	</property>
</bean>

<!-- results in 11, which is the value of property 'spouse.age' of bean 'person' -->
<bean id="theAge"
		class="org.springframework.beans.factory.config.PropertyPathFactoryBean">
	<property name="targetBeanName" value="person"/>
	<property name="propertyPath" value="spouse.age"/>
</bean>
```

Trong ví dụ sau, một path được đánh giá trên một inner bean:

```xml
<!-- results in 12, which is the value of property 'age' of the inner bean -->
<bean id="theAge"
		class="org.springframework.beans.factory.config.PropertyPathFactoryBean">
	<property name="targetObject">
		<bean class="org.springframework.beans.TestBean">
			<property name="age" value="12"/>
		</bean>
	</property>
	<property name="propertyPath" value="age"/>
</bean>
```

Cũng có một dạng viết tắt, trong đó tên bean chính là property path. Ví dụ sau cho thấy dạng viết tắt:

```xml
<!-- results in 10, which is the value of property 'age' of bean 'person' -->
<bean id="person.age"
		class="org.springframework.beans.factory.config.PropertyPathFactoryBean"/>
```

Dạng này có nghĩa là không có lựa chọn nào cho tên của bean. Mọi tham chiếu tới nó cũng phải dùng cùng `id`, chính là path. Nếu được dùng như inner bean, hoàn toàn không cần tham chiếu tới nó, như ví dụ sau:

```xml
<bean id="..." class="...">
	<property name="age">
		<bean id="person.age"
				class="org.springframework.beans.factory.config.PropertyPathFactoryBean"/>
	</property>
</bean>
```

Bạn có thể đặt cụ thể kiểu kết quả trong định nghĩa thực tế. Điều này không cần thiết cho hầu hết trường hợp, nhưng đôi khi có thể hữu ích. Xem javadoc để biết thêm về tính năng này.

<a id="xsd-schemas-util-properties"></a>
### Dùng `<util:properties/>` (Using `<util:properties/>`)

Xét ví dụ sau:

```xml
<!-- creates a java.util.Properties instance with values loaded from the supplied location -->
<bean id="jdbcConfiguration" class="org.springframework.beans.factory.config.PropertiesFactoryBean">
	<property name="location" value="classpath:com/foo/jdbc-production.properties"/>
</bean>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`PropertiesFactoryBean`) để khởi tạo một instance `java.util.Properties` với các giá trị được nạp từ vị trí [`Resource`](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-builder.html#webflux-client-builder-reactor-resources) được cung cấp.

Ví dụ sau dùng phần tử `util:properties` để biểu diễn ngắn gọn hơn:

```xml
<!-- creates a java.util.Properties instance with values loaded from the supplied location -->
<util:properties id="jdbcConfiguration" location="classpath:com/foo/jdbc-production.properties"/>
```

<a id="xsd-schemas-util-list"></a>
### Dùng `<util:list/>` (Using `<util:list/>`)

Xét ví dụ sau:

```xml
<!-- creates a java.util.List instance with values loaded from the supplied 'sourceList' -->
<bean id="emails" class="org.springframework.beans.factory.config.ListFactoryBean">
	<property name="sourceList">
		<list>
			<value>pechorin@hero.org</value>
			<value>raskolnikov@slums.org</value>
			<value>stavrogin@gov.org</value>
			<value>porfiry@gov.org</value>
		</list>
	</property>
</bean>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`ListFactoryBean`) để tạo một instance `java.util.List` và khởi tạo nó với các giá trị lấy từ `sourceList` được cung cấp.

Ví dụ sau dùng phần tử `<util:list/>` để biểu diễn ngắn gọn hơn:

```xml
<!-- creates a java.util.List instance with the supplied values -->
<util:list id="emails">
	<value>pechorin@hero.org</value>
	<value>raskolnikov@slums.org</value>
	<value>stavrogin@gov.org</value>
	<value>porfiry@gov.org</value>
</util:list>
```

Bạn cũng có thể kiểm soát tường minh kiểu `List` chính xác được khởi tạo và điền dữ liệu bằng thuộc tính `list-class` trên phần tử `<util:list/>`. Ví dụ, nếu ta thực sự cần khởi tạo một `java.util.LinkedList`, ta có thể dùng cấu hình sau:

```xml
<util:list id="emails" list-class="java.util.LinkedList">
	<value>jackshaftoe@vagabond.org</value>
	<value>eliza@thinkingmanscrumpet.org</value>
	<value>vanhoek@pirate.org</value>
	<value>d'Arcachon@nemesis.org</value>
</util:list>
```

Nếu không có thuộc tính `list-class` nào được cung cấp, container sẽ chọn một implementation `List`.

<a id="xsd-schemas-util-map"></a>
### Dùng `<util:map/>` (Using `<util:map/>`)

Xét ví dụ sau:

```xml
<!-- creates a java.util.Map instance with values loaded from the supplied 'sourceMap' -->
<bean id="emails" class="org.springframework.beans.factory.config.MapFactoryBean">
	<property name="sourceMap">
		<map>
			<entry key="pechorin" value="pechorin@hero.org"/>
			<entry key="raskolnikov" value="raskolnikov@slums.org"/>
			<entry key="stavrogin" value="stavrogin@gov.org"/>
			<entry key="porfiry" value="porfiry@gov.org"/>
		</map>
	</property>
</bean>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`MapFactoryBean`) để tạo một instance `java.util.Map` được khởi tạo với các cặp key-value lấy từ `'sourceMap'` được cung cấp.

Ví dụ sau dùng phần tử `<util:map/>` để biểu diễn ngắn gọn hơn:

```xml
<!-- creates a java.util.Map instance with the supplied key-value pairs -->
<util:map id="emails">
	<entry key="pechorin" value="pechorin@hero.org"/>
	<entry key="raskolnikov" value="raskolnikov@slums.org"/>
	<entry key="stavrogin" value="stavrogin@gov.org"/>
	<entry key="porfiry" value="porfiry@gov.org"/>
</util:map>
```

Bạn cũng có thể kiểm soát tường minh kiểu `Map` chính xác được khởi tạo và điền dữ liệu bằng thuộc tính `'map-class'` trên phần tử `<util:map/>`. Ví dụ, nếu ta thực sự cần khởi tạo một `java.util.TreeMap`, ta có thể dùng cấu hình sau:

```xml
<util:map id="emails" map-class="java.util.TreeMap">
	<entry key="pechorin" value="pechorin@hero.org"/>
	<entry key="raskolnikov" value="raskolnikov@slums.org"/>
	<entry key="stavrogin" value="stavrogin@gov.org"/>
	<entry key="porfiry" value="porfiry@gov.org"/>
</util:map>
```

Nếu không có thuộc tính `'map-class'` nào được cung cấp, container sẽ chọn một implementation `Map`.

<a id="xsd-schemas-util-set"></a>
### Dùng `<util:set/>` (Using `<util:set/>`)

Xét ví dụ sau:

```xml
<!-- creates a java.util.Set instance with values loaded from the supplied 'sourceSet' -->
<bean id="emails" class="org.springframework.beans.factory.config.SetFactoryBean">
	<property name="sourceSet">
		<set>
			<value>pechorin@hero.org</value>
			<value>raskolnikov@slums.org</value>
			<value>stavrogin@gov.org</value>
			<value>porfiry@gov.org</value>
		</set>
	</property>
</bean>
```

Cấu hình trên dùng một implementation `FactoryBean` của Spring (`SetFactoryBean`) để tạo một instance `java.util.Set` được khởi tạo với các giá trị lấy từ `sourceSet` được cung cấp.

Ví dụ sau dùng phần tử `<util:set/>` để biểu diễn ngắn gọn hơn:

```xml
<!-- creates a java.util.Set instance with the supplied values -->
<util:set id="emails">
	<value>pechorin@hero.org</value>
	<value>raskolnikov@slums.org</value>
	<value>stavrogin@gov.org</value>
	<value>porfiry@gov.org</value>
</util:set>
```

Bạn cũng có thể kiểm soát tường minh kiểu `Set` chính xác được khởi tạo và điền dữ liệu bằng thuộc tính `set-class` trên phần tử `<util:set/>`. Ví dụ, nếu ta thực sự cần khởi tạo một `java.util.TreeSet`, ta có thể dùng cấu hình sau:

```xml
<util:set id="emails" set-class="java.util.TreeSet">
	<value>pechorin@hero.org</value>
	<value>raskolnikov@slums.org</value>
	<value>stavrogin@gov.org</value>
	<value>porfiry@gov.org</value>
</util:set>
```

Nếu không có thuộc tính `set-class` nào được cung cấp, container sẽ chọn một implementation `Set`.

<a id="xsd-schemas-aop"></a>
## Schema `aop` (The `aop` Schema)

Các thẻ `aop` xử lý mọi thứ về cấu hình AOP trong Spring, bao gồm framework AOP dựa trên proxy của chính Spring và tích hợp của Spring với framework AspectJ AOP. Các thẻ này được trình bày đầy đủ trong chương [Lập trình hướng khía cạnh với Spring](../5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md).

Để đầy đủ, để dùng các thẻ trong schema `aop`, bạn cần có phần mở đầu sau ở đầu file cấu hình XML của Spring (đoạn text trong snippet tham chiếu đúng schema để các thẻ trong namespace `aop` có sẵn cho bạn):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/aop https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- bean definitions here -->

</beans>
```

<a id="xsd-schemas-context"></a>
## Schema `context` (The `context` Schema)

Các thẻ `context` xử lý cấu hình `ApplicationContext` liên quan tới phần "đường ống" (plumbing) — tức là, thường không phải các bean quan trọng với người dùng cuối mà là các bean làm nhiều phần việc "nặng nhọc" trong Spring, như `BeanfactoryPostProcessors`. Snippet sau tham chiếu đúng schema để các phần tử trong namespace `context` có sẵn cho bạn:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context https://www.springframework.org/schema/context/spring-context.xsd">

	<!-- bean definitions here -->

</beans>
```

<a id="xsd-schemas-context-pphc"></a>
### Dùng `<property-placeholder/>` (Using `<property-placeholder/>`)

Phần tử này kích hoạt việc thay thế các placeholder `${…}`, được phân giải dựa trên một file properties được chỉ định (dưới dạng một [vị trí resource của Spring](https://docs.spring.io/spring-framework/reference/web/webflux-webclient/client-builder.html#webflux-client-builder-reactor-resources)). Phần tử này là một cơ chế tiện lợi thiết lập một [`PropertySourcesPlaceholderConfigurer`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-placeholderconfigurer) cho bạn. Nếu bạn cần kiểm soát nhiều hơn việc thiết lập `PropertySourcesPlaceholderConfigurer` cụ thể, bạn có thể tự định nghĩa nó một cách tường minh như một bean.

> **Cảnh báo (Warning)**
>
> Chỉ nên định nghĩa một phần tử như vậy cho một ứng dụng nhất định với các property mà nó cần. Có thể cấu hình nhiều property placeholder miễn là chúng có cú pháp placeholder khác nhau (`${…}`).
>
> Nếu bạn cần mô-đun hóa nguồn property dùng cho việc thay thế, bạn không nên tạo nhiều properties placeholder. Thay vào đó, mỗi module nên đóng góp một `PropertySource` vào `Environment`. Ngoài ra, bạn có thể tạo bean `PropertySourcesPlaceholderConfigurer` riêng để thu thập các property cần dùng.

<a id="xsd-schemas-context-ac"></a>
### Dùng `<annotation-config/>` (Using `<annotation-config/>`)

Phần tử này kích hoạt hạ tầng Spring để phát hiện annotation trong các class bean:

* Mô hình [`@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/basics.html#beans-factory-metadata) của Spring
* [`@Autowired`/`@Inject`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html), `@Value` và `@Lookup`
* `@Resource`, `@PostConstruct` và `@PreDestroy` của JSR-250 (nếu có)
* `@WebServiceRef` của JAX-WS và `@EJB` của EJB 3 (nếu có)
* `@PersistenceContext` và `@PersistenceUnit` của JPA (nếu có)
* [`@EventListener`](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events-annotation) của Spring

Ngoài ra, bạn có thể chọn kích hoạt tường minh từng `BeanPostProcessors` riêng lẻ cho các annotation đó.

> **Ghi chú (Note)**
>
> Phần tử này không kích hoạt việc xử lý annotation [`@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) của Spring; bạn có thể dùng phần tử [`<tx:annotation-driven/>`](https://docs.spring.io/spring-framework/reference/data-access.html#tx-decl-explained) cho mục đích đó. Tương tự, [các annotation caching](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html) của Spring cũng cần được [bật](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html#cache-annotation-enable) một cách tường minh.

<a id="xsd-schemas-context-component-scan"></a>
### Dùng `<component-scan/>` (Using `<component-scan/>`)

Phần tử này được trình bày chi tiết trong mục [cấu hình container dựa trên annotation](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html).

<a id="xsd-schemas-context-ltw"></a>
### Dùng `<load-time-weaver/>` (Using `<load-time-weaver/>`)

Phần tử này được trình bày chi tiết trong mục [load-time weaving với AspectJ trong Spring Framework](../5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw).

<a id="xsd-schemas-context-sc"></a>
### Dùng `<spring-configured/>` (Using `<spring-configured/>`)

Phần tử này được trình bày chi tiết trong mục [dùng AspectJ để tiêm phụ thuộc cho domain object với Spring](../5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-atconfigurable).

<a id="xsd-schemas-context-mbe"></a>
### Dùng `<mbean-export/>` (Using `<mbean-export/>`)

Phần tử này được trình bày chi tiết trong mục [cấu hình export MBean dựa trên annotation](https://docs.spring.io/spring-framework/reference/integration/jmx/naming.html#jmx-context-mbeanexport).

<a id="xsd-schemas-beans"></a>
## Schema Beans (The Beans Schema)

Cuối cùng nhưng không kém phần quan trọng, ta có các phần tử trong schema `beans`. Các phần tử này đã có trong Spring ngay từ buổi đầu của framework. Ví dụ về các phần tử khác nhau trong schema `beans` không được trình bày ở đây vì chúng đã được đề cập khá đầy đủ trong [chi tiết về phụ thuộc và cấu hình](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-properties-detailed.html) (và thực ra, trong toàn bộ [chương](https://docs.spring.io/spring-framework/reference/web/webmvc-view/mvc-xslt.html#mvc-view-xslt-beandefs) đó).

Lưu ý rằng bạn có thể thêm không hoặc nhiều cặp key-value vào các định nghĩa XML `<bean/>`. Việc gì được thực hiện với metadata bổ sung này (nếu có) hoàn toàn phụ thuộc vào logic tùy chỉnh của bạn (và vì vậy thường chỉ hữu ích nếu bạn viết các phần tử tùy chỉnh của riêng mình như mô tả trong phụ lục [Viết XML Schema](2%20-%20XML%20Schema%20Authoring.md)).

Ví dụ sau cho thấy phần tử `<meta/>` trong ngữ cảnh của một `<bean/>` bao quanh (lưu ý rằng, nếu không có logic nào để diễn giải, metadata về cơ bản là vô dụng).

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean id="foo" class="x.y.Foo">
		<meta key="cacheName" value="foo"/> (1)
		<property name="name" value="Rick"/>
	</bean>

</beans>
```

1. Đây là phần tử `meta` ví dụ

Trong trường hợp ví dụ trên, bạn có thể giả định rằng có một logic nào đó tiêu thụ bean definition và thiết lập hạ tầng caching sử dụng metadata được cung cấp.
