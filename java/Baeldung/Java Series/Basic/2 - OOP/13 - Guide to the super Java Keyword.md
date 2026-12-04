# Hướng dẫn về từ khóa `super` trong Java

> Nguồn: [Guide to the super Java Keyword – Baeldung](https://www.baeldung.com/java-super) (cập nhật lần cuối: 8/1/2024)

## 1. Giới thiệu

Trong bài ngắn này, ta sẽ xem từ khóa **`super`** trong Java.

Nói đơn giản, ta dùng từ khóa `super` để **truy cập lớp cha**.

Hãy xem các cách dùng của từ khóa cốt lõi này.

## 2. `super` với constructor

Ta có thể dùng **`super()`** để gọi constructor mặc định của lớp cha. Nó phải là **câu lệnh đầu tiên** trong constructor.

Trong ví dụ, ta dùng `super(message)` với đối số kiểu `String`:

```java
public class SuperSub extends SuperBase {

    public SuperSub(String message) {
        super(message);
    }
}
```

Hãy tạo một instance của lớp con và xem chuyện gì xảy ra phía sau:

```java
SuperSub child = new SuperSub("message from the child class");
```

Từ khóa `new` gọi constructor của `SuperSub`. Constructor này **gọi constructor của lớp cha trước**, và truyền đối số `String` cho nó.

> 📝 Ghi chú của người dịch: chính xác hơn, `super()` (không đối số) gọi constructor **không tham số** của lớp cha, còn `super(...)` có đối số thì gọi constructor tương ứng. Nếu ta không tự viết `this(...)` hay `super(...)`, trình biên dịch sẽ **tự chèn `super()`**. Khi đó, nếu lớp cha không có constructor không tham số thì sẽ lỗi biên dịch (xem ví dụ `Waitress extends Person` ở bài `9 - Inheritance and Composition in Java.md`).

## 3. Truy cập biến của lớp cha

Hãy tạo lớp cha có biến instance `message`:

```java
public class SuperBase {
    String message = "super class";

    // constructor mặc định

    public SuperBase(String message) {
        this.message = message;
    }
}
```

Giờ tạo lớp con có biến **cùng tên**:

```java
public class SuperSub extends SuperBase {

    String message = "child class";

    public void getParentMessage() {
        System.out.println(super.message);
    }
}
```

Ta truy cập được biến của lớp cha từ lớp con bằng từ khóa `super`.

> 📝 Ghi chú của người dịch: như đã nói ở bài `8 - Guide to Inheritance in Java.md` (mục 6.1), đặt field trùng tên với lớp cha là **field hiding**. Nó hợp lệ nhưng dễ gây nhầm lẫn, nên tránh trong code thật. Ví dụ ở đây chỉ để minh họa `super.message`.

## 4. `super` với method overriding

Trước khi đi tiếp, bài gốc khuyên đọc lại hướng dẫn về method overriding (bài `10 - Method Overloading and Overriding in Java.md`).

Thêm một method instance vào lớp cha:

```java
public class SuperBase {

    String message = "super class";

    public void printMessage() {
        System.out.println(message);
    }
}
```

Và override method `printMessage()` ở lớp con:

```java
public class SuperSub extends SuperBase {

    String message = "child class";

    public SuperSub() {
        super.printMessage();
        printMessage();
    }

    public void printMessage() {
        System.out.println(message);
    }
}
```

Ta có thể dùng `super` để gọi method **đã bị override** từ lớp con. Lời gọi `super.printMessage()` trong constructor sẽ gọi method của lớp cha `SuperBase`.

> 📝 Ghi chú của người dịch: đã chạy thử, `new SuperSub()` in ra:
>
> ```
> super class
> child class
> ```
>
> Dòng đầu từ `super.printMessage()`, dòng sau từ `printMessage()` (bản của lớp con).
>
> **Cạm bẫy liên quan:** nếu chính **constructor của lớp cha** gọi `printMessage()`, phiên bản được chạy là bản **override ở lớp con**. Lúc đó field `message` của lớp con **chưa được gán**, vì field của lớp con chỉ khởi tạo **sau khi** constructor lớp cha chạy xong (xem thứ tự khởi tạo ở bài `5 - A Guide to Java Initialization.md`). Đã chạy thử, kết quả là:
>
> ```
> [base ctor calls printMessage: null
> super class
> child class
> ```
>
> Dòng đầu in ra `null`. Vì vậy: **đừng gọi method có thể bị override từ constructor**.
>
> Vài lưu ý khác về `super`:
>
> - **Không có `super.super`**. Ta chỉ đi lên được **một** cấp.
> - `super` cũng như `this`, **không dùng được** trong ngữ cảnh `static`.
> - Với interface có method `default`, cú pháp là `TênInterface.super.method()` (xem bài `7 - Java Interfaces.md`).

## 5. Kết luận

Trong bài này, ta đã tìm hiểu từ khóa `super`.

## Tóm tắt nhanh

| Cách dùng | Cú pháp | Ý nghĩa |
|---|---|---|
| Gọi constructor lớp cha | `super(...)` | Phải là câu lệnh đầu (trước Java 25). Không viết thì compiler tự chèn `super()` |
| Truy cập field lớp cha bị che | `super.field` | Lấy field của cha khi con có field trùng tên |
| Gọi method lớp cha bị override | `super.method()` | Tái sử dụng logic của cha rồi bổ sung thêm |
| Gọi default method của interface | `Iface.super.method()` | Giải quyết xung đột default method |
