# Biểu thức Template (Expression Templating)

> Nguồn: [Expression Templating](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/templating.html) (Spring Framework 7.1.0)

Expression template cho phép trộn văn bản literal với một hoặc nhiều khối đánh giá. Mỗi khối đánh giá được bao bởi các ký tự tiền tố và hậu tố mà bạn có thể tự định nghĩa. Một lựa chọn phổ biến là dùng `#{ }` làm dấu phân cách, như ví dụ sau:

**Java**

```java
String randomPhrase = parser.parseExpression(
		"random number is #{T(java.lang.Math).random()}",
		new TemplateParserContext()).getValue(String.class);

// evaluates to "random number is 0.7038186818312008"
```

**Kotlin**

```kotlin
val randomPhrase = parser.parseExpression(
		"random number is #{T(java.lang.Math).random()}",
		TemplateParserContext()).getValue(String::class.java)

// evaluates to "random number is 0.7038186818312008"
```

Chuỗi được đánh giá bằng cách nối văn bản literal `'random number is '` với kết quả đánh giá biểu thức bên trong dấu phân cách `#{ }` (trong trường hợp này, là kết quả gọi method `random()`). Đối số thứ hai của method `parseExpression()` có kiểu `ParserContext`. Interface `ParserContext` được dùng để tác động tới cách biểu thức được parse, nhằm hỗ trợ chức năng expression template. `TemplateParserContext` dùng trong ví dụ trên nằm trong package `org.springframework.expression.common` và là một implementation của `ParserContext`, mặc định cấu hình tiền tố và hậu tố lần lượt là `#{` và `}`.
