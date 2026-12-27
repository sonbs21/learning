# Share customer-managed prefix lists

> Nguồn: **Amazon VPC User Guide — Share customer-managed prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/sharing-managed-prefix-lists.html>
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

Với AWS Resource Access Manager (AWS RAM), chủ sở hữu của một customer-managed prefix list có thể chia sẻ nó với:

- Các tài khoản AWS cụ thể bên trong hoặc bên ngoài tổ chức của họ trong AWS Organizations
- Một organizational unit bên trong tổ chức của họ trong AWS Organizations
- Toàn bộ một tổ chức trong AWS Organizations

Các consumer được chia sẻ prefix list có thể xem prefix list và các entry của nó, và có thể tham chiếu prefix list trong tài nguyên AWS của họ.

Để biết thêm về AWS RAM, xem [AWS RAM User Guide](https://docs.aws.amazon.com/ram/latest/userguide/). Để biết thêm về quota, xem [Service quotas](https://docs.aws.amazon.com/general/latest/gr/ram.html#limits_ram) trong AWS RAM User Guide.

> **Quan trọng**
>
> Không có phụ phí khi chia sẻ prefix list.

**Các chủ đề**

- [Shared prefix list permissions](04-04-01-01-01-01-sharing-perms.md)
- [Work with shared prefix lists](04-04-01-01-01-02-work-with-shared-prefixes.md)

**💡 Giải thích thêm**

- **Owner** là tài khoản sở hữu prefix list; **consumer** là bên được chia sẻ, chỉ xem và tham chiếu.
