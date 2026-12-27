# Create a launch template using advanced settings

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a launch template using advanced settings**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/advanced-settings-for-your-launch-template.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên setting trên console và thông báo lỗi giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md) · Trang con: [05-02-01-request-spot-instances.md](05-02-01-request-spot-instances.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thiết lập bắt buộc](#1-thiết-lập-bắt-buộc)
2. [Thiết lập nâng cao](#2-thiết-lập-nâng-cao)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách tạo launch template với các thiết lập nâng cao từ AWS Management Console.

**Để tạo launch template dùng thiết lập nâng cao**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong navigation pane, dưới **Instances**, chọn **Launch Templates**, rồi chọn **Create launch template**.
3. Cấu hình launch template như mô tả trong các chủ đề sau:
   - [Thiết lập bắt buộc](#1-thiết-lập-bắt-buộc)
   - [Thiết lập nâng cao](#2-thiết-lập-nâng-cao)
4. Chọn **Create launch template**.

---

## 1. Thiết lập bắt buộc

**📘 Theo docs AWS**

Khi tạo launch template, bạn phải đưa vào các thiết lập bắt buộc sau.

**Launch template name**
Nhập một tên duy nhất mô tả launch template.

**Application and OS Images (Amazon Machine Image)**
Chọn Amazon Machine Image (AMI) bạn muốn dùng. Bạn có thể tìm hoặc duyệt để chọn AMI. Để scaling hiệu quả nhất, hãy chọn một custom AMI đã được cấu hình đầy đủ để launch instance cùng code ứng dụng của bạn và cần rất ít thay đổi khi launch.

**Instance type**
Chọn một instance type tương thích với AMI. Bạn có thể bỏ qua việc thêm instance type vào launch template nếu định dùng nhiều instance type được khai báo trong định nghĩa tài nguyên của chính Auto Scaling group. Instance type chỉ bắt buộc nếu bạn không định tạo một [mixed instances group](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

**💡 Giải thích thêm**

| Thiết lập | Bắt buộc khi nào |
|---|---|
| Launch template name | Luôn luôn |
| AMI | Luôn luôn (nên là custom AMI đã cài sẵn ứng dụng → launch nhanh) |
| Instance type | Chỉ khi **không** dùng mixed instances group |

---

## 2. Thiết lập nâng cao

**📘 Theo docs AWS**

Các thiết lập nâng cao là tùy chọn. Nếu bạn không cấu hình thiết lập nâng cao nào, các khả năng tương ứng sẽ không được thêm vào instance.

Mở rộng phần **Advanced details** để xem các thiết lập nâng cao. Các phần sau mô tả những thiết lập nâng cao hữu ích nhất cần chú ý khi tạo launch template cho Auto Scaling group. Để biết thêm, xem [Advanced details](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/create-launch-template.html#lt-advanced-details) trong *Amazon EC2 User Guide*.

**IAM instance profile**
Instance profile chứa IAM role bạn muốn dùng. Khi Auto Scaling group launch một EC2 instance, các quyền định nghĩa trong IAM role liên kết sẽ được cấp cho các ứng dụng chạy trên instance. Để biết thêm, xem [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md).

**Termination protection**
Khi bật, tính năng này ngăn người dùng terminate instance bằng Amazon EC2 console, lệnh CLI và API operation. Termination protection là lớp bảo vệ bổ sung chống việc terminate nhầm. Nó **không** ngăn Amazon EC2 Auto Scaling terminate instance. Để kiểm soát những instance nào Amazon EC2 Auto Scaling được terminate, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).

**Detailed CloudWatch monitoring**
Bạn có thể bật detailed monitoring cho EC2 instance để chúng gửi dữ liệu metric tới Amazon CloudWatch mỗi **1 phút**. Mặc định, EC2 instance gửi dữ liệu metric tới CloudWatch mỗi **5 phút**. Có tính thêm phí. Để biết thêm, xem [Configure monitoring for Auto Scaling instances](../10%20-%20Monitor/10-03-03-enable-as-instance-metrics.md).

**Credit specification**
Amazon EC2 cung cấp các burstable performance instance, như T2, T3 và T3a, cho phép ứng dụng vượt (burst) quá mức CPU cơ sở (baseline) khi cần. Mặc định, các instance này chỉ burst được trong thời gian giới hạn trước khi mức sử dụng CPU bị throttle. Bạn có thể tùy chọn bật **unlimited mode** để instance burst quá baseline lâu bao nhiêu tùy cần. Điều này cho phép ứng dụng duy trì hiệu năng CPU cao khi cần. Có thể tính thêm phí. Để biết thêm, xem [Use an Auto Scaling group to launch a burstable performance instance as Unlimited](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/burstable-performance-instances-how-to.html#burstable-performance-instances-auto-scaling-grp) trong *Amazon EC2 User Guide*.

**Placement group name**
Bạn có thể chỉ định một placement group và dùng chiến lược cluster hoặc partition để tác động tới vị trí vật lý của instance trong data center AWS. Với Auto Scaling group nhỏ, bạn cũng có thể dùng chiến lược spread. Để biết thêm, xem [Placement groups](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/placement-groups.html) trong *Amazon EC2 User Guide*.
Có một số lưu ý khi dùng placement group với Auto Scaling group:
- Nếu placement group được chỉ định ở cả launch template lẫn Auto Scaling group, placement group của **Auto Scaling group được ưu tiên**.
- Trong CloudFormation, hãy cẩn thận nếu bạn định nghĩa placement group trong launch template. Amazon EC2 Auto Scaling sẽ launch instance vào placement group đã chỉ định. Tuy nhiên, CloudFormation sẽ không nhận signal từ các instance đó nếu bạn dùng [UpdatePolicy](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-attribute-updatepolicy.html) với Auto Scaling group (dù điều này có thể thay đổi trong tương lai).

**Purchasing option**
Bạn có thể chọn **Request Spot Instances** để yêu cầu Spot Instance theo giá Spot, với mức trần là giá On-Demand, và chọn **Customize** để thay đổi thiết lập Spot Instance mặc định. Với Auto Scaling group, bạn phải chỉ định một request một lần (one-time) không có ngày kết thúc (mặc định). Để biết thêm, xem [Request Spot Instances for fault-tolerant and flexible applications](05-02-01-request-spot-instances.md). Thiết lập này có thể hữu ích trong trường hợp đặc biệt, nhưng nhìn chung tốt nhất là để trống và tạo một mixed instances group thay thế. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).
Nếu bạn chỉ định Spot Instance request trong launch template, bạn **không thể** tạo mixed instances group. Nếu bạn cố dùng launch template yêu cầu Spot Instance với một mixed instances group, bạn sẽ nhận thông báo lỗi sau: `Incompatible launch template: You cannot use a launch template that is set to request Spot Instances (InstanceMarketOptions) when you configure an Auto Scaling group with a mixed instances policy. Add a different launch template to the group and try again.`

**Capacity Reservation**
Capacity Reservation cho phép bạn đặt trước capacity cho Amazon EC2 instance ở một Availability Zone cụ thể trong khoảng thời gian bất kỳ. Để biết thêm, xem [On-Demand Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html) trong *Amazon EC2 User Guide*.
Bạn có thể chọn launch instance vào:
- bất kỳ Capacity Reservation đang mở nào (**Open**)
- một Capacity Reservation cụ thể (**Target by ID**)
- một nhóm Capacity Reservation (**Target by group**)

Để nhắm tới một Capacity Reservation cụ thể, instance type trong launch template phải khớp với instance type của reservation. Khi tạo Auto Scaling group, dùng cùng Availability Zone với Capacity Reservation. Tùy theo AWS Region bạn chọn, bạn có thể chọn nhắm tới một Capacity Block thay thế. Để biết thêm, xem [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](../11%20-%20Work%20with%20other%20services/11-02-02-capacity-reservation-create-asg-procedure.md#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template).
Để nhắm tới một nhóm Capacity Reservation, xem [Use Capacity Reservations in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-02-00-use-ec2-capacity-reservations.md). Bằng cách nhắm tới một nhóm Capacity Reservation, bạn có thể phân bố capacity qua nhiều Availability Zone để tăng khả năng phục hồi.

**Tenancy**
Amazon EC2 cung cấp ba lựa chọn tenancy cho EC2 instance:
- Shared (**Shared**) – Nhiều tài khoản AWS có thể dùng chung cùng phần cứng vật lý. Đây là lựa chọn tenancy mặc định khi launch instance.
- Dedicated instances (**Dedicated**) – Instance của bạn chạy trên phần cứng single-tenant. Không khách hàng AWS nào khác dùng chung server vật lý đó. Để biết thêm, xem [Dedicated Instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html) trong *Amazon EC2 User Guide*.
- Dedicated Hosts (**Dedicated host**) – Instance chạy trên một server vật lý dành riêng cho bạn dùng. Dùng Dedicated Host giúp dễ mang license của bạn (BYOL) có yêu cầu phần cứng riêng lên EC2 và đáp ứng các trường hợp tuân thủ (compliance). Nếu chọn lựa chọn này, bạn phải cung cấp một host resource group cho **Tenancy host resource group**. Để biết thêm, xem [Dedicated Hosts](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-hosts-overview.html) trong *Amazon EC2 User Guide*.

Việc hỗ trợ Dedicated Host chỉ có nếu bạn chỉ định một host resource group. Bạn không thể nhắm tới một host ID cụ thể hoặc dùng host placement affinity.
- Nếu bạn cố dùng launch template chỉ định host ID, bạn sẽ nhận thông báo lỗi sau: `Incompatible launch template: Tenancy host ID is not supported for Auto Scaling.`
- Nếu bạn cố dùng launch template chỉ định host placement affinity, bạn sẽ nhận thông báo lỗi sau: `Incompatible launch template: Auto Scaling does not support host placement affinity.`

**Tenancy host resource group**
Với AWS License Manager, bạn có thể mang license của mình lên AWS và quản lý chúng tập trung. Host resource group là một nhóm Dedicated Host được liên kết với một license configuration cụ thể của License Manager. Host resource group cho phép bạn dễ dàng launch EC2 instance lên các Dedicated Host phù hợp với nhu cầu license phần mềm. Bạn không cần cấp phát Dedicated Host thủ công trước. Chúng được tạo tự động khi cần. Lưu ý rằng khi bạn liên kết một AMI với một license configuration, AMI đó chỉ có thể liên kết với một host resource group tại một thời điểm. Để biết thêm, xem [Host resource groups in AWS License Manager](https://docs.aws.amazon.com/license-manager/latest/userguide/host-resource-groups.html) trong *License Manager User Guide*.

**License configurations**
Với thiết lập này, bạn có thể chỉ định license configuration cho instance mà không phải giới hạn tenancy của chúng vào Dedicated Host. License configuration theo dõi các license phần mềm được triển khai trên instance để bạn giám sát việc sử dụng license và việc tuân thủ. Để biết thêm, xem [Create a self-managed license](https://docs.aws.amazon.com/license-manager/latest/userguide/create-license-configuration.html) trong *License Manager User Guide*.

**Metadata accessible**
Bạn có thể chọn bật hoặc tắt truy cập tới HTTP endpoint của instance metadata service. Mặc định, HTTP endpoint được bật. Nếu bạn tắt endpoint, việc truy cập instance metadata sẽ bị tắt. Bạn chỉ có thể chỉ định điều kiện bắt buộc dùng IMDSv2 khi HTTP endpoint đang bật. Để biết thêm, xem [Configure the instance metadata options](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-options.html) trong *Amazon EC2 User Guide*.

**Metadata version**
Bạn có thể chọn bắt buộc dùng Instance Metadata Service Version 2 (IMDSv2) khi request instance metadata. Nếu bạn không chỉ định giá trị, mặc định là hỗ trợ cả IMDSv1 và IMDSv2. Để biết thêm, xem [Configure the instance metadata options](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-options.html) trong *Amazon EC2 User Guide*.

**Metadata token response hop limit**
Bạn có thể đặt số network hop cho phép đối với metadata token. Nếu không chỉ định giá trị, mặc định là 1. Để biết thêm, xem [Configure the instance metadata options](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-options.html) trong *Amazon EC2 User Guide*.

**User data**
Bạn có thể tùy biến và hoàn tất cấu hình instance lúc launch bằng cách chỉ định shell script hoặc chỉ thị cloud-init làm user data. User data chạy khi instance khởi động lần đầu, cho phép bạn tự động cài ứng dụng, dependency hoặc tùy biến lúc launch. Để biết thêm, xem [Run commands on your Linux instance at launch](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/user-data.html) trong *Amazon EC2 User Guide*.
Nếu bạn có các bản tải lớn hoặc script phức tạp, điều này làm tăng thời gian để instance sẵn sàng sử dụng. Khi đó, bạn có thể cần cấu hình một lifecycle hook để trì hoãn instance đạt trạng thái `InService` cho đến khi nó được provision đầy đủ. Để biết thêm về việc thêm lifecycle hook vào Auto Scaling group, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).

**💡 Giải thích thêm**

Tóm tắt các thiết lập nâng cao theo trang này:

| Thiết lập | Tác dụng | Lưu ý với Auto Scaling |
|---|---|---|
| IAM instance profile | Cấp quyền IAM role cho ứng dụng trên instance | — |
| Termination protection | Chặn người dùng terminate nhầm | **Không** chặn Auto Scaling terminate (dùng scale-in protection cho việc đó) |
| Detailed CloudWatch monitoring | Metric mỗi 1 phút thay vì 5 phút | Tính thêm phí |
| Credit specification | Unlimited mode cho T2/T3/T3a | Có thể tính thêm phí |
| Placement group | Cluster / partition / spread | Placement group của group thắng; cẩn thận với CloudFormation `UpdatePolicy` |
| Purchasing option (Spot) | Chỉ launch Spot | Không dùng chung được với mixed instances group; AWS khuyên dùng mixed instances group |
| Capacity Reservation | Open / Target by ID / Target by group | Target by ID: instance type và AZ phải khớp reservation |
| Tenancy | Shared / Dedicated / Dedicated host | Dedicated host chỉ qua host resource group; không host ID, không host placement affinity |
| Metadata (accessible / version / hop limit) | Bật/tắt IMDS, bắt buộc IMDSv2, hop limit (mặc định 1) | — |
| User data | Script/cloud-init chạy lúc khởi động lần đầu | Script nặng → cân nhắc lifecycle hook để chờ provision xong rồi mới `InService` |
