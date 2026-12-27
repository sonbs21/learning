# Turn off the Amazon EBS health checks for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Turn off the Amazon EBS health checks for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/turn-off-ebs-health-checks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Amazon EBS health check*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-03-00-monitor-and-replace-instances-with-impaired-ebs-volumes.md](10-01-03-00-monitor-and-replace-instances-with-impaired-ebs-volumes.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tắt Amazon EBS health check (console)](#1-tắt-amazon-ebs-health-check-console)
2. [Tắt Amazon EBS health check (AWS CLI)](#2-tắt-amazon-ebs-health-check-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề sau đây mô tả cách tắt Amazon EBS health check cho một Auto Scaling group. Nếu bạn không cần Amazon EBS health check nữa, hãy dùng quy trình sau để tắt chúng.

---

## 1. Tắt Amazon EBS health check (console)

**📘 Theo docs AWS**

**Tắt Amazon EBS health check cho một group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh một group hiện có.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Details**, chọn **Health checks**, **Edit**.
4. Tại **Health checks**, **Additional health check types**, bỏ chọn **Turn on Amazon EBS health checks**.
5. Chọn **Update**.

---

## 2. Tắt Amazon EBS health check (AWS CLI)

**📘 Theo docs AWS**

**Tắt Amazon EBS health check cho một group**
Để cập nhật health check của một Auto Scaling group sao cho nó không dùng Amazon EBS health check nữa, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Thêm tùy chọn `--health-check-type` với giá trị `EC2`.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --health-check-type "EC2"
```

Để tắt Amazon EBS health check mà không tắt các loại health check khác (như Elastic Load Balancing), bạn phải chỉ định các loại đó thay cho `EC2`. Ví dụ, với Elastic Load Balancing health check, chỉ định `ELB` cho tùy chọn `--health-check-type`.

Tên giá trị phân biệt chữ hoa chữ thường.

**💡 Giải thích thêm**

| Đang dùng | Muốn giữ lại | Giá trị `--health-check-type` |
|---|---|---|
| EBS | Chỉ EC2 | `"EC2"` |
| EBS + ELB | ELB | `"ELB"` |
