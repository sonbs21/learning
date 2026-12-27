# IAM role for publishing flow logs to CloudWatch Logs

> Nguồn: **Amazon VPC User Guide — IAM role for publishing flow logs to CloudWatch Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-iam-role.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo IAM role cho flow log](#1-tạo-iam-role-cho-flow-log)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

IAM role liên kết với flow log phải có đủ quyền để publish flow log tới log group đã chỉ định trong CloudWatch Logs. IAM role phải thuộc tài khoản AWS của bạn.

IAM policy gắn với IAM role phải có ít nhất các quyền sau.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "logs:CreateLogGroup",
        "logs:CreateLogStream",
        "logs:PutLogEvents",
        "logs:DescribeLogGroups",
        "logs:DescribeLogStreams"
      ],
      "Resource": "*"
    }
  ]
}
```

Đảm bảo role có trust policy sau, cho phép dịch vụ flow logs assume role.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "vpc-flow-logs.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

AWS khuyến nghị bạn dùng các condition key `aws:SourceAccount` và `aws:SourceArn` để tự bảo vệ trước [vấn đề confused deputy](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html). Ví dụ, bạn có thể thêm condition block sau vào trust policy ở trên. Source account là chủ sở hữu flow log và source ARN là flow log ARN. Nếu không biết flow log ID, bạn có thể thay phần đó của ARN bằng wildcard (\*) rồi cập nhật policy sau khi tạo flow log.

```
"Condition": {
    "StringEquals": {
        "aws:SourceAccount": "account_id"
    },
    "ArnLike": {
        "aws:SourceArn": "arn:aws:ec2:region:account_id:vpc-flow-log/flow-log-id"
    }
}
```

---

<a id="create-flow-logs-role"></a>

## 1. Tạo IAM role cho flow log

**📘 Theo docs AWS**

Bạn có thể cập nhật một role đang có như mô tả ở trên. Hoặc, bạn có thể dùng quy trình sau để tạo role mới dùng với flow log. Bạn sẽ chỉ định role này khi tạo flow log.

**Tạo IAM role cho flow log**

1. Mở IAM console tại [https://console.aws.amazon.com/iam/](https://console.aws.amazon.com/iam/).
1. Trong navigation pane, chọn **Policies**.
1. Chọn **Create policy**.
1. Trên trang **Create policy**, làm như sau:
   1. Chọn **JSON**.
   1. Thay nội dung của cửa sổ này bằng permissions policy ở đầu phần này.
   1. Chọn **Next**.
   1. Nhập tên cho policy cùng mô tả và tag tùy chọn, rồi chọn **Create policy**.
1. Trong navigation pane, chọn **Roles**.
1. Chọn **Create role**.
1. Với **Trusted entity type**, chọn **Custom trust policy**. Với **Custom trust policy**, thay `"Principal": {},` bằng nội dung sau, rồi chọn **Next**.

   ```json
   "Principal": {
      "Service": "vpc-flow-logs.amazonaws.com"
   },
   ```

1. Trên trang **Add permissions**, tích checkbox của policy bạn đã tạo trước đó trong quy trình này, rồi chọn **Next**.
1. Nhập tên cho role và tùy chọn nhập mô tả.
1. Chọn **Create role**.
