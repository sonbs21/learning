# Using Lambda aliases in event sources and permissions policies

> Nguồn: **AWS Lambda Developer Guide — Using Lambda aliases in event sources and permissions policies**
> <https://docs.aws.amazon.com/lambda/latest/dg/using-aliases.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Resource policy](#1-resource-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mỗi alias có một ARN duy nhất. Alias chỉ có thể trỏ tới một function version, không trỏ tới alias khác. Bạn có thể cập nhật alias để trỏ tới một version mới của function.

Các event source như Amazon Simple Storage Service (Amazon S3) gọi Lambda function của bạn. Các event source này duy trì một mapping xác định function cần gọi khi event xảy ra. Nếu bạn chỉ định một Lambda function alias trong cấu hình mapping, bạn không cần cập nhật mapping khi function version thay đổi. Xem thêm [How Lambda processes records from stream and queue-based event sources](03-08-03-00-invocation-eventsourcemapping.md).

Trong một resource policy, bạn có thể cấp permission cho event source dùng Lambda function. Nếu bạn chỉ định ARN của alias trong policy, bạn không cần cập nhật policy khi function version thay đổi.

## 1. Resource policy

**📘 Theo docs AWS**

Bạn có thể dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) để cho một dịch vụ, tài nguyên hoặc tài khoản truy cập function. Phạm vi của permission đó phụ thuộc vào việc bạn áp dụng nó cho alias, version hay toàn bộ function. Ví dụ, nếu bạn dùng tên alias (như `helloworld:PROD`), bạn có thể gọi function `helloworld` bằng ARN của alias (`helloworld:PROD`).

Nếu bạn cố gọi function mà không có alias hoặc version cụ thể, bạn sẽ gặp lỗi permission. Lỗi permission này vẫn xảy ra kể cả khi bạn cố gọi trực tiếp function version gắn với alias.

Ví dụ, lệnh AWS CLI sau cấp cho Amazon S3 permission gọi alias PROD của function `helloworld` khi Amazon S3 hành động thay mặt cho `amzn-s3-demo-bucket`.

```
aws lambda add-permission \
  --function-name helloworld \
  --qualifier PROD \
  --statement-id 1 \
  --principal s3.amazonaws.com \
  --action lambda:InvokeFunction \
  --source-arn arn:aws:s3:::amzn-s3-demo-bucket \
  --source-account 123456789012
```

Để biết thêm về cách dùng tên tài nguyên trong policy, xem [Fine-tuning the Resources and Conditions sections of policies](03-23-02-04-lambda-api-permissions-ref.md).

**💡 Giải thích thêm**

Khi permission chỉ được cấp cho alias `helloworld:PROD`:

| Gọi bằng | Kết quả |
| --- | --- |
| Alias `helloworld:PROD` | Được phép |
| `helloworld`, không có alias hoặc version | Lỗi permission |
| Trực tiếp version mà PROD đang trỏ tới | Lỗi permission |
