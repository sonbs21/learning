# Từ khóa `record` trong Java

> Nguồn: [Java Record Keyword – Baeldung](https://www.baeldung.com/java-record-keyword) (cập nhật lần cuối: 5/11/2025)

## 1. Giới thiệu

Truyền **dữ liệu bất biến** giữa các object là một trong những việc phổ biến nhất, nhưng cũng nhàm chán nhất, trong nhiều ứng dụng Java.

Trước Java 14, việc này đòi hỏi tạo một class với rất nhiều field và method lặp đi lặp lại (boilerplate), dễ mắc lỗi vặt và làm mờ ý đồ của class.

Từ Java 14 (và chính thức trở thành tính năng chuẩn của ngôn ngữ ở **Java 16**), ta có thể dùng **record** để giải quyết các vấn đề này.

Trong bài này, ta sẽ xem kiến thức cơ bản về record: mục đích, các method được sinh tự động, và cách tùy chỉnh.

> 📝 Ghi chú của người dịch: ở Java 14 và 15, record chỉ là tính năng **preview** (phải bật `--enable-preview`). Từ **Java 16** mới dùng bình thường được.

## 2. Mục đích

Ta thường viết class chỉ để **chứa dữ liệu**, như kết quả truy vấn database hay thông tin từ một service.

Trong nhiều trường hợp, dữ liệu này là **bất biến**, vì tính bất biến đảm bảo dữ liệu hợp lệ mà không cần đồng bộ hóa.

Để làm vậy, ta tạo các class dữ liệu với:

- field `private final` cho mỗi phần dữ liệu
- getter cho mỗi field
- constructor `public` có đối số tương ứng với mỗi field
- method `equals` trả về `true` cho các object cùng class khi mọi field đều khớp
- method `hashCode` trả về cùng giá trị khi mọi field đều khớp
- method `toString` gồm tên class, tên từng field và giá trị tương ứng

Ví dụ, ta tạo một class dữ liệu `Person` đơn giản có tên và địa chỉ:

```java
public class Person {

    private final String name;
    private final String address;

    public Person(String name, String address) {
        this.name = name;
        this.address = address;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        } else if (!(obj instanceof Person)) {
            return false;
        } else {
            Person other = (Person) obj;
            return Objects.equals(name, other.name)
              && Objects.equals(address, other.address);
        }
    }

    @Override
    public String toString() {
        return "Person [name=" + name + ", address=" + address + "]";
    }

    // getter tiêu chuẩn
}
```

Cách này đạt mục tiêu, nhưng có **hai vấn đề**:

- Có quá nhiều code lặp
- Ta làm **mờ mục đích** của class: biểu diễn một người có tên và địa chỉ

Với vấn đề thứ nhất, ta phải lặp lại quy trình tẻ nhạt này cho mỗi class dữ liệu: tạo field cho từng dữ liệu, tạo `equals`, `hashCode`, `toString`, và tạo constructor nhận mọi field.

IDE có thể tự sinh phần lớn code này, nhưng **không tự cập nhật** khi ta thêm field mới. Ví dụ, thêm một field mới thì ta phải tự sửa `equals` để tính cả field đó.

Với vấn đề thứ hai, phần code thừa che đi sự thật rằng class này chỉ đơn giản là một class dữ liệu có hai field `String` là `name` và `address`.

Cách tốt hơn là **khai báo tường minh** rằng class của ta là một class dữ liệu.

## 3. Cơ bản

Từ JDK 14, ta có thể thay các class dữ liệu lặp lại bằng **record**. Record là **class dữ liệu bất biến**, chỉ cần khai báo **kiểu và tên** của các field.

Các method `equals`, `hashCode`, `toString`, cùng các field `private final` và constructor `public`, đều được **trình biên dịch Java sinh ra**.

Để tạo record `Person`, ta dùng từ khóa `record`:

```java
public record Person (String name, String address) {}
```

> 📝 Ghi chú của người dịch: các phần `String name, String address` trong ngoặc gọi là **component** (thành phần) của record. Một dòng này thay thế toàn bộ class `Person` hơn 40 dòng ở mục 2.

### 3.1. Constructor

Với record, một constructor `public` có đối số cho mỗi field được **sinh tự động**. Nó gọi là **canonical constructor** (constructor chuẩn).

Với record `Person`, constructor tương đương là:

```java
public Person(String name, String address) {
    this.name = name;
    this.address = address;
}
```

Constructor này dùng y như của class để tạo object từ record:

```java
Person person = new Person("John Doe", "100 Linda Ln.");
```

### 3.2. Getter

Ta cũng được **miễn phí** các method getter `public`, có **tên trùng với tên field**.

Với record `Person`, đó là getter `name()` và `address()`:

```java
@Test
public void givenValidNameAndAddress_whenGetNameAndAddress_thenExpectedValuesReturned() {
    String name = "John Doe";
    String address = "100 Linda Ln.";

    Person person = new Person(name, address);

    assertEquals(name, person.name());
    assertEquals(address, person.address());
}
```

> 📝 Ghi chú của người dịch: lưu ý tên là `name()`, **không phải** `getName()`. Một số thư viện cũ (dựa vào quy ước JavaBeans) có thể không nhận ra các getter này. Record cũng **không có setter**.

### 3.3. `equals`

Ngoài ra, method `equals` cũng được sinh sẵn.

Method này trả về `true` nếu object truyền vào **cùng kiểu** và giá trị của **mọi field đều khớp**:

```java
@Test
public void givenSameNameAndAddress_whenEquals_thenPersonsEqual() {
    String name = "John Doe";
    String address = "100 Linda Ln.";

    Person person1 = new Person(name, address);
    Person person2 = new Person(name, address);

    assertTrue(person1.equals(person2));
}
```

Nếu có field nào khác nhau giữa hai instance `Person`, `equals` sẽ trả về `false`.

> 📝 Ghi chú của người dịch: có một cạm bẫy với **component là mảng**. `equals` sinh tự động so sánh mảng bằng **tham chiếu**, không so nội dung. Đã chạy thử với `record Arr(int[] data)`: `new Arr(new int[]{1}).equals(new Arr(new int[]{1}))` trả về **`false`**. Nên dùng `List` thay cho mảng trong record, hoặc tự override `equals`/`hashCode`.

### 3.4. `hashCode`

Tương tự `equals`, method `hashCode` tương ứng cũng được sinh sẵn.

`hashCode` trả về **cùng giá trị** cho hai object `Person` nếu mọi field của chúng khớp nhau (trừ trường hợp xung đột do nghịch lý ngày sinh):

```java
@Test
public void givenSameNameAndAddress_whenHashCode_thenPersonsEqual() {
    String name = "John Doe";
    String address = "100 Linda Ln.";

    Person person1 = new Person(name, address);
    Person person2 = new Person(name, address);

    assertEquals(person1.hashCode(), person2.hashCode());
}
```

Giá trị `hashCode` **nhiều khả năng** sẽ khác nếu có field khác nhau. Nhưng contract của `hashCode()` **không đảm bảo** điều đó.

> 📝 Ghi chú của người dịch: xem thêm bài `1 - Language Basics/09 - Guide to hashCode() in Java.md`. Chiều ngược lại mới là bắt buộc: hai object `equals` nhau **phải** có `hashCode` bằng nhau. Còn hai object khác nhau có cùng `hashCode` (xung đột) là hợp lệ.

### 3.5. `toString`

Cuối cùng, ta cũng được method `toString` trả về chuỗi gồm **tên record**, rồi tới **tên từng field và giá trị** tương ứng, đặt trong ngoặc vuông.

Vì vậy, tạo `Person` với tên `"John Doe"` và địa chỉ `"100 Linda Ln."` sẽ cho kết quả `toString`:

```
Person[name=John Doe, address=100 Linda Ln.]
```

> 📝 Ghi chú của người dịch: đã chạy thử, kết quả khớp đúng định dạng này.

## 4. Constructor

Dù constructor `public` được sinh sẵn, ta vẫn có thể **tùy chỉnh** cài đặt của nó.

Việc tùy chỉnh này dành cho **kiểm tra hợp lệ** (validation) và nên giữ đơn giản nhất có thể.

Ví dụ, ta có thể đảm bảo `name` và `address` truyền vào record `Person` không `null` bằng cài đặt constructor sau:

```java
public record Person(String name, String address) {
    public Person {
        Objects.requireNonNull(name);
        Objects.requireNonNull(address);
    }
}
```

> 📝 Ghi chú của người dịch: dạng `public Person { ... }` **không có ngoặc tham số** gọi là **compact constructor**. Code trong đó chạy **trước** khi các field được gán tự động ở cuối. Vì vậy, ngoài kiểm tra, ta còn có thể **chuẩn hóa** tham số bằng cách gán lại chúng (không phải `this.address`, mà là chính tham số `address`):
>
> ```java
> public Person {
>     Objects.requireNonNull(name);
>     address = address == null ? "Unknown" : address.trim();
> }
> ```
>
> Đã chạy thử, `new Person("John Doe", "  100 Linda Ln.  ")` in ra `Person[name=John Doe, address=100 Linda Ln.]`, tức khoảng trắng đã bị cắt.

Ta cũng có thể tạo **constructor mới** với danh sách đối số khác:

```java
public record Person(String name, String address) {
    public Person(String name) {
        this(name, "Unknown");
    }
}
```

> 📝 Ghi chú của người dịch: constructor bổ sung như vậy **bắt buộc** phải gọi (trực tiếp hoặc gián tiếp) canonical constructor bằng `this(...)`. Đã chạy thử, `new Person("Ann")` cho kết quả `Person[name=Ann, address=Unknown]`.

Giống constructor của class, các field có thể tham chiếu bằng từ khóa `this` (ví dụ `this.name` và `this.address`), còn các đối số trùng tên với field (tức `name` và `address`).

Lưu ý: tạo một constructor có **cùng đối số** với constructor `public` được sinh ra là hợp lệ, nhưng khi đó **phải tự khởi tạo từng field**:

```java
public record Person(String name, String address) {
    public Person(String name, String address) {
        this.name = name;
        this.address = address;
    }
}
```

Ngoài ra, khai báo **cả** compact constructor **lẫn** constructor có danh sách đối số trùng với constructor được sinh ra sẽ gây **lỗi biên dịch**.

Vì vậy, code sau sẽ không biên dịch được:

```java
public record Person(String name, String address) {
    public Person {
        Objects.requireNonNull(name);
        Objects.requireNonNull(address);
    }

    public Person(String name, String address) {
        this.name = name;
        this.address = address;
    }
}
```

> 📝 Ghi chú của người dịch: đã chạy thử, lỗi là `error: constructor P1(String,String) is already defined in record P1`. Lý do là compact constructor **chính là** canonical constructor viết gọn, nên viết thêm bản đầy đủ là định nghĩa nó hai lần.

## 5. Biến và method `static`

Giống class Java thông thường, record cũng có thể chứa biến và method `static`.

Ta khai báo biến `static` bằng cú pháp giống class:

```java
public record Person(String name, String address) {
    public static String UNKNOWN_ADDRESS = "Unknown";
}
```

Tương tự, ta khai báo method `static` bằng cú pháp giống class:

```java
public record Person(String name, String address) {
    public static Person unnamed(String address) {
        return new Person("Unnamed", address);
    }
}
```

Sau đó ta tham chiếu cả biến lẫn method `static` qua tên record:

```java
Person.UNKNOWN_ADDRESS
Person.unnamed("100 Linda Ln.");
```

> 📝 Ghi chú của người dịch: `UNKNOWN_ADDRESS` viết IN HOA như hằng số nhưng **thiếu `final`**, nên ai cũng gán lại được. Nên viết `public static final String UNKNOWN_ADDRESS = "Unknown";` (xem bài `15 - The final Keyword in Java.md`).

## 6. Kết luận

Trong bài này, ta đã xem từ khóa `record` được giới thiệu từ Java 14, gồm các khái niệm cơ bản và những chi tiết tinh tế.

Nhờ record và các method do trình biên dịch sinh ra, ta có thể giảm code lặp và tăng độ tin cậy cho các class bất biến.

> 📝 Ghi chú của người dịch: một số giới hạn của record mà bài gốc không nhắc. Mình đã chạy thử trên JDK 21:
>
> - Record **ngầm `extends java.lang.Record`** và là **`final`**. Kết quả `Person.class.getSuperclass()` là `class java.lang.Record`, và `final=true`. Vì vậy record **không `extends`** class khác được (viết `record P3(...) extends Base` sẽ lỗi cú pháp), và cũng không bị class khác kế thừa. Record vẫn `implements` interface được.
> - Record **không được khai báo thêm field instance**. Viết `record P2(String name) { private int age; }` thì báo `error: field declaration must be static`.
> - Record chỉ **bất biến nông**. Đã chạy thử với `record Team(String name, List<String> members)`: sửa list bên ngoài lẫn gọi `team.members().add(...)` đều làm thay đổi nội dung record (in ra `members=[a, b, c]`). Muốn bất biến thật thì sao chép phòng thủ trong compact constructor: `members = List.copyOf(members);`.

## Tóm tắt nhanh

| Được sinh tự động | Ghi chú |
|---|---|
| Field `private final` cho mỗi component | Không thêm được field instance khác |
| Canonical constructor `public` | Tùy chỉnh bằng compact constructor `Person { ... }` |
| Getter `name()`, `address()` | Không có tiền tố `get`, không có setter |
| `equals` / `hashCode` | So sánh theo mọi component (mảng so theo tham chiếu!) |
| `toString` | Dạng `Person[name=..., address=...]` |
| Ngầm `final`, `extends Record` | Không kế thừa được, nhưng `implements` interface được |
