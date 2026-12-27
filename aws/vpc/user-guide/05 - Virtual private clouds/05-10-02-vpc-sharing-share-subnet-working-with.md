# Working with shared subnets

> Nguồn: **Amazon VPC User Guide — Working with shared subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-sharing-share-subnet-working-with.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chia sẻ subnet](#1-chia-sẻ-subnet)
2. [Ngừng chia sẻ shared subnet](#2-ngừng-chia-sẻ-shared-subnet)
3. [Xác định owner của shared subnet](#3-xác-định-owner-của-shared-subnet)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này mô tả cách làm việc với shared subnet trong AWS console và AWS CLI.

---

<a id="vpc-sharing-share-subnet"></a>

## 1. Chia sẻ subnet

**📘 Theo docs AWS**

Bạn có thể chia sẻ các nondefault subnet với những tài khoản khác trong tổ chức như sau. Ngoài ra, bạn có thể chia sẻ security group trên toàn AWS Organizations. Để biết thêm thông tin, xem [Share security groups with AWS Organizations](../09%20-%20Security/09-05-08-security-group-sharing.md).

**Chia sẻ subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet của bạn rồi chọn **Actions**, **Share subnet**.
1. Chọn resource share của bạn rồi chọn **Share subnet**.

**Chia sẻ subnet bằng AWS CLI**

Dùng các lệnh [create-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/create-resource-share.html) và [associate-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/associate-resource-share.html).

<a id="vpc-share-subnets-map-availability-zone"></a>

### 1.1. Đối chiếu subnet giữa các Availability Zone

Để đảm bảo tài nguyên được phân bố trên các Availability Zone của một Region, AWS ánh xạ Availability Zone với tên một cách độc lập cho từng tài khoản. Ví dụ, Availability Zone `us-east-1a` của tài khoản AWS này có thể không cùng vị trí với `us-east-1a` của tài khoản AWS khác.

Để phối hợp Availability Zone giữa các tài khoản khi chia sẻ VPC, bạn phải dùng *AZ ID*, một định danh duy nhất và nhất quán cho một Availability Zone. Ví dụ, `use1-az1` là AZ ID của một trong các Availability Zone ở Region `us-east-1`. Dùng AZ ID để xác định vị trí tài nguyên của tài khoản này so với tài khoản khác. Bạn có thể xem AZ ID của mỗi subnet trong Amazon VPC console.

Sơ đồ sau minh họa hai tài khoản có cách ánh xạ mã Availability Zone sang AZ ID khác nhau.

![Hai tài khoản có cách ánh xạ mã Availability Zone sang AZ ID khác nhau.](https://docs.aws.amazon.com/vpc/latest/userguide/images/availability-zone-mapping.png)

**💡 Giải thích thêm**

- **Tên AZ** (`us-east-1a`) chỉ có nghĩa trong một tài khoản. **AZ ID** (`use1-az1`) giống nhau ở mọi tài khoản, nên khi nói chuyện giữa các tài khoản phải dùng AZ ID.

---

<a id="vpc-sharing-stop-share-subnet"></a>

## 2. Ngừng chia sẻ shared subnet

**📘 Theo docs AWS**

Owner có thể ngừng chia sẻ một shared subnet với participant bất cứ lúc nào. Sau khi owner ngừng chia sẻ, các quy tắc sau được áp dụng:

- Các tài nguyên đang có của participant tiếp tục chạy trong subnet đã ngừng chia sẻ. Các AWS managed service (ví dụ Elastic Load Balancing) có workflow tự động/được quản lý (chẳng hạn auto scaling hoặc thay thế node) có thể cần truy cập liên tục tới shared subnet cho một số tài nguyên.
- Participant không thể tạo tài nguyên mới trong subnet đã ngừng chia sẻ nữa.
- Participant có thể sửa, mô tả và xóa các tài nguyên của mình trong subnet.
- Nếu participant vẫn còn tài nguyên trong subnet đã ngừng chia sẻ, owner không thể xóa shared subnet hay VPC chứa shared subnet. Owner chỉ có thể xóa subnet hoặc VPC đó sau khi các participant xóa hết tài nguyên trong subnet đã ngừng chia sẻ.

**Ngừng chia sẻ subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet của bạn rồi chọn **Actions**, **Share subnet**.
1. Chọn **Actions**, **Stop sharing**.

**Ngừng chia sẻ subnet bằng AWS CLI**

Dùng lệnh [disassociate-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/disassociate-resource-share.html).

---

<a id="vpc-sharing-view-owner"></a>

## 3. Xác định owner của shared subnet

**📘 Theo docs AWS**

Participant có thể xem các subnet được chia sẻ với mình bằng Amazon VPC console hoặc công cụ dòng lệnh.

**Xác định subnet owner bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**. Cột **Owner** hiển thị subnet owner.

**Xác định subnet owner bằng AWS CLI**

Dùng các lệnh [describe-subnets](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-subnets.html) và [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpcs.html); output của chúng có ID của owner.
