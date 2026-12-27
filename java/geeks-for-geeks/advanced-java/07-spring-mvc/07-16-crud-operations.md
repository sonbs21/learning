# Spring MVC CRUD kèm ví dụ

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-mvc-crud-with-example/

CRUD trong [Spring MVC](07-18-spring-mvc-complete-tutorial.md) là việc cài đặt các thao tác Create, Read, Update và Delete (tạo, đọc, cập nhật, xóa) trong ứng dụng web bằng framework Spring MVC. Nó theo mẫu MVC để tách biệt các mối quan tâm và quản lý dữ liệu hiệu quả thông qua controller, service và view.

- Dùng các tầng Controller, Service và Repository để xử lý luồng ứng dụng
- Tích hợp với cơ sở dữ liệu bằng [Spring Data JPA](../09-spring-data-jpa/09-16-spring-data-jpa-tutorial.md) hoặc [JDBC](../02-jdbc/02-07-jdbc-tutorial.md)
- Hỗ trợ render giao diện động bằng các công nghệ view như JSP hoặc [Thymeleaf](https://www.geeksforgeeks.org/advance-java/spring-mvc-integrate-with-thymeleaf-for-server-side-rendering/)

**Ví dụ thực tế:** trong một Hệ thống Quản lý Sinh viên, quản trị viên có thể thêm sinh viên mới, xem danh sách sinh viên, cập nhật thông tin sinh viên và xóa bản ghi sinh viên. Các thao tác này được xử lý bằng controller, service và view của Spring MVC để quản lý dữ liệu sinh viên hiệu quả.

## Các bước cài đặt thao tác CRUD trong Spring MVC dùng Spring Data JPA

Dưới đây là các bước tạo một ứng dụng CRUD theo dõi khóa học đơn giản, tập trung vào module Spring MVC.

### Bước 1: Tạo Maven Project

- Mở STS IDE.
- Nhấn File - New - Maven Project.
- Chọn Create a simple project (Select archetype) và nhấn Next.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220410230920/mavenproject.PNG)

Sau đó nhập các thông tin sau:

- Group Id: com.gfg
- Artifact Id: CourseManagements
- Packaging: war

Nhấn Finish.

### Bước 2: Thêm các dependency cần thiết

Thêm các Maven dependency và plugin sau vào file `pom.xml`.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.gfg</groupId>
    <artifactId>CourseCRUD</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <packaging>war</packaging>

    <properties>
        <spring.version>5.3.39</spring.version>
        <hibernate.version>5.6.15.Final</hibernate.version>
        <java.version>1.8</java.version>
    </properties>

    <dependencies>

        <!-- Spring MVC -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-webmvc</artifactId>
            <version>${spring.version}</version>
        </dependency>

        <!-- Spring ORM -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-orm</artifactId>
            <version>${spring.version}</version>
        </dependency>

        <!-- Spring Data JPA -->
        <dependency>
            <groupId>org.springframework.data</groupId>
            <artifactId>spring-data-jpa</artifactId>
            <version>2.7.18</version>
        </dependency>

        <!-- Hibernate -->
        <dependency>
            <groupId>org.hibernate</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>${hibernate.version}</version>
        </dependency>

        <!-- MySQL Driver -->
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>

        <!-- JSP -->
        <dependency>
            <groupId>javax.servlet.jsp</groupId>
            <artifactId>javax.servlet.jsp-api</artifactId>
            <version>2.3.3</version>
            <scope>provided</scope>
        </dependency>

        <!-- Servlet -->
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
            <version>4.0.1</version>
            <scope>provided</scope>
        </dependency>

        <!-- JSTL -->
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>jstl</artifactId>
            <version>1.2</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.38</version>
            <scope>provided</scope>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>4.13.2</version>
            <scope>test</scope>
        </dependency>

    </dependencies>

    <build>
        <finalName>ROOT</finalName>

        <plugins>

            <plugin>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>${java.version}</source>
                    <target>${java.version}</target>
                </configuration>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>

        </plugins>
    </build>

