# Suspend processes

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Suspend processes**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/suspend-processes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên process (`Launch`, `Terminate`, `AZRebalance`…), *suspend/resume*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-09-00-as-suspend-resume-processes.md](08-09-00-as-suspend-resume-processes.md)

---

## Mục lục

1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

**📘 Theo docs AWS**

Để suspend một process của Auto Scaling group, dùng một trong các cách sau:

## 1. Console

**📘 Theo docs AWS**

**Để suspend một process**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **Advanced configurations**, **Edit**.
4. Ở **Suspended processes**, chọn process cần suspend.
5. Chọn **Update**.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Dùng lệnh [suspend-processes](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/suspend-processes.html) sau để suspend từng process.

```bash
aws autoscaling suspend-processes --auto-scaling-group-name my-asg --scaling-processes HealthCheck ReplaceUnhealthy
```

Để suspend mọi process, bỏ tùy chọn `--scaling-processes`, như sau.

```bash
aws autoscaling suspend-processes --auto-scaling-group-name my-asg
```

**💡 Giải thích thêm**

`--scaling-processes` liệt kê process cần suspend; bỏ tùy chọn này = suspend **tất cả**.
