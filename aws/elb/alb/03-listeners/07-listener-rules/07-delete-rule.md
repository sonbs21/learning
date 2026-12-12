# Xóa listener rule cho ALB

> Nguồn: [Delete a listener rule for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/delete-rule.html)

Có thể xóa các rule **không phải default** của listener bất kỳ lúc nào. **Không xóa được** default rule. Khi xóa listener, **mọi rule của nó bị xóa**.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, chọn chữ trong cột **Protocol:Port**.
5. Chọn rule.
6. Chọn **Actions**, **Delete rule**.
7. Khi được hỏi, nhập **confirm** rồi chọn **Delete**.

## AWS CLI
Dùng lệnh [`delete-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/delete-rule.html):

```bash
aws elbv2 delete-rule \
    --rule-arn listener-rule-arn
```
