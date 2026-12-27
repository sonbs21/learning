# Validation trong Spring Boot

> Nguồn: https://www.geeksforgeeks.org/java/validation-in-spring-boot/

Validation trong [Spring Boot](08-01-introduction-to-spring-boot.md) kiểm tra xem dữ liệu đến có thỏa mãn các ràng buộc định sẵn hay không trước khi ứng dụng xử lý. Nó giúp duy trì độ chính xác và nhất quán của dữ liệu bằng cách từ chối dữ liệu đầu vào không hợp lệ.

- Hỗ trợ validation dựa trên annotation cho request parameter, path variable và đối tượng Java.
- Cung cấp response lỗi có ý nghĩa khi giá trị đầu vào vi phạm ràng buộc validation.

### Validation hoạt động như thế nào trong Spring Boot

Spring Boot tích hợp Bean Validation, thường dùng Hibernate Validator, để kiểm tra dữ liệu đến dựa trên các ràng buộc định sẵn.

- Client gửi một HTTP request tới ứng dụng.
- Spring gắn dữ liệu đến vào tham số method hoặc đối tượng Java.
- Các ràng buộc validation được đánh giá trên các giá trị được cung cấp.
- Request hợp lệ được xử lý, còn request không hợp lệ kích hoạt validation exception.
- Exception handler có thể trả thông báo lỗi phù hợp cho client.

Ví dụ, trong một hệ thống đăng ký người dùng, `@NotBlank` ngăn tên để trống, `@Email` kiểm tra định dạng địa chỉ email và `@Min(18)` đảm bảo tuổi được cung cấp ít nhất là 18.

### Vai trò của @Valid và @Validated

Spring Boot hỗ trợ `@Valid` và `@Validated` để bật validation trong các tình huống khác nhau.

- `@Valid` là annotation chuẩn của Bean Validation, thường dùng để kiểm tra đối tượng request body và các đối tượng lồng nhau.
- `@Validated` là annotation của Spring, hỗ trợ validation group và bật method validation dựa trên proxy khi đặt ở mức class.

## Cài đặt từng bước

Ví dụ sau minh họa cách kiểm tra path variable và request parameter bằng Spring Boot và xử lý các lỗi validation bằng response lỗi phù hợp.

### Bước 1: Tạo project Spring Boot dùng Gradle

Mở Spring Initializr và cấu hình project với các thiết lập sau:

- Project: Gradle
- Language: Java
- Spring Boot Version: 3.5.x
- Java Version: 21
- Packaging: JAR

Thêm các dependency cần thiết vào project Gradle.

**build.gradle**

```groovy
dependencies {
 implementation 'org.springframework.boot:spring-boot-starter-web'
 implementation 'org.springframework.boot:spring-boot-starter-validation'
 testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

Starter validation cung cấp Hibernate Validator, thư viện đánh giá các ràng buộc Bean Validation.

**Cấu trúc project:**

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20221016235702/projectstructure.gif)

Tạo tất cả các class Java sau bên trong package chính của ứng dụng.

> **Lưu ý:** bản cài đặt này dùng Spring Boot 3.x, vốn yêu cầu import `jakarta.validation` thay cho `javax.validation` cũ. Không cần dependency JPA và H2 vì ví dụ này không dùng cơ sở dữ liệu.

### Bước 2: Tạo class ứng dụng chính

Tạo class ứng dụng chính với annotation `@SpringBootApplication` để bật auto-configuration và component scanning.

**SampleValidationApplication.java**

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleValidationApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleValidationApplication.class, args);
    }
}
```

### Bước 3: Tạo class Violation

Tạo một class biểu diễn một lỗi validation riêng lẻ, chứa tên trường và thông báo lỗi tương ứng.

**Violation.java**

```java
public class Violation{

    private final String fieldName;
    private final String message;

    public Violation(String fieldName, String message){
        this.fieldName = fieldName;
        this.message = message;
    }

    public String getFieldName(){
        return fieldName;
    }

    public String getMessage(){
        return message;
    }
}
```

### Bước 4: Tạo class response lỗi validation

Tạo một class response gom các vi phạm validation và trả chúng về client dưới dạng response có cấu trúc.

**ValidationErrorResponse.java**

