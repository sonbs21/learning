# Interface trong Java

> Nguồn: [Java Interfaces – Baeldung](https://www.baeldung.com/java-interfaces) (cập nhật lần cuối: 8/6/2026)

## 1. Tổng quan

Trong bài này, ta sẽ nói về **interface** trong Java. Ta cũng sẽ xem Java dùng interface để thực hiện **đa hình** (polymorphism) và **đa kế thừa** (multiple inheritance) như thế nào.

## 2. Interface trong Java là gì?

Trong Java, **interface là một kiểu trừu tượng chứa tập hợp các method và hằng số**. Đây là một trong những khái niệm cốt lõi của Java, dùng để đạt được trừu tượng hóa, đa hình và đa kế thừa.

Một ví dụ đơn giản về interface:

```java
public interface Electronic {

    // Hằng số
    String LED = "LED";

    // Method abstract
    int getElectricityUse();

    // Method static
    static boolean isEnergyEfficient(String electtronicType) {
        if (electtronicType.equals(LED)) {
            return true;
        }
        return false;
    }

    // Method default
    default void printDescription() {
        System.out.println("Electronic Description");
    }
}
```

> 📝 Ghi chú của người dịch: method `isEnergyEfficient` có thể viết gọn và an toàn hơn là `return LED.equals(electronicType);`. Đặt hằng số ở trước `.equals` nên truyền `null` vào sẽ không bị NPE. Đã chạy thử, `isEnergyEfficient(null)` trả về `false`. (`electtronicType` là lỗi chính tả trong bài gốc.)

Ta cài đặt interface trong một class bằng từ khóa **`implements`**.

Tiếp theo, tạo class `Computer` cài đặt interface `Electronic` vừa tạo:

```java
public class Computer implements Electronic {

    @Override
    public int getElectricityUse() {
        return 1000;
    }
}
```

> 📝 Ghi chú của người dịch: `Computer` chỉ cần cài đặt method **abstract** là `getElectricityUse()`. Nó **tự có** `printDescription()` từ method `default`. Đã chạy thử, `new Computer().printDescription()` in ra `Electronic Description`.
>
> Nhưng method **`static`** của interface **không được kế thừa**. `Computer.isEnergyEfficient("LED")` báo lỗi `cannot find symbol`. Phải gọi qua tên interface: `Electronic.isEnergyEfficient("LED")`.

### 2.1. Quy tắc khi tạo interface

Trong interface, ta được phép dùng:

- hằng số
- method abstract
- method static
- method default

Ta cũng cần nhớ:

- **không thể tạo instance** của interface trực tiếp
- interface có thể **rỗng**, không có method hay biến nào
- **không được** dùng từ khóa `final` khi định nghĩa interface, vì sẽ gây lỗi biên dịch
- mọi khai báo interface nên có access modifier `public` hoặc default. Modifier `abstract` sẽ được trình biên dịch tự thêm
- method của interface **không được** là `protected` hay `final`
- trước Java 9, method của interface không được là `private`. Java 9 bắt đầu cho phép định nghĩa method `private` trong interface
- biến của interface **mặc định là `public static final`**, và ta không được đổi visibility của chúng

> 📝 Ghi chú của người dịch: đã chạy thử hai quy tắc:
>
> ```
> final interface F { }                  // error: illegal combination of modifiers: interface and final
> interface P { protected void m(); }    // error: modifier protected not allowed here
> ```
>
> Interface rỗng gọi là **marker interface**, ví dụ `Serializable`, `Cloneable`. Nó chỉ dùng để "đánh dấu" class.
>
> Method abstract trong interface **mặc định là `public abstract`**. Vì vậy class cài đặt phải khai báo method đó là `public`, nếu bỏ `public` sẽ lỗi biên dịch.

## 3. Interface giúp ta làm được gì?

### 3.1. Chức năng hành vi

Ta dùng interface để thêm một **chức năng hành vi** nhất định mà các class **không liên quan gì đến nhau** cũng dùng được. Ví dụ, `Comparable`, `Comparator` và `Cloneable` là các interface Java mà các class không liên quan có thể cài đặt. Dưới đây là ví dụ interface `Comparator` dùng để so sánh hai instance của class `Employee`:

```java
public class Employee {

    private double salary;

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }
}

public class EmployeeSalaryComparator implements Comparator<Employee> {

    @Override
    public int compare(Employee employeeA, Employee employeeB) {
        if (employeeA.getSalary() < employeeB.getSalary()) {
            return -1;
        } else if (employeeA.getSalary() > employeeB.getSalary()) {
            return 1;
        } else {
            return 0;
        }
    }
}
```

Bài gốc có link tới bài hướng dẫn về Comparator và Comparable trong Java để đọc thêm.

> 📝 Ghi chú của người dịch: thân `compare` có thể viết một dòng là `return Double.compare(employeeA.getSalary(), employeeB.getSalary());`. Từ Java 8 thì không cần viết class riêng nữa: `Comparator<Employee> bySalary = Comparator.comparingDouble(Employee::getSalary);`.

### 3.2. Đa kế thừa

Class trong Java chỉ hỗ trợ **đơn kế thừa**. Tuy nhiên, nhờ interface, ta vẫn thực hiện được **đa kế thừa**.

Ví dụ dưới đây, class `Car` cài đặt hai interface `Fly` và `Transform`. Nhờ vậy, nó kế thừa các method `fly` và `transform`:

```java
public interface Transform {
    void transform();
}

public interface Fly {
    void fly();
}

public class Car implements Fly, Transform {

    @Override
    public void fly() {
        System.out.println("I can Fly!!");
    }

    @Override
    public void transform() {
        System.out.println("I can Transform!!");
    }
}
```

> 📝 Ghi chú của người dịch: đây là đa kế thừa **về kiểu** (một object có thể là cả `Fly` lẫn `Transform`) và **về hành vi** (qua method `default`). Interface không có field instance nên **không** có đa kế thừa **trạng thái**.
>
> Cần biết trường hợp **"kim cương"**: hai interface cùng có method `default` trùng chữ ký. Khi đó class cài đặt cả hai **bắt buộc** phải override method đó để chọn một bên. Đã chạy thử:
>
> ```java
> interface A { default void hello() { System.out.println("A"); } }
> interface B { default void hello() { System.out.println("B"); } }
> class AB implements A, B { }
> // error: types A and B are incompatible;
> //   class AB inherits unrelated defaults for hello() from types A and B
> ```
>
> Cách sửa là override và gọi rõ bên muốn dùng bằng cú pháp `A.super.hello()`:
>
> ```java
> class AB implements A, B {
>     public void hello() { A.super.hello(); }   // in ra "A"
> }
> ```

### 3.3. Đa hình

Hãy bắt đầu bằng câu hỏi: **đa hình là gì?** Đó là khả năng một object mang **nhiều hình dạng khác nhau lúc runtime**. Cụ thể hơn, đó là việc **thực thi method đã override tương ứng với kiểu thật của object** lúc runtime.

Trong Java, ta đạt được đa hình bằng interface. Ví dụ, interface `Shape` có thể mang nhiều hình dạng: nó có thể là `Circle` hoặc `Square`.

Định nghĩa interface `Shape`:

```java
public interface Shape {
    String name();
}
```

Tạo class `Circle`:

```java
public class Circle implements Shape {

    @Override
    public String name() {
        return "Circle";
    }
}
```

Và class `Square`:

```java
public class Square implements Shape {

    @Override
    public String name() {
        return "Square";
    }
}
```

Cuối cùng, hãy xem đa hình hoạt động với interface `Shape` và các cài đặt của nó. Tạo vài object `Shape`, thêm vào một `List`, rồi in tên của chúng trong vòng lặp:

```java
List<Shape> shapes = new ArrayList<>();
Shape circleShape = new Circle();
Shape squareShape = new Square();

shapes.add(circleShape);
shapes.add(squareShape);

for (Shape shape : shapes) {
    System.out.println(shape.name());
}
```

> 📝 Ghi chú của người dịch: kết quả in ra `Circle` rồi `Square`. Biến `shape` có kiểu khai báo là `Shape`, nhưng JVM gọi `name()` của **kiểu thật** của object (`Circle`/`Square`). Đó chính là đa hình. Vòng lặp không cần `if/else` hay `instanceof` nào cả.

## 4. Default method trong interface

Interface truyền thống ở Java 7 trở về trước **không có khả năng tương thích ngược**.

Nghĩa là nếu bạn có code cũ viết bằng Java 7 hoặc cũ hơn, và quyết định thêm một method abstract vào interface có sẵn, thì **mọi class đang cài đặt interface đó đều phải override method mới**. Nếu không, code sẽ hỏng.

Java 8 giải quyết vấn đề này bằng **default method**: method tùy chọn, được cài đặt sẵn ngay ở cấp interface.

> 📝 Ghi chú của người dịch: ví dụ điển hình là `Collection.stream()` và `Iterable.forEach()`. Chúng được thêm vào Java 8 dưới dạng `default`, nhờ vậy hàng triệu class `List`/`Set` tự viết trước đó không bị lỗi biên dịch.

## 5. Quy tắc kế thừa của interface

Để thực hiện đa kế thừa qua interface, ta cần nhớ vài quy tắc. Hãy xem chi tiết.

### 5.1. Interface kế thừa interface khác

Khi một interface kế thừa (`extends`) interface khác, nó **kế thừa mọi method abstract** của interface đó. Hãy tạo hai interface `HasColor` và `Shape`:

```java
public interface HasColor {
    String getColor();
}

public interface Box extends HasColor {
    int getHeight()
}
```

Ở ví dụ trên, `Box` kế thừa từ `HasColor` bằng từ khóa `extends`. Nhờ vậy, interface `Box` kế thừa `getColor`. Kết quả là `Box` giờ có hai method: `getColor` và `getHeight`. Quan trọng nhất, một concrete class cài đặt `Box` phải cài đặt method của **cả interface cha lẫn interface con**.

> 📝 Ghi chú của người dịch: bài gốc có hai lỗi nhỏ ở đây. Một là `int getHeight()` **thiếu dấu `;`**, nên sẽ lỗi biên dịch. Hai là câu dẫn nói tạo `HasColor` và `Shape`, nhưng code lại là `Box`.
>
> Một interface có thể `extends` **nhiều** interface cùng lúc, ví dụ `interface Box extends HasColor, HasSize`. Class thì chỉ `extends` được một class.

### 5.2. Abstract class cài đặt interface

Khi một abstract class cài đặt interface, nó **kế thừa mọi method abstract và default** của interface đó. Xét interface `Transform` và abstract class `Vehicle` cài đặt nó:

```java
public interface Transform {

    void transform();
    default void printSpecs(){
        System.out.println("Transform Specification");
    }
}

public abstract class Vehicle implements Transform {}
```

Trong ví dụ này, class `Vehicle` kế thừa hai method: method abstract `transform` và method default `printSpecs`.

> 📝 Ghi chú của người dịch: vì `Vehicle` là `abstract`, nó **không bắt buộc** phải cài đặt `transform()`. Trách nhiệm đó được đẩy xuống concrete subclass đầu tiên của `Vehicle` (xem bài `6 - Abstract Classes in Java.md`).

## 6. Functional Interface

Java đã có nhiều **functional interface** từ những ngày đầu, như `Comparable` (từ Java 1.2) và `Runnable` (từ Java 1.0).

Java 8 giới thiệu thêm các functional interface mới như `Predicate`, `Consumer` và `Function`. Bài gốc có link tới bài hướng dẫn về Functional Interface trong Java 8 để đọc thêm.

> 📝 Ghi chú của người dịch: **functional interface** là interface có **đúng một method abstract**, nên dùng được với **lambda**: `Runnable r = () -> System.out.println("chạy");`. Method `default`/`static` không tính vào con số đó. Annotation `@FunctionalInterface` không bắt buộc, nhưng giúp trình biên dịch báo lỗi nếu lỡ thêm method abstract thứ hai.

## 7. Kết luận

Trong bài này, ta đã xem tổng quan về interface trong Java, và cách dùng chúng để đạt được đa hình và đa kế thừa.

## Tóm tắt nhanh

| Thành phần trong interface | Modifier ngầm định | Class cài đặt có thừa hưởng không? |
|---|---|---|
| Hằng số | `public static final` | Có (truy cập được qua tên class) |
| Method abstract | `public abstract` | Phải tự cài đặt (`public`) |
| Method `default` (Java 8+) | `public` | Có, override được |
| Method `static` (Java 8+) | `public` | **Không**, gọi qua `TênInterface.method()` |
| Method `private` (Java 9+) | | Không, chỉ dùng nội bộ trong interface |
