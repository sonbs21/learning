# Configure Lambda Event Function timeout

> Nguồn: **AWS Lambda Developer Guide — Configure Lambda Event Function timeout**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-timeout.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác định giá trị timeout phù hợp cho Lambda function](#1-xác-định-giá-trị-timeout-phù-hợp-cho-lambda-function)
2. [Cấu hình timeout (console)](#2-cấu-hình-timeout-console)
3. [Cấu hình timeout (AWS CLI)](#3-cấu-hình-timeout-aws-cli)
4. [Cấu hình timeout (AWS SAM)](#4-cấu-hình-timeout-aws-sam)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda chạy code của bạn trong một khoảng thời gian nhất định trước khi timeout. *Timeout* là thời gian tối đa, tính bằng giây, mà Lambda function được chạy. Giá trị mặc định của thiết lập này là 3 giây, nhưng bạn có thể điều chỉnh theo bước 1 giây tới tối đa 1.800 giây (30 phút).

Với function dùng AWS Lambda Managed Instances, asynchronous invocation và event source mapping invocation (trừ Amazon MQ và Amazon DocumentDB) hỗ trợ giá trị tối đa 5.400 giây (90 phút).

Khi dịch vụ khác gọi function của bạn theo kiểu đồng bộ, dịch vụ đó có thể ngừng chờ response trước khi function timeout. Xem thêm [Response timeouts for synchronous callers](03-11-00-lambda-services.md). Nếu function xử lý message từ một Amazon SQS queue, tăng visibility timeout của queue trước khi tăng timeout của function. Xem thêm [Creating and configuring an Amazon SQS event source mapping](03-11-17-01-services-sqs-configure.md).

Trang này mô tả cách cập nhật thiết lập timeout cho Lambda function và khi nào nên cập nhật.

**💡 Giải thích thêm**

| | Giá trị |
| --- | --- |
| Mặc định | 3 giây |
| Tối đa | 1.800 giây (30 phút) |
| Tối đa với Lambda Managed Instances, khi gọi bất đồng bộ hoặc qua event source mapping (trừ Amazon MQ và Amazon DocumentDB) | 5.400 giây (90 phút) |

## 1. Xác định giá trị timeout phù hợp cho Lambda function

**📘 Theo docs AWS**

Nếu giá trị timeout gần với duration trung bình của function, nguy cơ function timeout ngoài dự kiến cao hơn. Duration của function có thể thay đổi theo lượng dữ liệu truyền và xử lý, và độ trễ của các dịch vụ mà function tương tác. Một số nguyên nhân phổ biến gây timeout gồm:

- Việc tải từ Amazon Simple Storage Service (Amazon S3) lớn hơn hoặc lâu hơn mức trung bình.
- Function gửi request tới một dịch vụ khác, và dịch vụ đó phản hồi lâu hơn.
- Các tham số truyền cho function đòi hỏi tính toán phức tạp hơn trong function, khiến invocation lâu hơn.

Khi test ứng dụng, đảm bảo các test phản ánh đúng kích thước và số lượng dữ liệu, cùng các giá trị tham số thực tế. Test thường dùng mẫu nhỏ cho tiện, nhưng bạn nên dùng các bộ dữ liệu ở cận trên của mức dự kiến hợp lý cho workload.

## 2. Cấu hình timeout (console)

**📘 Theo docs AWS**

Bạn có thể cấu hình timeout của function trong Lambda console.

**Để sửa timeout của function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn tab **Configuration** rồi chọn **General configuration**.

   ![Tab Configuration trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/configuration-tab.png)

4. Dưới **General configuration**, chọn **Edit**.
5. Ở **Timeout**, đặt giá trị từ 1 đến 1.800 giây (30 phút).
6. Chọn **Save**.

## 3. Cấu hình timeout (AWS CLI)

**📘 Theo docs AWS**

Bạn có thể dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) để cấu hình giá trị timeout, tính bằng giây. Lệnh ví dụ sau tăng timeout của function lên 120 giây (2 phút).

**Ví dụ**

```
aws lambda update-function-configuration \
  --function-name my-function \
  --timeout 120
```

## 4. Cấu hình timeout (AWS SAM)

**📘 Theo docs AWS**

Bạn có thể dùng [AWS Serverless Application Model](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-getting-started.html) để cấu hình giá trị timeout cho function. Cập nhật thuộc tính [Timeout](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html#sam-function-timeout) trong file `template.yaml` rồi chạy [sam deploy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-deploy.html).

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
      MemorySize: 128
      Timeout: 120
      # Other function properties...
```
