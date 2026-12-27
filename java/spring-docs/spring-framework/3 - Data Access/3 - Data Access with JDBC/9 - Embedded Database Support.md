# Hỗ trợ cơ sở dữ liệu nhúng (Embedded Database Support)

> Nguồn: [Embedded Database Support](https://docs.spring.io/spring-framework/reference/data-access/jdbc/embedded-database-support.html) (Spring Framework 7.1.0)

Package `org.springframework.jdbc.datasource.embedded` cung cấp hỗ trợ cho các engine cơ sở dữ liệu Java nhúng. Hỗ trợ cho [HSQL](https://www.hsqldb.org) và [H2](https://www.h2database.com) được cung cấp sẵn. Bạn cũng có thể dùng một API có thể mở rộng để cắm thêm các kiểu cơ sở dữ liệu nhúng và implementation `DataSource` mới.

<a id="jdbc-why-embedded-database"></a>
## Vì sao dùng cơ sở dữ liệu nhúng? (Why Use an Embedded Database?)

Một cơ sở dữ liệu nhúng có thể hữu ích trong giai đoạn phát triển của dự án nhờ bản chất gọn nhẹ của nó. Các lợi ích bao gồm dễ cấu hình, thời gian khởi động nhanh, dễ test, và khả năng phát triển nhanh SQL trong quá trình phát triển.

<a id="jdbc-embedded-database"></a>
## Tạo một cơ sở dữ liệu nhúng (Creating an Embedded Database)

Bạn có thể phơi bày một instance cơ sở dữ liệu nhúng dưới dạng bean như ví dụ sau:

**Java**

```java
@Bean
DataSource dataSource() {
	return new EmbeddedDatabaseBuilder()
			.generateUniqueName(true)
			.setType(EmbeddedDatabaseType.H2)
			.addScripts("schema.sql", "test-data.sql")
			.build();
}
```

**Kotlin**

```kotlin
@Bean
fun dataSource() = EmbeddedDatabaseBuilder()
	.generateUniqueName(true)
	.setType(EmbeddedDatabaseType.H2)
	.addScripts("schema.sql", "test-data.sql")
	.build()
```

**Xml**

```xml
<jdbc:embedded-database id="dataSource" generate-name="true" type="H2">
	<jdbc:script location="classpath:schema.sql"/>
	<jdbc:script location="classpath:test-data.sql"/>
</jdbc:embedded-database>
```

Cấu hình trên tạo một cơ sở dữ liệu H2 nhúng được điền dữ liệu bằng SQL từ các resource `schema.sql` và `test-data.sql` ở gốc classpath. Ngoài ra, như một thực hành tốt nhất, cơ sở dữ liệu nhúng được gán một tên được sinh duy nhất. Cơ sở dữ liệu nhúng được cung cấp cho Spring container dưới dạng một bean kiểu `javax.sql.DataSource`, sau đó có thể được tiêm vào các data access object khi cần.

Xem [javadoc của `EmbeddedDatabaseBuilder`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/embedded/EmbeddedDatabaseBuilder.html) để biết thêm chi tiết về mọi tùy chọn được hỗ trợ.

<a id="jdbc-embedded-database-types"></a>
## Chọn kiểu cơ sở dữ liệu nhúng (Selecting the Embedded Database Type)

Mục này trình bày cách chọn một trong ba cơ sở dữ liệu nhúng mà Spring hỗ trợ. Nó gồm các chủ đề sau:

* [Dùng HSQL](#jdbc-embedded-database-using-HSQL)
* [Dùng H2](#jdbc-embedded-database-using-H2)

<a id="jdbc-embedded-database-using-HSQL"></a>
### Dùng HSQL (Using HSQL)

Spring hỗ trợ HSQL 1.8.0 trở lên. HSQL là cơ sở dữ liệu nhúng mặc định nếu không có kiểu nào được chỉ định tường minh. Để chỉ định HSQL tường minh, đặt thuộc tính `type` của thẻ `embedded-database` thành `HSQL`. Nếu bạn dùng builder API, gọi method `setType(EmbeddedDatabaseType)` với `EmbeddedDatabaseType.HSQL`.

<a id="jdbc-embedded-database-using-H2"></a>
### Dùng H2 (Using H2)

Spring hỗ trợ cơ sở dữ liệu H2. Để bật H2, đặt thuộc tính `type` của thẻ `embedded-database` thành `H2`. Nếu bạn dùng builder API, gọi method `setType(EmbeddedDatabaseType)` với `EmbeddedDatabaseType.H2`.

<a id="jdbc-embedded-database-types-custom"></a>
## Tùy biến kiểu cơ sở dữ liệu nhúng (Customizing the Embedded Database Type)

Dù mỗi kiểu được hỗ trợ đều đi kèm các thiết lập kết nối mặc định, vẫn có thể tùy biến chúng nếu cần. Ví dụ sau dùng H2 với một driver tùy chỉnh:

**Java**

```java
@Configuration
public class DataSourceConfig {

	@Bean
	public DataSource dataSource() {
		return new EmbeddedDatabaseBuilder()
				.setDatabaseConfigurer(EmbeddedDatabaseConfigurers
						.customizeConfigurer(H2, this::customize))
				.addScript("schema.sql")
				.build();
	}

	private EmbeddedDatabaseConfigurer customize(EmbeddedDatabaseConfigurer defaultConfigurer) {
		return new EmbeddedDatabaseConfigurerDelegate(defaultConfigurer) {
			@Override
			public void configureConnectionProperties(ConnectionProperties properties, String databaseName) {
				super.configureConnectionProperties(properties, databaseName);
				properties.setDriverClass(CustomDriver.class);
			}
		};
	}
}
```

**Kotlin**

```kotlin
@Configuration
class DataSourceConfig {

	@Bean
	fun dataSource(): DataSource {
		return EmbeddedDatabaseBuilder()
			.setDatabaseConfigurer(EmbeddedDatabaseConfigurers
				.customizeConfigurer(EmbeddedDatabaseType.H2) { this.customize(it) })
			.addScript("schema.sql")
			.build()
	}

	private fun customize(defaultConfigurer: EmbeddedDatabaseConfigurer): EmbeddedDatabaseConfigurer {
		return object : EmbeddedDatabaseConfigurerDelegate(defaultConfigurer) {
			override fun configureConnectionProperties(
				properties: ConnectionProperties,
				databaseName: String
			) {
				super.configureConnectionProperties(properties, databaseName)
				properties.setDriverClass(CustomDriver::class.java)
			}
		}
	}
}
```

<a id="jdbc-embedded-database-dao-testing"></a>
## Test logic truy cập dữ liệu với cơ sở dữ liệu nhúng (Testing Data Access Logic with an Embedded Database)

Cơ sở dữ liệu nhúng cung cấp một cách gọn nhẹ để test code truy cập dữ liệu. Ví dụ tiếp theo là một template integration test truy cập dữ liệu dùng cơ sở dữ liệu nhúng. Dùng template như vậy có thể hữu ích cho các trường hợp dùng một lần khi cơ sở dữ liệu nhúng không cần được tái sử dụng giữa các class test. Tuy nhiên, nếu bạn muốn tạo một cơ sở dữ liệu nhúng được dùng chung trong một test suite, hãy cân nhắc dùng [Spring TestContext Framework](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework.html) và cấu hình cơ sở dữ liệu nhúng như một bean trong `ApplicationContext` của Spring như mô tả trong [Tạo một cơ sở dữ liệu nhúng](#jdbc-embedded-database). Listing sau cho thấy template test:

**Java**

```java
public class DataAccessIntegrationTestTemplate {

	private EmbeddedDatabase db;

	@BeforeEach
	public void setUp() {
		// creates an HSQL in-memory database populated from default scripts
		// classpath:schema.sql and classpath:data.sql
		db = new EmbeddedDatabaseBuilder()
				.generateUniqueName(true)
				.addDefaultScripts()
				.build();
	}

	@Test
	public void testDataAccess() {
		JdbcTemplate template = new JdbcTemplate(db);
		template.query( /* ... */ );
	}

	@AfterEach
	public void tearDown() {
		db.shutdown();
	}

}
```

**Kotlin**

```kotlin
class DataAccessIntegrationTestTemplate {

	private lateinit var db: EmbeddedDatabase

	@BeforeEach
	fun setUp() {
		// creates an HSQL in-memory database populated from default scripts
		// classpath:schema.sql and classpath:data.sql
		db = EmbeddedDatabaseBuilder()
				.generateUniqueName(true)
				.addDefaultScripts()
				.build()
	}

	@Test
	fun testDataAccess() {
		val template = JdbcTemplate(db)
		template.query( /* ... */)
	}

	@AfterEach
	fun tearDown() {
		db.shutdown()
	}
}
```

<a id="jdbc-embedded-database-unique-names"></a>
## Sinh tên duy nhất cho cơ sở dữ liệu nhúng (Generating Unique Names for Embedded Databases)

Các đội phát triển thường gặp lỗi với cơ sở dữ liệu nhúng nếu test suite vô tình cố tạo lại thêm các instance của cùng một cơ sở dữ liệu. Điều này có thể xảy ra khá dễ dàng nếu một file cấu hình XML hoặc class `@Configuration` chịu trách nhiệm tạo một cơ sở dữ liệu nhúng và cấu hình tương ứng sau đó được tái sử dụng qua nhiều kịch bản test trong cùng test suite (tức là trong cùng tiến trình JVM) — ví dụ, các integration test với cơ sở dữ liệu nhúng mà cấu hình `ApplicationContext` chỉ khác nhau ở các bean definition profile nào đang hoạt động.

Nguyên nhân gốc của các lỗi như vậy là `EmbeddedDatabaseFactory` của Spring (được dùng nội bộ bởi cả phần tử namespace XML `<jdbc:embedded-database>` lẫn `EmbeddedDatabaseBuilder` cho cấu hình Java) đặt tên cơ sở dữ liệu nhúng là `testdb` nếu không được chỉ định khác. Với trường hợp `<jdbc:embedded-database>`, cơ sở dữ liệu nhúng thường được gán một tên bằng `id` của bean (thường là thứ gì đó như `dataSource`). Vì vậy, các lần cố tạo cơ sở dữ liệu nhúng tiếp theo không tạo ra cơ sở dữ liệu mới. Thay vào đó, cùng URL kết nối JDBC được tái sử dụng, và các lần cố tạo một cơ sở dữ liệu nhúng mới thực ra trỏ tới một cơ sở dữ liệu nhúng hiện có được tạo từ cùng cấu hình.

Để giải quyết vấn đề phổ biến này, Spring Framework 4.2 cung cấp hỗ trợ sinh tên duy nhất cho cơ sở dữ liệu nhúng. Để bật việc dùng tên được sinh, hãy dùng một trong các tùy chọn sau.

* `EmbeddedDatabaseFactory.setGenerateUniqueDatabaseName()`
* `EmbeddedDatabaseBuilder.generateUniqueName()`
* `<jdbc:embedded-database generate-name="true" … >`

<a id="jdbc-embedded-database-extension"></a>
## Mở rộng hỗ trợ cơ sở dữ liệu nhúng (Extending the Embedded Database Support)

Bạn có thể mở rộng hỗ trợ cơ sở dữ liệu nhúng của Spring JDBC theo hai cách:

* Implement `EmbeddedDatabaseConfigurer` để hỗ trợ một kiểu cơ sở dữ liệu nhúng mới.
* Implement `DataSourceFactory` để hỗ trợ một implementation `DataSource` mới, như một connection pool để quản lý các kết nối cơ sở dữ liệu nhúng.

Chúng tôi khuyến khích bạn đóng góp các phần mở rộng cho cộng đồng Spring tại [GitHub Issues](https://github.com/spring-projects/spring-framework/issues).
