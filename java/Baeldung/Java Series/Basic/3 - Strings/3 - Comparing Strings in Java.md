# So sánh chuỗi (String) trong Java

> Nguồn: [Comparing Strings in Java – Baeldung](https://www.baeldung.com/java-compare-strings) (cập nhật lần cuối: 20/6/2024)

## 1. Tổng quan

Trong bài này, chúng ta sẽ nói về các cách khác nhau để **so sánh chuỗi** trong Java.

Vì `String` là một trong những kiểu dữ liệu được dùng nhiều nhất trong Java, đây đương nhiên là một thao tác rất phổ biến.

## 2. So sánh chuỗi bằng lớp String

### 2.1. Dùng toán tử so sánh "=="

Dùng toán tử `==` để so sánh nội dung văn bản là một trong những **lỗi phổ biến nhất** của người mới học Java. Cách này **sai**, vì `==` chỉ kiểm tra **bằng nhau về tham chiếu** (referential equality) của hai `String`, tức là hai biến có trỏ tới **cùng một đối tượng** hay không.

Xem ví dụ về hành vi này:

```java
String string1 = "using comparison operator";
String string2 = "using comparison operator";
String string3 = new String("using comparison operator");

assertThat(string1 == string2).isTrue();
assertThat(string1 == string3).isFalse();
```

Trong ví dụ trên, assertion đầu tiên đúng vì hai biến cùng trỏ tới **cùng một String literal** (trong String pool).

Ngược lại, assertion thứ hai sai vì `string1` được tạo bằng literal, còn `string3` được tạo bằng toán tử `new`, nên chúng tham chiếu tới **hai đối tượng khác nhau**.

> 📝 Ghi chú của người dịch: xem thêm giải thích về String pool ở bài `13 - Why String Is Immutable in Java.md`. Điều nguy hiểm là `==` **đôi khi cho kết quả đúng** (khi cả hai là literal), nên lỗi này rất khó phát hiện khi test. Nó chỉ lộ ra khi chuỗi đến từ input người dùng, file, mạng…

### 2.2. Dùng equals()

Lớp `String` override method `equals()` kế thừa từ `Object`. Method này so sánh hai `String` **từng ký tự một**, không quan tâm tới địa chỉ của chúng.

Hai chuỗi được coi là bằng nhau nếu chúng có **cùng độ dài** và các ký tự **cùng thứ tự**:

```java
String string1 = "using equals method";
String string2 = "using equals method";

String string3 = "using EQUALS method";
String string4 = new String("using equals method");

assertThat(string1.equals(string2)).isTrue();
assertThat(string1.equals(string4)).isTrue();

assertThat(string1.equals(null)).isFalse();
assertThat(string1.equals(string3)).isFalse();
```

Trong ví dụ này, các biến `string1`, `string2` và `string4` bằng nhau vì chúng có cùng chữ hoa/thường và cùng giá trị, bất kể địa chỉ.

Với `string3`, method trả về `false`, vì nó **phân biệt chữ hoa/thường** (case sensitive).

Ngoài ra, nếu một trong hai chuỗi là `null`, method trả về `false`.

> ⚠️ Ghi chú của người dịch: câu "nếu một trong hai chuỗi là `null`" chỉ đúng khi **đối số** là `null` (`"x".equals(null)` → `false`). Nếu **chính biến gọi method** là `null`, ta sẽ bị **`NullPointerException`** (đã chạy):
>
> ```java
> String input = null;
> input.equals("yes");   // NullPointerException
> "yes".equals(input);   // false (an toàn)
> ```
>
> Mẹo hay dùng: đặt **literal ở bên trái** (`"yes".equals(input)`), hoặc dùng `Objects.equals(a, b)` ở mục 3.

### 2.3. Dùng equalsIgnoreCase()

Method `equalsIgnoreCase()` trả về giá trị `boolean`. Như tên gọi, method này **bỏ qua chữ hoa/thường** khi so sánh chuỗi:

```java
String string1 = "using equals ignore case";
String string2 = "USING EQUALS IGNORE CASE";

assertThat(string1.equalsIgnoreCase(string2)).isTrue();
```

### 2.4. Dùng compareTo()

Method `compareTo()` trả về giá trị kiểu `int` và so sánh hai `String` từng ký tự theo **thứ tự từ điển** (lexicographically), dựa trên thứ tự tự nhiên (natural ordering).

Method này trả về **`0`** nếu hai chuỗi bằng nhau, **số âm** nếu chuỗi thứ nhất đứng **trước** đối số, và **số dương** nếu chuỗi thứ nhất đứng **sau** đối số.

Xem ví dụ:

```java
String author = "author";
String book = "book";
String duplicateBook = "book";

assertThat(author.compareTo(book))
  .isEqualTo(-1);
assertThat(book.compareTo(author))
  .isEqualTo(1);
assertThat(duplicateBook.compareTo(book))
  .isEqualTo(0);
```

> ⚠️ Ghi chú của người dịch: kết quả `-1`/`1` ở ví dụ trên chỉ là **trùng hợp**, vì `'a'` và `'b'` cách nhau đúng 1. `compareTo` thực ra trả về **hiệu số** giữa hai ký tự khác nhau đầu tiên, hoặc **hiệu độ dài** nếu chuỗi này là phần đầu của chuỗi kia. Đã chạy:
>
> ```java
> "apple".compareTo("cat")   // -2  ('a' - 'c')
> "ab".compareTo("abcd")     // -2  (2 - 4, hiệu độ dài)
> "Z".compareTo("a")         // -7  ('Z' = 90, 'a' = 97)
> ```
>
> Vì vậy **chỉ nên kiểm tra dấu** của kết quả (`< 0`, `== 0`, `> 0`), **đừng so sánh với `-1` hay `1`**. Ví dụ cuối cho thấy thêm: chữ **HOA luôn đứng trước chữ thường** trong thứ tự này, vì so sánh dựa trên mã Unicode chứ không theo từ điển thật. Muốn sắp xếp theo ngôn ngữ (ví dụ tiếng Việt có dấu), dùng `java.text.Collator`.

### 2.5. Dùng compareToIgnoreCase()

Method `compareToIgnoreCase()` tương tự method trước, chỉ khác là nó **bỏ qua chữ hoa/thường**:

```java
String author = "Author";
String book = "book";
String duplicateBook = "BOOK";

assertThat(author.compareToIgnoreCase(book))
  .isEqualTo(-1);
assertThat(book.compareToIgnoreCase(author))
  .isEqualTo(1);
assertThat(duplicateBook.compareToIgnoreCase(book))
  .isEqualTo(0);
```

## 3. So sánh chuỗi bằng lớp Objects

`Objects` là một lớp tiện ích có method tĩnh **`equals()`**, rất hữu ích trong trường hợp này để so sánh hai `String`.

Method này trả về `true` nếu hai chuỗi bằng nhau, bằng cách **trước tiên so sánh địa chỉ** của chúng bằng `==`. Do đó, nếu **cả hai** đối số đều là `null`, nó trả về `true`; nếu **chỉ một** đối số là `null`, nó trả về `false`.

Nếu không, nó gọi method `equals()` của lớp tương ứng với kiểu của đối số. Trong trường hợp này đó là `equals()` của lớp `String`. Vì bên trong gọi `equals()` của `String`, method này **phân biệt chữ hoa/thường**.

Hãy thử:

```java
String string1 = "using objects equals";
String string2 = "using objects equals";
String string3 = new String("using objects equals");

assertThat(Objects.equals(string1, string2)).isTrue();
assertThat(Objects.equals(string1, string3)).isTrue();

assertThat(Objects.equals(null, null)).isTrue();
assertThat(Objects.equals(null, string1)).isFalse();
```

> 📝 Ghi chú của người dịch: nói chính xác, `Objects.equals(a, b)` tương đương `(a == b) || (a != null && a.equals(b))`, tức là gọi `equals()` của **đối số thứ nhất**. Đây là cách **an toàn với `null`** sẵn có trong JDK (từ Java 7), không cần thêm thư viện ngoài.

## 4. So sánh chuỗi bằng Apache Commons

Thư viện **Apache Commons Lang** có lớp tiện ích **`StringUtils`** cho các thao tác với `String`. Lớp này cũng có vài method rất hữu ích để so sánh chuỗi.

> 📝 Ghi chú của người dịch: cần thêm dependency `org.apache.commons:commons-lang3` (xem ví dụ dependency ở bài `09 - Guide to hashCode() in Java.md`). Các ví dụ ở mục 4 người dịch **chưa chạy thử**.

### 4.1. Dùng equals() và equalsIgnoreCase()

Method `equals()` của lớp `StringUtils` là phiên bản cải tiến của method `equals()` trong lớp `String`, có **xử lý cả giá trị `null`**:

```java
assertThat(StringUtils.equals(null, null))
  .isTrue();
assertThat(StringUtils.equals(null, "equals method"))
  .isFalse();
assertThat(StringUtils.equals("equals method", "equals method"))
  .isTrue();
assertThat(StringUtils.equals("equals method", "EQUALS METHOD"))
  .isFalse();
```

Method `equalsIgnoreCase()` của `StringUtils` trả về giá trị `boolean`. Nó hoạt động tương tự `equals()`, chỉ khác là bỏ qua chữ hoa/thường:

```java
assertThat(StringUtils.equalsIgnoreCase("equals method", "equals method"))
  .isTrue();
assertThat(StringUtils.equalsIgnoreCase("equals method", "EQUALS METHOD"))
  .isTrue();
```

### 4.2. Dùng equalsAny() và equalsAnyIgnoreCase()

Đối số thứ nhất của method `equalsAny()` là một `String`, đối số thứ hai là kiểu **varargs** `CharSequence...` (xem bài `08 - Varargs in Java.md`). Method trả về `true` nếu **bất kỳ** chuỗi nào trong các chuỗi còn lại **khớp** với chuỗi thứ nhất (có phân biệt chữ hoa/thường).

Ngược lại, nó trả về `false`:

```java
assertThat(StringUtils.equalsAny(null, null, null))
  .isTrue();
assertThat(StringUtils.equalsAny("equals any", "equals any", "any"))
  .isTrue();
assertThat(StringUtils.equalsAny("equals any", null, "equals any"))
  .isTrue();
assertThat(StringUtils.equalsAny(null, "equals", "any"))
  .isFalse();
assertThat(StringUtils.equalsAny("equals any", "EQUALS ANY", "ANY"))
  .isFalse();
```

Method `equalsAnyIgnoreCase()` hoạt động tương tự `equalsAny()`, nhưng bỏ qua chữ hoa/thường:

```java
assertThat(StringUtils.equalsAnyIgnoreCase("ignore case", "IGNORE CASE", "any")).isTrue();
```

### 4.3. Dùng compare() và compareIgnoreCase()

Method `compare()` của lớp `StringUtils` là phiên bản **an toàn với `null`** của method `compareTo()` trong lớp `String`. Nó coi giá trị `null` là **nhỏ hơn** giá trị khác `null`, và hai giá trị `null` là **bằng nhau**.

Ngoài ra, method này có thể dùng để **sắp xếp** một danh sách `String` có chứa phần tử `null`:

```java
assertThat(StringUtils.compare(null, null))
  .isEqualTo(0);
assertThat(StringUtils.compare(null, "abc"))
  .isEqualTo(-1);
assertThat(StringUtils.compare("abc", "bbc"))
  .isEqualTo(-1);
assertThat(StringUtils.compare("bbc", "abc"))
  .isEqualTo(1);
```

Method `compareIgnoreCase()` hoạt động tương tự, chỉ khác là bỏ qua chữ hoa/thường:

```java
assertThat(StringUtils.compareIgnoreCase("Abc", "bbc"))
  .isEqualTo(-1);
assertThat(StringUtils.compareIgnoreCase("bbc", "ABC"))
  .isEqualTo(1);
assertThat(StringUtils.compareIgnoreCase("abc", "ABC"))
  .isEqualTo(0);
```

Hai method này cũng có thể dùng với tùy chọn **`nullIsLess`**. Đây là đối số `boolean` thứ ba, quyết định giá trị `null` có được coi là nhỏ hơn hay không.

Giá trị `null` **nhỏ hơn** chuỗi khác nếu `nullIsLess` là `true`, và **lớn hơn** nếu `nullIsLess` là `false`.

Hãy thử:

```java
assertThat(StringUtils.compare(null, "abc", true))
  .isEqualTo(-1);
assertThat(StringUtils.compare(null, "abc", false))
  .isEqualTo(1);
```

Method `compareIgnoreCase()` với đối số `boolean` thứ ba cũng hoạt động tương tự, chỉ khác là bỏ qua chữ hoa/thường.

> 📝 Ghi chú của người dịch: lưu ý như ở mục 2.4: khi cả hai chuỗi khác `null`, `StringUtils.compare` trả về đúng giá trị của `String.compareTo`, tức là **hiệu số**, không phải luôn là `-1`/`1`. Kết quả `-1`/`1` ở ví dụ `"abc"`/`"bbc"` cũng chỉ là trùng hợp.
>
> Nếu không muốn thêm thư viện, JDK có sẵn cách so sánh an toàn với `null` để sắp xếp:
>
> ```java
> list.sort(Comparator.nullsFirst(Comparator.naturalOrder()));
> ```

## 5. Kết luận

Trong bài hướng dẫn ngắn này, chúng ta đã bàn về các cách khác nhau để so sánh chuỗi.

> 📝 Ghi chú của người dịch: bảng tóm tắt chọn method:
>
> | Muốn kiểm tra | Dùng |
> |---|---|
> | Cùng nội dung, phân biệt hoa/thường | `a.equals(b)` |
> | Cùng nội dung, có thể có `null` | `Objects.equals(a, b)` |
> | Cùng nội dung, không phân biệt hoa/thường | `a.equalsIgnoreCase(b)` |
> | Thứ tự trước/sau (để sắp xếp) | `a.compareTo(b)` (chỉ xét dấu) |
> | Cùng một đối tượng trong bộ nhớ | `a == b` (hiếm khi cần) |
