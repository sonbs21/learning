# Cấu trúc điều khiển trong Java

> Nguồn: [Control Structures in Java – Baeldung](https://www.baeldung.com/java-control-structures) (cập nhật lần cuối: 28/9/2026)

## 1. Tổng quan

Hiểu theo nghĩa cơ bản nhất, chương trình là một **danh sách các lệnh**. **Cấu trúc điều khiển** (control structures) là các khối lập trình có thể **thay đổi con đường** mà chương trình đi qua danh sách lệnh đó.

Trong bài này, chúng ta sẽ tìm hiểu các cấu trúc điều khiển trong Java.

Có ba loại cấu trúc điều khiển:

- **Rẽ nhánh có điều kiện** (Conditional Branches): dùng để chọn giữa hai hay nhiều con đường. Java có ba loại: `if/else/else if`, **toán tử ba ngôi** (ternary operator) và `switch`.
- **Vòng lặp** (Loops): dùng để duyệt qua nhiều giá trị/đối tượng và chạy lặp lại một khối code nhất định. Các loại vòng lặp cơ bản trong Java là `for`, `while` và `do while`.
- **Lệnh rẽ nhánh** (Branching Statements): dùng để thay đổi luồng điều khiển bên trong vòng lặp. Java có hai loại: `break` và `continue`.

## 2. If/Else/Else If

Lệnh `if/else` là cấu trúc điều khiển cơ bản nhất, nhưng cũng có thể coi là **nền tảng của việc ra quyết định** trong lập trình.

Dù `if` có thể dùng một mình, trường hợp phổ biến nhất là chọn giữa hai con đường với `if/else`:

```java
if (count > 2) {
    System.out.println("Count is higher than 2");
} else {
    System.out.println("Count is lower or equal than 2");
}
```

Về lý thuyết, ta có thể nối chuỗi hoặc lồng các khối `if/else` vô hạn, nhưng việc này làm **code khó đọc**, vì vậy không được khuyến khích.

Phần còn lại của bài sẽ giới thiệu các lệnh thay thế.

> 📝 Ghi chú của người dịch: bài gốc chưa có ví dụ cho `else if`. Dạng nối chuỗi trông như sau:
>
> ```java
> if (count > 2) {
>     System.out.println("Count is higher than 2");
> } else if (count == 2) {
>     System.out.println("Count is equal to 2");
> } else {
>     System.out.println("Count is lower than 2");
> }
> ```

## 3. Toán tử ba ngôi (Ternary Operator)

Ta có thể dùng **toán tử ba ngôi** như một biểu thức viết tắt, hoạt động giống lệnh `if/else`.

Xem lại ví dụ `if/else` ở trên:

```java
if (count > 2) {
    System.out.println("Count is higher than 2");
} else {
    System.out.println("Count is lower or equal than 2");
}
```

Ta có thể viết lại bằng toán tử ba ngôi như sau:

```java
System.out.println(count > 2 ? "Count is higher than 2" : "Count is lower or equal than 2");
```

Cú pháp: `điều_kiện ? giá_trị_nếu_đúng : giá_trị_nếu_sai`.

Dù toán tử ba ngôi có thể giúp code dễ đọc hơn, nó **không phải lúc nào cũng thay thế tốt** cho `if/else` (ví dụ khi mỗi nhánh có nhiều lệnh, hoặc khi lồng nhiều toán tử ba ngôi vào nhau).

## 4. Switch

Nếu có nhiều trường hợp để lựa chọn, ta có thể dùng lệnh `switch`.

Xem một ví dụ đơn giản:

```java
int count = 3;
switch (count) {
case 0:
    System.out.println("Count is equal to 0");
    break;
case 1:
    System.out.println("Count is equal to 1");
    break;
default:
    System.out.println("Count is either negative, or higher than 1");
    break;
}
```

Ba lệnh `if/else` trở lên có thể khó đọc. Một trong những cách khắc phục là dùng `switch` như ở trên.

Cũng cần nhớ rằng `switch` có những **giới hạn về phạm vi và kiểu đầu vào** cần lưu ý trước khi dùng.

> 📝 Ghi chú của người dịch:
> - **Kiểu đầu vào**: `switch` kiểu cổ điển chỉ nhận `byte`, `short`, `char`, `int` (và các lớp bọc tương ứng), `String` (từ Java 7) và `enum`. **Không** nhận `long`, `float`, `double`, `boolean`. Từ **Java 21**, *pattern matching for switch* cho phép `switch` trên mọi kiểu đối tượng.
> - **Quên `break`**: nếu thiếu `break`, code sẽ "rơi" (fall-through) xuống chạy tiếp các `case` bên dưới.
> - **Cú pháp mới** (từ Java 14): `switch` dạng mũi tên không bị fall-through và có thể trả về giá trị:
>
> ```java
> String message = switch (count) {
>     case 0 -> "Count is equal to 0";
>     case 1 -> "Count is equal to 1";
>     default -> "Count is either negative, or higher than 1";
> };
> System.out.println(message);
> ```

## 5. Vòng lặp (Loops)

Ta dùng vòng lặp khi cần **lặp lại cùng một đoạn code nhiều lần liên tiếp**.

Xem ví dụ nhanh so sánh vòng lặp `for` và `while`:

```java
for (int i = 1; i <= 50; i++) {
    methodToRepeat();
}

int whileCounter = 1;
while (whileCounter <= 50) {
    methodToRepeat();
    whileCounter++;
}
```

Cả hai khối code trên đều gọi `methodToRepeat` **50 lần**.

> 📝 Ghi chú của người dịch: bài gốc nhắc đến `do while` ở phần Tổng quan nhưng không có ví dụ. Điểm khác biệt là `do while` kiểm tra điều kiện **sau** khi chạy thân vòng lặp, nên thân vòng lặp **luôn chạy ít nhất 1 lần**:
>
> ```java
> int doWhileCounter = 1;
> do {
>     methodToRepeat();
>     doWhileCounter++;
> } while (doWhileCounter <= 50);
> ```

## 6. Break

Ta dùng `break` để **thoát sớm** khỏi vòng lặp.

Xem ví dụ nhanh:

```java
List<String> names = getNameList();
String targetName = "John Doe";

for (String name : names) {
    if (name.equals(targetName)) {
        break;
    }
}
```

Ở đây, ta đang tìm một tên trong danh sách tên, và muốn **dừng tìm** ngay khi đã thấy.

Bình thường một vòng lặp sẽ chạy đến hết, nhưng ở đây ta dùng `break` để "đi tắt" và thoát sớm.

## 7. Continue

Nói đơn giản, `continue` nghĩa là **bỏ qua phần còn lại của lần lặp hiện tại** và chuyển sang lần lặp tiếp theo:

```java
List<String> names = getNameList();
String targetName = "John Doe";
for (String name : names) {
    if (name.equals(targetName)) {
        continue;
    }
    list += name;
}
```

Ở đây, ta bỏ qua việc nối các tên trùng vào danh sách.

> ⚠️ Ghi chú của người dịch: ví dụ này có hai chỗ chưa đúng:
> - Biến `list` **chưa được khai báo**. Nếu `list` là một `List` thì `+=` sẽ **không biên dịch được**. Đoạn code chỉ chạy được nếu `list` là một `String` (khi đó `+=` là phép nối chuỗi), ví dụ `String list = "";`.
> - Code không loại bỏ "tên trùng" nói chung mà chỉ **bỏ qua đúng tên `targetName`** ("John Doe").
>
> Phiên bản đầy đủ, chạy được:
>
> ```java
> List<String> names = List.of("Alice", "John Doe", "Bob");
> String targetName = "John Doe";
> List<String> result = new ArrayList<>();
> for (String name : names) {
>     if (name.equals(targetName)) {
>         continue;
>     }
>     result.add(name);
> }
> // result = [Alice, Bob]
> ```

Như đã thấy, `break` và `continue` có thể rất tiện khi duyệt vòng lặp, dù chúng thường có thể được viết lại bằng lệnh `return` hoặc logic khác.

## 8. Kết luận

Trong bài viết ngắn này, chúng ta đã tìm hiểu cấu trúc điều khiển là gì và cách dùng chúng để quản lý luồng điều khiển trong chương trình Java.
