# NAT gateway metrics and dimensions

> Nguồn: **Amazon VPC User Guide — NAT gateway metrics and dimensions**
> <https://docs.aws.amazon.com/vpc/latest/userguide/metrics-dimensions-nat-gateway.html>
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

Các metric sau có sẵn cho NAT gateway. Cột mô tả gồm phần mô tả của từng metric cùng với [đơn vị (unit)](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_concepts.html#Unit) và [thống kê (statistic)](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Statistics-definitions.html).

| Metric | Mô tả |
| --- | --- |
| ActiveConnectionCount | Tổng số kết nối TCP đang hoạt động đồng thời qua NAT gateway.<br />Giá trị bằng 0 cho biết không có kết nối nào đang hoạt động qua NAT gateway.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Max`. |
| BytesInFromDestination | Số byte NAT gateway nhận từ đích.<br />Nếu giá trị của `BytesOutToSource` nhỏ hơn giá trị của `BytesInFromDestination`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý, hoặc traffic đang bị NAT gateway chủ động chặn.<br />Đơn vị: Bytes<br />Thống kê: hữu ích nhất là `Sum`. |
| BytesInFromSource | Số byte NAT gateway nhận từ các client trong VPC.<br />Nếu giá trị của `BytesOutToDestination` nhỏ hơn giá trị của `BytesInFromSource`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý.<br />Đơn vị: Bytes<br />Thống kê: hữu ích nhất là `Sum`. |
| BytesOutToDestination | Số byte gửi qua NAT gateway tới đích.<br />Giá trị lớn hơn 0 cho biết có traffic đi ra internet từ các client nằm sau NAT gateway. Nếu giá trị của `BytesOutToDestination` nhỏ hơn giá trị của `BytesInFromSource`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý.<br />Đơn vị: Bytes<br />Thống kê: hữu ích nhất là `Sum`. |
| BytesOutToSource | Số byte gửi qua NAT gateway tới các client trong VPC.<br />Giá trị lớn hơn 0 cho biết có traffic đi từ internet tới các client nằm sau NAT gateway. Nếu giá trị của `BytesOutToSource` nhỏ hơn giá trị của `BytesInFromDestination`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý, hoặc traffic đang bị NAT gateway chủ động chặn.<br />Đơn vị: Bytes<br />Thống kê: hữu ích nhất là `Sum`. |
| ConnectionAttemptCount | Số lần thử kết nối qua NAT gateway. Chỉ tính SYN đầu tiên. Trong một số trường hợp, `ConnectionAttemptCount` có thể thấp hơn `ConnectionEstablishedCount` do SYN được truyền lại.<br />Nếu giá trị của `ConnectionEstablishedCount` nhỏ hơn giá trị của `ConnectionAttemptCount`, điều này cho biết các client nằm sau NAT gateway đã cố thiết lập kết nối mới nhưng không có phản hồi.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| ConnectionEstablishedCount | Số kết nối được thiết lập qua NAT gateway. Gồm cả SYN và SYN truyền lại.<br />Nếu giá trị của `ConnectionEstablishedCount` nhỏ hơn giá trị của `ConnectionAttemptCount`, điều này cho biết các client nằm sau NAT gateway đã cố thiết lập kết nối mới nhưng không có phản hồi.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| ErrorPortAllocation | Số lần NAT gateway không cấp phát được cổng nguồn.<br />Giá trị lớn hơn 0 cho biết có quá nhiều kết nối đồng thời đang mở qua NAT gateway.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| IdleTimeoutCount | Số kết nối chuyển từ trạng thái active sang idle. Một kết nối active chuyển sang idle nếu nó không được đóng đúng cách và không có hoạt động nào trong 350 giây gần nhất.<br />Giá trị lớn hơn 0 cho biết có các kết nối đã bị chuyển sang trạng thái idle. Nếu giá trị của `IdleTimeoutCount` tăng, có thể các client nằm sau NAT gateway đang dùng lại các kết nối đã cũ (stale).<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PacketsDropCount | Số gói tin bị NAT gateway loại bỏ.<br />Để tính số gói tin bị loại theo phần trăm tổng traffic gói tin, dùng công thức: `PacketsDropCount/(PacketsInFromSource+PacketsInFromDestination)*100`. Nếu giá trị này vượt quá 0.01 phần trăm tổng traffic trên NAT gateway, có thể dịch vụ Amazon VPC đang gặp vấn đề. Dùng [AWS service health dashboard](http://status.aws.amazon.com/) để xác định các vấn đề của dịch vụ có thể khiến NAT gateway loại bỏ gói tin.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PacketsInFromDestination | Số gói tin NAT gateway nhận từ đích.<br />Nếu giá trị của `PacketsOutToSource` nhỏ hơn giá trị của `PacketsInFromDestination`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý, hoặc traffic đang bị NAT gateway chủ động chặn.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PacketsInFromSource | Số gói tin NAT gateway nhận từ các client trong VPC.<br />Nếu giá trị của `PacketsOutToDestination` nhỏ hơn giá trị của `PacketsInFromSource`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PacketsOutToDestination | Số gói tin gửi qua NAT gateway tới đích.<br />Giá trị lớn hơn 0 cho biết có traffic đi ra internet từ các client nằm sau NAT gateway. Nếu giá trị của `PacketsOutToDestination` nhỏ hơn giá trị của `PacketsInFromSource`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PacketsOutToSource | Số gói tin gửi qua NAT gateway tới các client trong VPC.<br />Giá trị lớn hơn 0 cho biết có traffic đi từ internet tới các client nằm sau NAT gateway. Nếu giá trị của `PacketsOutToSource` nhỏ hơn giá trị của `PacketsInFromDestination`, có thể đã mất dữ liệu trong quá trình NAT gateway xử lý, hoặc traffic đang bị NAT gateway chủ động chặn.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Sum`. |
| PeakBytesPerSecond | Metric này báo giá trị trung bình byte mỗi giây cao nhất tính trên 10 giây, trong một phút nhất định.<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Maximum`. |
| PeakPacketsPerSecond | Metric này tính tốc độ gói tin trung bình (số gói tin xử lý mỗi giây) sau mỗi 10 giây trong 60 giây, rồi báo giá trị lớn nhất trong sáu tốc độ (tốc độ gói tin trung bình cao nhất).<br />Đơn vị: Count<br />Thống kê: hữu ích nhất là `Maximum`. |

Để lọc dữ liệu metric, dùng các dimension sau.

| Dimension | Mô tả |
| --- | --- |
| NatGatewayId | Lọc dữ liệu metric theo NAT gateway ID. Zonal NAT gateway chỉ dùng dimension này. Regional NAT gateway dùng dimension này cùng với AvailabilityZone. |
| AvailabilityZone | Lọc dữ liệu metric theo Availability Zone. Regional NAT gateway dùng dimension này cùng với NatGatewayId. Zonal NAT gateway không dùng dimension này. |

**💡 Giải thích thêm**

Cách đọc tên metric: **In/Out** là nhìn từ NAT gateway (nhận vào / gửi ra); **Source** là client trong VPC; **Destination** là phía đích. Một chiều đi hoàn chỉnh là `InFromSource` → `OutToDestination`; chiều về là `InFromDestination` → `OutToSource`. Hai số trong một cặp lệch nhau nghĩa là có dữ liệu bị mất hoặc bị chặn ở giữa.
