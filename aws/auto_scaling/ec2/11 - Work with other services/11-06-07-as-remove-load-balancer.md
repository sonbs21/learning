# Detach a target group or Classic Load Balancer from your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Detach a target group or Classic Load Balancer from your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-remove-load-balancer.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load balancer*, *target group*, *health check*, tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-06-00-autoscaling-load-balancer.md](11-06-00-autoscaling-load-balancer.md)

---

## Mục lục

0. [Detach load balancer](#0-detach-load-balancer)
1. [Tắt Elastic Load Balancing health check](#1-tắt-elastic-load-balancing-health-check)

---

## 0. Detach load balancer

**📘 Theo docs AWS**

Khi không còn cần load balancer, hãy dùng quy trình sau để detach nó khỏi Auto Scaling group.

**Detach load balancer khỏi group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn check box bên cạnh một group có sẵn.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Details**, chọn **Load balancing**, **Edit**.
4. Dưới **Load balancing**, làm một trong các việc sau:
   1. Với **Application, Network or Gateway Load Balancer target groups**, chọn biểu tượng xóa (X) bên cạnh target group.
   2. Với **Classic Load Balancers**, chọn biểu tượng xóa (X) bên cạnh load balancer.
5. Chọn **Update**.

---

## 1. Tắt Elastic Load Balancing health check

**📘 Theo docs AWS**

Khi detach xong target group, bạn có thể tắt Elastic Load Balancing health check.

**Tắt Elastic Load Balancing health check**

1. Trên tab **Details**, chọn **Health checks**, **Edit**.
2. Ở **Health checks**, **Additional health check types**, bỏ chọn **Turn on Elastic Load Balancing health checks**.
3. Chọn **Update**.

**💡 Giải thích thêm**

| Bước | Nơi thao tác | Hành động |
|---|---|---|
| Detach | Tab **Details** → **Load balancing**, **Edit** | Bấm (X) cạnh target group hoặc Classic Load Balancer |
| (Tùy chọn) Tắt ELB health check | Tab **Details** → **Health checks**, **Edit** | Bỏ chọn **Turn on Elastic Load Balancing health checks** |
