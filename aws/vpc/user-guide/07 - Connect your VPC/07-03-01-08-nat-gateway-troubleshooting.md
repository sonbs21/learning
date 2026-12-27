# Troubleshoot NAT gateways

> Nguồn: **Amazon VPC User Guide — Troubleshoot NAT gateways**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo NAT gateway thất bại](#1-tạo-nat-gateway-thất-bại)
2. [Quota NAT gateway](#2-quota-nat-gateway)
3. [Quota địa chỉ Elastic IP](#3-quota-địa-chỉ-elastic-ip)
4. [Availability Zone không được hỗ trợ](#4-availability-zone-không-được-hỗ-trợ)
5. [NAT gateway không còn hiển thị](#5-nat-gateway-không-còn-hiển-thị)
6. [NAT gateway không phản hồi lệnh ping](#6-nat-gateway-không-phản-hồi-lệnh-ping)
7. [Instance không truy cập được internet](#7-instance-không-truy-cập-được-internet)
8. [Kết nối TCP tới một đích thất bại](#8-kết-nối-tcp-tới-một-đích-thất-bại)
9. [Output của traceroute không hiển thị địa chỉ private IP của NAT gateway](#9-output-của-traceroute-không-hiển-thị-địa-chỉ-private-ip-của-nat-gateway)
10. [Kết nối internet bị rớt sau 350 giây](#10-kết-nối-internet-bị-rớt-sau-350-giây)
11. [Không thiết lập được kết nối IPsec](#11-không-thiết-lập-được-kết-nối-ipsec)
12. [Không khởi tạo thêm được kết nối](#12-không-khởi-tạo-thêm-được-kết-nối)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các chủ đề sau giúp bạn xử lý những sự cố thường gặp khi tạo hoặc dùng NAT gateway.

---

<a id="nat-gateway-troubleshooting-failed"></a>

## 1. Tạo NAT gateway thất bại

**📘 Theo docs AWS**

**Vấn đề**

Bạn tạo một NAT gateway và nó chuyển sang trạng thái `Failed`.

> **Lưu ý**
>
> NAT gateway bị lỗi sẽ tự động bị xóa, thường trong khoảng một giờ.

**Nguyên nhân**

Đã có lỗi khi tạo NAT gateway. Thông điệp trạng thái trả về cho biết lý do của lỗi.

**Giải pháp**

Để xem thông báo lỗi, mở Amazon VPC console, rồi chọn **NAT Gateways**. Chọn nút radio của NAT gateway, rồi tìm **State message** ở tab **Details**.

Bảng sau liệt kê các nguyên nhân có thể có của lỗi, như hiển thị trong Amazon VPC console. Sau khi áp dụng các bước khắc phục được nêu, bạn có thể thử tạo lại NAT gateway.

| Lỗi hiển thị | Nguyên nhân | Giải pháp |
| --- | --- | --- |
| Subnet has insufficient free addresses to create this NAT gateway | Subnet bạn chỉ định không còn địa chỉ private IP trống nào. NAT gateway cần một network interface có địa chỉ private IP cấp phát từ dải của subnet. | Kiểm tra số địa chỉ IP còn trống trong subnet bằng cách vào trang Subnets trong Amazon VPC console. Bạn có thể xem Available IPs trong details pane của subnet. Để có thêm địa chỉ IP trống trong subnet, bạn có thể xóa các network interface không dùng, hoặc terminate các instance không cần. |
| Network vpc-xxxxxxxx has no internet gateway attached | NAT gateway phải được tạo trong một VPC có internet gateway. | Tạo và gắn internet gateway vào VPC. Để biết thêm thông tin, xem [Add internet access to a subnet](07-01-01-working-with-igw.md). |
| Elastic IP address eipalloc-xxxxxxxx is already associated | Địa chỉ Elastic IP bạn chỉ định đã được liên kết với một tài nguyên khác, nên không thể liên kết với NAT gateway. | Kiểm tra tài nguyên nào đang liên kết với địa chỉ Elastic IP. Vào trang Elastic IPs trong Amazon VPC console, và xem giá trị của instance ID hoặc network interface ID. Nếu không cần địa chỉ Elastic IP cho tài nguyên đó, bạn có thể hủy liên kết. Hoặc, cấp phát một địa chỉ Elastic IP mới cho tài khoản. Để biết thêm thông tin, xem [Start using Elastic IP addresses](07-04-02-WorkWithEIPs.md). |

---

<a id="nat-gateway-troubleshooting-quota"></a>

## 2. Quota NAT gateway

**📘 Theo docs AWS**

Khi cố tạo một NAT gateway, bạn nhận được lỗi sau.

```
Performing this operation would exceed the limit of 5 NAT gateways
```

**Nguyên nhân**

Bạn đã đạt quota về số NAT gateway cho Availability Zone đó.

**Giải pháp**

Nếu đã đạt quota NAT gateway này cho tài khoản, bạn có thể làm một trong các việc sau:

- Yêu cầu tăng [quota NAT gateways per Availability Zone](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-FE5A380F) bằng Service Quotas console.
- Kiểm tra trạng thái của NAT gateway. Các trạng thái `Pending`, `Available` hoặc `Deleting` được tính vào quota. Nếu bạn vừa xóa một NAT gateway, chờ vài phút để trạng thái chuyển từ `Deleting` sang `Deleted`. Sau đó thử tạo NAT gateway mới.
- Nếu không cần NAT gateway trong một Availability Zone cụ thể, thử tạo NAT gateway trong một Availability Zone mà bạn chưa đạt quota.

Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

---

<a id="nat-gateway-troubleshooting-limits"></a>

## 3. Quota địa chỉ Elastic IP

**📘 Theo docs AWS**

**Vấn đề**

Khi cố cấp phát một địa chỉ Elastic IP cho public NAT gateway, bạn nhận được lỗi sau.

```
The maximum number of addresses has been reached.
```

**Nguyên nhân**

Bạn đã đạt quota về số địa chỉ Elastic IP của tài khoản cho Region đó.

**Giải pháp**

Nếu đã đạt quota địa chỉ Elastic IP, bạn có thể hủy liên kết một địa chỉ Elastic IP khỏi một tài nguyên khác. Hoặc, bạn có thể yêu cầu tăng [quota Elastic IPs](https://console.aws.amazon.com/servicequotas/home/services/ec2/quotas/L-0263D0A3) bằng Service Quotas console.

---

<a id="nat-gateway-troubleshooting-unsupported-az"></a>

## 4. Availability Zone không được hỗ trợ

**📘 Theo docs AWS**

**Vấn đề**

Khi cố tạo một NAT gateway, bạn nhận được lỗi sau: `NotAvailableInZone`.

**Nguyên nhân**

Có thể bạn đang cố tạo NAT gateway trong một Availability Zone bị hạn chế (constrained) — zone mà khả năng mở rộng của AWS bị giới hạn.

**Giải pháp**

AWS không thể hỗ trợ NAT gateway trong các Availability Zone này. Bạn có thể tạo NAT gateway trong một Availability Zone khác và dùng nó cho các private subnet trong zone bị hạn chế. Bạn cũng có thể chuyển tài nguyên sang một Availability Zone không bị hạn chế để tài nguyên và NAT gateway nằm trong cùng zone.

---

<a id="nat-gateway-troubleshooting-gateway-removed"></a>

## 5. NAT gateway không còn hiển thị

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã tạo NAT gateway nhưng nó không còn hiển thị trong Amazon VPC console.

**Nguyên nhân**

Có thể đã có lỗi trong lúc tạo NAT gateway và việc tạo thất bại. NAT gateway có trạng thái `Failed` hiển thị trong Amazon VPC console khoảng một giờ. Sau một giờ, nó tự động bị xóa.

**Giải pháp**

Xem lại thông tin trong [Tạo NAT gateway thất bại](#nat-gateway-troubleshooting-failed), và thử tạo NAT gateway mới.

---

<a id="nat-gateway-troubleshooting-ping"></a>

## 6. NAT gateway không phản hồi lệnh ping

**📘 Theo docs AWS**

**Vấn đề**

Khi cố ping địa chỉ Elastic IP hoặc địa chỉ private IP của NAT gateway từ internet (ví dụ từ máy tính ở nhà) hoặc từ một instance trong VPC, bạn không nhận được phản hồi.

**Nguyên nhân**

NAT gateway chỉ chuyển traffic từ một instance trong private subnet ra internet.

**Giải pháp**

Để kiểm tra NAT gateway có hoạt động không, xem [Test the public NAT gateway](07-03-01-04-nat-gateway-scenarios.md#public-nat-gateway-testing).

---

<a id="nat-gateway-troubleshooting-no-internet-connection"></a>

## 7. Instance không truy cập được internet

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã tạo public NAT gateway và làm theo các bước kiểm tra, nhưng lệnh `ping` thất bại, hoặc các instance trong private subnet không truy cập được internet.

**Nguyên nhân**

Nguyên nhân của vấn đề này có thể là một trong các điều sau:

- NAT gateway chưa sẵn sàng phục vụ traffic.
- Các route table chưa được cấu hình đúng.
- Security group hoặc network ACL đang chặn inbound hoặc outbound traffic.
- Bạn đang dùng một giao thức không được hỗ trợ.

**Giải pháp**

Kiểm tra các thông tin sau:

- Kiểm tra NAT gateway đang ở trạng thái `Available`. Trong Amazon VPC console, vào trang **NAT gateways** và xem thông tin trạng thái trong details pane. Nếu NAT gateway ở trạng thái lỗi, có thể đã có lỗi khi tạo nó. Để biết thêm thông tin, xem [Tạo NAT gateway thất bại](#nat-gateway-troubleshooting-failed).
- Kiểm tra bạn đã cấu hình route table đúng:
  - NAT gateway phải nằm trong một public subnet có route table định tuyến internet traffic tới internet gateway.
  - Instance phải nằm trong một private subnet có route table định tuyến internet traffic tới NAT gateway.
  - Kiểm tra không có entry nào khác trong route table định tuyến toàn bộ hoặc một phần internet traffic tới một thiết bị khác thay vì NAT gateway.
- Đảm bảo các quy tắc security group của private instance cho phép outbound internet traffic. Để lệnh `ping` hoạt động, các quy tắc cũng phải cho phép outbound ICMP traffic.

  Bản thân NAT gateway cho phép toàn bộ outbound traffic và traffic nhận về để phản hồi một request outbound (do đó nó là stateful).
- Đảm bảo các network ACL liên kết với private subnet và public subnet không có quy tắc chặn inbound hoặc outbound internet traffic. Để lệnh `ping` hoạt động, các quy tắc cũng phải cho phép inbound và outbound ICMP traffic.

  Bạn có thể bật flow log để giúp chẩn đoán các kết nối bị rớt do quy tắc của network ACL hoặc security group. Để biết thêm thông tin, xem [Logging IP traffic using VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md).
- Nếu dùng lệnh `ping`, đảm bảo bạn đang ping một host có bật ICMP. Nếu ICMP không được bật, bạn sẽ không nhận được gói tin phản hồi. Để kiểm tra, chạy cùng lệnh `ping` đó từ terminal trên máy tính của bạn.
- Kiểm tra instance có ping được các tài nguyên khác không, ví dụ các instance khác trong private subnet (giả sử quy tắc security group cho phép).
- Đảm bảo kết nối của bạn chỉ dùng giao thức TCP, UDP hoặc ICMP.

---

<a id="nat-gateway-troubleshooting-tcp-issues"></a>

## 8. Kết nối TCP tới một đích thất bại

**📘 Theo docs AWS**

**Vấn đề**

Một số kết nối TCP từ các instance trong private subnet tới một đích cụ thể qua NAT gateway thành công, nhưng một số khác thất bại hoặc bị timeout.

**Nguyên nhân**

Nguyên nhân của vấn đề này có thể là một trong các điều sau:

- Endpoint đích đang phản hồi bằng các gói TCP bị phân mảnh. NAT gateway không hỗ trợ phân mảnh IP cho TCP hoặc ICMP. Để biết thêm thông tin, xem [Compare NAT gateways and NAT instances](07-03-03-vpc-nat-comparison.md).
- Tùy chọn `tcp_tw_recycle` được bật trên server từ xa, tùy chọn này được biết là gây sự cố khi có nhiều kết nối từ phía sau một thiết bị NAT.

**Giải pháp**

Xác minh endpoint bạn đang cố kết nối có phản hồi bằng các gói TCP bị phân mảnh không, bằng cách làm như sau:

1. Dùng một instance trong public subnet có địa chỉ public IP để kích hoạt một phản hồi đủ lớn gây phân mảnh từ endpoint cụ thể đó.
1. Dùng tiện ích `tcpdump` để xác minh endpoint đang gửi các gói tin bị phân mảnh.

   > **Quan trọng**
   >
   > Bạn phải dùng một instance trong public subnet để thực hiện các kiểm tra này. Bạn không thể dùng instance có kết nối ban đầu bị lỗi, hoặc một instance trong private subnet nằm sau NAT gateway hay NAT instance.

   Các công cụ chẩn đoán gửi hoặc nhận các gói ICMP lớn sẽ báo mất gói tin. Ví dụ, lệnh `ping -s 10000 example.com` không hoạt động phía sau NAT gateway.
1. Nếu endpoint đang gửi các gói TCP bị phân mảnh, bạn có thể dùng NAT instance thay cho NAT gateway.

Nếu có quyền truy cập server từ xa, bạn có thể xác minh tùy chọn `tcp_tw_recycle` có được bật không bằng cách làm như sau:

1. Từ server, chạy lệnh sau.

   ```
   cat /proc/sys/net/ipv4/tcp_tw_recycle
   ```

   Nếu output là `1`, tùy chọn `tcp_tw_recycle` đang được bật.
1. Nếu `tcp_tw_recycle` được bật, AWS khuyến nghị tắt nó. Nếu bạn cần dùng lại kết nối, `tcp_tw_reuse` là tùy chọn an toàn hơn.

Nếu không có quyền truy cập server từ xa, bạn có thể kiểm tra bằng cách tạm tắt tùy chọn `tcp_timestamps` trên một instance trong private subnet. Sau đó kết nối lại tới server từ xa. Nếu kết nối thành công, nguyên nhân của lỗi trước đó nhiều khả năng là do `tcp_tw_recycle` được bật trên server từ xa. Nếu có thể, liên hệ chủ sở hữu server từ xa để xác minh tùy chọn này có được bật không và yêu cầu tắt nó.

---

<a id="nat-gateway-troubleshooting-traceroute"></a>

## 9. Output của traceroute không hiển thị địa chỉ private IP của NAT gateway

**📘 Theo docs AWS**

**Vấn đề**

Instance truy cập được internet, nhưng khi bạn chạy lệnh `traceroute`, output không hiển thị địa chỉ private IP của NAT gateway.

**Nguyên nhân**

Instance đang truy cập internet qua một gateway khác, chẳng hạn internet gateway.

**Giải pháp**

Trong route table của subnet chứa instance, kiểm tra các thông tin sau:

- Đảm bảo có một route gửi internet traffic tới NAT gateway.
- Đảm bảo không có route cụ thể hơn nào đang gửi internet traffic tới các thiết bị khác, chẳng hạn virtual private gateway hoặc internet gateway.

---

<a id="nat-gateway-troubleshooting-timeout"></a>

## 10. Kết nối internet bị rớt sau 350 giây

**📘 Theo docs AWS**

**Vấn đề**

Các instance truy cập được internet, nhưng kết nối bị rớt sau 350 giây.

**Nguyên nhân**

Nếu một kết nối dùng NAT gateway không có hoạt động trong 350 giây trở lên, kết nối sẽ bị timeout.

Khi một kết nối bị timeout, NAT gateway trả về gói RST cho mọi tài nguyên phía sau NAT gateway cố tiếp tục kết nối (nó không gửi gói FIN).

**Giải pháp**

Để tránh kết nối bị rớt, bạn có thể tạo thêm traffic trên kết nối. Hoặc, bạn có thể bật TCP keepalive trên instance với giá trị nhỏ hơn 350 giây.

---

<a id="nat-gateway-troubleshooting-ipsec"></a>

## 11. Không thiết lập được kết nối IPsec

**📘 Theo docs AWS**

**Vấn đề**

Bạn không thiết lập được kết nối IPsec tới một đích.

**Nguyên nhân**

NAT gateway hiện không hỗ trợ giao thức IPsec.

**Giải pháp**

Bạn có thể dùng NAT-Traversal (NAT-T) để đóng gói traffic IPsec trong UDP, là giao thức được NAT gateway hỗ trợ. Hãy kiểm tra cấu hình NAT-T và IPsec để xác minh traffic IPsec không bị loại bỏ.

---

<a id="nat-gateway-troubleshooting-simultaneous-connections"></a>

## 12. Không khởi tạo thêm được kết nối

**📘 Theo docs AWS**

**Vấn đề**

Bạn đang có các kết nối tới một đích qua NAT gateway, nhưng không thiết lập thêm được kết nối nào.

**Nguyên nhân**

Có thể bạn đã đạt giới hạn kết nối đồng thời của một NAT gateway. Để biết thêm thông tin, xem [NAT gateway basics](07-03-01-01-nat-gateway-basics.md). Nếu các instance trong private subnet tạo ra số lượng lớn kết nối, bạn có thể chạm giới hạn này.

**Giải pháp**

Làm một trong các việc sau:

- Tạo một NAT gateway cho mỗi Availability Zone và phân bổ các client ra các zone đó.
- Tạo thêm NAT gateway trong public subnet và chia các client vào nhiều private subnet, mỗi subnet có route tới một NAT gateway khác nhau.
- Giới hạn số kết nối các client có thể tạo tới đích.
- Dùng metric [`IdleTimeoutCount`](07-03-01-07-00-vpc-nat-gateway-cloudwatch.md) trong CloudWatch để theo dõi sự gia tăng các kết nối idle. Đóng các kết nối idle để giải phóng dung lượng.
- Tạo NAT gateway có nhiều địa chỉ IP hoặc thêm địa chỉ IP phụ vào NAT gateway đang có. Mỗi địa chỉ IPv4 mới hỗ trợ tối đa 55,000 kết nối đồng thời. Để biết thêm thông tin, xem [Create a NAT gateway](07-03-01-02-nat-gateway-working-with.md#nat-gateway-creating) hoặc [Edit secondary IP address associations](07-03-01-02-nat-gateway-working-with.md#nat-gateway-edit-secondary).
