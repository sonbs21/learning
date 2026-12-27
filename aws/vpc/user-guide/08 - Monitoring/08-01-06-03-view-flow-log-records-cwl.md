# View flow log records with CloudWatch Logs

> Nguồn: **Amazon VPC User Guide — View flow log records with CloudWatch Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/view-flow-log-records-cwl.html>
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

Bạn có thể xem các flow log record bằng CloudWatch Logs console. Sau khi tạo flow log, có thể mất vài phút để nó hiển thị trong console.

**Xem các flow log record đã publish tới CloudWatch Logs bằng console**

1. Mở CloudWatch console tại [https://console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
1. Trong navigation pane, chọn **Logs**, **Log groups**.
1. Chọn tên của log group chứa flow log để mở trang chi tiết của nó.
1. Chọn tên của log stream chứa các flow log record. Để biết thêm thông tin, xem [Flow log records](08-01-02-flow-log-records.md).

**Xem các flow log record đã publish tới CloudWatch Logs bằng dòng lệnh**

- [get-log-events](https://docs.aws.amazon.com/cli/latest/reference/logs/get-log-events.html) (AWS CLI)
- [Get-CWLLogEvent](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-CWLLogEvent.html) (AWS Tools for Windows PowerShell)
