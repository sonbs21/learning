# VPC peering connection quotas for an account

> Nguồn: **Amazon VPC Peering Guide — VPC peering connection quotas for an account**
> <https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-connection-quotas.html>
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

VPC peering cho phép bạn kết nối hai VPC. Nhờ đó, các tài nguyên trong một VPC có thể giao tiếp với các tài nguyên trong VPC kia như thể chúng ở cùng một mạng. VPC peering là tính năng hữu ích để kết nối các VPC của bạn, dù chúng ở cùng hay khác AWS Region. Phần này mô tả các quota bạn nên biết khi làm việc với VPC peering connection.

Bảng sau liệt kê các quota, trước đây gọi là limit, của VPC peering connection cho tài khoản AWS của bạn. Trừ khi có ghi chú khác, bạn có thể yêu cầu tăng các quota này.

Nếu bạn thấy nhu cầu VPC peering connection hiện tại vượt quá các quota mặc định, AWS khuyến khích bạn gửi yêu cầu tăng service limit. AWS sẽ xem xét use case của bạn và phối hợp với bạn để điều chỉnh quota cho phù hợp, đảm bảo môi trường VPC đáp ứng được nhu cầu kinh doanh đang tăng của bạn.

| Tên | Mặc định | Điều chỉnh được |
| --- | --- | --- |
| Active VPC peering connections per VPC (số VPC peering connection đang hoạt động cho mỗi VPC) | 50 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-7E9ECCDB) (tới 125) |
| Outstanding VPC peering connection requests (số VPC peering connection request đang chờ) | 25 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-DC9F7029) |
| Expiry time for an unaccepted VPC peering connection request (thời gian hết hạn của một VPC peering connection request chưa được chấp nhận) | 1 tuần (168 giờ) | Không |

Để biết thêm về các quy tắc khi dùng VPC peering connection, xem [VPC peering limitations](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-limitations). Để biết thêm về các quota của Amazon VPC, xem [Amazon VPC quotas](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html) trong *Amazon VPC User Guide*.
