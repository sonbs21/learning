# Using service-linked roles for VPC Flow Logs

> Nguồn: **Amazon VPC User Guide — Using service-linked roles for VPC Flow Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-slr.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền của service-linked role cho VPC Flow Logs](#1-quyền-của-service-linked-role-cho-vpc-flow-logs)
2. [Tạo service-linked role cho VPC Flow Logs](#2-tạo-service-linked-role-cho-vpc-flow-logs)
3. [Sửa service-linked role cho VPC Flow Logs](#3-sửa-service-linked-role-cho-vpc-flow-logs)
4. [Xóa service-linked role cho VPC Flow Logs](#4-xóa-service-linked-role-cho-vpc-flow-logs)
5. [Các Region được hỗ trợ cho service-linked role của VPC Flow Logs](#5-các-region-được-hỗ-trợ-cho-service-linked-role-của-vpc-flow-logs)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

VPC Flow Logs dùng [service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_terms-and-concepts.html#iam-term-service-linked-role) của AWS Identity and Access Management (IAM). Service-linked role là một loại IAM role đặc biệt, liên kết trực tiếp với VPC Flow Logs. Các service-linked role do VPC Flow Logs định nghĩa sẵn và gồm mọi quyền mà dịch vụ cần để gọi các dịch vụ AWS khác thay bạn.

Service-linked role giúp thiết lập VPC Flow Logs dễ hơn vì bạn không phải tự thêm các quyền cần thiết. VPC Flow Logs định nghĩa quyền của các service-linked role của nó, và trừ khi được định nghĩa khác, chỉ VPC Flow Logs mới assume được các role đó. Các quyền được định nghĩa gồm trust policy và permissions policy, và permissions policy đó không thể gắn vào bất kỳ IAM entity nào khác.

Bạn chỉ có thể xóa service-linked role sau khi đã xóa các tài nguyên liên quan của nó. Điều này bảo vệ các tài nguyên VPC Flow Logs vì bạn không thể vô ý gỡ quyền truy cập các tài nguyên đó.

Để biết về các dịch vụ khác hỗ trợ service-linked role, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) và tìm các dịch vụ có **Yes** ở cột **Service-linked roles**. Chọn một **Yes** có liên kết để xem tài liệu service-linked role của dịch vụ đó.

---

<a id="slr-permissions"></a>

## 1. Quyền của service-linked role cho VPC Flow Logs

**📘 Theo docs AWS**

VPC Flow Logs dùng service-linked role tên **AWSServiceRoleForVPCFlowLogs** – Service-linked role này cho phép VPC Flow Logs tạo và quản lý các EventBridge Managed Rule và gọi các API DescribeTag thay bạn, để tự động theo dõi các cập nhật giá trị EC2 Tag liên kết với những tài nguyên thuộc Flow Logs subscription có field tag.

Service-linked role AWSServiceRoleForVPCFlowLogs tin cậy các dịch vụ sau được assume role:

- `vpc-flow-logs.amazonaws.com`

Permissions policy của role, tên AWSVPCFlowLogsServiceRolePolicy, cho phép VPC Flow Logs thực hiện các action sau trên các tài nguyên đã chỉ định:

- Action: `autoscaling:DescribeTags` trên EC2 Autoscaling Group để xác thực giá trị tag.

  Action: `tag:GetResources` trên EC2 instance và ElasticNetworkInterface để xác thực giá trị tag.

  Action: `events:PutRule` trên các Managed Rule mới từ nguồn `aws.tag` và `aws.autoscaling` cho các detail-type liên quan tới event thay đổi tag.

  Action: `events:DeleteRule` trên các Managed Rule do VPC Flow Logs tạo, tên `VPCFlowLogsEC2TagsManagedRule` và/hoặc `VPCFlowLogsASGTagsManagedRule`.

  Action: `events:DescribeRule` trên các Managed Rule do VPC Flow Logs tạo, tên `VPCFlowLogsEC2TagsManagedRule` và/hoặc `VPCFlowLogsASGTagsManagedRule`.

  Action: `events:PutTargets` trên các Managed Rule do VPC Flow Logs tạo, tên `VPCFlowLogsEC2TagsManagedRule` và/hoặc `VPCFlowLogsASGTagsManagedRule`.

  Action: `events:RemoveTargets` trên các Managed Rule do VPC Flow Logs tạo, tên `VPCFlowLogsEC2TagsManagedRule` và/hoặc `VPCFlowLogsASGTagsManagedRule`.

Bạn phải cấu hình quyền để cho phép user, group hoặc role tạo, sửa hoặc xóa service-linked role. Để biết thêm thông tin, xem [Service-linked role permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#service-linked-role-permissions) trong *IAM User Guide*.

---

<a id="create-slr"></a>

## 2. Tạo service-linked role cho VPC Flow Logs

**📘 Theo docs AWS**

Bạn không cần tự tạo service-linked role. Khi bạn gọi CreateFlowLogs với các field tag trong log format và tham số TagFieldSpecifications đi kèm trong AWS Management Console, AWS CLI hoặc AWS API, VPC Flow Logs tạo service-linked role giúp bạn.

> **Quan trọng**
>
> Service-linked role này có thể xuất hiện trong tài khoản nếu bạn đã hoàn thành một action trong dịch vụ khác có dùng các tính năng mà role này hỗ trợ. Để tìm hiểu thêm, xem [A new role appeared in my AWS account](https://docs.aws.amazon.com/IAM/latest/UserGuide/troubleshoot_roles.html#troubleshoot_roles_new-role-appeared).

Nếu bạn xóa service-linked role này rồi cần tạo lại, bạn có thể dùng cùng quy trình để tạo lại role trong tài khoản. Khi bạn gọi CreateFlowLogs với các field tag trong log format và tham số TagFieldSpecifications đi kèm, VPC Flow Logs lại tạo service-linked role giúp bạn.

Bạn cũng có thể dùng IAM console để tạo service-linked role với use case **AWSServiceRoleForVPCFlowLogs**. Trong AWS CLI hoặc AWS API, tạo service-linked role với service name `vpc-flow-logs.amazonaws.com`. Để biết thêm thông tin, xem [Creating a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#create-service-linked-role) trong *IAM User Guide*. Nếu xóa service-linked role này, bạn có thể dùng cùng quy trình đó để tạo lại role.

---

<a id="edit-slr"></a>

## 3. Sửa service-linked role cho VPC Flow Logs

**📘 Theo docs AWS**

VPC Flow Logs không cho phép bạn sửa service-linked role AWSServiceRoleForVPCFlowLogs. Sau khi tạo service-linked role, bạn không thể đổi tên role vì nhiều entity có thể đang tham chiếu tới nó. Tuy nhiên, bạn có thể sửa mô tả của role bằng IAM. Để biết thêm thông tin, xem [Editing a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#edit-service-linked-role) trong *IAM User Guide*.

---

<a id="delete-slr"></a>

## 4. Xóa service-linked role cho VPC Flow Logs

**📘 Theo docs AWS**

Nếu không còn cần dùng một tính năng hoặc dịch vụ cần service-linked role, AWS khuyến nghị bạn xóa role đó. Như vậy bạn không có một entity không dùng tới mà không được giám sát hoặc bảo trì. Tuy nhiên, bạn phải dọn các tài nguyên của service-linked role trước khi tự xóa được nó.

> **Lưu ý**
>
> Nếu dịch vụ VPC Flow Logs đang dùng role khi bạn cố xóa tài nguyên, việc xóa có thể thất bại. Nếu vậy, chờ vài phút rồi thử lại.

**Xóa các tài nguyên VPC Flow Logs mà AWSServiceRoleForVPCFlowLogs dùng**

1. Xóa mọi VPC Flow Logs subscription dùng field tag trong log format.
1. Chờ ít nhất một giờ để VPC Flow Logs xử lý việc mọi tag subscription của tài khoản đã bị xóa, và tự động dọn các EventBridge Managed Rule đã tạo để hỗ trợ làm giàu log.

**Tự xóa service-linked role bằng IAM**

Dùng IAM console, AWS CLI hoặc AWS API để xóa service-linked role AWSServiceRoleForVPCFlowLogs. Để biết thêm thông tin, xem [Deleting a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#delete-service-linked-role) trong *IAM User Guide*.

---

<a id="slr-regions"></a>

## 5. Các Region được hỗ trợ cho service-linked role của VPC Flow Logs

**📘 Theo docs AWS**

VPC Flow Logs không hỗ trợ dùng service-linked role ở mọi Region có dịch vụ. Bạn có thể dùng role AWSServiceRoleForVPCFlowLogs ở các Region sau.

| Tên Region | Mã Region | Hỗ trợ trong VPC Flow Logs |
| --- | --- | --- |
| US East (N. Virginia) | us-east-1 | Có |
| US East (Ohio) | us-east-2 | Có |
| US West (N. California) | us-west-1 | Có |
| US West (Oregon) | us-west-2 | Có |
| Africa (Cape Town) | af-south-1 | Có |
| Asia Pacific (Hong Kong) | ap-east-1 | Có |
| Asia Pacific (Jakarta) | ap-southeast-3 | Có |
| Asia Pacific (Mumbai) | ap-south-1 | Có |
| Asia Pacific (Osaka) | ap-northeast-3 | Có |
| Asia Pacific (Seoul) | ap-northeast-2 | Có |
| Asia Pacific (Singapore) | ap-southeast-1 | Có |
| Asia Pacific (Sydney) | ap-southeast-2 | Có |
| Asia Pacific (Tokyo) | ap-northeast-1 | Có |
| Canada (Central) | ca-central-1 | Có |
| Europe (Frankfurt) | eu-central-1 | Có |
| Europe (Ireland) | eu-west-1 | Có |
| Europe (London) | eu-west-2 | Có |
| Europe (Milan) | eu-south-1 | Có |
| Europe (Paris) | eu-west-3 | Có |
| Europe (Stockholm) | eu-north-1 | Có |
| Middle East (Bahrain) | me-south-1 | Có |
| Middle East (UAE) | me-central-1 | Có |
| South America (São Paulo) | sa-east-1 | Có |
| AWS GovCloud (US-East) | us-gov-east-1 | Có |
| AWS GovCloud (US-West) | us-gov-west-1 | Có |
