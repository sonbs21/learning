# Kiểu (Types)

> Nguồn: [Types](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/types.html) (Spring Framework 7.1.0)

Bạn có thể dùng toán tử đặc biệt `T` để chỉ định một instance của `java.lang.Class` (kiểu). Các static method cũng được gọi bằng toán tử này. `StandardEvaluationContext` dùng một `TypeLocator` để tìm kiểu, và `StandardTypeLocator` (có thể được thay thế) được xây dựng với hiểu biết về package `java.lang`. Điều này có nghĩa là các tham chiếu `T()` tới các kiểu trong package `java.lang` không cần viết đầy đủ tên package, nhưng mọi tham chiếu kiểu khác thì phải. Ví dụ sau cho thấy cách dùng toán tử `T`:

**Java**

```java
Class dateClass = parser.parseExpression("T(java.util.Date)").getValue(Class.class);

Class stringClass = parser.parseExpression("T(String)").getValue(Class.class);

boolean trueValue = parser.parseExpression(
		"T(java.math.RoundingMode).CEILING < T(java.math.RoundingMode).FLOOR")
		.getValue(Boolean.class);
```

**Kotlin**

```kotlin
val dateClass = parser.parseExpression("T(java.util.Date)").getValue(Class::class.java)

val stringClass = parser.parseExpression("T(String)").getValue(Class::class.java)

val trueValue = parser.parseExpression(
		"T(java.math.RoundingMode).CEILING < T(java.math.RoundingMode).FLOOR")
		.getValue(Boolean::class.java)
```

> **Ghi chú (Note)**
>
> Nếu ứng dụng hoặc framework của bạn tự quản lý `EvaluationContext`, bạn có thể cần cấu hình thủ công một `StandardTypeLocator` với một `ClassLoader` cụ thể để đảm bảo parser biểu thức SpEL có thể tìm các kiểu của người dùng một cách tin cậy.
>
> Ví dụ, `StandardBeanExpressionResolver` trong module `spring-context` cấu hình một `StandardTypeLocator` dùng bean `ClassLoader` của `BeanFactory` tương ứng.
