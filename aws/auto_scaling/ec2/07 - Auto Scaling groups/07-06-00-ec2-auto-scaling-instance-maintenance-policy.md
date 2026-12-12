# Instance maintenance policies

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Instance maintenance policies**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-instance-maintenance-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *instance maintenance policy*, *minimum/maximum healthy percentage* giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## 1. Instance maintenance policy là gì

**📘 Theo docs AWS**

Bạn có thể cấu hình một instance maintenance policy cho Auto Scaling group để đáp ứng các yêu cầu capacity cụ thể trong những sự kiện khiến instance bị thay thế, như instance refresh hoặc quá trình health check.

Ví dụ, giả sử bạn có một Auto Scaling group với số instance nhỏ. Bạn muốn tránh gián đoạn có thể xảy ra khi terminate rồi mới thay thế một instance lúc health check cho thấy instance bị suy giảm (impaired). Với instance maintenance policy, bạn có thể đảm bảo Amazon EC2 Auto Scaling **launch instance mới trước**, rồi chờ nó sẵn sàng hoàn toàn, sau đó mới terminate instance không healthy.

Instance maintenance policy cũng giúp bạn giảm thiểu gián đoạn trong trường hợp nhiều instance bị thay thế cùng lúc. Bạn đặt các tham số minimum healthy percentage và maximum healthy percentage cho policy, và Auto Scaling group chỉ có thể tăng và giảm capacity **trong khoảng min–max đó** khi thay thế instance. Khoảng càng rộng thì số instance có thể được thay thế cùng lúc càng nhiều.

**💡 Giải thích thêm**

- Instance maintenance policy quy định cách group **thay** instance (ví dụ khi instance refresh hay health check thất bại), chứ không quy định cách group scale.
- Hai núm điều chỉnh:
  - **Minimum healthy percentage**: capacity được phép **giảm** xuống thấp nhất bao nhiêu trong lúc thay.
  - **Maximum healthy percentage**: capacity được phép **tăng** lên cao nhất bao nhiêu trong lúc thay.
- Khoảng min–max **rộng** → thay được **nhiều** instance cùng lúc. Khoảng **hẹp** → thay ít một.
- Ví dụ trong trang (group nhỏ, không muốn hụt instance): chọn "launch mới trước, terminate cũ sau".

---

## 2. Các trang con

**📘 Theo docs AWS**

- [Instance maintenance policy for Auto Scaling group](07-06-01-instance-maintenance-policy-overview-and-considerations.md)
- [Set an instance maintenance policy on your Auto Scaling groups](07-06-02-00-set-instance-maintenance-policy-on-group.md)
