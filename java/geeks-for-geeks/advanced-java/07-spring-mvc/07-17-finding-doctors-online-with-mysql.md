# Spring MVC – Project mẫu tìm bác sĩ trực tuyến với MySQL

> Nguồn: https://www.geeksforgeeks.org/java/spring-mvc-sample-project-for-finding-doctors-online-with-mysql/

Spring MVC là một web framework dựa trên mẫu kiến trúc Model-View-Controller (MVC). Nó giúp lập trình viên xây dựng ứng dụng web có khả năng mở rộng bằng cách tách biệt business logic, tầng hiển thị và tầng truy cập dữ liệu. Trong project này, ta sẽ phát triển một ứng dụng Spring MVC kết nối với cơ sở dữ liệu MySQL và cho phép người dùng tìm thông tin bác sĩ theo tên bác sĩ hoặc số đăng ký hành nghề.

- Dùng Spring JDBC và MySQL để kết nối cơ sở dữ liệu và lấy dữ liệu hiệu quả.
- Theo kiến trúc MVC với các tầng Model, Controller, DAO và View tách biệt.
- Cho phép người dùng tìm thông tin bác sĩ theo tên bác sĩ hoặc số đăng ký.

## Các bước cài đặt project tìm bác sĩ trực tuyến với MySQL

Làm theo các bước sau để tạo project hệ thống tìm bác sĩ trực tuyến bằng Spring MVC.

### Thiết lập cơ sở dữ liệu

Tạo và nạp dữ liệu cho cơ sở dữ liệu trước khi chạy project.

```sql
DROP DATABASE IF EXISTS geeksforgeeks;
CREATE DATABASE geeksforgeeks;
USE geeksforgeeks;

CREATE TABLE DoctorsDetails (
id INT(6) UNSIGNED NOT NULL AUTO_INCREMENT,
 doctorName VARCHAR(50) NOT NULL,
 doctorRegistrationNumber VARCHAR(10) NOT NULL,
 qualification VARCHAR(30) NOT NULL,
 gender VARCHAR(10),
 PRIMARY KEY (id)
);

INSERT INTO DoctorsDetails (doctorName, doctorRegistrationNumber, qualification, gender) VALUES
('doctorA', '123-456', 'MDDCH', 'Female'),
('doctorB', '111-222', 'MSNeuro', 'Male'),
('doctorC', '222-444', 'MDGynae', 'Female'),
('doctorD', '199-998', 'MSNephro', 'Male'),
('doctorE', '444-666', 'MDCardio', 'Female');

SELECT * FROM DoctorsDetails;
```

### Kết quả trong cơ sở dữ liệu

![dbdata](https://media.geeksforgeeks.org/wp-content/uploads/20251007102609753949/dbdata.gif)
*Kết quả trong DB*

### Bước 1: Tạo Maven Project

- Tạo một Dynamic Web/Maven project
- Định nghĩa cấu trúc project và cấu hình build

**Cấu trúc project:** cấu trúc project của ứng dụng Spring MVC như sau:

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20220902140347/projectstructure.gif)
*Cấu trúc project*

### Bước 2: Thêm dependency (pom.xml)

Thêm các dependency cần thiết cho Spring MVC, Spring JDBC, MySQL Connector, hỗ trợ JSP và kiểm thử.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/maven-v4_0_0.xsd">
   <modelVersion>4.0.0</modelVersion>
   <groupId>com.doctors</groupId>
   <artifactId>SpringMVCFindDoctorsOnline</artifactId>
   <packaging>war</packaging>
   <version>0.0.1-SNAPSHOT</version>

   <properties>
      <maven.compiler.source>1.8</maven.compiler.source>
      <maven.compiler.target>1.8</maven.compiler.target>
   </properties>

   <dependencies>
      <dependency>
         <groupId>org.springframework</groupId>
         <artifactId>spring-webmvc</artifactId>
         <version>5.1.1.RELEASE</version>
      </dependency>
      <dependency>
         <groupId>org.springframework</groupId>
         <artifactId>spring-jdbc</artifactId>
         <version>5.1.1.RELEASE</version>
      </dependency>
      <dependency>
         <groupId>mysql</groupId>
         <artifactId>mysql-connector-java</artifactId>
         <version>8.0.11</version>
      </dependency>
      <dependency>
         <groupId>javax.servlet</groupId>
         <artifactId>jstl</artifactId>
         <version>1.2</version>
      </dependency>
      <dependency>
         <groupId>org.apache.tomcat</groupId>
         <artifactId>tomcat-jasper</artifactId>
         <version>9.0.12</version>
      </dependency>
      <dependency>
         <groupId>junit</groupId>
         <artifactId>junit</artifactId>
         <version>4.12</version>
         <scope>test</scope>
      </dependency>
   </dependencies>

   <build>
      <finalName>SpringMVCFindDoctorsOnline</finalName>
      <plugins>
         <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-war-plugin</artifactId>
            <version>3.3.2</version>
         </plugin>
      </plugins>
   </build>
