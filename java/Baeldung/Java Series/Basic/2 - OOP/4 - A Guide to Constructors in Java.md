# Hướng dẫn về Constructor trong Java

> Nguồn: [A Guide to Constructors in Java – Baeldung](https://www.baeldung.com/java-constructors) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

Constructor là **người gác cổng** của thiết kế hướng đối tượng.

Trong bài này, ta sẽ thấy constructor đóng vai trò là **nơi duy nhất** để khởi tạo trạng thái bên trong của object đang được tạo.

Hãy bắt đầu bằng cách tạo một object đơn giản biểu diễn tài khoản ngân hàng.

## 2. Chuẩn bị tài khoản ngân hàng

Giả sử ta cần tạo một class biểu diễn tài khoản ngân hàng. Nó chứa **Tên**, **Ngày mở** và **Số dư**.

Ta cũng override method `toString` để in thông tin ra console:

```java
class BankAccount {
    String name;
    LocalDateTime opened;
    double balance;

    @Override
    public String toString() {
        return String.format("%s, %s, %f",
          this.name, this.opened.toString(), this.balance);
    }
}
```

Class này đã có đủ field cần để lưu thông tin tài khoản, nhưng **chưa có constructor nào**.

Điều đó có nghĩa là nếu tạo object mới, các field sẽ không được khởi tạo:

```java
BankAccount account = new BankAccount();
account.toString();
```

Chạy `toString` ở trên sẽ ném exception, vì `name` và `opened` vẫn là `null`:

```
java.lang.NullPointerException
  at com.baeldung.constructors.BankAccount.toString(BankAccount.java:12)
  at com.baeldung.constructors.ConstructorUnitTest
  .givenNoExplicitContructor_whenUsed_thenFails(ConstructorUnitTest.java:23)
```

> 📝 Ghi chú của người dịch: chính xác hơn, **chỉ `opened`** gây ra NPE, vì code gọi `this.opened.toString()` trên một tham chiếu `null`. Còn `name` là `null` thì không sao: `String.format("%s", null)` chỉ in ra chữ `null`. Chạy thử trên JDK 21:
>
> ```
> Cannot invoke "java.time.LocalDateTime.toString()" because "this.opened" is null
> ```
>
> Một class chỉ có `name = null` còn `opened` đã có giá trị thì in ra `null, 2018-06-29T06:30` bình thường.

## 3. Constructor không tham số

Hãy sửa lỗi đó bằng một constructor:

```java
class BankAccount {
    public BankAccount() {
        this.name = "";
        this.opened = LocalDateTime.now();
        this.balance = 0.0d;
    }
}
```

Để ý vài điều về constructor vừa viết. Thứ nhất, nó là một method nhưng **không có kiểu trả về**. Đó là vì constructor ngầm "trả về" kiểu của object mà nó tạo ra. Giờ gọi `new BankAccount()` sẽ chạy constructor ở trên.

> 📝 Ghi chú của người dịch: theo JLS, constructor **không phải là method**. Nó không được kế thừa, không override được, và thực ra không "trả về" gì. Chính `new` cấp phát object, rồi constructor chỉ **khởi tạo** object đó. Nếu thêm kiểu trả về, ví dụ `public void BankAccount() {...}`, thì nó trở thành **một method bình thường** trùng tên class chứ không còn là constructor. Đây là một lỗi hay gặp.

Thứ hai, nó **không nhận tham số**. Loại constructor này gọi là **constructor không tham số** (no-argument constructor).

Nhưng sao lần đầu ta không cần nó? Vì khi ta **không tự viết constructor nào**, trình biên dịch sẽ thêm một **constructor mặc định không tham số**.

Đó là lý do lần đầu ta vẫn tạo được object dù không viết constructor. Constructor mặc định không tham số chỉ đặt mọi thành viên về **giá trị mặc định**.

Với object, giá trị đó là `null`, và chính nó gây ra exception ta thấy lúc trước.

> 📝 Ghi chú của người dịch: xem thêm ghi chú ở bài `1 - Java Classes and Objects.md`. Giá trị mặc định do JVM gán khi cấp phát object, chứ constructor mặc định không chủ động gán gì.

## 4. Constructor có tham số

Lợi ích thực sự của constructor là giúp **giữ tính đóng gói** khi đưa trạng thái vào object.

Để làm được việc có ích với tài khoản ngân hàng này, ta cần đưa được giá trị ban đầu vào object.

Muốn vậy, hãy viết một **constructor có tham số** (parameterized constructor), tức constructor nhận vào một số đối số:

```java
class BankAccount {
    public BankAccount() { ... }
    public BankAccount(String name, LocalDateTime opened, double balance) {
        this.name = name;
        this.opened = opened;
        this.balance = balance;
    }
}
```

Giờ ta có thể dùng class `BankAccount` cho việc có ích:

```java
LocalDateTime opened = LocalDateTime.of(2018, Month.JUNE, 29, 06, 30, 00);
BankAccount account = new BankAccount("Tom", opened, 1000.0f);
account.toString();
```

Lưu ý class giờ có **2 constructor**: một constructor không tham số viết tường minh và một constructor có tham số.

Ta có thể tạo bao nhiêu constructor cũng được, nhưng có lẽ không nên tạo quá nhiều, vì sẽ hơi khó hiểu.

Nếu thấy code có quá nhiều constructor, vài **Creational Design Pattern** (mẫu thiết kế khởi tạo) có thể giúp ích.

> 📝 Ghi chú của người dịch: bài gốc truyền `1000.0f` (kiểu `float`) vào tham số `double`. Code vẫn chạy vì Java tự nới `float` sang `double`, nhưng viết `1000.0` sẽ tự nhiên hơn. Ngoài ra, với tiền thật nên dùng `BigDecimal`, vì `double` có sai số làm tròn. Pattern hay gặp nhất cho trường hợp "quá nhiều constructor" là **Builder**.

## 5. Copy Constructor

Constructor không chỉ giới hạn ở việc khởi tạo. Chúng còn dùng để tạo object theo những cách khác. Giả sử ta cần tạo một tài khoản mới từ tài khoản có sẵn.

Tài khoản mới phải có **cùng tên** với tài khoản cũ, **ngày mở là hôm nay** và **không có tiền**. Ta làm được việc đó bằng **copy constructor**:

```java
public BankAccount(BankAccount other) {
    this.name = other.name;
    this.opened = LocalDateTime.now();
    this.balance = 0.0f;
}
```

Giờ ta có hành vi sau:

```java
LocalDateTime opened = LocalDateTime.of(2018, Month.JUNE, 29, 06, 30, 00);
BankAccount account = new BankAccount("Tim", opened, 1000.0f);
BankAccount newAccount = new BankAccount(account);

assertThat(account.getName()).isEqualTo(newAccount.getName());
assertThat(account.getOpened()).isNotEqualTo(newAccount.getOpened());
assertThat(newAccount.getBalance()).isEqualTo(0.0f);
```

> 📝 Ghi chú của người dịch: test này gọi `getName()`, `getOpened()`, `getBalance()`, nhưng bài gốc không viết các getter đó (có lẽ nằm trong code trên GitHub). Copy constructor "chuẩn" thường sao chép **toàn bộ** trạng thái. Ví dụ này là một biến thể có chủ ý, chỉ lấy tên.

## 6. Constructor nối chuỗi

Tất nhiên, ta có thể suy ra một số tham số của constructor, hoặc cho chúng giá trị mặc định.

Ví dụ, ta có thể tạo tài khoản mới chỉ với tên.

Vậy hãy tạo một constructor nhận tham số `name`, còn các tham số khác lấy giá trị mặc định:

```java
public BankAccount(String name, LocalDateTime opened, double balance) {
    this.name = name;
    this.opened = opened;
    this.balance = balance;
}
public BankAccount(String name) {
    this(name, LocalDateTime.now(), 0.0f);
}
```

Với từ khóa **`this`**, ta đang gọi constructor khác (của cùng class).

Cần nhớ: nếu muốn gọi constructor của **lớp cha**, ta dùng **`super`** thay vì `this`.

Cũng nhớ rằng lời gọi `this` hoặc `super` **luôn phải là câu lệnh đầu tiên**.

> 📝 Ghi chú của người dịch: quy tắc "phải là câu lệnh đầu tiên" đúng đến **Java 21** (JDK mình đang dùng). Các bản Java mới hơn có tính năng **Flexible Constructor Bodies**: preview từ Java 22, chính thức ở **Java 25** (JEP 513). Tính năng này cho phép viết câu lệnh **trước** `this(...)`/`super(...)`, ví dụ để kiểm tra tham số, miễn là chưa dùng tới `this`. Phần này mình nói theo hiểu biết, chưa chạy thử. Ngoài ra, nếu constructor không tự gọi `this(...)` hay `super(...)`, trình biên dịch sẽ tự chèn `super()`.

## 7. Value Type

Một cách dùng thú vị của constructor trong Java là tạo **Value Object**. Value object là object **không thay đổi trạng thái bên trong** sau khi được khởi tạo.

Tức là object đó **bất biến** (immutable). Tính bất biến trong Java có khá nhiều sắc thái, cần cẩn thận khi thiết kế object.

Hãy tạo một class bất biến:

```java
class Transaction {
    final BankAccount bankAccount;
    final LocalDateTime date;
    final double amount;

    public Transaction(BankAccount account, LocalDateTime date, double amount) {
        this.bankAccount = account;
        this.date = date;
        this.amount = amount;
    }
}
```

Lưu ý giờ ta dùng từ khóa **`final`** khi khai báo các thành viên. Nghĩa là mỗi thành viên đó chỉ được khởi tạo **trong constructor** của class, và không gán lại được trong method nào khác về sau. Ta đọc được giá trị, nhưng không đổi được.

Nếu tạo nhiều constructor cho class `Transaction`, **mỗi constructor đều phải khởi tạo mọi biến `final`**. Không làm vậy sẽ **lỗi biên dịch**.

> 📝 Ghi chú của người dịch: vài chỗ cần nói chính xác hơn:
>
> - Field `final` còn có thể được gán **ngay khi khai báo** (`final double amount = 0;`) hoặc trong **khối khởi tạo instance** `{ ... }`, không chỉ trong constructor.
> - Constructor nào gọi `this(...)` thì **không cần** tự gán field `final`, vì constructor được gọi tới đã gán rồi. Đã chạy thử: `Tx() { this(0.0); }` biên dịch được và `new Tx().amount` in ra `0.0`.
> - `Transaction` chỉ bất biến **nông** (shallow). Field `bankAccount` không gán lại được, nhưng bản thân object `BankAccount` vẫn sửa được (ví dụ `transaction.bankAccount.balance = 0`). Xem thêm bài `1 - Language Basics/12 - Immutable Objects in Java.md`.
> - Từ Java 16, cách gọn nhất để viết value object là dùng **`record`**: `record Transaction(BankAccount bankAccount, LocalDateTime date, double amount) {}`.

## 8. Kết luận

Ta đã đi qua các cách khác nhau mà constructor dùng để tạo object. Khi dùng hợp lý, constructor là khối xây dựng cơ bản của thiết kế hướng đối tượng trong Java.

## Tóm tắt nhanh

| Loại constructor | Khi nào dùng |
|---|---|
| Mặc định (do compiler thêm) | Chỉ có khi class **không khai báo** constructor nào |
| Không tham số (tự viết) | Muốn có giá trị ban đầu hợp lý thay vì `null`/`0` |
| Có tham số | Bắt người dùng truyền đủ dữ liệu ngay khi tạo object |
| Copy constructor | Tạo object mới dựa trên object có sẵn |
| Nối chuỗi `this(...)` | Tránh lặp code, cho tham số giá trị mặc định |
| Gọi `super(...)` | Khởi tạo phần trạng thái thuộc lớp cha |
