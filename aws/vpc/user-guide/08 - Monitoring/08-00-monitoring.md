# Monitoring your VPC

> Nguồn: **Amazon VPC User Guide — Monitoring your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/monitoring.html>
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

Bạn có thể dùng các công cụ sau để giám sát traffic hoặc truy cập mạng trong virtual private cloud (VPC).

**VPC Flow Logs**

Bạn có thể dùng VPC Flow Logs để ghi lại thông tin chi tiết về traffic đi tới và đi từ các network interface trong VPC.

**Amazon CloudWatch Internet Monitor**

Bạn có thể dùng Internet Monitor để thấy được các sự cố internet ảnh hưởng thế nào tới hiệu năng và tính sẵn sàng giữa ứng dụng chạy trên AWS và người dùng cuối. Bạn cũng có thể tìm hiểu, gần thời gian thực, cách cải thiện độ trễ dự kiến của ứng dụng bằng cách chuyển sang dùng dịch vụ khác, hoặc định tuyến lại traffic tới workload qua các AWS Region khác. Để biết thêm thông tin, xem [Using Amazon CloudWatch Internet Monitor](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/CloudWatch-InternetMonitor.html).

**Amazon VPC IP Address Manager (IPAM)**

Bạn có thể dùng IPAM để lập kế hoạch, theo dõi và giám sát địa chỉ IP cho các workload. Để biết thêm thông tin, xem [IP Address Manager](https://docs.aws.amazon.com/vpc/latest/ipam/).

**Traffic Mirroring**

Bạn có thể dùng tính năng này để sao chép network traffic từ một network interface của Amazon EC2 instance và gửi tới các appliance bảo mật và giám sát out-of-band để kiểm tra sâu gói tin (deep packet inspection). Bạn có thể phát hiện các bất thường về mạng và bảo mật, có thêm hiểu biết về vận hành, triển khai các biện pháp tuân thủ và bảo mật, và xử lý sự cố. Để biết thêm thông tin, xem [Traffic Mirroring](https://docs.aws.amazon.com/vpc/latest/mirroring/).

**Reachability Analyzer**

Bạn có thể dùng công cụ này để phân tích và gỡ lỗi khả năng tiếp cận mạng giữa hai tài nguyên trong VPC. Sau khi bạn chỉ định tài nguyên nguồn và đích, Reachability Analyzer đưa ra chi tiết từng hop của đường đi ảo giữa chúng khi tới được nhau, và xác định thành phần gây chặn khi không tới được. Để biết thêm thông tin, xem [Reachability Analyzer](https://docs.aws.amazon.com/vpc/latest/reachability/).

**Network Access Analyzer**

Bạn có thể dùng Network Access Analyzer để hiểu về truy cập mạng tới các tài nguyên của mình. Công cụ này giúp bạn xác định các điểm cần cải thiện về bảo mật mạng và chứng minh rằng mạng của bạn đáp ứng các yêu cầu tuân thủ cụ thể. Để biết thêm thông tin, xem [Network Access Analyzer](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/).

**CloudTrail logs**

AWS CloudTrail ghi log các API call của Amazon VPC, chẳng hạn:

- Những API call nào đã được thực hiện (chẳng hạn các action như tạo hoặc sửa tài nguyên VPC)
- Địa chỉ IP nguồn của call
- Ai đã thực hiện call
- Call được thực hiện khi nào

Các log riêng được tạo cho các action `CreateVpc`, `DeleteVpc` và `CreateDefaultVpc`. Các log này cũng gồm những tài nguyên mặc định (như internet gateway mặc định hoặc security group mặc định) được tạo và liên kết với VPC.

Để biết thêm thông tin, xem [Log Amazon EC2 API calls using AWS CloudTrail](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitor-with-cloudtrail.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Câu hỏi | Công cụ |
| --- | --- |
| Traffic nào đã đi qua, được cho qua hay bị chặn? | VPC Flow Logs |
| Bên trong gói tin có gì? | Traffic Mirroring |
| Vì sao A không tới được B? | Reachability Analyzer |
| Ai đã tạo/sửa/xóa tài nguyên VPC? | CloudTrail |
