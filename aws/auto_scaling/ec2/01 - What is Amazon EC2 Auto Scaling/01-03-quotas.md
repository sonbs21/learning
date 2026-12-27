# Quotas for Auto Scaling resources and groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Quotas for Auto Scaling resources and groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-quotas.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tài nguyên, tên API operation giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [01-00-what-is-amazon-ec2-auto-scaling.md](01-00-what-is-amazon-ec2-auto-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Throttling request cho Amazon EC2 Auto Scaling API](#1-throttling-request-cho-amazon-ec2-auto-scaling-api)
2. [Tốc độ terminate EC2](#2-tốc-độ-terminate-ec2)
3. [Các dịch vụ khác](#3-các-dịch-vụ-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tài khoản AWS của bạn có các **quota** mặc định (trước đây gọi là limit) cho mỗi dịch vụ AWS. Trừ khi có ghi chú khác, mỗi quota áp dụng **theo từng Region**. Bạn có thể yêu cầu tăng một số quota, còn một số quota khác thì không thể tăng.

Để xem quota của Amazon EC2 Auto Scaling, mở [Service Quotas console](https://console.aws.amazon.com/servicequotas/home). Trong navigation pane, chọn **AWS services** và chọn **Amazon EC2 Auto Scaling**.

Để yêu cầu tăng quota, xem [Requesting a Quota Increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*. Nếu quota chưa có trong Service Quotas, dùng [Auto Scaling Limits form](https://console.aws.amazon.com/support/home#/case/create?issueType=service-limit-increase&limitType=service-code-auto-scaling). Việc tăng quota gắn với Region mà bạn đã yêu cầu.

**Tài nguyên Amazon EC2 Auto Scaling**

Tài khoản AWS của bạn có các quota sau liên quan đến số lượng Auto Scaling group và launch configuration mà bạn có thể tạo.

| Tài nguyên | Quota mặc định |
|---|---|
| Auto Scaling group mỗi region | 500 |
| Launch configuration mỗi region | 200 |

**Cấu hình Auto Scaling group**

Tài khoản AWS của bạn có các quota sau liên quan đến cấu hình của Auto Scaling group. Chúng **không thể thay đổi**.

| Tài nguyên | Quota |
|---|---|
| Scaling policy mỗi Auto Scaling group | 50 |
| Scheduled action mỗi Auto Scaling group | 125 |
| Step adjustment mỗi step scaling policy | 20 |
| Lifecycle hook mỗi Auto Scaling group | 50 |
| SNS topic mỗi Auto Scaling group | 10 |
| Classic Load Balancer mỗi Auto Scaling group | 50 |
| Elastic Load Balancing target group mỗi Auto Scaling group | 50 |
| VPC Lattice target group mỗi Auto Scaling group | 5 |

**API operation cho Auto Scaling group**

Amazon EC2 Auto Scaling cung cấp các API operation để thay đổi Auto Scaling group theo lô (batch). Sau đây là giới hạn API về số phần tử tối đa (maximum array members) được phép trong một operation. Chúng **không thể thay đổi**.

| Operation | Số phần tử tối đa |
|---|---|
| [AttachInstances](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_AttachInstances.html) | 20 instance ID |
| [AttachLoadBalancers](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_AttachLoadBalancers.html) | 10 load balancer |
| [AttachLoadBalancerTargetGroups](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_AttachLoadBalancerTargetGroups.html) | 10 target group |
| [BatchDeleteScheduledAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_BatchDeleteScheduledAction.html) | 50 scheduled action |
| [BatchPutScheduledUpdateGroupAction](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_BatchPutScheduledUpdateGroupAction.html) | 50 scheduled action |
| [DetachInstances](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_DetachInstances.html) | 20 instance ID |
| [DetachLoadBalancers](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_DetachLoadBalancers.html) | 10 load balancer |
| [DetachLoadBalancerTargetGroups](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_DetachLoadBalancerTargetGroups.html) | 10 target group |
| [EnterStandby](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_EnterStandby.html) | 20 instance ID |
| [ExitStandby](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_ExitStandby.html) | 20 instance ID |
| [SetInstanceProtection](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_SetInstanceProtection.html) | 50 instance ID |

**💡 Giải thích thêm**

| Nhóm quota | Tăng được? |
|---|---|
| Số Auto Scaling group (500) và launch configuration (200) mỗi region | Là quota **mặc định** → có thể yêu cầu tăng |
| Cấu hình của một Auto Scaling group | Không |
| Số phần tử trong một lời gọi API theo lô | Không |

---

## 1. Throttling request cho Amazon EC2 Auto Scaling API

**📘 Theo docs AWS**

Request tới Amazon EC2 Auto Scaling API bị throttle (giới hạn tốc độ) bằng cơ chế **token bucket** để duy trì băng thông dịch vụ. Để biết thêm, xem [API request rate](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/Welcome.html) trong *Amazon EC2 Auto Scaling API Reference*.

---

## 2. Tốc độ terminate EC2

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling xác định **một cách động** số thao tác terminate EC2 instance mà nó có thể thực hiện cùng lúc khi Auto Scaling group scale in. Điều này có nghĩa là bạn có thể thấy số instance bị terminate cùng lúc khác nhau giữa các Auto Scaling group. Những khác biệt này do các yếu tố bên ngoài gây ra, ví dụ như Amazon EC2 Auto Scaling có phải deregister instance khỏi load balancer hay không.

---

## 3. Các dịch vụ khác

**📘 Theo docs AWS**

Quota của các dịch vụ khác, như Amazon EC2 và Amazon VPC, có thể ảnh hưởng đến Auto Scaling group của bạn. Bạn có thể dùng Service Quotas để cập nhật quota cho EC2 instance và các tài nguyên khác trong tài khoản AWS. Trong Service Quotas console, bạn có thể xem mọi service quota hiện có và yêu cầu tăng chúng. Để biết thêm, xem [Requesting a quota increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*.

Với các quota riêng của launch template, xem [Launch template restrictions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/launch-template-restrictions.html) trong *Amazon EC2 User Guide*.
