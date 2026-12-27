# Bắt đầu zonal shift cho ALB

> Nguồn: [Start a zonal shift for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/start-zonal-shift.html)

Zonal shift trong ARC cho phép **tạm thời** chuyển traffic của resource được hỗ trợ khỏi một AZ, để ứng dụng tiếp tục hoạt động bình thường với các AZ khác trong Region.

**Điều kiện tiên quyết:** đã [bật zonal shift](02-enable-zonal-shift.md) cho load balancer.

## Console
Quy trình dưới dùng Amazon EC2 console. Dùng ARC console: xem [Starting a zonal shift](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.start-cancel.html).

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Load Balancers**.
3. Chọn ALB.
4. Ở tab **Integrations**, mở **Amazon Application Recovery Controller (ARC)** và chọn **Start zonal shift**.
5. Chọn AZ muốn chuyển traffic đi.
6. Chọn hoặc nhập **thời hạn** cho zonal shift — ban đầu đặt được từ **1 phút tới 3 ngày (72 giờ)**. Mọi zonal shift đều **tạm thời**: bắt buộc đặt thời hạn, nhưng có thể cập nhật shift đang hoạt động để đặt thời hạn mới.
7. Nhập comment (có thể sửa sau).
8. Đánh dấu ô xác nhận rằng zonal shift **giảm capacity** của ứng dụng do chuyển traffic khỏi AZ.
9. Chọn **Confirm**.

## AWS CLI
Dùng lệnh ARC [`start-zonal-shift`](https://docs.aws.amazon.com/cli/latest/reference/arc-zonal-shift/start-zonal-shift.html):

```bash
aws arc-zonal-shift start-zonal-shift \
    --resource-identifier load-balancer-arn \
    --away-from use2-az2 \
    --expires-in 2h \
    --comment "zonal shift due to scheduled maintenance"
```
