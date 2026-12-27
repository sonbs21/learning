<a id="data-types"></a>

## Kiểu dữ liệu

> Nguồn: <https://rust-book.cs.brown.edu/ch03-02-data-types.html>

Mọi giá trị trong Rust đều thuộc một _kiểu dữ liệu_ (data type) nhất định, cho Rust biết loại dữ liệu nào đang được chỉ định để nó biết cách làm việc với dữ liệu đó. Chúng ta sẽ xem xét hai nhóm kiểu dữ liệu: kiểu vô hướng (scalar) và kiểu phức hợp (compound).

Hãy nhớ rằng Rust là một ngôn ngữ _kiểu tĩnh_ (statically typed), nghĩa là nó phải biết kiểu của mọi biến lúc biên dịch. Trình biên dịch thường có thể suy luận được kiểu chúng ta muốn dùng dựa trên giá trị và cách chúng ta dùng nó. Trong những trường hợp có thể có nhiều kiểu, chẳng hạn khi chúng ta chuyển một `String` sang kiểu số bằng `parse` ở mục ["So sánh số đoán với số bí mật"](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#comparing-the-guess-to-the-secret-number) trong Chương 2, chúng ta phải thêm chú thích kiểu, như sau:

```rust
let guess: u32 = "42".parse().expect("Not a number!");
```

Nếu không thêm chú thích kiểu `: u32` như trong đoạn code trên, Rust sẽ hiển thị lỗi sau, nghĩa là trình biên dịch cần thêm thông tin từ chúng ta để biết chúng ta muốn dùng kiểu nào:

```console
$ cargo build
   Compiling no_type_annotations v0.1.0 (file:///projects/no_type_annotations)
error[E0284]: type annotations needed
 --> src/main.rs:2:9
  |
2 |     let guess = "42".parse().expect("Not a number!");
  |         ^^^^^        ----- type must be known at this point
  |
  = note: cannot satisfy `<_ as FromStr>::Err == _`
help: consider giving `guess` an explicit type
  |
2 |     let guess: /* Type */ = "42".parse().expect("Not a number!");
  |              ++++++++++++

For more information about this error, try `rustc --explain E0284`.
error: could not compile `no_type_annotations` (bin "no_type_annotations") due to 1 previous error
```

Bạn sẽ thấy các chú thích kiểu khác nhau cho các kiểu dữ liệu khác.

<a id="scalar-types"></a>

### Kiểu vô hướng

Một kiểu _vô hướng_ (scalar) đại diện cho một giá trị đơn lẻ. Rust có bốn kiểu vô hướng chính: số nguyên, số thực dấu phẩy động, Boolean và ký tự. Có thể bạn đã nhận ra chúng từ các ngôn ngữ lập trình khác. Hãy xem chúng hoạt động thế nào trong Rust.

<a id="integer-types"></a>

#### Kiểu số nguyên

Một _số nguyên_ (integer) là số không có phần thập phân. Chúng ta đã dùng một kiểu số nguyên ở Chương 2, đó là kiểu `u32`. Khai báo kiểu này cho biết giá trị gắn với nó phải là một số nguyên không dấu (các kiểu số nguyên có dấu bắt đầu bằng `i` thay vì `u`) chiếm 32 bit bộ nhớ. Bảng 3-1 liệt kê các kiểu số nguyên dựng sẵn trong Rust. Chúng ta có thể dùng bất kỳ biến thể nào trong số này để khai báo kiểu của một giá trị số nguyên.

*Bảng 3-1: Các kiểu số nguyên trong Rust*

| Độ dài  | Có dấu  | Không dấu |
| ------- | ------- | -------- |
| 8-bit   | `i8`    | `u8`     |
| 16-bit  | `i16`   | `u16`    |
| 32-bit  | `i32`   | `u32`    |
| 64-bit  | `i64`   | `u64`    |
| 128-bit | `i128`  | `u128`   |
| Phụ thuộc kiến trúc | `isize` | `usize`  |

Mỗi biến thể có thể có dấu hoặc không dấu và có kích thước tường minh. _Có dấu_ (signed) và _không dấu_ (unsigned) nói đến việc số đó có thể âm hay không — nói cách khác, số đó có cần mang theo dấu (có dấu) hay nó sẽ luôn dương và vì thế có thể biểu diễn mà không cần dấu (không dấu). Điều này giống như viết số trên giấy: Khi dấu quan trọng, số được viết kèm dấu cộng hoặc dấu trừ; nhưng khi có thể yên tâm giả định số là dương, nó được viết không có dấu. Số có dấu được lưu theo cách biểu diễn [bù hai (two's complement)](https://en.wikipedia.org/wiki/Two%27s_complement).

Mỗi biến thể có dấu có thể lưu các số từ −(2<sup>n − 1</sup>) đến 2<sup>n − 1</sup> − 1 (tính cả hai đầu), trong đó _n_ là số bit mà biến thể đó dùng. Vậy `i8` có thể lưu các số từ −(2<sup>7</sup>) đến 2<sup>7</sup> − 1, tức là từ −128 đến 127. Các biến thể không dấu có thể lưu các số từ 0 đến 2<sup>n</sup> − 1, nên `u8` có thể lưu các số từ 0 đến 2<sup>8</sup> − 1, tức là từ 0 đến 255.

Ngoài ra, các kiểu `isize` và `usize` phụ thuộc vào kiến trúc của máy tính mà chương trình đang chạy: 64 bit nếu bạn dùng kiến trúc 64-bit và 32 bit nếu bạn dùng kiến trúc 32-bit.

Bạn có thể viết literal số nguyên theo bất kỳ dạng nào trong Bảng 3-2. Lưu ý rằng các literal số có thể thuộc nhiều kiểu số cho phép thêm hậu tố kiểu, như `57u8`, để chỉ định kiểu. Literal số cũng có thể dùng `_` làm dấu phân cách trực quan để số dễ đọc hơn, như `1_000`, có giá trị giống hệt như khi bạn viết `1000`.

*Bảng 3-2: Literal số nguyên trong Rust*

| Literal số  | Ví dụ       |
| ---------------- | ------------- |
| Thập phân (Decimal)          | `98_222`      |
| Thập lục phân (Hex)              | `0xff`        |
| Bát phân (Octal)            | `0o77`        |
| Nhị phân (Binary)           | `0b1111_0000` |
| Byte (chỉ `u8`) | `b'A'`        |

Vậy làm sao bạn biết nên dùng kiểu số nguyên nào? Nếu không chắc, các giá trị mặc định của Rust nhìn chung là điểm khởi đầu tốt: Kiểu số nguyên mặc định là `i32`. Tình huống chính mà bạn sẽ dùng `isize` hoặc `usize` là khi đánh chỉ mục (index) vào một loại collection nào đó.

> ##### Tràn số nguyên
>
> Giả sử bạn có một biến kiểu `u8` có thể chứa giá trị từ 0 đến 255. Nếu bạn cố thay đổi biến thành một giá trị nằm ngoài khoảng đó, chẳng hạn 256, _tràn số nguyên_ (integer overflow) sẽ xảy ra, dẫn đến một trong hai hành vi. Khi bạn biên dịch ở chế độ debug, Rust thêm vào các bước kiểm tra tràn số nguyên, khiến chương trình _panic_ lúc chạy nếu hành vi này xảy ra. Rust dùng thuật ngữ _panicking_ khi một chương trình thoát kèm lỗi; chúng ta sẽ bàn sâu hơn về panic ở mục ["Lỗi không thể khôi phục với `panic!`"](../ch09-error-handling/ch09-01-unrecoverable-errors-with-panic.md) trong Chương 9.
>
> Khi bạn biên dịch ở chế độ release với cờ `--release`, Rust _không_ thêm các bước kiểm tra tràn số nguyên gây panic. Thay vào đó, nếu tràn số xảy ra, Rust thực hiện _quay vòng bù hai_ (two's complement wrapping). Nói ngắn gọn, các giá trị lớn hơn giá trị tối đa mà kiểu có thể chứa sẽ "quay vòng" về giá trị tối thiểu mà kiểu có thể chứa. Với `u8`, giá trị 256 thành 0, giá trị 257 thành 1, và cứ thế. Chương trình sẽ không panic, nhưng biến sẽ có một giá trị có lẽ không phải giá trị bạn mong đợi. Dựa vào hành vi quay vòng khi tràn số nguyên được coi là một lỗi.
>
> Để xử lý tường minh khả năng tràn số, bạn có thể dùng các nhóm method sau do thư viện chuẩn cung cấp cho các kiểu số nguyên thủy:
>
> - Quay vòng ở mọi chế độ với các method `wrapping_*`, như `wrapping_add`.
> - Trả về giá trị `None` nếu có tràn số với các method `checked_*`.
> - Trả về giá trị và một Boolean cho biết có tràn số hay không với các method `overflowing_*`.
> - Bão hòa (saturate) tại giá trị tối thiểu hoặc tối đa với các method `saturating_*`.

<a id="floating-point-types"></a>

#### Kiểu số thực dấu phẩy động

Rust cũng có hai kiểu nguyên thủy cho _số thực dấu phẩy động_ (floating-point number), là các số có phần thập phân. Các kiểu số thực của Rust là `f32` và `f64`, có kích thước lần lượt là 32 bit và 64 bit. Kiểu mặc định là `f64`, vì trên các CPU hiện đại, nó có tốc độ gần bằng `f32` nhưng có độ chính xác cao hơn. Mọi kiểu số thực dấu phẩy động đều có dấu.

Đây là ví dụ cho thấy số thực dấu phẩy động trong thực tế:

*Tên file: src/main.rs*

```rust
fn main() {
    let x = 2.0; // f64

    let y: f32 = 3.0; // f32
}
```

Số thực dấu phẩy động được biểu diễn theo chuẩn IEEE-754.

<a id="numeric-operations"></a>

#### Các phép toán số học

Rust hỗ trợ các phép toán cơ bản mà bạn mong đợi cho mọi kiểu số: cộng, trừ, nhân, chia và chia lấy dư. Phép chia số nguyên cắt bỏ phần thập phân về phía 0, cho ra số nguyên gần nhất. Đoạn code sau cho thấy cách bạn dùng từng phép toán trong một câu lệnh `let`:

*Tên file: src/main.rs*

```rust
fn main() {
    // addition
    let sum = 5 + 10;

    // subtraction
    let difference = 95.5 - 4.3;

    // multiplication
    let product = 4 * 30;

    // division
    let quotient = 56.7 / 32.2;
    let truncated = -5 / 3; // Results in -1

    // remainder
    let remainder = 43 % 5;
}
```

Mỗi biểu thức trong các câu lệnh này dùng một toán tử toán học và được tính ra một giá trị duy nhất, giá trị đó sau đó được gắn với một biến. [Phụ lục B](../appendix/appendix-02-operators.md) có danh sách tất cả các toán tử mà Rust cung cấp.

<a id="the-boolean-type"></a>

#### Kiểu Boolean

Giống như hầu hết các ngôn ngữ lập trình khác, kiểu Boolean trong Rust có hai giá trị khả dĩ: `true` và `false`. Boolean có kích thước một byte. Kiểu Boolean trong Rust được chỉ định bằng `bool`. Ví dụ:

*Tên file: src/main.rs*

```rust
fn main() {
    let t = true;

    let f: bool = false; // with explicit type annotation
}
```

Cách chính để dùng giá trị Boolean là thông qua các câu điều kiện, chẳng hạn biểu thức `if`. Chúng ta sẽ đề cập cách biểu thức `if` hoạt động trong Rust ở mục ["Luồng điều khiển"](ch03-05-control-flow.md#control-flow).

<a id="the-character-type"></a>

#### Kiểu ký tự

Kiểu `char` của Rust là kiểu chữ cái nguyên thủy nhất của ngôn ngữ. Đây là một số ví dụ khai báo giá trị `char`:

*Tên file: src/main.rs*

```rust
fn main() {
    let c = 'z';
    let z: char = 'ℤ'; // with explicit type annotation
    let heart_eyed_cat = '😻';
}
```

Lưu ý rằng chúng ta viết literal `char` bằng dấu nháy đơn, trái với literal chuỗi dùng dấu nháy kép. Kiểu `char` của Rust có kích thước 4 byte và đại diện cho một giá trị vô hướng Unicode (Unicode scalar value), nghĩa là nó có thể biểu diễn nhiều thứ hơn hẳn ASCII. Chữ cái có dấu; ký tự tiếng Trung, tiếng Nhật và tiếng Hàn; emoji; và khoảng trắng độ rộng bằng không đều là các giá trị `char` hợp lệ trong Rust. Giá trị vô hướng Unicode nằm trong khoảng từ `U+0000` đến `U+D7FF` và từ `U+E000` đến `U+10FFFF` (tính cả hai đầu). Tuy nhiên, "ký tự" không thực sự là một khái niệm trong Unicode, nên trực giác con người của bạn về "ký tự" có thể không khớp với `char` trong Rust. Chúng ta sẽ bàn chi tiết chủ đề này ở mục ["Lưu văn bản mã hóa UTF-8 bằng String"](../ch08-common-collections/ch08-02-strings.md#storing-utf-8-encoded-text-with-strings) trong Chương 8.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-02-data-types.html).*

<a id="compound-types"></a>

### Kiểu phức hợp

_Kiểu phức hợp_ (compound type) có thể nhóm nhiều giá trị vào một kiểu. Rust có hai kiểu phức hợp nguyên thủy: tuple và mảng (array).

<a id="the-tuple-type"></a>

#### Kiểu tuple

_Tuple_ là cách tổng quát để nhóm một số giá trị thuộc nhiều kiểu khác nhau vào một kiểu phức hợp. Tuple có độ dài cố định: Một khi đã khai báo, chúng không thể tăng hay giảm kích thước.

Chúng ta tạo tuple bằng cách viết một danh sách các giá trị ngăn cách bằng dấu phẩy bên trong cặp ngoặc đơn. Mỗi vị trí trong tuple có một kiểu, và kiểu của các giá trị khác nhau trong tuple không cần giống nhau. Trong ví dụ này, chúng tôi đã thêm các chú thích kiểu (không bắt buộc):

*Tên file: src/main.rs*

```rust
fn main() {
    let tup: (i32, f64, u8) = (500, 6.4, 1);
}
```

Biến `tup` gắn với toàn bộ tuple, vì tuple được coi là một phần tử phức hợp duy nhất. Để lấy từng giá trị riêng lẻ ra khỏi tuple, chúng ta có thể dùng pattern matching để phân rã (destructure) giá trị tuple, như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let tup = (500, 6.4, 1);

    let (x, y, z) = tup;

    println!("The value of y is: {y}");
}
```

Chương trình này đầu tiên tạo một tuple và gắn nó với biến `tup`. Sau đó nó dùng một pattern với `let` để lấy `tup` và biến nó thành ba biến riêng biệt `x`, `y` và `z`. Việc này được gọi là _destructuring_ (phân rã), vì nó tách một tuple thành ba phần. Cuối cùng, chương trình in ra giá trị của `y`, là `6.4`.

Chúng ta cũng có thể truy cập trực tiếp một phần tử của tuple bằng dấu chấm (`.`) theo sau là chỉ mục của giá trị muốn truy cập. Ví dụ:

*Tên file: src/main.rs*

```rust
fn main() {
    let x: (i32, f64, u8) = (500, 6.4, 1);

    let five_hundred = x.0;

    let six_point_four = x.1;

    let one = x.2;
}
```

Chương trình này tạo tuple `x` rồi truy cập từng phần tử của tuple bằng chỉ mục tương ứng. Giống như hầu hết các ngôn ngữ lập trình, chỉ mục đầu tiên trong tuple là 0.

Tuple không có giá trị nào có một tên đặc biệt là _unit_. Giá trị này và kiểu tương ứng của nó đều được viết là `()` và đại diện cho một giá trị rỗng hoặc một kiểu trả về rỗng. Các biểu thức ngầm trả về giá trị unit nếu chúng không trả về giá trị nào khác.

Ngoài ra, chúng ta có thể sửa từng phần tử riêng lẻ của một tuple khả biến. Ví dụ:

*Tên file: src/main.rs*

```rust
fn main() {
    let mut x: (i32, i32) = (1, 2);
    x.0 = 0;
    x.1 += 5;
}
```

Chương trình này đặt phần tử đầu tiên thành 0 và cộng thêm 5 vào phần tử thứ hai. Giá trị cuối cùng của `x` là `(0, 7)`.

<a id="the-array-type"></a>

#### Kiểu mảng

Một cách khác để có một tập hợp nhiều giá trị là dùng _mảng_ (array). Khác với tuple, mọi phần tử của mảng phải có cùng kiểu. Khác với mảng trong một số ngôn ngữ khác, mảng trong Rust có độ dài cố định.

Chúng ta viết các giá trị trong mảng dưới dạng danh sách ngăn cách bằng dấu phẩy bên trong cặp ngoặc vuông:

*Tên file: src/main.rs*

```rust
fn main() {
    let a = [1, 2, 3, 4, 5];
}
```

Mảng hữu ích khi bạn muốn dữ liệu được cấp phát trên stack, giống như các kiểu khác mà chúng ta đã thấy đến giờ, thay vì trên heap (chúng ta sẽ bàn thêm về stack và heap ở [Chương 4](../ch04-understanding-ownership/ch04-01-what-is-ownership.md)), hoặc khi bạn muốn đảm bảo luôn có một số lượng phần tử cố định. Tuy nhiên, mảng không linh hoạt bằng kiểu vector. Vector là một kiểu collection tương tự do thư viện chuẩn cung cấp, _được phép_ tăng hoặc giảm kích thước vì nội dung của nó nằm trên heap. Nếu bạn không chắc nên dùng mảng hay vector, nhiều khả năng bạn nên dùng vector. [Chương 8](../ch08-common-collections/ch08-01-vectors.md) bàn chi tiết hơn về vector.

Tuy nhiên, mảng hữu ích hơn khi bạn biết số lượng phần tử sẽ không cần thay đổi. Ví dụ, nếu bạn dùng tên các tháng trong một chương trình, có lẽ bạn sẽ dùng mảng thay vì vector, vì bạn biết nó sẽ luôn chứa 12 phần tử:

```rust
let months = ["January", "February", "March", "April", "May", "June", "July",
              "August", "September", "October", "November", "December"];
```

Bạn viết kiểu của mảng bằng cặp ngoặc vuông chứa kiểu của mỗi phần tử, một dấu chấm phẩy, rồi số lượng phần tử trong mảng, như sau:

```rust
let a: [i32; 5] = [1, 2, 3, 4, 5];
```

Ở đây, `i32` là kiểu của mỗi phần tử. Sau dấu chấm phẩy, số `5` cho biết mảng chứa năm phần tử.

Bạn cũng có thể khởi tạo một mảng chứa cùng một giá trị cho mọi phần tử bằng cách chỉ định giá trị ban đầu, theo sau là dấu chấm phẩy, rồi độ dài của mảng, trong cặp ngoặc vuông, như sau:

```rust
let a = [3; 5];
```

Mảng tên `a` sẽ chứa `5` phần tử, tất cả ban đầu đều được đặt giá trị `3`. Điều này giống với viết `let a = [3, 3, 3, 3, 3];` nhưng ngắn gọn hơn.

<a id="accessing-array-elements"></a>

<a id="array-element-access"></a>

#### Truy cập phần tử mảng

Mảng là một khối bộ nhớ liền mạch có kích thước cố định, biết trước, có thể được cấp phát trên stack. Bạn có thể truy cập các phần tử của mảng bằng chỉ mục, như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let a = [1, 2, 3, 4, 5];

    let first = a[0];
    let second = a[1];
}
```

Trong ví dụ này, biến tên `first` sẽ nhận giá trị `1` vì đó là giá trị tại chỉ mục `[0]` trong mảng. Biến tên `second` sẽ nhận giá trị `2` từ chỉ mục `[1]` trong mảng.

<a id="invalid-array-element-access"></a>

#### Truy cập phần tử mảng không hợp lệ

Hãy xem điều gì xảy ra nếu bạn cố truy cập một phần tử nằm sau cuối mảng. Giả sử bạn chạy đoạn code này, tương tự trò chơi đoán số ở Chương 2, để lấy một chỉ mục mảng từ người dùng:

*Tên file: src/main.rs*

> ![Ferris giơ hai tay lên](https://rust-book.cs.brown.edu/img/ferris/panics.svg) *Code này bị panic!*

```rust
use std::io;

fn main() {
    let a = [1, 2, 3, 4, 5];

    println!("Please enter an array index.");

    let mut index = String::new();

    io::stdin()
        .read_line(&mut index)
        .expect("Failed to read line");

    let index: usize = index
        .trim()
        .parse()
        .expect("Index entered was not a number");

    let element = a[index];

    println!("The value of the element at index {index} is: {element}");
}
```

Đoạn code này biên dịch thành công. Nếu bạn chạy nó bằng `cargo run` và nhập `0`, `1`, `2`, `3` hoặc `4`, chương trình sẽ in ra giá trị tương ứng tại chỉ mục đó trong mảng. Nếu thay vào đó bạn nhập một số vượt quá cuối mảng, như `10`, bạn sẽ thấy output như sau:

```console
thread 'main' panicked at src/main.rs:19:19:
index out of bounds: the len is 5 but the index is 10
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```

Chương trình gặp lỗi lúc chạy tại thời điểm dùng một giá trị không hợp lệ trong thao tác đánh chỉ mục. Chương trình thoát kèm thông báo lỗi và không thực thi câu lệnh `println!` cuối cùng. Khi bạn cố truy cập một phần tử bằng chỉ mục, Rust sẽ kiểm tra xem chỉ mục bạn chỉ định có nhỏ hơn độ dài mảng không. Nếu chỉ mục lớn hơn hoặc bằng độ dài, Rust sẽ panic. Việc kiểm tra này phải diễn ra lúc chạy, đặc biệt trong trường hợp này, vì trình biên dịch không thể biết người dùng sẽ nhập giá trị gì khi họ chạy code sau này.

Đây là một ví dụ về các nguyên tắc an toàn bộ nhớ của Rust trong thực tế. Ở nhiều ngôn ngữ cấp thấp, việc kiểm tra kiểu này không được thực hiện, và khi bạn đưa ra một chỉ mục sai, vùng nhớ không hợp lệ có thể bị truy cập. Rust bảo vệ bạn khỏi loại lỗi này bằng cách thoát ngay thay vì cho phép truy cập bộ nhớ và tiếp tục chạy. Chương 9 bàn thêm về xử lý lỗi trong Rust và cách bạn có thể viết code dễ đọc, an toàn, không panic cũng không cho phép truy cập bộ nhớ không hợp lệ.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-02-data-types.html).*
