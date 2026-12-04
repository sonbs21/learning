# Method static và default trong interface Java

> Nguồn: [Static and Default Methods in Interfaces in Java – Baeldung](https://www.baeldung.com/java-static-default-methods) (cập nhật lần cuối: 11/5/2024)

## 1. Tổng quan

Java 8 mang đến vài tính năng hoàn toàn mới, gồm lambda expression, functional interface, method reference, stream, `Optional`, và **method static và default trong interface**.

Một vài tính năng trong số này đã được trình bày ở bài khác. Tuy nhiên, method static và default trong interface đáng được xem xét kỹ hơn.

Trong bài này, ta sẽ học cách dùng method static và default trong interface, và bàn về một số tình huống chúng hữu ích.

## 2. Vì sao interface cần default method

Giống các method interface thông thường, default method **ngầm định là `public`**; không cần ghi modifier `public`.

Khác với method interface thông thường, ta khai báo chúng với từ khoá **`default`** ở đầu chữ ký method, và chúng **có phần cài đặt**.

Hãy xem một ví dụ đơn giản:

```java
public interface MyInterface {

    // regular interface methods

    default void defaultMethod() {
        // default method implementation
    }
}
```

Lý do bản Java 8 thêm default method khá rõ ràng.

Trong một thiết kế điển hình dựa trên trừu tượng hoá, khi một interface có một hoặc nhiều implementation, nếu thêm một hoặc nhiều method vào interface, **mọi implementation đều buộc phải cài đặt chúng**. Nếu không, thiết kế sẽ đổ vỡ.

Default method trong interface là cách hiệu quả để xử lý vấn đề này. Chúng cho phép thêm method mới vào interface mà các implementation **tự động có**. Do đó, ta không cần sửa các class implement.

Bằng cách này, **tính tương thích ngược** (backward compatibility) được giữ gọn gàng mà không phải refactor các class implement.

> 📝 Ghi chú của người dịch: đây chính là cách JDK 8 thêm `forEach` vào `Iterable`, `stream()` và `removeIf` vào `Collection`, `sort` vào `List`… mà không làm hỏng hàng triệu class implement các interface đó trong thư viện bên ngoài. Bài 23 có ví dụ về việc thêm method **abstract** vào interface làm hỏng class implement; thêm method **default** thì không.

## 3. Default method trong thực tế

Để hiểu rõ hơn chức năng của default method, hãy tạo một ví dụ đơn giản.

Giả sử ta có một interface `Vehicle` đơn giản và chỉ một implementation. Có thể có nhiều hơn, nhưng hãy giữ đơn giản:

```java
public interface Vehicle {

    String getBrand();

    String speedUp();

    String slowDown();

    default String turnAlarmOn() {
        return "Turning the vehicle alarm on.";
    }

    default String turnAlarmOff() {
        return "Turning the vehicle alarm off.";
    }
}
```

Giờ viết class implement:

```java
public class Car implements Vehicle {

    private String brand;

    // constructors/getters

    @Override
    public String getBrand() {
        return brand;
    }

    @Override
    public String speedUp() {
        return "The car is speeding up.";
    }

    @Override
    public String slowDown() {
        return "The car is slowing down.";
    }
}
```

Cuối cùng, định nghĩa một class `main` điển hình, tạo instance `Car` và gọi các method của nó:

```java
public static void main(String[] args) {
    Vehicle car = new Car("BMW");
    System.out.println(car.getBrand());
    System.out.println(car.speedUp());
    System.out.println(car.slowDown());
    System.out.println(car.turnAlarmOn());
    System.out.println(car.turnAlarmOff());
}
```

Hãy để ý các default method `turnAlarmOn()` và `turnAlarmOff()` từ interface `Vehicle` **tự động có** trong class `Car`.

Hơn nữa, nếu một lúc nào đó ta quyết định thêm default method vào interface `Vehicle`, ứng dụng vẫn tiếp tục chạy, và ta không phải buộc class cung cấp cài đặt cho các method mới.

Cách dùng phổ biến nhất của default method là **dần dần bổ sung chức năng** cho một kiểu mà không làm hỏng các class implement.

Ngoài ra, ta có thể dùng chúng để cung cấp chức năng bổ sung xoay quanh một method abstract có sẵn:

```java
public interface Vehicle {

    // additional interface methods

    double getSpeed();

    default double getSpeedInKMH(double speed) {
        // conversion
    }
}
```

> 📝 Ghi chú của người dịch: đoạn code này **không biên dịch được** (method trả về `double` nhưng thân rỗng, không có `return`), và nó cũng **không minh hoạ đúng ý** "xoay quanh method abstract có sẵn", vì `getSpeedInKMH` nhận tham số `speed` từ bên ngoài thay vì gọi `getSpeed()`. Phiên bản đúng ý tác giả, giả sử `getSpeed()` trả về dặm/giờ:
> ```java
> default double getSpeedInKMH() {
>     return getSpeed() * 1.609344;
> }
> ```
> Default method gọi method abstract, còn class implement chỉ cần cài `getSpeed()`. Đây là **template method pattern** thu nhỏ.

## 4. Quy tắc đa kế thừa interface

Default method là tính năng khá hay, nhưng có vài điểm cần lưu ý. Vì Java cho phép class implement nhiều interface, cần biết chuyện gì xảy ra khi một class implement nhiều interface **cùng định nghĩa một default method**.

Để hiểu rõ tình huống này, hãy định nghĩa interface mới `Alarm` và refactor class `Car`:

```java
public interface Alarm {

    default String turnAlarmOn() {
        return "Turning the alarm on.";
    }

    default String turnAlarmOff() {
        return "Turning the alarm off.";
    }
}
```

Với interface mới này định nghĩa bộ default method riêng, class `Car` sẽ implement cả `Vehicle` lẫn `Alarm`:

```java
public class Car implements Vehicle, Alarm {
    // ...
}
```

Trong trường hợp này, code sẽ **không biên dịch được**, vì có xung đột do đa kế thừa interface (còn gọi là **Diamond Problem**). Class `Car` sẽ kế thừa cả hai bộ default method. Vậy nên gọi bộ nào?

> 📝 Ghi chú của người dịch: đã chạy thử, `javac` (JDK 21) báo:
> ```
> error: types Vehicle and Alarm are incompatible;
>   class Car inherits unrelated defaults for on() from types Vehicle and Alarm
> ```
> (`on()` là tên method trong bản thử của mình, tương ứng `turnAlarmOn()`.)

Để giải quyết sự mơ hồ này, ta phải **tự cài đặt** các method một cách tường minh:

```java
@Override
public String turnAlarmOn() {
    // custom implementation
}

@Override
public String turnAlarmOff() {
    // custom implementation
}
```

Ta cũng có thể cho class dùng default method của một trong hai interface.

Hãy xem ví dụ dùng default method của interface `Vehicle`:

```java
@Override
public String turnAlarmOn() {
    return Vehicle.super.turnAlarmOn();
}

@Override
public String turnAlarmOff() {
    return Vehicle.super.turnAlarmOff();
}
```

Tương tự, ta có thể cho class dùng default method định nghĩa trong interface `Alarm`:

```java
@Override
public String turnAlarmOn() {
    return Alarm.super.turnAlarmOn();
}

@Override
public String turnAlarmOff() {
    return Alarm.super.turnAlarmOff();
}
```

Thậm chí có thể cho class `Car` dùng cả hai bộ default method:

```java
@Override
public String turnAlarmOn() {
    return Vehicle.super.turnAlarmOn() + " " + Alarm.super.turnAlarmOn();
}

@Override
public String turnAlarmOff() {
    return Vehicle.super.turnAlarmOff() + " " + Alarm.super.turnAlarmOff();
}
```

> 📝 Ghi chú của người dịch:
> - Đã chạy thử bản dùng cả hai: in `Turning the vehicle alarm on. Turning the alarm on.`
> - Bài chỉ nói trường hợp hai interface **không liên quan**. Java còn hai quy tắc phân xử tự động khác (đều đã chạy thử):
>   1. **Class thắng interface:** nếu superclass đã có method `turnAlarmOn()`, method của class được dùng, default của interface bị bỏ qua. `class Car2 extends Base implements Vehicle` → in `from class`.
>   2. **Interface cụ thể hơn thắng:** nếu `SmartAlarm extends Alarm` và override `turnAlarmOn()`, class implement cả hai sẽ dùng bản của `SmartAlarm`, không có xung đột → in `smart`.
> - Cú pháp `X.super.method()` chỉ dùng được với interface mà class **implement trực tiếp**.
> - Default method **không được override method của `Object`** (`equals`, `hashCode`, `toString`). Viết `default boolean equals(Object o)` báo: `error: default method equals in interface Bad overrides a member of java.lang.Object` (đã chạy thử). Lý do: theo quy tắc "class thắng", method của `Object` luôn thắng nên default đó không bao giờ được gọi.

## 5. Static method trong interface

Ngoài default method, Java 8 còn cho phép **định nghĩa và cài đặt static method** trong interface.

Vì static method không thuộc về object cụ thể nào, chúng **không phải một phần API của các class implement interface**; do đó phải gọi chúng bằng **tên interface** đặt trước tên method.

Để hiểu static method trong interface hoạt động thế nào, hãy refactor interface `Vehicle` và thêm một static method tiện ích:

```java
public interface Vehicle {

    // regular / default interface methods

    static int getHorsePower(int rpm, int torque) {
        return (rpm * torque) / 5252;
    }
}
```

Định nghĩa static method trong interface giống hệt định nghĩa nó trong class. Hơn nữa, static method có thể được gọi bên trong các static method và default method khác.

Giả sử ta muốn tính mã lực động cơ của một chiếc xe. Ta chỉ cần gọi method `getHorsePower()`:

```java
Vehicle.getHorsePower(2500, 480));
```

Ý tưởng đằng sau static method trong interface là cung cấp một cơ chế đơn giản giúp tăng **tính gắn kết** (cohesion) của thiết kế bằng cách gom các method liên quan về một chỗ mà không cần tạo object.

Điều tương tự gần như có thể làm với abstract class. Khác biệt chính là abstract class có thể có constructor, trạng thái và hành vi.

Hơn nữa, static method trong interface giúp gom các method tiện ích liên quan mà không cần tạo các class tiện ích "nhân tạo" chỉ để chứa static method.

> 📝 Ghi chú của người dịch:
> - Dòng gọi method có **dư một dấu `)`**, nên không biên dịch được. Đúng là `Vehicle.getHorsePower(2500, 480);`. Kết quả là `228` (đã chạy thử); phép chia `int` cắt phần thập phân (2500 × 480 / 5252 ≈ 228.48).
> - Khác với static method của class, static method của interface **không được kế thừa**. Trong class `C2 implements Vehicle`, cả `C2.hp()` lẫn `new C2().hp()` đều báo `error: cannot find symbol` (đã chạy thử). Chỉ `Vehicle.hp()` là hợp lệ.
> - Ví dụ thực tế trong JDK: `Comparator.comparing(...)`, `List.of(...)`, `Map.entry(...)`, `Stream.of(...)`.
> - Từ **Java 9**, interface còn có **private method** (cả private static), dùng để chia sẻ code giữa các default/static method mà không lộ ra API.

## 6. Kết luận

Trong bài này, ta đã tìm hiểu sâu cách dùng method static và default trong interface của Java 8. Thoạt nhìn, tính năng này có vẻ hơi cẩu thả, đặc biệt từ góc nhìn của người theo chủ nghĩa hướng đối tượng thuần tuý. Lý tưởng nhất, interface không nên đóng gói hành vi, và ta chỉ nên dùng chúng để định nghĩa API public của một kiểu.

Tuy nhiên, khi cần giữ tương thích ngược với code có sẵn, method static và default là một sự đánh đổi hợp lý.

## Tóm tắt nhanh

| | Default method | Static method |
|---|---|---|
| Từ khoá | `default` | `static` |
| Có thân method | Có | Có |
| Được class implement kế thừa | Có (override được) | **Không** (`cannot find symbol`) |
| Cách gọi | Qua object: `car.turnAlarmOn()` | Qua tên interface: `Vehicle.getHorsePower(...)` |
| Gọi bản của interface cha | `Vehicle.super.turnAlarmOn()` | |
| Mục đích chính | Thêm method mà không làm hỏng implementation cũ | Gom hàm tiện ích liên quan vào interface |

Quy tắc xung đột default (đã chạy thử): class/superclass thắng interface → interface con cụ thể hơn thắng interface cha → còn lại (hai interface không liên quan) thì lỗi biên dịch, phải tự override. Default method không được override `equals`/`hashCode`/`toString`.
