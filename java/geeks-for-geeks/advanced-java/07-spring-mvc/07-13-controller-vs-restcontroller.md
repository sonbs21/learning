# Annotation @Controller và @RestController trong Spring khác nhau thế nào

> Nguồn: https://www.geeksforgeeks.org/springboot/controller-vs-restcontroller-annotation-in-spring/

Spring Framework cung cấp hai annotation thường dùng để xử lý web request: `@Controller` và `@RestController`. Chúng có thể trông giống nhau, nhưng được thiết kế cho các mục đích khác nhau:

- `@Controller` thường được dùng cho các ứng dụng web dựa trên MVC (trả về view HTML).
- `@RestController` được dùng cho RESTful API (trả về response JSON/XML).

## Annotation @Controller

- `@Controller` là một annotation của Spring dùng để khai báo web controller trong ứng dụng MVC (Model-View-Controller).
- Nó thường làm việc cùng các view resolver (như Thymeleaf, JSP hoặc FreeMarker) để trả về trang HTML.
- Nếu muốn trả về dữ liệu JSON/XML, bạn phải dùng `@ResponseBody` trên từng method.

**Ví dụ: dùng @Controller trong ứng dụng Spring MVC**

```java
@Controller
public class HomeController {
    
    @GetMapping("/home")
    public String homePage(Model model) {
        model.addAttribute("message", "Welcome to Spring MVC!");
        
        // Returns a view (home.html or home.jsp)
        return "home"; 
    }
}
```

**Giải thích:**

- Annotation `@Controller` đánh dấu class là một Spring MVC controller.
- Method `homePage()` được ánh xạ tới `/home` và trả về view tên `home`.

## Annotation @RestController

- Annotation [@RestController](https://www.geeksforgeeks.org/advance-java/spring-rest-controller/) được dùng để tạo RESTful web service.
- Annotation này được dùng ở mức class và cho phép class xử lý các request do client gửi tới.
- `RestController` cho phép xử lý mọi REST API như request GET, POST, DELETE và PUT.
- Nó tương đương với -> `@Controller` + `@ResponseBody`

**Ví dụ: dùng @RestController trong REST API**

```java
@RestController
public class ProductController {
    
    @GetMapping("/product")
    public Product getProduct() {
        return new Product(1, "Laptop", 80000);
    }
}
```

**Giải thích:**

- Annotation `@RestController` kết hợp `@Controller` và `@ResponseBody`.
- Method `getProduct()` trả về một đối tượng `Product`, đối tượng này được tự động chuyển thành JSON.

## @Controller và @RestController

Bảng dưới đây trình bày sự khác nhau giữa annotation `@Controller` và `@RestController` trong Spring.

| Đặc điểm | @Controller | @RestController |
| --- | --- | --- |
| Định nghĩa | Annotation này dùng để đánh dấu class là Spring MVC controller. | Đây là một controller chuyên biệt dùng cho RESTful web service. |
| Kế thừa | Mở rộng từ annotation `@Component`. | Mở rộng từ annotation `@Controller`. |
| Hỗ trợ view | Trả về view trong Spring Web MVC. | Không thể trả về view. |
| Xử lý response | Cần `@ResponseBody` để gửi response dạng JSON hoặc XML. | Mặc định coi như có `@ResponseBody`, không cần khai báo tường minh. |
| Xử lý request | Dùng cho ứng dụng MVC truyền thống, nơi trả về view (JSP, Thymeleaf). | Dùng cho REST API, nơi response JSON hoặc XML được gửi thẳng tới client. |
| Phiên bản Spring | Ra đời từ Spring 2.5. | Ra đời từ Spring 4.0. |

## Khi nào dùng cái nào

Dùng `@Controller` khi:

- Bạn xây dựng ứng dụng web trả về trang HTML.
- Bạn muốn tích hợp với các template engine phía frontend như Thymeleaf hoặc JSP.

Dùng `@RestController` khi:

- Bạn xây dựng REST API cho ứng dụng di động, SPA hoặc microservice.
- Bạn cần trao đổi dữ liệu dạng JSON/XML.
