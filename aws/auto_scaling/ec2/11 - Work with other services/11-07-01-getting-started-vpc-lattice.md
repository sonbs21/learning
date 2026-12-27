# Prepare to attach a VPC Lattice target group to your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Prepare to attach a VPC Lattice target group to your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/getting-started-vpc-lattice.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *VPC Lattice*, *target group*, *security group*, *inbound/outbound rule*, *prefix list*, IAM action giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-07-00-ec2-auto-scaling-vpc-lattice.md](11-07-00-ec2-auto-scaling-vpc-lattice.md)

---

## Mục lục

0. [Điều kiện tiên quyết](#0-điều-kiện-tiên-quyết)
1. [Security group: inbound và outbound rule](#1-security-group-inbound-và-outbound-rule)
   - [1.1 Inbound rule](#11-inbound-rule)
   - [1.2 Outbound rule](#12-outbound-rule)
2. [Giới hạn](#2-giới-hạn)

---

## 0. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi attach một VPC Lattice target group vào Auto Scaling group, bạn phải hoàn thành các điều kiện tiên quyết sau:
- Bạn phải đã tạo VPC Lattice service network, service, listener và target group. Để biết thêm thông tin, xem các chủ đề sau trong *VPC Lattice User Guide*:
  - [Service networks](https://docs.aws.amazon.com/vpc-lattice/latest/ug/service-networks.html)
  - [Services](https://docs.aws.amazon.com/vpc-lattice/latest/ug/services.html)
  - [Listeners](https://docs.aws.amazon.com/vpc-lattice/latest/ug/listeners.html)
  - [Target groups](https://docs.aws.amazon.com/vpc-lattice/latest/ug/target-groups.html)
- Target group phải ở cùng AWS account, VPC và Region với Auto Scaling group.
- Target group phải chỉ định target type là `instance`. Bạn không thể chỉ định target type `ip` khi dùng Auto Scaling group.
- Bạn phải có đủ IAM permission để attach target group vào Auto Scaling group. Policy ví dụ sau cho thấy các permission tối thiểu cần thiết để attach và detach target group.

  ```json
  {
      "Version": "2012-10-17",
      "Statement": [
          {
              "Effect": "Allow",
              "Action": [
                  "autoscaling:AttachTrafficSources",
                  "autoscaling:DetachTrafficSources",
                  "autoscaling:DescribeTrafficSources",
                  "vpc-lattice:RegisterTargets",
                  "vpc-lattice:DeregisterTargets"
              ],
              "Resource": "*"
          }
      ]
  }
  ```

- Nếu launch template của Auto Scaling group không chứa các thiết lập đúng cho VPC Lattice, chẳng hạn một security group tương thích, bạn phải cập nhật launch template. Các instance hiện có không được cập nhật thiết lập mới khi launch template bị sửa. Để cập nhật instance hiện có, bạn có thể bắt đầu một instance refresh để thay thế các instance. Để biết thêm thông tin, xem [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).
- Trước khi bật VPC Lattice health check trên Auto Scaling group, bạn có thể cấu hình một application-based health check để xác minh ứng dụng phản hồi như mong đợi. Để biết thêm thông tin, xem [Health checks for your target groups](https://docs.aws.amazon.com/vpc-lattice/latest/ug/target-group-health-checks.html) trong *VPC Lattice User Guide*.

**💡 Giải thích thêm**

| Hạng mục | Yêu cầu |
|---|---|
| Tài nguyên VPC Lattice | Service network, service, listener, target group đã tạo sẵn |
| Vị trí target group | Cùng account, VPC, Region với group |
| Target type | `instance` (không dùng `ip`) |
| IAM tối thiểu | `autoscaling:Attach/Detach/DescribeTrafficSources` + `vpc-lattice:Register/DeregisterTargets` |
| Launch template | Có security group tương thích; sửa xong thì instance cũ cần instance refresh |
| Trước khi bật VPC Lattice health check | Có thể cấu hình application-based health check trên target group |

---

## 1. Security group: inbound và outbound rule

**📘 Theo docs AWS**

Security group đóng vai trò firewall cho các EC2 instance được liên kết, kiểm soát cả traffic inbound lẫn outbound ở cấp instance.

> **Note**
> Cấu hình mạng đủ phức tạp đến mức chúng tôi đặc biệt khuyến nghị bạn tạo một security group mới để dùng với VPC Lattice. Việc này cũng giúp Support dễ hỗ trợ bạn hơn nếu bạn cần liên hệ. Các phần sau dựa trên giả định rằng bạn làm theo khuyến nghị này.
> Để tìm hiểu thêm về việc tạo security group cho VPC Lattice mà bạn có thể dùng với Auto Scaling group, xem [Control traffic using security groups](https://docs.aws.amazon.com/vpc-lattice/latest/ug/security-groups.html) trong *VPC Lattice User Guide*. Để xử lý sự cố về luồng traffic, hãy tham khảo *VPC Lattice User Guide* để biết thêm thông tin.

Để biết cách tạo security group, xem [Create a security group](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/creating-security-group.html) trong *Amazon EC2 User Guide* và dùng bảng sau để xác định nên chọn tùy chọn nào.

| Tùy chọn | Giá trị |
| --- | --- |
| Name | Một tên dễ nhớ với bạn. |
| Description | Một mô tả giúp bạn nhận diện security group. |
| VPC | Cùng VPC với Auto Scaling group. |

### 1.1 Inbound rule

**📘 Theo docs AWS**

Khi bạn tạo một security group, nó không có inbound rule nào. Không traffic inbound nào xuất phát từ client trong một VPC Lattice service network tới instance của bạn được cho phép cho tới khi bạn thêm inbound rule vào security group.

Để cho phép client trong một VPC Lattice service network kết nối tới instance trong Auto Scaling group, security group của Auto Scaling group phải được thiết lập đúng. Trong trường hợp này, hãy cho nó một inbound rule cho phép traffic từ tên của AWS managed prefix list cho VPC Lattice, thay vì một địa chỉ IP cụ thể. VPC Lattice prefix list là một dải địa chỉ IP mà VPC Lattice dùng, ở dạng ký hiệu CIDR. Để biết thêm thông tin, xem [Work with AWS-managed prefix lists](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) trong *Amazon VPC User Guide*.

Để biết cách thêm rule vào security group, xem [Configure security group rules](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-security-group-rules.html) trong *Amazon VPC User Guide* và dùng bảng sau để xác định nên chọn tùy chọn nào.

| Tùy chọn | Giá trị |
| --- | --- |
| HTTP rule | Type: HTTP<br />Source: com.amazonaws.region.vpc-lattice |
| HTTPS rule | Type: HTTPS<br />Source: com.amazonaws.region.vpc-lattice |

Security group là stateful: nó cho phép traffic từ client trong VPC Lattice service network tới instance trong Auto Scaling group, rồi gửi response trở lại client mà traffic đã xuất phát.

### 1.2 Outbound rule

**📘 Theo docs AWS**

Theo mặc định, security group có một outbound rule cho phép mọi traffic outbound. Bạn có thể tùy chọn gỡ rule mặc định này và thêm một outbound rule phù hợp với nhu cầu bảo mật cụ thể.

**💡 Giải thích thêm**

| Chiều | Mặc định của security group mới | Cần làm theo trang này |
|---|---|---|
| Inbound | Không có rule → chặn hết | Thêm HTTP và/hoặc HTTPS, source là prefix list `com.amazonaws.region.vpc-lattice` (không dùng IP cụ thể) |
| Outbound | Cho phép mọi traffic | Giữ nguyên, hoặc thay bằng rule phù hợp nhu cầu bảo mật |

---

## 2. Giới hạn

**📘 Theo docs AWS**

- [Mixed instances groups](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md) được hỗ trợ. Nếu bạn attach một VPC Lattice target group vào Auto Scaling group có mixed instances policy, thuật toán load balancing phân phối tải đồng đều lên mọi tài nguyên khả dụng và giả định rằng các instance đủ giống nhau để xử lý mức tải bằng nhau.

**💡 Giải thích thêm**

Mục "Limitations" của bản gốc chỉ có một ý: mixed instances group **được hỗ trợ**, kèm giả định rằng mọi instance nhận tải bằng nhau.