</project>
```

> *Ghi chú của người dịch: namespace POM phải là `http://maven.apache.org/POM/4.0.0` và `xmlns:xsi` phải là `http://www.w3.org/2001/XMLSchema-instance` (http, không phải https).*

### Bước 3: Tạo class Model (Doctor.java)

Class model biểu diễn một bản ghi bác sĩ lưu trong cơ sở dữ liệu: nó lưu thông tin bác sĩ, ánh xạ dữ liệu từ cơ sở dữ liệu sang đối tượng Java và truyền dữ liệu giữa các tầng.

```java
package com.doctors.beans;

public class Doctor {
    private int id;
    private String doctorName;
    private String doctorRegistrationNumber;
    private String qualification;
    private String gender;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorRegistrationNumber() { return doctorRegistrationNumber; }
    public void setDoctorRegistrationNumber(String doctorRegistrationNumber) { this.doctorRegistrationNumber = doctorRegistrationNumber; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
}
```

### Bước 4: Tạo Controller (DoctorController.java)

Controller nhận request của người dùng, làm việc với tầng DAO và chuyển kết quả tới view: nó hiển thị form tìm bác sĩ, nhận dữ liệu người dùng nhập, tìm thông tin bác sĩ trong MySQL và gửi kết quả tới các trang JSP.

```java
package com.doctors.controllers;

import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.doctors.beans.Doctor;
import com.doctors.dao.DoctorDao;

@Controller
@SessionAttributes("doctor")
public class DoctorController {
    private final DoctorDao dao;

    @Autowired
    public DoctorController(DoctorDao dao) {
        this.dao = dao;
    }

    @ModelAttribute("doctor")
    public Doctor getDoctor() {
        return new Doctor();
    }

    @RequestMapping("/doctorsearchform")
    public String searchForm(Model model) {
        model.addAttribute("command", new Doctor());
        return "doctorsearchform";
    }

    @RequestMapping(value = "/checkDoctorsOnline", method = RequestMethod.POST)
    public ModelAndView checkDoctorsOnline(@ModelAttribute("doctor") Doctor doctor) {
        ModelAndView mav = new ModelAndView("welcome");
        try {
            Doctor result = null;
            if (doctor.getDoctorName() != null && !doctor.getDoctorName().isEmpty()) {
                result = dao.getDoctorsByName(doctor.getDoctorName());
            } else if (doctor.getDoctorRegistrationNumber() != null && !doctor.getDoctorRegistrationNumber().isEmpty()) {
                result = dao.getDoctorsByRegistrationNumber(doctor.getDoctorRegistrationNumber());
            }

            if (result != null) {
                mav.addObject("DoctorName", result.getDoctorName());
                mav.addObject("RegistrationNumber", result.getDoctorRegistrationNumber());
                mav.addObject("Gender", result.getGender());
                mav.addObject("Qualification", result.getQualification());
            } else {
                mav.addObject("DoctorName", "Not Found");
                mav.addObject("RegistrationNumber", "Not Available Online");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mav;
    }
}
```

### Bước 5: Tạo tầng DAO (DoctorDao.java)

Tầng DAO chịu trách nhiệm làm việc với cơ sở dữ liệu MySQL bằng `JdbcTemplate`: thực thi câu lệnh SQL, lấy bản ghi bác sĩ từ cơ sở dữ liệu và chuyển các dòng dữ liệu thành đối tượng Java.

```java
package com.doctors.dao;

import java.sql.SQLException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import com.doctors.beans.Doctor;

public class DoctorDao {
    private JdbcTemplate template;

    public void setTemplate(JdbcTemplate template) {
        this.template = template;
    }

    public Doctor getDoctorsByName(String doctorName) throws SQLException {
        String sql = "SELECT * FROM DoctorsDetails WHERE doctorName = ?";
        return template.queryForObject(sql, new Object[]{doctorName},
                new BeanPropertyRowMapper<>(Doctor.class));
    }

    public Doctor getDoctorsByRegistrationNumber(String registrationNumber) throws SQLException {
        String sql = "SELECT * FROM DoctorsDetails WHERE doctorRegistrationNumber = ?";
        return template.queryForObject(sql, new Object[]{registrationNumber},
                new BeanPropertyRowMapper<>(Doctor.class));
    }
}
```

> *Ghi chú của người dịch: khi không có dòng nào khớp, `queryForObject` ném `EmptyResultDataAccessException` (một runtime exception), chứ không trả về `null` và cũng không ném `SQLException`. Vì vậy nhánh "Not Found" trong controller không bao giờ chạy tới — người dùng sẽ thấy trang lỗi 500. Hãy bắt `EmptyResultDataAccessException` trong DAO và trả về `null`, như cách làm ở bài [07-15](07-15-integration-with-mysql.md).*

### Bước 6: Cấu hình Spring MVC và cơ sở dữ liệu (spring-servlet.xml)

