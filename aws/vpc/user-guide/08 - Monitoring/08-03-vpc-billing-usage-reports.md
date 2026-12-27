# Understand codes for Amazon VPC in billing and usage reports

> Nguồn: **Amazon VPC User Guide — Understand codes for Amazon VPC in billing and usage reports**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-billing-usage-reports.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quản lý địa chỉ IP](#1-quản-lý-địa-chỉ-ip)
2. [VPC endpoint](#2-vpc-endpoint)
3. [Transit gateway](#3-transit-gateway)
4. [Phân tích mạng](#4-phân-tích-mạng)
5. [Traffic mirroring](#5-traffic-mirroring)
6. [VPC Lattice](#6-vpc-lattice)
7. [Tài nguyên xuyên tài khoản/Region](#7-tài-nguyên-xuyên-tài-khoảnregion)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn dùng Amazon VPC, AWS đưa các mã liên quan vào billing report và usage report của bạn. Xem các mã này giúp bạn hiểu chi phí và mô hình sử dụng của Amazon VPC. Theo dõi và quản lý chi phí là việc thiết yếu để tối ưu chi phí.

Các bảng sau mô tả các mã của Amazon VPC xuất hiện trong billing report và usage report. Để xem danh sách mã Region dùng trong các báo cáo này, xem [AWS Region billing codes](https://docs.aws.amazon.com/global-infrastructure/latest/regions/aws-region-billing-codes.html).

**Tài nguyên liên quan**

- [Amazon VPC pricing](https://aws.amazon.com/vpc/pricing/)
- [AWS PrivateLink pricing](https://aws.amazon.com/privatelink/pricing/)
- [AWS Transit Gateway pricing](https://aws.amazon.com/transit-gateway/pricing/)
- [Amazon VPC Lattice pricing](https://aws.amazon.com/vpc/lattice/pricing/)

---

<a id="ip-billing-usage-reports"></a>

## 1. Quản lý địa chỉ IP

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-PublicIPv4:InUseAddress | Thời gian các địa chỉ public IPv4 được một tài nguyên sử dụng. | Giờ | Theo giây |
| *region*-PublicIPv4:IdleAddress | Thời gian các địa chỉ public IPv4 không được tài nguyên nào sử dụng. | Giờ | Theo giây |
| *region*-PublicIPv4:ContiguousBlock | Việc sử dụng các địa chỉ public IPv4 trong một IPv4 block liên tục do Amazon cung cấp. | Giờ | Theo giờ |
| *region*-IPAddressManager-IP-Hours | Thời gian các địa chỉ IP được IPAM Advanced Tier quản lý. | Giờ | Theo giờ |

---

<a id="vpce-billing-usage-reports"></a>

## 2. VPC endpoint

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-VpcEndpoint-Hours | Thời gian các interface VPC endpoint được cấp phát. | Giờ | Theo giờ |
| *region*-VpcEndpoint-Bytes | Dữ liệu do interface VPC endpoint xử lý. | GB | Theo giờ |
| *region*-VpcEndpoint-GWLBE-Hours | Thời gian các Gateway Load Balancer endpoint được cấp phát. | Giờ | Theo giờ |
| *region*-VpcEndpoint-GWLBE-Bytes | Dữ liệu do Gateway Load Balancer endpoint xử lý. | GB | Theo giờ |

---

<a id="tgw-billing-usage-reports"></a>

## 3. Transit gateway

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-TransitGateway-Hours | Việc sử dụng transit gateway attachment. | Giờ | Theo giờ |
| *region*-TransitGateway-Bytes | Dữ liệu do transit gateway xử lý. | GB | Theo giờ |
| *region*-TGW-Multicast-Consumer-Bytes | Dữ liệu do các multicast receiver instance xử lý. | GB | Theo giờ |

---

<a id="analysis-billing-usage-reports"></a>

## 4. Phân tích mạng

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-Analysis-Runs | Số network path được Reachability Analyzer phân tích. | Số lượng | Theo lần phân tích |
| *region*-NetworkInterface-Assessment | Số network interface được Network Access Analyzer phân tích. | Số lượng | Theo lần đánh giá |

---

<a id="mirroring-billing-usage-reports"></a>

## 5. Traffic mirroring

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-ENI-Mirror | Thời gian một network interface được cấu hình cho traffic mirroring. | Giờ | Theo giờ |

---

<a id="lattice-billing-usage-reports"></a>

## 6. VPC Lattice

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-VPCLattice-Service-Hourly | Thời gian chạy của các VPC Lattice service. | Giờ | Theo giờ |
| *region*-VPCLattice-DataProcessing-Bytes | Dữ liệu do các VPC Lattice service xử lý. | GB | Theo giờ |
| *region*-VPCLattice-RequestCount-Free | Các HTTP request và kết nối TCP miễn phí. | Số lượng | Theo giờ |
| *region*-VpcLattice-Service-Network-Resource-Hours | Thời gian chạy của các VPC Lattice service network. | Giờ | Theo giờ |

---

<a id="cross-billing-usage-reports"></a>

## 7. Tài nguyên xuyên tài khoản/Region

**📘 Theo docs AWS**

| Mã | Mô tả | Đơn vị | Độ chi tiết |
| --- | --- | --- | --- |
| *region*-VpcResource-Provider-Bytes | Dữ liệu truyền từ các tài nguyên provider qua các tài khoản hoặc Region. | GB | Theo giờ |
| *region*-VpcResource-Consumer-Bytes | Dữ liệu do các tài nguyên consumer truyền qua các tài khoản hoặc Region. | GB | Theo giờ |
