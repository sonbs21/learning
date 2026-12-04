# Các mô hình khởi tạo Aspect (Aspect Instantiation Models)

> Nguồn: [Aspect Instantiation Models](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/instantiation-models.html) (Spring Framework 7.1.0)

> **Ghi chú (Note)**
>
> Đây là một chủ đề nâng cao. Nếu bạn mới bắt đầu với AOP, bạn có thể yên tâm bỏ qua nó cho tới sau này.

Mặc định, mỗi aspect có một instance duy nhất trong application context. AspectJ gọi đây là mô hình khởi tạo singleton. Có thể định nghĩa aspect với các vòng đời khác. Spring hỗ trợ các mô hình khởi tạo `perthis`, `pertarget` và `pertypewithin` của AspectJ; `percflow` và `percflowbelow` hiện chưa được hỗ trợ.

Bạn có thể khai báo một aspect `perthis` bằng cách chỉ định mệnh đề `perthis` trong annotation `@Aspect`. Xét ví dụ sau:

**Java**

```java
@Aspect("perthis(execution(* com.xyz..service.*.*(..)))")
public class MyAspect {

	private int someState;

	@Before("execution(* com.xyz..service.*.*(..))")
	public void recordServiceUsage() {
		// ...
	}
}
```

**Kotlin**

```kotlin
@Aspect("perthis(execution(* com.xyz..service.*.*(..)))")
class MyAspect {

	private val someState: Int = 0

	@Before("execution(* com.xyz..service.*.*(..))")
	fun recordServiceUsage() {
		// ...
	}
}
```

Trong ví dụ trên, tác dụng của mệnh đề `perthis` là một instance aspect được tạo cho mỗi service object duy nhất thực hiện một business service (mỗi object duy nhất được gắn với `this` tại các join point khớp với biểu thức pointcut). Instance aspect được tạo lần đầu tiên khi một method được gọi trên service object. Aspect ra khỏi phạm vi khi service object ra khỏi phạm vi. Trước khi instance aspect được tạo, không advice nào bên trong nó chạy. Ngay khi instance aspect đã được tạo, advice khai báo bên trong nó chạy tại các join point khớp, nhưng chỉ khi service object là object mà aspect này được gắn với. Xem AspectJ Programming Guide để biết thêm về các mệnh đề `per`.

Mô hình khởi tạo `pertarget` hoạt động y hệt `perthis`, nhưng nó tạo một instance aspect cho mỗi object đích duy nhất tại các join point khớp.
