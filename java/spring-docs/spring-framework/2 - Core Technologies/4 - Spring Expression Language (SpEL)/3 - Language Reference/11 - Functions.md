# Hàm (Functions)

> Nguồn: [Functions](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/functions.html) (Spring Framework 7.1.0)

Bạn có thể mở rộng SpEL bằng cách đăng ký các hàm do người dùng định nghĩa, có thể được gọi trong biểu thức bằng cú pháp `#functionName(…)`, và giống như lời gọi method chuẩn, [varargs](12%20-%20Varargs%20Invocations.md) cũng được hỗ trợ cho lời gọi hàm.

Hàm có thể được đăng ký như biến trong các implementation `EvaluationContext` thông qua method `setVariable()`.

> **Mẹo (Tip)**
>
> `StandardEvaluationContext` cũng định nghĩa các method `registerFunction(…)`, cung cấp một cách tiện lợi để đăng ký hàm dưới dạng `java.lang.reflect.Method` hoặc `java.lang.invoke.MethodHandle`.

> **Cảnh báo (Warning)**
>
> Vì hàm dùng chung namespace với [biến](10%20-%20Variables.md) trong evaluation context, cần cẩn thận đảm bảo tên hàm và tên biến không trùng nhau.

Ví dụ sau cho thấy cách đăng ký một hàm do người dùng định nghĩa để được gọi qua reflection bằng một `java.lang.reflect.Method`:

**Java**

```java
Method method = ...;

EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
context.setVariable("myFunction", method);
```

**Kotlin**

```kotlin
val method: Method = ...

val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()
context.setVariable("myFunction", method)
```

Ví dụ, xét method tiện ích sau, đảo ngược một chuỗi:

**Java**

```java
public abstract class StringUtils {

	public static String reverseString(String input) {
		return new StringBuilder(input).reverse().toString();
	}
}
```

**Kotlin**

```kotlin
fun reverseString(input: String): String {
	return StringBuilder(input).reverse().toString()
}
```

Bạn có thể đăng ký và dùng method trên, như ví dụ sau:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();

EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
context.setVariable("reverseString",
		StringUtils.class.getMethod("reverseString", String.class));

// evaluates to "olleh"
String helloWorldReversed = parser.parseExpression(
		"#reverseString('hello')").getValue(context, String.class);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()

val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()
context.setVariable("reverseString", ::reverseString.javaMethod)

// evaluates to "olleh"
val helloWorldReversed = parser.parseExpression(
		"#reverseString('hello')").getValue(context, String::class.java)
```

Một hàm cũng có thể được đăng ký dưới dạng `java.lang.invoke.MethodHandle`. Điều này cho phép các trường hợp sử dụng có thể hiệu quả hơn nếu đích và các tham số của `MethodHandle` đã được gắn (bind) đầy đủ trước khi đăng ký; tuy nhiên, các handle gắn một phần cũng được hỗ trợ.

Xét instance method `String#formatted(Object…)`, tạo ra một thông điệp theo một template và một số lượng đối số thay đổi ([varargs](12%20-%20Varargs%20Invocations.md)).

Bạn có thể đăng ký và dùng method `formatted` dưới dạng `MethodHandle`, như ví dụ sau:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

MethodHandle mh = MethodHandles.lookup().findVirtual(String.class, "formatted",
		MethodType.methodType(String.class, Object[].class));
context.setVariable("message", mh);

// evaluates to "Simple message: <Hello World>"
String message = parser.parseExpression("#message('Simple message: <%s>', 'Hello World', 'ignored')")
		.getValue(context, String.class);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

val mh = MethodHandles.lookup().findVirtual(String::class.java, "formatted",
		MethodType.methodType(String::class.java, Array<Any>::class.java))
context.setVariable("message", mh)

// evaluates to "Simple message: <Hello World>"
val message = parser.parseExpression("#message('Simple message: <%s>', 'Hello World', 'ignored')")
		.getValue(context, String::class.java)
```

Như đã đề cập ở trên, việc gắn một `MethodHandle` và đăng ký `MethodHandle` đã gắn cũng được hỗ trợ. Cách này nhiều khả năng hiệu quả hơn nếu cả đích lẫn mọi đối số đều đã được gắn. Khi đó không cần đối số nào trong biểu thức SpEL, như ví dụ sau:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

String template = "This is a %s message with %s words: <%s>";
Object varargs = new Object[] { "prerecorded", 3, "Oh Hello World!", "ignored" };
MethodHandle mh = MethodHandles.lookup().findVirtual(String.class, "formatted",
	MethodType.methodType(String.class, Object[].class))
		.bindTo(template)
		// Here we have to provide the arguments in a single array binding:
		.bindTo(varargs);
context.setVariable("message", mh);

// evaluates to "This is a prerecorded message with 3 words: <Oh Hello World!>"
String message = parser.parseExpression("#message()")
		.getValue(context, String.class);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

val template = "This is a %s message with %s words: <%s>"
val varargs = arrayOf("prerecorded", 3, "Oh Hello World!", "ignored")

val mh = MethodHandles.lookup().findVirtual(String::class.java, "formatted",
	MethodType.methodType(String::class.java, Array<Any>::class.java))
		.bindTo(template)
		// Here we have to provide the arguments in a single array binding:
		.bindTo(varargs)
context.setVariable("message", mh)

// evaluates to "This is a prerecorded message with 3 words: <Oh Hello World!>"
val message = parser.parseExpression("#message()")
		.getValue(context, String::class.java)
```
