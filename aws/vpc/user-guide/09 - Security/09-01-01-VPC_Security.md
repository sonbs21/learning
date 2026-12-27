# Ensure internetwork traffic privacy in Amazon VPC

> Nguồn: **Amazon VPC User Guide — Ensure internetwork traffic privacy in Amazon VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Security.html>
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

Amazon Virtual Private Cloud cung cấp các tính năng bạn có thể dùng để tăng cường và giám sát bảo mật cho virtual private cloud (VPC):

- **Security group**: Security group cho phép inbound và outbound traffic cụ thể ở mức tài nguyên (chẳng hạn EC2 instance). Khi khởi chạy instance, bạn có thể liên kết nó với một hoặc nhiều security group. Mỗi instance trong VPC có thể thuộc một tập security group khác nhau. Nếu bạn không chỉ định security group khi khởi chạy instance, instance tự động được liên kết với default security group của VPC. Để biết thêm thông tin, xem [Security groups](09-05-00-vpc-security-groups.md).
- **Network access control list (ACL)**: Network ACL cho phép hoặc từ chối inbound và outbound traffic cụ thể ở mức subnet. Để biết thêm thông tin, xem [Control subnet traffic with network access control lists](09-06-00-vpc-network-acls.md).
- **Flow log**: Flow log ghi lại thông tin về IP traffic đi tới và đi từ các network interface trong VPC. Bạn có thể tạo flow log cho một VPC, subnet hoặc một network interface riêng lẻ. Dữ liệu flow log được publish tới CloudWatch Logs hoặc Amazon S3, và giúp bạn chẩn đoán các quy tắc security group và network ACL quá chặt hoặc quá lỏng. Để biết thêm thông tin, xem [Logging IP traffic using VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md).
- **Traffic mirroring**: Bạn có thể sao chép network traffic từ một elastic network interface của Amazon EC2 instance. Sau đó bạn có thể gửi traffic tới các appliance bảo mật và giám sát out-of-band. Để biết thêm thông tin, xem [Traffic Mirroring Guide](https://docs.aws.amazon.com/vpc/latest/mirroring/).
