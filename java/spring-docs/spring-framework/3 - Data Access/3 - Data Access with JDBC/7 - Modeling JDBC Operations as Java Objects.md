# Mô hình hóa thao tác JDBC thành Java Object (Modeling JDBC Operations as Java Objects)

> Nguồn: [Modeling JDBC Operations as Java Objects](https://docs.spring.io/spring-framework/reference/data-access/jdbc/object.html) (Spring Framework 7.1.0)

Package `org.springframework.jdbc.object` chứa các class cho phép bạn truy cập cơ sở dữ liệu theo cách hướng đối tượng hơn. Ví dụ, bạn có thể chạy truy vấn và nhận kết quả dưới dạng một list chứa các business object, với dữ liệu cột quan hệ được ánh xạ vào các property của business object. Bạn cũng có thể chạy stored procedure và chạy các câu lệnh update, delete và insert.

> **Ghi chú (Note)**
>
> Nhiều lập trình viên Spring cho rằng các class thao tác RDBMS khác nhau được mô tả bên dưới (ngoại trừ class [`StoredProcedure`](#jdbc-StoredProcedure)) thường có thể được thay thế bằng các lời gọi `JdbcTemplate` trực tiếp. Thường thì viết một method DAO gọi trực tiếp một method trên `JdbcTemplate` đơn giản hơn (so với việc đóng gói một truy vấn thành một class đầy đủ).
>
> Tuy nhiên, nếu bạn thu được giá trị đo lường được từ việc dùng các class thao tác RDBMS, bạn nên tiếp tục dùng các class này.

<a id="jdbc-SqlQuery"></a>
## Hiểu `SqlQuery` (Understanding `SqlQuery`)

`SqlQuery` là một class có thể tái sử dụng, thread-safe, đóng gói một truy vấn SQL. Các subclass phải implement method `newRowMapper(..)` để cung cấp một instance `RowMapper` có thể tạo một object cho mỗi hàng thu được khi duyệt `ResultSet` được tạo trong quá trình thực thi truy vấn. Class `SqlQuery` hiếm khi được dùng trực tiếp, vì subclass `MappingSqlQuery` cung cấp một implementation tiện lợi hơn nhiều để ánh xạ các hàng sang class Java. Các implementation khác kế thừa `SqlQuery` là `MappingSqlQueryWithParameters` và `UpdatableSqlQuery`.

<a id="jdbc-MappingSqlQuery"></a>
## Dùng `MappingSqlQuery` (Using `MappingSqlQuery`)

`MappingSqlQuery` là một truy vấn có thể tái sử dụng, trong đó các subclass cụ thể phải implement method trừu tượng `mapRow(..)` để chuyển mỗi hàng của `ResultSet` được cung cấp thành một object có kiểu được chỉ định. Ví dụ sau cho thấy một truy vấn tùy chỉnh ánh xạ dữ liệu từ bảng `t_actor` sang một instance của class `Actor`:

**Java**

```java
public class ActorMappingQuery extends MappingSqlQuery<Actor> {

	public ActorMappingQuery(DataSource ds) {
		super(ds, "select id, first_name, last_name from t_actor where id = ?");
		declareParameter(new SqlParameter("id", Types.INTEGER));
		compile();
	}

	@Override
	protected Actor mapRow(ResultSet rs, int rowNumber) throws SQLException {
		Actor actor = new Actor();
		actor.setId(rs.getLong("id"));
		actor.setFirstName(rs.getString("first_name"));
		actor.setLastName(rs.getString("last_name"));
		return actor;
	}
}
```

**Kotlin**

```kotlin
class ActorMappingQuery(ds: DataSource) : MappingSqlQuery<Actor>(ds, "select id, first_name, last_name from t_actor where id = ?") {

	init {
		declareParameter(SqlParameter("id", Types.INTEGER))
		compile()
	}

	override fun mapRow(rs: ResultSet, rowNumber: Int) = Actor(
			rs.getLong("id"),
			rs.getString("first_name"),
			rs.getString("last_name")
	)
}
```

Class này kế thừa `MappingSqlQuery` được tham số hóa với kiểu `Actor`. Constructor của truy vấn tùy chỉnh này nhận một `DataSource` làm tham số duy nhất. Trong constructor này, bạn có thể gọi constructor của superclass với `DataSource` và câu SQL cần chạy để lấy các hàng cho truy vấn này. Câu SQL này được dùng để tạo một `PreparedStatement`, nên nó có thể chứa placeholder cho bất kỳ tham số nào được truyền vào khi thực thi. Bạn phải khai báo mỗi tham số bằng method `declareParameter`, truyền vào một `SqlParameter`. `SqlParameter` nhận một tên và kiểu JDBC như được định nghĩa trong `java.sql.Types`. Sau khi định nghĩa mọi tham số, bạn có thể gọi method `compile()` để câu lệnh được chuẩn bị và chạy sau đó. Class này thread-safe sau khi được biên dịch, nên miễn là các instance này được tạo khi DAO được khởi tạo, chúng có thể được giữ làm biến instance và được tái sử dụng. Ví dụ sau cho thấy cách định nghĩa một class như vậy:

**Java**

```java
private ActorMappingQuery actorMappingQuery;

@Autowired
public void setDataSource(DataSource dataSource) {
	this.actorMappingQuery = new ActorMappingQuery(dataSource);
}

public Actor getActor(Long id) {
	return actorMappingQuery.findObject(id);
}
```

**Kotlin**

```kotlin
private val actorMappingQuery = ActorMappingQuery(dataSource)

fun getActor(id: Long) = actorMappingQuery.findObject(id)
```

Method trong ví dụ trên lấy actor có `id` được truyền vào làm tham số duy nhất. Vì ta chỉ muốn một object được trả về, ta gọi method tiện lợi `findObject` với `id` làm tham số. Nếu thay vào đó ta có một truy vấn trả về một danh sách object và nhận thêm tham số, ta sẽ dùng một trong các method `execute` nhận một mảng giá trị tham số được truyền dưới dạng varargs. Ví dụ sau cho thấy một method như vậy:

**Java**

```java
public List<Actor> searchForActors(int age, String namePattern) {
	return actorSearchMappingQuery.execute(age, namePattern);
}
```

**Kotlin**

```kotlin
fun searchForActors(age: Int, namePattern: String) =
			actorSearchMappingQuery.execute(age, namePattern)
```

<a id="jdbc-SqlUpdate"></a>
## Dùng `SqlUpdate` (Using `SqlUpdate`)

Class `SqlUpdate` đóng gói một câu update SQL. Giống như truy vấn, một object update có thể tái sử dụng, và giống mọi class `RdbmsOperation`, một update có thể có tham số và được định nghĩa bằng SQL. Class này cung cấp một số method `update(..)` tương tự các method `execute(..)` của các object truy vấn. Class `SqlUpdate` là class cụ thể. Nó có thể được kế thừa — ví dụ, để thêm một method update tùy chỉnh. Tuy nhiên, bạn không phải kế thừa class `SqlUpdate`, vì nó có thể dễ dàng được tham số hóa bằng cách đặt SQL và khai báo tham số. Ví dụ sau tạo một method update tùy chỉnh tên `execute`:

**Java**

```java
import java.sql.Types;
import javax.sql.DataSource;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.object.SqlUpdate;

public class UpdateCreditRating extends SqlUpdate {

	public UpdateCreditRating(DataSource ds) {
		setDataSource(ds);
		setSql("update customer set credit_rating = ? where id = ?");
		declareParameter(new SqlParameter("creditRating", Types.NUMERIC));
		declareParameter(new SqlParameter("id", Types.NUMERIC));
		compile();
	}

	/**
	 * @param id for the Customer to be updated
	 * @param rating the new value for credit rating
	 * @return number of rows updated
	 */
	public int execute(int id, int rating) {
		return update(rating, id);
	}
}
```

**Kotlin**

```kotlin
import java.sql.Types
import javax.sql.DataSource
import org.springframework.jdbc.core.SqlParameter
import org.springframework.jdbc.`object`.SqlUpdate

class UpdateCreditRating(ds: DataSource) : SqlUpdate() {

	init {
		setDataSource(ds)
		sql = "update customer set credit_rating = ? where id = ?"
		declareParameter(SqlParameter("creditRating", Types.NUMERIC))
		declareParameter(SqlParameter("id", Types.NUMERIC))
		compile()
	}

	/**
	 * @param id for the Customer to be updated
	 * @param rating the new value for credit rating
	 * @return number of rows updated
	 */
	fun execute(id: Int, rating: Int): Int {
		return update(rating, id)
	}
}
```

<a id="jdbc-StoredProcedure"></a>
## Dùng `StoredProcedure` (Using `StoredProcedure`)

Class `StoredProcedure` là một superclass `abstract` cho các abstraction object của stored procedure RDBMS.

Property `sql` được kế thừa là tên của stored procedure trong RDBMS.

Để định nghĩa một tham số cho class `StoredProcedure`, bạn có thể dùng một `SqlParameter` hoặc một trong các subclass của nó. Bạn phải chỉ định tên tham số và kiểu SQL trong constructor, như đoạn code sau:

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

Kiểu SQL được chỉ định bằng các hằng số `java.sql.Types`.

Dòng đầu tiên (với `SqlParameter`) khai báo một tham số IN. Bạn có thể dùng tham số IN cho cả lời gọi stored procedure và truy vấn dùng `SqlQuery` và các subclass của nó (được trình bày trong [Hiểu `SqlQuery`](#jdbc-SqlQuery)).

Dòng thứ hai (với `SqlOutParameter`) khai báo một tham số `out` để dùng trong lời gọi stored procedure. Cũng có `SqlInOutParameter` cho các tham số `InOut` (tham số cung cấp một giá trị `in` cho procedure và cũng trả về một giá trị).

Với tham số `in`, ngoài tên và kiểu SQL, bạn có thể chỉ định scale cho dữ liệu số hoặc tên kiểu cho các kiểu cơ sở dữ liệu tùy chỉnh. Với tham số `out`, bạn có thể cung cấp một `RowMapper` để xử lý ánh xạ các hàng được trả về từ một `REF` cursor. Một lựa chọn khác là chỉ định một `SqlReturnType` cho phép bạn định nghĩa cách xử lý tùy chỉnh cho các giá trị trả về.

Ví dụ tiếp theo về một DAO đơn giản dùng một `StoredProcedure` để gọi một hàm (`sysdate()`), vốn có sẵn trong mọi cơ sở dữ liệu Oracle. Để dùng chức năng stored procedure, bạn phải tạo một class kế thừa `StoredProcedure`. Trong ví dụ này, class `StoredProcedure` là một inner class. Tuy nhiên, nếu cần tái sử dụng `StoredProcedure`, bạn có thể khai báo nó là một class cấp cao nhất. Ví dụ này không có tham số đầu vào, nhưng một tham số đầu ra được khai báo kiểu date bằng class `SqlOutParameter`. Method `execute()` chạy procedure và trích xuất ngày được trả về từ `Map` kết quả. `Map` kết quả có một mục cho mỗi tham số đầu ra đã khai báo (trong trường hợp này chỉ có một), dùng tên tham số làm key. Listing sau cho thấy class StoredProcedure tùy chỉnh của ta:

**Java**

```java
import java.sql.Types;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.object.StoredProcedure;

public class StoredProcedureDao {

	private GetSysdateProcedure getSysdate;

	@Autowired
	public void init(DataSource dataSource) {
		this.getSysdate = new GetSysdateProcedure(dataSource);
	}

	public Date getSysdate() {
		return getSysdate.execute();
	}

	private class GetSysdateProcedure extends StoredProcedure {

		private static final String SQL = "sysdate";

		public GetSysdateProcedure(DataSource dataSource) {
			setDataSource(dataSource);
			setFunction(true);
			setSql(SQL);
			declareParameter(new SqlOutParameter("date", Types.DATE));
			compile();
		}

		public Date execute() {
			// the 'sysdate' sproc has no input parameters, so an empty Map is supplied...
			Map<String, Object> results = execute(new HashMap<String, Object>());
			Date sysdate = (Date) results.get("date");
			return sysdate;
		}
	}

}
```

**Kotlin**

```kotlin
import java.sql.Types
import java.util.Date
import java.util.Map
import javax.sql.DataSource
import org.springframework.jdbc.core.SqlOutParameter
import org.springframework.jdbc.object.StoredProcedure

class StoredProcedureDao(dataSource: DataSource) {

	private val SQL = "sysdate"

	private val getSysdate = GetSysdateProcedure(dataSource)

	val sysdate: Date
		get() = getSysdate.execute()

	private inner class GetSysdateProcedure(dataSource: DataSource) : StoredProcedure() {

		init {
			setDataSource(dataSource)
			isFunction = true
			sql = SQL
			declareParameter(SqlOutParameter("date", Types.DATE))
			compile()
		}

		fun execute(): Date {
			// the 'sysdate' sproc has no input parameters, so an empty Map is supplied...
			val results = execute(mutableMapOf<String, Any>())
			return results["date"] as Date
		}
	}
}
```

Ví dụ sau về một `StoredProcedure` có hai tham số đầu ra (trong trường hợp này là các REF cursor của Oracle):

**Java**

```java
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.object.StoredProcedure;

public class TitlesAndGenresStoredProcedure extends StoredProcedure {

	private static final String SPROC_NAME = "AllTitlesAndGenres";

	public TitlesAndGenresStoredProcedure(DataSource dataSource) {
		super(dataSource, SPROC_NAME);
		declareParameter(new SqlOutParameter("titles", OracleTypes.CURSOR, new TitleMapper()));
		declareParameter(new SqlOutParameter("genres", OracleTypes.CURSOR, new GenreMapper()));
		compile();
	}

	public Map<String, Object> execute() {
		// again, this sproc has no input parameters, so an empty Map is supplied
		return super.execute(new HashMap<String, Object>());
	}
}
```

**Kotlin**

```kotlin
import java.util.HashMap
import javax.sql.DataSource
import oracle.jdbc.OracleTypes
import org.springframework.jdbc.core.SqlOutParameter
import org.springframework.jdbc.`object`.StoredProcedure

class TitlesAndGenresStoredProcedure(dataSource: DataSource) : StoredProcedure(dataSource, SPROC_NAME) {

	companion object {
		private const val SPROC_NAME = "AllTitlesAndGenres"
	}

	init {
		declareParameter(SqlOutParameter("titles", OracleTypes.CURSOR, TitleMapper()))
		declareParameter(SqlOutParameter("genres", OracleTypes.CURSOR, GenreMapper()))
		compile()
	}

	fun execute(): Map<String, Any> {
		// again, this sproc has no input parameters, so an empty Map is supplied
		return super.execute(HashMap<String, Any>())
	}
}
```

Hãy chú ý cách các biến thể overload của method `declareParameter(..)` được dùng trong constructor `TitlesAndGenresStoredProcedure` được truyền các instance implementation `RowMapper`. Đây là một cách rất tiện lợi và mạnh mẽ để tái sử dụng chức năng đã có. Hai ví dụ tiếp theo cung cấp code cho hai implementation `RowMapper`.

Class `TitleMapper` ánh xạ một `ResultSet` sang một domain object `Title` cho mỗi hàng trong `ResultSet` được cung cấp, như sau:

**Java**

```java
import java.sql.ResultSet;
import java.sql.SQLException;
import com.foo.domain.Title;
import org.springframework.jdbc.core.RowMapper;

public final class TitleMapper implements RowMapper<Title> {

	public Title mapRow(ResultSet rs, int rowNum) throws SQLException {
		Title title = new Title();
		title.setId(rs.getLong("id"));
		title.setName(rs.getString("name"));
		return title;
	}
}
```

**Kotlin**

```kotlin
import java.sql.ResultSet
import com.foo.domain.Title
import org.springframework.jdbc.core.RowMapper

class TitleMapper : RowMapper<Title> {

	override fun mapRow(rs: ResultSet, rowNum: Int) =
			Title(rs.getLong("id"), rs.getString("name"))
}
```

Class `GenreMapper` ánh xạ một `ResultSet` sang một domain object `Genre` cho mỗi hàng trong `ResultSet` được cung cấp, như sau:

**Java**

```java
import java.sql.ResultSet;
import java.sql.SQLException;
import com.foo.domain.Genre;
import org.springframework.jdbc.core.RowMapper;

public final class GenreMapper implements RowMapper<Genre> {

	public Genre mapRow(ResultSet rs, int rowNum) throws SQLException {
		return new Genre(rs.getString("name"));
	}
}
```

**Kotlin**

```kotlin
import java.sql.ResultSet
import com.foo.domain.Genre
import org.springframework.jdbc.core.RowMapper

class GenreMapper : RowMapper<Genre> {

	override fun mapRow(rs: ResultSet, rowNum: Int): Genre {
		return Genre(rs.getString("name"))
	}
}
```

Để truyền tham số cho một stored procedure có một hoặc nhiều tham số đầu vào trong định nghĩa của nó trong RDBMS, bạn có thể viết một method `execute(..)` có kiểu mạnh, ủy quyền cho method `execute(Map)` không có kiểu trong superclass, như ví dụ sau:

**Java**

```java
import java.sql.Types;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.object.StoredProcedure;

public class TitlesAfterDateStoredProcedure extends StoredProcedure {

	private static final String SPROC_NAME = "TitlesAfterDate";
	private static final String CUTOFF_DATE_PARAM = "cutoffDate";

	public TitlesAfterDateStoredProcedure(DataSource dataSource) {
		super(dataSource, SPROC_NAME);
		declareParameter(new SqlParameter(CUTOFF_DATE_PARAM, Types.DATE));
		declareParameter(new SqlOutParameter("titles", OracleTypes.CURSOR, new TitleMapper()));
		compile();
	}

	public Map<String, Object> execute(Date cutoffDate) {
		Map<String, Object> inputs = new HashMap<String, Object>();
		inputs.put(CUTOFF_DATE_PARAM, cutoffDate);
		return super.execute(inputs);
	}
}
```

**Kotlin**

```kotlin
import java.sql.Types
import java.util.Date
import javax.sql.DataSource
import oracle.jdbc.OracleTypes
import org.springframework.jdbc.core.SqlOutParameter
import org.springframework.jdbc.core.SqlParameter
import org.springframework.jdbc.`object`.StoredProcedure

class TitlesAfterDateStoredProcedure(dataSource: DataSource) : StoredProcedure(dataSource, SPROC_NAME) {

	companion object {
		private const val SPROC_NAME = "TitlesAfterDate"
		private const val CUTOFF_DATE_PARAM = "cutoffDate"
	}

	init {
		declareParameter(SqlParameter(CUTOFF_DATE_PARAM, Types.DATE))
		declareParameter(SqlOutParameter("titles", OracleTypes.CURSOR, TitleMapper()))
		compile()
	}

	fun execute(cutoffDate: Date) = super.execute(
			mapOf<String, Any>(CUTOFF_DATE_PARAM to cutoffDate))
}
```

