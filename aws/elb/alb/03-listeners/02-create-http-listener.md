# Tạo HTTP listener cho ALB

> Nguồn: [Create an HTTP listener for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/create-listener.html)

Listener kiểm tra các yêu cầu kết nối. Bạn định nghĩa listener khi tạo load balancer, và có thể thêm listener bất kỳ lúc nào. Bài này hướng dẫn tạo **HTTP listener**; tạo HTTPS listener: xem [Tạo HTTPS listener](05-create-https-listener.md).

## Điều kiện tiên quyết

- Để thêm action **forward** vào default rule, phải chỉ định một target group khả dụng. Xem [Tạo target group](../04-target-groups/02-create-target-group.md).
- Có thể dùng cùng target group ở nhiều listener, nhưng các listener đó phải **thuộc cùng một load balancer**. Để dùng target group với một load balancer, phải đảm bảo nó **không được listener của load balancer khác dùng**.

## Thêm HTTP listener

Bạn cấu hình listener với protocol và port cho kết nối từ client tới load balancer, và một target group cho default rule. Xem [Cấu hình listener](01-listeners.md#cấu-hình-listener). Thêm rule khác: xem [Listener rule](07-listener-rules/01-listener-rules.md).

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, chọn **Add listener**.
5. Ở **Protocol**, chọn **HTTP**. Giữ port mặc định hoặc nhập port khác.
6. Ở **Default action**, chọn một routing action và nhập thông tin cần thiết:
   - **Forward to target groups** — chọn target group. Để thêm target group khác, chọn **Add target group**, chọn target group, xem lại **trọng số tương đối** và cập nhật nếu cần. Phải bật **group-level stickiness** nếu đã bật stickiness trên bất kỳ target group nào. Chưa có target group phù hợp → chọn **Create target group** (xem [Tạo target group](../04-target-groups/02-create-target-group.md)).
   - **Redirect to URL** — nhập URL theo từng phần ở tab **URI parts**, hoặc địa chỉ đầy đủ ở tab **Full URL**. Ở **Status code**, chọn tạm thời (**HTTP 302**) hoặc vĩnh viễn (**HTTP 301**).
   - **Return fixed response** — nhập **Response code** trả về cho request bị loại bỏ. Tùy chọn: **Content type** và **Response body**.
7. (Tùy chọn) Để thêm tag, mở **Listener tags**, chọn **Add new tag** và nhập key/value.
8. Chọn **Add listener**.

### AWS CLI

Chưa có target group cho default action → tạo bằng lệnh [`create-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-target-group.html); ví dụ xem [Tạo target group](../04-target-groups/02-create-target-group.md).

Tạo HTTP listener bằng lệnh [`create-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-listener.html). Ví dụ tạo HTTP listener với default rule chuyển traffic tới target group:

```bash
aws elbv2 create-listener \
    --load-balancer-arn load-balancer-arn \
    --protocol HTTP \
    --port 80 \
    --default-actions Type=forward,TargetGroupArn=target-group-arn
```

Để tạo action forward **chia traffic giữa hai target group**, dùng `--default-actions` sau. Khi chỉ định nhiều target group, **phải có trọng số** cho từng cái:

```bash
    --default-actions '[{
          "Type":"forward",
          "ForwardConfig":{
            "TargetGroups":[
              {"TargetGroupArn":"target-group-1-arn","Weight":50},
              {"TargetGroupArn":"target-group-2-arn","Weight":50}
            ]
          }
        }]'
```

### CloudFormation

Định nghĩa resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html):

```yaml
Resources:
  myHTTPlistener:
    Type: 'AWS::ElasticLoadBalancingV2::Listener'
    Properties:
      LoadBalancerArn: !Ref myLoadBalancer
      Protocol: HTTP
      Port: 80
      DefaultActions:
        - Type: "forward"
          TargetGroupArn: !Ref myTargetGroup
```

Chia traffic giữa nhiều target group bằng property `ForwardConfig` (phải có trọng số cho từng target group):

```yaml
Resources:
  myHTTPlistener:
    Type: 'AWS::ElasticLoadBalancingV2::Listener'
    Properties:
      LoadBalancerArn: !Ref myLoadBalancer
      Protocol: HTTP
      Port: 80
      DefaultActions:
        - Type: "forward"
          ForwardConfig:
            TargetGroups:
              - TargetGroupArn: !Ref TargetGroup1
                Weight: 50
              - TargetGroupArn: !Ref TargetGroup2
                Weight: 50
```

> Ghi chú người dịch: trong trang gốc, `Type` và `Properties` thụt lề ngang `myHTTPlistener` (YAML sai cấu trúc); ở đây đã thụt lề lại cho đúng.
