# Cách tạo REST API bằng Java Spring Boot

> Nguồn: https://www.geeksforgeeks.org/java/how-to-create-a-rest-api-using-java-spring-boot/

Tạo REST API bằng [Spring Boot](08-01-introduction-to-spring-boot.md) cho phép lập trình viên xây dựng các web service có khả năng mở rộng và sẵn sàng cho production với cấu hình tối thiểu. Nó đơn giản hóa việc phát triển RESTful service nhờ hỗ trợ sẵn các HTTP method, dependency injection và auto-configuration.

- Có server nhúng (Tomcat/Jetty) để chạy ứng dụng mà không cần deploy ra ngoài
- Hỗ trợ kiểm thử API bằng các công cụ như Postman hoặc Swagger UI
- Cho phép cấu hình dễ dàng qua `application.properties` hoặc `application.yml`

### Tại sao dùng Spring Boot?

Spring Boot đơn giản hóa việc phát triển ứng dụng Java nhờ cấu hình tự động và các giá trị mặc định hợp lý.

- Xây dựng trên nền Spring Framework.
- Giảm cấu hình rườm rà.
- Đơn giản hóa việc phát triển REST API.
- Hỗ trợ dependency injection và component scanning.
- Cung cấp các tính năng phù hợp cho ứng dụng production.

## Các bước cài đặt REST API trong Spring Boot

Làm theo các bước dưới đây để tạo và chạy một REST API trong Spring Boot.

### Bước 1: Tạo project Spring Boot

