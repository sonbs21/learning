# Giải thích về method main() trong Java

> Nguồn: [Java main() Method Explained – Baeldung](https://www.baeldung.com/java-main-method) (cập nhật lần cuối: 13/5/2026)

## 1. Tổng quan

Mọi chương trình đều cần một **điểm bắt đầu** để thực thi. Với chương trình Java, đó chính là **method `main`**.

Chúng ta đã quá quen với việc viết method `main` mỗi khi code, đến mức không còn để ý đến các chi tiết của nó. Trong bài viết ngắn này, ta sẽ phân tích method này và giới thiệu vài cách viết khác.

## 2. Chữ ký (signature) thông dụng

Mẫu method `main` thông dụng nhất là:

```java
public static void main(String[] args) { }
```

Đó là cách ta được học, cũng là cách IDE tự động sinh code cho ta. Nhưng đó **không phải dạng duy nhất** của method này. Vẫn có vài biến thể hợp lệ khác, và không phải lập trình viên nào cũng để ý đến điều đó.

Trước khi đi vào các chữ ký đó, hãy xem lại ý nghĩa từng từ khóa trong chữ ký thông dụng:

- **`public`**: access modifier (phạm vi truy cập), nghĩa là ai cũng thấy được method này
- **`static`**: method có thể được gọi trực tiếp từ lớp, không cần tạo đối tượng để có tham chiếu rồi mới dùng
- **`void`**: method này không trả về giá trị nào
- **`main`**: tên của method, đây là định danh mà **JVM tìm kiếm** khi thực thi một chương trình Java

Tham số `args` biểu diễn các giá trị mà method nhận vào. Đây là cách ta **truyền đối số cho chương trình** khi khởi động nó.

Tham số `args` là một **mảng `String`**. Ví dụ với lệnh sau:

```bash
java CommonMainMethodSignature foo bar
```

ta đang chạy một chương trình Java tên `CommonMainMethodSignature` và truyền vào 2 đối số: `foo` và `bar`. Bên trong method `main`, ta truy cập các giá trị này qua `args[0]` (giá trị `foo`) và `args[1]` (giá trị `bar`).

Ví dụ tiếp theo kiểm tra `args` để quyết định nạp cấu hình test hay production:

```java
public static void main(String[] args) {
    if (args.length > 0) {
        if (args[0].equals("test")) {
            // nạp cấu hình test
        } else if (args[0].equals("production")) {
            // nạp cấu hình production
        }
    }
}
```

Cũng nên nhớ rằng **IDE cũng có thể truyền đối số** cho chương trình (qua cấu hình Run Configuration).

## 3. Các cách viết method main() khác

Hãy xem vài cách viết method `main` khác. Dù không phổ biến lắm, chúng đều là chữ ký hợp lệ.

Lưu ý rằng các cách này **không dành riêng cho method `main`**. Chúng dùng được với bất kỳ method Java nào, và vì vậy cũng hợp lệ với method `main`.

Dấu ngoặc vuông có thể đặt cạnh `String` như mẫu thông dụng, hoặc cạnh `args` ở bên trái hay bên phải:

```java
public static void main(String []args) { }
```

```java
public static void main(String args[]) { }
```

Đối số có thể được biểu diễn dưới dạng **varargs** (số lượng đối số thay đổi):

```java
public static void main(String...args) { }
```

Ta thậm chí có thể thêm **`strictfp`** cho method `main()`. Từ khóa này dùng để đảm bảo tính tương thích giữa các bộ xử lý khi làm việc với số thực dấu phẩy động:

```java
public strictfp static void main(String[] args) { }
```

> 📝 Ghi chú của người dịch: từ **Java 17** (JEP 306), mọi phép tính số thực đều mặc định "strict", nên `strictfp` không còn tác dụng. Trình biên dịch sẽ cảnh báo: `as of release 17, all floating-point expressions are evaluated strictly and 'strictfp' is not required`.

`synchronized` và `final` cũng là các từ khóa hợp lệ cho method `main`, nhưng ở đây chúng không có tác dụng gì.

Mặt khác, `final` có thể đặt trước `args` để ngăn mảng bị sửa đổi:

```java
public static void main(final String[] args) { }
```

> ⚠️ Ghi chú của người dịch: câu "ngăn mảng bị sửa đổi" **không chính xác**. `final` chỉ ngăn **gán lại biến** `args` (ví dụ `args = new String[0];` sẽ lỗi). Còn **nội dung** mảng vẫn sửa được: `args[0] = "changed";` biên dịch và chạy bình thường (đã kiểm tra).

Để kết thúc phần ví dụ, ta có thể viết method `main` với tất cả các từ khóa trên (tất nhiên, bạn gần như sẽ không bao giờ dùng cách này trong ứng dụng thực tế):

```java
final static synchronized strictfp void main(final String[] args) { }
```

> ⚠️ Ghi chú của người dịch: ví dụ này **thiếu `public`**, nên với **Java 21 trở về trước** chương trình **không chạy được**. JVM báo `Error: Main method not found in class ..., please define the main method as: public static void main(String[] args)` (đã kiểm tra trên JDK 21). Muốn chạy được thì thêm `public`: `public final static synchronized strictfp void main(final String[] args) { }`.
>
> Từ **Java 25** (JEP 512, *Compact Source Files and Instance Main Methods*), quy tắc được nới lỏng: method `main` chỉ cần **không phải `private`**, có thể **bỏ `static`** và **bỏ cả tham số `args`**. Ví dụ, một file chỉ chứa dòng sau vẫn chạy được:
>
> ```java
> void main() {
>     IO.println("Hello");
> }
> ```
>
> Trên Java 21, cú pháp này vẫn là tính năng preview (phải bật `--enable-preview`).

## 4. Có nhiều hơn một method main()

Ta cũng có thể định nghĩa **nhiều method `main`** trong ứng dụng (mỗi method nằm trong một lớp khác nhau).

Thực tế, có người dùng cách này như một kỹ thuật test sơ khai để kiểm tra từng lớp riêng lẻ (dù các framework test như **JUnit** phù hợp hơn nhiều cho việc này).

Để chỉ định method `main` nào JVM sẽ chạy làm **điểm vào** của ứng dụng, ta dùng file **`MANIFEST.MF`**. Trong manifest, ta khai báo lớp chính (main class):

```
Main-Class: mypackage.ClassWithMainMethod
```

Cách này chủ yếu được dùng khi tạo file **`.jar` thực thi được**. Ta chỉ định lớp nào chứa method `main` để bắt đầu chạy thông qua file manifest đặt tại `META-INF/MANIFEST.MF` (mã hóa UTF-8).

> 📝 Ghi chú của người dịch: khi chạy trực tiếp bằng lệnh `java`, ta chọn main class bằng cách ghi tên lớp: `java mypackage.ClassWithMainMethod`. Manifest chỉ có tác dụng khi chạy bằng `java -jar app.jar`.

## 5. Kết luận

Bài viết đã trình bày chi tiết về method `main` và một số dạng khác của nó, kể cả những dạng mà đa số lập trình viên ít gặp.

Hãy nhớ rằng, dù mọi ví dụ ở trên đều hợp lệ về mặt cú pháp, chúng chỉ phục vụ mục đích học tập. Phần lớn thời gian ta vẫn sẽ dùng **chữ ký thông dụng** để làm việc.
