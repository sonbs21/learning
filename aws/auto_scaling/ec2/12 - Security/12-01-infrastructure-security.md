# Infrastructure security in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Infrastructure security in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/infrastructure-security.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *TLS*, *cipher suite*, *perfect forward secrecy (PFS)*, *VPC endpoint* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tài nguyên liên quan](#1-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Là một managed service, Amazon EC2 Auto Scaling được bảo vệ bởi bảo mật mạng toàn cầu của AWS. Để biết về các service bảo mật của AWS và cách AWS bảo vệ hạ tầng, xem [AWS Cloud Security](https://aws.amazon.com/security/). Để thiết kế môi trường AWS theo best practice về bảo mật hạ tầng, xem [Infrastructure Protection](https://docs.aws.amazon.com/wellarchitected/latest/security-pillar/infrastructure-protection.html) trong *Security Pillar AWS Well‐Architected Framework*.

Bạn dùng các API call do AWS công bố để truy cập Amazon EC2 Auto Scaling qua mạng. Client phải hỗ trợ:

- Transport Layer Security (TLS). AWS yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Cipher suite có perfect forward secrecy (PFS) như DHE (Ephemeral Diffie-Hellman) hoặc ECDHE (Elliptic Curve Ephemeral Diffie-Hellman). Hầu hết hệ thống hiện đại như Java 7 trở lên đều hỗ trợ các chế độ này.

Bạn cũng có thể dùng một virtual private cloud (VPC) endpoint cho Amazon EC2 Auto Scaling. Interface VPC endpoint cho phép tài nguyên Amazon VPC của bạn dùng địa chỉ IP private để truy cập Amazon EC2 Auto Scaling mà không phải đi ra internet công cộng. Để biết thêm, xem [Amazon EC2 Auto Scaling and interface VPC endpoints](12-06-ec2-auto-scaling-vpc-endpoints.md).

**💡 Giải thích thêm**

Yêu cầu đối với client gọi API Auto Scaling:

| Yêu cầu | Mức |
|---|---|
| TLS 1.2 | Bắt buộc |
| TLS 1.3 | Khuyến nghị |
| Cipher suite có PFS (DHE / ECDHE) | Bắt buộc (Java 7+ đã hỗ trợ) |

Muốn gọi API mà không đi qua internet công cộng → dùng interface VPC endpoint.

---

## 1. Tài nguyên liên quan

**📘 Theo docs AWS**

Để biết các tính năng cô lập traffic service do Amazon EC2 cung cấp, xem [Infrastructure security in Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/infrastructure-security.html) trong *Amazon EC2 User Guide*.
