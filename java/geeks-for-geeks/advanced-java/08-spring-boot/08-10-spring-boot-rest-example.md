# Spring Boot – Ví dụ REST

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-rest-example/
>
> (Mục "Spring Boot with REST API" trong mục lục Advanced Java trỏ về bài này.)

Spring Boot giúp tạo RESTful web service bằng Java dễ dàng với cấu hình tối thiểu. REST API cho phép client tương tác với server qua HTTP bằng các method chuẩn như GET, POST, PUT và DELETE.

- Spring Boot đơn giản hóa việc phát triển API nhờ auto-configuration và server nhúng.
- REST API trong Spring Boot thường trao đổi dữ liệu dạng JSON, giúp chúng nhẹ và dễ tích hợp với ứng dụng front-end hoặc di động.

## Hướng dẫn từng bước xây dựng RESTful API bằng Spring Boot

### Bước 1: Tạo project Spring Boot

Dùng STS (Spring Tool Suite / Eclipse):

1. Vào File -> New -> Spring Starter Project
2. Nhấn Next
3. Nhập các thông tin sau: Project Name: book-api, Group: com.example, Artifact: book-api, Java Version: 17 và Build Tool: Maven
4. Thêm dependency: Spring Web và Spring Boot DevTools
5. Nhấn Finish

### Bước 2: Cấu trúc project

Khi project được tạo, ta sẽ thấy cấu trúc sau

![ProjectStructure](https://media.geeksforgeeks.org/wp-content/uploads/20250312124331789515/ProjectStructure.png)

### Bước 3: Cấu hình pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>3.4.3</version>
		<relativePath/> <!-- lookup parent from repository -->
	</parent>
	<groupId>com.example</groupId>
	<artifactId>book-api</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<name>book-api</name>
	<description>Demo project for Spring Boot</description>
	<url/>
	<licenses>
		<license/>
	</licenses>
	<developers>
		<developer/>
	</developers>
	<scm>
		<connection/>
		<developerConnection/>
		<tag/>
		<url/>
	</scm>
	<properties>
		<java.version>17</java.version>
	</properties>
	<dependencies>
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

> **Lưu ý:** vì ví dụ này không dùng cơ sở dữ liệu, không cần cấu hình gì trong `application.properties`.

> *Ghi chú của người dịch: namespace POM phải là `http://maven.apache.org/POM/4.0.0` và `xmlns:xsi` là `http://www.w3.org/2001/XMLSchema-instance` (http). Ngoài ra, với Group `com.example` và Artifact `book-api`, STS sẽ tạo package gốc `com.example.bookapi`, trong khi code bên dưới dùng `com.example.demo` — hãy dùng thống nhất một package gốc, và các package con (`model`, `service`, `controller`) phải nằm dưới package của class `@SpringBootApplication` để được quét.*

### Bước 4: Tạo class POJO

POJO (Plain Old Java Object) biểu diễn mô hình dữ liệu.

**Book.java:**

```java
package com.example.demo.model;

public class Book {
    private int id;
    private String title;
    private String author;

    public Book(int id, String title, String author)
    {
        this.id = id;
        this.title = title;
        this.author = author;
    }
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author)
    {
        this.author = author;
    }
}
```

### Bước 5: Tạo interface Service và class cài đặt Service

Ở đây ta tạo một interface tên `BookService` chứa mọi method service mà ứng dụng sẽ cung cấp cho người dùng, và class `BookServiceImpl` cài đặt interface `BookService`.

**Interface BookService**

```java
package com.example.demo.service;
import com.example.demo.model.Book;

import java.util.List;

public interface BookService {
    List<Book> findAllBooks();
    Book findBookById(int id);
    void deleteAllBooks();
}
```

**Class BookServiceImpl**

```java
package com.example.demo.service;

import com.example.demo.model.Book;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {
    private List<Book> books = new ArrayList<>();

    public BookServiceImpl() {
        // Sample data for books
        books.add(new Book(1, "The Great Gatsby", "F. Scott Fitzgerald"));
        books.add(new Book(2, "1984", "George Orwell"));
        books.add(new Book(3, "To Kill a Mockingbird", "Harper Lee"));
    }

    @Override
    public List<Book> findAllBooks() {
        return books;
    }

    @Override
    public Book findBookById(int id) {
        return books.stream().filter(book -> book.getId() == id).findFirst().orElse(null);
    }

    @Override
    public void deleteAllBooks() {
        books.clear();
    }
}
```

### Bước 6: Tạo REST Controller

Tầng Controller cung cấp API cho client. Tạo một class `RestController` để xử lý HTTP request.

**ExController.java:**

```java
package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ExController {
	 @Autowired
	    private BookService bookService;

	    @GetMapping("/")
	    public String home() {
	        return "Welcome to the Book API!";
	    }

	    @GetMapping("/findbyid/{id}")
	    public Book findBookById(@PathVariable int id) {
	        return bookService.findBookById(id);
	    }

	    @GetMapping("/findall")
	    public List<Book> findAllBooks() {
	        return bookService.findAllBooks();
	    }

	    @DeleteMapping("/delete")
	    public String deleteAllBooks() {
	        bookService.deleteAllBooks();
	        return "All books have been deleted.";
	    }
}
```

### Bước 7: Chạy ứng dụng

Class ứng dụng chính, `BookApiApplication`, được Spring Boot sinh tự động. Nó chứa method `main` để chạy ứng dụng.

**BookApiApplication.java:**

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookApiApplication.class, args);
	}
}
```

### Bước 8: Kiểm thử API

**Các API có sẵn**

| Endpoint | Mô tả |
| --- | --- |
| http://localhost:8080/api/ | Thông điệp chào mừng |
| http://localhost:8080/api/findbyid/2 | Lấy sách theo ID |
| http://localhost:8080/api/findall | Lấy tất cả sách |
| http://localhost:8080/api/delete | Xóa tất cả sách |

Kiểm thử các API bằng Postman để xác nhận chúng hoạt động như mong đợi.

> *Ghi chú của người dịch: endpoint `/api/delete` được ánh xạ bằng `@DeleteMapping`, nên phải gửi request DELETE (ví dụ trong Postman hoặc `curl -X DELETE`); mở URL này trên trình duyệt (GET) sẽ nhận lỗi 405 Method Not Allowed.*

Video kết quả trong bài gốc: https://media.geeksforgeeks.org/wp-content/uploads/20250312143030381968/RESTAPIoutput.mp4
