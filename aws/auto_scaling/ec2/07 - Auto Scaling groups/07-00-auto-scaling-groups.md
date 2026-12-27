# Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/auto-scaling-groups.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật (Auto Scaling group, desired capacity, scaling policy…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Auto Scaling group là gì](#1-auto-scaling-group-là-gì)
2. [Kích thước group, health check và scaling](#2-kích-thước-group-health-check-và-scaling)
3. [On-Demand và Spot Instance](#3-on-demand-và-spot-instance)
4. [Phân bố theo Availability Zone](#4-phân-bố-theo-availability-zone)
5. [Các trang con](#5-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
> Nếu bạn mới làm quen với Auto Scaling group, hãy làm theo các bước trong tutorial [Create your first Auto Scaling group](../03%20-%20Get%20started/03-01-tutorial-create-your-first-auto-scaling-group.md) để bắt đầu và xem Auto Scaling group phản ứng thế nào khi một instance trong group bị terminate.

---

## 1. Auto Scaling group là gì

**📘 Theo docs AWS**

Một *Auto Scaling group* chứa một tập EC2 instance được coi như một nhóm logic, phục vụ mục đích scale tự động và quản lý. Auto Scaling group cũng cho phép bạn dùng các tính năng của Amazon EC2 Auto Scaling như thay thế instance theo health check và scaling policy. Cả việc duy trì số lượng instance trong Auto Scaling group lẫn việc scale tự động đều là chức năng cốt lõi của dịch vụ Amazon EC2 Auto Scaling.

---

## 2. Kích thước group, health check và scaling

**📘 Theo docs AWS**

Kích thước của Auto Scaling group phụ thuộc vào số instance bạn đặt làm desired capacity. Bạn có thể điều chỉnh kích thước để đáp ứng nhu cầu, bằng tay hoặc bằng scale tự động.

Auto Scaling group bắt đầu bằng việc launch đủ instance để đạt desired capacity. Nó duy trì số instance này bằng cách thực hiện health check định kỳ trên các instance trong group. Auto Scaling group tiếp tục duy trì một số instance cố định ngay cả khi một instance trở nên unhealthy. Nếu một instance trở nên unhealthy, group terminate instance unhealthy đó và launch một instance khác để thay thế. Để biết thêm, xem [Health checks for instances in an Auto Scaling group](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).

Bạn có thể dùng scaling policy để tăng hoặc giảm số instance trong group một cách động, đáp ứng điều kiện thay đổi. Khi scaling policy có hiệu lực, Auto Scaling group điều chỉnh desired capacity của group, trong khoảng giữa giá trị capacity minimum và maximum bạn chỉ định, và launch hoặc terminate instance khi cần. Bạn cũng có thể scale theo lịch. Để biết thêm, xem [Choose your scaling method](../08%20-%20Scale%20your%20group/08-01-scaling-overview.md).

**💡 Giải thích thêm**

```
minimum ≤ desired capacity ≤ maximum
   │
   ├── health check định kỳ: instance unhealthy → terminate → launch instance thay thế (giữ đủ desired)
   └── scaling policy / lịch: điều chỉnh desired trong khoảng [min, max] → launch hoặc terminate
```

---

## 3. On-Demand và Spot Instance

**📘 Theo docs AWS**

Khi tạo Auto Scaling group, bạn có thể chọn launch On-Demand Instance, Spot Instance, hoặc cả hai. Bạn chỉ có thể chỉ định nhiều purchase option cho Auto Scaling group **khi dùng launch template**. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

Spot Instance cho bạn truy cập vào capacity EC2 chưa dùng tới với mức giảm giá sâu so với giá On-Demand. Để biết thêm, xem [Amazon EC2 Spot Instances](https://aws.amazon.com/ec2/spot/pricing/). Có những khác biệt chính giữa Spot Instance và On-Demand Instance:

- Giá của Spot Instance thay đổi theo nhu cầu
- Amazon EC2 có thể terminate một Spot Instance riêng lẻ khi khả năng sẵn có hoặc giá của Spot Instance thay đổi

Khi một Spot Instance bị terminate, Auto Scaling group cố gắng launch một instance thay thế để duy trì desired capacity của group.

**💡 Giải thích thêm**

| | On-Demand | Spot |
|---|---|---|
| Giá | — | Giảm sâu so với On-Demand, thay đổi theo nhu cầu |
| Bị EC2 terminate | — | Có thể, khi khả năng sẵn có/giá Spot thay đổi |
| Khi bị terminate | — | Group cố launch instance thay thế để giữ desired capacity |

Muốn trộn nhiều purchase option trong một group thì phải dùng launch template.

---

## 4. Phân bố theo Availability Zone

**📘 Theo docs AWS**

Khi instance được launch, nếu bạn đã chỉ định nhiều Availability Zone, desired capacity được phân bố qua các Availability Zone này. Nếu có một scaling action xảy ra, Amazon EC2 Auto Scaling tự động duy trì cân bằng giữa tất cả Availability Zone bạn chỉ định.

---

## 5. Các trang con

**📘 Theo docs AWS**

- [Create Auto Scaling groups using launch templates](07-01-00-create-auto-scaling-groups-launch-template.md)
- [Create Auto Scaling groups using launch configurations](07-02-00-create-auto-scaling-groups-launch-configuration.md)
- [Launch instances synchronously](07-03-00-launch-instances-synchronously.md)
- [Update an Auto Scaling group](07-04-update-auto-scaling-group.md)
- [Tag Auto Scaling groups and instances](07-05-00-ec2-auto-scaling-tagging.md)
- [Instance maintenance policies](07-06-00-ec2-auto-scaling-instance-maintenance-policy.md)
- [Amazon EC2 Auto Scaling lifecycle hooks](07-07-00-lifecycle-hooks.md)
- [Decrease latency for applications with long boot times using warm pools](07-08-00-ec2-auto-scaling-warm-pools.md)
- [Auto Scaling group zonal shift](07-09-00-ec2-auto-scaling-zonal-shift.md)
- [Auto Scaling group Availability Zone distribution](07-10-ec2-auto-scaling-availability-zone-balanced.md)
- [Detach or attach instances from your Auto Scaling group](07-11-ec2-auto-scaling-detach-attach-instances.md)
- [Temporarily remove instances from your Auto Scaling group](07-12-as-enter-exit-standby.md)
- [Delete your Auto Scaling infrastructure](07-13-00-as-process-shutdown.md)
