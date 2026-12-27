# Troubleshooting SnapStart errors for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting SnapStart errors for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [SnapStartNotReadyException](#1-snapstartnotreadyexception)
2. [SnapStartTimeoutException](#2-snapstarttimeoutexception)
3. [500 Internal Service Error](#3-500-internal-service-error)
4. [401 Unauthorized](#4-401-unauthorized)
5. [UnknownHostException (Java)](#5-unknownhostexception-java)
6. [Tạo snapshot thất bại](#6-tạo-snapshot-thất-bại)
7. [Độ trễ khi tạo snapshot](#7-độ-trễ-khi-tạo-snapshot)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này nói về các vấn đề thường gặp khi dùng Lambda SnapStart, gồm lỗi tạo snapshot, lỗi timeout và lỗi nội bộ của service.

**💡 Giải thích thêm**

| Triệu chứng | Lúc nào | Việc cần làm |
| --- | --- | --- |
| `SnapStartNotReadyException` | Invoke | Chờ phiên bản `Active` rồi invoke lại |
| `SnapStartTimeoutException` | Invoke | Rút ngắn hook sau khôi phục xuống dưới 10 giây |
| 500 Internal Service Error | Publish | Publish lại |
| 401 Unauthorized | Gọi extension Parameters and Secrets | Lấy session token qua credential provider chain |
| Lỗi certificate hoặc `UnknownHostException` | Gọi mạng (Java 11) | Đặt `networkaddress.cache.negative.ttl` là 0 |
| Tạo snapshot thất bại | Publish | Xem CloudWatch Logs, tìm hook trước checkpoint bị timeout |
| Ở `Pending` lâu | Publish | Chờ ít nhất 15 phút |

## 1. SnapStartNotReadyException

**📘 Theo docs AWS**

**Lỗi:** An error occurred (SnapStartNotReadyException) when calling the Invoke20150331 operation: Lambda is initializing your Event Function. It will be ready to invoke once your function state becomes ACTIVE.

#### Nguyên nhân thường gặp

Lỗi này xảy ra khi bạn cố invoke một phiên bản function đang ở [trạng thái](03-13-01-snapstart-activate.md) `Inactive`. Phiên bản function trở thành `Inactive` khi nó không được invoke trong 14 ngày hoặc khi Lambda định kỳ thu hồi execution environment.

#### Cách khắc phục

Chờ tới khi phiên bản function đạt trạng thái `Active`, rồi invoke lại.

## 2. SnapStartTimeoutException

**📘 Theo docs AWS**

**Vấn đề:** Bạn nhận `SnapStartTimeoutException` khi cố invoke một phiên bản function dùng SnapStart.

#### Nguyên nhân thường gặp

Trong giai đoạn [Restore](03-01-01-02-lambda-runtime-environment.md), Lambda khôi phục Java runtime và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục. Nếu một runtime hook sau khôi phục chạy lâu hơn 10 giây, giai đoạn `Restore` bị timeout và bạn nhận lỗi khi cố invoke function. Các vấn đề về kết nối mạng và credential cũng có thể gây timeout ở giai đoạn `Restore`.

#### Cách khắc phục

Kiểm tra CloudWatch log của function để tìm các lỗi timeout xảy ra trong giai đoạn [Restore](03-01-01-02-lambda-runtime-environment.md). Đảm bảo mọi hook sau khôi phục hoàn thành trong chưa tới 10 giây.

**Ví dụ CloudWatch log**

```
{ "cause": "Lambda couldn't restore the snapshot within the timeout limit. (Service: Lambda, Status Code: 408, Request ID: 11a222c3-410f-427c-ab22-931d6bcbf4f2)", "error": "Lambda.SnapStartTimeoutException"}
```

## 3. 500 Internal Service Error

**📘 Theo docs AWS**

**Lỗi:** Lambda was unable to create a new snapshot because you have reached your concurrent snapshot creation limit.

#### Nguyên nhân thường gặp

Lỗi 500 là lỗi nội bộ của chính dịch vụ Lambda, không phải vấn đề với function hay code của bạn. Các lỗi này thường không liên tục.

#### Cách khắc phục

Thử publish lại phiên bản function.

**💡 Giải thích thêm**

Thông báo lỗi nói bạn đã đạt giới hạn số snapshot được tạo đồng thời. Vì vậy, nếu bạn đang publish nhiều phiên bản cùng lúc (vd CI/CD deploy hàng loạt function), hãy giãn chúng ra rồi thử lại.

## 4. 401 Unauthorized

**📘 Theo docs AWS**

**Lỗi:** Bad session token or header key

#### Nguyên nhân thường gặp

Lỗi này xảy ra khi bạn dùng [AWS Systems Manager Parameter Store and AWS Secrets Manager extension](03-11-16-with-secrets-manager.md) với Lambda SnapStart. Khi function của bạn dùng SnapStart, nó lấy credential từ một container endpoint, và Lambda không đặt biến môi trường `AWS_SESSION_TOKEN`. Nếu function của bạn đặt header `X-Aws-Parameters-Secrets-Token` từ biến môi trường đó, header sẽ rỗng và extension từ chối request.

#### Cách khắc phục

Để sửa lỗi này, hãy dùng credential provider chain của AWS SDK để lấy session token thay vì đọc trực tiếp biến môi trường `AWS_SESSION_TOKEN`. Đặt header `X-Aws-Parameters-Secrets-Token` là token do provider chain trả về. Credential provider chain trả về đúng session token trong mọi chế độ khởi tạo, kể cả SnapStart. Để xem code ví dụ, xem [Use Secrets Manager secrets in Lambda Event Functions](03-11-16-with-secrets-manager.md).

## 5. UnknownHostException (Java)

**📘 Theo docs AWS**

**Lỗi:** Unable to execute HTTP request: Certificate for `abc.us-east-1.amazonaws.com` doesn't match any of the subject alternative names.

#### Nguyên nhân thường gặp

Lambda Event Function đã cache sẵn các DNS response. Nếu bạn dùng thêm một DNS cache khác với SnapStart, bạn có thể gặp timeout kết nối khi function được khôi phục từ snapshot.

#### Cách khắc phục

Để tránh lỗi `UnknownHostException` trong runtime Java 11, chúng tôi khuyến nghị đặt `networkaddress.cache.negative.ttl` là 0. Trong runtime Java 17 trở lên, bước này không cần thiết. Bạn có thể đặt thuộc tính này cho một Lambda Event Function bằng biến môi trường `AWS_LAMBDA_JAVA_NETWORKADDRESS_CACHE_NEGATIVE_TTL=0`.

**💡 Giải thích thêm**

Tiêu đề mục là `UnknownHostException` nhưng thông báo lỗi mẫu lại là lỗi **certificate không khớp tên**. Cài đặt `negative.ttl` chỉ liên quan tới cache các lần phân giải DNS **thất bại**. Nếu bạn gặp đúng lỗi certificate ở trên, hãy thử thêm cách đặt `networkaddress.cache.ttl` là 0 ở trang [Maximize Lambda SnapStart performance](03-13-06-snapstart-best-practices.md), vì cài đặt đó mới tắt cache các địa chỉ đã phân giải được.

## 6. Tạo snapshot thất bại

**📘 Theo docs AWS**

**Lỗi:** AWS Lambda could not invoke your SnapStart function. If this error persists, check your function's CloudWatch logs for initialization errors.

#### Cách khắc phục

Xem Amazon CloudWatch log của function để tìm các [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) trước checkpoint bị timeout. Bạn cũng có thể thử publish một phiên bản function mới, việc này đôi khi giải quyết được vấn đề.

## 7. Độ trễ khi tạo snapshot

**📘 Theo docs AWS**

**Vấn đề:** Khi bạn publish một phiên bản function mới, function ở [trạng thái](03-13-01-snapstart-activate.md) `Pending` trong thời gian dài.

#### Nguyên nhân thường gặp

Khi Lambda tạo snapshot, code khởi tạo của bạn có thể chạy tới 15 phút. Giới hạn thời gian là 130 giây hoặc [function timeout đã cấu hình](03-07-07-configuration-timeout.md) (tối đa 900 giây, kể cả khi function timeout dài hơn), tùy giá trị nào lớn hơn.

Nếu function của bạn được [gắn vào một VPC](03-07-09-configuration-vpc.md), Lambda có thể còn phải tạo các network interface trước khi function trở thành `Active`. Nếu bạn cố invoke phiên bản function trong lúc function đang `Pending`, bạn có thể nhận lỗi 409 `ResourceConflictException`. Nếu function được invoke qua một endpoint Amazon API Gateway, bạn có thể nhận lỗi 500 trong API Gateway.

#### Cách khắc phục

Chờ ít nhất 15 phút để phiên bản function khởi tạo xong rồi mới invoke.
