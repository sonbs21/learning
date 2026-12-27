## Hello, Cargo!

> Nguồn: <https://rust-book.cs.brown.edu/ch01-03-hello-cargo.html>

Cargo là hệ thống build và trình quản lý package của Rust. Hầu hết các Rustacean dùng công cụ này để quản lý project Rust của mình, vì Cargo lo giúp bạn rất nhiều việc, như build code, tải các thư viện mà code của bạn phụ thuộc vào, và build các thư viện đó. (Chúng ta gọi những thư viện mà code của bạn cần là _dependency_.)

Những chương trình Rust đơn giản nhất, như chương trình chúng ta đã viết đến giờ, không có dependency nào. Nếu chúng ta build project "Hello, world!" bằng Cargo, nó sẽ chỉ dùng phần của Cargo phụ trách việc build code. Khi bạn viết các chương trình Rust phức tạp hơn, bạn sẽ thêm dependency, và nếu bạn bắt đầu project bằng Cargo thì việc thêm dependency sẽ dễ dàng hơn nhiều.

Vì phần lớn các project Rust dùng Cargo, phần còn lại của cuốn sách giả định rằng bạn cũng dùng Cargo. Cargo được cài sẵn cùng Rust nếu bạn dùng các trình cài đặt chính thức được nói đến trong mục ["Cài đặt"](ch01-01-installation.md). Nếu bạn cài Rust bằng cách khác, hãy kiểm tra xem Cargo đã được cài chưa bằng cách nhập lệnh sau vào terminal:

```console
$ cargo --version
```

Nếu bạn thấy số phiên bản, tức là bạn đã có nó! Nếu bạn thấy lỗi, chẳng hạn `command not found`, hãy xem tài liệu của phương pháp cài đặt bạn đã dùng để biết cách cài Cargo riêng.

### Tạo project bằng Cargo

Hãy tạo một project mới bằng Cargo và xem nó khác thế nào so với project "Hello, world!" ban đầu. Quay lại thư mục _projects_ của bạn (hoặc bất cứ nơi nào bạn đã chọn để lưu code). Sau đó, trên bất kỳ hệ điều hành nào, chạy lệnh sau:

```console
$ cargo new hello_cargo
$ cd hello_cargo
```

Lệnh đầu tiên tạo ra một thư mục và project mới tên là _hello_cargo_. Chúng ta đã đặt tên project là _hello_cargo_, và Cargo tạo các file của nó trong một thư mục cùng tên.

Đi vào thư mục _hello_cargo_ và liệt kê các file. Bạn sẽ thấy Cargo đã tạo cho chúng ta hai file và một thư mục: một file _Cargo.toml_ và một thư mục _src_ chứa file _main.rs_ bên trong.

Nó cũng khởi tạo một Git repository mới cùng với một file _.gitignore_. Các file Git sẽ không được tạo nếu bạn chạy `cargo new` bên trong một Git repository có sẵn; bạn có thể ghi đè hành vi này bằng cách dùng `cargo new --vcs=git`.

> Lưu ý: Git là một hệ thống quản lý phiên bản phổ biến. Bạn có thể thay đổi để `cargo new` dùng một hệ thống quản lý phiên bản khác hoặc không dùng hệ thống nào bằng cờ `--vcs`. Chạy `cargo new --help` để xem các tùy chọn có sẵn.

Mở _Cargo.toml_ trong trình soạn thảo văn bản bạn chọn. Nó sẽ trông giống với code trong Listing 1-2.

**Listing 1-2** — *Tên file: Cargo.toml* — Nội dung của *Cargo.toml* được tạo bởi `cargo new`

```toml
[package]
name = "hello_cargo"
version = "0.1.0"
edition = "2024"

[dependencies]
```

