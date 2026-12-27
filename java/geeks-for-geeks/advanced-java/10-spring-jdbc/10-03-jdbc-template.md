# Spring JDBC Template

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-jdbc-template/

Spring JDBC Template là một phần của [Spring Framework](../06-spring-core/06-01-introduction-to-spring-framework.md), giúp đơn giản hóa các thao tác với cơ sở dữ liệu bằng cách loại bỏ code JDBC lặp đi lặp lại. Nó cung cấp một cách gọn gàng và hiệu quả để làm việc với cơ sở dữ liệu quan hệ bằng các câu truy vấn SQL. Nó tự động lo việc quản lý kết nối, xử lý ngoại lệ và dọn dẹp tài nguyên.

- Giảm code JDBC lặp lại như tự mở/đóng kết nối
- Có sẵn cơ chế xử lý ngoại lệ thông qua hệ thống phân cấp `DataAccessException` của Spring
- Hỗ trợ thực thi dễ dàng các câu truy vấn SQL, câu lệnh cập nhật và ánh xạ kết quả

#### Các loại JDBC Driver

Có 4 loại JDBC Driver.

**1. JDBC-ODBC Bridge Driver:** kết nối tới cơ sở dữ liệu thông qua một ODBC driver và phụ thuộc vào nền tảng. Không được khuyến nghị dùng cho môi trường production.

- Dùng ODBC driver để kết nối tới cơ sở dữ liệu
- Phụ thuộc nền tảng và hiện đã lỗi thời

**2. Native API Driver:** dùng API gốc (native) của cơ sở dữ liệu để giao tiếp và chỉ được viết một phần bằng Java. Nó cũng phụ thuộc vào nền tảng.

- Dùng các thư viện native riêng của từng cơ sở dữ liệu
- Nhanh hơn loại 1 nhưng không hoàn toàn khả chuyển (portable)

**3. Network Protocol Driver:** dùng middleware để giao tiếp với cơ sở dữ liệu và được viết hoàn toàn bằng Java. Nó độc lập với nền tảng.

- Dùng một máy chủ middleware để giao tiếp
- Hỗ trợ nhiều loại cơ sở dữ liệu và độc lập nền tảng

**4. Thin Driver:** giao tiếp trực tiếp với cơ sở dữ liệu bằng giao thức mạng của chính cơ sở dữ liệu đó và được viết hoàn toàn bằng Java. Đây là loại JDBC driver được dùng phổ biến nhất.

- Giao tiếp trực tiếp với cơ sở dữ liệu bằng Java
- Hoàn toàn khả chuyển và được dùng rộng rãi trong các ứng dụng hiện đại

#### Kiến trúc Java Database Connectivity (JDBC)

Sơ đồ này cho thấy cách một ứng dụng Java làm việc với cơ sở dữ liệu thông qua JDBC, trong đó JDBC Driver Manager đóng vai trò cầu nối giữa Java API và hệ quản trị cơ sở dữ liệu của từng nhà cung cấp.

