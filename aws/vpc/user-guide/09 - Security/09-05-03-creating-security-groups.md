# Create a security group for your VPC

> Nguồn: **Amazon VPC User Guide — Create a security group for your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/creating-security-groups.html>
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

Virtual private cloud (VPC) của bạn đi kèm một default security group. Bạn có thể tạo thêm security group. Security group chỉ dùng được với các tài nguyên trong VPC mà nó được tạo.

Mặc định, security group mới chỉ có một quy tắc outbound cho phép mọi traffic rời tài nguyên. Bạn phải thêm quy tắc để cho phép bất kỳ inbound traffic nào hoặc để giới hạn outbound traffic. Bạn có thể thêm quy tắc khi tạo security group hoặc sau đó. Để biết thêm thông tin, xem [Security group rules](09-05-01-security-group-rules.md).

**Các quyền cần thiết**

Trước khi bắt đầu, đảm bảo bạn có các quyền cần thiết. Để biết thêm thông tin, xem các mục sau:

- [Manage security groups](09-03-02-vpc-policy-examples.md#vpc-security-groups-iam)
- [Manage security group rules](09-03-02-vpc-policy-examples.md#vpc-security-group-rules-iam)

**Tạo security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn **Create security group**.
1. Nhập tên và mô tả cho security group. Bạn không thể đổi tên và mô tả của security group sau khi tạo.
1. Với **VPC**, chọn VPC mà bạn sẽ tạo các tài nguyên cần liên kết security group.
1. (Tùy chọn) Để đặt số quy tắc tối đa cho security group, làm như sau:
   1. Trong **Max rules**, chọn **Enable max rules**.
   1. Với **Number of rules**, nhập một giá trị từ 1 tới quota Security group rules per network interface của tài khoản. Giá trị này áp dụng riêng cho các quy tắc IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound.

   Nếu bạn không chọn **Enable max rules**, security group dùng quota Inbound or outbound rules per security group. Để biết thêm thông tin, xem [Maximum rules (MaxRules)](09-05-01-security-group-rules.md#security-group-max-rules).
1. (Tùy chọn) Để thêm quy tắc inbound, chọn **Inbound rules**. Với mỗi quy tắc, chọn **Add rule** rồi chỉ định giao thức, cổng và nguồn. Để biết thêm thông tin, xem [Configure security group rules](09-05-04-working-with-security-group-rules.md).
1. (Tùy chọn) Để thêm quy tắc outbound, chọn **Outbound rules**. Với mỗi quy tắc, chọn **Add rule** rồi chỉ định giao thức, cổng và đích.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và value.
1. Chọn **Create security group**.

> **Lưu ý**
>
> Nếu bạn liên kết security group với một network interface có một security group không có MaxRules, một giới hạn áp dụng cho giá trị MaxRules. Giá trị này không được cao hơn quota Inbound or outbound rules per security group cho tới khi mọi security group trên network interface đó có MaxRules. Tổng các giá trị MaxRules của mọi security group trên một network interface không được vượt quota Security group rules per network interface. Để biết thêm thông tin, xem [Maximum rules (MaxRules)](09-05-01-security-group-rules.md#security-group-max-rules).

**Tạo security group bằng AWS CLI**

Dùng lệnh [create-security-group](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-security-group.html). Để đặt số quy tắc tối đa, chỉ định tùy chọn `--max-rules`. Ví dụ sau tạo một security group có thể có tối đa 220 quy tắc ở mỗi loại IPv4 inbound, IPv4 outbound, IPv6 inbound và IPv6 outbound.

```
aws ec2 create-security-group \
    --group-name MySecurityGroup \
    --description "My security group" \
    --vpc-id vpc-0abc123456789def0 \
    --max-rules 220
```

Sau đây là output ví dụ.

```json
{
    "GroupId": "sg-0a1b2c3d4e5f67890",
    "SecurityGroupArn": "arn:aws:ec2:us-east-1:123456789012:security-group/sg-0a1b2c3d4e5f67890",
    "MaxRules": 220
}
```

Nếu bạn không chỉ định `--max-rules`, security group dùng quota Inbound or outbound rules per security group.

Hoặc, bạn có thể tạo security group mới bằng cách sao chép một security group đang có. Khi bạn sao chép security group, AWS tự động thêm cùng các quy tắc inbound và outbound như security group gốc và dùng cùng VPC với security group gốc. Bạn có thể nhập tên và mô tả cho security group mới. Bạn có thể tùy chọn chọn VPC khác, và sửa các quy tắc inbound và outbound khi cần. Tuy nhiên, bạn không thể sao chép security group từ Region này sang Region khác.

Nếu security group nguồn có MaxRules, security group mới nhận cùng giá trị MaxRules. Bạn có thể đổi giá trị này hoặc bỏ chọn **Enable max rules** trước khi tạo security group.

**Tạo security group dựa trên một security group đang có**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Security groups**.
1. Chọn một security group.
1. Chọn **Actions**, **Copy to new security group**.
1. Nhập tên và mô tả cho security group.
1. (Tùy chọn) Chọn VPC khác nếu cần.
1. (Tùy chọn) Thêm, gỡ hoặc sửa các quy tắc security group khi cần.
1. Chọn **Create security group**.
