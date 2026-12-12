# Health check log của ALB

> Nguồn: [Health check logs](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-health-check-logs.html)

- ELB cung cấp **health check log** ghi chi tiết trạng thái health check của target đã đăng ký, **kể cả lý do thất bại**. Hỗ trợ target là **EC2 instance**, **IP** và **Lambda function**.
- Mỗi entry gồm: **loại** health check request/kết nối, **timestamp**, **địa chỉ target**, **target group ID**, **trạng thái sức khỏe**, **reason code**. Dùng để phân tích mẫu sức khỏe target, theo dõi chuyển trạng thái, xử lý sự cố.
- **Tùy chọn**, **tắt mặc định**. Bật xong, ELB lưu log thành **file nén** trong S3 bucket. Tắt được bất kỳ lúc nào.
- Trả phí **lưu trữ S3**, không trả phí băng thông ELB gửi log.

> **Quan trọng:** Log "legacy" vẫn dùng được, nhưng ALB nay có **log nâng cao qua CloudWatch Logs**. Cấu hình ở tab **Integrations**. Xem [CloudWatch Logs cho ALB](../06-cloudwatch-logs.md).

**Nội dung:**
- [File health check log](#file-health-check-log)
- [Entry của health check log](#entry-của-health-check-log)
- [Ví dụ entry](#ví-dụ-entry)
- [Cấu hình thông báo giao log](#cấu-hình-thông-báo-giao-log)
- [Xử lý file health check log](#xử-lý-file-health-check-log)
- [Bật health check log](02-enable-health-check-logs.md) · [Tắt health check log](03-disable-health-check-logs.md)

## File health check log

ELB công bố **một file log cho mỗi node** load balancer **mỗi 5 phút**. Có thể giao **nhiều log cho cùng khoảng thời gian** khi gắn **nhiều target** hoặc đặt **health check interval nhỏ** (ví dụ 5 giây).

Định dạng tên file:

```
bucket[/prefix]/AWSLogs/aws-account-id/elasticloadbalancing/region/yyyy/mm/dd/health_check_log_aws-account-id_elasticloadbalancing_region_app.load-balancer-id_end-time_ip-address_random-string.log.gz
```

Ý nghĩa các phần giống [file access log](../03-access-logs/01-access-logs.md#file-access-log); khác ở tiền tố **`health_check_log_`**.

Ví dụ có prefix:

```
s3://amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/health_check_log_123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Ví dụ không có prefix:

```
s3://amzn-s3-demo-logging-bucket/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/health_check_log_123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Lưu log vô thời hạn, hoặc dùng **S3 lifecycle rule** để archive/xóa.

## Entry của health check log

ELB ghi kết quả health check (kể cả lý do thất bại) cho **mọi target đã đăng ký**. **Mỗi entry** là kết quả **một lần health check** cho **một target**.

### Cú pháp

Các trường cách nhau bằng dấu cách; trường mới thêm vào cuối → cấu hình parser dừng sau trường cuối cùng đã tài liệu hóa.

| # | Trường | Mô tả |
|---|---|---|
| 1 | `type` | Loại health check request/kết nối (bỏ qua giá trị khác): `http`; `https` (HTTP qua TLS); `h2` (HTTP/2 qua TLS); `grpc`; `lambda` (Lambda function). |
| 2 | `time` | Thời điểm **bắt đầu** health check trên target (ISO 8601). |
| 3 | `latency` | Tổng thời gian (giây) để hoàn tất health check. |
| 4 | `target_addr` | IP và port của target dạng `IP:Port`; là **ARN của Lambda** nếu target là Lambda. |
| 5 | `target_group_id` | Tên target group mà target thuộc về. |
| 6 | `status` | `PASS` nếu health check thành công, `FAIL` nếu thất bại. |
| 7 | `status_code` | Mã response target trả cho health check request. |
| 8 | `reason_code` | Lý do thất bại (xem [Mã lý do lỗi](#mã-lý-do-lỗi)). |
| 9 | `elb` | Resource ID của load balancer. Có thể chứa `/` — chú ý khi parse. |
| 10 | `ip_address` | IP của node load balancer xử lý request. Load balancer internal → IP private. |

### Mã lý do lỗi

| Mã | Mô tả |
|---|---|
| `TimedOut` | Kết nối tới target **hết thời gian chờ**, hoặc target **không phản hồi** trong health check timeout. Có thể do security group của target **chặn inbound** trên health check port, target phản hồi chậm, hoặc TLS handshake không xong kịp. |
| `ConnectionReset` | Target **reset** hoặc đóng kết nối trước khi trả response hợp lệ. |
| `ResponseCodeMismatch` | Status code của response **không khớp** status code đã cấu hình. |
| `ResponseStringMismatch` | Body response **không chứa chuỗi** đã cấu hình trong health check. |
| `InternalError` | Lỗi nội bộ của load balancer. |
| `TargetError` | Target trả mã lỗi **5xx** cho health check request. |
| `GRPCStatusHeaderEmpty` | Response gRPC có header `grpc-status` **không có giá trị**. |
| `GRPCUnexpectedStatus` | Target gRPC trả `grpc-status` **không mong đợi**. |

> **Lưu ý:** Mã `TimedOut` mới **thay thế** hai mã `RequestTimedOut` và `ConnectionTimedOut`.

## Ví dụ entry

Health check **thành công**:

```
http 2025-10-31T12:44:59.875678Z 0.019584011 172.31.20.97:80 HCLogsTestIPs PASS 200 -
```

Health check **thất bại**:

```
http 2025-10-31T12:44:58.901409Z 1.121980746 172.31.31.9:80 HCLogsTestIPs FAIL 502 TargetError
```

> Ghi chú người dịch: hai ví dụ ở trang gốc chỉ có 8 trường đầu (không có `elb`, `ip_address`).

## Cấu hình thông báo giao log

Dùng **Amazon S3 Event Notifications**. ELB giao log bằng **`PutObject`**, **`CreateMultipartUpload`** và **`POST Object`** — đưa cả ba event vào cấu hình để nhận đủ thông báo.

## Xử lý file health check log

- File được **nén**; tải về phải giải nén.
- Lượng log lớn → dùng công cụ phân tích **song song**: **Amazon Athena**, Loggly, Splunk, Sumo Logic.
