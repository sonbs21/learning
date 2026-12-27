# Remotely debug Lambda Event Functions with Visual Studio Code

> Nguồn: **AWS Lambda Developer Guide — Remotely debug Lambda Event Functions with Visual Studio Code**
> <https://docs.aws.amazon.com/lambda/latest/dg/debugging.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các runtime được hỗ trợ](#1-các-runtime-được-hỗ-trợ)
2. [Bảo mật và remote debugging](#2-bảo-mật-và-remote-debugging)
3. [Điều kiện cần có](#3-điều-kiện-cần-có)
4. [Remote debug Lambda Event Function](#4-remote-debug-lambda-event-function)
5. [Tắt remote debugging](#5-tắt-remote-debugging)
6. [Thông tin thêm](#6-thông-tin-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với tính năng remote debugging trong [AWS Toolkit for Visual Studio Code](https://aws.amazon.com/visualstudiocode/), bạn có thể debug Lambda Event Function chạy trực tiếp trên AWS cloud. Tính năng này hữu ích khi điều tra các vấn đề khó tái hiện ở local hoặc khó chẩn đoán chỉ bằng log.

Với remote debugging, bạn có thể:

- Đặt breakpoint trong code Lambda Event Function.
- Chạy từng bước code theo thời gian thực.
- Xem biến và trạng thái trong lúc chạy.
- Debug Lambda Event Function đã deploy lên AWS, gồm cả function nằm trong VPC hoặc có IAM permission cụ thể.

## 1. Các runtime được hỗ trợ

**📘 Theo docs AWS**

Remote debugging được hỗ trợ cho các runtime sau:

- Python (AL2023)
- Java
- JavaScript/Node.js (AL2023)

> **Lưu ý**
>
> Remote debugging được hỗ trợ cho cả kiến trúc x86_64 và arm64.

## 2. Bảo mật và remote debugging

**📘 Theo docs AWS**

Remote debugging hoạt động trong phạm vi các ranh giới bảo mật có sẵn của Lambda. User có thể gắn layer vào Event Function bằng permission `UpdateFunctionConfiguration`, vốn đã có khả năng truy cập biến môi trường và cấu hình của Event Function. Remote debugging không mở rộng ra ngoài các permission có sẵn này. Thay vào đó, nó thêm các biện pháp kiểm soát bảo mật thông qua secure tunneling và quản lý phiên tự động. Ngoài ra, remote debugging là tính năng hoàn toàn do khách hàng kiểm soát, cần permission và action rõ ràng:

- **Tạo IoT Secure Tunnel**: AWS Toolkit phải tạo một IoT secure tunnel, việc này chỉ xảy ra khi có permission rõ ràng của user bằng `iot:OpenTunnel`.
- **Gắn debug layer và quản lý token**: Quá trình debug duy trì bảo mật qua các biện pháp kiểm soát sau:
  - Debugging layer phải được gắn vào Lambda Event Function, và quá trình này cần các permission sau: `lambda:UpdateFunctionConfiguration` và `lambda:GetLayerVersion`.
  - Cập nhật security token (sinh qua `iot:OpenTunnel`) trong biến môi trường của Event Function trước mỗi phiên debug. Bước này cũng cần `lambda:UpdateFunctionConfiguration`.
  - Để bảo mật, token này tự động được xoay vòng và debug layer tự động được gỡ khi kết thúc mỗi phiên debug, và không thể dùng lại.

> **Lưu ý**
>
> Remote debugging được hỗ trợ cho cả kiến trúc x86_64 và arm64.

## 3. Điều kiện cần có

**📘 Theo docs AWS**

Trước khi bắt đầu remote debugging, hãy bảo đảm bạn có:

1. Một Lambda Event Function đã deploy lên AWS account.
2. AWS Toolkit for Visual Studio Code. Xem [Setting up the AWS Toolkit for Visual Studio Code](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/setup-toolkit.html) để biết hướng dẫn cài đặt.
3. Phiên bản AWS Toolkit đã cài là **3.69.0** trở lên.
4. Thông tin xác thực AWS đã cấu hình trong AWS Toolkit for Visual Studio Code. Xem thêm [Authentication and access control](03-21-01-foundation-iac-local-development.md).

## 4. Remote debug Lambda Event Function

**📘 Theo docs AWS**

Làm theo các bước sau để bắt đầu một phiên remote debugging:

1. Mở AWS Explorer trong VS Code bằng cách chọn biểu tượng AWS ở thanh bên trái.
2. Mở rộng phần Lambda để thấy các Event Function.
3. Mở context menu của Event Function bạn muốn debug.
4. Từ context menu, chọn **Remotely invoke**.
5. Trong cửa sổ invoke mở ra, chọn ô **Enable debugging**.
6. Nhấp **Invoke** để bắt đầu phiên remote debugging.

> **Lưu ý**
>
> Lambda Event Function có giới hạn tổng 250MB cho code Event Function và mọi layer đã gắn. Remote debugging layer thêm khoảng 40MB vào kích thước Event Function.

Phiên remote debugging kết thúc khi bạn:

- Chọn **Remove Debug Setup** từ màn hình cấu hình Remote invoke.
- Chọn biểu tượng ngắt kết nối trong các nút điều khiển debug của VS Code.
- Chọn file handler trong editor của VS Code.

> **Lưu ý**
>
> Debug layer tự động được gỡ sau 60 giây không hoạt động kể từ lần gọi cuối.

## 5. Tắt remote debugging

**📘 Theo docs AWS**

Có ba cách để tắt tính năng này:

- **Từ chối cập nhật function**: Đặt `lambda:UpdateFunctionConfiguration` thành `deny`.
- **Hạn chế IoT permission**: Từ chối các permission liên quan tới IoT
- **Chặn debug layer**: Từ chối `lambda:GetLayerVersion` cho các ARN sau:
  - `arn:aws:lambda:*:*:layer:LDKLayerX86:*`
  - `arn:aws:lambda:*:*:layer:LDKLayerArm64:*`

  > **Lưu ý**
  >
  > Tắt tính năng này ngăn debugging layer được thêm vào khi cập nhật cấu hình Event Function.

## 6. Thông tin thêm

**📘 Theo docs AWS**

Để biết thêm về cách dùng Lambda trong VS Code, xem [Developing Lambda functions locally with VS Code](03-21-01-foundation-iac-local-development.md).

Để xem hướng dẫn chi tiết về xử lý sự cố, các trường hợp dùng nâng cao và region hỗ trợ, xem [Remote debugging Lambda functions](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/lambda-remote-debug.html) trong AWS Toolkit for Visual Studio Code User Guide.

**💡 Giải thích thêm**

Vì layer debug chiếm khoảng 40MB trong giới hạn 250MB, code cộng các layer của bạn cần dưới khoảng 210MB thì mới gắn thêm được layer này.
