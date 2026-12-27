# Networking Flexible Cost Allocation limitations

> Nguồn: **Amazon VPC User Guide — Networking Flexible Cost Allocation limitations**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-limitations.html>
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

Để dùng Networking Flexible Cost Allocation (FCA), bạn cần biết các giới hạn sau. Để biết traffic mà mỗi loại tài nguyên phân bổ, xem [Allocate EC2 instance data transfer](08-04-04-networking-flex-cost-allocation-ec2.md), [Allocate NAT gateway costs](08-04-05-networking-flex-cost-allocation-natgw.md) và [Allocate VPC peering data transfer](08-04-06-networking-flex-cost-allocation-pcx.md).

Chung

- FCA không có ở mọi Region. Để biết các Region có FCA, xem [Regional availability](08-04-00-networking-flexible-cost-allocation.md#networking-flex-cost-allocation-availability).
- FCA chỉ áp dụng cho traffic trong một Region. Traffic giữa các Region không được phân bổ, gồm cả traffic qua VPC peering connection liên Region.
- Bạn có thể tạo policy cho NAT gateway, Amazon EC2 instance và VPC peering connection. Các tài nguyên mạng khác chưa được hỗ trợ.
- Việc phân bổ áp dụng cho traffic được đo sau khi association có hiệu lực. Nó không áp dụng cho traffic trước đó.
- Association chỉ dùng version mới nhất của policy. Nếu bạn tạo các version liên tiếp nhanh, một version trung gian có thể không bao giờ có hiệu lực. Để biết thêm thông tin, xem [Updating a policy](08-04-02-networking-flex-cost-allocation-work-with.md#networking-flex-cost-allocation-update).
- Bạn có thể chỉ định tối đa 100 dải CIDR trong một policy, và có thể chỉ định các dải nguồn hoặc các dải đích, nhưng không phải cả hai.
- Bạn có thể tạo tối đa 100 policy cho mỗi Region trong mỗi tài khoản.
- Tại một thời điểm, một tài nguyên chỉ có thể liên kết với một policy.
- Một policy có thể liên kết với tổng cộng tối đa 100 tài nguyên, tài khoản, VPC và subnet. Bạn có thể chỉ định tối đa 20 mục trong số đó trong một request.
- Bạn chỉ có thể liên kết các tài nguyên tài khoản của bạn sở hữu. Bạn không thể liên kết một VPC hoặc subnet mà tài khoản khác chia sẻ với bạn. Với phạm vi tài khoản, bạn chỉ có thể chỉ định chính tài khoản của mình.

NAT gateway

- Nếu một AWS Network Firewall endpoint hoặc Gateway Load Balancer endpoint nằm giữa nguồn traffic và NAT gateway, FCA không liệt kê mức sử dụng NAT gateway của traffic đó theo tài nguyên tạo ra nó. Mức sử dụng được tính phí như bình thường cho tài khoản sở hữu NAT gateway.
- Private NAT gateway chưa được hỗ trợ. FCA không phân bổ chi phí của private NAT gateway.
- Nếu một network ACL trên subnet của NAT gateway loại bỏ outbound traffic mà security group nguồn đã cho phép, FCA vẫn tính traffic đó vào mức sử dụng được phân bổ và phí NAT gateway. Để tránh trả tiền cho traffic bị từ chối, hãy chặn nó tại nguồn bằng quy tắc security group.

Tài khoản và tổ chức

- Chỉ management account hoặc tài khoản độc lập mới bật được tùy chọn **Networking flexible cost allocation**. Tạo policy cho một tài khoản không bật tùy chọn này. Các line item được phân bổ xuất hiện trong báo cáo của tài khoản sở hữu tài nguyên dùng chung và trong báo cáo của management account.
