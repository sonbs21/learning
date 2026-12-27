# Proxy hoạt động như thế nào

> Nguồn: [How proxies work](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/how-proxies-work.html)

**Proxy** là **điểm liên lạc duy nhất** của client, chạy cấu hình Envoy bạn cung cấp. ELB for Envoy cấp cho proxy một **DNS name duy nhất** trỏ tới các địa chỉ IP trong VPC của bạn. Proxy được bảo vệ bởi **security group** bạn chọn và dùng **cách đánh địa chỉ IP** bạn chọn. Proxy chạy trên các **ELB for Envoy node do AWS quản lý**; ELB for Envoy giữ proxy luôn sẵn sàng và co giãn theo traffic.

Phần này giải thích các khái niệm về mạng, trạng thái và địa chỉ của proxy. Các bước tạo, cập nhật, xóa: xem [Tạo proxy](03-create-proxy.md), [Cập nhật cài đặt mạng](04-update-network-settings.md), [Xóa proxy](08-delete-proxy.md).

## Kiến trúc

ELB for Envoy chạy và vận hành **đội Envoy (Envoy fleet)**, còn **network interface của proxy** và **target của bạn** nằm trong **account của bạn**.

![Control plane vs. data plane](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/images/architecture.png)

*Sơ đồ — Control plane vs. data plane:* Trong một AWS Region, account ELB do AWS sở hữu chứa **AWS control plane** (vòng đời, co giãn, cấu hình tĩnh). Bên dưới, account và VPC của bạn trải trên 3 subnet ở 3 AZ (us-east-1a, us-east-1b, us-east-1c). Mỗi subnet có một **network interface của ELB for Envoy** nằm trong security group dành cho Envoy node; mỗi interface gửi traffic tới ứng dụng của bạn (EKS pod, EC2 instance) nằm trong security group dành cho ứng dụng. Control plane kết nối xuống từng interface. Bên trái là 3 nguồn cấu hình: Console hoặc AWS CLI (cấu hình tĩnh qua API); **xDS server của riêng bạn** (Envoy kết nối trực tiếp để nhận route và endpoint); và **Envoy Gateway trong EKS cluster** (controller gọi AWS API để tạo proxy, cấu hình được gửi qua xDS).

- **Do AWS quản lý:** AWS chạy và vận hành phần compute phục vụ cấu hình proxy của bạn.
- **Account và VPC của bạn:** chứa các **network interface (ENI) data plane** của proxy trong subnet và security group của bạn, cùng **target** của bạn (Amazon EKS pod, Amazon EC2 instance, target group…). Cũng chứa nguồn control plane bạn chọn: Kubernetes Gateway API qua controller `elb-envoy-remote-infra-provider`, hoặc Console, AWS CLI, CloudFormation. **Dữ liệu quan sát nằm trong account của bạn:** log proxy trong CloudWatch Logs dưới log group `/aws/elb-proxy/<proxy-name>`, metric proxy trong CloudWatch, và thông báo AWS Health.

**Luồng traffic:**
1. Client kết nối tới DNS name của proxy từ Internet hoặc từ trong VPC.
2. Traffic đi vào qua các ENI data plane trong subnet của bạn, chịu sự kiểm soát của security group và (tùy chọn) AWS WAF web ACL.
3. Proxy chạy cấu hình Envoy của bạn và gửi traffic tới target.

### Các cách cấu hình proxy

Bạn cung cấp cấu hình Envoy cho proxy theo **một trong ba cách**. Cả ba chạy trên cùng ELB for Envoy fleet; chỉ khác **nguồn cấu hình** đến từ đâu:

