# Điều khiển kết nối cơ sở dữ liệu (Controlling Database Connections)

> Nguồn: [Controlling Database Connections](https://docs.spring.io/spring-framework/reference/data-access/jdbc/connections.html) (Spring Framework 7.1.0)

Mục này trình bày:

* [Dùng `DataSource`](#jdbc-datasource)
* [Dùng `DataSourceUtils`](#jdbc-DataSourceUtils)
* [Implement `SmartDataSource`](#jdbc-SmartDataSource)
* [Kế thừa `AbstractDataSource`](#jdbc-AbstractDataSource)
* [Dùng `SingleConnectionDataSource`](#jdbc-SingleConnectionDataSource)
* [Dùng `DriverManagerDataSource`](#jdbc-DriverManagerDataSource)
* [Dùng `TransactionAwareDataSourceProxy`](#jdbc-TransactionAwareDataSourceProxy)
* [Dùng `DataSourceTransactionManager` / `JdbcTransactionManager`](#jdbc-DataSourceTransactionManager)

<a id="jdbc-datasource"></a>
## Dùng `DataSource` (Using `DataSource`)

Spring lấy một kết nối tới cơ sở dữ liệu thông qua một `DataSource`. `DataSource` là một phần của đặc tả JDBC và là một connection factory tổng quát. Nó cho phép một container hoặc framework che giấu các vấn đề về connection pooling và quản lý transaction khỏi code ứng dụng. Là lập trình viên, bạn không cần biết chi tiết về cách kết nối tới cơ sở dữ liệu. Đó là trách nhiệm của quản trị viên thiết lập datasource. Nhiều khả năng bạn đảm nhận cả hai vai trò khi phát triển và test code, nhưng bạn không nhất thiết phải biết data source trên production được cấu hình thế nào.

Khi dùng tầng JDBC của Spring, bạn có thể lấy một data source từ JNDI, hoặc tự cấu hình với một implementation connection pool do bên thứ ba cung cấp. Các lựa chọn truyền thống là Apache Commons DBCP và C3P0 với các class `DataSource` kiểu bean; với một JDBC connection pool hiện đại, hãy cân nhắc HikariCP với API kiểu builder thay vào đó.

> **Ghi chú (Note)**
>
> Bạn chỉ nên dùng các class `DriverManagerDataSource` và `SimpleDriverDataSource` (có trong bản phân phối Spring) cho mục đích test! Các biến thể đó không cung cấp pooling và hoạt động kém khi có nhiều yêu cầu kết nối.

Mục sau dùng implementation `DriverManagerDataSource` của Spring. Một số biến thể `DataSource` khác được trình bày sau.

Để cấu hình một `DriverManagerDataSource`:

* Lấy một connection với `DriverManagerDataSource` như cách bạn thường lấy một JDBC connection.
* Chỉ định tên class đầy đủ của JDBC driver để `DriverManager` có thể nạp class driver.
* Cung cấp một URL, vốn khác nhau giữa các JDBC driver. (Xem tài liệu của driver để biết giá trị đúng.)
* Cung cấp username và password để kết nối tới cơ sở dữ liệu.

Ví dụ sau cho thấy cách cấu hình một `DriverManagerDataSource`:

**Java**

```java
@Bean
DriverManagerDataSource dataSource() {
	DriverManagerDataSource dataSource = new DriverManagerDataSource();
	dataSource.setDriverClassName("org.hsqldb.jdbcDriver");
	dataSource.setUrl("jdbc:hsqldb:hsql://localhost:");
	dataSource.setUsername("sa");
	dataSource.setPassword("");
	return dataSource;
}
```

**Kotlin**

```kotlin
@Bean
fun dataSource() = DriverManagerDataSource().apply {
	setDriverClassName("org.hsqldb.jdbcDriver")
	url = "jdbc:hsqldb:hsql://localhost:"
	username = "sa"
	password = ""
}
```

**Xml**

```xml
<bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
	<property name="driverClassName" value="${jdbc.driverClassName}"/>
	<property name="url" value="${jdbc.url}"/>
	<property name="username" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>

<context:property-placeholder location="jdbc.properties"/>
```

Hai ví dụ tiếp theo cho thấy kết nối và cấu hình cơ bản cho DBCP và C3P0. Để tìm hiểu thêm các tùy chọn giúp điều khiển tính năng pooling, xem tài liệu sản phẩm của các implementation connection pooling tương ứng.

Ví dụ sau cho thấy cấu hình DBCP:

**Java**

```java
@Bean(destroyMethod = "close")
BasicDataSource dataSource() {
	BasicDataSource dataSource = new BasicDataSource();
	dataSource.setDriverClassName("org.hsqldb.jdbcDriver");
	dataSource.setUrl("jdbc:hsqldb:hsql://localhost:");
	dataSource.setUsername("sa");
	dataSource.setPassword("");
	return dataSource;
}
```

**Kotlin**

```kotlin
@Bean(destroyMethod = "close")
fun dataSource() = BasicDataSource().apply {
	driverClassName = "org.hsqldb.jdbcDriver"
	url = "jdbc:hsqldb:hsql://localhost:"
	username = "sa"
	password = ""
}
```

**Xml**

```xml
<bean id="dataSource" class="org.apache.commons.dbcp2.BasicDataSource" destroy-method="close">
	<property name="driverClassName" value="${jdbc.driverClassName}"/>
	<property name="url" value="${jdbc.url}"/>
	<property name="username" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>

<context:property-placeholder location="jdbc.properties"/>
```

Ví dụ sau cho thấy cấu hình C3P0:

**Java**

```java
@Bean(destroyMethod = "close")
ComboPooledDataSource dataSource() throws PropertyVetoException {
	ComboPooledDataSource dataSource = new ComboPooledDataSource();
	dataSource.setDriverClass("org.hsqldb.jdbcDriver");
	dataSource.setJdbcUrl("jdbc:hsqldb:hsql://localhost:");
	dataSource.setUser("sa");
	dataSource.setPassword("");
	return dataSource;
}
```

**Kotlin**

```kotlin
@Bean(destroyMethod = "close")
fun dataSource() = ComboPooledDataSource().apply {
	driverClass = "org.hsqldb.jdbcDriver"
	jdbcUrl = "jdbc:hsqldb:hsql://localhost:"
	user = "sa"
	password = ""
}
```

**Xml**

```xml
<bean id="dataSource" class="com.mchange.v2.c3p0.ComboPooledDataSource" destroy-method="close">
	<property name="driverClass" value="${jdbc.driverClassName}"/>
	<property name="jdbcUrl" value="${jdbc.url}"/>
	<property name="user" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>

<context:property-placeholder location="jdbc.properties"/>
```

<a id="jdbc-DataSourceUtils"></a>
## Dùng `DataSourceUtils` (Using `DataSourceUtils`)

Class `DataSourceUtils` là một class hỗ trợ tiện lợi và mạnh mẽ, cung cấp các method `static` để lấy connection từ JNDI và đóng connection nếu cần. Nó hỗ trợ một JDBC `Connection` gắn với thread với `DataSourceTransactionManager` nhưng cũng với `JtaTransactionManager` và `JpaTransactionManager`.

Lưu ý rằng `JdbcTemplate` ngầm định truy cập connection qua `DataSourceUtils`, dùng nó phía sau mọi thao tác JDBC, ngầm định tham gia vào một transaction đang diễn ra.

<a id="jdbc-SmartDataSource"></a>
## Implement `SmartDataSource` (Implementing `SmartDataSource`)

Interface `SmartDataSource` nên được implement bởi các class có thể cung cấp một connection tới cơ sở dữ liệu quan hệ. Nó kế thừa interface `DataSource` để cho phép các class dùng nó truy vấn xem connection có nên được đóng sau một thao tác nhất định hay không. Cách dùng này hiệu quả khi bạn biết rằng mình cần tái sử dụng một connection.

<a id="jdbc-AbstractDataSource"></a>
## Kế thừa `AbstractDataSource` (Extending `AbstractDataSource`)

`AbstractDataSource` là một base class `abstract` cho các implementation `DataSource` của Spring. Nó hiện thực code chung cho mọi implementation `DataSource`. Bạn nên kế thừa class `AbstractDataSource` nếu bạn viết implementation `DataSource` của riêng mình.

<a id="jdbc-SingleConnectionDataSource"></a>
## Dùng `SingleConnectionDataSource` (Using `SingleConnectionDataSource`)

Class `SingleConnectionDataSource` là một implementation của interface `SmartDataSource`, bọc một `Connection` duy nhất không bị đóng sau mỗi lần dùng. Nó không hỗ trợ đa luồng.

Nếu có code client nào gọi `close` với giả định là một connection được pool (như khi dùng các công cụ persistence), bạn nên đặt property `suppressClose` thành `true`. Thiết lập này trả về một proxy chặn việc đóng, bọc connection vật lý. Lưu ý rằng bạn không thể ép kiểu nó sang một `Connection` gốc của Oracle hoặc object tương tự nữa.

`SingleConnectionDataSource` chủ yếu là một class dùng cho test. Nó thường cho phép test dễ dàng code bên ngoài application server, kết hợp với một môi trường JNDI đơn giản. Trái với `DriverManagerDataSource`, nó luôn tái sử dụng cùng một connection, tránh việc tạo quá nhiều connection vật lý.

<a id="jdbc-DriverManagerDataSource"></a>
## Dùng `DriverManagerDataSource` (Using `DriverManagerDataSource`)

Class `DriverManagerDataSource` là một implementation của interface `DataSource` chuẩn, cấu hình một JDBC driver thuần qua các bean property và trả về một `Connection` mới mỗi lần.

Implementation này hữu ích cho môi trường test và độc lập bên ngoài Jakarta EE container, hoặc như một bean `DataSource` trong Spring IoC container hoặc kết hợp với một môi trường JNDI đơn giản. Các lời gọi `Connection.close()` (vốn giả định có pool) sẽ đóng connection, nên mọi code persistence nhận biết `DataSource` đều sẽ hoạt động. Tuy nhiên, dùng các connection pool kiểu JavaBean (như `commons-dbcp`) dễ đến mức, ngay cả trong môi trường test, hầu như luôn nên dùng connection pool như vậy thay vì `DriverManagerDataSource`.

<a id="jdbc-TransactionAwareDataSourceProxy"></a>
## Dùng `TransactionAwareDataSourceProxy` (Using `TransactionAwareDataSourceProxy`)

`TransactionAwareDataSourceProxy` là một proxy cho một `DataSource` đích. Proxy bọc `DataSource` đích đó để bổ sung khả năng nhận biết các transaction do Spring quản lý. Về mặt này, nó tương tự một JNDI `DataSource` có transaction, như được cung cấp bởi một Jakarta EE server.

> **Ghi chú (Note)**
>
> Hiếm khi nên dùng class này, ngoại trừ khi phải gọi code đã có và truyền vào một implementation chuẩn của interface JDBC `DataSource`. Trong trường hợp này, bạn vẫn có thể giữ cho code này dùng được và đồng thời cho nó tham gia vào các transaction do Spring quản lý. Nói chung nên viết code mới bằng các abstraction mức cao hơn cho việc quản lý resource, như `JdbcTemplate` hoặc `DataSourceUtils`.

Xem javadoc [`TransactionAwareDataSourceProxy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/TransactionAwareDataSourceProxy.html) để biết thêm chi tiết.

<a id="jdbc-DataSourceTransactionManager"></a>
## Dùng `DataSourceTransactionManager` / `JdbcTransactionManager` (Using `DataSourceTransactionManager` / `JdbcTransactionManager`)

Class `DataSourceTransactionManager` là một implementation `PlatformTransactionManager` cho một JDBC `DataSource` duy nhất. Nó gắn một JDBC `Connection` từ `DataSource` được chỉ định với thread đang thực thi, có thể cho phép một `Connection` gắn với thread cho mỗi `DataSource`.

Code ứng dụng được yêu cầu lấy JDBC `Connection` thông qua `DataSourceUtils.getConnection(DataSource)` thay vì `DataSource.getConnection` chuẩn của Java EE. Nó ném các exception unchecked của `org.springframework.dao` thay vì các `SQLExceptions` checked. Mọi class của framework (như `JdbcTemplate`) đều ngầm định dùng chiến lược này. Nếu không được dùng với một transaction manager, chiến lược tra cứu hoạt động y hệt `DataSource.getConnection` và do đó có thể dùng trong mọi trường hợp.

Class `DataSourceTransactionManager` hỗ trợ savepoint (`PROPAGATION_NESTED`), mức isolation tùy chỉnh, và timeout được áp dụng dưới dạng query timeout phù hợp của JDBC statement. Để hỗ trợ điều sau, code ứng dụng phải hoặc dùng `JdbcTemplate` hoặc gọi method `DataSourceUtils.applyTransactionTimeout(..)` cho mỗi statement được tạo.

Bạn có thể dùng `DataSourceTransactionManager` thay cho `JtaTransactionManager` trong trường hợp một resource duy nhất, vì nó không yêu cầu container hỗ trợ một JTA transaction coordinator. Việc chuyển đổi giữa các transaction manager này chỉ là vấn đề cấu hình, miễn là bạn tuân theo mẫu tra cứu connection được yêu cầu. Lưu ý rằng JTA không hỗ trợ savepoint hay mức isolation tùy chỉnh và có cơ chế timeout khác, nhưng ngoài ra thì có hành vi tương tự về mặt resource JDBC và quản lý commit/rollback JDBC.

Để lấy connection resource thực tế một cách trễ (lazy) theo kiểu JTA, Spring cung cấp một class proxy `DataSource` tương ứng cho connection pool đích: xem [`LazyConnectionDataSourceProxy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/LazyConnectionDataSourceProxy.html). Điều này đặc biệt hữu ích cho các transaction có thể rỗng mà không thực sự thực thi statement nào (không bao giờ lấy resource thực tế trong kịch bản đó), và cũng ở phía trước một routing `DataSource` cần tính tới cờ read-only và/hoặc mức isolation được đồng bộ với transaction (ví dụ, `IsolationLevelDataSourceRouter`).

`LazyConnectionDataSourceProxy` cũng cung cấp hỗ trợ đặc biệt cho một connection pool read-only dùng trong transaction read-only, tránh chi phí chuyển cờ read-only của JDBC Connection ở đầu và cuối mỗi transaction khi lấy nó từ connection pool chính (có thể tốn kém tùy JDBC driver).

> **Ghi chú (Note)**
>
> Kể từ 5.3, Spring cung cấp một biến thể mở rộng `JdbcTransactionManager`, bổ sung khả năng chuyển đổi exception khi commit/rollback (đồng nhất với `JdbcTemplate`). Trong khi `DataSourceTransactionManager` chỉ ném `TransactionSystemException` (tương tự JTA), `JdbcTransactionManager` chuyển các lỗi khóa cơ sở dữ liệu, v.v. thành các subclass `DataAccessException` tương ứng. Lưu ý rằng code ứng dụng cần sẵn sàng cho các exception như vậy, không chỉ mong đợi `TransactionSystemException`. Trong các kịch bản như vậy, `JdbcTransactionManager` là lựa chọn được khuyến nghị.
>
> Về hành vi exception, `JdbcTransactionManager` gần tương đương với `JpaTransactionManager` và cả `R2dbcTransactionManager`, có thể là bạn đồng hành/thay thế trực tiếp cho nhau. Mặt khác, `DataSourceTransactionManager` tương đương với `JtaTransactionManager` và có thể là sự thay thế trực tiếp ở đó.
