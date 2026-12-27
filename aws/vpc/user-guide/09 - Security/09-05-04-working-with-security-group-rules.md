# Configure security group rules

> Nguồn: **Amazon VPC User Guide — Configure security group rules**
> <https://docs.aws.amazon.com/vpc/latest/userguide/working-with-security-group-rules.html>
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

Sau khi tạo security group, bạn có thể thêm, cập nhật và xóa các quy tắc của nó. Khi bạn thêm, cập nhật hoặc xóa một quy tắc, thay đổi tự động được áp dụng cho các tài nguyên liên kết với security group.

**Giới hạn quy tắc**

Số quy tắc trong security group không được vượt giá trị MaxRules của nó. Nếu không đặt MaxRules, số quy tắc không được vượt quota Inbound or outbound rules per security group. Giới hạn áp dụng riêng cho các quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound. Nếu bạn thêm một quy tắc vượt giới hạn, request thất bại. Để đổi giới hạn, xem [Set the maximum number of rules for a security group](09-05-05-set-security-group-max-rules.md).

**Các quyền cần thiết**

Trước khi bắt đầu, đảm bảo bạn có các quyền cần thiết. Để biết thêm thông tin, xem [Manage security group rules](09-03-02-vpc-policy-examples.md#vpc-security-group-rules-iam).

**Giao thức và cổng**

- Với console, khi bạn chọn một type định nghĩa sẵn, **Protocol** và **Port range** được điền giúp bạn. Để nhập một dải cổng, bạn phải chọn một trong các custom type sau: **Custom TCP** hoặc **Custom UDP**.
- Với AWS CLI, bạn có thể thêm một quy tắc với một cổng bằng các tùy chọn `--protocol` và `--port`. Để thêm nhiều quy tắc, hoặc một quy tắc có dải cổng, dùng tùy chọn `--ip-permissions`.

**Nguồn và đích**

- Với console, bạn có thể chỉ định các mục sau làm nguồn cho quy tắc inbound hoặc đích cho quy tắc outbound:
  - **Custom** – Một IPv4 CIDR block, một IPv6 CIDR block, một security group hoặc một prefix list.
  - **Anywhere-IPv4** – IPv4 CIDR block 0.0.0.0/0.
  - **Anywhere-IPv6** – IPv6 CIDR block ::/0.
  - **My IP** – Địa chỉ public IPv4 của máy tính cục bộ của bạn.
- Với AWS CLI, bạn có thể chỉ định một IPv4 CIDR block bằng tùy chọn `--cidr` hoặc một security group bằng tùy chọn `--source-group`. Để chỉ định prefix list hoặc IPv6 CIDR block, dùng tùy chọn `--ip-permissions`.

> **Cảnh báo**
>
> Nếu chọn **Anywhere-IPv4**, bạn cho phép traffic từ mọi địa chỉ IPv4. Nếu chọn **Anywhere-IPv6**, bạn cho phép traffic từ mọi địa chỉ IPv6. Best practice là chỉ cho phép các dải địa chỉ IP cụ thể cần truy cập tài nguyên.

**Cấu hình quy tắc security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn security group.
1. Để sửa các quy tắc inbound, chọn **Edit inbound rules** từ **Actions** hoặc tab **Inbound rules**.
   1. Để thêm quy tắc, chọn **Add rule** rồi nhập type, giao thức, cổng và nguồn của quy tắc.

      Nếu type là TCP hoặc UDP, bạn phải nhập dải cổng được cho phép. Với custom ICMP, bạn phải chọn tên ICMP type từ **Protocol**, và tên code từ **Port range** nếu có. Với mọi type khác, giao thức và dải cổng được cấu hình giúp bạn.
   1. Để cập nhật quy tắc, đổi giao thức, mô tả và nguồn khi cần. Tuy nhiên, bạn không thể đổi loại nguồn. Ví dụ, nếu nguồn là IPv4 CIDR block, bạn không thể chỉ định IPv6 CIDR block, prefix list hoặc security group.
   1. Để xóa quy tắc, chọn nút **Delete** của nó.
1. Để sửa các quy tắc outbound, chọn **Edit outbound rules** từ **Actions** hoặc tab **Outbound rules**.
   1. Để thêm quy tắc, chọn **Add rule** rồi nhập type, giao thức, cổng và đích của quy tắc. Bạn cũng có thể nhập mô tả tùy chọn.

      Nếu type là TCP hoặc UDP, bạn phải nhập dải cổng được cho phép. Với custom ICMP, bạn phải chọn tên ICMP type từ **Protocol**, và tên code từ **Port range** nếu có. Với mọi type khác, giao thức và dải cổng được cấu hình giúp bạn.
   1. Để cập nhật quy tắc, đổi giao thức, mô tả và nguồn khi cần. Tuy nhiên, bạn không thể đổi loại nguồn. Ví dụ, nếu nguồn là IPv4 CIDR block, bạn không thể chỉ định IPv6 CIDR block, prefix list hoặc security group.
   1. Để xóa quy tắc, chọn nút **Delete** của nó.
1. Chọn **Save rules**.

**Cấu hình quy tắc security group bằng AWS CLI**

- **Thêm** – Dùng các lệnh [authorize-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-ingress.html) và [authorize-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-egress.html).
- **Gỡ** – Dùng các lệnh [revoke-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-ingress.html) và [revoke-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/revoke-security-group-egress.html).
- **Sửa** – Dùng các lệnh [modify-security-group-rules](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-security-group-rules.html), [update-security-group-rule-descriptions-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/update-security-group-rule-descriptions-ingress.html) và [update-security-group-rule-descriptions-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/update-security-group-rule-descriptions-egress.html).
- **Đổi số quy tắc tối đa** – Dùng lệnh [modify-security-group-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-security-group-attribute.html).
- **Gỡ số quy tắc tối đa** – Dùng lệnh [reset-security-group-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/reset-security-group-attribute.html).
