# Collection Selection (phép chọn trên collection)

> Nguồn: [Collection Selection](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/collection-selection.html) (Spring Framework 7.1.0)

Selection là một tính năng mạnh mẽ của ngôn ngữ biểu thức, cho phép bạn biến đổi một collection nguồn thành một collection khác bằng cách chọn lọc từ các phần tử của nó.

Selection dùng cú pháp `.?[selectionExpression]`. Nó lọc collection và trả về một collection mới chứa một tập con các phần tử ban đầu. Ví dụ, selection cho phép ta dễ dàng lấy danh sách các nhà phát minh người Serbia, như ví dụ sau:

**Java**

```java
List<Inventor> list = (List<Inventor>) parser.parseExpression(
		"members.?[nationality == 'Serbian']").getValue(societyContext);
```

**Kotlin**

```kotlin
val list = parser.parseExpression(
		"members.?[nationality == 'Serbian']").getValue(societyContext) as List<Inventor>
```

Selection được hỗ trợ cho mảng và mọi thứ implement `java.lang.Iterable` hoặc `java.util.Map`. Với mảng hoặc `Iterable`, biểu thức selection được đánh giá trên từng phần tử. Với map, biểu thức selection được đánh giá trên từng mục map (các object kiểu Java `Map.Entry`). Mỗi mục map có `key` và `value` truy cập được như property để dùng trong selection.

Cho một `Map` lưu trong biến tên `#map`, biểu thức sau trả về một map mới gồm những phần tử của map ban đầu có giá trị nhỏ hơn 27:

**Java**

```java
Map newMap = parser.parseExpression("#map.?[value < 27]").getValue(Map.class);
```

**Kotlin**

```kotlin
val newMap = parser.parseExpression("#map.?[value < 27]").getValue() as Map
```

Ngoài việc trả về mọi phần tử được chọn, bạn có thể chỉ lấy phần tử đầu tiên hoặc cuối cùng. Để lấy phần tử đầu tiên khớp với biểu thức selection, cú pháp là `.^[selectionExpression]`. Để lấy phần tử cuối cùng khớp với biểu thức selection, cú pháp là `.$[selectionExpression]`.

> **Ghi chú (Note)**
>
> Spring Expression Language cũng hỗ trợ safe navigation cho collection selection.
>
> Xem [Safe Collection Selection and Projection](16%20-%20Safe%20Navigation%20Operator.md#expressions-operator-safe-navigation-selection-and-projection) để biết chi tiết.
