# Access a resource through a resource VPC endpoint

> Nguồn: **AWS PrivateLink Guide — Access a resource through a resource VPC endpoint**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/use-resource-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo VPC resource endpoint](#2-tạo-vpc-resource-endpoint)
3. [Giám sát resource endpoint](#3-giám-sát-resource-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể truy cập một tài nguyên VPC như tên miền, địa chỉ IP hoặc database Amazon RDS bằng resource endpoint. Resource endpoint cung cấp quyền truy cập riêng tư tới một tài nguyên. Khi tạo resource endpoint, bạn chỉ định một resource configuration loại single, group hoặc ARN. Một resource endpoint chỉ liên kết được với một resource configuration. Resource configuration đó có thể đại diện cho một tài nguyên đơn lẻ hoặc một nhóm tài nguyên.

---

<a id="prerequisites-resource-endpoints"></a>

## 1. Điều kiện cần có

**📘 Theo docs AWS**

Để tạo resource endpoint, bạn phải đáp ứng các điều kiện sau.

- Bạn phải có một resource configuration do bạn tạo, hoặc do tài khoản khác tạo và share với bạn qua AWS RAM.
- Nếu một resource configuration được share với bạn từ tài khoản khác, bạn phải xem xét và chấp nhận resource share chứa resource configuration đó. Để biết thêm thông tin, xem [Accepting and rejecting invitations](https://docs.aws.amazon.com/ram/latest/userguide/working-with-shared-invitations.html) trong *AWS RAM User Guide*.

VPC Lattice không tạo resource endpoint nếu những điều sau đúng:

- Resource gateway nằm trong cùng VPC với resource endpoint.
- Với domain-name target:
  - DNS resolution được đặt là IN\_VPC trên resource gateway.
  - Tên miền tùy chỉnh hoặc group domain trùng với, hoặc là domain cấp cao hơn của, domain-name target.

---

<a id="create-resource-endpoint-aws"></a>

## 2. Tạo VPC resource endpoint

**📘 Theo docs AWS**

Dùng quy trình sau để tạo VPC resource endpoint. Sau khi tạo resource endpoint, bạn có thể sửa security group, thiết lập private DNS hoặc tag của nó.

**Để tạo VPC resource endpoint**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Bạn có thể chỉ định một tên để dễ tìm và quản lý endpoint.
1. Với **Type**, chọn **Resources**.
1. Với **Resource configurations**, chọn resource configuration.
1. Với **Network settings**, chọn VPC mà từ đó bạn sẽ truy cập tài nguyên.
1. Nếu bạn muốn cấu hình hỗ trợ private DNS cho resource configuration, chọn **Additional settings**, **Enable DNS name**. Để dùng tính năng này, đảm bảo các thuộc tính **Enable DNS hostnames** và **Enable DNS support** đã được bật cho VPC. Để biết thêm thông tin, xem [Custom domain names for resource consumers](../10%20-%20Resource%20configuration/10-00-resource-configuration.md#custom-domain-name-resource-consumers).
1. Với **Subnets**, chọn một subnet để tạo endpoint network interface.

   Trong môi trường production, để có tính sẵn sàng cao và khả năng phục hồi, AWS khuyến nghị cấu hình ít nhất hai Availability Zone cho mỗi VPC endpoint.
1. Với **Security groups**, chọn một security group.

   Nếu bạn không chỉ định security group, AWS liên kết default security group của VPC.
1. Chọn **Create endpoint**.

**Để tạo resource endpoint bằng command line**

- [create-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-vpc-endpoint.html) (AWS CLI)
- [New-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="monitor-resource-endpoint"></a>

## 3. Giám sát resource endpoint

**📘 Theo docs AWS**

Amazon VPC Lattice publish các Amazon CloudWatch metric của resource endpoint vào namespace `AWS/VpcLattice`, dùng dimension `VPC Endpoint Id`. Các metric gồm số byte được xử lý, số packet bị drop, số flow mới và flow đang hoạt động, tính chung hoặc theo từng Availability Zone. Để biết thêm thông tin, xem [Resource endpoint and service-network endpoint metrics](../13%20-%20CloudWatch%20metrics/13-00-privatelink-cloudwatch-metrics.md#resource-endpoint-service-network-endpoint-metrics).
