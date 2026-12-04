# Hướng dẫn về Kế thừa trong Java

> Nguồn: [Guide to Inheritance in Java – Baeldung](https://www.baeldung.com/java-inheritance) (cập nhật lần cuối: 17/3/2024)

## 1. Tổng quan

Một trong các nguyên lý cốt lõi của Lập trình hướng đối tượng là **kế thừa** (inheritance). Nó cho phép ta **tái sử dụng code có sẵn** hoặc **mở rộng một kiểu có sẵn**.

Nói đơn giản, trong Java, **một class có thể kế thừa một class khác và nhiều interface**, còn **một interface có thể kế thừa các interface khác**.

Bài này bắt đầu từ lý do cần kế thừa, rồi tới cách kế thừa hoạt động với class và interface.

Sau đó, ta sẽ xem tên biến/method và access modifier ảnh hưởng thế nào tới các thành viên được kế thừa.

Cuối cùng, ta sẽ xem việc **kế thừa một kiểu** nghĩa là gì.

## 2. Vì sao cần kế thừa

Hãy tưởng tượng bạn là một hãng xe, cung cấp nhiều mẫu xe cho khách hàng. Dù mỗi mẫu có thể có tính năng riêng như cửa sổ trời hay kính chống đạn, chúng đều có các bộ phận và tính năng **chung** như động cơ và bánh xe.

Hợp lý nhất là tạo một **thiết kế cơ bản** rồi mở rộng nó thành các phiên bản chuyên biệt, thay vì thiết kế từng mẫu xe từ đầu.

Tương tự, với kế thừa, ta tạo một class có các tính năng và hành vi cơ bản, rồi tạo các phiên bản chuyên biệt bằng cách viết các class **kế thừa** class cơ sở này. Interface cũng có thể mở rộng interface có sẵn theo cách tương tự.

Ta sẽ gặp nhiều thuật ngữ để chỉ kiểu được kế thừa và kiểu kế thừa:

- **kiểu cơ sở** (base type) còn gọi là kiểu **super** hay kiểu **cha** (parent)
- **kiểu dẫn xuất** (derived type) còn gọi là kiểu **mở rộng** (extended), kiểu **sub** hay kiểu **con** (child)

## 3. Kế thừa class

### 3.1. Mở rộng một class

Một class có thể kế thừa một class khác và định nghĩa thêm thành viên.

Bắt đầu bằng việc định nghĩa class cơ sở `Car`:

```java
public class Car {
    int wheels;
    String model;
    void start() {
        // Kiểm tra các bộ phận cần thiết
    }
}
```

Class `ArmoredCar` có thể kế thừa các thành viên của `Car` bằng từ khóa **`extends`** khi khai báo:

```java
public class ArmoredCar extends Car {
    int bulletProofWindows;
    void remoteStartCar() {
        // xe này có thể khởi động bằng điều khiển từ xa
    }
}
```

Giờ ta nói class `ArmoredCar` là **subclass** của `Car`, còn `Car` là **superclass** của `ArmoredCar`.

Class trong Java hỗ trợ **đơn kế thừa**: `ArmoredCar` không thể `extends` nhiều class.

Cũng lưu ý: nếu không có từ khóa `extends`, class sẽ **ngầm kế thừa** class `java.lang.Object`.

Subclass kế thừa các thành viên **non-static** `protected` và `public` từ superclass. Ngoài ra, các thành viên có quyền **default** (package-private) cũng được kế thừa **nếu hai class cùng package**.

Ngược lại, các thành viên **`private`** và **`static`** của class **không** được kế thừa.

> 📝 Ghi chú của người dịch: câu "thành viên `static` không được kế thừa" **không chính xác theo JLS**. Method và field `static` (không `private`) **vẫn được kế thừa**: chúng thuộc thành viên của subclass và gọi được qua tên subclass. Chỉ có điều chúng **không override được**, mà chỉ bị **che** (hide, xem mục 6.2). Đã chạy thử với `Car` có `static onlyInCar()`, `ArmoredCar` không khai báo lại method này. Kết quả là `ArmoredCar.onlyInCar()` chạy được và in ra `static from Car`.
>
> Còn thành viên `private` thì đúng là **không được kế thừa** (subclass không truy cập được), dù dữ liệu của chúng **vẫn nằm trong object** của subclass. Constructor cũng không được kế thừa.

### 3.2. Truy cập thành viên của lớp cha từ lớp con

Để truy cập thuộc tính hay method được kế thừa, ta chỉ việc dùng trực tiếp:

```java
public class ArmoredCar extends Car {
    public String registerModel() {
        return model;
    }
}
```

Lưu ý ta **không cần** tham chiếu tới superclass để truy cập thành viên của nó.

## 4. Kế thừa interface

### 4.1. Cài đặt nhiều interface

Dù class chỉ kế thừa được một class, chúng có thể **cài đặt nhiều interface**.

Giả sử chiếc `ArmoredCar` ở phần trước được đặt hàng cho một siêu điệp viên. Hãng xe nghĩ tới việc thêm chức năng **bay** và **nổi trên nước**:

```java
public interface Floatable {
    void floatOnWater();
}
```

```java
public interface Flyable {
    void fly();
}
```

```java
public class ArmoredCar extends Car implements Floatable, Flyable{
    public void floatOnWater() {
        System.out.println("I can float!");
    }

    public void fly() {
        System.out.println("I can fly!");
    }
}
```

Ở ví dụ trên, ta dùng từ khóa **`implements`** để kế thừa từ interface.

### 4.2. Vấn đề của đa kế thừa

Java cho phép đa kế thừa thông qua interface.

Cho tới Java 7, điều này không thành vấn đề. Interface chỉ được định nghĩa method abstract, tức method không có cài đặt. Nên nếu một class cài đặt nhiều interface có method **trùng chữ ký**, cũng không sao: class đó cuối cùng chỉ phải cài đặt **một** method.

Hãy xem bài toán đơn giản này thay đổi ra sao khi Java 8 đưa **default method** vào interface.

Từ Java 8, interface có thể định nghĩa **cài đặt mặc định** cho method (interface vẫn có thể định nghĩa method abstract). Nghĩa là nếu một class cài đặt nhiều interface có method trùng chữ ký, class con sẽ thừa hưởng **nhiều cài đặt khác nhau**. Điều này nghe phức tạp và **không được phép**.

Java **cấm** kế thừa nhiều cài đặt của cùng một method được định nghĩa ở các interface khác nhau.

Ví dụ:

```java
public interface Floatable {
    default void repair() {
        System.out.println("Repairing Floatable object");
    }
}
```

```java
public interface Flyable {
    default void repair() {
        System.out.println("Repairing Flyable object");
    }
}
```

```java
public class ArmoredCar extends Car implements Floatable, Flyable {
    // code này không biên dịch được
}
```

Nếu muốn cài đặt cả hai interface, ta **phải override** method `repair()`.

> 📝 Ghi chú của người dịch: khi override, có thể gọi lại cài đặt của một bên bằng `Floatable.super.repair();`. Xem ví dụ đã chạy thử ở bài `7 - Java Interfaces.md`, mục 3.2.

Nếu các interface ở ví dụ trên định nghĩa **biến trùng tên**, ví dụ `duration`, ta không truy cập được biến đó nếu không ghi tên interface ở trước:

```java
public interface Floatable {
    int duration = 10;
}
```

```java
public interface Flyable {
    int duration = 20;
}
```

```java
public class ArmoredCar extends Car implements Floatable, Flyable {

    public void aMethod() {
        System.out.println(duration); // không biên dịch được
        System.out.println(Floatable.duration); // in ra 10
        System.out.println(Flyable.duration); // in ra 20
    }
}
```

> 📝 Ghi chú của người dịch: đã chạy thử. Dòng đầu báo `error: reference to duration is ambiguous`, còn hai dòng sau in ra `10 20`.

### 4.3. Interface mở rộng interface khác

Một interface có thể mở rộng **nhiều** interface. Ví dụ:

```java
public interface Floatable {
    void floatOnWater();
}
```

```java
interface Flyable {
    void fly();
}
```

```java
public interface SpaceTraveller extends Floatable, Flyable {
    void remoteControl();
}
```

Interface kế thừa interface khác bằng từ khóa **`extends`**. Class dùng từ khóa **`implements`** để kế thừa interface.

> 📝 Ghi chú của người dịch: bài gốc ghi nhầm `interface interface Flyable`. Mình đã sửa thành `interface Flyable` trong bản dịch.

## 5. Kế thừa kiểu

Khi một class kế thừa class khác hoặc interface, ngoài việc kế thừa thành viên, nó còn **kế thừa cả kiểu** của chúng. Điều này cũng đúng với interface kế thừa interface khác.

Đây là một khái niệm rất mạnh. Nó cho phép lập trình viên **lập trình theo interface** (lớp cơ sở hoặc interface), thay vì lập trình theo cài đặt cụ thể.

Ví dụ, một tổ chức lưu danh sách xe của nhân viên. Tất nhiên mỗi nhân viên có thể sở hữu mẫu xe khác nhau. Vậy làm sao tham chiếu tới các instance xe khác nhau? Đây là lời giải:

```java
public class Employee {
    private String name;
    private Car car;

    // constructor tiêu chuẩn
}
```

Vì mọi class dẫn xuất của `Car` đều kế thừa kiểu `Car`, các instance của class dẫn xuất có thể được tham chiếu bằng một biến kiểu `Car`:

```java
Employee e1 = new Employee("Shreya", new ArmoredCar());
Employee e2 = new Employee("Paul", new SpaceCar());
Employee e3 = new Employee("Pavni", new BMW());
```

> 📝 Ghi chú của người dịch: `SpaceCar` và `BMW` không được định nghĩa trong bài, ta hiểu ngầm chúng là các subclass khác của `Car`. Đây chính là **nguyên lý thay thế Liskov** (Liskov Substitution): ở đâu cần `Car`, ta truyền vào bất kỳ subclass nào cũng được.

## 6. Thành viên bị che (Hidden Class Members)

### 6.1. Thành viên instance bị che

Chuyện gì xảy ra nếu cả superclass lẫn subclass đều định nghĩa biến hay method **trùng tên**? Đừng lo, ta vẫn truy cập được cả hai. Tuy nhiên, ta phải nói rõ ý định cho Java biết, bằng cách thêm tiền tố **`this`** hoặc **`super`** trước biến hay method.

Từ khóa `this` chỉ **instance hiện tại** nơi nó được dùng. Từ khóa `super` (như tên gọi) chỉ **phần instance của lớp cha**:

```java
public class ArmoredCar extends Car {
    private String model;
    public String getAValue() {
        return super.model;   // trả về giá trị model định nghĩa ở lớp cha Car
        // return this.model; // sẽ trả về giá trị model định nghĩa ở ArmoredCar
        // return model;      // sẽ trả về giá trị model định nghĩa ở ArmoredCar
    }
}
```

Nhiều lập trình viên dùng `this` và `super` để nói rõ biến hay method nào đang được nhắc tới. Tuy nhiên, dùng chúng với mọi thành viên có thể khiến code rối mắt.

> 📝 Ghi chú của người dịch: có một khác biệt quan trọng giữa **field** và **method**:
>
> - **Method instance** được **override**, và Java chọn method theo **kiểu thật của object** lúc runtime. Đây là đa hình.
> - **Field** chỉ bị **che** (hide), và Java chọn field theo **kiểu khai báo của biến** lúc biên dịch. Field không có đa hình.
>
> Đã chạy thử với `Car first = new ArmoredCar();`:
>
> ```
> first.who()   -> ArmoredCar.who   (method: theo kiểu thật)
> first.model   -> Car-model        (field: theo kiểu biến)
> super.model / this.model -> Car-model / Armored-model
> ```
>
> Vì vậy **không nên** đặt field trùng tên với lớp cha, vì rất dễ gây nhầm lẫn.

### 6.2. Thành viên static bị che

Chuyện gì xảy ra khi lớp cha và lớp con định nghĩa biến và method **`static` trùng tên**? Liệu ta có truy cập được thành viên `static` của lớp cha từ lớp con giống cách làm với biến instance?

Hãy xem ví dụ:

```java
public class Car {
    public static String msg() {
        return "Car";
    }
}
```

```java
public class ArmoredCar extends Car {
    public static String msg() {
        return super.msg(); // không biên dịch được.
    }
}
```

**Không được.** Thành viên `static` thuộc về **class** chứ không thuộc về instance. Nên ta không dùng được từ khóa `super` (vốn gắn với instance) trong `msg()`.

> 📝 Ghi chú của người dịch: đã chạy thử, lỗi là `error: non-static variable super cannot be referenced from a static context`.

Vì thành viên `static` thuộc về class, ta sửa lời gọi trên thành:

```java
return Car.msg();
```

Xét ví dụ sau, trong đó cả lớp cha và lớp con đều định nghĩa method `static msg()` với cùng chữ ký:

```java
public class Car {
    public static String msg() {
        return "Car";
    }
}
```

```java
public class ArmoredCar extends Car {
    public static String msg() {
        return "ArmoredCar";
    }
}
```

Cách gọi chúng:

```java
Car first = new ArmoredCar();
ArmoredCar second = new ArmoredCar();
```

Với code trên, `first.msg()` sẽ in ra **"Car"**, còn `second.msg()` in ra **"ArmoredCar"**. Method `static` nào được gọi **phụ thuộc vào kiểu của biến** dùng để tham chiếu tới instance `ArmoredCar`.

> 📝 Ghi chú của người dịch: đã chạy thử, kết quả là `Car ArmoredCar`. Hai object **giống hệt nhau** nhưng kết quả khác nhau, vì method `static` **không có đa hình**. Đó là lý do nên gọi method `static` qua **tên class** (`Car.msg()`), không qua biến. Biên dịch với `javac -Xlint:static` sẽ thấy cảnh báo cho các lời gọi kiểu `first.msg()`.

## 7. Kết luận

Trong bài này, ta đã tìm hiểu một khía cạnh cốt lõi của Java là **kế thừa**.

Ta đã thấy Java hỗ trợ **đơn kế thừa với class** và **đa kế thừa với interface**, và bàn về những chi tiết phức tạp trong cách cơ chế này hoạt động.

## Tóm tắt nhanh

| Thành viên của lớp cha | Subclass có thừa hưởng? | Ghi đè thế nào |
|---|---|---|
| Method instance `public`/`protected` | Có | **Override**, chọn theo kiểu thật (đa hình) |
| Method instance default | Chỉ khi cùng package | Override (nếu cùng package) |
| Method/field `private` | Không | Không |
| Method `static` | Có (gọi qua tên subclass được) | Chỉ **hide**, chọn theo kiểu biến |
| Field (instance hay `static`) | Có (trừ `private`) | Chỉ **hide**, chọn theo kiểu biến |
| Constructor | Không | Gọi bằng `super(...)` |
