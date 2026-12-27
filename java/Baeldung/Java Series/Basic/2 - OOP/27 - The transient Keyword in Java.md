# Từ khoá `transient` trong Java

> Nguồn: [The transient Keyword in Java – Baeldung](https://www.baeldung.com/java-transient-keyword) (cập nhật lần cuối: 11/5/2024)

## 1. Giới thiệu

Trong bài này, trước hết ta sẽ tìm hiểu từ khoá **`transient`**, rồi xem hành vi của nó qua các ví dụ với những kiểu dữ liệu khác nhau.

## 2. Cách dùng `transient`

Trước khi tới `transient`, hãy hiểu về **serialization** (tuần tự hoá), vì `transient` được dùng trong ngữ cảnh này.

**Serialization** là quá trình chuyển một object thành **chuỗi byte** (byte stream), còn **deserialization** là quá trình ngược lại.

Khi ta đánh dấu một biến là `transient`, biến đó **không được serialize**. Vì các field `transient` không có mặt trong dạng serialize của object, quá trình deserialization sẽ dùng **giá trị mặc định** (`null` hoặc `0`) cho các field đó khi tạo object từ dạng serialize.

Từ khoá `transient` hữu ích trong một số tình huống:

- Dùng cho các **field dẫn xuất** (derived field, tính được từ field khác)
- Hữu ích cho các field **không biểu diễn trạng thái** của object
- Dùng cho mọi tham chiếu tới object **không serialize được**
- Khi ta muốn lưu **thông tin nhạy cảm** và không muốn gửi nó qua mạng

> 📝 Ghi chú của người dịch:
> - Với field có kiểu không serialize được (ví dụ `Thread`, `Socket`, `Logger`), nếu **không** đánh dấu `transient` thì `writeObject` ném `NotSerializableException` (giống trường hợp `Optional` ở bài 18).
> - `transient` chỉ có tác dụng với **Java serialization** (`ObjectOutputStream`). Thư viện JSON như Jackson mặc định cũng bỏ qua field `transient` (có thể cấu hình lại), nhưng đừng coi `transient` là cơ chế bảo mật: dữ liệu nhạy cảm vẫn nằm trong bộ nhớ và có thể lộ qua `toString()`, log, hay heap dump.

## 3. Ví dụ

Để thấy nó hoạt động, trước hết tạo class `Book` mà ta muốn serialize object của nó:

```java
public class Book implements Serializable {
    private static final long serialVersionUID = -2936687026040726549L;
    private String bookName;
    private transient String description;
    private transient int copies;

    // getters and setters
}
```

Ở đây, ta đánh dấu `description` và `copies` là field `transient`.

Sau khi tạo class, ta tạo một object của nó:

```java
Book book = new Book();
book.setBookName("Java Reference");
book.setDescription("will not be saved");
book.setCopies(25);
```

Giờ ta serialize object vào một file:

```java
public static void serialize(Book book) throws Exception {
    FileOutputStream file = new FileOutputStream(fileName);
    ObjectOutputStream out = new ObjectOutputStream(file);
    out.writeObject(book);
    out.close();
    file.close();
}
```

Giờ deserialize object từ file:

```java
public static Book deserialize() throws Exception {
    FileInputStream file = new FileInputStream(fileName);
    ObjectInputStream in = new ObjectInputStream(file);
    Book book = (Book) in.readObject();
    in.close();
    file.close();
    return book;
}
```

Cuối cùng, kiểm tra giá trị của object `book`:

```java
assertEquals("Java Reference", book.getBookName());
assertNull(book.getDescription());
assertEquals(0, book.getCopies());
```

Ở đây ta thấy `bookName` được lưu đúng. Mặt khác, field `copies` có giá trị `0` và `description` là `null`, tức giá trị mặc định của kiểu dữ liệu tương ứng, thay vì giá trị ban đầu.

> 📝 Ghi chú của người dịch:
> - Đã chạy thử (serialize vào `ByteArrayOutputStream` thay vì file): sau khi deserialize được `Java Reference | null | 0`. Khớp với bài.
> - Code đóng stream thủ công sẽ **rò rỉ file handle** nếu `writeObject`/`readObject` ném exception giữa chừng. Nên dùng **try-with-resources**, và chỉ cần đóng stream ngoài cùng (nó tự đóng stream bên trong):
>   ```java
>   try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
>       out.writeObject(book);
>   }
>   ```
> - Lý do field `transient` nhận giá trị mặc định: khi deserialize, Java **không gọi constructor** của class `Serializable` (chỉ gọi constructor không tham số của superclass đầu tiên không `Serializable`), và cũng **không chạy** các biểu thức khởi tạo field. Muốn tính lại field `transient` sau khi deserialize, hãy cài method `private void readObject(ObjectInputStream in)`.

## 4. Hành vi với `final`

Giờ hãy xem trường hợp dùng `transient` cùng từ khoá `final`. Để làm vậy, trước hết ta thêm một phần tử `final transient` vào class `Book`, rồi tạo một object `Book` rỗng:

```java
public class Book implements Serializable {
    // existing fields

    private final transient String bookCategory = "Fiction";

    // getters and setters
}
```

```java
Book book = new Book();
```

Modifier `final` không tạo khác biệt khi field được khởi tạo bằng literal. Khi một biến kiểu `String` được khai báo `final` và `transient`, giá trị của nó được xác định lúc biên dịch và lưu trong constant pool của class. Vì nó là `final`, giá trị không thể thay đổi sau khi khởi tạo. Do đó, giá trị của nó sẽ được lấy từ class chứ không phải `null`.

Xem thêm về String pool ở bài Guide to Java String Pool.

```java
assertEquals("Fiction", book.getBookCategory());
```

> 📝 Ghi chú của người dịch: kết quả `"Fiction"` là đúng (đã chạy thử, sau khi deserialize thật), nhưng **lời giải thích của bài chưa chính xác**, và chỗ này dễ gây hiểu lầm:
> - Field `private final String bookCategory = "Fiction"` là một **constant variable** (biến `final` kiểu primitive/`String` khởi tạo bằng hằng số lúc biên dịch). Compiler **thay thế mọi chỗ đọc field này bằng chính literal**. Mình xem bytecode của getter bằng `javap -c`:
>   ```
>   java.lang.String getBookCategory();
>     Code:
>        0: ldc           #7                  // String Fiction
>        2: areturn
>   ```
>   Getter **không hề đọc field**, nó trả thẳng hằng `"Fiction"`.
> - Bản thân **field trong object sau khi deserialize vẫn là `null`**. Mình đọc field bằng reflection (`Book.class.getDeclaredField("bookCategory").get(book)`) thì nhận `null` (đã chạy thử). Vậy `transient` vẫn hoạt động bình thường; chỉ là getter không nhìn thấy điều đó.
> - Ngoài ra, đoạn code của bài gọi `getBookCategory()` trên `new Book()` (object **vừa tạo**, chưa serialize gì). Trên object vừa tạo thì field nào cũng có giá trị khởi tạo, nên phép assert đó chẳng chứng minh được gì về `transient`. Phải serialize rồi deserialize mới đúng ý.

### 4.1. Hành vi với `final String` dùng toán tử `new`

Giờ hãy xem trường hợp dùng `transient` với `final`, nhưng khởi tạo biến `String` bằng toán tử `new` trong class `Book`, rồi tạo một object `Book` rỗng:

```java
public class Book implements Serializable {
    // existing fields

    private final transient String bookCategoryNewOperator = new String("Fiction with new Operator");

    // getters and setters
}
```

```java
Book book = new Book();
```

Trong trường hợp này, dùng toán tử `new` để khởi tạo `String` sẽ tạo object trong bộ nhớ Heap, và giá trị mặc định của object này khi ta deserialize sẽ là `null`.

```java
assertNull(book.getBookCategoryNewOperator());
```

> 📝 Ghi chú của người dịch:
> - Lý do thật sự: `new String(...)` **không phải hằng số lúc biên dịch**, nên field này không phải constant variable, compiler không inline được, và getter phải đọc field thật, vốn là `null` sau khi deserialize. Chuyện "object nằm trên heap" không phải nguyên nhân. Đổi thành `"Fiction" + System.currentTimeMillis()` hay bất kỳ biểu thức không hằng nào cũng cho kết quả `null` như vậy.
> - Đã chạy thử: sau deserialize, `getBookCategoryNewOperator()` trả `null`. Nhưng với `new Book()` như đoạn code của bài thì trả về `"Fiction with new Operator"`, nên `assertNull` sẽ **thất bại**. Lại phải hiểu `book` ở đây là object đã qua deserialize.
> - Bài học: field `final transient` gần như vô dụng, vì sau khi deserialize nó là `null` mà bạn **không gán lại được** (vì `final`), kể cả trong `readObject`, trừ khi dùng reflection.

## 5. Kết luận

Trong bài này, ta đã xem cách dùng từ khoá `transient` và hành vi của nó khi serialize và deserialize, với vài ví dụ hữu ích, trong đó có những trường hợp không hiển nhiên như `String` với `transient`.

## Tóm tắt nhanh

| Khai báo field | Sau khi deserialize (đã chạy thử) |
|---|---|
| `String bookName` (thường) | Giữ nguyên giá trị |
| `transient String description` | `null` |
| `transient int copies` | `0` |
| `final transient String x = "Fiction"` | Field là `null`, nhưng getter vẫn trả `"Fiction"` vì compiler đã inline hằng số |
| `final transient String y = new String("...")` | `null` (cả field lẫn getter) |

Ghi nhớ: deserialize không gọi constructor và không chạy biểu thức khởi tạo field; muốn tính lại field `transient` thì cài `readObject`; dùng try-with-resources cho stream.
