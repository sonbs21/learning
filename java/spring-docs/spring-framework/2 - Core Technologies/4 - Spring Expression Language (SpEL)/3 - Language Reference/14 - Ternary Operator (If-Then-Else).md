# Toán tử ba ngôi (If-Then-Else) (Ternary Operator (If-Then-Else))

> Nguồn: [Ternary Operator (If-Then-Else)](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/operator-ternary.html) (Spring Framework 7.1.0)

Bạn có thể dùng toán tử ba ngôi (ternary operator) để thực hiện logic điều kiện if-then-else bên trong biểu thức. Đoạn sau cho thấy một ví dụ tối giản:

**Java**

```java
String falseString = parser.parseExpression(
		"false ? 'trueExp' : 'falseExp'").getValue(String.class);
```

**Kotlin**

```kotlin
val falseString = parser.parseExpression(
		"false ? 'trueExp' : 'falseExp'").getValue(String::class.java)
```

Trong trường hợp này, boolean `false` dẫn tới việc trả về giá trị chuỗi `'falseExp'`. Một ví dụ thực tế hơn như sau:

**Java**

```java
parser.parseExpression("name").setValue(societyContext, "IEEE");
societyContext.setVariable("queryName", "Nikola Tesla");

expression = "isMember(#queryName)? #queryName + ' is a member of the ' " +
		"+ Name + ' Society' : #queryName + ' is not a member of the ' + Name + ' Society'";

String queryResultString = parser.parseExpression(expression)
		.getValue(societyContext, String.class);
// queryResultString = "Nikola Tesla is a member of the IEEE Society"
```

**Kotlin**

```kotlin
parser.parseExpression("name").setValue(societyContext, "IEEE")
societyContext.setVariable("queryName", "Nikola Tesla")

expression = "isMember(#queryName)? #queryName + ' is a member of the ' " + "+ Name + ' Society' : #queryName + ' is not a member of the ' + Name + ' Society'"

val queryResultString = parser.parseExpression(expression)
		.getValue(societyContext, String::class.java)
// queryResultString = "Nikola Tesla is a member of the IEEE Society"
```

Xem mục tiếp theo về toán tử Elvis để có cú pháp còn ngắn hơn cho toán tử ba ngôi.
