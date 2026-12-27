# Hibernate – Truy vấn SQL thuần (native SQL) kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-native-sql-query-with-example/

[Hibernate](05-01-introduction-to-hibernate.md) cho phép làm việc với cơ sở dữ liệu bằng [HQL](https://www.geeksforgeeks.org/linux-unix/creating-database-table-using-hive-query-language-hql/), nhưng đôi khi cần đến truy vấn SQL thuần (native SQL query). Đây là các câu truy vấn SQL viết trực tiếp theo cú pháp riêng của từng cơ sở dữ liệu (MySQL, PostgreSQL, …) và được Hibernate thực thi, trong khi vẫn ánh xạ kết quả vào entity.

*Ghi chú của người dịch: link "HQL" trong bài gốc trỏ nhầm tới bài về Hive Query Language (Apache Hive), không phải Hibernate Query Language; bài HQL đúng là [05-09](05-09-hibernate-query-language.md).*

- **Truy cập trực tiếp cơ sở dữ liệu:** toàn quyền kiểm soát việc thực thi SQL
- **Tính năng riêng của cơ sở dữ liệu:** dùng các hàm riêng của từng nhà cung cấp (LIMIT, TOP, …)
- **Hỗ trợ truy vấn phức tạp:** xử lý join, truy vấn con, hàm tổng hợp dễ hơn

#### Native query của JPA và native query của Hibernate

Cả JPA và Hibernate đều hỗ trợ thực thi truy vấn SQL thuần, nhưng khác nhau về tính năng.

**Native query của JPA**

- Được tạo qua `EntityManager.createNativeQuery()`, trả về `Query`.
- Có thể ánh xạ kết quả vào entity hoặc DTO (có giới hạn).
- Hoàn toàn theo chuẩn, không có mở rộng riêng của Hibernate.

**Native query của Hibernate**

- Được tạo qua `Session.createSQLQuery()`, trả về `SQLQuery`.
- Hỗ trợ thêm tính năng: `addScalar()` để ánh xạ kết quả không phải entity, điều khiển cache (`setCacheable()`, `setCacheRegion()`, …).
- Linh hoạt hơn JPA.

*Ghi chú của người dịch: `createSQLQuery()` và `SQLQuery` đã deprecated từ Hibernate 5.2 và bị gỡ ở Hibernate 6; thay bằng `Session.createNativeQuery()` trả về `NativeQuery`, vẫn có `addScalar()` và các tùy chọn cache. Chính code bên dưới cũng dùng `createNativeQuery()`.*

#### Viết và thực thi truy vấn SQL thuần trong Hibernate

**1. Tạo Hibernate Session:** bước đầu tiên là lấy một đối tượng `Session` của Hibernate. Có thể làm việc này bằng `SessionFactory`, như đoạn code sau:

```java
SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();
Session session = sessionFactory.openSession();
```

**2. Tạo native query:** khi đã có `Session`, bạn có thể tạo truy vấn SQL thuần bằng phương thức `createSQLQuery()` (code dưới dùng `createNativeQuery()`), như đoạn code sau:

```java
String sqlQuery = "SELECT * FROM customers WHERE last_name = :lastName";
Query query = session.createNativeQuery(sqlQuery, Customer.class);
```

**3. Gán tham số:** nếu truy vấn có tham số, bạn gán giá trị bằng phương thức `setParameter()`, như đoạn code sau:

```java
query.setParameter("lastName", "Smith");
```

**4. Thực thi truy vấn:** khi đã tạo và cấu hình xong truy vấn SQL thuần, bạn thực thi nó bằng phương thức `list()` hoặc `uniqueResult()`, như đoạn code sau:

```java
List<Customer> customers = query.list();
```

**5. Đóng Session:** cuối cùng, khi đã dùng xong `Session` và kết quả truy vấn, hãy đóng `Session` để giải phóng tài nguyên nó đang giữ, như đoạn code sau:

```java
session.close();
```

#### Gỡ lỗi truy vấn SQL thuần trong Hibernate

Có nhiều cách gỡ lỗi truy vấn SQL thuần trong Hibernate. Dưới đây là một số mẹo:

**1. In câu SQL được sinh ra:** Hibernate sinh câu SQL dựa trên truy vấn HQL hoặc SQL thuần bạn viết. Bạn có thể in câu SQL được sinh ra ra console để xem Hibernate đã biến đổi truy vấn thế nào, bằng cách bật thuộc tính `show_sql` trong file cấu hình như dưới đây:

```xml
<property name="hibernate.show_sql">true</property>
```

**2. Dùng logging để theo dõi câu SQL:** Hibernate có cơ chế ghi log để theo dõi câu SQL. Bạn có thể bật log cho các câu SQL bằng cách đặt mức log của Hibernate là debug hoặc trace, như dưới đây:

```xml
<logger name="org.hibernate.SQL" level="debug"/>
```

*Ghi chú của người dịch: dòng trên là cú pháp cấu hình của Logback (file `logback.xml`), không phải của `hibernate.cfg.xml`. Để xem cả giá trị tham số được gán, bật thêm logger `org.hibernate.orm.jdbc.bind` ở mức trace (Hibernate 6).*

**3. Kiểm tra lỗi cú pháp:** truy vấn SQL thuần dễ mắc lỗi cú pháp như mọi câu SQL khác. Nếu gặp lỗi khi thực thi, hãy kiểm tra lỗi cú pháp trong truy vấn.

**4. Kiểm tra lỗi ánh xạ:** nếu ánh xạ kết quả của truy vấn SQL thuần vào entity hoặc lớp không phải entity, hãy đảm bảo ánh xạ đúng. Lỗi ánh xạ có thể khiến truy vấn thất bại hoặc trả về kết quả không mong muốn.

**5. Dùng debugger:** nếu vẫn khó gỡ lỗi, bạn có thể dùng debugger để chạy từng bước và xem truy vấn hỏng ở đâu. Đặt breakpoint trong code và chạy từng bước để xem chỗ truy vấn thất bại hoặc trả về kết quả không mong muốn.

### Cài đặt từng bước

#### Bước 1: Tạo project Maven

- Tạo một Maven Project trong IDE (IntelliJ/Eclipse)
- Dùng để tự động quản lý dependency
- Theo cấu trúc chuẩn: `src/main/java` -> các file Java, `src/main/resources` -> các file cấu hình

```xml
<dependencies>
    <!-- Hibernate Core -->
    <dependency>
        <groupId>org.hibernate.orm</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>6.4.4.Final</version>
    </dependency>

    <!-- MySQL Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.3.0</version>
    </dependency>

    <!-- JPA API -->
    <dependency>
        <groupId>jakarta.persistence</groupId>
        <artifactId>jakarta.persistence-api</artifactId>
        <version>3.1.0</version>
    </dependency>
</dependencies>
```

*Ghi chú của người dịch: dependency `jakarta.persistence-api` là thừa, vì `hibernate-core` đã kéo theo nó.*

#### Bước 2: Tạo cơ sở dữ liệu

- Tạo cơ sở dữ liệu trong MySQL
- Hibernate sẽ tự tạo các bảng
- Được bật bằng `hbm2ddl.auto=update`

**Cú pháp:**

```sql
CREATE DATABASE testdb;
```

#### Bước 3: Cấu hình Hibernate

File phải nằm trong thư mục resources, dùng để cấu hình kết nối cơ sở dữ liệu. Các thuộc tính quan trọng:

- `driver_class` -> JDBC driver
- `url` -> đường dẫn cơ sở dữ liệu
- `dialect` -> SQL riêng của cơ sở dữ liệu
- `show_sql` -> in câu truy vấn
- `mapping` -> lớp entity

`hibernate.cfg.xml`:

```xml
<hibernate-configuration>
 <session-factory>

  <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
  <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/testdb</property>
  <property name="hibernate.connection.username">root</property>
  <property name="hibernate.connection.password">password</property>

  <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
  <property name="hibernate.hbm2ddl.auto">update</property>
  <property name="show_sql">true</property>

  <mapping class="com.example.Employee"/>
 </session-factory>
</hibernate-configuration>
```

#### Bước 4: Tạo lớp entity

- Biểu diễn bảng trong cơ sở dữ liệu
- Các annotation được dùng: `@Entity` -> đánh dấu lớp, `@Table` -> tên bảng, `@Id` -> khóa chính
- Các trường -> các cột

```java
@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private double salary;

    // Getters & Setters
}
```

#### Bước 5: Tạo lớp tiện ích Hibernate

- Dùng để tạo `SessionFactory`
- `SessionFactory` là đối tượng nặng và chỉ tạo một lần
- Cung cấp `Session` để làm việc với cơ sở dữ liệu

`HibernateUtil.java`:

```java
public class HibernateUtil {

    private static final SessionFactory factory;

    static {
        factory = new Configuration().configure().buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return factory;
    }
}
```

#### Bước 6: Chèn dữ liệu

- Cần để thử truy vấn
- Dùng transaction cho các thao tác với cơ sở dữ liệu
- Các bước: mở session -> bắt đầu transaction -> lưu đối tượng -> commit

```java
Session session = HibernateUtil.getSessionFactory().openSession();
Transaction tx = session.beginTransaction();

Employee e1 = new Employee();
e1.setName("Priya");
e1.setSalary(50000);

Employee e2 = new Employee();
e2.setName("Rahul");
e2.setSalary(70000);

session.save(e1);
session.save(e2);

tx.commit();
session.close();
```

*Ghi chú của người dịch: `session.save()` đã deprecated ở Hibernate 6 (dùng `persist()`). Các đoạn code ở Bước 4–7 bỏ qua phần `package`/`import` và getter/setter.*

#### Bước 7: Thực thi truy vấn SQL thuần

- SQL thuần = truy vấn trực tiếp tới cơ sở dữ liệu
- Phương thức dùng: `createNativeQuery()`
- Hỗ trợ: tham số (`:salary`) và ánh xạ vào entity

`NativeQueryExample.java`:

```java
Session session = HibernateUtil.getSessionFactory().openSession();

String sql = "SELECT * FROM employee WHERE salary > :salary";

NativeQuery<Employee> query =
        session.createNativeQuery(sql, Employee.class);

query.setParameter("salary", 60000);

List<Employee> list = query.getResultList();

for (Employee emp : list) {
    System.out.println(emp.getId() + " " +
                       emp.getName() + " " +
                       emp.getSalary());
}

session.close();
```

#### Bước 8: Kết quả

- Lọc bản ghi theo điều kiện
- Chỉ trả về các dòng khớp

```
2 Rahul 70000.0
```
