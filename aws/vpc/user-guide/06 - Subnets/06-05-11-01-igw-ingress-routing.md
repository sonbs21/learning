# Route internet traffic to a single network interface

> Nguồn: **Amazon VPC User Guide — Route internet traffic to a single network interface**
> <https://docs.aws.amazon.com/vpc/latest/userguide/igw-ingress-routing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trước khi bắt đầu](#1-trước-khi-bắt-đầu)
2. [Cách tính năng này hoạt động](#2-cách-tính-năng-này-hoạt-động)
3. [Bước 1: Tạo VPC](#3-bước-1-tạo-vpc)
4. [Bước 2: Tạo và gắn internet gateway](#4-bước-2-tạo-và-gắn-internet-gateway)
5. [Bước 3: Tạo subnet cho instance đích](#5-bước-3-tạo-subnet-cho-instance-đích)
6. [Bước 4: Tạo route table cho subnet](#6-bước-4-tạo-route-table-cho-subnet)
7. [Bước 5: Tạo security group cho instance đích](#7-bước-5-tạo-security-group-cho-instance-đích)
8. [Bước 6: Khởi chạy EC2 instance đích](#8-bước-6-khởi-chạy-ec2-instance-đích)
9. [Bước 7: Tạo route table cho internet gateway](#9-bước-7-tạo-route-table-cho-internet-gateway)
10. [Bước 8: Liên kết route table với internet gateway](#10-bước-8-liên-kết-route-table-với-internet-gateway)
11. [Bước 9: Liên kết BYOIP pool với internet gateway](#11-bước-9-liên-kết-byoip-pool-với-internet-gateway)
12. [Bước 10: Thêm static route trỏ tới instance](#12-bước-10-thêm-static-route-trỏ-tới-instance)
13. [Bước 11: Cấu hình instance đích](#13-bước-11-cấu-hình-instance-đích)
14. [Bước 12: Cấu hình instance để xử lý traffic](#14-bước-12-cấu-hình-instance-để-xử-lý-traffic)
15. [Bước 13: Kiểm tra kết nối](#15-bước-13-kiểm-tra-kết-nối)
16. [Xử lý sự cố](#16-xử-lý-sự-cố)
17. [Tùy chọn nâng cao: Tích hợp Route Server để định tuyến động](#17-tùy-chọn-nâng-cao-tích-hợp-route-server-để-định-tuyến-động)
18. [Dọn dẹp](#18-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể định tuyến inbound internet traffic có đích là những pool địa chỉ public IP lớn tới một elastic network interface (ENI) duy nhất trong VPC.

Trước đây, internet gateway chỉ nhận traffic có đích là những địa chỉ public IP được liên kết trực tiếp với network interface trong VPC. Các instance type có giới hạn về số địa chỉ IP có thể liên kết với network interface, gây khó khăn cho các ngành như viễn thông và Internet of Things (IoT), vốn cần xử lý traffic cho các pool IP lớn hơn những giới hạn này.

Cách định tuyến này loại bỏ việc dịch địa chỉ phức tạp trên các kết nối inbound từ internet. Bạn có thể mang pool public IP của riêng mình (BYOIP) và cấu hình internet gateway của VPC để nhận và định tuyến traffic của cả pool tới một network interface duy nhất. Tính năng này đặc biệt hữu ích cho:

- **Viễn thông**: Quản lý các pool IP thuê bao lớn mà không tốn chi phí dịch địa chỉ
- **Ứng dụng IoT**: Gom traffic từ hàng nghìn địa chỉ IP của thiết bị
- **Mọi kịch bản**: Cần định tuyến traffic vượt quá giới hạn liên kết của ENI

Bạn có thể tích hợp cách định tuyến này với VPC Route Server để cập nhật route động khi failover.

**Lợi ích chính**

Cách định tuyến này mang lại các lợi ích sau:

- **Không cần dịch địa chỉ** - Định tuyến trực tiếp loại bỏ sự phức tạp của NAT
- **Vượt qua giới hạn ENI** - Xử lý các pool IP lớn hơn giới hạn liên kết của instance
- **Tối ưu cho ngành** - Xây dựng riêng cho yêu cầu của viễn thông và IoT
- **Failover động** - Tích hợp với Route Server để cập nhật tự động

**Phạm vi khả dụng**

Bạn có thể dùng tính năng này ở mọi AWS commercial Region, AWS China Region và AWS GovCloud Region.

**💡 Giải thích thêm**

- **BYOIP** (Bring Your Own IP): bạn mang dải public IP mình sở hữu vào AWS dùng, thay vì dùng IP của Amazon.
- Điểm mới: trước đây IP phải **gán vào** ENI thì traffic mới vào được. Ở đây chỉ cần một **route** trong route table của internet gateway, trỏ cả dải IP về một ENI.

---

<a id="before-you-begin"></a>

## 1. Trước khi bắt đầu

**📘 Theo docs AWS**

Trước khi bắt đầu tutorial này, đảm bảo bạn có:

1. **Một BYOIP pool**: Bạn phải đã mang dải địa chỉ IP của riêng mình vào AWS. Hoàn thành các bước trong [Bring your own IP addresses (BYOIP) in Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-byoip.html).
1. **Kiểm tra BYOIP pool**: Xác nhận pool đã sẵn sàng bằng cách chạy:

   ```bash
   aws ec2 describe-public-ipv4-pools --region us-east-1
   ```

   Tìm pool của bạn trong output và đảm bảo `PoolAddressRanges` có các địa chỉ `Available`.
1. **Quyền phù hợp**: Đảm bảo tài khoản AWS của bạn có quyền tạo tài nguyên VPC, EC2 instance và quản lý BYOIP pool.

---

<a id="how-this-feature-works"></a>

## 2. Cách tính năng này hoạt động

**📘 Theo docs AWS**

Phần này giải thích các khái niệm kỹ thuật đằng sau internet gateway ingress routing và cách traffic đi từ internet tới instance đích.

<a id="why-use-internet-gateway-ingress-routing"></a>

### 2.1. Vì sao dùng internet gateway ingress routing

Trước đây, bạn phải thực hiện dịch địa chỉ để gom traffic của số lượng lớn địa chỉ IP do giới hạn liên kết của ENI. Cải tiến này loại bỏ sự phức tạp đó bằng cách cho phép định tuyến trực tiếp BYOIP pool tới instance đích.

<a id="how-the-routing-works"></a>

### 2.2. Cách định tuyến hoạt động

Tính năng này chỉ hoạt động với các public IP CIDR bạn mang vào AWS theo quy trình BYOIP. Quy trình BYOIP đảm bảo tài khoản của bạn sở hữu public IP CIDR đó. Khi đã có BYOIP public CIDR:

1. Bạn liên kết public IP address pool này với một route table của internet gateway. Internet gateway phải đã được liên kết với một VPC. Liên kết này cho phép VPC nhận traffic có đích là IP CIDR đó. Đảm bảo internet gateway có một route table riêng, không dùng chung với subnet nào.
1. Khi đã liên kết BYOIP pool với route table của internet gateway, bạn có thể nhập vào route table đó một route có destination bằng IP CIDR hoặc một tập con của nó. Target của route này là ENI mà bạn muốn định tuyến traffic tới.
1. Khi traffic có đích là BYOIP CIDR của bạn đi vào AWS, AWS xem route table của internet gateway và theo đó định tuyến traffic tới VPC liên quan.
1. Bên trong VPC, internet gateway định tuyến traffic tới ENI đích.
1. Đích (một elastic network interface liên kết với workload của bạn) xử lý traffic.

**Best practice**

- **Giữ các route table tách biệt**: Route table của internet gateway phải dành riêng cho internet gateway. Đừng liên kết route table này với subnet nào của VPC. Dùng các route table riêng cho định tuyến của subnet.
- **Đừng gán trực tiếp BYOIP IP**: Đừng liên kết trực tiếp các địa chỉ public IP từ BYOIP pool với EC2 instance hay network interface. Tính năng internet gateway ingress routing định tuyến traffic tới instance mà không cần liên kết IP trực tiếp.

> **Quan trọng**
>
> Nếu bạn dùng [VPC Block Public Access (BPA)](../09%20-%20Security/09-09-00-security-vpc-bpa.md), khi BPA được bật, nó sẽ chặn traffic tới các subnet dùng ingress routing, kể cả khi bạn đã đặt một BPA exclusion ở cấp subnet. Exclusion ở cấp subnet không có tác dụng với ingress routing. Để cho phép traffic ingress routing khi BPA đang bật:
>
> - Tắt hoàn toàn BPA, hoặc
> - Dùng exclusion ở cấp VPC

---

<a id="step-1-create-a-vpc"></a>

## 3. Bước 1: Tạo VPC

**📘 Theo docs AWS**

Hoàn thành bước này để tạo VPC chứa instance đích và internet gateway.

> **Lưu ý**
>
> Đảm bảo bạn chưa chạm giới hạn quota VPC. Để biết thêm thông tin, xem [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

**AWS console**

1. Mở [Amazon VPC console](https://console.aws.amazon.com/vpc).
1. Trên VPC dashboard, chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC only**.
1. Với **Name tag**, nhập tên cho VPC (ví dụ **IGW-Ingress-VPC**).
1. Với **IPv4 CIDR block**, nhập một CIDR block (ví dụ **10.0.0.0/16**).
1. Chọn **Create VPC**.

**AWS CLI**

```bash
aws ec2 create-vpc --cidr-block 10.0.0.0/16 --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=IGW-Ingress-VPC}]' --region us-east-1
```

---

<a id="step-2-create-and-attach-an-internet-gateway"></a>

## 4. Bước 2: Tạo và gắn internet gateway

**📘 Theo docs AWS**

Hoàn thành bước này để tạo internet gateway và gắn nó vào VPC nhằm bật kết nối internet.

**AWS console**

1. Mở [Amazon VPC console](https://console.aws.amazon.com/vpc).
1. Trong VPC console, chọn **Internet gateways**.
1. Chọn **Create internet gateway**.
1. Với **Name tag**, nhập tên cho internet gateway (ví dụ **IGW-Ingress-Gateway**).
1. Chọn **Create internet gateway**.
1. Chọn internet gateway rồi chọn **Actions**, **Attach to VPC**.
1. Chọn VPC rồi chọn **Attach internet gateway**.

**AWS CLI**

```bash
aws ec2 create-internet-gateway --tag-specifications 'ResourceType=internet-gateway,Tags=[{Key=Name,Value=IGW-Ingress-Gateway}]' --region us-east-1

aws ec2 attach-internet-gateway --internet-gateway-id igw-0123456789abcdef0 --vpc-id vpc-0123456789abcdef0 --region us-east-1
```

**Lưu ý**: Thay các ID tài nguyên bằng ID thực tế từ bước trước.

---

<a id="step-3-create-a-subnet"></a>

## 5. Bước 3: Tạo subnet cho instance đích

**📘 Theo docs AWS**

Hoàn thành bước này để tạo subnet nơi instance đích sẽ được triển khai.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Subnets**.
1. Chọn **Create subnet**.
1. Ở **VPC ID**, chọn VPC của bạn.
1. Với **Subnet name**, nhập một tên (ví dụ **Target-Subnet**).
1. Với **Availability Zone**, bạn có thể chọn một Zone cho subnet, hoặc để mặc định **No Preference** để AWS chọn giúp.
1. Với **IPv4 CIDR block**, chọn **Manual input** rồi nhập một CIDR block (ví dụ **10.0.1.0/24**).
1. Chọn **Create subnet**.

**AWS CLI**

```bash
aws ec2 create-subnet \
    --vpc-id vpc-0123456789abcdef0 \
    --cidr-block 10.0.1.0/24 \
    --tag-specifications 'ResourceType=subnet,Tags=[{Key=Name,Value=Target-Subnet}]' \
    --region us-east-1
```

---

<a id="step-4-create-a-route-table-for-the-subnet"></a>

## 6. Bước 4: Tạo route table cho subnet

**📘 Theo docs AWS**

Hoàn thành bước này để tạo route table cho subnet và liên kết nó với subnet.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Route tables**.
1. Chọn **Create route table**.
1. Với **Name**, nhập tên cho route table (ví dụ **Target-Subnet-Route-Table**).
1. Với **VPC**, chọn VPC của bạn.
1. Chọn **Create route table**.
1. Chọn route table rồi chọn **Actions**, **Edit subnet associations**.
1. Chọn subnet rồi chọn **Save associations**.

**AWS CLI**

```bash
aws ec2 create-route-table \
    --vpc-id vpc-0123456789abcdef0 \
    --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=Target-Subnet-Route-Table}]' \
    --region us-east-1

aws ec2 associate-route-table \
    --route-table-id rtb-0987654321fedcba0 \
    --subnet-id subnet-0123456789abcdef0 \
    --region us-east-1
```

---

<a id="step-5-create-a-security-group"></a>

## 7. Bước 5: Tạo security group cho instance đích

**📘 Theo docs AWS**

Hoàn thành bước này để tạo security group kiểm soát truy cập mạng tới instance đích.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Security Groups**.
1. Chọn **Create security group**.
1. Với **Security group name**, nhập một tên (ví dụ **IGW-Target-SG**).
1. Với **Description**, nhập **Security group for IGW ingress routing target instance**.
1. Với **VPC**, chọn VPC của bạn.
1. Để thêm inbound rule, chọn **Inbound rules**. Với mỗi quy tắc, chọn **Add rule** và chỉ định:
   - **Type**: All ICMP - IPv4, **Source**: 0.0.0.0/0 (để thử ping).
   - **Type**: SSH, **Port**: 22, **Source**: 0.0.0.0/0 (cho EC2 Instance Connect).

   > **Lưu ý**
   >
   > Security group này mở cổng SSH cho toàn bộ internet traffic để phục vụ tutorial. Tutorial này chỉ nhằm mục đích học tập và không nên cấu hình cho môi trường production. Trong production, hãy giới hạn truy cập SSH cho những dải IP cụ thể.
1. Chọn **Create security group**.

**AWS CLI**

```bash
aws ec2 create-security-group \
    --group-name IGW-Target-SG \
    --description "Security group for IGW ingress routing target instance" \
    --vpc-id vpc-0123456789abcdef0 \
    --region us-east-1

aws ec2 authorize-security-group-ingress \
    --group-id sg-0123456789abcdef0 \
    --protocol icmp \
    --port -1 \
    --cidr 0.0.0.0/0 \
    --region us-east-1

aws ec2 authorize-security-group-ingress \
    --group-id sg-0123456789abcdef0 \
    --protocol tcp \
    --port 22 \
    --cidr 0.0.0.0/0 \
    --region us-east-1
```

---

<a id="step-6-launch-an-ec2-instance"></a>

## 8. Bước 6: Khởi chạy EC2 instance đích

**📘 Theo docs AWS**

Hoàn thành bước này để khởi chạy EC2 instance sẽ nhận traffic từ BYOIP pool.

**AWS console**

1. Mở [Amazon EC2 console](https://console.aws.amazon.com/ec2).
1. Chọn **Launch instance**.
1. Với **Name**, nhập tên cho instance (ví dụ **IGW-Target-Instance**).
1. Với **Application and OS Images (Amazon Machine Image)**, chọn **Amazon Linux 2023 AMI**.
1. Với **Instance type**, chọn **t2.micro** (đủ điều kiện free tier).
1. Với **Key pair (login)**, chọn một key pair đang có hoặc tạo mới.
1. Với **Network settings**, chọn **Edit** và cấu hình:
   - **VPC**: Chọn VPC của bạn
   - **Subnet**: Chọn subnet của bạn
   - **Auto-assign public IP**: Enable
   - **Firewall (security groups)**: Chọn security group đang có và chọn security group của bạn
1. Chọn **Launch instance**.
1. **Quan trọng**: Sau khi khởi chạy, vào chi tiết instance và ghi lại **Network interface ID** (bắt đầu bằng "eni-") - bạn sẽ cần nó ở Bước 10.

**AWS CLI**

```bash
aws ec2 run-instances \
    --image-id ami-0abcdef1234567890 \
    --count 1 \
    --instance-type t2.micro \
    --key-name your-key-pair \
    --security-group-ids sg-0123456789abcdef0 \
    --subnet-id subnet-0123456789abcdef0 \
    --associate-public-ip-address \
    --tag-specifications 'ResourceType=instance,Tags=[{Key=Name,Value=IGW-Target-Instance}]' \
    --region us-east-1
```

**Tìm ENI ID trong console:**

1. Trong EC2 console, chọn instance.
1. Vào tab **Networking**.
1. Ghi lại **Network interface ID** (ví dụ `eni-0abcdef1234567890`).

**Tìm ENI ID bằng AWS CLI:**

```bash
aws ec2 describe-instances --instance-ids i-0123456789abcdef0 --query 'Reservations[0].Instances[0].NetworkInterfaces[0].NetworkInterfaceId' --output text --region us-east-1
```

---

<a id="step-7-create-a-route-table-for-the-internet-gateway"></a>

## 9. Bước 7: Tạo route table cho internet gateway

**📘 Theo docs AWS**

Hoàn thành bước này để tạo một route table dành riêng cho internet gateway, xử lý ingress routing.

**AWS console**

1. Trong VPC console, chọn **Route tables**.
1. Chọn **Create route table**.
1. Với **Name**, nhập tên cho route table (ví dụ **IGW-Ingress-Route-Table**).
1. Với **VPC**, chọn VPC của bạn.
1. Chọn **Create route table**.
1. Chọn route table rồi chọn tab **Edge associations**.
1. Chọn **Edit edge associations**.
1. Chọn internet gateway rồi chọn **Save changes**.

**AWS CLI**

```bash
aws ec2 create-route-table \
    --vpc-id vpc-0123456789abcdef0 \
    --tag-specifications 'ResourceType=route-table,Tags=[{Key=Name,Value=IGW-Ingress-Route-Table}]' \
    --region us-east-1
```

---

<a id="step-8-associate-the-route-table-with-the-internet-gateway"></a>

## 10. Bước 8: Liên kết route table với internet gateway

**📘 Theo docs AWS**

Hoàn thành bước này để liên kết route table với internet gateway nhằm bật chức năng ingress routing.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Route tables**, rồi chọn route table bạn đã tạo.
1. Từ tab **Edge associations**, chọn **Edit edge associations**.
1. Tích checkbox của internet gateway.
1. Chọn **Save changes**.

**AWS CLI**

```bash
aws ec2 associate-route-table \
    --route-table-id rtb-0123456789abcdef0 \
    --gateway-id igw-0123456789abcdef0 \
    --region us-east-1
```

---

<a id="step-9-associate-your-byoip-pool-with-the-internet-gateway"></a>

## 11. Bước 9: Liên kết BYOIP pool với internet gateway

**📘 Theo docs AWS**

Hoàn thành bước này để liên kết BYOIP pool với route table của internet gateway, cho phép VPC nhận traffic của dải IP của bạn.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Route tables**, rồi chọn route table của internet gateway mà bạn đã tạo.
1. Chọn tab **IPv4 pool associations**.
1. Chọn nút **Edit associations**.
1. Chọn BYOIP pool (ví dụ `pool-12345678901234567`).
1. Chọn nút **Save associations**.

**AWS CLI**

```bash
aws ec2 associate-route-table \
    --route-table-id rtb-0123456789abcdef0 \
    --public-ipv4-pool pool-12345678901234567 \
    --region us-east-1
```

**Lưu ý**: Thay `rtb-0123456789abcdef0` bằng ID route table của internet gateway và `pool-12345678901234567` bằng ID BYOIP pool của bạn.

---

<a id="step-10-add-static-route-to-target-your-instance"></a>

## 12. Bước 10: Thêm static route trỏ tới instance

**📘 Theo docs AWS**

Hoàn thành bước này để thêm một route chuyển traffic từ dải BYOIP tới network interface của instance đích.

**AWS console**

1. Trong navigation pane của VPC console, chọn **Route tables**, rồi chọn route table của internet gateway mà bạn đã tạo.
1. Chọn **Actions**, **Edit routes**.
1. Chọn **Add route**.
1. Với **Destination**, nhập BYOIP CIDR hoặc một tập con (ví dụ **203.0.113.0/24**). Prefix phải nằm trong khoảng /23 đến /28.
1. Với **Target**, chọn **Network interface** rồi nhập ENI ID của instance (ví dụ `eni-0abcdef1234567890`).
1. Chọn **Save changes**.

**AWS CLI**

```bash
aws ec2 create-route \
    --route-table-id rtb-0123456789abcdef0 \
    --destination-cidr-block 203.0.113.0/24 \
    --network-interface-id eni-0abcdef1234567890 \
    --region us-east-1
```

---

<a id="step-11-configure-the-target-instance"></a>

## 13. Bước 11: Cấu hình instance đích

**📘 Theo docs AWS**

Hoàn thành bước này để cấu hình instance đích xử lý đúng traffic có đích là các địa chỉ BYOIP.

**Quan trọng**: Hoàn thành bước cấu hình instance này trước khi kiểm tra kết nối (Bước 12). Instance phải được cấu hình để phản hồi cho các địa chỉ BYOIP thì ingress routing mới hoạt động đúng.

**AWS console**

1. Kết nối tới instance đích bằng EC2 Instance Connect:
   - Trong EC2 console, chọn instance.
   - Chọn **Actions** > **Connect**.
   - Chọn tab **EC2 Instance Connect**.
   - Chọn **Connect**.
1. Thêm địa chỉ BYOIP IP cụ thể vào interface của instance:

   Trước tiên, tìm tên network interface:

   ```bash
   ip link show
   ```

   Sau đó thêm địa chỉ IP (thay `203.0.113.10` bằng một IP trong dải BYOIP của bạn):

   ```bash
   sudo ip addr add 203.0.113.10/32 dev eth0
   ```

   **Lưu ý**: Thay `203.0.113.10` bằng bất kỳ địa chỉ IP nào trong dải BYOIP mà bạn muốn thử. Tên interface có thể là `eth0`, `ens5` hoặc tương tự, tùy instance type.
1. Trong EC2 console, tắt source/destination check:
   - Chọn instance.
   - Vào tab **Networking**, chọn network interface.
   - Chọn **Actions**, **Change source/dest check**, **Disable**.

**AWS CLI**

```bash
aws ec2 modify-network-interface-attribute \
    --network-interface-id eni-0abcdef1234567890 \
    --no-source-dest-check \
    --region us-east-1
```

**💡 Giải thích thêm**

- Bản gốc nhắc "kiểm tra kết nối (Bước 12)", nhưng theo đúng số thứ tự trên trang thì kiểm tra kết nối là **Bước 13**.
- Bước 11 và Bước 12 trong bản gốc gần như trùng nội dung (thêm IP vào interface và tắt source/destination check), chỉ khác tên interface trong ví dụ (`eth0` và `ens5`).

---

<a id="step-12-configure-instance-for-traffic-handling"></a>

## 14. Bước 12: Cấu hình instance để xử lý traffic

**📘 Theo docs AWS**

Hoàn thành bước này để thêm các địa chỉ BYOIP vào instance và tắt source/destination check, để traffic được xử lý đúng.

**AWS console**

1. Kết nối tới instance đích bằng EC2 Instance Connect:
   - Trong EC2 console, chọn instance.
   - Chọn **Actions** > **Connect**.
   - Chọn tab **EC2 Instance Connect**.
   - Chọn **Connect**.
1. Thêm địa chỉ BYOIP IP cụ thể vào interface của instance:

   Trước tiên, tìm tên network interface:

   ```bash
   ip link show
   ```

   Sau đó thêm địa chỉ IP (thay `ens5` bằng tên interface thực tế của bạn):

   ```bash
   sudo ip addr add 203.0.113.10/32 dev ens5
   ```

   **Lưu ý**: Thay `203.0.113.10` bằng bất kỳ địa chỉ IP nào trong dải BYOIP mà bạn muốn thử. Tên interface có thể là `eth0`, `ens5` hoặc tương tự, tùy instance type.
1. Trong EC2 console, tắt source/destination check:
   - Chọn instance.
   - Vào tab **Networking**, chọn network interface.
   - Chọn **Actions**, **Change source/dest check**, **Disable**.

**AWS CLI**

```bash
aws ec2 modify-network-interface-attribute \
    --network-interface-id eni-0abcdef1234567890 \
    --no-source-dest-check \
    --region us-east-1
```

---

<a id="step-13-test-connectivity"></a>

## 15. Bước 13: Kiểm tra kết nối

**📘 Theo docs AWS**

Hoàn thành bước này để xác nhận internet traffic được định tuyến đúng tới instance đích qua các địa chỉ BYOIP.

1. Trên instance đích, theo dõi traffic đi vào bằng tcpdump:

   ```bash
   sudo tcpdump -i any icmp
   ```

1. Từ một terminal hoặc máy tính khác, kiểm tra kết nối tới địa chỉ BYOIP IP:

   ```bash
   ping 203.0.113.10
   ```

1. Kết quả mong đợi:
   - Ping thành công và hiển thị phản hồi từ địa chỉ BYOIP IP của bạn.
   - tcpdump hiển thị các gói tin đi vào cho địa chỉ BYOIP, tương tự như:

     ```
     12:34:56.789012 IP 203.0.113.100 > 203.0.113.10: ICMP echo request, id 1234, seq 1, length 64
     12:34:56.789123 IP 203.0.113.10 > 203.0.113.100: ICMP echo reply, id 1234, seq 1, length 64
     ```

   - Traffic hiển thị là đến từ các địa chỉ IP bên ngoài, chứng tỏ internet gateway ingress routing đang chuyển internet traffic tới instance của bạn.

---

<a id="troubleshooting"></a>

## 16. Xử lý sự cố

**📘 Theo docs AWS**

Dùng phần này để giải quyết các vấn đề thường gặp khi thiết lập internet gateway ingress routing.

**Traffic không tới được instance**

- Kiểm tra route table có đúng ENI ID làm target.
- Xác nhận BYOIP pool đã được liên kết với route table của internet gateway.
- Kiểm tra source/destination check đã tắt trên instance.
- Đảm bảo security group cho phép loại traffic bạn đang thử.

**Tạo route thất bại**

- Kiểm tra BYOIP pool đã được liên kết đúng với route table.
- Xác nhận destination CIDR nằm trong dải BYOIP của bạn.
- Kiểm tra ENI đích có tồn tại và được gắn vào một instance đang chạy.
- Đảm bảo BYOIP prefix nằm trong khoảng /23 đến /28 (prefix ngoài khoảng này không được hỗ trợ).

**Ping/kết nối thất bại**

- Kiểm tra các địa chỉ IP đã được thêm vào interface của instance.
- Kiểm tra security group cho phép ICMP (cho ping) hoặc các cổng liên quan.
- Xác nhận instance đang ở trạng thái running.
- Thử từ nhiều vị trí bên ngoài.

---

<a id="advanced-option-route-server-integration"></a>

## 17. Tùy chọn nâng cao: Tích hợp Route Server để định tuyến động

**📘 Theo docs AWS**

Với môi trường cần failover tự động, tính năng này tích hợp với VPC Route Server để:

- **Cập nhật route động** khi instance gặp sự cố.
- **Loại bỏ can thiệp thủ công** trong quản lý route.
- **Mang lại tính sẵn sàng cấp doanh nghiệp** cho các workload trọng yếu.

Điều này đặc biệt quan trọng cho các use case viễn thông và IoT, nơi tính sẵn sàng cao là thiết yếu.

> **Lưu ý**
>
> Khi dùng Route Server với nhiều BGP peer, lưu ý rằng tối đa 32 BGP peer có thể quảng bá cùng một prefix tới cùng một route table bằng route server.

Với môi trường cần định tuyến động, failover tự động và phân phối tải trên nhiều instance, hãy cân nhắc tích hợp với AWS Route Server. Route Server cho phép định tuyến động dựa trên BGP thay cho static route, mang lại:

- **Quảng bá route động** từ các instance qua BGP.
- **Failover tự động** giữa nhiều instance đích.
- **Phân phối tải** trên nhiều endpoint.
- **Quản lý route tập trung** qua giao thức BGP.

Đây là một use case quan trọng cho các triển khai doanh nghiệp cần tính sẵn sàng cao và khả năng định tuyến động. Để xem hướng dẫn thiết lập Route Server chi tiết, xem [tài liệu AWS Route Server](06-05-11-02-00-dynamic-routing-route-server.md).

---

<a id="clean-up"></a>

## 18. Dọn dẹp

**📘 Theo docs AWS**

Để tránh phát sinh phí tiếp, hãy xóa các tài nguyên bạn đã tạo trong tutorial này:

<a id="step-1-terminate-ec2-instance"></a>

### 18.1. Bước 1: Terminate EC2 instance

Hoàn thành bước này để terminate EC2 instance và ngừng phát sinh phí tài nguyên compute.

**AWS console**

1. Mở [Amazon EC2 console](https://console.aws.amazon.com/ec2).
1. Trong navigation pane của EC2 console, chọn **Instances**.
1. Chọn instance rồi chọn **Instance state**, **Terminate instance**.
1. Chọn **Terminate** để xác nhận.

**AWS CLI**

```bash
aws ec2 terminate-instances --instance-ids i-0123456789abcdef0 --region us-east-1
```

<a id="step-2-detach-internet-gateway-from-vpc"></a>

### 18.2. Bước 2: Tháo internet gateway khỏi VPC

Hoàn thành bước này để tháo internet gateway khỏi VPC và xóa nó.

**AWS console**

1. Mở [Amazon VPC console](https://console.aws.amazon.com/vpc).
1. Trong navigation pane của VPC console, chọn **Internet gateways**.
1. Chọn internet gateway rồi chọn **Actions**, **Detach from VPC**.
1. Chọn **Detach internet gateway**.
1. Sau khi tháo, chọn **Actions**, **Delete internet gateway**.
1. Chọn **Delete internet gateway**.

**AWS CLI**

```bash
aws ec2 detach-internet-gateway --internet-gateway-id igw-0123456789abcdef0 --vpc-id vpc-0123456789abcdef0 --region us-east-1

aws ec2 delete-internet-gateway --internet-gateway-id igw-0123456789abcdef0 --region us-east-1
```

<a id="step-3-delete-vpc"></a>

### 18.3. Bước 3: Xóa VPC

Hoàn thành bước này để xóa VPC và mọi tài nguyên liên kết, kết thúc quá trình dọn dẹp.

**AWS console**

1. Trong VPC console, chọn **Your VPCs**.
1. Chọn VPC rồi chọn **Actions**, **Delete VPC**.
1. Nhập **delete** để xác nhận rồi chọn **Delete**.

**AWS CLI**

```bash
aws ec2 delete-vpc --vpc-id vpc-0123456789abcdef0 --region us-east-1
```

> **Lưu ý**
>
> Việc xóa VPC cũng xóa các subnet, route table và security group liên kết.

> **Lưu ý**
>
> BYOIP pool của bạn vẫn còn để dùng sau này và không bị xóa trong quá trình dọn dẹp này.
