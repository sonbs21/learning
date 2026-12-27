# Get started tutorial

> Nguồn: **Amazon VPC User Guide — Get started tutorial**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial.html>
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

Tutorial này hướng dẫn bạn quá trình thiết lập và cấu hình VPC Route Server để bật định tuyến động trong VPC. Bạn sẽ học cách tạo và cấu hình mọi thành phần cần thiết, thiết lập BGP peering và kiểm tra hoạt động đúng. Tutorial bao quát mọi thứ, từ thiết lập IAM ban đầu tới kiểm thử và dọn dẹp.

Trước khi bắt đầu tutorial này, đảm bảo bạn có:

- Quyền quản trị với tài khoản AWS của bạn
- Một VPC có ít nhất hai subnet nơi bạn muốn bật định tuyến động
- Các thiết bị mạng (như firewall chạy trên EC2 instance) hỗ trợ BGP và có thể đóng vai trò route server peer device
- Hiểu biết cơ bản về các khái niệm BGP và mạng AWS

Các bước có thể thực hiện bằng AWS Management Console hoặc AWS CLI. Mỗi bước đều có cả hai cách.

Thời gian hoàn thành ước tính: 15-30 phút

**Các chủ đề**

- [Step 1: Configure required IAM role permissions](06-05-11-02-05-01-route-server-iam.md)
- [Step 2: Create a route server](06-05-11-02-05-02-route-server-tutorial-create.md)
- [Step 3: Associate route server with a VPC](06-05-11-02-05-03-route-server-tutorial-associate.md)
- [Step 4: Create route server endpoints](06-05-11-02-05-04-route-server-tutorial-create-endpoints.md)
- [Step 5: Enable route server propagation](06-05-11-02-05-05-route-server-tutorial-enable-prop.md)
- [Step 6: Create route server peer](06-05-11-02-05-06-route-server-tutorial-create-peer.md)
- [Step 7: Initiate BGP sessions from the devices](06-05-11-02-05-07-route-server-tutorial-initiate-bgp.md)
- [Step 8: Cleanup](06-05-11-02-05-08-route-server-tutorial-cleanup.md)

Tutorial Amazon VPC Route Server đến đây là hoàn tất.
