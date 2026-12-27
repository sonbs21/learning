# What is AWS PrivateLink?

> Nguồn: **AWS PrivateLink Guide — What is AWS PrivateLink?**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trường hợp sử dụng](#1-các-trường-hợp-sử-dụng)
2. [Làm việc với VPC endpoint](#2-làm-việc-với-vpc-endpoint)
3. [Giá](#3-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS PrivateLink là một công nghệ có tính sẵn sàng cao và mở rộng được, bạn có thể dùng để kết nối private VPC của mình tới các dịch vụ và tài nguyên như thể chúng nằm ngay trong VPC của bạn. Bạn không cần dùng internet gateway, NAT device, địa chỉ public IP, Direct Connect connection hoặc AWS Site-to-Site VPN connection để cho phép giao tiếp với dịch vụ hoặc tài nguyên từ các private subnet. Do đó, bạn kiểm soát được những API endpoint, site, dịch vụ và tài nguyên cụ thể nào truy cập được từ VPC của mình.

**💡 Giải thích thêm**

- Vấn đề PrivateLink giải quyết: máy trong **private subnet** cần gọi một dịch vụ nằm **ngoài** VPC. Thay vì mở đường ra internet, bạn tạo một kết nối private dẫn tới đúng dịch vụ hoặc tài nguyên đó.
- Vì bạn chọn từng đích để kết nối, VPC chỉ tới được những đích đó. Đây là ý "kiểm soát" ở câu cuối.

---

<a id="use-cases"></a>

## 1. Các trường hợp sử dụng

**📘 Theo docs AWS**

Bạn có thể tạo các VPC endpoint dựa trên AWS PrivateLink để truy cập dịch vụ, tài nguyên và network segment qua ranh giới VPC và ranh giới tài khoản. Bạn có thể tạo VPC endpoint service của riêng mình và cung cấp nó cho các khách hàng AWS khác. Để biết thêm thông tin, xem [AWS PrivateLink concepts](01-01-concepts.md).

Trong sơ đồ sau, VPC bên trái có nhiều Amazon EC2 instance trong một private subnet và năm VPC endpoint: ba interface VPC endpoint, một resource VPC endpoint và một service-network VPC endpoint. Interface VPC endpoint thứ nhất kết nối tới một dịch vụ AWS. Interface VPC endpoint thứ hai kết nối tới một dịch vụ do một tài khoản AWS khác host (một VPC endpoint service). Interface VPC endpoint thứ ba kết nối tới một dịch vụ của đối tác trên AWS Marketplace. Resource VPC endpoint kết nối tới một database. Service network VPC endpoint kết nối tới một service network.

![Kết nối tới một dịch vụ AWS, một endpoint service trong tài khoản AWS khác, một dịch vụ của đối tác, một tài nguyên VPC, hoặc một VPC Lattice service network.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/use-cases.png)

**Tìm hiểu thêm**

- [Concepts](01-01-concepts.md)
- [Access AWS services](../03%20-%20Access%20AWS%20services/03-00-privatelink-access-aws-services.md)
- [Access SaaS products](../04%20-%20Access%20SaaS%20products/04-00-privatelink-access-saas.md)
- [Access virtual appliances](../06%20-%20Access%20virtual%20appliances/06-00-vpce-gateway-load-balancer.md)
- [Share your services](../05%20-%20Share%20your%20services/05-00-privatelink-share-your-services.md)

**💡 Giải thích thêm**

Năm endpoint trong sơ đồ, tóm lại theo loại và đích:

| Loại VPC endpoint | Kết nối tới |
| --- | --- |
| Interface (thứ nhất) | Dịch vụ AWS |
| Interface (thứ hai) | Dịch vụ do tài khoản AWS khác host (VPC endpoint service) |
| Interface (thứ ba) | Dịch vụ của đối tác trên AWS Marketplace |
| Resource | Database |
| Service network | Service network |

Hai tên dễ nhầm:

- **VPC endpoint**: nằm ở phía **người dùng** dịch vụ, là thứ bạn tạo trong VPC của mình để đi tới dịch vụ.
- **VPC endpoint service**: nằm ở phía **người cung cấp**, là dịch vụ được đưa ra để các khách hàng AWS khác kết nối tới.

---

<a id="working-with-privatelink"></a>

## 2. Làm việc với VPC endpoint

**📘 Theo docs AWS**

Bạn có thể tạo, truy cập và quản lý VPC endpoint bằng bất kỳ cách nào sau đây:

- **AWS Management Console** — Cung cấp giao diện web bạn có thể dùng để truy cập các tài nguyên AWS PrivateLink. Mở Amazon VPC console rồi chọn **Endpoints** hoặc **Endpoint services**.
- **AWS Command Line Interface (AWS CLI)** — Cung cấp các lệnh cho nhiều dịch vụ AWS, gồm cả AWS PrivateLink. Để biết thêm về các lệnh cho AWS PrivateLink, xem [ec2](https://docs.aws.amazon.com/cli/latest/reference/ec2/index.html) trong *AWS CLI Command Reference*.
- **CloudFormation** — Tạo các template mô tả tài nguyên AWS của bạn. Bạn dùng template để tạo và quản lý các tài nguyên này như một đơn vị duy nhất. Để biết thêm thông tin, xem các tài nguyên AWS PrivateLink sau:
  - [AWS::EC2::VPCEndpoint](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpcendpoint.html)
  - [AWS::EC2::VPCEndpointConnectionNotification](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpcendpointconnectionnotification.html)
  - [AWS::EC2::VPCEndpointService](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpcendpointservice.html)
  - [AWS::EC2::VPCEndpointServicePermissions](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpcendpointservicepermissions.html)
  - [AWS::ElasticLoadBalancingV2::LoadBalancer](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-elasticloadbalancingv2-loadbalancer.html)
- **AWS SDKs** — Cung cấp API theo từng ngôn ngữ lập trình. Các SDK lo giúp bạn nhiều chi tiết kết nối, chẳng hạn tính chữ ký, xử lý việc thử lại request và xử lý lỗi. Để biết thêm thông tin, xem [Tools to Build on AWS](https://aws.amazon.com/developer/tools/).
- **Query API** — Cung cấp các API action cấp thấp mà bạn gọi bằng HTTPS request. Dùng Query API là cách trực tiếp nhất để truy cập Amazon VPC. Tuy nhiên, cách này đòi hỏi ứng dụng của bạn tự xử lý các chi tiết cấp thấp như tạo hash để ký request và xử lý lỗi. Để biết thêm thông tin, xem [AWS PrivateLink actions](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/operation-list-privatelink.html) trong *Amazon EC2 API Reference*.

**💡 Giải thích thêm**

- PrivateLink không có console hay nhóm lệnh riêng: trên web nó nằm trong **Amazon VPC console**, còn trong AWS CLI nó nằm trong nhóm lệnh **`ec2`**.

---

<a id="pricing"></a>

## 3. Giá

**📘 Theo docs AWS**

Để biết thông tin về giá của VPC endpoint, xem [AWS PrivateLink Pricing](https://aws.amazon.com/privatelink/pricing/).
