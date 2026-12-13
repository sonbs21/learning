# Spring MVC – Annotation @RequestParam

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-mvc-requestparam-annotation/

Annotation `@RequestParam` là một trong những annotation được dùng nhiều nhất trong Spring MVC để xử lý tham số của HTTP request. Annotation `@RequestParam` cho phép Spring lấy dữ liệu đầu vào có thể được truyền dưới dạng query, form data hoặc bất kỳ dữ liệu tùy chỉnh nào.

- Dễ dàng lấy query parameter từ URL.
- Cung cấp giá trị mặc định cho các tham số tùy chọn.
- Xử lý nhiều giá trị cho một tham số.

**Ví dụ:**

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ArticleController {

    static int ID = 1;

    public static Map<Integer, String> articleTopics = new HashMap<>();

    static {
        articleTopics.put(0, "GFG");
    }
}
```

## GET mapping đơn giản dùng @RequestParam

Endpoint `/api/v1/article` trả về chủ đề bài viết theo `articleId`; nếu không tìm thấy, nó trả lời "Article not accepted" với 400 Bad Request.

**Ví dụ:**

```java
@GetMapping("/api/v1/article")

public ResponseEntity<String> getArticleTopic(@RequestParam Integer articleId) 
{
    if (articleTopics.containsKey(articleId)){
        return ResponseEntity.ok(articleId + " " + articleTopics.get(articleId));
    }

    return ResponseEntity.badRequest().body(
               "Article does not exist");
}
```

> **Lưu ý:**
>
> - Khối static tự động thực thi khi class được nạp vào bộ nhớ.
> - Annotation `@GetMapping` được dùng để ánh xạ HTTP GET request tới các handler method cụ thể.
> - `ResponseEntity` biểu diễn một HTTP response, bao gồm header, body và status.

**Kiểm thử API bằng Postman:** khi ta lấy một bài viết đã có trong cơ sở dữ liệu, ta nhận được response body mong muốn với status code `200 OK`.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210165436/1-660x365.jpg)

Khi ta lấy một bài viết không có trong cơ sở dữ liệu, ta nhận được response body "Article does not exist" với status code `400 BAD REQUEST`.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210170014/2-660x411.jpg)

## Chỉ định tên của Request Parameter

Ta có endpoint `/api/v2/article` để đăng chủ đề bài viết, nhận một query parameter `articleName` dưới tên `name`.

**Ví dụ:**

```java
PostMapping("/api/v2/article")
public ResponseEntity<String> postArticleTopic(@RequestParam("name") String articleName) {
    if (articleTopics.containsValue(articleName)) {
        return ResponseEntity.badRequest().body("Article already exists");
    }
    int currentArticleID = ID++;
    articleTopics.put(currentArticleID, articleName);
    return ResponseEntity.ok("Saved: [" + currentArticleID + ", " + articleTopics.get(currentArticleID) + "]");
}
```

> *Ghi chú của người dịch: dòng đầu thiếu ký tự `@` — đúng phải là `@PostMapping("/api/v2/article")` (như trong phần code đầy đủ ở cuối bài).*

**Kiểm thử API bằng Postman:** khi bài viết chưa có trong cơ sở dữ liệu, ta lưu request và trả về response với status code `200 OK`.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210171944/3-660x400.jpg)

Nếu bài viết đã tồn tại trong cơ sở dữ liệu, API trả về "Article already exists" với status code `400 BAD REQUEST`.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210172048/4-660x407.jpg)

## Dùng @RequestParam với giá trị mặc định

Ta có endpoint `/api/v3/article` để lấy chủ đề bài viết, nhận query parameter `articleId`. Ở đây ta dùng thuộc tính `defaultValue`, nhận giá trị mặc định nếu không có giá trị nào được cung cấp — mặc định là 0.

**Ví dụ:**

```java
@GetMapping("/api/v3/article")
public ResponseEntity<String> getArticleTopicOrDefault(@RequestParam(defaultValue = "0") Integer articleId) {
    if (!articleTopics.containsKey(articleId)) {
        articleId = 0;
    }
    return ResponseEntity.ok(articleId + " " + articleTopics.get(articleId));
}
```

**Kiểm thử API bằng Postman:** nếu không cung cấp query parameter, giá trị mặc định được trả về.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210173459/5-660x406.jpg)

Nếu giá trị được cung cấp không tồn tại trong cơ sở dữ liệu, giá trị mặc định được trả về.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210173518/6-660x403.jpg)

## Dùng @RequestParam để ánh xạ query parameter nhiều giá trị

Ta có endpoint `/api/v4/article` để đăng chủ đề bài viết, nhận một danh sách làm query parameter.

**Ví dụ:**

```java
@PostMapping("/api/v4/article")
public ResponseEntity<String> postMultipleArticleTopics(@RequestParam List<String> names) {
    for (String topic : names) {
        articleTopics.put(ID++, topic);
    }
    return ResponseEntity.accepted().body("Saved: " + names);
}
```

**Kiểm thử API bằng Postman:** `@RequestParam List<String> names` cho phép bạn nhận nhiều giá trị cho tham số `names`. Method lưu từng chủ đề vào cơ sở dữ liệu và trả về thông báo thành công.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220210180719/7-660x405.jpg)

## Cài đặt đầy đủ

Đây là cài đặt đầy đủ của một Spring MVC controller minh họa cách dùng `@RequestParam` trong nhiều tình huống:

```java
package com.example.springmvc.RequestParamAnnotation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ArticleController {

    static int ID = 1;

    public static Map<Integer, String> articleTopics = new HashMap<>();

    static {
        articleTopics.put(0, "GFG"); // Default entry
    }

    @GetMapping("/api/v1/article")
    public ResponseEntity<String> getArticleTopic(@RequestParam Integer articleId) {
        if (articleTopics.containsKey(articleId)) {
            return ResponseEntity.ok(articleId + " " + articleTopics.get(articleId));
        }
        return ResponseEntity.badRequest().body("Article does not exist");
    }

    @PostMapping("/api/v2/article")
    public ResponseEntity<String> postArticleTopic(@RequestParam("name") String articleName) {
        if (articleTopics.containsValue(articleName)) {
            return ResponseEntity.badRequest().body("Article already exists");
        }
        int currentArticleID = ID++;
        articleTopics.put(currentArticleID, articleName);
        return ResponseEntity.ok("Saved: [" + currentArticleID + ", " + articleTopics.get(currentArticleID) + "]");
    }

    @GetMapping("/api/v3/article")
    public ResponseEntity<String> getArticleTopicOrDefault(@RequestParam(defaultValue = "0") Integer articleId) {
        if (!articleTopics.containsKey(articleId)) {
            articleId = 0; // Fallback to default if the provided ID is invalid
        }
        return ResponseEntity.ok(articleId + " " + articleTopics.get(articleId));
    }

    @PostMapping("/api/v4/article")
    public ResponseEntity<String> postMultipleArticleTopics(@RequestParam List<String> names) {
        for (String topic : names) {
            articleTopics.put(ID++, topic);
        }
        return ResponseEntity.accepted().body("Saved: " + names);
    }
}
```

> **Lưu ý:** `@RestController` là một annotation tiện lợi dùng để tạo RESTful controller.

Nếu dùng Gradle làm công cụ build cho project Spring Boot, ta cần thêm các dependency này vào file `build.gradle`.

```groovy
dependencies {
implementation 'org.springframework.boot:spring-boot-starter-web'
implementation 'jakarta.validation:jakarta.validation-api:3.0.2' // Updated validation API
 compileOnly 'org.projectlombok:lombok'
annotationProcessor 'org.projectlombok:lombok'
testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```
