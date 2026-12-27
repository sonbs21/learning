# Cập nhật hoặc hủy LCU reservation cho ALB

> Nguồn: [Update or cancel Load Balancer Capacity Unit reservations for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/update-capacity-unit-reservation.html)

Nếu mẫu traffic thay đổi, có thể cập nhật hoặc hủy LCU reservation. Trạng thái reservation phải là **Provisioned**.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer.
4. Ở tab **Capacity**:
   - Cập nhật: chọn **Edit LCU Reservation**.
   - Hủy: chọn **Cancel Capacity**.

## AWS CLI
Hủy reservation bằng lệnh [`modify-capacity-reservation`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-capacity-reservation.html):

```bash
aws elbv2 modify-capacity-reservation \
    --load-balancer-arn load-balancer-arn \
    --reset-capacity-reservation
```

> Ghi chú người dịch: trang gốc chỉ có lệnh CLI để **hủy**. Để **cập nhật**, dùng cùng lệnh với `--minimum-load-balancer-capacity CapacityUnits=...` như trong [Yêu cầu reservation](02-request-reservation.md).
