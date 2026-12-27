# Property, mảng, List, Map và Indexer (Properties, Arrays, Lists, Maps, and Indexers)

> Nguồn: [Properties, Arrays, Lists, Maps, and Indexers](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref/properties-arrays.html) (Spring Framework 7.1.0)

Spring Expression Language hỗ trợ điều hướng trong đồ thị object và đánh chỉ số (indexing) vào nhiều loại cấu trúc khác nhau.

> **Ghi chú (Note)**
>
> Giá trị chỉ số dạng số bắt đầu từ 0, giống như khi truy cập phần tử thứ n của một mảng trong Java.

> **Mẹo (Tip)**
>
> Xem mục [Toán tử Safe Navigation](16%20-%20Safe%20Navigation%20Operator.md) để biết chi tiết về cách điều hướng trong đồ thị object và đánh chỉ số vào các cấu trúc bằng toán tử an toàn với null.

<a id="expressions-property-navigation"></a>
## Điều hướng property (Property Navigation)

Bạn có thể điều hướng các tham chiếu property trong một đồ thị object bằng dấu chấm để chỉ một giá trị property lồng nhau. Các instance của class `Inventor`, `pupin` và `tesla`, đã được điền dữ liệu liệt kê trong mục [Các class dùng trong ví dụ](../4%20-%20Classes%20Used%20in%20the%20Examples.md). Để đi xuống đồ thị object và lấy năm sinh của Tesla và thành phố nơi Pupin sinh ra, ta dùng các biểu thức sau:

**Java**

```java
// evaluates to 1856
int year = (Integer) parser.parseExpression("birthdate.year + 1900").getValue(context);

// evaluates to "Smiljan"
String city = (String) parser.parseExpression("placeOfBirth.city").getValue(context);
```

**Kotlin**

```kotlin
// evaluates to 1856
val year = parser.parseExpression("birthdate.year + 1900").getValue(context) as Int

// evaluates to "Smiljan"
val city = parser.parseExpression("placeOfBirth.city").getValue(context) as String
```

> **Ghi chú (Note)**
>
> Chữ cái đầu tiên của tên property không phân biệt hoa thường. Vì vậy, các biểu thức trong ví dụ trên có thể được viết lần lượt là `Birthdate.Year + 1900` và `PlaceOfBirth.City`. Ngoài ra, property có thể tùy chọn được truy cập qua lời gọi method — ví dụ, `getPlaceOfBirth().getCity()` thay vì `placeOfBirth.city`.

<a id="expressions-indexing-arrays-and-collections"></a>
## Đánh chỉ số vào mảng và collection (Indexing into Arrays and Collections)

Phần tử thứ n của một mảng hoặc collection (ví dụ, một `Set` hoặc `List`) có thể được lấy bằng ký hiệu ngoặc vuông, như ví dụ sau.

> **Ghi chú (Note)**
>
> Nếu collection được đánh chỉ số là một `java.util.List`, phần tử thứ n sẽ được truy cập trực tiếp qua `list.get(n)`.
>
> Với mọi kiểu `Collection` khác, phần tử thứ n sẽ được truy cập bằng cách duyệt collection qua `Iterator` của nó và trả về phần tử thứ n gặp được.

**Java**

```java
ExpressionParser parser = new SpelExpressionParser();
EvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

// Inventions Array

// evaluates to "Induction motor"
String invention = parser.parseExpression("inventions[3]").getValue(
		context, tesla, String.class);

// Members List

// evaluates to "Nikola Tesla"
String name = parser.parseExpression("members[0].name").getValue(
		context, ieee, String.class);

// List and Array Indexing

// evaluates to "Wireless communication"
String invention = parser.parseExpression("members[0].inventions[6]").getValue(
		context, ieee, String.class);
```

**Kotlin**

```kotlin
val parser = SpelExpressionParser()
val context = SimpleEvaluationContext.forReadOnlyDataBinding().build()

// Inventions Array

// evaluates to "Induction motor"
val invention = parser.parseExpression("inventions[3]").getValue(
		context, tesla, String::class.java)

// Members List

// evaluates to "Nikola Tesla"
val name = parser.parseExpression("members[0].name").getValue(
		context, ieee, String::class.java)

// List and Array Indexing

// evaluates to "Wireless communication"
val invention = parser.parseExpression("members[0].inventions[6]").getValue(
		context, ieee, String::class.java)
```

