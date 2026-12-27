# Work with DHCP option sets

> Nguồn: **Amazon VPC User Guide — Work with DHCP option sets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/DHCPOptionSet.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo DHCP option set](#1-tạo-dhcp-option-set)
2. [Đổi option set liên kết với VPC](#2-đổi-option-set-liên-kết-với-vpc)
3. [Xóa DHCP option set](#3-xóa-dhcp-option-set)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng các quy trình sau để xem và làm việc với DHCP option set. Để biết thêm về cách DHCP option set hoạt động, xem [DHCP option set concepts](05-07-01-DHCPOptionSetConcepts.md).

---

<a id="CreatingaDHCPOptionSet"></a>

## 1. Tạo DHCP option set

**📘 Theo docs AWS**

DHCP option set tùy chỉnh cho phép bạn tùy biến VPC với DNS server, tên miền và nhiều thiết lập khác của riêng mình. Bạn có thể tạo thêm bao nhiêu DHCP option set tùy ý. Tuy nhiên, tại một thời điểm bạn chỉ có thể liên kết một VPC với một DHCP option set.

> **Lưu ý**
>
> Sau khi tạo DHCP option set, bạn không thể sửa nó. Để cập nhật các DHCP option của VPC, bạn phải tạo một DHCP option set mới rồi liên kết nó với VPC.

**Tạo DHCP option set bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **DHCP option sets**.
1. Chọn **Create DHCP options set**.
1. Với **Tag settings**, có thể nhập tên cho DHCP option set. Nếu bạn nhập giá trị, một Name tag tự động được tạo cho DHCP option set.
1. Với **DHCP options**, cung cấp các thiết lập cấu hình bạn cần.
   - **Domain name** (tùy chọn): Nhập tên miền mà client nên dùng khi phân giải hostname bằng DNS. Nếu bạn không dùng AmazonProvidedDNS, các domain name server tùy chỉnh của bạn phải phân giải hostname cho phù hợp. Nếu dùng Amazon Route 53 private hosted zone, bạn có thể dùng AmazonProvidedDNS. Để biết thêm thông tin, xem [DNS attributes for your VPC](05-08-00-vpc-dns.md).

     > **Lưu ý**
     >
     > Chỉ dùng những tên miền bạn hoàn toàn kiểm soát.

     Một số hệ điều hành Linux chấp nhận nhiều tên miền cách nhau bằng dấu cách. Tuy nhiên, Windows và các hệ điều hành Linux khác coi giá trị này là một tên miền duy nhất, dẫn đến hành vi ngoài dự kiến. Nếu DHCP option set liên kết với một VPC có các instance chạy những hệ điều hành coi giá trị là một tên miền duy nhất, hãy chỉ định một tên miền thôi.
   - **Domain name servers** (tùy chọn): Nhập các DNS server sẽ được dùng để phân giải địa chỉ IP của một host từ tên của host đó.

     Bạn có thể nhập **AmazonProvidedDNS** hoặc các domain name server tùy chỉnh. Dùng cả hai có thể gây ra hành vi ngoài dự kiến. Bạn có thể nhập địa chỉ IP của tối đa bốn IPv4 domain name server (hoặc tối đa ba IPv4 domain name server và **AmazonProvidedDNS**) và bốn IPv6 domain name server, cách nhau bằng dấu phẩy. Dù bạn có thể chỉ định tối đa tám domain name server, một số hệ điều hành có thể áp giới hạn thấp hơn. Để biết thêm về **AmazonProvidedDNS** và Amazon DNS server, xem [Amazon DNS server](05-08-01-AmazonDNS-concepts.md#AmazonDNS).

     > **Quan trọng**
     >
     > Nếu VPC có internet gateway, hãy nhớ chỉ định DNS server của riêng bạn hoặc Amazon DNS server (AmazonProvidedDNS) cho giá trị **Domain name servers**. Nếu không, các instance trong VPC sẽ không truy cập được DNS, khiến việc truy cập internet bị vô hiệu.
   - **NTP servers** (tùy chọn): Nhập địa chỉ IP của tối đa tám Network Time Protocol (NTP) server (bốn địa chỉ IPv4 và bốn địa chỉ IPv6).

     NTP server cung cấp giờ cho mạng của bạn. Bạn có thể chỉ định Amazon Time Sync Service ở địa chỉ IPv4 `169.254.169.123` hoặc địa chỉ IPv6 `fd00:ec2::123`. Theo mặc định, instance giao tiếp với Amazon Time Sync Service. Lưu ý rằng địa chỉ IPv6 chỉ truy cập được trên [EC2 instance xây trên Nitro System](https://docs.aws.amazon.com/ec2/latest/instancetypes/ec2-nitro-instances.html).

     Để biết thêm về tùy chọn NTP servers, xem [RFC 2132](https://datatracker.ietf.org/doc/html/rfc2132#section-8.3). Để biết thêm về Amazon Time Sync Service, xem [Set the time for your instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/set-time.html) trong *Amazon EC2 User Guide*.
   - **NetBIOS name servers** (tùy chọn): Nhập địa chỉ IP của tối đa bốn NetBIOS name server.

     Với EC2 instance chạy hệ điều hành Windows, tên máy tính NetBIOS là một tên thân thiện gán cho instance để nhận biết nó trên mạng. NetBIOS name server duy trì danh sách ánh xạ giữa tên máy tính NetBIOS và địa chỉ mạng, cho những mạng dùng NetBIOS làm dịch vụ đặt tên.
   - **NetBIOS node type** (tùy chọn): Nhập **1**, **2**, **4** hoặc **8**. AWS khuyến nghị chỉ định **2** (point-to-point hay P-node). Broadcast và multicast hiện không được hỗ trợ. Để biết thêm về các node type này, xem mục 8.7 của [RFC 2132](https://tools.ietf.org/html/rfc2132) và mục 10 của [RFC1001](https://tools.ietf.org/html/rfc1001).

     Với EC2 instance chạy hệ điều hành Windows, đây là phương thức mà instance dùng để phân giải tên NetBIOS thành địa chỉ IP. Trong default option set, NetBIOS node type không có giá trị.
   - **IPv6 Preferred Lease Time** (tùy chọn): Giá trị (theo giây, phút, giờ hoặc năm) cho biết tần suất một instance đang chạy có gán IPv6 thực hiện gia hạn lease DHCPv6. Giá trị chấp nhận được là từ 140 đến 2147483647 giây (khoảng 68 năm). Nếu không nhập giá trị, thời gian lease mặc định là 140 giây. Nếu dùng địa chỉ lâu dài cho EC2 instance, bạn có thể tăng thời gian lease để tránh các request gia hạn lease thường xuyên. Việc gia hạn lease thường diễn ra khi đã trôi qua một nửa thời gian lease.
1. Thêm **Tags**.
1. Chọn **Create DHCP options set**. Ghi lại tên hoặc ID của DHCP option set mới.
1. Để cấu hình một VPC dùng option set mới, xem [Đổi option set liên kết với VPC](#ChangingDHCPOptionsofaVPC).

**Tạo DHCP option set cho VPC bằng dòng lệnh**

- [create-dhcp-options](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-dhcp-options.html) (AWS CLI)
- [New-EC2DhcpOption](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2DhcpOption.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Hai trang của AWS ghi giá trị tối đa của **IPv6 Preferred Lease Time** khác nhau: trang này là 2147483647 giây, trang khái niệm là 4294967295 giây. Bản dịch giữ nguyên số của từng trang gốc.

---

<a id="ChangingDHCPOptionsofaVPC"></a>

## 2. Đổi option set liên kết với VPC

**📘 Theo docs AWS**

Sau khi tạo DHCP option set, bạn có thể liên kết nó với một hoặc nhiều VPC. Tại một thời điểm, bạn chỉ có thể liên kết một DHCP option set với một VPC. Nếu bạn không liên kết DHCP option set nào với VPC, việc phân giải tên miền trong VPC bị tắt.

Khi bạn liên kết một bộ DHCP option mới với VPC, mọi instance đang có và mọi instance mới khởi chạy trong VPC đó đều dùng các option mới. Bạn không cần khởi động lại hay khởi chạy lại instance. Các instance tự động nhận thay đổi trong vòng vài giờ, tùy vào tần suất gia hạn DHCP lease. Nếu muốn, bạn có thể chủ động gia hạn lease bằng hệ điều hành trên instance.

**Đổi DHCP option set liên kết với VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Tích checkbox của VPC, rồi chọn **Actions**, **Edit VPC settings**.
1. Với **DHCP options set**, chọn một DHCP option set mới. Hoặc chọn **No DHCP option set** để tắt phân giải tên miền cho VPC.
1. Chọn **Save**.

**Đổi DHCP option set liên kết với VPC bằng dòng lệnh**

- [associate-dhcp-options](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-dhcp-options.html) (AWS CLI)
- [Register-EC2DhcpOption](https://docs.aws.amazon.com/powershell/latest/reference/items/Register-EC2DhcpOption.html) (AWS Tools for Windows PowerShell)

---

<a id="DeletingaDHCPOptionSet"></a>

## 3. Xóa DHCP option set

**📘 Theo docs AWS**

Khi không còn cần một DHCP option set, dùng quy trình sau để xóa nó. Bạn không thể xóa DHCP option set đang được dùng. Với mỗi VPC liên kết với DHCP option set cần xóa, bạn phải liên kết một DHCP option set khác với VPC đó, hoặc cấu hình VPC không dùng DHCP option set. Để biết thêm thông tin, xem [Đổi option set liên kết với VPC](#ChangingDHCPOptionsofaVPC).

**Xóa DHCP option set bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **DHCP option sets**.
1. Chọn nút radio của DHCP option set, rồi chọn **Actions**, **Delete DHCP option set**.
1. Khi được yêu cầu xác nhận, nhập **delete**, rồi chọn **Delete DHCP option set**.

**Xóa DHCP option set bằng dòng lệnh**

- [delete-dhcp-options](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-dhcp-options.html) (AWS CLI)
- [Remove-EC2DhcpOption](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2DhcpOption.html) (AWS Tools for Windows PowerShell)
