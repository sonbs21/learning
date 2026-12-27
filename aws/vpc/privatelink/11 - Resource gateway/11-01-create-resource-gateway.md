# Create a resource gateway in VPC Lattice

> Nguồn: **AWS PrivateLink Guide — Create a resource gateway in VPC Lattice**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/create-resource-gateway.html>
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

Dùng console để tạo resource gateway.

**Để tạo resource gateway bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, dưới **PrivateLink and Lattice**, chọn **Resource gateways**.
1. Chọn **Create resource gateway**.
1. Nhập một tên duy nhất trong tài khoản AWS của bạn.
1. Chọn loại địa chỉ IP cho resource gateway.
1. Với **IP address type**, chọn IP address type cho resource gateway.
   1. Nếu bạn đã chọn **IPv4** hoặc **Dualstack** cho **IP address type**, bạn có thể nhập số địa chỉ IPv4 cho mỗi ENI của resource gateway.

      Mặc định là 16 địa chỉ IPv4 cho mỗi ENI. Đây là số IP phù hợp để tạo kết nối với các tài nguyên backend của bạn.
1. Chọn VPC chứa tài nguyên.
1. Với **Security groups**, chọn tối đa năm security group để kiểm soát lưu lượng inbound từ VPC tới service network.
1. Với **Resource Config DNS Resolution**, chọn cách bạn muốn DNS được phân giải cho các domain-name target.
   1. Nếu bạn dùng DNS server riêng hoặc domain-name target của bạn nằm trong một Route 53 private hosted zone, đặt DNS resolution là IN\_VPC.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create resource gateway**.

**Để tạo resource gateway bằng AWS CLI**

Dùng lệnh [create-resource-gateway](https://docs.aws.amazon.com/cli/latest/reference/vpc-lattice/create-resource-gateway.html).

**💡 Giải thích thêm**

- Ở bước **Security groups**, trang gốc nói về lưu lượng "inbound từ VPC tới service network". Trang [Resource gateway in VPC Lattice](11-00-resource-gateway.md#resource-gateway-security-groups) thì nói security group của resource gateway kiểm soát lưu lượng **outbound** từ gateway tới tài nguyên.
