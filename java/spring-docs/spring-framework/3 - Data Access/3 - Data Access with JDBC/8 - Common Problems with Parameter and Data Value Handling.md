# Các vấn đề thường gặp khi xử lý tham số và giá trị dữ liệu (Common Problems with Parameter and Data Value Handling)

> Nguồn: [Common Problems with Parameter and Data Value Handling](https://docs.spring.io/spring-framework/reference/data-access/jdbc/parameter-handling.html) (Spring Framework 7.1.0)

Có những vấn đề phổ biến với tham số và giá trị dữ liệu trong các cách tiếp cận khác nhau mà hỗ trợ JDBC của Spring Framework cung cấp. Mục này trình bày cách giải quyết chúng.

<a id="jdbc-type-information"></a>
## Cung cấp thông tin kiểu SQL cho tham số (Providing SQL Type Information for Parameters)

Thông thường, Spring xác định kiểu SQL của các tham số dựa trên kiểu của tham số được truyền vào. Có thể cung cấp tường minh kiểu SQL cần dùng khi đặt giá trị tham số. Điều này đôi khi cần thiết để đặt đúng các giá trị `NULL`.

Bạn có thể cung cấp thông tin kiểu SQL theo nhiều cách:

* Nhiều method update và query của `JdbcTemplate` nhận thêm một tham số dưới dạng mảng `int`. Mảng này được dùng để chỉ ra kiểu SQL của tham số tương ứng bằng các giá trị hằng số từ class `java.sql.Types`. Cung cấp một mục cho mỗi tham số.
* Bạn có thể dùng class `SqlParameterValue` để bọc giá trị tham số cần thông tin bổ sung này. Để làm vậy, tạo một instance mới cho mỗi giá trị và truyền vào kiểu SQL cùng giá trị tham số trong constructor. Bạn cũng có thể cung cấp một tham số scale tùy chọn cho các giá trị số.
* Với các method làm việc với tham số có tên, bạn có thể dùng các class `SqlParameterSource`, `BeanPropertySqlParameterSource` hoặc `MapSqlParameterSource`. Cả hai đều có các method để đăng ký kiểu SQL cho bất kỳ giá trị tham số có tên nào.

<a id="jdbc-lob"></a>
## Xử lý object BLOB và CLOB (Handling BLOB and CLOB objects)

Bạn có thể lưu hình ảnh, dữ liệu nhị phân khác và các khối văn bản lớn trong cơ sở dữ liệu. Các object lớn này được gọi là BLOB (Binary Large OBject) cho dữ liệu nhị phân và CLOB (Character Large OBject) cho dữ liệu ký tự. Trong Spring, bạn có thể xử lý các object lớn này bằng cách dùng trực tiếp `JdbcTemplate` và cả khi dùng các abstraction cao hơn do RDBMS Object và các class `SimpleJdbc` cung cấp. Mọi cách tiếp cận này đều dùng một implementation của interface `LobHandler` để quản lý thực sự dữ liệu LOB (Large OBject). `LobHandler` cung cấp quyền truy cập một class `LobCreator`, thông qua method `getLobCreator`, được dùng để tạo các object LOB mới để chèn.

`LobCreator` và `LobHandler` cung cấp hỗ trợ sau cho đầu vào và đầu ra LOB:

* BLOB
  * `byte[]`: `getBlobAsBytes` và `setBlobAsBytes`
  * `InputStream`: `getBlobAsBinaryStream` và `setBlobAsBinaryStream`
* CLOB
  * `String`: `getClobAsString` và `setClobAsString`
  * `InputStream`: `getClobAsAsciiStream` và `setClobAsAsciiStream`
  * `Reader`: `getClobAsCharacterStream` và `setClobAsCharacterStream`

Ví dụ tiếp theo cho thấy cách tạo và chèn một BLOB. Sau đó ta sẽ cho thấy cách đọc nó lại từ cơ sở dữ liệu.

Ví dụ này dùng một `JdbcTemplate` và một implementation của `AbstractLobCreatingPreparedStatementCallback`. Nó implement một method, `setValues`. Method này cung cấp một `LobCreator` mà ta dùng để đặt giá trị cho các cột LOB trong câu lệnh SQL insert.

Với ví dụ này, ta giả định có một biến `lobHandler` đã được đặt thành một instance của `DefaultLobHandler`. Bạn thường đặt giá trị này thông qua dependency injection.

Ví dụ sau cho thấy cách tạo và chèn một BLOB:

**Java**

```java
final File blobIn = new File("spring2004.jpg");
final InputStream blobIs = new FileInputStream(blobIn);
final File clobIn = new File("large.txt");
final InputStream clobIs = new FileInputStream(clobIn);
final InputStreamReader clobReader = new InputStreamReader(clobIs);

jdbcTemplate.execute(
	"INSERT INTO lob_table (id, a_clob, a_blob) VALUES (?, ?, ?)",
	new AbstractLobCreatingPreparedStatementCallback(lobHandler) {  (1)
		protected void setValues(PreparedStatement ps, LobCreator lobCreator) throws SQLException {
			ps.setLong(1, 1L);
			lobCreator.setClobAsCharacterStream(ps, 2, clobReader, (int)clobIn.length());  (2)
			lobCreator.setBlobAsBinaryStream(ps, 3, blobIs, (int)blobIn.length());  (3)
		}
	}
);

blobIs.close();
clobReader.close();
```

1. Truyền vào `lobHandler` (trong ví dụ này) là một `DefaultLobHandler` thông thường.
2. Dùng method `setClobAsCharacterStream` để truyền vào nội dung của CLOB.
3. Dùng method `setBlobAsBinaryStream` để truyền vào nội dung của BLOB.

**Kotlin**

```kotlin
val blobIn = File("spring2004.jpg")
val blobIs = FileInputStream(blobIn)
val clobIn = File("large.txt")
val clobIs = FileInputStream(clobIn)
val clobReader = InputStreamReader(clobIs)

jdbcTemplate.execute(
		"INSERT INTO lob_table (id, a_clob, a_blob) VALUES (?, ?, ?)",
		object: AbstractLobCreatingPreparedStatementCallback(lobHandler) {  (1)
			override fun setValues(ps: PreparedStatement, lobCreator: LobCreator) {
				ps.setLong(1, 1L)
				lobCreator.setClobAsCharacterStream(ps, 2, clobReader, clobIn.length().toInt())  (2)
				lobCreator.setBlobAsBinaryStream(ps, 3, blobIs, blobIn.length().toInt())  (3)
			}
		}
)
blobIs.close()
clobReader.close()
```

1. Truyền vào `lobHandler` (trong ví dụ này) là một `DefaultLobHandler` thông thường.
2. Dùng method `setClobAsCharacterStream` để truyền vào nội dung của CLOB.
3. Dùng method `setBlobAsBinaryStream` để truyền vào nội dung của BLOB.

> **Ghi chú (Note)**
>
> Nếu bạn gọi method `setBlobAsBinaryStream`, `setClobAsAsciiStream` hoặc `setClobAsCharacterStream` trên `LobCreator` được trả về từ `DefaultLobHandler.getLobCreator()`, bạn có thể tùy chọn chỉ định một giá trị âm cho đối số `contentLength`. Nếu độ dài nội dung được chỉ định là âm, `DefaultLobHandler` dùng các biến thể JDBC 4.0 của các method set-stream không có tham số độ dài. Ngược lại, nó truyền độ dài được chỉ định cho driver.
>
> Xem tài liệu của JDBC driver bạn dùng để xác minh nó hỗ trợ streaming một LOB mà không cần cung cấp độ dài nội dung.

Giờ là lúc đọc dữ liệu LOB từ cơ sở dữ liệu. Một lần nữa, bạn dùng một `JdbcTemplate` với cùng biến instance `lobHandler` và một tham chiếu tới một `DefaultLobHandler`. Ví dụ sau cho thấy cách làm:

**Java**

```java
List<Map<String, Object>> l = jdbcTemplate.query("select id, a_clob, a_blob from lob_table",
	new RowMapper<Map<String, Object>>() {
		public Map<String, Object> mapRow(ResultSet rs, int i) throws SQLException {
			Map<String, Object> results = new HashMap<String, Object>();
			String clobText = lobHandler.getClobAsString(rs, "a_clob");  (1)
			results.put("CLOB", clobText);
			byte[] blobBytes = lobHandler.getBlobAsBytes(rs, "a_blob");  (2)
			results.put("BLOB", blobBytes);
			return results;
		}
	});
```

1. Dùng method `getClobAsString` để lấy nội dung của CLOB.
2. Dùng method `getBlobAsBytes` để lấy nội dung của BLOB.

**Kotlin**

```kotlin
val l = jdbcTemplate.query("select id, a_clob, a_blob from lob_table") { rs, _ ->
	val clobText = lobHandler.getClobAsString(rs, "a_clob")  (1)
	val blobBytes = lobHandler.getBlobAsBytes(rs, "a_blob")  (2)
	mapOf("CLOB" to clobText, "BLOB" to blobBytes)
}
```

1. Dùng method `getClobAsString` để lấy nội dung của CLOB.
2. Dùng method `getBlobAsBytes` để lấy nội dung của BLOB.

<a id="jdbc-in-clause"></a>
## Truyền danh sách giá trị cho mệnh đề IN (Passing in Lists of Values for IN Clause)

Chuẩn SQL cho phép chọn các hàng dựa trên một biểu thức bao gồm một danh sách giá trị biến đổi. Một ví dụ điển hình là `select * from T_ACTOR where id in (1, 2, 3)`. Danh sách biến đổi này không được chuẩn JDBC hỗ trợ trực tiếp cho prepared statement. Bạn không thể khai báo một số lượng placeholder biến đổi. Bạn cần chuẩn bị sẵn một số biến thể với số lượng placeholder mong muốn, hoặc bạn cần sinh chuỗi SQL động khi đã biết cần bao nhiêu placeholder. Hỗ trợ tham số có tên do `NamedParameterJdbcTemplate` cung cấp áp dụng cách tiếp cận sau. Bạn có thể truyền các giá trị dưới dạng một `java.util.List` (hoặc bất kỳ `Iterable` nào) gồm các giá trị đơn giản. List này được dùng để chèn các placeholder cần thiết vào câu lệnh SQL thực tế và truyền các giá trị khi thực thi câu lệnh.

> **Ghi chú (Note)**
>
> Hãy cẩn thận khi truyền vào nhiều giá trị. Chuẩn JDBC không đảm bảo rằng bạn có thể dùng hơn 100 giá trị cho một danh sách biểu thức `IN`. Nhiều cơ sở dữ liệu vượt quá con số này, nhưng chúng thường có giới hạn cứng về số lượng giá trị được phép. Ví dụ, giới hạn của Oracle là 1000.

Ngoài các giá trị nguyên thủy trong danh sách giá trị, bạn có thể tạo một `java.util.List` các mảng object. List này có thể hỗ trợ nhiều biểu thức được định nghĩa cho mệnh đề `in`, như `select * from T_ACTOR where (id, last_name) in ((1, 'Johnson'), (2, 'Harrop'))`. Tất nhiên, điều này đòi hỏi cơ sở dữ liệu của bạn hỗ trợ cú pháp này.

<a id="jdbc-complex-types"></a>
## Xử lý kiểu phức tạp cho lời gọi Stored Procedure (Handling Complex Types for Stored Procedure Calls)

Khi gọi stored procedure, đôi khi bạn có thể dùng các kiểu phức tạp đặc thù của cơ sở dữ liệu. Để đáp ứng các kiểu này, Spring cung cấp `SqlReturnType` để xử lý chúng khi được trả về từ lời gọi stored procedure, và `SqlTypeValue` khi chúng được truyền vào làm tham số cho stored procedure.

Interface `SqlReturnType` có một method duy nhất (tên `getTypeValue`) phải được implement. Interface này được dùng như một phần của khai báo một `SqlOutParameter`. Ví dụ sau cho thấy việc trả về giá trị của một object `java.sql.Struct` thuộc kiểu do người dùng khai báo `ITEM_TYPE`:

**Java**

```java
import java.sql.CallableStatement;
import java.sql.Struct;
import java.sql.Types;

import javax.sql.DataSource;

import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.object.StoredProcedure;

public class TestItemStoredProcedure extends StoredProcedure {

	public TestItemStoredProcedure(DataSource dataSource) {
		super(dataSource, "get_item");
		declareParameter(new SqlOutParameter("item", Types.STRUCT, "ITEM_TYPE",
				(CallableStatement cs, int colIndx, int sqlType, String typeName) -> {
					Struct struct = (Struct) cs.getObject(colIndx);
					Object[] attr = struct.getAttributes();
					TestItem item = new TestItem();
					item.setId(((Number) attr[0]).longValue());
					item.setDescription((String) attr[1]);
					item.setExpirationDate((java.util.Date) attr[2]);
					return item;
				}));
		// ...
	}

}
```

**Kotlin**

```kotlin
import org.springframework.jdbc.core.SqlOutParameter
import org.springframework.jdbc.`object`.StoredProcedure
import java.sql.CallableStatement
import java.sql.Struct
import java.sql.Types
import java.util.Date
import javax.sql.DataSource

class TestItemStoredProcedure(dataSource: DataSource) : StoredProcedure(dataSource, "get_item") {
	init {
		declareParameter(SqlOutParameter("item",Types.STRUCT,"ITEM_TYPE") {
				cs: CallableStatement, colIndx: Int, _: Int, _: String? ->
				val struct = cs.getObject(colIndx) as Struct
				val attr = struct.attributes
				TestItem(
					(attr[0] as Number).toLong(),
					attr[1] as String,
					attr[2] as Date
				)
			})
		// ...
	}
}
```

Bạn có thể dùng `SqlTypeValue` để truyền giá trị của một object Java (như `TestItem`) cho một stored procedure. Interface `SqlTypeValue` có một method duy nhất (tên `createTypeValue`) mà bạn phải implement. Connection đang hoạt động được truyền vào, và bạn có thể dùng nó để tạo các object đặc thù của cơ sở dữ liệu, như các instance `java.sql.Struct` hoặc `java.sql.Array`. Ví dụ sau tạo một instance `java.sql.Struct`:

**Java**

```java
TestItem testItem = new TestItem(123L, "A test item",
		new SimpleDateFormat("yyyy-M-d").parse("2010-12-31"));

SqlTypeValue value = new AbstractSqlTypeValue() {
	protected Object createTypeValue(Connection connection, int sqlType, String typeName) throws SQLException {
		Object[] item = new Object[] { testItem.getId(), testItem.getDescription(),
				new java.sql.Date(testItem.getExpirationDate().getTime()) };
		return connection.createStruct(typeName, item);
	}
};
```

**Kotlin**

```kotlin
val testItem = TestItem(123L, "A test item",
	SimpleDateFormat("yyyy-M-d").parse("2010-12-31"))

val value = object : AbstractSqlTypeValue() {
	override fun createTypeValue(connection: Connection, sqlType: Int, typeName: String?): Any {
		val item = arrayOf<Any>(testItem.id, testItem.description,
			Date(testItem.expirationDate.time))
		return connection.createStruct(typeName, item)
	}
}
```

Giờ bạn có thể thêm `SqlTypeValue` này vào `Map` chứa các tham số đầu vào cho lời gọi `execute` của stored procedure.

Một cách dùng khác của `SqlTypeValue` là truyền một mảng giá trị cho một stored procedure của Oracle. Oracle có method `createOracleArray` trên `OracleConnection` mà bạn có thể truy cập bằng cách unwrap nó. Bạn có thể dùng `SqlTypeValue` để tạo một mảng và điền vào nó các giá trị từ `java.sql.Array` của Java, như ví dụ sau:

**Java**

```java
Long[] ids = new Long[] {1L, 2L};

SqlTypeValue value = new AbstractSqlTypeValue() {
	protected Object createTypeValue(Connection conn, int sqlType, String typeName) throws SQLException {
		return conn.unwrap(OracleConnection.class).createOracleArray(typeName, ids);
	}
};
```

**Kotlin**

```kotlin
val ids = arrayOf(1L, 2L)
val value: SqlTypeValue = object : AbstractSqlTypeValue() {
	override fun createTypeValue(conn: Connection, sqlType: Int, typeName: String?): Any {
		return conn.unwrap(OracleConnection::class.java).createOracleArray(typeName, ids)
	}
}
```

