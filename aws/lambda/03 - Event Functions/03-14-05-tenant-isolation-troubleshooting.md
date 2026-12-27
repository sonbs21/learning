# Troubleshooting tenant isolation for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting tenant isolation for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [InvalidParameterValueException](#1-invalidparametervalueexception)
2. [TooManyRequestsException](#2-toomanyrequestsexception)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này nói về các vấn đề thường gặp khi dùng tenant isolation cho AWS Lambda.

## 1. InvalidParameterValueException

**📘 Theo docs AWS**

**Lỗi:** Tenant ID configuration not specified or passed to a function when tenant isolation is not enabled.

#### Nguyên nhân thường gặp

Lỗi này xảy ra khi invoke một function được cô lập theo tenant mà không có tenant ID, hoặc invoke một function không được cô lập theo tenant nhưng lại kèm tenant ID.

#### Cách khắc phục

Thêm tenant ID nếu function đã bật tenant isolation, hoặc bỏ tenant ID nếu function không bật tenant isolation.

## 2. TooManyRequestsException

**📘 Theo docs AWS**

**Lỗi:** Rate exceeded

#### Nguyên nhân thường gặp

Ngoài việc giới hạn tốc độ dựa trên [số concurrent execution tối đa](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) và [tốc độ scaling của function](03-09-03-scaling-behavior.md), Lambda giới hạn số execution environment gắn với tenant (đang hoạt động hoặc rảnh) có thể tồn tại cùng lúc ở mức tối đa 2.500 cho mỗi 1.000 concurrent execution của function.

#### Cách khắc phục

Để khắc phục vấn đề này, bạn có thể giảm tốc độ gửi các request invocation với tenant identifier khác nhau, [hiện thực retry với backoff và jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/), hoặc [yêu cầu tăng giới hạn concurrency của function](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html).

**💡 Giải thích thêm**

Ví dụ function có 1.000 concurrent execution thì có tối đa 2.500 environment theo tenant. Environment đang **rảnh** cũng bị tính, nên nếu 3.000 tenant khác nhau cùng gọi trong thời gian ngắn, bạn có thể gặp lỗi này dù số request chạy đồng thời vẫn thấp.
