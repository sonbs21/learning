# Spring Boot – Quản lý transaction bằng annotation `@Transactional`

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-transaction-management-using-transactional-annotation/

Transaction đảm bảo nhiều thao tác với cơ sở dữ liệu được thực thi như một đơn vị duy nhất, giữ cho dữ liệu nhất quán và toàn vẹn. Trong Spring Boot, việc quản lý transaction được đơn giản hóa nhờ `@Transactional`, annotation này tự động xử lý commit và rollback.

- Đảm bảo thực thi theo kiểu "tất cả hoặc không gì cả" (commit hoặc rollback)
- Dùng `@Transactional` để tự động hóa việc xử lý transaction
- Loại bỏ code quản lý transaction thủ công

*Ghi chú của người dịch: bài này nằm trong mục AOP vì `@Transactional` được cài đặt bằng chính cơ chế AOP proxy của Spring: proxy mở transaction trước khi gọi phương thức và commit/rollback sau đó, giống một around advice. Hệ quả là các giới hạn của proxy cũng áp dụng ở đây: lời gọi từ bên trong cùng lớp (`this.otherMethod()`) không đi qua proxy nên `@Transactional` của phương thức được gọi không có tác dụng.*

### Quản lý transaction

Quản lý transaction là quá trình điều phối các thao tác với cơ sở dữ liệu sao cho tuân theo các tính chất ACID:

1. **Atomicity (tính nguyên tử):** tất cả hoặc không gì cả.
2. **Consistency (tính nhất quán):** cơ sở dữ liệu luôn hợp lệ trước và sau transaction.
3. **Isolation (tính cô lập):** các transaction chạy đồng thời không ảnh hưởng lẫn nhau.
4. **Durability (tính bền vững):** các thay đổi vẫn còn kể cả khi hệ thống gặp sự cố.

**Ví dụ:** trong một hệ thống ngân hàng, khi bạn chuyển tiền:

- Trừ tiền ở một tài khoản.
- Cộng tiền vào tài khoản khác.

Cả hai thao tác phải cùng thành công hoặc cùng thất bại.

### Annotation `@Transactional`

Annotation `@Transactional`:

- Tự động bắt đầu một transaction khi phương thức được gọi.
- Commit transaction nếu phương thức hoàn thành thành công.
- Rollback transaction nếu có runtime exception xảy ra.
- Giảm code xử lý transaction lặp lại.

*Ghi chú của người dịch: mặc định chỉ `RuntimeException` và `Error` mới gây rollback; checked exception (ví dụ `IOException`) thì transaction vẫn **commit**. Đó là lý do bài dùng `@Transactional(rollbackFor = Exception.class)`.*

**Lưu ý:** nếu bạn dùng `spring-boot-starter-data-jpa`, Spring Boot tự cấu hình việc quản lý transaction, nên không cần `@EnableTransactionManagement`. Chỉ thêm nó nếu bạn không dùng JPA starter hoặc cần quản lý transaction tùy biến.

### Cấu hình transaction trong Spring Boot

Trong ví dụ này, ta tạo một ứng dụng lưu thông tin người dùng (nhân viên) cùng thông tin địa chỉ của họ, và dùng cơ chế quản lý transaction của Spring để giải quyết vấn đề transaction bị đứt giữa chừng.

#### Triển khai quản lý transaction từng bước

#### Bước 1: Tạo project Spring Boot

Tạo một project Spring Boot bằng Spring Initializr. Chọn:

- Project: Maven
- Spring Boot: 3.x
- Dependencies: Spring Web, Spring Data JPA, MySQL Driver, Lombok

#### Bước 2: Thêm dependency

Ta thêm các dependency cần thiết cho ứng dụng Spring Boot.

![Add Dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20230114201722/Fig72-(1).jpg)

#### Bước 3: Cấu hình cơ sở dữ liệu

Bây giờ ta cấu hình cơ sở dữ liệu cho ứng dụng. Ta dùng cấu hình sau và thêm vào file `application.properties`.

```properties
server.port=9090

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/employee_db
spring.datasource.username=root
spring.datasource.password=root

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL57Dialect
```

**Lưu ý:** hãy điền username, password và đường dẫn cơ sở dữ liệu của bạn.

*Ghi chú của người dịch: với Spring Boot 3 (Hibernate 6), các dialect theo phiên bản như `MySQL57Dialect` đã bị deprecated; Hibernate tự nhận dạng phiên bản MySQL, nên có thể bỏ hẳn dòng `dialect` hoặc dùng `org.hibernate.dialect.MySQLDialect`.*

#### Bước 4: Tạo các lớp model

Ta tạo hai lớp model: `Employee` và `Address` với quan hệ `@OneToOne`.

`Employee.java`:

```java
package com.example.transactionmanagement.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emp_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String name;
}
```

**Giải thích:** biểu diễn entity `Employee` và ánh xạ nó vào cơ sở dữ liệu, có quan hệ một-một với `Address`.

