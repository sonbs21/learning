# VPC configuration options

> Nguồn: **Amazon VPC User Guide — VPC configuration options**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-vpc-options.html>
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

Bạn có thể chỉ định các tùy chọn cấu hình sau khi tạo VPC.

**Availability Zone**

Các data center riêng biệt có nguồn điện, mạng và kết nối dự phòng trong một AWS Region. Bạn có thể dùng nhiều AZ để vận hành ứng dụng production và database có tính sẵn sàng, khả năng chịu lỗi và khả năng mở rộng cao hơn mức có thể đạt được từ một data center duy nhất. Nếu bạn phân chia các ứng dụng chạy trong subnet ra nhiều AZ, bạn được cô lập và bảo vệ tốt hơn trước các sự cố như mất điện, sét đánh, lốc xoáy và động đất.

**CIDR block**

Bạn phải chỉ định dải địa chỉ IP cho VPC và subnet. Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).

**Tùy chọn DNS**

Nếu cần public IPv4 DNS hostname cho các EC2 instance khởi chạy vào subnet, bạn phải bật cả hai tùy chọn DNS. Để biết thêm thông tin, xem [DNS attributes for your VPC](05-08-00-vpc-dns.md).

- **Enable DNS hostnames**: Các EC2 instance khởi chạy trong VPC nhận public DNS hostname tương ứng với địa chỉ public IPv4 của chúng.
- **Enable DNS resolution**: Việc phân giải DNS cho các private DNS hostname của VPC do Amazon DNS server, gọi là Route 53 Resolver, cung cấp.

**Internet gateway**

Kết nối VPC với internet. Các instance trong public subnet truy cập được internet vì route table của subnet có một route gửi traffic hướng ra internet tới internet gateway. Nếu một server không cần truy cập được trực tiếp từ internet, bạn không nên triển khai nó vào public subnet. Để biết thêm thông tin, xem [Internet gateways](../07%20-%20Connect%20your%20VPC/07-01-00-VPC_Internet_Gateway.md).

**Name**

Tên bạn chỉ định cho VPC và các tài nguyên VPC khác được dùng để tạo Name tag. Nếu bạn dùng tính năng tự động tạo name tag trong console, giá trị tag có định dạng *name*-*resource*.

**NAT gateway**

Cho phép các instance trong private subnet gửi outbound traffic ra internet, nhưng ngăn tài nguyên trên internet kết nối tới các instance. Trong production, AWS khuyến nghị bạn triển khai một NAT gateway trong mỗi AZ đang hoạt động. Để biết thêm thông tin, xem [NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-00-vpc-nat-gateway.md).

**Route table**

Chứa một tập các quy tắc, gọi là route, xác định network traffic từ subnet hoặc gateway được chuyển tới đâu. Để biết thêm thông tin, xem [Route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md).

**Subnet**

Một dải địa chỉ IP trong VPC. Bạn có thể khởi chạy các tài nguyên AWS, chẳng hạn EC2 instance, vào subnet. Mỗi subnet nằm trọn trong một Availability Zone. Bằng cách khởi chạy instance trong ít nhất hai Availability Zone, bạn bảo vệ được ứng dụng trước sự cố của một Availability Zone đơn lẻ.

Public subnet có route trực tiếp tới internet gateway. Tài nguyên trong public subnet truy cập được internet công cộng. Private subnet không có route trực tiếp tới internet gateway. Tài nguyên trong private subnet cần một thành phần khác, chẳng hạn thiết bị NAT, để truy cập internet công cộng.

Để biết thêm thông tin, xem [Subnets](../06%20-%20Subnets/06-00-configure-subnets.md).

**Tenancy**

Tùy chọn này quyết định các EC2 instance bạn khởi chạy vào VPC sẽ chạy trên phần cứng dùng chung với các tài khoản AWS khác hay trên phần cứng dành riêng cho bạn. Nếu bạn chọn tenancy của VPC là `Default`, các EC2 instance khởi chạy vào VPC này sẽ dùng thuộc tính tenancy chỉ định lúc khởi chạy instance. Để biết thêm thông tin, xem [Launch an instance using defined parameters](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html) trong *Amazon EC2 User Guide*. Nếu bạn chọn tenancy của VPC là `Dedicated`, các instance sẽ luôn chạy dưới dạng [Dedicated Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html) trên phần cứng dành riêng cho bạn. Nếu bạn dùng AWS Outposts, Outpost của bạn cần kết nối riêng tư; bạn phải dùng tenancy `Default`.

**💡 Giải thích thêm**

- **Public hay private subnet** không phải là một ô để tích, mà do **route table** quyết định: có route trực tiếp tới internet gateway → public; không có → private.
