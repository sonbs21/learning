# VPC peering configurations with specific routes

> Nguồn: **Amazon VPC Peering Guide — VPC peering configurations with specific routes**
> <https://docs.aws.amazon.com/vpc/latest/peering/peering-configurations-partial-access.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hai VPC truy cập các subnet cụ thể trong một VPC](#1-hai-vpc-truy-cập-các-subnet-cụ-thể-trong-một-vpc)
2. [Hai VPC truy cập các CIDR block cụ thể trong một VPC](#2-hai-vpc-truy-cập-các-cidr-block-cụ-thể-trong-một-vpc)
3. [Một VPC truy cập các subnet cụ thể trong hai VPC](#3-một-vpc-truy-cập-các-subnet-cụ-thể-trong-hai-vpc)
4. [Các instance trong một VPC truy cập các instance cụ thể trong hai VPC](#4-các-instance-trong-một-vpc-truy-cập-các-instance-cụ-thể-trong-hai-vpc)
5. [Một VPC truy cập hai VPC bằng longest prefix match](#5-một-vpc-truy-cập-hai-vpc-bằng-longest-prefix-match)
6. [Cấu hình nhiều VPC](#6-cấu-hình-nhiều-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình route table cho VPC peering connection để giới hạn việc truy cập ở một subnet CIDR block, một CIDR block cụ thể (nếu VPC có nhiều CIDR block), hoặc một tài nguyên cụ thể trong VPC peer. Trong các ví dụ này, một VPC trung tâm được peer với ít nhất hai VPC có CIDR block chồng lấn.

Để xem ví dụ về các kịch bản mà bạn có thể cần một cấu hình VPC peering connection cụ thể, xem [VPC peering connection networking scenarios](../05%20-%20VPC%20peering%20scenarios/05-00-peering-scenarios.md). Để biết thêm về cách làm việc với VPC peering connection, xem [VPC peering connections](../03%20-%20Peering%20connections/03-00-working-with-vpc-peering.md). Để biết thêm về cách cập nhật route table, xem [Update your route tables for a VPC peering connection](../03%20-%20Peering%20connections/03-03-vpc-peering-routing.md).

---

<a id="one-to-two-vpcs-simple-hub"></a>

## 1. Hai VPC truy cập các subnet cụ thể trong một VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm với hai subnet (VPC A), một peering connection giữa VPC A và VPC B (`pcx-aaaabbbb`), và một peering connection giữa VPC A và VPC C (`pcx-aaaacccc`). Mỗi VPC chỉ cần truy cập tài nguyên trong một trong các subnet của VPC A.

![Hai VPC peer với hai subnet trong một VPC.](https://docs.aws.amazon.com/vpc/latest/peering/images/two-vpcs-to-two-subnets-one-vpc.png)

Route table của subnet 1 dùng VPC peering connection `pcx-aaaabbbb` để truy cập toàn bộ CIDR block của VPC B. Route table của VPC B dùng `pcx-aaaabbbb` để truy cập CIDR block của subnet 1 trong VPC A. Route table của subnet 2 dùng VPC peering connection `pcx-aaaacccc` để truy cập toàn bộ CIDR block của VPC C. Route table của VPC C dùng `pcx-aaaacccc` để truy cập CIDR block của subnet 2 trong VPC A.

| Route table | Destination | Target |
| --- | --- | --- |
| **Subnet 1 (VPC A)** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-aaaabbbb |
| **Subnet 2 (VPC A)** | *VPC A CIDR* | Local |
|  | *VPC C CIDR* | pcx-aaaacccc |
| **VPC B** | *VPC B CIDR* | Local |
|  | *Subnet 1 CIDR* | pcx-aaaabbbb |
| **VPC C** | *VPC C CIDR* | Local |
|  | *Subnet 2 CIDR* | pcx-aaaacccc |

Bạn có thể mở rộng cấu hình này cho nhiều CIDR block. Giả sử VPC A và VPC B có cả IPv4 và IPv6 CIDR block, và subnet 1 có một IPv6 CIDR block liên kết. Bạn có thể cho phép VPC B giao tiếp với subnet 1 trong VPC A qua IPv6 bằng VPC peering connection.

Để làm vậy, thêm vào route table của VPC A một route có destination là IPv6 CIDR block của VPC B, và thêm vào route table của VPC B một route có destination là IPv6 CIDR của subnet 1 trong VPC A.

| Route table | Destination | Target | Ghi chú |
| --- | --- | --- | --- |
| **Subnet 1 trong VPC A** | *VPC A IPv4 CIDR* | Local |  |
|  | *VPC A IPv6 CIDR* | Local | Local route được tự động thêm cho giao tiếp IPv6 trong VPC. |
|  | *VPC B IPv4 CIDR* | pcx-aaaabbbb |  |
|  | *VPC B IPv6 CIDR* | pcx-aaaabbbb | Route tới IPv6 CIDR block của VPC B. |
| **Subnet 2 trong VPC A** | *VPC A IPv4 CIDR* | Local |  |
|  | *VPC A IPv6 CIDR* | Local | Local route được tự động thêm cho giao tiếp IPv6 trong VPC. |
|  | *VPC C IPv4 CIDR* | pcx-aaaacccc |  |
| **VPC B** | *VPC B IPv4 CIDR* | Local |  |
|  | *VPC B IPv6 CIDR* | Local | Local route được tự động thêm cho giao tiếp IPv6 trong VPC. |
|  | *Subnet 1 IPv4 CIDR* | pcx-aaaabbbb |  |
|  | *Subnet 1 IPv6 CIDR* | pcx-aaaabbbb | Route tới IPv6 CIDR block của VPC A. |
| **VPC C** | *VPC C IPv4 CIDR* | Local |  |
|  | *Subnet 2 IPv4 CIDR* | pcx-aaaacccc |  |

---

<a id="two-vpcs-peered-specific-cidr"></a>

## 2. Hai VPC truy cập các CIDR block cụ thể trong một VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A), một peering connection giữa VPC A và VPC B (`pcx-aaaabbbb`), và một peering connection giữa VPC A và VPC C (`pcx-aaaacccc`). VPC A có một CIDR block cho mỗi peering connection.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR 1* | Local |
|  | *VPC A CIDR 2* | Local |
|  | *VPC B CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-aaaacccc |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR 1* | pcx-aaaabbbb |
| **VPC C** | *VPC C CIDR* | Local |
|  | *VPC A CIDR 2* | pcx-aaaacccc |

---

<a id="one-to-two-vpcs-specific-subnets"></a>

## 3. Một VPC truy cập các subnet cụ thể trong hai VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A) với một subnet, một peering connection giữa VPC A và VPC B (`pcx-aaaabbbb`), và một peering connection giữa VPC A và VPC C (`pcx-aaaacccc`). VPC B và VPC C mỗi cái có hai subnet. Peering connection giữa VPC A và VPC B chỉ dùng một trong các subnet của VPC B. Peering connection giữa VPC A và VPC C chỉ dùng một trong các subnet của VPC C.

![Một VPC peer với hai subnet.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-to-two-vpcs-specific-subnets.png)

Dùng cấu hình này khi bạn có một VPC trung tâm chứa một tập tài nguyên duy nhất, chẳng hạn các dịch vụ Active Directory, mà các VPC khác cần truy cập. VPC trung tâm không cần toàn quyền truy cập các VPC mà nó peer.

Route table của VPC A dùng các peering connection để chỉ truy cập các subnet cụ thể trong các VPC được peer. Route table của subnet 1 dùng peering connection với VPC A để truy cập subnet trong VPC A. Route table của subnet 2 dùng peering connection với VPC A để truy cập subnet trong VPC A.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *Subnet 1 CIDR* | pcx-aaaabbbb |
|  | *Subnet 2 CIDR* | pcx-aaaacccc |
| **Subnet 1 (VPC B)** | *VPC B CIDR* | Local |
|  | *CIDR của subnet trong VPC A* | pcx-aaaabbbb |
| **Subnet 2 (VPC C)** | *VPC C CIDR* | Local |
|  | *CIDR của subnet trong VPC A* | pcx-aaaacccc |

<a id="peering-incorrect-response-routing"></a>

### 3.1. Định tuyến lưu lượng phản hồi

Nếu bạn có một VPC peer với nhiều VPC có CIDR block chồng lấn hoặc trùng nhau, đảm bảo route table được cấu hình để tránh gửi lưu lượng phản hồi từ VPC của bạn tới nhầm VPC. AWS không hỗ trợ unicast reverse path forwarding trong VPC peering connection, tức cơ chế kiểm tra IP nguồn của packet và định tuyến packet trả lời về lại nguồn.

Ví dụ, VPC A peer với VPC B và VPC C. VPC B và VPC C có CIDR block trùng nhau, và các subnet của chúng cũng có CIDR block trùng nhau. Route table của subnet 2 trong VPC B trỏ tới VPC peering connection `pcx-aaaabbbb` để truy cập subnet của VPC A. Route table của VPC A được cấu hình để gửi lưu lượng dành cho VPC CIDR đó tới peering connection `pcx-aaaaccccc`.

| Route table | Destination | Target |
| --- | --- | --- |
| **Subnet 2 (VPC B)** | *VPC B CIDR* | Local |
|  | *CIDR của subnet trong VPC A* | pcx-aaaabbbb |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC C CIDR* | pcx-aaaacccc |

Giả sử một instance ở subnet 2 trong VPC B gửi lưu lượng tới Active Directory server trong VPC A qua VPC peering connection `pcx-aaaabbbb`. VPC A gửi lưu lượng phản hồi tới Active Directory server. Tuy nhiên, route table của VPC A được cấu hình để gửi mọi lưu lượng trong dải VPC CIDR tới VPC peering connection `pcx-aaaacccc`. Nếu subnet 2 trong VPC C có một instance cùng địa chỉ IP với instance ở subnet 2 của VPC B, instance đó nhận lưu lượng phản hồi từ VPC A. Instance ở subnet 2 trong VPC B không nhận được phản hồi cho request nó gửi tới VPC A.

Để tránh điều này, bạn có thể thêm vào route table của VPC A một route cụ thể có destination là CIDR của subnet 2 trong VPC B và target là `pcx-aaaabbbb`. Route mới cụ thể hơn, nên lưu lượng dành cho CIDR của subnet 2 được định tuyến tới VPC peering connection `pcx-aaaabbbb`.

Ngoài ra, trong ví dụ sau, route table của VPC A có một route cho mỗi subnet của mỗi VPC peering connection. VPC A có thể giao tiếp với subnet 2 trong VPC B và với subnet 1 trong VPC C. Kịch bản này hữu ích nếu bạn cần thêm một VPC peering connection khác với một subnet khác nằm trong cùng dải địa chỉ với VPC B và VPC C; bạn chỉ cần thêm một route khác cho subnet cụ thể đó.

| Destination | Target |
| --- | --- |
| *VPC A CIDR* | Local |
| *Subnet 2 CIDR* | pcx-aaaabbbb |
| *Subnet 1 CIDR* | pcx-aaaacccc |

Hoặc, tùy use case của bạn, bạn có thể tạo một route tới một địa chỉ IP cụ thể trong VPC B để đảm bảo lưu lượng được định tuyến về đúng server (route table dùng longest prefix match để ưu tiên các route):

| Destination | Target |
| --- | --- |
| *VPC A CIDR* | Local |
| *Địa chỉ IP cụ thể trong subnet 2* | pcx-aaaabbbb |
| *VPC B CIDR* | pcx-aaaacccc |

**💡 Giải thích thêm**

- Gốc rễ của vấn đề: VPC A chỉ nhìn **địa chỉ đích** của packet trả lời để chọn đường, không nhớ request đã đến từ peering connection nào. Khi B và C trùng dải địa chỉ, một route rộng không phân biệt được hai bên.
- Trang gốc có hai chỗ có vẻ là lỗi đánh máy:
  - Trong đoạn văn ghi `pcx-aaaaccccc` (5 chữ c), còn trong bảng là `pcx-aaaacccc`.
  - Câu "VPC A gửi lưu lượng phản hồi **tới** Active Directory server": theo ngữ cảnh, server này ở trong VPC A và là bên **trả lời**, nên phản hồi phải đi **từ** server ra.

---

<a id="one-to-two-vpcs-instances"></a>

## 4. Các instance trong một VPC truy cập các instance cụ thể trong hai VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A) với một subnet, một peering connection giữa VPC A và VPC B (`pcx-aaaabbbb`), và một peering connection giữa VPC A và VPC C (`pcx-aaaacccc`). VPC A có một subnet với một instance cho mỗi peering connection. Bạn có thể dùng cấu hình này để giới hạn lưu lượng peering ở các instance cụ thể.

![Các instance trong một VPC được peer với các instance trong hai VPC.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-to-two-vpcs-instances.png)

Route table của mỗi VPC trỏ tới VPC peering connection tương ứng để truy cập một địa chỉ IP duy nhất (và do đó một instance cụ thể) trong VPC peer.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *Địa chỉ IP của instance 3* | pcx-aaaabbbb |
|  | *Địa chỉ IP của instance 4* | pcx-aaaacccc |
| **VPC B** | *VPC B CIDR* | Local |
|  | *Địa chỉ IP của instance 1* | pcx-aaaabbbb |
| **VPC C** | *VPC C CIDR* | Local |
|  | *Địa chỉ IP của instance 2* | pcx-aaaacccc |

---

<a id="one-to-two-vpcs-lpm"></a>

## 5. Một VPC truy cập hai VPC bằng longest prefix match

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A) với một subnet, một peering connection giữa VPC A và VPC B (`pcx-aaaabbbb`), và một peering connection giữa VPC A và VPC C (`pcx-aaaacccc`). VPC B và VPC C có CIDR block trùng nhau. Bạn dùng VPC peering connection `pcx-aaaabbbb` để định tuyến lưu lượng giữa VPC A và một instance cụ thể trong VPC B. Mọi lưu lượng khác dành cho dải địa chỉ CIDR mà VPC B và VPC C cùng dùng được định tuyến tới VPC C qua `pcx-aaaacccc`.

![Peering dùng longest prefix match.](https://docs.aws.amazon.com/vpc/latest/peering/images/one-to-two-vpcs-longest-prefix.png)

Route table của VPC dùng longest prefix match để chọn route cụ thể nhất qua VPC peering connection mong muốn. Mọi lưu lượng khác được định tuyến qua route khớp tiếp theo, trong trường hợp này là qua VPC peering connection `pcx-aaaacccc`.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR block* | Local |
|  | *Địa chỉ IP của instance X* | pcx-aaaabbbb |
|  | *VPC C CIDR block* | pcx-aaaacccc |
| **VPC B** | *VPC B CIDR block* | Local |
|  | *VPC A CIDR block* | pcx-aaaabbbb |
| **VPC C** | *VPC C CIDR block* | Local |
|  | *VPC A CIDR block* | pcx-aaaacccc |

> **Quan trọng**
>
> Nếu một instance khác instance X trong VPC B gửi lưu lượng tới VPC A, lưu lượng phản hồi có thể bị định tuyến tới VPC C thay vì VPC B. Để biết thêm thông tin, xem [Định tuyến lưu lượng phản hồi](#peering-incorrect-response-routing).

**💡 Giải thích thêm**

- **Longest prefix match**: khi nhiều route cùng khớp, route có dải **hẹp nhất** (cụ thể nhất) thắng. Địa chỉ của riêng instance X hẹp hơn CIDR của cả VPC C, nên lưu lượng tới X đi qua `pcx-aaaabbbb`.

---

<a id="multiple-configurations"></a>

## 6. Cấu hình nhiều VPC

**📘 Theo docs AWS**

Trong cấu hình này, có một VPC trung tâm (VPC A) được peer với nhiều VPC theo dạng spoke. Bạn cũng có ba VPC (VPC X, Y và Z) được peer theo dạng full mesh.

VPC D cũng có một VPC peering connection với VPC X (`pcx-ddddxxxx`). VPC A và VPC X có CIDR block chồng lấn. Điều này nghĩa là lưu lượng peering giữa VPC A và VPC D bị giới hạn ở một subnet cụ thể (subnet 1) trong VPC D. Mục đích là để đảm bảo rằng nếu VPC D nhận request từ VPC A hoặc VPC X, nó gửi lưu lượng phản hồi tới đúng VPC. AWS không hỗ trợ unicast reverse path forwarding trong VPC peering connection, tức cơ chế kiểm tra IP nguồn của packet và định tuyến packet trả lời về lại nguồn. Để biết thêm thông tin, xem [Định tuyến lưu lượng phản hồi](#peering-incorrect-response-routing).

Tương tự, VPC D và VPC Z có CIDR block chồng lấn. Lưu lượng peering giữa VPC D và VPC X bị giới hạn ở subnet 2 trong VPC D, và lưu lượng peering giữa VPC X và VPC Z bị giới hạn ở subnet 1 trong VPC Z. Mục đích là để đảm bảo rằng nếu VPC X nhận lưu lượng peering từ VPC D hoặc VPC Z, nó gửi lưu lượng phản hồi về đúng VPC.

![Nhiều cấu hình peering.](https://docs.aws.amazon.com/vpc/latest/peering/images/multiple-configurations.png)

Route table của các VPC B, C, E, F và G trỏ tới các peering connection tương ứng để truy cập toàn bộ CIDR block của VPC A. Route table của VPC A trỏ tới các peering connection tương ứng của các VPC B, C, E, F và G để truy cập toàn bộ CIDR block của chúng. Với peering connection `pcx-aaaadddd`, route table của VPC A chỉ định tuyến lưu lượng tới subnet 1 trong VPC D, và route table của subnet 1 trong VPC D trỏ tới toàn bộ CIDR block của VPC A.

Route table của VPC Y trỏ tới các peering connection tương ứng để truy cập toàn bộ CIDR block của VPC X và VPC Z. Route table của VPC Z trỏ tới peering connection tương ứng để truy cập toàn bộ CIDR block của VPC Y. Route table của subnet 1 trong VPC Z trỏ tới peering connection tương ứng để truy cập toàn bộ CIDR block của VPC Y. Route table của VPC X trỏ tới peering connection tương ứng để truy cập subnet 2 trong VPC D và subnet 1 trong VPC Z.

| Route table | Destination | Target |
| --- | --- | --- |
| **VPC A** | *VPC A CIDR* | Local |
|  | *VPC B CIDR* | pcx-aaaabbbb |
|  | *VPC C CIDR* | pcx-aaaacccc |
|  | *Subnet 1 CIDR trong VPC D* | pcx-aaaadddd |
|  | *VPC E CIDR* | pcx-aaaaeeee |
|  | *VPC F CIDR* | pcx-aaaaffff |
|  | *VPC G CIDR* | pcx-aaaagggg |
| **VPC B** | *VPC B CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaabbbb |
| **VPC C** | *VPC C CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaacccc |
| **Subnet 1 trong VPC D** | *VPC D CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaadddd |
| **Subnet 2 trong VPC D** | *VPC D CIDR* | Local |
|  | *VPC X CIDR* | pcx-ddddxxxx |
| **VPC E** | *VPC E CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaaeeee |
| **VPC F** | *VPC F CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaaaffff |
| **VPC G** | *VPC G CIDR* | Local |
|  | *VPC A CIDR* | pcx-aaaagggg |
| **VPC X** | *VPC X CIDR* | Local |
|  | *Subnet 2 CIDR trong VPC D* | pcx-ddddxxxx |
|  | *VPC Y CIDR* | pcx-xxxxyyyy |
|  | *Subnet 1 CIDR trong VPC Z* | pcx-xxxxzzzz |
| **VPC Y** | *VPC Y CIDR* | Local |
|  | *VPC X CIDR* | pcx-xxxxyyyy |
|  | *VPC Z CIDR* | pcx-yyyyzzzz |
| **VPC Z** | *VPC Z CIDR* | Local |
|  | *VPC Y CIDR* | pcx-yyyyzzzz |
|  | *VPC X CIDR* | pcx-xxxxzzzz |

**💡 Giải thích thêm**

- Trang gốc có hai chỗ không khớp nhau trong mục này:
  - Bảng ghi target của VPC F là `pcx-aaaaaffff` (5 chữ a), còn ở route table của VPC A cùng kết nối đó là `pcx-aaaaffff`.
  - Đoạn văn nói route table của subnet 1 trong VPC Z trỏ tới **VPC Y**. Bảng không có dòng riêng cho subnet 1 của VPC Z, mà ghi ở VPC Z một route tới **VPC X** qua `pcx-xxxxzzzz`.
