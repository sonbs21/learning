# AWS PrivateLink quotas

> Nguồn: **AWS PrivateLink Guide — AWS PrivateLink quotas**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-limits-endpoints.html>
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

Tài khoản AWS của bạn có các quota mặc định, trước đây gọi là limit, cho từng dịch vụ AWS. Trừ khi có ghi chú khác, mỗi quota là riêng cho từng Region. Bạn có thể yêu cầu tăng một số quota, còn các quota khác không tăng được. Nếu bạn yêu cầu tăng một quota áp dụng theo tài nguyên, AWS tăng quota đó cho mọi tài nguyên trong Region.

Để yêu cầu tăng quota, xem [Requesting a quota increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*.

**Request throttling**

Các API action của AWS PrivateLink là một phần của Amazon EC2 API. Amazon EC2 throttle các API request của nó ở mức tài khoản AWS. Để biết thêm thông tin, xem [Request throttling](https://docs.aws.amazon.com/ec2/latest/devguide/ec2-api-throttling.html) trong *Amazon EC2 Developer Guide*. Ngoài ra, API request cũng bị throttle ở mức organization để giúp đảm bảo hiệu năng của AWS PrivateLink. Nếu bạn dùng AWS Organizations và nhận mã lỗi `RequestLimitExceeded` trong khi vẫn nằm trong giới hạn API ở mức tài khoản, xem [How to identify AWS accounts that make a large number of API calls](https://repost.aws/knowledge-center/vpc-identify-accounts-api-calls-aws-organizations). Nếu cần trợ giúp, liên hệ account team của bạn hoặc mở một technical support case với dịch vụ **VPC** và danh mục **VPC Endpoints**. Hãy nhớ đính kèm hình ảnh của mã lỗi `RequestLimitExceeded`.

**Quota của VPC endpoint**

Tài khoản AWS của bạn có các quota sau liên quan tới VPC endpoint.

| Tên | Mặc định | Điều chỉnh được | Ghi chú |
| --- | --- | --- | --- |
| Interface and Gateway Load Balancer endpoints per VPC | 50 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-29B6F2EB) | Đây là quota gộp cho interface endpoint và Gateway Load Balancer endpoint |
| Gateway VPC endpoints per Region | 20 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-1B52E74A) | Bạn có thể tạo tới 255 gateway endpoint cho mỗi VPC |
| Resource VPC endpoints per VPC | 200 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-CA6CC422) |  |
| Service network VPC endpoints per VPC | 50 | [Có](https://console.aws.amazon.com/servicequotas/home/services/vpc/quotas/L-3B4E38D2) |  |
| Characters per VPC endpoint policy | 20.480 | Không | Kích thước tối đa của một VPC endpoint policy, tính cả khoảng trắng |

Các lưu ý sau áp dụng cho lưu lượng đi qua VPC endpoint:

- Mặc định, mỗi VPC endpoint có thể hỗ trợ băng thông tới 10 Gbps cho mỗi Availability Zone, và tự động scale tới 100 Gbps. Băng thông tối đa của một VPC endpoint, khi phân phối tải trên mọi Availability Zone, là số Availability Zone nhân với 100 Gbps. Nếu ứng dụng của bạn cần throughput cao hơn, liên hệ AWS support.
- Với VPC endpoint loại Resource (resource endpoint), VPC endpoint loại Service Network (service-network endpoint) và service network VPC association, có sẵn băng thông 500 Gbps cho mỗi Availability Zone cho các VPC Lattice resource ở hầu hết Region và Availability Zone. Để yêu cầu băng thông cao hơn, liên hệ Solutions Architect (SA) hoặc Technical Account Manager (TAM) của bạn.
- Khi bạn dùng service-network endpoint hoặc service network VPC association để truy cập các VPC Lattice service, các quota theo từng dịch vụ được áp dụng. Bạn có thể yêu cầu tăng quota cho từng VPC Lattice service. Để biết thêm thông tin, xem [Quotas for Amazon VPC Lattice](https://docs.aws.amazon.com/vpc-lattice/latest/ug/quotas.html) trong *Amazon VPC Lattice User Guide*.
- Maximum transmission unit (MTU) của một kết nối mạng là kích thước, tính bằng byte, của packet lớn nhất được phép đi qua một VPC endpoint. MTU càng lớn, càng truyền được nhiều dữ liệu trong một packet. VPC endpoint hỗ trợ MTU 8500 byte. Các packet lớn hơn 8500 byte khi tới VPC endpoint sẽ bị drop.
- Path MTU Discovery (PMTUD) không được hỗ trợ. VPC endpoint không sinh ra ICMP message sau: `Destination Unreachable: Fragmentation needed and Don't Fragment was Set` (Type 3, Code 4).
- VPC endpoint áp dụng Maximum Segment Size (MSS) clamping cho mọi packet. Để biết thêm thông tin, xem [RFC879](https://datatracker.ietf.org/doc/html/rfc879).

**💡 Giải thích thêm**

- Hai ý về MTU đi cùng nhau: packet quá 8500 byte bị drop, và endpoint **không báo lại** cho bên gửi (không có PMTUD). Vì vậy lỗi này có thể xảy ra âm thầm.
