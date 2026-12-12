# Identity and Access Management for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Identity and Access Management for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/security-iam.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *IAM*, *authenticated*, *authorized*, *credential*, *permission* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát truy cập](#1-kiểm-soát-truy-cập)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Identity and Access Management (IAM) là một AWS service giúp administrator kiểm soát an toàn quyền truy cập tài nguyên AWS. IAM administrator kiểm soát ai có thể được *authenticated* (đăng nhập) và *authorized* (có quyền) để dùng tài nguyên Amazon EC2 Auto Scaling. IAM là một AWS service bạn có thể dùng mà không mất thêm phí.

Để dùng Amazon EC2 Auto Scaling, bạn cần một AWS account và security credential để đăng nhập vào account. Để biết thêm, xem [AWS security credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/security-creds.html) trong *IAM User Guide*.

Để xem toàn bộ tài liệu IAM, xem [IAM User Guide](https://docs.aws.amazon.com/IAM/latest/UserGuide/).

---

## 1. Kiểm soát truy cập

**📘 Theo docs AWS**

Bạn có thể có credential hợp lệ để xác thực request, nhưng nếu không có quyền thì bạn không thể tạo hoặc truy cập tài nguyên Amazon EC2 Auto Scaling. Ví dụ, bạn phải có quyền để tạo Auto Scaling group, launch instance bằng launch template, v.v.

Các phần sau cung cấp chi tiết về cách một IAM administrator có thể dùng IAM để giúp bảo vệ tài nguyên Amazon EC2 Auto Scaling của bạn, bằng cách kiểm soát ai có thể thực hiện các action của Amazon EC2 Auto Scaling.

AWS khuyến nghị bạn đọc các chủ đề của Amazon EC2 trước. Xem [Identity and access management for Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-iam.html) trong *Amazon EC2 User Guide*. Sau khi đọc các chủ đề trong phần này, bạn sẽ hiểu rõ Amazon EC2 cung cấp những quyền kiểm soát truy cập nào và chúng kết hợp thế nào với quyền trên tài nguyên Amazon EC2 Auto Scaling của bạn.

**💡 Giải thích thêm**

```
Credential hợp lệ  → authenticated (bạn là ai)      ✔ cần
Permission         → authorized (bạn được làm gì)   ✔ cũng cần
```

Có credential mà thiếu permission thì vẫn không tạo/truy cập được tài nguyên Auto Scaling.

---

## 2. Các trang con

- [12-04-01 — How Amazon EC2 Auto Scaling works with IAM](12-04-01-control-access-using-iam.md)
- [12-04-02 — Amazon EC2 Auto Scaling API permissions](12-04-02-ec2-auto-scaling-api-permissions.md)
- [12-04-03 — AWS managed policies for Amazon EC2 Auto Scaling](12-04-03-security-iam-awsmanpol.md)
- [12-04-04 — Service-linked roles for Amazon EC2 Auto Scaling](12-04-04-autoscaling-service-linked-role.md)
- [12-04-05 — Amazon EC2 Auto Scaling identity-based policy examples](12-04-05-security_iam_id-based-policy-examples.md)
- [12-04-06 — Cross-service confused deputy prevention](12-04-06-cross-service-confused-deputy-prevention.md)
- [12-04-07 — Control Amazon EC2 launch template usage in Auto Scaling groups](12-04-07-ec2-auto-scaling-launch-template-permissions.md)
- [12-04-08 — IAM role for applications that run on Amazon EC2 instances](12-04-08-us-iam-role.md)
