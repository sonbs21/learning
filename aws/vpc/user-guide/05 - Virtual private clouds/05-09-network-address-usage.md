# Network Address Usage for your VPC

> Nguồn: **Amazon VPC User Guide — Network Address Usage for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/network-address-usage.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vượt quota NAU](#1-vượt-quota-nau)
2. [Cách tính NAU](#2-cách-tính-nau)
3. [Ví dụ về NAU](#3-ví-dụ-về-nau)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Network Address Usage (NAU) là một chỉ số áp cho các tài nguyên trong mạng ảo, giúp bạn lập kế hoạch và giám sát kích thước của VPC. Mỗi đơn vị NAU góp vào một tổng số thể hiện kích thước VPC.

Việc hiểu tổng số đơn vị tạo nên NAU của VPC là quan trọng, vì các quota VPC sau giới hạn kích thước của một VPC:

- [Network Address Usage](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-size-limits) – Số đơn vị NAU tối đa mà một VPC có thể có. Theo mặc định, mỗi VPC có thể có tối đa 64,000 đơn vị NAU. Bạn có thể yêu cầu tăng quota lên tối đa 256,000.
- [Peered Network Address Usage](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-size-limits) – Số đơn vị NAU tối đa cho một VPC và tất cả các VPC peering với nó. Nếu một VPC peering với các VPC khác trong cùng Region, tổng cộng các VPC đó có thể có tối đa 128,000 đơn vị NAU theo mặc định. Bạn có thể yêu cầu tăng quota lên tối đa 512,000. Quota này áp dụng cho peering giữa các VPC trong cùng Region, kể cả peering giữa các VPC ở các tài khoản AWS khác nhau. Các VPC peering khác Region không tính vào quota này.

Bạn có thể dùng NAU theo các cách sau:

- Trước khi tạo mạng ảo, tính số đơn vị NAU để quyết định có nên trải workload ra nhiều VPC hay không.
- Sau khi tạo VPC, dùng Amazon CloudWatch để giám sát mức dùng NAU của VPC, tránh để nó vượt quota NAU. AWS khuyến nghị bạn tạo Amazon CloudWatch alarm để giám sát quota NAU. Để biết thêm thông tin, xem [CloudWatch metrics for your VPCs](../08%20-%20Monitoring/08-02-vpc-cloudwatch.md).

---

<a id="nau-limit-enforcement"></a>

## 1. Vượt quota NAU

**📘 Theo docs AWS**

Nếu bạn vượt quota NAU của VPC, các API call sau thất bại với một exception phía client:

- `RunInstances`
- `StartInstances`
- `AttachNetworkInterface`
- `AssignPrivateIpAddresses`
- `AssignIpv6Addresses`
- `AcceptVpcPeeringConnection`

Exception cụ thể tùy vào quota bạn vượt:

- `NetworkAddressUsageLimitExceeded` – VPC vượt quota NAU của nó.
- `NetworkAddressUsagePeeredLimitExceeded` – VPC vượt quota NAU của các VPC peering.

Những thất bại này ảnh hưởng tới khả năng khởi chạy instance, gắn network interface, gán địa chỉ mới, chấp nhận VPC peering connection, và scale hoặc quản lý workload trong các VPC bị ảnh hưởng. Để tránh gián đoạn, hãy giám sát mức dùng NAU bằng Amazon CloudWatch và yêu cầu tăng trước khi chạm quota.

---

<a id="nau-calculation"></a>

## 2. Cách tính NAU

**📘 Theo docs AWS**

Hiểu cách tính NAU giúp bạn lập kế hoạch mở rộng các VPC.

Bảng sau giải thích những tài nguyên nào tạo nên số NAU trong một VPC và mỗi tài nguyên dùng bao nhiêu đơn vị NAU. Một số tài nguyên AWS được tính là một đơn vị NAU, một số được tính là nhiều đơn vị. Bạn có thể dùng bảng này để biết NAU được tính ra sao.

| Tài nguyên | Đơn vị NAU |
| --- | --- |
| Mỗi địa chỉ IPv4 private hoặc public và mỗi địa chỉ IPv6 gán cho network interface của một EC2 instance trong VPC | 1 |
| Mỗi network interface bổ sung gắn vào EC2 instance | 1 |
| Prefix gán cho network interface | 1 |
| Network Load Balancer, mỗi AZ | 6 |
| Gateway Load Balancer, mỗi AZ | 6 |
| VPC endpoint, mỗi AZ | 6 |
| Transit gateway attachment | 6 |
| Lambda function | 6 |
| NAT gateway | 6 |
| EFS mount target | 6 |
| EFA interface (EFA kèm ENA device) hoặc interface chỉ có EFA | 1 |
| Amazon EKS pod | 1 |

---

<a id="nau-calculation-examples"></a>

## 3. Ví dụ về NAU

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách tính NAU.

**Ví dụ 1 - Hai VPC kết nối bằng VPC peering**

Các VPC peering trong cùng Region góp chung vào một quota NAU tổng hợp.

- VPC 1
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- VPC 2
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- Tổng số NAU peering: 42,400 đơn vị
- Quota NAU peering mặc định: 128,000 đơn vị

**Ví dụ 2 - Hai VPC kết nối bằng transit gateway**

Các VPC kết nối bằng transit gateway không góp chung vào một quota NAU tổng hợp như các VPC peering.

- VPC 1
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- VPC 2
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- Tổng số NAU mỗi VPC: 21,200 đơn vị
- Quota NAU mặc định mỗi VPC: 64,000 đơn vị

**Ví dụ 3 - Hai VPC kết nối bằng cross-Region VPC peering**

Các VPC peering khác Region không góp chung vào một quota NAU tổng hợp. AWS đánh giá từng VPC theo quota NAU riêng của nó, và tài nguyên của VPC peering ở Region khác không tính vào NAU peering của VPC nào. Ví dụ này giả định peering duy nhất của mỗi VPC là cross-Region peering đang nêu (không có peering nào khác trong cùng Region).

- VPC 1 (Region A)
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- VPC 2 (Region B)
  - 50 Network Load Balancer trong 2 subnet ở các Availability Zone khác nhau - 600 đơn vị NAU
  - 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet và 5,000 instance (mỗi instance có một địa chỉ IPv4 và một địa chỉ IPv6) trong một subnet khác - 20,000 đơn vị
  - 100 Lambda function - 600 đơn vị NAU
- Tổng số NAU mỗi VPC: 21,200 đơn vị
- Quota NAU mặc định mỗi VPC: 64,000 đơn vị
- Số NAU peering mỗi VPC: 21,200 đơn vị (chỉ tính tài nguyên của chính VPC; VPC peering khác Region góp 0)
- Quota NAU peering mặc định mỗi VPC: 128,000 đơn vị (VPC peering khác Region không tính vào quota này)

**💡 Giải thích thêm**

Cách ra các con số trong ví dụ:

- Load balancer: 50 × 2 AZ × 6 = **600**.
- Instance: 10,000 instance × 2 địa chỉ = **20,000**.
- Lambda: 100 × 6 = **600**.
- Mỗi VPC: 600 + 20,000 + 600 = **21,200**. Hai VPC peering cùng Region: 21,200 × 2 = **42,400**.

Chỉ **peering cùng Region** mới cộng dồn. Transit gateway và cross-Region peering thì không.
