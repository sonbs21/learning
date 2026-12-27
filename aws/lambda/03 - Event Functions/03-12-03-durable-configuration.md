# Configure Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Configure Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật durable execution](#1-bật-durable-execution)
2. [Best practice khi cấu hình](#2-best-practice-khi-cấu-hình)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các cài đặt durable execution kiểm soát một durable execution có thể chạy bao lâu qua tất cả các invocation của nó, AWS Lambda giữ lịch sử execution bao lâu, và AWS KMS key nào mã hóa dữ liệu execution của bạn. Hãy cấu hình các cài đặt này để bật durable execution cho function.

## 1. Bật durable execution

**📘 Theo docs AWS**

Cấu hình đối tượng `DurableConfig` khi tạo function để đặt execution timeout và thời gian lưu giữ lịch sử. Bạn chỉ có thể bật durable execution khi tạo function. Bạn không thể bật nó trên function đã có.

**AWS CLI**

```bash
aws lambda create-function \
  --function-name my-durable-function \
  --runtime nodejs24.x \
  --role arn:aws:iam::123456789012:role/my-durable-role \
  --handler index.handler \
  --zip-file fileb://function.zip \
  --durable-config '{"ExecutionTimeout": 3600, "RetentionPeriodInDays": 30, "KMSKeyArn": "arn:aws:kms:us-east-1:111122223333:key/key-id"}'
```

**CloudFormation**

```yaml
Resources:
  MyDurableFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: my-durable-function
      Runtime: nodejs24.x
      Handler: index.handler
      Code:
        ZipFile: |
          // Your durable function code
      DurableConfig:
        ExecutionTimeout: 3600
        RetentionPeriodInDays: 30
        KMSKeyArn: "arn:aws:kms:us-east-1:111122223333:key/key-id"
```

**Các tham số cấu hình:**

- `ExecutionTimeout` – Bắt buộc. Thời gian tối đa tính bằng giây mà một durable execution có thể chạy trước khi Lambda dừng nó. Timeout này áp dụng cho toàn bộ durable execution, không phải cho từng function invocation. Bạn phải chỉ định `ExecutionTimeout` mỗi khi cung cấp `DurableConfig`. Tạo function có cấu hình durable nhưng không có execution timeout sẽ thất bại với `InvalidParameterValueException`. Khoảng hợp lệ: 1–31622400. Để invoke function đồng bộ hoặc qua function URL, hãy đặt execution timeout là 1.800 giây (30 phút) hoặc ít hơn.
- `RetentionPeriodInDays` – Không bắt buộc. Số ngày giữ lịch sử execution sau khi một durable execution hoàn thành. Sau khoảng này, lịch sử execution không còn lấy được qua API `GetDurableExecutionHistory`. Khoảng hợp lệ: 1–90. Mặc định: 14.
- `KMSKeyArn` – Không bắt buộc. ARN của customer managed key dùng để mã hóa dữ liệu durable execution. Để biết thêm thông tin, xem [Encrypting Lambda durable execution data](03-12-07-durable-encryption.md).

Để xem tài liệu tham khảo API đầy đủ, xem [DurableConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DurableConfig.html) trong Lambda API Reference.

**💡 Giải thích thêm**

| Tham số | Bắt buộc | Khoảng hợp lệ | Mặc định |
| --- | --- | --- | --- |
| `ExecutionTimeout` (giây) | Có | 1–31622400 | Không có |
| `RetentionPeriodInDays` (ngày) | Không | 1–90 | 14 |
| `KMSKeyArn` | Không | ARN của customer managed key | Không có |

Ví dụ CLI đặt `ExecutionTimeout` là 3600 giây, lớn hơn 1.800, nên function đó dành cho invocation bất đồng bộ.

## 2. Best practice khi cấu hình

**📘 Theo docs AWS**

Làm theo các best practice sau khi cấu hình durable functions cho production:

- **Đặt execution timeout phù hợp** – Cấu hình `ExecutionTimeout` dựa trên thời lượng tối đa dự kiến của workflow. Đừng đặt timeout dài không cần thiết vì chúng ảnh hưởng tới chi phí và việc phân bổ tài nguyên.
- **Cân bằng thời gian lưu giữ với chi phí lưu trữ** – Đặt `RetentionPeriodInDays` dựa trên yêu cầu debug và kiểm toán của bạn. Retention period dài hơn làm tăng chi phí lưu trữ.
- **Theo dõi kích thước trạng thái** – Các đối tượng trạng thái lớn làm tăng chi phí lưu trữ và có thể ảnh hưởng tới hiệu năng. Hãy giữ trạng thái ở mức tối thiểu và dùng nơi lưu trữ bên ngoài cho dữ liệu lớn.
- **Cấu hình logging phù hợp** – Bật logging chi tiết để xử lý sự cố cho các workflow chạy lâu, nhưng hãy cân nhắc ảnh hưởng tới lượng log và chi phí.
- **Mã hóa bằng AWS KMS key của riêng bạn** – Đặt `KMSKeyArn` là một customer managed key để kiểm soát việc xoay vòng key, kiểm toán truy cập và đáp ứng yêu cầu tuân thủ. Xem [Encrypting AWS Lambda durable execution data](03-12-07-durable-encryption.md).

**Ví dụ cấu hình production:**

```json
{
  "ExecutionTimeout": 86400,
  "RetentionPeriodInDays": 7,
  "KMSKeyArn": "arn:aws:kms:us-east-1:111122223333:key/key-id"
}
```

Ví dụ này đặt execution timeout 24 giờ (86.400 giây), retention period 7 ngày và một customer managed key để mã hóa.
