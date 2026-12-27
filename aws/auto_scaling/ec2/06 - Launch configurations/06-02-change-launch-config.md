# Change the launch configuration for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Change the launch configuration for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/change-launch-config.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút trên console, lệnh CLI giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [06-00-launch-configurations.md](06-00-launch-configurations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đổi launch configuration (console)](#1-đổi-launch-configuration-console)
2. [Đổi launch configuration (command line)](#2-đổi-launch-configuration-command-line)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Chúng tôi cung cấp thông tin về launch configuration cho những khách hàng chưa migrate từ launch configuration sang launch template. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

Chủ đề này mô tả cách gắn một launch configuration khác cho Auto Scaling group.

Sau khi bạn đổi launch configuration, mọi instance **mới** được launch bằng các tùy chọn cấu hình mới, nhưng instance **hiện có không bị ảnh hưởng**. Để biết thêm, xem [Update Auto Scaling instances](../07%20-%20Auto%20Scaling%20groups/07-04-update-auto-scaling-group.md#1-update-auto-scaling-instances).

---

## 1. Đổi launch configuration (console)

**📘 Theo docs AWS**

**Để đổi launch configuration cho Auto Scaling group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane bên trái, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
3. Tick check box bên cạnh Auto Scaling group.

   Một khung chia mở ra ở phần dưới của trang.

4. Trên tab **Details**, chọn **Launch configuration**, **Edit**.
5. Ở **Launch configuration**, chọn launch configuration.
6. Khi xong, chọn **Update**.

---

## 2. Đổi launch configuration (command line)

**📘 Theo docs AWS**

**Để đổi launch configuration cho Auto Scaling group bằng command line**

Bạn có thể dùng một trong các lệnh sau:

- [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) (AWS CLI)
- [Update-ASAutoScalingGroup](https://docs.aws.amazon.com/powershell/latest/reference/items/Update-ASAutoScalingGroup.html) (AWS Tools for Windows PowerShell)
