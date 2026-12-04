# Functional Interface trong Java

> Nguồn: [Functional Interfaces in Java – Baeldung](https://www.baeldung.com/java-8-functional-interfaces) (cập nhật lần cuối: 27/3/2025)

## 1. Giới thiệu

Bài này là hướng dẫn về các **functional interface** có trong Java 8, các trường hợp dùng phổ biến, và cách chúng được dùng trong thư viện chuẩn JDK.

## 2. Lambda trong Java 8

Java 8 mang đến một cải tiến cú pháp mạnh mẽ: **lambda expression**. Lambda là một **hàm ẩn danh** (anonymous function) mà ta có thể xử lý như một "công dân hạng nhất" của ngôn ngữ. Ví dụ, ta có thể truyền nó vào method hoặc trả nó về từ method.

Trước Java 8, ta thường phải tạo một class cho mỗi trường hợp cần đóng gói một mẩu chức năng duy nhất. Điều này kéo theo rất nhiều code rườm rà (boilerplate) chỉ để định nghĩa một thứ đóng vai trò như một hàm đơn giản.

Bài "Lambda Expressions and Functional Interfaces: Tips and Best Practices" mô tả chi tiết hơn về functional interface và best practice khi làm việc với lambda. Bài này tập trung vào một số functional interface cụ thể trong package `java.util.function`.

## 3. Functional Interface

Khuyến nghị rằng mọi functional interface nên có annotation **`@FunctionalInterface`**. Nó vừa nói rõ mục đích của interface, vừa cho phép compiler báo lỗi nếu interface được đánh dấu không thoả điều kiện.

Bất kỳ interface nào có **SAM (Single Abstract Method – đúng một method abstract)** đều là functional interface, và implementation của nó có thể được viết bằng lambda expression.

Lưu ý: default method của Java 8 **không phải abstract** nên không được tính; một functional interface vẫn có thể có nhiều default method. Ta có thể thấy điều này khi xem tài liệu của `Function`.

> 📝 Ghi chú của người dịch:
> - Khi gắn `@FunctionalInterface` lên interface có 2 method abstract, compiler (JDK 21) báo đúng như bài nói:
>   ```
>   error: Unexpected @FunctionalInterface annotation
>     Bad is not a functional interface
>       multiple non-overriding abstract methods found in interface Bad
>   ```
> - Ngoài default method, **static method** và các method abstract **trùng chữ ký với method public của `Object`** (như `equals`, `toString`) cũng không được tính. Đó là lý do `Comparator` khai báo cả `compare` lẫn `equals` mà vẫn là functional interface (`Comparator.class.isAnnotationPresent(FunctionalInterface.class)` → `true`).
> - Annotation là **không bắt buộc**: interface có đúng một method abstract vẫn dùng được với lambda dù không gắn annotation. Annotation chỉ giúp compiler bảo vệ bạn khỏi việc vô tình thêm method abstract thứ hai.

## 4. Function

Trường hợp đơn giản và tổng quát nhất của lambda là một functional interface có method nhận một giá trị và trả về một giá trị khác. Hàm một tham số này được biểu diễn bằng interface **`Function`**, được tham số hoá bởi kiểu của đối số và kiểu giá trị trả về:

```java
public interface Function<T, R> { … }
```

Một chỗ thư viện chuẩn dùng `Function` là method `Map.computeIfAbsent`. Method này trả về giá trị trong map theo key, nhưng sẽ tính giá trị nếu key chưa có trong map. Để tính giá trị, nó dùng implementation `Function` được truyền vào:

```java
Map<String, Integer> nameMap = new HashMap<>();
Integer value = nameMap.computeIfAbsent("John", s -> s.length());
```

Trong trường hợp này, ta tính giá trị bằng cách áp dụng hàm lên key, đưa giá trị vào map, đồng thời trả nó về từ lời gọi method. Ta có thể thay lambda bằng **method reference** khớp với kiểu đối số và kiểu trả về.

Hãy nhớ rằng object mà ta gọi method trên đó thực chất là **đối số đầu tiên ngầm định** của method. Điều này cho phép ta gán method reference tới instance method `length` vào interface `Function`:

```java
Integer value = nameMap.computeIfAbsent("John", String::length);
```

Interface `Function` còn có default method **`compose`** cho phép kết hợp nhiều hàm thành một và chạy chúng tuần tự:

```java
Function<Integer, String> intToString = Object::toString;
Function<String, String> quote = s -> "'" + s + "'";

Function<Integer, String> quoteIntToString = quote.compose(intToString);

assertEquals("'5'", quoteIntToString.apply(5));
```

Hàm `quoteIntToString` là sự kết hợp: hàm `quote` được áp dụng lên kết quả của hàm `intToString`.

> 📝 Ghi chú của người dịch: `f.compose(g)` nghĩa là **chạy `g` trước rồi mới tới `f`** (giống ký hiệu toán học f∘g). Nếu thấy đọc ngược, dùng `andThen` theo đúng thứ tự chạy: `intToString.andThen(quote)` cho cùng kết quả `'5'` (đã chạy thử, cả hai đều in `'5'`).

## 5. Function chuyên biệt cho kiểu nguyên thuỷ

Vì kiểu nguyên thuỷ (primitive) không thể làm đối số kiểu generic, có các phiên bản của `Function` cho những kiểu primitive hay dùng nhất là `double`, `int`, `long`, và các tổ hợp của chúng ở đối số và kiểu trả về:

- `IntFunction`, `LongFunction`, `DoubleFunction`: đối số có kiểu xác định, kiểu trả về được tham số hoá
- `ToIntFunction`, `ToLongFunction`, `ToDoubleFunction`: kiểu trả về xác định, đối số được tham số hoá
- `DoubleToIntFunction`, `DoubleToLongFunction`, `IntToDoubleFunction`, `IntToLongFunction`, `LongToIntFunction`, `LongToDoubleFunction`: cả đối số lẫn kiểu trả về đều là primitive, đúng như tên gọi

Ví dụ, không có sẵn functional interface cho hàm nhận `short` và trả về `byte`, nhưng không gì ngăn ta tự viết:

```java
@FunctionalInterface
public interface ShortToByteFunction {

    byte applyAsByte(short s);

}
```

Giờ ta có thể viết method biến đổi mảng `short` thành mảng `byte` theo quy tắc định nghĩa bởi `ShortToByteFunction`:

```java
public byte[] transformArray(short[] array, ShortToByteFunction function) {
    byte[] transformedArray = new byte[array.length];
    for (int i = 0; i < array.length; i++) {
        transformedArray[i] = function.applyAsByte(array[i]);
    }
    return transformedArray;
}
```

Cách dùng nó để biến mảng `short` thành mảng `byte` nhân đôi:

```java
short[] array = {(short) 1, (short) 2, (short) 3};
byte[] transformedArray = transformArray(array, s -> (byte) (s * 2));

byte[] expectedArray = {(byte) 2, (byte) 4, (byte) 6};
assertArrayEquals(expectedArray, transformedArray);
```

> 📝 Ghi chú của người dịch: lý do có các interface primitive là để **tránh autoboxing**. `Function<Integer, Integer>` buộc mỗi lần gọi phải bọc/mở `int` ↔ `Integer`, tạo object rác; `IntUnaryOperator` làm việc thẳng với `int`.

## 6. Function hai tham số

Để định nghĩa lambda có hai đối số, ta dùng các interface có chữ **"Bi"** trong tên: `BiFunction`, `ToDoubleBiFunction`, `ToIntBiFunction`, và `ToLongBiFunction`.

`BiFunction` có cả hai đối số và kiểu trả về đều generic, còn `ToDoubleBiFunction` và các interface còn lại cho phép trả về giá trị primitive.

Một ví dụ điển hình dùng interface này trong API chuẩn là method `Map.replaceAll`, cho phép thay mọi giá trị trong map bằng một giá trị được tính toán.

Hãy dùng một implementation `BiFunction` nhận key và giá trị cũ để tính lương mới và trả về:

```java
Map<String, Integer> salaries = new HashMap<>();
salaries.put("John", 40000);
salaries.put("Freddy", 30000);
salaries.put("Samuel", 50000);

salaries.replaceAll((name, oldValue) ->
  name.equals("Freddy") ? oldValue : oldValue + 10000);
```

## 7. Supplier

Functional interface **`Supplier`** là một dạng chuyên biệt khác của `Function`, **không nhận đối số nào**. Ta thường dùng nó để **sinh giá trị một cách lười (lazy)**. Ví dụ, định nghĩa hàm bình phương một giá trị `double`. Hàm này không nhận trực tiếp giá trị, mà nhận một `Supplier` của giá trị đó:

```java
public double squareLazy(Supplier<Double> lazyValue) {
    return Math.pow(lazyValue.get(), 2);
}
```

Điều này cho phép ta sinh đối số một cách lười khi gọi hàm, thông qua implementation `Supplier`. Nó hữu ích khi việc sinh đối số tốn nhiều thời gian. Ta mô phỏng điều đó bằng method `sleepUninterruptibly` của Guava:

```java
Supplier<Double> lazyValue = () -> {
    Uninterruptibles.sleepUninterruptibly(1000, TimeUnit.MILLISECONDS);
    return 9d;
};

Double valueSquared = squareLazy(lazyValue);
```

> 📝 Ghi chú của người dịch:
> - "Chuyên biệt của `Function`" chỉ là cách nói về **khái niệm**. Về mặt kiểu, `Supplier`, `Consumer`, `Predicate`… **không kế thừa** `Function` (`Function.class.isAssignableFrom(Supplier.class)` → `false`). Bạn không thể truyền một `Supplier` vào chỗ cần `Function`.
> - Ví dụ `squareLazy` ở trên gọi `get()` **ngay lập tức** nên thực ra không lười gì cả, vẫn chờ 1 giây. Lợi ích của `Supplier` chỉ xuất hiện khi hàm nhận nó **có thể không gọi `get()`**, ví dụ `Optional.orElseGet(supplier)` hay `logger.debug(() -> ...)` (xem bài 18 về `orElse` vs `orElseGet`).
> - Nếu không muốn thêm Guava, thay bằng `Thread.sleep(1000)` (nhưng phải xử lý `InterruptedException` vì `Supplier.get()` không khai báo checked exception).

Một trường hợp dùng khác của `Supplier` là định nghĩa logic sinh dãy số. Để minh hoạ, ta dùng method static `Stream.generate` để tạo `Stream` các số Fibonacci:

```java
int[] fibs = {0, 1};
Stream<Integer> fibonacci = Stream.generate(() -> {
    int result = fibs[1];
    int fib3 = fibs[0] + fibs[1];
    fibs[0] = fibs[1];
    fibs[1] = fib3;
    return result;
});
```

Hàm truyền vào `Stream.generate` implement functional interface `Supplier`. Lưu ý rằng để hữu ích như một bộ sinh, `Supplier` thường cần một kiểu **trạng thái bên ngoài** nào đó. Ở đây, trạng thái gồm hai số Fibonacci cuối cùng.

Để giữ trạng thái này, ta dùng **mảng** thay vì hai biến riêng, vì mọi biến bên ngoài được dùng trong lambda phải là **effectively final** (biến không bị gán lại; nội dung mảng thì vẫn sửa được).

Các dạng chuyên biệt khác của `Supplier` gồm `BooleanSupplier`, `DoubleSupplier`, `LongSupplier` và `IntSupplier`, có kiểu trả về là primitive tương ứng.

> 📝 Ghi chú của người dịch:
> - `Stream.generate` tạo stream **vô hạn**; đoạn code trên chưa làm gì cả vì chưa có thao tác kết thúc. Muốn lấy kết quả phải thêm `limit`: `fibonacci.limit(10).toList()` → `[1, 1, 2, 3, 5, 8, 13, 21, 34, 55]` (đã chạy thử, lưu ý dãy **bắt đầu từ 1**, không phải 0).
> - Supplier có trạng thái như thế này **không an toàn với parallel stream**. Cách sạch hơn, không cần mảng: `Stream.iterate(new int[]{0, 1}, f -> new int[]{f[1], f[0] + f[1]}).map(f -> f[0])`.

## 8. Consumer

Ngược với `Supplier`, **`Consumer`** nhận một đối số generic và **không trả về gì**. Nó là hàm biểu diễn **side effect** (tác dụng phụ).

Ví dụ, chào từng người trong danh sách tên bằng cách in lời chào ra console. Lambda truyền vào `List.forEach` implement functional interface `Consumer`:

```java
List<String> names = Arrays.asList("John", "Freddy", "Samuel");
names.forEach(name -> System.out.println("Hello, " + name));
```

Cũng có các phiên bản chuyên biệt của `Consumer` là `DoubleConsumer`, `IntConsumer` và `LongConsumer`, nhận giá trị primitive làm đối số. Thú vị hơn là interface **`BiConsumer`**. Một trường hợp dùng của nó là duyệt qua các entry của map:

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("John", 25);
ages.put("Freddy", 24);
ages.put("Samuel", 30);

ages.forEach((name, age) -> System.out.println(name + " is " + age + " years old"));
```

Một nhóm phiên bản chuyên biệt khác của `BiConsumer` gồm `ObjDoubleConsumer`, `ObjIntConsumer` và `ObjLongConsumer`, nhận hai đối số: một generic, một primitive.

> 📝 Ghi chú của người dịch: `HashMap` **không đảm bảo thứ tự**, nên thứ tự các dòng in ra từ `ages.forEach` có thể khác thứ tự `put`. Cần giữ thứ tự chèn thì dùng `LinkedHashMap`.

## 9. Predicate

Trong logic toán học, **predicate** (vị từ) là hàm nhận một giá trị và trả về giá trị boolean.

Functional interface **`Predicate`** là dạng chuyên biệt của `Function`, nhận một giá trị generic và trả về `boolean`. Trường hợp dùng điển hình của lambda `Predicate` là lọc một tập giá trị:

```java
List<String> names = Arrays.asList("Angela", "Aaron", "Bob", "Claire", "David");

List<String> namesWithA = names.stream()
  .filter(name -> name.startsWith("A"))
  .collect(Collectors.toList());
```

Trong code trên, ta lọc list bằng Stream API và chỉ giữ những tên bắt đầu bằng chữ "A". Implementation `Predicate` đóng gói logic lọc.

Như mọi ví dụ trước, cũng có các phiên bản `IntPredicate`, `DoublePredicate` và `LongPredicate` nhận giá trị primitive.

> 📝 Ghi chú của người dịch: `Predicate` có các default method `and`, `or`, `negate` để ghép điều kiện, và từ Java 11 có `Predicate.not(...)`, rất tiện với method reference: `filter(Predicate.not(String::isBlank))`. Từ Java 16 có thể viết gọn `.toList()` thay cho `.collect(Collectors.toList())` (kết quả là list không sửa được).

## 10. Operator

Các interface **Operator** là trường hợp đặc biệt của hàm **nhận và trả về cùng một kiểu**. Interface **`UnaryOperator`** nhận một đối số. Một trường hợp dùng trong Collections API là thay mọi giá trị trong list bằng giá trị tính được cùng kiểu:

```java
List<String> names = Arrays.asList("bob", "josh", "megan");

names.replaceAll(name -> name.toUpperCase());
```

Hàm `List.replaceAll` trả về `void` vì nó thay giá trị tại chỗ. Để phù hợp, lambda dùng để biến đổi giá trị của list phải trả về cùng kiểu với kiểu nó nhận. Đó là lý do `UnaryOperator` hữu ích ở đây.

Tất nhiên, thay vì `name -> name.toUpperCase()`, ta có thể dùng method reference:

```java
names.replaceAll(String::toUpperCase);
```

> 📝 Ghi chú của người dịch: ví dụ chạy được (`[BOB, JOSH, MEGAN]`) vì `Arrays.asList` trả về list **cố định kích thước nhưng cho phép `set`**. Nếu đổi sang `List.of("bob", ...)` thì `replaceAll` ném **`UnsupportedOperationException`** (đã chạy thử), vì `List.of` hoàn toàn bất biến.

Một trong những trường hợp dùng thú vị nhất của **`BinaryOperator`** là phép **reduce** (gộp). Giả sử ta muốn gộp một tập số nguyên thành tổng. Với Stream API, ta có thể dùng collector, nhưng cách tổng quát hơn là dùng method `reduce`:

```java
List<Integer> values = Arrays.asList(3, 5, 8, 9, 12);

int sum = values.stream()
  .reduce(0, (i1, i2) -> i1 + i2);
```

Method `reduce` nhận giá trị khởi tạo của accumulator và một hàm `BinaryOperator`. Đối số của hàm này là một cặp giá trị cùng kiểu; bản thân hàm chứa logic gộp chúng thành một giá trị cùng kiểu. Hàm truyền vào phải có **tính kết hợp** (associative), nghĩa là thứ tự gộp không ảnh hưởng kết quả, tức điều kiện sau phải đúng:

```java
op.apply(a, op.apply(b, c)) == op.apply(op.apply(a, b), c)
```

Tính kết hợp của hàm `BinaryOperator` cho phép ta dễ dàng **song song hoá** quá trình reduce.

Tất nhiên, cũng có các dạng chuyên biệt của `UnaryOperator` và `BinaryOperator` cho giá trị primitive, gồm `DoubleUnaryOperator`, `IntUnaryOperator`, `LongUnaryOperator`, `DoubleBinaryOperator`, `IntBinaryOperator`, và `LongBinaryOperator`.

> 📝 Ghi chú của người dịch:
> - Công thức trên dùng `==` chỉ mang tính toán học. Với `BinaryOperator<Integer>` thật, `==` so sánh **tham chiếu**: với a = b = c = 100, hai vế đều bằng 300 nhưng `==` cho **`false`**, còn `equals` cho `true` (đã chạy thử; xem bài 19 về Integer cache −128..127).
> - "Thứ tự không ảnh hưởng" ở đây là **cách nhóm** (kết hợp), không phải **đổi chỗ** (giao hoán). Phép trừ không có tính kết hợp nên cho kết quả sai khi chạy song song: `List.of(1,2,3,4).stream().reduce(0, (a,b)->a-b)` = **−10**, còn `parallelStream()` cho **0** (đã chạy thử).
> - Tính tổng thì ngắn nhất là `values.stream().mapToInt(Integer::intValue).sum()` hoặc `reduce(0, Integer::sum)`.

## 11. Functional interface "đời cũ"

Không phải mọi functional interface đều xuất hiện từ Java 8. Nhiều interface từ các phiên bản Java trước thoả các ràng buộc của functional interface, và ta có thể dùng chúng làm lambda. Ví dụ nổi bật là `Runnable` và `Callable`, được dùng trong các API concurrency. Từ Java 8, các interface này cũng được đánh dấu `@FunctionalInterface`. Điều này giúp đơn giản hoá đáng kể code concurrency:

```java
Thread thread = new Thread(() -> System.out.println("Hello From Another Thread"));
thread.start();
```

> 📝 Ghi chú của người dịch: đã kiểm tra trên JDK 21, `Callable` và `Comparator` đều có `@FunctionalInterface`. Các interface đời cũ khác dùng được với lambda: `Comparator`, `FileFilter`, `ActionListener`…

## 12. Kết luận

Trong bài này, ta đã xem xét các functional interface khác nhau có trong API Java 8 mà ta có thể dùng như lambda expression.

## Tóm tắt nhanh

| Interface | Nhận | Trả về | Ví dụ trong JDK |
|---|---|---|---|
| `Function<T,R>` | `T` | `R` | `Map.computeIfAbsent` |
| `BiFunction<T,U,R>` | `T, U` | `R` | `Map.replaceAll` |
| `Supplier<T>` | (không) | `T` | `Stream.generate`, `Optional.orElseGet` |
| `Consumer<T>` / `BiConsumer<T,U>` | `T` / `T, U` | `void` | `List.forEach` / `Map.forEach` |
| `Predicate<T>` | `T` | `boolean` | `Stream.filter` |
| `UnaryOperator<T>` | `T` | `T` | `List.replaceAll` |
| `BinaryOperator<T>` | `T, T` | `T` | `Stream.reduce` |
| `Runnable` / `Callable<V>` | (không) | `void` / `V` | `Thread`, `ExecutorService` |

Cần nhớ: interface primitive (`IntFunction`, `ToIntFunction`…) để tránh autoboxing; `compose` chạy hàm bên trong trước, `andThen` chạy theo đúng thứ tự viết; hàm truyền cho `reduce` phải có tính kết hợp.
