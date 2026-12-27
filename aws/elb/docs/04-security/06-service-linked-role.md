# Service-linked role của Elastic Load Balancing

> Nguồn: [Elastic Load Balancing service-linked role](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/elb-service-linked-roles.html)

ELB dùng **service-linked role** để có các quyền cần thiết khi gọi dịch vụ AWS khác thay cho bạn. Xem [Service-linked roles](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create-service-linked-role.html).

## Quyền được cấp bởi service-linked role

- Tên role: **`AWSServiceRoleForElasticLoadBalancing`** — ELB dùng role này để gọi dịch vụ AWS khác thay bạn.
- Role này **tin tưởng (trust)** dịch vụ `elasticloadbalancing.amazonaws.com` được assume role.
- Permissions policy của role: **`AWSElasticLoadBalancingServiceRolePolicy`**. Xem nội dung tại [AWS Managed Policy Reference](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSElasticLoadBalancingServiceRolePolicy.html).

## Tạo service-linked role

- Bạn **không cần tự tạo** `AWSServiceRoleForElasticLoadBalancing`. ELB **tự tạo** khi bạn tạo load balancer hoặc target group.
- Để ELB tạo được role, bạn phải có quyền cần thiết. Xem [Service-linked role permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_create-service-linked-role.html#service-linked-role-permissions).

## Sửa service-linked role

Bạn có thể sửa **mô tả (description)** của role bằng IAM. Xem [Edit a service-linked role description](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_update-service-linked-role.html#edit-service-linked-role-iam-console).

## Xóa service-linked role

- Nếu không còn dùng ELB, AWS khuyến nghị xóa `AWSServiceRoleForElasticLoadBalancing`.
- **Chỉ xóa được sau khi đã xóa tất cả load balancer** trong account — để tránh vô tình mất quyền truy cập load balancer. Xem cách xóa:
  - [Xóa Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-delete.html)
  - [Xóa Network Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-delete.html)
  - [Xóa Classic Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/elb-getting-started.html#delete-load-balancer)
- Xóa role bằng IAM console, IAM CLI hoặc IAM API. Xem [Delete a service-linked role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles_manage_delete.html#id_roles_manage_delete_slr).
- Sau khi xóa, ELB sẽ **tạo lại role** khi bạn tạo load balancer mới.
