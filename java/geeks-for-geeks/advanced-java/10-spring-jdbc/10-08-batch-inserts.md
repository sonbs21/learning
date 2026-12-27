# Spring JDBC – Batch Insert

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-jdbc-batch-inserts/

Xử lý theo lô (batch processing) là một kỹ thuật phổ biến để xử lý hiệu quả khối lượng dữ liệu lớn. Trong bài này, ta sẽ cài đặt batch insert với Spring JDBC trong một ứng dụng Spring Boot. Ngoài ra, ta sẽ đề cập đến các yếu tố ảnh hưởng hiệu năng và chiến lược tối ưu cho các thao tác theo lô.

#### Giới thiệu về batch insert

Batch insert trong Spring JDBC là việc chèn nhiều bản ghi vào cơ sở dữ liệu trong một thao tác duy nhất, thay vì chèn từng bản ghi một. Cách này cải thiện đáng kể hiệu năng, đặc biệt khi làm việc với tập dữ liệu lớn, nhờ giảm số lượt đi-về (round trip) giữa ứng dụng và cơ sở dữ liệu.

#### Batch insert hoạt động thế nào

Khi thực hiện batch insert, ứng dụng gom một tập các câu lệnh SQL insert vào một lô rồi gửi chúng tới máy chủ cơ sở dữ liệu trong một lần. Cơ sở dữ liệu xử lý các câu lệnh này cùng nhau, giảm chi phí phát sinh của từng thao tác insert riêng lẻ.

#### Các thành phần chính

Để cài đặt batch insert trong Spring JDBC, ta thường dùng các thành phần sau:

1. **JdbcTemplate:** đây là lớp trung tâm của module Spring JDBC, giúp đơn giản hóa các thao tác với cơ sở dữ liệu. Nó cung cấp nhiều phương thức để thực thi câu lệnh SQL, bao gồm cả các thao tác theo lô.
2. **BatchPreparedStatementSetter:** một interface dùng để gán giá trị tham số vào `PreparedStatement` cho mỗi phần tử trong lô. Nó có hai phương thức:
   - `setValues(PreparedStatement ps, int i)`: gán giá trị tham số vào `PreparedStatement` cho bản ghi ở vị trí `i`.
   - `getBatchSize()`: trả về tổng số bản ghi trong lô.

#### Lợi ích của batch insert

- **Giảm số lượt đi-về tới cơ sở dữ liệu:** gom nhiều lệnh insert vào một lô giúp giảm chi phí của nhiều lượt đi-về qua mạng giữa ứng dụng và cơ sở dữ liệu.
- **Cải thiện hiệu năng:** xử lý theo lô giúp giảm thời gian dành cho các thao tác với cơ sở dữ liệu, đặc biệt hữu ích với tập dữ liệu lớn.
- **Quản lý transaction:** các thao tác theo lô có thể chạy trong một transaction duy nhất, đảm bảo tính nguyên tử (atomicity) và nhất quán.
- **Dùng tài nguyên hiệu quả:** batch insert giúp dùng tài nguyên của cơ sở dữ liệu và máy chủ ứng dụng hiệu quả hơn, vì tốn ít tài nguyên hơn cho việc quản lý từng thao tác insert riêng lẻ.

### Cài đặt batch insert với Spring JDBC

Xét ví dụ cần chèn một danh sách nhân viên vào cơ sở dữ liệu. Thay vì chèn từng nhân viên một, ta có thể dùng batch insert để chèn tất cả nhân viên trong một lần gọi cơ sở dữ liệu.

#### Bước 1: Tạo ứng dụng Spring Boot

Bắt đầu bằng việc tạo một project Spring Boot mới. Bạn có thể dùng Spring Initializr hoặc IDE quen dùng để thiết lập project.

- Name: Spring-JDBC-Batch-inserts
- Language: Java
- Type: Gradle-Groovy
- Packaging: Jar

