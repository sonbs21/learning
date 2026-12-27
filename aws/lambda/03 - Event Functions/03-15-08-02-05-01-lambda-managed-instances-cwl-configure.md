# Configuring CloudWatch log groups

> Nguồn: **AWS Lambda Developer Guide — Configuring CloudWatch log groups**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-cwl-configure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Log stream](#1-log-stream)
2. [Cấu hình một log group tùy chỉnh](#2-cấu-hình-một-log-group-tùy-chỉnh)
3. [Quyền của operator role](#3-quyền-của-operator-role)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, Lambda tạo một log group tên `/aws/lambda/capacity-provider/<capacity-provider-name>` cho capacity provider. Để gửi log tới một log group khác, dùng Lambda console, AWS CLI, hoặc các lệnh API `CreateCapacityProvider` và `UpdateCapacityProvider`.

Khi bạn cấu hình một log group tùy chỉnh, tên phải theo [quy tắc đặt tên của CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_CreateLogGroup.html). Ngoài ra, tên log group tùy chỉnh không được bắt đầu bằng chuỗi `aws/`. Nếu bạn tạo một log group tùy chỉnh bắt đầu bằng `aws/`, Lambda không tạo được log group, và capacity provider không gửi log tới CloudWatch.

## 1. Log stream

**📘 Theo docs AWS**

Trong log group, Lambda tạo log stream theo định dạng đặt tên sau:

```
<capacity-provider-name>/managed-instances
```

Ví dụ, với một capacity provider tên `my-capacity-provider`, log stream là:

```
my-capacity-provider/managed-instances
```

## 2. Cấu hình một log group tùy chỉnh

**📘 Theo docs AWS**

**Để đổi log group của một capacity provider (console), làm theo:**

1. Mở [trang Capacity providers](https://console.aws.amazon.com/lambda/home#/capacity-providers) của Lambda console.
2. Chọn một capacity provider.
3. Chọn **Additional configuration**.
4. Trong mục **Logging configuration**, chọn **Edit**.
5. Nhập tên CloudWatch Logs log group mà bạn muốn capacity provider gửi log tới. Nếu bạn nhập tên một log group có sẵn, capacity provider dùng group đó. Nếu chưa có log group nào với tên bạn nhập, Lambda tạo một log group mới với tên đó.
6. Chọn **Save**.

**Để đổi log group của một capacity provider (AWS CLI):**

- Để đổi log group của một capacity provider có sẵn, dùng lệnh [update-capacity-provider](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-capacity-provider.html).

```
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --telemetry-config LoggingConfig={LogGroup=myLogGroup}
```

**Để chỉ định một log group tùy chỉnh khi tạo capacity provider (AWS CLI):**

- Để chỉ định một log group tùy chỉnh khi tạo capacity provider mới, dùng tùy chọn `--telemetry-config` trong lệnh [create-capacity-provider](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-capacity-provider.html).

```
aws lambda create-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --vpc-config SubnetIds=subnet-12345,subnet-67890,SecurityGroupIds=sg-12345 \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::123456789012:role/MyOperatorRole \
  --telemetry-config LoggingConfig={LogGroup=myLogGroup}
```

## 3. Quyền của operator role

**📘 Theo docs AWS**

Để capacity provider gửi được log tới CloudWatch Logs, operator role phải có quyền [logs:PutLogEvents](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_PutLogEvents.html). Lambda không tự động thêm quyền này. Nếu operator role chưa có, hãy thêm nó trước khi tạo capacity provider. Quyền này có trong managed policy `AWSLambdaManagedEC2ResourceOperator`.

Để biết thêm về operator role, xem [Lambda operator role for Lambda Managed Instances](03-15-02-05-lambda-managed-instances-operator-role.md).
