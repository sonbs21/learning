# Lệnh switch trong Java

> Nguồn: [Java Switch Statement – Baeldung](https://www.baeldung.com/java-switch) (cập nhật lần cuối: 5/11/2025)

## 1. Tổng quan

Trong bài này, chúng ta sẽ tìm hiểu lệnh `switch` là gì và cách sử dụng nó.

Lệnh `switch` cho phép thay thế nhiều cấu trúc `if-else` lồng nhau, nhờ đó **cải thiện khả năng đọc** của code.

`switch` đã phát triển theo thời gian. Các kiểu dữ liệu mới được hỗ trợ thêm, đặc biệt trong Java 5 và 7. Nó vẫn tiếp tục phát triển: **switch expression** nhiều khả năng sẽ được giới thiệu trong Java 12.

> 📝 Ghi chú của người dịch: câu trên đã **lỗi thời**. Switch expression xuất hiện dạng preview ở Java 12–13 và trở thành **tính năng chính thức từ Java 14** (JEP 361). *Pattern matching for switch* chính thức từ **Java 21** (JEP 441).

Dưới đây là các ví dụ code minh họa cách dùng `switch`, vai trò của lệnh `break`, các yêu cầu đối với đối số `switch`/giá trị `case`, và cách so sánh `String` trong `switch`.

Hãy đi vào ví dụ.

## 2. Ví dụ sử dụng

Giả sử ta có các lệnh `if-else` lồng nhau sau:

```java
public String exampleOfIF(String animal) {
    String result;
    if (animal.equals("DOG") || animal.equals("CAT")) {
        result = "domestic animal";
    } else if (animal.equals("TIGER")) {
        result = "wild animal";
    } else {
        result = "unknown animal";
    }
    return result;
}
```

Đoạn code trên trông không đẹp, khó bảo trì và khó suy luận.

Để dễ đọc hơn, ta có thể dùng lệnh `switch`:

```java
public String exampleOfSwitch(String animal) {
    String result;
    switch (animal) {
        case "DOG":
            result = "domestic animal";
            break;
        case "CAT":
            result = "domestic animal";
            break;
        case "TIGER":
            result = "wild animal";
            break;
        default:
            result = "unknown animal";
            break;
    }
    return result;
}
```

Ta so sánh **đối số** `switch` là `animal` với các **giá trị `case`**. Nếu không có giá trị `case` nào bằng đối số, khối lệnh dưới nhãn **`default`** sẽ được thực thi.

Nói đơn giản, lệnh `break` dùng để **thoát khỏi** lệnh `switch`.

## 3. Lệnh break

Dù trong thực tế, hầu hết các lệnh `switch` đều ngụ ý **chỉ một** khối `case` được thực thi, lệnh `break` vẫn **cần thiết** để thoát khỏi `switch` sau khi khối đó chạy xong.

Nếu **quên** viết `break`, các khối bên dưới **cũng sẽ được thực thi**.

Để minh họa, hãy bỏ các lệnh `break` và in ra console ở mỗi khối:

```java
public String forgetBreakInSwitch(String animal) {
    switch (animal) {
        case "DOG":
            System.out.println("domestic animal");
        default:
            System.out.println("unknown animal");
    }
}
```

> ⚠️ Ghi chú của người dịch: method này **không biên dịch được** (đã chạy: `error: missing return statement`), vì khai báo trả về `String` nhưng không có lệnh `return`. Sửa bằng cách đổi kiểu trả về thành `void`:
>
> ```java
> public void forgetBreakInSwitch(String animal) { ... }
> ```

Chạy `forgetBreakInSwitch("DOG")` và xem kết quả để chứng minh **tất cả các khối** đều được thực thi:

```
domestic animal
unknown animal
```

Vì vậy, ta cần cẩn thận thêm `break` ở cuối mỗi khối, **trừ khi** thực sự cần "rơi" xuống code của nhãn tiếp theo. Hiện tượng này gọi là **fall-through**.

Khối duy nhất không cần `break` là **khối cuối cùng**, nhưng thêm `break` vào khối cuối giúp code **ít lỗi hơn** (khi sau này có người thêm `case` mới bên dưới).

Ta cũng có thể **tận dụng** hành vi này, bỏ `break` khi muốn **cùng một đoạn code** chạy cho nhiều `case`.

Viết lại ví dụ ở mục trước bằng cách **gộp** hai `case` đầu:

```java
public String exampleOfSwitch(String animal) {
    String result;
    switch (animal) {
        case "DOG":
        case "CAT":
            result = "domestic animal";
            break;
        case "TIGER":
            result = "wild animal";
            break;
        default:
            result = "unknown animal";
            break;
    }
    return result;
}
```

## 4. Đối số switch và giá trị case

Giờ hãy bàn về các kiểu được phép cho đối số `switch` và giá trị `case`, các yêu cầu đối với chúng, và cách `switch` làm việc với `String`.

### 4.1. Kiểu dữ liệu

Ta **không thể** so sánh mọi kiểu đối tượng và kiểu nguyên thủy trong `switch`. `switch` chỉ hoạt động với **bốn kiểu nguyên thủy** và các lớp bọc của chúng, cùng với kiểu `enum` và lớp `String`:

- `byte` và `Byte`
- `short` và `Short`
- `int` và `Integer`
- `char` và `Character`
- `enum`
- `String`

Kiểu `String` dùng được trong `switch` **từ Java 7**.

Kiểu `enum` được giới thiệu từ **Java 5** và dùng được trong `switch` kể từ đó.

Các lớp bọc (wrapper) cũng dùng được từ **Java 5**.

Tất nhiên, đối số `switch` và các giá trị `case` phải **cùng kiểu**.

> 📝 Ghi chú của người dịch: danh sách trên chỉ đúng với `switch` **cổ điển**. `long`, `float`, `double`, `boolean` vẫn **không** dùng được. Từ **Java 21**, với *pattern matching*, `switch` nhận được **mọi kiểu tham chiếu**, ví dụ:
>
> ```java
> String describe(Object o) {
>     return switch (o) {
>         case Integer i -> "số nguyên " + i;
>         case String s  -> "chuỗi " + s;
>         default        -> "khác";
>     };
> }
> ```

### 4.2. Không nhận giá trị null

Ta **không thể** truyền giá trị `null` làm đối số cho lệnh `switch`.

Nếu làm vậy, chương trình sẽ ném **`NullPointerException`**. Dùng lại ví dụ `switch` đầu tiên:

```java
@Test(expected=NullPointerException.class)
public void whenSwitchAgumentIsNull_thenNullPointerException() {
    String animal = null;
    Assert.assertEquals("domestic animal", s.exampleOfSwitch(animal));
}
```

Tất nhiên, ta cũng **không thể** dùng `null` làm giá trị cho nhãn `case`. Nếu làm vậy, code sẽ **không biên dịch được**.

> 📝 Ghi chú của người dịch: điều này chỉ đúng **trước Java 21**. Từ Java 21, có thể viết **`case null`** để xử lý `null` tường minh, thay vì bị `NullPointerException` (đã chạy thử, in ra `null!`):
>
> ```java
> return switch (animal) {
>     case null  -> "null!";
>     case "DOG" -> "dog";
>     default    -> "other";
> };
> ```
>
> Nếu **không** có `case null`, `switch` vẫn ném `NullPointerException` như cũ.

### 4.3. Giá trị case phải là hằng số lúc biên dịch

Nếu thử thay giá trị `case` `"DOG"` bằng biến `dog`, code sẽ **không biên dịch được** cho đến khi ta đánh dấu biến `dog` là `final`:

```java
final String dog="DOG";
String cat="CAT";

switch (animal) {
case dog: //biên dịch được
    result = "domestic animal";
case cat: //không biên dịch được
    result = "feline"
}
```

> 📝 Ghi chú của người dịch:
> - Lỗi thực tế với `case cat` là `error: constant string expression required` (đã chạy). Biến `final` được khởi tạo bằng literal là **hằng số lúc biên dịch** (compile-time constant), còn biến thường thì không.
> - Đoạn code gốc còn **thiếu dấu `;`** sau `result = "feline"` và **thiếu `break`** sau `case dog`.

### 4.4. So sánh String

Nếu `switch` dùng toán tử `==` để so sánh chuỗi, ta sẽ không so sánh đúng được một đối số `String` tạo bằng toán tử `new` với một giá trị `case` kiểu `String`.

May mắn là `switch` dùng method **`equals()`** ở bên dưới.

Minh họa:

```java
@Test
public void whenCompareStrings_thenByEqual() {
    String animal = new String("DOG");
    assertEquals("domestic animal", s.exampleOfSwitch(animal));
}
```

## 5. Switch expression

JDK 13 đã ra mắt, mang theo phiên bản cải tiến của một tính năng mới xuất hiện lần đầu ở JDK 12: **switch expression** (biểu thức switch).

Để bật nó, ta cần truyền cờ `--enable-preview` cho trình biên dịch.

> 📝 Ghi chú của người dịch: **không còn cần `--enable-preview`** từ Java 14. Mọi ví dụ trong mục 5 đều chạy được trực tiếp trên JDK 14+ (đã chạy trên JDK 21).

### 5.1. Switch expression mới

Hãy xem switch expression mới trông thế nào khi `switch` theo tháng (`java.time.Month`):

```java
var result = switch(month) {
    case JANUARY, JUNE, JULY -> 3;
    case FEBRUARY, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER -> 1;
    case MARCH, MAY, APRIL, AUGUST -> 2;
    default -> 0;
};
```

Truyền vào một giá trị như `Month.JUNE` sẽ gán `result` bằng `3`.

Để ý rằng cú pháp mới dùng toán tử **`->`** thay cho dấu hai chấm quen thuộc của lệnh `switch`. Ngoài ra **không có** từ khóa `break`: switch expression **không bị fall-through** giữa các `case`.

Một điểm mới nữa là giờ ta có thể liệt kê **nhiều giá trị** trong một `case`, ngăn cách bằng **dấu phẩy**.

> 📝 Ghi chú của người dịch: khác biệt cốt lõi: **switch statement** (lệnh) chỉ *thực hiện* hành động, còn **switch expression** (biểu thức) *trả về một giá trị*, nên có thể gán cho biến hoặc `return` trực tiếp. Hai thứ này độc lập với cú pháp `:` hay `->`: cả lệnh lẫn biểu thức đều dùng được cả hai cú pháp.

### 5.2. Từ khóa yield

Đi xa hơn một chút, ta có thể kiểm soát chi tiết những gì xảy ra ở **vế phải** của biểu thức bằng cách dùng **khối code**.

Khi đó, ta cần dùng từ khóa **`yield`** để trả giá trị ra:

```java
var result = switch (month) {
    case JANUARY, JUNE, JULY -> 3;
    case FEBRUARY, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER -> 1;
    case MARCH, MAY, APRIL, AUGUST -> {
        int monthLength = month.toString().length();
        yield monthLength * 4;
    }
    default -> 0;
};
```

Dù ví dụ hơi tùy tiện, điểm chính là giờ ta có thể dùng **nhiều tính năng hơn** của ngôn ngữ Java ở đây.

> 📝 Ghi chú của người dịch: ví dụ với `Month.MARCH`: `"MARCH".length()` = 5, nên `result` = 5 × 4 = **20** (đã chạy thử).

### 5.3. Return bên trong switch expression

Do sự khác biệt giữa switch statement và switch expression, ta **được phép** `return` từ bên trong một switch **statement**, nhưng **không được phép** làm vậy bên trong một switch **expression**.

Ví dụ sau hoàn toàn hợp lệ và biên dịch được:

```java
switch (month) {
    case JANUARY, JUNE, JULY -> { return 3; }
    default -> { return 0; }
}
```

Tuy nhiên, đoạn code sau sẽ **không biên dịch được**, vì ta đang cố `return` ra ngoài một switch expression:

```java
var result = switch (month) {
    case JANUARY, JUNE, JULY -> { return 3; }
    default -> { return 0; }
};
```

> 📝 Ghi chú của người dịch: lỗi thực tế: `error: attempt to return out of a switch expression` (đã chạy). Trong switch expression, dùng **`yield`** thay cho `return`.

### 5.4. Tính bao phủ (Exhaustiveness)

Với switch **statement**, việc có bao phủ hết mọi trường hợp hay không **không quan trọng lắm**.

Ví dụ, đoạn code sau hoàn toàn hợp lệ và biên dịch được:

```java
switch (month) {
    case JANUARY, JUNE, JULY -> 3;
    case FEBRUARY, SEPTEMBER -> 1;
}
```

> ⚠️ Ghi chú của người dịch: đoạn code trên **không biên dịch được** (đã chạy: `error: not a statement`). Trong switch **statement**, vế phải của `->` phải là **một câu lệnh** (hoặc khối `{}`/`throw`), còn `3` chỉ là một giá trị. Ý của bài vẫn đúng (statement không bắt buộc bao phủ hết), nhưng ví dụ đúng phải là:
>
> ```java
> switch (month) {
>     case JANUARY, JUNE, JULY -> System.out.println(3);
>     case FEBRUARY, SEPTEMBER -> System.out.println(1);
> }
> ```

Nhưng với switch **expression**, trình biên dịch **bắt buộc** mọi trường hợp có thể xảy ra đều phải được bao phủ.

Đoạn code sau sẽ **không biên dịch được**, vì không có `default` và không bao phủ hết các trường hợp:

```java
var result = switch (month) {
    case JANUARY, JUNE, JULY -> 3;
    case FEBRUARY, SEPTEMBER -> 1;
}
```

Tuy nhiên, switch expression sẽ **hợp lệ** khi bao phủ hết mọi trường hợp:

```java
var result = switch (month) {
    case JANUARY, JUNE, JULY -> 3;
    case FEBRUARY, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER -> 1;
    case MARCH, MAY, APRIL, AUGUST -> 2;
}
```

Lưu ý đoạn code trên **không có** `default`. Miễn là mọi trường hợp đều được bao phủ, switch expression vẫn hợp lệ.

> 📝 Ghi chú của người dịch: hai đoạn `var result = switch ... }` ở trên đều **thiếu dấu `;`** ở cuối. Switch expression là một biểu thức nằm trong câu lệnh gán, nên phải kết thúc bằng `};`.

Lưu ý: sau thời điểm bài viết này, **pattern matching** đã được đưa vào Java 21.

## 6. Kết luận

Trong bài này, chúng ta đã bàn về những điểm tinh tế khi dùng lệnh `switch` trong Java. Ta có thể quyết định có dùng `switch` hay không dựa trên **khả năng đọc** và **kiểu của các giá trị** được so sánh.

Lệnh `switch` là lựa chọn tốt khi ta có **số lượng lựa chọn giới hạn** trong một **tập định sẵn** (ví dụ các ngày trong tuần).

Ngược lại, ta sẽ phải sửa code mỗi khi thêm hoặc bớt một giá trị, điều này có thể không khả thi. Với những trường hợp đó, nên cân nhắc cách tiếp cận khác như **đa hình** (polymorphism) hoặc các design pattern khác như **Command**.
