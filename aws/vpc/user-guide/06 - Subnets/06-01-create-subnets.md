# Create a subnet

> Nguồn: **Amazon VPC User Guide — Create a subnet**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-subnets.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng quy trình sau để tạo subnet cho virtual private cloud (VPC). Tùy vào kết nối bạn cần, bạn có thể phải thêm cả gateway và route table.

**Các điểm cần cân nhắc**

- Bạn phải chỉ định cho subnet một IPv4 CIDR block thuộc dải của VPC. Bạn có thể tùy chọn chỉ định một IPv6 CIDR block cho subnet nếu VPC có IPv6 CIDR block liên kết. Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).
- Nếu bạn tạo subnet IPv6-only, hãy lưu ý: EC2 instance khởi chạy trong subnet IPv6-only nhận một địa chỉ IPv6 nhưng không nhận địa chỉ IPv4. Mọi instance bạn khởi chạy vào subnet IPv6-only phải là [instance xây trên Nitro System](https://docs.aws.amazon.com/ec2/latest/instancetypes/ec2-nitro-instances.html).
- Để tạo subnet trong Local Zone hoặc Wavelength Zone, bạn phải bật Zone đó. Để biết thêm thông tin, xem [Regions and Zones](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-regions-availability-zones.html) trong *Amazon EC2 User Guide*.

**Thêm subnet vào VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn **Create subnet**.
1. Ở **VPC ID**, chọn VPC cho subnet.
1. (Tùy chọn) Với **Subnet name**, nhập tên cho subnet. Việc này tạo một tag có key là `Name` và value là giá trị bạn chỉ định.
1. Với **Availability Zone**, bạn có thể chọn một Zone cho subnet, hoặc để mặc định **No Preference** để AWS chọn giúp.
1. Với **IPv4 CIDR block**, chọn **Manual input** để nhập một IPv4 CIDR block cho subnet (ví dụ `10.0.1.0/24`) hoặc chọn **No IPv4 CIDR**. Nếu bạn đang dùng Amazon VPC IP Address Manager (IPAM) để lập kế hoạch, theo dõi và giám sát địa chỉ IP cho các workload AWS, khi tạo subnet bạn có tùy chọn cấp phát một CIDR block từ IPAM (**IPAM-allocated**). Để biết thêm về việc lập kế hoạch không gian địa chỉ IP của VPC để cấp phát IP cho subnet, xem [Tutorial: Plan VPC IP address space for subnet IP allocations](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-subnet-planning.html) trong *Amazon VPC IPAM User Guide*.
1. Với **IPv6 CIDR block**, chọn **Manual input** để chọn IPv6 CIDR của VPC mà bạn muốn tạo subnet trong đó. Tùy chọn này chỉ có khi VPC có IPv6 CIDR block liên kết. Nếu bạn đang dùng Amazon VPC IP Address Manager (IPAM) để lập kế hoạch, theo dõi và giám sát địa chỉ IP cho các workload AWS, khi tạo subnet bạn có tùy chọn cấp phát một CIDR block từ IPAM (**IPAM-allocated**). Để biết thêm về việc lập kế hoạch không gian địa chỉ IP của VPC để cấp phát IP cho subnet, xem [Tutorial: Plan VPC IP address space for subnet IP allocations](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-subnet-planning.html) trong *Amazon VPC IPAM User Guide*.
1. Chọn một **IPv6 VPC CIDR block**.
1. Với **IPv6 subnet CIDR block**, chọn một CIDR cho subnet bằng hoặc cụ thể hơn CIDR của VPC. Ví dụ, nếu CIDR của VPC pool là /50, bạn có thể chọn độ dài netmask từ **/50** đến **/64** cho subnet. Các độ dài netmask IPv6 có thể dùng là từ **/44** đến **/64** theo bước nhảy /4.
1. Chọn **Create subnet**.

**Thêm subnet vào VPC bằng AWS CLI**

Dùng lệnh [create-subnet](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-subnet.html).

**Các bước tiếp theo**

Sau khi tạo subnet, bạn có thể cấu hình nó như sau:

- Cấu hình định tuyến. Bạn có thể tạo một route table tùy chỉnh và route gửi traffic tới một gateway liên kết với VPC, chẳng hạn internet gateway. Để biết thêm thông tin, xem [Configure route tables](06-05-00-VPC_Route_Tables.md).
- Sửa hành vi đánh địa chỉ IP. Bạn có thể chỉ định các instance khởi chạy trong subnet nhận địa chỉ public IPv4, địa chỉ IPv6, hoặc cả hai. Để biết thêm thông tin, xem [Modify the IP addressing attributes of your subnet](06-03-subnet-public-ip.md).
- Sửa các thiết lập resource-based name (RBN). Để biết thêm thông tin, xem [Amazon EC2 instance hostname types](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-naming.html#instance-naming-modify-instances).
- Tạo hoặc sửa các network ACL. Để biết thêm thông tin, xem [Control subnet traffic with network access control lists](../09%20-%20Security/09-06-00-vpc-network-acls.md).
- Chia sẻ subnet với các tài khoản khác. Để biết thêm thông tin, xem [Share a subnet](../05%20-%20Virtual%20private%20clouds/05-10-02-vpc-sharing-share-subnet-working-with.md#vpc-sharing-share-subnet).
