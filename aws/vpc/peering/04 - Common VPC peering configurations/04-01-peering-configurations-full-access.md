# VPC peering configurations with routes to an entire VPC

> Nguồn: **Amazon VPC Peering Guide — VPC peering configurations with routes to an entire VPC**
> <https://docs.aws.amazon.com/vpc/latest/peering/peering-configurations-full-access.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hai VPC peer với nhau](#1-hai-vpc-peer-với-nhau)
2. [Một VPC peer với hai VPC](#2-một-vpc-peer-với-hai-vpc)
3. [Ba VPC peer với nhau](#3-ba-vpc-peer-với-nhau)
4. [Nhiều VPC peer với nhau](#4-nhiều-vpc-peer-với-nhau)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình VPC peering connection để route table của bạn truy cập được toàn bộ CIDR block của VPC peer. Để biết thêm về các kịch bản mà bạn có thể cần một cấu hình VPC peering connection cụ thể, xem [VPC peering connection networking scenarios](../05%20-%20VPC%20peering%20scenarios/05-00-peering-scenarios.md). Để biết thêm về cách tạo và làm việc với VPC peering connection, xem [VPC peering connections](../03%20-%20Peering%20connections/03-00-working-with-vpc-peering.md).

Để biết thêm về cách cập nhật route table, xem [Update your route tables for a VPC peering connection](../03%20-%20Peering%20connections/03-03-vpc-peering-routing.md).

**💡 Giải thích thêm**

Quy tắc chung cho mọi bảng trong trang này. Với mỗi VPC:

1. Mỗi CIDR của **chính nó** → `Local`.
1. Mỗi CIDR của **từng VPC mà nó peer** → ID của peering connection nối tới VPC đó.

---

<a id="two-vpcs-full-access"></a>

## 1. Hai VPC peer với nhau

**📘 Theo docs AWS**

Trong cấu hình này, có một peering connection giữa VPC A và VPC B (`pcx-11112222`). Các VPC nằm trong cùng tài khoản AWS và CIDR block của chúng không chồng lấn.

![Hai VPC peer với nhau.](https://docs.aws.amazon.com/vpc/latest/peering/images/two-vpcs-peered.png)

Bạn có thể dùng cấu hình này khi có hai VPC cần truy cập tài nguyên của nhau. Ví dụ, bạn thiết lập VPC A cho hồ sơ kế toán và VPC B cho hồ sơ tài chính, và mỗi VPC phải truy cập được tài nguyên của VPC kia mà không bị hạn chế.

**Một VPC CIDR**

Cập nhật route table của mỗi VPC bằng một route gửi lưu lượng dành cho CIDR block của VPC peer tới VPC peering connection.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-11112222 |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-11112222 |

**Nhiều IPv4 VPC CIDR**

Nếu VPC A và VPC B có nhiều IPv4 CIDR block liên kết, bạn có thể cập nhật route table của mỗi VPC bằng các route cho một số hoặc tất cả IPv4 CIDR block của VPC peer.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR 1* | Local |
|  | *VPC A CIDR 2* | Local |
|  | *VPC B CIDR 1* | pcx-11112222 |
|  | *VPC B CIDR 2* | pcx-11112222 |
| **VPC B** | *VPC B CIDR 1* | Local |
|  | *VPC B CIDR 2* | Local |
|  | *VPC A CIDR 1* | pcx-11112222 |
|  | *VPC A CIDR 2* | pcx-11112222 |

**IPv4 và IPv6 VPC CIDR**

Nếu VPC A và VPC B có IPv6 CIDR block liên kết, bạn có thể cập nhật route table của mỗi VPC bằng các route cho cả IPv4 và IPv6 CIDR block của VPC peer.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A IPv4 CIDR* | Local |
|  | *VPC A IPv6 CIDR* | Local |
|  | *VPC B IPv4 CIDR* | pcx-11112222 |
|  | *VPC B IPv6 CIDR* | pcx-11112222 |
| **VPC B** | *VPC B IPv4 CIDR* | Local |
|  | *VPC B IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-11112222 |
|  | *VPC A IPv6 CIDR* | pcx-11112222 |

---

<a id="one-to-two-vpcs-full-access"></a>

## 2. Một VPC peer với hai VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A), một peering connection giữa VPC A và VPC B (`pcx-12121212`), và một peering connection giữa VPC A và VPC C (`pcx-23232323`). Cả ba VPC nằm trong cùng tài khoản AWS và CIDR block của chúng không chồng lấn.

![Một VPC peer với hai VPC.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-vpc-peered-to-two.png)

VPC B và VPC C không thể gửi lưu lượng trực tiếp cho nhau qua VPC A, vì VPC peering không hỗ trợ quan hệ peering bắc cầu. Bạn có thể tạo một VPC peering connection giữa VPC B và VPC C, như trong [Ba VPC peer với nhau](#three-vpcs-full-access). Để biết thêm về các kịch bản peering không được hỗ trợ, xem [VPC peering limitations](../02%20-%20How%20peering%20connections%20work/02-00-vpc-peering-basics.md#vpc-peering-limitations).

Bạn có thể dùng cấu hình này khi có các tài nguyên trên một VPC trung tâm, chẳng hạn một kho dịch vụ, mà các VPC khác cần truy cập. Các VPC khác không cần truy cập tài nguyên của nhau; chúng chỉ cần truy cập tài nguyên trong VPC trung tâm.

Cập nhật route table của mỗi VPC như sau để triển khai cấu hình này với một CIDR block cho mỗi VPC.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-12121212 |
|  | *VPC C CIDR* | pcx-23232323 |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-12121212 |
| **VPC C** | *VPC C CIDR* | Local |
|  | *VPC A CIDR* | pcx-23232323 |

Bạn có thể mở rộng cấu hình này cho nhiều VPC hơn. Ví dụ, VPC A peer với các VPC từ B tới G bằng cả IPv4 và IPv6 CIDR, nhưng các VPC khác không peer với nhau. Trong sơ đồ này, các đường nối biểu diễn VPC peering connection.

![Một VPC peer với nhiều VPC.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-to-many-vpcs.png)

Cập nhật route table như sau.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A IPv4 CIDR* | Local |
|  | *VPC A IPv6 CIDR* | Local |
|  | *VPC B IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC B IPv6 CIDR* | pcx-aaaabbbb |
|  | *VPC C IPv4 CIDR* | pcx-aaaacccc |
|  | *VPC C IPv6 CIDR* | pcx-aaaacccc |
|  | *VPC D IPv4 CIDR* | pcx-aaaadddd |
|  | *VPC D IPv6 CIDR* | pcx-aaaadddd |
|  | *VPC E IPv4 CIDR* | pcx-aaaaeeee |
|  | *VPC E IPv6 CIDR* | pcx-aaaaeeee |
|  | *VPC F IPv4 CIDR* | pcx-aaaaffff |
|  | *VPC F IPv6 CIDR* | pcx-aaaaffff |
|  | *VPC G IPv4 CIDR* | pcx-aaaagggg |
|  | *VPC G IPv6 CIDR* | pcx-aaaagggg |
| **VPC B** | *VPC B IPv4 CIDR* | Local |
|  | *VPC B IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC A IPv6 CIDR* | pcx-aaaabbbb |
| **VPC C** | *VPC C IPv4 CIDR* | Local |
|  | *VPC C IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaacccc |
|  | *VPC A IPv6 CIDR* | pcx-aaaacccc |
| **VPC D** | *VPC D IPv4 CIDR* | Local |
|  | *VPC D IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaadddd |
|  | *VPC A IPv6 CIDR* | pcx-aaaadddd |
| **VPC E** | *VPC E IPv4 CIDR* | Local |
|  | *VPC E IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaaeeee |
|  | *VPC A IPv6 CIDR* | pcx-aaaaeeee |
| **VPC F** | *VPC F IPv4 CIDR* | Local |
|  | *VPC F IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaaffff |
|  | *VPC A IPv6 CIDR* | pcx-aaaaffff |
| **VPC G** | *VPC G IPv4 CIDR* | Local |
|  | *VPC G IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaagggg |
|  | *VPC A IPv6 CIDR* | pcx-aaaagggg |

---

<a id="three-vpcs-full-access"></a>

## 3. Ba VPC peer với nhau

**📘 Theo docs AWS**

Trong cấu hình này, có ba VPC trong cùng tài khoản AWS với CIDR block không chồng lấn. Các VPC được peer theo dạng full mesh như sau:

- VPC A peer với VPC B qua VPC peering connection `pcx-aaaabbbb`
- VPC A peer với VPC C qua VPC peering connection `pcx-aaaacccc`
- VPC B peer với VPC C qua VPC peering connection `pcx-bbbbcccc`

![Ba VPC peer với nhau.](https://docs.aws.amazon.com/vpc/latest/peering/images/three-vpcs-peered.png)

Bạn có thể dùng cấu hình này khi có các VPC cần chia sẻ tài nguyên với nhau mà không bị hạn chế. Ví dụ, làm một hệ thống chia sẻ file.

Cập nhật route table của mỗi VPC như sau để triển khai cấu hình này.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-aaaacccc |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-bbbbcccc |
| **VPC C** | *VPC C CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaacccc |
|  | *VPC B CIDR* | pcx-bbbbcccc |

Nếu VPC A và VPC B có cả IPv4 và IPv6 CIDR block, nhưng VPC C không có IPv6 CIDR block, cập nhật các route table như sau. Các tài nguyên trong VPC A và VPC B có thể giao tiếp bằng IPv6 qua VPC peering connection. Tuy nhiên, VPC C không thể giao tiếp với VPC A hoặc VPC B bằng IPv6.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A IPv4 CIDR* | Local |
|  | *VPC A IPv6 CIDR* | Local |
|  | *VPC B IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC B IPv6 CIDR* | pcx-aaaabbbb |
|  | *VPC C IPv4 CIDR* | pcx-aaaacccc |
| **VPC B** | *VPC B IPv4 CIDR* | Local |
|  | *VPC B IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC A IPv6 CIDR* | pcx-aaaabbbb |
|  | *VPC C IPv4 CIDR* | pcx-bbbbcccc |
| **VPC C** | *VPC C IPv4 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaacccc |
|  | *VPC B IPv4 CIDR* | pcx-bbbbcccc |

**💡 Giải thích thêm**

- **Full mesh**: mỗi cặp VPC đều có một peering connection riêng.

---

<a id="many-vpcs-full-access"></a>

## 4. Nhiều VPC peer với nhau

**📘 Theo docs AWS**

Trong cấu hình này, có bảy VPC được peer theo dạng full mesh. Các VPC nằm trong cùng tài khoản AWS và CIDR block của chúng không chồng lấn.

| VPC | VPC | VPC peering connection |
| --- | --- | --- |
| A | B | pcx-aaaabbbb |
| A | C | pcx-aaaacccc |
| A | D | pcx-aaaadddd |
| A | E | pcx-aaaaeeee |
| A | F | pcx-aaaaffff |
| A | G | pcx-aaaagggg |
| B | C | pcx-bbbbcccc |
| B | D | pcx-bbbbdddd |
| B | E | pcx-bbbbeeee |
| B | F | pcx-bbbbffff |
| B | G | pcx-bbbbgggg |
| C | D | pcx-ccccdddd |
| C | E | pcx-cccceeee |
| C | F | pcx-ccccffff |
| C | G | pcx-ccccgggg |
| D | E | pcx-ddddeeee |
| D | F | pcx-ddddffff |
| D | G | pcx-ddddgggg |
| E | F | pcx-eeeeffff |
| E | G | pcx-eeeegggg |
| F | G | pcx-ffffgggg |

Bạn có thể dùng cấu hình này khi có nhiều VPC phải truy cập được tài nguyên của nhau mà không bị hạn chế. Ví dụ, làm một mạng chia sẻ file. Trong sơ đồ này, các đường nối biểu diễn VPC peering connection.

![Bảy VPC trong cấu hình full mesh.](https://docs.aws.amazon.com/vpc/latest/peering/images/full-mesh.png)

Cập nhật route table của mỗi VPC như sau để triển khai cấu hình này.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-aaaacccc |
|  | *VPC D CIDR* | pcx-aaaadddd |
|  | *VPC E CIDR* | pcx-aaaaeeee |
|  | *VPC F CIDR* | pcx-aaaaffff |
|  | *VPC G CIDR* | pcx-aaaagggg |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-bbbbcccc |
|  | *VPC D CIDR* | pcx-bbbbdddd |
|  | *VPC E CIDR* | pcx-bbbbeeee |
|  | *VPC F CIDR* | pcx-bbbbffff |
|  | *VPC G CIDR* | pcx-bbbbgggg |
| **VPC C** | *VPC C CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaacccc |
|  | *VPC B CIDR* | pcx-bbbbcccc |
|  | *VPC D CIDR* | pcx-ccccdddd |
|  | *VPC E CIDR* | pcx-cccceeee |
|  | *VPC F CIDR* | pcx-ccccffff |
|  | *VPC G CIDR* | pcx-ccccgggg |
| **VPC D** | *VPC D CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaadddd |
|  | *VPC B CIDR* | pcx-bbbbdddd |
|  | *VPC C CIDR* | pcx-ccccdddd |
|  | *VPC E CIDR* | pcx-ddddeeee |
|  | *VPC F CIDR* | pcx-ddddffff |
|  | *VPC G CIDR* | pcx-ddddgggg |
| **VPC E** | *VPC E CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaaeeee |
|  | *VPC B CIDR* | pcx-bbbbeeee |
|  | *VPC C CIDR* | pcx-cccceeee |
|  | *VPC D CIDR* | pcx-ddddeeee |
|  | *VPC F CIDR* | pcx-eeeeffff |
|  | *VPC G CIDR* | pcx-eeeegggg |
| **VPC F** | *VPC F CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaaffff |
|  | *VPC B CIDR* | pcx-bbbbffff |
|  | *VPC C CIDR* | pcx-ccccffff |
|  | *VPC D CIDR* | pcx-ddddffff |
|  | *VPC E CIDR* | pcx-eeeeffff |
|  | *VPC G CIDR* | pcx-ffffgggg |
| **VPC G** | *VPC G CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaagggg |
|  | *VPC B CIDR* | pcx-bbbbgggg |
|  | *VPC C CIDR* | pcx-ccccgggg |
|  | *VPC D CIDR* | pcx-ddddgggg |
|  | *VPC E CIDR* | pcx-eeeegggg |
|  | *VPC F CIDR* | pcx-ffffgggg |

Nếu mọi VPC đều có IPv6 CIDR block liên kết, cập nhật các route table như sau.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A IPv4 CIDR* | Local |
|  | *VPC A IPv6 CIDR* | Local |
|  | *VPC B IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC B IPv6 CIDR* | pcx-aaaabbbb |
|  | *VPC C IPv4 CIDR* | pcx-aaaacccc |
|  | *VPC C IPv6 CIDR* | pcx-aaaacccc |
|  | *VPC D IPv4 CIDR* | pcx-aaaadddd |
|  | *VPC D IPv6 CIDR* | pcx-aaaadddd |
|  | *VPC E IPv4 CIDR* | pcx-aaaaeeee |
|  | *VPC E IPv6 CIDR* | pcx-aaaaeeee |
|  | *VPC F IPv4 CIDR* | pcx-aaaaffff |
|  | *VPC F IPv6 CIDR* | pcx-aaaaffff |
|  | *VPC G IPv4 CIDR* | pcx-aaaagggg |
|  | *VPC G IPv6 CIDR* | pcx-aaaagggg |
| **VPC B** | *VPC B IPv4 CIDR* | Local |
|  | *VPC B IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaabbbb |
|  | *VPC A IPv6 CIDR* | pcx-aaaabbbb |
|  | *VPC C IPv4 CIDR* | pcx-bbbbcccc |
|  | *VPC C IPv6 CIDR* | pcx-bbbbcccc |
|  | *VPC D IPv4 CIDR* | pcx-bbbbdddd |
|  | *VPC D IPv6 CIDR* | pcx-bbbbdddd |
|  | *VPC E IPv4 CIDR* | pcx-bbbbeeee |
|  | *VPC E IPv6 CIDR* | pcx-bbbbeeee |
|  | *VPC F IPv4 CIDR* | pcx-bbbbffff |
|  | *VPC F IPv6 CIDR* | pcx-bbbbffff |
|  | *VPC G IPv4 CIDR* | pcx-bbbbgggg |
|  | *VPC G IPv6 CIDR* | pcx-bbbbgggg |
| **VPC C** | *VPC C IPv4 CIDR* | Local |
|  | *VPC C IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaacccc |
|  | *VPC A IPv6 CIDR* | pcx-aaaacccc |
|  | *VPC B IPv4 CIDR* | pcx-bbbbcccc |
|  | *VPC B IPv6 CIDR* | pcx-bbbbcccc |
|  | *VPC D IPv4 CIDR* | pcx-ccccdddd |
|  | *VPC D IPv6 CIDR* | pcx-ccccdddd |
|  | *VPC E IPv4 CIDR* | pcx-cccceeee |
|  | *VPC E IPv6 CIDR* | pcx-cccceeee |
|  | *VPC F IPv4 CIDR* | pcx-ccccffff |
|  | *VPC F IPv6 CIDR* | pcx-ccccffff |
|  | *VPC G IPv4 CIDR* | pcx-ccccgggg |
|  | *VPC G IPv6 CIDR* | pcx-ccccgggg |
| **VPC D** | *VPC D IPv4 CIDR* | Local |
|  | *VPC D IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaadddd |
|  | *VPC A IPv6 CIDR* | pcx-aaaadddd |
|  | *VPC B IPv4 CIDR* | pcx-bbbbdddd |
|  | *VPC B IPv6 CIDR* | pcx-bbbbdddd |
|  | *VPC C IPv4 CIDR* | pcx-ccccdddd |
|  | *VPC C IPv6 CIDR* | pcx-ccccdddd |
|  | *VPC E IPv4 CIDR* | pcx-ddddeeee |
|  | *VPC E IPv6 CIDR* | pcx-ddddeeee |
|  | *VPC F IPv4 CIDR* | pcx-ddddffff |
|  | *VPC F IPv6 CIDR* | pcx-ddddffff |
|  | *VPC G IPv4 CIDR* | pcx-ddddgggg |
|  | *VPC G IPv6 CIDR* | pcx-ddddgggg |
| **VPC E** | *VPC E IPv4 CIDR* | Local |
|  | *VPC E IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaaeeee |
|  | *VPC A IPv6 CIDR* | pcx-aaaaeeee |
|  | *VPC B IPv4 CIDR* | pcx-bbbbeeee |
|  | *VPC B IPv6 CIDR* | pcx-bbbbeeee |
|  | *VPC C IPv4 CIDR* | pcx-cccceeee |
|  | *VPC C IPv6 CIDR* | pcx-cccceeee |
|  | *VPC D IPv4 CIDR* | pcx-ddddeeee |
|  | *VPC D IPv6 CIDR* | pcx-ddddeeee |
|  | *VPC F IPv4 CIDR* | pcx-eeeeffff |
|  | *VPC F IPv6 CIDR* | pcx-eeeeffff |
|  | *VPC G IPv4 CIDR* | pcx-eeeegggg |
|  | *VPC G IPv6 CIDR* | pcx-eeeegggg |
| **VPC F** | *VPC F IPv4 CIDR* | Local |
|  | *VPC F IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaaffff |
|  | *VPC A IPv6 CIDR* | pcx-aaaaffff |
|  | *VPC B IPv4 CIDR* | pcx-bbbbffff |
|  | *VPC B IPv6 CIDR* | pcx-bbbbffff |
|  | *VPC C IPv4 CIDR* | pcx-ccccffff |
|  | *VPC C IPv6 CIDR* | pcx-ccccffff |
|  | *VPC D IPv4 CIDR* | pcx-ddddffff |
|  | *VPC D IPv6 CIDR* | pcx-ddddffff |
|  | *VPC E IPv4 CIDR* | pcx-eeeeffff |
|  | *VPC E IPv6 CIDR* | pcx-eeeeffff |
|  | *VPC G IPv4 CIDR* | pcx-ffffgggg |
|  | *VPC G IPv6 CIDR* | pcx-ffffgggg |
| **VPC G** | *VPC G IPv4 CIDR* | Local |
|  | *VPC G IPv6 CIDR* | Local |
|  | *VPC A IPv4 CIDR* | pcx-aaaagggg |
|  | *VPC A IPv6 CIDR* | pcx-aaaagggg |
|  | *VPC B IPv4 CIDR* | pcx-bbbbgggg |
|  | *VPC B IPv6 CIDR* | pcx-bbbbgggg |
|  | *VPC C IPv4 CIDR* | pcx-ccccgggg |
|  | *VPC C IPv6 CIDR* | pcx-ccccgggg |
|  | *VPC D IPv4 CIDR* | pcx-ddddgggg |
|  | *VPC D IPv6 CIDR* | pcx-ddddgggg |
|  | *VPC E IPv4 CIDR* | pcx-eeeegggg |
|  | *VPC E IPv6 CIDR* | pcx-eeeegggg |
|  | *VPC F IPv4 CIDR* | pcx-ffffgggg |
|  | *VPC F IPv6 CIDR* | pcx-ffffgggg |

**💡 Giải thích thêm**

- 7 VPC cần tới **21** peering connection (đúng 21 dòng ở bảng đầu mục). Mỗi VPC cần 6 route tới các VPC kia, hoặc 12 route nếu dùng cả IPv4 và IPv6.
