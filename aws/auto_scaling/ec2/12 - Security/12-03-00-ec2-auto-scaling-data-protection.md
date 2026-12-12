# Data protection in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Data protection in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-data-protection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *AWS managed key*, *customer managed key*, *user data*, *tag*, *FIPS endpoint* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng AWS KMS key để mã hóa Amazon EBS volume](#1-dùng-aws-kms-key-để-mã-hóa-amazon-ebs-volume)
2. [Tài nguyên liên quan](#2-tài-nguyên-liên-quan)
3. [Các trang con](#3-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

[Shared responsibility model](https://aws.amazon.com/compliance/shared-responsibility-model/) của AWS áp dụng cho việc bảo vệ dữ liệu trong Amazon EC2 Auto Scaling. Như mô tả trong mô hình này, AWS chịu trách nhiệm bảo vệ hạ tầng toàn cầu chạy toàn bộ AWS Cloud. Bạn chịu trách nhiệm duy trì quyền kiểm soát nội dung của mình được lưu trữ trên hạ tầng này. Bạn cũng chịu trách nhiệm cho các tác vụ cấu hình bảo mật và quản lý đối với các AWS service bạn dùng. Để biết thêm về quyền riêng tư dữ liệu, xem [Data Privacy FAQ](https://aws.amazon.com/compliance/data-privacy-faq/). Để biết về bảo vệ dữ liệu ở châu Âu, xem [General Data Protection Regulation (GDPR) Center](https://aws.amazon.com/compliance/gdpr-center/).

Vì mục đích bảo vệ dữ liệu, AWS khuyến nghị bạn bảo vệ credential của AWS account và thiết lập từng user riêng bằng AWS IAM Identity Center hoặc AWS Identity and Access Management (IAM). Bằng cách đó, mỗi user chỉ được cấp những quyền cần thiết để hoàn thành công việc của mình. AWS cũng khuyến nghị bạn bảo vệ dữ liệu theo các cách sau:

- Dùng multi-factor authentication (MFA) cho mỗi account.
- Dùng SSL/TLS để giao tiếp với tài nguyên AWS. AWS yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Thiết lập ghi log API và hoạt động của user bằng AWS CloudTrail. Để biết cách dùng CloudTrail trail để ghi lại hoạt động AWS, xem [Working with CloudTrail trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-trails.html) trong *AWS CloudTrail User Guide*.
- Dùng các giải pháp mã hóa của AWS, cùng với tất cả các kiểm soát bảo mật mặc định trong AWS service.
- Dùng các managed security service nâng cao như Amazon Macie, giúp phát hiện và bảo vệ dữ liệu nhạy cảm được lưu trong Amazon S3.
- Nếu bạn cần các module mã hóa được xác thực FIPS 140-3 khi truy cập AWS qua command line interface hoặc API, hãy dùng FIPS endpoint. Để biết thêm về các FIPS endpoint có sẵn, xem [Federal Information Processing Standard (FIPS) 140-3](https://aws.amazon.com/compliance/fips/).

AWS đặc biệt khuyến nghị bạn không bao giờ đưa thông tin bí mật hoặc nhạy cảm, chẳng hạn địa chỉ email của khách hàng, vào tag hoặc các trường văn bản tự do như trường **Name**. Điều này bao gồm cả khi bạn làm việc với Amazon EC2 Auto Scaling hoặc AWS service khác qua console, API, AWS CLI hoặc AWS SDK. Mọi dữ liệu bạn nhập vào tag hoặc trường văn bản tự do dùng làm tên đều có thể được dùng cho log billing hoặc log chẩn đoán. Nếu bạn cung cấp URL tới một server bên ngoài, AWS đặc biệt khuyến nghị bạn không đưa thông tin credential vào URL để xác thực request tới server đó.

Khi launch một Amazon EC2 instance, bạn có tùy chọn truyền user data vào instance để thực hiện cấu hình bổ sung khi instance boot. AWS cũng khuyến nghị bạn không bao giờ đưa thông tin bí mật hoặc nhạy cảm vào user data sẽ được truyền tới instance.

**💡 Giải thích thêm**

Những chỗ trang này dặn **không** để dữ liệu nhạy cảm:

| Chỗ | Lý do theo trang |
|---|---|
| Tag, trường văn bản tự do (ví dụ **Name**) | Có thể bị dùng trong log billing/chẩn đoán |
| URL tới server bên ngoài | Không nhét credential vào URL |
| User data của instance | Không đưa thông tin bí mật vào |

---

## 1. Dùng AWS KMS key để mã hóa Amazon EBS volume

**📘 Theo docs AWS**

Bạn có thể cấu hình Auto Scaling group để mã hóa dữ liệu Amazon EBS volume lưu trên cloud bằng AWS KMS key. Amazon EC2 Auto Scaling hỗ trợ AWS managed key và customer managed key để mã hóa dữ liệu. Lưu ý tùy chọn `KmsKeyId` để chỉ định customer managed key không có sẵn khi bạn dùng launch configuration. Để chỉ định customer managed key, hãy dùng launch template thay thế. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md). Để biết cách tạo, lưu trữ và quản lý AWS KMS encryption key, xem [AWS Key Management Service Developer Guide](https://docs.aws.amazon.com/kms/latest/developerguide/).

Bạn cũng có thể cấu hình một customer managed key trong EBS-backed AMI trước khi thiết lập launch template hoặc launch configuration, hoặc dùng encryption by default để bắt buộc mã hóa các EBS volume mới và các bản sao snapshot bạn tạo. Để biết thêm, xem [Use encryption with EBS-backed AMIs](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/AMIEncryption.html) trong *Amazon EC2 User Guide* và [Encryption by default](https://docs.aws.amazon.com/ebs/latest/userguide/encryption-by-default.html) trong *Amazon EBS User Guide*.

> **Note**
> Để biết cách thiết lập key policy cần thiết để launch Auto Scaling instance khi bạn dùng customer managed key để mã hóa, xem [Required AWS KMS key policy for use with encrypted volumes](12-03-01-key-policy-requirements-EBS-encryption.md).

**💡 Giải thích thêm**

Ba cách để EBS volume của Auto Scaling instance được mã hóa bằng customer managed key, theo trang này:

1. Chỉ định `KmsKeyId` trong **launch template** (launch configuration **không** có tùy chọn này).
2. Cấu hình customer managed key ngay trong EBS-backed AMI.
3. Bật encryption by default.

Dùng customer managed key → còn phải sửa key policy (trang con 12-03-01).

---

## 2. Tài nguyên liên quan

**📘 Theo docs AWS**

Về hướng dẫn bảo vệ dữ liệu do Amazon EBS cung cấp, xem [Data protection in Amazon Elastic Block Store](https://docs.aws.amazon.com/ebs/latest/userguide/data-protection.html) trong *Amazon EBS User Guide*.

---

## 3. Các trang con

- [12-03-01 — AWS KMS key policy for use with encrypted volumes](12-03-01-key-policy-requirements-EBS-encryption.md)
