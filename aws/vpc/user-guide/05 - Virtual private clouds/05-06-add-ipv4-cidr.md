# Add or remove a CIDR block from your VPC

> Nguồn: **Amazon VPC User Guide — Add or remove a CIDR block from your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/add-ipv4-cidr.html>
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

Phần này mô tả cách thêm hoặc gỡ các CIDR block IPv4 và IPv6 của một VPC.

> **Quan trọng**
>
> - Theo mặc định, VPC có thể có tối đa năm IPv4 CIDR block và năm IPv6 CIDR block, nhưng giới hạn này điều chỉnh được. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md). Để biết về các hạn chế với CIDR block của VPC, xem [VPC CIDR blocks](../04%20-%20IP%20addressing/04-01-vpc-cidr-blocks.md).
> - Nếu VPC có nhiều hơn một IPv4 CIDR block, bạn có thể gỡ một IPv4 CIDR block khỏi VPC. Bạn không thể gỡ IPv4 CIDR block chính. Bạn phải gỡ trọn một CIDR block; không thể gỡ một phần của CIDR block hay một dải gộp từ nhiều CIDR block. Trước tiên bạn phải xóa mọi subnet trong CIDR block đó.
> - Nếu không muốn hỗ trợ IPv6 trong VPC nữa, nhưng vẫn muốn tiếp tục dùng VPC để tạo và giao tiếp với các tài nguyên IPv4, bạn có thể gỡ IPv6 CIDR block.
> - Để gỡ một IPv6 CIDR block, trước tiên bạn phải bỏ gán mọi địa chỉ IPv6 đang gán cho các instance trong subnet.
> - Việc gỡ IPv6 CIDR block không tự động xóa các quy tắc security group, quy tắc network ACL hay route bạn đã cấu hình cho mạng IPv6. Bạn phải tự sửa hoặc xóa các quy tắc và route này.

**Thêm hoặc gỡ CIDR block của VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn VPC, rồi chọn **Actions**, **Edit CIDRs**.
1. Để gỡ một CIDR, chọn **Remove** bên cạnh CIDR đó.
1. Để thêm một CIDR, chọn **Add new IPv4 CIDR** hoặc **Add new IPv6 CIDR**.
1. Để thêm CIDR cho **IPv4 CIDR block**, làm một trong các việc sau:
   - Chọn **IPv4 CIDR manual input** và nhập một IPv4 CIDR block.
   - Chọn **IPAM-allocated IPv4 CIDR** và chọn một CIDR từ IPv4 IPAM pool.
   - Chọn **Save**.
1. Để thêm CIDR cho **IPv6 CIDR block**, làm như sau:
   - Chọn **IPAM-allocated IPv6 CIDR block** nếu bạn đang dùng Amazon VPC IP Address Manager và muốn cấp phát một IPv6 CIDR từ IPAM pool. Bạn có hai tùy chọn để cấp phát dải địa chỉ IP cho VPC ở mục **CIDR block**:
     - **Netmask length**: Chọn tùy chọn này để chọn độ dài netmask cho CIDR. Làm một trong các việc sau:
       - Nếu IPAM pool có độ dài netmask mặc định, bạn có thể chọn **Default to IPAM netmask length** để dùng độ dài netmask mặc định mà quản trị viên IPAM đã đặt cho pool. Để biết thêm về quy tắc cấp phát độ dài netmask mặc định (tùy chọn), xem [Create a Regional IPv6 pool](https://docs.aws.amazon.com/vpc/latest/ipam/create-ipv6-reg-pool.html) trong *Amazon VPC IPAM User Guide*.
       - Nếu IPAM pool không có độ dài netmask mặc định, chọn một độ dài netmask cụ thể hơn độ dài netmask của CIDR trong IPAM pool. Ví dụ, nếu CIDR của IPAM pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
     - **Select a CIDR**: Chọn tùy chọn này để tự nhập một địa chỉ IPv6. Bạn chỉ có thể chọn độ dài netmask cụ thể hơn độ dài netmask của CIDR trong IPAM pool. Ví dụ, nếu CIDR của IPAM pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
   - Chọn **Amazon-provided IPv6 CIDR block** để yêu cầu một IPv6 CIDR block từ pool địa chỉ IPv6 của Amazon. Với **Network Border Group**, chọn group mà từ đó AWS quảng bá địa chỉ IP. Amazon cung cấp IPv6 CIDR block kích thước cố định **/56**.
   - Chọn **IPv6 CIDR owned by me** để cấp phát một IPv6 CIDR mà bạn đã mang lên AWS. Để biết thêm thông tin, xem [Bring your own IP addresses (BYOIP) to Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html) trong *Amazon EC2 User Guide*. Bạn có hai tùy chọn để cấp phát dải địa chỉ IP cho VPC ở mục **CIDR block**:
     - **No preference**: Chọn tùy chọn này để dùng độ dài netmask **/56**.
     - **Select a CIDR**: Chọn tùy chọn này để tự nhập một địa chỉ IPv6 và chọn độ dài netmask cụ thể hơn kích thước của BYOIP CIDR. Ví dụ, nếu CIDR của BYOIP pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
     - Chọn **Select CIDR** khi xong.
1. Chọn **Close**.
1. Nếu đã thêm một CIDR block vào VPC, bạn có thể tạo subnet dùng CIDR block mới. Để biết thêm thông tin, xem [Create a subnet](../06%20-%20Subnets/06-01-create-subnets.md).

**Liên kết hoặc hủy liên kết CIDR block của VPC bằng AWS CLI**

Dùng các lệnh [associate-vpc-cidr-block](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-vpc-cidr-block.html) và [disassociate-vpc-cidr-block](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-vpc-cidr-block.html).
