# Tổng quan về Container

> Nguồn: [Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html) (Spring Framework 7.1.0)

Interface `org.springframework.context.ApplicationContext` đại diện cho Spring IoC container và chịu trách nhiệm khởi tạo (instantiate), cấu hình (configure) và lắp ráp (assemble) các bean. Container nhận chỉ dẫn về việc cần khởi tạo, cấu hình và lắp ráp những component nào bằng cách đọc **configuration metadata** (siêu dữ liệu cấu hình). Configuration metadata có thể được biểu diễn dưới dạng các component class có gắn annotation, các configuration class có factory method, hoặc các file XML hay script Groovy bên ngoài. Với bất kỳ định dạng nào, bạn đều có thể kết hợp nên ứng dụng của mình cùng với các mối phụ thuộc lẫn nhau phong phú giữa các component đó.

Có một số implementation của interface `ApplicationContext` nằm sẵn trong lõi Spring. Trong các ứng dụng độc lập (stand-alone), người ta thường tạo một instance của [`AnnotationConfigApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/AnnotationConfigApplicationContext.html) hoặc [`ClassPathXmlApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/support/ClassPathXmlApplicationContext.html).

Trong hầu hết các tình huống, bạn không cần viết code tường minh để khởi tạo một hay nhiều instance của Spring IoC container. Ví dụ, trong một ứng dụng web thông thường, chỉ cần một đoạn XML mô tả web (web descriptor) đơn giản, mang tính khuôn mẫu, trong file `web.xml` của ứng dụng là đủ (xem [Convenient ApplicationContext Instantiation for Web Applications](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-create)). Trong Spring Boot, application context được khởi động (bootstrap) ngầm cho bạn dựa trên các quy ước cấu hình phổ biến.

Sơ đồ sau cho thấy cái nhìn tổng quan về cách Spring hoạt động. Các class của ứng dụng được kết hợp với configuration metadata, nhờ đó sau khi `ApplicationContext` được tạo và khởi tạo xong, bạn có một hệ thống hay ứng dụng đã được cấu hình đầy đủ và sẵn sàng chạy.