```java
import java.util.ArrayList;
import java.util.List;

public class ValidationErrorResponse {

    private List<Violation> violations = new ArrayList<>();

    public List<Violation> getViolations() {
        return violations;
    }

    public void setViolations(List<Violation> violations) {
        this.violations = violations;
    }
}
```

Danh sách `violations` lưu từng lỗi validation, cho phép trả nhiều vi phạm ràng buộc trong một response.

### Bước 5: Tạo Global Exception Handler

Tạo một global exception handler dùng `@ControllerAdvice` để xử lý validation exception và trả response HTTP 400 Bad Request.

**ErrorHandlingControllerAdviceSample.java**

```java
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class ErrorHandlingControllerAdviceSample{

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorResponse onConstraintValidationException(
            ConstraintViolationException e){

        ValidationErrorResponse error = new ValidationErrorResponse();

        for (ConstraintViolation<?> violation : e.getConstraintViolations()){
            error.getViolations().add(
                new Violation(
                    violation.getPropertyPath().toString(),
                    violation.getMessage()
                )
            );
        }

        return error;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorResponse onMethodArgumentNotValidException(
            MethodArgumentNotValidException e){

        ValidationErrorResponse error = new ValidationErrorResponse();

        for (FieldError fieldError : e.getBindingResult().getFieldErrors()){
            error.getViolations().add(
                new Violation(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
                )
            );
        }

        return error;
    }
}
```

**Giải thích:**

- `@ControllerAdvice` bật xử lý exception tập trung cho các controller.
- `ConstraintViolationException` xử lý các vi phạm phát sinh qua method validation dựa trên proxy.
- `MethodArgumentNotValidException` xử lý lỗi validation trong đối tượng request, như request body có annotation `@Valid`.
- `@ResponseStatus(HttpStatus.BAD_REQUEST)` đặt HTTP status của response là 400.

### Bước 6: Tạo Controller để validation

Tạo một REST controller chứa các endpoint minh họa các ràng buộc validation khác nhau trên path variable và request parameter.

**ValidateGivenParametersByController.java**

```java
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class ValidateGivenParametersByController{

    @GetMapping("/validatePathVariable/{id}")
    public ResponseEntity<String> validatePathVariable(
            @PathVariable("id") @Min(5) int id){

        return ResponseEntity.ok("valid");
    }

    @GetMapping("/validateRequestParameterWithMin")
    public ResponseEntity<String> validateRequestParameterWithMin(
            @RequestParam("id") @Min(0) int id){

        return ResponseEntity.ok("valid");
    }

    @GetMapping("/validateRequestParameterWithMax")
    public ResponseEntity<String> validateRequestParameterWithMax(
            @RequestParam("id") @Max(5) int id){

        return ResponseEntity.ok("valid");
    }

    @GetMapping("/validateRequestParameterWithEmailId")
    public ResponseEntity<String> validateRequestParameterWithEmailId(
            @RequestParam("emailId") @Email String emailId){

        return ResponseEntity.ok("valid");
    }

    @GetMapping("/validateRequestParameterWithPositive")
    public ResponseEntity<String> validateRequestParameterWithPositive(
            @RequestParam("id") @Positive int id){

        return ResponseEntity.ok("valid");
    }

    @GetMapping("/validateRequestParameterWithNegativeOrZero")
    public ResponseEntity<String> validateRequestParameterWithNegativeOrZero(
            @RequestParam("id") @NegativeOrZero int id){

        return ResponseEntity.ok("valid");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleConstraintViolationException(
            ConstraintViolationException e){

        return "Given input is not valid due to validation error: "
                + e.getMessage();
    }
}
```

**Giải thích:**

- `@RestController` định nghĩa một REST controller xử lý HTTP request.
- `@Validated` bật method validation dựa trên proxy cho controller.
- `@PathVariable` lấy giá trị từ đường dẫn URL.
- `@RequestParam` lấy query parameter từ request.
- Các annotation validation kiểm tra giá trị được cung cấp trước khi method của controller thực thi.

Exception handler ở mức controller được ưu tiên hơn global handler đối với các exception khớp trong controller này. Do đó, các endpoint này trả lỗi validation dạng văn bản thuần thay vì response JSON có cấu trúc.

Để trả response JSON có cấu trúc, hãy bỏ exception handler ở mức controller.