File này ở định dạng [_TOML_](https://toml.io) (_Tom's Obvious, Minimal Language_), là định dạng cấu hình của Cargo.

Dòng đầu tiên, `[package]`, là tiêu đề của một section, cho biết các câu lệnh tiếp theo đang cấu hình một package. Khi thêm thông tin vào file này, chúng ta sẽ thêm các section khác.

Ba dòng tiếp theo đặt thông tin cấu hình mà Cargo cần để biên dịch chương trình của bạn: tên, phiên bản và edition của Rust được dùng. Chúng ta sẽ nói về key `edition` trong [Phụ lục E](../appendix/appendix-05-editions.md).

Dòng cuối cùng, `[dependencies]`, là phần mở đầu của một section để bạn liệt kê các dependency của project. Trong Rust, các gói code được gọi là _crate_. Chúng ta sẽ không cần crate nào khác cho project này, nhưng sẽ cần trong project đầu tiên ở Chương 2, nên khi đó chúng ta sẽ dùng section dependencies này.

Giờ hãy mở _src/main.rs_ và xem qua:

*Tên file: src/main.rs*

```rust
fn main() {
    println!("Hello, world!");
}
```

Cargo đã tạo sẵn cho bạn một chương trình "Hello, world!", giống hệt chương trình chúng ta đã viết trong Listing 1-1! Đến giờ, điểm khác biệt giữa project của chúng ta và project do Cargo tạo là Cargo đặt code trong thư mục _src_, và chúng ta có một file cấu hình _Cargo.toml_ ở thư mục gốc.

Cargo mong đợi các file mã nguồn của bạn nằm trong thư mục _src_. Thư mục gốc của project chỉ dành cho các file README, thông tin giấy phép (license), file cấu hình và bất cứ thứ gì không liên quan đến code của bạn. Dùng Cargo giúp bạn tổ chức project. Mỗi thứ đều có chỗ của nó, và mọi thứ đều nằm đúng chỗ.

Nếu bạn đã bắt đầu một project không dùng Cargo, như chúng ta đã làm với project "Hello, world!", bạn có thể chuyển nó thành project dùng Cargo. Di chuyển code của project vào thư mục _src_ và tạo một file _Cargo.toml_ phù hợp. Một cách dễ để có file _Cargo.toml_ là chạy `cargo init`, lệnh này sẽ tự động tạo file cho bạn.

### Build và chạy một project Cargo

Giờ hãy xem có gì khác khi chúng ta build và chạy chương trình "Hello, world!" bằng Cargo! Từ thư mục _hello_cargo_, build project bằng cách nhập lệnh sau:

```console
$ cargo build
   Compiling hello_cargo v0.1.0 (file:///projects/hello_cargo)
    Finished dev [unoptimized + debuginfo] target(s) in 2.85 secs
```

Lệnh này tạo một file thực thi tại _target/debug/hello_cargo_ (hoặc _target\debug\hello_cargo.exe_ trên Windows) thay vì trong thư mục hiện tại. Vì bản build mặc định là bản build debug, Cargo đặt file binary vào thư mục tên là _debug_. Bạn có thể chạy file thực thi bằng lệnh này:

```console
$ ./target/debug/hello_cargo # or .\target\debug\hello_cargo.exe on Windows
Hello, world!
```

Nếu mọi thứ suôn sẻ, `Hello, world!` sẽ được in ra terminal. Chạy `cargo build` lần đầu cũng khiến Cargo tạo một file mới ở thư mục gốc: _Cargo.lock_. File này theo dõi phiên bản chính xác của các dependency trong project. Project này không có dependency nên file khá trống. Bạn sẽ không bao giờ phải sửa file này bằng tay; Cargo quản lý nội dung của nó cho bạn.

Chúng ta vừa build project bằng `cargo build` và chạy nó bằng `./target/debug/hello_cargo`, nhưng chúng ta cũng có thể dùng `cargo run` để biên dịch code rồi chạy file thực thi thu được, tất cả trong một lệnh:

```console
$ cargo run
    Finished dev [unoptimized + debuginfo] target(s) in 0.0 secs
     Running `target/debug/hello_cargo`
Hello, world!
```

Dùng `cargo run` tiện hơn so với việc phải nhớ chạy `cargo build` rồi dùng cả đường dẫn đến file binary, nên hầu hết lập trình viên dùng `cargo run`.

Để ý rằng lần này chúng ta không thấy output cho biết Cargo đang biên dịch `hello_cargo`. Cargo nhận ra các file không thay đổi, nên nó không build lại mà chỉ chạy file binary. Nếu bạn đã sửa mã nguồn, Cargo sẽ build lại project trước khi chạy, và bạn sẽ thấy output này:

```console
$ cargo run
   Compiling hello_cargo v0.1.0 (file:///projects/hello_cargo)
    Finished dev [unoptimized + debuginfo] target(s) in 0.33 secs
     Running `target/debug/hello_cargo`
Hello, world!
```

Cargo cũng cung cấp một lệnh tên là `cargo check`. Lệnh này kiểm tra nhanh code của bạn để đảm bảo nó biên dịch được nhưng không tạo ra file thực thi:

```console
$ cargo check
   Checking hello_cargo v0.1.0 (file:///projects/hello_cargo)
    Finished dev [unoptimized + debuginfo] target(s) in 0.32 secs
```

Tại sao bạn lại không muốn có file thực thi? Thường thì `cargo check` nhanh hơn nhiều so với `cargo build` vì nó bỏ qua bước tạo file thực thi. Nếu bạn liên tục kiểm tra công việc trong lúc viết code, dùng `cargo check` sẽ giúp bạn biết nhanh hơn project có còn biên dịch được không! Vì vậy, nhiều Rustacean chạy `cargo check` định kỳ trong lúc viết chương trình để đảm bảo nó biên dịch được. Sau đó, họ chạy `cargo build` khi đã sẵn sàng dùng file thực thi.

Hãy tóm tắt những gì chúng ta đã học được về Cargo cho đến giờ:

- Chúng ta có thể tạo project bằng `cargo new`.
- Chúng ta có thể build project bằng `cargo build`.
- Chúng ta có thể build và chạy project trong một bước bằng `cargo run`.
- Chúng ta có thể build project mà không tạo file binary, để kiểm tra lỗi, bằng `cargo check`.
- Thay vì lưu kết quả build vào cùng thư mục với code, Cargo lưu nó trong thư mục _target/debug_.

Một lợi thế nữa của việc dùng Cargo là các lệnh giống nhau bất kể bạn làm việc trên hệ điều hành nào. Vì vậy, từ đây trở đi, chúng tôi sẽ không đưa ra hướng dẫn riêng cho Linux và macOS so với Windows nữa.

### Build để phát hành

Khi project của bạn cuối cùng đã sẵn sàng để phát hành, bạn có thể dùng `cargo build --release` để biên dịch nó với các tối ưu hóa. Lệnh này sẽ tạo file thực thi trong _target/release_ thay vì _target/debug_. Các tối ưu hóa giúp code Rust của bạn chạy nhanh hơn, nhưng bật chúng lên sẽ làm tăng thời gian biên dịch chương trình. Đây là lý do có hai profile khác nhau: một cho phát triển, khi bạn muốn build lại nhanh và thường xuyên, và một để build chương trình cuối cùng mà bạn sẽ đưa cho người dùng, thứ sẽ không bị build lại nhiều lần và sẽ chạy nhanh nhất có thể. Nếu bạn đang đo hiệu năng (benchmark) thời gian chạy của code, hãy nhớ chạy `cargo build --release` và benchmark bằng file thực thi trong _target/release_.

<a id="cargo-as-convention"></a>

### Tận dụng các quy ước của Cargo

Với các project đơn giản, Cargo không mang lại nhiều giá trị hơn so với chỉ dùng `rustc`, nhưng nó sẽ chứng tỏ giá trị khi chương trình của bạn trở nên phức tạp hơn. Khi chương trình lớn lên thành nhiều file hoặc cần dependency, việc để Cargo điều phối quá trình build sẽ dễ dàng hơn nhiều.

Dù project `hello_cargo` rất đơn giản, giờ nó đã dùng phần lớn bộ công cụ thực tế mà bạn sẽ dùng trong suốt sự nghiệp Rust của mình. Thực tế, để làm việc với bất kỳ project có sẵn nào, bạn có thể dùng các lệnh sau để lấy code bằng Git, chuyển vào thư mục của project đó và build:

```console
$ git clone example.org/someproject
$ cd someproject
$ cargo build
```

Để biết thêm thông tin về Cargo, hãy xem [tài liệu của nó](https://doc.rust-lang.org/cargo/).

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch01-03-hello-cargo.html).*

## Tóm tắt

Bạn đã có một khởi đầu tuyệt vời trên hành trình Rust của mình! Trong chương này, bạn đã học cách:

- Cài phiên bản stable mới nhất của Rust bằng `rustup`.
- Cập nhật lên phiên bản Rust mới hơn.
- Mở tài liệu được cài cục bộ.
- Viết và chạy chương trình "Hello, world!" bằng `rustc` trực tiếp.
- Tạo và chạy một project mới theo các quy ước của Cargo.

Đây là thời điểm tuyệt vời để xây dựng một chương trình lớn hơn nhằm làm quen với việc đọc và viết code Rust. Vì vậy, trong Chương 2, chúng ta sẽ xây dựng một chương trình trò chơi đoán số. Nếu bạn muốn bắt đầu bằng việc học cách các khái niệm lập trình phổ biến hoạt động trong Rust, hãy xem Chương 3 rồi quay lại Chương 2.
