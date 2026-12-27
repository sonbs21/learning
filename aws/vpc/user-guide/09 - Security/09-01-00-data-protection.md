# Ensure data protection in Amazon Virtual Private Cloud

> Nguồn: **Amazon VPC User Guide — Ensure data protection in Amazon Virtual Private Cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/data-protection.html>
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

[Shared responsibility model](https://aws.amazon.com/compliance/shared-responsibility-model/) của AWS áp dụng cho việc bảo vệ dữ liệu trong Amazon Virtual Private Cloud. Như mô tả trong mô hình này, AWS chịu trách nhiệm bảo vệ hạ tầng toàn cầu chạy toàn bộ AWS Cloud. Bạn chịu trách nhiệm duy trì quyền kiểm soát nội dung của mình được lưu trữ trên hạ tầng này. Bạn cũng chịu trách nhiệm về cấu hình bảo mật và các tác vụ quản lý của những dịch vụ AWS bạn dùng. Để biết thêm về quyền riêng tư dữ liệu, xem [Data Privacy FAQ](https://aws.amazon.com/compliance/data-privacy-faq/). Để biết về bảo vệ dữ liệu ở châu Âu, xem [General Data Protection Regulation (GDPR) Center](https://aws.amazon.com/compliance/gdpr-center/).

Vì mục đích bảo vệ dữ liệu, AWS khuyến nghị bạn bảo vệ credential của tài khoản AWS và thiết lập từng user riêng bằng AWS IAM Identity Center hoặc AWS Identity and Access Management (IAM). Như vậy, mỗi user chỉ được cấp các quyền cần thiết để hoàn thành công việc của mình. AWS cũng khuyến nghị bạn bảo vệ dữ liệu theo các cách sau:

- Dùng multi-factor authentication (MFA) với mỗi tài khoản.
- Dùng SSL/TLS để giao tiếp với tài nguyên AWS. AWS yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Thiết lập ghi log API và hoạt động của user bằng AWS CloudTrail. Để biết cách dùng CloudTrail trail để ghi lại các hoạt động AWS, xem [Working with CloudTrail trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-trails.html) trong *AWS CloudTrail User Guide*.
- Dùng các giải pháp mã hóa của AWS, cùng với mọi biện pháp kiểm soát bảo mật mặc định trong các dịch vụ AWS.
- Dùng các dịch vụ bảo mật được quản lý nâng cao như Amazon Macie, giúp phát hiện và bảo vệ dữ liệu nhạy cảm lưu trong Amazon S3.
- Nếu bạn cần các module mật mã được xác thực FIPS 140-3 khi truy cập AWS qua giao diện dòng lệnh hoặc API, dùng FIPS endpoint. Để biết thêm về các FIPS endpoint có sẵn, xem [Federal Information Processing Standard (FIPS) 140-3](https://aws.amazon.com/compliance/fips/).

AWS đặc biệt khuyến nghị bạn không bao giờ đưa thông tin bí mật hoặc nhạy cảm, chẳng hạn địa chỉ email của khách hàng, vào tag hoặc các ô văn bản tự do như ô **Name**. Điều này gồm cả khi bạn làm việc với Amazon VPC hoặc các dịch vụ AWS khác bằng console, API, AWS CLI hoặc AWS SDK. Mọi dữ liệu bạn nhập vào tag hoặc ô văn bản tự do dùng cho tên có thể được dùng cho billing log hoặc diagnostic log. Nếu bạn cung cấp URL tới một server bên ngoài, AWS đặc biệt khuyến nghị bạn không đưa thông tin credential vào URL để xác thực request tới server đó.

**Các chủ đề**
