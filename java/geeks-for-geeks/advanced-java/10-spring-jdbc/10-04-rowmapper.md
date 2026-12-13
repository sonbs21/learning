# Spring – Interface RowMapper kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/java/spring-rowmapper-interface-with-example/

Interface `RowMapper` trong [Spring JDBC](10-03-jdbc-template.md) dùng để ánh xạ từng dòng của một [ResultSet](https://www.geeksforgeeks.org/springboot/spring-difference-between-rowmapper-and-resultsetextractor/) thành một đối tượng Java. Nó làm việc cùng phương thức `JdbcTemplate.query()`, giúp chuyển bản ghi trong cơ sở dữ liệu thành đối tượng model một cách dễ dàng mà giảm được code JDBC lặp lại.

- `RowMapper` là một callback interface do Spring JDBC cung cấp.
- Ánh xạ từng dòng của `ResultSet` thành một đối tượng Java.
- Được dùng cùng phương thức `JdbcTemplate.query()`.

#### Cú pháp

```java
public interface RowMapper<T> {
    T mapRow(ResultSet rs, int rowNum) throws SQLException;
}
```

- `ResultSet rs`: chứa dữ liệu của dòng hiện tại.
- `int rowNum`: số thứ tự của dòng hiện tại.

#### Phương thức `query()` của JdbcTemplate

Phương thức `query()` thực thi một câu truy vấn SELECT và bên trong sẽ gọi phương thức `mapRow()` cho mỗi bản ghi mà cơ sở dữ liệu trả về.

**Cú pháp:**

```java
public <T> List<T> query(String sql, RowMapper<T> rowMapper)
```

#### Phương thức `mapRow()`

`mapRow()` là phương thức duy nhất của interface `RowMapper`. Bạn phải cài đặt phương thức này để định nghĩa cách một dòng trong cơ sở dữ liệu được chuyển thành một đối tượng Java.

**Cú pháp:**

```java
public T mapRow(ResultSet rs, int rowNum) throws SQLException
```

### Nó hoạt động thế nào?

- `JdbcTemplate.query()` thực thi câu truy vấn SQL.
- Cơ sở dữ liệu trả về một `ResultSet`.
- Spring gọi phương thức `mapRow()` cho mỗi dòng.
- `mapRow()` chuyển mỗi dòng thành một đối tượng Java.
- Tất cả các đối tượng được gom vào một `List` và trả về.

### Triển khai RowMapper trong ứng dụng Spring từng bước

Làm theo các bước sau để cài đặt interface `RowMapper`.

#### Bước 1: Tạo bảng

Tạo bảng `Student` trong MySQL và chèn dữ liệu mẫu.

```sql
CREATE TABLE STUDENT(
id INT,
name VARCHAR(45),
department VARCHAR(45));
```

Sau khi tạo bảng, ta chèn dữ liệu sau vào bảng.

```sql
INSERT INTO STUDENT VALUES(1, "geek", "computer science");
```

*Ghi chú của người dịch: chuỗi trong SQL chuẩn dùng dấu nháy đơn (`'geek'`). Dấu nháy kép chỉ chạy được trên MySQL ở chế độ mặc định; nếu bật `ANSI_QUOTES` hoặc dùng cơ sở dữ liệu khác, `"geek"` sẽ bị hiểu là tên cột.*

#### Bước 2: Tạo project Maven

Tạo một project Maven mới và sắp xếp các file mã nguồn theo cấu trúc project Spring JDBC. Dùng IDE bạn thích để tạo một project Spring Boot mới với các thiết lập sau:

- Name: spring-row-mapper
- Language: Java
- Type: Maven
- Packaging: Jar

Nhấn nút **Next**.

#### Bước 3: Thêm dependency

Thêm các dependency sau vào `pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.geeksforgeeks</groupId>
  <artifactId>RowMapper</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  
  <dependencies>
    
   <!-- https://mvnrepository.com/artifact/org.springframework/spring-jdbc -->
   <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-jdbc</artifactId>
            <version>5.3.16</version>
    </dependency>
        
    <!-- https://mvnrepository.com/artifact/org.springframework/spring-context -->
    <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>5.0.8.RELEASE</version>
    </dependency>
    
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>5.1.44</version>
    </dependency>
        
  </dependencies>
  
</project>
```

*Ghi chú của người dịch: `spring-jdbc` (5.3.16) và `spring-context` (5.0.8.RELEASE) đang khác phiên bản; các module Spring nên dùng cùng một phiên bản để tránh lỗi không tương thích lúc chạy. Ngoài ra project này là Spring thuần (cấu hình XML), không phải Spring Boot như Bước 2 nói.*

#### Bước 4: Tạo lớp model

Tạo một lớp model đại diện cho một dòng của bảng `Student`. Mỗi bản ghi trong cơ sở dữ liệu sẽ được ánh xạ thành một đối tượng của lớp này.

```java
package com.geeksforgeeks.model;

public class Student {
    // member variables
    private int id;
    private String name;
    private String department;
    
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

#### Bước 5: Tạo DAO interface

Tạo một DAO interface khai báo các phương thức cần thiết để làm việc với cơ sở dữ liệu.

```java
import java.util.List;

import com.geeksforgeeks.model.Student;

public interface StudentDao {
    // this method will return all
    // the details of the students
    public List<Student> getAllStudentDetails();

}
```

#### Bước 6: Tạo lớp cài đặt DAO

Cài đặt DAO interface và dùng `JdbcTemplate.query()` cùng interface `RowMapper` để lấy và ánh xạ các bản ghi trong cơ sở dữ liệu.

```java
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import com.geeksforgeeks.model.Student;

public class StudentDaoImpl implements StudentDao{
    
    // Defining JdbcTemplate as member variable in order
    // to use the query() method of the JdbcTemplate's class
    private JdbcTemplate jdbcTemplate;
    
    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // This method will return the list 
    // of all the details of student
    public List<Student> getAllStudentDetails() {
        
        // Implementation of RowMapper interface
        return jdbcTemplate.query("SELECT * FROM student", new RowMapper<Student>() {

            public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
                Student student = new Student();
                student.setId(rs.getInt(1));
                student.setName(rs.getString(2));
                student.setDepartment(rs.getString(3));
                return student;
            }
        });
    }
}
```

*Ghi chú của người dịch: `StudentDao` và `StudentDaoImpl` không có dòng khai báo `package`, trong khi file XML ở Bước 7 và lớp main ở Bước 8 lại tham chiếu `com.geeksforgeeks.dao.StudentDaoImpl`. Cần thêm `package com.geeksforgeeks.dao;` vào đầu hai file này.*

#### Bước 7: Cấu hình Spring bean

Cấu hình các bean `DataSource`, `JdbcTemplate` và DAO. Spring tiêm `JdbcTemplate` vào DAO bằng setter injection.

```xml
<?xml version="1.0" encoding="UTF-8"?>  
<beans  
    xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"  
    xmlns:p="http://www.springframework.org/schema/p"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/  
     http://www.springframework.org/schema/beans//spring-beans-3.0.xsd">  
  
    <bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">  
        <property name="driverClassName" value="com.mysql.jdbc.Driver" />  
        <property name="url" value="jdbc:mysql://localhost:3306/student_db?autoReconnect=true&useSSL=false" />  
        <property name="username" value="root" />  
        <property name="password" value="root" />  
    </bean>  
      
    <bean id="jdbcTemplate" class="org.springframework.jdbc.core.JdbcTemplate">  
        <property name="dataSource" ref="dataSource"></property>  
    </bean>  
  
    <bean id="studentDao" class="com.geeksforgeeks.dao.StudentDaoImpl">  
        <property name="jdbcTemplate" ref="jdbcTemplate"></property>  
    </bean>  
  