*Ghi chú của người dịch: thực ra `Employee` không có trường nào trỏ tới `Address`; quan hệ chỉ được khai báo một chiều ở phía `Address` (cột khóa ngoại `employee_id` trong bảng `add_info`).*

`Address.java`:

```java
package com.example.transactionmanagement.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "add_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Address {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String address;
  
    // One-to-one mapping: one employee has one address
    @OneToOne
    private Employee employee;
}
```

**Giải thích:** biểu diễn entity `Address`, liên kết với `Employee` qua ánh xạ một-một.

#### Bước 5: Tạo tầng repository

Ở bước này, ta tạo tầng repository. Ta tạo `EmployeeRepository` và `AddressRepository`, kế thừa `JpaRepository<T, ID>` để thực hiện các truy vấn liên quan tới cơ sở dữ liệu.

`EmployeeRepository.java`:

```java
package com.example.transactionmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.transactionmanagement.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}
```

**Giải thích:** cung cấp các thao tác CRUD cho `Employee` bằng Spring Data JPA.

`AddressRepository.java`:

```java
package com.example.transactionmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.transactionmanagement.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
```

#### Bước 6: Tạo tầng service

Ta có thể dùng annotation `@Transactional` ở tầng service, nơi làm việc với cơ sở dữ liệu. Ở bước này, ta tạo tầng service cho ứng dụng và thêm logic nghiệp vụ. Ta tạo hai lớp `EmployeeService` và `AddressService`. Trong lớp `EmployeeService`, ta cố ý ném một exception.

`EmployeeService.java`:

```java
package com.example.transactionmanagement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.transactionmanagement.model.Address;
import com.example.transactionmanagement.model.Employee;
import com.example.transactionmanagement.repository.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private AddressService addressService;
    
    @Transactional(rollbackFor = Exception.class)
    public Employee addEmployee(Employee employee) throws Exception {
        Employee employeeSavedToDB = this.employeeRepository.save(employee);
        
        // Create address for employee
        Address address = new Address();
        address.setAddress("Varanasi");
        address.setEmployee(employee);
        
        // This may throw an exception intentionally for testing rollback
        if (employee.getName().equalsIgnoreCase("error")) {
            throw new RuntimeException("Simulated Exception: Forcing rollback!");
        }
        
        this.addressService.addAddress(address);
        return employeeSavedToDB;
    }
}
```

**Giải thích:** chứa logic nghiệp vụ và dùng `@Transactional` để đảm bảo các thao tác trên `Employee` và `Address` là nguyên tử.

`AddressService.java`:

```java
package com.example.transactionmanagement.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.transactionmanagement.model.Address;
import com.example.transactionmanagement.repository.AddressRepository;

@Service
public class AddressService {
    
    @Autowired
    private AddressRepository addressRepository;
    
    public Address addAddress(Address address) {
        return this.addressRepository.save(address);
    }
}
```

**Giải thích:** xử lý logic nghiệp vụ liên quan đến thao tác với `Address`.

#### Bước 7: Tạo controller

Ở bước này, ta tạo controller cho ứng dụng. Ta tạo một lớp Controller và thêm mọi mapping vào đó.

`Controller.java`:

```java
package com.example.transactionmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.transactionmanagement.model.Employee;
import com.example.transactionmanagement.service.EmployeeService;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    @PostMapping("/add")
    public ResponseEntity<?> saveEmployee(@RequestBody Employee employee) {
        try {
            Employee employeeSaved = employeeService.addEmployee(employee);
            return ResponseEntity.ok(employeeSaved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transaction failed: " + e.getMessage());
        }
    }
}
```

**Giải thích:** cung cấp REST API để xử lý request từ client cho các thao tác với `Employee` và `Address`.

*Ghi chú của người dịch: lớp public tên `EmployeeController` nên file phải đặt tên `EmployeeController.java`, không phải `Controller.java`.*

#### Bước 8: Bật quản lý transaction trong lớp main

`TransactionManagementApplication.java`:

```java
package com.example.transactionmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class TransactionManagementApplication{

    public static void main(String[] args) {
        SpringApplication.run(TransactionManagementApplication.class, args);
    }
}
```

**Giải thích:** đây là lớp Spring Boot chính, khởi động ứng dụng và bật quản lý transaction bằng `@EnableTransactionManagement`.

#### Bước 9: Chạy ứng dụng

Ở bước này, ta chạy ứng dụng. Khi chạy, nhờ ánh xạ của Hibernate, các bảng cần thiết sẽ được tạo trong cơ sở dữ liệu.

