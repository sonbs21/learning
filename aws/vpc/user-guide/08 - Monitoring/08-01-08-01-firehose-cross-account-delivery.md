# IAM roles for cross account delivery

> Nguồn: **Amazon VPC User Guide — IAM roles for cross account delivery**
> <https://docs.aws.amazon.com/vpc/latest/userguide/firehose-cross-account-delivery.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Role của tài khoản nguồn](#1-role-của-tài-khoản-nguồn)
2. [Role của tài khoản đích](#2-role-của-tài-khoản-đích)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi publish tới Amazon Data Firehose, bạn có thể chọn một delivery stream nằm trong cùng tài khoản với tài nguyên cần giám sát (tài khoản nguồn - source account), hoặc trong một tài khoản khác (tài khoản đích - destination account). Để cho phép phân phối flow log xuyên tài khoản tới Amazon Data Firehose, bạn phải tạo một IAM role trong tài khoản nguồn và một IAM role trong tài khoản đích.

---

<a id="firehose-source-account-role"></a>

## 1. Role của tài khoản nguồn

**📘 Theo docs AWS**

Trong tài khoản nguồn, tạo một role cấp các quyền sau. Trong ví dụ này, tên của role là `mySourceRole`, nhưng bạn có thể chọn tên khác. Statement cuối cho phép role này assume role trong tài khoản đích. Các condition statement đảm bảo role này chỉ được truyền cho log delivery service, và chỉ khi giám sát tài nguyên đã chỉ định. Khi tạo policy, chỉ định các VPC, network interface hoặc subnet bạn đang giám sát bằng condition key `iam:AssociatedResourceARN`.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "iam:PassRole",
            "Resource": "arn:aws:iam::123456789012:role/mySourceRole",
            "Condition": {
                "StringEquals": {
                    "iam:PassedToService": "delivery.logs.amazonaws.com"
                },
                "StringLike": {
                    "iam:AssociatedResourceARN": [
                        "arn:aws:ec2:us-east-1:123456789012:vpc/vpc-00112233344556677"
                    ]
                }
            }
        },
        {
            "Effect": "Allow",
            "Action": [
                "logs:CreateLogDelivery",
                "logs:DeleteLogDelivery",
                "logs:ListLogDeliveries",
                "logs:GetLogDelivery"
            ],
            "Resource": "*"
        },
        {
            "Effect": "Allow",
            "Action": "sts:AssumeRole",
            "Resource": "arn:aws:iam::111122223333:role/AWSLogDeliveryFirehoseCrossAccountRole"
        }
    ]
}
```

Đảm bảo role này có trust policy sau, cho phép log delivery service assume role.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "delivery.logs.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

Từ tài khoản nguồn, dùng quy trình sau để tạo role.

**Tạo role của tài khoản nguồn**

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
1. Với **Trusted entity type**, chọn **Custom trust policy**. Với **Custom trust policy**, thay `"Principal": {},` bằng nội dung sau, trong đó chỉ định log delivery service. Chọn **Next**.

   ```json
   "Principal": {
      "Service": "delivery.logs.amazonaws.com"
   },
   ```

1. Trên trang **Add permissions**, tích checkbox của policy bạn đã tạo trước đó trong quy trình này, rồi chọn **Next**.
1. Nhập tên cho role và tùy chọn nhập mô tả.
1. Chọn **Create role**.

**💡 Giải thích thêm**

- Trang gốc viết statement cuối "cho phép role trong tài khoản đích assume role này", nhưng JSON thì ngược lại: `mySourceRole` được quyền gọi `sts:AssumeRole` **vào** role của tài khoản đích. Bản dịch theo đúng JSON.

---

<a id="firehose-destination-account-role"></a>

## 2. Role của tài khoản đích

**📘 Theo docs AWS**

Trong tài khoản đích, tạo một role có tên bắt đầu bằng **AWSLogDeliveryFirehoseCrossAccountRole**. Role này phải cấp các quyền sau.

```json
{
  "Version":"2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
          "iam:CreateServiceLinkedRole",
          "firehose:TagDeliveryStream"
      ],
      "Resource": "*"
    }
  ]
}
```

Đảm bảo role này có trust policy sau, cho phép role bạn đã tạo trong tài khoản nguồn assume role này.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "AWS": "arn:aws:iam::111122223333:role/mySourceRole"
            },
            "Action": "sts:AssumeRole"
        }
    ]
}
```

Từ tài khoản đích, dùng quy trình sau để tạo role.

**Tạo role của tài khoản đích**

1. Mở IAM console tại [https://console.aws.amazon.com/iam/](https://console.aws.amazon.com/iam/).
1. Trong navigation pane, chọn **Policies**.
1. Chọn **Create policy**.
1. Trên trang **Create policy**, làm như sau:
   1. Chọn **JSON**.
   1. Thay nội dung của cửa sổ này bằng permissions policy ở đầu phần này.
   1. Chọn **Next**.
   1. Nhập tên cho policy bắt đầu bằng **AWSLogDeliveryFirehoseCrossAccountRole**, rồi chọn **Create policy**.
1. Trong navigation pane, chọn **Roles**.
1. Chọn **Create role**.
1. Với **Trusted entity type**, chọn **Custom trust policy**. Với **Custom trust policy**, thay `"Principal": {},` bằng nội dung sau, trong đó chỉ định role của tài khoản nguồn. Chọn **Next**.

   ```json
   "Principal": {
      "AWS": "arn:aws:iam::source-account:role/mySourceRole"
   },
   ```

1. Trên trang **Add permissions**, tích checkbox của policy bạn đã tạo trước đó trong quy trình này, rồi chọn **Next**.
1. Nhập tên cho role và tùy chọn nhập mô tả.
1. Chọn **Create role**.