</project>
```

### Bước 3: Tạo cơ sở dữ liệu và bảng

Tạo cơ sở dữ liệu và bảng sẽ lưu thông tin khóa học. Các thao tác CRUD mà ứng dụng thực hiện sẽ được phản ánh vào bảng này.

```sql
CREATE DATABASE course_db;
USE course_db;
CREATE TABLE courses(
 id INT PRIMARY KEY AUTO_INCREMENT,
 course_name VARCHAR(100),
 instructor VARCHAR(100),
 email VARCHAR(100)
);
```

### Bước 4: Cấu hình Spring MVC

Tạo một class cấu hình để bật Spring MVC và cấu hình JSP View Resolver. Cấu hình này giúp Spring tìm các trang JSP và quản lý các thành phần MVC.

```java
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"com.gfg"})
public class AppConfig {

    @Bean
    public InternalResourceViewResolver resolver() {

        InternalResourceViewResolver resolver =
                new InternalResourceViewResolver();

        resolver.setViewClass(JstlView.class);
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");

        return resolver;
    }
}
```

### Bước 5: Cấu hình Dispatcher Servlet

`DispatcherServlet` đóng vai trò front controller và xử lý mọi request đến.

```java
import org.springframework.web.servlet.support.
AbstractAnnotationConfigDispatcherServletInitializer;

public class SpringMvcDispatcherServletInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[] { AppConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

### Bước 6: Cấu hình cơ sở dữ liệu (DatabaseConfig.java)

Cấu hình này kết nối Spring MVC với MySQL bằng Hibernate và JPA.

```java
@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource ds =
                new DriverManagerDataSource();

        ds.setDriverClassName(
                "com.mysql.cj.jdbc.Driver");

        ds.setUrl(
                "jdbc:mysql://localhost:3306/course_db");

        ds.setUsername("root");
        ds.setPassword("root");

        return ds;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean
            entityManagerFactory() {

        LocalContainerEntityManagerFactoryBean emf =
                new LocalContainerEntityManagerFactoryBean();

        emf.setDataSource(dataSource());
        emf.setPackagesToScan("com.gfg.model");

        HibernateJpaVendorAdapter adapter =
                new HibernateJpaVendorAdapter();

        emf.setJpaVendorAdapter(adapter);

        Properties props = new Properties();

        props.put("hibernate.dialect",
                "org.hibernate.dialect.MySQL8Dialect");

        props.put("hibernate.show_sql", "true");

        emf.setJpaProperties(props);

        return emf;
    }

    @Bean
    public PlatformTransactionManager
            transactionManager(
            EntityManagerFactory emf) {

        return new JpaTransactionManager(emf);
    }
}
```

> *Ghi chú của người dịch: cấu hình này thiếu `@EnableJpaRepositories(basePackages = "...")`. Không có nó, Spring (không phải Spring Boot) sẽ không tạo bean cho interface `CourseRepository` ở Bước 8, và `CourseServiceImpl` sẽ báo lỗi không tìm thấy bean để inject.*

### Bước 7: Tạo tầng Model

Tạo class entity `Course` dùng các annotation JPA.

- Dùng `@Entity` và `@Table`
- Khai báo khóa chính bằng `@Id`
- Dùng các annotation của Lombok như `@Data`

```java
import lombok.*;
import javax.persistence.*;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_name")
    private String courseName;

    @Column(name = "instructor")
    private String instructor;

    @Column(name = "email")
    private String email;
}
```

### Bước 8: Tạo tầng Repository

Tạo một interface repository kế thừa `JpaRepository`.

- Kế thừa `JpaRepository<Course, Long>`
- Không cần cài đặt
- Hỗ trợ CRUD, phân trang và sắp xếp

```java
import com.example.testing_001.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

}
```

### Bước 9: Tạo tầng Service

Khai báo interface service và cài đặt nó.

- Tạo interface `CourseService`
- Cài đặt trong `CourseServiceImpl`
- Dùng `@Service` và `@Autowired`

```java
import com.example.testing_001.model.Course;
import java.util.List;
import org.springframework.data.domain.Page;

public interface CourseService {
    List<Course> getAllCourses();
    void saveCourse(Course course);
    Course getCourseById(long id);
    void deleteCourseById(long id);
    Page<Course> findPaginated(int pageNum, int pageSize,
                               String sortField,
                               String sortDirection);
}
```

### Bước 10: Tạo class cài đặt Service (CourseServiceImpl)

Class `CourseServiceImpl` cài đặt interface `CourseService` và cung cấp toàn bộ logic thao tác CRUD, chính là business logic ở đây.

```java
import com.example.testing_001.model.Course;
import com.example.testing_001.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseServiceImpl implements CourseService{

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public void saveCourse(Course course) {
        this.courseRepository.save(course);
    }

    @Override
    public Course getCourseById(long id) {
        Optional<Course> optionalCourse = courseRepository.findById(id);
        Course course = null;
        if (optionalCourse.isPresent()) {
            course = optionalCourse.get();
        } else {
            throw new RuntimeException("Course not found for id : " + id);
        }
        return course;
    }

    @Override
    public void deleteCourseById(long id) {
        this.courseRepository.deleteById(id);
    }

    @Override
    public Page<Course> findPaginated(int pageNum, int pageSize, String sortField, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);
        return this.courseRepository.findAll(pageable);
    }
}
```

### Bước 11: Tạo tầng Controller

Tạo một class controller để xử lý request.

- Dùng annotation `@Controller`
- Ánh xạ request bằng `@GetMapping`, `@PostMapping`
- Dùng `Model` để truyền dữ liệu

```java
import com.example.testing_001.model.Course;
import com.example.testing_001.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/")
    public String viewHomePage(Model model) {
        return findPaginated(1, "courseName", "asc", model);
    }

    @GetMapping("/add")
    public String showNewCourseForm(Model model) {
        Course Course = new Course();
        model.addAttribute("course", Course);
        return "new_course";
    }

    @PostMapping("/save")
    public String saveCourse(@ModelAttribute("course") Course course) {
        // save Course to database
        courseService.saveCourse(course);
        return "redirect:/";
    }

    @GetMapping("/update/{id}")
    public String showFormForUpdate(@PathVariable( value = "id") long id, Model model) {

        Course course = courseService.getCourseById(id);
        model.addAttribute("course", course);
        return "update_course";
    }

    @GetMapping("/delete/{id}")
    public String deleteCourse(@PathVariable (value = "id") long id) {

        this.courseService.deleteCourseById(id);
        return "redirect:/";
    }

    @GetMapping("/page/{pageNo}")
    public String findPaginated(@PathVariable (value = "pageNo") int pageNo,
                                @RequestParam("sortField") String sortField,
                                @RequestParam("sortDir") String sortDir,
                                Model model) {
        int pageSize = 5;

        Page<Course> page = courseService.findPaginated(pageNo, pageSize, sortField, sortDir);
        List<Course> listCourses = page.getContent();

        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        model.addAttribute("listCourses", listCourses);
        return "index";
    }
}
```

> **Lưu ý:** hãy đổi GET mapping của thao tác cập nhật và xóa khóa học lần lượt thành PUT mapping và DELETE mapping. Dùng mapping theo đúng chức năng của API được coi là best practice.

> *Ghi chú của người dịch:*
>
> - *Các đoạn code từ Bước 8 trở đi import từ package `com.example.testing_001...`, trong khi cấu hình quét `com.gfg` và entity được quét ở `com.gfg.model`. Hãy thống nhất một package gốc (ví dụ `com.gfg`). Bước 8 cũng thiếu `import org.springframework.stereotype.Repository;`.*
> - *Bước 4 cấu hình view resolver cho JSP (`.jsp`), nhưng các view ở Bước 12–15 là template Thymeleaf (`.html`, `th:*`) và `pom.xml` không có dependency Thymeleaf. Để chạy được, cần thêm `thymeleaf-spring5` và cấu hình `ThymeleafViewResolver` (xem cách làm ở bài [Validation](07-12-validation.md)), hoặc viết lại các view bằng JSP.*
> - *`<finalName>ROOT</finalName>` khiến ứng dụng được deploy ở `http://localhost:8080/`, không phải `/CourseManagement/` như URL ở Bước 16.*

### Bước 12: Tạo các view Thymeleaf

Tạo các template HTML cho giao diện.

- Tạo các trang: `index.html`, `new_course.html`, `update_course.html`
- Dùng `th:text`, `th:each`, `th:href`
- Cài đặt các form để thêm/cập nhật

### Bước 13: Tạo trang chủ

File này hiển thị mọi khóa học hiện có.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
  <meta charset="ISO-8859-1">
  <title>Course Tracker</title>

