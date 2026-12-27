# Xử lý sự cố ELB for Envoy

> Nguồn: [Troubleshoot ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/troubleshooting.html)

Dùng chương này để chẩn đoán và khắc phục các vấn đề thường gặp với proxy ELB for Envoy. Bảng sau liệt kê **triệu chứng**, **nguyên nhân có thể** và **cách khắc phục**.

| Triệu chứng | Nguyên nhân | Cách khắc phục |
|---|---|---|
| Không thấy log trong CloudWatch Logs. | Proxy role không ghi được vào log group `/aws/elb-proxy/*`, hoặc VPC không có đường mạng tới CloudWatch Logs. | Cấp quyền ghi log group cho proxy role — xem [Tạo proxy role](../02-set-up.md#tạo-proxy-role). Tạo đường mạng tới CloudWatch Logs bằng internet gateway hoặc VPC endpoint. |
| Proxy ở trạng thái `create-failed` hoặc `action-required`. | Trường `status.reasons` mô tả vấn đề. Một nguyên nhân là customer managed key không dùng được (lý do `CustomerKmsKeyInaccessible`). Nguyên nhân phổ biến khác là cấu hình bị Envoy từ chối (lý do `InvalidCustomerConfigurationContents`). Xem [Khi không dùng được key](../04-proxies/06-proxy-encryption.md#khi-elb-for-envoy-không-dùng-được-key) và [Lý do action-required](../04-proxies/02-how-proxies-work.md#lý-do-action-required). | Chạy `aws elb-proxy get-proxy` và đọc trường `status.reasons`. Xem [Trạng thái proxy](../04-proxies/02-how-proxies-work.md#trạng-thái-proxy). |
| `CreateProxy` hoặc `UpdateProxyConfiguration` trả về `ValidationException` nêu tên một trường. | File cấu hình không khớp schema Envoy của phiên bản proxy. | Sửa trường được nêu và gửi lại. Xem [Kiểm tra hợp lệ cấu hình](../05-envoy-configuration/02-how-envoy-runs.md#kiểm-tra-hợp-lệ-cấu-hình). |
| Cấu hình đã cập nhật nhưng không có hiệu lực. | Cấu hình thất bại ở giai đoạn kiểm tra thứ hai (`envoy --mode validate`) và không được áp dụng. Cấu hình trước vẫn phục vụ traffic. | Sửa cấu hình và cập nhật lại. Xem [Kiểm tra hợp lệ cấu hình](../05-envoy-configuration/02-how-envoy-runs.md#kiểm-tra-hợp-lệ-cấu-hình). |
| Lỗi liên quan customer managed key. | Bảng lỗi key mô tả nguyên nhân. | Xem [Lỗi](../04-proxies/06-proxy-encryption.md#lỗi). |
| Request tới Lambda function trả về `403`. | Proxy role thiếu quyền `lambda:InvokeFunction` trên function. | Thêm quyền cho proxy role. Xem [Quyền](../05-envoy-configuration/06-invoke-lambda.md#quyền). |
| Request bị chặn khi AWS WAF không khả dụng. | Attribute `waf.fail_open.enabled` là `false` (mặc định). | Đặt `waf.fail_open.enabled` là `true` nếu muốn cho traffic qua khi AWS WAF không khả dụng. Xem [Cho traffic qua khi AWS WAF không khả dụng](../07-aws-waf.md#cho-traffic-qua-khi-aws-waf-không-khả-dụng). |
| Không xóa được proxy. | **Deletion protection** đang bật. | Tắt deletion protection rồi xóa proxy. Xem [Proxy attribute](../04-proxies/05-proxy-attributes.md). |
