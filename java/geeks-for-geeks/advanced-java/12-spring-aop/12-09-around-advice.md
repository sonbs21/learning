# Spring Boot – AOP Around Advice

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-aop-around-advice/

Trong [Spring AOP](12-01-introduction-to-spring-aop.md), Around Advice được dùng để thực thi code cả trước và sau phương thức đích. Nó được định nghĩa bằng annotation `@Around`. Advice này được xem là mạnh nhất vì nó có thể kiểm soát việc thực thi phương thức, bằng cách quyết định có cho lời gọi phương thức đi tiếp hay không.

- Chạy cả trước và sau phương thức đích nhờ annotation `@Around`.
- Dùng `ProceedingJoinPoint` để kiểm soát luồng thực thi của phương thức.
- Hữu ích cho các trường hợp nâng cao như giám sát hiệu năng và xử lý transaction.

#### Cú pháp

```java
@Around("execution(* package_name.ClassName.methodName(..))")
public Object methodName(ProceedingJoinPoint joinPoint) throws Throwable {
    return joinPoint.proceed();
}
```

## Các bước cài đặt Around Advice

#### Bước 1: Tạo project Spring Boot

Mở [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/) và điền các thông tin sau:

- Group: `com.around`
- Artifact: `aop-around-example`
- Dependencies: Spring Web

Tải project về, giải nén file ZIP và import project vào IDE.

![out](https://media.geeksforgeeks.org/wp-content/uploads/20260313145601525811/out.png)

`pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
        xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
   xsi:schemaLocation="https://maven.apache.org/POM/4.0.0
                            https://maven.apache.org/xsd/maven-4.0.0.xsd">
<modelVersion>4.0.0</modelVersion>
<groupId>com.around_advice</groupId>
<artifactId>aop-around-advice-example</artifactId>
<version>0.0.1-SNAPSHOT</version>

<packaging>jar</packaging>  

<name>aop-around-advice-example</name>
<description>Demo project for Spring Boot AOP Around Advice</description>

 <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.2.2.RELEASE</version>
    <relativePath /> <!-- lookup parent from repository -->
 </parent>

 <properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
    <java.version>1.8</java.version>
 </properties>

<dependencies>
      <!-- dependency for spring web -->
      <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-web</artifactId>
      </dependency>

      <!-- added dependency for spring aop -->
      <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-aop</artifactId>
       </dependency>
</dependencies>

<build>
<plugins>
 <plugin>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-maven-plugin</artifactId>
 </plugin>
</plugins>
</build>

</project>
```

*Ghi chú của người dịch: Bước 1 dùng Group `com.around`, nhưng code bên dưới dùng package `com.around_advice`. Lớp main do Spring Initializr sinh ra phải nằm trong `com.around_advice` (hoặc package cha của nó) thì `@SpringBootApplication` mới quét được controller, service và aspect.*

#### Bước 2: Tạo lớp model

Tạo package `com.around_advice.model` và thêm lớp `Student.java` để lưu thông tin sinh viên như `firstName` và `secondName`.

Lớp `Student`:

```java
package com.around_advice.model;

// Class
public class Student {

    // Class data members
    private String firstName;
    private String secondName;

    // Constructors
    public Student() {}

    // Getter
    public String getFirstName() { return firstName; }

    // Setter
    public void setFirstName(String firstName)
    {
        // This keyword refers to current instance itself
        this.firstName = firstName;
    }

    // Getter
    public String getSecondName() { return secondName; }

    // Setter
    public void setSecondName(String secondName)
    {
        this.secondName = secondName;
    }
}
```

#### Bước 3: Tạo lớp service

Tạo package `com.around_advice.service` và thêm `StudentService.java`. Lớp này chứa phương thức `addStudent()`, tạo và trả về một đối tượng sinh viên.

Lớp `StudentService`:

```java
package com.around_advice.service;

import com.around_advice.model.Student;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    public Student addStudent(String firstName, String secondName) {

        Student student = new Student();
        student.setFirstName(firstName);
        student.setSecondName(secondName);

        return student;
    }
}
```

#### Bước 6: Tạo lớp controller

*(Bài gốc nhảy từ Bước 3 sang Bước 6; người dịch giữ nguyên số bước.)*

Tạo package `com.around_advice.controller` và thêm `StudentController.java`. Controller này xử lý request GET `/add` và gọi phương thức của `StudentService`.

Lớp `StudentController`:

```java
package com.around_advice.controller;

import com.around_advice.model.Student;
import com.around_advice.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/add")
    public Student addStudent(
            @RequestParam("firstName") String firstName,
            @RequestParam("secondName") String secondName) {

        return studentService.addStudent(firstName, secondName);
    }
}
```

#### Bước 7: Tạo lớp aspect

Tạo package `com.around_advice.aspect` và thêm `StudentServiceAspect.java`.

- Định nghĩa một pointcut nhắm tới các phương thức service.
- Thêm advice `@Around` để chạy trước và sau khi phương thức thực thi, dùng `ProceedingJoinPoint`.

Lớp `StudentServiceAspect`:

```java
package com.around_advice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentServiceAspect {

    @Pointcut("execution(* com.around_advice.service.StudentService.*(..))")
    private void anyStudentService() {}

    @Around("anyStudentService() && args(fname, sname)")
    public Object aroundAdvice(
            ProceedingJoinPoint joinPoint,
            String fname,
            String sname) throws Throwable {

        System.out.println("Around Method: " + joinPoint.getSignature());
        System.out.println("Before calling service method");

        Object result = joinPoint.proceed();

        System.out.println("After calling service method");

        return result;
    }
}
```

#### Bước 8: Chạy ứng dụng

Chạy project như một ứng dụng Spring Boot và mở trình duyệt.

URL ví dụ:

```
http://localhost:8080/add?firstName=Harry&secondName=Potter
```

Để demo, ta gọi URL với `fname` là `Harry` và `sname` là `Potter`. Trường hợp này phương thức sẽ thực thi bình thường.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220135356/url-300x57.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220225221247/ar1-300x121.JPG)

Khi ta gọi URL với `fname` là `Tom`, phương thức service sẽ ném exception. Around advice sẽ không được thực thi.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220145935/output22-300x114.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220225221621/ar2-300x74.JPG)

*Ghi chú của người dịch: hai điểm không khớp với code ở trên:*

- *`StudentService` của bài này **không** có đoạn kiểm tra `if (fname.length() <= 3) throw …` như các bài After Advice, nên gọi với `Tom` vẫn chạy bình thường. Ảnh chụp lỗi là từ phiên bản service có đoạn kiểm tra đó.*
- *Ngay cả khi service ném exception, around advice **vẫn** chạy: các dòng "Around Method…" và "Before calling service method" vẫn được in ra trước `proceed()`. Chỉ dòng "After calling service method" bị bỏ qua, vì exception từ `proceed()` thoát ra khỏi advice. Muốn phần "sau" luôn chạy thì đặt nó trong khối `finally`.*

#### Giải thích kết quả

**Trường hợp 1: thực thi bình thường**

- Advice `@Around` chạy trước phương thức service.
- Phương thức `StudentService.addStudent()` thực thi và tạo đối tượng sinh viên.
- Advice `@Around` chạy tiếp sau khi phương thức kết thúc.
- Controller trả về thông tin sinh viên trong response.

**Trường hợp 2: có exception xảy ra**

Nếu phương thức service ném exception (ví dụ khi `firstName = Tom`):

- Việc thực thi phương thức service thất bại.
- Around advice có thể không chạy hết phần logic "sau" của nó.
- Exception được truyền ngược lên controller.
