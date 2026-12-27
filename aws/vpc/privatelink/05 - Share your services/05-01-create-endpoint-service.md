# Create a service powered by AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Create a service powered by AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/create-endpoint-service.html>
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
4. [Cung cấp endpoint service cho service consumer](#4-cung-cấp-endpoint-service-cho-service-consumer)
5. [Kết nối tới endpoint service với vai trò service consumer](#5-kết-nối-tới-endpoint-service-với-vai-trò-service-consumer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo dịch vụ của riêng mình chạy trên AWS PrivateLink, gọi là *endpoint service*. Bạn là service provider, còn các AWS principal tạo kết nối tới dịch vụ của bạn là service consumer.

Endpoint service cần một Network Load Balancer hoặc một Gateway Load Balancer. Load balancer nhận request từ service consumer và định tuyến chúng tới dịch vụ của bạn. Trong trường hợp này, bạn sẽ tạo endpoint service bằng Network Load Balancer. Để biết thêm về cách tạo endpoint service bằng Gateway Load Balancer, xem [Access virtual appliances](../06%20-%20Access%20virtual%20appliances/06-00-vpce-gateway-load-balancer.md).

---

<a id="considerations-endpoint-services"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

- Endpoint service dùng được trong Region nơi bạn đã tạo nó. Consumer có thể truy cập dịch vụ của bạn từ Region khác nếu bạn bật [truy cập cross-Region](05-00-privatelink-share-your-services.md#endpoint-service-cross-region), hoặc nếu họ dùng VPC peering hoặc transit gateway.
- Khi service consumer lấy thông tin về một endpoint service, họ chỉ thấy các Availability Zone mà họ có chung với service provider. Khi service provider và service consumer ở các tài khoản khác nhau, một tên Availability Zone, chẳng hạn `us-east-1a`, có thể ánh xạ tới Availability Zone vật lý khác nhau trong mỗi tài khoản AWS. Bạn có thể dùng AZ ID để nhận diện nhất quán các Availability Zone của dịch vụ. Để biết thêm thông tin, xem [AZ IDs](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-regions-availability-zones.html#az-ids) trong *Amazon EC2 User Guide*.
- Khi service consumer gửi lưu lượng tới một dịch vụ qua interface endpoint, địa chỉ IP nguồn mà ứng dụng nhận được là địa chỉ IP private của các load balancer node, không phải địa chỉ IP của service consumer. Nếu bạn bật proxy protocol trên load balancer, bạn có thể lấy địa chỉ của service consumer và ID của interface endpoint từ header proxy protocol. Để biết thêm thông tin, xem [Proxy protocol](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-target-groups.html#proxy-protocol) trong *User Guide for Network Load Balancers*.
- Một Network Load Balancer chỉ liên kết được với một endpoint service, nhưng một endpoint service có thể liên kết với nhiều Network Load Balancer.
- Nếu một endpoint service liên kết với nhiều Network Load Balancer, mỗi endpoint network interface được liên kết với một load balancer. Khi kết nối đầu tiên từ một endpoint network interface được khởi tạo, AWS chọn ngẫu nhiên một trong các Network Load Balancer ở cùng Availability Zone với endpoint network interface đó. Mọi connection request sau đó từ endpoint network interface này dùng load balancer đã chọn. AWS khuyến nghị dùng cùng một cấu hình listener và target group cho mọi load balancer của một endpoint service, để consumer dùng được endpoint service bất kể load balancer nào được chọn.
- Có quota đối với các tài nguyên AWS PrivateLink của bạn. Để biết thêm thông tin, xem [AWS PrivateLink quotas](../14%20-%20Quotas/14-00-vpc-limits-endpoints.md).

**💡 Giải thích thêm**

- Ứng dụng phía provider **không thấy IP thật của consumer** theo mặc định. Muốn biết thì bật **proxy protocol**.
- Quan hệ số lượng: 1 NLB → đúng 1 endpoint service; 1 endpoint service → có thể nhiều NLB.

---

<a id="prerequisites-endpoint-services"></a>

## 2. Điều kiện cần có

**📘 Theo docs AWS**

- Tạo một VPC cho endpoint service, có ít nhất một subnet ở mỗi Availability Zone mà dịch vụ cần có mặt.
- Để service consumer tạo được IPv6 interface VPC endpoint cho endpoint service của bạn, VPC và các subnet phải có IPv6 CIDR block liên kết.
- Tạo một Network Load Balancer trong VPC. Chọn một subnet cho mỗi Availability Zone mà dịch vụ cần có mặt để phục vụ service consumer. Để có độ trễ thấp và khả năng chịu lỗi, AWS khuyến nghị cung cấp dịch vụ ở ít nhất hai Availability Zone trong Region.
- Nếu Network Load Balancer của bạn có security group, nó phải cho phép lưu lượng đi vào từ địa chỉ IP của các client. Hoặc bạn có thể tắt việc đánh giá các quy tắc inbound của security group đối với lưu lượng đi qua AWS PrivateLink. Để biết thêm thông tin, xem [Security groups](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-security-groups.html) trong *User Guide for Network Load Balancers*.
- **Lưu ý khi thay đổi**

Để endpoint service chấp nhận được request IPv6, các Network Load Balancer của nó phải dùng IP address type dualstack. Các target không cần hỗ trợ lưu lượng IPv6. Để biết thêm thông tin, xem [IP address type](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/network-load-balancers.html#ip-address-type) trong *User Guide for Network Load Balancers*.

  Nếu bạn xử lý địa chỉ IP nguồn từ header proxy protocol version 2, kiểm tra rằng bạn xử lý được địa chỉ IPv6.
- Khởi chạy các instance ở mỗi Availability Zone mà dịch vụ cần có mặt, và đăng ký chúng với một target group của load balancer. Nếu bạn không khởi chạy instance ở mọi Availability Zone đã bật, bạn có thể bật cross-zone load balancing để hỗ trợ các service consumer dùng zonal DNS hostname để truy cập dịch vụ. Phí truyền dữ liệu trong Region được áp dụng khi bạn bật cross-zone load balancing. Để biết thêm thông tin, xem [Cross-zone load balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/network-load-balancers.html#cross-zone-load-balancing) trong *User Guide for Network Load Balancers*.

---

<a id="create-endpoint-service-nlb"></a>

## 3. Tạo endpoint service

**📘 Theo docs AWS**

Dùng quy trình sau để tạo endpoint service bằng Network Load Balancer.

**Để tạo endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn **Create endpoint service**.
1. Với **Load balancer type**, chọn **Network**.
1. Với **Available load balancers**, chọn các Network Load Balancer để liên kết với endpoint service. Để xem các Availability Zone được bật cho load balancer bạn đã chọn, xem **Details of selected load balancers**, **Included Availability Zones**. Endpoint service của bạn sẽ có mặt ở các Availability Zone này.
1. (Tùy chọn) Để cung cấp endpoint service từ các Region khác Region host nó, chọn các Region từ **Service Regions**. Để biết thêm thông tin, xem [Cross-Region access](05-00-privatelink-share-your-services.md#endpoint-service-cross-region).
1. Với **Require acceptance for endpoint**, chọn **Acceptance required** để yêu cầu các connection request tới endpoint service phải được chấp nhận thủ công. Nếu không, các request này được chấp nhận tự động.
1. Với **Enable private DNS name**, chọn **Associate a private DNS name with the service** để liên kết một private DNS name mà service consumer có thể dùng để truy cập dịch vụ, rồi nhập private DNS name đó. Nếu không, service consumer có thể dùng tên DNS riêng của endpoint do AWS cung cấp. Trước khi service consumer dùng được private DNS name, service provider phải xác minh rằng họ sở hữu domain. Để biết thêm thông tin, xem [Manage DNS names](05-03-manage-dns-names.md).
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

<a id="share-endpoint-service"></a>

## 4. Cung cấp endpoint service cho service consumer

**📘 Theo docs AWS**

Các AWS principal có thể kết nối riêng tư tới endpoint service của bạn bằng cách tạo một interface VPC endpoint. Service provider phải làm những việc sau để cung cấp dịch vụ cho service consumer.

- Thêm quyền cho phép từng service consumer kết nối tới endpoint service. Để biết thêm thông tin, xem [Manage permissions](05-02-configure-endpoint-service.md#add-remove-permissions).
- Cung cấp cho service consumer tên dịch vụ của bạn và các Availability Zone được hỗ trợ, để họ tạo được interface endpoint kết nối tới dịch vụ. Để biết thêm thông tin, xem [Kết nối tới endpoint service với vai trò service consumer](#connect-to-endpoint-service).
- Chấp nhận endpoint connection request từ service consumer. Để biết thêm thông tin, xem [Accept or reject connection requests](05-02-configure-endpoint-service.md#accept-reject-connection-requests).

---

<a id="connect-to-endpoint-service"></a>

## 5. Kết nối tới endpoint service với vai trò service consumer

**📘 Theo docs AWS**

Service consumer dùng quy trình sau để tạo một interface endpoint kết nối tới endpoint service của bạn.

**Để tạo interface endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Type**, chọn **Endpoint services that use NLBs and GWLBs**.
1. Với **Service name**, nhập tên dịch vụ (ví dụ, `com.amazonaws.vpce.us-east-1.vpce-svc-0e123abc123198abc`), rồi chọn **Verify service**.
1. (Tùy chọn) Để kết nối tới một endpoint service có ở Region khác với Region của endpoint, chọn **Service Region**, **Enable Cross Region endpoint**, rồi chọn Region. Để biết thêm thông tin, xem [Cross-Region access](05-00-privatelink-share-your-services.md#endpoint-service-cross-region).
1. Với **VPC**, chọn VPC mà từ đó bạn sẽ truy cập endpoint service.
1. Với **Subnets**, chọn các subnet để tạo endpoint network interface.
1. Với **IP address type**, chọn một trong các tùy chọn sau:
   - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4 và endpoint service chấp nhận request IPv4.
   - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only và endpoint service chấp nhận request IPv6.
   - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6, và endpoint service chấp nhận cả request IPv4 và IPv6.
1. Với **DNS record IP type**, chọn một trong các tùy chọn sau:
   - **IPv4** – Tạo A record cho các tên DNS private, Regional và zonal. IP address type phải là **IPv4** hoặc **Dualstack**.
   - **IPv6** – Tạo AAAA record cho các tên DNS private, Regional và zonal. IP address type phải là **IPv6** hoặc **Dualstack**.
   - **Dualstack** – Tạo A và AAAA record cho các tên DNS private, Regional và zonal. IP address type phải là **Dualstack**.
   - **Service defined** – Tạo A record cho các tên DNS private, Regional và zonal, và AAAA record cho các tên DNS Regional và zonal. IP address type phải là **Dualstack**.
1. Với **Security group**, chọn các security group để liên kết với endpoint network interface.
1. Chọn **Create endpoint**.

**Để tạo interface endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)
