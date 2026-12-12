# Cập nhật IPAM IP address pool cho ALB

> Nguồn: [Update the IPAM IP address pools for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-ip-pools.html)

IPAM IP address pool phải được **tạo trong IPAM trước** thì ALB mới dùng được. Xem [Bring your IP addresses to IPAM](https://docs.aws.amazon.com/vpc/latest/ipam/tutorials-byoip-ipam.html) và [IPAM IP address pool](01-application-load-balancers.md#ipam-ip-address-pool).

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Network mapping**, chọn **Edit IP pools**.
5. Ở **IP pools**, chọn **Use IPAM pool for public IPv4 addresses** và chọn một IPAM pool.
6. Chọn **Save changes**.

## AWS CLI
Dùng lệnh [`modify-ip-pools`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-ip-pools.html):

```bash
aws elbv2 modify-ip-pools \
    --load-balancer-arn load-balancer-arn \
    --ipam-pools Ipv4IpamPoolId=ipam-pool-1234567890abcdef0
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
      Scheme: internet-facing
      IpAddressType: ipv4
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      Ipv4IpamPoolId: !Ref myIPAMPool
```
