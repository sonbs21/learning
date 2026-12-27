# Spring Data JPA – Annotation @Table

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-data-jpa-table-annotation/

Spring Data JPA cho phép ánh xạ các class entity sang bảng cơ sở dữ liệu quan hệ. Annotation `@Table` giúp tùy chỉnh việc ánh xạ này bằng cách khai báo rõ siêu dữ liệu (metadata) liên quan tới bảng thay vì dựa vào cách đặt tên mặc định.

- Chỉ định tên bảng tùy chỉnh bằng `name`
- Khai báo schema và catalog bằng `schema` và `catalog`
- Áp dụng ràng buộc như ràng buộc duy nhất (unique) bằng `uniqueConstraints`

### Mục đích

Annotation `@Table` thuộc đặc tả Jakarta Persistence (JPA) và được đặt phía trên annotation `@Entity` trong một class. Nó chủ yếu được dùng khi:

- Tên bảng trong cơ sở dữ liệu khác với tên class entity
- Cần khai báo schema hoặc catalog để tổ chức cơ sở dữ liệu
- Phải áp dụng ràng buộc duy nhất trên một số cột cụ thể

**Cú pháp:**

```java
import jakarta.persistence.*;

@Entity
@Table(name = "student") // Defines custom table name
public class Student {
    // Fields and methods
}
```

Mặc định, JPA sẽ tạo bảng tên `Student` (khớp với tên class). Dùng `@Table(name = "student")`, tên bảng được đặt rõ ràng là `student`.

> *Ghi chú của người dịch: thứ tự giữa `@Table` và `@Entity` không quan trọng; thông lệ là viết `@Entity` trước như ví dụ trên. Ngoài ra, với Spring Boot, chiến lược đặt tên mặc định (`CamelCaseToUnderscoresNamingStrategy`) đã chuyển tên class thành chữ thường có gạch dưới (ví dụ `StudentInformation` → `student_information`).*

### Các thuộc tính của annotation @Table

- **name:** chỉ định tên bảng cơ sở dữ liệu (mặc định: tên class entity)
- **catalog:** khai báo tên catalog của cơ sở dữ liệu
- **schema:** khai báo tên schema cho bảng
- **uniqueConstraints:** áp dụng ràng buộc duy nhất trên một hoặc nhiều cột

**Ví dụ:** dùng `@Table` với ràng buộc duy nhất

```java
import jakarta.persistence.*;

@Entity
@Table(
    name = "EMPLOYEE",
    uniqueConstraints = { @UniqueConstraint(columnNames = "email") }
)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String email;
}
```

- Tên bảng được đặt rõ ràng là `EMPLOYEE`.
- Một ràng buộc duy nhất được thêm trên cột `email`, đảm bảo không có hai bản ghi nào trùng địa chỉ email.
- `@Column(unique = true)` đảm bảo tính duy nhất ở mức cột, còn `@UniqueConstraint` áp dụng ở mức bảng.

## Các bước cài đặt annotation @Table

### Bước 1: Tạo project Spring Boot

Dùng [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/) và thêm các dependency:

- Spring Web
- Spring Data JPA
- MySQL Driver

![Spring-Initializr](https://media.geeksforgeeks.org/wp-content/uploads/20250317124523934836/Spring-Initializr.png)
*Spring Initializr*

Nhấn Generate, tải về và giải nén project.

### Bước 2: Cấu hình cơ sở dữ liệu trong application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mapping
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

> **Lưu ý:** dùng biến môi trường để bảo vệ thông tin đăng nhập nhạy cảm:

```yaml
spring:
  datasource:
    username: ${DB_USER}
    password: ${DB_PASS}
```

> *Ghi chú của người dịch: đoạn trên là cú pháp YAML (dùng trong `application.yml`). Trong `application.properties`, viết tương đương là `spring.datasource.username=${DB_USER}` và `spring.datasource.password=${DB_PASS}`.*

### Bước 3: Tạo class Entity

**StudentInformation.java:**

```java
package com.example.mapping.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student")
public class StudentInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int rollno;
    private String name;

    public StudentInformation() {}
    public StudentInformation(int rollno, String name) {
        this.rollno = rollno;
        this.name = name;
    }

    public int getRollno() { return rollno; }
    public void setRollno(int rollno) { this.rollno = rollno; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
```

### Bước 4: Chạy ứng dụng

Chạy class ứng dụng Spring Boot chính. Nếu mọi thứ được cấu hình đúng, Hibernate sẽ sinh một bảng tên `student` trong cơ sở dữ liệu `mapping`.

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20250317125858972802/Output.png)
*Ứng dụng đang chạy*

### Kết quả trong cơ sở dữ liệu

![Database-Output](https://media.geeksforgeeks.org/wp-content/uploads/20250317130021348027/Database-Output.png)
*Kết quả*
