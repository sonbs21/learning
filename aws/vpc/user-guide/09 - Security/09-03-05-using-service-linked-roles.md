# Using service-linked roles for VPC

> Nguồn: **Amazon VPC User Guide — Using service-linked roles for VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/using-service-linked-roles.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền của service-linked role cho VPC](#1-quyền-của-service-linked-role-cho-vpc)
2. [Tạo service-linked role cho VPC](#2-tạo-service-linked-role-cho-vpc)
3. [Sửa service-linked role cho VPC](#3-sửa-service-linked-role-cho-vpc)
4. [Xóa service-linked role cho VPC](#4-xóa-service-linked-role-cho-vpc)
5. [Các Region được hỗ trợ cho service-linked role của VPC](#5-các-region-được-hỗ-trợ-cho-service-linked-role-của-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon VPC dùng [service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_terms-and-concepts.html#iam-term-service-linked-role) của AWS Identity and Access Management (IAM). Service-linked role là một loại IAM role đặc biệt, liên kết trực tiếp với VPC. Các service-linked role do VPC định nghĩa sẵn và gồm mọi quyền mà dịch vụ cần để gọi các dịch vụ AWS khác thay bạn.

Service-linked role giúp thiết lập VPC dễ hơn vì bạn không phải tự thêm các quyền cần thiết. VPC định nghĩa quyền của các service-linked role của nó, và trừ khi được định nghĩa khác, chỉ VPC mới assume được các role đó. Các quyền được định nghĩa gồm trust policy và permissions policy, và permissions policy đó không thể gắn vào bất kỳ IAM entity nào khác.

Bạn chỉ có thể xóa service-linked role sau khi đã xóa các tài nguyên liên quan của nó. Điều này bảo vệ các tài nguyên VPC vì bạn không thể vô ý gỡ quyền truy cập các tài nguyên đó.

Để biết về các dịch vụ khác hỗ trợ service-linked role, xem [AWS services that work with IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-services-that-work-with-iam.html) và tìm các dịch vụ có **Yes** ở cột **Service-linked roles**. Chọn một **Yes** có liên kết để xem tài liệu service-linked role của dịch vụ đó.

---

<a id="slr-permissions"></a>

## 1. Quyền của service-linked role cho VPC

**📘 Theo docs AWS**

VPC dùng service-linked role tên **AWSServiceRoleForNATGateway** – Service-linked role này cho phép Amazon VPC cấp phát Elastic IP address thay bạn để tự động scale regional NAT Gateway, liên kết và hủy liên kết các Elastic IP đang có của bạn với regional NAT Gateway theo yêu cầu, và mô tả các Network Interface để xác định hạ tầng hiện có nhằm tự động mở rộng sang các Availability Zone mới.

Service-linked role AWSServiceRoleForNATGateway tin cậy các dịch vụ sau được assume role:

- `ec2-nat-gateway.amazonaws.com`

Permissions policy của role, tên AWSNATGatewayServiceRolePolicy, cho phép VPC thực hiện các action sau trên các tài nguyên đã chỉ định:

- Action: `AllocateAddress` trên Service Managed EIP để cấp phát EIP thay bạn. Service Managed EIP tự động xử lý việc gắn service managed tag và ReleaseAddress sau đó.
- Action: `AssociateAddress` trên các Elastic IP address có sẵn của bạn để tự liên kết chúng với regional NAT Gateway theo yêu cầu của bạn.
- Action: `DisassociateAddress` trên các Elastic IP address có sẵn của bạn để gỡ chúng khỏi regional NAT Gateway theo yêu cầu của bạn.
- Action: `DescribeAddresses` để lấy thông tin Public IP Address từ các EIP do khách hàng cung cấp khi liên kết.
- Action: `DescribeNetworkInterface` trên các Network Interface đang có của bạn để tự động xác định các Availability Zone chứa hạ tầng, nhằm tự động scale out sang các zone mới.

Bạn phải cấu hình quyền để cho phép user, group hoặc role tạo, sửa hoặc xóa service-linked role. Để biết thêm thông tin, xem [Service-linked role permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#service-linked-role-permissions) trong *IAM User Guide*.

---

<a id="create-slr"></a>

## 2. Tạo service-linked role cho VPC

**📘 Theo docs AWS**

Bạn không cần tự tạo service-linked role. Khi bạn tạo NAT Gateway với Availability Mode "regional" trong AWS Management Console, AWS CLI hoặc AWS API, VPC tạo service-linked role giúp bạn.

> **Quan trọng**
>
> Service-linked role này có thể xuất hiện trong tài khoản nếu bạn đã hoàn thành một action trong dịch vụ khác có dùng các tính năng mà role này hỗ trợ. Ngoài ra, nếu bạn đã dùng dịch vụ VPC trước ngày 1 tháng 1, 2017, thời điểm nó bắt đầu hỗ trợ service-linked role, thì VPC đã tạo role AWSServiceRoleForNATGateway trong tài khoản của bạn. Để tìm hiểu thêm, xem [A new role appeared in my AWS account](https://docs.aws.amazon.com/IAM/latest/UserGuide/troubleshoot_roles.html#troubleshoot_roles_new-role-appeared).

Nếu bạn xóa service-linked role này rồi cần tạo lại, bạn có thể dùng cùng quy trình để tạo lại role trong tài khoản. Khi bạn tạo NAT Gateway với Availability Mode "regional", VPC lại tạo service-linked role giúp bạn.

Bạn cũng có thể dùng IAM console để tạo service-linked role với use case **AWSServiceRoleForNATGateway**. Trong AWS CLI hoặc AWS API, tạo service-linked role với service name `ec2-nat-gateway.amazonaws.com`. Để biết thêm thông tin, xem [Creating a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#create-service-linked-role) trong *IAM User Guide*. Nếu xóa service-linked role này, bạn có thể dùng cùng quy trình đó để tạo lại role.

---

<a id="edit-slr"></a>

## 3. Sửa service-linked role cho VPC

**📘 Theo docs AWS**

VPC không cho phép bạn sửa service-linked role AWSServiceRoleForNATGateway. Sau khi tạo service-linked role, bạn không thể đổi tên role vì nhiều entity có thể đang tham chiếu tới nó. Tuy nhiên, bạn có thể sửa mô tả của role bằng IAM. Để biết thêm thông tin, xem [Editing a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#edit-service-linked-role) trong *IAM User Guide*.

---

<a id="delete-slr"></a>

## 4. Xóa service-linked role cho VPC

**📘 Theo docs AWS**

Nếu không còn cần dùng một tính năng hoặc dịch vụ cần service-linked role, AWS khuyến nghị bạn xóa role đó. Như vậy bạn không có một entity không dùng tới mà không được giám sát hoặc bảo trì. Tuy nhiên, bạn phải dọn các tài nguyên của service-linked role trước khi tự xóa được nó.

> **Lưu ý**
>
> Nếu dịch vụ VPC đang dùng role khi bạn cố xóa tài nguyên, việc xóa có thể thất bại. Nếu vậy, chờ vài phút rồi thử lại.

**Xóa các tài nguyên VPC mà AWSServiceRoleForNATGateway dùng**

- Xóa mọi regional NAT Gateway ở mọi Region mà chúng được triển khai.

**Tự xóa service-linked role bằng IAM**

Dùng IAM console, AWS CLI hoặc AWS API để xóa service-linked role AWSServiceRoleForNATGateway. Để biết thêm thông tin, xem [Deleting a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/using-service-linked-roles.html#delete-service-linked-role) trong *IAM User Guide*.

---

<a id="slr-regions"></a>

## 5. Các Region được hỗ trợ cho service-linked role của VPC

**📘 Theo docs AWS**

VPC hỗ trợ dùng service-linked role ở mọi Region có dịch vụ. Để biết thêm thông tin, xem [AWS Regions and endpoints](https://docs.aws.amazon.com/general/latest/gr/rande.html).

VPC không hỗ trợ dùng service-linked role ở mọi Region có dịch vụ. Bạn có thể dùng role AWSServiceRoleForNATGateway ở các Region sau.

| Tên Region | Mã Region | Hỗ trợ trong VPC |
| --- | --- | --- |
| US East (N. Virginia) | us-east-1 | Có |
| US East (Ohio) | us-east-2 | Có |
| US West (N. California) | us-west-1 | Có |
| US West (Oregon) | us-west-2 | Có |
| Africa (Cape Town) | af-south-1 | Có |
| Asia Pacific (Hong Kong) | ap-east-1 | Có |
| Asia Pacific (Taipei) | ap-east-2 | Có |
| Asia Pacific (Jakarta) | ap-southeast-3 | Có |
| Asia Pacific (Mumbai) | ap-south-1 | Có |
| Asia Pacific (Hyderabad) | ap-south-2 | Có |
| Asia Pacific (Osaka) | ap-northeast-3 | Có |
| Asia Pacific (Seoul) | ap-northeast-2 | Có |
| Asia Pacific (Singapore) | ap-southeast-1 | Có |
| Asia Pacific (Sydney) | ap-southeast-2 | Có |
| Asia Pacific (Tokyo) | ap-northeast-1 | Có |
| Asia Pacific (Melbourne) | ap-southeast-4 | Có |
| Asia Pacific (Malaysia) | ap-southeast-5 | Có |
| Asia Pacific (New Zealand) | ap-southeast-6 | Có |
| Asia Pacific (Thailand) | ap-southeast-7 | Có |
| Canada (Central) | ca-central-1 | Có |
| Canada West (Calgary) | ca-west-1 | Có |
| Europe (Frankfurt) | eu-central-1 | Có |
| Europe (Zurich) | eu-central-2 | Có |
| Europe (Ireland) | eu-west-1 | Có |
| Europe (London) | eu-west-2 | Có |
| Europe (Milan) | eu-south-1 | Có |
| Europe (Spain) | eu-south-2 | Có |
| Europe (Paris) | eu-west-3 | Có |
| Europe (Stockholm) | eu-north-1 | Có |
| Israel (Tel Aviv) | il-central-1 | Có |
| Middle East (Bahrain) | me-south-1 | Có |
| Middle East (UAE) | me-central-1 | Có |
| Mexico (Central) | mx-central-1 | Có |
| South America (São Paulo) | sa-east-1 | Có |
| AWS GovCloud (US-East) | us-gov-east-1 | Không |
| AWS GovCloud (US-West) | us-gov-west-1 | Không |

**💡 Giải thích thêm**

- Hai câu mở đầu mục này trong trang gốc **mâu thuẫn nhau** ("hỗ trợ ở mọi Region" rồi "không hỗ trợ ở mọi Region"). Theo bảng thì câu sau đúng: hai Region GovCloud không được hỗ trợ.
