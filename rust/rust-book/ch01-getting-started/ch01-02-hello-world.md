## Hello, World!

> Nguồn: <https://rust-book.cs.brown.edu/ch01-02-hello-world.html>

Giờ bạn đã cài Rust, đến lúc viết chương trình Rust đầu tiên. Khi học một ngôn ngữ mới, người ta thường viết một chương trình nhỏ in dòng chữ `Hello, world!` ra màn hình, nên chúng ta cũng sẽ làm như vậy ở đây!

> Lưu ý: Cuốn sách này giả định bạn đã quen cơ bản với dòng lệnh. Rust không đòi hỏi cụ thể gì về việc bạn soạn thảo, dùng công cụ nào hay code nằm ở đâu, nên nếu bạn thích dùng IDE thay vì dòng lệnh, cứ thoải mái dùng IDE yêu thích của mình. Hiện nay nhiều IDE đã hỗ trợ Rust ở một mức độ nào đó; hãy xem tài liệu của IDE để biết chi tiết. Nhóm Rust đã tập trung vào việc hỗ trợ IDE thật tốt thông qua `rust-analyzer`. Xem [Phụ lục D](../appendix/appendix-04-useful-development-tools.md) để biết thêm chi tiết.

<a id="creating-a-project-directory"></a>

### Thiết lập thư mục project

Bạn sẽ bắt đầu bằng việc tạo một thư mục để chứa code Rust. Với Rust, code của bạn nằm ở đâu cũng không quan trọng, nhưng với các bài tập và dự án trong cuốn sách này, chúng tôi gợi ý tạo một thư mục _projects_ trong thư mục home và để tất cả project của bạn ở đó.

Mở terminal và nhập các lệnh sau để tạo thư mục _projects_ và một thư mục cho project "Hello, world!" bên trong thư mục _projects_.

Với Linux, macOS và PowerShell trên Windows, nhập:

```console
$ mkdir ~/projects
$ cd ~/projects
$ mkdir hello_world
$ cd hello_world
```

Với Windows CMD, nhập:

```cmd
> mkdir "%USERPROFILE%\projects"
> cd /d "%USERPROFILE%\projects"
> mkdir hello_world
> cd hello_world
```

<a id="writing-and-running-a-rust-program"></a>

### Kiến thức cơ bản về chương trình Rust

Tiếp theo, tạo một file mã nguồn mới và đặt tên là _main.rs_. File Rust luôn kết thúc bằng phần mở rộng _.rs_. Nếu tên file có nhiều hơn một từ, quy ước là dùng dấu gạch dưới để ngăn cách chúng. Ví dụ, dùng _hello_world.rs_ thay vì _helloworld.rs_.

Giờ hãy mở file _main.rs_ bạn vừa tạo và nhập code trong Listing 1-1.

**Listing 1-1** — *Tên file: main.rs* — Một chương trình in ra `Hello, world!`

```rust
fn main() {
    println!("Hello, world!");
}
```

Lưu file và quay lại cửa sổ terminal trong thư mục _~/projects/hello_world_. Trên Linux hoặc macOS, nhập các lệnh sau để biên dịch và chạy file:

```console
$ rustc main.rs
$ ./main
Hello, world!
```

Trên Windows, nhập lệnh `.\main` thay vì `./main`:

```powershell
> rustc main.rs
> .\main
Hello, world!
```

