# Abstract Class trong Java

> Nguồn: [Abstract Classes in Java – Baeldung](https://www.baeldung.com/java-abstract-class) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

Có nhiều trường hợp khi cài đặt một "hợp đồng" (contract), ta muốn **hoãn lại một phần cài đặt** để hoàn thành sau. Trong Java, ta làm việc này dễ dàng bằng **abstract class** (lớp trừu tượng).

Trong bài này, ta sẽ học kiến thức cơ bản về abstract class trong Java, và những trường hợp chúng hữu ích.

## 2. Các khái niệm chính về Abstract Class

Trước khi bàn khi nào nên dùng abstract class, hãy xem các đặc điểm quan trọng nhất của chúng:

- Ta định nghĩa abstract class bằng modifier **`abstract`** đặt trước từ khóa `class`.
- Abstract class **có thể được kế thừa**, nhưng **không thể tạo instance**.
- Nếu một class định nghĩa **một hoặc nhiều method abstract**, thì bản thân class đó **phải** được khai báo `abstract`.
- Abstract class có thể khai báo **cả method abstract lẫn method cụ thể** (concrete).
- Subclass kế thừa từ abstract class phải **cài đặt mọi method abstract** của lớp cha, **hoặc** tự nó cũng phải là `abstract`.

> 📝 Ghi chú của người dịch: đã chạy thử quy tắc cuối. `class Half extends BoardGame { }` không cài đặt `play()` thì `javac` báo `error: Half is not abstract and does not override abstract method play() in BoardGame`.
>
> Về "không thể tạo instance": ta vẫn viết được `new BoardGame() { public void play() {...} }`. Nhưng đây là tạo một **anonymous subclass** (lớp con vô danh) rồi tạo instance của lớp con đó, chứ không phải instance của chính `BoardGame`. Đã chạy thử, kết quả in ra `anonymous play`.
>
> Abstract class **có constructor** (như `BaseFileReader` ở mục 4). Constructor đó được subclass gọi qua `super(...)`.

Để hiểu rõ hơn các khái niệm này, ta sẽ tạo một ví dụ đơn giản.

Cho lớp cơ sở abstract định nghĩa API trừu tượng của một **trò chơi cờ bàn**:

```java
public abstract class BoardGame {

    //... khai báo field, constructor

    public abstract void play();

    //... các method cụ thể
}
```

Sau đó, ta tạo một subclass cài đặt method `play`:

```java
public class Checkers extends BoardGame {

    public void play() {
        //... cài đặt
    }
}
```

## 3. Khi nào dùng Abstract Class

Giờ hãy phân tích vài tình huống điển hình mà ta nên **chọn abstract class thay vì interface hay concrete class**:

- Ta muốn **gói các chức năng chung vào một chỗ** (tái sử dụng code) để nhiều subclass **có liên quan** cùng dùng.
- Ta cần **định nghĩa một phần API**, để các subclass dễ dàng mở rộng và tinh chỉnh.
- Các subclass cần **kế thừa** một hoặc nhiều method hay field chung có access modifier **`protected`**.

Lưu ý mọi tình huống trên đều là ví dụ tốt về việc tuân thủ **nguyên lý Open/Closed** dựa hoàn toàn trên kế thừa.

Hơn nữa, vì dùng abstract class ngầm liên quan tới kiểu cơ sở và kiểu con, ta cũng đang tận dụng **đa hình** (Polymorphism).

Lưu ý: tái sử dụng code là lý do rất thuyết phục để dùng abstract class, **miễn là** quan hệ **"is-a"** (là một) trong cây kế thừa được giữ đúng.

Java 8 còn thêm một yếu tố nữa là **default method**, đôi khi có thể thay thế hoàn toàn việc phải tạo abstract class.

> 📝 Ghi chú của người dịch: so sánh nhanh để chọn giữa hai cái:
>
> | | Abstract class | Interface |
> |---|---|---|
> | Kế thừa | Một class chỉ `extends` được **1** abstract class | `implements` được **nhiều** interface |
> | Field | Có field instance, có trạng thái | Chỉ có hằng số `public static final` |
> | Constructor | Có | Không |
> | Access modifier của method | Đủ cả: `protected`, package-private... | `public` (và `private` từ Java 9) |
>
> Quy tắc ngón tay cái: cần **chia sẻ trạng thái/field** hoặc method `protected` thì dùng abstract class. Chỉ cần định nghĩa **khả năng** (ví dụ `Comparable`, `Runnable`) thì dùng interface.

## 4. Ví dụ: cây kế thừa của các File Reader

Để hiểu rõ hơn chức năng mà abstract class mang lại, hãy xem một ví dụ khác.

### 4.1. Định nghĩa lớp cơ sở abstract

Nếu muốn có nhiều loại file reader, ta có thể tạo một abstract class gói những gì **chung** cho việc đọc file:

```java
public abstract class BaseFileReader {

    protected Path filePath;

    protected BaseFileReader(Path filePath) {
        this.filePath = filePath;
    }

    public Path getFilePath() {
        return filePath;
    }

    public List<String> readFile() throws IOException {
        return Files.lines(filePath)
          .map(this::mapFileLine).collect(Collectors.toList());
    }

    protected abstract String mapFileLine(String line);
}
```

Lưu ý ta để `filePath` là `protected` để subclass truy cập được khi cần. Quan trọng hơn, ta **chừa lại một việc chưa làm**: cách xử lý từng dòng văn bản trong file.

Kế hoạch rất đơn giản. Các concrete class **không** cần cách riêng để lưu đường dẫn file hay duyệt file, nhưng **mỗi class sẽ có cách riêng để biến đổi từng dòng**.

Thoạt nhìn, `BaseFileReader` có vẻ thừa. Tuy nhiên, nó là **nền móng** cho một thiết kế sạch, dễ mở rộng. Từ nó, ta dễ dàng cài đặt các phiên bản file reader khác nhau, mỗi phiên bản chỉ tập trung vào logic nghiệp vụ riêng.

> 📝 Ghi chú của người dịch: cấu trúc này chính là **Template Method pattern**. `readFile()` là "khuôn" cố định (mở file, duyệt dòng, gom kết quả), còn `mapFileLine()` là "lỗ hổng" để subclass điền vào.
>
> Có một vấn đề thực tế: `Files.lines(...)` mở file và trả về `Stream` **cần được đóng**, nếu không sẽ rò rỉ file handle. Code chuẩn hơn:
>
> ```java
> public List<String> readFile() throws IOException {
>     try (Stream<String> lines = Files.lines(filePath)) {
>         return lines.map(this::mapFileLine).collect(Collectors.toList());
>     }
> }
> ```

### 4.2. Định nghĩa subclass

Một cài đặt tự nhiên là chuyển nội dung file sang **chữ thường**:

```java
public class LowercaseFileReader extends BaseFileReader {

    public LowercaseFileReader(Path filePath) {
        super(filePath);
    }

    @Override
    public String mapFileLine(String line) {
        return line.toLowerCase();
    }
}
```

Hoặc một cài đặt khác chuyển nội dung file sang **chữ hoa**:

```java
public class UppercaseFileReader extends BaseFileReader {

    public UppercaseFileReader(Path filePath) {
        super(filePath);
    }

    @Override
    public String mapFileLine(String line) {
        return line.toUpperCase();
    }
}
```

Như ví dụ đơn giản này cho thấy, mỗi subclass chỉ cần tập trung vào hành vi riêng, không phải lo các khía cạnh khác của việc đọc file.

> 📝 Ghi chú của người dịch: lớp cha khai báo `mapFileLine` là `protected`, còn subclass override thành `public`. Điều này **hợp lệ**: khi override, ta được **nới rộng** quyền truy cập nhưng **không được thu hẹp**. Dù vậy, giữ `protected` sẽ hợp lý hơn, vì method này chỉ là chi tiết nội bộ.
>
> Đã chạy thử với file có 2 dòng `Hello World` / `Baeldung`:
>
> ```
> [hello world, baeldung]
> [HELLO WORLD, BAELDUNG]
> ```

### 4.3. Sử dụng subclass

Cuối cùng, dùng một class kế thừa từ abstract class **không khác gì** dùng các concrete class khác:

```java
@Test
public void givenLowercaseFileReaderInstance_whenCalledreadFile_thenCorrect() throws Exception {
    URL location = getClass().getClassLoader().getResource("files/test.txt")
    Path path = Paths.get(location.toURI());
    BaseFileReader lowercaseFileReader = new LowercaseFileReader(path);

    assertThat(lowercaseFileReader.readFile()).isInstanceOf(List.class);
}
```

Cho đơn giản, file đích nằm trong thư mục `src/main/resources/files`. Vì vậy ta dùng application class loader để lấy đường dẫn của file ví dụ. Bài gốc có link tới bài hướng dẫn về class loader trong Java.

> 📝 Ghi chú của người dịch:
>
> - Dòng `getResource("files/test.txt")` trong bài gốc **thiếu dấu `;`**, nên sẽ lỗi biên dịch.
> - Assertion `isInstanceOf(List.class)` gần như không kiểm tra gì, vì `readFile()` luôn trả về `List`. Kiểm tra nội dung sẽ có ý nghĩa hơn, ví dụ `containsExactly("hello world", "baeldung")`.
> - Để ý biến được khai báo kiểu **`BaseFileReader`** (kiểu cha) nhưng trỏ tới `LowercaseFileReader`. Đây chính là đa hình đã nhắc ở mục 3.

## 5. Kết luận

Trong bài ngắn này, ta đã học kiến thức cơ bản về abstract class trong Java, và khi nào dùng chúng để đạt được trừu tượng hóa và gói phần cài đặt chung vào một chỗ duy nhất.
