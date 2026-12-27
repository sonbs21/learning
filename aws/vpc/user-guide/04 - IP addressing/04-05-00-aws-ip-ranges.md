# AWS IP address ranges

> Nguồn: **Amazon VPC User Guide — AWS IP address ranges**
> <https://docs.aws.amazon.com/vpc/latest/userguide/aws-ip-ranges.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tải file JSON](#1-tải-file-json)
2. [Kiểm soát traffic đi ra (egress)](#2-kiểm-soát-traffic-đi-ra-egress)
3. [Geolocation feed](#3-geolocation-feed)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS công bố các dải địa chỉ IP hiện hành của mình ở định dạng JSON. Với thông tin này, bạn có thể nhận biết traffic đến từ AWS. Bạn cũng có thể dùng thông tin này để cho phép hoặc từ chối traffic đến hoặc đi từ một số dịch vụ AWS.

**Các điểm cần cân nhắc**

- AWS công bố dải địa chỉ IP của những dịch vụ mà khách hàng thường dùng để lọc traffic đi ra (egress filtering). AWS không công bố dải địa chỉ IP của mọi dịch vụ.
- Các dịch vụ dùng dải địa chỉ IP của mình để giao tiếp với các dịch vụ khác hoặc với mạng của khách hàng.
- Các dải địa chỉ IP bạn mang lên AWS qua bring your own IP addresses (BYOIP) không có trong file `.json`. Để biết thêm thông tin, xem [Advertise your address range through AWS](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/byoip-onboard.html#byoip-advertise) trong *Amazon EC2 User Guide*.

Một số dịch vụ công bố dải địa chỉ bằng AWS-managed prefix list. Để biết thêm thông tin, xem [Available AWS-managed prefix lists](04-04-02-working-with-aws-managed-prefix-lists.md#available-aws-managed-prefix-lists).

**Các chủ đề**

- [Find address ranges](04-05-01-aws-ip-work-with.md)
- [Syntax](04-05-02-aws-ip-syntax.md)
- [Subscribe to notifications](04-05-03-subscribe-notifications.md)

---

<a id="aws-ip-download"></a>

## 1. Tải file JSON

**📘 Theo docs AWS**

Để xem các dải địa chỉ hiện hành, hãy tải [ip-ranges.json](https://ip-ranges.amazonaws.com/ip-ranges.json). Để giữ lịch sử, hãy lưu các phiên bản kế tiếp của file JSON trên máy tính của bạn. Để biết có thay đổi nào kể từ lần lưu gần nhất hay không, kiểm tra thời điểm công bố trong file hiện hành và so với thời điểm công bố trong file bạn lưu lần trước.

Sau đây là một lệnh **curl** ví dụ, lưu file JSON vào thư mục hiện tại.

```
curl -O https://ip-ranges.amazonaws.com/ip-ranges.json
```

Nếu bạn truy cập file này bằng chương trình, bạn có trách nhiệm đảm bảo ứng dụng chỉ tải file sau khi đã xác minh thành công TLS certificate mà server đưa ra.

Để nhận thông báo khi file JSON được cập nhật, xem [AWS IP address ranges notifications](04-05-03-subscribe-notifications.md).

---

<a id="aws-ip-egress-control"></a>

## 2. Kiểm soát traffic đi ra (egress)

**📘 Theo docs AWS**

Để cho phép các tài nguyên bạn đã tạo bằng một dịch vụ AWS chỉ truy cập các dịch vụ AWS khác, bạn có thể dùng thông tin dải địa chỉ IP trong file ip-ranges.json để lọc traffic đi ra. Hãy đảm bảo các quy tắc security group cho phép outbound traffic tới các CIDR block trong danh sách AMAZON. Có [quota cho security group](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-security-groups). Tùy vào số lượng dải địa chỉ IP trong mỗi Region, bạn có thể cần nhiều security group cho mỗi Region.

> **Lưu ý**
>
> Một số dịch vụ AWS được xây trên EC2 và dùng không gian địa chỉ IP của EC2. Nếu bạn chặn traffic tới không gian địa chỉ IP của EC2, bạn cũng chặn traffic tới các dịch vụ không phải EC2 này.

---

<a id="aws-ip-geo-ip-feed"></a>

## 3. Geolocation feed

**📘 Theo docs AWS**

Các dải địa chỉ IP trong `ip-ranges.json` được xếp theo AWS Region. Tuy nhiên, một Local Zone không nằm cùng vị trí địa lý với Region mẹ của nó. Dữ liệu định vị địa lý công bố trong [geo-ip-feed.csv](https://ip-ranges.amazonaws.com/geo-ip-feed.csv) có tính đến các Local Zone. Dữ liệu này tuân theo [RFC 8805](https://datatracker.ietf.org/doc/html/rfc8805).
