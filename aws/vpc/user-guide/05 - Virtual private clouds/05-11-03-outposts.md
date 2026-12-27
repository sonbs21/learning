# Subnets in AWS Outposts

> Nguồn: **Amazon VPC User Guide — Subnets in AWS Outposts**
> <https://docs.aws.amazon.com/vpc/latest/userguide/outposts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Outposts cung cấp cho bạn cùng hạ tầng phần cứng, dịch vụ, API và công cụ của AWS để xây dựng và chạy ứng dụng cả ở on-premises lẫn trên cloud. AWS Outposts phù hợp cho các workload cần truy cập với độ trễ thấp tới ứng dụng hoặc hệ thống on-premises, và cho các workload cần lưu trữ và xử lý dữ liệu tại chỗ. Để biết thêm về AWS Outposts, xem [AWS Outposts](https://aws.amazon.com/outposts/).

Một VPC trải trên tất cả các Availability Zone trong một AWS Region. Sau khi kết nối Outpost với Region mẹ, bạn có thể mở rộng bất kỳ VPC nào trong Region tới Outpost bằng cách tạo một subnet cho Outpost trong VPC đó.

Các quy tắc sau áp dụng cho AWS Outposts:

- Các subnet phải nằm trong một vị trí Outpost.
- Bạn tạo subnet cho một Outpost bằng cách chỉ định Amazon Resource Name (ARN) của Outpost khi tạo subnet.
- Outposts rack - Một local gateway xử lý kết nối mạng giữa VPC và các mạng on-premises. Để biết thêm thông tin, xem [Local gateways](https://docs.aws.amazon.com/outposts/latest/userguide/outposts-local-gateways.html) trong *AWS Outposts User Guide for Outposts rack*.
- Outposts server - Một local network interface xử lý kết nối mạng giữa VPC và các mạng on-premises. Để biết thêm thông tin, xem [Local network interfaces](https://docs.aws.amazon.com/outposts/latest/server-userguide/local-network-interface.html) trong *AWS Outposts User Guide for Outposts servers*.
- Theo mặc định, mọi subnet bạn tạo trong VPC, gồm cả subnet cho Outposts, được liên kết ngầm định với main route table của VPC. Hoặc, bạn có thể liên kết tường minh một route table tùy chỉnh với các subnet trong VPC và đặt local gateway làm target next-hop cho mọi traffic có đích là mạng on-premises.

![Một VPC với các Availability Zone và một Outpost.](https://docs.aws.amazon.com/vpc/latest/userguide/images/region-with-outpost.png)

**💡 Giải thích thêm**

| Vị trí | Ở đâu | Dùng khi |
| --- | --- | --- |
| Outposts | Phần cứng AWS đặt tại cơ sở của bạn | Cần độ trễ thấp tới hệ thống on-premises, hoặc xử lý dữ liệu tại chỗ |

- Điểm chung với một subnet thông thường: vẫn thuộc VPC trong Region mẹ, vẫn dùng route table. Khác ở chỗ đường về mạng on-premises đi qua **local gateway** (rack) hoặc **local network interface** (server).
