# Xử lý sự cố về danh tính và truy cập của Amazon Simple Queue Service (Troubleshooting Amazon Simple Queue Service identity and access)

> Nguồn: [Troubleshooting Amazon Simple Queue Service identity and access](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_troubleshoot.html)

Dùng thông tin sau để giúp bạn chẩn đoán và khắc phục các sự cố thường gặp khi làm việc với Amazon SQS và IAM.

## Tôi không được phép thực hiện một action trong Amazon SQS (I am not authorized to perform an action in Amazon SQS)

Nếu bạn nhận được lỗi rằng bạn không được phép thực hiện một action, các policy của bạn phải được cập nhật để cho phép bạn thực hiện action đó.

Lỗi ví dụ sau xảy ra khi user `mateojackson` cố dùng console để xem chi tiết về một resource giả định `my-example-widget` nhưng không có permission giả định `sqs:GetWidget`.

```
User: arn:aws:iam::123456789012:user/mateojackson is not authorized to perform: sqs:GetWidget on resource: my-example-widget
```

Trong trường hợp này, policy của Mateo phải được cập nhật để cho phép anh ấy truy cập resource `my-example-widget` bằng action `sqs:GetWidget`.

Nếu cần trợ giúp, hãy liên hệ quản trị viên AWS của bạn. Quản trị viên là người đã cung cấp cho bạn thông tin đăng nhập.

## Tôi không được phép thực hiện iam:PassRole (I am not authorized to perform iam:PassRole)

Nếu bạn nhận được lỗi rằng bạn không được phép thực hiện action `iam:PassRole`, các policy của bạn phải được cập nhật để cho phép bạn truyền (pass) một role cho Amazon SQS.

Một số AWS service cho phép bạn truyền một role hiện có cho service đó thay vì tạo service role hoặc service-linked role mới. Để làm điều này, bạn phải có permission truyền role cho service.

Lỗi ví dụ sau xảy ra khi một IAM user tên `marymajor` cố dùng console để thực hiện một action trong Amazon SQS. Tuy nhiên, action đó yêu cầu service phải có các permission được cấp bởi một service role. Mary không có permission truyền role cho service.

```
User: arn:aws:iam::123456789012:user/marymajor is not authorized to perform: iam:PassRole
```

Trong trường hợp này, policy của Mary phải được cập nhật để cho phép cô ấy thực hiện action `iam:PassRole`.

Nếu cần trợ giúp, hãy liên hệ quản trị viên AWS của bạn. Quản trị viên là người đã cung cấp cho bạn thông tin đăng nhập.

## Tôi muốn cho phép người bên ngoài AWS account của tôi truy cập các resource Amazon SQS của tôi (I want to allow people outside of my AWS account to access my Amazon SQS resources)

Bạn có thể tạo một role mà user ở account khác hoặc người bên ngoài organization của bạn có thể dùng để truy cập resource của bạn. Bạn có thể chỉ định ai được tin tưởng để assume role. Với các service hỗ trợ resource-based policy hoặc access control list (ACL), bạn có thể dùng các policy đó để cấp cho người khác quyền truy cập resource của bạn.

Để tìm hiểu thêm, tham khảo:

- Để biết Amazon SQS có hỗ trợ các tính năng này không, xem [How Amazon Simple Queue Service works with IAM](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/security_iam_service-with-iam.html).
- Để tìm hiểu cách cấp quyền truy cập resource giữa các AWS account mà bạn sở hữu, xem [Providing access to an IAM user in another AWS account that you own](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_aws-accounts.html) trong *IAM User Guide*.
- Để tìm hiểu cách cấp quyền truy cập resource cho AWS account của bên thứ ba, xem [Providing access to AWS accounts owned by third parties](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_third-party.html) trong *IAM User Guide*.
- Để tìm hiểu cách cấp quyền truy cập qua identity federation, xem [Providing access to externally authenticated users (identity federation)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_common-scenarios_federated-users.html) trong *IAM User Guide*.
- Để tìm hiểu sự khác nhau giữa dùng role và dùng resource-based policy cho truy cập cross-account, xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html) trong *IAM User Guide*.

## Tôi muốn mở khóa queue của tôi (I want to unlock my queue)

Nếu AWS account của bạn thuộc một organization, các AWS Organizations policy có thể chặn bạn truy cập các resource Amazon SQS. Theo mặc định, AWS Organizations policy không chặn bất kỳ request nào tới Amazon SQS. Tuy nhiên, hãy đảm bảo các AWS Organizations policy của bạn không bị cấu hình để chặn truy cập tới Amazon SQS queue. Để xem hướng dẫn kiểm tra các AWS Organizations policy, xem [Listing all policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_info-operations.html#list-all-pols-in-org) trong *AWS Organizations User Guide*.

Ngoài ra, nếu bạn cấu hình sai queue policy của một member account khiến mọi user bị từ chối truy cập Amazon SQS queue, bạn có thể mở khóa queue bằng cách khởi chạy một privileged session (phiên đặc quyền) cho member account trong IAM. Sau khi khởi chạy privileged session, bạn có thể xóa queue policy cấu hình sai để lấy lại quyền truy cập queue. Để biết thêm thông tin, xem [Perform a privileged task on an AWS Organizations member account](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user-privileged-task.html) trong *IAM User Guide*.
