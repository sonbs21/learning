# Các khái niệm lập trình phổ biến

> Nguồn: <https://rust-book.cs.brown.edu/ch03-00-common-programming-concepts.html>

Chương này đề cập đến các khái niệm xuất hiện trong hầu hết mọi ngôn ngữ lập trình và cách chúng hoạt động trong Rust. Nhiều ngôn ngữ lập trình có rất nhiều điểm chung ở phần cốt lõi. Không khái niệm nào được trình bày trong chương này là độc nhất của Rust, nhưng chúng ta sẽ bàn về chúng trong bối cảnh của Rust và giải thích các quy ước xung quanh việc sử dụng chúng.

Cụ thể, bạn sẽ học về biến, các kiểu cơ bản, hàm, comment và luồng điều khiển (control flow). Những nền tảng này sẽ có mặt trong mọi chương trình Rust, và học chúng sớm sẽ cho bạn một nền móng vững chắc để bắt đầu.

> #### Từ khóa
>
> Ngôn ngữ Rust có một tập _từ khóa_ (keyword) được dành riêng cho ngôn ngữ sử dụng, giống như ở các ngôn ngữ khác. Hãy nhớ rằng bạn không thể dùng những từ này làm tên biến hay tên hàm. Hầu hết các từ khóa có ý nghĩa đặc biệt, và bạn sẽ dùng chúng để làm nhiều việc khác nhau trong chương trình Rust; một vài từ khóa hiện chưa gắn với chức năng nào nhưng được dành sẵn cho chức năng có thể được thêm vào Rust trong tương lai. Bạn có thể tìm danh sách từ khóa trong [Phụ lục A](../appendix/appendix-01-keywords.md).