> **Lưu ý:** Spring Framework 6.1 trở lên còn hỗ trợ method validation có sẵn của MVC mà không cần `@Validated` ở mức class. Ví dụ này giữ validation dựa trên proxy để bảo toàn cách cài đặt gốc và hành vi xử lý exception.

### Bước 7: Chạy ứng dụng

Chạy class `SampleValidationApplication.java` từ IDE hoặc thực thi lệnh sau trong thư mục project.

**Với Windows:**

```bash
.\gradlew.bat bootRun
```

**Với Linux và macOS:**

```bash
./gradlew bootRun
```

Mặc định, ứng dụng khởi động ở cổng 8080 và sẵn sàng xử lý request đến.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221016235922/projectrun.gif)

### Bước 8: Kiểm thử các endpoint validation

Mở trình duyệt hoặc Postman để kiểm thử các ràng buộc validation khác nhau.

**Test 1: Kiểm tra path variable bằng @Min**

Annotation `@Min(5)` đảm bảo path variable lớn hơn hoặc bằng 5.

Request hợp lệ:

http://localhost:8080/validatePathVariable/90

Kết quả (200 OK)

```
valid
```

Request không hợp lệ:

http://localhost:8080/validatePathVariable/1

Vì 1 nhỏ hơn 5, ứng dụng trả về HTTP 400 Bad Request.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007151138/validatepathvariable.gif)

**Test 2: Kiểm tra request parameter bằng @Min**

Annotation `@Min(0)` đảm bảo giá trị được cung cấp lớn hơn hoặc bằng 0.

http://localhost:8080/validateRequestParameterWithMin?id=-10

Vì -10 vi phạm ràng buộc giá trị tối thiểu, ứng dụng trả về lỗi validation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007151421/validatewithmin.gif)

**Test 3: Kiểm tra request parameter bằng @Max**

Annotation `@Max(5)` đảm bảo giá trị được cung cấp không vượt quá 5.

http://localhost:8080/validateRequestParameterWithMax?id=10

Vì 10 vượt quá giá trị tối đa cho phép, ứng dụng trả về lỗi validation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007151634/validatewithmax.gif)

**Test 4: Kiểm tra email bằng @Email**

Annotation `@Email` kiểm tra giá trị được cung cấp có theo định dạng địa chỉ email chấp nhận được hay không.

http://localhost:8080/validateRequestParameterWithEmailId?emailId=a.com

Vì `a.com` không phải định dạng địa chỉ email hợp lệ, ứng dụng trả về lỗi validation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007151924/validateemail.gif)

Annotation `@Email` kiểm tra định dạng nhưng không xác minh địa chỉ email có tồn tại hay không. Hãy kết hợp nó với `@NotBlank` khi bắt buộc phải có địa chỉ email không rỗng.

**Test 5: Kiểm tra số dương bằng @Positive**

Annotation `@Positive` chỉ chấp nhận giá trị số lớn hơn 0.

http://localhost:8080/validateRequestParameterWithPositive?id=-200

Vì -200 là số âm, ứng dụng trả về lỗi validation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007152220/positivevalidation.gif)

**Test 6: Kiểm tra số âm hoặc bằng 0 bằng @NegativeOrZero**

Annotation `@NegativeOrZero` chấp nhận giá trị số nhỏ hơn hoặc bằng 0.

http://localhost:8080/validateRequestParameterWithNegativeOrZero?id=100

Vì 100 là số dương, ứng dụng trả về lỗi validation.

![](https://media.geeksforgeeks.org/wp-content/uploads/20221007152447/negativeorzero.gif)

Cả sáu request không hợp lệ đều trả về HTTP 400 Bad Request kèm thông báo validation tương ứng.

## Các thực hành tốt cho validation trong Spring Boot

- Dùng DTO để định nghĩa ràng buộc validation cho request body đến.
- Cung cấp thông báo lỗi có ý nghĩa khi validation thất bại.
- Ưu tiên xử lý exception tập trung để response API nhất quán.
- Kết hợp ràng buộc định dạng với `@NotNull` hoặc `@NotBlank` khi giá trị là bắt buộc.
- Dùng validator tùy chỉnh cho các quy tắc validation phức tạp, đặc thù của ứng dụng.
- Luôn kiểm tra ở phía server ngay cả khi đã cài đặt kiểm tra ở phía client.
