# Create a flow log that publishes to Amazon Data Firehose

> Nguồn: **Amazon VPC User Guide — Create a flow log that publishes to Amazon Data Firehose**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-firehose-create-flow-log.html>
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

Bạn có thể tạo flow log cho VPC, subnet hoặc network interface.

**Điều kiện tiên quyết**

- Tạo Amazon Data Firehose delivery stream đích. Dùng **Direct Put** làm nguồn. Để biết thêm thông tin, xem [Creating an Amazon Data Firehose delivery stream](https://docs.aws.amazon.com/firehose/latest/dev/basic-create.html).
- Tài khoản tạo flow log phải dùng một IAM role cấp các quyền sau để publish flow log tới Amazon Data Firehose.

  ```json
  {
      "Version":"2012-10-17",
      "Statement": [
          {
              "Effect": "Allow",
              "Action": [
                  "logs:CreateLogDelivery",
                  "logs:DeleteLogDelivery",
                  "iam:CreateServiceLinkedRole",
                  "firehose:TagDeliveryStream"
              ],
              "Resource": "*"
          }
      ]
  }
  ```

- Nếu bạn publish flow log tới tài khoản khác, tạo các IAM role cần thiết như mô tả trong [IAM roles for cross account delivery](08-01-08-01-firehose-cross-account-delivery.md).

**Tạo flow log publish tới Amazon Data Firehose**

1. Làm một trong các việc sau:
   - Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/). Trong navigation pane, chọn **Network Interfaces**. Tích checkbox của network interface.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Your VPCs**. Tích checkbox của VPC.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Subnets**. Tích checkbox của subnet.
1. Chọn **Actions**, **Create flow log**.
1. Với **Filter**, chỉ định loại traffic cần ghi log.
   - **Accept** – Chỉ ghi traffic được chấp nhận
   - **Reject** – Chỉ ghi traffic bị từ chối
   - **All** – Ghi cả traffic được chấp nhận và bị từ chối
1. Với **Maximum aggregation interval**, chọn khoảng thời gian tối đa mà một luồng được ghi lại và tổng hợp thành một flow log record.
1. Với **Destination**, chọn một trong hai tùy chọn sau:
   - **Send to Amazon Data Firehose in the same account** – Delivery stream và tài nguyên cần giám sát ở cùng tài khoản.
   - **Send to Amazon Data Firehose in a different account** – Delivery stream và tài nguyên cần giám sát ở các tài khoản khác nhau.
1. Với **Amazon Data Firehose** stream name, chọn delivery stream bạn đã tạo.
1. [Chỉ khi phân phối xuyên tài khoản] Với **Service access**, chọn một [IAM service role cho phân phối xuyên tài khoản](08-01-08-01-firehose-cross-account-delivery.md) đang có, có quyền publish log. Hoặc, chọn **Set up permissions** để mở IAM console và tạo service role.
1. Với **Log record format**, chỉ định định dạng cho flow log record.
   - Để dùng định dạng flow log record mặc định, chọn **AWS default format**.
   - Để tạo định dạng tùy chỉnh, chọn **Custom format**. Với **Log format**, chọn các field cần đưa vào flow log record.
1. Với **Additional metadata**, chọn nếu bạn muốn đưa metadata từ Amazon ECS hoặc Amazon EKS vào log format. Amazon EKS metadata chỉ có cho các flow log bạn tạo cho VPC hoặc subnet.
1. (Tùy chọn) Chọn **Add tag** để áp dụng tag cho flow log.
1. Chọn **Create flow log**.

**Tạo flow log publish tới Amazon Data Firehose bằng dòng lệnh**

Dùng một trong các lệnh sau:

- [create-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-flow-logs.html) (AWS CLI)
- [New-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2FlowLog.html) (AWS Tools for Windows PowerShell)

Ví dụ AWS CLI sau tạo một flow log ghi lại toàn bộ traffic của VPC đã chỉ định và phân phối flow log tới Amazon Data Firehose delivery stream đã chỉ định trong cùng tài khoản.

```
aws ec2 create-flow-logs --traffic-type ALL \
  --resource-type VPC \
  --resource-ids vpc-00112233344556677 \
  --log-destination-type kinesis-data-firehose \
  --log-destination arn:aws:firehose:us-east-1:123456789012:deliverystream/flowlogs_stream
```

Ví dụ AWS CLI sau tạo một flow log ghi lại toàn bộ traffic của VPC đã chỉ định và phân phối flow log tới Amazon Data Firehose delivery stream đã chỉ định trong tài khoản khác.

```
aws ec2 create-flow-logs --traffic-type ALL \
  --resource-type VPC \
  --resource-ids vpc-00112233344556677 \
  --log-destination-type kinesis-data-firehose \
  --log-destination arn:aws:firehose:us-east-1:123456789012:deliverystream/flowlogs_stream \
  --deliver-logs-permission-arn arn:aws:iam::source-account:role/mySourceRole \
  --deliver-cross-account-role arn:aws:iam::destination-account:role/AWSLogDeliveryFirehoseCrossAccountRole
```

Sau khi tạo flow log, bạn có thể lấy dữ liệu flow log từ đích đã cấu hình cho delivery stream.
