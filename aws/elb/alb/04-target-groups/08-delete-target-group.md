# Xóa target group của ALB

> Nguồn: [Delete an Application Load Balancer target group](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/delete-target-group.html)

- Chỉ xóa được target group khi **không có action forward** nào của listener rule **tham chiếu** tới nó.
- Xóa target group **không ảnh hưởng** các target đã đăng ký. Không cần EC2 instance nữa → **stop** hoặc **terminate** nó.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn target group, rồi **Actions**, **Delete**.
4. Chọn **Delete**.

## AWS CLI
Dùng lệnh [`delete-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/delete-target-group.html):

```bash
aws elbv2 delete-target-group \
    --target-group-arn target-group-arn
```
