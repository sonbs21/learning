# Create a network ACL for your VPC

> Nguồn: **Amazon VPC User Guide — Create a network ACL for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/create-network-acl.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo network ACL](#1-bước-1-tạo-network-acl)
2. [Bước 2: Thêm quy tắc](#2-bước-2-thêm-quy-tắc)
3. [Bước 3: Liên kết subnet với network ACL](#3-bước-3-liên-kết-subnet-với-network-acl)
4. [(Tùy chọn) Quản lý network ACL bằng Firewall Manager](#4-tùy-chọn-quản-lý-network-acl-bằng-firewall-manager)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các tác vụ sau cho bạn biết cách tạo network ACL, thêm quy tắc vào network ACL, rồi liên kết network ACL với một subnet.

---

<a id="CreateACL"></a>

## 1. Bước 1: Tạo network ACL

**📘 Theo docs AWS**

Bạn có thể tạo custom network ACL cho VPC. Các quy tắc ban đầu của custom network ACL chặn mọi inbound và outbound traffic. Custom network ACL mới mặc định không liên kết với subnet nào và phải được liên kết tường minh với các subnet.

**Tạo network ACL bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**.
1. Chọn **Create network ACL**.
1. (Tùy chọn) Với **Name**, nhập tên cho network ACL.
1. Với **VPC**, chọn VPC.
1. (Tùy chọn) Với **Tags**, chọn **Add tag** rồi nhập tag key và tag value.
1. Chọn **Create network ACL**.

**Tạo network ACL bằng dòng lệnh**

- [create-network-acl](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-network-acl.html) (AWS CLI)
- [New-EC2NetworkAcl](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2NetworkAcl.html) (AWS Tools for Windows PowerShell)

---

<a id="Rules"></a>

## 2. Bước 2: Thêm quy tắc

**📘 Theo docs AWS**

Bạn có thể thêm các quy tắc cho phép hoặc từ chối inbound hoặc outbound traffic.

AWS xử lý các quy tắc theo thứ tự, bắt đầu từ quy tắc có số nhỏ nhất. AWS khuyến nghị bạn để khoảng trống giữa các rule number (chẳng hạn 100, 200, 300), thay vì dùng các số liên tiếp (101, 102, 103). Điều này giúp thêm quy tắc mới dễ hơn mà không phải đánh số lại các quy tắc đang có.

Nếu dùng Amazon EC2 API hoặc công cụ dòng lệnh, bạn không thể sửa quy tắc. Bạn chỉ có thể thêm và xóa quy tắc. Nếu dùng Amazon VPC console, bạn có thể sửa các mục của quy tắc đang có. Console gỡ quy tắc đang có và thêm quy tắc mới giúp bạn. Nếu cần đổi thứ tự của một quy tắc trong ACL, bạn phải thêm quy tắc mới với rule number mới, rồi xóa quy tắc gốc.

**Thêm quy tắc vào network ACL bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**.
1. Chọn network ACL.
1. Để thêm quy tắc inbound, làm như sau:
   1. Chọn tab **Inbound rules**.
   1. Chọn **Edit inbound rules**, **Add new rule**.
   1. Nhập một rule number chưa được dùng, type, giao thức, dải cổng, nguồn, và cho phép hay từ chối traffic. Với một số type, AWS điền giao thức và cổng giúp bạn. Nếu được yêu cầu dải cổng, nhập một số cổng hoặc một dải cổng (ví dụ 49152-65535).

      Để dùng một giao thức không có trong danh sách, chọn **Custom Protocol** cho type rồi chọn giao thức. Để biết thêm thông tin, xem [IANA Protocol Numbers](http://www.iana.org/assignments/protocol-numbers/protocol-numbers.xhtml).
   1. Chọn **Save changes**.
1. Để thêm quy tắc outbound, làm như sau:
   1. Chọn tab **Outbound rules**.
   1. Chọn **Edit outbound rules**, **Add new rule**.
   1. Nhập một rule number chưa được dùng, type, giao thức, dải cổng, nguồn, và cho phép hay từ chối traffic. Với một số type, AWS điền giao thức và cổng giúp bạn. Nếu được yêu cầu dải cổng, nhập một số cổng hoặc một dải cổng (ví dụ 49152-65535).

      Để dùng một giao thức không có trong danh sách, chọn **Custom Protocol** cho type rồi chọn giao thức. Để biết thêm thông tin, xem [IANA Protocol Numbers](http://www.iana.org/assignments/protocol-numbers/protocol-numbers.xhtml).
   1. Chọn **Save changes**.

**Thêm quy tắc vào network ACL bằng dòng lệnh**

- [create-network-acl-entry](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-network-acl-entry.html) (AWS CLI)
- [New-EC2NetworkAclEntry](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2NetworkAclEntry.html) (AWS Tools for Windows PowerShell)

**Thay thế một quy tắc trong network ACL bằng dòng lệnh**

- [replace-network-acl-entry](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-network-acl-entry.html) (AWS CLI)
- [Set-EC2NetworkAclEntry](https://docs.aws.amazon.com/powershell/latest/reference/items/Set-EC2NetworkAclEntry.html) (AWS Tools for Windows PowerShell)

**Xóa một quy tắc khỏi network ACL bằng dòng lệnh**

- [delete-network-acl-entry](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-network-acl-entry.html) (AWS CLI)
- [Remove-EC2NetworkAclEntry](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2NetworkAclEntry.html) (AWS Tools for Windows PowerShell)

---

<a id="NetworkACL"></a>

## 3. Bước 3: Liên kết subnet với network ACL

**📘 Theo docs AWS**

Để áp dụng các quy tắc của network ACL cho một subnet cụ thể, bạn phải liên kết subnet với network ACL. Bạn có thể liên kết một network ACL với nhiều subnet. Tuy nhiên, một subnet chỉ có thể liên kết với một network ACL. Subnet nào không liên kết với một ACL cụ thể thì mặc định được liên kết với default network ACL.

**Liên kết subnet với network ACL**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Network ACLs**, rồi chọn network ACL.
1. Trong khung chi tiết, ở tab **Subnet Associations**, chọn **Edit**. Tích checkbox **Associate** của subnet cần liên kết với network ACL, rồi chọn **Save**.

---

<a id="nacls-using-firewall-manager"></a>

## 4. (Tùy chọn) Quản lý network ACL bằng Firewall Manager

**📘 Theo docs AWS**

AWS Firewall Manager đơn giản hóa các tác vụ quản trị và bảo trì network ACL trên nhiều tài khoản và subnet. Bạn có thể dùng Firewall Manager để giám sát các tài khoản và subnet trong tổ chức, và tự động áp dụng các cấu hình network ACL bạn đã định nghĩa. Firewall Manager đặc biệt hữu ích khi bạn muốn bảo vệ toàn tổ chức, hoặc thường xuyên thêm subnet mới mà bạn muốn tự động bảo vệ từ một tài khoản quản trị trung tâm.

Với Firewall Manager network ACL policy, chỉ dùng một tài khoản quản trị, bạn có thể cấu hình, giám sát và quản lý các tập quy tắc tối thiểu muốn có trong các network ACL dùng trên toàn tổ chức. Bạn chỉ định tài khoản và subnet nào trong tổ chức thuộc phạm vi của Firewall Manager policy. Firewall Manager báo cáo trạng thái tuân thủ của network ACL cho các subnet trong phạm vi, và bạn có thể cấu hình Firewall Manager để tự động khắc phục các network ACL không tuân thủ.

Để biết thêm thông tin, xem các tài nguyên sau trong *AWS Firewall Manager Developer Guide*:

- [AWS Firewall Manager prerequisites](https://docs.aws.amazon.com/waf/latest/developerguide/fms-prereq.html)
- [Setting up AWS Firewall Manager network ACL policies](https://docs.aws.amazon.com/waf/latest/developerguide/getting-started-fms-network-acl.html)
- [Using network ACL policies with Firewall Manager](https://docs.aws.amazon.com/waf/latest/developerguide/network-acl-policies.html)
