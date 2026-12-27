<a id="control-flow"></a>

## Luồng điều khiển

> Nguồn: <https://rust-book.cs.brown.edu/ch03-05-control-flow.html>

Khả năng chạy một đoạn code tùy thuộc vào việc một điều kiện có `true` hay không, và khả năng chạy lặp lại một đoạn code khi một điều kiện còn `true`, là những khối xây dựng cơ bản trong hầu hết các ngôn ngữ lập trình. Các cấu trúc phổ biến nhất cho phép bạn điều khiển luồng thực thi của code Rust là biểu thức `if` và vòng lặp.

<a id="if-expressions"></a>

### Biểu thức `if`

Biểu thức `if` cho phép bạn rẽ nhánh code tùy theo điều kiện. Bạn đưa ra một điều kiện rồi phát biểu: "Nếu điều kiện này được thỏa mãn, hãy chạy khối code này. Nếu điều kiện không được thỏa mãn, đừng chạy khối code này."

Hãy tạo một project mới tên là _branches_ trong thư mục _projects_ để tìm hiểu biểu thức `if`. Trong file _src/main.rs_, nhập đoạn sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let number = 3;

    if number < 5 {
        println!("condition was true");
    } else {
        println!("condition was false");
    }
}
```

Mọi biểu thức `if` đều bắt đầu bằng từ khóa `if`, theo sau là một điều kiện. Trong trường hợp này, điều kiện kiểm tra xem biến `number` có giá trị nhỏ hơn 5 hay không. Chúng ta đặt khối code sẽ thực thi nếu điều kiện là `true` ngay sau điều kiện, bên trong cặp ngoặc nhọn. Các khối code gắn với điều kiện trong biểu thức `if` đôi khi được gọi là _nhánh_ (arm), giống như các nhánh trong biểu thức `match` mà chúng ta đã bàn ở mục ["So sánh số đoán với số bí mật"](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#comparing-the-guess-to-the-secret-number) trong Chương 2.

Chúng ta cũng có thể thêm một biểu thức `else` (không bắt buộc), và ở đây chúng ta đã chọn làm vậy, để cho chương trình một khối code thay thế để thực thi nếu điều kiện được tính ra `false`. Nếu bạn không viết biểu thức `else` và điều kiện là `false`, chương trình sẽ đơn giản bỏ qua khối `if` và chuyển sang đoạn code tiếp theo.

Hãy thử chạy đoạn code này; bạn sẽ thấy output sau:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.31s
     Running `target/debug/branches`
condition was true
```

Hãy thử đổi giá trị của `number` thành một giá trị khiến điều kiện là `false` để xem điều gì xảy ra:

```rust
    let number = 7;
```

Chạy lại chương trình và xem output:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.31s
     Running `target/debug/branches`
condition was false
```

Cũng cần lưu ý rằng điều kiện trong đoạn code này _bắt buộc_ phải là `bool`. Nếu điều kiện không phải `bool`, chúng ta sẽ gặp lỗi. Ví dụ, hãy thử chạy đoạn code sau:

*Tên file: src/main.rs*

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
fn main() {
    let number = 3;

    if number {
        println!("number was three");
    }
}
```

Lần này điều kiện `if` được tính ra giá trị `3`, và Rust báo lỗi:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
error[E0308]: mismatched types
 --> src/main.rs:4:8
  |
