# Start using Elastic IP addresses

> Nguồn: **Amazon VPC User Guide — Start using Elastic IP addresses**
> <https://docs.aws.amazon.com/vpc/latest/userguide/WorkWithEIPs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấp phát địa chỉ Elastic IP](#1-cấp-phát-địa-chỉ-elastic-ip)
2. [Liên kết địa chỉ Elastic IP](#2-liên-kết-địa-chỉ-elastic-ip)
3. [Hủy liên kết địa chỉ Elastic IP](#3-hủy-liên-kết-địa-chỉ-elastic-ip)
4. [Chuyển địa chỉ Elastic IP](#4-chuyển-địa-chỉ-elastic-ip)
5. [Giải phóng địa chỉ Elastic IP](#5-giải-phóng-địa-chỉ-elastic-ip)
6. [Khôi phục địa chỉ Elastic IP](#6-khôi-phục-địa-chỉ-elastic-ip)
7. [Tổng quan dòng lệnh](#7-tổng-quan-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các phần sau mô tả cách bắt đầu dùng địa chỉ Elastic IP.

---

<a id="allocate-eip"></a>

## 1. Cấp phát địa chỉ Elastic IP

**📘 Theo docs AWS**

Trước khi dùng một Elastic IP, bạn phải cấp phát một địa chỉ để dùng trong VPC.

**Cấp phát địa chỉ Elastic IP**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn **Allocate Elastic IP address**.
1. (Tùy chọn) Khi cấp phát một địa chỉ Elastic IP (EIP), bạn chọn **Network border group** để cấp phát EIP trong đó. Network border group là một tập hợp các Availability Zone (AZ), Local Zone hoặc Wavelength Zone mà từ đó AWS quảng bá một địa chỉ public IP. Local Zone và Wavelength Zone có thể có network border group khác với các AZ trong một Region, để đảm bảo độ trễ hoặc khoảng cách vật lý tối thiểu giữa mạng AWS và khách hàng truy cập tài nguyên trong các Zone này.

   > **Quan trọng**
   >
   > Bạn phải cấp phát EIP trong cùng network border group với tài nguyên AWS sẽ được liên kết với EIP. Một EIP trong một network border group chỉ được quảng bá trong các zone thuộc network border group đó, không phải trong các zone khác thuộc network border group khác.

   Nếu bạn đã bật Local Zone hoặc Wavelength Zone (để biết thêm thông tin, xem [Enable a Local Zone](https://docs.aws.amazon.com/local-zones/latest/ug/getting-started.html#getting-started-find-local-zone) hoặc [Enable Wavelength Zones](https://docs.aws.amazon.com/wavelength/latest/developerguide/get-started-wavelength.html#enable-zone-group)), bạn có thể chọn network border group cho AZ, Local Zone hoặc Wavelength Zone. Hãy chọn network border group cẩn thận, vì EIP và tài nguyên AWS liên kết với nó phải nằm trong cùng network border group. Bạn có thể dùng EC2 console để xem network border group của các Availability Zone, Local Zone hoặc Wavelength Zone (xem [Local Zones](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-regions-availability-zones.html#concepts-local-zones)). Thông thường, mọi Availability Zone trong một Region thuộc cùng một network border group, còn Local Zone hoặc Wavelength Zone thuộc các network border group riêng.

   Nếu bạn không bật Local Zone hoặc Wavelength Zone, khi cấp phát EIP, network border group đại diện cho mọi AZ của Region (chẳng hạn `us-west-2`) được định sẵn cho bạn và bạn không thể đổi. Điều này nghĩa là EIP bạn cấp phát vào network border group này sẽ được quảng bá trong mọi AZ của Region bạn đang dùng.
1. Với **Public IPv4 address pool**, chọn một trong các mục sau:
   - **Amazon's pool of IP addresses** — Nếu bạn muốn địa chỉ IPv4 được cấp phát từ pool địa chỉ IP của Amazon.
   - **My pool of public IPv4 addresses** — Nếu bạn muốn cấp phát địa chỉ IPv4 từ một pool địa chỉ IP bạn đã mang vào tài khoản AWS. Tùy chọn này bị vô hiệu hóa nếu bạn không có pool địa chỉ IP nào.
   - **Customer owned pool of IPv4 addresses** — Nếu bạn muốn cấp phát địa chỉ IPv4 từ một pool tạo từ mạng on-premises để dùng với Outpost. Tùy chọn này chỉ có nếu bạn có Outpost.
1. (Tùy chọn) Thêm hoặc gỡ tag.

   [Thêm tag] Chọn **Add new tag** và làm như sau:
   - Với **Key**, nhập tên key.
   - Với **Value**, nhập giá trị của key.

   [Gỡ tag] Chọn **Remove** ở bên phải Key và Value của tag.
1. Chọn **Allocate**.

---

<a id="associate-eip"></a>

## 2. Liên kết địa chỉ Elastic IP

**📘 Theo docs AWS**

Bạn có thể liên kết một Elastic IP với một instance đang chạy hoặc một network interface trong VPC.

Sau khi bạn liên kết địa chỉ Elastic IP với instance, instance nhận được một public DNS hostname nếu DNS hostname được bật. Để biết thêm thông tin, xem [DNS attributes for your VPC](../05%20-%20Virtual%20private%20clouds/05-08-00-vpc-dns.md).

**Liên kết địa chỉ Elastic IP với instance hoặc network interface**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn một địa chỉ Elastic IP được cấp phát để dùng với VPC (cột **Scope** có giá trị `vpc`), rồi chọn **Actions**, **Associate Elastic IP address**.
1. Chọn **Instance** hoặc **Network interface**, rồi chọn ID của instance hoặc network interface. Chọn địa chỉ private IP để liên kết với địa chỉ Elastic IP. Chọn **Associate**.

---

<a id="disassociate-eip"></a>

## 3. Hủy liên kết địa chỉ Elastic IP

**📘 Theo docs AWS**

Để đổi tài nguyên mà địa chỉ Elastic IP liên kết, trước tiên bạn phải hủy liên kết nó khỏi tài nguyên đang liên kết.

**Hủy liên kết địa chỉ Elastic IP**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn địa chỉ Elastic IP, rồi chọn **Actions**, **Disassociate Elastic IP address**.
1. Khi được hỏi, chọn **Disassociate**.

---

<a id="transfer-EIPs-intro"></a>

## 4. Chuyển địa chỉ Elastic IP

**📘 Theo docs AWS**

Phần này mô tả cách chuyển (transfer) địa chỉ Elastic IP từ tài khoản AWS này sang tài khoản AWS khác. Việc này có ích trong các tình huống sau:

- **Tái cơ cấu tổ chức** – Dùng chuyển địa chỉ Elastic IP để nhanh chóng chuyển workload từ tài khoản AWS này sang tài khoản khác. Bạn không phải chờ các địa chỉ Elastic IP mới được đưa vào allowlist trong security group và NACL.
- **Quản trị bảo mật tập trung** – Dùng một tài khoản bảo mật AWS tập trung để theo dõi và chuyển các địa chỉ Elastic IP đã được kiểm duyệt về tuân thủ bảo mật.
- **Khôi phục sau thảm họa** – Dùng chuyển địa chỉ Elastic IP để nhanh chóng ánh xạ lại IP cho các workload public trên internet trong các tình huống khẩn cấp.

Chuyển địa chỉ Elastic IP không mất phí.

<a id="using-instance-addressing-eips-transfer-enable"></a>

### 4.1. Bật chuyển địa chỉ Elastic IP

Phần này mô tả cách chấp nhận một địa chỉ Elastic IP được chuyển. Lưu ý các giới hạn sau liên quan tới việc bật chuyển địa chỉ Elastic IP:

- Bạn có thể chuyển địa chỉ Elastic IP từ bất kỳ tài khoản AWS nào (tài khoản nguồn - source account) sang bất kỳ tài khoản AWS nào khác trong cùng AWS Region (tài khoản nhận - transfer account).
- Khi bạn chuyển một địa chỉ Elastic IP, có một quá trình bắt tay hai bước giữa các tài khoản AWS. Khi tài khoản nguồn bắt đầu chuyển, tài khoản nhận có bảy ngày để chấp nhận việc chuyển địa chỉ Elastic IP. Trong bảy ngày đó, tài khoản nguồn có thể xem lượt chuyển đang chờ (ví dụ trong AWS console hoặc bằng lệnh AWS CLI [describe-address-transfers](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-address-transfers.html)). Sau bảy ngày, lượt chuyển hết hạn và quyền sở hữu địa chỉ Elastic IP trở về tài khoản nguồn.
- Tài khoản nguồn xem được các lượt chuyển đã chấp nhận (ví dụ trong AWS console hoặc bằng lệnh AWS CLI [describe-address-transfers](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-address-transfers.html)) trong 14 ngày sau khi được chấp nhận.
- AWS không thông báo cho tài khoản nhận về các yêu cầu chuyển địa chỉ Elastic IP đang chờ. Chủ tài khoản nguồn phải báo cho chủ tài khoản nhận biết có một yêu cầu chuyển địa chỉ Elastic IP mà họ phải chấp nhận.
- Mọi tag liên kết với địa chỉ Elastic IP được chuyển sẽ bị reset khi việc chuyển hoàn tất.
- Bạn không thể chuyển các địa chỉ Elastic IP được cấp phát từ các pool địa chỉ public IPv4 bạn mang vào tài khoản AWS – thường gọi là pool địa chỉ Bring Your Own IP (BYOIP).
- Nếu bạn cố chuyển một địa chỉ Elastic IP có reverse DNS record liên kết, bạn có thể bắt đầu quá trình chuyển. Tuy nhiên, tài khoản nhận không thể chấp nhận cho đến khi DNS record liên kết được gỡ.
- Nếu bạn đã bật và cấu hình AWS Outposts, có thể bạn đã cấp phát địa chỉ Elastic IP từ một customer-owned IP address pool (CoIP). Bạn không thể chuyển các địa chỉ Elastic IP được cấp phát từ CoIP. Tuy nhiên, bạn có thể dùng AWS RAM để chia sẻ CoIP với tài khoản khác. Để biết thêm thông tin, xem [Customer-owned IP addresses](https://docs.aws.amazon.com/outposts/latest/userguide/routing.html#ip-addressing) trong *AWS Outposts User Guide*.
- Bạn có thể dùng Amazon VPC IPAM để theo dõi việc chuyển địa chỉ Elastic IP tới các tài khoản trong một tổ chức của AWS Organizations. Để biết thêm thông tin, xem [View IP address history](https://docs.aws.amazon.com/vpc/latest/ipam/view-history-cidr-ipam.html). Nếu một địa chỉ Elastic IP được chuyển sang tài khoản AWS bên ngoài tổ chức, lịch sử kiểm toán IPAM của địa chỉ Elastic IP đó bị mất.

Các bước này phải do tài khoản nguồn thực hiện.

**Bật chuyển địa chỉ Elastic IP**

1. Đảm bảo bạn đang dùng tài khoản AWS nguồn.
1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn một hoặc nhiều địa chỉ Elastic IP cần bật chuyển rồi chọn **Actions**, **Enable transfer**.
1. Nếu đang chuyển nhiều địa chỉ Elastic IP, bạn sẽ thấy tùy chọn **Transfer type**. Chọn một trong các tùy chọn sau:
   - Chọn **Single account** nếu bạn chuyển các địa chỉ Elastic IP tới một tài khoản AWS duy nhất.
   - Chọn **Multiple accounts** nếu bạn chuyển các địa chỉ Elastic IP tới nhiều tài khoản AWS.
1. Ở **Transfer account ID**, nhập ID của các tài khoản AWS mà bạn muốn chuyển địa chỉ Elastic IP tới.
1. Xác nhận việc chuyển bằng cách nhập **enable** vào ô văn bản.
1. Chọn **Submit**.
1. Để chấp nhận việc chuyển, xem [Chấp nhận địa chỉ Elastic IP được chuyển](#using-instance-addressing-eips-transfer-accept). Để tắt việc chuyển, xem [Tắt chuyển địa chỉ Elastic IP](#using-instance-addressing-eips-transfer-disable).

<a id="using-instance-addressing-eips-transfer-disable"></a>

### 4.2. Tắt chuyển địa chỉ Elastic IP

Phần này mô tả cách tắt một lượt chuyển Elastic IP sau khi đã bật.

Các bước này phải do tài khoản nguồn đã bật việc chuyển thực hiện.

**Tắt chuyển địa chỉ Elastic IP**

1. Đảm bảo bạn đang dùng tài khoản AWS nguồn.
1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Trong danh sách tài nguyên Elastic IP, đảm bảo bạn đã bật thuộc tính hiển thị cột **Transfer status**.
1. Chọn một hoặc nhiều địa chỉ Elastic IP có **Transfer status** là **Pending**, rồi chọn **Actions**, **Disable transfer**.
1. Xác nhận bằng cách nhập **disable** vào ô văn bản.
1. Chọn **Submit**.

<a id="using-instance-addressing-eips-transfer-accept"></a>

### 4.3. Chấp nhận địa chỉ Elastic IP được chuyển

Phần này mô tả cách chấp nhận một địa chỉ Elastic IP được chuyển.

Khi bạn chuyển một địa chỉ Elastic IP, có một quá trình bắt tay hai bước giữa các tài khoản AWS. Khi tài khoản nguồn bắt đầu chuyển, tài khoản nhận có bảy ngày để chấp nhận việc chuyển địa chỉ Elastic IP. Trong bảy ngày đó, tài khoản nguồn có thể xem lượt chuyển đang chờ (ví dụ trong AWS console hoặc bằng lệnh AWS CLI [describe-address-transfers](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-address-transfers.html)). Sau bảy ngày, lượt chuyển hết hạn và quyền sở hữu địa chỉ Elastic IP trở về tài khoản nguồn.

Khi chấp nhận việc chuyển, lưu ý các ngoại lệ sau có thể xảy ra và cách giải quyết:

- **AddressLimitExceeded**: Nếu tài khoản nhận đã vượt quota địa chỉ Elastic IP, tài khoản nguồn vẫn bật được việc chuyển địa chỉ Elastic IP, nhưng ngoại lệ này xảy ra khi tài khoản nhận cố chấp nhận việc chuyển. Mặc định, mọi tài khoản AWS bị giới hạn ở 5 địa chỉ Elastic IP mỗi Region. Xem [Elastic IP address limit](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html#using-instance-addressing-limit) trong *Amazon EC2 User Guide* để biết cách tăng giới hạn.
- **InvalidTransfer.AddressCustomPtrSet**: Địa chỉ Elastic IP bạn đang cố chuyển được cấu hình dùng reverse DNS lookup. Tài khoản nguồn vẫn bật được việc chuyển cho địa chỉ Elastic IP. Tuy nhiên, ngoại lệ này xảy ra khi tài khoản nhận cố chấp nhận việc chuyển. Để giải quyết, tài khoản nguồn phải gỡ DNS record của địa chỉ Elastic IP. Để biết thêm thông tin, xem [Remove a reverse DNS record](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html#Using_Elastic_Addressing_Reverse_DNS) trong *Amazon EC2 User Guide*.
- **InvalidTransfer.AddressAssociated**: Nếu một địa chỉ Elastic IP đang liên kết với một ENI hoặc EC2 instance, tài khoản nguồn vẫn bật được việc chuyển địa chỉ Elastic IP, nhưng ngoại lệ này xảy ra khi tài khoản nhận cố chấp nhận việc chuyển. Để giải quyết, tài khoản nguồn phải hủy liên kết địa chỉ Elastic IP. Để biết thêm thông tin, xem [Disassociate an Elastic IP address](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html#using-instance-addressing-eips-associating-different) trong *Amazon EC2 User Guide*.

Với các ngoại lệ khác, [liên hệ Support](https://aws.amazon.com/contact-us/).

Các bước này phải do tài khoản nhận thực hiện.

**Chấp nhận việc chuyển địa chỉ Elastic IP**

1. Đảm bảo bạn đang dùng tài khoản nhận.
1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn **Actions**, **Accept transfer**.
1. Khi bạn chấp nhận việc chuyển, không tag nào liên kết với địa chỉ Elastic IP được chuyển theo cùng địa chỉ đó. Nếu bạn muốn định nghĩa tag **Name** cho địa chỉ Elastic IP đang chấp nhận, chọn **Create a tag with a key of 'Name' and a value that you specify**.
1. Nhập địa chỉ Elastic IP bạn muốn chuyển.
1. Nếu bạn chấp nhận nhiều địa chỉ Elastic IP được chuyển, chọn **Add address** để nhập thêm một địa chỉ Elastic IP.
1. Chọn **Submit**.

**💡 Giải thích thêm**

- Câu mở đầu của mục 4.1 trong trang gốc ghi "how to **accept**", nhưng cả mục nói về việc **bật** chuyển, do tài khoản nguồn làm. Nhiều khả năng AWS chép nhầm từ mục 4.3.
- Trình tự: tài khoản nguồn **bật** (4.1) → tự báo cho tài khoản nhận → tài khoản nhận **chấp nhận** trong 7 ngày (4.3).

---

<a id="release-eip"></a>

## 5. Giải phóng địa chỉ Elastic IP

**📘 Theo docs AWS**

Nếu không còn cần một địa chỉ Elastic IP, AWS khuyến nghị bạn giải phóng nó. Bạn bị tính phí cho mọi địa chỉ Elastic IP được cấp phát để dùng với VPC, kể cả khi nó không liên kết với instance nào. Địa chỉ Elastic IP không được đang liên kết với một instance hoặc network interface.

**Giải phóng địa chỉ Elastic IP**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Elastic IPs**.
1. Chọn địa chỉ Elastic IP, rồi chọn **Actions**, **Release Elastic IP addresses**.
1. Khi được hỏi, chọn **Release**.

---

<a id="recover-eip"></a>

## 6. Khôi phục địa chỉ Elastic IP

**📘 Theo docs AWS**

Nếu bạn giải phóng một địa chỉ Elastic IP nhưng đổi ý, có thể bạn khôi phục được nó. Bạn không thể khôi phục địa chỉ Elastic IP nếu nó đã được cấp phát cho tài khoản AWS khác, hoặc nếu việc khôi phục khiến bạn vượt quota địa chỉ Elastic IP.

Bạn có thể khôi phục địa chỉ Elastic IP bằng Amazon EC2 API hoặc một công cụ dòng lệnh.

**Khôi phục địa chỉ Elastic IP bằng AWS CLI**

Dùng lệnh [allocate-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/allocate-address.html) và chỉ định địa chỉ IP bằng tham số `--address`.

```
aws ec2 allocate-address --domain vpc --address 203.0.113.3
```

---

<a id="eip-api-cli"></a>

## 7. Tổng quan dòng lệnh

**📘 Theo docs AWS**

Bạn có thể thực hiện các tác vụ mô tả trong phần này bằng dòng lệnh hoặc API. Để biết thêm về các giao diện dòng lệnh và danh sách các API action có sẵn, xem [Working with Amazon VPC](../01%20-%20What%20is%20Amazon%20VPC/01-00-what-is-amazon-vpc.md#VPCInterfaces).

**Chấp nhận việc chuyển địa chỉ Elastic IP**

- [accept-address-transfer](https://docs.aws.amazon.com/cli/latest/reference/ec2/accept-address-transfer.html) (AWS CLI)
- [Approve-EC2AddressTransfer](https://docs.aws.amazon.com/powershell/latest/reference/items/Approve-EC2AddressTransfer.html) (AWS Tools for Windows PowerShell)

**Cấp phát địa chỉ Elastic IP**

- [allocate-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/allocate-address.html) (AWS CLI)
- [New-EC2Address](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Address.html) (AWS Tools for Windows PowerShell)

**Liên kết địa chỉ Elastic IP với instance hoặc network interface**

- [associate-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-address.html) (AWS CLI)
- [Register-EC2Address](https://docs.aws.amazon.com/powershell/latest/reference/items/Register-EC2Address.html) (AWS Tools for Windows PowerShell)

**Mô tả các lượt chuyển địa chỉ Elastic IP**

- [describe-address-transfers](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-address-transfers.html) (AWS CLI)
- [Get-EC2AddressTransfer](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2AddressTransfer.html) (AWS Tools for Windows PowerShell)

**Tắt chuyển địa chỉ Elastic IP**

- [disable-address-transfer](https://docs.aws.amazon.com/cli/latest/reference/ec2/disable-address-transfer.html) (AWS CLI)
- [Disable-EC2AddressTransfer](https://docs.aws.amazon.com/powershell/latest/reference/items/Disable-EC2AddressTransfer.html) (AWS Tools for Windows PowerShell)

**Hủy liên kết địa chỉ Elastic IP**

- [disassociate-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-address.html) (AWS CLI)
- [Unregister-EC2Address](https://docs.aws.amazon.com/powershell/latest/reference/items/Unregister-EC2Address.html) (AWS Tools for Windows PowerShell)

**Bật chuyển địa chỉ Elastic IP**

- [enable-address-transfer](https://docs.aws.amazon.com/cli/latest/reference/ec2/enable-address-transfer.html) (AWS CLI)
- [Enable-EC2AddressTransfer](https://docs.aws.amazon.com/powershell/latest/reference/items/Enable-EC2AddressTransfer.html) (AWS Tools for Windows PowerShell)

**Giải phóng địa chỉ Elastic IP**

- [release-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/release-address.html) (AWS CLI)
- [Remove-EC2Address](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2Address.html) (AWS Tools for Windows PowerShell)

**Gắn tag cho địa chỉ Elastic IP**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) (AWS Tools for Windows PowerShell)

**Xem các địa chỉ Elastic IP**

- [describe-addresses](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-addresses.html) (AWS CLI)
- [Get-EC2Address](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2Address.html) (AWS Tools for Windows PowerShell)
