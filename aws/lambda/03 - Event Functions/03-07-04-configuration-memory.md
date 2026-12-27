# Configure Lambda Event Function memory

> Nguồn: **AWS Lambda Developer Guide — Configure Lambda Event Function memory**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-memory.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác định thiết lập memory phù hợp cho Lambda function](#1-xác-định-thiết-lập-memory-phù-hợp-cho-lambda-function)
2. [Cấu hình memory của function (console)](#2-cấu-hình-memory-của-function-console)
3. [Cấu hình memory của function (AWS CLI)](#3-cấu-hình-memory-của-function-aws-cli)
4. [Cấu hình memory của function (AWS SAM)](#4-cấu-hình-memory-của-function-aws-sam)
5. [Chấp nhận khuyến nghị memory cho function (console)](#5-chấp-nhận-khuyến-nghị-memory-cho-function-console)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda cấp sức mạnh CPU tỷ lệ với lượng memory được cấu hình. *Memory* là lượng bộ nhớ mà Lambda function dùng được lúc chạy. Bạn có thể tăng hoặc giảm memory và sức mạnh CPU cấp cho function bằng thiết lập **Memory**. Bạn có thể cấu hình memory từ 128 MB đến 10.240 MB theo bước 1 MB. Ở 1.769 MB, function có tương đương một vCPU (một vCPU-second credit mỗi giây).

Trang này mô tả cách cập nhật thiết lập memory cho Lambda function và khi nào nên cập nhật.

## 1. Xác định thiết lập memory phù hợp cho Lambda function

**📘 Theo docs AWS**

Memory là đòn bẩy chính để kiểm soát hiệu năng của function. Thiết lập mặc định, 128 MB, là mức thấp nhất có thể. Chúng tôi khuyến nghị chỉ dùng 128 MB cho các Lambda function đơn giản, như function biến đổi và định tuyến event tới các dịch vụ AWS khác.

Cấp nhiều memory hơn có thể cải thiện hiệu năng cho các function dùng thư viện import, [Lambda layer](03-16-00-chapter-layers.md), Amazon Simple Storage Service (Amazon S3) hoặc Amazon Elastic File System (Amazon EFS). Thêm memory làm tăng lượng CPU theo tỷ lệ, tăng tổng sức mạnh tính toán. Nếu function bị giới hạn bởi CPU, mạng hoặc memory, tăng thiết lập memory có thể cải thiện hiệu năng đáng kể.

Để tìm cấu hình memory phù hợp, giám sát function bằng Amazon CloudWatch và đặt alarm khi mức dùng memory gần chạm mức tối đa đã cấu hình. Việc này giúp nhận ra các function bị giới hạn bởi memory. Với function bị giới hạn bởi CPU và IO, giám sát duration cũng cho thông tin hữu ích. Trong các trường hợp này, tăng memory có thể giúp gỡ nút thắt về tính toán hoặc mạng.

Bạn cũng có thể cân nhắc dùng công cụ mã nguồn mở [AWS Lambda Power Tuning](https://github.com/alexcasalboni/aws-lambda-power-tuning). Công cụ này dùng AWS Step Functions để chạy đồng thời nhiều version của một Lambda function ở các mức memory khác nhau và đo hiệu năng. Function đầu vào chạy trong tài khoản AWS của bạn, thực hiện các lời gọi HTTP và tương tác SDK thật, để đo hiệu năng khả dĩ trong tình huống production thật. Bạn cũng có thể triển khai một quy trình CI/CD dùng công cụ này để tự động đo hiệu năng của các function mới bạn deploy.

**💡 Giải thích thêm**

Lambda không có thiết lập CPU riêng trên trang này: muốn thêm CPU thì tăng memory. Vì vậy một function chạy chậm có thể cần tăng memory dù chưa dùng hết memory.

## 2. Cấu hình memory của function (console)

**📘 Theo docs AWS**

Bạn có thể cấu hình memory của function trong Lambda console.

**Để cập nhật memory của function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn tab **Configuration** rồi chọn **General configuration**.

   ![Tab Configuration trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/configuration-tab.png)

4. Dưới **General configuration**, chọn **Edit**.
5. Ở **Memory**, đặt giá trị từ 128 MB đến 10.240 MB.
6. Chọn **Save**.

## 3. Cấu hình memory của function (AWS CLI)

**📘 Theo docs AWS**

Bạn có thể dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) để cấu hình memory của function.

**Ví dụ**

```
aws lambda update-function-configuration \
  --function-name my-function \
  --memory-size 1024
```

## 4. Cấu hình memory của function (AWS SAM)

**📘 Theo docs AWS**

Bạn có thể dùng [AWS Serverless Application Model](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-getting-started.html) để cấu hình memory cho function. Cập nhật thuộc tính [MemorySize](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html#sam-function-memorysize) trong file `template.yaml` rồi chạy [sam deploy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-deploy.html).

**Ví dụ template.yaml**

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: An AWS Serverless Application Model template describing your function.
Resources:
  my-function:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: .
      Description: ''
      MemorySize: 1024
      # Other function properties...
```

## 5. Chấp nhận khuyến nghị memory cho function (console)

**📘 Theo docs AWS**

Nếu bạn có permission administrator trong AWS Identity and Access Management (IAM), bạn có thể opt in để nhận khuyến nghị về thiết lập memory của Lambda function từ AWS Compute Optimizer. Để xem hướng dẫn opt in nhận khuyến nghị memory cho tài khoản hoặc tổ chức, xem [Opting in your account](https://docs.aws.amazon.com/compute-optimizer/latest/ug/getting-started.html#account-opt-in) trong *AWS Compute Optimizer User Guide*.

> **Lưu ý**
>
> Compute Optimizer chỉ hỗ trợ function dùng kiến trúc x86\_64.

Khi bạn đã opt in và [Lambda function đáp ứng yêu cầu của Compute Optimizer](https://docs.aws.amazon.com/compute-optimizer/latest/ug/requirements.html#requirements-lambda-functions), bạn có thể xem và chấp nhận khuyến nghị memory từ Compute Optimizer trong Lambda console, ở **General configuration**.
