# Configure an endpoint service

> Nguồn: **AWS PrivateLink Guide — Configure an endpoint service**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/configure-endpoint-service.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quản lý quyền](#1-quản-lý-quyền)
2. [Chấp nhận hoặc từ chối connection request](#2-chấp-nhận-hoặc-từ-chối-connection-request)
3. [Quản lý load balancer](#3-quản-lý-load-balancer)
4. [Liên kết private DNS name](#4-liên-kết-private-dns-name)
5. [Sửa các Region được hỗ trợ](#5-sửa-các-region-được-hỗ-trợ)
6. [Sửa các IP address type được hỗ trợ](#6-sửa-các-ip-address-type-được-hỗ-trợ)
7. [Quản lý tag](#7-quản-lý-tag)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi tạo một endpoint service, bạn có thể cập nhật cấu hình của nó.

---

<a id="add-remove-permissions"></a>

## 1. Quản lý quyền

**📘 Theo docs AWS**

Kết hợp giữa quyền và thiết lập chấp nhận giúp bạn kiểm soát service consumer (AWS principal) nào truy cập được endpoint service. Ví dụ, bạn có thể cấp quyền cho các principal cụ thể mà bạn tin cậy và tự động chấp nhận mọi connection request, hoặc cấp quyền cho một nhóm principal rộng hơn và chấp nhận thủ công các connection request cụ thể mà bạn tin cậy.

Mặc định, service consumer không dùng được endpoint service của bạn. Bạn phải thêm quyền cho phép các AWS principal cụ thể tạo interface VPC endpoint để kết nối tới endpoint service. Để thêm quyền cho một AWS principal, bạn cần Amazon Resource Name (ARN) của nó. Danh sách sau gồm các ARN ví dụ của những AWS principal được hỗ trợ.

**ARN của các AWS principal**

- **Tài khoản AWS (gồm mọi principal trong tài khoản)**: arn:aws:iam::*account_id*:root
- **Role**: arn:aws:iam::*account_id*:role/*role_name*
- **User**: arn:aws:iam::*account_id*:user/*user_name*
- **Mọi principal trong mọi tài khoản AWS**: \*

**Các lưu ý**

- Nếu bạn cấp cho tất cả mọi người quyền truy cập endpoint service và cấu hình endpoint service chấp nhận mọi request, load balancer của bạn sẽ là công khai, kể cả khi nó không có địa chỉ IP public.
- Nếu bạn gỡ quyền, việc đó không ảnh hưởng tới các kết nối hiện có giữa endpoint và dịch vụ đã được chấp nhận trước đó.

**Để quản lý quyền của endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service rồi chọn tab **Allow principals**.
1. Để thêm quyền, chọn **Allow principals**. Với **Principals to add**, nhập ARN của principal. Để thêm principal khác, chọn **Add principal**. Khi thêm xong, chọn **Allow principals**.
1. Để gỡ quyền, chọn principal rồi chọn **Actions**, **Delete**. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.

**Để thêm quyền cho endpoint service bằng command line**

- [modify-vpc-endpoint-service-permissions](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint-service-permissions.html) (AWS CLI)
- [Edit-EC2EndpointServicePermission](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2EndpointServicePermission.html) (AWS Tools for Windows PowerShell)

**Quyền cho transit gateway network function attachment**

Nếu transit gateway và endpoint service nằm ở các tài khoản AWS khác nhau, thêm tài khoản của chủ sở hữu transit gateway làm principal được phép và đặt permission type là `transit-gateway-attachment`. Permission type này chỉ hỗ trợ principal là tài khoản AWS, chỉ định bằng root ARN của tài khoản. Để biết hướng dẫn về attachment, xem [Create, modify, and delete a network function attachment of type Gateway Load Balancer](https://docs.aws.amazon.com/vpc/latest/tgw/manage-nf-attachment-gwlb.html).

```bash
aws ec2 modify-vpc-endpoint-service-permissions \
    --service-id service-id \
    --permission-type transit-gateway-attachment \
    --add-allowed-principals arn:aws:iam::account-id:root
```

**💡 Giải thích thêm**

- Có **hai lớp kiểm soát**: *quyền* (ai được phép gửi connection request) và *chấp nhận* (request nào được duyệt). Mở toang cả hai thì load balancer coi như công khai.
- Gỡ quyền **không cắt** các kết nối đã được chấp nhận.

---

<a id="accept-reject-connection-requests"></a>

## 2. Chấp nhận hoặc từ chối connection request

**📘 Theo docs AWS**

Kết hợp giữa quyền và thiết lập chấp nhận giúp bạn kiểm soát service consumer (AWS principal) nào truy cập được endpoint service. Ví dụ, bạn có thể cấp quyền cho các principal cụ thể mà bạn tin cậy và tự động chấp nhận mọi connection request, hoặc cấp quyền cho một nhóm principal rộng hơn và chấp nhận thủ công các connection request cụ thể mà bạn tin cậy.

Bạn có thể cấu hình endpoint service tự động chấp nhận connection request. Nếu không, bạn phải chấp nhận hoặc từ chối chúng thủ công. Nếu bạn không chấp nhận một connection request, service consumer không truy cập được endpoint service.

Nếu bạn cấp cho tất cả mọi người quyền truy cập endpoint service và cấu hình endpoint service chấp nhận mọi request, load balancer của bạn sẽ là công khai, kể cả khi nó không có địa chỉ IP public.

Bạn có thể nhận thông báo khi một connection request được chấp nhận hoặc bị từ chối. Để biết thêm thông tin, xem [Receive alerts for endpoint service events](05-04-create-notification-endpoint-service.md).

**Để sửa thiết lập chấp nhận bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Modify endpoint acceptance setting**.
1. Chọn hoặc bỏ chọn **Acceptance required**.
1. Chọn **Save changes**.

**Để sửa thiết lập chấp nhận bằng command line**

- [modify-vpc-endpoint-service-configuration](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint-service-configuration.html) (AWS CLI)
- [Edit-EC2VpcEndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)

**Để chấp nhận hoặc từ chối connection request bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Từ tab **Endpoint connections**, chọn endpoint connection.
1. Để chấp nhận connection request, chọn **Actions**, **Accept endpoint connection request**. Khi được yêu cầu xác nhận, nhập **accept** rồi chọn **Accept**.
1. Để từ chối connection request, chọn **Actions**, **Reject endpoint connection request**. Khi được yêu cầu xác nhận, nhập **reject** rồi chọn **Reject**.

**Để chấp nhận hoặc từ chối connection request bằng command line**

- [accept-vpc-endpoint-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/accept-vpc-endpoint-connections.html) hoặc [reject-vpc-endpoint-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/reject-vpc-endpoint-connections.html) (AWS CLI)
- [Approve-EC2EndpointConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Approve-EC2EndpointConnection.html) hoặc [Deny-EC2EndpointConnection](https://docs.aws.amazon.com/powershell/latest/reference/items/Deny-EC2EndpointConnection.html) (AWS Tools for Windows PowerShell)

**Connection request từ transit gateway network function attachment**

Một hoặc nhiều request từ một network function attachment loại Gateway Load Balancer xuất hiện ở tab **Endpoint connections** của endpoint service và được nhận diện bằng transit gateway attachment ID. Nếu endpoint service yêu cầu chấp nhận, dùng quy trình ở trên để chấp nhận hoặc từ chối mọi request đang chờ của attachment. Không cần làm gì khi đã bật tự động chấp nhận.

Với command line, dùng [accept-vpc-endpoint-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/accept-vpc-endpoint-connections.html) hoặc [reject-vpc-endpoint-connections](https://docs.aws.amazon.com/cli/latest/reference/ec2/reject-vpc-endpoint-connections.html) với `--service-id` và `--transit-gateway-attachment-ids` thay cho `--vpc-endpoint-ids`. Để biết thêm thông tin, xem [Accept or reject an AWS Transit Gateway network function attachment](https://docs.aws.amazon.com/vpc/latest/tgw/accept-reject-firewall-attachment.html).

```bash
aws ec2 accept-vpc-endpoint-connections \
  --service-id service-id \
  --transit-gateway-attachment-ids transit-gateway-attachment-id
```

```bash
aws ec2 reject-vpc-endpoint-connections \
  --service-id service-id \
  --transit-gateway-attachment-ids transit-gateway-attachment-id
```

---

<a id="associate-load-balancer"></a>

## 3. Quản lý load balancer

**📘 Theo docs AWS**

Bạn có thể quản lý các load balancer liên kết với endpoint service. Bạn không thể hủy liên kết một load balancer nếu có endpoint đang kết nối tới endpoint service.

Nếu bạn bật thêm một Availability Zone cho load balancer, Availability Zone đó sẽ xuất hiện dưới tab **Load Balancers** ở trang **Endpoint services**. Tuy nhiên, nó sẽ không được bật cho endpoint service, cũng không được liệt kê ở tab **Details** của endpoint service trên AWS Management Console. Bạn cần bật endpoint service cho Availability Zone mới.

Có thể mất vài phút để Availability Zone của load balancer sẵn sàng cho endpoint service. Nếu bạn dùng tự động hóa, AWS khuyến nghị thêm một khoảng chờ vào quy trình tự động hóa trước khi bật endpoint service cho Availability Zone mới.

**Để quản lý load balancer của endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Associate or disassociate load balancers**.
1. Thay đổi cấu hình endpoint service khi cần. Ví dụ:
   - Chọn checkbox của một load balancer để liên kết nó với endpoint service.
   - Bỏ chọn checkbox của một load balancer để hủy liên kết nó khỏi endpoint service. Bạn phải giữ ít nhất một load balancer được chọn.
1. Chọn **Save changes**.

   Endpoint service sẽ được bật cho mọi Availability Zone mới bạn đã thêm vào load balancer. Availability Zone mới được liệt kê dưới tab **Load Balancers** và tab **Details** của endpoint service.

Sau khi bạn bật một Availability Zone cho endpoint service, service consumer có thể thêm một subnet từ Availability Zone đó vào interface VPC endpoint của họ.

**Để quản lý load balancer của endpoint service bằng command line**

- [modify-vpc-endpoint-service-configuration](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint-service-configuration.html) (AWS CLI)
- [Edit-EC2VpcEndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)

Để bật endpoint service ở một Availability Zone vừa được bật cho load balancer, chỉ cần gọi lệnh với ID của endpoint service.

**💡 Giải thích thêm**

- Thêm AZ cần **hai bước**: bật AZ cho load balancer, rồi bật AZ đó cho endpoint service (bằng **Save changes** hoặc gọi lệnh). Làm bước đầu thôi thì consumer chưa dùng được AZ mới.

---

<a id="associate-private-dns-name"></a>

## 4. Liên kết private DNS name

**📘 Theo docs AWS**

Bạn có thể liên kết một private DNS name với endpoint service. Sau khi liên kết một private DNS name, bạn phải cập nhật mục của domain trên DNS server của mình. Trước khi service consumer dùng được private DNS name, service provider phải xác minh rằng họ sở hữu domain. Để biết thêm thông tin, xem [Manage DNS names](05-03-manage-dns-names.md).

**Để sửa private DNS name của endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Modify private DNS name**.
1. Chọn **Associate a private DNS name with the service** rồi nhập private DNS name.
   - Tên miền phải dùng chữ thường.
   - Bạn có thể dùng wildcard trong tên miền (ví dụ, **\*.myexampleservice.com**).
1. Chọn **Save changes**.
1. Private DNS name sẵn sàng cho service consumer dùng khi trạng thái xác minh là **verified**. Nếu trạng thái xác minh thay đổi, các connection request mới bị từ chối nhưng các kết nối hiện có không bị ảnh hưởng.

**Để sửa private DNS name của endpoint service bằng command line**

- [modify-vpc-endpoint-service-configuration](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint-service-configuration.html) (AWS CLI)
- [Edit-EC2VpcEndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)

**Để khởi tạo quy trình xác minh domain bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Verify domain ownership for private DNS name**.
1. Khi được yêu cầu xác nhận, nhập **verify** rồi chọn **Verify**.

**Để khởi tạo quy trình xác minh domain bằng command line**

- [start-vpc-endpoint-service-private-dns-verification](https://docs.aws.amazon.com/cli/latest/reference/ec2/start-vpc-endpoint-service-private-dns-verification.html) (AWS CLI)
- [Start-EC2VpcEndpointServicePrivateDnsVerification](https://docs.aws.amazon.com/powershell/latest/reference/items/Start-EC2VpcEndpointServicePrivateDnsVerification.html) (AWS Tools for Windows PowerShell)

---

<a id="manage-supported-regions"></a>

## 5. Sửa các Region được hỗ trợ

**📘 Theo docs AWS**

Bạn có thể sửa tập Region được hỗ trợ của endpoint service. Trước khi thêm được một opt-in Region, bạn phải opt in. Bạn không thể gỡ Region host endpoint service.

Sau khi bạn gỡ một Region, service consumer không thể tạo endpoint mới chỉ định nó làm service Region. Việc gỡ một Region không ảnh hưởng tới các endpoint hiện có chỉ định nó làm service Region. Khi gỡ một Region, AWS khuyến nghị từ chối mọi endpoint connection hiện có từ Region đó.

**Để sửa các Region được hỗ trợ của endpoint service**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn endpoint service.
1. Chọn **Actions**, **Modify supported Regions**.
1. Chọn và bỏ chọn các Region khi cần.
1. Chọn **Save changes**.

---

<a id="supported-ip-address-types"></a>

## 6. Sửa các IP address type được hỗ trợ

**📘 Theo docs AWS**

Bạn có thể thay đổi các IP address type mà endpoint service hỗ trợ.

**Lưu ý**

**Lưu ý khi thay đổi**

Để endpoint service chấp nhận được request IPv6, các Network Load Balancer của nó phải dùng IP address type dualstack. Các target không cần hỗ trợ lưu lượng IPv6. Để biết thêm thông tin, xem [IP address type](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/network-load-balancers.html#ip-address-type) trong *User Guide for Network Load Balancers*.

**Để sửa các IP address type được hỗ trợ bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn VPC endpoint service.
1. Chọn **Actions**, **Modify supported IP address types**.
1. Với **Supported IP address types**, làm một trong các việc sau:
   - Chọn **IPv4** – Cho phép endpoint service chấp nhận request IPv4.
   - Chọn **IPv6** – Cho phép endpoint service chấp nhận request IPv6.
   - Chọn **IPv4** và **IPv6** – Cho phép endpoint service chấp nhận cả request IPv4 và IPv6.
1. Chọn **Save changes**.

**Để sửa các IP address type được hỗ trợ bằng command line**

- [modify-vpc-endpoint-service-configuration](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint-service-configuration.html) (AWS CLI)
- [Edit-EC2VpcEndpointServiceConfiguration](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpointServiceConfiguration.html) (AWS Tools for Windows PowerShell)

---

<a id="add-remove-endpoint-service-tags"></a>

## 7. Quản lý tag

**📘 Theo docs AWS**

Bạn có thể gắn tag cho tài nguyên để dễ nhận diện hoặc phân loại chúng theo nhu cầu của tổ chức.

**Để quản lý tag của endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn VPC endpoint service.
1. Chọn **Actions**, **Manage tags**.
1. Với mỗi tag cần thêm, chọn **Add new tag** rồi nhập tag key và tag value.
1. Để gỡ một tag, chọn **Remove** ở bên phải tag key và value.
1. Chọn **Save**.

**Để quản lý tag của các endpoint connection bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn VPC endpoint service rồi chọn tab **Endpoint connections**.
1. Chọn endpoint connection rồi chọn **Actions**, **Manage tags**.
1. Với mỗi tag cần thêm, chọn **Add new tag** rồi nhập tag key và tag value.
1. Để gỡ một tag, chọn **Remove** ở bên phải tag key và value.
1. Chọn **Save**.

**Để quản lý tag của các quyền endpoint service bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoint services**.
1. Chọn VPC endpoint service rồi chọn tab **Allow principals**.
1. Chọn principal rồi chọn **Actions**, **Manage tags**.
1. Với mỗi tag cần thêm, chọn **Add new tag** rồi nhập tag key và tag value.
1. Để gỡ một tag, chọn **Remove** ở bên phải tag key và value.
1. Chọn **Save**.

**Để thêm và gỡ tag bằng command line**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) và [delete-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) và [Remove-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2Tag.html) (AWS Tools for Windows PowerShell)
