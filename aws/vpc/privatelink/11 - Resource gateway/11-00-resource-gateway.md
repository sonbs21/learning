# Resource gateway in VPC Lattice

> Nguồn: **AWS PrivateLink Guide — Resource gateway in VPC Lattice**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/resource-gateway.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lưu ý](#1-các-lưu-ý)
2. [Security group](#2-security-group)
3. [IP address type](#3-ip-address-type)
4. [Số địa chỉ IPv4 cho mỗi ENI](#4-số-địa-chỉ-ipv4-cho-mỗi-eni)
5. [Resource Config DNS Resolution](#5-resource-config-dns-resolution)
6. [Giám sát resource gateway](#6-giám-sát-resource-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Resource gateway là một điểm lưu lượng đi vào VPC nơi có tài nguyên. Nó trải trên nhiều Availability Zone.

Một VPC phải có resource gateway nếu bạn định cho các VPC hoặc tài khoản khác truy cập tài nguyên bên trong VPC đó. Mọi tài nguyên bạn share đều được liên kết với một resource gateway. Khi client ở các VPC hoặc tài khoản khác truy cập một tài nguyên trong VPC của bạn, tài nguyên đó thấy lưu lượng đến cục bộ từ resource gateway trong VPC đó. IP nguồn của lưu lượng là địa chỉ IP của resource gateway. Bạn có thể gán nhiều địa chỉ IP cho một resource gateway để cho phép nhiều kết nối mạng hơn tới tài nguyên. Nhiều tài nguyên trong một VPC có thể liên kết với cùng một resource gateway.

Resource gateway không cung cấp khả năng load balancing.

**Các chủ đề**

- [Create a resource gateway](11-01-create-resource-gateway.md)
- [Update a resource gateway](11-02-update-resource-gateway.md)
- [Delete a resource gateway](11-03-delete-resource-gateway.md)

---

<a id="resource-gateway-considerations"></a>

## 1. Các lưu ý

**📘 Theo docs AWS**

Các lưu ý sau áp dụng cho resource gateway:

- Để tài nguyên truy cập được từ mọi [Availability Zone](https://aws.amazon.com/about-aws/global-infrastructure/regions_az/), bạn nên tạo resource gateway trải trên càng nhiều Availability Zone càng tốt.
- VPC endpoint và resource gateway phải có ít nhất một Availability Zone trùng nhau.
- Một VPC có quota mặc định là 500 resource gateway, và có thể điều chỉnh. Để biết thêm thông tin, xem [Quotas for VPC Lattice](https://docs.aws.amazon.com/vpc-lattice/latest/ug/quotas.html).
- Các lưu ý sau áp dụng cho resource gateway với VPC subnet được share:
  - Chủ sở hữu VPC, hoặc một tài khoản participant được share subnet, có thể tạo resource gateway trong VPC subnet được share.
  - Chỉ tài khoản sở hữu resource gateway mới có thể tạo resource configuration cho resource gateway đó.
  - Quota về số resource gateway tối đa cho mỗi VPC được áp dụng ở tài khoản của chủ sở hữu VPC. Chỉ chủ sở hữu VPC mới có thể yêu cầu tăng quota này. Quota này tính mọi resource gateway trong VPC, kể cả những cái do tài khoản participant tạo trong các subnet được share của VPC.
  - Chủ sở hữu VPC không thể xem hoặc sửa các resource gateway do tài khoản participant tạo, hay các resource configuration của những resource gateway đó.
  - Tài khoản participant phải chỉ định ít nhất một security group cho resource gateway của mình, và phải sở hữu mọi security group mà nó chỉ định. Tài khoản participant không thể dùng default security group của VPC hoặc các security group được share với nó. Chỉ định một trong những cái này sẽ trả về lỗi "cannot be found".
  - Với resource gateway do tài khoản participant tạo, các đích là địa chỉ IP và CIDR của một resource configuration phải nằm trong các subnet được share với tài khoản participant đó. Mỗi CIDR phải nằm trong một subnet được share duy nhất. Địa chỉ IP và CIDR range trong mạng on-premises, VPC peer, hoặc các subnet không được share với tài khoản participant sẽ bị từ chối. Tài nguyên do tài khoản khác sở hữu trong các subnet được share thì được hỗ trợ.
  - Resource configuration nhắm tới một database Amazon RDS bằng ARN phải tham chiếu một database trong tài khoản của chủ sở hữu resource gateway.
  - Để tới một tài nguyên nằm ngoài các subnet được share, chẳng hạn một database Amazon RDS trong tài khoản của chủ sở hữu VPC, dùng domain-name target. Domain-name target không bị kiểm tra theo các dải của subnet được share và hoạt động miễn là định tuyến cho phép.

---

<a id="resource-gateway-security-groups"></a>

## 2. Security group

**📘 Theo docs AWS**

Bạn có thể gắn security group vào resource gateway. Các quy tắc security group của resource gateway kiểm soát lưu lượng outbound từ resource gateway tới các tài nguyên.

**Các quy tắc outbound được khuyến nghị cho lưu lượng từ resource gateway tới một tài nguyên database**

Để lưu lượng đi được từ resource gateway tới một tài nguyên, bạn phải tạo các quy tắc outbound cho những listener protocol và port range mà tài nguyên chấp nhận.

| Destination | Protocol | Port range | Ghi chú |
| --- | --- | --- | --- |
| *CIDR range for resource* | TCP | 3306 | Cho phép lưu lượng từ resource gateway tới các database. |

---

<a id="resource-gateway-ip-address-type"></a>

## 3. IP address type

**📘 Theo docs AWS**

Resource gateway có thể có địa chỉ IPv4, IPv6 hoặc dual-stack. IP address type của resource gateway phải tương thích với các subnet của resource gateway và IP address type của tài nguyên, như mô tả sau:

- **IPv4** – Gán địa chỉ IPv4 cho các gateway network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4, và tài nguyên cũng có địa chỉ IPv4.
- **IPv6** – Gán địa chỉ IPv6 cho các gateway network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only, và tài nguyên cũng có địa chỉ IPv6.
- **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các gateway network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6, và tài nguyên có địa chỉ IPv4 hoặc IPv6.

IP address type của resource gateway độc lập với IP address type của client hoặc của VPC endpoint mà qua đó tài nguyên được truy cập.

---

<a id="ipv4-address-type-per-eni"></a>

## 4. Số địa chỉ IPv4 cho mỗi ENI

**📘 Theo docs AWS**

Nếu resource gateway có IP address type là IPv4 hoặc dual-stack, bạn có thể cấu hình số địa chỉ IPv4 được gán cho mỗi ENI của resource gateway. Khi tạo resource gateway, bạn chọn từ 1 tới 62 địa chỉ IPv4. Sau khi bạn đặt số địa chỉ IPv4, giá trị này không thể thay đổi.

Các địa chỉ IPv4 được dùng cho network address translation và quyết định số kết nối IPv4 đồng thời tối đa tới một tài nguyên. Mặc định, mọi resource gateway được gán 16 địa chỉ IPv4 cho mỗi ENI. Đây là số IP phù hợp để tạo kết nối với các tài nguyên backend của bạn. Nếu metric `PortAllocationErrors` của resource gateway tăng, hãy cân nhắc tạo một resource gateway có nhiều địa chỉ IPv4 hơn cho mỗi ENI. Bạn không thể đổi giá trị này trên một resource gateway hiện có. Để biết thêm thông tin, xem [Resource gateway and resource configuration metrics](https://docs.aws.amazon.com/vpc-lattice/latest/ug/monitoring-cloudwatch.html#resource-gateway-resource-configuration-metrics) trong *Amazon VPC Lattice User Guide*.

Nếu resource gateway dùng IP address type IPv6, resource gateway tự động nhận một CIDR /80 cho mỗi ENI. Giá trị này không thể thay đổi.

**💡 Giải thích thêm**

- Vì tài nguyên thấy IP nguồn là IP của resource gateway, mọi client đều đi qua cùng nhóm IP đó. **Nhiều IP hơn → nhiều kết nối đồng thời hơn.** `PortAllocationErrors` tăng là dấu hiệu nhóm IP này đang thiếu.

---

<a id="resource-config-dns-resolution"></a>

## 5. Resource Config DNS Resolution

**📘 Theo docs AWS**

Bạn có thể chỉ định cách resource gateway thực hiện phân giải DNS cho các resource configuration là domain-name target. Bạn có thể đổi thiết lập này sau khi tạo resource gateway. Để biết thêm thông tin, xem [Update a resource gateway in VPC Lattice](11-02-update-resource-gateway.md). Bạn có thể chọn:

- **PUBLIC (mặc định)** - Tên miền được phân giải bằng các DNS resolver công khai.
- **IN\_VPC** - Tên miền được phân giải bằng DNS server được cấu hình trong Dynamic Host Configuration Protocol (DHCP) option set của VPC chứa resource gateway. Bạn nên dùng tùy chọn này nếu đang dùng DNS server riêng hoặc domain-name target của bạn nằm trong một Route 53 private hosted zone.

Bảng sau liệt kê các ràng buộc áp dụng khi DNS resolution được đặt là IN\_VPC.

| Ràng buộc | Chi tiết |
| --- | --- |
| Hỗ trợ subnet IPv6-only | Bạn không thể gắn một resource gateway đã bật IN\_VPC vào subnet IPv6-only. |
| ARN resource configuration | Bạn không thể gắn các resource configuration định nghĩa bằng ARN vào resource gateway. |
| Giao thức truyền tải DNS | DNS query chỉ dùng UDP. TCP fallback không được hỗ trợ. |
| Kích thước DNS payload tối đa | VPC Lattice quảng bá kích thước DNS payload tối đa là 8.400 byte. Vì TCP fallback không được hỗ trợ, việc phân giải DNS thất bại với các response lớn hơn kích thước này. |
| Recursive DNS resolver | DNS resolver phải là loại đệ quy (recursive). Nếu một response chứa CNAME record, response đó cũng phải chứa các record mà CNAME phân giải tới. |

Các ràng buộc trong bảng cũng áp dụng khi bạn đổi một resource gateway hiện có sang `IN_VPC`. Bạn không thể đổi một resource gateway sang `IN_VPC` nếu nó có ARN resource configuration hoặc dùng IP address type IPv6. Bạn không thể đổi một resource gateway sang `PUBLIC` nếu nó có CIDR resource configuration. Trước khi đổi thiết lập, kiểm tra rằng các domain-name target của bạn phân giải được với thiết lập mới. Thay đổi áp dụng cho mọi resource configuration trên resource gateway. Các association vẫn được giữ, các kết nối hiện có không bị ảnh hưởng, và consumer không cần làm gì. VPC Lattice áp dụng thiết lập mới một cách bất đồng bộ. Sau khi được áp dụng, các kết nối mới dùng thiết lập DNS resolution mới.

Để gắn một CIDR resource configuration vào một resource gateway, resource gateway đó phải bật `IN_VPC`.

Các thay đổi DNS server trong DHCP option set mất 24 giờ để lan truyền tới một resource gateway dùng DNS resolution `IN_VPC`.

**💡 Giải thích thêm**

| Loại resource configuration | `PUBLIC` | `IN_VPC` |
| --- | --- | --- |
| ARN | Được | Không |
| CIDR | Không | Bắt buộc |

---

<a id="resource-gateway-monitoring"></a>

## 6. Giám sát resource gateway

**📘 Theo docs AWS**

VPC Lattice publish các Amazon CloudWatch metric của resource gateway vào namespace `AWS/VpcLattice`, gồm số byte được xử lý, số packet bị drop, số flow mới và flow đang hoạt động, và các lỗi cấp phát port. Bạn có thể xem metric của resource gateway tính chung hoặc theo từng Availability Zone. Để biết thêm thông tin, xem [Resource gateway and resource configuration metrics](https://docs.aws.amazon.com/vpc-lattice/latest/ug/monitoring-cloudwatch.html#resource-gateway-resource-configuration-metrics) trong *Amazon VPC Lattice User Guide*.
