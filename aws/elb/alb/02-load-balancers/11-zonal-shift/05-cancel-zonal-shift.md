# Hủy zonal shift cho ALB

> Nguồn: [Cancel a zonal shift for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/cancel-zonal-shift.html)

Có thể hủy zonal shift **bất kỳ lúc nào trước khi hết hạn** — cả zonal shift do bạn khởi tạo, lẫn zonal shift do AWS khởi tạo cho **practice run** của zonal autoshift.

## Console
Quy trình dưới dùng Amazon EC2 console. Dùng ARC console: xem [Canceling a zonal shift](https://docs.aws.amazon.com/r53recovery/latest/dg/arc-zonal-shift.start-cancel.html).

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Load Balancers**.
3. Chọn ALB **đang có zonal shift hoạt động**.
4. Ở tab **Integrations**, mục **Amazon Application Recovery Controller (ARC)**, chọn **Cancel zonal shift** — thao tác này **mở ARC console** để tiếp tục.
5. Chọn **Cancel zonal shift**.
6. Khi được hỏi xác nhận, chọn **Confirm**.

## AWS CLI
Dùng lệnh ARC [`cancel-zonal-shift`](https://docs.aws.amazon.com/cli/latest/reference/arc-zonal-shift/cancel-zonal-shift.html):

```bash
aws arc-zonal-shift cancel-zonal-shift \
    --zonal-shift-id 9ac9ec1e-1df1-0755-3dc5-8cf57EXAMPLE
```
