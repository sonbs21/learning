# Lập trình hàm trong Java

> Nguồn: [Functional Programming in Java – Baeldung](https://www.baeldung.com/java-functional-programming) (cập nhật lần cuối: 2/1/2026)

## 1. Tổng quan

Trong bài này, ta sẽ tìm hiểu các nguyên lý cốt lõi của mô hình **lập trình hàm** (functional programming) và cách thực hành chúng trong ngôn ngữ Java.

Ta cũng sẽ xem một số kỹ thuật lập trình hàm nâng cao.

Điều này giúp ta đánh giá lợi ích mà lập trình hàm mang lại, đặc biệt là trong Java.

## 2. Lập trình hàm là gì?

Về cơ bản, lập trình hàm là một phong cách viết chương trình coi việc tính toán là **đánh giá các hàm toán học**.

Trong toán học, hàm là một biểu thức liên hệ một tập đầu vào với một tập đầu ra.

Quan trọng là, **đầu ra của hàm chỉ phụ thuộc vào đầu vào**. Thú vị hơn, ta có thể **kết hợp** (compose) hai hay nhiều hàm để được một hàm mới.

### 2.1. Lambda Calculus

Để hiểu vì sao các định nghĩa và tính chất của hàm toán học lại quan trọng trong lập trình, ta cần quay ngược thời gian một chút.

Vào những năm 1930, nhà toán học Alonzo Church phát triển một hệ thống hình thức để biểu diễn tính toán dựa trên **trừu tượng hoá hàm** (function abstraction). Mô hình tính toán phổ quát này được gọi là **lambda calculus** (phép tính lambda).

Lambda calculus có ảnh hưởng to lớn tới lý thuyết ngôn ngữ lập trình, đặc biệt là các ngôn ngữ lập trình hàm. Thông thường, ngôn ngữ lập trình hàm hiện thực hoá lambda calculus.

Vì lambda calculus tập trung vào kết hợp hàm, các ngôn ngữ lập trình hàm cung cấp những cách biểu đạt mạnh mẽ để xây dựng phần mềm bằng kết hợp hàm.

### 2.2. Phân loại mô hình lập trình

Tất nhiên, lập trình hàm không phải phong cách lập trình duy nhất. Nói chung, các phong cách lập trình có thể chia thành hai mô hình: **mệnh lệnh** (imperative) và **khai báo** (declarative).

Cách tiếp cận **mệnh lệnh** định nghĩa chương trình là một chuỗi câu lệnh làm thay đổi trạng thái chương trình cho tới khi đạt trạng thái cuối.

**Lập trình thủ tục** (procedural) là một dạng lập trình mệnh lệnh, trong đó ta xây dựng chương trình bằng các thủ tục hay chương trình con. Một mô hình phổ biến là **Lập trình hướng đối tượng (OOP)**, mở rộng các khái niệm của lập trình thủ tục.

Ngược lại, cách tiếp cận **khai báo** biểu đạt logic của tính toán mà không mô tả luồng điều khiển dưới dạng chuỗi câu lệnh.

Nói đơn giản, trọng tâm của cách khai báo là định nghĩa chương trình **cần đạt được gì** thay vì **làm thế nào**. Lập trình hàm là một nhánh con của lập trình khai báo.

Các nhóm này còn có các nhóm con nữa, và cách phân loại khá phức tạp, nhưng ta sẽ không đi sâu trong bài này.

### 2.3. Phân loại ngôn ngữ lập trình

Giờ ta xem các ngôn ngữ lập trình được chia thế nào dựa trên mức hỗ trợ lập trình hàm.

Ngôn ngữ **thuần hàm** (pure functional), như Haskell, chỉ cho phép chương trình thuần hàm.

Các ngôn ngữ khác cho phép cả chương trình hàm lẫn thủ tục, được coi là ngôn ngữ hàm **không thuần** (impure). Nhiều ngôn ngữ thuộc nhóm này, gồm Scala, Kotlin và Java.

Cần hiểu rằng phần lớn các ngôn ngữ phổ biến hiện nay là ngôn ngữ đa dụng, nên chúng thường hỗ trợ nhiều mô hình lập trình.

## 3. Các nguyên lý và khái niệm nền tảng

Phần này trình bày một số nguyên lý cơ bản của lập trình hàm và cách áp dụng chúng trong Java.

Lưu ý rằng nhiều tính năng ta sẽ dùng không phải lúc nào cũng có trong Java; nên dùng **Java 8 trở lên** để thực hành lập trình hàm hiệu quả.

### 3.1. Hàm hạng nhất và hàm bậc cao

Một ngôn ngữ được gọi là có **hàm hạng nhất** (first-class function) nếu nó coi hàm là "công dân hạng nhất".

Nghĩa là hàm được hỗ trợ mọi thao tác thường có với các thực thể khác, gồm: gán hàm vào biến, truyền hàm làm đối số cho hàm khác, và trả hàm về làm giá trị từ hàm khác.

Tính chất này cho phép định nghĩa **hàm bậc cao** (higher-order function) trong lập trình hàm. Hàm bậc cao có thể nhận hàm làm đối số và trả về hàm làm kết quả. Điều này mở ra nhiều kỹ thuật lập trình hàm như kết hợp hàm (function composition) và currying.

Theo truyền thống, Java chỉ cho phép truyền hàm thông qua các cấu trúc như functional interface hoặc anonymous inner class. Functional interface có đúng một method abstract và còn được gọi là interface **SAM** (Single Abstract Method).

Giả sử ta cần cung cấp một comparator tuỳ chỉnh cho method `Collections.sort`:

```java
Collections.sort(numbers, new Comparator<Integer>() {
    @Override
    public int compare(Integer n1, Integer n2) {
        return n1.compareTo(n2);
    }
});
```

Như ta thấy, đây là kỹ thuật rườm rà và dài dòng, chắc chắn không khuyến khích lập trình viên áp dụng lập trình hàm.

May mắn thay, Java 8 mang đến nhiều tính năng mới giúp việc này dễ hơn, như **lambda expression**, **method reference** và các **functional interface định sẵn**.

Hãy xem lambda expression giúp ta làm cùng việc đó thế nào:

```java
Collections.sort(numbers, (n1, n2) -> n1.compareTo(n2));
```

Cách này chắc chắn ngắn gọn và dễ hiểu hơn.

Tuy nhiên, lưu ý rằng dù điều này tạo cảm giác ta đang dùng hàm như công dân hạng nhất trong Java, thực tế **không phải vậy**.

Đằng sau cú pháp gọn của lambda, Java vẫn bọc chúng vào functional interface. Vì vậy, Java coi một lambda expression là một **`Object`**, mới chính là công dân hạng nhất thật sự trong Java.

> 📝 Ghi chú của người dịch: comparator này chỉ là thứ tự tự nhiên, nên ngắn nhất là `numbers.sort(Comparator.naturalOrder())` hoặc `Collections.sort(numbers)`. Nếu cần lambda, method reference `Integer::compareTo` cũng được. Xem thêm bài 21 về các functional interface có sẵn.

### 3.2. Hàm thuần (Pure Function)

Định nghĩa **hàm thuần** nhấn mạnh rằng hàm thuần chỉ nên trả về giá trị dựa trên đối số và **không có side effect** (tác dụng phụ).

Điều này nghe có vẻ trái ngược với mọi best practice trong Java.

Là ngôn ngữ hướng đối tượng, Java khuyến nghị **đóng gói** (encapsulation) là thực hành lập trình cốt lõi. Nó khuyến khích ẩn trạng thái bên trong của object và chỉ công bố các method cần thiết để truy cập và sửa đổi trạng thái. Vì vậy, các method này không phải hàm thuần theo nghĩa chặt chẽ.

Tất nhiên, đóng gói và các nguyên lý hướng đối tượng khác chỉ là khuyến nghị, không bắt buộc trong Java.

Thực tế, gần đây các lập trình viên bắt đầu nhận ra giá trị của việc định nghĩa trạng thái bất biến và method không có side effect.

Giả sử ta muốn tính tổng tất cả các số vừa sắp xếp:

```java
Integer sum(List<Integer> numbers) {
    return numbers.stream().collect(Collectors.summingInt(Integer::intValue));
}
```

Method này chỉ phụ thuộc vào đối số nhận được, nên nó **tất định** (deterministic). Hơn nữa, nó không tạo ra side effect nào.

Side effect có thể là bất cứ thứ gì ngoài hành vi dự định của method. Ví dụ, side effect có thể đơn giản như cập nhật trạng thái local hay global, hoặc lưu vào database trước khi trả về giá trị. (Những người theo chủ nghĩa thuần tuý còn coi cả việc ghi log là side effect.)

Vậy xử lý các side effect chính đáng thế nào? Ví dụ, ta có thể cần lưu kết quả vào database vì lý do thực sự. Lập trình hàm có những kỹ thuật để xử lý side effect mà vẫn giữ được hàm thuần.

Ta sẽ bàn về một vài kỹ thuật ở các phần sau.

> 📝 Ghi chú của người dịch: cách viết gọn hơn là `numbers.stream().mapToInt(Integer::intValue).sum()`. Lưu ý "thuần" ở đây còn ngầm giả định `numbers` **không bị thread khác sửa** trong lúc tính; nếu list là mutable và bị sửa đồng thời, kết quả không còn tất định.

### 3.3. Tính bất biến (Immutability)

**Tính bất biến** là một trong các nguyên lý cốt lõi của lập trình hàm, chỉ tính chất một thực thể **không thể bị sửa đổi sau khi được tạo**.

Trong ngôn ngữ lập trình hàm, điều này được hỗ trợ ngay ở mức thiết kế ngôn ngữ. Nhưng trong Java, ta phải tự quyết định tạo cấu trúc dữ liệu bất biến.

Lưu ý rằng bản thân Java cung cấp sẵn một số kiểu bất biến, ví dụ `String`. Điều này chủ yếu vì lý do bảo mật, vì ta dùng `String` rất nhiều trong việc nạp class (class loading) và làm key trong các cấu trúc dữ liệu dựa trên hash. Còn có các kiểu bất biến có sẵn khác như các wrapper của kiểu primitive và các kiểu toán học.

Nhưng còn các cấu trúc dữ liệu ta tự tạo trong Java thì sao? Tất nhiên chúng không bất biến mặc định, và ta phải thay đổi vài thứ để đạt được tính bất biến.

Dùng từ khoá `final` là một trong số đó, nhưng chưa dừng ở đó:

```java
public class ImmutableData {
    private final String someData;
    private final AnotherImmutableData anotherImmutableData;
    public ImmutableData(final String someData, final AnotherImmutableData anotherImmutableData) {
        this.someData = someData;
        this.anotherImmutableData = anotherImmutableData;
    }
    public String getSomeData() {
        return someData;
    }
    public AnotherImmutableData getAnotherImmutableData() {
        return anotherImmutableData;
    }
}

public class AnotherImmutableData {
    private final Integer someOtherData;
    public AnotherImmutableData(final Integer someData) {
        this.someOtherData = someData;
    }
    public Integer getSomeOtherData() {
        return someOtherData;
    }
}
```

Lưu ý rằng ta phải tuân thủ nghiêm ngặt vài quy tắc:

- Mọi field của cấu trúc dữ liệu bất biến phải là bất biến.
- Điều này cũng phải áp dụng cho mọi kiểu lồng bên trong và các collection (kể cả những gì chúng chứa).
- Nên có một hoặc nhiều constructor để khởi tạo khi cần.
- Chỉ nên có các method truy cập (accessor), lý tưởng là không có side effect.

Không dễ làm đúng hoàn toàn mọi lúc, đặc biệt khi cấu trúc dữ liệu bắt đầu phức tạp.

Tuy nhiên, một số thư viện bên ngoài giúp làm việc với dữ liệu bất biến trong Java dễ hơn. Ví dụ, **Immutables** và **Project Lombok** cung cấp các framework sẵn dùng để định nghĩa cấu trúc dữ liệu bất biến trong Java.

> 📝 Ghi chú của người dịch:
> - Bài thiếu một quy tắc quan trọng: class bất biến nên là **`final`** (hoặc chỉ có constructor private). Nếu không, subclass có thể thêm field mutable hoặc override getter, và lúc đó object kiểu `ImmutableData` không còn thật sự bất biến (xem bài 15 về `final`).
> - Với collection, `final List<String>` chỉ cố định **tham chiếu**, nội dung list vẫn sửa được. Phải sao chép phòng thủ bằng `List.copyOf(...)` trong constructor.
> - Từ **Java 16**, **`record`** (bài 16) làm gần hết việc trên mà không cần thư viện ngoài: `record ImmutableData(String someData, AnotherImmutableData anotherImmutableData) {}` cho class `final`, field `private final`, constructor, accessor, `equals`/`hashCode`/`toString`. Record vẫn chỉ bất biến **nông** (shallow).

### 3.4. Tính minh bạch tham chiếu (Referential Transparency)

**Referential transparency** có lẽ là một trong những nguyên lý khó hiểu hơn của lập trình hàm, nhưng khái niệm thì khá đơn giản.

Ta gọi một biểu thức là **minh bạch tham chiếu** nếu việc **thay nó bằng giá trị tương ứng không ảnh hưởng tới hành vi của chương trình**.

Điều này cho phép các kỹ thuật mạnh mẽ trong lập trình hàm như hàm bậc cao và đánh giá lười (lazy evaluation).

Để hiểu rõ hơn, hãy xem ví dụ:

```java
public class SimpleData {
    private Logger logger = Logger.getGlobal();
    private String data;
    public String getData() {
        logger.log(Level.INFO, "Get data called for SimpleData");
        return data;
    }
    public SimpleData setData(String data) {
        logger.log(Level.INFO, "Set data called for SimpleData");
        this.data = data;
        return this;
    }
}
```

Đây là một class POJO điển hình trong Java, nhưng ta muốn xem liệu nó có minh bạch tham chiếu không.

Hãy xem các câu lệnh sau:

```java
String data = new SimpleData().setData("Baeldung").getData();
logger.log(Level.INFO, new SimpleData().setData("Baeldung").getData());
logger.log(Level.INFO, data);
logger.log(Level.INFO, "Baeldung");
```

Ba lời gọi `logger` tương đương về ngữ nghĩa nhưng **không minh bạch tham chiếu**.

Lời gọi đầu tiên không minh bạch tham chiếu vì nó tạo ra side effect. Nếu ta thay lời gọi này bằng giá trị của nó như ở lời gọi thứ ba, ta sẽ mất các dòng log.

Lời gọi thứ hai cũng không minh bạch tham chiếu vì `SimpleData` là mutable. Một lời gọi `data.setData` ở bất kỳ đâu trong chương trình sẽ khiến khó thay nó bằng giá trị của nó.

Vì vậy, để có tính minh bạch tham chiếu, ta cần các hàm **thuần** và **bất biến**. Đây là hai điều kiện tiên quyết ta đã bàn ở trên.

Một hệ quả thú vị của tính minh bạch tham chiếu là ta tạo ra code **không phụ thuộc ngữ cảnh**. Nói cách khác, ta có thể chạy chúng theo bất kỳ thứ tự và ngữ cảnh nào, mở ra nhiều khả năng tối ưu hoá.

> 📝 Ghi chú của người dịch: đoạn giải thích trong bài gốc khá rối, nên đọc theo cách sau:
> - "Lời gọi đầu tiên/thứ hai" ở đây thực chất là **biểu thức** `new SimpleData().setData("Baeldung").getData()` (xuất hiện ở dòng 1 và dòng 2), không phải bản thân lời gọi `logger.log`. Biểu thức đó có giá trị `"Baeldung"`, nhưng thay nó bằng `"Baeldung"` (như dòng 4) thì **mất hai dòng log** "Set data…/Get data…". Hành vi thay đổi, nên nó không minh bạch tham chiếu.
> - Câu "một lời gọi `data.setData`" không khớp với code: biến `data` trong đoạn trên là `String`, không có method `setData`. Ý tác giả là: nếu giữ một object `SimpleData` rồi ai đó gọi `setData(...)` trên nó, thì `getData()` lúc sau trả giá trị khác, nên không thể thay `getData()` bằng một giá trị cố định.

## 4. Các kỹ thuật lập trình hàm

Các nguyên lý lập trình hàm ở trên cho phép ta dùng nhiều kỹ thuật để hưởng lợi từ lập trình hàm.

Trong phần này, ta sẽ xem một số kỹ thuật phổ biến và cách cài đặt chúng trong Java.

### 4.1. Kết hợp hàm (Function Composition)

**Kết hợp hàm** là việc xây dựng hàm phức tạp bằng cách kết hợp các hàm đơn giản hơn.

Trong Java, điều này chủ yếu đạt được nhờ functional interface, là kiểu đích (target type) cho lambda expression và method reference.

Thông thường, bất kỳ interface nào có một method abstract duy nhất đều có thể dùng làm functional interface. Nên ta có thể tự định nghĩa functional interface khá dễ dàng.

Tuy nhiên, Java 8 cung cấp sẵn nhiều functional interface cho các trường hợp khác nhau trong package `java.util.function`.

Nhiều functional interface trong số này hỗ trợ kết hợp hàm qua các default method và static method. Hãy lấy interface `Function` để hiểu rõ hơn.

`Function` là một functional interface đơn giản và generic, nhận một đối số và trả về một kết quả.

Nó cũng cung cấp hai default method, **`compose`** và **`andThen`**, giúp ta kết hợp hàm:

```java
Function<Double, Double> log = (value) -> Math.log(value);
Function<Double, Double> sqrt = (value) -> Math.sqrt(value);
Function<Double, Double> logThenSqrt = sqrt.compose(log);
logger.log(Level.INFO, String.valueOf(logThenSqrt.apply(3.14)));
// Output: 1.06
Function<Double, Double> sqrtThenLog = sqrt.andThen(log);
logger.log(Level.INFO, String.valueOf(sqrtThenLog.apply(3.14)));
// Output: 0.57
```

Cả hai method đều cho phép kết hợp nhiều hàm thành một hàm duy nhất nhưng có ngữ nghĩa khác nhau. Trong khi `compose` áp dụng hàm truyền vào đối số **trước**, rồi mới tới hàm mà nó được gọi trên đó, thì `andThen` làm điều ngược lại.

Nhiều functional interface khác có các method thú vị để kết hợp hàm, như các default method `and`, `or` và `negate` trong interface `Predicate`. Trong khi các functional interface này nhận một đối số, có các phiên bản hai tham số như `BiFunction` và `BiPredicate`.

> 📝 Ghi chú của người dịch: đã chạy thử, giá trị thật là `1.0696835045564468` và `0.572111399960081`. Output trong bài là **đã làm tròn** cho dễ đọc; `String.valueOf(double)` in đầy đủ chữ số, và `1.0696…` làm tròn đúng ra là `1.07` chứ không phải `1.06` (bài cắt bớt chứ không làm tròn).

### 4.2. Monad

Nhiều khái niệm lập trình hàm bắt nguồn từ **Lý thuyết phạm trù** (Category Theory), một lý thuyết tổng quát về hàm trong toán học. Nó đưa ra nhiều khái niệm như **functor** và **natural transformation**.

Với ta, chỉ cần biết đây là nền tảng của việc dùng **monad** trong lập trình hàm.

Về hình thức, monad là một trừu tượng cho phép cấu trúc chương trình một cách tổng quát. Monad cho phép ta **bọc một giá trị**, áp dụng một loạt biến đổi, và **lấy lại giá trị** với mọi biến đổi đã được áp dụng.

Tất nhiên, mọi monad phải tuân theo ba định luật là **left identity**, **right identity** và **associativity**, nhưng ta sẽ không đi vào chi tiết ở đây.

Trong Java, có vài monad ta dùng khá thường xuyên, như `Optional` và `Stream`:

```java
Optional.of(2).flatMap(f -> Optional.of(3).flatMap(s -> Optional.of(f + s)))
```

Vì sao ta gọi `Optional` là monad?

Ở đây `Optional` cho phép ta bọc một giá trị bằng method `of` và áp dụng một loạt biến đổi. Ta áp dụng phép biến đổi cộng thêm một giá trị được bọc khác bằng method `flatMap`.

Ta có thể chứng minh `Optional` tuân theo ba định luật monad. Tuy nhiên, `Optional` **vi phạm** các định luật monad trong một số trường hợp. Nhưng nó đủ tốt cho hầu hết tình huống thực tế.

Nếu hiểu những điều cơ bản về monad, ta sẽ sớm nhận ra còn nhiều ví dụ khác trong Java, như `Stream` và `CompletableFuture`. Chúng giúp đạt các mục tiêu khác nhau, nhưng đều có một cách kết hợp chuẩn, trong đó việc thao tác hay biến đổi ngữ cảnh được xử lý.

Tất nhiên, ta có thể tự định nghĩa kiểu monad trong Java để đạt các mục tiêu khác nhau như log monad, report monad hay audit monad. Ví dụ, monad là một trong các kỹ thuật lập trình hàm để xử lý side effect.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: biểu thức trên trả về `Optional[5]`.
> - Ví dụ cụ thể về chỗ `Optional` vi phạm định luật: `map` biến kết quả `null` thành `Optional.empty`. Với `toNull = x -> null` và `s = String::valueOf`:
>   - `Optional.of(1).map(toNull).map(s)` → `Optional.empty`
>   - `Optional.of(1).map(toNull.andThen(s))` → `Optional[null]` (chuỗi `"null"`)
>
>   Map hai lần và map một lần với hàm đã kết hợp lẽ ra phải cho cùng kết quả (định luật functor), nhưng ở đây thì không (đã chạy thử).

### 4.3. Currying

**Currying** là một kỹ thuật toán học chuyển một hàm nhận nhiều đối số thành **một chuỗi các hàm, mỗi hàm nhận một đối số**.

Trong lập trình hàm, nó cho ta một kỹ thuật kết hợp mạnh mẽ, vì ta không cần gọi hàm với tất cả đối số cùng lúc.

Hơn nữa, một hàm đã curry không tạo ra hiệu ứng cho tới khi nhận đủ mọi đối số.

Trong các ngôn ngữ thuần hàm như Haskell, currying được hỗ trợ tốt. Thực tế, mọi hàm đều được curry mặc định.

Tuy nhiên, trong Java thì không đơn giản như vậy:

```java
Function<Double, Function<Double, Double>> weight = gravity -> mass -> mass * gravity;

Function<Double, Double> weightOnEarth = weight.apply(9.81);
logger.log(Level.INFO, "My weight on Earth: " + weightOnEarth.apply(60.0));

Function<Double, Double> weightOnMars = weight.apply(3.75);
logger.log(Level.INFO, "My weight on Mars: " + weightOnMars.apply(60.0));
```

Ở đây ta định nghĩa hàm tính trọng lượng của ta trên một hành tinh. Khối lượng của ta không đổi, nhưng gia tốc trọng trường thay đổi theo hành tinh.

Ta có thể **áp dụng một phần** (partially apply) hàm bằng cách chỉ truyền gia tốc trọng trường để định nghĩa hàm cho một hành tinh cụ thể. Hơn nữa, ta có thể truyền hàm đã áp dụng một phần này đi khắp nơi, làm đối số hoặc giá trị trả về để kết hợp tuỳ ý.

Currying phụ thuộc vào việc ngôn ngữ cung cấp hai tính năng nền tảng: **lambda expression** và **closure**. Lambda expression là hàm ẩn danh giúp ta coi code như dữ liệu. Ta đã thấy cách cài đặt chúng bằng functional interface ở trên.

Một lambda expression có thể "đóng gói" phạm vi từ vựng (lexical scope) bao quanh nó, ta gọi đó là **closure**.

Hãy xem ví dụ:

```java
private static Function<Double, Double> weightOnEarth() {
    final double gravity = 9.81;
    return mass -> mass * gravity;
}
```

Hãy để ý lambda expression trả về trong method trên phụ thuộc vào biến bao quanh, ta gọi đó là closure. Khác với các ngôn ngữ lập trình hàm khác, Java có giới hạn là biến ở phạm vi bao quanh phải là **`final` hoặc effectively final**.

Một hệ quả thú vị là currying cũng cho phép ta tạo functional interface trong Java với số tham số tuỳ ý.

> 📝 Ghi chú của người dịch: đã chạy thử, `weightOnEarth.apply(60.0)` = `588.6` và `weightOnMars.apply(60.0)` = `225.0`. Gia tốc trọng trường thật trên Sao Hoả là khoảng **3.72** m/s², bài làm tròn thành 3.75.

### 4.4. Đệ quy (Recursion)

**Đệ quy** là một kỹ thuật mạnh mẽ khác trong lập trình hàm, cho phép chia nhỏ bài toán. Lợi ích chính của đệ quy là giúp loại bỏ side effect, điều thường thấy ở vòng lặp kiểu mệnh lệnh.

Hãy xem cách tính giai thừa bằng đệ quy:

```java
Integer factorial(Integer number) {
    return (number == 1) ? 1 : number * factorial(number - 1);
}
```

Ở đây ta gọi đệ quy cùng một hàm cho tới khi gặp trường hợp cơ sở (base case) rồi mới bắt đầu tính kết quả.

Để ý rằng ta thực hiện lời gọi đệ quy **trước khi** tính kết quả ở mỗi bước, hay nói cách khác là ở "đầu" phép tính. Vì vậy, kiểu đệ quy này còn gọi là **head recursion**.

Nhược điểm của kiểu đệ quy này là mỗi bước phải giữ trạng thái của tất cả các bước trước cho tới khi gặp base case. Điều này không thành vấn đề với số nhỏ, nhưng giữ trạng thái cho số lớn có thể kém hiệu quả.

Một giải pháp là cài đặt đệ quy theo cách hơi khác, gọi là **tail recursion** (đệ quy đuôi). Ở đây ta đảm bảo lời gọi đệ quy là lời gọi **cuối cùng** mà hàm thực hiện.

Hãy viết lại hàm trên theo kiểu tail recursion:

```java
Integer factorial(Integer number, Integer result) {
    return (number == 1) ? result : factorial(number - 1, result * number);
}
```

Để ý việc dùng một biến tích luỹ (accumulator) trong hàm, loại bỏ nhu cầu giữ trạng thái ở mỗi bước đệ quy. Lợi ích thực sự của kiểu này là tận dụng tối ưu hoá của compiler, khi compiler có thể quyết định bỏ stack frame của hàm hiện tại, kỹ thuật gọi là **tail-call elimination**.

Trong khi nhiều ngôn ngữ như Scala hỗ trợ tail-call elimination, Java vẫn **chưa hỗ trợ**. Điều này nằm trong backlog của Java và có lẽ sẽ xuất hiện dưới dạng nào đó trong các thay đổi lớn hơn được đề xuất trong Project Loom.

> 📝 Ghi chú của người dịch:
> - **Tail recursion trong Java không giúp gì cho stack.** Vì JVM không có tail-call elimination, bản tail-recursive vẫn tạo một stack frame cho mỗi lời gọi. Mình chạy thử `factorial(10_000, 1)` (bản tail) với stack mặc định: **`StackOverflowError`**, giống hệt bản head recursion. Muốn tính sâu thì dùng vòng lặp (hoặc `LongStream.rangeClosed(1, n).reduce(1, (a, b) -> a * b)`).
> - **Tràn số.** Kiểu `Integer` tràn từ 13!: `factorial(13)` trả về `1932053504`, trong khi đúng là `6227020800` (đã chạy thử). Cần `long` (đúng tới 20!) hoặc `BigInteger`.
> - **Không có base case cho 0 và số âm:** `factorial(0)` đệ quy vô hạn tới `StackOverflowError`. Base case an toàn hơn là `number <= 1`.
> - Câu về **Project Loom đã lỗi thời**: Loom đã ra mắt dưới dạng **virtual threads** (chính thức ở Java 21) và không bao gồm tail-call elimination. Tới JDK 21, Java vẫn chưa có tính năng này.

## 5. Vì sao lập trình hàm quan trọng

Tới đây, có thể ta tự hỏi tại sao phải bỏ nhiều công sức như vậy. Với người xuất phát từ Java, sự thay đổi mà lập trình hàm đòi hỏi không hề nhỏ. Vì vậy, phải có những lợi ích thật sự hứa hẹn khi áp dụng lập trình hàm trong Java.

Lợi ích lớn nhất khi áp dụng lập trình hàm trong bất kỳ ngôn ngữ nào, kể cả Java, là **hàm thuần và trạng thái bất biến**. Nghĩ lại thì phần lớn thách thức lập trình đều bắt nguồn, cách này hay cách khác, từ side effect và trạng thái mutable. Chỉ cần loại bỏ chúng là chương trình dễ đọc, dễ suy luận, dễ test và dễ bảo trì hơn.

Lập trình khai báo dẫn tới chương trình rất ngắn gọn và dễ đọc. Là nhánh con của lập trình khai báo, lập trình hàm cung cấp nhiều cấu trúc như hàm bậc cao, kết hợp hàm và nối chuỗi hàm (function chaining). Hãy nghĩ tới lợi ích mà Stream API mang lại cho Java 8 trong việc xử lý dữ liệu.

Nhưng đừng vội chuyển sang khi chưa thật sự sẵn sàng. Lưu ý rằng lập trình hàm không phải một design pattern đơn giản mà ta có thể dùng ngay và hưởng lợi ngay.

Lập trình hàm là một **thay đổi trong cách ta suy nghĩ** về vấn đề, lời giải, và cách cấu trúc thuật toán.

Vì vậy, trước khi bắt đầu dùng lập trình hàm, ta phải tự rèn luyện để suy nghĩ về chương trình theo hướng hàm.

## 6. Java có phù hợp không?

Khó phủ nhận lợi ích của lập trình hàm, nhưng Java có phải lựa chọn phù hợp cho nó không?

Về lịch sử, Java phát triển như một ngôn ngữ đa dụng phù hợp hơn với lập trình hướng đối tượng. Thậm chí nghĩ tới việc dùng lập trình hàm trước Java 8 đã thấy mệt! Nhưng mọi thứ chắc chắn đã thay đổi sau Java 8.

Việc Java **không có kiểu hàm thật sự** đi ngược các nguyên lý cơ bản của lập trình hàm. Các functional interface "đội lốt" lambda expression bù đắp phần lớn điều đó, ít nhất là về mặt cú pháp.

Thêm nữa, các kiểu trong Java vốn mutable và ta phải viết rất nhiều boilerplate để tạo kiểu bất biến.

Ta còn mong đợi những thứ khác từ một ngôn ngữ lập trình hàm mà Java thiếu hoặc khó làm. Ví dụ, chiến lược đánh giá đối số mặc định trong Java là **eager** (đánh giá ngay). Nhưng **lazy evaluation** (đánh giá lười) là cách hiệu quả hơn và được khuyến nghị trong lập trình hàm.

Ta vẫn có thể đạt lazy evaluation trong Java bằng toán tử short-circuit và functional interface, nhưng phức tạp hơn.

Danh sách này chắc chắn chưa đầy đủ, còn có thể kể hỗ trợ generics với type erasure, thiếu tối ưu tail-call và những thứ khác. Nhưng ta đã có cái nhìn tổng quan.

Java chắc chắn không phù hợp để bắt đầu một chương trình từ đầu theo lập trình hàm.

Nhưng nếu ta đã có sẵn một chương trình viết bằng Java, có lẽ theo hướng đối tượng, thì sao? Không gì ngăn ta tận dụng một phần lợi ích của lập trình hàm, đặc biệt với Java 8.

Đây là nơi phần lớn lợi ích của lập trình hàm dành cho lập trình viên Java. Kết hợp lập trình hướng đối tượng với lợi ích của lập trình hàm có thể đi rất xa.

> 📝 Ghi chú của người dịch: từ khi bài này được viết lần đầu, Java đã thêm khá nhiều thứ thu hẹp khoảng cách, như `record` (Java 16, bài 16), sealed interface (Java 17, bài 25) và pattern matching cho `switch` (Java 21, bài 24). Kết hợp lại, chúng cho phép mô hình hoá dữ liệu theo kiểu **algebraic data type** gần giống các ngôn ngữ hàm. Câu "các kiểu trong Java vốn mutable, phải viết nhiều boilerplate" vì vậy nhẹ đi đáng kể với record.

## 7. Kết luận

Trong bài này, ta đã đi qua những điều cơ bản của lập trình hàm. Ta đã xem các nguyên lý nền tảng và cách áp dụng chúng trong Java.

Hơn nữa, ta đã bàn về một số kỹ thuật phổ biến trong lập trình hàm với ví dụ bằng Java.

Cuối cùng, ta đã xem một số lợi ích của việc áp dụng lập trình hàm và trả lời câu hỏi liệu Java có phù hợp hay không.

## Tóm tắt nhanh

| Khái niệm | Ý nghĩa | Trong Java |
|---|---|---|
| Hàm hạng nhất / bậc cao | Gán, truyền, trả về hàm | Lambda, method reference (thực chất là object của functional interface) |
| Hàm thuần | Kết quả chỉ phụ thuộc đối số, không side effect | Tự giữ kỷ luật; compiler không kiểm tra |
| Bất biến | Không sửa sau khi tạo | `final`, class `final`, `List.copyOf`, `record` (bất biến nông) |
| Minh bạch tham chiếu | Thay biểu thức bằng giá trị không đổi hành vi | Cần hàm thuần + dữ liệu bất biến |
| Kết hợp hàm | Ghép hàm nhỏ thành hàm lớn | `compose` (chạy đối số trước), `andThen` (chạy theo thứ tự viết) |
| Monad | Bọc giá trị, chain biến đổi | `Optional`, `Stream`, `CompletableFuture` (`Optional` không tuân luật hoàn toàn) |
| Currying | Hàm n đối số thành chuỗi hàm 1 đối số | `Function<A, Function<B, C>>`; closure cần biến effectively final |
| Đệ quy đuôi | Lời gọi đệ quy là bước cuối | JVM **không** tối ưu, vẫn `StackOverflowError` với n ≈ 10 000 |
