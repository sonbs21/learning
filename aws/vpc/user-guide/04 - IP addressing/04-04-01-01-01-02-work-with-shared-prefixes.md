# Work with shared prefix lists

> Nguồn: **Amazon VPC User Guide — Work with shared prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/work-with-shared-prefixes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chia sẻ prefix list](#1-chia-sẻ-prefix-list)
2. [Ngừng chia sẻ prefix list](#2-ngừng-chia-sẻ-prefix-list)
3. [Nhận biết prefix list được chia sẻ](#3-nhận-biết-prefix-list-được-chia-sẻ)
4. [Xem các tham chiếu tới prefix list được chia sẻ](#4-xem-các-tham-chiếu-tới-prefix-list-được-chia-sẻ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS prefix list là cách thuận tiện để quản lý và tham chiếu các dải địa chỉ IP mà các dịch vụ AWS sử dụng. Ngoài các AWS-managed prefix list, bạn cũng có thể tạo customer-managed prefix list của riêng mình và chia sẻ với các tài khoản AWS khác.

Chia sẻ prefix list đặc biệt hữu ích cho những tổ chức có yêu cầu mạng phức tạp hoặc cần phối hợp việc dùng địa chỉ IP giữa nhiều workload AWS. Bằng cách chia sẻ prefix list, bạn đảm bảo việc quản lý địa chỉ IP nhất quán và đơn giản hóa cấu hình mạng cho những người cộng tác.

Phần này mô tả cách chia sẻ prefix list, và cách nhận biết cũng như sử dụng các prefix list đã được chia sẻ với tài khoản của bạn.

---

<a id="sharing-share"></a>

## 1. Chia sẻ prefix list

**📘 Theo docs AWS**

Để chia sẻ prefix list, bạn phải thêm nó vào một resource share. Nếu chưa có resource share, trước tiên bạn phải tạo một cái bằng [AWS RAM console](https://console.aws.amazon.com/ram).

Nếu bạn thuộc một tổ chức trong AWS Organizations và tính năng chia sẻ trong tổ chức đã được bật, các consumer trong tổ chức tự động được cấp quyền truy cập prefix list được chia sẻ. Nếu không, consumer nhận được lời mời tham gia resource share và được cấp quyền truy cập prefix list sau khi chấp nhận lời mời.

Bạn có thể tạo resource share và chia sẻ prefix list mình sở hữu bằng AWS RAM console hoặc AWS CLI.

> **Quan trọng**
>
> - Để chia sẻ một prefix list, bạn phải sở hữu nó. Bạn không thể chia sẻ một prefix list được người khác chia sẻ cho mình. Bạn không thể chia sẻ AWS-managed prefix list.
> - Để chia sẻ prefix list với tổ chức của bạn hoặc một organizational unit trong AWS Organizations, bạn phải bật tính năng chia sẻ với AWS Organizations. Để biết thêm thông tin, xem [Enable sharing with AWS Organizations](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-orgs) trong *AWS RAM User Guide*.

**Tạo resource share và chia sẻ prefix list bằng AWS RAM console**

Làm theo các bước trong [Create a resource share](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-create) trong *AWS RAM User Guide*. Với **Select resource type**, chọn **Prefix Lists**, rồi tích checkbox của prefix list.

**Thêm prefix list vào một resource share đã có bằng AWS RAM console**

Để thêm một managed prefix list bạn sở hữu vào một resource share đã có, làm theo các bước trong [Updating a resource share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing.html#working-with-sharing-update) trong *AWS RAM User Guide*. Với **Select resource type**, chọn **Prefix Lists**, rồi tích checkbox của prefix list.

**Chia sẻ prefix list bạn sở hữu bằng AWS CLI**

Dùng các lệnh sau để tạo và cập nhật resource share:

- [create-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/create-resource-share.html)
- [associate-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/associate-resource-share.html)
- [update-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/update-resource-share.html)

---

<a id="sharing-unshare"></a>

## 2. Ngừng chia sẻ prefix list

**📘 Theo docs AWS**

Khi bạn ngừng chia sẻ một prefix list, consumer không còn xem được prefix list hay các entry của nó trong tài khoản của họ, và không thể tham chiếu prefix list trong tài nguyên của họ. Nếu prefix list đã được tham chiếu sẵn trong tài nguyên của consumer, các tham chiếu đó vẫn hoạt động bình thường, và bạn vẫn có thể [xem các tham chiếu đó](#sharing-identify-references). Nếu bạn cập nhật prefix list lên phiên bản mới, các tham chiếu dùng phiên bản mới nhất.

Để ngừng chia sẻ một prefix list bạn sở hữu, bạn phải gỡ nó khỏi resource share bằng AWS RAM.

**Ngừng chia sẻ prefix list bạn sở hữu bằng AWS RAM console**

Xem [Updating a resource share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing.html#working-with-sharing-update) trong *AWS RAM User Guide*.

**Ngừng chia sẻ prefix list bạn sở hữu bằng AWS CLI**

Dùng lệnh [disassociate-resource-share](https://docs.aws.amazon.com/cli/latest/reference/ram/disassociate-resource-share.html).

**💡 Giải thích thêm**

- Ngừng chia sẻ **không cắt** các tham chiếu đã có: chúng vẫn chạy và vẫn theo phiên bản mới nhất. Chỉ là consumer không tạo thêm tham chiếu mới được.

---

<a id="sharing-identify"></a>

## 3. Nhận biết prefix list được chia sẻ

**📘 Theo docs AWS**

Owner và consumer có thể nhận biết các prefix list được chia sẻ bằng Amazon VPC console và AWS CLI.

**Nhận biết prefix list được chia sẻ bằng Amazon VPC console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Trang này hiển thị các prefix list bạn sở hữu và các prefix list được chia sẻ với bạn. Cột **Owner ID** cho thấy AWS account ID của chủ sở hữu prefix list.
1. Để xem thông tin resource share của một prefix list, chọn prefix list rồi chọn **Sharing** ở khung bên dưới.

**Nhận biết prefix list được chia sẻ bằng AWS CLI**

Dùng lệnh [describe-managed-prefix-lists](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-managed-prefix-lists.html). Lệnh này trả về các prefix list bạn sở hữu và các prefix list được chia sẻ với bạn. `OwnerId` cho thấy AWS account ID của chủ sở hữu prefix list.

---

<a id="sharing-identify-references"></a>

## 4. Xem các tham chiếu tới prefix list được chia sẻ

**📘 Theo docs AWS**

Owner có thể xác định các tài nguyên thuộc sở hữu của consumer đang tham chiếu prefix list được chia sẻ.

**Xem các tham chiếu tới prefix list được chia sẻ bằng Amazon VPC console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Managed Prefix Lists**.
1. Chọn prefix list rồi chọn **Associations** ở khung bên dưới.
1. ID của các tài nguyên đang tham chiếu prefix list được liệt kê ở cột **Resource ID**. Chủ sở hữu của các tài nguyên được liệt kê ở cột **Resource Owner**.

**Xem các tham chiếu tới prefix list được chia sẻ bằng AWS CLI**

Dùng lệnh [get-managed-prefix-list-associations](https://docs.aws.amazon.com/cli/latest/reference/ec2/get-managed-prefix-list-associations.html).
