# Create Auto Scaling groups from the command line using AWS CloudShell

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create Auto Scaling groups from the command line using AWS CloudShell**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-auto-scaling-groups-with-cloudshell.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *AWS CloudShell*, *AWS CLI*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ở các [AWS Region được hỗ trợ](https://docs.aws.amazon.com/cloudshell/latest/userguide/supported-aws-regions.html), bạn có thể chạy lệnh AWS CLI bằng AWS CloudShell – một shell chạy trên trình duyệt, đã được xác thực sẵn, khởi chạy trực tiếp từ AWS Management Console. Bạn có thể chạy lệnh AWS CLI đối với các service bằng shell bạn ưa thích (Bash, PowerShell hoặc Z shell).

Bạn có thể khởi chạy AWS CloudShell từ AWS Management Console bằng một trong hai cách sau:
- Chọn biểu tượng AWS CloudShell trên navigation bar của console. Nó nằm bên phải ô tìm kiếm.
- Dùng ô tìm kiếm trên navigation bar của console để tìm **CloudShell**, rồi chọn tùy chọn **CloudShell**.

Khi AWS CloudShell khởi chạy trong một cửa sổ trình duyệt mới lần đầu tiên, một welcome panel hiển thị và liệt kê các tính năng chính. Sau khi bạn đóng panel này, các cập nhật trạng thái được hiển thị trong lúc shell cấu hình và chuyển tiếp thông tin xác thực (credentials) console của bạn. Khi command prompt hiển thị, shell đã sẵn sàng để tương tác.

Để biết thêm thông tin về service này, xem [AWS CloudShell User Guide](https://docs.aws.amazon.com/cloudshell/latest/userguide/welcome.html).

**💡 Giải thích thêm**

| Câu hỏi | Theo trang này |
|---|---|
| CloudShell là gì? | Shell chạy trên trình duyệt, mở từ console, đã xác thực sẵn bằng credentials của console |
| Shell nào? | Bash, PowerShell hoặc Z shell |
| Mở bằng cách nào? | Biểu tượng CloudShell bên phải ô tìm kiếm, hoặc tìm "CloudShell" trong ô tìm kiếm |
| Khi nào dùng được? | Khi command prompt hiện ra (sau welcome panel ở lần đầu và các cập nhật trạng thái) |
| Giới hạn | Chỉ ở các Region được hỗ trợ |
