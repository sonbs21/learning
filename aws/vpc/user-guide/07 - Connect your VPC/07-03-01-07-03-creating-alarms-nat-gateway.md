# Create CloudWatch alarms to monitor a NAT gateway

> Nguồn: **Amazon VPC User Guide — Create CloudWatch alarms to monitor a NAT gateway**
> <https://docs.aws.amazon.com/vpc/latest/userguide/creating-alarms-nat-gateway.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo một CloudWatch alarm gửi thông điệp Amazon SNS khi alarm đổi trạng thái. Một alarm theo dõi một metric duy nhất trong khoảng thời gian bạn chỉ định. Nó gửi thông báo tới một Amazon SNS topic dựa trên giá trị của metric so với một ngưỡng cho trước qua một số khoảng thời gian.

Ví dụ, bạn có thể tạo một alarm giám sát lượng traffic đi vào hoặc rời NAT gateway. Alarm sau giám sát lượng outbound traffic từ các client trong VPC qua NAT gateway ra internet. Nó gửi thông báo khi số byte đạt ngưỡng 5,000,000 trong khoảng 15 phút.

**Tạo alarm cho outbound traffic qua NAT gateway**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Alarms**, **All alarms**.
1. Chọn **Create alarm**.
1. Chọn **Select metric**.
1. Chọn metric namespace **NATGateway** rồi chọn một metric dimension. Khi tới danh sách metric, tích checkbox bên cạnh metric **BytesOutToDestination** của NAT gateway, rồi chọn **Select metric**.
1. Cấu hình alarm như sau, rồi chọn **Next**:
   - Với **Statistic**, chọn **Sum**.
   - Với **Period**, chọn **15 minutes**.
   - Với **Whenever**, chọn **Greater/Equal** và nhập `5000000` làm ngưỡng.
1. Với **Notification**, chọn một SNS topic đang có hoặc chọn **Create new topic** để tạo mới. Chọn **Next**.
1. Nhập tên và mô tả cho alarm rồi chọn **Next**.
1. Khi cấu hình alarm xong, chọn **Create alarm**.

Một ví dụ khác, bạn có thể tạo alarm giám sát lỗi cấp phát cổng và gửi thông báo khi giá trị lớn hơn không (0) trong ba khoảng 5 phút liên tiếp.

**Tạo alarm giám sát lỗi cấp phát cổng**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Alarms**, **All alarms**.
1. Chọn **Create alarm**.
1. Chọn **Select metric**.
1. Chọn metric namespace **NATGateway** rồi chọn một metric dimension. Khi tới danh sách metric, tích checkbox bên cạnh metric **ErrorPortAllocation** của NAT gateway, rồi chọn **Select metric**.
1. Cấu hình alarm như sau, rồi chọn **Next**:
   - Với **Statistic**, chọn **Maximum**.
   - Với **Period**, chọn **5 minutes**.
   - Với **Whenever**, chọn **Greater** và nhập 0 làm ngưỡng.
   - Với **Additional configuration**, **Datapoints to alarm**, nhập 3.
1. Với **Notification**, chọn một SNS topic đang có hoặc chọn **Create new topic** để tạo mới. Chọn **Next**.
1. Nhập tên và mô tả cho alarm rồi chọn **Next**.
1. Khi cấu hình alarm xong, chọn **Create alarm**.

Để biết thêm thông tin, xem [Using Amazon CloudWatch alarms](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html) trong *Amazon CloudWatch User Guide*.
