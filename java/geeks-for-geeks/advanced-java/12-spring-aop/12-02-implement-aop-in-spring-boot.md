# Cách cài đặt AOP trong ứng dụng Spring Boot

> Nguồn: https://www.geeksforgeeks.org/java/how-to-implement-aop-in-spring-boot-application/

Lập trình hướng khía cạnh (AOP) trong Spring Boot được dùng để tách các mối quan tâm cắt ngang như ghi log, bảo mật và quản lý transaction ra khỏi logic nghiệp vụ. Nó cải thiện tính module của code bằng cách áp dụng các mối quan tâm này cho nhiều tầng mà không phải sửa chức năng cốt lõi. Spring Boot đơn giản hóa việc tích hợp AOP bằng annotation và auto-configuration.

- Cho phép tách các mối quan tâm cắt ngang như ghi log, bảo mật và transaction.
- Dùng các annotation như `@Aspect`, `@Before`, `@After`, `@Around` và `@Pointcut`.
- Được cài đặt bằng cơ chế dựa trên proxy (JDK dynamic proxy hoặc CGLIB).
- Dễ dàng bật trong Spring Boot bằng `@EnableAspectJAutoProxy` hoặc auto-configuration.

### Các loại advice AOP trong Spring

![Advice-in-AOP](https://media.geeksforgeeks.org/wp-content/uploads/20260504153930182615/Advice-in-AOP.png)

#### 1. `@Around`

Chạy cả trước và sau phương thức đích. Tham số đầu tiên phải có kiểu `ProceedingJoinPoint`, và advice phải gọi phương thức `proceed()` để phương thức đích tiếp tục được thực thi.

```java
@Pointcut("execution(* com.gfg.examples.service.ServiceExample.*(..))")
private void printLogs() {}

@Around("printLogs()")
public void logsAroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
    System.out.println("Before invoking method: " + joinPoint.getSignature().getName());
    try {
        joinPoint.proceed();
    } finally {
        System.out.println("After invoking method: " + joinPoint.getSignature().getName());
    }
}
```

*Ghi chú của người dịch: around advice nên khai báo kiểu trả về `Object` và `return joinPoint.proceed();`. Với kiểu trả về `void` như trên, mọi phương thức đích có giá trị trả về (ví dụ `employeeStatus()` trả về `String`) sẽ trả về `null` cho bên gọi, còn phương thức trả về kiểu nguyên thủy (`int`, `boolean`…) sẽ ném exception "Null return value from advice does not match primitive return type". Ghi chú này cũng áp dụng cho `logAround` ở Bước 4.*

**Trường hợp sử dụng:**

- Đo thời gian thực thi của phương thức
- Ghi log tập trung trước và sau các lời gọi service
- Profiling hoặc giám sát hiệu năng

#### 2. `@Before`

Chạy trước khi phương thức đích được gọi. Nếu có `@Around` advice, phần "trước" của nó chạy trước, rồi đến `@Before`.

```java
@Before("execution(* com.gfg.examples.service.ServiceExample.*(..))")
public void logBeforeMethod() {
    System.out.println("Executing @Before advice before the target method.");
}
```

**Trường hợp sử dụng:** kiểm tra dữ liệu đầu vào hoặc các điều kiện tiên quyết trước khi phương thức chạy.

#### 3. `@After`

Chạy sau khi phương thức thực thi xong, bất kể kết quả (thành công hay có exception). Nếu có `@Around` advice, phần "sau" của nó chạy trước.

*Ghi chú của người dịch: câu cuối bị ngược. Trong cùng một aspect, `@Around` bao bên ngoài các advice khác, nên thứ tự là: phần trước của `@Around` → `@Before` → phương thức → `@AfterReturning`/`@AfterThrowing` → `@After` → phần sau của `@Around`. Tức phần "sau" của `@Around` chạy **cuối cùng**, sau `@After` (xem kết quả chạy thực tế ở bài [Giới thiệu AOP](12-01-introduction-to-spring-aop.md)).*

Đoạn code mẫu:

```java
@After("execution(* com.gfg.examples.service.ServiceExample.*(..))")
public void logAfterMethod() {
    System.out.println("Executing @After advice after the target method.");
}
```

**Trường hợp sử dụng:** dọn dẹp tài nguyên, gửi thông báo hoặc đóng kết nối cơ sở dữ liệu.

#### 4. `@AfterReturning`

Chỉ chạy khi phương thức trả về kết quả thành công. Nó có thể lấy được giá trị trả về của phương thức.

```java
@AfterReturning(
    value = "execution(* com.gfg.examples.service.ServiceExample.*(..))",
    returning = "result")
public void logAfterReturning(JoinPoint joinPoint, Object result) {
    System.out.println("Method " + joinPoint.getSignature().getName() + " returned: " + result);
}
```

**Trường hợp sử dụng:** ghi log các thao tác thành công hoặc kích hoạt các hành động phụ thuộc sau một lời gọi thành công.

#### 5. `@AfterThrowing`

Chỉ chạy khi phương thức ném exception. Nó giúp ghi log hoặc xử lý exception một cách tập trung.

```java
@AfterThrowing(
    value = "execution(* com.gfg.examples.service.ServiceExample.*(..))",
    throwing = "ex")
public void logAfterThrowing(JoinPoint joinPoint, Exception ex) {
    System.out.println("Exception in method: " + joinPoint.getSignature().getName());
    System.out.println("Exception Message: " + ex.getMessage());
}
```

**Trường hợp sử dụng:** ghi log lỗi, gửi cảnh báo hoặc rollback khi có lỗi.

*Ghi chú của người dịch: `@AfterThrowing` chỉ quan sát exception, không "nuốt" nó; exception vẫn tiếp tục được ném ra cho bên gọi. Vì tham số khai báo là `Exception ex`, advice chỉ chạy với exception thuộc kiểu `Exception` (không chạy với `Error`).*

### Các bước cài đặt AOP trong ứng dụng Spring Boot

#### Bước 1: Tạo project Spring Boot

- Tạo một project Spring Boot bằng Spring Initializr hoặc IDE.
- Thêm các dependency: Spring Web và Spring AOP.

**Cấu trúc project:**

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20220613142246/projectstructure.gif)

