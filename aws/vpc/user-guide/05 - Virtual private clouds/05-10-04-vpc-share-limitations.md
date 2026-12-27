# Responsibilities and permissions for owners and participants

> Nguồn: **Amazon VPC User Guide — Responsibilities and permissions for owners and participants**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-share-limitations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tài nguyên của owner](#1-tài-nguyên-của-owner)
2. [Tài nguyên của participant](#2-tài-nguyên-của-participant)
3. [Tài nguyên VPC](#3-tài-nguyên-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này nêu chi tiết trách nhiệm và quyền của bên sở hữu shared subnet (owner) và bên sử dụng shared subnet (participant).

---

<a id="vpc-owner-permissions"></a>

## 1. Tài nguyên của owner

**📘 Theo docs AWS**

Owner chịu trách nhiệm về các tài nguyên VPC mình sở hữu. VPC owner chịu trách nhiệm tạo, quản lý và xóa các tài nguyên gắn với một shared VPC. Các tài nguyên này gồm subnet, route table, network ACL, peering connection, gateway endpoint, interface endpoint, Route 53 Resolver endpoint, internet gateway, NAT gateway, virtual private gateway và transit gateway attachment.

---

<a id="vpc-participant-permissions"></a>

## 2. Tài nguyên của participant

**📘 Theo docs AWS**

Participant chịu trách nhiệm về các tài nguyên VPC mình sở hữu. Participant có thể tạo một tập hợp giới hạn các tài nguyên VPC trong shared VPC. Ví dụ, participant có thể tạo network interface và security group, và bật VPC flow log cho các network interface mình sở hữu. Các tài nguyên VPC do participant tạo tính vào quota VPC của tài khoản participant, không phải của tài khoản owner. Để biết thêm thông tin, xem [VPC subnet sharing](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-share-limits).

---

<a id="vpc-resource-permissions"></a>

## 3. Tài nguyên VPC

**📘 Theo docs AWS**

Các trách nhiệm và quyền sau áp dụng cho tài nguyên VPC khi làm việc với shared VPC subnet:

**Flow log**

- Participant có thể tạo, xóa và mô tả flow log cho các network interface mình sở hữu trong shared VPC subnet.
- Participant không thể tạo, xóa hay mô tả flow log cho các network interface mình không sở hữu trong shared VPC subnet.
- Participant không thể tạo, xóa hay mô tả flow log cho một shared VPC subnet.
- VPC owner có thể tạo, xóa và mô tả flow log cho các network interface mình không sở hữu trong shared VPC subnet.
- VPC owner có thể tạo, xóa và mô tả flow log cho một shared VPC subnet.
- VPC owner không thể mô tả hay xóa flow log do participant tạo.

**Internet gateway và egress-only internet gateway**

- Participant không thể tạo, gắn hay xóa internet gateway và egress-only internet gateway trong shared VPC subnet. Participant có thể mô tả internet gateway trong shared VPC subnet. Participant không thể mô tả egress-only internet gateway trong shared VPC subnet.

**NAT gateway**

- Participant không thể tạo, xóa hay mô tả NAT gateway trong shared VPC subnet.

**Network access control list (NACL)**

- Participant không thể tạo, xóa hay thay thế NACL trong shared VPC subnet. Participant có thể mô tả các NACL do VPC owner tạo trong shared VPC subnet.

**Network interface**

- Participant có thể tạo network interface trong shared VPC subnet. Participant không thể làm việc theo bất kỳ cách nào khác với network interface do VPC owner tạo trong shared VPC subnet, chẳng hạn gắn, tháo hoặc sửa các network interface đó. Participant có thể sửa hoặc xóa các network interface trong shared VPC do mình tạo. Ví dụ, participant có thể liên kết hoặc hủy liên kết địa chỉ IP với các network interface mình đã tạo.
- VPC owner có thể mô tả các network interface thuộc sở hữu của participant trong shared VPC subnet. VPC owner không thể làm việc với chúng theo bất kỳ cách nào khác, chẳng hạn gắn, tháo hoặc sửa các network interface thuộc sở hữu của participant trong shared VPC subnet.

**Route table**

- Participant không thể làm việc với route table (ví dụ tạo, xóa hoặc liên kết route table) trong shared VPC subnet. Participant có thể mô tả route table trong shared VPC subnet.

**Security group**

- Participant có thể làm việc với (tạo, xóa, mô tả, sửa, hoặc tạo quy tắc ingress và egress cho) các security group mình sở hữu trong shared VPC subnet. Participant có thể làm việc với security group do VPC owner tạo nếu [VPC owner chia sẻ security group đó với participant](../09%20-%20Security/09-05-08-security-group-sharing.md).
- Participant có thể tạo quy tắc trong các security group mình sở hữu, tham chiếu tới security group của participant khác hoặc của VPC owner theo dạng: account-number/security-group-id
- Participant không thể khởi chạy instance bằng default security group của VPC vì nó thuộc về owner.
- Participant không thể khởi chạy instance bằng các nondefault security group thuộc sở hữu của VPC owner hoặc participant khác, trừ khi security group đó được [chia sẻ với họ](../09%20-%20Security/09-05-08-security-group-sharing.md).
- VPC owner có thể mô tả các security group do participant tạo trong shared VPC subnet. VPC owner không thể làm việc với chúng theo bất kỳ cách nào khác. Ví dụ, VPC owner không thể khởi chạy instance bằng security group do participant tạo.

**Subnet**

- Participant không thể sửa shared subnet hay các thuộc tính liên quan. Chỉ VPC owner mới có thể. Participant có thể mô tả subnet trong shared VPC subnet.
- VPC owner chỉ có thể chia sẻ subnet với các tài khoản hoặc organizational unit khác thuộc cùng tổ chức trong AWS Organizations. VPC owner không thể chia sẻ các subnet nằm trong default VPC.

**Transit gateway**

- Chỉ VPC owner mới có thể gắn transit gateway vào một shared VPC subnet. Participant thì không.

**VPC**

- Participant không thể sửa VPC hay các thuộc tính liên quan. Chỉ VPC owner mới có thể. Participant có thể mô tả VPC, các thuộc tính của chúng và các DHCP option set.
- Tag của VPC và tag của các tài nguyên trong shared VPC không được chia sẻ với participant.
- Participant có thể liên kết security group của mình với một shared VPC. Việc này cho phép participant dùng security group đó với các Elastic network interface mình sở hữu trong shared VPC.

**💡 Giải thích thêm**

- "Mô tả" (describe) là **chỉ xem**. Nhìn chung: owner quản toàn bộ khung mạng; participant chỉ quản network interface, security group và flow log **của chính mình**.
