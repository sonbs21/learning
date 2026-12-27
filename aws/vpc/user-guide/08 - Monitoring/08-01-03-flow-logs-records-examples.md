# Flow log record examples

> Nguồn: **Amazon VPC User Guide — Flow log record examples**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-records-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Traffic được chấp nhận và bị từ chối](#1-traffic-được-chấp-nhận-và-bị-từ-chối)
2. [Record không có dữ liệu và bị bỏ qua](#2-record-không-có-dữ-liệu-và-bị-bỏ-qua)
3. [Quy tắc security group và network ACL](#3-quy-tắc-security-group-và-network-acl)
4. [IPv6 traffic](#4-ipv6-traffic)
5. [Chuỗi TCP flag](#5-chuỗi-tcp-flag)
6. [Traffic qua zonal NAT gateway](#6-traffic-qua-zonal-nat-gateway)
7. [Traffic qua regional NAT gateway](#7-traffic-qua-regional-nat-gateway)
8. [Traffic qua transit gateway](#8-traffic-qua-transit-gateway)
9. [Tên dịch vụ, đường đi của traffic và hướng luồng](#9-tên-dịch-vụ-đường-đi-của-traffic-và-hướng-luồng)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là ví dụ về các flow log record ghi lại những luồng traffic cụ thể.

Để biết về định dạng flow log record, xem [Flow log records](08-01-02-flow-log-records.md). Để biết cách tạo flow log, xem [Work with flow logs](08-01-05-working-with-flow-logs.md).

---

<a id="flow-log-example-accepted-rejected"></a>

## 1. Traffic được chấp nhận và bị từ chối

**📘 Theo docs AWS**

Sau đây là ví dụ về các flow log record mặc định.

Trong ví dụ này, SSH traffic (cổng đích 22, giao thức TCP) từ địa chỉ IP 172.31.16.139 tới network interface có địa chỉ private IP 172.31.16.21 và ID eni-1235b8ca123456789 trong tài khoản 123456789010 được cho phép.

```
2 123456789010 eni-1235b8ca123456789 172.31.16.139 172.31.16.21 20641 22 6 20 4249 1418530010 1418530070 ACCEPT OK
```

Trong ví dụ này, RDP traffic (cổng đích 3389, giao thức TCP) tới network interface eni-1235b8ca123456789 trong tài khoản 123456789010 bị từ chối.

```
2 123456789010 eni-1235b8ca123456789 172.31.9.69 172.31.9.12 49761 3389 6 20 4249 1418530010 1418530070 REJECT OK
```

**💡 Giải thích thêm**

Đọc record đầu tiên theo thứ tự field version 2:

| Giá trị | Field |
| --- | --- |
| `2` | version |
| `123456789010` | account-id |
| `eni-1235b8ca123456789` | interface-id |
| `172.31.16.139` → `172.31.16.21` | srcaddr → dstaddr |
| `20641` → `22` | srcport → dstport |
| `6` | protocol (TCP) |
| `20`, `4249` | packets, bytes |
| `1418530010`, `1418530070` | start, end |
| `ACCEPT`, `OK` | action, log-status |

---

<a id="flow-log-example-no-data"></a>

## 2. Record không có dữ liệu và bị bỏ qua

**📘 Theo docs AWS**

Sau đây là ví dụ về các flow log record mặc định.

Trong ví dụ này, không có dữ liệu nào được ghi trong aggregation interval.

```
2 123456789010 eni-1235b8ca123456789 - - - - - - - 1431280876 1431280934 - NODATA
```

VPC Flow Logs bỏ qua record khi không ghi được dữ liệu flow log trong một aggregation interval vì vượt quá dung lượng nội bộ. Một record bị bỏ qua có thể đại diện cho nhiều luồng không được ghi của network interface trong aggregation interval.

```
2 123456789010 eni-11111111aaaaaaaaa - - - - - - - 1431280876 1431280934 - SKIPDATA
```

> **Lưu ý**
>
> Một số flow log record có thể bị bỏ qua trong aggregation interval (xem *log-status* trong [Available fields](08-01-02-flow-log-records.md#flow-logs-fields)). Điều này có thể do giới hạn dung lượng nội bộ của AWS hoặc lỗi nội bộ. Nếu bạn dùng AWS Cost Explorer để xem phí VPC flow log và một số flow log bị bỏ qua trong aggregation interval, số flow log báo trong AWS Cost Explorer sẽ cao hơn số flow log Amazon VPC đã publish.

---

<a id="flow-log-example-security-groups"></a>

## 3. Quy tắc security group và network ACL

**📘 Theo docs AWS**

Nếu bạn dùng flow log để chẩn đoán các quy tắc security group hoặc network ACL quá chặt hay quá lỏng, hãy chú ý tới tính stateful của các tài nguyên này. Security group là stateful — nghĩa là phản hồi cho traffic đã được phép cũng được phép, kể cả khi các quy tắc trong security group không cho phép nó. Ngược lại, network ACL là stateless, do đó phản hồi cho traffic đã được phép vẫn chịu các quy tắc network ACL.

Ví dụ, bạn dùng lệnh **ping** từ máy tính ở nhà (địa chỉ IP là 203.0.113.12) tới instance (địa chỉ private IP của network interface là 172.31.16.139). Quy tắc inbound của security group cho phép ICMP traffic nhưng quy tắc outbound không cho phép ICMP traffic. Vì security group là stateful, ping phản hồi từ instance được cho phép. Network ACL cho phép inbound ICMP traffic nhưng không cho phép outbound ICMP traffic. Vì network ACL là stateless, ping phản hồi bị loại bỏ và không tới được máy tính ở nhà. Trong flow log mặc định, điều này hiển thị thành hai flow log record:

- Một record ACCEPT cho ping ban đầu, được cả network ACL và security group cho phép, nên tới được instance.
- Một record REJECT cho ping phản hồi mà network ACL từ chối.

```
2 123456789010 eni-1235b8ca123456789 203.0.113.12 172.31.16.139 0 0 1 4 336 1432917027 1432917142 ACCEPT OK
```

```
2 123456789010 eni-1235b8ca123456789 172.31.16.139 203.0.113.12 0 0 1 4 336 1432917094 1432917142 REJECT OK
```

Nếu network ACL cho phép outbound ICMP traffic, flow log hiển thị hai record ACCEPT (một cho ping ban đầu và một cho ping phản hồi). Nếu security group từ chối inbound ICMP traffic, flow log hiển thị một record REJECT duy nhất, vì traffic không được phép tới instance.

**💡 Giải thích thêm**

| Flow log thấy gì | Nghĩa là |
| --- | --- |
| ACCEPT + ACCEPT | Cả hai chiều đều thông |
| ACCEPT + REJECT | Chiều vào được, chiều về bị **network ACL** chặn |
| Chỉ một REJECT | Bị chặn ngay ở chiều vào |

---

<a id="flow-log-example-ipv6"></a>

## 4. IPv6 traffic

**📘 Theo docs AWS**

Sau đây là ví dụ về một flow log record mặc định. Trong ví dụ, SSH traffic (cổng 22) từ địa chỉ IPv6 2001:db8:1234:a100:8d6e:3477:df66:f105 tới network interface eni-1235b8ca123456789 trong tài khoản 123456789010 được cho phép.

```
2 123456789010 eni-1235b8ca123456789 2001:db8:1234:a100:8d6e:3477:df66:f105 2001:db8:1234:a102:3304:8879:34cf:4071 34892 22 6 54 8855 1477913708 1477913820 ACCEPT OK
```

---

<a id="flow-log-example-tcp-flag"></a>

## 5. Chuỗi TCP flag

**📘 Theo docs AWS**

Phần này chứa các ví dụ về flow log tùy chỉnh ghi lại các field sau theo thứ tự sau.

```
version vpc-id subnet-id instance-id interface-id account-id type srcaddr dstaddr srcport dstport pkt-srcaddr pkt-dstaddr protocol bytes packets start end action tcp-flags log-status
```

Field tcp-flags trong các ví dụ của phần này là giá trị áp chót trong flow log. TCP flag giúp bạn xác định hướng của traffic, ví dụ server nào đã khởi tạo kết nối.

> **Lưu ý**
>
> Để biết thêm về tùy chọn tcp-flags và giải thích từng TCP flag, xem [Available fields](08-01-02-flow-log-records.md#flow-logs-fields).

Trong các record sau (bắt đầu lúc 7:47:55 PM và kết thúc lúc 7:48:53 PM), một client đã bắt đầu hai kết nối tới một server chạy trên cổng 5001. Server nhận hai SYN flag (2) từ client, từ các cổng nguồn khác nhau trên client (43416 và 43418). Với mỗi SYN, server gửi một SYN-ACK tới client (18) trên cổng tương ứng.

```
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 52.213.180.42 10.0.0.62 43416 5001 52.213.180.42 10.0.0.62 6 568 8 1566848875 1566848933 ACCEPT 2 OK
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 10.0.0.62 52.213.180.42 5001 43416 10.0.0.62 52.213.180.42 6 376 7 1566848875 1566848933 ACCEPT 18 OK
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 52.213.180.42 10.0.0.62 43418 5001 52.213.180.42 10.0.0.62 6 100701 70 1566848875 1566848933 ACCEPT 2 OK
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 10.0.0.62 52.213.180.42 5001 43418 10.0.0.62 52.213.180.42 6 632 12 1566848875 1566848933 ACCEPT 18 OK
```

Trong aggregation interval thứ hai, một trong các kết nối được thiết lập ở luồng trước giờ đã đóng. Server gửi một FIN flag (1) tới client cho kết nối trên cổng 43418. Client phản hồi bằng một FIN tới server trên cổng 43418.

```
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 10.0.0.62 52.213.180.42 5001 43418 10.0.0.62 52.213.180.42 6 63388 1219 1566848933 1566849113 ACCEPT 1 OK
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 52.213.180.42 10.0.0.62 43418 5001 52.213.180.42 10.0.0.62 6 23294588 15774 1566848933 1566849113 ACCEPT 1 OK
```

Với các kết nối ngắn mở và đóng trong cùng một aggregation interval, các flag có thể được đặt trên cùng một dòng trong flow log record cho luồng traffic cùng hướng. Trong ví dụ sau, kết nối được thiết lập và kết thúc trong cùng một aggregation interval. Ở dòng đầu, giá trị TCP flag là 3, cho biết có một SYN và một FIN được gửi từ client tới server. Ở dòng thứ hai, giá trị TCP flag là 19, cho biết có SYN-ACK và một FIN được gửi từ server tới client.

```
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 52.213.180.42 10.0.0.62 43638 5001 52.213.180.42 10.0.0.62 6 1260 17 1566933133 1566933193 ACCEPT 3 OK
3 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-01234567890123456 eni-1235b8ca123456789 123456789010 IPv4 10.0.0.62 52.213.180.42 5001 43638  10.0.0.62 52.213.180.42 6 967 14 1566933133 1566933193 ACCEPT 19 OK
```

**💡 Giải thích thêm**

Các số lạ như 3 và 19 chỉ là cộng dồn các flag: `3 = 2 (SYN) + 1 (FIN)`, `19 = 18 (SYN-ACK) + 1 (FIN)`.

---

<a id="flow-log-example-nat"></a>

## 6. Traffic qua zonal NAT gateway

**📘 Theo docs AWS**

Trong ví dụ này, một instance trong private subnet truy cập internet qua một zonal NAT gateway nằm trong public subnet.

![Truy cập internet qua zonal NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/flow-log-nat-gateway.png)

Flow log tùy chỉnh sau, dành cho network interface của zonal NAT gateway, ghi lại các field sau theo thứ tự sau.

```
instance-id interface-id srcaddr dstaddr pkt-srcaddr pkt-dstaddr
```

Flow log cho thấy luồng traffic từ địa chỉ IP của instance (10.0.1.5) qua network interface của zonal NAT gateway tới một host trên internet (203.0.113.5). Network interface của zonal NAT gateway là requester-managed network interface, do đó flow log record hiển thị ký hiệu '-' cho field instance-id. Dòng sau cho thấy traffic từ instance nguồn tới network interface của zonal NAT gateway. Giá trị của hai field dstaddr và pkt-dstaddr khác nhau. Field dstaddr hiển thị địa chỉ private IP của network interface thuộc zonal NAT gateway, còn field pkt-dstaddr hiển thị địa chỉ IP đích cuối cùng của host trên internet.

```
- eni-1235b8ca123456789 10.0.1.5 10.0.0.220 10.0.1.5 203.0.113.5
```

Hai dòng tiếp theo cho thấy traffic từ network interface của zonal NAT gateway tới host đích trên internet, và traffic phản hồi từ host tới network interface của NAT gateway.

```
- eni-1235b8ca123456789 10.0.0.220 203.0.113.5 10.0.0.220 203.0.113.5
- eni-1235b8ca123456789 203.0.113.5 10.0.0.220 203.0.113.5 10.0.0.220
```

Dòng sau cho thấy traffic phản hồi từ network interface của zonal NAT gateway tới instance nguồn. Giá trị của hai field srcaddr và pkt-srcaddr khác nhau. Field srcaddr hiển thị địa chỉ private IP của network interface thuộc zonal NAT gateway, còn field pkt-srcaddr hiển thị địa chỉ IP của host trên internet.

```
- eni-1235b8ca123456789 10.0.0.220 10.0.1.5 203.0.113.5 10.0.1.5
```

Bạn tạo một flow log tùy chỉnh khác với cùng tập field ở trên. Bạn tạo flow log cho network interface của instance trong private subnet. Trong trường hợp này, field instance-id trả về ID của instance liên kết với network interface. Không có khác biệt giữa hai field dstaddr và pkt-dstaddr, hay giữa srcaddr và pkt-srcaddr. Khác với network interface của zonal NAT gateway, network interface này không phải network interface trung gian của traffic.

```
i-01234567890123456 eni-1111aaaa2222bbbb3 10.0.1.5 203.0.113.5 10.0.1.5 203.0.113.5 #Traffic from the source instance to host on the internet
i-01234567890123456 eni-1111aaaa2222bbbb3 203.0.113.5 10.0.1.5 203.0.113.5 10.0.1.5 #Response traffic from host on the internet to the source instance
```

---

<a id="flow-log-example-regional-nat"></a>

## 7. Traffic qua regional NAT gateway

**📘 Theo docs AWS**

Một regional NAT gateway có thể kết nối tới nhiều subnet ở các Availability Zone khác nhau. Trong ví dụ này, hai instance trong các private subnet thuộc hai Availability Zone khác nhau truy cập internet qua cùng một regional NAT gateway. Các flow log sau cho thấy traffic từ một trong hai instance ra internet qua regional NAT gateway.

![Truy cập internet qua regional NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/flow-log-regional-nat-gateway.png)

Flow log tùy chỉnh sau, dành cho regional NAT gateway, ghi lại các field sau theo thứ tự sau.

```
resource-id instance-id interface-id subnet-id srcaddr dstaddr pkt-srcaddr pkt-dstaddr
```

Flow log cho thấy luồng traffic từ địa chỉ IP của instance (10.0.1.5) qua regional NAT gateway tới một host trên internet (203.0.113.5). instance-id, interface-id và subnet-id không áp dụng cho regional NAT gateway. Do đó, flow log record hiển thị ký hiệu '-' cho các field này. Thay vào đó, field resource-id hiển thị ID của regional NAT gateway. Hai field dstaddr và pkt-dstaddr hiển thị địa chỉ IP đích cuối cùng của host trên internet.

```
nat-1234567890abcdef - - - 10.0.1.5 203.0.113.5 10.0.1.5 203.0.113.5
```

Hai dòng tiếp theo cho thấy traffic từ regional NAT gateway (địa chỉ public IP 107.22.182.139) tới host đích trên internet. Chúng cũng cho thấy traffic phản hồi từ host tới regional NAT gateway.

```
nat-1234567890abcdef - - - 107.22.182.139 203.0.113.5 107.22.182.139 203.0.113.5
nat-1234567890abcdef - - - 203.0.113.5 107.22.182.139 203.0.113.5 107.22.182.139
```

Dòng sau cho thấy traffic phản hồi từ regional NAT gateway tới instance nguồn. Hai field srcaddr và pkt-srcaddr hiển thị địa chỉ IP của host trên internet.

```
nat-1234567890abcdef - - - 203.0.113.5 10.0.1.5 203.0.113.5 10.0.1.5
```

Bạn tạo một flow log tùy chỉnh khác với cùng tập field ở trên. Bạn tạo flow log cho network interface của instance trong private subnet. Trong trường hợp này, field instance-id trả về ID của instance liên kết với network interface, và resource-id là '-'. Không có khác biệt giữa hai field dstaddr và pkt-dstaddr, và giữa srcaddr và pkt-srcaddr.

```
- i-01234567890123456 eni-1111aaaa2222bbbb3 subnet-aaaaaaaa012345678 10.0.1.5 203.0.113.5 10.0.1.5 203.0.113.5 #Traffic from the source instance to host on the internet
- i-01234567890123456 eni-1111aaaa2222bbbb3 subnet-aaaaaaaa012345678 203.0.113.5 10.0.1.5 203.0.113.5 10.0.1.5 #Response traffic from host on the internet to the source instance
```

---

<a id="flow-log-example-tgw"></a>

## 8. Traffic qua transit gateway

**📘 Theo docs AWS**

Trong ví dụ này, một client trong VPC A kết nối tới một web server trong VPC B qua transit gateway. Client và server ở các Availability Zone khác nhau. Traffic tới server trong VPC B bằng một elastic network interface ID (trong ví dụ này, giả sử ID là eni-11111111111111111) và rời VPC B bằng một ID khác (ví dụ eni-22222222222222222).

![Traffic qua transit gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/flow-log-tgw.png)

Bạn tạo một flow log tùy chỉnh cho VPC B với định dạng sau.

```
version interface-id account-id vpc-id subnet-id instance-id srcaddr dstaddr srcport dstport protocol tcp-flags type pkt-srcaddr pkt-dstaddr action log-status
```

Các dòng sau từ flow log record minh họa luồng traffic trên network interface của web server. Dòng đầu là request traffic từ client, và dòng cuối là response traffic từ web server.

```
3 eni-33333333333333333 123456789010 vpc-abcdefab012345678 subnet-22222222bbbbbbbbb i-01234567890123456 10.20.33.164 10.40.2.236 39812 80 6 3 IPv4 10.20.33.164 10.40.2.236 ACCEPT OK
...
3 eni-33333333333333333 123456789010 vpc-abcdefab012345678 subnet-22222222bbbbbbbbb i-01234567890123456 10.40.2.236 10.20.33.164 80 39812 6 19 IPv4 10.40.2.236 10.20.33.164 ACCEPT OK
```

Dòng sau là request traffic trên eni-11111111111111111, một requester-managed network interface của transit gateway trong subnet subnet-11111111aaaaaaaaa. Do đó flow log record hiển thị ký hiệu '-' cho field instance-id. Field srcaddr hiển thị địa chỉ private IP của network interface thuộc transit gateway, còn field pkt-srcaddr hiển thị địa chỉ IP nguồn của client trong VPC A.

```
3 eni-11111111111111111 123456789010 vpc-abcdefab012345678 subnet-11111111aaaaaaaaa - 10.40.1.175 10.40.2.236 39812 80 6 3 IPv4 10.20.33.164 10.40.2.236 ACCEPT OK
```

Dòng sau là response traffic trên eni-22222222222222222, một requester-managed network interface của transit gateway trong subnet subnet-22222222bbbbbbbbb. Field dstaddr hiển thị địa chỉ private IP của network interface thuộc transit gateway, còn field pkt-dstaddr hiển thị địa chỉ IP của client trong VPC A.

```
3 eni-22222222222222222 123456789010 vpc-abcdefab012345678 subnet-22222222bbbbbbbbb - 10.40.2.236 10.40.2.31 80 39812 6 19 IPv4 10.40.2.236 10.20.33.164 ACCEPT OK
```

---

<a id="flow-log-example-traffic-path"></a>

## 9. Tên dịch vụ, đường đi của traffic và hướng luồng

**📘 Theo docs AWS**

Sau đây là ví dụ về các field của một flow log record tùy chỉnh.

```
version srcaddr dstaddr srcport dstport protocol start end type packets bytes account-id vpc-id subnet-id instance-id interface-id region az-id sublocation-type sublocation-id action tcp-flags pkt-srcaddr pkt-dstaddr pkt-src-aws-service pkt-dst-aws-service traffic-path flow-direction log-status
```

Trong ví dụ sau, version là 5 vì các record gồm các field version 5. Một EC2 instance gọi dịch vụ Amazon S3. Flow log được ghi trên network interface của instance. Record thứ nhất có hướng luồng là ingress và record thứ hai có hướng luồng là egress. Với record egress, traffic-path là 8, cho biết traffic đi qua internet gateway. Field traffic-path không được hỗ trợ cho ingress traffic. Khi pkt-srcaddr hoặc pkt-dstaddr là địa chỉ public IP, tên dịch vụ được hiển thị.

```
5 52.95.128.179 10.0.0.71 80 34210 6 1616729292 1616729349 IPv4 14 15044 123456789012 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-0c50d5961bcb2d47b eni-1235b8ca123456789 ap-southeast-2 apse2-az3 - - ACCEPT 19 52.95.128.179 10.0.0.71 S3 - - ingress OK
5 10.0.0.71 52.95.128.179 34210 80 6 1616729292 1616729349 IPv4 7 471 123456789012 vpc-abcdefab012345678 subnet-aaaaaaaa012345678 i-0c50d5961bcb2d47b eni-1235b8ca123456789 ap-southeast-2 apse2-az3 - - ACCEPT 3 10.0.0.71 52.95.128.179 - S3 8 egress OK
```
