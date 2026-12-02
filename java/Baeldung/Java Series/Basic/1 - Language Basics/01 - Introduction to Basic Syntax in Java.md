# Giới thiệu về Cú pháp Cơ bản trong Java

> Nguồn: [Introduction to Basic Syntax in Java – Baeldung](https://www.baeldung.com/java-syntax) (cập nhật lần cuối: 8/1/2026)

## 1. Tổng quan

Java là một ngôn ngữ lập trình **hướng đối tượng** và **định kiểu tĩnh** (statically-typed). Java cũng **độc lập nền tảng** (platform-independent) — chương trình Java có thể được viết và biên dịch trên một loại máy, ví dụ Windows, rồi chạy trên máy khác, ví dụ MacOS, mà không cần sửa mã nguồn.

Trong bài này, chúng ta sẽ tìm hiểu những điều cơ bản về cú pháp Java.

## 2. Kiểu dữ liệu

Java có hai nhóm kiểu dữ liệu lớn: **kiểu nguyên thủy** (primitive types) và **kiểu đối tượng/tham chiếu** (objects/reference types).

**Kiểu nguyên thủy** là các kiểu dữ liệu cơ bản, lưu dữ liệu đơn giản và là nền tảng cho việc xử lý dữ liệu. Ví dụ, Java có các kiểu nguyên thủy cho số nguyên (`int`, `long`, `byte`, `short`), số thực dấu phẩy động (`float` và `double`), ký tự (`char`) và giá trị logic (`boolean`).

Ngược lại, **kiểu tham chiếu** là các đối tượng chứa tham chiếu tới giá trị và/hoặc các đối tượng khác, hoặc tới giá trị đặc biệt `null` để biểu thị việc không có giá trị.

Lớp `String` là một ví dụ điển hình của kiểu tham chiếu. Một thể hiện (instance) của lớp, gọi là một **đối tượng** (object), biểu diễn một chuỗi ký tự, chẳng hạn `"Hello World"`.

## 3. Khai báo biến trong Java

Để khai báo một biến trong Java, ta phải chỉ rõ **tên** (còn gọi là định danh – identifier) và **kiểu** của nó. Xem ví dụ đơn giản:

```java
int a;
int b;
double c;
```

Trong ví dụ trên, các biến sẽ nhận **giá trị khởi tạo mặc định** dựa trên kiểu đã khai báo. Vì ta khai báo biến kiểu `int` và `double`, giá trị mặc định lần lượt là `0` và `0.0`.

> ⚠️ Ghi chú của người dịch: giá trị mặc định chỉ áp dụng cho **field** (biến thành viên của lớp). **Biến cục bộ** trong method thì không có giá trị mặc định — dùng nó trước khi gán sẽ bị lỗi biên dịch `variable might not have been initialized`.

Ngoài ra, ta có thể dùng **toán tử gán** (`=`) để khởi tạo biến ngay khi khai báo:

```java
int a = 10;
```

Ở ví dụ trên, ta khai báo một biến có định danh `a` kiểu `int`, gán giá trị `10` cho nó bằng toán tử gán (`=`), và kết thúc câu lệnh bằng dấu chấm phẩy (`;`). Trong Java, **bắt buộc** mọi câu lệnh phải kết thúc bằng dấu chấm phẩy.

**Định danh** là một tên có độ dài bất kỳ, gồm chữ cái, chữ số, dấu gạch dưới và ký hiệu đô-la, tuân theo các quy tắc sau:

- bắt đầu bằng một chữ cái, dấu gạch dưới (`_`) hoặc ký hiệu đô-la (`$`)
- không được là từ khóa dành riêng (reserved keyword)
- không được là `true`, `false` hoặc `null`

Hãy mở rộng đoạn code trên với một phép tính số học đơn giản:

```java
int a = 10;
int b = 5;
double c = a + b;
System.out.println( a + " + " + b + " = " + c);
```

Ba dòng đầu có thể đọc là: “gán giá trị 10 cho `a`, gán giá trị 5 cho `b`, cộng giá trị của `a` và `b` rồi gán kết quả cho `c`”. Ở dòng cuối, ta in kết quả ra console:

```
10 + 5 = 15.0
```

Việc khai báo và khởi tạo biến thuộc các kiểu khác cũng theo cú pháp như trên. Ví dụ, khai báo các biến kiểu `String`, `char` và `boolean`:

```java
String name = "Baeldung Blog";
char toggler = 'Y';
boolean isVerified = true;
```

Cần nhấn mạnh: điểm khác biệt chính khi viết giá trị literal của `char` và `String` là **số lượng dấu nháy** bao quanh giá trị. Vì vậy, `'a'` là một `char`, còn `"a"` là một `String`.

## 4. Mảng (Arrays)

**Mảng** là một kiểu tham chiếu có thể lưu một tập hợp các giá trị cùng một kiểu xác định. Cú pháp chung để khai báo mảng trong Java:

```java
type[] identifier = new type[length];
```

`type` có thể là bất kỳ kiểu nguyên thủy hoặc kiểu tham chiếu nào.

Ví dụ, khai báo một mảng chứa tối đa 100 số nguyên:

```java
int[] numbers = new int[100];
```

Để truy cập một phần tử cụ thể của mảng, hoặc gán giá trị cho một phần tử, ta dùng tên biến kèm **chỉ số** (index):

```java
numbers[0] = 1;
numbers[1] = 2;
numbers[2] = 3;
int thirdElement = numbers[2];
```

Trong Java, chỉ số mảng **bắt đầu từ 0**. Phần tử đầu tiên ở chỉ số 0, phần tử thứ hai ở chỉ số 1, và cứ thế tiếp tục.

Ngoài ra, ta có thể lấy độ dài mảng qua `numbers.length`:

```java
int lengthOfNumbersArray = numbers.length;
```

## 5. Từ khóa trong Java

**Từ khóa** (keywords) là các từ dành riêng mang ý nghĩa đặc biệt trong Java.

Ví dụ, `public`, `static`, `class`, `main`, `new`, `instanceof` là các từ khóa trong Java, vì vậy ta không thể dùng chúng làm định danh (tên biến).

> ⚠️ Ghi chú của người dịch: thực ra `main` **không phải** từ khóa — nó chỉ là tên method quy ước làm điểm vào chương trình, và `int main = 1;` vẫn biên dịch được. Các từ còn lại trong danh sách đúng là từ khóa.

## 6. Toán tử trong Java

Đã thấy toán tử gán (`=`) ở trên, giờ hãy khám phá một số loại toán tử khác trong Java.

### 6.1. Toán tử số học

Java hỗ trợ các toán tử số học sau để viết logic tính toán:

- `+` (cộng; cũng dùng để nối chuỗi)
- `-` (trừ)
- `*` (nhân)
- `/` (chia)
- `%` (chia lấy dư – modulus)

Ta đã dùng toán tử cộng (`+`) trong ví dụ trước để cộng hai biến. Các toán tử số học khác được dùng tương tự.

Một công dụng khác của `+` là **nối chuỗi** (concatenation) để tạo thành một chuỗi mới:

```java
String output = a + " + " + b + " = " + c;
```

### 6.2. Toán tử logic

Ngoài toán tử số học, Java hỗ trợ các toán tử logic sau để đánh giá biểu thức boolean:

- `&&` (VÀ – AND)
- `||` (HOẶC – OR)
- `!` (PHỦ ĐỊNH – NOT)

Xem các đoạn code minh họa toán tử AND và OR. Ví dụ đầu tiên là lệnh in chạy khi biến `number` chia hết cho 2 **VÀ** cho 3:

```java
int number = 6;

if (number % 2 == 0 && number % 3 == 0) {
    System.out.println(number + " is divisible by 2 AND 3");
}
```

Còn ví dụ thứ hai chạy khi `number` chia hết cho 2 **HOẶC** cho 5:

```java
if (number % 2 == 0 || number % 5 == 0) {
    System.out.println(number + " is divisible by 2 OR 5");
}
```

### 6.3. Toán tử so sánh

Khi cần so sánh giá trị của một biến với biến khác, ta dùng các toán tử so sánh của Java:

- `<` (nhỏ hơn)
- `<=` (nhỏ hơn hoặc bằng)
- `>` (lớn hơn)
- `>=` (lớn hơn hoặc bằng)
- `==` (bằng)
- `!=` (KHÔNG bằng)

Ví dụ, dùng toán tử so sánh để xác định một người có đủ điều kiện bỏ phiếu hay không:

```java
public boolean canVote(int age) {
    if(age < 18) {
        return false;
    }
    return true;
}
```

## 7. Cấu trúc chương trình Java

Đã học về kiểu dữ liệu, biến và vài toán tử cơ bản, giờ hãy xem cách ghép chúng lại thành một chương trình đơn giản, chạy được.

Đơn vị cơ bản của chương trình Java là **lớp** (Class). Một lớp có thể có một hoặc nhiều **trường** (fields – đôi khi gọi là thuộc tính/properties), **phương thức** (methods), và cả các thành viên lớp khác gọi là **lớp lồng** (inner classes).

Để một lớp có thể chạy được, nó phải có **method `main`**. Method `main` là **điểm vào** (entry point) của chương trình.

Hãy viết một lớp đơn giản, chạy được, để thử một đoạn code ở trên:

```java
public class SimpleAddition {

    public static void main(String[] args) {
        int a = 10;
        int b = 5;
        double c = a + b;
        System.out.println( a + " + " + b + " = " + c);
    }
}
```

Tên lớp là `SimpleAddition`, bên trong có method `main` chứa logic của ta. Đoạn code nằm giữa cặp dấu ngoặc nhọn mở và đóng được gọi là **khối code** (code block).

Mã nguồn của chương trình Java được lưu trong file có phần mở rộng `.java`.

## 8. Biên dịch và chạy chương trình

Để chạy mã nguồn, trước tiên ta cần **biên dịch** nó. Quá trình này sinh ra một file nhị phân (bytecode) có phần mở rộng `.class`. Ta có thể chạy file này trên bất kỳ máy nào có cài **Java Runtime Environment (JRE)**.

Lưu mã nguồn ở ví dụ trên vào file tên `SimpleAddition.java` và chạy lệnh sau tại thư mục chứa file:

```bash
javac SimpleAddition.java
```

Để chạy chương trình, chỉ cần:

```bash
java SimpleAddition
```

Kết quả in ra console giống như đã thấy ở trên:

```
10 + 5 = 15.0
```

## 9. Kết luận

Trong bài này, chúng ta đã xem qua một số cú pháp cơ bản của Java. Cũng như mọi ngôn ngữ lập trình khác, nó sẽ trở nên đơn giản hơn khi bạn luyện tập thường xuyên.
