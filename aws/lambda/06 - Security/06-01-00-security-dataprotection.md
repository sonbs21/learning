# Data protection in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Data protection in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-dataprotection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Mã hóa khi truyền](#1-mã-hóa-khi-truyền)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
>
> Các chi tiết về mã hóa trong chủ đề này, gồm cả mã hóa environment variable, mô tả Lambda Event Functions. Về mã hóa của Lambda Web Functions, xem [Encryption at rest for Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-encryption.html).

[Mô hình trách nhiệm chung](https://aws.amazon.com/compliance/shared-responsibility-model/) của AWS áp dụng cho việc bảo vệ dữ liệu trong AWS Lambda. Như mô tả trong mô hình này, AWS chịu trách nhiệm bảo vệ hạ tầng toàn cầu chạy toàn bộ AWS Cloud. Bạn chịu trách nhiệm duy trì quyền kiểm soát với nội dung của mình được lưu trữ trên hạ tầng này. Bạn cũng chịu trách nhiệm về các tác vụ cấu hình bảo mật và quản lý cho các dịch vụ AWS mà bạn dùng. Để biết thêm về quyền riêng tư dữ liệu, xem [Data Privacy FAQ](https://aws.amazon.com/compliance/data-privacy-faq/). Để biết thông tin về bảo vệ dữ liệu ở châu Âu, xem [General Data Protection Regulation (GDPR) Center](https://aws.amazon.com/compliance/gdpr-center/).

Vì mục đích bảo vệ dữ liệu, chúng tôi khuyến nghị bạn bảo vệ thông tin xác thực của AWS account và thiết lập từng người dùng riêng bằng AWS IAM Identity Center hoặc AWS Identity and Access Management (IAM). Bằng cách đó, mỗi người dùng chỉ được cấp các quyền cần thiết để hoàn thành công việc của mình. Chúng tôi cũng khuyến nghị bạn bảo mật dữ liệu theo các cách sau:

- Dùng xác thực đa yếu tố (MFA) với mỗi account.
- Dùng SSL/TLS để giao tiếp với tài nguyên AWS. Chúng tôi yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Thiết lập ghi log API và hoạt động người dùng bằng AWS CloudTrail. Để biết thông tin về việc dùng CloudTrail trail để ghi lại hoạt động AWS, xem [Working with CloudTrail trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-trails.html) trong *AWS CloudTrail User Guide*.
- Dùng các giải pháp mã hóa của AWS, cùng với mọi biện pháp kiểm soát bảo mật mặc định trong các dịch vụ AWS.
- Dùng các dịch vụ bảo mật được quản lý nâng cao như Amazon Macie, dịch vụ hỗ trợ phát hiện và bảo mật dữ liệu nhạy cảm lưu trong Amazon S3.
- Nếu bạn cần các module mật mã được xác nhận FIPS 140-3 khi truy cập AWS qua giao diện dòng lệnh hoặc API, hãy dùng một FIPS endpoint. Để biết thêm về các FIPS endpoint có sẵn, xem [Federal Information Processing Standard (FIPS) 140-3](https://aws.amazon.com/compliance/fips/).

Chúng tôi đặc biệt khuyến nghị bạn không bao giờ đặt thông tin bí mật hoặc nhạy cảm, như địa chỉ email của khách hàng, vào tag hoặc các trường văn bản tự do như trường **Name**. Điều này bao gồm cả khi bạn làm việc với Lambda hoặc các dịch vụ AWS khác bằng console, API, AWS CLI hoặc AWS SDK. Mọi dữ liệu bạn nhập vào tag hoặc các trường văn bản tự do dùng cho tên có thể được dùng cho log thanh toán hoặc chẩn đoán. Nếu bạn cung cấp một URL tới một server bên ngoài, chúng tôi đặc biệt khuyến nghị bạn không đưa thông tin xác thực vào URL để xác thực request tới server đó.

**Các trang con**

- [Data encryption at rest for AWS Lambda](06-01-01-security-encryption-at-rest.md)

## 1. Mã hóa khi truyền

**📘 Theo docs AWS**

Các Lambda API endpoint chỉ hỗ trợ kết nối bảo mật qua HTTPS. Khi bạn quản lý tài nguyên Lambda bằng AWS Management Console, AWS SDK hoặc Lambda API, mọi giao tiếp đều được mã hóa bằng Transport Layer Security (TLS). Để xem danh sách đầy đủ các API endpoint, xem [AWS Regions and endpoints](https://docs.aws.amazon.com/general/latest/gr/rande.html) trong AWS General Reference.

Khi bạn [kết nối function với một file system](../03%20-%20Event%20Functions/03-07-13-00-configuration-filesystem.md), Lambda dùng mã hóa khi truyền cho mọi kết nối. Để biết thêm thông tin, xem [Data encryption in Amazon EFS](https://docs.aws.amazon.com/efs/latest/ug/encryption.html) trong *Amazon Elastic File System User Guide*.

Khi bạn dùng [environment variable](../03%20-%20Event%20Functions/03-07-08-00-configuration-envvars.md), bạn có thể bật các console encryption helper để dùng mã hóa phía client nhằm bảo vệ environment variable khi truyền. Để biết thêm thông tin, xem [Securing Lambda environment variables](../03%20-%20Event%20Functions/03-07-08-01-configuration-envvars-encryption.md).

**💡 Giải thích thêm**

- **Mã hóa khi truyền** (in transit): bảo vệ dữ liệu lúc đang đi trên mạng. Trang này nói về loại đó.
- **Mã hóa khi lưu trữ** (at rest): bảo vệ dữ liệu đang nằm trên đĩa. Xem trang con ở trên.
