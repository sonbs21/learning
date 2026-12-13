# Spring Cloud – Theo dõi các service bằng Zipkin

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-cloud-tracing-services-with-zipkin/

Spring Cloud cho phép distributed tracing (truy vết phân tán) trong các ứng dụng Spring Boot bằng cách tích hợp với Zipkin, một công cụ mã nguồn mở để theo dõi request đi qua các microservice. Nó giúp lập trình viên giám sát luồng request, phát hiện các vấn đề độ trễ và gỡ lỗi các điểm nghẽn hiệu năng một cách hiệu quả.

- Theo dõi toàn bộ luồng request từ đầu đến cuối qua nhiều microservice bằng các khái niệm trace và span.
- Giúp xác định điểm nghẽn hiệu năng và vấn đề độ trễ trong hệ thống phân tán.
- Cung cấp một dashboard trực quan (Zipkin UI) để phân tích và gỡ lỗi việc thực thi request.

### Các khái niệm cốt lõi trong distributed tracing

Các khái niệm sau giúp hiểu cách request được theo dõi và giám sát qua nhiều microservice bằng Zipkin:

- **Trace:** biểu diễn toàn bộ hành trình của một request khi nó đi qua nhiều service. Một trace gồm nhiều span.
- **Trace ID:** định danh duy nhất gán cho mỗi trace, dùng chung cho mọi span trong trace đó.
- **Span ID:** định danh duy nhất cho mỗi span trong một trace.
- **Parent Span ID:** xác định span cha, giúp thiết lập quan hệ phân cấp giữa các span.
- **Trace Context:** truyền thông tin truy vết (như Trace ID và Span ID) qua các service khác nhau.
- **Sampler:** quyết định request nào được truy vết, giúp kiểm soát chi phí và hiệu năng của việc truy vết.
- **Reporter:** gửi dữ liệu span đã thu thập tới Zipkin để lưu trữ và phân tích.
- **Span:** biểu diễn một đơn vị công việc trong một trace. Nó chứa thông tin như tên thao tác, thời điểm bắt đầu và kết thúc, metadata và các lời gọi xuống phía sau.
- **Zipkin UI Dashboard:** giao diện web để trực quan hóa các trace, phân tích hiệu năng và gỡ lỗi hệ thống phân tán.

### Các bước cài đặt distributed tracing với Zipkin

Làm theo các bước sau để cài đặt một Employee Data Service đơn giản, tích hợp với Zipkin để truy vết phân tán.

#### Bước 1: Tạo project Spring Boot

Dùng IntelliJ IDEA hoặc Spring Initializr để tạo một project Spring Boot mới với các dependency sau:

- Spring Web
- Spring Data MongoDB
- Spring Boot DevTools
- Spring Boot Actuator
- Zipkin

#### Bước 2: Thêm các dependency Zipkin

Thêm các dependency cần thiết để bật distributed tracing với Zipkin.

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

#### Bước 3: Cấu hình MongoDB và Zipkin

Mở `src/main/resources/application.properties` và thêm các cấu hình sau:

- `spring.zipkin.base-url`: trỏ tới Zipkin server.
- `spring.sleuth.sampler.probability`: tỷ lệ request được truy vết (1.0 = 100%).

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/Registration

# Zipkin Configuration
spring.zipkin.base-url=http://localhost:9411
spring.sleuth.sampler.probability=1.0
```

*Ghi chú của người dịch: bài trộn hai thế hệ. Dependency ở Bước 2 là Micrometer Tracing (Spring Boot 3), nhưng hai thuộc tính `spring.zipkin.*` và `spring.sleuth.*` thuộc Spring Cloud Sleuth (Spring Boot 2) và bị Boot 3 **bỏ qua**. Hệ quả: sampling giữ mặc định 10% (`management.tracing.sampling.probability` mặc định `0.1`), nên phần lớn request sẽ không xuất hiện trong Zipkin. Với Boot 3, dùng:*

```properties
management.tracing.sampling.probability=1.0
management.zipkin.tracing.endpoint=http://localhost:9411/api/v2/spans
```

*Với Spring Boot 4, thuộc tính endpoint đổi thành `management.tracing.export.zipkin.endpoint` và dependency được gom thành `spring-boot-starter-zipkin`. Endpoint mặc định đã là `http://localhost:9411/api/v2/spans`, nên khi Zipkin chạy trên máy cục bộ thì chỉ cần dòng sampling.*

