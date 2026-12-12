# Bật zonal shift cho ALB

> Nguồn: [Enable zonal shift for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/enable-zonal-shift.html)

Zonal shift **tắt mặc định** và phải **bật trên từng ALB** — nhờ vậy bạn chỉ bắt đầu zonal shift trên đúng những ALB mình muốn. Xem [Zonal shift](01-zonal-shift.md).

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Load Balancers**.
3. Chọn ALB.
4. Ở tab **Attributes**, chọn **Edit**.
5. Ở **Availability Zone routing configuration**, mục **ARC zonal shift integration**, chọn **Enable**.
6. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`modify-load-balancer-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-load-balancer-attributes.html) với attribute `zonal_shift.config.enabled`:

```bash
aws elbv2 modify-load-balancer-attributes \
    --load-balancer-arn load-balancer-arn \
    --attributes "Key=zonal_shift.config.enabled,Value=true"
```

## CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html):

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      IpAddressType: dualstack
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      LoadBalancerAttributes:
        - Key: "zonal_shift.config.enabled"
          Value: "true"
```
