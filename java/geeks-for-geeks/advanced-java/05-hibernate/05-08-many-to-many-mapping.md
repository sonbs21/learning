# Hibernate – Ánh xạ nhiều-nhiều

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-many-to-many-mapping/

Quan hệ nhiều-nhiều xảy ra khi nhiều bản ghi ở một bảng gắn với nhiều bản ghi ở bảng khác. Ví dụ:

- Một nhân viên có thể có nhiều kỹ năng.
- Một kỹ năng có thể thuộc về nhiều nhân viên.

Để biểu diễn tình huống này, ta dùng ba bảng:

1. `geekEmployeeData`: lưu thông tin nhân viên.
2. `SkillsetData`: lưu thông tin kỹ năng.
3. `geekEmployeeSkill`: bảng nối (join table) ánh xạ nhân viên với các kỹ năng của họ bằng khóa ngoại.

*Ghi chú của người dịch (áp dụng cho cả bài): khác với các bài trước, bài này dùng **file ánh xạ XML** (`.hbm.xml`) và **Criteria API cũ** của Hibernate (`session.createCriteria`, `Restrictions`). Criteria API cũ đã deprecated từ Hibernate 5.2 và bị gỡ ở Hibernate 6; `session.save()` cũng đã deprecated. Code chỉ chạy được với Hibernate 5.x. Cách làm bằng annotation `@ManyToMany` có ở bài [Các kiểu ánh xạ](05-05-types-of-mapping.md), còn Criteria API kiểu JPA có ở bài [Criteria Queries](05-11-criteria-queries.md).*

### Cài đặt từng bước

#### Bước 1. Tạo các bảng trong cơ sở dữ liệu

```sql
-- Employee table
create table geeksforgeeks.geekEmployeeData (
   id INT NOT NULL auto_increment,
   first_name VARCHAR(20) default NULL,
   last_name  VARCHAR(20) default NULL,
   salary     INT  default NULL,
   PRIMARY KEY (id)
);

-- Skills table
create table geeksforgeeks.SkillsetData (
   id INT NOT NULL auto_increment,
   skillName VARCHAR(30) default NULL,
   PRIMARY KEY (id)
);

-- Junction table for Many-to-Many mapping
create table geekEmployeeSkill (
   geekEmpId INT NOT NULL,
   skillId INT NOT NULL,
   PRIMARY KEY (geekEmpId,skillId)
);
```

*Ghi chú của người dịch: bảng nối `geekEmployeeSkill` không khai báo khóa ngoại tới hai bảng kia, dù phần mô tả nói là "dùng khóa ngoại"; cơ sở dữ liệu sẽ không kiểm tra tính toàn vẹn của các id.*

#### Bước 2. Tạo các lớp POJO

- Ở bước này, ta tạo các lớp tương ứng với các bảng lưu nhân viên, kỹ năng (bảng quan hệ đã tạo ở Bước 1).
- Bảng `geekEmployeeSkill` đóng vai trò bảng nối để duy trì ánh xạ nhiều-nhiều.

**2.1 `GeekEmployeeData.java`:** cần cho các thao tác CRUD trên dữ liệu bảng `geekEmployeeData`.

```java
import java.util.Set;

public class GeekEmployeeData {
    private int id;
    private String firstName;
    private String lastName;
    private int salary;

    // Many-to-Many: employee can have multiple skills
    private Set skillSets;

    public GeekEmployeeData() {}
    public GeekEmployeeData(String firstName, String lastName, int salary) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public int getSalary() { return salary; }
    public void setSalary(int salary) { this.salary = salary; }
    public Set getSkillSets() { return skillSets; }
    public void setSkillSets(Set skillSets) { this.skillSets = skillSets; }
}
```

**Giải thích:**

- Lớp này biểu diễn bảng `geekEmployeeData` và lưu thông tin cơ bản của nhân viên.
- `Set<SkillsetData>` mô hình hóa quan hệ nhiều-nhiều với kỹ năng.

*Ghi chú của người dịch: code thực tế dùng `Set` kiểu thô (raw type), không phải `Set<SkillsetData>` như phần giải thích; nên khai báo `Set<SkillsetData>` để tránh phải ép kiểu khi duyệt.*

