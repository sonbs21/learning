# Manage associations for a VPC Lattice resource configuration

> Nguồn: **AWS PrivateLink Guide — Manage associations for a VPC Lattice resource configuration**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/resource-configuration-associations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quản lý service network resource association](#1-quản-lý-service-network-resource-association)
2. [Quản lý resource VPC endpoint association](#2-quản-lý-resource-vpc-endpoint-association)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các tài khoản consumer mà bạn share resource configuration, và các client trong tài khoản của bạn, có thể truy cập resource configuration trực tiếp bằng resource VPC endpoint hoặc qua service network endpoint. Do đó, resource configuration của bạn sẽ có các endpoint association và service network association.

---

<a id="resource-config-manage-sn-association"></a>

## 1. Quản lý service network resource association

**📘 Theo docs AWS**

Tạo hoặc xóa một service network association.

> **Lưu ý**
>
> Nếu bạn nhận được thông báo access-denied khi tạo association giữa service network và resource configuration, kiểm tra phiên bản AWS RAM policy của bạn và đảm bảo đó là version 2. Để biết thêm thông tin, xem [AWS RAM user guide](https://docs.aws.amazon.com/ram/latest/userguide/what-is.html).

**Để quản lý service-network association bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, dưới **PrivateLink and Lattice**, chọn **Resource configurations**.
1. Chọn tên của resource configuration để mở trang chi tiết của nó.
1. Chọn tab **Service network associations**.
1. Chọn **Create associations**.
1. Chọn một service network từ **VPC Lattice service networks**. Để tạo service network, chọn **Create a VPC Lattice network**.
1. (Tùy chọn) Để thêm tag, mở rộng **Service association tags**, chọn **Add new tag** rồi nhập tag key và tag value.
1. (Tùy chọn) Để bật private DNS name cho service network resource association này, chọn **enable private DNS name**. Để biết thêm thông tin, xem [Custom domain names for service network owners](10-00-resource-configuration.md#resource-configuration-custom-domain-name-service-network-owners).
1. Chọn **Save changes**.
1. Để xóa một association, chọn checkbox của association đó rồi chọn **Actions**, **Delete**. Khi được yêu cầu xác nhận, nhập **confirm** rồi chọn **Delete**.

**Để tạo service network association bằng AWS CLI**

Dùng lệnh [create-service-network-resource-association](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/vpc-lattice/create-service-network-resource-association.html).

**Để xóa service network association bằng AWS CLI**

Dùng lệnh [delete-service-network-resource-association](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/vpc-lattice/delete-service-network-resource-association.html).

---

<a id="resource-config-manage-ep-association"></a>

## 2. Quản lý resource VPC endpoint association

**📘 Theo docs AWS**

Các tài khoản consumer có quyền truy cập resource configuration của bạn, hoặc các client trong tài khoản của bạn, có thể truy cập resource configuration bằng resource VPC endpoint. Nếu resource configuration của bạn có tên miền tùy chỉnh, bạn có thể bật private DNS để cho phép VPC Lattice provision private hosted zone cho resource endpoint hoặc service network endpoint của bạn. Nhờ đó, client có thể curl trực tiếp tên miền để truy cập resource configuration. Để biết thêm thông tin, xem [Custom domain names for resource consumers](10-00-resource-configuration.md#custom-domain-name-resource-consumers).

**AWS Management Console**

1. Để tạo một endpoint association mới, tới **PrivateLink and Lattice** trong navigation pane bên trái rồi chọn **Endpoints**.
1. Chọn **Create endpoints**.
1. Chọn resource configuration bạn muốn kết nối tới VPC.
1. Chọn VPC, các subnet và security group.
1. (Tùy chọn) Để bật private DNS và cấu hình DNS option, chọn **Enable DNS name**.
1. (Tùy chọn) Để gắn tag cho VPC endpoint, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**.

**AWS CLI**

Lệnh [create-vpc-endpoint](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-vpc-endpoint.html) sau tạo một VPC endpoint dùng private DNS. Private DNS preference được đặt là `VERIFIED_DOMAINS_AND_SPECIFIED_DOMAINS` và các specified domain là `example.com` và `example.org`. VPC Lattice chỉ provision private hosted zone cho các domain đã xác minh và cho `example.com` và `example.org`.

```
aws ec2 create-vpc-endpoint \
  --vpc-endpoint-type Resource \
  --vpc-id vpc-111122223333aabbc \
  --subnet-ids subnet-0011aabbcc2233445 \
  --resource-configuration-arn arn:aws:vpc-lattice:us-west-2:111122223333:resourceconfiguration/rcfg-07129f3acded87625 \
  --private-dns-enabled \
  --dns-options '{"PrivateDnsPreference":"VERIFIED_DOMAINS_AND_SPECIFIED_DOMAINS","PrivateDnsSpecifiedDomains":["example.com","example.org"]}'
```

**Để tạo VPC endpoint association bằng AWS CLI**

Dùng lệnh [create-vpc-endpoint](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-vpc-endpoint.html).

**Để xóa VPC endpoint association bằng AWS CLI**

Dùng lệnh [delete-vpc-endpoint](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/delete-vpc-endpoint.html).

**💡 Giải thích thêm**

- Trang gốc ghi lệnh xóa là `delete-vpc-endpoint` (số ít). Các trang khác trong guide này dùng `delete-vpc-endpoints` (số nhiều).