Dùng [Spring Initializr](https://start.spring.io/) là cách được khuyến nghị để tạo project Spring Boot.

1. Mở Spring Initializr trên trình duyệt.
2. Chọn các tùy chọn sau:
   - Project: Maven
   - Language: Java
   - Spring Boot: chọn một phiên bản ổn định hiện có trên Spring Initializr.
   - Group: com.example
   - Artifact: demo
   - Name: demo
   - Packaging: Jar
   - Java: 17 trở lên
3. Nhấn Add Dependencies và chọn Spring Web.
4. Nhấn Generate để tải project.
5. Giải nén file ZIP đã tải.
6. Mở project trong Eclipse, IntelliJ IDEA hoặc VS Code.

![Project](https://media.geeksforgeeks.org/wp-content/uploads/20260908175229624098/Project.jpg)
*Project Spring Boot*

### Cấu trúc project

Tạo cấu trúc package sau:

```
src/main/java
└── com.example.demo
 ├── DemoApplication.java
 │
 ├── controller
 │ └── EmployeeController.java
 │
 ├── dao
 │ └── EmployeeDAO.java
 │
 └── model
 ├── Employee.java
 └── Employees.java
```

Đặt class ứng dụng chính ở package gốc cho phép Spring Boot tự động quét các package con.

### Bước 2: Tạo model Employee

Tạo class `Employee` bên trong package `model`.

```java
package com.example.demo.model;

public class Employee {

    // Stores the employee ID
    private Integer id;

    // Stores the employee's first name
    private String firstName;

    // Stores the employee's last name
    private String lastName;

    // Stores the employee's email address
    private String email;

    // Default constructor required for creating an object
    public Employee() {
    }

    // Parameterized constructor for initializing employee details
    public Employee(Integer id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // Returns the employee ID
    public Integer getId() {
        return id;
    }

    // Sets the employee ID
    public void setId(Integer id) {
        this.id = id;
    }

    // Returns the employee's first name
    public String getFirstName() {
        return firstName;
    }

    // Sets the employee's first name
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Returns the employee's last name
    public String getLastName() {
        return lastName;
    }

    // Sets the employee's last name
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    // Returns the employee's email
    public String getEmail() {
        return email;
    }

    // Sets the employee's email
    public void setEmail(String email) {
        this.email = email;
    }

    // Returns employee details as a string
    @Override
    public String toString() {
        return "Employee [id=" + id
                + ", firstName=" + firstName
                + ", lastName=" + lastName
                + ", email=" + email + "]";
    }
}
```

### Bước 3: Tạo class lưu trữ Employee

Tạo class `Employees` bên trong package `model` để lưu danh sách nhân viên.

```java
package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

// Class used to store a list of employees
public class Employees {

    // Creates an empty list to store employee objects
    private List<Employee> employeeList = new ArrayList<>();

    // Returns the list of employees
    public List<Employee> getEmployeeList() {
        return employeeList;
    }

    // Updates the employee list
    public void setEmployeeList(List<Employee> employeeList) {
        this.employeeList = employeeList;
    }
}
```

Class `Employees` dùng `ArrayList` để lưu các đối tượng nhân viên trong bộ nhớ.

### Bước 4: Tạo class DAO

- Tạo class `EmployeeDAO` bên trong package `dao`.
- DAO chịu trách nhiệm lấy và thêm dữ liệu nhân viên.

```java
package com.example.demo.dao;

import org.springframework.stereotype.Repository;

import com.example.demo.model.Employee;
import com.example.demo.model.Employees;

// Marks this class as a Spring-managed repository component
@Repository
public class EmployeeDAO {

    // Stores employee data in memory
    private final Employees employees = new Employees();

    // Constructor used to add initial employee data
    public EmployeeDAO() {

        // Adds the first employee
        employees.getEmployeeList()
                .add(new Employee(1, "Prem", "Tiwari", "prem@gmail.com"));

        // Adds the second employee
        employees.getEmployeeList()
                .add(new Employee(2, "Vikash", "Kumar", "vikash@gmail.com"));

        // Adds the third employee
        employees.getEmployeeList()
                .add(new Employee(3, "Ritesh", "Ojha", "ritesh@gmail.com"));
    }

    // Returns all employees
    public Employees getAllEmployees() {
        return employees;
    }

    // Finds an employee using the employee ID
    public Employee getEmployeeById(Integer id) {

        // Searches the employee list for the specified ID
        return employees.getEmployeeList()
                .stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Adds a new employee to the list
    public void addEmployee(Employee employee) {
        employees.getEmployeeList().add(employee);
    }
}
```

Annotation `@Repository` đăng ký `EmployeeDAO` thành một component do Spring quản lý.

### Bước 5: Tạo REST Controller

- Tạo class `EmployeeController` bên trong package `controller`.
- Controller định nghĩa các endpoint của REST API.

```java
package com.example.demo.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.demo.dao.EmployeeDAO;
import com.example.demo.model.Employee;
import com.example.demo.model.Employees;

// Marks this class as a REST controller
@RestController

// Maps all endpoints in this controller to /employees
@RequestMapping("/employees")
public class EmployeeController {

    // Stores the EmployeeDAO dependency
    private final EmployeeDAO employeeDao;

    // Constructor injection for EmployeeDAO
    public EmployeeController(EmployeeDAO employeeDao) {
        this.employeeDao = employeeDao;
    }

    // Handles GET requests to /employees
    @GetMapping
    public Employees getEmployees() {

        // Returns all employees
        return employeeDao.getAllEmployees();
    }

    // Handles GET requests to /employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable Integer id) {

        // Finds an employee using the specified ID
        Employee employee = employeeDao.getEmployeeById(id);

        // Returns 404 if the employee does not exist
        if (employee == null) {
            return ResponseEntity.notFound().build();
        }

        // Returns the employee with HTTP 200 OK
        return ResponseEntity.ok(employee);
    }

    // Handles POST requests to /employees
    @PostMapping
    public ResponseEntity<Void> addEmployee(
            @RequestBody Employee employee) {

        // Generates a simple ID for the new employee
        Integer id = employeeDao.getAllEmployees()
                .getEmployeeList()
                .size() + 1;

        // Sets the generated ID
        employee.setId(id);

        // Adds the employee to the list
        employeeDao.addEmployee(employee);

        // Creates the URL of the newly created employee
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(employee.getId())
                .toUri();

        // Returns HTTP 201 Created with the resource location
        return ResponseEntity.created(location).build();
    }
}
```

Controller cung cấp ba endpoint:

- `GET /employees` – lấy tất cả nhân viên.
- `GET /employees/{id}` – lấy một nhân viên theo ID.
- `POST /employees` – thêm một nhân viên mới.

### Bước 6: Chạy ứng dụng Spring Boot

Mở file `DemoApplication.java` đã được sinh và chạy ứng dụng.

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Enables Spring Boot auto-configuration and component scanning
@SpringBootApplication
public class DemoApplication {

    // Entry point of the Spring Boot application
    public static void main(String[] args) {

        // Starts the Spring Boot application
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

Annotation `@SpringBootApplication` bật auto-configuration và component scanning của Spring Boot.

Vì `DemoApplication` nằm trong package `com.example.demo`, Spring Boot có thể tìm thấy các component trong:

```
com.example.demo.controller
com.example.demo.dao
```

### Bước 7: Kiểm thử REST API

Sau khi khởi động, ứng dụng mặc định chạy ở:

http://localhost:8080

Ta có thể kiểm thử REST API bằng Postman hoặc trình duyệt web.

**Request GET:** lấy tất cả nhân viên

**URL:** http://localhost:8080/employees/

> *Ghi chú của người dịch: từ Spring Boot 3 (Spring Framework 6), mặc định không còn khớp dấu `/` ở cuối URL, nên `/employees/` sẽ trả về 404. Hãy dùng http://localhost:8080/employees.*

**Response:**

![Get-Request](https://media.geeksforgeeks.org/wp-content/uploads/20250121181805664558/Get-Request-768.png)

**Request POST:** thêm một nhân viên mới

**Response:**

![Post-Request](https://media.geeksforgeeks.org/wp-content/uploads/20250121181636628686/Post-Request-768.png)

Gửi lại request GET sau khi thực hiện request POST:

![GET-after-POST](https://media.geeksforgeeks.org/wp-content/uploads/20250121181724767611/GET-after-POST-768.png)

Vậy là xong việc tạo REST API bằng Spring Boot. Giờ ta đã có một API hoạt động đầy đủ để quản lý nhân viên.
