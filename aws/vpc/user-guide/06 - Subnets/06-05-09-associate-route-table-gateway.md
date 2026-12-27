# Control traffic entering your VPC using a gateway route table

> Nguồn: **Amazon VPC User Guide — Control traffic entering your VPC using a gateway route table**
> <https://docs.aws.amazon.com/vpc/latest/userguide/associate-route-table-gateway.html>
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

Để kiểm soát traffic đi vào VPC bằng gateway route table, bạn có thể liên kết hoặc hủy liên kết một internet gateway hoặc virtual private gateway với một route table. Để biết thêm thông tin, xem [Gateway route tables](06-05-03-gateway-route-tables.md).

**Liên kết hoặc hủy liên kết gateway với route table bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Từ tab **Edge associations**, chọn **Edit edge associations**.
1. Tích hoặc bỏ tích checkbox của gateway.
1. Chọn **Save changes**.

**Liên kết gateway với route table bằng AWS CLI**

Dùng lệnh [associate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-route-table.html). Ví dụ sau liên kết route table chỉ định với internet gateway chỉ định.

```
aws ec2 associate-route-table
    --route-table-id rtb-01234567890123456 \
    --gateway-id igw-11aa22bb33cc44dd1
```

**Hủy liên kết gateway khỏi route table bằng AWS CLI**

Dùng lệnh [disassociate-route-table](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-route-table.html). Chỉ định ID của liên kết giữa route table và gateway.

```
aws ec2 disassociate-route-table \
    --association-id rtbassoc-0abcdef1234567890
```
