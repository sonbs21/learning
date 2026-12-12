# Đăng ký target với target group của ALB

> Nguồn: [Register targets with your Application Load Balancer target group](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-register-targets.html)

- Bạn **đăng ký target** với target group. **Target type** quyết định cách đăng ký: instance ID, IP, hoặc Lambda function. Xem [Target group](01-target-groups.md).
- Tải tăng → đăng ký thêm target. Load balancer bắt đầu định tuyến tới target khi **đăng ký xong** và target **qua health check ban đầu**.
- Tải giảm hoặc cần bảo trì → **deregister** target. Load balancer **ngừng định tuyến ngay**. Có thể đăng ký lại sau.
- Khi deregister, load balancer **chờ request đang xử lý hoàn tất** — gọi là **connection draining**. Trong lúc đó trạng thái target là **`draining`**.
- Target đăng ký **theo IP** khi deregister phải chờ **hết deregistration delay** mới đăng ký lại **cùng IP** được.
- Target theo instance ID: có thể gắn target group với **Auto Scaling group** — instance được tạo khi scale out **tự đăng ký**; gỡ target group khỏi Auto Scaling group thì instance **tự deregister**. Xem [Attaching a load balancer to your Auto Scaling group](https://docs.aws.amazon.com/autoscaling/ec2/userguide/attach-load-balancer-asg.html).
- **Thứ tự tắt ứng dụng:** deregister target trước → chờ kết nối draining xong → rồi mới stop/terminate ứng dụng. Theo dõi bằng `describe-target-health` hoặc console. Cách này tránh **lỗi 5XX**.

## Security group của target

Với target là EC2 instance, security group của instance phải cho phép traffic từ load balancer trên **listener port** và **health check port**.

| Nguồn inbound | Port range | Ghi chú |
|---|---|---|
| *security group của load balancer* | *listener port của instance* | Cho phép traffic từ load balancer trên listener port của instance |
| *security group của load balancer* | *health check port* | Cho phép traffic từ load balancer trên health check port |

Khuyến nghị thêm: cho phép **ICMP inbound** để hỗ trợ **Path MTU Discovery** — xem [Path MTU Discovery](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/network_mtu.html#path_mtu_discovery).

## Target Optimizer

- Áp **giới hạn đồng thời chặt chẽ** cho mỗi target. Dùng **agent** cài trên từng target, đóng vai **inline proxy** giữa load balancer và ứng dụng. Agent giới hạn số request đồng thời; khi số request **xuống dưới mức tối đa**, nó **báo cho load balancer** rằng target nhận thêm được request.
- Bật bằng cách chỉ định **target control port** khi **tạo** target group. Port này mang **traffic quản lý**, khác port traffic ứng dụng. Target phải chạy agent.

> **Target optimizer chỉ bật được khi tạo target group. Target control port không đổi được sau khi tạo.**

- Docker image của agent: `public.ecr.aws/aws-elb/target-optimizer/target-control-agent:latest`
- Biến môi trường:

| Biến | Mô tả |
|---|---|
| `TARGET_CONTROL_DATA_ADDRESS` | Socket (IP:port) agent nhận **traffic ứng dụng**. Port là port traffic ứng dụng của target group. Mặc định agent nhận cả plaintext và TLS. |
| `TARGET_CONTROL_CONTROL_ADDRESS` | Socket (IP:port) agent nhận **traffic quản lý**. Port là **target control port**. |
| `TARGET_CONTROL_DESTINATION_ADDRESS` | Socket (IP:port) agent **proxy traffic ứng dụng tới** — nơi ứng dụng lắng nghe. |
| `TARGET_CONTROL_MAX_CONCURRENCY` (tùy chọn) | Số request đồng thời tối đa target nhận, **0–1000**. Mặc định **1**. |
| `TARGET_CONTROL_TLS_CERT_PATH` (tùy chọn) | TLS certificate agent trình trong handshake. Mặc định: certificate **tự ký sinh trong bộ nhớ**. |
| `TARGET_CONTROL_TLS_KEY_PATH` (tùy chọn) | Private key của certificate trên. Mặc định: sinh trong bộ nhớ. |
| `TARGET_CONTROL_TLS_SECURITY_POLICY` (tùy chọn) | ELB security policy cho target group. Mặc định `ELBSecurityPolicy-2016-08`. |
| `TARGET_CONTROL_PROTOCOL_VERSION` (tùy chọn) | Protocol giữa load balancer và agent: `HTTP1`, `HTTP2`, `GRPC`. Mặc định `HTTP1`. |
| `RUST_LOG` (tùy chọn) | Mức log của agent (viết bằng Rust): `debug`, `info`, `error`. Mặc định `info`. |

- Đổi biến nào cũng phải **restart agent**.
- Metric: `TargetControlRequestCount`, `TargetControlRequestRejectCount`, `TargetControlActiveChannelCount`, `TargetControlNewChannelCount`, `TargetControlChannelErrorCount`, `TargetControlWorkQueueLength`, `TargetControlProcessedBytes`. Xem [Metric Target Optimizer](../05-monitoring/02-cloudwatch-metrics.md#metric-target-optimizer) và [Xử lý sự cố target optimizer](../06-troubleshooting.md#xử-lý-sự-cố-target-optimizer).

## Shared subnet

Participant có thể tạo ALB trong **VPC được share**. Participant **không** đăng ký được target chạy trong subnet **không được share** cho họ.

## Đăng ký target

Mỗi target group phải có ít nhất một target đăng ký ở **mỗi AZ** bật cho load balancer. Target type quyết định cách đăng ký — xem [Target type](01-target-groups.md#target-type).

**Yêu cầu và lưu ý:**
- Instance phải ở trạng thái **`running`** khi đăng ký.
- Instance target phải ở **VPC chỉ định cho target group**.
- Target group **IPv6**, đăng ký theo instance ID: target phải có **primary IPv6 address**. Xem [IPv6 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#ipv6-addressing).
- Target group **IPv4**, đăng ký theo IP: IP phải thuộc một trong các CIDR:
  - Subnet của VPC chứa target group
  - `10.0.0.0/8` (RFC 1918)
  - `100.64.0.0/10` (RFC 6598)
  - `172.16.0.0/12` (RFC 1918)
  - `192.168.0.0/16` (RFC 1918)
- Target group **IPv6**, đăng ký theo IP: IP phải thuộc **IPv6 CIDR của VPC** hoặc của **VPC peered**.
- **Không** đăng ký IP của **ALB khác trong cùng VPC**. Nếu ALB kia ở VPC peered thì được.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn tên target group để mở trang chi tiết.
4. Chọn tab **Targets**.
5. Chọn **Register targets**.
6. Target type `instance`: chọn instance khả dụng, ghi đè port mặc định nếu cần, chọn **Include as pending below**.
7. Target type `ip`: với mỗi IP, chọn network, nhập IP và port, chọn **Include as pending below**.
8. Target type `lambda`: chọn Lambda function hoặc nhập ARN. Xem [Lambda làm target](06-lambda-functions.md).
9. Chọn **Register pending targets**.

### AWS CLI
Dùng lệnh [`register-targets`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/register-targets.html). Các ví dụ không chỉ định port → dùng **port của target group**.

Theo instance ID:
```bash
aws elbv2 register-targets \
    --target-group-arn target-group-arn \
    --targets Id=i-1234567890abcdef0 Id=i-0abcdef1234567890
```

Theo IP:
```bash
aws elbv2 register-targets \
    --target-group-arn target-group-arn \
    --targets Id=10.0.50.10 Id=10.0.50.20
```

Lambda function:
```bash
aws elbv2 register-targets \
    --target-group-arn target-group-arn \
    --targets Id=lambda-function-arn
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html). Ví dụ đăng ký 2 instance:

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
      Targets:
        - Id: !GetAtt Instance1.InstanceId
          Port: 80
        - Id: !GetAtt Instance2.InstanceId
          Port: 80
```

## Hủy đăng ký target

Deregister **gỡ target khỏi target group**, không ảnh hưởng gì khác tới target.

### Console
1. Mở Amazon EC2 console, ở **Load Balancing** chọn **Target Groups**.
2. Chọn tên target group.
3. Ở tab **Targets**, chọn các target cần gỡ.
4. Chọn **Deregister**.
5. Khi được hỏi, chọn **Deregister**.

### AWS CLI
Dùng lệnh [`deregister-targets`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/deregister-targets.html):

```bash
aws elbv2 deregister-targets \
    --target-group-arn target-group-arn \
    --targets Id=i-1234567890abcdef0 Id=i-0abcdef1234567890
```
