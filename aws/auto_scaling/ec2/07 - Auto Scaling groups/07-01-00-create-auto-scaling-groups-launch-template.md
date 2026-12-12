# Create Auto Scaling groups using launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create Auto Scaling groups using launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-auto-scaling-groups-launch-template.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu đã tạo launch template, bạn có thể tạo một Auto Scaling group dùng launch template làm template cấu hình cho các EC2 instance của nó. Launch template chỉ định các thông tin như AMI ID, instance type, key pair, security group và block device mapping cho instance. Để biết cách tạo launch template, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

Bạn phải có đủ quyền để tạo Auto Scaling group. Bạn cũng phải có đủ quyền để tạo service-linked role mà Amazon EC2 Auto Scaling dùng để thực hiện hành động thay bạn, nếu role đó chưa tồn tại. Để xem ví dụ IAM policy mà administrator có thể tham khảo khi cấp quyền cho bạn, xem [Identity-based policy examples](../12%20-%20Security/12-04-05-security_iam_id-based-policy-examples.md) và [Control Amazon EC2 launch template usage in Auto Scaling groups](../12%20-%20Security/12-04-07-ec2-auto-scaling-launch-template-permissions.md).

**Các trang con**

- [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md)
- [Create an Auto Scaling group using the Amazon EC2 launch wizard](07-01-02-create-asg-ec2-wizard.md)
- [Auto Scaling groups with multiple instance types and purchase options](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

**💡 Giải thích thêm**

Hai loại quyền cần có theo trang này: quyền tạo Auto Scaling group, và quyền tạo service-linked role (nếu role đó chưa có).
