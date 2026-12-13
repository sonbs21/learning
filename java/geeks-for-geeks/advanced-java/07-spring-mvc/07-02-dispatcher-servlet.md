# DispatcherServlet trong Spring là gì?

> Nguồn: https://www.geeksforgeeks.org/java/what-is-dispatcher-servlet-in-spring/

`DispatcherServlet` trong Spring là thành phần trung tâm của framework [Spring MVC](07-01-spring-mvc-framework.md), đóng vai trò front controller. Nó nhận mọi HTTP request đến, chuyển chúng tới các controller phù hợp, và quản lý quá trình tạo response, bao gồm handler mapping và phân giải view.

- Xử lý request đến và định tuyến chúng tới các controller phù hợp
- Cho controller biết cách xử lý request và trả về response.
- Sau khi controller xử lý request, nó chọn view phù hợp để hiển thị kết quả (ví dụ một trang web).

![spring_mvc_architecture](https://media.geeksforgeeks.org/wp-content/uploads/20260228113317618539/spring_mvc_architecture.webp)
*Dispatcher Servlet*

## Cách hoạt động

- **DispatcherServlet:** nhận HTTP request đến.
- **HandlerMapping:** xác định controller phù hợp dựa trên URL của request.
- **HandlerAdapter:** gọi controller đã được ánh xạ bằng handler adapter phù hợp.
- **Controller:** xử lý request và trả về một đối tượng `ModelAndView` (hoặc dữ liệu response với REST API).
- **View Resolver:** phân giải tên view logic thành view thực tế (ví dụ một template JSP hoặc Thymeleaf).
- **View:** render response bằng dữ liệu model.
- **Response:** response đã render được gửi trở lại client.

## Các bước thiết lập DispatcherServlet trong Spring MVC

Trong một ứng dụng Spring MVC, `DispatcherServlet` đóng vai trò front controller, xử lý mọi request đến. Làm theo các bước sau để thiết lập nó:

> **Lưu ý:** ta sẽ dùng [Spring Tool Suite 4 (STS)](https://www.geeksforgeeks.org/advance-java/installing-spring-tool-suite-on-windows/) hoặc Eclipse IDE cho project này. Tham khảo bài viết đó để biết hướng dẫn cài đặt.

### Bước 1: Tạo Dynamic Web Project trong STS (Spring Tool Suite) hoặc Eclipse

- Mở Spring Tool Suite (STS) hoặc Eclipse.
- Vào File -> New -> Dynamic Web Project.
- Nhập tên project (ví dụ: SpringMVCApp), chọn Apache Tomcat làm target runtime và nhấn Finish.

### Bước 2: Thêm các file JAR của Spring Framework

- Tải các thư viện Spring Framework từ trang chính thức.
- Thêm các file JAR cần thiết vào thư mục `WEB-INF/lib` của project.

### Bước 3: Cấu hình Apache Tomcat

- Cài Apache Tomcat và cấu hình nó trong IDE (STS hoặc Eclipse).
- Vào Window -> Preferences -> Server -> Runtime Environments, thêm Apache Tomcat.
- Deploy project bằng cách chuột phải và chọn Run on Server.

### Bước 4: Cấu hình DispatcherServlet trong web.xml

- Mở `src/main/webapp/WEB-INF/web.xml`.
- Thêm cấu hình sau cho `DispatcherServlet`.

```xml
<servlet>
    <servlet-name>frontcontroller-dispatcher</servlet-name>
    <servlet-class>
        org.springframework.web.servlet.DispatcherServlet
    </servlet-class>
    <load-on-startup>1</load-on-startup>
</servlet>

<servlet-mapping>
    <servlet-name>frontcontroller-dispatcher</servlet-name>
    <url-pattern>/</url-pattern>
</servlet-mapping>
```

### Bước 5: Tạo file cấu hình Spring

- Tạo một file XML mới tên `frontcontroller-dispatcher-servlet.xml` trong `WEB-INF`.
- Thêm cấu hình Spring bean cơ bản và component scanning.

> *Ghi chú của người dịch: tên file này không phải tùy ý — theo mặc định, `DispatcherServlet` tìm file `WEB-INF/<servlet-name>-servlet.xml`, ở đây `<servlet-name>` là `frontcontroller-dispatcher`. Bài gốc không đưa nội dung file này.*

### Bước 6: Chạy ứng dụng

- Deploy ứng dụng lên Tomcat bằng Run on Server.
- Kiểm tra console để chắc chắn `DispatcherServlet` đã khởi tạo mà không có lỗi.

## Các bước thiết lập DispatcherServlet trong Spring Boot

Trong một ứng dụng Spring Boot, `DispatcherServlet` được cấu hình tự động như một phần của dependency Spring Web. Dưới đây là giải thích đơn giản về cách thiết lập:

### Bước 1: Tạo project Spring Boot

1. Vào [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/)
2. Cấu hình project:
   - Project Type: Maven
   - Language: Java
   - Spring Boot Version: 3.x (phiên bản mới nhất)
   - Dependencies: Spring Web (cho RESTful API và thiết lập DispatcherServlet)
3. Nhấn Generate, một file `.zip` của project Spring Boot sẽ được tải về.
4. Giải nén file và mở nó trong IDE (ví dụ: Eclipse hoặc STS).

### Bước 2: Import project vào IDE

1. Import project:
   - Mở IDE.
   - Vào File -> New -> Project from Existing Sources.
   - Chọn file `pom.xml` (với Maven) để import project.
2. Chờ Maven tải dependency:
   - Maven sẽ tự động tải mọi dependency cần thiết dựa trên cấu hình `pom.xml`.

### Bước 3: Tạo class Model

```java
package com.example.demo.model;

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

### Bước 4: Tạo class Controller

```java
package com.example.demo.controller;

import com.example.demo.model.Details;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DetailsController {

    private List<Details> detailsList = new ArrayList<>();

    // GET endpoint to fetch all details
    @GetMapping("/details")
    public List<Details> getAllDetails() {
        return detailsList;
    }

    // POST endpoint to add new detail
    @PostMapping("/details")
    public String addDetails(@RequestBody Details details) {
        detailsList.add(details);
        return "Data Inserted Successfully";
    }

    // PUT endpoint to update a detail by ID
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

    // DELETE endpoint to remove a detail by ID
    @DeleteMapping("/details/{id}")
    public String deleteDetails(@PathVariable int id) {
        detailsList.removeIf(details -> details.getId() == id);
        return "Data Deleted Successfully";
    }
}
```

### Bước 5: Tạo class ứng dụng chính của Spring Boot

Đây là điểm vào (entry point) của ứng dụng Spring Boot. Nó có annotation `@SpringBootApplication`, báo cho Spring Boot khởi động ứng dụng.

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

### Bước 6: Cấu hình DispatcherServlet (tùy chọn trong Spring Boot)

- Trong Spring Boot, bạn không cần cấu hình tường minh `DispatcherServlet` trong file `web.xml` vì Spring Boot cung cấp một servlet container nhúng (như Tomcat).
- Nếu muốn tùy chỉnh `DispatcherServlet`, bạn có thể cấu hình nó bằng code.

```java
package com.example.demo.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;

@Configuration
public class WebConfig {

    @Bean
    public ServletRegistrationBean<DispatcherServlet> dispatcherServlet() {
        DispatcherServlet dispatcherServlet = new DispatcherServlet();
        ServletRegistrationBean<DispatcherServlet> registrationBean = new ServletRegistrationBean<>(dispatcherServlet);
        registrationBean.addUrlMappings("/api/*");  // Customize URL mapping
        return registrationBean;
    }
}
```

> *Ghi chú của người dịch: nếu dùng cấu hình này, servlet được map ở `/api/*` và controller lại có `@RequestMapping("/api")`, nên URL thực tế sẽ là `/api/api/details`. Cấu hình ở bước này là tùy chọn; bỏ nó đi thì URL là `/api/details`.*

### Bước 7: Chạy ứng dụng Spring Boot

- Trong IDE, chạy class `DemoApplication` (class có `@SpringBootApplication`).
- Spring Boot mặc định sẽ khởi động một Tomcat server nhúng, và ứng dụng sẽ có tại

http://localhost:8080.
