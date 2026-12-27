# So sánh object trong Java

> Nguồn: [Comparing Objects in Java – Baeldung](https://www.baeldung.com/java-comparing-objects) (cập nhật lần cuối: 9/9/2026)

## 1. Giới thiệu

So sánh object là một tính năng thiết yếu của các ngôn ngữ lập trình hướng đối tượng.

Trong bài này, ta sẽ khám phá một số tính năng của ngôn ngữ Java cho phép so sánh object. Ta cũng xem các tính năng tương tự trong thư viện bên ngoài.

## 2. Toán tử `==` và `!=`

Hãy bắt đầu với toán tử `==` và `!=`, cho biết hai object Java **giống nhau** (same) hay không.

### 2.1. Kiểu nguyên thủy

Với kiểu nguyên thủy, "giống nhau" nghĩa là **có giá trị bằng nhau**:

```java
assertThat(1 == 1).isTrue();
```

Nhờ **auto-unboxing**, điều này cũng đúng khi so sánh một giá trị nguyên thủy với kiểu wrapper tương ứng:

```java
Integer a = new Integer(1);
assertThat(1 == a).isTrue();
```

Nếu hai số nguyên có giá trị khác nhau, toán tử `==` sẽ trả về `false`, còn toán tử `!=` sẽ trả về `true`.

> 📝 Ghi chú của người dịch: constructor `new Integer(1)` đã bị **deprecated từ Java 9** và **đánh dấu sẽ xóa** (for removal) từ Java 16. Đã biên dịch thử trên JDK 21: `warning: [removal] Integer(int) in Integer has been deprecated and marked for removal`. Bài dùng nó chỉ để minh họa việc tạo hai object khác nhau. Trong code thật, dùng `Integer.valueOf(1)` hoặc autoboxing `Integer a = 1;`.

### 2.2. Object

Giả sử ta muốn so sánh hai wrapper `Integer` có cùng giá trị:

```java
Integer a = new Integer(1);
Integer b = new Integer(1);

assertThat(a == b).isFalse();
```

Khi so sánh hai object, giá trị được so không phải là `1`. Thay vào đó, **địa chỉ bộ nhớ** của chúng trên stack là khác nhau, vì cả hai object đều được tạo bằng toán tử `new`. Nếu gán `a` cho `b`, ta sẽ có kết quả khác:

```java
Integer a = new Integer(1);
Integer b = a;

assertThat(a == b).isTrue();
```

> 📝 Ghi chú của người dịch: chữ "trên stack" của bài gốc **không chính xác**. Object luôn nằm trên **heap**. Thứ nằm trên stack là hai **biến tham chiếu** `a` và `b`, và `==` so sánh hai tham chiếu đó, tức xem chúng có trỏ tới **cùng một object** trên heap hay không.

Giờ hãy xem chuyện gì xảy ra khi dùng factory method `Integer#valueOf`:

```java
Integer a = Integer.valueOf(1);
Integer b = Integer.valueOf(1);

assertThat(a == b).isTrue();
```

Trong trường hợp này, chúng được coi là giống nhau. Đó là vì method `valueOf()` lưu `Integer` trong một **cache** để tránh tạo quá nhiều object wrapper có cùng giá trị. Vì vậy, method trả về **cùng một instance** `Integer` cho cả hai lời gọi.

> 📝 Ghi chú của người dịch: cache này **chỉ áp dụng cho giá trị từ -128 tới 127** (mặc định). Ngoài khoảng đó, mỗi lần gọi tạo object mới. Đã chạy thử:
>
> ```
> Integer.valueOf(127) == Integer.valueOf(127)  -> true
> Integer.valueOf(128) == Integer.valueOf(128)  -> false
> Integer e = 1000, f = 1000;  e == f           -> false   (autoboxing cũng dùng valueOf)
>                              e.equals(f)      -> true
> ```
>
> Đây là bug kinh điển: code chạy đúng khi test với số nhỏ, rồi sai khi lên production với số lớn. **Luôn so sánh wrapper bằng `equals`** (hoặc unbox về `int` trước).

Java cũng làm điều này với `String`:

```java
assertThat("Hello!" == "Hello!").isTrue();
```

Tuy nhiên, nếu chúng được tạo bằng toán tử `new`, chúng sẽ không giống nhau.

> 📝 Ghi chú của người dịch: cơ chế với `String` khác `Integer`. Đây là **String pool**: mọi **literal** chuỗi giống nhau trong chương trình dùng chung một object (xem bài `3 - Strings/2 - Why String Is Immutable in Java.md`). Đã chạy thử: `"Hello!" == new String("Hello!")` là `false`, còn `"Hello!" == new String("Hello!").intern()` là `true`. Dù vậy, **luôn so sánh chuỗi bằng `equals`**.

Cuối cùng, hai tham chiếu `null` được coi là giống nhau, còn bất kỳ object khác `null` nào cũng được coi là khác `null`:

```java
assertThat(null == null).isTrue();

assertThat("Hello!" == null).isFalse();
```

Tất nhiên, hành vi của toán tử so sánh bằng có giới hạn. Nếu ta muốn so sánh hai object nằm ở hai địa chỉ khác nhau, nhưng vẫn coi chúng là **bằng nhau** dựa trên trạng thái bên trong thì sao? Ta sẽ xem cách làm ở các phần tiếp theo.

## 3. Method `Object#equals`

Giờ hãy nói về một khái niệm bằng nhau rộng hơn với method **`equals()`**.

Method này được định nghĩa trong class `Object`, nên mọi object Java đều kế thừa nó. Mặc định, cài đặt của nó **so sánh địa chỉ bộ nhớ**, nên hoạt động giống toán tử `==`. Tuy nhiên, ta có thể override method này để định nghĩa "bằng nhau" nghĩa là gì với object của mình.

Trước hết, hãy xem nó hoạt động thế nào với object có sẵn như `Integer`:

```java
Integer a = new Integer(1);
Integer b = new Integer(1);

assertThat(a.equals(b)).isTrue();
```

Method vẫn trả về `true` khi cả hai object giống nhau.

> 📝 Ghi chú của người dịch: câu trên nên hiểu là "khi hai object **bằng nhau** (equal)". Ở đây `a` và `b` là hai object **khác nhau** (`a == b` là `false`), nhưng `Integer` đã override `equals` để so **giá trị**, nên `equals` trả về `true`. Đây chính là khác biệt giữa *same* (`==`) và *equal* (`equals`).

Lưu ý: ta có thể truyền object `null` làm đối số cho method, nhưng **không thể** gọi method trên một object `null`.

Ta cũng có thể dùng method `equals()` với object của riêng mình. Giả sử ta có class `Person`:

```java
public class PersonWithEquals {
    private String firstName;
    private String lastName;

    public PersonWithEquals(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
```

Ta có thể override method `equals()` cho class này để so sánh hai `Person` dựa trên thông tin bên trong:

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PersonWithEquals that = (PersonWithEquals) o;
    return firstName.equals(that.firstName) &&
      lastName.equals(that.lastName);
}
```

Để biết thêm, bài gốc gợi ý đọc bài về chủ đề này (bài tiếp theo trong series: `20 - Java equals() and hashCode() Contracts`).

> 📝 Ghi chú của người dịch: **override `equals` thì bắt buộc override `hashCode`**. Bài gốc bỏ qua điều này. Đã chạy thử với một class chỉ override `equals`: `new P("Joe").equals(new P("Joe"))` là `true`, nhưng `HashSet` chứa `new P("Joe")` lại trả về `contains(new P("Joe")) == false`. Lý do: `HashSet` tìm theo `hashCode` trước, và `hashCode` mặc định của hai object khác nhau là khác nhau. Xem thêm bài `1 - Language Basics/09 - Guide to hashCode() in Java.md`.

## 4. Method static `Objects#equals`

