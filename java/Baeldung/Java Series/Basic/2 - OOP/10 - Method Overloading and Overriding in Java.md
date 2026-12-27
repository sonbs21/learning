# Overloading và Overriding method trong Java

> Nguồn: [Method Overloading and Overriding in Java – Baeldung](https://www.baeldung.com/java-method-overload-override) (cập nhật lần cuối: 14/10/2026)

## 1. Tổng quan

**Overloading** (nạp chồng) và **overriding** (ghi đè) method là các khái niệm then chốt của Java, nên đáng được xem xét kỹ.

Trong bài này, ta sẽ học kiến thức cơ bản về hai khái niệm này và xem chúng hữu ích trong những tình huống nào.

## 2. Method Overloading

Method overloading là một cơ chế mạnh, giúp ta định nghĩa **API của class gọn gàng, nhất quán**. Để hiểu vì sao nó có giá trị, hãy xem một ví dụ đơn giản.

Giả sử ta viết một class tiện ích đơn giản, có các method để nhân hai số, ba số, v.v.

Nếu ta đặt tên method gây hiểu lầm hoặc mơ hồ như `multiply2()`, `multiply3()`, `multiply4()`, đó là một API thiết kế tệ. Đây chính là lúc method overloading phát huy tác dụng.

Nói đơn giản, có **hai cách** overload method:

- viết hai hay nhiều method **cùng tên** nhưng nhận **số lượng tham số khác nhau**
- viết hai hay nhiều method **cùng tên** nhưng nhận tham số **kiểu khác nhau**

### 2.1. Số lượng tham số khác nhau

Class `Multiplier` cho thấy cách overload method `multiply()` bằng cách định nghĩa hai cài đặt nhận số lượng tham số khác nhau:

```java
public class Multiplier {

    public int multiply(int a, int b) {
        return a * b;
    }

    public int multiply(int a, int b, int c) {
        return a * b * c;
    }
}
```

### 2.2. Tham số kiểu khác nhau

Tương tự, ta có thể overload `multiply()` bằng cách cho nó nhận tham số kiểu khác nhau:

```java
public class Multiplier {

    public int multiply(int a, int b) {
        return a * b;
    }

    public double multiply(double a, double b) {
        return a * b;
    }
}
```

Hơn nữa, định nghĩa class `Multiplier` dùng **cả hai** kiểu overloading cũng hoàn toàn hợp lệ:

```java
public class Multiplier {

    public int multiply(int a, int b) {
        return a * b;
    }

    public int multiply(int a, int b, int c) {
        return a * b * c;
    }

    public double multiply(double a, double b) {
        return a * b;
    }
}
```

Tuy nhiên, cần lưu ý: **không thể** có hai method **chỉ khác nhau ở kiểu trả về**.

Để hiểu vì sao, xét ví dụ sau:

```java
public int multiply(int a, int b) {
    return a * b;
}

public double multiply(int a, int b) {
    return a * b;
}
```

Trong trường hợp này, code đơn giản là sẽ không biên dịch được vì lời gọi method bị mơ hồ: trình biên dịch không biết gọi cài đặt `multiply()` nào.

> 📝 Ghi chú của người dịch: lý do chính xác hơn là **chữ ký method** (method signature) trong Java chỉ gồm **tên + danh sách kiểu tham số**, **không** gồm kiểu trả về. Hai method trên có cùng chữ ký `multiply(int, int)`, nên lỗi xảy ra **ngay ở chỗ khai báo**, kể cả khi không có lời gọi nào. Đã chạy thử, lỗi là `error: method multiply(int,int) is already defined in class M`.

### 2.3. Type Promotion (nâng kiểu)

Một tính năng hay của method overloading là **type promotion**, hay còn gọi là **widening primitive conversion** (chuyển đổi mở rộng kiểu nguyên thủy).

Nói đơn giản, một kiểu sẽ được **ngầm nâng** lên kiểu khác khi kiểu của đối số truyền vào **không khớp** với cài đặt nào của method overload.

Để hiểu rõ type promotion, xét các cài đặt sau của `multiply()`:

```java
public double multiply(int a, long b) {
    return a * b;
}

public int multiply(int a, int b, int c) {
    return a * b * c;
}
```

Giờ gọi method với **hai đối số `int`** sẽ khiến đối số thứ hai được **nâng lên `long`**, vì không có cài đặt nào nhận đúng hai `int`.

Unit test minh họa type promotion:

```java
@Test
public void whenCalledMultiplyAndNoMatching_thenTypePromotion() {
    assertThat(multiplier.multiply(10, 10)).isEqualTo(100.0);
}
```

Ngược lại, nếu gọi method có cài đặt khớp, type promotion không xảy ra:

```java
@Test
public void whenCalledMultiplyAndMatching_thenNoTypePromotion() {
    assertThat(multiplier.multiply(10, 10, 10)).isEqualTo(1000);
}
```

> 📝 Ghi chú của người dịch: đã chạy thử, `multiply(10, 10)` với chỉ có bản `(int, long)` trả về `100.0`.

Tóm tắt các quy tắc type promotion áp dụng cho method overloading:

- `byte` có thể nâng lên `short`, `int`, `long`, `float` hoặc `double`
- `short` có thể nâng lên `int`, `long`, `float` hoặc `double`
- `char` có thể nâng lên `int`, `long`, `float` hoặc `double`
- `int` có thể nâng lên `long`, `float` hoặc `double`
- `long` có thể nâng lên `float` hoặc `double`
- `float` có thể nâng lên `double`

> 📝 Ghi chú của người dịch: khi có nhiều ứng viên, trình biên dịch chọn method theo **3 giai đoạn ưu tiên**:
>
> 1. khớp chính xác, hoặc **widening** kiểu nguyên thủy
> 2. **boxing/unboxing** (`int` ↔ `Integer`)
> 3. **varargs** (`int...`)
>
> Đã chạy thử với ba bản `f(long)`, `f(Integer)`, `f(int...)`: lời gọi `f(5)` chọn **`f(long)`**. Widening thắng boxing, và boxing thắng varargs.

### 2.4. Static Binding

Việc gắn một lời gọi method với **thân method** cụ thể gọi là **binding**.

Với method overloading, binding được thực hiện **tĩnh lúc biên dịch**, nên gọi là **static binding**.

Trình biên dịch xác định được binding lúc biên dịch chỉ bằng cách xem **chữ ký** của các method.

> 📝 Ghi chú của người dịch: hệ quả quan trọng là overload được chọn theo **kiểu khai báo** của đối số, không theo kiểu thật lúc runtime. Ví dụ có `print(Object o)` và `print(String s)`: với `Object x = "hi";` thì `print(x)` gọi **`print(Object)`**.

## 3. Method Overriding

Method overriding cho phép ta cung cấp **cài đặt chi tiết hơn ở subclass** cho các method đã định nghĩa ở lớp cơ sở.

Method overriding là một tính năng mạnh, vì nó là hệ quả logic của việc dùng kế thừa, một trong những trụ cột lớn nhất của OOP. Dù vậy, **khi nào và ở đâu** dùng nó cần được phân tích cẩn thận, theo từng trường hợp.

Hãy xem cách dùng method overriding bằng cách tạo một quan hệ kế thừa ("is-a") đơn giản.

Lớp cơ sở:

```java
public class Vehicle {

    public String accelerate(long mph) {
        return "The vehicle accelerates at : " + mph + " MPH.";
    }

    public String stop() {
        return "The vehicle has stopped.";
    }

    public String run() {
        return "The vehicle is running.";
    }
}
```

Và một subclass dựng lên cho ví dụ:

```java
public class Car extends Vehicle {

    @Override
    public String accelerate(long mph) {
        return "The car accelerates at : " + mph + " MPH.";
    }
}
```

Trong cây kế thừa trên, ta chỉ override method `accelerate()` để có cài đặt tinh chỉnh hơn cho kiểu con `Car`.

Có thể thấy rõ: nếu ứng dụng dùng instance của `Vehicle`, nó cũng dùng được instance của `Car`, vì cả hai cài đặt `accelerate()` có **cùng chữ ký** và **cùng kiểu trả về**.

> 📝 Ghi chú của người dịch: annotation **`@Override`** không bắt buộc nhưng **nên luôn dùng**. Nếu lỡ gõ sai tên hay sai kiểu tham số (ví dụ `accelerate(int mph)`), không có `@Override` thì ta vô tình tạo ra một **overload** mới. Có `@Override` thì trình biên dịch sẽ báo lỗi ngay.

Viết vài unit test để kiểm tra class `Vehicle` và `Car`:

```java
@Test
public void whenCalledAccelerate_thenOneAssertion() {
    assertThat(vehicle.accelerate(100))
      .isEqualTo("The vehicle accelerates at : 100 MPH.");
}

@Test
public void whenCalledRun_thenOneAssertion() {
    assertThat(vehicle.run())
      .isEqualTo("The vehicle is running.");
}

@Test
public void whenCalledStop_thenOneAssertion() {
    assertThat(vehicle.stop())
      .isEqualTo("The vehicle has stopped.");
}

@Test
public void whenCalledAccelerate_thenOneAssertion() {
    assertThat(car.accelerate(80))
      .isEqualTo("The car accelerates at : 80 MPH.");
}

@Test
public void whenCalledRun_thenOneAssertion() {
    assertThat(car.run())
      .isEqualTo("The vehicle is running.");
}

@Test
public void whenCalledStop_thenOneAssertion() {
    assertThat(car.stop())
      .isEqualTo("The vehicle has stopped.");
}
```

> 📝 Ghi chú của người dịch: nếu đặt trong **cùng một class test**, đoạn trên **không biên dịch được**, vì mỗi tên method xuất hiện hai lần. Đã chạy thử, lỗi là `error: method whenCalledRun_thenOneAssertion() is already defined`. Trong code gốc trên GitHub, chúng nằm ở hai class test riêng (cho `Vehicle` và cho `Car`).

Giờ hãy xem vài unit test cho thấy các method `run()` và `stop()`, vốn **không bị override**, trả về giá trị giống nhau cho cả `Car` lẫn `Vehicle`:

```java
@Test
public void givenVehicleCarInstances_whenCalledRun_thenEqual() {
    assertThat(vehicle.run()).isEqualTo(car.run());
}

@Test
public void givenVehicleCarInstances_whenCalledStop_thenEqual() {
    assertThat(vehicle.stop()).isEqualTo(car.stop());
}
```

Trong trường hợp này, ta có mã nguồn của cả hai class. Nên ta thấy rõ: gọi `accelerate()` trên instance `Vehicle` và gọi `accelerate()` trên instance `Car` sẽ trả về **giá trị khác nhau** với cùng đối số.

Vì vậy, test sau chứng minh method đã override được gọi cho instance của `Car`:

```java
@Test
public void whenCalledAccelerateWithSameArgument_thenNotEqual() {
    assertThat(vehicle.accelerate(100))
      .isNotEqualTo(car.accelerate(100));
}
```

### 3.1. Tính thay thế kiểu (Type Substitutability)

Một nguyên lý cốt lõi trong OOP là **tính thay thế kiểu**, gắn chặt với **nguyên lý thay thế Liskov** (LSP).

Nói đơn giản, LSP phát biểu rằng nếu ứng dụng chạy đúng với một kiểu cơ sở, thì nó cũng phải chạy đúng với **bất kỳ kiểu con nào** của kiểu đó. Như vậy tính thay thế kiểu được bảo toàn.

Vấn đề lớn nhất của method overriding là một số cài đặt cụ thể ở lớp dẫn xuất có thể **không tuân thủ hoàn toàn LSP**, và do đó phá vỡ tính thay thế kiểu.

Tất nhiên, method override cũng có thể trả về kiểu khác, nhưng phải tuân thủ đầy đủ các quy tắc sau:

- Nếu method ở lớp cơ sở trả về `void`, method override phải trả về `void`
- Nếu method ở lớp cơ sở trả về kiểu nguyên thủy, method override phải trả về **đúng** kiểu nguyên thủy đó
- Nếu method ở lớp cơ sở trả về một kiểu nào đó, method override phải trả về **cùng kiểu hoặc kiểu con** (gọi là **covariant return type**)
- Nếu method ở lớp cơ sở ném ra exception, method override phải ném ra **cùng exception hoặc subclass** của exception ở lớp cơ sở

> 📝 Ghi chú của người dịch: quy tắc exception cuối cùng chưa đầy đủ. Chính xác là:
>
> - Quy tắc chỉ áp dụng cho **checked exception**. Method override được ném **ít hơn**, thậm chí **không ném gì**. Nó **không được** ném checked exception **rộng hơn** hay mới hoàn toàn.
> - **Unchecked exception** (`RuntimeException` và con của nó) thì ném thoải mái.
>
> Đã chạy thử với `Base.read() throws IOException`:
>
> ```
> NoThrow:   void read()                                OK
> Unchecked: void read() throws IllegalStateException   OK
> Broader:   void read() throws Exception               LỖI: cannot override read() in Base
> ```
>
> Còn một quy tắc bài gốc không nhắc: method override **không được thu hẹp quyền truy cập**. Ví dụ override method default thành `private` sẽ lỗi (đã chạy thử, cùng thông báo `cannot override`). Nới rộng thì được, như `protected` thành `public`.
>
> Ngoài ra, method `private`, `static` và `final` **không override được**.

### 3.2. Dynamic Binding

Vì method overriding chỉ thực hiện được với kế thừa, nơi có cây gồm kiểu cơ sở và (các) kiểu con, nên trình biên dịch **không xác định được lúc biên dịch** method nào sẽ được gọi, do cả lớp cơ sở lẫn subclass đều định nghĩa cùng method.

Do đó, cần kiểm tra **kiểu của object** để biết method nào sẽ được gọi.

Vì việc kiểm tra này diễn ra **lúc runtime**, method overriding là ví dụ điển hình của **dynamic binding**.

## 4. Kết luận

Trong bài này, ta đã học cách cài đặt method overloading và method overriding, và xem vài tình huống điển hình mà chúng hữu ích.

## Tóm tắt nhanh

| | Overloading | Overriding |
|---|---|---|
| Ở đâu | Cùng class (hoặc kế thừa thêm overload) | Subclass định nghĩa lại method của lớp cha |
| Chữ ký | **Khác** danh sách tham số | **Giống** hệt tên + tham số |
| Kiểu trả về | Tùy ý (nhưng không phải tiêu chí phân biệt) | Giống hoặc kiểu con (covariant) |
| Quyền truy cập | Tùy ý | Không được thu hẹp |
| Checked exception | Tùy ý | Không được rộng hơn |
| Binding | **Tĩnh**, lúc biên dịch, theo kiểu khai báo | **Động**, lúc runtime, theo kiểu thật của object |
| `static`/`private`/`final` | Overload được | Không override được |
