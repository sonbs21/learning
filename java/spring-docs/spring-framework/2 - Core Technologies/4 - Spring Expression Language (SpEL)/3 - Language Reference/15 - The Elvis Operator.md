# Toán tử Elvis (The Elvis Operator)

> Nguồn: [The Elvis Operator](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/operator-elvis.html) (Spring Framework 7.1.0)

Toán tử Elvis (`?:`) là dạng rút gọn của cú pháp toán tử ba ngôi và được dùng trong ngôn ngữ [Groovy](https://www.groovy-lang.org/operators.html#_elvis_operator). Với cú pháp toán tử ba ngôi, bạn thường phải lặp lại một biến hai lần, như ví dụ Java sau:

```java
String name = "Elvis Presley";
String displayName = (name != null ? name : "Unknown");
```

Thay vào đó, bạn có thể dùng toán tử Elvis (được đặt tên vì giống kiểu tóc của Elvis). Ví dụ sau cho thấy cách dùng toán tử Elvis trong một biểu thức SpEL:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();

String name = parser.parseExpression("name ?: 'Unknown'").getValue(new Inventor(), String.class);
System.out.println(name);  // 'Unknown'
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()

val name = parser.parseExpression("name ?: 'Unknown'").getValue(Inventor(), String::class.java)
println(name)  // 'Unknown'
```

> **Ghi chú (Note)**
>
> Toán tử Elvis của SpEL cũng coi một String rỗng như một object `null`. Vì vậy, ví dụ Java ban đầu chỉ gần mô phỏng được ngữ nghĩa của toán tử: nó sẽ cần dùng `name != null && !name.isEmpty()` làm điều kiện để tương thích với ngữ nghĩa của toán tử Elvis trong SpEL.

> **Mẹo (Tip)**
>
> Kể từ Spring Framework 7.0, toán tử Elvis của SpEL hỗ trợ `java.util.Optional` với ngữ nghĩa mở gói (unwrapping) trong suốt.
>
> Ví dụ, với biểu thức `A ?: B`, nếu `A` là `null` hoặc một `Optional` rỗng, biểu thức được đánh giá thành `B`. Tuy nhiên, nếu `A` là một `Optional` không rỗng, biểu thức được đánh giá thành object chứa trong `Optional`, qua đó thực chất mở gói `Optional`, tương ứng với `A.get()`.

Đoạn sau cho thấy một ví dụ phức tạp hơn:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

Inventor tesla = new Inventor("Nikola Tesla", "Serbian");
String name = parser.parseExpression("name ?: 'Elvis Presley'").getValue(context, tesla, String.class);
System.out.println(name);  // Nikola Tesla

tesla.setName("");
name = parser.parseExpression("name ?: 'Elvis Presley'").getValue(context, tesla, String.class);
System.out.println(name);  // Elvis Presley
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

val tesla = Inventor("Nikola Tesla", "Serbian")
var name = parser.parseExpression("name ?: 'Elvis Presley'").getValue(context, tesla, String::class.java)
println(name)  // Nikola Tesla

tesla.setName("")
name = parser.parseExpression("name ?: 'Elvis Presley'").getValue(context, tesla, String::class.java)
println(name)  // Elvis Presley
```

> **Mẹo (Tip)**
>
> Bạn có thể dùng toán tử Elvis để áp dụng giá trị mặc định trong biểu thức. Ví dụ sau cho thấy cách dùng toán tử Elvis trong một biểu thức `@Value`:
>
> ```java
> @Value("#{systemProperties['pop3.port'] ?: 25}")
> ```
>
> Cách này sẽ tiêm giá trị của system property tên `pop3.port` nếu nó được định nghĩa, hoặc `25` nếu property không được định nghĩa.
