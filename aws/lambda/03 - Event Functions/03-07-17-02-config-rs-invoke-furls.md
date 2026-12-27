# Invoking a response streaming enabled function using Lambda function URLs

> Nguồn: **AWS Lambda Developer Guide — Invoking a response streaming enabled function using Lambda function URLs**
> <https://docs.aws.amazon.com/lambda/latest/dg/config-rs-invoke-furls.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đặt invoke mode](#1-đặt-invoke-mode)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
>
> Lambda function giờ có thể stream response payload qua [Amazon API Gateway proxy integration](https://docs.aws.amazon.com/apigateway/latest/developerguide/response-transfer-mode-lambda.html).

Bạn có thể gọi function hỗ trợ response streaming bằng cách đổi invoke mode của function URL. Invoke mode quyết định Lambda dùng thao tác API nào để gọi function. Các invoke mode gồm:

- `BUFFERED` – Đây là tùy chọn mặc định. Lambda gọi function bằng thao tác API `Invoke`. Kết quả invocation có khi payload hoàn chỉnh. Kích thước payload tối đa là 6 MB.
- `RESPONSE_STREAM` – Cho phép function stream kết quả payload ngay khi có. Lambda gọi function bằng thao tác API `InvokeWithResponseStream`. Kích thước response payload tối đa là 200 MB.

Bạn vẫn có thể gọi function mà không dùng response streaming bằng cách gọi trực tiếp thao tác API `Invoke`. Tuy nhiên, Lambda stream mọi response payload cho các invocation đi qua function URL cho tới khi bạn đổi invoke mode thành `BUFFERED`.

## 1. Đặt invoke mode

**📘 Theo docs AWS**

### 1.1 Console

**Để đặt invoke mode của function URL (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function mà bạn muốn đặt invoke mode.
3. Chọn tab **Configuration**, rồi chọn **Function URL**.
4. Chọn **Edit**, rồi chọn **Additional settings**.
5. Dưới **Invoke mode**, chọn invoke mode mong muốn.
6. Chọn **Save**.

### 1.2 AWS CLI

**Để đặt invoke mode của function URL (AWS CLI)**

```
aws lambda update-function-url-config \
  --function-name my-function \
  --invoke-mode RESPONSE_STREAM
```

### 1.3 CloudFormation

**Để đặt invoke mode của function URL (CloudFormation)**

```
MyFunctionUrl:
  Type: AWS::Lambda::Url
  Properties:
    AuthType: AWS_IAM
    InvokeMode: RESPONSE_STREAM
```

Để biết thêm về cấu hình function URL, xem [Lambda function URLs](03-08-09-00-urls-configuration.md).
