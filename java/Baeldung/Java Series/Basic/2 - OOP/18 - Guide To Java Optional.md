# Hướng dẫn về `Optional` trong Java

> Nguồn: [Guide To Java Optional – Baeldung](https://www.baeldung.com/java-optional) (cập nhật lần cuối: 15/2/2026)

## 1. Tổng quan

Trong bài này, ta sẽ tìm hiểu class **`Optional`**, được giới thiệu từ Java 8.

Mục đích của class này là cung cấp một giải pháp **ở cấp kiểu dữ liệu** để biểu diễn giá trị **có thể có hoặc không**, thay cho tham chiếu `null`.

Để hiểu sâu hơn vì sao nên quan tâm tới `Optional`, bài gốc gợi ý đọc bài viết chính thức của Oracle.

## 2. Tạo object `Optional`

Có vài cách tạo object `Optional`.

Để tạo một `Optional` **rỗng**, ta chỉ cần dùng method static `empty()`:

```java
@Test
public void whenCreatesEmptyOptional_thenCorrect() {
    Optional<String> empty = Optional.empty();
    assertFalse(empty.isPresent());
}
```

Lưu ý ta đã dùng method `isPresent()` để kiểm tra có giá trị nào bên trong `Optional` không. Chỉ khi tạo `Optional` với giá trị khác `null` thì mới có giá trị. Ta sẽ xem method `isPresent()` ở phần sau.

Ta cũng có thể tạo `Optional` bằng method static **`of()`**:

```java
@Test
public void givenNonNull_whenCreatesNonNullable_thenCorrect() {
    String name = "baeldung";
    Optional<String> opt = Optional.of(name);
    assertTrue(opt.isPresent());
}
```

Tuy nhiên, đối số truyền vào `of()` **không được là `null`**. Nếu không, ta sẽ gặp `NullPointerException`:

```java
@Test(expected = NullPointerException.class)
public void givenNull_whenThrowsErrorOnCreate_thenCorrect() {
    String name = null;
    Optional.of(name);
}
```

Còn nếu ta dự đoán có thể gặp giá trị `null`, hãy dùng method **`ofNullable()`**:

```java
@Test
public void givenNonNull_whenCreatesNullable_thenCorrect() {
    String name = "baeldung";
    Optional<String> opt = Optional.ofNullable(name);
    assertTrue(opt.isPresent());
}
```

Khi đó, nếu truyền vào tham chiếu `null`, nó không ném exception mà trả về một `Optional` rỗng:

```java
@Test
public void givenNull_whenCreatesNullable_thenCorrect() {
    String name = null;
    Optional<String> opt = Optional.ofNullable(name);
    assertFalse(opt.isPresent());
}
```

> 📝 Ghi chú của người dịch: quy tắc chọn nhanh:
>
> - `Optional.of(x)`: khi **chắc chắn** `x` khác `null`. Nếu lỡ `null` thì ta muốn lỗi ngay (fail fast).
> - `Optional.ofNullable(x)`: khi `x` **có thể** là `null`.
> - `Optional.empty()`: khi biết chắc là không có giá trị.

## 3. Kiểm tra có giá trị: `isPresent()` và `isEmpty()`

Khi có một object `Optional` trả về từ method hoặc do ta tạo ra, ta kiểm tra bên trong có giá trị hay không bằng method `isPresent()`:

```java
@Test
public void givenOptional_whenIsPresentWorks_thenCorrect() {
    Optional<String> opt = Optional.of("Baeldung");
    assertTrue(opt.isPresent());

    opt = Optional.ofNullable(null);
    assertFalse(opt.isPresent());
}
```

Method này trả về `true` nếu giá trị được bọc bên trong khác `null`.

Ngoài ra, từ **Java 11**, ta có thể làm điều ngược lại bằng method `isEmpty`:

```java
@Test
public void givenAnEmptyOptional_thenIsEmptyBehavesAsExpected() {
    Optional<String> opt = Optional.of("Baeldung");
    assertFalse(opt.isEmpty());

    opt = Optional.ofNullable(null);
    assertTrue(opt.isEmpty());
}
```

## 4. Hành động có điều kiện với `ifPresent()`

Method `ifPresent()` cho phép chạy một đoạn code trên giá trị được bọc **nếu nó khác `null`**. Trước khi có `Optional`, ta làm thế này:

```java
if(name != null) {
    System.out.println(name.length());
}
```

Đoạn code này kiểm tra biến `name` có `null` không trước khi chạy code trên nó. Cách này dài dòng, và đó không phải vấn đề duy nhất: nó còn **dễ gây lỗi**.

Thật vậy, điều gì đảm bảo rằng sau khi in biến đó, ta sẽ không dùng lại nó và quên kiểm tra `null`?

Điều này có thể dẫn tới `NullPointerException` lúc runtime nếu giá trị `null` lọt vào đoạn code đó. Khi chương trình lỗi vì dữ liệu đầu vào, thường đó là hệ quả của thói quen lập trình kém.

`Optional` buộc ta **xử lý tường minh** các giá trị có thể `null`, như một cách áp đặt thói quen lập trình tốt.

Giờ hãy xem cách viết lại đoạn code trên bằng Java 8.

Theo phong cách lập trình hàm điển hình, ta có thể thực hiện hành động trên một object thực sự tồn tại:

```java
@Test
public void givenOptional_whenIfPresentWorks_thenCorrect() {
    Optional<String> opt = Optional.of("baeldung");
    opt.ifPresent(name -> System.out.println(name.length()));
}
```

Trong ví dụ trên, ta chỉ dùng hai dòng code để thay cho năm dòng ở ví dụ đầu: một dòng để bọc object vào `Optional`, dòng sau để kiểm tra ngầm và chạy code.

> 📝 Ghi chú của người dịch: ví dụ đầu thực ra chỉ có **ba** dòng, không phải năm. Lợi ích thật của `Optional` không nằm ở số dòng, mà ở chỗ **kiểu trả về** `Optional<String>` báo cho người gọi biết "giá trị này có thể không có", nên họ không thể vô tình quên.

## 5. Giá trị mặc định với `orElse()`

Method **`orElse()`** dùng để lấy giá trị được bọc trong `Optional`. Nó nhận một tham số đóng vai trò **giá trị mặc định**. `orElse()` trả về giá trị được bọc nếu có, còn không thì trả về đối số của nó:

```java
@Test
public void whenOrElseWorks_thenCorrect() {
    String nullName = null;
    String name = Optional.ofNullable(nullName).orElse("john");
    assertEquals("john", name);
}
```

## 6. Giá trị mặc định với `orElseGet()`

Method **`orElseGet()`** tương tự `orElse()`. Tuy nhiên, thay vì nhận một giá trị để trả về khi `Optional` rỗng, nó nhận một functional interface **`Supplier`**. Supplier này được gọi và giá trị nó trả về sẽ là kết quả:

```java
@Test
public void whenOrElseGetWorks_thenCorrect() {
    String nullName = null;
    String name = Optional.ofNullable(nullName).orElseGet(() -> "john");
    assertEquals("john", name);
}
```

## 7. Khác biệt giữa `orElse` và `orElseGet()`

Với nhiều lập trình viên mới làm quen `Optional` hay Java 8, khác biệt giữa `orElse()` và `orElseGet()` không rõ ràng. Thực tế, hai method này tạo cảm giác **trùng chức năng** với nhau.

Tuy nhiên, có một khác biệt tinh tế nhưng **rất quan trọng** giữa hai method, có thể ảnh hưởng lớn tới hiệu năng nếu không hiểu rõ.

Hãy tạo method `getMyDefault()` trong class test, không nhận đối số và trả về một giá trị mặc định:

```java
public String getMyDefault() {
    System.out.println("Getting Default Value");
    return "Default Value";
}
```

Hãy xem hai test và quan sát side effect của chúng, để thấy chỗ `orElse()` và `orElseGet()` giống nhau và chỗ chúng khác nhau:

```java
@Test
public void whenOrElseGetAndOrElseOverlap_thenCorrect() {
    String text = null;

    String defaultText = Optional.ofNullable(text).orElseGet(this::getMyDefault);
    assertEquals("Default Value", defaultText);

    defaultText = Optional.ofNullable(text).orElse(getMyDefault());
    assertEquals("Default Value", defaultText);
}
```

Trong ví dụ trên, ta bọc một `text` có giá trị `null` vào `Optional`, rồi thử lấy giá trị được bọc bằng từng cách.

Side effect là:

```
Getting default value...
Getting default value...
```

Method `getMyDefault()` được gọi ở cả hai trường hợp. Hóa ra khi **không có** giá trị được bọc, `orElse()` và `orElseGet()` hoạt động **y hệt nhau**.

Giờ chạy một test khác, khi **có** giá trị, và lý tưởng là giá trị mặc định thậm chí không nên được tạo ra:

```java
@Test
public void whenOrElseGetAndOrElseDiffer_thenCorrect() {
    String text = "Text present";

    System.out.println("Using orElseGet:");
    String defaultText 
      = Optional.ofNullable(text).orElseGet(this::getMyDefault);
    assertEquals("Text present", defaultText);

    System.out.println("Using orElse:");
    defaultText = Optional.ofNullable(text).orElse(getMyDefault());
    assertEquals("Text present", defaultText);
}
```

Trong ví dụ trên, ta không còn bọc giá trị `null`, còn lại giữ nguyên.

Giờ hãy xem side effect khi chạy đoạn code này:

```
Using orElseGet:
Using orElse:
Getting default value...
```

Lưu ý: khi dùng `orElseGet()` để lấy giá trị được bọc, method `getMyDefault()` **thậm chí không được gọi**, vì đã có giá trị.

Tuy nhiên, khi dùng `orElse()`, dù có giá trị hay không, object mặc định **vẫn được tạo**. Vậy trong trường hợp này, ta vừa tạo ra một object thừa không bao giờ dùng tới.

Trong ví dụ đơn giản này, việc tạo object mặc định không tốn kém đáng kể, vì JVM biết cách xử lý. Tuy nhiên, khi method như `getMyDefault()` phải gọi web service hoặc truy vấn database, cái giá sẽ trở nên rất rõ ràng.

> 📝 Ghi chú của người dịch: đã chạy thử, kết quả đúng như bài nói, chỉ khác chữ. Method in ra `Getting Default Value` (không phải `Getting default value...` như output trong bài):
>
> ```
> Using orElseGet:
> Using orElse:
> Getting Default Value
> ```
>
> Lý do: `orElse(getMyDefault())` là lời gọi method bình thường, nên Java **tính đối số trước** rồi mới gọi `orElse`. Còn `orElseGet(this::getMyDefault)` chỉ truyền vào một "công thức", và công thức đó chỉ chạy khi cần.
>
> Quy tắc: giá trị mặc định là **hằng số / literal** thì dùng `orElse`. Nó **tốn công tính** hoặc có side effect thì dùng `orElseGet`.

## 8. Ném exception với `orElseThrow()`

Method **`orElseThrow()`** tiếp nối `orElse()` và `orElseGet()`, và thêm một cách mới để xử lý khi không có giá trị.

Thay vì trả về giá trị mặc định khi không có giá trị được bọc, nó **ném exception**:

```java
@Test(expected = IllegalArgumentException.class)
public void whenOrElseThrowWorks_thenCorrect() {
    String nullName = null;
    String name = Optional.ofNullable(nullName).orElseThrow(
      IllegalArgumentException::new);
}
```

Method reference trong Java 8 rất tiện ở đây, để truyền vào constructor của exception.

**Java 10** giới thiệu phiên bản `orElseThrow()` **không đối số**, gọn hơn. Nếu `Optional` rỗng, nó ném `NoSuchElementException`:

```java
@Test(expected = NoSuchElementException.class)
public void whenNoArgOrElseThrowWorks_thenCorrect() {
    String nullName = null;
    String name = Optional.ofNullable(nullName).orElseThrow();
}
```

> 📝 Ghi chú của người dịch: trong code thật, nên kèm thông báo lỗi có ý nghĩa: `orElseThrow(() -> new IllegalArgumentException("User not found: " + id))`.

## 9. Lấy giá trị với `get()`

Cách cuối cùng để lấy giá trị được bọc là method **`get()`**:

```java
@Test
public void givenOptional_whenGetsValue_thenCorrect() {
    Optional<String> opt = Optional.of("baeldung");
    String name = opt.get();
    assertEquals("baeldung", name);
}
```

Tuy nhiên, khác với ba cách trước, `get()` chỉ trả về giá trị khi object được bọc khác `null`. Nếu không, nó ném `NoSuchElementException`:

```java
@Test(expected = NoSuchElementException.class)
public void givenOptionalWithNull_whenGetThrowsException_thenCorrect() {
    Optional<String> opt = Optional.ofNullable(null);
    String name = opt.get();
}
```

Đây là **nhược điểm lớn** của method `get()`. Lý tưởng là `Optional` nên giúp ta tránh những exception bất ngờ như vậy. Vì vậy, cách này đi ngược mục tiêu của `Optional` và có lẽ sẽ bị đánh dấu deprecated trong bản phát hành tương lai.

Vì vậy, nên dùng các biến thể khác, những cách cho phép ta chuẩn bị và xử lý tường minh trường hợp `null`.

> 📝 Ghi chú của người dịch: dự đoán "sẽ bị deprecated" chưa thành sự thật. Đã kiểm tra trên JDK 21, `Optional.get()` **không** có `@Deprecated`. Thay vào đó, Java 10 thêm `orElseThrow()` không đối số: **hành vi y hệt `get()`** nhưng tên nói rõ "có thể ném exception". Javadoc hiện nay khuyên dùng `orElseThrow()` thay cho `get()`.

## 10. Trả về có điều kiện với `filter()`

Ta có thể kiểm tra ngay giá trị được bọc bằng method **`filter`**. Nó nhận một **predicate** làm đối số và trả về một `Optional`. Nếu giá trị được bọc vượt qua kiểm tra của predicate, `Optional` được trả về nguyên vẹn.

Tuy nhiên, nếu predicate trả về `false`, nó sẽ trả về một `Optional` rỗng:

```java
@Test
public void whenOptionalFilterWorks_thenCorrect() {
    Integer year = 2016;
    Optional<Integer> yearOptional = Optional.of(year);
    boolean is2016 = yearOptional.filter(y -> y == 2016).isPresent();
    assertTrue(is2016);
    boolean is2017 = yearOptional.filter(y -> y == 2017).isPresent();
    assertFalse(is2017);
}
```

> 📝 Ghi chú của người dịch: `y == 2016` an toàn vì `y` là `Integer` so với literal `int`, nên Java **unbox** `y` rồi so số. Nếu so hai `Integer` với nhau bằng `==` thì lại là so **tham chiếu**, dễ cho kết quả sai (sẽ gặp ở bài 19, *Comparing Objects in Java*).

Method `filter` thường được dùng theo cách này để **loại bỏ** giá trị được bọc dựa trên một quy tắc định sẵn. Ta có thể dùng nó để loại email sai định dạng hay mật khẩu chưa đủ mạnh.

Hãy xem một ví dụ ý nghĩa hơn. Giả sử ta muốn mua modem, và chỉ quan tâm tới giá.

Ta nhận thông báo đẩy về giá modem từ một trang web và lưu chúng vào object:

```java
public class Modem {
    private Double price;

    public Modem(Double price) {
        this.price = price;
    }
    // getter và setter tiêu chuẩn
}
```

Sau đó ta đưa các object này vào một đoạn code chỉ có một mục đích: kiểm tra giá modem có nằm trong ngân sách không.

Đây là code **không dùng** `Optional`:

```java
public boolean priceIsInRange1(Modem modem) {
    boolean isInRange = false;

    if (modem != null && modem.getPrice() != null 
      && (modem.getPrice() >= 10 
        && modem.getPrice() <= 15)) {

        isInRange = true;
    }
    return isInRange;
}
```

Hãy để ý ta phải viết bao nhiêu code để làm việc này, đặc biệt là điều kiện `if`. Phần duy nhất của điều kiện `if` thực sự quan trọng với ứng dụng là kiểm tra khoảng giá ở cuối. Các kiểm tra còn lại chỉ để phòng thủ:

```java
@Test
public void whenFiltersWithoutOptional_thenCorrect() {
    assertTrue(priceIsInRange1(new Modem(10.0)));
    assertFalse(priceIsInRange1(new Modem(9.9)));
    assertFalse(priceIsInRange1(new Modem(null)));
    assertFalse(priceIsInRange1(new Modem(15.5)));
    assertFalse(priceIsInRange1(null));
}
```

Ngoài ra, sau một ngày dài, ta hoàn toàn có thể quên kiểm tra `null` mà không gặp lỗi biên dịch nào.

Giờ hãy xem phiên bản dùng `Optional#filter`:

```java
public boolean priceIsInRange2(Modem modem2) {
     return Optional.ofNullable(modem2)
       .map(Modem::getPrice)
       .filter(p -> p >= 10)
       .filter(p -> p <= 15)
       .isPresent();
 }
```

Lời gọi `map` chỉ đơn giản dùng để **biến đổi** một giá trị thành giá trị khác. Lưu ý thao tác này **không thay đổi** giá trị gốc.

Trong trường hợp này, ta lấy object giá từ class `Modem`. Ta sẽ xem chi tiết method `map()` ở phần tiếp theo.

> 📝 Ghi chú của người dịch: bài gốc viết nhầm là "class `Model`". Đúng là class `Modem`.

Trước hết, nếu truyền object `null` vào method này, ta không gặp vấn đề gì.

Thứ hai, logic duy nhất ta viết trong thân method đúng như tên method mô tả: **kiểm tra khoảng giá**. `Optional` lo phần còn lại:

```java
@Test
public void whenFiltersWithOptional_thenCorrect() {
    assertTrue(priceIsInRange2(new Modem(10.0)));
    assertFalse(priceIsInRange2(new Modem(9.9)));
    assertFalse(priceIsInRange2(new Modem(null)));
    assertFalse(priceIsInRange2(new Modem(15.5)));
    assertFalse(priceIsInRange2(null));
}
```

Cách trước hứa sẽ kiểm tra khoảng giá, nhưng phải làm nhiều hơn thế để chống lại sự mong manh vốn có của nó. Vì vậy, ta có thể dùng method `filter` để thay các câu lệnh `if` không cần thiết và loại bỏ giá trị không mong muốn.

> 📝 Ghi chú của người dịch: trường hợp `new Modem(null)` vẫn an toàn vì `map` có một tính chất quan trọng: nếu hàm biến đổi trả về `null`, `map` trả về **`Optional` rỗng** thay vì `Optional` chứa `null`. Đã chạy thử, `Optional.of("a").map(s -> null)` in ra `Optional.empty`.

## 11. Biến đổi giá trị với `map()`

Ở phần trước, ta đã xem cách chấp nhận hay loại bỏ một giá trị dựa trên bộ lọc.

Ta có thể dùng cú pháp tương tự để **biến đổi** giá trị của `Optional` bằng method **`map()`**:

```java
@Test
public void givenOptional_whenMapWorks_thenCorrect() {
    List<String> companyNames = Arrays.asList(
      "paypal", "oracle", "", "microsoft", "", "apple");
    Optional<List<String>> listOptional = Optional.of(companyNames);

    int size = listOptional
      .map(List::size)
      .orElse(0);
    assertEquals(6, size);
}
```

Trong ví dụ này, ta bọc một list các chuỗi vào `Optional`, rồi dùng method `map` để thực hiện một thao tác trên list bên trong. Thao tác ở đây là lấy kích thước của list.

Method `map` trả về **kết quả tính toán được bọc trong `Optional`**. Sau đó ta phải gọi một method phù hợp trên `Optional` trả về để lấy giá trị của nó.

Lưu ý: method `filter` chỉ đơn giản kiểm tra giá trị, và chỉ trả về `Optional` mô tả giá trị này nếu nó khớp với predicate cho trước. Nếu không thì trả về `Optional` rỗng. Còn method `map` lấy giá trị hiện có, tính toán với giá trị này, rồi trả về kết quả được bọc trong `Optional`:

```java
@Test
public void givenOptional_whenMapWorks_thenCorrect2() {
    String name = "baeldung";
    Optional<String> nameOptional = Optional.of(name);

    int len = nameOptional
     .map(String::length)
     .orElse(0);
    assertEquals(8, len);
}
```

Ta có thể nối `map` và `filter` với nhau để làm những việc mạnh hơn.

Giả sử ta muốn kiểm tra mật khẩu người dùng nhập vào có đúng không. Ta có thể làm sạch mật khẩu bằng phép biến đổi `map`, rồi kiểm tra tính đúng đắn bằng `filter`:

```java
@Test
public void givenOptional_whenMapWorksWithFilter_thenCorrect() {
    String password = " password ";
    Optional<String> passOpt = Optional.of(password);
    boolean correctPassword = passOpt.filter(
      pass -> pass.equals("password")).isPresent();
    assertFalse(correctPassword);

    correctPassword = passOpt
      .map(String::trim)
      .filter(pass -> pass.equals("password"))
      .isPresent();
    assertTrue(correctPassword);
}
```

Như ta thấy, nếu không làm sạch đầu vào trước, nó sẽ bị lọc bỏ. Trong khi người dùng có thể mặc định rằng khoảng trắng ở đầu và cuối không tính là đầu vào. Vì vậy, ta biến đổi mật khẩu "bẩn" thành mật khẩu sạch bằng `map` trước khi lọc bỏ mật khẩu sai.

> 📝 Ghi chú của người dịch: đây chỉ là ví dụ minh họa `map` + `filter`. Trong thực tế, **không** so sánh mật khẩu bằng `equals` với chuỗi gốc. Mật khẩu phải được lưu dưới dạng hash (BCrypt, Argon2…) và so bằng hàm kiểm tra của thư viện. Việc tự ý `trim` mật khẩu cũng là quyết định nghiệp vụ cần cân nhắc.

## 12. Biến đổi giá trị với `flatMap()`

Giống method `map()`, ta còn có method **`flatMap()`** để biến đổi giá trị. Khác biệt là `map` chỉ biến đổi giá trị khi chúng **chưa được bọc**, còn `flatMap` nhận một giá trị **đã được bọc** và mở nó ra trước khi biến đổi.

Trước đó, ta tạo các object `String` và `Integer` đơn giản để bọc trong `Optional`. Tuy nhiên, ta thường nhận các object này từ method truy cập (accessor) của một object phức tạp.

Để thấy rõ khác biệt, hãy xem object `Person` nhận thông tin của một người như tên, tuổi và mật khẩu:

```java
public class Person {
    private String name;
    private int age;
    private String password;

    public Optional<String> getName() {
        return Optional.ofNullable(name);
    }

    public Optional<Integer> getAge() {
        return Optional.ofNullable(age);
    }

    public Optional<String> getPassword() {
        return Optional.ofNullable(password);
    }

    // constructor và setter thông thường
}
```

> 📝 Ghi chú của người dịch: `getAge()` có vấn đề. Field `age` là kiểu nguyên thủy `int`, **không bao giờ `null`** (mặc định là `0`). Vì vậy `Optional.ofNullable(age)` (age được autobox thành `Integer`) **luôn có giá trị**. Đã chạy thử, `Optional.ofNullable(0).isPresent()` là `true`. Muốn biểu diễn "chưa biết tuổi" thì field phải là `Integer`, hoặc dùng `OptionalInt`.

Thông thường, ta tạo object như vậy và bọc nó trong `Optional`, giống như đã làm với `String`.

Hoặc nó có thể được trả về cho ta từ một lời gọi method khác:

```java
Person person = new Person("john", 26);
Optional<Person> personOptional = Optional.of(person);
```

Giờ hãy để ý rằng khi bọc một object `Person`, nó sẽ chứa các instance `Optional` **lồng nhau**:

```java
@Test
public void givenOptional_whenFlatMapWorks_thenCorrect2() {
    Person person = new Person("john", 26);
    Optional<Person> personOptional = Optional.of(person);

    Optional<Optional<String>> nameOptionalWrapper  
      = personOptional.map(Person::getName);
    Optional<String> nameOptional  
      = nameOptionalWrapper.orElseThrow(IllegalArgumentException::new);
    String name1 = nameOptional.orElse("");
    assertEquals("john", name1);

    String name = personOptional
      .flatMap(Person::getName)
      .orElse("");
    assertEquals("john", name);
}
```

Ở đây, ta cố lấy thuộc tính `name` của object `Person` để kiểm tra.

Hãy để ý cách ta làm việc này bằng method `map()` ở câu lệnh thứ ba, rồi xem cách làm điều tương tự bằng method `flatMap()` sau đó.

Method reference `Person::getName` tương tự lời gọi `String::trim` ở phần trước khi làm sạch mật khẩu.

Khác biệt duy nhất là `getName()` trả về `Optional` chứ không phải `String` như thao tác `trim()`. Điều này, cộng với việc phép biến đổi `map` bọc kết quả trong `Optional`, dẫn tới `Optional` **lồng nhau**.

Vì vậy, khi dùng method `map()`, ta cần thêm một lời gọi để lấy giá trị trước khi dùng giá trị đã biến đổi. Bằng cách đó, lớp bọc `Optional` sẽ được gỡ bỏ. Thao tác này được thực hiện **ngầm** khi dùng `flatMap`.

> 📝 Ghi chú của người dịch: quy tắc nhớ nhanh: hàm biến đổi trả về **giá trị thường** (`String`, `int`…) thì dùng `map`. Hàm trả về **`Optional`** thì dùng `flatMap`, để tránh `Optional<Optional<...>>`.

## 13. Nối chuỗi các `Optional` trong Java 8

Đôi khi, ta cần lấy `Optional` **không rỗng đầu tiên** trong một số object `Optional`. Trong trường hợp đó, sẽ rất tiện nếu có method kiểu `orElseOptional()`. Đáng tiếc là Java 8 không hỗ trợ trực tiếp thao tác này.

Trước hết, hãy giới thiệu vài method sẽ dùng trong phần này:

```java
private Optional<String> getEmpty() {
    return Optional.empty();
}

private Optional<String> getHello() {
    return Optional.of("hello");
}

private Optional<String> getBye() {
    return Optional.of("bye");
}

private Optional<String> createOptional(String input) {
    if (input == null || "".equals(input) || "empty".equals(input)) {
        return Optional.empty();
    }
    return Optional.of(input);
}
```

Để nối nhiều object `Optional` và lấy cái không rỗng đầu tiên trong Java 8, ta có thể dùng Stream API:

```java
@Test
public void givenThreeOptionals_whenChaining_thenFirstNonEmptyIsReturned() {
    Optional<String> found = Stream.of(getEmpty(), getHello(), getBye())
      .filter(Optional::isPresent)
      .map(Optional::get)
      .findFirst();
    
    assertEquals(getHello(), found);
}
```

Nhược điểm của cách này là **mọi** method `get` của ta luôn được gọi, bất kể `Optional` không rỗng xuất hiện ở đâu trong Stream.

Nếu muốn tính **lười** (lazy) các method truyền vào `Stream.of()`, ta cần dùng method reference và interface `Supplier`:

```java
@Test
public void givenThreeOptionals_whenChaining_thenFirstNonEmptyIsReturnedAndRestNotEvaluated() {
    Optional<String> found =
      Stream.<Supplier<Optional<String>>>of(this::getEmpty, this::getHello, this::getBye)
        .map(Supplier::get)
        .filter(Optional::isPresent)
        .map(Optional::get)
        .findFirst();

    assertEquals(getHello(), found);
}
```

Trong trường hợp cần dùng method có đối số, ta phải dùng biểu thức lambda:

```java
@Test
public void givenTwoOptionalsReturnedByOneArgMethod_whenChaining_thenFirstNonEmptyIsReturned() {
    Optional<String> found = Stream.<Supplier<Optional<String>>>of(
      () -> createOptional("empty"),
      () -> createOptional("hello")
    )
      .map(Supplier::get)
      .filter(Optional::isPresent)
      .map(Optional::get)
      .findFirst();

    assertEquals(createOptional("hello"), found);
}
```

Thường thì ta muốn trả về giá trị mặc định khi mọi `Optional` trong chuỗi đều rỗng. Ta làm được việc này chỉ bằng cách thêm lời gọi `orElse()` hoặc `orElseGet()`:

```java
@Test
public void givenTwoEmptyOptionals_whenChaining_thenDefaultIsReturned() {
    String found = Stream.<Supplier<Optional<String>>>of(
      () -> createOptional("empty"),
      () -> createOptional("empty")
    )
      .map(Supplier::get)
      .filter(Optional::isPresent)
      .map(Optional::get)
      .findFirst()
      .orElseGet(() -> "default");

    assertEquals("default", found);
}
```

> 📝 Ghi chú của người dịch: từ **Java 9** trở đi, phần này đơn giản hơn nhiều. Method `or()` (mục 14.1) chính là `orElseOptional()` mà bài mong muốn, và nó cũng lười:
>
> ```java
> Optional<String> found = getEmpty()
>     .or(this::getHello)
>     .or(this::getBye);   // getBye() không được gọi
> ```
>
> Còn trong Stream, cặp `.filter(Optional::isPresent).map(Optional::get)` có thể thay bằng `.flatMap(Optional::stream)` (mục 14.3).

## 14. Các method mới của `Optional` trong JDK 9

Java 9 thêm nhiều method mới vào API của `Optional`:

- method `or()` để cung cấp một supplier tạo `Optional` thay thế
- method `ifPresentOrElse()` cho phép chạy một hành động nếu `Optional` có giá trị, hoặc hành động khác nếu không
- method `stream()` để chuyển `Optional` thành `Stream`

Hãy xem chi tiết từng method trong các đoạn sau.

### 14.1. Method `or()`

Đôi khi, khi `Optional` rỗng, ta muốn chạy một hành động khác cũng trả về `Optional`.

Trước JDK 9, class `Optional` chỉ có method `orElse()` và `orElseGet()`, nhưng cả hai đều phải trả về giá trị **đã mở bọc**.

Java 9 giới thiệu method **`or()`**, trả về một `Optional` khác **một cách lười** nếu `Optional` của ta rỗng. Nếu `Optional` đầu tiên có giá trị, lambda truyền vào `or()` sẽ không được gọi, và giá trị sẽ không được tính và trả về:

```java
@Test
public void givenOptional_whenPresent_thenShouldTakeAValueFromIt() {
    //given
    String expected = "properValue";
    Optional<String> value = Optional.of(expected);
    Optional<String> defaultValue = Optional.of("default");

    //when
    Optional<String> result = value.or(() -> defaultValue);

    //then
    assertThat(result.get()).isEqualTo(expected);
}
```

Trong trường hợp `Optional` rỗng, kết quả trả về sẽ giống `defaultValue`:

```java
@Test
public void givenOptional_whenEmpty_thenShouldTakeAValueFromOr() {
    // given
    String defaultString = "default";
    Optional<String> value = Optional.empty();
    Optional<String> defaultValue = Optional.of(defaultString);

    // when
    Optional<String> result = value.or(() -> defaultValue);

    // then
    assertThat(result.get()).isEqualTo(defaultString);
}
```

### 14.2. Method `ifPresentOrElse()`

Khi có một instance `Optional`, ta thường muốn chạy một hành động cụ thể trên giá trị bên trong. Mặt khác, nếu `Optional` rỗng, ta muốn ghi log hoặc theo dõi sự kiện đó bằng cách tăng một chỉ số đo (metric) nào đó.

Method **`ifPresentOrElse()`** được tạo ra chính cho những tình huống như vậy. Ta truyền vào một `Consumer` sẽ được gọi nếu `Optional` có giá trị, và một `Runnable` sẽ được chạy nếu `Optional` rỗng.

Giả sử ta có một `Optional` có giá trị và muốn tăng một bộ đếm cụ thể nếu có giá trị:

```java
@Test
public void givenOptional_whenPresent_thenShouldExecuteProperCallback() {
    // given
    Optional<String> value = Optional.of("properValue");
    AtomicInteger successCounter = new AtomicInteger(0);
    AtomicInteger onEmptyOptionalCounter = new AtomicInteger(0);

    // when
    value.ifPresentOrElse(
      v -> successCounter.incrementAndGet(), 
      onEmptyOptionalCounter::incrementAndGet);

    // then
    assertThat(successCounter.get()).isEqualTo(1);
    assertThat(onEmptyOptionalCounter.get()).isEqualTo(0);
}
```

Lưu ý: callback truyền vào làm đối số thứ hai **không được chạy**.

Trong trường hợp `Optional` rỗng, callback thứ hai được chạy:

```java
@Test
public void givenOptional_whenNotPresent_thenShouldExecuteProperCallback() {
    // given
    Optional<String> value = Optional.empty();
    AtomicInteger successCounter = new AtomicInteger(0);
    AtomicInteger onEmptyOptionalCounter = new AtomicInteger(0);

    // when
    value.ifPresentOrElse(
      v -> successCounter.incrementAndGet(), 
      onEmptyOptionalCounter::incrementAndGet);

    // then
    assertThat(successCounter.get()).isEqualTo(0);
    assertThat(onEmptyOptionalCounter.get()).isEqualTo(1);
}
```

> 📝 Ghi chú của người dịch: test dùng `AtomicInteger` thay cho `int` vì biến cục bộ dùng trong lambda phải là **effectively final** (xem bài `15 - The final Keyword in Java.md`). Ta không thể viết `count++` trong lambda, nhưng gọi method trên object `final` thì được.

### 14.3. Method `stream()`

Method cuối cùng được thêm vào class `Optional` trong Java 9 là method **`stream()`**.

Java có Stream API rất trôi chảy và thanh lịch, thao tác được trên collection và tận dụng nhiều khái niệm lập trình hàm. Phiên bản Java mới nhất giới thiệu method `stream()` trên class `Optional`, cho phép ta xem instance `Optional` như một `Stream`.

Giả sử ta có một `Optional` có giá trị và gọi method `stream()` trên nó. Việc này tạo ra một `Stream` **một phần tử**, trên đó ta dùng được mọi method có trong Stream API:

```java
@Test
public void givenOptionalOfSome_whenToStream_thenShouldTreatItAsOneElementStream() {
    // given
    Optional<String> value = Optional.of("a");

    // when
    List<String> collect = value.stream().map(String::toUpperCase).collect(Collectors.toList());

    // then
    assertThat(collect).hasSameElementsAs(List.of("A"));
}
```

Mặt khác, nếu `Optional` không có giá trị, gọi `stream()` trên nó sẽ tạo một `Stream` **rỗng**:

```java
@Test
public void givenOptionalOfNone_whenToStream_thenShouldTreatItAsZeroElementStream() {
    // given
    Optional<String> value = Optional.empty();

    // when
    List<String> collect = value.stream()
      .map(String::toUpperCase)
      .collect(Collectors.toList());

    // then
    assertThat(collect).isEmpty();
}
```

Giờ ta có thể lọc Stream các `Optional` một cách nhanh chóng.

Thao tác trên Stream rỗng không gây ảnh hưởng gì, nhưng nhờ method `stream()`, giờ ta có thể nối API của `Optional` với Stream API. Điều này cho phép viết code thanh lịch và trôi chảy hơn.

## 15. Dùng sai `Optional`

Cuối cùng, hãy xem một cách dùng `Optional` hấp dẫn nhưng **nguy hiểm**: truyền tham số `Optional` vào method.

Hãy tưởng tượng ta có một list các object `Person` và muốn một method tìm trong list đó những người có tên cho trước. Ngoài ra, ta muốn method đó chỉ lấy những người có tuổi tối thiểu nào đó, nếu tuổi được chỉ định.

Vì tham số này là tùy chọn, ta có thể viết method như sau:

```java
public static List<Person> search(List<Person> people, String name, Optional<Integer> age) {
    // Kiểm tra null cho people và name
    return people.stream()
        .filter(p -> p.getName().equals(name))
        .filter(p -> p.getAge().get() >= age.orElse(0))
        .collect(Collectors.toList());
}
```

Rồi ta phát hành method, và một lập trình viên khác thử dùng nó:

```java
someObject.search(people, "Peter", null);
```

Giờ lập trình viên đó chạy code và gặp `NullPointerException`. Thế là ta phải kiểm tra `null` cho tham số optional của mình, điều đi ngược mục đích ban đầu: tránh đúng loại tình huống này.

> 📝 Ghi chú của người dịch: đã chạy thử, gọi `orElse(0)` trên một biến `Optional<Integer>` bằng `null` ném `NullPointerException`. Bản thân biến `Optional` cũng có thể là `null`, nên nó không bảo vệ được gì khi dùng làm tham số.
>
> Một chi tiết khác: với class `Person` ở mục 12, `p.getName()` trả về `Optional<String>`, nên `p.getName().equals(name)` (so `Optional` với `String`) **luôn là `false`**. Đoạn code này ngầm giả định một class `Person` khác, có `getName()` trả về `String`.

Đây là vài cách có thể xử lý tốt hơn:

```java
public static List<Person> search(List<Person> people, String name, Integer age) {
    // Kiểm tra null cho people và name
    final Integer ageFilter = age != null ? age : 0;

    return people.stream()
        .filter(p -> p.getName().equals(name))
        .filter(p -> p.getAge().get() >= ageFilter)
        .collect(Collectors.toList());
}
```

Ở đây, tham số vẫn là tùy chọn, nhưng ta xử lý nó chỉ bằng **một lần kiểm tra**.

Một cách khác là tạo **hai method overload**:

```java
public static List<Person> search(List<Person> people, String name) {
    return doSearch(people, name, 0);
}

public static List<Person> search(List<Person> people, String name, int age) {
    return doSearch(people, name, age);
}

private static List<Person> doSearch(List<Person> people, String name, int age) {
    // Kiểm tra null cho people và name
    return people.stream()
        .filter(p -> p.getName().equals(name))
        .filter(p -> p.getAge().get().intValue() >= age)
        .collect(Collectors.toList());
}
```

Bằng cách đó, ta cung cấp một API rõ ràng với hai method làm hai việc khác nhau (dù chúng dùng chung phần cài đặt).

Vậy là có những giải pháp để tránh dùng `Optional` làm tham số method. Ý đồ của Java khi phát hành `Optional` là dùng nó làm **kiểu trả về**, qua đó báo rằng method có thể trả về giá trị rỗng. Thực tế, việc dùng `Optional` làm tham số method thậm chí còn bị một số công cụ kiểm tra code khuyên tránh.

> 📝 Ghi chú của người dịch: cách dùng overload chính là kỹ thuật ở bài `10 - Method Overloading and Overriding in Java.md`. `ageFilter` khai báo `final` cho rõ ý, nhưng thực ra chỉ cần effectively final là đủ để dùng trong lambda.

## 16. `Optional` và serialization

Như đã bàn ở trên, `Optional` được thiết kế để dùng làm kiểu trả về. **Không nên** dùng nó làm kiểu của field.

Ngoài ra, dùng `Optional` trong một class serializable sẽ gây ra `NotSerializableException`. Bài *Java Optional as Return Type* bàn kỹ hơn về vấn đề serialization.

Và trong bài *Using Optional With Jackson*, Baeldung giải thích chuyện gì xảy ra khi serialize field `Optional`, kèm vài cách xử lý để đạt kết quả mong muốn.

> 📝 Ghi chú của người dịch: đã chạy thử, serialize một class `implements Serializable` có field `Optional<String>` thì nhận được `java.io.NotSerializableException: java.util.Optional`. Cách thường dùng: lưu field dạng thường (có thể `null`), và chỉ trả về `Optional` ở getter: `return Optional.ofNullable(field);`, đúng như class `Person` ở mục 12.

## 17. Kết luận

Trong bài này, ta đã tìm hiểu hầu hết các tính năng quan trọng của class `Optional` trong Java 8.

Ta đã lướt qua vài lý do để chọn dùng `Optional` thay cho kiểm tra `null` tường minh và kiểm tra đầu vào.

Ta cũng học cách lấy giá trị của `Optional`, hoặc giá trị mặc định nếu rỗng, bằng các method `get()`, `orElse()` và `orElseGet()` (và thấy khác biệt quan trọng giữa hai method sau).

Sau đó ta xem cách biến đổi hoặc lọc `Optional` bằng `map()`, `flatMap()` và `filter()`. Ta đã bàn về API trôi chảy (fluent) mà `Optional` cung cấp, cho phép nối các method khác nhau một cách dễ dàng.

Cuối cùng, ta thấy vì sao dùng `Optional` làm tham số method là ý tưởng tồi và cách tránh nó.

## Tóm tắt nhanh

| Method | Phiên bản | Dùng khi |
|---|---|---|
| `of(x)` / `ofNullable(x)` / `empty()` | 8 | Tạo `Optional`. `of(null)` ném NPE |
| `isPresent()` / `isEmpty()` | 8 / 11 | Kiểm tra có giá trị |
| `ifPresent(c)` / `ifPresentOrElse(c, r)` | 8 / 9 | Chạy hành động khi có (hoặc không có) giá trị |
| `orElse(v)` | 8 | Mặc định rẻ (hằng số). **Luôn tính `v`** |
| `orElseGet(s)` | 8 | Mặc định tốn công. Chỉ gọi khi rỗng |
| `orElseThrow()` / `orElseThrow(s)` | 10 / 8 | Rỗng là lỗi. Ưu tiên hơn `get()` |
| `map` / `flatMap` / `filter` | 8 | Biến đổi / gỡ lồng / lọc |
| `or(s)` / `stream()` | 9 | Nối chuỗi `Optional` / chuyển sang Stream |
| **Không nên** | | Dùng làm tham số method, field, hay phần tử serialize |
