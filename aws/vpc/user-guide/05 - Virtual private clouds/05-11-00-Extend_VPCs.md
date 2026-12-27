# Extend a VPC to a Local Zone, Wavelength Zone, or Outpost

> Nguồn: **Amazon VPC User Guide — Extend a VPC to a Local Zone, Wavelength Zone, or Outpost**
> <https://docs.aws.amazon.com/vpc/latest/userguide/Extend_VPCs.html>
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

Bạn có thể đặt các tài nguyên VPC, chẳng hạn subnet, ở nhiều vị trí trên toàn thế giới. Các vị trí này gồm Region, Availability Zone, Local Zone và Wavelength Zone. Mỗi *Region* là một khu vực địa lý riêng biệt.

- Availability Zone là nhiều vị trí được cô lập bên trong mỗi Region.
- Local Zone cho phép bạn đặt tài nguyên, chẳng hạn compute và lưu trữ, ở nhiều vị trí gần người dùng cuối hơn.
- AWS Outposts mang các dịch vụ, hạ tầng và mô hình vận hành nguyên bản của AWS tới gần như mọi data center, không gian co-location hoặc cơ sở on-premises.
- Wavelength Zone cho phép developer xây dựng các ứng dụng có độ trễ cực thấp tới thiết bị 5G và người dùng cuối. Wavelength triển khai các dịch vụ compute và lưu trữ tiêu chuẩn của AWS tới rìa mạng 5G của các nhà mạng viễn thông.

AWS vận hành các data center hiện đại, có tính sẵn sàng cao. Dù hiếm, sự cố vẫn có thể xảy ra và ảnh hưởng tới tính sẵn sàng của các instance ở cùng một vị trí. Nếu bạn đặt tất cả instance ở một vị trí duy nhất bị sự cố, sẽ không instance nào của bạn khả dụng.
