<a id="comments"></a>

## Comment

> Nguồn: <https://rust-book.cs.brown.edu/ch03-04-comments.html>

Mọi lập trình viên đều cố gắng làm cho code của mình dễ hiểu, nhưng đôi khi cần thêm lời giải thích. Trong những trường hợp đó, lập trình viên để lại _comment_ (chú thích) trong mã nguồn; trình biên dịch sẽ bỏ qua chúng, nhưng người đọc mã nguồn có thể thấy chúng hữu ích.

Đây là một comment đơn giản:

```rust
// hello, world
```

Trong Rust, phong cách comment chuẩn mực bắt đầu comment bằng hai dấu gạch chéo, và comment kéo dài đến cuối dòng. Với các comment dài hơn một dòng, bạn cần thêm `//` ở mỗi dòng, như sau:

```rust
// So we're doing something complicated here, long enough that we need
// multiple lines of comments to do it! Whew! Hopefully, this comment will
// explain what's going on.
```

Hoặc bạn có thể dùng cú pháp comment nhiều dòng với `/*` và `*/`:

```rust
/* So we’re doing something complicated here, long enough that we need
   multiple lines of comments to do it! Whew! Hopefully, this comment will
   explain what’s going on. */
```

Comment cũng có thể được đặt ở cuối các dòng chứa code:

*Tên file: src/main.rs*

```rust
fn main() {
    let lucky_number = 7; // I'm feeling lucky today
}
```

Nhưng bạn sẽ thường thấy chúng được dùng theo dạng này hơn, với comment nằm trên một dòng riêng phía trên đoạn code mà nó chú thích:

*Tên file: src/main.rs*

```rust
fn main() {
    // I'm feeling lucky today
    let lucky_number = 7;
}
```

Rust còn có một loại comment khác, documentation comment (comment tài liệu), mà chúng ta sẽ bàn ở mục ["Xuất bản crate lên Crates.io"](../ch14-more-about-cargo/ch14-02-publishing-to-crates-io.md) trong Chương 14.