<a id="expressions-indexing-strings"></a>
## Đánh chỉ số vào chuỗi (Indexing into Strings)

Ký tự thứ n của một chuỗi có thể được lấy bằng cách chỉ định chỉ số trong ngoặc vuông, như minh họa trong ví dụ sau.

> **Ghi chú (Note)**
>
> Ký tự thứ n của một chuỗi sẽ được đánh giá thành một `java.lang.String`, không phải `java.lang.Character`.

**Java**

```java
// evaluates to "T" (8th letter of "Nikola Tesla")
String character = parser.parseExpression("members[0].name[7]")
		.getValue(societyContext, String.class);
```

**Kotlin**

```kotlin
// evaluates to "T" (8th letter of "Nikola Tesla")
val character = parser.parseExpression("members[0].name[7]")
		.getValue(societyContext, String::class.java)
```

<a id="expressions-indexing-maps"></a>
## Đánh chỉ số vào map (Indexing into Maps)

Nội dung của map được lấy bằng cách chỉ định giá trị key trong ngoặc vuông. Trong ví dụ sau, vì key của map `officers` là chuỗi, ta có thể chỉ định các string literal như `'president'`:

**Java**

```java
// Officer's Map

// evaluates to Inventor("Pupin")
Inventor pupin = parser.parseExpression("officers['president']")
		.getValue(societyContext, Inventor.class);

// evaluates to "Idvor"
String city = parser.parseExpression("officers['president'].placeOfBirth.city")
		.getValue(societyContext, String.class);

String countryExpression = "officers['advisors'][0].placeOfBirth.country";

// setting values
parser.parseExpression(countryExpression)
		.setValue(societyContext, "Croatia");

// evaluates to "Croatia"
String country = parser.parseExpression(countryExpression)
		.getValue(societyContext, String.class);
```

**Kotlin**

```kotlin
// Officer's Map

// evaluates to Inventor("Pupin")
val pupin = parser.parseExpression("officers['president']")
		.getValue(societyContext, Inventor::class.java)

// evaluates to "Idvor"
val city = parser.parseExpression("officers['president'].placeOfBirth.city")
		.getValue(societyContext, String::class.java)

val countryExpression = "officers['advisors'][0].placeOfBirth.country"

// setting values
parser.parseExpression(countryExpression)
		.setValue(societyContext, "Croatia")

// evaluates to "Croatia"
val country = parser.parseExpression(countryExpression)
		.getValue(societyContext, String::class.java)
```

<a id="expressions-indexing-objects"></a>
## Đánh chỉ số vào object (Indexing into Objects)

Một property của object có thể được lấy bằng cách chỉ định tên property trong ngoặc vuông. Điều này tương tự việc truy cập giá trị của map dựa trên key của nó. Ví dụ sau minh họa cách đánh chỉ số vào một object để lấy một property cụ thể.

**Java**

```java
// Create an inventor to use as the root context object.
Inventor tesla = new Inventor("Nikola Tesla");

// evaluates to "Nikola Tesla"
String name = parser.parseExpression("#root['name']")
		.getValue(context, tesla, String.class);
```

**Kotlin**

```kotlin
// Create an inventor to use as the root context object.
val tesla = Inventor("Nikola Tesla")

// evaluates to "Nikola Tesla"
val name = parser.parseExpression("#root['name']")
		.getValue(context, tesla, String::class.java)
```

<a id="expressions-indexing-custom"></a>
## Đánh chỉ số vào cấu trúc tùy chỉnh (Indexing into Custom Structures)

