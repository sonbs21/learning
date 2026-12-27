# Access a network segment through a tunnel VPC endpoint

> Nguồn: **AWS PrivateLink Guide — Access a network segment through a tunnel VPC endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/use-cidr-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo tunnel VPC endpoint](#2-tạo-tunnel-vpc-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập một phân đoạn mạng qua tunnel endpoint. Phân đoạn mạng là một tập CIDR range. Nó được share dưới dạng một resource configuration loại CIDR. Một tunnel endpoint liên kết với đúng một resource configuration loại CIDR.

---

<a id="prerequisites-cidr-endpoints"></a>

## 1. Điều kiện cần có

**📘 Theo docs AWS**

Để tạo tunnel endpoint, bạn phải đáp ứng các điều kiện sau.

- Bạn phải có một resource configuration loại CIDR do bạn tạo, hoặc do tài khoản khác tạo và share với bạn qua AWS RAM.
- Nếu một resource configuration được share với bạn từ tài khoản khác, bạn phải xem xét và chấp nhận resource share chứa resource configuration đó. Để biết thêm thông tin, xem [Accepting and rejecting invitations](https://docs.aws.amazon.com/ram/latest/userguide/working-with-shared-invitations.html) trong *AWS RAM User Guide*.
- Resource configuration phải được gắn vào một resource gateway có cờ DNS resolution được đặt là `IN_VPC`.
- Consumer VPC của bạn phải có các subnet ở những Availability Zone trùng với Availability Zone của resource gateway phía provider.
- Compute phía consumer phải đóng gói được lưu lượng ứng dụng bằng GENEVE. VNI phải được đặt là `0`. Packet bên trong phải là một IP packet layer 3. Tốt nhất nên làm việc này trong một routing context hoặc network namespace riêng.
- Security group trên cả endpoint và compute phải cho phép UDP port 6081.

---

<a id="create-cidr-endpoint-aws"></a>

## 2. Tạo tunnel VPC endpoint

**📘 Theo docs AWS**

Sau khi tạo một tunnel endpoint, bạn phải describe association của nó để lấy địa chỉ IP của endpoint theo từng Availability Zone, rồi cấu hình GENEVE device và tunnel nameserver trên compute của bạn.

**Để tạo tunnel endpoint (console)**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. (Tùy chọn) Nhập một tên để dễ tìm và quản lý endpoint.
1. Với **Type**, chọn loại tunnel endpoint.
1. Với **Resource configurations**, chọn CIDR resource configuration.
1. Với **Network settings**, chọn VPC mà từ đó bạn sẽ truy cập dải địa chỉ.
1. Với **Subnets**, chọn một subnet ở mỗi Availability Zone trùng với Availability Zone của resource gateway.
1. Với **Security groups**, chọn một security group cho phép UDP port 6081. Nếu bạn không chỉ định security group, AWS liên kết default security group của VPC.
1. Chọn **Create endpoint**.

Lệnh [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) sau tạo một tunnel endpoint cho một CIDR resource configuration:

```
aws ec2 create-vpc-endpoint \
    --vpc-endpoint-type Tunnel \
    --vpc-id vpc-1a2b3c4d \
    --subnet-ids subnet-1a2b3c4d \
    --ip-address-type ipv4 \
    --resource-configuration-arn arn:aws:vpc-lattice:region:111122223333:resourceconfiguration/rcfg-1234567890abcdefg
```

**Để tạo tunnel endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)
