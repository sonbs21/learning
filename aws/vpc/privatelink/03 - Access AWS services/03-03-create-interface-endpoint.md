# Access an AWS service using an interface VPC endpoint

> Nguồn: **AWS PrivateLink Guide — Access an AWS service using an interface VPC endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html>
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
2. [Tạo VPC endpoint](#2-tạo-vpc-endpoint)
3. [Subnet được share](#3-subnet-được-share)
4. [ICMP](#4-icmp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo một interface VPC endpoint để kết nối tới các dịch vụ chạy trên AWS PrivateLink, trong đó có nhiều dịch vụ AWS. Để có cái nhìn tổng quan, xem [AWS PrivateLink concepts](../01%20-%20What%20is%20AWS%20PrivateLink/01-01-concepts.md) và [Access AWS services through AWS PrivateLink](03-00-privatelink-access-aws-services.md).

Với mỗi subnet bạn chỉ định từ VPC, AWS tạo một endpoint network interface trong subnet và gán cho nó một địa chỉ IP private từ dải địa chỉ của subnet. Endpoint network interface là network interface do requester quản lý; bạn xem được nó trong tài khoản AWS của mình, nhưng không tự quản lý được.

Bạn bị tính phí theo giờ sử dụng và phí xử lý dữ liệu. Để biết thêm thông tin, xem [Interface endpoint pricing](https://aws.amazon.com/privatelink/pricing/#Interface_Endpoint_pricing).

---

<a id="prerequisites-interface-endpoints"></a>

## 1. Điều kiện cần có

**📘 Theo docs AWS**

- Triển khai các tài nguyên sẽ truy cập dịch vụ AWS trong VPC của bạn.
- Để dùng private DNS, bạn phải bật DNS hostnames và DNS resolution cho VPC. Để biết thêm thông tin, xem [View and update DNS attributes](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating) trong *Amazon VPC User Guide*.
- Để bật IPv6 cho interface endpoint, dịch vụ AWS phải hỗ trợ truy cập qua IPv6. Để biết thêm thông tin, xem [IP address types](03-00-privatelink-access-aws-services.md#aws-service-ip-address-type).
- Tạo một security group cho endpoint network interface, cho phép lưu lượng dự kiến từ các tài nguyên trong VPC. Ví dụ, để đảm bảo AWS CLI gửi được request HTTPS tới dịch vụ AWS, security group phải cho phép lưu lượng HTTPS đi vào.
- Nếu tài nguyên của bạn nằm trong subnet có network ACL, kiểm tra rằng network ACL cho phép lưu lượng giữa các tài nguyên trong VPC và các endpoint network interface.
- Có quota đối với các tài nguyên AWS PrivateLink của bạn. Để biết thêm thông tin, xem [AWS PrivateLink quotas](../14%20-%20Quotas/14-00-vpc-limits-endpoints.md).

---

<a id="create-interface-endpoint-aws"></a>

## 2. Tạo VPC endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một interface VPC endpoint kết nối tới một dịch vụ AWS.

**Để tạo interface endpoint cho một dịch vụ AWS**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Type**, chọn **AWS services**.
1. (Tùy chọn) Nếu tạo endpoint tới một dịch vụ AWS ở Region khác, chọn checkbox **Enable cross Region endpoint** rồi chọn **service region** từ danh sách thả xuống.
1. Với **Service name**, chọn dịch vụ. Để biết thêm thông tin, xem [AWS services that integrate with AWS PrivateLink](03-01-aws-services-privatelink-support.md).
1. Với **VPC**, chọn VPC mà từ đó bạn sẽ truy cập dịch vụ AWS.
1. Nếu ở Bước 5 bạn đã chọn service name của Amazon S3, và bạn muốn cấu hình [hỗ trợ private DNS](03-07-01-vpc-endpoints-s3.md#private-dns-s3), chọn **Additional settings**, **Enable DNS name**. Khi bạn chọn mục này, **Enable private DNS only for inbound endpoint** cũng tự động được chọn. Bạn chỉ cấu hình được private DNS với inbound Resolver endpoint cho interface endpoint của Amazon S3. Nếu bạn không có gateway endpoint cho Amazon S3 mà chọn **Enable private DNS only for inbound endpoint**, bạn sẽ gặp lỗi khi thực hiện bước cuối của quy trình này.

   Nếu ở Bước 5 bạn đã chọn service name của bất kỳ dịch vụ nào khác Amazon S3, **Additional settings**, **Enable DNS name** đã được chọn sẵn. AWS khuyến nghị giữ mặc định này. Nó đảm bảo các request dùng public service endpoint, chẳng hạn request gửi qua AWS SDK, được phân giải tới VPC endpoint của bạn.
1. Với **Subnets**, chọn các subnet để tạo endpoint network interface. Bạn có thể chọn một subnet cho mỗi Availability Zone. Bạn không thể chọn nhiều subnet trong cùng một Availability Zone. Để biết thêm thông tin, xem [Subnets and Availability Zones](03-00-privatelink-access-aws-services.md#aws-service-subnets-zones).

   Mặc định, AWS chọn địa chỉ IP từ dải địa chỉ IP của subnet và gán chúng cho các endpoint network interface. Để tự chọn địa chỉ IP, chọn **Designate IP addresses**. Lưu ý rằng bốn địa chỉ IP đầu tiên và địa chỉ IP cuối cùng trong CIDR block của subnet được dành riêng cho mục đích nội bộ, nên bạn không thể chỉ định chúng cho endpoint network interface.
1. Với **IP address type**, chọn một trong các tùy chọn sau:
   - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4 và dịch vụ chấp nhận request IPv4.
   - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only và dịch vụ chấp nhận request IPv6.
   - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6, và dịch vụ chấp nhận cả request IPv4 và IPv6.
1. Với **Security groups**, chọn các security group để liên kết với endpoint network interface. Mặc định, AWS liên kết default security group của VPC.
1. Với **Policy**, để cho phép mọi thao tác của mọi principal trên mọi tài nguyên qua interface endpoint, chọn **Full access**. Để giới hạn truy cập, chọn **Custom** rồi nhập một policy. Tùy chọn này chỉ có nếu dịch vụ hỗ trợ VPC endpoint policy. Để biết thêm thông tin, xem [Endpoint policies](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md).
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**.

**Để tạo interface endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Trang gốc ghi "Bước 5" khi nói về việc chọn service name, nhưng đếm theo danh sách thì đó là **bước 6**. Bước 5 là bước tùy chọn cross-Region.

---

<a id="interface-endpoint-shared-subnets"></a>

## 3. Subnet được share

**📘 Theo docs AWS**

Bạn không thể tạo, describe, sửa hoặc xóa VPC endpoint trong các subnet được share với bạn. Các VPC endpoint do một dịch vụ AWS quản lý (service managed VPC endpoint) có thể được dịch vụ đó tạo trong subnet được share.

---

<a id="interface-endpoint-icmp"></a>

## 4. ICMP

**📘 Theo docs AWS**

Interface endpoint không trả lời các request **ping**. Bạn có thể dùng lệnh **nc** hoặc **nmap** thay thế.
