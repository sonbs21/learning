# Toán tử (Operators)

> Nguồn: [Operators](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/operators.html) (Spring Framework 7.1.0)

Spring Expression Language hỗ trợ các loại toán tử sau:

* [Toán tử quan hệ](#expressions-operators-relational)
* [Toán tử logic](#expressions-operators-logical)
* [Toán tử chuỗi](#expressions-operators-string)
* [Toán tử toán học](#expressions-operators-mathematical)
* [Toán tử gán](#expressions-assignment)
* [Toán tử nạp chồng](#expressions-operators-overloaded)

<a id="expressions-operators-relational"></a>
## Toán tử quan hệ (Relational Operators)

Các toán tử quan hệ (bằng, khác, nhỏ hơn, nhỏ hơn hoặc bằng, lớn hơn, và lớn hơn hoặc bằng) được hỗ trợ bằng ký hiệu toán tử chuẩn. Các toán tử này hoạt động trên kiểu `Number` cũng như các kiểu implement `Comparable`. Đoạn sau cho thấy một vài ví dụ về toán tử quan hệ:

**Java**

```java
// evaluates to true
boolean trueValue = parser.parseExpression("2 == 2").getValue(Boolean.class);

// evaluates to false
boolean falseValue = parser.parseExpression("2 < -5.0").getValue(Boolean.class);

// evaluates to true
boolean trueValue = parser.parseExpression("'black' < 'block'").getValue(Boolean.class);

// uses CustomValue:::compareTo
boolean trueValue = parser.parseExpression("new CustomValue(1) < new CustomValue(2)").getValue(Boolean.class);
```

**Kotlin**

```kotlin
// evaluates to true
val trueValue = parser.parseExpression("2 == 2").getValue(Boolean::class.java)

// evaluates to false
val falseValue = parser.parseExpression("2 < -5.0").getValue(Boolean::class.java)

// evaluates to true
val trueValue = parser.parseExpression("'black' < 'block'").getValue(Boolean::class.java)

// uses CustomValue:::compareTo
val trueValue = parser.parseExpression("new CustomValue(1) < new CustomValue(2)").getValue(Boolean::class.java)
```

> **Ghi chú (Note)**
>
> Phép so sánh lớn hơn và nhỏ hơn với `null` tuân theo một quy tắc đơn giản: `null` được coi là "không có gì" (tức KHÔNG phải số không). Do đó, mọi giá trị khác luôn lớn hơn `null` (`X > null` luôn là `true`) và không giá trị nào nhỏ hơn "không có gì" (`X < null` luôn là `false`).
>
> Nếu bạn muốn so sánh theo số, hãy tránh so sánh số với `null` và thay bằng so sánh với số không (ví dụ, `X > 0` hoặc `X < 0`).

Mỗi toán tử ký hiệu cũng có thể được viết dưới dạng văn bản tương đương. Điều này tránh được vấn đề khi các ký hiệu có ý nghĩa đặc biệt trong loại tài liệu chứa biểu thức (chẳng hạn như trong tài liệu XML). Các dạng văn bản tương đương là:

* `lt` (`<`)
* `gt` (`>`)
* `le` (`<=`)
* `ge` (`>=`)
* `eq` (`==`)
* `ne` (`!=`)

Mọi toán tử dạng văn bản đều không phân biệt hoa thường.

Ngoài các toán tử quan hệ chuẩn, SpEL hỗ trợ các toán tử `between`, `instanceof`, và `matches` dựa trên biểu thức chính quy (regular expression). Đoạn sau cho thấy ví dụ của cả ba:

**Java**

```java
boolean result;

// evaluates to true
result = parser.parseExpression(
		"1 between {1, 5}").getValue(Boolean.class);

// evaluates to false
result = parser.parseExpression(
		"1 between {10, 15}").getValue(Boolean.class);

// evaluates to true
result = parser.parseExpression(
		"'elephant' between {'aardvark', 'zebra'}").getValue(Boolean.class);

// evaluates to false
result = parser.parseExpression(
		"'elephant' between {'aardvark', 'cobra'}").getValue(Boolean.class);

// evaluates to true
result = parser.parseExpression(
		"123 instanceof T(Integer)").getValue(Boolean.class);

// evaluates to false
result = parser.parseExpression(
		"'xyz' instanceof T(Integer)").getValue(Boolean.class);

// evaluates to true
result = parser.parseExpression(
		"'5.00' matches '^-?\\d+(\\.\\d{2})?$'").getValue(Boolean.class);

// evaluates to false
result = parser.parseExpression(
		"'5.0067' matches '^-?\\d+(\\.\\d{2})?$'").getValue(Boolean.class);
```

**Kotlin**

```kotlin
// evaluates to true
var result = parser.parseExpression(
		"1 between {1, 5}").getValue(Boolean::class.java)

// evaluates to false
result = parser.parseExpression(
		"1 between {10, 15}").getValue(Boolean::class.java)

// evaluates to true
result = parser.parseExpression(
		"'elephant' between {'aardvark', 'zebra'}").getValue(Boolean::class.java)

// evaluates to false
result = parser.parseExpression(
		"'elephant' between {'aardvark', 'cobra'}").getValue(Boolean::class.java)

// evaluates to true
result = parser.parseExpression(
		"123 instanceof T(Integer)").getValue(Boolean::class.java)

// evaluates to false
result = parser.parseExpression(
		"'xyz' instanceof T(Integer)").getValue(Boolean::class.java)

// evaluates to true
result = parser.parseExpression(
		"'5.00' matches '^-?\\d+(\\.\\d{2})?$'").getValue(Boolean::class.java)

// evaluates to false
result = parser.parseExpression(
		"'5.0067' matches '^-?\\d+(\\.\\d{2})?$'").getValue(Boolean::class.java)
```

> **Thận trọng (Caution)**
>
> Cú pháp của toán tử `between` là `<input> between {<range_begin>, <range_end>}`, thực chất là cách viết tắt của `<input> >= <range_begin> && <input> <= <range_end>`.
>
> Vì vậy, `1 between {1, 5}` được đánh giá thành `true`, trong khi `1 between {5, 1}` được đánh giá thành `false`.

> **Thận trọng (Caution)**
>
> Hãy cẩn thận với kiểu nguyên thủy (primitive), vì chúng được đóng hộp (box) ngay lập tức thành kiểu wrapper. Ví dụ, `1 instanceof T(int)` được đánh giá thành `false`, trong khi `1 instanceof T(Integer)` được đánh giá thành `true`.

<a id="expressions-operators-logical"></a>
## Toán tử logic (Logical Operators)

SpEL hỗ trợ các toán tử logic (`boolean`) sau:

* `and` (`&&`)
* `or` (`||`)
* `not` (`!`)

Mọi toán tử dạng văn bản đều không phân biệt hoa thường.

Ví dụ sau cho thấy cách dùng các toán tử logic:

**Java**

```java
// -- AND --

// evaluates to false
boolean falseValue = parser.parseExpression("true and false").getValue(Boolean.class);

// evaluates to true
String expression = "isMember('Nikola Tesla') and isMember('Mihajlo Pupin')";
boolean trueValue = parser.parseExpression(expression).getValue(societyContext, Boolean.class);

// -- OR --

// evaluates to true
boolean trueValue = parser.parseExpression("true or false").getValue(Boolean.class);

// evaluates to true
String expression = "isMember('Nikola Tesla') or isMember('Albert Einstein')";
boolean trueValue = parser.parseExpression(expression).getValue(societyContext, Boolean.class);

// -- NOT --

// evaluates to false
boolean falseValue = parser.parseExpression("!true").getValue(Boolean.class);

// -- AND and NOT --

String expression = "isMember('Nikola Tesla') and !isMember('Mihajlo Pupin')";
boolean falseValue = parser.parseExpression(expression).getValue(societyContext, Boolean.class);
```

**Kotlin**

```kotlin
// -- AND --

// evaluates to false
val falseValue = parser.parseExpression("true and false").getValue(Boolean::class.java)

// evaluates to true
val expression = "isMember('Nikola Tesla') and isMember('Mihajlo Pupin')"
val trueValue = parser.parseExpression(expression).getValue(societyContext, Boolean::class.java)

// -- OR --

// evaluates to true
val trueValue = parser.parseExpression("true or false").getValue(Boolean::class.java)

// evaluates to true
val expression = "isMember('Nikola Tesla') or isMember('Albert Einstein')"
val trueValue = parser.parseExpression(expression).getValue(societyContext, Boolean::class.java)

// -- NOT --

// evaluates to false
val falseValue = parser.parseExpression("!true").getValue(Boolean::class.java)

// -- AND and NOT --

val expression = "isMember('Nikola Tesla') and !isMember('Mihajlo Pupin')"
val falseValue = parser.parseExpression(expression).getValue(societyContext, Boolean::class.java)
```

<a id="expressions-operators-string"></a>
## Toán tử chuỗi (String Operators)

Bạn có thể dùng các toán tử sau trên chuỗi.

* nối chuỗi (`+`)
* trừ (`-`)
  * dùng với chuỗi chỉ chứa một ký tự
* lặp (`*`)

Ví dụ sau cho thấy các toán tử `String` khi sử dụng:

**Java**

```java
// -- Concatenation --

// evaluates to "hello world"
String helloWorld = parser.parseExpression("'hello' + ' ' + 'world'")
		.getValue(String.class);

// -- Character Subtraction --

// evaluates to 'a'
char ch = parser.parseExpression("'d' - 3")
		.getValue(char.class);

// -- Repeat --

// evaluates to "abcabc"
String repeated = parser.parseExpression("'abc' * 2")
		.getValue(String.class);
```

**Kotlin**

```kotlin
// -- Concatenation --

// evaluates to "hello world"
val helloWorld = parser.parseExpression("'hello' + ' ' + 'world'")
		.getValue(String::class.java)

// -- Character Subtraction --

// evaluates to 'a'
val ch = parser.parseExpression("'d' - 3")
		.getValue(Char::class.java)

// -- Repeat --

// evaluates to "abcabc"
val repeated = parser.parseExpression("'abc' * 2")
		.getValue(String::class.java)
```

<a id="expressions-operators-mathematical"></a>
## Toán tử toán học (Mathematical Operators)

Bạn có thể dùng các toán tử sau trên số, và thứ tự ưu tiên toán tử chuẩn được áp dụng.

* cộng (`+`)
* trừ (`-`)
* tăng (`++`)
* giảm (`--`)
* nhân (`*`)
* chia (`/`)
* chia lấy dư (`%`)
* lũy thừa (`^`)

Các toán tử chia và chia lấy dư cũng có thể được viết dưới dạng văn bản tương đương. Điều này tránh được vấn đề khi các ký hiệu có ý nghĩa đặc biệt trong loại tài liệu chứa biểu thức (chẳng hạn như trong tài liệu XML). Các dạng văn bản tương đương là:

* `div` (`/`)
* `mod` (`%`)

Mọi toán tử dạng văn bản đều không phân biệt hoa thường.

> **Ghi chú (Note)**
>
> Các toán tử tăng và giảm có thể dùng ở dạng tiền tố (`++A`, `--A`) hoặc hậu tố (`A++`, `A--`) với các biến hoặc property có thể ghi được.

Ví dụ sau cho thấy các toán tử toán học khi sử dụng:

**Java**

```java
Inventor inventor = new Inventor();
EvaluationContext context = SimpleEvaluationContext.forReadWriteDataBinding().build();

// -- Addition --

int two = parser.parseExpression("1 + 1").getValue(int.class);  // 2

// -- Subtraction --

int four = parser.parseExpression("1 - -3").getValue(int.class);  // 4

double d = parser.parseExpression("1000.00 - 1e4").getValue(double.class);  // -9000

// -- Increment --

// The counter property in Inventor has an initial value of 0.

// evaluates to 2; counter is now 1
two = parser.parseExpression("counter++ + 2").getValue(context, inventor, int.class);

// evaluates to 5; counter is now 2
int five = parser.parseExpression("3 + ++counter").getValue(context, inventor, int.class);

// -- Decrement --

// The counter property in Inventor has a value of 2.

// evaluates to 6; counter is now 1
int six = parser.parseExpression("counter-- + 4").getValue(context, inventor, int.class);

// evaluates to 5; counter is now 0
five = parser.parseExpression("5 + --counter").getValue(context, inventor, int.class);

// -- Multiplication --

six = parser.parseExpression("-2 * -3").getValue(int.class);  // 6

double twentyFour = parser.parseExpression("2.0 * 3e0 * 4").getValue(double.class);  // 24.0

// -- Division --

int minusTwo = parser.parseExpression("6 / -3").getValue(int.class);  // -2

double one = parser.parseExpression("8.0 / 4e0 / 2").getValue(double.class);  // 1.0

// -- Modulus --

int three = parser.parseExpression("7 % 4").getValue(int.class);  // 3

int oneInt = parser.parseExpression("8 / 5 % 2").getValue(int.class);  // 1

// -- Exponential power --

int maxInt = parser.parseExpression("(2^31) - 1").getValue(int.class);  // Integer.MAX_VALUE

int minInt = parser.parseExpression("-2^31").getValue(int.class);  // Integer.MIN_VALUE

// -- Operator precedence --

int minusTwentyOne = parser.parseExpression("1+2-3*8").getValue(int.class);  // -21
```

**Kotlin**

```kotlin
val inventor = Inventor()
val context = SimpleEvaluationContext.forReadWriteDataBinding().build()

// -- Addition --

var two = parser.parseExpression("1 + 1").getValue(Int::class.java)  // 2

// -- Subtraction --

val four = parser.parseExpression("1 - -3").getValue(Int::class.java)  // 4

val d = parser.parseExpression("1000.00 - 1e4").getValue(Double::class.java)  // -9000

// -- Increment --

// The counter property in Inventor has an initial value of 0.

// evaluates to 2; counter is now 1
two = parser.parseExpression("counter++ + 2").getValue(context, inventor, Int::class.java)

// evaluates to 5; counter is now 2
var five = parser.parseExpression("3 + ++counter").getValue(context, inventor, Int::class.java)

// -- Decrement --

// The counter property in Inventor has a value of 2.

// evaluates to 6; counter is now 1
var six = parser.parseExpression("counter-- + 4").getValue(context, inventor, Int::class.java)

// evaluates to 5; counter is now 0
five = parser.parseExpression("5 + --counter").getValue(context, inventor, Int::class.java)

// -- Multiplication --

six = parser.parseExpression("-2 * -3").getValue(Int::class.java)  // 6

val twentyFour = parser.parseExpression("2.0 * 3e0 * 4").getValue(Double::class.java)  // 24.0

// -- Division --

val minusTwo = parser.parseExpression("6 / -3").getValue(Int::class.java)  // -2

val one = parser.parseExpression("8.0 / 4e0 / 2").getValue(Double::class.java)  // 1.0

// -- Modulus --

val three = parser.parseExpression("7 % 4").getValue(Int::class.java)  // 3

val oneInt = parser.parseExpression("8 / 5 % 2").getValue(Int::class.java)  // 1

// -- Exponential power --

val maxInt = parser.parseExpression("(2^31) - 1").getValue(Int::class.java)  // Integer.MAX_VALUE

val minInt = parser.parseExpression("-2^31").getValue(Int::class.java)  // Integer.MIN_VALUE

// -- Operator precedence --

val minusTwentyOne = parser.parseExpression("1+2-3*8").getValue(Int::class.java)  // -21
```

<a id="expressions-assignment"></a>
## Toán tử gán (The Assignment Operator)

Để đặt giá trị một property, hãy dùng toán tử gán (`=`). Việc này thường được thực hiện trong lời gọi `setValue` nhưng cũng có thể thực hiện bên trong lời gọi `getValue`. Đoạn sau cho thấy cả hai cách dùng toán tử gán:

**Java**

```java
Inventor inventor = new Inventor();
EvaluationContext context = SimpleEvaluationContext.forReadWriteDataBinding().build();

parser.parseExpression("name").setValue(context, inventor, "Aleksandar Seovic");

// alternatively
String aleks = parser.parseExpression(
		"name = 'Aleksandar Seovic'").getValue(context, inventor, String.class);
```

**Kotlin**

```kotlin
val inventor = Inventor()
val context = SimpleEvaluationContext.forReadWriteDataBinding().build()

parser.parseExpression("name").setValue(context, inventor, "Aleksandar Seovic")

// alternatively
val aleks = parser.parseExpression(
		"name = 'Aleksandar Seovic'").getValue(context, inventor, String::class.java)
```

<a id="expressions-operators-overloaded"></a>
## Toán tử nạp chồng (Overloaded Operators)

Mặc định, các phép toán học định nghĩa trong enum `Operation` của SpEL (`ADD`, `SUBTRACT`, `DIVIDE`, `MULTIPLY`, `MODULUS`, và `POWER`) hỗ trợ các kiểu đơn giản như số. Bằng cách cung cấp một implementation của `OperatorOverloader`, ngôn ngữ biểu thức có thể hỗ trợ các phép toán này trên các kiểu khác.

Ví dụ, nếu muốn nạp chồng (overload) toán tử `ADD` để cho phép nối hai list bằng dấu `+`, ta có thể implement một `OperatorOverloader` tùy chỉnh như sau.

**Java**

```java
import org.springframework.expression.Operation;
import org.springframework.expression.OperatorOverloader;

import java.util.ArrayList;
import java.util.List;

public class ListConcatenation implements OperatorOverloader {

	@Override
	public boolean overridesOperation(Operation operation, Object left, Object right) {
		return (operation == Operation.ADD && left instanceof List && right instanceof List);
	}

	@Override
	public Object operate(Operation operation, Object left, Object right) {
		if (operation == Operation.ADD &&
				left instanceof List list1 && right instanceof List list2) {

			List result = new ArrayList(list1);
			result.addAll(list2);
			return result;
		}
		throw new UnsupportedOperationException(
				"No overload for operation %s and operands [%s] and [%s]"
						.formatted(operation, left, right));
	}

}
```

**Kotlin**

```kotlin
import org.springframework.expression.Operation
import org.springframework.expression.OperatorOverloader

class ListConcatenation: OperatorOverloader {

	override fun overridesOperation(operation: Operation, left: Any?, right: Any?): Boolean {
		return operation == Operation.ADD && left is List<*> && right is List<*>
	}

	override fun operate(operation: Operation, left: Any?, right: Any?): Any {
		if (operation == Operation.ADD && left is List<*> && right is List<*>) {
			return left + right
		}

		throw UnsupportedOperationException(
			"No overload for operation $operation and operands [$left] and [$right]")
	}

}
```

Nếu đăng ký `ListConcatenation` làm `OperatorOverloader` trong một `StandardEvaluationContext`, ta có thể đánh giá các biểu thức như `{1, 2, 3} + {4, 5}`, như minh họa trong ví dụ sau.

**Java**

```java
StandardEvaluationContext context = new StandardEvaluationContext();
context.setOperatorOverloader(new ListConcatenation());

// evaluates to a new list: [1, 2, 3, 4, 5]
parser.parseExpression("{1, 2, 3} + {2 + 2, 5}").getValue(context, List.class);
```

**Kotlin**

```kotlin
val context = StandardEvaluationContext()
context.operatorOverloader = ListConcatenation()

// evaluates to a new list: [1, 2, 3, 4, 5]
parser.parseExpression("{1, 2, 3} + {2 + 2, 5}").getValue(context, List::class.java)
```

> **Ghi chú (Note)**
>
> Một `OperatorOverloader` không thay đổi ngữ nghĩa mặc định của một toán tử. Ví dụ, `2 + 2` trong ví dụ trên vẫn được đánh giá thành `4`.

> **Thận trọng (Caution)**
>
> Mọi biểu thức dùng toán tử nạp chồng đều không thể được biên dịch. Xem [Compiler Limitations](https://docs.spring.io/spring-framework/reference/core/expressions/evaluation.html#expressions-compiler-limitations) để biết chi tiết.
