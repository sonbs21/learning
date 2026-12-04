# Hỗ trợ DAO (DAO Support)

> Nguồn: [DAO Support](https://docs.spring.io/spring-framework/reference/data-access/dao.html) (Spring Framework 7.1.0)

Hỗ trợ Data Access Object (DAO) trong Spring nhằm giúp làm việc với các công nghệ truy cập dữ liệu (như JDBC, Hibernate hoặc JPA) một cách nhất quán dễ dàng hơn. Điều này cho phép bạn chuyển đổi giữa các công nghệ persistence nói trên khá dễ dàng, và cũng cho phép bạn viết code mà không phải lo bắt các exception đặc thù của từng công nghệ.

<a id="dao-exceptions"></a>
## Cây phân cấp Exception nhất quán (Consistent Exception Hierarchy)

Spring cung cấp một cơ chế chuyển đổi tiện lợi từ các exception đặc thù của công nghệ, như `SQLException`, sang cây phân cấp class exception riêng của nó, với `DataAccessException` là exception gốc. Các exception này bọc exception gốc để không bao giờ có nguy cơ bạn mất thông tin về điều gì có thể đã sai.

Ngoài các exception JDBC, Spring cũng có thể bọc các exception đặc thù của JPA và Hibernate, chuyển chúng thành một tập các runtime exception tập trung. Điều này cho phép bạn xử lý hầu hết các exception persistence không thể phục hồi chỉ ở các tầng thích hợp, mà không có các khối catch-and-throw boilerplate phiền phức và khai báo exception trong các DAO. (Tuy vậy, bạn vẫn có thể bắt và xử lý exception ở bất cứ đâu cần.) Như đã đề cập ở trên, các exception JDBC (kể cả các dialect đặc thù của cơ sở dữ liệu) cũng được chuyển sang cùng cây phân cấp, nghĩa là bạn có thể thực hiện một số thao tác với JDBC trong một mô hình lập trình nhất quán.

Thảo luận trên đúng với các class template khác nhau trong hỗ trợ của Spring cho các framework ORM khác nhau. Nếu bạn dùng các class dựa trên interceptor, ứng dụng phải tự lo xử lý `HibernateExceptions` và `PersistenceExceptions`, tốt nhất là ủy quyền cho các method `convertHibernateAccessException(..)` hoặc `convertJpaAccessException(..)` tương ứng của `SessionFactoryUtils`. Các method này chuyển exception thành các exception tương thích với các exception trong cây phân cấp exception `org.springframework.dao`. Vì `PersistenceExceptions` là unchecked, chúng cũng có thể bị ném ra (dù phải hy sinh abstraction DAO chung về mặt exception).

Hình sau cho thấy cây phân cấp exception mà Spring cung cấp. (Lưu ý rằng cây phân cấp class chi tiết trong hình chỉ cho thấy một tập con của toàn bộ cây phân cấp `DataAccessException`.)

![DataAccessException](https://docs.spring.io/spring-framework/reference/_images/DataAccessException.png)

<a id="dao-annotations"></a>
## Các annotation dùng để cấu hình class DAO hoặc Repository (Annotations Used to Configure DAO or Repository Classes)

Cách tốt nhất để đảm bảo các Data Access Object (DAO) hoặc repository của bạn cung cấp việc chuyển đổi exception là dùng annotation `@Repository`. Annotation này cũng cho phép hỗ trợ component scanning tìm và cấu hình các DAO và repository mà không cần cung cấp mục cấu hình XML cho chúng. Ví dụ sau cho thấy cách dùng annotation `@Repository`:

**Java**

```java
@Repository (1)
public class SomeMovieFinder implements MovieFinder {
	// ...
}
```

1. Annotation `@Repository`.

**Kotlin**

```kotlin
@Repository (1)
class SomeMovieFinder : MovieFinder {
	// ...
}
```

1. Annotation `@Repository`.

Mọi implementation DAO hoặc repository đều cần truy cập một resource persistence, tùy thuộc vào công nghệ persistence được dùng. Ví dụ, một repository dựa trên JDBC cần truy cập một JDBC `DataSource`, và một repository dựa trên JPA cần truy cập một `EntityManager`. Cách dễ nhất để làm điều này là tiêm phụ thuộc resource này bằng một trong các annotation `@Autowired`, `@Inject`, `@Resource` hoặc `@PersistenceContext`. Ví dụ sau áp dụng cho một repository JPA:

**Java**

```java
@Repository
public class JpaMovieFinder implements MovieFinder {

	@PersistenceContext
	private EntityManager entityManager;

	// ...
}
```

**Kotlin**

```kotlin
@Repository
class JpaMovieFinder : MovieFinder {

	@PersistenceContext
	private lateinit var entityManager: EntityManager

	// ...
}
```

Nếu bạn dùng các API Hibernate cổ điển, bạn có thể tiêm `SessionFactory`, như ví dụ sau:

**Java**

```java
@Repository
public class HibernateMovieFinder implements MovieFinder {

	private SessionFactory sessionFactory;

	@Autowired
	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	// ...
}
```

**Kotlin**

```kotlin
@Repository
class HibernateMovieFinder(private val sessionFactory: SessionFactory) : MovieFinder {
	// ...
}
```

Ví dụ cuối cùng ta trình bày ở đây là cho hỗ trợ JDBC điển hình. Bạn có thể tiêm `DataSource` vào một method khởi tạo hoặc một constructor, nơi bạn tạo một `JdbcTemplate` và các class hỗ trợ truy cập dữ liệu khác (như `SimpleJdbcCall` và các class khác) bằng `DataSource` này. Ví dụ sau autowire một `DataSource`:

**Java**

```java
@Repository
public class JdbcMovieFinder implements MovieFinder {

	private JdbcTemplate jdbcTemplate;

	@Autowired
	public void init(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	// ...
}
```

**Kotlin**

```kotlin
@Repository
class JdbcMovieFinder(dataSource: DataSource) : MovieFinder {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	// ...
}
```

> **Ghi chú (Note)**
>
> Xem phần trình bày cụ thể về từng công nghệ persistence để biết chi tiết cách cấu hình application context để tận dụng các annotation này.
