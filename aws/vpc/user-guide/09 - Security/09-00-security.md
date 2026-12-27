# Managing security responsibilities for Amazon Virtual Private Cloud

> Nguồn: **Amazon VPC User Guide — Managing security responsibilities for Amazon Virtual Private Cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security.html>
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

Bảo mật cloud tại AWS là ưu tiên cao nhất. Là khách hàng của AWS, bạn được hưởng lợi từ kiến trúc trung tâm dữ liệu và mạng được xây để đáp ứng yêu cầu của các tổ chức nhạy cảm nhất về bảo mật.

Bảo mật là trách nhiệm chung giữa AWS và bạn. [Shared responsibility model](https://aws.amazon.com/compliance/shared-responsibility-model/) mô tả điều này là bảo mật *của* cloud (security *of* the cloud) và bảo mật *trong* cloud (security *in* the cloud):

- **Security of the cloud** – AWS chịu trách nhiệm bảo vệ hạ tầng chạy các dịch vụ AWS trong AWS Cloud. AWS cũng cung cấp cho bạn các dịch vụ mà bạn có thể dùng một cách an toàn. Các kiểm toán viên bên thứ ba thường xuyên kiểm tra và xác minh hiệu quả bảo mật của AWS trong khuôn khổ [AWS Compliance Programs](https://aws.amazon.com/compliance/programs/). Để biết về các chương trình tuân thủ áp dụng cho Amazon Virtual Private Cloud, xem [AWS Services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/).
- **Security in the cloud** – Trách nhiệm của bạn được quyết định bởi dịch vụ AWS bạn dùng. Bạn cũng chịu trách nhiệm về các yếu tố khác, gồm độ nhạy cảm của dữ liệu, yêu cầu của công ty, và luật và quy định hiện hành.

Tài liệu này giúp bạn hiểu cách áp dụng shared responsibility model khi dùng Amazon VPC. Các chủ đề sau cho bạn biết cách cấu hình Amazon VPC để đáp ứng mục tiêu bảo mật và tuân thủ. Bạn cũng tìm hiểu cách dùng các dịch vụ AWS khác giúp giám sát và bảo vệ tài nguyên Amazon VPC.

**Các chủ đề**

- [Ensure data protection in Amazon Virtual Private Cloud](09-01-00-data-protection.md)
- [Enforce VPC encryption in transit](09-02-vpc-encryption-controls.md)
- [Identity and access management for Amazon VPC](09-03-00-security-iam.md)
- [Infrastructure security in Amazon VPC](09-04-infrastructure-security.md)
- [Control traffic to your AWS resources using security groups](09-05-00-vpc-security-groups.md)
- [Control subnet traffic with network access control lists](09-06-00-vpc-network-acls.md)
- [Resilience in Amazon Virtual Private Cloud](09-07-disaster-recovery-resiliency.md)
- [Compliance validation for Amazon Virtual Private Cloud](09-08-VPC-compliance.md)
- [Block public access to VPCs and subnets](09-09-00-security-vpc-bpa.md)
- [Security best practices for your VPC](09-10-vpc-security-best-practices.md)
