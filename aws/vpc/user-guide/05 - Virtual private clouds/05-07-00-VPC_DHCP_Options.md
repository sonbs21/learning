# DHCP option sets in Amazon VPC

> Nguồn: **Amazon VPC User Guide — DHCP option sets in Amazon VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC_DHCP_Options.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [DHCP là gì?](#1-dhcp-là-gì)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các thiết bị mạng trong VPC dùng Dynamic Host Configuration Protocol (DHCP). Bạn có thể dùng DHCP option set để kiểm soát các khía cạnh sau của cấu hình mạng trong mạng ảo:

- Các DNS server, tên miền hoặc Network Time Protocol (NTP) server mà các thiết bị trong VPC sử dụng.
- Việc phân giải DNS có được bật trong VPC hay không.

**Các chủ đề**

- [DHCP option set concepts](05-07-01-DHCPOptionSetConcepts.md)
- [Work with DHCP option sets](05-07-02-DHCPOptionSet.md)

---

<a id="DHCPOptionSets"></a>

## 1. DHCP là gì?

**📘 Theo docs AWS**

Mọi thiết bị trên mạng TCP/IP đều cần một địa chỉ IP để giao tiếp qua mạng. Trước đây, địa chỉ IP phải được gán thủ công cho từng thiết bị trong mạng. Ngày nay, địa chỉ IP được các DHCP server gán động bằng Dynamic Host Configuration Protocol (DHCP).

Các ứng dụng chạy trên EC2 instance có thể giao tiếp với Amazon DHCP server khi cần để lấy địa chỉ IP được thuê (lease) hoặc các thông tin cấu hình mạng khác (chẳng hạn địa chỉ IP của Amazon DNS server hoặc địa chỉ IP của router trong VPC).

Bạn có thể chỉ định các cấu hình mạng do Amazon DHCP server cung cấp bằng DHCP option set.

Nếu cấu hình VPC của bạn yêu cầu ứng dụng gửi request trực tiếp tới Amazon IPv6 DHCP server, hãy lưu ý:

- EC2 instance trong subnet dual-stack chỉ lấy được địa chỉ IPv6 của mình từ IPv6 DHCP server. *Nó không lấy được cấu hình mạng nào khác từ IPv6 DHCP server, chẳng hạn tên DNS server hoặc tên miền.*
- EC2 instance trong subnet IPv6-only có thể lấy địa chỉ IPv6 của mình từ IPv6 DHCP server, *và có thể lấy thêm thông tin cấu hình mạng, chẳng hạn tên DNS server và tên miền.*
- Với EC2 instance trong subnet IPv6-only, IPv4 DHCP server sẽ trả về 169.254.169.253 làm name server nếu "AmazonProvidedDNS" được nêu rõ trong DHCP option set. Nếu option set không có "AmazonProvidedDNS", IPv4 DHCP server sẽ không trả về địa chỉ nào, dù option set có nêu các IPv4 name server khác hay không.

Amazon DHCP server cũng có thể cung cấp cả một prefix IPv4 hoặc IPv6 cho một network interface trong VPC bằng prefix delegation (xem [Assigning prefixes to Amazon EC2 network interfaces](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-prefix-eni.html) trong *Amazon EC2 User Guide*). IPv4 prefix delegation không được cung cấp trong các phản hồi DHCP. Các IPv4 prefix gán cho interface có thể lấy bằng IMDS (xem [Instance metadata categories](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-metadata.html#instancedata-data-categories) trong *Amazon EC2 User Guide*).

**💡 Giải thích thêm**

- **DHCP** là cơ chế để thiết bị vừa vào mạng thì **hỏi và nhận** cấu hình: địa chỉ IP của mình, DNS server ở đâu, router ở đâu.
- **DHCP option set** là nơi bạn khai báo câu trả lời cho phần "DNS server nào, tên miền nào, NTP server nào".