  <link rel="stylesheet"
        href="https://stackpath.bootstrapcdn.com/bootstrap/4.1.3/css/bootstrap.min.css"
        integrity="sha384-MCw98/SFnGE8fJT3GXwEOngsV7Zt27NXFoaoApmYm81iuXoPkFOJwJ8ERdknLPMO"
        crossorigin="anonymous">

</head>
<body>

<div class="container my-2">
  <h1>Courses List</h1>

  <a th:href = "@{/add}" class="btn btn-primary btn-sm mb-3"> Add Course </a>

  <table border="1" class = "table table-striped table-responsive-md">
    <thead>
    <tr>
      <th>
        <a th:href="@{'/page/' + ${currentPage} + '?sortField=courseName&sortDir=' + ${reverseSortDir}}">
          Course Name</a>
      </th>
      <th>
        <a th:href="@{'/page/' + ${currentPage} + '?sortField=instructor&sortDir=' + ${reverseSortDir}}">
          Course Instructor</a>
      </th>
      <th>
        <a th:href="@{'/page/' + ${currentPage} + '?sortField=email&sortDir=' + ${reverseSortDir}}">
          Course Email</a>
      </th>
      <th> Actions </th>
    </tr>
    </thead>
    <tbody>
    <tr th:each="course : ${listCourses}">
      <td th:text="${course.courseName}"></td>
      <td th:text="${course.instructor}"></td>
      <td th:text="${course.email}"></td>
      <td> <a th:href="@{/update/{id}(id=${course.id})}" class="btn btn-primary">Update</a>
        <a th:href="@{/delete/{id}(id=${course.id})}" class="btn btn-danger">Delete</a>
      </td>
    </tr>
    </tbody>
  </table>

  <div th:if = "${totalPages > 1}">
    <div class = "row col-sm-10">
      <div class = "col-sm-5">
        Total Rows: [[${totalItems}]]
      </div>
      <div class = "col-sm-3">
                    <span th:each="i: ${#numbers.sequence(1, totalPages)}">
                        <a th:if="${currentPage != i}" th:href="@{'/page/' + ${i}+ '?sortField=' + ${sortField} + '&sortDir=' + ${sortDir}}">[[${i}]]</a>
                        <span th:unless="${currentPage != i}">[[${i}]]</span>  &nbsp; &nbsp;
                    </span>
      </div>
      <div class = "col-sm-1">
        <a th:if="${currentPage < totalPages}" th:href="@{'/page/' + ${currentPage + 1}+ '?sortField=' + ${sortField} + '&sortDir=' + ${sortDir}}">Next</a>
        <span th:unless="${currentPage < totalPages}">Next</span>
      </div>

