# Tag cho target group của ALB

> Nguồn: [Tags for your Application Load Balancer target group](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-tags.html)

- Tag giúp **phân loại** target group theo nhiều cách: mục đích, chủ sở hữu, môi trường.
- Thêm được **nhiều tag** cho mỗi target group. **Key phải duy nhất** trong mỗi target group. Thêm tag có key đã tồn tại → **cập nhật value**.
- Dùng xong có thể xóa tag.

**Giới hạn:**
- Số tag tối đa mỗi resource: **50**
- Độ dài key tối đa: **127** ký tự Unicode
- Độ dài value tối đa: **255** ký tự Unicode
- Key và value **phân biệt hoa thường**. Ký tự cho phép: chữ, khoảng trắng, số biểu diễn được bằng UTF-8, và ký tự đặc biệt `+ - = . _ : / @`. **Không** có khoảng trắng đầu/cuối.
- **Không** dùng prefix `aws:` trong tên hay value — dành cho AWS. Không sửa/xóa được tag có prefix này; chúng **không tính** vào giới hạn tag mỗi resource.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn tên target group để mở trang chi tiết.
4. Ở tab **Tags**, chọn **Manage tags** và làm một hoặc nhiều việc:
   1. Cập nhật tag: nhập giá trị mới cho **Key** và **Value**.
   2. Thêm tag: chọn **Add tag**, nhập **Key** và **Value**.
   3. Xóa tag: chọn **Remove** cạnh tag.
5. Chọn **Save changes**.

## AWS CLI
Thêm tag bằng [`add-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/add-tags.html):

```bash
aws elbv2 add-tags \
    --resource-arns target-group-arn \
    --tags "Key=project,Value=lima" "Key=department,Value=digital-media"
```

Xóa tag bằng [`remove-tags`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/remove-tags.html):

```bash
aws elbv2 remove-tags \
    --resource-arns target-group-arn \
    --tag-keys project department
```

## CloudFormation
Cập nhật [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html) với property `Tags`:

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
        - Key: 'project'
          Value: 'lima'
        - Key: 'department'
          Value: 'digital-media'
```
