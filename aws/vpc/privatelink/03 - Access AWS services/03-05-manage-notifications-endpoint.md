# Receive alerts for interface endpoint events

> Nguồn: **AWS PrivateLink Guide — Receive alerts for interface endpoint events**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/manage-notifications-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo SNS notification](#1-tạo-sns-notification)
2. [Thêm access policy](#2-thêm-access-policy)
3. [Thêm key policy](#3-thêm-key-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo một notification để nhận cảnh báo về các sự kiện cụ thể liên quan tới interface endpoint. Ví dụ, bạn có thể nhận email khi một connection request được chấp nhận hoặc bị từ chối.

---

<a id="create-sns-notification"></a>

## 1. Tạo SNS notification

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một Amazon SNS topic cho các thông báo và subscribe vào topic đó.

**Để tạo notification cho interface endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Từ tab **Notifications**, chọn **Create notification**.
1. Với **Notification ARN**, chọn [Amazon Resource Name](https://docs.aws.amazon.com/glossary/latest/reference/glos-chap.html#ARN) (ARN) của SNS topic bạn đã tạo.
1. Để subscribe một sự kiện, chọn nó từ **Events**.
   - **Connect** – Service consumer đã tạo interface endpoint. Việc này gửi một connection request tới service provider.
   - **Accept** – Service provider đã chấp nhận connection request.
   - **Reject** – Service provider đã từ chối connection request.
   - **Delete** – Service consumer đã xóa interface endpoint.
1. Chọn **Create notification**.

**Để tạo notification cho interface endpoint bằng command line**

- [create-vpc-endpoint-connection-notification](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint-connection-notification.html) (AWS CLI)
- [New-EC2VpcEndpointConnectionNotification](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpointConnectionNotification.html) (AWS Tools for Windows PowerShell)

---

<a id="add-access-policy"></a>

## 2. Thêm access policy

**📘 Theo docs AWS**

Thêm một access policy vào Amazon SNS topic để cho phép AWS PrivateLink publish thông báo thay bạn, chẳng hạn như policy sau. Để biết thêm thông tin, xem [How do I edit my Amazon SNS topic's access policy?](https://repost.aws/knowledge-center/sns-edit-topic-access-policy) Dùng các global condition key `aws:SourceArn` và `aws:SourceAccount` để phòng tránh [confused deputy problem](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html).

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "Service": "vpce.amazonaws.com"
            },
            "Action": "SNS:Publish",
            "Resource": "arn:aws:sns:us-east-1:111111111111:topic-name",
            "Condition": {
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:ec2:us-east-1:111111111111:vpc-endpoint/endpoint-id"
                },
                "StringEquals": {
                    "aws:SourceAccount": "111111111111"
                }
            }
        }
    ]
}
```

---

<a id="add-key-policy"></a>

## 3. Thêm key policy

**📘 Theo docs AWS**

Nếu bạn dùng SNS topic được mã hóa, resource policy của KMS key phải tin cậy (trust) AWS PrivateLink để nó gọi được các thao tác AWS KMS API. Dưới đây là một key policy ví dụ.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "Service": "vpce.amazonaws.com"
            },
            "Action": [
                "kms:GenerateDataKey*",
                "kms:Decrypt"
            ],
            "Resource": "arn:aws:kms:us-east-1:111111111111:key/key-id",
            "Condition": {
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:ec2:us-east-1:111111111111:vpc-endpoint/endpoint-id"
                },
                "StringEquals": {
                    "aws:SourceAccount": "111111111111"
                }
            }
        }
    ]
}
```
