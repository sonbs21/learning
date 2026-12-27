# Search flow log records

> Nguồn: **Amazon VPC User Guide — Search flow log records**
> <https://docs.aws.amazon.com/vpc/latest/userguide/search-flow-log-records-cwl.html>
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

Bạn có thể tìm kiếm các flow log record đã publish tới CloudWatch Logs bằng CloudWatch Logs console. Bạn có thể dùng [metric filter](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/FilterAndPatternSyntax.html) để lọc các flow log record. Các flow log record được phân tách bằng dấu cách.

**Tìm kiếm flow log record bằng CloudWatch Logs console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Logs**, **Log groups**.
1. Chọn log group chứa flow log, rồi chọn log stream, nếu bạn biết network interface cần tìm. Hoặc, chọn **Search log group**. Việc này có thể mất một lúc nếu log group có nhiều network interface, hoặc tùy vào khoảng thời gian bạn chọn.
1. Ở **Filter events**, nhập chuỗi bên dưới. Chuỗi này giả định flow log record dùng [định dạng mặc định](08-01-02-flow-log-records.md#flow-logs-default).

   ```
   [version, accountid, interfaceid, srcaddr, dstaddr, srcport, dstport, protocol, packets, bytes, start, end, action, logstatus]
   ```

1. Sửa filter theo nhu cầu bằng cách chỉ định giá trị cho các field. Các ví dụ sau lọc theo địa chỉ IP nguồn cụ thể.

   ```
   [version, accountid, interfaceid, srcaddr = 10.0.0.1, dstaddr, srcport, dstport, protocol, packets, bytes, start, end, action, logstatus]
   [version, accountid, interfaceid, srcaddr = 10.0.2.*, dstaddr, srcport, dstport, protocol, packets, bytes, start, end, action, logstatus]
   ```

   Các ví dụ sau lọc theo cổng đích, số byte và traffic có bị từ chối hay không.

   ```
   [version, accountid, interfaceid, srcaddr, dstaddr, srcport, dstport = 80 || dstport = 8080, protocol, packets, bytes, start, end, action, logstatus]
   [version, accountid, interfaceid, srcaddr, dstaddr, srcport, dstport = 80 || dstport = 8080, protocol, packets, bytes >= 400, start, end, action = REJECT, logstatus]
   ```
