# Using service-linked roles for Lambda

> Nguồn: **AWS Lambda Developer Guide — Using service-linked roles for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/using-service-linked-roles.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền của service-linked role cho Lambda](#1-quyền-của-service-linked-role-cho-lambda)
2. [Tạo service-linked role cho Lambda](#2-tạo-service-linked-role-cho-lambda)
3. [Sửa service-linked role cho Lambda](#3-sửa-service-linked-role-cho-lambda)
4. [Xóa service-linked role cho Lambda](#4-xóa-service-linked-role-cho-lambda)
5. [Các Region hỗ trợ service-linked role của Lambda](#5-các-region-hỗ-trợ-service-linked-role-của-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda dùng các [service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_terms-and-concepts.html#iam-term-service-linked-role) của AWS Identity and Access Management (IAM). Một service-linked role là một loại IAM role đặc biệt được liên kết trực tiếp với Lambda. Các service-linked role được Lambda định nghĩa sẵn và bao gồm các quyền mà dịch vụ cần để gọi các dịch vụ AWS khác thay mặt bạn.

Lambda định nghĩa các quyền của service-linked role, và chỉ Lambda mới có thể assume các role đó. Các quyền được định nghĩa gồm trust policy và permissions policy, và permissions policy đó không thể gắn vào bất kỳ IAM entity nào khác.

Bạn chỉ có thể xóa một service-linked role sau khi đã xóa các tài nguyên liên quan của nó. Điều này bảo vệ tài nguyên Lambda của bạn vì bạn không thể vô tình gỡ quyền truy cập các tài nguyên đó.

Để biết thông tin về các dịch vụ khác hỗ trợ service-linked role, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) và tìm các dịch vụ có **Yes** trong cột **Service-linked roles**. Chọn một **Yes** có link để xem tài liệu về service-linked role của dịch vụ đó.

**💡 Giải thích thêm**

| | Execution role | Service-linked role |
| --- | --- | --- |
| Ai định nghĩa quyền | Bạn | Lambda |
| Ai dùng | Function của bạn khi chạy | Chính dịch vụ Lambda |
| Sửa quyền được không | Được | Không |

Trang này chỉ liên quan tới bạn nếu bạn dùng **Lambda capacity provider** (chạy function trên EC2 instance do Lambda quản lý). Function thông thường không cần role này.

## 1. Quyền của service-linked role cho Lambda

**📘 Theo docs AWS**

Lambda dùng service-linked role có tên **AWSServiceRoleForLambda**. Service-linked role này tin cậy các dịch vụ sau để assume role:

- `lambda.amazonaws.com`

Permissions policy của role, có tên AWSLambdaServiceRolePolicy, cho phép Lambda thực hiện các action sau trên các tài nguyên được chỉ định:

- Action: `ec2:TerminateInstances` trên `arn:aws:ec2:*:*:instance/*` với điều kiện `ec2:ManagedResourceOperator` bằng `scaler.lambda.amazonaws.com`
- Action: `ec2:DescribeInstanceStatus` và `ec2:DescribeInstances` trên `*`

Bạn phải cấu hình quyền để cho phép người dùng, nhóm hoặc role tạo, sửa hoặc xóa một service-linked role. Để biết thêm thông tin, xem [Service-linked role permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#service-linked-role-permissions) trong *IAM User Guide*.

Để xem các cập nhật về managed policy, xem [Lambda managed policies](06-03-03-security-iam-awsmanpol.md).

**💡 Giải thích thêm**

Danh sách ở đây ngắn hơn danh sách trên trang [AWS managed policies](06-03-03-security-iam-awsmanpol.md). Trang đó còn liệt kê các quyền mô tả và xóa network interface cho Lambda network connector. Muốn biết quyền thực tế, hãy xem trực tiếp policy trong IAM.

## 2. Tạo service-linked role cho Lambda

**📘 Theo docs AWS**

Bạn không cần tạo service-linked role thủ công. Khi bạn tạo một Lambda capacity provider trong AWS Management Console, AWS CLI hoặc AWS API, Lambda tạo service-linked role cho bạn.

Nếu bạn xóa service-linked role này rồi cần tạo lại, bạn có thể dùng cùng quy trình đó để tạo lại role trong account. Khi bạn tạo một Lambda capacity provider, Lambda lại tạo service-linked role cho bạn.

Bạn cũng có thể dùng IAM console để tạo một service-linked role với use case **AWSServiceRoleForLambda**. Trong AWS CLI hoặc AWS API, tạo một service-linked role với service name `lambda.amazonaws.com`. Để biết thêm thông tin, xem [Creating a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#create-service-linked-role) trong *IAM User Guide*. Nếu bạn xóa service-linked role này, bạn có thể dùng cùng quy trình này để tạo lại role.

## 3. Sửa service-linked role cho Lambda

**📘 Theo docs AWS**

Lambda không cho phép bạn sửa service-linked role AWSServiceRoleForLambda. Sau khi tạo một service-linked role, bạn không thể đổi tên role vì nhiều thực thể có thể tham chiếu tới nó. Tuy nhiên, bạn có thể sửa phần mô tả của role bằng IAM. Để biết thêm thông tin, xem [Editing a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#edit-service-linked-role) trong *IAM User Guide*.

## 4. Xóa service-linked role cho Lambda

**📘 Theo docs AWS**

Nếu bạn không còn cần dùng một tính năng hoặc dịch vụ yêu cầu service-linked role, chúng tôi khuyến nghị bạn xóa role đó. Như vậy bạn không có một thực thể không dùng tới mà không được giám sát hoặc bảo trì. Tuy nhiên, bạn phải dọn dẹp các tài nguyên của service-linked role trước khi có thể xóa nó thủ công.

> **Lưu ý**
>
> Nếu dịch vụ Lambda đang dùng role khi bạn cố xóa các tài nguyên, việc xóa có thể thất bại. Nếu điều đó xảy ra, hãy chờ vài phút rồi thử lại.

Để xóa các tài nguyên Lambda được AWSServiceRoleForLambda sử dụng, làm theo:

1. Xóa mọi Lambda capacity provider khỏi account. Bạn có thể làm việc này bằng Lambda console, CLI hoặc API.
2. Xác minh rằng không còn Lambda capacity provider nào trong account trước khi thử xóa service-linked role.

**Xóa service-linked role thủ công bằng IAM**

Dùng IAM console, AWS CLI hoặc AWS API để xóa service-linked role AWSServiceRoleForLambda. Để biết thêm thông tin, xem [Deleting a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#delete-service-linked-role) trong *IAM User Guide*.

## 5. Các Region hỗ trợ service-linked role của Lambda

**📘 Theo docs AWS**

Lambda không hỗ trợ dùng service-linked role ở mọi Region có dịch vụ này. AWSServiceRoleForLambda được hỗ trợ ở các Region sau.

| Tên Region | Mã Region | Hỗ trợ trong Lambda |
| --- | --- | --- |
| US East (N. Virginia) | us-east-1 | Có |
| US East (Ohio) | us-east-2 | Có |
| US West (N. California) | us-west-1 | Có |
| US West (Oregon) | us-west-2 | Có |
| Africa (Cape Town) | af-south-1 | Không |
| Asia Pacific (Hong Kong) | ap-east-1 | Có |
| Asia Pacific (Jakarta) | ap-southeast-3 | Có |
| Asia Pacific (Bangkok) | ap-southeast-7 | Có |
| Asia Pacific (Mumbai) | ap-south-1 | Có |
| Asia Pacific (Osaka) | ap-northeast-3 | Không |
| Asia Pacific (Seoul) | ap-northeast-2 | Không |
| Asia Pacific (Singapore) | ap-southeast-1 | Có |
| Asia Pacific (Sydney) | ap-southeast-2 | Có |
| Asia Pacific (Tokyo) | ap-northeast-1 | Có |
| Canada (Central) | ca-central-1 | Không |
| Europe (Frankfurt) | eu-central-1 | Có |
| Europe (Ireland) | eu-west-1 | Có |
| Europe (London) | eu-west-2 | Có |
| Europe (Milan) | eu-south-1 | Không |
| Europe (Paris) | eu-west-3 | Không |
| Europe (Stockholm) | eu-north-1 | Không |
| Middle East (Bahrain) | me-south-1 | Không |
| Middle East (UAE) | me-central-1 | Không |
| South America (São Paulo) | sa-east-1 | Không |
| AWS GovCloud (US-East) | us-gov-east-1 | Không |
| AWS GovCloud (US-West) | us-gov-west-1 | Không |
