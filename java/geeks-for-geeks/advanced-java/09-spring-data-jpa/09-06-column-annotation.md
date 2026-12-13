# Spring Data JPA – Annotation @Column

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-data-jpa-column-annotation/

`@Column` thuộc Jakarta Persistence API (JPA) và được dùng trong các class entity để chỉ định chi tiết về cột lưu một trường cụ thể. Nếu không có annotation `@Column`, JPA tự động ánh xạ tên trường sang một cột cùng tên.

### Cú pháp

```java
@Column(name = "description", nullable = false, length = 512)
private String description;
```

### Các thuộc tính thường dùng của @Column

- **name:** chỉ định chính xác tên cột trong cơ sở dữ liệu
- **length:** khai báo kích thước tối đa của cột kiểu chuỗi (mặc định là 255)
- **nullable:** cho biết cột có được chứa giá trị NULL hay không (mặc định là true)
- **unique:** đảm bảo mọi giá trị trong cột này là duy nhất
- **precision:** khai báo tổng số chữ số cho cột kiểu số
- **scale:** khai báo số chữ số bên phải dấu thập phân
- **insertable:** quyết định cột có nằm trong câu lệnh SQL INSERT hay không
- **updatable:** quyết định cột có nằm trong câu lệnh SQL UPDATE hay không
- **columnDefinition:** cho phép tự định nghĩa cột bằng SQL (ví dụ `VARCHAR(100)` hoặc `TEXT`)

## Cài đặt từng bước

### Bước 1: Tạo project Spring Boot

Vào Spring Initializr và tạo một project mới với cấu hình sau:

- Project: Maven
- Language: Java
- Spring Boot Version: 3.x (bản LTS mới nhất)
- Dependencies:
  - Spring Data JPA
  - MySQL Driver
  - Lombok

![Spring-Initializr](https://media.geeksforgeeks.org/wp-content/uploads/20250318152528366509/Spring-Initializr.png)
*Spring Initializr*

Tải về và giải nén project, sau đó mở nó trong IDE bạn thích (như IntelliJ IDEA hoặc Eclipse).

![](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

### Bước 2: Cấu hình cơ sở dữ liệu trong application.properties

Mở file `application.properties` và thêm cấu hình sau:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mapping
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Giải thích:**

- `ddl-auto=update` tự động cập nhật schema cơ sở dữ liệu khi entity thay đổi.
- `show-sql=true` bật ghi log câu truy vấn SQL.

### Bước 3: Tạo class Entity

Tạo package mới `com.example.model` và thêm class entity

**StudentInformation.java:**

```java
package com.example.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int rollno;

    @Column(name = "student_name", nullable = false, length = 255)
    private String studentName;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "age", nullable = true)
    private Integer age;
}
```

- `@Entity` đánh dấu class là một JPA entity.
- `@Table(name = "student")` khai báo tên bảng.
- `@Column` tùy chỉnh các thuộc tính của cột như tên, độ dài, khả năng nhận NULL và tính duy nhất.
- Trường `rollno` là khóa chính nhờ `@Id` và tự tăng nhờ `GenerationType.IDENTITY`.

> *Ghi chú của người dịch: package `com.example.model` phải nằm dưới package của class `@SpringBootApplication` (ví dụ class chính ở `com.example`), nếu không Spring Boot sẽ không quét thấy entity và bảng sẽ không được tạo.*

### Bước 4: Chạy ứng dụng

Chạy class chính của Spring Boot (class có annotation `@SpringBootApplication`).

![](https://media.geeksforgeeks.org/wp-content/uploads/20211204092324/newjps.png)

Spring Boot sẽ tự động kết nối tới cơ sở dữ liệu và sinh một bảng tên `student` với các thuộc tính cột đã chỉ định.

### Bước 5: Kiểm tra bảng trong cơ sở dữ liệu

Dùng lệnh SQL sau trong MySQL để xem cấu trúc bảng vừa được tạo:

```sql
DESC student;
```

**Kết quả mong đợi:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211210081525/newjps.png)

> *Ghi chú của người dịch: hai ảnh ở Bước 4 và 5 là ảnh từ phiên bản cũ của bài (2021), có thể không khớp hoàn toàn với entity ở trên (cột `student_name`, `email`, `age`).*
