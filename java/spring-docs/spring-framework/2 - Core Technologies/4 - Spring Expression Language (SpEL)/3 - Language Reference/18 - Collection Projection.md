# Collection Projection (phép chiếu trên collection)

> Nguồn: [Collection Projection](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/collection-projection.html) (Spring Framework 7.1.0)

Projection cho phép một collection điều khiển việc đánh giá một biểu thức con, và kết quả là một collection mới. Cú pháp của projection là `.![projectionExpression]`. Ví dụ, giả sử ta có một danh sách các nhà phát minh nhưng muốn danh sách các thành phố nơi họ sinh ra. Thực chất, ta muốn đánh giá `placeOfBirth.city` cho mọi mục trong danh sách nhà phát minh. Ví dụ sau dùng projection để làm việc đó:

**Java**

```java
// evaluates to ["Smiljan", "Idvor"]
List placesOfBirth = parser.parseExpression("members.![placeOfBirth.city]")
		.getValue(societyContext, List.class);
```

**Kotlin**

```kotlin
// evaluates to ["Smiljan", "Idvor"]
val placesOfBirth = parser.parseExpression("members.![placeOfBirth.city]")
 		.getValue(societyContext) as List<*>
```

Projection được hỗ trợ cho mảng và mọi thứ implement `java.lang.Iterable` hoặc `java.util.Map`. Khi dùng map để điều khiển projection, biểu thức projection được đánh giá trên từng mục trong map (biểu diễn dưới dạng Java `Map.Entry`). Kết quả của một projection trên map là một list gồm kết quả đánh giá biểu thức projection trên từng mục map.

> **Ghi chú (Note)**
>
> Spring Expression Language cũng hỗ trợ safe navigation cho collection projection.
>
> Xem [Safe Collection Selection and Projection](16%20-%20Safe%20Navigation%20Operator.md#expressions-operator-safe-navigation-selection-and-projection) để biết chi tiết.
