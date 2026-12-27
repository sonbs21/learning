# Varargs trong Java

> Nguồn: [Varargs in Java – Baeldung](https://www.baeldung.com/java-varargs) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

**Varargs** (variable arguments – đối số thay đổi) được giới thiệu từ **Java 5**. Đây là cách viết tắt cho các method nhận **số lượng tham số tùy ý** của **cùng một kiểu**.

Trong bài này, chúng ta sẽ xem cách dùng tính năng cốt lõi này của Java.

## 2. Trước khi có Varargs

Trước Java 5, mỗi khi muốn truyền số lượng đối số tùy ý, ta phải đưa tất cả đối số vào **một mảng**, hoặc viết **N method** (mỗi method cho thêm một tham số):

```java
public String format() { ... }

public String format(String value) { ... }

public String format(String val1, String val2) { ... }
```

## 3. Sử dụng Varargs

Varargs giúp ta tránh viết code lặp đi lặp lại (boilerplate) bằng một cú pháp mới, tự động xử lý số lượng tham số tùy ý. **Bên dưới, Java dùng một mảng.**

Ta khai báo varargs bằng một kiểu thông thường, theo sau là **dấu ba chấm** (`...`):

```java
public String formatWithVarArgs(String... values) {
    // ...
}
```

Giờ ta có thể gọi method với số lượng đối số tùy ý, ví dụ:

```java
formatWithVarArgs();

formatWithVarArgs("a", "b", "c", "d");
```

Như đã nói, varargs **chính là mảng**, nên ta làm việc với chúng giống hệt như với một mảng bình thường.

> 📝 Ghi chú của người dịch: bên trong method, `values` có kiểu `String[]`. Với hai lời gọi trên, `values.length` lần lượt là `0` và `4` (đã chạy thử). Gọi không có đối số thì `values` là **mảng rỗng**, không phải `null`. Ta cũng có thể truyền thẳng một mảng: `formatWithVarArgs(new String[]{"a", "b"})`.

## 4. Quy tắc

Varargs dùng rất đơn giản, nhưng có vài quy tắc cần nhớ:

- Mỗi method chỉ được có **một** tham số varargs
- Tham số varargs phải là **tham số cuối cùng**

> 📝 Ghi chú của người dịch: ví dụ hợp lệ: `void log(String level, Object... args)`. Không hợp lệ: `void log(Object... args, String level)` (varargs không đứng cuối), hoặc `void f(int... a, String... b)` (hai varargs).

## 5. Heap Pollution (Ô nhiễm heap)

Dùng varargs có thể dẫn tới hiện tượng gọi là **Heap Pollution**. Đây là tình huống một biến có kiểu generic (ví dụ `List<String>`) lại trỏ tới đối tượng **không đúng kiểu đó**. Để hiểu rõ hơn, xem method varargs sau:

```java
static String firstOfFirst(List<String>... strings) {
    List<Integer> ints = Collections.singletonList(42);
    Object[] objects = strings;
    objects[0] = ints; // Heap pollution

    return strings[0].get(0); // ClassCastException
}
```

Nếu gọi method "kỳ lạ" này trong một test:

```java
String one = firstOfFirst(Arrays.asList("one", "two"), Collections.emptyList());

assertEquals("one", one);
```

Ta sẽ gặp `ClassCastException`, **dù không hề ép kiểu tường minh** ở đâu cả:

```
java.lang.ClassCastException: class java.lang.Integer cannot be cast to class java.lang.String
```

### 5.1. Dùng an toàn

Mỗi lần dùng varargs, trình biên dịch Java tạo một **mảng** để chứa các tham số được truyền vào. Trong trường hợp này, trình biên dịch tạo một mảng có **phần tử kiểu generic** để chứa các đối số.

Khi dùng varargs với kiểu generic, vì có nguy cơ xảy ra **exception nghiêm trọng lúc runtime**, trình biên dịch Java cảnh báo về việc dùng varargs có thể không an toàn:

```
warning: [varargs] Possible heap pollution from parameterized vararg type T
```

> 📝 Ghi chú của người dịch: trên JDK 21, cảnh báo thực tế mang nhãn **`[unchecked]`**, không phải `[varargs]` (đã chạy `javac -Xlint:all`):
>
> ```
> warning: [unchecked] Possible heap pollution from parameterized vararg type List<String>
> warning: [unchecked] Possible heap pollution from parameterized vararg type T
> ```

Việc dùng varargs là an toàn **khi và chỉ khi**:

- Ta **không lưu thứ gì** vào mảng được tạo ngầm. Trong ví dụ trên, ta đã lưu một `List<Integer>` vào mảng đó.
- Ta **không để tham chiếu tới mảng được sinh ra "thoát" ra ngoài** method (sẽ nói thêm bên dưới).

Nếu chắc chắn method dùng varargs một cách an toàn, ta có thể dùng annotation **`@SafeVarargs`** để tắt cảnh báo.

> 📝 Ghi chú của người dịch: `@SafeVarargs` chỉ đặt được trên **constructor** và các method **không thể override**: `static`, `final`, hoặc `private` (`private` được hỗ trợ từ Java 9). Đặt nó trên method thường (có thể override) sẽ bị lỗi biên dịch.

Nói đơn giản, dùng varargs là an toàn nếu ta chỉ dùng chúng để **chuyển một số lượng đối số thay đổi từ caller vào method**, và **không làm gì thêm**!

### 5.2. Tham chiếu varargs bị "thoát" ra ngoài

Xem một cách dùng varargs không an toàn khác:

```java
static <T> T[] toArray(T... arguments) {
    return arguments;
}
```

Thoạt nhìn, method `toArray` có vẻ hoàn toàn vô hại. Tuy nhiên, vì nó để **mảng varargs thoát ra cho caller**, nó vi phạm quy tắc thứ hai của varargs an toàn.

Để thấy method này nguy hiểm thế nào, hãy dùng nó trong một method khác:

```java
static <T> T[] returnAsIs(T a, T b) {
    return toArray(a, b);
}
```

Rồi gọi method này:

```java
String[] args = returnAsIs("One", "Two");
```

Ta lại gặp `ClassCastException`. Đây là những gì xảy ra khi gọi `returnAsIs`:

- Để truyền `a` và `b` vào method `toArray`, Java cần tạo một mảng.
- Vì `Object[]` chứa được phần tử mọi kiểu, trình biên dịch tạo một mảng `Object[]`. (Bên trong `returnAsIs`, kiểu `T` đã bị **xóa kiểu** (type erasure) thành `Object`, nên trình biên dịch không biết `T` là `String`.)
- Method `toArray` trả mảng `Object[]` đó về cho caller.
- Vì nơi gọi mong đợi một `String[]`, trình biên dịch cố **ép kiểu** `Object[]` sang `String[]`, và đó là nguyên nhân gây ra `ClassCastException`.

> 📝 Ghi chú của người dịch: thông báo lỗi thực tế (đã chạy trên JDK 21):
>
> ```
> java.lang.ClassCastException: class [Ljava.lang.Object; cannot be cast to class [Ljava.lang.String;
> ```
>
> (`[Ljava.lang.Object;` là tên nội bộ của JVM cho kiểu `Object[]`.)

Để tìm hiểu sâu hơn về heap pollution, rất nên đọc **Item 32** trong cuốn *Effective Java* của Joshua Bloch.

## 6. Kết luận

Varargs giúp loại bỏ được rất nhiều code lặp lại (boilerplate) trong Java.

Và nhờ cơ chế **tự động chuyển đổi ngầm sang và từ mảng**, chúng góp phần giúp code dễ thích ứng với thay đổi trong tương lai.

> 📝 Ghi chú của người dịch: bài gốc dùng từ "autoboxing" cho việc này, nhưng **autoboxing** trong Java là thuật ngữ chỉ việc chuyển kiểu nguyên thủy ↔ lớp bọc (`int` ↔ `Integer`). Với varargs, trình biên dịch chỉ **tự gom các đối số vào một mảng**, không liên quan tới autoboxing.
