# Concrete Class trong Java

> Nguồn: [Concrete Class in Java – Baeldung](https://www.baeldung.com/java-concrete-class) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

Trong bài hướng dẫn ngắn này, ta sẽ bàn về thuật ngữ **"concrete class"** (lớp cụ thể) trong Java.

Đầu tiên ta định nghĩa thuật ngữ, sau đó xem nó khác **interface** và **abstract class** ra sao.

## 2. Concrete Class là gì?

**Concrete class là class mà ta có thể tạo instance bằng từ khóa `new`.**

Nói cách khác, nó là bản cài đặt **đầy đủ** của bản thiết kế. Concrete class là class **hoàn chỉnh**.

Ví dụ, một class `Car`:

```java
public class Car {
    public String honk() {
        return "beep!";
    }

    public String drive() {
        return "vroom";
    }
}
```

Vì mọi method của nó đều đã được cài đặt, ta gọi nó là concrete class, và có thể tạo instance:

```java
Car car = new Car();
```

Một số concrete class trong JDK: `HashMap`, `HashSet`, `ArrayList`, `LinkedList`.

## 3. Trừu tượng hóa trong Java và Concrete Class

Tuy nhiên, không phải kiểu nào trong Java cũng cài đặt hết các method của nó. Sự linh hoạt này, gọi là **trừu tượng hóa** (abstraction), cho phép ta suy nghĩ ở mức tổng quát hơn về miền nghiệp vụ đang mô hình hóa.

Trong Java, ta đạt được trừu tượng hóa bằng **interface** và **abstract class**.

Hãy hiểu rõ concrete class hơn bằng cách so sánh với hai loại này.

### 3.1. Interface

Interface là bản thiết kế cho một class. Hay nói cách khác, nó là tập hợp các **chữ ký method chưa được cài đặt**:

```java
interface Driveable {
    void honk();
    void drive();
}
```

Lưu ý nó dùng từ khóa `interface` thay vì `class`.

Vì `Driveable` có method chưa cài đặt, ta **không thể** tạo instance của nó bằng `new`.

Nhưng các concrete class như `Car` có thể cài đặt các method này.

JDK cung cấp nhiều interface như `Map`, `List`, `Set`.

> 📝 Ghi chú của người dịch: từ Java 8, interface còn có thể chứa method **`default`** và **`static`** có thân hàm, nên "interface chỉ là tập chữ ký chưa cài đặt" không còn đúng hoàn toàn. Dù vậy, interface vẫn **không bao giờ** `new` trực tiếp được.

### 3.2. Abstract Class

Abstract class là class có method chưa cài đặt, dù thực ra nó có thể chứa cả hai loại:

```java
public abstract class Vehicle {
    public abstract String honk();

    public String drive() {
        return "zoom";
    }
}
```

Lưu ý ta đánh dấu abstract class bằng từ khóa `abstract`.

Một lần nữa, vì `Vehicle` có method chưa cài đặt là `honk`, ta không thể dùng `new` với nó.

Một số abstract class trong JDK: `AbstractMap`, `AbstractList`.

> 📝 Ghi chú của người dịch: điều quyết định là **từ khóa `abstract`**, không phải việc có method chưa cài đặt hay không. Một class `abstract` **không có method abstract nào** vẫn không `new` được. Mình đã chạy thử:
>
> ```java
> abstract class NoAbstractMethods { String hi() { return "hi"; } }
> new NoAbstractMethods();
> // error: NoAbstractMethods is abstract; cannot be instantiated
> ```
>
> Chiều ngược lại: class nào có method abstract thì **bắt buộc** phải khai báo `abstract`, nếu không sẽ lỗi biên dịch.

### 3.3. Concrete Class

Ngược lại, concrete class **không có method nào chưa cài đặt**. Dù phần cài đặt là được kế thừa hay tự viết, miễn mỗi method đều có cài đặt, class đó là concrete.

Concrete class có thể đơn giản như ví dụ `Car` ở trên. Nó cũng có thể implement interface và extend abstract class:

```java
public class FancyCar extends Vehicle implements Driveable {
    public String honk() {
        return "beep";
    }
}
```

Class `FancyCar` cung cấp cài đặt cho `honk` và **kế thừa** cài đặt của `drive` từ `Vehicle`.

Vì vậy, nó không còn method nào chưa cài đặt. Do đó, ta có thể tạo instance `FancyCar` bằng `new`:

```java
FancyCar car = new FancyCar();
```

Nói đơn giản, **mọi class không phải `abstract` đều có thể gọi là concrete class**.

> 📝 Ghi chú của người dịch: ví dụ `FancyCar` trong bài gốc **không biên dịch được**. `Driveable` khai báo `honk()` và `drive()` trả về `void`, còn `Vehicle` và `FancyCar` trả về `String`. Mình đã chạy thử với đúng code của bài:
>
> ```
> error: FancyCar is not abstract and does not override abstract method drive() in Driveable
> error: honk() in FancyCar cannot implement honk() in Driveable
>   return type String is not compatible with void
> ```
>
> Sửa bằng cách cho interface trả về `String`:
>
> ```java
> interface Driveable {
>     String honk();
>     String drive();
> }
> ```
>
> Sau khi sửa, `new FancyCar()` chạy được và `honk() + " " + drive()` in ra `beep zoom`. Ví dụ này cũng cho thấy một điểm hay: `drive()` kế thừa từ `Vehicle` **cũng đồng thời** thỏa mãn method `drive()` của `Driveable`.

## 4. Tóm tắt

Trong bài hướng dẫn ngắn này, ta đã tìm hiểu về concrete class và các đặc điểm của nó.

Ngoài ra, ta đã chỉ ra sự khác nhau giữa interface, concrete class và abstract class.

## Bảng so sánh nhanh

| | Interface | Abstract class | Concrete class |
|---|---|---|---|
| Từ khóa | `interface` | `abstract class` | `class` |
| `new` trực tiếp được? | Không | Không | Có |
| Có method chưa cài đặt? | Thường có | Có thể có (hoặc không) | Không bao giờ |
| Có method đã cài đặt? | Chỉ `default`/`static` (Java 8+) | Có | Tất cả |
| Ví dụ JDK | `Map`, `List`, `Set` | `AbstractMap`, `AbstractList` | `HashMap`, `ArrayList` |
