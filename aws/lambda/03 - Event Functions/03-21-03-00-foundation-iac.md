# Using Lambda with infrastructure as code (IaC)

> Nguồn: **AWS Lambda Developer Guide — Using Lambda with infrastructure as code (IaC)**
> <https://docs.aws.amazon.com/lambda/latest/dg/foundation-iac.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các công cụ IaC cho Lambda](#1-các-công-cụ-iac-cho-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Event Function hiếm khi chạy riêng lẻ. Thay vào đó, chúng thường là một phần của ứng dụng serverless cùng các tài nguyên khác như database, queue và lưu trữ. Với [infrastructure as code (IaC)](https://aws.amazon.com/what-is/iac/), bạn có thể tự động hóa quy trình deploy để deploy và cập nhật nhanh chóng, lặp lại được toàn bộ ứng dụng serverless gồm nhiều tài nguyên AWS riêng biệt. Cách này đẩy nhanh chu kỳ phát triển, giúp quản lý cấu hình dễ hơn, và đảm bảo tài nguyên được deploy theo cùng một cách mỗi lần.

## 1. Các công cụ IaC cho Lambda

**📘 Theo docs AWS**

**CloudFormation**

CloudFormation là IaC service nền tảng của AWS. Bạn có thể dùng [YAML hoặc JSON template](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/template-guide.html) để mô hình hóa và cấp phát toàn bộ hạ tầng AWS, gồm cả Lambda function. CloudFormation xử lý sự phức tạp của việc tạo, cập nhật và xóa tài nguyên AWS.

**AWS Serverless Application Model (AWS SAM)**

AWS SAM là một framework mã nguồn mở xây dựng trên CloudFormation. Nó cung cấp một cú pháp đơn giản hóa để định nghĩa ứng dụng serverless. Dùng [AWS SAM template](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-specification-template-anatomy.html) để nhanh chóng cấp phát Lambda function, API, database và event source chỉ với vài dòng YAML.

**AWS Cloud Development Kit (AWS CDK)**

CDK là một cách tiếp cận IaC lấy code làm đầu. Bạn có thể định nghĩa kiến trúc dựa trên Lambda bằng TypeScript, JavaScript, Python, Java, C#/.Net hoặc Go. Chọn ngôn ngữ ưa dùng và dùng các yếu tố lập trình như tham số, điều kiện, vòng lặp, composition và kế thừa để định nghĩa kết quả mong muốn của hạ tầng. Sau đó CDK sinh ra các CloudFormation template bên dưới để deploy. Để xem một ví dụ về cách dùng Lambda với CDK, xem [Deploying Event Functions with AWS CDK](03-21-03-02-lambda-cdk-tutorial.md).

![Sơ đồ cho thấy AWS SAM và AWS CDK deploy tài nguyên AWS và code bằng CloudFormation như thế nào.](https://docs.aws.amazon.com/lambda/latest/dg/images/IaC_tools.png)

AWS cũng cung cấp một service tên AWS Infrastructure Composer để phát triển IaC template bằng một giao diện đồ họa đơn giản. Với Infrastructure Composer, bạn thiết kế kiến trúc ứng dụng bằng cách kéo, nhóm và nối các AWS service trong một canvas trực quan. Infrastructure Composer sau đó tạo một AWS SAM template hoặc CloudFormation template từ thiết kế của bạn, và bạn có thể dùng template đó để deploy ứng dụng.

Trong mục [Using Event Functions in AWS SAM and Infrastructure Composer](03-21-03-01-foundation-iac-getting-started.md), bạn dùng Infrastructure Composer để phát triển một template cho ứng dụng serverless dựa trên một Lambda function có sẵn.

**💡 Giải thích thêm**

| | CloudFormation | AWS SAM | AWS CDK |
| --- | --- | --- | --- |
| Bạn viết | YAML/JSON | YAML ngắn hơn | Code, gồm cả Java |
| Hợp với | Mọi tài nguyên AWS | Ứng dụng serverless | Hạ tầng lớn, có logic hoặc tái sử dụng |
| Test function ở local | Không | Có, bằng `sam local` | Dùng kèm AWS SAM CLI |

Cả ba đều deploy qua CloudFormation. Nếu mới bắt đầu với Lambda, SAM thường đơn giản nhất. Dev Java quen viết code hơn YAML có thể chọn CDK.
