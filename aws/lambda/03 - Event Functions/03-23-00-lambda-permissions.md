# Managing permissions in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Managing permissions in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Bạn có thể dùng AWS Identity and Access Management (IAM) để quản lý quyền trong AWS Lambda. Có hai nhóm quyền chính cần cân nhắc khi làm việc với Lambda Event Function:

- Quyền mà Lambda function cần để thực hiện API action và truy cập các tài nguyên AWS khác
- Quyền mà các người dùng và thực thể AWS khác cần để truy cập Lambda function của bạn. Để biết thêm thông tin, xem [Granting other AWS entities access to your Event Functions](03-23-02-00-permissions-granting-access.md).

Lambda function thường cần truy cập các tài nguyên AWS khác và thực hiện nhiều thao tác API trên các tài nguyên đó. Ví dụ, bạn có thể có một Lambda function phản hồi một event bằng cách cập nhật các mục trong một Amazon DynamoDB database. Trong trường hợp này, function cần quyền truy cập database, cũng như quyền thêm hoặc cập nhật item trong database đó.

Bạn định nghĩa các quyền mà Lambda function cần trong một IAM role đặc biệt gọi là [execution role](03-23-01-00-lambda-intro-execution-role.md). Trong role này, bạn có thể gắn một policy định nghĩa mọi quyền mà function cần để truy cập các tài nguyên AWS khác và đọc từ event source. Mọi Lambda function phải có một execution role. Tối thiểu, execution role phải có quyền truy cập Amazon CloudWatch vì theo mặc định Lambda function ghi log vào CloudWatch Logs. Bạn có thể gắn [managed policy `AWSLambdaBasicExecutionRole`](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaBasicExecutionRole.html) vào execution role để đáp ứng yêu cầu này.

Để cho các AWS account, organization và service khác quyền truy cập tài nguyên Lambda của bạn, bạn có một số lựa chọn:

- Bạn có thể dùng [identity-based policy](03-23-02-01-00-access-control-identity-based.md) để cấp cho người dùng khác quyền truy cập tài nguyên Lambda. Identity-based policy có thể áp dụng trực tiếp cho người dùng, hoặc cho các group và role gắn với một người dùng.
- Bạn có thể dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) để cho các account và AWS service khác quyền truy cập tài nguyên Lambda. Khi một người dùng cố truy cập một tài nguyên Lambda, Lambda xét cả identity-based policy của người dùng và resource-based policy của tài nguyên. Khi một AWS service như Amazon Simple Storage Service (Amazon S3) gọi Lambda function, Lambda chỉ xét resource-based policy.
- Bạn có thể dùng mô hình [attribute-based access control (ABAC)](03-23-02-03-00-attribute-based-access-control.md) để kiểm soát quyền truy cập Lambda function. Với ABAC, bạn có thể gắn tag vào một Lambda function, truyền tag trong một số API request, hoặc gắn tag vào IAM principal thực hiện request. Chỉ định cùng các tag đó trong phần tử condition của một IAM policy để kiểm soát quyền truy cập function.

Trong AWS, thực hành tốt nhất là chỉ cấp các quyền cần thiết để thực hiện một tác vụ ([quyền least-privilege](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#grant-least-privilege)). Để hiện thực điều này trong Lambda, chúng tôi khuyến nghị bắt đầu với một [AWS managed policy](03-23-01-02-permissions-managed-policies.md). Bạn có thể dùng nguyên các managed policy này, hoặc lấy chúng làm điểm xuất phát để viết các policy riêng hạn chế hơn.

Để giúp bạn tinh chỉnh quyền theo hướng least-privilege, Lambda cung cấp thêm một số condition mà bạn có thể đưa vào policy. Để biết thêm thông tin, xem [Fine-tuning the Resources and Conditions sections of policies](03-23-02-04-lambda-api-permissions-ref.md).

Để biết thêm về IAM, xem *[IAM User Guide](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction.html)*.

**💡 Giải thích thêm**

Mỗi khi gặp lỗi `AccessDenied`, hãy hỏi trước: **ai đang gọi ai?**

| Tình huống | Quyền nằm ở đâu |
| --- | --- |
| Function gọi DynamoDB, S3… | **Execution role** của function |
| Lập trình viên tạo, sửa, invoke function | **Identity-based policy** gắn vào user hoặc role của họ |
| S3, SNS, API Gateway invoke function | **Resource-based policy** gắn vào function |
| Account khác invoke function | **Cả hai**: resource-based policy của function và identity-based policy bên account kia |

Ngoại lệ dễ nhầm: với event source mapping (SQS, Kinesis, DynamoDB Streams…), Lambda dùng **execution role** để đọc dữ liệu từ nguồn, nên quyền đọc phải nằm trong execution role.
