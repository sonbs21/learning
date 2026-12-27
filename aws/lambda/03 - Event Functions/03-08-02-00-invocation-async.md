# Invoking a Lambda Event Function asynchronously

> Nguồn: **AWS Lambda Developer Guide — Invoking a Lambda Event Function asynchronously**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-async.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một số dịch vụ AWS, như Amazon Simple Storage Service (Amazon S3) và Amazon Simple Notification Service (Amazon SNS), gọi Event Function bất đồng bộ (asynchronously) để xử lý event. Bạn cũng có thể gọi Lambda Event Function bất đồng bộ bằng AWS Command Line Interface (AWS CLI) hoặc một trong các AWS SDK. Khi gọi Event Function bất đồng bộ, bạn không chờ response từ code của function. Bạn giao event cho Lambda và Lambda lo phần còn lại. Bạn có thể cấu hình cách Lambda xử lý lỗi, và có thể gửi invocation record tới một tài nguyên downstream như Amazon Simple Queue Service (Amazon SQS) hoặc Amazon EventBridge (EventBridge) để nối các thành phần của ứng dụng với nhau.

Sơ đồ sau cho thấy các client gọi Lambda function bất đồng bộ. Lambda đưa event vào queue trước khi gửi chúng tới function.

![Client gọi function bất đồng bộ. Lambda đưa event vào queue trước khi gửi tới function.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-async.png)

Với asynchronous invocation, Lambda đặt event vào một queue và trả về response thành công, không kèm thông tin nào khác. Một process riêng đọc event từ queue và gửi chúng tới function. Mỗi invocation có thể chạy tới hết timeout của function. Mức này có thể lên tới 30 phút với event function. Với event function chạy trên Lambda Managed Instances dùng asynchronous invocation và event source mapping invocation, mức này có thể kéo dài tới 90 phút.

Để gọi Lambda Event Function bất đồng bộ bằng AWS Command Line Interface (AWS CLI) hoặc một trong các AWS SDK, đặt tham số [InvocationType](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html#lambda-Invoke-request-InvocationType) thành `Event`. Ví dụ sau là lệnh AWS CLI để gọi một function.

```
aws lambda invoke \
  --function-name my-function  \
  --invocation-type Event \
  --cli-binary-format raw-in-base64-out \
  --payload '{ "key": "value" }' response.json
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 202
}
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

File output (`response.json`) không chứa thông tin nào, nhưng vẫn được tạo khi bạn chạy lệnh này. Nếu Lambda không thêm được event vào queue, error message xuất hiện trong output của lệnh.

**💡 Giải thích thêm**

Status code 202 chỉ cho biết event đã vào queue. Nó không cho biết function đã chạy hay chạy có lỗi hay không, vì lúc đó function chưa trả kết quả gì cho bạn.
