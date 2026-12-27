# Manage account settings

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Manage account settings**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/account-settings-manage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút trên console, lệnh và tham số CLI giữ nguyên tiếng Anh; code block giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [04-00-account-settings.md](04-00-account-settings.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xem account setting](#1-xem-account-setting)
2. [Thay đổi một account setting](#2-thay-đổi-một-account-setting)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xem và thay đổi account setting bằng Amazon EC2 console hoặc AWS CLI. Account setting là **riêng cho từng AWS Region**. Danh sách account setting hiện có, xem [Available account setting](04-00-account-settings.md#1-account-setting-hiện-có).

---

## 1. Xem account setting

**📘 Theo docs AWS**

Bạn có thể xem mọi account setting hiện có cho tài khoản, hoặc một account setting cụ thể.

**Để xem account setting (console)**

1. Mở trang [Settings](https://console.aws.amazon.com/ec2/v2/home?#Settings:tab=autoscalingGroups) của Amazon EC2 console, rồi chọn tab **Auto Scaling groups**.
2. Trên thanh điều hướng phía trên màn hình, chọn AWS Region của account setting bạn muốn xem.
3. Phần **Launch before terminate** cho biết setting `launchBeforeTerminate` đang **Enabled** hay **Disabled**.

**Để xem tất cả account setting của tài khoản (AWS CLI)**
Dùng lệnh [describe-account-settings](https://docs.aws.amazon.com/cli/latest/reference/autoscaling/describe-account-settings.html). Bỏ tham số `--name` để trả về tất cả account setting.

```bash
aws autoscaling describe-account-settings
```

Sau đây là output ví dụ.

```json
{
    "Settings": [
        
        {
            "Name": "launchBeforeTerminate",
            "Value": "enabled",
            "EnforcementType": "none"
        }
    ]
}
```

**Để xem một account setting cụ thể của tài khoản (AWS CLI)**
Thêm tham số `--name` để trả về account setting đã chỉ định.

```bash
aws autoscaling describe-account-settings \
    --name launchBeforeTerminate
```

---

## 2. Thay đổi một account setting

**📘 Theo docs AWS**

Bạn có thể thay đổi account setting bất kỳ lúc nào.

**Để bật hoặc tắt một tính năng (console)**

1. Mở trang [Settings](https://console.aws.amazon.com/ec2/v2/home?#Settings:tab=autoscalingGroups) của Amazon EC2 console, rồi chọn tab **Auto Scaling groups**.
2. Trên thanh điều hướng phía trên màn hình, chọn AWS Region của account setting bạn muốn thay đổi.
3. Trong phần **Launch before terminate**, chọn **Manage**.
4. Để bật tính năng, chọn **Enable**. Để tắt tính năng, bỏ chọn **Enable**.
5. Chọn **Update launch before terminate**.

**Để bật hoặc tắt một tính năng (AWS CLI)**
Dùng lệnh [put-account-setting](https://docs.aws.amazon.com/cli/latest/reference/autoscaling/put-account-setting.html). Đặt tham số `--value` thành `enabled` hoặc `disabled`.

```bash
aws autoscaling put-account-setting \
    --name launchBeforeTerminate \
    --value enabled
```

**💡 Giải thích thêm**

| Việc | Console | AWS CLI |
|---|---|---|
| Xem | Settings → tab **Auto Scaling groups** → **Launch before terminate** | `describe-account-settings` (thêm `--name` để xem một setting) |
| Đổi | **Manage** → tick/bỏ **Enable** → **Update launch before terminate** | `put-account-setting --name … --value enabled\|disabled` |

Nhớ chọn đúng Region trước, vì setting là riêng từng Region.
