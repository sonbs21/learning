# Hibernate – Annotation

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-annotations/

Annotation trong Java cung cấp thêm metadata cho lớp và phương thức. Trong [Hibernate](05-01-introduction-to-hibernate.md), annotation được dùng thay cho các file ánh xạ XML, giúp việc ánh xạ lớp POJO vào bảng cơ sở dữ liệu dễ hơn và cho phép tập trung vào Java thay vì SQL.

- Cung cấp thêm thông tin về lớp và cấu trúc cơ sở dữ liệu.
- Loại bỏ nhu cầu dùng các file ánh xạ XML phức tạp.
- Ánh xạ trực tiếp lớp POJO vào bảng cơ sở dữ liệu bằng annotation.

### Thiết lập project Hibernate dùng annotation

Nên dùng project Maven cho Hibernate vì khi đó chỉ cần chép dependency từ Maven repository chính thức vào `pom.xml`.

#### Bước 1: Tạo project Maven (Eclipse)

- Mở Eclipse -> **File -> New -> Maven Project**
- Bấm **Next** -> nhập tên project -> **Finish**

![](https://media.geeksforgeeks.org/wp-content/uploads/20221226232829/Maven.jpg)

Bấm Next, đặt tên project và bấm Finish.

#### Bước 2: Thêm dependency

Sau khi tạo project Maven, mặc định bạn có file `pom.xml`, là file khai báo dependency. POM là viết tắt của Project Object Model, cho phép thêm hoặc bớt dependency ở một chỗ duy nhất.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221226235128/POMXMl.jpg)

Cấu trúc project và `pom.xml` sẽ như trên. Bây giờ thêm dependency Hibernate và MySQL để dùng annotation tạo bảng và dùng HQL (Hibernate Query Language).

File `pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.spring.hibernate</groupId>
  <artifactId>Spring-Hibernate</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>

  <name>Spring-Hibernate</name>
  <url>http://maven.apache.org</url>

  <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <dependency>
      <groupId>junit</groupId>
      <artifactId>junit</artifactId>
      <version>3.8.1</version>
      <scope>test</scope>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/org.hibernate/hibernate-core -->
    <dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>5.6.14.Final</version>
    </dependency>
    
    <!-- https://mvnrepository.com/artifact/com.mysql/mysql-connector-j -->
    <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.31</version>
    </dependency>
  </dependencies>
</project>
```

Hãy đảm bảo bạn đã thêm dependency và file trông giống như trên.

*Ghi chú của người dịch: bài này dùng Hibernate 5.6 với các annotation `javax.persistence.*`. Từ Hibernate 6 (và Spring Boot 3), package đổi thành `jakarta.persistence.*` và groupId của Hibernate đổi thành `org.hibernate.orm`, như ở bài [Giới thiệu Hibernate](05-01-introduction-to-hibernate.md). `junit 3.8.1` là phiên bản rất cũ do archetype Maven mặc định sinh ra.*

#### Bước 3: Thêm file `hibernate.cfg.xml`

Ta dùng file `hibernate.cfg.xml` để cung cấp mọi tham số liên quan tới cơ sở dữ liệu như username, password, localhost, … Hãy đặt `hibernate.cfg.xml` trong thư mục resources.

`hibernate.cfg.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<!DOCTYPE hibernate-configuration PUBLIC
    "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
    "http://hibernate.org/dtd/hibernate-configuration-3.0.dtd">
<hibernate-configuration>
    <session-factory>
        <property name="connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="connection.url">jdbc:mysql://localhost:3306/hibernatedemo</property>
        <property name="connection.username">root</property>
        <property name="connection.password">your password</property>
         <!-- We use dialect to provide information about which
            database we are using, we are using mysql -->
        <property name="dialect">org.hibernate.dialect.MySQLDialect</property>
         <!-- This property enables us to update the
               table everytime the program runs-->
        <property name="hbm2ddl.auto">update</property>
        <property name="show_sql">true</property>
        <property name="hibernate.format_sql">true</property>
        
         <!-- List of XML mapping files -->
          <!-- path of a mapping file, for us its our
             Student class and Address class which is a POJO -->
        <mapping class="com.spring.hibernate.Student"></mapping>
        <mapping class="com.spring.hibernate.Address"></mapping>

    </session-factory>
</hibernate-configuration>
```

#### Bước 4: Thêm các lớp POJO và lớp main

Dưới đây là một số annotation dùng trong POJO dành riêng cho Hibernate:

| Annotation | Công dụng |
|---|---|
| `@Entity` | Khai báo một lớp POJO là entity của cơ sở dữ liệu |
| `@Table` | Chỉ định thông tin bảng (tên, schema, ràng buộc) |
| `@Id` | Đánh dấu trường khóa chính |
| `@GeneratedValue` | Tự sinh giá trị khóa chính |
| `@Column` | Ánh xạ trường của lớp tới cột của bảng (tên, độ dài, unique, nullable) |
| `@Transient` | Bỏ qua trường (không lưu vào cơ sở dữ liệu) |
| `@Temporal` | Định dạng giá trị ngày/giờ |
| `@Lob` | Dùng cho đối tượng lớn (BLOB/CLOB) |
| `@OrderBy` | Sắp xếp dữ liệu (giống `ORDER BY` trong SQL) |

