# Delete tags

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Delete tags**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/delete-tag.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-05-00-ec2-auto-scaling-tagging.md](07-05-00-ec2-auto-scaling-tagging.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa tag (console)](#1-xóa-tag-console)
2. [Xóa tag (AWS CLI)](#2-xóa-tag-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xóa một tag gắn với Auto Scaling group bất cứ lúc nào.

---

## 1. Xóa tag (console)

**📘 Theo docs AWS**

**Để xóa một tag**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh một group đang có.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Ở tab **Details**, chọn **Tags**, **Edit**.
4. Chọn **Remove** cạnh tag.
5. Chọn **Update**.

---

## 2. Xóa tag (AWS CLI)

**📘 Theo docs AWS**

Dùng lệnh [delete-tags](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-tags.html) để xóa một tag. Ví dụ, lệnh sau xóa tag có key là `environment`.

```bash
aws autoscaling delete-tags --tags "ResourceId=my-asg,ResourceType=auto-scaling-group,Key=environment"
```

Bạn phải chỉ định tag key, nhưng không bắt buộc chỉ định value. Nếu bạn chỉ định value và value đó **sai**, tag sẽ **không** bị xóa.

**💡 Giải thích thêm**

| `delete-tags` với | Kết quả |
|---|---|
| Chỉ `Key` | Tag bị xóa |
| `Key` + `Value` đúng | Tag bị xóa |
| `Key` + `Value` sai | Tag **không** bị xóa |

Nên cách đơn giản nhất là chỉ truyền `Key`, như lệnh mẫu của trang.