#### Bước 4: Chạy Zipkin server

Tải file JAR của Zipkin từ trang chính thức [Zipkin GitHub releases](https://github.com/openzipkin/zipkin).

- Chạy lệnh sau trong terminal.
- Zipkin server mặc định chạy ở cổng 9411.

```
java -jar zipkin-server-3.0.6-exec.jar
```

Kiểm tra bằng cách truy cập [http://localhost:9411](http://localhost:9411); trang này mở Zipkin Dashboard.

![Zipkin dashboard](https://media.geeksforgeeks.org/wp-content/uploads/20240215165048/zipkindashboard.png)

#### Bước 5: Tạo entity Employee

Định nghĩa cấu trúc document MongoDB để lưu dữ liệu nhân viên.

```java
package com.example.zipkindemoproject;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Employee {

    @Id
    private String id;
    private String fullName;
    private String department;
    private String role;
    private String experience;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
}
```

#### Bước 6: Tạo repository

Tạo một interface repository để thực hiện các thao tác với cơ sở dữ liệu MongoDB.

```java
package com.example.zipkindemoproject;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepo extends MongoRepository<Employee, String> {
}
```

#### Bước 7: Tạo tầng service

Cài đặt logic nghiệp vụ để xử lý các thao tác với dữ liệu nhân viên.

```java
package com.example.zipkindemoproject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepo repository;

    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    public Employee saveEmployee(Employee employee) {
        return repository.save(employee);
    }
}
```

#### Bước 8: Tạo controller

Cung cấp các REST API để làm việc với dữ liệu nhân viên.

```java
package com.example.zipkindemoproject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @GetMapping
    public List<Employee> getAllEmployees() {
        return service.getAllEmployees();
    }

    @PostMapping("/create")
    public Employee createEmployee(@RequestBody Employee employee) {
        return service.saveEmployee(employee);
    }
}
```

#### Bước 9: Tạo lớp main

Định nghĩa lớp main để khởi động ứng dụng Spring Boot.

```java
package com.example.zipkindemoproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import zipkin2.server.internal.EnableZipkinServer;

@SpringBootApplication
public class ZipkinDemoProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZipkinDemoProjectApplication.class, args);
    }
}
```

*Ghi chú của người dịch: dòng `import zipkin2.server.internal.EnableZipkinServer;` thừa và gây lỗi biên dịch, vì lớp này thuộc Zipkin server (không có trong các dependency ở Bước 2), đồng thời không được dùng. Cần xóa dòng này. Zipkin server được chạy riêng bằng file JAR ở Bước 4.*

#### Bước 10: Chạy ứng dụng

Chạy ứng dụng như một Spring Boot App. Ứng dụng khởi động ở cổng 8080 và Zipkin server chạy ở cổng 9411.

![Zipkin Application Started](https://media.geeksforgeeks.org/wp-content/uploads/20240215163657/zipapplicationrun-compressed.jpg)

#### Bước 11: Kiểm thử các API

Dùng các công cụ như Postman để gửi request và kiểm tra chức năng của API.

**Request POST:**

```
http://localhost:8080/employees/create
```

**Request GET:**

```
http://localhost:8080/employees
```

![API runs in POSTMAN](https://media.geeksforgeeks.org/wp-content/uploads/20240215164234/zipkinpostman.png)

#### Bước 12: Kiểm tra Zipkin Dashboard

Sau khi gửi các request, mở [http://localhost:9411](http://localhost:9411) để xem các trace trong Zipkin Dashboard. Bạn sẽ thấy các thông tin như:

![Request in Zipkin dashboard](https://media.geeksforgeeks.org/wp-content/uploads/20240215164413/zipkinoutput.png)

Zipkin có thể truy vết mọi thông tin của request, hiển thị tên service, tên span, span ID, parent ID và mọi chi tiết của request.

![Zipkin Dashboard Output](https://media.geeksforgeeks.org/wp-content/uploads/20240215165552/zipout2-compressed.jpg)

*Ghi chú của người dịch: ví dụ chỉ có một service, nên mỗi trace chỉ gồm các span bên trong service đó (request HTTP và lời gọi MongoDB); muốn thấy trace đi qua nhiều service thì cần ít nhất hai service gọi nhau (ví dụ project OpenFeign ở bài [13-08](13-08-openfeign.md)) cùng bật tracing.*
