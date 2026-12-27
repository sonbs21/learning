# Access network segments through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access network segments through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-cidr-ranges.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Đóng gói GENEVE](#2-đóng-gói-geneve)
3. [DNS hostname](#3-dns-hostname)
4. [Phân giải DNS](#4-phân-giải-dns)
5. [Private DNS](#5-private-dns)
6. [Subnet và Availability Zone](#6-subnet-và-availability-zone)
7. [IP address type](#7-ip-address-type)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập riêng tư một phân đoạn mạng (network segment) ở VPC khác bằng tunnel VPC endpoint (tunnel endpoint). Tunnel endpoint cho phép bạn truy cập riêng tư và an toàn các tài nguyên nằm trong một tập CIDR range ở mạng khác. Một CIDR range đại diện cho một phân đoạn mạng, nên ứng dụng của consumer có thể tới bất kỳ tài nguyên nào trong phân đoạn đó mà provider không phải liệt kê từng tài nguyên. Điều này hữu ích khi các tài nguyên tồn tại ngắn hạn (ephemeral) hoặc không biết trước. Tunnel endpoint yêu cầu bạn tạo đường hầm vào VPC khác bằng cách đóng gói GENEVE.

**Giá**

Khi truy cập một phân đoạn mạng bằng tunnel endpoint, bạn bị tính phí cho mỗi giờ tunnel endpoint được provision. Bạn cũng bị tính phí theo mỗi GB dữ liệu được xử lý khi truy cập phân đoạn mạng. Để biết thêm thông tin, xem [AWS PrivateLink pricing](https://aws.amazon.com/privatelink/pricing/). Khi bạn share phân đoạn mạng của mình bằng resource configuration và resource gateway, bạn bị tính phí theo mỗi GB dữ liệu được resource gateway xử lý. Để biết thêm thông tin, xem [Amazon VPC Lattice pricing](https://aws.amazon.com/vpc/lattice/pricing/).

**Các chủ đề**

- [Create a tunnel endpoint](08-01-use-cidr-endpoint.md)

---

<a id="cidr-endpoint-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể truy cập các phân đoạn mạng trong tài khoản của mình hoặc những phân đoạn được share với bạn từ tài khoản khác. Để truy cập một phân đoạn mạng, trước hết bạn tạo một tunnel endpoint, thứ thiết lập kết nối giữa VPC của bạn và một resource gateway trong VPC mà phân đoạn mạng được share từ đó. Sau đó bạn đóng gói lưu lượng ứng dụng bằng GENEVE và gửi nó tới tunnel endpoint. Endpoint gỡ GENEVE header và gửi packet bên trong tới đích của nó ở VPC kia. Khi làm vậy, nó kiểm tra xem đích có nằm trong phân đoạn mạng đã được share với bạn từ VPC kia hay không. Nếu đích nằm ngoài, endpoint không cho phép truy cập.

<a id="cidr-endpoint-considerations"></a>

### 1.1. Các lưu ý

- Các subnet của tunnel endpoint phải nằm ở những Availability Zone trùng với Availability Zone của các subnet chứa resource gateway.
- Kết nối mạng chỉ có thể được khởi tạo từ VPC có tunnel endpoint, không phải từ VPC share các phân đoạn mạng. VPC của phân đoạn mạng không thể khởi tạo kết nối mạng vào endpoint VPC.

**💡 Giải thích thêm**

- **Đóng gói (encapsulate)**: đặt nguyên một packet vào trong một packet khác. Packet **ngoài** đi tới tunnel endpoint; packet **trong** mang địa chỉ đích thật ở VPC kia.

---

<a id="cidr-endpoint-geneve"></a>

## 2. Đóng gói GENEVE

**📘 Theo docs AWS**

Lưu lượng ứng dụng phải được đóng gói bằng GENEVE. Lưu lượng GENEVE phải dùng UDP và port 6081 trên tunnel endpoint. VNI phải được đặt là `0`. Packet bên trong phải là một IP packet layer 3. Trong packet bên trong, UDP chỉ được hỗ trợ cho DNS query. Lưu lượng ứng dụng thông thường trong packet bên trong phải là TCP.

**💡 Giải thích thêm**

| | Packet ngoài | Packet trong |
| --- | --- | --- |
| Giao thức | UDP, port 6081 | TCP cho ứng dụng; UDP chỉ cho DNS query |
| Đích | Tunnel endpoint | Tài nguyên trong phân đoạn mạng |

---

<a id="cidr-endpoint-dns"></a>

## 3. DNS hostname

**📘 Theo docs AWS**

Tunnel endpoint có một tên DNS Regional. Tên này phân giải thành các IP trong những subnet mà tunnel endpoint được tạo. Các IP này nên là đích của lưu lượng đã đóng gói GENEVE, không phải của lưu lượng ứng dụng. Private DNS name không được hỗ trợ cho tunnel endpoint.

---

<a id="cidr-endpoint-dns-resolution"></a>

## 4. Phân giải DNS

**📘 Theo docs AWS**

Tunnel endpoint cho phép bạn phân giải DNS trong ngữ cảnh của VPC đang share phân đoạn mạng. Bạn có thể phân giải một domain qua tunnel endpoint bằng DNS resolver của VPC ở xa. Để làm vậy, bạn dùng `169.254.168.253` làm name server. Bạn đặt nó làm đích của DNS query trong packet bên trong, rồi đóng gói bằng GENEVE như làm với lưu lượng ứng dụng. Việc phân giải DNS diễn ra giống như với một client trong VPC ở xa. Nó dựa trên DHCP option set được cấu hình của VPC ở xa. Nó tuân theo các Route 53 private hosted zone hoặc custom resolver được cấu hình trong VPC ở xa.

DNS query gửi tới `169.254.168.253` chịu các ràng buộc phân giải DNS `IN_VPC` của resource gateway. Để biết thêm về các cờ phân giải DNS, xem [Resource Config DNS Resolution](../11%20-%20Resource%20gateway/11-00-resource-gateway.md#resource-config-dns-resolution).

---

<a id="cidr-endpoint-private-dns"></a>

## 5. Private DNS

**📘 Theo docs AWS**

Private DNS name không được hỗ trợ cho tunnel endpoint.

---

<a id="cidr-endpoint-subnets-zones"></a>

## 6. Subnet và Availability Zone

**📘 Theo docs AWS**

Bạn có thể cấu hình tunnel endpoint với một subnet cho mỗi Availability Zone. Các elastic network interface được tạo cho endpoint trong những subnet đó. Mỗi ENI được gán một địa chỉ IP từ subnet của nó, dựa trên IP address type của endpoint. Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị cấu hình ít nhất hai Availability Zone cho mỗi endpoint. Các subnet của endpoint phải nằm ở những Availability Zone trùng với Availability Zone của các subnet chứa resource gateway.

---

<a id="cidr-endpoint-ip-address-type"></a>

## 7. IP address type

**📘 Theo docs AWS**

Packet ngoài và packet trong có thể có loại IP khác nhau. Các tổ hợp sau được hỗ trợ: IPv4 trên IPv4, IPv6 trên IPv4, IPv4 trên IPv6 và IPv6 trên IPv6.

Loại IP của tunnel endpoint quyết định loại IP của GENEVE packet bên ngoài. Loại IP của VPC ở xa quyết định loại IP của packet bên trong. Một phân đoạn mạng được share có thể có cả dải IPv4 và IPv6.

Tunnel endpoint hỗ trợ địa chỉ IPv4, IPv6 hoặc dualstack. IP address type của tunnel endpoint phải tương thích với các subnet của tunnel endpoint, như mô tả sau:

- IPv4 – Gán địa chỉ IPv4 cho tunnel endpoint. Chỉ được hỗ trợ nếu mọi subnet của endpoint đều có dải IPv4.
- IPv6 – Gán địa chỉ IPv6 cho tunnel endpoint. Chỉ được hỗ trợ nếu mọi subnet của endpoint đều có dải IPv6.
- Dualstack – Gán cả địa chỉ IPv4 và IPv6 cho tunnel endpoint. Chỉ được hỗ trợ nếu mọi subnet của endpoint đều có cả dải IPv4 và IPv6.

Địa chỉ IPv6 của endpoint không truy cập được từ internet. `denyAllIgwTraffic` được bật trên các network interface của nó.
