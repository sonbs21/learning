<a id="variables-and-mutability"></a>

## Biến và tính khả biến

> Nguồn: <https://rust-book.cs.brown.edu/ch03-01-variables-and-mutability.html>

Như đã nhắc đến ở mục ["Lưu giá trị bằng biến"](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#storing-values-with-variables), mặc định biến là bất biến (immutable). Đây là một trong nhiều cách Rust "khẽ đẩy" bạn viết code theo hướng tận dụng sự an toàn và khả năng lập trình đồng thời dễ dàng mà Rust mang lại. Tuy nhiên, bạn vẫn có lựa chọn làm cho biến khả biến (mutable). Hãy cùng tìm hiểu Rust khuyến khích bạn ưu tiên tính bất biến như thế nào và tại sao, cũng như tại sao đôi khi bạn lại muốn không dùng nó.

Khi một biến là bất biến, một khi một giá trị đã được gắn với một tên, bạn không thể thay đổi giá trị đó. Để minh họa, hãy tạo một project mới tên là _variables_ trong thư mục _projects_ bằng lệnh `cargo new variables`.

Sau đó, trong thư mục _variables_ mới, mở _src/main.rs_ và thay code của nó bằng đoạn code sau, đoạn code này hiện chưa biên dịch được:

*Tên file: src/main.rs*

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
fn main() {
    let x = 5;
    println!("The value of x is: {x}");
    x = 6;
    println!("The value of x is: {x}");
}
```

Lưu lại và chạy chương trình bằng `cargo run`. Bạn sẽ nhận được thông báo lỗi liên quan đến tính bất biến, như trong output sau:

```console
$ cargo run
   Compiling variables v0.1.0 (file:///projects/variables)
error[E0384]: cannot assign twice to immutable variable `x`
 --> src/main.rs:4:5
  |
2 |     let x = 5;
  |         - first assignment to `x`
3 |     println!("The value of x is: {x}");
4 |     x = 6;
  |     ^^^^^ cannot assign twice to immutable variable
  |
help: consider making this binding mutable
  |
2 |     let mut x = 5;
  |         +++

For more information about this error, try `rustc --explain E0384`.
error: could not compile `variables` (bin "variables") due to 1 previous error
```

Ví dụ này cho thấy trình biên dịch giúp bạn tìm lỗi trong chương trình như thế nào. Lỗi biên dịch có thể gây bực bội, nhưng thực ra chúng chỉ có nghĩa là chương trình của bạn chưa làm điều bạn muốn một cách an toàn; chúng _không_ có nghĩa là bạn không phải một lập trình viên giỏi! Các Rustacean giàu kinh nghiệm vẫn gặp lỗi biên dịch.

Bạn nhận được thông báo lỗi `` cannot assign twice to immutable variable `x` `` vì bạn đã cố gán giá trị thứ hai cho biến bất biến `x`.

Việc chúng ta nhận lỗi lúc biên dịch khi cố thay đổi một giá trị đã được chỉ định là bất biến là rất quan trọng, vì chính tình huống này có thể dẫn đến bug. Nếu một phần code của chúng ta hoạt động dựa trên giả định rằng một giá trị sẽ không bao giờ thay đổi, còn một phần khác lại thay đổi giá trị đó, thì có thể phần code đầu tiên sẽ không làm đúng điều nó được thiết kế để làm. Nguyên nhân của loại bug này có thể khó truy ra sau khi sự việc đã xảy ra, đặc biệt khi phần code thứ hai chỉ _thỉnh thoảng_ mới thay đổi giá trị. Trình biên dịch Rust đảm bảo rằng khi bạn tuyên bố một giá trị sẽ không thay đổi, nó thực sự sẽ không thay đổi, nên bạn không phải tự theo dõi điều đó. Nhờ vậy code của bạn dễ suy luận hơn.

Nhưng tính khả biến có thể rất hữu ích và giúp viết code thuận tiện hơn. Dù biến mặc định là bất biến, bạn có thể làm cho chúng khả biến bằng cách thêm `mut` trước tên biến như bạn đã làm ở [Chương 2](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#storing-values-with-variables). Thêm `mut` cũng truyền đạt ý định tới những người đọc code sau này, cho biết các phần khác của code sẽ thay đổi giá trị của biến này.

Ví dụ, hãy sửa _src/main.rs_ thành như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let mut x = 5;
    println!("The value of x is: {x}");
    x = 6;
    println!("The value of x is: {x}");
}
```

Giờ khi chạy chương trình, chúng ta nhận được:

```console
$ cargo run
   Compiling variables v0.1.0 (file:///projects/variables)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.30s
     Running `target/debug/variables`
The value of x is: 5
The value of x is: 6
```

Chúng ta được phép thay đổi giá trị gắn với `x` từ `5` thành `6` khi dùng `mut`. Rốt cuộc, quyết định có dùng tính khả biến hay không là ở bạn, và tùy vào điều bạn nghĩ là rõ ràng nhất trong tình huống cụ thể đó.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-01-variables-and-mutability.html).*

<a id="constants"></a>

<a id="declaring-constants"></a>

### Khai báo hằng số

Giống như biến bất biến, _hằng số_ (constant) là các giá trị được gắn với một tên và không được phép thay đổi, nhưng có một vài điểm khác biệt giữa hằng số và biến.

Thứ nhất, bạn không được phép dùng `mut` với hằng số. Hằng số không chỉ bất biến theo mặc định — chúng luôn luôn bất biến. Bạn khai báo hằng số bằng từ khóa `const` thay vì từ khóa `let`, và kiểu của giá trị _bắt buộc_ phải được chú thích. Chúng ta sẽ đề cập đến kiểu và chú thích kiểu ở mục tiếp theo, ["Kiểu dữ liệu"](ch03-02-data-types.md#data-types), nên đừng lo về chi tiết lúc này. Chỉ cần biết rằng bạn luôn phải chú thích kiểu.

Hằng số có thể được khai báo trong bất kỳ scope nào, kể cả scope toàn cục (global), điều này khiến chúng hữu ích cho các giá trị mà nhiều phần của code cần biết.

Điểm khác biệt cuối cùng là hằng số chỉ có thể được gán bằng một biểu thức hằng (constant expression), không phải kết quả của một giá trị chỉ có thể tính được lúc chạy.

Đây là một ví dụ về khai báo hằng số:

```rust
const THREE_HOURS_IN_SECONDS: u32 = 60 * 60 * 3;
```

Tên của hằng số là `THREE_HOURS_IN_SECONDS`, và giá trị của nó được đặt bằng kết quả của phép nhân 60 (số giây trong một phút) với 60 (số phút trong một giờ) với 3 (số giờ chúng ta muốn đếm trong chương trình này). Quy ước đặt tên hằng số của Rust là viết hoa toàn bộ, với dấu gạch dưới giữa các từ. Trình biên dịch có thể tính một tập giới hạn các phép toán lúc biên dịch, cho phép chúng ta chọn viết giá trị này theo cách dễ hiểu và dễ kiểm chứng hơn, thay vì đặt hằng số này bằng giá trị 10.800. Xem [mục về tính toán hằng trong Rust Reference](https://doc.rust-lang.org/reference/const_eval.html) để biết thêm về các phép toán có thể dùng khi khai báo hằng số.

Hằng số có hiệu lực trong suốt thời gian chương trình chạy, trong phạm vi scope nơi chúng được khai báo. Tính chất này khiến hằng số hữu ích cho các giá trị trong miền nghiệp vụ của ứng dụng mà nhiều phần của chương trình có thể cần biết, chẳng hạn số điểm tối đa mà một người chơi được phép đạt trong trò chơi, hay tốc độ ánh sáng.

Đặt tên cho các giá trị viết cứng (hardcoded) được dùng khắp chương trình dưới dạng hằng số giúp truyền đạt ý nghĩa của giá trị đó tới những người bảo trì code sau này. Nó cũng giúp chỉ có một chỗ duy nhất trong code mà bạn cần thay đổi nếu giá trị viết cứng cần được cập nhật trong tương lai.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-01-variables-and-mutability.html).*

<a id="shadowing"></a>

### Shadowing

Như bạn đã thấy trong hướng dẫn trò chơi đoán số ở [Chương 2](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#comparing-the-guess-to-the-secret-number), bạn có thể khai báo một biến mới cùng tên với một biến trước đó. Các Rustacean nói rằng biến đầu tiên bị biến thứ hai _che khuất_ (shadowed), nghĩa là biến thứ hai là thứ trình biên dịch sẽ thấy khi bạn dùng tên biến đó. Về hiệu quả, biến thứ hai che lấp biến thứ nhất, nhận về mình mọi lần sử dụng tên biến cho đến khi chính nó bị che khuất hoặc scope kết thúc. Chúng ta có thể shadow một biến bằng cách dùng cùng tên biến và lặp lại từ khóa `let` như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let x = 5;

    let x = x + 1;

    {
        let x = x * 2;
        println!("The value of x in the inner scope is: {x}");
    }

    println!("The value of x is: {x}");
}
```

Chương trình này đầu tiên gắn `x` với giá trị `5`. Sau đó, nó tạo một biến mới `x` bằng cách lặp lại `let x =`, lấy giá trị ban đầu và cộng thêm `1` để giá trị của `x` là `6`. Rồi, bên trong một scope bên trong được tạo bằng cặp ngoặc nhọn, câu lệnh `let` thứ ba cũng shadow `x` và tạo một biến mới, nhân giá trị trước đó với `2` để `x` có giá trị `12`. Khi scope đó kết thúc, việc shadow bên trong cũng kết thúc và `x` trở lại là `6`. Khi chạy chương trình này, nó sẽ in ra:

```console
$ cargo run
   Compiling variables v0.1.0 (file:///projects/variables)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.31s
     Running `target/debug/variables`
The value of x in the inner scope is: 12
The value of x is: 6
```

Shadowing khác với việc đánh dấu một biến là `mut`, vì chúng ta sẽ gặp lỗi biên dịch nếu vô tình cố gán lại biến này mà không dùng từ khóa `let`. Bằng cách dùng `let`, chúng ta có thể thực hiện vài phép biến đổi trên một giá trị nhưng biến vẫn bất biến sau khi các phép biến đổi đó hoàn tất.

Điểm khác biệt còn lại giữa `mut` và shadowing là vì về bản chất chúng ta đang tạo một biến mới khi dùng lại từ khóa `let`, chúng ta có thể thay đổi kiểu của giá trị nhưng vẫn dùng lại cùng tên. Ví dụ, giả sử chương trình yêu cầu người dùng cho biết họ muốn bao nhiêu khoảng trắng giữa các đoạn văn bản bằng cách nhập các ký tự khoảng trắng, rồi chúng ta muốn lưu dữ liệu nhập đó dưới dạng số:

```rust
    let spaces = "   ";
    let spaces = spaces.len();
```

Biến `spaces` đầu tiên có kiểu chuỗi, và biến `spaces` thứ hai có kiểu số. Như vậy, shadowing giúp chúng ta khỏi phải nghĩ ra các tên khác nhau, như `spaces_str` và `spaces_num`; thay vào đó, chúng ta có thể dùng lại tên `spaces` đơn giản hơn. Tuy nhiên, nếu cố dùng `mut` cho việc này, như dưới đây, chúng ta sẽ gặp lỗi biên dịch:

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
    let mut spaces = "   ";
    spaces = spaces.len();
```

Lỗi cho biết chúng ta không được phép thay đổi kiểu của một biến:

```console
$ cargo run
   Compiling variables v0.1.0 (file:///projects/variables)
error[E0308]: mismatched types
 --> src/main.rs:3:14
  |
2 |     let mut spaces = "   ";
  |                      ----- expected due to this value
3 |     spaces = spaces.len();
  |              ^^^^^^^^^^^^ expected `&str`, found `usize`

For more information about this error, try `rustc --explain E0308`.
error: could not compile `variables` (bin "variables") due to 1 previous error
```

Giờ chúng ta đã tìm hiểu cách biến hoạt động, hãy xem thêm các kiểu dữ liệu mà chúng có thể có.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-01-variables-and-mutability.html).*
