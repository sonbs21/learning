# Tắt health check log cho ALB

> Nguồn: [Disable health check logs for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/disable-health-check-logging.html)

Có thể tắt health check log bất kỳ lúc nào. Sau khi tắt, log **vẫn nằm trong S3 bucket** tới khi bạn xóa. Xem [Creating, configuring, and working with Amazon S3 buckets](https://docs.aws.amazon.com/AmazonS3/latest/userguide/creating-buckets-s3.html).

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer để mở trang chi tiết.
4. Ở tab **Attributes**, chọn **Edit**.
5. Ở **Monitoring**, tắt **Health check logs**.
6. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html):

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes Key=health_check_logs.s3.enabled,Value=false
```
