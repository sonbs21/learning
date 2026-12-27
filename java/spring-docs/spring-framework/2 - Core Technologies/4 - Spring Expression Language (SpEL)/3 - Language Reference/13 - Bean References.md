# Tham chiếu Bean (Bean References)

> Nguồn: [Bean References](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/bean-references.html) (Spring Framework 7.1.0)

Nếu evaluation context đã được cấu hình với một bean resolver, bạn có thể tra cứu bean từ biểu thức bằng cách dùng ký hiệu `@` làm tiền tố. Ví dụ sau cho thấy cách làm:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
StandardEvaluationContext context = new StandardEvaluationContext();
context.setBeanResolver(new MyBeanResolver());

// This will end up calling resolve(context, "someBean") on MyBeanResolver
// during evaluation.
Object bean = parser.parseExpression("@someBean").getValue(context);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = StandardEvaluationContext()
context.setBeanResolver(MyBeanResolver())

// This will end up calling resolve(context, "someBean") on MyBeanResolver
// during evaluation.
val bean = parser.parseExpression("@someBean").getValue(context)
```

> **Ghi chú (Note)**
>
> Nếu tên bean chứa dấu chấm (`.`) hoặc ký tự đặc biệt khác, bạn phải cung cấp tên bean dưới dạng string literal – ví dụ, `@'order.service'`.

Để truy cập chính factory bean, bạn nên thêm tiền tố ký hiệu `&` vào tên bean. Ví dụ sau cho thấy cách làm:

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
StandardEvaluationContext context = new StandardEvaluationContext();
context.setBeanResolver(new MyBeanResolver());

// This will end up calling resolve(context, "&someFactoryBean") on
// MyBeanResolver during evaluation.
Object factoryBean = parser.parseExpression("&someFactoryBean").getValue(context);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = StandardEvaluationContext()
context.setBeanResolver(MyBeanResolver())

// This will end up calling resolve(context, "&someFactoryBean") on
// MyBeanResolver during evaluation.
val factoryBean = parser.parseExpression("&someFactoryBean").getValue(context)
```
