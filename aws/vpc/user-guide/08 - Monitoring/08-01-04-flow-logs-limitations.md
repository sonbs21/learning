# Flow log limitations

> Nguồn: **Amazon VPC User Guide — Flow log limitations**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-limitations.html>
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

Để dùng flow log, bạn cần biết các giới hạn sau:

- Sau khi tạo flow log, bạn sẽ không thấy dữ liệu flow log cho đến khi có traffic hoạt động trên network interface, subnet hoặc VPC đã chọn.
- Bạn không thể bật flow log cho các VPC được peering với VPC của bạn, trừ khi peer VPC nằm trong tài khoản của bạn.
- Sau khi tạo flow log, bạn không thể đổi cấu hình hoặc định dạng flow log record của nó. Ví dụ, bạn không thể liên kết một IAM role khác với flow log, hoặc thêm hay gỡ field trong flow log record. Thay vào đó, bạn có thể xóa flow log và tạo flow log mới với cấu hình cần thiết.
- Nếu network interface có nhiều địa chỉ IPv4 và traffic được gửi tới một địa chỉ private IPv4 phụ, flow log hiển thị địa chỉ private IPv4 chính trong field `dstaddr`. Để ghi lại địa chỉ IP đích ban đầu, tạo flow log có field `pkt-dstaddr`.
- Nếu traffic được gửi tới một network interface và đích không phải bất kỳ địa chỉ IP nào của network interface, flow log hiển thị địa chỉ private IPv4 chính trong field `dstaddr`. Để ghi lại địa chỉ IP đích ban đầu, tạo flow log có field `pkt-dstaddr`.
- Nếu traffic được gửi từ một network interface và nguồn không phải bất kỳ địa chỉ IP nào của network interface, hành vi phụ thuộc vào hướng luồng. Với luồng egress, flow log hiển thị địa chỉ private IPv4 chính trong field `srcaddr`. Để ghi lại địa chỉ IP nguồn ban đầu, tạo flow log có field `pkt-srcaddr`.

  Nếu log record là của một luồng ingress vào network interface, private IP chính của network interface sẽ không được hiển thị trong field `srcaddr`.
