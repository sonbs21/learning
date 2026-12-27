# Configure ephemeral storage for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Configure ephemeral storage for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-ephemeral-storage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trường hợp thường cần tăng ephemeral storage](#1-các-trường-hợp-thường-cần-tăng-ephemeral-storage)
2. [Cấu hình ephemeral storage (console)](#2-cấu-hình-ephemeral-storage-console)
3. [Cấu hình ephemeral storage (AWS CLI)](#3-cấu-hình-ephemeral-storage-aws-cli)
4. [Cấu hình ephemeral storage (AWS SAM)](#4-cấu-hình-ephemeral-storage-aws-sam)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda cung cấp ephemeral storage cho function trong thư mục `/tmp`. Bộ nhớ này là tạm thời và riêng cho từng execution environment. Bạn có thể kiểm soát lượng ephemeral storage cấp cho function bằng thiết lập **Ephemeral storage**. Bạn có thể cấu hình ephemeral storage từ 512 MB đến 10.240 MB, theo bước 1 MB. Mọi dữ liệu lưu trong `/tmp` được mã hóa at rest bằng một key do AWS sở hữu.

Trang này mô tả các trường hợp sử dụng phổ biến và cách cập nhật ephemeral storage cho Lambda function.

## 1. Các trường hợp thường cần tăng ephemeral storage

**📘 Theo docs AWS**

Sau đây là một số trường hợp phổ biến có lợi khi tăng ephemeral storage:

- **Tác vụ extract-transform-load (ETL):** Tăng ephemeral storage khi code của bạn thực hiện tính toán trung gian hoặc tải thêm tài nguyên để hoàn thành xử lý. Nhiều không gian tạm hơn cho phép chạy các tác vụ ETL phức tạp hơn trong Lambda function.
- **Machine learning (ML) inference:** Nhiều tác vụ inference dựa vào các file dữ liệu tham chiếu lớn, gồm thư viện và model. Với nhiều ephemeral storage hơn, bạn có thể tải các model lớn hơn từ Amazon Simple Storage Service (Amazon S3) vào `/tmp` và dùng chúng khi xử lý.
- **Xử lý dữ liệu:** Với các workload tải object từ Amazon S3 để phản hồi S3 event, thêm không gian `/tmp` cho phép xử lý object lớn hơn mà không cần xử lý trong bộ nhớ. Các workload tạo PDF hoặc xử lý media cũng có lợi khi có nhiều ephemeral storage hơn.
- **Xử lý đồ họa:** Xử lý ảnh là trường hợp phổ biến của các ứng dụng dựa trên Lambda. Với workload xử lý file TIFF lớn hoặc ảnh vệ tinh, nhiều ephemeral storage hơn giúp dễ dùng thư viện và thực hiện tính toán trong Lambda.

## 2. Cấu hình ephemeral storage (console)

**📘 Theo docs AWS**

Bạn có thể cấu hình ephemeral storage trong Lambda console.

**Để sửa ephemeral storage của function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn tab **Configuration** rồi chọn **General configuration**.

   ![Tab Configuration trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/configuration-tab.png)

4. Dưới **General configuration**, chọn **Edit**.
5. Ở **Ephemeral storage**, đặt giá trị từ 512 MB đến 10.240 MB, theo bước 1 MB.
6. Chọn **Save**.

## 3. Cấu hình ephemeral storage (AWS CLI)

**📘 Theo docs AWS**

Bạn có thể dùng lệnh [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html) để cấu hình ephemeral storage.

**Ví dụ**

```
aws lambda update-function-configuration \
  --function-name my-function \
  --ephemeral-storage '{"Size": 1024}'
```

## 4. Cấu hình ephemeral storage (AWS SAM)

**📘 Theo docs AWS**

Bạn có thể dùng [AWS Serverless Application Model](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-getting-started.html) để cấu hình ephemeral storage cho function. Cập nhật thuộc tính [EphemeralStorage](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html#sam-function-ephemeralstorage) trong file `template.yaml` rồi chạy [sam deploy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-deploy.html).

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
      Handler: index.handler
      Runtime: nodejs22.x
      Architectures:
        - x86_64
      EphemeralStorage:
        Size: 10240
      # Other function properties...
```
