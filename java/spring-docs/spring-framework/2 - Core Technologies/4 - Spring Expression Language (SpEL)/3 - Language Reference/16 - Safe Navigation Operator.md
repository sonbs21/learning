# Toán tử Safe Navigation (Safe Navigation Operator)

> Nguồn: [Safe Navigation Operator](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/operator-safe-navigation.html) (Spring Framework 7.1.0)

Toán tử safe navigation (điều hướng an toàn) (`?.`) được dùng để tránh `NullPointerException` và đến từ ngôn ngữ [Groovy](https://www.groovy-lang.org/operators.html#_safe_navigation_operator). Thông thường, khi có một tham chiếu tới object, bạn có thể cần kiểm tra nó không phải `null` trước khi truy cập method hoặc property của object. Để tránh việc này, toán tử safe navigation trả về `null` cho thao tác null-safe cụ thể đó thay vì ném exception.

> **Cảnh báo (Warning)**
>
> Khi toán tử safe navigation được đánh giá thành `null` cho một thao tác null-safe cụ thể trong một biểu thức phức hợp, phần còn lại của biểu thức phức hợp vẫn sẽ được đánh giá.
>
> Xem [Thao tác null-safe trong biểu thức phức hợp](#expressions-operator-safe-navigation-compound-expressions) để biết chi tiết.

<a id="expressions-operator-safe-navigation-property-access"></a>
## Truy cập property và method an toàn (Safe Property and Method Access)

Ví dụ sau cho thấy cách dùng toán tử safe navigation để truy cập property (`?.`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

Inventor tesla = new Inventor("Nikola Tesla", "Serbian");
tesla.setPlaceOfBirth(new PlaceOfBirth("Smiljan"));

// evaluates to "Smiljan"
String city = parser.parseExpression("placeOfBirth?.city") (1)
		.getValue(context, tesla, String.class);

tesla.setPlaceOfBirth(null);

// evaluates to null - does not throw NullPointerException
city = parser.parseExpression("placeOfBirth?.city") (2)
		.getValue(context, tesla, String.class);
```

1. Dùng toán tử safe navigation trên property `placeOfBirth` khác null
2. Dùng toán tử safe navigation trên property `placeOfBirth` bằng null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

val tesla = Inventor("Nikola Tesla", "Serbian")
tesla.setPlaceOfBirth(PlaceOfBirth("Smiljan"))

// evaluates to "Smiljan"
var city = parser.parseExpression("placeOfBirth?.city") (1)
		.getValue(context, tesla, String::class.java)

tesla.setPlaceOfBirth(null)

// evaluates to null - does not throw NullPointerException
city = parser.parseExpression("placeOfBirth?.city") (2)
		.getValue(context, tesla, String::class.java)
```

1. Dùng toán tử safe navigation trên property `placeOfBirth` khác null
2. Dùng toán tử safe navigation trên property `placeOfBirth` bằng null

> **Ghi chú (Note)**
>
> Toán tử safe navigation cũng áp dụng cho lời gọi method trên một object.
>
> Ví dụ, biểu thức `#calculator?.max(4, 2)` được đánh giá thành `null` nếu biến `#calculator` chưa được cấu hình trong context. Ngược lại, method `max(int, int)` sẽ được gọi trên `#calculator`.

<a id="expressions-operator-safe-navigation-indexing"></a>
## Truy cập chỉ số an toàn (Safe Index Access)

Kể từ Spring Framework 6.2, Spring Expression Language hỗ trợ safe navigation khi đánh chỉ số vào các loại cấu trúc sau.

* [mảng và collection](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md#expressions-indexing-arrays-and-collections)
* [chuỗi](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md#expressions-indexing-strings)
* [map](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md#expressions-indexing-maps)
* [object](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md#expressions-indexing-objects)
* [tùy chỉnh](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md#expressions-indexing-custom)

Ví dụ sau cho thấy cách dùng toán tử safe navigation để đánh chỉ số vào một list (`?.[]`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
EvaluationContext context = new StandardEvaluationContext(society);

// evaluates to Inventor("Nikola Tesla")
Inventor inventor = parser.parseExpression("members?.[0]") (1)
		.getValue(context, Inventor.class);

society.members = null;

// evaluates to null - does not throw an exception
inventor = parser.parseExpression("members?.[0]") (2)
		.getValue(context, Inventor.class);
```

1. Dùng toán tử chỉ số null-safe trên list `members` khác null
2. Dùng toán tử chỉ số null-safe trên list `members` bằng null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)

// evaluates to Inventor("Nikola Tesla")
var inventor = parser.parseExpression("members?.[0]") (1)
		.getValue(context, Inventor::class.java)

society.members = null

// evaluates to null - does not throw an exception
inventor = parser.parseExpression("members?.[0]") (2)
		.getValue(context, Inventor::class.java)
```

1. Dùng toán tử chỉ số null-safe trên list `members` khác null
2. Dùng toán tử chỉ số null-safe trên list `members` bằng null

<a id="expressions-operator-safe-navigation-selection-and-projection"></a>
## Selection và Projection an toàn trên collection (Safe Collection Selection and Projection)

Spring Expression Language hỗ trợ safe navigation cho [collection selection](17%20-%20Collection%20Selection.md) và [collection projection](18%20-%20Collection%20Projection.md) thông qua các toán tử sau.

* selection null-safe: `?.?`
* chọn phần tử đầu null-safe: `?.^`
* chọn phần tử cuối null-safe: `?.$`
* projection null-safe: `?.!`

Ví dụ sau cho thấy cách dùng toán tử safe navigation cho collection selection (`?.?`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
StandardEvaluationContext context = new StandardEvaluationContext(society);
String expression = "members?.?[nationality == 'Serbian']"; (1)

// evaluates to [Inventor("Nikola Tesla")]
List<Inventor> list = (List<Inventor>) parser.parseExpression(expression)
		.getValue(context);

society.members = null;

// evaluates to null - does not throw a NullPointerException
list = (List<Inventor>) parser.parseExpression(expression)
		.getValue(context);
```

1. Dùng toán tử selection null-safe trên list `members` có thể là null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)
val expression = "members?.?[nationality == 'Serbian']" (1)

// evaluates to [Inventor("Nikola Tesla")]
var list = parser.parseExpression(expression)
		.getValue(context) as List<Inventor>

society.members = null

// evaluates to null - does not throw a NullPointerException
list = parser.parseExpression(expression)
		.getValue(context) as List<Inventor>
```

1. Dùng toán tử selection null-safe trên list `members` có thể là null

Ví dụ sau cho thấy cách dùng toán tử "chọn phần tử đầu null-safe" cho collection (`?.^`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
StandardEvaluationContext context = new StandardEvaluationContext(society);
String expression =
	"members?.^[nationality == 'Serbian' || nationality == 'Idvor']"; (1)

// evaluates to Inventor("Nikola Tesla")
Inventor inventor = parser.parseExpression(expression)
		.getValue(context, Inventor.class);

society.members = null;

// evaluates to null - does not throw a NullPointerException
inventor = parser.parseExpression(expression)
		.getValue(context, Inventor.class);
```

1. Dùng toán tử "chọn phần tử đầu null-safe" trên list `members` có thể là null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)
val expression =
	"members?.^[nationality == 'Serbian' || nationality == 'Idvor']" (1)

// evaluates to Inventor("Nikola Tesla")
var inventor = parser.parseExpression(expression)
		.getValue(context, Inventor::class.java)

society.members = null

// evaluates to null - does not throw a NullPointerException
inventor = parser.parseExpression(expression)
		.getValue(context, Inventor::class.java)
```

1. Dùng toán tử "chọn phần tử đầu null-safe" trên list `members` có thể là null

Ví dụ sau cho thấy cách dùng toán tử "chọn phần tử cuối null-safe" cho collection (`?.$`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
StandardEvaluationContext context = new StandardEvaluationContext(society);
String expression =
	"members?.$[nationality == 'Serbian' || nationality == 'Idvor']"; (1)

// evaluates to Inventor("Pupin")
Inventor inventor = parser.parseExpression(expression)
		.getValue(context, Inventor.class);

society.members = null;

// evaluates to null - does not throw a NullPointerException
inventor = parser.parseExpression(expression)
		.getValue(context, Inventor.class);
```

1. Dùng toán tử "chọn phần tử cuối null-safe" trên list `members` có thể là null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)
val expression =
	"members?.$[nationality == 'Serbian' || nationality == 'Idvor']" (1)

// evaluates to Inventor("Pupin")
var inventor = parser.parseExpression(expression)
		.getValue(context, Inventor::class.java)

society.members = null

// evaluates to null - does not throw a NullPointerException
inventor = parser.parseExpression(expression)
		.getValue(context, Inventor::class.java)
```

1. Dùng toán tử "chọn phần tử cuối null-safe" trên list `members` có thể là null

Ví dụ sau cho thấy cách dùng toán tử safe navigation cho collection projection (`?.!`).

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
StandardEvaluationContext context = new StandardEvaluationContext(society);

// evaluates to ["Smiljan", "Idvor"]
List placesOfBirth = parser.parseExpression("members?.![placeOfBirth.city]") (1)
		.getValue(context, List.class);

society.members = null;

// evaluates to null - does not throw a NullPointerException
placesOfBirth = parser.parseExpression("members?.![placeOfBirth.city]") (2)
		.getValue(context, List.class);
```

1. Dùng toán tử projection null-safe trên list `members` khác null
2. Dùng toán tử projection null-safe trên list `members` bằng null

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)

// evaluates to ["Smiljan", "Idvor"]
var placesOfBirth = parser.parseExpression("members?.![placeOfBirth.city]") (1)
		.getValue(context, List::class.java)

society.members = null

// evaluates to null - does not throw a NullPointerException
placesOfBirth = parser.parseExpression("members?.![placeOfBirth.city]") (2)
		.getValue(context, List::class.java)
```

1. Dùng toán tử projection null-safe trên list `members` khác null
2. Dùng toán tử projection null-safe trên list `members` bằng null

<a id="expressions-operator-safe-navigation-optional"></a>
## Thao tác null-safe trên `Optional` (Null-safe Operations on `Optional`)

Kể từ Spring Framework 7.0, các thao tác null-safe được hỗ trợ trên instance của `java.util.Optional` với ngữ nghĩa mở gói (unwrapping) trong suốt.

Cụ thể, khi một toán tử null-safe được áp dụng lên một `Optional` rỗng, nó sẽ được xử lý như thể `Optional` là `null`, và thao tác tiếp theo sẽ được đánh giá thành `null`. Tuy nhiên, nếu toán tử null-safe được áp dụng lên một `Optional` không rỗng, thao tác tiếp theo sẽ được áp dụng lên object chứa trong `Optional`, qua đó thực chất mở gói `Optional`.

Ví dụ, nếu `user` có kiểu `Optional<User>`, biểu thức `user?.name` sẽ được đánh giá thành `null` nếu `user` là `null` hoặc một `Optional` rỗng, và ngược lại sẽ được đánh giá thành `name` của `user`, tức thực chất là `user.get().getName()` hoặc `user.get().name` lần lượt cho truy cập property hoặc field.

> **Ghi chú (Note)**
>
> Lời gọi các method định nghĩa trong API `Optional` vẫn được hỗ trợ trên một `Optional` rỗng. Ví dụ, nếu `name` có kiểu `Optional<String>`, biểu thức `name?.orElse('Unknown')` sẽ được đánh giá thành `"Unknown"` nếu `name` là một `Optional` rỗng, và ngược lại sẽ được đánh giá thành `String` chứa trong `Optional` nếu `name` là `Optional` không rỗng, tức thực chất là `name.get()`.

Tương tự, nếu `names` có kiểu `Optional<List<String>>`, biểu thức `names?.?[#this.length > 5]` sẽ được đánh giá thành `null` nếu `names` là `null` hoặc một `Optional` rỗng, và ngược lại sẽ được đánh giá thành một dãy chứa các tên có độ dài lớn hơn 5, tức thực chất là `names.get().stream().filter(s -> s.length() > 5).toList()`.

Ngữ nghĩa tương tự áp dụng cho mọi toán tử null-safe đã đề cập ở trên trong chương này.

Để biết thêm chi tiết và ví dụ, tham khảo javadoc của các toán tử sau.

* [`PropertyOrFieldReference`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/expression/spel/ast/PropertyOrFieldReference.html)
* [`MethodReference`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/expression/spel/ast/MethodReference.html)
* [`Indexer`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/expression/spel/ast/Indexer.html)
* [`Selection`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/expression/spel/ast/Selection.html)
* [`Projection`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/expression/spel/ast/Projection.html)

<a id="expressions-operator-safe-navigation-compound-expressions"></a>
## Thao tác null-safe trong biểu thức phức hợp (Null-safe Operations in Compound Expressions)

Như đã đề cập ở đầu mục này, khi toán tử safe navigation được đánh giá thành `null` cho một thao tác null-safe cụ thể trong biểu thức phức hợp, phần còn lại của biểu thức phức hợp vẫn sẽ được đánh giá. Điều này có nghĩa là toán tử safe navigation phải được áp dụng xuyên suốt biểu thức phức hợp để tránh mọi `NullPointerException` không mong muốn.

Với biểu thức `#person?.address.city`, nếu `#person` là `null`, toán tử safe navigation (`?.`) đảm bảo không có exception nào bị ném khi truy cập property `address` của `#person`. Tuy nhiên, vì `#person?.address` được đánh giá thành `null`, một `NullPointerException` sẽ bị ném khi truy cập property `city` của `null`. Để giải quyết, bạn có thể áp dụng null-safe navigation xuyên suốt biểu thức phức hợp như `#person?.address?.city`. Biểu thức đó sẽ được đánh giá an toàn thành `null` nếu `#person` hoặc `#person?.address` được đánh giá thành `null`.

Ví dụ sau minh họa cách dùng toán tử "chọn phần tử đầu null-safe" (`?.^`) trên một collection kết hợp với truy cập property null-safe (`?.`) trong một biểu thức phức hợp. Nếu `members` là `null`, kết quả của toán tử "chọn phần tử đầu null-safe" (`members?.^[nationality == 'Serbian']`) được đánh giá thành `null`, và việc dùng thêm toán tử safe navigation (`?.name`) đảm bảo toàn bộ biểu thức phức hợp được đánh giá thành `null` thay vì ném exception.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
IEEE society = new IEEE();
StandardEvaluationContext context = new StandardEvaluationContext(society);
String expression = "members?.^[nationality == 'Serbian']?.name"; (1)

// evaluates to "Nikola Tesla"
String name = parser.parseExpression(expression)
		.getValue(context, String.class);

society.members = null;

// evaluates to null - does not throw a NullPointerException
name = parser.parseExpression(expression)
		.getValue(context, String.class);
```

1. Dùng toán tử "chọn phần tử đầu null-safe" và truy cập property null-safe trong biểu thức phức hợp.

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val society = IEEE()
val context = StandardEvaluationContext(society)
val expression = "members?.^[nationality == 'Serbian']?.name" (1)

// evaluates to "Nikola Tesla"
var name = parser.parseExpression(expression)
		.getValue(context, String::class.java)

society.members = null

// evaluates to null - does not throw a NullPointerException
name = parser.parseExpression(expression)
		.getValue(context, String::class.java)
```

1. Dùng toán tử "chọn phần tử đầu null-safe" và truy cập property null-safe trong biểu thức phức hợp.
