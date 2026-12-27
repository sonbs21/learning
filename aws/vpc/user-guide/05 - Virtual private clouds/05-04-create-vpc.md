# Create a VPC

> Nguồn: **Amazon VPC User Guide — Create a VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo VPC cùng các tài nguyên VPC khác](#1-tạo-vpc-cùng-các-tài-nguyên-vpc-khác)
2. [Chỉ tạo VPC](#2-chỉ-tạo-vpc)
3. [Tạo VPC bằng AWS CLI](#3-tạo-vpc-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng các quy trình sau để tạo virtual private cloud (VPC). VPC phải có thêm các tài nguyên như subnet, route table và gateway thì bạn mới tạo được tài nguyên AWS trong VPC.

Để biết cách sửa VPC, xem [Add or remove a CIDR block from your VPC](05-06-add-ipv4-cidr.md).

---

<a id="create-vpc-and-other-resources"></a>

## 1. Tạo VPC cùng các tài nguyên VPC khác

**📘 Theo docs AWS**

Dùng quy trình sau để tạo VPC cùng các tài nguyên VPC bổ sung cần thiết để chạy ứng dụng, chẳng hạn subnet, route table, internet gateway và NAT gateway. Để xem các cấu hình VPC ví dụ, xem [VPC examples](../11%20-%20Examples/11-00-vpc-examples-intro.md).

**Tạo VPC, subnet và các tài nguyên VPC khác bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trên VPC dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. Giữ **Name tag auto-generation** được chọn để tạo Name tag cho các tài nguyên VPC, hoặc bỏ chọn để tự đặt Name tag.
1. Với **IPv4 CIDR block**, nhập dải địa chỉ IPv4 cho VPC. VPC phải có một dải địa chỉ IPv4.
1. (Tùy chọn) Để hỗ trợ IPv6 traffic, chọn **IPv6 CIDR block**, **Amazon-provided IPv6 CIDR block**.
1. Chọn một tùy chọn **Tenancy**. Tùy chọn này quyết định các EC2 instance bạn khởi chạy vào VPC sẽ chạy trên phần cứng dùng chung với các tài khoản AWS khác hay trên phần cứng dành riêng cho bạn. Nếu bạn chọn tenancy của VPC là `Default`, các EC2 instance khởi chạy vào VPC này sẽ dùng thuộc tính tenancy chỉ định lúc khởi chạy instance. Để biết thêm thông tin, xem [Launch an instance using defined parameters](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html) trong *Amazon EC2 User Guide*. Nếu bạn chọn tenancy của VPC là `Dedicated`, các instance sẽ luôn chạy dưới dạng [Dedicated Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html) trên phần cứng dành riêng cho bạn. Nếu bạn dùng AWS Outposts, Outpost của bạn cần kết nối riêng tư; bạn phải dùng tenancy `Default`.
1. Với **Number of Availability Zones (AZs)**, AWS khuyến nghị cấp phát subnet trong ít nhất hai Availability Zone cho môi trường production. Để tự chọn AZ cho subnet, mở rộng **Customize AZs**. Nếu không, để AWS chọn giúp bạn.
1. Để cấu hình subnet, chọn giá trị cho **Number of public subnets** và **Number of private subnets**. Để tự chọn dải địa chỉ IP cho subnet, mở rộng **Customize subnets CIDR blocks**. Nếu không, để AWS chọn giúp bạn.
1. (Tùy chọn) Nếu tài nguyên trong private subnet cần truy cập internet công cộng qua IPv4, với **NAT gateways**, chọn số AZ sẽ tạo NAT gateway. Trong production, AWS khuyến nghị triển khai một NAT gateway trong mỗi AZ có tài nguyên cần truy cập internet công cộng. Lưu ý rằng NAT gateway có tính phí. Để biết thêm thông tin, xem [Pricing for NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-09-nat-gateway-pricing.md).
1. (Tùy chọn) Nếu tài nguyên trong private subnet cần truy cập internet công cộng qua IPv6, với **Egress only internet gateway**, chọn **Yes**.
1. (Tùy chọn) Nếu cần truy cập Amazon S3 trực tiếp từ VPC, chọn **VPC endpoints**, **S3 Gateway**. Việc này tạo một gateway VPC endpoint cho Amazon S3. Để biết thêm thông tin, xem [Gateway endpoints](https://docs.aws.amazon.com/vpc/latest/privatelink/gateway-endpoints.html) trong *AWS PrivateLink Guide*.
1. (Tùy chọn) Với **DNS options**, cả hai tùy chọn phân giải tên miền đều được bật theo mặc định. Nếu mặc định không đáp ứng nhu cầu, bạn có thể tắt các tùy chọn này.
1. (Tùy chọn) Để thêm tag cho VPC, mở rộng **Additional tags**, chọn **Add new tag**, rồi nhập tag key và tag value.
1. Ở khung **Preview**, bạn có thể xem trực quan quan hệ giữa các tài nguyên VPC đã cấu hình. Đường liền nét thể hiện quan hệ giữa các tài nguyên. Đường chấm thể hiện network traffic tới NAT gateway, internet gateway và gateway endpoint. Sau khi tạo VPC, bạn có thể xem các tài nguyên trong VPC theo dạng này bất cứ lúc nào bằng tab **Resource map**. Để biết thêm thông tin, xem [Visualize the resources in your VPC](05-05-view-vpc-resource-map.md).
1. Khi cấu hình VPC xong, chọn **Create VPC**.

---

<a id="create-vpc-only"></a>

## 2. Chỉ tạo VPC

**📘 Theo docs AWS**

Dùng quy trình sau để tạo VPC không kèm tài nguyên VPC bổ sung nào bằng Amazon VPC console.

**Tạo VPC không kèm tài nguyên VPC bổ sung bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trên VPC dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC only**.
1. (Tùy chọn) Với **Name tag**, nhập tên cho VPC. Việc này tạo một tag có key là `Name` và value là giá trị bạn chỉ định.
1. Với **IPv4 CIDR block**, làm một trong các việc sau:
   - Chọn **IPv4 CIDR manual input** và nhập dải địa chỉ IPv4 cho VPC.
   - Chọn **IPAM-allocated IPv4 CIDR block**, chọn IPv4 address pool của Amazon VPC IP Address Manager (IPAM) và một netmask. Kích thước CIDR block bị giới hạn bởi các quy tắc cấp phát trên IPAM pool. IPAM là một tính năng của VPC giúp bạn dễ dàng lập kế hoạch, theo dõi và giám sát địa chỉ IP cho các workload AWS. Để biết thêm thông tin, xem [Amazon VPC IPAM User Guide](https://docs.aws.amazon.com/vpc/latest/ipam/what-it-is-ipam.html).

     Nếu bạn đang dùng IPAM để quản lý địa chỉ IP, AWS khuyến nghị chọn tùy chọn này. Nếu không, CIDR block bạn chỉ định cho VPC có thể chồng lấn với một cấp phát CIDR của IPAM.
1. (Tùy chọn) Để tạo VPC dual stack, chỉ định dải địa chỉ IPv6 cho VPC. Với **IPv6 CIDR block**, làm một trong các việc sau:
   - Chọn **IPAM-allocated IPv6 CIDR block** nếu bạn đang dùng Amazon VPC IP Address Manager và muốn cấp phát một IPv6 CIDR từ IPAM pool. Nếu dùng IPv6 CIDR block do IPAM cấp phát để cấp IPv6 CIDR cho các VPC, bạn có lợi ích là các IPv6 CIDR liền kề khi tạo VPC. CIDR cấp phát liền kề là các CIDR được cấp phát tuần tự. Chúng giúp đơn giản hóa các quy tắc bảo mật và mạng; các IPv6 CIDR có thể gộp vào một entry duy nhất trong các cấu trúc mạng và bảo mật như access control list, route table, security group và firewall.

     Bạn có hai tùy chọn để cấp phát dải địa chỉ IP cho VPC ở mục **CIDR block**:
     - **Netmask length**: Chọn tùy chọn này để chọn độ dài netmask cho CIDR. Làm một trong các việc sau:
       - Nếu IPAM pool có độ dài netmask mặc định, bạn có thể chọn **Default to IPAM netmask length** để dùng độ dài netmask mặc định mà quản trị viên IPAM đã đặt cho pool. Để biết thêm về quy tắc cấp phát độ dài netmask mặc định (tùy chọn), xem [Create a Regional IPv6 pool](https://docs.aws.amazon.com/vpc/latest/ipam/create-ipv6-reg-pool.html) trong *Amazon VPC IPAM User Guide*.
       - Nếu IPAM pool không có độ dài netmask mặc định, chọn một độ dài netmask cụ thể hơn độ dài netmask của CIDR trong IPAM pool. Ví dụ, nếu CIDR của IPAM pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
     - **Select a CIDR**: Chọn tùy chọn này để tự nhập một địa chỉ IPv6. Bạn chỉ có thể chọn độ dài netmask cụ thể hơn độ dài netmask của CIDR trong IPAM pool. Ví dụ, nếu CIDR của IPAM pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
   - Chọn **Amazon-provided IPv6 CIDR block** để yêu cầu một IPv6 CIDR block từ pool địa chỉ IPv6 của Amazon. Với **Network Border Group**, chọn group mà từ đó AWS quảng bá địa chỉ IP. Amazon cung cấp IPv6 CIDR block kích thước cố định **/56**.
   - Chọn **IPv6 CIDR owned by me** để cấp phát một IPv6 CIDR mà bạn đã mang lên AWS. Để biết thêm về việc mang dải địa chỉ IP của mình lên AWS, xem [Bring your own IP addresses (BYOIP)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html) trong *Amazon EC2 User Guide*. Bạn có thể cấp phát dải địa chỉ IP cho VPC bằng các tùy chọn sau ở **CIDR block**:
     - **No preference**: Chọn tùy chọn này để dùng độ dài netmask **/56**.
     - **Select a CIDR**: Chọn tùy chọn này để tự nhập một địa chỉ IPv6 và chọn độ dài netmask cụ thể hơn kích thước của BYOIP CIDR. Ví dụ, nếu CIDR của BYOIP pool là /50, bạn có thể chọn độ dài netmask từ **/52** đến **/60** cho VPC. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/60** theo bước nhảy /4.
1. (Tùy chọn) Chọn một tùy chọn **Tenancy**. Tùy chọn này quyết định các EC2 instance bạn khởi chạy vào VPC sẽ chạy trên phần cứng dùng chung với các tài khoản AWS khác hay trên phần cứng dành riêng cho bạn. Nếu bạn chọn tenancy của VPC là `Default`, các EC2 instance khởi chạy vào VPC này sẽ dùng thuộc tính tenancy chỉ định lúc khởi chạy instance. Để biết thêm thông tin, xem [Launch an instance using defined parameters](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-instance-wizard.html) trong *Amazon EC2 User Guide*. Nếu bạn chọn tenancy của VPC là `Dedicated`, các instance sẽ luôn chạy dưới dạng [Dedicated Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html) trên phần cứng dành riêng cho bạn. Nếu bạn dùng AWS Outposts, Outpost của bạn cần kết nối riêng tư; bạn phải dùng tenancy `Default`.
1. (Tùy chọn) Để thêm tag cho VPC, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create VPC**.
1. Sau khi tạo VPC, bạn có thể thêm subnet. Để biết thêm thông tin, xem [Create a subnet](../06%20-%20Subnets/06-01-create-subnets.md).

---

<a id="create-vpc-cli"></a>

## 3. Tạo VPC bằng AWS CLI

**📘 Theo docs AWS**

Quy trình sau gồm các lệnh AWS CLI ví dụ để tạo VPC cùng các tài nguyên VPC bổ sung cần thiết để chạy ứng dụng. Nếu chạy tất cả lệnh trong quy trình này, bạn sẽ tạo ra một VPC, một public subnet, một private subnet, một route table cho mỗi subnet, một internet gateway, một egress-only internet gateway và một public NAT gateway. Nếu không cần tất cả các tài nguyên này, bạn có thể chỉ dùng những lệnh ví dụ mình cần.

**Điều kiện tiên quyết**

Trước khi bắt đầu, hãy cài đặt và cấu hình AWS CLI. Khi cấu hình AWS CLI, bạn được yêu cầu nhập AWS credentials. Các ví dụ trong quy trình này giả định bạn cũng đã cấu hình Region mặc định. Nếu chưa, thêm tùy chọn `--region` vào mỗi lệnh. Để biết thêm thông tin, xem [Installing or updating the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) và [Configuring the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/cli-chap-configure.html).

**Gắn tag**

Bạn có thể thêm tag cho một tài nguyên sau khi tạo bằng lệnh [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html). Hoặc, bạn có thể thêm tùy chọn `--tag-specification` vào lệnh tạo tài nguyên như sau.

```
--tag-specifications ResourceType=vpc,Tags=[{Key=Name,Value=my-project}]
```

**Tạo VPC cùng các tài nguyên VPC bằng AWS CLI**

1. Dùng lệnh [create-vpc](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc.html) sau để tạo VPC với IPv4 CIDR block được chỉ định.

   ```
   aws ec2 create-vpc --cidr-block 10.0.0.0/24 --query Vpc.VpcId --output text
   ```

   Hoặc, để tạo VPC dual stack, thêm tùy chọn `--amazon-provided-ipv6-cidr-block` để có thêm một IPv6 CIDR block do Amazon cung cấp, như trong ví dụ sau.

   ```
   aws ec2 create-vpc --cidr-block 10.0.0.0/24 --amazon-provided-ipv6-cidr-block --query Vpc.VpcId --output text
   ```

   Các lệnh này trả về ID của VPC mới. Sau đây là một ví dụ.

   ```
   vpc-1a2b3c4d5e6f1a2b3
   ```

1. [VPC dual stack] Lấy IPv6 CIDR block liên kết với VPC bằng lệnh [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpcs.html) sau.

   ```
   aws ec2 describe-vpcs --vpc-id vpc-1a2b3c4d5e6f1a2b3 --query Vpcs[].Ipv6CidrBlockAssociationSet[].Ipv6CidrBlock --output text
   ```

   Sau đây là output ví dụ.

   ```
   2600:1f13:cfe:3600::/56
   ```

1. Tạo một hoặc nhiều subnet, tùy use case của bạn. Trong production, AWS khuyến nghị khởi chạy tài nguyên trong ít nhất hai Availability Zone. Dùng một trong các lệnh sau để tạo từng subnet.
   - **Subnet IPv4-only** – Để tạo subnet với một IPv4 CIDR block cụ thể, dùng lệnh [create-subnet](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-subnet.html) sau.

     ```
     aws ec2 create-subnet --vpc-id vpc-1a2b3c4d5e6f1a2b3 --cidr-block 10.0.1.0/20 --availability-zone us-east-2a --query Subnet.SubnetId --output text
     ```

   - **Subnet dual stack** – Nếu đã tạo VPC dual stack, bạn có thể dùng tùy chọn `--ipv6-cidr-block` để tạo subnet dual stack, như trong lệnh sau.

     ```
     aws ec2 create-subnet --vpc-id vpc-1a2b3c4d5e6f1a2b3 --cidr-block 10.0.1.0/20 --ipv6-cidr-block 2600:1f13:cfe:3600::/64 --availability-zone us-east-2a --query Subnet.SubnetId --output text
     ```

   - **Subnet IPv6-only** – Nếu đã tạo VPC dual stack, bạn có thể dùng tùy chọn `--ipv6-native` để tạo subnet IPv6-only, như trong lệnh sau.

     ```
     aws ec2 create-subnet --vpc-id vpc-1a2b3c4d5e6f1a2b3 --ipv6-native --ipv6-cidr-block 2600:1f13:cfe:3600::/64 --availability-zone us-east-2a --query Subnet.SubnetId --output text
     ```

   Các lệnh này trả về ID của subnet mới. Sau đây là một ví dụ.

   ```
   subnet-1a2b3c4d5e6f1a2b3
   ```

1. Nếu cần public subnet cho web server hoặc cho NAT gateway, làm như sau:
   1. Tạo internet gateway bằng lệnh [create-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-internet-gateway.html) sau. Lệnh trả về ID của internet gateway mới.

      ```
      aws ec2 create-internet-gateway --query InternetGateway.InternetGatewayId --output text
      ```

   1. Gắn internet gateway vào VPC bằng lệnh [attach-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/attach-internet-gateway.html) sau. Dùng ID internet gateway trả về từ bước trước.

      ```
      aws ec2 attach-internet-gateway --vpc-id vpc-1a2b3c4d5e6f1a2b3 --internet-gateway-id igw-id
      ```

   1. Tạo route table tùy chỉnh cho public subnet bằng lệnh [create-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route-table.html) sau. Lệnh trả về ID của route table mới.

      ```
      aws ec2 create-route-table --vpc-id vpc-1a2b3c4d5e6f1a2b3 --query RouteTable.RouteTableId --output text
      ```

   1. Tạo một route trong route table gửi toàn bộ IPv4 traffic tới internet gateway bằng lệnh [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) sau. Dùng ID của route table dành cho public subnet.

      ```
      aws ec2 create-route --route-table-id rtb-id-public --destination-cidr-block 0.0.0.0/0 --gateway-id igw-id
      ```

   1. Liên kết route table với public subnet bằng lệnh [associate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-route-table.html) sau. Dùng ID của route table dành cho public subnet và ID của public subnet.

      ```
      aws ec2 associate-route-table --route-table-id rtb-id-public --subnet-id subnet-id-public-subnet
      ```

1. [IPv6] Bạn có thể thêm egress-only internet gateway để các instance trong private subnet truy cập được internet qua IPv6 (ví dụ để lấy bản cập nhật phần mềm), nhưng các host trên internet không truy cập được instance của bạn.
   1. Tạo egress-only internet gateway bằng lệnh [create-egress-only-internet-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-egress-only-internet-gateway.html) sau. Lệnh trả về ID của internet gateway mới.

      ```
      aws ec2 create-egress-only-internet-gateway --vpc-id vpc-1a2b3c4d5e6f1a2b3 --query EgressOnlyInternetGateway.EgressOnlyInternetGatewayId --output text
      ```

   1. Tạo route table tùy chỉnh cho private subnet bằng lệnh [create-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route-table.html) sau. Lệnh trả về ID của route table mới.

      ```
      aws ec2 create-route-table --vpc-id vpc-1a2b3c4d5e6f1a2b3 --query RouteTable.RouteTableId --output text
      ```

   1. Tạo một route trong route table của private subnet gửi toàn bộ IPv6 traffic tới egress-only internet gateway bằng lệnh [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) sau. Dùng ID của route table trả về ở bước trước.

      ```
      aws ec2 create-route --route-table-id rtb-id-private --destination-cidr-block ::/0 --egress-only-internet-gateway eigw-id
      ```

   1. Liên kết route table với private subnet bằng lệnh [associate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-route-table.html) sau.

      ```
      aws ec2 associate-route-table --route-table-id rtb-id-private --subnet-id subnet-id-private-subnet
      ```

1. Nếu cần NAT gateway cho các tài nguyên trong private subnet, làm như sau:
   1. Tạo một địa chỉ Elastic IP cho NAT gateway bằng lệnh [allocate-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/allocate-address.html) sau.

      ```
      aws ec2 allocate-address --domain vpc --query AllocationId --output text
      ```

   1. Tạo NAT gateway trong public subnet bằng lệnh [create-nat-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-nat-gateway.html) sau. Dùng allocation ID trả về từ bước trước.

      ```
      aws ec2 create-nat-gateway --subnet-id subnet-id-public-subnet --allocation-id eipalloc-id
      ```

   1. (Tùy chọn) Nếu đã tạo route table cho private subnet ở bước 5, bỏ qua bước này. Nếu chưa, dùng lệnh [create-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route-table.html) sau để tạo route table cho private subnet. Lệnh trả về ID của route table mới.

      ```
      aws ec2 create-route-table --vpc-id vpc-1a2b3c4d5e6f1a2b3 --query RouteTable.RouteTableId --output text
      ```

   1. Tạo một route trong route table của private subnet gửi toàn bộ IPv4 traffic tới NAT gateway bằng lệnh [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) sau. Dùng ID của route table dành cho private subnet, đã tạo ở bước này hoặc ở bước 5.

      ```
      aws ec2 create-route --route-table-id rtb-id-private --destination-cidr-block 0.0.0.0/0 --gateway-id nat-id
      ```

   1. (Tùy chọn) Nếu đã liên kết route table với private subnet ở bước 5, bỏ qua bước này. Nếu chưa, dùng lệnh [associate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-route-table.html) sau để liên kết route table với private subnet. Dùng ID của route table dành cho private subnet, đã tạo ở bước này hoặc ở bước 5.

      ```
      aws ec2 associate-route-table --route-table-id rtb-id-private --subnet-id subnet-id-private-subnet
      ```

**💡 Giải thích thêm**

- **NAT gateway nằm trong public subnet**, nhưng phục vụ private subnet: private subnet có route `0.0.0.0/0` → NAT gateway, còn NAT gateway ra internet nhờ route `0.0.0.0/0` → internet gateway của public subnet.
- Thứ tự tổng quát của các lệnh: VPC → subnet → gateway → route table → route → liên kết route table với subnet.
