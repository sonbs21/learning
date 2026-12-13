# Các thao tác CRUD bằng Hibernate

> Nguồn: https://www.geeksforgeeks.org/advance-java/crud-operations-using-hibernate/

Hibernate là một framework [ORM (Object-Relational Mapping)](https://www.geeksforgeeks.org/java/spring-orm-framework/) giúp đơn giản hóa việc làm việc với cơ sở dữ liệu bằng cách ánh xạ đối tượng Java vào các bảng của cơ sở dữ liệu quan hệ. Nó cung cấp API để thực hiện các thao tác CRUD mà không phải tự viết câu truy vấn SQL cho các thao tác phổ biến.

- Ánh xạ đối tượng Java tới bảng và các trường của đối tượng tới cột của bảng.
- Hỗ trợ tạo, lấy, cập nhật và xóa bản ghi bằng API của Hibernate.

#### Các thao tác CRUD trong Hibernate

CRUD là bốn thao tác cơ bản thực hiện trên bản ghi của cơ sở dữ liệu:

- **Create (tạo):** chèn bản ghi mới vào cơ sở dữ liệu.
- **Read (đọc):** lấy các bản ghi có sẵn từ cơ sở dữ liệu.
- **Update (cập nhật):** sửa các bản ghi có sẵn.
- **Delete (xóa):** xóa bản ghi khỏi cơ sở dữ liệu.

#### Các bước cài đặt thao tác CRUD bằng Hibernate

Ví dụ sau minh họa cách thực hiện các thao tác CRUD trên entity `Student` bằng Hibernate và MySQL.

**Điều kiện tiên quyết:**

- Java 17 trở lên
- IntelliJ IDEA hoặc Eclipse
- Apache Maven
- MySQL Server

##### Bước 1: Tạo project Maven

- Mở IntelliJ IDEA hoặc Eclipse.
- Tạo một Maven Project mới.
- Đặt Group ID là `com.example` và Artifact ID là `hibernate-crud`.
- Chọn JDK 17 trở lên.

Thêm các dependency sau vào file `pom.xml`.

`pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>hibernate-crud</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <!-- Hibernate Core -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.5.2.Final</version>
        </dependency>

        <!-- MySQL Driver -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.4.0</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-simple</artifactId>
            <version>2.0.13</version>
        </dependency>

    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
        </plugins>
    </build>

</project>
```

**Giải thích:** file `pom.xml` quản lý các dependency của project, gồm Hibernate, MySQL driver và thư viện ghi log. Nó cũng chỉ định Java 17 làm phiên bản biên dịch.

**Cấu trúc project**

```text
HibernateCRUD/
├── src/
│   └── main/
│       ├── java/
│       │   ├── beans/
│       │   │   └── Student.java
│       │   ├── utilities/
│       │   │   └── SessionFactoryProvider.java
│       │   └── crudOperations/
│       │       ├── Create.java
│       │       ├── Retrieve.java
│       │       ├── Update.java
│       │       └── Delete.java
│       └── resources/
│           └── hibernate.cfg.xml
└── pom.xml
```

##### Bước 2: Cấu hình Hibernate

Tạo file `hibernate.cfg.xml` trong thư mục `src/main/resources` để cấu hình kết nối cơ sở dữ liệu và các thuộc tính Hibernate.

`hibernate.cfg.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<!DOCTYPE hibernate-configuration PUBLIC
        "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
        "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>
    <session-factory>

        <!-- Database Connection -->
        <property name="hibernate.connection.driver_class">
            com.mysql.cj.jdbc.Driver
        </property>

        <property name="hibernate.connection.url">
            jdbc:mysql://localhost:3306/student_info
        </property>

        <property name="hibernate.connection.username">root</property>
        <property name="hibernate.connection.password">root</property>

        <!-- Hibernate Properties -->
        <property name="hibernate.hbm2ddl.auto">update</property>
        <property name="hibernate.show_sql">true</property>
        <property name="hibernate.format_sql">true</property>

        <!-- Entity Mapping -->
        <mapping class="beans.Student"/>

    </session-factory>
</hibernate-configuration>
```

Tạo cơ sở dữ liệu trong MySQL trước khi chạy ứng dụng:

```sql
CREATE DATABASE student_info;
```

**Giải thích:**

- `hibernate.connection.url` chỉ định URL của cơ sở dữ liệu.
- `hibernate.connection.username` và `hibernate.connection.password` cung cấp thông tin đăng nhập cơ sở dữ liệu.
- `hibernate.hbm2ddl.auto` cập nhật schema cơ sở dữ liệu theo ánh xạ entity.
- `hibernate.show_sql` hiển thị các câu lệnh SQL do Hibernate sinh ra.
- `mapping class` đăng ký entity `Student` với Hibernate.

##### Bước 3: Tạo lớp cung cấp SessionFactory

Hibernate dùng `SessionFactory` để tạo các đối tượng `Session` phục vụ thao tác với cơ sở dữ liệu.

Tạo lớp `SessionFactoryProvider.java` trong package `utilities`.

`SessionFactoryProvider.java`:

```java
package utilities;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryProvider{

    private static final SessionFactory sessionFactory =
            new Configuration()
                    .configure()
                    .buildSessionFactory();

    public static SessionFactory provideSessionFactory(){
        return sessionFactory;
    }

    public static void shutdown(){
        sessionFactory.close();
    }
}
```

**Giải thích:**

- `Configuration()` tạo một đối tượng cấu hình Hibernate.
- `configure()` nạp file `hibernate.cfg.xml`.
- `buildSessionFactory()` tạo một `SessionFactory` từ các thuộc tính đã cấu hình.
- `provideSessionFactory()` cho phép truy cập `SessionFactory` dùng chung.
- `shutdown()` đóng `SessionFactory`.

**Lưu ý:** chạy riêng từng lớp CRUD. Mỗi lần chạy tạo và đóng instance `SessionFactory` riêng của nó. Nếu mọi thao tác CRUD được thực hiện trong cùng một ứng dụng, chỉ đóng `SessionFactory` một lần sau khi hoàn tất mọi thao tác.

##### Bước 4: Tạo lớp entity (POJO)

Tạo lớp `Student.java` trong package `beans` để biểu diễn bảng sinh viên.

`Student.java`:

```java
package beans;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student{

    @Id
    private int id;

    private String name;
    private int std;

    public Student(){
    }

    public Student(int id, String name, int std){
        this.id = id;
        this.name = name;
        this.std = std;
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public int getStd(){
        return std;
    }

    public void setStd(int std){
        this.std = std;
    }
}
```

**Giải thích:**

- `@Entity` đánh dấu lớp `Student` là một entity được lưu trữ.
- `@Table` chỉ định tên bảng trong cơ sở dữ liệu.
- `@Id` xác định khóa chính.
- Constructor khởi tạo thông tin sinh viên.

ID được gán thủ công vì ví dụ này không dùng `@GeneratedValue`.

##### Bước 5: Tạo bản ghi (thao tác Create)

Thao tác Create chèn một bản ghi sinh viên mới vào cơ sở dữ liệu. Hibernate cung cấp phương thức `persist()` để biến một entity mới thành persistent.

Tạo lớp `Create.java` trong package `crudOperations`.

`Create.java`:

```java
package crudOperations;

import org.hibernate.Session;
import org.hibernate.Transaction;

import beans.Student;
import utilities.SessionFactoryProvider;

public class Create{

    public static void main(String[] args){

        try (Session session =
                SessionFactoryProvider.provideSessionFactory()
                        .openSession()){

            Transaction tx = session.beginTransaction();

            try{

                // Creating a new student
                Student s = new Student(101, "John", 10);

                // Saving the student
                session.persist(s);

                tx.commit();

                System.out.println(
                    "Student record created successfully!");

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }

        } finally{
            SessionFactoryProvider.shutdown();
        }
    }
}
```

**Lưu ý:** chỉ chạy thao tác Create một lần với cùng trạng thái cơ sở dữ liệu. Chạy lại nhiều lần với ID 101 sẽ vi phạm ràng buộc khóa chính vì bản ghi đã tồn tại.

**Giải thích:**

- `openSession()` tạo một `Session` của Hibernate.
- `beginTransaction()` bắt đầu một transaction cơ sở dữ liệu.
- `persist()` biến đối tượng `Student` mới thành persistent.
- `commit()` đồng bộ các thay đổi xuống cơ sở dữ liệu.
- `rollback()` hoàn tác transaction nếu một thao tác thất bại.

**Kết quả:**

```
Student record created successfully!
```

**Chạy và kiểm tra:**

Chạy `Create.java` để chèn bản ghi sinh viên vào bảng `students`.

Thực thi truy vấn sau trong MySQL:

```sql
SELECT * FROM students;
```

![student table](https://media.geeksforgeeks.org/wp-content/uploads/20220711114955/11.PNG)

*Kết quả*

##### Bước 6: Lấy bản ghi (thao tác Read)

Thao tác Read lấy các bản ghi có sẵn từ cơ sở dữ liệu. Hibernate cung cấp phương thức `find()` để lấy một entity theo khóa chính.

Tạo lớp `Retrieve.java` trong package `crudOperations`.

`Retrieve.java`:

```java
package crudOperations;

import org.hibernate.Session;
import org.hibernate.Transaction;

import beans.Student;
import utilities.SessionFactoryProvider;

public class Retrieve{

    public static void main(String[] args){

        try (Session session =
                SessionFactoryProvider.provideSessionFactory()
                        .openSession()){

            Transaction tx = session.beginTransaction();

            try{

                // Fetching student by ID
                Student s = session.find(Student.class, 101);

                if (s != null){

                    System.out.println("ID: " + s.getId());
                    System.out.println("Name: " + s.getName());
                    System.out.println("Class: " + s.getStd());

                } else{
                    System.out.println("Student not found.");
                }

                tx.commit();

            } catch (RuntimeException e){

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }

        } finally{
            SessionFactoryProvider.shutdown();
        }
    }
}
```

**Giải thích:**

- `find()` lấy đối tượng `Student` theo khóa chính.
- Nếu bản ghi tồn tại, Hibernate trả về entity tương ứng.
- Nếu bản ghi không tồn tại, `find()` trả về `null`.
- Các phương thức getter lấy thông tin chi tiết của sinh viên.

**Kết quả:**

![Student record](https://media.geeksforgeeks.org/wp-content/uploads/20220711122753/22.PNG)

##### Bước 7: Cập nhật bản ghi (thao tác Update)

Thao tác Update sửa một bản ghi có sẵn. Hibernate tự động phát hiện thay đổi trên các đối tượng persistent nhờ một cơ chế gọi là dirty checking.

Tạo lớp `Update.java` trong package `crudOperations`.

`Update.java`:

```java
package crudOperations;

import org.hibernate.Session;
import org.hibernate.Transaction;

import beans.Student;
import utilities.SessionFactoryProvider;

public class Update{

    public static void main(String[] args){

        try (Session session =
                SessionFactoryProvider.provideSessionFactory()
                        .openSession()){

            Transaction tx = session.beginTransaction();

            try{

                // Fetching student by ID
                Student s = session.find(Student.class, 101);

                if (s != null){

                    // Updating student class
                    s.setStd(11);

                    tx.commit();

                    System.out.println(
                        "Student record updated successfully!");

                } else{

                    System.out.println("Student not found.");
                    tx.commit();
                }

            } catch (RuntimeException e){

                if (tx.isActive()){
                    tx.rollback();
                }

                throw e;
            }

        } finally{
            SessionFactoryProvider.shutdown();
        }
    }
}
```

**Giải thích:**

- `find()` lấy entity `Student` có sẵn.
- `setStd(11)` đổi lớp của sinh viên.
- Hibernate phát hiện thay đổi nhờ dirty checking.
- `commit()` đồng bộ giá trị đã cập nhật xuống cơ sở dữ liệu.

Không cần gọi `update()` hay `saveOrUpdate()` vì entity đã được `Session` quản lý.

*Ghi chú của người dịch: `update()` và `saveOrUpdate()` (cùng `save()`) của Hibernate `Session` đã deprecated từ Hibernate 6; với entity tách rời (detached) dùng `merge()`.*

**Kết quả:**

```
Student record updated successfully!
```

**Chạy và kiểm tra:**

Thực thi truy vấn sau để kiểm tra bản ghi đã cập nhật:

```sql
SELECT * FROM students WHERE id = 101;
```

![Student table](https://media.geeksforgeeks.org/wp-content/uploads/20220711125156/44.PNG)

##### Bước 8: Xóa bản ghi (thao tác Delete)

Thao tác Delete xóa một entity có sẵn khỏi cơ sở dữ liệu. Hibernate cung cấp phương thức `remove()` để đánh dấu một entity persistent sẽ bị xóa.

Tạo lớp `Delete.java` trong package `crudOperations`.

`Delete.java`:

```java
package crudOperations;

import org.hibernate.Session;
import org.hibernate.Transaction;

import beans.Student;
import utilities.SessionFactoryProvider;

public class Delete{

    public static void main(String[] args){

        try (Session session =
                SessionFactoryProvider.provideSessionFactory()
                        .openSession()){

            Transaction tx = session.beginTransaction();

            try{

                // Fetching student by ID
                Student s = session.find(Student.class, 101);

                if (s != null){

                    // Removing student
                    session.remove(s);

                    tx.commit();

                    System.out.println(
                        "Student record deleted successfully!");

                } else{

                    System.out.println("Student not found.");
                    tx.commit();
                }

            } catch (RuntimeException e){

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }

        } finally{
            SessionFactoryProvider.shutdown();
        }
    }
}
```

**Giải thích:**

- `find()` lấy bản ghi sinh viên.
- `remove()` đánh dấu entity đang được quản lý sẽ bị xóa.
- Hibernate thực thi câu lệnh SQL DELETE khi flush.
- `commit()` hoàn tất transaction và xác nhận việc xóa.

**Kết quả:**

```
Student record deleted successfully!
```

**Chạy và kiểm tra:**

Thực thi truy vấn sau để kiểm tra bản ghi đã bị xóa:

```sql
SELECT * FROM students WHERE id = 101;
```

Truy vấn trả về kết quả rỗng nếu xóa thành công.

![Student table](https://media.geeksforgeeks.org/wp-content/uploads/20220711130434/55.PNG)

#### Những điểm quan trọng về thao tác CRUD trong Hibernate

- `persist()` biến một entity mới thành persistent.
- `find()` lấy một entity theo khóa chính.
- Dirty checking tự động phát hiện thay đổi trên các entity đang được quản lý.
- `remove()` đánh dấu một entity đang được quản lý sẽ bị xóa.
- Transaction đảm bảo các thao tác với cơ sở dữ liệu được commit hoặc rollback.
- `SessionFactory` là đối tượng "nặng" và thường chỉ nên tạo một lần, dùng lại trong suốt vòng đời ứng dụng.
