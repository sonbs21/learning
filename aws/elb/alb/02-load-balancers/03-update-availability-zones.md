# Cập nhật Availability Zone cho ALB

> Nguồn: [Update the Availability Zones for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-subnets.html)

- Có thể **bật hoặc tắt AZ** cho load balancer **bất kỳ lúc nào**. Sau khi bật một AZ, load balancer bắt đầu định tuyến request tới target đã đăng ký ở AZ đó.
- ALB **bật cross-zone load balancing mặc định**, nên request được định tuyến tới mọi target ở mọi AZ. Khi cross-zone **tắt**, load balancer chỉ định tuyến tới target **cùng AZ**. Xem [Cross-zone load balancing](01-application-load-balancers.md#cross-zone-load-balancing).
- Best practice: mỗi AZ đã bật có **ít nhất một target**.
- Sau khi **tắt** một AZ, target ở đó **vẫn được đăng ký**, nhưng load balancer **không định tuyến** request tới chúng.

Xem thêm [Subnet cho load balancer](01-application-load-balancers.md#subnet-cho-load-balancer).

## Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Network mapping**, chọn **Edit subnets**.
5. Để bật AZ, đánh dấu ô của nó và chọn **một** subnet. Nếu chỉ có một subnet, nó được chọn sẵn.
6. Để đổi subnet của AZ đã bật, chọn subnet khác trong danh sách.
7. Để tắt AZ, bỏ đánh dấu ô của nó.
8. Chọn **Save changes**.

## AWS CLI

Dùng lệnh [`set-subnets`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/set-subnets.html):

```bash
aws elbv2 set-subnets \
    --load-balancer-arn load-balancer-arn \
    --subnets subnet-8360a9e7EXAMPLE subnet-b7d581c0EXAMPLE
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
        - !Ref new-subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
```
