# Set an instance maintenance policy on your Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set an instance maintenance policy on your Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/set-instance-maintenance-policy-on-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-06-00-ec2-auto-scaling-instance-maintenance-policy.md](07-06-00-ec2-auto-scaling-instance-maintenance-policy.md)

---

## 1. Đặt policy trên group

**📘 Theo docs AWS**

Bạn có thể tạo instance maintenance policy khi tạo Auto Scaling group. Bạn cũng có thể tạo nó cho group đang có.

Khi đặt instance maintenance policy trên Auto Scaling group, bạn không còn phải chỉ định giá trị cho các tham số minimum healthy percentage và maximum healthy percentage của tính năng instance refresh nữa, trừ khi bạn muốn ghi đè (override) instance maintenance policy.

Trên console, Amazon EC2 Auto Scaling cung cấp các tùy chọn để giúp bạn bắt đầu.

**💡 Giải thích thêm**

- Policy đặt được **lúc tạo** group hoặc **sau** trên group có sẵn.
- Có policy trên group rồi thì mỗi lần chạy instance refresh **không cần** nhập lại min/max healthy percentage. Chỉ nhập khi muốn ghi đè policy cho lần refresh đó.

---

## 2. Các trang con

**📘 Theo docs AWS**

- [Set an instance maintenance policy](07-06-02-01-set-instance-maintenance-policy.md)
- [Remove an instance maintenance policy](07-06-02-02-remove-instance-maintenance-policy.md)
- [Launch replacement instances before terminating old ones](07-06-02-03-ec2-auto-scaling-launch-before-terminate-account-setting.md)
