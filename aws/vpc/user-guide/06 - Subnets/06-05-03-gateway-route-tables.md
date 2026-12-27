# Gateway route tables

> Nguồn: **Amazon VPC User Guide — Gateway route tables**
> <https://docs.aws.amazon.com/vpc/latest/userguide/gateway-route-tables.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các route của gateway route table](#1-các-route-của-gateway-route-table)
2. [Quy tắc và các điểm cần cân nhắc](#2-quy-tắc-và-các-điểm-cần-cân-nhắc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể liên kết một route table với internet gateway hoặc virtual private gateway. Khi route table liên kết với một gateway, nó được gọi là *gateway route table*. Bạn có thể tạo gateway route table để kiểm soát chi tiết đường định tuyến của traffic đi vào VPC. Ví dụ, bạn có thể chặn bắt traffic đi vào VPC qua internet gateway bằng cách chuyển hướng traffic đó tới một middlebox appliance (chẳng hạn một thiết bị bảo mật) trong VPC.

---

<a id="gateway-route-table-routes"></a>

## 1. Các route của gateway route table

**📘 Theo docs AWS**

Gateway route table liên kết với internet gateway hỗ trợ các route có những target sau:

- Local route mặc định
- [Gateway Load Balancer endpoint](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/)
- Network interface của một middlebox appliance

Gateway route table liên kết với virtual private gateway hỗ trợ các route có những target sau:

- Local route mặc định
- [Gateway Load Balancer endpoint](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/)
- Network interface của một middlebox appliance

Khi target là Gateway Load Balancer endpoint hoặc network interface, các destination sau được phép:

- Toàn bộ IPv4 hoặc IPv6 CIDR block của VPC. Trong trường hợp này, bạn thay target của local route mặc định.
- Toàn bộ IPv4 hoặc IPv6 CIDR block của một subnet trong VPC. Đây là route cụ thể hơn local route mặc định.

Nếu bạn đổi target của local route trong gateway route table thành một network interface trong VPC, sau này bạn có thể khôi phục nó về target `local` mặc định. Để biết thêm thông tin, xem [Replace or restore the target for a local route](06-05-10-replace-local-route-target.md).

**Ví dụ**

Trong gateway route table sau, traffic có đích là subnet có CIDR block `172.31.0.0/20` được định tuyến tới một network interface cụ thể. Traffic có đích là mọi subnet khác trong VPC dùng local route.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | Local |
| 172.31.0.0/20 | *eni-id* |

**Ví dụ**

Trong gateway route table sau, target của local route được thay bằng ID của một network interface. Traffic có đích là mọi subnet trong VPC được định tuyến tới network interface đó.

| Destination | Target |
| --- | --- |
| 172.31.0.0/16 | *eni-id* |

---

<a id="gateway-route-table-rules"></a>

## 2. Quy tắc và các điểm cần cân nhắc

**📘 Theo docs AWS**

Bạn không thể liên kết route table với gateway nếu có bất kỳ điều nào sau đây:

- Route table chứa các route đang có với target không phải là network interface, Gateway Load Balancer endpoint hoặc local route mặc định.
- Route table chứa các route đang có tới những CIDR block nằm ngoài các dải của VPC.
- Route propagation đang bật cho route table.

Ngoài ra, các quy tắc và điểm cần cân nhắc sau được áp dụng:

- Bạn không thể thêm route tới CIDR block nằm ngoài các dải của VPC, kể cả những dải lớn hơn từng CIDR block của VPC.
- Bạn chỉ có thể chỉ định `local`, một Gateway Load Balancer endpoint hoặc một network interface làm target. Bạn không thể chỉ định loại target nào khác, kể cả địa chỉ IP của từng host. Để biết thêm thông tin, xem [Example routing options](06-05-05-route-table-options.md).
- Bạn không thể chỉ định prefix list làm destination.
- Bạn không thể dùng gateway route table để kiểm soát hoặc chặn bắt traffic bên ngoài VPC, ví dụ traffic qua một transit gateway đã gắn. Bạn chỉ có thể chặn bắt traffic đi vào VPC và chuyển hướng nó tới một target khác trong cùng VPC đó.
- Để đảm bảo traffic tới được middlebox appliance, network interface đích phải được gắn vào một instance đang chạy. Với traffic đi qua internet gateway, network interface đích còn phải có địa chỉ public IP.
- Khi cấu hình middlebox appliance, hãy lưu ý các [điểm cần cân nhắc với appliance](06-05-05-route-table-options.md#appliance-considerations).
- Khi bạn định tuyến traffic qua một middlebox appliance, traffic trả về từ subnet đích phải được định tuyến qua cùng appliance đó. Định tuyến bất đối xứng (asymmetric routing) không được hỗ trợ.
- Các quy tắc của route table áp dụng cho mọi traffic rời subnet. Traffic rời subnet được định nghĩa là traffic có đích là địa chỉ MAC của gateway router của subnet đó. Traffic có đích là địa chỉ MAC của một network interface khác trong subnet dùng định tuyến tầng data link (layer 2) thay vì tầng network (layer 3), nên các quy tắc không áp dụng cho traffic này.
- Không phải Local Zone nào cũng hỗ trợ edge association với virtual private gateway. Để biết thêm về các zone có hỗ trợ, xem [Considerations](https://docs.aws.amazon.com/local-zones/latest/ug/how-local-zones-work.html#considerations) trong *AWS Local Zones User Guide*.
