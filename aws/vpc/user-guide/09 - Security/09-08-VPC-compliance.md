# Compliance validation for Amazon Virtual Private Cloud

> Nguồn: **Amazon VPC User Guide — Compliance validation for Amazon Virtual Private Cloud**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC-compliance.html>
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

Trải nghiệm đăng ký AWS mới không được thiết kế cho các workload chịu quy định quản lý (regulated workload). Nếu đang dùng trải nghiệm đăng ký AWS mới nhưng muốn dùng AWS cho regulated workload, bạn có thể [đăng ký AWS (advanced)](https://docs.aws.amazon.com/accounts/latest/reference/getting-started.html) hoặc [kích hoạt các tính năng nâng cao](https://docs.aws.amazon.com/accounts/latest/reference/activate-advanced-features.html) cho môi trường AWS của mình.

Để biết một dịch vụ AWS có thuộc phạm vi của các chương trình tuân thủ cụ thể hay không, xem [AWS services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/) và chọn chương trình tuân thủ bạn quan tâm. Để biết thông tin chung, xem [AWS Compliance Programs](https://aws.amazon.com/compliance/programs/).

Bạn có thể tải báo cáo kiểm toán của bên thứ ba bằng AWS Artifact. Để biết thêm thông tin, xem [Downloading Reports in AWS Artifact](https://docs.aws.amazon.com/artifact/latest/ug/downloading-documents.html).

Trách nhiệm tuân thủ của bạn khi dùng dịch vụ AWS được quyết định bởi độ nhạy cảm của dữ liệu, mục tiêu tuân thủ của công ty, và luật và quy định hiện hành. Để biết thêm về trách nhiệm tuân thủ khi dùng dịch vụ AWS, xem [AWS Security Documentation](https://docs.aws.amazon.com/security/).
