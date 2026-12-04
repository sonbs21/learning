# JPA

> Nguồn: [JPA](https://docs.spring.io/spring-framework/reference/data-access/orm/jpa.html) (Spring Framework 7.1.0)

Spring JPA, có trong package `org.springframework.orm.jpa`, cung cấp hỗ trợ toàn diện cho [Java Persistence API](https://www.oracle.com/technetwork/articles/javaee/jpa-137156.html) theo cách tương tự việc tích hợp với Hibernate, đồng thời nhận biết implementation bên dưới để cung cấp thêm các tính năng bổ sung.

<a id="orm-jpa-setup"></a>
## Ba lựa chọn thiết lập JPA trong môi trường Spring (Three Options for JPA Setup in a Spring Environment)

Hỗ trợ JPA của Spring cung cấp ba cách thiết lập `EntityManagerFactory` JPA mà ứng dụng dùng để lấy một entity manager.

* [Dùng `LocalEntityManagerFactoryBean`](#orm-jpa-setup-lemfb)
* [Lấy một EntityManagerFactory từ JNDI](#orm-jpa-setup-jndi)
* [Dùng `LocalContainerEntityManagerFactoryBean`](#orm-jpa-setup-lcemfb)

<a id="orm-jpa-setup-lemfb"></a>
### Dùng `LocalEntityManagerFactoryBean` (Using `LocalEntityManagerFactoryBean`)

Bạn chỉ có thể dùng lựa chọn này trong các môi trường triển khai đơn giản như ứng dụng độc lập và integration test.

`LocalEntityManagerFactoryBean` tạo một `EntityManagerFactory` phù hợp với các môi trường triển khai đơn giản, nơi ứng dụng chỉ dùng JPA để truy cập dữ liệu. Factory bean dùng cơ chế tự động phát hiện `PersistenceProvider` của JPA (theo cách khởi động Java SE của JPA) và, trong hầu hết trường hợp, chỉ yêu cầu bạn chỉ định tên persistence unit. Ví dụ XML sau cấu hình một bean như vậy:

```xml
<beans>
	<bean id="myEmf" class="org.springframework.orm.jpa.LocalEntityManagerFactoryBean">
		<property name="persistenceUnitName" value="myPersistenceUnit"/>
	</bean>
</beans>
```

Dạng triển khai JPA này đơn giản nhất và cũng hạn chế nhất. Bạn không thể tham chiếu tới một bean definition `DataSource` JDBC hiện có, và không có hỗ trợ cho transaction toàn cục. Hơn nữa, việc weaving (biến đổi byte-code) các persistent class là đặc thù của provider, thường đòi hỏi chỉ định một JVM agent cụ thể khi khởi động. Lựa chọn này chỉ đủ cho các ứng dụng độc lập và môi trường test, là những gì đặc tả JPA được thiết kế cho.

<a id="orm-jpa-setup-jndi"></a>
### Lấy một EntityManagerFactory từ JNDI (Obtaining an EntityManagerFactory from JNDI)

Bạn có thể dùng lựa chọn này khi triển khai lên một server Jakarta EE. Xem tài liệu của server về cách triển khai một JPA provider tùy chỉnh vào server, cho phép dùng một provider khác với provider mặc định của server.

Lấy một `EntityManagerFactory` từ JNDI (ví dụ trong môi trường Jakarta EE) là vấn đề thay đổi cấu hình XML, như ví dụ sau:

```xml
<beans>
	<jee:jndi-lookup id="myEmf" jndi-name="persistence/myPersistenceUnit"/>
</beans>
```

Hành động này giả định việc khởi động Jakarta EE chuẩn. Server Jakarta EE tự động phát hiện các persistence unit (thực chất là các file `META-INF/persistence.xml` trong các jar ứng dụng) và các mục `persistence-unit-ref` trong deployment descriptor Jakarta EE (ví dụ, `web.xml`) và định nghĩa vị trí environment naming context cho các persistence unit đó.

Trong kịch bản như vậy, toàn bộ việc triển khai persistence unit, bao gồm weaving (biến đổi byte-code) các persistent class, đều do server Jakarta EE đảm nhận. `DataSource` JDBC được định nghĩa thông qua một vị trí JNDI trong file `META-INF/persistence.xml`. Các transaction `EntityManager` được tích hợp với hệ thống con JTA của server. Spring chỉ đơn thuần dùng `EntityManagerFactory` đã lấy được, truyền nó cho các object ứng dụng thông qua dependency injection và quản lý transaction cho persistence unit (thường thông qua `JtaTransactionManager`).

Nếu bạn dùng nhiều persistence unit trong cùng một ứng dụng, tên bean của các persistence unit lấy từ JNDI như vậy nên khớp với tên persistence unit mà ứng dụng dùng để tham chiếu tới chúng (ví dụ, trong các annotation `@PersistenceUnit` và `@PersistenceContext`).

<a id="orm-jpa-setup-lcemfb"></a>
### Dùng `LocalContainerEntityManagerFactoryBean` (Using `LocalContainerEntityManagerFactoryBean`)

Bạn có thể dùng lựa chọn này để có đầy đủ khả năng JPA trong môi trường ứng dụng dựa trên Spring. Điều này bao gồm các web container như Tomcat, ứng dụng độc lập, và integration test với các yêu cầu persistence phức tạp.

`LocalContainerEntityManagerFactoryBean` cho quyền kiểm soát toàn bộ cấu hình `EntityManagerFactory` và phù hợp với các môi trường cần tùy biến chi tiết. `LocalContainerEntityManagerFactoryBean` tạo một instance `PersistenceUnitInfo` dựa trên file `persistence.xml`, chiến lược `dataSourceLookup` được cung cấp, và `loadTimeWeaver` được chỉ định. Do đó, có thể làm việc với các data source tùy chỉnh bên ngoài JNDI và kiểm soát quá trình weaving. Ví dụ sau cho thấy một bean definition điển hình cho một `LocalContainerEntityManagerFactoryBean`:

```xml
<beans>
	<bean id="myEmf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
		<property name="dataSource" ref="someDataSource"/>
		<property name="loadTimeWeaver">
			<bean class="org.springframework.instrument.classloading.InstrumentationLoadTimeWeaver"/>
		</property>
	</bean>
</beans>
```

Ví dụ sau cho thấy một file `persistence.xml` điển hình:

```xml
<persistence xmlns="http://java.sun.com/xml/ns/persistence" version="1.0">
	<persistence-unit name="myUnit" transaction-type="RESOURCE_LOCAL">
		<mapping-file>META-INF/orm.xml</mapping-file>
		<exclude-unlisted-classes/>
	</persistence-unit>
</persistence>
```

> **Ghi chú (Note)**
>
> Cách viết tắt `<exclude-unlisted-classes/>` chỉ ra rằng không được quét các entity class có annotation. Một giá trị 'true' tường minh (`<exclude-unlisted-classes>true</exclude-unlisted-classes/>`) cũng có nghĩa là không quét. `<exclude-unlisted-classes>false</exclude-unlisted-classes/>` thì kích hoạt việc quét. Tuy nhiên, chúng tôi khuyến nghị bỏ phần tử `exclude-unlisted-classes` nếu bạn muốn việc quét entity class diễn ra.

Dùng `LocalContainerEntityManagerFactoryBean` là lựa chọn thiết lập JPA mạnh mẽ nhất, cho phép cấu hình cục bộ linh hoạt trong ứng dụng. Nó hỗ trợ liên kết tới một `DataSource` JDBC hiện có, hỗ trợ cả transaction cục bộ lẫn toàn cục, v.v. Tuy nhiên, nó cũng đặt ra yêu cầu đối với môi trường runtime, như việc có sẵn một class loader có khả năng weaving nếu persistence provider yêu cầu biến đổi byte-code.

Lựa chọn này có thể xung đột với các khả năng JPA tích hợp sẵn của một server Jakarta EE. Trong một môi trường Jakarta EE đầy đủ, hãy cân nhắc lấy `EntityManagerFactory` từ JNDI. Ngoài ra, hãy chỉ định một `persistenceXmlLocation` tùy chỉnh trên định nghĩa `LocalContainerEntityManagerFactoryBean` (ví dụ, META-INF/my-persistence.xml) và chỉ đưa một descriptor với tên đó vào các file jar ứng dụng. Vì server Jakarta EE chỉ tìm các file `META-INF/persistence.xml` mặc định, nó bỏ qua các persistence unit tùy chỉnh như vậy và do đó tránh được xung đột với thiết lập JPA do Spring điều khiển ngay từ đầu.

> **Khi nào cần load-time weaving? (When is load-time weaving required?)**
>
> Không phải mọi JPA provider đều cần một JVM agent. Hibernate là một ví dụ không cần. Nếu provider của bạn không cần agent hoặc bạn có các lựa chọn thay thế khác, như áp dụng cải tiến lúc build thông qua một compiler tùy chỉnh hoặc một Ant task, bạn không nên dùng load-time weaver.

Interface `LoadTimeWeaver` là một class do Spring cung cấp, cho phép cắm các instance `ClassTransformer` của JPA theo một cách cụ thể, tùy thuộc môi trường là web container hay application server. Móc các `ClassTransformers` thông qua một [agent](https://docs.oracle.com/en/java/javase/17/docs/api/java.instrument/java/lang/instrument/package-summary.html) thường không hiệu quả. Các agent hoạt động trên toàn bộ máy ảo và kiểm tra mọi class được nạp, điều thường không mong muốn trong môi trường server production.

Spring cung cấp một số implementation `LoadTimeWeaver` cho nhiều môi trường khác nhau, cho phép các instance `ClassTransformer` chỉ được áp dụng cho từng class loader chứ không phải cho từng VM.

Xem [Cấu hình Spring](../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw-spring) trong chương AOP để hiểu thêm về các implementation `LoadTimeWeaver` và cách thiết lập chúng, dù là chung hay được tùy biến cho các nền tảng khác nhau (như Tomcat, JBoss và WebSphere).

Như mô tả trong [Cấu hình Spring](../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw-spring), bạn có thể cấu hình một `LoadTimeWeaver` toàn context bằng annotation `@EnableLoadTimeWeaving` hoặc phần tử XML `context:load-time-weaver`. Một weaver toàn cục như vậy được tự động sử dụng bởi mọi instance `LocalContainerEntityManagerFactoryBean` JPA. Ví dụ sau cho thấy cách ưu tiên để thiết lập một load-time weaver, mang lại khả năng tự động phát hiện nền tảng (ví dụ, class loader có khả năng weaving của Tomcat hoặc JVM agent của Spring) và tự động lan truyền weaver tới mọi bean nhận biết weaver:

```xml
<context:load-time-weaver/>

<bean id="emf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
	...
</bean>
```

Tuy nhiên, nếu cần, bạn có thể chỉ định thủ công một weaver chuyên dụng thông qua property `loadTimeWeaver`, như ví dụ sau:

```xml
<bean id="emf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
	<property name="loadTimeWeaver">
		<bean class="org.springframework.instrument.classloading.ReflectiveLoadTimeWeaver"/>
	</property>
</bean>
```

Bất kể LTW được cấu hình thế nào, bằng kỹ thuật này, các ứng dụng JPA dựa vào instrumentation có thể chạy trên nền tảng đích (ví dụ, Tomcat) mà không cần agent. Điều này đặc biệt quan trọng khi các ứng dụng được host dựa vào các implementation JPA khác nhau, vì các JPA transformer chỉ được áp dụng ở cấp class loader và do đó được cô lập với nhau.

<a id="orm-jpa-setup-multiple"></a>
### Xử lý nhiều persistence unit (Dealing with Multiple Persistence Units)

Với các ứng dụng dựa vào nhiều vị trí persistence unit (ví dụ, được lưu trong nhiều JAR khác nhau trên classpath), Spring cung cấp `PersistenceUnitManager` để đóng vai trò kho trung tâm và tránh quá trình phát hiện persistence unit, vốn có thể tốn kém. Implementation mặc định cho phép chỉ định nhiều vị trí. Các vị trí này được phân tích và sau đó được lấy thông qua tên persistence unit. (Mặc định, classpath được tìm kiếm các file `META-INF/persistence.xml`.) Ví dụ sau cấu hình nhiều vị trí:

```xml
<bean id="pum" class="org.springframework.orm.jpa.persistenceunit.DefaultPersistenceUnitManager">
	<property name="persistenceXmlLocations">
		<list>
			<value>org/springframework/orm/jpa/domain/persistence-multi.xml</value>
			<value>classpath:/my/package/**/custom-persistence.xml</value>
			<value>classpath*:META-INF/persistence.xml</value>
		</list>
	</property>
	<property name="dataSources">
		<map>
			<entry key="localDataSource" value-ref="local-db"/>
			<entry key="remoteDataSource" value-ref="remote-db"/>
		</map>
	</property>
	<!-- if no datasource is specified, use this one -->
	<property name="defaultDataSource" ref="remoteDataSource"/>
</bean>

<bean id="emf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
	<property name="persistenceUnitManager" ref="pum"/>
	<property name="persistenceUnitName" value="myCustomUnit"/>
</bean>
```

Implementation mặc định cho phép tùy biến các instance `PersistenceUnitInfo` (trước khi chúng được đưa cho JPA provider) hoặc theo cách khai báo (thông qua các property của nó, ảnh hưởng tới mọi unit được host) hoặc theo lập trình (thông qua `PersistenceUnitPostProcessor`, cho phép chọn persistence unit). Nếu không có `PersistenceUnitManager` nào được chỉ định, một cái sẽ được tạo và dùng nội bộ bởi `LocalContainerEntityManagerFactoryBean`.

<a id="orm-jpa-setup-background"></a>
### Khởi động nền (Background Bootstrapping)

`LocalContainerEntityManagerFactoryBean` hỗ trợ khởi động nền thông qua property `bootstrapExecutor`, như ví dụ sau:

```xml
<bean id="emf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
	<property name="bootstrapExecutor">
		<bean class="org.springframework.core.task.SimpleAsyncTaskExecutor"/>
	</property>
</bean>
```

Việc khởi động JPA provider thực tế được giao cho executor được chỉ định và sau đó chạy song song với thread khởi động ứng dụng. Proxy `EntityManagerFactory` được phơi bày có thể được tiêm vào các component ứng dụng khác và thậm chí có thể phản hồi việc kiểm tra cấu hình `EntityManagerFactoryInfo`. Tuy nhiên, khi JPA provider thực tế được các component khác truy cập (ví dụ, gọi `createEntityManager`), các lời gọi đó bị chặn cho tới khi việc khởi động nền hoàn tất. Đặc biệt, khi bạn dùng Spring Data JPA, hãy đảm bảo cũng thiết lập khởi động trì hoãn cho các repository của nó.

Kể từ 6.2, việc khởi tạo JPA được bắt buộc hoàn tất trước khi context refresh xong, chờ việc khởi động bất đồng bộ hoàn tất vào lúc đó. Điều này giúp khả năng sẵn sàng của hạ tầng cơ sở dữ liệu được khởi tạo đầy đủ trở nên có thể dự đoán và cho phép logic hậu khởi tạo tùy chỉnh trong các listener `ContextRefreshedEvent`, v.v. Không khuyến nghị đặt việc khởi tạo cơ sở dữ liệu cấp ứng dụng như vậy vào các method `@PostConstruct` hoặc tương tự; tốt hơn nên đặt trong `Lifecycle.start` (nếu áp dụng được) hoặc một listener `ContextRefreshedEvent`.

<a id="orm-jpa-dao"></a>
## Hiện thực DAO dựa trên JPA: `EntityManagerFactory` và `EntityManager` (Implementing DAOs Based on JPA: `EntityManagerFactory` and `EntityManager`)

> **Ghi chú (Note)**
>
> Dù các instance `EntityManagerFactory` là thread-safe, các instance `EntityManager` thì không. `EntityManager` JPA được tiêm vào hoạt động giống một `EntityManager` lấy từ môi trường JNDI của application server, như được định nghĩa bởi đặc tả JPA. Nó ủy quyền mọi lời gọi cho `EntityManager` transactional hiện tại, nếu có. Nếu không, nó quay về dùng một `EntityManager` mới tạo cho mỗi thao tác, thực chất khiến việc dùng nó trở nên thread-safe.

Có thể viết code dựa trên JPA thuần mà không có phụ thuộc Spring nào, bằng cách dùng một `EntityManagerFactory` hoặc `EntityManager` được tiêm vào. Spring có thể hiểu các annotation `@PersistenceUnit` và `@PersistenceContext` ở cả cấp field lẫn cấp method nếu một `PersistenceAnnotationBeanPostProcessor` được bật. Ví dụ sau cho thấy một implementation DAO JPA thuần dùng annotation `@PersistenceUnit`:

**Java**

```java
public class ProductDaoImpl implements ProductDao {

	private EntityManagerFactory emf;

	@PersistenceUnit
	public void setEntityManagerFactory(EntityManagerFactory emf) {
		this.emf = emf;
	}

	public Collection loadProductsByCategory(String category) {
		EntityManager em = this.emf.createEntityManager();
		try {
			Query query = em.createQuery("from Product as p where p.category = ?1");
			query.setParameter(1, category);
			return query.getResultList();
		}
		finally {
			if (em != null) {
				em.close();
			}
		}
	}
}
```

**Kotlin**

```kotlin
class ProductDaoImpl : ProductDao {

	private lateinit var emf: EntityManagerFactory

	@PersistenceUnit
	fun setEntityManagerFactory(emf: EntityManagerFactory) {
		this.emf = emf
	}

	fun loadProductsByCategory(category: String): Collection<*> {
		val em = this.emf.createEntityManager()
		val query = em.createQuery("from Product as p where p.category = ?1");
		query.setParameter(1, category);
		return query.resultList;
	}
}
```

DAO trên không có phụ thuộc vào Spring mà vẫn khớp tốt với một application context của Spring. Hơn nữa, DAO tận dụng annotation để yêu cầu tiêm `EntityManagerFactory` mặc định, như bean definition ví dụ sau cho thấy:

```xml
<beans>

	<!-- bean post-processor for JPA annotations -->
	<bean class="org.springframework.orm.jpa.support.PersistenceAnnotationBeanPostProcessor"/>

	<bean id="myProductDao" class="product.ProductDaoImpl"/>

</beans>
```

Như một cách thay thế cho việc định nghĩa tường minh một `PersistenceAnnotationBeanPostProcessor`, hãy cân nhắc dùng phần tử XML `context:annotation-config` của Spring trong cấu hình application context. Làm vậy sẽ tự động đăng ký mọi post-processor chuẩn của Spring cho cấu hình dựa trên annotation, bao gồm `CommonAnnotationBeanPostProcessor`, v.v.

Xét ví dụ sau:

```xml
<beans>

	<!-- post-processors for all standard config annotations -->
	<context:annotation-config/>

	<bean id="myProductDao" class="product.ProductDaoImpl"/>

</beans>
```

Vấn đề chính của một DAO như vậy là nó luôn tạo một `EntityManager` mới thông qua factory. Bạn có thể tránh điều này bằng cách yêu cầu tiêm một `EntityManager` transactional (còn gọi là "shared EntityManager" vì nó là một proxy dùng chung, thread-safe cho EntityManager transactional thực tế) thay vì factory. Ví dụ sau cho thấy cách làm:

**Java**

```java
public class ProductDaoImpl implements ProductDao {

	@PersistenceContext
	private EntityManager em;

	public Collection loadProductsByCategory(String category) {
		Query query = em.createQuery("from Product as p where p.category = :category");
		query.setParameter("category", category);
		return query.getResultList();
	}
}
```

**Kotlin**

```kotlin
class ProductDaoImpl : ProductDao {

	@PersistenceContext
	private lateinit var em: EntityManager

	fun loadProductsByCategory(category: String): Collection<*> {
		val query = em.createQuery("from Product as p where p.category = :category")
		query.setParameter("category", category)
		return query.resultList
	}
}
```

Annotation `@PersistenceContext` có một thuộc tính tùy chọn tên `type`, mặc định là `PersistenceContextType.TRANSACTION`. Bạn có thể dùng giá trị mặc định này để nhận một proxy `EntityManager` dùng chung. Lựa chọn thay thế, `PersistenceContextType.EXTENDED`, là một chuyện hoàn toàn khác. Điều này dẫn tới một `EntityManager` gọi là extended, không thread-safe và do đó không được dùng trong một component được truy cập đồng thời, như một singleton bean do Spring quản lý. Các instance `EntityManager` extended chỉ nên được dùng trong các component có trạng thái, ví dụ nằm trong một session, với vòng đời của `EntityManager` không gắn với transaction hiện tại mà hoàn toàn do ứng dụng quyết định.

> **Injection cấp method và cấp field (Method- and field-level Injection)**
>
> Bạn có thể áp dụng các annotation chỉ ra dependency injection (như `@PersistenceUnit` và `@PersistenceContext`) trên field hoặc method bên trong một class — do đó có các cụm từ "method-level injection" và "field-level injection". Các annotation cấp field ngắn gọn và dễ dùng hơn, trong khi các annotation cấp method cho phép xử lý thêm dependency được tiêm. Trong cả hai trường hợp, phạm vi truy cập của member (public, protected hoặc private) không quan trọng.
>
> Còn annotation cấp class thì sao?
>
> Trên nền tảng Jakarta EE, chúng được dùng để khai báo dependency chứ không phải để tiêm resource.

`EntityManager` được tiêm vào do Spring quản lý (nhận biết transaction đang diễn ra). Dù implementation DAO mới dùng injection cấp method cho một `EntityManager` thay vì một `EntityManagerFactory`, không cần thay đổi gì trong bean definition nhờ việc dùng annotation.

Ưu điểm chính của phong cách DAO này là nó chỉ phụ thuộc vào Java Persistence API. Không cần import bất kỳ class Spring nào. Hơn nữa, vì các annotation JPA được hiểu, các injection được Spring container áp dụng tự động. Điều này hấp dẫn từ góc độ không xâm lấn và có thể tự nhiên hơn với các lập trình viên JPA.

<a id="orm-jpa-dao-autowired"></a>
### Hiện thực DAO dựa trên `@Autowired` (thường với constructor injection) (Implementing DAOs Based on `@Autowired` (typically with constructor-based injection))

`@PersistenceUnit` và `@PersistenceContext` chỉ có thể được khai báo trên method và field. Vậy còn việc cung cấp resource JPA qua constructor và các điểm injection `@Autowired` khác thì sao?

`EntityManagerFactory` có thể dễ dàng được tiêm qua constructor và các field/method `@Autowired` miễn là đích được định nghĩa như một bean, ví dụ thông qua `LocalContainerEntityManagerFactoryBean`. Điểm injection khớp nguyên vẹn với định nghĩa `EntityManagerFactory` gốc theo kiểu.

Tuy nhiên, một tham chiếu `EntityManager` dùng chung kiểu `@PersistenceContext` không có sẵn cho dependency injection thông thường. Để nó có sẵn cho việc khớp theo kiểu như `@Autowired` yêu cầu, hãy cân nhắc định nghĩa một `SharedEntityManagerBean` đi kèm với định nghĩa `EntityManagerFactory` của bạn:

```xml
<bean id="emf" class="org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean">
	...
</bean>

<bean id="em" class="org.springframework.orm.jpa.support.SharedEntityManagerBean">
	<property name="entityManagerFactory" ref="emf"/>
</bean>
```

Ngoài ra, bạn có thể định nghĩa một method `@Bean` dựa trên `SharedEntityManagerCreator`:

```java
@Bean("em")
public static EntityManager sharedEntityManager(EntityManagerFactory emf) {
	return SharedEntityManagerCreator.createSharedEntityManager(emf);
}
```

Trong trường hợp có nhiều persistence unit, mỗi định nghĩa `EntityManagerFactory` cần đi kèm một bean definition `EntityManager` tương ứng, lý tưởng là với các qualifier khớp với định nghĩa `EntityManagerFactory` riêng biệt để phân biệt các persistence unit thông qua `@Autowired @Qualifier("…")`.

<a id="orm-jpa-tx"></a>
## Transaction JPA do Spring điều khiển (Spring-driven JPA Transactions)

> **Ghi chú (Note)**
>
> Chúng tôi đặc biệt khuyến khích bạn đọc [Quản lý Transaction khai báo](../1%20-%20Transaction%20Management/4%20-%20Declarative%20Transaction%20Management/0%20-%20Declarative%20Transaction%20Management.md), nếu bạn chưa đọc, để có cái nhìn chi tiết hơn về hỗ trợ transaction khai báo của Spring.

Chiến lược được khuyến nghị cho JPA là transaction cục bộ thông qua hỗ trợ transaction gốc của JPA. `JpaTransactionManager` của Spring cung cấp nhiều khả năng quen thuộc từ transaction JDBC cục bộ (như mức isolation riêng cho transaction và tối ưu read-only ở cấp resource) trên bất kỳ connection pool JDBC thông thường nào, mà không cần một JTA transaction coordinator và các resource có khả năng XA.

Spring JPA cũng cho phép một `JpaTransactionManager` đã cấu hình phơi bày một transaction JPA cho code truy cập JDBC truy cập cùng `DataSource`, miễn là `JpaDialect` được đăng ký hỗ trợ việc lấy `Connection` JDBC bên dưới. Spring cung cấp dialect cho các implementation JPA EclipseLink và Hibernate. Xem [mục tiếp theo](#orm-jpa-dialect) để biết chi tiết về `JpaDialect`.

Để lấy trễ các connection resource thực tế theo kiểu JTA, Spring cung cấp một class proxy `DataSource` tương ứng cho connection pool đích: xem [`LazyConnectionDataSourceProxy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/LazyConnectionDataSourceProxy.html). Điều này đặc biệt hữu ích cho các transaction read-only của JPA, vốn thường có thể được xử lý từ cache cục bộ thay vì truy cập cơ sở dữ liệu.

<a id="orm-jpa-dialect"></a>
## Tìm hiểu `JpaDialect` và `JpaVendorAdapter` (Understanding `JpaDialect` and `JpaVendorAdapter`)

Như một tính năng nâng cao, `JpaTransactionManager` và các subclass của `AbstractEntityManagerFactoryBean` cho phép truyền một `JpaDialect` tùy chỉnh vào bean property `jpaDialect`. Một implementation `JpaDialect` có thể bật các tính năng nâng cao sau được Spring hỗ trợ, thường theo cách đặc thù của nhà cung cấp:

* Áp dụng ngữ nghĩa transaction cụ thể (như mức isolation tùy chỉnh hoặc timeout transaction)
* Lấy `Connection` JDBC transactional (để phơi bày cho các DAO dựa trên JDBC)
* Chuyển đổi nâng cao `PersistenceException` sang `DataAccessException` của Spring

Điều này đặc biệt có giá trị cho ngữ nghĩa transaction đặc biệt và cho việc chuyển đổi exception nâng cao. Implementation mặc định (`DefaultJpaDialect`) không cung cấp khả năng đặc biệt nào và, nếu cần các tính năng liệt kê ở trên, bạn phải chỉ định dialect thích hợp.

> **Mẹo (Tip)**
>
> Là một tiện ích thích ứng provider thậm chí rộng hơn, chủ yếu cho thiết lập `LocalContainerEntityManagerFactoryBean` đầy đủ tính năng của Spring, `JpaVendorAdapter` kết hợp các khả năng của `JpaDialect` với các giá trị mặc định đặc thù của provider khác. Chỉ định một `HibernateJpaVendorAdapter` hoặc `EclipseLinkJpaVendorAdapter` là cách tiện lợi nhất để tự động cấu hình một thiết lập `EntityManagerFactory` cho Hibernate hoặc EclipseLink tương ứng. Lưu ý rằng các provider adapter đó chủ yếu được thiết kế để dùng với quản lý transaction do Spring điều khiển (tức là để dùng với `JpaTransactionManager`).

Xem javadoc [`JpaDialect`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/orm/jpa/JpaDialect.html) và [`JpaVendorAdapter`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/orm/jpa/JpaVendorAdapter.html) để biết thêm chi tiết về các thao tác của nó và cách chúng được dùng trong hỗ trợ JPA của Spring.

<a id="orm-jpa-jta"></a>
## Thiết lập JPA với quản lý transaction JTA (Setting up JPA with JTA Transaction Management)

Như một lựa chọn thay thế cho `JpaTransactionManager`, Spring cũng cho phép điều phối transaction đa resource thông qua JTA, hoặc trong môi trường Jakarta EE hoặc với một transaction coordinator độc lập, như Atomikos. Ngoài việc chọn `JtaTransactionManager` của Spring thay vì `JpaTransactionManager`, bạn cần thực hiện thêm vài bước:

* Các connection pool JDBC bên dưới cần có khả năng XA và được tích hợp với transaction coordinator của bạn. Điều này thường đơn giản trong môi trường Jakarta EE, phơi bày một loại `DataSource` khác thông qua JNDI. Xem tài liệu application server của bạn để biết chi tiết. Tương tự, một transaction coordinator độc lập thường đi kèm các biến thể `DataSource` đặc biệt tích hợp XA. Một lần nữa, hãy xem tài liệu của nó.
* Thiết lập `EntityManagerFactory` JPA cần được cấu hình cho JTA. Điều này đặc thù cho provider, thường thông qua các property đặc biệt được chỉ định dưới dạng `jpaProperties` trên `LocalContainerEntityManagerFactoryBean`. Trong trường hợp Hibernate, các property này thậm chí đặc thù theo phiên bản. Xem tài liệu Hibernate để biết chi tiết.
* `HibernateJpaVendorAdapter` của Spring áp đặt một số giá trị mặc định hướng Spring, như chế độ giải phóng connection `on-close`, khớp với mặc định riêng của Hibernate trong Hibernate 5.0 nhưng không còn khớp trong Hibernate 5.1+. Với thiết lập JTA, hãy đảm bảo khai báo kiểu transaction của persistence unit là "JTA". Ngoài ra, đặt property `hibernate.connection.handling_mode` của Hibernate 5.2 thành `DELAYED_ACQUISITION_AND_RELEASE_AFTER_STATEMENT` để khôi phục mặc định riêng của Hibernate. Xem [Cảnh báo giả từ application server với Hibernate](3%20-%20Hibernate.md#orm-hibernate-invalid-jdbc-access-error) để biết các ghi chú liên quan.
* Ngoài ra, hãy cân nhắc lấy `EntityManagerFactory` từ chính application server (tức là thông qua tra cứu JNDI thay vì một `LocalContainerEntityManagerFactoryBean` khai báo cục bộ). Một `EntityManagerFactory` do server cung cấp có thể đòi hỏi các định nghĩa đặc biệt trong cấu hình server (khiến việc triển khai kém khả chuyển hơn) nhưng được thiết lập cho môi trường JTA của server.

<a id="orm-jpa-hibernate"></a>
## Thiết lập Hibernate gốc và transaction Hibernate gốc cho tương tác JPA (Native Hibernate Setup and Native Hibernate Transactions for JPA Interaction)

Một thiết lập `LocalSessionFactoryBean` gốc kết hợp với `HibernateTransactionManager` cho phép tương tác với `@PersistenceContext` và code truy cập JPA khác. Một `SessionFactory` Hibernate giờ implement gốc interface `EntityManagerFactory` của JPA và một handle `Session` Hibernate về bản chất là một `EntityManager` JPA. Các tiện ích hỗ trợ JPA của Spring tự động phát hiện các session Hibernate gốc.

Do đó, thiết lập Hibernate gốc như vậy có thể thay thế cho tổ hợp `LocalContainerEntityManagerFactoryBean` và `JpaTransactionManager` JPA chuẩn trong nhiều kịch bản, cho phép tương tác với `SessionFactory.getCurrentSession()` (và cả `HibernateTemplate`) bên cạnh `@PersistenceContext EntityManager` trong cùng một transaction cục bộ. Thiết lập như vậy cũng mang lại tích hợp Hibernate mạnh hơn và linh hoạt cấu hình hơn, vì nó không bị ràng buộc bởi các hợp đồng khởi động của JPA.

Bạn không cần cấu hình `HibernateJpaVendorAdapter` trong kịch bản như vậy, vì thiết lập Hibernate gốc của Spring cung cấp thậm chí nhiều tính năng hơn (ví dụ, thiết lập Hibernate Integrator tùy chỉnh, tích hợp bean container của Hibernate 5.3, và tối ưu mạnh hơn cho transaction read-only). Cuối cùng nhưng không kém phần quan trọng, bạn cũng có thể biểu diễn thiết lập Hibernate gốc thông qua `LocalSessionFactoryBuilder`, tích hợp liền mạch với cấu hình kiểu `@Bean` (không liên quan tới `FactoryBean`).

> **Ghi chú (Note)**
>
> `LocalSessionFactoryBean` và `LocalSessionFactoryBuilder` hỗ trợ khởi động nền, giống như `LocalContainerEntityManagerFactoryBean` của JPA. Xem [Khởi động nền](#orm-jpa-setup-background) để có phần giới thiệu.
>
> Trên `LocalSessionFactoryBean`, điều này có sẵn thông qua property `bootstrapExecutor`. Trên `LocalSessionFactoryBuilder` theo lập trình, một method `buildSessionFactory` overload nhận một đối số bootstrap executor.
