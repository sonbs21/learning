# Inline Map (Inline Maps)

> Nguồn: [Inline Maps](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/inline-maps.html) (Spring Framework 7.1.0)

Bạn cũng có thể biểu diễn trực tiếp map trong một biểu thức bằng ký hiệu `{key:value}`. Ví dụ sau cho thấy cách làm:

**Java**

```java
// evaluates to a Java map containing the two entries
Map inventorInfo = (Map) parser.parseExpression("{name:'Nikola',dob:'10-July-1856'}").getValue(context);

Map mapOfMaps = (Map) parser.parseExpression("{name:{first:'Nikola',last:'Tesla'},dob:{day:10,month:'July',year:1856}}").getValue(context);
```

**Kotlin**

```kotlin
// evaluates to a Java map containing the two entries
val inventorInfo = parser.parseExpression("{name:'Nikola',dob:'10-July-1856'}").getValue(context) as Map<*, *>

val mapOfMaps = parser.parseExpression("{name:{first:'Nikola',last:'Tesla'},dob:{day:10,month:'July',year:1856}}").getValue(context) as Map<*, *>
```

Riêng `{:}` nghĩa là một map rỗng. Vì lý do hiệu năng, nếu bản thân map được tạo từ các literal cố định hoặc các cấu trúc hằng lồng nhau khác (list hoặc map), một map hằng được tạo để biểu diễn biểu thức (thay vì dựng một map mới ở mỗi lần đánh giá). Việc đặt key của map trong dấu nháy là tùy chọn (trừ khi key chứa dấu chấm (`.`)). Các ví dụ trên không dùng key có dấu nháy.
