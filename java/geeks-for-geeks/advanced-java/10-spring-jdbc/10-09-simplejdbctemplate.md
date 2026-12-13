# Spring – SimpleJdbcTemplate kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-simplejdbctemplate-with-example/

`SimpleJdbcTemplate` mở rộng các tính năng của `JdbcTemplate` và bổ sung hỗ trợ cho các tính năng của Java 5 như var-args và autoboxing. Nó cung cấp phương thức `update()` nhận câu truy vấn SQL với các tham số linh hoạt. Để dùng các phương thức cũ của `JdbcTemplate`, ta có thể gọi chúng thông qua `getJdbcOperations()`.

- Đơn giản hóa thao tác với cơ sở dữ liệu bằng các câu truy vấn có tham số.
- Hỗ trợ các tính năng của Java 5 như var-args và autoboxing.
- Tương thích ngược với các phương thức của `JdbcTemplate` thông qua `getJdbcOperations()`.

*Ghi chú của người dịch: `SimpleJdbcTemplate` đã bị deprecated từ Spring 3.1 và không còn trong các phiên bản Spring hiện đại. Lý do là bản thân `JdbcTemplate` đã hỗ trợ var-args và generics, nên lớp này không còn cần thiết. Đúng như vậy, toàn bộ code trong bài này thực chất dùng `JdbcTemplate`, không dùng `SimpleJdbcTemplate`. Với code mới, hãy dùng `JdbcTemplate` hoặc [NamedParameterJdbcTemplate](10-06-namedparameterjdbctemplate.md).*

#### Cú pháp của phương thức `update()`

```java
int update(String sqlQuery, Object parameters)
```

**Lưu ý:** ta cần truyền các tham số vào phương thức `update()` theo đúng thứ tự đã khai báo trong câu truy vấn có tham số.

### Triển khai từng bước

Trong ví dụ này, ta sẽ cập nhật thông tin của một sinh viên bằng phương thức `update()` của lớp `SimpleJDBCTemplate`. Trong bài này, ta dùng schema sau cho bảng `Student`:

```
Student(id INT, name VARCHAR(45), department VARCHAR(45))
```

#### Bước 1: Tạo bảng `Student`

Ở bước này, ta tạo bảng `Student` để lưu thông tin sinh viên. Trong bài này, ta giả định bạn đã tạo bảng sau trong cơ sở dữ liệu.

```sql
CREATE TABLE STUDENT(
    id INT PRIMARY KEY,
    name VARCHAR(45),
    department VARCHAR(45)
);
```

Sau khi tạo bảng, ta chèn dữ liệu sau vào bảng.

```sql
INSERT INTO STUDENT VALUES(1, "geek", "computer science");
```

#### Bước 2: Thêm dependency

Để dùng Spring JDBC, ta cần thêm các dependency sau vào file `pom.xml`.

```xml
<dependencies>
    <!-- Spring JDBC Dependency -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.23</version> <!-- Use the latest stable version -->
    </dependency>

    <!-- Database Driver (Example: MySQL) -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version> <!-- Use the version compatible with your database -->
    </dependency>
</dependencies>
```

**Lưu ý:** thay driver cơ sở dữ liệu bằng driver phù hợp với cơ sở dữ liệu của bạn (ví dụ H2, PostgreSQL).

*Ghi chú của người dịch: Bước 5–6 dùng `ClassPathXmlApplicationContext`, lớp này nằm trong `spring-context`, nhưng danh sách trên không có `spring-context`. Cần thêm dependency `org.springframework:spring-context` cùng phiên bản 5.3.23.*

#### Bước 3: Tạo lớp model

Tạo lớp `Student` đại diện cho thực thể sinh viên. Lớp này có ba trường: `id`, `name` và `department`. Bổ sung constructor, getter, setter và phương thức `toString()`.

```java
public class Student {
    // member variables
    private int id;
    private String name;
    private String department;
    
    // no args constructor
    public Student(){}
    
    // parameterized constructor
    public Student(int id, String name, String department) {
        super();
        this.id = id;
        this.name = name;
        this.department = department;
    }

    // getters and setters method
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDepartment() {
        return department;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    
    // toString() method
    @Override
    public String toString() {
        return "Student [id=" + id + ", name=" + name + ", department=" + department + "]";
    }    
}
```

#### Bước 4: Tạo lớp DAO

Ở bước này, ta tạo lớp `StudentDao.java`. Trong lớp này, ta khai báo `SimpleJdbcTemplate` và phương thức `update()`, đồng thời viết phần thân để cập nhật dữ liệu.

