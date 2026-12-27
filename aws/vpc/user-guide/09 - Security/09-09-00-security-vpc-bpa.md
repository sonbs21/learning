# Block public access to VPCs and subnets

> Nguồn: **Amazon VPC User Guide — Block public access to VPCs and subnets**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-vpc-bpa.html>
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

VPC Block Public Access (BPA) là một tính năng bảo mật tập trung, ngăn chặn một cách có thẩm quyền việc truy cập từ public internet tới tài nguyên VPC trên toàn bộ một tài khoản AWS. Nó đảm bảo tuân thủ các yêu cầu bảo mật, đồng thời cho sự linh hoạt với các ngoại lệ cụ thể và khả năng kiểm toán.

Tính năng VPC BPA có các mode sau:

- **Bidirectional**: Mọi traffic tới và từ các internet gateway và egress-only internet gateway trong Region này (trừ các VPC và subnet được loại trừ) bị chặn.
- **Ingress-only**: Mọi internet traffic tới các VPC trong Region này (trừ các VPC hoặc subnet được loại trừ) bị chặn. Chỉ traffic tới và từ NAT gateway và egress-only internet gateway được cho phép, vì các gateway này chỉ cho phép thiết lập kết nối outbound.

Bạn cũng có thể tạo "exclusion" cho tính năng này với traffic không muốn chặn. Exclusion là một mode có thể áp dụng cho một VPC hoặc subnet, miễn cho nó khỏi mode VPC BPA của tài khoản, và cho phép truy cập hai chiều (bidirectional) hoặc chỉ chiều ra (egress-only).

Exclusion có thể có một trong các mode sau:

- **Bidirectional**: Mọi internet traffic tới và từ các VPC và subnet được loại trừ được cho phép.
- **Egress-only**: Outbound internet traffic từ các VPC và subnet được loại trừ được cho phép. Inbound internet traffic tới các VPC và subnet được loại trừ bị chặn. Điều này chỉ áp dụng khi VPC BPA được đặt là Bidirectional.

**Các chủ đề**

- [VPC BPA basics](09-09-01-security-vpc-bpa-basics.md)
- [Assess impact of VPC BPA and monitor VPC BPA](09-09-02-security-vpc-bpa-assess-impact-main.md)
- [Advanced example](09-09-03-security-vpc-bpa-example.md)

**💡 Giải thích thêm**

- Cẩn thận tên trùng nghĩa ngược: mode **Bidirectional** của BPA = **chặn** cả hai chiều; mode **Bidirectional** của exclusion = **cho phép** cả hai chiều.
