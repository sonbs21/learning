# Query flow logs using Amazon Athena

> Nguồn: **Amazon VPC User Guide — Query flow logs using Amazon Athena**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-athena.html>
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

Amazon Athena là dịch vụ truy vấn tương tác cho phép bạn phân tích dữ liệu trong Amazon S3, chẳng hạn flow log, bằng SQL tiêu chuẩn. Bạn có thể dùng Athena với VPC Flow Logs để nhanh chóng có thông tin hữu ích về traffic đi qua VPC. Ví dụ, bạn có thể xác định tài nguyên nào trong các virtual private cloud (VPC) tạo nhiều traffic nhất (top talker), hoặc xác định các địa chỉ IP có nhiều kết nối TCP bị từ chối nhất.

**Tùy chọn**

- Bạn có thể đơn giản hóa và tự động hóa việc tích hợp VPC flow log với Athena. Sinh một CloudFormation template tạo các tài nguyên AWS cần thiết và các truy vấn dựng sẵn để có thông tin về traffic đi qua VPC.
- Bạn có thể tự tạo truy vấn bằng Athena. Để biết thêm thông tin, xem [Query flow logs using Amazon Athena](https://docs.aws.amazon.com/athena/latest/ug/vpc-flow-logs.html) trong *Amazon Athena User Guide*.

**Giá**

Bạn chịu [phí Amazon Athena](https://aws.amazon.com/athena/pricing/) tiêu chuẩn khi chạy truy vấn. Bạn chịu [phí AWS Lambda](https://aws.amazon.com/lambda/pricing/) tiêu chuẩn cho Lambda function nạp partition mới theo lịch định kỳ (khi bạn chỉ định tần suất nạp partition nhưng không chỉ định ngày bắt đầu và ngày kết thúc).

**Các chủ đề**

- [Generate the CloudFormation template using the console](08-01-09-01-flow-logs-generate-template-console.md)
- [Generate the CloudFormation template using the AWS CLI](08-01-09-02-flow-logs-generate-template-cli.md)
- [Run a predefined query](08-01-09-03-flow-logs-run-athena-query.md)