Giờ hãy xem method static **`Objects#equals`**. Như đã nói, ta không thể dùng `null` làm object thứ nhất, nếu không sẽ ném `NullPointerException`.

Method `equals()` của class tiện ích **`Objects`** giải quyết vấn đề đó. Nó nhận hai đối số, so sánh chúng, và **xử lý cả giá trị `null`**.

Hãy so sánh lại các object `Person`:

```java
PersonWithEquals joe = new PersonWithEquals("Joe", "Portman");
PersonWithEquals joeAgain = new PersonWithEquals("Joe", "Portman");
PersonWithEquals natalie = new PersonWithEquals("Natalie", "Portman");

assertThat(Objects.equals(joe, joeAgain)).isTrue();
assertThat(Objects.equals(joe, natalie)).isFalse();
```

Như đã giải thích, method này xử lý giá trị `null`. Vì vậy, nếu cả hai đối số đều `null`, nó trả về `true`, còn nếu chỉ một trong hai là `null`, nó trả về `false`.

Điều này rất tiện. Giả sử ta muốn thêm ngày sinh (tùy chọn) vào class `Person`:

```java
public PersonWithEquals(String firstName, String lastName, LocalDate birthDate) {
    this(firstName, lastName);
    this.birthDate = birthDate;
}
```

