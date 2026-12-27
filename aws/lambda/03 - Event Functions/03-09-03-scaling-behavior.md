# Event Function scaling behavior

> Nguồn: **AWS Lambda Developer Guide — Event Function scaling behavior**
> <https://docs.aws.amazon.com/lambda/latest/dg/scaling-behavior.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Concurrency scaling rate](#1-concurrency-scaling-rate)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi Event Function nhận thêm request, Lambda tự động tăng số execution environment để xử lý các request này cho tới khi account đạt concurrency quota. Tuy nhiên, để tránh scale quá mức khi traffic tăng vọt đột ngột, Lambda giới hạn tốc độ scale của function. **Concurrency scaling rate** này là tốc độ tối đa mà các Event Function trong account có thể scale khi request tăng. (Tức là Lambda tạo được execution environment mới nhanh tới đâu.) Concurrency scaling rate khác với giới hạn concurrency cấp account, vốn là tổng lượng concurrency có sẵn cho các Event Function.

## 1. Concurrency scaling rate

**📘 Theo docs AWS**

**Trong mỗi AWS Region, và với mỗi Event Function, concurrency scaling rate của bạn là 1.000 instance execution environment mỗi 10 giây (hoặc 10.000 request mỗi giây mỗi 10 giây).** Nói cách khác, cứ mỗi 10 giây, Lambda có thể cấp thêm tối đa 1.000 instance execution environment, hoặc đáp ứng thêm 10.000 request mỗi giây, cho từng function của bạn.

Thường thì bạn không cần lo về giới hạn này. Tốc độ scale của Lambda đủ cho hầu hết use case.

Điều quan trọng là concurrency scaling rate là giới hạn ở cấp function. Nghĩa là mỗi Event Function trong account scale độc lập với các Event Function khác.

> **Lưu ý**
>
> Trong thực tế, Lambda cố gắng hết mức để nạp lại concurrency scaling rate liên tục theo thời gian, thay vì nạp một lần 1.000 đơn vị mỗi 10 giây.

Lambda không cộng dồn phần concurrency scaling rate chưa dùng. Nghĩa là tại bất kỳ thời điểm nào, tốc độ scale của bạn luôn tối đa là 1.000 đơn vị concurrency. Ví dụ, nếu bạn không dùng đơn vị nào trong 1.000 đơn vị concurrency có sẵn trong một khoảng 10 giây, bạn sẽ không được cộng thêm 1.000 đơn vị trong khoảng 10 giây tiếp theo. Concurrency scaling rate của bạn vẫn là 1.000 trong khoảng 10 giây tiếp theo.

Chừng nào Event Function còn tiếp tục nhận số request tăng dần, Lambda còn scale ở tốc độ nhanh nhất có thể cho bạn, tới mức giới hạn concurrency của account. Bạn có thể giới hạn lượng concurrency mà từng Event Function dùng được bằng cách [cấu hình reserved concurrency](03-09-01-configuration-concurrency.md). Nếu request đến nhanh hơn tốc độ scale của Event Function, hoặc nếu Event Function đang ở mức concurrency tối đa, các request thêm vào thất bại với lỗi throttling (status code 429).

**💡 Giải thích thêm**

Lỗi 429 có thể đến từ hai nguyên nhân khác nhau:

| Nguyên nhân | Ý nghĩa |
| --- | --- |
| Chạm mức concurrency tối đa | Hết chỗ: account hoặc reserved concurrency đã đầy |
| Vượt concurrency scaling rate | Còn chỗ, nhưng request tăng nhanh hơn 1.000 environment mỗi 10 giây |
