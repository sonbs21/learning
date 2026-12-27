# Enable DNS resolution for a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Enable DNS resolution for a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-dns.html>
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

Thiết lập DNS của VPC peering connection quyết định cách public DNS hostname được phân giải cho các request đi qua VPC peering connection. Nếu một EC2 instance ở một phía của VPC peering connection gửi request tới một EC2 instance ở phía kia bằng public IPv4 DNS hostname của instance đó, DNS hostname được phân giải như sau.

**Phân giải DNS bị tắt (mặc định)**

Public IPv4 DNS hostname phân giải thành địa chỉ IPv4 public của instance.

**Phân giải DNS được bật**

Public IPv4 DNS hostname phân giải thành địa chỉ IPv4 private của instance.

**Yêu cầu**

- Cả hai VPC phải bật DNS hostnames và DNS resolution. Để biết thêm thông tin, xem [DNS attributes for your VPC](https://docs.aws.amazon.com/vpc/latest/userguide/AmazonDNS-concepts.html#vpc-dns-support) trong *Amazon VPC User Guide*.
- Peering connection phải ở trạng thái `active`. Bạn không thể bật phân giải DNS khi tạo peering connection.
- Chủ sở hữu requester VPC phải sửa các peering option của requester VPC, và chủ sở hữu accepter VPC phải sửa các peering option của accepter VPC. Nếu các VPC ở cùng tài khoản, bạn có thể bật phân giải DNS cho requester VPC và accepter VPC cùng lúc. Cách này dùng được cho cả VPC peering connection cùng Region và khác Region.

**Để bật phân giải DNS cho peering connection bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**.
1. Chọn VPC peering connection.
1. Chọn **Actions**, **Edit DNS settings**.
1. Để bật phân giải DNS cho các request từ requester VPC, chọn **Requester DNS resolution**, **Allow accepter VPC to resolve the DNS of requester VPC**.
1. Để đảm bảo phân giải DNS cho các request từ accepter VPC, chọn **Accepter DNS resolution**, **Allow requester VPC to resolve the DNS of accepter VPC**.
1. Chọn **Save changes**.

**Để bật phân giải DNS bằng command line**

- [modify-vpc-peering-connection-options](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-peering-connection-options.html) (AWS CLI)
- [Edit-EC2VpcPeeringConnectionOption](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcPeeringConnectionOption.html) (AWS Tools for Windows PowerShell)

**Để describe các option của VPC peering connection bằng command line**

- [describe-vpc-peering-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-vpc-peering-connections.html) (AWS CLI)
- [Get-EC2VpcPeeringConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2VpcPeeringConnection.html) (AWS Tools for Windows PowerShell)

**💡 Giải thích thêm**

- Ở hai bước chọn DNS trên console, lời dẫn của trang gốc và tên tùy chọn **ngược chiều nhau**: lời dẫn nói "request **từ requester** VPC", còn tên tùy chọn nói cho phép **accepter** phân giải DNS của requester. Khi thao tác, hãy đọc theo **tên tùy chọn** trên console. Muốn dùng được cả hai chiều thì chọn cả hai.
