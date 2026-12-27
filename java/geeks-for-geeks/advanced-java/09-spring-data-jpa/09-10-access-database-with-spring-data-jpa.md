# Spring Boot – Cách truy cập cơ sở dữ liệu bằng Spring Data JPA

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-how-to-access-database-using-spring-data-jpa/
>
> (Mục "Accessing Database using JpaRepository" trong mục lục Advanced Java trỏ về bài này.)

Spring Data JPA đơn giản hóa việc truy cập cơ sở dữ liệu bằng cách cung cấp các repository dùng ngay cho các thao tác CRUD (Create, Read, Update, Delete), giúp giảm code rườm rà. Trong bài này, ta sẽ minh họa cách kết nối một cơ sở dữ liệu với ứng dụng Spring Boot bằng Spring Data JPA.

## Cài đặt từng bước

### Bước 1: Tạo project Spring Boot

1. Vào [Spring Initializr](https://start.spring.io/).
   - Project: Maven
   - Language: Java
   - Spring Boot Version: (bản ổn định mới nhất)
2. Dependencies:
   - Spring Web -> để xây dựng REST API
   - Spring Data JPA -> để truy cập cơ sở dữ liệu
   - MySQL Driver -> để kết nối với cơ sở dữ liệu MySQL

Tải project về và import vào IDE của bạn (Eclipse/IntelliJ/STS).

### Bước 2: Cấu hình kết nối cơ sở dữ liệu

Mở file `application.properties` (hoặc `application.yml`) và cấu hình kết nối cơ sở dữ liệu MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/database_name
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Điểm chính:**

- Thay `database_name` bằng tên cơ sở dữ liệu thật của bạn.
- `ddl-auto=update` sẽ tạo/cập nhật bảng dựa trên các class entity.
- `show-sql=true` ghi log các câu truy vấn SQL ra console.

### Bước 3: Định nghĩa class Entity

Giờ tạo class model `Company` ánh xạ tới bảng trong cơ sở dữ liệu.

**Company.java:**

```java
package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL-friendly
    private Integer id;

    private String name;
    private Integer duration;
    private String profile;
    private Integer stipend;

    @Column(name = "work_from_home")
    private Boolean workFromHome;

    public Company() {}

    public Company(String name, Integer duration, String profile, Integer stipend, Boolean workFromHome) {
        this.name = name;
        this.duration = duration;
        this.profile = profile;
        this.stipend = stipend;
        this.workFromHome = workFromHome;
    }

    // getters & setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }

    public Integer getStipend() { return stipend; }
    public void setStipend(Integer stipend) { this.stipend = stipend; }

    public Boolean getWorkFromHome() { return workFromHome; }
    public void setWorkFromHome(Boolean workFromHome) { this.workFromHome = workFromHome; }
}
```

**Điểm chính:**

- Annotation `@Entity` đánh dấu class này là một JPA entity.
- Annotation `@Id` chỉ định khóa chính.
- Annotation `@GeneratedValue(strategy = GenerationType.AUTO)` tự động sinh giá trị khóa chính.

> *Ghi chú của người dịch: code thực tế dùng `GenerationType.IDENTITY` (phù hợp với cột auto-increment của MySQL), không phải `AUTO`.*

### Bước 4: Tạo interface Repository

Spring Data JPA cung cấp các repository giúp giảm code CRUD rườm rà.

**CompanyRepository.java:**

```java
package com.example.demo.repository;

import com.example.demo.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {
}
```

**Điểm chính:**

- Annotation `@Repository` đánh dấu interface này là một Spring Data repository.
- `CrudRepository<Company, Long>` cung cấp sẵn các method như `save()`, `findById()`, `findAll()` và `deleteById()`.

> *Ghi chú của người dịch: code thực tế là `JpaRepository<Company, Integer>` — kiểu khóa chính phải là `Integer` để khớp với trường `id` của `Company`.*

### Bước 5: Tạo REST Controller

Giờ ta sẽ tạo các REST API để thực hiện thao tác CRUD trên entity `Company`.

**CompanyController.java:**

```java
package com.example.demo.controller;

import com.example.demo.model.Company;
import com.example.demo.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/companies")
public class CompanyController {

    @Autowired
    private CompanyRepository companyRepository;

    // Home Page
    @GetMapping("/")
    public String welcome() {
        return "<html><body><h1>WELCOME</h1></body></html>";
    }

    // Get All Companies
    @GetMapping
    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    // Get a Company by ID
    @GetMapping("/{id}")
    public Company getCompanyById(@PathVariable Integer id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found"));
    }

    // Create a Company
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Company createCompany(@RequestBody Company company) {
        return companyRepository.save(company);
    }

    // Update a Company
    @PutMapping("/{id}")
    public Company updateCompany(@PathVariable Integer id, @RequestBody Company companyDetails) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found"));

        company.setName(companyDetails.getName());
        company.setDuration(companyDetails.getDuration());
        company.setProfile(companyDetails.getProfile());
        company.setStipend(companyDetails.getStipend());
        company.setWorkFromHome(companyDetails.getWorkFromHome());

        return companyRepository.save(company);
    }

    // Delete a Company
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany(@PathVariable Integer id) {
        if (!companyRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found");
        }
        companyRepository.deleteById(id);
    }
}
```

**Điểm chính:**

- Annotation [@RestController](../08-spring-boot/08-09-rest-controller.md) đánh dấu class này là controller xử lý REST request.
- Annotation [@RequestMapping](https://www.geeksforgeeks.org/springboot/spring-boot-requestmapping/)`("/companies")` ánh xạ mọi endpoint trong class này tới đường dẫn `/companies`.
- Annotation [@Autowired](https://www.geeksforgeeks.org/springboot/spring-autowired-annotation/) inject bean `CompanyRepository`.

### Bước 6: Chạy và kiểm thử ứng dụng

Khởi động MySQL và tạo cơ sở dữ liệu:

```sql
CREATE DATABASE database_name;
```

![database](https://media.geeksforgeeks.org/wp-content/uploads/20250319151644561933/database.jpg)

### Chạy ứng dụng Spring Boot

**DemoApplication.java:**

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        System.out.println("" Spring Boot Application Started...");
    }
}
```

> *Ghi chú của người dịch: dòng `System.out.println("" Spring Boot Application Started...");` có thừa một cặp dấu nháy nên không biên dịch được; đúng phải là `System.out.println("Spring Boot Application Started...");`.*

Giờ ta có thể chạy ứng dụng Spring Boot và kiểm thử các REST API bằng Postman để xác nhận ứng dụng hoạt động như mong đợi.

### Kiểm thử bằng Postman collection

http://localhost:8080/companies/3

![Testing](https://media.geeksforgeeks.org/wp-content/uploads/20250319151828913907/Testing.jpg)
*Kiểm thử bằng Postman*

### Bài liên quan

- [Postman cho phát triển API](https://write.geeksforgeeks.org/preview/6038799)

> *Ghi chú của người dịch: link "bài liên quan" trong bài gốc trỏ tới một trang xem trước nội bộ của GfG và có thể không truy cập được. Xem thêm [bài 08-14 về kiểm thử REST API](../08-spring-boot/08-14-testing-rest-apis.md).*
