# Spring AOP – AOP dựa trên annotation AspectJ

> Nguồn: https://www.geeksforgeeks.org/java/spring-aop-aspectj-annotation/

Spring AOP với annotation AspectJ cho phép lập trình viên định nghĩa aspect, pointcut và advice bằng annotation thay vì cấu hình XML. Nó đơn giản hóa việc cài đặt bằng cách dùng trực tiếp các annotation như `@Aspect`, `@Before` và `@Around` trong lớp Java. Cách tiếp cận này giúp code dễ đọc hơn, giảm độ phức tạp của cấu hình và tích hợp liền mạch với các ứng dụng Spring Boot.

- Dùng các annotation như `@Aspect`, `@Pointcut`, `@Before`, `@After`, …
- Cho phép tách bạch các mối quan tâm cắt ngang như ghi log và bảo mật.
- Không cần cấu hình AOP bằng XML.

*Ghi chú của người dịch: các đoạn code trong bài này chỉ là trích đoạn minh họa và có nhiều lỗi (ghi chú ngay dưới từng đoạn). Một ví dụ hoàn chỉnh, chạy được, có ở bài [Giới thiệu AOP](12-01-introduction-to-spring-aop.md).*

### Một số annotation AspectJ thường dùng

Các annotation AspectJ thường dùng để tạo advice như sau:

#### `@Pointcut`

`@Pointcut` định nghĩa một biểu thức dùng lại được, chọn ra các join point cụ thể nơi advice sẽ được áp dụng. Nó giúp tránh lặp lại biểu thức.

- Dùng lại được cho nhiều phương thức advice.
- Giúp code dễ đọc và dễ bảo trì hơn.

```java
// Annotation
@Before("execution(* abc.def.gettingstarted.dao.*.add(..))")
public void allMethods(Point Point)
{
  // Aspect body 
}
```

*Ghi chú của người dịch: đoạn code này không minh họa `@Pointcut` mà là một `@Before`. Tham số `Point Point` không được gắn với biểu thức (không có `args(...)`), nên Spring sẽ báo lỗi "formal unbound in pointcut" lúc khởi động. Một `@Pointcut` đúng nghĩa trông như sau:*

```java
@Pointcut("execution(* abc.def.gettingstarted.dao.*.add(..))")
public void allAddMethods() {}

@Before("allAddMethods()")
public void beforeAdd() {
    // Aspect body
}
```

#### `@Before` (Before Advice)

Advice `@Before` được thực thi trước khi phương thức đích được gọi. Nó thường được dùng cho các việc như ghi log, xác thực hoặc kiểm tra dữ liệu. Nó không kiểm soát luồng thực thi của phương thức đích.

- Chạy trước khi phương thức thực thi.
- Không thể sửa giá trị trả về của phương thức.

```java
@Aspect
public class Logging {

   @PointCut("execution(* com.gfg.Student.getName(..))")
   private void selectGetName(){}
  
   @Before("selectGetName()")
   public void beforeAdvice(){
      System.out.println("Going to setup student profile.");
   }  
  
}
```

*Ghi chú của người dịch: annotation đúng là `@Pointcut` (chữ `c` thường); `@PointCut` không tồn tại nên code không biên dịch được. Lớp `Logging` cũng thiếu `@Component` (hoặc khai báo bean), nên Spring sẽ không nhận ra aspect này.*

#### `@AfterReturning` (After Returning Advice)

Advice `@After` chạy sau khi phương thức đích kết thúc, bất kể nó hoàn thành thành công hay ném exception. Nó tương tự khối `finally` trong Java.

- Chạy sau khi phương thức hoàn thành.
- Chạy cho cả trường hợp thành công lẫn có exception.

```java
@Slf4j
@Aspect
@Component
public class LoggingAspect {
  
    @AfterReturning("execution(* com.gfg.spring.aop.service.FileSystemStorageService.readFile(..))")
    public void methodCall(JoinPoint jp, Exception ex) {
        log.error("Target method is successfully completed!!");
    }
  
}
```

*Ghi chú của người dịch: phần mô tả ở trên bị chép nhầm từ `@After`. `@AfterReturning` **chỉ** chạy khi phương thức kết thúc bình thường (không ném exception), và có thể lấy giá trị trả về qua thuộc tính `returning`. Trong code, tham số `Exception ex` không được gắn với gì nên Spring báo lỗi lúc khởi động; cần bỏ tham số đó (hoặc thay bằng `Object result` kèm `returning = "result"`). Dùng `log.error` để ghi một thông báo thành công cũng không hợp lý; nên dùng `log.info`.*

#### `@AfterThrowing` (After Throwing Advice)

Advice `@AfterThrowing` được kích hoạt khi phương thức đích ném exception. Nó chủ yếu được dùng để ghi log và xử lý exception.

- Chỉ chạy khi có exception xảy ra.
- Có thể truy cập thông tin chi tiết của exception.

```java
@AfterThrowing(PointCut = "execution(* com.gfg.Student.*(..))", throwing = "error")
public void throwingAdvice(JoinPoint jp, Throwable error){
   System.out.println("Method Signature: "  + jp.getSignature());  
   System.out.println("Exception: "+error);  
}
```

*Ghi chú của người dịch: thuộc tính đúng là `pointcut = "..."` (chữ thường); `PointCut = ...` không biên dịch được.*

#### `@After` (After/Finally Advice)

Advice `@After` chạy sau khi phương thức đích kết thúc, kể cả khi phương thức đích kết thúc bằng một exception.

- Advice này tương tự khối `finally` trong Java, luôn chạy bất kể kết quả.

```java
@After("execution(* com.gfg.saop.after.dao.*.*(..))")
public void logResult(JoinPoint joinPoint)
{
    System.out.println(
        "After advice executed: "
        + joinPoint.getSignature().toShortString());
}
```

#### `@Around` (Around Advice)

Advice `@Around` bao quanh việc thực thi phương thức đích, cho phép chạy code cả trước và sau lời gọi phương thức. Nó cho quyền kiểm soát hoàn toàn việc thực thi phương thức.

- Chạy trước và sau khi phương thức thực thi.
- Có thể quyết định phương thức có được thực thi hay không.

```java
@Around("execution(* com.example.service.*.*(..))")
public Object aroundAdvice(ProceedingJoinPoint pjp) throws Throwable {
    System.out.println("Before method");
    Object result = pjp.proceed();
    System.out.println("After method");
    return result;
}
```
