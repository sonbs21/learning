# View flow log records with Amazon S3

> Nguồn: **Amazon VPC User Guide — View flow log records with Amazon S3**
> <https://docs.aws.amazon.com/vpc/latest/userguide/view-flow-log-records-s3.html>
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

Bạn có thể xem các flow log record bằng Amazon S3 console. Sau khi tạo flow log, có thể mất vài phút để nó hiển thị trong console.

Các log file được nén. Nếu bạn mở log file bằng Amazon S3 console, chúng được giải nén và các flow log record được hiển thị. Nếu tải file về, bạn phải giải nén để xem các flow log record.

**Xem các flow log record đã publish tới Amazon S3**

1. Mở Amazon S3 console tại [https://console.aws.amazon.com/s3/](https://console.aws.amazon.com/s3/).
1. Chọn tên của bucket để mở trang chi tiết của nó.
1. Đi tới thư mục chứa log file. Ví dụ, *prefix*/AWSLogs/*account_id*/vpcflowlogs/*region*/*year*/*month*/*day*/.
1. Tích checkbox bên cạnh tên file, rồi chọn **Download**.

Bạn cũng có thể truy vấn các flow log record trong log file bằng Amazon Athena. Amazon Athena là dịch vụ truy vấn tương tác giúp phân tích dữ liệu trong Amazon S3 dễ hơn bằng SQL tiêu chuẩn. Để biết thêm thông tin, xem [Querying Amazon VPC Flow Logs](https://docs.aws.amazon.com/athena/latest/ug/vpc-flow-logs.html) trong *Amazon Athena User Guide*.
