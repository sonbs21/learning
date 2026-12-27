# Security in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Security in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Shared responsibility model*, *security of the cloud*, *security in the cloud* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bảo mật cloud tại AWS là ưu tiên cao nhất. Là khách hàng AWS, bạn được hưởng lợi từ kiến trúc data center và mạng được xây dựng để đáp ứng yêu cầu của những tổ chức nhạy cảm nhất về bảo mật.

Bảo mật là trách nhiệm chung giữa AWS và bạn. [Shared responsibility model](https://aws.amazon.com/compliance/shared-responsibility-model/) mô tả điều này là bảo mật *của* cloud và bảo mật *trong* cloud:

- **Security of the cloud** (bảo mật của cloud) – AWS chịu trách nhiệm bảo vệ hạ tầng chạy các AWS service trong AWS Cloud. AWS cũng cung cấp cho bạn các service mà bạn có thể dùng một cách an toàn. Các đơn vị kiểm toán bên thứ ba thường xuyên kiểm tra và xác minh hiệu quả bảo mật của AWS như một phần của [AWS compliance programs](https://aws.amazon.com/compliance/programs/). Để tìm hiểu các chương trình compliance áp dụng cho Amazon EC2 Auto Scaling, xem [AWS services in scope by compliance program](https://aws.amazon.com/compliance/services-in-scope/).
- **Security in the cloud** (bảo mật trong cloud) – Trách nhiệm của bạn được xác định bởi AWS service bạn dùng. Bạn cũng chịu trách nhiệm cho các yếu tố khác, bao gồm mức độ nhạy cảm của dữ liệu, yêu cầu của công ty bạn, và luật pháp, quy định hiện hành.

Tài liệu này giúp bạn hiểu cách áp dụng shared responsibility model khi dùng Amazon EC2 Auto Scaling. Các chủ đề sau cho bạn thấy cách cấu hình Amazon EC2 Auto Scaling để đáp ứng mục tiêu bảo mật và compliance. Bạn cũng học cách dùng các AWS service khác giúp bạn giám sát và bảo vệ tài nguyên Amazon EC2 Auto Scaling.

**💡 Giải thích thêm**

| | Security **of** the cloud | Security **in** the cloud |
|---|---|---|
| Ai chịu trách nhiệm | AWS | Bạn |
| Phạm vi | Hạ tầng chạy AWS service | Phụ thuộc service bạn dùng + độ nhạy cảm dữ liệu, yêu cầu công ty, luật |
| Được kiểm chứng bởi | Kiểm toán bên thứ ba (AWS compliance programs) | — |

---

## 1. Các trang con

- [12-01 — Infrastructure security in Amazon EC2 Auto Scaling](12-01-infrastructure-security.md)
- [12-02 — Resilience in Amazon EC2 Auto Scaling](12-02-disaster-recovery-resiliency.md)
- [12-03 — Data protection in Amazon EC2 Auto Scaling](12-03-00-ec2-auto-scaling-data-protection.md)
- [12-04 — Identity and Access Management for Amazon EC2 Auto Scaling](12-04-00-security-iam.md)
- [12-05 — Compliance validation for Amazon EC2 Auto Scaling](12-05-ec2-auto-scaling-compliance.md)
- [12-06 — Amazon EC2 Auto Scaling and interface VPC endpoints](12-06-ec2-auto-scaling-vpc-endpoints.md)
