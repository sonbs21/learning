# Contract của `equals()` và `hashCode()` trong Java

> Nguồn: [Java equals() and hashCode() Contracts – Baeldung](https://www.baeldung.com/java-equals-hashcode-contracts) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

Trong bài này, ta sẽ giới thiệu hai method gắn bó chặt chẽ với nhau: **`.equals()`** và **`.hashCode()`**. Ta sẽ tập trung vào mối quan hệ giữa chúng, cách override chúng đúng cách, và vì sao ta nên **override cả hai hoặc không override cái nào**.

## 2. Method `.equals()`

Mặc định, class `Object` định nghĩa cả `.equals()` lẫn `.hashCode()`. Vì vậy, mọi class Java đều ngầm có hai method này:

```java
class Money {
    int amount;
    String currencyCode;
}
```

```java
Money income = new Money(55, "USD");
Money expenses = new Money(55, "USD");
boolean balanced = income.equals(expenses)
```

Ta mong `income.equals(expenses)` trả về `true`, nhưng với cài đặt hiện tại của class `Money`, nó sẽ không trả về `true`.

> 📝 Ghi chú của người dịch: đoạn code trên không biên dịch được như đang viết: class `Money` **thiếu constructor** `Money(int, String)`, và dòng cuối **thiếu dấu `;`**. Khi chạy thử, mình đã thêm constructor `Money(int a, String c) { amount = a; currencyCode = c; }`.

Cài đặt mặc định của `equals()` trong class `Object` so sánh **danh tính** (identity) của object. Trong ví dụ, hai instance `income` và `expenses` của class `Money` có hai danh tính khác nhau. Vì vậy, so sánh chúng bằng method `.equals()` trả về `false`.

Để thay đổi hành vi này, ta phải override method này.

### 2.1. Override `equals()`

Hãy override method `.equals()` để nó không chỉ xét danh tính object, mà còn xét giá trị của hai thuộc tính liên quan:

```java
@Override
public boolean equals(Object o) {
    if (o == this)
        return true;
    if (!(o instanceof Money))
        return false;
    Money other = (Money)o;
    boolean currencyCodeEquals = (this.currencyCode == null && other.currencyCode == null)
      || (this.currencyCode != null && this.currencyCode.equals(other.currencyCode));
    return this.amount == other.amount && currencyCodeEquals;
}
```

Ở trên, ta có ba điều kiện để kiểm tra instance `Money` có bằng một object khác không. Thứ nhất, nếu so object với chính nó thì trả về `true`. Thứ hai, nếu object kia không phải instance của `Money` thì trả về `false`. Thứ ba, ta so sánh với các thuộc tính của instance `Money` kia. Cụ thể, ta đảm bảo mọi thuộc tính của class được so sánh khớp với thuộc tính của class đang so sánh.

> 📝 Ghi chú của người dịch: biểu thức dài để so `currencyCode` có xử lý `null` chính là thứ `Objects.equals` làm sẵn (xem bài `19 - Comparing Objects in Java.md`). Viết gọn lại:
>
> ```java
> return amount == other.amount && Objects.equals(currencyCode, other.currencyCode);
> ```
>
> `instanceof` cũng tự trả về `false` khi `o` là `null`, nên không cần kiểm tra `null` riêng.

### 2.2. Contract của `.equals()`

Java SE định nghĩa **contract** (hợp đồng) mà cài đặt `equals()` của ta phải tuân thủ. Nói ngắn gọn, phần lớn tiêu chí đều theo lẽ thường, nhưng ta có thể định nghĩa các quy tắc hình thức mà `equals()` phải tuân theo. Nó phải có tính:

- **phản xạ** (reflexive): một object phải bằng chính nó
- **đối xứng** (symmetric): `x.equals(y)` phải trả về cùng kết quả với `y.equals(x)`
- **bắc cầu** (transitive): nếu `x.equals(y)` và `y.equals(z)` thì `x.equals(z)`
- **nhất quán** (consistent): giá trị của `.equals()` chỉ được thay đổi khi một thuộc tính có tham gia vào `.equals()` thay đổi (không cho phép ngẫu nhiên)

Ta có thể tra tiêu chí chính xác trong tài liệu Java SE của class `Object`.

> 📝 Ghi chú của người dịch: Javadoc của `Object.equals` còn một quy tắc thứ năm mà bài không liệt kê: **với mọi `x` khác `null`, `x.equals(null)` phải trả về `false`** (và không được ném exception).

### 2.3. Vi phạm tính đối xứng của `equals()` khi kế thừa

Nếu tiêu chí của `.equals()` theo lẽ thường như vậy, thì làm sao ta vi phạm được? Thật ra, vi phạm contract của `.equals()` dễ xảy ra hơn khi ta **kế thừa một class đã override `.equals()`**. Xét class `Voucher` kế thừa class `Money`:

```java
class WrongVoucher extends Money {

    private String store;

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof WrongVoucher))
            return false;
        WrongVoucher other = (WrongVoucher)o;
        boolean currencyCodeEquals = (this.currencyCode == null && other.currencyCode == null)
          || (this.currencyCode != null && this.currencyCode.equals(other.currencyCode));
        boolean storeEquals = (this.store == null && other.store == null)
          || (this.store != null && this.store.equals(other.store));
        return this.amount == other.amount && currencyCodeEquals && storeEquals;
    }

    // các method khác
}
```

Thoạt nhìn, class `Voucher` và phần override `.equals()` của nó có vẻ đúng. Cả hai method `.equals()` đều hoạt động đúng khi so `Money` với `Money` hoặc `Voucher` với `Voucher`. Nhưng chuyện gì xảy ra nếu ta so sánh hai object này:

```java
Money cash = new Money(42, "USD");
WrongVoucher voucher = new WrongVoucher(42, "USD", "Amazon");

voucher.equals(cash) => false // Đúng như mong đợi.
cash.equals(voucher) => true // Sai rồi.
```

Như vậy, ta đã **vi phạm tính đối xứng**.

> 📝 Ghi chú của người dịch: đã chạy thử, kết quả đúng như bài: `voucher.equals(cash)=false cash.equals(voucher)=true`. Lý do: `Money.equals` dùng `instanceof Money`, và `WrongVoucher` **là** một `Money`, nên `cash` chỉ so `amount` và `currencyCode`, bỏ qua `store`.
>
> Một số người sửa bằng cách đổi `instanceof` thành `getClass() != o.getClass()` (như ví dụ ở bài 19). Cách đó giữ được tính đối xứng, nhưng lại khiến một subclass **không bao giờ** bằng class cha, kể cả khi subclass không thêm field nào. Mỗi cách có đánh đổi riêng, nên lời khuyên của bài (dùng composition) là an toàn nhất.

### 2.4. Sửa tính đối xứng của `equals()` bằng composition

Để tránh mắc lỗi, ta nên **ưu tiên composition hơn kế thừa**.

Thay vì kế thừa `Money`, hãy tạo class `Voucher` có một thuộc tính `Money`:

```java
class Voucher {

    private Money value;
    private String store;

    Voucher(int amount, String currencyCode, String store) {
        this.value = new Money(amount, currencyCode);
        this.store = store;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Voucher))
            return false;
        Voucher other = (Voucher) o;
        boolean valueEquals = (this.value == null && other.value == null)
          || (this.value != null && this.value.equals(other.value));
        boolean storeEquals = (this.store == null && other.store == null)
          || (this.store != null && this.store.equals(other.store));
        return valueEquals && storeEquals;
    }

    // các method khác
}
```

Giờ `.equals()` sẽ hoạt động đối xứng như contract yêu cầu.

> 📝 Ghi chú của người dịch: xem thêm bài `9 - Inheritance and Composition in Java.md`. Với Java 16+, `Money` và `Voucher` là ứng viên lý tưởng cho **`record`**: `equals` và `hashCode` được sinh tự động và đúng contract, và record là `final` nên không ai kế thừa để phá vỡ tính đối xứng (xem bài `16 - Java Record Keyword.md`).

## 3. Method `.hashCode()`

Method `.hashCode()` trả về một số nguyên đại diện cho instance hiện tại của class. Ta nên tính giá trị này **nhất quán với định nghĩa bằng nhau** của class.

Để biết thêm chi tiết, xem bài `1 - Language Basics/09 - Guide to hashCode() in Java.md`.

### 3.1. Contract của `.hashCode()`

Java SE cũng định nghĩa contract cho method `.hashCode()`. Xem kỹ contract này sẽ thấy `.hashCode()` và `.equals()` liên quan chặt chẽ thế nào.

Cả ba tiêu chí trong contract của `.hashCode()` đều nhắc tới method `.equals()` theo cách nào đó:

- **nhất quán nội tại**: giá trị của `hashCode()` chỉ được thay đổi khi một thuộc tính có trong `equals()` thay đổi
- **nhất quán với `equals`**: các object bằng nhau **phải** trả về cùng `hashCode`
- **xung đột** (collision): các object không bằng nhau **có thể** có cùng `hashCode`

### 3.2. Vi phạm tính nhất quán giữa `hashCode()` và `equals()`

Tiêu chí thứ hai trong contract của `.hashCode()` có một hệ quả quan trọng: **nếu override `equals()`, ta phải override cả `hashCode()`**. Đây là vi phạm phổ biến nhất liên quan tới contract của `equals()` và `hashCode()`.

Hãy xem một ví dụ như vậy:

```java
class Team {

    String city;
    String department;

    @Override
    public final boolean equals(Object o) {
        // cài đặt
    }
}
```

Class `Team` chỉ override `equals()`, nhưng vẫn ngầm dùng cài đặt mặc định của `hashCode()` định nghĩa trong class `Object`. Hệ quả là nó trả về `hashCode()` **khác nhau cho mọi instance** của class, và vi phạm quy tắc thứ hai.

Giờ nếu ta tạo hai object `Team`, cả hai có city là "New York" và department là "marketing", chúng sẽ bằng nhau, nhưng trả về hashCode khác nhau.

> 📝 Ghi chú của người dịch: "khác nhau cho mọi instance" là cách nói gần đúng. `hashCode` mặc định **thường** khác nhau giữa các object, nhưng không được đảm bảo, và hai object vẫn có thể trùng hash một cách tình cờ.

### 3.3. Key của `HashMap` có `hashCode()` không nhất quán

Nhưng vì sao vi phạm contract trong class `Team` lại là vấn đề? Rắc rối bắt đầu khi có các collection dựa trên hash. Hãy thử dùng class `Team` làm key của `HashMap`:

```java
Map<Team,String> leaders = new HashMap<>();
leaders.put(new Team("New York", "development"), "Anne");
leaders.put(new Team("Boston", "development"), "Brian");
leaders.put(new Team("Boston", "marketing"), "Charlie");

Team myTeam = new Team("New York", "development");
String myTeamLeader = leaders.get(myTeam);
```

Ta mong `myTeamLeader` trả về "Anne", nhưng với code hiện tại, nó không trả về như vậy.

> 📝 Ghi chú của người dịch: đã chạy thử, `leaders.get(myTeam)` trả về **`null`**. `HashMap` dùng `hashCode` để chọn "ngăn" (bucket) cần tìm. `myTeam` có hash khác nên `HashMap` tìm sai ngăn, và **không bao giờ gọi tới `equals`**.

Nếu muốn dùng instance của class `Team` làm key của `HashMap`, ta phải override method `hashCode()` sao cho nó tuân thủ contract: **object bằng nhau trả về cùng hashCode**.

Hãy xem một cài đặt mẫu:

```java
@Override
public final int hashCode() {
    int result = 17;
    if (city != null) {
        result = 31 * result + city.hashCode();
    }
    if (department != null) {
        result = 31 * result + department.hashCode();
    }
    return result;
}
```

Sau thay đổi này, `leaders.get(myTeam)` trả về "Anne" như mong đợi.

> 📝 Ghi chú của người dịch: đã chạy thử (dùng `Objects.hash(city, department)`, cho kết quả tương đương), `get` trả về `Anne`. Cài đặt tay ở trên có thể viết gọn thành một dòng:
>
> ```java
> @Override
> public final int hashCode() {
>     return Objects.hash(city, department);
> }
> ```
>
> **Cạm bẫy quan trọng: key có thể thay đổi (mutable key).** Field của `Team` không phải `final`. Nếu sửa field của một key **sau khi** đã `put` vào `HashMap`, hash của nó đổi và entry đó bị "lạc". Đã chạy thử: `put` key "New York", rồi đổi `city` thành "Boston". Kết quả `get(new Team2("Boston", "development"))` là `null`, dù `size()` vẫn là `1` và `containsValue("Anne")` vẫn là `true`. Vì vậy, key của `HashMap`/phần tử của `HashSet` nên là object **bất biến**.

## 4. Khi nào nên override `.equals()` và `.hashCode()`?

Nói chung, ta muốn **override cả hai** `.equals()` và `.hashCode()`, **hoặc không override cái nào**. Ta vừa thấy ở mục 3 hậu quả không mong muốn nếu bỏ qua quy tắc này.

**Domain-Driven Design** (DDD) có thể giúp ta quyết định khi nào nên để nguyên. Với các **entity** (thực thể), tức object có danh tính nội tại, cài đặt mặc định thường hợp lý.

Tuy nhiên, với **value object** (object giá trị), ta thường muốn so sánh bằng nhau dựa trên thuộc tính. Vì vậy, ta muốn override `.equals()` và `.hashCode()`. Hãy nhớ lại class `Money` ở mục 2: 55 USD bằng 55 USD, dù chúng là hai instance riêng biệt.

> 📝 Ghi chú của người dịch: ví dụ dễ hình dung: hai **khách hàng** cùng tên "Nguyễn Văn A" vẫn là hai người khác nhau (entity, phân biệt bằng ID). Còn hai tờ **50.000 đồng** thì như nhau (value object, so theo giá trị). Với entity JPA/Hibernate, chuyện override `equals`/`hashCode` phức tạp hơn và có bài riêng.

## 5. Công cụ hỗ trợ cài đặt

Ta thường **không viết tay** cài đặt của các method này. Như đã thấy, có khá nhiều cạm bẫy.

Một lựa chọn phổ biến là để **IDE sinh** method `.equals()` và `.hashCode()`.

**Apache Commons Lang** và **Google Guava** có các class hỗ trợ giúp viết cả hai method đơn giản hơn.

**Project Lombok** cũng cung cấp annotation `@EqualsAndHashCode`. Một lần nữa, hãy để ý cách `.equals()` và `.hashCode()` "đi cùng nhau" và thậm chí có chung một annotation.

> 📝 Ghi chú của người dịch: từ Java 7, JDK đã có sẵn `Objects.equals` và `Objects.hash`. Từ Java 16, `record` sinh sẵn cả hai, là lựa chọn đầu tiên cho value object.

## 6. Kiểm tra contract

Nếu muốn kiểm tra cài đặt của mình có tuân thủ contract của Java SE và các best practice không, ta có thể dùng thư viện **EqualsVerifier**.

Hãy thêm dependency test Maven của EqualsVerifier:

```xml
<dependency>
    <groupId>nl.jqno.equalsverifier</groupId>
    <artifactId>equalsverifier</artifactId>
    <version>3.15.3</version>
    <scope>test</scope>
</dependency>
```

Giờ hãy kiểm tra class `Team` có tuân thủ contract của `equals()` và `hashCode()` không:

```java
@Test
public void equalsHashCodeContracts() {
    EqualsVerifier.forClass(Team.class).verify();
}
```

Đáng chú ý là EqualsVerifier kiểm tra **cả** method `equals()` lẫn `hashCode()`.

EqualsVerifier **chặt chẽ hơn nhiều** so với contract của Java SE. Ví dụ, nó đảm bảo các method của ta không ném `NullPointerException`. Nó cũng bắt buộc cả hai method, hoặc chính class, phải là `final`.

Cần hiểu rằng cấu hình mặc định của EqualsVerifier **chỉ cho phép field bất biến**. Đây là kiểm tra chặt hơn những gì contract Java SE cho phép. Nó theo khuyến nghị của Domain-Driven Design: value object nên bất biến.

Nếu thấy một số ràng buộc có sẵn là không cần thiết, ta có thể thêm `suppress(Warning.SPECIFIC_WARNING)` vào lời gọi EqualsVerifier.

> 📝 Ghi chú của người dịch: phần EqualsVerifier cần thư viện ngoài nên mình **không chạy thử**. `Warning.SPECIFIC_WARNING` chỉ là tên giữ chỗ. Trong thực tế ta dùng một giá trị cụ thể của enum `Warning`, ví dụ `Warning.NONFINAL_FIELDS` để cho phép field không `final`.

## 7. Kết luận

Trong bài này, ta đã bàn về contract của `equals()` và `hashCode()`. Ta nên nhớ:

- **Luôn override `hashCode()`** nếu override `equals()`
- Override `equals()` và `hashCode()` cho **value object**
- Cẩn thận với cạm bẫy khi **kế thừa** class đã override `equals()` và `hashCode()`
- Cân nhắc dùng IDE hoặc thư viện bên thứ ba để sinh method `equals()` và `hashCode()`
- Cân nhắc dùng EqualsVerifier để kiểm tra cài đặt

## Tóm tắt nhanh

| Quy tắc | Hệ quả khi vi phạm (đã chạy thử) |
|---|---|
| Override `equals` thì override `hashCode` | `HashMap.get` trả về `null` dù có key bằng nhau |
| `equals` phải đối xứng | `cash.equals(voucher)=true` nhưng `voucher.equals(cash)=false` khi subclass thêm field |
| `x.equals(null)` là `false` | Ném NPE hoặc trả sai |
| Key của hash collection nên bất biến | Sửa field sau khi `put` thì entry bị "lạc" |
| Cách viết nhanh, đúng | `Objects.equals` + `Objects.hash`, hoặc dùng `record` |
