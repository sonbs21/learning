# Considerations for custom metrics in a predictive scaling policy

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Considerations for custom metrics in a predictive scaling policy**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/custom-metrics-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Search expression*, *group metrics*, tên lệnh, hàm và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-05-00-predictive-scaling-customized-metric-specification.md](08-07-05-00-predictive-scaling-customized-metric-specification.md)

---

## 1. Các lưu ý khi gặp sự cố

**📘 Theo docs AWS**

Nếu có sự cố xảy ra khi dùng custom metric, AWS khuyến nghị bạn làm như sau:

- Nếu có thông báo lỗi, hãy đọc thông báo và giải quyết vấn đề nó báo cáo, nếu có thể.
- Nếu sự cố xảy ra khi bạn cố dùng search expression trong kịch bản blue/green deployment, trước tiên hãy đảm bảo bạn hiểu cách tạo search expression tìm khớp một phần (partial match) thay vì khớp chính xác (exact match). Ngoài ra, kiểm tra query của bạn chỉ tìm thấy các Auto Scaling group đang chạy ứng dụng cụ thể đó. Để biết thêm về cú pháp search expression, xem [CloudWatch search expression syntax](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/search-expression-syntax.html) trong *Amazon CloudWatch User Guide*.
- Nếu bạn không xác thực expression trước, lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html) sẽ xác thực nó khi bạn tạo scaling policy. Tuy nhiên, có khả năng lệnh này không xác định được nguyên nhân chính xác của các lỗi phát hiện được. Để sửa các vấn đề, hãy khắc phục các lỗi bạn nhận được trong response của request tới lệnh [get-metric-data](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/get-metric-data.html). Bạn cũng có thể khắc phục expression từ CloudWatch console.
- Khi bạn xem biểu đồ **Load** và **Capacity** trên console, biểu đồ **Capacity** có thể không hiển thị dữ liệu nào. Để đảm bảo các biểu đồ có dữ liệu đầy đủ, hãy đảm bảo bạn luôn bật group metrics cho các Auto Scaling group. Để biết thêm, xem [Enable Auto Scaling group metrics (console)](../10%20-%20Monitor/10-03-02-ec2-auto-scaling-metrics.md#4-bật-auto-scaling-group-metrics-console).
- Capacity metric specification chỉ hữu ích cho blue/green deployment khi bạn có ứng dụng chạy trong các Auto Scaling group khác nhau suốt vòng đời của nó. Custom metric này cho phép bạn cung cấp tổng capacity của nhiều Auto Scaling group. Predictive scaling dùng nó để hiển thị dữ liệu lịch sử trong biểu đồ **Capacity** trên console.
- Bạn phải chỉ định `false` cho `ReturnData` nếu `MetricDataQueries` chỉ định hàm SEARCH() một mình mà không có hàm toán học như SUM(). Đó là vì search expression có thể trả về nhiều time series, còn một metric specification dựa trên expression chỉ có thể trả về một time series.
- Mọi metric tham gia vào một search expression nên có cùng resolution.

**💡 Giải thích thêm**

| Triệu chứng / tình huống | Cách làm theo trang |
|---|---|
| Có thông báo lỗi | Đọc và sửa theo thông báo |
| Search expression (blue/green) không như ý | Dùng partial match; query chỉ khớp group của đúng ứng dụng |
| `put-scaling-policy` báo lỗi không rõ | Chạy `get-metric-data` (hoặc CloudWatch console) để thấy lỗi cụ thể |
| Biểu đồ **Capacity** trống | Bật group metrics cho các group |
| Capacity metric specification | Chỉ cần khi ứng dụng chạy qua nhiều group (blue/green) |
| `SEARCH()` đứng một mình | `ReturnData: false` — vì có thể ra nhiều time series; bọc trong `SUM()` để ra một |
| Nhiều metric trong search | Cùng resolution |
