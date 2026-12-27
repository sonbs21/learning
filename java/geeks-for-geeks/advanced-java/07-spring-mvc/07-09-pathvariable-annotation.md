# Annotation @PathVariable trong Spring

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-pathvariable-annotation/

Annotation `@PathVariable` trong [Spring](../06-spring-core/06-01-introduction-to-spring-framework.md) được dùng để lấy giá trị từ đường dẫn URL và gắn (bind) chúng vào tham số của method trong controller. Nó cho phép lập trình viên tạo các URL động theo kiểu RESTful, giúp ứng dụng linh hoạt hơn và dễ bảo trì hơn.

- Lấy các giá trị động trực tiếp từ đường dẫn URL.
- Gắn các biến trên đường dẫn URL vào tham số method của controller bằng `@PathVariable`.
- Thường dùng trong RESTful API để định danh tài nguyên như user ID, product ID hoặc order ID.

**Cú pháp:**

```java
@GetMapping("/users/{userId}")
public String getUser(@PathVariable("userId") String userId) {
 return "User ID is: " + userId;
}
```

## Ví dụ về annotation @PathVariable trong Spring

### 1. Cách dùng @PathVariable cơ bản

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/users/{userId}")
    public String fetchUserById(@PathVariable("userId") Long userId) {
        return "Retrieved User ID: " + userId;
    }
}
```

**Giải thích:**

- `@RestController`: đánh dấu class là REST controller và trả dữ liệu trực tiếp trong HTTP response.
- `@RequestMapping("/api")`: đặt `/api` làm URL gốc cho mọi endpoint.
- `@GetMapping("/users/{userId}")`: ánh xạ GET request tới endpoint `/users/{userId}`.
- `@PathVariable("userId")`: gắn giá trị `userId` từ URL vào tham số của method.

**Kết quả:**

Với request tới `/api/users/123`, kết quả sẽ là: `"Retrieved User ID: 123"`

### 2. Xử lý path variable tùy chọn

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/users/{userId}/{userName}")
    public String fetchUserDetails(@PathVariable Map<String, String> pathVariables) {
        String userId = pathVariables.get("userId");
        String userName = pathVariables.get("userName");

        if (userId != null && userName != null) {
            return "User ID: " + userId + ", Name: " + userName;
        } else {
            return "Parameters are missing";
        }
    }
}
```

**Giải thích:**

- `@PathVariable(name = "postId", required = false)`: đánh dấu path variable `postId` là tùy chọn. Nếu URL không có `postId`, nó sẽ là `null`.

**Kết quả mong đợi:**

- Với request tới `/api/users/123/posts/456`, kết quả sẽ là: "User ID: 123 and Post ID: 456"
- Với request tới `/api/users/123/posts`, kết quả sẽ là: "User ID: 123 with no post specified."

> *Ghi chú của người dịch: code của mục 2 trong bài gốc bị chép nhầm từ mục 3 (dùng `Map`), nên không khớp với phần giải thích và kết quả. Code phù hợp với phần giải thích có thể như sau (người dịch viết, chưa chạy thử):*
>
> ```java
> @GetMapping({ "/users/{userId}/posts", "/users/{userId}/posts/{postId}" })
> public String fetchUserPost(@PathVariable("userId") String userId,
>                             @PathVariable(name = "postId", required = false) String postId) {
>     if (postId != null) {
>         return "User ID: " + userId + " and Post ID: " + postId;
>     }
>     return "User ID: " + userId + " with no post specified.";
> }
> ```

### 3. Xử lý nhiều tham số @PathVariable

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping("/users/{userId}/{userName}")
    public String fetchUserDetails(@PathVariable Map<String, String> pathVariables) {
        String userId = pathVariables.get("userId");
        String userName = pathVariables.get("userName");

        if (userId != null && userName != null) {
            return "User ID: " + userId + ", Name: " + userName;
        } else {
            return "Parameters are missing";
        }
    }
}
```

**Giải thích:**

- `@PathVariable Map<String, String> pathVariables`: gắn tất cả path variable vào một `Map`. Key của map là tên path variable, còn value là giá trị của path variable.

**Kết quả mong đợi:**

- Với request tới `/api/users/123/john`, kết quả sẽ là: "User ID: 123, Name: john"
- Với request thiếu tham số, kết quả sẽ là: "Parameters are missing"

### 4. Ánh xạ cơ bản ở mức class và mức method

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping("/details/{userId}/{userName}")
    public String retrieveUserDetails(@PathVariable("userId") String userId, @PathVariable("userName") String userName) {
        return "ID: " + userId + ", Name: " + userName;
    }
}
```

**Giải thích:**

- `@RequestMapping("/api/users")`: đặt `/api/users` làm URL gốc cho mọi endpoint.
- `@GetMapping("/details/{userId}/{userName}")`: ánh xạ GET request tới endpoint `/details/{userId}/{userName}`.

**Kết quả mong đợi:**

Với request tới `/api/users/details/123/john`, kết quả sẽ là: "ID: 123, Name: john"

### 5. Thêm giá trị mặc định cho path variable

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    @GetMapping({ "/users/required", "/users/required/{userId}" })
    public String getUserById(@PathVariable(required = false) String userId) {
        if (userId != null && !userId.isEmpty()) {
            return "User ID: " + userId;
        } else {
            return "User ID is missing";
        }
    }
}
```

**Giải thích:**

- `@PathVariable(required = false)`: biến path variable `userId` thành tùy chọn. Nếu không được cung cấp, một thông báo mặc định được trả về.

**Kết quả mong đợi:**

- Với request tới `/api/users/required/123`, kết quả sẽ là: "User ID: 123"
- Với request tới `/api/users/required`, kết quả sẽ là: "User ID is missing"

### 6. Tạo giá trị mặc định cho @PathVariable

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping({ "/default/optional", "/default/optional/{id}" })
    public String fetchUserWithOptionalId(@PathVariable Optional<String> id) {
        return id.map(value -> "User ID: " + value)
                 .orElse("User ID: Default User");
    }
}
```

**Giải thích:**

- `@PathVariable Optional<String> id`: dùng `Optional` để xử lý việc path variable `id` có mặt hay không. Nếu `id` không có, một giá trị mặc định được dùng.

**Kết quả mong đợi:**

- Với request tới `/api/users/default/optional/123`, kết quả sẽ là: "User ID: 123"
- Với request tới `/api/users/default/optional`, kết quả sẽ là: "User ID: Default User"
