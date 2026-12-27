# Create an Auto Scaling group using the Amazon EC2 launch wizard

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create an Auto Scaling group using the Amazon EC2 launch wizard**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-asg-ec2-wizard.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút, tên trang trên console giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-00-create-auto-scaling-groups-launch-template.md](07-01-00-create-auto-scaling-groups-launch-template.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng custom AMI làm template](#1-dùng-custom-ami-làm-template)
2. [Tạo Auto Scaling group](#2-tạo-auto-scaling-group)
3. [Bước tiếp theo](#3-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Quy trình sau cho thấy cách tạo Auto Scaling group bằng wizard **Launch instance** trong Amazon EC2 console. Tùy chọn này tự động điền vào một launch template một số chi tiết cấu hình từ wizard **Launch instance**.

> **Lưu ý**
> Wizard **không** điền vào Auto Scaling group số instance bạn chỉ định; nó chỉ điền vào launch template Amazon Machine Image (AMI) ID và instance type. Dùng wizard **Create Auto Scaling group** để chỉ định số instance cần launch.
> AMI cung cấp thông tin cần thiết để cấu hình một instance. Bạn có thể launch nhiều instance từ một AMI khi cần nhiều instance có cùng cấu hình. Chúng tôi khuyên dùng custom AMI đã cài sẵn ứng dụng của bạn, để tránh việc instance bị terminate nếu bạn reboot một instance thuộc Auto Scaling group. Để dùng custom AMI với Amazon EC2 Auto Scaling, trước tiên bạn phải tạo AMI từ một instance đã tùy chỉnh, rồi dùng AMI đó để tạo launch template cho Auto Scaling group.

**Điều kiện tiên quyết**

- Bạn phải đã tạo một custom AMI trong cùng AWS Region nơi bạn định tạo Auto Scaling group. Để biết thêm, xem [Create an AMI](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/creating-an-ami-ebs.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

```
Launch instance wizard (chọn custom AMI + instance type)
   → "consider EC2 Auto Scaling" → Create launch template (đã điền sẵn AMI + instance type)
   → Create Auto Scaling group wizard (chỉ định số instance ở đây)
```

---

## 1. Dùng custom AMI làm template

**📘 Theo docs AWS**

Trong phần này, bạn dùng Amazon EC2 launch wizard để tự động điền custom AMI vào một launch template. Hoặc, để dựng launch template từ đầu, hay để xem mô tả chi tiết hơn về các tham số có thể cấu hình cho launch template, xem [Create your launch template (console)](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

**Để dùng custom AMI làm template**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trên thanh điều hướng phía trên màn hình, AWS Region hiện tại được hiển thị. Chọn Region để launch Auto Scaling group.
3. Trong navigation pane, chọn **Instances**.
4. Chọn **Launch instance**, rồi làm như sau:
   1. Dưới **Name and tags**, để trống **Name**. Tên không thuộc dữ liệu dùng để tạo launch template.
   2. Dưới **Application and OS Images (Amazon Machine Image)**, chọn **Browse more AMIs** để duyệt toàn bộ catalog AMI.
   3. Chọn **My AMIs**, tìm AMI bạn đã tạo, rồi chọn **Select**.
   4. Dưới **Instance type**, chọn một instance type.

      > **Lưu ý**
      > Chọn cùng instance type bạn đã dùng khi tạo AMI hoặc một loại mạnh hơn.

   5. Ở phía bên phải màn hình, dưới **Summary**, ở **Number of instances**, nhập số bất kỳ. Số bạn nhập ở đây không quan trọng. Bạn sẽ chỉ định số instance muốn launch khi tạo Auto Scaling group.

      Dưới trường **Number of instances**, một thông báo hiện ra: **When launching more than 1 instance, consider EC2 Auto Scaling**.

   6. Chọn đoạn text liên kết **consider EC2 Auto Scaling**.
   7. Trên hộp thoại xác nhận **Launch into Auto Scaling Group**, chọn **Continue** để sang trang **Create launch template** với AMI và instance type bạn đã chọn trong launch instance wizard được điền sẵn.

Sau khi chọn **Continue**, trang **Create launch template** mở ra. Làm theo quy trình này để hoàn tất việc tạo launch template.

**Để tạo launch template**

1. Dưới **Launch template name and description**, nhập tên và mô tả cho launch template mới.
2. (Tùy chọn) Dưới **Key pair (login)**, ở **Key pair name**, chọn tên của key pair đã tạo trước đó để dùng khi kết nối tới instance, ví dụ dùng SSH.
3. (Tùy chọn) Dưới **Network settings**, ở **Security groups**, chọn một hoặc nhiều [security group](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-security-groups.html) đã tạo trước đó.
4. (Tùy chọn) Dưới **Configure storage**, cập nhật cấu hình storage. Cấu hình storage mặc định được quyết định bởi AMI và instance type.
5. Khi cấu hình xong launch template, chọn **Create launch template**.
6. Trên trang xác nhận, chọn **Create Auto Scaling group**.

---

## 2. Tạo Auto Scaling group

**📘 Theo docs AWS**

> **Lưu ý**
> Phần còn lại của chủ đề này mô tả quy trình cơ bản để tạo Auto Scaling group. Để xem mô tả chi tiết hơn về các tham số có thể cấu hình cho Auto Scaling group, xem [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md).

Sau khi chọn **Create Auto Scaling group**, wizard **Create Auto Scaling group** mở ra. Làm theo quy trình này để tạo Auto Scaling group.

**Để tạo Auto Scaling group**

1. Trên trang **Choose launch template or configuration**, nhập tên cho Auto Scaling group.
2. Launch template bạn đã tạo được chọn sẵn.

   Ở **Launch template version**, chọn Auto Scaling group dùng version default, latest, hay một version cụ thể của launch template khi scale out.

3. Chọn **Next** để sang bước tiếp theo.
4. Trên trang **Choose instance launch options**, nếu bạn không dùng nhiều instance type, có thể bỏ qua phần **Instance type requirements** để dùng EC2 instance type đã chỉ định trong launch template.

   Để dùng nhiều instance type, xem [Auto Scaling groups with multiple instance types and purchase options](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

5. Dưới **Network**, ở **VPC**, chọn một VPC. Auto Scaling group phải được tạo trong cùng VPC với security group bạn đã chỉ định trong launch template.

   > **Mẹo**
   > Nếu bạn không chỉ định security group trong launch template, instance được launch với security group mặc định của VPC bạn chỉ định. Mặc định, security group này không cho phép traffic inbound từ mạng bên ngoài.

6. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet trong VPC đã chỉ định.
7. Ở **Availability Zone distribution**, chọn một chiến lược phân bố. Để biết thêm, xem [Auto Scaling group Availability Zone distribution](07-10-ec2-auto-scaling-availability-zone-balanced.md).
8. Chọn **Next** hai lần để tới trang **Configure group size and scaling policies**.
9. Dưới **Group size**, đặt **Desired capacity** (số instance ban đầu được launch ngay sau khi tạo Auto Scaling group).
10. Trong phần **Scaling**, dưới **Scaling limits**, nếu giá trị **Desired capacity** mới lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể đổi các giới hạn này khi cần. Để biết thêm, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).
11. Chọn **Skip to review**.
12. Trên trang **Review**, chọn **Create Auto Scaling group**.

---

## 3. Bước tiếp theo

**📘 Theo docs AWS**

Bạn có thể kiểm tra Auto Scaling group đã được tạo đúng hay chưa bằng cách xem activity history. Trên tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch instance thành công hay chưa. Nếu instance launch thất bại, hoặc launch xong rồi bị terminate ngay, xem các chủ đề sau để biết nguyên nhân và cách khắc phục có thể:

- [Troubleshoot Amazon EC2 Auto Scaling: EC2 instance launch failures](../16%20-%20Troubleshoot/16-01-ts-as-instancelaunchfailure.md)
- [Troubleshoot Amazon EC2 Auto Scaling: AMI issues](../16%20-%20Troubleshoot/16-02-ts-as-ami.md)
- [Troubleshoot unhealthy instances in Amazon EC2 Auto Scaling](../10%20-%20Monitor/10-01-07-ts-as-healthchecks.md)

Giờ bạn có thể gắn một load balancer ở cùng Region với Auto Scaling group, nếu muốn. Để biết thêm, xem [Use Elastic Load Balancing to distribute incoming application traffic in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md).
