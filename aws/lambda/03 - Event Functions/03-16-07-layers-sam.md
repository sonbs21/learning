# Using AWS SAM with layers

> Nguồn: **AWS Lambda Developer Guide — Using AWS SAM with layers**
> <https://docs.aws.amazon.com/lambda/latest/dg/layers-sam.html>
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

Bạn có thể dùng AWS Serverless Application Model (AWS SAM) để tự động hóa việc tạo layer trong ứng dụng. Resource type `AWS::Serverless::LayerVersion` tạo một layer version mà bạn có thể tham chiếu từ cấu hình Lambda Event Function.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: 'AWS::Serverless-2016-10-31'
Description: AWS SAM Template for Lambda Event Function with Lambda Layer

Resources:
  MyLambdaLayer:
    Type: AWS::Serverless::LayerVersion
    Properties:
      LayerName: my-lambda-layer
      Description: My Lambda Layer
      ContentUri: s3://amzn-s3-demo-bucket/my-layer.zip
      CompatibleRuntimes:
        - python3.9
        - python3.10
        - python3.11

  MyLambdaFunction:
    Type: AWS::Serverless::Function
    Properties:
      FunctionName: MyLambdaFunction
      Runtime: python3.9
      Handler: app.handler
      CodeUri: s3://amzn-s3-demo-bucket/my-function
      Layers:
        - !Ref MyLambdaLayer
```

**💡 Giải thích thêm**

- Để dùng cho Java, đổi `CompatibleRuntimes` và `Runtime` thành runtime Java của bạn (ví dụ `java21`), và `Handler` thành dạng `example.MyHandler::handleRequest`.
- Dù resource trong ví dụ có tên `MyLambdaLayer`, `!Ref MyLambdaLayer` trả về ARN của **layer version**, đúng thứ mà thuộc tính `Layers` cần.
