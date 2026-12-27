# Lập trình trò chơi đoán số

> Nguồn: <https://rust-book.cs.brown.edu/ch02-00-guessing-game-tutorial.html>

Hãy cùng nhảy vào Rust bằng cách thực hiện một dự án thực hành! Chương này giới thiệu một vài khái niệm Rust phổ biến bằng cách cho bạn thấy cách dùng chúng trong một chương trình thực tế. Bạn sẽ học về `let`, `match`, method, associated function (hàm liên kết), crate bên ngoài, và nhiều thứ khác! Trong các chương tiếp theo, chúng ta sẽ khám phá chi tiết hơn những ý tưởng này. Trong chương này, bạn chỉ cần luyện tập những điều cơ bản.

Chúng ta sẽ hiện thực một bài toán lập trình kinh điển cho người mới: trò chơi đoán số. Cách chơi như sau: Chương trình sẽ sinh ra một số nguyên ngẫu nhiên từ 1 đến 100. Sau đó nó sẽ yêu cầu người chơi nhập một số đoán. Sau khi số đoán được nhập, chương trình sẽ cho biết số đoán quá nhỏ hay quá lớn. Nếu đoán đúng, trò chơi sẽ in ra một lời chúc mừng và thoát.

> **Lưu ý:** chương này không có quiz, vì nó chỉ nhằm giúp bạn làm quen với ngôn ngữ.

<a id="setting-up-a-new-project"></a>

## Thiết lập project mới

Để thiết lập project mới, hãy vào thư mục _projects_ mà bạn đã tạo ở Chương 1 và tạo một project mới bằng Cargo, như sau:

```console
$ cargo new guessing_game
$ cd guessing_game
```

Lệnh đầu tiên, `cargo new`, nhận tên của project (`guessing_game`) làm đối số đầu tiên. Lệnh thứ hai chuyển vào thư mục của project mới.

Hãy xem file _Cargo.toml_ được tạo ra:

*Tên file: Cargo.toml*

```toml
[package]
name = "guessing_game"
version = "0.1.0"
edition = "2024"

[dependencies]
```

Như bạn đã thấy ở Chương 1, `cargo new` tạo sẵn cho bạn một chương trình "Hello, world!". Hãy xem file _src/main.rs_:

*Tên file: src/main.rs*

```rust
fn main() {
    println!("Hello, world!");
}
```

Giờ hãy biên dịch chương trình "Hello, world!" này và chạy nó trong cùng một bước bằng lệnh `cargo run`:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.08s
     Running `target/debug/guessing_game`
Hello, world!
```

Lệnh `run` rất tiện khi bạn cần lặp nhanh trên một project, như chúng ta sẽ làm trong trò chơi này: kiểm tra nhanh từng bước lặp trước khi chuyển sang bước tiếp theo.

Mở lại file _src/main.rs_. Bạn sẽ viết toàn bộ code trong file này.

<a id="processing-a-guess"></a>

## Xử lý số đoán

Phần đầu tiên của chương trình đoán số sẽ yêu cầu người dùng nhập, xử lý dữ liệu nhập đó và kiểm tra xem nó có đúng dạng mong đợi không. Để bắt đầu, chúng ta sẽ cho phép người chơi nhập một số đoán. Nhập code trong Listing 2-1 vào _src/main.rs_.

**Listing 2-1** — *Tên file: src/main.rs* — Code lấy số đoán từ người dùng và in nó ra

```rust
use std::io;

