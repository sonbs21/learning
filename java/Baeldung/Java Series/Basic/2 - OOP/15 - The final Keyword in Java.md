# Từ khóa `final` trong Java

> Nguồn: [The "final" Keyword in Java – Baeldung](https://www.baeldung.com/java-final) (cập nhật lần cuối: 14/6/2025)

## 1. Tổng quan

Kế thừa cho phép ta tái sử dụng code có sẵn, nhưng đôi khi ta cần **giới hạn khả năng mở rộng** vì nhiều lý do. Từ khóa **`final`** giúp ta làm đúng việc đó.

Trong bài này, ta sẽ xem từ khóa `final` có ý nghĩa gì với **class**, **method** và **biến**.

> 📝 Ghi chú của người dịch: các thông báo lỗi trong bài gốc là của **trình biên dịch Eclipse** (ECJ). Mình đã chạy lại mọi ví dụ bằng `javac` (JDK 21) và ghi thêm thông báo tương ứng của `javac` bên dưới, vì đó là thứ bạn sẽ thấy khi build bằng Maven/Gradle hay dòng lệnh.

## 2. Class `final`

Class được đánh dấu `final` **không thể bị kế thừa**. Nếu xem code của thư viện lõi Java, ta sẽ thấy nhiều class `final`. Một ví dụ là class **`String`**.

Hãy hình dung nếu ta kế thừa được `String`, override bất kỳ method nào, rồi thay mọi instance `String` bằng instance của subclass đó.

Kết quả của các thao tác trên object `String` sẽ trở nên **khó đoán**. Và vì `String` được dùng ở khắp nơi, điều đó không thể chấp nhận. Đó là lý do `String` được đánh dấu `final`.

> 📝 Ghi chú của người dịch: xem thêm bài `3 - Strings/2 - Why String Is Immutable in Java.md`. `final` ở cấp class là một phần quan trọng giúp `String` bất biến **thật sự** (không subclass nào thêm được trạng thái thay đổi được).

Mọi cố gắng kế thừa từ một class `final` đều gây lỗi biên dịch. Để minh họa, hãy tạo class `final` `Cat`:

```java
public final class Cat {

    private int weight;

    // getter và setter tiêu chuẩn
}
```

Và thử kế thừa nó:

```java
public class BlackCat extends Cat {
}
```

Ta sẽ thấy lỗi biên dịch:

```
The type BlackCat cannot subclass the final class Cat
```

> 📝 Ghi chú của người dịch: với `javac`, lỗi là `error: cannot inherit from final Cat`.

Lưu ý: từ khóa `final` khi khai báo class **không** có nghĩa object của class đó là bất biến. Ta vẫn thay đổi field của object `Cat` thoải mái:

```java
Cat cat = new Cat();
cat.setWeight(1);

assertEquals(1, cat.getWeight());
```

Chỉ là ta không kế thừa được nó.

Nếu tuân thủ chặt các quy tắc thiết kế tốt, ta nên tạo và viết tài liệu cho class một cách cẩn thận, hoặc khai báo nó `final` vì lý do an toàn. Tuy nhiên, cần thận trọng khi tạo class `final`.

Lưu ý: đặt class là `final` nghĩa là **không lập trình viên nào khác cải tiến được nó**. Hãy tưởng tượng ta đang dùng một class, không có mã nguồn của nó, và một method có vấn đề.

Nếu class là `final`, ta không thể kế thừa để override method đó và sửa lỗi. Nói cách khác, ta **mất khả năng mở rộng**, một trong những lợi ích của lập trình hướng đối tượng.

> 📝 Ghi chú của người dịch: hai lời khuyên trên có vẻ trái ngược, nhưng thực ra là sự đánh đổi có chủ đích. Quan điểm phổ biến (từ cuốn *Effective Java*) là: "**Thiết kế và viết tài liệu cho việc kế thừa, nếu không thì cấm nó**". Một class không được thiết kế để kế thừa rất dễ bị subclass làm hỏng (xem cạm bẫy gọi method override trong constructor ở bài `13 - Guide to the super Java Keyword.md`). Khi cần thay đổi hành vi của class `final`, ta dùng **composition** (bọc nó lại) thay cho kế thừa (xem bài `9 - Inheritance and Composition in Java.md`).
>
> Từ Java 17 còn có lựa chọn ở giữa là **`sealed`**: chỉ cho phép một danh sách subclass xác định (bài này sẽ có ở phần sau của series).

## 3. Method `final`

Method được đánh dấu `final` **không thể bị override**. Khi thiết kế class mà thấy một method không nên bị override, ta có thể đặt method đó là `final`. Thư viện lõi Java cũng có nhiều method `final`.

Đôi khi ta không cần cấm hẳn việc kế thừa class, mà chỉ muốn ngăn override **một vài method**. Ví dụ tốt là class `Thread`. Kế thừa nó để tạo class thread riêng là hợp lệ, nhưng method `isAlive()` của nó là `final`.

Method này kiểm tra thread có còn sống không. Không thể override `isAlive()` một cách đúng đắn vì nhiều lý do. Một trong số đó là method này là **`native`**. Code native được viết bằng ngôn ngữ lập trình khác, và thường phụ thuộc vào hệ điều hành và phần cứng đang chạy.

> 📝 Ghi chú của người dịch: chi tiết "`isAlive()` là `native`" đã **lỗi thời**. Trên JDK 21, `javap -p java.lang.Thread` cho thấy `public final boolean isAlive();`, không có `native`, và nó gọi một method nội bộ `alive()`. Ý chính vẫn đúng: `isAlive()` là `final` vì trạng thái sống/chết của thread do JVM quản lý, subclass không có cách nào trả lời đúng hơn.

Hãy tạo class `Dog` và đặt method `sound()` là `final`:

```java
public class Dog {
    public final void sound() {
        // ...
    }
}
```

Giờ kế thừa `Dog` và thử override method `sound()`:

```java
public class BlackDog extends Dog {
    public void sound() {
    }
}
```

Ta sẽ thấy lỗi biên dịch:

```
- overrides
com.baeldung.finalkeyword.Dog.sound
- Cannot override the final method from Dog
sound() method is final and can’t be overridden
```

> 📝 Ghi chú của người dịch: với `javac`, lỗi là `error: sound() in BlackDog cannot override sound() in Dog` (kèm dòng `overridden method is final`).

Nếu một số method trong class được các method khác gọi, ta nên cân nhắc đặt các method được gọi đó là `final`. Nếu không, việc override chúng có thể ảnh hưởng tới hoạt động của method gọi và gây ra kết quả bất ngờ.

Nếu constructor gọi method khác, nhìn chung ta nên khai báo các method đó là `final`, vì lý do như trên.

> 📝 Ghi chú của người dịch: đây chính là cách sửa cho cạm bẫy đã chạy thử ở bài `13 - Guide to the super Java Keyword.md`: constructor lớp cha gọi method bị override và in ra `null`. Method `private` và `static` cũng an toàn khi gọi từ constructor, vì chúng không override được.

Khác biệt giữa việc đặt **mọi method** của class là `final` và đặt **chính class** là `final` là gì? Với cách đầu, ta vẫn kế thừa được class và **thêm method mới** vào.

Với cách thứ hai, ta không làm được điều đó.

## 4. Biến `final`

Biến được đánh dấu `final` **không thể gán lại**. Một khi biến `final` đã được khởi tạo, nó không thể bị thay đổi.

### 4.1. Biến `final` kiểu nguyên thủy

Hãy khai báo biến nguyên thủy `final` tên `i` và gán `1` cho nó.

Rồi thử gán giá trị `2`:

```java
public void whenFinalVariableAssign_thenOnlyOnce() {
    final int i = 1;
    //...
    i=2;
}
```

Trình biên dịch báo:

```
The final local variable i may already have been assigned
```

> 📝 Ghi chú của người dịch: với `javac`, lỗi là `error: cannot assign a value to final variable i`.

### 4.2. Biến `final` kiểu tham chiếu

Với biến tham chiếu `final`, ta cũng không gán lại được. Nhưng điều đó **không** có nghĩa object mà nó trỏ tới là bất biến. Ta vẫn thay đổi thuộc tính của object đó thoải mái.

Để minh họa, khai báo biến tham chiếu `final` `cat` và khởi tạo nó:

```java
final Cat cat = new Cat();
```

Nếu thử gán lại, ta sẽ thấy lỗi biên dịch:

```
The final local variable cat cannot be assigned. It must be blank and not using a compound assignment
```

> 📝 Ghi chú của người dịch: với `javac`, lỗi là `error: cannot assign a value to final variable cat`.

Nhưng ta vẫn đổi được thuộc tính của instance `Cat`:

```java
cat.setWeight(5);

assertEquals(5, cat.getWeight());
```

> 📝 Ghi chú của người dịch: đã chạy thử, `cat.getWeight()` trả về `5`. Hãy nhớ: **`final` khóa *biến* (tham chiếu), không khóa *object***. Một `final List<String> list` vẫn gọi `list.add(...)` được bình thường. Muốn object không đổi thì cần object bất biến (`List.of(...)`, `record`, class bất biến; xem bài `1 - Language Basics/12 - Immutable Objects in Java.md`).

### 4.3. Field `final`

Field `final` có thể là **hằng số** hoặc **field chỉ ghi một lần**. Để phân biệt, ta tự hỏi: nếu serialize object, ta có đưa field này vào không? Nếu không, thì nó không thuộc về object mà là một hằng số.

Lưu ý: theo quy ước đặt tên, hằng số của class nên viết **IN HOA**, các thành phần cách nhau bằng dấu gạch dưới (`_`):

```java
static final int MAX_WIDTH = 999;
```

Lưu ý: **mọi field `final` phải được khởi tạo trước khi constructor chạy xong**.

Với field **`static final`**, điều này có nghĩa ta có thể khởi tạo chúng:

- ngay khi khai báo, như ví dụ trên
- trong khối khởi tạo `static`

Với field **`final` instance**, điều này có nghĩa ta có thể khởi tạo chúng:

- ngay khi khai báo
- trong khối khởi tạo instance
- trong constructor

Nếu không, trình biên dịch sẽ báo lỗi.

> 📝 Ghi chú của người dịch: với field `static final`, mốc thời gian đúng là "trước khi **class khởi tạo xong**", không liên quan tới constructor. Không gán được `static final` trong constructor (đã chạy thử ở bài `5 - A Guide to Java Initialization.md`, lỗi là `cannot assign a value to static final variable`).

### 4.4. Tham số `final`

Từ khóa `final` cũng được phép đặt trước **tham số của method**. Tham số `final` không thể bị thay đổi bên trong method:

```java
public void methodWithFinalArguments(final int x) {
    x=1;
}
```

Phép gán trên gây lỗi biên dịch:

```
The final local variable x cannot be assigned. It must be blank and not using a compound assignment
```

> 📝 Ghi chú của người dịch: với `javac`, lỗi là `error: final parameter x may not be assigned`.
>
> Liên quan: biến cục bộ dùng trong **lambda** hoặc **anonymous class** phải là `final` hoặc **effectively final** (không ghi `final` nhưng chưa bao giờ bị gán lại). Từ Java 8, ta không cần ghi `final` nữa, chỉ cần không gán lại biến đó.

## 5. Kết luận

Trong bài này, ta đã học từ khóa `final` có ý nghĩa gì với class, method và biến. Dù có thể không dùng `final` thường xuyên trong code nội bộ, nó có thể là một giải pháp thiết kế tốt.

## Tóm tắt nhanh

| Áp dụng cho | Ý nghĩa | Lỗi `javac` khi vi phạm |
|---|---|---|
| Class | Không kế thừa được | `cannot inherit from final X` |
| Method | Không override được | `m() in B cannot override m() in A` |
| Biến cục bộ / field | Không gán lại được (object bên trong vẫn sửa được) | `cannot assign a value to final variable v` |
| Tham số | Không gán lại trong method | `final parameter x may not be assigned` |
| Field `static final` | Hằng số, gán khi khai báo hoặc trong khối `static` | `cannot assign a value to static final variable` |
