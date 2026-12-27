# Regional NAT gateways for automatic multi-AZ expansion

> Nguồn: **Amazon VPC User Guide — Regional NAT gateways for automatic multi-AZ expansion**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateways-regional.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lợi ích](#1-lợi-ích)
2. [Khi nào nên dùng regional NAT gateway](#2-khi-nào-nên-dùng-regional-nat-gateway)
3. [Cách regional NAT gateway hoạt động](#3-cách-regional-nat-gateway-hoạt-động)
4. [Giá](#4-giá)
5. [Tạo regional NAT gateway](#5-tạo-regional-nat-gateway)
6. [Chuyển từ zonal sang regional NAT gateway](#6-chuyển-từ-zonal-sang-regional-nat-gateway)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng regional NAT gateway khi bạn muốn đơn giản hóa kiến trúc mạng, cải thiện tình trạng bảo mật và có tính sẵn sàng cao theo mặc định. Regional NAT gateway tự động mở rộng trên các Availability Zone dựa trên sự hiện diện của workload. Khác với NAT gateway tiêu chuẩn (gọi là zonal NAT gateway), vốn hoạt động trong một Availability Zone duy nhất, regional NAT gateway đi theo workload của bạn để mang lại tính sẵn sàng cao tự động.

![So sánh zonal NAT gateway ở hai Availability Zone với regional NAT gateway trải trên các zone.](https://docs.aws.amazon.com/vpc/latest/userguide/images/rnat.drawio.png)

Sơ đồ A bên trái thể hiện cách thiết lập hiện tại với zonal NAT Gateway. Trước tiên bạn tạo các zonal NAT Gateway cho từng Availability Zone và đặt chúng trong public subnet. Sau đó bạn cấu hình các route riêng cho từng Availability Zone, từ private subnet tới NAT trong Availability Zone đó. Bạn lặp lại bước này mỗi khi workload mở rộng sang một Availability Zone mới, để có tính sẵn sàng cao. Ngoài ra, bạn cần thêm các route tới internet gateway trong route table của subnet chứa NAT ở từng Availability Zone.

Ngược lại, với regional NAT Gateway, bạn không cần tạo public subnet để đặt nó. Bạn cũng không phải tạo và xóa NAT Gateway hay sửa route table mỗi khi workload mở rộng sang Availability Zone mới. Thay vào đó, bạn chỉ cần tạo một NAT Gateway ở chế độ regional, chọn VPC, và nó tự động mở rộng và thu hẹp trên mọi AZ dựa trên sự hiện diện của workload để mang lại tính sẵn sàng cao. Như trong sơ đồ B, bạn có thể định tuyến traffic từ các tài nguyên trong private subnet trên mọi AZ tới một regional NAT Gateway ID duy nhất này, hoặc dùng cùng một route table cho các subnet trong AZ để thực hiện dịch địa chỉ mạng. Khi bạn tạo regional NAT Gateway, AWS tự động tạo một route table cho nó, có sẵn một route tới internet gateway được cấu hình trước. Bạn có thể dùng route table này để thêm các route trả về cho middlebox.

---

<a id="benefits"></a>

## 1. Lợi ích

**📘 Theo docs AWS**

Regional NAT gateway mang lại các lợi ích sau:

- **Thiết lập đơn giản hơn** – Dùng một NAT ID duy nhất trên mọi Availability Zone có network interface, nên bạn có thể dùng cùng một entry route cho các subnet ở những Availability Zone khác nhau.
- **Bảo mật tốt hơn** – Không cần public subnet. Regional NAT Gateway là một tài nguyên độc lập có route table riêng, và bạn không cần public subnet trong VPC để đặt nó; điều này giảm khả năng cấu hình nhầm tài nguyên riêng tư vào các subnet có kết nối public.
- **Tính sẵn sàng cao tự động** – Tự động mở rộng và thu hẹp theo phạm vi workload để duy trì zonal affinity, mang lại tính sẵn sàng cao theo mặc định.
- **Giới hạn cổng và IP cao hơn** – Regional NAT Gateway hỗ trợ tối đa 32 địa chỉ IP mỗi Availability Zone (so với 8 của zonal NAT gateway). Mỗi địa chỉ IP tăng thêm 55,000 vào giới hạn kết nối đồng thời tới một đích phổ biến (xác định bằng tổ hợp duy nhất của IP đích, cổng đích và giao thức).

---

<a id="when-to-use-regional-nat-gateways"></a>

## 2. Khi nào nên dùng regional NAT gateway

**📘 Theo docs AWS**

Hãy cân nhắc dùng Regional NAT Gateway cho mọi use case, trừ những use case cần kết nối riêng tư. Regional NAT Gateway không cung cấp kết nối riêng tư, và AWS khuyến nghị dùng NAT Gateway ở chế độ khả dụng zonal cho các use case private NAT.

---

<a id="how-regional-nat-gateways-work"></a>

## 3. Cách regional NAT gateway hoạt động

**📘 Theo docs AWS**

Khi bạn khởi chạy tài nguyên trong một Availability Zone mới, regional NAT gateway phát hiện sự hiện diện của một network interface (ENI) trong Availability Zone đó và tự động mở rộng sang zone đó. Tương tự, NAT Gateway thu hẹp khỏi Availability Zone không có workload nào hoạt động.

Regional NAT Gateway có thể mất tới 60 phút để mở rộng sang một Availability Zone mới sau khi một tài nguyên được khởi tạo ở đó. Cho đến khi việc mở rộng hoàn tất, traffic liên quan từ tài nguyên này được regional NAT Gateway xử lý xuyên zone, ở một trong các Availability Zone đang có.

Regional NAT gateway hỗ trợ hai chế độ:

- **Automatic mode** – Ở chế độ này, AWS tự động quản lý địa chỉ IP và việc mở rộng Availability Zone (khuyến nghị). Nếu muốn dùng địa chỉ IP của riêng bạn ở chế độ này và bạn dùng Amazon VPC IPAM, xem [Define public IPv4 allocation strategy with IPAM policies](https://docs.aws.amazon.com/vpc/latest/ipam/define-public-ipv4-allocation-strategy-with-ipam-policies.html) trong *Amazon VPC IPAM User Guide*.
- **Manual mode** – Ở chế độ này, bạn tự quản lý địa chỉ IP và kiểm soát việc dịch địa chỉ mạng cho từng Availability Zone. Ở manual mode, bạn chịu trách nhiệm mở rộng và thu hẹp NAT gateway trên các Availability Zone.

> **Quan trọng**
>
> Regional NAT gateway hỗ trợ AWS Transit Gateway làm route hợp lệ trong route table của regional NAT gateway. Regional NAT gateway không hỗ trợ private NAT. Nếu cần private NAT, hãy dùng zonal NAT gateway. Regional NAT gateway không được hỗ trợ ở các Availability Zone bị hạn chế (constrained).

---

<a id="pricing"></a>

## 4. Giá

**📘 Theo docs AWS**

Để biết thông tin về giá, xem [Amazon VPC Pricing](https://aws.amazon.com/vpc/pricing/).

---

<a id="create-a-regional-nat-gateway"></a>

## 5. Tạo regional NAT gateway

**📘 Theo docs AWS**

<a id="using-the-console"></a>

### 5.1. Dùng console

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **NAT gateways**.
1. Chọn **Create NAT gateway**.
1. Với **Availability mode**, chọn **Regional**. Bạn không cần chỉ định subnet nào khi chọn chế độ khả dụng regional.
1. Chọn một VPC.
1. Hoàn thành phần cấu hình còn lại rồi chọn **Create NAT gateway**.

<a id="using-the-aws-cli"></a>

### 5.2. Dùng AWS CLI

Tạo regional NAT gateway

```
aws ec2 create-nat-gateway --vpc-id vpc-12345678 --availability-mode regional
```

Xem chi tiết NAT gateway

```
aws ec2 describe-nat-gateways --nat-gateway-ids nat-12345678
```

Thêm địa chỉ IP (manual mode)

```
aws ec2 associate-nat-gateway-address --nat-gateway-id nat-12345678 --availability-zone us-east-1b --allocation-ids eipalloc-12345678
```

Gỡ địa chỉ IP

```
aws ec2 disassociate-nat-gateway-address --nat-gateway-id nat-12345678 --association-ids eipassoc-12345678
```

Xóa regional NAT gateway

```
aws ec2 delete-nat-gateway --nat-gateway-id nat-12345678
```

---

<a id="convert-from-zonal-to-regional-nat-gateways"></a>

## 6. Chuyển từ zonal sang regional NAT gateway

**📘 Theo docs AWS**

> **Quan trọng**
>
> Việc này sẽ reset các kết nối đang có. AWS khuyến nghị hoàn thành các bước này trong khung giờ bảo trì của bạn.

Bạn có thể chuyển các zonal NAT gateway đang có thành một regional NAT gateway theo một trong hai cách:

**Nếu bạn chấp nhận dùng regional NAT Gateway với địa chỉ IP mới:**

1. Tạo một regional NAT gateway mới
1. Cập nhật các route table để trỏ tới regional NAT gateway
1. Xóa các zonal NAT gateway cũ

Cách này dùng địa chỉ IP mới và reset các kết nối đang có khi route được cập nhật.

**Nếu bạn muốn dùng lại các địa chỉ IP đang có với regional NAT Gateway:**

1. Xóa các zonal NAT gateway đang có để giải phóng địa chỉ IP của chúng
1. Tạo một regional NAT gateway dùng các địa chỉ IP đã giải phóng
1. Cập nhật các route table để trỏ tới regional NAT gateway

Cách này giữ được địa chỉ IP nhưng cần một khung giờ bảo trì, vì traffic bị gián đoạn trong lúc chuyển đổi.

**💡 Giải thích thêm**

| | Zonal NAT gateway | Regional NAT gateway |
| --- | --- | --- |
| Phạm vi | Một Availability Zone | Tự mở rộng theo workload |
| Cần public subnet | Có | Không |
| IP tối đa mỗi AZ | 8 | 32 |
| Private NAT | Hỗ trợ | Không hỗ trợ |
