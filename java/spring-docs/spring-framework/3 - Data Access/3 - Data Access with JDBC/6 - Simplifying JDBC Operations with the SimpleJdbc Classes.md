# Đơn giản hóa thao tác JDBC với các class `SimpleJdbc` (Simplifying JDBC Operations with the `SimpleJdbc` Classes)

> Nguồn: [Simplifying JDBC Operations with the `SimpleJdbc` Classes](https://docs.spring.io/spring-framework/reference/data-access/jdbc/simple.html) (Spring Framework 7.1.0)

Các class `SimpleJdbcInsert` và `SimpleJdbcCall` cung cấp cấu hình đơn giản hóa bằng cách tận dụng metadata của cơ sở dữ liệu có thể lấy thông qua JDBC driver. Điều này có nghĩa là bạn phải cấu hình trước ít hơn, dù bạn có thể ghi đè hoặc tắt việc xử lý metadata nếu muốn cung cấp mọi chi tiết trong code.

<a id="jdbc-simple-jdbc-insert-1"></a>
## Chèn dữ liệu bằng `SimpleJdbcInsert` (Inserting Data by Using `SimpleJdbcInsert`)

Ta bắt đầu bằng việc xem class `SimpleJdbcInsert` với lượng tùy chọn cấu hình tối thiểu. Bạn nên khởi tạo `SimpleJdbcInsert` trong method khởi tạo của tầng truy cập dữ liệu. Với ví dụ này, method khởi tạo là method `setDataSource`. Bạn không cần tạo subclass của class `SimpleJdbcInsert`. Thay vào đó, bạn có thể tạo một instance mới và đặt tên bảng bằng method `withTableName`. Các method cấu hình cho class này theo phong cách `fluent`, trả về instance của `SimpleJdbcInsert`, cho phép bạn nối chuỗi mọi method cấu hình. Ví dụ sau chỉ dùng một method cấu hình (ta sẽ trình bày ví dụ với nhiều method sau):

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcInsert insertActor;

	public void setDataSource(DataSource dataSource) {
		this.insertActor = new SimpleJdbcInsert(dataSource).withTableName("t_actor");
	}

	public void add(Actor actor) {
		Map<String, Object> parameters = new HashMap<>(3);
		parameters.put("id", actor.getId());
		parameters.put("first_name", actor.getFirstName());
		parameters.put("last_name", actor.getLastName());
		insertActor.execute(parameters);
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val insertActor = SimpleJdbcInsert(dataSource).withTableName("t_actor")

	fun add(actor: Actor) {
		val parameters = mutableMapOf<String, Any>()
		parameters["id"] = actor.id
		parameters["first_name"] = actor.firstName
		parameters["last_name"] = actor.lastName
		insertActor.execute(parameters)
	}

	// ... additional methods
}
```

Method `execute` được dùng ở đây nhận một `java.util.Map` thuần làm tham số duy nhất. Điều quan trọng cần lưu ý là các key dùng cho `Map` phải khớp với tên cột của bảng, như được định nghĩa trong cơ sở dữ liệu. Đó là vì ta đọc metadata để xây dựng câu lệnh insert thực tế.

<a id="jdbc-simple-jdbc-insert-2"></a>
## Lấy khóa tự sinh bằng `SimpleJdbcInsert` (Retrieving Auto-generated Keys by Using `SimpleJdbcInsert`)

Ví dụ tiếp theo dùng cùng thao tác insert như ví dụ trước, nhưng thay vì truyền vào `id`, nó lấy khóa tự sinh và đặt nó lên object `Actor` mới. Khi tạo `SimpleJdbcInsert`, ngoài việc chỉ định tên bảng, nó chỉ định tên cột khóa được sinh bằng method `usingGeneratedKeyColumns`. Listing sau cho thấy cách nó hoạt động:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcInsert insertActor;

	public void setDataSource(DataSource dataSource) {
		this.insertActor = new SimpleJdbcInsert(dataSource)
				.withTableName("t_actor")
				.usingGeneratedKeyColumns("id");
	}

	public void add(Actor actor) {
		Map<String, Object> parameters = new HashMap<>(2);
		parameters.put("first_name", actor.getFirstName());
		parameters.put("last_name", actor.getLastName());
		Number newId = insertActor.executeAndReturnKey(parameters);
		actor.setId(newId.longValue());
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val insertActor = SimpleJdbcInsert(dataSource)
			.withTableName("t_actor").usingGeneratedKeyColumns("id")

	fun add(actor: Actor): Actor {
		val parameters = mapOf(
				"first_name" to actor.firstName,
				"last_name" to actor.lastName)
		val newId = insertActor.executeAndReturnKey(parameters);
		return actor.copy(id = newId.toLong())
	}

	// ... additional methods
}
```

Khác biệt chính khi bạn chạy insert theo cách thứ hai này là bạn không thêm `id` vào `Map`, và bạn gọi method `executeAndReturnKey`. Method này trả về một object `java.lang.Number` mà bạn có thể dùng để tạo một instance của kiểu số được dùng trong domain class. Bạn không thể trông cậy mọi cơ sở dữ liệu đều trả về một class Java cụ thể ở đây. `java.lang.Number` là base class mà bạn có thể trông cậy. Nếu bạn có nhiều cột tự sinh hoặc các giá trị được sinh không phải số, bạn có thể dùng một `KeyHolder` được trả về từ method `executeAndReturnKeyHolder`.

<a id="jdbc-simple-jdbc-insert-3"></a>
## Chỉ định cột cho một `SimpleJdbcInsert` (Specifying Columns for a `SimpleJdbcInsert`)

Bạn có thể giới hạn các cột cho một thao tác insert bằng cách chỉ định một danh sách tên cột với method `usingColumns`, như ví dụ sau:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcInsert insertActor;

	public void setDataSource(DataSource dataSource) {
		this.insertActor = new SimpleJdbcInsert(dataSource)
				.withTableName("t_actor")
				.usingColumns("first_name", "last_name")
				.usingGeneratedKeyColumns("id");
	}

	public void add(Actor actor) {
		Map<String, Object> parameters = new HashMap<>(2);
		parameters.put("first_name", actor.getFirstName());
		parameters.put("last_name", actor.getLastName());
		Number newId = insertActor.executeAndReturnKey(parameters);
		actor.setId(newId.longValue());
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val insertActor = SimpleJdbcInsert(dataSource)
			.withTableName("t_actor")
			.usingColumns("first_name", "last_name")
			.usingGeneratedKeyColumns("id")

	fun add(actor: Actor): Actor {
		val parameters = mapOf(
				"first_name" to actor.firstName,
				"last_name" to actor.lastName)
		val newId = insertActor.executeAndReturnKey(parameters);
		return actor.copy(id = newId.toLong())
	}

	// ... additional methods
}
```

Việc thực thi insert giống như khi bạn dựa vào metadata để xác định các cột cần dùng.

<a id="jdbc-simple-jdbc-parameters"></a>
## Dùng `SqlParameterSource` để cung cấp giá trị tham số (Using `SqlParameterSource` to Provide Parameter Values)

Dùng một `Map` để cung cấp giá trị tham số hoạt động tốt, nhưng nó không phải class tiện lợi nhất để dùng. Spring cung cấp một vài implementation của interface `SqlParameterSource` mà bạn có thể dùng thay thế. Implementation đầu tiên là `BeanPropertySqlParameterSource`, một class rất tiện lợi nếu bạn có một class tuân thủ JavaBean chứa các giá trị của mình. Nó dùng getter method tương ứng để trích xuất giá trị tham số. Ví dụ sau cho thấy cách dùng `BeanPropertySqlParameterSource`:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcInsert insertActor;

	public void setDataSource(DataSource dataSource) {
		this.insertActor = new SimpleJdbcInsert(dataSource)
				.withTableName("t_actor")
				.usingGeneratedKeyColumns("id");
	}

	public void add(Actor actor) {
		SqlParameterSource parameters = new BeanPropertySqlParameterSource(actor);
		Number newId = insertActor.executeAndReturnKey(parameters);
		actor.setId(newId.longValue());
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val insertActor = SimpleJdbcInsert(dataSource)
			.withTableName("t_actor")
			.usingGeneratedKeyColumns("id")

	fun add(actor: Actor): Actor {
		val parameters = BeanPropertySqlParameterSource(actor)
		val newId = insertActor.executeAndReturnKey(parameters)
		return actor.copy(id = newId.toLong())
	}

	// ... additional methods
}
```

Một lựa chọn khác là `MapSqlParameterSource`, giống một `Map` nhưng cung cấp method `addValue` tiện lợi hơn, có thể nối chuỗi. Ví dụ sau cho thấy cách dùng nó:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcInsert insertActor;

	public void setDataSource(DataSource dataSource) {
		this.insertActor = new SimpleJdbcInsert(dataSource)
				.withTableName("t_actor")
				.usingGeneratedKeyColumns("id");
	}

	public void add(Actor actor) {
		SqlParameterSource parameters = new MapSqlParameterSource()
				.addValue("first_name", actor.getFirstName())
				.addValue("last_name", actor.getLastName());
		Number newId = insertActor.executeAndReturnKey(parameters);
		actor.setId(newId.longValue());
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val insertActor = SimpleJdbcInsert(dataSource)
			.withTableName("t_actor")
			.usingGeneratedKeyColumns("id")

	fun add(actor: Actor): Actor {
		val parameters = MapSqlParameterSource()
					.addValue("first_name", actor.firstName)
					.addValue("last_name", actor.lastName)
		val newId = insertActor.executeAndReturnKey(parameters)
		return actor.copy(id = newId.toLong())
	}

	// ... additional methods
}
```

Như bạn thấy, cấu hình là như nhau. Chỉ code thực thi phải thay đổi để dùng các class đầu vào thay thế này.

<a id="jdbc-simple-jdbc-call-1"></a>
## Gọi Stored Procedure với `SimpleJdbcCall` (Calling a Stored Procedure with `SimpleJdbcCall`)

Class `SimpleJdbcCall` dùng metadata trong cơ sở dữ liệu để tra cứu tên các tham số `in` và `out`, để bạn không phải khai báo chúng một cách tường minh. Bạn có thể khai báo tham số nếu muốn, hoặc nếu bạn có các tham số không có ánh xạ tự động sang một class Java. Ví dụ đầu tiên cho thấy một procedure đơn giản chỉ trả về các giá trị vô hướng ở định dạng `VARCHAR` và `DATE` từ một cơ sở dữ liệu MySQL. Procedure ví dụ đọc một mục actor được chỉ định và trả về các cột `first_name`, `last_name` và `birth_date` dưới dạng tham số `out`. Listing sau cho thấy ví dụ đầu tiên:

```sql
CREATE PROCEDURE read_actor (
	IN in_id INTEGER,
	OUT out_first_name VARCHAR(100),
	OUT out_last_name VARCHAR(100),
	OUT out_birth_date DATE)
BEGIN
	SELECT first_name, last_name, birth_date
	INTO out_first_name, out_last_name, out_birth_date
	FROM t_actor where id = in_id;
END;
```

Tham số `in_id` chứa `id` của actor bạn đang tìm. Các tham số `out` trả về dữ liệu đọc từ bảng.

Bạn có thể khai báo `SimpleJdbcCall` theo cách tương tự khai báo `SimpleJdbcInsert`. Bạn nên khởi tạo và cấu hình class trong method khởi tạo của tầng truy cập dữ liệu. Trái với class `StoredProcedure`, bạn không cần tạo subclass, và không cần khai báo các tham số có thể tra cứu được trong metadata của cơ sở dữ liệu. Ví dụ cấu hình `SimpleJdbcCall` sau dùng stored procedure ở trên. Tùy chọn cấu hình duy nhất (ngoài `DataSource`) là tên của stored procedure.

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcCall procReadActor;

	public void setDataSource(DataSource dataSource) {
		this.procReadActor = new SimpleJdbcCall(dataSource)
				.withProcedureName("read_actor");
	}

	public Actor readActor(Long id) {
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("in_id", id);
		Map out = procReadActor.execute(in);
		Actor actor = new Actor();
		actor.setId(id);
		actor.setFirstName((String) out.get("out_first_name"));
		actor.setLastName((String) out.get("out_last_name"));
		actor.setBirthDate((Date) out.get("out_birth_date"));
		return actor;
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val procReadActor = SimpleJdbcCall(dataSource)
			.withProcedureName("read_actor")

	fun readActor(id: Long): Actor {
		val source = MapSqlParameterSource().addValue("in_id", id)
		val output = procReadActor.execute(source)
		return Actor(
				id,
				output["out_first_name"] as String,
				output["out_last_name"] as String,
				output["out_birth_date"] as Date)
	}

		// ... additional methods
}
```

Code bạn viết để thực thi lời gọi bao gồm việc tạo một `SqlParameterSource` chứa tham số IN. Bạn phải khớp tên được cung cấp cho giá trị đầu vào với tên tham số được khai báo trong stored procedure. Chữ hoa/thường không cần khớp vì bạn dùng metadata để xác định cách tham chiếu các object cơ sở dữ liệu trong stored procedure. Những gì được chỉ định trong mã nguồn của stored procedure không nhất thiết là cách nó được lưu trong cơ sở dữ liệu. Một số cơ sở dữ liệu chuyển tên thành chữ hoa toàn bộ, trong khi số khác dùng chữ thường hoặc giữ nguyên như được chỉ định.

Method `execute` nhận các tham số IN và trả về một `Map` chứa mọi tham số `out` với key là tên, như được chỉ định trong stored procedure. Trong trường hợp này, chúng là `out_first_name`, `out_last_name` và `out_birth_date`.

Phần cuối của method `execute` tạo một instance `Actor` để trả về dữ liệu đã lấy. Một lần nữa, điều quan trọng là dùng tên của các tham số `out` như được khai báo trong stored procedure. Ngoài ra, chữ hoa/thường trong tên các tham số `out` được lưu trong map kết quả khớp với tên tham số `out` trong cơ sở dữ liệu, điều có thể khác nhau giữa các cơ sở dữ liệu. Để code khả chuyển hơn, bạn nên tra cứu không phân biệt hoa thường hoặc chỉ thị Spring dùng một `LinkedCaseInsensitiveMap`. Để làm điều sau, bạn có thể tạo `JdbcTemplate` của riêng mình và đặt property `setResultsMapCaseInsensitive` thành `true`. Sau đó bạn có thể truyền instance `JdbcTemplate` tùy chỉnh này vào constructor của `SimpleJdbcCall`. Ví dụ sau cho thấy cấu hình này:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcCall procReadActor;

	public void setDataSource(DataSource dataSource) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
		jdbcTemplate.setResultsMapCaseInsensitive(true);
		this.procReadActor = new SimpleJdbcCall(jdbcTemplate)
				.withProcedureName("read_actor");
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private var procReadActor = SimpleJdbcCall(JdbcTemplate(dataSource).apply {
		isResultsMapCaseInsensitive = true
	}).withProcedureName("read_actor")

	// ... additional methods
}
```

Bằng cách này, bạn tránh được xung đột về chữ hoa/thường trong tên các tham số `out` được trả về.

<a id="jdbc-simple-jdbc-call-2"></a>
## Khai báo tường minh tham số cho một `SimpleJdbcCall` (Explicitly Declaring Parameters to Use for a `SimpleJdbcCall`)

Trước đó trong chương này, ta đã mô tả cách các tham số được suy ra từ metadata, nhưng bạn có thể khai báo chúng một cách tường minh nếu muốn. Bạn có thể làm vậy bằng cách tạo và cấu hình `SimpleJdbcCall` với method `declareParameters`, nhận một số lượng biến đổi các object `SqlParameter` làm đầu vào. Xem [mục tiếp theo](#jdbc-params) để biết chi tiết cách định nghĩa một `SqlParameter`.

> **Ghi chú (Note)**
>
> Khai báo tường minh là cần thiết nếu cơ sở dữ liệu bạn dùng không phải là cơ sở dữ liệu được Spring hỗ trợ. Hiện tại, Spring hỗ trợ tra cứu metadata cho các lời gọi stored procedure với các cơ sở dữ liệu sau: DB2, MySQL, Microsoft SQL Server, Oracle và Sybase. Chúng tôi cũng hỗ trợ tra cứu metadata cho stored function với MySQL, Microsoft SQL Server và Oracle.

Bạn có thể chọn khai báo tường minh một, một vài, hoặc tất cả các tham số. Metadata tham số vẫn được dùng ở những nơi bạn không khai báo tham số tường minh. Để bỏ qua mọi xử lý tra cứu metadata cho các tham số tiềm năng và chỉ dùng các tham số đã khai báo, bạn có thể gọi method `withoutProcedureColumnMetaDataAccess` như một phần của khai báo. Giả sử bạn có hai hoặc nhiều signature lời gọi khác nhau được khai báo cho một hàm cơ sở dữ liệu. Trong trường hợp này, bạn gọi `useInParameterNames` để chỉ định danh sách tên tham số IN cần đưa vào cho một signature nhất định.

Ví dụ sau cho thấy một lời gọi procedure được khai báo đầy đủ và dùng thông tin từ ví dụ trước:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcCall procReadActor;

	public void setDataSource(DataSource dataSource) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
		jdbcTemplate.setResultsMapCaseInsensitive(true);
		this.procReadActor = new SimpleJdbcCall(jdbcTemplate)
				.withProcedureName("read_actor")
				.withoutProcedureColumnMetaDataAccess()
				.useInParameterNames("in_id")
				.declareParameters(
						new SqlParameter("in_id", Types.NUMERIC),
						new SqlOutParameter("out_first_name", Types.VARCHAR),
						new SqlOutParameter("out_last_name", Types.VARCHAR),
						new SqlOutParameter("out_birth_date", Types.DATE)
				);
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

		private val procReadActor = SimpleJdbcCall(JdbcTemplate(dataSource).apply {
			isResultsMapCaseInsensitive = true
		}).withProcedureName("read_actor")
				.withoutProcedureColumnMetaDataAccess()
				.useInParameterNames("in_id")
				.declareParameters(
						SqlParameter("in_id", Types.NUMERIC),
						SqlOutParameter("out_first_name", Types.VARCHAR),
						SqlOutParameter("out_last_name", Types.VARCHAR),
						SqlOutParameter("out_birth_date", Types.DATE)
	)

		// ... additional methods
}
```

