# Set the health check grace period for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set the health check grace period for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/health-check-grace-period.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Health check grace period*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đặt health check grace period cho group](#1-đặt-health-check-grace-period-cho-group)
   - [1.1 Group mới](#11-group-mới)
   - [1.2 Group hiện có](#12-group-hiện-có)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi một health check của Amazon EC2 Auto Scaling xác định một instance `InService` unhealthy, nó thay bằng một instance mới. Health check grace period chỉ định khoảng thời gian tối thiểu (tính bằng giây) giữ một instance mới in service trước khi terminate nó nếu nó bị phát hiện unhealthy.

Một trường hợp dùng ví dụ có thể là yêu cầu Amazon EC2 Auto Scaling tránh hành động nếu Elastic Load Balancing health check thất bại mà nguyên nhân là instance vẫn đang khởi tạo. Elastic Load Balancing health check chạy song song, bắt đầu khi instance được đăng ký với load balancer. Grace period ngăn Amazon EC2 Auto Scaling đánh dấu instance mới launch là `Unhealthy` và terminate chúng không cần thiết nếu chúng không qua ngay các health check này sau khi vào trạng thái `InService`.

Trên console, mặc định health check grace period là 300 giây khi bạn tạo Auto Scaling group. Giá trị mặc định là 0 giây khi bạn tạo Auto Scaling group bằng AWS CLI hoặc SDK. Giá trị 0 tắt health check grace period.

Đặt giá trị này quá cao làm giảm hiệu quả của health check của Amazon EC2 Auto Scaling. Nếu bạn dùng lifecycle hook cho việc launch instance, bạn có thể đặt health check grace period là 0. Với lifecycle hook, Amazon EC2 Auto Scaling cung cấp cách đảm bảo instance luôn được khởi tạo xong trước khi vào trạng thái `InService`. Để biết thêm, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

Grace period áp dụng cho các instance sau:

- Instance mới launch
- Instance được đưa trở lại phục vụ sau khi ở standby
- Instance bạn attach thủ công vào group

> **Quan trọng**
> Trong health check grace period, nếu Amazon EC2 Auto Scaling phát hiện một instance không còn ở trạng thái Amazon EC2 `running`, nó lập tức đánh dấu instance `Unhealthy` và thay nó. Ví dụ, nếu bạn stop một instance trong Auto Scaling group, nó bị đánh dấu `Unhealthy` và bị thay.

**💡 Giải thích thêm**

| | Console | CLI / SDK |
|---|---|---|
| Mặc định khi tạo group | 300 giây | 0 giây (= tắt) |

- Quá cao → health check kém hiệu quả; dùng lifecycle hook khi launch → có thể đặt 0.
- Áp dụng cho: instance mới launch, instance ra khỏi standby, instance attach thủ công.
- Grace period **không** che trạng thái khác `running` → vẫn bị thay ngay.

---

## 1. Đặt health check grace period cho group

**📘 Theo docs AWS**

Bạn có thể đặt health check grace period cho Auto Scaling group mới và hiện có.

### 1.1 Group mới

**📘 Theo docs AWS**

**Console**

**Để sửa health check grace period cho group mới**

Khi tạo Auto Scaling group, nhập khoảng thời gian (tính bằng giây) trên trang **Configure advanced options**, **Health checks**, **Health check grace period**. Đây là khoảng thời gian Amazon EC2 Auto Scaling phải chờ trước khi kiểm tra health status của instance sau khi nó vào trạng thái `InService`.

**AWS CLI**

**Để sửa health check grace period cho group mới**

Thêm tùy chọn `--health-check-grace-period` vào lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ sau cấu hình health check grace period với giá trị `60` giây cho Auto Scaling group mới tên `my-asg`.

```bash
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-grace-period 60 ...
```

### 1.2 Group hiện có

**📘 Theo docs AWS**

**Console**

**Để sửa health check grace period cho group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Trên navigation bar ở đầu màn hình, chọn AWS Region bạn đã tạo Auto Scaling group.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Trên tab **Details**, chọn **Health checks**, **Edit**.
5. Dưới **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là khoảng thời gian Amazon EC2 Auto Scaling phải chờ trước khi kiểm tra health status của instance sau khi nó vào trạng thái `InService`.
6. Chọn **Update**.

**AWS CLI**

**Để sửa health check grace period cho group hiện có**

Thêm tùy chọn `--health-check-grace-period` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ sau cấu hình health check grace period với giá trị `120` giây cho Auto Scaling group hiện có tên `my-asg`.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-grace-period 120
```

> **Lưu ý**
> AWS khuyến nghị mạnh mẽ đặt thêm default instance warm-up time cho Auto Scaling group. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**💡 Giải thích thêm**

| | Console | CLI |
|---|---|---|
| Group mới | **Configure advanced options** → **Health checks** → **Health check grace period** | `create-auto-scaling-group --health-check-grace-period` |
| Group hiện có | **Details** → **Health checks** → **Edit** | `update-auto-scaling-group --health-check-grace-period` |
