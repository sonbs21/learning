# Understand Networking Flexible Cost Allocation in your Cost and Usage Reports

> Nguồn: **Amazon VPC User Guide — Understand Networking Flexible Cost Allocation in your Cost and Usage Reports**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-cur.html>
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

Sau khi bạn liên kết policy với một tài nguyên và bật dữ liệu, các Cost and Usage Report có split cost allocation data sẽ chia nhỏ mức sử dụng của tài nguyên dùng chung. Báo cáo giữ một line item tổng cho tài nguyên dùng chung và thêm một line item được phân bổ cho mỗi tài nguyên đã tạo ra mức sử dụng, trong cùng các cột split cost allocation mà Amazon ECS và Amazon EKS dùng. Các báo cáo không có split cost allocation data không thay đổi. Việc chia nhỏ này không thay đổi tổng chi phí hay tài khoản bị tính phí cho mức sử dụng.

*AWS Data Exports User Guide* mô tả các cột split cost allocation, các networking cost allocation tag và cấu trúc của các line item:

- [Split cost allocation data for networking](https://docs.aws.amazon.com/cur/latest/userguide/split-cost-allocation-data.html#split-cost-allocation-data-networking) – Mức sử dụng, chi phí và tag được phân bổ xuất hiện thế nào trong báo cáo.
- [Example of split cost allocation data for networking](https://docs.aws.amazon.com/cur/latest/userguide/example-split-cost-allocation-data-networking.html) – Một ví dụ chi tiết phân bổ phí xử lý dữ liệu của NAT gateway cho các instance đã gửi traffic qua nó.

Để bật dữ liệu trong báo cáo, xem [Turning on the data in your Cost and Usage Reports](08-04-02-networking-flex-cost-allocation-work-with.md#networking-flex-cost-allocation-turn-on).
