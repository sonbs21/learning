# Work with flow logs

> Nguồn: **Amazon VPC User Guide — Work with flow logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-flow-logs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát việc sử dụng flow log bằng IAM](#1-kiểm-soát-việc-sử-dụng-flow-log-bằng-iam)
2. [Tạo flow log](#2-tạo-flow-log)
3. [Gắn tag cho flow log](#3-gắn-tag-cho-flow-log)
4. [Xóa flow log](#4-xóa-flow-log)
5. [Tổng quan dòng lệnh](#5-tổng-quan-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể làm việc với flow log bằng console của Amazon EC2 và Amazon VPC.

---

<a id="controlling-use-of-flow-logs"></a>

## 1. Kiểm soát việc sử dụng flow log bằng IAM

**📘 Theo docs AWS**

Mặc định, user không có quyền làm việc với flow log. Bạn có thể tạo một IAM role có gắn policy cấp quyền cho user tạo, mô tả và xóa flow log.

Sau đây là policy ví dụ cấp cho user toàn quyền tạo, mô tả và xóa flow log.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ec2:DeleteFlowLogs",
        "ec2:CreateFlowLogs",
        "ec2:DescribeFlowLogs"
      ],
      "Resource": "*"
    }
  ]
}
```

Để biết thêm thông tin, xem [How Amazon VPC works with IAM](../09%20-%20Security/09-03-01-security_iam_service-with-iam.md).

---

<a id="create-flow-log"></a>

## 2. Tạo flow log

**📘 Theo docs AWS**

Bạn có thể tạo flow log cho VPC, subnet hoặc network interface. Khi tạo flow log, bạn phải chỉ định đích cho nó. Để biết thêm thông tin, xem:

- [Create a flow log that publishes to CloudWatch Logs](08-01-06-02-flow-logs-cwl-create-flow-log.md)
- [Create a flow log that publishes to Amazon S3](08-01-07-05-flow-logs-s3-create-flow-log.md)
- [Create a flow log that publishes to Amazon Data Firehose](08-01-08-02-flow-logs-firehose-create-flow-log.md)

---

<a id="modify-tags-flow-logs"></a>

## 3. Gắn tag cho flow log

**📘 Theo docs AWS**

Bạn có thể thêm hoặc gỡ tag của flow log bất cứ lúc nào.

**Quản lý tag của flow log**

1. Làm một trong các việc sau:
   - Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/). Trong navigation pane, chọn **Network Interfaces**. Tích checkbox của network interface.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Your VPCs**. Tích checkbox của VPC.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Subnets**. Tích checkbox của subnet.
1. Chọn **Flow Logs**.
1. Chọn **Actions**, **Manage tags**.
1. Để thêm tag mới, chọn **Add new tag** rồi nhập key và value. Để gỡ tag, chọn **Remove**.
1. Khi thêm hoặc gỡ tag xong, chọn **Save**.

---

<a id="delete-flow-log"></a>

## 4. Xóa flow log

**📘 Theo docs AWS**

Bạn có thể xóa flow log bất cứ lúc nào. Sau khi bạn xóa flow log, có thể mất vài phút để ngừng thu thập dữ liệu.

Xóa flow log không xóa dữ liệu log ở đích, cũng không sửa tài nguyên đích. Bạn phải xóa dữ liệu flow log đang có trực tiếp ở đích, và dọn tài nguyên đích, bằng console của dịch vụ đích.

**Xóa flow log**

1. Làm một trong các việc sau:
   - Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/). Trong navigation pane, chọn **Network Interfaces**. Tích checkbox của network interface.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Your VPCs**. Tích checkbox của VPC.
   - Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/). Trong navigation pane, chọn **Subnets**. Tích checkbox của subnet.
1. Chọn **Flow Logs**.
1. Chọn **Actions**, **Delete flow logs**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

---

<a id="flow-logs-api-cli"></a>

## 5. Tổng quan dòng lệnh

**📘 Theo docs AWS**

Bạn có thể thực hiện các tác vụ mô tả trên trang này bằng dòng lệnh.

**Tạo flow log**

- [create-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-flow-logs.html) (AWS CLI)
- [New-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2FlowLog.html) (AWS Tools for Windows PowerShell)

**Mô tả flow log**

- [describe-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-flow-logs.html) (AWS CLI)
- [Get-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2FlowLog.html) (AWS Tools for Windows PowerShell)

**Gắn tag cho flow log**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) và [delete-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) và [Remove-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2Tag.html) (AWS Tools for Windows PowerShell)

**Xóa flow log**

- [delete-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-flow-logs.html) (AWS CLI)
- [Remove-EC2FlowLog](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2FlowLog.html) (AWS Tools for Windows PowerShell)
