# Cách tạo project dùng Spring Boot, MySQL, Spring Data JPA và Maven

> Nguồn: https://www.geeksforgeeks.org/java/how-to-make-a-project-using-spring-boot-mysql-spring-data-jpa-and-maven/
>
> (Mục "Project Setup (Spring Initializer & Dependencies)" trong mục lục Advanced Java trỏ về bài này.)

Spring Boot, cùng với Spring Data JPA và MySQL, tạo thành một bộ công nghệ mạnh để xây dựng ứng dụng backend vững chắc. Maven được dùng để quản lý dependency và tự động hóa việc build project, giúp phát triển nhanh và có tổ chức hơn.

- Đơn giản hóa việc phát triển backend bằng Spring Boot
- Dùng Spring Data JPA cho thao tác cơ sở dữ liệu mà không cần code rườm rà
- Tích hợp MySQL để lưu trữ dữ liệu bền vững

> *Ghi chú của người dịch: dù tiêu đề nhắc tới Spring Boot, ví dụ bên dưới thực chất là một ứng dụng console dùng Spring Framework thuần (Spring 5.1, `AnnotationConfigApplicationContext`, `persistence.xml`, Java 8, `javax.persistence`) — không có Spring Boot, không có Spring Initializr. Với Spring Boot, xem cách cấu hình bằng `application.properties` ở [bài 09-01](09-01-introduction-to-spring-data-jpa.md) và [bài 09-03](09-03-database-configuration.md).*

### Yêu cầu trước

Trước khi bắt đầu, hãy đảm bảo bạn có:

- [Java (JDK 8 trở lên)](https://www.geeksforgeeks.org/java/download-and-install-jdk-on-windows-mac-and-linux/)
- [Đã cài Maven](https://www.geeksforgeeks.org/installation-guide/how-to-install-apache-maven-on-windows-macos-and-linux/)
- [MySQL Server](https://www.geeksforgeeks.org/mysql/how-to-connect-to-mysql-server/) và MySQL Workbench
- IDE ([IntelliJ IDEA](https://www.geeksforgeeks.org/installation-guide/how-to-install-intellij-idea-on-windows/) / [Spring Tool Suite](https://www.geeksforgeeks.org/java/how-to-download-and-install-spring-tool-suite-spring-tools-4-for-eclipse-ide/))
- Kiến thức cơ bản về Spring Boot

## Cài đặt từng bước

### Bước 1: Tạo project Maven

Tạo một project Maven và khai báo các dependency trong `pom.xml`.

**Cấu trúc project:**

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20221010235822/projectstructure.gif)

**pom.xml**

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.gfg</groupId>
    <artifactId>SpringDataJPAConsoleSample</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <properties>
     <maven.compiler.source>1.8</maven.compiler.source>
     <maven.compiler.target>1.8</maven.compiler.target>
    </properties>
    <dependencies>
        <!--  Spring framework with support for Spring Data JPA -->
         <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>5.1.4.RELEASE</version>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-orm</artifactId>
            <version>5.1.4.RELEASE</version>
        </dependency>
        <dependency>
            <groupId>org.hibernate</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>5.4.1.Final</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.data</groupId>
            <artifactId>spring-data-jpa</artifactId>
            <version>2.1.4.RELEASE</version>
        </dependency>
        <!--  Spring framework with support for Spring Data JPA -->
        <!-- MySQL dependency -->
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.14</version>
        </dependency>
    </dependencies>
</project>
```

> *Ghi chú của người dịch: namespace của POM phải là `http://maven.apache.org/POM/4.0.0` và `xmlns:xsi` là `http://www.w3.org/2001/XMLSchema-instance` (http, không phải https).*

### Bước 2: Tạo cơ sở dữ liệu và bảng

Chạy các lệnh SQL sau:

```sql
create database geeksforgeeks; # Creation
use geeksforgeeks #Make the database active

CREATE TABLE `Contest` (
 `id` int(11) NOT NULL AUTO_INCREMENT,
 `contestName` varchar(45) NOT NULL,
 `contestDescription` varchar(45) NOT NULL,
 PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8;
```

### Bước 3: Cấu hình kết nối cơ sở dữ liệu

Các thuộc tính kết nối cơ sở dữ liệu được đặt trong `src/main/resources/persistence.xml`

**persistence.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/persistence/index.html"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/persistence/index.html
          http://www.oracle.com/webfolder/technetwork/jsc/xml/ns/persistence/index.html/persistence_2_1.xsd"
    version="2.1">
    <!-- Change the username and password with appropriate values -->
    <persistence-unit name="GeeksDB">
        <properties>
            <property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/geeksforgeeks?useSSL=false" />
            <property name="javax.persistence.jdbc.user" value="***" />
            <property name="javax.persistence.jdbc.password" value="***" />
            <property name="javax.persistence.jdbc.driver" value="com.mysql.jdbc.Driver" />
            <property name="hibernate.show_sql" value="true" />
            <property name="hibernate.format_sql" value="true" />
        </properties>
    </persistence-unit>
    
</persistence>
```

> *Ghi chú của người dịch:*
>
> - *Theo chuẩn JPA, file này phải nằm ở `src/main/resources/META-INF/persistence.xml`.*
> - *Namespace trong bài là một URL trang web của Oracle, không phải namespace hợp lệ. Với JPA 2.1, dùng `xmlns="http://xmlns.jcp.org/xml/ns/persistence"` và `xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/persistence http://xmlns.jcp.org/xml/ns/persistence/persistence_2_1.xsd"`.*
> - *Với MySQL Connector/J 8, tên driver mới là `com.mysql.cj.jdbc.Driver` (`com.mysql.jdbc.Driver` đã lỗi thời).*

### Bước 4: Cấu hình JPA (EntityManager và Transaction Manager)

Cấu hình `EntityManagerFactory` và `TransactionManager`

**ContestAppConfig.java**

```java
import javax.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalEntityManagerFactoryBean;

@Configuration 
// Scan the repositories that is present under com.gfg.jpa
@EnableJpaRepositories(basePackages = {"com.gfg.jpa"})
public class ContestAppConfig {
    @Bean
    // LocalEntityManagerFactoryBean sets up an EntityManagerFactory to work with GeeksDB
    public LocalEntityManagerFactoryBean entityManagerFactory() {
        LocalEntityManagerFactoryBean factoryBean = new LocalEntityManagerFactoryBean();
        factoryBean.setPersistenceUnitName("GeeksDB");        
        return factoryBean;
    }
    
    @Bean
    // Transaction manager for the configured EntityManagerFactory,
    public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);        
        return transactionManager;
    }    
}
```

### Bước 5: Tạo class Entity

Hãy cài đặt class model.

**Contest.java**

```java
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

// It maps with db table Contest
@Entity
public class Contest {
    // The @Id and @GeneratedValue annotations map 
      // the field id to the primary key column of the table. 
      // Suppose that all the fields of the class have
      // same name as the column names in the database table.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String contestName;
    private String contestDescription;

    protected Contest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public String getContestName() {
        return contestName;
    }

    public void setContestName(String contestName) {
        this.contestName = contestName;
    }

    public String getContestDescription() {
        return contestDescription;
    }

    public void setContestDescription(String contestDescription) {
        this.contestDescription = contestDescription;
    }

    @Override
    public String toString() {
        return "Contest [contestName=" + contestName + ", contestDescription=" + contestDescription + "]";
    }

}
```

### Bước 6: Tạo interface Repository

Thay vì viết một class [DAO](https://www.geeksforgeeks.org/system-design/data-access-object-pattern/) chung, một interface đơn giản như dưới đây là đủ. Nó kế thừa `CrudRepository` do Spring Data JPA định nghĩa. Các thao tác CRUD thông dụng như `save()`, `findAll()`, `findById()`, `delete()`, `count()`, v.v. đều được interface này định nghĩa.

**ContestRepository.java**

```java
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface ContestRepository extends CrudRepository<Contest, Long> {
    // We can add the required methods here
    List<Contest> findByContestName(String contestName);
}
```

### Bước 7: Tạo tầng Service

```java
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("contestService")
public class ContestService {
  
    @Autowired
    private ContestRepository contestRepository;
    
    public void test() {
        // Save a new contest
        Contest geekContest = new Contest();
        geekContest.setContestName("PremierLeague");
        geekContest.setContestDescription("Inviting Geeks To submit articles in plenty");
        
        contestRepository.save(geekContest);
        
        // Find a contest by ID
        Optional<Contest> result = contestRepository.findById(1L);
        result.ifPresent(contest -> System.out.println(contest));
        
        // Find contest by contest name
        List<Contest> contests = contestRepository.findByContestName("PremierLeague");
        contests.forEach(contest -> System.out.println(contest));
        
        // List all contests
        Iterable<Contest> iterator = contestRepository.findAll();
        iterator.forEach(contest -> System.out.println(contest));
        
        // Count number of contest
        long countOfContest = contestRepository.count();
        System.out.println("Number of contest held: " + countOfContest);
    }
}
```

### Bước 8: Tạo class Test

**ContestTest.java**

```java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class ContestTest {
  
    public static void main(String[] args) {
      
        AnnotationConfigApplicationContext appContext = new AnnotationConfigApplicationContext();
        appContext.scan("com.gfg.jpa");
        appContext.refresh();

        ContestService contestService = (ContestService) appContext.getBean("contestService");
        contestService.test();

        appContext.close();
      
    }

}
```

> *Ghi chú của người dịch: các class trong bài không có dòng `package`, nhưng cấu hình lại quét `com.gfg.jpa` (`@EnableJpaRepositories` và `appContext.scan(...)`). Hãy thêm `package com.gfg.jpa;` vào đầu mọi class, nếu không Spring sẽ không tìm thấy `ContestAppConfig`, `ContestService` và repository.*

### Bước 9: Chạy ứng dụng

- Chạy `ContestTest.java` như một Java application
- Dữ liệu sẽ được chèn vào và đọc ra từ MySQL

### Kết quả

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220920171546/output1.gif)

Vì ta cũng đã kiểm thử bằng `contestName`, trong kết quả đầu tiên ta thấy một contest được chèn vào, và chính contest đó được dùng khi kiểm thử theo `contestName`

![](https://media.geeksforgeeks.org/wp-content/uploads/20220920171815/output2.gif)

Ta cũng có thể kiểm tra dữ liệu trong cơ sở dữ liệu

![Database Output](https://media.geeksforgeeks.org/wp-content/uploads/20220920171943/output3.gif)

> **Lưu ý:** trường `id` được sinh tự động.