![container magic](https://docs.spring.io/spring-framework/reference/_images/container-magic.png)

*Hình 1. Spring IoC container*

## Configuration Metadata

Như sơ đồ trên cho thấy, Spring IoC container sử dụng một dạng configuration metadata. Configuration metadata này thể hiện cách mà bạn — với tư cách là lập trình viên ứng dụng — chỉ cho Spring container biết cách khởi tạo, cấu hình và lắp ráp các component trong ứng dụng của bạn.

Bản thân Spring IoC container hoàn toàn tách biệt (decoupled) với định dạng mà configuration metadata thực sự được viết. Ngày nay, nhiều lập trình viên chọn [cấu hình dựa trên Java (Java-based configuration)](https://docs.spring.io/spring-framework/reference/core/beans/java.html) cho các ứng dụng Spring của họ:

* [Cấu hình dựa trên annotation (Annotation-based configuration)](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html): định nghĩa bean bằng configuration metadata dạng annotation trên các component class của ứng dụng.
* [Cấu hình dựa trên Java (Java-based configuration)](https://docs.spring.io/spring-framework/reference/core/beans/java.html): định nghĩa bean bên ngoài các class của ứng dụng bằng các configuration class viết bằng Java. Để dùng các tính năng này, xem các annotation [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Configuration.html), [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Bean.html), [`@Import`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Import.html) và [`@DependsOn`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/DependsOn.html).

Cấu hình Spring bao gồm ít nhất một, và thường là nhiều hơn một, **bean definition** (định nghĩa bean) mà container phải quản lý. Cấu hình Java thường dùng các method có gắn `@Bean` bên trong một class `@Configuration`, mỗi method tương ứng với một bean definition.

Các bean definition này tương ứng với các object thực sự tạo nên ứng dụng của bạn. Thông thường, bạn định nghĩa các object ở tầng service, các object ở tầng persistence như repository hoặc data access object (DAO), các object ở tầng presentation như Web controller, các object hạ tầng như `EntityManagerFactory` của JPA, các JMS queue, v.v. Thông thường, người ta không cấu hình các domain object chi tiết (fine-grained) trong container, vì việc tạo và nạp domain object thường là trách nhiệm của repository và logic nghiệp vụ.

### XML như một DSL cấu hình bên ngoài

Configuration metadata dạng XML cấu hình các bean này dưới dạng các phần tử `<bean/>` bên trong một phần tử `<beans/>` ở cấp cao nhất. Ví dụ sau cho thấy cấu trúc cơ bản của configuration metadata dạng XML:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean id="..." class="..."> (1) (2)
		<!-- collaborators and configuration for this bean go here -->
	</bean>

	<bean id="..." class="...">
		<!-- collaborators and configuration for this bean go here -->
	</bean>

	<!-- more bean definitions go here -->

</beans>
```

1. Thuộc tính `id` là một chuỗi dùng để định danh từng bean definition.
2. Thuộc tính `class` xác định kiểu (type) của bean và dùng tên class đầy đủ (fully qualified class name).

Giá trị của thuộc tính `id` có thể được dùng để tham chiếu tới các object cộng tác (collaborating object). Phần XML để tham chiếu tới các object cộng tác không được trình bày trong ví dụ này. Xem [Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/dependencies.html) để biết thêm thông tin.

Để khởi tạo một container, cần truyền đường dẫn (một hoặc nhiều) tới các file tài nguyên XML vào constructor của `ClassPathXmlApplicationContext`, cho phép container nạp configuration metadata từ nhiều nguồn tài nguyên bên ngoài khác nhau, như hệ thống file cục bộ, `CLASSPATH` của Java, v.v.

**Java**

```java
ApplicationContext context = new ClassPathXmlApplicationContext("services.xml", "daos.xml");
```

**Kotlin**

```kotlin
val context = ClassPathXmlApplicationContext("services.xml", "daos.xml")
```

Sau khi tìm hiểu về IoC container của Spring, có thể bạn sẽ muốn biết thêm về abstraction `Resource` của Spring (như mô tả trong [Resources](https://docs.spring.io/spring-framework/reference/core/resources.html)), cung cấp một cơ chế tiện lợi để đọc InputStream từ các vị trí được định nghĩa theo cú pháp URI. Cụ thể, các đường dẫn `Resource` được dùng để xây dựng application context, như mô tả trong [Application Contexts and Resource Paths](https://docs.spring.io/spring-framework/reference/core/resources.html#resources-app-ctx).

Ví dụ sau cho thấy file cấu hình các object ở tầng service `(services.xml)`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<!-- services -->

	<bean id="petStore" class="org.springframework.samples.jpetstore.services.PetStoreServiceImpl">
		<property name="accountDao" ref="accountDao"/>
		<property name="itemDao" ref="itemDao"/>
		<!-- additional collaborators and configuration for this bean go here -->
	</bean>

	<!-- more bean definitions for services go here -->

</beans>
```

Ví dụ sau cho thấy file `daos.xml` chứa các data access object:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd">

	<bean id="accountDao"
		class="org.springframework.samples.jpetstore.dao.jpa.JpaAccountDao">
		<!-- additional collaborators and configuration for this bean go here -->
	</bean>

	<bean id="itemDao" class="org.springframework.samples.jpetstore.dao.jpa.JpaItemDao">
		<!-- additional collaborators and configuration for this bean go here -->
	</bean>

	<!-- more bean definitions for data access objects go here -->

</beans>
```

Trong ví dụ trên, tầng service gồm class `PetStoreServiceImpl` và hai data access object có kiểu `JpaAccountDao` và `JpaItemDao` (dựa trên chuẩn JPA Object-Relational Mapping). Phần tử `property name` tham chiếu tới tên của JavaBean property, còn phần tử `ref` tham chiếu tới tên của một bean definition khác. Mối liên kết giữa các phần tử `id` và `ref` này thể hiện sự phụ thuộc giữa các object cộng tác. Để biết chi tiết về cách cấu hình các dependency của một object, xem [Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/dependencies.html).

### Kết hợp configuration metadata dạng XML

Việc trải các bean definition ra nhiều file XML có thể rất hữu ích. Thường thì mỗi file cấu hình XML riêng lẻ đại diện cho một tầng (layer) logic hoặc một module trong kiến trúc của bạn.

Bạn có thể dùng constructor của `ClassPathXmlApplicationContext` để nạp bean definition từ các đoạn XML. Constructor này nhận nhiều vị trí `Resource`, như đã trình bày ở [phần trước](#xml-như-một-dsl-cấu-hình-bên-ngoài). Ngoài ra, bạn có thể dùng một hoặc nhiều phần tử `<import/>` để nạp bean definition từ một hay nhiều file khác. Ví dụ sau cho thấy cách làm:

```xml
<beans>
	<import resource="services.xml"/>
	<import resource="resources/messageSource.xml"/>

	<bean id="bean1" class="..."/>
	<bean id="bean2" class="..."/>
</beans>
```

Trong ví dụ trên, các bean definition bên ngoài được nạp từ các file `services.xml` và `messageSource.xml`. Mọi đường dẫn đều là tương đối so với file định nghĩa đang thực hiện việc import, vì vậy `services.xml` phải nằm cùng thư mục hoặc cùng vị trí classpath với file thực hiện import, còn `messageSource.xml` phải nằm ở vị trí `resources` bên dưới vị trí của file thực hiện import. Như bạn thấy, dấu gạch chéo ở đầu bị bỏ qua. Tuy nhiên, vì các đường dẫn này là tương đối, tốt hơn hết là không dùng dấu gạch chéo. Nội dung của các file được import, bao gồm cả phần tử `<beans/>` cấp cao nhất, phải là các bean definition XML hợp lệ theo Spring Schema.

Có thể, nhưng không khuyến khích, tham chiếu tới file ở thư mục cha bằng đường dẫn tương đối "../". Làm vậy sẽ tạo ra sự phụ thuộc vào một file nằm ngoài ứng dụng hiện tại. Đặc biệt, kiểu tham chiếu này không được khuyến khích với các URL `classpath:` (ví dụ `classpath:../services.xml`), vì khi đó quá trình phân giải lúc runtime sẽ chọn classpath root "gần nhất" rồi tìm trong thư mục cha của nó. Những thay đổi cấu hình classpath có thể khiến một thư mục khác, sai, được chọn.

Bạn luôn có thể dùng vị trí tài nguyên đầy đủ (fully qualified) thay cho đường dẫn tương đối: ví dụ `file:C:/config/services.xml` hoặc `classpath:/config/services.xml`. Tuy nhiên, hãy lưu ý rằng khi đó bạn đang gắn chặt cấu hình của ứng dụng với các vị trí tuyệt đối cụ thể. Nhìn chung nên giữ một lớp gián tiếp cho những vị trí tuyệt đối như vậy — ví dụ, thông qua các placeholder "${…}" được phân giải dựa trên các system property của JVM lúc runtime.

Bản thân namespace cung cấp tính năng chỉ thị import. Các tính năng cấu hình khác, vượt ra ngoài bean definition đơn thuần, có sẵn trong một số XML namespace do Spring cung cấp — ví dụ các namespace `context` và `util`.

## Sử dụng Container

`ApplicationContext` là interface của một factory nâng cao, có khả năng duy trì một registry chứa các bean khác nhau và dependency của chúng. Bằng cách dùng method `T getBean(String name, Class<T> requiredType)`, bạn có thể lấy ra các instance của bean.

`ApplicationContext` cho phép bạn đọc các bean definition và truy cập chúng, như ví dụ sau:

**Java**

```java
// create and configure beans
ApplicationContext context = new ClassPathXmlApplicationContext("services.xml", "daos.xml");

// retrieve configured instance
PetStoreService service = context.getBean("petStore", PetStoreService.class);

// use configured instance
List<String> userList = service.getUsernameList();
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

// create and configure beans
val context = ClassPathXmlApplicationContext("services.xml", "daos.xml")

// retrieve configured instance
val service = context.getBean<PetStoreService>("petStore")

// use configured instance
var userList = service.getUsernameList()
```

Với cấu hình Groovy, việc khởi động trông rất tương tự. Nó dùng một class implementation context khác, hiểu được Groovy (nhưng cũng hiểu được bean definition dạng XML). Ví dụ sau cho thấy cấu hình Groovy:

**Java**

```java
ApplicationContext context = new GenericGroovyApplicationContext("services.groovy", "daos.groovy");
```

**Kotlin**

```kotlin
val context = GenericGroovyApplicationContext("services.groovy", "daos.groovy")
```

Biến thể linh hoạt nhất là `GenericApplicationContext` kết hợp với các reader delegate — ví dụ với `XmlBeanDefinitionReader` cho file XML, như ví dụ sau:

**Java**

```java
GenericApplicationContext context = new GenericApplicationContext();
new XmlBeanDefinitionReader(context).loadBeanDefinitions("services.xml", "daos.xml");
context.refresh();
```

**Kotlin**

```kotlin
val context = GenericApplicationContext()
XmlBeanDefinitionReader(context).loadBeanDefinitions("services.xml", "daos.xml")
context.refresh()
```

Bạn cũng có thể dùng `GroovyBeanDefinitionReader` cho file Groovy, như ví dụ sau:

**Java**

```java
GenericApplicationContext context = new GenericApplicationContext();
new GroovyBeanDefinitionReader(context).loadBeanDefinitions("services.groovy", "daos.groovy");
context.refresh();
```

**Kotlin**

```kotlin
val context = GenericApplicationContext()
GroovyBeanDefinitionReader(context).loadBeanDefinitions("services.groovy", "daos.groovy")
context.refresh()
```

Bạn có thể kết hợp tùy ý các reader delegate như vậy trên cùng một `ApplicationContext`, để đọc bean definition từ nhiều nguồn cấu hình khác nhau.

Sau đó bạn có thể dùng `getBean` để lấy các instance của bean. Interface `ApplicationContext` có thêm một vài method khác để lấy bean, nhưng lý tưởng nhất là code ứng dụng của bạn không bao giờ dùng chúng. Thực tế, code ứng dụng của bạn hoàn toàn không nên có lời gọi nào tới method `getBean()`, và do đó hoàn toàn không phụ thuộc vào Spring API. Ví dụ, phần tích hợp của Spring với các web framework cung cấp dependency injection cho nhiều component của web framework như controller và JSF-managed bean, cho phép bạn khai báo dependency tới một bean cụ thể thông qua metadata (chẳng hạn một annotation autowiring).
