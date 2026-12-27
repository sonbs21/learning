# Constructor (Constructors)

> Nguồn: [Constructors](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/constructors.html) (Spring Framework 7.1.0)

Bạn có thể gọi constructor bằng toán tử `new`. Bạn nên dùng tên class đầy đủ cho mọi kiểu, ngoại trừ các kiểu nằm trong package `java.lang` (`Integer`, `Float`, `String`, v.v.). [Varargs](12%20-%20Varargs%20Invocations.md) cũng được hỗ trợ.

Ví dụ sau cho thấy cách dùng toán tử `new` để gọi constructor.

**Java**

```java
Inventor einstein = parser.parseExpression(
	"new org.spring.samples.spel.inventor.Inventor('Albert Einstein', 'German')")
		.getValue(Inventor.class);

// create new Inventor instance within the add() method of List
parser.parseExpression(
	"Members.add(new org.spring.samples.spel.inventor.Inventor('Albert Einstein', 'German'))")
		.getValue(societyContext);
```

**Kotlin**

```kotlin
val einstein = parser.parseExpression(
	"new org.spring.samples.spel.inventor.Inventor('Albert Einstein', 'German')")
		.getValue(Inventor::class.java)

// create new Inventor instance within the add() method of List
parser.parseExpression(
	"Members.add(new org.spring.samples.spel.inventor.Inventor('Albert Einstein', 'German'))")
		.getValue(societyContext)
```
