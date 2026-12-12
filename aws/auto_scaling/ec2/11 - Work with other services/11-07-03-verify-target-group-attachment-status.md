# Verify the attachment status of your VPC Lattice target group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Verify the attachment status of your VPC Lattice target group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/verify-target-group-attachment-status.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Adding`, `InService`…), lệnh CLI và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-07-00-ec2-auto-scaling-vpc-lattice.md](11-07-00-ec2-auto-scaling-vpc-lattice.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm tra trạng thái attach bằng AWS CLI](#1-kiểm-tra-trạng-thái-attach-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi bạn attach một VPC Lattice target group vào Auto Scaling group, nó vào trạng thái `Adding` trong lúc đăng ký các instance trong group. Khi tất cả instance trong group đã được đăng ký, nó vào trạng thái `Added`. Sau khi ít nhất một instance đã đăng ký vượt qua health check, nó vào trạng thái `InService`. Khi target group ở trạng thái `InService`, Amazon EC2 Auto Scaling có thể terminate và thay thế bất kỳ instance nào được báo là unhealthy. Nếu không có instance đã đăng ký nào vượt qua health check (ví dụ, do health check bị cấu hình sai), target group không vào trạng thái `InService`. Amazon EC2 Auto Scaling không terminate và thay thế các instance.

Khi bạn detach target group của một service, nó vào trạng thái `Removing` trong lúc hủy đăng ký các instance trong group. Các instance vẫn tiếp tục chạy sau khi bị hủy đăng ký. Theo mặc định, connection draining (deregistration delay) được bật. Nếu connection draining được bật, VPC Lattice chờ các request đang xử lý hoàn tất hoặc chờ hết timeout tối đa (tùy cái nào đến trước) trước khi hủy đăng ký các instance.

Bạn có thể kiểm tra trạng thái attach bằng AWS Command Line Interface (AWS CLI) hoặc AWS SDK. Bạn không thể kiểm tra trạng thái attach từ console.

**💡 Giải thích thêm**

```
Attach:  Adding ──(mọi instance đã đăng ký)──► Added ──(≥1 instance pass health check)──► InService
Detach:  Removing (deregister instance; chờ connection draining nếu bật) → instance vẫn chạy
```

Chỉ khi target group ở `InService` thì Auto Scaling mới terminate và thay instance bị báo unhealthy. Nếu không instance nào pass health check, target group không vào `InService`.

---

## 1. Kiểm tra trạng thái attach bằng AWS CLI

**📘 Theo docs AWS**

**Dùng AWS CLI để kiểm tra trạng thái attach**
Lệnh [describe-traffic-sources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-traffic-sources.html) sau trả về trạng thái attach của tất cả traffic source cho Auto Scaling group được chỉ định.

```shell
aws autoscaling describe-traffic-sources --auto-scaling-group-name my-asg
```

Ví dụ trả về ARN của VPC Lattice target group đang được attach vào Auto Scaling group, cùng với trạng thái attach của target group trong phần tử `State`.

```json
{
    "TrafficSources": [
        {
            "Identifier": "arn:aws:vpc-lattice:region:account-id:targetgroup/tg-0e2f2665eEXAMPLE",
            "State": "InService",
            "Type": "vpc-lattice"
        }
    ]
}
```
