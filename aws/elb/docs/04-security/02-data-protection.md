# Bảo vệ dữ liệu trong Elastic Load Balancing

> Nguồn: [Data protection in Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/data-protection.html)

[Mô hình trách nhiệm chung](https://aws.amazon.com/compliance/shared-responsibility-model/) áp dụng cho việc bảo vệ dữ liệu trong ELB: AWS bảo vệ hạ tầng toàn cầu chạy AWS Cloud; **bạn** chịu trách nhiệm kiểm soát nội dung được lưu trên hạ tầng đó, cũng như cấu hình và quản lý bảo mật cho các dịch vụ AWS bạn dùng. Xem thêm [Data Privacy FAQ](https://aws.amazon.com/compliance/data-privacy-faq/) và (với châu Âu) [GDPR Center](https://aws.amazon.com/compliance/gdpr-center/).

Để bảo vệ dữ liệu, AWS khuyến nghị bảo vệ thông tin đăng nhập tài khoản và tạo người dùng riêng bằng **AWS IAM Identity Center** hoặc **IAM**, mỗi người chỉ được cấp quyền cần cho công việc của họ. Ngoài ra:

1. Dùng **MFA (xác thực đa yếu tố)** cho mọi tài khoản.
2. Dùng **SSL/TLS** để giao tiếp với tài nguyên AWS. **Bắt buộc TLS 1.2, khuyến nghị TLS 1.3.**
3. Bật ghi log API và hoạt động người dùng bằng **AWS CloudTrail** — xem [Working with CloudTrail trails](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-trails.html).
4. Dùng các giải pháp mã hóa của AWS cùng mọi kiểm soát bảo mật mặc định trong dịch vụ AWS.
5. Dùng dịch vụ bảo mật managed nâng cao như **Amazon Macie** — giúp phát hiện và bảo vệ dữ liệu nhạy cảm lưu trong Amazon S3.
6. Nếu cần module mã hóa được kiểm định **FIPS 140-3** khi truy cập AWS qua CLI/API, hãy dùng **FIPS endpoint** — xem [FIPS 140-3](https://aws.amazon.com/compliance/fips/).

> ⚠️ AWS **đặc biệt khuyến nghị không bao giờ** đưa thông tin bí mật hoặc nhạy cảm (ví dụ email khách hàng) vào **tag** hoặc các trường văn bản tự do như trường **Name** — dù qua Console, API, AWS CLI hay SDK. Dữ liệu nhập vào tag hoặc trường tên có thể được dùng cho log billing hoặc log chẩn đoán. Nếu cung cấp URL tới server bên ngoài, **không đưa thông tin đăng nhập vào URL**.

## Mã hóa khi lưu trữ (Encryption at rest)

- Nếu bật **server-side encryption với khóa do S3 quản lý (SSE-S3)** cho S3 bucket chứa **access log** của ELB, ELB sẽ **tự động mã hóa** từng file access log trước khi lưu vào bucket, và **giải mã** khi bạn truy cập.
- Mỗi file log được mã hóa bằng **một khóa riêng**, khóa này lại được mã hóa bằng một **KMS key được xoay vòng (rotate) định kỳ**.

## Mã hóa khi truyền (Encryption in transit)

- ELB giúp xây dựng ứng dụng bảo mật dễ hơn bằng cách **kết thúc (terminate) traffic HTTPS và TLS** từ client ngay tại load balancer → EC2 instance **không phải xử lý TLS termination**.
- Khi cấu hình **secure listener**, bạn chỉ định **cipher suite** và **phiên bản protocol** ứng dụng hỗ trợ, cùng **server certificate** để cài lên load balancer.
- Quản lý certificate bằng **AWS Certificate Manager (ACM)** hoặc **IAM**.
- Secure listener theo loại load balancer:
  - **Application Load Balancer:** HTTPS listener
  - **Network Load Balancer:** TLS listener
  - **Classic Load Balancer:** cả HTTPS và TLS listener
