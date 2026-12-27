# Giới thiệu

> Nguồn: <https://rust-book.cs.brown.edu/ch00-00-introduction.html>

> Lưu ý: Phiên bản này của cuốn sách giống với [The Rust Programming Language](https://nostarch.com/rust-programming-language-3rd-edition) bản in và ebook của [No Starch Press](https://nostarch.com/).

Chào mừng bạn đến với _The Rust Programming Language_, một cuốn sách nhập môn về Rust. Ngôn ngữ lập trình Rust giúp bạn viết phần mềm nhanh hơn và đáng tin cậy hơn. Trong thiết kế ngôn ngữ lập trình, sự tiện dụng ở mức cao (high-level ergonomics) và khả năng kiểm soát ở mức thấp (low-level control) thường mâu thuẫn với nhau; Rust thách thức mâu thuẫn đó. Bằng cách cân bằng giữa năng lực kỹ thuật mạnh mẽ và trải nghiệm lập trình tuyệt vời, Rust cho bạn lựa chọn kiểm soát các chi tiết cấp thấp (như việc sử dụng bộ nhớ) mà không gặp tất cả những rắc rối vốn thường đi kèm với sự kiểm soát đó.

## Rust dành cho ai

Rust lý tưởng cho nhiều người vì nhiều lý do khác nhau. Hãy cùng xem một vài nhóm quan trọng nhất.

### Các nhóm lập trình viên

Rust đang chứng tỏ là một công cụ hiệu quả cho sự cộng tác trong các nhóm lập trình viên lớn với trình độ kiến thức lập trình hệ thống khác nhau. Code cấp thấp dễ mắc nhiều loại bug tinh vi, mà trong hầu hết các ngôn ngữ khác chỉ có thể phát hiện qua việc kiểm thử kỹ lưỡng và review code cẩn thận bởi các lập trình viên có kinh nghiệm. Trong Rust, trình biên dịch đóng vai trò người gác cổng: nó từ chối biên dịch code có những bug khó nắm bắt này, kể cả bug về concurrency (đồng thời). Bằng cách làm việc cùng trình biên dịch, cả nhóm có thể dành thời gian tập trung vào logic của chương trình thay vì đi săn bug.

Rust cũng mang đến các công cụ lập trình hiện đại cho thế giới lập trình hệ thống:

- Cargo, trình quản lý dependency và công cụ build đi kèm, giúp việc thêm, biên dịch và quản lý dependency trở nên dễ dàng và nhất quán trong toàn bộ hệ sinh thái Rust.
- Công cụ định dạng `rustfmt` đảm bảo phong cách viết code nhất quán giữa các lập trình viên.
- Rust Language Server cung cấp khả năng tích hợp với môi trường phát triển tích hợp (IDE) để gợi ý code và hiển thị thông báo lỗi ngay trong code.

Bằng cách sử dụng những công cụ này và các công cụ khác trong hệ sinh thái Rust, lập trình viên có thể làm việc hiệu quả khi viết code cấp hệ thống.

### Sinh viên

Rust dành cho sinh viên và những ai quan tâm đến việc học các khái niệm về hệ thống. Nhờ Rust, nhiều người đã học được các chủ đề như phát triển hệ điều hành. Cộng đồng rất cởi mở và sẵn lòng trả lời câu hỏi của sinh viên. Thông qua những nỗ lực như cuốn sách này, các nhóm phát triển Rust muốn làm cho các khái niệm hệ thống dễ tiếp cận hơn với nhiều người hơn, đặc biệt là những người mới học lập trình.

### Các công ty

Hàng trăm công ty, lớn có nhỏ có, sử dụng Rust trong môi trường production cho nhiều loại công việc, bao gồm công cụ dòng lệnh, web service, công cụ DevOps, thiết bị nhúng, phân tích và chuyển mã âm thanh/video, tiền mã hóa, tin sinh học, công cụ tìm kiếm, ứng dụng Internet of Things, machine learning, và thậm chí cả những phần lớn của trình duyệt web Firefox.

### Các lập trình viên mã nguồn mở

Rust dành cho những người muốn xây dựng ngôn ngữ lập trình Rust, cộng đồng, công cụ lập trình và thư viện. Chúng tôi rất mong bạn đóng góp cho ngôn ngữ Rust.

### Những người coi trọng tốc độ và sự ổn định

Rust dành cho những người khao khát tốc độ và sự ổn định trong một ngôn ngữ. Nói đến tốc độ, chúng tôi muốn nói đến cả việc code Rust chạy nhanh như thế nào lẫn việc Rust cho phép bạn viết chương trình nhanh như thế nào. Các bước kiểm tra của trình biên dịch Rust đảm bảo sự ổn định khi bạn thêm tính năng và refactor. Điều này trái ngược với code legacy mong manh trong những ngôn ngữ không có các bước kiểm tra như vậy, thứ mà lập trình viên thường ngại sửa. Bằng cách hướng tới các zero-cost abstraction (trừu tượng không tốn chi phí) — những tính năng cấp cao được biên dịch thành code cấp thấp nhanh ngang với code viết tay — Rust cố gắng làm cho code an toàn cũng là code nhanh.

Ngôn ngữ Rust cũng mong muốn hỗ trợ nhiều người dùng khác nữa; những nhóm được nhắc đến ở đây chỉ là một vài bên liên quan lớn nhất. Nhìn chung, tham vọng lớn nhất của Rust là xóa bỏ những sự đánh đổi mà lập trình viên đã chấp nhận suốt hàng thập kỷ, bằng cách mang lại sự an toàn _và_ năng suất, tốc độ _và_ sự tiện dụng. Hãy thử Rust và xem những lựa chọn của nó có phù hợp với bạn không.

## Cuốn sách này dành cho ai

Cuốn sách này giả định rằng bạn đã từng viết code bằng một ngôn ngữ lập trình khác, nhưng không giả định đó là ngôn ngữ nào. Chúng tôi đã cố gắng làm cho nội dung dễ tiếp cận rộng rãi với những người đến từ nhiều nền tảng lập trình khác nhau. Chúng tôi không dành nhiều thời gian nói về lập trình _là gì_ hay cách tư duy về nó. Nếu bạn hoàn toàn mới với lập trình, bạn nên đọc một cuốn sách chuyên giới thiệu nhập môn lập trình.

## Cách sử dụng cuốn sách này

Nhìn chung, cuốn sách này giả định rằng bạn đọc nó theo thứ tự từ đầu đến cuối. Các chương sau xây dựng dựa trên các khái niệm ở các chương trước, và các chương trước có thể không đi sâu vào chi tiết của một chủ đề nào đó mà sẽ quay lại chủ đề đó ở một chương sau.

Bạn sẽ thấy hai loại chương trong cuốn sách này: chương khái niệm và chương dự án. Trong các chương khái niệm, bạn sẽ học về một khía cạnh của Rust. Trong các chương dự án, chúng ta sẽ cùng nhau xây dựng các chương trình nhỏ, áp dụng những gì bạn đã học được đến thời điểm đó. Chương 2, Chương 12 và Chương 21 là các chương dự án; các chương còn lại là chương khái niệm.

**Chương 1** giải thích cách cài đặt Rust, cách viết chương trình "Hello, world!" và cách sử dụng Cargo, trình quản lý package và công cụ build của Rust. **Chương 2** là phần giới thiệu thực hành về việc viết một chương trình bằng Rust, trong đó bạn sẽ xây dựng một trò chơi đoán số. Ở đây chúng ta đề cập đến các khái niệm ở mức tổng quan, và các chương sau sẽ cung cấp thêm chi tiết. Nếu bạn muốn bắt tay vào làm ngay, Chương 2 là nơi dành cho bạn. Nếu bạn là người học đặc biệt tỉ mỉ, thích nắm mọi chi tiết trước khi chuyển sang phần tiếp theo, bạn có thể bỏ qua Chương 2 và đi thẳng tới **Chương 3**, chương đề cập đến các tính năng của Rust tương tự như ở các ngôn ngữ lập trình khác; sau đó, bạn có thể quay lại Chương 2 khi muốn làm một dự án áp dụng những chi tiết đã học.

Trong **Chương 4**, bạn sẽ học về hệ thống ownership của Rust. **Chương 5** bàn về struct và method. **Chương 6** đề cập đến enum, biểu thức `match`, cùng các cấu trúc điều khiển luồng `if let` và `let...else`. Bạn sẽ dùng struct và enum để tạo các kiểu dữ liệu tùy chỉnh.

Trong **Chương 7**, bạn sẽ học về hệ thống module của Rust và các quy tắc về quyền riêng tư (privacy) để tổ chức code cũng như giao diện lập trình ứng dụng (API) công khai của bạn. **Chương 8** bàn về một số cấu trúc dữ liệu collection phổ biến mà thư viện chuẩn cung cấp: vector, string và hash map. **Chương 9** khám phá triết lý và kỹ thuật xử lý lỗi của Rust.

**Chương 10** đi sâu vào generic, trait và lifetime, những thứ cho bạn khả năng định nghĩa code áp dụng được cho nhiều kiểu. **Chương 11** nói hoàn toàn về kiểm thử, việc vẫn cần thiết dù Rust có những đảm bảo an toàn, để chắc chắn logic chương trình của bạn đúng. Trong **Chương 12**, chúng ta sẽ tự hiện thực một phần chức năng của công cụ dòng lệnh `grep`, công cụ tìm kiếm văn bản trong file. Để làm việc này, chúng ta sẽ sử dụng nhiều khái niệm đã bàn ở các chương trước.

**Chương 13** khám phá closure và iterator: những tính năng của Rust đến từ các ngôn ngữ lập trình hàm. Trong **Chương 14**, chúng ta sẽ xem xét Cargo sâu hơn và nói về các phương pháp tốt nhất để chia sẻ thư viện của bạn với người khác. **Chương 15** bàn về các smart pointer mà thư viện chuẩn cung cấp và các trait cho phép chúng hoạt động.

Trong **Chương 16**, chúng ta sẽ đi qua các mô hình lập trình đồng thời khác nhau và nói về cách Rust giúp bạn lập trình đa luồng một cách không sợ hãi. Trong **Chương 17**, chúng ta mở rộng điều đó bằng cách khám phá cú pháp async và await của Rust, cùng với task, future và stream, và mô hình đồng thời gọn nhẹ mà chúng mang lại.

**Chương 18** xem xét các idiom của Rust so với các nguyên lý lập trình hướng đối tượng mà có thể bạn đã quen thuộc. **Chương 19** là tài liệu tham khảo về pattern và pattern matching, những cách mạnh mẽ để diễn đạt ý tưởng trong toàn bộ chương trình Rust. **Chương 20** là một tập hợp đủ loại chủ đề nâng cao đáng quan tâm, bao gồm unsafe Rust, macro, và thêm về lifetime, trait, kiểu, hàm và closure.

Trong **Chương 21**, chúng ta sẽ hoàn thành một dự án, trong đó chúng ta hiện thực một web server đa luồng cấp thấp!

Cuối cùng, một số phụ lục chứa thông tin hữu ích về ngôn ngữ dưới dạng giống tài liệu tham khảo hơn. **Phụ lục A** đề cập đến các từ khóa của Rust, **Phụ lục B** đề cập đến các toán tử và ký hiệu của Rust, **Phụ lục C** đề cập đến các trait có thể derive do thư viện chuẩn cung cấp, **Phụ lục D** đề cập đến một số công cụ phát triển hữu ích, và **Phụ lục E** giải thích về các edition của Rust. Trong **Phụ lục F**, bạn có thể tìm các bản dịch của cuốn sách, và trong **Phụ lục G** chúng ta sẽ nói về cách Rust được tạo ra và nightly Rust là gì.

Không có cách đọc nào là sai với cuốn sách này: Nếu bạn muốn đọc nhảy cóc, cứ làm đi! Có thể bạn sẽ phải quay lại các chương trước nếu thấy bối rối. Nhưng hãy làm bất cứ cách nào phù hợp với bạn.

<span id="ferris"></span>

Một phần quan trọng của quá trình học Rust là học cách đọc các thông báo lỗi mà trình biên dịch hiển thị: Chúng sẽ dẫn bạn tới code chạy được. Vì vậy, chúng tôi sẽ đưa ra nhiều ví dụ không biên dịch được, kèm theo thông báo lỗi mà trình biên dịch sẽ hiển thị trong từng trường hợp. Hãy biết rằng nếu bạn nhập và chạy một ví dụ bất kỳ, nó có thể không biên dịch được! Hãy đọc phần văn bản xung quanh để biết ví dụ bạn đang thử chạy có cố ý gây lỗi hay không. Trong hầu hết các trường hợp, chúng tôi sẽ dẫn bạn tới phiên bản đúng của bất kỳ đoạn code nào không biên dịch được. Ferris cũng sẽ giúp bạn phân biệt code không được dự định là sẽ chạy được:

| Ferris | Ý nghĩa |
| ------ | ------- |
| <img src="https://rust-book.cs.brown.edu/img/ferris/does_not_compile.svg" width="80" alt="Ferris với dấu chấm hỏi"/> | Code này không biên dịch được! |
| <img src="https://rust-book.cs.brown.edu/img/ferris/panics.svg" width="80" alt="Ferris giơ hai tay lên"/> | Code này bị panic! |
| <img src="https://rust-book.cs.brown.edu/img/ferris/not_desired_behavior.svg" width="80" alt="Ferris giơ một càng lên, nhún vai"/> | Code này không cho ra hành vi mong muốn. |

Trong hầu hết các trường hợp, chúng tôi sẽ dẫn bạn tới phiên bản đúng của bất kỳ đoạn code nào không biên dịch được.

## Mã nguồn

Các file nguồn dùng để tạo ra cuốn sách này có thể được tìm thấy trên [GitHub](https://github.com/rust-lang/book/tree/main/src).
