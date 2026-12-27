# Quản lý danh tính và truy cập (IAM) cho Elastic Load Balancing

> Nguồn: [Identity and access management for Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-authentication-access-control.html)

**AWS Identity and Access Management (IAM)** là dịch vụ giúp quản trị viên kiểm soát an toàn quyền truy cập tài nguyên AWS. Quản trị viên IAM kiểm soát ai được **xác thực (authenticated — đăng nhập)** và **phân quyền (authorized — có quyền)** để dùng tài nguyên ELB. IAM **miễn phí**.

**Nội dung:**
- [Đối tượng](#đối-tượng-audience)
- [Xác thực bằng danh tính](#xác-thực-bằng-danh-tính)
- [Quản lý truy cập bằng policy](#quản-lý-truy-cập-bằng-policy)
- [ELB hoạt động với IAM như thế nào](04-how-elb-works-with-iam.md)
- [Quyền API để tag tài nguyên khi tạo](05-tagging-resources-during-creation.md)
- [Service-linked role](06-service-linked-role.md)
- [AWS managed policy](07-aws-managed-policies.md)

## Đối tượng (Audience)

Cách bạn dùng IAM khác nhau tùy vai trò:

- **Service user** — người dùng ELB để làm việc. Quản trị viên cấp thông tin đăng nhập và quyền. Dùng nhiều tính năng hơn có thể cần thêm quyền.
- **Service administrator** — người phụ trách tài nguyên ELB trong công ty, thường có toàn quyền ELB. Họ quyết định service user được dùng tính năng/tài nguyên nào, rồi gửi yêu cầu cho IAM administrator để thay đổi quyền.
- **IAM administrator** — người viết policy để quản lý quyền truy cập ELB.

## Xác thực bằng danh tính

Bạn phải được xác thực với tư cách **AWS account root user**, **IAM user**, hoặc bằng cách **assume một IAM role**.

- Có thể đăng nhập **liên kết (federated)** bằng thông tin từ nguồn danh tính như AWS IAM Identity Center, single sign-on (SSO), hoặc tài khoản Google/Facebook. Xem [How to sign in to your AWS account](https://docs.aws.amazon.com/signin/latest/userguide/how-to-sign-in.html).
- Truy cập bằng lập trình: AWS SDK và CLI **tự ký (sign) request** bằng mật mã. Xem [AWS Signature Version 4 for API requests](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_sigv.html).

### AWS account root user

- Khi tạo tài khoản AWS, bạn có một danh tính đăng nhập duy nhất là **root user** — có **toàn quyền** với mọi dịch vụ và tài nguyên.
- AWS **đặc biệt khuyến nghị không dùng root user cho công việc hằng ngày**. Xem [Tasks that require root user credentials](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_root-user.html#root-user-tasks).

### Danh tính liên kết (Federated identity)

- Best practice: yêu cầu người dùng (con người) dùng **federation với identity provider** để truy cập AWS bằng **thông tin đăng nhập tạm thời**.
- Federated identity là người dùng từ thư mục doanh nghiệp, web identity provider, hoặc Directory Service. Họ **assume role** để nhận thông tin đăng nhập tạm thời.
- Để quản lý truy cập tập trung, AWS khuyến nghị **IAM Identity Center**. Xem [What is IAM Identity Center?](https://docs.aws.amazon.com/singlesignon/latest/userguide/what-is.html)

### IAM user và group

- **IAM user** là danh tính có quyền cụ thể cho **một người hoặc một ứng dụng**.
- AWS khuyến nghị dùng **thông tin đăng nhập tạm thời** thay vì IAM user với thông tin đăng nhập dài hạn. Xem [Require human users to use federation...](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#bp-users-federation-idp).
- **IAM group** là tập hợp IAM user — giúp quản lý quyền cho nhiều user dễ hơn. Xem [IAM groups](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_groups.html) và [Use cases for IAM users](https://docs.aws.amazon.com/IAM/latest/UserGuide/gs-identities-iam-users.html).

### IAM role

- **IAM role** là danh tính có quyền cụ thể, cung cấp **thông tin đăng nhập tạm thời**.
- Assume role bằng cách **switch role** trên Console, hoặc gọi thao tác AWS CLI/API. Xem [Switching to an IAM role (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_use_switch-role-console.html) và [Methods to assume a role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage-assume.html).
- Role hữu ích cho: truy cập của federated user, quyền tạm thời cho IAM user, **truy cập cross-account**, **truy cập cross-service**, và **ứng dụng chạy trên EC2**. Xem [Cross account resource access in IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-cross-account-resource-access.html).

## Quản lý truy cập bằng policy

- Bạn kiểm soát truy cập bằng cách tạo **policy** và gắn vào danh tính hoặc tài nguyên. AWS đánh giá policy khi principal gửi request. Hầu hết policy là **tài liệu JSON**. Xem [Overview of JSON policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#access_policies-json).
- Policy xác định **ai (principal)** được thực hiện **hành động (action)** nào trên **tài nguyên (resource)** nào, với **điều kiện (condition)** gì.
- **Mặc định user và role không có quyền gì.** Quản trị viên tạo IAM policy và gắn vào role để user assume.

### Identity-based policy

- Policy JSON gắn vào **danh tính** (user, group, role). Xem [Define custom IAM permissions with customer managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html).
- Có 2 loại:
  - **Inline policy** — nhúng trực tiếp vào một danh tính.
  - **Managed policy** — policy độc lập, gắn được vào nhiều danh tính.
- Xem [Choose between managed policies and inline policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies-choosing-managed-or-inline.html).

### Resource-based policy

- Policy JSON gắn vào **tài nguyên**. Ví dụ: **trust policy của IAM role** và **S3 bucket policy**.
- Service administrator dùng để kiểm soát truy cập một tài nguyên cụ thể (nếu dịch vụ hỗ trợ).
- **Bắt buộc chỉ định principal** trong resource-based policy. Xem [Specify a principal](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_principal.html).
- Đây là inline policy nằm trong dịch vụ đó. **Không dùng được AWS managed policy của IAM** trong resource-based policy.

### Các loại policy khác

Các loại policy đặt **mức quyền tối đa** mà các policy phổ biến hơn có thể cấp:

- **Permissions boundary** — mức quyền tối đa mà identity-based policy có thể cấp cho một IAM entity. Xem [Permissions boundaries](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_boundaries.html).
- **Service control policy (SCP)** — quyền tối đa cho một organization hoặc OU trong AWS Organizations. Xem [SCPs](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html).
- **Resource control policy (RCP)** — quyền tối đa khả dụng cho tài nguyên trong các tài khoản của bạn. Xem [RCPs](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_rcps.html).
- **Session policy** — policy nâng cao truyền vào dưới dạng tham số khi tạo phiên tạm thời cho role hoặc federated user. Xem [Session policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies.html#policies_session).

### Nhiều loại policy cùng lúc

Khi nhiều loại policy cùng áp dụng cho một request, việc xác định quyền cuối cùng phức tạp hơn. Xem [Policy evaluation logic](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_evaluation-logic.html).
