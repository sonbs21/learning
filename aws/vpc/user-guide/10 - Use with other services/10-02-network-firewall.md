# Filter network traffic using AWS Network Firewall

> Nguồn: **Amazon VPC User Guide — Filter network traffic using AWS Network Firewall**
> <https://docs.aws.amazon.com/vpc/latest/userguide/network-firewall.html>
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

Bạn có thể lọc network traffic ở vành đai của VPC bằng AWS Network Firewall. Network Firewall là một network firewall stateful, được quản lý, và là dịch vụ phát hiện và ngăn chặn xâm nhập. Để biết thêm thông tin, xem [AWS Network Firewall Developer Guide](https://docs.aws.amazon.com/network-firewall/latest/developerguide/firewalls.html).

Bạn triển khai Network Firewall bằng các tài nguyên AWS sau.

| Tài nguyên Network Firewall | Mô tả |
| --- | --- |
| Firewall | Firewall kết nối hành vi lọc network traffic của một firewall policy với VPC bạn muốn bảo vệ. Cấu hình firewall gồm các đặc tả về Availability Zone và subnet nơi đặt firewall endpoint. Nó cũng định nghĩa các thiết lập cấp cao như cấu hình ghi log của firewall và việc gắn tag cho tài nguyên AWS firewall. Để biết thêm thông tin, xem [Firewalls in AWS Network Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/firewalls.html). |
| Firewall policy | Firewall policy định nghĩa hành vi giám sát và bảo vệ của một firewall. Chi tiết của hành vi được định nghĩa trong các rule group bạn thêm vào policy, và trong một số thiết lập mặc định của policy. Để dùng firewall policy, bạn liên kết nó với một hoặc nhiều firewall. Để biết thêm thông tin, xem [Firewall policies in AWS Network Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/firewall-policies.html). |
| Rule group | Rule group là một tập tiêu chí dùng lại được để kiểm tra và xử lý network traffic. Bạn thêm một hoặc nhiều rule group vào firewall policy trong phần cấu hình policy. Bạn có thể định nghĩa stateless rule group để kiểm tra từng gói tin riêng lẻ. Stateless rule group có hành vi và cách dùng tương tự network access control list (ACL) của Amazon VPC. Bạn cũng có thể định nghĩa stateful rule group để kiểm tra gói tin trong ngữ cảnh luồng traffic của chúng. Stateful rule group có hành vi và cách dùng tương tự security group của Amazon VPC. Để biết thêm thông tin, xem [Rule groups in AWS Network Firewall](https://docs.aws.amazon.com/network-firewall/latest/developerguide/rule-groups.html). |

Bạn cũng có thể dùng AWS Firewall Manager để cấu hình và quản lý tập trung các tài nguyên Network Firewall trên các tài khoản và ứng dụng trong AWS Organizations. Bạn có thể quản lý firewall cho nhiều tài khoản bằng một tài khoản duy nhất trong Firewall Manager. Để biết thêm thông tin, xem [AWS Firewall Manager](https://docs.aws.amazon.com/waf/latest/developerguide/fms-chapter.html) trong *AWS WAF, AWS Firewall Manager, and AWS Shield Advanced Developer Guide*.
