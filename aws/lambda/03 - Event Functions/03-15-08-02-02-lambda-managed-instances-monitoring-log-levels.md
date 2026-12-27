# Log-level filtering for capacity provider system logs

> Nguồn: **AWS Lambda Developer Guide — Log-level filtering for capacity provider system logs**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-log-levels.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình system log level](#1-cấu-hình-system-log-level)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda có thể lọc system log của capacity provider để chỉ những log ở một mức chi tiết nhất định trở xuống được gửi tới CloudWatch Logs. Bạn có thể chọn giữa các log level sau.

| Log level | Cách dùng |
| --- | --- |
| DEBUG (chi tiết nhất) | Thông tin chi tiết để debug hệ thống |
| INFO | Thông báo ghi lại hoạt động bình thường của capacity provider |
| WARN (ít chi tiết nhất) | Thông báo về các lỗi tiềm ẩn có thể dẫn tới hành vi ngoài ý muốn nếu không được xử lý |

Khi bạn chọn một log level, Lambda gửi các log ở mức đó và thấp hơn. Ví dụ, nếu bạn đặt system log level của capacity provider là INFO, Lambda không gửi các log ở mức DEBUG.

Mặc định, Lambda đặt system log level là INFO. Để nhận log chi tiết hơn, đặt mức DEBUG. Để nhận ít log hơn, đặt mức WARN. Để xem danh sách log level mà Lambda ánh xạ cho từng sự kiện system log, xem [Capacity provider system log event reference](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md).

**💡 Giải thích thêm**

"Mức thấp hơn" ở đây nghĩa là **ít chi tiết hơn**, tức nghiêm trọng hơn. Log mức ERROR luôn được gửi, dù bạn chọn mức nào.

## 1. Cấu hình system log level

**📘 Theo docs AWS**

Để cấu hình system log level cho capacity provider, bạn có thể dùng Lambda console hoặc AWS Command Line Interface (AWS CLI). Bạn cũng có thể cấu hình system log level bằng các lệnh Lambda API `CreateCapacityProvider` và `UpdateCapacityProvider`.

**Để cấu hình system log level (console), làm theo:**

1. Mở [trang Capacity providers](https://console.aws.amazon.com/lambda/home#/capacity-providers) của Lambda console.
2. Chọn một capacity provider.
3. Chọn **Additional configuration**.
4. Trong mục **Logging configuration**, chọn **Edit**.
5. Chọn **System log level** mong muốn cho capacity provider.
6. Chọn **Save**.

**Để đặt system log level khi tạo một capacity provider (AWS CLI):**

- Để cấu hình system log level khi tạo capacity provider mới, dùng tùy chọn `--telemetry-config` trong lệnh [create-capacity-provider](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-capacity-provider.html). Đặt `SystemLogLevel` là một trong `DEBUG`, `INFO` hoặc `WARN`.

```
aws lambda create-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --vpc-config SubnetIds=subnet-12345,subnet-67890,SecurityGroupIds=sg-12345 \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::123456789012:role/MyOperatorRole \
  --telemetry-config LoggingConfig={SystemLogLevel=DEBUG}
```

**Để cập nhật system log level của một capacity provider có sẵn (AWS CLI):**

- Để đổi system log level của một capacity provider có sẵn, dùng lệnh [update-capacity-provider](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-capacity-provider.html).

```
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --telemetry-config LoggingConfig={SystemLogLevel=WARN}
```

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có tùy chọn `--telemetry-config`. Nếu CLI báo tùy chọn không hợp lệ, hãy cập nhật AWS CLI.
