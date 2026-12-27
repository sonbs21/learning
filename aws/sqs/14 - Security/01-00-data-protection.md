# Bảo vệ dữ liệu trong Amazon SQS (Data protection in Amazon SQS)

> Nguồn: [Data protection in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/data-protection.html)

[Mô hình trách nhiệm chung (shared responsibility model)](https://aws.amazon.com/compliance/shared-responsibility-model/) của AWS áp dụng cho việc bảo vệ dữ liệu trong Amazon Simple Queue Service. Như mô tả trong mô hình này, AWS chịu trách nhiệm bảo vệ hạ tầng toàn cầu chạy toàn bộ AWS Cloud. Bạn chịu trách nhiệm duy trì quyền kiểm soát đối với nội dung của bạn được lưu trữ trên hạ tầng này. Bạn cũng chịu trách nhiệm về cấu hình bảo mật và các tác vụ quản lý cho các AWS service mà bạn sử dụng. Để biết thêm thông tin về quyền riêng tư dữ liệu, xem [Data Privacy FAQ](https://aws.amazon.com/compliance/data-privacy-faq/). Để biết thông tin về bảo vệ dữ liệu ở châu Âu, xem [General Data Protection Regulation (GDPR) Center](https://aws.amazon.com/compliance/gdpr-center/).

Vì mục đích bảo vệ dữ liệu, chúng tôi khuyến nghị bạn bảo vệ thông tin xác thực (credentials) của AWS account và thiết lập từng user riêng lẻ bằng AWS IAM Identity Center hoặc AWS Identity and Access Management (IAM). Bằng cách đó, mỗi user chỉ được cấp những permission cần thiết để hoàn thành công việc của họ. Chúng tôi cũng khuyến nghị bạn bảo vệ dữ liệu theo các cách sau:

- Dùng xác thực đa yếu tố (multi-factor authentication – MFA) cho mỗi account.
- Dùng SSL/TLS để giao tiếp với các AWS resource. Chúng tôi yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Thiết lập ghi log API và hoạt động của user bằng AWS CloudTrail. Để biết thông tin về việc dùng CloudTrail trail để ghi lại các hoạt động AWS, xem [Working with CloudTrail trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-trails.html) trong *AWS CloudTrail User Guide*.
- Dùng các giải pháp mã hóa của AWS, cùng với tất cả các cơ chế kiểm soát bảo mật mặc định trong các AWS service.
- Dùng các managed security service nâng cao như Amazon Macie, giúp phát hiện và bảo vệ dữ liệu nhạy cảm được lưu trong Amazon S3.
- Nếu bạn cần các module mã hóa đã được xác thực FIPS 140-3 khi truy cập AWS qua giao diện dòng lệnh hoặc API, hãy dùng FIPS endpoint. Để biết thêm thông tin về các FIPS endpoint hiện có, xem [Federal Information Processing Standard (FIPS) 140-3](https://aws.amazon.com/compliance/fips/).

Chúng tôi đặc biệt khuyến nghị bạn không bao giờ đưa thông tin bí mật hoặc nhạy cảm, chẳng hạn địa chỉ email của khách hàng, vào tag hoặc các trường văn bản tự do (free-form text field) như trường **Name**. Điều này áp dụng cả khi bạn làm việc với Amazon SQS hoặc các AWS service khác qua console, API, AWS CLI, hay AWS SDK. Mọi dữ liệu bạn nhập vào tag hoặc các trường văn bản tự do dùng làm tên đều có thể được dùng cho log thanh toán (billing) hoặc log chẩn đoán (diagnostic). Nếu bạn cung cấp URL tới một server bên ngoài, chúng tôi đặc biệt khuyến nghị bạn không đưa thông tin credentials vào URL để xác thực request tới server đó.

Các phần sau cung cấp thông tin về bảo vệ dữ liệu trong Amazon SQS.

**Các chủ đề (Topics)**

- [Data encryption](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-data-encryption.html)
- [Internetwork traffic privacy](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html)
- [Using dual-stack endpoints for connectivity](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-dual-stack.html)
