# How Lambda handles errors and retries with asynchronous invocation

> Nguồn: **AWS Lambda Developer Guide — How Lambda handles errors and retries with asynchronous invocation**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-async-error-handling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda quản lý queue event bất đồng bộ của function và cố retry khi có lỗi. Nếu function trả về lỗi, mặc định Lambda cố chạy nó thêm hai lần nữa, chờ một phút giữa hai lần thử đầu tiên, và hai phút giữa lần thử thứ hai và thứ ba. Lỗi của Event Function gồm lỗi do code của function trả về và lỗi do runtime của function trả về, chẳng hạn timeout.

Nếu Event Function không có đủ concurrency để xử lý mọi event, các request thêm vào sẽ bị throttle. Với lỗi throttling (429) và lỗi hệ thống (500-series), Lambda trả event về queue và mặc định cố chạy lại function trong tối đa 6 giờ. Khoảng cách giữa các lần retry tăng theo cấp số nhân, từ 1 giây sau lần thử đầu tiên tới tối đa 5 phút. Nếu queue chứa nhiều entry, Lambda tăng khoảng cách retry và giảm tốc độ đọc event từ queue.

Kể cả khi Event Function không trả về lỗi, nó vẫn có thể nhận cùng một event từ Lambda nhiều lần, vì bản thân queue là eventually consistent. Nếu function không theo kịp lượng event đến, event cũng có thể bị xóa khỏi queue mà không được gửi tới function. Hãy bảo đảm code của function xử lý ổn thỏa các event trùng lặp, và bạn có đủ concurrency để xử lý mọi invocation.

Khi queue rất dài, event mới có thể hết hạn trước khi Lambda kịp gửi chúng tới Event Function. Khi một event hết hạn hoặc thất bại ở mọi lần xử lý, Lambda loại bỏ nó. Bạn có thể [cấu hình xử lý lỗi](03-08-02-02-invocation-async-configuring.md) cho Event Function để giảm số lần Lambda retry, hoặc để loại bỏ sớm hơn các event chưa xử lý. Để giữ lại event bị loại bỏ, [cấu hình dead-letter queue](03-08-02-03-invocation-async-retain-records.md) cho function. Để giữ lại record của các invocation thất bại (như timeout hoặc lỗi runtime), [tạo on-failure destination](03-08-02-03-invocation-async-retain-records.md).

**💡 Giải thích thêm**

| | Function trả về lỗi | Throttling (429) hoặc lỗi hệ thống (500-series) |
| --- | --- | --- |
| Giới hạn mặc định | Thêm 2 lần thử | Tối đa 6 giờ |
| Khoảng chờ | 1 phút, rồi 2 phút | Từ 1 giây, tăng theo cấp số nhân tới tối đa 5 phút |
| Hết giới hạn | Lambda loại bỏ event | Lambda loại bỏ event |
