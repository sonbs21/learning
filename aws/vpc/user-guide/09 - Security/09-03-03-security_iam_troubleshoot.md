# Troubleshoot Amazon VPC identity and access

> Nguồn: **Amazon VPC User Guide — Troubleshoot Amazon VPC identity and access**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security_iam_troubleshoot.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tôi không được cấp quyền thực hiện một action trong Amazon VPC](#1-tôi-không-được-cấp-quyền-thực-hiện-một-action-trong-amazon-vpc)
2. [Tôi không được cấp quyền thực hiện iam:PassRole](#2-tôi-không-được-cấp-quyền-thực-hiện-iampassrole)
3. [Tôi muốn cho phép người ngoài tài khoản AWS của mình truy cập tài nguyên Amazon VPC](#3-tôi-muốn-cho-phép-người-ngoài-tài-khoản-aws-của-mình-truy-cập-tài-nguyên-amazon-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng thông tin sau để chẩn đoán và sửa các sự cố thường gặp khi làm việc với Amazon VPC và IAM.

---

<a id="security_iam_troubleshoot-no-permissions"></a>

## 1. Tôi không được cấp quyền thực hiện một action trong Amazon VPC

**📘 Theo docs AWS**

Nếu AWS Management Console cho biết bạn không được cấp quyền thực hiện một action, bạn phải liên hệ quản trị viên để được hỗ trợ. Quản trị viên là người đã cung cấp credential đăng nhập cho bạn.

Lỗi ví dụ sau xảy ra khi IAM user `mateojackson` cố dùng console để xem chi tiết về một subnet, nhưng thuộc một IAM role không có quyền `ec2:DescribeSubnets`.

```
User: arn:aws:iam::123456789012:user/mateojackson is not authorized to perform: ec2:DescribeSubnets on resource: subnet-id
```

Trong trường hợp này, Mateo yêu cầu quản trị viên cập nhật policy để được phép truy cập subnet đó.

---

<a id="security_iam_troubleshoot-passrole"></a>

## 2. Tôi không được cấp quyền thực hiện iam:PassRole

**📘 Theo docs AWS**

Nếu bạn nhận lỗi cho biết không được cấp quyền thực hiện action `iam:PassRole`, các policy của bạn phải được cập nhật để cho phép bạn truyền một role cho Amazon VPC.

Một số dịch vụ AWS cho phép bạn truyền một role đang có cho dịch vụ đó thay vì tạo service role hoặc service-linked role mới. Để làm điều này, bạn phải có quyền truyền role cho dịch vụ.

Lỗi ví dụ sau xảy ra khi một IAM user tên `marymajor` cố dùng console để thực hiện một action trong Amazon VPC. Tuy nhiên, action này yêu cầu dịch vụ có các quyền do một service role cấp. Mary không có quyền truyền role cho dịch vụ.

```
User: arn:aws:iam::123456789012:user/marymajor is not authorized to perform: iam:PassRole
```

Trong trường hợp này, các policy của Mary phải được cập nhật để cho phép thực hiện action `iam:PassRole`.

Nếu cần giúp đỡ, liên hệ quản trị viên AWS của bạn. Quản trị viên là người đã cung cấp credential đăng nhập cho bạn.

---

<a id="security_iam_troubleshoot-cross-account-access"></a>

## 3. Tôi muốn cho phép người ngoài tài khoản AWS của mình truy cập tài nguyên Amazon VPC

**📘 Theo docs AWS**

Bạn có thể tạo một role mà user ở các tài khoản khác hoặc người ngoài tổ chức dùng để truy cập tài nguyên của bạn. Bạn có thể chỉ định ai được tin cậy để assume role. Với các dịch vụ hỗ trợ resource-based policy hoặc access control list (ACL), bạn có thể dùng các policy đó để cấp cho mọi người quyền truy cập tài nguyên.

Để tìm hiểu thêm, xem các mục sau:

- Để biết Amazon VPC có hỗ trợ các tính năng này không, xem [How Amazon VPC works with IAM](09-03-01-security_iam_service-with-iam.md).
- Để biết cách cấp quyền truy cập tài nguyên trên các tài khoản AWS bạn sở hữu, xem [Providing access to an IAM user in another AWS account that you own](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_aws-accounts.html) trong *IAM User Guide*.
- Để biết cách cấp quyền truy cập tài nguyên cho tài khoản AWS của bên thứ ba, xem [Providing access to AWS accounts owned by third parties](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_third-party.html) trong *IAM User Guide*.
- Để biết cách cấp quyền truy cập qua identity federation, xem [Providing access to externally authenticated users (identity federation)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_federated-users.html) trong *IAM User Guide*.
- Để biết khác biệt giữa dùng role và resource-based policy cho truy cập xuyên tài khoản, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.
