# Configuring Amazon EFS file system access

> Nguồn: **AWS Lambda Developer Guide — Configuring Amazon EFS file system access**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-filesystem-efs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Permission của execution role và user](#1-permission-của-execution-role-và-user)
2. [Cấu hình file system và access point](#2-cấu-hình-file-system-và-access-point)
3. [Kết nối tới file system (console)](#3-kết-nối-tới-file-system-console)
4. [Các Region được hỗ trợ](#4-các-region-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình function mount một Amazon Elastic File System (Amazon EFS) file system vào một thư mục cục bộ. Amazon EFS là file system serverless tự động scale theo workload của bạn. Với Amazon EFS, code function có thể truy cập và sửa các tài nguyên dùng chung một cách an toàn và ở concurrency cao.

## 1. Permission của execution role và user

**📘 Theo docs AWS**

Nếu file system không có AWS Identity and Access Management (IAM) policy do người dùng cấu hình, EFS dùng một policy mặc định cấp toàn quyền truy cập cho mọi client kết nối được tới file system qua file system mount target. Nếu file system có IAM policy do người dùng cấu hình, execution role của function phải có đúng các permission `elasticfilesystem`.

**Permission của execution role**

- **elasticfilesystem:ClientMount**
- **elasticfilesystem:ClientWrite (không cần cho kết nối read-only)**

Các permission này có trong managed policy **AmazonElasticFileSystemClientReadWriteAccess**. Ngoài ra, execution role phải có các [permission cần để kết nối tới VPC của file system](03-07-09-configuration-vpc.md).

Khi bạn cấu hình file system, Lambda dùng permission của bạn để xác minh các mount target. Để cấu hình function kết nối tới file system, user của bạn cần các permission sau:

**Permission của user**

- **elasticfilesystem:DescribeMountTargets**

## 2. Cấu hình file system và access point

**📘 Theo docs AWS**

Tạo một file system trong Amazon EFS với một mount target ở mỗi Availability Zone mà function kết nối tới. Để có hiệu năng và khả năng chịu lỗi, dùng ít nhất hai Availability Zone. Ví dụ, trong một cấu hình đơn giản, bạn có thể có một VPC với hai private subnet ở hai Availability Zone riêng. Function kết nối tới cả hai subnet và mỗi subnet có một mount target. Đảm bảo security group của function và của mount target cho phép traffic NFS (port 2049).

> **Lưu ý**
>
> Khi tạo file system, bạn chọn một performance mode, và không thể đổi về sau. Chế độ **General purpose** có độ trễ thấp hơn, và chế độ **Max I/O** hỗ trợ throughput và IOPS tối đa cao hơn. Để được trợ giúp chọn, xem [Amazon EFS performance](https://docs.aws.amazon.com/efs/latest/ug/performance.html) trong *Amazon Elastic File System User Guide*.

Access point kết nối mỗi instance của function tới đúng mount target cho Availability Zone mà nó kết nối. Để có hiệu năng tốt nhất, tạo access point với đường dẫn không phải root, và hạn chế số file bạn tạo trong mỗi thư mục. Ví dụ sau tạo một thư mục tên `my-function` trên file system và đặt owner ID là 1001 với permission thư mục tiêu chuẩn (755).

**Ví dụ cấu hình access point**

- **Name** – `files`
- **User ID** – `1001`
- **Group ID** – `1001`
- **Path** – `/my-function`
- **Permissions** – `755`
- **Owner user ID** – `1001`
- **Group user ID** – `1001`

Khi function dùng access point, nó được gán user ID 1001 và có toàn quyền truy cập thư mục.

Xem thêm các chủ đề sau trong *Amazon Elastic File System User Guide*:

- [Creating resources for Amazon EFS](https://docs.aws.amazon.com/efs/latest/ug/creating-using.html)
- [Working with users, groups, and permissions](https://docs.aws.amazon.com/efs/latest/ug/accessing-fs-nfs-permissions.html)

## 3. Kết nối tới file system (console)

**📘 Theo docs AWS**

Function kết nối tới file system qua mạng cục bộ trong một VPC. Các subnet mà function kết nối tới có thể là chính các subnet chứa mount point của file system, hoặc các subnet trong cùng Availability Zone có thể định tuyến traffic NFS (port 2049) tới file system.

> **Lưu ý**
>
> Nếu function chưa kết nối với VPC, xem [Giving Lambda Event Functions access to resources in an Amazon VPC](03-07-09-configuration-vpc.md).

**Để cấu hình truy cập EFS file system**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn **Configuration** rồi chọn **File systems**.
4. Dưới **File system**, chọn **Add file system**.
5. Chọn **EFS**.
6. Cấu hình các thuộc tính sau:
   - **EFS file system** – Access point của một file system trong cùng VPC.
   - **Local mount path** – Vị trí mount file system trên Lambda function, bắt đầu bằng `/mnt/`.

**Giá**

Amazon EFS tính phí lưu trữ và throughput, với mức giá khác nhau theo storage class. Xem chi tiết tại [Amazon EFS pricing](https://aws.amazon.com/efs/pricing).

Lambda tính phí truyền dữ liệu giữa các VPC. Phí này chỉ áp dụng nếu VPC của function được peer với một VPC khác có file system. Mức giá giống với Amazon EC2 data transfer giữa các VPC trong cùng Region. Xem chi tiết tại [Lambda pricing](https://aws.amazon.com/lambda/pricing).

## 4. Các Region được hỗ trợ

**📘 Theo docs AWS**

Amazon EFS cho Lambda có ở mọi [commercial Region](https://docs.aws.amazon.com/general/latest/gr/glos-chap.html#region), trừ Asia Pacific (New Zealand), Asia Pacific (Taipei), Asia Pacific (Malaysia), Asia Pacific (Thailand) và Canada West (Calgary).
