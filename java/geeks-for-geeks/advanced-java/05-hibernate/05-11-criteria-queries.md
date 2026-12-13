# Hibernate – Criteria Query

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-criteria-queries/

[Hibernate](05-01-introduction-to-hibernate.md) là một framework cung cấp một tầng trừu tượng, nghĩa là lập trình viên không phải lo về phần cài đặt bên dưới. Criteria Query của Hibernate cung cấp một cách lập trình để tạo truy vấn cơ sở dữ liệu mà không phải viết SQL. Chúng dùng đối tượng và phương thức để dựng truy vấn một cách động, giúp linh hoạt và an toàn kiểu (type-safe). Criteria API hữu ích khi điều kiện truy vấn không cố định và cần được dựng lúc chạy.

- Loại bỏ nhu cầu viết truy vấn SQL hay HQL
- Dễ đọc hơn và an toàn kiểu hơn
- Hỗ trợ tạo truy vấn động khi điều kiện không cố định lúc chạy

![](https://media.geeksforgeeks.org/wp-content/uploads/20220225110254/HibernateCriteriaQueries.jpg)

*Ghi chú của người dịch (đọc trước): bài này trộn **hai** API khác nhau:*

- *Bước 7 dùng **JPA Criteria API** (`CriteriaBuilder`, `CriteriaQuery`, `Root`): API chuẩn, dùng được với Hibernate 6 và là cách nên dùng hiện nay. Chỉ API này mới thật sự an toàn kiểu khi đi kèm metamodel.*
- *Phần còn lại (từ Bước 9 trở đi) dùng **Criteria API cũ của Hibernate** (`session.createCriteria`, `Restrictions`, `Projections`, `Order`), vốn dùng tên thuộc tính dạng chuỗi nên **không** an toàn kiểu. API này đã deprecated từ Hibernate 5.2 và **bị gỡ ở Hibernate 6**, nên các ví dụ đó chỉ chạy với Hibernate 5.x.*

### Các bước cài đặt Criteria Query trong Hibernate

#### Bước 1: Tạo cơ sở dữ liệu và bảng

- Tạo cơ sở dữ liệu: `geeksforgeeks`
- Tạo bảng: `geekEmployee`

Hãy lấy một bảng mẫu trong MySQL để tiếp tục.

```sql
create table geeksforgeeks.geekEmployee (
   id INT NOT NULL auto_increment,
   firstName VARCHAR(20),
   lastName VARCHAR(20),
   salary INT,
   PRIMARY KEY (id)
);
```

#### Bước 2: Tạo lớp POJO

- Tạo một lớp Java đơn giản
- Các trường khớp với cột của bảng

`GeekEmployee.java`:

```java
public class GeekEmployee {

    // Class data members
    private int id;
    private String firstName;
    private String lastName;
    private int salary;

    // All the four attributes must match with geekEmployee
    // table and datatypes also should match

    // Constructor
    public GeekEmployee() {}

    // Constructor
    public GeekEmployee(String firstName, String lastName,
                        int salary)
    {

        // This keyword refers to current instance itself
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
    }

    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName)
    {
        this.lastName = lastName;
    }
    public int getSalary() { return salary; }
    public void setSalary(int salary)
    {
        this.salary = salary;
    }
}
```

#### Bước 3: Tạo file ánh xạ

- Ánh xạ lớp POJO tới bảng cơ sở dữ liệu

Các cấu hình chính:

- `<class>` -> ánh xạ lớp tới bảng
- `<id>` -> khóa chính
- `<property>` -> ánh xạ cột

```xml
<?xml version = "1.0" encoding = "utf-8"?>
<!DOCTYPE hibernate-mapping PUBLIC 
"-//Hibernate/Hibernate Mapping DTD//EN"
"http://hibernate.org/dtd/hibernate-mapping-3.0.dtd">
<hibernate-mapping>
  <!-- This is the place where GeekEmployee POJO class  and geekEmployee table mapping -->
   <class name = "com.geeksforgeeks.GeekEmployee" table = "geekEmployee">      
      <meta attribute = "class-description">
         This class contains the geekEmployee detail. This is optional
      </meta>
      
      <id name = "id" type = "int" column = "id">
         <generator class="native"/>
      </id>
      
      <property name = "firstName" column = "first_name" type = "string"/>
      <property name = "lastName" column = "last_name" type = "string"/>
      <property name = "salary" column = "salary" type = "int"/>
      
   </class>
</hibernate-mapping>
```

*Ghi chú của người dịch: file ánh xạ dùng cột `first_name`/`last_name`, còn bảng ở Bước 1 có cột `firstName`/`lastName`. Với `hbm2ddl.auto=update`, Hibernate sẽ thêm hai cột mới `first_name`, `last_name` vào bảng thay vì dùng hai cột có sẵn. Lớp `GeekEmployee` cũng không có `package com.geeksforgeeks;` như file ánh xạ yêu cầu.*

#### Bước 4: Cấu hình Hibernate (`hibernate.cfg.xml`)

- Thêm thông tin cơ sở dữ liệu: driver class, URL, username và password
- Đặt: dialect -> MySQL, `show_sql = true` (để hiển thị truy vấn), `hbm2ddl.auto = update`
- Thêm file ánh xạ: `<mapping resource="geekEmployee.hbm.xml"/>`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE hibernate-configuration PUBLIC
"-//Hibernate/Hibernate Configuration DTD 3.0//EN"
"http://hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>
    <session-factory>
        <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/geeksforgeeks</property>
        <property name="hibernate.connection.username">root</property>
        <property name="hibernate.connection.password">XXX</property>
        <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
        <property name="show_sql">true</property><!-- For criteria query to display , always make it as true -->
        <property name="format_sql">true</property>
        <property name="hbm2ddl.auto">update </property>
        <!-- We need to specify which hbm file we are going to use here -->
        <mapping resource="geekEmployee.hbm.xml" />
    </session-factory>
</hibernate-configuration>
```

#### Bước 5: Tạo lớp tiện ích Hibernate

- Tạo `SessionFactory` từ cấu hình
- Dùng để mở session

#### Bước 6: Chèn dữ liệu mẫu

- Mở session
- Bắt đầu transaction
- Lưu vài đối tượng `GeekEmployee`
- Commit transaction

*Ghi chú của người dịch: Bước 5 và 6 không có code riêng; phần cài đặt tương ứng nằm trong lớp ở Bước 9 (`main` và `addEmployee`).*

#### Bước 7: Tạo Criteria Query

- Dùng `Criteria` API để lấy dữ liệu

```java
Session session = sessionFactory.openSession();

// Create CriteriaBuilder
CriteriaBuilder cb = session.getCriteriaBuilder();

// Create CriteriaQuery
CriteriaQuery<GeekEmployee> cq = cb.createQuery(GeekEmployee.class);

// Define the root entity
Root<GeekEmployee> root = cq.from(GeekEmployee.class);

// Select all records
cq.select(root);

// Execute the query
List<GeekEmployee> list = session.createQuery(cq).getResultList();

// Display the results
for (GeekEmployee emp : list) {
    System.out.println(emp.getFirstName() + " " + emp.getSalary());
}

session.close();
```

#### Bước 8: Chạy chương trình

- Chạy chương trình
- Hibernate tự sinh SQL

#### Bước 9: Kiểm tra kết quả

- Dữ liệu hiển thị trên console
- Các câu SQL được hiển thị (vì `show_sql = true`)

```java
public class GeekEmployeeCriteriaExample {
    private static SessionFactory sessionFactory;

    public static void main(String[] args)
    {
        //
        try {
            sessionFactory = new Configuration()
                                 .configure()
                                 .buildSessionFactory();
        }
        catch (Throwable ex) {
            System.err.println(
                "Failed to create sessionFactory object."
                + ex);
            throw new ExceptionInInitializerError(ex);
        }

        GeekEmployeeCriteriaExample
            geekEmployeeCriteriaObject
            = new GeekEmployeeCriteriaExample();

        /* As a sample let us add some 10 records so that we
         * can see criteria example */
        Integer empID1
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekA", "GeekA", 1000);
        Integer empID2
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekB", "GeekB", 5000);
        Integer empID3
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekC", "GeekC", 10000);
        Integer empID4
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekD", "GeekD", 20000);
        Integer empID5
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekE", "GeekE", 25000);

        Integer empID6
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekF", "GeekF", 30000);
        Integer empID7
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekG", "GeekG", 40000);
        Integer empID8
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekH", "GeekH", 50000);
        Integer empID9
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekI", "GeekI", 35000);
        Integer empID10
            = geekEmployeeCriteriaObject.addEmployee(
                "GeekJ", "GeekJ", 85000);
        * /

            System.out.println(
                "Listing the data via criteria");
        System.out.println("-----------------------------");
        geekEmployeeCriteriaObject
            .listGeekEmployeesByCriteria();
    }

    // This method  List the geekEmployee data whose salary
    // greater than 50000
    public void listGeekEmployeesByCriteria()
    {
        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();
            // This will simply return every object that
            // corresponds to the GeekEmployee class.
            Criteria geekEmployeeCriteria
                = session.createCriteria(
                    GeekEmployee.class);
            // As a list we can collect them and can iterate
            List geekEmployeeList
                = geekEmployeeCriteria.list();
            for (Iterator iterator
                 = geekEmployeeList.iterator();
                 iterator.hasNext();) {
                GeekEmployee employee
                    = (GeekEmployee)iterator.next();
                System.out.print("First Name: "
                                 + employee.getFirstName());
                System.out.print("  Last Name: "
                                 + employee.getLastName());
                System.out.println("  Salary: "
                                   + employee.getSalary());
            }
            tx.commit();
        }
        catch (HibernateException e) {
            if (tx != null)
                tx.rollback();
            e.printStackTrace();
        }
        finally {
            session.close();
        }
    }
    /* Method to CREATE an employee in the database */
    public Integer addEmployee(String fname, String lname,
                               int salary)
    {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        Integer employeeID = null;

        try {
            tx = session.beginTransaction();
            GeekEmployee employee
                = new GeekEmployee(fname, lname, salary);
            employeeID = (Integer)session.save(employee);
            tx.commit();
        }
        catch (HibernateException e) {
            if (tx != null)
                tx.rollback();
            e.printStackTrace();
        }
        finally {
            session.close();
        }
        return employeeID;
    }
}
```

*Ghi chú của người dịch: dòng `* /` trước `System.out.println("Listing the data via criteria")` là phần còn sót của một khối chú thích (có lẽ ban đầu là `/* ... */` bao quanh phần chèn dữ liệu); để nguyên như vậy thì code **không biên dịch được**, cần xóa dòng đó. Chú thích trên `listGeekEmployeesByCriteria` nói "lương lớn hơn 50000" nhưng phương thức lấy mọi nhân viên, không lọc.*

**Kết quả:** khi chạy code trên, ta thấy kết quả trên console như sau:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211112550/insertqueryinconsole-300x195.png)

*Dữ liệu được chèn cho cả 10 bản ghi*

**Trên console:** đồng thời các bản ghi được hiển thị qua criteria.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211113054/criteriadisplay-300x174.png)

*Hiển thị dữ liệu bằng criteria*

Cùng lúc, ta cũng thấy dữ liệu đã được chèn vào bảng MySQL.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211112839/tabledata-300x166.png)

Dùng criteria, ta có thể xử lý dữ liệu theo nhiều cách khác nhau.

Để lọc dữ liệu theo lương bằng Hibernate Criteria, dùng phương thức `add()` với các restriction thay cho mệnh đề WHERE của SQL. Nó hỗ trợ các điều kiện như `>`, `<`, `=` và between.

| Toán tử | Restrictions |
|---|---|
| `>` | `Restrictions.gt` |
| `<` | `Restrictions.lt` |
| `=` | `Restrictions.eq` |
| between | `Restrictions.between` |
| Mẫu ký tự đại diện (like) | `Restrictions.like` |

**Ví dụ 2:**

```java
// List out all geekEmployees based on
// the filtering condition with salary
public void listGeekEmployeesBySalary(int salaryRange,
                                      String conditionCheck)
{

    Session session = sessionFactory.openSession();
    Transaction tx = null;

    // Try block to check for exceptions
    try {

        tx = session.beginTransaction();
        // This will simply return every object that
        // corresponds to the GeekEmployee class
        Criteria geekEmployeeCriteria
            = session.createCriteria(GeekEmployee.class);

        // Depends upon the condition check, Restrictions
        // are added
        if (conditionCheck != null) {
            if (conditionCheck.equals(">")) {
                geekEmployeeCriteria.add(
                    Restrictions.gt("salary", salaryRange));
            }
            if (conditionCheck.equals("<")) {
                geekEmployeeCriteria.add(
                    Restrictions.lt("salary", salaryRange));
            }
            if (conditionCheck.equals("=")) {
                geekEmployeeCriteria.add(
                    Restrictions.eq("salary", salaryRange));
            }
            if (conditionCheck.equalsIgnoreCase(
                    "between")) {
                geekEmployeeCriteria.add(
                    Restrictions.between("salary", 10000,
                                         30000));
            }
        }

        // As a list we can collect them and can iterate
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator
             = geekEmployeeList.iterator();
             iterator.hasNext();) {
            GeekEmployee employee
                = (GeekEmployee)iterator.next();
            System.out.print("First Name: "
                             + employee.getFirstName());
            System.out.print("  Last Name: "
                             + employee.getLastName());
            System.out.println("  Salary: "
                               + employee.getSalary());
        }

        tx.commit();
    }

    // Catch block to handle the exceptions
    catch (HibernateException e) {

        if (tx != null)
            tx.rollback();
        e.printStackTrace();
    }

    // finally block that will execute for sure
    finally {

        // Closing sessions using close() method
        session.close();
    }
}
```

*Ghi chú của người dịch: nhánh "between" bỏ qua tham số `salaryRange` và luôn lọc cố định từ 10000 tới 30000.*

Ta có thể gọi phương thức này theo nhiều cách khác nhau:

```java
System.out.println(
    "Listing the geekEmployee data whose salary greater than 50000");
