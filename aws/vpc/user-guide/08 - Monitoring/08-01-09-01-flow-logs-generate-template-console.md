# Generate the CloudFormation template using the console

> Nguồn: **Amazon VPC User Guide — Generate the CloudFormation template using the console**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-generate-template-console.html>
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

Sau khi các flow log đầu tiên được phân phối tới S3 bucket, bạn có thể tích hợp với Athena bằng cách sinh một CloudFormation template và dùng template đó để tạo stack.

**Yêu cầu**

- Region đã chọn phải hỗ trợ AWS Lambda và Amazon Athena.
- Các Amazon S3 bucket phải nằm trong Region đã chọn.
- Log record format của flow log phải gồm các field mà những truy vấn dựng sẵn bạn muốn chạy cần dùng.

**Sinh template bằng console**

1. Làm một trong các việc sau:
   - Mở Amazon VPC console. Trong navigation pane, chọn **Your VPCs** rồi chọn VPC.
   - Mở Amazon VPC console. Trong navigation pane, chọn **Subnets** rồi chọn subnet.
   - Mở Amazon EC2 console. Trong navigation pane, chọn **Network Interfaces** rồi chọn network interface.
1. Ở tab **Flow logs**, chọn một flow log publish tới Amazon S3 rồi chọn **Actions**, **Generate Athena integration**.
1. Chỉ định tần suất nạp partition. Nếu chọn **None**, bạn phải chỉ định ngày bắt đầu và kết thúc của partition, dùng các ngày trong quá khứ. Nếu chọn **Daily**, **Weekly** hoặc **Monthly**, ngày bắt đầu và kết thúc của partition là tùy chọn. Nếu bạn không chỉ định ngày bắt đầu và kết thúc, CloudFormation template tạo một Lambda function nạp partition mới theo lịch định kỳ.
1. Chọn hoặc tạo một S3 bucket cho template được sinh, và một S3 bucket cho kết quả truy vấn.
1. Chọn **Generate Athena integration**.
1. (Tùy chọn) Trong thông báo thành công, chọn liên kết để đi tới bucket bạn đã chỉ định cho CloudFormation template, và tùy chỉnh template.
1. Trong thông báo thành công, chọn **Create CloudFormation stack** để mở wizard **Create Stack** trong CloudFormation console. URL của CloudFormation template được sinh nằm trong phần **Template**. Hoàn thành wizard để tạo các tài nguyên được chỉ định trong template.

**Các tài nguyên do CloudFormation template tạo**

- Một Athena database. Tên database là vpcflowlogsathenadatabase<*flow-logs-subscription-id*>.
- Một Athena workgroup. Tên workgroup là <*flow-log-subscription-id*><*partition-load-frequency*><*start-date*><*end-date*>workgroup
- Một Athena table có partition, tương ứng với các flow log record. Tên table là <*flow-log-subscription-id*><*partition-load-frequency*><*start-date*><*end-date*>.
- Một tập Athena named query. Để biết thêm thông tin, xem [Predefined queries](08-01-09-03-flow-logs-run-athena-query.md#predefined-queries).
- Một Lambda function nạp partition mới vào table theo lịch đã chỉ định (hằng ngày, hằng tuần hoặc hằng tháng).
- Một IAM role cấp quyền chạy các Lambda function.
