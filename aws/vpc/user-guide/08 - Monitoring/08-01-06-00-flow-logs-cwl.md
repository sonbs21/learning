# Publish flow logs to CloudWatch Logs

> Nguồn: **Amazon VPC User Guide — Publish flow logs to CloudWatch Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-cwl.html>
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

Flow log có thể publish dữ liệu flow log trực tiếp tới Amazon CloudWatch. Amazon CloudWatch là dịch vụ giám sát và observability toàn diện. Nó thu thập và theo dõi metric, log và dữ liệu event từ nhiều tài nguyên AWS, cũng như ứng dụng và dịch vụ của riêng bạn. CloudWatch cho bạn thấy mức sử dụng tài nguyên, hiệu năng ứng dụng và tình trạng vận hành, giúp bạn phát hiện và phản ứng với các thay đổi hiệu năng trên toàn hệ thống và các vấn đề tiềm ẩn. Với CloudWatch, bạn có thể đặt alarm, trực quan hóa log và metric, và tự động phản ứng để thu thập và tối ưu tài nguyên cloud. Đây là công cụ thiết yếu để đảm bảo độ tin cậy, tính sẵn sàng và hiệu năng của hạ tầng và ứng dụng trên cloud.

Khi publish tới CloudWatch Logs, dữ liệu flow log được publish tới một log group, và mỗi network interface có một log stream riêng trong log group. Log stream chứa các flow log record. Bạn có thể tạo nhiều flow log publish dữ liệu tới cùng một log group. Nếu cùng một network interface có mặt trong một hoặc nhiều flow log thuộc cùng log group, nó có một log stream kết hợp. Nếu bạn chỉ định một flow log ghi traffic bị từ chối, và flow log kia ghi traffic được chấp nhận, thì log stream kết hợp ghi toàn bộ traffic.

Trong CloudWatch Logs, field **timestamp** tương ứng với thời điểm bắt đầu được ghi trong flow log record. Field **ingestionTime** cho biết ngày giờ CloudWatch Logs nhận được flow log record. Timestamp này muộn hơn thời điểm kết thúc được ghi trong flow log record.

Để biết thêm về CloudWatch Logs, xem [Logs sent to CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/AWS-logs-and-resource-policy.html#AWS-logs-infrastructure-CWL) trong *Amazon CloudWatch Logs User Guide*.

**Giá**

Phí nạp và lưu trữ dữ liệu của vended logs được áp dụng khi bạn publish flow log tới CloudWatch Logs. Để biết thêm thông tin, mở [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/), chọn **Logs** và tìm **Vended Logs**.

**Các chủ đề**

- [IAM role for publishing flow logs to CloudWatch Logs](08-01-06-01-flow-logs-iam-role.md)
- [Create a flow log that publishes to CloudWatch Logs](08-01-06-02-flow-logs-cwl-create-flow-log.md)
- [View flow log records with CloudWatch Logs](08-01-06-03-view-flow-log-records-cwl.md)
- [Search flow log records](08-01-06-04-search-flow-log-records-cwl.md)
- [Process flow log records in CloudWatch Logs](08-01-06-05-process-records-cwl.md)
