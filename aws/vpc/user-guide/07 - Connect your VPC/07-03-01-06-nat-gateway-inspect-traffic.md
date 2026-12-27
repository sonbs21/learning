# Inspect traffic from NAT gateways

> Nguồn: **Amazon VPC User Guide — Inspect traffic from NAT gateways**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-inspect-traffic.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách hoạt động](#1-cách-hoạt-động)
2. [Gắn appliance](#2-gắn-appliance)
3. [Xem các appliance đã gắn](#3-xem-các-appliance-đã-gắn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể gắn Network Firewall Proxy vào NAT Gateway để kiểm tra và lọc traffic trên NAT Gateway. Cơ chế kiểm soát bảo mật này cho phép bạn ngăn rò rỉ dữ liệu ra ngoài vành đai tin cậy và chặn mọi phản hồi inbound không mong muốn.

---

<a id="nat-gateway-proxy-how-it-works"></a>

## 1. Cách hoạt động

**📘 Theo docs AWS**

Khi tạo Network Firewall Proxy, bạn phải chọn một NAT Gateway đang có để gắn Proxy vào. Sau khi được tạo:

- Proxy đi kèm một fully qualified domain name, và bạn cần thiết lập ứng dụng để gửi các http và https connect request tới Proxy. Proxy trước tiên lọc tên miền trong connect request dựa trên các quy tắc khách hàng nhập. Nếu được khách hàng cho phép, proxy thực hiện truy vấn DNS để lấy địa chỉ IP của tên miền. Sau đó nó thiết lập kết nối TCP với đích cuối. Tùy vào việc giải mã TLS có được bật hay không, proxy tiếp tục lọc kết nối TLS theo địa chỉ IP và các thuộc tính header, và chỉ thiết lập kết nối TLS với đích nếu IP và các thuộc tính header (gồm header action và url path) được các policy cho phép.
- Appliance kiểm tra và lọc traffic.
- Traffic được phép tiếp tục tới đích (trên internet, môi trường on-prem hoặc một VPC khác).

---

<a id="nat-gateway-attaching-appliances"></a>

## 2. Gắn appliance

**📘 Theo docs AWS**

Appliance được gắn vào NAT Gateway thông qua AWS Network Firewall. Để xem các bước tạo và gắn appliance, xem [Network Firewall Proxy Developer Guide](https://docs.aws.amazon.com/network-firewall/latest/developerguide/network-firewall-proxy-developer-guide.html).

---

<a id="nat-gateway-viewing-attached-appliances"></a>

## 3. Xem các appliance đã gắn

**📘 Theo docs AWS**

Để xem các appliance gắn vào NAT Gateway, dùng lệnh [describe-nat-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-nat-gateways.html):

```
aws ec2 describe-nat-gateways --nat-gateway-ids nat-1234567890abcdef0
```

Response gồm một trường `AttachedAppliances` cho biết:

- **Type** – Loại appliance (ví dụ `network-firewall-proxy`)
- **ApplianceArn** – ARN của appliance đã gắn
- **AttachmentState** – Trạng thái gắn hiện tại (`attached`, `detaching`, `detached`, `attach_failed`, `detach_failed`)
- **ModificationState** – Trạng thái sửa đổi hiện tại (`modifying`, `completed`, `failed`)
- **VpcEndpointId** – ID của VPC endpoint dùng để định tuyến traffic từ các application VPC tới proxy để kiểm tra và lọc
- **FailureCode** – Mã lỗi nếu thao tác gắn hoặc sửa appliance thất bại
- **FailureMessage** – Thông điệp mô tả giải thích lỗi nếu thao tác gắn hoặc sửa appliance thất bại