4 |     if number {
  |        ^^^^^^ expected `bool`, found integer

For more information about this error, try `rustc --explain E0308`.
error: could not compile `branches` (bin "branches") due to 1 previous error
```

Lỗi cho biết Rust mong đợi một `bool` nhưng lại nhận được một số nguyên. Không giống các ngôn ngữ như Ruby và JavaScript, Rust sẽ không tự động cố chuyển các kiểu không phải Boolean thành Boolean. Bạn phải viết tường minh và luôn đưa cho `if` một Boolean làm điều kiện. Ví dụ, nếu muốn khối code `if` chỉ chạy khi một số khác `0`, chúng ta có thể sửa biểu thức `if` thành như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    let number = 3;

    if number != 0 {
        println!("number was something other than zero");
    }
}
```

Chạy đoạn code này sẽ in ra `number was something other than zero`.

<a id="handling-multiple-conditions-with-else-if"></a>

#### Xử lý nhiều điều kiện với `else if`

Bạn có thể dùng nhiều điều kiện bằng cách kết hợp `if` và `else` thành biểu thức `else if`. Ví dụ:

*Tên file: src/main.rs*

```rust
fn main() {
    let number = 6;

    if number % 4 == 0 {
        println!("number is divisible by 4");
    } else if number % 3 == 0 {
        println!("number is divisible by 3");
    } else if number % 2 == 0 {
        println!("number is divisible by 2");
    } else {
        println!("number is not divisible by 4, 3, or 2");
    }
}
```

Chương trình này có bốn hướng đi khả dĩ. Sau khi chạy, bạn sẽ thấy output sau:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.31s
     Running `target/debug/branches`
number is divisible by 3
```

Khi chương trình này thực thi, nó kiểm tra lần lượt từng biểu thức `if` và thực thi thân đầu tiên có điều kiện được tính ra `true`. Lưu ý rằng dù 6 chia hết cho 2, chúng ta không thấy output `number is divisible by 2`, cũng không thấy dòng `number is not divisible by 4, 3, or 2` từ khối `else`. Đó là vì Rust chỉ thực thi khối của điều kiện `true` đầu tiên, và một khi đã tìm thấy, nó thậm chí không kiểm tra các điều kiện còn lại.

Dùng quá nhiều biểu thức `else if` có thể làm code rối rắm, nên nếu có nhiều hơn một, có thể bạn sẽ muốn refactor code. Chương 6 mô tả một cấu trúc rẽ nhánh mạnh mẽ của Rust tên là `match` cho những trường hợp này.

<a id="using-if-in-a-let-statement"></a>

#### Dùng `if` trong câu lệnh `let`

Vì `if` là một biểu thức, chúng ta có thể dùng nó ở vế phải của câu lệnh `let` để gán kết quả cho một biến, như trong Listing 3-2.

**Listing 3-2** — *Tên file: src/main.rs* — Gán kết quả của biểu thức `if` cho một biến

```rust
fn main() {
    let condition = true;
    let number = if condition { 5 } else { 6 };

    println!("The value of number is: {number}");
}
```

Biến `number` sẽ được gắn với một giá trị dựa trên kết quả của biểu thức `if`. Hãy chạy đoạn code này để xem điều gì xảy ra:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.30s
     Running `target/debug/branches`
The value of number is: 5
```

Hãy nhớ rằng các khối code được tính ra giá trị của biểu thức cuối cùng trong chúng, và bản thân các con số cũng là biểu thức. Trong trường hợp này, giá trị của toàn bộ biểu thức `if` phụ thuộc vào khối code nào được thực thi. Điều này có nghĩa là các giá trị có thể là kết quả từ mỗi nhánh của `if` phải cùng kiểu; trong Listing 3-2, kết quả của cả nhánh `if` lẫn nhánh `else` đều là số nguyên `i32`. Nếu các kiểu không khớp, như trong ví dụ sau, chúng ta sẽ gặp lỗi:

*Tên file: src/main.rs*

> ![Ferris với dấu chấm hỏi](https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg) *Code này không biên dịch được!*

```rust
fn main() {
    let condition = true;

    let number = if condition { 5 } else { "six" };

    println!("The value of number is: {number}");
}
```

Khi cố biên dịch đoạn code này, chúng ta sẽ gặp lỗi. Nhánh `if` và nhánh `else` có kiểu giá trị không tương thích, và Rust chỉ ra chính xác chỗ có vấn đề trong chương trình:

```console
$ cargo run
   Compiling branches v0.1.0 (file:///projects/branches)
error[E0308]: `if` and `else` have incompatible types
 --> src/main.rs:4:44
  |
4 |     let number = if condition { 5 } else { "six" };
  |                                 -          ^^^^^ expected integer, found `&str`
  |                                 |
  |                                 expected because of this

For more information about this error, try `rustc --explain E0308`.
error: could not compile `branches` (bin "branches") due to 1 previous error
```

Biểu thức trong khối `if` được tính ra một số nguyên, còn biểu thức trong khối `else` được tính ra một chuỗi. Điều này sẽ không chạy được, vì biến phải có một kiểu duy nhất, và Rust cần biết chắc chắn lúc biên dịch biến `number` có kiểu gì. Biết kiểu của `number` cho phép trình biên dịch kiểm chứng kiểu đó hợp lệ ở mọi nơi chúng ta dùng `number`. Rust sẽ không làm được điều đó nếu kiểu của `number` chỉ được xác định lúc chạy; trình biên dịch sẽ phức tạp hơn và đưa ra ít đảm bảo hơn về code nếu nó phải theo dõi nhiều kiểu giả định cho bất kỳ biến nào.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-05-control-flow.html).*

