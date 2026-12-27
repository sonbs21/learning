# Thao tác batch JDBC (JDBC Batch Operations)

> Nguồn: [JDBC Batch Operations](https://docs.spring.io/spring-framework/reference/data-access/jdbc/advanced.html) (Spring Framework 7.1.0)

Hầu hết JDBC driver cho hiệu năng tốt hơn nếu bạn gộp (batch) nhiều lời gọi tới cùng một prepared statement. Bằng cách nhóm các update thành batch, bạn giới hạn số lần đi-về (round trip) tới cơ sở dữ liệu.

<a id="jdbc-batch-classic"></a>
## Thao tác batch cơ bản với `JdbcTemplate` (Basic Batch Operations with `JdbcTemplate`)

Bạn thực hiện xử lý batch với `JdbcTemplate` bằng cách implement hai method của một interface đặc biệt, `BatchPreparedStatementSetter`, và truyền implementation đó làm tham số thứ hai trong lời gọi method `batchUpdate`. Bạn có thể dùng method `getBatchSize` để cung cấp kích thước của batch hiện tại. Bạn có thể dùng method `setValues` để đặt giá trị cho các tham số của prepared statement. Method này được gọi số lần bằng giá trị bạn chỉ định trong lời gọi `getBatchSize`. Ví dụ sau cập nhật bảng `t_actor` dựa trên các mục trong một list, và toàn bộ list được dùng làm batch:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public int[] batchUpdate(final List<Actor> actors) {
		return this.jdbcTemplate.batchUpdate(
				"update t_actor set first_name = ?, last_name = ? where id = ?",
				new BatchPreparedStatementSetter() {
					public void setValues(PreparedStatement ps, int i) throws SQLException {
						Actor actor = actors.get(i);
						ps.setString(1, actor.getFirstName());
						ps.setString(2, actor.getLastName());
						ps.setLong(3, actor.getId().longValue());
					}
					public int getBatchSize() {
						return actors.size();
					}
				});
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	fun batchUpdate(actors: List<Actor>): IntArray {
		return jdbcTemplate.batchUpdate(
				"update t_actor set first_name = ?, last_name = ? where id = ?",
				object: BatchPreparedStatementSetter {
					override fun setValues(ps: PreparedStatement, i: Int) {
						ps.setString(1, actors[i].firstName)
						ps.setString(2, actors[i].lastName)
						ps.setLong(3, actors[i].id)
					}

					override fun getBatchSize() = actors.size
				})
	}

	// ... additional methods
}
```

Nếu bạn xử lý một luồng update hoặc đọc từ một file, bạn có thể có kích thước batch ưa thích, nhưng batch cuối cùng có thể không có đủ số mục đó. Trong trường hợp này, bạn có thể dùng interface `InterruptibleBatchPreparedStatementSetter`, cho phép bạn ngắt một batch khi nguồn đầu vào đã cạn. Method `isBatchExhausted` cho phép bạn báo hiệu kết thúc batch.

<a id="jdbc-batch-list"></a>
## Thao tác batch với một danh sách object (Batch Operations with a List of Objects)

Cả `JdbcTemplate` và `NamedParameterJdbcTemplate` đều cung cấp một cách khác để thực hiện batch update. Thay vì implement một interface batch đặc biệt, bạn cung cấp mọi giá trị tham số trong lời gọi dưới dạng một list. Framework lặp qua các giá trị này và dùng một prepared statement setter nội bộ. API khác nhau tùy theo bạn có dùng tham số có tên hay không. Với tham số có tên, bạn cung cấp một mảng `SqlParameterSource`, một mục cho mỗi thành viên của batch. Bạn có thể dùng các method tiện lợi `SqlParameterSourceUtils.createBatch` để tạo mảng này, truyền vào một mảng các object kiểu bean (với các getter method tương ứng với tham số), các instance `Map` có key kiểu `String` (chứa các tham số tương ứng làm value), hoặc kết hợp cả hai.

Ví dụ sau cho thấy một batch update dùng tham số có tên:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private NamedParameterTemplate namedParameterJdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
	}

	public int[] batchUpdate(List<Actor> actors) {
		return this.namedParameterJdbcTemplate.batchUpdate(
				"update t_actor set first_name = :firstName, last_name = :lastName where id = :id",
				SqlParameterSourceUtils.createBatch(actors));
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val namedParameterJdbcTemplate = NamedParameterJdbcTemplate(dataSource)

	fun batchUpdate(actors: List<Actor>): IntArray {
		return this.namedParameterJdbcTemplate.batchUpdate(
				"update t_actor set first_name = :firstName, last_name = :lastName where id = :id",
				SqlParameterSourceUtils.createBatch(actors));
	}

		// ... additional methods
}
```

Với một câu lệnh SQL dùng các placeholder `?` cổ điển, bạn truyền vào một list chứa mảng object với các giá trị update. Mảng object này phải có một mục cho mỗi placeholder trong câu lệnh SQL, và chúng phải theo cùng thứ tự như được định nghĩa trong câu lệnh SQL.

Ví dụ sau giống ví dụ trước, ngoại trừ việc nó dùng các placeholder `?` cổ điển của JDBC:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public int[] batchUpdate(final List<Actor> actors) {
		List<Object[]> batch = new ArrayList<>();
		for (Actor actor : actors) {
			Object[] values = new Object[] {
					actor.getFirstName(), actor.getLastName(), actor.getId()};
			batch.add(values);
		}
		return this.jdbcTemplate.batchUpdate(
				"update t_actor set first_name = ?, last_name = ? where id = ?",
				batch);
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	fun batchUpdate(actors: List<Actor>): IntArray {
		val batch = mutableListOf<Array<Any>>()
		for (actor in actors) {
			batch.add(arrayOf(actor.firstName, actor.lastName, actor.id))
		}
		return jdbcTemplate.batchUpdate(
				"update t_actor set first_name = ?, last_name = ? where id = ?", batch)
	}

	// ... additional methods
}
```

Mọi method batch update đã mô tả trước đó đều trả về một mảng `int` chứa số hàng bị ảnh hưởng cho mỗi mục batch. Số đếm này do JDBC driver báo cáo. Nếu số đếm không có sẵn, JDBC driver trả về giá trị `-2`.

> **Ghi chú (Note)**
>
> Trong kịch bản như vậy, với việc tự động đặt giá trị trên một `PreparedStatement` bên dưới, kiểu JDBC tương ứng cho mỗi giá trị cần được suy ra từ kiểu Java cho trước. Dù điều này thường hoạt động tốt, vẫn có khả năng xảy ra vấn đề (ví dụ, với các giá trị `null` chứa trong Map). Mặc định, Spring gọi `ParameterMetaData.getParameterType` trong trường hợp đó, điều này có thể tốn kém với JDBC driver của bạn. Bạn nên dùng phiên bản driver mới và cân nhắc đặt property `spring.jdbc.getParameterType.ignore` thành `true` (dưới dạng JVM system property hoặc qua cơ chế [`SpringProperties`](https://docs.spring.io/spring-framework/reference/appendix.html#appendix-spring-properties)) nếu bạn gặp vấn đề hiệu năng cụ thể cho ứng dụng.
>
> Kể từ 6.1.2, Spring bỏ qua việc phân giải `getParameterType` mặc định trên PostgreSQL và MS SQL Server. Đây là một tối ưu hóa phổ biến để tránh thêm các lần đi-về tới DBMS chỉ để phân giải kiểu tham số, vốn được biết là tạo khác biệt rất đáng kể trên PostgreSQL và MS SQL Server nói riêng, đặc biệt cho các thao tác batch. Nếu bạn gặp tác dụng phụ, ví dụ khi đặt một mảng byte thành null mà không chỉ định kiểu cụ thể, bạn có thể đặt tường minh cờ `spring.jdbc.getParameterType.ignore=false` dưới dạng system property (xem ở trên) để khôi phục việc phân giải `getParameterType` đầy đủ.
>
> Ngoài ra, bạn có thể cân nhắc chỉ định tường minh các kiểu JDBC tương ứng, hoặc qua một `BatchPreparedStatementSetter` (như đã trình bày trước đó), qua một mảng kiểu tường minh được truyền cho lời gọi dựa trên `List<Object[]>`, qua các lời gọi `registerSqlType` trên một instance `MapSqlParameterSource` tùy chỉnh, qua một `BeanPropertySqlParameterSource` suy ra kiểu SQL từ kiểu property được khai báo trong Java ngay cả với giá trị null, hoặc qua việc cung cấp các instance `SqlParameterValue` riêng lẻ thay vì giá trị null thuần.

<a id="jdbc-batch-multi"></a>
## Thao tác batch với nhiều batch (Batch Operations with Multiple Batches)

Ví dụ batch update trước xử lý các batch lớn đến mức bạn muốn chia chúng thành nhiều batch nhỏ hơn. Bạn có thể làm điều này với các method đã đề cập trước đó bằng cách gọi method `batchUpdate` nhiều lần, nhưng giờ đã có một method tiện lợi hơn. Method này nhận, ngoài câu lệnh SQL, một `Collection` các object chứa tham số, số lượng update thực hiện cho mỗi batch, và một `ParameterizedPreparedStatementSetter` để đặt giá trị cho các tham số của prepared statement. Framework lặp qua các giá trị được cung cấp và chia các lời gọi update thành các batch với kích thước được chỉ định.

Ví dụ sau cho thấy một batch update dùng kích thước batch là 100:

**Java**

```java
public class JdbcActorDao implements ActorDao {

	private JdbcTemplate jdbcTemplate;

	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public int[][] batchUpdate(final Collection<Actor> actors) {
		int[][] updateCounts = jdbcTemplate.batchUpdate(
				"update t_actor set first_name = ?, last_name = ? where id = ?",
				actors,
				100,
				(PreparedStatement ps, Actor actor) -> {
					ps.setString(1, actor.getFirstName());
					ps.setString(2, actor.getLastName());
					ps.setLong(3, actor.getId().longValue());
				});
		return updateCounts;
	}

	// ... additional methods
}
```

**Kotlin**

```kotlin
class JdbcActorDao(dataSource: DataSource) : ActorDao {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	fun batchUpdate(actors: List<Actor>): Array<IntArray> {
		return jdbcTemplate.batchUpdate(
					"update t_actor set first_name = ?, last_name = ? where id = ?",
					actors, 100) { ps, argument ->
			ps.setString(1, argument.firstName)
			ps.setString(2, argument.lastName)
			ps.setLong(3, argument.id)
		}
	}

	// ... additional methods
}
```

Method batch update cho lời gọi này trả về một mảng các mảng `int`, chứa một phần tử mảng cho mỗi batch với một mảng số hàng bị ảnh hưởng cho mỗi update. Độ dài của mảng cấp cao nhất cho biết số batch đã chạy, và độ dài của mảng cấp hai cho biết số update trong batch đó. Số update trong mỗi batch nên bằng kích thước batch được cung cấp cho mọi batch (ngoại trừ batch cuối có thể ít hơn), tùy thuộc vào tổng số object update được cung cấp. Số đếm update cho mỗi câu lệnh update là số do JDBC driver báo cáo. Nếu số đếm không có sẵn, JDBC driver trả về giá trị `-2`.
