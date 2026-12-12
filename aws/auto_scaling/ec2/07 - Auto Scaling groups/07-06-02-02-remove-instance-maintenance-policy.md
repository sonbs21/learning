# Remove an instance maintenance policy

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Remove an instance maintenance policy**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/remove-instance-maintenance-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-06-02-00-set-instance-maintenance-policy-on-group.md](07-06-02-00-set-instance-maintenance-policy-on-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa policy (console)](#1-xóa-policy-console)
2. [Xóa policy (AWS CLI)](#2-xóa-policy-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu muốn ngừng dùng instance maintenance policy với Auto Scaling group, bạn có thể xóa nó.

> **Lưu ý**
> Sau khi bạn xóa instance maintenance policy, group quay về mặc định của account. Nếu account setting `launchBeforeTerminate` đang được bật, việc thay thế dùng minimum healthy percentage 100 và maximum 110. Để biết thêm, xem [Launch replacement instances before terminating old ones](07-06-02-03-ec2-auto-scaling-launch-before-terminate-account-setting.md).

---

## 1. Xóa policy (console)

**📘 Theo docs AWS**

**Để xóa instance maintenance policy (console)**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Trên navigation bar ở đầu màn hình, chọn AWS Region nơi bạn đã tạo Auto Scaling group.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Ở tab **Details**, chọn **Instance maintenance policy**, **Edit**.
5. Chọn **No instance maintenance policy**.
6. Chọn **Update**.

---

## 2. Xóa policy (AWS CLI)

**📘 Theo docs AWS**

**Để xóa instance maintenance policy (AWS CLI)**

Thêm tùy chọn `--instance-maintenance-policy` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ sau xóa instance maintenance policy khỏi Auto Scaling group được chỉ định.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --instance-maintenance-policy '{
      "MinHealthyPercentage": -1,
      "MaxHealthyPercentage": -1
    }'
```

**💡 Giải thích thêm**

- Trên CLI, ví dụ của trang không dùng lệnh xóa riêng. Bạn xóa policy bằng cách đặt cả hai giá trị về **`-1`** qua `update-auto-scaling-group`.
- Xóa policy rồi thì group quay về **mặc định của account**: nếu account đã bật `launchBeforeTerminate` thì việc thay thế vẫn dùng 100/110.
