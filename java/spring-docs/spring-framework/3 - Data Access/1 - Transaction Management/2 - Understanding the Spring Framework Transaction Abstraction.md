# Hiểu abstraction Transaction của Spring Framework (Understanding the Spring Framework Transaction Abstraction)

> Nguồn: [Understanding the Spring Framework Transaction Abstraction](https://docs.spring.io/spring-framework/reference/data-access/transaction/strategies.html) (Spring Framework 7.1.0)

Chìa khóa của abstraction transaction trong Spring là khái niệm chiến lược transaction (transaction strategy). Một chiến lược transaction được định nghĩa bởi một `TransactionManager`, cụ thể là interface `org.springframework.transaction.PlatformTransactionManager` cho quản lý transaction dạng imperative và interface `org.springframework.transaction.ReactiveTransactionManager` cho quản lý transaction dạng reactive. Listing sau cho thấy định nghĩa của API `PlatformTransactionManager`:

```java
public interface PlatformTransactionManager extends TransactionManager {

	TransactionStatus getTransaction(TransactionDefinition definition) throws TransactionException;

	void commit(TransactionStatus status) throws TransactionException;

	void rollback(TransactionStatus status) throws TransactionException;
}
```

Đây chủ yếu là một service provider interface (SPI), dù bạn có thể dùng nó [bằng lập trình](5%20-%20Programmatic%20Transaction%20Management.md#transaction-programmatic-ptm) từ code ứng dụng. Vì `PlatformTransactionManager` là một interface, nó có thể dễ dàng được mock hoặc stub khi cần. Nó không gắn với một chiến lược tra cứu nào, như JNDI. Các implementation `PlatformTransactionManager` được định nghĩa như mọi object (hoặc bean) khác trong IoC container của Spring Framework. Chỉ riêng lợi ích này đã khiến transaction của Spring Framework trở thành một abstraction đáng giá, ngay cả khi bạn làm việc với JTA. Bạn có thể test code có transaction dễ dàng hơn nhiều so với khi nó dùng JTA trực tiếp.

Một lần nữa, theo triết lý của Spring, `TransactionException` có thể bị ném bởi bất kỳ method nào của interface `PlatformTransactionManager` là unchecked (tức là nó kế thừa class `java.lang.RuntimeException`). Lỗi hạ tầng transaction hầu như luôn là lỗi nghiêm trọng không thể phục hồi. Trong những trường hợp hiếm hoi mà code ứng dụng thực sự có thể phục hồi từ một lỗi transaction, lập trình viên vẫn có thể chọn bắt và xử lý `TransactionException`. Điểm nổi bật là lập trình viên không bị buộc phải làm vậy.

Method `getTransaction(..)` trả về một object `TransactionStatus`, tùy thuộc vào một tham số `TransactionDefinition`. `TransactionStatus` được trả về có thể đại diện cho một transaction mới, hoặc có thể đại diện cho một transaction hiện có nếu tồn tại một transaction khớp trong call stack hiện tại. Hàm ý trong trường hợp sau là, giống như các transaction context của Jakarta EE, một `TransactionStatus` được gắn với một thread thực thi.

Spring cũng cung cấp một abstraction quản lý transaction cho các ứng dụng reactive dùng kiểu reactive hoặc Kotlin Coroutines. Listing sau cho thấy chiến lược transaction được định nghĩa bởi `org.springframework.transaction.ReactiveTransactionManager`:

```java
public interface ReactiveTransactionManager extends TransactionManager {

	Mono<ReactiveTransaction> getReactiveTransaction(TransactionDefinition definition) throws TransactionException;

	Mono<Void> commit(ReactiveTransaction status) throws TransactionException;

	Mono<Void> rollback(ReactiveTransaction status) throws TransactionException;
}
```

Reactive transaction manager chủ yếu là một service provider interface (SPI), dù bạn có thể dùng nó [bằng lập trình](5%20-%20Programmatic%20Transaction%20Management.md#transaction-programmatic-rtm) từ code ứng dụng. Vì `ReactiveTransactionManager` là một interface, nó có thể dễ dàng được mock hoặc stub khi cần.

Interface `TransactionDefinition` chỉ định:

* Propagation (lan truyền): Thông thường, mọi code trong một phạm vi transaction chạy trong transaction đó. Tuy nhiên, bạn có thể chỉ định hành vi khi một method có transaction được chạy trong lúc đã tồn tại một transaction context. Ví dụ, code có thể tiếp tục chạy trong transaction hiện có (trường hợp phổ biến), hoặc transaction hiện có có thể bị tạm dừng (suspend) và một transaction mới được tạo. Spring cung cấp mọi tùy chọn lan truyền transaction quen thuộc từ EJB CMT. Để đọc về ngữ nghĩa của lan truyền transaction trong Spring, xem [Lan truyền Transaction](4%20-%20Declarative%20Transaction%20Management/7%20-%20Transaction%20Propagation.md).
* Isolation (cô lập): Mức độ transaction này được cô lập khỏi công việc của các transaction khác. Ví dụ, transaction này có thể thấy các thao tác ghi chưa commit từ các transaction khác không?
* Timeout: Transaction này chạy bao lâu trước khi hết thời gian và bị hạ tầng transaction bên dưới tự động rollback.
* Trạng thái read-only: Bạn có thể dùng transaction read-only khi code của bạn đọc nhưng không sửa đổi dữ liệu. Transaction read-only có thể là một tối ưu hóa hữu ích trong một số trường hợp, như khi bạn dùng Hibernate.

Các thiết lập này phản ánh các khái niệm transaction chuẩn. Nếu cần, hãy tham khảo các tài liệu thảo luận về mức cô lập transaction và các khái niệm transaction cốt lõi khác. Hiểu các khái niệm này là điều thiết yếu để dùng Spring Framework hoặc bất kỳ giải pháp quản lý transaction nào.

Interface `TransactionStatus` cung cấp một cách đơn giản để code có transaction điều khiển việc thực thi transaction và truy vấn trạng thái transaction. Các khái niệm này hẳn đã quen thuộc, vì chúng phổ biến với mọi API transaction. Listing sau cho thấy interface `TransactionStatus`:

```java
public interface TransactionStatus extends TransactionExecution, SavepointManager, Flushable {

	@Override
	boolean isNewTransaction();

	boolean hasSavepoint();

	@Override
	void setRollbackOnly();

	@Override
	boolean isRollbackOnly();

	void flush();

	@Override
	boolean isCompleted();
}
```

Bất kể bạn chọn quản lý transaction khai báo hay bằng lập trình trong Spring, việc định nghĩa đúng implementation `TransactionManager` là hoàn toàn thiết yếu. Bạn thường định nghĩa implementation này thông qua dependency injection.

Các implementation `TransactionManager` thường cần biết về môi trường mà chúng hoạt động: JDBC, JTA, Hibernate, v.v. Các ví dụ sau cho thấy cách bạn có thể định nghĩa một implementation `PlatformTransactionManager` cục bộ (trong trường hợp này, với JDBC thuần).

Bạn có thể định nghĩa một JDBC `DataSource` bằng cách tạo một bean tương tự như sau:

```xml
<bean id="dataSource" class="org.apache.commons.dbcp.BasicDataSource" destroy-method="close">
	<property name="driverClassName" value="${jdbc.driverClassName}" />
	<property name="url" value="${jdbc.url}" />
	<property name="username" value="${jdbc.username}" />
	<property name="password" value="${jdbc.password}" />
</bean>
```

Bean definition `PlatformTransactionManager` liên quan khi đó có một tham chiếu tới định nghĩa `DataSource`. Nó nên giống ví dụ sau:

```xml
<bean id="txManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
	<property name="dataSource" ref="dataSource"/>
</bean>
```

Nếu bạn dùng JTA trong một Jakarta EE container, bạn dùng một `DataSource` của container, lấy qua JNDI, kết hợp với `JtaTransactionManager` của Spring. Ví dụ sau cho thấy phiên bản JTA và tra cứu JNDI sẽ trông như thế nào:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:jee="http://www.springframework.org/schema/jee"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/jee
		https://www.springframework.org/schema/jee/spring-jee.xsd">

	<jee:jndi-lookup id="dataSource" jndi-name="jdbc/jpetstore"/>

	<bean id="txManager" class="org.springframework.transaction.jta.JtaTransactionManager" />

	<!-- other <bean/> definitions here -->

</beans>
```

`JtaTransactionManager` không cần biết về `DataSource` (hay bất kỳ resource cụ thể nào khác) vì nó dùng hạ tầng quản lý transaction toàn cục của container.

> **Ghi chú (Note)**
>
> Định nghĩa bean `dataSource` ở trên dùng thẻ `<jndi-lookup/>` từ namespace `jee`. Để biết thêm thông tin, xem [The JEE Schema](https://docs.spring.io/spring-framework/reference/integration/appendix.html#appendix.xsd-schemas-jee).

> **Ghi chú (Note)**
>
> Nếu bạn dùng JTA, định nghĩa transaction manager của bạn nên trông giống nhau bất kể bạn dùng công nghệ truy cập dữ liệu nào, dù là JDBC, Hibernate JPA, hay bất kỳ công nghệ được hỗ trợ nào khác. Điều này là do transaction JTA là transaction toàn cục, có thể đưa vào (enlist) bất kỳ resource có tính transaction nào.

Trong mọi thiết lập transaction của Spring, code ứng dụng không cần thay đổi. Bạn có thể thay đổi cách transaction được quản lý chỉ bằng cách thay đổi cấu hình, ngay cả khi thay đổi đó có nghĩa là chuyển từ transaction cục bộ sang toàn cục hoặc ngược lại.

<a id="transaction-strategies-hibernate"></a>
## Thiết lập Transaction cho Hibernate (Hibernate Transaction Setup)

Bạn cũng có thể dễ dàng dùng transaction cục bộ của Hibernate, như trong các ví dụ sau. Trong trường hợp này, bạn cần định nghĩa một `LocalSessionFactoryBean` của Hibernate, mà code ứng dụng có thể dùng để lấy các instance `Session` của Hibernate.

Bean definition `DataSource` tương tự ví dụ JDBC cục bộ đã trình bày trước đó và do đó không được trình bày trong ví dụ sau.

> **Ghi chú (Note)**
>
> Nếu `DataSource` (được dùng bởi bất kỳ transaction manager không phải JTA nào) được tra cứu qua JNDI và được quản lý bởi một Jakarta EE container, nó nên là non-transactional, vì Spring Framework (thay vì Jakarta EE container) quản lý các transaction.

Bean `txManager` trong trường hợp này có kiểu `HibernateTransactionManager`. Giống như `DataSourceTransactionManager` cần một tham chiếu tới `DataSource`, `HibernateTransactionManager` cần một tham chiếu tới `SessionFactory`. Ví dụ sau khai báo các bean `sessionFactory` và `txManager`:

```xml
<bean id="sessionFactory" class="org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean">
	<property name="dataSource" ref="dataSource"/>
	<property name="mappingResources">
		<list>
			<value>org/springframework/samples/petclinic/hibernate/petclinic.hbm.xml</value>
		</list>
	</property>
	<property name="hibernateProperties">
		<value>
			hibernate.dialect=${hibernate.dialect}
		</value>
	</property>
</bean>

<bean id="txManager" class="org.springframework.orm.jpa.hibernate.HibernateTransactionManager">
	<property name="sessionFactory" ref="sessionFactory"/>
</bean>
```

Nếu bạn dùng Hibernate và transaction JTA do Jakarta EE container quản lý, bạn nên dùng cùng `JtaTransactionManager` như trong ví dụ JTA trước cho JDBC, như ví dụ sau. Ngoài ra, khuyến nghị làm cho Hibernate nhận biết JTA thông qua transaction coordinator của nó và có thể cả cấu hình connection release mode:

```xml
<bean id="sessionFactory" class="org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean">
	<property name="dataSource" ref="dataSource"/>
	<property name="mappingResources">
		<list>
			<value>org/springframework/samples/petclinic/hibernate/petclinic.hbm.xml</value>
		</list>
	</property>
	<property name="hibernateProperties">
		<value>
			hibernate.dialect=${hibernate.dialect}
			hibernate.transaction.coordinator_class=jta
			hibernate.connection.handling_mode=DELAYED_ACQUISITION_AND_RELEASE_AFTER_STATEMENT
		</value>
	</property>
</bean>

<bean id="txManager" class="org.springframework.transaction.jta.JtaTransactionManager"/>
```

Hoặc thay vào đó, bạn có thể truyền `JtaTransactionManager` vào `LocalSessionFactoryBean` để áp dụng cùng các giá trị mặc định:

```xml
<bean id="sessionFactory" class="org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean">
	<property name="dataSource" ref="dataSource"/>
	<property name="mappingResources">
		<list>
			<value>org/springframework/samples/petclinic/hibernate/petclinic.hbm.xml</value>
		</list>
	</property>
	<property name="hibernateProperties">
		<value>
			hibernate.dialect=${hibernate.dialect}
		</value>
	</property>
	<property name="jtaTransactionManager" ref="txManager"/>
</bean>

<bean id="txManager" class="org.springframework.transaction.jta.JtaTransactionManager"/>
```
