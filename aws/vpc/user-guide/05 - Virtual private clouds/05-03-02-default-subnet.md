# Default subnets

> Nguồn: **Amazon VPC User Guide — Default subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/default-subnet.html>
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

Theo mặc định, default subnet là một public subnet, vì main route table gửi traffic của subnet có đích là internet tới internet gateway. Bạn có thể biến default subnet thành private subnet bằng cách gỡ route từ destination 0.0.0.0/0 tới internet gateway. Tuy nhiên, nếu làm vậy, không EC2 instance nào chạy trong subnet đó truy cập được internet.

Các instance bạn khởi chạy vào default subnet nhận cả địa chỉ public IPv4 lẫn địa chỉ private IPv4, và cả public DNS hostname lẫn private DNS hostname. Các instance bạn khởi chạy vào nondefault subnet trong default VPC không nhận địa chỉ public IPv4 hay DNS hostname. Bạn có thể đổi hành vi đánh địa chỉ public IP mặc định của subnet. Để biết thêm thông tin, xem [Modify the IP addressing attributes of your subnet](../06%20-%20Subnets/06-03-subnet-public-ip.md).

Thỉnh thoảng AWS có thể thêm một Availability Zone mới vào một Region. Trong hầu hết trường hợp, AWS tự động tạo một default subnet mới trong Availability Zone này cho default VPC của bạn trong vòng vài ngày. Tuy nhiên, nếu bạn đã có bất kỳ sửa đổi nào trên default VPC, AWS không thêm default subnet mới. Nếu muốn có default subnet cho Availability Zone mới, bạn có thể tự tạo. Để biết thêm thông tin, xem [Create a default subnet](05-03-03-work-with-default-vpc.md#create-default-subnet).
