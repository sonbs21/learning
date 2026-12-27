# NAT gateway basics

> Nguồn: **Amazon VPC User Guide — NAT gateway basics**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-basics.html>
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

Mỗi NAT gateway được tạo trong một Availability Zone cụ thể và được triển khai có dự phòng trong zone đó. Có quota về số NAT gateway bạn có thể tạo trong mỗi Availability Zone. Để biết thêm thông tin, xem [Gateways](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-gateways).

Nếu bạn có tài nguyên ở nhiều Availability Zone dùng chung một NAT gateway, và Availability Zone của NAT gateway ngừng hoạt động, các tài nguyên ở những Availability Zone khác mất truy cập internet. Để tăng khả năng chịu lỗi, hãy tạo một NAT gateway trong mỗi Availability Zone, và cấu hình định tuyến để tài nguyên dùng NAT gateway trong cùng Availability Zone.

Các đặc điểm và quy tắc sau áp dụng cho NAT gateway:

- NAT gateway hỗ trợ các giao thức sau: TCP, UDP và ICMP.
- NAT gateway hỗ trợ traffic IPv4 hoặc IPv6. Với traffic IPv6, NAT gateway thực hiện NAT64. Khi dùng cùng DNS64 (có trên Route 53 resolver), các workload IPv6 trong một subnet của Amazon VPC có thể giao tiếp với tài nguyên IPv4. Các dịch vụ IPv4 này có thể nằm trong cùng VPC (ở subnet riêng) hoặc VPC khác, trong môi trường on-premises hoặc trên internet.
- NAT gateway hỗ trợ băng thông 5 Gbps và tự động scale lên tới 100 Gbps. Nếu cần nhiều băng thông hơn, bạn có thể chia tài nguyên vào nhiều subnet và tạo một NAT gateway trong mỗi subnet.
- NAT gateway có thể xử lý một triệu gói tin mỗi giây và tự động scale lên tới 10 triệu gói tin mỗi giây. Vượt quá giới hạn này, NAT gateway sẽ loại bỏ gói tin. Để tránh mất gói tin, chia tài nguyên vào nhiều subnet và tạo một NAT gateway riêng cho mỗi subnet.
- Mỗi địa chỉ IPv4 hỗ trợ tối đa 55,000 kết nối đồng thời tới mỗi đích duy nhất. Một đích duy nhất được xác định bằng tổ hợp duy nhất của địa chỉ IP đích, cổng đích và giao thức (TCP/UDP/ICMP). Bạn có thể tăng giới hạn này bằng cách liên kết tối đa 8 địa chỉ IPv4 với NAT gateway (1 địa chỉ IPv4 chính và 7 địa chỉ IPv4 phụ). Theo mặc định, bạn chỉ được liên kết 2 địa chỉ Elastic IP với public NAT gateway. Bạn có thể tăng giới hạn này bằng cách yêu cầu điều chỉnh quota. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).
- Khi tạo NAT gateway, bạn có thể chọn địa chỉ private IPv4 chính để gán cho nó. Nếu không, AWS chọn giúp bạn một địa chỉ từ dải địa chỉ IPv4 của subnet. Bạn không thể đổi hoặc gỡ địa chỉ private IPv4 chính. Bạn có thể thêm các địa chỉ private IPv4 phụ khi cần.
- Bạn không thể liên kết security group với NAT gateway. Bạn có thể liên kết security group với các instance để kiểm soát inbound và outbound traffic.
- AWS tạo một requester-managed network interface cho NAT gateway của bạn. Bạn có thể xem network interface này bằng Amazon EC2 console. Tìm ID của NAT gateway trong phần mô tả. Bạn có thể thêm tag vào network interface, nhưng không thể sửa các thuộc tính khác của nó.
- Bạn có thể dùng network ACL để kiểm soát traffic tới và từ subnet của NAT gateway. NAT gateway dùng các cổng 1024–65535. Để biết thêm thông tin, xem [Network ACLs](../09%20-%20Security/09-06-00-vpc-network-acls.md).
- Bạn không thể định tuyến traffic tới NAT gateway qua VPC peering connection. Tuy nhiên, traffic từ NAT gateway qua VPC peering tới các đích trong VPC peering hỗ trợ hành vi "Return to Sender" - traffic trả về tự động được định tuyến ngược lại NAT gateway ban đầu kể cả khi VPC đích không cấu hình route trả về. Hành vi này riêng của NAT gateway và không áp dụng cho EC2 instance thông thường. Để ngăn điều này, dùng NACL để chặn traffic trả về.

  Không được hỗ trợ:

  ```
  Client → Peering → NAT → Internet
  ```

  Được hỗ trợ:

  ```
  Client → NAT → Peering → Destination
  ```

- Bạn không thể định tuyến traffic tới NAT gateway từ Site-to-Site VPN hoặc Direct Connect bằng virtual private gateway. Bạn có thể định tuyến traffic tới NAT gateway từ Site-to-Site VPN hoặc Direct Connect nếu dùng transit gateway thay cho virtual private gateway.
- NAT gateway hỗ trợ traffic có maximum transmission unit (MTU) là 8500, nhưng cần lưu ý:
  - MTU của một kết nối mạng là kích thước, tính bằng byte, của gói tin lớn nhất được phép truyền qua kết nối. MTU của kết nối càng lớn thì càng truyền được nhiều dữ liệu trong một gói tin.
  - Các gói tin lớn hơn 8500 byte tới NAT gateway bị loại bỏ (hoặc bị phân mảnh, nếu áp dụng được).
  - Để tránh nguy cơ mất gói tin khi giao tiếp với tài nguyên qua internet bằng public NAT gateway, thiết lập MTU của EC2 instance không nên vượt quá 1500 byte. Để biết thêm về cách kiểm tra và đặt MTU trên instance, xem [Network MTU for your EC2 instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html#set_mtu) trong *Amazon EC2 User Guide*.
  - NAT gateway hỗ trợ Path MTU Discovery (PMTUD) qua các gói ICMPv4 `FRAG_NEEDED` và các gói ICMPv6 Packet Too Big (PTB).
  - NAT gateway thực thi Maximum Segment Size (MSS) clamping cho mọi gói tin. Để biết thêm thông tin, xem [RFC879](https://datatracker.ietf.org/doc/html/rfc879).

**💡 Giải thích thêm**

- Giới hạn 55,000 là **theo từng đích**, không phải tổng số kết nối của NAT gateway. Hay chạm giới hạn này nhất khi rất nhiều instance cùng gọi tới **một** địa chỉ và cổng.
