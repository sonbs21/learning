# Custom network ACLs for your VPC

> Nguồn: **Amazon VPC User Guide — Custom network ACLs for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/custom-network-acl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ephemeral port](#1-ephemeral-port)
2. [Custom network ACL và các dịch vụ AWS khác](#2-custom-network-acl-và-các-dịch-vụ-aws-khác)
3. [Xử lý sự cố về khả năng kết nối](#3-xử-lý-sự-cố-về-khả-năng-kết-nối)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo custom network ACL và liên kết nó với một subnet để cho phép hoặc từ chối inbound hoặc outbound traffic cụ thể ở mức subnet. Để biết thêm thông tin, xem [Create a network ACL for your VPC](09-06-05-create-network-acl.md).

Mỗi network ACL có một quy tắc inbound mặc định và một quy tắc outbound mặc định có rule number là dấu sao (\*). Các quy tắc này đảm bảo nếu một gói tin không khớp quy tắc nào khác, nó bị từ chối.

Bạn có thể sửa network ACL bằng cách thêm hoặc gỡ quy tắc. Bạn không thể xóa quy tắc có rule number là dấu sao.

Với mỗi quy tắc bạn thêm, phải có một quy tắc inbound hoặc outbound cho phép response traffic. Để biết thêm về cách chọn dải ephemeral port phù hợp, xem [Ephemeral port](#nacl-ephemeral-ports).

**Quy tắc inbound ví dụ**

Bảng sau cho thấy các quy tắc inbound ví dụ của một network ACL. Các quy tắc cho IPv6 chỉ được thêm nếu VPC có IPv6 CIDR block liên kết. IPv4 traffic và IPv6 traffic được đánh giá riêng. Do đó, không quy tắc nào cho IPv4 traffic áp dụng cho IPv6 traffic. Bạn có thể thêm quy tắc IPv6 cạnh quy tắc IPv4 tương ứng, hoặc thêm các quy tắc IPv6 sau quy tắc IPv4 cuối cùng.

Khi một gói tin tới subnet, AWS đánh giá nó theo các quy tắc inbound của network ACL liên kết với subnet, bắt đầu từ quy tắc có số nhỏ nhất. Ví dụ, giả sử có IPv4 traffic tới cổng HTTPS (443). Gói tin không khớp quy tắc 100 hoặc 105. Nó khớp quy tắc 110, quy tắc này cho phép traffic vào subnet. Nếu gói tin có đích là cổng 139 (NetBIOS), nó sẽ không khớp quy tắc có số nào, nên quy tắc \* cho IPv4 traffic cuối cùng từ chối gói tin.

| Rule \# | Type | Protocol | Dải cổng | Nguồn | Allow/Deny | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- |
| 100 | HTTP | TCP | 80 | 0.0.0.0/0 | ALLOW | Cho phép inbound HTTP traffic từ mọi địa chỉ IPv4. |
| 105 | HTTP | TCP | 80 | ::/0 | ALLOW | Cho phép inbound HTTP traffic từ mọi địa chỉ IPv6. |
| 110 | HTTPS | TCP | 443 | 0.0.0.0/0 | ALLOW | Cho phép inbound HTTPS traffic từ mọi địa chỉ IPv4. |
| 115 | HTTPS | TCP | 443 | ::/0 | ALLOW | Cho phép inbound HTTPS traffic từ mọi địa chỉ IPv6. |
| 120 | SSH | TCP | 22 | *192.0.2.0/24* | ALLOW | Cho phép inbound SSH traffic từ dải địa chỉ public IPv4 của mạng nhà bạn (qua internet gateway). |
| 140 | Custom TCP | TCP | *32768-65535* | 0.0.0.0/0 | ALLOW | Cho phép inbound IPv4 traffic trả về từ internet (cho các request bắt nguồn từ subnet). |
| 145 | Custom TCP | TCP | *32768-65535* | ::/0 | ALLOW | Cho phép inbound IPv6 traffic trả về từ internet (cho các request bắt nguồn từ subnet). |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY | Từ chối mọi inbound IPv4 traffic chưa được một quy tắc trước đó xử lý (không sửa được). |
| \* | All traffic | Tất cả | Tất cả | ::/0 | DENY | Từ chối mọi inbound IPv6 traffic chưa được một quy tắc trước đó xử lý (không sửa được). |

**Quy tắc outbound ví dụ**

Bảng sau cho thấy các quy tắc outbound ví dụ của một custom network ACL. Các quy tắc cho IPv6 chỉ được thêm nếu VPC có IPv6 CIDR block liên kết. IPv4 traffic và IPv6 traffic được đánh giá riêng. Do đó, không quy tắc nào cho IPv4 traffic áp dụng cho IPv6 traffic. Bạn có thể thêm quy tắc IPv6 cạnh quy tắc IPv4 tương ứng, hoặc thêm các quy tắc IPv6 sau quy tắc IPv4 cuối cùng.

| Rule \# | Type | Protocol | Dải cổng | Đích | Allow/Deny | Ghi chú |
| --- | --- | --- | --- | --- | --- | --- |
| 100 | HTTP | TCP | 80 | 0.0.0.0/0 | ALLOW | Cho phép outbound IPv4 HTTP traffic từ subnet ra internet. |
| 105 | HTTP | TCP | 80 | ::/0 | ALLOW | Cho phép outbound IPv6 HTTP traffic từ subnet ra internet. |
| 110 | HTTPS | TCP | 443 | 0.0.0.0/0 | ALLOW | Cho phép outbound IPv4 HTTPS traffic từ subnet ra internet. |
| 115 | HTTPS | TCP | 443 | ::/0 | ALLOW | Cho phép outbound IPv6 HTTPS traffic từ subnet ra internet. |
| 120 | Custom TCP | TCP | *1024-65535* | *192.0.2.0/24* | ALLOW | Cho phép phản hồi outbound cho SSH traffic từ mạng nhà bạn. |
| 140 | Custom TCP | TCP | *32768-65535* | 0.0.0.0/0 | ALLOW | Cho phép phản hồi outbound IPv4 tới các client trên internet (ví dụ, phục vụ trang web). |
| 145 | Custom TCP | TCP | *32768-65535* | ::/0 | ALLOW | Cho phép phản hồi outbound IPv6 tới các client trên internet (ví dụ, phục vụ trang web). |
| \* | All traffic | Tất cả | Tất cả | 0.0.0.0/0 | DENY | Từ chối mọi outbound IPv4 traffic chưa được một quy tắc trước đó xử lý. |
| \* | All traffic | Tất cả | Tất cả | ::/0 | DENY | Từ chối mọi outbound IPv6 traffic chưa được một quy tắc trước đó xử lý. |

---

<a id="nacl-ephemeral-ports"></a>

## 1. Ephemeral port

**📘 Theo docs AWS**

Network ACL ví dụ ở phần trên dùng dải ephemeral port 32768-65535. Tuy nhiên, bạn có thể muốn dùng dải khác cho network ACL tùy loại client bạn đang dùng hoặc đang giao tiếp.

Client khởi tạo request chọn dải ephemeral port. Dải này khác nhau tùy hệ điều hành của client.

- Nhiều Linux kernel (gồm cả Amazon Linux kernel) dùng các cổng 32768-61000.
- Các request bắt nguồn từ Elastic Load Balancing dùng các cổng 1024-65535.
- Hệ điều hành Windows tới Windows Server 2003 dùng các cổng 1025-5000.
- Windows Server 2008 và các phiên bản sau dùng các cổng 49152-65535.
- NAT gateway dùng các cổng 1024-65535.
- AWS Lambda function dùng các cổng 1024-65535.

Ví dụ, nếu một request tới web server trong VPC từ một Windows 10 client trên internet, network ACL phải có một quy tắc outbound cho phép traffic tới các cổng 49152-65535.

Nếu một instance trong VPC là client khởi tạo request, network ACL phải có một quy tắc inbound cho phép traffic tới các ephemeral port riêng của hệ điều hành trên instance.

Trong thực tế, để bao gồm các loại client khác nhau có thể khởi tạo traffic tới các instance public trong VPC, bạn có thể mở các ephemeral port 1024-65535. Tuy nhiên, bạn cũng có thể thêm quy tắc vào ACL để từ chối traffic trên các cổng độc hại trong dải đó. Đảm bảo bạn đặt các quy tắc deny trước trong bảng so với các quy tắc allow mở dải ephemeral port rộng.

**💡 Giải thích thêm**

- **Ephemeral port** = cổng tạm phía client. Client gọi tới `server:443` từ, ví dụ, cổng `50000`; phản hồi của server đi ngược về cổng `50000` đó. Vì network ACL stateless, bạn phải mở sẵn dải cổng này cho chiều trả về.

---

<a id="nacl-other-services"></a>

## 2. Custom network ACL và các dịch vụ AWS khác

**📘 Theo docs AWS**

Nếu tạo custom network ACL, hãy lưu ý nó có thể ảnh hưởng thế nào tới các tài nguyên bạn tạo bằng dịch vụ AWS khác.

Với Elastic Load Balancing, nếu subnet của các backend instance có một network ACL mà bạn đã thêm quy tắc *deny* cho mọi traffic có nguồn là `0.0.0.0/0` hoặc CIDR của subnet, load balancer không thể thực hiện health check trên các instance.

Để biết thêm về các quy tắc network ACL khuyến nghị cho load balancer và backend instance, xem các mục sau:

- [Network ACLs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-troubleshooting.html)
- [Network ACLs for your Network Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/target-group-register-targets.html#network-acls)
- [Network ACLs for your Classic Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/elb-vpc-network-acls.html)

---

<a id="network-acl-rules-troubleshoot"></a>

## 3. Xử lý sự cố về khả năng kết nối

**📘 Theo docs AWS**

Reachability Analyzer là một công cụ phân tích cấu hình tĩnh. Dùng Reachability Analyzer để phân tích và gỡ lỗi khả năng kết nối mạng giữa hai tài nguyên trong VPC. Reachability Analyzer cho ra chi tiết từng chặng (hop-by-hop) của đường đi ảo giữa các tài nguyên này khi chúng kết nối được với nhau, và xác định thành phần gây chặn trong trường hợp ngược lại. Ví dụ, nó có thể xác định các quy tắc network ACL bị thiếu hoặc cấu hình sai.

Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).
