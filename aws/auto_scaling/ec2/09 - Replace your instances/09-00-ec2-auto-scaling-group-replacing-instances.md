# Replace the instances in your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Replace the instances in your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-group-replacing-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Instance refresh*, *desired configuration*, *skip matching*, *checkpoint*, *bake time*, *rollback*, *minimum/maximum healthy percentage*, *instance warmup*, tên tham số API và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cung cấp các khả năng cho phép bạn thay thế Amazon EC2 instance trong Auto Scaling group sau khi cập nhật, như thêm một launch template mới với Amazon Machine Image (AMI) mới hoặc thêm instance type mới. Nó cũng giúp bạn hợp lý hóa việc cập nhật bằng cách cho bạn tùy chọn gộp chúng vào cùng thao tác thay thế instance.

Phần này gồm thông tin giúp bạn làm những việc sau:

- Bắt đầu instance refresh để thay thế instance trong Auto Scaling group.
- Khai báo các cập nhật cụ thể mô tả một desired configuration và cập nhật Auto Scaling group theo desired configuration đó.
- Bỏ qua việc thay thế các instance đã được cập nhật.
- Dùng checkpoint để cập nhật instance theo từng giai đoạn và kiểm tra instance tại các điểm cụ thể.
- Dùng bake time để tạm dừng ở cuối instance refresh nhằm xác thực health của instance.
- Nhận thông báo qua email khi tới một checkpoint.
- Dùng rollback để khôi phục Auto Scaling group về cấu hình nó đang dùng trước đó.
- Tự động rollback nếu instance refresh thất bại vì lý do nào đó hoặc nếu bất kỳ Amazon CloudWatch alarm nào bạn chỉ định chuyển sang trạng thái `ALARM`.
- Giới hạn vòng đời của instance để có phiên bản phần mềm và cấu hình instance nhất quán trên toàn Auto Scaling group.
- Thay root volume mà không terminate instance, giữ lại network interface, các volume không phải root, và IAM policy.

**💡 Giải thích thêm**

Hai công cụ của phần này:

| Công cụ | Dùng cho (theo danh sách trên) |
|---|---|
| Instance refresh | Thay instance / root volume theo cấu hình mới; skip matching, checkpoint, bake time, rollback |
| Maximum instance lifetime | Giới hạn tuổi instance để cấu hình nhất quán |

---

## 1. Các trang con

- [09-01 — Instance refresh](09-01-00-asg-instance-refresh.md)
- [09-02 — Maximum instance lifetime](09-02-asg-max-instance-lifetime.md)
