# Middlebox routing wizard

> Nguồn: **Amazon VPC User Guide — Middlebox routing wizard**
> <https://docs.aws.amazon.com/vpc/latest/userguide/middlebox-routing-console.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết của middlebox routing wizard](#1-điều-kiện-tiên-quyết-của-middlebox-routing-wizard)
2. [Các điểm cần cân nhắc với middlebox routing wizard](#2-các-điểm-cần-cân-nhắc-với-middlebox-routing-wizard)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu muốn cấu hình kiểm soát chi tiết đường định tuyến của traffic đi vào hoặc rời VPC, ví dụ bằng cách chuyển hướng traffic tới một security appliance, bạn có thể dùng middlebox routing wizard trong VPC console. Middlebox routing wizard giúp bạn bằng cách tự động tạo các route table và route (hop) cần thiết để chuyển hướng traffic theo nhu cầu.

Middlebox routing wizard có thể giúp bạn cấu hình định tuyến cho các kịch bản sau:

- Định tuyến traffic tới một middlebox appliance, ví dụ một Amazon EC2 instance được cấu hình làm security appliance.
- Định tuyến traffic tới một Gateway Load Balancer. Để biết thêm thông tin, xem [User Guide for Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/).

Để biết thêm thông tin, xem [Middlebox scenarios](06-06-02-00-middlebox-routing-examples.md).

**Các chủ đề**

- [Redirect VPC traffic to a security appliance](06-06-01-working-with-routing-console.md)
- [Middlebox scenarios](06-06-02-00-middlebox-routing-examples.md)

---

<a id="routing-console-rules"></a>

## 1. Điều kiện tiên quyết của middlebox routing wizard

**📘 Theo docs AWS**

Xem lại [Các điểm cần cân nhắc với middlebox routing wizard](#console-routes-considerations). Sau đó, đảm bảo bạn có các thông tin sau trước khi dùng middlebox routing wizard.

- VPC.
- Tài nguyên nơi traffic xuất phát hoặc đi vào VPC, ví dụ internet gateway, virtual private gateway hoặc network interface.
- Network interface của middlebox hoặc Gateway Load Balancer endpoint.
- Subnet đích của traffic.

---

<a id="console-routes-considerations"></a>

## 2. Các điểm cần cân nhắc với middlebox routing wizard

**📘 Theo docs AWS**

Lưu ý các điểm sau khi dùng middlebox routing wizard:

- Nếu muốn kiểm tra (inspect) traffic, bạn có thể dùng internet gateway hoặc virtual private gateway làm source.
- Nếu bạn dùng cùng một middlebox trong cấu hình nhiều middlebox trong cùng VPC, đảm bảo middlebox ở cùng vị trí hop cho cả hai subnet.
- Appliance phải được cấu hình trong một subnet riêng, khác với subnet nguồn hoặc subnet đích.
- Bạn phải tắt source/destination check trên appliance. Để biết thêm thông tin, xem [Changing the Source or Destination Checking](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html#change_source_dest_check) trong *Amazon EC2 User Guide*.
- Các route table và route do middlebox routing wizard tạo tính vào quota của bạn. Để biết thêm thông tin, xem [Route tables](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-route-tables).
- Nếu bạn xóa một tài nguyên, ví dụ một network interface, các liên kết route table với tài nguyên đó bị gỡ. Nếu tài nguyên đó là target, destination của route được đặt thành blackhole. Các route table không bị xóa.
- Subnet của middlebox và subnet đích phải liên kết với một route table không phải mặc định.

> **Lưu ý**
>
> AWS khuyến nghị dùng middlebox routing wizard để sửa hoặc xóa các route table bạn đã tạo bằng middlebox routing wizard.

- Nếu bạn dùng middlebox routing để định tuyến qua một security appliance, [security group referencing](../09%20-%20Security/09-05-01-security-group-rules.md#security-group-referencing) giữa source và đích cuối cùng sau khi kiểm tra không được hỗ trợ.
