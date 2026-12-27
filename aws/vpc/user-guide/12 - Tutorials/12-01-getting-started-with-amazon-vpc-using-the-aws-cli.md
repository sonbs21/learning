# Getting started with Amazon VPC using the AWS CLI

> Nguồn: **Amazon VPC User Guide — Getting started with Amazon VPC using the AWS CLI**
> <https://docs.aws.amazon.com/vpc/latest/userguide/getting-started-with-amazon-vpc-using-the-aws-cli.html>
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
2. [Tạo VPC](#2-tạo-vpc)
3. [Tạo subnet](#3-tạo-subnet)
4. [Cấu hình kết nối internet](#4-cấu-hình-kết-nối-internet)
5. [Tạo NAT Gateway](#5-tạo-nat-gateway)
6. [Cấu hình thiết lập subnet](#6-cấu-hình-thiết-lập-subnet)
7. [Tạo security group](#7-tạo-security-group)
8. [Xác minh cấu hình VPC](#8-xác-minh-cấu-hình-vpc)
9. [Triển khai EC2 instance](#9-triển-khai-ec2-instance)
10. [Xử lý sự cố](#10-xử-lý-sự-cố)
11. [Dọn dẹp tài nguyên](#11-dọn-dẹp-tài-nguyên)
12. [Đưa vào production](#12-đưa-vào-production)
13. [Các bước tiếp theo](#13-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tutorial này hướng dẫn bạn tạo một Virtual Private Cloud (VPC) bằng AWS Command Line Interface (AWS CLI). Bạn sẽ học cách thiết lập một VPC có public subnet và private subnet, cấu hình kết nối internet, và triển khai EC2 instance để minh họa một kiến trúc ứng dụng web phổ biến.

---

<a id="prerequisites"></a>

## 1. Điều kiện cần

**📘 Theo docs AWS**

Trước khi bắt đầu tutorial này, đảm bảo bạn có các mục sau:

1. AWS CLI. Nếu cần cài đặt, làm theo [AWS CLI installation guide](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).
1. AWS CLI đã được cấu hình với credential phù hợp. Chạy `aws configure` nếu bạn chưa thiết lập credential.
1. Hiểu biết cơ bản về các khái niệm mạng.
1. [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md) để tạo và quản lý tài nguyên VPC trong tài khoản AWS.

<a id="cost-considerations"></a>

### 1.1. Các điểm cần cân nhắc về chi phí

Tutorial này tạo các tài nguyên AWS có thể phát sinh chi phí trong tài khoản. Chi phí chính đến từ NAT Gateway ($0.045 mỗi giờ cộng phí xử lý dữ liệu) và EC2 instance (t2.micro, khoảng $0.0116 mỗi giờ cho mỗi instance). Nếu bạn hoàn thành tutorial này trong một giờ rồi dọn dẹp mọi tài nguyên, tổng chi phí khoảng $0.07. Để tối ưu chi phí trong môi trường development, cân nhắc dùng NAT Instance thay cho NAT Gateway, cách này có thể giảm chi phí đáng kể.

Hãy xác minh AWS CLI được cấu hình đúng trước khi tiếp tục.

```bash
aws configure list
```

Bạn sẽ thấy AWS access key, secret key và Region mặc định. Ngoài ra, xác minh bạn có các quyền cần thiết để tạo tài nguyên VPC.

```bash
aws sts get-caller-identity
```

Lệnh này hiển thị AWS account ID, user ID và ARN của bạn, xác nhận credential hợp lệ.

---

<a id="create-a-vpc"></a>

## 2. Tạo VPC

**📘 Theo docs AWS**

Virtual Private Cloud (VPC) là một mạng ảo dành riêng cho tài khoản AWS của bạn. Trong phần này, bạn tạo một VPC có CIDR block là 10.0.0.0/16, cung cấp tới 65,536 địa chỉ IP.

**Tạo VPC**

Lệnh sau tạo một VPC mới và gán cho nó một name tag.

```bash
aws ec2 create-vpc --cidr-block 10.0.0.0/16 --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=MyVPC}]'
```

Ghi lại VPC ID trong output. Bạn cần nó cho các lệnh tiếp theo. Trong tutorial này, "vpc-0123456789abcdef0" được dùng làm VPC ID ví dụ. Thay nó bằng VPC ID thật của bạn trong mọi lệnh.

**Bật hỗ trợ DNS và hostname**

Mặc định, DNS resolution và DNS hostname bị tắt trong một VPC mới. Bật các tính năng này để cho phép instance trong VPC phân giải tên miền.

```bash
aws ec2 modify-vpc-attribute --vpc-id vpc-0123456789abcdef0 --enable-dns-support
aws ec2 modify-vpc-attribute --vpc-id vpc-0123456789abcdef0 --enable-dns-hostnames
```

Các lệnh này không có output nếu thành công. VPC giờ đã bật hỗ trợ DNS và phân giải hostname.

**💡 Giải thích thêm**

- Câu "DNS resolution bị tắt mặc định" không khớp với mục [DNS attributes for your VPC](../05%20-%20Virtual%20private%20clouds/05-08-01-AmazonDNS-concepts.md#vpc-dns-support) của cùng tài liệu: ở đó `enableDnsSupport` (DNS resolution) mặc định là `true`, chỉ `enableDnsHostnames` mặc định là `false` với VPC không phải default VPC. Chạy cả hai lệnh vẫn không sao.

---

<a id="vpc-tutorial-cli-create-subnets"></a>

## 3. Tạo subnet

**📘 Theo docs AWS**

Subnet là các phân đoạn trong dải địa chỉ IP của VPC, nơi bạn đặt các nhóm tài nguyên cô lập. Trong phần này, bạn tạo public subnet và private subnet ở hai Availability Zone để có tính sẵn sàng cao.

**Lấy các Availability Zone có sẵn**

Trước tiên, lấy các Availability Zone có sẵn trong Region.

```bash
aws ec2 describe-availability-zones
```

Trong tutorial này, hai Availability Zone đầu tiên được dùng. Ghi lại tên của chúng từ output (ví dụ "us-east-1a" và "us-east-1b").

**Tạo public subnet**

Public subnet được dùng cho các tài nguyên cần truy cập được từ internet, chẳng hạn web server.

```bash
aws ec2 create-subnet \
  --vpc-id vpc-0123456789abcdef0 \
  --cidr-block 10.0.0.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=Public-Subnet-AZ1}]'
```

Ghi lại subnet ID từ output. Trong tutorial này, "subnet-0123456789abcdef0" được dùng làm ví dụ cho public subnet thứ nhất.

```bash
aws ec2 create-subnet \
  --vpc-id vpc-0123456789abcdef0 \
  --cidr-block 10.0.1.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=Public-Subnet-AZ2}]'
```

Ghi lại subnet ID từ output. Trong tutorial này, "subnet-0123456789abcdef1" được dùng làm ví dụ cho public subnet thứ hai.

**Tạo private subnet**

Private subnet được dùng cho các tài nguyên không nên truy cập trực tiếp được từ internet, chẳng hạn database.

```bash
aws ec2 create-subnet \
  --vpc-id vpc-0123456789abcdef0 \
  --cidr-block 10.0.2.0/24 \
  --availability-zone us-east-1a \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=Private-Subnet-AZ1}]'
```

Ghi lại subnet ID từ output. Trong tutorial này, "subnet-0123456789abcdef2" được dùng làm ví dụ cho private subnet thứ nhất.

```bash
aws ec2 create-subnet \
  --vpc-id vpc-0123456789abcdef0 \
  --cidr-block 10.0.3.0/24 \
  --availability-zone us-east-1b \
  --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=Private-Subnet-AZ2}]'
```

Ghi lại subnet ID từ output. Trong tutorial này, "subnet-0123456789abcdef3" được dùng làm ví dụ cho private subnet thứ hai.

Giờ bạn có bốn subnet: hai public subnet và hai private subnet, phân bố ở hai Availability Zone.

**Mẹo**: Khi lên kế hoạch CIDR block, đảm bảo chúng không chồng lấn với các mạng hiện có của bạn. Với môi trường production, cấp đủ địa chỉ IP cho sự phát triển về sau, đồng thời giữ subnet ở kích thước hợp lý để bảo mật và quản lý.

---

<a id="configure-internet-connectivity"></a>

## 4. Cấu hình kết nối internet

**📘 Theo docs AWS**

Để cho phép tài nguyên trong VPC giao tiếp với internet, bạn cần tạo và gắn một Internet Gateway. Trong phần này, bạn thiết lập kết nối internet cho VPC.

**Tạo Internet Gateway**

Internet Gateway cho phép giao tiếp giữa VPC và internet.

```bash
aws ec2 create-internet-gateway \
  --tag-specifications 'ResourceType=internet-gateway,Tags=[{Key=Name,Value=MyIGW}]'
```

Ghi lại Internet Gateway ID từ output. Trong tutorial này, "igw-0123456789abcdef0" được dùng làm ví dụ.

**Gắn Internet Gateway vào VPC**

Sau khi tạo Internet Gateway, gắn nó vào VPC.

```bash
aws ec2 attach-internet-gateway --internet-gateway-id igw-0123456789abcdef0 --vpc-id vpc-0123456789abcdef0
```

**Tạo và cấu hình route table**

Route table chứa các quy tắc (route) quyết định network traffic được dẫn tới đâu. Trước tiên, tạo route table cho các public subnet.

```bash
aws ec2 create-route-table \
  --vpc-id vpc-0123456789abcdef0 \
  --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=Public-RT}]'
```

Ghi lại route table ID từ output. Trong tutorial này, "rtb-0123456789abcdef0" được dùng làm ví dụ cho public route table.

Thêm một route tới Internet Gateway trong public route table.

```bash
aws ec2 create-route --route-table-id rtb-0123456789abcdef0 --destination-cidr-block 0.0.0.0/0 --gateway-id igw-0123456789abcdef0
```

Liên kết các public subnet với public route table.

```bash
aws ec2 associate-route-table --route-table-id rtb-0123456789abcdef0 --subnet-id subnet-0123456789abcdef0
aws ec2 associate-route-table --route-table-id rtb-0123456789abcdef0 --subnet-id subnet-0123456789abcdef1
```

Giờ, tạo route table cho các private subnet.

```bash
aws ec2 create-route-table \
  --vpc-id vpc-0123456789abcdef0 \
  --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=Private-RT}]'
```

Ghi lại route table ID từ output. Trong tutorial này, "rtb-0123456789abcdef1" được dùng làm ví dụ cho private route table.

Liên kết các private subnet với private route table.

```bash
aws ec2 associate-route-table --route-table-id rtb-0123456789abcdef1 --subnet-id subnet-0123456789abcdef2
aws ec2 associate-route-table --route-table-id rtb-0123456789abcdef1 --subnet-id subnet-0123456789abcdef3
```

---

<a id="create-a-nat-gateway"></a>

## 5. Tạo NAT Gateway

**📘 Theo docs AWS**

NAT Gateway cho phép instance trong private subnet khởi tạo outbound traffic ra internet, đồng thời ngăn inbound traffic từ internet. Điều này là thiết yếu với các instance cần tải bản cập nhật hoặc truy cập dịch vụ bên ngoài.

**Cấp phát Elastic IP**

Trước tiên, cấp phát một địa chỉ Elastic IP cho NAT Gateway.

```bash
aws ec2 allocate-address --domain vpc
```

Ghi lại Allocation ID từ output. Trong tutorial này, "eipalloc-0123456789abcdef0" được dùng làm ví dụ.

**Tạo NAT Gateway**

Tạo NAT Gateway trong một trong các public subnet bằng Elastic IP đã cấp phát.

```bash
aws ec2 create-nat-gateway \
  --subnet-id subnet-0123456789abcdef0 \
  --allocation-id eipalloc-0123456789abcdef0 \
  --tag-specifications 'ResourceType=natgateway,Tags=[{Key=Name,Value=MyNATGateway}]'
```

Ghi lại NAT Gateway ID từ output. Trong tutorial này, "nat-0123456789abcdef0" được dùng làm ví dụ.

Chờ NAT Gateway sẵn sàng trước khi tiếp tục.

```bash
aws ec2 wait nat-gateway-available --nat-gateway-ids nat-0123456789abcdef0
```

**Thêm route tới NAT Gateway**

Thêm một route tới NAT Gateway trong private route table để cho phép instance trong private subnet truy cập internet.

```bash
aws ec2 create-route --route-table-id rtb-0123456789abcdef1 --destination-cidr-block 0.0.0.0/0 --nat-gateway-id nat-0123456789abcdef0
```

**Lưu ý**: Với môi trường production, cân nhắc tạo NAT Gateway ở mỗi Availability Zone có private subnet của bạn để loại bỏ các điểm lỗi đơn (single point of failure).

---

<a id="configure-subnet-settings"></a>

## 6. Cấu hình thiết lập subnet

**📘 Theo docs AWS**

Cấu hình các public subnet để tự động gán địa chỉ public IP cho instance khởi chạy trong đó.

```bash
aws ec2 modify-subnet-attribute --subnet-id subnet-0123456789abcdef0 --map-public-ip-on-launch
aws ec2 modify-subnet-attribute --subnet-id subnet-0123456789abcdef1 --map-public-ip-on-launch
```

Điều này đảm bảo các instance khởi chạy trong public subnet mặc định nhận một địa chỉ public IP, giúp chúng truy cập được từ internet.

---

<a id="create-security-groups"></a>

## 7. Tạo security group

**📘 Theo docs AWS**

Security group hoạt động như firewall ảo cho instance, kiểm soát inbound và outbound traffic. Trong phần này, bạn tạo security group cho web server và database server.

**Tạo security group cho web server**

```bash
aws ec2 create-security-group \
  --group-name WebServerSG \
  --description "Security group for web servers" \
  --vpc-id vpc-0123456789abcdef0
```

Ghi lại security group ID từ output. Trong tutorial này, "sg-0123456789abcdef0" được dùng làm ví dụ cho security group của web server.

Cho phép HTTP và HTTPS traffic tới web server.

```bash
aws ec2 authorize-security-group-ingress --group-id sg-0123456789abcdef0 --protocol tcp --port 80 --cidr 0.0.0.0/0
aws ec2 authorize-security-group-ingress --group-id sg-0123456789abcdef0 --protocol tcp --port 443 --cidr 0.0.0.0/0
```

**Lưu ý**: Với môi trường production, giới hạn inbound traffic theo các dải IP cụ thể thay vì cho phép traffic từ 0.0.0.0/0 (mọi địa chỉ IP).

**Tạo security group cho database server**

```bash
aws ec2 create-security-group \
  --group-name DBServerSG \
  --description "Security group for database servers" \
  --vpc-id vpc-0123456789abcdef0
```

Ghi lại security group ID từ output. Trong tutorial này, "sg-0123456789abcdef1" được dùng làm ví dụ cho security group của database server.

Chỉ cho phép MySQL/Aurora traffic từ web server.

```bash
aws ec2 authorize-security-group-ingress --group-id sg-0123456789abcdef1 --protocol tcp --port 3306 --source-group sg-0123456789abcdef0
```

Cấu hình này đảm bảo chỉ các instance trong security group của web server mới kết nối được tới database server trên cổng 3306, theo nguyên tắc đặc quyền tối thiểu.

---

<a id="verify-your-vpc-configuration"></a>

## 8. Xác minh cấu hình VPC

**📘 Theo docs AWS**

Sau khi tạo mọi thành phần cần thiết, xác minh cấu hình VPC để đảm bảo mọi thứ được thiết lập đúng.

**Kiểm tra VPC**

```bash
aws ec2 describe-vpcs --vpc-id vpc-0123456789abcdef0
```

**Kiểm tra các subnet**

```bash
aws ec2 describe-subnets --filters "Name=vpc-id,Values=vpc-0123456789abcdef0"
```

**Kiểm tra các route table**

```bash
aws ec2 describe-route-tables --filters "Name=vpc-id,Values=vpc-0123456789abcdef0"
```

**Kiểm tra Internet Gateway**

```bash
aws ec2 describe-internet-gateways --filters "Name=attachment.vpc-id,Values=vpc-0123456789abcdef0"
```

**Kiểm tra NAT Gateway**

```bash
aws ec2 describe-nat-gateways --filter "Name=vpc-id,Values=vpc-0123456789abcdef0"
```

**Kiểm tra các security group**

```bash
aws ec2 describe-security-groups --filters "Name=vpc-id,Values=vpc-0123456789abcdef0"
```

Các lệnh này cung cấp thông tin chi tiết về từng thành phần của VPC, cho phép bạn xác minh mọi thứ được cấu hình đúng.

---

<a id="deploy-ec2-instances"></a>

## 9. Triển khai EC2 instance

**📘 Theo docs AWS**

Giờ bạn đã tạo xong hạ tầng VPC, bạn có thể triển khai EC2 instance để minh họa cách kiến trúc hoạt động. Bạn sẽ khởi chạy một web server trong public subnet và một database server trong private subnet.

**Tạo key pair cho truy cập SSH**

Trước tiên, tạo một key pair để kết nối an toàn tới các instance:

```bash
aws ec2 create-key-pair --key-name vpc-tutorial-key --query 'KeyMaterial' --output text > vpc-tutorial-key.pem
chmod 400 vpc-tutorial-key.pem
```

Lệnh này tạo một key pair mới và lưu private key vào một file có quyền bị hạn chế.

**Tìm Amazon Linux 2 AMI mới nhất**

Tìm Amazon Linux 2 AMI mới nhất để dùng cho các instance:

```bash
aws ec2 describe-images --owners amazon \
  --filters "Name=name,Values=amzn2-ami-hvm-*-x86_64-gp2" "Name=state,Values=available" \
  --query "sort_by(Images, &CreationDate)[-1].ImageId" --output text
```

Ghi lại AMI ID từ output. Trong tutorial này, "ami-0123456789abcdef0" được dùng làm ví dụ.

**Khởi chạy web server trong public subnet**

Giờ, khởi chạy một EC2 instance trong public subnet để làm web server:

```bash
aws ec2 run-instances \
  --image-id ami-0123456789abcdef0 \
  --count 1 \
  --instance-type t2.micro \
  --key-name vpc-tutorial-key \
  --security-group-ids sg-0123456789abcdef0 \
  --subnet-id subnet-0123456789abcdef0 \
  --associate-public-ip-address \
  --user-data '#!/bin/bash
                yum update -y
                yum install -y httpd
                systemctl start httpd
                systemctl enable httpd
                echo "<h1>Hello from $(hostname -f)</h1>" > /var/www/html/index.html' \
  --tag-specifications 'ResourceType=instance,Tags=[{Key=Name,Value=WebServer}]'
```

Ghi lại instance ID từ output. Trong tutorial này, "i-0123456789abcdef0" được dùng làm ví dụ cho web server instance.

**Khởi chạy database server trong private subnet**

Tiếp theo, khởi chạy một EC2 instance trong private subnet để làm database server:

```bash
aws ec2 run-instances \
  --image-id ami-0123456789abcdef0 \
  --count 1 \
  --instance-type t2.micro \
  --key-name vpc-tutorial-key \
  --security-group-ids sg-0123456789abcdef1 \
  --subnet-id subnet-0123456789abcdef2 \
  --user-data '#!/bin/bash
                yum update -y
                yum install -y mariadb-server
                systemctl start mariadb
                systemctl enable mariadb' \
  --tag-specifications 'ResourceType=instance,Tags=[{Key=Name,Value=DBServer}]'
```

Ghi lại instance ID từ output. Trong tutorial này, "i-0123456789abcdef1" được dùng làm ví dụ cho database server instance.

**Truy cập web server**

Khi web server instance đang chạy, bạn có thể truy cập nó bằng địa chỉ public IP:

```bash
aws ec2 describe-instances \
  --instance-ids i-0123456789abcdef0 \
  --query 'Reservations[0].Instances[0].PublicIpAddress' \
  --output text
```

Lệnh này xuất ra địa chỉ public IP của web server. Trong tutorial này, "203.0.113.10" được dùng làm ví dụ.

Giờ bạn có thể mở URL này trong trình duyệt web: http://203.0.113.10

**Kết nối tới các instance bằng SSH**

Để kết nối tới web server:

```bash
ssh -i vpc-tutorial-key.pem ec2-user@203.0.113.10
```

Để kết nối tới database server, trước tiên bạn cần SSH vào web server, rồi từ đó vào database server:

```bash
# Get the private IP of the database server
aws ec2 describe-instances \
  --instance-ids i-0123456789abcdef1 \
  --query 'Reservations[0].Instances[0].PrivateIpAddress' \
  --output text
```

Lệnh này xuất ra địa chỉ private IP của database server. Trong tutorial này, "10.0.2.10" được dùng làm ví dụ.

```bash
# First SSH to web server, then to database server
ssh -i vpc-tutorial-key.pem -A ec2-user@203.0.113.10
ssh ec2-user@10.0.2.10
```

Điều này minh họa kiến trúc mạng bạn đã tạo: web server truy cập được công khai, còn database server chỉ truy cập được từ bên trong VPC.

**💡 Giải thích thêm**

- Nếu làm đúng từng lệnh trên trang này, bước SSH sẽ **không kết nối được**: security group của web server chỉ mở cổng 80 và 443, security group của database server chỉ mở 3306. Không quy tắc nào mở cổng 22. Muốn SSH, bạn phải thêm quy tắc inbound TCP 22 vào security group của web server (chỉ từ IP của bạn), và TCP 22 vào security group của database server với nguồn là security group của web server.

---

<a id="troubleshooting"></a>

## 10. Xử lý sự cố

**📘 Theo docs AWS**

Sau đây là một số vấn đề phổ biến bạn có thể gặp khi tạo VPC và cách giải quyết:

**CIDR block chồng lấn**

Nếu nhận lỗi về CIDR block chồng lấn, đảm bảo CIDR block của VPC và subnet không chồng lấn với các VPC hoặc subnet hiện có trong tài khoản.

**Lỗi quyền**

Nếu gặp lỗi quyền, xác minh IAM user hoặc role của bạn có các quyền cần thiết để tạo và quản lý tài nguyên VPC. Bạn có thể cần gắn policy `AmazonVPCFullAccess` hoặc tạo custom policy có các quyền cần thiết.

**Giới hạn tài nguyên**

Tài khoản AWS có các giới hạn mặc định về số VPC, subnet và tài nguyên khác bạn có thể tạo. Nếu chạm các giới hạn này, bạn có thể yêu cầu tăng qua AWS Support Center.

**Lỗi phụ thuộc khi dọn dẹp**

Khi dọn dẹp tài nguyên, bạn có thể gặp lỗi phụ thuộc nếu cố xóa tài nguyên sai thứ tự. Luôn xóa tài nguyên theo thứ tự ngược với lúc tạo, bắt đầu từ các tài nguyên phụ thuộc nhiều nhất.

---

<a id="clean-up-resources"></a>

## 11. Dọn dẹp tài nguyên

**📘 Theo docs AWS**

Khi không còn dùng VPC, bạn có thể dọn dẹp tài nguyên để tránh phát sinh chi phí. Xóa tài nguyên theo thứ tự ngược với lúc tạo để xử lý đúng các phụ thuộc.

**Terminate các EC2 instance**

```bash
aws ec2 terminate-instances --instance-ids i-0123456789abcdef0 i-0123456789abcdef1
aws ec2 wait instance-terminated --instance-ids i-0123456789abcdef0 i-0123456789abcdef1
```

**Xóa key pair**

```bash
aws ec2 delete-key-pair --key-name vpc-tutorial-key
rm vpc-tutorial-key.pem
```

**Xóa NAT Gateway**

```bash
aws ec2 delete-nat-gateway --nat-gateway-id nat-0123456789abcdef0
aws ec2 wait nat-gateway-deleted --nat-gateway-ids nat-0123456789abcdef0
```

**Release Elastic IP**

```bash
aws ec2 release-address --allocation-id eipalloc-0123456789abcdef0
```

**Xóa các security group**

```bash
aws ec2 delete-security-group --group-id sg-0123456789abcdef1
aws ec2 delete-security-group --group-id sg-0123456789abcdef0
```

**Xóa các route table**

Trước tiên, tìm các route table association ID:

```bash
aws ec2 describe-route-tables --route-table-id rtb-0123456789abcdef0
aws ec2 describe-route-tables --route-table-id rtb-0123456789abcdef1
```

Sau đó hủy liên kết các route table khỏi subnet (thay các association ID bằng ID trong output của bạn):

```bash
aws ec2 disassociate-route-table --association-id rtbassoc-0123456789abcdef0
aws ec2 disassociate-route-table --association-id rtbassoc-0123456789abcdef1
aws ec2 disassociate-route-table --association-id rtbassoc-0123456789abcdef2
aws ec2 disassociate-route-table --association-id rtbassoc-0123456789abcdef3
```

Sau đó xóa các route table:

```bash
aws ec2 delete-route-table --route-table-id rtb-0123456789abcdef1
aws ec2 delete-route-table --route-table-id rtb-0123456789abcdef0
```

**Tháo và xóa Internet Gateway**

```bash
aws ec2 detach-internet-gateway --internet-gateway-id igw-0123456789abcdef0 --vpc-id vpc-0123456789abcdef0
aws ec2 delete-internet-gateway --internet-gateway-id igw-0123456789abcdef0
```

**Xóa các subnet**

```bash
aws ec2 delete-subnet --subnet-id subnet-0123456789abcdef0
aws ec2 delete-subnet --subnet-id subnet-0123456789abcdef1
aws ec2 delete-subnet --subnet-id subnet-0123456789abcdef2
aws ec2 delete-subnet --subnet-id subnet-0123456789abcdef3
```

**Xóa VPC**

```bash
aws ec2 delete-vpc --vpc-id vpc-0123456789abcdef0
```

---

<a id="going-to-production"></a>

## 12. Đưa vào production

**📘 Theo docs AWS**

Tutorial này được thiết kế để giúp bạn học cách tạo VPC bằng AWS CLI. Với môi trường production, cân nhắc các best practice về bảo mật và kiến trúc sau:

1. **Security Group Rules**: Giới hạn inbound traffic theo các dải IP cụ thể thay vì cho phép traffic từ 0.0.0.0/0.
1. **High Availability**: Triển khai NAT Gateway ở mỗi Availability Zone có private subnet của bạn để loại bỏ các điểm lỗi đơn.
1. **Network ACLs**: Triển khai Network ACL làm lớp bảo mật bổ sung ngoài security group.
1. **VPC Flow Logs**: Bật VPC Flow Logs để giám sát và phân tích các mẫu network traffic.
1. **Resource Tagging**: Áp dụng chiến lược gắn tag toàn diện để quản lý tài nguyên tốt hơn.

Để biết thêm về xây dựng kiến trúc sẵn sàng cho production, xem [AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html) và [AWS Security Best Practices](https://aws.amazon.com/architecture/security-identity-compliance).

---

<a id="next-steps"></a>

## 13. Các bước tiếp theo

**📘 Theo docs AWS**

Giờ bạn đã tạo một VPC có public subnet và private subnet, bạn có thể:

1. [Khởi chạy EC2 instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/EC2_GetStarted.html) trong public subnet hoặc private subnet.
1. [Triển khai load balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-getting-started.html) để phân phối traffic trên nhiều instance.
1. [Thiết lập Auto Scaling group](https://docs.aws.amazon.com/autoscaling/ec2/userguide/get-started-with-ec2-auto-scaling.html) để có tính sẵn sàng cao và khả năng mở rộng.
1. [Cấu hình RDS database](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_GettingStarted.html) trong private subnet.
1. [Triển khai VPC peering](https://docs.aws.amazon.com/vpc/latest/peering/what-is-vpc-peering.html) để kết nối với các VPC khác.
1. [Thiết lập VPN connection](https://docs.aws.amazon.com/vpn/latest/s2svpn/SetUpVPNConnections.html) để kết nối VPC với mạng on-premises.
