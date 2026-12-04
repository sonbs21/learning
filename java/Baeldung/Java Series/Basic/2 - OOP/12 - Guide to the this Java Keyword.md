# Hướng dẫn về từ khóa `this` trong Java

> Nguồn: [Guide to the this Java Keyword – Baeldung](https://www.baeldung.com/java-this) (cập nhật lần cuối: 5/1/2024)

## 1. Giới thiệu

Trong bài này, ta sẽ xem từ khóa **`this`** trong Java.

Trong Java, **`this` là tham chiếu tới object hiện tại**, tức object mà method của nó đang được gọi.

Hãy xem cách dùng và khi nào dùng từ khóa này.

## 2. Phân biệt khi field bị che (Field Shadowing)

Từ khóa này hữu ích để **phân biệt biến instance với tham số cục bộ**. Lý do phổ biến nhất là khi tham số của constructor **trùng tên** với field instance:

```java
public class KeywordTest {

    private String name;
    private int age;

    public KeywordTest(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

Như ta thấy, ta dùng `this` với các field instance `name` và `age` để phân biệt chúng với tham số.

> 📝 Ghi chú của người dịch: nếu quên `this` và viết `name = name;`, ta chỉ gán tham số cho **chính nó**. Field `name` vẫn là `null` mà trình biên dịch không báo lỗi. Đây là lỗi rất hay gặp (IDE thường cảnh báo "assignment to itself").

Một cách dùng khác là dùng `this` khi tham số **che** (hide/shadow) field trong phạm vi cục bộ. Bài gốc có link tới bài Variable and Method Hiding với ví dụ cụ thể.

## 3. Gọi constructor khác của cùng class

Từ một constructor, ta có thể dùng **`this()`** để gọi constructor **khác** của cùng class. Ở đây ta dùng `this()` để **nối chuỗi constructor** (constructor chaining), giúp giảm lặp code.

Trường hợp phổ biến nhất là gọi constructor mặc định từ constructor có tham số:

```java
public KeywordTest(String name, int age) {
    this();

    // phần code còn lại
}
```

Hoặc ta có thể gọi constructor có tham số từ constructor không tham số, và truyền vào vài đối số:

```java
public KeywordTest() {
    this("John", 27);
}
```

Lưu ý: `this()` phải là **câu lệnh đầu tiên** trong constructor, nếu không sẽ lỗi biên dịch.

> 📝 Ghi chú của người dịch: hai đoạn trên là **hai lựa chọn riêng biệt**, không được dùng cùng lúc. Nếu constructor A gọi B và B lại gọi A, sẽ có vòng lặp vô hạn. Trình biên dịch phát hiện được điều này. Đã chạy thử, lỗi là `error: recursive constructor invocation`.
>
> Về quy tắc "câu lệnh đầu tiên", xem ghi chú ở bài `4 - A Guide to Constructors in Java.md`: từ Java 25 (JEP 513), quy tắc này đã được nới lỏng.

## 4. Truyền `this` làm đối số

Ở đây ta có method `printInstance()`, nhận một đối số kiểu `KeywordTest`:

```java
public KeywordTest() {
    printInstance(this);
}

public void printInstance(KeywordTest thisKeyword) {
    System.out.println(thisKeyword);
}
```

Bên trong constructor, ta gọi method `printInstance()`. Với `this`, ta truyền tham chiếu tới **instance hiện tại**.

> 📝 Ghi chú của người dịch: truyền `this` ra ngoài **ngay trong constructor** (gọi là "để lọt `this`", *leaking this*) là việc **nên tránh** trong code thật. Lúc đó object **chưa khởi tạo xong**, nên ai nhận được tham chiếu có thể thấy field còn `null`/`0`. Nếu tham chiếu được đưa sang thread khác, còn có nguy cơ về đồng bộ. Gọi method `public` có thể bị override (như `printInstance`) từ constructor cũng có rủi ro tương tự: subclass override method đó sẽ chạy **trước khi** phần constructor của subclass được thực thi.
>
> Cách dùng an toàn và phổ biến hơn là truyền `this` từ **method thường**, ví dụ `button.addListener(this)` hay `other.compareTo(this)`.

## 5. Trả về `this`

Ta cũng có thể dùng từ khóa `this` để **trả về instance hiện tại** từ method.

Để không lặp code, bài gốc có link tới một ví dụ thực tế đầy đủ về cách dùng nó trong **Builder design pattern**.

> 📝 Ghi chú của người dịch: một ví dụ ngắn về cách này. Trả về `this` cho phép **gọi nối chuỗi** (method chaining, hay fluent API):
>
> ```java
> public class Pizza {
>     private String size;
>     private boolean cheese;
>
>     public Pizza size(String size) {
>         this.size = size;
>         return this;      // trả về chính object này
>     }
>
>     public Pizza cheese() {
>         this.cheese = true;
>         return this;
>     }
> }
>
> Pizza p = new Pizza().size("L").cheese();   // nối chuỗi
> ```
>
> `StringBuilder.append()` cũng hoạt động theo cách này (xem bài `3 - Strings/6 - StringBuilder vs StringBuffer in Java.md`).

## 6. Từ khóa `this` trong inner class

Ta cũng dùng `this` để truy cập **instance của class bên ngoài** từ bên trong inner class:

```java
public class KeywordTest {

    private String name;

    class ThisInnerClass {

        boolean isInnerClass = true;

        public ThisInnerClass() {
            KeywordTest thisKeyword = KeywordTest.this;
            String outerString = KeywordTest.this.name;
        }
    }
}
```

Ở đây, bên trong constructor, ta lấy tham chiếu tới instance `KeywordTest` bằng lời gọi **`KeywordTest.this`**. Ta có thể đi sâu hơn và truy cập biến instance, như field `KeywordTest.this.name`.

> 📝 Ghi chú của người dịch: bên trong `ThisInnerClass`, chữ `this` trơn trỏ tới object **`ThisInnerClass`**, còn `KeywordTest.this` trỏ tới object **bên ngoài**. Cú pháp `TênClassNgoài.this` chỉ cần khi có xung đột tên, hoặc khi muốn lấy chính object bên ngoài. Xem thêm ví dụ `Building.this.address` ở bài `11 - Composition, Aggregation, and Association in Java.md`.
>
> Lưu ý thêm: **trong lambda**, `this` trỏ tới object của class **bao quanh** lambda. Còn **trong anonymous class**, `this` trỏ tới chính object anonymous đó.

## 7. Kết luận

Trong bài này, ta đã tìm hiểu từ khóa `this` trong Java.

> 📝 Ghi chú của người dịch: `this` gắn với **một instance**, nên **không dùng được** trong ngữ cảnh `static` (method `static`, khối `static`). Đã chạy thử, lỗi là `error: non-static variable this cannot be referenced from a static context`.

## Tóm tắt nhanh

| Cách dùng | Cú pháp | Mục đích |
|---|---|---|
| Phân biệt field và tham số | `this.name = name;` | Tránh field bị che |
| Gọi constructor khác | `this(...)` | Nối chuỗi constructor, tránh lặp code |
| Truyền object hiện tại | `foo(this)` | Đăng ký listener, callback... (tránh làm trong constructor) |
| Trả về object hiện tại | `return this;` | Fluent API, builder |
| Lấy object của class ngoài | `Outer.this` | Từ trong inner class |
