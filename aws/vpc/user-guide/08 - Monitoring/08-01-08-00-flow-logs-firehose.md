# Publish flow logs to Amazon Data Firehose

> Nguồn: **Amazon VPC User Guide — Publish flow logs to Amazon Data Firehose**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-firehose.html>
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

Flow log có thể publish dữ liệu flow log trực tiếp tới Amazon Data Firehose. Amazon Data Firehose là dịch vụ được quản lý hoàn toàn, thu thập, chuyển đổi và phân phối các luồng dữ liệu thời gian thực vào nhiều kho dữ liệu và dịch vụ phân tích của AWS. Nó lo việc nạp dữ liệu thay bạn.

Với VPC flow log, Firehose có thể rất hữu ích. VPC flow log ghi lại thông tin về IP traffic đi tới và đi từ các network interface trong VPC. Dữ liệu này có thể rất quan trọng cho giám sát bảo mật, phân tích hiệu năng và tuân thủ quy định. Tuy nhiên, việc quản lý lưu trữ và xử lý luồng dữ liệu log liên tục này có thể phức tạp và tốn nhiều tài nguyên.

Bằng cách tích hợp Firehose với VPC flow log, bạn có thể phân phối dữ liệu này tới đích mong muốn, chẳng hạn Amazon S3 hoặc Amazon Redshift. Firehose sẽ scale để xử lý việc nạp, chuyển đổi và phân phối VPC flow log, giảm bớt gánh nặng vận hành cho bạn. Nhờ đó bạn tập trung vào phân tích log và rút ra thông tin hữu ích, thay vì lo về hạ tầng bên dưới.

Ngoài ra, Firehose có các tính năng như chuyển đổi dữ liệu, nén và mã hóa, giúp tăng hiệu quả và bảo mật cho pipeline xử lý VPC flow log. Dùng Firehose cho VPC flow log có thể đơn giản hóa việc quản lý dữ liệu và giúp bạn có thêm hiểu biết từ dữ liệu network traffic.

Khi publish tới Amazon Data Firehose, dữ liệu flow log được publish tới một Amazon Data Firehose delivery stream, ở định dạng plain text.

**Giá**

Phí nạp và phân phối tiêu chuẩn được áp dụng. Để biết thêm thông tin, mở [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/), chọn **Logs** và tìm **Vended Logs**.

**Các chủ đề**

- [IAM roles for cross account delivery](08-01-08-01-firehose-cross-account-delivery.md)
- [Create a flow log that publishes to Amazon Data Firehose](08-01-08-02-flow-logs-firehose-create-flow-log.md)