System.out.println(
    "--------------------------------------------------------------------");
// Here in the place of "salary" parameter, 50000 is passed
// and in the place of "conditionCheck" , ">" is passed
geekEmployeeCriteriaObject.listGeekEmployeesBySalary(50000,
                                                     ">");
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211115742/greatersalary-300x168.png)

*salary > 50000*

```java
System.out.println("Listing the geekEmployee data whose salary lesser than 50000");
System.out.println("--------------------------------------------------------------------");
geekEmployeeCriteriaObject.listGeekEmployeesBySalary(50000,"<");
```

**Kết quả:** trên console *(bài gốc không kèm hình cho trường hợp này)*

```java
System.out.println("Listing the geekEmployee data whose salary equal to 30000");
System.out.println("----------------------------------------------------------------");
geekEmployeeCriteriaObject.listGeekEmployeesBySalary(30000,"=");
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211120935/equalsalary-300x168.png)

```java
System.out.println("Listing the geekEmployee data whose salary between 10000 and 30000");
System.out.println("-----------------------------------------------------------------------------");
geekEmployeeCriteriaObject.listGeekEmployeesBySalary(30000,"between");
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211121507/between-300x168.png)

*Với between*

Ta cũng có thể kết hợp các điều kiện bằng "And"/"Or".

