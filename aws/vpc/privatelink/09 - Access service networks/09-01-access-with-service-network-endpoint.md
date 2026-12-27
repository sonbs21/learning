# Access a service network through a service-network endpoint

> Nguồn: **AWS PrivateLink Guide — Access a service network through a service-network endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/access-with-service-network-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo service network endpoint](#2-tạo-service-network-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập một service network bằng service-network endpoint. Service-network endpoint cung cấp quyền truy cập riêng tư tới các resource configuration và dịch vụ trong service network.

---

<a id="prerequisites-sn-endpoints"></a>

## 1. Điều kiện cần có

**📘 Theo docs AWS**

Để tạo service-network endpoint, bạn phải đáp ứng các điều kiện sau.

- Bạn phải có một service network do bạn tạo, hoặc được share với bạn từ tài khoản khác qua AWS RAM.
- Nếu một service network được share với bạn từ tài khoản khác, bạn phải xem xét và chấp nhận resource share chứa service network đó. Để biết thêm thông tin, xem [Accepting and rejecting invitations](https://docs.aws.amazon.com/ram/latest/userguide/working-with-shared-invitations.html) trong *AWS RAM User Guide*.
- Với các VPC Lattice service được liên kết với service network, service-network endpoint cần một block /28 liền kề (16 địa chỉ IPv4) cho mỗi Availability Zone. Block /28 này được cấp phát khi tạo endpoint, kể cả khi service network hiện chưa có dịch vụ nào. Block /28 phải gồm 16 địa chỉ IPv4 liền kề, chưa bị chiếm dụng, và không được chồng lấn với năm địa chỉ AWS dành riêng (bốn IP đầu và IP cuối trong subnet). Với IPv6, một block /80 cho mỗi Availability Zone được cấp phát cho các VPC Lattice service. Đảm bảo mỗi subnet bạn chọn có đủ không gian địa chỉ liền kề còn trống.
- Với các VPC Lattice resource (Layer 4/TCP) được liên kết với service network, cần một địa chỉ IPv4 cho mỗi resource configuration cho mỗi Availability Zone. Không cần không gian địa chỉ liền kề. Có thể cấp phát tới 63 địa chỉ IP cho mỗi elastic network interface. Khi số resource configuration vượt giới hạn này, một elastic network interface nữa được tạo trong cùng subnet. Với IPv6, một block /80 được gán trên elastic network interface đầu tiên được tạo cho các tài nguyên; không có elastic network interface nào được tạo thêm khi dùng IPv6.

Nếu bạn cần tránh tiêu tốn địa chỉ IP của VPC CIDR, hoặc dự kiến có số lượng lớn resource configuration được liên kết với service network, hãy cân nhắc dùng service network VPC association thay thế. Để biết thêm thông tin, xem [Manage VPC endpoint associations](https://docs.aws.amazon.com/vpc-lattice/latest/ug/service-network-associations.html#service-network-vpc-endpoint-associations) trong *Amazon VPC Lattice User Guide*.

---

<a id="create-service-network-endpoint"></a>

## 2. Tạo service network endpoint

**📘 Theo docs AWS**

Tạo một service-network endpoint để truy cập service network đã được share với bạn. Sau khi tạo service-network endpoint, bạn có thể sửa security group, subnet (chỉ thêm), thiết lập private DNS hoặc tag của nó.

**Để tạo service-network endpoint**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, dưới **PrivateLink and Lattice**, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Bạn có thể chỉ định một tên để dễ tìm và quản lý endpoint.
1. Với **Type**, chọn **Service networks**.
1. Với **Service networks**, chọn service network.
1. Với **Network settings**, chọn VPC mà từ đó bạn sẽ truy cập service network.
1. Nếu bạn muốn cấu hình hỗ trợ private DNS, chọn **Additional settings**, **Enable private DNS name**. Để dùng tính năng này, đảm bảo các thuộc tính **Enable DNS hostnames** và **Enable DNS support** đã được bật cho VPC.
1. Với **Subnets**, chọn một subnet để tạo endpoint network interface.

   Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị cấu hình ít nhất hai Availability Zone cho mỗi VPC endpoint.
1. Với **Security groups**, chọn một security group.

   Nếu bạn không chỉ định security group, AWS liên kết default security group của VPC.
1. Chọn **Create endpoint**.

**Để tạo service-network endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)
