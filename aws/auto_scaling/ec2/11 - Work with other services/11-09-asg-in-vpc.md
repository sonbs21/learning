# Provide network connectivity for your Auto Scaling instances using Amazon VPC

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Provide network connectivity for your Auto Scaling instances using Amazon VPC**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-in-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *VPC*, *subnet*, *public/private subnet*, *internet gateway*, *NAT gateway*, *network interface*, *tenancy*, *Outpost* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Default VPC](#1-default-vpc)
2. [Nondefault VPC](#2-nondefault-vpc)
3. [Lưu ý khi chọn VPC subnet](#3-lưu-ý-khi-chọn-vpc-subnet)
4. [Địa chỉ IP trong VPC](#4-địa-chỉ-ip-trong-vpc)
5. [Network interface trong VPC](#5-network-interface-trong-vpc)
6. [Instance placement tenancy](#6-instance-placement-tenancy)
7. [AWS Outposts](#7-aws-outposts)
8. [Tài liệu thêm để tìm hiểu về VPC](#8-tài-liệu-thêm-để-tìm-hiểu-về-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon Virtual Private Cloud (Amazon VPC) là một service cho phép bạn launch các tài nguyên AWS như Auto Scaling group trong một mạng ảo cô lập về mặt logic do bạn định nghĩa.

Một subnet trong Amazon VPC là một phần nhỏ bên trong một Availability Zone, được xác định bởi một đoạn trong dải địa chỉ IP của VPC. Dùng subnet, bạn có thể nhóm các instance dựa trên nhu cầu bảo mật và vận hành. Một subnet nằm hoàn toàn bên trong Availability Zone nơi nó được tạo. Bạn launch các Auto Scaling instance bên trong các subnet.

Để cho phép giao tiếp giữa internet và các instance trong subnet, bạn phải tạo một internet gateway và attach nó vào VPC. Internet gateway cho phép tài nguyên trong các subnet kết nối internet thông qua network edge của Amazon EC2. Nếu traffic của một subnet được định tuyến tới một internet gateway, subnet đó được gọi là subnet *public*. Nếu traffic của một subnet không được định tuyến tới internet gateway, subnet đó được gọi là subnet *private*. Dùng public subnet cho tài nguyên phải kết nối internet, và private subnet cho tài nguyên không cần kết nối internet. Để biết thêm về việc cấp quyền truy cập internet cho instance trong VPC, xem [Access the internet](https://docs.aws.amazon.com/vpc/latest/userguide/how-it-works.html#what-is-connectivity) trong *Amazon VPC User Guide*.

**💡 Giải thích thêm**

```
VPC (dải IP do bạn định nghĩa, trải trên cả Region)
 ├─ Subnet A  ⊂ AZ-1   ── route tới internet gateway? → có: public / không: private
 └─ Subnet B  ⊂ AZ-2
        └─ Auto Scaling instance được launch vào các subnet này
```

Public hay private **không** phải thuộc tính bạn tick chọn — nó do việc traffic của subnet có được định tuyến tới internet gateway hay không.

---

## 1. Default VPC

**📘 Theo docs AWS**

Nếu bạn tạo AWS account sau ngày 4 tháng 12 năm 2013, hoặc bạn đang tạo Auto Scaling group trong một AWS Region mới, AWS sẽ tạo sẵn một default VPC cho bạn. Default VPC có một default subnet ở mỗi Availability Zone. Nếu bạn có default VPC, Auto Scaling group của bạn mặc định được tạo trong default VPC.

Bạn có thể xem các VPC của mình trên trang [Your VPCs](https://console.aws.amazon.com/vpc/home?/#vpcs) của Amazon VPC console.

Để biết thêm về default VPC, xem [Default VPCs](https://docs.aws.amazon.com/vpc/latest/userguide/default-vpc.html) trong *Amazon VPC User Guide*.

---

## 2. Nondefault VPC

**📘 Theo docs AWS**

Bạn có thể tạo thêm VPC bằng cách vào trang [VPC Dashboard](https://console.aws.amazon.com/vpc/home?/#vpcs) trong AWS Management Console và chọn **Create VPC**.

Để biết thêm, xem *[Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/)*.

> **Note**
> Một VPC trải trên tất cả Availability Zone trong AWS Region của nó. Khi thêm subnet vào VPC, hãy chọn nhiều Availability Zone để đảm bảo các ứng dụng chạy trong các subnet đó có tính sẵn sàng cao. Một Availability Zone là một hoặc nhiều data center riêng biệt có nguồn điện, mạng và kết nối dự phòng trong một AWS Region. Availability Zone giúp bạn làm cho ứng dụng production có tính sẵn sàng cao, chịu lỗi tốt và mở rộng được.

**💡 Giải thích thêm**

| | Default VPC | Nondefault VPC |
|---|---|---|
| Ai tạo | AWS tạo sẵn (account sau 04/12/2013 hoặc Region mới) | Bạn tạo (**Create VPC**) |
| Subnet | Mỗi AZ có sẵn một default subnet (mặc định là public — xem mục 3) | Bạn tự thêm; nên trải trên nhiều AZ |
| Auto Scaling group | Mặc định được tạo vào đây | Phải chọn VPC/subnet |

---

## 3. Lưu ý khi chọn VPC subnet

**📘 Theo docs AWS**

Lưu ý những điểm sau khi chọn VPC subnet cho Auto Scaling group:

- Nếu bạn attach một Elastic Load Balancing load balancer vào Auto Scaling group, các instance có thể được launch vào public hoặc private subnet. Tuy nhiên, load balancer phải được tạo trong public subnet để hỗ trợ phân giải DNS.
- Nếu bạn truy cập Auto Scaling instance trực tiếp qua SSH, các instance chỉ có thể được launch vào public subnet.
- Nếu bạn truy cập các Auto Scaling instance không mở ingress bằng AWS Systems Manager Session Manager, các instance có thể được launch vào public hoặc private subnet.
- Nếu bạn dùng private subnet, bạn có thể cho phép Auto Scaling instance truy cập internet bằng một public NAT gateway.
- Mặc định, các default subnet trong default VPC là public subnet.

**💡 Giải thích thêm**

| Cách dùng | Instance ở subnet nào |
|---|---|
| Sau load balancer | Public hoặc private (load balancer phải ở public) |
| SSH trực tiếp | Chỉ public |
| Session Manager (không mở ingress) | Public hoặc private |
| Private nhưng cần ra internet | Private + public NAT gateway |

---

## 4. Địa chỉ IP trong VPC

**📘 Theo docs AWS**

Khi bạn launch Auto Scaling instance trong một VPC, các instance tự động được gán một địa chỉ IP private từ dải CIDR của subnet nơi instance được launch. Điều này cho phép các instance giao tiếp với những instance khác trong VPC.

Bạn có thể cấu hình launch template hoặc launch configuration để gán địa chỉ IPv4 public cho instance. Gán địa chỉ IP public cho instance cho phép chúng giao tiếp với internet hoặc các AWS service khác.

Khi bạn launch instance vào một subnet được cấu hình tự động gán địa chỉ IPv6, chúng nhận cả địa chỉ IPv4 và IPv6. Ngược lại, chúng chỉ nhận địa chỉ IPv4. Để biết thêm, xem [IPv6 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#ipv6-addressing) trong *Amazon EC2 User Guide*.

Để biết cách chỉ định dải CIDR cho VPC hoặc subnet, xem [Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/).

Amazon EC2 Auto Scaling có thể tự động gán thêm địa chỉ IP private khi launch instance nếu bạn dùng launch template chỉ định thêm network interface. Mỗi network interface được gán một địa chỉ IP private duy nhất từ dải CIDR của subnet nơi instance được launch. Trong trường hợp này, hệ thống không còn tự động gán được địa chỉ IPv4 public cho primary network interface nữa. Bạn sẽ không thể kết nối tới instance qua địa chỉ IPv4 public trừ khi bạn associate các Elastic IP address có sẵn vào Auto Scaling instance.

**💡 Giải thích thêm**

| Loại địa chỉ | Khi nào có |
|---|---|
| IPv4 private | Luôn có, lấy từ CIDR của subnet |
| IPv4 public | Khi launch template/launch configuration cấu hình gán — **nhưng mất** nếu launch template có thêm network interface (khi đó phải dùng Elastic IP) |
| IPv6 | Khi subnet được cấu hình tự động gán IPv6 |

---

## 5. Network interface trong VPC

**📘 Theo docs AWS**

Mỗi instance trong VPC có một network interface mặc định (primary network interface). Bạn không thể detach primary network interface khỏi instance. Bạn có thể tạo và attach thêm network interface vào bất kỳ instance nào trong VPC. Số network interface có thể attach phụ thuộc vào instance type.

Khi launch instance bằng launch template, bạn có thể chỉ định thêm network interface. Tuy nhiên, launch một Auto Scaling instance với nhiều network interface sẽ tự động tạo mỗi interface trong cùng subnet với instance. Lý do là Amazon EC2 Auto Scaling bỏ qua các subnet được định nghĩa trong launch template và dùng những gì được chỉ định trong Auto Scaling group. Để biết thêm, xem [Creating a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

Nếu bạn tạo hoặc attach hai network interface trở lên từ cùng một subnet vào một instance, bạn có thể gặp sự cố mạng như asymmetric routing (định tuyến bất đối xứng), đặc biệt trên các instance dùng một biến thể không phải Amazon Linux. Nếu bạn cần kiểu cấu hình này, bạn phải cấu hình secondary network interface bên trong OS. Để xem ví dụ, xem [How can I make my secondary network interface work in my Ubuntu EC2 instance?](https://repost.aws/knowledge-center/ec2-ubuntu-secondary-network-interface) trong AWS Knowledge Center.

**💡 Giải thích thêm**

- Subnet ghi trong launch template bị **bỏ qua** — subnet do Auto Scaling group quyết định, và mọi network interface thêm vào đều nằm cùng subnet với instance.
- Hệ quả: nhiều interface cùng subnet → có thể bị asymmetric routing → cần tự cấu hình interface phụ trong OS.

---

## 6. Instance placement tenancy

**📘 Theo docs AWS**

Mặc định, mọi instance trong VPC chạy dưới dạng shared tenancy instance. Amazon EC2 Auto Scaling cũng hỗ trợ Dedicated Instance và Dedicated Host. Để biết thêm, xem [Create a launch template using advanced settings](../05%20-%20Launch%20templates/05-02-00-advanced-settings-for-launch-template.md).

---

## 7. AWS Outposts

**📘 Theo docs AWS**

AWS Outposts mở rộng một Amazon VPC từ một AWS Region tới một Outpost với các thành phần VPC truy cập được trong Region, bao gồm internet gateway, virtual private gateway, Amazon VPC Transit Gateway và VPC endpoint. Một Outpost được gắn (homed) với một Availability Zone trong Region và là phần mở rộng của Availability Zone đó mà bạn có thể dùng để tăng khả năng phục hồi.

Để biết thêm, xem [AWS Outposts User Guide](https://docs.aws.amazon.com/outposts/latest/userguide/).

Để xem ví dụ cách triển khai một Auto Scaling group phục vụ traffic từ một Application Load Balancer bên trong một Outpost, xem bài blog [Configuring an Application Load Balancer on AWS Outposts](https://aws.amazon.com/blogs/networking-and-content-delivery/configuring-an-application-load-balancer-on-aws-outposts/).

---

## 8. Tài liệu thêm để tìm hiểu về VPC

**📘 Theo docs AWS**

Dùng các chủ đề sau để tìm hiểu thêm về VPC và subnet.

- Private subnet trong VPC
  - [Example: VPC with servers in private subnets and NAT](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-private-subnets-nat.html)
  - [NAT gateways](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-nat-gateway.html)
- Public subnet trong VPC
  - [Example: VPC for a test environment](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-dev-test.html)
  - [Example: VPC for web and database servers](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-example-web-database-servers.html)
- Subnet cho Application Load Balancer
  - [Subnets for your load balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/application-load-balancers.html#subnets-load-balancer)
- Thông tin chung về VPC
  - [Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/)
  - [Connect VPCs using VPC peering](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-peering.html)
  - [Elastic network interfaces](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html)
  - [Use VPC endpoints for private connectivity](../12%20-%20Security/12-06-ec2-auto-scaling-vpc-endpoints.md)
