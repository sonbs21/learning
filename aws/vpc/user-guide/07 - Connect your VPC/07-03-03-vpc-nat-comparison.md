# Compare NAT gateways and NAT instances

> Nguồn: **Amazon VPC User Guide — Compare NAT gateways and NAT instances**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-comparison.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chuyển từ NAT instance sang NAT gateway](#1-chuyển-từ-nat-instance-sang-nat-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau đây là tóm tắt tổng quan các khác biệt giữa NAT gateway và NAT instance. AWS khuyến nghị bạn dùng NAT gateway vì chúng có tính sẵn sàng và băng thông tốt hơn, và bạn tốn ít công quản trị hơn.

| Thuộc tính | NAT gateway | NAT instance |
| --- | --- | --- |
| Tính sẵn sàng | Sẵn sàng cao. NAT gateway trong mỗi Availability Zone được triển khai có dự phòng. Tạo một NAT gateway trong mỗi Availability Zone để đảm bảo kiến trúc độc lập theo zone. | Dùng script để quản lý failover giữa các instance. |
| Băng thông | Scale lên tới 100 Gbps. | Phụ thuộc băng thông của instance type. |
| Bảo trì | Do AWS quản lý. Bạn không cần làm việc bảo trì nào. | Do bạn quản lý, ví dụ bằng cách cài bản cập nhật phần mềm hoặc bản vá hệ điều hành trên instance. |
| Hiệu năng | Phần mềm được tối ưu để xử lý NAT traffic. | Một AMI chung được cấu hình để thực hiện NAT. |
| Chi phí | Tính phí theo số NAT gateway bạn dùng, thời gian sử dụng và lượng dữ liệu gửi qua NAT gateway. | Tính phí theo số NAT instance bạn dùng, thời gian sử dụng, và loại và kích thước instance. |
| Loại và kích thước | Đồng nhất; bạn không cần quyết định loại hay kích thước. | Chọn loại và kích thước instance phù hợp, theo workload dự kiến. |
| Địa chỉ public IP | Chọn địa chỉ Elastic IP để liên kết với public NAT gateway lúc tạo. | Dùng địa chỉ Elastic IP hoặc địa chỉ public IP với NAT instance. Bạn có thể đổi địa chỉ public IP bất cứ lúc nào bằng cách liên kết một địa chỉ Elastic IP mới với instance. |
| Địa chỉ private IP | Tự động chọn từ dải địa chỉ IP của subnet khi bạn tạo gateway. | Gán một địa chỉ private IP cụ thể từ dải địa chỉ IP của subnet khi bạn khởi chạy instance. |
| Security group | Bạn không thể liên kết security group với NAT gateway. Bạn có thể liên kết chúng với các tài nguyên phía sau NAT gateway để kiểm soát inbound và outbound traffic. | Liên kết với NAT instance và các tài nguyên phía sau NAT instance để kiểm soát inbound và outbound traffic. |
| Network ACL | Dùng network ACL để kiểm soát traffic tới và từ subnet chứa NAT gateway. | Dùng network ACL để kiểm soát traffic tới và từ subnet chứa NAT instance. |
| Flow log | Dùng flow log để ghi lại traffic. | Dùng flow log để ghi lại traffic. |
| Port forwarding | Không hỗ trợ. | Tự tùy chỉnh cấu hình để hỗ trợ port forwarding. |
| Bastion server | Không hỗ trợ. | Dùng làm bastion server. |
| Traffic metric | Xem [CloudWatch metric của NAT gateway](07-03-01-07-00-vpc-nat-gateway-cloudwatch.md). | Xem CloudWatch metric của instance. |
| Hành vi khi timeout | Khi một kết nối bị timeout, NAT gateway trả về gói RST cho mọi tài nguyên phía sau NAT gateway cố tiếp tục kết nối (nó không gửi gói FIN). | Khi một kết nối bị timeout, NAT instance gửi gói FIN tới các tài nguyên phía sau NAT instance để đóng kết nối. |
| Phân mảnh IP | Hỗ trợ chuyển tiếp các gói tin IP bị phân mảnh cho giao thức UDP.<br />Không hỗ trợ phân mảnh cho giao thức TCP và ICMP. Các gói tin bị phân mảnh của những giao thức này sẽ bị loại bỏ. | Hỗ trợ ghép lại các gói tin IP bị phân mảnh cho giao thức UDP, TCP và ICMP. |

**💡 Giải thích thêm**

- Trang [NAT gateway basics](07-03-01-01-nat-gateway-basics.md) nói rõ hơn dòng "Địa chỉ private IP": bạn **có thể** tự chọn địa chỉ private IPv4 chính khi tạo NAT gateway, chỉ khi không chọn thì AWS mới chọn giúp.

---

<a id="nat-instance-migrate"></a>

## 1. Chuyển từ NAT instance sang NAT gateway

**📘 Theo docs AWS**

Nếu đang dùng NAT instance, AWS khuyến nghị bạn thay nó bằng NAT gateway. Bạn có thể tạo NAT gateway trong cùng subnet với NAT instance, rồi thay route đang trỏ tới NAT instance trong route table bằng một route trỏ tới NAT gateway. Để dùng cho NAT gateway chính địa chỉ Elastic IP đang dùng cho NAT instance, trước tiên bạn phải hủy liên kết địa chỉ Elastic IP khỏi NAT instance, rồi liên kết nó với NAT gateway khi tạo gateway.

Nếu bạn đổi định tuyến từ NAT instance sang NAT gateway, hoặc hủy liên kết địa chỉ Elastic IP khỏi NAT instance, mọi kết nối hiện tại sẽ bị rớt và phải được thiết lập lại. Đảm bảo bạn không có tác vụ quan trọng nào (hoặc bất kỳ tác vụ nào khác hoạt động qua NAT instance) đang chạy.
