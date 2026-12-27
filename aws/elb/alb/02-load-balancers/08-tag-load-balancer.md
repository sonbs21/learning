# Gắn tag cho ALB

> Nguồn: [Tag an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-tags.html)

- **Tag** giúp phân loại load balancer theo nhiều cách, ví dụ theo mục đích, chủ sở hữu hoặc môi trường.
- Có thể thêm nhiều tag cho mỗi load balancer. Thêm tag có **key đã tồn tại** sẽ **cập nhật value** của tag đó.
- Dùng xong có thể xóa tag.

**Giới hạn:**
- Tối đa **50 tag** mỗi resource.
- Key dài tối đa **127 ký tự Unicode**.
- Value dài tối đa **255 ký tự Unicode**.
- Key và value **phân biệt hoa thường**. Ký tự cho phép: chữ, khoảng trắng, số biểu diễn được bằng UTF-8, và các ký tự đặc biệt `+ - = . _ : / @`. Không dùng khoảng trắng ở đầu/cuối.
- Không dùng prefix **`aws:`** trong tên hoặc value — prefix này dành riêng cho AWS. Không sửa/xóa được tag có prefix này, và chúng **không tính** vào giới hạn tag.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Tags**, chọn **Manage tags**.
5. Thêm tag: chọn **Add tag** và nhập key, value.
6. Cập nhật tag: nhập giá trị mới ở **Key** hoặc **Value**.
7. Xóa tag: chọn **Remove** cạnh tag.
8. Chọn **Save changes**.

## AWS CLI
Thêm tag bằng lệnh [`add-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/add-tags.html):

```bash
aws elbv2 add-tags \
    --resource-arns load-balancer-arn \
    --tags "Key=project,Value=lima" "Key=department,Value=digital-media"
```

Xóa tag bằng lệnh [`remove-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/remove-tags.html):

```bash
aws elbv2 remove-tags \
    --resource-arns load-balancer-arn \
    --tag-keys project department
```

## CloudFormation
Cập nhật resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html) với property `Tags`:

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
      Tags:  
        - Key: 'project'
          Value: 'lima'
        - Key: 'department'
          Value: 'digital-media'
```
