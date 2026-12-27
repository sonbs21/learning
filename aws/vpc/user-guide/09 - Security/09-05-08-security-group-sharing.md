# Share security groups with AWS Organizations

> Nguồn: **Amazon VPC User Guide — Share security groups with AWS Organizations**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-group-sharing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chia sẻ security group](#1-chia-sẻ-security-group)
2. [Dừng chia sẻ security group](#2-dừng-chia-sẻ-security-group)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tính năng Shared Security Group cho phép bạn chia sẻ một security group với các tài khoản AWS Organizations khác trong cùng AWS Region, và cho các tài khoản đó dùng security group.

Sơ đồ sau cho thấy cách dùng tính năng Shared Security Group để đơn giản hóa việc quản lý security group trên các tài khoản trong AWS Organizations:

![Chia sẻ security group với các tài khoản khác trong một VPC subnet được chia sẻ.](https://docs.aws.amazon.com/vpc/latest/userguide/images/sec-group-sharing.png)

Sơ đồ này cho thấy ba tài khoản thuộc cùng một Organization. Account A chia sẻ một VPC subnet với Account B và C. Account A chia sẻ security group với Account B và C bằng tính năng Shared Security Group. Sau đó Account B và C dùng security group đó khi khởi chạy instance trong subnet được chia sẻ. Điều này cho phép Account A quản lý security group; mọi cập nhật với security group áp dụng cho các tài nguyên mà Account B và C đang chạy trong VPC subnet được chia sẻ.

**Yêu cầu của tính năng Shared Security Group**

- Tính năng này chỉ có cho các tài khoản trong cùng Organization của AWS Organizations. [Resource sharing](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html) phải được bật trong AWS Organizations.
- Tài khoản chia sẻ security group phải sở hữu cả VPC và security group.
- Bạn không thể chia sẻ default security group.
- Bạn không thể chia sẻ các security group nằm trong default VPC.
- Tài khoản participant có thể tạo security group trong VPC được chia sẻ, nhưng không thể chia sẻ các security group đó.
- IAM principal cần một tập quyền tối thiểu để chia sẻ security group bằng AWS RAM. Dùng các managed IAM policy `AmazonEC2FullAccess` và `AWSResourceAccessManagerFullAccess` để đảm bảo IAM principal có các quyền cần thiết để chia sẻ và dùng security group được chia sẻ. Nếu bạn dùng custom IAM policy, cần có các action `c2:PutResourcePolicy` và `ec2:DeleteResourcePolicy`. Đây là các IAM action chỉ dành cho quyền (permission-only). Nếu một IAM principal không được cấp các quyền này, sẽ có lỗi khi cố chia sẻ security group bằng AWS RAM.

**Các dịch vụ hỗ trợ tính năng này**

- Amazon API Gateway
- Amazon EC2
- Amazon ECS
- Amazon EFS
- Amazon EKS
- Amazon EMR
- Amazon FSx
- Amazon ElastiCache
- AWS Elastic Beanstalk
- AWS Glue
- Amazon MQ
- Amazon SageMaker AI
- Elastic Load Balancing
  - Application Load Balancer
  - Network Load Balancer

**Tính năng này ảnh hưởng thế nào tới các quota hiện có**

[Các quota của security group](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-security-groups) được áp dụng. Tuy nhiên, với quota 'Security groups per network interface', nếu một participant dùng cả group sở hữu và group được chia sẻ trên một Elastic network interface (ENI), mức thấp hơn giữa quota của chủ sở hữu và quota của participant được áp dụng.

Ví dụ cho thấy tính năng này ảnh hưởng tới quota thế nào:

- Quota của tài khoản chủ sở hữu: 4 security group mỗi interface
- Quota của tài khoản participant: 5 security group mỗi interface.
- Chủ sở hữu chia sẻ các group SG-O1, SG-O2, SG-O3, SG-O4, SG-O5 với participant. Participant đã có các group riêng trong VPC: SG-P1, SG-P2, SG-P3, SG-P4, SG-P5.
- Nếu participant tạo một ENI và chỉ dùng các group họ sở hữu, họ có thể liên kết cả 5 security group (SG-P1, SG-P2, SG-P3, SG-P4, SG-P5) vì đó là quota của họ.
- Nếu participant tạo một ENI và dùng bất kỳ group được chia sẻ nào trên đó, họ chỉ liên kết được tối đa 4 group. Trong trường hợp này, quota của ENI đó là mức thấp hơn giữa quota của chủ sở hữu và của participant. Các cấu hình hợp lệ có thể là:
  - SG-O1, SG-P1, SG-P2, SG-P3
  - SG-O1, SG-O2, SG-O3, SG-O4

Chủ sở hữu security group đặt MaxRules trên security group được chia sẻ, và giá trị áp dụng cho mọi network interface được hỗ trợ có dùng nó, gồm cả network interface trong tài khoản participant. Một participant có thể liên kết một security group được chia sẻ có MaxRules với một network interface. Trong trường hợp này, Amazon VPC kiểm tra tổng các giá trị MaxRules trên network interface so với quota Security group rules per network interface của chủ sở hữu network interface. Ví dụ, giả sử một participant có quota 300. Participant không thể liên kết một security group được chia sẻ có giá trị MaxRules là 500 cho tới khi họ tăng quota Security group rules per network interface lên ít nhất 500.

**💡 Giải thích thêm**

- `c2:PutResourcePolicy` là lỗi gõ trong trang gốc. Đi cặp với `ec2:DeleteResourcePolicy` thì action đúng là `ec2:PutResourcePolicy`.

---

<a id="share-sg-org"></a>

## 1. Chia sẻ security group

**📘 Theo docs AWS**

Phần này giải thích cách dùng AWS Management Console và AWS CLI để chia sẻ security group với các tài khoản khác trong Organization.

**AWS Management Console**

**Chia sẻ security group**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn một security group để xem chi tiết.
1. Chọn tab **Sharing**.
1. Chọn **Share security group**.
1. Chọn **Create resource share**. AWS RAM console sẽ mở ra, nơi bạn tạo resource share cho security group.
1. Nhập **Name** cho resource share.
1. Trong **Resources - optional**, chọn **Security Groups**.
1. Chọn một security group. Security group không được là default security group và không được liên kết với default VPC.
1. Chọn **Next**.
1. Xem lại các action mà principal sẽ được phép thực hiện rồi chọn **Next**.
1. Trong **Principals - optional**, chọn **Allow sharing only within your organization**.
1. Trong **Principals**, chọn một trong các loại principal sau và nhập số tương ứng:
   - **AWS account**: Số tài khoản của một tài khoản trong Organization.
   - **Organization**: AWS Organizations ID.
   - **Organizational unit (OU)**: ID của một OU trong Organization.
   - **IAM role**: ARN của một IAM role. Tài khoản đã tạo role phải là thành viên của cùng Organization với tài khoản tạo resource share này.
   - **IAM user**: ARN của một IAM user. Tài khoản đã tạo user phải là thành viên của cùng Organization với tài khoản tạo resource share này.
   - **Service principal**: Bạn không thể chia sẻ security group với service principal.
1. Chọn **Add**.
1. Chọn **Next**.
1. Chọn **Create resource share**.
1. Trong **Shared resources**, chờ tới khi thấy **Status** là `Associated`. Nếu liên kết security group thất bại, có thể là do một trong các giới hạn nêu trên. Xem chi tiết của security group và tab **Sharing** trên trang chi tiết để thấy các thông điệp về lý do security group không chia sẻ được.
1. Quay lại danh sách security group trong VPC console.
1. Chọn security group bạn đã chia sẻ.
1. Chọn tab **Sharing**. Tài nguyên AWS RAM của bạn sẽ hiện ở đó. Nếu không, việc tạo resource share có thể đã thất bại và bạn có thể phải tạo lại.

**Dòng lệnh**

**Chia sẻ security group**

1. Trước tiên bạn phải tạo một resource share cho security group muốn chia sẻ bằng AWS RAM. Để biết các bước tạo resource share với AWS RAM bằng AWS CLI, xem [Creating a resource share in AWS RAM](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing-create.html) trong *AWS RAM User Guide*
1. Để xem các resource share association đã tạo, dùng [get-resource-share-associations](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/get-resource-share-associations.html).

Security group giờ đã được chia sẻ. Bạn có thể chọn security group khi [khởi chạy EC2 instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/LaunchingAndUsingInstances.html) trong một subnet được chia sẻ thuộc cùng VPC.

---

<a id="stop-share-sg-org"></a>

## 2. Dừng chia sẻ security group

**📘 Theo docs AWS**

Phần này giải thích cách dùng AWS Management Console và AWS CLI để dừng chia sẻ security group với các tài khoản khác trong Organization.

**AWS Management Console**

**Dừng chia sẻ security group**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn một security group để xem chi tiết.
1. Chọn tab **Sharing**.
1. Chọn một security group resource share rồi chọn **Stop sharing**.
1. Chọn **Yes, stop sharing**.

**Dòng lệnh**

**Dừng chia sẻ security group**

Xóa resource share bằng [delete-resource-share](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-resource-share.html).

Security group không còn được chia sẻ. Sau khi chủ sở hữu dừng chia sẻ security group, các quy tắc sau áp dụng:

- Các Elastic Network Interface (ENI) đang có của participant tiếp tục nhận mọi cập nhật quy tắc của các security group đã dừng chia sẻ. Việc dừng chia sẻ chỉ ngăn participant tạo liên kết mới với group đó.
- Participant không còn liên kết được security group đã dừng chia sẻ với bất kỳ ENI nào họ sở hữu.
- Participant có thể mô tả và xóa các ENI vẫn liên kết với security group đã dừng chia sẻ.
- Nếu participant vẫn có ENI liên kết với security group đã dừng chia sẻ, chủ sở hữu không thể xóa security group đó. Chủ sở hữu chỉ xóa được security group sau khi participant hủy liên kết (gỡ) security group khỏi mọi ENI của họ.
- Participant không thể khởi chạy EC2 instance mới bằng một ENI liên kết với security group đã dừng chia sẻ.
