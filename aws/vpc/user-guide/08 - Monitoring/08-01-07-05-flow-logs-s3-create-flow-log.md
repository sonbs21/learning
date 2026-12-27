# Create a flow log that publishes to Amazon S3

> Nguồn: **Amazon VPC User Guide — Create a flow log that publishes to Amazon S3**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-s3-create-flow-log.html>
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

Sau khi đã tạo và cấu hình Amazon S3 bucket, bạn có thể tạo flow log cho network interface, subnet và VPC.

**Điều kiện tiên quyết**

IAM principal tạo flow log phải dùng một IAM role có các quyền sau, là các quyền cần thiết để publish flow log tới Amazon S3 bucket đích.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "logs:CreateLogDelivery",
        "logs:DeleteLogDelivery"
      ],
      "Resource": "*"
    }
  ]
}
```

**Tạo flow log bằng console**

1. Làm một trong các việc sau:
   - Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/). Trong navigation pane, chọn **Network Interfaces**. Tích checkbox của network interface.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Your VPCs**. Tích checkbox của VPC.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Subnets**. Tích checkbox của subnet.
1. Chọn **Actions**, **Create flow log**.
1. Với **Filter**, chỉ định loại dữ liệu IP traffic cần ghi log.
   - **Accept** – Chỉ ghi traffic được chấp nhận.
   - **Reject** – Chỉ ghi traffic bị từ chối.
   - **All** – Ghi cả traffic được chấp nhận và bị từ chối.
1. Với **Maximum aggregation interval**, chọn khoảng thời gian tối đa mà một luồng được ghi lại và tổng hợp thành một flow log record.
1. Với **Destination**, chọn **Send to an Amazon S3 bucket**.
1. Với **S3 bucket ARN**, chỉ định Amazon Resource Name (ARN) của một Amazon S3 bucket đang có. Bạn có thể tùy chọn thêm một thư mục con. Ví dụ, để chỉ định thư mục con tên `my-logs` trong bucket tên `my-bucket`, dùng ARN sau:

   `arn:aws:s3:::my-bucket/my-logs/`

   Bucket không thể dùng `AWSLogs` làm tên thư mục con, vì đây là từ dành riêng.

   Nếu bạn sở hữu bucket, AWS tự động tạo một resource policy và gắn nó vào bucket. Để biết thêm thông tin, xem [Amazon S3 bucket permissions for flow logs](08-01-07-02-flow-logs-s3-permissions.md).
1. Với **Log record format**, chỉ định định dạng cho flow log record.
   - Để dùng định dạng flow log record mặc định, chọn **AWS default format**.
   - Để tạo định dạng tùy chỉnh, chọn **Custom format**. Với **Log format**, chọn các field cần đưa vào flow log record.
1. Với **Additional metadata**, chọn nếu bạn muốn đưa metadata từ Amazon ECS hoặc Amazon EKS vào log format. Amazon EKS metadata chỉ có cho các flow log bạn tạo cho VPC hoặc subnet.
1. Với **Log file format**, chỉ định định dạng cho log file.
   - **Text** – Plain text. Đây là định dạng mặc định.
   - **Parquet** – Apache Parquet là định dạng dữ liệu theo cột. Truy vấn trên dữ liệu ở định dạng Parquet nhanh hơn 10 đến 100 lần so với truy vấn trên dữ liệu plain text. Dữ liệu ở định dạng Parquet nén Gzip chiếm ít hơn 20 phần trăm dung lượng lưu trữ so với plain text nén Gzip.
1. (Tùy chọn) Để dùng Hive-compatible S3 prefixes, chọn **Hive-compatible S3 prefix**, **Enable**.
1. (Tùy chọn) Để chia partition flow log theo giờ, chọn **Every 1 hour (60 mins)**.
1. (Tùy chọn) Để thêm tag vào flow log, chọn **Add new tag** rồi chỉ định tag key và value.
1. Chọn **Create flow log**.

**Tạo flow log publish tới Amazon S3 bằng dòng lệnh**

Dùng một trong các lệnh sau:

- [create-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-flow-logs.html) (AWS CLI)
- [New-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2FlowLog.html) (AWS Tools for Windows PowerShell)

Ví dụ AWS CLI sau tạo một flow log ghi lại toàn bộ traffic của VPC đã chỉ định và phân phối flow log tới Amazon S3 bucket đã chỉ định. Tham số `--log-format` chỉ định định dạng tùy chỉnh cho flow log record.

```
aws ec2 create-flow-logs --resource-type VPC --resource-ids vpc-00112233344556677 --traffic-type ALL --log-destination-type s3 --log-destination arn:aws:s3:::flow-log-bucket/custom-flow-logs/ --log-format '${version} ${vpc-id} ${subnet-id} ${instance-id} ${srcaddr} ${dstaddr} ${srcport} ${dstport} ${protocol} ${tcp-flags} ${type} ${pkt-srcaddr} ${pkt-dstaddr}'
```
