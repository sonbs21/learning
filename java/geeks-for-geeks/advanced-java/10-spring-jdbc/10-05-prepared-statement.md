# Spring – Prepared Statement với JdbcTemplate

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-prepared-statement-jdbc-template/

Lớp `JdbcTemplate` hỗ trợ thực thi hiệu quả các câu truy vấn SQL, câu lệnh cập nhật và ánh xạ kết quả. Khi phải xử lý dữ liệu đầu vào động do người dùng nhập, ta dùng Prepared Statement để ngăn SQL injection và cải thiện hiệu năng.

- `PreparedStatement` đảm bảo thực thi an toàn các câu truy vấn SQL động.
- `RowMapper` được dùng để ánh xạ các dòng trong cơ sở dữ liệu thành đối tượng Java.
- Ngăn SQL injection bằng cách tách riêng logic SQL và các tham số đầu vào.

#### Cú pháp

Truy vấn với Prepared Statement:

```java
String sql = "SELECT * FROM frameworks WHERE name = ?";
List<Framework> list = jdbcTemplate.query(
    sql,
    ps -> ps.setString(1, name),
    new FrameworkMapper()
);
```

#### Interface `PreparedStatementSetter`

Interface `PreparedStatementSetter` trong Spring được dùng cùng `JdbcTemplate` để gán giá trị động vào một `PreparedStatement` trước khi thực thi câu truy vấn SQL. Nó giúp gắn (bind) tham số đầu vào một cách an toàn để ngăn SQL injection và thường được dùng cho các thao tác insert, update và batch.

```java
@FunctionalInterface
public interface PreparedStatementSetter {
    void setValues(PreparedStatement ps) throws SQLException;
}
```

**Giải thích:** interface `PreparedStatementSetter` có một phương thức duy nhất là `setValues()`. Phương thức này nhận một đối tượng `PreparedStatement` và gán giá trị cho nó một cách động. Nó ném `SQLException` nếu có vấn đề khi gán giá trị.

### Các bước tạo ứng dụng Spring JDBC

Để hiểu khái niệm trên, ta sẽ tạo một ứng dụng Spring JDBC cơ bản để truy cập dữ liệu từ cơ sở dữ liệu. Ta sẽ dùng cơ sở dữ liệu PostgreSQL và Eclipse IDE để tạo project này.

#### Bước 1: Tạo bảng trong cơ sở dữ liệu

- Tạo cơ sở dữ liệu PostgreSQL/MySQL (ví dụ `frameworkdb`)
- Tạo bảng:

```sql
CREATE TABLE frameworks (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);
```

