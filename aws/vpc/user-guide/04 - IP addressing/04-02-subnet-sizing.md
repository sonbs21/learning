# Subnet CIDR blocks

> Nguồn: **Amazon VPC User Guide — Subnet CIDR blocks**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-sizing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kích thước subnet với IPv4](#1-kích-thước-subnet-với-ipv4)
2. [Kích thước subnet với IPv6](#2-kích-thước-subnet-với-ipv6)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Địa chỉ IP của subnet được biểu diễn bằng ký pháp Classless Inter-Domain Routing (CIDR). CIDR block của một subnet có thể trùng với CIDR block của VPC (để tạo một subnet duy nhất trong VPC), hoặc là một tập con của CIDR block của VPC (để tạo nhiều subnet trong VPC).

Nếu bạn tạo nhiều hơn một subnet trong VPC, CIDR block của các subnet không được chồng lấn.

Ví dụ, nếu bạn tạo VPC với CIDR block `10.0.0.0/24`, nó hỗ trợ 256 địa chỉ IP. Bạn có thể chia CIDR block này thành hai subnet, mỗi subnet hỗ trợ 128 địa chỉ IP. Một subnet dùng CIDR block `10.0.0.0/25` (cho các địa chỉ `10.0.0.0` - `10.0.0.127`) và subnet kia dùng CIDR block `10.0.0.128/25` (cho các địa chỉ `10.0.0.128` - `10.0.0.255`).

![Một VPC có CIDR block 10.0.0.0/24 được chia thành hai subnet.](https://docs.aws.amazon.com/vpc/latest/userguide/images/subnet-cidrs.png)

Trên internet có các công cụ giúp bạn tính và tạo CIDR block IPv4 và IPv6 cho subnet. Bạn có thể tìm công cụ phù hợp bằng các từ khóa như 'subnet calculator' hoặc 'CIDR calculator'. Nhóm kỹ thuật mạng của bạn cũng có thể giúp xác định các CIDR block IPv4 và IPv6 cần chỉ định cho subnet.

---

<a id="subnet-sizing-ipv4"></a>

## 1. Kích thước subnet với IPv4

**📘 Theo docs AWS**

Kích thước IPv4 CIDR block được phép cho một subnet nằm giữa netmask `/28` và netmask `/16`. Bốn địa chỉ IP đầu tiên và địa chỉ IP cuối cùng trong CIDR block của mỗi subnet không dành cho bạn sử dụng, và không thể gán cho một tài nguyên như EC2 instance. Ví dụ, trong một subnet có CIDR block `10.0.0.0/24`, năm địa chỉ IP sau được dành riêng:

- 10.0.0.0: Địa chỉ mạng (network address).
- 10.0.0.1: AWS dành riêng cho VPC router.
- 10.0.0.2: AWS dành riêng. Địa chỉ IP của DNS server là địa chỉ đầu của dải mạng VPC cộng hai. Với các VPC có nhiều CIDR block, địa chỉ IP của DNS server nằm trong CIDR chính. AWS cũng dành riêng địa chỉ đầu cộng hai của mỗi dải subnet, cho mọi CIDR block trong VPC. Để biết thêm thông tin, xem [Amazon DNS server](../05%20-%20Virtual%20private%20clouds/05-08-01-AmazonDNS-concepts.md#AmazonDNS).
- 10.0.0.3: AWS dành riêng để dùng trong tương lai.
- 10.0.0.255: Địa chỉ broadcast của mạng. AWS không hỗ trợ broadcast trong VPC, vì vậy địa chỉ này được dành riêng.

Nếu bạn tạo subnet bằng công cụ dòng lệnh hoặc Amazon EC2 API, CIDR block tự động được sửa về dạng chuẩn (canonical). Ví dụ, nếu bạn chỉ định 100.68.0.18/18 cho CIDR block, AWS tạo CIDR block 100.68.0.0/18.

Nếu bạn mang một dải địa chỉ IPv4 lên AWS bằng [BYOIP](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html), bạn có thể dùng mọi địa chỉ IP trong dải, kể cả địa chỉ đầu tiên (địa chỉ mạng) và địa chỉ cuối cùng (địa chỉ broadcast).

**💡 Giải thích thêm**

- Số địa chỉ dùng được = kích thước block **trừ 5**. Subnet `/24` có 256 − 5 = 251; subnet nhỏ nhất `/28` có 16 − 5 = 11.

---

<a id="subnet-sizing-ipv6"></a>

## 2. Kích thước subnet với IPv6

**📘 Theo docs AWS**

Nếu đã liên kết một IPv6 CIDR block với VPC, bạn có thể liên kết một IPv6 CIDR block với một subnet đang có trong VPC, hoặc khi tạo subnet mới. Độ dài netmask IPv6 có thể dùng nằm giữa `/44` và `/64` theo bước nhảy `/4`.

Trên internet có các công cụ giúp bạn tính và tạo IPv6 CIDR block cho subnet. Bạn có thể tìm công cụ phù hợp bằng các từ khóa như 'IPv6 subnet calculator' hoặc 'IPv6 CIDR calculator'. Nhóm kỹ thuật mạng của bạn cũng có thể giúp xác định các IPv6 CIDR block cần chỉ định cho subnet.

Bốn địa chỉ IPv6 đầu tiên và địa chỉ IPv6 cuối cùng trong CIDR block của mỗi subnet không dành cho bạn sử dụng, và không thể gán cho EC2 instance. Ví dụ, trong một subnet có CIDR block `2001:db8:1234:1a00/64`, năm địa chỉ IP sau được dành riêng:

- `2001:db8:1234:1a00::`
- `2001:db8:1234:1a00::1`: AWS dành riêng cho VPC router.
- `2001:db8:1234:1a00::2`
- `2001:db8:1234:1a00::3`
- `2001:db8:1234:1a00:ffff:ffff:ffff:ffff`

Ngoài địa chỉ IP mà AWS dành riêng cho VPC router trong ví dụ trên, các địa chỉ IPv6 sau được dành riêng cho VPC router mặc định:

- Một địa chỉ IPv6 link-local thuộc dải FE80::/10, tạo ra bằng EUI-64. Để biết thêm về địa chỉ link-local, xem [Link-local address](https://en.wikipedia.org/wiki/Link-local_address).
- Địa chỉ IPv6 link-local `FE80:ec2::1`.

Nếu cần giao tiếp với VPC router qua IPv6, bạn có thể cấu hình ứng dụng giao tiếp với bất kỳ địa chỉ nào phù hợp nhất với nhu cầu của mình.