**2.2 `SkillsetData.java`:** cần cho các thao tác CRUD trên dữ liệu bảng `SkillsetData`.

```java
public class SkillsetData {
    private int id;
    private String skillName;

    public SkillsetData() {}

    public SkillsetData(String skillName)
    {
        this.skillName = skillName;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getSkillName() { return skillName; }

    public void setSkillName(String skillName)
    {
        this.skillName = skillName;
    }

    public boolean equals(Object obj)
    { 
        // This method is definitely required in order to check whether any two elements/objects are equal
        if (obj == null)
            return false;
        if (!this.getClass().equals(obj.getClass()))
            return false;

        SkillsetData obj2 = (SkillsetData)obj;
        if ((this.id == obj2.getId())
            && (this.skillName.equals(
                obj2.getSkillName()))) {
            return true;
        }
        return false;
    }
    // collections calculate the hash value for a given key using the hashCode() method.
    public int hashCode()
    { 
      
        // This method is definitely required in order to check whether any two elements/objects are equal
        int tmp = 0;
        tmp = (id + skillName).hashCode();
        return tmp;
    }
}
```

**Giải thích:**

- Biểu diễn bảng `SkillsetData` và chứa thông tin kỹ năng.
- `equals()` và `hashCode()` đảm bảo các collection `Set` quản lý đúng phần tử trùng lặp.

*Ghi chú của người dịch: `hashCode()` dựa trên `id`, mà `id` thay đổi (từ 0 sang giá trị do cơ sở dữ liệu sinh) sau khi lưu. Phần tử đã nằm trong `HashSet` mà đổi hash thì `Set` không còn tìm thấy nó (`contains`, `remove` sai). Với entity, nên dựa `equals`/`hashCode` trên khóa tự nhiên (ví dụ `skillName`) hoặc dùng hash cố định.*

*Hai lớp không có dòng `package`, trong khi file ánh xạ tham chiếu `com.geeksforgeeks.GeekEmployeeData` và `com.geeksforgeeks.SkillsetData`; cần thêm `package com.geeksforgeeks;`.*

#### Bước 3. File ánh xạ Hibernate

Trong quan hệ nhiều-nhiều, Hibernate dùng một file ánh xạ để định nghĩa quan hệ giữa các entity. Phần tử `<set>` chỉ định quan hệ và cách các đối tượng liên quan được lưu trữ.

`geekEmployeeData.hbm.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE hibernate-mapping PUBLIC
"-//Hibernate/Hibernate Mapping DTD//EN"
"http://hibernate.org/dtd/hibernate-mapping-3.0.dtd">

<hibernate-mapping>
  
  <!-- Employee mapping -->
  <class name="com.geeksforgeeks.GeekEmployeeData" table="geekEmployeeData">
      <id name="id" type="int" column="id">
         <generator class="native"/>
      </id>
      
      <set name="skillSets" cascade="save-update" table="geekEmployeeSkill">
         <key column="geekEmpId"/>
         <many-to-many column="skillId" class="com.geeksforgeeks.SkillsetData"/>
      </set>
      
      <property name="firstName" column="first_name" type="string"/>
      <property name="lastName" column="last_name" type="string"/>
      <property name="salary" column="salary" type="int"/>
  </class>
  
  <!-- Skill mapping -->
  <class name="com.geeksforgeeks.SkillsetData" table="SkillsetData">
      <id name="id" type="int" column="id">
         <generator class="native"/>
      </id>
      <property name="skillName" column="skillName" type="string"/>
  </class>
</hibernate-mapping>
```

**Giải thích:**

- Ánh xạ các lớp Java tới bảng trong cơ sở dữ liệu, gồm cả quan hệ nhiều-nhiều.
- Các phần tử `<set>` và `<many-to-many>` định nghĩa cách kỹ năng gắn với nhân viên.

#### Bước 4. File cấu hình Hibernate

