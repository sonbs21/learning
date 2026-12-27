# Access SaaS products through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access SaaS products through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/privatelink-access-saas.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tổng quan](#1-tổng-quan)
2. [Tạo interface endpoint](#2-tạo-interface-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bằng AWS PrivateLink, bạn có thể truy cập riêng tư các sản phẩm SaaS, như thể chúng chạy trong VPC của riêng bạn.

---

<a id="partner-services-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Bạn có thể tìm, mua và provision các sản phẩm SaaS chạy trên AWS PrivateLink qua AWS Marketplace. Để biết thêm thông tin, xem [Access SaaS applications securely and privately using AWS PrivateLink](https://aws.amazon.com/marketplace/solutions/privatelink/).

Bạn cũng có thể tìm các sản phẩm SaaS chạy trên AWS PrivateLink từ AWS Partner. Để biết thêm thông tin, xem [AWS PrivateLink Partners](https://aws.amazon.com/privatelink/partners/).

Sơ đồ sau cho thấy cách bạn dùng VPC endpoint để kết nối tới sản phẩm SaaS. Service provider tạo một endpoint service và cấp cho khách hàng của mình quyền truy cập endpoint service đó. Với vai trò service consumer, bạn tạo một interface VPC endpoint, thứ thiết lập kết nối giữa một hoặc nhiều subnet trong VPC của bạn và endpoint service.

![Một service consumer và một service provider.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/endpoint-services.png)

---

<a id="create-interface-endpoint-partner-service"></a>

## 2. Tạo interface endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một interface VPC endpoint kết nối tới sản phẩm SaaS.

**Yêu cầu**

Đăng ký (subscribe) dịch vụ.

**Để tạo interface endpoint tới một dịch vụ của partner**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Nếu bạn mua dịch vụ từ AWS Marketplace, làm như sau:
   1. Với **Type**, chọn **AWS Marketplace services**.
   1. Chọn dịch vụ.
1. Nếu bạn đăng ký một dịch vụ có danh hiệu AWS Service Ready, làm như sau:
   1. Với **Type**, chọn **PrivateLink Ready partner services**.
   1. Nhập tên dịch vụ, rồi chọn **Verify service**.
1. Với **VPC**, chọn VPC mà từ đó bạn sẽ truy cập sản phẩm.
1. Với **Subnets**, chọn các subnet để tạo endpoint network interface.
1. Với **Security groups**, chọn các security group để liên kết với endpoint network interface. Các quy tắc security group phải cho phép lưu lượng giữa các tài nguyên trong VPC và các endpoint network interface.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**.

**Để cấu hình interface endpoint**

Để biết cách cấu hình interface endpoint, xem [Configure an interface endpoint](../03%20-%20Access%20AWS%20services/03-04-interface-endpoints.md).
