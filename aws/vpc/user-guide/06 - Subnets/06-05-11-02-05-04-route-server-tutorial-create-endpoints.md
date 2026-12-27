# Step 4: Create route server endpoints

> Nguồn: **Amazon VPC User Guide — Step 4: Create route server endpoints**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-create-endpoints.html>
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

Hoàn thành các bước trong phần này để tạo route server endpoint. Tạo hai endpoint cho mỗi subnet để dự phòng.

Route server endpoint là một thành phần do AWS quản lý nằm trong subnet, giúp thực hiện các kết nối [BGP (Border Gateway Protocol)](https://en.wikipedia.org/wiki/Border_Gateway_Protocol) giữa route server và các BGP peer của bạn.

Route server endpoint là các "điểm tiếp xúc" nơi thiết bị mạng của bạn thiết lập BGP session với route server. Chúng là thành phần thực sự xử lý các kết nối BGP, còn bản thân route server quản lý các quyết định định tuyến và việc propagate route.

> **Lưu ý**
>
> Route server endpoint được tính phí $0.75 mỗi giờ.

**AWS Management Console**

**Tạo route server endpoint**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, ở mục **Virtual private cloud**, chọn **Route servers**.
1. Chọn route server bạn muốn tạo endpoint.
1. Ở khung bên dưới, chọn tab **Route server endpoints**.
1. Chọn **Create route server endpoint**.
1. Trên trang **Create route server endpoint**, cấu hình các thiết lập sau:
   - Với **Name**, nhập một tên mô tả cho endpoint.
   - Với **Route server**, xác nhận đúng route server được chọn.
   - Với **Subnet**, chọn subnet bạn muốn tạo endpoint trong đó.
1. (Tùy chọn) Để thêm tag vào route server endpoint, cuộn xuống phần **Tags - optional** rồi chọn **Add new tag**. Nhập key và value tùy chọn cho mỗi tag.
1. Xem lại các thiết lập rồi chọn **Create route server endpoint**.
1. Chờ endpoint được tạo. Khi hoàn tất, bạn sẽ thấy thông báo thành công.
1. Lặp lại các bước 5-9 để tạo endpoint thứ hai trong cùng subnet, dùng tên khác.
1. Lặp lại các bước 5-10 cho mỗi subnet cần route server endpoint.
1. Sau khi tạo các endpoint, quay lại tab **Route server endpoints** của route server.
1. Kiểm tra bạn thấy hai endpoint cho mỗi subnet.
1. Kiểm tra **State** của mỗi endpoint là *Available*.

**Dòng lệnh**

Dùng quy trình sau để tạo route server endpoint.

1. Lệnh:

   ```
   aws ec2 create-route-server-endpoint --route-server-id rs-1 --subnet-id subnet-1
   ```

   Response:

   ```
   {
       "RouteServerEndpoint": {
           "RouteServerId": "rs-1",
           "RouteServerEndpointId": "rse-1",
           "VpcId": "vpc-1",
           "SubnetId": "subnet-1",
           "State": "pending"
       }
   }
   ```

1. Bạn có thể phải chờ vài phút để endpoint hoàn toàn khả dụng sau khi tạo.

   Lệnh:

   ```
   aws ec2 describe-route-server-endpoints
   ```

   Response:

   ```
   {
       "RouteServerEndpoint": {
           "RouteServerId": "rs-1",
           "RouteServerEndpointId": "rse-1",
           "VpcId": "vpc-1",
           "SubnetId": "subnet-1",
           "EniId": "eni-123",
           "EniAddress": "10.1.2.3",
           "State": "available"
       }
   }
   ```

Lặp lại các bước để tạo endpoint thứ hai trong cùng subnet bằng tên khác, và tạo endpoint cho mỗi subnet cần route server endpoint.
