# Understanding Lambda Event Function invocation methods

> Nguồn: **AWS Lambda Developer Guide — Understanding Lambda Event Function invocation methods**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-invocation.html>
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

Sau khi deploy Lambda Event Function, bạn có thể gọi (invoke) nó theo nhiều cách:

- [Lambda console](03-08-05-testing-functions.md) – Dùng Lambda console để tạo nhanh một test event và gọi function.
- [AWS SDK](https://aws.amazon.com/developer/tools/) – Dùng AWS SDK để gọi function từ chương trình.
- [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) API – Dùng Lambda Invoke API để gọi trực tiếp function.
- [AWS Command Line Interface (AWS CLI)](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/invoke.html) – Dùng lệnh AWS CLI `aws lambda invoke` để gọi trực tiếp function từ command line.
- [Function URL HTTP(S) endpoint](03-08-09-00-urls-configuration.md) – Dùng function URL để tạo một HTTP(S) endpoint riêng, rồi gọi function qua endpoint đó.

Tất cả các cách trên đều là cách gọi Event Function *trực tiếp*. Trong Lambda, một use case phổ biến là gọi function dựa trên một event xảy ra ở nơi khác trong ứng dụng. Một số dịch vụ có thể gọi Lambda Event Function mỗi khi có event mới.

Cách này gọi là [trigger](03-11-00-lambda-services.md). Với các dịch vụ dựa trên stream và queue, Lambda gọi function với các batch record. Cách này gọi là [event source mapping](03-08-03-00-invocation-eventsourcemapping.md).

Khi gọi một Event Function, bạn có thể chọn gọi đồng bộ (synchronous) hoặc bất đồng bộ (asynchronous). Với [synchronous invocation](03-08-01-invocation-sync.md), bạn chờ function xử lý event và trả về response. Với [asynchronous invocation](03-08-02-00-invocation-async.md), Lambda đưa event vào queue để xử lý và trả về response ngay lập tức. [Tham số request `InvocationType` trong Invoke API](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html#API_Invoke_RequestParameters) quyết định cách Lambda gọi function. Giá trị `RequestResponse` là synchronous invocation, còn giá trị `Event` là asynchronous invocation.

Để gọi Event Function qua IPv6, dùng [dual-stack endpoint](https://docs.aws.amazon.com/general/latest/gr/rande.html#dual-stack-endpoints) công khai của Lambda. Dual-stack endpoint hỗ trợ cả IPv4 lẫn IPv6. Dual-stack endpoint của Lambda dùng cú pháp sau:

```
protocol://lambda.us-east-1.api.aws
```

Bạn cũng có thể dùng [Lambda function URL](03-08-09-00-urls-configuration.md) để gọi function qua IPv6. Function URL endpoint có định dạng sau:

```
https://url-id.lambda-url.us-east-1.on.aws
```

Nếu việc gọi Event Function gây ra lỗi: với synchronous invocation, bạn xem error message trong response và tự gọi lại. Với asynchronous invocation, Lambda tự động retry và có thể gửi invocation record tới một [destination](03-08-02-03-invocation-async-retain-records.md).

**💡 Giải thích thêm**

| | Synchronous | Asynchronous |
| --- | --- | --- |
| `InvocationType` | `RequestResponse` | `Event` |
| Người gọi nhận response | Sau khi function xử lý xong | Ngay lập tức, event nằm trong queue |
| Khi có lỗi | Tự xem lỗi và tự gọi lại | Lambda tự retry, có thể gửi record tới destination |
