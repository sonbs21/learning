# Cách lấy tất cả các bean do Spring quản lý

> Nguồn: https://www.geeksforgeeks.org/advance-java/how-to-get-all-spring-managed-beans/

Trong một ứng dụng Spring, bean là các thành phần cốt lõi được Spring IoC (Inversion of Control) container tạo ra và quản lý. Chúng thường được đánh các stereotype annotation như `@Component`, `@Service`, `@Repository` hoặc `@Controller`.

Trong lúc debug hoặc phân tích, việc lấy ra tất cả các bean được quản lý thường rất hữu ích để kiểm tra những component nào đã được đăng ký trong Spring context.

### Điều kiện tiên quyết

- Hiểu biết cơ bản về Spring Boot
- Quen thuộc với các stereotype annotation của Spring
- Có kiến thức tốt về Java và Spring Framework

## Các cách lấy tất cả các bean được quản lý

Spring cung cấp nhiều cách để truy cập tất cả các bean đã đăng ký trong `ApplicationContext`.

Một trong những cách đơn giản nhất là dùng method `getBeanDefinitionNames()` của interface `ApplicationContext`. Method này trả về một mảng tên của tất cả các bean do Spring container quản lý.

## Cài đặt từng bước

Hãy xây dựng một ứng dụng Spring Boot đơn giản liệt kê tất cả các bean do Spring container quản lý.

### Bước 1: Tạo project Spring Boot

Dùng Spring Initializr để tạo một project Spring Boot mới. Thêm các dependency sau:

- Spring Web
- Spring DevTools
- Lombok

Sau khi tạo project, cấu trúc file sẽ trông như dưới đây.

![Folder Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240404145653/beanfile.png)

### Bước 2: Cấu hình ứng dụng

Trong file `application.properties`, đặt port cho server.

```properties
server.port= 8080
```

### Bước 3: Tạo các bean mẫu

Tạo một package tên `bean` và định nghĩa ba bean mẫu.

> *Ghi chú của người dịch: bài gốc nói tạo package `bean`, nhưng code bên dưới dùng package `org.example.springgetallbeans.beans` (có chữ s).*

**ExampleBean1.java:**

```java
package org.example.springgetallbeans.beans;

import org.springframework.stereotype.Component;

@Component("bean1")
public class ExampleBean1 {
    @Override
    public String toString() {
        return "This is ExampleBean1";
    }
}
```

**ExampleBean2.java:**

```java
package org.example.springgetallbeans.beans;

import org.springframework.stereotype.Component;

@Component("bean2")
public class ExampleBean2 {
    @Override
    public String toString() {
        return "This is ExampleBean2";
    }
}
```

**ExampleBean3.java:**

```java
package org.example.springgetallbeans.beans;

import org.springframework.stereotype.Component;

@Component("bean3")
public class ExampleBean3 {
    @Override
    public String toString() {
        return "This is ExampleBean3";
    }
}
```

### Bước 4: Tạo Controller để truy cập các bean

Tạo một package mới tên `controller` và định nghĩa một class controller.

```java
package org.example.springgetallbeans.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BeanController {

    @Autowired
    private ApplicationContext applicationContext;

    // Retrieve all bean names managed by Spring container
    @GetMapping("/beans")
    public String getAllBeans() {
        StringBuilder result = new StringBuilder();
        String[] allBeans = applicationContext.getBeanDefinitionNames();
        for (String beanName : allBeans) {
            result.append(beanName).append("\n");
        }
        return result.toString();
    }

    // Retrieve specific beans by name
    @GetMapping("/bean1")
    public String getBean1() {
        return applicationContext.getBean("bean1").toString();
    }

    @GetMapping("/bean2")
    public String getBean2() {
        return applicationContext.getBean("bean2").toString();
    }

    @GetMapping("/bean3")
    public String getBean3() {
        return applicationContext.getBean("bean3").toString();
    }
}
```

**Giải thích:**

- Endpoint `/beans` lấy tên của tất cả các bean đã đăng ký trong `ApplicationContext`.
- Các endpoint `/bean1`, `/bean2` và `/bean3` trả về chuỗi biểu diễn của các bean tương ứng.
- `ApplicationContext` được autowire để cung cấp quyền truy cập vào các bean được quản lý.

### Bước 5: Định nghĩa class ứng dụng chính

**SpringGetAllBeansApplication.java**

```java
package org.example.springgetallbeans;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringGetAllBeansApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringGetAllBeansApplication.class, args);
    }
}
```

Class này khởi động (bootstrap) ứng dụng Spring Boot và bật component scanning cùng auto-configuration.

### Bước 6: Chạy ứng dụng

Chạy ứng dụng dưới dạng Spring Boot Application. Khi khởi động xong, nó sẽ chạy trên port 8080.

![Application Runs](https://media.geeksforgeeks.org/wp-content/uploads/20240404150038/beanlog-compressed.jpg)

## Kết quả của các endpoint

### Lấy Bean1:

```
GET http://localhost:8080/bean1
```

Kết quả trên Postman:

![Get the Bean1](https://media.geeksforgeeks.org/wp-content/uploads/20240404150101/postbean1.png)

### Lấy Bean2:

```
GET http://localhost:8080/bean2
```

Kết quả trên Postman:

![Get the Bean2](https://media.geeksforgeeks.org/wp-content/uploads/20240404150118/postbean2.png)

### Lấy Bean3:

```
GET http://localhost:8080/bean3
```

Kết quả trên Postman:

![Get the Bean3](https://media.geeksforgeeks.org/wp-content/uploads/20240404150135/postbean3.png)

### Lấy tất cả các Bean:

```
GET http://localhost:8080/beans
```

![Get All the Beans](https://media.geeksforgeeks.org/wp-content/uploads/20240404150234/postallbeans-compressed.jpg)

> **Lưu ý:** danh sách lấy từ `/beans` không chỉ gồm các bean tự định nghĩa (`bean1`, `bean2`, `bean3`) mà còn gồm các bean nội bộ của Spring và các thành phần auto-configuration mà Spring Boot tự động đăng ký.
