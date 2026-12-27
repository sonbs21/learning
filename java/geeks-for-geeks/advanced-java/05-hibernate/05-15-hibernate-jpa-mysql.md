# Ví dụ Hibernate dùng JPA và MySQL

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-example-using-jpa-and-mysql/

[Hibernate](05-16-hibernate-tutorial.md) cùng [JPA](https://www.geeksforgeeks.org/java/jpa-introduction/) đơn giản hóa việc làm việc với cơ sở dữ liệu trong [Java](https://www.geeksforgeeks.org/java/java/) bằng cách cho phép lập trình viên làm việc với đối tượng thay vì viết SQL phức tạp. Nó giảm code lặp lại và cung cấp một cách chuẩn hóa để quản lý việc lưu trữ dữ liệu. Dùng MySQL với Hibernate giúp lưu trữ dữ liệu hiệu quả và có cấu trúc.

- Ánh xạ trực tiếp lớp Java tới bảng cơ sở dữ liệu
- Dễ dàng kết nối với MySQL qua cấu hình
- Xử lý các thao tác dữ liệu tin cậy theo chuẩn JPA

*Ghi chú của người dịch: "JPA" ở đây chỉ là các annotation `jakarta.persistence` trên entity; phần chạy vẫn dùng API riêng của Hibernate (`Configuration`, `SessionFactory`, `Session`). Cách làm thuần JPA sẽ dùng file `META-INF/persistence.xml` cùng `Persistence.createEntityManagerFactory(...)` và `EntityManager`.*

### Cài đặt từng bước để dùng JPA với cơ sở dữ liệu MySQL

#### Bước 1: Tạo project Maven

Mở IDE (IntelliJ IDEA, Eclipse hoặc STS). Tạo một Maven Project mới.

- GroupId: `org.example`
- ArtifactId: `hibernateapp`
- Version: `1.0-SNAPSHOT`

![New Project Creation](https://media.geeksforgeeks.org/wp-content/uploads/20220105002641/mock1.PNG)

#### Bước 2: Thêm dependency vào `pom.xml`

Ta cần các dependency Hibernate ORM và MySQL connector.

```xml
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.2.7.Final</version>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

**Ví dụ: file `pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>hibernateapp</artifactId>
    <version>1.0-SNAPSHOT</version>

    <dependencies>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.2.7.Final</version>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>
    </dependencies>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>

</project>
```

*Ghi chú của người dịch: file `pom.xml` đầy đủ dùng tọa độ cũ `mysql:mysql-connector-java`, khác với đoạn ngay trên (`com.mysql:mysql-connector-j`); tọa độ cũ đã được chuyển hướng sang tọa độ mới, nên dùng `com.mysql:mysql-connector-j`.*

#### Bước 3: Tạo lớp entity (`Song.java`)

Tạo một lớp POJO đơn giản và đặt tên là `Song`.

```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "song")

// POJO class
public class Song {

    @Id @Column(name = "songId") private int id;

    @Column(name = "songName") private String songName;

    @Column(name = "singer") private String artist;

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getSongName() { return songName; }

    public void setSongName(String songName)
    {
        this.songName = songName;
    }

    public String getArtist() { return artist; }

    public void setArtist(String artist)
    {
        this.artist = artist;
    }
}
```

#### Bước 4: Cấu hình Hibernate (`hibernate.cfg.xml`)

Tạo một file cấu hình Hibernate (file XML) trong thư mục **src > main > resources**. Ở đây ta đặt tên file là `hibernate.cfg.xml`. Trong file này, ta cấu hình mọi thuộc tính cho cơ sở dữ liệu MySQL.

File `hibernate.cfg.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE hibernate-configuration PUBLIC
        "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
        "http://hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>
    <session-factory>

        <!-- Database Connection -->
        <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/hibernate_demo</property>
        <property name="hibernate.connection.username">root</property>
        <property name="hibernate.connection.password">your_password</property>
        <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>

        <!-- Hibernate Settings -->
        <property name="hibernate.show_sql">true</property>
        <property name="hibernate.format_sql">true</property>
        <property name="hibernate.hbm2ddl.auto">update</property> 

        <!-- Mapping Entity -->
        <mapping class="Song"/>
    </session-factory>
</hibernate-configuration>
```

*Ghi chú của người dịch: `<mapping class="Song"/>` chỉ đúng khi `Song` nằm trong default package (không có `package`); nếu đặt lớp vào một package thì phải ghi tên đầy đủ. Lớp main ở Bước 5 còn gọi thêm `addAnnotatedClass(Song.class)`, nên khai báo này bị lặp.*

#### Bước 5: Tạo lớp main (`App.java`)

Tạo một lớp tên `App` và viết phương thức `main()` bên trong.

```java
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
public class App {

    public static void main(String[] args)
    {

        // Create Configuration
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");
        configuration.addAnnotatedClass(Song.class);

        // Create Session Factory and auto-close with try-with-resources.
        try (SessionFactory sessionFactory
                = configuration.buildSessionFactory()) {

            // Initialize Session Object
            Session session = sessionFactory.openSession();

            Song song1 = new Song();

            song1.setId(1);
            song1.setSongName("Broken Angel");
            song1.setArtist("Akon");

            session.beginTransaction();

            // Here we have used persist() method of JPA
            session.persist(song1);

            session.getTransaction().commit();
        }
    }
}
```

*Ghi chú của người dịch: `Session` không được đóng (nên đặt nó trong try-with-resources như `SessionFactory`). Vì id được gán tay là 1, chạy lần thứ hai sẽ lỗi trùng khóa chính.*

#### Bước 6: Tạo schema cơ sở dữ liệu trong MySQL

Tạo một schema tên `hibernate-demo` (bạn có thể chọn tên khác) trong cơ sở dữ liệu MySQL, rồi chạy ứng dụng.

Chạy lệnh sau trong MySQL Workbench hoặc CLI:

```sql
CREATE DATABASE hibernate_demo;
```

*Ghi chú của người dịch: tên trong lệnh và trong URL cấu hình là `hibernate_demo` (gạch dưới), không phải `hibernate-demo`. Phải tạo cơ sở dữ liệu này **trước** khi chạy ứng dụng; `hbm2ddl.auto=update` chỉ tạo bảng, không tạo cơ sở dữ liệu.*

**Kết quả:**

Sau khi chạy project, kiểm tra trong MySQL Workbench:

```sql
SELECT * FROM song;
```

![Output in MySQL Workbench](https://media.geeksforgeeks.org/wp-content/uploads/20220114004435/OutputinMySQL.PNG)

Ta thấy dữ liệu đã được lưu trong MySQL. Trong schema `hibernate_demo`, một bảng tên `song` đã được tạo và các giá trị tương ứng với từng cột mà bạn đặt trong lớp `App.java` đã được lưu.
