# Gateway endpoints

> Nguồn: **AWS PrivateLink Guide — Gateway endpoints**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/gateway-endpoints.html>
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
2. [Định tuyến](#2-định-tuyến)
3. [Bảo mật](#3-bảo-mật)
4. [IP address type](#4-ip-address-type)
5. [DNS record IP type](#5-dns-record-ip-type)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Gateway VPC endpoint cung cấp kết nối đáng tin cậy tới Amazon S3 và DynamoDB mà không cần internet gateway hay thiết bị NAT cho VPC. Khác với các loại VPC endpoint khác, gateway endpoint không dùng AWS PrivateLink.

Amazon S3 và DynamoDB hỗ trợ cả gateway endpoint và interface endpoint. Để so sánh các lựa chọn, xem:

- [Types of VPC endpoints for Amazon S3](https://docs.aws.amazon.com/AmazonS3/latest/userguide/privatelink-interface-endpoints.html#types-of-vpc-endpoints-for-s3)
- [Types of VPC endpoints for Amazon DynamoDB](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/privatelink-interface-endpoints.html#types-of-vpc-endpoints-for-ddb)

**Giá**

Không mất thêm phí khi dùng gateway endpoint.

**Các chủ đề**

- [Endpoints for Amazon S3](03-07-01-vpc-endpoints-s3.md)
- [Endpoints for DynamoDB](03-07-02-vpc-endpoints-ddb.md)

---

<a id="gateway-endpoint-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể truy cập Amazon S3 và DynamoDB qua public service endpoint của chúng hoặc qua gateway endpoint. Phần tổng quan này so sánh hai cách đó.

**Truy cập qua internet gateway**

Sơ đồ sau cho thấy cách các instance truy cập Amazon S3 và DynamoDB qua public service endpoint. Lưu lượng tới Amazon S3 hoặc DynamoDB từ một instance trong public subnet được định tuyến tới internet gateway của VPC rồi tới dịch vụ. Instance trong private subnet không gửi được lưu lượng tới Amazon S3 hoặc DynamoDB, vì theo định nghĩa private subnet không có route tới internet gateway. Để cho phép instance trong private subnet gửi lưu lượng tới Amazon S3 hoặc DynamoDB, bạn sẽ thêm một thiết bị NAT vào public subnet và định tuyến lưu lượng trong private subnet tới thiết bị NAT đó. Dù lưu lượng tới Amazon S3 hoặc DynamoDB đi qua internet gateway, nó không rời khỏi mạng AWS.

![Lưu lượng rời VPC qua internet gateway nhưng vẫn nằm trong mạng AWS.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/without-gateway-endpoints.png)

**Truy cập qua gateway endpoint**

Sơ đồ sau cho thấy cách các instance truy cập Amazon S3 và DynamoDB qua gateway endpoint. Lưu lượng từ VPC tới Amazon S3 hoặc DynamoDB được định tuyến tới gateway endpoint. Mỗi route table của subnet phải có một route gửi lưu lượng đi tới dịch vụ vào gateway endpoint, dùng prefix list của dịch vụ. Để biết thêm thông tin, xem [AWS-managed prefix lists](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) trong *Amazon VPC User Guide*.

![Lưu lượng từ VPC được định tuyến tới gateway endpoint.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/gateway-endpoints.png)

---

<a id="gateway-endpoint-routing"></a>

## 2. Định tuyến

**📘 Theo docs AWS**

Khi tạo gateway endpoint, bạn chọn các VPC route table của những subnet mà bạn bật. Route sau được tự động thêm vào từng route table bạn chọn. Destination là một prefix list của dịch vụ, do AWS sở hữu, còn target là gateway endpoint.

| Destination | Target |
| --- | --- |
| *prefix\_list\_id* | *gateway\_endpoint\_id* |

**Các lưu ý**

- Bạn có thể xem các endpoint route mà AWS thêm vào route table, nhưng không sửa hoặc xóa được chúng. Để thêm endpoint route vào một route table, liên kết route table đó với gateway endpoint. AWS xóa endpoint route khi bạn hủy liên kết route table khỏi gateway endpoint hoặc khi bạn xóa gateway endpoint.
- Mọi instance trong các subnet liên kết với một route table có liên kết với gateway endpoint đều tự động dùng gateway endpoint để truy cập dịch vụ. Instance trong các subnet không liên kết với những route table này dùng public service endpoint, không dùng gateway endpoint.
- Một route table có thể có cả endpoint route tới Amazon S3 và endpoint route tới DynamoDB. Bạn có thể có các endpoint route tới cùng một dịch vụ (Amazon S3 hoặc DynamoDB) trong nhiều route table. Bạn không thể có nhiều endpoint route tới cùng một dịch vụ (Amazon S3 hoặc DynamoDB) trong một route table duy nhất.
- AWS dùng route cụ thể nhất khớp với lưu lượng để quyết định cách định tuyến lưu lượng đó (longest prefix match). Với các route table có endpoint route, điều này nghĩa là:
  - Nếu có một route gửi toàn bộ lưu lượng internet (0.0.0.0/0) tới internet gateway, endpoint route được ưu tiên với lưu lượng đi tới dịch vụ (Amazon S3 hoặc DynamoDB) trong Region hiện tại. Lưu lượng đi tới dịch vụ AWS khác dùng internet gateway.
  - Lưu lượng đi tới dịch vụ (Amazon S3 hoặc DynamoDB) ở Region khác đi tới internet gateway, vì prefix list là riêng cho từng Region.
  - Nếu có một route chỉ định chính xác dải địa chỉ IP của dịch vụ (Amazon S3 hoặc DynamoDB) trong cùng Region, route đó được ưu tiên hơn endpoint route.

**💡 Giải thích thêm**

- **Prefix list** ở đây là danh sách các dải IP của S3 hoặc DynamoDB do AWS duy trì. Nhờ nó, route table không cần liệt kê từng dải IP.
- Quy tắc chọn route: **cụ thể hơn thì thắng**. Prefix list cụ thể hơn `0.0.0.0/0`, nên endpoint thắng internet gateway.

---

<a id="gateway-endpoint-security"></a>

## 3. Bảo mật

**📘 Theo docs AWS**

Khi instance truy cập Amazon S3 hoặc DynamoDB qua gateway endpoint, chúng truy cập dịch vụ bằng public endpoint của dịch vụ. Security group của các instance này phải cho phép lưu lượng đi tới và đi từ dịch vụ. Dưới đây là một quy tắc outbound ví dụ. Nó tham chiếu ID của [prefix list](https://docs.aws.amazon.com/vpc/latest/userguide/working-with-aws-managed-prefix-lists.html) của dịch vụ.

| Destination | Protocol | Port range |
| --- | --- | --- |
| *prefix\_list\_id* | TCP | 443 |

Network ACL của các subnet chứa những instance này cũng phải cho phép lưu lượng đi tới và đi từ dịch vụ. Dưới đây là một quy tắc outbound ví dụ. Bạn không thể tham chiếu prefix list trong quy tắc network ACL, nhưng có thể lấy các dải địa chỉ IP của dịch vụ từ prefix list của nó.

| Destination | Protocol | Port range |
| --- | --- | --- |
| *service\_cidr\_block\_1* | TCP | 443 |
| *service\_cidr\_block\_2* | TCP | 443 |
| *service\_cidr\_block\_3* | TCP | 443 |

---

<a id="gateway-endpoint-ip-address-type"></a>

## 4. IP address type

**📘 Theo docs AWS**

IP address type quyết định prefix list nào được liên kết với route table của bạn.

**Yêu cầu để bật IPv6 cho gateway endpoint**

- IP address type của gateway endpoint phải tương thích với các subnet của gateway endpoint, như mô tả sau:
  - **IPv4** – Thêm IPv4 prefix list của dịch vụ vào route table.
  - **IPv6** – Thêm IPv6 prefix list của dịch vụ vào route table. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
  - **Dualstack** – Thêm IPv4 prefix list của dịch vụ và thêm IPv6 prefix list của dịch vụ vào route table. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.

---

<a id="gateway-endpoint-dns-record-ip-type"></a>

## 5. DNS record IP type

**📘 Theo docs AWS**

Mặc định, gateway endpoint trả về DNS record dựa trên service endpoint mà bạn gọi. Nếu bạn tạo gateway endpoint bằng IPv4 service endpoint, chẳng hạn `s3.us-east-2.amazonaws.com`, Amazon S3 trả về A record cho các client, và mọi subnet trong route table dùng IPv4.

Ngược lại, nếu bạn tạo gateway endpoint bằng dualstack service endpoint, chẳng hạn `s3.dualstack.us-east-2.amazonaws.com`, Amazon S3 trả về cả A và AAAA record cho các client, và các subnet trong route table dùng IPv4 và IPv6.

> **Lưu ý**
>
> Với directory bucket, tức S3 Express One Zone, các gateway endpoint cho data plane lần lượt là `s3express-use2-az1.us-east-2.amazonaws.com` và `s3express-use2-az1.dualstack.us-east-2.amazonaws.com`.

DNS record IP type ảnh hưởng tới cách lưu lượng được định tuyến tới client. Nếu bạn tạo gateway endpoint bằng IPv4 service endpoint rồi gọi dualstack service endpoint, lưu lượng dùng AAAA record sẽ không được định tuyến qua gateway endpoint. Lưu lượng sẽ bị drop hoặc được định tuyến qua một đường tương thích IPv6 nếu có. Nếu dùng DNS record IP type dạng service-defined, hãy đảm bảo dịch vụ của bạn xử lý được các lời gọi khác nhau từ nhiều service endpoint.

Thay vì thiết lập DNS record IP type mặc định là [service-defined](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DnsOptionsSpecification.html), bạn có thể tùy chỉnh DNS record IP type để chọn những record được trả về cho một endpoint cụ thể. Bảng sau cho thấy các DNS record IP type được hỗ trợ và loại record được trả về:

| DNS record IP type | Loại record trả về |
| --- | --- |
| IPv4 | A |
| IPv6 | AAAA |
| Dualstack | A và AAAA |
| service-defined | Record phụ thuộc vào service endpoint |

Để chọn một DNS record IP type, bạn phải dùng IP address type tương thích cho endpoint service. Bảng sau cho thấy các DNS record IP type được hỗ trợ cho từng IP address type của gateway endpoint:

| IP address type | DNS record IP type được hỗ trợ |
| --- | --- |
| IPv4 | IPv4, service-defined\* |
| IPv6 | IPv6, service-defined\* |
| Dualstack | IPv4, IPv6, Dualstack, service-defined\* |

\* Là DNS record IP type mặc định.

> **Lưu ý**
>
> Để dùng DNS record IP type khác service-defined cho gateway endpoint, bạn phải bật (allow) các thuộc tính `enableDnsSupport` và `enableDnsHostnames` trong thiết lập VPC.

Bạn không thể đổi DNS record IP type của gateway endpoint cho DynamoDB. DynamoDB chỉ hỗ trợ DNS record IP type dạng service-defined.

Hành vi của DNS record IP type khác đi với interface endpoint. Để biết thêm thông tin, xem [DNS record IP type for interface endpoints](03-00-privatelink-access-aws-services.md#aws-services-dns-record-ip-type).
