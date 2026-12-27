# Spring Boot – AOP After Advice

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-aop-after-advice/

Trong [Spring AOP](12-01-introduction-to-spring-aop.md), After Advice được dùng để thực thi code sau khi phương thức đích chạy xong. Nó được định nghĩa bằng annotation `@After`. Phương thức advice chạy bất kể phương thức đích thực thi thành công hay ném exception. Điều này khiến nó hữu ích cho các việc như ghi log, dọn dẹp tài nguyên hoặc kiểm toán (audit) sau khi phương thức thực thi.

- Chạy sau khi phương thức đích kết thúc, bất kể kết quả.
- Có thể áp dụng bằng annotation `@After` trên một join point đã định nghĩa.
- Hữu ích cho các việc hậu xử lý như ghi log hoặc dọn dẹp tài nguyên.

#### Cú pháp

```java
@After("execution(* package_name.class_name.method_name(..))")
public void afterAdviceMethod(JoinPoint joinPoint) {
    // code to run after method execution
}
```

### Các bước cài đặt After Advice trong Spring Boot

Làm theo các bước sau để cấu hình và áp dụng After Advice trong một ứng dụng Spring Boot dùng AOP.

#### Bước 1: Tạo project Spring Boot

Mở [Spring Initializr](https://www.geeksforgeeks.org/java/how-to-create-a-spring-boot-project-in-spring-initializr-and-run-it-in-intellij-idea/) và điền các thông tin sau:

- Group: `com.after_advice`
- Artifact: `aop-after-advice-example`
- Dependencies: Spring Web

Tải project về và giải nén file ZIP.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220151132/o.JPG)

#### Bước 2: Import project vào IDE

Import project bằng: **File -> Import -> Existing Maven Project -> chọn thư mục project -> Finish**.

File `pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
 <modelVersion>4.0.0</modelVersion>
 <groupId>com.before_advice</groupId>
 <artifactId>aop-before-advice-example</artifactId>
 <version>0.0.1-SNAPSHOT</version>
 
 <packaging>jar</packaging>  

 <name>aop-before-advice-example</name>
 <description>Demo project for Spring Boot</description>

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

*Ghi chú của người dịch: `groupId`, `artifactId` và `name` trong file này bị chép từ project Before Advice (`com.before_advice`, `aop-before-advice-example`); nên đổi thành `com.after_advice` / `aop-after-advice-example` cho khớp Bước 1. Điều này không ảnh hưởng tới việc chạy.*

**Lưu ý:** nếu các file jar không được thêm đúng, bạn có thể gặp một số lỗi.

#### Bước 3: Tạo lớp model

Tạo package `com.after_advice.model` và thêm lớp `Student.java` để lưu thông tin sinh viên như `firstName` và `secondName`.

Lớp `Student`:

```java
package com.after_advice.model;

public class Student {
    private String firstName;
    private String secondName;

    public Student() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }
}
```

#### Bước 4: Tạo lớp service

Tạo package `com.after_advice.service` và thêm `StudentService.java`. Lớp này chứa phương thức `addStudent()`, tạo và trả về một đối tượng sinh viên.

Lớp `StudentService`:

```java
package com.after_advice.service;

import org.springframework.stereotype.Service;

import com.after_advice.model.Student;

@Service
public class StudentService {

    public Student addStudent(String fname, String sname) {
        System.out.println("Add student service method called");
        Student stud = new Student();
        stud.setFirstName(fname);
        stud.setSecondName(sname);
        if(fname.length()<=3)
            throw new RuntimeException("Length of firstname must be 4 or more" );
        return stud;
    }

}
```

#### Bước 5: Tạo lớp controller

Tạo package `com.after_advice.controller` và thêm `StudentController.java`. Controller này xử lý request GET `/add` và gọi phương thức của `StudentService`.

Lớp `StudentController`:

```java
package com.after_advice.controller;

import com.after_advice.model.Student;
import com.after_advice.service.StudentService;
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

#### Bước 7: Tạo lớp aspect

*(Bài gốc nhảy từ Bước 5 sang Bước 7; người dịch giữ nguyên số bước.)*

Tạo package `com.after_advice.aspect` và thêm `StudentServiceAspect.java`.

- Định nghĩa một pointcut nhắm tới các phương thức service.
- Thêm advice `@After` để advice chạy sau khi phương thức service thực thi.

Lớp `StudentServiceAspect`:

```java
package com.after_advice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentServiceAspect {
  
    // the pointcut expression specifying execution of any
    // method in com.after_advice.service.StudentService
    // class of any return type with 0 or more number of
    // arguments
    @Pointcut("execution(* com.after_advice.service.StudentService.*(..)) ")
      // the pointcut signature
    private void anyStudentService()  { } 

    @After("anyStudentService() && args(fname, sname)")
    public void afterAdvice(JoinPoint joinPoint,
                             String fname, String sname)
    {
        System.out.println(
            "After method:" + joinPoint.getSignature()
            + "\n "
            + "Added Student with first name - " + fname
            + ", second name - " + sname);
    }
}
```

*Ghi chú của người dịch: vì `@After` chạy cả khi phương thức ném exception, thông báo "Added Student …" vẫn được in ra khi việc thêm thất bại (trường hợp 2 bên dưới), dễ gây hiểu nhầm. Nếu chỉ muốn ghi log khi thành công thì dùng `@AfterReturning` (bài [After Returning Advice](12-07-after-returning-advice.md)).*

#### Bước 8: Chạy ứng dụng

Chạy project như một ứng dụng Spring Boot và mở trình duyệt.

URL ví dụ:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220135356/url.PNG)

Để demo, ta gọi URL với `fname` là `Harry` và `sname` là `Potter`. Trường hợp này phương thức sẽ thực thi bình thường.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220145906/after1.PNG)

#### Giải thích kết quả

**Trường hợp 1: thực thi bình thường**

1. Phương thức `StudentService.addStudent()` thực thi và tạo đối tượng sinh viên.
2. Advice `@After` chạy sau khi phương thức thực thi.
3. Controller trả về thông tin sinh viên trong response.

**Trường hợp 2: có exception xảy ra**

1. Phương thức service ném exception (ví dụ khi `firstName = Tom`).
2. Dù có exception, advice `@After` vẫn được thực thi.
3. Advice ghi log việc thực thi phương thức hoặc thực hiện các thao tác dọn dẹp.

Khi ta gọi URL với `fname` là `Tom`, phương thức service sẽ ném exception. After advice vẫn được thực thi.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220145935/output22.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220150513/after22.jpg)

Như thấy trong kết quả, phương thức advice được gọi sau khi phương thức service thực thi thành công hoặc khi có exception xảy ra.
