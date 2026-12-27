# How VPC peering connections work

> Nguồn: **Amazon VPC Peering Guide — How VPC peering connections work**
> <https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vòng đời của VPC peering connection](#1-vòng-đời-của-vpc-peering-connection)
2. [Nhiều VPC peering connection](#2-nhiều-vpc-peering-connection)
3. [Các giới hạn của VPC peering](#3-các-giới-hạn-của-vpc-peering)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các bước sau mô tả quá trình VPC peering:

1. Chủ sở hữu của *requester VPC* gửi một request tới chủ sở hữu của *accepter VPC* để tạo VPC peering connection. Accepter VPC có thể thuộc sở hữu của bạn hoặc của tài khoản AWS khác, và không được có CIDR block chồng lấn với CIDR block của requester VPC.
1. Chủ sở hữu của *accepter* VPC chấp nhận VPC peering connection request để kích hoạt VPC peering connection.
1. Để lưu lượng đi được giữa các VPC bằng địa chỉ IP private, chủ sở hữu của mỗi VPC trong VPC peering connection phải tự thêm vào một hoặc nhiều route table của VPC mình một route trỏ tới dải địa chỉ IP của VPC kia (VPC peer).
1. Nếu cần, cập nhật các quy tắc security group gắn với EC2 instance của bạn để đảm bảo lưu lượng tới và từ VPC peer không bị chặn. Nếu cả hai VPC ở cùng Region, bạn có thể tham chiếu một security group của VPC peer làm source hoặc destination cho các quy tắc inbound hoặc outbound trong security group của mình.
1. Với các tùy chọn mặc định của VPC peering connection, nếu các EC2 instance ở hai phía của VPC peering connection gọi nhau bằng public DNS hostname, hostname đó phân giải thành địa chỉ IP public của EC2 instance. Để thay đổi hành vi này, bật phân giải DNS hostname cho kết nối VPC của bạn. Sau khi bật, nếu các EC2 instance ở hai phía của VPC peering connection gọi nhau bằng public DNS hostname, hostname đó phân giải thành địa chỉ IP private của EC2 instance.

Để biết thêm thông tin, xem [VPC peering connections](../03%20-%20Peering%20connections/03-00-working-with-vpc-peering.md).

**💡 Giải thích thêm**

- **Requester** = bên gửi lời mời. **Accepter** = bên được mời.
- Chấp nhận request xong thì lưu lượng **vẫn chưa đi được**: còn phải thêm route ở **cả hai phía** (bước 3) và security group phải cho phép (bước 4).

---

<a id="vpc-peering-lifecycle"></a>

## 1. Vòng đời của VPC peering connection

**📘 Theo docs AWS**

VPC peering connection đi qua nhiều giai đoạn, bắt đầu từ khi request được khởi tạo. Ở mỗi giai đoạn, có thể có những hành động bạn thực hiện được. Khi kết thúc vòng đời, VPC peering connection vẫn hiển thị trong Amazon VPC console và trong output của API hoặc command line một khoảng thời gian.

![Vòng đời của VPC peering connection.](https://docs.aws.amazon.com/vpc/latest/peering/images/peering-lifecycle-diagram.png)

- **Initiating-request**: Một request tạo VPC peering connection đã được khởi tạo. Ở giai đoạn này, peering connection có thể thất bại, hoặc chuyển sang `pending-acceptance`.
- **Failed**: Request tạo VPC peering connection đã thất bại. Khi ở trạng thái này, nó không thể được chấp nhận, từ chối hoặc xóa. VPC peering connection thất bại vẫn hiển thị với requester trong 2 giờ.
- **Pending-acceptance**: VPC peering connection request đang chờ chủ sở hữu accepter VPC chấp nhận. Trong trạng thái này, chủ sở hữu requester VPC có thể xóa request, còn chủ sở hữu accepter VPC có thể chấp nhận hoặc từ chối request. Nếu không ai thao tác gì với request, nó hết hạn sau 7 ngày.
- **Expired**: VPC peering connection request đã hết hạn, và không chủ sở hữu VPC nào thao tác được với nó. VPC peering connection hết hạn vẫn hiển thị với cả hai chủ sở hữu VPC trong 2 ngày.
- **Rejected**: Chủ sở hữu accepter VPC đã từ chối một VPC peering connection request đang ở trạng thái `pending-acceptance`. Khi ở trạng thái này, request không thể được chấp nhận. VPC peering connection bị từ chối vẫn hiển thị với chủ sở hữu requester VPC trong 2 ngày, và với chủ sở hữu accepter VPC trong 2 giờ. Nếu request được tạo trong cùng một tài khoản AWS, request bị từ chối vẫn hiển thị trong 2 giờ.
- **Provisioning**: VPC peering connection request đã được chấp nhận và sẽ sớm ở trạng thái `active`.
- **Active**: VPC peering connection đang hoạt động, và lưu lượng có thể đi giữa các VPC (với điều kiện security group và route table của bạn cho phép luồng lưu lượng). Khi ở trạng thái này, một trong hai chủ sở hữu VPC có thể xóa VPC peering connection, nhưng không thể từ chối nó.

  > **Lưu ý**
  >
  > Nếu một sự kiện ở Region chứa VPC làm lưu lượng không đi được, trạng thái của VPC peering connection vẫn là `Active`.
- **Deleting**: Áp dụng cho một inter-Region VPC peering connection đang trong quá trình bị xóa. Chủ sở hữu của một trong hai VPC đã gửi request xóa một VPC peering connection đang `active`, hoặc chủ sở hữu requester VPC đã gửi request xóa một VPC peering connection request đang `pending-acceptance`.
- **Deleted**: Một VPC peering connection đang `active` đã bị một trong hai chủ sở hữu VPC xóa, hoặc một VPC peering connection request đang `pending-acceptance` đã bị chủ sở hữu requester VPC xóa. Khi ở trạng thái này, VPC peering connection không thể được chấp nhận hoặc từ chối. VPC peering connection vẫn hiển thị với bên đã xóa nó trong 2 giờ, và với bên kia trong 2 ngày. Nếu VPC peering connection được tạo trong cùng một tài khoản AWS, request đã xóa vẫn hiển thị trong 2 giờ.

**💡 Giải thích thêm**

- `Active` chỉ nói rằng **kết nối đã được thiết lập**, không đảm bảo lưu lượng đang thông: route table, security group hoặc sự cố ở Region vẫn có thể chặn.

---

<a id="vpc-peering-basics-multiple"></a>

## 2. Nhiều VPC peering connection

**📘 Theo docs AWS**

VPC peering connection là quan hệ một-một giữa hai VPC. Bạn có thể tạo nhiều VPC peering connection cho mỗi VPC mình sở hữu, nhưng quan hệ peering bắc cầu (transitive peering) không được hỗ trợ. Bạn không có quan hệ peering nào với những VPC mà VPC của bạn không peer trực tiếp.

Sơ đồ sau là ví dụ về một VPC peer với hai VPC khác nhau. Có hai VPC peering connection: VPC A peer với cả VPC B và VPC C. VPC B và VPC C không peer với nhau, và bạn không thể dùng VPC A làm điểm trung chuyển cho peering giữa VPC B và VPC C. Nếu muốn định tuyến lưu lượng giữa VPC B và VPC C, bạn phải tạo một VPC peering connection riêng giữa chúng.

![Một VPC peer với hai VPC.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-vpc-peered-to-two.png)

**💡 Giải thích thêm**

```text
B ── A ── C      B tới A: được.  A tới C: được.  B tới C qua A: KHÔNG.
```

---

<a id="vpc-peering-limitations"></a>

## 3. Các giới hạn của VPC peering

**📘 Theo docs AWS**

Hãy cân nhắc các giới hạn sau của VPC peering connection. Trong một số trường hợp, bạn có thể dùng transit gateway attachment thay cho VPC peering connection. Để biết thêm thông tin, xem [Example transit gateway scenarios](https://docs.aws.amazon.com/vpc/latest/tgw/how-transit-gateways-work.html#TGW_Scenarios) trong *Amazon VPC Transit Gateways*.

**Kết nối**

- Có quota về số VPC peering connection đang hoạt động và đang chờ cho mỗi VPC. Để biết thêm thông tin, xem [VPC peering connection quotas for an account](../07%20-%20Quotas/07-00-vpc-peering-connection-quotas.md).
- Bạn không thể có nhiều hơn một VPC peering connection giữa hai VPC tại cùng một thời điểm.
- Các tag bạn tạo cho VPC peering connection chỉ được áp dụng trong tài khoản hoặc Region nơi bạn tạo chúng.
- Bạn không thể kết nối tới hoặc truy vấn Amazon DNS server trong VPC peer.
- Nếu IPv4 CIDR block của một VPC trong VPC peering connection nằm ngoài các dải địa chỉ IPv4 private do [RFC 1918](http://www.faqs.org/rfcs/rfc1918.html) quy định, private DNS hostname của VPC đó không thể được phân giải thành địa chỉ IP private. Để phân giải private DNS hostname thành địa chỉ IP private, bạn có thể bật hỗ trợ phân giải DNS cho VPC peering connection. Để biết thêm thông tin, xem [Enable DNS resolution for a VPC peering connection](../03%20-%20Peering%20connections/03-05-vpc-peering-dns.md).
- Bạn có thể cho phép các tài nguyên ở hai phía của VPC peering connection giao tiếp qua IPv6. Bạn phải liên kết một IPv6 CIDR block với mỗi VPC, bật giao tiếp IPv6 cho các instance trong các VPC, và định tuyến lưu lượng IPv6 dành cho VPC peer tới VPC peering connection.
- Unicast reverse path forwarding trong VPC peering connection không được hỗ trợ. Để biết thêm thông tin, xem [Routing for response traffic](../04%20-%20Common%20VPC%20peering%20configurations/04-02-peering-configurations-partial-access.md#peering-incorrect-response-routing).

**CIDR block chồng lấn**

- Bạn không thể tạo VPC peering connection giữa các VPC có IPv4 hoặc IPv6 CIDR block trùng nhau hoặc chồng lấn.
- Nếu bạn có nhiều IPv4 CIDR block, bạn không thể tạo VPC peering connection nếu bất kỳ CIDR block nào chồng lấn, kể cả khi bạn chỉ định dùng các CIDR block không chồng lấn hoặc chỉ dùng IPv6 CIDR block.

**Transitive peering**

- VPC peering không hỗ trợ quan hệ peering bắc cầu. Ví dụ, nếu có VPC peering connection giữa VPC A và VPC B, và giữa VPC A và VPC C, bạn không thể định tuyến lưu lượng từ VPC B tới VPC C qua VPC A. Để định tuyến lưu lượng giữa VPC B và VPC C, bạn phải tạo một VPC peering connection giữa chúng. Để biết thêm thông tin, xem [Three VPCs peered together](../04%20-%20Common%20VPC%20peering%20configurations/04-01-peering-configurations-full-access.md#three-vpcs-full-access).

**Định tuyến edge to edge qua gateway hoặc kết nối riêng**

- Nếu VPC A có internet gateway, các tài nguyên trong VPC B không thể dùng internet gateway trong VPC A để truy cập internet.
- Nếu VPC A có một thiết bị NAT cung cấp truy cập internet cho các subnet trong VPC A, các tài nguyên trong VPC B không thể dùng thiết bị NAT trong VPC A để truy cập internet.
- Nếu VPC A có kết nối VPN tới mạng công ty, các tài nguyên trong VPC B không thể dùng kết nối VPN đó để giao tiếp với mạng công ty.
- Nếu VPC A có kết nối Direct Connect tới mạng công ty, các tài nguyên trong VPC B không thể dùng kết nối Direct Connect đó để giao tiếp với mạng công ty.
- Nếu VPC A có một gateway endpoint cung cấp kết nối tới Amazon S3 cho các private subnet trong VPC A, các tài nguyên trong VPC B không thể dùng gateway endpoint đó để truy cập Amazon S3.

**Inter-Region VPC peering connection**

- Với jumbo frame, Maximum Transmission Unit (MTU) giữa các VPC peering connection trong cùng Region là 9001 byte. MTU của inter-Region VPC peering connection là 8500 byte. Để biết thêm về jumbo frame, xem [Jumbo frames (9001 MTU)](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html#jumbo_frame_instances) trong *Amazon EC2 User Guide*.
- Bạn phải bật hỗ trợ phân giải DNS cho VPC peering connection để phân giải private DNS hostname của VPC được peer thành địa chỉ IP private, kể cả khi IPv4 CIDR của VPC nằm trong các dải địa chỉ IPv4 private do RFC 1918 quy định.

**VPC và subnet được share**

- Chỉ chủ sở hữu VPC mới có thể làm việc với (describe, tạo, chấp nhận, từ chối, sửa hoặc xóa) peering connection. Participant không thể làm việc với peering connection. Để biết thêm thông tin, xem [Share your VPC with other accounts](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-sharing.html) trong *Amazon VPC User Guide*.

**💡 Giải thích thêm**

- Các giới hạn "transitive" và "edge to edge" cùng một ý: peering chỉ cho đi tới **chính các tài nguyên trong VPC kia**, không cho đi **xuyên qua** VPC kia để tới nơi khác (VPC thứ ba, internet, mạng công ty, S3).
