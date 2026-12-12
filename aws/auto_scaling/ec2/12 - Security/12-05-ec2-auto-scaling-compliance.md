# Compliance validation for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Compliance validation for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-compliance.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Compliance program*, *regulated workload*, *AWS Artifact*, *PCI DSS* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tuân thủ PCI DSS](#1-tuân-thủ-pci-dss)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trải nghiệm đăng ký AWS mới của chúng tôi không được thiết kế cho regulated workload (workload chịu quy định pháp lý). Nếu bạn đang dùng trải nghiệm đăng ký AWS mới nhưng muốn dùng AWS cho regulated workload, bạn có thể [sign up for AWS (advanced)](https://docs.aws.amazon.com/accounts/latest/reference/getting-started.html) hoặc [activate advanced features](https://docs.aws.amazon.com/accounts/latest/reference/activate-advanced-features.html) cho môi trường AWS của mình.

Để biết một AWS service có nằm trong phạm vi của một compliance program cụ thể hay không, xem [AWS services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/) và chọn compliance program bạn quan tâm. Để có thông tin chung, xem [AWS Compliance Programs](https://aws.amazon.com/compliance/programs/).

Bạn có thể tải các báo cáo audit của bên thứ ba bằng AWS Artifact. Để biết thêm, xem [Downloading Reports in AWS Artifact](https://docs.aws.amazon.com/artifact/latest/ug/downloading-documents.html).

Trách nhiệm tuân thủ của bạn khi dùng AWS service được quyết định bởi mức độ nhạy cảm của dữ liệu, mục tiêu tuân thủ của công ty bạn, cùng các luật và quy định áp dụng. Để biết thêm về trách nhiệm tuân thủ của bạn khi dùng AWS service, xem [AWS Security Documentation](https://docs.aws.amazon.com/security/).

**💡 Giải thích thêm**

- Trang này không tự liệt kê chứng nhận; nó chỉ ra nơi tra cứu: danh sách service theo compliance program, và AWS Artifact để tải báo cáo audit.
- Phần trách nhiệm tuân thủ thuộc về bạn phụ thuộc vào dữ liệu, mục tiêu của công ty và luật áp dụng.

---

## 1. Tuân thủ PCI DSS

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling hỗ trợ việc xử lý, lưu trữ và truyền dữ liệu thẻ tín dụng bởi merchant hoặc nhà cung cấp dịch vụ, và đã được xác nhận là tuân thủ Payment Card Industry (PCI) Data Security Standard (DSS). Để biết thêm về PCI DSS, bao gồm cách yêu cầu một bản AWS PCI Compliance Package, xem [PCI DSS Level 1](https://aws.amazon.com/compliance/pci-dss-level-1-faqs/).

Để biết cách đạt tuân thủ PCI DSS cho workload AWS của bạn, tham khảo hướng dẫn tuân thủ sau:

- [Payment Card Industry Data Security Standard (PCI DSS) 3.2.1 on AWS](https://docs.aws.amazon.com/whitepapers/latest/pci-dss-3-2-1-on-aws/pci-dss-3-2-1-on-aws.html)
