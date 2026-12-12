# Giới hạn tốc độ request (throttling) của Elastic Load Balancing API

> Nguồn: [Request throttling for the Elastic Load Balancing API](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/elb-api-throttling.html)

- ELB **throttle** (giới hạn tốc độ) API request **theo từng AWS account, theo từng Region** để bảo vệ hiệu năng và tính sẵn sàng của dịch vụ.
- Request được tính dù bạn gọi trực tiếp hay được gọi **thay bạn** (ví dụ qua AWS Management Console hoặc ứng dụng bên thứ ba).
- Vượt giới hạn → lỗi mã **`ThrottlingException`**, thông điệp **`Rate exceeded`**.
- Khuyến nghị: xử lý throttling một cách mềm dẻo bằng **retry + exponential backoff có jitter**. Xem [Timeouts, retries, and backoff with jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/).
- Nếu bị throttle nhiều, có thể liên hệ **AWS Support**. Mỗi trường hợp được xem xét riêng; Support có thể tăng giới hạn **trong ngưỡng an toàn của hệ thống**.

## Cách áp dụng throttling

- ELB dùng thuật toán **[token bucket](https://en.wikipedia.org/wiki/Token_bucket)**.
- Mỗi account có một **bucket chứa một số token**. Số token trong bucket = giới hạn throttling tại một giây bất kỳ.
- Có hai bộ API, **mỗi bộ có bucket và token riêng**:
  - **ELB API version 2** — Application, Network, Gateway Load Balancer.
  - **ELB API version 1** — Classic Load Balancer.
- Các dịch vụ gọi ELB thay bạn (**Amazon EC2, Amazon ECS, Amazon EC2 Auto Scaling, AWS CloudFormation**) có **bucket riêng ở cấp account** → **không tiêu tốn token của bạn**.

## Giới hạn theo số request (request rate limiting)

- Bạn bị throttle theo **số lượng request**. **Mỗi request trừ 1 token**.
- Ví dụ: bucket cho action **không thay đổi dữ liệu (non-mutating)** có 40 token → bạn gọi được tối đa **40 request `Describe*` trong một giây**. Vượt quá 40 trong giây đó → bị throttle, các request còn lại trong giây đó thất bại.
- **Nạp lại (refill):** bucket được nạp token với tốc độ cố định mỗi giây cho tới khi đầy. Token nạp vào bucket đã đầy sẽ **bị bỏ**. Bucket không bao giờ vượt quá dung lượng tối đa.
- **Ví dụ:** bucket non-mutating có dung lượng 40 token, refill 10 token/giây. Gọi 40 request `DescribeLoadBalancers` trong một giây → bucket về 0. Nếu không gọi thêm, cần **4 giây** để bucket đầy lại 40 token.
- **Không cần đợi bucket đầy** mới gọi tiếp — token nạp lại dùng được ngay. Nếu dùng ngay khi có, bucket sẽ không bao giờ đạt mức tối đa.
- **Giới hạn cấp account** (dùng chung cho mọi ELB API action): dung lượng **40 token**, refill **10 token/giây**.

## Dung lượng bucket và tốc độ nạp theo nhóm action

Các action được chia nhóm, mỗi nhóm có giới hạn riêng:

- **Mutating actions** — tạo, sửa, xóa tài nguyên. Nói chung gồm mọi action không thuộc nhóm non-mutating. Giới hạn **thấp hơn** non-mutating.
- **Non-mutating actions** — lấy thông tin tài nguyên. Thường có giới hạn **cao nhất**.
- **Resource-intensive actions** — tốn nhiều thời gian và tài nguyên nhất. Giới hạn **thấp hơn** mutating, throttle **riêng** với các mutating action khác.
- **Registration actions** — đăng ký/hủy đăng ký target. Throttle **riêng** với các mutating action khác.
- **Uncategorized actions** — có dung lượng bucket và tốc độ nạp riêng, dù thuộc về một nhóm nào đó.

**Bảng 1 — Giới hạn mặc định cho các nhóm:**

| Nhóm | Action ELBv2 | Action ELBv1 | Dung lượng bucket | Refill/giây |
|---|---|---|---|---|
| Resource-intensive | `CreateLoadBalancer`, `SetSubnets` | `CreateLoadBalancer`, `AttachLoadBalancerToSubnets`, `DetachLoadBalancerFromSubnets`, `EnableAvailabilityZonesForLoadBalancer`, `DisableAvailabilityZonesForLoadBalancer` | 10 | 0.2 † |
| Registration | `RegisterTargets`, `DeregisterTargets` | `RegisterInstancesWithLoadBalancer`, `DeregisterInstancesFromLoadBalancer` | 20 | 4 |
| Non-mutating | `DescribeAccountLimits`, `DescribeCapacityReservation`, `DescribeListenerAttributes`, `DescribeListenerCertificates`, `DescribeListeners`, `DescribeLoadBalancerAttributes`, `DescribeLoadBalancers`, `DescribeRules`, `DescribeSSLPolicies`, `DescribeTags`, `DescribeTargetGroupAttributes`, `DescribeTargetGroups`, `DescribeTargetHealth` | `Describe*` | 200 | 50 |
| Mutating | `AddListenerCertificates`, `AddTags`, `CreateListener`, `CreateRule`, `CreateTargetGroup`, `DeleteListener`, `DeleteLoadBalancer`, `DeleteRule`, `DeleteTargetGroup`, `ModifyCapacityReservation`, `ModifyIpPools`, `ModifyListener`, `ModifyListenerAttributes`, `ModifyLoadBalancerAttributes`, `ModifyRule`, `ModifyTargetGroup`, `ModifyTargetGroupAttributes`, `RemoveListenerCertificates`, `RemoveTags`, `SetIpAddressType`, `SetRulePriorities`, `SetSecurityGroups` | `AddTags`, `ApplySecurityGroupsToLoadBalancer`, `ConfigureHealthCheck`, `CreateAppCookieStickinessPolicy`, `CreateLbCookieStickinessPolicy`, `CreateLoadBalancerListener`, `CreateLoadBalancerPolicy`, `Delete*`, `ModifyLoadBalancerAttributes`, `RemoveTags`, `SetLoadBalancer*` | 20 | 3 |

**Bảng 2 — Action không phân nhóm (chỉ ELBv2):**

| Action ELBv2 | Dung lượng bucket | Refill/giây |
|---|---|---|
| `CreateTrustStore` | 10 | 0.2 † |
| `AddTrustStoreRevocations`, `DeleteSharedTrustStoreAssociation`, `DeleteTrustStore`, `ModifyTrustStore`, `RemoveTrustStoreRevocations` | 10 | 0.2 † |
| `GetResourcePolicy`, `GetTrustStoreCaCertificatesBundle`, `GetTrustStoreRevocationContent` | 20 | 4 |
| `DescribeTrustStoreAssociations`, `DescribeTrustStoreRevocations`, `DescribeTrustStores` | 40 | 10 |

**†** Tốc độ nạp lẻ (phân số) cần **vài giây** mới tạo ra được một token đầy đủ (ví dụ 0.2 token/giây → 5 giây mới có 1 token).

## Giám sát API request

Dùng **AWS CloudTrail** để giám sát ELB API request. Xem [Ghi log API call bằng AWS CloudTrail](07-log-api-calls-cloudtrail.md).
