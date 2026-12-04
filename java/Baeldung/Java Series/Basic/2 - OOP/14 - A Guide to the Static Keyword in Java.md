# Hướng dẫn về từ khóa `static` trong Java

> Nguồn: [A Guide to the Static Keyword in Java – Baeldung](https://www.baeldung.com/java-static) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

Trong bài này, ta sẽ tìm hiểu chi tiết từ khóa **`static`** của Java. Từ khóa `static` nghĩa là một thành viên (như field hay method) **thuộc về chính class**, chứ không thuộc về instance cụ thể nào của class đó. Nhờ vậy, ta có thể truy cập thành viên `static` **mà không cần tạo object**.

Ta sẽ bắt đầu bằng việc bàn về khác biệt giữa field/method `static` và non-static. Sau đó ta sẽ xem class và khối code `static`, và giải thích vì sao không thể truy cập thành phần non-static từ ngữ cảnh `static`.

## 2. Field `static` (biến class)

Trong Java, khi khai báo một field là `static`, **đúng một bản sao** của field đó được tạo ra và **dùng chung** cho mọi instance của class.

Dù ta tạo bao nhiêu object từ class đó, cũng **luôn chỉ có một bản sao** của field `static`. Giá trị của field `static` được chia sẻ giữa mọi object của cùng class. Về mặt bộ nhớ, biến `static` được lưu trong **heap**.

Tưởng tượng một class có vài biến instance, mỗi object mới tạo ra có bản sao riêng của các biến đó. Nhưng nếu muốn một biến **đếm số object đã tạo**, ta dùng biến `static`. Khi đó bộ đếm sẽ tăng lên mỗi khi có object mới:

```java
public class Car {
    private String name;
    private String engine;

    public static int numberOfCars;

    public Car(String name, String engine) {
        this.name = name;
        this.engine = engine;
        numberOfCars++;
    }

    // getter và setter
}
```

Kết quả là biến `static` `numberOfCars` sẽ tăng mỗi lần ta tạo instance `Car`. Hãy tạo hai object `Car` và kỳ vọng bộ đếm có giá trị 2:

```java
@Test
public void whenNumberOfCarObjectsInitialized_thenStaticCounterIncreases() {
    new Car("Jaguar", "V8");
    new Car("Bugatti", "W16");

    assertEquals(2, Car.numberOfCars);
}
```

> 📝 Ghi chú của người dịch: test này **dễ vỡ**. Biến `static` sống suốt vòng đời của class trong JVM, nên nếu một test khác (chạy trước, cùng JVM) cũng tạo `Car`, bộ đếm sẽ lớn hơn 2 và test fail. Đây là lý do chung khiến **trạng thái `static` thay đổi được** (mutable static state) bị coi là khó test.
>
> Thêm nữa, `numberOfCars++` **không an toàn đa luồng** (đọc, cộng, ghi là ba bước tách rời). Nếu tạo `Car` từ nhiều thread, nên dùng `AtomicInteger`. Ngoài ra, để field `public static` không `final` cho phép mọi nơi sửa tùy ý, phá vỡ đóng gói.

Như ta thấy, field `static` hữu ích khi:

- giá trị của biến **độc lập với các object**
- giá trị cần được **chia sẻ giữa mọi object**

Cuối cùng, cần biết rằng field `static` có thể truy cập **qua instance** (ví dụ `ford.numberOfCars++`) hoặc **trực tiếp qua class** (ví dụ `Car.numberOfCars++`). **Nên dùng cách sau**, vì nó cho thấy rõ đây là biến của class chứ không phải biến instance.

## 3. Method `static` (method class)

Giống field `static`, method `static` cũng **thuộc về class** chứ không thuộc về object. Vì vậy ta gọi được chúng mà không cần tạo instance. Thường ta dùng method `static` cho các thao tác **không phụ thuộc vào việc tạo instance**.

Ví dụ, ta có thể dùng method `static` để chia sẻ code cho mọi instance của class:

```java
static void setNumberOfCars(int numberOfCars) {
    Car.numberOfCars = numberOfCars;
}
```

Ngoài ra, ta có thể dùng method `static` để tạo các **class tiện ích** (utility/helper class). Ví dụ phổ biến là `Collections`, `Math` của JDK, `StringUtils` của Apache, và `CollectionUtils` của Spring Framework.

Giống field `static`, method `static` **không thể bị override**. Đó là vì method `static` trong Java được xác định **lúc biên dịch**, còn method overriding thuộc về **đa hình lúc runtime**.

> 📝 Ghi chú của người dịch: method `static` cùng chữ ký ở lớp con chỉ **che** (hide) method của lớp cha. Xem ví dụ đã chạy thử `first.msg()` và `second.msg()` ở bài `8 - Guide to Inheritance in Java.md`, mục 6.2.

Các tổ hợp sau giữa method/biến instance và method/biến class là hợp lệ:

- method instance truy cập trực tiếp được **cả** method instance lẫn biến instance
- method instance cũng truy cập trực tiếp được biến `static` và method `static`
- method `static` truy cập được mọi biến `static` và method `static` khác
- method `static` **không** truy cập trực tiếp được biến instance và method instance. Chúng cần **tham chiếu tới một object** mới làm được.

## 4. Khối code `static`

Thường ta khởi tạo biến `static` ngay khi khai báo. Tuy nhiên, nếu việc khởi tạo cần **logic nhiều câu lệnh**, ta có thể dùng **khối `static`**.

Ví dụ, khởi tạo một `List` với vài giá trị định sẵn bằng khối `static`:

```java
public class StaticBlockDemo {
    public static List<String> ranks = new LinkedList<>();

    static {
        ranks.add("Lieutenant");
        ranks.add("Captain");
        ranks.add("Major");
    }

    static {
        ranks.add("Colonel");
        ranks.add("General");
    }
}
```

Như ta thấy, không thể khởi tạo một `List` với tất cả giá trị ban đầu ngay khi khai báo. Đó là lý do ta dùng khối `static` ở đây.

> 📝 Ghi chú của người dịch: câu trên **không còn đúng**. Ta hoàn toàn khởi tạo được ngay khi khai báo:
>
> ```java
> public static List<String> ranks =
>     new LinkedList<>(List.of("Lieutenant", "Captain", "Major", "Colonel", "General"));
> ```
>
> Đã chạy thử, kết quả là `[Lieutenant, Captain, Major, Colonel, General]`. `List.of` có từ Java 9, còn trước đó có thể dùng `Arrays.asList(...)`. Khối `static` thực sự cần khi có **logic phức tạp**: vòng lặp, đọc file cấu hình, hoặc bắt checked exception.

Một class có thể có **nhiều** thành viên `static`. JVM sẽ xử lý field `static` và khối `static` **theo thứ tự khai báo**. Tóm lại, lý do chính để dùng khối `static` là:

- khởi tạo biến `static` cần thêm logic ngoài phép gán
- khởi tạo biến `static` có xử lý exception tùy chỉnh

> 📝 Ghi chú của người dịch: xem thứ tự chạy khối `static` (đã chạy thử) ở bài `5 - A Guide to Java Initialization.md`, mục 8. Lưu ý: nếu khối `static` ném exception, class đó sẽ **hỏng vĩnh viễn** trong JVM. Lần đầu gặp `ExceptionInInitializerError`, các lần sau gặp `NoClassDefFoundError`.

## 5. Static nested class

Java cho phép tạo class bên trong class. Cách này giúp gom các thành phần dùng chung vào một chỗ, giữ code gọn gàng và dễ đọc hơn.

Nhìn chung, kiến trúc **nested class** (class lồng nhau) chia làm hai loại:

- nested class khai báo `static` gọi là **static nested class**
- nested class non-static gọi là **inner class**

Khác biệt chính giữa hai loại là: inner class truy cập được **mọi thành viên** của class bao ngoài (kể cả `private`), còn static nested class chỉ truy cập được **thành viên `static`** của class ngoài.

> 📝 Ghi chú của người dịch: nói chính xác hơn, static nested class **cũng thấy được thành viên `private`** của class ngoài, kể cả thành viên instance, nhưng phải **thông qua một tham chiếu tới object**. Đó là vì nó **không có** tham chiếu ngầm `Outer.this` như inner class. Ví dụ `Pizza` bên dưới đọc `new Pizza().isThinCrust`, một field `private` non-static, ngay trong static nested class.

Static nested class hoạt động **giống hệt class top-level**, chỉ là được đặt bên trong class duy nhất sẽ dùng nó, để đóng gói tiện hơn.

Ví dụ, ta có thể dùng static nested class để cài đặt **singleton pattern**:

```java
public class Singleton {
    private Singleton() {}

    private static class SingletonHolder {
        public static final Singleton instance = new Singleton();
    }

    public static Singleton getInstance() {
        return SingletonHolder.instance;
    }
}
```

Ta dùng cách này vì nó **không cần đồng bộ hóa** (synchronization) và dễ học, dễ cài đặt.

> 📝 Ghi chú của người dịch: cách này gọi là **Initialization-on-demand holder**. Nó an toàn đa luồng mà không cần `synchronized` nhờ JVM đảm bảo **việc khởi tạo class chỉ xảy ra một lần** và có khóa. Nó cũng **lười** (lazy): `SingletonHolder` chỉ được nạp khi `getInstance()` được gọi lần đầu.

Ngoài ra, ta có thể dùng static nested class để minh họa khả năng nhìn thấy nhau giữa class cha và thành viên lồng bên trong, theo cả hai chiều:

```java
public class Pizza {

    private static String cookedCount;
    private boolean isThinCrust;

    public static class PizzaSalesCounter {

        private static String orderedCount;
        public static String deliveredCount;

        PizzaSalesCounter() {
            System.out.println("Static field of enclosing class is "
              + Pizza.cookedCount);
            System.out.println("Non-static field of enclosing class is "
              + new Pizza().isThinCrust);
        }
    }

    Pizza() {
        System.out.println("Non private static field of static class is "
          + PizzaSalesCounter.deliveredCount);
        System.out.println("Private static field of static class is "
          + PizzaSalesCounter.orderedCount);
    }

    public static void main(String[] a) {
        new Pizza.PizzaSalesCounter();
    }
}
```

Kết quả khi chạy method `main`:

```
Static field of enclosing class is null
Non private static field of static class is null
Private static field of static class is null
Non-static field of enclosing class is false
```

> 📝 Ghi chú của người dịch: đã chạy thử, kết quả **khớp**. Để ý thứ tự: dòng 2 và 3 in ra **giữa** dòng 1 và dòng 4, vì biểu thức `new Pizza()` ở dòng 4 phải chạy constructor `Pizza()` (in ra 2 dòng) **trước khi** `println` của dòng 4 thực thi.

Về cơ bản, static nested class **không truy cập được thành viên instance** của class ngoài, trừ khi qua tham chiếu tới một object. Lý do chính để dùng static nested class là:

- gom các class chỉ dùng ở một nơi giúp **tăng tính đóng gói**
- đưa code lại gần nơi duy nhất dùng nó, giúp **dễ đọc** và **dễ bảo trì** hơn
- nếu nested class **không cần** truy cập thành viên instance của class ngoài, tốt hơn nên khai báo nó là `static`. Như vậy ta không gắn nó với class ngoài, và chúng sẽ không cần bộ nhớ heap hay stack.

> 📝 Ghi chú của người dịch: ý cuối nói hơi quá. Object của static nested class **vẫn nằm trên heap** như mọi object khác. Ý đúng là: **inner class** (non-static) giữ một **tham chiếu ẩn** tới object class ngoài. Nếu object inner sống lâu (ví dụ được đưa vào một cache hay listener), nó **giữ object ngoài không bị thu gom**, gây rò rỉ bộ nhớ. Static nested class không có tham chiếu ẩn đó, nên **nhẹ hơn** (bớt một field) và không gây rò rỉ kiểu này. Quy tắc chung: **mặc định viết `static`**, chỉ bỏ `static` khi thật sự cần `Outer.this`.

## 6. Hiểu lỗi "Non-static variable"

Lỗi **"Non-static variable cannot be referenced from a static context"** xảy ra khi một biến non-static được dùng trong ngữ cảnh `static`. Như đã thấy, JVM nạp biến `static` lúc **nạp class**, và chúng thuộc về class. Ngược lại, ta cần tạo object mới tham chiếu được biến non-static.

Vì vậy trình biên dịch báo lỗi, vì cần có object mới gọi hay dùng được biến non-static.

Giờ đã biết nguyên nhân, hãy minh họa bằng ví dụ:

```java
public class MyClass {
    int instanceVariable = 0;

    public static void staticMethod() {
        System.out.println(instanceVariable);
    }

    public static void main(String[] args) {
        MyClass.staticMethod();
    }
}
```

Như ta thấy, ta đã dùng `instanceVariable`, một biến non-static, bên trong method `static` `staticMethod()`. Kết quả là ta gặp lỗi **Non-static variable cannot be referenced from a static context**.

> 📝 Ghi chú của người dịch: lỗi này hay gặp nhất ở **`main`**, vì `main` là `static`. Người mới hay viết field rồi dùng thẳng trong `main`. Hai cách sửa: tạo object rồi dùng `new MyClass().instanceVariable`, hoặc (nếu thật sự hợp lý) khai báo field là `static`.

## 7. Kết luận

Trong bài này, ta đã thấy từ khóa `static` hoạt động thực tế, và bàn về các lý do chính để dùng field, method, khối và nested class `static`.

Cuối cùng, ta đã biết nguyên nhân khiến trình biên dịch báo lỗi **"Non-static variable cannot be referenced from a static context"**.

## Tóm tắt nhanh

| Thành phần `static` | Thuộc về | Dùng khi nào | Lưu ý |
|---|---|---|---|
| Field | Class (1 bản duy nhất) | Hằng số, bộ đếm, cache dùng chung | Mutable static khó test, cần lo đa luồng |
| Method | Class | Tiện ích không cần trạng thái object, factory method | Không override được, chỉ hide |
| Khối `static` | Class | Khởi tạo phức tạp, cần try/catch | Chạy 1 lần khi nạp class |
| Static nested class | Class ngoài (về mặt tên) | Class phụ chỉ dùng bên trong, builder, holder | Không có `Outer.this`, nên dùng mặc định |
