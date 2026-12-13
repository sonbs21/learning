# Lập trình hướng khía cạnh (AOP) trong Spring Framework

> Nguồn: https://www.geeksforgeeks.org/advance-java/aspect-oriented-programming-aop-in-spring-framework/

Lập trình hướng khía cạnh (Aspect-Oriented Programming – AOP) trong Spring là một mô hình lập trình tách các mối quan tâm cắt ngang (cross-cutting concern) – như ghi log, bảo mật và quản lý transaction – ra khỏi logic nghiệp vụ. Nó cải thiện tính module và giảm code lặp lại giữa các thành phần của ứng dụng.

- Dùng JDK dynamic proxy hoặc CGLIB proxy để chặn (intercept) việc thực thi phương thức.
- Tích hợp với [Spring IoC Container](../06-spring-core/06-03-spring-ioc-container.md) để áp dụng các aspect lên những bean do Spring quản lý.

*Ghi chú của người dịch: "cross-cutting concern" là những việc cần làm ở rất nhiều nơi trong ứng dụng (log, kiểm tra quyền, mở/đóng transaction, đo thời gian…), "cắt ngang" qua nhiều lớp nghiệp vụ. Nếu viết thẳng vào từng phương thức, cùng một đoạn code sẽ bị lặp ở khắp nơi; AOP gom nó vào một chỗ (aspect) và tự động "chèn" vào những phương thức cần.*

**Ví dụ:** trong một ứng dụng ngân hàng, AOP có thể tự động ghi log các thao tác gửi tiền, rút tiền và chuyển khoản mà không phải sửa logic nghiệp vụ của chúng.

#### Các khái niệm cốt lõi của Spring AOP

Spring AOP dùng các khái niệm sau để định nghĩa và áp dụng chức năng cắt ngang.

##### 1. Aspect

Aspect là một module đóng gói một mối quan tâm cắt ngang. Ví dụ, một logging aspect chứa logic ghi log có thể áp dụng cho nhiều lớp service.

- `@Aspect` đánh dấu một lớp là aspect.
- `@Component` hoặc cấu hình bean tường minh đăng ký aspect với Spring container.

**Cú pháp:**

```java
@Aspect
@Component
public class LoggingAspect {
    // Pointcuts and advice
}
```

##### 2. Advice

Advice là hành động mà aspect thực hiện tại một join point khớp với điều kiện. Spring AOP hỗ trợ năm loại advice.

- `@Before`: chạy trước phương thức đích.
- `@After`: chạy sau khi phương thức đích kết thúc, bất kể kết quả thế nào.
- `@AfterReturning`: chạy khi phương thức đích kết thúc bình thường.
- `@AfterThrowing`: chạy khi phương thức đích ném ra exception khớp với điều kiện.
- `@Around`: bao quanh việc thực thi phương thức và có thể kiểm soát việc thực thi, tham số và giá trị trả về của nó.

