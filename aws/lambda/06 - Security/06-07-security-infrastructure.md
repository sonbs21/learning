# Infrastructure security in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Infrastructure security in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-infrastructure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Là một dịch vụ được quản lý, AWS Lambda được bảo vệ bởi bảo mật mạng toàn cầu của AWS. Để biết thông tin về các dịch vụ bảo mật của AWS và cách AWS bảo vệ hạ tầng, xem [AWS Cloud Security](https://aws.amazon.com/security/). Để thiết kế môi trường AWS theo các thực hành tốt nhất về bảo mật hạ tầng, xem [Infrastructure Protection](https://docs.aws.amazon.com/wellarchitected/latest/security-pillar/infrastructure-protection.html) trong *Security Pillar AWS Well‐Architected Framework*.

Bạn dùng các lời gọi API do AWS công bố để truy cập Lambda qua mạng. Client phải hỗ trợ:

- Transport Layer Security (TLS). Chúng tôi yêu cầu TLS 1.2 và khuyến nghị TLS 1.3.
- Các cipher suite có perfect forward secrecy (PFS) như DHE (Ephemeral Diffie-Hellman) hoặc ECDHE (Elliptic Curve Ephemeral Diffie-Hellman). Hầu hết hệ thống hiện đại như Java 7 trở lên hỗ trợ các chế độ này.

**💡 Giải thích thêm**

Với *perfect forward secrecy*, mỗi phiên kết nối dùng một key riêng. Nếu sau này private key của server bị lộ, dữ liệu đã truyền trước đó vẫn không giải mã được.

Nếu bạn dùng AWS SDK for Java 2.x trên một phiên bản Java còn được hỗ trợ, bạn không cần cấu hình gì thêm cho phần này.