Việc thực thi và kết quả cuối cùng của hai ví dụ là như nhau. Ví dụ thứ hai chỉ định mọi chi tiết một cách tường minh thay vì dựa vào metadata.

<a id="jdbc-params"></a>
## Cách định nghĩa `SqlParameters` (How to Define `SqlParameters`)

Để định nghĩa một tham số cho các class `SimpleJdbc` và cả cho các class thao tác RDBMS (được trình bày trong [Mô hình hóa thao tác JDBC thành Java Object](7%20-%20Modeling%20JDBC%20Operations%20as%20Java%20Objects.md)), bạn có thể dùng `SqlParameter` hoặc một trong các subclass của nó. Để làm vậy, bạn thường chỉ định tên tham số và kiểu SQL trong constructor. Kiểu SQL được chỉ định bằng các hằng số `java.sql.Types`. Trước đó trong chương này, ta đã thấy các khai báo tương tự như sau:

**Java**

```java
new SqlParameter("in_id", Types.NUMERIC),
new SqlOutParameter("out_first_name", Types.VARCHAR),
```

**Kotlin**

```kotlin
SqlParameter("in_id", Types.NUMERIC),
SqlOutParameter("out_first_name", Types.VARCHAR),
```

Dòng đầu tiên với `SqlParameter` khai báo một tham số IN. Bạn có thể dùng tham số IN cho cả lời gọi stored procedure và truy vấn bằng `SqlQuery` và các subclass của nó (được trình bày trong [Hiểu `SqlQuery`](7%20-%20Modeling%20JDBC%20Operations%20as%20Java%20Objects.md#jdbc-SqlQuery)).

Dòng thứ hai (với `SqlOutParameter`) khai báo một tham số `out` để dùng trong lời gọi stored procedure. Cũng có `SqlInOutParameter` cho các tham số `InOut` (tham số cung cấp một giá trị IN cho procedure và cũng trả về một giá trị).

> **Ghi chú (Note)**
>
> Chỉ các tham số được khai báo là `SqlParameter` và `SqlInOutParameter` mới được dùng để cung cấp giá trị đầu vào. Điều này khác với class `StoredProcedure`, vốn (vì lý do tương thích ngược) cho phép cung cấp giá trị đầu vào cho các tham số được khai báo là `SqlOutParameter`.

Với tham số IN, ngoài tên và kiểu SQL, bạn có thể chỉ định scale cho dữ liệu số hoặc tên kiểu cho các kiểu cơ sở dữ liệu tùy chỉnh. Với tham số `out`, bạn có thể cung cấp một `RowMapper` để xử lý ánh xạ các hàng được trả về từ một `REF` cursor. Một lựa chọn khác là chỉ định một `SqlReturnType`, mang lại cơ hội định nghĩa cách xử lý tùy chỉnh cho các giá trị trả về.

<a id="jdbc-simple-jdbc-call-3"></a>
## Gọi Stored Function bằng `SimpleJdbcCall` (Calling a Stored Function by Using `SimpleJdbcCall`)

Bạn có thể gọi một stored function gần như giống cách gọi một stored procedure, ngoại trừ việc bạn cung cấp tên hàm thay vì tên procedure. Bạn dùng method `withFunctionName` như một phần của cấu hình để chỉ ra rằng bạn muốn gọi một hàm, và chuỗi tương ứng cho lời gọi hàm sẽ được sinh ra. Một lời gọi chuyên biệt (`executeFunction`) được dùng để chạy hàm, và nó trả về giá trị trả về của hàm dưới dạng một object có kiểu được chỉ định, nghĩa là bạn không phải lấy giá trị trả về từ map kết quả. Một method tiện lợi tương tự (tên `executeObject`) cũng có sẵn cho các stored procedure chỉ có một tham số `out`. Ví dụ sau (cho MySQL) dựa trên một stored function tên `get_actor_name` trả về họ tên đầy đủ của một actor:

```sql
CREATE FUNCTION get_actor_name (in_id INTEGER)
RETURNS VARCHAR(200) READS SQL DATA
BEGIN
	DECLARE out_name VARCHAR(200);
	SELECT concat(first_name, ' ', last_name)
		INTO out_name
		FROM t_actor where id = in_id;
	RETURN out_name;
END;
```

Để gọi hàm này, ta lại tạo một `SimpleJdbcCall` trong method khởi tạo, như ví dụ sau:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcCall funcGetActorName;

	public void setDataSource(DataSource dataSource) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
		jdbcTemplate.setResultsMapCaseInsensitive(true);
		this.funcGetActorName = new SimpleJdbcCall(jdbcTemplate)
				.withFunctionName("get_actor_name");
	}

	public String getActorName(Long id) {
		SqlParameterSource in = new MapSqlParameterSource()
				.addValue("in_id", id);
		String name = funcGetActorName.executeFunction(String.class, in);
		return name;
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val jdbcTemplate = JdbcTemplate(dataSource).apply {
		isResultsMapCaseInsensitive = true
	}
	private val funcGetActorName = SimpleJdbcCall(jdbcTemplate)
			.withFunctionName("get_actor_name")

	fun getActorName(id: Long): String {
		val source = MapSqlParameterSource().addValue("in_id", id)
		return funcGetActorName.executeFunction(String::class.java, source)
	}

	// ... additional methods
}
```

Method `executeFunction` được dùng trả về một `String` chứa giá trị trả về từ lời gọi hàm.

<a id="jdbc-simple-jdbc-call-4"></a>
## Trả về một `ResultSet` hoặc REF Cursor từ `SimpleJdbcCall` (Returning a `ResultSet` or REF Cursor from a `SimpleJdbcCall`)

Gọi một stored procedure hoặc hàm trả về một result set hơi phức tạp. Một số cơ sở dữ liệu trả về result set trong quá trình xử lý kết quả JDBC, trong khi số khác yêu cầu một tham số `out` có kiểu cụ thể được đăng ký tường minh. Cả hai cách tiếp cận đều cần xử lý bổ sung để lặp qua result set và xử lý các hàng được trả về. Với `SimpleJdbcCall`, bạn có thể dùng method `returningResultSet` và khai báo một implementation `RowMapper` để dùng cho một tham số cụ thể. Nếu result set được trả về trong quá trình xử lý kết quả, không có tên nào được định nghĩa, nên các kết quả được trả về phải khớp với thứ tự bạn khai báo các implementation `RowMapper`. Tên được chỉ định vẫn được dùng để lưu danh sách kết quả đã xử lý trong map kết quả được trả về từ câu lệnh `execute`.

Ví dụ tiếp theo (cho MySQL) dùng một stored procedure không nhận tham số IN nào và trả về mọi hàng từ bảng `t_actor`:

```sql
CREATE PROCEDURE read_all_actors()
BEGIN
 SELECT a.id, a.first_name, a.last_name, a.birth_date FROM t_actor a;
END;
```

Để gọi procedure này, bạn có thể khai báo `RowMapper`. Vì class bạn muốn ánh xạ vào tuân theo các quy tắc JavaBean, bạn có thể dùng một `BeanPropertyRowMapper` được tạo bằng cách truyền class cần ánh xạ vào method `newInstance`. Ví dụ sau cho thấy cách làm:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private SimpleJdbcCall procReadAllActors;

	public void setDataSource(DataSource dataSource) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
		jdbcTemplate.setResultsMapCaseInsensitive(true);
		this.procReadAllActors = new SimpleJdbcCall(jdbcTemplate)
				.withProcedureName("read_all_actors")
				.returningResultSet("actors",
				BeanPropertyRowMapper.newInstance(Actor.class));
	}

	public List getActorsList() {
		Map m = procReadAllActors.execute(new HashMap<String, Object>(0));
		return (List) m.get("actors");
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

		private val procReadAllActors = SimpleJdbcCall(JdbcTemplate(dataSource).apply {
			isResultsMapCaseInsensitive = true
		}).withProcedureName("read_all_actors")
				.returningResultSet("actors",
						BeanPropertyRowMapper.newInstance(Actor::class.java))

	fun getActorsList(): List<Actor> {
		val m = procReadAllActors.execute(mapOf<String, Any>())
		return m["actors"] as List<Actor>
	}

	// ... additional methods
}
```

Lời gọi `execute` truyền vào một `Map` rỗng, vì lời gọi này không nhận tham số nào. Danh sách actor sau đó được lấy từ map kết quả và trả về cho bên gọi.