<a id="repetition-with-loops"></a>

### Lặp lại với vòng lặp

Thường thì việc thực thi một khối code nhiều hơn một lần là rất hữu ích. Cho công việc này, Rust cung cấp một số loại _vòng lặp_ (loop), chạy qua code bên trong thân vòng lặp đến cuối rồi lập tức quay lại từ đầu. Để thử nghiệm với vòng lặp, hãy tạo một project mới tên là _loops_.

Rust có ba loại vòng lặp: `loop`, `while` và `for`. Hãy thử từng loại.

<a id="repeating-code-with-loop"></a>

#### Lặp lại code với `loop`

Từ khóa `loop` bảo Rust thực thi một khối code lặp đi lặp lại, hoặc mãi mãi, hoặc cho đến khi bạn bảo nó dừng một cách tường minh.

Ví dụ, hãy sửa file _src/main.rs_ trong thư mục _loops_ thành như sau:

*Tên file: src/main.rs*

```rust
fn main() {
    loop {
        println!("again!");
    }
}
```

Khi chạy chương trình này, chúng ta sẽ thấy `again!` được in ra liên tục cho đến khi dừng chương trình bằng tay. Hầu hết các terminal hỗ trợ tổ hợp phím <kbd>ctrl</kbd>-<kbd>C</kbd> để ngắt một chương trình đang bị kẹt trong vòng lặp liên tục. Hãy thử xem:

```console
$ cargo run
   Compiling loops v0.1.0 (file:///projects/loops)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.08s
     Running `target/debug/loops`
again!
again!
again!
again!
^Cagain!
```

Ký hiệu `^C` cho biết vị trí bạn đã nhấn <kbd>ctrl</kbd>-<kbd>C</kbd>.

Bạn có thể thấy hoặc không thấy chữ `again!` được in ra sau `^C`, tùy thuộc vào việc code đang ở đâu trong vòng lặp khi nhận được tín hiệu ngắt.