Bất kể bạn dùng hệ điều hành nào, chuỗi `Hello, world!` sẽ được in ra terminal. Nếu bạn không thấy output này, hãy xem lại phần ["Khắc phục sự cố"](ch01-01-installation.md#khắc-phục-sự-cố) của mục Cài đặt để biết cách tìm trợ giúp.

Nếu `Hello, world!` đã được in ra, xin chúc mừng! Bạn đã chính thức viết một chương trình Rust. Điều đó khiến bạn trở thành một lập trình viên Rust — chào mừng bạn!

<a id="anatomy-of-a-rust-program"></a>

### Cấu tạo của một chương trình Rust

Hãy cùng xem xét chi tiết chương trình "Hello, world!" này. Đây là mảnh ghép đầu tiên:

```rust
fn main() {

}
```

Những dòng này định nghĩa một hàm tên là `main`. Hàm `main` rất đặc biệt: Nó luôn là đoạn code đầu tiên được chạy trong mọi chương trình Rust thực thi được. Ở đây, dòng đầu tiên khai báo một hàm tên `main` không có tham số và không trả về gì. Nếu có tham số, chúng sẽ nằm trong cặp dấu ngoặc đơn (`()`).

Thân hàm được bao bởi `{}`. Rust yêu cầu dấu ngoặc nhọn bao quanh thân của mọi hàm. Phong cách tốt là đặt dấu ngoặc nhọn mở trên cùng dòng với phần khai báo hàm, thêm một dấu cách ở giữa.

> Lưu ý: Nếu bạn muốn tuân theo một phong cách chuẩn trong các project Rust, bạn có thể dùng công cụ định dạng tự động tên là `rustfmt` để định dạng code theo một phong cách nhất định (thêm về `rustfmt` trong [Phụ lục D](../appendix/appendix-04-useful-development-tools.md)). Nhóm Rust đã đưa công cụ này vào bản phân phối Rust chuẩn, giống như `rustc`, nên nó hẳn đã được cài sẵn trên máy bạn!

Thân hàm `main` chứa đoạn code sau:

```rust
println!("Hello, world!");
```

Dòng này làm toàn bộ công việc trong chương trình nhỏ này: Nó in văn bản ra màn hình. Có ba chi tiết quan trọng cần để ý ở đây.

Thứ nhất, `println!` gọi một macro của Rust. Nếu nó gọi một hàm thì sẽ được viết là `println` (không có `!`). Macro trong Rust là cách viết code sinh ra code để mở rộng cú pháp Rust, và chúng ta sẽ bàn chi tiết hơn về chúng trong [Chương 20](../ch20-advanced-features/ch20-05-macros.md). Hiện tại, bạn chỉ cần biết rằng dùng `!` nghĩa là bạn đang gọi một macro thay vì một hàm bình thường, và macro không phải lúc nào cũng tuân theo các quy tắc giống như hàm.

Thứ hai, bạn thấy chuỗi `"Hello, world!"`. Chúng ta truyền chuỗi này làm đối số cho `println!`, và chuỗi được in ra màn hình.

Thứ ba, chúng ta kết thúc dòng bằng dấu chấm phẩy (`;`), cho biết biểu thức này đã kết thúc và biểu thức tiếp theo sẵn sàng bắt đầu. Hầu hết các dòng code Rust đều kết thúc bằng dấu chấm phẩy.

<a id="compiling-and-running-are-separate-steps"></a>

### Biên dịch và thực thi

Bạn vừa chạy một chương trình mới tạo, vậy hãy xem xét từng bước trong quá trình đó.

Trước khi chạy một chương trình Rust, bạn phải biên dịch nó bằng trình biên dịch Rust, bằng cách nhập lệnh `rustc` và truyền cho nó tên file mã nguồn, như sau:

```console
$ rustc main.rs
```

Nếu bạn có nền tảng C hoặc C++, bạn sẽ nhận thấy điều này tương tự với `gcc` hoặc `clang`. Sau khi biên dịch thành công, Rust xuất ra một file thực thi nhị phân (binary executable).

Trên Linux, macOS và PowerShell trên Windows, bạn có thể thấy file thực thi bằng cách nhập lệnh `ls` trong shell:

```console
$ ls
main  main.rs
```

Trên Linux và macOS, bạn sẽ thấy hai file. Với PowerShell trên Windows, bạn sẽ thấy ba file giống như khi dùng CMD. Với CMD trên Windows, bạn sẽ nhập như sau:

```cmd
> dir /B %= the /B option says to only show the file names =%
main.exe
main.pdb
main.rs
```

Kết quả này cho thấy file mã nguồn với phần mở rộng _.rs_, file thực thi (_main.exe_ trên Windows, nhưng là _main_ trên mọi nền tảng khác), và khi dùng Windows, một file chứa thông tin debug với phần mở rộng _.pdb_. Từ đây, bạn chạy file _main_ hoặc _main.exe_, như sau:

```console
$ ./main # or .\main on Windows
```

Nếu _main.rs_ của bạn là chương trình "Hello, world!", dòng này sẽ in `Hello, world!` ra terminal.

Nếu bạn quen thuộc hơn với một ngôn ngữ động như Ruby, Python hay JavaScript, có thể bạn chưa quen với việc biên dịch và chạy chương trình thành hai bước riêng biệt. Rust là ngôn ngữ _biên dịch trước_ (ahead-of-time compiled), nghĩa là bạn có thể biên dịch một chương trình và đưa file thực thi cho người khác, và họ có thể chạy nó ngay cả khi không cài Rust. Nếu bạn đưa cho ai đó một file _.rb_, _.py_ hay _.js_, họ cần cài sẵn một bản hiện thực của Ruby, Python hay JavaScript (tương ứng). Nhưng trong các ngôn ngữ đó, bạn chỉ cần một lệnh để biên dịch và chạy chương trình. Mọi thứ trong thiết kế ngôn ngữ đều là sự đánh đổi.

Chỉ biên dịch bằng `rustc` là ổn với các chương trình đơn giản, nhưng khi project của bạn lớn dần, bạn sẽ muốn quản lý mọi tùy chọn và giúp việc chia sẻ code trở nên dễ dàng. Tiếp theo, chúng tôi sẽ giới thiệu công cụ Cargo, công cụ sẽ giúp bạn viết các chương trình Rust thực tế.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch01-02-hello-world.html).*
