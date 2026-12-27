# Class và Object trong Java

> Nguồn: [Java Classes and Objects – Baeldung](https://www.baeldung.com/java-classes-objects) (cập nhật lần cuối: 29/4/2026)

## 1. Tổng quan

Trong bài hướng dẫn ngắn này, chúng ta sẽ xem hai khối xây dựng cơ bản của ngôn ngữ Java: **class** (lớp) và **object** (đối tượng). Đây là các khái niệm nền tảng của **Lập trình hướng đối tượng** (OOP), dùng để mô hình hóa các thực thể ngoài đời thực.

Trong OOP, **class là bản thiết kế** (blueprint) hay khuôn mẫu cho các object. Ta dùng class để mô tả các *loại* thực thể.

Ngược lại, **object là thực thể "sống"**, được tạo ra từ class. Object chứa **trạng thái** (state) trong các field và thể hiện **hành vi** (behavior) qua các method.

## 2. Class

Nói đơn giản, class là định nghĩa, hay một kiểu, của object. Trong Java, class có thể chứa **field**, **constructor** và **method**.

Ví dụ một class Java đơn giản biểu diễn chiếc xe `Car`:

```java
class Car {

    // field
    String type;
    String model;
    String color;
    int speed;

    // constructor
    Car(String type, String model, String color) {
        this.type = type;
        this.model = model;
        this.color = color;
    }

    // method
    int increaseSpeed(int increment) {
        this.speed = this.speed + increment;
        return this.speed;
    }

    // ...
}
```

Class này biểu diễn một chiếc xe nói chung. Từ nó ta có thể tạo bất kỳ loại xe nào. Ta dùng **field để giữ trạng thái** và **constructor để tạo object** từ class này.

Mọi class Java mặc định đều có một constructor rỗng. Nó được dùng nếu ta không tự viết constructor như ở trên. Constructor mặc định của `Car` sẽ trông như sau:

```java
Car(){}
```

Constructor này chỉ khởi tạo mọi field của object với giá trị mặc định: `String` là `null`, số nguyên là `0`.

> 📝 Ghi chú của người dịch: câu "mọi class đều có constructor rỗng mặc định" dễ gây hiểu lầm. Trình biên dịch **chỉ tự thêm** constructor mặc định khi class **không khai báo constructor nào**. Class `Car` ở trên đã có constructor 3 tham số, nên `new Car()` sẽ **lỗi biên dịch**. Mình đã chạy thử trên JDK:
>
> ```
> error: constructor Car in class Car cannot be applied to given types;
>     Car c = new Car();
>             ^
>   required: String
>   found:    no arguments
> ```
>
> Muốn có cả hai thì phải tự viết thêm `Car() {}`.
>
> Ngoài ra, giá trị mặc định (`null`, `0`, `false`...) do JVM gán cho field khi cấp phát object, **trước khi** constructor chạy, chứ không phải do constructor mặc định gán. Chạy thử một class không có constructor với field `String s; int i;` in ra `null 0`.

Ở đây class của ta có constructor riêng, vì ta muốn object có sẵn giá trị cho các field ngay khi được tạo:

```java
Car(String type, String model) {
    // ...
}
```

> 📝 Ghi chú của người dịch: đoạn này trong bài gốc chỉ có 2 tham số, không khớp với constructor 3 tham số ở ví dụ trên. Ý chính vẫn vậy: constructor tự viết bắt buộc người tạo object phải truyền giá trị vào.

Tóm lại, ta đã viết một class định nghĩa chiếc xe. **Thuộc tính** của nó được mô tả bằng field (chứa trạng thái của object), còn **hành vi** được mô tả bằng method.

## 3. Object

Class được xử lý lúc **biên dịch** (compile time), còn object được tạo từ class lúc **chạy** (runtime).

Object của một class được gọi là **instance** (thể hiện). Ta tạo và khởi tạo chúng bằng constructor:

```java
Car focus = new Car("Ford", "Focus", "red");
Car auris = new Car("Toyota", "Auris", "blue");
Car golf = new Car("Volkswagen", "Golf", "green");
```

Giờ ta có nhiều object `Car` khác nhau, đều từ **một** class. Đó chính là mục đích: định nghĩa bản thiết kế ở một chỗ, rồi tái sử dụng nhiều lần ở nhiều nơi.

Hiện có ba object `Car`, và chúng đều đang đứng yên vì `speed` bằng 0. Ta đổi điều đó bằng cách gọi method `increaseSpeed`:

```java
focus.increaseSpeed(10);
auris.increaseSpeed(20);
golf.increaseSpeed(30);
```

Giờ ta đã thay đổi trạng thái của các xe: mỗi chiếc chạy một tốc độ khác nhau.

> 📝 Ghi chú của người dịch: mỗi object có **bản sao field riêng**. Gọi `focus.increaseSpeed(10)` chỉ đổi `speed` của `focus`, không ảnh hưởng `auris` hay `golf`. (Nếu field là `static` thì mới dùng chung cho mọi instance.)

Hơn nữa, ta có thể và nên kiểm soát quyền truy cập vào class, constructor, field và method. Việc này làm bằng **access modifier**, như phần tiếp theo.

## 4. Access Modifier

Ở các ví dụ trước, ta bỏ access modifier cho code gọn. Khi đó thực chất ta đang dùng modifier mặc định **package-private**: cho phép truy cập từ mọi class khác **trong cùng package**.

Thường ta sẽ dùng `public` cho constructor để mọi object khác đều gọi được:

```java
public Car(String type, String model, String color) {
    // ...
}
```

Mọi field và method trong class cũng nên được khai báo quyền truy cập rõ ràng. Class thường là `public`, còn field thường để `private`.

Field giữ trạng thái của object, nên ta muốn kiểm soát việc truy cập trạng thái đó. Có thể để một số field `private`, một số `public`. Ta làm điều này qua các method đặc biệt gọi là **getter** và **setter**.

Class với quyền truy cập đầy đủ:

```java
public class Car {
    private String type;
    // ...

    public Car(String type, String model, String color) {
        // ...
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getSpeed() {
        return speed;
    }

    // ...
}
```

Class được đánh dấu `public`, nghĩa là dùng được ở **mọi package**. Constructor cũng `public`, nên có thể tạo object từ class này ở bất kỳ đâu.

Các field là `private`, nghĩa là **không truy cập trực tiếp** từ bên ngoài được, mà phải qua getter và setter.

Field `type` và `model` không có getter/setter vì chúng chứa dữ liệu nội bộ của object. Chúng chỉ được gán **qua constructor** lúc khởi tạo.

Còn `color` thì vừa đọc vừa sửa được, trong khi `speed` chỉ đọc được mà không sửa trực tiếp được. Việc thay đổi tốc độ bắt buộc phải đi qua các method `public` chuyên biệt là `increaseSpeed()` và `decreaseSpeed()`.

> 📝 Ghi chú của người dịch: bài gốc không viết `decreaseSpeed()`, chỉ nhắc tên. Nó tương tự `increaseSpeed()` nhưng trừ đi. Điểm đáng chú ý: vì `speed` không có setter, class có thể tự đặt luật (ví dụ không cho tốc độ âm) bên trong các method này, và code bên ngoài không lách được.

Nói cách khác, ta dùng kiểm soát truy cập để **đóng gói** (encapsulate) trạng thái của object.

## 5. Kết luận

Trong bài này, ta đã xem hai thành phần cơ bản của Java là class và object, cách dùng và lý do dùng chúng. Ta cũng giới thiệu cơ bản về kiểm soát truy cập và cách áp dụng.

Để học tiếp các khái niệm khác của Java, bước tiếp theo nên đọc về **kế thừa** (inheritance), từ khóa **`super`** và **abstract class**.

## Tóm tắt nhanh

| Khái niệm | Ý nghĩa |
|---|---|
| Class | Bản thiết kế, định nghĩa field + constructor + method |
| Object / instance | Thực thể tạo từ class lúc runtime bằng `new`, mỗi object có trạng thái riêng |
| Constructor mặc định | Chỉ tự có khi class **không** khai báo constructor nào |
| Giá trị mặc định của field | `null` cho tham chiếu, `0` cho số, `false` cho `boolean` |
| package-private | Không ghi modifier, chỉ truy cập được trong cùng package |
| `private` field + getter/setter | Đóng gói: class tự quyết field nào được đọc/sửa và theo luật gì |
