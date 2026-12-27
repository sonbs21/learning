<a id="functions"></a>

## Hàm

> Nguồn: <https://rust-book.cs.brown.edu/ch03-03-how-functions-work.html>

Hàm có mặt khắp nơi trong code Rust. Bạn đã thấy một trong những hàm quan trọng nhất của ngôn ngữ: hàm `main`, điểm vào của nhiều chương trình. Bạn cũng đã thấy từ khóa `fn`, từ khóa cho phép bạn khai báo hàm mới.

Code Rust dùng _snake case_ làm phong cách quy ước cho tên hàm và tên biến, trong đó mọi chữ cái đều viết thường và các từ được ngăn cách bằng dấu gạch dưới. Đây là một chương trình chứa một ví dụ định nghĩa hàm:

*Tên file: src/main.rs*

```rust
fn main() {
    println!("Hello, world!");

    another_function();
}

fn another_function() {
    println!("Another function.");
}
```

Chúng ta định nghĩa một hàm trong Rust bằng cách viết `fn`, theo sau là tên hàm và một cặp ngoặc đơn. Cặp ngoặc nhọn cho trình biên dịch biết thân hàm bắt đầu và kết thúc ở đâu.

Chúng ta có thể gọi bất kỳ hàm nào đã định nghĩa bằng cách viết tên của nó, theo sau là một cặp ngoặc đơn. Vì `another_function` được định nghĩa trong chương trình, nó có thể được gọi từ bên trong hàm `main`. Lưu ý rằng chúng ta đã định nghĩa `another_function` _sau_ hàm `main` trong mã nguồn; chúng ta cũng có thể định nghĩa nó trước. Rust không quan tâm bạn định nghĩa hàm ở đâu, chỉ cần chúng được định nghĩa ở đâu đó trong một scope mà nơi gọi có thể thấy.

Hãy tạo một binary project mới tên là _functions_ để tìm hiểu thêm về hàm. Đặt ví dụ `another_function` vào _src/main.rs_ và chạy nó. Bạn sẽ thấy output sau:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.28s
     Running `target/debug/functions`
Hello, world!
Another function.
```

Các dòng được thực thi theo thứ tự chúng xuất hiện trong hàm `main`. Đầu tiên thông điệp "Hello, world!" được in ra, sau đó `another_function` được gọi và thông điệp của nó được in ra.

<a id="parameters"></a>

### Tham số

Chúng ta có thể định nghĩa hàm có _tham số_ (parameter), là các biến đặc biệt thuộc chữ ký (signature) của hàm. Khi một hàm có tham số, bạn có thể truyền cho nó các giá trị cụ thể cho các tham số đó. Về mặt kỹ thuật, các giá trị cụ thể được gọi là _đối số_ (argument), nhưng trong trò chuyện thông thường, người ta hay dùng lẫn lộn hai từ _tham số_ và _đối số_ cho cả các biến trong định nghĩa hàm lẫn các giá trị cụ thể được truyền vào khi gọi hàm.

Trong phiên bản này của `another_function`, chúng ta thêm một tham số:

*Tên file: src/main.rs*

```rust
fn main() {
    another_function(5);
}

fn another_function(x: i32) {
    println!("The value of x is: {x}");
}
```

Hãy thử chạy chương trình này; bạn sẽ nhận được output sau:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 1.21s
     Running `target/debug/functions`
The value of x is: 5
```

Khai báo của `another_function` có một tham số tên là `x`. Kiểu của `x` được chỉ định là `i32`. Khi chúng ta truyền `5` vào `another_function`, macro `println!` đặt `5` vào chỗ của cặp ngoặc nhọn chứa `x` trong chuỗi định dạng.

Trong chữ ký hàm, bạn _bắt buộc_ phải khai báo kiểu của từng tham số. Đây là một quyết định có chủ ý trong thiết kế của Rust: Việc yêu cầu chú thích kiểu trong định nghĩa hàm có nghĩa là trình biên dịch gần như không bao giờ cần bạn dùng chúng ở những chỗ khác trong code để hiểu bạn muốn nói kiểu gì. Trình biên dịch cũng có thể đưa ra thông báo lỗi hữu ích hơn nếu nó biết hàm mong đợi những kiểu nào.

Khi định nghĩa nhiều tham số, hãy ngăn cách các khai báo tham số bằng dấu phẩy, như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    print_labeled_measurement(5, 'h');
}