**Ví dụ 3:**

```java
// Java Program to Illustrate Combining Queries
// With And/Or

public void listGeekEmployeesByNameAndSalaryCriteria()
{
    Session session = sessionFactory.openSession();
    Transaction tx = null;

    // Try block to check for exceptions
    try {

        tx = session.beginTransaction();

        // This will simply return every object that
        // corresponds to the GeekEmployee class.
        Criteria geekEmployeeCriteria
            = session.createCriteria(GeekEmployee.class);

        // Here 2 expectations are there one with salary and
        // second one is name. Both are expected to be
        // present. Let us see how to do that
        Criterion salaryExpectation
            = Restrictions.gt("salary", 40000);

        Criterion nameExpectation
            = Restrictions.ilike("firstName", "Geek%");
        // As we are combining 2 conditions and that two
        // logically And, we need to add as Restrictions.and
        // To get records matching with AND conditions we
        // need to give below way
        LogicalExpression logicalAndExpression
            = Restrictions.and(salaryExpectation,
                               nameExpectation);
        geekEmployeeCriteria.add(logicalAndExpression);

        // As a list we can collect them and can iterate
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator
             = geekEmployeeList.iterator();
             iterator.hasNext();) {
            GeekEmployee employee
                = (GeekEmployee)iterator.next();
            System.out.print("First Name: "
                             + employee.getFirstName());
            System.out.print("  Last Name: "
                             + employee.getLastName());
            System.out.println("  Salary: "
                               + employee.getSalary());
        }
        tx.commit();
    }

    // Catch block to handle exceptions
    catch (HibernateException e) {

        if (tx != null)
            tx.rollback();
        e.printStackTrace();
    }

    // Finally block which will execute for sure
    finally {

        // Closing sessions using close() method
        session.close();
    }
}
```