Nhấn nút **Next**.

![Project Metadata](https://media.geeksforgeeks.org/wp-content/uploads/20240807174114/batch1.png)

#### Bước 2: Thêm dependency

Hãy đảm bảo đã thêm các dependency sau:

- Spring Web
- Spring Data JPA
- Spring Data JDBC
- Lombok
- Spring Dev Tools

Nhấn nút **Create**.

![Add Dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20240807174136/batch2.png)

#### Bước 3: Cấu trúc project

Sau khi tạo project xong, cấu trúc thư mục sẽ như hình dưới đây:

![Project Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240807174152/batchfile.png)

#### Bước 4: Cấu hình application properties

Trong file `application.properties`, cấu hình các thiết lập cơ sở dữ liệu. Trong ví dụ này, ta dùng cơ sở dữ liệu H2 trong bộ nhớ.

```properties
spring.application.name=Spring-JDBC-Batch-inserts
spring.datasource.url=jdbc:mysql://localhost:3306/batchData
spring.datasource.username=root
spring.datasource.password=mypassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
```

*Ghi chú của người dịch: câu trên nói dùng H2, nhưng cấu hình thực tế là MySQL (`jdbc:mysql://localhost:3306/batchData`) và `build.gradle` cũng chỉ có `mysql-connector-j`. Bạn cần một máy chủ MySQL đang chạy có sẵn cơ sở dữ liệu `batchData`. Thêm nữa, MySQL Connector/J mặc định vẫn gửi từng câu `INSERT` một dù dùng `batchUpdate`; muốn driver thực sự gộp lô thì thêm `?rewriteBatchedStatements=true` vào URL.*

#### Bước 5: Tạo lớp entity `Employee`

Tạo lớp entity `Employee` đại diện cho bảng `employee` trong cơ sở dữ liệu MySQL của project Spring.

```java
package com.gfg.springjdbcbatchinserts;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String department;
    private double salary;
}
```

#### Bước 6: Tạo interface `EmployeeRepository`

Tạo interface `EmployeeRepository` cho các thao tác CRUD của ứng dụng Spring Boot.

```java
package com.gfg.springjdbcbatchinserts;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
```

*Ghi chú của người dịch: entity `Employee` và `EmployeeRepository` (JPA) chỉ được dùng để Hibernate tạo bảng `employee` nhờ `ddl-auto=update`; việc batch insert ở Bước 7 hoàn toàn dùng `JdbcTemplate`.*

#### Bước 7: Cài đặt logic batch insert

Tạo lớp `EmployeeService` dùng `JdbcTemplate` và `BatchPreparedStatementSetter` để cài đặt các thao tác theo lô của project Spring Boot.

```java
package com.gfg.springjdbcbatchinserts;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@Service
public class EmployeeService {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void batchInsert(List<Employee> employees) {
        String sql = "INSERT INTO employee (name, department, salary) VALUES (?, ?, ?)";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Employee employee = employees.get(i);
                ps.setString(1, employee.getName());
                ps.setString(2, employee.getDepartment());
                ps.setDouble(3, employee.getSalary());
            }

            @Override
            public int getBatchSize() {
                return employees.size();
            }
        });
    }
}
```

#### Bước 8: Tạo lớp `EmployeeController`

Tạo endpoint REST controller để xử lý các HTTP request gửi đến và kích hoạt thao tác batch insert của project Spring Boot.

```java
package com.gfg.springjdbcbatchinserts;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @PostMapping("/batch")
    public ResponseEntity<String> batchInsert(@RequestBody List<Employee> employees) {
        employeeService.batchInsert(employees);
        return ResponseEntity.ok("Batch insert completed");
    }
}
```

#### Bước 9: Lớp main

Không cần thay đổi gì trong lớp main.

```java
package com.gfg.springjdbcbatchinserts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringJdbcBatchInsertsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringJdbcBatchInsertsApplication.class, args);
	}

}
```

#### `build.gradle`:

```groovy
plugins {
	id 'java'
	id 'org.springframework.boot' version '3.3.2'
	id 'io.spring.dependency-management' version '1.1.6'
}

group = 'com.gfg'
version = '0.0.1-SNAPSHOT'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

configurations {
	compileOnly {
		extendsFrom annotationProcessor
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-data-jdbc'
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
	implementation 'org.springframework.boot:spring-boot-starter-web'
	compileOnly 'org.projectlombok:lombok'
	developmentOnly 'org.springframework.boot:spring-boot-devtools'
	runtimeOnly 'com.mysql:mysql-connector-j'
	annotationProcessor 'org.projectlombok:lombok'
	testImplementation 'org.springframework.boot:spring-boot-starter-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
	useJUnitPlatform()
}
```

#### Bước 10: Chạy ứng dụng

Khi project đã hoàn chỉnh, chạy ứng dụng và nó sẽ khởi động ở cổng 8080.

![Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240807174603/batchrun-compressed.jpg)

#### Bước 11: Kiểm tra endpoint

Bây giờ ta sẽ kiểm tra endpoint bằng công cụ Postman.

```
POST http://localhost:8080/employee/batch
```

*Ghi chú của người dịch: controller được map ở `@RequestMapping("/employees")`, nên URL đúng là `http://localhost:8080/employees/batch` (có chữ **s**); gọi `/employee/batch` sẽ nhận lỗi 404. Phần body là một mảng JSON, ví dụ `[{"name":"A","department":"IT","salary":1000}, …]`.*

##### Kết quả:

![batch Post request](https://media.geeksforgeeks.org/wp-content/uploads/20240807174701/batchpost-compressed.jpg)

#### Dữ liệu nhân viên trong cơ sở dữ liệu

![Employees Data in Database](https://media.geeksforgeeks.org/wp-content/uploads/20240807174722/batchdata.png)

### Phân tích và tối ưu hiệu năng

#### Batch insert so với insert thông thường

- **Batch insert:** gộp nhiều thao tác insert vào một lô giúp giảm số lần tương tác với cơ sở dữ liệu và cải thiện hiệu năng. Cách này đặc biệt hiệu quả với tập dữ liệu lớn.
- **Insert thông thường:** thực thi từng câu lệnh insert riêng lẻ làm tăng số lần tương tác với cơ sở dữ liệu và chi phí phát sinh, dẫn tới hiệu năng chậm hơn so với batch insert.

#### Các yếu tố cần cân nhắc về hiệu năng

- **Kích thước lô:** thử nghiệm với nhiều kích thước lô để tìm cấu hình tối ưu. Lô quá lớn có thể gây vấn đề về bộ nhớ, còn lô quá nhỏ có thể không tận dụng hết lợi ích hiệu năng.
- **Index của cơ sở dữ liệu:** index giúp truy vấn nhanh hơn nhưng có thể làm chậm thao tác insert. Hãy tối ưu index theo nhu cầu của ứng dụng.
- **Quản lý transaction:** bọc các thao tác theo lô trong một transaction để đảm bảo tính nguyên tử và nhất quán. Dùng annotation `@Transactional` của Spring để quản lý thao tác theo lô một cách hiệu quả.
- **Cấu hình cơ sở dữ liệu:** cấu hình cơ sở dữ liệu để xử lý thao tác theo lô hiệu quả. Một số cơ sở dữ liệu có thiết lập riêng để tối ưu xử lý theo lô.

### Kết luận

Làm theo các bước trên và dùng các đoạn code được cung cấp, bạn có thể thực hiện batch insert hiệu quả trong Spring JDBC, cải thiện đáng kể hiệu năng của các thao tác với cơ sở dữ liệu. Những cải tiến trong bài giúp ứng dụng của bạn duy trì hiệu năng tốt và có khả năng mở rộng.
