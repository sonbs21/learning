# What is VPC peering?

> Nguồn: **Amazon VPC Peering Guide — What is VPC peering?**
> <https://docs.aws.amazon.com/vpc/latest/peering/what-is-vpc-peering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giá của VPC peering connection](#1-giá-của-vpc-peering-connection)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Virtual private cloud* (VPC) là một mạng ảo dành riêng cho tài khoản AWS của bạn. Nó được cách ly logic với các mạng ảo khác trong AWS Cloud. Bạn có thể khởi chạy các tài nguyên AWS, chẳng hạn Amazon EC2 instance, vào VPC của mình.

VPC peering connection là một kết nối mạng giữa hai VPC, cho phép bạn định tuyến lưu lượng giữa chúng bằng địa chỉ IPv4 private hoặc địa chỉ IPv6. Các instance ở cả hai VPC có thể giao tiếp với nhau như thể chúng nằm trong cùng một mạng. Bạn có thể tạo VPC peering connection giữa các VPC của chính mình, hoặc với một VPC trong tài khoản AWS khác. Các VPC có thể nằm ở những Region khác nhau (còn gọi là inter-Region VPC peering connection).

![Một VPC peering connection.](https://docs.aws.amazon.com/vpc/latest/peering/images/peering-intro-diagram.png)

AWS dùng hạ tầng sẵn có của VPC để tạo VPC peering connection; nó không phải gateway, cũng không phải kết nối VPN, và không dựa vào một phần cứng vật lý riêng nào. Không có điểm lỗi đơn (single point of failure) cho việc giao tiếp và không có nút thắt băng thông.

VPC peering connection giúp bạn truyền dữ liệu. Ví dụ, nếu có nhiều tài khoản AWS, bạn có thể peer các VPC giữa những tài khoản đó để tạo một mạng chia sẻ file. Bạn cũng có thể dùng VPC peering connection để cho phép các VPC khác truy cập tài nguyên bạn có trong một VPC của mình.

Khi bạn thiết lập quan hệ peering giữa các VPC ở những AWS Region khác nhau, các tài nguyên trong các VPC đó (ví dụ, EC2 instance và Lambda function) ở những AWS Region khác nhau có thể giao tiếp với nhau bằng địa chỉ IP private, không cần gateway, kết nối VPN hay network appliance. Lưu lượng luôn nằm trong không gian địa chỉ IP private. Mọi lưu lượng inter-Region đều được mã hóa trước khi rời các cơ sở của AWS, không có điểm lỗi đơn hay nút thắt băng thông. Lưu lượng luôn ở trên mạng backbone toàn cầu của AWS và không bao giờ đi qua internet công cộng, nhờ đó giảm các mối đe dọa như những kiểu khai thác lỗ hổng phổ biến và tấn công DDoS. Inter-Region VPC peering là cách đơn giản và tiết kiệm chi phí để chia sẻ tài nguyên giữa các Region hoặc sao chép dữ liệu để dự phòng theo địa lý.

**💡 Giải thích thêm**

- Nói ngắn gọn: **peering = nối thẳng 2 VPC bằng IP private**. Không có thiết bị trung gian, chỉ là một đường đi được thêm vào giữa hai mạng.

---

<a id="vpc-peering-pricing"></a>

## 1. Giá của VPC peering connection

**📘 Theo docs AWS**

Tạo VPC peering connection không mất phí. Mọi lượng dữ liệu truyền qua VPC peering connection mà vẫn nằm trong một Availability Zone đều miễn phí, kể cả khi giữa các tài khoản khác nhau. Phí được tính cho lượng dữ liệu truyền qua VPC peering connection đi xuyên Availability Zone và xuyên Region. Để biết thêm thông tin, xem [Amazon EC2 Pricing](https://aws.amazon.com/ec2/pricing/on-demand/#Data_Transfer).
