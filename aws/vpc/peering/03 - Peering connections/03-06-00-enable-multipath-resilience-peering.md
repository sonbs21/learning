# Enable multipath resilience for a VPC peering connection

> Nguồn: **Amazon VPC Peering Guide — Enable multipath resilience for a VPC peering connection**
> <https://docs.aws.amazon.com/vpc/latest/peering/enable-multipath-resilience-peering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trạng thái của multipath resilience](#1-các-trạng-thái-của-multipath-resilience)
2. [Tạo cross-Region VPC peering connection có multipath resilience](#2-tạo-cross-region-vpc-peering-connection-có-multipath-resilience)
3. [Xem trạng thái multipath resilience của VPC peering connection](#3-xem-trạng-thái-multipath-resilience-của-vpc-peering-connection)
4. [Chấp nhận cross-account peering request có multipath resilience](#4-chấp-nhận-cross-account-peering-request-có-multipath-resilience)
5. [Bật hoặc tắt multipath resilience trên VPC peering connection hiện có](#5-bật-hoặc-tắt-multipath-resilience-trên-vpc-peering-connection-hiện-có)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Multipath resilience cho Amazon VPC peering connection nhân bản packet qua nhiều đường trên mạng toàn cầu của AWS và loại bỏ các bản trùng ở Region đích, nhờ đó ứng dụng nhận mỗi packet đúng một lần. Bạn bật multipath resilience ở cả hai phía của một cross-Region peering connection.

Multipath resilience có các đặc điểm sau:

- **Chỉ cross-Region.** Multipath resilience chỉ có khi requester VPC và accepter VPC ở các AWS Region khác nhau. Khi ra mắt, các Region được hỗ trợ là US East (N. Virginia), US East (Ohio), US West (N. California), US West (Oregon) và Europe (Ireland).
- **Cần cả hai bên đồng ý.** Cả requester và accepter phải bật multipath resilience ở phía kết nối của mình thì việc nhân bản packet mới hoạt động.
- **Đảo ngược được.** Mỗi bên có thể tắt multipath resilience ở phía mình bất cứ lúc nào.

---

<a id="multipath-resilience-states"></a>

## 1. Các trạng thái của multipath resilience

**📘 Theo docs AWS**

Bảng sau mô tả các trạng thái của multipath resilience trên một VPC peering connection.

| Trạng thái | Mô tả |
| --- | --- |
| Enabled | Cả hai phía đã bật multipath resilience. Việc nhân bản packet hoạt động theo cả hai chiều. |
| Pending enablement | Multipath resilience đã được yêu cầu lúc tạo nhưng còn ít nhất một phía chưa bật. |
| Disabled | Multipath resilience chưa được bật, và việc nhân bản packet không hoạt động. |

---

<a id="create-peering-with-multipath-resilience"></a>

## 2. Tạo cross-Region VPC peering connection có multipath resilience

**📘 Theo docs AWS**

Bật multipath resilience khi bạn tạo một cross-Region VPC peering connection. Trường **Multipath resilience** chỉ xuất hiện sau khi bạn chọn **Another Region** cho accepter.

**Để tạo cross-Region VPC peering connection có multipath resilience bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**, rồi chọn **Create peering connection**.
1. Dưới **Peering connection settings**, ở **Name** nhập một tên tùy chọn, và ở **VPC ID (Requester)** chọn VPC trong tài khoản của bạn làm phía khởi tạo peering.
1. Dưới **Select another VPC to peer with**, làm như sau:
   1. Với **Account**, chọn **My account** hoặc **Another account**. Nếu chọn **Another account**, nhập **Account ID** 12 chữ số của accepter.
   1. Với **Region**, chọn **Another Region**, rồi chọn Region của accepter. Multipath resilience chỉ có cho kết nối cross-Region.
   1. Ở **VPC ID (Accepter)**, chọn hoặc nhập accepter VPC.
1. Dưới **Multipath resilience**, chọn **Enable multipath resilience**. Chọn link **Info** để mở help panel.
1. (Tùy chọn) Mở rộng **Tags** và thêm tag vào kết nối.
1. Chọn **Create peering connection**.

Điều xảy ra tiếp theo phụ thuộc vào việc VPC peer có nằm trong tài khoản của bạn hay không:

- **Cùng tài khoản:** Kết nối chuyển sang **Provisioning**, và multipath resilience hiển thị **Enabled** ngay lập tức vì bạn sở hữu cả hai phía của kết nối.
- **Khác tài khoản:** Kết nối chuyển sang **Pending acceptance**, và multipath resilience chưa hoạt động cho tới khi accepter chấp nhận và bật nó. Để biết thêm thông tin, xem [Chấp nhận cross-account peering request có multipath resilience](#accept-peering-multipath-resilience).

---

<a id="view-multipath-resilience-peering"></a>

## 3. Xem trạng thái multipath resilience của VPC peering connection

**📘 Theo docs AWS**

**Để xem trạng thái multipath resilience của peering connection bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**.
1. Chọn ID của peering connection để mở trang chi tiết của nó.
1. Xem các banner cảnh báo ở đầu trang chi tiết để biết trạng thái hiện tại.
1. Chọn tab **Multipath resilience**.
1. Khung **Multipath resilience** hiển thị trạng thái chung và, với kết nối khác tài khoản, trạng thái theo từng phía của **Requester** và **Accepter**. Chọn link **Info** để mở help panel.

Để giám sát lưu lượng được nhân bản của kết nối, dùng các CloudWatch metric của multipath resilience. Để biết thêm thông tin, xem [Multipath resilience metrics and dimensions](03-06-01-multipath-resilience-metrics-peering.md).

---

<a id="accept-peering-multipath-resilience"></a>

## 4. Chấp nhận cross-account peering request có multipath resilience

**📘 Theo docs AWS**

Nếu requester đã tạo kết nối với multipath resilience được bật, hàng **Multipath resilience** trong hộp thoại chấp nhận phản ánh lựa chọn mà requester đã gửi. Bạn không bật/tắt nó từ hộp thoại chấp nhận.

**Để chấp nhận cross-account peering request bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/) bằng credential của tài khoản accepter.
1. Trong navigation pane, chọn **Peering connections**.
1. Bạn có thể chấp nhận request từ trang danh sách hoặc trang chi tiết:
   1. Ở trang danh sách **Peering connections**, chọn peering connection, rồi chọn **Accept peering request** từ menu **Actions**.
   1. Hoặc mở trang chi tiết của peering connection, rồi chọn **Accept peering request** từ cảnh báo ở đầu trang hoặc từ menu **Actions**.
1. Trong hộp thoại **Accept VPC peering connection request**, xem lại các chi tiết. Hàng **Multipath resilience** hiển thị **Enabled** hoặc **Disabled** theo những gì requester đã gửi.
1. Chọn **Accept peering request**.

Sau khi kết nối được chấp nhận và cả hai phía đã bật multipath resilience, việc nhân bản packet hoạt động theo cả hai chiều. Nếu accepter chưa bật ở phía mình, xem [Bật hoặc tắt multipath resilience trên VPC peering connection hiện có](#modify-multipath-resilience-peering).

**💡 Giải thích thêm**

- Với kết nối khác tài khoản, **chấp nhận request chưa đủ để bật tính năng này**: accepter còn phải tự bật ở phía mình theo mục 5.

---

<a id="modify-multipath-resilience-peering"></a>

## 5. Bật hoặc tắt multipath resilience trên VPC peering connection hiện có

**📘 Theo docs AWS**

Mỗi phía tự quản lý việc bật của mình. Multipath resilience chỉ hoạt động khi cả hai phía đều bật.

**Để thay đổi thiết lập multipath resilience ở phía bạn bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Peering connections**, rồi chọn ID của peering connection.
1. Chọn **Manage multipath resilience** từ tab **Multipath resilience** hoặc từ menu **Actions**.
1. Chọn hoặc bỏ chọn **Enable multipath resilience**. Với kết nối khác tài khoản, panel hiển thị thiết lập hiện tại của bên peer; cả hai phía phải được bật thì việc nhân bản mới hoạt động.
1. Chọn **Save changes**. Một thông báo xác nhận xuất hiện, và trang chi tiết mở lại với tab **Multipath resilience** được chọn.