- Khi network interface gắn vào một [Nitro-based instance](https://docs.aws.amazon.com/ec2/latest/instancetypes/ec2-nitro-instances.html), aggregation interval luôn là 1 phút hoặc ít hơn, bất kể aggregation interval tối đa đã chỉ định.
- Với các field `pkt-srcaddr` và `pkt-dstaddr`, nếu tầng trung gian có bật Client IP address Preservation, field này có thể hiển thị Client IP được giữ lại thay vì địa chỉ IP của tầng trung gian.
- Với field `traffic-path`, giá trị giống nhau cho các luồng qua tài nguyên trong cùng VPC và các luồng qua Outpost local gateway.
- Một số flow log record có thể bị bỏ qua trong aggregation interval (xem *log-status* trong [Available fields](08-01-02-flow-log-records.md#flow-logs-fields)). Điều này có thể do giới hạn dung lượng nội bộ của AWS hoặc lỗi nội bộ. Nếu bạn dùng AWS Cost Explorer để xem phí VPC flow log và một số flow log bị bỏ qua trong aggregation interval, số flow log báo trong AWS Cost Explorer sẽ cao hơn số flow log Amazon VPC đã publish.
- Nếu bạn dùng [VPC Block Public Access (BPA)](../09%20-%20Security/09-09-02-security-vpc-bpa-assess-impact-main.md#security-vpc-bpa-fl):
  - Flow log của VPC BPA không gồm các [record bị bỏ qua](08-01-03-flow-logs-records-examples.md#flow-log-example-no-data).
  - Flow log của VPC BPA không gồm [`bytes`](08-01-02-flow-log-records.md#flow-logs-fields) kể cả khi bạn đưa field `bytes` vào flow log.
- VPC Flow Logs hỗ trợ tối đa 250 subscription cho mỗi tài nguyên trong mỗi tài khoản. Để tạo thêm subscription trên một tài nguyên đã đạt giới hạn này, trước tiên bạn phải xóa các subscription đang có.

Flow log không ghi lại toàn bộ IP traffic. Các loại traffic sau không được ghi log:

- Traffic do instance tạo ra khi liên hệ với Amazon DNS server. Nếu bạn dùng DNS server của riêng mình, toàn bộ traffic tới DNS server đó được ghi log.
- Traffic do Windows instance tạo ra để kích hoạt giấy phép Amazon Windows.
- Traffic tới và từ `169.254.169.254` cho instance metadata.
- Traffic tới và từ `169.254.169.123` cho Amazon Time Sync Service.
- DHCP traffic.
- Source traffic của [traffic được mirror](https://docs.aws.amazon.com/vpc/latest/mirroring/traffic-mirroring-how-it-works.html). Bạn chỉ thấy target traffic của traffic được mirror.
- Traffic tới địa chỉ IP dành riêng cho default VPC router.
- Traffic giữa một endpoint network interface và một Network Load Balancer network interface.
- Address Resolution Protocol (ARP) traffic.
- Traffic trên một regional NAT gateway tồn tại ngắn, bị xóa vài phút sau khi tạo.

Các giới hạn riêng cho field ECS có trong version 7:

- Field ECS không được tính nếu các ECS task bên dưới không thuộc sở hữu của chủ flow log subscription.

  Ví dụ, giả sử bạn chia sẻ một subnet (`SubnetA`) với tài khoản khác (`AccountB`), rồi tạo flow log subscription cho `SubnetA`. Nếu `AccountB` khởi chạy ECS task trong shared subnet, subscription của bạn nhận traffic log từ các task đó. Tuy nhiên, field ECS của các log này không được tính vì lý do bảo mật.
- Nếu bạn tạo flow log subscription có field ECS ở cấp tài nguyên VPC/Subnet, traffic do các network interface không phải ECS tạo ra cũng được phân phối cho subscription của bạn. Giá trị các field ECS sẽ là '-' với IP traffic không phải ECS. Ví dụ, bạn có một subnet (`subnet-000000`) và tạo một flow log subscription cho subnet này có field ECS (`fl-00000000`). Trong `subnet-000000`, bạn khởi chạy một EC2 instance (`i-0000000`) kết nối internet và đang tạo IP traffic. Bạn cũng khởi chạy một ECS task đang chạy (`ECS-Task-1`) trong cùng subnet. Vì cả `i-0000000` và `ECS-Task-1` đều tạo IP traffic, flow log subscription `fl-00000000` sẽ phân phối traffic log của cả hai. Tuy nhiên, chỉ `ECS-Task-1` có ECS metadata thực sự cho các field ECS bạn đưa vào logFormat. Với traffic liên quan tới `i-0000000`, các field này sẽ có giá trị '-'.
- `ecs-container-id` và `ecs-second-container-id` được sắp theo thứ tự dịch vụ VPC Flow Logs nhận chúng từ ECS event stream. Không đảm bảo chúng theo cùng thứ tự bạn thấy trên ECS console hoặc trong API call DescribeTask. Nếu một container chuyển sang trạng thái STOPPED trong khi task vẫn đang chạy, nó có thể tiếp tục xuất hiện trong log.
- ECS metadata và IP traffic log đến từ hai nguồn khác nhau. AWS bắt đầu tính ECS traffic ngay khi lấy được mọi thông tin cần thiết từ các dependency phía trên.

  Sau khi bạn khởi động một task mới, AWS bắt đầu tính các field ECS khi cả hai điều kiện sau được đáp ứng: AWS nhận được IP traffic của network interface bên dưới, và nhận được ECS event chứa metadata của ECS task cho biết task đang chạy.

  Sau khi bạn dừng một task, AWS ngừng tính các field ECS khi cả hai điều kiện sau được đáp ứng: AWS không còn nhận được IP traffic của network interface bên dưới (hoặc nhận được IP traffic bị trễ hơn một ngày), và nhận được ECS event chứa metadata của ECS task cho biết task không còn chạy.
- Chỉ hỗ trợ các ECS task khởi chạy ở [network mode](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/task-networking.html) `awsvpc`.

Các giới hạn riêng cho field `encryption-status`:

- Trạng thái mã hóa có thể là '-' (không có) ở một số luồng, do một số network appliance bị giới hạn trong việc báo trạng thái mã hóa. Người dùng có thể bỏ qua các luồng này khi phân tích.
- Hiển thị là encrypted ở monitor mode không có nghĩa là luồng sẽ được phép ở enforce mode. Và ngược lại.
  - Nếu một luồng được mã hóa ở monitor mode, nó có thể không tuân thủ ở enforce mode:
    - Nếu luồng liên quan tới một ENI do dịch vụ AWS tạo, dịch vụ đó cần hỗ trợ Encryption Controls.
    - Nếu luồng đi qua VPC peering, VPC được peering có thể không bắt buộc Encryption Controls.
  - Nếu một luồng không được mã hóa ở monitor mode, nó vẫn có thể tuân thủ ở enforce mode, nếu dịch vụ liên quan tới luồng được thêm làm exclusion.

Các giới hạn riêng cho các field Flow Logs Amazon EC2 Tags có trong version 11:

- Các field tag không được tính nếu tag trên tài nguyên không thuộc sở hữu của chủ flow log subscription.

  Ví dụ, giả sử bạn chia sẻ một subnet (`SubnetA`) với tài khoản khác (`AccountB`), rồi tạo flow log subscription cho `SubnetA` có field tag trên network-interface. Nếu `AccountB` khởi chạy một network-interface có tag với key bạn đã cấu hình, subscription của bạn nhận traffic log của network-interface do `AccountB` khởi chạy, nhưng các field tag do subscription cấu hình không được tính vì lý do bảo mật. Bạn có thể gắn tag cho network-interface do `AccountB` khởi chạy để hiển thị tag nếu muốn.
- Nếu bạn tạo flow log subscription có field Tag ở cấp tài nguyên VPC/Subnet, traffic do các network interface không có tag tạo ra cũng được phân phối cho subscription của bạn. Giá trị các field Tag sẽ là '-' với tài nguyên không có tag.
- Auto Scaling group không hiển thị được tag nào nếu được đặt tên là '-', vì đây là ký tự dành riêng để chỉ giá trị bị thiếu/không có.
- Việc tạo bất kỳ Flow Logs subscription nào có field Tag sẽ tạo thay khách hàng một vài tài nguyên. Để nhận các cập nhật giá trị tag, các EventBridge Managed Rule sẽ được tạo để gửi thay đổi tag tới dịch vụ Flow Logs. Các EventBridge Managed Rule này sẽ tự động được dọn nếu mọi subscription có field Tag bị xóa. Đừng tự xóa các EventBridge Managed Rule này. Làm vậy sẽ gây trễ lớn khi cập nhật giá trị tag. Để kiểm soát việc tạo/dọn này và cấp quyền truy cập giá trị tag, một Service Linked Role sẽ được tạo trong tài khoản của bạn. Xem [Using service-linked roles for VPC Flow Logs](08-01-10-01-flow-logs-slr.md) để biết thêm chi tiết.
- Do các ràng buộc phân tích cú pháp của Amazon CloudWatch Logs và Athena, mọi ký tự đặc biệt trong giá trị tag sẽ được mã hóa bằng UTF-8 percent encoding. Có thể giải mã trực tiếp trong Athena bằng `url_decode`, hoặc bằng bất kỳ bộ giải mã URL hoặc URI nào.
- Trong giờ đầu tiên sau khi tạo subscription mới, giá trị tag có thể bị thiếu hoặc không chính xác. Sau giờ đầu tiên này, giá trị tag sẽ phản ánh chính xác giá trị trên tài nguyên có tag, với độ chi tiết 1 phút.
- Nếu có nhiều thay đổi tag trên cùng một tài nguyên trong cùng một giây, các cập nhật có thể bị mất, dẫn đến giá trị tag bị cũ tới một giờ.
- Với các field tag của Auto Scaling group, bạn phải có ít nhất một CloudTrail trail đang bật trong tài khoản. Nếu không có trail đang bật, giá trị tag của Auto Scaling group có thể bị cũ hoặc không chính xác.

Các giới hạn riêng cho các field `next-hop-`:

- Các field next hop không được tính nếu network interface ở hop tiếp theo không thuộc sở hữu của chủ flow log subscription, ngoại trừ `next-hop-az-id`.
- Các field next hop không có nếu hop tiếp theo không có network interface (ví dụ traffic tới internet gateway).
- Các field next hop không có với traffic liên Region.
- Các field next hop không có với ingress traffic từ một số dịch vụ mạng (ví dụ transit gateway và Network Load Balancer).
- Nếu traffic đi qua một middlebox (ví dụ transit gateway hoặc Network Load Balancer), network interface ở hop tiếp theo là interface liên kết với middlebox (chẳng hạn transit gateway attachment), không phải đích cuối cùng của traffic.

Các giới hạn sau áp dụng cho field EKS trong version 12:

- Bạn chỉ có thể đưa field EKS vào flow log của VPC hoặc subnet. Request `CreateFlowLogs` cho bất kỳ loại tài nguyên nào khác sẽ thất bại.
- Khi bạn tạo một flow log có bất kỳ field EKS nào, VPC Flow Logs bắt đầu thu thập pod metadata (cluster ARN, tên node, tên pod, pod UID, namespace và pod label) của mọi Amazon EKS cluster trong tài khoản ở cùng Region, không chỉ các cluster trong VPC hoặc subnet mà flow log giám sát. Điều này gồm cả các cluster trong những VPC không có flow log.
- Sau khi bạn xóa flow log cuối cùng có field EKS trong một tài khoản và Region, VPC Flow Logs ngừng thu thập pod metadata của tài khoản và Region đó. Việc thu thập dừng sau một khoảng thời gian, không phải ngay lập tức. Các flow log bạn đã xóa không nhận field EKS.
- Field EKS chỉ được điền cho các pod chạy trên Amazon EC2 instance, gồm Amazon EKS Auto Mode, managed node group, node do Karpenter kiểm soát và self-managed node. Field EKS không được điền cho pod trên AWS Fargate hoặc trên Amazon EKS Hybrid Nodes.
- Field EKS chỉ được điền cho các pod trên node có `spec.providerID` dùng định dạng Amazon EC2 tiêu chuẩn. Nếu node bootstrap tùy chỉnh đặt provider ID khác, field EKS của các pod đó là '-'. Field `eks-node-name` hiển thị tên node như đã đăng ký trong Kubernetes.
- Field EKS chỉ được điền cho các pod dùng Amazon VPC CNI plugin for Kubernetes. Hỗ trợ pod có địa chỉ IPv4 và IPv6. Các pod dùng CNI plugin khác, ví dụ overlay network, dùng địa chỉ IP bên ngoài VPC, nên field EKS của chúng là '-'.
- VPC Flow Logs không tính field EKS cho các pod trong Amazon EKS cluster thuộc sở hữu của tài khoản khác với flow log. Ví dụ, giả sử bạn chia sẻ một subnet (`SubnetA`) với tài khoản khác (`AccountB`), rồi tạo flow log subscription cho `SubnetA`. Nếu `AccountB` chạy Amazon EKS pod trong shared subnet, subscription của bạn nhận traffic log từ các pod đó, nhưng field EKS là '-'.
- Flow log có field EKS ghi lại traffic của mọi network interface trong VPC hoặc subnet, gồm cả các network interface mà pod không dùng. Với traffic đó, field EKS là '-'.
- Field EKS chỉ được điền cho các pod khởi động sau khi VPC Flow Logs bắt đầu thu thập pod metadata cho tài khoản. Các pod đang chạy sẵn khi bạn tạo flow log đầu tiên có field EKS sẽ có '-' trong field EKS cho đến khi được khởi động lại.
- Field EKS được điền theo best-effort. Pod metadata và IP traffic đến từ các nguồn khác nhau. Sau khi pod khởi động, có thể có độ trễ ngắn trước khi flow log record của nó gồm field EKS. Các record ghi trong khoảng này có '-' ở field EKS. Nếu pod metadata bị trễ lâu hơn, ví dụ trong một sự cố dịch vụ, field EKS có thể là '-' hoặc có thể mô tả pod trước đó đã dùng địa chỉ IP này.
- Nếu địa chỉ IP của một pod được gán lại cho pod khác, field EKS của traffic trong phút diễn ra việc gán lại có thể mô tả pod trước đó đã dùng địa chỉ IP này.
- Field EKS chỉ được điền khi địa chỉ IP của pod xuất hiện trong record, ở `pkt-srcaddr` với egress traffic hoặc ở `pkt-dstaddr` với ingress traffic. Các record hiển thị địa chỉ khác có '-' ở field EKS. Ví dụ:
  - Source NAT (SNAT). Field EKS không hỗ trợ địa chỉ IP đã được dịch. Mặc định, Amazon VPC CNI plugin dịch địa chỉ IP nguồn của pod traffic tới các đích bên ngoài VPC thành địa chỉ IP của node. NAT gateway cũng dịch địa chỉ IP của pod.
  - Các pod dùng host network (`hostNetwork: true`), vì chúng dùng địa chỉ IP của node.
  - Kubernetes Service. Field EKS mô tả pod, không mô tả Service. Với ClusterIP Service, record hiển thị địa chỉ IP của backend pod, nên field EKS mô tả pod đó. Với NodePort Service, record hiển thị địa chỉ IP của node.
  - Proxy. Nếu traffic được chuyển tiếp qua một pod khác hoặc một proxy, field EKS mô tả pod có địa chỉ IP xuất hiện trong record, không phải pod tạo ra traffic.
- Traffic giữa hai pod dùng cùng một network interface không rời khỏi network interface, nên không được ghi trong flow log.

**💡 Giải thích thêm**

Ba giới hạn dễ gặp nhất:

- Flow log **không sửa được** sau khi tạo; muốn đổi định dạng thì xóa và tạo lại.
- Không thấy log **chưa chắc là lỗi**: DNS tới Amazon DNS server, instance metadata, DHCP… vốn không được ghi.
- Mới tạo flow log mà chưa có traffic thì chưa có dữ liệu.
