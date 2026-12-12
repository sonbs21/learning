# Set up to use Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set up to use Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/setting-up.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên công cụ (AWS CLI, AWS CloudShell…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chuẩn bị dùng AWS CLI](#1-chuẩn-bị-dùng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi bắt đầu dùng Amazon EC2 Auto Scaling, hãy hoàn thành các việc sau.

---

## 1. Chuẩn bị dùng AWS CLI

**📘 Theo docs AWS**

Bạn có thể dùng các công cụ dòng lệnh AWS để chạy lệnh tại command line của hệ thống, nhằm thực hiện các tác vụ Amazon EC2 Auto Scaling và các tác vụ AWS khác.

Để dùng AWS Command Line Interface (AWS CLI), hãy tải về, cài đặt và cấu hình AWS CLI version 1 hoặc 2. Chức năng Amazon EC2 Auto Scaling **giống nhau** ở version 1 và 2. Để cài AWS CLI version 1, xem [Installing, updating, and uninstalling the AWS CLI](https://docs.aws.amazon.com/cli/v1/userguide/cli-chap-install.html) trong *AWS CLI Version 1 User Guide*. Để cài AWS CLI version 2, xem [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) trong *AWS CLI Version 2 User Guide*.

**AWS CloudShell** cho phép bạn bỏ qua việc cài AWS CLI trong môi trường phát triển, và dùng nó ngay trong AWS Management Console. Ngoài việc không phải cài đặt, bạn cũng không cần cấu hình credential, và không cần chỉ định region. Phiên AWS Management Console của bạn cung cấp sẵn ngữ cảnh này cho AWS CLI. Bạn có thể dùng AWS CloudShell ở các AWS Region được hỗ trợ. Để biết thêm, xem [Create Auto Scaling groups from the command line using AWS CloudShell](../11%20-%20Work%20with%20other%20services/11-03-create-auto-scaling-groups-with-cloudshell.md).

Để biết thêm, xem [autoscaling](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/) trong *AWS CLI Command Reference*.

**💡 Giải thích thêm**

| Cách dùng AWS CLI | Phải tự làm |
|---|---|
| Cài AWS CLI (v1 hoặc v2) trên máy | Tải, cài, cấu hình (credential, region) |
| AWS CloudShell trong Console | Không cần cài, không cần cấu hình credential, không cần chỉ định region |
