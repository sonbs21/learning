# Create a VPC with private subnets and NAT gateways using AWS CLI

> Nguồn: **Amazon VPC User Guide — Create a VPC with private subnets and NAT gateways using AWS CLI**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-a-vpc-with-private-subnets-and-nat-gateways-using-aws-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Tạo VPC và subnet](#2-tạo-vpc-và-subnet)
3. [Tạo và cấu hình kết nối internet](#3-tạo-và-cấu-hình-kết-nối-internet)
4. [Tạo NAT gateway](#4-tạo-nat-gateway)
5. [Tạo VPC endpoint cho Amazon S3](#5-tạo-vpc-endpoint-cho-amazon-s3)
6. [Cấu hình security group](#6-cấu-hình-security-group)
7. [Tạo launch template cho EC2 instance](#7-tạo-launch-template-cho-ec2-instance)
8. [Tạo load balancer và target group](#8-tạo-load-balancer-và-target-group)
9. [Tạo Auto Scaling group](#9-tạo-auto-scaling-group)
10. [Kiểm thử cấu hình](#10-kiểm-thử-cấu-hình)
11. [Dọn dẹp tài nguyên](#11-dọn-dẹp-tài-nguyên)
12. [Các bước tiếp theo](#12-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tutorial này minh họa cách tạo, bằng AWS CLI, một VPC bạn có thể dùng cho các server trong môi trường production. Để tăng khả năng phục hồi, bạn triển khai server ở hai Availability Zone, bằng một Auto Scaling group và một Application Load Balancer. Để tăng bảo mật, bạn triển khai server trong private subnet. Các server nhận request qua load balancer và có thể kết nối internet bằng NAT gateway. Để tăng khả năng phục hồi, bạn triển khai một NAT gateway ở mỗi Availability Zone.

Sơ đồ sau cho cái nhìn tổng quan về các tài nguyên trong tutorial này. VPC có public subnet và private subnet ở hai Availability Zone. Mỗi public subnet chứa một NAT gateway và một load balancer node. Các server chạy trong private subnet, được khởi chạy và terminate bằng Auto Scaling group, và nhận traffic từ load balancer. Các server có thể kết nối internet bằng NAT gateway. Các server có thể kết nối tới Amazon S3 bằng gateway VPC endpoint.

![VPC có các subnet ở hai Availability Zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-example-private-subnets.png)

---

<a id="prerequisites"></a>

## 1. Điều kiện cần

**📘 Theo docs AWS**

Trước khi bắt đầu tutorial này, bạn cần:

- AWS CLI đã được cài đặt và cấu hình với quyền tạo tài nguyên VPC, EC2 instance, load balancer và Auto Scaling group. Để biết cách cài đặt AWS CLI, xem [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).
- Kiến thức cơ bản về các khái niệm VPC, gồm subnet, route table và internet gateway.
- Công cụ xử lý JSON dòng lệnh `jq` đã được cài đặt. Nó được dùng để phân tích output của các lệnh AWS CLI. Để biết cách cài đặt jq, xem [Download jq](https://stedolan.github.io/jq/download/).
- Đủ service quota cho các tài nguyên bạn sẽ tạo, gồm:
  - Ít nhất 2 địa chỉ Elastic IP khả dụng
  - Ít nhất 2 NAT gateway
  - Ít nhất 1 VPC
  - Ít nhất 4 subnet
  - Ít nhất 1 Application Load Balancer

**Chi phí ước tính**: Các tài nguyên tạo trong tutorial này sẽ phát sinh chi phí trong tài khoản AWS của bạn:

- NAT Gateway: khoảng $0.045 mỗi giờ, cộng phí xử lý dữ liệu
- Địa chỉ Elastic IP: Miễn phí khi liên kết với instance đang chạy, khoảng $0.005 mỗi giờ khi không được liên kết
- EC2 instance: Thay đổi theo instance type (tutorial này dùng t3.micro)
- Application Load Balancer: khoảng $0.0225 mỗi giờ, cộng phí xử lý dữ liệu

---

<a id="create-the-vpc-and-subnets"></a>

## 2. Tạo VPC và subnet

**📘 Theo docs AWS**

Trước tiên, bạn tạo một VPC có CIDR block là 10.0.0.0/16, cung cấp tới 65,536 địa chỉ private IP.

```bash
# Create a VPC with CIDR block 10.0.0.0/16
aws ec2 create-vpc --cidr-block 10.0.0.0/16 --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=ProductionVPC}]'
```

Lệnh trả về output tương tự như sau:

```json
{
    "Vpc": {
        "CidrBlock": "10.0.0.0/16",
        "DhcpOptionsId": "dopt-abcd1234",
        "State": "pending",
        "VpcId": "vpc-abcd1234",
        "OwnerId": "123456789012",
        "InstanceTenancy": "default",
        "Ipv6CidrBlockAssociationSet": [],
        "CidrBlockAssociationSet": [
            {
                "AssociationId": "vpc-cidr-assoc-abcd1234",
                "CidrBlock": "10.0.0.0/16",
                "CidrBlockState": {
                    "State": "associated"
                }
            }
        ],
        "IsDefault": false,
        "Tags": [
            {
                "Key": "Name",
                "Value": "ProductionVPC"
            }
        ]
    }
}
```

Ghi lại VPC ID từ output (ví dụ `vpc-abcd1234`). Bạn sẽ dùng ID này trong các lệnh tiếp theo.

Tiếp theo, bạn xác định hai Availability Zone trong Region để tạo kiến trúc có khả năng phục hồi.

```bash
# Get available Availability Zones
aws ec2 describe-availability-zones --query 'AvailabilityZones[0:2].ZoneName' --output text
```

Lệnh trả về output tương tự như sau:

```
us-east-1a us-east-1b
```

Giờ, tạo bốn subnet: hai public subnet cho load balancer và NAT gateway, và hai private subnet cho application server. Thay `vpc-abcd1234` bằng VPC ID thật của bạn, và thay `us-east-1a` và `us-east-1b` bằng các Availability Zone thật của bạn.

```bash
# Create public subnet in first AZ
aws ec2 create-subnet \
  --vpc-id vpc-abcd1234 \
  --cidr-block 10.0.0.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=PublicSubnet1}]'

# Create private subnet in first AZ
aws ec2 create-subnet \
  --vpc-id vpc-abcd1234 \
  --cidr-block 10.0.1.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=PrivateSubnet1}]'

# Create public subnet in second AZ
aws ec2 create-subnet \
  --vpc-id vpc-abcd1234 \
  --cidr-block 10.0.2.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=PublicSubnet2}]'

# Create private subnet in second AZ
aws ec2 create-subnet \
  --vpc-id vpc-abcd1234 \
  --cidr-block 10.0.3.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=PrivateSubnet2}]'
```

Mỗi lệnh trả về output chứa subnet ID. Ghi lại các ID này để dùng trong các lệnh tiếp theo:

- Public Subnet 1: `subnet-abcd1234`
- Private Subnet 1: `subnet-abcd5678`
- Public Subnet 2: `subnet-efgh1234`
- Private Subnet 2: `subnet-efgh5678`

---

<a id="create-and-configure-internet-connectivity"></a>

## 3. Tạo và cấu hình kết nối internet

**📘 Theo docs AWS**

Trong phần này, bạn tạo một internet gateway để cho phép giao tiếp giữa VPC và internet, và gắn nó vào VPC.

```bash
# Create an Internet Gateway
aws ec2 create-internet-gateway --tag-specifications 'ResourceType=internet-gateway,Tags=[{Key=Name,Value=ProductionIGW}]'
```

Lệnh trả về output chứa Internet Gateway ID. Ghi lại ID này (ví dụ `igw-abcd1234`).

Gắn Internet Gateway vào VPC. Thay `igw-abcd1234` bằng Internet Gateway ID thật và `vpc-abcd1234` bằng VPC ID thật của bạn.

```bash
# Attach the Internet Gateway to the VPC
aws ec2 attach-internet-gateway --internet-gateway-id igw-abcd1234 --vpc-id vpc-abcd1234
```

Tiếp theo, tạo route table cho public subnet và private subnet. Thay `vpc-abcd1234` bằng VPC ID thật của bạn.

```bash
# Create a route table for public subnets
aws ec2 create-route-table --vpc-id vpc-abcd1234 --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=PublicRouteTable}]'

# Create route table for private subnet in first AZ
aws ec2 create-route-table --vpc-id vpc-abcd1234 --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=PrivateRouteTable1}]'

# Create route table for private subnet in second AZ
aws ec2 create-route-table --vpc-id vpc-abcd1234 --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=PrivateRouteTable2}]'
```

Mỗi lệnh trả về output chứa route table ID. Ghi lại các ID này:

- Public Route Table: `rtb-abcd1234`
- Private Route Table 1: `rtb-efgh1234`
- Private Route Table 2: `rtb-ijkl1234`

Thêm một route tới Internet Gateway trong public route table để cho phép truy cập internet. Thay `rtb-abcd1234` bằng ID thật của public route table và `igw-abcd1234` bằng Internet Gateway ID thật của bạn.

```bash
# Add a route to the Internet Gateway
aws ec2 create-route --route-table-id rtb-abcd1234 --destination-cidr-block 0.0.0.0/0 --gateway-id igw-abcd1234
```

Liên kết các subnet với route table tương ứng. Thay các route table ID và subnet ID bằng ID thật của bạn.

```bash
# Associate public subnets with the public route table
aws ec2 associate-route-table --route-table-id rtb-abcd1234 --subnet-id subnet-abcd1234
aws ec2 associate-route-table --route-table-id rtb-abcd1234 --subnet-id subnet-efgh1234

# Associate private subnets with their respective route tables
aws ec2 associate-route-table --route-table-id rtb-efgh1234 --subnet-id subnet-abcd5678
aws ec2 associate-route-table --route-table-id rtb-ijkl1234 --subnet-id subnet-efgh5678
```

---

<a id="create-nat-gateways"></a>

## 4. Tạo NAT gateway

**📘 Theo docs AWS**

NAT gateway cho phép instance trong private subnet kết nối tới internet hoặc các dịch vụ AWS khác, nhưng ngăn internet khởi tạo kết nối với các instance đó. Trước tiên, cấp phát các địa chỉ Elastic IP cho NAT gateway.

```bash
# Allocate Elastic IP for NAT Gateway in first AZ
aws ec2 allocate-address --domain vpc --tag-specifications 'ResourceType=elastic-ip,Tags=[{Key=Name,Value=NAT1-EIP}]'

# Allocate Elastic IP for NAT Gateway in second AZ
aws ec2 allocate-address --domain vpc --tag-specifications 'ResourceType=elastic-ip,Tags=[{Key=Name,Value=NAT2-EIP}]'
```

Mỗi lệnh trả về output chứa allocation ID. Ghi lại các ID này:

- EIP 1 Allocation ID: `eipalloc-abcd1234`
- EIP 2 Allocation ID: `eipalloc-efgh1234`

Tạo NAT Gateway trong mỗi public subnet. Thay các subnet ID và allocation ID bằng ID thật của bạn.

```bash
# Create NAT Gateway in public subnet of first AZ
aws ec2 create-nat-gateway \
  --subnet-id subnet-abcd1234 \
  --allocation-id eipalloc-abcd1234 \
  --tag-specifications 'ResourceType=natgateway,Tags=[{Key=Name,Value=NAT-Gateway1}]'

# Create NAT Gateway in public subnet of second AZ
aws ec2 create-nat-gateway \
  --subnet-id subnet-efgh1234 \
  --allocation-id eipalloc-efgh1234 \
  --tag-specifications 'ResourceType=natgateway,Tags=[{Key=Name,Value=NAT-Gateway2}]'
```

Mỗi lệnh trả về output chứa NAT Gateway ID. Ghi lại các ID này:

- NAT Gateway 1: `nat-abcd1234`
- NAT Gateway 2: `nat-efgh1234`

NAT Gateway mất vài phút để được tạo. Chờ chúng sẵn sàng trước khi tiếp tục. Thay các NAT Gateway ID bằng ID thật của bạn.

```bash
# Wait for NAT Gateways to be available
aws ec2 wait nat-gateway-available --nat-gateway-ids nat-abcd1234
aws ec2 wait nat-gateway-available --nat-gateway-ids nat-efgh1234
```

Thêm các route tới NAT Gateway trong các private route table để cho phép instance trong private subnet truy cập internet. Thay các route table ID và NAT Gateway ID bằng ID thật của bạn.

```bash
# Add route to NAT Gateway 1 in private route table 1
aws ec2 create-route \
  --route-table-id rtb-efgh1234 \
  --destination-cidr-block 0.0.0.0/0 \
  --nat-gateway-id nat-abcd1234

# Add route to NAT Gateway 2 in private route table 2
aws ec2 create-route \
  --route-table-id rtb-ijkl1234 \
  --destination-cidr-block 0.0.0.0/0 \
  --nat-gateway-id nat-efgh1234
```

---

<a id="create-a-vpc-endpoint-for-amazon-s3"></a>

## 5. Tạo VPC endpoint cho Amazon S3

**📘 Theo docs AWS**

VPC endpoint cho Amazon S3 cho phép instance trong private subnet truy cập S3 mà không đi qua NAT Gateway, giúp giảm chi phí truyền dữ liệu và cho hiệu năng mạng tốt hơn. Thay `vpc-abcd1234` bằng VPC ID thật và các route table ID bằng ID thật của bạn.

```bash
# Get the prefix list ID for S3 in your region
S3_PREFIX_LIST_ID=$(aws ec2 describe-prefix-lists --filters "Name=prefix-list-name,Values=com.amazonaws.$(aws configure get region).s3" --query 'PrefixLists[0].PrefixListId' --output text)

# Create the VPC endpoint for S3
aws ec2 create-vpc-endpoint \
  --vpc-id vpc-abcd1234 \
  --service-name com.amazonaws.$(aws configure get region).s3 \
  --route-table-ids rtb-efgh1234 rtb-ijkl1234 \
  --tag-specifications 'ResourceType=vpc-endpoint,Tags=[{Key=Name,Value=S3-Endpoint}]'
```

Lệnh trả về output chứa VPC endpoint ID. Ghi lại ID này (ví dụ `vpce-abcd1234`).

---

<a id="configure-security-groups"></a>

## 6. Cấu hình security group

**📘 Theo docs AWS**

Security group hoạt động như firewall ảo cho instance, kiểm soát inbound và outbound traffic. Tạo một security group cho load balancer, cho phép inbound HTTP traffic từ mọi nơi. Thay `vpc-abcd1234` bằng VPC ID thật của bạn.

```bash
# Create security group for the load balancer
aws ec2 create-security-group \
  --group-name LoadBalancerSG \
  --description "Security group for the load balancer" \
  --vpc-id vpc-abcd1234 \
  --tag-specifications 'ResourceType=security-group,Tags=[{Key=Name,Value=LoadBalancerSG}]'
```

Lệnh trả về output chứa security group ID. Ghi lại ID này (ví dụ `sg-abcd1234`).

Cho phép inbound HTTP traffic tới load balancer. Thay `sg-abcd1234` bằng ID thật của security group của load balancer.

```bash
# Allow inbound HTTP traffic from anywhere
aws ec2 authorize-security-group-ingress \
  --group-id sg-abcd1234 \
  --protocol tcp \
  --port 80 \
  --cidr 0.0.0.0/0
```

Tạo một security group cho application server, chỉ cho phép inbound traffic từ load balancer. Thay `vpc-abcd1234` bằng VPC ID thật của bạn.

```bash
# Create security group for the application servers
aws ec2 create-security-group \
  --group-name AppServerSG \
  --description "Security group for the application servers" \
  --vpc-id vpc-abcd1234 \
  --tag-specifications 'ResourceType=security-group,Tags=[{Key=Name,Value=AppServerSG}]'
```

Lệnh trả về output chứa security group ID. Ghi lại ID này (ví dụ `sg-efgh1234`).

Cho phép inbound HTTP traffic từ security group của load balancer tới application server. Thay `sg-efgh1234` bằng ID thật của security group của application server và `sg-abcd1234` bằng ID thật của security group của load balancer.

```bash
# Allow inbound HTTP traffic from the load balancer security group
aws ec2 authorize-security-group-ingress \
  --group-id sg-efgh1234 \
  --protocol tcp \
  --port 80 \
  --source-group sg-abcd1234
```

---

<a id="create-a-launch-template-for-ec2-instances"></a>

## 7. Tạo launch template cho EC2 instance

**📘 Theo docs AWS**

Launch template chứa thông tin cấu hình để khởi chạy một instance, chẳng hạn AMI ID, instance type và security group. Trước tiên, tạo một user data script sẽ được chạy khi instance khởi chạy.

```bash
cat > user-data.sh << 'EOF'
#!/bin/bash
yum update -y
yum install -y httpd
systemctl start httpd
systemctl enable httpd
echo "<h1>Hello from $(hostname -f) in $(curl -s http://169.254.169.254/latest/meta-data/placement/availability-zone)</h1>" > /var/www/html/index.html
EOF
```

Mã hóa user data script bằng base64.

```bash
USER_DATA=$(base64 -w 0 user-data.sh)
```

Lấy ID của Amazon Linux 2 AMI mới nhất.

```bash
# Get the latest Amazon Linux 2 AMI ID
aws ec2 describe-images --owners amazon --filters "Name=name,Values=amzn2-ami-hvm-*-x86_64-gp2" "Name=state,Values=available" --query 'sort_by(Images, &CreationDate)[-1].ImageId' --output text
```

Tạo launch template với AMI ID, instance type, security group và user data. Thay `sg-efgh1234` bằng ID thật của security group của application server, và thay `$AMI_ID` và `$USER_DATA` bằng các giá trị lấy được từ những lệnh trước.

```bash
# Create a launch template
aws ec2 create-launch-template \
  --launch-template-name AppServerTemplate \
  --version-description "Initial version" \
  --tag-specifications 'ResourceType=launch-template,Tags=[{Key=Name,Value=AppServerTemplate}]' \
  --launch-template-data '{
    "NetworkInterfaces": [{
      "DeviceIndex": 0,
      "Groups": ["sg-efgh1234"],
      "DeleteOnTermination": true
    }],
    "ImageId": "ami-abcd1234",
    "InstanceType": "t3.micro",
    "UserData": "IyEvYmluL2Jhc2gKeXVtIHVwZGF0ZSAteQp5dW0gaW5zdGFsbCAteSBodHRwZApzeXN0ZW1jdGwgc3RhcnQgaHR0cGQKc3lzdGVtY3RsIGVuYWJsZSBodHRwZAplY2hvICI8aDE+SGVsbG8gZnJvbSAkKGhvc3RuYW1lIC1mKSBpbiAkKGN1cmwgLXMgaHR0cDovLzE2OS4yNTQuMTY5LjI1NC9sYXRlc3QvbWV0YS1kYXRhL3BsYWNlbWVudC9hdmFpbGFiaWxpdHktem9uZSk8L2gxPiIgPiAvdmFyL3d3dy9odG1sL2luZGV4Lmh0bWw=",
    "TagSpecifications": [{
      "ResourceType": "instance",
      "Tags": [{
        "Key": "Name",
        "Value": "AppServer"
      }]
    }]
  }'
```

---

<a id="create-a-load-balancer-and-target-group"></a>

## 8. Tạo load balancer và target group

**📘 Theo docs AWS**

Target group định tuyến request tới các target đã đăng ký, chẳng hạn EC2 instance, bằng giao thức và cổng bạn chỉ định. Tạo target group cho application server. Thay `vpc-abcd1234` bằng VPC ID thật của bạn.

```bash
# Create a target group
aws elbv2 create-target-group \
  --name AppTargetGroup \
  --protocol HTTP \
  --port 80 \
  --vpc-id vpc-abcd1234 \
  --target-type instance \
  --health-check-protocol HTTP \
  --health-check-path / \
  --health-check-port traffic-port
```

Lệnh trả về output chứa target group ARN. Ghi lại ARN này (ví dụ `arn:aws:elasticloadbalancing:us-east-1:123456789012:targetgroup/AppTargetGroup/abcd1234`).

Tạo một Application Load Balancer trong các public subnet. Thay các subnet ID và security group ID bằng ID thật của bạn.

```bash
# Create a load balancer
aws elbv2 create-load-balancer \
  --name AppLoadBalancer \
  --subnets subnet-abcd1234 subnet-efgh1234 \
  --security-groups sg-abcd1234 \
  --tags Key=Name,Value=AppLoadBalancer
```

Lệnh trả về output chứa load balancer ARN. Ghi lại ARN này (ví dụ `arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234`).

Chờ load balancer ở trạng thái active trước khi tiếp tục. Thay `arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234` bằng load balancer ARN thật của bạn.

```bash
# Wait for load balancer to be active
aws elbv2 wait load-balancer-available \
  --load-balancer-arns arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234
```

Tạo một listener cho load balancer, chuyển tiếp HTTP traffic tới target group. Thay load balancer ARN và target group ARN bằng ARN thật của bạn.

```bash
# Create a listener
aws elbv2 create-listener \
  --load-balancer-arn arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234 \
  --protocol HTTP \
  --port 80 \
  --default-actions Type=forward,TargetGroupArn=arn:aws:elasticloadbalancing:us-east-1:123456789012:targetgroup/AppTargetGroup/abcd1234
```

---

<a id="create-an-auto-scaling-group"></a>

## 9. Tạo Auto Scaling group

**📘 Theo docs AWS**

Auto Scaling group chứa một tập hợp EC2 instance được xem như một nhóm logic cho mục đích tự động scaling và quản lý. Tạo một Auto Scaling group dùng launch template và đặt instance trong private subnet. Thay các subnet ID và target group ARN bằng ID và ARN thật của bạn.

```bash
# Create an Auto Scaling group
aws autoscaling create-auto-scaling-group \
  --auto-scaling-group-name AppAutoScalingGroup \
  --launch-template LaunchTemplateName=AppServerTemplate,Version='$Latest' \
  --min-size 2 \
  --max-size 4 \
  --desired-capacity 2 \
  --vpc-zone-identifier "subnet-abcd5678,subnet-efgh5678" \
  --target-group-arns arn:aws:elasticloadbalancing:us-east-1:123456789012:targetgroup/AppTargetGroup/abcd1234 \
  --health-check-type ELB \
  --health-check-grace-period 300 \
  --tags Key=Name,Value=AppServer,PropagateAtLaunch=true
```

---

<a id="test-your-configuration"></a>

## 10. Kiểm thử cấu hình

**📘 Theo docs AWS**

Sau khi Auto Scaling group khởi chạy các instance và chúng vượt qua health check, bạn có thể kiểm thử load balancer. Lấy DNS name của load balancer. Thay load balancer ARN bằng ARN thật của bạn.

```bash
# Get the DNS name of the load balancer
aws elbv2 describe-load-balancers \
  --load-balancer-arns arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234 \
  --query "LoadBalancers[0].DNSName" \
  --output text
```

Dùng curl để kiểm thử ứng dụng với tên của load balancer.

```bash
curl http://LoadBalancerName
```

Nếu tải lại trang nhiều lần, bạn sẽ thấy phản hồi từ các instance khác nhau ở các Availability Zone khác nhau.

---

<a id="clean-up-resources"></a>

## 11. Dọn dẹp tài nguyên

**📘 Theo docs AWS**

Khi làm xong tutorial này, bạn nên xóa mọi tài nguyên để tránh phát sinh chi phí. Thay mọi ID bằng ID tài nguyên thật của bạn.

```bash
# Delete the Auto Scaling group
aws autoscaling delete-auto-scaling-group \
  --auto-scaling-group-name AppAutoScalingGroup \
  --force-delete

# Wait for the Auto Scaling group to be deleted
sleep 60

# Delete the load balancer
aws elbv2 delete-load-balancer \
  --load-balancer-arn arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/AppLoadBalancer/abcd1234

# Wait for the load balancer to be deleted
sleep 30

# Delete the target group
aws elbv2 delete-target-group \
  --target-group-arn arn:aws:elasticloadbalancing:us-east-1:123456789012:targetgroup/AppTargetGroup/abcd1234

# Delete the launch template
aws ec2 delete-launch-template \
  --launch-template-name AppServerTemplate

# Delete the NAT Gateways
aws ec2 delete-nat-gateway --nat-gateway-id nat-abcd1234
aws ec2 delete-nat-gateway --nat-gateway-id nat-efgh1234

# Wait for the NAT Gateways to be deleted
sleep 90

# Release the Elastic IPs
aws ec2 release-address --allocation-id eipalloc-abcd1234
aws ec2 release-address --allocation-id eipalloc-efgh1234

# Delete the VPC endpoint
aws ec2 delete-vpc-endpoints --vpc-endpoint-ids vpce-abcd1234

# Wait for security group dependencies to clear
sleep 30

# Delete the security groups
aws ec2 delete-security-group --group-id sg-efgh1234
aws ec2 delete-security-group --group-id sg-abcd1234

# Detach the Internet Gateway
aws ec2 detach-internet-gateway --internet-gateway-id igw-abcd1234 --vpc-id vpc-abcd1234

# Delete the Internet Gateway
aws ec2 delete-internet-gateway --internet-gateway-id igw-abcd1234

# Delete the route tables
aws ec2 delete-route-table --route-table-id rtb-efgh1234
aws ec2 delete-route-table --route-table-id rtb-ijkl1234
aws ec2 delete-route-table --route-table-id rtb-abcd1234

# Delete the subnets
aws ec2 delete-subnet --subnet-id subnet-abcd1234
aws ec2 delete-subnet --subnet-id subnet-efgh1234
aws ec2 delete-subnet --subnet-id subnet-abcd5678
aws ec2 delete-subnet --subnet-id subnet-efgh5678

# Delete the VPC
aws ec2 delete-vpc --vpc-id vpc-abcd1234
```

---

<a id="next-steps"></a>

## 12. Các bước tiếp theo

**📘 Theo docs AWS**

Giờ bạn đã tạo một VPC có private subnet và NAT gateway, bạn có thể muốn tìm hiểu các chủ đề liên quan sau:

- [Security best practices for your VPC](../09%20-%20Security/09-10-vpc-security-best-practices.md)
- [Logging IP traffic using VPC Flow Logs](../08%20-%20Monitoring/08-01-00-flow-logs.md)
- [Auto Scaling group scaling policies](https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-scaling-simple-step.html)
- [Load balancer target group health checks](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-health-checks.html)
