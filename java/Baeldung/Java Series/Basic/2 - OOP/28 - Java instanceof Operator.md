# Toán tử `instanceof` trong Java

> Nguồn: [Java instanceof Operator – Baeldung](https://www.baeldung.com/java-instanceof) (cập nhật lần cuối: 11/5/2024)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, ta sẽ tìm hiểu toán tử **`instanceof`** trong Java.

## 2. Toán tử `instanceof` là gì?

`instanceof` là một **toán tử hai ngôi** dùng để kiểm tra một object có thuộc một kiểu cho trước hay không. Kết quả là `true` hoặc `false`. Nó còn được gọi là **toán tử so sánh kiểu** (type comparison operator), vì nó so sánh instance với kiểu.

Trước khi ép kiểu (cast) một object chưa rõ kiểu, luôn nên kiểm tra bằng `instanceof`. Việc này giúp tránh `ClassCastException` lúc runtime.

Cú pháp cơ bản của toán tử `instanceof`:

```java
(object) instanceof (type)
```

Giờ hãy xem một ví dụ cơ bản. Trước hết, tạo class `Round`:

```java
public class Round {
    // implementation details
}
```

Tiếp theo, tạo class `Ring` kế thừa `Round`:

```java
public class Ring extends Round {
    // implementation details
}
```

Ta có thể dùng `instanceof` để kiểm tra một instance của `Ring` có thuộc kiểu `Round` không:

```java
@Test
void givenWhenInstanceIsCorrect_thenReturnTrue() {
    Ring ring = new Ring();
    assertTrue(ring instanceof Round);
}
```

> 📝 Ghi chú của người dịch: từ **Java 16**, `instanceof` có dạng **pattern matching** (JEP 394), vừa kiểm tra vừa ép kiểu trong một bước, nên không cần cast thủ công nữa:
> ```java
> if (obj instanceof Ring ring) {
>     // dùng ring luôn, không cần (Ring) obj
> }
> ```
> Xem thêm bài 24 (pattern matching cho `switch`).

## 3. Toán tử `instanceof` hoạt động thế nào?

Toán tử `instanceof` hoạt động theo nguyên tắc **quan hệ is-a** ("là một"). Quan hệ is-a dựa trên kế thừa class hoặc implement interface.

Để minh hoạ, ta tạo interface `Shape`:

```java
public interface Shape {
    // implementation details
}
```

Ta cũng tạo class `Circle`, vừa implement interface `Shape` vừa kế thừa class `Round`:

```java
public class Circle extends Round implements Shape {
    // implementation details
}
```

Kết quả `instanceof` là `true` nếu object là instance của kiểu đó:

```java
@Test
void givenWhenObjectIsInstanceOfType_thenReturnTrue() {
    Circle circle = new Circle();
    assertTrue(circle instanceof Circle);
}
```

Cũng là `true` nếu object là instance của một **subclass** của kiểu đó:

```java
@Test
void givenWhenInstanceIsOfSubtype_thenReturnTrue() {
    Circle circle = new Circle();
    assertTrue(circle instanceof Round);
}
```

Nếu kiểu là interface, kết quả là `true` nếu object implement interface đó:

```java
@Test
void givenWhenTypeIsInterface_thenReturnTrue() {
    Circle circle = new Circle();
    assertTrue(circle instanceof Shape);
}
```

Toán tử `instanceof` **không dùng được** nếu không có quan hệ nào giữa object đang được so sánh và kiểu mà nó được so với.

Ta tạo class mới `Triangle` implement `Shape`, nhưng không có quan hệ gì với `Circle`:

```java
public class Triangle implements Shape {
    // implementation details
}
```

Giờ nếu dùng `instanceof` để kiểm tra một `Circle` có phải instance của `Triangle` không:

```java
@Test
void givenWhenComparingClassInDiffHierarchy_thenCompilationError() {
    Circle circle = new Circle();
    assertFalse(circle instanceof Triangle);
}
```

Ta sẽ gặp lỗi biên dịch vì không có quan hệ gì giữa class `Circle` và `Triangle`:

```
java.lang.Error: Unresolved compilation problem:
Incompatible conditional operand types Circle and Triangle
```

> 📝 Ghi chú của người dịch:
> - Thông báo lỗi trên là của **compiler Eclipse (ECJ)**. Với `javac` (JDK 21), lỗi là: `error: incompatible types: Circle cannot be converted to Triangle` (đã chạy thử).
> - Quy tắc chính xác là: `x instanceof T` bị lỗi biên dịch nếu **phép ép kiểu `(T) x` bị lỗi biên dịch**, tức compiler chứng minh được không object nào có thể vừa là kiểu của `x` vừa là `T`. Hai **class** khác nhánh (`Circle`, `Triangle`) thì chắc chắn không thể, vì Java chỉ có đơn kế thừa class.
> - Nhưng với **interface** thì khác: `circle instanceof Other` (với `Other` là interface `Circle` không implement) **vẫn biên dịch** và trả `false` (đã chạy thử), vì một subclass nào đó của `Circle` có thể implement `Other`. Chỉ khi class là `final` thì compiler mới báo lỗi: `error: incompatible types: FC cannot be converted to Other` (đã chạy thử).

## 4. Dùng `instanceof` với kiểu `Object`

Trong Java, mọi class đều ngầm kế thừa class `Object`. Vì vậy, dùng toán tử `instanceof` với kiểu `Object` luôn cho kết quả `true`:

```java
@Test
void givenWhenTypeIsOfObjectType_thenReturnTrue() {
    Thread thread = new Thread();
    assertTrue(thread instanceof Object);
}
```

> 📝 Ghi chú của người dịch: "luôn `true`" chỉ đúng khi biến **khác `null`**. Nếu `thread` là `null` thì `thread instanceof Object` vẫn là `false` (xem mục 5).

## 5. Dùng toán tử `instanceof` khi object là `null`

Nếu dùng toán tử `instanceof` trên bất kỳ object nào là `null`, nó trả về `false`. Ta cũng không cần kiểm tra `null` khi dùng toán tử `instanceof`.

```java
@Test
void givenWhenInstanceValueIsNull_thenReturnFalse() {
    Circle circle = null;
    assertFalse(circle instanceof Round);
}
```

> 📝 Ghi chú của người dịch: đã chạy thử, `null instanceof Round` → `false`, không ném NPE. Đó là lý do cách viết `equals` chuẩn kiểu `if (!(o instanceof Money other)) return false;` tự xử lý luôn trường hợp `o == null` (xem bài 20).

## 6. `instanceof` và Generics

Kiểm tra instance và ép kiểu phụ thuộc vào việc xem thông tin kiểu lúc runtime. Vì vậy, ta không thể dùng `instanceof` với các kiểu generic đã bị **xoá kiểu** (type erasure).

Ví dụ, nếu ta biên dịch đoạn code sau:

```java
public static <T> void sort(List<T> collection) {
    if (collection instanceof List<String>) {
        // sort strings differently
    }

    // omitted
}
```

Ta sẽ gặp lỗi biên dịch này:

```
error: illegal generic type for instanceof
if (collection instanceof List<String>) {
                          ^
```

Nói chính xác về mặt kỹ thuật, trong Java ta chỉ được dùng `instanceof` với các kiểu **reified** (kiểu cụ thể hoá). Một kiểu là reified nếu thông tin kiểu của nó **có mặt lúc runtime**.

Các kiểu reified trong Java gồm:

- Kiểu primitive, như `int`
- Class và interface không generic, như `String` hay `Random`
- Kiểu generic mà mọi tham số kiểu đều là **wildcard không giới hạn**, như `Set<?>` hay `Map<?, ?>`
- **Raw type**, như `List` hay `HashMap`
- Mảng của các kiểu reified khác, như `String[]`, `List[]`, hay `Map<?, ?>[]`

Vì tham số kiểu generic không được reify, ta cũng không thể dùng chúng:

```java
public static <T> boolean isOfType(Object input) {
    return input instanceof T; // won't compile
}
```

Tuy nhiên, có thể kiểm tra với kiểu như `List<?>`:

```java
if (collection instanceof List<?>) {
    // do something
}
```

> 📝 Ghi chú của người dịch: phần này đã **lỗi thời một nửa** từ **Java 16**:
> - Thông báo `illegal generic type for instanceof` là của Java ≤ 15. Trên JDK 21, cùng đoạn code báo: `error: List<T> cannot be safely cast to List<String>`; còn `input instanceof T` báo `error: Object cannot be safely cast to T` (đã chạy thử).
> - Quy tắc mới (JEP 394): `x instanceof G<...>` được phép nếu phép ép kiểu từ kiểu của `x` sang `G<...>` là **an toàn (checked)**, tức compiler biết chắc tham số kiểu. Ví dụ `List<Integer> li; li instanceof ArrayList<Integer>` **biên dịch được** và trả `true` (đã chạy thử), vì đã biết `li` chứa `Integer` thì chỉ còn phải kiểm tra phần `ArrayList`.
> - `List<T>` sang `List<String>` vẫn bị cấm vì lúc runtime không ai biết `T` có phải `String` không. Danh sách "kiểu reified" ở trên vẫn đúng, nó chỉ không còn là điều kiện duy nhất.
> - "Kiểu primitive là reified" đúng về định nghĩa, nhưng tới JDK 21 vẫn không viết được `x instanceof int`. Primitive pattern chỉ có ở dạng preview từ Java 23 (xem bài 24).

## 7. Stream API: lọc kiểu bằng `instanceof` trước khi ép kiểu

Một tính năng tuyệt vời Java 8 mang lại là **Stream API**. Ta thường chuyển một collection kiểu A thành collection kiểu B bằng method `map()` của `Stream`.

Nếu việc chuyển đổi được thực hiện bằng ép kiểu, ta có thể muốn kiểm tra kiểu trước khi ép để tránh `ClassCastException`.

Hãy xem ví dụ. Giả sử ta có một `Stream` các instance `Round`:

```java
Stream<Round> roundStream = Stream.of(new Ring(), new Ring(), new Circle());
```

Như code trên cho thấy, `roundStream` chứa hai object `Ring` và một instance `Circle`.

Giờ, nếu chuyển `roundStream` thành list `Ring` mà không kiểm tra kiểu, `ClassCastException` sẽ xảy ra vì `Circle` không phải `Ring`:

```java
@Test
void givenWhenStream_whenCastWithoutInstanceOfChk_thenGetException() {
    Stream<Round> roundStream = Stream.of(new Ring(), new Ring(), new Circle());
    assertThrows(ClassCastException.class, () -> roundStream.map(it -> (Ring) it).collect(Collectors.toList()));
}
```

Tuy nhiên, nếu lọc các object `Ring` trước lời gọi `map()`, ta sẽ có list như mong đợi:

```java
@Test
void givenWhenStream_whenCastAfterInstanceOfChk_thenGetExpectedResult() {
    Stream<Round> roundStream = Stream.of(new Ring(), new Ring(), new Circle());
    List<Ring> ringList = roundStream.filter(it -> it instanceof Ring).map(it -> (Ring) it).collect(Collectors.toList());
    assertEquals(2, ringList.size());
}
```

> 📝 Ghi chú của người dịch: hai cách viết gọn hơn, đều đã chạy thử:
> - Dùng method reference của `Class`: `roundStream.filter(Ring.class::isInstance).map(Ring.class::cast).toList()` → 2 phần tử.
> - Java 16+, lọc và ép kiểu trong một bước với `mapMulti` + pattern matching:
>   ```java
>   roundStream.<Ring>mapMulti((x, sink) -> { if (x instanceof Ring r) sink.accept(r); }).toList();
>   ```
>
> `.toList()` (Java 16) trả về list không sửa được; dùng `Collectors.toList()` nếu cần list sửa được.

## 8. Kết luận

Trong bài viết ngắn này, ta đã tìm hiểu toán tử `instanceof` và cách dùng nó.

## Tóm tắt nhanh

| Trường hợp | Kết quả (JDK 21, đã chạy thử) |
|---|---|
| Object thuộc đúng kiểu, subclass, hoặc implement interface | `true` |
| `null instanceof X` | `false`, không ném NPE |
| Hai class khác nhánh (`Circle` vs `Triangle`) | Lỗi biên dịch `incompatible types` |
| Class không `final` vs interface nó không implement | Biên dịch được, trả `false` |
| Class `final` vs interface nó không implement | Lỗi biên dịch |
| `List<T> instanceof List<String>`, `o instanceof T` | Lỗi biên dịch `cannot be safely cast` |
| `List<Integer> instanceof ArrayList<Integer>` | Được từ Java 16 |
| `obj instanceof Ring r` | Pattern matching (Java 16): kiểm tra + ép kiểu một bước |
