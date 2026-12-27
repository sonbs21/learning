# Cách tạo bản sao sâu (Deep Copy) của object trong Java

> Nguồn: [How to Make a Deep Copy of an Object in Java – Baeldung](https://www.baeldung.com/java-deep-copy) (cập nhật lần cuối: 26/3/2025)

## 1. Giới thiệu

Khi muốn sao chép một object trong Java, có hai khả năng cần cân nhắc: **bản sao nông** (shallow copy) và **bản sao sâu** (deep copy).

Với cách **sao chép nông**, ta chỉ sao chép giá trị các field, nên bản sao có thể **phụ thuộc** vào object gốc. Với cách **sao chép sâu**, ta đảm bảo mọi object trong cây (object graph) đều được sao chép sâu, nên bản sao không phụ thuộc vào bất kỳ object nào tồn tại trước đó mà có thể thay đổi.

Trong bài này, ta sẽ so sánh hai cách tiếp cận này và học **bốn** phương pháp để cài đặt deep copy.

> 📝 Ghi chú của người dịch: bài nói "bốn phương pháp", nhưng thực tế trình bày **năm**: copy constructor, `Cloneable`, Apache Commons Lang, Gson, Jackson.

## 2. Cài đặt Maven

Ta sẽ dùng ba dependency Maven là Gson, Jackson và Apache Commons Lang để thử các cách deep copy khác nhau.

Thêm các dependency này vào `pom.xml`:

```xml
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.14.0</version>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.17.2</version>
</dependency>
```

Phiên bản mới nhất của Gson, Jackson và Apache Commons Lang có trên Maven Central.

## 3. Model

Để so sánh các cách sao chép object, ta cần hai class:

```java
class Address {

    private String street;
    private String city;
    private String country;

    // standard constructors, getters and setters
}
```

```java
class User {

    private String firstName;
    private String lastName;
    private Address address;

    // standard constructors, getters and setters
}
```

## 4. Bản sao nông (Shallow Copy)

**Bản sao nông** là bản sao trong đó ta chỉ chép giá trị các field từ object này sang object khác:

```java
@Test
public void whenShallowCopying_thenObjectsShouldNotBeSame() {

    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);

    User shallowCopy = new User(
      pm.getFirstName(), pm.getLastName(), pm.getAddress());

    assertThat(shallowCopy)
      .isNotSameAs(pm);
}
```

Trong trường hợp này, `pm != shallowCopy`, nghĩa là chúng là hai object khác nhau. Tuy nhiên, vấn đề là khi ta thay đổi bất kỳ thuộc tính nào của `address` gốc, điều đó cũng ảnh hưởng tới `address` của `shallowCopy`.

Ta sẽ không cần bận tâm nếu `Address` là bất biến, nhưng nó không phải:

```java
@Test
public void whenModifyingOriginalObject_ThenCopyShouldChange() {

    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    User shallowCopy = new User(
      pm.getFirstName(), pm.getLastName(), pm.getAddress());

    address.setCountry("Great Britain");
    assertThat(shallowCopy.getAddress().getCountry())
      .isEqualTo(pm.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch: đã chạy thử: sau `setCountry("Great Britain")`, bản sao nông cũng thấy `Great Britain`, vì `pm` và `shallowCopy` **cùng trỏ tới một object `Address`**. Ý "không cần bận tâm nếu `Address` bất biến" rất quan trọng: với object bất biến (`String`, `Integer`, `record` chỉ chứa giá trị bất biến), chia sẻ tham chiếu là an toàn, nên sao chép nông là đủ.

## 5. Bản sao sâu (Deep Copy)

**Bản sao sâu** là giải pháp cho vấn đề này. Ưu điểm của nó là mọi object mutable trong object graph đều được **sao chép đệ quy**.

Vì bản sao không phụ thuộc vào object mutable nào được tạo trước đó, nó sẽ không bị sửa đổi ngoài ý muốn như ta thấy ở bản sao nông.

Trong các phần sau, ta sẽ xem một số cách cài đặt deep copy và minh hoạ ưu điểm này.

### 5.1. Copy Constructor

Cách cài đặt đầu tiên dựa trên **copy constructor**:

```java
public Address(Address that) {
    this(that.getStreet(), that.getCity(), that.getCountry());
}
```

```java
public User(User that) {
    this(that.getFirstName(), that.getLastName(), new Address(that.getAddress()));
}
```

Trong cách cài đặt deep copy trên, ta không tạo `String` mới trong copy constructor vì `String` là class bất biến.

Vì vậy, chúng không thể bị sửa đổi ngoài ý muốn. Hãy xem nó có hoạt động không:

```java
@Test
public void whenModifyingOriginalObject_thenCopyShouldNotChange() {
    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    User deepCopy = new User(pm);

    address.setCountry("Great Britain");
    assertNotEquals(
      pm.getAddress().getCountry(),
      deepCopy.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: bản sao bằng copy constructor vẫn giữ `England` sau khi gốc đổi thành `Great Britain`.
> - Copy constructor của `User` **ném NPE nếu `address` là `null`**, vì `new Address(null)` gọi `that.getStreet()` trên `null` (đã chạy thử). Nên viết `that.address == null ? null : new Address(that.address)`.
> - Copy constructor không sao chép đúng kiểu với kế thừa: nếu `address` thực ra là một `ForeignAddress extends Address`, `new Address(...)` chỉ tạo ra `Address` và **mất phần của subclass**.

### 5.2. Interface `Cloneable`

Cách cài đặt thứ hai dựa trên method `clone` kế thừa từ `Object`. Method này là `protected`, nhưng ta cần override nó thành `public`.

Ta cũng thêm **marker interface** `Cloneable` vào các class để chỉ ra rằng class thực sự có thể clone.

Thêm method `clone()` vào class `Address`:

```java
@Override
public Object clone() {
    try {
        return (Address) super.clone();
    } catch (CloneNotSupportedException e) {
        return new Address(this.street, this.getCity(), this.getCountry());
    }
}
```

Giờ cài đặt `clone()` cho class `User`:

```java
@Override
public Object clone() {
    User user = null;
    try {
        user = (User) super.clone();
    } catch (CloneNotSupportedException e) {
        user = new User(
          this.getFirstName(), this.getLastName(), this.getAddress());
    }
    user.address = (Address) this.address.clone();
    return user;
}
```

Lưu ý rằng lời gọi `super.clone()` trả về **bản sao nông** của object, nhưng ta tự gán bản sao sâu cho các field mutable, nên kết quả đúng:

```java
@Test
public void whenModifyingOriginalObject_thenCloneCopyShouldNotChange() {
    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    User deepCopy = (User) pm.clone();

    address.setCountry("Great Britain");

    assertThat(deepCopy.getAddress().getCountry())
      .isNotEqualTo(pm.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch:
> - **Kiểu trả về covariant.** Từ Java 5, method override được trả về kiểu con. Viết `public Address clone()` và `public User clone()` thì khỏi phải ép kiểu `(User) pm.clone()` ở phía gọi.
> - **Khối `catch` đang che giấu lỗi.** `CloneNotSupportedException` chỉ xảy ra khi **quên `implements Cloneable`** (đã chạy thử: class không có `Cloneable` gọi `super.clone()` ném `java.lang.CloneNotSupportedException`). Đó là lỗi lập trình, nên ném luôn `throw new AssertionError(e);` để phát hiện sớm, thay vì âm thầm tạo object bằng cách khác.
> - Mình đã chạy lại ví dụ với hai sửa đổi trên: bản `clone()` vẫn giữ `England`.
> - `Cloneable` được coi là thiết kế kém (Joshua Bloch, *Effective Java*, Item 13): nó là marker interface **không có method `clone`**, `Object.clone()` tạo object **không qua constructor**, và nó không hợp với field `final` (không gán lại được field `final` sau `super.clone()`). Thường nên ưu tiên copy constructor hoặc static factory `copyOf(...)`.

## 6. Thư viện bên ngoài

Các ví dụ trên trông đơn giản, nhưng đôi khi không dùng được khi ta **không thể thêm constructor** hay override method `clone`.

Điều này có thể xảy ra khi ta không sở hữu code, hoặc khi object graph phức tạp tới mức ta sẽ không kịp tiến độ dự án nếu tập trung viết thêm constructor hay cài đặt `clone` cho mọi class trong object graph.

Vậy ta làm gì? Trong trường hợp đó, ta có thể dùng thư viện bên ngoài. Để có deep copy, ta có thể **serialize object rồi deserialize nó thành một object mới**.

Hãy xem vài ví dụ.

> 📝 Ghi chú của người dịch: các cách dựa trên serialization **chậm hơn nhiều** so với copy constructor (phải chuyển toàn bộ object graph thành byte/JSON rồi dựng lại), nên tránh dùng trong vòng lặp nóng. Mình **không chạy** ba ví dụ thư viện bên dưới; thay vào đó đã thử deep copy bằng Java serialization thuần (`ObjectOutputStream` → `ObjectInputStream`, giống cơ chế của `SerializationUtils.clone`): bản sao vẫn giữ `England`.

### 6.1. Apache Commons Lang

Apache Commons Lang có `SerializationUtils#clone`, thực hiện deep copy khi **mọi class trong object graph đều implement interface `Serializable`**.

Nếu method gặp class không serialize được, nó sẽ thất bại và ném `SerializationException` (unchecked).

Vì vậy, ta cần thêm interface `Serializable` vào các class:

```java
@Test
public void whenModifyingOriginalObject_thenCommonsCloneShouldNotChange() {
    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    User deepCopy = (User) SerializationUtils.clone(pm);

    address.setCountry("Great Britain");

    assertThat(deepCopy.getAddress().getCountry())
      .isNotEqualTo(pm.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch: theo Javadoc, chữ ký là `public static <T extends Serializable> T clone(T object)`, tức method đã generic, nên ép kiểu `(User)` là thừa. Lưu ý field `transient` (bài 27) sẽ **không được sao chép** mà nhận giá trị mặc định.

### 6.2. JSON Serialization với Gson

Một cách serialize khác là dùng **JSON**. Gson là thư viện dùng để chuyển object thành JSON và ngược lại.

Khác với Apache Commons Lang, Gson **không cần** interface `Serializable` để chuyển đổi. Ngoài ra, field `transient` không được phép với Gson.

Hãy xem nhanh một ví dụ:

```java
@Test
public void whenModifyingOriginalObject_thenGsonCloneShouldNotChange() {
    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    Gson gson = new Gson();
    User deepCopy = gson.fromJson(gson.toJson(pm), User.class);

    address.setCountry("Great Britain");

    assertThat(deepCopy.getAddress().getCountry())
      .isNotEqualTo(pm.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch:
> - Câu "field `transient` không được phép với Gson" là **diễn đạt sai**. Gson vẫn chấp nhận class có field `transient`; nó chỉ **bỏ qua** các field đó khi serialize (hành vi mặc định, theo tài liệu Gson), nên trong bản sao chúng nhận giá trị mặc định, giống như Java serialization.
> - JSON chỉ lưu dữ liệu, không lưu kiểu runtime. Nếu field `address` thực ra chứa một subclass của `Address`, Gson sẽ dựng lại theo **kiểu khai báo** `Address`, nên phần của subclass bị mất.

### 6.3. JSON Serialization với Jackson

**Jackson** là một thư viện khác hỗ trợ JSON serialization. Cách cài đặt này rất giống với Gson, nhưng ta cần thêm **constructor mặc định** (không tham số) vào các class.

Hãy xem ví dụ:

```java
@Test
public void whenModifyingOriginalObject_thenJacksonCopyShouldNotChange()
  throws IOException {
    Address address = new Address("Downing St 10", "London", "England");
    User pm = new User("Prime", "Minister", address);
    ObjectMapper objectMapper = new ObjectMapper();

    User deepCopy = objectMapper
      .readValue(objectMapper.writeValueAsString(pm), User.class);

    address.setCountry("Great Britain");

    assertThat(deepCopy.getAddress().getCountry())
      .isNotEqualTo(pm.getAddress().getCountry());
}
```

> 📝 Ghi chú của người dịch: ngoài constructor mặc định, Jackson mặc định cần **getter** (hoặc field `public`) để serialize và **setter** để deserialize, vì nó không đọc field `private` trực tiếp như Gson. Trong model của bài, "standard getters and setters" đã có sẵn nên chạy được. Với `record`, Jackson 2.12+ dùng canonical constructor nên không cần constructor mặc định.

## 7. Kết luận

Nên dùng cách nào khi tạo deep copy? Quyết định cuối cùng thường phụ thuộc vào các class ta sẽ sao chép, và việc ta có sở hữu các class trong object graph hay không.

## Tóm tắt nhanh

| Cách | Cần gì | Ưu | Nhược |
|---|---|---|---|
| Sao chép nông | Không | Nhanh | Chia sẻ object mutable bên trong (đã chạy thử: bản sao đổi theo gốc) |
| Copy constructor | Sở hữu code | Rõ ràng, nhanh, hợp `final` | Phải viết tay từng class; NPE nếu field `null`; mất kiểu subclass |
| `Cloneable` + `clone()` | `implements Cloneable`, override `public` | Giữ kiểu runtime | Thiết kế kém, không hợp field `final`; nên trả kiểu covariant và ném `AssertionError` |
| Commons `SerializationUtils.clone` | Mọi class `Serializable` | Tự động, sâu toàn bộ | Chậm; field `transient` mất |
| Gson | Không cần `Serializable` | Tự động | Chậm; bỏ qua `transient`; mất kiểu subclass |
| Jackson | Constructor mặc định + getter/setter | Tự động | Chậm; cấu hình phức tạp hơn |

Nếu object bất biến (`String`, `record` chứa giá trị bất biến), không cần deep copy.