Khi đó ta phải cập nhật method `equals()`, nhưng có xử lý `null`. Ta làm được bằng cách thêm điều kiện này vào `equals()`:

```java
birthDate == null ? that.birthDate == null : birthDate.equals(that.birthDate);
```

Tuy nhiên, nếu thêm quá nhiều field có thể `null` vào class, code sẽ trở nên rất rối. Dùng method `Objects#equals` trong cài đặt `equals()` gọn gàng hơn nhiều và dễ đọc hơn:

```java
Objects.equals(birthDate, that.birthDate);
```

> 📝 Ghi chú của người dịch: thực tế, nên dùng `Objects.equals` cho **mọi** field, kể cả `firstName` và `lastName`. Cài đặt ở mục 3 gọi `firstName.equals(...)` sẽ ném NPE nếu `firstName` là `null`.

## 5. Interface `Comparable`

Logic so sánh còn được dùng để **sắp xếp** object theo một thứ tự nhất định. Interface **`Comparable`** cho phép định nghĩa thứ tự giữa các object, bằng cách xác định một object lớn hơn, bằng, hay nhỏ hơn object khác.

Interface `Comparable` là generic và chỉ có một method là **`compareTo()`**. Method này nhận một đối số kiểu generic và trả về `int`. Giá trị trả về **âm** nếu `this` nhỏ hơn đối số, **0** nếu chúng bằng nhau, và **dương** trong trường hợp còn lại.

Giả sử trong class `Person`, ta muốn so sánh các object `Person` theo họ:

```java
public class PersonWithEqualsAndComparable implements Comparable<PersonWithEqualsAndComparable> {
    //...

    @Override
    public int compareTo(PersonWithEqualsAndComparable o) {
        return this.lastName.compareTo(o.lastName);
    }
}
```

Method `compareTo()` sẽ trả về số âm nếu được gọi với một `Person` có họ lớn hơn họ của `this`, trả về 0 nếu cùng họ, và số dương trong trường hợp còn lại.

Để biết thêm, bài gốc có link tới bài về chủ đề này.

> 📝 Ghi chú của người dịch: hai lưu ý quan trọng:
>
> - Chỉ dựa vào **dấu** của kết quả (âm / 0 / dương), không dựa vào giá trị cụ thể như `-1` hay `1`. Ví dụ `"a".compareTo("c")` trả về `-2`.
> - Nên giữ `compareTo` **nhất quán với `equals`**: `compareTo` trả về 0 khi và chỉ khi `equals` là `true`. Ở ví dụ trên, hai người khác tên nhưng cùng họ có `compareTo == 0` nhưng `equals == false`. Nếu cho họ vào `TreeSet` (dùng `compareTo`, không dùng `equals`), người thứ hai sẽ **bị coi là trùng và bị loại**.

## 6. Interface `Comparator`

Interface **`Comparator`** là generic và có method `compare` nhận **hai** đối số kiểu generic đó và trả về một số nguyên. Ta đã thấy mô hình này ở interface `Comparable`.

`Comparator` tương tự, nhưng nó **tách biệt** khỏi định nghĩa class. Vì vậy, ta có thể định nghĩa **bao nhiêu `Comparator` tùy thích** cho một class, trong khi chỉ cung cấp được **một** cài đặt `Comparable`.

Hãy tưởng tượng ta có một trang web hiển thị danh sách người trong bảng, và muốn cho người dùng sắp xếp theo tên thay vì theo họ. Điều này không làm được với `Comparable` nếu vẫn muốn giữ cài đặt hiện tại, nhưng ta có thể cài đặt `Comparator` của riêng mình.

Hãy tạo một `Comparator` cho `Person` chỉ so sánh theo tên:

