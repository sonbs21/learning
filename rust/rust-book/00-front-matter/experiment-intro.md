# Cuốn sách này có gì khác biệt?

> Nguồn: <https://rust-book.cs.brown.edu/experiment-intro.html>

![Logo Brown University](https://rust-book.cs.brown.edu/img/experiment/brown-logo.png)

Cuốn sách này là một bản fork mang tính thử nghiệm của [*The Rust Programming Language*](http://doc.rust-lang.org/book/) (TRPL), do các nhà nghiên cứu tại [Cognitive Engineering Lab](https://cel.cs.brown.edu/) thuộc Đại học Brown thực hiện. Nếu bạn tò mò, trang này giải thích những điểm khiến cuốn sách khác với bản TRPL gốc. Còn nếu bạn chỉ muốn bắt đầu học Rust ngay thì cứ bỏ qua trang này và quay lại sau.

## Các cơ chế tương tác

Cuốn sách này đưa vào một số cơ chế giúp bạn chủ động tương tác với Rust trong lúc học. Thứ nhất, bạn sẽ gặp những bài quiz giống như bài dưới đây. Hãy thử bằng cách nhấn "Start".

> *Ghi chú của người dịch: quiz là phần tương tác, không hiển thị được trong file Markdown. Hãy làm quiz trực tiếp trên [trang gốc](https://rust-book.cs.brown.edu/experiment-intro.html).*

Nếu trả lời sai một câu, bạn có thể chọn làm lại quiz hoặc xem đáp án đúng. Chúng tôi khuyến khích bạn làm lại cho đến khi đạt 100% — cứ thoải mái đọc lại nội dung trước khi làm lại. Lưu ý rằng một khi đã xem đáp án đúng, bạn sẽ không thể làm lại quiz nữa.

Thứ hai, bạn có thể chú thích (annotate) bất kỳ đoạn văn bản nào để ghi lại suy nghĩ của mình về nó. Sau khi bôi chọn một đoạn văn bản, hãy nhấn nút ✏️ và để lại bình luận (không bắt buộc).

👉 Hãy thử bôi đen đoạn văn bản này! 👈

> **Lưu ý:** phần bôi đen của bạn sẽ biến mất nếu chúng tôi thay đổi nội dung mà bạn đã bôi đen. Ngoài ra, các phần bôi đen được lưu dưới dạng cookie. Nếu bạn chặn cookie hoặc đổi trình duyệt thì bạn sẽ không thấy các phần bôi đen trước đó.

## Những thay đổi về nội dung

Nội dung của cuốn sách này phần lớn giống với TRPL, và chúng tôi đồng bộ hai cuốn sách vài tháng một lần. Khác biệt lớn nhất nằm ở chương [Tìm hiểu về Ownership](https://rust-book.cs.brown.edu/ch04-00-understanding-ownership.html). Cuốn sách này giải thích ownership bằng những ý tưởng và hình ảnh trực quan mà nghiên cứu của chúng tôi đã chứng minh là giúp bạn hiểu Rust tốt hơn so với cuốn sách gốc. Bạn sẽ thấy nhiều sơ đồ giống như sơ đồ dưới đây, trực quan hóa hành vi lúc biên dịch (compile-time) và lúc chạy (run-time) của Rust bằng [Aquascope](https://cognitive-engineering-lab.github.io/aquascope/):

```rust
fn main() {
    let mut s = String::from("Hello world");
    let hello = &s[0..5];
    s.push_str("!");
    drop(s);
}
```

> *Ghi chú của người dịch: trên trang gốc, đoạn code này được Aquascope vẽ thành sơ đồ stack/heap sau từng dòng. Markdown không hiển thị được sơ đồ đó, nên ở đây chỉ giữ lại code.*

Ngoài ownership, chúng tôi đã thực hiện một số chỉnh sửa nhỏ trong sách nhằm vào những hiểu lầm quan sát được từ các câu trả lời quiz. Nếu bạn phát hiện vấn đề trong một bài quiz hay bất kỳ phần nào khác của sách, bạn có thể tạo issue trên repository GitHub của chúng tôi: <https://github.com/cognitive-engineering-lab/rust-book>

_Bạn muốn tham gia các thử nghiệm khác về việc làm cho Rust dễ học và dễ dùng hơn? Hãy đăng ký tại đây:_ <https://forms.gle/U3jEUkb2fGXykp1DA>

## Các công bố khoa học

Cho đến nay, thử nghiệm này đã dẫn đến hai bài báo truy cập mở (open-access). Hãy xem nếu bạn quan tâm đến nghiên cứu học thuật đằng sau cuốn sách này:

* ["Profiling Programming Language Learning"](https://dl.acm.org/doi/10.1145/3649812) <br />
  [Will Crichton](https://willcrichton.net/) và [Shriram Krishnamurthi](https://cs.brown.edu/people/sk/). OOPSLA 2024. (Distinguished Paper.)

* ["A Grounded Conceptual Model for Ownership Types in Rust"](https://dl.acm.org/doi/10.1145/3622841) <br />
  [Will Crichton](https://willcrichton.net/), [Gavin Gray](https://gavinleroy.com/) và [Shriram Krishnamurthi](https://cs.brown.edu/people/sk/). OOPSLA 2023. (SIGPLAN Research Highlight và Communications of the ACM Research Highlight.)

## Lời cảm ơn

Công trình này được tài trợ một phần bởi DARPA theo Thỏa thuận số HR00112420354, một phần bởi NSF theo Giải thưởng số CCF-2227863, và một phần bởi Amazon Web Services. Mọi quan điểm, phát hiện, kết luận hay khuyến nghị trình bày trong tài liệu này là của các tác giả và không phản ánh quan điểm của các nhà tài trợ. Chúng tôi xin cảm ơn Carol Nichols và Rust Foundation đã giúp quảng bá thử nghiệm này. TRPL là thành quả lao động của rất nhiều người từ trước khi chúng tôi bắt đầu thử nghiệm này.
