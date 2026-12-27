# AWS PrivateLink concepts

> Nguồn: **AWS PrivateLink Guide — AWS PrivateLink concepts**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/concepts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Sơ đồ kiến trúc](#1-sơ-đồ-kiến-trúc)
2. [Provider](#2-provider)
3. [Service consumer hoặc resource consumer](#3-service-consumer-hoặc-resource-consumer)
4. [Kết nối AWS PrivateLink](#4-kết-nối-aws-privatelink)
5. [Private hosted zone](#5-private-hosted-zone)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Amazon VPC để định nghĩa một virtual private cloud (VPC), tức một mạng ảo được cách ly về mặt logic. Bạn có thể cho phép các client trong VPC kết nối tới những đích nằm ngoài VPC đó. Ví dụ, thêm internet gateway vào VPC để cho phép truy cập internet, hoặc thêm kết nối VPN để cho phép truy cập mạng on-premises. Một cách khác là dùng AWS PrivateLink để cho phép client trong VPC kết nối tới các dịch vụ và tài nguyên ở VPC khác bằng địa chỉ IP private, như thể các dịch vụ và tài nguyên đó được host ngay trong VPC của bạn.

Dưới đây là các khái niệm quan trọng cần hiểu khi bắt đầu dùng AWS PrivateLink.

---

<a id="architecture-diagram"></a>

## 1. Sơ đồ kiến trúc

**📘 Theo docs AWS**

Sơ đồ sau cho cái nhìn tổng quan về cách AWS PrivateLink hoạt động. Consumer tạo VPC endpoint để kết nối tới các endpoint service và tài nguyên do provider host.

![Service consumer tạo VPC endpoint để kết nối tới endpoint service và tài nguyên do provider host.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/privatelink-concepts.png)

---

<a id="concepts-service-providers"></a>

## 2. Provider

**📘 Theo docs AWS**

Hiểu các khái niệm liên quan tới provider.

<a id="concepts-service-provider"></a>

### 2.1. Service provider

Chủ sở hữu của một dịch vụ là *service provider*. Service provider gồm có AWS, AWS Partner và các tài khoản AWS khác. Service provider có thể host dịch vụ của mình bằng tài nguyên AWS, chẳng hạn EC2 instance, hoặc bằng server on-premises.

<a id="concepts-resource-provider"></a>

### 2.2. Resource provider

Chủ sở hữu của một tài nguyên, ví dụ một database hoặc một Amazon EC2 instance, là resource provider. Resource provider gồm có các dịch vụ AWS, AWS Partner và các tài khoản AWS khác. Resource provider có thể host tài nguyên của mình trong VPC hoặc on-premises.

<a id="concepts-endpoint-services"></a>

### 2.3. Endpoint service

Service provider tạo một *endpoint service* để cung cấp dịch vụ của mình trong một Region. Service provider phải chỉ định một load balancer khi tạo endpoint service. Load balancer nhận request từ service consumer và định tuyến chúng tới dịch vụ của bạn.

Mặc định, service consumer không dùng được endpoint service của bạn. Bạn phải thêm quyền cho phép các AWS principal cụ thể kết nối tới endpoint service.

<a id="concepts-service-names"></a>

### 2.4. Tên dịch vụ (service name)

Mỗi endpoint service được nhận diện bằng một service name. Service consumer phải chỉ định tên dịch vụ khi tạo VPC endpoint. Service consumer có thể truy vấn service name của các dịch vụ AWS. Service provider phải chia sẻ tên dịch vụ của mình cho service consumer.

<a id="concepts-service-states"></a>

### 2.5. Trạng thái dịch vụ

Dưới đây là các trạng thái có thể có của một endpoint service:

- Pending - Endpoint service đang được tạo.
- Available - Endpoint service đã sẵn sàng.
- Failed - Không tạo được endpoint service.
- Deleting - Service provider đã xóa endpoint service và việc xóa đang diễn ra.
- Deleted - Endpoint service đã bị xóa.

<a id="concepts-resource-configuration"></a>

### 2.6. Resource configuration

Resource provider tạo một *resource configuration* để share một tài nguyên. Resource configuration là một đối tượng logic đại diện cho một tài nguyên đơn lẻ như database, một nhóm tài nguyên, hoặc một phân đoạn mạng (một tập CIDR range). Tài nguyên có thể là một địa chỉ IP, một domain-name target, hoặc một database [Amazon Relational Database Service](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html) (Amazon RDS).

Khi share với các tài khoản khác, resource provider phải share tài nguyên thông qua một resource share của [AWS Resource Access Manager](https://docs.aws.amazon.com/ram/latest/userguide/what-is.html) (AWS RAM), để cho phép các AWS principal cụ thể trong tài khoản kia kết nối tới tài nguyên qua một resource VPC endpoint.

Resource configuration có thể được liên kết với một service network, và các principal kết nối tới service network đó qua một service-network VPC endpoint.

<a id="concepts-resource-gateway"></a>

### 2.7. Resource gateway

Resource gateway là một điểm đi vào (ingress) VPC nơi tài nguyên được share. Provider tạo resource gateway để share tài nguyên từ VPC.

**💡 Giải thích thêm**

- Có **hai kiểu chia sẻ**. Chia sẻ **dịch vụ** thì cần *endpoint service* đứng sau một load balancer. Chia sẻ **tài nguyên** (database, IP, tên miền, dải CIDR) thì cần *resource configuration* cộng với *resource gateway*.

---

<a id="concepts-service-consumers"></a>

## 3. Service consumer hoặc resource consumer

**📘 Theo docs AWS**

Người dùng một dịch vụ hoặc tài nguyên là *consumer*. Consumer có thể truy cập endpoint service và tài nguyên từ VPC của mình hoặc từ on-premises.

<a id="concepts-vpc-endpoints"></a>

### 3.1. VPC endpoint

Consumer tạo một *VPC endpoint* để kết nối VPC của mình tới một endpoint service hoặc tài nguyên. Consumer phải chỉ định endpoint service, tài nguyên hoặc service network khi tạo VPC endpoint. Có nhiều loại VPC endpoint. Bạn phải tạo đúng loại VPC endpoint mà mình cần.

- `Interface` - Tạo *interface endpoint* để gửi lưu lượng TCP hoặc UDP tới một endpoint service. Lưu lượng đi tới endpoint service được phân giải bằng DNS.
- `GatewayLoadBalancer` - Tạo *Gateway Load Balancer endpoint* để gửi lưu lượng tới một nhóm virtual appliance bằng địa chỉ IP private. Bạn định tuyến lưu lượng từ VPC tới Gateway Load Balancer endpoint bằng route table. Gateway Load Balancer phân phối lưu lượng tới các virtual appliance và có thể scale theo nhu cầu.
- `Resource` - Tạo *resource endpoint* để truy cập một tài nguyên đã được share với bạn và nằm ở VPC khác. Resource endpoint cho phép bạn truy cập riêng tư và an toàn các tài nguyên như database, Amazon EC2 instance, application endpoint, domain-name target, hoặc địa chỉ IP có thể nằm trong private subnet của VPC khác hay trong môi trường on-premises. Resource endpoint không cần load balancer và cho phép bạn truy cập trực tiếp tài nguyên.
- `Tunnel` - Tạo *tunnel endpoint* để truy cập một phân đoạn mạng đã được share với bạn từ VPC hoặc tài khoản khác. Tunnel endpoint cho phép bạn tạo đường hầm riêng tư và an toàn vào một phân đoạn mạng (một danh sách CIDR range) và truy cập bất kỳ tài nguyên nào nằm trong phân đoạn đó. Tunnel endpoint yêu cầu bạn đóng gói (encapsulate) lưu lượng ứng dụng bằng GENEVE.
- `Service network` - Tạo *service-network endpoint* để truy cập một service network do bạn tạo hoặc được share với bạn. Bạn có thể dùng một service-network endpoint duy nhất để truy cập riêng tư và an toàn nhiều tài nguyên và dịch vụ được liên kết với một service network.

Còn một loại VPC endpoint khác là `Gateway`, tạo ra *gateway endpoint* để gửi lưu lượng tới Amazon S3 hoặc DynamoDB. Khác với các loại VPC endpoint còn lại, gateway endpoint không dùng AWS PrivateLink. Để biết thêm thông tin, xem [Gateway endpoints](../03%20-%20Access%20AWS%20services/03-07-00-gateway-endpoints.md).

<a id="concepts-endpoint-network-interfaces"></a>

### 3.2. Endpoint network interface

*Endpoint network interface* là một network interface do requester quản lý (requester-managed), đóng vai trò điểm vào cho lưu lượng đi tới một endpoint service, tài nguyên hoặc service network. Với mỗi subnet bạn chỉ định khi tạo VPC endpoint, AWS tạo một endpoint network interface trong subnet đó.

Nếu một VPC endpoint hỗ trợ IPv4, các endpoint network interface của nó có địa chỉ IPv4. Nếu một VPC endpoint hỗ trợ IPv6, các endpoint network interface của nó có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Khi bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.

<a id="concepts-endpoint-policies"></a>

### 3.3. Endpoint policy

*VPC endpoint policy* là một IAM resource policy mà bạn gắn vào VPC endpoint. Nó xác định principal nào được dùng VPC endpoint để truy cập endpoint service. VPC endpoint policy mặc định cho phép mọi action của mọi principal trên mọi tài nguyên qua VPC endpoint.

<a id="concepts-endpoint-states"></a>

### 3.4. Trạng thái endpoint

Khi bạn tạo một interface VPC endpoint, endpoint service nhận được một connection request. Service provider có thể chấp nhận hoặc từ chối request. Nếu service provider chấp nhận, service consumer có thể dùng VPC endpoint sau khi nó chuyển sang trạng thái Available.

Dưới đây là các trạng thái có thể có của một VPC endpoint:

- PendingAcceptance - Connection request đang chờ xử lý. Đây là trạng thái ban đầu nếu request được chấp nhận thủ công.
- Pending - Service provider đã chấp nhận connection request. Đây là trạng thái ban đầu nếu request được chấp nhận tự động. VPC endpoint quay lại trạng thái này nếu service consumer sửa VPC endpoint.
- Available - VPC endpoint đã sẵn sàng để dùng.
- Rejected - Service provider đã từ chối connection request. Service provider cũng có thể từ chối một kết nối sau khi nó đã sẵn sàng để dùng.
- Expired - Connection request đã hết hạn.
- Failed - Không thể đưa VPC endpoint vào trạng thái sẵn sàng.
- Deleting - Service consumer đã xóa VPC endpoint và việc xóa đang diễn ra.
- Deleted - VPC endpoint đã bị xóa.

AWS PrivateLink API trả về các trạng thái này ở dạng camel case.

**💡 Giải thích thêm**

Chọn loại endpoint theo **thứ bạn muốn tới**:

| Muốn tới | Loại endpoint |
| --- | --- |
| Một endpoint service (gồm cả dịch vụ AWS) | `Interface` |
| Một nhóm virtual appliance | `GatewayLoadBalancer` |
| Một tài nguyên cụ thể ở VPC khác | `Resource` |
| Cả một dải CIDR ở mạng khác | `Tunnel` |
| Nhiều tài nguyên, dịch vụ gom trong một service network | `Service network` |
| Amazon S3 hoặc DynamoDB, không dùng PrivateLink | `Gateway` |

---

<a id="privatelink-connections"></a>

## 4. Kết nối AWS PrivateLink

**📘 Theo docs AWS**

Lưu lượng từ VPC của bạn được gửi tới endpoint service hoặc tài nguyên qua một kết nối giữa VPC endpoint và endpoint service hoặc tài nguyên đó. Lưu lượng giữa VPC endpoint và endpoint service hoặc tài nguyên luôn nằm trong mạng AWS, không đi qua internet công cộng.

Service provider thêm [quyền](../05%20-%20Share%20your%20services/05-02-configure-endpoint-service.md#add-remove-permissions) để service consumer truy cập được endpoint service. Service consumer khởi tạo kết nối, còn service provider chấp nhận hoặc từ chối connection request. Chủ sở hữu tài nguyên hoặc chủ sở hữu service network share một resource configuration hoặc service network với consumer qua AWS Resource Access Manager, để consumer truy cập được tài nguyên hoặc service network.

Với interface VPC endpoint, consumer có thể dùng [endpoint policy](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md) để kiểm soát IAM principal nào được dùng VPC endpoint để truy cập một endpoint service hoặc tài nguyên.

---

<a id="concepts-private-hosted-zones"></a>

## 5. Private hosted zone

**📘 Theo docs AWS**

*Hosted zone* là nơi chứa các DNS record định nghĩa cách định tuyến lưu lượng cho một domain hoặc subdomain. Với *public hosted zone*, các record chỉ định cách định tuyến lưu lượng trên internet. Với *private hosted zone*, các record chỉ định cách định tuyến lưu lượng trong các VPC của bạn.

Bạn có thể cấu hình Amazon Route 53 để định tuyến lưu lượng của domain tới một VPC endpoint. Để biết thêm thông tin, xem [Routing traffic to a VPC endpoint using your domain name](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-to-vpc-interface-endpoint.html).

Bạn có thể dùng Route 53 để cấu hình split-horizon DNS, tức dùng cùng một tên miền cho cả website công khai lẫn endpoint service chạy trên AWS PrivateLink. Các DNS request cho public hostname từ consumer VPC được phân giải thành địa chỉ IP private của endpoint network interface, còn request từ ngoài VPC vẫn được phân giải thành các public endpoint. Để biết thêm thông tin, xem [DNS Mechanisms for Routing Traffic and Enabling Failover for AWS PrivateLink Deployments](https://aws.amazon.com/blogs/apn/reviewing-dns-mechanisms-for-routing-traffic-and-enabling-failover-for-aws-privatelink-deployments/).

**💡 Giải thích thêm**

- **Split-horizon DNS**: cùng một tên miền nhưng câu trả lời khác nhau tùy **người hỏi đứng ở đâu**. Hỏi từ trong VPC thì ra IP private, hỏi từ ngoài thì ra endpoint công khai.
