# Introduction (Introductions)

> Nguồn: [Introductions](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/introductions.html) (Spring Framework 7.1.0)

Introduction (được gọi là inter-type declaration trong AspectJ) cho phép một aspect khai báo rằng các object được advise implement một interface cho trước, và cung cấp một implementation của interface đó thay mặt cho các object này.

Bạn có thể tạo một introduction bằng annotation `@DeclareParents`. Annotation này được dùng để khai báo rằng các kiểu khớp có một cha (parent) mới (vì vậy có tên như thế). Ví dụ, cho một interface tên `UsageTracked` và một implementation của interface đó tên `DefaultUsageTracked`, aspect sau khai báo rằng mọi lớp hiện thực các service interface cũng implement interface `UsageTracked` (ví dụ, để thống kê qua JMX):

**Java**

```java
@Aspect
public class UsageTracking {

	@DeclareParents(value="com.xyz.service.*+", defaultImpl=DefaultUsageTracked.class)
	public static UsageTracked mixin;

	@Before("execution(* com.xyz..service.*.*(..)) && this(usageTracked)")
	public void recordUsage(UsageTracked usageTracked) {
		usageTracked.incrementUseCount();
	}

}
```

**Kotlin**

```kotlin
@Aspect
class UsageTracking {

	companion object {
		@DeclareParents(value = "com.xyz.service.*+",
			defaultImpl = DefaultUsageTracked::class)
		lateinit var mixin: UsageTracked
	}

	@Before("execution(* com.xyz..service.*.*(..)) && this(usageTracked)")
	fun recordUsage(usageTracked: UsageTracked) {
		usageTracked.incrementUseCount()
	}
}
```

Interface cần implement được xác định bởi kiểu của field được chú thích. Thuộc tính `value` của annotation `@DeclareParents` là một AspectJ type pattern. Mọi bean có kiểu khớp đều implement interface `UsageTracked`. Lưu ý rằng, trong before advice của ví dụ trên, các service bean có thể được dùng trực tiếp như implementation của interface `UsageTracked`. Nếu truy cập bean bằng lập trình, bạn sẽ viết như sau:

**Java**

```java
UsageTracked usageTracked = context.getBean("myService", UsageTracked.class);
```

**Kotlin**

```kotlin
val usageTracked = context.getBean<UsageTracked>("myService")
```
