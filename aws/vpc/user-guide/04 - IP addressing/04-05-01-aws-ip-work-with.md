# Find the IP address ranges for AWS services

> Nguồn: **Amazon VPC User Guide — Find the IP address ranges for AWS services**
> <https://docs.aws.amazon.com/vpc/latest/userguide/aws-ip-work-with.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lấy ngày tạo file](#1-lấy-ngày-tạo-file)
2. [Lấy địa chỉ IP của một Region cụ thể](#2-lấy-địa-chỉ-ip-của-một-region-cụ-thể)
3. [Lấy tất cả địa chỉ IPv4](#3-lấy-tất-cả-địa-chỉ-ipv4)
4. [Lấy tất cả địa chỉ IPv4 của một dịch vụ cụ thể](#4-lấy-tất-cả-địa-chỉ-ipv4-của-một-dịch-vụ-cụ-thể)
5. [Lấy tất cả địa chỉ IPv4 của một dịch vụ cụ thể trong một Region cụ thể](#5-lấy-tất-cả-địa-chỉ-ipv4-của-một-dịch-vụ-cụ-thể-trong-một-region-cụ-thể)
6. [Lấy tất cả địa chỉ IPv6](#6-lấy-tất-cả-địa-chỉ-ipv6)
7. [Lấy tất cả địa chỉ IPv6 của một dịch vụ cụ thể](#7-lấy-tất-cả-địa-chỉ-ipv6-của-một-dịch-vụ-cụ-thể)
8. [Lấy tất cả địa chỉ IP của một border group cụ thể](#8-lấy-tất-cả-địa-chỉ-ip-của-một-border-group-cụ-thể)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

File JSON chứa dải địa chỉ IP do AWS cung cấp là một nguồn thông tin giá trị để tìm địa chỉ IP của các dịch vụ AWS khác nhau, và dùng thông tin đó để tăng cường bảo mật mạng và kiểm soát truy cập. Bằng cách phân tích dữ liệu chi tiết trong file JSON này, bạn có thể xác định chính xác các dải địa chỉ IP gắn với từng dịch vụ và Region cụ thể của AWS.

Ví dụ, bạn có thể dùng các dải địa chỉ IP để cấu hình chính sách bảo mật mạng chặt chẽ, thiết lập các quy tắc firewall chi tiết để cho phép hoặc từ chối truy cập tới một số tài nguyên AWS. Thông tin này cũng hữu ích cho nhiều tác vụ của AWS Network Firewall. Mức độ kiểm soát này rất quan trọng để bảo vệ ứng dụng và dữ liệu, đảm bảo chỉ traffic được cấp phép mới đến được các dịch vụ AWS cần thiết. Ngoài ra, thông tin IP này giúp bạn đảm bảo ứng dụng được cấu hình đúng để giao tiếp với đúng các AWS endpoint, cải thiện độ tin cậy và hiệu năng tổng thể.

Không chỉ dùng cho quy tắc firewall, file `ip-ranges.json` còn có thể dùng để cấu hình việc lọc traffic đi ra tinh vi trên hạ tầng mạng của bạn. Khi hiểu các dải địa chỉ IP đích của những dịch vụ AWS khác nhau, bạn có thể thiết lập chính sách định tuyến hoặc dùng các giải pháp bảo mật mạng nâng cao để cho phép hoặc chặn có chọn lọc outbound traffic dựa trên đích đến. Việc kiểm soát egress này rất cần thiết để giảm rủi ro rò rỉ dữ liệu và truy cập trái phép.

Cần lưu ý rằng file `ip-ranges.json` được cập nhật thường xuyên, nên việc duy trì một bản sao cục bộ luôn mới là rất quan trọng để đảm bảo bạn có thông tin chính xác và hiện hành nhất. Bằng cách liên tục sử dụng nội dung file này, bạn có thể quản lý hiệu quả truy cập mạng và bảo mật cho các ứng dụng trên AWS, củng cố trạng thái bảo mật cloud tổng thể.

Các ví dụ sau giúp bạn lọc dải địa chỉ IP của AWS để lấy đúng thứ mình cần. Trên Linux, bạn có thể tải và dùng [công cụ jq](https://stedolan.github.io/jq/) để phân tích bản sao cục bộ của file JSON. [AWS Tools for Windows PowerShell](https://docs.aws.amazon.com/powershell/latest/userguide/) có một cmdlet, [Get-AWSPublicIpAddressRange](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-AWSPublicIpAddressRange.html), mà bạn có thể dùng để phân tích file JSON này. Để biết thêm thông tin, xem bài blog sau: [Querying the Public IP Address Ranges for AWS](https://aws.amazon.com/blogs/developer/querying-the-public-ip-address-ranges-for-aws/).

Để lấy file JSON, xem [Download the JSON file](04-05-00-aws-ip-ranges.md#aws-ip-download). Để biết thêm về cú pháp của file JSON, xem [Syntax for AWS IP address range JSON](04-05-02-aws-ip-syntax.md).

---

<a id="filter-ip-ranges-creation-date"></a>

## 1. Lấy ngày tạo file

**📘 Theo docs AWS**

Ví dụ sau lấy ngày tạo của `ip-ranges.json`.

**jq**

```
$ jq .createDate < ip-ranges.json

"2024-08-01-17-22-15"
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange -OutputPublicationDate

Thursday, August 1, 2024 9:22:35 PM
```

---

<a id="filter-ip-ranges-region"></a>

## 2. Lấy địa chỉ IP của một Region cụ thể

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IP của Region được chỉ định.

**jq**

```json
$ jq '.prefixes[] | select(.region=="us-east-1")' < ip-ranges.json

{
  "ip_prefix": "23.20.0.0/14",
  "region": "us-east-1",
  "network_border_group": "us-east-1",
  "service": "AMAZON"
},
{
  "ip_prefix": "50.16.0.0/15",
  "region": "us-east-1",
  "network_border_group": "us-east-1",
  "service": "AMAZON"
},
{
  "ip_prefix": "50.19.0.0/16",
  "region": "us-east-1",
  "network_border_group": "us-east-1",
  "service": "AMAZON"
},
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange -Region us-east-1

IpPrefix        Region      NetworkBorderGroup         Service
--------        ------       -------                   -------
23.20.0.0/14    us-east-1    us-east-1                 AMAZON
50.16.0.0/15    us-east-1    us-east-1                 AMAZON
50.19.0.0/16    us-east-1    us-east-1                 AMAZON
...
```

---

<a id="filter-ip-ranges-ipv4"></a>

## 3. Lấy tất cả địa chỉ IPv4

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IPv4.

**jq**

```
$ jq -r '.prefixes | .[].ip_prefix' < ip-ranges.json

23.20.0.0/14
27.0.0.0/22
43.250.192.0/24
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange | where {$_.IpAddressFormat -eq "Ipv4"} | select IpPrefix

IpPrefix
--------
23.20.0.0/14
27.0.0.0/22
43.250.192.0/24
...
```

---

<a id="filter-ip-ranges-ipv4-service"></a>

## 4. Lấy tất cả địa chỉ IPv4 của một dịch vụ cụ thể

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IPv4 của dịch vụ được chỉ định.

**jq**

```
$ jq -r '.prefixes[] | select(.service=="GLOBALACCELERATOR") | .ip_prefix' < ip-ranges.json

13.248.117.0/24
15.197.34.0/23
15.197.36.0/22
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange -ServiceKey GLOBALACCELERATOR | where {$_.IpAddressFormat -eq "Ipv4"} | select IpPrefix

IpPrefix
--------
13.248.117.0/24
15.197.34.0/23
15.197.36.0/22
...
```

---

<a id="filter-ip-ranges-ipv4-service-region"></a>

## 5. Lấy tất cả địa chỉ IPv4 của một dịch vụ cụ thể trong một Region cụ thể

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IPv4 của dịch vụ được chỉ định trong Region được chỉ định.

**jq**

```
$ jq -r '.prefixes[] | select(.region=="us-east-1") | select(.service=="GLOBALACCELERATOR") | .ip_prefix' < ip-ranges.json

13.248.124.0/24
99.82.166.0/24
99.82.171.0/24
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange -Region us-east-1 -ServiceKey GLOBALACCELERATOR | where {$_.IpAddressFormat -eq "Ipv4"} | select IpPrefix

IpPrefix
--------
13.248.117.0/24
99.82.166.0/24
99.82.171.0/24
...
```

---

<a id="filter-ip-ranges-ipv6"></a>

## 6. Lấy tất cả địa chỉ IPv6

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IPv6.

**jq**

```
$ jq -r '.ipv6_prefixes | .[].ipv6_prefix' < ip-ranges.json

2a05:d07c:2000::/40
2a05:d000:8000::/40
2406:dafe:2000::/40
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange | where {$_.IpAddressFormat -eq "Ipv6"} | select IpPrefix

IpPrefix
--------
2a05:d07c:2000::/40
2a05:d000:8000::/40
2406:dafe:2000::/40
...
```

---

<a id="filter-ip-ranges-ipv6-service"></a>

## 7. Lấy tất cả địa chỉ IPv6 của một dịch vụ cụ thể

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy các địa chỉ IPv6 của dịch vụ được chỉ định.

**jq**

```
$ jq -r '.ipv6_prefixes[] | select(.service=="GLOBALACCELERATOR") | .ipv6_prefix' < ip-ranges.json

2600:1f01:4874::/47
2600:1f01:4802::/47
2600:1f01:4860::/47
2600:9000:a800::/40
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange -ServiceKey GLOBALACCELERATOR | where {$_.IpAddressFormat -eq "Ipv6"} | select IpPrefix

IpPrefix
--------
2600:1f01:4874::/47
2600:1f01:4802::/47
2600:1f01:4860::/47
2600:9000:a800::/40
...
```

---

<a id="filter-ip-ranges-border-group"></a>

## 8. Lấy tất cả địa chỉ IP của một border group cụ thể

**📘 Theo docs AWS**

Ví dụ sau lọc file JSON để lấy tất cả địa chỉ IP của border group được chỉ định.

**jq**

```
$ jq -r '.prefixes[] | select(.network_border_group=="us-west-2-lax-1") | .ip_prefix' < ip-ranges.json
70.224.192.0/18
52.95.230.0/24
15.253.0.0/16
...
```

**PowerShell**

```
PS C:\> Get-AWSPublicIpAddressRange | where {$_.NetworkBorderGroup -eq "us-west-2-lax-1"} | select IpPrefix

IpPrefix
--------
70.224.192.0/18
52.95.230.0/24
15.253.0.0/16
...
```

**💡 Giải thích thêm**

- Mọi ví dụ đều theo một khuôn: lấy mảng `prefixes` (IPv4) hoặc `ipv6_prefixes` (IPv6), lọc bằng `select(.trường=="giá trị")`, rồi in ra `ip_prefix` hoặc `ipv6_prefix`. Muốn lọc theo nhiều điều kiện thì nối thêm `| select(...)` như ở mục 5.
