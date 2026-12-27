# Spring Boot – AOP After Returning Advice

> Nguồn: https://www.geeksforgeeks.org/java/spring-boot-aop-after-returning-advice/

After Returning Advice chỉ chạy sau khi một phương thức thực thi thành công. Nó được cài đặt bằng annotation `@AfterReturning`. Nếu phương thức ném exception, advice này sẽ không chạy.

- Dùng để thực thi logic sau khi phương thức hoàn thành thành công.
- Được định nghĩa bằng annotation `@AfterReturning` trong một lớp aspect.
- Thường dùng để ghi log kết quả, kiểm toán (audit) hoặc giám sát.

### Các bước cài đặt After Returning Advice

#### Bước 1: Tạo project Spring Boot

Mở [Spring Initializr](https://www.geeksforgeeks.org/springboot/spring-initializr/) và điền các thông tin sau:

- Group: `com.after_returning_advice`
- Artifact: `aop-after-returning-advice-example`
- Thêm dependency: Spring Web

Tải project về, giải nén file ZIP và import project vào IDE.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220224946/sireturn.JPG)

#### Bước 2: Thêm dependency AOP

Thêm dependency Spring AOP vào `pom.xml`.

`pom.xml`:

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

*Ghi chú của người dịch: file này được chép nguyên từ project Before Advice (`com.before_advice`, `aop-before-advice-example`); nên đổi `groupId`/`artifactId`/`name` cho khớp Bước 1. Không ảnh hưởng tới việc chạy.*

#### Bước 3: Tạo lớp model

Tạo package `com.after_returning_advice.model` và thêm lớp `Student` để biểu diễn dữ liệu sinh viên.

Lớp `Student`:

```java
package com.after_returning_advice.model;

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

Tạo package `com.after_returning_advice.service` và thêm lớp `StudentService` với một phương thức thêm sinh viên dựa trên các tham số tên.

Lớp `StudentService`:

```java
package com.after_returning_advice.service;

import org.springframework.stereotype.Service;
import com.after_returning_advice.model.Student;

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

Tạo package `com.after_returning_advice.controller` và thêm `StudentController` để xử lý các request GET và gọi phương thức service.

Lớp `StudentController`:

```java
package com.after_returning_advice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.after_returning_advice.model.Student;
import com.after_returning_advice.service.StudentService;

@RestController
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping(value = "/add")
    public Student addStudent(@RequestParam("firstName") String firstName, @RequestParam("secondName") String secondName) {
        return studentService.addStudent(firstName, secondName);
    }
}
```

#### Bước 6: Tạo lớp aspect

Tạo package `com.after_returning_advice.aspect` và thêm lớp `StudentServiceAspect`. Định nghĩa:

- Biểu thức pointcut
- Phương thức advice dùng `@AfterReturning`

Advice này chỉ chạy sau khi phương thức service thực thi thành công.

Lớp `StudentServiceAspect`:

```java
package com.after_returning_advice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentServiceAspect {
    // the pointcut expression specifying execution of any
    // method in com.after_returning_advice.service.StudentService
    // class of any return type with 0 or more number of arguments
    @Pointcut("execution(* com.after_returning_advice.service.StudentService.*(..)) ")
  
      // the pointcut signature
      private void anyStudentService() {}
    
    @AfterReturning("anyStudentService() && args(fname, sname)")
    public void afterReturningAdvice(JoinPoint joinPoint, String fname, String sname) 
    {
        System.out.println("After Returning method:" + joinPoint.getSignature()+"\n "
                + "Added Student with first name - " + fname + ", second name - " + sname );    
    }
}
```

*Ghi chú của người dịch: nếu muốn đọc giá trị trả về (đối tượng `Student` vừa tạo), dùng dạng `@AfterReturning(pointcut = "anyStudentService()", returning = "result")` và thêm tham số `Object result` (hoặc `Student result`) vào phương thức advice.*

#### Bước 7: Chạy ứng dụng

Chạy project như một ứng dụng Spring Boot.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220135356/url.PNG)

Để demo, ta gọi URL với `fname` là `Harry` và `sname` là `Potter`. Trường hợp này phương thức sẽ thực thi bình thường.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220223739/return1.JPG)

Khi ta gọi URL với `fname` là `Tom`, phương thức service sẽ ném exception. After Returning advice sẽ không được thực thi.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220145935/output22.PNG)

![](https://media.geeksforgeeks.org/wp-content/uploads/20220220223815/return2.jpg)

Như thấy trong kết quả, after returning advice được gọi sau khi phương thức service thực thi thành công.
