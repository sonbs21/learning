# Converting Lambda Telemetry API `Event` objects to OpenTelemetry Spans

> Nguồn: **AWS Lambda Developer Guide — Converting Lambda Telemetry API `Event` objects to OpenTelemetry Spans**
> <https://docs.aws.amazon.com/lambda/latest/dg/telemetry-otel-spans.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ánh xạ sang OTel Span bằng Span Event](#1-ánh-xạ-sang-otel-span-bằng-span-event)
2. [Ánh xạ sang OTel Span bằng Child Span](#2-ánh-xạ-sang-otel-span-bằng-child-span)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Schema của AWS Lambda Telemetry API tương thích về ngữ nghĩa với OpenTelemetry (OTel). Nghĩa là bạn có thể chuyển các đối tượng `Event` của AWS Lambda Telemetry API thành OpenTelemetry (OTel) Span. Khi chuyển, bạn không nên ánh xạ một đối tượng `Event` thành một OTel Span.

Thay vào đó, bạn nên trình bày cả ba sự kiện liên quan tới một giai đoạn vòng đời trong một OTel Span. Ví dụ, các sự kiện `start`, `runtimeDone` và `runtimeReport` biểu diễn một Event Function invocation. Hãy trình bày cả ba sự kiện này thành một OTel Span.

Bạn có thể chuyển các sự kiện bằng Span Event hoặc Child Span (span lồng nhau). Các bảng trên trang này mô tả ánh xạ giữa các thuộc tính trong schema của Telemetry API và các thuộc tính của OTel Span cho cả hai cách. Để biết thêm về OTel Span, xem [Span](https://opentelemetry.io/docs/reference/specification/trace/api/#span) trên trang **Tracing API** của website OpenTelemetry Docs.

**💡 Giải thích thêm**

- Trang này chỉ cần khi bạn **tự viết** extension xuất trace. Nếu chỉ muốn trace function Java bằng OpenTelemetry, dùng extension có sẵn như ADOT.
- `runtimeReport` ở trên chính là sự kiện `platform.report`.
- Một invocation gồm ba sự kiện `platform.start`, `platform.runtimeDone`, `platform.report`, gộp thành **một** span. Hai cách trên trang này chỉ khác ở chỗ các span nhỏ như `responseLatency` được ghi thành sự kiện bên trong span, hay thành span con.

## 1. Ánh xạ sang OTel Span bằng Span Event

**📘 Theo docs AWS**

Trong các bảng sau, `e` là sự kiện đến từ nguồn telemetry.

**Ánh xạ các sự kiện \*Start**

| OpenTelemetry | Schema của Lambda Telemetry API |
| --- | --- |
| `Span.Name` | Extension tạo giá trị này dựa trên field `type`. |
| `Span.StartTime` | Dùng `e.time`. |
| `Span.EndTime` | Không áp dụng, vì sự kiện chưa hoàn tất. |
| `Span.Kind` | Đặt là `Server`. |
| `Span.Status` | Đặt là `Unset`. |
| `Span.TraceId` | Parse AWS X-Ray header trong `e.tracing.value`, rồi dùng giá trị `TraceId`. |
| `Span.ParentId` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Parent`. |
| `Span.SpanId` | Dùng `e.tracing.spanId` nếu có. Nếu không, tạo một `SpanId` mới. |
| `Span.SpanContext.TraceState` | Không áp dụng với X-Ray trace context. |
| `Span.SpanContext.TraceFlags` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Sampled`. |
| `Span.Attributes` | Extension có thể thêm giá trị tùy chỉnh bất kỳ ở đây. |

**Ánh xạ các sự kiện \*RuntimeDone**

| OpenTelemetry | Schema của Lambda Telemetry API |
| --- | --- |
| `Span.Name` | Extension tạo giá trị dựa trên field `type`. |
| `Span.StartTime` | Dùng `e.time` từ sự kiện `*Start` tương ứng.<br />Hoặc dùng `e.time - e.metrics.durationMs`. |
| `Span.EndTime` | Không áp dụng, vì sự kiện chưa hoàn tất. |
| `Span.Kind` | Đặt là `Server`. |
| `Span.Status` | Nếu `e.status` khác `success`, đặt là `Error`.<br />Nếu không, đặt là `Ok`. |
| `Span.Events[]` | Dùng `e.spans[]`. |
| `Span.Events[i].Name` | Dùng `e.spans[i].name`. |
| `Span.Events[i].Time` | Dùng `e.spans[i].start`. |
| `Span.TraceId` | Parse AWS X-Ray header trong `e.tracing.value`, rồi dùng giá trị `TraceId`. |
| `Span.ParentId` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Parent`. |
| `Span.SpanId` | Dùng cùng `SpanId` từ sự kiện `*Start`. Nếu không có, dùng `e.tracing.spanId`, hoặc tạo một `SpanId` mới. |
| `Span.SpanContext.TraceState` | Không áp dụng với X-Ray trace context. |
| `Span.SpanContext.TraceFlags` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Sampled`. |
| `Span.Attributes` | Extension có thể thêm giá trị tùy chỉnh bất kỳ ở đây. |

**Ánh xạ các sự kiện \*Report**

| OpenTelemetry | Schema của Lambda Telemetry API |
| --- | --- |
| `Span.Name` | Extension tạo giá trị dựa trên field `type`. |
| `Span.StartTime` | Dùng `e.time` từ sự kiện `*Start` tương ứng.<br />Hoặc dùng `e.time - e.metrics.durationMs`. |
| `Span.EndTime` | Dùng `e.time`. |
| `Span.Kind` | Đặt là `Server`. |
| `Span.Status` | Dùng cùng giá trị với sự kiện `*RuntimeDone`. |
| `Span.TraceId` | Parse AWS X-Ray header trong `e.tracing.value`, rồi dùng giá trị `TraceId`. |
| `Span.ParentId` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Parent`. |
| `Span.SpanId` | Dùng cùng `SpanId` từ sự kiện `*Start`. Nếu không có, dùng `e.tracing.spanId`, hoặc tạo một `SpanId` mới. |
| `Span.SpanContext.TraceState` | Không áp dụng với X-Ray trace context. |
| `Span.SpanContext.TraceFlags` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Sampled`. |
| `Span.Attributes` | Extension có thể thêm giá trị tùy chỉnh bất kỳ ở đây. |

## 2. Ánh xạ sang OTel Span bằng Child Span

**📘 Theo docs AWS**

Bảng sau mô tả cách chuyển các sự kiện của Lambda Telemetry API thành OTel Span với Child Span (span lồng nhau) cho các Span `*RuntimeDone`. Với ánh xạ `*Start` và `*Report`, xem các bảng trong [Ánh xạ sang OTel Span bằng Span Event](#1-ánh-xạ-sang-otel-span-bằng-span-event), vì chúng giống nhau với Child Span. Trong bảng này, `e` là sự kiện đến từ nguồn telemetry.

**Ánh xạ các sự kiện \*RuntimeDone**

| OpenTelemetry | Schema của Lambda Telemetry API |
| --- | --- |
| `Span.Name` | Extension tạo giá trị dựa trên field `type`. |
| `Span.StartTime` | Dùng `e.time` từ sự kiện `*Start` tương ứng.<br />Hoặc dùng `e.time - e.metrics.durationMs`. |
| `Span.EndTime` | Không áp dụng, vì sự kiện chưa hoàn tất. |
| `Span.Kind` | Đặt là `Server`. |
| `Span.Status` | Nếu `e.status` khác `success`, đặt là `Error`.<br />Nếu không, đặt là `Ok`. |
| `Span.TraceId` | Parse AWS X-Ray header trong `e.tracing.value`, rồi dùng giá trị `TraceId`. |
| `Span.ParentId` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Parent`. |
| `Span.SpanId` | Dùng cùng `SpanId` từ sự kiện `*Start`. Nếu không có, dùng `e.tracing.spanId`, hoặc tạo một `SpanId` mới. |
| `Span.SpanContext.TraceState` | Không áp dụng với X-Ray trace context. |
| `Span.SpanContext.TraceFlags` | Parse X-Ray header trong `e.tracing.value`, rồi dùng giá trị `Sampled`. |
| `Span.Attributes` | Extension có thể thêm giá trị tùy chỉnh bất kỳ ở đây. |
| `ChildSpan[i].Name` | Dùng `e.spans[i].name`. |
| `ChildSpan[i].StartTime` | Dùng `e.spans[i].start`. |
| `ChildSpan[i].EndTime` | Dùng `e.spans[i].start + e.spans[i].durations`. |
| `ChildSpan[i].Kind` | Giống `Span.Kind` của span cha. |
| `ChildSpan[i].Status` | Giống `Span.Status` của span cha. |
| `ChildSpan[i].TraceId` | Giống `Span.TraceId` của span cha. |
| `ChildSpan[i].ParentId` | Dùng `Span.SpanId` của span cha. |
| `ChildSpan[i].SpanId` | Tạo một `SpanId` mới. |
| `ChildSpan[i].SpanContext.TraceState` | Không áp dụng với X-Ray trace context. |
| `ChildSpan[i].SpanContext.TraceFlags` | Giống `Span.SpanContext.TraceFlags` của span cha. |

**💡 Giải thích thêm**

Field thời lượng của span trong Telemetry API tên là `durationMs`, không phải `durations` như trong bảng.
