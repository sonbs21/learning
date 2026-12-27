# Spring Boot – Annotation @PathVariable và @RequestParam

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-pathvariable-and-requestparam-annotations/

Trong [Spring Boot](08-01-introduction-to-spring-boot.md), xử lý dữ liệu từ request của client là việc thường gặp khi xây dựng REST API. Hai annotation được dùng rộng rãi để lấy giá trị từ URL của request là `@PathVariable` và `@RequestParam`; chúng giúp ánh xạ dữ liệu client gửi lên vào tham số method của controller.

Cả hai annotation đều thuộc tầng web của Spring Boot và được dùng trong các Spring MVC controller để lấy giá trị người dùng gửi trong HTTP request.

## @PathVariable

[@PathVariable](../07-spring-mvc/07-09-pathvariable-annotation.md) dùng để lấy giá trị từ đường dẫn URI của request. Nó thường được dùng trong REST API, nơi resource được định danh trực tiếp trong URL.

- Nó gắn một tham số method với một biến trong URI template.
- Nó chủ yếu được dùng để định danh resource cụ thể trong các endpoint RESTful.

**Ví dụ:**

```java
@GetMapping("/users/{id}")
public String getUserById(@PathVariable int id) {
    return "User ID: " + id;
}
```

Trong ví dụ này, một endpoint GET lấy giá trị `id` từ đường dẫn URL bằng `@PathVariable` và trả nó về như một phần của response.

## @RequestParam

[@RequestParam](../07-spring-mvc/07-08-requestparam-annotation.md) dùng để lấy giá trị từ query parameter trong URL. Nó thường được dùng khi gửi dữ liệu tùy chọn, bộ lọc hoặc tham số tìm kiếm trong request.

- Nó gắn một tham số method với một query parameter trong URL.
- Nó có thể bắt buộc hoặc tùy chọn, và cũng hỗ trợ giá trị mặc định.

**Ví dụ:**

```java
@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/search")
    public String searchUser(@RequestParam String name) {
        return "Searching user with name: " + name;
    }
}
```

**Giải thích:** `@RequestParam` lấy giá trị `name` từ query parameter trong URL. Nếu request là `/users/search?name=John`, method nhận `"John"` làm giá trị của tham số `name`.

**Ví dụ:** cách định nghĩa endpoint GET đọc `id` từ URL bằng `@PathVariable`.

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

@RestController
@RequestMapping("/users")
class UserController {

    @GetMapping("/{userId}")
    public ResponseEntity<String> getUserDetails(@PathVariable Long userId) {
        // Implementation to fetch user details based on the provided userId
        String userDetails = "User details for user ID: " + userId;
        return ResponseEntity.ok(userDetails);
    }

    @GetMapping("/search")
    public ResponseEntity<List<String>> searchUsers(@RequestParam("name") String name) {
        // Implementation to search users based on the provided name
        List<String> users = Arrays.asList("John", "Jane", "Robert");
        return ResponseEntity.ok(users);
    }
}
```

### Giải thích

- Class `Application` là điểm vào của ứng dụng Spring Boot. Nó có annotation `@SpringBootApplication`.
- Class `UserController` có annotation `@RestController`, cho biết nó là một REST controller.
- Đường dẫn URL gốc cho mọi endpoint liên quan tới user được định nghĩa bằng `@RequestMapping("/users")`.
- Method `getUserDetails` được ánh xạ tới mẫu URL `/{userId}` bằng `@GetMapping("/{userId}")`. Path variable `userId` được lấy ra bằng `@PathVariable` và truyền vào làm tham số method.
- Method `searchUsers` được ánh xạ tới mẫu URL `/search` bằng `@GetMapping("/search")`. Query parameter `name` được lấy ra bằng `@RequestParam("name")` và truyền vào làm tham số method.
- Bạn có thể chạy ứng dụng Spring Boot này, nó sẽ cung cấp hai endpoint: `/users/{userId}` và `/users/search`. Bạn có thể gửi request tới các endpoint này với path variable và query parameter phù hợp để thấy việc lấy dữ liệu hoạt động.

> **Lưu ý:** hãy đảm bảo đã thiết lập các dependency và cấu hình cần thiết trong project Spring Boot để chạy ứng dụng thành công.

> *Ghi chú của người dịch: `searchUsers` chỉ minh họa việc nhận tham số — nó luôn trả về cùng một danh sách cố định, không lọc theo `name`.*

## @PathVariable và @RequestParam

| Đặc điểm | @PathVariable | @RequestParam |
| --- | --- | --- |
| Định nghĩa | Dùng để lấy giá trị từ đường dẫn URL. | Dùng để lấy giá trị từ query parameter trong URL. |
| Vị trí trong URL | Giá trị nằm bên trong đường dẫn URL. | Giá trị nằm sau dấu `?` dưới dạng cặp key-value. |
| Mục đích | Chủ yếu dùng để định danh một resource cụ thể như ID. | Chủ yếu dùng để truyền bộ lọc, giá trị tìm kiếm hoặc dữ liệu tùy chọn. |
| Ví dụ URL | `/users/101` | `/users/search?name=John` |
| Ví dụ annotation | `@GetMapping("/users/{id}")` | `@GetMapping("/users/search?name=John")` |

> *Ghi chú của người dịch: ô "Ví dụ annotation" của cột `@RequestParam` không đúng — mapping không chứa query string. Đúng phải là `@GetMapping("/users/search")` kèm tham số `@RequestParam String name`.*