![Java Database Connectivity](https://media.geeksforgeeks.org/wp-content/uploads/20220223110833/JavaDatabaseConnectivity.jpg)

#### Ưu điểm của JDBC API

- JDBC API giúp truy xuất và thao tác dữ liệu trong cơ sở dữ liệu một cách hiệu quả.
- Hỗ trợ truy vấn và stored procedure.
- Có thể truy cập hầu hết mọi cơ sở dữ liệu đã cài ODBC driver.

#### Nhược điểm của JDBC API

- Phải viết nhiều code trước và sau khi thực thi truy vấn, như tạo kết nối, tạo statement, đóng result set, đóng kết nối, …
- Phải viết code xử lý ngoại lệ ngay trong logic truy cập cơ sở dữ liệu.
- Lặp lại những đoạn code này ở mọi chỗ truy cập cơ sở dữ liệu rất tốn thời gian.

### Truy cập dữ liệu bằng Spring JDBC Template

Có nhiều lựa chọn về cách tiếp cận làm nền tảng cho việc truy cập cơ sở dữ liệu bằng JDBC. Spring framework cung cấp các cách sau:

- JdbcTemplate
- NamedParameterJdbcTemplate
- SimpleJdbcTemplate
- SimpleJdbcInsert và SimpleJdbcCall

*Ghi chú của người dịch: `SimpleJdbcTemplate` đã bị deprecated từ Spring 3.1 và không còn trong các phiên bản Spring hiện đại; tài liệu Spring hiện tại chỉ liệt kê `JdbcTemplate`, `NamedParameterJdbcTemplate`, `SimpleJdbcInsert`/`SimpleJdbcCall` và các RDBMS object (`MappingSqlQuery`, `SqlUpdate`, `StoredProcedure`). Xem thêm ghi chú ở bài [SimpleJdbcTemplate](10-09-simplejdbctemplate.md).*

#### 1. JDBC Template

`JdbcTemplate` là lớp cốt lõi trong module Spring JDBC, giúp đơn giản hóa việc truy cập cơ sở dữ liệu bằng cách loại bỏ code JDBC lặp lại. Nó cung cấp một cách dễ dàng và hiệu quả để thực thi truy vấn SQL và xử lý kết quả.

- Thực thi truy vấn và câu lệnh cập nhật SQL, đồng thời tự động quản lý kết nối và tài nguyên
- Chuyển các exception của JDBC thành hệ thống phân cấp `DataAccessException` thống nhất của Spring
- Đơn giản hóa việc xử lý `ResultSet` nhờ giảm việc tự duyệt và tự xử lý lỗi

Các phương thức thường dùng của lớp `JdbcTemplate`:

| Phương thức | Mô tả |
|---|---|
| `public int update(String query)` | Dùng để thêm, sửa và xóa bản ghi. |
| `public int update(String query, Object... args)` | Dùng để thêm, sửa và xóa bản ghi bằng `PreparedStatement` với các tham số truyền vào. |
| `public T execute(String sql, PreparedStatementCallback action)` | Thực thi truy vấn bằng `PreparedStatementCallback`. |
| `public void execute(String query)` | Dùng để thực thi câu lệnh DDL. |
| `public T query(String sql, ResultSetExtractor result)` | Dùng để lấy bản ghi bằng `ResultSetExtractor`. |

#### Các truy vấn với JDBC Template

**1. Đếm bản ghi:** truy vấn cơ bản để đếm số sinh viên lưu trong cơ sở dữ liệu bằng `JdbcTemplate`.

```java
int count = jdbcTemplate.queryForObject(
    "SELECT COUNT(*) FROM STUDENT", Integer.class);
```

**2. Thêm một bản ghi:** truy vấn cơ bản để chèn phần tử vào cơ sở dữ liệu.

```java
public int addStudent(int id, String name, String country) {
    return jdbcTemplate.update(
        "INSERT INTO STUDENT (id, name, country) VALUES (?, ?, ?)",
        id, name, country);
}
```

**Lưu ý:** cú pháp chuẩn để truyền tham số là dùng ký tự `?`.

**3. Lấy bản ghi:** truy vấn cơ bản để lấy bản ghi từ cơ sở dữ liệu.

```java
public List<Student> getAllStudents() {
    return jdbcTemplate.query(
        "SELECT * FROM STUDENT",
        new BeanPropertyRowMapper<>(Student.class));
}
```

### Triển khai: Spring JDBC Template

Dưới đây là các bước cấu hình và sử dụng `JdbcTemplate` trong một ứng dụng Spring.

#### Bước 1: Cấu hình DataSource

Bắt đầu bằng việc cấu hình `DataSource` và `JdbcTemplate` trong một lớp cấu hình Spring.

`SpringJdbcConfig.java`:

```java
package com.exploit.org;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
@ComponentScan("com.exploit.org")
public class SpringJdbcConfig {

    @Bean public DataSource mysqlDataSource()
    {

        DriverManagerDataSource dataSource
            = new DriverManagerDataSource();

        dataSource.setDriverClassName(
            "com.mysql.cj.jdbc.Driver");

        dataSource.setUrl(
            "jdbc:mysql://localhost:3306/springjdbc");

        // Read credentials from environment variables
        dataSource.setUsername(
            System.getenv("DB_USERNAME"));
        dataSource.setPassword(
            System.getenv("DB_PASSWORD"));

        return dataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource)
    {
        return new JdbcTemplate(dataSource);
    }
}
```

#### Bước 2: Tạo lớp model

Định nghĩa một lớp model đại diện cho bảng trong cơ sở dữ liệu.

`Student.java`:

```java
package com.exploit.org;

import lombok.Data;
import lombok.NoArgsConstructor;

// Lombok annotations to generate getters, setters, toString, equals, and hashCode
@Data
@NoArgsConstructor
public class Student {

    // Class data members
    private Integer id;
    private String name;
    private Integer age;

    // Parameterized Constructor
    public Student(Integer id, String name, Integer age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }
}
```

#### Bước 3: Tạo DAO interface

Định nghĩa một DAO interface cho các thao tác với cơ sở dữ liệu.

`StudentDAO.java`:

```java
package com.exploit.org;

// Importing required classes
import java.util.List;
import org.springframework.dao.DataAccessException;

// Interface
public interface StudentDAO {

    // Create: Insert a new student record
    void createStudent(Student student) throws DataAccessException;

    // Read: Retrieve a student by ID
    Student getStudentById(Integer id) throws DataAccessException;

    // Read: List all students
    List<Student> listStudents() throws DataAccessException;

    // Update: Update an existing student record
    void updateStudent(Student student) throws DataAccessException;

    // Delete: Delete a student by ID
    void deleteStudent(Integer id) throws DataAccessException;
}
```

#### Bước 4: Cài đặt DAO interface

Cài đặt DAO interface bằng `JdbcTemplate`.

```java
package com.exploit.org;

// Importing required classes
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class StudentDAOImpl implements StudentDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper to map result set to Student object
    private final RowMapper<Student> rowMapper = (rs, rowNum) -> {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setName(rs.getString("name"));
        student.setAge(rs.getInt("age"));
        return student;
    };

    @Override
    public void createStudent(Student student) throws DataAccessException {
        String sql = "INSERT INTO Student (id, name, age) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, student.getId(), student.getName(), student.getAge());
    }

    @Override
    public Student getStudentById(Integer id) throws DataAccessException {
        String sql = "SELECT * FROM Student WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    @Override
    public List<Student> listStudents() throws DataAccessException {
        String sql = "SELECT * FROM Student";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public void updateStudent(Student student) throws DataAccessException {
        String sql = "UPDATE Student SET name = ?, age = ? WHERE id = ?";
        jdbcTemplate.update(sql, student.getName(), student.getAge(), student.getId());
    }

    @Override
    public void deleteStudent(Integer id) throws DataAccessException {
        String sql = "DELETE FROM Student WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
```

#### Bước 5: Thêm dependency Maven

Thêm các dependency cần thiết vào file `pom.xml`.

```xml
<dependencies>
    <!-- Spring JDBC support -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jdbc</artifactId>
    </dependency>

    <!-- MySQL JDBC driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Lombok for model class -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

- `spring-boot-starter-jdbc` cung cấp các lớp của Spring JDBC, bao gồm `JdbcTemplate`.
- `mysql-connector-j` cho phép giao tiếp với cơ sở dữ liệu MySQL.
- `lombok` sinh getter, setter và các phương thức khác mà lớp `Student` dùng.

**Lưu ý:** các dependency này giả định project Maven dùng starter parent hoặc BOM quản lý dependency của Spring Boot. Phiên bản Spring Boot được chọn sẽ quản lý phiên bản của các dependency.

#### Bước 6: Tạo bảng trong cơ sở dữ liệu

Tạo một cơ sở dữ liệu MySQL tên `springjdbc` và một bảng tên `Student` để lưu bản ghi sinh viên.

```sql
CREATE DATABASE IF NOT EXISTS springjdbc;

USE springjdbc;

CREATE TABLE Student (
    id INT PRIMARY KEY,
    name VARCHAR(100),
    age INT
);
```

Bảng có ba trường: `id`, `name` và `age`.

#### Bước 7: Chạy ứng dụng

Tạo một lớp main để thực hiện các thao tác với cơ sở dữ liệu thông qua interface `StudentDAO` và lớp cài đặt của nó ở Bước 4.

`Main.java`:

```java
package com.exploit.org;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {

    public static void main(String[] args)
    {

        try (AnnotationConfigApplicationContext context
             = new AnnotationConfigApplicationContext(
                 SpringJdbcConfig.class)) {

            // Get the DAO bean
            StudentDAO dao
                = context.getBean(StudentDAO.class);

            // Insert a student
            Student student = new Student(101, "Amit", 21);
            dao.createStudent(student);
            System.out.println("Inserted: "
                               + dao.getStudentById(101));

            // Update student details
            student.setAge(22);
            dao.updateStudent(student);
            System.out.println("Updated: "
                               + dao.getStudentById(101));

            // Retrieve all students
            System.out.println("Students: "
                               + dao.listStudents());

            // Delete student
            dao.deleteStudent(101);
            System.out.println(
                "Deleted student with ID 101");
        }
    }
}
```

**Kết quả:**

```
Inserted: Student(id=101, name=Amit, age=21)
Updated: Student(id=101, name=Amit, age=22)
Students: [Student(id=101, name=Amit, age=22)]
Deleted student with ID 101
```

**Giải thích:** ứng dụng lấy bean `StudentDAO` từ Spring context. Nó dùng `JdbcTemplate` để thêm, lấy, cập nhật và xóa bản ghi sinh viên mà không phải tự quản lý kết nối và statement của JDBC.

#### Cách cài đặt khác: dùng một lớp `StudentMapper` riêng

Ở Bước 4, lớp `StudentDAOImpl` dùng một `RowMapper` viết inline để chuyển bản ghi trong cơ sở dữ liệu thành đối tượng `Student`. Thay vào đó, ta có thể tạo một lớp `StudentMapper` riêng để đảm nhận việc chuyển đổi này. Cách này tách logic ánh xạ khỏi phần cài đặt DAO.

**1. Tạo lớp `StudentMapper`**

Lớp `StudentMapper` cài đặt `RowMapper<Student>` và định nghĩa cách mỗi dòng trong cơ sở dữ liệu được chuyển thành một đối tượng `Student`.

`StudentMapper.java`:

```java
package com.exploit.org;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class StudentMapper implements RowMapper<Student> {

    @Override
    public Student mapRow(ResultSet rs, int rowNum)
        throws SQLException
    {

        Student student = new Student();

        student.setId(rs.getInt("id"));
        student.setName(rs.getString("name"));
        student.setAge(rs.getInt("age"));

        return student;
    }
}
```

**2. Cài đặt `StudentDAO` bằng `StudentMapper`**

Cách cài đặt sau dùng lớp `StudentMapper` riêng thay vì định nghĩa `RowMapper` inline.

`StudentJDBCTemplate.java`:

```java
package com.exploit.org;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

public class StudentJDBCTemplate implements StudentDAO {

    private final JdbcTemplate jdbcTemplate;

    // Separate mapper for converting database rows
    private final StudentMapper studentMapper
        = new StudentMapper();

    public StudentJDBCTemplate(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override public void createStudent(Student student)
    {
        String sql
            = "INSERT INTO Student (id, name, age) VALUES (?, ?, ?)";

        jdbcTemplate.update(sql, student.getId(),
                            student.getName(),
                            student.getAge());
    }

    @Override public Student getStudentById(Integer id)
    {
        String sql = "SELECT * FROM Student WHERE id = ?";

        return jdbcTemplate.queryForObject(
            sql, studentMapper, id);
    }

    @Override public List<Student> listStudents()
    {
        String sql = "SELECT * FROM Student";

        return jdbcTemplate.query(sql, studentMapper);
    }

    @Override public void updateStudent(Student student)
    {
        String sql
            = "UPDATE Student SET name = ?, age = ? WHERE id = ?";

        jdbcTemplate.update(sql, student.getName(),
                            student.getAge(),
                            student.getId());
    }

    @Override public void deleteStudent(Integer id)
    {
        String sql = "DELETE FROM Student WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
```

**Giải thích:**

- `StudentMapper` chuyển các dòng trong `ResultSet` thành đối tượng `Student`.
- `StudentJDBCTemplate` dùng mapper này khi lấy bản ghi.
- Các thao tác với cơ sở dữ liệu vẫn giống hệt Bước 4.

Để dùng cách này với ứng dụng có component scan, hãy bỏ `@Repository` khỏi `StudentDAOImpl` và thêm `@Repository` vào `StudentJDBCTemplate`. Nhờ vậy Spring sẽ tìm thấy cách cài đặt thay thế mà không phải tạo hai bean `StudentDAO` cạnh tranh nhau.

**Lưu ý:** cả hai cách cài đặt đều thực hiện cùng các thao tác CRUD. Bước 4 dùng `RowMapper` inline, còn cách thay thế dùng lớp `StudentMapper` riêng. Chỉ cần đăng ký một cách cài đặt DAO làm Spring repository.
