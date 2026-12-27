# Ví dụ Java Spring Boot Microservices – hướng dẫn từng bước

> Nguồn: https://www.geeksforgeeks.org/springboot/java-spring-boot-microservices-example-step-by-step-guide/

[Microservices](https://www.geeksforgeeks.org/system-design/microservices/) là một cách tiếp cận kiến trúc để xây dựng ứng dụng như một tập hợp các service nhỏ, gắn kết lỏng (loosely coupled), trong đó mỗi service xử lý độc lập một chức năng nghiệp vụ cụ thể. Spring Boot được dùng rộng rãi để phát triển microservices nhờ tính đơn giản, nhanh và có sẵn các tính năng sẵn sàng cho production.

- Mỗi microservice độc lập và tập trung vào một chức năng nghiệp vụ duy nhất
- Các service giao tiếp bằng giao thức nhẹ như HTTP qua các API đơn giản
- Spring Boot giúp phát triển nhanh các microservice có khả năng mở rộng và hiệu quả

### Hướng dẫn từng bước

#### Bước 1: Tạo project Spring Boot mới

Để tạo một project Spring Boot mới, xem bài [How to Create a Spring Boot Project in Spring Initializr and Run it in IntelliJ IDEA](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/). Với project này, chọn:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Chọn các dependency sau khi tạo project:

- Spring Boot DevTools
- Spring Data JPA
- MySQL Driver
- Spring Web

Tạo project và chạy nó trong IntelliJ IDEA theo bài viết trên.

**Lưu ý:** project này dùng cơ sở dữ liệu **MySQL**.

*Ghi chú của người dịch: code ở Bước 7 và Bước 9 dùng ModelMapper, nên cần thêm dependency `org.modelmapper:modelmapper` (có trong `pom.xml` đầy đủ ở cuối bài) dù Initializr không có lựa chọn này.*

#### Bước 2: Tạo schema trong MySQL Workbench

Mở **MySQL Workbench**, tạo một schema tên **gfgmicroservicesdemo**, trong đó tạo bảng **employee** và thêm dữ liệu mẫu như hình dưới. Ở đây ta tạo 4 cột và thêm dữ liệu mẫu:

1. id
2. name
3. email
4. age

![Spring-Boot-Microservices-1-(2)](https://media.geeksforgeeks.org/wp-content/uploads/20231215180836/Spring-Boot-Microservices-1-(2).png)

Bây giờ ta sẽ lấy dữ liệu nhân viên từ bảng Employee trong project Spring Boot. Để làm vậy, làm theo các bước sau. Trước khi chuyển sang IntelliJ IDEA, hãy xem toàn bộ cấu trúc project cho microservice của ta.

![Spring-Boot-Microservices-3](https://media.geeksforgeeks.org/wp-content/uploads/20231216214737/Spring-Boot-Microservices-3.png)

#### Bước 3: Sửa file `application.properties`

Bây giờ thực hiện các thay đổi sau trong file [application.properties](https://www.geeksforgeeks.org/springboot/spring-boot-application-properties/).

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gfgmicroservicesdemo
spring.datasource.username=put your username here
spring.datasource.password=put your password here
```

Bạn cũng có thể xem hình dưới:

![Spring-Boot-Microservices-21](https://media.geeksforgeeks.org/wp-content/uploads/20231217232924/Spring-Boot-Microservices-21.png)

#### Bước 4: Tạo lớp entity/model

Vào **src > main > java > entity**, tạo lớp `Employee` và đặt code dưới đây vào. Đây là lớp model.

```java
package com.gfg.employeaap.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "age")
    private String age;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }
}
```

#### Bước 5: Tạo interface repository

Vào **src > main > java > repository**, tạo interface `EmployeeRepo` và đặt code dưới đây vào. Đây là repository, nơi ta viết code cho mọi thứ liên quan tới cơ sở dữ liệu.

```java
package com.gfg.employeaap.repository;

import com.gfg.employeaap.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepo extends JpaRepository<Employee, Integer> {

}
```

**Lưu ý:** xem bài này để biết thêm về [JpaRepository](../09-spring-data-jpa/09-08-jparepository.md).

#### Bước 6: Tạo lớp `EmployeeResponse`

Vào **src > main > java > response**, tạo lớp `EmployeeResponse` và đặt code dưới đây vào.

```java
package com.gfg.employeaap.response;

public class EmployeeResponse {

    private int id;
    private String name;
    private String email;
    private String age;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }
}
```

#### Bước 7: Tạo lớp service

Vào **src > main > java > service**, tạo lớp `EmployeeService` và đặt code dưới đây vào. Đây là lớp service, nơi ta viết logic nghiệp vụ.

```java
package com.gfg.employeaap.service;