</beans>
```

*Ghi chú của người dịch: file XML này có hai lỗi khiến Spring không nạp được:*

- *Namespace sai: phải là `xmlns="http://www.springframework.org/schema/beans"` (không có `/` ở cuối), `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"` (là `http`), và `xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd"`.*
- *Trong giá trị thuộc tính XML, ký tự `&` phải viết thành `&amp;`: `...?autoReconnect=true&amp;useSSL=false`. Viết `&` trần sẽ làm trình phân tích XML báo lỗi.*

*Bài không nói tên file; lớp main ở Bước 8 nạp `application-context.xml`, nên file này cần đặt tên như vậy và nằm trên classpath (ví dụ `src/main/resources`).*

#### Bước 8: Tạo lớp tiện ích (utility)

Tạo lớp main để nạp cấu hình Spring, lấy bean DAO và hiển thị tất cả bản ghi sinh viên.

```java
import java.util.List;

import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import com.geeksforgeeks.dao.StudentDaoImpl;
import com.geeksforgeeks.model.Student;

public class TestRowMapper {

    public static void main(String[] args) {
        
        // Reading the application-context file using
        // class path of spring context xml file
        AbstractApplicationContext context = new ClassPathXmlApplicationContext("application-context.xml");
        
        // Spring check the blueprint for studentDao bean 
        // from application-context.xml file and return it
        StudentDaoImpl studentDaoImpl = (StudentDaoImpl)context.getBean("studentDao");
        
        // Getting student data
        List<Student> studentDetailList = studentDaoImpl.getAllStudentDetails();
        
        for(Student index : studentDetailList) {
            System.out.println(index);
        }
                

    }
}
```

#### Bước 9: Chạy ứng dụng

- Nhấn chuột phải vào `TestRowMapper.java`
- Chọn **Run As -> Java Application**

Bây giờ ta sẽ chạy ứng dụng.

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220227180737/Fig40.jpg)
