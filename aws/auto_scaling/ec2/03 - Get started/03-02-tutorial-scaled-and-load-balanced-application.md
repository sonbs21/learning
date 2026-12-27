# Tutorial: Set up a scaled and load-balanced application

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tutorial: Set up a scaled and load-balanced application**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/tutorial-ec2-auto-scaling-load-balancer.html>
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
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Bước 1: Thiết lập launch template hoặc launch configuration](#2-bước-1-thiết-lập-launch-template-hoặc-launch-configuration)
   - [2.1 Chọn hoặc tạo launch template](#21-chọn-hoặc-tạo-launch-template)
   - [2.2 Chọn hoặc tạo launch configuration](#22-chọn-hoặc-tạo-launch-configuration)
3. [Bước 2: Tạo Auto Scaling group](#3-bước-2-tạo-auto-scaling-group)
4. [Bước 3: Kiểm tra load balancer đã được attach](#4-bước-3-kiểm-tra-load-balancer-đã-được-attach)
5. [Bước 4: Các bước tiếp theo](#5-bước-4-các-bước-tiếp-theo)
6. [Bước 5: Dọn dẹp](#6-bước-5-dọn-dẹp)
7. [Tài nguyên liên quan](#7-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Trước khi làm tutorial này, chúng tôi khuyên bạn xem trước tutorial nhập môn sau: [Create your first Auto Scaling group](03-01-tutorial-create-your-first-auto-scaling-group.md).

Việc register Auto Scaling group với một load balancer của Elastic Load Balancing giúp bạn thiết lập một ứng dụng có cân bằng tải. Elastic Load Balancing làm việc cùng Amazon EC2 Auto Scaling để phân phối traffic đến trên các Amazon EC2 instance khỏe mạnh. Điều này tăng khả năng mở rộng và tính sẵn sàng của ứng dụng. Bạn có thể bật Elastic Load Balancing ở nhiều Availability Zone để tăng khả năng chịu lỗi của ứng dụng.

Trong tutorial này, chúng tôi trình bày các bước cơ bản để thiết lập một ứng dụng có cân bằng tải ngay khi Auto Scaling group được tạo. Khi hoàn tất, kiến trúc của bạn sẽ trông giống sơ đồ sau:

![Một Auto Scaling group với một Application Load Balancer.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/elb-tutorial-architecture-diagram.png)

Elastic Load Balancing hỗ trợ nhiều loại load balancer. Chúng tôi khuyên bạn dùng **Application Load Balancer** cho tutorial này.

Để biết thêm về việc đưa load balancer vào kiến trúc, xem [Use Elastic Load Balancing to distribute incoming application traffic in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-06-00-autoscaling-load-balancer.md).

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

- Một load balancer và target group. Đảm bảo chọn cho load balancer **cùng các Availability Zone** mà bạn định dùng cho Auto Scaling group. Để biết thêm, xem [Getting started with Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-getting-started.html) trong *Elastic Load Balancing User Guide*.
- Một security group cho launch template hoặc launch configuration. Security group phải cho phép truy cập từ load balancer trên cả **listener port** (thường là port 80 cho traffic HTTP) lẫn port mà bạn muốn Elastic Load Balancing dùng cho **health check**. Để biết thêm, xem tài liệu tương ứng:
  - [Target security groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-register-targets.html#target-security-groups) trong *User Guide for Application Load Balancers*
  - [Target security groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/target-group-register-targets.html#target-security-groups) trong *User Guide for Network Load Balancers*

  Tùy chọn, nếu instance của bạn sẽ có địa chỉ IP public, bạn có thể cho phép traffic SSH để kết nối tới instance.
- (Tùy chọn) Một IAM role cấp quyền cho ứng dụng truy cập AWS.
- (Tùy chọn) Một Amazon Machine Image (AMI) được định nghĩa làm template nguồn cho các Amazon EC2 instance. Để tạo ngay bây giờ, hãy launch một instance. Chỉ định IAM role (nếu bạn đã tạo) và mọi script cấu hình bạn cần dưới dạng user data. Kết nối tới instance và tùy biến nó. Ví dụ, bạn có thể cài phần mềm và ứng dụng, sao chép dữ liệu, và attach thêm EBS volume. Kiểm thử ứng dụng trên instance để đảm bảo nó được cấu hình đúng. Lưu cấu hình đã cập nhật này thành một custom AMI. Nếu sau đó bạn không cần instance nữa, bạn có thể terminate nó. Các instance được launch từ custom AMI mới này sẽ bao gồm những tùy biến bạn đã làm khi tạo AMI.
- Một virtual private cloud (VPC). Tutorial này dùng default VPC, nhưng bạn có thể dùng VPC của riêng mình. Nếu dùng VPC riêng, đảm bảo nó có một subnet ánh xạ tới mỗi Availability Zone của Region bạn đang làm việc. Tối thiểu, bạn phải có **hai public subnet** để tạo load balancer. Bạn cũng phải có hoặc hai private subnet, hoặc hai public subnet để tạo Auto Scaling group và register nó với load balancer.

**💡 Giải thích thêm**

| Thứ cần có | Bắt buộc? | Điểm cần nhớ |
|---|---|---|
| Load balancer + target group | Có | Cùng Availability Zone với Auto Scaling group |
| Security group | Có | Mở cho load balancer ở listener port và health check port |
| IAM role | Không | Cho ứng dụng truy cập AWS |
| Custom AMI | Không | Đóng gói sẵn phần mềm, cấu hình |
| VPC | Có | ≥ 2 public subnet cho load balancer; 2 private hoặc 2 public subnet cho Auto Scaling group |

---

## 2. Bước 1: Thiết lập launch template hoặc launch configuration

**📘 Theo docs AWS**

Dùng launch template hoặc launch configuration cho tutorial này.

### 2.1 Chọn hoặc tạo launch template

**📘 Theo docs AWS**

Nếu bạn đã có một launch template muốn dùng, chọn nó theo quy trình sau.

**Để chọn một launch template có sẵn**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Trên thanh điều hướng phía trên màn hình, chọn Region nơi load balancer đã được tạo.
3. Chọn một launch template.
4. Chọn **Actions**, **Create Auto Scaling group**.

Hoặc, để tạo một launch template mới, dùng quy trình sau.

**Để tạo launch template**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Trên thanh điều hướng phía trên màn hình, chọn Region nơi load balancer đã được tạo.
3. Chọn **Create launch template**.
4. Nhập tên và mô tả cho phiên bản đầu tiên của launch template.
5. Ở **Application and OS Images (Amazon Machine Image)**, chọn ID của AMI cho instance. Bạn có thể tìm trong mọi AMI có sẵn, hoặc chọn AMI từ danh sách **Recents** hoặc **Quick Start**. Nếu không thấy AMI cần dùng, chọn **Browse more AMIs** để duyệt toàn bộ danh mục AMI.
6. Ở **Instance type**, chọn cấu hình phần cứng cho instance, tương thích với AMI bạn đã chọn.
7. (Tùy chọn) Ở **Key pair (login)**, chọn key pair dùng khi kết nối tới instance.
8. Ở **Network settings**, mở rộng **Advanced network configuration** và làm như sau:
   1. Chọn **Add network interface** để cấu hình network interface chính.
   2. Ở **Auto-assign public IP**, chỉ định instance có nhận địa chỉ IPv4 public hay không. Mặc định, Amazon EC2 gán địa chỉ IPv4 public nếu EC2 instance được launch vào default subnet, hoặc vào subnet đã được cấu hình tự động gán địa chỉ IPv4 public. Nếu bạn không cần kết nối tới instance, bạn có thể chọn **Disable** để ngăn instance trong group nhận traffic trực tiếp từ internet. Khi đó, chúng chỉ nhận traffic từ load balancer.
   3. Ở **Security group ID**, chỉ định một security group cho instance, thuộc cùng VPC với load balancer.
   4. Ở **Delete on termination**, chọn **Yes**. Thiết lập này xóa network interface khi Auto Scaling group scale in và terminate instance mà network interface đang được attach.
9. (Tùy chọn) Để phân phối credential tới instance một cách an toàn, ở **Advanced details**, **IAM instance profile**, nhập Amazon Resource Name (ARN) của IAM role.
10. (Tùy chọn) Để chỉ định user data hoặc script cấu hình cho instance, dán nó vào **Advanced details**, **User data**.
11. Chọn **Create launch template**.
12. Trên trang xác nhận, chọn **Create Auto Scaling group**.

### 2.2 Chọn hoặc tạo launch configuration

**📘 Theo docs AWS**

> **Lưu ý**
> Chúng tôi **đặc biệt không khuyến khích** dùng launch configuration trong ứng dụng mới vì đây là tính năng cũ (legacy) không có kế hoạch đầu tư thêm. Ngoài ra, các tài khoản mới tạo từ ngày 1 tháng 6 năm 2023 trở đi sẽ không có tùy chọn tạo launch configuration mới qua console. Để biết thêm, xem [Auto Scaling launch configurations](../06%20-%20Launch%20configurations/06-00-launch-configurations.md).

**Để chọn một launch configuration có sẵn**

1. Mở [trang Launch configurations](https://console.aws.amazon.com/ec2/v2/home?#LaunchConfigurations) của Amazon EC2 console.
2. Trên thanh điều hướng phía trên, chọn Region nơi load balancer đã được tạo.
3. Chọn một launch configuration.
4. Chọn **Actions**, **Create Auto Scaling group**.

Hoặc, để tạo một launch configuration mới, dùng quy trình sau.

**Để tạo launch configuration**

1. Mở [trang Launch configurations](https://console.aws.amazon.com/ec2/v2/home?#LaunchConfigurations) của Amazon EC2 console. Khi được hỏi xác nhận, chọn **View launch configurations** để xác nhận bạn muốn xem trang **Launch configurations**.
2. Trên thanh điều hướng phía trên, chọn Region nơi load balancer đã được tạo.
3. Chọn **Create launch configuration**, và nhập tên cho launch configuration.
4. Ở **Amazon machine image (AMI)**, nhập ID của AMI cho instance làm tiêu chí tìm kiếm.
5. Ở **Instance type**, chọn cấu hình phần cứng cho instance.
6. Dưới **Additional configuration**, chú ý các field sau:
   1. (Tùy chọn) Để phân phối credential tới EC2 instance một cách an toàn, ở **IAM instance profile**, chọn IAM role của bạn. Để biết thêm, xem [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md).
   2. (Tùy chọn) Để chỉ định user data hoặc script cấu hình cho instance, dán nó vào **Advanced details**, **User data**.
   3. (Tùy chọn) Ở **Advanced details**, **IP address type**, giữ giá trị mặc định. Khi tạo Auto Scaling group, bạn có thể gán địa chỉ IP public cho instance trong group bằng cách dùng các subnet có bật thuộc tính gán IP public, như các default subnet trong default VPC. Hoặc, nếu bạn không cần kết nối tới instance, bạn có thể chọn **Do not assign a public IP address to any instances** để ngăn instance trong group nhận traffic trực tiếp từ internet. Khi đó, chúng chỉ nhận traffic từ load balancer.
7. Ở **Security groups**, chọn một security group có sẵn thuộc cùng VPC với load balancer. Nếu bạn giữ nguyên lựa chọn **Create a new security group**, một rule SSH mặc định được cấu hình cho Amazon EC2 instance chạy Linux. Một rule RDP mặc định được cấu hình cho Amazon EC2 instance chạy Windows.
8. Ở **Key pair (login)**, chọn một tùy chọn dưới **Key pair options**.

   Nếu bạn đã cấu hình key pair cho Amazon EC2 instance, bạn có thể chọn nó ở đây.

   Nếu bạn chưa có key pair cho Amazon EC2 instance, chọn **Create a new key pair** và đặt cho nó một tên dễ nhận biết. Chọn **Download key pair** để tải key pair về máy.

   > **Quan trọng**
   > Nếu bạn cần kết nối tới instance, đừng chọn **Proceed without a key pair**.

9. Tick check box xác nhận, rồi chọn **Create launch configuration**.
10. Tick check box bên cạnh tên launch configuration mới và chọn **Actions**, **Create Auto Scaling group**.

**💡 Giải thích thêm**

Cả hai đường (launch template / launch configuration) đều dẫn tới cùng một chỗ: **Create Auto Scaling group**. Trang này khuyên rõ: dùng **launch template**; launch configuration là legacy, tài khoản tạo từ 1/6/2023 không tạo được launch configuration mới qua console.

Điểm chung cần chú ý ở cả hai: chọn đúng **Region của load balancer**, security group **cùng VPC với load balancer**, và có thể tắt IP public để instance chỉ nhận traffic qua load balancer.

---

## 3. Bước 2: Tạo Auto Scaling group

**📘 Theo docs AWS**

Dùng quy trình sau để tiếp tục từ chỗ bạn dừng lại sau khi tạo hoặc chọn launch template hoặc launch configuration.

**Để tạo Auto Scaling group**

1. Trên trang **Choose launch template or configuration**, ở **Auto Scaling group name**, nhập tên cho Auto Scaling group.
2. [Chỉ với launch template] Ở **Launch template**, chọn Auto Scaling group sẽ dùng phiên bản default, latest, hay một phiên bản cụ thể của launch template khi scale out.
3. Chọn **Next**.

   Trang **Choose instance launch options** hiện ra, cho phép bạn chọn thiết lập mạng VPC mà Auto Scaling group sẽ dùng, và đưa ra các tùy chọn để launch On-Demand và Spot Instance (nếu bạn đã chọn launch template).

4. Trong phần **Network**, ở **VPC**, chọn VPC mà bạn đã dùng cho load balancer. Nếu bạn chọn default VPC, nó đã được cấu hình sẵn để instance có kết nối internet. VPC này có một public subnet trong mỗi Availability Zone của Region.
5. Ở **Availability Zones and subnets**, chọn một hoặc nhiều subnet từ mỗi Availability Zone bạn muốn đưa vào, dựa theo các Availability Zone mà load balancer đang nằm. Để biết thêm, xem [Considerations when choosing VPC subnets](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md#3-lưu-ý-khi-chọn-vpc-subnet).
6. [Chỉ với launch template] Trong phần **Instance type requirements**, dùng thiết lập mặc định cho bước này đơn giản. (Không override launch template.) Trong tutorial này, bạn chỉ launch On-Demand Instance dùng instance type đã chỉ định trong launch template.
7. Chọn **Next** để tới trang **Configure advanced options**.
8. Để attach group vào một load balancer có sẵn, trong phần **Load balancing**, chọn **Attach to an existing load balancer**. Bạn có thể chọn **Choose from your load balancer target groups** hoặc **Choose from Classic Load Balancers**. Sau đó bạn có thể chọn tên một target group của Application Load Balancer hoặc Network Load Balancer bạn đã tạo, hoặc chọn tên một Classic Load Balancer.
9. (Tùy chọn) Ở **Health checks**, **Additional health check types**, chọn **Turn on Elastic Load Balancing health checks**.
10. (Tùy chọn) Ở **Health check grace period**, nhập khoảng thời gian, tính bằng giây. Đây là khoảng thời gian Amazon EC2 Auto Scaling cần chờ trước khi kiểm tra health status của một instance sau khi nó chuyển sang trạng thái `InService`. Để biết thêm, xem [Set the health check grace period for an Auto Scaling group](../10%20-%20Monitor/10-01-02-health-check-grace-period.md).
11. Khi đã cấu hình xong Auto Scaling group, chọn **Skip to review**.
12. Trên trang **Review**, xem lại chi tiết Auto Scaling group. Bạn có thể chọn **Edit** để thay đổi. Khi xong, chọn **Create Auto Scaling group**.

Sau khi bạn tạo Auto Scaling group có attach load balancer, load balancer sẽ tự động register các instance mới khi chúng online. Hiện tại bạn chỉ có một instance, nên không có nhiều thứ để register. Tuy nhiên, bạn có thể thêm instance bằng cách cập nhật desired capacity của group. Để xem hướng dẫn từng bước, xem [Change the desired capacity of your Auto Scaling group](../08%20-%20Scale%20your%20group/08-04-ec2-auto-scaling-scaling-manually.md#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có).

**💡 Giải thích thêm**

So với tutorial đầu tiên, điểm mới nằm ở trang **Configure advanced options**:

| Thiết lập | Tác dụng |
|---|---|
| **Attach to an existing load balancer** | Gắn group vào target group (ALB/NLB) hoặc Classic Load Balancer → instance mới tự được register |
| **Turn on Elastic Load Balancing health checks** | Thêm health check của load balancer vào health check của group |
| **Health check grace period** | Số giây chờ sau `InService` trước khi bắt đầu kiểm tra health |

---

## 4. Bước 3: Kiểm tra load balancer đã được attach

**📘 Theo docs AWS**

**Để kiểm tra load balancer đã được attach**

1. Từ [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console, tick check box bên cạnh Auto Scaling group của bạn.
2. Trên tab **Details**, mục **Load balancing** hiển thị mọi target group của load balancer hoặc Classic Load Balancer đã được attach.
3. Trên tab **Activity**, trong **Activity history**, bạn có thể kiểm tra rằng instance đã launch thành công. Cột **Status** cho biết Auto Scaling group đã launch instance thành công hay chưa. Nếu instance launch thất bại, bạn có thể tìm gợi ý xử lý các lỗi launch instance phổ biến trong [Troubleshoot issues in Amazon EC2 Auto Scaling](../16%20-%20Troubleshoot/16-00-troubleshooting.md).
4. Trên tab **Instance management**, dưới **Instances**, bạn có thể kiểm tra instance đã sẵn sàng nhận traffic hay chưa. Ban đầu, instance ở trạng thái `Pending`. Khi instance sẵn sàng nhận traffic, trạng thái của nó là `InService`. Cột **Health status** cho biết kết quả health check của Amazon EC2 Auto Scaling trên instance. Mặc dù một instance có thể được đánh dấu là healthy, load balancer **chỉ** gửi traffic tới các instance vượt qua health check của load balancer.
5. Kiểm tra instance đã được register với load balancer. Mở [trang Target groups](https://console.aws.amazon.com/ec2/v2/#TargetGroups) của Amazon EC2 console. Chọn target group của bạn, rồi chọn tab **Targets**. Nếu trạng thái instance là `initial`, có lẽ là do chúng vẫn đang trong quá trình register, hoặc vẫn đang chạy health check. Khi trạng thái instance là `healthy`, chúng đã sẵn sàng sử dụng.

**💡 Giải thích thêm**

Có hai nơi xem "health", và chúng khác nhau:

| Nơi xem | Do ai kiểm tra | Ý nghĩa |
|---|---|---|
| Tab **Instance management** → cột **Health status** | Amazon EC2 Auto Scaling | Kết quả health check của group |
| **Target groups** → tab **Targets** (`initial` → `healthy`) | Load balancer | Chỉ khi `healthy` thì load balancer mới gửi traffic |

---

## 5. Bước 4: Các bước tiếp theo

**📘 Theo docs AWS**

Giờ bạn đã hoàn thành tutorial này, bạn có thể tìm hiểu thêm:

- Amazon EC2 Auto Scaling xác định một instance có healthy hay không dựa trên trạng thái của các health check mà Auto Scaling group dùng. Nếu bạn bật health check của load balancer và một instance không vượt qua health check đó, Auto Scaling group coi instance là unhealthy và thay thế nó. Để biết thêm, xem [Health checks](../10%20-%20Monitor/10-01-00-ec2-auto-scaling-health-checks.md).
- Bạn có thể mở rộng ứng dụng sang thêm một Availability Zone trong cùng Region để tăng khả năng chịu lỗi khi có sự cố dịch vụ. Để biết thêm, xem [Add an Availability Zone](../11%20-%20Work%20with%20other%20services/11-06-05-as-add-az-console.md).
- Bạn có thể cấu hình Auto Scaling group dùng một target tracking scaling policy. Policy này tự động tăng hoặc giảm số instance khi nhu cầu trên các instance thay đổi. Điều này cho phép group xử lý các thay đổi về lượng traffic mà ứng dụng nhận được. Để biết thêm, xem [Target tracking scaling policies](../08%20-%20Scale%20your%20group/08-06-01-00-as-scaling-target-tracking.md).

---

## 6. Bước 5: Dọn dẹp

**📘 Theo docs AWS**

Sau khi dùng xong các tài nguyên đã tạo cho tutorial này, bạn nên cân nhắc dọn dẹp chúng để tránh phát sinh chi phí không cần thiết.

**Để xóa Auto Scaling group**

1. Mở [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console.
2. Tick check box bên cạnh Auto Scaling group của bạn.
3. Chọn **Delete**.
4. Khi được hỏi xác nhận, gõ **delete** để xác nhận xóa Auto Scaling group đã chọn, rồi chọn **Delete**.

   Một biểu tượng loading ở cột **Name** cho biết Auto Scaling group đang bị xóa. Khi việc xóa đã xảy ra, các cột **Desired**, **Min** và **Max** hiển thị `0` instance cho Auto Scaling group. Mất vài phút để terminate instance và xóa group. Refresh danh sách để xem trạng thái hiện tại.

Bỏ qua quy trình sau nếu bạn muốn giữ launch template.

**Để xóa launch template**

1. Mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) của Amazon EC2 console.
2. Chọn launch template của bạn.
3. Chọn **Actions**, **Delete template**.
4. Khi được hỏi xác nhận, gõ **Delete** để xác nhận xóa launch template đã chọn, rồi chọn **Delete**.

Bỏ qua quy trình sau nếu bạn muốn giữ launch configuration.

**Để xóa launch configuration**

1. Mở [trang Launch configurations](https://console.aws.amazon.com/ec2/v2/home?#LaunchConfigurations) của Amazon EC2 console.
2. Chọn launch configuration của bạn.
3. Chọn **Actions**, **Delete launch configuration**.
4. Khi được hỏi xác nhận, chọn **Delete**.

Bỏ qua quy trình sau nếu bạn muốn giữ load balancer để dùng sau.

**Để xóa load balancer**

1. Mở [trang Load balancers](https://console.aws.amazon.com/ec2/v2/#LoadBalancers) của Amazon EC2 console.
2. Chọn load balancer và chọn **Actions**, **Delete**.
3. Khi được hỏi xác nhận, chọn **Yes, Delete**.

**Để xóa target group**

1. Mở [trang Target groups](https://console.aws.amazon.com/ec2/v2/#TargetGroups) của Amazon EC2 console.
2. Chọn target group và chọn **Actions**, **Delete**.
3. Khi được hỏi xác nhận, chọn **Yes, Delete**.

---

## 7. Tài nguyên liên quan

**📘 Theo docs AWS**

Với CloudFormation, bạn có thể tạo và provision các triển khai hạ tầng AWS một cách dự đoán được và lặp lại được, bằng cách dùng file template để tạo và xóa một tập tài nguyên cùng nhau như một đơn vị duy nhất (gọi là *stack*). Để biết thêm, xem [AWS CloudFormation User Guide](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html).

Để xem hướng dẫn dùng stack template để provision một Auto Scaling group và Application Load Balancer, xem [Walkthrough: Create a scaled and load-balanced application](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/walkthrough-autoscaling.html) trong *AWS CloudFormation User Guide*. Dùng walkthrough và template mẫu đó làm điểm khởi đầu để tạo các template tương tự phù hợp với nhu cầu của bạn.
