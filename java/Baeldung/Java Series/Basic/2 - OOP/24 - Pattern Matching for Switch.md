# Pattern Matching cho `switch`

> Nguồn: [Pattern Matching for Switch – Baeldung](https://www.baeldung.com/java-switch-pattern-matching) (cập nhật lần cuối: 8/5/2025)

## 1. Tổng quan

Trước khi có pattern matching, các `case` trong `switch` chỉ hỗ trợ kiểm tra đơn giản: biểu thức selector phải khớp **chính xác một hằng số**. Bản Java SE 21 đưa **pattern matching cho biểu thức và câu lệnh `switch`** (JEP 441) thành tính năng chính thức. Pattern matching cho ta linh hoạt hơn khi định nghĩa điều kiện cho biểu thức selector và các `case`.

Ta có thể dùng **pattern** (ví dụ `Integer i`, `String s`) trong nhãn `case`. Hơn nữa, ta có thể dùng biểu thức selector thuộc **bất kỳ kiểu tham chiếu nào** (ví dụ `ArrayList`, `Stack`) bên cạnh các kiểu đã được hỗ trợ trước đó. Ngoài ra, ta có thể khớp **`null`** trong nhãn `case`. Ta có thể thêm mệnh đề **`when`** sau nhãn `case` để khớp có điều kiện. Khi dùng mệnh đề `when`, nó được gọi là **guarded pattern matching** (khớp mẫu có điều kiện bảo vệ).

Java SE 24 thêm hỗ trợ **pattern kiểu primitive** (ví dụ `int i`, `long l`) trong nhãn `case` dưới dạng tính năng ngôn ngữ Preview.

Trong bài này, ta sẽ xem cách dùng pattern matching trong `switch`. Ta cũng sẽ tìm hiểu một số điểm đặc thù, như phủ hết mọi giá trị, thứ tự subclass, và xử lý giá trị `null`.

## 2. Câu lệnh `switch`

Ta dùng `switch` trong Java như một câu lệnh điều khiển luồng để chuyển điều khiển tới một trong nhiều `case` định sẵn. Câu lệnh `switch` chọn nhãn `case` dựa trên giá trị của biểu thức selector.

Trong các phiên bản Java trước, biểu thức selector phải là số, chuỗi, hoặc hằng. Các nhãn `case` cũng chỉ chứa được hằng số:

```java
final String b = "B";
switch (args[0]) {
    case "A" -> System.out.println("Parameter is A");
    case b -> System.out.println("Parameter is b");
    default -> System.out.println("Parameter is unknown");
};
```

Trong ví dụ, nếu biến `b` không phải `final`, compiler sẽ báo lỗi **`constant expression required`**.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử với selector `"B"`: in `Parameter is b`. Biến local `final` được khởi tạo bằng literal là **hằng số lúc biên dịch** (compile-time constant), nên dùng được làm nhãn `case`.
> - Cú pháp mũi tên `case ... ->` không có ở "các phiên bản Java trước" như câu dẫn gợi ý; nó chỉ có từ **Java 14** (switch expression, JEP 361). Java cũ hơn phải viết `case "A": ...; break;`.
> - Dấu `;` sau dấu `}` đóng `switch` là thừa với câu lệnh `switch` (nó là một empty statement, vẫn biên dịch được). Chỉ **biểu thức** `switch` gán vào biến mới cần `;`.

## 3. Pattern Matching

Pattern matching nói chung lần đầu xuất hiện dưới dạng preview ở Java SE 14. **Type pattern** gồm một tên kiểu và một biến để gắn (bind) kết quả. Áp dụng type pattern vào toán tử `instanceof` giúp đơn giản hoá việc kiểm tra kiểu và ép kiểu. Hơn nữa, nó cho phép gộp cả hai vào một biểu thức:

```java
if (o instanceof String s) {
    System.out.printf("Object is a string %s", s);
} else if (o instanceof Number n) {
    System.out.printf("Object is a number %n", n);
}
```

Cải tiến ngôn ngữ có sẵn này giúp ta viết ít code hơn và dễ đọc hơn. Pattern matching cho `instanceof` trở thành tính năng chính thức ở Java SE 16.

> 📝 Ghi chú của người dịch: dòng thứ hai có **bug**: `%n` trong `printf` là ký tự **xuống dòng**, không phải chỗ để in giá trị. Mình chạy thử với `o = 42`, output là `Object is a number ` rồi xuống dòng, **không có số 42**. Phải viết `"Object is a number %s%n"`.

## 4. Pattern cho `switch`

Java SE 17 đưa pattern matching vào biểu thức và câu lệnh `switch`. Sau đó Java SE 18, 19 và 20 tinh chỉnh nó, và Java SE 21 biến nó thành tính năng chính thức.

### 4.1. Type Pattern

Hãy xem cách áp dụng type pattern và toán tử `instanceof` trong câu lệnh `switch`. Ví dụ, ta tạo một method chuyển các kiểu khác nhau sang `double` bằng `if-else`. Method sẽ trả về 0 nếu kiểu không được hỗ trợ:

```java
static double getDoubleUsingIf(Object o) {
    double result;
    if (o instanceof Integer) {
        result = ((Integer) o).doubleValue();
    } else if (o instanceof Float) {
        result = ((Float) o).doubleValue();
    } else if (o instanceof String) {
        result = Double.parseDouble(((String) o));
    } else {
        result = 0d;
    }
    return result;
}
```

Ta có thể giải cùng bài toán với ít code hơn bằng type pattern trong `switch`:

```java
static double getDoubleUsingSwitch(Object o) {
    return switch (o) {
        case Integer i -> i.doubleValue();
        case Float f -> f.doubleValue();
        case String s -> Double.parseDouble(s);
        default -> 0d;
    };
}
```

Ở các phiên bản Java trước, biểu thức selector chỉ giới hạn ở vài kiểu: các kiểu primitive số nguyên (trừ `long`), dạng boxed tương ứng, kiểu enum, và `String`. Tuy nhiên, với type pattern, biểu thức selector có thể thuộc bất kỳ kiểu tham chiếu nào, bên cạnh các kiểu đã hỗ trợ.

> 📝 Ghi chú của người dịch: đã chạy thử `getDoubleUsingSwitch` với `5`, `1.5f`, `"2.5"`, `3L` → `5.0 1.5 2.5 0.0`. `Long` không có `case` riêng nên rơi vào `default`.

### 4.2. Guarded Pattern

Type pattern giúp ta chuyển điều khiển dựa trên kiểu. Tuy nhiên, đôi khi ta cần kiểm tra thêm giá trị được truyền vào.

Ví dụ, ta có thể dùng câu lệnh `if` để kiểm tra độ dài của `String`:

```java
static double getDoubleValueUsingIf(Object o) {
    return switch (o) {
        case String s -> {
            if (s.length() > 0) {
                yield Double.parseDouble(s);
            } else {
                yield 0d;
            }
        }
        default -> 0d;
    };
}
```

Ta có thể giải cùng bài toán bằng **guarded pattern**. Nó kết hợp một pattern với mệnh đề `when`:

```java
static double getDoubleValueUsingGuardedPatterns(Object o) {
    return switch (o) {
        case String s when s.length() > 0 -> Double.parseDouble(s);
        default -> 0d;
    };
}
```

Guarded pattern giúp tránh các điều kiện `if` bổ sung trong `switch`. Thay vào đó, ta chuyển logic điều kiện lên nhãn `case`.

> 📝 Ghi chú của người dịch: chuỗi rỗng `""` được bảo vệ (trả `0.0`, đã chạy thử), nhưng chuỗi không phải số như `"abc"` vẫn ném **`NumberFormatException: For input string: "abc"`**. Guard chỉ lọc điều kiện bạn viết, không thay cho việc validate đầu vào. Ngoài ra, `!s.isEmpty()` hoặc `!s.isBlank()` (Java 11) đọc rõ ý hơn `s.length() > 0`.

### 4.3. Primitive Type Pattern

Ta có thể dùng pattern kiểu primitive trong nhãn `case` như một tính năng preview ở Java SE 24. Ví dụ, ta dùng primitive type pattern cùng guarded pattern:

```java
void primitiveTypePatternExample() {
    Random r = new Random();
    switch (r.nextInt()) {
        case 1 -> System.out.println("int is 1");
        case int i when i > 1 && i < 100 -> System.out.println("int is greater than 1 and less than 100");
        default -> System.out.println("int is greater or equal to 100");
    }
}
```

Ta có thể dùng biểu thức selector thuộc bất kỳ kiểu primitive nào, kể cả `long`, `float`, `double` và `boolean`, cũng như các kiểu boxed tương ứng.

> 📝 Ghi chú của người dịch:
> - **Thông báo của `default` sai.** `r.nextInt()` trả về **bất kỳ** `int` nào, kể cả số âm và `0`, nên `default` còn bắt cả các giá trị `<= 0`, chứ không chỉ "lớn hơn hoặc bằng 100". Đúng ra phải in "int ≤ 0 hoặc ≥ 100".
> - Tính năng này thực ra xuất hiện lần đầu dưới dạng preview ở **Java 23** (JEP 455), Java 24 là preview lần hai (JEP 488). Trên JDK 21, kể cả khi bật `--enable-preview`, `case int i` vẫn báo `error: unexpected type` (đã chạy thử). Phần chạy trên JDK 24+ mình chưa kiểm tra.

## 5. Các điểm đặc thù của `switch`

Giờ hãy xem một vài trường hợp cụ thể cần lưu ý khi dùng pattern matching trong `switch`.

### 5.1. Phủ hết mọi giá trị

Khi dùng pattern matching trong `switch`, compiler Java sẽ kiểm tra **độ phủ kiểu** (type coverage).

Xét ví dụ một `switch` nhận mọi object nhưng chỉ phủ trường hợp `String`:

```java
static double getDoubleUsingSwitch(Object o) {
    return switch (o) {
        case String s -> Double.parseDouble(s);
    };
}
```

Ví dụ này dẫn tới lỗi biên dịch sau:

```
[ERROR] Failed to execute goal ... Compilation failure
[ERROR] /D:/Projects/.../HandlingNullValuesUnitTest.java:[10,16] the switch expression does not cover all possible input values
```

Lý do là các nhãn `case` của `switch` phải phủ **mọi giá trị đầu vào có thể**, trong ví dụ này là mọi kiểu `Object`.

Thay vì một kiểu selector cụ thể, ta cũng có thể dùng nhãn `default`.

> 📝 Ghi chú của người dịch: đã chạy thử trên JDK 21, `javac` báo đúng `error: the switch expression does not cover all possible input values`. Với **sealed interface** (bài 25), nếu bạn liệt kê đủ mọi subclass được phép thì không cần `default`, và compiler sẽ báo lỗi khi bạn thêm subclass mới mà quên `case`. Đây là lợi ích lớn nhất của kiểm tra độ phủ.

### 5.2. Thứ tự subclass

Khi dùng subclass với pattern matching trong `switch`, **thứ tự các `case` có ý nghĩa**.

Xét ví dụ `case String` đứng sau `case CharSequence`:

```java
static double getDoubleUsingSwitch(Object o) {
    return switch (o) {
        case CharSequence c -> Double.parseDouble(c.toString());
        case String s -> Double.parseDouble(s);
        default -> 0d;
    };
}
```

Vì `String` là subclass của `CharSequence`, ví dụ này dẫn tới lỗi biên dịch:

```
[ERROR] Failed to execute goal ... Compilation failure
[ERROR] /D:/Projects/.../HandlingNullValuesUnitTest.java:[12,18] this case label is dominated by a preceding case label
```

Lý do là không thể nào luồng chạy tới `case` thứ hai, vì mọi object `String` truyền vào method đều đã được xử lý ở `case` đầu tiên.

> 📝 Ghi chú của người dịch: đã chạy thử, JDK 21 báo đúng `this case label is dominated by a preceding case label`. Nói chính xác thì `String` **implement** interface `CharSequence` (không phải "subclass" theo nghĩa `extends`), nhưng quy tắc "kiểu cụ thể đặt trước kiểu tổng quát" áp dụng như nhau.

### 5.3. Xử lý giá trị `null`

Ở các phiên bản Java trước, mỗi lần truyền `null` vào câu lệnh `switch` đều dẫn tới `NullPointerException`.

Tuy nhiên, với type pattern, giờ ta có thể kiểm tra `null` bằng một nhãn `case` riêng:

```java
static double getDoubleUsingSwitch(Object o) {
    return switch (o) {
        case String s -> Double.parseDouble(s);
        case null -> 0d;
        default -> 0d;
    };
}
```

Lưu ý rằng một biểu thức `switch` không thể có đồng thời `default` và một `case` **total type** (kiểu selector phủ mọi giá trị đầu vào có thể).

`switch` như vậy dẫn tới lỗi biên dịch sau:

```
[ERROR] Failed to execute goal ... Compilation failure
[ERROR] /D:/Projects/.../HandlingNullValuesUnitTest.java:[14,13] switch has both a total pattern and a default label
```

Cuối cùng, một câu lệnh `switch` dùng pattern matching **vẫn có thể ném `NullPointerException`**.

Tuy nhiên, nó chỉ ném khi khối `switch` **không có** nhãn `case` khớp `null`.

> 📝 Ghi chú của người dịch:
> - Thông báo lỗi trong bài là của bản **preview cũ**. Trên JDK 21 (bản chính thức), với `case Object x -> ...; default -> ...`, `javac` báo: `error: switch has both an unconditional pattern and a default label` (đã chạy thử). "Total pattern" đã được đổi tên thành **"unconditional pattern"**.
> - Hai nhãn `case null -> 0d; default -> 0d;` cho cùng kết quả có thể gộp lại thành **`case null, default -> 0d;`** (đã chạy thử, `null` trả về nhánh này).
> - Đã chạy thử: `switch` có pattern nhưng không có `case null`, khi truyền `null` vẫn ném **NPE**, dù có `default`. `default` **không** bắt `null`.

## 6. Kết luận

Trong bài này, ta đã tìm hiểu pattern matching cho biểu thức và câu lệnh `switch`, một tính năng mới ở Java SE 21. Ta thấy rằng khi dùng pattern trong nhãn `case`, việc chọn nhánh được quyết định bởi pattern matching thay vì phép so sánh bằng đơn giản. Ta cũng đã bàn về hỗ trợ pattern kiểu primitive ở Java SE 24.

Trong các ví dụ, ta đã xem cách áp dụng các loại pattern trong `switch`. Cuối cùng, ta đã xem một vài trường hợp đặc thù, gồm phủ hết mọi giá trị, thứ tự subclass, và xử lý giá trị `null`.

## Tóm tắt nhanh

| Cú pháp | Ý nghĩa | Lỗi/hành vi khi sai (JDK 21, đã chạy thử) |
|---|---|---|
| `case String s ->` | Type pattern: khớp kiểu và gán biến | |
| `case String s when cond ->` | Guarded pattern | Guard không thay cho validate (`"abc"` vẫn ném NFE) |
| Thiếu `default`/không phủ hết | Không biên dịch | `the switch expression does not cover all possible input values` |
| Kiểu tổng quát đặt trước kiểu cụ thể | Không biên dịch | `this case label is dominated by a preceding case label` |
| `case Object x` + `default` | Không biên dịch | `switch has both an unconditional pattern and a default label` |
| `case null` hoặc `case null, default` | Xử lý `null` | Không có `case null` → NPE (kể cả khi có `default`) |
| `case int i` (primitive pattern) | Preview từ Java 23 | JDK 21: `unexpected type` |