```java
System.out.println(
    "Listing the geekEmployee data By Name and Salary With Certain conditions");
System.out.println(
    "-----------------------------------------------------------------------------");
geekEmployeeCriteriaObject
    .listGeekEmployeesByNameAndSalaryCriteria();
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211123209/salaryandname-300x175.png)

**Ví dụ 4:**

```java
// Java Program to Illustrate Pagination Concept

// Method
public void listPaginatedResultsUsingCriteria()
{

    Session session = sessionFactory.openSession();
    Transaction tx = null;

    // Try block to check for exceptions
    try {

        tx = session.beginTransaction();

        // This will simply return every object that
        // corresponds to the GeekEmployee class.
        Criteria geekEmployeeCriteria
            = session.createCriteria(GeekEmployee.class);
        // setFirstResult-> It takes an integer and it is
        // represented as the first row in your result set,
        // starting with row 0.

        geekEmployeeCriteria.setFirstResult(1);
        // setMaxResults->fixed number maxResults of objects
        // are returned here
        geekEmployeeCriteria.setMaxResults(3);

        // As a list we can collect them and can iterate
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator
             = geekEmployeeList.iterator();
             iterator.hasNext();) {
            GeekEmployee employee
                = (GeekEmployee)iterator.next();
            System.out.print("First Name: "
                             + employee.getFirstName());
            System.out.print("  Last Name: "
                             + employee.getLastName());
            System.out.println("  Salary: "
                               + employee.getSalary());
        }

        tx.commit();
    }

    // Catch block to handle exceptions
    catch (HibernateException e) {

        if (tx != null)
            tx.rollback();
        e.printStackTrace();
    }

    // Finally block which will execute for sure
    finally {

        // Closing the connections
        // using close() methods
        session.close();
    }
}
```

```java
System.out.println("Displaying Paginated results");
System.out.println("-------------------------------");
geekEmployeeCriteriaObject.listPaginatedResultsUsingCriteria();
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211124126/pagination-300x168.png)

