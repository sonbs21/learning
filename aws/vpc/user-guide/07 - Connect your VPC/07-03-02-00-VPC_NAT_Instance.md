# NAT instances

> Nguồn: **Amazon VPC User Guide — NAT instances**
> <https://docs.aws.amazon.com/vpc/latest/userguide/VPC_NAT_Instance.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [NAT instance cơ bản](#1-nat-instance-cơ-bản)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

NAT instance cung cấp khả năng dịch địa chỉ mạng (NAT). Bạn có thể dùng NAT instance để cho phép các tài nguyên trong private subnet giao tiếp với các đích bên ngoài virtual private cloud (VPC), chẳng hạn internet hoặc mạng on-premises. Các tài nguyên trong private subnet có thể khởi tạo outbound traffic IPv4 ra internet, nhưng không thể nhận inbound traffic được khởi tạo từ internet.

> **Quan trọng**
>
> NAT AMI được xây trên phiên bản cuối của Amazon Linux AMI, 2018.03, đã hết standard support vào ngày 31 tháng 12, 2020 và hết maintenance support vào ngày 31 tháng 12, 2023. Để biết thêm thông tin, xem bài blog sau: [Amazon Linux AMI end of life](https://aws.amazon.com/blogs/aws/update-on-amazon-linux-ami-end-of-life/).
>
> Nếu bạn đang dùng một NAT AMI có sẵn, AWS khuyến nghị [chuyển sang NAT gateway](07-03-03-vpc-nat-comparison.md#nat-instance-migrate). NAT gateway có tính sẵn sàng tốt hơn, băng thông cao hơn và tốn ít công quản trị hơn. Để biết thêm thông tin, xem [Compare NAT gateways and NAT instances](07-03-03-vpc-nat-comparison.md).
>
> Nếu NAT instance phù hợp với use case của bạn hơn NAT gateway, bạn có thể tự tạo NAT AMI từ một phiên bản hiện hành của Amazon Linux như mô tả trong [3. Create a NAT AMI](07-03-02-01-work-with-nat-instances.md#create-nat-ami).

**Các chủ đề**

- [Enable private resources to communicate outside the VPC](07-03-02-01-work-with-nat-instances.md)

---

<a id="basics"></a>

## 1. NAT instance cơ bản

**📘 Theo docs AWS**

Hình sau minh họa những điểm cơ bản của NAT instance. Route table liên kết với private subnet gửi internet traffic từ các instance trong private subnet tới NAT instance trong public subnet. NAT instance sau đó gửi traffic tới internet gateway. Traffic được gán cho địa chỉ public IP của NAT instance. NAT instance chỉ định một số cổng cao cho phản hồi; nếu có phản hồi trở về, NAT instance gửi nó tới một instance trong private subnet dựa trên số cổng của phản hồi.

NAT instance phải có truy cập internet, nên nó phải nằm trong public subnet (subnet có route table chứa route tới internet gateway), và phải có địa chỉ public IP hoặc địa chỉ Elastic IP.

![Thiết lập NAT instance trong một VPC.](https://docs.aws.amazon.com/vpc/latest/userguide/images/nat-instance_updated.png)

Để bắt đầu với NAT instance, hãy tạo một NAT AMI, tạo security group cho NAT instance, rồi khởi chạy NAT instance vào VPC.

Quota NAT instance phụ thuộc vào quota instance của Region. Để biết thêm thông tin, xem [Amazon EC2 service quotas](https://docs.aws.amazon.com/general/latest/gr/ec2-service.html#limits_ec2) trong *AWS General Reference*.
