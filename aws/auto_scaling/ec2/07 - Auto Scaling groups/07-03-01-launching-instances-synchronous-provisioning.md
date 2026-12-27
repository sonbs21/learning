# Launching instances with synchronous provisioning

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Launching instances with synchronous provisioning**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/launching-instances-synchronous-provisioning.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và code block giữ nguyên (các giá trị như `my-asg`, `subnet-12345678`, `my-unique-token-123` là placeholder để bạn thay).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-03-00-launch-instances-synchronously.md](07-03-00-launch-instances-synchronously.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện tiên quyết](#1-điều-kiện-tiên-quyết)
2. [Launch instance bằng synchronous provisioning](#2-launch-instance-bằng-synchronous-provisioning)
3. [Xử lý lỗi launch và retry](#3-xử-lý-lỗi-launch-và-retry)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng API LaunchInstances để launch đồng bộ một số instance cụ thể trong Auto Scaling group. API launch instance ở Availability Zone hoặc subnet bạn chỉ định và lập tức trả về instance ID hoặc thông tin lỗi.

---

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Trước khi dùng API LaunchInstances, bạn phải có:

- Một Auto Scaling group dùng launch template (không hỗ trợ launch configuration)
- Quyền cho các IAM action sau:
  - `autoscaling:LaunchInstances`
  - `ec2:CreateFleet`
  - `ec2:DescribeLaunchTemplateVersions`

---

## 2. Launch instance bằng synchronous provisioning

**📘 Theo docs AWS**

Bạn có thể launch instance bằng synchronous provisioning qua AWS CLI.

### 2.1 AWS CLI

Để launch instance bằng synchronous provisioning:

```
aws autoscaling launch-instances \
        --auto-scaling-group-name group-name \
        --requested-capacity number \
        [--availability-zones zone-name] \
        [--subnet-ids subnet-id] \
        [--availability-zone-ids zone-id] \
        [--retry-strategy none|retry-with-group-configuration] \
        [--client-token token]
```

#### Ví dụ

**Launch instance ở một Availability Zone cụ thể**

```
aws autoscaling launch-instances \
        --auto-scaling-group-name my-asg \
        --requested-capacity 3 \
        --availability-zones us-east-1a \
        --retry-strategy retry-with-group-configuration
```

**Launch instance ở một subnet cụ thể**

```
aws autoscaling launch-instances \
        --auto-scaling-group-name my-asg \
        --requested-capacity 2 \
        --subnet-ids subnet-12345678 \
        --retry-strategy none \
        --client-token my-unique-token-123
```

#### Xử lý response

**Ví dụ response thành công:**

```
{
    "AutoScalingGroupName": "my-asg",
    "ClientToken": "my-unique-token-123",
    "Instances": [
        {
            "InstanceType": "m5.xlarge",
            "AvailabilityZone": "us-east-1a",
            "AvailabilityZoneId": "use1-az1",
            "SubnetId": "subnet-12345678",
            "MarketType": "OnDemand",
            "InstanceIds": ["i-0123456789abcdef0", "i-0fedcba9876543210"]
        }
    ],
    "Errors": []
}
```

**Ví dụ response có lỗi**

```
{
    "AutoScalingGroupName": "my-asg",
    "ClientToken": "my-unique-token-123",
    "Instances": [],
    "Errors": [
       {
        "InstanceType": "m5.large",
        "AvailabilityZone": "us-east-1a",
        "AvailabilityZoneId": "use1-az1",
        "SubnetId": "subnet-12345678",
        "MarketType": "OnDemand",
        "ErrorCode": "InsufficientInstanceCapacity",
        "ErrorMessage": "There is not enough capacity to fulfill your request for instance type 'm5.large' in 'us-east-1a'"
        }
    ]
}
```

---

## 3. Xử lý lỗi launch và retry

**📘 Theo docs AWS**

Khi API LaunchInstances gặp lỗi, bạn có thể triển khai chiến lược retry bằng idempotency token và retry policy phù hợp.

Bạn có thể dùng tham số client-token để retry request. Bạn cũng có thể dùng các retry strategy sau:

- `RetryStrategy: none` (mặc định): Nếu lời gọi API thất bại, desired capacity của Auto Scaling group giữ nguyên và không có retry tự động.
- `RetryStrategy: retry-with-group-configuration`: Nếu lời gọi API thất bại, desired capacity của Auto Scaling group được **tăng thêm** đúng số đã yêu cầu, và Auto Scaling sẽ tự động retry launch instance bằng cấu hình và quy trình chuẩn của group.

Hành vi retry của `RetryStrategy: retry-with-group-configuration` phụ thuộc vào loại lỗi:

- **Lỗi validation**: Desired capacity không được tăng vì thao tác không thể tiếp tục. Ví dụ, tham số không hợp lệ hoặc cấu hình không được hỗ trợ.
- **Lỗi capacity**: Desired capacity được tăng và Auto Scaling sẽ retry launch instance bất đồng bộ bằng các quy trình scale bình thường của group.

### 3.1 Dùng client token cho idempotency

**📘 Theo docs AWS**

Tham số `client-token` đảm bảo các thao tác idempotent và cho phép retry launch request an toàn.

Các hành vi chính:

- Client token có thời hạn **8 giờ** kể từ request ban đầu
- Retry với cùng client token trong vòng 8 giờ trả về response đã cache thay vì launch instance mới
- Sau 8 giờ, cùng client token sẽ khởi tạo một thao tác launch mới

**💡 Giải thích thêm**

| `--retry-strategy` | Khi lỗi validation | Khi lỗi capacity |
|---|---|---|
| `none` (mặc định) | Desired capacity giữ nguyên, không retry | Desired capacity giữ nguyên, không retry |
| `retry-with-group-configuration` | Desired capacity không tăng | Desired capacity tăng thêm số đã yêu cầu; Auto Scaling retry bất đồng bộ |
