# Security in AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Security in AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-security.html>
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

Chương này trình bày về bảo mật, quản trị (governance) và tuân thủ (compliance) cho AWS Lambda. Hướng dẫn về bảo vệ dữ liệu, tuân thủ, khả năng phục hồi và bảo mật hạ tầng áp dụng cho mọi loại compute của Lambda. Kiểm soát truy cập và mã hóa có chi tiết riêng theo từng loại compute: với Lambda Web Functions, xem [Lambda Web Function permissions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-permissions.html), [Lambda Web Function endpoint access control](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-endpoint-access-control.html) và [Encryption at rest for Web Functions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-encryption.html); với Lambda MicroVMs, xem [Security and permissions](https://docs.aws.amazon.com/lambda/latest/dg/microvms-security.html). Các chủ đề còn lại trong chương này mô tả Lambda Event Functions.

Bảo mật đám mây tại AWS là ưu tiên cao nhất. Là khách hàng của AWS, bạn được hưởng lợi từ kiến trúc trung tâm dữ liệu và mạng được xây dựng để đáp ứng yêu cầu của những tổ chức nhạy cảm nhất về bảo mật.

Bảo mật là trách nhiệm chung giữa AWS và bạn. [Mô hình trách nhiệm chung](https://aws.amazon.com/compliance/shared-responsibility-model/) mô tả điều này là bảo mật *của* đám mây và bảo mật *trong* đám mây:

- **Bảo mật của đám mây** – AWS chịu trách nhiệm bảo vệ hạ tầng chạy các dịch vụ AWS trong AWS Cloud. AWS cũng cung cấp cho bạn các dịch vụ mà bạn có thể dùng một cách an toàn. Các kiểm toán viên bên thứ ba thường xuyên kiểm tra và xác minh hiệu quả bảo mật của chúng tôi trong khuôn khổ [các chương trình tuân thủ của AWS](https://aws.amazon.com/compliance/programs/). Để tìm hiểu các chương trình tuân thủ áp dụng cho AWS Lambda, xem [AWS services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/).
- **Bảo mật trong đám mây** – Trách nhiệm của bạn được xác định bởi dịch vụ AWS mà bạn dùng. Bạn cũng chịu trách nhiệm về các yếu tố khác, gồm độ nhạy cảm của dữ liệu, yêu cầu của công ty, và luật cùng quy định hiện hành.

Tài liệu này giúp bạn hiểu cách áp dụng mô hình trách nhiệm chung khi dùng Lambda. Các chủ đề sau cho bạn thấy cách cấu hình Lambda để đáp ứng mục tiêu bảo mật và tuân thủ. Bạn cũng tìm hiểu cách dùng các dịch vụ AWS khác giúp giám sát và bảo mật tài nguyên Lambda. Các chủ đề gồm [xác thực tuân thủ](06-05-security-compliance.md), [bảo vệ dữ liệu](06-01-00-security-dataprotection.md), [quản lý định danh và truy cập](06-03-00-security-iam.md), [interface VPC endpoint](06-08-security-public-endpoints.md) và [khả năng phục hồi](06-06-security-resilience.md).

Để biết thêm về việc áp dụng các nguyên tắc bảo mật cho ứng dụng Lambda, xem [Security](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/security-ops) trên Serverless Land.

**Các trang con**

- [Data protection in AWS Lambda](06-01-00-security-dataprotection.md)
- [Using service-linked roles for Lambda](06-02-using-service-linked-roles.md)
- [Identity and Access Management for AWS Lambda](06-03-00-security-iam.md)
- [Create a governance strategy for Lambda functions and layers](06-04-00-governance-concepts.md)
- [Compliance validation for AWS Lambda](06-05-security-compliance.md)
- [Resilience in AWS Lambda](06-06-security-resilience.md)
- [Infrastructure security in AWS Lambda](06-07-security-infrastructure.md)
- [Securing workloads with public endpoints](06-08-security-public-endpoints.md)
- [Using code signing to verify code integrity with Lambda](06-09-00-configuration-codesigning.md)

**💡 Giải thích thêm**

| | AWS lo | Bạn lo |
| --- | --- | --- |
| Hạ tầng | Trung tâm dữ liệu, mạng, máy chủ chạy Lambda | |
| Truy cập | Cung cấp IAM | Viết policy, chỉ cấp đủ quyền |
| Code và dữ liệu | Cung cấp công cụ mã hóa, ký code | Code của function, thư viện đi kèm, dữ liệu bạn xử lý |

Tên link "interface VPC endpoints" trong bản gốc trỏ tới trang *Securing workloads with public endpoints*, là trang nói về bảo vệ API công khai chứ không nói về VPC endpoint.