```java
Comparator<Person> compareByFirstNames = Comparator.comparing(Person::getFirstName);
```

Giờ hãy sắp xếp một `List` người bằng `Comparator` đó:

```java
Person joe = new Person("Joe", "Portman");
Person allan = new Person("Allan", "Dale");

List<Person> people = new ArrayList<>();
people.add(joe);
people.add(allan);

people.sort(compareByFirstNames);

assertThat(people).containsExactly(allan, joe);
```

Interface `Comparator` còn có những method khác mà ta có thể dùng trong cài đặt `compareTo()`:

```java
@Override
public int compareTo(Person o) {
    return Comparator.comparing(Person::getLastName)
      .thenComparing(Person::getFirstName)
      .thenComparing(Person::getBirthDate, Comparator.nullsLast(Comparator.naturalOrder()))
      .compare(this, o);
}
```

Trong trường hợp này, ta so sánh họ trước, rồi tới tên. Tiếp theo, ta so sánh ngày sinh, nhưng vì ngày sinh có thể `null`, ta phải nói rõ cách xử lý. Để làm vậy, ta truyền đối số thứ hai để nói rằng chúng được so sánh theo **thứ tự tự nhiên**, với giá trị `null` **xếp cuối**.

> 📝 Ghi chú của người dịch: code trên **tạo lại** chuỗi `Comparator` mỗi lần `compareTo` được gọi. Khi sắp xếp một list lớn, `compareTo` bị gọi hàng triệu lần. Nên tạo comparator **một lần** thành hằng số:
>
> ```java
> private static final Comparator<Person> ORDER =
>     Comparator.comparing(Person::getLastName)
>       .thenComparing(Person::getFirstName)
>       .thenComparing(Person::getBirthDate, Comparator.nullsLast(Comparator.naturalOrder()));
>
> @Override
> public int compareTo(Person o) {
>     return ORDER.compare(this, o);
> }
> ```
>
> Muốn đảo thứ tự, dùng `compareByFirstNames.reversed()`.

## 7. Apache Commons

Hãy xem thư viện **Apache Commons**. Trước hết, thêm dependency Maven:

```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.12.0</version>
</dependency>
```

### 7.1. Method `ObjectUtils#notEqual`

Trước hết, hãy nói về method `ObjectUtils#notEqual`. Nó nhận hai đối số `Object` để xác định chúng có **khác nhau** không, dựa theo cài đặt `equals()` của chính chúng. Nó cũng xử lý giá trị `null`.

Hãy dùng lại ví dụ `String`:

```java
String a = new String("Hello!");
String b = new String("Hello World!");

assertThat(ObjectUtils.notEqual(a, b)).isTrue();
```

Lưu ý: `ObjectUtils` có method `equals()`. Tuy nhiên, nó đã bị deprecated kể từ Java 7, khi `Objects#equals` xuất hiện.

### 7.2. Method `ObjectUtils#compare`

Giờ hãy so sánh thứ tự object bằng method `ObjectUtils#compare`. Đây là một method generic, nhận hai đối số `Comparable` cùng kiểu generic và trả về `Integer`.

Hãy dùng lại `String`:

```java
String first = new String("Hello!");
String second = new String("How are you?");

assertThat(ObjectUtils.compare(first, second)).isNegative();
```

Mặc định, method xử lý giá trị `null` bằng cách coi chúng **lớn hơn**. Nó cũng có phiên bản overload nhận thêm đối số `boolean` để đảo hành vi đó, coi `null` là **nhỏ hơn**.

> 📝 Ghi chú của người dịch: phần Apache Commons và Guava cần thư viện ngoài nên mình **không chạy thử**. Hai chi tiết nhỏ theo Javadoc: `ObjectUtils.compare` trả về `int` (không phải `Integer`), và mặc định nó coi `null` là **nhỏ hơn** (`nullGreater = false`); phiên bản có tham số `boolean nullGreater` mới cho phép coi `null` lớn hơn. Bạn nên kiểm tra lại với phiên bản thư viện mình dùng. Từ Java 8, `Comparator.nullsFirst(...)` / `nullsLast(...)` của JDK đã làm được việc này mà không cần thư viện.

## 8. Guava

Hãy xem thư viện **Guava**. Trước hết, thêm dependency:

```xml
<dependency>
    <groupId>com.google.guava</groupId>
    <artifactId>guava</artifactId>
    <version>31.0.1-jre</version>
</dependency>
```