      <div class="col-sm-1">
        <a th:if="${currentPage < totalPages}" th:href="@{'/page/' + ${totalPages}+ '?sortField=' + ${sortField} + '&sortDir=' + ${sortDir}}">Last</a>
        <span th:unless="${currentPage < totalPages}">Last</span>
      </div>
    </div>
  </div>
</div>
</body>
</html>
```

### Bước 14: Tạo trang thêm khóa học

File này cung cấp form để thêm một khóa học mới.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="ISO-8859-1">
    <title>Course </title>
    <link rel="stylesheet"
          href="https://stackpath.bootstrapcdn.com/bootstrap/4.1.3/css/bootstrap.min.css"
          integrity="sha384-MCw98/SFnGE8fJT3GXwEOngsV7Zt27NXFoaoApmYm81iuXoPkFOJwJ8ERdknLPMO"
          crossorigin="anonymous">
</head>
<body>
<div class="container">
    <h1>Course Tracker</h1>
    <hr>
    <h2>Save Course</h2>

    <form action="#" th:action="@{/save}" th:object="${course}"
          method="POST">
        <input type="text" th:field="*{courseName}"
               placeholder="Course Name" class="form-control mb-4 col-4">

        <input type="text" th:field="*{instructor}"
               placeholder="Instructor Name" class="form-control mb-4 col-4">

        <input type="text" th:field="*{email}"
               placeholder="Course Email" class="form-control mb-4 col-4">

        <button type="submit" class="btn btn-info col-2"> Save Course</button>
    </form>

    <hr>

    <a th:href = "@{/}"> Back to Course List</a>
</div>
</body>
</html>
```

### Bước 15: Tạo trang cập nhật khóa học

File này cung cấp form để cập nhật thông tin khóa học.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="ISO-8859-1">
    <title>Course Tracker</title>

    <link rel="stylesheet"
          href="https://stackpath.bootstrapcdn.com/bootstrap/4.1.3/css/bootstrap.min.css">
</head>
<body>
<div class="container">
    <h1>Course Tracker</h1>
    <hr>
    <h2>Update Course</h2>

    <form action="#" th:action="@{/save}" th:object="${course}"
          method="POST">

        <!-- Add hidden form field to handle update -->
        <input type="hidden" th:field="*{id}" />
        <input type="text" th:field="*{courseName}" class="form-control mb-4 col-4" placeholder="Course name">
        <input type="text" th:field="*{instructor}" class="form-control mb-4 col-4" placeholder="Course instructor">
        <input type="text" th:field="*{email}" class="form-control mb-4 col-4" placeholder="Email">
        <button type="submit" class="btn btn-info col-2"> Update Course</button>
    </form>

    <hr>

    <a th:href = "@{/}"> Back to Course List</a>
</div>
</body>
</html>
```

### Bước 16: Chạy ứng dụng

- Chuột phải vào Project.
- Chọn Run As - Run on Server.
- Chọn Apache Tomcat Server.
- Nhấn Finish.

Mở trình duyệt và truy cập:

http://localhost:8080/CourseManagement/

**Kết quả:**

1. Tạo khóa học:

![CreatingCourse](https://media.geeksforgeeks.org/wp-content/uploads/20250318123117491960/CreatingCourse.jpg)

2. Đọc danh sách khóa học:

![ReadingCourse](https://media.geeksforgeeks.org/wp-content/uploads/20250318123151865422/ReadingCourse.jpg)

![CourseList](https://media.geeksforgeeks.org/wp-content/uploads/20260422103004072889/CourseList.jpg)

3. Cập nhật khóa học:

![UpdatingCourse](https://media.geeksforgeeks.org/wp-content/uploads/20250318123256169738/UpdatingCourse.jpg)

4. Cập nhật khóa học thành công:

![CourseUpdate](https://media.geeksforgeeks.org/wp-content/uploads/20250318123331274875/CourseUpdate.jpg)

5. Xóa khóa học:

![DeletingCourse](https://media.geeksforgeeks.org/wp-content/uploads/20250318123404506712/DeletingCourse.jpg)
