# Sửa listener rule cho ALB

> Nguồn: [Edit a listener rule for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/edit-rule.html)

- Có thể sửa action và condition của listener rule bất kỳ lúc nào.
- Cập nhật rule **không có hiệu lực ngay**, nên trong thời gian ngắn sau khi cập nhật, request có thể vẫn được định tuyến theo **cấu hình cũ**. Request đang xử lý sẽ hoàn tất.

**Nội dung:**
- [Sửa default action](#sửa-default-action)
- [Cập nhật priority của rule](#cập-nhật-priority-của-rule)
- [Cập nhật action, condition và transform](#cập-nhật-action-condition-và-transform)
- [Quản lý tag của rule](#quản-lý-tag-của-rule)

## Sửa default action

Default action được gán cho rule tên **Default**. Có thể giữ loại rule hiện tại và đổi thông tin, hoặc đổi loại rule và nhập thông tin mới.

### Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**, chọn load balancer.
3. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
4. Ở tab **Rules**, mục **Listener rules**, chọn default rule, rồi **Actions**, **Edit rule**.
5. Ở **Default action**, cập nhật action.

### AWS CLI
Dùng lệnh [`modify-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-listener.html). Ví dụ đổi target group của action `forward`:

```bash
aws elbv2 modify-listener \
    --listener-arn listener-arn \
    --default-actions Type=forward,TargetGroupArn=new-target-group-arn
```

Ví dụ đổi default action để chia đều traffic giữa hai target group:

```bash
aws elbv2 modify-listener \
    --listener-arn listener-arn \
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
Cập nhật resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html):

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
            TargetGroupArn: !Ref myNewTargetGroup
```

## Cập nhật priority của rule

Rule được đánh giá theo priority **từ thấp đến cao**, default rule đánh giá **cuối**. Có thể đổi priority của rule **không phải default** bất kỳ lúc nào; **không đổi được** priority của default rule.

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
3. Ở tab **Rules**, chọn rule rồi **Actions**, **Reprioritize rules**.
4. Ở mục **Listener rules**, cột **Priority** hiển thị priority hiện tại. Nhập giá trị **1–50.000** để cập nhật.
5. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`set-rule-priorities`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/set-rule-priorities.html):

```bash
aws elbv2 set-rule-priorities \
    --rule-priorities "RuleArn=listener-rule-arn,Priority=5"
```

### CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::ListenerRule`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listenerrule.html):

```yaml
Resources:
    myListenerRule:
     Type: 'AWS::ElasticLoadBalancingV2::ListenerRule'
     Properties:
       ListenerArn: !Ref myListener
       Priority: 5
       Conditions:
         - Field: host-header
           Values:
             - example.com
             - www.example.com
       Actions:
         - Type: forward
           TargetGroupArn: !Ref myTargetGroup
```

## Cập nhật action, condition và transform

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**, chọn load balancer.
2. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
3. Ở tab **Rules**, chọn rule rồi **Actions**, **Edit rule**.
4. Cập nhật action, condition, transform. Chi tiết: xem [Thêm rule](05-add-rule.md).
5. Chọn **Next**.
6. (Tùy chọn) Cập nhật priority.
7. Chọn **Next**.
8. Chọn **Save changes**.

### AWS CLI
Dùng lệnh [`modify-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-rule.html), kèm ít nhất một trong các tùy chọn `--actions`, `--conditions`, `--transforms`. Ví dụ các tùy chọn: xem [Thêm rule](05-add-rule.md).

### CloudFormation
Cập nhật resource `AWS::ElasticLoadBalancingV2::ListenerRule`. Ví dụ: xem [Thêm rule](05-add-rule.md).

## Quản lý tag của rule

Tag giúp phân loại listener và rule (theo mục đích, chủ sở hữu, môi trường…). **Key phải duy nhất** trong mỗi rule; thêm tag có key đã tồn tại sẽ **cập nhật value**. Dùng xong có thể xóa tag.

### Console
1. Mở Amazon EC2 console, chọn **Load Balancers**.
2. Chọn tên load balancer để mở trang chi tiết.
3. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
4. Ở tab **Rules**, chọn chữ trong cột **Name tag** để mở trang chi tiết rule.
5. Chọn **Manage tags**.
6. Ở trang **Manage tags**:
   - Thêm tag: **Add new tag**, nhập **Key** và **Value**.
   - Xóa tag: **Remove** cạnh tag.
   - Cập nhật tag: nhập giá trị mới cho **Key** hoặc **Value**.
7. Chọn **Save changes**.

### AWS CLI
Thêm tag bằng lệnh [`add-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/add-tags.html):

```bash
aws elbv2 add-tags \
    --resource-arns listener-rule-arn \
    --tags "Key=project,Value=lima" "Key=department,Value=digital-media"
```

Xóa tag bằng lệnh [`remove-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/remove-tags.html):

```bash
aws elbv2 remove-tags \
    --resource-arns listener-rule-arn \
    --tag-keys project department
```

### CloudFormation

```yaml
Resources:
    myListenerRule:
     Type: 'AWS::ElasticLoadBalancingV2::ListenerRule'
     Properties:
       ListenerArn: !Ref myListener
       Priority: 10
       Conditions:
         - Field: host-header
           Values:
             - example.com
             - www.example.com
       Actions:
         - Type: forward
           TargetGroupArn: !Ref myTargetGroup
       Tags: 
        - Key: 'project'
          Value: 'lima'
        - Key: 'department'
          Value: 'digital-media'
```
