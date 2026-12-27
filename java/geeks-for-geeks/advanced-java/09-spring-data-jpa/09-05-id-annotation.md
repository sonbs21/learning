# Spring Data JPA – Annotation @Id

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-data-jpa-id-annotation/

Annotation `@Id` dùng để khai báo khóa chính (primary key) của một JPA entity, giúp định danh duy nhất từng bản ghi trong cơ sở dữ liệu. Nó làm việc cùng `@GeneratedValue` để tự động sinh ID.

- Đánh dấu một trường là khóa chính
- Đảm bảo mỗi instance entity có thể được định danh duy nhất
- Làm việc với `@GeneratedValue` để tự động sinh ID

### Cú pháp

```java
import jakarta.persistence.*;

@Entity
public class ExampleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
```

Ở đây:

- `@Id` xác định trường đó là khóa chính trong bảng cơ sở dữ liệu.
- Có thể áp dụng cho kiểu nguyên thủy hoặc kiểu wrapper (`int`, `long`, `Integer`, `Long`, v.v.).
- Nó là bắt buộc trong mọi class entity do JPA quản lý.
- Thường được kết hợp với `@GeneratedValue` để tự động sinh ID.

### Các chiến lược @GeneratedValue thông dụng

- **GenerationType.IDENTITY:** dùng cột identity của cơ sở dữ liệu để tự tăng. Thường dùng với MySQL.
- **GenerationType.SEQUENCE:** dùng một sequence của cơ sở dữ liệu để sinh ID. Thường dùng với PostgreSQL và Oracle.
- **GenerationType.TABLE:** dùng một bảng riêng để duy trì và sinh định danh duy nhất.
- **GenerationType.AUTO:** để JPA tự chọn chiến lược sinh dựa trên cơ sở dữ liệu bên dưới.

Xem chi tiết ở [bài 09-07 về @GeneratedValue](09-07-generatedvalue-annotation.md).

## Các bước cài đặt annotation @Id

Giờ ta sẽ tạo một ứng dụng Spring Boot đơn giản để minh họa cách annotation `@Id` hoạt động với Spring Data JPA và MySQL.

### Bước 1: Tạo project Spring Boot mới

Vào [Spring Initializr](https://start.spring.io/) và cấu hình project như sau:

- Project: Maven
- Language: Java
- Spring Boot Version: 3.x (bản ổn định mới nhất)
- Dependencies: Spring Web, Spring Data JPA, MySQL Driver

![Spring-Initializr](https://media.geeksforgeeks.org/wp-content/uploads/20250319123123899819/Spring-Initializr.png)
*Spring Initializr*

Nhấn Generate, tải file ZIP và import vào IDE của bạn (ví dụ IntelliJ IDEA hoặc Eclipse).

![](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

### Bước 2: Cấu hình kết nối cơ sở dữ liệu

Thêm các thuộc tính sau vào `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mapping
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
```

- `ddl-auto=update`: tự động cập nhật schema khi entity thay đổi.
- `show-sql=true`: ghi log các câu truy vấn SQL mà Hibernate thực thi.

### Bước 3: Tạo class Entity

Tạo file mới tên `StudentInformation.java` trong `src/main/java/com/example/mapping/`.

```java
package com.example.mapping;

import jakarta.persistence.*;

@Entity
@Table(name = "Student")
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

**Giải thích:**

- `@Entity` đánh dấu class là một entity được lưu trữ bền vững.
- `@Table(name = "Student")` ánh xạ nó tới bảng `Student` trong MySQL.
- `@Id` đánh dấu `rollno` là khóa chính.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` cho phép MySQL tự sinh số thứ tự (roll number).

> **Lưu ý:** không có `@Id`, Hibernate không thể ánh xạ entity tới một dòng trong bảng đúng cách.

### Bước 4: Tạo interface Repository

Tạo `StudentRepository.java` trong cùng package:

```java
package com.example.mapping;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<StudentInformation, Integer> {
}
```

**Giải thích:**

- `JpaRepository` cung cấp các method CRUD và truy vấn mà không cần code rườm rà.
- Tham số thứ nhất là kiểu entity (`StudentInformation`), tham số thứ hai là kiểu khóa chính (`Integer`).

### Bước 5: Class ứng dụng chính

Không thay đổi gì trong class ứng dụng chính.

```java
package com.example.mapping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MappingApplication {
    public static void main(String[] args) {
        SpringApplication.run(MappingApplication.class, args);
    }
}
```

**Giải thích:**

- `@SpringBootApplication` là sự kết hợp của `@Configuration`, `@EnableAutoConfiguration` và `@ComponentScan`.
- Nó đánh dấu điểm vào chính của ứng dụng Spring Boot.

### Chạy ứng dụng

**Kết quả trên console:**

![Console-Output](https://media.geeksforgeeks.org/wp-content/uploads/20250319122753387588/Console-Output.png)
*Kết quả trên console*

## Kiểm tra bảng trong MySQL

1. Khởi động MySQL server.
2. Đăng nhập bằng terminal:

```bash
mysql -u root -p
```

3. Chuyển sang cơ sở dữ liệu:

```sql
USE mapping;
```

4. Liệt kê các bảng:

```sql
SHOW TABLES;
```

5. Xem cấu trúc bảng:

```sql
DESCRIBE Student;
```

![Database-Output](https://media.geeksforgeeks.org/wp-content/uploads/20250319122605829672/Database-Output.png)
*Kết quả*

> *Ghi chú của người dịch: chiến lược đặt tên mặc định của Spring Boot chuyển `"Student"` thành tên bảng chữ thường `student`. Trên MySQL chạy Linux, tên bảng phân biệt hoa thường, nên `DESCRIBE Student;` có thể báo lỗi — hãy dùng `DESCRIBE student;`.*
