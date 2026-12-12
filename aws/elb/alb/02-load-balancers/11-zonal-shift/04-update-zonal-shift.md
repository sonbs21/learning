# Cập nhật zonal shift cho ALB

> Nguồn: [Update a zonal shift for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/update-zonal-shift.html)

Có thể cập nhật zonal shift để **đặt thời hạn mới**, hoặc **sửa/thay comment**.

## Console
Quy trình dưới dùng Amazon EC2 console. Dùng ARC console: xem [Updating a zonal shift](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.start-cancel.html).

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Load Balancers**.
3. Chọn ALB **đang có zonal shift hoạt động**.
4. Ở tab **Integrations**, mở **Amazon Application Recovery Controller (ARC)** và chọn **Update zonal shift** — thao tác này **mở ARC console** để tiếp tục.
5. (Tùy chọn) Ở **Set zonal shift expiration**, chọn hoặc nhập thời hạn.
6. (Tùy chọn) Ở **Comment**, sửa comment hiện tại hoặc nhập comment mới.
7. Chọn **Update**.

## AWS CLI
Dùng lệnh ARC [`update-zonal-shift`](https://docs.aws.amazon.com/cli/latest/reference/arc-zonal-shift/update-zonal-shift.html):

```bash
aws arc-zonal-shift update-zonal-shift \
    --zonal-shift-id 9ac9ec1e-1df1-0755-3dc5-8cf57EXAMPLE \
    --expires-in 1h \
    --comment "extending zonal shift for scheduled maintenance"
```
