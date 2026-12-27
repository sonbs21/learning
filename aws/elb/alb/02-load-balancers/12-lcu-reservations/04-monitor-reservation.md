# Giám sát LCU reservation cho ALB

> Nguồn: [Monitor Load Balancer Capacity Unit reservation for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/monitor-capacity-unit-reservation.html)

## Trạng thái reservation

| Trạng thái | Ý nghĩa |
|---|---|
| `pending` | Reservation đang được cấp phát. |
| `provisioned` | Capacity đã giữ sẵn sàng sử dụng. |
| `failed` | Không đáp ứng được yêu cầu vào lúc này. |
| `rebalancing` | Một AZ vừa được thêm hoặc gỡ, load balancer đang cân bằng lại capacity. |

## Mức sử dụng LCU

- Metric **`ReservedLCUs`** được báo **theo phút**, còn capacity được giữ **theo giờ**. Ví dụ reservation **6.000 LCU** → tổng `ReservedLCUs` một giờ là 6.000, tổng một phút là **100**.
- Để biết mức sử dụng LCU đã giữ, xem metric **`PeakLCUs`**.
- Có thể đặt **CloudWatch alarm** so sánh **`Sum` theo phút của `PeakLCUs`** với giá trị capacity đã giữ, hoặc với **`Sum` theo giờ của `ReservedLCUs`**, để biết đã giữ đủ capacity chưa.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer.
4. Ở tab **Capacity**, xem **Reservation Status** và giá trị **Reserved LCU**.

## AWS CLI
Dùng lệnh [`describe-capacity-reservation`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-capacity-reservation.html):

```bash
aws elbv2 describe-capacity-reservation \
    --load-balancer-arn load-balancer-arn
```
