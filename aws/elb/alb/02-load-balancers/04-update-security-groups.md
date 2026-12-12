# Security group cho ALB

> Nguồn: [Security groups for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-update-security-groups.html)

- Security group của ALB kiểm soát traffic được phép **vào và ra** load balancer.
- Load balancer phải giao tiếp được với target đã đăng ký trên **listener port** và **health check port**.
- Mỗi khi thêm listener, hoặc đổi health check port của target group, hãy xác nhận security group cho phép traffic trên port mới **theo cả hai chiều**. Nếu chưa, sửa rule của security group hiện tại hoặc gắn security group khác.
- Bạn tự chọn port và protocol được phép. Ví dụ, có thể mở kết nối **ICMP** để load balancer trả lời **ping** (ping **không được chuyển tới instance**).

**Lưu ý:**
- Để target **chỉ nhận traffic từ load balancer**, giới hạn security group của target chỉ chấp nhận traffic từ load balancer: đặt **security group của load balancer làm source** trong rule inbound của security group target.
- Nếu ALB là **target của Network Load Balancer**, security group của ALB dùng **connection tracking** để theo dõi traffic từ NLB — bất kể rule security group của ALB. Xem [Security group connection tracking](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/security-group-connection-tracking.html).
- Khuyến nghị cho phép **ICMP inbound** để hỗ trợ **Path MTU Discovery**. Xem [Path MTU Discovery](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html#path_mtu_discovery).

## Rule khuyến nghị

### Internet-facing, target là instance

**Inbound**

| Source | Port | Ghi chú |
|---|---|---|
| `0.0.0.0/0` | listener | Cho phép mọi traffic inbound trên listener port |

**Outbound**

| Destination | Port | Ghi chú |
|---|---|---|
| instance security group | instance listener | Cho phép traffic tới instance trên listener port của instance |
| instance security group | health check | Cho phép traffic tới instance trên health check port |

### Internal, target là instance

**Inbound**

| Source | Port | Ghi chú |
|---|---|---|
| VPC CIDR | listener | Cho phép traffic từ VPC CIDR trên listener port |

**Outbound**

| Destination | Port | Ghi chú |
|---|---|---|
| instance security group | instance listener | Cho phép traffic tới instance trên listener port của instance |
| instance security group | health check | Cho phép traffic tới instance trên health check port |

### ALB đứng sau NLB, target là instance

**Inbound**

| Source | Port | Ghi chú |
|---|---|---|
| IP/CIDR của client | ALB listener | Cho phép traffic client trên listener port |
| VPC CIDR | ALB listener | Cho phép traffic client qua AWS PrivateLink trên listener port |
| VPC CIDR | ALB listener | Cho phép health check traffic từ Network Load Balancer |

**Outbound**

| Destination | Port | Ghi chú |
|---|---|---|
| instance security group | instance listener | Cho phép traffic tới instance trên listener port của instance |
| instance security group | health check | Cho phép traffic tới instance trên health check port |

## Cập nhật security group đã gắn

Có thể cập nhật security group của load balancer bất kỳ lúc nào.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Security**, chọn **Edit**.
5. Để gắn security group, chọn nó. Để gỡ, chọn biểu tượng **X** của security group đó.
6. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`set-security-groups`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/set-security-groups.html):

```bash
aws elbv2 set-security-groups \
    --load-balancer-arn load-balancer-arn \
    --security-groups sg-01dd3383691d02f42 sg-00f4e409629f1a42d
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html):

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
        - !Ref myNewSecurityGroup
```
