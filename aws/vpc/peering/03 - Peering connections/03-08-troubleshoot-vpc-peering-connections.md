# Troubleshoot a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Troubleshoot a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/troubleshoot-vpc-peering-connections.html>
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

Nếu bạn gặp khó khăn khi kết nối tới một tài nguyên trong một VPC từ một tài nguyên trong VPC peer, hãy làm như sau:

- Với từng tài nguyên trong từng VPC, kiểm tra rằng route table của subnet chứa nó có một route gửi lưu lượng dành cho VPC peer tới VPC peering connection. Điều này đảm bảo lưu lượng mạng đi được giữa hai VPC. Để biết thêm thông tin, xem [Update route tables](03-03-vpc-peering-routing.md).
- Với các EC2 instance liên quan, kiểm tra rằng security group của những instance đó cho phép lưu lượng inbound và outbound với VPC peer. Các quy tắc security group kiểm soát lưu lượng nào được phép truy cập EC2 instance của bạn. Để biết thêm thông tin, xem [Reference peer security groups](03-04-vpc-peering-security-groups.md).
- Kiểm tra rằng network ACL của các subnet chứa tài nguyên của bạn cho phép lưu lượng cần thiết từ VPC peer. Network ACL là một lớp bảo mật bổ sung, lọc lưu lượng ở mức subnet.

Nếu vẫn gặp vấn đề, bạn có thể dùng Reachability Analyzer. Reachability Analyzer có thể giúp xác định thành phần cụ thể, dù là route table, security group hay network ACL, đang gây ra vấn đề kết nối giữa hai VPC. Để biết thêm thông tin, xem [Reachability Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/reachability/).

Kiểm tra kỹ cấu hình mạng của VPC là chìa khóa để khắc phục và giải quyết mọi vấn đề về VPC peering connection mà bạn có thể gặp.
