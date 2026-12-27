# Using source function ARN to control function access behavior

> Nguồn: **AWS Lambda Developer Guide — Using source function ARN to control function access behavior**
> <https://docs.aws.amazon.com/lambda/latest/dg/permissions-source-function-arn.html>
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

Code Lambda Event Function thường gửi API request tới các AWS service khác. Để thực hiện các request này, Lambda tạo một bộ credential tạm thời bằng cách assume execution role của function. Các credential này có sẵn dưới dạng biến môi trường trong lúc function được invoke. Khi làm việc với AWS SDK, bạn không cần cung cấp credential cho SDK trực tiếp trong code. Theo mặc định, credential provider chain lần lượt kiểm tra từng nơi bạn có thể đặt credential và chọn nơi đầu tiên có sẵn, thường là các biến môi trường (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` và `AWS_SESSION_TOKEN`).

Lambda chèn source function ARN vào ngữ cảnh credential nếu request là một AWS API request đến từ bên trong execution environment. Lambda cũng chèn source function ARN cho các AWS API request sau, do Lambda thực hiện thay mặt bạn bên ngoài execution environment:

| Service | Action | Lý do |
| --- | --- | --- |
| CloudWatch Logs | CreateLogGroup, CreateLogStream, PutLogEvents | Để lưu log vào một CloudWatch Logs log group |
| X-Ray | PutTraceSegments | Để gửi dữ liệu trace tới X-Ray |
| Amazon EFS | ClientMount | Để kết nối function với một Amazon Elastic File System (Amazon EFS) file system |

Các lời gọi AWS API khác mà Lambda thực hiện bên ngoài execution environment thay mặt bạn, dùng cùng execution role, không chứa source function ARN. Ví dụ về các lời gọi API bên ngoài execution environment như vậy gồm:

- Lời gọi tới AWS Key Management Service (AWS KMS) để tự động mã hóa và giải mã biến môi trường.
- Lời gọi tới Amazon Elastic Compute Cloud (Amazon EC2) để tạo elastic network interface (ENI) cho một function dùng VPC.
- Lời gọi tới các AWS service, như Amazon Simple Queue Service (Amazon SQS), để đọc từ một event source được thiết lập dưới dạng [event source mapping](03-08-03-00-invocation-eventsourcemapping.md).

Với source function ARN trong ngữ cảnh credential, bạn có thể xác minh một lời gọi tới tài nguyên của mình có đến từ code của một Lambda function cụ thể hay không. Để xác minh, dùng condition key `lambda:SourceFunctionArn` trong một IAM identity-based policy hoặc [service control policy (SCP)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html).

> **Lưu ý**
>
> Bạn không thể dùng condition key `lambda:SourceFunctionArn` trong resource-based policy.

Với condition key này trong identity-based policy hoặc SCP, bạn có thể hiện thực các biện pháp kiểm soát bảo mật cho các API action mà code function gọi tới AWS service khác. Việc này có một số ứng dụng bảo mật quan trọng, như giúp bạn xác định nguồn gốc của một vụ rò rỉ credential.

> **Lưu ý**
>
> Condition key `lambda:SourceFunctionArn` khác với các condition key `lambda:FunctionArn` và `aws:SourceArn`. Condition key `lambda:FunctionArn` chỉ áp dụng cho [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) và giúp định nghĩa event source có thể invoke những function nào. Condition key `aws:SourceArn` chỉ áp dụng cho các policy mà Lambda function là tài nguyên đích, và giúp định nghĩa những AWS service và tài nguyên nào khác có thể invoke function đó. Condition key `lambda:SourceFunctionArn` có thể áp dụng cho mọi identity-based policy hoặc SCP để định nghĩa các Lambda function cụ thể có quyền thực hiện các lời gọi AWS API cụ thể tới tài nguyên khác.

Để dùng `lambda:SourceFunctionArn` trong policy, đưa nó vào làm một condition với bất kỳ [ARN condition operator](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition_operators.html#Conditions_ARN) nào. Giá trị của key phải là một ARN hợp lệ.

Ví dụ, giả sử code Lambda function thực hiện một lời gọi `s3:PutObject` nhắm tới một Amazon S3 bucket cụ thể. Bạn có thể muốn chỉ cho phép một Lambda function cụ thể có quyền `s3:PutObject` vào bucket đó. Trong trường hợp này, execution role của function nên có một policy được gắn trông như sau:

**Ví dụ policy cấp cho một Event Function cụ thể quyền truy cập một tài nguyên Amazon S3**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ExampleSourceFunctionArn",
            "Effect": "Allow",
            "Action": "s3:PutObject",
            "Resource": "arn:aws:s3:::lambda_bucket/*",
            "Condition": {
                "ArnEquals": {
                    "lambda:SourceFunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:source_lambda"
                }
            }
        }
    ]
}
```

Policy này chỉ cho phép quyền `s3:PutObject` nếu nguồn là Lambda function có ARN `arn:aws:lambda:us-east-1:123456789012:function:source_lambda`. Policy này không cho phép quyền `s3:PutObject` với bất kỳ danh tính gọi nào khác. Điều này đúng ngay cả khi một function hoặc thực thể khác thực hiện lời gọi `s3:PutObject` với cùng execution role.

> **Lưu ý**
>
> Condition key `lambda:SourceFunctionARN` không hỗ trợ function version hoặc function alias của Lambda. Nếu bạn dùng ARN của một function version hoặc alias cụ thể, function sẽ không có quyền thực hiện action bạn chỉ định. Hãy đảm bảo dùng unqualified ARN của function, không có hậu tố version hoặc alias.

Bạn cũng có thể dùng `lambda:SourceFunctionArn` trong SCP. Ví dụ, giả sử bạn muốn hạn chế quyền truy cập bucket chỉ cho code của một Lambda function duy nhất hoặc cho các lời gọi từ một Amazon Virtual Private Cloud (VPC) cụ thể. SCP sau minh họa điều này.

**Ví dụ policy từ chối truy cập Amazon S3 trong các điều kiện cụ thể**

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Action": [
                "s3:*"
            ],
            "Resource": "arn:aws:s3:::lambda_bucket/*",
            "Effect": "Deny",
            "Condition": {
                "StringNotEqualsIfExists": {
                    "aws:SourceVpc": [
                        "vpc-12345678"
                    ]
                }
            }
        },
        {
            "Action": [
                "s3:*"
            ],
            "Resource": "arn:aws:s3:::lambda_bucket/*",
            "Effect": "Deny",
            "Condition": {
                "ArnNotEqualsIfExists": {
                    "lambda:SourceFunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:source_lambda"
                }
            }
        }
    ]
}
```

Policy này từ chối mọi S3 action trừ khi chúng đến từ một Lambda function cụ thể có ARN `arn:aws:lambda:*:123456789012:function:source_lambda`, hoặc trừ khi chúng đến từ VPC được chỉ định. Toán tử `StringNotEqualsIfExists` yêu cầu IAM chỉ xử lý condition này nếu key `aws:SourceVpc` có trong request. Tương tự, IAM chỉ xét toán tử `ArnNotEqualsIfExists` nếu `lambda:SourceFunctionArn` tồn tại.

**💡 Giải thích thêm**

Ba condition key dễ nhầm:

| Key | Trả lời câu hỏi |
| --- | --- |
| `lambda:SourceFunctionArn` | Lời gọi này có **đến từ** function X không? |
| `aws:SourceArn` | Tài nguyên nào đang **gọi vào** function? |
| `lambda:FunctionArn` | Event source mapping này gắn với function nào? |

**Cẩn thận với SCP mẫu.** Docs nói mẫu cho phép request từ function **hoặc** từ VPC. Nhưng mẫu dùng hai statement `Deny` riêng, và chỉ cần một statement khớp là request bị từ chối. Ngoài ra, theo quy tắc của IAM, toán tử `…IfExists` coi condition là **đúng** khi key không có trong request. Kết quả là request phải thỏa **cả hai** điều kiện mới qua được.

Để đúng ý "hoặc", gộp hai điều kiện vào một statement. Request chỉ bị từ chối khi sai cả hai:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Deny",
            "Action": "s3:*",
            "Resource": "arn:aws:s3:::lambda_bucket/*",
            "Condition": {
                "StringNotEqualsIfExists": {
                    "aws:SourceVpc": "vpc-12345678"
                },
                "ArnNotEqualsIfExists": {
                    "lambda:SourceFunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:source_lambda"
                }
            }
        }
    ]
}
```
