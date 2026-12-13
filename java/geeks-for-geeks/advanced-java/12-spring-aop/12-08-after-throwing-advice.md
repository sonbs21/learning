# Spring Boot – AOP After Throwing Advice

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-aop-after-throwing-advice/

Trong [Spring AOP](https://www.geeksforgeeks.org/java/spring-boot-aopaspect-oriented-programming/), After Throwing Advice được dùng để thực thi code khi một phương thức ném exception. Nó được định nghĩa bằng annotation `@AfterThrowing`. Advice này hữu ích để xử lý lỗi, ghi log exception hoặc dọn dẹp khi có sự cố trong lúc phương thức thực thi.

- Advice `@AfterThrowing` chỉ chạy khi phương thức đích ném exception.
- Thường được dùng để ghi log exception và xử lý lỗi.
- Giúp quản lý lỗi một cách tập trung mà không phải sửa logic nghiệp vụ.

**Cú pháp:**

```java
@Aspect
public class AfterThrowingExample {
    @AfterThrowing("execution(* com.xyz.dao.*.*(..))")
    public void doRecoveryActions() {
    }
}
```

### Các bước cài đặt After Throwing Advice

Hãy cùng tìm hiểu các bước cần thiết để cài đặt advice `@AfterThrowing` trong Spring AOP; advice này chạy khi phương thức đích ném exception.

#### Bước 1: Tạo project Spring Boot

Mở [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/) và điền các thông tin sau:

- Group: `com.afterthrowing`
- Artifact: `aop-afterthrowing-example`
- Dependencies: Spring Web

Tải project về và giải nén file ZIP.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213004241/Screenshotfrom20220213004057.png)

#### Bước 2: Thêm dependency vào `pom.xml`

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

*Ghi chú của người dịch: trang `index.html` ở Bước 5 là template Thymeleaf, nên cần thêm cả `spring-boot-starter-thymeleaf`; nếu không, controller trả về `"index"` sẽ báo lỗi không tìm thấy view.*

#### Bước 3: Tạo lớp DAO

Tạo package `com.afterthrowing.dao` và thêm `MockDAO.java`.

```java
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Repository;

// Annotation
@Repository

// Class
public class MockDAO {

    // Not actually accessing a database,
    // just giving a mock data
    public List<String> getEmployees(boolean exception)
    {
        if (exception) {
            throw new RuntimeException("You asked for it");
        }

        return Arrays.asList("Mary", "Jerome", "Vyom");
    }
}
```

#### Bước 4: Tạo lớp controller

Tạo package `com.afterthrowing.controller` và thêm `DefaultWebController.java`.

```java
import com.geeksforgeeks.springbootaopafterthrowing.dao.MockDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Annotation
@Controller

// Class
public class DefaultWebController {

    // Class data member
    private final MockDAO mockDAO;

    // Annotation
    @Autowired public DefaultWebController(MockDAO mockDAO)
    {
        // This keyword refers to current instance itself
        this.mockDAO = mockDAO;
    }

    // Annotation
    @GetMapping("/")

    // Method
    public String homePage(Model model)
    {
        model.addAttribute("list",
                           mockDAO.getEmployees(false));
        return "index";
    }
}
```

*Ghi chú của người dịch:*

- *`MockDAO` và `DefaultWebController` thiếu dòng `package` (cần `package com.afterthrowing.dao;` và `package com.afterthrowing.controller;`). Dòng `import com.geeksforgeeks.springbootaopafterthrowing.dao.MockDAO;` trỏ tới một package không tồn tại, nên code không biên dịch được; phải là `import com.afterthrowing.dao.MockDAO;`.*
- *Controller luôn gọi `getEmployees(false)`, nên phương thức không bao giờ ném exception và advice không bao giờ chạy. Để thấy dòng "Exception was thrown in DAO method" như ảnh terminal ở cuối bài, phải đổi thành `getEmployees(true)` (trang web khi đó sẽ hiện lỗi 500).*

#### Bước 5: Tạo trang HTML

Sau đó, ta thêm trang `index.html` trong thư mục `resources/templates`.

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="https://www.thymeleaf.org/">
<head>
    <meta charset="UTF-8">
    <title>Homepage</title>
</head>
<body>
<table>
    <thead>
    <tr>
        <th>Name:</th>
    </tr>
    </thead>
    <tbody>
    <tr th:each="emp : ${list}">
        <td th:text="${emp}"></td>
    </tr>
    </tbody>
</table>
</body>
</html>
```

Về cơ bản, ta truy cập thuộc tính model mà `DefaultWebController` truyền sang. Vì thứ được truyền là một danh sách, ta duyệt qua từng phần tử và in ra.

#### Bước 6: Tạo lớp aspect

Tạo package `com.afterthrowing.aspect` và thêm `LoggingAspect.java`.

```java
package com.afterthrowing.aspect;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @AfterThrowing(
        "execution(public java.util.List com.afterthrowing.dao.MockDAO.getEmployees(..))")

    public void afterThrowingExceptionAdvice(){

        System.out.println(
          "\n =====>> Exception was thrown in DAO method\n");
    }
}
```

#### Bước 7: Chạy ứng dụng

Chạy project bằng:

```
mvn spring-boot:run
```

Mở trình duyệt:

```
http://localhost:8080/
```

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213011544/Screenshotfrom20220213011449.png)

*Kết quả*

![](https://media.geeksforgeeks.org/wp-content/uploads/20220213013847/Screenshotfrom20220213013629min.png)

*Kết quả trong terminal*
