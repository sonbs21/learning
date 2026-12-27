# Access virtual appliances through AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Access virtual appliances through AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/vpce-gateway-load-balancer.html>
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
2. [IP address type](#2-ip-address-type)
3. [Định tuyến](#3-định-tuyến)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Gateway Load Balancer để phân phối lưu lượng tới một nhóm network virtual appliance. Các appliance này có thể dùng cho kiểm tra bảo mật, tuân thủ, kiểm soát chính sách và các dịch vụ mạng khác. Bạn chỉ định Gateway Load Balancer khi tạo VPC endpoint service. Các AWS principal khác truy cập endpoint service bằng cách tạo một Gateway Load Balancer endpoint.

**Giá**

Bạn bị tính phí cho mỗi giờ Gateway Load Balancer endpoint được provision trong mỗi Availability Zone. Bạn cũng bị tính phí theo mỗi GB dữ liệu được xử lý. Để biết thêm thông tin, xem [AWS PrivateLink Pricing](https://aws.amazon.com/privatelink/pricing/).

**Các chủ đề**

- [Create a Gateway Load Balancer endpoint service](06-01-create-gateway-load-balancer-endpoint-service.md)
- [Create a Gateway Load Balancer endpoint](06-02-gateway-load-balancer-endpoints.md)

Để biết thêm thông tin, xem [Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/).

---

<a id="gwlbe-overview"></a>

## 1. Tổng quan

**📘 Theo docs AWS**

Sơ đồ sau cho thấy cách các application server truy cập security appliance qua AWS PrivateLink. Các application server chạy trong một subnet của service consumer VPC. Bạn tạo một Gateway Load Balancer endpoint trong một subnet khác của cùng VPC đó. Mọi lưu lượng vào service consumer VPC qua internet gateway trước hết được định tuyến tới Gateway Load Balancer endpoint để kiểm tra, rồi được định tuyến tới subnet đích. Tương tự, mọi lưu lượng rời các application server được định tuyến tới Gateway Load Balancer endpoint để kiểm tra trước khi được định tuyến trở ra qua internet gateway.

![Dùng Gateway Load Balancer endpoint để truy cập security appliance.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/gateway-load-balancer-endpoint.png)

**Lưu lượng từ internet tới các application server (mũi tên xanh dương):**

1. Lưu lượng vào service consumer VPC qua internet gateway.
1. Lưu lượng được gửi tới Gateway Load Balancer endpoint, dựa trên cấu hình route table.
1. Lưu lượng được gửi tới Gateway Load Balancer để kiểm tra qua security appliance.
1. Lưu lượng được gửi trở lại Gateway Load Balancer endpoint sau khi kiểm tra.
1. Lưu lượng được gửi tới các application server, dựa trên cấu hình route table.

**Lưu lượng từ các application server ra internet (mũi tên cam):**

1. Lưu lượng được gửi tới Gateway Load Balancer endpoint, dựa trên cấu hình route table.
1. Lưu lượng được gửi tới Gateway Load Balancer để kiểm tra qua security appliance.
1. Lưu lượng được gửi trở lại Gateway Load Balancer endpoint sau khi kiểm tra.
1. Lưu lượng được gửi tới internet gateway, dựa trên cấu hình route table.
1. Lưu lượng được định tuyến trở ra internet.

---

<a id="gwlbe-ip-address-type"></a>

## 2. IP address type

**📘 Theo docs AWS**

Service provider có thể cung cấp service endpoint của mình cho service consumer qua IPv4, IPv6, hoặc cả IPv4 và IPv6, ngay cả khi security appliance của họ chỉ hỗ trợ IPv4. Nếu bạn bật hỗ trợ dualstack, các consumer hiện có có thể tiếp tục dùng IPv4 để truy cập dịch vụ, còn consumer mới có thể chọn dùng IPv6.

Nếu một Gateway Load Balancer endpoint hỗ trợ IPv4, các endpoint network interface có địa chỉ IPv4. Nếu một Gateway Load Balancer endpoint hỗ trợ IPv6, các endpoint network interface có địa chỉ IPv6. Địa chỉ IPv6 của endpoint network interface không truy cập được từ internet. Nếu bạn describe một endpoint network interface có địa chỉ IPv6, hãy để ý rằng `denyAllIgwTraffic` đang bật.

**Yêu cầu để bật IPv6 cho endpoint service**

- VPC và các subnet của endpoint service phải có IPv6 CIDR block liên kết.
- Gateway Load Balancer của endpoint service phải dùng IP address type dualstack. Các security appliance không cần hỗ trợ lưu lượng IPv6.

**Yêu cầu để bật IPv6 cho Gateway Load Balancer endpoint**

- Endpoint service phải có IP address type bao gồm hỗ trợ IPv6.
- IP address type của Gateway Load Balancer endpoint phải tương thích với subnet của Gateway Load Balancer endpoint, như mô tả sau:
  - **IPv4** – Gán địa chỉ IPv4 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có dải địa chỉ IPv4.
  - **IPv6** – Gán địa chỉ IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều là subnet IPv6-only.
  - **Dualstack** – Gán cả địa chỉ IPv4 và IPv6 cho các endpoint network interface. Tùy chọn này chỉ được hỗ trợ nếu mọi subnet được chọn đều có cả dải địa chỉ IPv4 và IPv6.
- Route table của các subnet trong service consumer VPC phải định tuyến lưu lượng IPv6, và network ACL của các subnet này phải cho phép lưu lượng IPv6.

---

<a id="gateway-load-balancer-endpoints-routing"></a>

## 3. Định tuyến

**📘 Theo docs AWS**

Để định tuyến lưu lượng tới endpoint service, chỉ định Gateway Load Balancer endpoint làm target trong route table, bằng ID của nó. Với sơ đồ ở trên, thêm các route vào route table như sau. Khi dùng Gateway Load Balancer endpoint làm target, bạn không thể chỉ định prefix list làm destination. Trong các bảng này, route IPv6 được đưa vào cho cấu hình dualstack.

**Route table của internet gateway**

Route table này phải có một route gửi lưu lượng đi tới các application server vào Gateway Load Balancer endpoint.

| Destination | Target |
| --- | --- |
| *VPC IPv4 CIDR* | Local |
| *VPC IPv6 CIDR* | Local |
| *Application subnet IPv4 CIDR* | *vpc-endpoint-id* |
| *Application subnet IPv6 CIDR* | *vpc-endpoint-id* |

**Route table của subnet chứa các application server**

Route table này phải có một route gửi toàn bộ lưu lượng từ các application server tới Gateway Load Balancer endpoint.

| Destination | Target |
| --- | --- |
| *VPC IPv4 CIDR* | Local |
| *VPC IPv6 CIDR* | Local |
| 0.0.0.0/0 | *vpc-endpoint-id* |
| ::/0 | *vpc-endpoint-id* |

**Route table của subnet chứa Gateway Load Balancer endpoint**

Route table này phải gửi lưu lượng được trả về sau khi kiểm tra tới đích cuối cùng. Với lưu lượng bắt nguồn từ internet, local route gửi lưu lượng tới các application server. Với lưu lượng bắt nguồn từ các application server, thêm một route gửi toàn bộ lưu lượng tới internet gateway.

| Destination | Target |
| --- | --- |
| *VPC IPv4 CIDR* | Local |
| *VPC IPv6 CIDR* | Local |
| 0.0.0.0/0 | *internet-gateway-id* |
| ::/0 | *internet-gateway-id* |

**💡 Giải thích thêm**

- Mẹo đọc ba bảng: mỗi route table trả lời câu "**từ chỗ này đi tiếp đâu**".
  - Từ internet gateway, muốn vào app → qua endpoint.
  - Từ app, muốn ra ngoài → qua endpoint.
  - Từ endpoint (đã kiểm tra xong) → vào app bằng local route, hoặc ra internet gateway.
