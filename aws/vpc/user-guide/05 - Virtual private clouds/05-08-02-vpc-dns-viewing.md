# View DNS hostnames for your EC2 instance

> Nguồn: **Amazon VPC User Guide — View DNS hostnames for your EC2 instance**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns-viewing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Instance](#1-instance)
2. [Network interface](#2-network-interface)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể xem DNS hostname của một instance đang chạy hoặc một network interface bằng Amazon EC2 console hoặc dòng lệnh. Biết các hostname này là quan trọng để kết nối tới tài nguyên của bạn.

Các trường **Public DNS (IPv4)** và **Private DNS** có sẵn khi các tùy chọn DNS được bật cho VPC liên kết với instance. Để biết thêm thông tin, xem [DNS attributes for your VPC](05-08-01-AmazonDNS-concepts.md#vpc-dns-support).

---

<a id="instance-dns"></a>

## 1. Instance

**📘 Theo docs AWS**

**Xem DNS hostname của một instance bằng console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trong navigation pane, chọn **Instances**.
1. Chọn instance trong danh sách.
1. Ở khung chi tiết, các trường **Public DNS (IPv4)** và **Private DNS** hiển thị các DNS hostname, nếu có.

**Xem DNS hostname của một instance bằng dòng lệnh**

- [describe-instances](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-instances.html) (AWS CLI)
- [Get-EC2Instance](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2Instance.html) (AWS Tools for Windows PowerShell)

---

<a id="eni-dns"></a>

## 2. Network interface

**📘 Theo docs AWS**

**Xem private DNS hostname của một network interface bằng console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trong navigation pane, chọn **Network Interfaces**.
1. Chọn network interface trong danh sách.
1. Ở khung chi tiết, trường **Private DNS (IPv4)** hiển thị private DNS hostname.

**Xem DNS hostname của một network interface bằng dòng lệnh**

- [describe-network-interfaces](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-network-interfaces.html) (AWS CLI)
- [Get-EC2NetworkInterface](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2NetworkInterface.html) (AWS Tools for Windows PowerShell)
