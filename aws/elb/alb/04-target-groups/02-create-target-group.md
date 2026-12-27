# Tạo target group cho ALB

> Nguồn: [Create a target group for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/create-target-group.html)

- Bạn **đăng ký target** vào target group. Mặc định load balancer gửi request tới target bằng protocol và port của target group; có thể ghi đè port cho từng target khi đăng ký.
- Có thể thêm **tag** sau khi tạo.
- Để định tuyến traffic tới target group, chỉ định nó trong **action** của listener hoặc listener rule. Có thể dùng cùng target group ở nhiều listener, nhưng các listener phải **cùng load balancer**. Target group **không được** dùng bởi listener của load balancer khác.
- Thêm/gỡ target bất kỳ lúc nào ([Đăng ký target](05-register-targets.md)). Sửa health check bất kỳ lúc nào ([Cập nhật health check](03-health-checks/03-update-health-check-settings.md)).

## Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn **Create target group**.
4. Ở **Choose a target type**, chọn **Instances** (đăng ký theo instance ID), **IP addresses** (theo IP) hoặc **Lambda function** (một Lambda function).
5. **Target group name:** duy nhất trong mỗi Region của account, tối đa **32 ký tự**, chỉ chữ-số và dấu gạch nối, **không** bắt đầu hay kết thúc bằng gạch nối.
6. (Tùy chọn) Đổi **Protocol** và **Port** nếu cần.
7. Nếu target type là **Instances** hoặc **IP addresses**, chọn **IPv4** hoặc **IPv6** cho **IP address type** (nếu không, sang bước 8). Chỉ target cùng loại IP mới được thêm. **Không đổi được** sau khi tạo.
8. Ở **VPC**, chọn VPC. Với **IP addresses**, chỉ hiện các VPC hỗ trợ loại IP đã chọn.
9. (Tùy chọn) Đổi **Protocol version** nếu cần — xem [Protocol version](01-target-groups.md#protocol-version).
10. (Tùy chọn) Đổi thiết lập ở mục **Health checks** — xem [Thiết lập health check](03-health-checks/01-health-checks.md#thiết-lập-health-check).
11. Nếu target type là **Lambda function**, có thể bật health check bằng **Enable** ở mục **Health checks**.
12. (Tùy chọn) Bật **Target optimizer**: chỉ định **target control port**. **Không đổi được** sau khi tạo; phải cài **agent** trên target.
13. (Tùy chọn) Thêm tag: mở **Tags**, chọn **Add tag**, nhập key và value.
14. Chọn **Next**.
15. (Tùy chọn) Thêm target:
    - **Instances:** chọn một hoặc nhiều instance, nhập port, chọn **Include as pending below**. Lưu ý: instance phải có **primary IPv6 address** để thêm vào target group IPv6.
    - **IP addresses:**
      1. Chọn **VPC** mạng từ danh sách, hoặc **Other private IP addresses**.
      2. Nhập IP thủ công, hoặc tìm IP qua thông tin instance. Đăng ký tối đa **5 IP** mỗi lần.
      3. Nhập port.
      4. Chọn **Include as pending below**.
    - **Lambda function:** chỉ định một Lambda function, hoặc bỏ qua và chỉ định sau.
16. Chọn **Create target group**.

## AWS CLI

Dùng lệnh [`create-target-group`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-target-group.html). Ví dụ tạo target group protocol HTTP, target type IP, một tag, health check mặc định:

```bash
aws elbv2 create-target-group \
    --name my-target-group \
    --protocol HTTP \
    --port 80 \
    --target-type ip \
    --vpc-id vpc-1234567890abcdef0 \
    --tags Key=department,Value=123
```

Đăng ký target: dùng lệnh [`register-targets`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/register-targets.html) — ví dụ xem [Đăng ký target](05-register-targets.md).

## CloudFormation

Định nghĩa resource [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html). Ví dụ tạo target group HTTP, target type IP, một tag, health check mặc định và **2 target**:

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      Tags: 
        - Key: 'department'
          Value: '123'
      Targets:
        - Id: 10.0.50.10
          Port: 80
        - Id: 10.0.50.20
          Port: 80
```
