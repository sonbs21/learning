# Configure an interface endpoint

> Nguồn: **AWS PrivateLink Guide — Configure an interface endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/interface-endpoints.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm hoặc gỡ subnet](#1-thêm-hoặc-gỡ-subnet)
2. [Liên kết security group](#2-liên-kết-security-group)
3. [Sửa VPC endpoint policy](#3-sửa-vpc-endpoint-policy)
4. [Bật private DNS name](#4-bật-private-dns-name)
5. [Quản lý tag](#5-quản-lý-tag)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi tạo một interface VPC endpoint, bạn có thể cập nhật cấu hình của nó.

---

<a id="add-remove-subnets"></a>

## 1. Thêm hoặc gỡ subnet

**📘 Theo docs AWS**

Bạn có thể chọn một subnet cho mỗi Availability Zone cho interface endpoint. Nếu bạn thêm một subnet, AWS tạo một endpoint network interface trong subnet và gán cho nó một địa chỉ IP private từ dải địa chỉ IP của subnet. Nếu bạn gỡ một subnet, AWS xóa endpoint network interface của nó. Để biết thêm thông tin, xem [Subnets and Availability Zones](03-00-privatelink-access-aws-services.md#aws-service-subnets-zones).

**Để thay đổi subnet bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Manage subnets**.
1. Chọn hoặc bỏ chọn các Availability Zone khi cần. Với mỗi Availability Zone, chọn một subnet. Mặc định, AWS chọn địa chỉ IP từ dải địa chỉ IP của subnet và gán chúng cho các endpoint network interface. Để tự chọn địa chỉ IP cho một endpoint network interface, chọn **Designate IP addresses** rồi nhập một địa chỉ IPv4 từ dải địa chỉ của subnet. Nếu endpoint service hỗ trợ IPv6, bạn cũng có thể nhập một địa chỉ IPv6 từ dải địa chỉ của subnet.

   Nếu bạn chỉ định địa chỉ IP cho một subnet đã có endpoint network interface của VPC endpoint này, AWS thay endpoint network interface đó bằng một cái mới. Quá trình này tạm thời ngắt kết nối giữa subnet và VPC endpoint.
1. Chọn **Modify subnets**.

**Để thay đổi subnet bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="associate-security-groups"></a>

## 2. Liên kết security group

**📘 Theo docs AWS**

Bạn có thể thay đổi các security group liên kết với những network interface của interface endpoint. Các quy tắc security group kiểm soát lưu lượng được phép đi tới endpoint network interface từ các tài nguyên trong VPC.

**Để thay đổi security group bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Manage security groups**.
1. Chọn hoặc bỏ chọn các security group khi cần.
1. Chọn **Modify security groups**.

**Để thay đổi security group bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="edit-vpc-endpoint-policy"></a>

## 3. Sửa VPC endpoint policy

**📘 Theo docs AWS**

Nếu dịch vụ AWS hỗ trợ endpoint policy, bạn có thể sửa endpoint policy của endpoint. Sau khi bạn cập nhật endpoint policy, có thể mất vài phút để thay đổi có hiệu lực. Để biết thêm thông tin, xem [Endpoint policies](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md).

**Để thay đổi endpoint policy bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Manage policy**.
1. Chọn **Full Access** để cho phép toàn quyền truy cập dịch vụ, hoặc chọn **Custom** rồi gắn một policy tùy chỉnh.
1. Chọn **Save**.

**Để thay đổi endpoint policy bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="enable-private-dns-names"></a>

## 4. Bật private DNS name

**📘 Theo docs AWS**

AWS khuyến nghị bật private DNS name cho các VPC endpoint của dịch vụ AWS. Điều này đảm bảo các request dùng public service endpoint, chẳng hạn request gửi qua AWS SDK, được phân giải tới VPC endpoint của bạn.

Để dùng private DNS name, bạn phải bật cả [DNS hostnames và DNS resolution](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating) cho VPC. Sau khi bật private DNS name, có thể mất vài phút để các địa chỉ IP private sẵn sàng. Các DNS record AWS tạo khi bạn bật private DNS name là riêng tư. Vì vậy, private DNS name không phân giải được công khai.

**Để thay đổi tùy chọn private DNS name bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Modify private DNS name**.
1. Chọn hoặc bỏ chọn **Enable for this endpoint** tùy nhu cầu.
1. Nếu dịch vụ là Amazon S3, việc chọn **Enable for this endpoint** ở bước trước cũng chọn luôn **Enable private DNS only for inbound endpoint**. Nếu bạn muốn chức năng private DNS tiêu chuẩn, bỏ chọn **Enable private DNS only for inbound endpoint**. Nếu ngoài interface endpoint cho Amazon S3 bạn không có thêm gateway endpoint cho Amazon S3 mà chọn **Enable private DNS only for inbound endpoint**, bạn sẽ gặp lỗi khi lưu thay đổi ở bước tiếp theo. Để biết thêm thông tin, xem [Private DNS](03-07-01-vpc-endpoints-s3.md#private-dns-s3).
1. Chọn **Save changes**.

**Để thay đổi tùy chọn private DNS name bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="add-remove-interface-endpoint-tags"></a>

## 5. Quản lý tag

**📘 Theo docs AWS**

Bạn có thể gắn tag cho interface endpoint để dễ nhận diện hoặc phân loại nó theo nhu cầu của tổ chức.

**Để quản lý tag bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn interface endpoint.
1. Chọn **Actions**, **Manage tags**.
1. Với mỗi tag cần thêm, chọn **Add new tag** rồi nhập tag key và tag value.
1. Để gỡ một tag, chọn **Remove** ở bên phải tag key và value.
1. Chọn **Save**.

**Để quản lý tag bằng command line**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) và [delete-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) và [Remove-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2Tag.html) (AWS Tools for Windows PowerShell)
