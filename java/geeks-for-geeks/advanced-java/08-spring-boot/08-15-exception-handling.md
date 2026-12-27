# Xử lý exception trong Spring Boot

> Nguồn: https://www.geeksforgeeks.org/springboot/exception-handling-in-spring-boot/

Xử lý exception trong Spring Boot giúp xử lý các lỗi và exception xuất hiện trong API, mang lại một ứng dụng doanh nghiệp vững chắc. Bài này trình bày nhiều cách xử lý exception và cách trả về response lỗi có ý nghĩa cho client trong một project Spring Boot.

### Các cách tiếp cận chính để xử lý exception trong Spring Boot

Đây là một số cách tiếp cận chính để xử lý exception trong Spring Boot:

- Xử lý exception mặc định của Spring Boot
- Dùng annotation `@ExceptionHandler`
- Dùng `@ControllerAdvice` để xử lý exception toàn cục

Xem thêm phần tương ứng trong Spring MVC: [Spring MVC – Xử lý exception](../07-spring-mvc/07-14-exception-handling.md).

## Project ví dụ đơn giản về xử lý exception trong Spring Boot

Hãy thực hiện thiết lập ban đầu để tìm hiểu sâu từng cách tiếp cận.

### Thiết lập ban đầu

Để tạo một project Spring Boot đơn giản bằng Spring Initializr, hãy tham khảo [bài này](https://www.geeksforgeeks.org/springboot/how-to-create-a-basic-application-in-java-spring-boot/). Giờ hãy phát triển một RESTful web service Spring Boot thực hiện các thao tác CRUD trên entity Customer. Ta sẽ dùng cơ sở dữ liệu MySQL để lưu mọi dữ liệu cần thiết.

### Bước 1: Tạo class JPA Entity `Customer`

Ta sẽ tạo class `Customer`, biểu diễn entity cho cơ sở dữ liệu. Class có annotation [@Entity](https://www.geeksforgeeks.org/advance-java/jpa-entity-introduction/).

```java
package com.customer.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String address;
    private String email;
}
```

**Giải thích:** class này biểu diễn một JPA entity dùng để lưu thông tin khách hàng trong một bảng cơ sở dữ liệu. Nó dùng các annotation của Lombok để giảm code rườm rà bằng cách tự động sinh getter, setter và constructor.

### Bước 2: Tạo interface CustomerRepository

Tiếp theo, ta tạo interface repository cho các thao tác CRUD trên entity `Customer`. Interface này kế thừa `JpaRepository`, cung cấp sẵn các method truy cập dữ liệu.

```java
// Creating a repository interface extending JpaRepository
package com.customer.repository;

import com.customer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
}
```

> **Lưu ý:** interface `CustomerRepository` có annotation `@Repository` và kế thừa `JpaRepository` của [Spring Data JPA](https://www.geeksforgeeks.org/java/spring-boot-spring-data-jpa/).

> *Ghi chú của người dịch: file này thiếu `import java.util.Optional;` nên sẽ không biên dịch được.*

### Bước 3: Tạo các custom exception

Giờ ta sẽ tạo hai custom exception:

**CustomerAlreadyExistsException:** exception này có thể được ném khi người dùng cố thêm một khách hàng đã tồn tại trong cơ sở dữ liệu.

```java
package com.customer.exception;

public class CustomerAlreadyExistsException extends RuntimeException {
    private String message;

    public CustomerAlreadyExistsException() {}

    public CustomerAlreadyExistsException(String msg) {
        super(msg);
        this.message = msg;
    }
}
```

**NoSuchCustomerExistsException:** exception này có thể được ném khi người dùng cố xóa hoặc cập nhật một bản ghi khách hàng không tồn tại trong cơ sở dữ liệu.

```java
// Creating a custom exception that can be thrown when a user tries to update/delete a customer that doesn't exist
package com.customer.exception;

public class NoSuchCustomerExistsException extends RuntimeException {
    private String message;

    public NoSuchCustomerExistsException() {}

    public NoSuchCustomerExistsException(String msg) {
        super(msg);
        this.message = msg;
    }
}
```

> **Lưu ý:** cả hai class custom exception đều kế thừa `RuntimeException`.

### Bước 4: Tạo tầng Service

Interface `CustomerService` định nghĩa ba method:

- `Customer getCustomer(Long id)`: lấy bản ghi khách hàng theo id. Method này ném `NoSuchElementException` khi không tìm thấy bản ghi khách hàng với id đã cho.
- `String addCustomer(Customer customer)`: thêm thông tin một Customer mới vào cơ sở dữ liệu. Method này ném `CustomerAlreadyExistsException` khi người dùng cố thêm một khách hàng đã tồn tại.
- `String updateCustomer(Customer customer)`: cập nhật thông tin của Customer đã có. Method này ném `NoSuchCustomerExistsException` khi người dùng cố cập nhật thông tin của một khách hàng không tồn tại trong cơ sở dữ liệu.

Interface và class cài đặt service như sau:

**Interface CustomerService:**

```java
// Creating service interface
package com.customer.service;
import com.customer.model.Customer;

public interface CustomerService {

    // Method to get customer by its Id
    Customer getCustomer(Long id);

    // Method to add a new Customer
    // into the database
    String addCustomer(Customer customer);

    // Method to update details of a Customer
    String updateCustomer(Customer customer);
}
```

**Class cài đặt CustomerServiceImpl:**

```java
package com.customer.service;

import com.customer.exception.CustomerAlreadyExistsException;
import com.customer.exception.NoSuchCustomerExistsException;
import com.customer.model.Customer;
import com.customer.repository.CustomerRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerRepository customerRespository;

    // Method to get customer by Id. Throws
    // NoSuchElementException for invalid Id
    public Customer getCustomer(Long id) {
        return customerRespository.findById(id).orElseThrow(
            () -> new NoSuchElementException("NO CUSTOMER PRESENT WITH ID = " + id));
    }

  
    // Simplifying the addCustomer and updateCustomer
    // methods with Optional for better readability.
    
    public String addCustomer(Customer customer) {
        Optional<Customer> existingCustomer = customerRespository.findById(customer.getId());
        if (!existingCustomer.isPresent()) {
            customerRespository.save(customer);
            return "Customer added successfully";
        } else {
            throw new CustomerAlreadyExistsException("Customer already exists!!");
        }
    }

    public String updateCustomer(Customer customer) {
        Optional<Customer> existingCustomer = customerRespository.findById(customer.getId());
        if (!existingCustomer.isPresent()) {
            throw new NoSuchCustomerExistsException("No Such Customer exists!!");
        } else {
            existingCustomer.get().setName(customer.getName());
            existingCustomer.get().setAddress(customer.getAddress());
            customerRespository.save(existingCustomer.get());
            return "Record updated Successfully";
        }
    }
}
```

> *Ghi chú của người dịch:*
>
> - *Thiếu `import java.util.NoSuchElementException;` (cả ở class này và ở `CustomerController` bên dưới).*
> - *Vì `id` được sinh tự động (`IDENTITY`), client thường gửi customer mới không có `id`; khi đó `findById(null)` ném `IllegalArgumentException` (lỗi 500) chứ không thêm được khách hàng. Kiểm tra trùng nên dựa trên một trường khác, ví dụ `findByEmail` mà repository đã khai báo.*

### Bước 5: Tạo CustomerController

Controller cung cấp các endpoint RESTful cho các thao tác liên quan tới khách hàng. Các method trong class này sẽ ném exception, và ta sẽ xử lý chúng bằng nhiều kỹ thuật xử lý exception khác nhau.

```java
package com.customer.controller;

import com.customer.exception.CustomerAlreadyExistsException;
import com.customer.exception.ErrorResponse;
import com.customer.exception.NoSuchCustomerExistsException;
import com.customer.model.Customer;
import com.customer.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerController {

    @Autowired private CustomerService customerService;

    // Get Customer by Id
    @GetMapping("/getCustomer/{id}")
    public Customer getCustomer(@PathVariable("id") Long id) {
        return customerService.getCustomer(id);
    }

    // Add new Customer
    @PostMapping("/addCustomer")
    public String addcustomer(@RequestBody Customer customer) {
        return customerService.addCustomer(customer);
    }

    // Update Customer details
    @PutMapping("/updateCustomer")
    public String updateCustomer(@RequestBody Customer customer) {
        return customerService.updateCustomer(customer);
    }

    // Adding exception handlers for NoSuchCustomerExistsException 
    // and NoSuchElementException.
    @ExceptionHandler(value = NoSuchCustomerExistsException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNoSuchCustomerExistsException(NoSuchCustomerExistsException ex) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
    }

    @ExceptionHandler(value = NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNoSuchElementException(NoSuchElementException ex) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
    }
}
```

> *Ghi chú của người dịch: controller này đã có sẵn handler cho `NoSuchElementException` và `NoSuchCustomerExistsException`. Vì handler ở mức controller được ưu tiên hơn handler toàn cục, nên phần 1 (xử lý mặc định của Spring Boot) và phần 3 (`@ControllerAdvice`) bên dưới chỉ đúng như mô tả nếu bạn bỏ hai handler này khỏi controller.*

## Xử lý exception trong Spring Boot

Giờ hãy xem qua các cách xử lý exception được ném ra trong project này.

### 1. Xử lý exception mặc định của Spring Boot

Method `getCustomer()` của `CustomerController` dùng để lấy khách hàng theo Id cho trước. Nó ném `NoSuchElementException` khi không tìm thấy bản ghi Customer với id đã cho. Khi chạy ứng dụng Spring Boot và gọi API `/getCustomer` với một Customer Id không hợp lệ, ta nhận được `NoSuchElementException` được Spring Boot xử lý hoàn toàn như sau:

![getCustomer API Testing](https://media.geeksforgeeks.org/wp-content/uploads/20220302002559/default.jpg)

Spring Boot cung cấp một response lỗi có hệ thống cho người dùng với các thông tin như timestamp, HTTP status code, error, message và path.

### 2. Dùng annotation @ExceptionHandler

- Annotation `@ExceptionHandler` do Spring Boot cung cấp có thể được dùng để xử lý exception trong các class Handler hoặc method Handler cụ thể.
- Bất kỳ method nào có annotation này đều được cấu hình Spring tự động nhận diện là một Exception Handler Method.
- Một Exception Handler method xử lý mọi exception được truyền trong tham số và các lớp con của chúng.
- Nó cũng có thể được cấu hình để trả về một response lỗi cụ thể cho người dùng.

Vậy hãy tạo một class `ErrorResponse` tùy chỉnh để exception được truyền đạt tới người dùng rõ ràng và ngắn gọn như sau:

```java
// Custom Error Response Class
package com.customer.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    private int statusCode;
    private String message;

    public ErrorResponse(String message)
    {
        super();
        this.message = message;
    }
}
```

Method `addCustomer()` của `CustomerController` ném `CustomerAlreadyExistsException` khi người dùng cố thêm một Customer đã tồn tại trong cơ sở dữ liệu; ngược lại nó lưu thông tin khách hàng.

Để xử lý exception này, hãy định nghĩa một handler method `handleCustomerAlreadyExistsException()` trong `CustomerController`. Khi đó, mỗi khi `addCustomer()` ném `CustomerAlreadyExistsException`, handler method được gọi và trả về một `ErrorResponse` phù hợp cho người dùng.

```java
// Exception Handler method added in CustomerController to handle CustomerAlreadyExistsException
@ExceptionHandler(value = CustomerAlreadyExistsException.class)
@ResponseStatus(HttpStatus.CONFLICT)
public ErrorResponse handleCustomerAlreadyExistsException(CustomerAlreadyExistsException ex) {
    return new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage());
}
```

> **Lưu ý:** Spring Boot cho phép đánh annotation `@ResponseStatus` lên một method để trả về HTTP Status Code mong muốn.

Khi chạy ứng dụng Spring Boot và gọi API `/addCustomer` với một Customer đã tồn tại, `CustomerAlreadyExistsException` được handler method xử lý hoàn toàn như sau:

![addCustomer API Testing](https://media.geeksforgeeks.org/wp-content/uploads/20220302004101/Exceptionhandlerr.jpg)

### 3. Dùng @ControllerAdvice để xử lý exception toàn cục

- `@ControllerAdvice` được dùng để xử lý exception toàn cục cho mọi controller trong ứng dụng Spring Boot. Nó cho phép định nghĩa cơ chế xử lý exception tập trung thay vì viết handler riêng trong từng controller.
- Riêng `@ControllerAdvice` không tự động xử lý mọi exception. Bạn phải dùng `@ExceptionHandler(ExceptionClass.class)` để chỉ định method nào xử lý exception nào. Mỗi handler method chịu trách nhiệm xử lý một loại exception cụ thể.

Method `updateCustomer()` trong `CustomerController` ném `NoSuchCustomerExistsException` khi người dùng cố cập nhật một khách hàng không tồn tại trong cơ sở dữ liệu. Để xử lý exception này toàn cục, ta định nghĩa một class riêng có annotation `@ControllerAdvice`.

```java
// Class to handle exceptions globally
package com.customer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = NoSuchCustomerExistsException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public @ResponseBody ErrorResponse handleException(NoSuchCustomerExistsException ex) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage());
    }
}
```

Khi chạy ứng dụng Spring Boot và gọi API `/updateCustomer` với thông tin khách hàng không hợp lệ, `NoSuchCustomerExistsException` được ném ra và được handler method trong class `GlobalExceptionHandler` xử lý hoàn toàn như sau:

![updateCustomer API Testing](https://media.geeksforgeeks.org/wp-content/uploads/20220302005014/controlleradvice1.jpg)
