# Thao tác CRUD trong JPA

> Nguồn: https://www.geeksforgeeks.org/advance-java/jpa-crud/
>
> (Mục "CRUD Operations using JpaRepository" trong mục lục Advanced Java trỏ về bài này.)

Các thao tác CRUD là những thao tác cơ sở dữ liệu nền tảng được thực hiện trong hầu hết ứng dụng. Trong JPA (Java Persistence API), các thao tác này có thể được cài đặt dễ dàng bằng các interface repository, cho phép lập trình viên quản lý bản ghi trong cơ sở dữ liệu mà không cần tự viết câu truy vấn SQL.

- Thực hiện các thao tác Create (tạo), Read (đọc), Update (cập nhật) và Delete (xóa) trên các entity trong cơ sở dữ liệu.
- Dùng repository của Spring Data JPA để đơn giản hóa việc truy cập cơ sở dữ liệu.
- Giảm code rườm rà nhờ tự động sinh các method CRUD.

![crud](https://media.geeksforgeeks.org/wp-content/uploads/20260623112639328994/crud.png)
*Các thao tác*

> *Ghi chú của người dịch: dù mục lục ghi "using JpaRepository" và phần mở đầu nhắc tới repository, toàn bộ ví dụ trong bài dùng JPA thuần với `EntityManager` (không có Spring, không có `JpaRepository`). Ví dụ CRUD bằng `JpaRepository` có ở [bài 09-08](09-08-jparepository.md).*

## Thao tác Create

Thao tác Create dùng để chèn một bản ghi mới vào cơ sở dữ liệu. Trong JPA, một đối tượng entity mới được tạo, gán giá trị, rồi được lưu vào cơ sở dữ liệu bằng method `persist()` của `EntityManager`.

### Các bước cài đặt thao tác create

- Tạo một instance mới của class entity.
- Gán giá trị cho các thuộc tính của entity.
- Bắt đầu một transaction bằng `EntityTransaction`.
- Gọi method `persist()` để lưu entity.
- Commit transaction để lưu bản ghi vĩnh viễn.

**Ví dụ:**

```java
EntityManager em = entityManagerFactory.createEntityManager();
EntityTransaction transaction = em.getTransaction();

transaction.begin();

// Create a new entity object
Employee employee = new Employee();

// Set entity attributes
employee.setName("John");
employee.setSalary(50000);

// Save the entity
em.persist(employee);

transaction.commit();
```

## Thao tác Read

Thao tác Read dùng để lấy các bản ghi đã có từ cơ sở dữ liệu. Trong JPA, bạn có thể lấy một entity theo khóa chính bằng method `find()` của `EntityManager`.

### Các bước thực hiện thao tác Read

- Tạo một instance `EntityManager`.
- Gọi method `find()` với class entity và khóa chính của nó.
- Dùng đối tượng entity được trả về để truy cập dữ liệu đã lưu.

**Ví dụ:**

```java
Employee employee = em.find(Employee.class, 1L);
```

## Thao tác Update

Thao tác Update dùng để sửa một bản ghi đã có trong cơ sở dữ liệu. Trong JPA, trước tiên bạn lấy entity, cập nhật các trường của nó, rồi lưu thay đổi bằng method `merge()` của `EntityManager`.

### Các bước thực hiện thao tác Update

- Lấy entity bằng method `find()`.
- Sửa các thuộc tính cần thiết của entity.
- Gọi method `merge()` để cập nhật entity.
- Commit transaction để lưu thay đổi.

**Ví dụ:**

```java
Employee employee = em.find(Employee.class, 1L);
employee.setSalary(55000);
em.merge(employee);
```

> *Ghi chú của người dịch: entity lấy bằng `find()` trong cùng một `EntityManager` đã ở trạng thái managed, nên mọi thay đổi tự được ghi xuống khi commit (dirty checking); gọi `merge()` ở đây là không cần thiết. `merge()` chỉ cần cho entity ở trạng thái detached.*

## Thao tác Delete

Thao tác Delete dùng để xóa một bản ghi đã có khỏi cơ sở dữ liệu. Trong JPA, trước tiên bạn lấy entity rồi xóa nó bằng method `remove()` của `EntityManager`.

### Các bước thực hiện thao tác Delete

- Lấy entity bằng method `find()`.
- Gọi method `remove()` để xóa entity.
- Commit transaction để xóa vĩnh viễn bản ghi khỏi cơ sở dữ liệu.

**Ví dụ:**

```java
Employee employee = em.find(Employee.class, 1L);
em.remove(employee);
```

## Cài đặt từng bước để thực hiện thao tác CRUD trong JPA

Trong ví dụ này, ta sẽ xây dựng một ứng dụng JPA đơn giản thực hiện các thao tác Create, Read, Update và Delete (CRUD) trên entity `Employee`, dùng cơ sở dữ liệu MySQL và Hibernate làm JPA provider.

### Bước 1: Tạo project Spring Boot mới

Dùng IDE bạn thích để tạo một project Spring Boot mới với các thiết lập sau:

- Name: spring-boot-database-integration
- Language: Java
- Type: Maven
- Packaging: Jar

Nhấn nút Next.

![Project Metadata](https://media.geeksforgeeks.org/wp-content/uploads/20240814080025/int1.png)

### Bước 2: Thêm các dependency

Thêm các dependency sau vào project Spring Boot.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>jpa-crud</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>jpa-crud</name>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.target>11</maven.compiler.target>
        <maven.compiler.source>11</maven.compiler.source>
        <junit.version>5.9.2</junit.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.0.2.Final</version>
        </dependency>
        <dependency>
            <groupId>org.glassfish.jaxb</groupId>
            <artifactId>jaxb-runtime</artifactId>
            <version>3.0.2</version>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-api</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-engine</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.28</version>
        </dependency>

    </dependencies>

    <build>
        <plugins>
        </plugins>
    </build>
</project>
```

Khi tạo project xong, cấu trúc file sẽ như hình dưới đây.

![Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240320100612/crudfile.png)

> *Ghi chú của người dịch: `pom.xml` ở trên là một project Maven thuần (artifact `jpa-crud`, Java 11, chỉ có Hibernate + MySQL), không phải project Spring Boot như Bước 1 mô tả. Namespace của POM phải dùng `http://`.*

### Bước 3: Cấu hình persistence unit (persistence.xml)

Tạo file `persistence.xml` trong thư mục `src/main/resources/META-INF`. File này khai báo thông tin kết nối cơ sở dữ liệu, các thuộc tính Hibernate và persistence unit mà JPA dùng.

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence/"
             xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence/ https://jakarta.ee/xml/ns/persistence//persistence_3_0.xsd"
             version="3.0">
    <persistence-unit name="persistenceUnitName">
        <class>model.Employee</class>
        <properties>
            <property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/example"/>
            <property name="javax.persistence.jdbc.user" value="root"/>
            <property name="javax.persistence.jdbc.password" value=""/>
            <property name="javax.persistence.jdbc.driver" value="com.mysql.jdbc.Driver"/>
            <property name="hibernate.dialect" value="org.hibernate.dialect.MySQL5Dialect"/>
            <property name="hibernate.hbm2ddl.auto" value="update"/>
        </properties>
    </persistence-unit>

</persistence>
```

> *Ghi chú của người dịch:*
>
> - *Namespace đúng của Jakarta Persistence 3.0 là `https://jakarta.ee/xml/ns/persistence` (không có dấu `/` ở cuối), và schema là `https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd`.*
> - *Với JPA 3, tên thuộc tính chuẩn là `jakarta.persistence.jdbc.url`, `jakarta.persistence.jdbc.user`, v.v.; driver MySQL 8 là `com.mysql.cj.jdbc.Driver`; `MySQL5Dialect` đã lỗi thời trong Hibernate 6 (có thể bỏ dòng dialect).*

### Bước 4: Tạo class Entity (Employee.java)

Tạo class entity `Employee` biểu diễn bảng `employees` trong cơ sở dữ liệu. Các annotation JPA được dùng để ánh xạ class Java và các trường của nó sang bảng và cột tương ứng.

```java
package model;

import jakarta.persistence.*;

@Entity // Specifies that this class is an entity, mapped to a database table
@Table(name = "employees") // Specifies the table name in the database
public class Employee {
    
    @Id // Specifies the primary key of the entity
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Specifies the generation strategy for the primary key
    private Long id; // Primary key field
    
    private String name; // Field to store employee name
    private double salary; // Field to store employee salary

    // Default constructor
    public Employee() {

    }

    // Parameterized constructor
    public Employee(Long id, String name, double salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    // Getter and setter methods for id, name, and salary fields
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }
}
```

### Bước 5: Tạo ứng dụng chính (MainApplication.java)

Tạo class Java chính khởi tạo `EntityManager`, quản lý transaction và thực hiện mọi thao tác CRUD bằng JPA.

```java
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import model.Employee;

import java.util.List;

public class MainApplication {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("persistenceUnitName");
        EntityManager em = emf.createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            for (int i = 1; i <= 5; i++) {
                Employee emp = new Employee();
                emp.setName("Employee " + i); // Setting unique names for each employee
                emp.setSalary(50000 + (i * 1000)); // Incrementing salary for each employee
                em.persist(emp);
            }
            transaction.commit();

            // Read Operation: Print all employees
            transaction.begin(); // Begin a new transaction
            List<Employee> allEmployees = em.createQuery("SELECT e FROM Employee e", Employee.class)
                    .getResultList();
            System.out.println("All Employees:");
            for (Employee employee : allEmployees) {
                System.out.println(employee.getName() + " - " + employee.getSalary());
            }
            transaction.commit(); // Commit the transaction after reading

            // Update Operation: Update two employees
            transaction.begin(); // Begin a new transaction
            Employee employeeToUpdate1 = em.find(Employee.class, 1L); // Assuming ID 1 and 2 for updating
            employeeToUpdate1.setSalary(employeeToUpdate1.getSalary() + 5000); // Increasing salary
            Employee employeeToUpdate2 = em.find(Employee.class, 2L);
            employeeToUpdate2.setSalary(employeeToUpdate2.getSalary() + 5000); // Increasing salary
            em.merge(employeeToUpdate1);
            em.merge(employeeToUpdate2);
            transaction.commit(); // Commit the transaction after updating

            // Read Operation: Print updated employees
            transaction.begin(); // Begin a new transaction
            List<Employee> updatedEmployees = em.createQuery("SELECT e FROM Employee e WHERE e.id IN (1, 2)", Employee.class)
                    .getResultList();
            System.out.println("\nUpdated Employees:");
            for (Employee employee : updatedEmployees) {
                System.out.println(employee.getName() + " - " + employee.getSalary());
            }
            transaction.commit(); // Commit the transaction after reading

            // Delete Operation
            transaction.begin(); // Begin a new transaction
            for (Employee employee : updatedEmployees) {
                em.remove(employee);
            }
            transaction.commit(); // Commit the transaction after deletion
        } finally {
            em.close();
            emf.close();
        }
    }
}
```

> *Ghi chú của người dịch: code giả định hai nhân viên vừa tạo có ID 1 và 2. Nếu bảng đã có dữ liệu từ lần chạy trước (`hbm2ddl.auto=update` giữ nguyên bảng), `em.find(Employee.class, 1L)` có thể trả về `null` và gây `NullPointerException`. Ngoài ra, nếu có exception, transaction đang mở không được rollback.*

### Bước 6: Chạy ứng dụng

Sau khi cài đặt xong, chạy file `MainApplication.java`.

Trong IntelliJ IDEA, thực hiện như sau:

- Nhấp chuột phải vào project
- Run As -> Spring Boot App

Ứng dụng sẽ lần lượt thực hiện mọi thao tác CRUD và hiển thị kết quả trên console

![CRUD Application runs](https://media.geeksforgeeks.org/wp-content/uploads/20240320100817/crudrun.png)

> *Ghi chú của người dịch: vì đây không phải ứng dụng Spring Boot, hãy chạy `MainApplication` như một Java application thông thường (Run 'MainApplication.main()').*
