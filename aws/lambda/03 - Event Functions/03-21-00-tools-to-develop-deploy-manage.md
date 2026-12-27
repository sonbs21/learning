# Development tools for Lambda

> Nguồn: **AWS Lambda Developer Guide — Development tools for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/tools-to-develop-deploy-manage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Công cụ phát triển local](#1-công-cụ-phát-triển-local)
2. [Công cụ Infrastructure as Code (IaC)](#2-công-cụ-infrastructure-as-code-iac)
3. [Công cụ GitHub Actions](#3-công-cụ-github-actions)
4. [Powertools for AWS Lambda](#4-powertools-for-aws-lambda)
5. [Công cụ quản lý workflow và event](#5-công-cụ-quản-lý-workflow-và-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có nhiều công cụ giúp tăng năng suất và sự dễ dùng trong toàn bộ vòng đời phát triển. Mục này cung cấp thông tin về các công cụ giúp nhiều khách hàng Lambda thiết kế, phát triển và quản lý ứng dụng. Từ phát triển local trong IDE tới deploy và quản lý các ứng dụng serverless phức tạp, các công cụ này giúp bạn tinh gọn quy trình làm việc, cải thiện chất lượng code và đẩy nhanh việc phát triển các giải pháp vững chắc dựa trên Lambda.

- **Phát triển local** – Viết và test Lambda Event Function nhanh hơn trong môi trường phát triển ưa dùng. AWS Toolkit for VS Code cho phép phát triển, debug và test function ở local, với khả năng deploy trực tiếp lên Lambda.
- **Infrastructure as Code (IaC)** – Deploy và quản lý ứng dụng serverless nhất quán từ test local tới production. AWS SAM, AWS CDK và CloudFormation cho phép bạn định nghĩa và quản lý hạ tầng serverless bằng code, để deploy nhất quán và có quản lý phiên bản.
- **GitHub Actions** – Tự động hóa việc deploy Lambda trực tiếp từ code repository. Với GitHub Actions, bạn có thể thiết lập các workflow tự động deploy Lambda function mỗi khi bạn push code hoặc thay đổi cấu hình, giúp đơn giản hóa CI/CD pipeline.
- **Powertools for AWS Lambda** – Xây dựng ứng dụng serverless sẵn sàng cho production với ít code tùy chỉnh hơn. Powertools for AWS Lambda (còn gọi là Powertools for AWS) là một bộ công cụ mã nguồn mở cho lập trình viên, giúp đơn giản hóa việc hiện thực các thực hành tốt nhất về serverless như khả năng quan sát, lấy parameter và idempotency trên Python, TypeScript, Java và .NET.
- **Workflow và event** – Điều phối Lambda function với các AWS service, API và hệ thống bên ngoài. Lambda cung cấp hai lựa chọn điều phối: [Lambda durable functions](03-12-00-durable-functions.md) cho việc điều phối lấy ứng dụng làm trung tâm, dùng ngôn ngữ lập trình chuẩn bên trong Lambda, và [AWS Step Functions](03-11-18-with-step-functions.md) cho việc điều phối lấy workflow làm trung tâm, với thiết kế trực quan trên nhiều service. Amazon EventBridge cung cấp khả năng quản lý event cho các kiến trúc hướng sự kiện. Để được giúp chọn cách điều phối, xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).

## 1. Công cụ phát triển local

**📘 Theo docs AWS**

Môi trường phát triển local cho phép bạn làm việc offline và dùng các tính năng IDE nâng cao trong khi lặp nhanh trên Lambda function. Các công cụ này giúp bạn debug các function phức tạp và phát triển trong môi trường có kết nối hạn chế. Chúng cũng hỗ trợ cộng tác nhóm và tích hợp với hệ thống quản lý phiên bản.

Để biết thêm về phát triển Lambda function ở local, xem [Developing Event Functions locally](03-21-01-foundation-iac-local-development.md). Trang này mô tả cách chuyển việc phát triển Lambda function từ AWS console sang Visual Studio Code, vốn cung cấp một môi trường phát triển phong phú với các tính năng như debug và gợi ý code. Để chuyển đổi, bạn cần thiết lập AWS Toolkit for Visual Studio Code và credential, sau đó bạn có thể dùng các tính năng nâng cao trong VS Code mà vẫn giữ khả năng deploy trực tiếp lên AWS.

Phát triển local cho Lambda cung cấp một số khả năng chính:

- Dùng tích hợp Visual Studio Code với Lambda console
- Cấu hình môi trường phát triển Lambda ở local
- Debug và test function ở local
- Áp dụng các thực hành tốt nhất cho việc quản lý function ở local

Để biết thêm thông tin, xem [Developing Event Functions locally](03-21-01-foundation-iac-local-development.md).

## 2. Công cụ Infrastructure as Code (IaC)

**📘 Theo docs AWS**

Với các công cụ Infrastructure as Code (IaC), bạn có thể định nghĩa và quản lý kiến trúc serverless bằng code. Cách này giúp duy trì sự nhất quán giữa các môi trường, cho bạn quyền kiểm soát các phiên bản hạ tầng, và hỗ trợ thực hành DevOps. IaC đặc biệt có giá trị trong việc tự động hóa deploy, đảm bảo môi trường nhất quán, và quản lý việc deploy trên nhiều Region.

Các công cụ và khái niệm IaC chính cho Lambda gồm các framework để tạo template, quản lý deploy, và các thực hành tốt nhất cho hạ tầng serverless:

- Các nguyên tắc IaC cốt lõi cho việc phát triển Lambda
- Khả năng của CloudFormation, AWS SAM và AWS CDK
- Tiêu chí chọn công cụ và so sánh
- Các thực hành tốt nhất khi hiện thực IaC cho Lambda

Dù bạn làm việc độc lập trên một dự án nhỏ hay là thành viên của một nhóm lớn quản lý các ứng dụng serverless quy mô doanh nghiệp, các công cụ phát triển và deploy này có thể giúp bạn viết, deploy và quản lý Lambda function hiệu quả hơn.

Để biết thêm thông tin, xem [Using Lambda with infrastructure as code (IaC)](03-21-03-00-foundation-iac.md).

## 3. Công cụ GitHub Actions

**📘 Theo docs AWS**

GitHub Actions cung cấp khả năng tự động deploy Lambda function trực tiếp từ code repository. Bằng cách tạo các file workflow trong repository, bạn có thể tự động deploy Lambda function mỗi khi có thay đổi code hoặc cấu hình được push, giúp tinh gọn pipeline continuous integration và continuous deployment (CI/CD). Action Deploy Lambda Function cung cấp một giao diện YAML khai báo giúp đơn giản hóa quá trình deploy, xử lý AWS credential qua OpenID Connect (OIDC), và hỗ trợ nhiều kịch bản deploy gồm cập nhật code, thay đổi cấu hình và kiểm tra dry run. Tích hợp này cho phép các nhóm duy trì một quy trình deploy nhất quán và tự động trong khi vẫn dùng các GitHub workflow hiện có.

Để biết thêm thông tin, xem [Using GitHub Actions to deploy Event Functions](03-21-02-deploying-github-actions.md).

## 4. Powertools for AWS Lambda

**📘 Theo docs AWS**

Powertools for AWS là một bộ công cụ mã nguồn mở cho lập trình viên, giúp bạn hiện thực các thực hành tốt nhất về serverless với lượng code tùy chỉnh tối thiểu. Có sẵn cho Python, TypeScript/Node.js, Java và .NET, nó cung cấp các hàm tiện ích, decorator và middleware giúp tinh gọn các tác vụ phát triển Lambda thường gặp. Bộ công cụ gồm các tính năng quan sát dựng sẵn như structured logging, tracing và thu thập metric, cùng các tiện ích như lấy parameter, quản lý secret và các mẫu idempotency. Các công cụ này phù hợp với các thực hành tốt nhất của AWS Well-Architected và giúp lập trình viên xây dựng ứng dụng serverless sẵn sàng cho production hiệu quả hơn. Bằng cách giảm code lặp và chuẩn hóa các mẫu phổ biến, Powertools for AWS cho phép các nhóm tập trung vào business logic trong khi duy trì việc hiện thực nhất quán các thực hành tốt nhất về serverless trên các ứng dụng.

Để biết thêm thông tin, xem [Powertools for AWS Lambda](03-21-04-powertools-for-lambda.md).

## 5. Công cụ quản lý workflow và event

**📘 Theo docs AWS**

Ứng dụng Lambda có thể được dùng để điều phối các workflow phức tạp và xử lý nhiều loại event. AWS cung cấp các công cụ chuyên biệt giúp bạn quản lý những khía cạnh này của việc phát triển serverless. Tìm hiểu về AWS Step Functions để điều phối workflow và Amazon EventBridge để quản lý event, cùng cách tích hợp chúng với Lambda function. Các công cụ này có thể nâng cao đáng kể khả năng scale và độ tin cậy của ứng dụng serverless nhờ quản lý trạng thái vững chắc và kiến trúc hướng sự kiện. Bằng cách dùng các service này, bạn có thể xây dựng các giải pháp dựa trên Lambda tinh vi và bền bỉ hơn, xử lý được các quy trình nghiệp vụ phức tạp và phản ứng với nhiều loại event của hệ thống và ứng dụng.

Để biết thêm thông tin, xem [Managing Lambda workflows and events](03-21-05-workflow-event-management.md).
