# Tích hợp Spring MVC với MySQL

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-mvc-integration-with-mysql/

Tích hợp [Spring MVC](07-01-spring-mvc-framework.md) với [MySQL](https://www.geeksforgeeks.org/mysql/mysql-tutorial/) cho phép ứng dụng web làm việc với cơ sở dữ liệu MySQL để lưu và lấy dữ liệu. Nó kết hợp Spring MVC để xử lý web request với khả năng kết nối cơ sở dữ liệu bằng [JDBC](../02-jdbc/02-01-introduction-to-jdbc.md) hoặc các ORM framework như [Hibernate](../05-hibernate/05-01-introduction-to-hibernate.md). Việc tích hợp này giúp quản lý dữ liệu hiệu quả và hỗ trợ xây dựng các ứng dụng động, dựa trên dữ liệu.

- Theo kiến trúc MVC để tách biệt business logic, tầng hiển thị và tầng truy cập dữ liệu.
- Hỗ trợ các thao tác CRUD (Create, Read, Update, Delete) để quản lý dữ liệu ứng dụng.
- Cung cấp nền tảng có khả năng mở rộng để phát triển ứng dụng web cấp doanh nghiệp có lưu trữ dữ liệu bền vững.

## Kiến trúc của Spring MVC

Spring MVC theo kiến trúc Model-View-Controller (MVC): Controller xử lý request của người dùng, làm việc với Model để xử lý dữ liệu và business logic, rồi trả về một View để trình bày response cho người dùng.

![Spring-MVC-Architecture](https://media.geeksforgeeks.org/wp-content/uploads/20260430170351109315/Spring-MVC-Architecture.webp)
*Tích hợp cơ sở dữ liệu*

## Luồng từng bước tích hợp Spring MVC với MySQL

Làm theo các bước sau để kết nối ứng dụng Spring MVC với cơ sở dữ liệu MySQL.

### Thiết lập cơ sở dữ liệu

Ta sẽ tạo một cơ sở dữ liệu tên `test` và một bảng `studentsdetails` để lưu thông tin sinh viên.

#### 1. Tạo cơ sở dữ liệu

```sql
CREATE DATABASE test;
USE test;
```

#### 2. Tạo bảng

```sql
CREATE TABLE studentsdetails (
 id INT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(25),
 caste VARCHAR(25),
 neet_marks INT,
 gender VARCHAR(10)

);
```

#### 3. Chèn các bản ghi mẫu

```sql
INSERT INTO studentsdetails(name, caste, neet_marks, gender) VALUES
 ('Geek1', 'OBC', 600, 'Female'),
 ('Geek2', 'General', 700, 'Female'),
 ('Geek3', 'General', 600, 'Male'),
 ('Geek4', 'OBC', 670, 'Male'),
 ('Geek5', 'SC', 600, 'Female'),
('Geek6', 'SC', 500, 'Male');
```

#### 4. Kiểm tra các bản ghi

```sql
SELECT * FROM studentsdetails;
```

Hình dưới đây là bảng cơ sở dữ liệu chứa dữ liệu sinh viên, gồm tên, caste (đẳng cấp/nhóm xã hội), điểm NEET và giới tính.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220405122910/tabledata.gif)
*Bảng cơ sở dữ liệu*

> *Ghi chú của người dịch: NEET là kỳ thi tuyển sinh y khoa quốc gia của Ấn Độ; "caste" ở đây là nhóm xét tuyển (General, OBC, SC) với ngưỡng điểm khác nhau.*

### Thiết lập ứng dụng Spring MVC

Thiết lập ứng dụng Spring MVC gồm cấu hình cấu trúc project, dependency, `DispatcherServlet`, cấu hình Spring, và tích hợp các thành phần như Controller, Model, View và kết nối cơ sở dữ liệu.

### Bước 1: Tạo Maven Project

- Tạo một Dynamic Web/Maven project
- Định nghĩa cấu trúc project và cấu hình build

**Cấu trúc project:** cấu trúc project của ứng dụng Spring MVC như sau:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220405123352/projectstructure.gif)
*Cấu trúc project*

### Bước 2: Thêm dependency (pom.xml)

- Thêm `spring-webmvc` cho chức năng MVC
- Thêm `spring-jdbc` cho các thao tác cơ sở dữ liệu
- Thêm MySQL connector để kết nối DB