fn print_labeled_measurement(value: i32, unit_label: char) {
    println!("The measurement is: {value}{unit_label}");
}
```

Ví dụ này tạo một hàm tên là `print_labeled_measurement` với hai tham số. Tham số đầu tiên tên là `value` và có kiểu `i32`. Tham số thứ hai tên là `unit_label` và có kiểu `char`. Sau đó hàm in ra văn bản chứa cả `value` lẫn `unit_label`.

Hãy thử chạy đoạn code này. Thay chương trình hiện có trong file _src/main.rs_ của project _functions_ bằng ví dụ trên và chạy nó bằng `cargo run`:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.31s
     Running `target/debug/functions`
The measurement is: 5h
```

Vì chúng ta gọi hàm với `5` làm giá trị cho `value` và `'h'` làm giá trị cho `unit_label`, output của chương trình chứa những giá trị đó.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-03-how-functions-work.html).*

<a id="statements-and-expressions"></a>

### Câu lệnh và biểu thức

Thân hàm được tạo thành từ một chuỗi các câu lệnh (statement), có thể kết thúc bằng một biểu thức (expression). Đến giờ, các hàm chúng ta đã xem chưa có biểu thức kết thúc, nhưng bạn đã thấy biểu thức như một phần của câu lệnh. Vì Rust là ngôn ngữ dựa trên biểu thức (expression-based), đây là một sự phân biệt quan trọng cần hiểu. Các ngôn ngữ khác không có sự phân biệt tương tự, nên hãy xem câu lệnh và biểu thức là gì và sự khác biệt giữa chúng ảnh hưởng đến thân hàm như thế nào.

- _Câu lệnh_ (statement) là các chỉ thị thực hiện một hành động nào đó và không trả về giá trị.
- _Biểu thức_ (expression) được tính ra một giá trị kết quả.

Hãy xem một vài ví dụ. Thực ra chúng ta đã dùng câu lệnh và biểu thức rồi. Tạo một biến và gán giá trị cho nó bằng từ khóa `let` là một câu lệnh. Trong Listing 3-1, `let y = 6;` là một câu lệnh.

**Listing 3-1** — *Tên file: src/main.rs* — Khai báo hàm `main` chứa một câu lệnh

```rust
fn main() {
    let y = 6;
}
```

Định nghĩa hàm cũng là câu lệnh; toàn bộ ví dụ ở trên tự nó là một câu lệnh. (Tuy nhiên, như chúng ta sẽ thấy ngay sau đây, gọi hàm không phải là câu lệnh.)

Câu lệnh không trả về giá trị. Vì vậy, bạn không thể gán một câu lệnh `let` cho một biến khác, như đoạn code sau cố làm; bạn sẽ gặp lỗi:

*Tên file: src/main.rs*

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
fn main() {
    let x = (let y = 6);
}
```

Khi bạn chạy chương trình này, lỗi bạn nhận được trông như sau:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
error: expected expression, found `let` statement
 --> src/main.rs:2:14
  |
2 |     let x = (let y = 6);
  |              ^^^
  |
  = note: only supported directly in conditions of `if` and `while` expressions

warning: unnecessary parentheses around assigned value
 --> src/main.rs:2:13
  |
2 |     let x = (let y = 6);
  |             ^         ^
  |
  = note: `#[warn(unused_parens)]` on by default
help: remove these parentheses
  |
2 -     let x = (let y = 6);
2 +     let x = let y = 6;
  |

warning: `functions` (bin "functions") generated 1 warning
error: could not compile `functions` (bin "functions") due to 1 previous error; 1 warning emitted
```

Câu lệnh `let y = 6` không trả về giá trị, nên không có gì để `x` gắn vào. Điều này khác với những gì xảy ra ở các ngôn ngữ khác, như C và Ruby, nơi phép gán trả về giá trị được gán. Trong những ngôn ngữ đó, bạn có thể viết `x = y = 6` và cả `x` lẫn `y` đều có giá trị `6`; điều đó không đúng trong Rust.

Biểu thức được tính ra một giá trị và chiếm phần lớn phần code còn lại mà bạn sẽ viết trong Rust. Hãy xem xét một phép toán, như `5 + 6`, là một biểu thức được tính ra giá trị `11`. Biểu thức có thể là một phần của câu lệnh: Trong Listing 3-1, số `6` trong câu lệnh `let y = 6;` là một biểu thức được tính ra giá trị `6`. Gọi hàm là một biểu thức. Gọi macro là một biểu thức. Một khối scope mới được tạo bằng cặp ngoặc nhọn là một biểu thức, ví dụ:

*Tên file: src/main.rs*

```rust
fn main() {
    let y = {
        let x = 3;
        x + 1
    };

    println!("The value of y is: {y}");
}
```

Biểu thức này:

```rust
{
    let x = 3;
    x + 1
}
```

là một khối (block) mà trong trường hợp này được tính ra `4`. Giá trị đó được gắn với `y` như một phần của câu lệnh `let`. Hãy để ý dòng `x + 1` không có dấu chấm phẩy ở cuối, khác với hầu hết các dòng bạn đã thấy đến giờ. Biểu thức không có dấu chấm phẩy ở cuối. Nếu bạn thêm dấu chấm phẩy vào cuối một biểu thức, bạn biến nó thành một câu lệnh, và khi đó nó sẽ không trả về giá trị. Hãy ghi nhớ điều này khi tìm hiểu giá trị trả về của hàm và biểu thức ở phần tiếp theo.

<a id="functions-with-return-values"></a>

### Hàm có giá trị trả về

Hàm có thể trả về giá trị cho code gọi nó. Chúng ta không đặt tên cho giá trị trả về, nhưng phải khai báo kiểu của nó sau một mũi tên (`->`). Trong Rust, giá trị trả về của hàm đồng nghĩa với giá trị của biểu thức cuối cùng trong khối thân hàm. Bạn có thể trả về sớm từ một hàm bằng từ khóa `return` và chỉ định một giá trị, nhưng hầu hết các hàm trả về biểu thức cuối cùng một cách ngầm định. Đây là ví dụ về một hàm trả về giá trị:

*Tên file: src/main.rs*

```rust
fn five() -> i32 {
    5
}

