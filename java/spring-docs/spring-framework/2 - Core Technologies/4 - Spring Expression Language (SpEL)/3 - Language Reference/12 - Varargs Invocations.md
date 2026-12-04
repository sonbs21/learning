# Gọi Varargs (Varargs Invocations)

> Nguồn: [Varargs Invocations](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/varargs.html) (Spring Framework 7.1.0)

Spring Expression Language hỗ trợ lời gọi [varargs](https://docs.oracle.com/javase/8/docs/technotes/guides/language/varargs.html) (số lượng đối số thay đổi) cho [constructor](9%20-%20Constructors.md), [method](6%20-%20Methods.md) và các [hàm](11%20-%20Functions.md) do người dùng định nghĩa.

Ví dụ sau cho thấy cách gọi method varargs `java.lang.String#formatted(Object…)` trong một biểu thức bằng cách cung cấp danh sách đối số thay đổi dưới dạng các đối số riêng lẻ (`'blue', 1`).

**Java**

```java
// evaluates to "blue is color #1"
String expression = "'%s is color #%d'.formatted('blue', 1)";
String message = parser.parseExpression(expression).getValue(String.class);
```

**Kotlin**

```kotlin
// evaluates to "blue is color #1"
val expression = "'%s is color #%d'.formatted('blue', 1)"
val message = parser.parseExpression(expression).getValue(String::class.java)
```

Danh sách đối số thay đổi cũng có thể được cung cấp dưới dạng mảng, như minh họa trong ví dụ sau (`new Object[] {'blue', 1}`).

**Java**

```java
// evaluates to "blue is color #1"
String expression = "'%s is color #%d'.formatted(new Object[] {'blue', 1})";
String message = parser.parseExpression(expression).getValue(String.class);
```

**Kotlin**

```kotlin
// evaluates to "blue is color #1"
val expression = "'%s is color #%d'.formatted(new Object[] {'blue', 1})"
val message = parser.parseExpression(expression).getValue(String::class.java)
```

Ngoài ra, danh sách đối số thay đổi có thể được cung cấp dưới dạng `java.util.List` – ví dụ, dưới dạng một [inline list](3%20-%20Inline%20Lists.md) (`{'blue', 1}`). Ví dụ sau cho thấy cách làm.

**Java**

```java
// evaluates to "blue is color #1"
String expression = "'%s is color #%d'.formatted({'blue', 1})";
String message = parser.parseExpression(expression).getValue(String.class);
```

**Kotlin**

```kotlin
// evaluates to "blue is color #1"
val expression = "'%s is color #%d'.formatted({'blue', 1})"
val message = parser.parseExpression(expression).getValue(String::class.java)
```

<a id="expressions-varargs-type-conversion"></a>
## Chuyển đổi kiểu cho Varargs (Varargs Type Conversion)

Khác với hỗ trợ chuẩn cho lời gọi varargs trong Java, [chuyển đổi kiểu](../1%20-%20Evaluation.md#expressions-type-conversion) có thể được áp dụng cho từng đối số khi gọi constructor, method hoặc hàm varargs trong SpEL.

Ví dụ, nếu ta đã đăng ký một [hàm](11%20-%20Functions.md) tùy chỉnh trong `EvaluationContext` dưới tên `#reverseStrings` cho một method có chữ ký `String reverseStrings(String… strings)`, ta có thể gọi hàm đó trong biểu thức SpEL với bất kỳ đối số nào có thể chuyển thành `String`, như minh họa trong ví dụ sau.

**Java**

```java
// evaluates to "3.0, 2.0, 1, SpEL"
String expression = "#reverseStrings('SpEL', 1, 10F / 5, 3.0000)";
String message = parser.parseExpression(expression)
		.getValue(evaluationContext, String.class);
```

**Kotlin**

```kotlin
// evaluates to "3.0, 2.0, 1, SpEL"
val expression = "#reverseStrings('SpEL', 1, 10F / 5, 3.0000)"
val message = parser.parseExpression(expression)
		.getValue(evaluationContext, String::class.java)
```

Tương tự, bất kỳ mảng nào có kiểu thành phần là kiểu con của kiểu varargs yêu cầu đều có thể được cung cấp làm danh sách đối số thay đổi cho một lời gọi varargs. Ví dụ, một mảng `String[]` có thể được cung cấp cho một lời gọi varargs nhận danh sách đối số `Object…`.

Đoạn sau minh họa rằng ta có thể cung cấp một mảng `String[]` cho method varargs `java.lang.String#formatted(Object…)`. Nó cũng làm nổi bật việc `1` sẽ được tự động chuyển thành `"1"`.

**Java**

```java
// evaluates to "blue is color #1"
String expression = "'%s is color #%s'.formatted(new String[] {'blue', 1})";
String message = parser.parseExpression(expression).getValue(String.class);
```

**Kotlin**

```kotlin
// evaluates to "blue is color #1"
val expression = "'%s is color #%s'.formatted(new String[] {'blue', 1})"
val message = parser.parseExpression(expression).getValue(String::class.java)
```
