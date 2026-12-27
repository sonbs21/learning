# Connect your VPC to services using AWS PrivateLink

> Nguồn: **Amazon VPC User Guide — Connect your VPC to services using AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/userguide/endpoint-services-overview.html>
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

AWS PrivateLink thiết lập kết nối private giữa các virtual private cloud (VPC) và các dịch vụ AWS được hỗ trợ, các dịch vụ do tài khoản AWS khác host, các dịch vụ AWS Marketplace được hỗ trợ, và các tài nguyên được hỗ trợ. Bạn không cần dùng internet gateway, NAT device, Direct Connect connection hoặc AWS Site-to-Site VPN connection để giao tiếp với dịch vụ hoặc tài nguyên.

Để dùng AWS PrivateLink, tạo VPC endpoint trong bất kỳ subnet nào mà từ đó bạn cần truy cập dịch vụ hoặc tài nguyên. Việc này tạo các elastic network interface trong những subnet đã chỉ định, đóng vai trò điểm vào cho traffic có đích là dịch vụ hoặc tài nguyên đó.

Bạn cũng có thể tạo VPC endpoint service của riêng mình, chạy trên AWS PrivateLink, và cho phép các khách hàng AWS khác truy cập dịch vụ của bạn. PrivateLink cho phép tạo các API endpoint private, giúp các tổ chức cung cấp dịch vụ của mình một cách an toàn cho các khách hàng AWS khác. Điều này giúp doanh nghiệp kiếm tiền từ năng lực nội bộ, nuôi dưỡng hệ sinh thái cộng tác, và giữ quyền kiểm soát cách dịch vụ của họ được truy cập và sử dụng.

Một trong những lợi ích chính của việc dùng AWS PrivateLink là khả năng thiết lập kết nối private, an toàn mà không cần các thành phần mạng truyền thống như internet gateway, NAT device hoặc VPN connection. Điều này giúp đơn giản hóa kiến trúc mạng, giảm bề mặt tấn công và cải thiện bảo mật tổng thể bằng cách giữ data traffic trong phạm vi mạng AWS.

Sơ đồ sau cho thấy các trường hợp sử dụng phổ biến của AWS PrivateLink. VPC có nhiều EC2 instance trong một private subnet, truy cập được các tài nguyên qua năm VPC endpoint. Có ba interface VPC endpoint, một resource VPC endpoint và một service-network VPC endpoint.

![Sơ đồ các VPC endpoint, endpoint service trong tài khoản khác, và dịch vụ của đối tác.](https://docs.aws.amazon.com/vpc/latest/userguide/images/use-cases.png)

Để biết thêm thông tin, xem [AWS PrivateLink](https://docs.aws.amazon.com/vpc/latest/privatelink/).
