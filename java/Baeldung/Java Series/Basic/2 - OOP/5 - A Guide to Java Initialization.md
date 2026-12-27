# Hướng dẫn tạo và khởi tạo Object trong Java

> Nguồn: [A Guide to Creating Objects in Java (java-initialization) – Baeldung](https://www.baeldung.com/java-initialization) (cập nhật lần cuối: 11/2/2026)

## 1. Tổng quan

Nói đơn giản, trước khi làm việc với một object trên JVM, object đó phải được **khởi tạo** (initialize).

Trong bài này, ta sẽ xem các cách khác nhau để khởi tạo kiểu nguyên thủy (primitive) và object.

## 2. Khai báo và khởi tạo

Hãy bắt đầu bằng việc thống nhất khái niệm.

**Khai báo** (declaration) là việc định nghĩa biến, kèm kiểu và tên của nó.

Ở đây ta khai báo biến `id`:

```java
int id;
```

Còn **khởi tạo** (initialization) là việc **gán giá trị**:

```java
id = 1;
```

Để minh họa, ta tạo class `User` có thuộc tính `name` và `id`:

```java
public class User {
    private String name;
    private int id;

    // constructor, getter, setter tiêu chuẩn
}
```

Tiếp theo, ta sẽ thấy việc khởi tạo diễn ra khác nhau tùy loại field.

## 3. Object và Primitive

Java có hai kiểu biểu diễn dữ liệu: **kiểu nguyên thủy** (primitive type) và **kiểu tham chiếu** (reference type). Phần này bàn về khác biệt giữa hai kiểu khi khởi tạo.

Java có **tám** kiểu dữ liệu dựng sẵn, gọi là kiểu nguyên thủy. Biến kiểu này **chứa trực tiếp giá trị**.

Kiểu tham chiếu chứa **tham chiếu tới object** (instance của class). Khác với kiểu nguyên thủy giữ giá trị ngay trong vùng nhớ của biến, tham chiếu **không** chứa giá trị của object mà nó trỏ tới.

Thay vào đó, tham chiếu trỏ tới object bằng cách lưu **địa chỉ bộ nhớ** nơi object nằm.

Lưu ý Java không cho ta biết địa chỉ bộ nhớ vật lý là gì. Ta chỉ dùng được tham chiếu để trỏ tới object.

Ví dụ khai báo và khởi tạo một biến kiểu tham chiếu từ class `User`:

```java
@Test
public void whenIntializedWithNew_thenInstanceIsNotNull() {
    User user = new User();

    assertThat(user).isNotNull();
}
```

Như ta thấy, một tham chiếu có thể được gán cho object mới bằng từ khóa **`new`**. Chính `new` chịu trách nhiệm tạo object `User` mới.

Hãy tìm hiểu tiếp về việc tạo object.

## 4. Tạo Object

Khác với primitive, việc tạo object phức tạp hơn một chút. Ta không chỉ gán giá trị vào field, mà còn kích hoạt việc khởi tạo bằng từ khóa `new`. Từ khóa này sẽ gọi constructor và khởi tạo object trong bộ nhớ.

Hãy bàn kỹ hơn về constructor và từ khóa `new`.

Từ khóa **`new` chịu trách nhiệm cấp phát bộ nhớ** cho object mới thông qua constructor.

Constructor thường được dùng để khởi tạo các biến instance, đại diện cho các thuộc tính chính của object được tạo.

Nếu ta không tự viết constructor, trình biên dịch sẽ tạo một **constructor mặc định không tham số**, chỉ làm nhiệm vụ cấp phát bộ nhớ cho object.

> 📝 Ghi chú của người dịch: chính `new` cấp phát bộ nhớ, constructor mặc định **không** cấp phát gì. Nó chỉ gọi `super()`, tức constructor không tham số của lớp cha. Xem thêm bài `4 - A Guide to Constructors in Java.md`.

Một class có thể có nhiều constructor, miễn **danh sách tham số khác nhau** (overload). Mọi constructor không gọi constructor khác trong cùng class đều có một lời gọi tới **constructor của lớp cha**, dù là tự viết hay do trình biên dịch chèn vào qua `super()`.

Thêm một constructor vào class `User`:

```java
public User(String name, int id) {
    this.name = name;
    this.id = id;
}
```

Giờ ta có thể dùng constructor này để tạo object `User` với giá trị ban đầu cho các thuộc tính:

```java
User user = new User("Alice", 1);
```

> 📝 Ghi chú của người dịch: một khi đã viết `User(String, int)`, trình biên dịch **không** tự thêm constructor không tham số nữa. Các ví dụ `new User()` trong bài chỉ chạy được nếu class **tự viết thêm** `public User() {}` (bài gốc ngầm hiểu điều này qua dòng "standard constructor").

## 5. Phạm vi biến

Các phần sau xem các loại phạm vi (scope) mà một biến Java có thể thuộc về, và phạm vi ảnh hưởng thế nào tới việc khởi tạo.

### 5.1. Biến instance và biến class

**Biến instance và biến class (`static`) không bắt buộc phải khởi tạo.** Ngay khi khai báo, chúng đã được gán **giá trị mặc định**.

Hãy định nghĩa vài biến instance và biến class, rồi kiểm tra xem chúng có giá trị mặc định hay không:

```java
@Test
public void whenValuesAreNotInitialized_thenUserNameAndIdReturnDefault() {
    User user = new User();

    assertThat(user.getName()).isNull();
    assertThat(user.getId() == 0);
}
```

> 📝 Ghi chú của người dịch: dòng `assertThat(user.getId() == 0);` là **assertion rỗng**. Trong AssertJ, `assertThat(...)` chỉ tạo đối tượng kiểm tra, phải gọi tiếp `.isTrue()` thì mới thực sự kiểm tra. Dòng này luôn "pass" kể cả khi `id` khác 0. Nên viết `assertThat(user.getId()).isZero();`.
>
> Bảng giá trị mặc định: số nguyên/số thực là `0`/`0.0`, `boolean` là `false`, `char` là `'\u0000'`, tham chiếu là `null`.

### 5.2. Biến cục bộ

**Biến cục bộ phải được khởi tạo trước khi dùng.** Chúng không có giá trị mặc định, và trình biên dịch sẽ không cho ta dùng một giá trị chưa khởi tạo.

Ví dụ, code sau gây lỗi biên dịch:

```java
public void print(){
    int i;
    System.out.println(i);
}
```

> 📝 Ghi chú của người dịch: lỗi cụ thể là `variable i might not have been initialized`. Chỉ **khai báo** `int i;` mà không dùng thì không lỗi. Lỗi chỉ xảy ra khi **đọc** biến.

## 6. Từ khóa `final`

Từ khóa `final` áp dụng cho field nghĩa là **giá trị của field không thể thay đổi sau khi khởi tạo**. Nhờ đó ta định nghĩa được **hằng số** trong Java.

Thêm một hằng số vào class `User`:

```java
private static final int YEAR = 2000;
```

Hằng số phải được khởi tạo khi khai báo hoặc trong constructor.

> 📝 Ghi chú của người dịch: câu trên **chỉ đúng với field `final` thường** (không `static`). Field **`static final`** như `YEAR` **không** gán trong constructor được, vì constructor chạy mỗi khi tạo object, còn field `static` thuộc về class. Nó phải được gán khi khai báo hoặc trong **khối `static`**. Đã chạy thử `C() { YEAR = 2000; }`, kết quả là `error: cannot assign a value to static final variable YEAR`.
>
> Tóm lại:
> - `final` (instance): gán khi khai báo, trong khối khởi tạo instance, hoặc trong constructor.
> - `static final`: gán khi khai báo, hoặc trong khối `static`.

## 7. Initializer trong Java

Trong Java, **initializer** (khối khởi tạo) là một khối code **không có tên hay kiểu dữ liệu**, đặt bên ngoài mọi method, constructor hay khối code khác.

Java có hai loại initializer: **static** và **instance**. Hãy xem cách dùng từng loại.

### 7.1. Instance Initializer

Ta dùng nó để khởi tạo biến instance.

Để minh họa, ta gán giá trị cho `id` bằng instance initializer trong class `User`:

```java
{
    id = 0;
}
```

> 📝 Ghi chú của người dịch: instance initializer chạy **mỗi lần tạo object**, trước phần thân constructor. Nó hữu ích khi có nhiều constructor cần chung một đoạn khởi tạo, hoặc trong **anonymous class** (vốn không viết constructor được).

### 7.2. Khối khởi tạo static

**Static initializer**, hay **static block**, là khối code dùng để khởi tạo field `static`. Nói cách khác, nó là một initializer đánh dấu bằng từ khóa `static`:

```java
private static String forum;
static {
    forum = "Java";
}
```

> 📝 Ghi chú của người dịch: khối `static` chạy **đúng một lần**, khi class được **nạp và khởi tạo** lần đầu (ví dụ lần đầu `new`, hoặc lần đầu truy cập field/method `static`). Nó không chạy mỗi lần tạo object.

## 8. Thứ tự khởi tạo

Khi viết code khởi tạo nhiều loại field khác nhau, ta phải để ý **thứ tự khởi tạo**.

Trong Java, thứ tự các câu lệnh khởi tạo như sau:

1. biến `static` và static initializer, theo thứ tự xuất hiện
2. biến instance và instance initializer, theo thứ tự xuất hiện
3. constructor

> 📝 Ghi chú của người dịch: danh sách trên **thiếu phần kế thừa**, và "constructor đứng cuối" chưa chính xác. Thứ tự thật là:
>
> 1. **Lớp cha** khởi tạo phần `static` trước, rồi tới **lớp con**. Chỉ một lần, khi class được nạp.
> 2. Khi `new`, constructor được gọi và việc đầu tiên nó làm là gọi `super(...)`. Toàn bộ quá trình khởi tạo của **lớp cha** (field instance, instance initializer, thân constructor) chạy xong trước.
> 3. Sau đó mới tới field instance và instance initializer của **lớp con**, theo thứ tự xuất hiện.
> 4. Cuối cùng là **phần thân** constructor của lớp con (phần sau `super(...)`).
>
> Mình đã chạy thử trên JDK 21 với `Child extends Parent`:
>
> ```
> 1 Parent static
> 2 Child static field
> 2b Child static block
> 3 Parent instance init
> 4 Parent ctor
> 5 Child instance field
> 5b Child instance init
> 6 Child ctor body
> --- second object
> 3 Parent instance init
> 4 Parent ctor
> 5 Child instance field
> 5b Child instance init
> 6 Child ctor body
> ```
>
> Có thể thấy phần `static` không chạy lại khi tạo object thứ hai.

## 9. Vòng đời của Object

Giờ ta đã biết cách khai báo và khởi tạo object, hãy xem chuyện gì xảy ra với object khi không còn được dùng.

Khác với các ngôn ngữ phải tự lo việc hủy object, Java xử lý các object không còn dùng nhờ **garbage collector** (bộ thu gom rác).

Mọi object trong Java được lưu trong vùng nhớ **heap** của chương trình. Thực ra heap là một vùng lớn bộ nhớ chưa dùng, được cấp cho ứng dụng Java.

Còn garbage collector là một chương trình Java lo việc **quản lý bộ nhớ tự động**, bằng cách xóa các object **không còn truy cập tới được** (unreachable).

Để một object Java trở thành unreachable, phải rơi vào một trong các tình huống sau:

- Object không còn tham chiếu nào trỏ tới nó.
- Mọi tham chiếu trỏ tới object đều đã ra khỏi phạm vi (out of scope).

> 📝 Ghi chú của người dịch: garbage collector là một phần của **JVM** (viết bằng C++ trong HotSpot), không phải "chương trình Java". Ngoài ra còn một trường hợp nữa: **"đảo cô lập"** (island of isolation). Hai object trỏ lẫn nhau nhưng không còn được tham chiếu từ **GC root** (biến cục bộ đang sống, field `static`...) thì vẫn bị thu gom. Tiêu chí thật là "không còn đường đi từ GC root", chứ không phải "không còn ai trỏ tới".

Tóm lại, một object trước hết được tạo từ class, thường bằng từ khóa `new`. Sau đó object "sống", cho ta truy cập method và field của nó.

Cuối cùng, khi không còn cần nữa, garbage collector sẽ hủy nó.

## 10. Các cách tạo Object khác

Phần này điểm qua các cách tạo object ngoài từ khóa `new`, cụ thể là **reflection**, **cloning** và **serialization**.

**Reflection** là cơ chế cho phép ta kiểm tra class, field và method lúc runtime. Đây là ví dụ tạo object `User` bằng reflection:

```java
@Test
public void whenInitializedWithReflection_thenInstanceIsNotNull()
  throws Exception {
    User user = User.class.getConstructor(String.class, int.class)
      .newInstance("Alice", 2);

    assertThat(user).isNotNull();
}
```

Ở đây ta dùng reflection để tìm và gọi một constructor của class `User`.

Cách tiếp theo là **cloning**, tạo một bản sao y hệt của object. Muốn vậy, class `User` phải implement interface **`Cloneable`**:

```java
public class User implements Cloneable { //... }
```

Giờ ta có thể dùng method `clone()` để tạo object `clonedUser` mới có cùng giá trị thuộc tính với object `user`:

```java
@Test
public void whenCopiedWithClone_thenExactMatchIsCreated()
  throws CloneNotSupportedException {
    User user = new User("Alice", 3);
    User clonedUser = (User) user.clone();

    assertThat(clonedUser).isEqualTo(user);
}
```

> 📝 Ghi chú của người dịch: chỉ `implements Cloneable` là **chưa đủ**. `Object.clone()` là `protected`, nên gọi `user.clone()` từ một class khác (như class test) sẽ lỗi. Đã chạy thử: `error: clone() has protected access in Object`. `User` phải **override** `clone()` thành `public`:
>
> ```java
> @Override
> public User clone() throws CloneNotSupportedException {
>     return (User) super.clone();
> }
> ```
>
> Thêm nữa, `isEqualTo` dùng `equals()`. Nếu `User` không override `equals()`, hai object khác nhau sẽ **không** bằng nhau và test fail. `clone()` mặc định chỉ sao chép **nông** (shallow copy). Vì có nhiều cạm bẫy như vậy, thực tế người ta thường dùng **copy constructor** thay cho `clone()`.

Ta cũng có thể dùng class `sun.misc.Unsafe` để cấp phát bộ nhớ cho object **mà không gọi constructor**:

```java
User u = (User) unsafeInstance.allocateInstance(User.class);
```

> 📝 Ghi chú của người dịch: `sun.misc.Unsafe` là API **nội bộ, không được hỗ trợ chính thức**. Lấy được `unsafeInstance` phải dùng reflection vào field private `theUnsafe`. Các bản JDK gần đây đang dần deprecate nhiều phần của nó. Object tạo theo cách này **bỏ qua mọi constructor và initializer**, nên field chỉ có giá trị mặc định. Không nên dùng trong code ứng dụng.
>
> Bài gốc có nhắc **serialization** ở đầu mục nhưng không đưa ví dụ. Ý là khi deserialize (`ObjectInputStream.readObject()`), object được tạo lại **mà không gọi constructor** của class `Serializable` đó.

## 11. Kết luận

Trong bài này, ta đã xem cách khởi tạo field trong Java. Sau đó ta xem các kiểu dữ liệu khác nhau trong Java và cách dùng chúng. Ta cũng tìm hiểu một số cách tạo object trong Java.

## Tóm tắt nhanh

| Loại biến | Giá trị mặc định? | Được gán ở đâu |
|---|---|---|
| Biến cục bộ | **Không**, phải gán trước khi đọc | Trong method |
| Biến instance | Có (`0`, `false`, `null`...) | Khai báo, instance initializer, constructor |
| Biến `static` | Có | Khai báo, khối `static` |
| `final` instance | Không, phải gán đúng 1 lần | Khai báo, instance initializer, constructor |
| `static final` | Không, phải gán đúng 1 lần | Khai báo, khối `static` |
