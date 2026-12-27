# Process flow log records in CloudWatch Logs

> Nguồn: **Amazon VPC User Guide — Process flow log records in CloudWatch Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/process-records-cwl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ: Tạo CloudWatch metric filter và alarm cho flow log](#1-ví-dụ-tạo-cloudwatch-metric-filter-và-alarm-cho-flow-log)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xử lý các flow log record như với mọi log event khác do CloudWatch Logs thu thập. Để biết thêm về giám sát dữ liệu log và metric filter, xem [Creating metrics from log events using filter](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/MonitoringLogData.html) trong *Amazon CloudWatch Logs User Guide*.

---

<a id="flow-logs-cw-alarm-example"></a>

## 1. Ví dụ: Tạo CloudWatch metric filter và alarm cho flow log

**📘 Theo docs AWS**

Trong ví dụ này, bạn có một flow log cho `eni-1a2b3c4d`. Bạn muốn tạo một alarm cảnh báo nếu có từ 10 lần thử kết nối bị từ chối trở lên tới instance qua cổng TCP 22 (SSH) trong vòng 1 giờ. Trước tiên, bạn phải tạo một metric filter khớp với mẫu traffic cần tạo alarm. Sau đó, bạn có thể tạo alarm cho metric filter.

**Tạo metric filter cho SSH traffic bị từ chối và tạo alarm cho filter**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Logs**, **Log groups**.
1. Tích checkbox của log group, rồi chọn **Actions**, **Create metric filter**.
1. Với **Filter pattern**, nhập chuỗi sau.

   ```
   [version, account, eni, source, destination, srcport, destport="22", protocol="6", packets, bytes, windowstart, windowend, action="REJECT", flowlogstatus]
   ```

1. Với **Select log data to test**, chọn log stream của network interface. (Tùy chọn) Để xem các dòng dữ liệu log khớp với filter pattern, chọn **Test pattern**.
1. Khi sẵn sàng, chọn **Next**.
1. Nhập tên filter, metric namespace và tên metric. Đặt metric value là 1. Khi xong, chọn **Next** rồi chọn **Create metric filter**.
1. Trong navigation pane, chọn **Alarms**, **All alarms**.
1. Chọn **Create alarm**.
1. Chọn tên metric bạn đã tạo rồi chọn **Select metric**.
1. Cấu hình alarm như sau, rồi chọn **Next**:
   - Với **Statistic**, chọn **Sum**. Điều này đảm bảo bạn ghi lại tổng số điểm dữ liệu trong khoảng thời gian đã chỉ định.
   - Với **Period**, chọn **1 hour**.
   - Với **Whenever TimeSinceLastActive is...**, chọn **Greater/Equal** và nhập 10 làm ngưỡng.
   - Với **Additional configuration**, **Datapoints to alarm**, giữ mặc định là 1.
1. Chọn **Next**.
1. Với **Notification**, chọn một SNS topic đang có hoặc chọn **Create new topic** để tạo mới. Chọn **Next**.
1. Nhập tên và mô tả cho alarm rồi chọn **Next**.
1. Khi xem trước alarm xong, chọn **Create alarm**.
