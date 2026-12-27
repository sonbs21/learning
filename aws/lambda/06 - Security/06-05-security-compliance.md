# Compliance validation for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Compliance validation for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-compliance.html>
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

Các kiểm toán viên bên thứ ba đánh giá bảo mật và tuân thủ của AWS Lambda trong khuôn khổ nhiều chương trình tuân thủ của AWS. Chúng gồm SOC, PCI, FedRAMP, HIPAA và các chương trình khác.

Để xem danh sách các dịch vụ AWS thuộc phạm vi của từng chương trình tuân thủ cụ thể, xem [AWS services in scope by compliance program](https://aws.amazon.com/compliance/services-in-scope/). Để biết thông tin chung, xem [AWS compliance programs](https://aws.amazon.com/compliance/programs/).

Bạn có thể tải các báo cáo kiểm toán của bên thứ ba bằng AWS Artifact. Để biết thêm thông tin, xem [Downloading reports in AWS artifact](https://docs.aws.amazon.com/artifact/latest/ug/downloading-documents.html).

Trách nhiệm tuân thủ của bạn khi dùng Lambda được xác định bởi độ nhạy cảm của dữ liệu, mục tiêu tuân thủ của công ty, và luật cùng quy định hiện hành. Bạn có thể triển khai các biện pháp kiểm soát governance để đảm bảo các Lambda function của công ty đáp ứng yêu cầu tuân thủ. Để biết thêm thông tin, xem [Create a governance strategy for Lambda functions and layers](06-04-00-governance-concepts.md).

Để biết thông tin về cách AWS bảo vệ hạ tầng toàn cầu chạy Lambda, xem [Infrastructure security in AWS Lambda](06-07-security-infrastructure.md).

**💡 Giải thích thêm**

Lambda đạt một chứng nhận **không** có nghĩa ứng dụng của bạn tự động đạt chứng nhận đó. AWS chỉ chứng minh phần hạ tầng; phần code, dữ liệu và cấu hình do bạn chứng minh.
