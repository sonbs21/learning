# VPC BPA basics

> Nguồn: **Amazon VPC User Guide — VPC BPA basics**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-vpc-bpa-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các Region có hỗ trợ](#1-các-region-có-hỗ-trợ)
2. [Ảnh hưởng tới dịch vụ AWS và mức hỗ trợ](#2-ảnh-hưởng-tới-dịch-vụ-aws-và-mức-hỗ-trợ)
3. [Giới hạn của VPC BPA](#3-giới-hạn-của-vpc-bpa)
4. [Kiểm soát quyền truy cập VPC BPA bằng IAM policy](#4-kiểm-soát-quyền-truy-cập-vpc-bpa-bằng-iam-policy)
5. [Bật mode bidirectional của VPC BPA cho tài khoản](#5-bật-mode-bidirectional-của-vpc-bpa-cho-tài-khoản)
6. [Đổi mode VPC BPA sang ingress-only](#6-đổi-mode-vpc-bpa-sang-ingress-only)
7. [Tạo và xóa exclusion](#7-tạo-và-xóa-exclusion)
8. [Bật VPC BPA ở cấp tổ chức](#8-bật-vpc-bpa-ở-cấp-tổ-chức)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này nêu các chi tiết quan trọng về VPC BPA, gồm các dịch vụ hỗ trợ nó và cách làm việc với nó.

---

<a id="security-vpc-bpa-reg-avail"></a>

## 1. Các Region có hỗ trợ

**📘 Theo docs AWS**

VPC BPA có ở mọi [AWS Region](https://aws.amazon.com/about-aws/global-infrastructure/regions_az/) thương mại, gồm cả GovCloud và các Region Trung Quốc.

Trong hướng dẫn này, bạn cũng sẽ thấy thông tin về dùng Network Access Analyzer và Reachability Analyzer với VPC BPA. Lưu ý rằng Network Access Analyzer và Reachability Analyzer không có ở mọi Region thương mại. Để biết các Region có Network Access Analyzer và Reachability Analyzer, xem [Limitations](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/how-network-access-analyzer-works.html#analyzer-limitations) trong *Network Access Analyzer Guide* và [Considerations](https://docs.aws.amazon.com/vpc/latest/reachability/how-reachability-analyzer-works.html#considerations) trong *Reachability Analyzer Guide*.

---

<a id="security-vpc-bpa-service-support"></a>

## 2. Ảnh hưởng tới dịch vụ AWS và mức hỗ trợ

**📘 Theo docs AWS**

Các tài nguyên và dịch vụ sau hỗ trợ VPC BPA, và traffic tới các dịch vụ và tài nguyên này chịu ảnh hưởng của VPC BPA:

- **Internet gateway**: Mọi inbound và outbound traffic bị chặn.
- **Egress-only internet gateway**: Mọi outbound traffic bị chặn. Egress-only internet gateway không cho phép inbound traffic.
- **Gateway Load Balancer (GWLB)**: Mọi inbound và outbound traffic bị chặn, trừ khi subnet chứa GWLB endpoint được loại trừ.
- **NAT gateway**: Mọi inbound và outbound traffic bị chặn. NAT gateway cần internet gateway để kết nối internet.
- **Internet-facing Network Load Balancer**: Mọi inbound và outbound traffic bị chặn. Internet-facing Network Load Balancer cần internet gateway để kết nối internet.
- **Internet-facing Application Load Balancer**: Mọi inbound và outbound traffic bị chặn. Internet-facing Application Load Balancer cần internet gateway để kết nối internet.
- **Amazon CloudFront VPC Origins**: Mọi inbound và outbound traffic bị chặn.
- **Direct Connect**: Mọi inbound và outbound traffic dùng public virtual interface (địa chỉ public IPv4 hoặc global unicast IPv6) bị chặn. Traffic này dùng internet gateway (hoặc egress-only internet gateway) để kết nối.
- **AWS Global Accelerator**: Inbound traffic tới VPC bị chặn, bất kể target có truy cập được từ internet theo cách khác hay không.
- **AWS Network Firewall**: Mọi inbound và outbound traffic bị chặn, trừ khi subnet chứa firewall endpoint được loại trừ.
- **AWS Wavelength carrier gateway**: Mọi inbound và outbound traffic bị chặn.

Traffic liên quan tới kết nối private, chẳng hạn traffic của các dịch vụ và tài nguyên sau, không bị VPC BPA chặn hay ảnh hưởng:

- AWS Client VPN
- AWS CloudWAN
- AWS Outposts local gateway
- AWS Site-to-Site VPN
- Transit gateway
- AWS Verified Access

> **Quan trọng**
>
> Nếu bạn định tuyến traffic vào và ra qua một appliance (chẳng hạn công cụ bảo mật hoặc giám sát của bên thứ ba) chạy trên một EC2 instance trong một subnet bằng VPC Ingress Routing, bạn phải loại trừ workload subnet khỏi VPC Block Public Access. Workload subnet là subnet chứa các instance có traffic được định tuyến qua appliance. Subnet chứa appliance không cần được loại trừ.

Traffic được gửi private từ các tài nguyên trong VPC tới các dịch vụ khác chạy trong VPC, chẳng hạn Route 53 Resolver, được cho phép kể cả khi bật VPC BPA, vì nó không đi qua internet gateway trong VPC. Các dịch vụ này có thể gửi request tới tài nguyên ngoài VPC thay bạn, ví dụ để phân giải một DNS query, và có thể làm lộ thông tin về hoạt động của các tài nguyên trong VPC nếu không được giảm thiểu bằng các biện pháp kiểm soát bảo mật khác.

Nếu có một internet-facing load balancer và bạn chỉ tạo VPC BPA exclusion cho một trong các subnet của nó, load balancer vẫn có thể nhận public traffic ở subnet được loại trừ và định tuyến private tới các target ở những subnet không được loại trừ. Để đảm bảo VPC BPA chặn hoàn toàn truy cập public tới các target, đảm bảo không subnet nào của load balancer được loại trừ.

---

<a id="security-vpc-bpa-limits"></a>

## 3. Giới hạn của VPC BPA

**📘 Theo docs AWS**

Mode ingress-only của VPC BPA không được hỗ trợ ở các Local Zone (LZ) không cho phép NAT gateway và egress-only internet gateway.

---

<a id="security-vpc-bpa-iam-example"></a>

## 4. Kiểm soát quyền truy cập VPC BPA bằng IAM policy

**📘 Theo docs AWS**

Để xem ví dụ về các IAM policy cho phép/từ chối truy cập tính năng VPC BPA, xem [Block public access to VPCs and subnets](09-03-02-vpc-policy-examples.md#vpc-bpa-example-iam).

---

<a id="security-vpc-bpa-enable-bidir"></a>

## 5. Bật mode bidirectional của VPC BPA cho tài khoản

**📘 Theo docs AWS**

Mode bidirectional của VPC BPA chặn mọi traffic tới và từ các internet gateway và egress-only internet gateway trong Region này (trừ các VPC và subnet được loại trừ). Để biết thêm về exclusion, xem [Tạo và xóa exclusion](#security-vpc-bpa-exclusions).

> **Quan trọng**
>
> AWS đặc biệt khuyến nghị bạn xem kỹ các workload cần truy cập Internet trước khi bật VPC BPA trong tài khoản production.

> **Lưu ý**
>
> Để bật VPC BPA trên các VPC và subnet trong tài khoản, bạn phải sở hữu các VPC và subnet đó.
> Nếu bạn đang chia sẻ VPC subnet với tài khoản khác, mode VPC BPA do chủ sở hữu subnet áp đặt cũng áp dụng cho traffic của participant, nhưng participant không kiểm soát được các thiết lập VPC BPA ảnh hưởng tới subnet được chia sẻ.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Chọn **Edit public access settings**.
1. Chọn **Turn on block public access** và **Bidirectional**, rồi chọn **Save changes**.
1. Chờ **Status** đổi thành **On**. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.

Mode Bidirectional của VPC BPA giờ đã được bật.

**AWS CLI**

1. Bật VPC BPA:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-options --internet-gateway-block-mode block-bidirectional
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Xem trạng thái của VPC BPA:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-options
   ```

---

<a id="security-vpc-bpa-ingress-only"></a>

## 6. Đổi mode VPC BPA sang ingress-only

**📘 Theo docs AWS**

Mode ingress-only của VPC BPA chặn mọi internet traffic tới các VPC trong Region này (trừ các VPC hoặc subnet được loại trừ). Chỉ traffic tới và từ NAT gateway và egress-only internet gateway được cho phép, vì các gateway này chỉ cho phép thiết lập kết nối outbound.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Chọn **Edit public access settings**.
1. Đổi chiều thành **Ingress-only**.
1. Lưu các thay đổi và chờ trạng thái được cập nhật. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.

**AWS CLI**

1. Sửa chiều chặn của VPC BPA:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-options --internet-gateway-block-mode block-ingress
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Xem trạng thái của VPC BPA:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-options
   ```

---

<a id="security-vpc-bpa-exclusions"></a>

## 7. Tạo và xóa exclusion

**📘 Theo docs AWS**

VPC BPA exclusion là một mode có thể áp dụng cho một VPC hoặc subnet, miễn cho nó khỏi mode VPC BPA của tài khoản, và cho phép truy cập bidirectional hoặc egress-only. Bạn có thể tạo VPC BPA exclusion cho VPC và subnet kể cả khi VPC BPA chưa được bật trên tài khoản, để đảm bảo traffic của các exclusion không bị gián đoạn khi VPC BPA được bật. Exclusion của một VPC tự động áp dụng cho mọi subnet trong VPC.

Bạn có thể tạo tối đa 50 exclusion. Để biết cách yêu cầu tăng giới hạn, xem *VPC BPA exclusions per account* trong [Amazon VPC quotas](../13%20-%20Quotas/13-00-amazon-vpc-limits.md).

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Ở tab **Block public access**, trong **Exclusions**, làm một trong các việc sau:
   - Để xóa exclusion, chọn exclusion rồi chọn **Actions** > **Delete exclusions**.
   - Để tạo exclusion, chọn **Create exclusions** và tiếp tục các bước sau.
1. Chọn chiều chặn:
   - **Bidirectional**: Cho phép mọi internet traffic tới và từ các VPC và subnet được loại trừ.
   - **Egress-only**: Cho phép outbound internet traffic từ các VPC và subnet được loại trừ. Chặn inbound internet traffic tới các VPC và subnet được loại trừ. Thiết lập này áp dụng khi VPC BPA được đặt là **Bidirectional**.
1. Chọn một VPC hoặc subnet.
1. Chọn **Create exclusions**.
1. Chờ **Exclusion status** đổi thành **Active**. Bạn có thể phải làm mới bảng exclusion để thấy thay đổi.

Exclusion đã được tạo.

**AWS CLI**

1. Sửa chiều cho phép của exclusion:

   ```
   aws ec2 --region us-east-2 create-vpc-block-public-access-exclusion --subnet-id subnet-id --internet-gateway-exclusion-mode allow-bidirectional
   ```

1. Có thể mất thời gian để trạng thái exclusion được cập nhật. Để xem trạng thái của exclusion:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-exclusions --exclusion-ids exclusion-id
   ```

---

<a id="security-vpc-bpa-exclusions-orgs"></a>

## 8. Bật VPC BPA ở cấp tổ chức

**📘 Theo docs AWS**

Nếu dùng AWS Organizations để quản lý các tài khoản trong tổ chức, bạn có thể dùng [AWS Organizations declarative policy](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_declarative.html) để bắt buộc VPC BPA trên các tài khoản trong tổ chức. Để biết thêm về declarative policy của VPC BPA, xem [Supported declarative policies](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_declarative_syntax.html#declarative-policy-vpc-block-public-access) trong *AWS Organizations User Guide*.

> **Lưu ý**
>
> Bạn có thể dùng declarative policy của VPC BPA để cấu hình có cho phép exclusion hay không, nhưng không thể tạo exclusion bằng policy này. Để tạo exclusion, bạn vẫn phải tạo chúng trong tài khoản sở hữu VPC. Để biết thêm về tạo VPC BPA exclusion, xem [Tạo và xóa exclusion](#security-vpc-bpa-exclusions).
> Nếu declarative policy của VPC BPA được bật, trong thiết lập **Block public access**, bạn sẽ thấy **Managed by Declarative Policy** và không thể sửa thiết lập VPC BPA ở cấp tài khoản.
