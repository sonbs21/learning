# Troubleshoot Networking Flexible Cost Allocation

> Nguồn: **Amazon VPC User Guide — Troubleshoot Networking Flexible Cost Allocation**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-troubleshoot.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Mức sử dụng không được liệt kê chi tiết trong báo cáo](#1-mức-sử-dụng-không-được-liệt-kê-chi-tiết-trong-báo-cáo)
2. [Một phần mức sử dụng không được liệt kê chi tiết](#2-một-phần-mức-sử-dụng-không-được-liệt-kê-chi-tiết)
3. [Mức sử dụng được gắn nhãn ở cấp ít cụ thể hơn cấp đã chỉ định](#3-mức-sử-dụng-được-gắn-nhãn-ở-cấp-ít-cụ-thể-hơn-cấp-đã-chỉ-định)
4. [Nhãn CIDR không được áp dụng cho một phần mức sử dụng](#4-nhãn-cidr-không-được-áp-dụng-cho-một-phần-mức-sử-dụng)
5. [Các thay đổi policy không có hiệu lực](#5-các-thay-đổi-policy-không-có-hiệu-lực)
6. [Không tạo, sửa hoặc xóa được policy](#6-không-tạo-sửa-hoặc-xóa-được-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các chủ đề sau giúp bạn xử lý những sự cố thường gặp khi dùng Networking Flexible Cost Allocation (FCA).

---

<a id="networking-flex-cost-allocation-ts-not-itemized"></a>

## 1. Mức sử dụng không được liệt kê chi tiết trong báo cáo

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã liên kết policy với một tài nguyên, nhưng Cost and Usage Report hiển thị một khoản phí duy nhất cho tài nguyên.

**Nguyên nhân**

Một trong các điều sau đúng.

- Association chưa tới thời điểm hiệu lực dự kiến. Việc phân bổ không bắt đầu trước thời điểm đó.
- Showback bị tắt cho policy.
- Bạn chưa bật tùy chọn **Networking flexible cost allocation**, hoặc báo cáo bạn đang xem không có split cost allocation data. Các báo cáo không có split cost allocation data luôn hiển thị một line item duy nhất cho tài nguyên.
- Traffic không thuộc phạm vi của policy. Ví dụ, traffic đi tới virtual private gateway hoặc đi liên Region, hoặc có một thiết bị như transit gateway nằm giữa hai instance trong một Amazon EC2 instance policy.

**Giải pháp**

Kiểm tra association ở tab **Associations** trên trang chi tiết policy, và kiểm tra showback đã được bật cho policy. Xác nhận bạn đã bật tùy chọn **Networking flexible cost allocation** và báo cáo có split cost allocation data. Để biết thêm thông tin, xem [Turning on the data in your Cost and Usage Reports](08-04-02-networking-flex-cost-allocation-work-with.md#networking-flex-cost-allocation-turn-on) và [Networking Flexible Cost Allocation limitations](08-04-08-networking-flex-cost-allocation-limitations.md).

---

<a id="networking-flex-cost-allocation-ts-some-not-itemized"></a>

## 2. Một phần mức sử dụng không được liệt kê chi tiết

**📘 Theo docs AWS**

**Vấn đề**

Một phần mức sử dụng của tài nguyên được liệt kê chi tiết, nhưng phần còn lại vẫn nằm trong line item của tài nguyên dùng chung.

**Nguyên nhân**

Không xác định được tài nguyên tạo ra mức sử dụng của một số luồng, hoặc một số luồng không thuộc phạm vi của policy. Mức sử dụng đó được tính phí như bình thường.

**Giải pháp**

Không cần làm gì. Các line item chi tiết cộng với phần mức sử dụng còn lại bằng tổng của tài nguyên.

---

<a id="networking-flex-cost-allocation-ts-less-specific"></a>

## 3. Mức sử dụng được gắn nhãn ở cấp ít cụ thể hơn cấp đã chỉ định

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã chỉ định một độ chi tiết như `ec2`, nhưng một phần mức sử dụng được gắn nhãn bằng subnet, VPC hoặc peering connection.

**Nguyên nhân**

Không xác định được tài nguyên tạo ra mức sử dụng ở độ chi tiết đã chỉ định. Ví dụ, tài nguyên không phải Amazon EC2 instance, traffic đi qua transit gateway, hoặc peer nằm trong tài khoản khác.

**Giải pháp**

Không cần làm gì. Mức sử dụng được liệt kê ở cấp ít cụ thể hơn kế tiếp có thể xác định được.

---

<a id="networking-flex-cost-allocation-ts-cidr"></a>

## 4. Nhãn CIDR không được áp dụng cho một phần mức sử dụng

**📘 Theo docs AWS**

**Vấn đề**

Một phần mức sử dụng không được gắn nhãn CIDR trong policy.

**Nguyên nhân**

Địa chỉ IP của traffic không khớp dải CIDR nào trong policy, hoặc policy chỉ định chiều ngược lại. Policy có `PrefixesType` là `source-prefixes` chỉ khớp địa chỉ nguồn, và `destination-prefixes` chỉ khớp địa chỉ đích.

**Giải pháp**

Kiểm tra các dải CIDR và chiều trong policy. Mức sử dụng không khớp dải nào được tính phí như bình thường.

---

<a id="networking-flex-cost-allocation-ts-no-effect"></a>

## 5. Các thay đổi policy không có hiệu lực

**📘 Theo docs AWS**

**Vấn đề**

Bạn đã sửa policy, nhưng việc phân bổ dùng cấu hình trước đó, hoặc việc phân bổ dừng lại.

**Nguyên nhân**

Association chỉ dùng version mới nhất của policy, và version mới nhất có thời điểm hiệu lực dự kiến riêng. Nếu bạn tạo một version khác trước khi version đầu có hiệu lực, version đầu bị bỏ qua.

**Giải pháp**

Chờ version mới nhất có hiệu lực. Để xem các version của policy, dùng tab **Policy** trên trang chi tiết policy, hoặc dùng lệnh `get-networking-flex-cost-allocation-policy-versions`.

---

<a id="networking-flex-cost-allocation-ts-cant-manage"></a>

## 6. Không tạo, sửa hoặc xóa được policy

**📘 Theo docs AWS**

**Vấn đề**

Request tạo, sửa hoặc xóa policy hoặc association bị từ chối kèm một thông điệp từ quản trị viên của bạn.

**Nguyên nhân**

Có một declarative policy áp dụng cho tài khoản của bạn.

**Giải pháp**

Liên hệ quản trị viên tổ chức của bạn.
