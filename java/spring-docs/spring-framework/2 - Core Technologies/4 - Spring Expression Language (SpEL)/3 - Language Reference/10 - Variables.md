# Biến (Variables)

> Nguồn: [Variables](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/variables.html) (Spring Framework 7.1.0)

Bạn có thể tham chiếu biến trong biểu thức bằng cú pháp `#variableName`. Biến được đặt bằng method `setVariable()` trong các implementation `EvaluationContext`.

> **Ghi chú (Note)**
>
> Tên biến phải bắt đầu bằng một chữ cái (như định nghĩa bên dưới), một dấu gạch dưới, hoặc một ký hiệu đô la.
>
> Tên biến phải gồm một hoặc nhiều ký tự thuộc các loại được hỗ trợ sau.
>
> * chữ cái: mọi ký tự mà `java.lang.Character.isLetter(char)` trả về `true`
>   * Điều này bao gồm các chữ cái như `A` tới `Z`, `a` tới `z`, `ü`, `ñ` và `é`, cũng như chữ cái từ các bộ ký tự khác như tiếng Trung, tiếng Nhật, chữ Kirin (Cyrillic), v.v.
> * chữ số: `0` tới `9`
> * dấu gạch dưới: `_`
> * ký hiệu đô la: `$`

> **Mẹo (Tip)**
>
> Khi đặt một biến hoặc root context object trong `EvaluationContext`, nên để kiểu của biến hoặc root context object là `public`.
>
> Nếu không, một số loại biểu thức SpEL liên quan tới biến hoặc root context object có kiểu không public có thể không đánh giá được hoặc không biên dịch được.

> **Cảnh báo (Warning)**
>
> Vì biến dùng chung namespace với [hàm](11%20-%20Functions.md) trong evaluation context, cần cẩn thận đảm bảo tên biến và tên hàm không trùng nhau.

Ví dụ sau cho thấy cách dùng biến.

**Java**

```java
Inventor tesla = new Inventor("Nikola Tesla", "Serbian");

EvaluationContext context = SimpleEvaluationContext.forReadWriteDataBinding().build();
context.setVariable("newName", "Mike Tesla");

parser.parseExpression("name = #newName").getValue(context, tesla);
System.out.println(tesla.getName());  // "Mike Tesla"
```

**Kotlin**

```kotlin
val tesla = Inventor("Nikola Tesla", "Serbian")

val context = SimpleEvaluationContext.forReadWriteDataBinding().build()
context.setVariable("newName", "Mike Tesla")

parser.parseExpression("name = #newName").getValue(context, tesla)
println(tesla.name)  // "Mike Tesla"
```

<a id="expressions-this-root"></a>
## Các biến `#this` và `#root` (The `#this` and `#root` Variables)

Biến `#this` luôn được định nghĩa và tham chiếu tới object đang được đánh giá hiện tại (dựa vào đó các tham chiếu không có tiền tố được phân giải). Biến `#root` luôn được định nghĩa và tham chiếu tới root context object. Dù `#this` có thể thay đổi khi các thành phần của biểu thức được đánh giá, `#root` luôn tham chiếu tới root.

Ví dụ sau cho thấy cách dùng biến `#this` kết hợp với [collection selection](17%20-%20Collection%20Selection.md).

**Java**

```java
// Create a list of prime integers.
List<Integer> primes = List.of(2, 3, 5, 7, 11, 13, 17);

// Create parser and set variable 'primes' as the list of integers.
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadWriteDataBinding().build();
context.setVariable("primes", primes);

// Select all prime numbers > 10 from the list (using selection ?{...}).
String expression = "#primes.?[#this > 10]";

// Evaluates to a list containing [11, 13, 17].
List<Integer> primesGreaterThanTen =
		parser.parseExpression(expression).getValue(context, List.class);
```

**Kotlin**

```kotlin
// Create a list of prime integers.
val primes = listOf(2, 3, 5, 7, 11, 13, 17)

// Create parser and set variable 'primes' as the list of integers.
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadWriteDataBinding().build()
context.setVariable("primes", primes)

// Select all prime numbers > 10 from the list (using selection ?{...}).
val expression = "#primes.?[#this > 10]"

// Evaluates to a list containing [11, 13, 17].
val primesGreaterThanTen = parser.parseExpression(expression)
		.getValue(context) as List<Int>
```

Ví dụ sau cho thấy cách dùng cùng lúc các biến `#this` và `#root` kết hợp với [collection projection](18%20-%20Collection%20Projection.md).

**Java**

```java
// Create parser and evaluation context.
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadWriteDataBinding().build();

// Create an inventor to use as the root context object.
Inventor tesla = new Inventor("Nikola Tesla");
tesla.setInventions("Telephone repeater", "Tesla coil transformer");

// Iterate over all inventions of the Inventor referenced as the #root
// object, and generate a list of strings whose contents take the form
// "<inventor's name> invented the <invention>." (using projection !{...}).
String expression = "#root.inventions.![#root.name + ' invented the ' + #this + '.']";

// Evaluates to a list containing:
// "Nikola Tesla invented the Telephone repeater."
// "Nikola Tesla invented the Tesla coil transformer."
List<String> results = parser.parseExpression(expression)
		.getValue(context, tesla, List.class);
```

**Kotlin**

```kotlin
// Create parser and evaluation context.
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadWriteDataBinding().build()

// Create an inventor to use as the root context object.
val tesla = Inventor("Nikola Tesla")
tesla.setInventions("Telephone repeater", "Tesla coil transformer")

// Iterate over all inventions of the Inventor referenced as the #root
// object, and generate a list of strings whose contents take the form
// "<inventor's name> invented the <invention>." (using projection !{...}).
val expression = "#root.inventions.![#root.name + ' invented the ' + #this + '.']"

// Evaluates to a list containing:
// "Nikola Tesla invented the Telephone repeater."
// "Nikola Tesla invented the Tesla coil transformer."
val results = parser.parseExpression(expression)
		.getValue(context, tesla, List::class.java)
```
