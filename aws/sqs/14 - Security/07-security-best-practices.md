# Các best practice bảo mật cho Amazon SQS (Amazon SQS security best practices)

> Nguồn: [Amazon SQS security best practices](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-security-best-practices.html)

AWS cung cấp nhiều tính năng bảo mật cho Amazon SQS, mà bạn nên rà soát trong bối cảnh security policy của riêng mình. Sau đây là các best practice bảo mật mang tính phòng ngừa (preventative) cho Amazon SQS.

> **Lưu ý (Note)**
>
> Hướng dẫn triển khai cụ thể được đưa ra cho các trường hợp sử dụng và cách triển khai phổ biến. Chúng tôi khuyên bạn xem các best practice này trong bối cảnh trường hợp sử dụng, kiến trúc và mô hình mối đe dọa (threat model) cụ thể của bạn.

## Đảm bảo queue không bị truy cập công khai (Make sure that queues aren't publicly accessible)

Trừ khi bạn thực sự cần bất kỳ ai trên internet có thể đọc hoặc ghi vào Amazon SQS queue, bạn nên đảm bảo queue không bị truy cập công khai (truy cập bởi mọi người trên thế giới hoặc bởi bất kỳ AWS user nào đã xác thực).

- Tránh tạo policy có `Principal` được đặt thành `""`.
- Tránh dùng ký tự đại diện (`*`). Thay vào đó, hãy chỉ định cụ thể một hoặc nhiều user.

> **Ghi chú của người dịch:** `Principal` đặt thành `""` (chuỗi rỗng) trong bản gốc nhiều khả năng là lỗi hiển thị của `"*"` — trường hợp nguy hiểm thực sự là `"Principal": "*"` (hoặc `{"AWS": "*"}`) trong một statement `Allow` không có condition giới hạn.

## Áp dụng truy cập least-privilege (Implement least-privilege access)

Khi cấp permission, bạn quyết định ai nhận chúng, permission áp dụng cho queue nào, và các API action cụ thể muốn cho phép trên các queue đó. Áp dụng least privilege quan trọng để giảm rủi ro bảo mật và giảm tác động của lỗi hoặc ý đồ xấu.

Tuân theo lời khuyên bảo mật tiêu chuẩn là cấp quyền tối thiểu. Nghĩa là chỉ cấp những permission cần thiết để thực hiện một tác vụ cụ thể. Bạn có thể áp dụng điều này bằng cách kết hợp nhiều security policy.

Amazon SQS dùng mô hình producer-consumer, cần ba loại quyền truy cập của user account:

- **Administrator (quản trị viên)** – Quyền tạo, sửa và xóa queue. Administrator cũng kiểm soát queue policy.
- **Producer** – Quyền gửi message tới queue.
- **Consumer** – Quyền nhận và xóa message từ queue.

Để biết thêm thông tin, xem các phần sau:

- [Identity and access management in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security-iam.html)
- [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html)
- [Using custom policies with the Amazon SQS Access Policy Language](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies.html)

## Dùng IAM role cho ứng dụng và AWS service cần truy cập Amazon SQS (Use IAM roles for applications and AWS services which require Amazon SQS access)

Để ứng dụng hoặc AWS service như Amazon EC2 truy cập Amazon SQS queue, chúng phải dùng AWS credentials hợp lệ trong AWS API request. Vì các credentials này không được xoay vòng (rotate) tự động, bạn không nên lưu AWS credentials trực tiếp trong ứng dụng hoặc EC2 instance.

Bạn nên dùng IAM role để quản lý credentials tạm thời cho ứng dụng hoặc service cần truy cập Amazon SQS. Khi dùng role, bạn không phải phân phát credentials dài hạn (như username, password và access key) tới EC2 instance hoặc AWS service như AWS Lambda. Thay vào đó, role cung cấp permission tạm thời mà ứng dụng có thể dùng khi gọi tới các AWS resource khác.

Để biết thêm thông tin, xem [IAM Roles](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) và [Common Scenarios for Roles: Users, Applications, and Services](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios.html) trong *IAM User Guide*.

## Áp dụng mã hóa phía server (Implement server-side encryption)

Để giảm thiểu vấn đề rò rỉ dữ liệu, hãy dùng mã hóa khi lưu trữ (encryption at rest) để mã hóa message bằng một key được lưu ở vị trí khác với nơi lưu message. Mã hóa phía server (SSE) cung cấp mã hóa dữ liệu khi lưu trữ. Amazon SQS mã hóa dữ liệu ở cấp message khi lưu trữ, và giải mã message cho bạn khi bạn truy cập chúng. SSE dùng các key được quản lý trong AWS Key Management Service. Miễn là bạn xác thực request và có quyền truy cập, việc truy cập queue được mã hóa và không mã hóa không có gì khác biệt.

Để biết thêm thông tin, xem [Encryption at rest in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-server-side-encryption.html) và [Amazon SQS Key management](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-key-management.html).

## Bắt buộc mã hóa dữ liệu khi truyền (Enforce encryption of data in transit)

Không có HTTPS (TLS), một kẻ tấn công trên mạng có thể nghe lén hoặc thao túng lưu lượng mạng, bằng các kiểu tấn công như man-in-the-middle. Chỉ cho phép kết nối được mã hóa qua HTTPS (TLS) bằng condition [`aws:SecureTransport`](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html#Conditions_Boolean) trong queue policy để buộc request dùng SSL.

> **Ghi chú của người dịch:** xem statement mẫu `DenyUnsecureTransport` trong trang [Access management for encrypted Amazon SQS queues with least privilege policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-least-privilege-policy.html#sqs-encryption-in-transit) (file `02-05-03-07-02` trong thư mục này).

## Cân nhắc dùng VPC endpoint để truy cập Amazon SQS (Consider using VPC endpoints to access Amazon SQS)

Nếu bạn có các queue cần tương tác được nhưng tuyệt đối không được lộ ra internet, hãy dùng VPC endpoint để giới hạn quyền truy cập queue chỉ cho các host trong một VPC cụ thể. Bạn có thể dùng queue policy để kiểm soát truy cập tới queue từ các Amazon VPC endpoint cụ thể hoặc từ các VPC cụ thể.

Amazon SQS VPC endpoint cung cấp hai cách để kiểm soát truy cập tới message:

- Bạn có thể kiểm soát các request, user hoặc group được phép đi qua một VPC endpoint cụ thể.
- Bạn có thể kiểm soát VPC hoặc VPC endpoint nào có quyền truy cập queue bằng queue policy.

Để biết thêm thông tin, xem [Amazon Virtual Private Cloud endpoints for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html#sqs-vpc-endpoints) và [Creating an Amazon VPC endpoint policy for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html#sqs-vpc-endpoint-policy).
