# Create a flow log that publishes to CloudWatch Logs

> Nguồn: **Amazon VPC User Guide — Create a flow log that publishes to CloudWatch Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-cwl-create-flow-log.html>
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

Bạn có thể tạo flow log cho VPC, subnet hoặc network interface. Nếu bạn thực hiện các bước này với tư cách user dùng một IAM role cụ thể, đảm bảo role có quyền dùng action `iam:PassRole`.

**Điều kiện tiên quyết**

Xác minh IAM principal bạn đang dùng để gửi request có quyền gọi action `iam:PassRole`.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "iam:PassRole"
            ],
            "Resource": "arn:aws:iam::111122223333:role/flow-log-role-name"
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
1. Với **Filter**, chỉ định loại traffic cần ghi log. Chọn **All** để ghi cả traffic được chấp nhận và bị từ chối, **Reject** để chỉ ghi traffic bị từ chối, hoặc **Accept** để chỉ ghi traffic được chấp nhận.
1. Với **Maximum aggregation interval**, chọn khoảng thời gian tối đa mà một luồng được ghi lại và tổng hợp thành một flow log record.
1. Với **Destination**, chọn **Send to CloudWatch Logs**.
1. Với **Destination log group**, chọn tên của một log group đang có hoặc nhập tên log group mới. Nếu bạn nhập tên, AWS tạo log group khi có traffic cần ghi.
1. Với **Service access**, chọn một [IAM service role](https://docs.aws.amazon.com/IAM/latest/UserGuide/access.html) đang có, có quyền publish log tới CloudWatch Logs, hoặc chọn tạo service role mới.
1. Với **Log record format**, chọn định dạng cho flow log record.
   - Để dùng định dạng mặc định, chọn **AWS default format**.
   - Để dùng định dạng tùy chỉnh, chọn **Custom format** rồi chọn các field từ **Log format**.
1. Với **Additional metadata**, chọn nếu bạn muốn đưa metadata từ Amazon ECS hoặc Amazon EKS vào log format. Amazon EKS metadata chỉ có cho các flow log bạn tạo cho VPC hoặc subnet.
1. (Tùy chọn) Chọn **Add new tag** để áp dụng tag cho flow log.
1. Chọn **Create flow log**.

**Tạo flow log bằng dòng lệnh**

Dùng một trong các lệnh sau.

- [create-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-flow-logs.html) (AWS CLI)
- [New-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2FlowLog.html) (AWS Tools for Windows PowerShell)

Ví dụ AWS CLI sau tạo một flow log ghi lại toàn bộ traffic được chấp nhận của subnet đã chỉ định. Flow log được phân phối tới log group đã chỉ định. Tham số `--deliver-logs-permission-arn` chỉ định IAM role cần thiết để publish tới CloudWatch Logs.

```
aws ec2 create-flow-logs --resource-type Subnet --resource-ids subnet-1a2b3c4d --traffic-type ACCEPT --log-group-name my-flow-logs --deliver-logs-permission-arn arn:aws:iam::123456789101:role/publishFlowLogs
```