fn main() {
    let x = five();

    println!("The value of x is: {x}");
}
```

Không có lời gọi hàm, macro, hay thậm chí câu lệnh `let` nào trong hàm `five` — chỉ có mỗi số `5`. Đó là một hàm hoàn toàn hợp lệ trong Rust. Lưu ý rằng kiểu trả về của hàm cũng được chỉ định, là `-> i32`. Hãy thử chạy đoạn code này; output sẽ trông như sau:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.30s
     Running `target/debug/functions`
The value of x is: 5
```

Số `5` trong `five` là giá trị trả về của hàm, đó là lý do kiểu trả về là `i32`. Hãy xem xét chi tiết hơn. Có hai điểm quan trọng: Thứ nhất, dòng `let x = five();` cho thấy chúng ta đang dùng giá trị trả về của một hàm để khởi tạo một biến. Vì hàm `five` trả về `5`, dòng đó giống với dòng sau:

```rust
let x = 5;
```

Thứ hai, hàm `five` không có tham số và định nghĩa kiểu của giá trị trả về. Thân hàm chỉ có một số `5` đơn độc không có dấu chấm phẩy, vì đó là một biểu thức có giá trị mà chúng ta muốn trả về.

Hãy xem một ví dụ khác:

*Tên file: src/main.rs*

```rust
fn main() {
    let x = plus_one(5);

    println!("The value of x is: {x}");
}

fn plus_one(x: i32) -> i32 {
    x + 1
}
```

Chạy đoạn code này sẽ in ra `The value of x is: 6`. Nhưng điều gì xảy ra nếu chúng ta đặt dấu chấm phẩy ở cuối dòng chứa `x + 1`, biến nó từ một biểu thức thành một câu lệnh?

*Tên file: src/main.rs*

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
fn main() {
    let x = plus_one(5);

    println!("The value of x is: {x}");
}

fn plus_one(x: i32) -> i32 {
    x + 1;
}
```

Biên dịch đoạn code này sẽ gây ra lỗi như sau:

```console
$ cargo run
   Compiling functions v0.1.0 (file:///projects/functions)
error[E0308]: mismatched types
 --> src/main.rs:7:24
  |
7 | fn plus_one(x: i32) -> i32 {
  |    --------            ^^^ expected `i32`, found `()`
  |    |
  |    implicitly returns `()` as its body has no tail or `return` expression
8 |     x + 1;
  |          - help: remove this semicolon to return this value

For more information about this error, try `rustc --explain E0308`.
error: could not compile `functions` (bin "functions") due to 1 previous error
```

Thông báo lỗi chính, `mismatched types`, cho thấy vấn đề cốt lõi của đoạn code này. Định nghĩa của hàm `plus_one` nói rằng nó sẽ trả về `i32`, nhưng câu lệnh không được tính ra giá trị nào, điều được biểu thị bằng `()`, kiểu unit. Vì vậy, không có gì được trả về, điều này mâu thuẫn với định nghĩa hàm và dẫn đến lỗi. Trong output này, Rust đưa ra một thông điệp có thể giúp khắc phục vấn đề: Nó gợi ý bỏ dấu chấm phẩy, việc đó sẽ sửa được lỗi.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-03-how-functions-work.html).*
