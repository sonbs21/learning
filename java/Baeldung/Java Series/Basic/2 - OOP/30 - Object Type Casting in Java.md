# Ép kiểu object trong Java

> Nguồn: [Object Type Casting in Java – Baeldung](https://www.baeldung.com/java-type-casting) (cập nhật lần cuối: 11/5/2024)

## 1. Tổng quan

Hệ thống kiểu của Java gồm hai loại: **kiểu primitive** và **kiểu tham chiếu** (reference).

Chuyển đổi kiểu primitive đã được trình bày trong một bài khác; ở đây ta tập trung vào **ép kiểu tham chiếu** để hiểu rõ cách Java xử lý kiểu.

## 2. Primitive và Reference

Dù chuyển đổi kiểu primitive và ép kiểu biến tham chiếu trông giống nhau, chúng là hai khái niệm khá khác biệt.

Trong cả hai trường hợp, ta đều "biến" một kiểu thành kiểu khác. Nhưng nói đơn giản, biến primitive **chứa chính giá trị**, và chuyển đổi biến primitive nghĩa là **thay đổi giá trị một cách không thể đảo ngược**:

```java
double myDouble = 1.1;
int myInt = (int) myDouble;

assertNotEquals(myDouble, myInt);
```

Sau phép chuyển đổi trong ví dụ trên, biến `myInt` là `1`, và ta không thể khôi phục giá trị trước đó `1.1` từ nó.

Biến tham chiếu thì khác: biến tham chiếu chỉ **trỏ tới** object chứ không chứa bản thân object.

Và ép kiểu biến tham chiếu **không động tới object** nó trỏ tới, mà chỉ **gắn nhãn khác** cho object, mở rộng hoặc thu hẹp khả năng làm việc với nó. **Upcasting** thu hẹp danh sách method và thuộc tính dùng được trên object, còn **downcasting** có thể mở rộng nó.

Một tham chiếu giống như **cái điều khiển từ xa** của object. Điều khiển có nhiều hay ít nút tuỳ theo kiểu của nó, còn bản thân object được lưu trên heap. Khi ép kiểu, ta đổi kiểu của cái điều khiển chứ không đổi bản thân object.

> 📝 Ghi chú của người dịch: ép `double` sang `int` là **cắt bỏ phần thập phân** (truncate về phía 0), không làm tròn. Đã chạy thử: `(int) 1.1` = `1`, `(int) 1.9` = `1`, `(int) -1.9` = `-1`. Muốn làm tròn thì dùng `Math.round(...)`.

## 3. Upcasting

Ép kiểu từ subclass lên superclass gọi là **upcasting**. Thông thường, upcasting được compiler thực hiện **ngầm định**.

Upcasting gắn chặt với kế thừa, một khái niệm cốt lõi khác của Java. Việc dùng biến tham chiếu (kiểu tổng quát) để trỏ tới một kiểu cụ thể hơn là rất phổ biến. Mỗi lần làm vậy, upcasting ngầm định xảy ra.

Để minh hoạ upcasting, hãy định nghĩa class `Animal`:

```java
public class Animal {

    public void eat() {
        // ...
    }
}
```

Giờ kế thừa `Animal`:

```java
public class Cat extends Animal {

    public void eat() {
        // ...
    }

    public void meow() {
        // ...
    }
}
```

Giờ ta có thể tạo object của class `Cat` và gán nó cho biến tham chiếu kiểu `Cat`:

```java
Cat cat = new Cat();
```

Và cũng có thể gán nó cho biến tham chiếu kiểu `Animal`:

```java
Animal animal = cat;
```

Trong phép gán trên, upcasting ngầm định xảy ra.

Ta có thể làm tường minh:

```java
animal = (Animal) cat;
```

Nhưng không cần ép kiểu tường minh khi đi **lên** cây kế thừa. Compiler biết `cat` là một `Animal` và không báo lỗi gì.

Lưu ý rằng một tham chiếu có thể trỏ tới bất kỳ subtype nào của kiểu đã khai báo.

Với upcasting, ta đã giới hạn số method dùng được trên instance `Cat` nhưng không thay đổi bản thân instance. Giờ ta không thể làm gì đặc thù của `Cat`, không thể gọi `meow()` trên biến `animal`.

Dù object `Cat` vẫn là object `Cat`, gọi `meow()` sẽ gây lỗi biên dịch:

```java
// animal.meow(); The method meow() is undefined for the type Animal
```

Để gọi `meow()`, ta cần downcast `animal`, và ta sẽ làm điều này ở phần sau.

Nhưng trước hết, hãy xem upcasting mang lại gì cho ta. Nhờ upcasting, ta có thể tận dụng **đa hình** (polymorphism).

> 📝 Ghi chú của người dịch: thông báo lỗi trong comment là của Eclipse. Với `javac`, lỗi là `error: cannot find symbol ... symbol: method meow() ... location: variable animal of type Animal`.

### 3.1. Đa hình

Hãy định nghĩa một subclass khác của `Animal`, class `Dog`:

```java
public class Dog extends Animal {

    public void eat() {
        // ...
    }
}
```

Giờ ta có thể định nghĩa method `feed()` coi mọi con mèo và con chó là động vật:

```java
public class AnimalFeeder {

    public void feed(List<Animal> animals) {
        animals.forEach(animal -> {
            animal.eat();
        });
    }
}
```

Ta không muốn `AnimalFeeder` quan tâm con vật nào có trong list, `Cat` hay `Dog`. Trong method `feed()`, chúng đều là động vật.

Upcasting ngầm định xảy ra khi ta thêm object của một kiểu cụ thể vào list `animals`:

```java
List<Animal> animals = new ArrayList<>();
animals.add(new Cat());
animals.add(new Dog());
new AnimalFeeder().feed(animals);
```

Ta thêm mèo và chó, và chúng được upcast ngầm định lên kiểu `Animal`. Mỗi `Cat` là một `Animal` và mỗi `Dog` là một `Animal`. Chúng có tính **đa hình**.

> 📝 Ghi chú của người dịch: upcasting **không áp dụng cho kiểu generic**. Dù `Cat` là `Animal`, `List<Cat>` **không phải** `List<Animal>`. Truyền một `List<Cat>` vào `feed(List<Animal>)` báo lỗi: `error: incompatible types: List<Cat> cannot be converted to List<Animal>` (đã chạy thử). Muốn `feed` nhận được cả `List<Cat>` lẫn `List<Dog>`, khai báo tham số là **`List<? extends Animal>`**.

Nhân tiện, mọi object Java đều có tính đa hình, vì mỗi object ít nhất cũng là một `Object`. Ta có thể gán một instance của `Animal` cho biến tham chiếu kiểu `Object` mà compiler không phàn nàn:

```java
Object object = new Animal();
```

Đó là lý do mọi object Java ta tạo ra đều có sẵn các method của `Object`, ví dụ `toString()`.

Upcasting lên interface cũng rất phổ biến.

Ta có thể tạo interface `Mew` và cho `Cat` implement nó:

```java
public interface Mew {
    public void meow();
}

public class Cat extends Animal implements Mew {

    public void eat() {
        // ...
    }

    public void meow() {
        // ...
    }
}
```

Giờ mọi object `Cat` cũng có thể được upcast lên `Mew`:

```java
Mew mew = new Cat();
```

`Cat` là một `Mew`; upcasting hợp lệ và được thực hiện ngầm định.

Do đó, `Cat` là một `Mew`, `Animal`, `Object` và `Cat`. Nó có thể được gán cho biến tham chiếu của cả bốn kiểu trong ví dụ của ta.

### 3.2. Override

Trong ví dụ trên, method `eat()` được **override**. Điều này có nghĩa là dù `eat()` được gọi trên biến kiểu `Animal`, công việc thực sự được thực hiện bởi method của object thật, tức mèo và chó:

```java
public void feed(List<Animal> animals) {
    animals.forEach(animal -> {
        animal.eat();
    });
}
```

Nếu thêm log vào các class, ta sẽ thấy method của `Cat` và `Dog` được gọi:

```
web - 2018-02-15 22:48:49,354 [main] INFO com.baeldung.casting.Cat - cat is eating
web - 2018-02-15 22:48:49,363 [main] INFO com.baeldung.casting.Dog - dog is eating
```

Tóm lại:

- Một biến tham chiếu có thể trỏ tới object nếu object cùng kiểu với biến hoặc là subtype của nó.
- Upcasting xảy ra ngầm định.
- Mọi object Java đều có tính đa hình và có thể được đối xử như object của supertype nhờ upcasting.

> 📝 Ghi chú của người dịch: đã chạy thử với `eat()` in tên class thật (`getClass().getSimpleName()`): gọi qua biến kiểu `Animal` vẫn in `Cat is eating` và `Dog is eating`. Đây là **dynamic dispatch**: method được chọn theo **kiểu thật của object lúc runtime**, không theo kiểu của biến (xem bài 10 về overriding).

## 4. Downcasting

Nếu ta muốn dùng biến kiểu `Animal` để gọi một method chỉ có ở class `Cat` thì sao? Đây là lúc cần **downcasting**, tức ép kiểu từ superclass xuống subclass.

Hãy xem ví dụ:

```java
Animal animal = new Cat();
```

Ta biết biến `animal` đang trỏ tới một instance `Cat`. Và ta muốn gọi method `meow()` của `Cat` trên `animal`. Nhưng compiler phàn nàn rằng method `meow()` không tồn tại với kiểu `Animal`.

Để gọi `meow()`, ta cần downcast `animal` thành `Cat`:

```java
((Cat) animal).meow();
```

Cặp ngoặc bên trong cùng kiểu nằm trong đó đôi khi được gọi là **toán tử ép kiểu** (cast operator). Lưu ý rằng cặp ngoặc bên ngoài cũng cần thiết để code biên dịch được.

Hãy viết lại ví dụ `AnimalFeeder` ở trên với method `meow()`:

```java
public class AnimalFeeder {

    public void feed(List<Animal> animals) {
        animals.forEach(animal -> {
            animal.eat();
            if (animal instanceof Cat) {
                ((Cat) animal).meow();
            }
        });
    }
}
```

Giờ ta truy cập được mọi method có ở class `Cat`. Xem log để chắc rằng `meow()` thực sự được gọi:

```
web - 2018-02-16 18:13:45,445 [main] INFO com.baeldung.casting.Cat - cat is eating
web - 2018-02-16 18:13:45,454 [main] INFO com.baeldung.casting.Cat - meow
web - 2018-02-16 18:13:45,455 [main] INFO com.baeldung.casting.Dog - dog is eating
```

Lưu ý rằng trong ví dụ trên, ta chỉ thử downcast những object thực sự là instance của `Cat`. Để làm vậy, ta dùng toán tử `instanceof`.

> 📝 Ghi chú của người dịch: cặp ngoặc ngoài cần thiết vì toán tử `.` (gọi method) có độ ưu tiên **cao hơn** toán tử ép kiểu: `(Cat) animal.meow()` được hiểu là `(Cat) (animal.meow())`, tức gọi `meow()` trên `Animal` trước, nên lỗi biên dịch.

### 4.1. Toán tử `instanceof`

Ta thường dùng toán tử `instanceof` trước khi downcast để kiểm tra object có thuộc kiểu cụ thể không:

```java
if (animal instanceof Cat) {
    ((Cat) animal).meow();
}
```

> 📝 Ghi chú của người dịch: từ Java 16, viết gọn bằng pattern matching (bài 28): `if (animal instanceof Cat cat) { cat.meow(); }`. Kiểm tra và ép kiểu trong một bước, không lặp tên kiểu hai lần.

### 4.2. `ClassCastException`

Nếu ta không kiểm tra kiểu bằng toán tử `instanceof`, compiler cũng không phàn nàn. Nhưng lúc runtime sẽ có exception.

Để minh hoạ, hãy bỏ toán tử `instanceof` khỏi code trên:

```java
public void uncheckedFeed(List<Animal> animals) {
    animals.forEach(animal -> {
        animal.eat();
        ((Cat) animal).meow();
    });
}
```

Code này biên dịch không vấn đề gì. Nhưng nếu chạy, ta sẽ thấy exception:

```
java.lang.ClassCastException: com.baeldung.casting.Dog cannot be cast to com.baeldung.casting.Cat
```

Nghĩa là ta đang cố chuyển một object là instance của `Dog` thành instance `Cat`.

`ClassCastException` luôn được ném lúc runtime nếu kiểu ta downcast tới không khớp với kiểu của object thật.

Lưu ý rằng nếu ta cố downcast sang một kiểu không liên quan, compiler sẽ không cho phép:

```java
Animal animal;
String s = (String) animal;
```

Compiler báo "Cannot cast from Animal to String."

Để code biên dịch được, cả hai kiểu phải nằm trong cùng một cây kế thừa.

Tóm lại:

- Downcasting là cần thiết để truy cập các member đặc thù của subclass.
- Downcasting được thực hiện bằng toán tử ép kiểu.
- Để downcast an toàn, ta cần toán tử `instanceof`.
- Nếu object thật không khớp với kiểu ta downcast tới, `ClassCastException` sẽ được ném lúc runtime.

> 📝 Ghi chú của người dịch:
> - Thông báo `ClassCastException` trong bài là định dạng cũ (Java 8). Trên JDK 21, thông báo chi tiết hơn (đã chạy thử, các class lồng trong class `C`):
>   ```
>   class C$Dog cannot be cast to class C$Cat (C$Dog and C$Cat are in unnamed module of loader 'app')
>   ```
> - "Cannot cast from Animal to String" là thông báo của Eclipse. Với `javac`: `error: incompatible types: Animal cannot be converted to String` (đã chạy thử).
> - Câu "hai kiểu phải cùng cây kế thừa" chỉ đúng với **hai class**. Ép sang **interface** thì biên dịch được dù không có quan hệ, miễn class nguồn không `final`: `(Runnable) animal` biên dịch bình thường rồi ném `ClassCastException` lúc chạy (đã chạy thử). Lý do giống như với `instanceof` ở bài 28: một subclass nào đó của `Animal` có thể implement `Runnable`.

## 5. Method `cast()`

Có một cách khác để ép kiểu object, dùng các method của `Class`:

```java
public void whenDowncastToCatWithCastMethod_thenMeowIsCalled() {
    Animal animal = new Cat();
    if (Cat.class.isInstance(animal)) {
        Cat cat = Cat.class.cast(animal);
        cat.meow();
    }
}
```

Trong ví dụ trên, hai method `cast()` và `isInstance()` được dùng thay cho toán tử ép kiểu và toán tử `instanceof` tương ứng.

Dùng `cast()` và `isInstance()` với kiểu generic là việc phổ biến.

Hãy tạo class `AnimalFeederGeneric<T>` với method `feed()` chỉ "cho ăn" một loại động vật, mèo hoặc chó, tuỳ theo giá trị của tham số kiểu:

```java
public class AnimalFeederGeneric<T> {
    private Class<T> type;

    public AnimalFeederGeneric(Class<T> type) {
        this.type = type;
    }

    public List<T> feed(List<Animal> animals) {
        List<T> list = new ArrayList<T>();
        animals.forEach(animal -> {
            if (type.isInstance(animal)) {
                T objAsType = type.cast(animal);
                list.add(objAsType);
            }
        });
        return list;
    }

}
```

Method `feed()` kiểm tra từng con vật và chỉ trả về những con là instance của `T`.

Lưu ý rằng instance `Class` cũng phải được truyền vào class generic, vì ta không thể lấy nó từ tham số kiểu `T`. Trong ví dụ, ta truyền nó qua constructor.

Hãy cho `T` là `Cat` và kiểm tra method chỉ trả về mèo:

```java
@Test
public void whenParameterCat_thenOnlyCatsFed() {
    List<Animal> animals = new ArrayList<>();
    animals.add(new Cat());
    animals.add(new Dog());
    AnimalFeederGeneric<Cat> catFeeder
      = new AnimalFeederGeneric<Cat>(Cat.class);
    List<Cat> fedAnimals = catFeeder.feed(animals);

    assertTrue(fedAnimals.size() == 1);
    assertTrue(fedAnimals.get(0) instanceof Cat);
}
```

> 📝 Ghi chú của người dịch:
> - Lý do phải truyền `Class<T>`: do **type erasure**, lúc runtime không còn thông tin `T` là gì, nên không viết được `animal instanceof T` (lỗi `Object cannot be safely cast to T`, xem bài 28). Đối tượng `Class<T>` (còn gọi là *type token*) mang thông tin kiểu đó tới runtime.
> - `assertTrue(fedAnimals.size() == 1)` khi thất bại chỉ báo "expected true"; `assertEquals(1, fedAnimals.size())` cho thông báo rõ hơn. Còn `get(0) instanceof Cat` luôn đúng vì kiểu của list đã là `List<Cat>`.
> - Thân method `feed` có thể viết gọn: `return animals.stream().filter(type::isInstance).map(type::cast).toList();`

## 6. Kết luận

Trong bài hướng dẫn nền tảng này, ta đã tìm hiểu upcasting, downcasting, cách dùng chúng, và cách các khái niệm này giúp ta tận dụng đa hình.

## Tóm tắt nhanh

| Khái niệm | Hướng | Cần viết cast? | Rủi ro (JDK 21, đã chạy thử) |
|---|---|---|---|
| Ép primitive (`(int) 1.9`) | | Có, khi thu hẹp | Mất dữ liệu: cắt phần thập phân → `1` |
| Upcasting | Con → cha / interface | Không (ngầm định) | Không có; chỉ mất quyền gọi method riêng của con |
| Downcasting | Cha → con | Có: `((Cat) animal)` | `ClassCastException` nếu object thật không phải `Cat` |
| Ép giữa hai class khác nhánh | | | Lỗi biên dịch `incompatible types` |
| Ép class (không `final`) sang interface | | Có | Biên dịch được, có thể `ClassCastException` lúc chạy |
| `Class.isInstance` / `Class.cast` | | | Dùng khi kiểu chỉ biết lúc runtime (generic + type token) |
| Generic | `List<Cat>` → `List<Animal>` | | Không được; dùng `List<? extends Animal>` |

Ép kiểu tham chiếu không thay đổi object, chỉ thay đổi "cái điều khiển" dùng để truy cập nó; method được gọi vẫn theo kiểu thật của object (dynamic dispatch).
