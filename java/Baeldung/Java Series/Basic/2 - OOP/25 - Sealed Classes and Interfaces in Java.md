# Sealed Class và Interface trong Java

> Nguồn: [Sealed Classes and Interfaces in Java – Baeldung](https://www.baeldung.com/java-sealed-classes-interfaces) (cập nhật lần cuối: 11/12/2025)

## 1. Tổng quan

Bản Java SE 17 giới thiệu **sealed class** (JEP 409). Tính năng này cho phép kiểm soát kế thừa trong Java chi tiết hơn.

**Sealing** (niêm phong) cho phép class và interface định nghĩa các **subtype được phép**. Nói cách khác, một class hoặc interface có thể quy định những class nào được implement hoặc extend nó. Đây là tính năng hữu ích cho việc mô hình hoá domain (domain modeling) và tăng tính an toàn cho thư viện.

## 2. Động lực

Cây phân cấp class (class hierarchy) cho phép ta tái sử dụng code qua kế thừa. Tuy nhiên, cây phân cấp class còn có thể phục vụ mục đích khác. Tái sử dụng code là tốt, nhưng không phải lúc nào cũng là mục tiêu chính.

### 2.1. Mô hình hoá các khả năng

Một mục đích khác của cây phân cấp class là **mô hình hoá các khả năng có trong một domain**.

Ví dụ, hãy tưởng tượng một domain nghiệp vụ chỉ làm việc với ô tô (car) và xe tải (truck), không có xe máy. Khi tạo abstract class `Vehicle` trong Java, ta muốn chỉ cho phép class `Car` và `Truck` kế thừa nó. Nhờ vậy, ta đảm bảo abstract class `Vehicle` không bị dùng sai trong domain.

Trong ví dụ này, ta quan tâm tới **sự rõ ràng của code xử lý các subclass đã biết** hơn là phòng thủ trước mọi subclass chưa biết.

Trước phiên bản 15 (khi sealed class ra mắt dưới dạng preview), Java mặc định coi tái sử dụng code luôn là mục tiêu. Mọi class đều có thể bị kế thừa bởi bất kỳ số lượng subclass nào.

### 2.2. Cách tiếp cận package-private

Ở các phiên bản trước, Java chỉ có vài lựa chọn hạn chế để kiểm soát kế thừa.

Class `final` không thể có subclass. Class package-private chỉ có thể có subclass trong cùng package.

Với cách package-private, người dùng **không thể truy cập** abstract class mà không đồng thời được phép kế thừa nó:

```java
public class Vehicles {

    abstract static class Vehicle {

        private final String registrationNumber;

        public Vehicle(String registrationNumber) {
            this.registrationNumber = registrationNumber;
        }

        public String getRegistrationNumber() {
            return registrationNumber;
        }

    }

    public static final class Car extends Vehicle {

        private final int numberOfSeats;

        public Car(int numberOfSeats, String registrationNumber) {
            super(registrationNumber);
            this.numberOfSeats = numberOfSeats;
        }

        public int getNumberOfSeats() {
            return numberOfSeats;
        }

    }

    public static final class Truck extends Vehicle {

        private final int loadCapacity;

        public Truck(int loadCapacity, String registrationNumber) {
            super(registrationNumber);
            this.loadCapacity = loadCapacity;
        }

        public int getLoadCapacity() {
            return loadCapacity;
        }

    }

}
```

> 📝 Ghi chú của người dịch: vấn đề của cách này là code ở **package khác** không thể khai báo biến kiểu `Vehicle` (vì `Vehicle` không public), nên không viết được method nhận "mọi loại xe". Muốn cho người ngoài **dùng** `Vehicle` thì phải để nó `public`, mà khi đó ai cũng **kế thừa** được. Sealed class giải quyết đúng mâu thuẫn này (mục 2.3).

### 2.3. Superclass truy cập được, nhưng không kế thừa được

Một superclass được phát triển cùng một tập subclass nên có khả năng ghi rõ cách dùng dự kiến của nó, chứ không ràng buộc các subclass. Ngoài ra, việc giới hạn subclass không nên làm giới hạn khả năng truy cập của superclass.

Vì vậy, động lực chính đằng sau sealed class là cho phép một superclass **được truy cập rộng rãi nhưng không bị kế thừa tuỳ tiện**.

## 3. Cách tạo

Tính năng sealed giới thiệu vài modifier và mệnh đề mới trong Java: **`sealed`**, **`non-sealed`**, và **`permits`**.

### 3.1. Sealed Interface

Để niêm phong một interface, ta thêm modifier `sealed` vào khai báo của nó. Mệnh đề `permits` sau đó liệt kê các class được phép implement sealed interface:

```java
public sealed interface Service permits Car, Truck {

    int getMaxServiceIntervalInMonths();

    default int getMaxDistanceBetweenServicesInKilometers() {
        return 100000;
    }

}
```

### 3.2. Sealed Class

Tương tự interface, ta niêm phong class bằng cùng modifier `sealed`. Mệnh đề `permits` phải đặt **sau** mọi mệnh đề `extends` hoặc `implements`:

```java
public abstract sealed class Vehicle permits Car, Truck {

    protected final String registrationNumber;

    public Vehicle(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

}
```

Một subclass được phép **phải khai báo một modifier**. Nó có thể được khai báo `final` để ngăn kế thừa tiếp:

```java
public final class Truck extends Vehicle implements Service {

    private final int loadCapacity;

    public Truck(int loadCapacity, String registrationNumber) {
        super(registrationNumber);
        this.loadCapacity = loadCapacity;
    }

    public int getLoadCapacity() {
        return loadCapacity;
    }

    @Override
    public int getMaxServiceIntervalInMonths() {
        return 18;
    }

}
```

Một subclass được phép cũng có thể được khai báo `sealed`. Còn nếu khai báo `non-sealed`, nó **mở cho kế thừa**:

```java
public non-sealed class Car extends Vehicle implements Service {

    private final int numberOfSeats;

    public Car(int numberOfSeats, String registrationNumber) {
        super(registrationNumber);
        this.numberOfSeats = numberOfSeats;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    @Override
    public int getMaxServiceIntervalInMonths() {
        return 12;
    }

}
```

> 📝 Ghi chú của người dịch: mình đã gõ lại toàn bộ cây `Vehicle`/`Service`/`Car`/`Truck` này và chạy trên JDK 21, biên dịch được. Vì `Car` là `non-sealed`, một class `SportsCar extends Car` vẫn biên dịch bình thường. Nói cách khác, `non-sealed` "mở lại" một nhánh của cây.

### 3.3. Các ràng buộc

> 📝 Ghi chú của người dịch: bài gốc đánh số mục này là **3.4** (không có 3.3), và phần sau có **hai mục "4."** (Usage và Compatibility). Bản dịch đánh số lại cho liền mạch.

Sealed class áp đặt **ba ràng buộc quan trọng** lên các subclass được phép:

1. Mọi subclass được phép phải thuộc **cùng module** với sealed class.
2. Mọi subclass được phép phải **extend trực tiếp** sealed class.
3. Mọi subclass được phép phải khai báo một modifier: **`final`**, **`sealed`**, hoặc **`non-sealed`**.

> 📝 Ghi chú của người dịch: đã chạy thử các vi phạm trên JDK 21:
> - Subclass không có modifier: `error: sealed, non-sealed or final modifiers expected`.
> - Class không có trong `permits` mà vẫn extend: `error: class is not allowed to extend sealed class: V (as it is not listed in its 'permits' clause)`.
>
> Bổ sung hai quy tắc bài không nhắc:
> - Nếu code nằm trong **unnamed module** (không có `module-info.java`, trường hợp phổ biến nhất), các subclass phải nằm trong **cùng package** với sealed class.
> - Nếu tất cả subclass khai báo **trong cùng file** với sealed class, có thể **bỏ mệnh đề `permits`**; compiler tự suy ra. Đã chạy thử: `sealed interface Shape {}` cùng hai record `Circle`, `Sq` trong cùng file → `getPermittedSubclasses()` trả về `[Circle, Sq]`.

## 4. Cách dùng

### 4.1. Cách truyền thống

Khi niêm phong một class, ta giúp code phía client suy luận rõ ràng về mọi subclass được phép.

Cách truyền thống để xử lý subclass là dùng chuỗi `if-else` và kiểm tra `instanceof`:

```java
if (vehicle instanceof Car) {
    return ((Car) vehicle).getNumberOfSeats();
} else if (vehicle instanceof Truck) {
    return ((Truck) vehicle).getLoadCapacity();
} else {
    throw new RuntimeException("Unknown instance of Vehicle");
}
```

### 4.2. Pattern Matching

Bằng pattern matching, ta tránh được phép ép kiểu bổ sung, nhưng vẫn cần chuỗi `if-else`:

```java
if (vehicle instanceof Car car) {
    return car.getNumberOfSeats();
} else if (vehicle instanceof Truck truck) {
    return truck.getLoadCapacity();
} else {
    throw new RuntimeException("Unknown instance of Vehicle");
}
```

Dùng `if-else` khiến compiler khó xác định ta đã phủ hết các subclass được phép hay chưa. Vì lý do này, ta ném `RuntimeException`.

Trong các phiên bản Java tương lai, code client sẽ có thể dùng câu lệnh `switch` thay cho `if-else` (JEP 375).

Bằng cách dùng type test pattern, compiler sẽ có thể kiểm tra rằng mọi subclass được phép đều đã được phủ. Do đó, sẽ không còn cần mệnh đề/case `default` nữa.

> 📝 Ghi chú của người dịch: đoạn "phiên bản tương lai" đã **lỗi thời**, và số JEP cũng **sai**: JEP 375 là pattern matching cho `instanceof` (preview lần 2, Java 15), không phải cho `switch`. Pattern matching cho `switch` là JEP 406 (preview Java 17) và chính thức ở **Java 21 (JEP 441)**, xem bài 24. Từ Java 21 ta viết được như sau, **không cần `default`**:
> ```java
> static int info(Vehicle v) {
>     return switch (v) {
>         case Car c -> c.getNumberOfSeats();
>         case Truck t -> t.getLoadCapacity();
>     };
> }
> ```
> Đã chạy thử trên JDK 21: biên dịch được và trả đúng giá trị (kể cả với `SportsCar`, vì nó là `Car`). Nếu sau này thêm một subclass thứ ba vào `permits` mà quên thêm `case`, `switch` sẽ **báo lỗi biên dịch** thay vì ném `RuntimeException` lúc chạy.

## 5. Tương thích

Giờ hãy xem sealed class tương thích thế nào với các tính năng khác của Java, như record và Reflection API.

### 5.1. Record

Sealed class kết hợp rất tốt với **record**. Vì record **ngầm định là `final`**, cây phân cấp sealed càng gọn hơn. Hãy viết lại ví dụ bằng record:

```java
public sealed interface Vehicle permits Car, Truck {

    String getRegistrationNumber();

}

public record Car(int numberOfSeats, String registrationNumber) implements Vehicle {

    @Override
    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

}

public record Truck(int loadCapacity, String registrationNumber) implements Vehicle {

    @Override
    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getLoadCapacity() {
        return loadCapacity;
    }

}
```

> 📝 Ghi chú của người dịch: record đã **tự sinh** accessor `numberOfSeats()`, `registrationNumber()`… (xem bài 16), nên các method `getXxx()` ở đây là trùng lặp. Gọn hơn là đặt tên method trong interface trùng với tên component; khi đó record tự thoả interface mà không cần viết thêm gì:
> ```java
> public sealed interface Vehicle permits Car, Truck { String registrationNumber(); }
> public record Car(int numberOfSeats, String registrationNumber) implements Vehicle {}
> public record Truck(int loadCapacity, String registrationNumber) implements Vehicle {}
> ```
> Lưu ý: record chỉ **implement** được interface, không extend được class, nên với record thì gốc của cây sealed phải là **interface**.

### 5.2. Reflection

Sealed class cũng được Reflection API hỗ trợ, với hai method public được thêm vào `java.lang.Class`:

- Method **`isSealed`** trả về `true` nếu class hoặc interface đó là sealed.
- Method **`getPermittedSubclasses`** trả về mảng các object biểu diễn mọi subclass được phép.

Ta có thể dùng các method này để viết assertion dựa trên ví dụ:

```java
Assertions.assertThat(truck.getClass().isSealed()).isEqualTo(false);
Assertions.assertThat(truck.getClass().getSuperclass().isSealed()).isEqualTo(true);
Assertions.assertThat(truck.getClass().getSuperclass().getPermittedSubclasses())
  .contains(Class.forName(truck.getClass().getCanonicalName()));
```

> 📝 Ghi chú của người dịch:
> - Đã chạy thử (không dùng AssertJ): `truck sealed=false super sealed=true`, `Vehicle.getPermittedSubclasses()` → `[Car, Truck]`. Khớp với bài.
> - `Class.forName(truck.getClass().getCanonicalName())` là đường vòng không cần thiết; `contains(truck.getClass())` cho cùng kết quả. Tệ hơn, nó **chỉ chạy được với class top-level**. Với class lồng (nested), canonical name dùng dấu chấm (`T.Truck`) còn tên binary mà `forName` cần lại dùng `$` (`T$Truck`), nên ném **`ClassNotFoundException: T.Truck`** (đã chạy thử).
> - Ví dụ này dùng phiên bản `Truck` là **class** (mục 3). Với phiên bản record ở mục 5.1, `getSuperclass()` là `java.lang.Record` (không sealed); khi đó phải xem `getInterfaces()`.
> - `getPermittedSubclasses()` trả về `null` nếu class **không** sealed.

## 6. Kết luận

Trong bài này, ta đã tìm hiểu sealed class và interface, một tính năng mới của Java SE 17. Ta đã xem cách tạo và dùng sealed class và interface, các ràng buộc của chúng, và khả năng tương thích với các tính năng ngôn ngữ khác.

Trong các ví dụ, ta đã tạo một sealed interface và một sealed class, dùng sealed class (có và không có pattern matching), và xem sealed class tương thích với record và Reflection API.

## Tóm tắt nhanh

| Khái niệm | Ý nghĩa |
|---|---|
| `sealed ... permits A, B` | Chỉ `A`, `B` được extend/implement (bỏ `permits` được nếu cùng file) |
| Subclass `final` | Cấm kế thừa tiếp |
| Subclass `sealed` | Tiếp tục giới hạn ở tầng dưới |
| Subclass `non-sealed` | Mở lại cho kế thừa tự do |
| Ràng buộc | Cùng module (hoặc cùng package nếu unnamed module); extend trực tiếp; bắt buộc có 1 trong 3 modifier |
| Với `switch` (Java 21) | Phủ đủ mọi subtype thì không cần `default`; thêm subtype mới mà quên `case` sẽ lỗi biên dịch |
| Với record | Record ngầm `final`, chỉ implement được interface, nên gốc cây là sealed interface |
| Reflection | `isSealed()`, `getPermittedSubclasses()` (trả `null` nếu không sealed) |
