# Step 2: Create a route server

> Nguồn: **Amazon VPC User Guide — Step 2: Create a route server**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-create.html>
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

Hoàn thành các bước trong phần này để tạo route server.

Thành phần route server cập nhật route table của VPC và của internet gateway bằng các route IPv4 hoặc IPv6 trong Forwarding Information Base (FIB) của bạn. Route server đại diện cho một FIB và một Routing Information Base (RIB).

**AWS Management Console**

**Tạo route server**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, ở mục **Virtual private cloud**, chọn **Route servers**.
1. Trên trang **Route servers**, chọn **Create route server**.
1. Trên trang **Create route server**, cấu hình các thiết lập sau:
   - Với **Name**, nhập tên cho route server (ví dụ "my-route-server-01"). Tên phải dài không quá 255 ký tự.
   - Với **Amazon Side ASN**, nhập một giá trị BGP ASN. Giá trị phải nằm trong khoảng 1-4294967295. AWS khuyến nghị dùng private ASN trong khoảng 64512–65534 (ASN 16-bit) hoặc 4200000000–4294967294 (ASN 32-bit).
   - Với **Persist routes**, chọn **Enable** hoặc **Disable**. Tùy chọn này quyết định có giữ lại các route sau khi mọi BGP session kết thúc hay không:
     - Nếu bật: Route được giữ trong cơ sở dữ liệu định tuyến của route server kể cả khi mọi BGP session kết thúc
     - Nếu tắt: Route bị gỡ khỏi cơ sở dữ liệu định tuyến khi mọi BGP session kết thúc
   - Nếu đã bật persist routes, với **Persist duration**, nhập một giá trị từ 1-5 phút. Khoảng thời gian này chỉ định route server sẽ chờ bao lâu sau khi BGP được thiết lập lại rồi mới thôi giữ các route. Ví dụ, nếu bạn đặt là 1 phút, thiết bị của bạn có 1 phút sau khi thiết lập lại BGP để học lại và quảng bá các route của nó trước khi route server trở lại hoạt động bình thường. Thông thường 1 phút là đủ, nhưng bạn có thể đặt tới 5 phút nếu mạng BGP cần nhiều thời gian hơn để thiết lập lại hoàn toàn và học lại mọi route.
   - (Tùy chọn) Để bật thông báo SNS cho các thay đổi trạng thái BGP, bật công tắc **Enable SNS notifications**. Khi bật thông báo SNS, các thay đổi trạng thái BGP session hoặc BFD session trên route server peer và các thông báo bảo trì của route server endpoint được gửi tới một SNS topic do AWS cấp. Để biết chi tiết về các thông báo này, xem bảng **Chi tiết thông báo SNS** ở dưới.
1. (Tùy chọn) Để thêm tag vào route server, cuộn xuống phần **Tags - optional** rồi chọn **Add new tag**. Nhập key và value tùy chọn cho mỗi tag. Bạn có thể thêm tối đa 50 tag.
1. Xem lại các thiết lập rồi chọn **Create route server**.
1. Chờ route server được tạo. Khi hoàn tất, bạn được chuyển tới trang **Route servers**, nơi route server mới được liệt kê với trạng thái *Available*.

**Dòng lệnh**

Dùng quy trình sau để tạo một route server mới nhằm quản lý định tuyến động trong VPC.

Với `--amazon-side-asn`, nhập một giá trị BGP ASN. Giá trị phải nằm trong khoảng 1-4294967295. AWS khuyến nghị dùng private ASN trong khoảng 64512–65534 (ASN 16-bit) hoặc 4200000000–4294967294 (ASN 32-bit).

1. Lệnh:

   ```
   aws ec2 create-route-server --amazon-side-asn 65000
   ```

   Response:

   ```
   {
       "RouteServer": {
           "RouteServerId": "rs-1",
           "AmazonSideAsn": 65000,
           "State": "pending"
       }
   }
   ```

1. Chờ route server khả dụng.

   Lệnh:

   ```
   aws ec2 describe-route-servers
   ```

   Response:

   ```
   {
       "RouteServer": {
           "RouteServerId": "rs-1",
           "AmazonSideAsn": 65000,
           "State": "available"
       }
   }
   ```

**Chi tiết thông báo SNS**

Bảng sau trình bày chi tiết các thông điệp mà Amazon VPC Route Server gửi bằng Amazon SNS. Hai cột đầu là trường tiêu chuẩn (Standard fields); các cột sau là thuộc tính của thông điệp (Message attributes, tức metadata):

| Message | Gửi khi nào | timestamp | eventCode | ID của tài nguyên bị ảnh hưởng | Thuộc tính thêm |
| --- | --- | --- | --- | --- | --- |
| Route Server Endpoint [ENDPOINT ID] is now undergoing maintenance. BFD and BGP sessions may be impacted. | Bảo trì route server endpoint | Định dạng: 2025-02-17T15:55:00Z | `ROUTE_SERVER_ENDPOINT_MAINTENANCE` | `routeServerEndpointId`: ID của endpoint bị ảnh hưởng | `affectedRouteServerPeerIds`: danh sách ID của các peer bị ảnh hưởng |
| BGP for Route Server Peer [PEER ID] is now [UP/DOWN]. | Trạng thái BGP của route server peer thay đổi | Định dạng: 2025-02-17T15:55:00Z | `ROUTE_SERVER_PEER_BGP_STATUS_CHANGE` | `routeServerPeerId`: ID của peer bị ảnh hưởng | `newBgpStatus`: UP hoặc DOWN |
| BFD for Route Server Peer [PEER ID] is now [UP/DOWN]. | Trạng thái BFD của route server peer thay đổi | Định dạng: 2025-02-17T15:55:00Z | `ROUTE_SERVER_PEER_BFD_STATUS_CHANGE` | `routeServerPeerId`: ID của peer bị ảnh hưởng | `newBfdStatus`: UP hoặc DOWN |
