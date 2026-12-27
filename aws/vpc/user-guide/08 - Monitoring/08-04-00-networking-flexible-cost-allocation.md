# Networking Flexible Cost Allocation

> Nguồn: **Amazon VPC User Guide — Networking Flexible Cost Allocation**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flexible-cost-allocation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào việc phân bổ có hiệu lực](#1-khi-nào-việc-phân-bổ-có-hiệu-lực)
2. [Các Region có hỗ trợ](#2-các-region-có-hỗ-trợ)
3. [Giá](#3-giá)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Networking Flexible Cost Allocation (FCA) là một tính năng của Amazon Virtual Private Cloud (Amazon VPC). Với tính năng này, bạn có thể phân bổ phí truyền dữ liệu và xử lý dữ liệu của một tài nguyên mạng dùng chung cho các tài nguyên, subnet, VPC, tài khoản hoặc dải địa chỉ IP đã tạo ra mức sử dụng đó. Ví dụ, khi nhiều đội dùng chung một NAT gateway, hóa đơn chỉ hiện một khoản phí cho NAT gateway. Với FCA, AWS Cost and Usage Report còn cho thấy traffic của mỗi đội chiếm bao nhiêu trong khoản phí đó.

FCA thay đổi cách mức sử dụng được liệt kê chi tiết trong báo cáo. Nó không thay đổi hóa đơn của bạn, và không thay đổi cách traffic được định tuyến hay đo đếm.

Để bắt đầu, bạn tạo một policy chỉ định chi phí cần phân bổ và mức chi tiết cần báo cáo. Sau đó bạn liên kết policy với các tài nguyên muốn phân bổ chi phí. Sau khi bạn bật dữ liệu này trong [Cost and Usage Report](https://aws.amazon.com/aws-cost-management/aws-cost-and-usage-reporting/), mức sử dụng chi tiết xuất hiện trong báo cáo.

Các tài nguyên sau được hỗ trợ:

- **NAT gateway** – Phân bổ phí truyền dữ liệu và xử lý dữ liệu của NAT gateway.
- **Amazon EC2 instance** – Phân bổ dữ liệu truyền giữa một Amazon EC2 instance và một peer kết nối trực tiếp trong cùng VPC.
- **VPC peering connection** – Phân bổ dữ liệu truyền qua VPC peering connection trong cùng Region.

**Các chủ đề**

- [How it works](08-04-01-networking-flex-cost-allocation-basics.md)
- [Set up and manage](08-04-02-networking-flex-cost-allocation-work-with.md)
- [IAM permission examples](08-04-03-networking-flex-cost-allocation-iam-examples.md)
- [Allocate EC2 instance data transfer](08-04-04-networking-flex-cost-allocation-ec2.md)
- [Allocate NAT gateway costs](08-04-05-networking-flex-cost-allocation-natgw.md)
- [Allocate VPC peering data transfer](08-04-06-networking-flex-cost-allocation-pcx.md)
- [Manage within an AWS Organization](08-04-07-networking-flex-cost-allocation-orgs.md)
- [Limitations](08-04-08-networking-flex-cost-allocation-limitations.md)
- [Create resources with CloudFormation](08-04-09-networking-flex-cost-allocation-cfn.md)
- [Understand the Cost and Usage Reports output](08-04-10-networking-flex-cost-allocation-cur.md)
- [Troubleshoot](08-04-11-networking-flex-cost-allocation-troubleshoot.md)

Tài nguyên liên quan

- [Amazon VPC pricing](https://aws.amazon.com/vpc/pricing/)
- [NAT gateways](../07%20-%20Connect%20your%20VPC/07-03-01-00-vpc-nat-gateway.md)
- [VPC peering connections](https://docs.aws.amazon.com/vpc/latest/peering/what-is-vpc-peering.html)
- [AWS Cost and Usage Report](https://docs.aws.amazon.com/cur/latest/userguide/what-is-cur.html)

---

<a id="networking-flex-cost-allocation-effective-time"></a>

## 1. Khi nào việc phân bổ có hiệu lực

**📘 Theo docs AWS**

Việc phân bổ không bắt đầu ngay. Khi bạn tạo một association, nó có một thời điểm hiệu lực dự kiến (expected effective time). Đây là thời điểm sớm nhất association có thể có hiệu lực. Thời điểm hiệu lực dự kiến là thời điểm bạn tạo association cộng 60 phút, làm tròn lên giờ tiếp theo. Ví dụ, nếu bạn tạo association lúc 2:01 PM, thời điểm hiệu lực dự kiến là 4:00 PM. Association có hiệu lực sau thời điểm hiệu lực dự kiến. Nếu có độ trễ đáng kể khi xử lý thay đổi của bạn, association có thể có hiệu lực muộn hơn. FCA không áp dụng phân bổ hồi tố cho mức sử dụng trước đó.

---

<a id="networking-flex-cost-allocation-availability"></a>

## 2. Các Region có hỗ trợ

**📘 Theo docs AWS**

FCA có sẵn mà không tính thêm phí ở mọi AWS Region thương mại, trừ Middle East (Bahrain) và Middle East (UAE). Nó cũng có ở các Region Trung Quốc. Nó không có ở các AWS GovCloud (US) Region.

---

<a id="networking-flex-cost-allocation-pricing"></a>

## 3. Giá

**📘 Theo docs AWS**

FCA không tính thêm phí. Bạn tiếp tục trả các khoản phí tiêu chuẩn cho NAT gateway, truyền dữ liệu và các tài nguyên khác. Để biết thêm về giá, xem [Amazon VPC pricing](https://aws.amazon.com/vpc/pricing/).
