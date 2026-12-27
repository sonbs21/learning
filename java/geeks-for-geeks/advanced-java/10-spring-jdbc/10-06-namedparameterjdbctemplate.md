# Spring – NamedParameterJdbcTemplate

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-namedparameterjdbctemplate/

`NamedParameterJdbcTemplate` là một lớp trong framework Spring JDBC, giúp việc truy cập cơ sở dữ liệu tốt hơn bằng cách cho phép dùng tham số có tên (named parameter) thay cho ký tự giữ chỗ `?` truyền thống. Nó hoạt động như một lớp bọc (wrapper) quanh `JdbcTemplate` và bên trong giao việc thực thi lại cho `JdbcTemplate`.

- Cho phép dùng tham số có tên (ví dụ `:id`, `:name`) thay cho tham số theo vị trí.
- Hỗ trợ truyền tham số bằng `Map` hoặc `SqlParameterSource` cho linh hoạt.
- Giúp code dễ đọc hơn và giảm lỗi do sắp xếp sai thứ tự tham số.

#### Cú pháp của `execute()`

```java
public <T> T execute(String sql, SqlParameterSource paramSource, PreparedStatementCallback<T> action)
```

- `sql`: câu truy vấn SQL có tham số có tên (ví dụ `:id`, `:name`)
- `paramSource`: một lớp cài đặt `SqlParameterSource` (như `MapSqlParameterSource`) để gắn tham số
- `paramMap`: gắn tham số dựa trên `Map` (cách đơn giản hơn)
- `action`: callback interface dùng để thực thi thao tác trên `PreparedStatement`

*Ghi chú của người dịch: `paramMap` không có trong chữ ký ở trên; nó thuộc một overload khác: `execute(String sql, Map<String, ?> paramMap, PreparedStatementCallback<T> action)`.*

### Triển khai từng bước

Phần này minh họa cách cấu hình, cài đặt và chạy một ứng dụng Spring dùng `NamedParameterJdbcTemplate` để thực hiện các thao tác với cơ sở dữ liệu một cách có cấu trúc.

#### Bước 1: Tạo bảng trong cơ sở dữ liệu

- Tạo một bảng để lưu dữ liệu sinh viên.
- Đảm bảo `id` là khóa chính.

```sql
CREATE TABLE STUDENT (
    id INT PRIMARY KEY,
    name VARCHAR(45),
    department VARCHAR(45)
);
```

#### Bước 2: Thêm dependency Maven

- Thêm Spring JDBC và Spring Context cho các thao tác với cơ sở dữ liệu.
- Thêm MySQL driver để kết nối cơ sở dữ liệu.

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.23</version>
    </dependency>

    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.23</version>
    </dependency>

    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.28</version>
    </dependency>
</dependencies>
```

#### Bước 3: Cấu hình Spring bean (`AppConfig.java`)

- Cấu hình `DataSource` để kết nối tới cơ sở dữ liệu.
- Định nghĩa bean `NamedParameterJdbcTemplate`.

```java
@Configuration
@ComponentScan(basePackages = "com.example")
public class AppConfig {

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl("jdbc:mysql://localhost:3306/school_db");
        ds.setUsername("dbuser");
        ds.setPassword("securepassword");
        return ds;
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate() {
        return new NamedParameterJdbcTemplate(dataSource());
    }
}
```

#### Bước 4: Tạo lớp model (`Student.java`)

- Đại diện cho bảng `STUDENT`.
- Chứa các trường, constructor và getter/setter.

```java
public class Student {
    private int id;
    private String name;
    private String department;

    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    // getters and setters
}
```

*Ghi chú của người dịch: lớp `Student` không ghi đè `toString()`, nên `System.out::println` ở Bước 6 sẽ in ra dạng `Student@1b2c3d4` chứ không phải `Student [id=1, name=Geek, department=Computer Science]` như kết quả trong bài. Cần thêm phương thức `toString()` trả về đúng định dạng đó.*

#### Bước 5: Tạo lớp DAO (`StudentDao.java`)

- Xử lý các thao tác với cơ sở dữ liệu.
- Dùng tham số có tên cho các câu truy vấn SQL.

```java
@Repository
public class StudentDao {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    public StudentDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insertStudent(Student student) {
        String sql = "INSERT INTO STUDENT (id, name, department) VALUES (:id, :name, :dept)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", student.getId())
                .addValue("name", student.getName())
                .addValue("dept", student.getDepartment());

        jdbcTemplate.update(sql, params);
    }

    public Optional<Student> findById(int id) {
        String sql = "SELECT * FROM STUDENT WHERE id = :id";

        try {
            Student student = jdbcTemplate.queryForObject(
                    sql,
                    Collections.singletonMap("id", id),
                    (rs, rowNum) -> new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("department"))
            );
            return Optional.of(student);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
```

#### Bước 6: Chạy ứng dụng

- Nạp Spring context.
- Thêm và lấy dữ liệu sinh viên.

```java
public class StudentApplication {
    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        StudentDao dao = context.getBean(StudentDao.class);

        Student student = new Student(1, "Geek", "Computer Science");
        dao.insertStudent(student);

        dao.findById(1).ifPresent(System.out::println);

        context.close();
    }
}
```

*Ghi chú của người dịch: các đoạn code ở Bước 3–6 lược bỏ dòng `package` và `import`. Cần tự thêm, ví dụ `org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate`, `org.springframework.jdbc.core.namedparam.MapSqlParameterSource`, `org.springframework.dao.EmptyResultDataAccessException`, `java.util.Optional`, `java.util.Collections`. Các lớp phải nằm trong package `com.example` (hoặc package con) thì `@ComponentScan(basePackages = "com.example")` mới tìm thấy `StudentDao`. Ngoài ra `id` là khóa chính, nên chạy chương trình lần thứ hai sẽ lỗi trùng khóa ở lệnh `insertStudent`.*

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20251007145406765645/Output.jpg)

```
Student [id=1, name=Geek, department=Computer Science]
```

#### Lợi ích của NamedParameterJdbcTemplate so với JdbcTemplate

- Dùng tham số có tên thay cho ký tự giữ chỗ `?`.
- Câu truy vấn dễ đọc và dễ bảo trì hơn.
- Giảm lỗi trong các câu truy vấn SQL phức tạp.
- Đơn giản hóa việc ánh xạ tham số và giúp code rõ ràng hơn.
