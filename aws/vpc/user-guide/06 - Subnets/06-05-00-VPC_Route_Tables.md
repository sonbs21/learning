# Configure route tables

> Nguồn: **Amazon VPC User Guide — Configure route tables**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Route_Tables.html>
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

*Route table* đóng vai trò điều phối traffic cho virtual private cloud (VPC). Mỗi route table chứa một tập các quy tắc, gọi là *route*, xác định network traffic từ subnet hoặc gateway được chuyển tới đâu. Khi bạn tạo VPC, AWS cũng tạo main route table cho VPC đó. Bạn có thể tạo thêm route table cho VPC để kiểm soát chi tiết hơn các đường đi mạng của VPC.

Bạn có thể dùng route table để chỉ định VPC giao tiếp được với những mạng nào, chẳng hạn các VPC khác hoặc mạng on-premises. Mỗi route chỉ định một destination (CIDR block hoặc prefix list) và một target (chẳng hạn internet gateway, NAT gateway, VPC peering connection hoặc kết nối VPN). Traffic được định tuyến tới target dựa trên địa chỉ IP đích của nó. Route table cho phép bạn tạo các kiến trúc mạng phức tạp gồm public subnet, private subnet, VPN-only subnet và isolated subnet.

**Các chủ đề**

- [Route table concepts](06-05-01-RouteTables.md)
- [Subnet route tables](06-05-02-subnet-route-tables.md)
- [Gateway route tables](06-05-03-gateway-route-tables.md)
- [Route priority](06-05-04-route-tables-priority.md)
- [Example routing options](06-05-05-route-table-options.md)
- [Create a route table and routes](06-05-06-create-vpc-route-table.md)
- [Manage subnet route tables](06-05-07-WorkWithRouteTables.md)
- [Replace the main route table](06-05-08-Route_Replacing_Main_Table.md)
- [Associate a route table with a gateway](06-05-09-associate-route-table-gateway.md)
- [Replace or restore the target for a local route](06-05-10-replace-local-route-target.md)
- [Advanced routing](06-05-11-00-advanced-routing.md)
- [Troubleshoot reachability issues](06-05-12-route-table-routes-troubleshoot.md)