### 8.1. Method `Objects#equal`

Tương tự Apache Commons, Google cung cấp method xác định hai object có bằng nhau không là `Objects#equal`. Dù cài đặt khác nhau, chúng cho cùng kết quả:

```java
String a = new String("Hello!");
String b = new String("Hello!");

assertThat(Objects.equal(a, b)).isTrue();
```

Dù không được đánh dấu deprecated, JavaDoc của method này nói rằng nó nên được coi là deprecated, vì Java 7 đã có method `Objects#equals`.

> 📝 Ghi chú của người dịch: cẩn thận nhầm lẫn tên: `com.google.common.base.Objects.equal` (Guava, **không có `s`**) và `java.util.Objects.equals` (JDK, **có `s`**). Nếu import cả hai sẽ xung đột tên `Objects`.

### 8.2. Các method so sánh

Thư viện Guava không có method so sánh hai object (ta sẽ thấy ở phần sau cách làm việc này), nhưng nó có các method so sánh **giá trị nguyên thủy**. Hãy xem class tiện ích `Ints` và cách method `compare()` của nó hoạt động:

```java
assertThat(Ints.compare(1, 2)).isNegative();
```

Như thường lệ, nó trả về một số nguyên âm, bằng 0, hoặc dương nếu đối số thứ nhất nhỏ hơn, bằng, hoặc lớn hơn đối số thứ hai. Các method tương tự có cho mọi kiểu nguyên thủy, trừ `byte`.

> 📝 Ghi chú của người dịch: từ Java 7, JDK đã có sẵn `Integer.compare(1, 2)`, `Long.compare(...)`, `Double.compare(...)`..., nên thường không cần Guava cho việc này. Với `byte`, Guava tách thành `SignedBytes.compare` và `UnsignedBytes.compare`, vì cùng một `byte` có thể hiểu là có dấu hoặc không dấu.

### 8.3. Class `ComparisonChain`

Cuối cùng, thư viện Guava có class **`ComparisonChain`**, cho phép so sánh hai object qua một **chuỗi phép so sánh**. Ta dễ dàng so sánh hai object `Person` theo họ rồi tới tên:

```java
Person natalie = new Person("Natalie", "Portman");
Person joe = new Person("Joe", "Portman");

int comparisonResult = ComparisonChain.start()
  .compare(natalie.getLastName(), joe.getLastName())
  .compare(natalie.getFirstName(), joe.getFirstName())
  .result();

assertThat(comparisonResult).isPositive();
```

Phép so sánh bên dưới được thực hiện bằng method `compareTo()`, nên các đối số truyền vào method `compare()` phải là kiểu nguyên thủy hoặc `Comparable`.

> 📝 Ghi chú của người dịch: từ Java 8, `Comparator.comparing(...).thenComparing(...)` ở mục 6 làm được đúng việc này với JDK thuần, nên `ComparisonChain` ít được dùng trong code mới.

## 9. Kết luận

Trong bài này, ta đã học các cách khác nhau để so sánh object trong Java. Ta đã xem khác biệt giữa **giống nhau** (sameness), **bằng nhau** (equality) và **thứ tự** (ordering). Ta cũng xem các tính năng tương ứng trong thư viện Apache Commons và Guava.

## Tóm tắt nhanh

| Khái niệm | Công cụ | Ghi nhớ |
|---|---|---|
| Giống nhau (same) | `==`, `!=` | So **tham chiếu**. Wrapper chỉ "trùng" trong khoảng cache -128..127 |
| Bằng nhau (equal) | `a.equals(b)` | Override thì **phải override cả `hashCode`**. `a` là `null` thì NPE |
| Bằng nhau, an toàn `null` | `Objects.equals(a, b)` | `null`/`null` là `true` |
| Thứ tự tự nhiên (1 cách) | `Comparable#compareTo` | Chỉ xét dấu. Nên nhất quán với `equals` |
| Thứ tự tùy biến (nhiều cách) | `Comparator.comparing(...).thenComparing(...)` | `nullsFirst`/`nullsLast`, `reversed()`. Tạo một lần, dùng lại |
| Thư viện ngoài | Commons `ObjectUtils`, Guava `ComparisonChain` | Phần lớn đã có sẵn trong JDK 7/8+ |
