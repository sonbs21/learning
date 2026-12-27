# DHCP option set concepts

> Nguồn: **Amazon VPC User Guide — DHCP option set concepts**
> <https://docs.aws.amazon.com/vpc/latest/userguide/DHCPOptionSetConcepts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Default DHCP option set](#1-default-dhcp-option-set)
2. [DHCP option set tùy chỉnh](#2-dhcp-option-set-tùy-chỉnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*DHCP option set* là một nhóm thiết lập mạng mà các tài nguyên trong VPC, chẳng hạn EC2 instance, dùng để giao tiếp qua mạng ảo của bạn.

Mỗi Region có một default DHCP option set. Mỗi VPC dùng default DHCP option set của Region, trừ khi bạn tạo và liên kết một DHCP option set tùy chỉnh với VPC, hoặc cấu hình VPC không có DHCP option set.

Nếu VPC không được cấu hình DHCP option set:

- Với [EC2 instance xây trên Nitro System](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-types.html#instance-hypervisor-type), AWS cấu hình `169.254.169.253` làm domain name server mặc định.
- Với [EC2 instance xây trên Xen](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instance-types.html#instance-hypervisor-type), không có domain name server nào được cấu hình và, vì các instance trong VPC không truy cập được DNS server, chúng không truy cập được internet.

Bạn có thể liên kết một DHCP option set với nhiều VPC, nhưng mỗi VPC chỉ có thể có một DHCP option set liên kết.

Nếu bạn xóa một VPC, DHCP option set liên kết với VPC đó được hủy liên kết khỏi VPC.

---

<a id="ArchitectureDiagram"></a>

## 1. Default DHCP option set

**📘 Theo docs AWS**

Default DHCP option set chứa các thiết lập sau:

- **Domain name servers**: Các DNS server mà network interface dùng để phân giải tên miền. Với default DHCP option set, giá trị này luôn là `AmazonProvidedDNS`. Để biết thêm thông tin, xem [Amazon DNS server](05-08-01-AmazonDNS-concepts.md#AmazonDNS).
- **Domain name**: Tên miền mà client nên dùng khi phân giải hostname bằng Domain Name System (DNS). Để biết thêm về tên miền dùng cho EC2 instance, xem [Amazon EC2 instance hostnames](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html).
- **IPv6 Preferred Lease Time**: Tần suất một instance đang chạy có gán IPv6 thực hiện gia hạn lease DHCPv6. Thời gian lease mặc định là 140 giây. Việc gia hạn lease thường diễn ra khi đã trôi qua một nửa thời gian lease.

Khi bạn dùng default DHCP option set, các thiết lập sau không được dùng, nhưng EC2 instance có giá trị mặc định:

- **NTP servers**: Theo mặc định, EC2 instance dùng [Amazon Time Sync Service](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/set-time.html) để lấy giờ.
- **NetBIOS name servers**: Với EC2 instance chạy Windows, tên máy tính NetBIOS là một tên thân thiện gán cho instance để nhận biết nó trên mạng. NetBIOS name server duy trì danh sách ánh xạ giữa tên máy tính NetBIOS và địa chỉ mạng, cho những mạng dùng NetBIOS làm dịch vụ đặt tên.
- **NetBIOS node type**: Với EC2 instance chạy Windows, đây là phương thức mà instance dùng để phân giải tên NetBIOS thành địa chỉ IP.

Khi bạn dùng default option set, Amazon DHCP server dùng các thiết lập mạng trong default option set. Khi bạn khởi chạy instance trong VPC, chúng làm những việc sau, như trong sơ đồ: (1) tương tác với DHCP server, (2) tương tác với Amazon DNS server, và (3) kết nối tới các thiết bị khác trong mạng qua router của VPC. Instance có thể tương tác với Amazon DHCP server bất cứ lúc nào để lấy địa chỉ IP được thuê và các thiết lập mạng bổ sung.

![Default DHCP option set.](https://docs.aws.amazon.com/vpc/latest/userguide/images/dhcp-default-update-new.png)

---

<a id="CustomDHCPOptionSet"></a>

## 2. DHCP option set tùy chỉnh

**📘 Theo docs AWS**

Bạn có thể tạo một DHCP option set tùy chỉnh với các thiết lập sau, rồi liên kết nó với một VPC:

- **Domain name servers**: Các DNS server mà network interface dùng để phân giải tên miền.
- **Domain name**: Tên miền mà client dùng khi phân giải hostname bằng Domain Name System (DNS).
- **NTP servers**: Các NTP server cung cấp giờ cho instance.
- **NetBIOS name servers**: Với EC2 instance chạy Windows, tên máy tính NetBIOS là một tên thân thiện gán cho instance để nhận biết nó trên mạng. NetBIOS name server duy trì danh sách ánh xạ giữa tên máy tính NetBIOS và địa chỉ mạng, cho những mạng dùng NetBIOS làm dịch vụ đặt tên.
- **NetBIOS node type**: Với EC2 instance chạy Windows, phương thức mà instance dùng để phân giải tên NetBIOS thành địa chỉ IP.
- **IPv6 Preferred Lease Time** (tùy chọn): Giá trị (theo giây, phút, giờ hoặc năm) cho biết tần suất một instance đang chạy có gán IPv6 thực hiện gia hạn lease DHCPv6. Giá trị chấp nhận được là từ 140 đến 4294967295 giây (khoảng 138 năm). Nếu không nhập giá trị, thời gian lease mặc định là 140 giây. Nếu dùng địa chỉ lâu dài cho EC2 instance, bạn có thể tăng thời gian lease để tránh các request gia hạn lease thường xuyên. Việc gia hạn lease thường diễn ra khi đã trôi qua một nửa thời gian lease.

Khi bạn dùng option set tùy chỉnh, các instance khởi chạy vào VPC làm những việc sau, như trong sơ đồ: (1) dùng các thiết lập mạng trong DHCP option set tùy chỉnh, (2) tương tác với các DNS, NTP và NetBIOS server chỉ định trong DHCP option set tùy chỉnh, và (3) kết nối tới các thiết bị khác trong mạng qua router của VPC.

![DHCP option set tùy chỉnh.](https://docs.aws.amazon.com/vpc/latest/userguide/images/dhcp-custom-update-new.png)

**Các tác vụ liên quan**

- [Create a DHCP option set](05-07-02-DHCPOptionSet.md#CreatingaDHCPOptionSet)
- [Change the option set associated with a VPC](05-07-02-DHCPOptionSet.md#ChangingDHCPOptionsofaVPC)

**💡 Giải thích thêm**

| | Default option set | Option set tùy chỉnh |
| --- | --- | --- |
| DNS server | Luôn là `AmazonProvidedDNS` | Bạn chọn |
| NTP server | Mặc định Amazon Time Sync Service | Bạn chọn |
