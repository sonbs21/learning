# Replace or restore the target for a local route

> Nguồn: **Amazon VPC User Guide — Replace or restore the target for a local route**
> <https://docs.aws.amazon.com/vpc/latest/userguide/replace-local-route-target.html>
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

Bạn có thể đổi target của local route mặc định. Nếu thay target của một local route, sau này bạn có thể khôi phục nó về target `local` mặc định. Nếu VPC có [nhiều CIDR block](../04%20-%20IP%20addressing/04-01-vpc-cidr-blocks.md#vpc-resize), các route table có nhiều local route, mỗi CIDR block một local route. Bạn có thể thay thế hoặc khôi phục target của từng local route khi cần.

**Thay local route bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Từ tab **Routes**, chọn **Edit routes**.
1. Ở local route, xóa giá trị **Target** rồi chọn một target mới.
1. Chọn **Save changes**.

**Khôi phục target của local route bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Route tables**, rồi chọn route table.
1. Chọn **Actions**, **Edit routes**.
1. Ở route đó, xóa giá trị **Target**, rồi chọn **local**.
1. Chọn **Save changes**.

**Thay target của local route bằng AWS CLI**

Dùng lệnh [replace-route](https://docs.aws.amazon.com/cli/latest/reference/ec2/replace-route.html). Ví dụ sau thay target của local route bằng network interface chỉ định.

```
aws ec2 replace-route \
    --route-table-id rtb-01234567890123456 \
    --destination-cidr-block 10.0.0.0/16 \
    --network-interface-id eni-11223344556677889
```

**Khôi phục target của local route bằng AWS CLI**

Ví dụ sau khôi phục target local cho route table chỉ định.

```
aws ec2 replace-route \
    --route-table-id rtb-01234567890123456 \
    --destination-cidr-block 10.0.0.0/16 \
    --local-target
```
