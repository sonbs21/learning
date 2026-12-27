# Share your services through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Share your services through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-share-your-services.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [DNS hostname](#2-dns-hostname)
3. [Private DNS](#3-private-dns)
4. [Subnet và Availability Zone](#4-subnet-và-availability-zone)
5. [Truy cập cross-Region](#5-truy-cập-cross-region)
6. [IP address type](#6-ip-address-type)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể host dịch vụ của riêng mình chạy trên AWS PrivateLink, gọi là *endpoint service*, và chia sẻ nó với các khách hàng AWS khác.

**Các chủ đề**

- [Create an endpoint service](05-01-create-endpoint-service.md)
- [Configure an endpoint service](05-02-configure-endpoint-service.md)
- [Manage DNS names](05-03-manage-dns-names.md)
- [Receive alerts for endpoint service events](05-04-create-notification-endpoint-service.md)
- [Delete an endpoint service](05-05-delete-endpoint-service.md)

---

<a id="endpoint-service-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Sơ đồ sau cho thấy cách bạn chia sẻ dịch vụ được host trong AWS với các khách hàng AWS khác, và cách các khách hàng đó kết nối tới dịch vụ. Với vai trò service provider, bạn tạo một Network Load Balancer trong VPC làm front end của dịch vụ. Sau đó bạn chọn load balancer này khi tạo cấu hình VPC endpoint service. Bạn cấp quyền cho các AWS principal cụ thể để họ kết nối được tới dịch vụ. Với vai trò service consumer, khách hàng tạo một interface VPC endpoint, thứ thiết lập kết nối giữa các subnet họ chọn trong VPC của họ và endpoint service của bạn. Load balancer nhận request từ service consumer và định tuyến chúng tới các target đang host dịch vụ.

![Service consumer kết nối tới các endpoint service do service provider host.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/endpoint-services.png)

Để có độ trễ thấp và tính sẵn sàng cao, AWS khuyến nghị cung cấp dịch vụ ở ít nhất hai Availability Zone.

**💡 Giải thích thêm**

Đường đi của một request:

```text
Client ở VPC consumer → interface endpoint → endpoint service → Network Load Balancer → target
```

---

<a id="endpoint-service-dns-hostnames"></a>

## 2. DNS hostname

**📘 Theo docs AWS**

Khi service provider tạo một VPC endpoint service, AWS sinh ra một DNS hostname riêng cho dịch vụ đó. Các tên này có cú pháp sau:

```
endpoint_service_id.region.vpce.amazonaws.com
```

Dưới đây là một ví dụ về DNS hostname của một VPC endpoint service ở Region us-east-2:

```
vpce-svc-071afff70666e61e0.us-east-2.vpce.amazonaws.com
```

Khi service consumer tạo một interface VPC endpoint, AWS tạo các tên DNS Regional và zonal mà service consumer có thể dùng để giao tiếp với endpoint service. Tên Regional có cú pháp sau:

```
endpoint_id.endpoint_service_id.service_region.vpce.amazonaws.com
```

Tên zonal có cú pháp sau:

```
endpoint_id-endpoint_zone.endpoint_service_id.service_region.vpce.amazonaws.com
```

---

<a id="endpoint-service-private-dns"></a>

## 3. Private DNS

**📘 Theo docs AWS**

Service provider cũng có thể liên kết một private DNS name với endpoint service của mình, để service consumer tiếp tục truy cập dịch vụ bằng tên DNS hiện có của nó. Nếu service provider liên kết một private DNS name với endpoint service, service consumer có thể bật private DNS name cho interface endpoint của họ. Nếu service provider không bật private DNS, service consumer có thể phải cập nhật ứng dụng để dùng tên DNS công khai của VPC endpoint service. Để biết thêm thông tin, xem [Manage DNS names](05-03-manage-dns-names.md).

---

<a id="endpoint-service-subnets-zones"></a>

## 4. Subnet và Availability Zone

**📘 Theo docs AWS**

Endpoint service của bạn có mặt ở các Availability Zone mà bạn bật cho Network Load Balancer. Để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị bật load balancer ở ít nhất hai Availability Zone, triển khai EC2 instance ở mỗi zone đã bật, và đăng ký các instance này với target group của load balancer.

Bạn có thể bật cross-zone load balancing thay cho việc host endpoint service ở nhiều Availability Zone. Tuy nhiên, consumer sẽ mất quyền truy cập endpoint service từ cả hai zone nếu zone host endpoint service bị lỗi. Cũng cần lưu ý rằng khi bạn bật cross-zone load balancing cho Network Load Balancer, phí truyền dữ liệu EC2 được áp dụng.

Consumer có thể tạo interface VPC endpoint ở các Availability Zone có endpoint service của bạn. AWS tạo một endpoint network interface trong mỗi subnet mà consumer cấu hình cho VPC endpoint. AWS gán địa chỉ IP cho mỗi endpoint network interface từ subnet của nó, dựa trên IP address type của VPC endpoint. Khi một request dùng Regional endpoint của VPC endpoint service, AWS chọn một endpoint network interface khỏe mạnh, dùng thuật toán round robin để luân phiên giữa các network interface ở các Availability Zone khác nhau. Sau đó AWS phân giải lưu lượng thành địa chỉ IP của endpoint network interface được chọn.

Consumer có thể dùng các zonal endpoint của VPC endpoint nếu use case của họ phù hợp hơn với việc giữ lưu lượng trong cùng Availability Zone.

---

<a id="endpoint-service-cross-region"></a>

## 5. Truy cập cross-Region

**📘 Theo docs AWS**

Service provider có thể host dịch vụ ở một Region và cung cấp nó ở một tập các Region được hỗ trợ (supported Region). Service consumer chọn một service Region khi tạo endpoint.

**Quyền**

- Mặc định, IAM entity không có quyền cung cấp một endpoint service ở nhiều Region hoặc truy cập một endpoint service qua Region khác. Để cấp các quyền cần cho truy cập cross-Region, IAM administrator có thể tạo IAM policy cho phép permission-only action `vpce:AllowMultiRegion`.
- Để kiểm soát những Region mà một IAM entity có thể chỉ định làm supported Region khi tạo endpoint service, dùng condition key `ec2:VpceSupportedRegion`.
- Để kiểm soát những Region mà một IAM entity có thể chỉ định làm service Region khi tạo VPC endpoint, dùng condition key `ec2:VpceServiceRegion`.

**Các lưu ý**

- Service provider phải opt in vào một opt-in Region trước khi thêm nó làm supported Region cho endpoint service.
- Endpoint service của bạn phải truy cập được từ Region host nó. Bạn không thể gỡ Region host khỏi tập supported Region. Để dự phòng, bạn có thể triển khai endpoint service ở nhiều Region và bật truy cập cross-Region cho từng endpoint service.
- Service consumer phải opt in vào một opt-in Region trước khi chọn nó làm service Region cho endpoint. Bất cứ khi nào có thể, AWS khuyến nghị service consumer truy cập dịch vụ bằng kết nối trong cùng Region thay vì kết nối cross-Region. Kết nối trong cùng Region có độ trễ thấp hơn và chi phí thấp hơn.
- Nếu service provider gỡ một Region khỏi tập supported Region, service consumer không thể chọn Region đó làm service Region khi tạo endpoint mới. Lưu ý rằng điều này không ảnh hưởng tới việc truy cập endpoint service từ các endpoint hiện có đang dùng Region này làm service Region.
- Để có tính sẵn sàng cao, provider phải dùng ít nhất hai Availability Zone. Truy cập cross-Region không yêu cầu provider và consumer dùng cùng các Availability Zone.
- Truy cập cross-Region không được hỗ trợ cho các Availability Zone sau: `use1-az3`, `usw1-az2`, `apne1-az3`, `apne2-az2` và `apne2-az4`.
- Với truy cập cross-Region, AWS PrivateLink quản lý failover giữa các Availability Zone. Nó không quản lý failover giữa các Region.
- Truy cập cross-Region không được hỗ trợ cho Network Load Balancer có cấu hình giá trị tùy chỉnh cho TCP idle timeout.
- Truy cập cross-Region không được hỗ trợ với UDP fragmentation.
- Truy cập cross-Region chỉ được hỗ trợ cho các dịch vụ bạn chia sẻ qua AWS PrivateLink.

**💡 Giải thích thêm**

- **Supported Region**: danh sách Region mà **provider** mở dịch vụ. **Service Region**: Region mà **consumer** chọn khi tạo endpoint.

---

<a id="endpoint-service-ip-address-type"></a>

## 6. IP address type

**📘 Theo docs AWS**

Service provider có thể cung cấp service endpoint của mình cho service consumer qua IPv4, IPv6, hoặc cả IPv4 và IPv6, ngay cả khi backend server của họ chỉ hỗ trợ IPv4. Nếu bạn bật hỗ trợ dualstack, các consumer hiện có có thể tiếp tục dùng IPv4 để truy cập dịch vụ, còn consumer mới có thể chọn dùng IPv6.

Nếu một interface VPC endpoint hỗ trợ IPv4, các endpoint network interface có địa chỉ IPv4. Nếu một interface VPC endpoint hỗ trợ IPv6, các endpoint network interface có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Nếu bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.

**Yêu cầu để bật IPv6 cho endpoint service**

- VPC và các subnet của endpoint service phải có IPv6 CIDR block liên kết.
- Mọi Network Load Balancer của endpoint service phải dùng IP address type dualstack. Các target không cần hỗ trợ lưu lượng IPv6. Nếu dịch vụ xử lý địa chỉ IP nguồn từ header proxy protocol version 2, nó phải xử lý được địa chỉ IPv6.

**Yêu cầu để bật IPv6 cho interface endpoint**

- Endpoint service phải hỗ trợ request IPv6.
- IP address type của interface endpoint phải tương thích với các subnet của interface endpoint, như mô tả sau:
  - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4.
  - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
  - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.

**DNS record IP address type của interface endpoint**

DNS record IP address type mà interface endpoint hỗ trợ quyết định các DNS record mà AWS tạo. DNS record IP address type của interface endpoint phải tương thích với IP address type của interface endpoint, như mô tả sau:

- **IPv4** – Tạo A record cho các tên DNS private, Regional và zonal. IP address type phải là **IPv4** hoặc **Dualstack**.
- **IPv6** – Tạo AAAA record cho các tên DNS private, Regional và zonal. IP address type phải là **IPv6** hoặc **Dualstack**.
- **Dualstack** – Tạo A và AAAA record cho các tên DNS private, Regional và zonal. IP address type phải là **Dualstack**.
