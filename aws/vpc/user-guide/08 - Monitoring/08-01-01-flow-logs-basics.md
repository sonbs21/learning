# Flow logs basics

> Nguồn: **Amazon VPC User Guide — Flow logs basics**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo flow log cho một VPC, một subnet hoặc một network interface. Nếu bạn tạo flow log cho một subnet hoặc VPC, mọi network interface trong subnet hoặc VPC đó đều được giám sát.

Dữ liệu flow log của một network interface được giám sát được ghi thành các *flow log record*, là các log event gồm những field mô tả luồng traffic. Để biết thêm thông tin, xem [Flow log records](08-01-02-flow-log-records.md).

Để tạo flow log, bạn chỉ định:

- Tài nguyên cần tạo flow log
- Loại traffic cần ghi (traffic được chấp nhận, traffic bị từ chối hoặc toàn bộ traffic)
- Các đích bạn muốn publish dữ liệu flow log tới

Trong ví dụ sau, bạn tạo một flow log ghi lại traffic được chấp nhận của network interface thuộc một trong các EC2 instance trong private subnet, và publish các flow log record tới một Amazon S3 bucket.

![Flow log cho một instance.](https://docs.aws.amazon.com/vpc/latest/userguide/images/flow-logs-diagram-s3.png)

Trong ví dụ sau, một flow log ghi lại toàn bộ traffic của một subnet và publish các flow log record tới Amazon CloudWatch Logs. Flow log ghi lại traffic của mọi network interface trong subnet.

![Flow log cho một subnet.](https://docs.aws.amazon.com/vpc/latest/userguide/images/flow-logs-diagram-cw.png)

Sau khi bạn tạo flow log, có thể mất vài phút để bắt đầu thu thập và publish dữ liệu tới các đích đã chọn. Flow log không ghi log stream theo thời gian thực cho các network interface. Để biết thêm thông tin, xem [2. Create a flow log](08-01-05-working-with-flow-logs.md#create-flow-log).

Nếu bạn khởi chạy một instance vào subnet sau khi đã tạo flow log cho subnet hoặc VPC, AWS tạo một log stream (với CloudWatch Logs) hoặc log file object (với Amazon S3) cho network interface mới. Log stream hoặc file object được tạo ngay khi có network traffic trên interface.

Bạn có thể tạo flow log cho các network interface do dịch vụ AWS khác tạo, chẳng hạn:

- Elastic Load Balancing
- Amazon RDS
- Amazon ElastiCache
- Amazon Redshift
- Amazon WorkSpaces
- NAT gateway
- Transit gateway
- AWS Cloud WAN

Bất kể loại network interface nào, bạn phải dùng Amazon EC2 console hoặc Amazon EC2 API để tạo flow log cho một network interface.

Bạn có thể áp dụng tag cho flow log. Mỗi tag gồm một key và một value tùy chọn, cả hai do bạn định nghĩa. Tag giúp bạn sắp xếp các flow log, ví dụ theo mục đích hoặc chủ sở hữu.

Nếu không còn cần một flow log, bạn có thể xóa nó. Xóa flow log sẽ tắt dịch vụ flow log cho tài nguyên, nên không có flow log record mới nào được tạo hoặc publish. Xóa flow log không xóa dữ liệu flow log đang có. Sau khi xóa flow log, bạn có thể xóa dữ liệu flow log trực tiếp ở đích khi không còn dùng tới. Để biết thêm thông tin, xem [4. Delete a flow log](08-01-05-working-with-flow-logs.md#delete-flow-log).
