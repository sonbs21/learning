# Connection log của ALB

> Nguồn: [Connection logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-connection-logs.html)

- ELB cung cấp **connection log** ghi chi tiết về request gửi tới load balancer: **IP và port client**, **listener port**, **TLS cipher và protocol**, **latency TLS handshake**, **trạng thái kết nối**, và **chi tiết client certificate**. Dùng để phân tích mẫu request và xử lý sự cố.
- **Tùy chọn**, **tắt mặc định**. Bật xong, ELB lưu log thành **file nén** trong S3 bucket bạn chỉ định. Tắt được bất kỳ lúc nào.
- Trả phí **lưu trữ S3**, không trả phí băng thông ELB gửi log. Xem [Amazon S3 pricing](https://aws.amazon.com/s3/pricing/).

> **Quan trọng:** Log "legacy" vẫn dùng được, nhưng ALB nay có **log nâng cao qua CloudWatch Logs** (gửi tới CloudWatch Logs, Amazon Data Firehose, Amazon S3). Cấu hình ở tab **Integrations**. Xem [CloudWatch Logs cho ALB](../06-cloudwatch-logs.md).

**Nội dung:**
- [File connection log](#file-connection-log)
- [Entry của connection log](#entry-của-connection-log)
- [Ví dụ entry](#ví-dụ-entry)
- [Xử lý file connection log](#xử-lý-file-connection-log)
- [Bật connection log](02-enable-connection-logs.md) · [Tắt connection log](03-disable-connection-logs.md)

## File connection log

ELB công bố **một file log cho mỗi node** load balancer **mỗi 5 phút**. Giao log là **eventually consistent**; có thể giao **nhiều log cho cùng khoảng thời gian** — thường khi traffic cao.

Định dạng tên file:

```
bucket[/prefix]/AWSLogs/aws-account-id/elasticloadbalancing/region/yyyy/mm/dd/conn_log_aws-account-id_elasticloadbalancing_region_app.load-balancer-id_end-time_ip-address_random-string.log.gz
```

Ý nghĩa các phần (*bucket*, *prefix*, `AWSLogs`, *aws-account-id*, *region*, *yyyy/mm/dd*, *load-balancer-id*, *end-time*, *ip-address*, *random-string*) giống [file access log](../03-access-logs/01-access-logs.md#file-access-log); khác ở tiền tố **`conn_log_`**.

Ví dụ có prefix:

```
s3://amzn-s3-demo-logging-bucket/logging-prefix/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/conn_log_123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Ví dụ không có prefix:

```
s3://amzn-s3-demo-logging-bucket/AWSLogs/123456789012/elasticloadbalancing/us-east-2/2022/05/01/conn_log_123456789012_elasticloadbalancing_us-east-2_app.my-loadbalancer.1234567890abcdef_20220215T2340Z_172.160.001.192_20sg8hgm.log.gz
```

Lưu log **vô thời hạn**, hoặc dùng **S3 lifecycle rule** để archive/xóa. Xem [Object lifecycle management](https://docs.aws.amazon.com/AmazonS3/latest/userguide/object-lifecycle-mgmt.html).

## Entry của connection log

- **Mỗi lần thử kết nối** có **một entry**.
- Kết nối **không persistent** chỉ có một request → **một entry** access log và **một entry** connection log.
- Kết nối **persistent** có nhiều request → **nhiều entry** access log nhưng chỉ **một entry** connection log.

### Cú pháp

Các trường cách nhau bằng dấu cách. Trường mới được **thêm vào cuối**; có thể xuất hiện `-` ở cuối trước khi trường mới phát hành → cấu hình parser **dừng sau trường cuối cùng đã tài liệu hóa**.

| # | Trường | Mô tả |
|---|---|---|
| 1 | `timestamp` | Thời điểm (ISO 8601) load balancer thiết lập **thành công hoặc thất bại** kết nối. |
| 2 | `client_ip` | IP của client. |
| 3 | `client_port` | Port của client. |
| 4 | `listener_port` | Port của listener nhận request. |
| 5 | `tls_protocol` | [HTTPS listener] Protocol SSL/TLS dùng trong handshake. `-` với request không phải SSL/TLS. |
| 6 | `tls_cipher` | [HTTPS listener] **Cipher** SSL/TLS dùng trong handshake. `-` với request không phải SSL/TLS. |
| 7 | `tls_handshake_latency` | [HTTPS listener] Tổng thời gian (giây, độ chính xác ms) để handshake **thành công**. `-` nếu không phải SSL/TLS hoặc handshake không thành công. |
| 8 | `leaf_client_cert_subject` | [HTTPS listener] Subject name của **leaf client certificate**. `-` nếu không phải SSL/TLS, listener **không bật mTLS**, hoặc server không load/parse được leaf certificate. |
| 9 | `leaf_client_cert_validity` | [HTTPS listener] Thời hạn (`not-before`, `not-after`, ISO 8601) của leaf client certificate. `-` trong các trường hợp như trường 8. |
| 10 | `leaf_client_cert_serial_number` | [HTTPS listener] Serial number của leaf client certificate. `-` trong các trường hợp như trường 8. |
| 11 | `tls_verify_status` | [HTTPS listener] Trạng thái yêu cầu kết nối: `Success` nếu thành công; `Failed:$error_code` nếu thất bại. |
| 12 | `conn_trace_id` | **ID truy vết kết nối** — ID mờ duy nhất cho mỗi kết nối. Request sau của client chứa ID này trong entry **access log** → dùng làm **khóa ngoại** nối connection log và access log. |
| 13 | `tls_keyexchange` | [HTTPS listener] **Key exchange** dùng trong handshake TLS hoặc **PQ-TLS**. `-` với request không phải SSL/TLS. |
| 14 | `elb` | Resource ID của load balancer. Có thể chứa `/` — chú ý khi parse. |
| 15 | `ip_address` | IP của node load balancer xử lý request. Load balancer internal → IP private. |

> Ghi chú người dịch: trang gốc mô tả trường 6 `tls_cipher` là "SSL/TLS protocol" (chép từ trường 5) và trường 14 nhắc "access log entries" — đã sửa theo ngữ nghĩa.

### Mã lý do lỗi

Khi load balancer không thiết lập được kết nối, lý do được ghi vào connection log:

| Mã | Mô tả |
|---|---|
| `ClientCertMaxChainDepthExceeded` | Vượt độ sâu tối đa của chuỗi client certificate |
| `ClientCertMaxSizeExceeded` | Vượt kích thước tối đa của client certificate |
| `ClientCertCrlHit` | Client certificate đã bị CA **thu hồi** |
| `ClientCertCrlProcessingError` | Lỗi xử lý CRL |
| `ClientCertUntrusted` | Client certificate **không tin cậy** |
| `ClientCertNotYetValid` | Client certificate **chưa có hiệu lực** |
| `ClientCertExpired` | Client certificate **hết hạn** |
| `ClientCertTypeUnsupported` | Loại client certificate không hỗ trợ |
| `ClientCertInvalid` | Client certificate không hợp lệ |
| `ClientCertPurposeInvalid` | Mục đích (purpose) của client certificate không hợp lệ |
| `ClientCertRejected` | Client certificate bị **custom server validation** từ chối |
| `UnmappedConnectionError` | Lỗi kết nối runtime chưa được ánh xạ |
| `ClientCertIncompatible` | Client certificate **không tương thích** với security policy của listener |

## Ví dụ entry

Các ví dụ được ngắt dòng cho dễ đọc (thực tế mỗi entry nằm trên một dòng).

Kết nối **thành công**, HTTPS listener port 443, bật **mTLS verify**:

```
2023-10-04T17:05:15.514108Z 203.0.113.1 36280 443 TLSv1.2 ECDHE-RSA-AES128-GCM-SHA256 4.036 
"CN=amazondomains.com,O=endEntity,L=Seattle,ST=Washington,C=US" NotBefore=2023-09-21T22:43:21Z;NotAfter=2026-06-17T22:43:21Z 
FEF257372D5C14D4 Success TID_3180a73013c8ca4bac2f731159d4b0fe
```

Kết nối **thất bại**, cùng cấu hình:

```
2023-10-04T17:05:15.514108Z 203.0.113.1 36280 443 TLSv1.2 ECDHE-RSA-AES128-GCM-SHA256 - 
"CN=amazondomains.com,O=endEntity,L=Seattle,ST=Washington,C=US" NotBefore=2023-09-21T22:43:21Z;NotAfter=2026-06-17T22:43:21Z 
FEF257372D5C14D4 Failed:ClientCertUntrusted TID_1c71a68d70587445ad5127ff8b2687d7
```

## Xử lý file connection log

- File được **nén**. Mở bằng S3 console thì được giải nén và hiển thị; tải về phải tự giải nén.
- Traffic lớn có thể sinh **hàng gigabyte** log → dùng công cụ phân tích **song song**: **Amazon Athena** (truy vấn S3 bằng SQL chuẩn), Loggly, Splunk, Sumo Logic.
