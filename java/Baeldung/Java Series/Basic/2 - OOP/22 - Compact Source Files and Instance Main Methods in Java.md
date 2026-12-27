# Compact Source File và Instance Main Method trong Java

> Nguồn: [Compact Source Files and Instance Main Methods in Java – Baeldung](https://www.baeldung.com/java-21-unnamed-class-instance-main) (cập nhật lần cuối: 11/1/2026)

> 📝 Ghi chú của người dịch (đọc trước): bài gốc viết cho **Java 25**, nhưng máy mình chỉ có **JDK 21**. Tính năng này đổi tên và đổi hành vi qua nhiều bản:
>
> | JDK | Tên gọi | Trạng thái |
> |---|---|---|
> | 21 (JEP 445) | *unnamed class* | preview, cần `--enable-preview` |
> | 22–23 (JEP 463, 477) | *implicitly declared class* | preview; bản 23 thêm class `IO` và tự import `java.base` |
> | 24 (JEP 495) | *simple source file* | preview |
> | 25 (JEP 512) | *compact source file* | **chính thức** |
>
> Vì vậy trên JDK 21: `IO.println` và việc dùng `List` không cần import đều **báo lỗi `cannot find symbol`** (đã chạy thử). Trong các ghi chú bên dưới, mình nói rõ chỗ nào đã chạy trên JDK 21 và chỗ nào chỉ đối chiếu với đặc tả JEP 512.

## 1. Giới thiệu

Được giới thiệu dưới dạng tính năng preview ở Java 21 và chuẩn hoá ở Java 25, **compact source file** và **instance main method** giúp Java dễ tiếp cận hơn với người mới. Đây là những bước tiến quan trọng để biến Java thành ngôn ngữ thân thiện hơn với người bắt đầu học lập trình.

Trong bài này, ta sẽ tìm hiểu các tính năng mới đó và xem chúng làm đường cong học tập nhẹ nhàng hơn thế nào với sinh viên hay người mới.

## 2. Viết một chương trình Java cơ bản

Theo truyền thống, với người mới, viết chương trình Java đầu tiên phức tạp hơn một chút so với các ngôn ngữ khác. Một chương trình Java cơ bản cần khai báo một **class public**. Class này bao một method `public static void main(String[] args)`, đóng vai trò điểm vào (entry point) của chương trình.

Tất cả chỉ để in "Hello world" ra console:

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

Hai tính năng mới, compact source file và instance main method, giúp đơn giản hoá đoạn code trên:

```java
void main() {
    IO.println("Hello, World!");
}
```

Trong code trên, ta không định nghĩa class. Chỉ có một method `main()` không tham số và một lời gọi `println()` đơn giản. Ngoài ra, ta dùng class **`IO`** mới có sẵn, cung cấp chức năng in và đọc. Class `IO` loại bỏ nhu cầu dùng `System.out.println()`.

> 📝 Ghi chú của người dịch: trên JDK 21, bản tương đương chạy được là:
> ```java
> void main() { System.out.println("Hello, World!"); }
> ```
> chạy bằng `java --enable-preview --source 21 Hello.java` → in `Hello, World!`. Nếu biên dịch không bật preview, `javac` báo: `error: unnamed classes are a preview feature and are disabled by default.`

## 3. Instance Main Method

Instance `main()` method cho phép ta khởi động ứng dụng theo cách linh hoạt hơn.

### 3.1. Hiểu về Instance Main Method

Tính năng này thay đổi cách chương trình Java khai báo điểm vào. Trước đây, Java bắt buộc phải có method `main()` **static** với tham số `String[]` trong class public, như ta thấy ở phần trước.

Giao thức mới dễ dãi hơn. Nó cho phép method `main()` có nhiều mức truy cập: `public`, `protected`, hoặc default (package).

Ngoài ra, method không cần là `static` hay có tham số `String[]`:

```java
class HelloWorld {
    void main() {
        IO.println("Hello, World!");
    }
}
```

> 📝 Ghi chú của người dịch: với instance main, launcher sẽ tự **tạo một instance** của class bằng constructor không tham số (non-private) rồi gọi `main()` trên instance đó. Nên class phải có constructor không tham số dùng được.

### 3.2. Chọn giao thức khởi chạy

Giao thức khởi chạy (launch protocol) mới chọn điểm bắt đầu cho chương trình, dựa trên cả sự hiện diện lẫn mức truy cập.

Instance `main()` method luôn phải có mức truy cập **khác `private`**. Ngoài ra, launch protocol theo một thứ tự cụ thể để quyết định dùng method nào:

1. method `static void main(String[] args)` khai báo trong class được chạy
2. method `static void main()` khai báo trong class được chạy
3. instance method `void main(String[] args)` khai báo trong class được chạy hoặc kế thừa từ superclass
4. instance method `void main()`

Khi một class khai báo instance method `main()` và kế thừa một method `static main()` chuẩn, hệ thống sẽ gọi method static main chuẩn.

Ví dụ, giả sử ta có superclass `HelloWorldSuper` cài đặt method `main()` kiểu truyền thống:

```java
public class HelloWorldSuper {
    public static void main(String[] args) {
        System.out.println("Hello from the superclass");
    }
}
```

Superclass này được class `HelloWorldChild` kế thừa:

```java
public class HelloWorldChild extends HelloWorldSuper {
    void main() {
        IO.println("Hello, World!");
    }
}
```

Hãy biên dịch superclass và chạy class con bằng dòng lệnh:

```bash
javac HelloWorldSuper.java
java HelloWorldChild
```

Ta sẽ thấy output sau trên console:

```
Hello from the superclass
```

> 📝 Ghi chú của người dịch: phần này có mấy chỗ cần cẩn thận:
> - **Lệnh chạy thiếu bước.** Chỉ `javac HelloWorldSuper.java` thì chưa có `HelloWorldChild.class`, và `java HelloWorldChild` báo `Error: Could not find or load main class HelloWorldChild` (đã chạy thử). Phải biên dịch class con (`javac HelloWorldChild.java` sẽ tự biên dịch luôn superclass).
> - **Danh sách 4 bước là của JDK 21 (JEP 445).** Từ JDK 22 (JEP 463) trở đi, quy tắc được rút gọn và giữ nguyên tới JDK 25: nếu class **khai báo hoặc kế thừa** một `main(String[])` (static hay instance đều được) thì chọn nó; nếu không thì chọn `main()` không tham số. Static không còn được ưu tiên hơn instance.
> - **Output phụ thuộc phiên bản JDK.** Trên JDK 21 (preview), mình chạy đúng ví dụ này (thay `IO.println` bằng `System.out.println`) thì ra kết quả **ngược** với bài:
>   ```
>   WARNING: "void HelloWorldChild.main()" chosen over "public static void HelloWorldSuper.main(java.lang.String[])"
>   Hello, World!
>   ```
>   Lý do: theo 4 bước ở trên, bước 1–2 chỉ xét method static **khai báo trong** class được chạy, không xét method kế thừa. Theo quy tắc của JDK 22+, `main(String[])` kế thừa từ superclass được ưu tiên, nên output `Hello from the superclass` của bài **khớp với đặc tả JDK 25**. Phần này mình chưa chạy trên JDK 25.
> - Câu "khi kế thừa static main thì gọi static main" vì vậy chỉ đúng từ JDK 22 trở đi.
> - Instance `main` mà để `private` thì launcher không tìm thấy: `Error: Main method not found in class Priv` (đã chạy thử trên JDK 21).

## 4. Compact Source File

Compact source file là tính năng quan trọng giúp người mới học dễ hơn. Nó cho phép method, field và class tồn tại mà **không cần khai báo class tường minh**.

Thông thường trong Java, mọi class nằm trong một package và mọi package nằm trong một module. Tuy nhiên, compact source file nằm trong **unnamed package** và **unnamed module**. Các class này là **`final`** và chỉ có thể kế thừa class `Object`, không implement interface nào.

Vì vậy, ta có thể khai báo method `main()` mà không cần khai báo class tường minh trong code:

```java
void main() {
    IO.println("Hello, World!");
}
```

Với hai tính năng mới này, ta đã biến chương trình thành một chương trình rất đơn giản, dễ hiểu hơn nhiều với bất kỳ ai mới bắt đầu học Java.

Compact source file gần như giống hệt một class được khai báo tường minh. Các method hay biến khác được hiểu là **member** của compact source file, nên ta có thể thêm chúng vào class:

```java
private String getMessage() {
    return "Hello, World!";
}

void main() {
    IO.println(getMessage());
}
```

Dù đơn giản và linh hoạt, compact source file có những hạn chế cố hữu.

Không thể tạo instance trực tiếp hay tham chiếu tới nó bằng tên, và nó không định nghĩa API nào mà class khác truy cập được. Sự không truy cập được này cũng khiến công cụ Javadoc gặp khó khi sinh tài liệu API cho các class như vậy. Tuy nhiên, các phiên bản Java tương lai có thể điều chỉnh và cải thiện các hành vi này.

> 📝 Ghi chú của người dịch: đã kiểm tra trên JDK 21 bằng một file `Impl.java` chỉ chứa `void main()` in thông tin của chính nó. Kết quả: `Impl final=true super=java.lang.Object`. Nghĩa là compiler **sinh ra một class tên theo tên file** (`Impl`), class đó là `final` và kế thừa `Object`, đúng như bài nói. Tên này do compiler chọn nên code khác không nên phụ thuộc vào nó.

## 5. Console I/O đơn giản trong Compact Source File

Tiếp theo, người mới thường viết chương trình tương tác với console, đặc biệt là chương trình nhận input từ người dùng rồi dùng nó trong ứng dụng. Theo truyền thống, việc này làm bằng các class như `Scanner` hay `BufferedReader`. Cả hai đều hiệu quả nhưng thường cần code dài dòng cho những việc đơn giản.

Java 23 giới thiệu một class I/O đơn giản cho input và output cơ bản trên console, sau đó được chính thức hoá ở Java 25. Với API này, ta có thể đọc input từ console chỉ bằng một dòng code với method `readln()`:

```java
void main() {
    String name = IO.readln("Please enter your first name: ");
    IO.print("Nice to meet you, ");
    IO.println(name);
}
```

Trong code trên, ta hỏi tên người dùng bằng method `IO.readln()` và lưu câu trả lời vào biến `name`. Cuối cùng, ta in lời chào kèm tên người dùng bằng các method `print()` và `println()`.

Đáng chú ý, class I/O đơn giản này nằm trong package **`java.lang`**, nên không cần câu lệnh `import`.

Những bổ sung này làm Java dễ tiếp cận hơn với người mới, đặc biệt khi xây dựng ứng dụng dòng lệnh đơn giản.

> 📝 Ghi chú của người dịch: ở bản preview Java 23–24, các method này là `static` của class `java.io.IO` và được **tự import static** trong file ngầm định, nên khi đó có thể viết thẳng `println(...)`, `readln(...)`. Ở Java 25 (JEP 512), class được chuyển sang `java.lang.IO` và **bỏ** việc tự import static, nên phải viết `IO.println(...)` như trong bài. Trên JDK 21 chưa có `IO`; dùng tạm `new Scanner(System.in).nextLine()`.

## 6. Module `java.base`

Hơn nữa, trong compact source file, module **`java.base`** tự động có sẵn. Đây là module nền tảng của Java, chứa nhiều class và interface cốt lõi mà người mới hay dùng.

Ví dụ, interface `List` thuộc package `java.util`, được module `java.base` export. Trong một file nguồn thông thường, ta cần câu lệnh `import` tường minh để dùng `List`. Tuy nhiên, trong compact source file, không cần import này vì `java.base` được ngầm cung cấp:

```java
void main() {
    List<String> authors = List.of("James", "Alex", "John", "Alex", "Daniel", "Eugen");
    for (String name : authors) {
        IO.println(name + ": " + name.length());
    }
}
```

Trong code trên, ta định nghĩa danh sách tác giả mà không cần import `List`.

Cách này giúp người mới làm việc với các cấu trúc dữ liệu phổ biến từ sớm, mà chưa cần hiểu đầy đủ về module hay câu lệnh import.

> 📝 Ghi chú của người dịch: cơ chế thực sự là compact source file được coi như có sẵn dòng `import module java.base;` (tính năng *module import declarations*, JEP 511, cũng chính thức ở Java 25). Trên JDK 21, `List` không import sẽ báo `cannot find symbol` (đã chạy thử), phải thêm `import java.util.List;`.

## 7. Kết luận

Trong bài này, ta đã biết Java 25 chuẩn hoá compact source file và instance `main()` method. Đây là tiến bộ đáng kể giúp cải thiện trải nghiệm, đặc biệt với người mới bắt đầu học lập trình. Ngoài ra, ta đã xem cách dùng class I/O đơn giản và dùng các cấu trúc dữ liệu phức tạp mà không cần câu lệnh import.

Bằng cách đơn giản hoá các khía cạnh cấu trúc của lập trình, các tính năng này giúp người mới tập trung vào tư duy logic và giải quyết vấn đề sớm hơn.

## Tóm tắt nhanh

| Tính năng | JDK 21 (đã chạy thử) | JDK 25 (theo đặc tả) |
|---|---|---|
| File chỉ có `void main()` | Chạy được với `--enable-preview` | Chạy thẳng |
| Instance `main()`, không `String[]`, không `public` | Được (preview); `private` thì không | Được; `private` thì không |
| `IO.println` / `IO.readln` | Không có (`cannot find symbol`) | Có sẵn trong `java.lang` |
| Dùng `List` không import | Lỗi | Được (ngầm `import module java.base`) |
| Con có `main()`, cha có `static main(String[])` | Chạy `main()` của con, kèm WARNING | Chạy `main(String[])` của cha |
| Class ngầm định | `final`, kế thừa `Object`, tên theo tên file | Như vậy |

Hạn chế của compact source file: không tham chiếu được bằng tên từ class khác, không có API công khai, nằm trong unnamed package/module.
