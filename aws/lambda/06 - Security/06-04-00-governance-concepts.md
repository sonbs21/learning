# Create a governance strategy for Lambda functions and layers

> Nguồn: **AWS Lambda Developer Guide — Create a governance strategy for Lambda functions and layers**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-concepts.html>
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

Để xây dựng và deploy các ứng dụng serverless, cloud-native, bạn phải đảm bảo sự linh hoạt và tốc độ ra thị trường, với governance và guardrail phù hợp. Bạn đặt các ưu tiên ở mức kinh doanh, có thể nhấn mạnh sự linh hoạt là ưu tiên hàng đầu, hoặc ngược lại nhấn mạnh việc tránh rủi ro thông qua governance, guardrail và các biện pháp kiểm soát. Thực tế, bạn sẽ không có một chiến lược "hoặc/hoặc" mà là một chiến lược "và", cân bằng cả sự linh hoạt lẫn guardrail trong vòng đời phát triển phần mềm. Dù các yêu cầu này nằm ở đâu trong vòng đời của công ty, các khả năng governance có khả năng trở thành một yêu cầu triển khai trong quy trình và toolchain của bạn.

Dưới đây là một số ví dụ về các biện pháp kiểm soát governance mà một tổ chức có thể triển khai cho Lambda:

- Lambda function không được truy cập công khai.
- Lambda function phải được gắn vào một VPC.
- Lambda function không nên dùng runtime đã bị deprecated.
- Lambda function phải được gắn một tập tag bắt buộc.
- Lambda layer không được truy cập từ ngoài tổ chức.
- Lambda function có gắn security group phải có tag khớp nhau giữa function và security group.
- Lambda function có gắn layer phải dùng một phiên bản đã được phê duyệt.
- Lambda environment variable phải được mã hóa khi lưu trữ bằng một customer managed key.

Sơ đồ sau là ví dụ về một chiến lược governance chuyên sâu, triển khai các biện pháp kiểm soát và policy xuyên suốt quy trình phát triển và deploy phần mềm:

![Chiến lược governance dùng AWS CloudFormation Guard, AWS Config và Amazon Inspector.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-concepts.png)

Các chủ đề sau giải thích cách triển khai các biện pháp kiểm soát cho việc phát triển và deploy Lambda function trong tổ chức của bạn, cho cả startup lẫn doanh nghiệp. Tổ chức của bạn có thể đã có sẵn công cụ. Các chủ đề sau tiếp cận các biện pháp kiểm soát này theo hướng module, để bạn có thể chọn những thành phần thực sự cần. Các chủ đề gồm [Proactive controls for Lambda with AWS CloudFormation Guard](06-04-01-governance-cloudformation-guard.md), [Automate security assessments for Lambda with Amazon Inspector](06-04-05-governance-code-scanning.md), [Lambda code signing with AWS Signer](06-04-04-governance-code-signing.md) và [Implement observability for Lambda security and compliance](06-04-06-governance-observability.md).

**Các trang con**

- [Proactive controls for Lambda with AWS CloudFormation Guard](06-04-01-governance-cloudformation-guard.md)
- [Implement preventative controls for Lambda with AWS Config](06-04-02-governance-config.md)
- [Detect non-compliant Lambda deployments and configurations with AWS Config](06-04-03-governance-config-detection.md)
- [Lambda code signing with AWS Signer](06-04-04-governance-code-signing.md)
- [Automate security assessments for Lambda with Amazon Inspector](06-04-05-governance-code-scanning.md)
- [Implement observability for Lambda security and compliance](06-04-06-governance-observability.md)

**💡 Giải thích thêm**

*Governance* là đặt ra quy định chung và có công cụ tự động kiểm tra. Mỗi công cụ trong các trang con chặn lỗi ở một thời điểm khác nhau:

| Thời điểm | Công cụ | Kiểm tra gì |
| --- | --- | --- |
| Lúc viết template | CloudFormation Guard | Cấu hình trong file template |
| Ngay trước khi deploy | AWS Config (proactive), code signing | Cấu hình tài nguyên, nguồn gốc code |
| Sau khi deploy | AWS Config (detective), Amazon Inspector | Cấu hình đang chạy, lỗ hổng trong code và thư viện |

Phần này chủ yếu dành cho đội platform ở công ty có nhiều account. Nếu bạn đang học hoặc làm dự án nhỏ, đọc lướt để biết là đủ.
