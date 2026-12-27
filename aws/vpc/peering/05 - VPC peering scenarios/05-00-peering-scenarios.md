# VPC peering connection networking scenarios

> Nguồn: **Amazon VPC Peering Guide — VPC peering connection networking scenarios**
> <https://docs.aws.amazon.com/vpc/latest/peering/peering-scenarios.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Peer hai hoặc nhiều VPC để cung cấp toàn quyền truy cập tài nguyên](#1-peer-hai-hoặc-nhiều-vpc-để-cung-cấp-toàn-quyền-truy-cập-tài-nguyên)
2. [Peer với một VPC để truy cập tài nguyên tập trung](#2-peer-với-một-vpc-để-truy-cập-tài-nguyên-tập-trung)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Có nhiều lý do khiến bạn cần thiết lập một VPC peering connection giữa các VPC của mình, hoặc giữa một VPC bạn sở hữu và một VPC trong tài khoản AWS khác. Các kịch bản sau có thể giúp bạn xác định cấu hình nào phù hợp nhất với yêu cầu mạng của mình.

---

<a id="peering-scenarios-full"></a>

## 1. Peer hai hoặc nhiều VPC để cung cấp toàn quyền truy cập tài nguyên

**📘 Theo docs AWS**

Trong kịch bản này, bạn có hai hoặc nhiều VPC muốn peer với nhau để chia sẻ toàn bộ tài nguyên giữa mọi VPC. Dưới đây là một số ví dụ:

- Công ty bạn có một VPC cho phòng tài chính và một VPC khác cho phòng kế toán. Phòng tài chính cần truy cập mọi tài nguyên của phòng kế toán, và phòng kế toán cần truy cập mọi tài nguyên của phòng tài chính.
- Công ty bạn có nhiều phòng IT, mỗi phòng có VPC riêng. Một số VPC nằm trong cùng tài khoản AWS, một số khác nằm trong tài khoản AWS khác. Bạn muốn peer tất cả các VPC với nhau để các phòng IT có toàn quyền truy cập tài nguyên của nhau.

Để biết thêm về cách thiết lập cấu hình VPC peering connection và route table cho kịch bản này, xem các tài liệu sau:

- [Two VPCs peered together](../04%20-%20Common%20VPC%20peering%20configurations/04-01-peering-configurations-full-access.md#two-vpcs-full-access)
- [Three VPCs peered together](../04%20-%20Common%20VPC%20peering%20configurations/04-01-peering-configurations-full-access.md#three-vpcs-full-access)
- [Multiple VPCs peered together](../04%20-%20Common%20VPC%20peering%20configurations/04-01-peering-configurations-full-access.md#many-vpcs-full-access)

Để biết thêm về cách tạo và làm việc với VPC peering connection trong Amazon VPC console, xem [VPC peering connections](../03%20-%20Peering%20connections/03-00-working-with-vpc-peering.md).

---

<a id="peering-scenarios-partial"></a>

## 2. Peer với một VPC để truy cập tài nguyên tập trung

**📘 Theo docs AWS**

Trong kịch bản này, bạn có một VPC trung tâm chứa các tài nguyên bạn muốn chia sẻ với các VPC khác. VPC trung tâm có thể cần truy cập toàn bộ hoặc một phần các VPC peer, và tương tự, các VPC peer có thể cần truy cập toàn bộ hoặc một phần VPC trung tâm. Dưới đây là một số ví dụ:

- Phòng IT của công ty bạn có một VPC để chia sẻ file. Bạn muốn peer các VPC khác với VPC trung tâm đó, nhưng không muốn các VPC khác gửi lưu lượng cho nhau.
- Công ty bạn có một VPC muốn chia sẻ với khách hàng. Mỗi khách hàng có thể tạo một VPC peering connection với VPC của bạn, nhưng khách hàng không thể định tuyến lưu lượng tới các VPC khác đang peer với VPC của bạn, và cũng không biết về route của các khách hàng khác.
- Bạn có một VPC trung tâm dùng cho các dịch vụ Active Directory. Các instance cụ thể trong các VPC peer gửi request tới các Active Directory server và cần toàn quyền truy cập VPC trung tâm. VPC trung tâm không cần toàn quyền truy cập các VPC peer; nó chỉ cần định tuyến lưu lượng phản hồi tới các instance cụ thể đó.

Để biết thêm về cách tạo và làm việc với VPC peering connection trong Amazon VPC console, xem [VPC peering connections](../03%20-%20Peering%20connections/03-00-working-with-vpc-peering.md).