```java
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataAccessException;
import javax.sql.DataSource;

public class StudentDao {

    // Defining JdbcTemplate as a member variable
    private JdbcTemplate jdbcTemplate;

    // Constructor - used to inject DataSource using constructor injection
    public StudentDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    // Method to update student details
    public int update(Student student) {
        String sqlQuery = "UPDATE student SET name = ? WHERE id = ?";
        
        try {
            // Execute the update query
            return jdbcTemplate.update(sqlQuery, student.getName(), student.getId());
        } catch (DataAccessException e) {
            
            // Handle database-related exceptions
            System.err.println("Error updating student: " + e.getMessage());
            return 0; // Return 0 to indicate failure
        }
    }
}
```

**Lưu ý:** phương thức `update()` của `JdbcTemplate` nhận câu truy vấn SQL và các tham số làm đối số. Các tham số phải được truyền theo đúng thứ tự xuất hiện trong câu truy vấn.

#### Bước 5: Cấu hình Spring bean

Ở bước này, ta tạo file cấu hình Spring tên `application-context.xml`. File này định nghĩa các bean cần cho việc kết nối cơ sở dữ liệu và dependency injection.

```xml
<beans xmlns="http://www.springframework.org/schema/beans/"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="http://www.springframework.org/schema/beans/
       http://www.springframework.org/schema/beans//spring-beans.xsd">

    <!-- Database DataSource Configuration -->
    <bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
        <property name="driverClassName" value="com.mysql.cj.jdbc.Driver" />
        <property name="url" value="jdbc:mysql://localhost:3306/your_database" />
        <property name="username" value="root" />
        <property name="password" value="password" />
    </bean>

    <!-- StudentDao Bean Configuration -->
    <bean id="studentDao" class="com.geeksforgeeks.dao.StudentDao">
        <constructor-arg ref="dataSource" />
    </bean>
</beans>
```

**Lưu ý:** thay `url`, `username` và `password` bằng thông tin đăng nhập cơ sở dữ liệu thực tế của bạn.

*Ghi chú của người dịch: như các bài trước, namespace ở đây bị sai và Spring sẽ không đọc được file. Cần dùng `xmlns="http://www.springframework.org/schema/beans"`, `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"`, `xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd"`. Ngoài ra bean trỏ tới `com.geeksforgeeks.dao.StudentDao`, trong khi lớp `StudentDao` ở Bước 4 không khai báo `package`; cần thêm `package com.geeksforgeeks.dao;` (và import tương ứng ở lớp test).*

#### Bước 6: Tạo lớp tiện ích để kiểm thử

Bây giờ, ta tạo một lớp tiện ích để kiểm thử ứng dụng. Tạo một lớp mới đặt tên là `TestSimpleJDBCTemplate.java` và thêm code sau vào đó.

```java
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class TestJdbcTemplate {
    public static void main(String[] args) {
        
        // Load the Spring configuration file
        ApplicationContext context = new ClassPathXmlApplicationContext("application-context.xml");

        // Get the StudentDao bean
        StudentDao studentDao = context.getBean("studentDao", StudentDao.class);

        // Update student details
        int rowsUpdated = studentDao.updateStudent(1, "updatedName", "updatedDepartment");

        // Verify the result
        if (rowsUpdated > 0) {
            System.out.println("Student details updated successfully!");
        } else {
            System.out.println("Failed to update student details.");
        }
    }
}
```

*Ghi chú của người dịch: đoạn code này không biên dịch được. `StudentDao` chỉ có phương thức `update(Student student)`, không có `updateStudent(int, String, String)`. Hơn nữa câu SQL trong `update()` chỉ sửa cột `name`, không sửa `department`. Tên lớp trong code (`TestJdbcTemplate`) cũng khác tên file mà bài yêu cầu (`TestSimpleJDBCTemplate.java`); lớp `public` phải trùng tên file. Một cách sửa tối thiểu là đặt tên file `TestJdbcTemplate.java` và đổi lời gọi thành:*

```java
int rowsUpdated = studentDao.update(new Student(1, "updatedName", "updatedDepartment"));
```

**Kết quả:**

Bây giờ ta chạy ứng dụng. Nếu phương thức `update()` trả về 1 nghĩa là câu truy vấn đã thực thi thành công, ngược lại là không.

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20250319172121228430/Output.jpg)

Ta cũng sẽ kiểm tra chéo bằng cách thực thi câu truy vấn trực tiếp trên cơ sở dữ liệu. Ta đã tạo bảng `student` và chèn dữ liệu lần lượt là `1, "geek", "computer science"`.

```sql
SELECT * FROM STUDENT WHERE id = 1;
```

![database](https://media.geeksforgeeks.org/wp-content/uploads/20250319172215511111/database.jpg)
