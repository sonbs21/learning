# Phân trang và sắp xếp với Spring Data JPA

> Nguồn: https://www.geeksforgeeks.org/advance-java/pagination-and-sorting-with-spring-data-jpa/

Khi làm việc với tập dữ liệu lớn, lấy toàn bộ bản ghi cùng lúc có thể làm giảm hiệu năng và tăng tải cho ứng dụng. Cần có các kỹ thuật xử lý dữ liệu hiệu quả để quản lý và xử lý dữ liệu trơn tru.

- Cải thiện hiệu năng và độ phản hồi của ứng dụng
- Giúp xử lý khối lượng dữ liệu lớn một cách hiệu quả

### Phân trang (Pagination)

Phân trang dùng để xử lý hiệu quả các tập dữ liệu lớn bằng cách chia chúng thành những phần nhỏ hơn. Nó giúp cải thiện hiệu năng và khiến việc lấy dữ liệu dễ quản lý hơn.

- Giảm tải cho ứng dụng nhờ chỉ lấy một số lượng bản ghi giới hạn
- Cải thiện thời gian phản hồi và trải nghiệm người dùng
- Giúp quản lý lượng dữ liệu lớn một cách hiệu quả

**Cú pháp:**

```java
Pageable pageable = PageRequest.of(pageNumber, pageSize);
Page<Entity> data = repository.findAll(pageable);
```

### Sắp xếp (Sorting)

Sắp xếp dùng để tổ chức dữ liệu theo một thứ tự cụ thể, giúp dễ đọc và phân tích hơn. Nó cải thiện cách dữ liệu được trình bày và truy cập trong ứng dụng.

- Tổ chức dữ liệu theo thứ tự tăng dần hoặc giảm dần
- Tăng khả năng đọc hiểu và trải nghiệm người dùng
- Giúp phân tích và lấy dữ liệu nhanh hơn

**Cú pháp:**

```java
Sort sort = Sort.by("fieldName").ascending(); // or descending()
List<Entity> data = repository.findAll(sort);
```

## Cài đặt: phân trang và sắp xếp trong Spring Data JPA

### Bước 1: Tạo project Spring Boot

Tạo một [project Spring Boot](https://www.geeksforgeeks.org/springboot/how-to-create-a-basic-application-in-java-spring-boot/) mới với các thông tin sau:

- Name: spring-sorting-pagination-demo
- Language: Java
- Type: Maven
- Packaging: Jar

### Bước 2: Thêm các dependency

Thêm các dependency sau vào project.

- Spring Web
- Spring Data JPA
- MySQL Driver
- Các dependency này cho phép xây dựng REST API và tương tác với cơ sở dữ liệu.

![Add the dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20240810111830/pag2.png)
*Các dependency*

> *Ghi chú của người dịch: code entity bên dưới dùng Lombok (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`), nên cần thêm cả dependency Lombok.*

### Bước 3: Cấu trúc project

Tổ chức project thành: Entity, Repository, Service, Controller. Điều này giúp duy trì kiến trúc rõ ràng.

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240810111904/pag3.png)
*Cấu trúc*

### Bước 4: Cấu hình application properties

- Đặt thông tin cơ sở dữ liệu trong `application.properties`.
- Cấu hình: URL, username/password và các thiết lập Hibernate.
- Cho phép kết nối tới cơ sở dữ liệu MySQL.

```properties
spring.application.name=spring-sorting-pagination-demo
spring.datasource.url=jdbc:mysql://localhost:3306/product_db
spring.datasource.username=root
spring.datasource.password=mypassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

### Bước 5: Tạo class Entity

- Định nghĩa class `Product` với các trường (`id`, `name`, `price`).
- Dùng các annotation JPA như `@Entity`, `@Id`.
- Biểu diễn bảng trong cơ sở dữ liệu.

**Product.java:**

```java
package com.gfg.springsortingpaginationdemo;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Double price;
}
```

### Bước 6: Tạo interface Repository

- Tạo interface kế thừa `JpaRepository`.
- Cung cấp sẵn các method cho: CRUD, phân trang và sắp xếp.
- Không cần viết câu truy vấn tùy chỉnh.

**ProductRepository.java**

```java
package com.gfg.springsortingpaginationdemo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
```

> **Lưu ý:** `JpaRepository` kế thừa `PagingAndSortingRepository`, nên bạn có chức năng phân trang và sắp xếp mà không cần kế thừa cả hai.

### Bước 7: Tạo class Service

- Thêm tầng business logic.
- Method: `findAll(Pageable pageable)`
- Xử lý request phân trang.

**ProductService.java:**

```java
package com.gfg.springsortingpaginationdemo;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
}
```

### Bước 8: Tạo class Controller

Tạo endpoint REST API `/products`. Nhận các tham số:

- `page` -> số thứ tự trang
- `size` -> số bản ghi
- `sortBy` -> trường dùng để sắp xếp
- `ascending` -> thứ tự sắp xếp
- Dùng `PageRequest` và `Sort`

**ProductController.java:**

```java
package com.gfg.springsortingpaginationdemo;

import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Page<Product> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending) {

        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productService.findAll(pageable);
    }
}
```

> *Ghi chú của người dịch: `sortBy` được lấy thẳng từ request; nếu client truyền tên trường không tồn tại, Spring Data ném `PropertyReferenceException` (HTTP 500). Trong thực tế nên kiểm tra `sortBy` theo một danh sách trường cho phép và giới hạn `size` tối đa.*

### Bước 9: Class chính

- Chạy ứng dụng Spring Boot.
- `@EnableSpringDataWebSupport` giúp xử lý response phân trang.

```java
package com.gfg.springsortingpaginationdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class SpringSortingPaginationDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringSortingPaginationDemoApplication.class, args);
    }

}
```

### Bước 10: Chạy ứng dụng

Chạy ứng dụng. Mặc định, nó sẽ khởi động ở cổng 8080.

![Run the Application](https://media.geeksforgeeks.org/wp-content/uploads/20240810112135/pag4-compressed.jpg)
*Kết quả*

### Bước 11: Kiểm thử endpoint

Để kiểm thử endpoint, dùng:

http://localhost:8080/products?page=0&size=5&sortBy=price&ascending=false

Request này lấy trang đầu tiên của danh sách sản phẩm, hiển thị 5 bản ghi được sắp xếp theo giá giảm dần.

![postman output ui](https://media.geeksforgeeks.org/wp-content/uploads/20240810112158/pag5.png)
*Kết quả*
