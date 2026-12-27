# Troubleshoot networking issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot networking issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-networking.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [VPC: Function mất truy cập internet hoặc bị timeout](#1-vpc-function-mất-truy-cập-internet-hoặc-bị-timeout)
2. [VPC: Kết nối TCP hoặc UDP thỉnh thoảng thất bại](#2-vpc-kết-nối-tcp-hoặc-udp-thỉnh-thoảng-thất-bại)
3. [VPC: Function cần truy cập AWS service mà không dùng internet](#3-vpc-function-cần-truy-cập-aws-service-mà-không-dùng-internet)
4. [VPC: Đạt giới hạn elastic network interface](#4-vpc-đạt-giới-hạn-elastic-network-interface)
5. [EC2: Elastic network interface có loại "lambda"](#5-ec2-elastic-network-interface-có-loại-lambda)
6. [DNS: Không kết nối được tới host, lỗi UNKNOWNHOSTEXCEPTION](#6-dns-không-kết-nối-được-tới-host-lỗi-unknownhostexception)
7. [IPv6: Server local không lắng nghe được trên localhost](#7-ipv6-server-local-không-lắng-nghe-được-trên-localhost)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Theo mặc định, Lambda chạy function trong một virtual private cloud (VPC) nội bộ có kết nối tới các AWS service và internet. Để truy cập tài nguyên mạng local, bạn có thể [cấu hình function kết nối tới một VPC trong account của bạn](03-07-09-configuration-vpc.md). Khi dùng tính năng này, bạn quản lý quyền truy cập internet và kết nối mạng của Lambda Event Function bằng các tài nguyên Amazon Virtual Private Cloud (Amazon VPC).

Lỗi kết nối mạng có thể do vấn đề với cấu hình routing của VPC, quy tắc security group, quyền của AWS Identity and Access Management (IAM) role, hoặc network address translation (NAT), hoặc do tính sẵn có của các tài nguyên như địa chỉ IP hoặc network interface. Tùy vấn đề, bạn có thể thấy một lỗi cụ thể hoặc timeout nếu request không tới được đích.

## 1. VPC: Function mất truy cập internet hoặc bị timeout

**📘 Theo docs AWS**

**Vấn đề:** *Lambda function mất truy cập internet sau khi kết nối tới một VPC.*

**Lỗi:** *Error: connect ETIMEDOUT 176.32.98.189:443*

**Lỗi:** *Error: Task timed out after 10.00 seconds*

**Lỗi:** *ReadTimeoutError: Read timed out. (read timeout=15)*

Khi bạn kết nối một function tới một VPC, mọi request đi ra đều đi qua VPC. Để kết nối internet, cấu hình VPC gửi traffic đi ra từ subnet của function tới một NAT gateway trong một public subnet. Để biết thêm thông tin và các cấu hình VPC mẫu, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md).

Nếu một số kết nối TCP bị timeout, xem [VPC: Kết nối TCP hoặc UDP thỉnh thoảng thất bại](#2-vpc-kết-nối-tcp-hoặc-udp-thỉnh-thoảng-thất-bại) nếu subnet của bạn dùng một network access control list (NACL). Nếu không, nguyên nhân có thể là phân mảnh gói tin. Lambda function không xử lý được các request TCP đi vào bị phân mảnh, vì Lambda không hỗ trợ phân mảnh IP cho TCP hoặc ICMP.

**💡 Giải thích thêm**

Đặt function vào public subnet **không** cho nó internet, vì network interface của Lambda không có public IP. Đường đi đúng là: function trong private subnet → NAT gateway trong public subnet → internet gateway.

## 2. VPC: Kết nối TCP hoặc UDP thỉnh thoảng thất bại

**📘 Theo docs AWS**

> **Lưu ý**
>
> Vấn đề này chỉ áp dụng nếu subnet của bạn dùng một [network access control list (ACL)](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-network-acls.html#nacl-basics). Network ACL không bắt buộc để Lambda kết nối tới subnet của bạn.

**Vấn đề:** *Lambda thỉnh thoảng mất kết nối tới các VPC subnet mà bạn đã cấu hình network access control list (ACL).*

Với các Lambda function bật VPC, AWS tạo [hyperplane ENI](03-07-09-configuration-vpc.md) trong account của khách hàng, và dùng các ephemeral port từ `1024` tới `65535` để kết nối Lambda tới VPC của khách hàng. Nếu bạn dùng network ACL trong subnet đích, bạn phải cho phép dải cổng `1024` tới `65535` cho cả TCP và UDP. Không cho phép toàn bộ dải cổng này có thể gây lỗi kết nối không thường xuyên.

## 3. VPC: Function cần truy cập AWS service mà không dùng internet

**📘 Theo docs AWS**

**Vấn đề:** *Lambda function cần truy cập các AWS service mà không dùng internet.*

Để kết nối một function tới các AWS service từ một private subnet không có truy cập internet, dùng VPC endpoint.

## 4. VPC: Đạt giới hạn elastic network interface

**📘 Theo docs AWS**

**Lỗi:** *ENILimitReachedException: The elastic network interface limit was reached for the function's VPC.*

Khi bạn kết nối một Lambda function tới một VPC, Lambda tạo một elastic network interface cho mỗi tổ hợp subnet và security group gắn với function. Service quota mặc định là 3.000 network interface mỗi VPC. Để yêu cầu tăng quota, dùng [Service Quotas console](https://console.aws.amazon.com/servicequotas/home/services/lambda/quotas/L-9FEE3D26).

**💡 Giải thích thêm**

Các function dùng cùng tổ hợp subnet và security group sẽ dùng chung network interface. Vì vậy, dùng lại cùng một bộ security group cho nhiều function giúp tránh chạm giới hạn này.

## 5. EC2: Elastic network interface có loại "lambda"

**📘 Theo docs AWS**

**Mã lỗi:** *Client.OperationNotPermitted*

**Thông báo lỗi:** *The security group can not be modified for this type of interface*

Bạn nhận lỗi này nếu cố sửa một elastic network interface (ENI) do Lambda quản lý. `ModifyNetworkInterfaceAttribute` không nằm trong Lambda API cho các thao tác cập nhật trên elastic network interface do Lambda tạo.

**💡 Giải thích thêm**

Muốn đổi security group, hãy sửa cấu hình VPC của chính function, không sửa network interface.

## 6. DNS: Không kết nối được tới host, lỗi UNKNOWNHOSTEXCEPTION

**📘 Theo docs AWS**

**Thông báo lỗi:** *UNKNOWNHOSTEXCEPTION*

Lambda function hỗ trợ tối đa 20 kết nối TCP đồng thời cho phân giải DNS. Function của bạn có thể đang dùng hết giới hạn này. Hầu hết request DNS thông thường được thực hiện qua UDP. Nếu function chỉ tạo kết nối DNS qua UDP, đây khó có thể là nguyên nhân. Lỗi này thường được ném ra do cấu hình sai hoặc hạ tầng suy giảm, nên trước khi xem xét sâu traffic DNS, hãy xác nhận hạ tầng DNS được cấu hình đúng và hoạt động tốt, và Lambda function đang trỏ tới một host có trong DNS.

Nếu bạn chẩn đoán vấn đề liên quan tới số kết nối TCP tối đa, lưu ý rằng bạn không thể yêu cầu tăng giới hạn này. Nếu Lambda function chuyển sang DNS qua TCP do payload DNS lớn, hãy xác nhận giải pháp của bạn đang dùng các thư viện hỗ trợ EDNS. Để biết thêm về EDNS, xem [tiêu chuẩn RFC 6891](https://datatracker.ietf.org/doc/html/rfc6891). Nếu payload DNS liên tục vượt kích thước tối đa của EDNS, giải pháp của bạn vẫn có thể dùng hết giới hạn DNS qua TCP.

**💡 Giải thích thêm**

Trong Java, đây là `java.net.UnknownHostException`. Nguyên nhân thường gặp nhất là gõ sai hostname, hoặc hostname nội bộ chỉ phân giải được bên trong VPC mà function chưa được kết nối vào.

## 7. IPv6: Server local không lắng nghe được trên localhost

**📘 Theo docs AWS**

**Vấn đề:** *Một server local trong Lambda function không khởi động được khi nó lắng nghe trên localhost.*

**Lỗi:** *EADDRNOTAVAIL: Cannot assign requested address*

Tên `localhost` có thể phân giải thành cả `127.0.0.1` (IPv4) và `::1` (IPv6). Với các Lambda function không dùng mạng IPv6, loopback interface trong execution environment không có địa chỉ IPv6, nên việc cố lắng nghe trên `::1` thất bại với `EADDRNOTAVAIL`. Một số language runtime và thư viện dừng ở lỗi này thay vì thử địa chỉ tiếp theo, nên server không khởi động được.

Để tránh lỗi này, cấu hình server lắng nghe trên `127.0.0.1` thay vì `localhost`. Cách này hoạt động trong mọi runtime và container image.

**💡 Giải thích thêm**

Trong Java, ghi rõ địa chỉ khi tạo server: `new InetSocketAddress("127.0.0.1", 8080)`.