import com.gfg.employeaap.entity.Employee;
import com.gfg.employeaap.repository.EmployeeRepo;
import com.gfg.employeaap.response.EmployeeResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

public class EmployeeService {

    @Autowired
    private EmployeeRepo employeeRepo;

    @Autowired
    private ModelMapper mapper;

    public EmployeeResponse getEmployeeById(int id) {
        Optional<Employee> employee = employeeRepo.findById(id);
        EmployeeResponse employeeResponse = mapper.map(employee, EmployeeResponse.class);
        return employeeResponse;
    }

}
```

*Ghi chú của người dịch:*

- *Code đưa thẳng `Optional<Employee>` vào `mapper.map(...)`, chứ không đưa đối tượng `Employee` bên trong. `Optional` không có các getter `getId()`, `getName()`, … nên ModelMapper không có gì để ánh xạ đúng ý; khi id không tồn tại, hàm cũng không báo lỗi. Cách đúng là lấy `Employee` ra trước, như phiên bản ở bài [OpenFeign](../13-spring-cloud/13-08-openfeign.md):*

```java
Employee employee = employeeRepo.findById(id)
        .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
EmployeeResponse employeeResponse = mapper.map(employee, EmployeeResponse.class);
```

- *Lớp này không có `@Service`; nó vẫn thành bean nhờ phương thức `@Bean employeeBean()` ở Bước 9. Chỉ dùng một trong hai cách: nếu thêm `@Service` thì phải bỏ `employeeBean()`, nếu không sẽ có hai bean cùng kiểu và `@Autowired` trong controller báo lỗi.*

#### Bước 8: Tạo Employee controller

Vào **src > main > java > controller**, tạo lớp `EmployeeController` và đặt code dưới đây vào. Ở đây ta tạo endpoint `/employees/{id}` để tìm nhân viên theo id.

```java
package com.gfg.employeaap.controller;

import com.gfg.employeaap.response.EmployeeResponse;
import com.gfg.employeaap.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/employees/{id}")
    private ResponseEntity<EmployeeResponse> getEmployeeDetails(@PathVariable("id") int id) {
        EmployeeResponse employee = employeeService.getEmployeeById(id);
        return ResponseEntity.status(HttpStatus.OK).body(employee);
    }

}
```

#### Bước 9: Tạo lớp cấu hình

Vào **src > main > java > configuration**, tạo lớp `EmployeeConfig` và đặt code dưới đây vào.

```java
package com.gfg.employeaap.configuration;

import com.gfg.employeaap.service.EmployeeService;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmployeeConfig {

    @Bean
    public EmployeeService employeeBean() {
        return new EmployeeService();
    }

    @Bean
    public ModelMapper modelMapperBean() {
        return new ModelMapper();
    }

}
```

**Lưu ý:** bạn có thể tham khảo hai bài sau:

- [Spring @Configuration Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-configuration-annotation-with-example/)
- [Spring @Bean Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-bean-annotation-with-example/)

Trước khi chạy microservice, dưới đây là file **pom.xml** đầy đủ. Hãy đối chiếu xem bạn có thiếu dependency nào không.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
                        https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.2</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.gfg.employeaap</groupId>
    <artifactId>employee-service</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>employee-service</name>
    <description>Employee Service</description>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.modelmapper</groupId>
            <artifactId>modelmapper</artifactId>
            <version>3.1.1</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

#### Bước 10: Chạy Employee microservice

Để chạy Employee microservice, mở **src > main > java > EmployeeServiceApplication** và bấm nút Run. Nếu mọi thứ ổn, bạn sẽ thấy màn hình sau trong console. Xem hình dưới.

![Spring-Boot-Microservices-4](https://media.geeksforgeeks.org/wp-content/uploads/20231217233128/Spring-Boot-Microservices-4.jpg)

#### Bước 11: Kiểm thử endpoint bằng Postman

Bây giờ mở Postman và gọi URL sau:

```
GET: http://localhost:8080/employees/1
```

Bạn sẽ nhận được response sau:

```json
{
    "id": 1,
    "name": "Amiya",
    "email": "ar@gmail",
    "age": "25"
}
```

Xem hình dưới:

![Spring-Boot-Microservices-5](https://media.geeksforgeeks.org/wp-content/uploads/20231217233244/Spring-Boot-Microservices-5.png)

Đó là cách ta xây dựng **Employee microservice** bằng Java và Spring Boot. Bạn cũng có thể thiết kế mọi endpoint và viết mọi logic nghiệp vụ, logic cơ sở dữ liệu, … trong các file tương ứng.
