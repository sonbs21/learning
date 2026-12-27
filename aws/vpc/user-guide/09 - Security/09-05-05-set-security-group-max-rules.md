# Set the maximum number of rules for a security group

> Nguồn: **Amazon VPC User Guide — Set the maximum number of rules for a security group**
> <https://docs.aws.amazon.com/vpc/latest/userguide/set-security-group-max-rules.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các điểm cần cân nhắc](#1-các-điểm-cần-cân-nhắc)
2. [Tạo security group có MaxRules](#2-tạo-security-group-có-maxrules)
3. [Đổi MaxRules của security group](#3-đổi-maxrules-của-security-group)
4. [Xem MaxRules của security group](#4-xem-maxrules-của-security-group)
5. [Chuyển các network interface đang có sang MaxRules](#5-chuyển-các-network-interface-đang-có-sang-maxrules)
6. [Gỡ MaxRules khỏi security group](#6-gỡ-maxrules-khỏi-security-group)
7. [Security group được chia sẻ](#7-security-group-được-chia-sẻ)
8. [Prefix list](#8-prefix-list)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể đặt số quy tắc tối đa (MaxRules) cho từng security group. Để xem giải thích về cách MaxRules hoạt động, xem [Maximum rules (MaxRules)](09-05-01-security-group-rules.md#security-group-max-rules).

---

<a id="set-security-group-max-rules-considerations"></a>

## 1. Các điểm cần cân nhắc

**📘 Theo docs AWS**

Cân nhắc các điều sau khi đặt MaxRules:

- MaxRules áp dụng riêng cho các quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound.
- Với security group đang có, MaxRules phải lớn hơn hoặc bằng số quy tắc cao nhất trong bốn loại đó. Nếu bạn chỉ định giá trị thấp hơn, việc cập nhật thất bại.
- Tổng các giá trị MaxRules của những security group liên kết với một network interface không được vượt quota Security group rules per network interface.
- Quota Security groups per network interface không áp dụng cho network interface có ít nhất một security group có MaxRules. Network interface như vậy có thể có tối đa 16 security group, miễn là nằm trong quota Security group rules per network interface.
- Bạn chỉ có thể đổi MaxRules cho một security group mỗi lần. Không có thao tác hàng loạt. Để đổi nhiều security group, chạy lệnh một lần cho mỗi security group, hoặc dùng script.
- Việc đổi MaxRules không thêm hay gỡ quy tắc nào.

---

<a id="set-security-group-max-rules-create"></a>

## 2. Tạo security group có MaxRules

**📘 Theo docs AWS**

Xem [Create a security group for your VPC](09-05-03-creating-security-groups.md).

---

<a id="set-security-group-max-rules-change"></a>

## 3. Đổi MaxRules của security group

**📘 Theo docs AWS**

**Đổi MaxRules của security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn security group.
1. Chọn **Actions**, **Edit max rules**.
1. Chọn **Enable max rules**.
1. Với **Number of rules**, nhập số quy tắc tối đa.
1. Lưu các thay đổi.

**Đổi MaxRules của security group bằng AWS CLI**

Dùng lệnh [modify-security-group-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-security-group-attribute.html). Ví dụ sau đặt MaxRules là 100.

```
aws ec2 modify-security-group-attribute \
    --group-id sg-0abc123def456 \
    --max-rules 100
```

Sau đây là output ví dụ.

```json
{
    "GroupId": "sg-0abc123def456",
    "MaxRulesUpdate": {
        "Value": 100,
        "Status": "modify-in-progress"
    }
}
```

Việc cập nhật là bất đồng bộ. Khi bạn gửi request, Amazon VPC xác thực mọi network interface liên kết với security group. Việc xác thực có thể mất vài phút, tùy số network interface liên kết với security group. Trạng thái là `modify-in-progress` trong khi nó chạy. Bạn không thể bắt đầu cập nhật khác cho security group cho tới khi lần cập nhật hiện tại hoàn thành.

Dùng [describe-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-groups.html) để kiểm tra trạng thái. Trạng thái là một trong các giá trị sau:

- `modify-in-progress` – Việc cập nhật đang chạy.
- `modify-complete` – Việc cập nhật thành công, và giá trị mới có hiệu lực.
- `modify-failed` – Việc cập nhật thất bại. Thông điệp trạng thái cho biết nguyên nhân. Nguyên nhân phổ biến nhất là giá trị mới khiến một network interface vượt quota, chẳng hạn quota Security group rules per network interface.

Amazon VPC giữ chi tiết của các lần cập nhật đã hoàn thành và thất bại trong 24 giờ.

---

<a id="set-security-group-max-rules-view"></a>

## 4. Xem MaxRules của security group

**📘 Theo docs AWS**

**Xem MaxRules của security group bằng console**

Mở Amazon VPC console, chọn **Security groups**, rồi xem cột **Max rules** hoặc chi tiết của security group.

**Xem MaxRules của security group bằng AWS CLI**

Dùng lệnh [describe-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-groups.html).

```
aws ec2 describe-security-groups \
    --group-ids sg-0a1b2c3d4e5f67890
```

Sau đây là output ví dụ.

```json
{
    "SecurityGroups": [
        {
            "GroupId": "sg-0a1b2c3d4e5f67890",
            "GroupName": "MySecurityGroup",
            "VpcId": "vpc-0abc123456789def0",
            "MaxRules": 220
        }
    ]
}
```

Nếu security group có MaxRules, response gồm `MaxRules`. Sau một lần cập nhật, response còn gồm một object `MaxRulesUpdate` chứa giá trị đề xuất (`Value`), trạng thái (`Status`) và thông điệp (`Message`). Lệnh [describe-network-interfaces](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-interfaces.html) không trả về MaxRules.

---

<a id="move-network-interfaces-max-rules"></a>

## 5. Chuyển các network interface đang có sang MaxRules

**📘 Theo docs AWS**

Các network interface đã có security group dùng quota toàn tài khoản. Để chuyển một network interface như vậy sang MaxRules, đặt MaxRules trên mọi security group liên kết với nó. Cho tới khi bạn làm xong, network interface dùng kết hợp các security group có và không có MaxRules.

Khi network interface có sự kết hợp này, không security group nào trên đó được có giá trị MaxRules cao hơn quota Inbound or outbound rules per security group (mặc định 60). Mọi security group trên đó cũng được tính bằng toàn bộ quota Inbound or outbound rules per security group vào quota Security group rules per network interface. Điều này đúng kể cả khi giá trị MaxRules của security group thấp hơn. Với các quota mặc định, điều này cho phép 5 security group (5 × 60 = 300).

**Chuyển network interface sang MaxRules bằng AWS CLI**

1. Xác định các security group liên kết với network interface. Chạy [describe-network-interfaces](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-interfaces.html) và ghi lại các security group ID trong mảng `Groups`.

   ```
   aws ec2 describe-network-interfaces \
       --network-interface-ids eni-0abc123def456
   ```

1. Quyết định giá trị MaxRules cho từng security group. Lựa chọn đơn giản nhất là quota Inbound or outbound rules per security group của bạn (mặc định 60). Mọi security group đang có đều đã nằm trong mức này, và đây là giá trị cao nhất được phép cho tới khi mọi security group trên network interface có MaxRules. Để xem lại các security group, chạy [describe-security-groups](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-security-groups.html).

   ```
   aws ec2 describe-security-groups \
       --group-ids sg-0111aaaa sg-0222bbbb sg-0333cccc
   ```

1. Đặt MaxRules trên từng security group. Cho tới khi mọi security group trên network interface có MaxRules, giá trị không được cao hơn quota Inbound or outbound rules per security group (mặc định 60).

   ```
   aws ec2 modify-security-group-attribute --group-id sg-0111aaaa --max-rules 60
   aws ec2 modify-security-group-attribute --group-id sg-0222bbbb --max-rules 60
   aws ec2 modify-security-group-attribute --group-id sg-0333cccc --max-rules 60
   ```

1. Xác minh thay đổi. Chạy `describe-security-groups` cho cùng các security group ID, và xác nhận mỗi security group có một giá trị `MaxRules` và trạng thái `MaxRulesUpdate` là `modify-complete`.

Sau khi mọi security group trên network interface có MaxRules, bạn có thể tăng các giá trị MaxRules lên trên quota Inbound or outbound rules per security group. Bạn cũng có thể liên kết các security group mới có giá trị cao hơn. Tổng các giá trị MaxRules trên network interface phải nằm trong quota Security group rules per network interface. Network interface có thể có tối đa 16 security group. Nếu vẫn có một security group trên network interface chưa có MaxRules, Amazon VPC từ chối mọi giá trị cao hơn quota Inbound or outbound rules per security group.

---

<a id="set-security-group-max-rules-remove"></a>

## 6. Gỡ MaxRules khỏi security group

**📘 Theo docs AWS**

Để đưa security group trở lại quota Inbound or outbound rules per security group, gỡ MaxRules. Trong console, chọn **Actions**, **Edit max rules**, rồi bỏ chọn **Enable max rules**.

Với AWS CLI, dùng lệnh [reset-security-group-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/reset-security-group-attribute.html). Lệnh này không gỡ quy tắc nào. Amazon VPC từ chối request nếu việc gỡ MaxRules khiến một network interface liên kết vượt quota. Chạy lệnh một lần cho mỗi security group.

```
aws ec2 reset-security-group-attribute \
    --group-id sg-0abc123def456 \
    --attribute maxRules
```

---

<a id="set-security-group-max-rules-shared"></a>

## 7. Security group được chia sẻ

**📘 Theo docs AWS**

Chỉ chủ sở hữu của một security group được chia sẻ mới đổi được giá trị MaxRules của nó. Giá trị áp dụng cho mọi network interface dùng security group đó, gồm cả network interface trong tài khoản participant.

---

<a id="set-security-group-max-rules-prefix-lists"></a>

## 8. Prefix list

**📘 Theo docs AWS**

Quy tắc tham chiếu một customer-managed prefix list được tính vào MaxRules bằng số mục tối đa của prefix list. Để biết thêm thông tin, xem [Security group size](09-05-01-security-group-rules.md#security-group-size).
