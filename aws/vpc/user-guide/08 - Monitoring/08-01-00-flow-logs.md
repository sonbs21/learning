# Logging IP traffic using VPC Flow Logs

> Nguồn: **Amazon VPC User Guide — Logging IP traffic using VPC Flow Logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giá](#1-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

VPC Flow Logs là tính năng cho phép bạn ghi lại thông tin về IP traffic đi tới và đi từ các network interface trong VPC. Dữ liệu flow log có thể được publish tới các nơi sau: Amazon CloudWatch Logs, Amazon S3 hoặc Amazon Data Firehose. Đường phân phối và quyền được cấu hình để gửi log network traffic tới một đích như CloudWatch Logs hoặc S3 được gọi là *subscription*. Sau khi tạo flow log, bạn có thể lấy và xem các flow log record trong log group, bucket hoặc delivery stream đã cấu hình.

Flow log giúp bạn trong nhiều việc, chẳng hạn:

- Chẩn đoán các quy tắc security group quá chặt
- Giám sát traffic đang tới instance
- Xác định hướng của traffic tới và từ các network interface

Dữ liệu flow log được thu thập bên ngoài đường đi của network traffic, do đó không ảnh hưởng tới thông lượng hay độ trễ mạng. Bạn có thể tạo hoặc xóa flow log mà không có rủi ro ảnh hưởng tới hiệu năng mạng.

> **Lưu ý**
>
> Phần này chỉ nói về flow log cho VPC. Để biết về flow log cho transit gateway, được giới thiệu ở version 6, xem [Logging network traffic using Transit Gateway Flow Logs](https://docs.aws.amazon.com/vpc/latest/tgw/tgw-flow-logs.html) trong *Amazon VPC Transit Gateways User Guide*. Để biết về flow log cho AWS Cloud WAN, được giới thiệu ở version 13, xem [AWS Cloud WAN Flow Logs](https://docs.aws.amazon.com/network-manager/latest/cloudwan/cwan-flow-logs.html) trong *AWS Cloud WAN User Guide*.

**Các chủ đề**

- [Flow logs basics](08-01-01-flow-logs-basics.md)
- [Flow log records](08-01-02-flow-log-records.md)
- [Flow log record examples](08-01-03-flow-logs-records-examples.md)
- [Flow log limitations](08-01-04-flow-logs-limitations.md)
- [Work with flow logs](08-01-05-working-with-flow-logs.md)
- [Publish flow logs to CloudWatch Logs](08-01-06-00-flow-logs-cwl.md)
- [Publish flow logs to Amazon S3](08-01-07-00-flow-logs-s3.md)
- [Publish flow logs to Amazon Data Firehose](08-01-08-00-flow-logs-firehose.md)
- [Query flow logs using Amazon Athena](08-01-09-00-flow-logs-athena.md)
- [Identity and access management in VPC Flow Logs](08-01-10-00-flow-logs-iam.md)
- [Troubleshoot VPC Flow Logs](08-01-11-flow-logs-troubleshooting.md)

---

<a id="flow-logs-pricing"></a>

## 1. Giá

**📘 Theo docs AWS**

Phí nạp (ingestion) và lưu trữ dữ liệu của vended logs được áp dụng khi bạn publish flow log. Để biết thêm về giá khi publish vended logs, mở [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/), chọn **Logs** và tìm **Vended Logs**.

Để theo dõi chi phí của việc publish flow log, bạn có thể áp dụng cost allocation tag cho tài nguyên đích. Sau đó, AWS cost allocation report của bạn sẽ gồm mức sử dụng và chi phí tổng hợp theo các tag này. Bạn có thể áp dụng các tag đại diện cho danh mục kinh doanh (chẳng hạn cost center, tên ứng dụng hoặc chủ sở hữu) để sắp xếp chi phí. Để biết thêm thông tin, xem:

- [Using Cost Allocation Tags](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/cost-alloc-tags.html) trong *AWS Billing User Guide*
- [Tag log groups in Amazon CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html#log-group-tagging) trong *Amazon CloudWatch Logs User Guide*
- [Using cost allocation S3 bucket tags](https://docs.aws.amazon.com/AmazonS3/latest/userguide/CostAllocTagging.html) trong *Amazon Simple Storage Service User Guide*
- [Tagging Your Delivery Streams](https://docs.aws.amazon.com/firehose/latest/dev/firehose-tagging.html) trong *Amazon Data Firehose Developer Guide*
