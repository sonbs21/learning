# Enable private resources to communicate outside the VPC

> Nguồn: **Amazon VPC User Guide — Enable private resources to communicate outside the VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/work-with-nat-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo VPC cho NAT instance](#1-tạo-vpc-cho-nat-instance)
2. [Tạo security group cho NAT instance](#2-tạo-security-group-cho-nat-instance)
3. [Tạo NAT AMI](#3-tạo-nat-ami)
4. [Khởi chạy NAT instance](#4-khởi-chạy-nat-instance)
5. [Tắt source/destination check](#5-tắt-sourcedestination-check)
6. [Cập nhật route table](#6-cập-nhật-route-table)
7. [Kiểm tra NAT instance](#7-kiểm-tra-nat-instance)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này mô tả cách tạo và làm việc với NAT instance để cho phép các tài nguyên trong private subnet giao tiếp ra bên ngoài virtual private cloud.

---

<a id="create-vpc-subnets"></a>

## 1. Tạo VPC cho NAT instance

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC có một public subnet và một private subnet.

**Tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. Với **Name tag auto-generation**, nhập tên cho VPC.
1. Để cấu hình các subnet, làm như sau:
   1. Với **Number of Availability Zones**, chọn **1** hoặc **2**, tùy nhu cầu.
   1. Với **Number of public subnets**, đảm bảo bạn có một public subnet cho mỗi Availability Zone.
   1. Với **Number of private subnets**, đảm bảo bạn có một private subnet cho mỗi Availability Zone.
1. Chọn **Create VPC**.

---

<a id="NATSG"></a>

## 2. Tạo security group cho NAT instance

**📘 Theo docs AWS**

Tạo một security group với các quy tắc mô tả trong bảng sau. Các quy tắc này cho phép NAT instance nhận traffic hướng ra internet từ các instance trong private subnet, cũng như SSH traffic từ mạng của bạn. NAT instance cũng có thể gửi traffic ra internet, giúp các instance trong private subnet nhận được các bản cập nhật phần mềm.

Sau đây là các quy tắc inbound được khuyến nghị.

| Source | Protocol | Port range | Ghi chú |
| --- | --- | --- | --- |
| *CIDR của private subnet* | TCP | 80 | Cho phép inbound HTTP traffic từ các server trong private subnet |
| *CIDR của private subnet* | TCP | 443 | Cho phép inbound HTTPS traffic từ các server trong private subnet |
| *Dải địa chỉ public IP của mạng của bạn* | TCP | 22 | Cho phép inbound SSH tới NAT instance từ mạng của bạn (qua internet gateway) |

Sau đây là các quy tắc outbound được khuyến nghị.

| Destination | Protocol | Port range | Ghi chú |
| --- | --- | --- | --- |
| 0.0.0.0/0 | TCP | 80 | Cho phép outbound HTTP ra internet |
| 0.0.0.0/0 | TCP | 443 | Cho phép outbound HTTPS ra internet |

**Tạo security group**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn **Create security group**.
1. Nhập tên và mô tả cho security group.
1. Với **VPC**, chọn ID của VPC dành cho NAT instance.
1. Thêm các quy tắc cho inbound traffic ở **Inbound rules** như sau:
   1. Chọn **Add rule**. Chọn **HTTP** cho **Type** và nhập dải địa chỉ IP của private subnet cho **Source**.
   1. Chọn **Add rule**. Chọn **HTTPS** cho **Type** và nhập dải địa chỉ IP của private subnet cho **Source**.
   1. Chọn **Add rule**. Chọn **SSH** cho **Type** và nhập dải địa chỉ IP của mạng của bạn cho **Source**.
1. Thêm các quy tắc cho outbound traffic ở **Outbound rules** như sau:
   1. Chọn **Add rule**. Chọn **HTTP** cho **Type** và nhập 0.0.0.0/0 cho **Destination**.
   1. Chọn **Add rule**. Chọn **HTTPS** cho **Type** và nhập 0.0.0.0/0 cho **Destination**.
1. Chọn **Create security group**.

Để biết thêm thông tin, xem [Security groups](../09%20-%20Security/09-05-00-vpc-security-groups.md).

---

<a id="create-nat-ami"></a>

## 3. Tạo NAT AMI

**📘 Theo docs AWS**

NAT AMI được cấu hình để chạy NAT trên một EC2 instance. Bạn phải tạo một NAT AMI rồi khởi chạy NAT instance bằng NAT AMI đó.

Nếu định dùng hệ điều hành khác Amazon Linux cho NAT AMI, hãy tham khảo tài liệu của hệ điều hành đó để biết cách cấu hình NAT. Nhớ lưu các thiết lập này để chúng vẫn còn sau khi instance khởi động lại.

**Tạo NAT AMI cho Amazon Linux**

1. Khởi chạy một EC2 instance chạy AL2023 hoặc Amazon Linux 2. Nhớ chỉ định security group bạn đã tạo cho NAT instance.
1. Kết nối tới instance và chạy các lệnh sau trên instance để bật iptables.

   ```
   sudo yum install iptables-services -y
   sudo systemctl enable iptables
   sudo systemctl start iptables
   ```

1. Làm như sau trên instance để bật IP forwarding sao cho vẫn còn sau khi khởi động lại:
   1. Dùng một text editor, chẳng hạn **nano** hoặc **vim**, tạo file cấu hình sau: `/etc/sysctl.d/custom-ip-forwarding.conf`.
   1. Thêm dòng sau vào file cấu hình.

      ```
      net.ipv4.ip_forward=1
      ```

   1. Lưu file cấu hình và thoát text editor.
   1. Chạy lệnh sau để áp dụng file cấu hình.

      ```
      sudo sysctl -p /etc/sysctl.d/custom-ip-forwarding.conf
      ```

1. Chạy lệnh sau trên instance, và ghi lại tên của primary network interface. Bạn sẽ cần thông tin này cho bước tiếp theo.

   ```
   netstat -i
   ```

   Trong output ví dụ sau, `docker0` là một network interface do docker tạo, `eth0` là primary network interface, và `lo` là loopback interface.

   ```
   Iface      MTU    RX-OK RX-ERR RX-DRP RX-OVR    TX-OK TX-ERR TX-DRP TX-OVR Flg
   docker0   1500        0      0      0 0             0      0      0      0 BMU
   eth0      9001  7276052      0      0 0       5364991      0      0      0 BMRU
   lo       65536   538857      0      0 0        538857      0      0      0 LRU
   ```

   Trong output ví dụ sau, primary network interface là `enX0`.

   ```
   Iface      MTU    RX-OK RX-ERR RX-DRP RX-OVR    TX-OK TX-ERR TX-DRP TX-OVR Flg
   enX0      9001     1076      0      0 0          1247      0      0      0 BMRU
   lo       65536       24      0      0 0            24      0      0      0 LRU
   ```

   Trong output ví dụ sau, primary network interface là `ens5`.

   ```
   Iface      MTU    RX-OK RX-ERR RX-DRP RX-OVR    TX-OK TX-ERR TX-DRP TX-OVR Flg
   ens5      9001    14036      0      0 0          2116      0      0      0 BMRU
   lo       65536       12      0      0 0            12      0      0      0 LRU
   ```

1. Chạy các lệnh sau trên instance để cấu hình NAT. Nếu primary network interface không phải `eth0`, thay *eth0* bằng primary network interface bạn đã ghi lại ở bước trước.

   ```
   sudo /sbin/iptables -t nat -A POSTROUTING -o eth0 -j MASQUERADE
   sudo /sbin/iptables -F FORWARD
   sudo service iptables save
   ```

1. Tạo NAT AMI từ EC2 instance. Để biết thêm thông tin, xem [Create a Linux AMI from an instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/creating-an-ami-ebs.html#how-to-create-ebs-ami) trong *Amazon EC2 User Guide*.

---

<a id="NATInstance"></a>

## 4. Khởi chạy NAT instance

**📘 Theo docs AWS**

Dùng quy trình sau để khởi chạy NAT instance với VPC, security group và NAT AMI bạn đã tạo.

**Khởi chạy NAT instance**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trên dashboard, chọn **Launch instance**.
1. Với **Name**, nhập tên cho NAT instance.
1. Với **Application and OS Images**, chọn NAT AMI của bạn (chọn **Browse more AMIs**, **My AMIs**).
1. Với **Instance type**, chọn một instance type cung cấp đủ tài nguyên tính toán, bộ nhớ và lưu trữ mà NAT instance cần.
1. Với **Key pair**, chọn một key pair đang có hoặc chọn **Create new key pair**.
1. Với **Network settings**, làm như sau:
   1. Chọn **Edit**.
   1. Với **VPC**, chọn VPC bạn đã tạo.
   1. Với **Subnet**, chọn public subnet bạn đã tạo.
   1. Với **Auto-assign public IP**, chọn **Enable**. Hoặc, sau khi khởi chạy NAT instance, cấp phát một địa chỉ Elastic IP và gán nó cho NAT instance.
   1. Với **Firewall**, chọn **Select existing security group** rồi chọn security group bạn đã tạo.
1. Chọn **Launch instance**. Chọn instance ID để mở trang chi tiết instance. Chờ trạng thái instance chuyển thành **Running** và các status check thành công.
1. Tắt source/destination check cho NAT instance (xem [5. Tắt source/destination check](#EIP_Disable_SrcDestCheck)).
1. Cập nhật route table để gửi traffic tới NAT instance (xem [6. Cập nhật route table](#nat-routing-table)).

---

<a id="EIP_Disable_SrcDestCheck"></a>

## 5. Tắt source/destination check

**📘 Theo docs AWS**

Mặc định, mỗi EC2 instance thực hiện source/destination check. Điều này nghĩa là instance phải là nguồn hoặc đích của mọi traffic nó gửi hoặc nhận. Tuy nhiên, NAT instance phải có khả năng gửi và nhận traffic khi nguồn hoặc đích không phải chính nó. Do đó, bạn phải tắt source/destination check trên NAT instance.

**Tắt source/destination check**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trong navigation pane, chọn **Instances**.
1. Chọn NAT instance.
1. Chọn **Actions**, **Networking**, **Change source/destination check**.
1. Với **Source/destination checking**, chọn **Stop**.
1. Chọn **Save**.
1. Nếu NAT instance có secondary network interface, chọn nó từ **Network interfaces** ở tab **Networking**. Chọn interface ID để vào trang network interfaces. Chọn **Actions**, **Change source/dest. check**, bỏ chọn **Enable**, rồi chọn **Save**.

---

<a id="nat-routing-table"></a>

## 6. Cập nhật route table

**📘 Theo docs AWS**

Route table của private subnet phải có một route gửi internet traffic tới NAT instance.

**Cập nhật route table**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**.
1. Chọn route table của private subnet.
1. Ở tab **Routes**, chọn **Edit routes** rồi chọn **Add route**.
1. Nhập 0.0.0.0/0 cho **Destination** và instance ID của NAT instance cho **Target**.
1. Chọn **Save changes**.

Để biết thêm thông tin, xem [Configure route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md).

---

<a id="nat-test-configuration"></a>

## 7. Kiểm tra NAT instance

**📘 Theo docs AWS**

Sau khi đã khởi chạy NAT instance và hoàn thành các bước cấu hình ở trên, bạn có thể kiểm tra một instance trong private subnet có truy cập được internet qua NAT instance không, bằng cách dùng NAT instance làm bastion server.

<a id="nat-test-security"></a>

### 7.1. Bước 1: Cập nhật security group của NAT instance

Để cho phép các instance trong private subnet gửi ping traffic tới NAT instance, thêm quy tắc cho phép inbound và outbound ICMP traffic. Để NAT instance làm được bastion server, thêm quy tắc cho phép outbound SSH traffic tới private subnet.

**Cập nhật security group của NAT instance**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Tích checkbox của security group liên kết với NAT instance.
1. Ở tab **Inbound rules**, chọn **Edit inbound rules**.
1. Chọn **Add rule**. Chọn **All ICMP - IPv4** cho **Type**. Chọn **Custom** cho **Source** và nhập dải địa chỉ IP của private subnet. Chọn **Save rules**.
1. Ở tab **Outbound rules**, chọn **Edit outbound rules**.
1. Chọn **Add rule**. Chọn **SSH** cho **Type**. Chọn **Custom** cho **Destination** và nhập dải địa chỉ IP của private subnet.
1. Chọn **Add rule**. Chọn **All ICMP - IPv4** cho **Type**. Chọn **Anywhere - IPv4** cho **Destination**. Chọn **Save rules**.

<a id="nat-test-launch-instance"></a>

### 7.2. Bước 2: Khởi chạy một instance thử nghiệm trong private subnet

Khởi chạy một instance vào private subnet. Bạn phải cho phép truy cập SSH từ NAT instance, và phải dùng cùng key pair đã dùng cho NAT instance.

**Khởi chạy instance thử nghiệm trong private subnet**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trên dashboard, chọn **Launch instance**.
1. Chọn private subnet của bạn.
1. Không gán địa chỉ public IP cho instance này.
1. Đảm bảo security group của instance này cho phép inbound SSH từ NAT instance, hoặc từ dải địa chỉ IP của public subnet, và cho phép outbound ICMP traffic.
1. Chọn cùng key pair đã dùng cho NAT instance.

<a id="nat-test-ping"></a>

### 7.3. Bước 3: Ping một website có bật ICMP

Để xác minh instance thử nghiệm trong private subnet dùng được NAT instance để giao tiếp với internet, chạy lệnh **ping**.

**Kiểm tra kết nối internet từ private instance**

1. Từ máy tính cục bộ, cấu hình SSH agent forwarding để dùng được NAT instance làm bastion server.

   **Linux và macOS**

   ```bash
   ssh-add key.pem
   ```

   **Windows**

   [Tải và cài Pageant](https://www.chiark.greenend.org.uk/~sgtatham/putty/), nếu chưa cài.

   [Chuyển private key bằng PuTTYgen](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/connect-linux-inst-from-windows.html#putty-private-key).

   Khởi động Pageant, mở context menu của biểu tượng **Pageant** trên taskbar (có thể đang bị ẩn), rồi chọn **Add Key**. Chọn file .ppk bạn đã tạo, nhập passphrase nếu cần, rồi chọn **Open**.
1. Từ máy tính cục bộ, kết nối tới NAT instance.

   **Linux và macOS**

   ```bash
   ssh -A ec2-user@nat-instance-public-ip-address
   ```

   **Windows**

   Kết nối tới NAT instance bằng PuTTY. Ở **Auth**, bạn phải chọn **Allow agent forwarding** và để trống **Private key file for authentication**.
1. Từ NAT instance, chạy lệnh **ping**, chỉ định một website có bật ICMP.

   ```bash
   [ec2-user@ip-10-0-4-184]$ ping ietf.org
   ```

   Để xác nhận NAT instance có truy cập internet, xác minh bạn nhận được output tương tự như sau, rồi nhấn **Ctrl+C** để hủy lệnh **ping**. Nếu không, xác minh NAT instance nằm trong public subnet (route table của nó có route tới internet gateway).

   ```
   PING ietf.org (104.16.45.99) 56(84) bytes of data.
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=1 ttl=33 time=7.88 ms
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=2 ttl=33 time=8.09 ms
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=3 ttl=33 time=7.97 ms
   ...
   ```

1. Từ NAT instance, kết nối tới instance trong private subnet bằng địa chỉ private IP của nó.

   ```bash
   [ec2-user@ip-10-0-4-184]$ ssh ec2-user@private-server-private-ip-address
   ```

1. Từ private instance, kiểm tra bạn kết nối được internet bằng cách chạy lệnh **ping**.

   ```bash
   [ec2-user@ip-10-0-135-25]$ ping ietf.org
   ```

   Để xác nhận private instance truy cập được internet qua NAT instance, xác minh bạn nhận được output tương tự như sau, rồi nhấn **Ctrl+C** để hủy lệnh **ping**.

   ```
   PING ietf.org (104.16.45.99) 56(84) bytes of data.
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=1 ttl=33 time=8.76 ms
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=2 ttl=33 time=8.26 ms
   64 bytes from 104.16.45.99 (104.16.45.99): icmp_seq=3 ttl=33 time=8.27 ms
   ...
   ```

**Xử lý sự cố**

Nếu lệnh **ping** từ server trong private subnet thất bại, dùng các bước sau để xử lý:

- Xác minh bạn đã ping một website có bật ICMP. Nếu không, server của bạn không nhận được gói tin phản hồi. Để kiểm tra, chạy cùng lệnh **ping** đó từ terminal trên máy tính của bạn.
- Xác minh security group của NAT instance cho phép inbound ICMP traffic từ private subnet. Nếu không, NAT instance không nhận được lệnh **ping** từ private instance.
- Xác minh bạn đã tắt source/destination check cho NAT instance. Để biết thêm thông tin, xem [5. Tắt source/destination check](#EIP_Disable_SrcDestCheck).
- Xác minh bạn đã cấu hình route table đúng. Để biết thêm thông tin, xem [6. Cập nhật route table](#nat-routing-table).

<a id="nat-test-clean-up"></a>

### 7.4. Bước 4: Dọn dẹp

Nếu không còn cần server thử nghiệm trong private subnet, hãy terminate instance để không bị tính phí nữa. Để biết thêm thông tin, xem [Terminate your instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*.

Nếu không còn cần NAT instance, bạn có thể stop hoặc terminate nó để không bị tính phí nữa. Nếu đã tạo NAT AMI, bạn có thể tạo NAT instance mới bất cứ khi nào cần.

**💡 Giải thích thêm**

Hai bước dễ quên nhất, và thiếu bước nào thì private instance cũng không ra được internet: **tắt source/destination check** (mục 5) và **thêm route `0.0.0.0/0` tới NAT instance** (mục 6).
