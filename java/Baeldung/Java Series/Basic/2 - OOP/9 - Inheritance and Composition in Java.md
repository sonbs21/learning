# Kế thừa và Composition (quan hệ Is-a và Has-a) trong Java

> Nguồn: [Inheritance and Composition (Is-a vs Has-a relationship) in Java – Baeldung](https://www.baeldung.com/java-inheritance-composition) (cập nhật lần cuối: 4/11/2026)

## 1. Tổng quan

**Kế thừa** (inheritance) và **composition** (hợp thành), cùng với trừu tượng hóa, đóng gói và đa hình, là những trụ cột của lập trình hướng đối tượng (OOP).

Trong bài này, ta sẽ xem kiến thức cơ bản về kế thừa và composition, và tập trung vào việc **nhận ra sự khác nhau** giữa hai loại quan hệ này.

## 2. Cơ bản về kế thừa

Kế thừa là một cơ chế mạnh, nhưng hay bị **lạm dụng và dùng sai**.

Nói đơn giản, với kế thừa, một **lớp cơ sở** (base type) định nghĩa trạng thái và hành vi chung cho một kiểu. Các **subclass** (subtype) sẽ cung cấp phiên bản chuyên biệt của trạng thái và hành vi đó.

Để hình dung rõ cách dùng kế thừa, ta tạo một ví dụ đơn giản: lớp cơ sở `Person` định nghĩa field và method chung cho một người, còn các subclass `Waitress` (nữ phục vụ) và `Actress` (nữ diễn viên) cung cấp thêm các method chi tiết.

Class `Person`:

```java
public class Person {
    private final String name;

    // các field khác, constructor tiêu chuẩn, getter
}
```

Các subclass:

```java
public class Waitress extends Person {

    public String serveStarter(String starter) {
        return "Serving a " + starter;
    }

    // các method/constructor khác
}
```

```java
public class Actress extends Person {

    public String readScript(String movie) {
        return "Reading the script of " + movie;
    }

    // các method/constructor khác
}
```

Ngoài ra, ta viết unit test để kiểm tra rằng instance của `Waitress` và `Actress` cũng là instance của `Person`. Điều này cho thấy điều kiện **"is-a"** được thỏa ở cấp độ kiểu:

```java
@Test
public void givenWaitressInstance_whenCheckedType_thenIsInstanceOfPerson() {
    assertThat(new Waitress("Mary", "mary@domain.com", 22))
      .isInstanceOf(Person.class);
}

@Test
public void givenActressInstance_whenCheckedType_thenIsInstanceOfPerson() {
    assertThat(new Actress("Susan", "susan@domain.com", 30))
      .isInstanceOf(Person.class);
}
```

> 📝 Ghi chú của người dịch: phần "các method/constructor khác" ở đây là **bắt buộc**, không phải tùy chọn. `Person` có field `final` nên phải có constructor nhận `name`, và khi đó trình biên dịch không còn tự thêm constructor không tham số. Subclass nào không tự viết constructor gọi `super(...)` sẽ lỗi. Đã chạy thử `class Waitress extends Person { }`, kết quả là `error: constructor Person in class Person cannot be applied to given types`. Subclass cần có, ví dụ:
>
> ```java
> public Waitress(String name, String email, int age) {
>     super(name, email, age);
> }
> ```

Cần nhấn mạnh **khía cạnh ngữ nghĩa** của kế thừa. Ngoài việc tái sử dụng cài đặt của `Person`, ta đã tạo một quan hệ **"is-a"** rõ ràng giữa kiểu cơ sở `Person` và các kiểu con `Waitress`, `Actress`. Nữ phục vụ và nữ diễn viên **thực sự là** người.

Điều này khiến ta tự hỏi: **khi nào kế thừa là cách làm đúng?**

Nếu kiểu con **thỏa điều kiện "is-a"** và chủ yếu **bổ sung thêm chức năng** khi đi xuống cây kế thừa, thì kế thừa là lựa chọn đúng.

Tất nhiên, override method vẫn được phép, miễn các method bị override **giữ được tính thay thế** giữa kiểu cơ sở và kiểu con, theo **nguyên lý thay thế Liskov** (Liskov Substitution Principle).

Thêm nữa, cần nhớ rằng kiểu con **thừa hưởng toàn bộ API** của kiểu cơ sở. Trong một số trường hợp, điều này là thừa hoặc đơn giản là không mong muốn.

Ngược lại, ta nên dùng composition.

> 📝 Ghi chú của người dịch: ví dụ kinh điển về kế thừa sai trong chính JDK là `java.util.Stack extends Vector`. `Stack` "là một" `Vector` nên thừa hưởng cả `add(index, e)`, `remove(index)`... Người dùng có thể chèn vào giữa ngăn xếp, phá vỡ ý nghĩa LIFO. Đây đúng là trường hợp "thừa hưởng API không mong muốn". Ngày nay người ta khuyên dùng `Deque`/`ArrayDeque` thay cho `Stack`.

## 3. Kế thừa trong Design Pattern

Dù quan điểm chung là **nên ưu tiên composition hơn kế thừa** khi có thể, vẫn có vài trường hợp điển hình mà kế thừa phát huy tác dụng.

### 3.1. Pattern Layer Supertype

Trong trường hợp này, ta dùng kế thừa để chuyển code chung lên một lớp cơ sở (supertype), **theo từng tầng** (layer).

Đây là cài đặt cơ bản của pattern này ở tầng domain:

```java
public class Entity {

    protected long id;

    // setter
}
```

```java
public class User extends Entity {

    // các field và method khác
}
```

Ta có thể áp dụng cách tương tự cho các tầng khác trong hệ thống, như tầng service và tầng persistence.

### 3.2. Pattern Template Method

Trong pattern template method, ta dùng lớp cơ sở để định nghĩa **các phần bất biến** của thuật toán, rồi cài đặt **các phần thay đổi** ở subclass:

```java
public abstract class ComputerBuilder {

    public final Computer buildComputer() {
        addProcessor();
        addMemory();
    }

    public abstract void addProcessor();

    public abstract void addMemory();
}
```

```java
public class StandardComputerBuilder extends ComputerBuilder {

    @Override
    public void addProcessor() {
        // cài đặt method
    }

    @Override
    public void addMemory() {
        // cài đặt method
    }
}
```

> 📝 Ghi chú của người dịch: `buildComputer()` khai báo trả về `Computer` nhưng **không có câu lệnh `return`**. Đã chạy thử, kết quả là `error: missing return statement`. Bản sửa tối thiểu, giữ đúng ý pattern:
>
> ```java
> public final Computer buildComputer() {
>     addProcessor();
>     addMemory();
>     return new Computer(/* các bộ phận vừa thêm */);
> }
> ```
>
> Lưu ý chữ `final`: nó **khóa thứ tự các bước** để subclass không override được. Subclass chỉ được điền vào từng bước. Xem thêm ví dụ `BaseFileReader` ở bài `6 - Abstract Classes in Java.md`.

## 4. Cơ bản về Composition

**Composition** là một cơ chế khác mà OOP cung cấp để tái sử dụng cài đặt.

Tóm lại, composition cho phép ta mô hình hóa các object **được tạo thành từ các object khác**, từ đó định nghĩa quan hệ **"has-a"** (có một) giữa chúng.

Hơn nữa, composition là **dạng mạnh nhất của association** (liên kết). Nghĩa là các object hợp thành, hay được chứa trong một object, **cũng bị hủy** khi object đó bị hủy.

> 📝 Ghi chú của người dịch: trong Java không có "hủy object" một cách tường minh (đó là việc của garbage collector). Câu trên nên hiểu ở mức **thiết kế**: vòng đời của bộ phận **gắn liền** với object chứa nó. Bộ phận không tồn tại độc lập và không được chia sẻ cho object khác. Khi object chứa không còn ai tham chiếu, các bộ phận cũng trở thành rác theo. Bài kế tiếp trong series (Composition, Aggregation và Association) sẽ bàn kỹ hơn.

Để hiểu rõ composition hoạt động thế nào, giả sử ta cần làm việc với các object biểu diễn **máy tính**.

Một máy tính được tạo thành từ nhiều bộ phận như bộ vi xử lý, bộ nhớ, card âm thanh..., nên ta có thể mô hình hóa cả máy tính lẫn từng bộ phận thành các class riêng.

Một cài đặt đơn giản của class `Computer`:

```java
public class Computer {

    private Processor processor;
    private Memory memory;
    private SoundCard soundCard;

    // getter/setter/constructor tiêu chuẩn

    public Optional<SoundCard> getSoundCard() {
        return Optional.ofNullable(soundCard);
    }
}
```

Các class sau mô hình hóa bộ vi xử lý, bộ nhớ và card âm thanh (bỏ qua phần interface cho gọn):

```java
public class StandardProcessor implements Processor {

    private String model;

    // getter/setter tiêu chuẩn
}
```

```java
public class StandardMemory implements Memory {

    private String brand;
    private String size;

    // constructor, getter, toString tiêu chuẩn
}
```

```java
public class StandardSoundCard implements SoundCard {

    private String brand;

    // constructor, getter, toString tiêu chuẩn
}
```

Dễ hiểu vì sao người ta khuyến khích composition hơn kế thừa. Trong mọi tình huống mà ta có thể thiết lập một quan hệ **"has-a" đúng về ngữ nghĩa** giữa một class và các class khác, composition là lựa chọn đúng.

Ở ví dụ trên, `Computer` thỏa điều kiện "has-a" với các class mô hình hóa bộ phận của nó.

Cũng đáng lưu ý: trong trường hợp này, object `Computer` **sở hữu** các object nó chứa **khi và chỉ khi** các object đó không thể được dùng lại trong một object `Computer` khác. Nếu dùng lại được, ta đang dùng **aggregation** (kết tập) chứ không phải composition, vì aggregation không ngụ ý quyền sở hữu.

> 📝 Ghi chú của người dịch: `getSoundCard()` trả về `Optional` vì card âm thanh là bộ phận **không bắt buộc**. Người gọi buộc phải xử lý trường hợp không có card, thay vì nhận `null` rồi gặp NPE. Xem thêm bài Java Optional ở phần sau của series.

## 5. Composition không dùng trừu tượng hóa

Một cách khác là định nghĩa quan hệ composition bằng cách **hard-code các phụ thuộc** của class `Computer`, thay vì khai báo chúng trong constructor:

```java
public class Computer {

    private StandardProcessor processor
      = new StandardProcessor("Intel I3");
    private StandardMemory memory
      = new StandardMemory("Kingston", "1TB");

    // các field / method khác
}
```

Tất nhiên, đây là thiết kế **cứng nhắc, liên kết chặt** (tightly-coupled), vì ta khiến `Computer` phụ thuộc mạnh vào các cài đặt cụ thể của `Processor` và `Memory`.

Ta sẽ không tận dụng được mức trừu tượng mà interface và **dependency injection** mang lại.

Với thiết kế ban đầu dựa trên interface, ta có một thiết kế **liên kết lỏng** (loosely-coupled), và cũng **dễ test hơn**.

> 📝 Ghi chú của người dịch: "dễ test hơn" cụ thể là: khi `Computer` nhận `Processor` qua constructor, trong test ta truyền vào một `Processor` giả (mock/stub) mà không cần CPU thật. Bản hard-code `new StandardProcessor(...)` thì không thay được.
>
> Ngoài ra, ví dụ này dùng `new StandardProcessor("Intel I3")`, nhưng class `StandardProcessor` ở mục 4 chỉ ghi "getter/setter", nên cần hiểu là nó có thêm constructor nhận `model`.

## 6. Kết luận

Trong bài này, ta đã học nền tảng về kế thừa và composition trong Java, và tìm hiểu kỹ sự khác nhau giữa hai loại quan hệ (**"is-a"** và **"has-a"**).

## Tóm tắt nhanh

| | Kế thừa | Composition |
|---|---|---|
| Quan hệ | **is-a** ("`Waitress` là một `Person`") | **has-a** ("`Computer` có một `Processor`") |
| Cú pháp | `extends` | Field kiểu class/interface khác |
| Liên kết | Chặt, kiểu con dính vào cài đặt của cha | Lỏng (nếu dùng interface + inject qua constructor) |
| API | Kiểu con thừa hưởng **toàn bộ** API của cha | Chỉ lộ ra những gì class muốn |
| Đổi hành vi lúc runtime | Không | Có (thay object thành phần) |
| Khi nào dùng | Quan hệ is-a thật sự, giữ được Liskov | Mặc định nên chọn |