```xml
<dependencies>
    <!-- Spring Web MVC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-webmvc</artifactId>
        <version>5.3.18</version>
    </dependency>

    <!-- Spring JDBC -->
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-jdbc</artifactId>
        <version>5.3.18</version>
    </dependency>

    <!-- MySQL Connector -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.28</version>
    </dependency>

    <!-- JUnit for testing -->
    <dependency>
        <groupId>junit</groupId>
        <artifactId>junit</artifactId>
        <version>4.13.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Bước 3: Cấu hình Spring (spring-servlet.xml)

- Bật `<context:component-scan>` để phát hiện các controller
- Dùng `<mvc:annotation-driven>` cho annotation
- Nơi tập trung để cấu hình bean

```xml
<context:component-scan base-package="com.students.controllers"/>
<mvc:annotation-driven/>
```

### Bước 4: Cấu hình cơ sở dữ liệu (DataSource + JdbcTemplate)

- Khai báo `DataSource` với URL DB, username, password
- Cấu hình `JdbcTemplate` để thực thi câu lệnh SQL
- Đơn giản hóa việc làm việc với cơ sở dữ liệu

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:mvc="http://www.springframework.org/schema/mvc"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
           http://www.springframework.org/schema/beans 
           http://www.springframework.org/schema/beans/spring-beans.xsd
           http://www.springframework.org/schema/context 
           http://www.springframework.org/schema/context/spring-context.xsd
           http://www.springframework.org/schema/mvc 
           http://www.springframework.org/schema/mvc/spring-mvc.xsd">

    <context:component-scan base-package="com.students.controllers"/>
    <mvc:annotation-driven/>

    <!-- Database Configuration -->
    <bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
        <property name="driverClassName" value="com.mysql.cj.jdbc.Driver"/>
        <property name="url" value="jdbc:mysql://localhost:3306/test?useSSL=false&amp;serverTimezone=UTC"/>
        <property name="username" value="root"/>
        <property name="password" value="yourpassword"/>
    </bean>

    <bean id="jdbcTemplate" class="org.springframework.jdbc.core.JdbcTemplate">
        <property name="dataSource" ref="dataSource"/>
    </bean>

    <!-- DAO Configuration -->
    <bean id="studentDao" class="com.students.dao.StudentDao">
        <property name="template" ref="jdbcTemplate"/>
    </bean>

    <!-- View Resolver -->
    <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix" value="/WEB-INF/views/"/>
        <property name="suffix" value=".jsp"/>
    </bean>
</beans>
```

> *Ghi chú của người dịch: bài gốc không đưa file `web.xml`. Để Spring đọc được `spring-servlet.xml`, cần khai báo `DispatcherServlet` với `<servlet-name>spring</servlet-name>` (giống cách làm ở bài [07-02](07-02-dispatcher-servlet.md)).*

### Bước 5: Tạo class Model (Student.java)

- Biểu diễn bảng cơ sở dữ liệu (`studentsdetails`)
- Chứa các trường + getter/setter
- Dùng để truyền dữ liệu giữa các tầng

```java
package com.students.beans;

public class Student {
    private int id;
    private String name;
    private String caste;
    private int neetMarks;
    private String gender;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCaste() { return caste; }
    public void setCaste(String caste) { this.caste = caste; }

    public int getNeetMarks() { return neetMarks; }
    public void setNeetMarks(int neetMarks) { this.neetMarks = neetMarks; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}
```

### Bước 6: Tạo class DAO (StudentDao.java)

- Xử lý các thao tác cơ sở dữ liệu bằng `JdbcTemplate`
- Thực thi các truy vấn như `getStudentById`, `getStudentByName`
- Trả dữ liệu về dưới dạng đối tượng

```java
package com.students.dao;

import com.students.beans.Student;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;

public class StudentDao {
    private JdbcTemplate template;

    public void setTemplate(JdbcTemplate template) {
        this.template = template;
    }

    public Student getStudentById(int id) {
        try {
            return template.queryForObject(
                "SELECT * FROM studentsdetails WHERE id=?",
                new Object[]{id},
                new BeanPropertyRowMapper<>(Student.class)
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Student getStudentByName(String name) {
        try {
            return template.queryForObject(
                "SELECT * FROM studentsdetails WHERE name=?",
                new Object[]{name},
                new BeanPropertyRowMapper<>(Student.class)
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Student> getStudentsByCaste(String caste) {
        return template.query(
            "SELECT * FROM studentsdetails WHERE caste=?",
            new Object[]{caste},
            new BeanPropertyRowMapper<>(Student.class)
        );
    }

    public List<Student> getStudentsByNeetMarks(int neetMarks) {
        return template.query(
            "SELECT * FROM studentsdetails WHERE neet_marks=?",
            new Object[]{neetMarks},
            new BeanPropertyRowMapper<>(Student.class)
        );
    }
}
```

