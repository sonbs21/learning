# Viewing metrics for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Viewing metrics for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-metrics-view.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Dùng CloudWatch console để xem metric của Lambda Event Function. Trong console, bạn có thể lọc và sắp xếp function metric theo tên function, alias, version, hoặc event source mapping UUID.

**Để xem metric trên CloudWatch console**

1. Mở [trang Metrics](<https://console.aws.amazon.com/cloudwatch/home?region=us-east-1#metricsV2:graph=~();namespace=~'AWS*2fLambda>) (namespace `AWS/Lambda`) của CloudWatch console.
2. Trên tab **Browse**, trong **Metrics**, chọn một trong các dimension sau:
   - **By Function Name** (`FunctionName`) – Xem metric tổng hợp của mọi version và alias của một Event Function.
   - **By Resource** (`Resource`) – Xem metric của một version hoặc alias của Event Function.
   - **By Executed Version** (`ExecutedVersion`) – Xem metric của một tổ hợp alias và version. Dùng dimension `ExecutedVersion` để so sánh tỷ lệ lỗi của hai version của một Event Function cùng là target của một [weighted alias](03-07-14-00-configuration-aliases.md).
   - **By Event Source Mapping UUID** (`EventSourceMappingUUID`) – Xem metric của một event source mapping.
   - **Across All Functions** (không có) – Xem metric tổng hợp của mọi Event Function trong AWS Region hiện tại.
3. Chọn một metric. Metric sẽ tự động hiện trên đồ thị, cũng như trong tab **Graphed metrics**.

Mặc định, đồ thị dùng statistic `Sum` cho mọi metric. Để chọn statistic khác và tùy chỉnh đồ thị, dùng các tùy chọn trên tab **Graphed metrics**.

> **Lưu ý**
>
> Timestamp trên một metric cho biết lúc Event Function được gọi. Tùy thời gian chạy của invocation, thời điểm này có thể sớm hơn lúc metric được phát ra vài phút. Ví dụ, nếu Event Function có timeout 10 phút, hãy xem lùi về quá khứ hơn 10 phút để có metric chính xác.

Để biết thêm về CloudWatch, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/WhatIsCloudWatch.html).
