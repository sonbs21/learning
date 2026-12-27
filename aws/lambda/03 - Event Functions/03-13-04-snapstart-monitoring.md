# Monitoring for Lambda SnapStart

> Nguồn: **AWS Lambda Developer Guide — Monitoring for Lambda SnapStart**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu cách ghi log và tính phí với SnapStart](#1-hiểu-cách-ghi-log-và-tính-phí-với-snapstart)
2. [X-Ray active tracing cho SnapStart](#2-x-ray-active-tracing-cho-snapstart)
3. [Các event Telemetry API cho SnapStart](#3-các-event-telemetry-api-cho-snapstart)
4. [Metric của Amazon API Gateway và function URL](#4-metric-của-amazon-api-gateway-và-function-url)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể giám sát các function Lambda SnapStart bằng Amazon CloudWatch, AWS X-Ray và [Telemetry API (truy cập dữ liệu telemetry theo thời gian thực cho extension)](03-17-04-00-telemetry-api.md).

> **Lưu ý**
>
> Các [biến môi trường](03-07-08-00-configuration-envvars.md) `AWS_LAMBDA_LOG_GROUP_NAME` và `AWS_LAMBDA_LOG_STREAM_NAME` không có trong các function Lambda SnapStart.

## 1. Hiểu cách ghi log và tính phí với SnapStart

**📘 Theo docs AWS**

Có một vài khác biệt trong định dạng [CloudWatch log stream](03-10-02-03-00-monitoring-cloudwatchlogs.md) của function dùng SnapStart:

- **Log khởi tạo** – Khi một execution environment mới được tạo, `REPORT` không có field `Init Duration`. Đó là vì Lambda khởi tạo function dùng SnapStart khi bạn tạo phiên bản, không phải trong lúc invoke. Với function dùng SnapStart, field `Init Duration` nằm trong bản ghi `INIT_REPORT`. Bản ghi này cho thấy chi tiết thời lượng của [giai đoạn Init](03-01-01-02-lambda-runtime-environment.md), gồm thời lượng của mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) `beforeCheckpoint`.
- **Log invocation** – Khi một execution environment mới được tạo, `REPORT` có các field `Restore Duration` và `Billed Restore Duration`:
  - `Restore Duration`: Thời gian Lambda khôi phục snapshot, nạp runtime và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục. Quá trình khôi phục snapshot có thể gồm thời gian dành cho các hoạt động ngoài MicroVM. Thời gian này được báo trong `Restore Duration`.
  - `Billed Restore Duration`: Thời gian Lambda nạp runtime và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục.

> **Lưu ý**
>
> Như mọi Lambda Event Function, phí thời lượng áp dụng cho code chạy trong function handler. Với function dùng SnapStart, phí thời lượng cũng áp dụng cho code khởi tạo khai báo ngoài handler, thời gian để runtime nạp, và mọi code chạy trong một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md).

Thời lượng cold start là tổng của `Restore Duration` + `Duration`.

Ví dụ sau là một truy vấn Lambda Insights trả về các phân vị độ trễ của function dùng SnapStart. Để biết thêm về truy vấn Lambda Insights, xem [Example workflow using queries to troubleshoot an Event Function](03-10-06-monitoring-insights.md).

```
filter @type = "REPORT"
  | parse @log /\d+:\/aws\/lambda\/(?<function>.*)/
  | parse @message /Restore Duration: (?<restoreDuration>.*?) ms/
  | stats
count(*) as invocations,
pct(@duration+coalesce(@initDuration,0)+coalesce(restoreDuration,0), 50) as p50,
pct(@duration+coalesce(@initDuration,0)+coalesce(restoreDuration,0), 90) as p90,
pct(@duration+coalesce(@initDuration,0)+coalesce(restoreDuration,0), 99) as p99,
pct(@duration+coalesce(@initDuration,0)+coalesce(restoreDuration,0), 99.9) as p99.9
group by function, (ispresent(@initDuration) or ispresent(restoreDuration)) as coldstart
  | sort by coldstart desc
```

**💡 Giải thích thêm**

| Bản ghi log | Xuất hiện khi | Field đáng xem |
| --- | --- | --- |
| `INIT_REPORT` | Publish phiên bản (tạo snapshot) | `Init Duration` |
| `REPORT` có `Restore Duration` | Invocation phải khôi phục environment mới (cold start) | `Restore Duration`, `Billed Restore Duration`, `Duration` |
| `REPORT` không có `Restore Duration` | Environment đã sẵn sàng (warm) | `Duration` |

Truy vấn trên tách kết quả thành hai nhóm qua cột `coldstart`, nên so được độ trễ cold start với warm.

## 2. X-Ray active tracing cho SnapStart

**📘 Theo docs AWS**

Bạn có thể dùng [X-Ray](03-10-04-services-xray.md) để theo dấu các request tới function Lambda SnapStart. Có một vài khác biệt ở các subsegment X-Ray của function dùng SnapStart:

- Không có subsegment `Initialization` cho function dùng SnapStart.
- Subsegment `Restore` cho thấy thời gian Lambda khôi phục snapshot, nạp runtime và chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khôi phục. Quá trình khôi phục snapshot có thể gồm thời gian dành cho các hoạt động ngoài MicroVM. Thời gian này được báo trong subsegment `Restore`. Bạn không bị tính phí cho thời gian ngoài microVM để khôi phục snapshot.

## 3. Các event Telemetry API cho SnapStart

**📘 Theo docs AWS**

Lambda gửi các event SnapStart sau tới [Telemetry API](03-17-04-00-telemetry-api.md):

- [`platform.restoreStart`](03-17-04-02-telemetry-schema-reference.md) – Cho thấy thời điểm [giai đoạn `Restore`](03-01-01-02-lambda-runtime-environment.md) bắt đầu.
- [`platform.restoreRuntimeDone`](03-17-04-02-telemetry-schema-reference.md) – Cho thấy giai đoạn `Restore` có thành công hay không. Lambda gửi message này khi runtime gửi một request runtime API `restore/next`. Có ba trạng thái: success, failure và timeout.
- [`platform.restoreReport`](03-17-04-02-telemetry-schema-reference.md) – Cho thấy giai đoạn `Restore` kéo dài bao lâu và bạn bị tính phí bao nhiêu mili giây trong giai đoạn này.

## 4. Metric của Amazon API Gateway và function URL

**📘 Theo docs AWS**

Nếu bạn tạo một web API [bằng API Gateway](03-11-02-00-services-apigateway.md), bạn có thể dùng metric [IntegrationLatency](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-metrics-and-dimensions.html) để đo độ trễ đầu cuối (thời gian từ khi API Gateway chuyển tiếp request tới backend cho tới khi nhận được response từ backend).

Nếu bạn dùng [Lambda function URL](03-08-09-00-urls-configuration.md), bạn có thể dùng metric [UrlRequestLatency](03-08-09-03-urls-monitoring.md) để đo độ trễ đầu cuối (thời gian từ khi function URL nhận request cho tới khi function URL trả về response).
