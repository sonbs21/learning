# Inline List (Inline Lists)

> Nguồn: [Inline Lists](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/inline-lists.html) (Spring Framework 7.1.0)

Bạn có thể biểu diễn trực tiếp list trong một biểu thức bằng ký hiệu `{}`.

**Java**

```java
// evaluates to a Java list containing the four numbers
List numbers = (List) parser.parseExpression("{1,2,3,4}").getValue(context);

List listOfLists = (List) parser.parseExpression("{{'a','b'},{'x','y'}}").getValue(context);
```

**Kotlin**

```kotlin
// evaluates to a Java list containing the four numbers
val numbers = parser.parseExpression("{1,2,3,4}").getValue(context) as List<*>

val listOfLists = parser.parseExpression("{{'a','b'},{'x','y'}}").getValue(context) as List<*>
```

Riêng `{}` nghĩa là một list rỗng. Vì lý do hiệu năng, nếu bản thân list hoàn toàn được tạo từ các literal cố định, một list hằng (constant list) được tạo để biểu diễn biểu thức (thay vì dựng một list mới ở mỗi lần đánh giá).
