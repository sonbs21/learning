# Hibernate – Ánh xạ một-một

> Nguồn: https://www.geeksforgeeks.org/advance-java/hibernate-one-to-one-mapping/

Trong Hibernate, ánh xạ một-một định nghĩa một quan hệ trong đó một instance entity gắn với đúng một instance của entity khác. Nó biểu diễn các quan hệ ngoài đời thực như:

- Một người có một hộ chiếu.
- Một sinh viên có một mã số sinh viên.
- Một chiếc xe có một động cơ.

### Các loại ánh xạ một-một

- **Một chiều (unidirectional):** chỉ một entity giữ tham chiếu tới entity kia.
- **Hai chiều (bidirectional):** cả hai entity giữ tham chiếu tới nhau, cho phép đi từ phía nào cũng được.

#### 1. Một-một một chiều

Trong ánh xạ một chiều, một entity (ví dụ `Student`) giữ tham chiếu tới entity kia (`StudentGfgDetail`), nhưng không có chiều ngược lại.

![ER Diagram](https://media.geeksforgeeks.org/wp-content/uploads/20220212130353/Screenshotfrom20220212130149.png)

*Sơ đồ ER*

#### Bước 1: Thiết lập cơ sở dữ liệu

Ví dụ này dùng MySQL.

```sql
DROP SCHEMA IF EXISTS hb_one_to_one_mapping;
CREATE SCHEMA hb_one_to_one_mapping;
USE hb_one_to_one_mapping;

CREATE TABLE student_gfg_detail (
  id INT NOT NULL AUTO_INCREMENT,
  college VARCHAR(128),
  no_of_problems_solved INT DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE student (
  id INT NOT NULL AUTO_INCREMENT,
  first_name VARCHAR(45),
  last_name VARCHAR(45),
  email VARCHAR(45),
  student_gfg_detail_id INT UNIQUE,
  PRIMARY KEY (id),
  FOREIGN KEY (student_gfg_detail_id) REFERENCES student_gfg_detail(id)
);
```

#### Bước 2: Cấu hình Hibernate

Tạo `hibernate.cfg.xml` trong `src/main/resources`:

```xml
<!DOCTYPE hibernate-configuration PUBLIC
    "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
    "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">

<hibernate-configuration>
    <session-factory>
        <property name="connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="connection.url">jdbc:mysql://localhost:3306/hb_one_to_one_mapping?useSSL=false&amp;allowPublicKeyRetrieval=true</property>
        <property name="connection.username">your_username</property>
        <property name="connection.password">your_password</property>
        <property name="dialect">org.hibernate.dialect.MySQLDialect</property>
        <property name="show_sql">true</property>
        <property name="current_session_context_class">thread</property>
    </session-factory>
</hibernate-configuration>
```

#### Bước 3: Các dependency Maven

```xml
<dependencies>
    <dependency>
        <groupId>org.hibernate.orm</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>6.4.4.Final</version>
    </dependency>
  <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
   </dependency>
</dependencies>
```

#### Bước 4: Các lớp entity

`Student.java`:

```java
package com.geeksforgeeks.entity;

import jakarta.persistence.*;
@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String email;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "student_gfg_detail_id")
    private StudentGfgDetail studentGfgDetail;

    public Student() {}
    public Student(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public StudentGfgDetail getStudentGfgDetail() { return studentGfgDetail; }
    public void setStudentGfgDetail(StudentGfgDetail studentGfgDetail) { this.studentGfgDetail = studentGfgDetail; }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", studentGfgDetail=" + studentGfgDetail +
                '}';
    }
}
```

`StudentGfgDetail.java`:

```java
package com.geeksforgeeks.entity;

import javax.persistence.*;

@Entity
@Table(name = "student_gfg_detail")
public class StudentGfgDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String college;

    @Column(name = "no_of_problems_solved")
    private int noOfProblemsSolved;

    public StudentGfgDetail() {}
    public StudentGfgDetail(String college, int noOfProblemsSolved) {
        this.college = college;
        this.noOfProblemsSolved = noOfProblemsSolved;
    }

    @Override
    public String toString() {
        return "StudentGfgDetail{" +
                "id=" + id +
                ", college='" + college + '\'' +
                ", noOfProblemsSolved=" + noOfProblemsSolved +
                '}';
    }
}
```

*Ghi chú của người dịch: `StudentGfgDetail` import `javax.persistence.*` trong khi `Student` dùng `jakarta.persistence.*` và project dùng Hibernate 6.4 (chỉ có `jakarta`), nên lớp này **không biên dịch được**; cần đổi thành `import jakarta.persistence.*;`. Lớp này cũng không có getter/setter, nên đoạn "Update Entry" ở Bước 5 (gọi `setNoOfProblemsSolved`) không biên dịch được; tương tự `Student` không có `setEmail`. Phiên bản `StudentGfgDetail` ở phần hai chiều có đủ getter/setter.*

#### Bước 5: Các thao tác CRUD

**1. Thêm bản ghi (một chiều)**

```java
package com.geeksforgeeks.application;

import com.geeksforgeeks.entity.Student;
import com.geeksforgeeks.entity.StudentGfgDetail;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class AddingEntryDemo {
    public static void main(String[] args) {
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Student.class)
                .addAnnotatedClass(StudentGfgDetail.class)
                .buildSessionFactory();

        try (factory; Session session = factory.getCurrentSession()) {

            Student student = new Student("Vyom", "Yadav", "vyom@gmail.com");
            StudentGfgDetail detail = new StudentGfgDetail("GFG College", 20);

            student.setStudentGfgDetail(detail);

            session.beginTransaction();
            session.save(student); // CascadeType.ALL saves both
            session.getTransaction().commit();

            System.out.println("Entry added successfully!");
        }
    }
}
```

Chạy ứng dụng và kiểm tra xem các giá trị đã được chèn vào cơ sở dữ liệu chưa.

![Screenshotfrom20220212144618](https://media.geeksforgeeks.org/wp-content/uploads/20251031121659565777/Screenshotfrom20220212144618.png)

*Bảng student*

![Screenshotfrom20220212144628](https://media.geeksforgeeks.org/wp-content/uploads/20251031121713164923/Screenshotfrom20220212144628.png)

*Bảng student_gfg_detail*

*Ghi chú của người dịch: `session.save()` và `session.delete()` (ở mục 4) đã deprecated từ Hibernate 6; dùng `persist()` và `remove()`. Ba đoạn code bên dưới chỉ là trích đoạn: chúng giả định đã có `session` và đã gọi `session.beginTransaction()` như ở đoạn trên.*

**2. Cập nhật bản ghi**

```java
Student student = session.get(Student.class, 1);
student.setEmail("vyom@geeksforgeeks.com");
student.getStudentGfgDetail().setNoOfProblemsSolved(40);
session.getTransaction().commit();
```

Chạy ứng dụng và kiểm tra xem các giá trị đã được cập nhật trong cơ sở dữ liệu chưa.

![Screenshotfrom20220212145635](https://media.geeksforgeeks.org/wp-content/uploads/20251031122223319868/Screenshotfrom20220212145635.png)

*Bảng student sau khi cập nhật*

![Screenshotfrom20220212145638](https://media.geeksforgeeks.org/wp-content/uploads/20251031122036453613/Screenshotfrom20220212145638.png)

*Bảng student_gfg_detail sau khi cập nhật*

**3. Đọc bản ghi**

```java
Student student = session.get(Student.class, 1);
System.out.println(student);
System.out.println(student.getStudentGfgDetail());
```

**4. Xóa bản ghi**

```java
Student student = session.get(Student.class, 1);
session.delete(student); // CascadeType.ALL deletes both
session.getTransaction().commit();
```

### 2. Ánh xạ một-một hai chiều

Ánh xạ một chiều chỉ cho phép truy cập theo một hướng (`Student` → `StudentGfgDetail`). Nếu muốn cả hai entity tham chiếu tới nhau, hãy dùng ánh xạ hai chiều.

#### Bước 1: Sửa entity

Thêm trường `student` vào `StudentGfgDetail` và ánh xạ ngược lại bằng `mappedBy`.

`StudentGfgDetail.java`:

```java
package com.geeksforgeeks.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_gfg_detail")
public class StudentGfgDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "college") 
    private String college;

    @Column(name = "no_of_problems_solved")
    private int noOfProblemsSolved;

    @OneToOne(mappedBy = "studentGfgDetail", cascade = CascadeType.ALL)
    private Student student;

    public StudentGfgDetail() {}

    public StudentGfgDetail(String college, int noOfProblemsSolved) {
        this.college = college;
        this.noOfProblemsSolved = noOfProblemsSolved;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public int getNoOfProblemsSolved() { return noOfProblemsSolved; }
    public void setNoOfProblemsSolved(int noOfProblemsSolved) { this.noOfProblemsSolved = noOfProblemsSolved; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    @Override
    public String toString() {
        return "StudentGfgDetail{" +
                "id=" + id +
                ", college='" + college + '\'' +
                ", noOfProblemsSolved=" + noOfProblemsSolved +
                ", student=" + student +
                '}';
    }
}
```

*Ghi chú của người dịch: `toString()` của `StudentGfgDetail` in ra `student`, còn `toString()` của `Student` lại in ra `studentGfgDetail`; khi quan hệ có cả hai chiều, việc in một trong hai đối tượng (như ở Bước 3) sẽ gọi qua lại vô hạn và gây **`StackOverflowError`**. Cần bỏ `student` (hoặc chỉ in id của nó) khỏi một trong hai `toString()`.*

#### Bước 2: Thêm bản ghi (hai chiều)

```java
package com.geeksforgeeks.application;

import com.geeksforgeeks.entity.Student;
import com.geeksforgeeks.entity.StudentGfgDetail;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class AddEntryBidirectionalDemo {
    public static void main(String[] args) {
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Student.class)
                .addAnnotatedClass(StudentGfgDetail.class)
                .buildSessionFactory();

        try (factory; Session session = factory.getCurrentSession()) {

            Student student = new Student("JJ", "Olatunji", "jj@gmail.com");
            StudentGfgDetail detail = new StudentGfgDetail("GFG College", 0);

            student.setStudentGfgDetail(detail);
            detail.setStudent(student);

            session.beginTransaction();
            session.save(student); // CascadeType.ALL saves both
            session.getTransaction().commit();

            System.out.println("Bidirectional entry added successfully!");
        }
    }
}
```

#### Bước 3: Đọc bản ghi (hai chiều)

```java
StudentGfgDetail detail = session.get(StudentGfgDetail.class, 5);
System.out.println(detail);
System.out.println(detail.getStudent());
```

#### Tại sao dùng ánh xạ hai chiều?

- Cho phép đi theo cả hai hướng (`Student` ↔ `StudentGfgDetail`).
- Ngăn khóa ngoại "treo" khi một bản ghi liên quan bị xóa.
- Giúp quản lý quan hệ giữa các entity gọn và linh hoạt hơn.

*Ghi chú của người dịch: ý thứ hai không chính xác. Bản thân ánh xạ hai chiều không ngăn khóa ngoại "treo"; điều đó do ràng buộc khóa ngoại trong cơ sở dữ liệu và cách cấu hình cascade quyết định. Lưu ý thêm: ở đây `cascade = CascadeType.ALL` đặt ở cả hai phía, nên xóa một `StudentGfgDetail` cũng sẽ xóa luôn `Student` liên quan.*
