# Work with NAT gateways

> Nguồn: **Amazon VPC User Guide — Work with NAT gateways**
> <https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-working-with.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát việc sử dụng NAT gateway](#1-kiểm-soát-việc-sử-dụng-nat-gateway)
2. [Tạo NAT gateway](#2-tạo-nat-gateway)
3. [Sửa liên kết địa chỉ IP phụ](#3-sửa-liên-kết-địa-chỉ-ip-phụ)
4. [Gắn tag cho NAT gateway](#4-gắn-tag-cho-nat-gateway)
5. [Xóa NAT gateway](#5-xóa-nat-gateway)
6. [Tổng quan dòng lệnh](#6-tổng-quan-dòng-lệnh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Amazon VPC console để tạo và quản lý các NAT gateway.

---

<a id="nat-gateway-iam"></a>

## 1. Kiểm soát việc sử dụng NAT gateway

**📘 Theo docs AWS**

Theo mặc định, user không có quyền làm việc với NAT gateway. Bạn có thể tạo một IAM role có gắn policy cấp quyền cho user tạo, mô tả và xóa NAT gateway. Để biết thêm thông tin, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md).

---

<a id="nat-gateway-creating"></a>

## 2. Tạo NAT gateway

**📘 Theo docs AWS**

Dùng quy trình sau để tạo NAT gateway.

**Các quota liên quan**

- Bạn sẽ không tạo được public NAT gateway nếu đã dùng hết số địa chỉ Elastic IP cấp cho tài khoản. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).
- Bạn có thể gán tối đa 8 địa chỉ private IPv4 cho private NAT gateway. Giới hạn này không điều chỉnh được.
- Theo mặc định, bạn chỉ được liên kết 2 địa chỉ Elastic IP với public NAT gateway. Bạn có thể tăng giới hạn này bằng cách yêu cầu điều chỉnh quota. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).

**Tạo NAT gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **NAT gateways**.
1. Chọn **Create NAT gateway**.
1. (Tùy chọn) Chỉ định tên cho NAT gateway. Việc này tạo một tag có key là **Name** và value là tên bạn chỉ định.
1. Chọn subnet để tạo NAT gateway trong đó.
1. Với **Connectivity type**, giữ lựa chọn mặc định **Public** để tạo public NAT gateway, hoặc chọn **Private** để tạo private NAT gateway. Để biết thêm về khác biệt giữa public và private NAT gateway, xem [NAT gateways](07-03-01-00-vpc-nat-gateway.md).
1. Nếu chọn **Public**, làm như sau; nếu không, chuyển tới bước 8:
   1. Chọn một **Elastic IP allocation ID** để gán địa chỉ Elastic IP cho NAT gateway, hoặc chọn **Allocate Elastic IP** để tự động cấp phát một địa chỉ cho public NAT gateway. Theo mặc định, bạn chỉ được liên kết 2 địa chỉ Elastic IP với public NAT gateway. Bạn có thể tăng giới hạn này bằng cách yêu cầu điều chỉnh quota. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).

      > **Quan trọng**
      >
      > Khi bạn gán địa chỉ Elastic IP cho public NAT gateway, network border group của EIP phải khớp với network border group của Availability Zone (AZ) mà bạn khởi chạy public NAT gateway vào. Nếu không giống nhau, NAT gateway sẽ không khởi chạy được. Bạn có thể xem network border group của AZ của subnet trong phần chi tiết subnet. Tương tự, bạn có thể xem network border group của một EIP trong phần chi tiết của địa chỉ EIP. Để biết thêm thông tin, xem [1. Allocate an Elastic IP address](07-04-02-WorkWithEIPs.md#allocate-eip).
   1. (Tùy chọn) Chọn **Additional settings** và, ở **Private IP address - optional**, nhập một địa chỉ private IPv4 cho NAT gateway. Nếu bạn không nhập, AWS sẽ tự động gán ngẫu nhiên một địa chỉ private IPv4 từ subnet chứa NAT gateway.
   1. Chuyển tới bước 11.
1. Nếu chọn **Private**, với **Additional settings**, **Private IPv4 address assigning method**, chọn một trong các mục sau:
   - **Auto-assign**: AWS chọn địa chỉ private IPv4 chính cho NAT gateway. Với **Number of auto-assigned private IPv4 addresses**, bạn có thể tùy chọn chỉ định số địa chỉ private IPv4 phụ cho NAT gateway. AWS chọn ngẫu nhiên các địa chỉ IP này từ subnet của NAT gateway.
   - **Custom**: Với **Primary private IPv4 address**, chọn địa chỉ private IPv4 chính cho NAT gateway. Với **Secondary private IPv4 addresses**, bạn có thể tùy chọn chỉ định tối đa 7 địa chỉ private IPv4 phụ cho NAT gateway.
1. Nếu đã chọn **Custom** ở Bước 8, bỏ qua bước này. Nếu đã chọn **Auto-assign**, ở **Number of auto-assigned private IP addresses**, chọn số địa chỉ IPv4 phụ bạn muốn AWS gán cho private NAT gateway này. Bạn có thể chọn tối đa 7 địa chỉ IPv4.

   > **Lưu ý**
   >
   > Địa chỉ IPv4 phụ là tùy chọn, và nên được gán hoặc cấp phát khi workload dùng NAT gateway vượt quá 55,000 kết nối đồng thời tới một đích duy nhất (cùng IP đích, cổng đích và giao thức). Địa chỉ IPv4 phụ làm tăng số cổng khả dụng, nhờ đó tăng giới hạn số kết nối đồng thời mà workload có thể thiết lập bằng NAT gateway.
1. Nếu đã chọn **Auto-assign** ở Bước 9, bỏ qua bước này. Nếu đã chọn **Custom**, làm như sau:
   1. Ở **Primary private IPv4 address**, nhập một địa chỉ private IPv4.
   1. Ở **Secondary private IPv4 address**, nhập tối đa 7 địa chỉ private IPv4 phụ.
1. (Tùy chọn) Để thêm tag vào NAT gateway, chọn **Add new tag** rồi nhập tên key và value. Bạn có thể thêm tối đa 50 tag.
1. Chọn **Create a NAT gateway**.
1. Trạng thái ban đầu của NAT gateway là `Pending`. Sau khi trạng thái chuyển thành `Available`, NAT gateway sẵn sàng để bạn dùng. Nhớ cập nhật các route table khi cần. Để xem ví dụ, xem [NAT gateway use cases](07-03-01-04-nat-gateway-scenarios.md).

Nếu trạng thái của NAT gateway chuyển thành `Failed`, đã có lỗi trong quá trình tạo. Để biết thêm thông tin, xem [NAT gateway creation fails](07-03-01-08-nat-gateway-troubleshooting.md#nat-gateway-troubleshooting-failed).

---

<a id="nat-gateway-edit-secondary"></a>

## 3. Sửa liên kết địa chỉ IP phụ

**📘 Theo docs AWS**

Mỗi địa chỉ IPv4 hỗ trợ tối đa 55,000 kết nối đồng thời tới mỗi đích duy nhất. Một đích duy nhất được xác định bằng tổ hợp duy nhất của địa chỉ IP đích, cổng đích và giao thức (TCP/UDP/ICMP). Bạn có thể tăng giới hạn này bằng cách liên kết tối đa 8 địa chỉ IPv4 với NAT gateway (1 địa chỉ IPv4 chính và 7 địa chỉ IPv4 phụ). Theo mặc định, bạn chỉ được liên kết 2 địa chỉ Elastic IP với public NAT gateway. Bạn có thể tăng giới hạn này bằng cách yêu cầu điều chỉnh quota. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).

Bạn có thể dùng các [NAT gateway CloudWatch metric](07-03-01-07-01-metrics-dimensions-nat-gateway.md) *ErrorPortAllocation* và *PacketsDropCount* để xác định NAT gateway có đang sinh lỗi cấp phát cổng hay loại bỏ gói tin không. Để giải quyết vấn đề này, thêm các địa chỉ IPv4 phụ vào NAT gateway.

**Các điểm cần cân nhắc**

- Bạn có thể thêm địa chỉ private IPv4 phụ khi tạo private NAT gateway, hoặc sau khi tạo bằng quy trình trong phần này. Bạn chỉ có thể thêm địa chỉ Elastic IP vào public NAT gateway sau khi đã tạo NAT gateway, bằng quy trình trong phần này.
- NAT gateway có thể có tối đa 8 địa chỉ IPv4 liên kết (1 địa chỉ IPv4 chính và 7 địa chỉ IPv4 phụ). Bạn có thể gán tối đa 8 địa chỉ private IPv4 cho private NAT gateway. Theo mặc định, bạn chỉ được liên kết 2 địa chỉ Elastic IP với public NAT gateway. Bạn có thể tăng giới hạn này bằng cách yêu cầu điều chỉnh quota. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).

**Sửa liên kết địa chỉ IPv4 phụ**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **NAT gateways**.
1. Chọn NAT gateway có liên kết địa chỉ IPv4 phụ cần sửa.
1. Chọn **Actions**, rồi chọn **Edit secondary IP address associations**.
1. Nếu bạn đang sửa liên kết địa chỉ IPv4 phụ của private NAT gateway, ở **Action**, chọn **Assign new IPv4 addresses** hoặc **Unassign existing IPv4 addresses**. Nếu bạn đang sửa liên kết địa chỉ IPv4 phụ của public NAT gateway, ở **Action**, chọn **Associate new IPv4 addresses** hoặc **Disassociate existing IPv4 addresses**.
1. Làm một trong các việc sau:
   - Nếu chọn gán hoặc liên kết địa chỉ IPv4 mới, làm như sau:
     1. Bước này là bắt buộc. Bạn phải chọn một địa chỉ private IPv4. Chọn **Private IPv4 address assigning method**:
        - **Auto-assign**: AWS tự động chọn địa chỉ private IPv4 chính, và bạn chọn có muốn AWS gán tối đa 7 địa chỉ private IPv4 phụ cho NAT gateway hay không. AWS tự động chọn và gán chúng ngẫu nhiên từ subnet chứa NAT gateway.
        - **Custom**: Chọn địa chỉ private IPv4 chính và tối đa 7 địa chỉ private IPv4 phụ để gán cho NAT gateway.
     1. Ở **Elastic IP allocation ID**, chọn một địa chỉ Elastic IP để thêm cùng với một địa chỉ IPv4 phụ. Bước này là bắt buộc. Bạn phải chọn một địa chỉ Elastic IP cùng với một địa chỉ private IPv4. Nếu đã chọn **Custom** cho **Private IP address assigning method**, bạn còn phải nhập một địa chỉ private IPv4 cho mỗi địa chỉ Elastic IP thêm vào.

        > **Quan trọng**
        >
        > Khi bạn gán một EIP phụ cho public NAT gateway, network border group của EIP phải khớp với network border group của Availability Zone (AZ) chứa public NAT gateway. Nếu không giống nhau, EIP sẽ không gán được. Bạn có thể xem network border group của AZ của subnet trong phần chi tiết subnet. Tương tự, bạn có thể xem network border group của một EIP trong phần chi tiết của địa chỉ EIP. Để biết thêm thông tin, xem [1. Allocate an Elastic IP address](07-04-02-WorkWithEIPs.md#allocate-eip).

     NAT gateway có thể có tối đa 8 địa chỉ IP liên kết. Nếu đây là public NAT gateway, có một giới hạn quota mặc định về địa chỉ Elastic IP cho mỗi Region. Để biết thêm thông tin, xem [Elastic IP addresses](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-limits-eips).
   - Nếu chọn bỏ gán hoặc hủy liên kết địa chỉ IPv4, làm như sau:
     1. Ở **Existing secondary IP address to unassign**, chọn các địa chỉ IP phụ muốn bỏ gán.
     1. (Tùy chọn) Ở **Connection drain duration**, nhập thời gian chờ tối đa (tính bằng giây) trước khi buộc giải phóng các địa chỉ IP nếu kết nối vẫn đang diễn ra. Nếu không nhập, giá trị mặc định là 350 giây.
1. Chọn **Save changes**.

Nếu trạng thái của NAT gateway chuyển thành `Failed`, đã có lỗi trong quá trình tạo. Để biết thêm thông tin, xem [NAT gateway creation fails](07-03-01-08-nat-gateway-troubleshooting.md#nat-gateway-troubleshooting-failed).

---

<a id="nat-gateway-tagging"></a>

## 4. Gắn tag cho NAT gateway

**📘 Theo docs AWS**

Bạn có thể gắn tag cho NAT gateway để dễ nhận biết hoặc phân loại nó theo nhu cầu của tổ chức. Để biết cách làm việc với tag, xem [Tagging your Amazon EC2 resources](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/Using_Tags.html) trong *Amazon EC2 User Guide*.

NAT gateway hỗ trợ cost allocation tag. Do đó, bạn cũng có thể dùng tag để sắp xếp hóa đơn AWS và phản ánh cơ cấu chi phí của riêng mình. Để biết thêm thông tin, xem [Using cost allocation tags](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/cost-alloc-tags.html) trong *AWS Billing User Guide*. Để biết thêm về cách thiết lập cost allocation report với tag, xem [Monthly cost allocation report](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/configurecostallocreport.html) trong *About AWS Account Billing*.

**Gắn tag cho NAT gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **NAT gateways**.
1. Chọn NAT gateway muốn gắn tag rồi chọn **Actions**. Sau đó chọn **Manage tags**.
1. Chọn **Add new tag**, rồi định nghĩa **Key** và **Value** cho tag. Bạn có thể thêm tối đa 50 tag.
1. Chọn **Save**.

---

<a id="nat-gateway-deleting"></a>

## 5. Xóa NAT gateway

**📘 Theo docs AWS**

Nếu không còn cần NAT gateway, bạn có thể xóa nó. Sau khi bạn xóa NAT gateway, mục của nó vẫn hiển thị trong Amazon VPC console khoảng một giờ, rồi tự động bị gỡ. Bạn không thể tự gỡ mục này.

Việc xóa NAT gateway hủy liên kết địa chỉ Elastic IP của nó, nhưng không giải phóng địa chỉ đó khỏi tài khoản. Nếu bạn xóa NAT gateway, các route của NAT gateway vẫn ở trạng thái `blackhole` cho đến khi bạn xóa hoặc cập nhật các route đó.

**Xóa NAT gateway**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **NAT gateways**.
1. Chọn nút radio của NAT gateway, rồi chọn **Actions**, **Delete NAT gateway**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.
1. Nếu không còn cần địa chỉ Elastic IP đã liên kết với public NAT gateway, AWS khuyến nghị giải phóng nó. Để biết thêm thông tin, xem [5. Release an Elastic IP address](07-04-02-WorkWithEIPs.md#release-eip).

**💡 Giải thích thêm**

Xóa NAT gateway xong vẫn còn **hai việc phải tự dọn**: giải phóng Elastic IP, và xóa hoặc cập nhật các route `blackhole`.

---

<a id="nat-gateway-api-cli"></a>

## 6. Tổng quan dòng lệnh

**📘 Theo docs AWS**

Bạn có thể thực hiện các tác vụ mô tả trên trang này bằng dòng lệnh.

**Gán địa chỉ private IPv4 cho private NAT gateway**

- [assign-private-nat-gateway-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/assign-private-nat-gateway-address.html) (AWS CLI)
- [Register-EC2PrivateNatGatewayAddress](https://docs.aws.amazon.com/powershell/latest/reference/items/Register-EC2PrivateNatGatewayAddress.html) (AWS Tools for Windows PowerShell)

**Liên kết địa chỉ Elastic IP và địa chỉ private IPv4 với public NAT gateway**

- [associate-nat-gateway-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/associate-nat-gateway-address.html) (AWS CLI)
- [Register-EC2NatGatewayAddress](https://docs.aws.amazon.com/powershell/latest/reference/items/Register-EC2NatGatewayAddress.html) (AWS Tools for Windows PowerShell)

**Tạo NAT gateway**

- [create-nat-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-nat-gateway.html) (AWS CLI)
- [New-EC2NatGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2NatGateway.html) (AWS Tools for Windows PowerShell)

**Xóa NAT gateway**

- [delete-nat-gateway](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-nat-gateway.html) (AWS CLI)
- [Remove-EC2NatGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2NatGateway.html) (AWS Tools for Windows PowerShell)

**Mô tả NAT gateway**

- [describe-nat-gateways](https://docs.aws.amazon.com/cli/latest/reference/ec2/describe-nat-gateways.html) (AWS CLI)
- [Get-EC2NatGateway](https://docs.aws.amazon.com/powershell/latest/reference/items/Get-EC2NatGateway.html) (AWS Tools for Windows PowerShell)

**Hủy liên kết địa chỉ Elastic IP phụ khỏi public NAT gateway**

- [disassociate-nat-gateway-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/disassociate-nat-gateway-address.html) (AWS CLI)
- [Unregister-EC2NatGatewayAddress](https://docs.aws.amazon.com/powershell/latest/reference/items/Unregister-EC2NatGatewayAddress.html) (AWS Tools for Windows PowerShell)

**Gắn tag cho NAT gateway**

- [create-tags](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-tags.html) (AWS CLI)
- [New-EC2Tag](https://docs.aws.amazon.com/powershell/latest/reference/items/New-EC2Tag.html) (AWS Tools for Windows PowerShell)

**Bỏ gán địa chỉ IPv4 phụ khỏi private NAT gateway**

- [unassign-private-nat-gateway-address](https://docs.aws.amazon.com/cli/latest/reference/ec2/unassign-private-nat-gateway-address.html) (AWS CLI)
- [Unregister-EC2PrivateNatGatewayAddress](https://docs.aws.amazon.com/powershell/latest/reference/items/Unregister-EC2PrivateNatGatewayAddress.html) (AWS Tools for Windows PowerShell)
