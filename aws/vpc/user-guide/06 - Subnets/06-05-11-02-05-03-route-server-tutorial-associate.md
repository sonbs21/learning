# Step 3: Associate route server with a VPC

> Nguồn: **Amazon VPC User Guide — Step 3: Associate route server with a VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-associate.html>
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

Hoàn thành các bước trong phần này để liên kết route server với một VPC.

Route server association là kết nối được thiết lập giữa một route server và một VPC. Đây là bước cấu hình nền tảng để route server làm việc được với các appliance trong VPC.

Khi bạn tạo route server association:

- Nó gắn route server với một VPC cụ thể.
- Nó cho phép route server tương tác với các route table trong các subnet của VPC.
- Nó cho phép route server nhận và propagate route trong VPC đã liên kết.
- Nó xác lập phạm vi mà route server có thể hoạt động.

Các khía cạnh chính của route server association:

- Mỗi route server có thể liên kết với một VPC. Theo mặc định, mỗi VPC có thể có tối đa 5 route server association riêng biệt. Để biết thêm về quota, xem [Route server quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-route-servers).
- Association phải được tạo trước thì route server mới quản lý được route.
- Có thể giám sát association để theo dõi trạng thái của nó (chẳng hạn associating và associated).
- Có thể gỡ association (disassociate) nếu bạn không muốn route server hoạt động trong VPC đó nữa.

**AWS Management Console**

**Liên kết route server với VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, ở mục **Virtual private cloud**, chọn **Route servers**.
1. Chọn route server bạn muốn liên kết với VPC.
1. Ở tab **Association**, chọn **Associate route server**.
1. Trong hộp thoại Associate route server:
   - Trường **Route server ID** được tự động điền bằng route server bạn đã chọn
   - Với **VPC ID**, chọn VPC muốn liên kết từ danh sách thả xuống
1. Chọn **Associate route server**.
1. Chờ liên kết hoàn tất. Khi xong, **State** hiển thị là *Associated* trên tab **Association**.

**Dòng lệnh**

Dùng quy trình sau để liên kết route server với VPC.

1. Lệnh:

   ```
   aws ec2 associate-route-server --route-server-id rs-1 --vpc-id vpc-1
   ```

   Response:

   ```
   {
       "RouteServerAssociation": {
           "RouteServerId": "rs-1",
           "VpcId": "vpc-1",
           "State": "associating"
       }
   }
   ```

1. Chờ liên kết hoàn tất.

   Lệnh:

   ```
   aws ec2 get-route-server-associations --route-server-id rs-1
   ```

   Response:

   ```
   {
       "RouteServerAssociation": {
           "RouteServerId": "rs-1",
           "VpcId": "vpc-1",
           "State": "associated"
       }
   }
   ```
