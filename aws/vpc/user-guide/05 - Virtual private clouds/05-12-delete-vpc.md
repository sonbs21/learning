# Delete your VPC

> Nguồn: **Amazon VPC User Guide — Delete your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/delete-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa VPC bằng console](#1-xóa-vpc-bằng-console)
2. [Xóa VPC bằng dòng lệnh](#2-xóa-vpc-bằng-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi không còn dùng một VPC, bạn có thể xóa nó.

**Yêu cầu**

Trước khi xóa được một VPC, bạn phải terminate hoặc xóa mọi tài nguyên đã tạo ra [requester-managed network interface](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/requester-managed-eni.html) trong VPC. Ví dụ, bạn phải terminate các EC2 instance và xóa các load balancer, NAT gateway, transit gateway VPC attachment và interface VPC endpoint.

> **Lưu ý**
>
> Nếu bạn đã tạo [flow log](../08%20-%20Monitoring/08-01-00-flow-logs.md) cho VPC đang xóa, lưu ý rằng flow log của các VPC đã xóa cuối cùng sẽ tự động được gỡ bỏ.

---

<a id="delete-vpc-console"></a>

## 1. Xóa VPC bằng console

**📘 Theo docs AWS**

Nếu bạn xóa VPC bằng Amazon VPC console, AWS cũng xóa giúp bạn các thành phần VPC sau:

- DHCP option
- Egress-only internet gateway
- Gateway endpoint
- Internet gateway
- Network ACL
- Route table
- Security group
- Subnet

**Xóa VPC bằng console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Terminate mọi instance trong VPC. Để biết thêm thông tin, xem [Terminate Your Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*.
1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn VPC cần xóa rồi chọn **Actions**, **Delete VPC**.
1. Nếu có những tài nguyên bạn phải xóa hoặc terminate trước khi xóa được VPC, AWS hiển thị chúng. Xóa hoặc terminate các tài nguyên này rồi thử lại. Nếu không, AWS hiển thị các tài nguyên sẽ bị xóa cùng với VPC. Xem lại danh sách rồi sang bước tiếp theo.
1. (Tùy chọn) Nếu có kết nối Site-to-Site VPN, bạn có thể chọn tùy chọn xóa nó. Nếu định dùng customer gateway với một VPC khác, AWS khuyến nghị giữ lại kết nối Site-to-Site VPN và các gateway. Nếu không, bạn phải cấu hình lại customer gateway device sau khi tạo kết nối Site-to-Site VPN mới.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

---

<a id="delete-vpc-cli"></a>

## 2. Xóa VPC bằng dòng lệnh

**📘 Theo docs AWS**

Trước khi xóa được VPC bằng dòng lệnh, bạn phải terminate hoặc xóa mọi tài nguyên đã tạo ra requester-managed network interface trong VPC. Bạn cũng phải xóa hoặc tháo mọi tài nguyên VPC bạn đã tạo, chẳng hạn subnet, security group, network ACL, route table, internet gateway và egress-only internet gateway. Bạn không cần xóa default security group, default route table hay default network ACL.

Quy trình sau minh họa các lệnh dùng để xóa những tài nguyên VPC thường gặp rồi xóa VPC. Bạn phải dùng các lệnh theo đúng thứ tự này. Nếu đã tạo thêm tài nguyên VPC khác, bạn cũng cần dùng lệnh xóa tương ứng của chúng trước khi xóa được VPC.

**Xóa VPC bằng AWS CLI**

1. Xóa security group bằng lệnh [delete-security-group](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-security-group.html).

   ```
   aws ec2 delete-security-group --group-id sg-id
   ```

1. Xóa từng network ACL bằng lệnh [delete-network-acl](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-network-acl.html).

   ```
   aws ec2 delete-network-acl --network-acl-id acl-id
   ```

1. Xóa từng subnet bằng lệnh [delete-subnet](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-subnet.html).

   ```
   aws ec2 delete-subnet --subnet-id subnet-id
   ```

1. Xóa từng route table tùy chỉnh bằng lệnh [delete-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-route-table.html).

   ```
   aws ec2 delete-route-table --route-table-id rtb-id
   ```

1. Tháo internet gateway khỏi VPC bằng lệnh [detach-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/detach-internet-gateway.html).

   ```
   aws ec2 detach-internet-gateway --internet-gateway-id igw-id --vpc-id vpc-id
   ```

1. Xóa internet gateway bằng lệnh [delete-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-internet-gateway.html).

   ```
   aws ec2 delete-internet-gateway --internet-gateway-id igw-id
   ```

1. [VPC dual stack] Xóa egress-only internet gateway bằng lệnh [delete-egress-only-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-egress-only-internet-gateway.html).

   ```
   aws ec2 delete-egress-only-internet-gateway --egress-only-internet-gateway-id eigw-id
   ```

1. Xóa VPC bằng lệnh [delete-vpc](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc.html).

   ```
   aws ec2 delete-vpc --vpc-id vpc-id
   ```

**💡 Giải thích thêm**

- **Console** tự dọn giúp phần lớn thành phần VPC. **CLI** thì không: bạn phải tự xóa từng thứ, và internet gateway phải **tháo** (detach) trước rồi mới xóa được.
