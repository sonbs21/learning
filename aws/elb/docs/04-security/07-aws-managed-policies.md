# AWS managed policy cho Elastic Load Balancing

> Nguồn: [AWS managed policies for Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/managed-policies.html)

**AWS managed policy** là policy độc lập do **AWS tạo và quản lý**, bao quát nhiều use case phổ biến để bạn bắt đầu cấp quyền cho user, group, role.

- AWS managed policy **có thể không tuân theo nguyên tắc least privilege** cho use case của bạn vì nó dùng chung cho mọi khách hàng. AWS khuyến nghị giảm quyền bằng [customer managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies) riêng.
- Bạn **không sửa được** quyền trong AWS managed policy. Khi AWS cập nhật, thay đổi **áp dụng cho mọi danh tính** (user, group, role) đang gắn policy đó.
- AWS thường cập nhật managed policy khi ra mắt dịch vụ mới hoặc thêm API operation mới cho dịch vụ hiện có.
- Xem [AWS managed policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies).

## `AWSElasticLoadBalancingClassicServiceRolePolicy`

- Chứa mọi quyền **Classic Load Balancer** cần để gọi dịch vụ AWS khác thay bạn.
- Service-linked role được định nghĩa sẵn → không cần thêm quyền thủ công.
- **Không thể** attach, detach, sửa hay xóa policy này.
- Xem [AWS Managed Policy Reference](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSElasticLoadBalancingClassicServiceRolePolicy.html).

## `AWSElasticLoadBalancingServiceRolePolicy`

- Chứa mọi quyền ELB cần để gọi dịch vụ AWS khác thay bạn (dùng bởi service-linked role `AWSServiceRoleForElasticLoadBalancing`).
- Tương tự: **không thể** attach, detach, sửa hay xóa.
- Xem [AWS Managed Policy Reference](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSElasticLoadBalancingServiceRolePolicy.html).

## `ElasticLoadBalancingFullAccess`

Cấp **toàn quyền** với ELB và quyền **giới hạn** với các dịch vụ khác thông qua AWS Management Console. Xem [chi tiết](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/ElasticLoadBalancingFullAccess.html).

## `ElasticLoadBalancingReadOnly`

Cấp quyền **chỉ đọc** với ELB và các dịch vụ phụ thuộc. Xem [chi tiết](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/ElasticLoadBalancingReadOnly.html).

## Lịch sử cập nhật AWS managed policy của ELB

Các cập nhật từ khi ELB bắt đầu theo dõi thay đổi:

| Thay đổi | Mô tả | Ngày |
|---|---|---|
| `ElasticLoadBalancingFullAccess` — cập nhật | Thêm action `ec2:ValidateSecurityGroupQuotasForInterface` để kiểm tra quota security group của network interface khi validate đầu vào. | 07/10/2026 |
| `AWSElasticLoadBalancingServiceRolePolicy` — cập nhật | Thêm action `ec2:ValidateSecurityGroupQuotasForInterface` (như trên). | 08/10/2026 |
| `AWSElasticLoadBalancingClassicServiceRolePolicy` — cập nhật | Thêm action `ec2:ValidateSecurityGroupQuotasForInterface` (như trên). | 09/10/2026 |
| `ElasticLoadBalancingFullAccess` — cập nhật | Thêm action `ec2:DescribeAvailabilityZones` để mô tả AZ khi validate đầu vào. | 23/02/2026 |
| `AWSElasticLoadBalancingServiceRolePolicy` — cập nhật | Thêm action `ec2:DescribeAvailabilityZones` để mô tả AZ khi validate đầu vào. | 21/11/2025 |
| `AWSElasticLoadBalancingServiceRolePolicy` — cập nhật | Thêm action `ec2:AllocateIpamPoolCidr` để cấp phát CIDR từ IPAM pool. | 17/02/2025 |
| `ElasticLoadBalancingFullAccess` — cập nhật | Thêm các action `arc-zonal-shift:*` cho zonal shift. | 28/11/2023 |
| `ElasticLoadBalancingReadOnly` — cập nhật | Thêm `arc-zonal-shift:GetManagedResource`, `arc-zonal-shift:ListManagedResources`, `arc-zonal-shift:ListZonalShifts` cho zonal shift. | 28/11/2023 |
| `AWSElasticLoadBalancingServiceRolePolicy` — cập nhật | Thêm action `ec2:DescribeVpcPeeringConnections` cho peering connection. | 11/10/2021 |
| `ElasticLoadBalancingFullAccess` — cập nhật | Thêm action `ec2:DescribeVpcPeeringConnections` cho peering connection. | 11/10/2021 |
| `ElasticLoadBalancingFullAccess` — policy mới | Toàn quyền ELB và các dịch vụ phụ thuộc. | 20/09/2018 |
| `ElasticLoadBalancingReadOnly` — policy mới | Quyền chỉ đọc ELB và các dịch vụ phụ thuộc. | 20/09/2018 |
| Bắt đầu theo dõi thay đổi | ELB bắt đầu theo dõi thay đổi các AWS managed policy. | 20/09/2018 |

> Ghi chú người dịch: trang gốc viết `ec2:DescribeAvailityZones` (lỗi chính tả); tên action đúng là `ec2:DescribeAvailabilityZones`.
