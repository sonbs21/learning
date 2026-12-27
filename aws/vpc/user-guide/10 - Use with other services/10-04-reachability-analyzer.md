# Troubleshoot reachability issues using Reachability Analyzer

> Nguồn: **Amazon VPC User Guide — Troubleshoot reachability issues using Reachability Analyzer**
> <https://docs.aws.amazon.com/vpc/latest/userguide/reachability-analyzer.html>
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

Reachability Analyzer là một công cụ phân tích cấu hình tĩnh. Dùng Reachability Analyzer để phân tích và gỡ lỗi khả năng kết nối mạng giữa hai tài nguyên trong VPC. Reachability Analyzer cho ra chi tiết từng chặng (hop-by-hop) của đường đi ảo giữa các tài nguyên này khi chúng kết nối được với nhau, và xác định thành phần gây chặn trong trường hợp ngược lại.

Bạn có thể dùng Reachability Analyzer để phân tích khả năng kết nối giữa các tài nguyên sau:

- Instance
- Internet gateway
- Network interface
- Transit gateway
- Transit gateway attachment
- VPC endpoint service
- VPC endpoint
- VPC peering connection
- VPN gateway

Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).
