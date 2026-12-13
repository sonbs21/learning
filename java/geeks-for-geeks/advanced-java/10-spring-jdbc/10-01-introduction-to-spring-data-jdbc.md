# Giới thiệu Spring Data JDBC

> Nguồn: https://www.geeksforgeeks.org/advance-java/introduction-to-spring-data-jdbc/

Spring Data JDBC là một framework truy cập dữ liệu gọn nhẹ thuộc hệ sinh thái Spring Data, giúp đơn giản hóa việc làm việc với cơ sở dữ liệu quan hệ bằng các đối tượng Java thuần và SQL. Khác với [Spring Data JPA](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/), nó tránh các tính năng ORM phức tạp và mang lại cách thực hiện thao tác với cơ sở dữ liệu trực tiếp, dễ đoán và hiệu quả hơn.

- Ánh xạ trực tiếp giữa bảng trong cơ sở dữ liệu và đối tượng Java.
- Giảm độ phức tạp thường gặp ở các [framework ORM](https://www.geeksforgeeks.org/java/spring-orm-framework/).
- Hỗ trợ các thao tác CRUD thông qua repository interface.

#### Điều kiện tiên quyết

- Kiến thức cơ bản về [lập trình Java](https://www.geeksforgeeks.org/java/java/)
- Hiểu về [lập trình hướng đối tượng (OOP)](https://www.geeksforgeeks.org/dsa/introduction-of-object-oriented-programming/)
- Đã quen với [Spring Framework](../06-spring-core/06-01-introduction-to-spring-framework.md)
- Kiến thức cơ bản về [Spring Boot](../08-spring-boot/08-20-spring-boot-complete-tutorial.md)
- Hiểu về SQL và cơ sở dữ liệu quan hệ

### Triển khai Spring Data JDBC từng bước

#### Bước 1: Tạo một project Spring Boot mới trong IntelliJ

- Mở IntelliJ IDEA, Eclipse hoặc [STS](https://www.geeksforgeeks.org/springboot/creating-spring-boot-project-using-sts/).
- Tạo một project Spring Boot mới.

Chọn các cấu hình sau cho project:

- Language: Java
- Project: Maven
- Packaging: Jar
- Java: 17

Chọn các dependency:

- spring-boot-starter-data-jdbc
- H2 Database (cơ sở dữ liệu trong bộ nhớ)

Nhấn **Create** để sinh project.

![Dependencies](https://media.geeksforgeeks.org/wp-content/uploads/20240810230505/Dependencies.png)

#### Bước 2: Cấu hình DataSource

- Mở `application.properties`.
- Cấu hình các thiết lập cho cơ sở dữ liệu H2:

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.datasource.initialization-mode=always
```

*Ghi chú của người dịch: `spring.datasource.initialization-mode` là thuộc tính của Spring Boot 2.4 trở về trước; từ Spring Boot 2.5 nó được thay bằng `spring.sql.init.mode`. Với cơ sở dữ liệu nhúng như H2, `schema.sql`/`data.sql` vốn đã được chạy mặc định nên dòng này không cần thiết.*

#### Bước 3: Tạo lớp entity

- Tạo lớp `Book`.
- Thêm các trường cần thiết như: `id`, `title`, `author`.
- Sinh constructor, getter, setter và phương thức `toString()`.

```java
package com.bookmanagement.bookmanagementsystem.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("BOOKS")
public class Book {
    @Id
    private Long id;
    private String title;
    private String author;

    public Book(Long id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                '}';
    }
}
```

*Ghi chú của người dịch: `getId()` trả về `long` (kiểu nguyên thủy) trong khi trường `id` là `Long`. Khi `id` còn `null` (ví dụ bản ghi mới chưa lưu), gọi `getId()` sẽ ném `NullPointerException` do unboxing. Nên đổi kiểu trả về thành `Long`.*

#### Bước 4: Tạo repository interface

- Tạo `BookRepository`.
- Kế thừa `CrudRepository<Book, Long>`.
- Spring Data JDBC tự động cung cấp các thao tác CRUD như: `save()`, `findById()`, `findAll()` và `deleteById()`.

```java
package com.bookmanagement.bookmanagementsystem.repository;

import com.bookmanagement.bookmanagementsystem.entity.Book;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {

}
```

#### Bước 5: Tạo lớp controller

- Tạo `BookController`.
- Đánh dấu lớp bằng `@RestController`.
- Dùng `@RequestMapping` để định nghĩa URL gốc.

**Lưu ý:** Khi tự làm bất kỳ project nào, bạn cũng nên thử xử lý ngoại lệ, vì đây là một khái niệm cần thiết.

```java
package com.bookmanagement.bookmanagementsystem.controller;

import com.bookmanagement.bookmanagementsystem.entity.Book;
import com.bookmanagement.bookmanagementsystem.repository.BookRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @PostMapping("/addBook")
    public Object createBook(@RequestBody Book book) {
        try {
            return bookRepository.save(book);

        }catch (NullPointerException e) {
            return e.getMessage();
        }
    }

    @GetMapping("/getAllBooks")
    public List<Book> getAllBooks() {
        try{
            return (List<Book>) bookRepository.findAll();
        }
        catch (NullPointerException e) {
            return null;
        }

    }

    @GetMapping("/getBookById/{id}")
    public Book getBookById(@PathVariable Long id) {
        try{
            return bookRepository.findById(id).get();
        }
        catch (NullPointerException e) {
            return null;
        }
    }

    @PutMapping("/updateBook/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book updateBook) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setAuthor(updateBook.getAuthor());
                    book.setTitle(updateBook.getTitle());
                    return bookRepository.save(book);
                })
                .orElseGet(
                    () -> {
                        updateBook.setId(id);
                        return bookRepository.save(updateBook);
                    }
                );
    }

    @DeleteMapping("/deleteBook/{id}")
    public String deleteBook(@PathVariable Long id) {
        try {
            bookRepository.deleteById(id);
        }
        catch(NullPointerException e) {
            return "Delete Book Failed";
        }
        return "Deleted Book Successfully";
    }

    @DeleteMapping("/deleteAllBooks")
    public String deleteAllBooks() {
        try {
            bookRepository.deleteAll();
        }
        catch(NullPointerException e) {
            return "Delete All Books Failed";
        }
        return "Deleted All Books Successfully";
    }
}
```

*Ghi chú của người dịch: các khối `try/catch (NullPointerException e)` ở đây hầu như không bắt được lỗi thực tế. Ví dụ `findById(id).get()` khi không tìm thấy sẽ ném `NoSuchElementException`, không phải `NullPointerException`, nên client sẽ nhận lỗi 500. Cách thường dùng là `findById(id).orElseThrow(...)` kèm trả về 404.*

#### Bước 6: Tạo schema cơ sở dữ liệu và dữ liệu ban đầu

- Tạo file `schema.sql` để định nghĩa bảng `BOOKS`.
- Tạo file `data.sql` để chèn một số bản ghi sách mẫu.
- Spring Boot tự động thực thi các file này khi khởi động.

```sql
-- schema.sql
-- Drop the table if it exists (useful for development purposes)
DROP TABLE IF EXISTS books;
 -- Create the books table CREATE TABLE BOOKS (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
         title VARCHAR(255) NOT NULL,
            author VARCHAR(255) NOT NULL );
```

```sql
-- data.sql
 INSERT INTO BOOKS (TITLE, AUTHOR) VALUES ('The Catcher in the Rye', 'J.D. Salinger');
INSERT INTO BOOKS (TITLE, AUTHOR) VALUES ('To Kill a Mockingbird', 'Harper Lee');
INSERT INTO BOOKS (TITLE, AUTHOR) VALUES ('1984', 'George Orwell');
```

*Ghi chú của người dịch: trong bài gốc, `CREATE TABLE BOOKS (` nằm chung dòng với chú thích `-- Create the books table`, nên câu lệnh tạo bảng bị biến thành chú thích và script sẽ lỗi cú pháp. Cần tách ra:*

```sql
-- Create the books table
CREATE TABLE BOOKS (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL
);
```

#### Bước 7: Cấu hình component scanning (không bắt buộc)

- Nếu Spring không phát hiện được các lớp repository hoặc controller: thêm `@ComponentScan`.
- Chỉ định các package chứa: controller, repository và entity.

Vì vậy, để tránh lỗi này, cần thêm đoạn code sau vào lớp main của ứng dụng, tức là `BookManagementSystemApplication`:

```java
package com.bookmanagement.bookmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"com.bookmanagement.bookmanagementsystem.repository", "com.bookmanagement.bookmanagementsystem.controller", "com.bookmanagement.bookmanagementsystem.entity"})
public class BookManagementSystemApplication {

	public static void main(String[] args) {

		SpringApplication.run(BookManagementSystemApplication.class, args);
	}

}
```

*Ghi chú của người dịch: bước này không cần thiết ở đây. `@SpringBootApplication` đã tự quét package `com.bookmanagement.bookmanagementsystem` và mọi package con của nó, nên controller và repository vẫn được tìm thấy. Thêm `@ComponentScan` với danh sách package cụ thể còn ghi đè việc quét mặc định, dễ làm sót các package mới thêm sau này.*

#### Bước 8: Chạy ứng dụng

Sau khi thực hiện mọi thay đổi cần thiết, cấu trúc project sẽ trông giống như hình dưới đây:

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240811040246/Screenshot-2024-08-11-040147.png)

Mở `BookManagementSystemApplication` rồi chạy ứng dụng. Sau khi build và chạy thành công, ứng dụng sẽ chạy ở cổng 8080. Khi đó ta có thể bắt đầu kiểm tra API bằng Postman.

![Terminal after successful build and run](https://media.geeksforgeeks.org/wp-content/uploads/20240822120413/Book-Management-System-Application.jpg)

#### Bước 9: Kiểm tra API endpoint bằng Postman

Bây giờ, mở Postman và gọi các URL sau để kiểm tra:

**1. GET: kiểm tra API lấy tất cả sách**

Nhập URL dưới đây và bạn sẽ nhận được phản hồi giống như trong hình bên dưới.

```
GET: http://localhost:8080/books/getAllBooks
```

##### Kết quả:

![getAllBooks](https://media.geeksforgeeks.org/wp-content/uploads/20240811042827/getAllBooks.png)

**2. GET: kiểm tra API lấy sách theo ID**

```
GET: http://localhost:8080/books/getBookById/{id}
```

##### Kết quả:

![getBook by id](https://media.geeksforgeeks.org/wp-content/uploads/20240811042613/getBook.png)

**3. POST: kiểm tra API thêm sách**

```
POST: http://localhost:8080/books/addBook
```

##### Kết quả:

![addBook](https://media.geeksforgeeks.org/wp-content/uploads/20240811042510/addBook.png)

Sau khi gửi request POST, danh sách sách được cập nhật như dưới đây:

![Get Books after POST API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042449/getAfterAdd.png)

**4. PUT: sửa một bản ghi đã có**

```
PUT: http://localhost:8080/books/updateBook/{id}
```

##### Kết quả:

![Modifying book using PUT request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042633/put.png)

Sau khi gửi request PUT, danh sách sách được cập nhật như dưới đây:

![Get Books after PUT API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042551/getAfterPut.png)

**5. DELETE: kiểm tra API xóa sách theo ID**

```
DELETE: http://localhost:8080/books/deleteBook/{id}
```

##### Kết quả:

![Delete Book by ID API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042716/Screenshot-2024-08-11-042301.png)

Sau khi gửi request DELETE, danh sách sách được cập nhật như dưới đây:

![Get Books after DELETE Book by Id API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042716/Screenshot-2024-08-11-042320.png)

**6. DELETE: kiểm tra API xóa tất cả sách**

```
DELETE: http://localhost:8080/books/deleteAllBooks
```

##### Kết quả:

![Delete all books API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042717/Screenshot-2024-08-11-042337.png)

Sau khi gửi request DELETE, danh sách sách được cập nhật như dưới đây:

![Get all books after DELETE all books API request](https://media.geeksforgeeks.org/wp-content/uploads/20240811042655/Screenshot-2024-08-11-042352.png)
