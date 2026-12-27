# Identity-based policy examples for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Identity-based policy examples for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security_iam_id-based-policy-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các thực hành tốt nhất về policy](#1-các-thực-hành-tốt-nhất-về-policy)
2. [Dùng Lambda console](#2-dùng-lambda-console)
3. [Cho phép người dùng xem quyền của chính họ](#3-cho-phép-người-dùng-xem-quyền-của-chính-họ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Theo mặc định, user và role không có quyền tạo hoặc sửa tài nguyên Lambda. Để cấp cho người dùng quyền thực hiện action trên các tài nguyên họ cần, một quản trị viên IAM có thể tạo các IAM policy.

Để tìm hiểu cách tạo một IAM identity-based policy bằng các tài liệu JSON policy ví dụ này, xem [Create IAM policies (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html) trong *IAM User Guide*.

Để biết chi tiết về các action và loại tài nguyên do Lambda định nghĩa, gồm cả định dạng ARN cho mỗi loại tài nguyên, xem [Actions, resources, and condition keys for AWS Lambda](https://docs.aws.amazon.com/IAM/latest/UserGuide/list_awslambda.html) trong *Service Authorization Reference*.

## 1. Các thực hành tốt nhất về policy

**📘 Theo docs AWS**

Identity-based policy xác định liệu ai đó có thể tạo, truy cập hoặc xóa tài nguyên Lambda trong account của bạn hay không. Các action này có thể phát sinh chi phí cho AWS account. Khi bạn tạo hoặc sửa identity-based policy, hãy theo các hướng dẫn và khuyến nghị sau:

- **Bắt đầu với AWS managed policy và tiến tới quyền tối thiểu** – Để bắt đầu cấp quyền cho người dùng và workload, dùng các *AWS managed policy* cấp quyền cho nhiều use case phổ biến. Chúng có sẵn trong AWS account của bạn. Chúng tôi khuyến nghị bạn giảm quyền thêm nữa bằng cách định nghĩa các AWS customer managed policy riêng cho use case của mình. Để biết thêm thông tin, xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) hoặc [AWS managed policies for job functions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_job-functions.html) trong *IAM User Guide*.
- **Áp dụng quyền tối thiểu** – Khi bạn đặt quyền bằng IAM policy, chỉ cấp các quyền cần thiết để thực hiện một tác vụ. Bạn làm điều này bằng cách định nghĩa các action có thể thực hiện trên các tài nguyên cụ thể dưới các điều kiện cụ thể, còn gọi là *quyền tối thiểu* (least-privilege permissions). Để biết thêm về việc dùng IAM để áp dụng quyền, xem [Policies and permissions in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html) trong *IAM User Guide*.
- **Dùng condition trong IAM policy để hạn chế truy cập thêm** – Bạn có thể thêm một condition vào policy để giới hạn truy cập tới action và tài nguyên. Ví dụ, bạn có thể viết một policy condition để chỉ định rằng mọi request phải được gửi bằng SSL. Bạn cũng có thể dùng condition để cấp quyền truy cập các action của dịch vụ nếu chúng được dùng thông qua một dịch vụ AWS cụ thể, như CloudFormation. Để biết thêm thông tin, xem [IAM JSON policy elements: Condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) trong *IAM User Guide*.
- **Dùng IAM Access Analyzer để xác thực IAM policy nhằm đảm bảo quyền an toàn và hoạt động đúng** – IAM Access Analyzer xác thực các policy mới và có sẵn để các policy tuân theo ngôn ngữ IAM policy (JSON) và các thực hành tốt nhất của IAM. IAM Access Analyzer cung cấp hơn 100 phép kiểm tra policy và các khuyến nghị có thể thực hiện để giúp bạn viết policy an toàn và hoạt động đúng. Để biết thêm thông tin, xem [Validate policies with IAM Access Analyzer](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-analyzer-policy-validation.html) trong *IAM User Guide*.
- **Yêu cầu xác thực đa yếu tố (MFA)** – Nếu bạn có một tình huống cần IAM user hoặc root user trong AWS account, hãy bật MFA để tăng bảo mật. Để yêu cầu MFA khi các thao tác API được gọi, thêm điều kiện MFA vào policy. Để biết thêm thông tin, xem [Secure API access with MFA](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_mfa_configure-api-require.html) trong *IAM User Guide*.

Để biết thêm về các thực hành tốt nhất trong IAM, xem [Security best practices in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) trong *IAM User Guide*.

## 2. Dùng Lambda console

**📘 Theo docs AWS**

Để truy cập AWS Lambda console, bạn phải có một tập quyền tối thiểu. Các quyền này phải cho phép bạn liệt kê và xem chi tiết về tài nguyên Lambda trong AWS account. Nếu bạn tạo một identity-based policy hạn chế hơn mức quyền tối thiểu cần có, console sẽ không hoạt động như dự kiến với các entity (user hoặc role) có policy đó.

Bạn không cần cho phép quyền console tối thiểu với người dùng chỉ gọi AWS CLI hoặc AWS API. Thay vào đó, chỉ cho phép truy cập các action khớp với thao tác API mà họ đang cố thực hiện.

Để xem một policy ví dụ cấp quyền truy cập tối thiểu để phát triển function, xem [Granting users access to an Event Function](../03%20-%20Event%20Functions/03-23-02-01-01-permissions-user-function.md). Ngoài các Lambda API, Lambda console dùng các dịch vụ khác để hiển thị cấu hình trigger và cho phép bạn thêm trigger mới. Nếu người dùng của bạn dùng Lambda với các dịch vụ khác, họ cũng cần quyền truy cập các dịch vụ đó. Để biết chi tiết về cách cấu hình các dịch vụ khác với Lambda, xem [Invoking Lambda with events from other AWS services](../03%20-%20Event%20Functions/03-11-00-lambda-services.md).

## 3. Cho phép người dùng xem quyền của chính họ

**📘 Theo docs AWS**

Ví dụ này cho thấy cách bạn có thể tạo một policy cho phép IAM user xem các inline policy và managed policy được gắn vào user identity của họ. Policy này gồm các quyền để hoàn thành action này trên console hoặc bằng code thông qua AWS CLI hoặc AWS API.

```json
{
    "Version": "2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "ViewOwnUserInfo",
            "Effect": "Allow",
            "Action": [
                "iam:GetUserPolicy",
                "iam:ListGroupsForUser",
                "iam:ListAttachedUserPolicies",
                "iam:ListUserPolicies",
                "iam:GetUser"
            ],
            "Resource": ["arn:aws:iam::*:user/${aws:username}"]
        },
        {
            "Sid": "NavigateInConsole",
            "Effect": "Allow",
            "Action": [
                "iam:GetGroupPolicy",
                "iam:GetPolicyVersion",
                "iam:GetPolicy",
                "iam:ListAttachedGroupPolicies",
                "iam:ListGroupPolicies",
                "iam:ListPolicyVersions",
                "iam:ListPolicies",
                "iam:ListUsers"
            ],
            "Resource": "*"
        }
    ]
}
```

**💡 Giải thích thêm**

- `${aws:username}` là một biến policy: IAM thay nó bằng tên của người đang gọi. Nhờ vậy một policy dùng chung được cho mọi người mà mỗi người vẫn chỉ xem được thông tin của mình.
- Statement thứ hai dùng `"Resource": "*"` để console liệt kê được danh sách user, group và policy.
