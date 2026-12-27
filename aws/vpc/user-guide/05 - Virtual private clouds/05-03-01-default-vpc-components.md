# Default VPC components

> Nguồn: **Amazon VPC User Guide — Default VPC components**
> <https://docs.aws.amazon.com/vpc/latest/userguide/default-vpc-components.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi tạo default VPC, AWS làm những việc sau để thiết lập nó cho bạn:

- Tạo một VPC với IPv4 CIDR block kích thước `/16` (`172.31.0.0/16`). Block này cung cấp tối đa 65,536 địa chỉ private IPv4.
- Tạo một default subnet kích thước `/20` trong mỗi Availability Zone. Mỗi subnet có tối đa 4,096 địa chỉ, trong đó một vài địa chỉ dành riêng cho AWS dùng.
- Tạo một [internet gateway](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md) và kết nối nó với default VPC.
- Thêm một route vào main route table, trỏ toàn bộ traffic (`0.0.0.0/0`) tới internet gateway.
- Tạo một default security group và liên kết nó với default VPC.
- Tạo một default network access control list (ACL) và liên kết nó với default VPC.
- Liên kết default DHCP options set của tài khoản AWS với default VPC.

> **Lưu ý**
>
> Amazon tạo các tài nguyên trên thay cho bạn. IAM policy không áp dụng cho các hành động này vì bạn không phải là người thực hiện. Ví dụ, nếu bạn có một IAM policy từ chối quyền gọi CreateInternetGateway, rồi bạn gọi CreateDefaultVpc, thì internet gateway trong default VPC vẫn được tạo. Để ngăn Amazon tạo internet gateway, bạn phải từ chối cả CreateDefaultVpc và CreateInternetGateway.

Để chặn toàn bộ traffic đến và đi từ các internet gateway trong tài khoản, xem [Block public access to VPCs and subnets](../09%20-%20Security/09-09-00-security-vpc-bpa.md).

Hình sau minh họa các thành phần chính mà AWS thiết lập cho một default VPC.

![AWS tạo một default VPC trong mỗi Region, với một default subnet trong mỗi Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/default-vpc.png)

Bảng sau cho thấy các route trong main route table của default VPC.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | local |
| 0.0.0.0/0 | *internet\_gateway\_id* |

Bạn có thể dùng default VPC như bất kỳ VPC nào khác:

- Thêm các nondefault subnet.
- Sửa main route table.
- Thêm route table.
- Liên kết thêm security group.
- Cập nhật quy tắc của default security group.
- Thêm kết nối AWS Site-to-Site VPN.
- Thêm IPv4 CIDR block.
- Truy cập các VPC ở Region khác bằng Direct Connect gateway. Để biết về các tùy chọn Direct Connect gateway, xem [Direct Connect gateways](https://docs.aws.amazon.com/directconnect/latest/UserGuide/direct-connect-gateways-intro.html) trong *AWS Direct Connect User Guide*.

Bạn có thể dùng default subnet như bất kỳ subnet nào khác; thêm route table tùy chỉnh và đặt network ACL. Bạn cũng có thể chỉ định một default subnet cụ thể khi khởi chạy EC2 instance.

Bạn có thể tùy chọn liên kết một IPv6 CIDR block với default VPC.

**💡 Giải thích thêm**

- Hai route trong bảng: traffic có đích trong `172.31.0.0/16` thì đi **nội bộ**; mọi traffic còn lại (`0.0.0.0/0`) thì ra **internet gateway**.
