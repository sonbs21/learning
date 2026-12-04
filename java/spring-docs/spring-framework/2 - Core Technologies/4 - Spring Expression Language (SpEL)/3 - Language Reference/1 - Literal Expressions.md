# Biểu thức Literal (Literal Expressions)

> Nguồn: [Literal Expressions](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/literal.html) (Spring Framework 7.1.0)

SpEL hỗ trợ các loại biểu thức literal sau.

**String**

Chuỗi có thể được bao bởi dấu nháy đơn (`'`) hoặc dấu nháy kép (`"`). Để đưa một dấu nháy đơn vào trong một string literal bao bởi nháy đơn, hãy dùng hai ký tự nháy đơn liền nhau. Tương tự, để đưa một dấu nháy kép vào trong một string literal bao bởi nháy kép, hãy dùng hai ký tự nháy kép liền nhau.

**Number**

Số hỗ trợ dấu âm, ký hiệu số mũ và dấu thập phân.

* Số nguyên: `int` hoặc `long`
* Thập lục phân: `int` hoặc `long`
* Số thực: `float` hoặc `double`
* Mặc định, số thực được parse bằng `Double.parseDouble()`.

**Boolean**

`true` hoặc `false`

**Null**

`null`

> **Ghi chú (Note)**
>
> Do thiết kế và cách hiện thực của Spring Expression Language, các số literal luôn được lưu nội bộ dưới dạng số dương.
>
> Ví dụ, `-2` được lưu nội bộ dưới dạng `2` dương, sau đó bị đổi dấu khi đánh giá biểu thức (bằng cách tính giá trị `0 - 2`).
>
> Điều này có nghĩa là không thể biểu diễn một số literal âm bằng giá trị nhỏ nhất của loại số đó trong Java. Ví dụ, giá trị nhỏ nhất được hỗ trợ cho `int` trong Java là `Integer.MIN_VALUE`, có giá trị `-2147483648`. Tuy nhiên, nếu bạn đưa `-2147483648` vào một biểu thức SpEL, một exception sẽ bị ném ra, cho bạn biết giá trị `2147483648` không thể parse thành `int` (vì nó vượt quá giá trị `Integer.MAX_VALUE` là `2147483647`).
>
> Nếu bạn cần dùng giá trị nhỏ nhất của một loại số cụ thể trong biểu thức SpEL, bạn có thể tham chiếu hằng `MIN_VALUE` của kiểu wrapper tương ứng (như `Integer.MIN_VALUE`, `Long.MIN_VALUE`, v.v.) hoặc tính giá trị nhỏ nhất. Ví dụ, để dùng giá trị số nguyên nhỏ nhất:
>
> * `T(Integer).MIN_VALUE` — cần một `StandardEvaluationContext`
> * `-2^31` — có thể dùng với mọi loại `EvaluationContext`

Đoạn sau cho thấy cách dùng literal đơn giản. Thông thường, chúng không được dùng riêng lẻ như thế này mà là một phần của biểu thức phức tạp hơn — ví dụ, dùng literal ở một vế của toán tử so sánh logic hoặc làm đối số cho một method.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();

// evaluates to "Hello World"
String helloWorld = (String) parser.parseExpression("'Hello World'").getValue();

// evaluates to "Tony's Pizza"
String pizzaParlor = (String) parser.parseExpression("'Tony''s Pizza'").getValue();

double avogadrosNumber = (Double) parser.parseExpression("6.0221415E+23").getValue();

// evaluates to 2147483647
int maxValue = (Integer) parser.parseExpression("0x7FFFFFFF").getValue();

boolean trueValue = (Boolean) parser.parseExpression("true").getValue();

Object nullValue = parser.parseExpression("null").getValue();
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()

// evaluates to "Hello World"
val helloWorld = parser.parseExpression("'Hello World'").value as String

// evaluates to "Tony's Pizza"
val pizzaParlor = parser.parseExpression("'Tony''s Pizza'").value as String

val avogadrosNumber = parser.parseExpression("6.0221415E+23").value as Double

// evaluates to 2147483647
val maxValue = parser.parseExpression("0x7FFFFFFF").value as Int

val trueValue = parser.parseExpression("true").value as Boolean

val nullValue = parser.parseExpression("null").value
```