#### Bước 2: Cấu hình `pom.xml`

- Thêm `spring-boot-starter-aop` để có hỗ trợ AOP.
- Đảm bảo Spring Boot parent và các plugin được cấu hình đúng.

`pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.2.2.RELEASE</version>
    </parent>
    <groupId>com.gfg.examples</groupId>
    <artifactId>aop-example</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <description>Demo project for Spring Boot AOP</description>

    <properties>
        <java.version>1.8</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-aop</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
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

*Ghi chú của người dịch: Spring Boot 2.2.2 đã hết hỗ trợ từ lâu. Với Spring Boot 3.x, `spring-boot-starter-aop` vẫn dùng được nhưng cần Java 17 trở lên.*

#### Bước 3: Tạo lớp service

- Tạo một lớp service (`ServiceExample`) chứa các phương thức nghiệp vụ.
- Các phương thức này đóng vai trò phương thức đích, nơi advice AOP sẽ được áp dụng.

`ServiceExample.java`:

```java
package com.gfg.examples.service;

import org.springframework.stereotype.Service;

@Service
public class ServiceExample {

    public void getAccountBalance(String employeeAccountNumber) {
        System.out.println("Inside getAccountBalance() method");
        if ("Emp1212".equals(employeeAccountNumber)) {
            System.out.println("Total balance: 50,000");
        } else {
            System.out.println("Invalid account number.");
        }
    }

    public String employeeStatus(String employeeNumber) {
        System.out.println("Inside employeeStatus() method");
        if ("emp12345".equals(employeeNumber)) {
            System.out.println(employeeNumber + " is active");
            return "active";
        } else {
            System.out.println(employeeNumber + " is inactive");
            return "inactive";
        }
    }

    public String eligibilityForPromotion(int promotionExamMarks) {
        System.out.println("Inside eligibilityForPromotion() method");
        if (promotionExamMarks >= 650) {
            System.out.println("Eligible for promotion");
            return "eligible";
        } else {
            System.out.println("Not eligible for promotion");
            return "not eligible";
        }
    }
}
```

#### Bước 4: Tạo lớp aspect

- Tạo một lớp có annotation `@Aspect` và `@Component`.
- Định nghĩa một pointcut nhắm tới các phương thức service. Thêm các loại advice khác nhau:
- `@Before`: chạy trước khi phương thức thực thi
- `@After`: chạy sau khi thực thi
- `@AfterReturning`: chạy sau khi thực thi thành công
- `@AfterThrowing`: chạy khi có exception
- `@Around`: chạy trước và sau (kiểm soát hoàn toàn)

`ImplementationOfDifferentAspect.java`:

```java
package com.gfg.examples.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ImplementationOfDifferentAspect {

    @Pointcut("execution(* com.gfg.examples.service.ServiceExample.*(..))")
    private void serviceMethods() {}

    @Before("serviceMethods()")
    public void logBefore() {
        System.out.println("Executing @Before advice before service method.");
    }

    @After("serviceMethods()")
    public void logAfter() {
        System.out.println("Executing @After advice after service method.");
    }

    @AfterReturning(value = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("Method returned successfully: " + joinPoint.getSignature().getName());
    }

    @AfterThrowing(value = "serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Exception ex) {
        System.out.println("Exception in method: " + joinPoint.getSignature().getName());
        System.out.println("Error: " + ex.getMessage());
    }

    @Around("serviceMethods()")
    public void logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Before executing method: " + joinPoint.getSignature().getName());
        joinPoint.proceed();
        System.out.println("After executing method: " + joinPoint.getSignature().getName());
    }
}
```

#### Bước 5: Bật AOP

- Thêm `@EnableAspectJAutoProxy` vào lớp main.
- Annotation này bật cơ chế proxy của Spring AOP.

`ImplementationOfDifferentAdvice.java`:

```java
package com.gfg.examples;

import com.gfg.examples.service.ServiceExample;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class ImplementationOfDifferentAdvice {

    public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(ImplementationOfDifferentAdvice.class, args);

        ServiceExample service = context.getBean(ServiceExample.class);

        service.employeeStatus("emp12345");
        service.getAccountBalance("Emp1212");
        service.eligibilityForPromotion(650);

        context.close();
    }
}
```

*Ghi chú của người dịch: với Spring Boot, khi đã có `spring-boot-starter-aop` trên classpath thì AOP được auto-configuration bật sẵn, nên `@EnableAspectJAutoProxy` là không bắt buộc.*

#### Bước 6: Chạy ứng dụng

- Khởi động ứng dụng Spring Boot.
- Lấy bean service từ context và gọi các phương thức.

**Kết quả:**

![Output](https://media.geeksforgeeks.org/wp-content/uploads/20220613150304/output.gif)

#### Bước 7: Quan sát kết quả

Các advice AOP tự động được thực thi:

- Ghi log trước khi phương thức thực thi.
- Ghi log sau khi thực thi.
- Ghi log khi thành công hoặc khi có exception.
