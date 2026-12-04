# Thao tác với Advised Object (Manipulating Advised Objects)

> Nguồn: [Manipulating Advised Objects](https://docs.spring.io/spring-framework/reference/core/aop-api/advised.html) (Spring Framework 7.1.0)

Dù bạn tạo AOP proxy bằng cách nào, bạn đều có thể thao tác với chúng bằng interface `org.springframework.aop.framework.Advised`. Bất kỳ AOP proxy nào cũng có thể ép kiểu (cast) sang interface này, bất kể nó implement những interface nào khác. Interface này bao gồm các method sau:

**Java**

```java
Advisor[] getAdvisors();

void addAdvice(Advice advice) throws AopConfigException;

void addAdvice(int pos, Advice advice) throws AopConfigException;

void addAdvisor(Advisor advisor) throws AopConfigException;

void addAdvisor(int pos, Advisor advisor) throws AopConfigException;

int indexOf(Advisor advisor);

boolean removeAdvisor(Advisor advisor) throws AopConfigException;

void removeAdvisor(int index) throws AopConfigException;

boolean replaceAdvisor(Advisor a, Advisor b) throws AopConfigException;

boolean isFrozen();
```

**Kotlin**

```kotlin
fun getAdvisors(): Array<Advisor>

@Throws(AopConfigException::class)
fun addAdvice(advice: Advice)

@Throws(AopConfigException::class)
fun addAdvice(pos: Int, advice: Advice)

@Throws(AopConfigException::class)
fun addAdvisor(advisor: Advisor)

@Throws(AopConfigException::class)
fun addAdvisor(pos: Int, advisor: Advisor)

fun indexOf(advisor: Advisor): Int

@Throws(AopConfigException::class)
fun removeAdvisor(advisor: Advisor): Boolean

@Throws(AopConfigException::class)
fun removeAdvisor(index: Int)

@Throws(AopConfigException::class)
fun replaceAdvisor(a: Advisor, b: Advisor): Boolean

fun isFrozen(): Boolean
```

Method `getAdvisors()` trả về một `Advisor` cho mỗi advisor, interceptor, hoặc loại advice khác đã được thêm vào factory. Nếu bạn đã thêm một `Advisor`, advisor được trả về tại chỉ số này chính là object bạn đã thêm. Nếu bạn đã thêm một interceptor hoặc loại advice khác, Spring đã bọc nó trong một advisor với pointcut luôn trả về `true`. Vì vậy, nếu bạn đã thêm một `MethodInterceptor`, advisor được trả về cho chỉ số này là một `DefaultPointcutAdvisor` trả về `MethodInterceptor` của bạn và một pointcut khớp với mọi class và method.

Các method `addAdvisor()` có thể dùng để thêm bất kỳ `Advisor` nào. Thông thường, advisor chứa pointcut và advice là `DefaultPointcutAdvisor` tổng quát, có thể dùng với bất kỳ advice hoặc pointcut nào (nhưng không dùng cho introduction).

Mặc định, có thể thêm hoặc xóa advisor hoặc interceptor ngay cả khi proxy đã được tạo. Hạn chế duy nhất là không thể thêm hoặc xóa một introduction advisor, vì các proxy hiện có từ factory không thể hiện thay đổi interface. (Bạn có thể lấy một proxy mới từ factory để tránh vấn đề này.)

Ví dụ sau cho thấy việc ép kiểu một AOP proxy sang interface `Advised`, rồi xem xét và thao tác với advice của nó:

**Java**

```java
Advised advised = (Advised) myObject;
Advisor[] advisors = advised.getAdvisors();
int oldAdvisorCount = advisors.length;
System.out.println(oldAdvisorCount + " advisors");

// Add an advice like an interceptor without a pointcut
// Will match all proxied methods
// Can use for interceptors, before, after returning or throws advice
advised.addAdvice(new DebugInterceptor());

// Add selective advice using a pointcut
advised.addAdvisor(new DefaultPointcutAdvisor(mySpecialPointcut, myAdvice));

assertEquals("Added two advisors", oldAdvisorCount + 2, advised.getAdvisors().length);
```

**Kotlin**

```kotlin
val advised = myObject as Advised
val advisors = advised.advisors
val oldAdvisorCount = advisors.size
println("$oldAdvisorCount advisors")

// Add an advice like an interceptor without a pointcut
// Will match all proxied methods
// Can use for interceptors, before, after returning or throws advice
advised.addAdvice(DebugInterceptor())

// Add selective advice using a pointcut
advised.addAdvisor(DefaultPointcutAdvisor(mySpecialPointcut, myAdvice))

assertEquals("Added two advisors", oldAdvisorCount + 2, advised.advisors.size)
```

> **Ghi chú (Note)**
>
> Việc sửa đổi advice trên một business object trong production có nên làm (advisable – không có ý chơi chữ) hay không là điều đáng bàn, dù chắc chắn có những trường hợp sử dụng chính đáng. Tuy nhiên, nó có thể rất hữu ích trong quá trình phát triển (ví dụ, trong test). Đôi khi chúng tôi thấy rất hữu ích khi có thể thêm code test dưới dạng một interceptor hoặc advice khác, đi vào bên trong một lời gọi method mà ta muốn test. (Ví dụ, advice có thể đi vào bên trong một transaction được tạo cho method đó, có thể để chạy SQL kiểm tra cơ sở dữ liệu đã được cập nhật đúng, trước khi đánh dấu transaction cần rollback.)

Tùy cách bạn tạo proxy, bạn thường có thể đặt cờ `frozen`. Khi đó, method `isFrozen()` của `Advised` trả về `true`, và mọi nỗ lực sửa đổi advice bằng cách thêm hoặc xóa đều dẫn tới `AopConfigException`. Khả năng đóng băng trạng thái của một advised object hữu ích trong một số trường hợp (ví dụ, để ngăn code gọi xóa một security interceptor).
