# Customer-managed prefix lists

> Nguồn: **Amazon VPC User Guide — Customer-managed prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-managed-prefix-lists.html>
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

Customer-managed prefix list cho phép bạn định nghĩa và duy trì các tập dải địa chỉ IP của riêng mình, gọi là prefix, trong AWS. Thay vì viết cứng các địa chỉ IP này vào nhiều tài nguyên khác nhau, bạn có thể tạo một prefix list tập trung và tham chiếu nó ở bất cứ đâu cần. Điều này không chỉ đơn giản hóa việc quản lý địa chỉ IP mà còn tăng tính nhất quán và khả năng tái sử dụng trên toàn bộ môi trường AWS của bạn.

Một trong những tính năng nổi bật của customer-managed prefix list là khả năng chia sẻ với các tài khoản AWS khác. Bằng cách cấp quyền truy cập vào prefix list, bạn cho phép các nhóm hoặc tổ chức khác dùng các dải địa chỉ IP bạn đã định nghĩa trong tài nguyên của họ. Cách làm cộng tác này mang lại trải nghiệm cloud gắn kết và hiệu quả hơn, trong đó việc quản lý địa chỉ IP được chia sẻ và đồng bộ.

Các phần sau đi sâu hơn vào khía cạnh thực hành khi làm việc với customer-managed prefix list, gồm hướng dẫn từng bước để tạo, quản lý và chia sẻ các dải địa chỉ IP.

> **Lưu ý**
>
> Bạn có thể tự động hóa việc quản lý prefix list bằng Amazon VPC IPAM để tự động đồng bộ CIDR theo các quy tắc bạn định nghĩa. Nhờ đó không cần cập nhật thủ công khi hạ tầng thay đổi. Để biết thêm thông tin, xem [Automate prefix list updates with IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/automate-prefix-list-updates.html) trong *Amazon VPC IPAM User Guide*.

**Các chủ đề**

- [Work with customer-managed prefix lists](04-04-01-01-00-work-with-cust-managed-prefix-lists.md)
