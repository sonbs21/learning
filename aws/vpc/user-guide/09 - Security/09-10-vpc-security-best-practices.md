# Security best practices for your VPC

> Nguồn: **Amazon VPC User Guide — Security best practices for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-security-best-practices.html>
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

Các best practice sau là hướng dẫn chung và không phải là một giải pháp bảo mật hoàn chỉnh. Vì các best practice này có thể không phù hợp hoặc không đủ cho môi trường của bạn, hãy xem chúng là các điểm cân nhắc hữu ích thay vì quy định bắt buộc.

- Khi thêm subnet vào VPC để chạy ứng dụng, hãy tạo chúng ở nhiều Availability Zone. Availability Zone là một hoặc nhiều trung tâm dữ liệu riêng biệt có nguồn điện, mạng và kết nối dự phòng trong một AWS Region. Dùng nhiều Availability Zone giúp ứng dụng production có tính sẵn sàng cao, chịu lỗi và mở rộng được.
- Dùng security group để kiểm soát traffic tới các EC2 instance trong subnet. Để biết thêm thông tin, xem [Security groups](09-05-00-vpc-security-groups.md).
- Dùng network ACL để kiểm soát inbound và outbound traffic ở mức subnet. Để biết thêm thông tin, xem [Control subnet traffic with network access control lists](09-06-00-vpc-network-acls.md).
- Quản lý quyền truy cập tài nguyên AWS trong VPC bằng identity federation, user và role của AWS Identity and Access Management (IAM). Để biết thêm thông tin, xem [Identity and access management for Amazon VPC](09-03-00-security-iam.md).
- Dùng VPC Flow Logs để giám sát IP traffic đi tới và đi từ một VPC, subnet hoặc network interface. Để biết thêm thông tin, xem [VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md).
- Dùng Network Access Analyzer để xác định truy cập mạng ngoài ý muốn tới các tài nguyên trong VPC. Để biết thêm thông tin, xem [Network Access Analyzer Guide](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/).
- Dùng AWS Network Firewall để giám sát và bảo vệ VPC bằng cách lọc inbound và outbound traffic. Để biết thêm thông tin, xem [AWS Network Firewall Guide](https://docs.aws.amazon.com/network-firewall/latest/developerguide/).
- Dùng Amazon GuardDuty để phát hiện các mối đe dọa tiềm ẩn với tài khoản, container, workload và dữ liệu trong môi trường AWS. Khả năng phát hiện mối đe dọa nền tảng gồm việc giám sát VPC flow log liên kết với các Amazon EC2 instance. Để biết thêm thông tin, xem [VPC Flow Logs](https://docs.aws.amazon.com/guardduty/latest/ug/guardduty_data-sources.html#guardduty_vpc) trong *Amazon GuardDuty User Guide*.

Để xem câu trả lời cho các câu hỏi thường gặp về bảo mật VPC, xem *Security and Filtering* trong [Amazon VPC FAQs](https://aws.amazon.com/vpc/faqs/).