fn main() {
    println!("Guess the number!");

    println!("Please input your guess.");

    let mut guess = String::new();

    io::stdin()
        .read_line(&mut guess)
        .expect("Failed to read line");

    println!("You guessed: {guess}");
}
```

Đoạn code này chứa rất nhiều thông tin, nên hãy đi qua từng dòng. Để lấy dữ liệu người dùng nhập và in kết quả ra, chúng ta cần đưa thư viện nhập/xuất `io` vào scope (phạm vi). Thư viện `io` đến từ thư viện chuẩn, gọi là `std`:

```rust
use std::io;
```

Mặc định, Rust có một tập các item được định nghĩa trong thư viện chuẩn mà nó tự đưa vào scope của mọi chương trình. Tập này được gọi là _prelude_, và bạn có thể xem mọi thứ trong đó [trong tài liệu thư viện chuẩn](https://doc.rust-lang.org/std/prelude/index.html).

Nếu kiểu bạn muốn dùng không có trong prelude, bạn phải đưa kiểu đó vào scope một cách tường minh bằng câu lệnh `use`. Dùng thư viện `std::io` mang lại cho bạn nhiều tính năng hữu ích, trong đó có khả năng nhận dữ liệu người dùng nhập.

Như bạn đã thấy ở Chương 1, hàm `main` là điểm vào (entry point) của chương trình:

```rust
fn main() {
```

Cú pháp `fn` khai báo một hàm mới; cặp ngoặc đơn `()` cho biết không có tham số; và dấu ngoặc nhọn `{` bắt đầu thân hàm.

Cũng như bạn đã học ở Chương 1, `println!` là một macro in một chuỗi ra màn hình:

```rust
    println!("Guess the number!");

    println!("Please input your guess.");
```

Đoạn code này in ra lời nhắc cho biết trò chơi là gì và yêu cầu người dùng nhập.

<a id="storing-values-with-variables"></a>

### Lưu giá trị bằng biến

Tiếp theo, chúng ta sẽ tạo một _biến_ (variable) để lưu dữ liệu người dùng nhập, như sau:

```rust
    let mut guess = String::new();
```

Giờ chương trình bắt đầu thú vị rồi! Có rất nhiều thứ diễn ra trong dòng nhỏ này. Chúng ta dùng câu lệnh `let` để tạo biến. Đây là một ví dụ khác:

```rust
let apples = 5;
```

Dòng này tạo một biến mới tên là `apples` và gắn (bind) nó với giá trị `5`. Trong Rust, biến mặc định là bất biến (immutable), nghĩa là một khi đã gán giá trị cho biến, giá trị đó sẽ không thay đổi. Chúng ta sẽ bàn chi tiết khái niệm này trong mục ["Biến và tính khả biến"](../ch03-common-programming-concepts/ch03-01-variables-and-mutability.md#variables-and-mutability) ở Chương 3. Để làm cho biến khả biến (mutable), chúng ta thêm `mut` trước tên biến:

```rust
let apples = 5; // immutable
let mut bananas = 5; // mutable
```

> Lưu ý: Cú pháp `//` bắt đầu một comment kéo dài đến cuối dòng. Rust bỏ qua mọi thứ trong comment. Chúng ta sẽ bàn chi tiết hơn về comment trong [Chương 3](../ch03-common-programming-concepts/ch03-04-comments.md).

Quay lại chương trình đoán số, giờ bạn đã biết `let mut guess` sẽ tạo ra một biến khả biến tên là `guess`. Dấu bằng (`=`) báo cho Rust biết chúng ta muốn gắn một thứ gì đó vào biến ngay bây giờ. Bên phải dấu bằng là giá trị mà `guess` được gắn vào, đó là kết quả của việc gọi `String::new`, một hàm trả về một instance mới của `String`. [`String`](https://doc.rust-lang.org/std/string/struct.String.html) là một kiểu chuỗi do thư viện chuẩn cung cấp, là một đoạn văn bản có thể tăng kích thước, được mã hóa UTF-8.

Cú pháp `::` trong dòng `::new` cho biết `new` là một associated function của kiểu `String`. _Associated function_ là hàm được hiện thực trên một kiểu, ở đây là `String`. Hàm `new` này tạo ra một chuỗi rỗng mới. Bạn sẽ thấy hàm `new` trên nhiều kiểu, vì đó là tên phổ biến cho hàm tạo ra một giá trị mới thuộc một loại nào đó.

Tóm lại, dòng `let mut guess = String::new();` đã tạo ra một biến khả biến hiện đang được gắn với một instance `String` mới, rỗng. Phù!

<a id="receiving-user-input"></a>

### Nhận dữ liệu người dùng nhập

Nhớ lại rằng chúng ta đã đưa chức năng nhập/xuất từ thư viện chuẩn vào bằng `use std::io;` ở dòng đầu tiên của chương trình. Giờ chúng ta sẽ gọi hàm `stdin` từ module `io`, hàm này cho phép chúng ta xử lý dữ liệu người dùng nhập:

```rust
    io::stdin()
        .read_line(&mut guess)
```

Nếu chúng ta không import module `io` bằng `use std::io;` ở đầu chương trình, chúng ta vẫn có thể dùng hàm này bằng cách viết lời gọi hàm là `std::io::stdin`. Hàm `stdin` trả về một instance của [`std::io::Stdin`](https://doc.rust-lang.org/std/io/struct.Stdin.html), là kiểu đại diện cho một handle tới đầu vào chuẩn (standard input) của terminal.

Tiếp theo, dòng `.read_line(&mut guess)` gọi method [`read_line`](https://doc.rust-lang.org/std/io/struct.Stdin.html#method.read_line) trên handle đầu vào chuẩn để lấy dữ liệu người dùng nhập. Chúng ta cũng truyền `&mut guess` làm đối số cho `read_line` để cho nó biết lưu dữ liệu người dùng nhập vào chuỗi nào. Toàn bộ công việc của `read_line` là lấy bất cứ thứ gì người dùng gõ vào đầu vào chuẩn và nối thêm (append) vào một chuỗi (không ghi đè nội dung của nó), vì vậy chúng ta truyền chuỗi đó làm đối số. Đối số chuỗi cần là khả biến để method có thể thay đổi nội dung của chuỗi.

Dấu `&` cho biết đối số này là một _tham chiếu_ (reference), thứ cho phép nhiều phần trong code của bạn truy cập cùng một mẩu dữ liệu mà không cần sao chép dữ liệu đó vào bộ nhớ nhiều lần. Tham chiếu là một tính năng phức tạp, và một trong những ưu điểm lớn của Rust là việc dùng tham chiếu an toàn và dễ dàng đến mức nào. Bạn không cần biết nhiều chi tiết đó để hoàn thành chương trình này. Hiện tại, tất cả những gì bạn cần biết là, giống như biến, tham chiếu mặc định là bất biến. Vì vậy, bạn cần viết `&mut guess` thay vì `&guess` để làm cho nó khả biến. (Chương 4 sẽ giải thích tham chiếu kỹ hơn.)

<a id="handling-potential-failure-with-the-result-type"></a>

<a id="handling-potential-failure-with-result"></a>

### Xử lý khả năng thất bại bằng `Result`

Chúng ta vẫn đang làm việc với dòng code này. Giờ chúng ta đang bàn về dòng văn bản thứ ba, nhưng lưu ý rằng nó vẫn là một phần của một dòng code logic duy nhất. Phần tiếp theo là method này:

```rust
        .expect("Failed to read line");
```

Chúng ta có thể đã viết đoạn code này như sau:

```rust
io::stdin().read_line(&mut guess).expect("Failed to read line");
```

Tuy nhiên, một dòng dài thì khó đọc, nên tốt nhất là chia nó ra. Khi gọi method bằng cú pháp `.method_name()`, thường nên xuống dòng và thêm khoảng trắng để chia nhỏ các dòng dài. Giờ hãy bàn xem dòng này làm gì.

Như đã nói ở trên, `read_line` đặt bất cứ thứ gì người dùng nhập vào chuỗi mà chúng ta truyền cho nó, nhưng nó cũng trả về một giá trị `Result`. [`Result`](https://doc.rust-lang.org/std/result/enum.Result.html) là một [_enumeration_](../ch06-enums/ch06-00-enums.md), thường gọi là _enum_, là một kiểu có thể ở một trong nhiều trạng thái khả dĩ. Chúng ta gọi mỗi trạng thái khả dĩ là một _variant_.

[Chương 6](../ch06-enums/ch06-00-enums.md) sẽ đề cập chi tiết hơn về enum. Mục đích của các kiểu `Result` này là mã hóa thông tin xử lý lỗi.

Các variant của `Result` là `Ok` và `Err`. Variant `Ok` cho biết thao tác thành công, và nó chứa giá trị được tạo ra thành công. Variant `Err` nghĩa là thao tác thất bại, và nó chứa thông tin về việc thao tác thất bại như thế nào hoặc tại sao.

Giá trị của kiểu `Result`, giống như giá trị của bất kỳ kiểu nào, có các method được định nghĩa trên nó. Một instance của `Result` có [method `expect`](https://doc.rust-lang.org/std/result/enum.Result.html#method.expect) mà bạn có thể gọi. Nếu instance `Result` này là một giá trị `Err`, `expect` sẽ khiến chương trình crash và hiển thị thông điệp mà bạn truyền làm đối số cho `expect`. Nếu method `read_line` trả về `Err`, nhiều khả năng đó là kết quả của một lỗi đến từ hệ điều hành bên dưới. Nếu instance `Result` này là một giá trị `Ok`, `expect` sẽ lấy giá trị trả về mà `Ok` đang giữ và trả về đúng giá trị đó cho bạn để bạn có thể dùng. Trong trường hợp này, giá trị đó là số byte trong dữ liệu người dùng nhập.

Nếu bạn không gọi `expect`, chương trình vẫn biên dịch được, nhưng bạn sẽ nhận được một cảnh báo:

```console
$ cargo build
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
warning: unused `Result` that must be used
  --> src/main.rs:10:5
   |
10 |     io::stdin().read_line(&mut guess);
   |     ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
   |
   = note: this `Result` may be an `Err` variant, which should be handled
   = note: `#[warn(unused_must_use)]` on by default
help: use `let _ = ...` to ignore the resulting value
   |
10 |     let _ = io::stdin().read_line(&mut guess);
   |     +++++++

warning: `guessing_game` (bin "guessing_game") generated 1 warning
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.59s
```

Rust cảnh báo rằng bạn chưa dùng giá trị `Result` trả về từ `read_line`, cho thấy chương trình chưa xử lý một lỗi có thể xảy ra.

Cách đúng để loại bỏ cảnh báo là thực sự viết code xử lý lỗi, nhưng trong trường hợp của chúng ta, chúng ta chỉ muốn chương trình crash khi có vấn đề xảy ra, nên có thể dùng `expect`. Bạn sẽ học về cách khôi phục sau lỗi trong [Chương 9](../ch09-error-handling/ch09-02-recoverable-errors-with-result.md).

<a id="printing-values-with-println-placeholders"></a>

### In giá trị bằng placeholder của `println!`

Ngoài dấu ngoặc nhọn đóng, chỉ còn một dòng nữa cần bàn trong đoạn code đến giờ:

```rust
    println!("You guessed: {guess}");
```

Dòng này in ra chuỗi giờ đã chứa dữ liệu người dùng nhập. Cặp ngoặc nhọn `{}` là một placeholder (chỗ giữ chỗ): Hãy nghĩ về `{}` như đôi càng cua nhỏ giữ một giá trị tại chỗ. Khi in giá trị của một biến, tên biến có thể đặt bên trong cặp ngoặc nhọn. Khi in kết quả của việc tính một biểu thức, hãy đặt cặp ngoặc nhọn rỗng trong chuỗi định dạng, rồi theo sau chuỗi định dạng là danh sách các biểu thức, ngăn cách bằng dấu phẩy, để in vào từng placeholder ngoặc nhọn rỗng theo đúng thứ tự. In một biến và kết quả của một biểu thức trong cùng một lời gọi `println!` sẽ trông như sau:

```rust
let x = 5;
let y = 10;

println!("x = {x} and y + 2 = {}", y + 2);
```

Đoạn code này sẽ in ra `x = 5 and y + 2 = 12`.

<a id="testing-the-first-part"></a>

### Kiểm tra phần đầu tiên

Hãy kiểm tra phần đầu tiên của trò chơi đoán số. Chạy nó bằng `cargo run`:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 6.44s
     Running `target/debug/guessing_game`
Guess the number!
Please input your guess.
6
You guessed: 6
```

Đến đây, phần đầu tiên của trò chơi đã xong: Chúng ta đang nhận dữ liệu nhập từ bàn phím rồi in nó ra.

<a id="generating-a-secret-number"></a>

## Sinh số bí mật

Tiếp theo, chúng ta cần sinh ra một số bí mật mà người dùng sẽ cố đoán. Số bí mật phải khác nhau mỗi lần để trò chơi thú vị khi chơi nhiều lần. Chúng ta sẽ dùng một số ngẫu nhiên từ 1 đến 100 để trò chơi không quá khó. Rust chưa có chức năng sinh số ngẫu nhiên trong thư viện chuẩn. Tuy nhiên, nhóm Rust có cung cấp [crate `rand`](https://crates.io/crates/rand) với chức năng đó.

<a id="using-a-crate-to-get-more-functionality"></a>

<a id="increasing-functionality-with-a-crate"></a>

### Mở rộng chức năng bằng một crate

Hãy nhớ rằng crate là một tập hợp các file mã nguồn Rust. Project chúng ta đang xây dựng là một binary crate, tức là một file thực thi. Crate `rand` là một library crate, chứa code được dùng trong các chương trình khác và không thể tự chạy được.

Việc điều phối các crate bên ngoài chính là chỗ Cargo thực sự tỏa sáng. Trước khi có thể viết code dùng `rand`, chúng ta cần sửa file _Cargo.toml_ để thêm crate `rand` làm dependency. Hãy mở file đó và thêm dòng sau vào cuối, bên dưới tiêu đề section `[dependencies]` mà Cargo đã tạo cho bạn. Hãy đảm bảo chỉ định `rand` chính xác như chúng tôi viết ở đây, với số phiên bản này, nếu không các ví dụ code trong hướng dẫn này có thể không chạy:

*Tên file: Cargo.toml*

```toml
[dependencies]
rand = "0.8.5"
```

Trong file _Cargo.toml_, mọi thứ theo sau một tiêu đề là một phần của section đó, kéo dài cho đến khi một section khác bắt đầu. Trong `[dependencies]`, bạn cho Cargo biết project của bạn phụ thuộc vào những crate bên ngoài nào và cần những phiên bản nào của các crate đó. Ở đây, chúng ta chỉ định crate `rand` với chỉ định phiên bản ngữ nghĩa (semantic version specifier) `0.8.5`. Cargo hiểu [Semantic Versioning](http://semver.org) (đôi khi gọi là _SemVer_), một chuẩn để viết số phiên bản. Chỉ định `0.8.5` thực chất là cách viết tắt của `^0.8.5`, nghĩa là bất kỳ phiên bản nào ít nhất là 0.8.5 nhưng dưới 0.9.0.

Cargo coi các phiên bản này có API công khai tương thích với phiên bản 0.8.5, và chỉ định này đảm bảo bạn sẽ nhận được bản vá (patch release) mới nhất mà vẫn biên dịch được với code trong chương này. Bất kỳ phiên bản 0.9.0 trở lên nào đều không được đảm bảo có cùng API với những gì các ví dụ sau đây sử dụng.

Giờ, không thay đổi code gì cả, hãy build project, như trong Listing 2-2.

**Listing 2-2** — Output khi chạy `cargo build` sau khi thêm crate `rand` làm dependency

```console
$ cargo build
  Updating crates.io index
   Locking 15 packages to latest Rust 1.85.0 compatible versions
    Adding rand v0.8.5 (available: v0.9.0)
 Compiling proc-macro2 v1.0.93
 Compiling unicode-ident v1.0.17
 Compiling libc v0.2.170
 Compiling cfg-if v1.0.0
 Compiling byteorder v1.5.0
 Compiling getrandom v0.2.15
 Compiling rand_core v0.6.4
 Compiling quote v1.0.38
 Compiling syn v2.0.98
 Compiling zerocopy-derive v0.7.35
 Compiling zerocopy v0.7.35
 Compiling ppv-lite86 v0.2.20
 Compiling rand_chacha v0.3.1
 Compiling rand v0.8.5
 Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
  Finished `dev` profile [unoptimized + debuginfo] target(s) in 2.48s
```

Bạn có thể thấy các số phiên bản khác (nhưng chúng đều tương thích với code, nhờ SemVer!) và các dòng khác (tùy hệ điều hành), và các dòng có thể theo thứ tự khác.

Khi chúng ta thêm một dependency bên ngoài, Cargo lấy các phiên bản mới nhất của mọi thứ mà dependency đó cần từ _registry_, là bản sao dữ liệu từ [Crates.io](https://crates.io/). Crates.io là nơi mọi người trong hệ sinh thái Rust đăng các project Rust mã nguồn mở của họ để người khác sử dụng.

Sau khi cập nhật registry, Cargo kiểm tra section `[dependencies]` và tải về mọi crate được liệt kê mà chưa được tải. Trong trường hợp này, dù chúng ta chỉ liệt kê `rand` làm dependency, Cargo cũng lấy luôn các crate khác mà `rand` phụ thuộc vào để hoạt động. Sau khi tải các crate về, Rust biên dịch chúng rồi biên dịch project với các dependency đã sẵn sàng.

Nếu bạn chạy lại `cargo build` ngay mà không thay đổi gì, bạn sẽ không nhận được output nào ngoài dòng `Finished`. Cargo biết nó đã tải và biên dịch các dependency rồi, và bạn chưa thay đổi gì về chúng trong file _Cargo.toml_. Cargo cũng biết bạn chưa thay đổi gì trong code, nên nó cũng không biên dịch lại code. Không có việc gì để làm, nó đơn giản là thoát.

Nếu bạn mở file _src/main.rs_, thực hiện một thay đổi nhỏ, rồi lưu và build lại, bạn sẽ chỉ thấy hai dòng output:

```console
$ cargo build
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.13s
```

Những dòng này cho thấy Cargo chỉ cập nhật bản build với thay đổi nhỏ của bạn trong file _src/main.rs_. Các dependency của bạn không thay đổi, nên Cargo biết nó có thể dùng lại những gì đã tải và biên dịch cho chúng.

<a id="ensuring-reproducible-builds-with-the-cargo-lock-file"></a>

<a id="ensuring-reproducible-builds"></a>

#### Đảm bảo build có thể tái tạo

Cargo có một cơ chế đảm bảo bạn có thể build lại cùng một artifact mỗi khi bạn hoặc bất kỳ ai khác build code của bạn: Cargo sẽ chỉ dùng các phiên bản dependency mà bạn đã chỉ định cho đến khi bạn chỉ định khác. Ví dụ, giả sử tuần sau phiên bản 0.8.6 của crate `rand` ra mắt, phiên bản đó có một bản sửa bug quan trọng nhưng cũng có một lỗi hồi quy (regression) sẽ làm hỏng code của bạn. Để xử lý điều này, Rust tạo file _Cargo.lock_ lần đầu tiên bạn chạy `cargo build`, nên giờ chúng ta đã có file này trong thư mục _guessing_game_.

Khi bạn build một project lần đầu, Cargo xác định tất cả các phiên bản dependency thỏa tiêu chí rồi ghi chúng vào file _Cargo.lock_. Khi bạn build project trong tương lai, Cargo sẽ thấy file _Cargo.lock_ tồn tại và sẽ dùng các phiên bản được chỉ định trong đó thay vì làm lại toàn bộ việc xác định phiên bản. Điều này cho phép bạn tự động có được bản build có thể tái tạo. Nói cách khác, project của bạn sẽ giữ nguyên ở 0.8.5 cho đến khi bạn nâng cấp một cách tường minh, nhờ file _Cargo.lock_. Vì file _Cargo.lock_ quan trọng cho việc build có thể tái tạo, nó thường được đưa vào hệ thống quản lý mã nguồn cùng với phần còn lại của code trong project.

<a id="updating-a-crate-to-get-a-new-version"></a>

#### Cập nhật crate để lấy phiên bản mới

Khi bạn _thực sự_ muốn cập nhật một crate, Cargo cung cấp lệnh `update`, lệnh này sẽ bỏ qua file _Cargo.lock_ và xác định tất cả các phiên bản mới nhất phù hợp với chỉ định của bạn trong _Cargo.toml_. Cargo sau đó sẽ ghi các phiên bản đó vào file _Cargo.lock_. Nếu không, mặc định Cargo sẽ chỉ tìm các phiên bản lớn hơn 0.8.5 và nhỏ hơn 0.9.0. Nếu crate `rand` đã phát hành hai phiên bản mới là 0.8.6 và 0.999.0, bạn sẽ thấy kết quả sau khi chạy `cargo update`:

```console
$ cargo update
    Updating crates.io index
     Locking 1 package to latest Rust 1.85.0 compatible version
    Updating rand v0.8.5 -> v0.8.6 (available: v0.999.0)
```

Cargo bỏ qua bản phát hành 0.999.0. Lúc này, bạn cũng sẽ thấy một thay đổi trong file _Cargo.lock_ ghi nhận rằng phiên bản crate `rand` bạn đang dùng giờ là 0.8.6. Để dùng `rand` phiên bản 0.999.0 hoặc bất kỳ phiên bản nào trong dòng 0.999._x_, bạn phải sửa file _Cargo.toml_ thành như sau (đừng thực sự thay đổi điều này, vì các ví dụ tiếp theo giả định bạn đang dùng `rand` 0.8):

```toml
[dependencies]
rand = "0.999.0"
```

Lần tới khi bạn chạy `cargo build`, Cargo sẽ cập nhật registry của các crate có sẵn và đánh giá lại yêu cầu về `rand` theo phiên bản mới mà bạn đã chỉ định.

Còn rất nhiều điều để nói về [Cargo](https://doc.rust-lang.org/cargo/) và [hệ sinh thái của nó](https://doc.rust-lang.org/cargo/reference/publishing.html), những thứ chúng ta sẽ bàn ở Chương 14, nhưng hiện tại, đó là tất cả những gì bạn cần biết. Cargo giúp việc tái sử dụng thư viện rất dễ dàng, nên các Rustacean có thể viết những project nhỏ hơn được ghép lại từ nhiều package.

<a id="generating-a-random-number"></a>

### Sinh số ngẫu nhiên

Hãy bắt đầu dùng `rand` để sinh ra số cần đoán. Bước tiếp theo là cập nhật _src/main.rs_, như trong Listing 2-3.

**Listing 2-3** — *Tên file: src/main.rs* — Thêm code để sinh số ngẫu nhiên

```rust
use std::io;

use rand::Rng;

fn main() {
    println!("Guess the number!");

    let secret_number = rand::thread_rng().gen_range(1..=100);

    println!("The secret number is: {secret_number}");

    println!("Please input your guess.");

    let mut guess = String::new();

    io::stdin()
        .read_line(&mut guess)
        .expect("Failed to read line");

    println!("You guessed: {guess}");
}
```

Đầu tiên, chúng ta thêm dòng `use rand::Rng;`. Trait `Rng` định nghĩa các method mà các bộ sinh số ngẫu nhiên hiện thực, và trait này phải nằm trong scope thì chúng ta mới dùng được các method đó. Chương 10 sẽ đề cập chi tiết về trait.

Tiếp theo, chúng ta thêm hai dòng ở giữa. Ở dòng đầu tiên, chúng ta gọi hàm `rand::thread_rng`, hàm cho chúng ta bộ sinh số ngẫu nhiên cụ thể mà chúng ta sẽ dùng: một bộ sinh cục bộ với luồng thực thi hiện tại và được hệ điều hành cấp seed. Sau đó, chúng ta gọi method `gen_range` trên bộ sinh số ngẫu nhiên. Method này được định nghĩa bởi trait `Rng` mà chúng ta đã đưa vào scope bằng câu lệnh `use rand::Rng;`. Method `gen_range` nhận một biểu thức khoảng (range expression) làm đối số và sinh ra một số ngẫu nhiên trong khoảng đó. Loại biểu thức khoảng chúng ta dùng ở đây có dạng `start..=end` và bao gồm cả cận dưới lẫn cận trên, nên chúng ta cần chỉ định `1..=100` để yêu cầu một số từ 1 đến 100.

> Lưu ý: Bạn sẽ không tự nhiên biết phải dùng trait nào và gọi method, hàm nào từ một crate, nên mỗi crate đều có tài liệu kèm hướng dẫn sử dụng. Một tính năng hay khác của Cargo là chạy lệnh `cargo doc --open` sẽ build tài liệu do tất cả các dependency của bạn cung cấp ngay trên máy và mở nó trong trình duyệt. Ví dụ, nếu bạn quan tâm đến chức năng khác trong crate `rand`, hãy chạy `cargo doc --open` và nhấn vào `rand` ở thanh bên trái.

Dòng mới thứ hai in ra số bí mật. Điều này hữu ích trong lúc chúng ta phát triển chương trình để có thể kiểm tra nó, nhưng chúng ta sẽ xóa nó khỏi phiên bản cuối cùng. Trò chơi sẽ chẳng còn gì thú vị nếu chương trình in ra đáp án ngay khi bắt đầu!

Hãy thử chạy chương trình vài lần:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.02s
     Running `target/debug/guessing_game`
Guess the number!
The secret number is: 7
Please input your guess.
4
You guessed: 4

$ cargo run
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.02s
     Running `target/debug/guessing_game`
Guess the number!
The secret number is: 83
Please input your guess.
5
You guessed: 5
```

Bạn sẽ nhận được các số ngẫu nhiên khác nhau, và tất cả đều nằm trong khoảng từ 1 đến 100. Làm tốt lắm!

<a id="comparing-the-guess-to-the-secret-number"></a>

## So sánh số đoán với số bí mật

Giờ chúng ta đã có dữ liệu người dùng nhập và một số ngẫu nhiên, chúng ta có thể so sánh chúng. Bước đó được trình bày trong Listing 2-4. Lưu ý rằng đoạn code này chưa biên dịch được, như chúng tôi sẽ giải thích.

**Listing 2-4** — *Tên file: src/main.rs* — Xử lý các giá trị trả về có thể có khi so sánh hai số

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
use std::cmp::Ordering;
use std::io;

use rand::Rng;

fn main() {
    // --snip--

    println!("You guessed: {guess}");

    match guess.cmp(&secret_number) {
        Ordering::Less => println!("Too small!"),
        Ordering::Greater => println!("Too big!"),
        Ordering::Equal => println!("You win!"),
    }
}
```

Đầu tiên, chúng ta thêm một câu lệnh `use` khác, đưa một kiểu tên là `std::cmp::Ordering` từ thư viện chuẩn vào scope. Kiểu `Ordering` là một enum khác và có các variant `Less`, `Greater` và `Equal`. Đây là ba kết quả có thể xảy ra khi bạn so sánh hai giá trị.

Sau đó, chúng ta thêm năm dòng mới ở cuối, dùng kiểu `Ordering`. Method `cmp` so sánh hai giá trị và có thể được gọi trên bất cứ thứ gì có thể so sánh được. Nó nhận một tham chiếu tới thứ bạn muốn so sánh cùng: Ở đây, nó so sánh `guess` với `secret_number`. Sau đó, nó trả về một variant của enum `Ordering` mà chúng ta đã đưa vào scope bằng câu lệnh `use`. Chúng ta dùng biểu thức [`match`](../ch06-enums/ch06-02-match.md) để quyết định làm gì tiếp theo dựa trên variant nào của `Ordering` được trả về từ lời gọi `cmp` với các giá trị trong `guess` và `secret_number`.

Một biểu thức `match` được tạo thành từ các _nhánh_ (arm). Một nhánh gồm một _pattern_ (mẫu) để khớp, và đoạn code sẽ được chạy nếu giá trị đưa cho `match` khớp với pattern của nhánh đó. Rust lấy giá trị đưa cho `match` và lần lượt xem xét pattern của từng nhánh. Pattern và cấu trúc `match` là những tính năng mạnh mẽ của Rust: Chúng cho phép bạn diễn đạt nhiều tình huống mà code của bạn có thể gặp, và đảm bảo bạn xử lý tất cả. Những tính năng này sẽ được đề cập chi tiết lần lượt ở Chương 6 và Chương 19.

Hãy đi qua một ví dụ với biểu thức `match` chúng ta dùng ở đây. Giả sử người dùng đã đoán 50 và số bí mật được sinh ngẫu nhiên lần này là 38.

Khi code so sánh 50 với 38, method `cmp` sẽ trả về `Ordering::Greater` vì 50 lớn hơn 38. Biểu thức `match` nhận giá trị `Ordering::Greater` và bắt đầu kiểm tra pattern của từng nhánh. Nó xem pattern của nhánh đầu tiên, `Ordering::Less`, và thấy giá trị `Ordering::Greater` không khớp với `Ordering::Less`, nên nó bỏ qua code trong nhánh đó và chuyển sang nhánh tiếp theo. Pattern của nhánh tiếp theo là `Ordering::Greater`, _đúng là_ khớp với `Ordering::Greater`! Code tương ứng trong nhánh đó sẽ được thực thi và in `Too big!` ra màn hình. Biểu thức `match` kết thúc sau lần khớp thành công đầu tiên, nên trong tình huống này nó sẽ không xem nhánh cuối cùng.

Tuy nhiên, code trong Listing 2-4 chưa biên dịch được. Hãy thử xem:

```console
$ cargo build
   Compiling libc v0.2.86
   Compiling getrandom v0.2.2
   Compiling cfg-if v1.0.0
   Compiling ppv-lite86 v0.2.10
   Compiling rand_core v0.6.2
   Compiling rand_chacha v0.3.0
   Compiling rand v0.8.5
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
error[E0308]: mismatched types
  --> src/main.rs:23:21
   |
23 |     match guess.cmp(&secret_number) {
   |                 --- ^^^^^^^^^^^^^^ expected `&String`, found `&{integer}`
   |                 |
   |                 arguments to this method are incorrect
   |
   = note: expected reference `&String`
              found reference `&{integer}`
note: method defined here
  --> /rustc/1159e78c4747b02ef996e55082b704c09b970588/library/core/src/cmp.rs:979:8

For more information about this error, try `rustc --explain E0308`.
error: could not compile `guessing_game` (bin "guessing_game") due to 1 previous error
```

Cốt lõi của lỗi này là có các _kiểu không khớp_ (mismatched types). Rust có một hệ thống kiểu tĩnh và mạnh. Tuy nhiên, nó cũng có khả năng suy luận kiểu (type inference). Khi chúng ta viết `let mut guess = String::new()`, Rust đã suy luận được rằng `guess` phải là `String` và không bắt chúng ta viết kiểu. Mặt khác, `secret_number` là một kiểu số. Một vài kiểu số của Rust có thể chứa giá trị từ 1 đến 100: `i32`, số 32-bit; `u32`, số 32-bit không dấu; `i64`, số 64-bit; cùng các kiểu khác. Trừ khi được chỉ định khác, Rust mặc định là `i32`, đó là kiểu của `secret_number` trừ khi bạn thêm thông tin kiểu ở chỗ khác khiến Rust suy luận ra một kiểu số khác. Lý do của lỗi là Rust không thể so sánh một chuỗi với một kiểu số.

Cuối cùng, chúng ta muốn chuyển `String` mà chương trình đọc từ dữ liệu nhập thành một kiểu số để có thể so sánh nó về mặt số học với số bí mật. Chúng ta làm điều đó bằng cách thêm dòng này vào thân hàm `main`:

*Tên file: src/main.rs*

```rust
    // --snip--

    let mut guess = String::new();

    io::stdin()
        .read_line(&mut guess)
        .expect("Failed to read line");

    let guess: u32 = guess.trim().parse().expect("Please type a number!");

    println!("You guessed: {guess}");

    match guess.cmp(&secret_number) {
        Ordering::Less => println!("Too small!"),
        Ordering::Greater => println!("Too big!"),
        Ordering::Equal => println!("You win!"),
    }
```

Dòng đó là:

```rust
let guess: u32 = guess.trim().parse().expect("Please type a number!");
```

Chúng ta tạo một biến tên là `guess`. Nhưng khoan, chẳng phải chương trình đã có một biến tên `guess` rồi sao? Đúng vậy, nhưng rất tiện là Rust cho phép chúng ta che khuất (shadow) giá trị trước đó của `guess` bằng một giá trị mới. _Shadowing_ cho phép chúng ta dùng lại tên biến `guess` thay vì buộc phải tạo hai biến riêng biệt, ví dụ như `guess_str` và `guess`. Chúng ta sẽ đề cập chi tiết hơn về điều này ở [Chương 3](../ch03-common-programming-concepts/ch03-01-variables-and-mutability.md#shadowing), nhưng hiện tại, hãy biết rằng tính năng này thường được dùng khi bạn muốn chuyển một giá trị từ kiểu này sang kiểu khác.

Chúng ta gắn biến mới này với biểu thức `guess.trim().parse()`. `guess` trong biểu thức này tham chiếu tới biến `guess` ban đầu chứa dữ liệu nhập dưới dạng chuỗi. Method `trim` trên một instance `String` sẽ loại bỏ mọi khoảng trắng ở đầu và cuối, việc chúng ta phải làm trước khi có thể chuyển chuỗi thành `u32`, kiểu chỉ có thể chứa dữ liệu số. Người dùng phải nhấn <kbd>enter</kbd> để `read_line` hoàn tất và nhập số đoán của họ, việc này thêm một ký tự xuống dòng vào chuỗi. Ví dụ, nếu người dùng gõ <kbd>5</kbd> rồi nhấn <kbd>enter</kbd>, `guess` sẽ trông như sau: `5\n`. `\n` đại diện cho "xuống dòng" (newline). (Trên Windows, nhấn <kbd>enter</kbd> tạo ra một ký tự về đầu dòng và một ký tự xuống dòng, `\r\n`.) Method `trim` loại bỏ `\n` hoặc `\r\n`, chỉ còn lại `5`.

[Method `parse` trên chuỗi](https://doc.rust-lang.org/std/primitive.str.html#method.parse) chuyển một chuỗi sang kiểu khác. Ở đây, chúng ta dùng nó để chuyển từ chuỗi sang số. Chúng ta cần cho Rust biết chính xác kiểu số mà chúng ta muốn bằng cách dùng `let guess: u32`. Dấu hai chấm (`:`) sau `guess` báo cho Rust biết chúng ta sẽ chú thích kiểu (type annotation) của biến. Rust có một vài kiểu số dựng sẵn; `u32` thấy ở đây là số nguyên 32-bit không dấu. Đó là lựa chọn mặc định tốt cho một số dương nhỏ. Bạn sẽ học về các kiểu số khác ở [Chương 3](../ch03-common-programming-concepts/ch03-02-data-types.md#integer-types).

Thêm vào đó, chú thích `u32` trong chương trình ví dụ này cùng với phép so sánh với `secret_number` nghĩa là Rust sẽ suy luận rằng `secret_number` cũng phải là `u32`. Vậy là giờ phép so sánh sẽ diễn ra giữa hai giá trị cùng kiểu!

Method `parse` chỉ hoạt động với các ký tự có thể chuyển thành số một cách hợp lý, nên rất dễ gây lỗi. Ví dụ, nếu chuỗi chứa `A👍%`, sẽ không có cách nào chuyển nó thành số. Vì có thể thất bại, method `parse` trả về kiểu `Result`, giống như method `read_line` (đã bàn ở phần ["Xử lý khả năng thất bại bằng `Result`"](#handling-potential-failure-with-result)). Chúng ta sẽ xử lý `Result` này theo cùng cách, bằng cách dùng lại method `expect`. Nếu `parse` trả về variant `Err` của `Result` vì không thể tạo số từ chuỗi, lời gọi `expect` sẽ làm trò chơi crash và in ra thông điệp mà chúng ta đưa cho nó. Nếu `parse` chuyển chuỗi thành số thành công, nó sẽ trả về variant `Ok` của `Result`, và `expect` sẽ trả về số mà chúng ta muốn từ giá trị `Ok`.

Giờ hãy chạy chương trình:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.26s
     Running `target/debug/guessing_game`
Guess the number!
The secret number is: 58
Please input your guess.
  76
You guessed: 76
Too big!
```

Tuyệt! Dù có khoảng trắng được thêm vào trước số đoán, chương trình vẫn nhận ra người dùng đã đoán 76. Hãy chạy chương trình vài lần để kiểm chứng các hành vi khác nhau với các loại dữ liệu nhập khác nhau: Đoán đúng số, đoán một số quá lớn và đoán một số quá nhỏ.

Giờ phần lớn trò chơi đã chạy, nhưng người dùng chỉ được đoán một lần. Hãy thay đổi điều đó bằng cách thêm một vòng lặp!

<a id="allowing-multiple-guesses-with-looping"></a>

## Cho phép đoán nhiều lần bằng vòng lặp

Từ khóa `loop` tạo ra một vòng lặp vô hạn. Chúng ta sẽ thêm một vòng lặp để người dùng có thêm cơ hội đoán số:

*Tên file: src/main.rs*

```rust
    // --snip--

    println!("The secret number is: {secret_number}");

    loop {
        println!("Please input your guess.");

        // --snip--

        match guess.cmp(&secret_number) {
            Ordering::Less => println!("Too small!"),
            Ordering::Greater => println!("Too big!"),
            Ordering::Equal => println!("You win!"),
        }
    }
}
```

Như bạn thấy, chúng ta đã chuyển mọi thứ từ lời nhắc nhập số đoán trở đi vào trong một vòng lặp. Hãy nhớ thụt lề các dòng bên trong vòng lặp thêm bốn dấu cách mỗi dòng và chạy lại chương trình. Giờ chương trình sẽ hỏi số đoán mãi mãi, điều này thực ra lại gây ra một vấn đề mới. Có vẻ như người dùng không thể thoát!

Người dùng luôn có thể ngắt chương trình bằng tổ hợp phím <kbd>ctrl</kbd>-<kbd>C</kbd>. Nhưng còn một cách khác để thoát khỏi con quái vật không biết no này, như đã nhắc đến trong phần bàn về `parse` ở ["So sánh số đoán với số bí mật"](#comparing-the-guess-to-the-secret-number): Nếu người dùng nhập một câu trả lời không phải số, chương trình sẽ crash. Chúng ta có thể tận dụng điều đó để cho phép người dùng thoát, như sau:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.23s
     Running `target/debug/guessing_game`
Guess the number!
The secret number is: 59
Please input your guess.
45
You guessed: 45
Too small!
Please input your guess.
60
You guessed: 60
Too big!
Please input your guess.
59
You guessed: 59
You win!
Please input your guess.
quit

thread 'main' panicked at src/main.rs:28:47:
Please type a number!: ParseIntError { kind: InvalidDigit }
note: run with `RUST_BACKTRACE=1` environment variable to display a backtrace
```

Gõ `quit` sẽ thoát trò chơi, nhưng như bạn sẽ nhận thấy, nhập bất kỳ dữ liệu không phải số nào khác cũng vậy. Nói nhẹ nhất thì điều này chưa tối ưu; chúng ta muốn trò chơi cũng dừng lại khi đoán đúng số.

<a id="quitting-after-a-correct-guess"></a>

### Thoát sau khi đoán đúng

Hãy lập trình để trò chơi thoát khi người dùng thắng bằng cách thêm câu lệnh `break`:

*Tên file: src/main.rs*

```rust
        // --snip--

        match guess.cmp(&secret_number) {
            Ordering::Less => println!("Too small!"),
            Ordering::Greater => println!("Too big!"),
            Ordering::Equal => {
                println!("You win!");
                break;
            }
        }
    }
}
```

Thêm dòng `break` sau `You win!` khiến chương trình thoát khỏi vòng lặp khi người dùng đoán đúng số bí mật. Thoát khỏi vòng lặp cũng có nghĩa là thoát khỏi chương trình, vì vòng lặp là phần cuối cùng của `main`.

<a id="handling-invalid-input"></a>

### Xử lý dữ liệu nhập không hợp lệ

Để tinh chỉnh thêm hành vi của trò chơi, thay vì làm chương trình crash khi người dùng nhập thứ không phải số, hãy để trò chơi bỏ qua dữ liệu không phải số để người dùng có thể tiếp tục đoán. Chúng ta có thể làm điều đó bằng cách sửa dòng mà `guess` được chuyển từ `String` sang `u32`, như trong Listing 2-5.

**Listing 2-5** — *Tên file: src/main.rs* — Bỏ qua số đoán không phải số và hỏi số đoán khác thay vì làm chương trình crash

```rust
        // --snip--

        io::stdin()
            .read_line(&mut guess)
            .expect("Failed to read line");

        let guess: u32 = match guess.trim().parse() {
            Ok(num) => num,
            Err(_) => continue,
        };

        println!("You guessed: {guess}");

        // --snip--
```

Chúng ta chuyển từ lời gọi `expect` sang biểu thức `match` để chuyển từ việc crash khi gặp lỗi sang xử lý lỗi. Hãy nhớ rằng `parse` trả về kiểu `Result` và `Result` là một enum có các variant `Ok` và `Err`. Ở đây chúng ta dùng biểu thức `match`, giống như đã làm với kết quả `Ordering` của method `cmp`.

Nếu `parse` chuyển chuỗi thành số thành công, nó sẽ trả về một giá trị `Ok` chứa số thu được. Giá trị `Ok` đó sẽ khớp với pattern của nhánh đầu tiên, và biểu thức `match` sẽ chỉ trả về giá trị `num` mà `parse` đã tạo ra và đặt bên trong giá trị `Ok`. Số đó sẽ nằm đúng chỗ chúng ta muốn trong biến `guess` mới đang được tạo.

Nếu `parse` _không_ chuyển được chuỗi thành số, nó sẽ trả về một giá trị `Err` chứa thêm thông tin về lỗi. Giá trị `Err` không khớp với pattern `Ok(num)` trong nhánh `match` đầu tiên, nhưng khớp với pattern `Err(_)` trong nhánh thứ hai. Dấu gạch dưới `_` là một giá trị bắt-tất-cả (catch-all); trong ví dụ này, chúng ta nói rằng chúng ta muốn khớp với mọi giá trị `Err`, bất kể bên trong chúng chứa thông tin gì. Vì vậy, chương trình sẽ thực thi code của nhánh thứ hai, `continue`, câu lệnh bảo chương trình chuyển sang vòng lặp tiếp theo của `loop` và hỏi một số đoán khác. Như vậy, về hiệu quả, chương trình bỏ qua mọi lỗi mà `parse` có thể gặp!

Giờ mọi thứ trong chương trình sẽ hoạt động như mong đợi. Hãy thử xem:

```console
$ cargo run
   Compiling guessing_game v0.1.0 (file:///projects/guessing_game)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.13s
     Running `target/debug/guessing_game`
Guess the number!
The secret number is: 61
Please input your guess.
10
You guessed: 10
Too small!
Please input your guess.
99
You guessed: 99
Too big!
Please input your guess.
foo
Please input your guess.
61
You guessed: 61
You win!
```

Tuyệt vời! Với một chỉnh sửa nhỏ cuối cùng, chúng ta sẽ hoàn thành trò chơi đoán số. Nhớ lại rằng chương trình vẫn đang in ra số bí mật. Điều đó hữu ích cho việc kiểm thử, nhưng nó phá hỏng trò chơi. Hãy xóa dòng `println!` in ra số bí mật. Listing 2-6 trình bày code cuối cùng.

**Listing 2-6** — *Tên file: src/main.rs* — Code hoàn chỉnh của trò chơi đoán số

```rust
use std::cmp::Ordering;
use std::io;

use rand::Rng;

fn main() {
    println!("Guess the number!");

    let secret_number = rand::thread_rng().gen_range(1..=100);

    loop {
        println!("Please input your guess.");

        let mut guess = String::new();

        io::stdin()
            .read_line(&mut guess)
            .expect("Failed to read line");

        let guess: u32 = match guess.trim().parse() {
            Ok(num) => num,
            Err(_) => continue,
        };

        println!("You guessed: {guess}");

        match guess.cmp(&secret_number) {
            Ordering::Less => println!("Too small!"),
            Ordering::Greater => println!("Too big!"),
            Ordering::Equal => {
                println!("You win!");
                break;
            }
        }
    }
}
```

Đến đây, bạn đã xây dựng thành công trò chơi đoán số. Xin chúc mừng!

<a id="summary"></a>

## Tóm tắt

Dự án này là một cách thực hành để giới thiệu cho bạn nhiều khái niệm Rust mới: `let`, `match`, hàm, việc sử dụng crate bên ngoài, và nhiều thứ khác. Trong vài chương tiếp theo, bạn sẽ học chi tiết hơn về các khái niệm này. Chương 3 đề cập đến các khái niệm mà hầu hết các ngôn ngữ lập trình đều có, như biến, kiểu dữ liệu và hàm, và cho thấy cách dùng chúng trong Rust. Chương 4 khám phá ownership, một tính năng khiến Rust khác biệt so với các ngôn ngữ khác. Chương 5 bàn về struct và cú pháp method, và Chương 6 giải thích cách enum hoạt động.
