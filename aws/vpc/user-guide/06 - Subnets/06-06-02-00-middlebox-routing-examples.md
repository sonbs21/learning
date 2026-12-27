# Middlebox scenarios

> Nguồn: **Amazon VPC User Guide — Middlebox scenarios**
> <https://docs.aws.amazon.com/vpc/latest/userguide/middlebox-routing-examples.html>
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

Amazon Virtual Private Cloud (VPC) cung cấp nhiều khả năng mạng cho phép bạn tùy biến và kiểm soát việc định tuyến traffic trong mạng ảo. Một trong số đó là middlebox routing wizard, cho phép kiểm soát chi tiết đường định tuyến của traffic đi vào hoặc rời VPC.

Nếu cần chuyển hướng traffic tới một security appliance, load balancer hoặc thiết bị mạng khác để kiểm tra, giám sát hoặc tối ưu, middlebox routing wizard có thể đơn giản hóa quá trình này. Wizard tự động tạo các route table và route (hop) cần thiết để chuyển hướng traffic chỉ định theo nhu cầu, loại bỏ công sức thủ công khi thiết lập các cấu hình định tuyến phức tạp.

Middlebox routing wizard hỗ trợ nhiều kịch bản khác nhau. Ví dụ, bạn có thể dùng nó để kiểm tra traffic có đích là một subnet cụ thể, cấu hình định tuyến và kiểm tra traffic qua middlebox trên toàn VPC, hoặc kiểm tra có chọn lọc traffic giữa các subnet cụ thể. Khả năng kiểm soát chi tiết này cho phép bạn triển khai các chính sách bảo mật nâng cao, giám sát mạng tập trung hoặc tối ưu hiệu năng của các ứng dụng trên cloud.

Các ví dụ sau mô tả các kịch bản cho middlebox routing wizard.

**Các chủ đề**

- [Inspect traffic destined for a subnet](06-06-02-01-internet-gateway-subnet.md)
- [Configure middlebox traffic routing and inspection in a VPC](06-06-02-02-gwlb-route.md)
- [Inspect traffic between subnets](06-06-02-03-intra-vpc-route.md)
