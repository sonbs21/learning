# Yêu cầu LCU reservation cho ALB

> Nguồn: [Request Load balancer Capacity Unit reservation for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/request-capacity-unit-reservation.html)

**Trước khi dùng LCU reservation:**
- Capacity được giữ **ở cấp Region** và **chia đều cho các AZ**. Đảm bảo có đủ target **phân bố đều ở mỗi AZ** trước khi bật.
- Yêu cầu reservation được đáp ứng theo **thứ tự đến trước phục vụ trước**, tùy capacity khả dụng của zone lúc đó. Phần lớn được đáp ứng trong **vài phút**, nhưng có thể mất **vài giờ**.
- Để cập nhật reservation, yêu cầu trước phải ở trạng thái **provisioned** hoặc **failed**. **Tăng** capacity bao nhiêu lần cũng được, nhưng chỉ **giảm tối đa 2 lần mỗi ngày**.
- Bạn **tiếp tục bị tính phí** cho capacity đã giữ/đã cấp cho tới khi nó bị kết thúc hoặc hủy.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn tên load balancer.
4. Ở tab **Capacity**, chọn **Edit LCU Reservation**.
5. Chọn **Historic reference based estimate**.
6. Chọn khoảng thời gian tham chiếu để xem mức LCU khuyến nghị.
7. Nếu không có workload lịch sử để tham chiếu, chọn **Manual estimate** và nhập số LCU cần giữ.
8. Chọn **Save**.

## AWS CLI
Dùng lệnh [`modify-capacity-reservation`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-capacity-reservation.html):

```bash
aws elbv2 modify-capacity-reservation \
    --load-balancer-arn load-balancer-arn \
    --minimum-load-balancer-capacity CapacityUnits=100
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
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      MinimumLoadBalancerCapacity:
        CapacityUnits: 100
```
