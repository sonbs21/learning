# Troubleshoot Amazon EC2 Auto Scaling: AMI issues

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot Amazon EC2 Auto Scaling: AMI issues**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ts-as-ami.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thông báo lỗi giữ nguyên tiếng Anh (đặt trong khối code) để bạn tìm kiếm đúng chuỗi. *AMI*, *launch template*, *launch configuration*, *mixed instances policy*, *architecture*, tên lệnh CLI và tên mục trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [16-00-troubleshooting.md](16-00-troubleshooting.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AMI ID không tồn tại](#1-ami-id-không-tồn-tại)
2. [AMI đang ở trạng thái pending](#2-ami-đang-ở-trạng-thái-pending)
3. [Tên device không hợp lệ](#3-tên-device-không-hợp-lệ)
4. [Architecture của instance type không khớp với AMI](#4-architecture-của-instance-type-không-khớp-với-ami)
5. [AMI đã bị disable](#5-ami-đã-bị-disable)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này cung cấp thông tin về các vấn đề liên quan tới AMI của bạn, nguyên nhân có thể có, và các bước bạn có thể làm để xử lý.

Để lấy thông báo lỗi, xem [Lấy thông báo lỗi từ scaling activity](16-00-troubleshooting.md#1-lấy-thông-báo-lỗi-từ-scaling-activity).

Khi EC2 instance của bạn không launch được do vấn đề với AMI, bạn có thể nhận một hoặc nhiều thông báo lỗi dưới đây (mỗi lỗi là một mục trong Mục lục ở trên).

> **Quan trọng**
> AWS hỗ trợ chia sẻ một AMI ở chế độ private với một AWS account khác bằng cách sửa quyền (permission) của AMI. Nếu một AMI được chuyển sang private mà không được chia sẻ, việc này có thể gây ra lỗi phân quyền (authorization error) khi launch instance mới. Để biết thêm về chia sẻ AMI private, xem [Share an AMI with specific AWS accounts](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/sharingamis-explicit.html) trong *Amazon EC2 User Guide*.

---

## 1. AMI ID không tồn tại

**📘 Theo docs AWS**

```
The AMI ID <ID of your AMI> does not exist. Launching EC2 instance failed.
```

- **Nguyên nhân**: AMI có thể đã bị xóa sau khi tạo launch template hoặc launch configuration.
- **Cách xử lý**:
  1. Tạo launch template hoặc launch configuration mới dùng một AMI hợp lệ.
  2. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 2. AMI đang ở trạng thái pending

**📘 Theo docs AWS**

```
AMI <AMI ID> is pending, and cannot be run. Launching EC2 instance failed.
```

**Nguyên nhân**: Có thể bạn vừa tạo AMI (bằng cách chụp snapshot một instance đang chạy hoặc theo cách khác), và AMI có thể chưa sẵn sàng.

**Cách xử lý**: Bạn phải đợi AMI sẵn sàng rồi mới tạo launch template hoặc launch configuration.

---

## 3. Tên device không hợp lệ

**📘 Theo docs AWS**

```
Invalid device name <device name>. Launching EC2 instance failed.
```

**Nguyên nhân**: Khi gắn một EBS volume vào EC2 instance, bạn phải cung cấp một tên device hợp lệ cho volume. AMI được chọn phải hỗ trợ tên device này.

**Cách xử lý**:

1. Tạo launch template hoặc launch configuration mới và chỉ định đúng tên device cho AMI của bạn. Quy ước đặt tên được khuyến nghị khác nhau tùy theo kiểu ảo hóa (virtualization type) của AMI. Để biết thêm, xem [Device names](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/device_naming.html) trong *Amazon EC2 User Guide*.
2. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 4. Architecture của instance type không khớp với AMI

**📘 Theo docs AWS**

```
The architecture 'arm64 ' of the specified instance type does not match the architecture 'x86_64' of the specified AMI...Launching EC2 instance failed.
```

**Nguyên nhân 1**: Nếu architecture của AMI và của instance type dùng trong launch template hoặc launch configuration không giống nhau, bạn sẽ nhận lỗi khi Amazon EC2 Auto Scaling cố launch instance bằng cấu hình instance không tương thích đó.

**Cách xử lý 1**:

1. Kiểm tra architecture của AMI bằng lệnh [describe-images](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-images.html), hoặc từ Amazon EC2 console bằng cách xem giá trị **Architecture** ở details pane của trang **Amazon Machine Images (AMIs)**.
2. Tìm một instance type có cùng architecture với AMI bằng lệnh [describe-instance-types](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instance-types.html), hoặc từ Amazon EC2 console bằng cách xem cột **Architecture** trên màn hình **Instance types**. Để biết thêm về cách chọn instance type tương thích, xem [Compatibility for changing the instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/resize-limitations.html) trong *Amazon EC2 User Guide*.
3. Tạo launch template hoặc launch configuration mới dùng instance type có cùng architecture với AMI.
4. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

**Nguyên nhân 2**: Amazon EC2 Auto Scaling cố launch một instance type được chỉ định trong mixed instances policy của Auto Scaling group, nhưng instance type đó không có cùng architecture với AMI được chỉ định trong launch template.

**Cách xử lý 1**: Không đưa các instance type có architecture khác nhau vào mixed instances policy.

1. Kiểm tra architecture của AMI bằng lệnh [describe-images](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-images.html), hoặc từ Amazon EC2 console bằng cách xem giá trị **Architecture** ở details pane của trang **Amazon Machine Images (AMIs)**.
2. Kiểm tra architecture của từng instance type bạn định đưa vào mixed instances policy bằng lệnh [describe-instance-types](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instance-types.html), hoặc từ Amazon EC2 console bằng cách xem cột **Architecture** trên màn hình **Instance types**. Để biết thêm về cách chọn instance type tương thích, xem [Compatibility for changing the instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/resize-limitations.html) trong *Amazon EC2 User Guide*.
3. Cập nhật hoặc gỡ các instance type không tương thích khỏi Auto Scaling group bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

**Cách xử lý 2**: Để launch cả instance Arm (Graviton2) và x86_64 (Intel) trong cùng một Auto Scaling group, bạn phải dùng các launch template có AMI tương thích Arm và AMI tương thích Intel x86 tương ứng, để khớp với các instance type trong mixed instances policy.

1. Kiểm tra architecture của AMI trong launch template hiện có bằng lệnh [describe-images](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-images.html), hoặc từ Amazon EC2 console bằng cách xem giá trị **Architecture** ở details pane của trang **Amazon Machine Images (AMIs)**.
2. Tạo launch template mới dùng một AMI khớp với architecture còn lại mà bạn định dùng.
3. Cập nhật Auto Scaling group để ghi đè (override) launch template hiện có và chỉ định launch template mới cho từng instance type tương thích, bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Để biết thêm, xem [Use multiple launch templates](../07%20-%20Auto%20Scaling%20groups/07-01-03-06-use-multiple-launch-templates.md).

**💡 Giải thích thêm**

- Trang gốc đánh nhãn ở Nguyên nhân 2 là "Solution 1" và "Solution 2"; bản dịch giữ nguyên như vậy.
- Với mixed instances policy có hai hướng: bỏ các instance type khác architecture, hoặc giữ cả hai architecture nhưng mỗi nhóm instance type dùng một launch template có AMI đúng architecture (qua override).

---

## 5. AMI đã bị disable

**📘 Theo docs AWS**

```
AMI '<AMI ID>' is disabled, and cannot be run. Launching EC2 instance failed.
```

**Nguyên nhân**: Bạn đang cố launch instance từ một AMI đã bị disable. Để biết thêm, xem [Disable an AMI](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/disable-an-ami.html) trong *Amazon EC2 User Guide*.

**Cách xử lý**:

1. Tạo launch template hoặc launch configuration mới và chỉ định một AMI không bị disable.
2. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).
