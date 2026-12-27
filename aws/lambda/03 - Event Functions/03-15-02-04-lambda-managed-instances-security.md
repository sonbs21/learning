# Security and permissions

> Nguồn: **AWS Lambda Developer Guide — Security and permissions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các khái niệm bảo mật chính](#1-các-khái-niệm-bảo-mật-chính)
2. [Các quyền cần thiết](#2-các-quyền-cần-thiết)
   - [2.1. Action PassCapacityProvider](#21-action-passcapacityprovider)
   - [2.2. Service-Linked Role](#22-service-linked-role)
3. [Best practice](#3-best-practice)
4. [Bước tiếp theo](#4-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Managed Instances dùng **capacity provider làm ranh giới tin cậy**. Các Lambda Event Function thực thi trong container bên trong các instance này, nhưng container không cô lập bảo mật giữa các workload. Mọi function được gán vào cùng một capacity provider phải tin cậy lẫn nhau.

## 1. Các khái niệm bảo mật chính

**📘 Theo docs AWS**

- **Capacity Provider**: Ranh giới bảo mật định nghĩa mức tin cậy cho các Lambda function
- **Cô lập bằng container**: Container không phải là ranh giới bảo mật - đừng dựa vào chúng để bảo mật giữa các workload không tin cậy nhau
- **Tách biệt theo mức tin cậy**: Tách các workload không tin cậy lẫn nhau bằng cách dùng các capacity provider khác nhau

## 2. Các quyền cần thiết

### 2.1. Action PassCapacityProvider

**📘 Theo docs AWS**

Người dùng cần quyền `lambda:PassCapacityProvider` để gán function vào capacity provider. Quyền này đóng vai trò một cổng bảo mật, đảm bảo chỉ những người dùng được cấp phép mới có thể đặt function vào các capacity provider cụ thể.

Quản trị viên account kiểm soát function nào có thể dùng các capacity provider cụ thể thông qua IAM action `lambda:PassCapacityProvider`. Action này cần có khi:

- Tạo function dùng Lambda Managed Instances
- Cập nhật cấu hình function để dùng một capacity provider
- Deploy function bằng infrastructure as code

**IAM Policy ví dụ**

```json
{
  "Version": "2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Action": "lambda:PassCapacityProvider",
      "Resource": "arn:aws:lambda:*:*:capacity-provider:trusted-workloads-*"
    }
  ]
}
```

**💡 Giải thích thêm**

- Ý tưởng giống `iam:PassRole`: có quyền tạo function chưa đủ, bạn còn phải được phép "đưa" function vào capacity provider đó.
- Policy trên cho phép dùng mọi capacity provider có tên bắt đầu bằng `trusted-workloads-`. Vì vậy, quy ước đặt tên trở thành một phần của kiểm soát truy cập.

### 2.2. Service-Linked Role

**📘 Theo docs AWS**

AWS Lambda dùng service-linked role `AWSServiceRoleForLambda` để quản lý các EC2 resource của Lambda Managed Instances trong capacity provider của bạn.

## 3. Best practice

**📘 Theo docs AWS**

1. **Tách theo mức tin cậy**: Tạo các capacity provider khác nhau cho các workload có yêu cầu bảo mật khác nhau
2. **Dùng tên có tính mô tả**: Đặt tên capacity provider để thể hiện rõ mục đích sử dụng và mức tin cậy (ví dụ, `production-trusted`, `dev-sandbox`)
3. **Áp dụng quyền tối thiểu**: Chỉ cấp quyền `PassCapacityProvider` cho các capacity provider cần thiết
4. **Giám sát việc sử dụng**: Dùng AWS CloudTrail để giám sát việc gán capacity provider và các pattern truy cập

## 4. Bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
