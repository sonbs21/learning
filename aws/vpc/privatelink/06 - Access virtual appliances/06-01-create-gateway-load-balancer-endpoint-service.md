# Create an inspection system as a Gateway Load Balancer endpoint service

> Nguồn: **AWS PrivateLink Guide — Create an inspection system as a Gateway Load Balancer endpoint service**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/create-gateway-load-balancer-endpoint-service.html>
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
3. [Tạo endpoint service](#3-tạo-endpoint-service)
4. [Cung cấp endpoint service](#4-cung-cấp-endpoint-service)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo dịch vụ của riêng mình chạy trên AWS PrivateLink, gọi là *endpoint service*. Bạn là service provider, còn các AWS principal tạo kết nối tới dịch vụ của bạn là service consumer.

Endpoint service cần một Network Load Balancer hoặc một Gateway Load Balancer. Trong trường hợp này, bạn sẽ tạo endpoint service bằng Gateway Load Balancer. Để biết thêm về cách tạo endpoint service bằng Network Load Balancer, xem [Create an endpoint service](../05%20-%20Share%20your%20services/05-01-create-endpoint-service.md).

---

<a id="considerations-gateway-load-balancer-endpoint-service"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Endpoint service dùng được trong Region nơi bạn đã tạo nó.
- Khi service consumer lấy thông tin về một endpoint service, họ chỉ thấy các Availability Zone mà họ có chung với service provider. Khi service provider và service consumer ở các tài khoản khác nhau, một tên Availability Zone, chẳng hạn `us-east-1a`, có thể ánh xạ tới Availability Zone vật lý khác nhau trong mỗi tài khoản AWS. Bạn có thể dùng AZ ID để nhận diện nhất quán các Availability Zone của dịch vụ. Để biết thêm thông tin, xem [AZ IDs](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-regions-availability-zones.html#az-ids) trong *Amazon EC2 User Guide*.
- Có quota đối với các tài nguyên AWS PrivateLink của bạn. Để biết thêm thông tin, xem [AWS PrivateLink quotas](../14%20-%20Quotas/14-00-vpc-limits-endpoints.md).

---

<a id="prerequisites-gateway-load-balancer-endpoint-service"></a>

## 2. Điều kiện cần có

**📘 Theo docs AWS**

- Tạo một service provider VPC có ít nhất hai subnet ở Availability Zone mà dịch vụ cần có mặt. Một subnet dành cho các security appliance instance và subnet kia dành cho Gateway Load Balancer.
- Tạo một Gateway Load Balancer trong service provider VPC. Nếu bạn định bật hỗ trợ IPv6 trên endpoint service, bạn phải bật hỗ trợ dualstack trên Gateway Load Balancer. Để biết thêm thông tin, xem [Getting started with Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/getting-started.html).
- Khởi chạy các security appliance trong service provider VPC và đăng ký chúng với một target group của load balancer.

---

<a id="create-endpoint-service-glb"></a>

## 3. Tạo endpoint service

**📘 Theo docs AWS**

Dùng quy trình sau để tạo endpoint service bằng Gateway Load Balancer.

**Để tạo endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn **Create endpoint service**.
1. Với **Load balancer type**, chọn **Gateway**.
1. Với **Available load balancers**, chọn Gateway Load Balancer của bạn.
1. Với **Require acceptance for endpoint**, chọn **Acceptance required** để yêu cầu các connection request tới endpoint service phải được chấp nhận thủ công. Nếu không, chúng được chấp nhận tự động.
1. Với **Supported IP address types**, làm một trong các việc sau:
   - Chọn **IPv4** – Cho phép endpoint service chấp nhận request IPv4.
   - Chọn **IPv6** – Cho phép endpoint service chấp nhận request IPv6.
   - Chọn **IPv4** và **IPv6** – Cho phép endpoint service chấp nhận cả request IPv4 và IPv6.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create**.

**Để tạo endpoint service bằng command line**

- [create-vpc-endpoint-service-configuration](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint-service-configuration.html) (AWS CLI)
- [New-EC2VpcEndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)

---

<a id="share-gateway-load-balancerendpoint-service"></a>

## 4. Cung cấp endpoint service

**📘 Theo docs AWS**

Service provider phải làm những việc sau để cung cấp dịch vụ cho service consumer.

- Thêm quyền cho phép từng service consumer kết nối tới endpoint service. Để biết thêm thông tin, xem [Manage permissions](../05%20-%20Share%20your%20services/05-02-configure-endpoint-service.md#add-remove-permissions).
- Cung cấp cho service consumer tên dịch vụ của bạn và các Availability Zone được hỗ trợ, để họ tạo được interface endpoint kết nối tới dịch vụ. Để biết thêm thông tin, xem quy trình bên dưới.
- Chấp nhận endpoint connection request từ service consumer. Để biết thêm thông tin, xem [Accept or reject connection requests](../05%20-%20Share%20your%20services/05-02-configure-endpoint-service.md#accept-reject-connection-requests).

Các AWS principal có thể kết nối riêng tư tới endpoint service của bạn bằng cách tạo một Gateway Load Balancer endpoint. Để biết thêm thông tin, xem [Create a Gateway Load Balancer endpoint](06-02-gateway-load-balancer-endpoints.md).

Transit gateway cũng có thể kết nối tới Gateway Load Balancer endpoint service của bạn qua một network function attachment. Chủ sở hữu transit gateway tạo một network function attachment loại Gateway Load Balancer rồi chọn endpoint service và các Availability Zone. Transit Gateway tạo một Gateway Load Balancer endpoint ở mỗi Availability Zone được chọn.

Để biết hướng dẫn về attachment, xem [Create, modify, and delete a network function attachment of type Gateway Load Balancer](https://docs.aws.amazon.com/vpc/latest/tgw/manage-nf-attachment-gwlb.html) trong *AWS Transit Gateway User Guide*.
