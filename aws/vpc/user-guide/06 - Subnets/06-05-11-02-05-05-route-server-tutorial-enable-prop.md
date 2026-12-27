# Step 5: Enable route server propagation

> Nguồn: **Amazon VPC User Guide — Step 5: Enable route server propagation**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-enable-prop.html>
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

Hoàn thành bước này để bật route server propagation.

Khi được bật, route server propagation cài các route trong FIB vào route table bạn đã chỉ định. Route server hỗ trợ propagate route IPv4 và IPv6.

Route server propagation là cơ chế tự động hóa việc cập nhật route table - thay vì bạn cập nhật route table thủ công, route server tự động propagate các route phù hợp từ FIB tới các route table đã cấu hình.

Các khía cạnh chính của route server propagation:

- Cấu hình
  - Gắn route server với các route table cụ thể
  - Quyết định những route table nào nhận cập nhật route động
  - Có thể bật hoặc tắt cho từng route table
- Chức năng
  - Tự động cập nhật route table bằng các route học được từ BGP peer
  - Propagate các route tốt nhất hiện có dựa trên các thuộc tính BGP
  - Duy trì tính nhất quán của route trên các route table chỉ định
  - Cập nhật route động khi điều kiện mạng thay đổi
- Trạng thái
  - Có thể bật (route đang được propagate)
  - Có thể tắt (route không được propagate)

**AWS Management Console**

**Bật route server propagation**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn route server bạn muốn bật propagation.
1. Chọn tab **Propagations** trong khung chi tiết route server.
1. Chọn **Enable propagation**.
1. Trong hộp thoại **Enable propagation**:
   - **Route server ID** được điền sẵn.
   - Ở **Route table**, chọn từ menu thả xuống route table đích cho các route mới được propagate.
1. Chọn **Enable propagation** để xác nhận.
1. Chờ trạng thái propagation chuyển thành Available trong danh sách **Propagations**.
1. Kiểm tra route table đã chọn xuất hiện trong danh sách **Propagations** với trạng thái *Available*.

**Dòng lệnh**

Dùng quy trình sau để bật route server propagation.

1. Lệnh:

   ```
   aws ec2 enable-route-server-propagation --route-table-id rtb-1 --route-server-id rs-1
   ```

   Response:

   ```
   {
       "RouteServerRoutePropagation": {
           "RouteServerId": "rs-1",
           "RouteTableId": "rtb-1",
           "State": "pending"
       }
   }
   ```

1. Chờ trạng thái propagation chuyển thành available.

   Lệnh:

   ```
   aws ec2 get-route-server-propagations --route-server-id rs-1
   ```

   Response:

   ```
   {
       "RouteServerRoutePropagation": {
           "RouteServerId": "rs-1",
           "RouteTableId": "rtb-1",
           "State": "available"
       }
   }
   ```
