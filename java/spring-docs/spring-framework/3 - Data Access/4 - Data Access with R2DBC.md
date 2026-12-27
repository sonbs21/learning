# Truy cập dữ liệu với R2DBC (Data Access with R2DBC)

> Nguồn: [Data Access with R2DBC](https://docs.spring.io/spring-framework/reference/data-access/r2dbc.html) (Spring Framework 7.1.0)

[R2DBC](https://r2dbc.io) ("Reactive Relational Database Connectivity") là một nỗ lực đặc tả do cộng đồng dẫn dắt nhằm chuẩn hóa việc truy cập cơ sở dữ liệu SQL bằng các mẫu reactive.

<a id="r2dbc-packages"></a>
## Cây phân cấp package (Package Hierarchy)

Framework abstraction R2DBC của Spring Framework gồm hai package khác nhau:

* `core`: Package `org.springframework.r2dbc.core` chứa class `DatabaseClient` cùng nhiều class liên quan. Xem [Dùng các class R2DBC cốt lõi để điều khiển xử lý R2DBC cơ bản và xử lý lỗi](#r2dbc-core).
* `connection`: Package `org.springframework.r2dbc.connection` chứa một class tiện ích để truy cập `ConnectionFactory` dễ dàng và nhiều implementation `ConnectionFactory` đơn giản mà bạn có thể dùng để test và chạy R2DBC không sửa đổi. Xem [Điều khiển kết nối cơ sở dữ liệu](#r2dbc-connections).

<a id="r2dbc-core"></a>
## Dùng các class R2DBC cốt lõi để điều khiển xử lý R2DBC cơ bản và xử lý lỗi (Using the R2DBC Core Classes to Control Basic R2DBC Processing and Error Handling)

Mục này trình bày cách dùng các class R2DBC cốt lõi để điều khiển xử lý R2DBC cơ bản, bao gồm cả xử lý lỗi. Nó gồm các chủ đề sau:

* [Dùng `DatabaseClient`](#r2dbc-DatabaseClient)
* [Thực thi câu lệnh](#r2dbc-DatabaseClient-examples-statement)
* [Truy vấn (`SELECT`)](#r2dbc-DatabaseClient-examples-query)
* [Cập nhật (`INSERT`, `UPDATE` và `DELETE`) với `DatabaseClient`](#r2dbc-DatabaseClient-examples-update)
* [Statement Filter](#r2dbc-DatabaseClient-filter)
* [Lấy khóa tự sinh](#r2dbc-auto-generated-keys)

<a id="r2dbc-DatabaseClient"></a>
### Dùng `DatabaseClient` (Using `DatabaseClient`)

`DatabaseClient` là class trung tâm trong package R2DBC core. Nó xử lý việc tạo và giải phóng resource, giúp tránh các lỗi phổ biến như quên đóng connection. Nó thực hiện các tác vụ cơ bản của luồng làm việc R2DBC cốt lõi (như tạo và thực thi statement), để code ứng dụng cung cấp SQL và trích xuất kết quả. Class `DatabaseClient`:

* Chạy các truy vấn SQL
* Cập nhật statement và lời gọi stored procedure
* Thực hiện duyệt qua các instance `Result`
* Bắt các exception R2DBC và chuyển chúng sang cây phân cấp exception chung, giàu thông tin hơn, được định nghĩa trong package `org.springframework.dao`. (Xem [Cây phân cấp Exception nhất quán](2%20-%20DAO%20Support.md#dao-exceptions).)

Client có một API fluent, mang phong cách hàm, dùng các kiểu reactive để kết hợp theo cách khai báo.

Khi dùng `DatabaseClient` cho code của mình, bạn chỉ cần implement các interface `java.util.function`, cho chúng một hợp đồng được định nghĩa rõ ràng. Với một `Connection` do class `DatabaseClient` cung cấp, một callback `Function` tạo ra một `Publisher`. Điều tương tự đúng với các hàm ánh xạ trích xuất kết quả `Row`.

Bạn có thể dùng `DatabaseClient` trong một implementation DAO bằng cách khởi tạo trực tiếp với một tham chiếu `ConnectionFactory`, hoặc bạn có thể cấu hình nó trong Spring IoC container và đưa nó cho các DAO dưới dạng tham chiếu bean.

Cách đơn giản nhất để tạo một object `DatabaseClient` là thông qua một static factory method, như sau:

**Java**

```java
DatabaseClient client = DatabaseClient.create(connectionFactory);
```

**Kotlin**

```kotlin
val client = DatabaseClient.create(connectionFactory)
```

> **Ghi chú (Note)**
>
> `ConnectionFactory` luôn nên được cấu hình như một bean trong Spring IoC container.

Method trên tạo một `DatabaseClient` với thiết lập mặc định.

Bạn cũng có thể lấy một instance `Builder` từ `DatabaseClient.builder()`. Bạn có thể tùy biến client bằng cách gọi các method sau:

* `….bindMarkers(…)`: Cung cấp một `BindMarkersFactory` cụ thể để cấu hình việc chuyển đổi tham số có tên sang bind marker của cơ sở dữ liệu.
* `….executeFunction(…)`: Đặt `ExecuteFunction` quyết định cách các object `Statement` được chạy.
* `….namedParameters(false)`: Tắt việc mở rộng tham số có tên. Mặc định được bật.

> **Mẹo (Tip)**
>
> Dialect được phân giải bởi [`BindMarkersFactoryResolver`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/r2dbc/core/binding/BindMarkersFactoryResolver.html) từ một `ConnectionFactory`, thường bằng cách kiểm tra `ConnectionFactoryMetadata`. Bạn có thể để Spring tự động phát hiện `BindMarkersFactory` của mình bằng cách đăng ký một class implement `org.springframework.r2dbc.core.binding.BindMarkersFactoryResolver$BindMarkerFactoryProvider` thông qua `META-INF/spring.factories`. `BindMarkersFactoryResolver` phát hiện các implementation bind marker provider từ classpath bằng `SpringFactoriesLoader` của Spring.

Các cơ sở dữ liệu hiện được hỗ trợ là:

* H2
* MariaDB
* Microsoft SQL Server
* MySQL
* Postgres

Mọi câu SQL do class này phát ra đều được ghi log ở mức `DEBUG` dưới category tương ứng với tên class đầy đủ của instance client (thường là `DefaultDatabaseClient`). Ngoài ra, mỗi lần thực thi đăng ký một checkpoint trong chuỗi reactive để hỗ trợ debug.

Các mục sau đưa ra một số ví dụ về cách dùng `DatabaseClient`. Các ví dụ này không phải danh sách đầy đủ mọi chức năng được `DatabaseClient` phơi bày. Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/r2dbc/core/DatabaseClient.html) đi kèm để biết điều đó.

<a id="r2dbc-DatabaseClient-examples-statement"></a>
#### Thực thi câu lệnh (Executing Statements)

`DatabaseClient` cung cấp chức năng cơ bản để chạy một câu lệnh. Ví dụ sau cho thấy những gì bạn cần đưa vào cho code tối thiểu nhưng đầy đủ chức năng, tạo một bảng mới:

**Java**

```java
Mono<Void> completion = client.sql("CREATE TABLE person (id VARCHAR(255) PRIMARY KEY, name VARCHAR(255), age INTEGER);")
		.then();
```

**Kotlin**

```kotlin
client.sql("CREATE TABLE person (id VARCHAR(255) PRIMARY KEY, name VARCHAR(255), age INTEGER);")
		.await()
```

`DatabaseClient` được thiết kế để dùng tiện lợi, theo phong cách fluent. Nó phơi bày các method trung gian, tiếp nối và kết thúc ở mỗi giai đoạn của đặc tả thực thi. Ví dụ trên dùng `then()` để trả về một `Publisher` hoàn tất, hoàn tất ngay khi truy vấn (hoặc các truy vấn, nếu câu SQL chứa nhiều câu lệnh) hoàn tất.

> **Ghi chú (Note)**
>
> `execute(…)` chấp nhận hoặc chuỗi truy vấn SQL, hoặc một `Supplier<String>` truy vấn để trì hoãn việc tạo truy vấn thực tế cho tới lúc thực thi.

<a id="r2dbc-DatabaseClient-examples-query"></a>
#### Truy vấn (`SELECT`) (Querying (`SELECT`))

Các truy vấn SQL có thể trả về giá trị qua các object `Row` hoặc số hàng bị ảnh hưởng. `DatabaseClient` có thể trả về số hàng được cập nhật hoặc chính các hàng, tùy thuộc vào truy vấn được phát ra.

Truy vấn sau lấy các cột `id` và `name` từ một bảng:

**Java**

```java
Mono<Map<String, Object>> first = client.sql("SELECT id, name FROM person")
		.fetch().first();
```

**Kotlin**

```kotlin
val first = client.sql("SELECT id, name FROM person")
		.fetch().awaitSingle()
```

Truy vấn sau dùng một biến bind:

**Java**

```java
Mono<Map<String, Object>> first = client.sql("SELECT id, name FROM person WHERE first_name = :fn")
		.bind("fn", "Joe")
		.fetch().first();
```

**Kotlin**

```kotlin
val first = client.sql("SELECT id, name FROM person WHERE first_name = :fn")
		.bind("fn", "Joe")
		.fetch().awaitSingle()
```

Có thể bạn đã để ý cách dùng `fetch()` trong ví dụ trên. `fetch()` là một toán tử tiếp nối cho phép bạn chỉ định lượng dữ liệu bạn muốn tiêu thụ.

Gọi `first()` trả về hàng đầu tiên từ kết quả và bỏ các hàng còn lại. Bạn có thể tiêu thụ dữ liệu bằng các toán tử sau:

* `first()` trả về hàng đầu tiên của toàn bộ kết quả. Biến thể Kotlin Coroutine của nó tên là `awaitSingle()` cho giá trị trả về non-nullable và `awaitSingleOrNull()` nếu giá trị là tùy chọn.
* `one()` trả về đúng một kết quả và thất bại nếu kết quả chứa nhiều hàng hơn. Khi dùng Kotlin Coroutines, `awaitOne()` cho đúng một giá trị hoặc `awaitOneOrNull()` nếu giá trị có thể là `null`.
* `all()` trả về mọi hàng của kết quả. Khi dùng Kotlin Coroutines, dùng `flow()`.
* `rowsUpdated()` trả về số hàng bị ảnh hưởng (số đếm `INSERT`/`UPDATE`/`DELETE`). Biến thể Kotlin Coroutine của nó tên là `awaitRowsUpdated()`.

Nếu không chỉ định thêm chi tiết ánh xạ, các truy vấn trả về kết quả dạng bảng dưới dạng `Map` với key là tên cột không phân biệt hoa thường, ánh xạ tới giá trị cột của chúng.

Bạn có thể kiểm soát việc ánh xạ kết quả bằng cách cung cấp một `Function<Row, T>` được gọi cho mỗi `Row` để nó có thể trả về các giá trị tùy ý (giá trị đơn, collection và map, và object).

Ví dụ sau trích xuất cột `name` và phát ra giá trị của nó:

**Java**

```java
Flux<String> names = client.sql("SELECT name FROM person")
		.map(row -> row.get("name", String.class))
		.all();
```

**Kotlin**

```kotlin
val names = client.sql("SELECT name FROM person")
		.map{ row: Row -> row.get("name", String.class) }
		.flow()
```

Ngoài ra, có một cách viết tắt để ánh xạ tới một giá trị đơn:

```java
	Flux<String> names = client.sql("SELECT name FROM person")
			.mapValue(String.class)
			.all();
```

Hoặc bạn có thể ánh xạ tới một object kết quả với bean property hoặc record component:

```java
	// assuming a name property on Person
	Flux<Person> persons = client.sql("SELECT name FROM person")
			.mapProperties(Person.class)
			.all();
```

> **Còn `null` thì sao? (What about `null`?)**
>
> Kết quả của cơ sở dữ liệu quan hệ có thể chứa giá trị `null`. Đặc tả Reactive Streams cấm phát ra giá trị `null`. Yêu cầu đó buộc phải xử lý `null` đúng cách trong hàm trích xuất. Dù bạn có thể lấy giá trị `null` từ một `Row`, bạn không được phát ra một giá trị `null`. Bạn phải bọc mọi giá trị `null` trong một object (ví dụ, `Optional` cho giá trị đơn) để đảm bảo một giá trị `null` không bao giờ được hàm trích xuất trả về trực tiếp.

<a id="r2dbc-DatabaseClient-examples-update"></a>
#### Cập nhật (`INSERT`, `UPDATE` và `DELETE`) với `DatabaseClient` (Updating (`INSERT`, `UPDATE`, and `DELETE`) with `DatabaseClient`)

Khác biệt duy nhất của các câu lệnh sửa đổi là chúng thường không trả về dữ liệu dạng bảng, nên bạn dùng `rowsUpdated()` để tiêu thụ kết quả.

Ví dụ sau cho thấy một câu lệnh `UPDATE` trả về số hàng được cập nhật:

**Java**

```java
Mono<Integer> affectedRows = client.sql("UPDATE person SET first_name = :fn")
		.bind("fn", "Joe")
		.fetch().rowsUpdated();
```

**Kotlin**

```kotlin
val affectedRows = client.sql("UPDATE person SET first_name = :fn")
		.bind("fn", "Joe")
		.fetch().awaitRowsUpdated()
```

<a id="r2dbc-DatabaseClient-named-parameters"></a>
#### Bind giá trị vào truy vấn (Binding Values to Queries)

Một ứng dụng điển hình cần các câu lệnh SQL được tham số hóa để chọn hoặc cập nhật các hàng theo một đầu vào nào đó. Đó thường là các câu lệnh `SELECT` bị ràng buộc bởi một mệnh đề `WHERE` hoặc các câu lệnh `INSERT` và `UPDATE` nhận tham số đầu vào. Các câu lệnh được tham số hóa mang nguy cơ SQL injection nếu tham số không được escape đúng cách. `DatabaseClient` tận dụng API `bind` của R2DBC để loại bỏ nguy cơ SQL injection cho các tham số truy vấn. Bạn có thể cung cấp một câu lệnh SQL được tham số hóa với toán tử `execute(…)` và bind tham số vào `Statement` thực tế. R2DBC driver của bạn sau đó chạy câu lệnh bằng prepared statement và thay thế tham số.

Việc bind tham số hỗ trợ hai chiến lược bind:

* Theo chỉ số (By Index), dùng chỉ số tham số bắt đầu từ không.
* Theo tên (By Name), dùng tên placeholder.

Ví dụ sau cho thấy việc bind tham số cho một truy vấn:

```java
	db.sql("INSERT INTO person (id, name, age) VALUES(:id, :name, :age)")
			.bind("id", "joe")
			.bind("name", "Joe")
			.bind("age", 34);
```

Ngoài ra, bạn có thể truyền vào một map tên và giá trị:

```java
	Map<String, Object> params = new LinkedHashMap<>();
	params.put("id", "joe");
	params.put("name", "Joe");
	params.put("age", 34);
	db.sql("INSERT INTO person (id, name, age) VALUES(:id, :name, :age)")
			.bindValues(params);
```

Hoặc bạn có thể truyền vào một object tham số với bean property hoặc record component:

```java
	// assuming id, name, age properties on Person
	db.sql("INSERT INTO person (id, name, age) VALUES(:id, :name, :age)")
			.bindProperties(new Person("joe", "Joe", 34));
```

Ngoài ra, bạn có thể dùng tham số theo vị trí để bind giá trị vào câu lệnh. Chỉ số bắt đầu từ không.

```java
	db.sql("INSERT INTO person (id, name, age) VALUES(:id, :name, :age)")
			.bind(0, "joe")
			.bind(1, "Joe")
			.bind(2, 34);
```

Trong trường hợp ứng dụng của bạn bind nhiều tham số, có thể đạt được điều tương tự với một lời gọi duy nhất:

```java
	List<?> values = List.of("joe", "Joe", 34);
	db.sql("INSERT INTO person (id, name, age) VALUES(:id, :name, :age)")
			.bindValues(values);
```

> **Bind marker gốc của R2DBC (R2DBC Native Bind Markers)**
>
> R2DBC dùng các bind marker gốc của cơ sở dữ liệu, phụ thuộc vào nhà cung cấp cơ sở dữ liệu thực tế. Ví dụ, Postgres dùng các marker theo chỉ số, như `$1`, `$2`, `$n`. Một ví dụ khác là SQL Server, dùng các bind marker có tên với tiền tố `@`.
>
> Điều này khác với JDBC, vốn yêu cầu `?` làm bind marker. Trong JDBC, các driver thực tế chuyển các bind marker `?` sang marker gốc của cơ sở dữ liệu như một phần của việc thực thi câu lệnh.
>
> Hỗ trợ R2DBC của Spring Framework cho phép bạn dùng bind marker gốc hoặc bind marker có tên với cú pháp `:name`.
>
> Hỗ trợ tham số có tên tận dụng một instance `BindMarkersFactory` để mở rộng các tham số có tên thành bind marker gốc tại thời điểm thực thi truy vấn, mang lại cho bạn một mức độ khả chuyển nhất định của truy vấn giữa các nhà cung cấp cơ sở dữ liệu khác nhau.

Bộ tiền xử lý truy vấn trải các tham số `Collection` có tên thành một chuỗi bind marker để loại bỏ nhu cầu tạo truy vấn động dựa trên số lượng đối số. Các mảng object lồng nhau được mở rộng để cho phép dùng (ví dụ) select list.

Xét truy vấn sau:

```sql
SELECT id, name, state FROM table WHERE (name, age) IN (('John', 35), ('Ann', 50))
```

Truy vấn trên có thể được tham số hóa và chạy như sau:

**Java**

```java
List<Object[]> tuples = new ArrayList<>();
tuples.add(new Object[] {"John", 35});
tuples.add(new Object[] {"Ann",  50});

client.sql("SELECT id, name, state FROM table WHERE (name, age) IN (:tuples)")
		.bind("tuples", tuples);
```

**Kotlin**

```kotlin
val tuples: MutableList<Array<Any>> = ArrayList()
tuples.add(arrayOf("John", 35))
tuples.add(arrayOf("Ann", 50))

client.sql("SELECT id, name, state FROM table WHERE (name, age) IN (:tuples)")
		.bind("tuples", tuples)
```

> **Ghi chú (Note)**
>
> Việc dùng select list phụ thuộc vào nhà cung cấp.

Ví dụ sau cho thấy một biến thể đơn giản hơn dùng vị từ `IN`:

**Java**

```java
client.sql("SELECT id, name, state FROM table WHERE age IN (:ages)")
		.bind("ages", Arrays.asList(35, 50));
```

**Kotlin**

```kotlin
client.sql("SELECT id, name, state FROM table WHERE age IN (:ages)")
		.bind("ages", arrayOf(35, 50))
```

> **Ghi chú (Note)**
>
> Bản thân R2DBC không hỗ trợ các giá trị dạng Collection. Tuy nhiên, việc mở rộng một `List` cho trước trong ví dụ trên vẫn hoạt động với tham số có tên trong hỗ trợ R2DBC của Spring, ví dụ để dùng trong mệnh đề `IN` như trên. Tuy nhiên, việc chèn hoặc cập nhật các cột kiểu mảng (ví dụ, trong Postgres) đòi hỏi một kiểu mảng được R2DBC driver bên dưới hỗ trợ: thường là một mảng Java, ví dụ `String[]` để cập nhật một cột `text[]`. Đừng truyền `Collection<String>` hoặc tương tự làm tham số mảng.

<a id="r2dbc-DatabaseClient-filter"></a>
#### Statement Filter (Statement Filters)

Đôi khi bạn cần tinh chỉnh các tùy chọn trên `Statement` thực tế trước khi nó được chạy. Để làm vậy, đăng ký một `Statement` filter (`StatementFilterFunction`) với `DatabaseClient` để chặn và sửa đổi các statement trong quá trình thực thi, như ví dụ sau:

**Java**

```java
client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter((s, next) -> next.execute(s.returnGeneratedValues("id")))
		.bind("name", …)
		.bind("state", …);
```

**Kotlin**

```kotlin
client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter { s: Statement, next: ExecuteFunction -> next.execute(s.returnGeneratedValues("id")) }
		.bind("name", …)
		.bind("state", …)
```

`DatabaseClient` cũng phơi bày một overload `filter(…)` đơn giản hóa, nhận một `Function<Statement, Statement>`:

**Java**

```java
client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter(statement -> s.returnGeneratedValues("id"));

client.sql("SELECT id, name, state FROM table")
		.filter(statement -> s.fetchSize(25));
```

**Kotlin**

```kotlin
client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter { statement -> s.returnGeneratedValues("id") }

client.sql("SELECT id, name, state FROM table")
		.filter { statement -> s.fetchSize(25) }
```

Các implementation `StatementFilterFunction` cho phép lọc `Statement` và lọc các object `Result`.

<a id="r2dbc-DatabaseClient-idioms"></a>
#### Thực hành tốt nhất với `DatabaseClient` (`DatabaseClient` Best Practices)

Các instance của class `DatabaseClient` là thread-safe sau khi đã được cấu hình. Điều này quan trọng vì nó có nghĩa là bạn có thể cấu hình một instance `DatabaseClient` duy nhất rồi tiêm an toàn tham chiếu dùng chung này vào nhiều DAO (hoặc repository). `DatabaseClient` có trạng thái, ở chỗ nó duy trì một tham chiếu tới một `ConnectionFactory`, nhưng trạng thái này không phải là trạng thái hội thoại.

Một thực hành phổ biến khi dùng class `DatabaseClient` là cấu hình một `ConnectionFactory` trong file cấu hình Spring rồi tiêm bean `ConnectionFactory` dùng chung đó vào các class DAO. `DatabaseClient` được tạo trong setter cho `ConnectionFactory`. Điều này dẫn tới các DAO giống như sau:

**Java**

```java
public class R2dbcCorporateEventDao implements CorporateEventDao {

	private DatabaseClient databaseClient;

	public void setConnectionFactory(ConnectionFactory connectionFactory) {
		this.databaseClient = DatabaseClient.create(connectionFactory);
	}

	// R2DBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

**Kotlin**

```kotlin
class R2dbcCorporateEventDao(connectionFactory: ConnectionFactory) : CorporateEventDao {

	private val databaseClient = DatabaseClient.create(connectionFactory)

	// R2DBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

Một cách thay thế cho cấu hình tường minh là dùng component scanning và hỗ trợ annotation cho dependency injection. Trong trường hợp này, bạn có thể chú thích class bằng `@Component` (khiến nó trở thành ứng viên cho component scanning) và chú thích setter method của `ConnectionFactory` bằng `@Autowired`. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Component (1)
public class R2dbcCorporateEventDao implements CorporateEventDao {

	private DatabaseClient databaseClient;

	@Autowired (2)
	public void setConnectionFactory(ConnectionFactory connectionFactory) {
		this.databaseClient = DatabaseClient.create(connectionFactory); (3)
	}

	// R2DBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

1. Chú thích class bằng `@Component`.
2. Chú thích setter method của `ConnectionFactory` bằng `@Autowired`.
3. Tạo một `DatabaseClient` mới với `ConnectionFactory`.

**Kotlin**

```kotlin
@Component (1)
class R2dbcCorporateEventDao(connectionFactory: ConnectionFactory) : CorporateEventDao { (2)

	private val databaseClient = DatabaseClient(connectionFactory) (3)

	// R2DBC-backed implementations of the methods on the CorporateEventDao follow...
}
```

1. Chú thích class bằng `@Component`.
2. Constructor injection cho `ConnectionFactory`.
3. Tạo một `DatabaseClient` mới với `ConnectionFactory`.

Bất kể bạn chọn dùng (hay không) kiểu khởi tạo template nào ở trên, hiếm khi cần tạo một instance mới của class `DatabaseClient` mỗi lần bạn muốn chạy SQL. Sau khi được cấu hình, một instance `DatabaseClient` là thread-safe. Nếu ứng dụng của bạn truy cập nhiều cơ sở dữ liệu, bạn có thể muốn nhiều instance `DatabaseClient`, điều này đòi hỏi nhiều `ConnectionFactory` và theo đó là nhiều instance `DatabaseClient` được cấu hình khác nhau.

<a id="r2dbc-auto-generated-keys"></a>
## Lấy khóa tự sinh (Retrieving Auto-generated Keys)

Các câu lệnh `INSERT` có thể sinh khóa khi chèn hàng vào một bảng định nghĩa cột auto-increment hoặc identity. Để kiểm soát hoàn toàn tên cột cần sinh, chỉ cần đăng ký một `StatementFilterFunction` yêu cầu khóa được sinh cho cột mong muốn.

**Java**

```java
Mono<Integer> generatedId = client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter(statement -> s.returnGeneratedValues("id"))
		.map(row -> row.get("id", Integer.class))
		.first();

// generatedId emits the generated key once the INSERT statement has finished
```

**Kotlin**

```kotlin
val generatedId = client.sql("INSERT INTO table (name, state) VALUES(:name, :state)")
		.filter { statement -> s.returnGeneratedValues("id") }
		.map { row -> row.get("id", Integer.class) }
		.awaitOne()

// generatedId emits the generated key once the INSERT statement has finished
```

<a id="r2dbc-connections"></a>
## Điều khiển kết nối cơ sở dữ liệu (Controlling Database Connections)

Mục này trình bày:

* [Dùng `ConnectionFactory`](#r2dbc-ConnectionFactory)
* [Dùng `ConnectionFactoryUtils`](#r2dbc-ConnectionFactoryUtils)
* [Dùng `SingleConnectionFactory`](#r2dbc-SingleConnectionFactory)
* [Dùng `TransactionAwareConnectionFactoryProxy`](#r2dbc-TransactionAwareConnectionFactoryProxy)
* [Dùng `R2dbcTransactionManager`](#r2dbc-R2dbcTransactionManager)

<a id="r2dbc-ConnectionFactory"></a>
### Dùng `ConnectionFactory` (Using `ConnectionFactory`)

Spring lấy một kết nối R2DBC tới cơ sở dữ liệu thông qua một `ConnectionFactory`. `ConnectionFactory` là một phần của đặc tả R2DBC và là điểm vào chung cho các driver. Nó cho phép một container hoặc framework che giấu các vấn đề về connection pooling và quản lý transaction khỏi code ứng dụng. Là lập trình viên, bạn không cần biết chi tiết về cách kết nối tới cơ sở dữ liệu. Đó là trách nhiệm của quản trị viên thiết lập `ConnectionFactory`. Nhiều khả năng bạn đảm nhận cả hai vai trò khi phát triển và test code, nhưng bạn không nhất thiết phải biết data source trên production được cấu hình thế nào.

Khi dùng tầng R2DBC của Spring, bạn có thể tự cấu hình với một implementation connection pool do bên thứ ba cung cấp. Một implementation phổ biến là R2DBC Pool (`r2dbc-pool`). Các implementation trong bản phân phối Spring chỉ dành cho mục đích test và không cung cấp pooling.

Để cấu hình một `ConnectionFactory`:

* Lấy một connection với `ConnectionFactory` như cách bạn thường lấy một `ConnectionFactory` R2DBC.
* Cung cấp một URL R2DBC (xem tài liệu của driver để biết giá trị đúng).

Ví dụ sau cho thấy cách cấu hình một `ConnectionFactory`:

**Java**

```java
ConnectionFactory factory = ConnectionFactories.get("r2dbc:h2:mem:///test?options=DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
```

**Kotlin**

```kotlin
val factory = ConnectionFactories.get("r2dbc:h2:mem:///test?options=DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
```

<a id="r2dbc-ConnectionFactoryUtils"></a>
### Dùng `ConnectionFactoryUtils` (Using `ConnectionFactoryUtils`)

Class `ConnectionFactoryUtils` là một class hỗ trợ tiện lợi và mạnh mẽ, cung cấp các method `static` để lấy connection từ `ConnectionFactory` và đóng connection (nếu cần).

Nó hỗ trợ các connection gắn với `Context` của subscriber, ví dụ với `R2dbcTransactionManager`.

<a id="r2dbc-SingleConnectionFactory"></a>
### Dùng `SingleConnectionFactory` (Using `SingleConnectionFactory`)

Class `SingleConnectionFactory` là một implementation của interface `DelegatingConnectionFactory`, bọc một `Connection` duy nhất không bị đóng sau mỗi lần dùng.

Nếu có code client nào gọi `close` với giả định là một connection được pool (như khi dùng các công cụ persistence), bạn nên đặt property `suppressClose` thành `true`. Thiết lập này trả về một proxy chặn việc đóng, bọc connection vật lý. Lưu ý rằng bạn không thể ép kiểu nó sang một `Connection` gốc hoặc object tương tự nữa.

`SingleConnectionFactory` chủ yếu là một class dùng cho test và có thể được dùng cho các yêu cầu cụ thể như pipelining nếu R2DBC driver của bạn cho phép. Trái với một `ConnectionFactory` có pool, nó luôn tái sử dụng cùng một connection, tránh việc tạo quá nhiều connection vật lý.

<a id="r2dbc-TransactionAwareConnectionFactoryProxy"></a>
### Dùng `TransactionAwareConnectionFactoryProxy` (Using `TransactionAwareConnectionFactoryProxy`)

`TransactionAwareConnectionFactoryProxy` là một proxy cho một `ConnectionFactory` đích. Proxy bọc `ConnectionFactory` đích đó để bổ sung khả năng nhận biết các transaction do Spring quản lý.

> **Ghi chú (Note)**
>
> Cần dùng class này nếu bạn dùng một R2DBC client không được tích hợp theo cách nào khác với hỗ trợ R2DBC của Spring. Trong trường hợp này, bạn vẫn có thể dùng client này và đồng thời cho nó tham gia vào các transaction do Spring quản lý. Nói chung nên tích hợp một R2DBC client với quyền truy cập đúng đắn vào `ConnectionFactoryUtils` để quản lý resource.

Xem javadoc [`TransactionAwareConnectionFactoryProxy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/r2dbc/connection/TransactionAwareConnectionFactoryProxy.html) để biết thêm chi tiết.

<a id="r2dbc-R2dbcTransactionManager"></a>
### Dùng `R2dbcTransactionManager` (Using `R2dbcTransactionManager`)

Class `R2dbcTransactionManager` là một implementation `ReactiveTransactionManager` cho một R2DBC `ConnectionFactory` duy nhất. Nó gắn một R2DBC `Connection` từ `ConnectionFactory` được chỉ định vào `Context` của subscriber, có thể cho phép một `Connection` của subscriber cho mỗi `ConnectionFactory`.

Code ứng dụng được yêu cầu lấy R2DBC `Connection` thông qua `ConnectionFactoryUtils.getConnection(ConnectionFactory)`, thay vì `ConnectionFactory.create()` chuẩn của R2DBC. Mọi class của framework (như `DatabaseClient`) đều ngầm định dùng chiến lược này. Nếu không được dùng với một transaction manager, chiến lược tra cứu hoạt động y hệt `ConnectionFactory.create()` và do đó có thể dùng trong mọi trường hợp.
