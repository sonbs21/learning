# How Amazon VPC Route Server works

> Nguồn: **Amazon VPC User Guide — How Amazon VPC Route Server works**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-how-it-works.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Sơ đồ](#2-sơ-đồ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này giải thích cách Amazon VPC Route Server hoạt động và giúp bạn hiểu nó đạt khả năng chịu lỗi định tuyến cho các workload chạy trong subnet như thế nào.

---

<a id="route-server-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Cách Amazon VPC Route Server hoạt động:

1. Bạn cấu hình một thiết bị mạng (như một firewall chạy trên EC2 instance trong VPC) để dùng Amazon VPC Route Server.
1. Thiết bị mạng gặp sự cố.
1. Các route server endpoint phát hiện sự cố qua [BFD (Bidirectional Forwarding Detection)](https://en.wikipedia.org/wiki/Bidirectional_Forwarding_Detection) được cấu hình trên route server peer.
1. Các route server endpoint cập nhật route server để rút lại các route trong [Routing Information Base (RIB)](https://en.wikipedia.org/wiki/Routing_table) có next hop là thiết bị bị hỏng.
1. Route server tính [Forwarding Information Base (FIB)](https://en.wikipedia.org/wiki/Forwarding_information_base) từ RIB, chọn các route tốt nhất hiện có.
1. Route server cập nhật các route table đã cấu hình bằng các route từ FIB.
1. Toàn bộ traffic mới được chuyển tiếp tới thiết bị dự phòng.

---

<a id="route-server-diagrams"></a>

## 2. Sơ đồ

**📘 Theo docs AWS**

Sau đây là sơ đồ ví dụ về VPC route server với các route server endpoint được cấu hình cho thiết bị trong hai subnet.

![Thiết lập Amazon VPC Route Server cơ bản.](https://docs.aws.amazon.com/vpc/latest/userguide/images/route-server-main.png)

Lấy ví dụ trên làm nền, ví dụ dưới đây cho thấy một thiết kế chi tiết hơn, trong đó cả Device A và Device B quảng bá qua BGP rằng chúng có thể nhận mọi traffic có IP đích trong dải 192.0.0.0/24 (từ 192.0.0.0 đến 192.0.0.255). Thuộc tính MED (Multi-Exit Discriminator) bằng 0 cho route server biết Device A nên được ưu tiên hơn Device B. Route server nhận route và thuộc tính MED từ Device A, rồi cài route đó vào các subnet route table với network interface của Device A làm "next hop". Kết quả là mọi traffic trong subnet có IP đích thuộc dải 192.0.0.0/24 được gửi tới Device A. Device A sau đó xử lý traffic và gửi tiếp đi. Traffic trong một trong hai subnet (10.0.0.0/24 hoặc 10.0.1.0/24) hướng tới 192.0.0.0/24 sẽ được định tuyến tới Device A eni-abcd (10.0.0.1) làm next hop.

![Thiết lập Amazon VPC Route Server trước khi Device A gặp sự cố.](https://docs.aws.amazon.com/vpc/latest/userguide/images/route-server-failover-part-1.png)

Ví dụ cuối dưới đây cho thấy route server xử lý failover như thế nào. Thuộc tính MED cao hơn cho route server biết Device B ít được ưu tiên hơn Device A, nhưng nếu Device A eni-abcd (10.0.0.1) ngừng hoạt động, route server cập nhật các subnet route table, và traffic tới 192.0.0.0/24 được định tuyến tới Device B eni-efgh (10.0.1.1) làm next hop.

![Amazon VPC Route Server failover sang Device B.](https://docs.aws.amazon.com/vpc/latest/userguide/images/route-server-failover-part-2.png)

**💡 Giải thích thêm**

- **MED** càng **thấp** càng được ưu tiên: Device A (MED 0) là chính, Device B (MED cao hơn) là dự phòng.