May mắn là Rust cũng cung cấp cách thoát khỏi vòng lặp bằng code. Bạn có thể đặt từ khóa `break` bên trong vòng lặp để bảo chương trình khi nào ngừng thực thi vòng lặp. Nhớ lại rằng chúng ta đã làm điều này trong trò chơi đoán số ở mục ["Thoát sau khi đoán đúng"](../ch02-guessing-game-tutorial/ch02-00-guessing-game-tutorial.md#quitting-after-a-correct-guess) trong Chương 2, để thoát chương trình khi người dùng thắng trò chơi bằng cách đoán đúng số.

Chúng ta cũng đã dùng `continue` trong trò chơi đoán số; trong một vòng lặp, nó bảo chương trình bỏ qua phần code còn lại trong lượt lặp hiện tại và chuyển sang lượt lặp tiếp theo.

<a id="returning-values-from-loops"></a>

#### Trả về giá trị từ vòng lặp

Một trong những công dụng của `loop` là thử lại một thao tác mà bạn biết có thể thất bại, chẳng hạn kiểm tra xem một thread đã hoàn thành công việc chưa. Bạn cũng có thể cần truyền kết quả của thao tác đó ra khỏi vòng lặp cho phần code còn lại. Để làm điều này, bạn có thể thêm giá trị muốn trả về sau biểu thức `break` dùng để dừng vòng lặp; giá trị đó sẽ được trả ra khỏi vòng lặp để bạn có thể dùng, như sau:

```rust
fn main() {
    let mut counter = 0;

    let result = loop {
        counter += 1;

        if counter == 10 {
            break counter * 2;
        }
    };

    println!("The result is {result}");
}
```

Trước vòng lặp, chúng ta khai báo một biến tên là `counter` và khởi tạo nó bằng `0`. Sau đó, chúng ta khai báo một biến tên là `result` để giữ giá trị trả về từ vòng lặp. Ở mỗi lượt lặp, chúng ta cộng `1` vào biến `counter`, rồi kiểm tra xem `counter` có bằng `10` không. Khi bằng, chúng ta dùng từ khóa `break` với giá trị `counter * 2`. Sau vòng lặp, chúng ta dùng dấu chấm phẩy để kết thúc câu lệnh gán giá trị cho `result`. Cuối cùng, chúng ta in giá trị trong `result`, trong trường hợp này là `20`.

Bạn cũng có thể `return` từ bên trong vòng lặp. Trong khi `break` chỉ thoát khỏi vòng lặp hiện tại, `return` luôn thoát khỏi hàm hiện tại.

> *Lưu ý:* dấu chấm phẩy sau `break counter * 2` về mặt kỹ thuật là không bắt buộc. `break` rất giống `return`, ở chỗ cả hai đều có thể nhận một biểu thức làm đối số (không bắt buộc), và cả hai đều gây ra thay đổi trong luồng điều khiển. Code sau `break` hoặc `return` không bao giờ được thực thi, nên trình biên dịch Rust coi biểu thức `break` và biểu thức `return` có giá trị unit, tức `()`.

<a id="loop-labels-to-disambiguate-between-multiple-loops"></a>

<a id="disambiguating-with-loop-labels"></a>

#### Phân biệt bằng nhãn vòng lặp

Nếu bạn có vòng lặp lồng trong vòng lặp, `break` và `continue` áp dụng cho vòng lặp trong cùng tại điểm đó. Bạn có thể chỉ định một _nhãn vòng lặp_ (loop label) cho một vòng lặp (không bắt buộc), rồi dùng nhãn đó với `break` hoặc `continue` để chỉ định rằng các từ khóa này áp dụng cho vòng lặp được gắn nhãn thay vì vòng lặp trong cùng. Nhãn vòng lặp phải bắt đầu bằng một dấu nháy đơn. Đây là một ví dụ với hai vòng lặp lồng nhau:

```rust
fn main() {
    let mut count = 0;
    'counting_up: loop {
        println!("count = {count}");
        let mut remaining = 10;

        loop {
            println!("remaining = {remaining}");
            if remaining == 9 {
                break;
            }
            if count == 2 {
                break 'counting_up;
            }
            remaining -= 1;
        }

        count += 1;
    }
    println!("End count = {count}");
}
```

Vòng lặp ngoài có nhãn `'counting_up`, và nó sẽ đếm lên từ 0 đến 2. Vòng lặp trong không có nhãn đếm xuống từ 10 đến 9. `break` đầu tiên không chỉ định nhãn sẽ chỉ thoát khỏi vòng lặp trong. Câu lệnh `break 'counting_up;` sẽ thoát khỏi vòng lặp ngoài. Đoạn code này in ra:

```console
$ cargo run
   Compiling loops v0.1.0 (file:///projects/loops)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.58s
     Running `target/debug/loops`
count = 0
remaining = 10
remaining = 9
count = 1
remaining = 10
remaining = 9
count = 2
remaining = 10
End count = 2
```

<a id="conditional-loops-with-while"></a>

<a id="streamlining-conditional-loops-with-while"></a>

#### Đơn giản hóa vòng lặp có điều kiện với while

Một chương trình thường cần tính một điều kiện bên trong vòng lặp. Khi điều kiện còn `true`, vòng lặp chạy. Khi điều kiện không còn `true` nữa, chương trình gọi `break`, dừng vòng lặp. Có thể hiện thực hành vi như vậy bằng cách kết hợp `loop`, `if`, `else` và `break`; nếu muốn, bạn có thể thử điều đó ngay bây giờ trong một chương trình. Tuy nhiên, pattern này phổ biến đến mức Rust có sẵn một cấu trúc ngôn ngữ cho nó, gọi là vòng lặp `while`. Trong Listing 3-3, chúng ta dùng `while` để lặp chương trình ba lần, mỗi lần đếm ngược, rồi sau vòng lặp thì in một thông điệp và thoát.

**Listing 3-3** — *Tên file: src/main.rs* — Dùng vòng lặp `while` để chạy code khi một điều kiện còn được tính ra `true`

```rust
fn main() {
    let mut number = 3;

    while number != 0 {
        println!("{number}!");

        number -= 1;
    }

    println!("LIFTOFF!!!");
}
```

Cấu trúc này loại bỏ được rất nhiều tầng lồng nhau vốn cần thiết nếu bạn dùng `loop`, `if`, `else` và `break`, và nó rõ ràng hơn. Khi điều kiện còn được tính ra `true`, code chạy; ngược lại, nó thoát khỏi vòng lặp.

<a id="looping-through-a-collection-with-for"></a>

#### Duyệt qua collection với `for`

Bạn cũng có thể dùng cấu trúc `while` để lặp qua các phần tử của một collection, chẳng hạn một mảng. Ví dụ, vòng lặp trong Listing 3-4 in ra từng phần tử trong mảng `a`.

**Listing 3-4** — *Tên file: src/main.rs* — Duyệt qua từng phần tử của một collection bằng vòng lặp `while`

```rust
fn main() {
    let a = [10, 20, 30, 40, 50];
    let mut index = 0;

    while index < 5 {
        println!("the value is: {}", a[index]);

        index += 1;
    }
}
```

Ở đây, code đếm tăng dần qua các phần tử trong mảng. Nó bắt đầu từ chỉ mục `0` rồi lặp cho đến khi đạt tới chỉ mục cuối cùng trong mảng (tức là khi `index < 5` không còn `true`). Chạy đoạn code này sẽ in ra mọi phần tử trong mảng:

```console
$ cargo run
   Compiling loops v0.1.0 (file:///projects/loops)
    Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.32s
     Running `target/debug/loops`
the value is: 10
the value is: 20
the value is: 30
the value is: 40
the value is: 50
```

Cả năm giá trị của mảng đều xuất hiện trong terminal, như mong đợi. Dù `index` sẽ đạt giá trị `5` ở một thời điểm nào đó, vòng lặp dừng thực thi trước khi cố lấy giá trị thứ sáu từ mảng.

Tuy nhiên, cách tiếp cận này dễ gây lỗi; chúng ta có thể khiến chương trình panic nếu giá trị chỉ mục hoặc điều kiện kiểm tra không đúng. Ví dụ, nếu bạn sửa định nghĩa mảng `a` thành bốn phần tử nhưng quên cập nhật điều kiện thành `while index < 4`, code sẽ panic. Nó cũng chậm, vì trình biên dịch thêm code lúc chạy để kiểm tra xem chỉ mục có nằm trong giới hạn của mảng không ở mỗi lượt lặp.

Một lựa chọn ngắn gọn hơn là dùng vòng lặp `for` để thực thi code cho từng phần tử trong một collection. Vòng lặp `for` trông giống code trong Listing 3-5.

**Listing 3-5** — *Tên file: src/main.rs* — Duyệt qua từng phần tử của một collection bằng vòng lặp `for`

```rust
fn main() {
    let a = [10, 20, 30, 40, 50];

    for element in a {
        println!("the value is: {element}");
    }
}
```

Khi chạy đoạn code này, chúng ta sẽ thấy output giống như ở Listing 3-4. Quan trọng hơn, giờ chúng ta đã tăng độ an toàn của code và loại bỏ khả năng gặp bug do đi quá cuối mảng hoặc đi chưa đủ xa và bỏ sót một số phần tử. Mã máy được sinh ra từ vòng lặp `for` cũng có thể hiệu quả hơn, vì chỉ mục không cần được so sánh với độ dài mảng ở mỗi lượt lặp.

Với vòng lặp `for`, bạn sẽ không cần nhớ sửa code nào khác nếu thay đổi số lượng giá trị trong mảng, như với cách dùng trong Listing 3-4.

Sự an toàn và ngắn gọn của vòng lặp `for` khiến nó trở thành cấu trúc vòng lặp được dùng phổ biến nhất trong Rust. Ngay cả trong những tình huống bạn muốn chạy một đoạn code một số lần nhất định, như ví dụ đếm ngược dùng vòng lặp `while` trong Listing 3-3, hầu hết các Rustacean sẽ dùng vòng lặp `for`. Cách làm là dùng một `Range` do thư viện chuẩn cung cấp, thứ sinh ra mọi số theo thứ tự, bắt đầu từ một số và kết thúc trước một số khác.

Đây là phiên bản đếm ngược dùng vòng lặp `for` và một method khác mà chúng ta chưa nói đến, `rev`, để đảo ngược khoảng:

*Tên file: src/main.rs*

```rust
fn main() {
    for number in (1..4).rev() {
        println!("{number}!");
    }
    println!("LIFTOFF!!!");
}
```

Đoạn code này đẹp hơn một chút, phải không?

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch03-05-control-flow.html).*

<a id="summary"></a>

## Tóm tắt

Bạn đã làm được! Đây là một chương khá dài: Bạn đã học về biến, kiểu dữ liệu vô hướng và phức hợp, hàm, comment, biểu thức `if` và vòng lặp! Để luyện tập các khái niệm được bàn trong chương này, hãy thử viết chương trình làm những việc sau:

- Chuyển đổi nhiệt độ giữa độ F (Fahrenheit) và độ C (Celsius).
- Sinh ra số Fibonacci thứ *n*.
- In lời bài hát Giáng sinh "The Twelve Days of Christmas", tận dụng sự lặp lại trong bài hát.

Khi bạn sẵn sàng đi tiếp, chúng ta sẽ nói về một khái niệm trong Rust _không_ phổ biến ở các ngôn ngữ lập trình khác: ownership.