Kể từ Spring Framework 6.2, Spring Expression Language hỗ trợ đánh chỉ số vào các cấu trúc tùy chỉnh bằng cách cho phép lập trình viên implement và đăng ký một `IndexAccessor` với `EvaluationContext`. Nếu bạn muốn hỗ trợ [biên dịch](../1%20-%20Evaluation.md#expressions-spel-compilation) các biểu thức dựa vào một index accessor tùy chỉnh, index accessor đó phải implement SPI `CompilableIndexAccessor`.

Để hỗ trợ các trường hợp sử dụng phổ biến, Spring cung cấp sẵn một `ReflectiveIndexAccessor`, là một `IndexAccessor` linh hoạt dùng reflection để đọc từ và tùy chọn ghi vào một cấu trúc có chỉ số của object đích. Cấu trúc có chỉ số có thể được truy cập qua một read-method `public` (khi đọc) hoặc một write-method `public` (khi ghi). Mối quan hệ giữa read-method và write-method dựa trên một quy ước áp dụng được cho các implementation điển hình của cấu trúc có chỉ số.

> **Ghi chú (Note)**
>
> `ReflectiveIndexAccessor` cũng implement `CompilableIndexAccessor` để hỗ trợ [biên dịch](../1%20-%20Evaluation.md#expressions-spel-compilation) sang bytecode cho truy cập đọc. Tuy nhiên, lưu ý rằng read-method đã cấu hình phải gọi được qua một class `public` hoặc interface `public` thì việc biên dịch mới thành công.

Các đoạn code sau định nghĩa một enum `Color` và một kiểu `FruitMap` hoạt động giống map nhưng không implement interface `java.util.Map`. Vì vậy, nếu muốn đánh chỉ số vào một `FruitMap` trong biểu thức SpEL, bạn sẽ cần đăng ký một `IndexAccessor`.

```java
public enum Color {
	RED, ORANGE, YELLOW
}
```

```java
public class FruitMap {

	private final Map<Color, String> map = new HashMap<>();

	public FruitMap() {
		this.map.put(Color.RED, "cherry");
		this.map.put(Color.ORANGE, "orange");
		this.map.put(Color.YELLOW, "banana");
	}

	public String getFruit(Color color) {
		return this.map.get(color);
	}

	public void setFruit(Color color, String fruit) {
		this.map.put(color, fruit);
	}
}
```

Một `IndexAccessor` chỉ đọc cho `FruitMap` có thể được tạo bằng `new ReflectiveIndexAccessor(FruitMap.class, Color.class, "getFruit")`. Với accessor đó đã được đăng ký và một `FruitMap` được đăng ký làm biến tên `#fruitMap`, biểu thức SpEL `#fruitMap[T(example.Color).RED]` sẽ được đánh giá thành `"cherry"`.

Một `IndexAccessor` đọc-ghi cho `FruitMap` có thể được tạo bằng `new ReflectiveIndexAccessor(FruitMap.class, Color.class, "getFruit", "setFruit")`. Với accessor đó đã được đăng ký và một `FruitMap` được đăng ký làm biến tên `#fruitMap`, biểu thức SpEL `#fruitMap[T(example.Color).RED] = 'strawberry'` có thể được dùng để đổi ánh xạ trái cây cho màu đỏ từ `"cherry"` thành `"strawberry"`.

Ví dụ sau minh họa cách đăng ký một `ReflectiveIndexAccessor` để đánh chỉ số vào một `FruitMap`, rồi đánh chỉ số vào `FruitMap` trong một biểu thức SpEL.

**Java**

```java
// Create a ReflectiveIndexAccessor for FruitMap
IndexAccessor fruitMapAccessor = new ReflectiveIndexAccessor(
		FruitMap.class, Color.class, "getFruit", "setFruit");

// Register the IndexAccessor for FruitMap
context.addIndexAccessor(fruitMapAccessor);

// Register the fruitMap variable
context.setVariable("fruitMap", new FruitMap());

// evaluates to "cherry"
String fruit = parser.parseExpression("#fruitMap[T(example.Color).RED]")
		.getValue(context, String.class);
```

**Kotlin**

```kotlin
// Create a ReflectiveIndexAccessor for FruitMap
val fruitMapAccessor = ReflectiveIndexAccessor(
		FruitMap::class.java, Color::class.java, "getFruit", "setFruit")

// Register the IndexAccessor for FruitMap
context.addIndexAccessor(fruitMapAccessor)

// Register the fruitMap variable
context.setVariable("fruitMap", FruitMap())

// evaluates to "cherry"
val fruit = parser.parseExpression("#fruitMap[T(example.Color).RED]")
	.getValue(context, String::class.java)
```
