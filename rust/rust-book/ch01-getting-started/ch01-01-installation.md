## Cài đặt

> Nguồn: <https://rust-book.cs.brown.edu/ch01-01-installation.html>

Bước đầu tiên là cài đặt Rust. Chúng ta sẽ tải Rust thông qua `rustup`, một công cụ dòng lệnh để quản lý các phiên bản Rust và các công cụ liên quan. Bạn sẽ cần kết nối internet để tải về.

> Lưu ý: Nếu vì lý do nào đó bạn không muốn dùng `rustup`, hãy xem [trang Các phương pháp cài đặt Rust khác](https://forge.rust-lang.org/infra/other-installation-methods.html) để có thêm lựa chọn.

Các bước sau đây cài đặt phiên bản stable mới nhất của trình biên dịch Rust. Các đảm bảo về tính ổn định của Rust đảm bảo rằng mọi ví dụ trong sách biên dịch được thì sẽ tiếp tục biên dịch được với các phiên bản Rust mới hơn. Output có thể hơi khác nhau giữa các phiên bản vì Rust thường cải thiện các thông báo lỗi và cảnh báo. Nói cách khác, bất kỳ phiên bản Rust stable mới hơn nào bạn cài bằng các bước này đều sẽ hoạt động như mong đợi với nội dung của cuốn sách.

> ### Ký hiệu dòng lệnh
>
> Trong chương này và xuyên suốt cuốn sách, chúng tôi sẽ đưa ra một số lệnh dùng trong terminal. Các dòng bạn cần nhập vào terminal đều bắt đầu bằng `$`. Bạn không cần gõ ký tự `$`; đó là dấu nhắc dòng lệnh, được hiển thị để đánh dấu điểm bắt đầu của mỗi lệnh. Các dòng không bắt đầu bằng `$` thường hiển thị output của lệnh trước đó. Ngoài ra, các ví dụ dành riêng cho PowerShell sẽ dùng `>` thay vì `$`.

### Cài đặt `rustup` trên Linux hoặc macOS

Nếu bạn dùng Linux hoặc macOS, hãy mở terminal và nhập lệnh sau:

```console
$ curl --proto '=https' --tlsv1.2 https://sh.rustup.rs -sSf | sh
```

Lệnh này tải về một script và bắt đầu cài đặt công cụ `rustup`, công cụ sẽ cài phiên bản stable mới nhất của Rust. Bạn có thể được yêu cầu nhập mật khẩu. Nếu cài đặt thành công, dòng sau sẽ xuất hiện:

```text
Rust is installed now. Great!
```

Bạn cũng sẽ cần một _linker_, là chương trình mà Rust dùng để ghép các output đã biên dịch thành một file. Nhiều khả năng bạn đã có sẵn một linker. Nếu gặp lỗi linker, bạn nên cài một trình biên dịch C, thường đã bao gồm linker. Trình biên dịch C cũng hữu ích vì một số package Rust phổ biến phụ thuộc vào code C và sẽ cần trình biên dịch C.

Trên macOS, bạn có thể có trình biên dịch C bằng cách chạy:

```console
$ xcode-select --install
```

Người dùng Linux thường nên cài GCC hoặc Clang, theo tài liệu của bản phân phối mình dùng. Ví dụ, nếu bạn dùng Ubuntu, bạn có thể cài package `build-essential`.

### Cài đặt `rustup` trên Windows

Trên Windows, hãy truy cập [https://www.rust-lang.org/tools/install](https://www.rust-lang.org/tools/install) và làm theo hướng dẫn để cài Rust. Ở một thời điểm trong quá trình cài đặt, bạn sẽ được yêu cầu cài Visual Studio. Nó cung cấp linker và các thư viện native cần thiết để biên dịch chương trình. Nếu cần thêm trợ giúp ở bước này, hãy xem [https://rust-lang.github.io/rustup/installation/windows-msvc.html](https://rust-lang.github.io/rustup/installation/windows-msvc.html).

Phần còn lại của cuốn sách dùng các lệnh chạy được trên cả _cmd.exe_ lẫn PowerShell. Nếu có khác biệt cụ thể, chúng tôi sẽ giải thích nên dùng cái nào.

### Khắc phục sự cố

Để kiểm tra xem bạn đã cài Rust đúng chưa, hãy mở một shell và nhập dòng này:

```console
$ rustc --version
```

Bạn sẽ thấy số phiên bản, commit hash và ngày commit của phiên bản stable mới nhất đã được phát hành, theo định dạng sau:

```text
rustc x.y.z (abcabcabc yyyy-mm-dd)
```

Nếu thấy thông tin này, bạn đã cài Rust thành công! Nếu không thấy, hãy kiểm tra xem Rust có nằm trong biến hệ thống `PATH` của bạn hay không như sau.

Trên Windows CMD, dùng:

```console
> echo %PATH%
```

Trên PowerShell, dùng:

```powershell
> echo $env:Path
```

Trên Linux và macOS, dùng:

```console
$ echo $PATH
```

Nếu mọi thứ đều đúng mà Rust vẫn không hoạt động, có nhiều nơi bạn có thể tìm trợ giúp. Hãy tìm cách liên lạc với các Rustacean khác (biệt danh vui mà chúng tôi tự gọi mình) trên [trang cộng đồng](https://www.rust-lang.org/community).

### Cập nhật và gỡ cài đặt

Khi đã cài Rust qua `rustup`, việc cập nhật lên phiên bản mới phát hành rất dễ dàng. Từ shell, hãy chạy script cập nhật sau:

```console
$ rustup update
```

Để gỡ cài đặt Rust và `rustup`, hãy chạy script gỡ cài đặt sau từ shell:

```console
$ rustup self uninstall
```

<a id="local-documentation"></a>

### Đọc tài liệu cục bộ

Bản cài đặt Rust cũng bao gồm một bản sao tài liệu cục bộ để bạn có thể đọc offline. Chạy `rustup doc` để mở tài liệu cục bộ trong trình duyệt.

Bất cứ khi nào thư viện chuẩn cung cấp một kiểu hay hàm mà bạn không chắc nó làm gì hoặc dùng thế nào, hãy dùng tài liệu giao diện lập trình ứng dụng (API) để tìm hiểu!

<a id="text-editors-and-integrated-development-environments"></a>

### Sử dụng trình soạn thảo văn bản và IDE

Cuốn sách này không giả định bạn dùng công cụ nào để viết code Rust. Hầu như trình soạn thảo văn bản nào cũng làm được việc này! Tuy nhiên, nhiều trình soạn thảo văn bản và môi trường phát triển tích hợp (IDE) có hỗ trợ sẵn cho Rust. Bạn luôn có thể tìm danh sách khá cập nhật về nhiều trình soạn thảo và IDE trên [trang công cụ](https://www.rust-lang.org/tools) của website Rust.

### Làm việc offline với cuốn sách này

Trong một số ví dụ, chúng ta sẽ dùng các package Rust ngoài thư viện chuẩn. Để làm các ví dụ đó, bạn cần có kết nối internet hoặc đã tải trước các dependency này. Để tải trước các dependency, bạn có thể chạy các lệnh sau. (Chúng tôi sẽ giải thích chi tiết `cargo` là gì và từng lệnh này làm gì ở phần sau.)

```console
$ cargo new get-dependencies
$ cd get-dependencies
$ cargo add rand@0.8.5 trpl@0.2.0
```

Lệnh này sẽ lưu cache các package đã tải về để bạn không cần tải lại sau này. Sau khi đã chạy lệnh này, bạn không cần giữ thư mục `get-dependencies` nữa. Nếu đã chạy lệnh này, bạn có thể dùng cờ `--offline` với mọi lệnh `cargo` trong phần còn lại của cuốn sách để dùng các phiên bản đã cache thay vì cố truy cập mạng.

> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/ch01-01-installation.html).*
