# Step 6: Create route server peer

> Nguồn: **Amazon VPC User Guide — Step 6: Create route server peer**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-create-peer.html>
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

Route server peer là một session giữa route server endpoint và thiết bị triển khai trong AWS (chẳng hạn một firewall appliance hoặc chức năng bảo mật mạng khác chạy trên EC2 instance). Thiết bị phải đáp ứng các yêu cầu sau:

- Có elastic network interface trong VPC
- Hỗ trợ BGP (Border Gateway Protocol)
- Có thể khởi tạo BGP session

> **Lưu ý**
>
> AWS khuyến nghị tạo một route server peer cho mỗi route server endpoint để dự phòng.

**AWS Management Console**

**Tạo route server peer**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong đường dẫn điều hướng, chọn **VPC** > **Route server peers** > **Create route server peer**.
1. Ở **Details**, cấu hình:
   - **Name**: Nhập tên cho route server peer (tối đa 255 ký tự). Ví dụ: my-route-server-peer-01
   - **Route server endpoint ID**: Chọn một route server endpoint từ danh sách thả xuống. Hoặc chọn **Create a route server endpoint** để tạo mới.
   - **Peer address**: Nhập địa chỉ IPv4 của peer. Phải là địa chỉ IP hợp lệ. Địa chỉ peer phải truy cập được từ route server endpoint.
   - **Peer ASN**: Nhập ASN (Autonomous System Number) của BGP peer. Giá trị phải nằm trong khoảng 1-4294967295. ASN thường nên dùng các khoảng private (64512-65534 cho 16-bit hoặc 4200000000-4294967294 cho 32-bit)
   - **Peer liveness detection**:
     - **BGP keepalive** (mặc định): Cơ chế keep alive tiêu chuẩn của BGP
     - **BFD**: Bidirectional Forwarding Detection để failover nhanh hơn
   - (Tùy chọn) Ở **Tags**, chọn **Add new tag** để thêm các tag dạng cặp key-value. Tag giúp nhận biết và theo dõi các tài nguyên AWS.
1. Xem lại các thiết lập rồi chọn **Create route server peer**.

**Dòng lệnh**

Dùng quy trình sau để tạo route server peer.

1. Lệnh:

   ```
   aws ec2 create-route-server-peer --route-server-endpoint-id rse-1 --peer-address 10.0.2.3 --bgp-options PeerAsn=65001,PeerLivenessDetection=bfd
   ```

   Response:

   Trong response, giá trị state có thể là `pending|available|deleting|deleted`.

   ```
   {
       "RouteServerPeer": {
           "RouteServerPeerId": "rsp-1",
           "RouteServerId": "rs-1",
           "VpcId": "vpc-1",
           "SubnetId": "subnet-1",
           "State": "pending",
           "EndpointEniId": "eni-2,
           "EndpointEniAddress": "10.0.2.4",
           "PeerEniId": "eni-1",
           "PeerAddress": "10.0.2.3",
           "BgpOptions": {
               "PeerAsn": 65001,
      "PeerLivenessDetection": "bfd"
           },
           "BgpStatus": {
               "Status": "Up"
           }
       }
   }
   ```

1. Chờ trạng thái propagation chuyển thành available.

   Lệnh:

   ```
   aws ec2 describe-route-server-peers
   ```

   Response:

   ```
   {
       "RouteServerPeer": {
           "RouteServerPeerId": "rsp-1",
           "RouteServerId": "rs-1",
           "VpcId": "vpc-1",
           "SubnetId": "subnet-1",
           "State": "available",
           "EndpointEniId": "eni-2,
           "EndpointEniAddress": "10.0.2.4",
           "PeerEniId": "eni-1",
           "PeerAddress": "10.0.2.3",
           "BgpOptions": {
               "PeerAsn": 65001,
      "PeerLivenessDetection": "bfd"
           },
           "BgpStatus": {
               "Status": "down"
           }
       }
   }
   ```
