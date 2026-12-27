# Troubleshoot VPC Flow Logs

> Nguồn: **Amazon VPC User Guide — Troubleshoot VPC Flow Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Flow log record không đầy đủ](#1-flow-log-record-không-đầy-đủ)
2. [Flow log đang active nhưng không có flow log record hoặc log group](#2-flow-log-đang-active-nhưng-không-có-flow-log-record-hoặc-log-group)
3. [Lỗi 'LogDestinationNotFoundException' hoặc 'Access Denied for LogDestination'](#3-lỗi-logdestinationnotfoundexception-hoặc-access-denied-for-logdestination)
4. [Vượt giới hạn Amazon S3 bucket policy](#4-vượt-giới-hạn-amazon-s3-bucket-policy)
5. [LogDestination undeliverable](#5-logdestination-undeliverable)
6. [Kích thước dữ liệu flow log không khớp với dữ liệu tính phí](#6-kích-thước-dữ-liệu-flow-log-không-khớp-với-dữ-liệu-tính-phí)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là các sự cố có thể gặp khi làm việc với flow log.

---

<a id="flow-logs-troubleshooting-incomplete-records"></a>

## 1. Flow log record không đầy đủ

**📘 Theo docs AWS**

**Vấn đề**

Các flow log record không đầy đủ hoặc không còn được publish.

**Nguyên nhân**

Có thể có vấn đề khi phân phối flow log tới CloudWatch Logs log group, hoặc [có thể có các mục SkipData](08-01-03-flow-logs-records-examples.md#flow-log-example-no-data).

**Giải pháp**

Kiểm tra tab **Flow logs** của VPC, subnet hoặc network interface. Bạn không thể mô tả flow log của một VPC hoặc subnet được chia sẻ với bạn. Tuy nhiên, bạn có thể mô tả flow log của một network interface do bạn tạo trong VPC hoặc subnet được chia sẻ với bạn. Nếu có lỗi, chúng xuất hiện ở cột **Status**. Hoặc, dùng lệnh [describe-flow-logs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-flow-logs.html) và kiểm tra giá trị trả về trong field `DeliverLogsErrorMessage`.

Sau đây là các giá trị lỗi có thể có của trạng thái:

- `Rate limited`: Lỗi này có thể xảy ra khi số flow log record của một network interface vượt quá số tối đa có thể publish trong một khung thời gian nhất định. Lỗi này cũng có thể xảy ra nếu bạn đã đạt quota về số CloudWatch Logs log group có thể tạo. Để biết thêm thông tin, xem [CloudWatch service quotas](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_limits.html) trong *Amazon CloudWatch User Guide*.
- `Access error`: Lỗi này có thể xảy ra vì một trong các lý do sau:
  - IAM role của flow log không đủ quyền để publish flow log record tới CloudWatch log group
  - IAM role không có trust relationship với dịch vụ flow logs
  - Trust relationship không chỉ định dịch vụ flow logs làm principal

  Để biết thêm thông tin, xem [IAM role for publishing flow logs to CloudWatch Logs](08-01-06-01-flow-logs-iam-role.md).
- `Unknown error`: Đã xảy ra lỗi nội bộ trong dịch vụ flow logs.

---

<a id="flow-logs-troubleshooting-no-log-group"></a>

## 2. Flow log đang active nhưng không có flow log record hoặc log group

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã tạo một flow log, và Amazon VPC hoặc Amazon EC2 console hiển thị flow log là `Active`. Tuy nhiên, bạn không thấy log stream nào trong CloudWatch Logs hoặc log file nào trong Amazon S3 bucket.

**Nguyên nhân có thể**

- Flow log vẫn đang được tạo. Trong một số trường hợp, có thể mất từ 10 phút trở lên sau khi bạn tạo flow log để log group được tạo và dữ liệu được hiển thị.
- Chưa có traffic nào được ghi cho các network interface. Log group trong CloudWatch Logs chỉ được tạo khi có traffic được ghi.

**Giải pháp**

Chờ vài phút để log group được tạo, hoặc để có traffic được ghi.

---

<a id="flow-logs-troubleshooting-not-found"></a>

## 3. Lỗi 'LogDestinationNotFoundException' hoặc 'Access Denied for LogDestination'

**📘 Theo docs AWS**

**Vấn đề**

Bạn gặp lỗi `Access Denied for LogDestination` hoặc `LogDestinationNotFoundException` khi tạo flow log.

**Nguyên nhân có thể**

- Khi tạo flow log publish dữ liệu tới Amazon S3 bucket, lỗi này cho biết không tìm thấy S3 bucket đã chỉ định. Nó cũng có thể có nghĩa là bucket policy không cho phép phân phối log tới bucket.
- Khi tạo flow log publish dữ liệu tới Amazon CloudWatch Logs, lỗi này cho biết IAM role không cho phép phân phối log tới log group.

**Giải pháp**

- Khi publish tới Amazon S3, đảm bảo bạn đã chỉ định ARN của một S3 bucket đang có, và ARN đúng định dạng. Nếu bạn không sở hữu S3 bucket, xác minh [bucket policy](08-01-07-02-flow-logs-s3-permissions.md) có các quyền cần thiết và dùng đúng account ID và tên bucket trong ARN.
- Khi publish tới CloudWatch Logs, xác minh [IAM role](08-01-06-01-flow-logs-iam-role.md) có các quyền cần thiết.

---

<a id="flow-logs-troubleshooting-policy-limit"></a>

## 4. Vượt giới hạn Amazon S3 bucket policy

**📘 Theo docs AWS**

**Vấn đề**

Bạn gặp lỗi sau khi cố tạo flow log: `LogDestinationPermissionIssueException`.

**Nguyên nhân có thể**

Amazon S3 bucket policy bị giới hạn ở kích thước 20 KB.

Mỗi lần bạn tạo flow log publish tới Amazon S3 bucket, AWS tự động thêm bucket ARN đã chỉ định, gồm cả đường dẫn thư mục, vào phần tử `Resource` trong policy của bucket.

Tạo nhiều flow log publish tới cùng một bucket có thể khiến bạn vượt giới hạn bucket policy.

**Giải pháp**

- Dọn bucket policy bằng cách gỡ các mục flow log không còn cần.
- Cấp quyền cho toàn bộ bucket bằng cách thay các mục flow log riêng lẻ bằng nội dung sau.

  ```
  arn:aws:s3:::bucket_name/*
  ```

  Nếu bạn cấp quyền cho toàn bộ bucket, các flow log subscription mới không thêm quyền mới vào bucket policy.

---

<a id="flow-logs-troubleshooting-kms-id"></a>

## 5. LogDestination undeliverable

**📘 Theo docs AWS**

**Vấn đề**

Bạn gặp lỗi sau khi cố tạo flow log: `LogDestination <bucket name> is undeliverable`.

**Nguyên nhân có thể**

Amazon S3 bucket đích được mã hóa bằng server-side encryption with AWS KMS (SSE-KMS), và mã hóa mặc định của bucket là một KMS key ID.

**Giải pháp**

Giá trị phải là KMS key ARN. Đổi kiểu mã hóa mặc định của S3 từ KMS key ID sang KMS key ARN. Để biết thêm thông tin, xem [Configuring default encryption](https://docs.aws.amazon.com/AmazonS3/latest/userguide/default-bucket-encryption.html) trong *Amazon Simple Storage Service User Guide*.

---

<a id="flow-logs-data-size-mismatch"></a>

## 6. Kích thước dữ liệu flow log không khớp với dữ liệu tính phí

**📘 Theo docs AWS**

**Vấn đề**

Tổng kích thước dữ liệu flow log không khớp với kích thước trong dữ liệu tính phí.

**Nguyên nhân có thể**

Có thể có các mục SKIPDATA trong flow log. Xem [No data and skipped records](08-01-03-flow-logs-records-examples.md#flow-log-example-no-data) để biết giải thích về các mục SKIPDATA.

**Giải pháp**

Xác nhận có các mục SKIPDATA trong log bằng cách truy vấn các giá trị khác nhau của field log-status.

Các truy vấn mẫu để kiểm tra SKIPDATA:

CW Insights:

```
fields @timestamp, @message, @logStream, @log
| filter interfaceId = 'eni-123'
| stats count(*) by interfaceId, logStatus
| sort by interfaceId, logStatus
```

Athena:

```
SELECT log_status, interface_id, count(1)
FROM vpc_flow_logs
WHERE interface_id IN ('eni-1', 'eni-2', 'eni-3')
GROUP BY log_status, interface_id
```