`hibernate.cfg.xml`:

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
        <!-- Change your appropriate password here -->
        <property name="hibernate.connection.password">xxxx</property>
        <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
        <property name="show_sql">true</property>
        <property name="format_sql">true</property>
        <property name="hbm2ddl.auto">update </property>
        <mapping resource="geekEmployeeData.hbm.xml" />
    </session-factory>
</hibernate-configuration>
```

**Giải thích:**

- Cấu hình kết nối cơ sở dữ liệu, dialect Hibernate và các tài nguyên ánh xạ.
- `hbm2ddl.auto=update` đảm bảo schema được tự cập nhật khi ứng dụng chạy.

#### Bước 5. Lớp cài đặt

`GeekEmployeeManytoManyExample.java`:

```java
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.hibernate.*;

public class GeekEmployeeManytoManyExample {
    private static SessionFactory factory;

    public static void main(String[] args) {
        try {
            factory = new Configuration().configure().buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Failed to create sessionFactory object." + ex);
            throw new ExceptionInInitializerError(ex);
        }

        GeekEmployeeManytoManyExample app = new GeekEmployeeManytoManyExample();

        HashSet skillSets = new HashSet();
        skillSets.add(new SkillsetData("Java"));
        skillSets.add(new SkillsetData("Python"));
        skillSets.add(new SkillsetData("R Programming"));

        HashSet databaseSkillSets = new HashSet();
        databaseSkillSets.add(new SkillsetData("MySQL"));
        databaseSkillSets.add(new SkillsetData("SQL Server"));
        databaseSkillSets.add(new SkillsetData("MongoDB"));

        app.addEmployee("GeekA", "GeekA", 100000, skillSets);
        app.addEmployee("GeekB", "GeekB", 50000, databaseSkillSets);
        app.addEmployee("GeekC", "GeekC", 50000, skillSets);

        app.listGeekEmployeeData();
    }

