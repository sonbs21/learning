# Monitor Auto Scaling instances with impaired Amazon EBS volumes using health checks

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Monitor Auto Scaling instances with impaired Amazon EBS volumes using health checks**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/monitor-and-replace-instances-with-impaired-ebs-volumes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Amazon EBS health check*, *attached EBS status check*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật Amazon EBS health check cho group](#1-bật-amazon-ebs-health-check-cho-group)
   - [1.1 Group mới](#11-group-mới)
   - [1.2 Group hiện có](#12-group-hiện-có)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể bật Amazon EBS health check cho Auto Scaling group để đảm bảo Amazon EC2 Auto Scaling giám sát toàn bộ hệ thống mà ứng dụng của bạn chạy trên đó.

Sau khi bạn bật các health check này, Amazon EC2 Auto Scaling nhận kết quả của các Amazon EC2 status check được thực hiện trên các EBS volume gắn vào instance. Nếu một volume không truy cập được (not reachable) hoặc không vượt qua I/O status check, health check sẽ fail và instance tương ứng sẽ bị coi là unhealthy. Khi Amazon EC2 Auto Scaling phát hiện một instance unhealthy, nó sẽ thay thế instance đó.

Chủ đề này giả định bạn đã quen với attached EBS status check. Nếu chưa, xem phần [Attached EBS status checks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitoring-system-instance-status-check.html#attached-ebs-status-checks) trong *Amazon EC2 User Guide* để biết chi tiết. Chủ đề sau đây mô tả cách bật các health check của Amazon EC2 Auto Scaling dựa trên attached EBS status check.

> **Lưu ý**
> Bạn có thể bật Amazon EBS health check cho tất cả các Auto Scaling group của mình. Tuy nhiên, các health check này chỉ khả dụng cho [instance được xây dựng trên AWS Nitro System](https://docs.aws.amazon.com/ec2/latest/instancetypes/ec2-nitro-instances.html).

**💡 Giải thích thêm**

```
EC2 chạy attached EBS status check trên các volume gắn vào instance
   → volume not reachable HOẶC fail I/O status check
   → EBS health check của Auto Scaling fail → instance = unhealthy
   → Amazon EC2 Auto Scaling thay instance đó
(chỉ áp dụng cho instance chạy trên AWS Nitro System)
```

---

## 1. Bật Amazon EBS health check cho group

**📘 Theo docs AWS**

Bạn có thể bật Amazon EBS health check cho Auto Scaling group mới và hiện có.

### 1.1 Group mới

**📘 Theo docs AWS**

**Console**

**Bật Amazon EBS health check cho group mới**
Khi tạo Auto Scaling group, ở trang **Configure advanced options**, tại **Health checks**, **Additional health check types**, chọn **Turn on Amazon EBS health checks**. Sau đó, tại **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là khoảng thời gian Amazon EC2 Auto Scaling phải chờ trước khi kiểm tra trạng thái health của một instance sau khi instance đó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](10-01-02-health-check-grace-period.md).

**AWS CLI**

**Bật Amazon EBS health check cho group mới**
Thêm tùy chọn `--health-check-type` vào lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ sau chỉ định **`EBS`** cho tùy chọn `--health-check-type` của một Auto Scaling group mới tên `my-asg`.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EBS" --health-check-grace-period 60 ...
```

Bạn có thể chỉ định nhiều giá trị cho tùy chọn `--health-check-type`. Ví dụ, để thêm cả hai loại health check Amazon EBS và Elastic Load Balancing, dùng lệnh sau.

```
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EBS,ELB" --health-check-grace-period 60 ...
```

Tên giá trị phân biệt chữ hoa chữ thường.

### 1.2 Group hiện có

**📘 Theo docs AWS**

**Console**

**Bật Amazon EBS health check cho group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Trên thanh điều hướng ở đầu màn hình, chọn AWS Region mà bạn đã tạo Auto Scaling group.
3. Đánh dấu ô chọn bên cạnh một group hiện có.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
4. Trên tab **Details**, chọn **Health checks**, **Edit**.
5. Tại **Health checks**, **Additional health check types**, chọn **Turn on Amazon EBS health checks**.
6. Tại **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là khoảng thời gian Amazon EC2 Auto Scaling phải chờ trước khi kiểm tra trạng thái health của một instance sau khi instance đó vào trạng thái `InService`. Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](10-01-02-health-check-grace-period.md).
7. Chọn **Update**.

**AWS CLI**

**Bật Amazon EBS health check cho group hiện có**
Thêm tùy chọn `--health-check-type` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ sau chỉ định `EBS` cho tùy chọn `--health-check-type` của một Auto Scaling group hiện có tên `my-asg`.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EBS" --health-check-grace-period 60
```

Để dùng nhiều loại health check, bạn có thể chỉ định nhiều giá trị (ví dụ, `EBS,ELB`) cho tùy chọn `--health-check-type`.

Tên giá trị phân biệt chữ hoa chữ thường.

**💡 Giải thích thêm**

| | Group mới | Group hiện có |
|---|---|---|
| Console | Trang **Configure advanced options** khi tạo group | Tab **Details** → **Health checks** → **Edit** |
| CLI | `create-auto-scaling-group --health-check-type "EBS"` | `update-auto-scaling-group --health-check-type "EBS"` |
| Nhiều loại | `"EBS,ELB"` (phân biệt hoa thường) | `"EBS,ELB"` (phân biệt hoa thường) |

---

## 2. Các trang con

- [10-01-03-01 — Turn off the Amazon EBS health checks](10-01-03-01-turn-off-ebs-health-checks.md)
