# JPA – Giới thiệu về query method

> Nguồn: https://www.geeksforgeeks.org/advance-java/jpa-introduction-to-query-methods/

Trong JPA, query method cung cấp cách lấy dữ liệu từ cơ sở dữ liệu mà không cần viết câu truy vấn SQL tường minh. Bằng cách tuân theo các quy ước đặt tên cụ thể, Spring Data JPA tự động sinh câu truy vấn lúc chạy (runtime), giúp phát triển nhanh và hiệu quả hơn.

- Loại bỏ nhu cầu viết các câu truy vấn SQL rườm rà.
- Dùng quy ước đặt tên method để tự động sinh câu truy vấn.
- Cải thiện khả năng đọc hiểu và tăng tốc độ phát triển.

### Query method

Query method là các method trong interface repository mà câu truy vấn được suy ra từ tên method. Spring Data JPA phân tích tên method và tự động tạo câu truy vấn cơ sở dữ liệu tương ứng.

### Cú pháp

```java
List<Entity> findByFieldName(DataType fieldName);
```

> *Ghi chú của người dịch: ví dụ bên dưới của bài gốc thực ra không dùng query method của Spring Data JPA — nó là JPA thuần, tự viết câu JPQL bằng `EntityManager` (như chính câu kết bài nói: "môi trường không có Spring"). Với Spring Data JPA, ba truy vấn trong `ProductService` tương đương với việc chỉ cần khai báo trong một repository:*
>
> ```java
> public interface ProductRepository extends JpaRepository<Product, Long> {
>     List<Product> findByName(String name);
>     List<Product> findByPriceLessThan(double price);
>     long countByName(String name);
> }
> ```

## Cài đặt từng bước

### Bước 1: Tạo project Spring Boot

- Mở IntelliJ IDEA
- Tạo project mới tên `jpa-query-method-demo`
- Chọn Maven Project

### Bước 2: Thêm dependency (pom.xml)

```xml
<dependencies>
    <dependency>
        <groupId>org.hibernate.orm</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>6.0.2.Final</version>
    </dependency>

    <dependency>
        <groupId>org.glassfish.jaxb</groupId>
        <artifactId>jaxb-runtime</artifactId>
        <version>3.0.2</version>
    </dependency>

    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.28</version>
    </dependency>
</dependencies>
```

Sau khi tạo project, cấu trúc file trông như hình dưới đây.

![Query File](https://media.geeksforgeeks.org/wp-content/uploads/20240325121235/queryfile.png)
*Cấu trúc file*

**pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>jpa-query-method-demo</artifactId>
    <version>1.0-SNAPSHOT</version>
    <name>jpa-query-method-demo</name>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.target>11</maven.compiler.target>
        <maven.compiler.source>11</maven.compiler.source>
        <junit.version>5.9.2</junit.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>6.0.2.Final</version>
        </dependency>
        <dependency>
            <groupId>org.glassfish.jaxb</groupId>
            <artifactId>jaxb-runtime</artifactId>
            <version>3.0.2</version>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-api</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-engine</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.28</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
        </plugins>
    </build>
</project>
```

### Bước 3: Cấu hình persistence.xml

Mở `persistence.xml` và đặt đoạn code dưới đây vào project để cấu hình cơ sở dữ liệu cho project.

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence/"
             xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence/
                                 https://jakarta.ee/xml/ns/persistence//persistence_3_0.xsd"
             version="3.0">
    <persistence-unit name="default">
        <properties>
            <property name="javax.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/example"/>
            <property name="javax.persistence.jdbc.user" value="root"/>
            <property name="javax.persistence.jdbc.password" value=""/>
            <property name="javax.persistence.jdbc.driver" value="com.mysql.jdbc.Driver"/>
            <property name="hibernate.dialect" value="org.hibernate.dialect.MySQL5Dialect"/>
            <property name="hibernate.hbm2ddl.auto" value="update"/>
        </properties>

    </persistence-unit>
</persistence>
```

> *Ghi chú của người dịch: file này cần nằm ở `src/main/resources/META-INF/persistence.xml`. Các lỗi về namespace, tên thuộc tính `javax.*`, driver và dialect giống như đã nêu ở [bài 09-09](09-09-crud-operations.md).*

### Bước 4: Tạo class Entity

- Tạo class Java entity mới tên `Product`.
- Vào `src > main > java > Product` và đặt đoạn code dưới đây.

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double price;

    // Getters and Setters
  
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                '}';
    }
}
```

### Bước 5: Tạo các query method (dùng EntityManager)

```java
import jakarta.persistence.EntityManager;
import java.util.List;

public class ProductService{

    public static List<Product> findProductsByName(EntityManager em, String name) {
        return em.createQuery(
                "SELECT p FROM Product p WHERE p.name = :name", Product.class)
                .setParameter("name", name)
                .getResultList();
    }

    public static List<Product> findProductsByPriceLessThan(EntityManager em, double price) {
        return em.createQuery(
                "SELECT p FROM Product p WHERE p.price < :price", Product.class)
                .setParameter("price", price)
                .getResultList();
    }

    public static long countProductsByName(EntityManager em, String name) {
        return em.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.name = :name", Long.class)
                .setParameter("name", name)
                .getSingleResult();
    }
}
```

### Bước 6: Tạo class Main

- Tạo class Java mới tên `MainApp`.
- Vào `src > main > java > MainApp` và đặt đoạn code dưới đây.

```java
import jakarta.persistence.*;

import java.util.List;

public class MainApp {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
        EntityManager em = emf.createEntityManager();

        em.getTransaction().begin();

        // Insert Data
        em.persist(new Product(null, "Laptop", 800));
        em.persist(new Product(null, "Laptop", 650));
        em.persist(new Product(null, "Mobile", 500));

        em.getTransaction().commit();

        // Query Execution
        List<Product> laptops = ProductService.findProductsByName(em, "Laptop");
        System.out.println("Laptops: " + laptops);

        List<Product> affordable = ProductService.findProductsByPriceLessThan(em, 700);
        System.out.println("Affordable: " + affordable);

        long count = ProductService.countProductsByName(em, "Laptop");
        System.out.println("Count: " + count);

        em.close();
        emf.close();
    }
}
```

> *Ghi chú của người dịch: `new Product(null, "Laptop", 800)` không biên dịch được vì class `Product` ở Bước 4 không có constructor 3 tham số. Cần thêm vào `Product` một constructor không tham số (JPA bắt buộc) và một constructor `Product(Long id, String name, double price)`.*

### Bước 7: Chạy ứng dụng

Khi project hoàn tất, chạy ứng dụng, kết quả sẽ hiển thị tên laptop, các sản phẩm có giá dưới 700 và số lượng. Xem hình dưới đây để hiểu rõ hơn.

![querymethodlog-compressed](https://media.geeksforgeeks.org/wp-content/uploads/20240406153209/querymethodlog-compressed.jpg)

Project ở trên minh họa cách dùng query method của JPA trong môi trường không có Spring, nơi `EntityManager` được quản lý thủ công để tương tác với cơ sở dữ liệu.
