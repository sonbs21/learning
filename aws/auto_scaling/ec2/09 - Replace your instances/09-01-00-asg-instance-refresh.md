# Use an instance refresh to update instances in an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use an instance refresh to update instances in an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-instance-refresh.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Instance refresh*, *desired configuration*, *skip matching*, *checkpoint*, *bake time*, *rollback*, *minimum/maximum healthy percentage*, *instance warmup*, tên tham số API và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-00-ec2-auto-scaling-group-replacing-instances.md](09-00-ec2-auto-scaling-group-replacing-instances.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng instance refresh để cập nhật các instance trong Auto Scaling group. Tính năng này có thể hữu ích khi một thay đổi cấu hình đòi hỏi bạn thay instance hoặc root volume của chúng, đặc biệt nếu Auto Scaling group chứa số lượng lớn instance.

Một số tình huống instance refresh có thể giúp gồm:

- Triển khai một Amazon Machine Image (AMI) hoặc user data script mới trên toàn Auto Scaling group. Bạn có thể tạo launch template mới với các thay đổi rồi dùng instance refresh để triển khai cập nhật ngay.
- Chuyển instance sang instance type mới để tận dụng các cải tiến và tối ưu mới nhất.
- Chuyển Auto Scaling group từ dùng launch configuration sang dùng launch template. Bạn có thể sao chép launch configuration sang launch template rồi dùng instance refresh để cập nhật instance theo template mới. Để biết thêm về việc chuyển sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).
- Áp dụng bản vá bảo mật hoặc cập nhật phần mềm trong khi giữ state của instance chạy lâu và tránh giới hạn capacity với các instance type chuyên dụng như GPU hoặc Mac instance.

**💡 Giải thích thêm**

| Tình huống | Cách theo trang |
|---|---|
| AMI / user data mới | Launch template mới → instance refresh |
| Instance type mới | Instance refresh |
| Launch configuration → launch template | Copy sang launch template → instance refresh |
| Vá bảo mật, giữ state, GPU/Mac | Instance refresh (thay root volume) |

---

## 1. Các trang con

- [09-01-01 — How an instance refresh works](09-01-01-instance-refresh-overview.md)
- [09-01-02 — Understand the default values](09-01-02-understand-instance-refresh-default-values.md)
- [09-01-03 — Start an instance refresh](09-01-03-start-instance-refresh.md)
- [09-01-04 — Monitor an instance refresh](09-01-04-check-status-instance-refresh.md)
- [09-01-05 — Replace root volumes](09-01-05-replace-root-volume.md)
- [09-01-06 — Cancel an instance refresh](09-01-06-cancel-instance-refresh.md)
- [09-01-07 — Undo changes with a rollback](09-01-07-instance-refresh-rollback.md)
- [09-01-08 — Use skip matching](09-01-08-asg-instance-refresh-skip-matching.md)
- [09-01-09 — Add checkpoints](09-01-09-00-asg-adding-checkpoints-instance-refresh.md)
