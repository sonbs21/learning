# Tạo mảng (Array Construction)

> Nguồn: [Array Construction](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/array-construction.html) (Spring Framework 7.1.0)

Bạn có thể tạo mảng bằng cú pháp Java quen thuộc, tùy chọn cung cấp một initializer để mảng được điền giá trị ngay khi tạo. Ví dụ sau cho thấy cách làm:

**Java**

```java
int[] numbers1 = (int[]) parser.parseExpression("new int[4]").getValue(context);

// Array with initializer
int[] numbers2 = (int[]) parser.parseExpression("new int[] {1, 2, 3}").getValue(context);

// Multi dimensional array
int[][] numbers3 = (int[][]) parser.parseExpression("new int[4][5]").getValue(context);
```

**Kotlin**

```kotlin
val numbers1 = parser.parseExpression("new int[4]").getValue(context) as IntArray

// Array with initializer
val numbers2 = parser.parseExpression("new int[] {1, 2, 3}").getValue(context) as IntArray

// Multi dimensional array
val numbers3 = parser.parseExpression("new int[4][5]").getValue(context) as Array<IntArray>
```

> **Ghi chú (Note)**
>
> Hiện tại bạn không thể cung cấp initializer khi tạo mảng nhiều chiều.

> **Thận trọng (Caution)**
>
> Mọi biểu thức tạo mảng – ví dụ, qua `new int[4]` hoặc `new int[] {1, 2, 3}` – đều không thể được biên dịch. Xem [Compiler Limitations](https://docs.spring.io/spring-framework/reference/core/expressions/evaluation.html#expressions-compiler-limitations) để biết chi tiết.
