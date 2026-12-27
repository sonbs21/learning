# Giới thiệu về Kiểu Nguyên thủy trong Java

> Nguồn: [Introduction to Java Primitives – Baeldung](https://www.baeldung.com/java-primitives) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

Ngôn ngữ lập trình Java có **8 kiểu dữ liệu nguyên thủy** (primitive data types).

Trong bài này, chúng ta sẽ xem các kiểu nguyên thủy là gì và lần lượt đi qua từng kiểu.

## 2. Các kiểu dữ liệu nguyên thủy

8 kiểu nguyên thủy được định nghĩa trong Java là `int`, `byte`, `short`, `long`, `float`, `double`, `boolean` và `char`. Chúng **không được coi là đối tượng** và biểu diễn các **giá trị thô** (raw values).

Chúng được lưu trực tiếp trên **stack** (xem thêm bài về quản lý bộ nhớ trong Java).

> ⚠️ Ghi chú của người dịch: chỉ **biến cục bộ** kiểu nguyên thủy mới nằm trên stack. Nếu là **field** của một đối tượng thì giá trị nguyên thủy nằm trong đối tượng đó, tức là trên **heap**.

Chúng ta sẽ xem kích thước lưu trữ, giá trị mặc định và ví dụ cách dùng từng kiểu.

Bắt đầu với bảng tra cứu nhanh:

| Kiểu | Kích thước (bit) | Nhỏ nhất | Lớn nhất | Ví dụ |
|---|---|---|---|---|
| `byte` | 8 | -2⁷ | 2⁷ – 1 | `byte b = 100;` |
| `short` | 16 | -2¹⁵ | 2¹⁵ – 1 | `short s = 30_000;` |
| `int` | 32 | -2³¹ | 2³¹ – 1 | `int i = 100_000_000;` |
| `long` | 64 | -2⁶³ | 2⁶³ – 1 | `long l = 100_000_000_000_000;` |
| `float` | 32 | -2⁻¹⁴⁹ | (2 – 2⁻²³)·2¹²⁷ | `float f = 1.456f;` |
| `double` | 64 | -2⁻¹⁰⁷⁴ | (2 – 2⁻⁵²)·2¹⁰²³ | `double f = 1.456789012345678;` |
| `char` | 16 | 0 | 2¹⁶ – 1 | `char c = 'c';` |
| `boolean` | 1 | – | – | `boolean b = true;` |

> ⚠️ Ghi chú của người dịch (bảng trên giữ nguyên như bài gốc, nhưng có 2 chỗ sai):
> - `long l = 100_000_000_000_000;` **không biên dịch được** (lỗi `integer number too large`). Literal số nguyên mặc định là `int`, nên phải thêm hậu tố `L`: `100_000_000_000_000L`.
> - Cột "Nhỏ nhất" của `float`/`double` thực ra ghi **số dương nhỏ nhất** (2⁻¹⁴⁹, 2⁻¹⁰⁷⁴). Giá trị âm nhỏ nhất thật sự là số đối của cột "Lớn nhất": -(2 – 2⁻²³)·2¹²⁷ và -(2 – 2⁻⁵²)·2¹⁰²³.

### 2.1. int

Kiểu nguyên thủy đầu tiên ta tìm hiểu là `int`. Còn gọi là **số nguyên** (integer), kiểu `int` chứa một khoảng rộng các giá trị số **không có phần thập phân**.

Cụ thể, Java lưu nó bằng **32 bit** bộ nhớ. Nói cách khác, nó biểu diễn được các giá trị từ **-2,147,483,648** (-2³¹) đến **2,147,483,647** (2³¹ – 1).

Từ Java 8, có thể lưu giá trị **số nguyên không dấu** (unsigned) lên tới 4,294,967,295 (2³² – 1) bằng các hàm hỗ trợ đặc biệt mới (ví dụ `Integer.toUnsignedString`, `Integer.divideUnsigned`, …).

Khai báo `int` rất đơn giản:

```java
int x = 424_242;

int y;
```

Giá trị mặc định của một `int` được khai báo mà không gán là `0`.

Nếu biến được khai báo **bên trong method**, ta phải gán giá trị trước khi dùng nó.

Ta có thể thực hiện mọi phép toán số học chuẩn trên `int`. Chỉ cần lưu ý rằng **phần thập phân sẽ bị cắt bỏ** khi tính toán trên số nguyên (ví dụ `7 / 2` cho ra `3`).

### 2.2. byte

`byte` là kiểu nguyên thủy tương tự `int`, chỉ khác là nó chiếm **8 bit** bộ nhớ. Đó là lý do nó được gọi là byte. Vì kích thước nhỏ như vậy, `byte` chỉ chứa được giá trị từ **-128** (-2⁷) đến **127** (2⁷ – 1).

Cách tạo `byte`:

```java
byte b = 100;

byte empty;
```

Giá trị mặc định của `byte` cũng là `0`.

### 2.3. short

Điểm dừng tiếp theo trong danh sách kiểu nguyên thủy của Java là `short`.

Nếu muốn tiết kiệm bộ nhớ mà `byte` lại quá nhỏ, ta có thể dùng kiểu nằm giữa `byte` và `int`: `short`.

Với **16 bit** bộ nhớ, nó bằng một nửa `int` và gấp đôi `byte`. Khoảng giá trị của nó là **-32,768** (-2¹⁵) đến **32,767** (2¹⁵ – 1).

`short` được khai báo như sau:

```java
short s = 20_020;

short s;
```

> ⚠️ Ghi chú của người dịch: hai dòng trên chỉ minh họa hai cách khai báo. Nếu đặt chung trong cùng một method thì sẽ lỗi `variable s is already defined` vì trùng tên biến. Các ví dụ `long l`, `float f`, `double d`, `boolean b`, `char c` bên dưới cũng vậy.

Cũng giống các kiểu khác, giá trị mặc định là `0`. Ta cũng có thể dùng mọi phép toán số học chuẩn trên nó.

### 2.4. long

Kiểu nguyên thủy cuối cùng liên quan đến số nguyên là `long`.

`long` là "anh lớn" của `int`. Nó được lưu trong **64 bit** bộ nhớ, nên chứa được tập giá trị lớn hơn đáng kể.

Giá trị của `long` nằm trong khoảng **-9,223,372,036,854,775,808** (-2⁶³) đến **9,223,372,036,854,775,807** (2⁶³ – 1).

Khai báo đơn giản:

```java
long l = 1_234_567_890;

long l;
```

Như các kiểu số nguyên khác, mặc định cũng là `0`. Mọi phép toán số học dùng được với `int` đều dùng được với `long`.

### 2.5. float

Ta biểu diễn các **số thực** (có phần thập phân) cơ bản trong Java bằng kiểu `float`. Đây là số thực **độ chính xác đơn** (single-precision). Điều này nghĩa là nếu vượt quá khoảng **6 chữ số thập phân**, con số sẽ kém chính xác và chỉ còn là **giá trị xấp xỉ**.

> 📝 Ghi chú của người dịch: chính xác hơn là khoảng **6–7 chữ số có nghĩa** (significant digits) tính cả phần nguyên, không chỉ phần sau dấu phẩy.

Trong đa số trường hợp, ta không quan tâm đến việc mất độ chính xác này. Nhưng nếu phép tính đòi hỏi **chính xác tuyệt đối** (ví dụ: nghiệp vụ tài chính, đáp tàu lên mặt trăng, …), ta cần dùng các kiểu chuyên dụng cho việc đó. Xem thêm lớp **`BigDecimal`** của Java.

Kiểu này được lưu trong **32 bit** bộ nhớ giống `int`. Tuy nhiên, vì dấu phẩy **động** (floating point), khoảng giá trị của nó rất khác. Nó biểu diễn được cả số dương lẫn số âm. Số dương nhỏ nhất là 1.40239846 × 10⁻⁴⁵, và giá trị lớn nhất là 3.40282347 × 10³⁸.

> 📝 Ghi chú của người dịch: giá trị chuẩn của `Float.MIN_VALUE` là `1.4E-45` (≈ 1.4012985 × 10⁻⁴⁵); con số 1.40239846 trong bài gốc lệch ở các chữ số cuối.

Khai báo `float` giống mọi kiểu khác:

```java
float f = 3.145f;

float f;
```

Giá trị mặc định là `0.0` thay vì `0`. Ngoài ra, lưu ý ta thêm hậu tố **`f`** vào cuối literal để chỉ định đó là `float`. Nếu không, Java sẽ báo lỗi vì **kiểu mặc định của một số thập phân là `double`**.

Ta cũng có thể thực hiện mọi phép toán số học chuẩn trên `float`. Tuy nhiên, cần lưu ý rằng **số học dấu phẩy động hoạt động rất khác số học số nguyên**.

### 2.6. double

Tiếp theo là `double`. Tên của nó xuất phát từ việc đây là số thực **độ chính xác kép** (double-precision).

Nó được lưu trong **64 bit** bộ nhớ. Điều này nghĩa là nó biểu diễn một khoảng số lớn hơn nhiều so với `float`.

Tuy vậy, nó cũng chịu giới hạn về độ chính xác giống `float`. Khoảng giá trị là 4.9406564584124654 × 10⁻³²⁴ đến 1.7976931348623157 × 10³⁰⁸, có thể là số dương hoặc số âm.

Khai báo `double` giống các kiểu số khác:

```java
double d = 3.13457599923384753929348D;

double d;
```

Giá trị mặc định cũng là `0.0` như `float`. Tương tự `float`, ta có thể gắn chữ **`D`** để đánh dấu literal là `double` (không bắt buộc, vì `double` đã là mặc định).

### 2.7. boolean

Kiểu nguyên thủy đơn giản nhất là `boolean`. Nó chỉ chứa được hai giá trị: `true` hoặc `false`. Về lý thuyết nó lưu giá trị trong **1 bit**.

Tuy nhiên, để tiện xử lý, Java "độn" (pad) giá trị và lưu nó trong **1 byte**.

> 📝 Ghi chú của người dịch: kích thước thật của `boolean` không được đặc tả Java quy định cứng, nó phụ thuộc vào cài đặt của JVM.

Cách khai báo `boolean`:

```java
boolean b = true;

boolean b;
```

Khai báo mà không gán giá trị thì mặc định là `false`. `boolean` là **nền tảng để điều khiển luồng chương trình**. Ta có thể dùng các toán tử boolean trên nó (ví dụ: and, or, …).

### 2.8. char

Kiểu nguyên thủy cuối cùng là `char`.

Còn gọi là **ký tự** (character), `char` là một **số nguyên 16 bit** biểu diễn một ký tự được mã hóa theo **Unicode**. Khoảng giá trị từ **0 đến 65,535**. Trong Unicode, tương ứng với `'\u0000'` đến `'￿'`.

Để xem danh sách mọi giá trị Unicode, tham khảo các trang như Unicode Table.

Giờ hãy khai báo một `char`:

```java
char c = 'a';

char c = 65;

char c;
```

Khi khai báo biến, ta có thể dùng bất kỳ literal ký tự nào, và nó sẽ được **tự động chuyển** sang mã Unicode tương ứng. (Ngược lại, `char c = 65;` gán trực tiếp mã số, tương ứng ký tự `'A'`.) Giá trị mặc định của ký tự là **`'\u0000'`**.

> 📝 Ghi chú của người dịch: bài gốc viết `'/u0000'` (dấu gạch chéo xuôi) là lỗi gõ. Escape Unicode đúng dùng dấu gạch chéo ngược: `'\u0000'`.

### 2.9. Tràn số (Overflow)

Các kiểu nguyên thủy đều có giới hạn kích thước. Nhưng chuyện gì xảy ra nếu ta cố lưu một giá trị lớn hơn giá trị tối đa?

Ta gặp tình huống gọi là **tràn số** (overflow).

Khi một **số nguyên** bị tràn, nó **quay vòng** (roll over) về giá trị nhỏ nhất và bắt đầu đếm lên từ đó.

**Số thực dấu phẩy động** khi tràn thì trả về **`Infinity`**:

```java
int i = Integer.MAX_VALUE;
int j = i + 1;
// j sẽ quay vòng thành -2_147_483_648

double d = Double.MAX_VALUE;
double o = d + 1;
// o sẽ là Infinity
```

> ⚠️ Ghi chú của người dịch: ví dụ `double` trong bài gốc **sai**. Chạy thử thì `Double.MAX_VALUE + 1` **vẫn bằng `Double.MAX_VALUE`**, không ra `Infinity`. Lý do là số `1` quá nhỏ so với ~1.8×10³⁰⁸ nên bị mất khi làm tròn. Muốn thấy `Infinity` thì phải vượt ngưỡng đủ lớn, ví dụ `Double.MAX_VALUE * 2`.

**Underflow** là vấn đề tương tự, nhưng xảy ra khi lưu một giá trị **nhỏ hơn** giá trị tối thiểu. Khi số bị underflow, chúng trả về `0.0`.

> 📝 Ghi chú của người dịch: câu trên chỉ đúng với **số thực**: khi một giá trị quá gần 0 (nhỏ hơn `Double.MIN_VALUE`), nó bị làm tròn về `0.0`. Với **số nguyên**, đi xuống dưới mức tối thiểu (ví dụ `Integer.MIN_VALUE - 1`) cũng quay vòng, nhưng ra **giá trị lớn nhất** (`2_147_483_647`), không ra `0`.

### 2.10. Autoboxing

Mỗi kiểu nguyên thủy đều có một **lớp Java đầy đủ** tương ứng có thể "bọc" (wrap) nó. Ví dụ, lớp `Integer` có thể bọc một `int`. Đôi khi ta cần chuyển từ kiểu nguyên thủy sang **lớp bọc** (wrapper) của nó, ví dụ khi dùng với **generics**.

May mắn là Java có thể tự động thực hiện việc chuyển đổi này. Quá trình đó gọi là **Autoboxing**:

```java
Character c = 'c';

Integer i = 1;
```

## 3. Kết luận

Trong bài này, chúng ta đã đi qua 8 kiểu dữ liệu nguyên thủy mà Java hỗ trợ.

Đây là những viên gạch nền tảng mà hầu hết, nếu không muốn nói là tất cả, các chương trình Java đều dùng, nên rất đáng để hiểu rõ cách chúng hoạt động.
