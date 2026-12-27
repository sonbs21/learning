# Step 8: Cleanup

> Nguồn: **Amazon VPC User Guide — Step 8: Cleanup**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-cleanup.html>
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

Phần xây dựng của tutorial đã xong. Hoàn thành các bước trong phần này để gỡ các thành phần VPC Route Server bạn đã tạo.

**7.1: Rút lại quảng bá BGP trên các thiết bị**

Việc rút lại quảng bá BGP trên các thiết bị trong subnet nằm ngoài phạm vi hướng dẫn này. Khi cần, hãy tham khảo nhà cung cấp bên thứ ba về cấu hình BGP của bạn.

**7.2: Tắt route server propagation**

Dùng quy trình sau để tắt route server propagation.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn route server bạn muốn tắt propagation.
1. Chọn **Actions > Modify route server**.
1. Chọn tab **Propagations** trong khung chi tiết route server.
1. Chọn propagation muốn tắt rồi chọn **Disable propagation**.
1. Trong hộp thoại, chọn **Disable route server propagation**.

**Dòng lệnh**

1. Tắt propagation:

   ```
   aws ec2 disable-route-server-route-propagation --route-table-id rtb-1 --route-server-id rs-1
   ```

1. Xác nhận propagation đã được xóa:

   ```
   aws ec2 get-route-server-route-propagations --route-server-id rs-1 [--route-table-id rtb-1]
   ```

**7.3: Xóa route server peer**

Dùng quy trình sau để xóa route server peer.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong đường dẫn điều hướng, chọn **Route servers** > **Route server peers**.
1. Chọn một route server peer.
1. Chọn **Actions** > **Delete route server peer**.

**Dòng lệnh**

1. Xóa peer:

   ```
   aws ec2 delete-route-server-peer --route-server-peer-id rsp-1
   ```

1. Xác nhận việc xóa:

   ```
   aws ec2 describe-route-server-peers [--route-server-peer-ids rsp-1] [--filters Key=RouteServerId|RouteServerEndpointId|VpcId]
   ```

**7.4: Xóa route server endpoint**

Dùng quy trình sau để xóa route server endpoint.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn route server bạn muốn xóa endpoint.
1. Chọn **Route server endpoints**.
1. Chọn endpoint rồi chọn **Actions** > **Delete route server endpoint**.
1. Nhập delete rồi chọn **Delete**.

**Dòng lệnh**

1. Mô tả các endpoint:

   ```
   aws ec2 describe-route-server-endpoints
   ```

1. Xóa route server endpoint:

   ```
   aws ec2 delete-route-server-endpoint --route-server-endpoint-id rse-1
   ```

1. Xác nhận các endpoint đã được xóa:

   ```
   aws ec2 describe-route-server-endpoints [--route-server-endpoint-ids rsp-1] [--filters Key=RouteServerId|VpcId|SubnetId]
   ```

**7.5: Hủy liên kết route server khỏi VPC**

Dùng quy trình sau để hủy liên kết route server khỏi VPC.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn route server bạn muốn hủy liên kết.
1. Chọn **Association**.
1. Chọn **Disassociate route server**.
1. Xác nhận các thay đổi sẽ được thực hiện rồi chọn **Disassociate route server**.

**Dòng lệnh**

1. Hủy liên kết route server khỏi VPC:

   ```
   aws ec2 disassociate-route-server --route-server-id rs-1 --vpc-id vpc-1
   ```

1. Xác nhận việc hủy liên kết:

   ```
   aws ec2 get-route-server-associations --route-server-id rs-1
   ```

**7.6 Xóa route server**

Dùng quy trình sau để xóa route server.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn route server cần xóa.
1. Chọn **Actions** > **Delete route server**.
1. Nhập *delete* rồi chọn **Delete**.

**Dòng lệnh**

1. Xóa route server:

   ```
   aws ec2 delete-route-server --route-server-id rs-1
   ```

1. Xác nhận việc xóa:

   ```
   aws ec2 describe-route-servers [--route-server-ids rs-1] [--filters Key=VpcId]
   ```