Đây là những annotation thường dùng nhất khi làm việc với Hibernate.

*Ghi chú của người dịch: `@Temporal` chỉ cần cho `java.util.Date`/`Calendar`; với các kiểu `java.time` (`LocalDate`, `LocalDateTime`…) thì không cần, và từ Jakarta Persistence 3.2 `@Temporal` đã deprecated. `@OrderBy` không sắp xếp kết quả truy vấn nói chung mà đặt thứ tự cho phần tử của một collection quan hệ (ví dụ `@OneToMany`).*

`Student.java` (lớp POJO):

```java
package com.spring.hibernate;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

// Entity is declare to make this class an object for the
// database
@Entity

// By default hibernate will name the table Student as class
// name but @Table annotation override it to student
@Table(name="student")
public class Student {
    
    @Id
    private int id;
    private String firstName;
    private String city;
    
    public Student() {
        super();
        
    }

    public Student(int id, String firstName, String city) {
        super();
        this.id = id;
        this.firstName = firstName;
        this.city = city;
    }

       //   Basic getters and setters to set and get values

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "Student [id=" + id + ", firstName=" + firstName + ", city=" + city + "]";
    }

    
}
```

`Address.java` (lớp POJO):

```java
package com.spring.hibernate;

import java.util.Arrays;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

@Entity
@Table(name="address")
public class Address {
    // @id make address_id as a primary key and @GeneratedValue
    // auto increment
    @Id
    @GeneratedValue
    @Column(name="address_id")
    private int addid;
  
    // This will override and make column length 50 in
    // place of street
    @Column(length=50)
    private String street;
  
      // This will override and make column name City in
    // place of City
      @Column(name="city")
    private String city;
  
    private boolean isOpen;
  
       // This will not create column name x in database
       @Transient
    private double x;
       
      // This will override and make column name date with specific Date format
    @Temporal(TemporalType.DATE)
    private Date date;
    
       //Lob to tell hibernate that image’s a large object and is not a simple object
    @Lob
    private byte[] images;
    
    public Address(int addid, String street, String city, boolean isOpen, double x, Date date, byte[] images) {
        super();
        this.addid = addid;
        this.street = street;
        this.city = city;
        this.isOpen = isOpen;
        this.x = x;
        this.date = date;
        this.images = images;
    }
    public Address() {
        super();
        // TODO Auto-generated constructor stub
    }
    
    public int getAddid() {
        return addid;
    }
    public void setAddid(int addid) {
        this.addid = addid;
    }
    public String getStreet() {
        return street;
    }
    public void setStreet(String street) {
        this.street = street;
    }
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public boolean isOpen() {
        return isOpen;
    }
    public void setOpen(boolean isOpen) {
        this.isOpen = isOpen;
    }
    public double getX() {
        return x;
    }
    public void setX(double x) {
        this.x = x;
    }
    public Date getDate() {
        return date;
    }
    public void setDate(Date date) {
        this.date = date;
    }
    public byte[] getImages() {
        return images;
    }
    public void setImages(byte[] images) {
        this.images = images;
    }
    @Override
    public String toString() {
        return "Address [addid=" + addid + ", street=" + street + ", city=" + city + ", isOpen=" + isOpen + ", x=" + x
                + ", date=" + date + ", images=" + Arrays.toString(images) + "]";
    }

}
```

*Ghi chú của người dịch: chú thích "make column name City in place of City" trong code không có nghĩa; `@Column(name="city")` chỉ đặt tên cột là `city`, trùng với tên mặc định.*

`Main.java` (lớp main):

```java
package com.spring.hibernate;

import java.util.Date;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App 
{
    public static void main( String[] args )
    {
        System.out.println( "Project Started" );
       
        // We use sessionfactory to build a session for
        // database and hibernate
        SessionFactory factory = new Configuration().configure().buildSessionFactory();
         
        //creating object of student
        Student student= new Student(102,"xyz","pune");
        System.out.println(student);
         
        
        //creating object of class
        
        Address address= new  Address();
        address.setStreet("JBRoad");
        address.setCity("Pune");
        address.setDate(new Date());
        address.setX(34.8);
        address.setOpen(true);
        
        
       // opening a session
       Session session = factory.openSession();
       // Transaction is a java object used to give the
       // instructions to database
       Transaction tx=session.beginTransaction();
         // we use save to provide the object to push in
       // database table
       session.save(student);
       session.save(address);
       // commit is a transaction function used to push
       // some changes to database with reference to hql
       // query
       tx.commit();
       session.close();
    }
}
```

*Ghi chú của người dịch: lớp có tên `App` nên file phải là `App.java`, không phải `Main.java`. `session.save()` đã deprecated từ Hibernate 6 (dùng `persist()`), và `SessionFactory` không bao giờ được đóng, nên chương trình có thể không tự kết thúc do pool kết nối vẫn mở. Vì `Student` dùng id gán tay (102), chạy lần thứ hai sẽ lỗi trùng khóa chính.*

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20221226234243/Student.jpg)

![](https://media.geeksforgeeks.org/wp-content/uploads/20221226234233/Address.jpg)
