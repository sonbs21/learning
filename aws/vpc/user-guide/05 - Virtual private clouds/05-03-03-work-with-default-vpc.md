# Work with your default VPC and default subnets

> Nguồn: **Amazon VPC User Guide — Work with your default VPC and default subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/work-with-default-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xem default VPC và default subnet](#1-xem-default-vpc-và-default-subnet)
2. [Tạo default VPC](#2-tạo-default-vpc)
3. [Tạo default subnet](#3-tạo-default-subnet)
4. [Xóa default subnet và default VPC](#4-xóa-default-subnet-và-default-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này mô tả cách làm việc với default VPC và default subnet.

---

<a id="view-default-vpc"></a>

## 1. Xem default VPC và default subnet

**📘 Theo docs AWS**

Bạn có thể xem default VPC và các subnet của mình bằng Amazon VPC console hoặc dòng lệnh.

**Xem default VPC và các subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Ở cột **Default VPC**, tìm giá trị **Yes**. Ghi lại ID của default VPC.
1. Trong navigation pane, chọn **Subnets**.
1. Trong thanh tìm kiếm, nhập ID của default VPC. Các subnet trả về là các subnet trong default VPC.
1. Để xác nhận subnet nào là default subnet, tìm giá trị **Yes** ở cột **Default Subnet**.

**Mô tả default VPC bằng dòng lệnh**

- Dùng [describe-vpcs](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpcs.html) (AWS CLI)
- Dùng [Get-EC2Vpc](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2Vpc.html) (AWS Tools for Windows PowerShell)

Dùng các lệnh này với bộ lọc `isDefault` và đặt giá trị bộ lọc là `true`.

**Mô tả các default subnet bằng dòng lệnh**

- Dùng [describe-subnets](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-subnets.html) (AWS CLI)
- Dùng [Get-EC2Subnet](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2Subnet.html) (AWS Tools for Windows PowerShell)

Dùng các lệnh này với bộ lọc `vpc-id` và đặt giá trị bộ lọc là ID của default VPC. Trong output, trường `DefaultForAz` có giá trị `true` với các default subnet.

---

<a id="create-default-vpc"></a>

## 2. Tạo default VPC

**📘 Theo docs AWS**

Nếu xóa default VPC, bạn có thể tạo một cái mới. Bạn không thể khôi phục default VPC đã xóa trước đó, và không thể đánh dấu một nondefault VPC đang có thành default VPC.

Khi bạn tạo default VPC, nó được tạo với các [thành phần](05-03-01-default-vpc-components.md) tiêu chuẩn của default VPC, gồm một default subnet trong mỗi Availability Zone. Bạn không thể tự chỉ định các thành phần. Các subnet CIDR block của default VPC mới có thể không ứng với cùng Availability Zone như default VPC trước đó. Ví dụ, nếu subnet có CIDR block `172.31.0.0/20` được tạo ở `us-east-2a` trong default VPC trước, nó có thể được tạo ở `us-east-2b` trong default VPC mới.

Nếu bạn đã có default VPC trong Region, bạn không thể tạo thêm cái khác.

**Tạo default VPC bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Chọn **Actions**, **Create Default VPC**.
1. Chọn **Create**. Đóng màn hình xác nhận.

**Tạo default VPC bằng dòng lệnh**

Bạn có thể dùng lệnh AWS CLI [create-default-vpc](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-default-vpc.html). Lệnh này không có tham số đầu vào nào.

```
aws ec2 create-default-vpc
```

Sau đây là output ví dụ.

```json
{
    "Vpc": {
        "VpcId": "vpc-3f139646",
        "InstanceTenancy": "default",
        "Tags": [],
        "Ipv6CidrBlockAssociationSet": [],
        "State": "pending",
        "DhcpOptionsId": "dopt-61079b07",
        "CidrBlock": "172.31.0.0/16",
        "IsDefault": true
    }
}
```

Hoặc, bạn có thể dùng lệnh Tools for Windows PowerShell [New-EC2DefaultVpc](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2DefaultVpc.html) hoặc Amazon EC2 API action [CreateDefaultVpc](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateDefaultVpc.html).

---

<a id="create-default-subnet"></a>

## 3. Tạo default subnet

**📘 Theo docs AWS**

> **Lưu ý**
>
> Bạn không thể tạo default subnet bằng AWS Management Console.

Bạn có thể tạo default subnet trong một Availability Zone chưa có. Ví dụ, bạn có thể muốn tạo default subnet nếu đã xóa một default subnet, hoặc nếu AWS đã thêm Availability Zone mới mà không tự động tạo default subnet cho zone đó trong default VPC của bạn.

Khi bạn tạo default subnet, nó được tạo với IPv4 CIDR block kích thước `/20` ở khoảng liền kề còn trống tiếp theo trong default VPC. Các quy tắc sau được áp dụng:

- Bạn không thể tự chỉ định CIDR block.
- Bạn không thể khôi phục default subnet đã xóa trước đó.
- Mỗi Availability Zone chỉ có một default subnet.
- Bạn không thể tạo default subnet trong nondefault VPC.

Nếu default VPC không còn đủ không gian địa chỉ để tạo CIDR block kích thước `/20`, request sẽ thất bại. Nếu cần thêm không gian địa chỉ, bạn có thể [thêm IPv4 CIDR block vào VPC](../04%20-%20IP%20addressing/04-01-vpc-cidr-blocks.md#vpc-resize).

Nếu bạn đã liên kết một IPv6 CIDR block với default VPC, default subnet mới không tự động nhận IPv6 CIDR block. Thay vào đó, bạn có thể liên kết một IPv6 CIDR block với default subnet sau khi tạo. Để biết thêm thông tin, xem [Add or remove an IPv6 CIDR block from your subnet](../06%20-%20Subnets/06-02-subnet-associate-ipv6-cidr.md).

**Tạo default subnet bằng AWS CLI**

Dùng lệnh AWS CLI [create-default-subnet](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-default-subnet.html) và chỉ định Availability Zone để tạo subnet.

```
aws ec2 create-default-subnet --availability-zone us-east-2a
```

Sau đây là output ví dụ.

```json
{
    "Subnet": {
        "AvailabilityZone": "us-east-2a",
        "Tags": [],
        "AvailableIpAddressCount": 4091,
        "DefaultForAz": true,
        "Ipv6CidrBlockAssociationSet": [],
        "VpcId": "vpc-1a2b3c4d",
        "State": "available",
        "MapPublicIpOnLaunch": true,
        "SubnetId": "subnet-1122aabb",
        "CidrBlock": "172.31.32.0/20",
        "AssignIpv6AddressOnCreation": false
    }
}
```

Để biết thêm về cách thiết lập AWS CLI, xem [AWS Command Line Interface User Guide](https://docs.aws.amazon.com/cli/latest/userguide/).

Hoặc, bạn có thể dùng lệnh Tools for Windows PowerShell [New-EC2DefaultSubnet](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2DefaultSubnet.html) hoặc Amazon EC2 API action [CreateDefaultSubnet](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateDefaultSubnet.html).

**💡 Giải thích thêm**

- Trong output, `AvailableIpAddressCount` là 4091 chứ không phải 4096 vì subnet `/20` có 4,096 địa chỉ và một vài địa chỉ được AWS giữ lại.
- `MapPublicIpOnLaunch: true` cho thấy instance khởi chạy vào default subnet tự nhận địa chỉ public IP.

---

<a id="deleting-default-vpc"></a>

## 4. Xóa default subnet và default VPC

**📘 Theo docs AWS**

Bạn có thể xóa default subnet hoặc default VPC như bất kỳ subnet hay VPC nào khác. Tuy nhiên, nếu xóa default subnet hoặc default VPC, bạn phải chỉ định rõ một subnet trong một VPC của mình khi khởi chạy instance. Nếu không có VPC nào khác, bạn phải tạo một VPC với một subnet trong ít nhất một Availability Zone. Để biết thêm thông tin, xem [Create a VPC](05-04-create-vpc.md).

Nếu xóa default VPC, bạn có thể tạo một cái mới. Để biết thêm thông tin, xem [Tạo default VPC](#create-default-vpc).

Nếu xóa một default subnet, bạn có thể tạo một cái mới. Để biết thêm thông tin, xem [Tạo default subnet](#create-default-subnet). Để đảm bảo default subnet mới hoạt động như mong đợi, hãy sửa thuộc tính của subnet để gán địa chỉ public IP cho các instance khởi chạy trong subnet đó. Để biết thêm thông tin, xem [Modify the IP addressing attributes of your subnet](../06%20-%20Subnets/06-03-subnet-public-ip.md). Mỗi Availability Zone chỉ có một default subnet. Bạn không thể tạo default subnet trong nondefault VPC.
