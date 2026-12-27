# Manage Lambda Event Function versions

> Nguồn: **AWS Lambda Developer Guide — Manage Lambda Event Function versions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-versions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo function version](#1-tạo-function-version)
2. [Dùng version](#2-dùng-version)
3. [Cấp permission](#3-cấp-permission)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng version để quản lý việc deploy function. Ví dụ, bạn có thể publish một version mới của function để test beta mà không ảnh hưởng tới user của version production ổn định. Lambda tạo một version mới của function mỗi lần bạn publish function. Version mới là một bản copy của version chưa publish của function. Version chưa publish có tên `$LATEST`.

Điều quan trọng là mỗi khi bạn deploy code function, bạn ghi đè code hiện tại trong `$LATEST`. Để lưu bản hiện tại của `$LATEST`, tạo một function version mới. Nếu `$LATEST` giống hệt một version đã publish trước đó, bạn không thể tạo version mới cho tới khi deploy thay đổi vào `$LATEST`. Các thay đổi này có thể gồm cập nhật code, hoặc sửa thiết lập cấu hình của function.

Sau khi bạn publish một function version, code, runtime, kiến trúc, memory, layer và hầu hết các thiết lập cấu hình khác của nó là bất biến. Nghĩa là bạn không thể đổi các thiết lập này mà không publish một version mới từ `$LATEST`. Bạn có thể cấu hình các mục sau cho một function version đã publish:

- [Trigger](03-11-00-lambda-services.md)
- [Destination](03-08-02-03-invocation-async-retain-records.md)
- [Provisioned concurrency](03-09-02-provisioned-concurrency.md)
- [Asynchronous invocation](03-08-02-00-invocation-async.md)
- [Kết nối database và proxy](03-11-14-00-services-rds.md)

> **Lưu ý**
>
> Khi dùng [runtime management controls](03-05-01-00-runtimes-update.md) với chế độ **Auto**, runtime version mà function version dùng được cập nhật tự động. Khi dùng chế độ **Function update** hoặc **Manual**, runtime version không được cập nhật. Xem thêm [Understanding how Lambda manages runtime updates](03-05-01-00-runtimes-update.md).

**💡 Giải thích thêm**

| | `$LATEST` | Version đã publish |
| --- | --- | --- |
| Sửa code và cấu hình | Được, deploy sẽ ghi đè | Không, code và hầu hết thiết lập bị khóa |
| Muốn thay đổi | Deploy lại | Sửa `$LATEST` rồi publish version mới |

## 1. Tạo function version

**📘 Theo docs AWS**

Bạn chỉ có thể thay đổi code và thiết lập function trên version chưa publish của function. Khi bạn publish một version, Lambda khóa code và hầu hết các thiết lập để duy trì trải nghiệm nhất quán cho user của version đó.

Bạn có thể tạo function version bằng Lambda console.

**Để tạo function version mới**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function rồi chọn tab **Versions**.
3. Trên trang cấu hình version, chọn **Publish new version**.
4. (Tùy chọn) Nhập mô tả version.
5. Chọn **Publish**.

Hoặc bạn có thể publish một version của function bằng thao tác API [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html).

Lệnh AWS CLI sau publish một version mới của function. Response trả về thông tin cấu hình của version mới, gồm số version và function ARN có hậu tố version.

```
aws lambda publish-version --function-name my-function
```

Bạn sẽ thấy output sau:

```
{
  "FunctionName": "my-function",
  "FunctionArn": "arn:aws:lambda:us-east-2:123456789012:function:my-function:1",
  "Version": "1",
  "Role": "arn:aws:iam::123456789012:role/lambda-role",
  "Handler": "function.handler",
  "Runtime": "nodejs24.x",
  ...
}
```

> **Lưu ý**
>
> Lambda gán số thứ tự tăng dần đơn điệu cho version. Lambda không bao giờ dùng lại số version, kể cả sau khi bạn xóa và tạo lại function.

## 2. Dùng version

**📘 Theo docs AWS**

Bạn có thể tham chiếu Lambda function bằng qualified ARN hoặc unqualified ARN.

- **Qualified ARN** – Function ARN có hậu tố version. Ví dụ sau tham chiếu version 42 của function `helloworld`.

```
arn:aws:lambda:aws-region:acct-id:function:helloworld:42
```

- **Unqualified ARN** – Function ARN không có hậu tố version.

```
arn:aws:lambda:aws-region:acct-id:function:helloworld
```

Bạn có thể dùng qualified hoặc unqualified ARN trong mọi thao tác API liên quan. Tuy nhiên, bạn không thể dùng unqualified ARN để tạo alias.

Nếu bạn quyết định không publish function version, bạn có thể gọi function bằng qualified hoặc unqualified ARN trong [event source mapping](03-08-03-00-invocation-eventsourcemapping.md). Khi bạn gọi function bằng unqualified ARN, Lambda ngầm gọi `$LATEST`.

Qualified ARN của mỗi Lambda function version là duy nhất. Sau khi publish một version, bạn không thể đổi ARN hoặc code function.

Lambda chỉ publish function version mới nếu code chưa từng được publish, hoặc nếu code đã thay đổi so với version publish gần nhất. Nếu không có thay đổi, function version vẫn là version publish gần nhất.

Khi bạn publish một version, Lambda tạo một snapshot bất biến của code và cấu hình function. Không phải mọi thay đổi cấu hình đều kích hoạt việc publish version mới. Các thay đổi cấu hình sau làm function đủ điều kiện publish version:

- Code function
- Biến môi trường
- Runtime
- Handler
- Layer
- Kích thước memory
- Timeout
- Cấu hình VPC
- Cấu hình Dead Letter Queue (DLQ)
- IAM role
- Mô tả
- Kiến trúc (x86\_64 hoặc arm64)
- Kích thước ephemeral storage
- Package type
- Code storage mode (chuyển giữa Lambda-managed và [self-managed S3 storage](03-07-03-configuration-self-managed-storage.md))
- Cấu hình logging
- Cấu hình file system
- SnapStart
- Cấu hình tracing

Các thiết lập vận hành như [reserved concurrency](03-09-01-configuration-concurrency.md) không kích hoạt việc publish version mới khi thay đổi.

## 3. Cấp permission

**📘 Theo docs AWS**

Bạn có thể dùng [resource-based policy](03-23-02-02-00-access-control-resource-based.md) hoặc [identity-based policy](03-23-02-01-00-access-control-identity-based.md) để cấp quyền truy cập function. Phạm vi của permission phụ thuộc vào việc bạn áp dụng policy cho function hay cho một version của function. Để biết thêm về tên tài nguyên function trong policy, xem [Fine-tuning the Resources and Conditions sections of policies](03-23-02-04-lambda-api-permissions-ref.md).

Bạn có thể đơn giản hóa việc quản lý event source và AWS Identity and Access Management (IAM) policy bằng cách dùng function alias. Xem thêm [Create an alias for a Lambda Event Function](03-07-14-00-configuration-aliases.md).
