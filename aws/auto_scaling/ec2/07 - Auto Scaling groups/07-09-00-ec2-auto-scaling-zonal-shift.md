# Auto Scaling group zonal shift

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling group zonal shift**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-zonal-shift.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *zonal shift*, *zonal autoshift*, *prescaled*, tên tùy chọn (**Ignore unhealthy**, **Replace unhealthy**…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các khái niệm zonal shift của Auto Scaling group](#1-các-khái-niệm-zonal-shift-của-auto-scaling-group)
2. [Zonal shift hoạt động thế nào với Auto Scaling group](#2-zonal-shift-hoạt-động-thế-nào-với-auto-scaling-group)
3. [Best practice khi dùng zonal shift](#3-best-practice-khi-dùng-zonal-shift)
4. [Các trang con](#4-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Zonal shift là một khả năng của Amazon Application Recovery Controller (ARC). Với zonal shift, bạn có thể nhanh chóng phục hồi khỏi sự suy giảm của ứng dụng trong một Availability Zone chỉ bằng một thao tác. Khi bạn bật zonal shift cho một Auto Scaling group, group được đăng ký với dịch vụ ARC zonal shift. Sau đó, bạn có thể bắt đầu một zonal shift bằng AWS Management Console, AWS CLI hoặc API, và Auto Scaling group coi Availability Zone có zonal shift đang hoạt động là bị suy giảm (impaired).

**💡 Giải thích thêm**

```
bật zonal shift cho group → group đăng ký với ARC zonal shift
bắt đầu zonal shift cho một AZ (console / CLI / API)
        → Auto Scaling group coi AZ đó là impaired
```

---

## 1. Các khái niệm zonal shift của Auto Scaling group

**📘 Theo docs AWS**

Trước khi tiếp tục, hãy đảm bảo bạn quen với các khái niệm cốt lõi sau liên quan tới việc tích hợp với ARC zonal shift.

**ARC zonal shift**

Auto Scaling có thể đăng ký Auto Scaling group với ARC zonal shift khi bạn bật tính năng này. Sau khi đăng ký, bạn có thể xem tài nguyên bằng API [ARC `ListManagedResources`](https://docs.aws.amazon.com/arc-zonal-shift/latest/api/API_ListManagedResources.html). Để biết thêm, xem [Zonal shift in ARC](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.html) trong *Amazon Application Recovery Controller (ARC) Developer Guide*.

**Availability Zone rebalancing**

Auto Scaling cố giữ capacity ở mỗi Availability Zone cân bằng. Khi xảy ra mất cân bằng giữa các Availability Zone, Auto Scaling tự động cố khắc phục. Để biết thêm, xem [Instance distribution](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-01-auto-scaling-benefits.md#31-phân-bố-instance).

**Dynamic scaling**

Dynamic scaling scale desired capacity của Auto Scaling group dựa trên metric bạn chọn bằng scaling policy. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](../08%20-%20Scale%20your%20group/08-06-00-as-scale-based-on-demand.md).

**Health check**

Auto Scaling định kỳ kiểm tra health status của mọi instance trong Auto Scaling group để đảm bảo chúng đang chạy và ở tình trạng tốt. Khi phát hiện instance unhealthy, Auto Scaling đánh dấu nó để thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

**Instance refresh**

Bạn có thể dùng instance refresh để cập nhật instance trong Auto Scaling group. Sau khi instance refresh bắt đầu, Auto Scaling cố thay mọi instance trong group. Để biết thêm, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).

**Prescaled**

Bạn chịu được việc mất một Availability Zone vì có đủ capacity ở các Availability Zone còn lại cho ứng dụng.

**Scaling out**

Khi bạn tăng desired capacity của Auto Scaling group, Auto Scaling cố launch thêm instance để đáp ứng desired capacity mới. Mặc định, Auto Scaling launch instance theo cách cân bằng để duy trì capacity bằng nhau giữa các Availability Zone được bật trong group.

---

## 2. Zonal shift hoạt động thế nào với Auto Scaling group

**📘 Theo docs AWS**

Giả sử bạn có một Auto Scaling group với các Availability Zone sau:

- `us-east-1a`
- `us-east-1b`
- `us-east-1c`

Bạn bật zonal shift ở mọi Availability Zone và nhận thấy lỗi ở `us-east-1a` nên bạn kích hoạt một zonal shift. Các hành vi sau xảy ra khi zonal shift được kích hoạt ở `us-east-1a`.

- **Scaling out** – Auto Scaling sẽ launch mọi yêu cầu capacity mới ở các Availability Zone healthy (`us-east-1b` và `us-east-1c`).
- **Dynamic scaling** – Auto Scaling sẽ chặn scaling policy **giảm** desired capacity ở mọi Availability Zone. Auto Scaling sẽ không chặn scaling policy **tăng** desired capacity ở mọi Availability Zone.
- **Instance refresh** – Auto Scaling sẽ kéo dài timeout cho mọi tiến trình instance refresh bị trì hoãn trong khi zonal shift đang hoạt động.

Bảng sau mô tả hành vi health check cho từng lựa chọn khi zonal shift được kích hoạt ở `us-east-1a`.

| Lựa chọn hành vi health check cho AZ bị suy giảm | Hành vi health check |
|---|---|
| Replace unhealthy | Instance có vẻ unhealthy sẽ được thay ở mọi Availability Zone (`us-east-1a`, `us-east-1b` và `us-east-1c`). |
| Ignore unhealthy | Instance có vẻ unhealthy sẽ được thay ở `us-east-1b` và `us-east-1c`. Instance sẽ **không** được thay ở Availability Zone có zonal shift đang hoạt động (`us-east-1a`). |

**💡 Giải thích thêm**

Khi zonal shift đang hoạt động ở `us-east-1a`, theo ví dụ của trang:

| Cơ chế | Hành vi |
|---|---|
| Scale out | Instance mới chỉ launch ở `us-east-1b`, `us-east-1c` |
| Dynamic scaling | Giảm desired capacity: **bị chặn**. Tăng: vẫn được |
| Instance refresh | Timeout được kéo dài nếu bị trì hoãn |
| Health check | Replace unhealthy: thay ở cả 3 AZ. Ignore unhealthy: không thay ở `us-east-1a` |

---

## 3. Best practice khi dùng zonal shift

**📘 Theo docs AWS**

Để duy trì high availability cho ứng dụng khi dùng zonal shift, AWS khuyến nghị các best practice sau:

- Theo dõi thông báo EventBridge để biết khi nào có sự kiện suy giảm Availability Zone đang diễn ra. Để biết thêm, xem [Use EventBridge to handle Auto Scaling events](../11%20-%20Work%20with%20other%20services/11-08-00-automating-ec2-auto-scaling-with-eventbridge.md).
- Dùng scaling policy với ngưỡng phù hợp để đảm bảo bạn có đủ capacity chịu được việc mất một Availability Zone.
- Đặt instance maintenance policy với minimum healthy percentage là 100. Với thiết lập này, Auto Scaling chờ instance mới sẵn sàng sử dụng trước khi terminate instance unhealthy.

Với khách hàng prescaled, AWS cũng khuyến nghị:

- Chọn **Ignore unhealthy** làm hành vi health check cho Availability Zone bị suy giảm, vì bạn không cần thay instance unhealthy trong sự kiện suy giảm.
- Dùng zonal autoshift trong ARC cho Auto Scaling group. Khả năng zonal autoshift trong ARC cho phép AWS chuyển traffic của một tài nguyên ra khỏi một Availability Zone khi AWS phát hiện suy giảm ở Availability Zone đó. Để biết thêm, xem [Zonal autoshift in ARC](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-autoshift.html) trong *Amazon Application Recovery Controller (ARC) Developer Guide*.

Với khách hàng dùng load balancer tắt cross-zone, AWS cũng khuyến nghị:

- Dùng **balanced only** cho Availability Zone distribution.
- Nếu bạn dùng zonal shift trên cả Auto Scaling group lẫn load balancer, hãy hủy zonal shift trên Auto Scaling group trước. Sau đó, chờ capacity cân bằng lại giữa mọi Availability Zone rồi mới hủy zonal shift trên load balancer.
- Do có khả năng capacity mất cân bằng khi bạn bật zonal shift và dùng load balancer tắt cross-zone, Auto Scaling có thêm một bước xác thực. Nếu bạn đang làm theo best practice, bạn có thể xác nhận khả năng này bằng cách chọn checkbox trên AWS Management Console hoặc dùng flag `skip-zonal-shift-validation` trong `CreateAutoScalingGroup`, `UpdateAutoScalingGroup` hoặc `AttachTrafficSources`.

Để biết thêm về việc dùng zonal shift với Auto Scaling group, xem bài AWS Compute Blog [Using zonal shift with Amazon EC2 Auto Scaling](https://aws.amazon.com/blogs/compute/using-zonal-shift-with-amazon-ec2-auto-scaling/).

**💡 Giải thích thêm**

| Ai | Khuyến nghị |
|---|---|
| Mọi người | Theo dõi EventBridge; scaling policy đủ capacity khi mất 1 AZ; maintenance policy min healthy 100% |
| Prescaled | **Ignore unhealthy**; dùng zonal autoshift trong ARC |
| Load balancer tắt cross-zone | AZ distribution **balanced only**; hủy zonal shift ở ASG trước, chờ cân bằng, rồi mới hủy ở load balancer; xác nhận bước validation (checkbox hoặc `skip-zonal-shift-validation`) |

---

## 4. Các trang con

- [07-09-01 — Enable zonal shift using the AWS Management Console or the AWS CLI](07-09-01-asg-zonal-shift-enable.md)
