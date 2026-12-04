# Hibernate

> Nguồn: [Hibernate](https://docs.spring.io/spring-framework/reference/data-access/orm/hibernate.html) (Spring Framework 7.1.0)

Chúng ta bắt đầu với [Hibernate](https://hibernate.org/) trong môi trường Spring, dùng nó để minh họa cách tiếp cận mà Spring áp dụng để tích hợp các OR mapper. Mục này trình bày chi tiết nhiều vấn đề và cho thấy các biến thể khác nhau của việc hiện thực DAO và phân định transaction. Hầu hết các mẫu này có thể được chuyển trực tiếp sang mọi công cụ ORM được hỗ trợ khác. Các mục sau trong chương này sẽ trình bày các công nghệ ORM khác và đưa ra các ví dụ ngắn gọn.

> **Ghi chú (Note)**
>
> Kể từ Spring Framework 7.0, Spring yêu cầu Hibernate ORM 7.x cho `HibernateJpaVendorAdapter` của Spring.
>
> Package `org.springframework.orm.jpa.hibernate` thay thế cho `orm.hibernate5` trước đây: giờ dùng với Hibernate ORM 7.x, tích hợp chặt chẽ với `HibernateJpaVendorAdapter` cũng như hỗ trợ phong cách `SessionFactory.getCurrentSession()` gốc của Hibernate.

<a id="orm-session-factory-setup"></a>
## Thiết lập `SessionFactory` trong Spring Container (`SessionFactory` Setup in a Spring Container)

Để tránh ràng buộc các object ứng dụng với việc tra cứu resource hard-code, bạn có thể định nghĩa các resource (như một `DataSource` JDBC hoặc một `SessionFactory` Hibernate) dưới dạng bean trong Spring container. Các object ứng dụng cần truy cập resource nhận tham chiếu tới các instance được định nghĩa sẵn đó thông qua tham chiếu bean, như minh họa trong định nghĩa DAO ở [mục tiếp theo](#orm-hibernate-straight).

Đoạn trích sau từ một định nghĩa XML application context cho thấy cách thiết lập một `DataSource` JDBC và một `SessionFactory` Hibernate dựa trên nó:

```xml
<beans>

	<bean id="myDataSource" class="org.apache.commons.dbcp.BasicDataSource" destroy-method="close">
		<property name="driverClassName" value="org.hsqldb.jdbcDriver"/>
		<property name="url" value="jdbc:hsqldb:hsql://localhost:9001"/>
		<property name="username" value="sa"/>
		<property name="password" value=""/>
	</bean>

	<bean id="mySessionFactory" class="org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean">
		<property name="dataSource" ref="myDataSource"/>
		<property name="mappingResources">
			<list>
				<value>product.hbm.xml</value>
			</list>
		</property>
		<property name="hibernateProperties">
			<value>
				hibernate.dialect=org.hibernate.dialect.HSQLDialect
			</value>
		</property>
	</bean>

</beans>
```

Chuyển từ một `BasicDataSource` Jakarta Commons DBCP cục bộ sang một `DataSource` được định vị qua JNDI (thường do application server quản lý) chỉ là vấn đề cấu hình, như ví dụ sau:

```xml
<beans>
	<jee:jndi-lookup id="myDataSource" jndi-name="java:comp/env/jdbc/myds"/>
</beans>
```

Bạn cũng có thể truy cập một `SessionFactory` được định vị qua JNDI, dùng `JndiObjectFactoryBean` / `<jee:jndi-lookup>` của Spring để lấy và phơi bày nó. Tuy nhiên, điều đó thường không phổ biến bên ngoài ngữ cảnh EJB.

> **Ghi chú (Note)**
>
> Spring cũng cung cấp một biến thể `LocalSessionFactoryBuilder`, tích hợp liền mạch với cấu hình kiểu `@Bean` và thiết lập theo lập trình (không liên quan tới `FactoryBean`).
>
> Cả `LocalSessionFactoryBean` lẫn `LocalSessionFactoryBuilder` đều hỗ trợ khởi động nền (background bootstrapping), với việc khởi tạo Hibernate chạy song song với thread khởi động ứng dụng trên một bootstrap executor cho trước (như một `SimpleAsyncTaskExecutor`). Trên `LocalSessionFactoryBean`, điều này có sẵn qua property `bootstrapExecutor`. Trên `LocalSessionFactoryBuilder` theo lập trình, có một method `buildSessionFactory` overload nhận một đối số bootstrap executor.
>
> Một thiết lập Hibernate gốc như vậy cũng có thể phơi bày một `EntityManagerFactory` JPA cho tương tác JPA chuẩn bên cạnh truy cập Hibernate gốc. Xem [Thiết lập Hibernate gốc cho JPA](4%20-%20JPA.md#orm-jpa-hibernate) để biết chi tiết.

<a id="orm-hibernate-straight"></a>
## Hiện thực DAO dựa trên API Hibernate thuần (Implementing DAOs Based on the Plain Hibernate API)

Hibernate có một tính năng gọi là contextual session, trong đó chính Hibernate quản lý một `Session` hiện tại cho mỗi transaction. Điều này gần tương đương với việc Spring đồng bộ một `Session` Hibernate cho mỗi transaction. Một implementation DAO tương ứng giống ví dụ sau, dựa trên API Hibernate thuần:

**Java**

```java
public class ProductDaoImpl implements ProductDao {

	private SessionFactory sessionFactory;

	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	public Collection loadProductsByCategory(String category) {
		return this.sessionFactory.getCurrentSession()
				.createQuery("from test.Product product where product.category=?")
				.setParameter(0, category)
				.list();
	}
}
```

**Kotlin**

```kotlin
class ProductDaoImpl(private val sessionFactory: SessionFactory) : ProductDao {

	fun loadProductsByCategory(category: String): Collection<*> {
		return sessionFactory.currentSession
				.createQuery("from test.Product product where product.category=?")
				.setParameter(0, category)
				.list()
	}
}
```

Phong cách này tương tự với tài liệu tham khảo và các ví dụ của Hibernate, ngoại trừ việc giữ `SessionFactory` trong một biến instance. Chúng tôi đặc biệt khuyến nghị thiết lập dựa trên instance như vậy thay vì class `HibernateUtil` `static` kiểu cũ từ ứng dụng mẫu CaveatEmptor của Hibernate. (Nói chung, đừng giữ bất kỳ resource nào trong biến `static` trừ khi thực sự cần thiết.)

Ví dụ DAO trên theo mẫu dependency injection. Nó khớp tốt với một Spring IoC container, giống như khi được viết dựa trên `HibernateTemplate` của Spring. Bạn cũng có thể thiết lập DAO như vậy bằng Java thuần (ví dụ, trong unit test). Để làm vậy, khởi tạo nó và gọi `setSessionFactory(..)` với tham chiếu factory mong muốn. Dưới dạng một bean definition của Spring, DAO sẽ giống như sau:

```xml
<beans>

	<bean id="myProductDao" class="product.ProductDaoImpl">
		<property name="sessionFactory" ref="mySessionFactory"/>
	</bean>

</beans>
```

Ưu điểm chính của phong cách DAO này là nó chỉ phụ thuộc vào API Hibernate. Không cần import bất kỳ class Spring nào. Điều này hấp dẫn từ góc độ không xâm lấn và có thể tự nhiên hơn với các lập trình viên Hibernate.

Tuy nhiên, DAO ném `HibernateException` thuần (là unchecked, nên không phải khai báo hay bắt), nghĩa là bên gọi chỉ có thể coi exception là lỗi nghiêm trọng nói chung — trừ khi họ muốn phụ thuộc vào cây phân cấp exception riêng của Hibernate. Không thể bắt các nguyên nhân cụ thể (như lỗi optimistic locking) mà không ràng buộc bên gọi với chiến lược hiện thực. Sự đánh đổi này có thể chấp nhận được với các ứng dụng dựa mạnh vào Hibernate, không cần xử lý exception đặc biệt nào, hoặc cả hai.

May mắn là `LocalSessionFactoryBean` của Spring hỗ trợ method `SessionFactory.getCurrentSession()` của Hibernate cho mọi chiến lược transaction của Spring, trả về `Session` transactional hiện tại do Spring quản lý, kể cả với `HibernateTransactionManager`. Hành vi chuẩn của method đó vẫn là trả về `Session` hiện tại gắn với transaction JTA đang diễn ra, nếu có. Hành vi này áp dụng bất kể bạn dùng `JtaTransactionManager` của Spring, transaction do EJB container quản lý (CMT), hay JTA.

Tóm lại, bạn có thể hiện thực DAO dựa trên API Hibernate thuần mà vẫn có thể tham gia vào các transaction do Spring quản lý.

<a id="orm-hibernate-tx-declarative"></a>
## Phân định transaction khai báo (Declarative Transaction Demarcation)

Chúng tôi khuyến nghị bạn dùng hỗ trợ transaction khai báo của Spring, cho phép bạn thay thế các lời gọi API phân định transaction tường minh trong code Java bằng một AOP transaction interceptor. Bạn có thể cấu hình transaction interceptor này trong Spring container bằng annotation Java hoặc XML. Khả năng transaction khai báo này giúp bạn giữ business service không có code phân định transaction lặp đi lặp lại và tập trung vào việc thêm business logic, vốn là giá trị thực sự của ứng dụng.

> **Ghi chú (Note)**
>
> Trước khi tiếp tục, chúng tôi đặc biệt khuyến khích bạn đọc [Quản lý Transaction khai báo](../1%20-%20Transaction%20Management/4%20-%20Declarative%20Transaction%20Management/0%20-%20Declarative%20Transaction%20Management.md) nếu bạn chưa đọc.

Bạn có thể chú thích tầng service bằng các annotation `@Transactional` và chỉ thị Spring container tìm các annotation này và cung cấp ngữ nghĩa transaction cho các method được chú thích. Ví dụ sau cho thấy cách làm:

**Java**

```java
public class ProductServiceImpl implements ProductService {

	private ProductDao productDao;

	public void setProductDao(ProductDao productDao) {
		this.productDao = productDao;
	}

	@Transactional
	public void increasePriceOfAllProductsInCategory(final String category) {
		List productsToChange = this.productDao.loadProductsByCategory(category);
		// ...
	}

	@Transactional(readOnly = true)
	public List<Product> findAllProducts() {
		return this.productDao.findAllProducts();
	}
}
```

**Kotlin**

```kotlin
class ProductServiceImpl(private val productDao: ProductDao) : ProductService {

	@Transactional
	fun increasePriceOfAllProductsInCategory(category: String) {
		val productsToChange = productDao.loadProductsByCategory(category)
		// ...
	}

	@Transactional(readOnly = true)
	fun findAllProducts() = productDao.findAllProducts()
}
```

Trong container, bạn cần thiết lập implementation `PlatformTransactionManager` (dưới dạng bean) và một mục `<tx:annotation-driven/>`, chọn tham gia xử lý `@Transactional` lúc runtime. Ví dụ sau cho thấy cách làm:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xmlns:tx="http://www.springframework.org/schema/tx"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/tx
		https://www.springframework.org/schema/tx/spring-tx.xsd
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- SessionFactory, DataSource, etc. omitted -->

	<bean id="transactionManager"
			class="org.springframework.orm.jpa.hibernate.HibernateTransactionManager">
		<property name="sessionFactory" ref="sessionFactory"/>
	</bean>

	<tx:annotation-driven/>

	<bean id="myProductService" class="product.SimpleProductService">
		<property name="productDao" ref="myProductDao"/>
	</bean>

</beans>
```

<a id="orm-hibernate-tx-programmatic"></a>
## Phân định transaction theo lập trình (Programmatic Transaction Demarcation)

Bạn có thể phân định transaction ở tầng cao hơn của ứng dụng, bên trên các data access service tầng thấp hơn trải qua bất kỳ số lượng thao tác nào. Cũng không có hạn chế nào đối với implementation của business service bao quanh. Nó chỉ cần một `PlatformTransactionManager` của Spring. Một lần nữa, cái sau có thể đến từ bất cứ đâu, nhưng tốt nhất là dưới dạng tham chiếu bean thông qua method `setTransactionManager(..)`. Ngoài ra, `productDAO` nên được đặt bởi một method `setProductDao(..)`. Cặp đoạn code sau cho thấy định nghĩa một transaction manager và một business service trong application context của Spring cùng một ví dụ hiện thực method nghiệp vụ:

```xml
<beans>

	<bean id="myTxManager" class="org.springframework.orm.jpa.hibernate.HibernateTransactionManager">
		<property name="sessionFactory" ref="mySessionFactory"/>
	</bean>

	<bean id="myProductService" class="product.ProductServiceImpl">
		<property name="transactionManager" ref="myTxManager"/>
		<property name="productDao" ref="myProductDao"/>
	</bean>

</beans>
```

**Java**

```java
public class ProductServiceImpl implements ProductService {

	private TransactionTemplate transactionTemplate;
	private ProductDao productDao;

	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	public void setProductDao(ProductDao productDao) {
		this.productDao = productDao;
	}

	public void increasePriceOfAllProductsInCategory(final String category) {
		this.transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			public void doInTransactionWithoutResult(TransactionStatus status) {
				List productsToChange = this.productDao.loadProductsByCategory(category);
				// do the price increase...
			}
		});
	}
}
```

**Kotlin**

```kotlin
class ProductServiceImpl(transactionManager: PlatformTransactionManager,
						private val productDao: ProductDao) : ProductService {

	private val transactionTemplate = TransactionTemplate(transactionManager)

	fun increasePriceOfAllProductsInCategory(category: String) {
		transactionTemplate.execute {
			val productsToChange = productDao.loadProductsByCategory(category)
			// do the price increase...
		}
	}
}
```

`TransactionInterceptor` của Spring cho phép ném bất kỳ checked application exception nào cùng code callback, trong khi `TransactionTemplate` bị giới hạn ở các unchecked exception bên trong callback. `TransactionTemplate` kích hoạt rollback trong trường hợp có unchecked application exception hoặc nếu transaction bị ứng dụng đánh dấu rollback-only (bằng cách đặt `TransactionStatus`). Mặc định, `TransactionInterceptor` hoạt động theo cùng cách nhưng cho phép cấu hình chính sách rollback theo từng method.

<a id="orm-hibernate-tx-strategies"></a>
## Các chiến lược quản lý transaction (Transaction Management Strategies)

Cả `TransactionTemplate` lẫn `TransactionInterceptor` đều ủy quyền việc xử lý transaction thực sự cho một instance `PlatformTransactionManager` (có thể là một `HibernateTransactionManager` (cho một `SessionFactory` Hibernate duy nhất) bằng cách dùng một `Session` `ThreadLocal` bên dưới) hoặc một `JtaTransactionManager` (ủy quyền cho hệ thống con JTA của container) cho các ứng dụng Hibernate. Bạn thậm chí có thể dùng một implementation `PlatformTransactionManager` tùy chỉnh. Chuyển từ quản lý transaction Hibernate gốc sang JTA (như khi gặp yêu cầu transaction phân tán cho một số triển khai nhất định của ứng dụng) chỉ là vấn đề cấu hình. Bạn có thể thay transaction manager Hibernate bằng implementation transaction JTA của Spring. Cả code phân định transaction lẫn code truy cập dữ liệu đều hoạt động mà không cần thay đổi, vì chúng dùng các API quản lý transaction chung.

Với transaction phân tán qua nhiều session factory Hibernate, bạn có thể kết hợp `JtaTransactionManager` làm chiến lược transaction với nhiều định nghĩa `LocalSessionFactoryBean`. Mỗi DAO sau đó nhận một tham chiếu `SessionFactory` cụ thể được truyền vào bean property tương ứng. Nếu mọi data source JDBC bên dưới đều là data source transactional của container, một business service có thể phân định transaction qua bất kỳ số lượng DAO và session factory nào mà không cần lưu ý đặc biệt, miễn là nó dùng `JtaTransactionManager` làm chiến lược.

Cả `HibernateTransactionManager` lẫn `JtaTransactionManager` đều cho phép xử lý cache cấp JVM đúng đắn với Hibernate, mà không cần tra cứu transaction manager đặc thù của container hay một JCA connector (nếu bạn không dùng EJB để khởi tạo transaction).

`HibernateTransactionManager` có thể xuất `Connection` JDBC của Hibernate cho code truy cập JDBC thuần với một `DataSource` cụ thể. Khả năng này cho phép phân định transaction cấp cao với truy cập dữ liệu Hibernate và JDBC trộn lẫn hoàn toàn không cần JTA, miễn là bạn chỉ truy cập một cơ sở dữ liệu. `HibernateTransactionManager` tự động phơi bày transaction Hibernate như một transaction JDBC nếu bạn đã thiết lập `SessionFactory` được truyền vào với một `DataSource` thông qua property `dataSource` của class `LocalSessionFactoryBean`. Ngoài ra, bạn có thể chỉ định tường minh `DataSource` mà các transaction được cho là phơi bày thông qua property `dataSource` của class `HibernateTransactionManager`.

Để lấy trễ (lazy) các connection resource thực tế theo kiểu JTA, Spring cung cấp một class proxy `DataSource` tương ứng cho connection pool đích: xem [`LazyConnectionDataSourceProxy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/LazyConnectionDataSourceProxy.html). Điều này đặc biệt hữu ích cho các transaction read-only của Hibernate, vốn thường có thể được xử lý từ cache cục bộ thay vì truy cập cơ sở dữ liệu.

<a id="orm-hibernate-resources"></a>
## So sánh resource do container quản lý và resource định nghĩa cục bộ (Comparing Container-managed and Locally Defined Resources)

Bạn có thể chuyển đổi giữa một `SessionFactory` JNDI do container quản lý và một cái được định nghĩa cục bộ mà không phải thay đổi một dòng code ứng dụng nào. Giữ các định nghĩa resource trong container hay cục bộ trong ứng dụng chủ yếu là vấn đề chiến lược transaction bạn dùng. So với một `SessionFactory` cục bộ do Spring định nghĩa, một `SessionFactory` JNDI được đăng ký thủ công không mang lại lợi ích nào. Triển khai một `SessionFactory` thông qua JCA connector của Hibernate mang lại giá trị bổ sung là tham gia vào hạ tầng quản lý của server Jakarta EE, nhưng không thêm giá trị thực sự nào ngoài điều đó.

Hỗ trợ transaction của Spring không bị ràng buộc với container. Khi được cấu hình với bất kỳ chiến lược nào khác JTA, hỗ trợ transaction cũng hoạt động trong môi trường độc lập hoặc môi trường test. Đặc biệt trong trường hợp điển hình là transaction trên một cơ sở dữ liệu, hỗ trợ transaction cục bộ một resource của Spring là một lựa chọn thay thế gọn nhẹ và mạnh mẽ cho JTA. Khi bạn dùng các EJB stateless session bean cục bộ để điều khiển transaction, bạn phụ thuộc cả vào một EJB container lẫn JTA, ngay cả khi bạn chỉ truy cập một cơ sở dữ liệu và chỉ dùng stateless session bean để cung cấp transaction khai báo thông qua transaction do container quản lý. Dùng JTA trực tiếp theo lập trình cũng đòi hỏi môi trường Jakarta EE.

Các transaction do Spring điều khiển có thể hoạt động tốt với một `SessionFactory` Hibernate được định nghĩa cục bộ như với một `DataSource` JDBC cục bộ, miễn là chúng truy cập một cơ sở dữ liệu duy nhất. Vì vậy, bạn chỉ cần dùng chiến lược transaction JTA của Spring khi có yêu cầu transaction phân tán. Một JCA connector đòi hỏi các bước triển khai đặc thù của container, và (hiển nhiên) trước hết là hỗ trợ JCA. Cấu hình này đòi hỏi nhiều công sức hơn việc triển khai một ứng dụng web đơn giản với các định nghĩa resource cục bộ và transaction do Spring điều khiển.

Xét mọi khía cạnh, nếu bạn không dùng EJB, hãy gắn với thiết lập `SessionFactory` cục bộ và `HibernateTransactionManager` hoặc `JtaTransactionManager` của Spring. Bạn nhận được mọi lợi ích, bao gồm cache cấp JVM có transaction đúng đắn và transaction phân tán, mà không có sự bất tiện của việc triển khai lên container. Đăng ký JNDI một `SessionFactory` Hibernate thông qua JCA connector chỉ mang lại giá trị khi được dùng kết hợp với EJB.

<a id="orm-hibernate-invalid-jdbc-access-error"></a>
## Cảnh báo giả từ application server với Hibernate (Spurious Application Server Warnings with Hibernate)

Trong một số môi trường JTA với các implementation `XADataSource` rất nghiêm ngặt (hiện là một số phiên bản WebLogic Server và WebSphere), khi Hibernate được cấu hình mà không quan tâm tới JTA transaction manager của môi trường đó, các cảnh báo hoặc exception giả có thể xuất hiện trong log của application server. Các cảnh báo hoặc exception này cho biết connection đang được truy cập không còn hợp lệ hoặc truy cập JDBC không còn hợp lệ, có thể vì transaction không còn hoạt động. Ví dụ, đây là một exception thực tế từ WebLogic:

```
java.sql.SQLException: The transaction is no longer active - status: 'Committed'. No
further JDBC access is allowed within this transaction.
```

Một vấn đề phổ biến khác là rò rỉ connection sau các transaction JTA, với các session Hibernate (và có thể cả các connection JDBC bên dưới) không được đóng đúng cách.

Bạn có thể giải quyết các vấn đề như vậy bằng cách cho Hibernate biết về JTA transaction manager, mà nó đồng bộ với (cùng với Spring). Bạn có hai lựa chọn để làm điều này:

* Truyền bean `JtaTransactionManager` của Spring vào thiết lập Hibernate. Cách dễ nhất là một tham chiếu bean vào property `jtaTransactionManager` cho bean `LocalSessionFactoryBean` của bạn (xem [Thiết lập transaction Hibernate](../1%20-%20Transaction%20Management/2%20-%20Understanding%20the%20Spring%20Framework%20Transaction%20Abstraction.md#transaction-strategies-hibernate)). Spring sau đó cung cấp các chiến lược JTA tương ứng cho Hibernate.
* Bạn cũng có thể cấu hình tường minh các property liên quan tới JTA của Hibernate, cụ thể là "hibernate.transaction.coordinator_class", "hibernate.connection.handling_mode" và có thể cả "hibernate.transaction.jta.platform" trong "hibernateProperties" trên `LocalSessionFactoryBean` (xem hướng dẫn của Hibernate để biết chi tiết về các property đó).

Phần còn lại của mục này mô tả chuỗi sự kiện xảy ra khi Hibernate có và không biết về JTA `PlatformTransactionManager`.

Khi Hibernate không được cấu hình để biết về JTA transaction manager, các sự kiện sau xảy ra khi một transaction JTA commit:

* Transaction JTA commit.
* `JtaTransactionManager` của Spring được đồng bộ với transaction JTA, nên nó được JTA transaction manager gọi lại thông qua callback `afterCompletion`.
* Trong số các hoạt động khác, sự đồng bộ này có thể kích hoạt một callback từ Spring tới Hibernate, thông qua callback `afterTransactionCompletion` của Hibernate (dùng để xóa cache Hibernate), tiếp theo là một lời gọi `close()` tường minh trên session Hibernate, khiến Hibernate cố `close()` Connection JDBC.
* Trong một số môi trường, lời gọi `Connection.close()` này sau đó kích hoạt cảnh báo hoặc lỗi, vì application server không còn coi `Connection` là có thể dùng được, do transaction đã được commit.

Khi Hibernate được cấu hình để biết về JTA transaction manager, các sự kiện sau xảy ra khi một transaction JTA commit:

* Transaction JTA sẵn sàng commit.
* `JtaTransactionManager` của Spring được đồng bộ với transaction JTA, nên transaction được JTA transaction manager gọi lại thông qua callback `beforeCompletion`.
* Spring biết rằng chính Hibernate được đồng bộ với transaction JTA và hành xử khác với kịch bản trước. Cụ thể, nó căn chỉnh theo việc quản lý resource transactional của Hibernate.
* Transaction JTA commit.
* Hibernate được đồng bộ với transaction JTA, nên transaction được JTA transaction manager gọi lại thông qua callback `afterCompletion` và có thể xóa cache của nó đúng cách.