File cấu hình này là nơi cấu hình tập trung của ứng dụng.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:mvc="http://www.springframework.org/schema/mvc"
       xsi:schemaLocation="
          http://www.springframework.org/schema/beans
          http://www.springframework.org/schema/beans/spring-beans.xsd
          http://www.springframework.org/schema/context
          http://www.springframework.org/schema/context/spring-context.xsd
          http://www.springframework.org/schema/mvc
          http://www.springframework.org/schema/mvc/spring-mvc.xsd">

   <context:component-scan base-package="com.doctors.controllers" />

   <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
      <property name="prefix" value="/WEB-INF/jsp/" />
      <property name="suffix" value=".jsp" />
   </bean>

   <bean id="ds" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
      <property name="driverClassName" value="com.mysql.cj.jdbc.Driver" />
      <property name="url" value="jdbc:mysql://localhost:3306/geeksforgeeks?serverTimezone=UTC" />
      <property name="username" value="root" />
      <property name="password" value="admin" />
   </bean>

   <bean id="jt" class="org.springframework.jdbc.core.JdbcTemplate">
      <property name="dataSource" ref="ds" />
   </bean>

   <bean id="dao" class="com.doctors.dao.DoctorDao">
      <property name="template" ref="jt" />
   </bean>
</beans>
```

Cập nhật thông tin đăng nhập cơ sở dữ liệu (username, password) trong `spring-servlet.xml`.

> *Ghi chú của người dịch: `xmlns:xsi` phải là `http://www.w3.org/2001/XMLSchema-instance` (http). Bài gốc cũng không đưa file `web.xml` khai báo `DispatcherServlet` tên `spring`.*

### Bước 7: Tạo view JSP (indexPage.jsp)

Cung cấp một link để mở trang tìm bác sĩ.

```html
<center>
   <b><a href="doctorsearchform">Find Doctors Online</a></b>
</center>
```

Ta sẽ nhận được một trang như dưới đây

![](https://media.geeksforgeeks.org/wp-content/uploads/20220902142325/indexpage.gif)
*Trang chủ*

Khi nhấn vào link "Find Doctors Online", ta nhận được trang dưới đây

### Bước 8: Tạo trang JSP (doctorsearchform.jsp)

Cho phép người dùng tìm theo tên bác sĩ và số đăng ký.

```html
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html>
<head>
   <meta charset="ISO-8859-1">
   <title>Find Doctors Online</title>
</head>
<body>
   <h2>Find Doctors Online</h2>
   <form:form method="post" action="/SpringMVCFindDoctorsOnline/checkDoctorsOnline">
      <table>
         <tr>
            <td>Doctor Name:</td>
            <td><form:input path="doctorName" /></td>
         </tr>
         <tr><td colspan="2" align="center">(or)</td></tr>
         <tr>
            <td>Registration Number:</td>
            <td><form:input path="doctorRegistrationNumber" /></td>
         </tr>
         <tr>
            <td></td>
            <td><input type="submit" value="Check Doctors Online" /></td>
         </tr>
      </table>
   </form:form>
</body>
</html>
```

### Bước 9: Tạo trang JSP (welcome.jsp)

Hiển thị thông tin bác sĩ được trả về từ cơ sở dữ liệu.

```html
<html>
<head><title>Doctor Details</title></head>
<body>
   <h2>Doctor Details</h2>
   <p><b>Name:</b> ${DoctorName}</p>
   <p><b>Registration Number:</b> ${RegistrationNumber}</p>
   <p><b>Qualification:</b> ${Qualification}</p>
   <p><b>Gender:</b> ${Gender}</p>
</body>
</html>
```

### Bước 10: Chạy ứng dụng

- Chuột phải vào Project.
- Chọn Run As - Run on Server.
- Chọn Apache Tomcat Server.
- Nhấn Finish.

Mở trình duyệt và truy cập:

http://localhost:8080/SpringMVCFindDoctorOnline/doctorsearchform

> *Ghi chú của người dịch: context path trong URL này (`SpringMVCFindDoctorOnline`) thiếu chữ "s" so với `finalName` trong `pom.xml` và `action` của form (`SpringMVCFindDoctorsOnline`). URL đúng là http://localhost:8080/SpringMVCFindDoctorsOnline/doctorsearchform.*

## Kết quả

Mở trang chủ của ứng dụng, nhấn Find Doctors Online.

![doctorsearchform](https://media.geeksforgeeks.org/wp-content/uploads/20251007103905706085/doctorsearchform.gif)
*Màn hình chào mừng*

Nhập tên bác sĩ hoặc số đăng ký.

![registrationnumber](https://media.geeksforgeeks.org/wp-content/uploads/20251007104000145204/registrationnumber.gif)
*Nhập tên bác sĩ hoặc số đăng ký*

Khi gửi form, thông tin sẽ được lấy từ MySQL và hiển thị trên `welcome.jsp`.

![file](https://media.geeksforgeeks.org/wp-content/uploads/20251007104117896200/file.gif)
*Thông tin bác sĩ*

## Điểm chính

- `DispatcherServlet` xử lý mọi HTTP request và response.
- `JdbcTemplate` đơn giản hóa các thao tác SQL mà không cần tự quản lý kết nối.
- `@ModelAttribute` gắn dữ liệu form vào model.
- `InternalResourceViewResolver` ánh xạ tên view logic tới các file JSP.
- Maven quản lý dependency và build file WAR để deploy lên Tomcat.
