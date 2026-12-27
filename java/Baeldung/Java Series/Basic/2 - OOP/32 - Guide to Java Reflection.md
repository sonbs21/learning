# Hướng dẫn Java Reflection

> Nguồn: [Guide to Java Reflection – Baeldung](https://www.baeldung.com/java-reflection) (cập nhật lần cuối: 16/1/2024)

> 📝 Ghi chú của người dịch (đọc trước): mình đã dựng lại toàn bộ các class `Eating`, `Locomotion`, `Animal`, `Goat`, `Bird` trong package `com.baeldung.reflection`, tự viết phần constructor/getter/setter mà bài lược bỏ, rồi chạy các phép kiểm tra trên JDK 21 bằng `main` thường (không chạy JUnit). Lưu ý chung: hầu hết các test trong bài gọi `Class.forName(...)`, `getConstructor(...)`, `newInstance(...)`… vốn ném **checked exception**, nhưng các method test không khai báo `throws Exception`, nên **không biên dịch được** nếu chép nguyên. Cần thêm `throws Exception` vào chữ ký từng test.

## 1. Tổng quan

Trong bài này, ta sẽ tìm hiểu **Java reflection**, cơ chế cho phép **xem xét và/hoặc sửa đổi các thuộc tính lúc runtime** của class, interface, field và method. Nó đặc biệt hữu ích khi ta **không biết tên** của chúng lúc biên dịch.

Ngoài ra, bằng reflection ta có thể tạo object mới, gọi method, và đọc hoặc ghi giá trị field.

## 2. Cài đặt project

Để dùng Java reflection, ta không cần thêm jar đặc biệt, cấu hình đặc biệt hay dependency Maven nào. JDK có sẵn một nhóm class trong package **`java.lang.reflect`** dành riêng cho mục đích này.

Vì vậy, ta chỉ cần import như sau:

```java
import java.lang.reflect.*;
```

Và thế là xong.

Để truy cập thông tin class, method và field của một instance, ta gọi method **`getClass`**, trả về đối tượng biểu diễn class lúc runtime của object đó. Object `Class` trả về cung cấp các method để truy cập thông tin về class.

## 3. Ví dụ đơn giản

Để làm quen, ta xem một ví dụ rất cơ bản: xem xét các field của một object Java đơn giản lúc runtime.

Hãy tạo class `Person` đơn giản chỉ có hai field `name`, `age` và không có method nào.

Đây là class `Person`:

```java
public class Person {
    private String name;
    private int age;
}
```

Giờ ta dùng Java reflection để tìm tên của mọi field trong class này.

Để thấy sức mạnh của reflection, hãy tạo object `Person` và dùng `Object` làm kiểu tham chiếu:

```java
@Test
public void givenObject_whenGetsFieldNamesAtRuntime_thenCorrect() {
    Object person = new Person();
    Field[] fields = person.getClass().getDeclaredFields();

    List<String> actualFieldNames = getFieldNames(fields);

    assertTrue(Arrays.asList("name", "age")
      .containsAll(actualFieldNames));
}
```

Test này cho thấy ta lấy được mảng các object `Field` từ object `person`, ngay cả khi tham chiếu tới object là kiểu cha của nó.

Trong ví dụ trên, ta chỉ quan tâm tới tên các field. Nhưng còn làm được nhiều hơn thế, và ta sẽ thấy ví dụ ở các phần sau.

Để ý cách ta dùng một method trợ giúp để lấy tên field.

Code rất đơn giản:

```java
private static List<String> getFieldNames(Field[] fields) {
    List<String> fieldNames = new ArrayList<>();
    for (Field field : fields)
      fieldNames.add(field.getName());
    return fieldNames;
}
```

> 📝 Ghi chú của người dịch:
> - Phép kiểm tra `Arrays.asList("name", "age").containsAll(actual)` chỉ kiểm tra "mọi field tìm được đều nằm trong `{name, age}`". Nếu `getDeclaredFields()` trả về mảng **rỗng**, test vẫn qua. Kiểm tra chặt hơn là so sánh cả hai chiều, hoặc `assertEquals(Set.of("name", "age"), new HashSet<>(actual))`.
> - Javadoc của `getDeclaredFields()` nói rõ các phần tử **không theo thứ tự nào cả**; đừng viết test phụ thuộc thứ tự.
> - Viết gọn: `Arrays.stream(fields).map(Field::getName).toList()`.

## 4. Các trường hợp dùng Java Reflection

Trước khi đi vào các tính năng của Java reflection, hãy bàn về vài cách dùng phổ biến. Java reflection cực kỳ mạnh mẽ và có thể hữu ích theo nhiều cách.

Ví dụ, trong nhiều trường hợp, ta có quy ước đặt tên cho bảng database. Ta có thể thêm tiền tố `tbl_` cho tên bảng để đồng nhất, nên bảng chứa dữ liệu sinh viên tên là `tbl_student_data`.

Trong những trường hợp như vậy, ta có thể đặt tên object Java chứa dữ liệu sinh viên là `Student` hoặc `StudentData`. Rồi theo mô hình CRUD, ta có một điểm vào cho mỗi thao tác, nên thao tác Create chỉ nhận một tham số `Object`.

Sau đó ta dùng reflection để lấy tên object và tên các field. Lúc này, ta có thể ánh xạ dữ liệu này vào một bảng DB và gán giá trị field của object vào các cột DB tương ứng.

> 📝 Ghi chú của người dịch: đây chính là cách các framework như **Hibernate/JPA**, **Jackson**, **Spring** (dependency injection), **JUnit** (tìm method có `@Test`) hoạt động bên dưới. Trong code ứng dụng thông thường, nên **hạn chế** dùng reflection trực tiếp: mất kiểm tra kiểu lúc biên dịch, chậm hơn gọi trực tiếp, phá vỡ đóng gói, và dễ hỏng khi refactor (đổi tên field thì chuỗi `"walks"` không tự đổi theo).

## 5. Xem xét class Java

Trong phần này, ta sẽ tìm hiểu thành phần cơ bản nhất của Java Reflection API. Như đã nói, object `Class` cho ta truy cập chi tiết bên trong của bất kỳ object nào.

Ta sẽ xem các chi tiết như tên class, modifier, field, method, interface được implement, v.v.

### 5.1. Chuẩn bị

Để nắm vững reflection API áp dụng cho class và có ví dụ đa dạng, hãy tạo abstract class `Animal` implement interface `Eating`. Interface này định nghĩa hành vi ăn của mọi object `Animal` cụ thể ta tạo.

Đầu tiên, đây là interface `Eating`:

```java
public interface Eating {
    String eats();
}
```

Và đây là abstract class `Animal` implement interface `Eating`:

```java
public abstract class Animal implements Eating {

    public static String CATEGORY = "domestic";
    private String name;

    protected abstract String getSound();

    // constructor, standard getters and setters omitted
}
```

Hãy tạo thêm interface `Locomotion` mô tả cách con vật di chuyển:

```java
public interface Locomotion {
    String getLocomotion();
}
```

Giờ ta tạo class cụ thể `Goat` kế thừa `Animal` và implement `Locomotion`.

Vì superclass implement `Eating`, `Goat` cũng phải cài đặt các method của interface đó:

```java
public class Goat extends Animal implements Locomotion {

    @Override
    protected String getSound() {
        return "bleat";
    }

    @Override
    public String getLocomotion() {
        return "walks";
    }

    @Override
    public String eats() {
        return "grass";
    }

    // constructor omitted
}
```

Từ đây trở đi, ta sẽ dùng Java reflection để xem xét các khía cạnh của object Java xuất hiện trong các class và interface ở trên.

> 📝 Ghi chú của người dịch: `public static String CATEGORY` (không `final`) là một **biến toàn cục mutable**, ai cũng gán lại được. Trong code thật nên là `public static final`. Bài để vậy có lẽ để minh hoạ việc đọc field static ở mục 7.

### 5.2. Tên class

Hãy bắt đầu bằng việc lấy tên của object từ `Class`:

```java
@Test
public void givenObject_whenGetsClassName_thenCorrect() {
    Object goat = new Goat("goat");
    Class<?> clazz = goat.getClass();

    assertEquals("Goat", clazz.getSimpleName());
    assertEquals("com.baeldung.reflection.Goat", clazz.getName());
    assertEquals("com.baeldung.reflection.Goat", clazz.getCanonicalName());
}
```

Lưu ý rằng method `getSimpleName` của `Class` trả về tên cơ bản của object như trong khai báo. Còn hai method kia trả về **tên đầy đủ** (fully qualified) của class, gồm cả package.

Hãy xem cách tạo object của class `Goat` khi chỉ biết tên đầy đủ của nó:

```java
@Test
public void givenClassName_whenCreatesObject_thenCorrect(){
    Class<?> clazz = Class.forName("com.baeldung.reflection.Goat");

    assertEquals("Goat", clazz.getSimpleName());
    assertEquals("com.baeldung.reflection.Goat", clazz.getName());
    assertEquals("com.baeldung.reflection.Goat", clazz.getCanonicalName());
}
```

Để ý rằng tên ta truyền vào method static `forName` phải gồm thông tin package. Nếu không, ta sẽ nhận `ClassNotFoundException`.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: ba tên đều khớp với bài (`Goat`, `com.baeldung.reflection.Goat` ×2).
> - Tên test nói "CreatesObject" nhưng test này **không tạo object nào**; `Class.forName` chỉ **nạp class** (và chạy khối static). Tạo object thật xem mục 6.
> - `getName()` và `getCanonicalName()` chỉ trùng nhau với class top-level. Với class lồng, `getName()` dùng `$` (`Outer$Inner`) còn `getCanonicalName()` dùng `.` (`Outer.Inner`), và `Class.forName` cần dạng `$` (xem ghi chú ở bài 25).

### 5.3. Modifier của class

Ta xác định các modifier của một class bằng cách gọi method `getModifiers`, trả về một số nguyên. Mỗi modifier là một **bit cờ** được bật hoặc tắt.

Class `java.lang.reflect.Modifier` cung cấp các method static để phân tích số nguyên trả về, kiểm tra sự có mặt của một modifier cụ thể.

Hãy xác nhận modifier của một số class đã định nghĩa ở trên:

```java
@Test
public void givenClass_whenRecognisesModifiers_thenCorrect() {
    Class<?> goatClass = Class.forName("com.baeldung.reflection.Goat");
    Class<?> animalClass = Class.forName("com.baeldung.reflection.Animal");

    int goatMods = goatClass.getModifiers();
    int animalMods = animalClass.getModifiers();

    assertTrue(Modifier.isPublic(goatMods));
    assertTrue(Modifier.isAbstract(animalMods));
    assertTrue(Modifier.isPublic(animalMods));
}
```

Ta có thể xem modifier của bất kỳ class nào nằm trong file jar thư viện mà ta import vào project.

Trong đa số trường hợp, ta có thể cần dùng cách `forName` thay vì tạo instance đầy đủ, vì việc đó sẽ tốn kém với các class nặng bộ nhớ.

> 📝 Ghi chú của người dịch: `Modifier.toString(mods)` in ra dạng chữ cho dễ đọc, ví dụ `"public abstract"`. Lưu ý `Class.forName(name)` mặc định **khởi tạo** class (chạy khối `static` và gán field static), nên không phải lúc nào cũng "rẻ". Dùng `Goat.class` hoặc `Class.forName(name, false, loader)` nếu chỉ cần metadata.

### 5.4. Thông tin package

Bằng Java reflection, ta cũng lấy được thông tin package của bất kỳ class hay object nào. Dữ liệu này nằm trong class `Package`, được trả về khi gọi method `getPackage` trên object `Class`.

Hãy chạy test lấy tên package:

```java
@Test
public void givenClass_whenGetsPackageInfo_thenCorrect() {
    Goat goat = new Goat("goat");
    Class<?> goatClass = goat.getClass();
    Package pkg = goatClass.getPackage();

    assertEquals("com.baeldung.reflection", pkg.getName());
}
```

> 📝 Ghi chú của người dịch: đã chạy thử, ra `com.baeldung.reflection`. Từ Java 9 có `getPackageName()` trả thẳng `String`, tiện hơn và không bao giờ `null` (class trong default package cho chuỗi rỗng).

### 5.5. Superclass

Ta cũng lấy được superclass của bất kỳ class Java nào bằng Java reflection.

Trong nhiều trường hợp, đặc biệt khi dùng class của thư viện hay class có sẵn của Java, ta có thể không biết trước superclass của object đang dùng. Mục này cho thấy cách lấy thông tin đó.

Hãy xác định superclass của `Goat`.

Ngoài ra, ta cũng cho thấy class `java.lang.String` là subclass của class `java.lang.Object`:

```java
@Test
public void givenClass_whenGetsSuperClass_thenCorrect() {
    Goat goat = new Goat("goat");
    String str = "any string";

    Class<?> goatClass = goat.getClass();
    Class<?> goatSuperClass = goatClass.getSuperclass();

    assertEquals("Animal", goatSuperClass.getSimpleName());
    assertEquals("Object", str.getClass().getSuperclass().getSimpleName());
}
```

### 5.6. Interface được implement

Bằng Java reflection, ta cũng lấy được danh sách interface mà một class implement.

Hãy lấy các interface mà class `Goat` và abstract class `Animal` implement:

```java
@Test
public void givenClass_whenGetsImplementedInterfaces_thenCorrect(){
    Class<?> goatClass = Class.forName("com.baeldung.reflection.Goat");
    Class<?> animalClass = Class.forName("com.baeldung.reflection.Animal");

    Class<?>[] goatInterfaces = goatClass.getInterfaces();
    Class<?>[] animalInterfaces = animalClass.getInterfaces();

    assertEquals(1, goatInterfaces.length);
    assertEquals(1, animalInterfaces.length);
    assertEquals("Locomotion", goatInterfaces[0].getSimpleName());
    assertEquals("Eating", animalInterfaces[0].getSimpleName());
}
```

Qua các assertion, ta thấy mỗi class chỉ implement đúng một interface. Xem tên các interface này, ta thấy `Goat` implement `Locomotion` và `Animal` implement `Eating`, đúng như trong code.

Ta thấy `Goat` là subclass của abstract class `Animal` và cài đặt method `eats()` của interface. Như vậy, `Goat` cũng implement interface `Eating`.

Vì vậy, cần lưu ý rằng chỉ những interface mà class **khai báo tường minh** bằng từ khoá `implements` mới xuất hiện trong mảng trả về.

Nên dù một class có cài đặt method của interface vì superclass của nó implement interface đó, nếu subclass không trực tiếp khai báo interface đó bằng từ khoá `implements`, interface đó sẽ không xuất hiện trong mảng.

> 📝 Ghi chú của người dịch: đã chạy thử: `Goat.getInterfaces()` → `[Locomotion]`, `Animal.getInterfaces()` → `[Eating]`. Câu "Goat cũng implement `Eating`" nghe như mâu thuẫn với kết quả, nhưng cả hai đều đúng: **về kiểu**, `Goat` là một `Eating` (`Eating.class.isAssignableFrom(Goat.class)` → `true`, `goat instanceof Eating` → `true`); chỉ là `getInterfaces()` không liệt kê nó vì `Goat` không ghi `implements Eating`. Muốn hỏi "class này có phải kiểu X không", dùng `isAssignableFrom`, đừng duyệt `getInterfaces()`.

### 5.7. Constructor, method và field

Với Java reflection, ta có thể xem các constructor của class của bất kỳ object nào, cũng như method và field.

Sau này ta sẽ xem kỹ hơn từng thành phần. Còn bây giờ, chỉ cần lấy tên và so sánh với điều mong đợi.

Hãy xem cách lấy constructor của class `Goat`:

```java
@Test
public void givenClass_whenGetsConstructor_thenCorrect(){
    Class<?> goatClass = Class.forName("com.baeldung.reflection.Goat");

    Constructor<?>[] constructors = goatClass.getConstructors();

    assertEquals(1, constructors.length);
    assertEquals("com.baeldung.reflection.Goat", constructors[0].getName());
}
```

Ta cũng có thể xem các field của class `Animal`:

```java
@Test
public void givenClass_whenGetsFields_thenCorrect(){
    Class<?> animalClass = Class.forName("com.baeldung.reflection.Animal");
    Field[] fields = animalClass.getDeclaredFields();

    List<String> actualFields = getFieldNames(fields);

    assertEquals(2, actualFields.size());
    assertTrue(actualFields.containsAll(Arrays.asList("name", "CATEGORY")));
}
```

Và tương tự xem các method của class `Animal`:

```java
@Test
public void givenClass_whenGetsMethods_thenCorrect(){
    Class<?> animalClass = Class.forName("com.baeldung.reflection.Animal");
    Method[] methods = animalClass.getDeclaredMethods();
    List<String> actualMethods = getMethodNames(methods);

    assertEquals(4, actualMethods.size());
    assertTrue(actualMethods.containsAll(Arrays.asList("getName",
      "setName", "getSound")));
}
```

Giống `getFieldNames`, ta thêm một method trợ giúp để lấy tên method từ mảng các object `Method`:

```java
private static List<String> getMethodNames(Method[] methods) {
    List<String> methodNames = new ArrayList<>();
    for (Method method : methods)
      methodNames.add(method.getName());
    return methodNames;
}
```

> 📝 Ghi chú của người dịch:
> - Với `Animal` có constructor, `getName`/`setName` chuẩn như bài mô tả, mình chạy thử thì `getDeclaredMethods()` trả về **3** method: `[getName, setName, getSound]`, không phải **4**. Con số 4 phụ thuộc vào phần code bài lược bỏ (có thể bản trên GitHub có thêm một method nữa). Nếu bạn tự gõ lại, test `assertEquals(4, ...)` sẽ thất bại.
> - `getDeclaredFields()` của `Animal` đúng là 2 field `[CATEGORY, name]` (đã chạy thử).
> - `getConstructors()` chỉ trả về constructor **public**. Constructor `protected`/`private` phải dùng `getDeclaredConstructors()`.

## 6. Xem xét constructor

Với Java reflection, ta có thể xem các constructor của bất kỳ class nào và thậm chí tạo object lúc runtime. Điều này thực hiện được nhờ class `java.lang.reflect.Constructor`.

Trước đó, ta chỉ xem cách lấy mảng các object `Constructor`, từ đó lấy được tên các constructor.

Trong phần này, ta tập trung vào cách lấy các constructor cụ thể.

Như ta biết, trong Java không có hai constructor nào của một class có cùng chữ ký. Ta sẽ tận dụng tính duy nhất này để lấy một constructor trong số nhiều constructor.

Để thấy các tính năng của class này, ta tạo subclass `Bird` của `Animal` với ba constructor.

Ta sẽ không implement `Locomotion` để có thể chỉ định hành vi đó bằng tham số constructor, cho thêm đa dạng:

```java
public class Bird extends Animal {
    private boolean walks;

    public Bird() {
        super("bird");
    }

    public Bird(String name, boolean walks) {
        super(name);
        setWalks(walks);
    }

    public Bird(String name) {
        super(name);
    }

    public boolean walks() {
        return walks;
    }

    // standard setters and overridden methods
}
```

Hãy xác nhận bằng reflection rằng class này có ba constructor:

```java
@Test
public void givenClass_whenGetsAllConstructors_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Constructor<?>[] constructors = birdClass.getConstructors();

    assertEquals(3, constructors.length);
}
```

Tiếp theo, ta lấy từng constructor của class `Bird` bằng cách truyền kiểu của các tham số constructor theo đúng thứ tự khai báo:

```java
@Test
public void givenClass_whenGetsEachConstructorByParamTypes_thenCorrect(){
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");

    Constructor<?> cons1 = birdClass.getConstructor();
    Constructor<?> cons2 = birdClass.getConstructor(String.class);
    Constructor<?> cons3 = birdClass.getConstructor(String.class, boolean.class);
}
```

Không cần assertion, vì ta sẽ nhận `NoSuchMethodException` và test tự động thất bại khi không tồn tại constructor với các kiểu tham số đã cho theo thứ tự đã cho.

Trong test cuối, ta sẽ xem cách tạo object lúc runtime và truyền tham số cho chúng:

```java
@Test
public void givenClass_whenInstantiatesObjectsAtRuntime_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Constructor<?> cons1 = birdClass.getConstructor();
    Constructor<?> cons2 = birdClass.getConstructor(String.class);
    Constructor<?> cons3 = birdClass.getConstructor(String.class,
      boolean.class);

    Bird bird1 = (Bird) cons1.newInstance();
    Bird bird2 = (Bird) cons2.newInstance("Weaver bird");
    Bird bird3 = (Bird) cons3.newInstance("dove", true);

    assertEquals("bird", bird1.getName());
    assertEquals("Weaver bird", bird2.getName());
    assertEquals("dove", bird3.getName());

    assertFalse(bird1.walks());
    assertTrue(bird3.walks());
}
```

Ta tạo object bằng cách gọi method `newInstance` của class `Constructor` và truyền các tham số cần thiết theo thứ tự khai báo. Sau đó ép kết quả về kiểu cần thiết.

Cũng có thể gọi constructor mặc định bằng method `Class.newInstance()`. Tuy nhiên, method này đã bị **deprecated từ Java 9**, và ta không nên dùng nó trong các project Java hiện đại.

Với `bird1`, ta dùng constructor mặc định, tự đặt tên là `bird` theo code của `Bird`, và ta xác nhận điều đó bằng test.

Sau đó ta tạo `bird2` chỉ với tên và cũng kiểm tra. Hãy nhớ rằng khi ta không đặt hành vi di chuyển, nó mặc định là `false` như thấy ở hai assertion cuối.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: `getConstructors().length` = 3; `cons3.newInstance("dove", true)` → `getName()` = `dove`, `walks()` = `true`. Constructor không tồn tại, ví dụ `getConstructor(int.class)`, ném `NoSuchMethodException: com.baeldung.reflection.Bird.<init>(int)`.
> - `boolean.class` (primitive) và `Boolean.class` (wrapper) là **hai kiểu khác nhau** với reflection. `getConstructor(String.class, Boolean.class)` sẽ ném `NoSuchMethodException`. Khi gọi `newInstance("dove", true)` thì `true` được autobox rồi tự mở hộp.
> - Câu cuối nói "hai assertion cuối", nhưng chỉ có `assertFalse(bird1.walks())` là về trường hợp không đặt `walks`; assertion còn lại kiểm tra `bird3` (có đặt `true`). Test cũng không hề kiểm tra `bird2.walks()`.
> - Lý do `Class.newInstance()` bị deprecate: nó truyền thẳng **mọi exception** từ constructor ra ngoài, kể cả checked exception mà compiler không biết. Thay bằng `clazz.getDeclaredConstructor().newInstance()`, cách này bọc exception trong `InvocationTargetException`.

## 7. Xem xét field

Trước đó, ta chỉ xem tên các field. Trong phần này, ta sẽ xem cách đọc và ghi giá trị của chúng lúc runtime.

Có hai method chính để xem field của class lúc runtime: `getFields()` và `getField(fieldName)`.

Method `getFields()` trả về mọi field **public truy cập được** của class đang xét. Nó trả về mọi field public của cả class lẫn tất cả superclass.

Ví dụ, khi gọi method này trên class `Bird`, ta chỉ nhận được field `CATEGORY` của superclass `Animal`, vì bản thân `Bird` không khai báo field public nào:

```java
@Test
public void givenClass_whenGetsPublicFields_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Field[] fields = birdClass.getFields();

    assertEquals(1, fields.length);
    assertEquals("CATEGORY", fields[0].getName());
}
```

Method này cũng có biến thể `getField`, trả về một object `Field` duy nhất theo tên field:

```java
@Test
public void givenClass_whenGetsPublicFieldByName_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Field field = birdClass.getField("CATEGORY");

    assertEquals("CATEGORY", field.getName());
}
```

Ta không thể truy cập field `private` được khai báo ở superclass mà không được khai báo ở class con. Đó là lý do ta không truy cập được field `name`.

Tuy nhiên, ta có thể xem các field `private` khai báo trong chính class đang xét bằng cách gọi method `getDeclaredFields`:

```java
@Test
public void givenClass_whenGetsDeclaredFields_thenCorrect(){
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Field[] fields = birdClass.getDeclaredFields();

    assertEquals(1, fields.length);
    assertEquals("walks", fields[0].getName());
}
```

Ta cũng có thể dùng biến thể khác của nó khi biết tên field:

```java
@Test
public void givenClass_whenGetsFieldsByName_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Field field = birdClass.getDeclaredField("walks");

    assertEquals("walks", field.getName());
}
```

Nếu ta gõ sai tên field hoặc nhập một field không tồn tại, ta sẽ nhận `NoSuchFieldException`.

Giờ ta lấy kiểu của field:

```java
@Test
public void givenClassField_whenGetsType_thenCorrect() {
    Field field = Class.forName("com.baeldung.reflection.Bird")
      .getDeclaredField("walks");
    Class<?> fieldClass = field.getType();

    assertEquals("boolean", fieldClass.getSimpleName());
}
```

Tiếp theo, hãy xem cách truy cập giá trị field và sửa đổi chúng.

Để đọc giá trị của field, chưa nói tới ghi, trước hết ta phải cho phép truy cập bằng cách gọi method `setAccessible` trên object `Field` và truyền `true`:

```java
@Test
public void givenClassField_whenSetsAndGetsValue_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Bird bird = (Bird) birdClass.getConstructor().newInstance();
    Field field = birdClass.getDeclaredField("walks");
    field.setAccessible(true);

    assertFalse(field.getBoolean(bird));
    assertFalse(bird.walks());

    field.set(bird, true);

    assertTrue(field.getBoolean(bird));
    assertTrue(bird.walks());
}
```

Trong test trên, ta xác nhận rằng giá trị field `walks` đúng là `false` trước khi đặt nó thành `true`.

Để ý cách ta dùng object `Field` để ghi và đọc giá trị bằng cách truyền instance của class đang xét, và có thể cả giá trị mới mà ta muốn field có trong object đó.

Một điều quan trọng về object `Field`: khi field được khai báo `public static`, ta không cần instance của class chứa nó.

Ta có thể truyền `null` vào chỗ đó mà vẫn lấy được giá trị mặc định của field:

```java
@Test
public void givenClassField_whenGetsAndSetsWithNull_thenCorrect(){
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Field field = birdClass.getField("CATEGORY");
    field.setAccessible(true);

    assertEquals("domestic", field.get(null));
}
```

> 📝 Ghi chú của người dịch:
> - Đã chạy thử: `Bird.getFields()` → `[CATEGORY]`, `Bird.getDeclaredFields()` → `[walks]`. Khớp với bài.
> - "Không truy cập được field `name`" chỉ đúng khi đi qua `Bird.class`. Vẫn lấy được nó qua `Animal.class.getDeclaredField("name")` (hoặc `birdClass.getSuperclass().getDeclaredField("name")`) rồi `setAccessible(true)`.
> - `setAccessible(true)` chỉ cần cho field **không public**. Với `CATEGORY` (public) thì dòng đó thừa.
> - `field.get(null)` trả về **giá trị hiện tại** của field static, không phải "giá trị mặc định". Mình đổi `Animal.CATEGORY = "wild"` rồi gọi lại `get(null)` thì nhận `wild` (đã chạy thử).
> - **Từ Java 9 (module system)**, `setAccessible(true)` lên thành viên private của class trong JDK bị chặn. Ví dụ với field `value` của `String`: `InaccessibleObjectException: Unable to make field private final byte[] java.lang.String.value accessible: module java.base does not "opens java.lang"...` (đã chạy thử). Với class trong unnamed module của chính bạn (như `Bird`) thì vẫn được.

## 8. Xem xét method

Trong ví dụ trước, ta chỉ dùng reflection để xem tên method. Tuy nhiên, Java reflection mạnh hơn thế.

Với Java reflection, ta có thể **gọi method lúc runtime** và truyền các tham số cần thiết, giống như đã làm với constructor. Tương tự, ta cũng có thể gọi các method overload bằng cách chỉ định kiểu tham số của từng method.

Giống field, có hai method chính để lấy method của class. Method `getMethods` trả về mảng mọi method public của class và các superclass.

Điều này có nghĩa là với method này, ta lấy được cả các method public của class `java.lang.Object` như `toString`, `hashCode` và `notifyAll`:

```java
@Test
public void givenClass_whenGetsAllPublicMethods_thenCorrect(){
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Method[] methods = birdClass.getMethods();
    List<String> methodNames = getMethodNames(methods);

    assertTrue(methodNames.containsAll(Arrays
      .asList("equals", "notifyAll", "hashCode",
        "walks", "eats", "toString")));
}
```

Để chỉ lấy các method public của class đang xét, ta phải dùng method `getDeclaredMethods`:

```java
@Test
public void givenClass_whenGetsOnlyDeclaredMethods_thenCorrect(){
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    List<String> actualMethodNames
      = getMethodNames(birdClass.getDeclaredMethods());

    List<String> expectedMethodNames = Arrays
      .asList("setWalks", "walks", "getSound", "eats");

    assertEquals(expectedMethodNames.size(), actualMethodNames.size());
    assertTrue(expectedMethodNames.containsAll(actualMethodNames));
    assertTrue(actualMethodNames.containsAll(expectedMethodNames));
}
```

> 📝 Ghi chú của người dịch: câu "chỉ lấy các method **public** của class" là **sai**. `getDeclaredMethods()` trả về **mọi** method khai báo trong class, **bất kể access modifier** (public, protected, package-private, private), nhưng **không gồm** method kế thừa. Bằng chứng ngay trong test: danh sách mong đợi có `getSound`, vốn là `protected`. Mình chạy thử: `Bird.getDeclaredMethods()` → `[eats, getSound, walks, setWalks]`, và modifier của `getSound` là `protected`. Bảng so sánh:
>
> | Method | Phạm vi access | Gồm method kế thừa? |
> |---|---|---|
> | `getMethods()` / `getFields()` / `getConstructors()` | Chỉ `public` | Có (trừ constructor) |
> | `getDeclaredMethods()` / `getDeclaredFields()` / `getDeclaredConstructors()` | Mọi mức | Không |

Mỗi method trên đều có biến thể số ít, trả về một object `Method` duy nhất theo tên:

```java
@Test
public void givenMethodName_whenGetsMethod_thenCorrect() throws Exception {
    Bird bird = new Bird();
    Method walksMethod = bird.getClass().getDeclaredMethod("walks");
    Method setWalksMethod = bird.getClass().getDeclaredMethod("setWalks", boolean.class);

    assertTrue(walksMethod.canAccess(bird));
    assertTrue(setWalksMethod.canAccess(bird));
}
```

Để ý cách ta lấy từng method và chỉ định kiểu tham số chúng nhận. Những method không nhận tham số được lấy với đối số varargs rỗng, chỉ còn lại một đối số là tên method.

Tiếp theo, ta sẽ xem cách gọi method lúc runtime.

Ta biết mặc định thuộc tính `walks` của class `Bird` là `false`.

Ta muốn gọi method `setWalks` của nó và đặt thành `true`:

```java
@Test
public void givenMethod_whenInvokes_thenCorrect() {
    Class<?> birdClass = Class.forName("com.baeldung.reflection.Bird");
    Bird bird = (Bird) birdClass.getConstructor().newInstance();
    Method setWalksMethod = birdClass.getDeclaredMethod("setWalks", boolean.class);
    Method walksMethod = birdClass.getDeclaredMethod("walks");
    boolean walks = (boolean) walksMethod.invoke(bird);

    assertFalse(walks);
    assertFalse(bird.walks());

    setWalksMethod.invoke(bird, true);

    boolean walks2 = (boolean) walksMethod.invoke(bird);
    assertTrue(walks2);
    assertTrue(bird.walks());
}
```

Để ý cách ta gọi method `walks` trước, ép kiểu giá trị trả về về kiểu dữ liệu phù hợp, rồi kiểm tra giá trị. Sau đó ta gọi method `setWalks` để đổi giá trị và kiểm tra lại.

> 📝 Ghi chú của người dịch:
> - `canAccess(Object)` có từ **Java 9**, thay cho `isAccessible()` đã deprecated. Nó trả `true` ở đây vì `walks`/`setWalks` là `public`.
> - `invoke` trả về `Object`; giá trị `boolean` được autobox thành `Boolean`, nên `(boolean) walksMethod.invoke(bird)` là ép kiểu + mở hộp. Nếu method gốc ném exception, `invoke` bọc nó trong **`InvocationTargetException`**; exception thật nằm ở `getCause()`.
> - Gọi method static thì truyền `null` làm đối số đầu: `method.invoke(null, args...)`.

## 9. Kết luận

Trong bài này, ta đã tìm hiểu Java Reflection API và xem cách dùng nó để xem xét class, interface, field và method lúc runtime mà không cần biết trước chi tiết bên trong của chúng lúc biên dịch.

## Tóm tắt nhanh

| Mục đích | API |
|---|---|
| Lấy object `Class` | `obj.getClass()`, `Goat.class`, `Class.forName("pkg.Goat")` (cần tên đầy đủ, dạng `$` cho class lồng) |
| Tên / package / modifier | `getSimpleName()`, `getName()`, `getPackageName()`, `Modifier.isAbstract(getModifiers())` |
| Cha / interface | `getSuperclass()`; `getInterfaces()` chỉ liệt kê interface khai báo trực tiếp; kiểm tra kiểu thì dùng `isAssignableFrom` |
| Thành viên public, gồm kế thừa | `getFields()`, `getMethods()`, `getConstructors()` (constructor không kế thừa) |
| Thành viên khai báo, mọi mức access, không kế thừa | `getDeclaredFields()`, `getDeclaredMethods()`, `getDeclaredConstructors()` |
| Tạo object | `getConstructor(String.class, boolean.class).newInstance("dove", true)`; không dùng `Class.newInstance()` (deprecated từ Java 9) |
| Đọc/ghi field | `setAccessible(true)` (với non-public) rồi `get`/`set`; field static thì truyền `null` |
| Gọi method | `getDeclaredMethod("setWalks", boolean.class).invoke(obj, true)`; exception bị bọc trong `InvocationTargetException` |
| Giới hạn từ Java 9 | `setAccessible` lên private của class JDK → `InaccessibleObjectException` |

Đã chạy thử khác với bài: `Animal.getDeclaredMethods()` cho 3 method (bài nói 4, phụ thuộc code bị lược); `getDeclaredMethods` không chỉ lấy method public; `field.get(null)` trả giá trị hiện tại chứ không phải giá trị mặc định.
