# Step 7: Initiate BGP sessions from the devices

> Nguồn: **Amazon VPC User Guide — Step 7: Initiate BGP sessions from the devices**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-tutorial-initiate-bgp.html>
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

Khi trạng thái của route server peer là available, hãy cấu hình workload để khởi tạo BGP session với route server endpoint.

Việc khởi tạo BGP session từ các thiết bị trong subnet nằm ngoài phạm vi hướng dẫn này. Route server endpoint không khởi tạo BGP session.

Bạn có thể kiểm tra tính năng VPC Route Server đang hoạt động bằng cách xác nhận route table chứa các route tốt nhất do route server propagate.
