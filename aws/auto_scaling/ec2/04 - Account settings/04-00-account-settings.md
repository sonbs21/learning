# Amazon EC2 Auto Scaling account settings

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Amazon EC2 Auto Scaling account settings**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-account-settings.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên setting, giá trị và khái niệm giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Account setting hiện có](#1-account-setting-hiện-có)

Trang con: [04-01-manage-account-settings.md](04-01-manage-account-settings.md)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng **account setting** để kiểm soát việc một số tính năng của Amazon EC2 Auto Scaling có được bật (enabled) cho tài khoản AWS của bạn hay không. Mỗi account setting có một tên và một giá trị là `enabled` hoặc `disabled`.

> **Lưu ý**
> Mỗi account setting áp dụng cho toàn bộ tài khoản của bạn **trong một AWS Region**. Hãy cấu hình setting ở mọi Region mà bạn muốn nó có hiệu lực.

---

## 1. Account setting hiện có

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp account setting sau.

**`launchBeforeTerminate`**
Kiểm soát việc Amazon EC2 Auto Scaling có launch instance thay thế **trước khi** terminate instance mà nó thay thế hay không. Setting này áp dụng cho các group **không** định nghĩa instance maintenance policy hoặc không đặt instance refresh preferences. Để biết thêm, xem [Launch replacement instances before terminating old ones](../07%20-%20Auto%20Scaling%20groups/07-06-02-03-ec2-auto-scaling-launch-before-terminate-account-setting.md).
- Giá trị hợp lệ: `enabled` | `disabled`

**💡 Giải thích thêm**

| | |
|---|---|
| Phạm vi | Cả tài khoản, nhưng riêng từng Region |
| Setting duy nhất hiện có | `launchBeforeTerminate` (`enabled` / `disabled`) |
| Khi nào setting bị bỏ qua | Group đã có instance maintenance policy hoặc instance refresh preferences riêng |
