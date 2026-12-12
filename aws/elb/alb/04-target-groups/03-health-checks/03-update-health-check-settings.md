# Cập nhật thiết lập health check của target group ALB

> Nguồn: [Update the health check settings of an Application Load Balancer target group](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/modify-health-check-settings.html)

Có thể cập nhật thiết lập health check của target group **bất kỳ lúc nào**. Danh sách thiết lập: xem [Thiết lập health check](01-health-checks.md#thiết-lập-health-check).

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn tên target group để mở trang chi tiết.
4. Ở tab **Health checks**, chọn **Edit**.
5. Ở trang **Edit health check settings**, sửa thiết lập cần thiết.
6. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`modify-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-target-group.html). Ví dụ cập nhật **HealthyThresholdCount** và **HealthCheckTimeoutSeconds**:

```bash
aws elbv2 modify-target-group \
    --target-group-arn target-group-arn \
    --healthy-threshold-count 3 \
    --health-check-timeout-seconds 20
```

## CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html):

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: instance
      VpcId: !Ref myVPC
      HealthyThresholdCount: 3
      HealthCheckTimeoutSeconds: 20
```
