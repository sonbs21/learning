# Chuyển đổi String trong Java

> Nguồn: [Java String Conversions – Baeldung](https://www.baeldung.com/java-string-conversions) (cập nhật lần cuối: 17/8/2023)

## 1. Tổng quan

Trong bài viết ngắn này, chúng ta sẽ xem một số cách đơn giản để **chuyển đổi đối tượng `String`** sang các kiểu dữ liệu khác mà Java hỗ trợ.

> 📝 Ghi chú của người dịch: các test trong bài dùng kiểu `assertEquals(a.equals(b), true)`. Cách viết này chạy được nhưng vụng; trong JUnit nên viết thẳng `assertEquals(expected, actual)`. Bản dịch giữ nguyên code gốc.

## 2. Chuyển String sang int hoặc Integer

Nếu cần chuyển một `String` sang kiểu nguyên thủy `int` hoặc lớp bọc `Integer`, ta có thể dùng API **`parseInt()`** hoặc **`valueOf()`** để nhận giá trị `int` hoặc `Integer` tương ứng:

```java
@Test
public void whenConvertedToInt_thenCorrect() {
    String beforeConvStr = "1";
    int afterConvInt = 1;

    assertEquals(Integer.parseInt(beforeConvStr), afterConvInt);
}

@Test
public void whenConvertedToInteger_thenCorrect() {
    String beforeConvStr = "12";
    Integer afterConvInteger = 12;

    assertEquals(Integer.valueOf(beforeConvStr).equals(afterConvInteger), true);
}
```

> 📝 Ghi chú của người dịch:
> - **`parseInt`** trả về `int` (nguyên thủy), còn **`valueOf`** trả về `Integer` (đối tượng). `Integer.valueOf` có **cache** các giá trị từ -128 đến 127, nên `Integer.valueOf(127) == Integer.valueOf(127)` là `true` nhưng với `128` lại là `false` (đã chạy). Đây thêm một lý do để **so sánh đối tượng bằng `equals()`**, không dùng `==`.
> - Chuỗi không phải số hợp lệ sẽ ném **`NumberFormatException`**, ví dụ `Integer.parseInt("12a")` (đã chạy). Khi xử lý input người dùng, nhớ bắt exception này. Các method `parseLong`, `parseDouble` ở dưới cũng vậy.

## 3. Chuyển String sang long hoặc Long

Nếu cần chuyển một `String` sang kiểu nguyên thủy `long` hoặc lớp bọc `Long`, ta có thể dùng lần lượt **`parseLong()`** hoặc **`valueOf()`**:

```java
@Test
public void whenConvertedTolong_thenCorrect() {
    String beforeConvStr = "12345";
    long afterConvLongPrimitive = 12345;

    assertEquals(Long.parseLong(beforeConvStr), afterConvLongPrimitive);
}

@Test
public void whenConvertedToLong_thenCorrect() {
    String beforeConvStr = "14567";
    Long afterConvLong = 14567l;

    assertEquals(Long.valueOf(beforeConvStr).equals(afterConvLong), true);
}
```

> 📝 Ghi chú của người dịch: `14567l` dùng hậu tố **`l` thường**, rất dễ nhìn nhầm thành số `1` (`145671`). Nên luôn viết **`L` hoa**: `14567L`.

## 4. Chuyển String sang double hoặc Double

Nếu cần chuyển một `String` sang kiểu nguyên thủy `double` hoặc lớp bọc `Double`, ta có thể dùng lần lượt **`parseDouble()`** hoặc **`valueOf()`**:

```java
@Test
public void whenConvertedTodouble_thenCorrect() {
    String beforeConvStr = "1.4";
    double afterConvDoublePrimitive = 1.4;

    assertEquals(Double.parseDouble(beforeConvStr), afterConvDoublePrimitive, 0.0);
}

@Test
public void whenConvertedToDouble_thenCorrect() {
    String beforeConvStr = "145.67";
    double afterConvDouble = 145.67d;

    assertEquals(Double.valueOf(beforeConvStr).equals(afterConvDouble), true);
}
```

> 📝 Ghi chú của người dịch: đối số thứ ba `0.0` trong `assertEquals(..., 0.0)` là **delta**, tức sai số cho phép khi so sánh hai số thực. Vì số thực có sai số làm tròn (xem bài *Kiểu nguyên thủy*), JUnit yêu cầu tham số này khi so sánh `double`.

## 5. Chuyển String sang mảng byte

Để chuyển một `String` sang mảng byte, method **`getBytes()`** mã hóa chuỗi thành một dãy byte theo **bộ mã (charset) mặc định của nền tảng**, rồi lưu kết quả vào một mảng byte mới.

Hành vi của `getBytes()` **không được xác định** khi chuỗi không thể mã hóa bằng charset mặc định. Theo tài liệu Java, nên dùng lớp `java.nio.charset.CharsetEncoder` khi cần kiểm soát quá trình mã hóa nhiều hơn:

```java
@Test
public void whenConvertedToByteArr_thenCorrect() {
    String beforeConvStr = "abc";
    byte[] afterConvByteArr = new byte[] { 'a', 'b', 'c' };

    assertEquals(Arrays.equals(beforeConvStr.getBytes(), afterConvByteArr), true);
}
```

> 📝 Ghi chú của người dịch:
> - Từ **Java 18** (JEP 400), charset mặc định là **UTF-8** trên mọi hệ điều hành (máy của bạn với JDK 21 cũng là `UTF-8`, đã kiểm tra). Trước đó nó phụ thuộc hệ điều hành; ví dụ Windows thường dùng `windows-1252`, nên cùng một code có thể cho kết quả khác nhau giữa các máy.
> - Thực hành tốt: **luôn chỉ rõ charset**: `str.getBytes(StandardCharsets.UTF_8)`. Với tiếng Việt, một ký tự có dấu chiếm **nhiều byte**: `"é"` → 2 byte trong UTF-8 (đã chạy). Vì vậy số byte ≠ số ký tự.
> - So sánh nội dung mảng phải dùng `Arrays.equals(a, b)`. `a.equals(b)` với mảng chỉ so sánh tham chiếu, giống `==`.

## 6. Chuyển String sang mảng char

Để chuyển một `String` sang mảng `char`, ta chỉ cần dùng **`toCharArray()`**:

```java
@Test
public void whenConvertedToCharArr_thenCorrect() {
    String beforeConvStr = "hello";
    char[] afterConvCharArr = { 'h', 'e', 'l', 'l', 'o' };

    assertEquals(Arrays.equals(beforeConvStr.toCharArray(), afterConvCharArr), true);
}
```

> 📝 Ghi chú của người dịch: chiều ngược lại: `new String(charArray)` hoặc `String.valueOf(charArray)`.

## 7. Chuyển String sang boolean hoặc Boolean

Để chuyển một `String` sang kiểu nguyên thủy `boolean` hoặc lớp bọc `Boolean`, ta có thể dùng lần lượt API **`parseBoolean()`** hoặc **`valueOf()`**:

```java
@Test
public void whenConvertedToboolean_thenCorrect() {
    String beforeConvStr = "true";
    boolean afterConvBooleanPrimitive = true;

    assertEquals(Boolean.parseBoolean(beforeConvStr), afterConvBooleanPrimitive);
}

@Test
public void whenConvertedToBoolean_thenCorrect() {
    String beforeConvStr = "true";
    Boolean afterConvBoolean = true;

    assertEquals(Boolean.valueOf(beforeConvStr), afterConvBoolean);
}
```

> ⚠️ Ghi chú của người dịch: khác với `parseInt`, **`parseBoolean` không bao giờ ném exception**. Nó trả về `true` **chỉ khi** chuỗi là `"true"` (không phân biệt hoa/thường), còn **mọi thứ khác**, kể cả `"yes"`, `"1"`, `null`, đều ra `false` (đã chạy: `"TRUE"` → `true`, `"yes"` → `false`, `null` → `false`). Lỗi gõ như `"ture"` sẽ âm thầm thành `false`. Nếu cần kiểm tra chặt chẽ, phải tự viết logic.

## 8. Chuyển String sang Date hoặc LocalDateTime

Java 6 cung cấp kiểu dữ liệu `java.util.Date` để biểu diễn ngày tháng. **Java 8** giới thiệu API Date and Time mới để khắc phục các nhược điểm của `java.util.Date` và `java.util.Calendar` cũ.

Bạn có thể đọc thêm bài viết chuyên đề để biết chi tiết.

> 📝 Ghi chú của người dịch: `java.util.Date` thực ra có từ **JDK 1.0**, không phải Java 6. Với code mới, **luôn dùng `java.time`** (`LocalDate`, `LocalDateTime`, `Instant`…): các lớp này bất biến, an toàn đa luồng và dễ dùng hơn. `SimpleDateFormat` thì **không** an toàn đa luồng.

### 8.1. Chuyển String sang java.util.Date

Để chuyển `String` sang `Date`, trước tiên ta tạo một đối tượng **`SimpleDateFormat`** bằng cách truyền vào **mẫu (pattern)** mô tả định dạng ngày giờ.

Ví dụ, pattern có thể là `"MM-dd-yyyy"` hoặc `"yyyy-MM-dd"`. Tiếp theo, ta gọi method `parse` và truyền chuỗi vào.

Chuỗi truyền vào phải **cùng định dạng với pattern**. Nếu không, sẽ ném ra **`ParseException`** lúc chạy:

```java
@Test
public void whenConvertedToDate_thenCorrect() throws ParseException {
    String beforeConvStr = "15/10/2013";
    int afterConvCalendarDay = 15;
    int afterConvCalendarMonth = 9;
    int afterConvCalendarYear = 2013;
    SimpleDateFormat formatter = new SimpleDateFormat("dd/M/yyyy");
    Date afterConvDate = formatter.parse(beforeConvStr);
    Calendar calendar = new GregorianCalendar();
    calendar.setTime(afterConvDate);

    assertEquals(calendar.get(Calendar.DAY_OF_MONTH), afterConvCalendarDay);
    assertEquals(calendar.get(Calendar.MONTH), afterConvCalendarMonth);
    assertEquals(calendar.get(Calendar.YEAR), afterConvCalendarYear);
}
```

> 📝 Ghi chú của người dịch: để ý tháng 10 lại được so sánh với **`9`**. Đó là vì `Calendar.MONTH` **đánh số từ 0** (tháng 1 = 0, tháng 12 = 11), một "cái bẫy" nổi tiếng của API cũ (đã chạy: in ra `9`). API `java.time` đã sửa điều này: tháng 10 là `10` hoặc `Month.OCTOBER`.
>
> Ngoài ra, trong pattern: **`M`** là tháng, còn **`m`** là **phút**; **`yyyy`** là năm, còn **`YYYY`** là "năm theo tuần" (week-based year). Nhầm chữ hoa/thường là lỗi rất hay gặp.

### 8.2. Chuyển String sang java.time.LocalDateTime

**`LocalDateTime`** là một đối tượng ngày-giờ **bất biến**, biểu diễn một thời điểm, thường được hiểu theo dạng năm-tháng-ngày-giờ-phút-giây.

Để chuyển `String` sang `LocalDateTime`, ta chỉ cần dùng API **`parse`**:

```java
@Test
public void whenConvertedToLocalDateTime_thenCorrect() {
    String str = "2007-12-03T10:15:30";
    int afterConvCalendarDay = 03;
    Month afterConvCalendarMonth = Month.DECEMBER;
    int afterConvCalendarYear = 2007;
    LocalDateTime afterConvDate
      = new UseLocalDateTime().getLocalDateTimeUsingParseMethod(str);

    assertEquals(afterConvDate.getDayOfMonth(), afterConvCalendarDay);
    assertEquals(afterConvDate.getMonth(), afterConvCalendarMonth);
    assertEquals(afterConvDate.getYear(), afterConvCalendarYear);
}
```

> 📝 Ghi chú của người dịch:
> - `UseLocalDateTime` là lớp phụ trong mã nguồn của bài gốc (không được đưa ra). Thực chất nó chỉ gọi **`LocalDateTime.parse(str)`**.
> - `int afterConvCalendarDay = 03;` chạy được, nhưng cẩn thận: số nguyên bắt đầu bằng **`0`** là **hệ bát phân** (octal). `03` vẫn bằng 3, nhưng `08` hay `09` sẽ **lỗi biên dịch** (đã chạy), và `010` bằng **8**. Đừng thêm số 0 ở đầu.

Chuỗi phải biểu diễn một thời điểm hợp lệ theo định dạng `java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME`. Nếu không, sẽ ném ra `ParseException` lúc chạy.

Ví dụ, `'2011-12-03'` là định dạng chuỗi hợp lệ, với 4 chữ số cho năm, 2 chữ số cho tháng và 2 chữ số cho ngày trong tháng.

> ⚠️ Ghi chú của người dịch: đoạn trên có **hai chỗ sai** (đã chạy trên JDK 21):
> - Exception thực tế là **`java.time.format.DateTimeParseException`** (unchecked, không cần `throws`), **không phải** `ParseException` (lớp này thuộc API cũ `java.text`).
> - `"2011-12-03"` **không** parse được bằng `LocalDateTime.parse` (ném `DateTimeParseException`), vì `ISO_LOCAL_DATE_TIME` bắt buộc có **cả phần giờ** (`T10:15:30`). Chuỗi chỉ có ngày thì dùng **`LocalDate.parse("2011-12-03")`** (đã chạy, cho kết quả `2011-12-03`).
>
> Với định dạng khác ISO, dùng `DateTimeFormatter`:
>
> ```java
> DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
> LocalDate date = LocalDate.parse("15/10/2013", f);
> ```

## 9. Kết luận

Trong bài hướng dẫn ngắn này, chúng ta đã đi qua các method tiện ích khác nhau để chuyển đổi đối tượng `String` sang các kiểu dữ liệu khác nhau mà Java hỗ trợ.

> 📝 Ghi chú của người dịch: chiều ngược lại (từ kiểu khác **sang** `String`) thường dùng **`String.valueOf(x)`**. Method này an toàn với `null`, trả về chuỗi `"null"`, trong khi `x.toString()` sẽ ném `NullPointerException` nếu `x` là `null`.
