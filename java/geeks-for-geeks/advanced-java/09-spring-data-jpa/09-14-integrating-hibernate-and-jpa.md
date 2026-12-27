# Spring Boot – Tích hợp Hibernate và JPA

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-integrating-hibernate-and-jpa/

Spring Boot đơn giản hóa việc phát triển ứng dụng nhờ cung cấp auto-configuration và giảm công sức thiết lập. Nó dễ dàng tích hợp với [Hibernate](../05-hibernate/05-01-introduction-to-hibernate.md) và [JPA](https://www.geeksforgeeks.org/java/jpa-introduction/) để xử lý thao tác cơ sở dữ liệu hiệu quả. Điều này cho phép lập trình viên tập trung nhiều hơn vào business logic thay vì cấu hình.

- Tự động thiết lập Hibernate và JPA với cấu hình tối thiểu
- Dùng các repository như `JpaRepository` cho thao tác CRUD
- Làm việc với nhiều loại cơ sở dữ liệu nhờ lớp trừu tượng JPA

## Cài đặt từng bước việc tích hợp Hibernate và JPA

### Bước 1: Tạo project Spring Boot

1. Vào [Spring Initializr](https://start.spring.io/)
2. Điền thông tin project (Group, Artifact, Name, Java Version, v.v.)
3. Thêm các dependency sau:
   - Spring Web
   - Spring Data JPA
   - MySQL Driver

Nhấn Generate để tải project khởi đầu.

![](https://media.geeksforgeeks.org/wp-content/uploads/20211212095800/newjps.png)

### Bước 2: Import project vào IDE

- Giải nén file zip đã tải
- Mở IDE (IntelliJ IDEA hoặc Eclipse)
- Vào File -> New -> Project from Existing Sources
- Chọn thư mục project và file `pom.xml`
- Nhấn Import Changes khi được hỏi
- Đảm bảo phiên bản JDK khớp với phiên bản đã chọn khi tạo project

![](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

**File pom.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.6.1</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.example</groupId>
    <artifactId>SpringBootApp</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>SpringBootApp</name>
    <description>Demo project for Spring Boot</description>
    <properties>
        <java.version>11</java.version>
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
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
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

> **Lưu ý:** trong cửa sổ Import Project cho Maven, hãy đảm bảo bạn chọn cùng phiên bản JDK đã chọn khi tạo project.

> *Ghi chú của người dịch: `pom.xml` này dùng Spring Boot 2.6.1 (Java 11, `javax.persistence`), đã hết hỗ trợ. Project mới nên dùng Spring Boot 3.x với Java 17+ và `com.mysql:mysql-connector-j`; khi đó import entity là `jakarta.persistence.*`. Namespace của POM phải dùng `http://`.*

### Bước 3: Cấu hình cơ sở dữ liệu trong application.properties

Cấu hình ứng dụng Spring với cơ sở dữ liệu:

**File application.properties:**

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/user
spring.datasource.username=root
spring.datasource.password=Aayush
spring.jpa.hibernate.ddl-auto=update
```

### Bước 4: Chạy ứng dụng Spring Boot

- Mở class ứng dụng chính (`SpringBootAppApplication.java`)
- Chạy ứng dụng

Nếu được cấu hình đúng, Spring Boot sẽ khởi động, kết nối tới cơ sở dữ liệu MySQL và sẵn sàng cho các thao tác với JPA entity.

![](https://media.geeksforgeeks.org/wp-content/uploads/20211212140947/newjps.png)

> *Ghi chú của người dịch: bài gốc dừng ở bước kết nối, chưa có entity hay repository nào. Để thấy Hibernate/JPA thực sự làm việc, xem các ví dụ đầy đủ ở [bài 09-03](09-03-database-configuration.md) (entity + repository + controller) hoặc [bài 09-08](09-08-jparepository.md).*
