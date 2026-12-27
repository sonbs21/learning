# Access an inspection system using a Gateway Load Balancer endpoint

> Nguồn: **AWS PrivateLink Guide — Access an inspection system using a Gateway Load Balancer endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/gateway-load-balancer-endpoints.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lưu ý](#1-các-lưu-ý)
2. [Điều kiện cần có](#2-điều-kiện-cần-có)
3. [Tạo endpoint](#3-tạo-endpoint)
4. [Cấu hình định tuyến](#4-cấu-hình-định-tuyến)
5. [Quản lý tag](#5-quản-lý-tag)
6. [Xóa Gateway Load Balancer endpoint](#6-xóa-gateway-load-balancer-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo một Gateway Load Balancer endpoint để kết nối tới các [endpoint service](../01%20-%20What%20is%20AWS%20PrivateLink/01-01-concepts.md#concepts-endpoint-services) chạy trên AWS PrivateLink.

Với mỗi subnet bạn chỉ định từ VPC, AWS tạo một endpoint network interface trong subnet và gán cho nó một địa chỉ IP private từ dải địa chỉ của subnet. Endpoint network interface là network interface do requester quản lý; bạn xem được nó trong tài khoản AWS của mình, nhưng không tự quản lý được.

Bạn bị tính phí theo giờ sử dụng và phí xử lý dữ liệu. Để biết thêm thông tin, xem [Gateway Load Balancer endpoint pricing](https://aws.amazon.com/privatelink/pricing/#Gateway_Load_Balancer_Endpoint_pricing).

---

<a id="considerations-gateway-load-balancer-endpoints"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Bạn chỉ có thể chọn một Availability Zone trong service consumer VPC. Bạn không thể đổi subnet này về sau. Để dùng Gateway Load Balancer endpoint ở một subnet khác, bạn phải tạo Gateway Load Balancer endpoint mới.
- Bạn có thể tạo một Gateway Load Balancer endpoint cho mỗi Availability Zone cho mỗi dịch vụ, và bạn phải chọn Availability Zone mà Gateway Load Balancer hỗ trợ. Khi service provider và service consumer ở các tài khoản khác nhau, một tên Availability Zone, chẳng hạn `us-east-1a`, có thể ánh xạ tới Availability Zone vật lý khác nhau trong mỗi tài khoản AWS. Bạn có thể dùng AZ ID để nhận diện nhất quán các Availability Zone của dịch vụ. Để biết thêm thông tin, xem [AZ IDs](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-regions-availability-zones.html#az-ids) trong *Amazon EC2 User Guide*.
- Trước khi bạn dùng được endpoint service, service provider phải chấp nhận các connection request. Dịch vụ không thể khởi tạo request tới tài nguyên trong VPC của bạn qua VPC endpoint. Endpoint chỉ trả về phản hồi cho lưu lượng do tài nguyên trong VPC của bạn khởi tạo.
- Mỗi Gateway Load Balancer endpoint có thể hỗ trợ băng thông tới 10 Gbps cho mỗi Availability Zone và tự động scale tới 100 Gbps.
- Nếu một endpoint service liên kết với nhiều Gateway Load Balancer, một Gateway Load Balancer endpoint chỉ thiết lập kết nối với một load balancer cho mỗi Availability Zone.
- Để giữ lưu lượng trong cùng Availability Zone, AWS khuyến nghị tạo một Gateway Load Balancer endpoint ở mỗi Availability Zone mà bạn sẽ gửi lưu lượng tới.
- Client IP preservation của Network Load Balancer không được hỗ trợ khi lưu lượng được định tuyến qua Gateway Load Balancer endpoint, kể cả khi target nằm trong cùng VPC với Network Load Balancer.
- Nếu các application server và Gateway Load Balancer endpoint nằm trong cùng subnet, các quy tắc NACL được đánh giá đối với lưu lượng từ application server tới Gateway Load Balancer endpoint.
- Nếu bạn dùng Gateway Load Balancer với egress-only internet gateway, lưu lượng IPv6 bị drop. Thay vào đó, dùng internet gateway và các quy tắc firewall inbound.
- Có quota đối với các tài nguyên AWS PrivateLink của bạn. Để biết thêm thông tin, xem [AWS PrivateLink quotas](../14%20-%20Quotas/14-00-vpc-limits-endpoints.md).

---

<a id="prerequisites-gateway-load-balancer-endpoints"></a>

## 2. Điều kiện cần có

**📘 Theo docs AWS**

- Tạo một service consumer VPC có ít nhất hai subnet ở Availability Zone mà từ đó bạn sẽ truy cập dịch vụ. Một subnet dành cho các application server và subnet kia dành cho Gateway Load Balancer endpoint.
- Để kiểm tra endpoint service hỗ trợ những Availability Zone nào, describe endpoint service bằng console hoặc lệnh [describe-vpc-endpoint-services](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-endpoint-services.html).
- Nếu tài nguyên của bạn nằm trong subnet có network ACL, kiểm tra rằng network ACL cho phép lưu lượng giữa các endpoint network interface và các tài nguyên trong VPC.

---

<a id="create-gateway-load-balancer-endpoint"></a>

## 3. Tạo endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một Gateway Load Balancer endpoint kết nối tới endpoint service của hệ thống kiểm tra.

**Để tạo Gateway Load Balancer endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Type**, chọn **Endpoint services that use NLBs and GWLBs**.
1. Với **Service name**, nhập tên dịch vụ, rồi chọn **Verify service**.
1. Với **VPC**, chọn VPC mà từ đó bạn sẽ truy cập endpoint service.
1. Với **Subnets**, chọn một subnet để tạo endpoint network interface.
1. Với **IP address type**, chọn một trong các tùy chọn sau:
   - **IPv4** – Gán địa chỉ IPv4 cho endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu subnet được chọn có dải địa chỉ IPv4.
   - **IPv6** – Gán địa chỉ IPv6 cho endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu subnet được chọn là subnet IPv6-only.
   - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu subnet được chọn có cả dải địa chỉ IPv4 và IPv6.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**. Trạng thái ban đầu là `pending acceptance`.

**Để tạo Gateway Load Balancer endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="configure-routing-gateway-load-balancer-endpoint"></a>

## 4. Cấu hình định tuyến

**📘 Theo docs AWS**

Dùng quy trình sau để cấu hình các route table của service consumer VPC. Việc này cho phép security appliance kiểm tra bảo mật đối với lưu lượng inbound đi tới các application server. Để biết thêm thông tin, xem [Routing](06-00-vpce-gateway-load-balancer.md#gateway-load-balancer-endpoints-routing).

**Để cấu hình định tuyến bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route Tables**.
1. Chọn route table của internet gateway rồi làm như sau:
   1. Chọn **Actions**, **Edit routes**.
   1. Nếu bạn hỗ trợ IPv4, chọn **Add route**. Với **Destination**, nhập IPv4 CIDR block của subnet chứa các application server. Với **Target**, chọn VPC endpoint.
   1. Nếu bạn hỗ trợ IPv6, chọn **Add route**. Với **Destination**, nhập IPv6 CIDR block của subnet chứa các application server. Với **Target**, chọn VPC endpoint.
   1. Chọn **Save changes**.
1. Chọn route table của subnet chứa các application server rồi làm như sau:
   1. Chọn **Actions**, **Edit routes**.
   1. Nếu bạn hỗ trợ IPv4, chọn **Add route**. Với **Destination**, nhập **0.0.0.0/0**. Với **Target**, chọn VPC endpoint.
   1. Nếu bạn hỗ trợ IPv6, chọn **Add route**. Với **Destination**, nhập **::/0**. Với **Target**, chọn VPC endpoint.
   1. Chọn **Save changes**.
1. Chọn route table của subnet chứa Gateway Load Balancer endpoint rồi làm như sau:
   1. Chọn **Actions**, **Edit routes**.
   1. Nếu bạn hỗ trợ IPv4, chọn **Add route**. Với **Destination**, nhập **0.0.0.0/0**. Với **Target**, chọn internet gateway.
   1. Nếu bạn hỗ trợ IPv6, chọn **Add route**. Với **Destination**, nhập **::/0**. Với **Target**, chọn internet gateway.
   1. Chọn **Save changes**.

**Để cấu hình định tuyến bằng command line**

- [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) (AWS CLI)
- [New-EC2Route](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Route.html) (AWS Tools for Windows PowerShell)

---

<a id="add-remove-gateway-load-balancer-endpoint-tags"></a>

## 5. Quản lý tag

**📘 Theo docs AWS**

Bạn có thể gắn tag cho Gateway Load Balancer endpoint để dễ nhận diện hoặc phân loại nó theo nhu cầu của tổ chức.

**Để quản lý tag bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Manage tags**.
1. Với mỗi tag cần thêm, chọn **Add new tag** rồi nhập tag key và tag value.
1. Để gỡ một tag, chọn **Remove** ở bên phải tag key và value.
1. Chọn **Save**.

**Để quản lý tag bằng command line**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) và [delete-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) và [Remove-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2Tag.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Bước 3 trong trang gốc ghi "interface endpoint", dù mục này nói về **Gateway Load Balancer endpoint**. Hãy chọn đúng endpoint bạn cần gắn tag.

---

<a id="delete-gateway-load-balancer-endpoint"></a>

## 6. Xóa Gateway Load Balancer endpoint

**📘 Theo docs AWS**

Khi không còn dùng một endpoint, bạn có thể xóa nó. Xóa Gateway Load Balancer endpoint cũng xóa luôn các endpoint network interface. Bạn không thể xóa Gateway Load Balancer endpoint nếu trong route table còn route trỏ tới endpoint đó.

**Để xóa Gateway Load Balancer endpoint**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints** rồi chọn endpoint của bạn.
1. Chọn **Actions**, **Delete Endpoint**.
1. Trong màn hình xác nhận, chọn **Yes, Delete**.

**Để xóa Gateway Load Balancer endpoint**

- [delete-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoints.html) (AWS CLI)
- [Remove-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)
