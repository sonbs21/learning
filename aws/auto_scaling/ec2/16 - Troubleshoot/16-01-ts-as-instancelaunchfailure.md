# Troubleshoot Amazon EC2 Auto Scaling: EC2 instance launch failures

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot Amazon EC2 Auto Scaling: EC2 instance launch failures**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ts-as-instancelaunchfailure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thông báo lỗi giữ nguyên tiếng Anh (đặt trong khối code) để bạn tìm kiếm đúng chuỗi. *Launch template*, *launch configuration*, *block device mapping*, *placement group*, *service-linked role*, *customer managed key*, *grant*, *Capacity Reservation*, *Capacity Block*, *Spot*, tên lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [16-00-troubleshooting.md](16-00-troubleshooting.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình được yêu cầu hiện không được hỗ trợ](#1-cấu-hình-được-yêu-cầu-hiện-không-được-hỗ-trợ)
2. [Security group không tồn tại](#2-security-group-không-tồn-tại)
3. [Key pair không tồn tại](#3-key-pair-không-tồn-tại)
4. [Instance type không được hỗ trợ ở Availability Zone được yêu cầu](#4-instance-type-không-được-hỗ-trợ-ở-availability-zone-được-yêu-cầu)
5. [Giá Spot request thấp hơn giá tối thiểu](#5-giá-spot-request-thấp-hơn-giá-tối-thiểu)
6. [Tên device không hợp lệ](#6-tên-device-không-hợp-lệ)
7. [Giá trị cho tham số virtualName không hợp lệ](#7-giá-trị-cho-tham-số-virtualname-không-hợp-lệ)
8. [EBS block device mapping không được hỗ trợ cho instance-store AMI](#8-ebs-block-device-mapping-không-được-hỗ-trợ-cho-instance-store-ami)
9. [Placement group không dùng được với instance type](#9-placement-group-không-dùng-được-với-instance-type)
10. [Client.InternalError: Client error on launch](#10-clientinternalerror-client-error-on-launch)
11. [Không đủ capacity cho instance type ở Availability Zone được yêu cầu](#11-không-đủ-capacity-cho-instance-type-ở-availability-zone-được-yêu-cầu)
12. [Reservation không đủ capacity tương thích và khả dụng](#12-reservation-không-đủ-capacity-tương-thích-và-khả-dụng)
13. [Capacity Block reservation chưa active](#13-capacity-block-reservation-chưa-active)
14. [Không có Spot capacity phù hợp](#14-không-có-spot-capacity-phù-hợp)
15. [Số instance đang chạy đã chạm giới hạn](#15-số-instance-đang-chạy-đã-chạm-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này cung cấp thông tin về các EC2 instance không launch được, nguyên nhân có thể có, và các bước bạn có thể làm để xử lý.

Để lấy thông báo lỗi, xem [Lấy thông báo lỗi từ scaling activity](16-00-troubleshooting.md#1-lấy-thông-báo-lỗi-từ-scaling-activity).

Khi EC2 instance của bạn không launch được, bạn có thể nhận một hoặc nhiều thông báo lỗi dưới đây (mỗi lỗi là một mục trong Mục lục ở trên).

**💡 Giải thích thêm**

- Phần lớn lời giải trong trang này có cùng khuôn: tạo launch template hoặc launch configuration mới với giá trị đúng, rồi cập nhật Auto Scaling group bằng lệnh `update-auto-scaling-group`.
- Các mục 11–15 là lỗi về capacity hoặc giới hạn; với nhiều lỗi trong số đó, Amazon EC2 Auto Scaling tự thử launch lại cho tới khi có capacity.

---

## 1. Cấu hình được yêu cầu hiện không được hỗ trợ

**📘 Theo docs AWS**

```
The requested configuration is currently not supported.
```

**Nguyên nhân**: Một số tùy chọn trong launch template hoặc launch configuration của bạn có thể không tương thích với instance type, hoặc cấu hình instance có thể không được hỗ trợ ở AWS Region hoặc các Availability Zone bạn yêu cầu.

**Cách xử lý**: Thử một cấu hình instance khác. Để tìm instance type đáp ứng yêu cầu của bạn, xem [Finding an Amazon EC2 instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-discovery.html) trong *Amazon EC2 User Guide*.

Để có thêm hướng dẫn xử lý vấn đề này, hãy kiểm tra những điều sau:

- Đảm bảo bạn đã chọn một AMI được instance type hỗ trợ. Ví dụ, nếu instance type dùng processor AWS Graviton dựa trên Arm thay vì processor Intel Xeon, bạn cần một AMI tương thích Arm. Để biết thêm về cách chọn instance type tương thích, xem [Compatibility for changing the instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/resize-limitations.html) trong *Amazon EC2 User Guide*.
- Kiểm tra rằng instance type có sẵn ở Region và các Availability Zone bạn yêu cầu. Các instance type thế hệ mới nhất có thể chưa có ở một Region hoặc Availability Zone nhất định. Các instance type thế hệ cũ có thể không có ở các Region và Availability Zone mới hơn. Để tìm instance type được cung cấp theo vị trí (Region hoặc Availability Zone), dùng lệnh [describe-instance-type-offerings](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instance-type-offerings.html). Để biết thêm, xem [Finding an Amazon EC2 instance type](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-discovery.html) trong *Amazon EC2 User Guide*.
- Nếu bạn dùng Dedicated Instance hoặc Dedicated Host, đảm bảo bạn đã chọn một instance type được hỗ trợ dưới dạng Dedicated Instance hoặc Dedicated Host.

---

## 2. Security group không tồn tại

**📘 Theo docs AWS**

```
The security group <name of the security group> does not exist. Launching EC2 instance failed.
```

**Nguyên nhân**: Security group được chỉ định trong launch template hoặc launch configuration của bạn có thể đã bị xóa.

**Cách xử lý**:

1. Dùng lệnh [describe-security-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-security-groups.html) để lấy danh sách security group gắn với account của bạn.
2. Từ danh sách, chọn các security group sẽ dùng. Nếu muốn tạo security group mới, dùng lệnh [create-security-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-security-group.html).
3. Tạo launch template hoặc launch configuration mới.
4. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 3. Key pair không tồn tại

**📘 Theo docs AWS**

```
The key pair <key pair associated with your EC2 instance> does not exist. Launching EC2 instance failed.
```

**Nguyên nhân**: Key pair được dùng khi launch instance có thể đã bị xóa.

**Cách xử lý**:

1. Dùng lệnh [describe-key-pairs](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-key-pairs.html) để lấy danh sách key pair bạn có.
2. Từ danh sách, chọn key pair sẽ dùng. Nếu muốn tạo key pair mới, dùng lệnh [create-key-pair](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-key-pair.html).
3. Tạo launch template hoặc launch configuration mới.
4. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 4. Instance type không được hỗ trợ ở Availability Zone được yêu cầu

**📘 Theo docs AWS**

**Thông báo lỗi**:

```
Your requested instance type (<instance type>) is not supported in your requested Availability Zone (<instance Availability Zone>)...Launching EC2 instance failed.
```

**Nguyên nhân**: Các Availability Zone được chỉ định trong Auto Scaling group không hỗ trợ instance type bạn chọn.

**Cách xử lý**:

1. Kiểm tra Availability Zone nào hỗ trợ instance type bạn chọn bằng lệnh [describe-instance-type-offerings](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-instance-type-offerings.html), hoặc từ Amazon EC2 console bằng cách xem giá trị **Availability Zones** ở networking pane của trang **Instance types**.
2. Cập nhật hoặc gỡ subnet của các zone không được hỗ trợ trong thiết lập Auto Scaling group bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Để biết thêm, xem [Add an Availability Zone](../11%20-%20Work%20with%20other%20services/11-06-05-as-add-az-console.md).

---

## 5. Giá Spot request thấp hơn giá tối thiểu

**📘 Theo docs AWS**

```
Your Spot request price of 0.015 is lower than the minimum required Spot request fulfillment price of 0.0735...
```

**Nguyên nhân**: Giá tối đa (Spot maximum price) trong request của bạn thấp hơn Spot price của instance type bạn chọn.

**Cách xử lý**: Gửi một request mới với Spot maximum price cao hơn (có thể bằng giá On-Demand). Trước đây, Spot price bạn trả dựa trên việc đấu giá (bidding). Ngày nay, bạn trả theo Spot price hiện tại. Đặt giá tối đa cao hơn giúp dịch vụ Amazon EC2 Spot có nhiều cơ hội hơn để launch và duy trì lượng capacity bạn cần.

---

## 6. Tên device không hợp lệ

**📘 Theo docs AWS**

```
Invalid device name <device name> / Invalid device name upload. Launching EC2 instance failed.
```

**Nguyên nhân 1**: Block device mapping trong launch template hoặc launch configuration của bạn có thể chứa tên block device không có sẵn hoặc hiện không được hỗ trợ.

**Cách xử lý**:

1. Kiểm tra các tên device có sẵn cho cấu hình instance cụ thể của bạn. Để biết chi tiết về cách đặt tên device, xem [Device names on Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/device_naming.html) trong *Amazon EC2 User Guide*.
2. Tạo thủ công một Amazon EC2 instance không thuộc Auto Scaling group và điều tra vấn đề. Nếu cấu hình đặt tên block device xung đột với các tên trong Amazon Machine Image (AMI), instance sẽ fail lúc launch. Để biết thêm, xem [Block device mappings](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/block-device-mapping-concepts.html) trong *Amazon EC2 User Guide*.
3. Sau khi xác nhận instance launch thành công, dùng lệnh [describe-volumes](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/describe-volumes.html) để xem các volume được hiển thị cho instance như thế nào.
4. Tạo launch template hoặc launch configuration mới dùng tên device được liệt kê trong mô tả volume.
5. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

**💡 Giải thích thêm**

- Cách làm của trang này là đi đường vòng: launch tay một instance ngoài group, xem tên device thực tế qua `describe-volumes`, rồi dùng đúng tên đó trong launch template/launch configuration mới.

---

## 7. Giá trị cho tham số virtualName không hợp lệ

**📘 Theo docs AWS**

```
Value (<name associated with the instance storage device>) for parameter virtualName is invalid... Launching EC2 instance failed.
```

**Nguyên nhân**: Định dạng được chỉ định cho virtual name gắn với block device không đúng.

**Cách xử lý**:

1. Tạo launch template hoặc launch configuration mới, chỉ định tên device trong tham số `virtualName`. Để biết về định dạng tên device, xem [Device naming on Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/device_naming.html) trong *Amazon EC2 User Guide*.
2. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 8. EBS block device mapping không được hỗ trợ cho instance-store AMI

**📘 Theo docs AWS**

```
EBS block device mappings not supported for instance-store AMIs.
```

**Nguyên nhân**: Block device mapping được chỉ định trong launch template hoặc launch configuration không được hỗ trợ trên instance của bạn.

**Cách xử lý**:

1. Tạo launch template hoặc launch configuration mới với block device mapping được instance type của bạn hỗ trợ. Để biết thêm, xem [Block device mapping](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/block-device-mapping-concepts.html) trong *Amazon EC2 User Guide*.
2. Cập nhật Auto Scaling group với launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 9. Placement group không dùng được với instance type

**📘 Theo docs AWS**

```
Placement groups may not be used with instances of type '<instance type>'. Launching EC2 instance failed.
```

**Nguyên nhân**: Cluster placement group của bạn chứa một instance type không hợp lệ.

**Cách xử lý**:

1. Để biết các instance type hợp lệ được placement group hỗ trợ, xem [Placement groups](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/placement-groups.html) trong *Amazon EC2 User Guide*.
2. Làm theo hướng dẫn chi tiết trong [Placement groups](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/placement-groups.html) để tạo placement group mới.
3. Hoặc, tạo launch template hoặc launch configuration mới với instance type được hỗ trợ.
4. Cập nhật Auto Scaling group với placement group, launch template hoặc launch configuration mới bằng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

---

## 10. Client.InternalError: Client error on launch

**📘 Theo docs AWS**

```
Client.InternalError: Client error on launch.
```

**Vấn đề**: Amazon EC2 Auto Scaling cố launch một instance có EBS volume được mã hóa, nhưng service-linked role không có quyền truy cập AWS KMS customer managed key dùng để mã hóa volume đó. Để biết thêm, xem [Required AWS KMS key policy for use with encrypted volumes](../12%20-%20Security/12-03-01-key-policy-requirements-EBS-encryption.md).

**Nguyên nhân 1**: Bạn cần một key policy cấp quyền dùng customer managed key cho đúng service-linked role.

**Cách xử lý 1**: Cho phép service-linked role dùng customer managed key như sau:

1. Xác định service-linked role sẽ dùng cho Auto Scaling group này.
2. Cập nhật key policy trên customer managed key và cho phép service-linked role dùng customer managed key.
3. Cập nhật Auto Scaling group để dùng service-linked role đó.

Để xem ví dụ key policy cho phép service-linked role dùng customer managed key, xem [Example 1: Key policy sections that allow access to the customer managed key](../12%20-%20Security/12-03-01-key-policy-requirements-EBS-encryption.md#3-ví-dụ-1-phần-key-policy-cho-phép-truy-cập-customer-managed-key).

**Nguyên nhân 2**: Nếu customer managed key và Auto Scaling group nằm ở hai AWS account *khác nhau*, bạn cần cấu hình cross-account access tới customer managed key để cấp quyền dùng customer managed key cho đúng service-linked role.

**Cách xử lý 2**: Cho phép service-linked role ở account bên ngoài dùng customer managed key ở account local như sau:

1. Cập nhật key policy trên customer managed key để cho account chứa Auto Scaling group quyền truy cập customer managed key.
2. Định nghĩa một IAM user hoặc role trong account chứa Auto Scaling group có thể tạo grant.
3. Xác định service-linked role sẽ dùng cho Auto Scaling group này.
4. Tạo một grant cho customer managed key với đúng service-linked role làm grantee principal.
5. Cập nhật Auto Scaling group để dùng service-linked role đó.

Để biết thêm, xem [Example 2: Key policy sections that allow cross-account access to the customer managed key](../12%20-%20Security/12-03-01-key-policy-requirements-EBS-encryption.md#4-ví-dụ-2-phần-key-policy-cho-phép-truy-cập-customer-managed-key-từ-account-khác).

**Cách xử lý 3**: Dùng một customer managed key nằm cùng AWS account với Auto Scaling group.

1. Copy và mã hóa lại snapshot bằng một customer managed key khác thuộc cùng account với Auto Scaling group.
2. Cho phép service-linked role dùng customer managed key mới. Xem các bước ở Cách xử lý 1.

**💡 Giải thích thêm**

- Lỗi này nghe chung chung nhưng theo trang này nguyên nhân là quyền KMS: service-linked role của Auto Scaling không dùng được key mã hóa EBS volume.
- Ba hướng xử lý: sửa key policy (cùng account), key policy + grant (khác account), hoặc mã hóa lại snapshot bằng key cùng account.

---

## 11. Không đủ capacity cho instance type ở Availability Zone được yêu cầu

**📘 Theo docs AWS**

**Thông báo lỗi**:

```
We currently do not have sufficient <instance type> capacity in the Availability Zone you requested (<requested Availability Zone>). Our system will be working on provisioning additional capacity. You can currently get <instance type> capacity by not specifying an Availability Zone in your request or choosing <list of Availability Zones that currently supports the instance type>. Launching EC2 instance failed.
```

**Nguyên nhân**: Tại thời điểm này, tổ hợp instance type và Availability Zone được yêu cầu không được hỗ trợ.

**Cách xử lý**: Để xử lý, hãy thử:

- Đợi vài phút để Amazon EC2 Auto Scaling tìm capacity cho instance type này ở các Availability Zone khác đã được bật.
- Mở rộng Auto Scaling group sang thêm Availability Zone. Để biết thêm, xem [Add an Availability Zone](../11%20-%20Work%20with%20other%20services/11-06-05-as-add-az-console.md).
- Làm theo best practice dùng nhiều instance type khác nhau để không phụ thuộc vào một instance type cụ thể. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

---

## 12. Reservation không đủ capacity tương thích và khả dụng

**📘 Theo docs AWS**

```
The requested reservation does not have sufficient compatible and available capacity for this request. Launching EC2 instance failed.
```

**Nguyên nhân 1**: Bạn đã chạm giới hạn số instance có thể launch bằng một On-Demand Capacity Reservation loại `targeted`.

**Cách xử lý 1**: Hoặc tăng số instance có thể launch bằng On-Demand Capacity Reservation `targeted`, hoặc dùng một Capacity Reservations group để phần vượt quá capacity đã đặt trước được launch dưới dạng On-Demand capacity thông thường. Để biết thêm, xem [Use Capacity Reservations in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-02-00-use-ec2-capacity-reservations.md).

**Nguyên nhân 2**: Bạn đã chạm giới hạn số instance có thể launch bằng một Capacity Block.

Với Capacity Block, bạn bị giới hạn bởi lượng capacity đã mua ban đầu. Nếu số lần launch nhiều hơn dự tính và dùng hết capacity hiện có, việc launch sẽ thất bại. Các instance đang terminate phải trải qua một quá trình dọn dẹp kéo dài trước khi terminate hẳn. Trong thời gian này, chúng không thể được dùng lại. Điều này cũng có thể khiến việc launch thất bại. Để biết thêm, xem [Target Capacity Blocks or interruptible Capacity Reservations from a launch template](../11%20-%20Work%20with%20other%20services/11-02-02-capacity-reservation-create-asg-procedure.md#2-target-capacity-block-hoặc-interruptible-capacity-reservation-từ-launch-template).

**Cách xử lý 2**: Để xử lý, hãy thử:

- Giữ nguyên request. Nếu một instance của Capacity Block đang terminate, bạn phải đợi vài phút để instance terminate xong và capacity khả dụng trở lại. Amazon EC2 Auto Scaling tiếp tục tự động gửi launch request cho tới khi có capacity.
- Đảm bảo bạn mua đủ capacity cho lúc tải cao điểm để không gặp lỗi này thường xuyên.

---

## 13. Capacity Block reservation chưa active

**📘 Theo docs AWS**

```
Your Capacity Block reservation <reservation id> is not active yet. Launching EC2 instance failed.
```

**Nguyên nhân**: Capacity Block được chỉ định chưa active.

**Cách xử lý**: Làm theo cách được khuyến nghị cho Capacity Block và dùng scheduled scaling. Cách này giúp bạn đảm bảo chỉ tăng desired capacity của Auto Scaling group khi reservation đang active, và giảm nó trước khi reservation kết thúc.

---

## 14. Không có Spot capacity phù hợp

**📘 Theo docs AWS**

```
There is no Spot capacity available that matches your request. Launching EC2 instance failed.
```

**Nguyên nhân**: Tại thời điểm này, không có đủ capacity dư để đáp ứng request Spot Instance của bạn.

**Cách xử lý**: Để xử lý, hãy thử:

- Đợi vài phút; capacity có thể thay đổi thường xuyên. Amazon EC2 Auto Scaling tiếp tục tự động gửi launch request cho tới khi có capacity.
- Mở rộng Auto Scaling group sang thêm Availability Zone. Để biết thêm, xem [Add an Availability Zone](../11%20-%20Work%20with%20other%20services/11-06-05-as-add-az-console.md).
- Làm theo best practice dùng nhiều instance type khác nhau để không phụ thuộc vào một instance type cụ thể. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

---

## 15. Số instance đang chạy đã chạm giới hạn

**📘 Theo docs AWS**

```
<number of instances> instance(s) are already running. Launching EC2 instance failed.
```

**Nguyên nhân**: Bạn đã chạm giới hạn số instance có thể launch trong một Region. Khi bạn tạo AWS account, chúng tôi đặt giới hạn mặc định cho số instance bạn có thể chạy trên mỗi Region.

**Cách xử lý**: Để xử lý, hãy thử:

- Nếu giới hạn hiện tại không đủ cho nhu cầu của bạn, bạn có thể yêu cầu tăng quota theo từng Region. Để biết thêm, xem [Amazon EC2 service quotas](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-resource-limits.html) trong *Amazon EC2 User Guide*.
- Gửi một request mới với số instance ít hơn (bạn có thể tăng lên sau).