*Ghi chú của người dịch: phân trang không kèm `addOrder(...)` thì thứ tự các dòng không được đảm bảo, nên mỗi lần chạy có thể nhận các bản ghi khác nhau.*

**Ví dụ 5:**

```java
// Java Program to Sort Records using Criteria

// Method
public void listSortedResultsUsingCriteria()
{

    Session session = sessionFactory.openSession();
    Transaction tx = null;

    // try block to check for exceptions
    try {
        tx = session.beginTransaction();
        // This will simply return every object that
        // corresponds to the GeekEmployee class.

        Criteria geekEmployeeCriteria
            = session.createCriteria(GeekEmployee.class);
        geekEmployeeCriteria.add(
            Restrictions.gt("salary", 20000));

        // Display the results in descending order
        geekEmployeeCriteria.addOrder(Order.desc("salary"));

        // As a list we can collect them and can iterate
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator
             = geekEmployeeList.iterator();
             iterator.hasNext();) {
            GeekEmployee employee
                = (GeekEmployee)iterator.next();
            System.out.print("First Name: "
                             + employee.getFirstName());
            System.out.print("  Last Name: "
                             + employee.getLastName());
            System.out.println("  Salary: "
                               + employee.getSalary());
        }

        tx.commit();
    }

    // Catch block to handle exceptions
    catch (HibernateException e) {
        if (tx != null)
            tx.rollback();

        // Display exceptions with line numbers
        // using printStackTrace() method
        e.printStackTrace();
    }

    // Finally block
    // It will execute for sure
    finally {
        session.close();
    }
}

System.out.println("Displaying sorted results");
System.out.println("---------------------------");
geekEmployeeCriteriaObject.listSortedResultsUsingCriteria();
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211124653/descendingordersort-300x189.png)

*Danh sách dữ liệu theo thứ tự giảm dần*

Hàm tổng hợp là phần rất hữu ích khi làm báo cáo. Trong Hibernate, có thể làm việc này qua Projections.

| Phép tổng hợp | Cách làm bằng Projections của Hibernate |
|---|---|
| Lấy số dòng | `Projections.rowCount()` |
| Lấy tổng lương | `Projections.sum("salary")` |
| Lấy lương trung bình | `Projections.avg("salary")` |
| Lấy lương cao nhất | `Projections.max("salary")` |
| Lấy lương thấp nhất | `Projections.min("salary")` |

**Ví dụ 6:**

```java
// Java Program to Illustrate Aggregations

