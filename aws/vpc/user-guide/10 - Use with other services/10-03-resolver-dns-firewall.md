# Filter DNS traffic using Route 53 Resolver DNS Firewall

> Nguồn: **Amazon VPC User Guide — Filter DNS traffic using Route 53 Resolver DNS Firewall**
> <https://docs.aws.amazon.com/vpc/latest/userguide/resolver-dns-firewall.html>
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

Với DNS Firewall, bạn định nghĩa các quy tắc lọc tên miền trong những rule group mà bạn liên kết với VPC. Bạn có thể chỉ định danh sách tên miền cần cho phép hoặc chặn, và tùy chỉnh phản hồi cho các DNS query bạn chặn. Để biết thêm thông tin, xem [Route 53 Resolver DNS Firewall Documentation](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver-dns-firewall.html).

Bạn triển khai DNS Firewall bằng các tài nguyên AWS sau.

| Tài nguyên DNS Firewall | Mô tả |
| --- | --- |
| DNS Firewall rule group | DNS Firewall rule group là một tập hợp có tên, dùng lại được, gồm các quy tắc DNS Firewall để lọc DNS query. Bạn thêm các quy tắc lọc vào rule group, rồi liên kết rule group với một hoặc nhiều VPC từ Amazon VPC. Khi liên kết một rule group với VPC, bạn bật tính năng lọc của DNS Firewall cho VPC đó. Sau đó, khi Resolver nhận một DNS query cho VPC có rule group liên kết, Resolver chuyển query tới DNS Firewall để lọc. Mỗi quy tắc trong rule group chỉ định một domain list và một action áp dụng cho các DNS query có domain khớp với đặc tả domain trong danh sách. Bạn có thể cho phép, chặn hoặc cảnh báo với các query khớp. Bạn cũng có thể định nghĩa phản hồi tùy chỉnh cho các query bị chặn.<br />Để biết thêm thông tin, xem [Rule groups and rules in Route 53 Resolver DNS Firewall](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver-dns-firewall-rule-groups.html). |
| Domain list | Domain list là một tập đặc tả domain dùng lại được, bạn dùng trong một quy tắc DNS Firewall, bên trong rule group. Để biết thêm thông tin, xem [Domain lists in Route 53 Resolver DNS Firewall](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/resolver-dns-firewall-domain-lists.html). |

Bạn cũng có thể dùng AWS Firewall Manager để cấu hình và quản lý tập trung các tài nguyên DNS Firewall trên các tài khoản và tổ chức trong AWS Organizations. Bạn có thể quản lý firewall cho nhiều tài khoản bằng một tài khoản duy nhất trong Firewall Manager. Để biết thêm thông tin, xem [AWS Firewall Manager](https://docs.aws.amazon.com/waf/latest/developerguide/fms-chapter.html) trong *AWS WAF, AWS Firewall Manager, and AWS Shield Advanced Developer Guide*.
