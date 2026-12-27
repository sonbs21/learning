# Optimize AWS infrastructure management with prefix lists

> Nguồn: **Amazon VPC User Guide — Optimize AWS infrastructure management with prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/managed-prefix-lists-referencing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [VPC security group](#1-vpc-security-group)
2. [Route table của subnet](#2-route-table-của-subnet)
3. [Route table của transit gateway](#3-route-table-của-transit-gateway)
4. [Rule group của AWS Network Firewall](#4-rule-group-của-aws-network-firewall)
5. [Kiểm soát truy cập mạng của Amazon Managed Grafana](#5-kiểm-soát-truy-cập-mạng-của-amazon-managed-grafana)
6. [Local gateway của AWS Outposts rack](#6-local-gateway-của-aws-outposts-rack)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tham chiếu prefix list trong các tài nguyên AWS sau.

---

<a id="prefix-list-vpc-security-group"></a>

## 1. VPC security group

**📘 Theo docs AWS**

Bạn có thể chỉ định prefix list làm source cho quy tắc inbound, hoặc làm destination cho quy tắc outbound. Để biết thêm thông tin, xem [Security groups](../09%20-%20Security/09-05-00-vpc-security-groups.md).

> **Quan trọng**
>
> Bạn không thể sửa một quy tắc đã có để nó dùng prefix list. Bạn phải tạo quy tắc mới để dùng prefix list.

**Tham chiếu prefix list trong quy tắc security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security Groups**.
1. Chọn security group cần cập nhật.
1. Chọn **Actions**, **Edit inbound rules** hoặc **Actions**, **Edit outbound rules**.
1. Chọn **Add rule**. Với **Type**, chọn loại traffic. Với **Source** (quy tắc inbound) hoặc **Destination** (quy tắc outbound), chọn **Custom**. Sau đó, ở ô tiếp theo, dưới mục **Prefix lists**, chọn ID của prefix list.
1. Chọn **Save rules**.

**Tham chiếu prefix list trong quy tắc security group bằng AWS CLI**

Dùng các lệnh [authorize-security-group-ingress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-ingress.html) và [authorize-security-group-egress](https://docs.aws.amazon.com/cli/latest/reference/ec2/authorize-security-group-egress.html). Với tham số `--ip-permissions`, chỉ định ID của prefix list bằng `PrefixListIds`.

---

<a id="prefix-list-subnet-route-table"></a>

## 2. Route table của subnet

**📘 Theo docs AWS**

Bạn có thể chỉ định prefix list làm destination cho một entry của route table. Bạn không thể tham chiếu prefix list trong gateway route table. Để biết thêm về route table, xem [Configure route tables](../06%20-%20Subnets/06-05-00-VPC_Route_Tables.md).

**Tham chiếu prefix list trong route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route Tables**, rồi chọn route table.
1. Chọn **Actions**, **Edit routes**.
1. Để thêm route, chọn **Add route**.
1. Với **Destination**, nhập ID của một prefix list.
1. Với **Target**, chọn một target.
1. Chọn **Save changes**.

**Tham chiếu prefix list trong route table bằng AWS CLI**

Dùng lệnh [create-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-route.html) (AWS CLI). Dùng tham số `--destination-prefix-list-id` để chỉ định ID của prefix list.

---

<a id="prefix-list-tgw-route-table"></a>

## 3. Route table của transit gateway

**📘 Theo docs AWS**

Bạn có thể chỉ định prefix list làm destination cho một route. Để biết thêm thông tin, xem [Prefix list references](https://docs.aws.amazon.com/vpc/latest/tgw/create-prefix-list-reference.html) trong *Amazon VPC Transit Gateways*.

---

<a id="prefix-list-nfw-rule-groups"></a>

## 4. Rule group của AWS Network Firewall

**📘 Theo docs AWS**

Rule group của AWS Network Firewall là một tập tiêu chí dùng lại được để kiểm tra và xử lý network traffic. Nếu bạn tạo các stateful rule group tương thích Suricata trong AWS Network Firewall, bạn có thể tham chiếu prefix list từ rule group. Để biết thêm thông tin, xem [Referencing Amazon VPC prefix lists](https://docs.aws.amazon.com/network-firewall/latest/developerguide/rule-groups-ip-set-references.html#rule-groups-referencing-prefix-lists) và [Creating a stateful rule group](https://docs.aws.amazon.com/network-firewall/latest/developerguide/rule-group-stateful-creating.html) trong *AWS Network Firewall Developer Guide*.

---

<a id="prefix-list-grafana"></a>

## 5. Kiểm soát truy cập mạng của Amazon Managed Grafana

**📘 Theo docs AWS**

Bạn có thể chỉ định một hoặc nhiều prefix list làm quy tắc inbound cho các request tới Amazon Managed Grafana workspace. Để biết thêm về kiểm soát truy cập mạng của Grafana workspace, gồm cả cách tham chiếu prefix list, xem [Managing network access](https://docs.aws.amazon.com/grafana/latest/userguide/AMG-configure-nac.html) trong *Amazon Managed Grafana User Guide*.

---

<a id="prefix-list-outpost-racks-lgw"></a>

## 6. Local gateway của AWS Outposts rack

**📘 Theo docs AWS**

Mỗi AWS Outposts rack có một local gateway cho phép bạn kết nối các tài nguyên trên Outpost với mạng on-premises. Bạn có thể nhóm các CIDR thường dùng vào một prefix list và tham chiếu danh sách này làm route target trong route table của local gateway. Để biết thêm thông tin, xem [Manage local gateway route table routes](https://docs.aws.amazon.com/outposts/latest/userguide/routing.html#manage-lgw-routes) trong *AWS Outposts User Guide for racks*.
