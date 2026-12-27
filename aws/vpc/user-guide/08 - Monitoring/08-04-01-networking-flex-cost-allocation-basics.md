# How Networking Flexible Cost Allocation works

> Nguồn: **Amazon VPC User Guide — How Networking Flexible Cost Allocation works**
> <https://docs.aws.amazon.com/vpc/latest/userguide/networking-flex-cost-allocation-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Policy và association](#1-policy-và-association)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi bắt đầu: Networking Flexible Cost Allocation (FCA) ghi phần chia nhỏ chi phí vào AWS Cost and Usage Report. Đảm bảo AWS Cost and Usage Report của bạn gồm [split cost allocation data](https://docs.aws.amazon.com/cur/latest/userguide/enabling-split-cost-allocation-data.html), và management account hoặc một tài khoản độc lập đã bật **Networking flexible cost allocation** trong Cost Management preferences. Sau đó bạn tạo một policy và liên kết nó với các tài nguyên trong Amazon VPC console, bằng AWS CLI hoặc bằng AWS CloudFormation. Để biết cách bật tùy chọn này, xem [Turning on the data in your Cost and Usage Reports](08-04-02-networking-flex-cost-allocation-work-with.md#networking-flex-cost-allocation-turn-on). Phần này mô tả các khái niệm. Để tạo và áp dụng policy, xem [Working with Networking Flexible Cost Allocation](08-04-02-networking-flex-cost-allocation-work-with.md).

---

<a id="networking-flex-cost-allocation-concepts"></a>

## 1. Policy và association

**📘 Theo docs AWS**

FCA dùng các khái niệm sau.

<a id="networking-flex-cost-allocation-concept-policy"></a>

### 1.1. Policy

Định nghĩa cái gì cần phân bổ. Một policy áp dụng cho một loại tài nguyên (NAT gateway, Amazon EC2 instance hoặc VPC peering connection), và chỉ định các dimension chi phí cần phân bổ cùng độ chi tiết báo cáo. Policy có mô tả và có thể có tag.

<a id="networking-flex-cost-allocation-concept-association"></a>

### 1.2. Association

Áp dụng một policy cho một tài nguyên. Bạn có thể liên kết policy với các tài nguyên cụ thể, hoặc với một tài khoản, VPC hoặc subnet. Khi bạn liên kết policy với một tài khoản, VPC hoặc subnet, nó áp dụng cho mọi tài nguyên thuộc loại tài nguyên của policy trong phạm vi đó, gồm cả tài nguyên hiện có và tài nguyên bạn tạo trong khi association còn hoạt động. Nếu một policy được liên kết với cả một tài nguyên cụ thể và một phạm vi rộng hơn chứa tài nguyên đó, association với tài nguyên cụ thể được áp dụng.

<a id="networking-flex-cost-allocation-concept-dimension"></a>

### 1.3. Dimension

Khoản phí cần phân bổ. Dimension `data-transfer` phân bổ phí truyền dữ liệu. Dimension `data-processing` phân bổ phí xử lý dữ liệu và chỉ có cho NAT gateway. FCA phân bổ việc xử lý dữ liệu cho traffic mà NAT gateway gửi ra internet qua internet gateway, hoặc qua gateway VPC endpoint tới Amazon S3 hoặc Amazon DynamoDB. FCA không phân bổ việc xử lý dữ liệu cho traffic khác.

<a id="networking-flex-cost-allocation-concept-granularity"></a>

### 1.4. Độ chi tiết báo cáo (reporting granularity)

Cấp độ mà mức sử dụng được phân bổ được liệt kê chi tiết. Bạn chỉ định một giá trị cho mỗi policy.

Các độ chi tiết báo cáo sau có cho mọi loại tài nguyên. Chúng được liệt kê từ cụ thể nhất tới ít cụ thể nhất.

- `eni` – Network interface đã tạo ra mức sử dụng.
- `ec2` – Amazon EC2 instance đã tạo ra mức sử dụng.
- `subnet` – Subnet.
- `vpc` – VPC.
- `account` – Tài khoản AWS.
- `cidr` – Một nhãn bạn định nghĩa cho một dải địa chỉ IP, chẳng hạn `10.0.1.0/24`.

Một số loại tài nguyên hỗ trợ thêm độ chi tiết khác. Ví dụ, VPC peering connection còn hỗ trợ `peering-id`. Để biết các dimension và độ chi tiết mỗi loại tài nguyên hỗ trợ, xem trang của loại tài nguyên đó. Nếu FCA không xác định được một luồng ở độ chi tiết bạn chỉ định, nó liệt kê mức sử dụng ở cấp ít cụ thể hơn kế tiếp mà nó xác định được.

<a id="networking-flex-cost-allocation-concept-resource"></a>

### 1.5. Tài nguyên tạo ra mức sử dụng

Tài nguyên ở phía bên kia của traffic mà tài nguyên dùng chung xử lý. Với Amazon EC2 instance hoặc VPC peering connection, đây là peer trao đổi dữ liệu với nó, và policy gán mức sử dụng của cả hai chiều cho tài nguyên này. Với NAT gateway, đây là tài nguyên có traffic mà NAT gateway gửi ra internet qua internet gateway, hoặc qua gateway VPC endpoint tới Amazon S3 hoặc Amazon DynamoDB. FCA gán việc truyền dữ liệu và xử lý dữ liệu của traffic đó cho tài nguyên này. FCA không gán mức sử dụng cho traffic mà NAT gateway gửi tới nơi khác. FCA xác định tài nguyên ở độ chi tiết báo cáo của policy.

<a id="networking-flex-cost-allocation-concept-showback"></a>

### 1.6. Showback

Bật hoặc tắt việc phân bổ của một policy. Showback mặc định được bật. Khi tắt showback, policy và các association của nó vẫn còn; tuy nhiên, FCA không liệt kê chi tiết mức sử dụng. Bạn có thể tắt rồi bật lại showback khi sửa policy, mà không cần gỡ các association. Showback không thay đổi ai là người trả tiền. Các khoản phí vẫn thuộc về tài khoản sở hữu tài nguyên dùng chung.

**💡 Giải thích thêm**

Tóm lại: **policy** = phân bổ *cái gì* và chi tiết *tới mức nào*; **association** = áp dụng *cho tài nguyên nào*. Kết quả chỉ là con số trong báo cáo, không đổi hóa đơn và không đổi người trả tiền.
