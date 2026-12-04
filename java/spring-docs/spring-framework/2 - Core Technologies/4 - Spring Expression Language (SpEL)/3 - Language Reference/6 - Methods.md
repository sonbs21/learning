# Method (Methods)

> Nguồn: [Methods](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/methods.html) (Spring Framework 7.1.0)

Bạn có thể gọi method bằng cú pháp lập trình Java thông thường. Bạn cũng có thể gọi method trực tiếp trên các literal như chuỗi hoặc số. [Varargs](12%20-%20Varargs%20Invocations.md) cũng được hỗ trợ.

Các ví dụ sau cho thấy cách gọi method.

**Java**

```java
// string literal, evaluates to "bc"
String bc = parser.parseExpression("'abc'.substring(1, 3)").getValue(String.class);

// evaluates to true
boolean isMember = parser.parseExpression("isMember('Mihajlo Pupin')").getValue(
		societyContext, Boolean.class);
```

**Kotlin**

```kotlin
// string literal, evaluates to "bc"
val bc = parser.parseExpression("'abc'.substring(1, 3)").getValue(String::class.java)

// evaluates to true
val isMember = parser.parseExpression("isMember('Mihajlo Pupin')").getValue(
		societyContext, Boolean::class.java)
```
