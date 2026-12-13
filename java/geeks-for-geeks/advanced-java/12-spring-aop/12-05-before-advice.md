# Spring Boot – AOP Before Advice

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-aop-before-advice/

Trong [Spring AOP](12-01-introduction-to-spring-aop.md), Before Advice được dùng để thực thi một đoạn code trước khi phương thức đích chạy. Nó được định nghĩa bằng annotation `@Before` và thường được dùng cho các việc như ghi log, kiểm tra dữ liệu hoặc kiểm tra bảo mật. Điều này giúp tách các mối quan tâm cắt ngang khỏi logic nghiệp vụ chính.

- Advice `@Before` chạy trước khi phương thức đích (join point) được thực thi.
- Chủ yếu được dùng để ghi log, kiểm tra dữ liệu hoặc kiểm tra xác thực.
- Nếu phương thức advice ném exception, phương thức đích sẽ không được thực thi.

**Cú pháp:**

```java
@Aspect
public class BeforeExample {
    @Before("execution(* com.xyz.dao.*.*(..))")
    public void doAccessCheck() {
        // ...
    }
}
```

### Các bước cài đặt Before Advice trong Spring Boot

Hãy cùng tìm hiểu các bước cần thiết để cài đặt advice `@Before` trong một ứng dụng Spring Boot; advice này chạy trước khi phương thức đích chạy.

#### Bước 1: Tạo project Spring Boot

Mở [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/) và điền các thông tin sau:

- Group: `com.beforeadvice`
- Artifact: `aop-before-advice-example`
- Dependencies: Spring Web

Tải project về, giải nén file ZIP và import project vào IDE.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220122822/beforeadvice1.PNG)

#### Bước 2: Thêm dependency Spring AOP

Thêm dependency sau vào `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

#### Bước 3: Tạo lớp model

Tạo package `com.beforeadvice.model` và thêm lớp `Student.java` để lưu thông tin sinh viên (`firstName` và `secondName`).

Lớp `Student`:

```java
package com.beforeadvice.model;

public class Student {
    private String firstName;
    private String secondName;

    public Student() {}

    public String getFirstName() { return firstName; }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getSecondName() { return secondName; }

    public void setSecondName(String secondName)
    {
        this.secondName = secondName;
    }
}
```

#### Bước 4: Tạo lớp service

Tạo package `com.beforeadvice.service` và thêm `StudentService.java`. Lớp này chứa phương thức `addStudent()`, tạo và trả về một đối tượng sinh viên.

Lớp `StudentService`:

```java
package com.beforeadvice.service;

import com.beforeadvice.model.Student;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    public Student addStudent(String fname, String sname)
    {
        System.out.println(
            "Add student service method called");
        Student stud = new Student();
        stud.setFirstName(fname);
        stud.setSecondName(sname);
        return stud;
    }
}
```

#### Bước 5: Tạo lớp controller

Tạo package `com.beforeadvice.controller` và thêm `StudentController.java`. Controller này xử lý request GET `/add` và gọi phương thức của `StudentService`.

Lớp `StudentController`:

```java
package com.beforeadvice.controller;

import com.beforeadvice.model.Student;
import com.beforeadvice.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {

    @Autowired private StudentService studentService;

    @GetMapping(value = "/add")
    public Student addStudent(
        @RequestParam("firstName") String firstName,
        @RequestParam("secondName") String secondName)
    {
        return studentService.addStudent(firstName,
                                         secondName);
    }
}
```

#### Bước 6: Tạo lớp aspect

Tạo package `com.beforeadvice.aspect` và thêm `StudentServiceAspect.java`.

- Định nghĩa một pointcut nhắm tới các phương thức service.
- Thêm advice `@Before` để chạy trước khi phương thức service thực thi.

Lớp `StudentServiceAspect`:

```java
package com.beforeadvice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentServiceAspect {

    // the pointcut expression specifying execution of any
    // method in com.beforeadvice.service.StudentService
    // class of any return type with 0 or more number of
    // arguments
    @Pointcut("execution(* com.beforeadvice.service.StudentService.*(..)) ")
    private void anyStudentService() {} // the pointcut signature

    @Before("anyStudentService() && args(fname, sname)")
    public void beforeAdvice(JoinPoint joinPoint,
                             String fname, String sname)
    {
        System.out.println(
            "Before method:" + joinPoint.getSignature()+ "\n Adding Student with first name- " 
              + fname + ", second name- " + sname);
    }
}
```

*Ghi chú của người dịch: `args(fname, sname)` vừa thu hẹp pointcut (chỉ khớp phương thức có đúng hai tham số kiểu `String`, theo kiểu của tham số cùng tên trong advice) vừa gắn giá trị hai tham số đó vào `fname` và `sname` của advice. `JoinPoint` luôn phải là tham số đầu tiên.*

#### Bước 7: Chạy ứng dụng

Chạy project như một ứng dụng Spring Boot và mở trình duyệt.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220135356/url.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220135734/output1.PNG)

*Ghi chú của người dịch: URL trong hình có dạng `http://localhost:8080/add?firstName=...&secondName=...`.*

#### Giải thích kết quả

1. Advice `@Before` chạy trước, ghi log thông tin phương thức và tên sinh viên.
2. Phương thức `StudentService.addStudent()` thực thi và tạo đối tượng sinh viên.
3. Controller trả về thông tin sinh viên trong response.
