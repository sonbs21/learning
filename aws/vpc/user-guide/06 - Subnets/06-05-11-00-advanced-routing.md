# Advanced routing in your VPC

> Nguồn: **Amazon VPC User Guide — Advanced routing in your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/advanced-routing.html>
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

Cấu hình các kịch bản định tuyến nâng cao cho VPC. Phần này trình bày cả hai cách tiếp cận, định tuyến tĩnh và định tuyến động, để quản lý luồng traffic:

- **Static ingress routing**: Cấu hình static route để chuyển inbound internet traffic có đích là các address pool BYOIP (Bring Your Own IP) của bạn tới những network interface cụ thể trong VPC.
- **Dynamic routing với VPC Route Server:** Dùng định tuyến động dựa trên BGP để tự động cập nhật route table của VPC và của internet gateway, mang lại khả năng chịu lỗi và tự động failover cho workload.

**Các chủ đề**

- [Route internet traffic to a single network interface](06-05-11-01-igw-ingress-routing.md)
- [Dynamic routing in your VPC using VPC Route Server](06-05-11-02-00-dynamic-routing-route-server.md)