    public Integer addEmployee(String fname, String lname, int salary, Set skillSets) {
        Session session = factory.openSession();
        Transaction tx = null;
        Integer employeeID = null;
        try {
            tx = session.beginTransaction();
            GeekEmployeeData employee = new GeekEmployeeData(fname, lname, salary);
            employee.setSkillSets(skillSets);
            employeeID = (Integer) session.save(employee);
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
        return employeeID;
    }

    public void listGeekEmployeeData() {
        Session session = factory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Criteria criteria = session.createCriteria(GeekEmployeeData.class);
            List employees = criteria.list();

            for (Iterator iterator = employees.iterator(); iterator.hasNext();) {
                GeekEmployeeData emp = (GeekEmployeeData) iterator.next();
                System.out.print("First Name: " + emp.getFirstName());
                System.out.print(" Last Name: " + emp.getLastName());
                System.out.println(" Salary: " + emp.getSalary());

                Set skillSets = emp.getSkillSets();
                for (Iterator it = skillSets.iterator(); it.hasNext();) {
                    SkillsetData skill = (SkillsetData) it.next();
                    System.out.println("SkillName: " + skill.getSkillName());
                }
            }
            tx.commit();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
```

**Giải thích:**

- Cài đặt việc thêm nhân viên kèm nhiều kỹ năng và liệt kê họ bằng Hibernate.
- Minh họa việc lấy các entity liên quan trong quan hệ nhiều-nhiều một cách dễ dàng bằng Hibernate criteria query.

*Ghi chú của người dịch: `import org.hibernate.*;` không bao gồm `org.hibernate.cfg.Configuration`, nên cần thêm `import org.hibernate.cfg.Configuration;`. Tập `skillSets` được dùng cho cả GeekA và GeekC, nhờ vậy hai nhân viên dùng chung ba kỹ năng Java/Python/R; đây chính là điểm thể hiện quan hệ nhiều-nhiều.*

#### Chạy và kiểm tra

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215132853/insertdata-300x182.png)

Đồng thời kiểm tra giá trị trong các bảng:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215133240/dbdata-300x200.png)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215133624/geekemployeeskill-300x159.png)

*Dữ liệu bảng geekemployeeskill*

Hãy liệt kê các bản ghi bằng Hibernate criteria query.

Phương thức sau lấy mọi nhân viên kèm các kỹ năng liên quan của họ.

```java
public void listGeekEmployeeData() {
    Session session = factory.openSession();
    Transaction tx = null;

    try {
        tx = session.beginTransaction();

        // Create criteria for GeekEmployeeData
        Criteria geekEmployeeCriteria = session.createCriteria(GeekEmployeeData.class);
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator = geekEmployeeList.iterator(); iterator.hasNext();) {
            GeekEmployeeData employeeData = (GeekEmployeeData) iterator.next();
            System.out.print("First Name: " + employeeData.getFirstName());
            System.out.print("  Last Name: " + employeeData.getLastName());
            System.out.println("  Salary: " + employeeData.getSalary());

            // Iterate over skill sets
            Set skillSets = employeeData.getSkillSets();
            for (Iterator it = skillSets.iterator(); it.hasNext();) {
                SkillsetData skill = (SkillsetData) it.next();
                System.out.println("SkillName: " + skill.getSkillName());
            }
        }

        tx.commit();
    } catch (HibernateException e) {
        if (tx != null) tx.rollback();
        e.printStackTrace();
    } finally {
        session.close();
    }
}
```

**Cách dùng:**

```java
/* List down all the employees by using Hibernate criteria */
geekEmployeeObject.listGeekEmployeeData();
```

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215145335/datadisplay-300x202.png)

#### Lọc bản ghi nhân viên

Bạn có thể lọc nhân viên theo nhiều tiêu chí, ví dụ lương lớn hơn 50.000 và tên bắt đầu bằng 'Geek'.

```java
public void listGeekEmployeesByNameAndSalaryCriteria() {
    Session session = factory.openSession();
    Transaction tx = null;

    try {
        tx = session.beginTransaction();

        // Create criteria for GeekEmployeeData
        Criteria geekEmployeeCriteria = session.createCriteria(GeekEmployeeData.class);

        // Define restrictions
        Criterion salaryExpectation = Restrictions.gt("salary", 50000);
        Criterion nameExpectation = Restrictions.ilike("firstName", "Geek%");

        // Combine restrictions with AND
        LogicalExpression logicalAndExpression = Restrictions.and(salaryExpectation, nameExpectation);
        geekEmployeeCriteria.add(logicalAndExpression);

        // Fetch list
        List geekEmployeeList = geekEmployeeCriteria.list();

        for (Iterator iterator = geekEmployeeList.iterator(); iterator.hasNext();) {
            GeekEmployeeData employeeData = (GeekEmployeeData) iterator.next();
            System.out.print("First Name: " + employeeData.getFirstName());
            System.out.print("  Last Name: " + employeeData.getLastName());
            System.out.println("  Salary: " + employeeData.getSalary());

            // Iterate over skill sets
            Set skillSets = employeeData.getSkillSets();
            for (Iterator it = skillSets.iterator(); it.hasNext();) {
                SkillsetData skill = (SkillsetData) it.next();
                System.out.println("SkillName: " + skill.getSkillName());
            }
        }

        tx.commit();
    } catch (HibernateException e) {
        if (tx != null) tx.rollback();
        e.printStackTrace();
    } finally {
        session.close();
    }
}
```

*Ghi chú của người dịch: `Criterion`, `Restrictions` và `LogicalExpression` nằm trong package `org.hibernate.criterion`, cần import riêng.*

**Giải thích:**

- Minh họa việc lọc nhân viên theo nhiều điều kiện (`salary > 50000 AND firstName LIKE 'Geek%'`).
- Cho thấy criteria query của Hibernate đơn giản hóa các phép JOIN SQL phức tạp trong quan hệ nhiều-nhiều.

**Cách dùng:**

```java
// Let us add filter data by using Restrictions
geekEmployeeObject.listGeekEmployeesByNameAndSalaryCriteria();
```

![](https://media.geeksforgeeks.org/wp-content/uploads/20220215145404/hibernatecriteria-300x201.png)

**Video giải thích (bài gốc):** [video1.mp4](https://media.geeksforgeeks.org/wp-content/uploads/20220215171105/video1.mp4), [video2.mp4](https://media.geeksforgeeks.org/wp-content/uploads/20220215171640/video2.mp4)