- **Console, AWS CLI hoặc CloudFormation** — cung cấp **cấu hình bootstrap Envoy tĩnh** qua API, thay đổi bằng cách cập nhật proxy. Xem [Tạo proxy](03-create-proxy.md) và [Envoy configuration](../05-envoy-configuration/01-envoy-configuration-overview.md).
- **xDS control plane của riêng bạn** — bạn chạy xDS control plane, proxy kết nối tới để nhận listener, route, cluster, endpoint **lúc runtime, không cần restart**. Xem [Dynamic configuration (xDS)](../05-envoy-configuration/02-how-envoy-runs.md#cấu-hình-động-xds).
- **Envoy Gateway trên Amazon EKS** — quản lý Gateway bằng **Kubernetes Gateway API**. Controller `elb-envoy-remote-infra-provider` gọi ELB for Envoy API để tạo proxy, cấu hình được gửi qua xDS. Xem [Dùng ELB for Envoy với Kubernetes](../08-kubernetes/01-kubernetes.md).

## Availability Zone và subnet

- ELB for Envoy triển khai proxy trên các AZ tương ứng với subnet bạn cung cấp. Phải chỉ định **ít nhất 2 subnet ở các AZ khác nhau**. Tất cả subnet phải **cùng một VPC**.
- Với **IPv6 hoặc dualstack**, subnet phải có **IPv6 CIDR block** — kiểm tra trường `ipv6CidrBlockAssociationSet` bằng `aws ec2 describe-subnets`. Với **IPv6-only** (IPv4 `off`), bắt buộc dùng subnet **`ipv6Native`**; mọi cấu hình khác yêu cầu subnet **không phải** `ipv6Native`.
- Có thể cập nhật subnet sau khi tạo proxy — xem [Cập nhật cài đặt mạng](04-update-network-settings.md).

## Security group

- Phải cung cấp **ít nhất 1 security group** cùng VPC với subnet. Rule của security group kiểm soát traffic nào tới được proxy và traffic nào proxy được gửi.
- **IPv4:** inbound rule cho phép IPv4 trên các port proxy lắng nghe. **IPv6/dualstack:** thêm inbound rule cho IPv6, ví dụ source `::/0` cho proxy internet-facing, hoặc IPv6 CIDR của VPC cho proxy internal.
- Có thể cập nhật security group sau khi tạo — xem [Cập nhật cài đặt mạng](04-update-network-settings.md).

## Trạng thái proxy

Proxy chuyển qua nhiều trạng thái trong vòng đời. Kiểm tra trạng thái bằng `aws elb-proxy get-proxy` hoặc `aws elb-proxy list-proxies`.

| Trạng thái | Mô tả |
|---|---|
| `create-in-progress` | Proxy đang được khởi tạo; mạng đang được cấu hình. |
| `active` | Proxy đã khởi tạo xong và đang phục vụ traffic. |
| `action-required` | Proxy **cần bạn can thiệp**. Xem trường `status.reasons`. |
| `create-failed` | Tạo proxy thất bại. Xem trường `status.reasons`. |
| `delete-in-progress` | Proxy đang bị xóa; tài nguyên đang được dọn dẹp. |
| `deleted` | Proxy đã bị xóa hoàn toàn. |

### Lý do `action-required`

Khi proxy ở trạng thái `action-required`, đọc trường `status.reasons` (`aws elb-proxy get-proxy`) và đối chiếu với bảng sau:

| Lý do | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `InvalidCustomerConfigurationContents` | Envoy từ chối cấu hình bạn gửi. **Cấu hình trước đó vẫn tiếp tục phục vụ traffic.** | Sửa cấu hình và gửi lại. Nếu dùng configuration archive, đảm bảo các file đóng gói được tham chiếu bằng **đường dẫn tương đối so với gốc archive**. Xem [Configuration validation](../05-envoy-configuration/02-how-envoy-runs.md#kiểm-tra-hợp-lệ-cấu-hình). |
| `CustomerKmsKeyInaccessible` | ELB for Envoy không dùng được customer managed key mã hóa cấu hình — key bị disable, đang chờ xóa, hoặc key policy không còn cấp quyền cho dịch vụ. | Bật lại key hoặc khôi phục key policy. Xem [Khi ELB for Envoy không dùng được key](06-proxy-encryption.md#khi-elb-for-envoy-không-dùng-được-key). |
| `InsufficientFreeAddressesInSubnet` | Một subnet của proxy **không đủ IP trống** cho node mới. | Giải phóng IP trong subnet đó, hoặc chuyển proxy sang subnet khác (cùng VPC) có nhiều IP trống hơn bằng [Cập nhật cài đặt mạng](04-update-network-settings.md). |
| `SecurityGroupsPerInterfaceLimitExceeded` | Proxy có **nhiều security group hơn** mức Amazon VPC cho phép trên mỗi network interface. | Giảm số security group bằng [Cập nhật cài đặt mạng](04-update-network-settings.md), hoặc xin tăng quota. Xem [Amazon VPC quotas](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html). |
| `SecurityGroupRulesPerInterfaceLimitExceeded` | Tổng số **rule** của các security group vượt mức Amazon VPC cho phép trên một network interface. | Xóa bớt rule, hoặc giảm số security group. Xem [Amazon VPC quotas](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html). |
| `InvalidSubnetID.NotFound` | Một subnet của proxy **không còn tồn tại**. | Thay subnet đã xóa bằng subnet đang tồn tại trong cùng VPC. |
| `InvalidSecurityGroupID.NotFound` và `InvalidGroup.NotFound` | Một security group của proxy không còn tồn tại. | Chỉ định security group đang tồn tại. |
| `Gateway.NotAttached` | VPC của proxy **không có internet gateway** → không gán được IP public cho proxy internet-facing. | Gắn internet gateway vào VPC và thêm route tới nó trong subnet của proxy. Xem [Enable internet access for a VPC using an internet gateway](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_Internet_Gateway.html). |
| `InvalidVpcID.NotFound` | VPC của proxy không còn tồn tại. | **Không thể chuyển proxy sang VPC khác.** [Xóa proxy](08-delete-proxy.md) và [tạo proxy mới](03-create-proxy.md) trong VPC đang tồn tại. |

- Với các lý do liên quan tới việc khởi tạo trên Amazon EC2, trường `message` là thông điệp lỗi của EC2, có tiền tố là mã lý do trong ngoặc vuông (ví dụ `[InsufficientFreeAddressesInSubnet]`). ELB for Envoy **tự động thử lại**, và lý do sẽ tự xóa khi lần thử lại thành công.
- Sau khi khắc phục nguyên nhân, proxy **tự thoát** khỏi trạng thái `action-required`. Chạy lại `aws elb-proxy get-proxy` để xác nhận trạng thái là `active`.

## Loại địa chỉ IP

Mỗi proxy có hai cài đặt: **IPv4 addressability** và **IPv6 addressability**. Mỗi cài đặt có thể là:

- `internet-facing` — proxy truy cập được **từ Internet** qua protocol đó.
- `internal` — proxy chỉ truy cập được **từ trong VPC** qua protocol đó.
- `off` — tắt protocol đó.

Quy tắc:
- IPv4 và IPv6 **không được cùng `off`**.
- **Không hỗ trợ trộn** `internet-facing` và `internal` giữa IPv4 và IPv6.
- Cấu hình địa chỉ IP **không thay đổi được (immutable)** sau khi tạo proxy. Muốn đổi → **tạo proxy mới**.

Bảng dưới cho biết DNS name được publish với từng tổ hợp và tổ hợp đó có hợp lệ không. `A` = bản ghi DNS IPv4, `AAAA` = bản ghi DNS IPv6, `A` + `AAAA` = cả hai. `my-proxy` đại diện cho `dnsName` mà API trả về.

| IPv4 \ IPv6 | OFF | INTERNAL | INTERNET-FACING |
|---|---|---|---|
| **OFF** | Không cho phép | `internal-my-proxy` (`AAAA`)<br>`dualstack.internal-my-proxy` (`AAAA`) | `dualstack.my-proxy` (`AAAA`)<br>`my-proxy` (`AAAA`) |
| **INTERNAL** | `internal-my-proxy` (`A`)<br>`dualstack.internal-my-proxy` (`A`) | `internal-my-proxy` (`A` + `AAAA`)<br>`dualstack.internal-my-proxy` (`A` + `AAAA`) | Không cho phép |
| **INTERNET-FACING** | `internal-my-proxy` (`A`)<br>`dualstack.my-proxy` (`A`)<br>`my-proxy` (`A`) | Không cho phép | `internal-my-proxy` (`A`)<br>`dualstack.my-proxy` (`A` + `AAAA`)<br>`my-proxy` (`A` + `AAAA`) |

## Quản lý địa chỉ IP

ELB for Envoy quản lý địa chỉ IP cho proxy dựa trên cấu hình địa chỉ:

- **IPv4:** proxy nhận **IPv4 private** cấp từ **CIDR block chính** của subnet. Proxy **internet-facing** nhận thêm **IPv4 public**.
- **IPv6:** proxy nhận địa chỉ IPv6 cấp từ **IPv6 CIDR block** của subnet. ELB for Envoy quyết định địa chỉ đó truy cập được công khai hay giữ private, dựa trên cài đặt addressability.
- **Dualstack:** cấp cả IPv4 và IPv6.

ELB for Envoy publish các địa chỉ này lên DNS.

## DNS name

- Mỗi proxy nhận một **DNS name riêng** khi tạo, trả về trong trường `dnsName` của API response. Đây là **endpoint chính** client dùng để gửi traffic tới proxy.
- Tùy cấu hình địa chỉ IP, ELB for Envoy có thể publish thêm các biến thể:
  - **`dualstack.<dnsName>`** — có thể phân giải ra bản ghi `A`, `AAAA` hoặc cả hai, tùy cấu hình.
  - **`internal-<dnsName>`** — được publish với mọi cấu hình **có IPv4**, hoặc khi IPv6 là `internal`. Với proxy **internal**, đây là **DNS name chính**. Với proxy **IPv4 internet-facing**, đây là DNS name bổ sung, giúp client **trong VPC** truy cập proxy qua **IPv4 private** mà **không phải đi qua Internet**.
- Bảng ánh xạ đầy đủ: xem [Loại địa chỉ IP](#loại-địa-chỉ-ip).

Dùng `dig` để kiểm tra DNS name phân giải được (thay `<dnsName>` bằng giá trị trường `dnsName`):

```bash
# Phân giải địa chỉ IPv4 (bản ghi A)
dig A <dnsName>

# Phân giải địa chỉ IPv6 (bản ghi AAAA)
dig AAAA <dnsName>
```

## Timeout của connection tracking

Một số cấu hình mạng mà dịch vụ áp dụng cho proxy giới hạn các giá trị có hiệu lực trong Envoy. Các timeout sau áp dụng cho mọi kết nối/flow cần **connection tracking của security group Amazon EC2**. Các giá trị này **không cấu hình được**.

| Timeout | Giá trị | Áp dụng cho |
|---|---|---|
| TCP established connection idle timeout | **4.000 giây** | Mọi kết nối cần connection tracking. Bạn có thể đặt TCP timeout trong Envoy, nhưng giới hạn này có thể khiến giá trị rất cao không có hiệu lực. |
| UDP timeout | **30 giây** | Mọi flow một chiều hoặc một cặp request-response cần connection tracking. |
| UDP stream timeout | **60 giây** | Mọi flow cần connection tracking. Bạn có thể đặt UDP `idle_timeout` trong Envoy, nhưng giới hạn này có thể khiến giá trị tăng thêm không có hiệu lực. |
