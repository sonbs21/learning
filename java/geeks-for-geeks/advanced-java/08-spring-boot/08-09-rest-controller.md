# Spring – REST Controller

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-rest-controller/

REST Controller trong [Spring Boot](08-01-introduction-to-spring-boot.md) là một class có annotation `@RestController`, xử lý các HTTP request đến và trả về đối tượng dữ liệu thay vì view.

- Nó kết hợp chức năng của `@Controller` và `@ResponseBody`.
- Nó chủ yếu được dùng để xây dựng RESTful API.
- Response được tự động chuyển sang JSON hoặc XML nhờ các message converter.

### Annotation @RestController

Annotation `@RestController` được dùng để khai báo một class là RESTful web controller trong Spring.

- Nó đánh dấu class là controller mà mọi method đều trả về dữ liệu thay vì view.
- Nó là sự kết hợp của `@Controller` và `@ResponseBody`.
- Nó tự động chuyển các đối tượng Java do method trả về thành response JSON hoặc XML.

**Ví dụ:**

```java
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello, Welcome to REST API!";
    }
}
```

### Giải thích

- `@RestController` cho Spring biết class này sẽ xử lý các request REST API.
- `@GetMapping("/hello")` ánh xạ HTTP GET request tới method.
- Method trả về một `String`, Spring gửi chuỗi này trực tiếp cho client làm response.

### @Controller và @ResponseBody

| Đặc điểm | @Controller | @ResponseBody |
| --- | --- | --- |
| Mục đích | Xử lý web request và trả về view | Gửi dữ liệu trực tiếp trong response |
| Kiểu trả về | Tên view (HTML/JSP) | Dữ liệu thô (JSON/XML/String) |
| View Resolver | Có dùng | Không dùng |
| Cách dùng | Ứng dụng Web MVC | REST API |

Xem thêm: [@Controller và @RestController](../07-spring-mvc/07-13-controller-vs-restcontroller.md).

## Cài đặt từng bước

### Bước 1: Tạo project Spring Boot

Dùng [Spring Initializr](https://start.spring.io/) để sinh một project Spring Boot mới.

**Cấu hình project:**

- Project Type: Maven
- Language: Java
- Spring Boot Version: 3.x (phiên bản mới nhất)
- Dependencies: Spring Web
- Java Version: 17+

Nhấn Generate, project khởi đầu sẽ được tải về.

![Spring-Initializr](https://media.geeksforgeeks.org/wp-content/uploads/20250312122721711939/Spring-Initializr.png)

### Bước 2: Import project vào IDE

- Mở IntelliJ IDEA (hoặc Eclipse/STS).
- Vào File -> New -> Project from Existing Sources và chọn `pom.xml`.
- Chờ Maven tải dependency.

![](https://media.geeksforgeeks.org/wp-content/uploads/20200519021758/importproject.jpg)

> **Lưu ý:** trong cửa sổ Import Project for Maven, hãy chắc chắn chọn đúng phiên bản JDK mà bạn đã chọn khi tạo project.

### Bước 3: Tạo class Model

Vào src -> main -> java, tạo một class Java tên `Details`.

**Details.java:**

```java
public class Details {
    
    private int id;
    private String name;

    // Constructor
    public Details(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}
```

### Bước 4: Tạo REST Controller

Giờ tạo một class Java khác tên `Controller` và thêm annotation `@RestController`.

**Controller.java:**

```java
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class Controller {

    private List<Details> detailsList = new ArrayList<>();

    // GET API → Fetch all details
    @GetMapping("/details")
    public List<Details> getAllDetails() {
        return detailsList;
    }

    // POST API → Add new detail
    @PostMapping("/details")
    public String addDetails(@RequestBody Details details) {
        detailsList.add(details);
        return "Data Inserted Successfully";
    }

    // PUT API → Update detail by ID
    @PutMapping("/details/{id}")
    public String updateDetails(@PathVariable int id, @RequestBody Details updatedDetails) {
        for (Details details : detailsList) {
            if (details.getId() == id) {
                details.setName(updatedDetails.getName());
                return "Data Updated Successfully";
            }
        }
        return "Detail not found!";
    }

    // DELETE API → Remove detail by ID
    @DeleteMapping("/details/{id}")
    public String deleteDetails(@PathVariable int id) {
        detailsList.removeIf(details -> details.getId() == id);
        return "Data Deleted Successfully";
    }
}
```

Ứng dụng giờ đã sẵn sàng để chạy.

> *Ghi chú của người dịch: `ArrayList` không an toàn khi nhiều request đồng thời truy cập (controller là singleton); trong ví dụ học tập thì chấp nhận được, nhưng thực tế nên dùng cơ sở dữ liệu hoặc một collection thread-safe.*

### Bước 5: Chạy ứng dụng

Chạy class `SpringBootApplication` (class có `main`) để khởi động Tomcat server nhúng.

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20250312124153336409/Output.jpg)
*Kết quả*

> **Lưu ý:** cổng mặc định của Tomcat server là 8080 và có thể đổi trong file `application.properties`.

### Bước 6: Kiểm thử API bằng Postman

#### 1. Thêm một Detail mới (request POST)

**Endpoint:** `POST http://localhost:8080/api/details`

**Request Body:**

```json
{
 "id": 1,
 "name": "John Doe"
}
```

**Response:**

```
"Data Inserted Successfully"
```

#### 2. Lấy tất cả Detail (request GET)

**Endpoint:** `GET http://localhost:8080/api/details`

**Response:**

```json
[
 {
 "id": 1,
 "name": "John Doe"
 }
]
```

#### 3. Xóa một Detail (request DELETE)

**Endpoint:** `DELETE http://localhost:8080/api/details/1`

**Response:**

```
"Data Deleted Successfully"
```

Để biết cách dùng Postman, tham khảo: [Cách kiểm thử REST API trong Postman](https://www.geeksforgeeks.org/software-testing/testing-rest-api-with-postman-and-curl/)
