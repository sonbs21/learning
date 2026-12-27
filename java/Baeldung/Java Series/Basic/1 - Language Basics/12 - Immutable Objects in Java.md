# Đối tượng bất biến (Immutable Objects) trong Java

> Nguồn: [Immutable Objects in Java – Baeldung](https://www.baeldung.com/java-immutable-object) (cập nhật lần cuối: 1/5/2025)

## 1. Tổng quan

Trong bài này, chúng ta sẽ tìm hiểu điều gì làm cho một đối tượng trở nên **bất biến** (immutable), cách đạt được tính bất biến trong Java, và những lợi ích đi kèm.

## 2. Đối tượng bất biến là gì?

**Đối tượng bất biến** là đối tượng có **trạng thái bên trong không đổi** sau khi đã được tạo ra hoàn chỉnh.

Điều này nghĩa là **public API** của một đối tượng bất biến đảm bảo nó sẽ **hành xử giống nhau trong suốt vòng đời** của nó.

Nhìn vào lớp `String`, ta thấy dù API của nó có vẻ cho phép thay đổi (như method `replace`), chuỗi gốc **không hề thay đổi**:

```java
String name = "baeldung";
String newName = name.replace("dung", "----");

assertEquals("baeldung", name);
assertEquals("bael----", newName);
```

API chỉ cung cấp các method **chỉ đọc** (read-only), và **không bao giờ** được có method làm thay đổi trạng thái bên trong của đối tượng.

> 📝 Ghi chú của người dịch: `replace` không sửa chuỗi cũ mà **trả về một chuỗi mới**. Đây là khuôn mẫu chung của đối tượng bất biến: thay vì "sửa", ta **tạo bản mới**. Lỗi hay gặp của người mới là viết `name.replace(...)` mà **không gán kết quả** cho biến nào, nên tưởng là code "không chạy".

## 3. Từ khóa final trong Java

Trước khi tìm cách đạt tính bất biến trong Java, ta cần nói về từ khóa **`final`**.

Trong Java, biến mặc định là **có thể thay đổi** (mutable), nghĩa là ta có thể đổi giá trị nó đang giữ.

Khi khai báo biến với từ khóa `final`, trình biên dịch Java sẽ **không cho** ta đổi giá trị của biến đó, mà sẽ báo **lỗi biên dịch**:

```java
final String name = "baeldung";
name = "bael...";
```

> 📝 Ghi chú của người dịch: lỗi thực tế: `error: cannot assign a value to final variable name` (đã chạy).

Lưu ý rằng `final` **chỉ cấm đổi tham chiếu** mà biến đang giữ. Nó **không ngăn** ta thay đổi **trạng thái bên trong** của đối tượng mà biến trỏ tới thông qua public API của đối tượng đó:

```java
final List<String> strings = new ArrayList<>();
assertEquals(0, strings.size());
strings.add("baeldung");
assertEquals(0, strings.size());
```

`assertEquals` thứ hai sẽ **fail**, vì thêm phần tử vào list làm thay đổi kích thước của nó. Do đó list này **không phải** đối tượng bất biến.

> 📝 Ghi chú của người dịch: đây là điểm hay nhầm nhất: **`final` biến ≠ đối tượng bất biến**.
> - `final` là thuộc tính của **biến**: không gán lại được.
> - Bất biến là thuộc tính của **đối tượng**: không sửa được nội dung.
>
> Muốn có một list thật sự không sửa được, dùng `List.of(...)` hoặc `List.copyOf(...)`. Khi đó `add` sẽ ném `UnsupportedOperationException`.

## 4. Tính bất biến trong Java

Giờ đã biết cách ngăn thay đổi nội dung của một biến, ta có thể dùng nó để xây dựng API của đối tượng bất biến.

Xây dựng API của một đối tượng bất biến đòi hỏi ta phải đảm bảo **trạng thái bên trong của nó không thay đổi**, dù API của nó được dùng theo cách nào.

Một bước đi đúng hướng là dùng `final` khi khai báo các thuộc tính (field):

```java
class Money {
    private final double amount;
    private final Currency currency;

    // ...
}
```

Lưu ý Java đảm bảo giá trị của `amount` sẽ không đổi. Điều này đúng với **mọi biến kiểu nguyên thủy**.

Tuy nhiên, trong ví dụ này ta chỉ được đảm bảo rằng **tham chiếu** `currency` không đổi, nên ta phải dựa vào chính API của `Currency` để tự bảo vệ nó khỏi bị thay đổi.

> 📝 Ghi chú của người dịch: `java.util.Currency` **tự nó đã bất biến**, nên `Money` an toàn. Nhưng nếu field là một kiểu **có thể thay đổi** (như `List`, `Date`, mảng…), `final` **không đủ**. Xem phần "công thức đầy đủ" ở cuối mục này.

Thường thì ta cần các thuộc tính của đối tượng giữ giá trị tùy biến, và nơi để **khởi tạo trạng thái bên trong** của một đối tượng bất biến là **constructor** của nó:

```java
class Money {
    // ...
    public Money(double amount, Currency currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public Currency getCurrency() {
        return currency;
    }

    public double getAmount() {
        return amount;
    }
}
```

Như đã nói, để đáp ứng yêu cầu của một API bất biến, lớp `Money` **chỉ có các method chỉ đọc** (getter, không có setter).

> **Lưu ý:** bằng **Reflection API**, ta có thể phá vỡ tính bất biến và thay đổi đối tượng bất biến. Tuy nhiên, reflection vi phạm public API của đối tượng bất biến, và thông thường ta nên tránh làm vậy.

> 📝 Ghi chú của người dịch: **công thức đầy đủ** để tạo một lớp bất biến (theo *Effective Java*, Item 17). Bài gốc mới nêu điểm 2 và 3:
>
> 1. Khai báo lớp là **`final`** để không lớp con nào override method rồi làm lộ trạng thái có thể thay đổi. Ví dụ `Money` ở trên **thiếu** điều này.
> 2. Mọi field là **`private final`**.
> 3. **Không có setter**, cũng không có method nào sửa trạng thái.
> 4. Với field có kiểu **có thể thay đổi**: **sao chép phòng vệ** (defensive copy) khi nhận vào trong constructor, và **không trả ra trực tiếp** tham chiếu gốc trong getter.
>
> Từ **Java 16**, cách ngắn gọn nhất là dùng **`record`**: lớp `final`, field `private final`, chỉ có getter, tự sinh `equals`/`hashCode`/`toString`:
>
> ```java
> public record Money(double amount, Currency currency) { }
> ```
>
> Nhưng `record` cũng chỉ **bất biến "nông"** (shallow). Đã chạy thử: với `record Team(String name, List<String> members)`, sửa list gốc bên ngoài thì `team.members()` cũng đổi theo. Cách sửa là sao chép trong compact constructor:
>
> ```java
> record Team(String name, List<String> members) {
>     Team {
>         members = List.copyOf(members); // bản sao bất biến
>     }
> }
> ```
>
> Sau khi sửa, list bên trong không bị ảnh hưởng khi list gốc thay đổi, và gọi `team.members().add(...)` sẽ ném `UnsupportedOperationException` (đã chạy).
>
> Ngoài ra, trong thực tế **không nên dùng `double` cho tiền** vì sai số dấu phẩy động (xem bài *Kiểu nguyên thủy*); hãy dùng `BigDecimal`, vốn cũng là một lớp bất biến.

## 5. Lợi ích

Vì trạng thái bên trong của đối tượng bất biến **không đổi theo thời gian**, ta có thể **chia sẻ nó an toàn giữa nhiều luồng** (thread).

Ta cũng có thể dùng nó thoải mái, và không đối tượng nào đang tham chiếu tới nó nhận thấy khác biệt gì. Có thể nói đối tượng bất biến **không có tác dụng phụ** (side-effect free).

> 📝 Ghi chú của người dịch: vài lợi ích thực tế khác:
> - **Làm key cho `HashMap`/phần tử của `HashSet` an toàn**: `hashCode()` không bao giờ đổi (xem bài *hashCode()*). Nếu key bị sửa sau khi đã `put`, map sẽ không tìm lại được nó.
> - **Không cần sao chép khi chia sẻ**: truyền cùng một đối tượng cho nhiều nơi mà không lo bị nơi khác sửa.
> - **Có thể cache/tái sử dụng**: ví dụ `String` pool, `Integer.valueOf()` cache các giá trị nhỏ.
>
> Đổi lại, mỗi lần "thay đổi" là một lần **tạo đối tượng mới**, có thể tốn bộ nhớ hơn (ví dụ nối chuỗi trong vòng lặp nên dùng `StringBuilder`).

## 6. Kết luận

Đối tượng bất biến **không thay đổi trạng thái bên trong theo thời gian**, chúng **an toàn với đa luồng** (thread-safe) và **không có tác dụng phụ**. Nhờ những đặc tính đó, đối tượng bất biến đặc biệt hữu ích khi làm việc trong **môi trường đa luồng**.
