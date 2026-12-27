# Associate security groups with multiple VPCs

> Nguồn: **Amazon VPC User Guide — Associate security groups with multiple VPCs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-group-assoc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Liên kết security group với một VPC khác](#1-liên-kết-security-group-với-một-vpc-khác)
2. [Hủy liên kết security group khỏi một VPC khác](#2-hủy-liên-kết-security-group-khỏi-một-vpc-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu có các workload chạy ở nhiều VPC với cùng yêu cầu bảo mật mạng, bạn có thể dùng tính năng Security Group VPC Associations để liên kết một security group với nhiều VPC trong cùng Region. Điều này cho phép bạn quản lý và duy trì security group ở một nơi cho nhiều VPC trong tài khoản.

![Một security group liên kết với hai VPC.](https://docs.aws.amazon.com/vpc/latest/userguide/images/sec-group-vpc-assoc.png)

Sơ đồ trên cho thấy tài khoản AWS A có hai VPC. Mỗi VPC có các workload chạy trong private subnet. Trong trường hợp này, workload ở các subnet của VPC A và B có cùng yêu cầu network traffic, nên Account A có thể dùng tính năng Security Group VPC associations để liên kết security group trong VPC A với VPC B. Mọi cập nhật với security group được liên kết tự động áp dụng cho traffic tới các workload trong subnet của VPC B.

**Yêu cầu của tính năng Security Group VPC Associations**

- Bạn phải sở hữu VPC hoặc có một subnet của VPC được chia sẻ với bạn để liên kết security group với VPC đó.
- VPC và security group phải nằm trong cùng AWS Region.
- Bạn không thể liên kết default security group với VPC khác, hoặc liên kết security group với default VPC.
- Cả chủ sở hữu security group và chủ sở hữu VPC đều xem được các security group VPC association.

**Các dịch vụ hỗ trợ tính năng này**

- Amazon API Gateway (chỉ REST API)
- AWS Auto Scaling
- CloudFormation
- Amazon EC2
- Amazon EFS
- Amazon EKS
- Amazon FSx
- AWS PrivateLink
- Amazon Route 53
- Elastic Load Balancing
  - Application Load Balancer
  - Network Load Balancer

---

<a id="assoc-sg"></a>

## 1. Liên kết security group với một VPC khác

**📘 Theo docs AWS**

Phần này giải thích cách dùng AWS Management Console và AWS CLI để liên kết security group với các VPC.

**AWS Management Console**

**Liên kết security group với một VPC khác**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn một security group để xem chi tiết.
1. Chọn tab **VPC associations**.
1. Chọn **Associate VPC**.
1. Trong **VPC ID**, chọn một VPC để liên kết với security group.
1. Chọn **Associate VPC**.

**Dòng lệnh**

**Liên kết security group với một VPC khác**

1. Tạo VPC association bằng [associate-security-group-vpc](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/associate-security-group-vpc.html).
1. Kiểm tra trạng thái của VPC association bằng [describe-security-group-vpc-associations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-security-group-vpc-associations.html) và chờ trạng thái là `associated`.

VPC giờ đã được liên kết với security group.

Sau khi liên kết VPC với security group, bạn có thể, ví dụ, [khởi chạy instance vào VPC và chọn security group mới này](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/LaunchingAndUsingInstances.html) hoặc [tham chiếu security group này trong một quy tắc security group đang có](09-05-01-security-group-rules.md#security-group-referencing).

---

<a id="disassoc-sg"></a>

## 2. Hủy liên kết security group khỏi một VPC khác

**📘 Theo docs AWS**

Phần này giải thích cách dùng AWS Management Console và AWS CLI để hủy liên kết security group khỏi các VPC. Bạn có thể muốn làm điều này nếu mục tiêu là xóa security group. Không thể xóa security group đang được liên kết. Bạn chỉ có thể hủy liên kết security group nếu không có network interface nào trong VPC được liên kết đang dùng security group đó.

**AWS Management Console**

**Hủy liên kết security group khỏi một VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn một security group để xem chi tiết.
1. Chọn tab **VPC associations**.
1. Chọn **Disassociate VPC**.
1. Trong **VPC ID**, chọn một VPC để hủy liên kết khỏi security group.
1. Chọn **Disassociate VPC**.
1. Xem **Status** của việc hủy liên kết trong tab VPC associations và chờ trạng thái là `disassociated`.

**Dòng lệnh**

**Hủy liên kết security group khỏi một VPC**

1. Hủy VPC association bằng [disassociate-security-group-vpc](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/disassociate-security-group-vpc.html).
1. Kiểm tra trạng thái của việc hủy liên kết VPC bằng [describe-security-group-vpc-associations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-security-group-vpc-associations.html) và chờ trạng thái là `disassociated`.

VPC giờ đã được hủy liên kết khỏi security group.
