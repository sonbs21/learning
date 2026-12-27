# Amazon EC2 Auto Scaling API permissions

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling API permissions**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-api-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên action IAM (`iam:PassRole`, `ec2:RunInstances`…), *service-linked role*, *instance profile* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-04-00-security-iam.md](12-04-00-security-iam.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền cần có từ các AWS API khác](#1-quyền-cần-có-từ-các-aws-api-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn phải cấp cho user quyền gọi những Amazon EC2 Auto Scaling API action họ cần, như mô tả trong [Policy actions for Amazon EC2 Auto Scaling](12-04-01-control-access-using-iam.md#3-policy-action-cho-amazon-ec2-auto-scaling). Ngoài ra, với một số action của Amazon EC2 Auto Scaling, bạn phải cấp cho user quyền gọi những action cụ thể từ các AWS API khác.

---

## 1. Quyền cần có từ các AWS API khác

**📘 Theo docs AWS**

Ngoài quyền Amazon EC2 Auto Scaling API, user phải có các quyền sau từ các AWS API khác để thực hiện thành công action tương ứng.

**Tạo Auto Scaling group (`autoscaling:CreateAutoScalingGroup`)**

- `iam:CreateServiceLinkedRole` – Để tạo service-linked role mặc định nếu role đó chưa tồn tại.
- `iam:PassRole` – Để truyền một IAM role cho service hoặc cho EC2 instance khi launch. Cần khi có cung cấp một service-linked role không mặc định, một IAM role cho lifecycle hook, hoặc một launch template chỉ định instance profile (một container chứa IAM role).
- `ec2:RunInstances` – Để launch instance khi có cung cấp launch template.
- `ec2:CreateTags` – Để gắn tag cho instance và volume khi launch, khi có cung cấp launch template có tag specification.

**Tạo lifecycle hook (`autoscaling:PutLifecycleHook`)**

- `iam:PassRole` – Để truyền một IAM role cho service. Cần khi có cung cấp IAM role.

**Attach một VPC Lattice target group (`autoscaling:AttachTrafficSources`)**

- `vpc-lattice:RegisterTargets` – Để tự động đăng ký instance với target group.

**Detach một VPC Lattice target group (`autoscaling:DetachTrafficSources`)**

- `vpc-lattice:DeregisterTargets` – Để tự động hủy đăng ký instance khỏi target group.

**Tạo launch configuration (`autoscaling:CreateLaunchConfiguration`)**

- `ec2:DescribeImages`
- `ec2:DescribeInstances`
- `ec2:DescribeInstanceAttribute`
- `ec2:DescribeKeyPairs`
- `ec2:DescribeSecurityGroups`
- `ec2:DescribeSpotInstanceRequests`
- `ec2:DescribeVpcClassicLink`
- `iam:PassRole` – Để truyền một IAM role cho EC2 instance khi launch. Cần khi launch configuration chỉ định instance profile (một container chứa IAM role).

**💡 Giải thích thêm**

Có quyền `autoscaling:*` thôi là chưa đủ — Auto Scaling gọi tiếp service khác **bằng quyền của user**, nên user phải có thêm các quyền đó:

| Action Auto Scaling | Quyền phụ | Khi nào cần |
|---|---|---|
| `CreateAutoScalingGroup` | `iam:CreateServiceLinkedRole` | Service-linked role mặc định chưa có |
| | `iam:PassRole` | Có role không mặc định / role cho lifecycle hook / instance profile trong launch template |
| | `ec2:RunInstances` | Dùng launch template |
| | `ec2:CreateTags` | Launch template có tag specification |
| `PutLifecycleHook` | `iam:PassRole` | Có chỉ định IAM role |
| `AttachTrafficSources` / `DetachTrafficSources` (VPC Lattice) | `vpc-lattice:RegisterTargets` / `DeregisterTargets` | Luôn |
| `CreateLaunchConfiguration` | 7 quyền `ec2:Describe*` + `iam:PassRole` | `PassRole` khi có instance profile |