public void displayAggregatedValuesUsingCriteria()
{

    Session session = sessionFactory.openSession();
    Transaction tx = null;

    // Try block to check for exceptions
    try {

        tx = session.beginTransaction();

        // This will simply return every object that
        // corresponds to the GeekEmployee class.
        Criteria geekEmployeeCriteria
            = session.createCriteria(GeekEmployee.class);

        // Get total number of records by using rowcount
        geekEmployeeCriteria.setProjection(
            Projections.rowCount());
        List employeeRowCount = geekEmployeeCriteria.list();

        System.out.println("Total row Count: "
                           + employeeRowCount.get(0));

        // Getting sum(salary)
        geekEmployeeCriteria.setProjection(
            Projections.sum("salary"));
        List totalSalary = geekEmployeeCriteria.list();

        System.out.println("Total Salary of GeekEmployees: "
                           + totalSalary.get(0));

        // Getting average(salary)
        geekEmployeeCriteria.setProjection(
            Projections.avg("salary"));
        List averageSalary = geekEmployeeCriteria.list();
        System.out.println(
            "Average Salary of GeekEmployees: "
            + averageSalary.get(0));

        // Getting max(salary)
        geekEmployeeCriteria.setProjection(
            Projections.max("salary"));
        List maxSalary = geekEmployeeCriteria.list();
        System.out.println(
            "Maximum Salary among GeekEmployees: "
            + maxSalary.get(0));

        // Getting min(salary)
        geekEmployeeCriteria.setProjection(
            Projections.min("salary"));
        List minSalary = geekEmployeeCriteria.list();
        System.out.println(
            "Minimum salary among GeekEmployees: "
            + minSalary.get(0));

        tx.commit();
    }

    // Catch block to handle exceptions
    catch (HibernateException e) {
        if (tx != null)
            tx.rollback();

        // Printing exceptions with line number
        // using printStackTrace() method
        e.printStackTrace();
    }

    // Finally block
    finally {

        // Closing connections
        session.close();
    }
}

// Display message only
System.out.println("Displaying Aggregated results");

// Display command for better readability of output
System.out.println("--------------------------------");

geekEmployeeCriteriaObject
    .displayAggregatedValuesUsingCriteria();
```

**Kết quả:** trên console

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211125839/aggregation1-300x204.png)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220211125725/aggregation2-300x168.png)

**Video giải thích các khái niệm về criteria query (bài gốc):** [video1.mp4](https://media.geeksforgeeks.org/wp-content/uploads/20220211133317/video1.mp4)
