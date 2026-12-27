# Xóa Application Load Balancer

> Nguồn: [Delete an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-delete.html)

- Ngay khi load balancer khả dụng, bạn bị tính phí **mỗi giờ hoặc phần giờ** nó chạy. Khi không cần nữa, xóa nó; ngay khi xóa, bạn **ngừng bị tính phí**.
- **Không xóa được** load balancer khi **deletion protection** đang bật. Xem [Deletion protection](07-edit-load-balancer-attributes.md#deletion-protection).
- Xóa load balancer **không ảnh hưởng target** đã đăng ký — ví dụ EC2 instance vẫn chạy và vẫn đăng ký trong target group. Để xóa target group: xem [Xóa target group](../04-target-groups/08-delete-target-group.md).

**Bản ghi DNS:** Nếu có bản ghi DNS của domain trỏ tới load balancer, hãy **trỏ nó sang nơi mới** và **chờ thay đổi DNS có hiệu lực** trước khi xóa load balancer.
- Bản ghi **CNAME** có TTL 300 giây → chờ **ít nhất 300 giây**.
- Bản ghi **Route 53 Alias (A)** → chờ **ít nhất 60 giây**.
- Với Route 53, thay đổi bản ghi mất **60 giây** để lan tới mọi name server toàn cầu của Route 53 — cộng thêm thời gian này vào TTL của bản ghi đang cập nhật.

## Console
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer, rồi chọn **Actions**, **Delete load balancer**.
4. Khi được hỏi xác nhận, nhập **confirm** rồi chọn **Delete**.

## AWS CLI
Dùng lệnh [`delete-load-balancer`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/delete-load-balancer.html):

```bash
aws elbv2 delete-load-balancer \
    --load-balancer-arn load-balancer-arn
```