![Output_screen](https://media.geeksforgeeks.org/wp-content/uploads/20230115141426/Fig74.jpg)

**Giải thích:** Spring Boot tự sinh schema cơ sở dữ liệu và thiết lập các quan hệ khi ứng dụng khởi động.

Như thấy trong log, bảng đã được tạo. Ta cũng có thể xác nhận bằng cách xem trong cơ sở dữ liệu.

![Database_logs](https://media.geeksforgeeks.org/wp-content/uploads/20230115141702/Fig75.jpg)

#### Bước 10: Kiểm thử ứng dụng

1. Dùng Postman gửi request: `POST http://localhost:9090/api/employee/add`
2. Body (JSON):

```json
{
    "name": "ankur"
}
```

![Adding Employee_postman](https://media.geeksforgeeks.org/wp-content/uploads/20230115210738/Fig79.jpg)

Như thấy trong response ở trên, ta đã thêm một nhân viên. Ta cũng có thể kiểm tra dữ liệu nhân viên và địa chỉ trong cơ sở dữ liệu.

![Employee Data_in_database](https://media.geeksforgeeks.org/wp-content/uploads/20230115211146/Fig80.jpg)

Tương tự, ta có thể kiểm tra dữ liệu địa chỉ.

![Address Data_in_database](https://media.geeksforgeeks.org/wp-content/uploads/20230115211241/Fig81.jpg)

*Ghi chú của người dịch: để thấy rollback với code ở Bước 6, gửi `{"name": "error"}`: service ném `RuntimeException`, controller trả 400 "Transaction failed: …", và nhờ `@Transactional` bản ghi nhân viên vừa `save` cũng bị rollback, không còn trong bảng `emp_info`.*

### Vấn đề khi không quản lý transaction

Nếu không dùng quản lý transaction, dữ liệu có thể chỉ được lưu một phần vào cơ sở dữ liệu dù có lỗi xảy ra.

**Ví dụ:** trong lớp `EmployeeService`, ta cố ý khởi tạo đối tượng `Address` là `null`. Việc này sẽ gây `NullPointerException` khi ta gán giá trị cho địa chỉ, nhưng bản ghi nhân viên vẫn được lưu vào cơ sở dữ liệu.

```java
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AddressService addressService;

    public Employee addEmployee(Employee employee) throws Exception {
        Employee employeeSavedToDB = this.employeeRepository.save(employee);

        // Address object initialized as null
        Address address = null; 
        address.setId(123L); // This will throw NullPointerException
        address.setAddress("Varanasi");
        address.setEmployee(employee);

        // Save address
        this.addressService.addAddress(address);

        return employeeSavedToDB;
    }
}
```

Bây giờ, ta xóa bảng khỏi cơ sở dữ liệu, chạy lại ứng dụng và gửi request tạo một nhân viên.

*Video minh họa (bài gốc): [1.mp4](https://media.geeksforgeeks.org/wp-content/uploads/20230116111347/1.mp4)*

Như thấy trong video ở trên, ta đã khởi tạo đối tượng địa chỉ là `null` rồi gửi request; nhân viên được tạo trong cơ sở dữ liệu nhưng thông tin địa chỉ thì không, vì ta nhận được `NullPointerException`. Nhưng đây không phải là cách làm tốt trong quản lý transaction, vì nhân viên chỉ nên được lưu khi địa chỉ được lưu và ngược lại.

#### Áp dụng quản lý transaction

Để giải quyết vấn đề này, ta dùng `@Transactional`.

- Nếu có exception xảy ra, cả `Employee` lẫn `Address` đều bị rollback.
- Thêm `@EnableTransactionManagement` vào lớp main.

`TransactionManagementApplication.java`:

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class TransactionManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionManagementApplication.class, args);
    }
}
```

Cập nhật `EmployeeService`:

```java
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AddressService addressService;

    @Transactional(rollbackFor = Exception.class)
    public Employee addEmployee(Employee employee) throws Exception {
        Employee employeeSavedToDB = this.employeeRepository.save(employee);

        // Intentional null to simulate failure
        Address address = null;
        address.setId(123L);
        address.setAddress("Varanasi");
        address.setEmployee(employee);

        this.addressService.addAddress(address);

        return employeeSavedToDB;
    }
}
```

#### Chạy ứng dụng

1. Chạy ứng dụng Spring Boot.
2. Khi gửi request thêm nhân viên:
   - Không có `@Transactional`: nhân viên được lưu, địa chỉ thất bại.
   - Có `@Transactional`: cả nhân viên và địa chỉ đều bị rollback (không có gì được lưu).

**Lưu ý:** điều này đảm bảo tính nhất quán của dữ liệu: hoặc cả hai bảng đều được cập nhật, hoặc không bảng nào được cập nhật.

*Video minh họa (bài gốc): [2.mp4](https://media.geeksforgeeks.org/wp-content/uploads/20230116113811/2.mp4)*

Như thấy trong video ở trên, lần này cả dữ liệu nhân viên lẫn dữ liệu địa chỉ đều không được lưu vào cơ sở dữ liệu. Bằng cách này Spring đã xử lý transaction sao cho hoặc cả dữ liệu nhân viên và địa chỉ đều được lưu, hoặc không dữ liệu nào được lưu.
