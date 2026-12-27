# Cập nhật loại địa chỉ IP cho ALB

> Nguồn: [Update the IP address types for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-ip-address-type.html)

Có thể cấu hình ALB để client giao tiếp bằng **chỉ IPv4**, hoặc **cả IPv4 và IPv6 (dualstack)**. Load balancer giao tiếp với target theo loại IP của target group. Xem [Loại địa chỉ IP](01-application-load-balancers.md#loại-địa-chỉ-ip).

**Yêu cầu cho dualstack:**
- Có thể đặt loại IP khi tạo load balancer và cập nhật bất kỳ lúc nào.
- VPC và subnet của load balancer phải có **CIDR IPv6**. Xem [IPv6 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#ipv6-addressing).
- Route table của subnet phải **định tuyến traffic IPv6**.
- Security group của load balancer phải **cho phép traffic IPv6**.
- Network ACL của subnet phải **cho phép traffic IPv6**.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Network mapping**, chọn **Edit IP address type**.
5. Ở **IP address type**, chọn **IPv4** (chỉ IPv4), **Dualstack** (IPv4 và IPv6), hoặc **Dualstack without public IPv4** (chỉ IPv6).
6. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`set-ip-address-type`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/set-ip-address-type.html):

```bash
aws elbv2 set-ip-address-type \
    --load-balancer-arn load-balancer-arn \
    --ip-address-type dualstack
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
```
