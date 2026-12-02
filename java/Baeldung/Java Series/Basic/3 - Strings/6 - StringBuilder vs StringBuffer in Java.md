# StringBuilder và StringBuffer trong Java

> Nguồn: [StringBuilder vs StringBuffer in Java – Baeldung](https://www.baeldung.com/java-string-builder-string-buffer) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

Trong bài viết ngắn này, chúng ta sẽ xem những điểm giống và khác nhau giữa **`StringBuilder`** và **`StringBuffer`** trong Java.

Nói đơn giản, `StringBuilder` được giới thiệu từ **Java 1.5** để thay thế cho `StringBuffer`.

> 📝 Ghi chú của người dịch: chính xác hơn, `StringBuilder` là **phương án thay thế khi không cần đồng bộ hóa**. `StringBuffer` **không bị deprecated** và vẫn được dùng (đặc biệt trong code cũ và một số API như `StringWriter.getBuffer()`).

## 2. Điểm giống nhau

Cả `StringBuilder` và `StringBuffer` đều tạo ra các đối tượng chứa một **dãy ký tự có thể thay đổi** (mutable). Hãy xem cách hoạt động, và so sánh với lớp `String` bất biến:

```java
String immutable = "abc";
immutable = immutable + "def";
```

Dù trông như ta đang sửa cùng một đối tượng bằng cách nối thêm `"def"`, thực ra ta đang **tạo một đối tượng mới**, vì các thể hiện của `String` không thể bị sửa đổi.

> 📝 Ghi chú của người dịch: đã chạy thử. Sau `s = s + "def"`, biến `s` trỏ sang đối tượng **mới**, còn đối tượng cũ vẫn là `"abc"` (`before == s` cho `false`). Xem thêm bài `13 - Why String Is Immutable in Java.md`.

Khi dùng `StringBuffer` hoặc `StringBuilder`, ta có thể dùng method **`append()`**:

```java
StringBuffer sb = new StringBuffer("abc");
sb.append("def");
```

Trong trường hợp này, **không có đối tượng mới nào** được tạo ra. Ta đã gọi method `append()` trên thể hiện `sb` và **sửa nội dung** của nó. `StringBuffer` và `StringBuilder` là các **đối tượng có thể thay đổi**.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: sau `append`, tham chiếu vẫn là **cùng một đối tượng**, và `append()` **trả về chính `this`**. Nhờ vậy có thể viết nối chuỗi kiểu **chaining**: `new StringBuilder().append("a").append(1).append('c')`.
> - "Không tạo đối tượng mới" là nói về đối tượng `StringBuilder`. **Bên trong**, nó giữ một mảng ký tự có **dung lượng** (capacity, mặc định **16**, đã kiểm tra). Khi đầy, nó tự cấp phát mảng lớn hơn và sao chép sang. Nếu biết trước kích thước, có thể truyền vào constructor (`new StringBuilder(1000)`) để tránh cấp phát lại nhiều lần.
> - Ngoài `append`, hai lớp này còn có `insert`, `delete`, `replace`, `reverse`, `setCharAt`… Cuối cùng gọi **`toString()`** để lấy ra một `String`.

## 3. Điểm khác nhau

`StringBuffer` được **đồng bộ hóa** (synchronized), do đó **an toàn đa luồng** (thread-safe). `StringBuilder` **tương thích với API** của `StringBuffer` nhưng **không đảm bảo đồng bộ hóa**.

Vì không phải là cài đặt thread-safe, `StringBuilder` **nhanh hơn**, và được khuyến nghị dùng ở những chỗ không cần an toàn đa luồng.

> 📝 Ghi chú của người dịch:
> - "Đồng bộ hóa" nghĩa là **mỗi method** của `StringBuffer` được khai báo `synchronized`: tại một thời điểm chỉ một luồng được gọi method trên cùng một đối tượng. Việc lấy và nhả khóa (lock) này có chi phí, dù nhỏ.
> - Nhưng thread-safe ở **từng method riêng lẻ** không có nghĩa là một **chuỗi thao tác** cũng an toàn. Ví dụ `if (sb.length() == 0) sb.append("x");` giữa hai lời gọi vẫn có thể bị luồng khác chen vào.
> - Trong thực tế, rất hiếm khi chia sẻ **một** bộ dựng chuỗi giữa nhiều luồng. Thường mỗi method tự tạo `StringBuilder` cục bộ của nó, nên **`StringBuilder` là lựa chọn mặc định**.

### 3.1. Hiệu năng

Với số lần lặp nhỏ, khác biệt hiệu năng **không đáng kể**. Hãy làm một micro-benchmark nhanh với **JMH** (Java Microbenchmark Harness):

```java
@State(Scope.Benchmark)
public static class MyState {
    int iterations = 1000;
    String initial = "abc";
    String suffix = "def";
}

@Benchmark
public StringBuffer benchmarkStringBuffer(MyState state) {
    StringBuffer stringBuffer = new StringBuffer(state.initial);
    for (int i = 0; i < state.iterations; i++) {
        stringBuffer.append(state.suffix);
    }
    return stringBuffer;
}

@Benchmark
public StringBuilder benchmarkStringBuilder(MyState state) {
    StringBuilder stringBuilder = new StringBuilder(state.initial);
    for (int i = 0; i < state.iterations; i++) {
        stringBuilder.append(state.suffix);
    }
    return stringBuilder;
}
```

Ta dùng chế độ mặc định **Throughput**, tức là số thao tác trên một đơn vị thời gian (**điểm càng cao càng tốt**). Kết quả:

```
Benchmark                                          Mode  Cnt      Score      Error  Units
StringBufferStringBuilder.benchmarkStringBuffer   thrpt  200  86169.834 ±  972.477  ops/s
StringBufferStringBuilder.benchmarkStringBuilder  thrpt  200  91076.952 ± 2818.028  ops/s
```

Nếu tăng số lần lặp từ 1 nghìn lên 1 triệu, ta được:

```
Benchmark                                          Mode  Cnt   Score   Error  Units
StringBufferStringBuilder.benchmarkStringBuffer   thrpt  200  77.178 ± 0.898  ops/s
StringBufferStringBuilder.benchmarkStringBuilder  thrpt  200  85.769 ± 1.966  ops/s
```

Tuy nhiên, hãy nhớ đây chỉ là **micro-benchmark**, có thể có hoặc không có tác động thực sự tới hiệu năng thực tế của một ứng dụng.

> 📝 Ghi chú của người dịch:
> - Số liệu trên là của bài gốc, người dịch **không chạy lại** (kết quả phụ thuộc phần cứng và phiên bản JVM). Theo số liệu này, `StringBuilder` nhanh hơn khoảng **5–11%**.
> - Các method benchmark **trả về** kết quả là có chủ đích: nếu không trả về, JIT có thể nhận ra kết quả không được dùng và **loại bỏ cả vòng lặp** (dead code elimination), khiến số đo vô nghĩa. Đây là lý do nên dùng JMH thay vì tự đo bằng `System.nanoTime()`.
> - Khác biệt **lớn thật sự** là giữa `StringBuilder`/`StringBuffer` và việc nối `String` bằng `+=` **trong vòng lặp**. Mỗi lần `+=` tạo một chuỗi mới và sao chép toàn bộ nội dung cũ, nên chi phí tăng theo **bình phương** số lần lặp. Ngoài vòng lặp, viết `a + b + c` là đủ, vì trình biên dịch đã tự tối ưu.

## 4. Kết luận

Nói đơn giản, `StringBuffer` là cài đặt **thread-safe**, do đó **chậm hơn** `StringBuilder`.

Trong chương trình **đơn luồng**, ta có thể dùng `StringBuilder`. Tuy vậy, mức tăng hiệu năng của `StringBuilder` so với `StringBuffer` có thể **quá nhỏ** để đáng thay thế ở mọi nơi. Luôn nên **đo đạc (profile)** ứng dụng và hiểu đặc tính hiệu năng lúc chạy của nó trước khi thay một cài đặt bằng cài đặt khác.

> 📝 Ghi chú của người dịch: tóm tắt chọn lớp nào:
>
> | Tình huống | Dùng |
> |---|---|
> | Chuỗi cố định, ít thay đổi | `String` |
> | Xây dựng chuỗi từng phần (vòng lặp, nhiều `append`) | `StringBuilder` |
> | Thật sự chia sẻ **một** bộ dựng chuỗi giữa nhiều luồng | `StringBuffer` |
> | Nối danh sách với dấu phân cách | `String.join(", ", list)` hoặc `Collectors.joining(", ")` |
