# Giới thiệu Hibernate Framework

> Nguồn: https://www.geeksforgeeks.org/java/introduction-to-hibernate-framework/

Hibernate là một framework ORM (Object-Relational Mapping – ánh xạ đối tượng-quan hệ) mã nguồn mở cho Java, giúp đơn giản hóa các thao tác với cơ sở dữ liệu bằng cách ánh xạ đối tượng Java vào các bảng của cơ sở dữ liệu quan hệ. Nó giảm lượng SQL và code JDBC phải viết tay nhờ cung cấp các API để quản lý đối tượng được lưu trữ (persistent object).

- Hỗ trợ các thao tác CRUD bằng API của Hibernate và Hibernate Query Language (HQL).
- Cung cấp quản lý transaction, caching, ánh xạ quan hệ và khả năng chuyển đổi giữa các cơ sở dữ liệu.

![java_object](https://media.geeksforgeeks.org/wp-content/uploads/20250904144405868762/java_object.webp)

*Ánh xạ đối tượng-quan hệ*

#### Kiến trúc Hibernate

Kiến trúc Hibernate gồm nhiều thành phần quản lý việc lưu trữ đối tượng, giao tiếp với cơ sở dữ liệu, transaction và thực thi truy vấn. Nó đóng vai trò tầng trung gian giữa ứng dụng Java và cơ sở dữ liệu quan hệ, bên trong dùng JDBC để thực thi các câu lệnh SQL.

![hybernate_frame](https://media.geeksforgeeks.org/wp-content/uploads/20261205175051549144/hybernate_frame.webp)

#### Các thành phần chính của kiến trúc Hibernate

##### 1. Configuration

Lớp `Configuration` trong package `org.hibernate.cfg` cung cấp cơ chế cấu hình và khởi tạo Hibernate.

- Nạp các thuộc tính kết nối cơ sở dữ liệu và các thiết lập Hibernate.
- Đăng ký ánh xạ entity qua annotation hoặc XML.
- Tạo `SessionFactory` từ các thiết lập và ánh xạ đã cấu hình.

```java
Configuration cfg = new Configuration();
cfg.configure();
```

Phương thức `configure()` nạp file cấu hình `hibernate.cfg.xml`.

##### 2. SessionFactory

`SessionFactory` là một interface "nặng", an toàn với đa luồng (thread-safe), chịu trách nhiệm tạo các instance `Session` và lưu giữ ánh xạ entity cùng cấu hình lúc chạy.

- Thường mỗi persistence unit chỉ tạo một `SessionFactory`.
- Hỗ trợ cache cấp 2 (second-level cache) khi được cấu hình.
- Được dùng lại trong suốt vòng đời ứng dụng.

```java
SessionFactory factory = cfg.buildSessionFactory();
```

##### 3. Session

`Session` là một interface "nhẹ", không an toàn với đa luồng, dùng để thực hiện các thao tác với cơ sở dữ liệu và quản lý các entity được lưu trữ.

- Cung cấp các phương thức để lưu, lấy, cập nhật và xóa entity.
- Duy trì một cache cấp 1 (first-level cache) gắn với persistence context.
- Phải được đóng sau khi hoàn thành đơn vị công việc của nó.

```java
Session session = factory.openSession();
```

##### 4. Transaction

Interface `Transaction` quản lý các thao tác với cơ sở dữ liệu trong một transaction, cho phép commit hoặc rollback các thay đổi.

```java
Transaction tx = session.beginTransaction();
// Perform database operations
tx.commit();
```

Dùng `rollback()` nếu transaction thất bại.

##### 5. Query

Hibernate cung cấp các interface truy vấn để lấy hoặc sửa bản ghi entity bằng HQL, Criteria API hoặc SQL thuần (native SQL).

```java
List<Student> students = session
    .createSelectionQuery("FROM Student", Student.class)
    .getResultList();
```

Truy vấn này lấy mọi entity `Student` từ cơ sở dữ liệu.

##### 6. Lớp persistent (entity)

Lớp persistent là các lớp Java được ánh xạ tới cấu trúc trong cơ sở dữ liệu. Các instance của chúng biểu diễn dữ liệu do Hibernate quản lý.

- Được xác định bằng annotation `@Entity` hoặc ánh xạ XML.
- Dùng `@Id` để định nghĩa khóa chính.
- Biểu diễn dữ liệu lưu trữ qua các trường (field) hoặc thuộc tính (property) Java.

```java
@Entity
public class Student{
    @Id
    private Long id;
    private String name;
}
```

##### 7. Mapping (ánh xạ)

Ánh xạ định nghĩa cách các entity Java, thuộc tính và quan hệ của chúng tương ứng với cấu trúc của cơ sở dữ liệu quan hệ.

- Ánh xạ lớp entity tới bảng và thuộc tính tới cột.
- Hỗ trợ các quan hệ một-một, một-nhiều, nhiều-một và nhiều-nhiều.
- Có thể cấu hình bằng annotation hoặc XML.

```java
@Entity
@Table(name = "students")
public class Student{

    @Id
    private Long id;

    @Column(name = "student_name")
    private String name;
}
```

##### 8. Tầng JDBC

Hibernate dùng JDBC bên trong để giao tiếp với cơ sở dữ liệu quan hệ.

- Lấy kết nối cơ sở dữ liệu qua một connection provider hoặc `DataSource` đã cấu hình.
- Thực thi các câu lệnh SQL do Hibernate sinh ra.
- Lấy kết quả từ cơ sở dữ liệu để chuyển thành đối tượng entity hoặc các kết quả truy vấn khác.

#### Luồng hoạt động của Hibernate

Hibernate điều phối các thao tác với cơ sở dữ liệu qua cấu hình, session, transaction và persistence context.

![hybernate_frame2](https://media.geeksforgeeks.org/wp-content/uploads/20261205174507157485/hybernate_frame2.webp)

- Hibernate tạo một `SessionFactory`.
- Ứng dụng mở một `Session` và bắt đầu một transaction.
- Các thao tác với cơ sở dữ liệu được thực hiện bằng API hoặc truy vấn của Hibernate.
- Hibernate sinh và thực thi câu lệnh SQL qua JDBC khi cần.
- Transaction được commit hoặc rollback, và `Session` được đóng.

Với các thao tác lấy entity, Hibernate ánh xạ kết quả từ cơ sở dữ liệu thành đối tượng Java.

#### Cài đặt Hibernate từng bước

Ví dụ sau minh họa cách cấu hình Hibernate với MySQL và thực hiện các thao tác lưu trữ cơ bản với một entity `Student`.

**Điều kiện tiên quyết:**

- Java JDK 17 trở lên
- Apache Maven
- MySQL Server 8.0 trở lên
- IntelliJ IDEA, Eclipse hoặc VS Code

##### Bước 1: Tạo project Hibernate

Mở IntelliJ IDEA và tạo một project Java dựa trên Maven với cấu hình sau:

- Group ID: `com.example`
- Artifact ID: `HibernateDemo`
- JDK: Java 17 trở lên

**Cấu trúc project:**

```text
HibernateDemo/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           ├── Student.java
        │           └── HibernateSetupTest.java
        └── resources/
            └── hibernate.cfg.xml
```

##### Bước 2: Thêm các dependency Maven

Thêm các dependency Hibernate Core và MySQL Connector/J vào file `pom.xml`.

`pom.xml`:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>HibernateDemo</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <!-- Hibernate Core -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.4.17.Final</version>
        </dependency>

        <!-- MySQL Connector/J -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.3.0</version>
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

</project><project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>HibernateDemo</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <!-- Hibernate Core -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.4.17.Final</version>
        </dependency>

        <!-- MySQL Connector/J -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.3.0</version>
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

*Ghi chú của người dịch: khối `pom.xml` trong bài gốc bị dán **hai lần** liên tiếp (hai phần tử `<project>` nối nhau), nên file không còn là XML hợp lệ. Chỉ giữ một phần tử `<project>`.*

**Giải thích:**

- `hibernate-core`: cung cấp chức năng ORM, quản lý session, thực thi truy vấn và các API transaction.
- `mysql-connector-j`: cung cấp JDBC driver cần để kết nối tới MySQL.
- `maven-compiler-plugin`: cấu hình việc biên dịch Java.

Hibernate ORM 7.4 hỗ trợ Java 17 và Jakarta Persistence 3.2. Jakarta Persistence API được Hibernate Core kéo theo (transitively), nên không cần khai báo dependency riêng.

##### Bước 3: Tạo cơ sở dữ liệu

Mở MySQL Workbench hoặc MySQL command-line client và thực thi câu lệnh sau:

```sql
CREATE DATABASE hibernate_db;
```

Hibernate sẽ dùng cơ sở dữ liệu này để lưu các entity đã ánh xạ.

##### Bước 4: Thêm file cấu hình Hibernate

Tạo file `hibernate.cfg.xml` trong thư mục `src/main/resources` để cấu hình kết nối cơ sở dữ liệu và các thuộc tính Hibernate.

`hibernate.cfg.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<!DOCTYPE hibernate-configuration PUBLIC
    "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
    "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>

    <session-factory>

        <!-- Database Configuration -->
        <property name="hibernate.connection.driver_class">
            com.mysql.cj.jdbc.Driver
        </property>

        <property name="hibernate.connection.url">
            jdbc:mysql://localhost:3306/hibernate_db
        </property>

        <property name="hibernate.connection.username">
            root
        </property>

        <property name="hibernate.connection.password">
            your_password
        </property>

        <!-- Hibernate Configuration -->
        <property name="hibernate.show_sql">
            true
        </property>

        <property name="hibernate.format_sql">
            true
        </property>

        <property name="hibernate.hbm2ddl.auto">
            update
        </property>

        <!-- Entity Mapping -->
        <mapping class="com.example.Student"/>

    </session-factory>

</hibernate-configuration>
```

**Giải thích:**

- `hibernate.connection.url`: chỉ định URL kết nối cơ sở dữ liệu.
- `hibernate.show_sql`: hiển thị các câu lệnh SQL do Hibernate sinh ra.
- `hibernate.format_sql`: định dạng các câu SQL được hiển thị cho dễ đọc.
- `hibernate.hbm2ddl.auto`: cập nhật schema cơ sở dữ liệu theo ánh xạ entity.
- `mapping`: đăng ký entity `Student` với Hibernate.

**Lưu ý:** thay `your_password` bằng mật khẩu MySQL thật. Hibernate tự phát hiện dialect phù hợp với cơ sở dữ liệu, nên thường không cần khai báo thuộc tính dialect. Chỉ dùng `hbm2ddl.auto=update` cho các ví dụ phát triển, không dùng làm chiến lược migrate schema ở production.

##### Bước 5: Tạo lớp entity

Tạo lớp `Student` để biểu diễn các bản ghi sinh viên trong cơ sở dữ liệu.

`Student.java`:

```java
package com.example;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    public Student(){
    }

    public Student(String name){
        this.name = name;
    }

    public Long getId(){
        return id;
    }

    public String getName(){
        return name;
    }
}
```

**Giải thích:**

- `@Entity` xác định `Student` là một entity được lưu trữ.
- `@Table` chỉ định bảng tương ứng trong cơ sở dữ liệu.
- `@Id` xác định khóa chính.
- `@GeneratedValue` bật việc tự sinh giá trị định danh.

##### Bước 6: Tạo lớp main

Tạo một lớp Java để khởi tạo Hibernate, lưu một đối tượng `Student` và lấy các bản ghi sinh viên bằng HQL.

`HibernateSetupTest.java`:

```java
package com.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class HibernateSetupTest{

    public static void main(String[] args){

        try (SessionFactory factory =
                new Configuration()
                        .configure()
                        .buildSessionFactory();

             Session session = factory.openSession()){

            Transaction tx = session.beginTransaction();

            try{
                // Save a student
                Student student = new Student("Rahul");
                session.persist(student);

                // Retrieve student records
                List<Student> students = session
                        .createSelectionQuery(
                                "FROM Student", Student.class)
                        .getResultList();

                for (Student s : students){
                    System.out.println(
                            s.getId() + " - " + s.getName());
                }

                tx.commit();

                System.out.println(
                        "Hibernate setup successful!");

            } catch (RuntimeException e){

                if (tx.isActive()){
                    tx.rollback();
                }

                throw e;
            }
        }
    }
}
```

**Giải thích:**

- `buildSessionFactory()` khởi tạo Hibernate từ cấu hình và các ánh xạ entity.
- `openSession()` tạo một `Session` cho các thao tác lưu trữ.
- `persist()` đưa entity `Student` vào trạng thái được quản lý (managed) và lên lịch hoặc thực hiện việc chèn nó.
- `createSelectionQuery()` tạo một truy vấn chọn bằng HQL.
- `getResultList()` lấy các entity `Student` khớp điều kiện.
- `commit()` hoàn tất transaction, còn `rollback()` xử lý các thao tác không thành công.

Câu lệnh try-with-resources đóng `Session` và `SessionFactory` sau khi chạy xong.

*Ghi chú của người dịch: sinh viên vừa `persist` xuất hiện ngay trong kết quả truy vấn dù chưa commit, vì trước khi chạy truy vấn HQL, Hibernate tự flush các thay đổi đang chờ trong cùng session (auto-flush).*

##### Bước 7: Chạy ứng dụng

Mở project trong IDE, nạp các dependency Maven và chạy file `HibernateSetupTest.java`.

Hibernate tạo hoặc cập nhật bảng `students`, chèn một bản ghi sinh viên và lấy các bản ghi đã lưu.

**Kết quả:**

```
1 - Rahul
Hibernate setup successful!
```

Hibernate cũng hiển thị các câu lệnh SQL được sinh ra trong console vì `hibernate.show_sql` đang bật.

**Lưu ý:** ID được sinh và số bản ghi lấy về phụ thuộc vào dữ liệu đang có trong cơ sở dữ liệu.

#### Ưu điểm của Hibernate

- Giảm code JDBC và SQL lặp lại.
- Tự động phát hiện thay đổi trên các entity được quản lý nhờ dirty checking.
- Hỗ trợ cache cấp 1 và cache cấp 2 (tùy chọn).
- Đơn giản hóa việc quản lý quan hệ giữa các entity.
- Tăng khả năng chuyển đổi cơ sở dữ liệu nhờ HQL và việc sinh SQL theo dialect.
- Tích hợp với quản lý transaction của JDBC và JTA.

#### Hạn chế của Hibernate

- Đòi hỏi hiểu biết về ánh xạ entity và persistence context.
- Chiến lược fetch sai có thể gây ra các truy vấn cơ sở dữ liệu không cần thiết, như vấn đề N+1 query.
- Thêm chi phí xử lý ORM so với thao tác JDBC trực tiếp.
- Vẫn có thể cần SQL thuần cho các thao tác đặc thù của từng cơ sở dữ liệu hoặc các tối ưu hiệu năng phức tạp.
