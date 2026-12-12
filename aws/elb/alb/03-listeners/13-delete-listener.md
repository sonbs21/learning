# Xóa listener của ALB

> Nguồn: [Delete a listener for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/delete-listener.html)

Trước khi xóa listener, cân nhắc ảnh hưởng tới ứng dụng:
- Load balancer **ngừng nhận kết nối mới** trên listener port **ngay lập tức**.
- Kết nối đang hoạt động **bị đóng**. Request đang xử lý khi listener bị xóa **nhiều khả năng thất bại**.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Ở tab **Listeners and rules**, đánh dấu listener và chọn **Manage listener**, **Delete listener**.
5. Khi được hỏi, nhập **confirm** rồi chọn **Delete**.

## AWS CLI
Dùng lệnh [`delete-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/delete-listener.html):

```bash
aws elbv2 delete-listener \
    --listener-arn listener-arn
```
