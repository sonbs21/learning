# Work with customer-managed prefix lists

> Nguồn: **Amazon VPC User Guide — Work with customer-managed prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/work-with-cust-managed-prefix-lists.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo prefix list](#1-tạo-prefix-list)
2. [Xem các prefix list](#2-xem-các-prefix-list)
3. [Xem các entry của prefix list](#3-xem-các-entry-của-prefix-list)
4. [Xem các liên kết (tham chiếu) của prefix list](#4-xem-các-liên-kết-tham-chiếu-của-prefix-list)
5. [Sửa prefix list](#5-sửa-prefix-list)
6. [Đổi kích thước prefix list](#6-đổi-kích-thước-prefix-list)
7. [Khôi phục phiên bản trước của prefix list](#7-khôi-phục-phiên-bản-trước-của-prefix-list)
8. [Xóa prefix list](#8-xóa-prefix-list)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này mô tả cách làm việc với customer-managed prefix list.

**Các chủ đề**

- [Share customer-managed prefix lists](04-04-01-01-01-00-sharing-managed-prefix-lists.md)

---

<a id="create-managed-prefix-list"></a>

## 1. Tạo prefix list

**📘 Theo docs AWS**

Khi tạo prefix list, bạn phải chỉ định số entry tối đa mà prefix list có thể hỗ trợ.

**Giới hạn**

Bạn không thể thêm prefix list vào một quy tắc security group nếu số quy tắc cộng với số entry tối đa của prefix list vượt quá giới hạn quy tắc của security group. Giới hạn quy tắc là giá trị MaxRules của security group, hoặc quota Inbound or outbound rules per security group của tài khoản nếu MaxRules chưa được đặt.

**Tạo prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Chọn **Create prefix list**.
1. Với **Prefix list name**, nhập tên cho prefix list.
1. Với **Max entries**, nhập số entry tối đa của prefix list.
1. Với **Address family**, chọn prefix list hỗ trợ entry IPv4 hay IPv6.
1. Với **Prefix list entries**, chọn **Add new entry**, rồi nhập CIDR block và mô tả cho entry. Lặp lại bước này cho từng entry.
1. (Tùy chọn) Với **Tags**, thêm tag cho prefix list để dễ nhận ra sau này.
1. Chọn **Create prefix list**.

**Tạo prefix list bằng AWS CLI**

Dùng lệnh [create-managed-prefix-list](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-managed-prefix-list.html).

---

<a id="view-managed-prefix-lists"></a>

## 2. Xem các prefix list

**📘 Theo docs AWS**

Bạn có thể xem các prefix list của mình, các prefix list được chia sẻ với bạn và các AWS-managed prefix list.

**Xem các prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Cột **Owner ID** cho thấy AWS account ID của chủ sở hữu prefix list. Với AWS-managed prefix list, **Owner ID** là **AWS**.

**Xem các prefix list bằng AWS CLI**

Dùng lệnh [describe-managed-prefix-lists](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-managed-prefix-lists.html).

---

<a id="view-managed-prefix-list-entries"></a>

## 3. Xem các entry của prefix list

**📘 Theo docs AWS**

Bạn có thể xem các entry của prefix list của mình, của prefix list được chia sẻ với bạn và của AWS-managed prefix list.

**Xem các entry của prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Tích checkbox của prefix list.
1. Ở khung bên dưới, chọn **Entries** để xem các entry của prefix list.

**Xem các entry của prefix list bằng AWS CLI**

Dùng lệnh [get-managed-prefix-list-entries](https://docs.aws.amazon.com/cli/latest/reference/ec2/get-managed-prefix-list-entries.html).

---

<a id="view-managed-prefix-list-associations"></a>

## 4. Xem các liên kết (tham chiếu) của prefix list

**📘 Theo docs AWS**

Bạn có thể xem ID và chủ sở hữu của các tài nguyên liên kết với prefix list. Tài nguyên liên kết là những tài nguyên tham chiếu prefix list của bạn trong các entry hoặc quy tắc của chúng.

**Giới hạn**

Bạn không thể xem các tài nguyên liên kết của AWS-managed prefix list.

**Xem các liên kết của prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Tích checkbox của prefix list.
1. Ở khung bên dưới, chọn **Associations** để xem các tài nguyên đang tham chiếu prefix list.

**Xem các liên kết của prefix list bằng AWS CLI**

Dùng lệnh [get-managed-prefix-list-associations](https://docs.aws.amazon.com/cli/latest/reference/ec2/get-managed-prefix-list-associations.html).

---

<a id="modify-managed-prefix-list"></a>

## 5. Sửa prefix list

**📘 Theo docs AWS**

Bạn có thể sửa tên của prefix list, và có thể thêm hoặc bớt entry. Để sửa số entry tối đa, xem [Đổi kích thước prefix list](#resize-managed-prefix-list).

Cập nhật các entry của prefix list sẽ tạo một phiên bản mới của prefix list. Cập nhật tên hoặc số entry tối đa thì không tạo phiên bản mới.

**Các điểm cần cân nhắc**

- Bạn không thể sửa AWS-managed prefix list.
- Khi bạn tăng số entry tối đa của một prefix list, kích thước tối đa mới được áp vào quota entry của các tài nguyên tham chiếu prefix list đó. Nếu có bất kỳ tài nguyên nào không hỗ trợ được kích thước tối đa mới, thao tác sửa thất bại và kích thước tối đa trước đó được khôi phục.

**Sửa prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Tích checkbox của prefix list, rồi chọn **Actions**, **Modify prefix list**.
1. Với **Prefix list name**, nhập tên mới cho prefix list.
1. Nếu managed prefix list đã được cấu hình làm target của một IPAM prefix list resolver, bạn sẽ thấy tùy chọn **IPAM prefix list resolver sync**.

   Chọn bật hoặc tắt việc đồng bộ với IPAM prefix list resolver. Khi bật, các CIDR của prefix list được tự động cập nhật theo các quy tắc chọn CIDR của resolver liên kết. Khi tắt, các CIDR của prefix list không được tự động cập nhật. Để biết thêm về tính năng này, xem [Automate prefix list updates with IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/automate-prefix-list-updates.html) trong *Amazon VPC IPAM User Guide*.
1. Với **Prefix list entries**, chọn **Remove** để bỏ một entry đang có. Để thêm entry mới, chọn **Add new entry** rồi nhập CIDR block và mô tả cho entry.
1. Chọn **Save prefix list**.

**Sửa prefix list bằng AWS CLI**

Dùng lệnh [modify-managed-prefix-list](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-managed-prefix-list.html).

---

<a id="resize-managed-prefix-list"></a>

## 6. Đổi kích thước prefix list

**📘 Theo docs AWS**

Bạn có thể đổi kích thước prefix list và sửa số entry tối đa của nó lên đến 1000. Để biết thêm về quota của customer-managed prefix list, xem [Customer-managed prefix lists](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-quotas-managed-prefix-lists).

**Đổi kích thước prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Tích checkbox của prefix list, rồi chọn **Actions**, **Resize prefix list**.
1. Với **New max entries**, nhập một giá trị.
1. Chọn **Resize**.

**Đổi kích thước prefix list bằng AWS CLI**

Dùng lệnh [modify-managed-prefix-list](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-managed-prefix-list.html).

---

<a id="restore-managed-prefix-list"></a>

## 7. Khôi phục phiên bản trước của prefix list

**📘 Theo docs AWS**

Bạn có thể khôi phục các entry từ một phiên bản trước của prefix list. Việc này tạo một phiên bản mới của prefix list.

Nếu đã giảm kích thước prefix list, bạn phải đảm bảo prefix list đủ lớn để chứa các entry của phiên bản trước.

**Khôi phục phiên bản trước của prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Tích checkbox của prefix list, rồi chọn **Actions**, **Restore prefix list**.
1. Với **Select prefix list version**, chọn một phiên bản trước. Các entry của phiên bản đã chọn hiển thị trong **Prefix list entries**.
1. Chọn **Restore prefix list**.

**Khôi phục phiên bản trước của prefix list bằng AWS CLI**

Dùng lệnh [restore-managed-prefix-list-version](https://docs.aws.amazon.com/cli/latest/reference/ec2/restore-managed-prefix-list-version.html).

---

<a id="delete-managed-prefix-list"></a>

## 8. Xóa prefix list

**📘 Theo docs AWS**

Để xóa một prefix list, trước tiên bạn phải gỡ mọi tham chiếu tới nó trong các tài nguyên của bạn (chẳng hạn trong route table). Nếu bạn đã chia sẻ prefix list bằng AWS RAM, mọi tham chiếu trong các tài nguyên thuộc sở hữu của consumer cũng phải được gỡ trước.

**Giới hạn**

Bạn không thể xóa AWS-managed prefix list.

**Xóa prefix list bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Chọn prefix list, rồi chọn **Actions**, **Delete prefix list**.
1. Trong hộp thoại xác nhận, nhập `delete` rồi chọn **Delete**.

**Xóa prefix list bằng AWS CLI**

Dùng lệnh [delete-managed-prefix-list](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-managed-prefix-list.html).
