# Capacity providers

> Nguồn: **AWS Lambda Developer Guide — Capacity providers**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-capacity-providers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu capacity provider như ranh giới bảo mật](#1-hiểu-capacity-provider-như-ranh-giới-bảo-mật)
2. [Tạo một capacity provider](#2-tạo-một-capacity-provider)
   - [2.1. Tham số bắt buộc](#21-tham-số-bắt-buộc)
   - [2.2. Tham số không bắt buộc](#22-tham-số-không-bắt-buộc)
3. [Quản lý capacity provider](#3-quản-lý-capacity-provider)
   - [3.1. Cập nhật một capacity provider](#31-cập-nhật-một-capacity-provider)
   - [3.2. Xóa một capacity provider](#32-xóa-một-capacity-provider)
   - [3.3. Xem chi tiết capacity provider](#33-xem-chi-tiết-capacity-provider)
4. [Trạng thái của capacity provider](#4-trạng-thái-của-capacity-provider)
5. [Quota](#5-quota)
6. [Best practice](#6-best-practice)
7. [Bước tiếp theo](#7-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một capacity provider là nền tảng để chạy Lambda Managed Instances. Nó đóng vai trò ranh giới bảo mật cho các Lambda Event Function của bạn và định nghĩa các tài nguyên compute mà Lambda cấp phát và quản lý thay bạn.

Khi tạo một capacity provider, bạn chỉ định:

- **Cấu hình VPC** - Các subnet và security group nơi instance chạy
- **Quyền** - Các IAM role để Lambda quản lý EC2 resource
- **Yêu cầu về instance** (không bắt buộc) - Kiến trúc và [instance type](https://aws.amazon.com/lambda/pricing/#:~:text=EPU%20pricing%20applies.-,Management%20Fees,-Pricing%20Example%3A%20High) mong muốn
- **Cấu hình scaling** (không bắt buộc) - Cách Lambda scale các instance của bạn

## 1. Hiểu capacity provider như ranh giới bảo mật

**📘 Theo docs AWS**

Capacity provider đóng vai trò ranh giới bảo mật cho các Lambda function trong VPC của bạn, thay cho việc cô lập bằng Firecracker. Function thực thi trong container bên trong instance, nhưng khác với Firecracker MicroVM, container không cô lập bảo mật mạnh giữa các function.

**Các khái niệm bảo mật chính:**

- **Capacity Provider:** Ranh giới bảo mật định nghĩa mức tin cậy cho các Lambda function
- **Cô lập bằng container:** Container KHÔNG phải là thứ đảm bảo bảo mật - đừng dựa vào chúng để bảo mật giữa các workload không tin cậy nhau
- **Tách biệt theo mức tin cậy:** Tách các workload không tin cậy lẫn nhau bằng cách dùng các capacity provider khác nhau

**💡 Giải thích thêm**

Quy tắc áp dụng: nếu function A bị chiếm quyền mà bạn không muốn function B bị ảnh hưởng, hãy đặt A và B ở hai capacity provider khác nhau.

## 2. Tạo một capacity provider

**📘 Theo docs AWS**

Bạn có thể tạo một capacity provider bằng AWS CLI, AWS Management Console hoặc AWS SDK.

**Dùng AWS CLI:**

```bash
aws lambda create-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --vpc-config SubnetIds=subnet-12345,subnet-67890,subnet-11111,SecurityGroupIds=sg-12345 \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::123456789012:role/MyOperatorRole \
  --instance-requirements Architectures=x86_64 \
  --capacity-provider-scaling-config ScalingMode=Auto
```

### 2.1. Tham số bắt buộc

**📘 Theo docs AWS**

**CapacityProviderName**

- Tên duy nhất cho capacity provider
- Phải là duy nhất trong AWS account của bạn

**VpcConfig**

- **SubnetIds** (bắt buộc): Ít nhất một subnet, tối đa 16. Dùng các subnet ở nhiều Availability Zone để tăng khả năng chống chịu
- **SecurityGroupIds** (không bắt buộc): Các security group cho instance. Mặc định là security group mặc định của VPC nếu không chỉ định

**PermissionsConfig**

- **CapacityProviderOperatorRoleArn** (bắt buộc): IAM role cho phép Lambda quản lý EC2 resource trong capacity provider

### 2.2. Tham số không bắt buộc

**📘 Theo docs AWS**

**InstanceRequirements**

Chỉ định kiến trúc và [instance type](https://aws.amazon.com/lambda/pricing/#:~:text=EPU%20pricing%20applies.-,Management%20Fees,-Pricing%20Example%3A%20High) cho capacity provider:

- **Architectures**: Chọn `x86_64` hoặc `arm64`. Mặc định là `x86_64`
- **AllowedInstanceTypes**: Chỉ định các instance type hoặc cả họ instance được phép. Bạn có thể dùng ký tự đại diện (`*`) để khớp các kích thước instance trong một họ instance type cụ thể. Ký tự đại diện chỉ áp dụng cho phần kích thước (sau dấu chấm). Ví dụ:
  - `m5.8xlarge` — Khớp đúng instance type đó
  - `c6i.*` — Khớp mọi kích thước trong họ `C6i` (`c6i.xlarge`, `c6i.2xlarge`, `c6i.4xlarge`, v.v.)

  Không hỗ trợ ký tự đại diện cho họ hoặc thế hệ instance. Ví dụ, `c5*.*`, `r*` và `*3*` không phải là pattern hợp lệ với Lambda Managed Instances.
- **ExcludedInstanceTypes**: Chỉ định các instance type cần loại trừ, dùng cùng định dạng như AllowedInstanceTypes. Bạn chỉ có thể chỉ định một trong hai AllowedInstanceTypes hoặc ExcludedInstanceTypes.

Mặc định, Lambda chọn các instance type tối ưu cho workload của bạn. Chúng tôi khuyến nghị để Lambda Managed Instances chọn instance type thay bạn, vì hạn chế số instance type có thể dùng có thể làm giảm tính sẵn sàng.

**CapacityProviderScalingConfig**

Cấu hình cách Lambda scale các instance của bạn:

- **ScalingMode**: Đặt là `Auto` để scale tự động hoặc `Manual` để kiểm soát thủ công. Mặc định là `Auto`
- **MaxVCpuCount**: Số vCPU tối đa cho capacity provider. Mặc định là 400.
- **ScalingPolicies**: Định nghĩa các target tracking scaling policy cho mức sử dụng CPU và bộ nhớ

**KmsKeyArn**

Chỉ định một AWS KMS key để mã hóa EBS. Mặc định là AWS managed key nếu không chỉ định.

**Tags**

Thêm tag để tổ chức và quản lý các capacity provider.

**PropagateTags**

Cấu hình tag propagation để tự động áp dụng tag cho các managed resource (Amazon EC2 instance, Amazon EBS volume và ENI) do capacity provider khởi chạy. Dùng tag propagation để thực thi việc phân bổ chi phí, SCP và các yêu cầu tuân thủ. Để biết thêm thông tin, xem [Tag propagation](03-15-02-02-lambda-managed-instances-tag-propagation.md).

**💡 Giải thích thêm**

`MaxVCpuCount` là trần chi phí của capacity provider. Mặc định 400 vCPU là khá lớn cho môi trường thử nghiệm, nên hãy đặt con số nhỏ hơn khi học.

## 3. Quản lý capacity provider

### 3.1. Cập nhật một capacity provider

**📘 Theo docs AWS**

Bạn có thể cập nhật một số thuộc tính của capacity provider bằng API `UpdateCapacityProvider`.

```bash
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --capacity-provider-scaling-config ScalingMode=Auto
```

### 3.2. Xóa một capacity provider

**📘 Theo docs AWS**

Bạn có thể xóa một capacity provider khi không còn cần nữa bằng API `DeleteCapacityProvider`.

```bash
aws lambda delete-capacity-provider \
  --capacity-provider-name my-capacity-provider
```

**Lưu ý:** Bạn không thể xóa một capacity provider còn phiên bản function gắn vào nó.

### 3.3. Xem chi tiết capacity provider

**📘 Theo docs AWS**

Lấy thông tin về một capacity provider bằng API `GetCapacityProvider`.

```bash
aws lambda get-capacity-provider \
  --capacity-provider-name my-capacity-provider
```

## 4. Trạng thái của capacity provider

**📘 Theo docs AWS**

Một capacity provider có thể ở một trong các trạng thái sau:

- **Pending**: Capacity provider đang được tạo
- **Active**: Capacity provider sẵn sàng để dùng
- **Failed**: Việc tạo capacity provider thất bại
- **Deleting**: Capacity provider đang bị xóa

## 5. Quota

**📘 Theo docs AWS**

- **Số capacity provider tối đa mỗi account**: 1.000
- **Số phiên bản function tối đa mỗi capacity provider**: 100 (không thể tăng)

## 6. Best practice

**📘 Theo docs AWS**

1. **Tách theo mức tin cậy**: Tạo các capacity provider khác nhau cho các workload có yêu cầu bảo mật khác nhau
2. **Dùng tên có tính mô tả**: Đặt tên capacity provider để thể hiện rõ mục đích sử dụng và mức tin cậy (ví dụ, `production-trusted`, `dev-sandbox`).
3. **Dùng nhiều Availability Zone**: Chỉ định subnet ở nhiều AZ để có tính sẵn sàng cao
4. **Để Lambda chọn instance type**: Trừ khi bạn có yêu cầu phần cứng cụ thể, hãy để Lambda chọn instance type tối ưu cho tính sẵn sàng
5. **Giám sát việc sử dụng**: Dùng AWS CloudTrail để giám sát việc gán capacity provider và các pattern truy cập

## 7. Bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Hiểu về [bảo mật và quyền cho Lambda Managed Instances](03-15-02-04-lambda-managed-instances-security.md)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
