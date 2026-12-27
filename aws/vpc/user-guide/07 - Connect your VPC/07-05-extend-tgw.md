# Connect your VPC to other VPCs and networks using a transit gateway

> Nguồn: **Amazon VPC User Guide — Connect your VPC to other VPCs and networks using a transit gateway**
> <https://docs.aws.amazon.com/vpc/latest/userguide/extend-tgw.html>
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

Bạn có thể kết nối các virtual private cloud (VPC) và mạng on-premises bằng transit gateway. Transit gateway đóng vai trò trung tâm (hub), định tuyến traffic giữa các VPC, kết nối VPN và kết nối Direct Connect.

Một trong những lợi ích chính của transit gateway là khả năng tập trung hóa và đơn giản hóa việc quản lý kết nối giữa các VPC và mạng on-premises. Thay vì cấu hình nhiều kết nối VPN hoặc liên kết Direct Connect, bạn có thể dùng transit gateway làm một điểm tích hợp duy nhất, giúp giảm độ phức tạp tổng thể và công sức vận hành của kiến trúc mạng.

Giá sử dụng transit gateway dựa trên lượng dữ liệu truyền qua gateway. Có một mức giá theo GB cho dữ liệu truyền vào và ra transit gateway, cùng một mức giá theo giờ riêng cho chính tài nguyên transit gateway. Giá cụ thể có thể khác nhau theo AWS Region và có thể thay đổi, nên bạn cần tham khảo trang giá AWS Transit Gateway hiện hành để có thông tin mới nhất. Khi hiểu mô hình giá của transit gateway, bạn có thể lập kế hoạch và ngân sách tốt hơn cho chi phí liên tục của dịch vụ mạng AWS này. Điều này, kết hợp với hiệu quả vận hành và lợi ích kết nối, khiến transit gateway là lựa chọn hấp dẫn cho các tổ chức muốn xây giải pháp hybrid cloud có khả năng mở rộng và tiết kiệm chi phí.

Bảng sau mô tả một số use case phổ biến của transit gateway. Để biết thêm về từng use case, xem [Example transit gateway scenarios](https://docs.aws.amazon.com/vpc/latest/tgw/how-transit-gateways-work.html#TGW_Scenarios) trong *AWS Transit Gateway User Guide*.

| Ví dụ | Cách dùng |
| --- | --- |
| Router tập trung (Centralized router) | Cấu hình transit gateway làm router tập trung kết nối mọi VPC, AWS Direct Connect và kết nối AWS Site-to-Site VPN. |
| VPC cô lập (Isolated VPCs) | Cấu hình transit gateway thành nhiều router cô lập. Cách này giống dùng nhiều transit gateway, nhưng linh hoạt hơn trong trường hợp các route và attachment có thể thay đổi. |
| VPC cô lập có dịch vụ dùng chung (Isolated VPCs with shared services) | Cấu hình transit gateway thành nhiều router cô lập cùng dùng một shared service. Cách này giống dùng nhiều transit gateway, nhưng linh hoạt hơn trong trường hợp các route và attachment có thể thay đổi. |

Để biết thêm thông tin, xem [AWS Transit Gateway](https://aws.amazon.com/transit-gateway/).
