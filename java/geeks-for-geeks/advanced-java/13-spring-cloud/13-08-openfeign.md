# Spring Cloud – OpenFeign kèm project ví dụ

> Nguồn: https://www.geeksforgeeks.org/java/spring-cloud-openfeign-with-example-project/

OpenFeign là một project mã nguồn mở, ban đầu do Netflix phát triển và sau đó được chuyển cho cộng đồng mã nguồn mở. Nó là một REST client kiểu khai báo (declarative), cho phép lập trình viên viết HTTP client chỉ bằng cách tạo các interface Java. Spring Cloud tích hợp OpenFeign, nhờ đó gọi các [REST API](https://www.geeksforgeeks.org/node-js/rest-api-introduction/) do microservice hoặc ứng dụng bên thứ ba cung cấp trở nên rất tiện.

Với Feign, bạn không phải viết code lặp lại cho các lời gọi REST (như khi dùng `RestTemplate` hay `WebClient`). Thay vào đó, Spring tự động sinh phần cài đặt lúc runtime.

*Ghi chú của người dịch: mục lục GfG có hai mục "OpenFeign" và "Mini Project: OpenFeign with Example Project", nhưng cả hai đều trỏ tới bài này.*

### Tại sao dùng OpenFeign

- **Kiểu khai báo:** chỉ cần định nghĩa một interface và gắn các annotation mapping lên phương thức (`@GetMapping`, `@PostMapping`, …).
- Ít code lặp lại hơn so với `RestTemplate`.
- **Tích hợp với Spring Cloud:** làm việc liền mạch với service discovery (Eureka), Ribbon (cân bằng tải phía client) và các mẫu resilience.
- Code dễ đọc và dễ bảo trì.

*Ghi chú của người dịch: từ Spring Cloud 2020.0, OpenFeign dùng Spring Cloud LoadBalancer thay cho Ribbon (xem [13-07](13-07-spring-cloud-loadbalancer.md)).*

### Dependency cho OpenFeign

**Với Maven:**

Thêm dependency này vào file `pom.xml`.

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

**Với Gradle:**

Thêm các dòng sau vào file `build.gradle`.

```groovy
dependencies {
    implementation 'org.springframework.cloud:spring-cloud-starter-openfeign'
}
```

### Cách đưa Feign vào

Sau khi thêm thư viện, gắn annotation `@EnableFeignClients` lên lớp Application chính như sau:

```java
@SpringBootApplication
@EnableFeignClients
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

Tạo một interface, gắn `@FeignClient` và khai báo các phương thức gọi như sau:

```java
@FeignClient(name = "giveYourServiceName", url = "provideYourUrlHere", path = "provideYourContextPathHere")
public interface AddressClient {

    @GetMapping("/address/{id}")
    public ResponseEntity<AddressResponse> getAddressByEmployeeId(@PathVariable("id") int id);
}
```

Hãy hiểu toàn bộ bằng cách xây dựng hai project Spring Boot.

### Project ví dụ: Employee-Service và Address-Service

Trong project này, ta sẽ xây dựng hai microservice:

1. employee-service
2. address-service

*Ghi chú của người dịch (áp dụng cho cả bài): code trong bài **không biên dịch được** nếu chép nguyên, vì các lỗi sau (ghi chú lại tại từng chỗ):*

- *`EmployeeRepo` và `AddressRepo` dùng `@Repository` mà không import `org.springframework.stereotype.Repository`.*
- *Tên package không khớp với import: repository nằm trong package `...repository` nhưng service import `...repo.EmployeeRepo` / `...repo.AddressRepo`; `AddressClient` nằm trong `...feignclient` nhưng service import `...feignclients.AddressClient`.*
- *`EmployeeService` gán kết quả kiểu `ResponseEntity<AddressResponse>` vào biến kiểu `AddressResponse`.*

#### 1. Xây dựng Employee-Service từng bước

**Bước 1: Tạo project Spring Boot mới**

[Tạo một project Spring Boot](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/); với project này, chọn:

- Project: Maven
- Language: Java
- Packaging: Jar
- Java: 17

Chọn các dependency sau khi tạo project:

- Spring Boot DevTools
- Spring Data JPA
- MySQL Driver
- Spring Web
- OpenFeign

Tạo project và chạy nó trong IntelliJ IDEA theo bài viết trên.

**Lưu ý:** project này dùng cơ sở dữ liệu MySQL.

**Cấu trúc project:**

![Feignclient-1](https://media.geeksforgeeks.org/wp-content/uploads/20231216125346/Feignclient-1.png)

`pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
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
        <spring-cloud.version>2022.0.2</spring-cloud.version>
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
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-openfeign</artifactId>
        </dependency>

    </dependencies>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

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

**Bước 2: Thiết lập cơ sở dữ liệu**

Mở MySQL Workbench, tạo một schema tên `gfgmicroservicesdemo`, trong đó tạo bảng `employee` và thêm dữ liệu mẫu như hình dưới. Ở đây ta tạo 4 cột và thêm dữ liệu mẫu:

1. id
2. name
3. email
4. age

![Spring-Boot-Microservices-1](https://media.geeksforgeeks.org/wp-content/uploads/20231216125223/Spring-Boot-Microservices-1.png)

**Bước 3: `application.properties`**

Bây giờ thực hiện các thay đổi sau trong file [application.properties](https://www.geeksforgeeks.org/springboot/spring-boot-application-properties/).

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gfgmicroservicesdemo
spring.datasource.username=put your username here
spring.datasource.password=put your password here

spring.application.name=employee-service
server.port=8080

# Set Your Context Path Here
server.servlet.context-path=/employee-service
```

**Bước 4: Tạo lớp entity**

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

**Bước 5: Tạo interface repository**

Vào **src > main > java > repository**, tạo interface `EmployeeRepo` và đặt code dưới đây vào. Đây là repository, nơi ta viết code cho mọi thứ liên quan tới cơ sở dữ liệu.

```java
package com.gfg.employeaap.repository;

import com.gfg.employeaap.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface EmployeeRepo extends JpaRepository<Employee, Integer> {

}
```

*Ghi chú của người dịch: thiếu `import org.springframework.stereotype.Repository;`. Thực ra annotation này không cần thiết với interface kế thừa `JpaRepository`; có thể xóa luôn dòng `@Repository`.*

Để biết thêm về JpaRepository -> [JpaRepository](../09-spring-data-jpa/09-08-jparepository.md).

**Bước 6: Tạo các lớp response**

Vào **employee-service > src > main > java > response**, tạo lớp `AddressResponse` và đặt code dưới đây vào.

`AddressResponse.java`:

```java
package com.gfg.employeaap.response;

public class AddressResponse {

    private int id;
    private String city;
    private String state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
```

Vào **src > main > java > response**, tạo lớp `EmployeeResponse` và đặt code dưới đây vào.

`EmployeeResponse.java`:

```java
package com.gfg.employeaap.response;

public class EmployeeResponse {

    private int id;
    private String name;
    private String email;
    private String age;
  
    // Add AddressResponse Here
    private AddressResponse addressResponse;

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

    public AddressResponse getAddressResponse() {
        return addressResponse;
    }

    public void setAddressResponse(AddressResponse addressResponse) {
        this.addressResponse = addressResponse;
    }
}
```

**Bước 7: Feign client**

Vào **employee-service > src > main > java > feignclient**, tạo interface `AddressClient` và đặt code dưới đây vào.

```java
package com.gfg.employeaap.feignclient;

import com.gfg.employeaap.response.AddressResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "address-service", url = "http://localhost:8081", path = "/address-service")
public interface AddressClient {

    @GetMapping("/address/{id}")
    public ResponseEntity<AddressResponse> getAddressByEmployeeId(@PathVariable("id") int id);
}
```

*Ghi chú của người dịch: vì có thuộc tính `url`, Feign gọi thẳng `http://localhost:8081` và **không** dùng service discovery hay cân bằng tải. Muốn Feign tra Eureka và cân bằng tải giữa nhiều instance address-service, bỏ `url` (chỉ giữ `name = "address-service"`), đồng thời thêm Eureka client và LoadBalancer vào cả hai service.*

**Bước 8: Sửa lớp `EmployeeServiceApplication`**

Vào **employee-service > src > main > java > EmployeeServiceApplication** và gắn annotation `@EnableFeignClients`. Dưới đây là code đầy đủ của lớp `EmployeeServiceApplication`.

```java
package com.gfg.employeaap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class EmployeeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
```

**Bước 9: Tạo lớp service**

Bây giờ vào **employee-service > src > main > java > service > EmployeeService** và sửa lớp `EmployeeService` như dưới đây. Thêm code dưới đây vào lớp này.

Dưới đây là code đầy đủ của lớp `EmployeeService`.

```java
package com.gfg.employeaap.service;

import com.gfg.employeaap.entity.Employee;
import com.gfg.employeaap.feignclients.AddressClient;
import com.gfg.employeaap.response.AddressResponse;
import com.gfg.employeaap.response.EmployeeResponse;
import com.gfg.employeaap.repo.EmployeeRepo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepo employeeRepo;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private AddressClient addressClient;

    public EmployeeResponse getEmployeeById(int id) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        // map Employee -> EmployeeResponse
        EmployeeResponse employeeResponse = mapper.map(employee, EmployeeResponse.class);

        // fetch address using Feign client
        AddressResponse addressResponse = addressClient.getAddressByEmployeeId(id);
        employeeResponse.setAddressResponse(addressResponse);

        return employeeResponse;
    }
}
```

*Ghi chú của người dịch: ba lỗi biên dịch trong lớp này:*

- *`import com.gfg.employeaap.feignclients.AddressClient;` phải là `...feignclient.AddressClient` (không có `s`), khớp package ở Bước 7.*
- *`import com.gfg.employeaap.repo.EmployeeRepo;` phải là `...repository.EmployeeRepo`, khớp package ở Bước 5.*
- *`addressClient.getAddressByEmployeeId(id)` trả về `ResponseEntity<AddressResponse>`, nên phải viết `addressClient.getAddressByEmployeeId(id).getBody()` (hoặc đổi kiểu trả về trong `AddressClient` thành `AddressResponse`).*

**Bước 10: Tạo controller**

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

**Bước 11: Tạo lớp cấu hình**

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
    public ModelMapper modelMapperBean() {
        return new ModelMapper();
    }
}
```

#### 2. Xây dựng address-service từng bước

**Bước 1: Tạo project Spring Boot mới**

[Tạo một project Spring Boot](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/); với project này, chọn:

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

**Lưu ý:** project này dùng cơ sở dữ liệu MySQL.

**Bước 2: Thiết lập cơ sở dữ liệu**

Mở MySQL Workbench, tạo một schema tên `gfgmicroservicesdemo`, trong đó tạo bảng `address` và thêm dữ liệu mẫu như hình dưới.

**Bảng Address:**

Ở đây ta tạo 4 cột và thêm dữ liệu mẫu:

1. id
2. city
3. state
4. employee_id

**Lưu ý:** trong bảng Address, `employee_id` là một [khóa ngoại](https://www.geeksforgeeks.org/dbms/difference-between-primary-key-and-foreign-key/), nên hãy tạo cột này đúng như vậy. Ta sẽ thực hiện một [phép JOIN trong SQL](https://www.geeksforgeeks.org/sql/sql-join-set-1-inner-left-right-and-full-joins/) trong câu native query. Vì vậy hãy tạo bảng cẩn thận.

![Spring-Boot-Native-Query-1](https://media.geeksforgeeks.org/wp-content/uploads/20231216125451/Spring-Boot-Native-Query-1.png)

Trước khi chuyển sang IntelliJ IDEA, hãy xem toàn bộ cấu trúc project cho các microservice của ta.

![Spring-Boot-Native-Query-2](https://media.geeksforgeeks.org/wp-content/uploads/20231216125510/Spring-Boot-Native-Query-2.png)

`pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.0.2</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.gfg.addressapp</groupId>
    <artifactId>address-service</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>address-service</name>
    <description>Address Service</description>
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

**Bước 3: `application.properties`**

Bây giờ thực hiện các thay đổi sau trong file [application.properties](https://www.geeksforgeeks.org/springboot/spring-boot-application-properties/).

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gfgmicroservicesdemo
spring.datasource.username=put your username here
spring.datasource.password=put your password here

spring.application.name=address-service
server.port=8081
server.servlet.context-path=/address-service
```

**Bước 4: Tạo lớp entity**

Vào **src > main > java > entity**, tạo lớp `Address` và đặt code dưới đây vào. Đây là lớp model.

```java
package com.gfg.addressapp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "address")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
```

**Bước 5: Tạo interface repository**

Vào **src > main > java > repository**, tạo interface `AddressRepo` và đặt code dưới đây vào. Đây là repository, nơi ta viết code cho mọi thứ liên quan tới cơ sở dữ liệu.

```java
package com.gfg.addressapp.repository;
import com.gfg.addressapp.entity.Address;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface AddressRepo extends JpaRepository<Address, Integer> {

    @Query(
        nativeQuery = true,
        value
        = "SELECT ea.id, ea.city, ea.state FROM gfgmicroservicesdemo.address ea join gfgmicroservicesdemo.employee e on e.id = ea.employee_id where ea.employee_id=:employeeId")
       Optional<Address> findAddressByEmployeeId(@Param("employeeId") int employeeId);
}
```

*Ghi chú của người dịch: cũng thiếu `import org.springframework.stereotype.Repository;` như `EmployeeRepo`. Câu native query chọn các cột `id, city, state`, khớp với các trường của entity `Address` nên Hibernate ánh xạ được; phép JOIN với `employee` chỉ để đảm bảo nhân viên tồn tại, vì điều kiện `ea.employee_id = :employeeId` tự nó đã đủ.*

**Lưu ý:** xem bài này để biết thêm về [JpaRepository](../09-spring-data-jpa/09-08-jparepository.md).

**Bước 6: Tạo lớp `AddressResponse`**

Vào **src > main > java > response**, tạo lớp `AddressResponse` và đặt code dưới đây vào.

```java
package com.gfg.addressapp.response;

public class AddressResponse {

    private int id;
    private String city;
    private String state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
```

**Bước 7: Tạo lớp service**

Vào **src > main > java > service**, tạo lớp `AddressService` và đặt code dưới đây vào. Đây là lớp service, nơi ta viết logic nghiệp vụ.

```java
package com.gfg.addressapp.service;

import com.gfg.addressapp.entity.Address;
import com.gfg.addressapp.repo.AddressRepo;
import com.gfg.addressapp.response.AddressResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressService {

    @Autowired
    private AddressRepo addressRepo;

    @Autowired
    private ModelMapper mapper;

    public AddressResponse findAddressByEmployeeId(int employeeId) {
        Address address = addressRepo.findAddressByEmployeeId(employeeId)
                .orElseThrow(() -> new RuntimeException("Address not found for employeeId: " + employeeId));

        // map Address → AddressResponse
        return mapper.map(address, AddressResponse.class);
    }
}
```

*Ghi chú của người dịch: `import com.gfg.addressapp.repo.AddressRepo;` phải là `...repository.AddressRepo`, khớp package ở Bước 5.*

**Bước 8: Tạo Address controller**

Vào **src > main > java > controller**, tạo lớp `AddressController` và đặt code dưới đây vào. Ở đây ta tạo endpoint `/address/{employeeId}` để tìm địa chỉ theo `employee_id`. Đó là lý do ta tạo khóa ngoại trong bảng Address và thực hiện phép JOIN trong native query để có kết quả mong muốn.

```java
package com.gfg.addressapp.controller;

import com.gfg.addressapp.response.AddressResponse;
import com.gfg.addressapp.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping("/address/{employeeId}")
    public ResponseEntity<AddressResponse> getAddressByEmployeeId(@PathVariable("employeeId") int employeeId) {
        AddressResponse addressResponse = addressService.findAddressByEmployeeId(employeeId);
        return ResponseEntity.status(HttpStatus.OK).body(addressResponse);
    }

}
```

**Bước 9: Tạo lớp cấu hình**

Vào **src > main > java > configuration**, tạo lớp `AddressConfig` và đặt code dưới đây vào.

```java
package com.gfg.addressapp.configuration;

import com.gfg.addressapp.service.AddressService;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AddressConfig {

    @Bean
    public ModelMapper modelMapperBean() {
        return new ModelMapper();
    }

}
```

**Lưu ý:** để biết thêm về annotation `@Configuration` và `@Bean`:

- [Spring @Configuration Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-configuration-annotation-with-example/)
- [Spring @Bean Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-bean-annotation-with-example/)

#### Chạy cả hai microservice Address và Employee

Bây giờ chạy cả hai microservice Address và Employee. Nếu mọi thứ ổn, bạn sẽ thấy màn hình sau trong console. Xem hình dưới.

- Chạy address-service ở cổng 8081.
- Chạy employee-service ở cổng 8080.

![microservice-communication-2](https://media.geeksforgeeks.org/wp-content/uploads/20231216125655/microservice-communication-2.jpg)

#### Kiểm thử endpoint bằng Postman

Bây giờ mở Postman và gọi URL sau:

```
GET: http://localhost:8080/employee-service/employees/2
```

Bạn sẽ nhận được response sau:

```json
{
    "id": 2,
    "name": "Asish",
    "email": "asis@gmail",
    "age": "30",
    "addressResponse": {
        "id": 1,
        "city": "BLS",
        "state": "Odisha"
    }
}
```

Xem hình dưới.

![microservice-communication-3](https://media.geeksforgeeks.org/wp-content/uploads/20231216125813/microservice-communication-3.png)

Với thiết lập này, employee-service lấy thông tin nhân viên và gọi address-service qua Feign Client để lấy thông tin địa chỉ.

#### Bài viết liên quan

- [Spring @Configuration Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-configuration-annotation-with-example/)
- [Spring @Bean Annotation with Example](https://www.geeksforgeeks.org/springboot/spring-bean-annotation-with-example/)
