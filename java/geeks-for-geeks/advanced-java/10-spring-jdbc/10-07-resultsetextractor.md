# Spring – ResultSetExtractor

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-resultsetextractor/

`ResultSetExtractor` là một interface dùng để trích xuất dữ liệu từ đối tượng `ResultSet` trả về sau khi thực thi một câu truy vấn SQL. Nó đặc biệt hữu ích khi cần ánh xạ toàn bộ `ResultSet` (nhiều dòng hoặc dữ liệu lồng nhau) thành một đối tượng hay một collection duy nhất.

- Dùng khi `RowMapper` không đáp ứng được (ví dụ ánh xạ tùy biến hoặc dữ liệu phân cấp).
- Cho phép tự kiểm soát việc duyệt và biến đổi `ResultSet`.
- Phương thức `JdbcTemplate.query()` nhận một instance của `ResultSetExtractor`.

**Cú pháp của phương thức:**

```java
public T extractData(ResultSet resultSet) throws SQLException, DataAccessException;
```

**Cú pháp của phương thức `query()`:**

```java
public <T> T query(String sql, ResultSetExtractor<T> resultSetExtractor);
```

*Ghi chú của người dịch: so với [RowMapper](10-04-rowmapper.md), khác biệt chính là `RowMapper.mapRow()` được Spring gọi một lần cho mỗi dòng (Spring tự gọi `rs.next()`), còn `ResultSetExtractor.extractData()` chỉ được gọi một lần cho cả `ResultSet` và bạn phải tự gọi `rs.next()` để duyệt.*

Môi trường dùng trong bài:

- Java: 21 trở lên
- Spring Boot: phiên bản 3.2.0 trở lên
- Cơ sở dữ liệu: MySQL
- Công cụ build: Maven

### Triển khai từng bước

#### Bước 1: Định nghĩa schema cơ sở dữ liệu

Thực thi các câu lệnh SQL sau để tạo bảng `Student` và thêm dữ liệu.

```sql
CREATE TABLE Student (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(45) NOT NULL,
    department VARCHAR(45) NOT NULL
);

INSERT INTO Student (name, department)
VALUES ('geek', 'computer science');
```

#### Bước 2: Thêm dependency

Thêm các dependency sau vào file `pom.xml`.

`pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>resultset-extractor-demo</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>21</java.version>
        <spring-boot.version>3.2.0</spring-boot.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starter JDBC -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-jdbc</artifactId>
            <version>${spring-boot.version}</version>
        </dependency>

        <!-- MySQL Connector -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.0.33</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Spring Boot Starter Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <version>${spring-boot.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
            </plugin>
        </plugins>
    </build>
</project>
```

*Ghi chú của người dịch: file `pom.xml` này không kế thừa `spring-boot-starter-parent`, nên thuộc tính `<java.version>21</java.version>` không có tác dụng (chỉ starter parent mới đọc nó để cấu hình compiler). Maven sẽ biên dịch với mức Java mặc định của `maven-compiler-plugin`, và từ khóa `record` ở Bước 3 có thể gây lỗi biên dịch. Cách đơn giản nhất là thêm `<parent>` trỏ tới `org.springframework.boot:spring-boot-starter-parent:3.2.0` (khi đó có thể bỏ các thẻ `<version>`), hoặc đặt `<maven.compiler.release>21</maven.compiler.release>`.*

#### Bước 3: Tạo lớp model

Định nghĩa lớp model đại diện cho thực thể sinh viên.

`Student.java`:

```java
public record Student(int id, String name, String department) {}
```

#### Bước 4: Tạo DAO interface

Tạo interface `StudentDao` cho các thao tác truy cập cơ sở dữ liệu.

```java
import java.util.List;

public interface StudentDao {
    List<Student> getAllStudents();
}
```

#### Bước 5: Cài đặt DAO bằng ResultSetExtractor

Tạo lớp cài đặt dùng `ResultSetExtractor` để ánh xạ kết quả truy vấn.

`StudentDaoImpl.java`:

```java
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class StudentDaoImpl implements StudentDao {

    private final JdbcTemplate jdbcTemplate;

    public StudentDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Student> getAllStudents() {
        String sql = "SELECT id, name, department FROM Student";
        return jdbcTemplate.query(sql, new StudentResultSetExtractor());
    }

    private static class StudentResultSetExtractor implements ResultSetExtractor<List<Student>> {
        @Override
        public List<Student> extractData(ResultSet rs) throws SQLException {
            List<Student> students = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String department = rs.getString("department");
                students.add(new Student(id, name, department));
            }
            return students;
        }
    }
}
```

#### Bước 6: Cấu hình kết nối cơ sở dữ liệu

Thêm cấu hình vào `application.yml`.

`application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/school_db
    username: root
    password: pass
    driver-class-name: com.mysql.cj.jdbc.Driver
```

#### Bước 7: Tạo lớp main của ứng dụng

Tạo một lớp main để khởi động ứng dụng Spring Boot.

`ResultSetExtractorApplication.java`:

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ResultSetExtractorApplication {
    public static void main(String[] args) {
        SpringApplication.run(ResultSetExtractorApplication.class, args);
    }
}
```

#### Bước 8: Viết lớp test

Viết một integration test đơn giản để kiểm tra việc lấy dữ liệu.

`StudentDaoTest.java`:

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
public class StudentDaoTest {

    @Autowired
    private StudentDao studentDao;

    @Test
    public void testGetAllStudents() {
        List<Student> students = studentDao.getAllStudents();
        assertFalse(students.isEmpty());
        students.forEach(System.out::println);
    }
}
```

#### Bước 9: Chạy ứng dụng

Chạy project bằng lệnh:

```
mvn spring-boot:run
```

#### Kết quả

Khi chạy, console sẽ in ra các bản ghi sinh viên lấy từ cơ sở dữ liệu.

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20251007153539446775/Output.jpg)

*Ghi chú của người dịch: `mvn spring-boot:run` chỉ khởi động ứng dụng; lớp main không gọi `StudentDao`, nên lệnh này không in gì về sinh viên. Dòng in bản ghi nằm trong `StudentDaoTest`, nên cần chạy `mvn test` để thấy kết quả. Vì `Student` là `record`, mỗi dòng in ra có dạng `Student[id=1, name=geek, department=computer science]`.*
