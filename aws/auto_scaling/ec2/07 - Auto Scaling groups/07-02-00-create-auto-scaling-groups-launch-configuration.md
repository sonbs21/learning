# Create Auto Scaling groups using launch configurations

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create Auto Scaling groups using launch configurations**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-auto-scaling-groups-launch-configuration.html>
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

> **Quan trọng**
> Giới hạn:
> - Kể từ ngày **1 tháng 1 năm 2023**, launch configuration không còn hỗ trợ các instance type mới của Amazon EC2. Điều này bao gồm mọi instance type được thêm vào một AWS Region sau lần ra mắt ban đầu của Region đó.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 6 năm 2023** không thể tạo launch configuration mới bằng console.
> - Các tài khoản tạo vào hoặc sau ngày **1 tháng 10 năm 2024** không thể tạo launch configuration mới bằng bất kỳ cách nào (console, API, AWS CLI hay CloudFormation).
>
> Hãy migrate sang launch template để chắc chắn bạn không cần tạo launch configuration mới, bây giờ hay trong tương lai. Để biết cách migrate Auto Scaling group sang launch template, xem [Migrate your Auto Scaling groups to launch templates](../05%20-%20Launch%20templates/05-03-migrate-to-launch-templates.md).

Nếu đã tạo một launch configuration hoặc một EC2 instance, bạn có thể tạo Auto Scaling group dùng launch configuration làm template cấu hình cho các EC2 instance của nó. Launch configuration chỉ định các thông tin như AMI ID, instance type, key pair, security group và block device mapping cho instance. Để biết cách tạo launch configuration, xem [Create a launch configuration](../06%20-%20Launch%20configurations/06-01-create-launch-config.md).

Bạn phải có đủ quyền để tạo Auto Scaling group. Bạn cũng phải có đủ quyền để tạo service-linked role mà Amazon EC2 Auto Scaling dùng để thực hiện hành động thay bạn, nếu role đó chưa tồn tại. Để xem ví dụ IAM policy mà administrator có thể tham khảo khi cấp quyền cho bạn, xem [Identity-based policy examples](../12%20-%20Security/12-04-05-security_iam_id-based-policy-examples.md).

**Các trang con**

- [Create an Auto Scaling group using a launch configuration](07-02-01-create-asg-launch-configuration.md)
- [Create an Auto Scaling group from existing instance using the AWS CLI](07-02-02-create-asg-from-instance.md)