### Bước 7: Tạo Controller (StudentController.java)

- Xử lý HTTP request bằng `@Controller`
- Dùng DAO để lấy dữ liệu
- Gửi dữ liệu tới view bằng `Model`/`ModelAndView`

```java
package com.students.controllers;

import com.students.beans.Student;
import com.students.dao.StudentDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class StudentController {

    private final StudentDao dao;

    @Autowired
    public StudentController(StudentDao dao) {
        this.dao = dao;
    }

    @RequestMapping("/studentsearchform")
    public String showSearchForm(Model model) {
        model.addAttribute("command", new Student());
        return "studentsearchform";
    }

    @RequestMapping(value = "/checkByNeetMarks", method = RequestMethod.POST)
    public ModelAndView checkByNeetMarks(@ModelAttribute("student") Student student) {
        ModelAndView mav = new ModelAndView("welcome");
        Student studentData = dao.getStudentByName(student.getName());

        if (studentData != null) {
            boolean isEligible = false;
            String caste = studentData.getCaste();
            int neetMarks = studentData.getNeetMarks();

            if (caste.equalsIgnoreCase("General") && neetMarks >= 600) isEligible = true;
            else if (caste.equalsIgnoreCase("OBC") && neetMarks >= 500) isEligible = true;
            else if (caste.equalsIgnoreCase("SC") && neetMarks >= 400) isEligible = true;

            mav.addObject("name", studentData.getName());
            mav.addObject("caste", caste);
            mav.addObject("neetMarks", neetMarks);
            mav.addObject("eligibility", isEligible ? "Eligible for Medical Seat" : "Not eligible");
        } else {
            mav.addObject("name", student.getName());
            mav.addObject("eligibility", "Student not found");
        }

        return mav;
    }
}
```

### Bước 8: Tạo view JSP (studentsearchform.jsp)

- `studentsearchform.jsp`: form nhập liệu
- Đóng vai trò tầng View trong MVC

```html
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<html>
<body>
    <form action="checkByNeetMarks" method="post">
        Name: <input type="text" name="name" /><br/>
        <input type="submit" value="Check Eligibility" />
    </form>
</body>
</html>
```

### Bước 9: Tạo view JSP (welcome.jsp)

File này dùng để hiển thị kết quả.

```html
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<html>
<body>
<h2>Student: ${name}</h2>
<p>Caste: ${caste}</p>
<p>NEET Marks: ${neetMarks}</p>
<p>Status: ${eligibility}</p>
</body>
</html>
```

### Bước 10: Chạy ứng dụng

- Chuột phải vào Project.
- Chọn Run As - Run on Server.
- Chọn Apache Tomcat Server.
- Nhấn Finish.

Mở trình duyệt và truy cập:

http://localhost:8080/SpringMVCMedicalSeatAvailabilityBasedOnNEETMarks/

![fontpage](https://media.geeksforgeeks.org/wp-content/uploads/20251004172417975999/fontpage.gif)

Sau khi nhấn vào link, ta sẽ nhận được kết quả như dưới đây:

![searchform](https://media.geeksforgeeks.org/wp-content/uploads/20251004172522517554/searchform.gif)
*Form tìm kiếm sinh viên*

Hãy để ý sự thay đổi của URL. Mọi thứ phải khớp với controller.

### Tình huống sử dụng

Nhập tên sinh viên để kiểm tra điều kiện.

![searchbyname](https://media.geeksforgeeks.org/wp-content/uploads/20251004172629676475/searchbyname.gif)
*Kiểm tra điều kiện*

Theo logic đã viết, ta nhận được kết quả, ở đây:

- Geek1 là tên được đưa vào để tìm kiếm. Nó sẽ được đối chiếu với bảng `studentsdetails`
- Phần được khoanh tròn là tên của request mapping.

## Ưu điểm của việc tích hợp này

- Cung cấp kiến trúc ứng dụng web dựa trên dữ liệu.
- Dùng Spring MVC để tách bạch các mối quan tâm (separation of concerns).
- Tận dụng `JdbcTemplate` để đơn giản hóa các thao tác cơ sở dữ liệu.
- Linh hoạt khi thêm tính năng mới như CRUD hoặc các truy vấn nâng cao.