![Advice-in-AOP](https://media.geeksforgeeks.org/wp-content/uploads/20250320160109547911/Advice-in-AOP.png)

*Advice trong AOP*

##### 3. Join Point

Join point là một điểm trong quá trình chạy chương trình nơi advice có thể được áp dụng. Khác với AspectJ, Spring AOP chỉ hỗ trợ join point là việc thực thi phương thức.

Ví dụ, việc thực thi phương thức `deposit()` của một service ngân hàng là một join point nơi advice ghi log có thể được áp dụng.

##### 4. Pointcut

Pointcut là một biểu thức xác định những join point nào sẽ được áp dụng advice.

- Nhắm tới các phương thức, lớp, package hoặc annotation cụ thể.
- Cho phép nhiều phương thức advice dùng lại cùng một biểu thức.

**Cú pháp:**

```java
@Pointcut("execution(* com.example.service.*.*(..))")
public void serviceMethods() {
}
```

Trong đó:

- `execution`: khớp với join point là việc thực thi phương thức.
- `*` (đầu tiên): khớp mọi kiểu trả về.
- `com.example.service`: chỉ định package đích.
- `*` (sau tên package): khớp mọi kiểu (lớp/interface) nằm trực tiếp trong package.
- `*` (trước dấu ngoặc): khớp mọi tên phương thức.
- `(..)`: khớp mọi số lượng và kiểu tham số.

Biểu thức này khớp với việc thực thi phương thức trong các kiểu nằm trực tiếp trong package `com.example.service`, bất kể kiểu trả về hay tham số.

*Ghi chú của người dịch: "trực tiếp" nghĩa là không gồm package con. Muốn gồm cả package con thì viết `com.example.service..*.*(..)` (hai dấu chấm).*

##### 5. Target Object

Target object (đối tượng đích) là đối tượng có các phương thức được một hoặc nhiều aspect áp dụng advice. Trong Spring AOP, nó thường là một bean do Spring quản lý, chứa logic nghiệp vụ.

Ví dụ, một bean `BankService` chứa các phương thức gửi và rút tiền có thể là target object cho một logging aspect.

##### 6. AOP Proxy

AOP proxy là một đối tượng do Spring tạo ra để chặn các lời gọi phương thức và áp dụng advice đã cấu hình trước, sau hoặc bao quanh việc thực thi phương thức đích.

Spring AOP hỗ trợ hai cơ chế proxy:

- **JDK Dynamic Proxy:** tạo proxy dựa trên interface, dùng các interface mà target object cài đặt.
- **CGLIB Proxy:** tạo proxy dựa trên lớp con (subclass) của lớp đích.

##### 7. Weaving

Weaving ("dệt") là quá trình gắn aspect với target object để tạo ra hành vi đã được áp dụng advice.

- Spring AOP áp dụng aspect lúc chạy (runtime) thông qua proxy.
- Khác với bytecode weaving của AspectJ, nó không sửa bytecode của lớp đích gốc.

#### Cách Spring AOP hoạt động

Khi một aspect áp dụng cho một bean do Spring quản lý, Spring có thể tạo một proxy để chặn các lời gọi phương thức và thực thi advice tương ứng.

![aop](https://media.geeksforgeeks.org/wp-content/uploads/20261205175339230375/aop.webp)

- Client gọi một phương thức thông qua Spring AOP proxy.
- Proxy xác định các advice áp dụng được dựa trên các pointcut đã cấu hình.
- Advice before hoặc around chạy, nếu có cấu hình.
- Phương thức đích thực thi logic nghiệp vụ nếu lời gọi được cho đi tiếp.
- Các advice chạy-sau tương ứng được thực thi dựa trên kết quả của phương thức.
- Giá trị trả về hoặc exception được chuyển lại cho bên gọi.

*Ghi chú của người dịch: vì advice nằm ở proxy, lời gọi **từ bên trong** chính đối tượng (một phương thức gọi `this.otherMethod()`) không đi qua proxy nên không kích hoạt advice. Đây là nguyên nhân phổ biến khiến `@Transactional` hay một aspect "không chạy".*

#### Các framework AOP

Java có nhiều framework để cài đặt lập trình hướng khía cạnh:

- **Spring AOP:** dùng proxy lúc chạy (JDK dynamic proxy hoặc CGLIB) để áp dụng advice lên việc thực thi phương thức của các bean do Spring quản lý.
- **AspectJ:** dùng bytecode weaving, hỗ trợ weaving lúc biên dịch, sau biên dịch và lúc nạp lớp (load-time). Nó hỗ trợ thêm các loại join point khác, như thực thi constructor và truy cập field.

![aop2](https://media.geeksforgeeks.org/wp-content/uploads/20261205175508215189/aop2.webp)

#### Bật AOP trong Spring

Spring hỗ trợ cấu hình bằng Java và bằng XML để bật cơ chế tự động tạo proxy cho các bean phù hợp.

##### 1. Cấu hình bằng Java

Annotation `@EnableAspectJAutoProxy` bật hỗ trợ cho các aspect được khai báo bằng annotation `@Aspect`.

`AopConfig.java`:

```java
package com.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@EnableAspectJAutoProxy
@ComponentScan("com.example")
public class AopConfig{
}
```

**Giải thích:**

- `@Configuration` đánh dấu lớp là lớp cấu hình Spring.
- `@EnableAspectJAutoProxy` bật cơ chế tự động tạo proxy cho các bean phù hợp.
- `@ComponentScan` tìm các service và aspect trong package chỉ định và các package con của nó.

##### 2. Cấu hình bằng XML

Phần tử `<aop:aspectj-autoproxy/>` bật hỗ trợ cho các aspect dựa trên annotation thông qua cấu hình XML.

`beans.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:aop="http://www.springframework.org/schema/aop"
       xsi:schemaLocation="
       http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd
       http://www.springframework.org/schema/aop
       https://www.springframework.org/schema/aop/spring-aop.xsd">

    <aop:aspectj-autoproxy/>

    <bean id="loggingAspect"
          class="com.example.aspect.LoggingAspect"/>

    <bean id="bankService"
          class="com.example.service.BankService"/>

</beans>
```

**Giải thích:**

- `<aop:aspectj-autoproxy/>` bật hỗ trợ AOP dựa trên proxy.
- `loggingAspect` đăng ký aspect chứa các pointcut và advice.
- `bankService` đăng ký target object chứa logic nghiệp vụ.

**Lưu ý:** có thể dùng một trong hai cách cấu hình để bật AOP. Phần cài đặt dưới đây dùng cấu hình bằng Java.

#### Cài đặt Spring AOP

Ví dụ sau minh họa cách Spring AOP tách việc ghi log khỏi logic nghiệp vụ của một ứng dụng ngân hàng, dùng cả năm loại advice.

##### Bước 1: Tạo project Maven

Tạo một project Java dựa trên Maven với các điều kiện sau:

- Java JDK 17 trở lên
- Apache Maven
- Spring Framework 6.2.19
- IntelliJ IDEA, VS Code hoặc Eclipse

**Cấu trúc project:**

```
spring-aop-demo/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── example/
                    ├── aspect/
                    │   └── LoggingAspect.java
                    ├── config/
                    │   └── AopConfig.java
                    ├── service/
                    │   └── BankService.java
                    └── Main.java
```

##### Bước 2: Thêm dependency Maven

Thêm các dependency cần thiết của Spring và AspectJ vào file `pom.xml`.

`pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
         http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>spring-aop-demo</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <spring.version>6.2.19</spring.version>
    </properties>

    <dependencies>

        <!-- Spring Context -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>${spring.version}</version>
        </dependency>

        <!-- Spring AOP -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-aop</artifactId>
            <version>${spring.version}</version>
        </dependency>

        <!-- AspectJ Weaver -->
        <dependency>
            <groupId>org.aspectj</groupId>
            <artifactId>aspectjweaver</artifactId>
            <version>1.9.24</version>
        </dependency>

    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
        </plugins>
    </build>

</project>
```

**Giải thích:**

- `spring-context`: cung cấp Spring IoC container và application context.
- `spring-aop`: cung cấp hỗ trợ AOP dựa trên proxy.
- `aspectjweaver`: cung cấp hỗ trợ annotation và biểu thức pointcut của AspectJ.

**Lưu ý:** việc thêm dependency `aspectjweaver` không tự động bật bytecode weaving của AspectJ. Ứng dụng này vẫn dùng proxy lúc chạy của Spring.

##### Bước 3: Tạo lớp service

Tạo một lớp service chứa logic nghiệp vụ cho thao tác gửi tiền.

`BankService.java`:

```java
package com.example.service;

import org.springframework.stereotype.Service;

@Service
public class BankService{

    public double deposit(double amount){

        if (amount <= 0){
            throw new IllegalArgumentException("Invalid amount");
        }

        System.out.println("Depositing: " + amount);

        return amount;
    }
}
```

**Giải thích:**

- `@Service` giúp Spring tìm thấy lớp thông qua component scanning.
- `deposit()` nhận và trả về số tiền gửi dương.
- `IllegalArgumentException` được ném ra khi số tiền bằng 0 hoặc âm.

Đây là một ví dụ ngân hàng được đơn giản hóa để minh họa việc chặn phương thức, không thực sự lưu số dư tài khoản.

##### Bước 4: Tạo lớp aspect

Tạo một logging aspect chứa một pointcut dùng lại được và cả năm loại advice.

`LoggingAspect.java`:

```java
package com.example.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect{

    // Match public methods in the service package
    @Pointcut("execution(public * com.example.service.*.*(..))")
    public void allServiceMethods(){
    }

    // Before advice
    @Before("allServiceMethods()")
    public void logBefore(JoinPoint joinPoint){

        System.out.println("Before method: "
                + joinPoint.getSignature().getName());
    }

    // After advice
    @After("allServiceMethods()")
    public void logAfter(JoinPoint joinPoint){

        System.out.println("After method: "
                + joinPoint.getSignature().getName());
    }

    // After returning advice
    @AfterReturning(
            pointcut = "allServiceMethods()",
            returning = "result",
            argNames = "result")
    public void logAfterReturning(Object result){

        System.out.println("Method returned: " + result);
    }

    // After throwing advice
    @AfterThrowing(
            pointcut = "allServiceMethods()",
            throwing = "error",
            argNames = "error")
    public void logAfterThrowing(Throwable error){

        System.out.println("Method threw exception: "
                + error.getMessage());
    }

    // Around advice
    @Around("allServiceMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint)
            throws Throwable{

        System.out.println("Around: Before execution");

        try{
            return joinPoint.proceed();
        } finally{
            System.out.println("Around: After execution");
        }
    }
}
```

**Giải thích:**

- `@Aspect` đánh dấu aspect, còn `@Component` giúp nó được tìm thấy qua component scanning.
- `@Pointcut` khớp với việc thực thi các phương thức `public` trong các kiểu nằm trực tiếp trong package `com.example.service`.
- `JoinPoint` cung cấp thông tin về phương thức được khớp.
- `ProceedingJoinPoint` cho phép around advice kiểm soát việc gọi phương thức.
- `proceed()` tiếp tục chuỗi interceptor, cho phép phương thức đích thực thi.
- Các thuộc tính `returning` và `throwing` gắn giá trị trả về và exception vào tham số tương ứng của advice.

##### Bước 5: Cấu hình Spring AOP

Dùng lớp `AopConfig.java` đã định nghĩa ở phần Cấu hình bằng Java. Đặt nó trong package `com.example.config`.

Cấu hình này bật component scanning và tự động tạo proxy cho các bean service phù hợp.

##### Bước 6: Tạo lớp main

Khởi tạo Spring application context và gọi phương thức service với số tiền hợp lệ và không hợp lệ để quan sát các loại advice khác nhau.

`Main.java`:

```java
package com.example;

import com.example.config.AopConfig;
import com.example.service.BankService;
import org.springframework.context.annotation
        .AnnotationConfigApplicationContext;

public class Main{

    public static void main(String[] args){

        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(
                        AopConfig.class)){

            BankService bankService =
                    context.getBean(BankService.class);

            // Successful method execution
            bankService.deposit(5000);

            System.out.println();

            // Method execution with an exception
            try{
                bankService.deposit(-100);
            } catch (IllegalArgumentException e){
                System.out.println("Exception handled in main");
            }
        }
    }
}
```

**Giải thích:**

- `AnnotationConfigApplicationContext` khởi tạo Spring IoC container bằng `AopConfig`.
- `getBean()` lấy bean `BankService` đã được bọc proxy.
- `deposit(5000)` dẫn tới một lần thực thi phương thức thành công.
- `deposit(-100)` ném exception và kích hoạt after-throwing advice.

##### Bước 7: Chạy ứng dụng

Mở project trong IDE, nạp các dependency Maven và chạy file `Main.java`.

**Kết quả:**

```
Around: Before execution
Before method: deposit
Depositing: 5000.0
Method returned: 5000.0
After method: deposit
Around: After execution
Around: Before execution
Before method: deposit
Method threw exception: Invalid amount
After method: deposit
Around: After execution
Exception handled in main
```

*Ghi chú của người dịch: do có lệnh `System.out.println()` giữa hai lần gọi, kết quả thực tế có thêm một dòng trống sau "Around: After execution" đầu tiên.*

**Giải thích:**

- `@Around` chạy câu lệnh log đầu tiên của nó trước khi cho lời gọi đi tiếp.
- `@Before` chạy trước phương thức `deposit()`.
- `@AfterReturning` ghi log số tiền trả về sau khi thực thi thành công.
- `@AfterThrowing` ghi log exception khi truyền vào số tiền không hợp lệ.
- `@After` chạy cho cả trường hợp phương thức kết thúc thành công lẫn có exception.
- Khối `finally` của `@Around` chạy bất kể kết quả của phương thức thế nào.
