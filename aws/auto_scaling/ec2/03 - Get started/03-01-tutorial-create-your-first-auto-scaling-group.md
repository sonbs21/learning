# Tutorial: Create your first Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tutorial: Create your first Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-your-first-auto-scaling-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút, tên trang, tên field trên console giữ nguyên tiếng Anh (in đậm) để bạn dò đúng trên màn hình.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [03-00-get-started.md](03-00-get-started.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chuẩn bị](#1-chuẩn-bị)
2. [Bước 1: Tạo launch template](#2-bước-1-tạo-launch-template)
3. [Bước 2: Tạo Auto Scaling group một instance](#3-bước-2-tạo-auto-scaling-group-một-instance)
4. [Bước 3: Kiểm tra Auto Scaling group](#4-bước-3-kiểm-tra-auto-scaling-group)
5. [Bước 4: Terminate một instance trong Auto Scaling group](#5-bước-4-terminate-một-instance-trong-auto-scaling-group)
6. [Bước 5: Các bước tiếp theo](#6-bước-5-các-bước-tiếp-theo)
7. [Bước 6: Dọn dẹp](#7-bước-6-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tutorial này giới thiệu thực hành Amazon EC2 Auto Scaling qua AWS Management Console. Bạn sẽ tạo một launch template định nghĩa các EC2 instance, và một Auto Scaling group có một instance bên trong. Sau khi launch Auto Scaling group, bạn sẽ terminate instance đó và kiểm tra rằng instance đã bị gỡ khỏi phục vụ và được thay thế. Để duy trì số instance không đổi, Amazon EC2 Auto Scaling tự động phát hiện và phản ứng với các health check và reachability check của Amazon EC2.

Khi đăng ký AWS, bạn có thể bắt đầu với Amazon EC2 Auto Scaling miễn phí bằng [AWS Free Tier](https://aws.amazon.com/free/). Bạn có thể dùng free tier để launch và dùng một instance `t2.micro` miễn phí trong 12 tháng (ở các Region không có `t2.micro`, bạn có thể dùng instance `t3.micro` trong free tier). Nếu bạn launch một instance không thuộc free tier, bạn sẽ chịu phí sử dụng Amazon EC2 tiêu chuẩn cho instance đó. Để biết thêm, xem [Amazon EC2 pricing](https://aws.amazon.com/ec2/pricing/).

**💡 Giải thích thêm**

Mục tiêu của tutorial: tận mắt thấy Auto Scaling **tự thay** instance bị terminate để giữ đúng số instance (ở đây là 1).

---

## 1. Chuẩn bị

**📘 Theo docs AWS**

Hướng dẫn này giả định bạn đã quen với việc launch EC2 instance và đã tạo sẵn một key pair và một security group.

Để bắt đầu dùng Amazon EC2 Auto Scaling, bạn có thể dùng VPC *mặc định* (default VPC) của tài khoản AWS. Default VPC gồm một public subnet mặc định trong mỗi Availability Zone và một internet gateway được attach vào VPC. Bạn có thể xem các VPC của mình trên [trang Your VPCs](https://console.aws.amazon.com/vpc/home?/#vpcs) của Amazon Virtual Private Cloud (Amazon VPC) console.

---

## 2. Bước 1: Tạo launch template

**📘 Theo docs AWS**

Ở bước này, bạn tạo một launch template chỉ định loại EC2 instance mà Amazon EC2 Auto Scaling sẽ tạo cho bạn. Bao gồm các thông tin như ID của Amazon Machine Image (AMI) cần dùng, instance type, key pair và security group.

**Để tạo launch template**

1. Mở Amazon EC2 console và vào [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates).
2. Trên thanh điều hướng phía trên, chọn một AWS Region. Launch template và Auto Scaling group bạn tạo sẽ gắn với Region bạn chỉ định.
3. Chọn **Create launch template**.
4. Ở **Launch template name**, nhập **my-template-for-auto-scaling**.
5. Dưới **Auto Scaling guidance**, tick vào check box.
6. Ở **Application and OS Images (Amazon Machine Image)**, chọn một phiên bản Amazon Linux 2 (HVM) từ danh sách **Quick Start**. AMI đóng vai trò template cấu hình cơ bản cho instance.
7. Ở **Instance type**, chọn một cấu hình phần cứng tương thích với AMI bạn đã chọn.
8. (Tùy chọn) Ở **Key pair (login)**, chọn một key pair có sẵn. Bạn dùng key pair để kết nối tới Amazon EC2 instance qua SSH. Việc kết nối tới instance không nằm trong tutorial này. Vì vậy bạn không cần chỉ định key pair trừ khi định kết nối tới instance qua SSH.
9. Ở **Network settings**, mở rộng **Advanced network configuration** và làm như sau:
   1. Chọn **Add network interface** để cấu hình network interface chính.
   2. Ở **Auto-assign public IP**, chỉ định instance có nhận địa chỉ IPv4 public hay không. Mặc định, Amazon EC2 gán địa chỉ IPv4 public nếu EC2 instance được launch vào default subnet, hoặc vào một subnet đã được cấu hình tự động gán địa chỉ IPv4 public. Nếu bạn không cần kết nối tới instance, chọn **Disable**.
   3. Ở **Security group ID**, chọn một security group thuộc cùng VPC mà bạn định dùng làm VPC cho Auto Scaling group. Nếu bạn không chỉ định security group, instance sẽ tự động được gắn với default security group của VPC.
   4. Ở **Delete on termination**, chọn **Yes** để xóa network interface khi instance bị xóa.
10. Chọn **Create launch template**.
11. Trên trang xác nhận, chọn **Create Auto Scaling group**.

---

## 3. Bước 2: Tạo Auto Scaling group một instance

**📘 Theo docs AWS**

Dùng quy trình sau để tiếp tục từ chỗ bạn dừng lại sau khi tạo launch template.

**Để tạo Auto Scaling group**

1. Trên trang **Choose launch template or configuration**, ở **Auto Scaling group name**, nhập **my-first-asg**.
2. Chọn **Next**.

   Trang **Choose instance launch options** hiện ra, cho phép bạn chọn thiết lập mạng VPC mà Auto Scaling group sẽ dùng, và đưa ra các tùy chọn để launch On-Demand và Spot Instance.

3. Trong phần **Network**, giữ **VPC** là default VPC của AWS Region bạn đã chọn, hoặc chọn VPC của riêng bạn. Default VPC được cấu hình sẵn để instance có kết nối internet. VPC này có một public subnet trong mỗi Availability Zone của Region.
4. Ở **Availability Zones and subnets**, chọn một subnet từ mỗi Availability Zone bạn muốn đưa vào. Dùng subnet ở nhiều Availability Zone để có tính sẵn sàng cao. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
5. Trong phần **Instance type requirements**, dùng thiết lập mặc định cho bước này đơn giản. (Không override launch template.) Trong tutorial này, bạn chỉ launch một On-Demand Instance dùng instance type đã chỉ định trong launch template.
6. Giữ các giá trị mặc định còn lại cho tutorial này và chọn **Skip to review**.

   > **Lưu ý**
   > Kích thước ban đầu của group được quyết định bởi desired capacity. Giá trị mặc định là `1` instance.

7. Trên trang **Review**, xem lại thông tin của group, rồi chọn **Create Auto Scaling group**.

---

## 4. Bước 3: Kiểm tra Auto Scaling group

**📘 Theo docs AWS**

Giờ bạn đã tạo Auto Scaling group, bạn có thể kiểm tra xem group đã launch một EC2 instance hay chưa.

> **Mẹo**
> Trong quy trình sau, bạn xem các phần **Activity history** và **Instances** của Auto Scaling group. Ở cả hai, các cột có tên đã được hiển thị sẵn. Để hiện các cột ẩn hoặc đổi số dòng hiển thị, chọn biểu tượng bánh răng ở góc trên bên phải của mỗi phần để mở cửa sổ tùy chọn, cập nhật thiết lập khi cần, rồi chọn **Confirm**.

**Để kiểm tra Auto Scaling group đã launch EC2 instance**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Tick check box bên cạnh Auto Scaling group bạn vừa tạo.

   Một khung chia (split pane) mở ra ở phía dưới trang **Auto Scaling groups**. Tab đầu tiên là **Details**, hiển thị thông tin về Auto Scaling group.

3. Chọn tab thứ hai, **Activity**. Dưới **Activity history**, bạn có thể xem tiến trình các hoạt động gắn với Auto Scaling group. Cột **Status** cho biết trạng thái hiện tại của instance. Khi instance đang được launch, cột status hiện `Not yet in service`. Trạng thái đổi thành `Successful` sau khi instance được launch. Bạn cũng có thể dùng nút refresh để xem trạng thái hiện tại của instance.
4. Trên tab **Instance management**, dưới **Instances**, bạn có thể xem trạng thái của instance.
5. Kiểm tra rằng instance đã launch thành công. Việc launch instance mất một khoảng thời gian ngắn.
   - Cột **Lifecycle** cho biết trạng thái của instance. Ban đầu instance ở trạng thái `Pending`. Khi instance sẵn sàng nhận traffic, trạng thái của nó là `InService`.
   - Cột **Health status** cho biết kết quả health check của Amazon EC2 Auto Scaling trên instance.

---

## 5. Bước 4: Terminate một instance trong Auto Scaling group

**📘 Theo docs AWS**

Làm theo các bước này để tìm hiểu thêm cách Amazon EC2 Auto Scaling hoạt động, cụ thể là cách nó launch instance mới khi cần. Kích thước tối thiểu của Auto Scaling group bạn tạo trong tutorial này là một instance. Do đó, nếu bạn terminate instance đang chạy đó, Amazon EC2 Auto Scaling phải launch một instance mới để thay thế.

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Tick check box bên cạnh Auto Scaling group của bạn.
3. Trên tab **Instance management**, dưới **Instances**, chọn ID của instance.

   Thao tác này đưa bạn tới trang **Instances** của Amazon EC2 console, nơi bạn có thể terminate instance.

4. Chọn **Actions**, **Instance State**, **Terminate**. Khi được hỏi xác nhận, chọn **Yes, Terminate**.
5. Trong navigation pane, dưới **Auto Scaling**, chọn **Auto Scaling Groups**. Chọn Auto Scaling group của bạn và chọn tab **Activity**.

   Khi bạn terminate một instance từ trang **Instances**, phải mất một đến hai phút sau đó instance mới mới được launch. Trong activity history, khi scaling activity bắt đầu, bạn sẽ thấy một mục cho việc terminate instance đầu tiên và một mục cho việc launch instance mới. Dùng nút refresh cho đến khi bạn thấy các mục mới.

6. Trên tab **Instance management**, phần **Instances** chỉ hiển thị instance mới.
7. Trong navigation pane, dưới **Instances**, chọn **Instances**. Trang này hiển thị cả instance đã bị terminate và instance mới đang chạy.

**💡 Giải thích thêm**

Vì minimum size = 1, khi instance duy nhất bị terminate thì group rơi xuống dưới minimum → Auto Scaling buộc phải launch instance mới. Đó là điều bạn thấy trong **Activity history** (một mục terminate + một mục launch).

---

## 6. Bước 5: Các bước tiếp theo

**📘 Theo docs AWS**

Chuyển sang bước tiếp theo nếu bạn muốn xóa hạ tầng cơ bản vừa tạo. Nếu không, bạn có thể dùng hạ tầng này làm nền và thử một hoặc nhiều việc sau:

- Kết nối tới Linux instance bằng Session Manager hoặc SSH. Để biết thêm, xem [Connect to your EC2 instance using Session Manager](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-with-systems-manager-session-manager.html) và [Connect to your Linux instance using SSH](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-to-linux-instance.html) trong *Amazon EC2 User Guide*.
- Cấu hình thông báo Amazon SNS để báo cho bạn mỗi khi Auto Scaling group launch hoặc terminate instance. Để biết thêm, xem [Amazon SNS notification options](../10%20-%20Monitor/10-05-ec2-auto-scaling-sns-notifications.md).
- Scale Auto Scaling group thủ công để thử thông báo SNS. Để biết thêm, xem [Change the desired capacity of your Auto Scaling group](../08%20-%20Scale%20your%20group/08-04-ec2-auto-scaling-scaling-manually.md#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có).

Bạn cũng có thể bắt đầu làm quen với các khái niệm auto scaling bằng cách đọc về [Target tracking scaling policies](../08%20-%20Scale%20your%20group/08-06-01-00-as-scaling-target-tracking.md). Nếu tải lên ứng dụng thay đổi, Auto Scaling group có thể tự động scale out (thêm instance) và scale in (chạy ít instance hơn) bằng cách điều chỉnh desired capacity của group trong giới hạn minimum và maximum capacity. Để biết thêm về việc đặt các giới hạn này, xem [Set scaling limits for your Auto Scaling group](../08%20-%20Scale%20your%20group/08-02-asg-capacity-limits.md).

---

## 7. Bước 6: Dọn dẹp

**📘 Theo docs AWS**

Bạn có thể xóa toàn bộ hạ tầng scaling, hoặc chỉ xóa Auto Scaling group và giữ lại launch template để dùng sau.

Nếu bạn đã launch một instance không thuộc [AWS Free Tier](https://aws.amazon.com/free/), bạn nên terminate instance để tránh phát sinh thêm phí. Khi bạn terminate instance, dữ liệu gắn với nó cũng sẽ bị xóa.

**Để xóa Auto Scaling group**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Tick check box bên cạnh Auto Scaling group của bạn (`my-first-asg`).
3. Chọn **Delete**.
4. Khi được hỏi xác nhận, gõ **delete** để xác nhận xóa Auto Scaling group đã chọn, rồi chọn **Delete**.

   Một biểu tượng loading ở cột **Name** cho biết Auto Scaling group đang bị xóa. Khi việc xóa đã xảy ra, các cột **Desired**, **Min** và **Max** hiển thị `0` instance cho Auto Scaling group. Mất vài phút để terminate instance và xóa group. Refresh danh sách để xem trạng thái hiện tại.

Bỏ qua quy trình sau nếu bạn muốn giữ launch template.

**Để xóa launch template**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Chọn launch template của bạn (`my-template-for-auto-scaling`).
3. Chọn **Actions**, **Delete template**.
4. Khi được hỏi xác nhận, gõ **Delete** để xác nhận xóa launch template đã chọn, rồi chọn **Delete**.
