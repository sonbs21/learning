# Connect VPCs using VPC peering

> Nguồn: **Amazon VPC User Guide — Connect VPCs using VPC peering**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-peering.html>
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

VPC peering connection là một tính năng mạng cho phép giao tiếp trực tiếp và an toàn giữa hai virtual private cloud (VPC) trong hạ tầng AWS. Kết nối riêng tư này cho phép các tài nguyên trong các VPC được peering tương tác với nhau như thể chúng thuộc cùng một mạng, không cần đi qua internet công cộng.

![Một VPC peering connection.](https://docs.aws.amazon.com/vpc/latest/userguide/images/peering-intro-diagram.png)

Quá trình tạo VPC peering connection dùng hạ tầng VPC sẵn có để thiết lập kết nối này, không cần gateway, AWS Site-to-Site VPN hay phần cứng vật lý bổ sung nào. Thiết kế này đảm bảo không có điểm lỗi đơn (single point of failure) hay nghẽn băng thông.

Một trong những lợi thế chính của VPC peering connection là khả năng kết nối các VPC thuộc các tài khoản AWS khác nhau, hoặc thậm chí các AWS Region khác nhau. Sự linh hoạt này cho phép các tổ chức tích hợp liền mạch tài nguyên cloud của mình, dù chúng nằm trong cùng một tài khoản hay trải trên nhiều tài khoản và vị trí địa lý. Tính riêng tư của kết nối cũng đảm bảo toàn bộ traffic dữ liệu giữa các VPC được peering ở lại trong mạng AWS, không bao giờ đi qua internet công cộng.

Các use case của VPC peering connection rất đa dạng. Các tổ chức có thể dùng tính năng này để cho phép giao tiếp an toàn giữa các tầng của một ứng dụng (chẳng hạn web server và database server), hỗ trợ chia sẻ tài nguyên giữa nhiều đội hoặc đơn vị kinh doanh, hoặc thậm chí cho phép kiến trúc hybrid cloud bằng cách kết nối mạng on-premises với các VPC trên AWS.

VPC peering connection là một kết nối mạng giữa hai VPC, cho phép bạn định tuyến traffic giữa chúng một cách riêng tư. Tài nguyên trong các VPC được peering có thể giao tiếp với nhau như thể chúng ở trong cùng một mạng. Bạn có thể tạo VPC peering connection giữa các VPC của mình, với một VPC trong tài khoản AWS khác, hoặc với một VPC trong AWS Region khác. Traffic giữa các VPC được peering không bao giờ đi qua internet công cộng.

Để biết thêm thông tin, xem [Amazon VPC Peering Guide](https://docs.aws.amazon.com/vpc/latest/peering/).
