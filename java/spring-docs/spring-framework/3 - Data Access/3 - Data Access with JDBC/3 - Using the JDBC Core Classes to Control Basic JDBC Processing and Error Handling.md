# Dùng các class JDBC cốt lõi để điều khiển xử lý JDBC cơ bản và xử lý lỗi (Using the JDBC Core Classes to Control Basic JDBC Processing and Error Handling)

> Nguồn: [Using the JDBC Core Classes to Control Basic JDBC Processing and Error Handling](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html) (Spring Framework 7.1.0)

Mục này trình bày cách dùng các class JDBC cốt lõi để điều khiển xử lý JDBC cơ bản, bao gồm cả xử lý lỗi. Nó gồm các chủ đề sau:

* [Dùng `JdbcTemplate`](#jdbc-JdbcTemplate)
* [Dùng `NamedParameterJdbcTemplate`](#jdbc-NamedParameterJdbcTemplate)
* [Thao tác truy vấn/cập nhật JDBC hợp nhất: `JdbcClient`](#jdbc-JdbcClient)
* [Dùng `SQLExceptionTranslator`](#jdbc-SQLExceptionTranslator)
* [Chạy câu lệnh](#jdbc-statements-executing)
* [Chạy truy vấn](#jdbc-statements-querying)
* [Cập nhật cơ sở dữ liệu](#jdbc-updates)
* [Lấy khóa tự sinh](#jdbc-auto-generated-keys)

<a id="jdbc-JdbcTemplate"></a>
## Dùng `JdbcTemplate` (Using `JdbcTemplate`)

`JdbcTemplate` là class trung tâm trong package JDBC core. Nó xử lý việc tạo và giải phóng resource, giúp bạn tránh các lỗi phổ biến như quên đóng connection. Nó thực hiện các tác vụ cơ bản của luồng làm việc JDBC cốt lõi (như tạo và thực thi statement), để code ứng dụng cung cấp SQL và trích xuất kết quả. Class `JdbcTemplate`:

* Chạy các truy vấn SQL
* Cập nhật statement và lời gọi stored procedure
* Thực hiện duyệt qua các instance `ResultSet` và trích xuất các giá trị tham số được trả về.
* Bắt các exception JDBC và chuyển chúng sang cây phân cấp exception chung, giàu thông tin hơn, được định nghĩa trong package `org.springframework.dao`. (Xem [Cây phân cấp Exception nhất quán](../2%20-%20DAO%20Support.md#dao-exceptions).)

Khi dùng `JdbcTemplate` cho code của mình, bạn chỉ cần implement các callback interface, cho chúng một hợp đồng được định nghĩa rõ ràng. Với một `Connection` do class `JdbcTemplate` cung cấp, callback interface `PreparedStatementCreator` tạo một prepared statement, cung cấp SQL và mọi tham số cần thiết. Điều tương tự đúng với interface `CallableStatementCreator`, vốn tạo các callable statement. Interface `RowCallbackHandler` trích xuất giá trị từ mỗi hàng của một `ResultSet`.

Bạn có thể dùng `JdbcTemplate` trong một implementation DAO bằng cách khởi tạo trực tiếp với một tham chiếu `DataSource`, hoặc bạn có thể cấu hình nó trong Spring IoC container và đưa nó cho các DAO dưới dạng tham chiếu bean.

> **Ghi chú (Note)**
>
> `DataSource` luôn nên được cấu hình như một bean trong Spring IoC container. Trong trường hợp thứ nhất, bean được đưa trực tiếp cho service; trong trường hợp thứ hai, nó được đưa cho template đã chuẩn bị sẵn.

Mọi câu SQL do class này phát ra đều được ghi log ở mức `DEBUG` dưới category tương ứng với tên class đầy đủ của instance template (thường là `JdbcTemplate`, nhưng có thể khác nếu bạn dùng một subclass tùy chỉnh của class `JdbcTemplate`).

Các mục sau đưa ra một số ví dụ về cách dùng `JdbcTemplate`. Các ví dụ này không phải danh sách đầy đủ mọi chức năng được `JdbcTemplate` phơi bày. Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/core/JdbcTemplate.html) đi kèm để biết điều đó.

<a id="jdbc-JdbcTemplate-examples-query"></a>
### Truy vấn (`SELECT`) (Querying (`SELECT`))

Truy vấn sau lấy số hàng trong một bảng:

**Java**

```java
int rowCount = this.jdbcTemplate.queryForObject("select count(*) from t_actor", Integer.class);
```

**Kotlin**

```kotlin
val rowCount = jdbcTemplate.queryForObject<Int>("select count(*) from t_actor")!!
```

Truy vấn sau dùng một biến bind:

**Java**

```java
int countOfActorsNamedJoe = this.jdbcTemplate.queryForObject(
		"select count(*) from t_actor where first_name = ?", Integer.class, "Joe");
```

**Kotlin**

```kotlin
val countOfActorsNamedJoe = jdbcTemplate.queryForObject<Int>(
		"select count(*) from t_actor where first_name = ?", arrayOf("Joe"))!!
```

Truy vấn sau tìm một `String`:

**Java**

```java
String lastName = this.jdbcTemplate.queryForObject(
		"select last_name from t_actor where id = ?",
		String.class, 1212L);
```

**Kotlin**

```kotlin
val lastName = this.jdbcTemplate.queryForObject<String>(
		"select last_name from t_actor where id = ?",
		arrayOf(1212L))!!
```

Truy vấn sau tìm và điền dữ liệu cho một domain object duy nhất:

**Java**

```java
Actor actor = jdbcTemplate.queryForObject(
		"select first_name, last_name from t_actor where id = ?",
		(resultSet, rowNum) -> {
			Actor newActor = new Actor();
			newActor.setFirstName(resultSet.getString("first_name"));
			newActor.setLastName(resultSet.getString("last_name"));
			return newActor;
		},
		1212L);
```

**Kotlin**

```kotlin
val actor = jdbcTemplate.queryForObject(
			"select first_name, last_name from t_actor where id = ?",
			arrayOf(1212L)) { rs, _ ->
		Actor(rs.getString("first_name"), rs.getString("last_name"))
	}
```

Truy vấn sau tìm và điền dữ liệu cho một danh sách domain object:

**Java**

```java
List<Actor> actors = this.jdbcTemplate.query(
		"select first_name, last_name from t_actor",
		(resultSet, rowNum) -> {
			Actor actor = new Actor();
			actor.setFirstName(resultSet.getString("first_name"));
			actor.setLastName(resultSet.getString("last_name"));
			return actor;
		});
```

**Kotlin**

```kotlin
val actors = jdbcTemplate.query("select first_name, last_name from t_actor") { rs, _ ->
		Actor(rs.getString("first_name"), rs.getString("last_name")) }
```

Nếu hai đoạn code cuối thực sự tồn tại trong cùng một ứng dụng, sẽ hợp lý khi loại bỏ sự trùng lặp trong hai biểu thức lambda `RowMapper` và trích chúng ra thành một field duy nhất có thể được các method DAO tham chiếu khi cần. Ví dụ, có thể tốt hơn khi viết đoạn code trên như sau:

**Java**

```java
private final RowMapper<Actor> actorRowMapper = (resultSet, rowNum) -> {
	Actor actor = new Actor();
	actor.setFirstName(resultSet.getString("first_name"));
	actor.setLastName(resultSet.getString("last_name"));
	return actor;
};

public List<Actor> findAllActors() {
	return this.jdbcTemplate.query("select first_name, last_name from t_actor", actorRowMapper);
}
```

**Kotlin**

```kotlin
val actorMapper = RowMapper<Actor> { rs: ResultSet, rowNum: Int ->
	Actor(rs.getString("first_name"), rs.getString("last_name"))
}

fun findAllActors(): List<Actor> {
	return jdbcTemplate.query("select first_name, last_name from t_actor", actorMapper)
}
```

<a id="jdbc-JdbcTemplate-examples-update"></a>
### Cập nhật (`INSERT`, `UPDATE` và `DELETE`) với `JdbcTemplate` (Updating (`INSERT`, `UPDATE`, and `DELETE`) with `JdbcTemplate`)

Bạn có thể dùng method `update(..)` để thực hiện các thao tác insert, update và delete. Giá trị tham số thường được cung cấp dưới dạng đối số biến (varargs) hoặc, thay vào đó, dưới dạng một mảng object.

Ví dụ sau chèn một mục mới:

**Java**

```java
this.jdbcTemplate.update(
		"insert into t_actor (first_name, last_name) values (?, ?)",
		"Leonor", "Watling");
```

**Kotlin**

```kotlin
jdbcTemplate.update(
		"insert into t_actor (first_name, last_name) values (?, ?)",
		"Leonor", "Watling")
```

Ví dụ sau cập nhật một mục hiện có:

**Java**

```java
this.jdbcTemplate.update(
		"update t_actor set last_name = ? where id = ?",
		"Banjo", 5276L);
```

**Kotlin**

```kotlin
jdbcTemplate.update(
		"update t_actor set last_name = ? where id = ?",
		"Banjo", 5276L)
```

Ví dụ sau xóa một mục:

**Java**

```java
this.jdbcTemplate.update(
		"delete from t_actor where id = ?",
		Long.valueOf(actorId));
```

**Kotlin**

```kotlin
jdbcTemplate.update("delete from t_actor where id = ?", actorId.toLong())
```

<a id="jdbc-JdbcTemplate-examples-other"></a>
### Các thao tác `JdbcTemplate` khác (Other `JdbcTemplate` Operations)

Bạn có thể dùng method `execute(..)` để chạy bất kỳ câu SQL tùy ý nào. Do đó, method này thường được dùng cho các câu lệnh DDL. Nó được overload rất nhiều với các biến thể nhận callback interface, mảng biến bind, v.v. Ví dụ sau tạo một bảng:

**Java**

```java
this.jdbcTemplate.execute("create table mytable (id integer, name varchar(100))");
```

**Kotlin**

```kotlin
jdbcTemplate.execute("create table mytable (id integer, name varchar(100))")
```

Ví dụ sau gọi một stored procedure:

**Java**

```java
this.jdbcTemplate.update(
		"call SUPPORT.REFRESH_ACTORS_SUMMARY(?)",
		Long.valueOf(unionId));
```

**Kotlin**

```kotlin
jdbcTemplate.update(
		"call SUPPORT.REFRESH_ACTORS_SUMMARY(?)",
		unionId.toLong())
```

Hỗ trợ stored procedure phức tạp hơn được [trình bày ở phần sau](7%20-%20Modeling%20JDBC%20Operations%20as%20Java%20Objects.md#jdbc-StoredProcedure).

<a id="jdbc-jdbctemplate-idioms"></a>
### Thực hành tốt nhất với `JdbcTemplate` (`JdbcTemplate` Best Practices)

Các instance của class `JdbcTemplate` là thread-safe sau khi đã được cấu hình. Điều này quan trọng vì nó có nghĩa là bạn có thể cấu hình một instance `JdbcTemplate` duy nhất rồi tiêm an toàn tham chiếu dùng chung này vào nhiều DAO (hoặc repository). `JdbcTemplate` có trạng thái, ở chỗ nó duy trì một tham chiếu tới một `DataSource`, nhưng trạng thái này không phải là trạng thái hội thoại.

Một thực hành phổ biến khi dùng class `JdbcTemplate` (và class [`NamedParameterJdbcTemplate`](#jdbc-NamedParameterJdbcTemplate) liên quan) là cấu hình một `DataSource` trong file cấu hình Spring rồi tiêm bean `DataSource` dùng chung đó vào các class DAO. `JdbcTemplate` được tạo trong setter cho `DataSource` hoặc trong constructor. Điều này dẫn tới các DAO giống như sau:

**Java**

```java
public class JdbcCorporateEventDao implements CorporateEventDao {

	private final JdbcTemplate jdbcTemplate;

	public JdbcCorporateEventDao(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	// JDBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

**Kotlin**

```kotlin
class JdbcCorporateEventDao(dataSource: DataSource): CorporateEventDao {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	// JDBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

Ví dụ sau cho thấy cấu hình tương ứng:

**Java**

```java
@Bean
JdbcCorporateEventDao corporateEventDao(DataSource dataSource) {
	return new JdbcCorporateEventDao(dataSource);
}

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
@Bean
fun corporateEventDao(dataSource: DataSource) = JdbcCorporateEventDao(dataSource)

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
<bean id="corporateEventDao" class="org.example.jdbc.JdbcCorporateEventDao">
	<constructor-arg ref="dataSource"/>
</bean>

<bean id="dataSource" class="org.apache.commons.dbcp2.BasicDataSource" destroy-method="close">
	<property name="driverClassName" value="${jdbc.driverClassName}"/>
	<property name="url" value="${jdbc.url}"/>
	<property name="username" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>

<context:property-placeholder location="jdbc.properties"/>
```

Một cách thay thế cho cấu hình tường minh là dùng component scanning và hỗ trợ annotation cho dependency injection. Trong trường hợp này, bạn có thể chú thích class bằng `@Repository` (khiến nó trở thành ứng viên cho component scanning). Ví dụ sau cho thấy cách làm:

```java
@Repository
public class JdbcCorporateEventRepository implements CorporateEventRepository {

	private JdbcTemplate jdbcTemplate;

	// Implicitly autowire the DataSource constructor parameter
	public JdbcCorporateEventRepository(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	// JDBC-backed implementations of the methods on the CorporateEventRepository follow...
}
```

Ví dụ sau cho thấy cấu hình tương ứng:

**Java**

```java
@Configuration
@ComponentScan("org.example.jdbc")
public class JdbcCorporateEventRepositoryConfiguration {

	@Bean(destroyMethod = "close")
	BasicDataSource dataSource() {
		BasicDataSource dataSource = new BasicDataSource();
		dataSource.setDriverClassName("org.hsqldb.jdbcDriver");
		dataSource.setUrl("jdbc:hsqldb:hsql://localhost:");
		dataSource.setUsername("sa");
		dataSource.setPassword("");
		return dataSource;
	}

}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan("org.example.jdbc")
class JdbcCorporateEventRepositoryConfiguration {

	@Bean(destroyMethod = "close")
	fun dataSource() = BasicDataSource().apply {
		driverClassName = "org.hsqldb.jdbcDriver"
		url = "jdbc:hsqldb:hsql://localhost:"
		username = "sa"
		password = ""
	}

}
```

**Xml**

```xml
<!-- Scans within the base package of the application for @Component classes to configure as beans -->
<context:component-scan base-package="org.example.jdbc" />

<bean id="dataSource" class="org.apache.commons.dbcp2.BasicDataSource" destroy-method="close">
	<property name="driverClassName" value="${jdbc.driverClassName}"/>
	<property name="url" value="${jdbc.url}"/>
	<property name="username" value="${jdbc.username}"/>
	<property name="password" value="${jdbc.password}"/>
</bean>

<context:property-placeholder location="jdbc.properties"/>
```

Nếu bạn dùng class `JdbcDaoSupport` của Spring và các class DAO dựa trên JDBC của bạn kế thừa từ nó, subclass của bạn kế thừa method `setDataSource(..)` từ class `JdbcDaoSupport`. Bạn có thể chọn có kế thừa từ class này hay không. Class `JdbcDaoSupport` chỉ được cung cấp cho tiện lợi.

Bất kể bạn chọn dùng (hay không) kiểu khởi tạo template nào ở trên, hiếm khi cần tạo một instance mới của class `JdbcTemplate` mỗi lần bạn muốn chạy SQL. Sau khi được cấu hình, một instance `JdbcTemplate` là thread-safe. Nếu ứng dụng của bạn truy cập nhiều cơ sở dữ liệu, bạn có thể muốn nhiều instance `JdbcTemplate`, điều này đòi hỏi nhiều `DataSources` và theo đó là nhiều instance `JdbcTemplate` được cấu hình khác nhau.

<a id="jdbc-NamedParameterJdbcTemplate"></a>
## Dùng `NamedParameterJdbcTemplate` (Using `NamedParameterJdbcTemplate`)

Class `NamedParameterJdbcTemplate` bổ sung hỗ trợ lập trình các câu lệnh JDBC bằng tham số có tên, trái với lập trình các câu lệnh JDBC chỉ dùng các đối số placeholder cổ điển (`'?'`). Class `NamedParameterJdbcTemplate` bọc một `JdbcTemplate` và ủy quyền cho `JdbcTemplate` được bọc để làm phần lớn công việc. Mục này chỉ mô tả những phần của class `NamedParameterJdbcTemplate` khác với chính `JdbcTemplate` — cụ thể là lập trình các câu lệnh JDBC bằng tham số có tên. Ví dụ sau cho thấy cách dùng `NamedParameterJdbcTemplate`:

**Java**

```java
// some JDBC-backed DAO class...
private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

public void setDataSource(DataSource dataSource) {
	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
}

public int countOfActorsByFirstName(String firstName) {
	String sql = "select count(*) from t_actor where first_name = :first_name";
	SqlParameterSource namedParameters = new MapSqlParameterSource("first_name", firstName);
	return this.namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Integer.class);
}
```

**Kotlin**

```kotlin
private val namedParameterJdbcTemplate = NamedParameterJdbcTemplate(dataSource)

fun countOfActorsByFirstName(firstName: String): Int {
	val sql = "select count(*) from t_actor where first_name = :first_name"
	val namedParameters = MapSqlParameterSource("first_name", firstName)
	return namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Int::class.java)!!
}
```

Hãy chú ý cách dùng ký pháp tham số có tên trong giá trị được gán cho biến `sql` và giá trị tương ứng được đưa vào biến `namedParameters` (kiểu `MapSqlParameterSource`).

Ngoài ra, bạn có thể truyền các tham số có tên và giá trị tương ứng của chúng cho một instance `NamedParameterJdbcTemplate` bằng phong cách dựa trên `Map`. Các method còn lại được phơi bày bởi `NamedParameterJdbcOperations` và được class `NamedParameterJdbcTemplate` hiện thực theo một mẫu tương tự và không được trình bày ở đây.

Ví dụ sau cho thấy cách dùng phong cách dựa trên `Map`:

**Java**

```java
// some JDBC-backed DAO class...
private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

public void setDataSource(DataSource dataSource) {
	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
}

public int countOfActorsByFirstName(String firstName) {
	String sql = "select count(*) from t_actor where first_name = :first_name";
	Map<String, String> namedParameters = Collections.singletonMap("first_name", firstName);
	return this.namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Integer.class);
}
```

**Kotlin**

```kotlin
// some JDBC-backed DAO class...
private val namedParameterJdbcTemplate = NamedParameterJdbcTemplate(dataSource)

fun countOfActorsByFirstName(firstName: String): Int {
	val sql = "select count(*) from t_actor where first_name = :first_name"
	val namedParameters = mapOf("first_name" to firstName)
	return namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Int::class.java)!!
}
```

Một tính năng hay liên quan tới `NamedParameterJdbcTemplate` (và nằm trong cùng package Java) là interface `SqlParameterSource`. Bạn đã thấy một ví dụ về một implementation của interface này trong một đoạn code trước đó (class `MapSqlParameterSource`). Một `SqlParameterSource` là nguồn giá trị tham số có tên cho một `NamedParameterJdbcTemplate`. Class `MapSqlParameterSource` là một implementation đơn giản, là adapter bao quanh một `java.util.Map`, trong đó key là tên tham số và value là giá trị tham số.

Một implementation `SqlParameterSource` khác là class `BeanPropertySqlParameterSource`. Class này bọc một JavaBean tùy ý (tức là một instance của class tuân theo [các quy ước JavaBean](https://www.oracle.com/technetwork/java/javase/documentation/spec-136004.html)) và dùng các property của JavaBean được bọc làm nguồn giá trị tham số có tên.

Ví dụ sau cho thấy một JavaBean điển hình:

**Java**

```java
public class Actor {

	private Long id;
	private String firstName;
	private String lastName;

	public String getFirstName() {
		return this.firstName;
	}

	public String getLastName() {
		return this.lastName;
	}

	public Long getId() {
		return this.id;
	}

	// setters omitted...
}
```

**Kotlin**

```kotlin
data class Actor(val id: Long, val firstName: String, val lastName: String)
```

Ví dụ sau dùng một `NamedParameterJdbcTemplate` để trả về số lượng thành viên của class trong ví dụ trên:

**Java**

```java
// some JDBC-backed DAO class...
private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

public void setDataSource(DataSource dataSource) {
	this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
}

public int countOfActors(Actor exampleActor) {
	// notice how the named parameters match the properties of the above 'Actor' class
	String sql = "select count(*) from t_actor where first_name = :firstName and last_name = :lastName";
	SqlParameterSource namedParameters = new BeanPropertySqlParameterSource(exampleActor);
	return this.namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Integer.class);
}
```

**Kotlin**

```kotlin
// some JDBC-backed DAO class...
private val namedParameterJdbcTemplate = NamedParameterJdbcTemplate(dataSource)

fun countOfActors(exampleActor: Actor): Int {
	// notice how the named parameters match the properties of the above 'Actor' class
	val sql = "select count(*) from t_actor where first_name = :firstName and last_name = :lastName"
	val namedParameters = BeanPropertySqlParameterSource(exampleActor)
	return namedParameterJdbcTemplate.queryForObject(sql, namedParameters, Int::class.java)!!
}
```

Hãy nhớ rằng class `NamedParameterJdbcTemplate` bọc một template `JdbcTemplate` cổ điển. Nếu bạn cần truy cập instance `JdbcTemplate` được bọc để dùng chức năng chỉ có trong class `JdbcTemplate`, bạn có thể dùng method `getJdbcOperations()` để truy cập `JdbcTemplate` được bọc thông qua interface `JdbcOperations`.

Xem thêm [Thực hành tốt nhất với `JdbcTemplate`](#jdbc-jdbctemplate-idioms) để có hướng dẫn về cách dùng class `NamedParameterJdbcTemplate` trong ngữ cảnh một ứng dụng.

<a id="jdbc-JdbcClient"></a>
## Thao tác truy vấn/cập nhật JDBC hợp nhất: `JdbcClient` (Unified JDBC Query/Update Operations: `JdbcClient`)

Kể từ 6.1, các câu lệnh tham số có tên của `NamedParameterJdbcTemplate` và các câu lệnh tham số theo vị trí của một `JdbcTemplate` thông thường đều có sẵn thông qua một client API hợp nhất với mô hình tương tác fluent.

Ví dụ, với tham số theo vị trí:

```java
private JdbcClient jdbcClient = JdbcClient.create(dataSource);

public int countOfActorsByFirstName(String firstName) {
	return this.jdbcClient.sql("select count(*) from t_actor where first_name = ?")
			.param(firstName)
			.query(Integer.class).single();
}
```

Ví dụ, với tham số có tên:

```java
private JdbcClient jdbcClient = JdbcClient.create(dataSource);

public int countOfActorsByFirstName(String firstName) {
	return this.jdbcClient.sql("select count(*) from t_actor where first_name = :firstName")
			.param("firstName", firstName)
			.query(Integer.class).single();
}
```

Khả năng `RowMapper` cũng có sẵn, với cách phân giải kết quả linh hoạt:

```java
List<Actor> actors = this.jdbcClient.sql("select first_name, last_name from t_actor")
		.query((rs, rowNum) -> new Actor(rs.getString("first_name"), rs.getString("last_name")))
		.list();
```

Thay vì một `RowMapper` tùy chỉnh, bạn cũng có thể chỉ định một class để ánh xạ vào. Ví dụ, giả sử `Actor` có các property `firstName` và `lastName` dưới dạng một record class, một constructor tùy chỉnh, bean property, hoặc field thuần:

```java
List<Actor> actors = this.jdbcClient.sql("select first_name, last_name from t_actor")
		.query(Actor.class)
		.list();
```

Với kết quả là một object duy nhất bắt buộc:

```java
Actor actor = this.jdbcClient.sql("select first_name, last_name from t_actor where id = ?")
		.param(1212L)
		.query(Actor.class)
		.single();
```

Với kết quả `java.util.Optional`:

```java
Optional<Actor> actor = this.jdbcClient.sql("select first_name, last_name from t_actor where id = ?")
		.param(1212L)
		.query(Actor.class)
		.optional();
```

Và cho một câu lệnh update:

```java
this.jdbcClient.sql("insert into t_actor (first_name, last_name) values (?, ?)")
		.param("Leonor").param("Watling")
		.update();
```

Hoặc một câu lệnh update với tham số có tên:

```java
this.jdbcClient.sql("insert into t_actor (first_name, last_name) values (:firstName, :lastName)")
		.param("firstName", "Leonor").param("lastName", "Watling")
		.update();
```

Thay vì các tham số có tên riêng lẻ, bạn cũng có thể chỉ định một object nguồn tham số – ví dụ, một record class, một class có bean property, hoặc một object chứa field thuần cung cấp các property `firstName` và `lastName`, như class `Actor` ở trên:

```java
this.jdbcClient.sql("insert into t_actor (first_name, last_name) values (:firstName, :lastName)")
		.paramSource(new Actor("Leonor", "Watling"))
		.update();
```

Với batch update, tích lũy các mục batch theo phong cách fluent qua `batch()`, định nghĩa mỗi mục qua `entry(…)` – hoặc với một callback bind tham số theo vị trí hoặc có tên như cho một update đơn lẻ, hoặc với một `List` tham số theo vị trí hoặc một `Map` tham số có tên. Các mục đã tích lũy được thực thi như một JDBC batch duy nhất bởi `update()`:

```java
this.jdbcClient.sql("insert into t_actor (first_name, last_name) values (:firstName, :lastName)")
		.batch()
			.entry(entry -> entry.param("firstName", "Leonor").param("lastName", "Watling"))
			.entry(entry -> entry.param("firstName", "Christian").param("lastName", "Bale"))
		.update();
```

> **Ghi chú (Note)**
>
> Khi định nghĩa một mục với một `List` tham số theo vị trí có chứa giá trị `null`, hãy dùng một list cho phép phần tử `null` – ví dụ, `Arrays.asList(…)` thay vì `List.of(…)` – hoặc bind từng tham số riêng lẻ qua callback.

Ngoài ra, có thể định nghĩa nhiều mục cùng lúc qua `entries(…)`, với mỗi object nguồn tham số được cung cấp – ví dụ, một record `Actor` – đại diện cho một mục. Các lời gọi `entry(…)` và `entries(…)` có thể được kết hợp tự do trong cùng một batch:

```java
List<Actor> actors = ...;
this.jdbcClient.sql("insert into t_actor (first_name, last_name) values (:firstName, :lastName)")
		.batch()
			.entries(actors)
		.update();
```

Việc ánh xạ class `Actor` tự động cho tham số cũng như kết quả truy vấn ở trên được cung cấp thông qua các chiến lược ngầm định `SimplePropertySqlParameterSource` và `SimplePropertyRowMapper`, vốn cũng có sẵn để dùng trực tiếp. Chúng có thể là sự thay thế phổ biến cho `BeanPropertySqlParameterSource` và `BeanPropertyRowMapper`/`DataClassRowMapper`, kể cả với chính `JdbcTemplate` và `NamedParameterJdbcTemplate`.

> **Ghi chú (Note)**
>
> `JdbcClient` là một facade linh hoạt nhưng đơn giản hóa cho các câu lệnh truy vấn/cập nhật JDBC. Các khả năng nâng cao như gọi stored procedure thường cần tùy biến thêm: hãy cân nhắc các class `SimpleJdbcInsert` và `SimpleJdbcCall` của Spring hoặc dùng trực tiếp `JdbcTemplate` cho mọi khả năng như vậy không có trong `JdbcClient`.

<a id="jdbc-SQLExceptionTranslator"></a>
## Dùng `SQLExceptionTranslator` (Using `SQLExceptionTranslator`)

`SQLExceptionTranslator` là một interface được implement bởi các class có thể chuyển đổi giữa các `SQLException` và `org.springframework.dao.DataAccessException` của chính Spring, vốn không phụ thuộc vào chiến lược truy cập dữ liệu. Các implementation có thể là chung (ví dụ, dùng mã SQLState cho JDBC) hoặc độc quyền (ví dụ, dùng mã lỗi Oracle) để chính xác hơn. Cơ chế chuyển đổi exception này được dùng phía sau các điểm vào phổ biến `JdbcTemplate` và `JdbcTransactionManager`, vốn không lan truyền `SQLException` mà là `DataAccessException`.

> **Ghi chú (Note)**
>
> Kể từ 6.0, bộ chuyển đổi exception mặc định là `SQLExceptionSubclassTranslator`, phát hiện các subclass `SQLException` của JDBC 4 với một vài kiểm tra bổ sung, và có fallback sang kiểm tra `SQLState` thông qua `SQLStateSQLExceptionTranslator`. Điều này thường đủ cho truy cập cơ sở dữ liệu phổ biến và không yêu cầu phát hiện theo nhà cung cấp. Để tương thích ngược, hãy cân nhắc dùng `SQLErrorCodeSQLExceptionTranslator` như mô tả bên dưới, có thể kèm ánh xạ mã lỗi tùy chỉnh.

`SQLErrorCodeSQLExceptionTranslator` là implementation của `SQLExceptionTranslator` được dùng mặc định khi có một file tên `sql-error-codes.xml` ở gốc classpath. Implementation này dùng các mã cụ thể của nhà cung cấp. Nó chính xác hơn chuyển đổi dựa trên `SQLState` hoặc subclass `SQLException`. Việc chuyển đổi mã lỗi dựa trên các mã được lưu trong một class kiểu JavaBean tên `SQLErrorCodes`. Class này được tạo và điền dữ liệu bởi một `SQLErrorCodesFactory`, mà (như tên gọi) là một factory để tạo `SQLErrorCodes` dựa trên nội dung của một file cấu hình tên `sql-error-codes.xml`. File này được điền các mã của nhà cung cấp và dựa trên `DatabaseProductName` lấy từ `DatabaseMetaData`. Các mã cho cơ sở dữ liệu thực tế bạn đang dùng sẽ được sử dụng.

`SQLErrorCodeSQLExceptionTranslator` áp dụng các quy tắc so khớp theo thứ tự sau:

* Mọi chuyển đổi tùy chỉnh được hiện thực bởi một subclass. Thông thường, `SQLErrorCodeSQLExceptionTranslator` cụ thể được cung cấp sẵn được dùng, nên quy tắc này không áp dụng. Nó chỉ áp dụng nếu bạn thực sự cung cấp một implementation subclass.
* Mọi implementation tùy chỉnh của interface `SQLExceptionTranslator` được cung cấp làm property `customSqlExceptionTranslator` của class `SQLErrorCodes`.
* Danh sách các instance của class `CustomSQLErrorCodesTranslation` (được cung cấp cho property `customTranslations` của class `SQLErrorCodes`) được tìm kiếm để khớp.
* So khớp mã lỗi được áp dụng.
* Dùng bộ chuyển đổi fallback. `SQLExceptionSubclassTranslator` là bộ chuyển đổi fallback mặc định. Nếu chuyển đổi này không có sẵn, bộ chuyển đổi fallback tiếp theo là `SQLStateSQLExceptionTranslator`.

> **Ghi chú (Note)**
>
> `SQLErrorCodesFactory` được dùng mặc định để định nghĩa mã lỗi và chuyển đổi exception tùy chỉnh. Chúng được tìm trong một file tên `sql-error-codes.xml` từ classpath, và instance `SQLErrorCodes` khớp được xác định dựa trên tên cơ sở dữ liệu từ metadata của cơ sở dữ liệu đang dùng.

Bạn có thể kế thừa `SQLErrorCodeSQLExceptionTranslator`, như ví dụ sau:

**Java**

```java
public class CustomSQLErrorCodesTranslator extends SQLErrorCodeSQLExceptionTranslator {

	protected DataAccessException customTranslate(String task, String sql, SQLException sqlEx) {
		if (sqlEx.getErrorCode() == -12345) {
			return new DeadlockLoserDataAccessException(task, sqlEx);
		}
		return null;
	}
}
```

**Kotlin**

```kotlin
class CustomSQLErrorCodesTranslator : SQLErrorCodeSQLExceptionTranslator() {

	override fun customTranslate(task: String, sql: String?, sqlEx: SQLException): DataAccessException? {
		if (sqlEx.errorCode == -12345) {
			return DeadlockLoserDataAccessException(task, sqlEx)
		}
		return null
	}
}
```

Trong ví dụ trên, mã lỗi cụ thể (`-12345`) được chuyển đổi, trong khi các lỗi khác được để bộ chuyển đổi mặc định chuyển đổi. Để dùng bộ chuyển đổi tùy chỉnh này, bạn phải truyền nó cho `JdbcTemplate` thông qua method `setExceptionTranslator`, và bạn phải dùng `JdbcTemplate` này cho mọi xử lý truy cập dữ liệu cần tới bộ chuyển đổi này. Ví dụ sau cho thấy cách bạn có thể dùng bộ chuyển đổi tùy chỉnh này:

**Java**

```java
private JdbcTemplate jdbcTemplate;

public void setDataSource(DataSource dataSource) {
	// create a JdbcTemplate and set data source
	this.jdbcTemplate = new JdbcTemplate();
	this.jdbcTemplate.setDataSource(dataSource);

	// create a custom translator and set the DataSource for the default translation lookup
	CustomSQLErrorCodesTranslator tr = new CustomSQLErrorCodesTranslator();
	tr.setDataSource(dataSource);
	this.jdbcTemplate.setExceptionTranslator(tr);
}

public void updateShippingCharge(long orderId, long pct) {
	// use the prepared JdbcTemplate for this update
	this.jdbcTemplate.update("update orders" +
		" set shipping_charge = shipping_charge * ? / 100" +
		" where id = ?", pct, orderId);
}
```

**Kotlin**

```kotlin
// create a JdbcTemplate and set data source
private val jdbcTemplate = JdbcTemplate(dataSource).apply {
	// create a custom translator and set the DataSource for the default translation lookup
	exceptionTranslator = CustomSQLErrorCodesTranslator().apply {
		this.dataSource = dataSource
	}
}

fun updateShippingCharge(orderId: Long, pct: Long) {
	// use the prepared JdbcTemplate for this update
	this.jdbcTemplate!!.update("update orders" +
			" set shipping_charge = shipping_charge * ? / 100" +
			" where id = ?", pct, orderId)
}
```

Bộ chuyển đổi tùy chỉnh được truyền một data source để tra cứu mã lỗi trong `sql-error-codes.xml`.

<a id="jdbc-statements-executing"></a>
## Chạy câu lệnh (Running Statements)

Chạy một câu lệnh SQL cần rất ít code. Bạn cần một `DataSource` và một `JdbcTemplate`, bao gồm các method tiện lợi được cung cấp kèm `JdbcTemplate`. Ví dụ sau cho thấy những gì bạn cần đưa vào cho một class tối thiểu nhưng đầy đủ chức năng, tạo một bảng mới:

**Java**

```java
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public class ExecuteAStatement {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public void doExecute() {
		this.jdbcTemplate.execute("create table mytable (id integer, name varchar(100))");
	}
}
```

**Kotlin**

```kotlin
import javax.sql.DataSource
import org.springframework.jdbc.core.JdbcTemplate

class ExecuteAStatement(dataSource: DataSource) {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	fun doExecute() {
		jdbcTemplate.execute("create table mytable (id integer, name varchar(100))")
	}
}
```

<a id="jdbc-statements-querying"></a>
## Chạy truy vấn (Running Queries)

Một số method truy vấn trả về một giá trị duy nhất. Để lấy một số đếm hoặc một giá trị cụ thể từ một hàng, hãy dùng `queryForObject(..)`. Method này chuyển `Type` JDBC được trả về sang class Java được truyền vào làm đối số. Nếu việc chuyển đổi kiểu không hợp lệ, một `InvalidDataAccessApiUsageException` được ném ra. Ví dụ sau chứa hai method truy vấn, một cho `int` và một truy vấn `String`:

**Java**

```java
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public class RunAQuery {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public int getCount() {
		return this.jdbcTemplate.queryForObject("select count(*) from mytable", Integer.class);
	}

	public String getName() {
		return this.jdbcTemplate.queryForObject("select name from mytable", String.class);
	}
}
```

**Kotlin**

```kotlin
import javax.sql.DataSource
import org.springframework.jdbc.core.JdbcTemplate

class RunAQuery(dataSource: DataSource) {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	val count: Int
		get() = jdbcTemplate.queryForObject("select count(*) from mytable")!!

	val name: String?
		get() = jdbcTemplate.queryForObject("select name from mytable")
}
```

Ngoài các method truy vấn kết quả đơn, một số method trả về một list với một mục cho mỗi hàng mà truy vấn trả về. Method chung nhất là `queryForList(..)`, trả về một `List` trong đó mỗi phần tử là một `Map` chứa một mục cho mỗi cột, dùng tên cột làm key. Nếu bạn thêm một method vào ví dụ trên để lấy danh sách tất cả các hàng, nó có thể như sau:

**Java**

```java
private JdbcTemplate jdbcTemplate;

public void setDataSource(DataSource dataSource) {
	this.jdbcTemplate = new JdbcTemplate(dataSource);
}

public List<Map<String, Object>> getList() {
	return this.jdbcTemplate.queryForList("select * from mytable");
}
```

**Kotlin**

```kotlin
private val jdbcTemplate = JdbcTemplate(dataSource)

fun getList(): List<Map<String, Any>> {
	return jdbcTemplate.queryForList("select * from mytable")
}
```

List được trả về sẽ giống như sau:

```text
[{name=Bob, id=1}, {name=Mary, id=2}]
```

<a id="jdbc-updates"></a>
## Cập nhật cơ sở dữ liệu (Updating the Database)

Ví dụ sau cập nhật một cột cho một khóa chính nhất định:

**Java**

```java
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public class ExecuteAnUpdate {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public void setName(int id, String name) {
		this.jdbcTemplate.update("update mytable set name = ? where id = ?", name, id);
	}
}
```

**Kotlin**

```kotlin
import javax.sql.DataSource
import org.springframework.jdbc.core.JdbcTemplate

class ExecuteAnUpdate(dataSource: DataSource) {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	fun setName(id: Int, name: String) {
		jdbcTemplate.update("update mytable set name = ? where id = ?", name, id)
	}
}
```

Trong ví dụ trên, một câu lệnh SQL có các placeholder cho tham số hàng. Bạn có thể truyền các giá trị tham số dưới dạng varargs hoặc, thay vào đó, dưới dạng một mảng object. Vì vậy, bạn nên bọc tường minh các kiểu nguyên thủy trong các class wrapper tương ứng, hoặc dùng auto-boxing.

<a id="jdbc-auto-generated-keys"></a>
## Lấy khóa tự sinh (Retrieving Auto-generated Keys)

Một method tiện lợi `update()` hỗ trợ lấy các khóa chính do cơ sở dữ liệu sinh ra. Hỗ trợ này là một phần của chuẩn JDBC 3.0. Xem Chương 13.6 của đặc tả để biết chi tiết. Method nhận một `PreparedStatementCreator` làm đối số đầu tiên, và đây là cách chỉ định câu lệnh insert cần thiết. Đối số còn lại là một `KeyHolder`, chứa khóa được sinh ra khi update trả về thành công. Không có một cách chuẩn duy nhất để tạo một `PreparedStatement` phù hợp (điều này giải thích vì sao signature của method lại như vậy). Ví dụ sau hoạt động trên Oracle nhưng có thể không hoạt động trên các nền tảng khác:

**Java**

```java
final String INSERT_SQL = "insert into my_test (name) values(?)";
final String name = "Rob";

KeyHolder keyHolder = new GeneratedKeyHolder();
jdbcTemplate.update(connection -> {
	PreparedStatement ps = connection.prepareStatement(INSERT_SQL, new String[] { "id" });
	ps.setString(1, name);
	return ps;
}, keyHolder);

// keyHolder.getKey() now contains the generated key
```

**Kotlin**

```kotlin
val INSERT_SQL = "insert into my_test (name) values(?)"
val name = "Rob"

val keyHolder = GeneratedKeyHolder()
jdbcTemplate.update({
	it.prepareStatement (INSERT_SQL, arrayOf("id")).apply { setString(1, name) }
}, keyHolder)

// keyHolder.getKey() now contains the generated key
```