![frameworks - table](https://media.geeksforgeeks.org/wp-content/uploads/20220228163729/table.jpg)

*Bảng frameworks*

Chèn một ít dữ liệu vào bảng như dưới đây:

```sql
INSERT INTO frameworks (id, name, description) VALUES (1, 'spring', 'An open source application framework to build Java enterprise applications.');

INSERT INTO frameworks (id, name, description) VALUES (2, 'struts', 'An open source web application framework extending Java servlet API to build J2EE MVC applications.');
```

![data](https://media.geeksforgeeks.org/wp-content/uploads/20260502112110643314/data.jpg)

*Ghi chú của người dịch: cột `id` kiểu `SERIAL` tự lấy giá trị từ một sequence. Khi chèn `id` thủ công như trên, sequence không được tăng theo, nên lần chèn đầu tiên không ghi `id` sau này sẽ lấy `id = 1` và bị lỗi trùng khóa chính. Nên bỏ cột `id` khỏi câu `INSERT`.*

#### Bước 2: Tạo project Maven

- Tạo project Spring Maven trong IDE
- Thêm các dependency: `spring-context`, `spring-jdbc`, driver cơ sở dữ liệu (MySQL/PostgreSQL)

Cấu trúc project cuối cùng sẽ như sau:

![ProjectStructure](https://media.geeksforgeeks.org/wp-content/uploads/20250414112544102767/ProjectStructure.jpg)

Thêm dependency:

```xml
<dependencies>
    <!-- Spring Core -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <version>5.3.18</version>
    </dependency>
    
    <!-- Spring JDBC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.18</version>
    </dependency>
    
    <!-- PostgreSQL Driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>42.3.1</version>
    </dependency>
</dependencies>
```

#### Bước 3: Tạo lớp bean

- Tạo `Framework.java`
- Thêm các trường: `id`, `name`, `description`
- Sinh getter và setter

Lớp bean (`Framework.java`):

```java
package com.geeks.beans;

public class Framework {
    
    private int id;
    private String name;
    private String description;
    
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
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    
}
```

**Giải thích:** lớp `Framework` ở đây đại diện cho bảng `frameworks`, có ba thuộc tính `id`, `name` và `description`. Lớp cung cấp các phương thức để lấy và gán giá trị cho các thuộc tính này.

#### Bước 4: Tạo lớp DAO (dùng PreparedStatement)

- Tạo `FrameworkDao.java`
- Tiêm `JdbcTemplate`
- Viết phương thức dùng `PreparedStatement`:

Lớp DAO (`FrameworkDao.java`):

```java
package com.geeks.beans;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.stereotype.Repository;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@Repository
public class FrameworkDao {
    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

 public Framework getFrameworkByName(String name) {
    String sql = "SELECT * FROM frameworks WHERE name = ?";
    
    List<Framework> list = jdbcTemplate.query(
        sql,
        ps -> ps.setString(1, name),
        new FrameworkMapper()
    );

    return list.isEmpty() ? null : list.get(0);
}
    
    // Additional CRUD methods can be added here
}
```

**Giải thích:** trong lớp `FrameworkDao`, phương thức `getFrameworkByName()` chạy câu truy vấn SQL để tìm theo tên ta truyền vào, và interface `PreparedStatementSetter` (ở dạng lambda `ps -> ps.setString(1, name)`) được dùng để đưa tên vào câu truy vấn.

#### Bước 5: Tạo lớp RowMapper

- Tạo `FrameworkMapper.java`
- Cài đặt `RowMapper<Framework>`
- Ánh xạ `ResultSet` thành đối tượng `Framework`: `id`, `name`, `description`

Lớp mapper (`FrameworkMapper.java`):

```java
package com.geeks.beans;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class FrameworkMapper implements RowMapper<Framework> {

    @Override
    public Framework mapRow(ResultSet rs, int rowNum) throws SQLException {
        Framework framework = new Framework();
        
         // Mapping the 'id' column to the 'id' property
        framework.setId(rs.getInt("id")); 
        
        // Mapping the 'name' column to the 'name' property
        framework.setName(rs.getString("name")); 
        
         // Mapping the 'description' column
        framework.setDescription(rs.getString("description")); 
        return framework;
    }
}
```

**Giải thích:** lớp `FrameworkMapper` cài đặt `RowMapper<Framework>`. Nó chịu trách nhiệm ánh xạ mỗi dòng của result set thành một đối tượng `Framework`. Phương thức `mapRow()` được dùng để lấy dữ liệu từ result set rồi gán vào bean `Framework`.

#### Bước 6: Cấu hình Spring XML (`applicationContext.xml`)

- Cấu hình `DataSource`
- Cấu hình `JdbcTemplate`
- Cấu hình bean DAO

File `applicationContext.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.springframework.org/schema/beans/
    http://www.springframework.org/schema/beans//spring-beans.xsd">

    <!-- DataSource configuration -->
  <bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
    <property name="driverClassName" value="org.postgresql.Driver"/>
    <property name="url" value="jdbc:postgresql://localhost:5432/frameworkdb"/>
    <property name="username" value="postgres"/>
    <property name="password" value="password"/>
</bean>

<bean id="jdbcTemplate" class="org.springframework.jdbc.core.JdbcTemplate">
    <property name="dataSource" ref="dataSource"/>
</bean>

<bean id="frameworkDao" class="com.geeks.beans.FrameworkDao">
    <property name="jdbcTemplate" ref="jdbcTemplate"/>
</bean>
```

**Giải thích:** file `applicationContext.xml` thiết lập kết nối với cơ sở dữ liệu PostgreSQL và cấu hình `jdbcTemplate` để làm việc với cơ sở dữ liệu.

*Ghi chú của người dịch: file XML này thiếu thẻ đóng `</beans>` ở cuối, và các namespace bị sai (dấu `/` thừa ở cuối, `https` thay cho `http`, `beans//spring-beans.xsd`). Cần sửa thành `xmlns="http://www.springframework.org/schema/beans"`, `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"`, `xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd"` thì Spring mới nạp được.*

#### Bước 7: Tạo lớp test

- Nạp Spring context
- Lấy bean DAO
- Gọi phương thức

File `FrameworkTest.java`:

```java
package com.geeks.test;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import com.geeks.beans.Framework;
import com.geeks.beans.FrameworkDao;

public class FrameworkTest {

    public static void main(String[] args) {

        // Load Spring Application Context
        ApplicationContext context =
            new ClassPathXmlApplicationContext("applicationContext.xml");

        // Get DAO bean from Spring container
        FrameworkDao dao = context.getBean("frameworkDao", FrameworkDao.class);

        // Call DAO method to fetch data
        Framework fw = dao.getFrameworkByName("Spring");

        // Display output
        if (fw != null) {
            System.out.println("Framework Details:");
            System.out.println("ID: " + fw.getId());
            System.out.println("Name: " + fw.getName());
            System.out.println("Description: " + fw.getDescription());
        } else {
            System.out.println("Framework not found");
        }
    }
}
```

**Giải thích:** trong lớp `FrameworkTest`, `ClassPathXmlApplicationContext` được dùng để nạp application context, lấy bean `FrameworkDao`, rồi gọi `getFrameworkByName()` với tham số `"Spring"`. Sau đó `System.out.println()` hiển thị thông tin framework nếu tìm thấy.

*Ghi chú của người dịch: dữ liệu ở Bước 1 lưu tên là `'spring'` (chữ thường), còn chương trình tìm `"Spring"`. Trong PostgreSQL phép so sánh `=` phân biệt hoa thường, nên kết quả sẽ là "Framework not found". Hãy truyền `"spring"`, hoặc dùng `WHERE LOWER(name) = LOWER(?)`.*

#### Bước 8: Chạy ứng dụng

Để chạy file test, nhấn chuột phải và chọn **Run As -> Java Application**. Ta sẽ nhận được kết quả dưới đây trong console.

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20250414120834195362/Output.jpg)
